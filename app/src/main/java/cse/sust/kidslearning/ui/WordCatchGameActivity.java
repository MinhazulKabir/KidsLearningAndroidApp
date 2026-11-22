package cse.sust.kidslearning.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import cse.sust.kidslearning.R;
import cse.sust.kidslearning.data.LearningRepository;
import cse.sust.kidslearning.databinding.ActivityWordCatchGameBinding;
import cse.sust.kidslearning.util.FontHelper;
import cse.sust.kidslearning.util.SoundPlayer;
import cse.sust.kidslearning.util.WindowInsetsHelper;

/**
 * Unified, frame-rate independent Word Catcher game supporting both English and Bangla modes.
 * Fixes timer leaks, deprecated Display APIs, array bounds bugs, and uneven hitboxes from 2016.
 */
public class WordCatchGameActivity extends AppCompatActivity {

    private static final String EXTRA_IS_BANGLA = "extra_is_bangla";
    private static final long FRAME_INTERVAL_MS = 16L; // ~60 FPS
    private static final float MAX_DELTA_SECONDS = 0.05f;
    private static final float PLAYER_SPEED_HEIGHT_RATIO = 0.72f;
    private static final float MAX_DIFFICULTY_MULTIPLIER = 1.65f;

    private ActivityWordCatchGameBinding binding;
    private SoundPlayer soundPlayer;
    private boolean isBangla;
    private String[] correctWords;
    private String[] wrongWords;

    private final Random random = new Random();
    private final List<FloatingWord> floatingWords = new ArrayList<>();
    private final RectF playerRect = new RectF();
    private final RectF wordRect = new RectF();
    private final Handler gameHandler = new Handler(Looper.getMainLooper());

    private boolean isGameStarted;
    private boolean isGameRunning;
    private boolean isGameOver;
    private boolean isHoldingUp;

    private int score;
    private float playerY;
    private float hitPaddingPx;
    private long lastFrameTimeMs;

    private final Runnable gameLoop = new Runnable() {
        @Override
        public void run() {
            if (!isGameRunning || isGameOver) {
                return;
            }
            long now = SystemClock.uptimeMillis();
            float dt = Math.min(MAX_DELTA_SECONDS, Math.max(0.001f, (now - lastFrameTimeMs) / 1000f));
            lastFrameTimeMs = now;

            updateGame(dt);
            if (!isGameOver && isGameRunning) {
                gameHandler.postDelayed(this, FRAME_INTERVAL_MS);
            }
        }
    };

