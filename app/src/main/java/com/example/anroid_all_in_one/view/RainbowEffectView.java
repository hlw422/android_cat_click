package com.example.anroid_all_in_one.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

public class RainbowEffectView extends View {
    private static final int[] RAINBOW_COLORS = {
            Color.RED, Color.parseColor("#FF9800"), Color.YELLOW,
            Color.GREEN, Color.CYAN, Color.BLUE, Color.parseColor("#9C27B0")
    };

    private Paint paint = new Paint();
    private ValueAnimator animator;
    private ValueAnimator fadeAnimator;
    private float currentRadius = 0;
    private float maxRadius = 0;
    private boolean isAnimating = false;
    private float alpha = 1.0f;

    public RainbowEffectView(Context context) {
        super(context);
        init();
    }

    public RainbowEffectView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public RainbowEffectView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(20);
    }

    public void startRainbow() {
        if (isAnimating) {
            return;
        }
        isAnimating = true;
        alpha = 1.0f;

        // 计算最大半径（屏幕对角线的一半）
        post(() -> {
            maxRadius = (float) Math.sqrt(getWidth() * getWidth() + getHeight() * getHeight()) / 2;
            
            animator = ValueAnimator.ofFloat(0, maxRadius);
            animator.setDuration(3000);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.setInterpolator(new LinearInterpolator());
            animator.addUpdateListener(animation -> {
                currentRadius = (float) animation.getAnimatedValue();
                invalidate();
            });
            animator.start();
        });
    }

    public void stopRainbow() {
        if (animator != null) {
            animator.cancel();
        }
        isAnimating = false;
        currentRadius = 0;
        invalidate();
    }

    public void fadeOut() {
        if (!isAnimating) {
            return;
        }
        // 取消之前的淡出动画
        if (fadeAnimator != null) {
            fadeAnimator.cancel();
        }
        // 创建淡出动画
        fadeAnimator = ValueAnimator.ofFloat(1.0f, 0f);
        fadeAnimator.setDuration(500);
        fadeAnimator.addUpdateListener(animation -> {
            alpha = (float) animation.getAnimatedValue();
            if (alpha <= 0) {
                stopRainbow();
            }
            invalidate();
        });
        fadeAnimator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!isAnimating || currentRadius <= 0) {
            return;
        }

        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;

        // 绘制彩虹光环
        for (int i = 0; i < RAINBOW_COLORS.length; i++) {
            float radius = currentRadius - i * 15;
            if (radius <= 0) {
                continue;
            }
            
            paint.setColor(RAINBOW_COLORS[i]);
            paint.setAlpha((int) (200 * alpha));
            
            // 创建渐变效果
            float startX = centerX - radius;
            float startY = centerY - radius;
            float endX = centerX + radius;
            float endY = centerY + radius;
            
            LinearGradient gradient = new LinearGradient(
                    startX, startY, endX, endY,
                    RAINBOW_COLORS[i], Color.TRANSPARENT,
                    Shader.TileMode.CLAMP);
            paint.setShader(gradient);
            
            canvas.drawCircle(centerX, centerY, radius, paint);
        }
        
        // 重置shader
        paint.setShader(null);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (animator != null) {
            animator.cancel();
        }
        if (fadeAnimator != null) {
            fadeAnimator.cancel();
        }
    }

    public boolean isAnimating() {
        return isAnimating;
    }
}