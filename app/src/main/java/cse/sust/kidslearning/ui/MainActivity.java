package cse.sust.kidslearning.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

import cse.sust.kidslearning.R;
import cse.sust.kidslearning.data.LearningRepository.Category;
import cse.sust.kidslearning.data.StudyProgress;
import cse.sust.kidslearning.data.StudyProgress.Card;
import cse.sust.kidslearning.databinding.ActivityMainBinding;
import cse.sust.kidslearning.util.WindowInsetsHelper;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private AlertDialog favoritesDialog;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.setupEdgeToEdge(this, binding.rootLayout);

        binding.cardAlphabet.setOnClickListener(v ->
                startActivity(new Intent(this, AlphabetMenuActivity.class)));
        binding.cardNumbers.setOnClickListener(v ->
                startActivity(LearningPagerActivity.createIntent(this, Category.NUMBERS)));
        binding.cardStories.setOnClickListener(v ->
                startActivity(new Intent(this, StoryListActivity.class)));
        binding.cardQuiz.setOnClickListener(v ->
                startActivity(new Intent(this, QuizMenuActivity.class)));
        binding.btnLanguage.setOnClickListener(v -> {
            String language = getResources().getConfiguration().getLocales().get(0).getLanguage();
            AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags("bn".equals(language) ? "en" : "bn"));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        StudyProgress.Summary summary = new StudyProgress(this).summary();
        binding.progress.setMax(summary.total);
        binding.progress.setProgress(summary.seen);
        binding.tvProgress.setText(getString(R.string.cards_seen, summary.seen, summary.total));
        Card last = summary.last;
        binding.tvContinue.setText(last == null ? getString(R.string.first_card)
                : getString(R.string.continue_card, last.item.getWord()));
        binding.btnContinue.setOnClickListener(v -> openCard(last == null
                ? new Card(Category.ENGLISH_ALPHABET, 0) : last));
        binding.btnFavorites.setOnClickListener(v -> showFavorites(summary.stars));
    }

    private void openCard(Card card) {
        startActivity(LearningPagerActivity.createIntent(this, card.category)
                .putExtra(LearningPagerActivity.EXTRA_PAGE, card.index));
    }

    private void showFavorites(List<Card> cards) {
        if (cards.isEmpty()) {
            Toast.makeText(this, R.string.favorites_empty, Toast.LENGTH_LONG).show();
            return;
        }
        String[] labels = new String[cards.size()];
        for (int i = 0; i < cards.size(); i++) {
            labels[i] = cards.get(i).label();
        }
        if (favoritesDialog != null && favoritesDialog.isShowing()) {
            favoritesDialog.dismiss();
        }
        favoritesDialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.favorites)
                .setItems(labels, (dialog, index) -> openCard(cards.get(index)))
                .show();
    }

    @Override
    protected void onDestroy() {
        if (favoritesDialog != null && favoritesDialog.isShowing()) {
            favoritesDialog.dismiss();
        }
        favoritesDialog = null;
        super.onDestroy();
    }
}
