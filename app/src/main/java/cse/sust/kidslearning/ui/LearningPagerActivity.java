package cse.sust.kidslearning.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayoutMediator;

import java.util.List;

import cse.sust.kidslearning.R;
import cse.sust.kidslearning.data.LearningRepository;
import cse.sust.kidslearning.data.LearningRepository.Category;
import cse.sust.kidslearning.data.StudyProgress;
import cse.sust.kidslearning.databinding.ActivityLearningPagerBinding;
import cse.sust.kidslearning.model.LearningItem;
import cse.sust.kidslearning.util.SpeechHelper;
import cse.sust.kidslearning.util.WindowInsetsHelper;

/**
 * Single data-driven ViewPager2 screen powering English A-Z, Bangla Vowels,
 * Bangla Consonants, and Numbers 1-10 with swipe, tab navigation, and tap-to-speak audio.
 */
public class LearningPagerActivity extends AppCompatActivity {

    static final String EXTRA_PAGE = "page";
    private static final String EXTRA_CATEGORY = "extra_category";

    private StudyProgress progress;
    private Category category;
    private boolean speakBangla;

    private ActivityLearningPagerBinding binding;
    private List<LearningItem> items;
    private SpeechHelper speechHelper;
    private TabLayoutMediator tabMediator;

    public static Intent createIntent(@NonNull Context context, @NonNull Category category) {
        Intent intent = new Intent(context, LearningPagerActivity.class);
        intent.putExtra(EXTRA_CATEGORY, category.name());
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLearningPagerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowInsetsHelper.setupEdgeToEdge(this, binding.rootLayout);

        progress = new StudyProgress(this);
        category = parseCategory(getIntent().getStringExtra(EXTRA_CATEGORY));
        boolean isBanglaScript = category == Category.BANGLA_VOWELS
                || category == Category.BANGLA_CONSONANTS;
        boolean isBanglaLocale = "bn".equals(
                getResources().getConfiguration().getLocales().get(0).getLanguage());
        speakBangla = isBanglaScript || (category == Category.NUMBERS && isBanglaLocale);

        items = LearningRepository.getLearningItems(category);
        speechHelper = new SpeechHelper(this, speakBangla);

        configureHeader(category);
        setupPager(isBanglaScript, savedInstanceState == null);
        setupNavigationControls();
    }

    private Category parseCategory(String rawName) {
        if (rawName != null) {
            try {
                return Category.valueOf(rawName);
            } catch (IllegalArgumentException ignored) {
                // Fall back to default category
            }
        }
        return Category.ENGLISH_ALPHABET;
    }

    private void configureHeader(@NonNull Category category) {
        int titleRes;
        switch (category) {
            case BANGLA_VOWELS:
                titleRes = R.string.title_bangla_vowels;
                break;
            case BANGLA_CONSONANTS:
                titleRes = R.string.title_bangla_consonants;
                break;
            case NUMBERS:
                titleRes = R.string.title_numbers;
                break;
            case ENGLISH_ALPHABET:
            default:
                titleRes = R.string.title_english_alphabet;
                break;
        }
        binding.tvTitle.setText(titleRes);

        binding.btnBack.setOnClickListener(v -> finish());
    }

    private void setupPager(boolean isBanglaScript, boolean applyInitialPage) {
        LearningCardAdapter adapter = new LearningCardAdapter(
                items,
                isBanglaScript,
                item -> speechHelper.speak(item.getSpeechText(speakBangla))
        );

        binding.viewPager.setAdapter(adapter);
        binding.viewPager.setOffscreenPageLimit(1);
        binding.viewPager.setPageTransformer((page, position) -> {
            float absPos = Math.abs(position);
            page.setAlpha(Math.max(0.65f, 1f - absPos * 0.35f));
            float scale = 0.92f + (1f - Math.min(absPos, 1f)) * 0.08f;
            page.setScaleX(scale);
            page.setScaleY(scale);
        });

        tabMediator = new TabLayoutMediator(binding.tabLayout, binding.viewPager, (tab, position) ->
                tab.setText(items.get(position).getSymbol())
        );
        tabMediator.attach();

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updatePageState(position);
            }
        });

        if (applyInitialPage) {
            int page = getIntent().getIntExtra(EXTRA_PAGE, 0);
            if (page >= 0 && page < items.size()) {
                binding.viewPager.setCurrentItem(page, false);
            }
        }
        binding.btnStar.setOnClickListener(v -> {
            StudyProgress.Card card = new StudyProgress.Card(category, binding.viewPager.getCurrentItem());
            progress.toggleStar(card);
            renderStar(card);
        });
    }

    private void setupNavigationControls() {
        binding.btnPrevious.setOnClickListener(v -> {
            int current = binding.viewPager.getCurrentItem();
            if (current > 0) {
                binding.viewPager.setCurrentItem(current - 1, true);
            }
        });

        binding.btnNext.setOnClickListener(v -> {
            int current = binding.viewPager.getCurrentItem();
            if (current < items.size() - 1) {
                binding.viewPager.setCurrentItem(current + 1, true);
            }
        });

        binding.btnSpeak.setOnClickListener(v -> {
            int current = binding.viewPager.getCurrentItem();
            if (current >= 0 && current < items.size()) {
                speechHelper.speak(items.get(current).getSpeechText(speakBangla));
            }
        });
    }

    private void renderStar(StudyProgress.Card card) {
        boolean selected = progress.isStarred(card);
        binding.btnStar.setImageResource(selected ? R.drawable.ic_star : R.drawable.ic_star_outline);
        binding.btnStar.setContentDescription(getString(selected
                ? R.string.favorite_remove : R.string.favorite_add));
    }

    private void updatePageState(int position) {
        speechHelper.stop();
        StudyProgress.Card card = new StudyProgress.Card(category, position);
        progress.visit(card);
        renderStar(card);
        binding.tvProgress.setText(getString(R.string.progress_format, position + 1, items.size()));
        binding.btnPrevious.setEnabled(position > 0);
        binding.btnPrevious.setAlpha(position > 0 ? 1.0f : 0.45f);
        binding.btnNext.setEnabled(position < items.size() - 1);
        binding.btnNext.setAlpha(position < items.size() - 1 ? 1.0f : 0.45f);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (speechHelper != null) {
            speechHelper.stop();
        }
    }

    @Override
    protected void onDestroy() {
        if (tabMediator != null) {
            tabMediator.detach();
        }
        if (speechHelper != null) {
            speechHelper.shutdown();
        }
        super.onDestroy();
    }
}
