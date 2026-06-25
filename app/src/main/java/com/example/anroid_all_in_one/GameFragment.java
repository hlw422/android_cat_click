package com.example.anroid_all_in_one;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.anroid_all_in_one.view.ParticleView;
import com.example.anroid_all_in_one.view.RainbowEffectView;

public class GameFragment extends Fragment {
    private static final long COMBO_TIMEOUT = 2000; // 2秒内无点击重置combo
    private static final int RAINBOW_COMBO_THRESHOLD = 3;
    private static final int PARTICLE_COMBO_THRESHOLD = 5;

    private ImageView catImageView;
    private TextView scoreTextView;
    private TextView comboTextView;
    private ParticleView particleView;
    private RainbowEffectView rainbowEffectView;

    private int score = 0;
    private int comboCount = 0;
    private long lastClickTime = 0;
    private Handler comboHandler = new Handler(Looper.getMainLooper());
    private Runnable comboResetRunnable;

    private SoundPool soundPool;
    private int meowSoundId;
    private boolean soundLoaded = false;
    private boolean isFragmentVisible = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_game, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // 初始化视图
        catImageView = view.findViewById(R.id.cat_image_view);
        scoreTextView = view.findViewById(R.id.score_text_view);
        comboTextView = view.findViewById(R.id.combo_text_view);
        particleView = view.findViewById(R.id.particle_view);
        rainbowEffectView = view.findViewById(R.id.rainbow_effect_view);

        // 初始化SoundPool
        initSoundPool();

        // 设置猫咪点击监听器
        catImageView.setOnClickListener(v -> onCatClicked());

        // 初始化combo重置任务
        comboResetRunnable = () -> {
            comboCount = 0;
            updateComboVisibility();
            // 停止特效
            if (rainbowEffectView != null) {
                rainbowEffectView.fadeOut();
            }
            if (particleView != null) {
                particleView.stopParticles();
            }
        };
        
        // 标记Fragment可见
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
        // 如果Fragment不可见，不执行任何操作
        if (!isFragmentVisible) {
            return;
        }
        
        long currentTime = System.currentTimeMillis();
        
        // 检查combo
        if (currentTime - lastClickTime < COMBO_TIMEOUT) {
            comboCount++;
        } else {
            comboCount = 1;
        }
        lastClickTime = currentTime;

        // 更新积分（combo越高加分越多）
        score += comboCount;
        scoreTextView.setText(String.valueOf(score));

        // 更新combo显示
        updateComboVisibility();

        // 播放喵叫声
        playMeowSound();

        // 猫咪跳跃动画
        animateCatJump();

        // 检查是否触发特效
        checkAndTriggerEffects();

        // 重置combo定时器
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
        // 创建跳跃动画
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
        // 触发彩虹特效
        if (comboCount >= RAINBOW_COMBO_THRESHOLD && rainbowEffectView != null && !rainbowEffectView.isAnimating()) {
            rainbowEffectView.setVisibility(View.VISIBLE);
            rainbowEffectView.startRainbow();
        }

        // 触发粒子特效
        if (comboCount >= PARTICLE_COMBO_THRESHOLD && particleView != null) {
            particleView.setVisibility(View.VISIBLE);
            // 从猫咪位置发射粒子
            int[] location = new int[2];
            catImageView.getLocationOnScreen(location);
            float centerX = location[0] + catImageView.getWidth() / 2f;
            float centerY = location[1] + catImageView.getHeight() / 2f;
            particleView.startParticles(centerX, centerY);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        isFragmentVisible = false;
        // 暂停时停止所有特效
        if (rainbowEffectView != null) {
            rainbowEffectView.stopRainbow();
        }
        if (particleView != null) {
            particleView.stopParticles();
        }
        // 完全释放SoundPool（避免后台Binder通信导致进程被杀）
        releaseSoundPool();
    }

    @Override
    public void onResume() {
        super.onResume();
        isFragmentVisible = true;
        // 重新初始化SoundPool
        initSoundPool();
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
        // 释放SoundPool资源
        releaseSoundPool();
        // 移除回调
        comboHandler.removeCallbacks(comboResetRunnable);
        // 停止所有特效
        if (rainbowEffectView != null) {
            rainbowEffectView.stopRainbow();
        }
        if (particleView != null) {
            particleView.stopParticles();
        }
    }
}