package cse.sust.kidslearning.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import cse.sust.kidslearning.R;
import cse.sust.kidslearning.data.LearningRepository;
import cse.sust.kidslearning.databinding.ActivityQuizMenuBinding;
import cse.sust.kidslearning.util.FontHelper;
import cse.sust.kidslearning.util.WindowInsetsHelper;

/**
 * Quiz hub displaying Bangla and English Word Catcher games along with their separate high scores.
 */
public class QuizMenuActivity extends AppCompatActivity {

    private ActivityQuizMenuBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuizMenuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowInsetsHelper.setupEdgeToEdge(this, binding.rootLayout, binding.headerContainer, null);
        FontHelper.applyBanglaFont(
                binding.tvBanglaQuizTitle,
                binding.tvBanglaQuizDesc,
                binding.tvBanglaBest
        );

        binding.btnBack.setOnClickListener(v -> finish());

        binding.cardBanglaQuiz.setOnClickListener(v ->
                startActivity(WordCatchGameActivity.createIntent(this, true)));

        binding.cardEnglishQuiz.setOnClickListener(v ->
                startActivity(WordCatchGameActivity.createIntent(this, false)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        int banglaBest = LearningRepository.getHighScore(this, true);
        int englishBest = LearningRepository.getHighScore(this, false);
        binding.tvBanglaBest.setText(getString(R.string.best_score_bn, banglaBest));
        binding.tvEnglishBest.setText(getString(R.string.best_score_en, englishBest));
    }
}
