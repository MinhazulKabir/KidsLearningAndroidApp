package cse.sust.kidslearning.ui;

import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayoutMediator;

import java.util.List;

import cse.sust.kidslearning.R;
import cse.sust.kidslearning.data.LearningRepository;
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

    private final Handler progressHandler = new Handler(Looper.getMainLooper());
    private final Runnable progressUpdater = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && mediaPlayer.isPlaying() && !userSeeking) {
                binding.seekBarAudio.setProgress(mediaPlayer.getCurrentPosition());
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

        WindowInsetsHelper.setupEdgeToEdge(
                this,
                binding.rootLayout,
                binding.headerContainer,
                null
        );

        story = LearningRepository.getStoryById(getIntent().getStringExtra(EXTRA_STORY_ID));
        if (story == null) {
            finish();
            return;
        }

        binding.tvStoryTitle.setText(story.getTitleBangla());
        FontHelper.applyBanglaFont(binding.tvStoryTitle, binding.tvAudioStatus);
        binding.btnBack.setOnClickListener(v -> finish());

        setupPager(story.getPages());
        setupAudioControls();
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
                updateNavigationState(position);
            }
        });

        updateNavigationState(0);
    }

    private void setupAudioControls() {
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
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                userSeeking = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                userSeeking = false;
            }
        });
    }

    private void togglePlayback() {
        if (mediaPlayer == null) {
            StoryPage page = story.getPages().get(currentPageIndex);
            mediaPlayer = MediaPlayer.create(this, page.getAudioRes());
            if (mediaPlayer == null) {
                return;
            }
            binding.seekBarAudio.setMax(mediaPlayer.getDuration());
            mediaPlayer.setOnCompletionListener(mp -> {
                progressHandler.removeCallbacks(progressUpdater);
                binding.seekBarAudio.setProgress(0);
                binding.btnPlayPause.setImageResource(R.drawable.ic_play);
                binding.tvAudioStatus.setText(R.string.story_tap_audio);
            });
            mediaPlayer.start();
            binding.btnPlayPause.setImageResource(R.drawable.ic_pause);
            binding.tvAudioStatus.setText(R.string.story_playing);
            progressHandler.post(progressUpdater);
            return;
        }

        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            progressHandler.removeCallbacks(progressUpdater);
            binding.btnPlayPause.setImageResource(R.drawable.ic_play);
            binding.tvAudioStatus.setText(R.string.story_paused);
        } else {
            mediaPlayer.start();
            binding.btnPlayPause.setImageResource(R.drawable.ic_pause);
            binding.tvAudioStatus.setText(R.string.story_playing);
            progressHandler.post(progressUpdater);
        }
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
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
        binding.seekBarAudio.setProgress(0);
        binding.seekBarAudio.setMax(100);
        binding.btnPlayPause.setImageResource(R.drawable.ic_play);
        binding.tvAudioStatus.setText(R.string.story_tap_audio);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            progressHandler.removeCallbacks(progressUpdater);
            binding.btnPlayPause.setImageResource(R.drawable.ic_play);
            binding.tvAudioStatus.setText(R.string.story_paused);
        }
    }

    @Override
    protected void onDestroy() {
        if (tabMediator != null) {
            tabMediator.detach();
        }
        releaseMediaPlayer();
        super.onDestroy();
    }
}
