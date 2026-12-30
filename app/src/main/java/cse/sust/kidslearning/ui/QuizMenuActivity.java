package cse.sust.kidslearning.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import cse.sust.kidslearning.R;
import cse.sust.kidslearning.data.LearningRepository;
import cse.sust.kidslearning.data.PictureRound;
import cse.sust.kidslearning.databinding.ActivityQuizMenuBinding;
import cse.sust.kidslearning.util.WindowInsetsHelper;

/**
 * Quiz hub displaying Picture Quiz and Bangla/English Word Catcher games along with their high scores.
 */
public class QuizMenuActivity extends AppCompatActivity {

    private ActivityQuizMenuBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuizMenuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowInsetsHelper.setupEdgeToEdge(this, binding.rootLayout);

        binding.btnBack.setOnClickListener(v -> finish());

        binding.cardPicture.setOnClickListener(v ->
                startActivity(new Intent(this, PictureQuizActivity.class)));

        binding.cardBanglaQuiz.setOnClickListener(v ->
                startActivity(WordCatchGameActivity.createIntent(this, true)));

        binding.cardEnglishQuiz.setOnClickListener(v ->
                startActivity(WordCatchGameActivity.createIntent(this, false)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        int pictureBest = LearningRepository.getPictureHighScore(this);
        int banglaBest = LearningRepository.getHighScore(this, true);
        int englishBest = LearningRepository.getHighScore(this, false);
        binding.tvPictureBest.setText(getString(R.string.best_score_picture, pictureBest, PictureRound.SIZE));
        binding.tvBanglaBest.setText(getString(R.string.best_score_format, banglaBest));
        binding.tvEnglishBest.setText(getString(R.string.best_score_format, englishBest));
    }
}
