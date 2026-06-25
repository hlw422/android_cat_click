package com.example.anroid_all_in_one.util;

import android.content.Context;
import android.content.SharedPreferences;

public class LeaderboardManager {
    private static final String PREF_NAME = "cat_game_leaderboard";
    private static final String KEY_HIGH_SCORE = "highest_score";
    private static final String KEY_HIGH_COMBO = "highest_combo";
    
    private final SharedPreferences prefs;

    public LeaderboardManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public int getHighScore() {
        return prefs.getInt(KEY_HIGH_SCORE, 0);
    }

    public int getHighCombo() {
        return prefs.getInt(KEY_HIGH_COMBO, 0);
    }

    public boolean isNewHighScore(int score) {
        return score > getHighScore();
    }

    public boolean isNewHighCombo(int combo) {
        return combo > getHighCombo();
    }

    public void updateScore(int score) {
        if (score > getHighScore()) {
            prefs.edit().putInt(KEY_HIGH_SCORE, score).apply();
        }
    }

    public void updateCombo(int combo) {
        if (combo > getHighCombo()) {
            prefs.edit().putInt(KEY_HIGH_COMBO, combo).apply();
        }
    }

    public void updateAll(int score, int combo) {
        SharedPreferences.Editor editor = prefs.edit();
        if (score > getHighScore()) {
            editor.putInt(KEY_HIGH_SCORE, score);
        }
        if (combo > getHighCombo()) {
            editor.putInt(KEY_HIGH_COMBO, combo);
        }
        editor.apply();
    }
}
