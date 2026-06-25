package com.example.anroid_all_in_one.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.LinearInterpolator;

public class SnackItemView extends View {
    public enum SnackType {
        FISH, CAN, TREAT
    }

    private SnackType snackType;
    private Paint paint = new Paint();
    private Paint glowPaint = new Paint();
    private float fallSpeed = 2f;
    private float glowAlpha = 0f;
    private boolean isGlowing = false;
    private ObjectAnimator fallAnimator;
    private ObjectAnimator glowAnimator;
    private OnClickListener snackClickListener;

    public SnackItemView(Context context, SnackType type) {
        super(context);
        this.snackType = type;
        init();
    }

    public SnackItemView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SnackItemView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.FILL);
        
        glowPaint.setAntiAlias(true);
        glowPaint.setStyle(Paint.Style.FILL);
        glowPaint.setColor(Color.YELLOW);
        glowPaint.setAlpha(0);
        
        setClickable(true);
    }

    public void startFalling(float startY, float maxY) {
        fallAnimator = ObjectAnimator.ofFloat(this, "translationY", startY, maxY);
        fallAnimator.setDuration(3000);
        fallAnimator.setInterpolator(new AccelerateInterpolator());
        fallAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                removeSelf();
            }
        });
        fallAnimator.start();
    }

    public void triggerGlow() {
        isGlowing = true;
        glowAnimator = ObjectAnimator.ofFloat(this, "glowAlpha", 0f, 1f, 0f);
        glowAnimator.setDuration(500);
        glowAnimator.setInterpolator(new LinearInterpolator());
        glowAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                isGlowing = false;
                glowAlpha = 0f;
                invalidate();
                removeSelf();
            }
        });
        glowAnimator.start();
    }

    public void setGlowAlpha(float alpha) {
        this.glowAlpha = alpha;
        invalidate();
    }

    public float getGlowAlpha() {
        return glowAlpha;
    }

    public SnackType getSnackType() {
        return snackType;
    }

    public void setSnackClickListener(OnClickListener listener) {
        this.snackClickListener = listener;
        setOnClickListener(v -> {
            if (snackClickListener != null) {
                snackClickListener.onClick(v);
            }
        });
    }

    private void removeSelf() {
        if (getParent() != null) {
            ((android.view.ViewGroup) getParent()).removeView(this);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        if (isGlowing) {
            glowPaint.setAlpha((int) (150 * glowAlpha));
            canvas.drawCircle(getWidth() / 2f, getHeight() / 2f, getWidth() / 2f + 10, glowPaint);
        }
    }

    public void cleanup() {
        if (fallAnimator != null) {
            fallAnimator.cancel();
        }
        if (glowAnimator != null) {
            glowAnimator.cancel();
        }
    }
}
