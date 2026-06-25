package com.example.anroid_all_in_one;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.app.AlertDialog;
import android.content.res.Configuration;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.anroid_all_in_one.util.FatigueManager;
import com.example.anroid_all_in_one.util.LeaderboardManager;
import com.example.anroid_all_in_one.util.VibrationManager;
import com.example.anroid_all_in_one.view.ParticleView;
import com.example.anroid_all_in_one.view.RainbowEffectView;
import com.example.anroid_all_in_one.view.SnackItemView;

import java.util.Random;

public class GameFragment extends Fragment {
    private static final long COMBO_TIMEOUT = 2000;
    private static final int RAINBOW_COMBO_THRESHOLD = 3;
    private static final int PARTICLE_COMBO_THRESHOLD = 5;
    private static final int FULLSCREEN_RAINBOW_THRESHOLD = 8;
    private static final int GOLDEN_CAT_THRESHOLD = 15;
    private static final float SNACK_DROP_CHANCE = 0.15f;
    private static final int SNACK_BONUS_SCORE = 5;
    private static final long DOUBLE_SCORE_DURATION = 10000;
    private static final int TRANSFORM_MIN_CLICKS = 10;
    private static final int TRANSFORM_MAX_CLICKS = 20;
    private static final float CRIT_MESSAGE_CHANCE = 0.2f;

    private ImageView catImageView;
    private TextView scoreTextView;
    private TextView highScoreTextView;
    private TextView comboTextView;
    private TextView doubleScoreTextView;
    private ParticleView particleView;
    private RainbowEffectView rainbowEffectView;
    private FrameLayout snackContainer;
    private ImageButton nightModeButton;

    private int score = 0;
    private int comboCount = 0;
    private int maxCombo = 0;
    private long lastClickTime = 0;
    private Handler comboHandler = new Handler(Looper.getMainLooper());
    private Runnable comboResetRunnable;
    private Handler doubleScoreHandler = new Handler(Looper.getMainLooper());
    private Runnable doubleScoreEndRunnable;

    private SoundPool soundPool;
    private int meowSoundId;
    private boolean soundLoaded = false;
    private boolean isFragmentVisible = false;
    private boolean isNightMode = false;
    private boolean isDoubleScore = false;

    private VibrationManager vibrationManager;
    private FatigueManager fatigueManager;
    private LeaderboardManager leaderboardManager;
    private Random random = new Random();

    private int[] catForms = {
            R.drawable.ic_cat,
            R.drawable.ic_cat_black,
            R.drawable.ic_cat_kitten,
            R.drawable.ic_cat_funny
    };
    private int currentCatForm = 0;
    private int clicksUntilTransform;

    private String[] critMessages;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_game, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        catImageView = view.findViewById(R.id.cat_image_view);
        scoreTextView = view.findViewById(R.id.score_text_view);
        highScoreTextView = view.findViewById(R.id.high_score_text_view);
        comboTextView = view.findViewById(R.id.combo_text_view);
        doubleScoreTextView = view.findViewById(R.id.double_score_text_view);
        particleView = view.findViewById(R.id.particle_view);
        rainbowEffectView = view.findViewById(R.id.rainbow_effect_view);
        snackContainer = view.findViewById(R.id.snack_container);
        nightModeButton = view.findViewById(R.id.night_mode_button);

        vibrationManager = new VibrationManager(requireContext());
        fatigueManager = new FatigueManager();
        leaderboardManager = new LeaderboardManager(requireContext());

        critMessages = new String[]{
                getString(R.string.crit_message_1),
                getString(R.string.crit_message_2),
                getString(R.string.crit_message_3),
                getString(R.string.crit_message_4),
                getString(R.string.crit_message_5)
        };

        clicksUntilTransform = TRANSFORM_MIN_CLICKS + random.nextInt(TRANSFORM_MAX_CLICKS - TRANSFORM_MIN_CLICKS);

