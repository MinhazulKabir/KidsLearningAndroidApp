package cse.sust.kidslearning.ui;

import android.content.Context;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.content.res.Configuration;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayoutMediator;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import cse.sust.kidslearning.R;
import cse.sust.kidslearning.data.LearningRepository;
import cse.sust.kidslearning.data.StudyProgress;
import cse.sust.kidslearning.databinding.ActivityStoryReaderBinding;
import cse.sust.kidslearning.model.Story;
import cse.sust.kidslearning.model.StoryPage;
import cse.sust.kidslearning.util.FontHelper;
import cse.sust.kidslearning.util.WindowInsetsHelper;

/**
 * Unified illustrated story reader with lifecycle-safe MediaPlayer, audio focus, and rotation state restoration.
 */
public class StoryReaderActivity extends AppCompatActivity {

    private static final String EXTRA_STORY_ID = "extra_story_id";
    private static final String STATE_AUTO_PLAY = "auto_play";
    private static final String STATE_AUDIO_POS = "audio_pos";
    private static final String STATE_WAS_PLAYING = "was_playing";
    private static final long PROGRESS_POLL_MS = 200L;

    private ActivityStoryReaderBinding binding;
    private Story story;
    private MediaPlayer mediaPlayer;
    private AudioManager audioManager;
    private AudioFocusRequest audioFocusRequest;
    private TabLayoutMediator tabMediator;
    private int currentPageIndex;
    private boolean userSeeking;
    private boolean prepared;
    private boolean playNext;
    private boolean isBanglaLocale;
    private int pendingSeekMs;
    private boolean pendingAutoStart;
    private boolean wasPlayingBeforePause;
    private boolean pausedByTransientFocusLoss;
    private int audioDurationMs;
    private StudyProgress progress;

    private final AudioManager.OnAudioFocusChangeListener focusChangeListener = focusChange -> {
        if (mediaPlayer == null || !prepared) return;
        if (focusChange == AudioManager.AUDIOFOCUS_LOSS) {
            pausedByTransientFocusLoss = false;
            if (mediaPlayer.isPlaying()) {
                setPlaying(false);
            }
        } else if (focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
            if (mediaPlayer.isPlaying()) {
                pausedByTransientFocusLoss = true;
                pauseForTransientFocusLoss();
            }
        } else if (focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK) {
            mediaPlayer.setVolume(0.3f, 0.3f);
        } else if (focusChange == AudioManager.AUDIOFOCUS_GAIN) {
            mediaPlayer.setVolume(1.0f, 1.0f);
            if (pausedByTransientFocusLoss) {
                pausedByTransientFocusLoss = false;
                setPlaying(true);
            }
        }
    };

    private final Handler progressHandler = new Handler(Looper.getMainLooper());
    private final Runnable progressUpdater = new Runnable() {
        @Override
        public void run() {
            if (prepared && mediaPlayer != null && mediaPlayer.isPlaying()) {
                if (!userSeeking) {
                    int pos = mediaPlayer.getCurrentPosition();
                    binding.seekBarAudio.setProgress(pos);
                    updateAudioTimeLabel(pos, audioDurationMs);
                }
                progressHandler.postDelayed(this, PROGRESS_POLL_MS);
            }
        }
    };

