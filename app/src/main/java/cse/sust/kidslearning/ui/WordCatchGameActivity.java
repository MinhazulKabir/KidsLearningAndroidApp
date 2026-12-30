package cse.sust.kidslearning.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Collections;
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
 */
public class WordCatchGameActivity extends AppCompatActivity {

    private static final String EXTRA_IS_BANGLA = "extra_is_bangla";
    private static final String STATE_STARTED = "started";
    private static final String STATE_SCORE = "score";
    private static final String STATE_PLAYER_Y_RATIO = "player_y_ratio";
    private static final String STATE_GAME_OVER = "game_over";
    private static final String STATE_GAME_OVER_CORRECTION = "game_over_correction";
    private static final float MAX_DELTA_SECONDS = 0.05f;
    private static final float PLAYER_SPEED_HEIGHT_RATIO = 0.72f;
    private static final float MAX_DIFFICULTY_MULTIPLIER = 1.65f;
    private static final long GAME_OVER_TRANSITION_MS = 420L;
    static final int LANE_COUNT = 4;

    private ActivityWordCatchGameBinding binding;
    private SoundPlayer soundPlayer;
    private AlertDialog exitDialog;
    private boolean isBangla;
    private boolean isBanglaLocale;
    private String[] correctWords;
    private String[] wrongWords;

    private final Random random = new Random();
    private final List<FloatingWord> floatingWords = new ArrayList<>();
    private final RectF playerRect = new RectF();
    private final RectF wordRect = new RectF();
    private boolean muted;

    private boolean isGameStarted;
    private boolean isGameRunning;
    private boolean isGameOver;
    private boolean isHoldingUp;
    private boolean restoredFromState;

    private int score;
    private float playerY;
    private float restoredPlayerYRatio = -1f;
    private float hitPaddingPx;
    private int verticalMarginPx;
    private int bottomSafeMarginPx;
    private long lastFrameTimeMs;
    private String pendingCorrection;
    private Runnable pendingGameOverTransition;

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
                binding.gameFrame.postOnAnimation(this);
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
        isBangla = getIntent().getBooleanExtra(EXTRA_IS_BANGLA, false);
        isBanglaLocale = "bn".equals(
                getResources().getConfiguration().getLocales().get(0).getLanguage());

        if (savedInstanceState != null && savedInstanceState.getBoolean(STATE_GAME_OVER, false)) {
            int finalScore = savedInstanceState.getInt(STATE_SCORE, 0);
            String correction = savedInstanceState.getString(STATE_GAME_OVER_CORRECTION, "");
            startActivity(GameResultActivity.createIntent(this, finalScore, isBangla, correction));
            finish();
            return;
        }

        binding = ActivityWordCatchGameBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowInsetsHelper.setupEdgeToEdge(this, binding.rootLayout);

        correctWords = LearningRepository.getQuizCorrectWords(isBangla);
        wrongWords = LearningRepository.getQuizWrongWords(isBangla);
        soundPlayer = new SoundPlayer(this);

        float density = getResources().getDisplayMetrics().density;
        hitPaddingPx = 8f * density;
        verticalMarginPx = (int) (18f * density);
        bottomSafeMarginPx = (int) (54f * density);

        muted = LearningRepository.isGameMuted(this);
        updateSoundButton();
        binding.btnSound.setOnClickListener(v -> {
            muted = !muted;
            LearningRepository.setGameMuted(this, muted);
            updateSoundButton();
        });

        if (savedInstanceState != null) {
            score = savedInstanceState.getInt(STATE_SCORE, 0);
            restoredFromState = savedInstanceState.getBoolean(STATE_STARTED, false);
            restoredPlayerYRatio = savedInstanceState.getFloat(STATE_PLAYER_Y_RATIO, -1f);
        }

