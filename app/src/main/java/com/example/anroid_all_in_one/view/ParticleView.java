package com.example.anroid_all_in_one.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ParticleView extends View {
    private static final int MAX_PARTICLES = 50;
    private static final int PARTICLE_COLORS[] = {
            Color.RED, Color.parseColor("#FF9800"), Color.YELLOW,
            Color.GREEN, Color.CYAN, Color.BLUE, Color.parseColor("#9C27B0")
    };

    private List<Particle> particles = new ArrayList<>();
    private Paint paint = new Paint();
    private ValueAnimator animator;
    private Random random = new Random();
    private boolean isAnimating = false;

    public ParticleView(Context context) {
        super(context);
        init();
    }

    public ParticleView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ParticleView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.FILL);
    }

    public void startParticles(float centerX, float centerY) {
        if (isAnimating) {
            return;
        }
        isAnimating = true;
        particles.clear();

        // 创建粒子
        for (int i = 0; i < MAX_PARTICLES; i++) {
            Particle particle = new Particle();
            particle.x = centerX;
            particle.y = centerY;
            particle.speedX = (random.nextFloat() - 0.5f) * 20;
            particle.speedY = (random.nextFloat() - 0.5f) * 20;
            particle.size = random.nextFloat() * 10 + 5;
            particle.color = PARTICLE_COLORS[random.nextInt(PARTICLE_COLORS.length)];
            particle.alpha = 255;
            particle.gravity = 0.5f;
            particles.add(particle);
        }

        // 启动动画
        animator = ValueAnimator.ofFloat(0, 1);
        animator.setDuration(2000);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(animation -> {
            float progress = (float) animation.getAnimatedValue();
            updateParticles(progress);
            invalidate();
        });
        animator.start();
    }

    private void updateParticles(float progress) {
        for (Particle particle : particles) {
            particle.x += particle.speedX;
            particle.y += particle.speedY;
            particle.speedY += particle.gravity; // 重力效果
            particle.alpha = (int) (255 * (1 - progress)); // 透明度衰减
            particle.size *= 0.99f; // 大小衰减
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!isAnimating) {
            return;
        }

        for (Particle particle : particles) {
            if (particle.alpha <= 0 || particle.size <= 0) {
                continue;
            }
            paint.setColor(particle.color);
            paint.setAlpha(particle.alpha);
            canvas.drawCircle(particle.x, particle.y, particle.size, paint);
        }
    }

    public void stopParticles() {
        if (animator != null) {
            animator.cancel();
        }
        isAnimating = false;
        particles.clear();
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (animator != null) {
            animator.cancel();
        }
    }

    private static class Particle {
        float x, y;
        float speedX, speedY;
        float size;
        int color;
        int alpha;
        float gravity;
    }
}