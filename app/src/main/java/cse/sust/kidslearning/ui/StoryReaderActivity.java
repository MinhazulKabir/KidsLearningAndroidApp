package cse.sust.kidslearning.ui;

import android.content.Context;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.content.res.Configuration;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayoutMediator;

import java.io.IOException;
import java.util.List;

import cse.sust.kidslearning.R;
import cse.sust.kidslearning.data.LearningRepository;
import cse.sust.kidslearning.data.StudyProgress;
import cse.sust.kidslearning.databinding.ActivityStoryReaderBinding;
import cse.sust.kidslearning.model.Story;
import cse.sust.kidslearning.model.StoryPage;
import cse.sust.kidslearning.util.FontHelper;
import cse.sust.kidslearning.util.WindowInsetsHelper;

/**
 * Unified illustrated story reader with lifecycle-safe single MediaPlayer audio narration.
 * Replaces 5 story Activities, 5 Adapters, and 20 leaking Fragment classes.
 */
public class StoryReaderActivity extends AppCompatActivity {

    private static final String EXTRA_STORY_ID = "extra_story_id";
    private static final long PROGRESS_POLL_MS = 200L;

    private ActivityStoryReaderBinding binding;
    private Story story;
    private MediaPlayer mediaPlayer;
    private TabLayoutMediator tabMediator;
    private int currentPageIndex;
    private boolean userSeeking;
    private boolean prepared;
    private boolean playNext;
    private StudyProgress progress;

    private final Handler progressHandler = new Handler(Looper.getMainLooper());
    private final Runnable progressUpdater = new Runnable() {
        @Override
        public void run() {
            if (prepared && mediaPlayer.isPlaying()) {
                if (!userSeeking) binding.seekBarAudio.setProgress(mediaPlayer.getCurrentPosition());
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

        binding.tvStoryTitle.setText(story.getTitleBangla());
        FontHelper.applyBanglaFont(binding.tvStoryTitle);
        binding.btnBack.setOnClickListener(v -> finish());

        progress = new StudyProgress(this);
        setupPager(story.getPages());
        setupAudioControls();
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
        binding.viewPager.setAdapter(new StoryPageAdapter(pages));
        tabMediator = new TabLayoutMediator(binding.tabLayout, binding.viewPager, (tab, position) ->
                tab.setText(pages.get(position).getPartLabel())
        );
        tabMediator.attach();

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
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

        currentPageIndex = progress.lastPart(story.getId(), pages.size());
        binding.viewPager.setCurrentItem(currentPageIndex, false);
        updateNavigationState(currentPageIndex);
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
                if (fromUser && prepared && !userSeeking) {
                    mediaPlayer.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                userSeeking = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (prepared) mediaPlayer.seekTo(seekBar.getProgress());
                userSeeking = false;
            }
        });
    }

    private void togglePlayback() {
        if (mediaPlayer == null) {
            loadAudio();
        } else if (prepared) {
            setPlaying(!mediaPlayer.isPlaying());
        }
    }

    private void loadAudio() {
        StoryPage page = story.getPages().get(currentPageIndex);
        MediaPlayer player = new MediaPlayer();
        mediaPlayer = player;
        binding.btnPlayPause.setEnabled(false);
        player.setOnPreparedListener(mp -> {
            if (mp != mediaPlayer) return;
            prepared = true;
            binding.btnPlayPause.setEnabled(true);
            binding.seekBarAudio.setEnabled(true);
            binding.seekBarAudio.setMax(mp.getDuration());
            setPlaying(true);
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

    private void showAudioError() {
        releaseMediaPlayer();
        binding.tvAudioStatus.setText(R.string.audio_error);
    }

    private void setPlaying(boolean playing) {
        progressHandler.removeCallbacks(progressUpdater);
        if (playing) {
            mediaPlayer.start();
            progressHandler.post(progressUpdater);
        } else {
            mediaPlayer.pause();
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
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        prepared = false;
        userSeeking = false;
        binding.btnPlayPause.setEnabled(true);
        binding.seekBarAudio.setEnabled(false);
        binding.seekBarAudio.setProgress(0);
        binding.seekBarAudio.setMax(100);
        binding.btnPlayPause.setImageResource(R.drawable.ic_play);
        binding.tvAudioStatus.setText(R.string.story_tap_audio);
    }

    @Override
    protected void onPause() {
        playNext = false;
        if (!prepared) releaseMediaPlayer();
        else if (mediaPlayer.isPlaying()) setPlaying(false);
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