        configureLabels();
        setupFloatingWords();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmExitIfPlaying();
            }
        });
        binding.btnBack.setOnClickListener(v -> confirmExitIfPlaying());
        binding.btnPauseGame.setOnClickListener(v -> showPause());
        binding.btnStartGame.setOnClickListener(v -> {
            if (isGameStarted) {
                binding.startOverlay.setVisibility(View.GONE);
                binding.btnPauseGame.setVisibility(View.VISIBLE);
                resumeGameLoop();
            } else {
                startGame();
            }
        });
        if (restoredFromState) {
            binding.btnStartGame.setText(R.string.game_resume);
        }

        binding.gameFrame.setOnTouchListener((v, event) -> {
            if (!isGameRunning || isGameOver) {
                return false;
            }
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                isHoldingUp = true;
                return true;
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                isHoldingUp = false;
                return true;
            } else if (action == MotionEvent.ACTION_POINTER_UP) {
                if (event.getPointerCount() <= 1) {
                    isHoldingUp = false;
                }
                return true;
            }
            return true;
        });
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (isGameRunning && !isGameOver && isControlKey(keyCode)) {
            isHoldingUp = true;
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (isGameRunning && !isGameOver && isControlKey(keyCode)) {
            isHoldingUp = false;
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }

    private static boolean isControlKey(int keyCode) {
        return keyCode == KeyEvent.KEYCODE_SPACE
                || keyCode == KeyEvent.KEYCODE_DPAD_UP
                || keyCode == KeyEvent.KEYCODE_ENTER;
    }

    private void confirmExitIfPlaying() {
        if ((!isGameStarted && !restoredFromState) || isGameOver) {
            finish();
            return;
        }
        if (isGameRunning) {
            showPause();
        }
        if (exitDialog != null && exitDialog.isShowing()) {
            exitDialog.dismiss();
        }
        exitDialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.exit_confirm_title)
                .setMessage(R.string.exit_confirm_message)
                .setPositiveButton(R.string.exit_confirm_leave, (dialog, which) -> finish())
                .setNegativeButton(R.string.exit_confirm_stay, null)
                .show();
    }

    private void updateSoundButton() {
        binding.btnSound.setImageResource(muted ? R.drawable.ic_muted : R.drawable.ic_volume);
        binding.btnSound.setContentDescription(getString(muted ? R.string.unmute : R.string.mute));
    }

    private void showPause() {
        pauseGameLoop();
        binding.btnPauseGame.setVisibility(View.INVISIBLE);
        binding.btnStartGame.setText(R.string.game_resume);
        binding.startOverlay.setVisibility(View.VISIBLE);
    }

    private void configureLabels() {
        int bestScore = LearningRepository.getHighScore(this, isBangla);
        updateScoreHud();
        binding.tvBestScore.setText(getString(R.string.best_score_format, bestScore));
        binding.tvStartTitle.setText(isBangla ? R.string.quiz_bangla_title : R.string.quiz_english_title);
        binding.tvStartGuide.setText(R.string.game_guide);
        binding.btnStartGame.setText(R.string.game_start);
        binding.tvHoldHint.setText(R.string.game_hint_hold);

        if (isBanglaLocale) {
            FontHelper.applyBanglaFont(
                    binding.tvScore,
                    binding.tvBestScore,
                    binding.tvStartTitle,
                    binding.tvStartGuide,
                    binding.btnStartGame,
                    binding.tvHoldHint
            );
        } else if (isBangla) {
            FontHelper.applyBanglaFont(binding.tvStartTitle);
        }

        if (isBangla) {
            FontHelper.applyBanglaFont(
                    binding.tvWordCorrect1,
                    binding.tvWordCorrect2,
                    binding.tvWordWrong
            );
        }
    }

    private void setupFloatingWords() {
        floatingWords.clear();
        floatingWords.add(new FloatingWord(binding.tvWordCorrect1, 0.30f, 10, false, 0));
        floatingWords.add(new FloatingWord(binding.tvWordCorrect2, 0.40f, 15, false, 1));
        floatingWords.add(new FloatingWord(binding.tvWordWrong, 0.34f, 0, true, 2));
    }

    private void startGame() {
        int frameWidth = binding.gameFrame.getWidth();
        int frameHeight = binding.gameFrame.getHeight();
        if (frameWidth <= 0 || frameHeight <= 0) {
            binding.gameFrame.post(this::startGame);
            return;
        }

        isGameStarted = true;
        restoredFromState = false;
        isGameOver = false;
        isHoldingUp = false;
        binding.btnPauseGame.setVisibility(View.VISIBLE);
        updateScoreHud();

        binding.startOverlay.setVisibility(View.GONE);
        binding.tvHoldHint.setVisibility(View.VISIBLE);

        float maxPlayerY = Math.max(0f, frameHeight - binding.ivPlayer.getHeight());
        if (restoredPlayerYRatio >= 0f && restoredPlayerYRatio <= 1f) {
            playerY = maxPlayerY * restoredPlayerYRatio;
            restoredPlayerYRatio = -1f;
        } else {
            playerY = maxPlayerY / 2f;
        }
        binding.ivPlayer.setY(playerY);

        // Assign distinct shuffled vertical lanes from 4 lanes so words never overlap
        // and can dynamically switch to unoccupied lanes on every respawn.
        List<Integer> lanes = new ArrayList<>();
        for (int i = 0; i < LANE_COUNT; i++) {
            lanes.add(i);
        }
        Collections.shuffle(lanes, random);

        float[] initialOffsets = {0.15f, 0.62f, 1.05f};
        for (int i = 0; i < floatingWords.size(); i++) {
            FloatingWord word = floatingWords.get(i);
            word.lane = lanes.get(i);
            word.view.setVisibility(View.VISIBLE);
            respawnWord(word, frameWidth, frameHeight, frameWidth * initialOffsets[i], false);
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

            int wordWidth = word.measuredWidth > 0 ? word.measuredWidth : word.view.getWidth();
            int wordHeight = word.measuredHeight > 0 ? word.measuredHeight : word.view.getHeight();

            if (word.x + wordWidth < 0) {
                respawnWord(word, frameWidth, frameHeight, randomExtraOffset(frameWidth), true);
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
                    handleGameOver(word.index);
                    return;
                } else {
                    score += word.points;
                    if (!muted) soundPlayer.playHitSound();
                    updateScoreHud();
                    pulseScoreView();
                    respawnWord(word, frameWidth, frameHeight, randomExtraOffset(frameWidth), true);
                }
            }
        }
    }

    private void respawnWord(
            @NonNull FloatingWord word,
            int frameWidth,
            int frameHeight,
            float extraOffsetX,
            boolean reassignLane
    ) {
        if (reassignLane) {
            word.lane = pickRespawnLane(word);
        }
        String[] pool = word.isWrong ? wrongWords : correctWords;
        word.index = pickDistinctWordIndex(word, pool.length);
        word.view.setText(pool[word.index]);
        word.view.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);

        word.measuredWidth = word.view.getMeasuredWidth();
        word.measuredHeight = word.view.getMeasuredHeight();

        int usableHeight = Math.max(word.measuredHeight * LANE_COUNT, frameHeight - verticalMarginPx - bottomSafeMarginPx);
        float laneHeight = (float) usableHeight / LANE_COUNT;
        float laneTop = verticalMarginPx + word.lane * laneHeight;
        int jitterRange = Math.max(1, (int) (laneHeight - word.measuredHeight));
        float maxAllowedY = Math.max(verticalMarginPx, frameHeight - bottomSafeMarginPx - word.measuredHeight);

        word.x = frameWidth + extraOffsetX;
        word.y = Math.min(laneTop + random.nextInt(jitterRange), maxAllowedY);
        word.view.setX(word.x);
        word.view.setY(word.y);
    }

    /**
     * Picks a vertical lane not currently used by any other floating word, favoring a lane
     * different from the word's previous lane so wrong words cannot be camped.
     */
    private int pickRespawnLane(@NonNull FloatingWord word) {
        boolean[] occupied = new boolean[LANE_COUNT];
        for (FloatingWord other : floatingWords) {
            if (other != word && other.lane >= 0 && other.lane < LANE_COUNT) {
                occupied[other.lane] = true;
            }
        }
        List<Integer> differentFree = new ArrayList<>();
        for (int lane = 0; lane < LANE_COUNT; lane++) {
            if (!occupied[lane] && lane != word.lane) {
                differentFree.add(lane);
            }
        }
        if (!differentFree.isEmpty()) {
            return differentFree.get(random.nextInt(differentFree.size()));
        }
        return word.lane;
    }

    int getWrongWordLaneForTest() {
        for (FloatingWord word : floatingWords) {
            if (word.isWrong) return word.lane;
        }
        return -1;
    }

    void triggerWrongWordRespawnForTest() {
        int frameWidth = Math.max(400, binding.gameFrame.getWidth());
        int frameHeight = Math.max(600, binding.gameFrame.getHeight());
        for (FloatingWord word : floatingWords) {
            if (word.isWrong) {
                respawnWord(word, frameWidth, frameHeight, 0f, true);
                return;
            }
        }
    }

    private int pickDistinctWordIndex(@NonNull FloatingWord word, int poolLength) {
        int picked = random.nextInt(poolLength);
        if (word.isWrong || poolLength <= 1) {
            return picked;
        }
        for (int attempt = 0; attempt < 6; attempt++) {
            boolean duplicate = false;
            for (FloatingWord other : floatingWords) {
                if (other != word && !other.isWrong && other.index == picked) {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate) return picked;
            picked = random.nextInt(poolLength);
        }
        return picked;
    }

    private float randomExtraOffset(int frameWidth) {
        return frameWidth * (0.08f + random.nextFloat() * 0.45f);
    }

    private void handleGameOver(int index) {
        isGameOver = true;
        pauseGameLoop();
        binding.btnPauseGame.setVisibility(View.INVISIBLE);
        if (!muted) soundPlayer.playOverSound();

        pendingCorrection = getString(R.string.correction, wrongWords[index], correctWords[index]);
        pendingGameOverTransition = () -> {
            if (isFinishing() || isDestroyed()) return;
            startActivity(GameResultActivity.createIntent(this, score, isBangla, pendingCorrection));
            finish();
        };
        binding.gameFrame.postDelayed(pendingGameOverTransition, GAME_OVER_TRANSITION_MS);
    }

    private void updateScoreHud() {
        binding.tvScore.setText(getString(R.string.game_score, score));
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
            binding.gameFrame.postOnAnimation(gameLoop);
        }
    }

    private void pauseGameLoop() {
        isGameRunning = false;
        isHoldingUp = false;
        if (binding != null) {
            binding.gameFrame.removeCallbacks(gameLoop);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_GAME_OVER, isGameOver);
        if (pendingCorrection != null) {
            outState.putString(STATE_GAME_OVER_CORRECTION, pendingCorrection);
        }
        outState.putBoolean(STATE_STARTED, isGameStarted || restoredFromState);
        outState.putInt(STATE_SCORE, score);
        int frameHeight = binding != null ? binding.gameFrame.getHeight() : 0;
        int playerHeight = binding != null ? binding.ivPlayer.getHeight() : 0;
        float maxPlayerY = frameHeight - playerHeight;
        if (maxPlayerY > 0f && isGameStarted) {
            outState.putFloat(STATE_PLAYER_Y_RATIO, Math.max(0f, Math.min(1f, playerY / maxPlayerY)));
        }
    }

    @Override
    protected void onPause() {
        if (isGameRunning) showPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        pauseGameLoop();
        if (pendingGameOverTransition != null && binding != null) {
            binding.gameFrame.removeCallbacks(pendingGameOverTransition);
            pendingGameOverTransition = null;
        }
        if (exitDialog != null && exitDialog.isShowing()) {
            exitDialog.dismiss();
        }
        exitDialog = null;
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
        int lane;
        int index = -1;
        float x;
        float y;
        int measuredWidth;
        int measuredHeight;

        FloatingWord(@NonNull TextView view, float speedWidthRatio, int points, boolean isWrong, int lane) {
            this.view = view;
            this.speedWidthRatio = speedWidthRatio;
            this.points = points;
            this.isWrong = isWrong;
            this.lane = lane;
        }
    }
}
