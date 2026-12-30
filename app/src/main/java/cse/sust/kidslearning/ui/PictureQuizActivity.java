package cse.sust.kidslearning.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import cse.sust.kidslearning.R;
import cse.sust.kidslearning.data.LearningRepository.Category;
import cse.sust.kidslearning.data.PictureRound;
import cse.sust.kidslearning.databinding.ActivityPictureQuizBinding;
import cse.sust.kidslearning.util.Illustrations;
import cse.sust.kidslearning.util.WindowInsetsHelper;

public final class PictureQuizActivity extends AppCompatActivity {
    private ActivityPictureQuizBinding binding;
    private TextView[] answers;
    private Category category;
    private PictureRound round;
    private long seed;
    private int question;
    private int score;
    private int selected = -1;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        binding = ActivityPictureQuizBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.setupEdgeToEdge(this, binding.rootLayout);
        binding.btnBack.setOnClickListener(v -> finish());
        answers = new TextView[]{binding.first, binding.second, binding.third};
        for (int i = 0; i < answers.length; i++) {
            int index = i;
            answers[i].setOnClickListener(v -> {
                if (selected != -1) return;
                selected = index;
                if (correct(index)) score++;
                render();
            });
        }
        binding.next.setOnClickListener(v -> {
            if (question == PictureRound.SIZE) {
                chooseCategory();
            } else if (selected != -1) {
                question++;
                selected = -1;
                render();
            }
        });
        if (state == null || !state.containsKey("category")) {
            chooseCategory();
        } else {
            question = state.getInt("question");
            score = state.getInt("score");
            selected = state.getInt("selected");
            load(Category.valueOf(state.getString("category")), state.getLong("seed"));
        }
    }

    private void chooseCategory() {
        String[] titles = {getString(R.string.title_english_alphabet),
                getString(R.string.title_bangla_vowels), getString(R.string.title_bangla_consonants),
                getString(R.string.title_numbers)};
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.choose_set)
                .setItems(titles, (dialog, index) -> {
                    question = score = 0;
                    selected = -1;
                    load(Category.values()[index], System.nanoTime());
                })
                .setOnCancelListener(dialog -> { if (round == null) finish(); })
                .show();
    }

    private void load(Category category, long seed) {
        this.category = category;
        this.seed = seed;
        round = new PictureRound(category, seed);
        render();
    }

    private boolean correct(int answer) {
        return round.options(question).get(answer) == round.target(question);
    }

    private void render() {
        boolean done = question == PictureRound.SIZE;
        if (done) {
            binding.picture.setTag(null);
            binding.picture.setImageResource(R.drawable.explorer);
        } else {
            Illustrations.show(binding.picture, round.target(question).getImageRes());
        }
        binding.status.setText(done ? getString(R.string.picture_score, score, PictureRound.SIZE)
                : getString(R.string.progress_format, question + 1, PictureRound.SIZE));
        binding.prompt.setText(done ? getString(R.string.quiz_picture_title)
                : selected < 0 ? getString(R.string.picture_prompt)
                : correct(selected) ? getString(R.string.picture_correct)
                : getString(R.string.picture_answer, round.target(question).getWord()));
        for (int i = 0; i < answers.length; i++) {
            TextView answer = answers[i];
            answer.setVisibility(done ? View.GONE : View.VISIBLE);
            if (done) continue;
            answer.setText(round.options(question).get(i).getWord());
            answer.setEnabled(selected < 0);
            answer.setBackgroundResource(selected < 0 ? R.drawable.bg_glass
                    : correct(i) ? R.drawable.bg_grad_bangla_vowel
                    : selected == i ? R.drawable.bg_grad_alphabet : R.drawable.bg_glass);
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
        }
    }
}