    public static Intent createIntent(@NonNull Context context, boolean isBangla) {
        Intent intent = new Intent(context, WordCatchGameActivity.class);
        intent.putExtra(EXTRA_IS_BANGLA, isBangla);
        return intent;
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWordCatchGameBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowInsetsHelper.setupEdgeToEdge(this, binding.rootLayout, binding.gameHud, null);

        isBangla = getIntent().getBooleanExtra(EXTRA_IS_BANGLA, false);
        correctWords = LearningRepository.getQuizCorrectWords(isBangla);
        wrongWords = LearningRepository.getQuizWrongWords(isBangla);
        soundPlayer = new SoundPlayer(this);
        hitPaddingPx = 8f * getResources().getDisplayMetrics().density;

        configureLabels();
        setupFloatingWords();

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnStartGame.setOnClickListener(v -> startGame());

        binding.gameFrame.setOnTouchListener((v, event) -> {
            if (!isGameStarted || isGameOver) {
                return false;
            }
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                isHoldingUp = true;
                return true;
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                isHoldingUp = false;
                return true;
            }
            return true;
        });
    }

    private void configureLabels() {
        int bestScore = LearningRepository.getHighScore(this, isBangla);
        updateScoreHud();
        binding.tvBestScore.setText(getString(isBangla ? R.string.best_score_bn : R.string.best_score_en, bestScore));
        binding.tvStartTitle.setText(isBangla ? R.string.game_title_bn : R.string.game_title_en);
        binding.tvStartGuide.setText(isBangla ? R.string.game_guide_bn : R.string.game_guide_en);
        binding.btnStartGame.setText(isBangla ? R.string.game_start_bn : R.string.game_start_en);
        binding.tvHoldHint.setText(isBangla ? R.string.game_hint_hold_bn : R.string.game_hint_hold_en);

        if (isBangla) {
            FontHelper.applyBanglaFont(
                    binding.tvScore,
                    binding.tvBestScore,
                    binding.tvStartTitle,
                    binding.tvStartGuide,
                    binding.btnStartGame,
                    binding.tvHoldHint,
                    binding.tvWordCorrect1,
                    binding.tvWordCorrect2,
                    binding.tvWordWrong
            );
        }
    }

    private void setupFloatingWords() {
        floatingWords.clear();
        floatingWords.add(new FloatingWord(binding.tvWordCorrect1, 0.30f, 10, false));
        floatingWords.add(new FloatingWord(binding.tvWordCorrect2, 0.40f, 15, false));
        floatingWords.add(new FloatingWord(binding.tvWordWrong, 0.34f, 0, true));
    }

    private void startGame() {
        int frameWidth = binding.gameFrame.getWidth();
        int frameHeight = binding.gameFrame.getHeight();
        if (frameWidth <= 0 || frameHeight <= 0) {
            binding.gameFrame.post(this::startGame);
            return;
        }

        isGameStarted = true;
        isGameOver = false;
        isHoldingUp = false;
        score = 0;
        updateScoreHud();

        binding.startOverlay.setVisibility(View.GONE);
        binding.tvHoldHint.setVisibility(View.VISIBLE);

        playerY = (frameHeight - binding.ivPlayer.getHeight()) / 2f;
        binding.ivPlayer.setY(playerY);

        // Stagger the initial horizontal positions cleanly off the right edge
        float[] initialOffsets = {0.15f, 0.62f, 1.05f};
        for (int i = 0; i < floatingWords.size(); i++) {
            FloatingWord word = floatingWords.get(i);
            word.view.setVisibility(View.VISIBLE);
            respawnWord(word, frameWidth, frameHeight, frameWidth * initialOffsets[i]);
        }

        resumeGameLoop();
    }

    private void updateGame(float dt) {
        int frameWidth = binding.gameFrame.getWidth();
        int frameHeight = binding.gameFrame.getHeight();
        if (frameWidth <= 0 || frameHeight <= 0) {
            return;
        }

        // Move player mascot smoothly within arena bounds
        float playerSpeed = frameHeight * PLAYER_SPEED_HEIGHT_RATIO;
        playerY += (isHoldingUp ? -playerSpeed : playerSpeed) * dt;
        float maxPlayerY = Math.max(0f, frameHeight - binding.ivPlayer.getHeight());
        playerY = Math.max(0f, Math.min(playerY, maxPlayerY));
        binding.ivPlayer.setY(playerY);

        // Compute forgiving player hitbox
        float pLeft = binding.ivPlayer.getX() + hitPaddingPx;
        float pTop = playerY + hitPaddingPx;
        float pRight = binding.ivPlayer.getX() + binding.ivPlayer.getWidth() - hitPaddingPx;
        float pBottom = playerY + binding.ivPlayer.getHeight() - hitPaddingPx;
        playerRect.set(pLeft, pTop, pRight, pBottom);

        // Gently scale speed with score for fun progression
        float difficultyBoost = Math.min(MAX_DIFFICULTY_MULTIPLIER, 1.0f + (score / 250f));

        for (FloatingWord word : floatingWords) {
            word.x -= frameWidth * word.speedWidthRatio * difficultyBoost * dt;

            int wordWidth = word.view.getWidth() > 0 ? word.view.getWidth() : word.measuredWidth;
            int wordHeight = word.view.getHeight() > 0 ? word.view.getHeight() : word.measuredHeight;

            if (word.x + wordWidth < 0) {
                respawnWord(word, frameWidth, frameHeight, randomExtraOffset(frameWidth));
                continue;
            }

            word.view.setX(word.x);
            word.view.setY(word.y);

            wordRect.set(
                    word.x + hitPaddingPx * 0.5f,
                    word.y + hitPaddingPx * 0.5f,
                    word.x + wordWidth - hitPaddingPx * 0.5f,
                    word.y + wordHeight - hitPaddingPx * 0.5f
            );

            if (RectF.intersects(playerRect, wordRect)) {
                if (word.isWrong) {
                    handleGameOver();
                    return;
                } else {
                    score += word.points;
                    soundPlayer.playHitSound();
                    updateScoreHud();
                    pulseScoreView();
                    respawnWord(word, frameWidth, frameHeight, randomExtraOffset(frameWidth));
                }
            }
        }
    }

    private void respawnWord(
            @NonNull FloatingWord word,
            int frameWidth,
            int frameHeight,
            float extraOffsetX
    ) {
        String[] pool = word.isWrong ? wrongWords : correctWords;
        word.view.setText(pool[random.nextInt(pool.length)]);
        word.view.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);

        word.measuredWidth = word.view.getMeasuredWidth();
        word.measuredHeight = word.view.getMeasuredHeight();
        int verticalMargin = (int) (18f * getResources().getDisplayMetrics().density);
        int bottomSafeMargin = (int) (54f * getResources().getDisplayMetrics().density);
        int availableHeight = Math.max(1, frameHeight - word.measuredHeight - verticalMargin - bottomSafeMargin);

        word.x = frameWidth + extraOffsetX;
        word.y = verticalMargin + random.nextInt(availableHeight);
        word.view.setX(word.x);
        word.view.setY(word.y);
    }

    private float randomExtraOffset(int frameWidth) {
        return frameWidth * (0.08f + random.nextFloat() * 0.45f);
    }

    private void handleGameOver() {
        isGameOver = true;
        pauseGameLoop();
        soundPlayer.playOverSound();

        startActivity(GameResultActivity.createIntent(this, score, isBangla));
        finish();
    }

    private void updateScoreHud() {
        binding.tvScore.setText(getString(isBangla ? R.string.game_score_bn : R.string.game_score_en, score));
    }

    private void pulseScoreView() {
        binding.tvScore.animate().cancel();
        binding.tvScore.setScaleX(1.16f);
        binding.tvScore.setScaleY(1.16f);
        binding.tvScore.animate().scaleX(1f).scaleY(1f).setDuration(140).start();
    }

    private void resumeGameLoop() {
        if (!isGameRunning && isGameStarted && !isGameOver) {
            isGameRunning = true;
            lastFrameTimeMs = SystemClock.uptimeMillis();
            gameHandler.post(gameLoop);
        }
    }

    private void pauseGameLoop() {
        isGameRunning = false;
        isHoldingUp = false;
        gameHandler.removeCallbacks(gameLoop);
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumeGameLoop();
    }

    @Override
    protected void onPause() {
        pauseGameLoop();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        pauseGameLoop();
        if (soundPlayer != null) {
            soundPlayer.release();
        }
        super.onDestroy();
    }

    private static final class FloatingWord {
        final TextView view;
        final float speedWidthRatio;
        final int points;
        final boolean isWrong;
        float x;
        float y;
        int measuredWidth;
        int measuredHeight;

        FloatingWord(@NonNull TextView view, float speedWidthRatio, int points, boolean isWrong) {
            this.view = view;
            this.speedWidthRatio = speedWidthRatio;
            this.points = points;
            this.isWrong = isWrong;
        }
    }
}
