package cse.sust.kidslearning.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import cse.sust.kidslearning.R;
import cse.sust.kidslearning.data.LearningRepository;
import cse.sust.kidslearning.databinding.ActivityGameResultBinding;
import cse.sust.kidslearning.util.FontHelper;
import cse.sust.kidslearning.util.WindowInsetsHelper;

/**
 * Unified celebratory game result screen with separate English and Bangla high-score tracking.
 */
public class GameResultActivity extends AppCompatActivity {

    private static final String EXTRA_SCORE = "extra_score";
    private static final String EXTRA_IS_BANGLA = "extra_is_bangla";

    private ActivityGameResultBinding binding;

    public static Intent createIntent(@NonNull Context context, int score, boolean isBangla, String correction) {
        Intent intent = new Intent(context, GameResultActivity.class);
        intent.putExtra(EXTRA_SCORE, score);
        intent.putExtra(EXTRA_IS_BANGLA, isBangla);
        intent.putExtra("correction", correction);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGameResultBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowInsetsHelper.setupEdgeToEdge(this, binding.rootLayout);

        int score = getIntent().getIntExtra(EXTRA_SCORE, 0);
        boolean isBangla = getIntent().getBooleanExtra(EXTRA_IS_BANGLA, false);
        boolean isBanglaLocale = "bn".equals(
                getResources().getConfiguration().getLocales().get(0).getLanguage());

        String correction = getIntent().getStringExtra("correction");
        if (correction != null && !correction.trim().isEmpty()) {
            binding.tvCorrection.setVisibility(View.VISIBLE);
            binding.tvCorrection.setText(correction);
        } else {
            binding.tvCorrection.setVisibility(View.GONE);
        }

        boolean isNewBest = savedInstanceState == null
                ? LearningRepository.saveHighScoreIfBetter(this, isBangla, score)
                : savedInstanceState.getBoolean("newBest");
        int bestScore = LearningRepository.getHighScore(this, isBangla);

        binding.tvHeadline.setText(R.string.result_game_over);
        binding.tvScoreCaption.setText(R.string.result_your_score);
        binding.tvScore.setText(String.valueOf(score));
        binding.tvHighScore.setText(getString(R.string.best_score_format, bestScore));
        binding.btnPlayAgain.setText(R.string.result_play_again);
        binding.btnQuizMenu.setText(R.string.result_back_menu);

        if (isNewBest && score > 0) {
            binding.tvNewBestBadge.setVisibility(View.VISIBLE);
            binding.tvNewBestBadge.setText(R.string.result_new_best);
        } else {
            binding.tvNewBestBadge.setVisibility(View.GONE);
        }

        if (isBanglaLocale) {
            FontHelper.applyBanglaFont(
                    binding.tvHeadline,
                    binding.tvNewBestBadge,
                    binding.tvScoreCaption,
                    binding.tvHighScore,
                    binding.btnPlayAgain,
                    binding.btnQuizMenu
            );
        }
        if (isBangla) {
            FontHelper.applyBanglaFont(binding.tvCorrection);
        }

        binding.btnPlayAgain.setOnClickListener(v -> {
            startActivity(WordCatchGameActivity.createIntent(this, isBangla));
            finish();
        });

        binding.btnQuizMenu.setOnClickListener(v -> finish());
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean("newBest", binding.tvNewBestBadge.getVisibility() == View.VISIBLE);
    }
}
