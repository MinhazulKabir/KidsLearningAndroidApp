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

        binding.tvCorrection.setText(getIntent().getStringExtra("correction"));
        boolean isNewBest = savedInstanceState == null
                ? LearningRepository.saveHighScoreIfBetter(this, isBangla, score)
                : savedInstanceState.getBoolean("newBest");
        int bestScore = LearningRepository.getHighScore(this, isBangla);

        binding.tvHeadline.setText(isBangla ? R.string.result_game_over_bn : R.string.result_game_over_en);
        binding.tvScoreCaption.setText(isBangla ? R.string.result_your_score_bn : R.string.result_your_score_en);
        binding.tvScore.setText(String.valueOf(score));
        binding.tvHighScore.setText(getString(isBangla ? R.string.best_score_bn : R.string.best_score_en, bestScore));
        binding.btnPlayAgain.setText(isBangla ? R.string.result_play_again_bn : R.string.result_play_again_en);
        binding.btnQuizMenu.setText(isBangla ? R.string.result_back_menu_bn : R.string.result_back_menu_en);

        if (isNewBest && score > 0) {
            binding.tvNewBestBadge.setVisibility(View.VISIBLE);
            binding.tvNewBestBadge.setText(isBangla ? R.string.result_new_best_bn : R.string.result_new_best_en);
        } else {
            binding.tvNewBestBadge.setVisibility(View.GONE);
        }

        if (isBangla) {
            FontHelper.applyBanglaFont(
                    binding.tvHeadline,
                    binding.tvNewBestBadge,
                    binding.tvScoreCaption,
                    binding.tvHighScore,
                    binding.btnPlayAgain,
                    binding.btnQuizMenu
            );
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
