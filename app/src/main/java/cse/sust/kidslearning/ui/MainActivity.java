package cse.sust.kidslearning.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import cse.sust.kidslearning.data.LearningRepository.Category;
import cse.sust.kidslearning.databinding.ActivityMainBinding;
import cse.sust.kidslearning.util.FontHelper;
import cse.sust.kidslearning.util.WindowInsetsHelper;

/**
 * Home dashboard presenting the four core learning modules in a responsive gradient grid.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowInsetsHelper.setupEdgeToEdge(this, binding.rootLayout, binding.heroHeader, null);
        FontHelper.applyBanglaFont(
                binding.tvAlphabetTitle, binding.tvAlphabetSub,
                binding.tvNumbersTitle, binding.tvNumbersSub,
                binding.tvStoriesTitle, binding.tvStoriesSub,
                binding.tvQuizTitle, binding.tvQuizSub
        );

        binding.cardAlphabet.setOnClickListener(v ->
                startActivity(new Intent(this, AlphabetMenuActivity.class)));

        binding.cardNumbers.setOnClickListener(v ->
                startActivity(LearningPagerActivity.createIntent(this, Category.NUMBERS)));

        binding.cardStories.setOnClickListener(v ->
                startActivity(new Intent(this, StoryListActivity.class)));

        binding.cardQuiz.setOnClickListener(v ->
                startActivity(new Intent(this, QuizMenuActivity.class)));
    }
}
