package cse.sust.kidslearning.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import cse.sust.kidslearning.data.LearningRepository.Category;
import cse.sust.kidslearning.databinding.ActivityAlphabetMenuBinding;
import cse.sust.kidslearning.util.FontHelper;
import cse.sust.kidslearning.util.WindowInsetsHelper;

/**
 * Unified alphabet hub giving one-tap access to Bangla Vowels, Bangla Consonants, and English A-Z.
 */
public class AlphabetMenuActivity extends AppCompatActivity {

    private ActivityAlphabetMenuBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAlphabetMenuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowInsetsHelper.setupEdgeToEdge(this, binding.rootLayout, binding.headerContainer, null);
        FontHelper.applyBanglaFont(
                binding.tvVowelBadge,
                binding.tvBanglaVowelsTitle,
                binding.tvBanglaVowelsSub,
                binding.tvConsonantBadge,
                binding.tvBanglaConsonantsTitle,
                binding.tvBanglaConsonantsSub
        );

        binding.btnBack.setOnClickListener(v -> finish());

        binding.cardBanglaVowels.setOnClickListener(v ->
                startActivity(LearningPagerActivity.createIntent(this, Category.BANGLA_VOWELS)));

        binding.cardBanglaConsonants.setOnClickListener(v ->
                startActivity(LearningPagerActivity.createIntent(this, Category.BANGLA_CONSONANTS)));

        binding.cardEnglish.setOnClickListener(v ->
                startActivity(LearningPagerActivity.createIntent(this, Category.ENGLISH_ALPHABET)));
    }
}