    public static Intent createIntent(@NonNull Context context, @NonNull String storyId) {
        Intent intent = new Intent(context, StoryReaderActivity.class);
        intent.putExtra(EXTRA_STORY_ID, storyId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStoryReaderBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowInsetsHelper.setupEdgeToEdge(this, binding.rootLayout);

        Configuration config = getResources().getConfiguration();
        if (config.screenWidthDp >= 500 && config.screenHeightDp < 520) {
            placeAudioBesidePage();
        }
        story = LearningRepository.getStoryById(getIntent().getStringExtra(EXTRA_STORY_ID));
        if (story == null) {
            finish();
            return;
        }

        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        isBanglaLocale = "bn".equals(config.getLocales().get(0).getLanguage());

        if (isBanglaLocale) {
            binding.tvStoryTitle.setText(story.getTitleBangla());
            FontHelper.applyBanglaFont(binding.tvStoryTitle);
        } else {
            binding.tvStoryTitle.setText(story.getTitleEnglish());
        }
        binding.btnBack.setOnClickListener(v -> finish());

        if (savedInstanceState != null) {
            binding.autoPlay.setChecked(savedInstanceState.getBoolean(STATE_AUTO_PLAY, false));
            pendingSeekMs = savedInstanceState.getInt(STATE_AUDIO_POS, 0);
            pendingAutoStart = savedInstanceState.getBoolean(STATE_WAS_PLAYING, false);
        }

        progress = new StudyProgress(this);
        setupPager(story.getPages());
        setupAudioControls();

        if (pendingSeekMs > 0 || pendingAutoStart) {
            loadAudio();
        }
    }

    private void placeAudioBesidePage() {
        ConstraintSet layout = new ConstraintSet();
        layout.clone(binding.rootLayout);
        layout.constrainPercentWidth(R.id.audioControlsCard, 0.46f);
        layout.clear(R.id.audioControlsCard, ConstraintSet.START);
        layout.connect(R.id.audioControlsCard, ConstraintSet.TOP, R.id.headerContainer, ConstraintSet.BOTTOM);
        layout.connect(R.id.viewPager, ConstraintSet.END, R.id.audioControlsCard, ConstraintSet.START);
        layout.connect(R.id.viewPager, ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM);
        layout.applyTo(binding.rootLayout);
    }

    private void setupPager(@NonNull List<StoryPage> pages) {
        binding.viewPager.setAdapter(new StoryPageAdapter(pages, isBanglaLocale));
        tabMediator = new TabLayoutMediator(binding.tabLayout, binding.viewPager, (tab, position) ->
                tab.setText(isBanglaLocale
                        ? pages.get(position).getPartLabel()
                        : getString(R.string.story_part_format, position + 1))
        );
        tabMediator.attach();

        currentPageIndex = progress.lastPart(story.getId(), pages.size());
        binding.viewPager.setCurrentItem(currentPageIndex, false);
        updateNavigationState(currentPageIndex);

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                if (position == currentPageIndex && !playNext) {
                    updateNavigationState(position);
                    return;
                }
                if (position != currentPageIndex) {
                    pendingSeekMs = 0;
                    pendingAutoStart = false;
                    wasPlayingBeforePause = false;
                    pausedByTransientFocusLoss = false;
                }
                currentPageIndex = position;
                releaseMediaPlayer();
                progress.rememberPart(story.getId(), position);
                updateNavigationState(position);
                if (playNext) {
                    playNext = false;
                    loadAudio();
                }
            }
        });
    }

    private void setupAudioControls() {
        binding.seekBarAudio.setEnabled(false);
        binding.btnPlayPause.setOnClickListener(v -> togglePlayback());

        binding.btnPrevPage.setOnClickListener(v -> {
            if (currentPageIndex > 0) {
                binding.viewPager.setCurrentItem(currentPageIndex - 1, true);
            }
        });

        binding.btnNextPage.setOnClickListener(v -> {
            if (currentPageIndex < story.getPages().size() - 1) {
                binding.viewPager.setCurrentItem(currentPageIndex + 1, true);
            }
        });

        binding.seekBarAudio.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && prepared && mediaPlayer != null) {
                    updateAudioTimeLabel(progress, audioDurationMs);
                    if (!userSeeking) {
                        mediaPlayer.seekTo(progress);
                    }
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                userSeeking = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (prepared && mediaPlayer != null) {
                    mediaPlayer.seekTo(seekBar.getProgress());
                    updateAudioTimeLabel(seekBar.getProgress(), audioDurationMs);
                }
                userSeeking = false;
            }
        });
    }

    private void togglePlayback() {
        wasPlayingBeforePause = false;
        pausedByTransientFocusLoss = false;
        if (mediaPlayer == null) {
            pendingAutoStart = true;
            loadAudio();
        } else if (prepared) {
            setPlaying(!mediaPlayer.isPlaying());
        }
    }

    private AudioAttributes buildAudioAttributes() {
        return new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build();
    }

    private boolean requestAudioFocus() {
        if (audioManager == null) return true;
        if (audioFocusRequest == null) {
            audioFocusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(buildAudioAttributes())
                    .setOnAudioFocusChangeListener(focusChangeListener, progressHandler)
                    .build();
        }
        return audioManager.requestAudioFocus(audioFocusRequest) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
    }

    private void abandonAudioFocus() {
        if (audioManager != null && audioFocusRequest != null) {
            audioManager.abandonAudioFocusRequest(audioFocusRequest);
        }
    }

    private void loadAudio() {
        StoryPage page = story.getPages().get(currentPageIndex);
        MediaPlayer player = new MediaPlayer();
        player.setAudioAttributes(buildAudioAttributes());
        mediaPlayer = player;
        binding.btnPlayPause.setEnabled(false);
        player.setOnPreparedListener(mp -> {
            if (mp != mediaPlayer) return;
            prepared = true;
            binding.btnPlayPause.setEnabled(true);
            binding.seekBarAudio.setEnabled(true);
            audioDurationMs = Math.max(0, mp.getDuration());
            binding.seekBarAudio.setMax(audioDurationMs);
            int seekTarget = pendingSeekMs;
            boolean shouldPlay = pendingAutoStart || seekTarget == 0;
            pendingSeekMs = 0;
            pendingAutoStart = false;
            int initialPos = 0;
            if (seekTarget > 0 && seekTarget < audioDurationMs) {
                mp.seekTo(seekTarget);
                binding.seekBarAudio.setProgress(seekTarget);
                initialPos = seekTarget;
            }
            updateAudioTimeLabel(initialPos, audioDurationMs);
            setPlaying(shouldPlay);
        });
        player.setOnCompletionListener(mp -> {
            if (mp != mediaPlayer) return;
            releaseMediaPlayer();
            if (binding.autoPlay.isChecked() && currentPageIndex + 1 < story.getPages().size()) {
                playNext = true;
                binding.viewPager.setCurrentItem(currentPageIndex + 1, true);
            }
        });
        player.setOnErrorListener((mp, what, extra) -> {
            if (mp == mediaPlayer) showAudioError();
            return true;
        });
        try (AssetFileDescriptor audio = getResources().openRawResourceFd(page.getAudioRes())) {
            player.setDataSource(audio);
            player.prepareAsync();
        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            showAudioError();
        }
    }

    private void updateAudioTimeLabel(int positionMs, int durationMs) {
        if (binding == null) return;
        if (durationMs > 0) {
            binding.tvAudioTime.setVisibility(View.VISIBLE);
            binding.tvAudioTime.setText(formatTime(positionMs) + " / " + formatTime(durationMs));
        } else {
            binding.tvAudioTime.setVisibility(View.GONE);
        }
    }

    private static String formatTime(int ms) {
        int totalSeconds = Math.max(0, ms / 1000);
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format(Locale.US, "%d:%02d", minutes, seconds);
    }

    private void showAudioError() {
        releaseMediaPlayer();
        binding.tvAudioStatus.setText(R.string.audio_error);
    }

    private void pauseForTransientFocusLoss() {
        progressHandler.removeCallbacks(progressUpdater);
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
        if (binding != null) {
            binding.btnPlayPause.setImageResource(R.drawable.ic_play);
            binding.tvAudioStatus.setText(R.string.story_paused);
        }
    }

    private void setPlaying(boolean playing) {
        progressHandler.removeCallbacks(progressUpdater);
        if (mediaPlayer == null) return;
        if (playing) {
            wasPlayingBeforePause = false;
            pausedByTransientFocusLoss = false;
            if (!requestAudioFocus()) {
                binding.btnPlayPause.setImageResource(R.drawable.ic_play);
                binding.tvAudioStatus.setText(R.string.story_paused);
                return;
            }
            mediaPlayer.setVolume(1.0f, 1.0f);
            mediaPlayer.start();
            progressHandler.post(progressUpdater);
        } else {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
            }
            abandonAudioFocus();
        }
        binding.btnPlayPause.setImageResource(playing ? R.drawable.ic_pause : R.drawable.ic_play);
        binding.tvAudioStatus.setText(playing ? R.string.story_playing : R.string.story_paused);
    }

    private void updateNavigationState(int position) {
        int total = story.getPages().size();
        binding.tvPageProgress.setText(getString(R.string.progress_format, position + 1, total));
        binding.btnPrevPage.setEnabled(position > 0);
        binding.btnPrevPage.setAlpha(position > 0 ? 1.0f : 0.45f);
        binding.btnNextPage.setEnabled(position < total - 1);
        binding.btnNextPage.setAlpha(position < total - 1 ? 1.0f : 0.45f);
    }

    private void releaseMediaPlayer() {
        progressHandler.removeCallbacks(progressUpdater);
        pausedByTransientFocusLoss = false;
        abandonAudioFocus();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        prepared = false;
        userSeeking = false;
        audioDurationMs = 0;
        if (binding != null) {
            binding.btnPlayPause.setEnabled(true);
            binding.seekBarAudio.setEnabled(false);
            binding.seekBarAudio.setProgress(0);
            binding.seekBarAudio.setMax(100);
            binding.tvAudioTime.setVisibility(View.GONE);
            binding.btnPlayPause.setImageResource(R.drawable.ic_play);
            binding.tvAudioStatus.setText(R.string.story_tap_audio);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        wasPlayingBeforePause = false;
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (binding != null) {
            outState.putBoolean(STATE_AUTO_PLAY, binding.autoPlay.isChecked());
        }
        boolean shouldResume = wasPlayingBeforePause
                || pendingAutoStart
                || (prepared && mediaPlayer != null && mediaPlayer.isPlaying());
        if (prepared && mediaPlayer != null) {
            outState.putInt(STATE_AUDIO_POS, mediaPlayer.getCurrentPosition());
            outState.putBoolean(STATE_WAS_PLAYING, shouldResume);
        } else if (pendingSeekMs > 0 || shouldResume) {
            outState.putInt(STATE_AUDIO_POS, pendingSeekMs);
            outState.putBoolean(STATE_WAS_PLAYING, shouldResume);
        }
    }

    @Override
    protected void onPause() {
        playNext = false;
        pausedByTransientFocusLoss = false;
        wasPlayingBeforePause = pendingAutoStart
                || (prepared && mediaPlayer != null && mediaPlayer.isPlaying());
        if (story != null) {
            if (!prepared) {
                releaseMediaPlayer();
            } else if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                setPlaying(false);
            }
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (tabMediator != null) {
            tabMediator.detach();
        }
        if (mediaPlayer != null) releaseMediaPlayer();
        super.onDestroy();
    }
}
