package cse.sust.kidslearning.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import cse.sust.kidslearning.R;
import cse.sust.kidslearning.data.LearningRepository;
import cse.sust.kidslearning.data.LearningRepository.Category;
import cse.sust.kidslearning.data.PictureRound;
import cse.sust.kidslearning.databinding.ActivityPictureQuizBinding;
import cse.sust.kidslearning.model.LearningItem;
import cse.sust.kidslearning.util.FontHelper;
import cse.sust.kidslearning.util.Illustrations;
import cse.sust.kidslearning.util.SoundPlayer;
import cse.sust.kidslearning.util.WindowInsetsHelper;

public final class PictureQuizActivity extends AppCompatActivity {
    private static final Category[] QUIZ_CATEGORIES = {
            Category.ENGLISH_ALPHABET,
            Category.BANGLA_VOWELS,
            Category.BANGLA_CONSONANTS,
            Category.NUMBERS
    };

    private ActivityPictureQuizBinding binding;
    private TextView[] answers;
    private SoundPlayer soundPlayer;
    private AlertDialog activeDialog;
    private Category category;
    private PictureRound round;
    private boolean isBanglaLocale;
    private boolean muted;
    private long seed;
    private int question;
    private int score;
    private int selected = -1;
    private boolean newBest;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        binding = ActivityPictureQuizBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.setupEdgeToEdge(this, binding.rootLayout);
        soundPlayer = new SoundPlayer(this);
        isBanglaLocale = "bn".equals(
                getResources().getConfiguration().getLocales().get(0).getLanguage());

        muted = LearningRepository.isGameMuted(this);
        updateSoundButton();
        binding.btnSound.setOnClickListener(v -> {
            muted = !muted;
            LearningRepository.setGameMuted(this, muted);
            updateSoundButton();
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmExitIfInProgress();
            }
        });
        binding.btnBack.setOnClickListener(v -> confirmExitIfInProgress());

        answers = new TextView[]{binding.first, binding.second, binding.third};
        for (int i = 0; i < answers.length; i++) {
            int index = i;
            answers[i].setOnClickListener(v -> {
                if (selected != -1) return;
                selected = index;
                boolean isCorrect = correct(index);
                if (isCorrect) {
                    score++;
                }
                if (!muted) {
                    if (isCorrect) {
                        soundPlayer.playHitSound();
                    } else {
                        soundPlayer.playOverSound();
                    }
                }
                render();
            });
        }
        binding.next.setOnClickListener(v -> {
            if (question == PictureRound.SIZE) {
                chooseCategory();
            } else if (selected != -1) {
                question++;
                selected = -1;
                if (question == PictureRound.SIZE) {
                    newBest = LearningRepository.savePictureHighScoreIfBetter(this, category, score);
                }
                render();
            }
        });
        if (state == null || !state.containsKey("category")) {
            chooseCategory();
        } else {
            question = state.getInt("question");
            score = state.getInt("score");
            selected = state.getInt("selected");
            newBest = state.getBoolean("newBest", false);
            load(Category.valueOf(state.getString("category")), state.getLong("seed"));
        }
    }

    private void updateSoundButton() {
        binding.btnSound.setImageResource(muted ? R.drawable.ic_muted : R.drawable.ic_volume);
        binding.btnSound.setContentDescription(getString(muted ? R.string.unmute : R.string.mute));
    }

    private void confirmExitIfInProgress() {
        boolean inProgress = round != null && question < PictureRound.SIZE && (question > 0 || selected >= 0);
        if (!inProgress) {
            finish();
            return;
        }
        dismissActiveDialog();
        activeDialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.exit_confirm_title)
                .setMessage(R.string.exit_confirm_message)
                .setPositiveButton(R.string.exit_confirm_leave, (dialog, which) -> finish())
                .setNegativeButton(R.string.exit_confirm_stay, null)
                .show();
    }

    private void chooseCategory() {
        String[] titles = {
                getString(R.string.title_english_alphabet),
                getString(R.string.title_bangla_vowels),
                getString(R.string.title_bangla_consonants),
                getString(R.string.title_numbers)
        };
        dismissActiveDialog();
        activeDialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.choose_set)
                .setItems(titles, (dialog, index) -> {
                    question = score = 0;
                    selected = -1;
                    newBest = false;
                    load(QUIZ_CATEGORIES[index], System.nanoTime());
                })
                .setOnCancelListener(dialog -> {
                    if (round == null) finish();
                })
                .show();
    }

    private void dismissActiveDialog() {
        if (activeDialog != null && activeDialog.isShowing()) {
            activeDialog.dismiss();
        }
        activeDialog = null;
    }

    private String displayWord(LearningItem item) {
        if (category == Category.NUMBERS && isBanglaLocale
                && item.getSubtitle() != null && !item.getSubtitle().isEmpty()) {
            return item.getSubtitle();
        }
        return item.getWord();
    }

    private void load(Category category, long seed) {
        this.category = category;
        this.seed = seed;
        round = new PictureRound(category, seed);
        boolean useBanglaFontForAnswers = category == Category.BANGLA_VOWELS
                || category == Category.BANGLA_CONSONANTS
                || (category == Category.NUMBERS && isBanglaLocale);
        if (useBanglaFontForAnswers) {
            FontHelper.applyBanglaFont(answers);
        } else {
            FontHelper.resetToDefaultFont(answers);
        }
        if (isBanglaLocale) {
            FontHelper.applyBanglaFont(binding.prompt);
        } else {
            FontHelper.resetToDefaultFont(binding.prompt);
        }
        render();
    }

    private boolean correct(int answer) {
        return round.options(question).get(answer).equals(round.target(question));
    }

    private void render() {
        boolean done = question == PictureRound.SIZE;
        if (done) {
            Illustrations.clear(binding.picture);
            binding.picture.setImageResource(R.drawable.explorer);
        } else {
            Illustrations.show(binding.picture, round.target(question).getImageRes());
        }
        binding.status.setText(done ? getString(R.string.picture_score, score, PictureRound.SIZE)
                : getString(R.string.progress_format, question + 1, PictureRound.SIZE));
        binding.prompt.setText(done
                ? getString(newBest && score > 0 ? R.string.result_new_best : R.string.quiz_picture_title)
                : selected < 0 ? getString(R.string.picture_prompt)
                : correct(selected) ? getString(R.string.picture_correct)
                : getString(R.string.picture_answer, displayWord(round.target(question))));
        for (int i = 0; i < answers.length; i++) {
            TextView answer = answers[i];
            answer.setVisibility(done ? View.GONE : View.VISIBLE);
            if (done) continue;
            answer.setText(displayWord(round.options(question).get(i)));
            answer.setEnabled(selected < 0);
            answer.setBackgroundResource(selected < 0 ? R.drawable.bg_glass
                    : correct(i) ? R.drawable.bg_grad_correct
                    : selected == i ? R.drawable.bg_grad_wrong : R.drawable.bg_glass);
        }
        binding.next.setVisibility(done || selected >= 0 ? View.VISIBLE : View.INVISIBLE);
        binding.next.setText(done ? R.string.again : R.string.action_next);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        if (category != null) {
            state.putString("category", category.name());
            state.putLong("seed", seed);
            state.putInt("question", question);
            state.putInt("score", score);
            state.putInt("selected", selected);
            state.putBoolean("newBest", newBest);
        }
    }

    @Override
    protected void onDestroy() {
        dismissActiveDialog();
        if (soundPlayer != null) {
            soundPlayer.release();
        }
        super.onDestroy();
    }
}