        fatigueManager.setListener(new FatigueManager.OnFatigueStateChangedListener() {
            @Override
            public void onFatigued() {
                catImageView.setImageResource(R.drawable.ic_cat_sleepy);
                Toast.makeText(requireContext(), R.string.fatigue_hint, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onRecovered() {
                catImageView.setImageResource(catForms[currentCatForm]);
            }
        });

        initSoundPool();
        updateHighScoreDisplay();

        catImageView.setOnClickListener(v -> onCatClicked());

        nightModeButton.setOnClickListener(v -> toggleNightMode());

        comboResetRunnable = () -> {
            comboCount = 0;
            updateComboVisibility();
            if (rainbowEffectView != null) {
                rainbowEffectView.fadeOut();
            }
            if (particleView != null) {
                particleView.stopParticles();
            }
        };

        doubleScoreEndRunnable = () -> {
            isDoubleScore = false;
            doubleScoreTextView.setVisibility(View.GONE);
        };

        isFragmentVisible = true;
    }

    private void initSoundPool() {
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(attributes)
                .build();

        soundPool.setOnLoadCompleteListener((soundPool, sampleId, status) -> {
            if (status == 0) {
                soundLoaded = true;
            }
        });

        meowSoundId = soundPool.load(requireContext(), R.raw.meow, 1);
    }

    private void onCatClicked() {
        if (!isFragmentVisible) return;

        vibrationManager.lightClick();
        fatigueManager.onClick();

        long currentTime = System.currentTimeMillis();
        if (currentTime - lastClickTime < COMBO_TIMEOUT) {
            comboCount++;
        } else {
            comboCount = 1;
        }
        lastClickTime = currentTime;

        if (comboCount > maxCombo) {
            maxCombo = comboCount;
        }

        float baseScore = comboCount * fatigueManager.getScoreMultiplier();
        int earnedScore = (int) (baseScore * (isDoubleScore ? 2 : 1));
        score += earnedScore;
        scoreTextView.setText(String.valueOf(score));

        updateComboVisibility();
        playMeowSound();
        animateCatJump();
        checkAndTriggerEffects();
        checkCatTransformation();
        tryDropSnack();
        showCritMessage();

        comboHandler.removeCallbacks(comboResetRunnable);
        comboHandler.postDelayed(comboResetRunnable, COMBO_TIMEOUT);
    }

    private void updateComboVisibility() {
        if (comboCount > 1) {
            comboTextView.setText("Combo x" + comboCount);
            comboTextView.setVisibility(View.VISIBLE);
        } else {
            comboTextView.setVisibility(View.GONE);
        }
    }

    private void playMeowSound() {
        if (soundLoaded && soundPool != null) {
            soundPool.play(meowSoundId, 1.0f, 1.0f, 1, 0, 1.0f);
        }
    }

    private void animateCatJump() {
        PropertyValuesHolder pvhY = PropertyValuesHolder.ofFloat("translationY", -120f, 0f);
        PropertyValuesHolder pvhScaleX = PropertyValuesHolder.ofFloat("scaleX", 1.1f, 1f);
        PropertyValuesHolder pvhScaleY = PropertyValuesHolder.ofFloat("scaleY", 1.1f, 1f);

        ObjectAnimator animator = ObjectAnimator.ofPropertyValuesHolder(catImageView, pvhY, pvhScaleX, pvhScaleY);
        animator.setDuration(500);
        animator.setInterpolator(new OvershootInterpolator(2f));
        animator.setAutoCancel(true);
        animator.start();
    }

    private void checkAndTriggerEffects() {
        if (comboCount >= RAINBOW_COMBO_THRESHOLD && rainbowEffectView != null && !rainbowEffectView.isAnimating()) {
            rainbowEffectView.setVisibility(View.VISIBLE);
            rainbowEffectView.startRainbow();
        }

        if (comboCount >= PARTICLE_COMBO_THRESHOLD && particleView != null) {
            particleView.setVisibility(View.VISIBLE);
            int[] location = new int[2];
            catImageView.getLocationOnScreen(location);
            float centerX = location[0] + catImageView.getWidth() / 2f;
            float centerY = location[1] + catImageView.getHeight() / 2f;
            particleView.startParticles(centerX, centerY);
        }

        if (comboCount == FULLSCREEN_RAINBOW_THRESHOLD) {
            vibrationManager.comboStrong();
            if (rainbowEffectView != null) {
                rainbowEffectView.setVisibility(View.VISIBLE);
                rainbowEffectView.startRainbow();
            }
        }

        if (comboCount == GOLDEN_CAT_THRESHOLD) {
            vibrationManager.critHuge();
            showGoldenCatDialog();
        }
    }

    private void checkCatTransformation() {
        clicksUntilTransform--;
        if (clicksUntilTransform <= 0) {
            currentCatForm = (currentCatForm + 1) % catForms.length;
            catImageView.setImageResource(catForms[currentCatForm]);

            ObjectAnimator scaleX = ObjectAnimator.ofFloat(catImageView, "scaleX", 1f, 0.5f, 1.2f, 1f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(catImageView, "scaleY", 1f, 0.5f, 1.2f, 1f);
            scaleX.setDuration(600);
            scaleY.setDuration(600);
            scaleX.start();
            scaleY.start();

            clicksUntilTransform = TRANSFORM_MIN_CLICKS + random.nextInt(TRANSFORM_MAX_CLICKS - TRANSFORM_MIN_CLICKS);
        }
    }

    private void tryDropSnack() {
        if (random.nextFloat() < SNACK_DROP_CHANCE) {
            dropSnack();
        }
    }

    private void dropSnack() {
        SnackItemView.SnackType[] types = SnackItemView.SnackType.values();
        SnackItemView.SnackType type = types[random.nextInt(types.length)];

        SnackItemView snackView = new SnackItemView(requireContext(), type);

        int snackSize = (int) (48 * getResources().getDisplayMetrics().density);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(snackSize, snackSize);

        int[] catLocation = new int[2];
        catImageView.getLocationOnScreen(catLocation);
        int[] containerLocation = new int[2];
        snackContainer.getLocationOnScreen(containerLocation);

        float startX = catLocation[0] - containerLocation[0] + catImageView.getWidth() / 2f - snackSize / 2f;
        float startY = catLocation[1] - containerLocation[1] + catImageView.getHeight() / 2f;

        params.leftMargin = (int) startX;
        params.topMargin = (int) startY;
        snackView.setLayoutParams(params);

        int drawableRes;
        switch (type) {
            case FISH:
                drawableRes = R.drawable.ic_snack_fish;
                break;
            case CAN:
                drawableRes = R.drawable.ic_snack_can;
                break;
            default:
                drawableRes = R.drawable.ic_snack_treat;
                break;
        }
        snackView.setBackgroundResource(drawableRes);

        snackView.setSnackClickListener(v -> {
            onSnackClicked(snackView, type);
        });

        snackContainer.addView(snackView);
        snackView.startFalling(startY, snackContainer.getHeight());
    }

    private void onSnackClicked(SnackItemView snackView, SnackItemView.SnackType type) {
        vibrationManager.snackLong();
        snackView.triggerGlow();

        int bonus = SNACK_BONUS_SCORE * (isDoubleScore ? 2 : 1);
        score += bonus;
        scoreTextView.setText(String.valueOf(score));

        String message;
        switch (type) {
            case FISH:
                message = getString(R.string.snack_fish);
                break;
            case CAN:
                message = getString(R.string.snack_can);
                break;
            default:
                message = getString(R.string.snack_treat);
                break;
        }
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }

    private void showGoldenCatDialog() {
        isDoubleScore = true;
        doubleScoreTextView.setVisibility(View.VISIBLE);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.golden_cat_title)
                .setMessage(R.string.golden_cat_message)
                .setPositiveButton(android.R.string.ok, null)
                .show();

        doubleScoreHandler.removeCallbacks(doubleScoreEndRunnable);
        doubleScoreHandler.postDelayed(doubleScoreEndRunnable, DOUBLE_SCORE_DURATION);
    }

    private void showCritMessage() {
        if (comboCount >= FULLSCREEN_RAINBOW_THRESHOLD && random.nextFloat() < CRIT_MESSAGE_CHANCE) {
            String message = critMessages[random.nextInt(critMessages.length)];
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    private void toggleNightMode() {
        isNightMode = !isNightMode;

        if (isNightMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            if (!fatigueManager.isFatigued()) {
                catImageView.setImageResource(R.drawable.ic_cat_glow);
            }
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            if (!fatigueManager.isFatigued()) {
                catImageView.setImageResource(catForms[currentCatForm]);
            }
        }
    }

    private void updateHighScoreDisplay() {
        int highScore = leaderboardManager.getHighScore();
        if (highScore > 0) {
            highScoreTextView.setText(getString(R.string.high_score_label, highScore));
            highScoreTextView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        isFragmentVisible = false;
        if (rainbowEffectView != null) rainbowEffectView.stopRainbow();
        if (particleView != null) particleView.stopParticles();
        leaderboardManager.updateAll(score, maxCombo);
        releaseSoundPool();
    }

    @Override
    public void onResume() {
        super.onResume();
        isFragmentVisible = true;
        initSoundPool();
        updateHighScoreDisplay();
    }

    private void releaseSoundPool() {
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
            soundLoaded = false;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        releaseSoundPool();
        comboHandler.removeCallbacks(comboResetRunnable);
        doubleScoreHandler.removeCallbacks(doubleScoreEndRunnable);
        fatigueManager.cleanup();
        leaderboardManager.updateAll(score, maxCombo);
        if (rainbowEffectView != null) rainbowEffectView.stopRainbow();
        if (particleView != null) particleView.stopParticles();
    }
}
