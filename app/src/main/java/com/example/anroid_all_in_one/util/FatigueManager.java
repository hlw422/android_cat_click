package com.example.anroid_all_in_one.util;

import android.os.Handler;
import android.os.Looper;

public class FatigueManager {
    private static final int FATIGUE_THRESHOLD = 30;
    private static final long RECOVERY_TIME_MS = 3000;
    
    private int clickCount = 0;
    private boolean isFatigued = false;
    private long lastClickTime = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable recoveryRunnable;
    private OnFatigueStateChangedListener listener;

    public interface OnFatigueStateChangedListener {
        void onFatigued();
        void onRecovered();
    }

    public void setListener(OnFatigueStateChangedListener listener) {
        this.listener = listener;
    }

    public void onClick() {
        long now = System.currentTimeMillis();
        
        if (now - lastClickTime > 2000) {
            clickCount = 0;
        }
        lastClickTime = now;
        clickCount++;
        
        if (clickCount >= FATIGUE_THRESHOLD && !isFatigued) {
            setFatigued(true);
        }
        
        if (isFatigued) {
            scheduleRecovery();
        }
    }

    private void setFatigued(boolean fatigued) {
        isFatigued = fatigued;
        if (listener != null) {
            if (fatigued) listener.onFatigued();
            else listener.onRecovered();
        }
    }

    private void scheduleRecovery() {
        if (recoveryRunnable != null) {
            handler.removeCallbacks(recoveryRunnable);
        }
        recoveryRunnable = () -> {
            clickCount = 0;
            setFatigued(false);
        };
        handler.postDelayed(recoveryRunnable, RECOVERY_TIME_MS);
    }

    public boolean isFatigued() {
        return isFatigued;
    }

    public float getScoreMultiplier() {
        return isFatigued ? 0.5f : 1.0f;
    }

    public void cleanup() {
        if (recoveryRunnable != null) {
            handler.removeCallbacks(recoveryRunnable);
        }
    }
}
