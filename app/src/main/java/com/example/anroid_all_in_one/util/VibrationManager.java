package com.example.anroid_all_in_one.util;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

public class VibrationManager {
    private final Vibrator vibrator;
    
    public static final int CLICK_LIGHT = 10;
    public static final int COMBO_STRONG = 50;
    public static final int SNACK_LONG = 100;
    public static final int CRIT_HUGE = 200;

    public VibrationManager(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vibratorManager = (VibratorManager) context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            vibrator = vibratorManager.getDefaultVibrator();
        } else {
            vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        }
    }

    public void vibrate(int durationMs) {
        if (vibrator == null || !vibrator.hasVibrator()) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(durationMs);
        }
    }

    public void lightClick() {
        vibrate(CLICK_LIGHT);
    }

    public void comboStrong() {
        vibrate(COMBO_STRONG);
    }

    public void snackLong() {
        vibrate(SNACK_LONG);
    }

    public void critHuge() {
        vibrate(CRIT_HUGE);
    }
}
