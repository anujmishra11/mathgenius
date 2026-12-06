package com.gathin.mathtutor;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Offline persistence for Math Tutor:
 * - Exam timer duration (30..90 min in 15 min steps, default 60 min)
 * - 5-level text scale (A- / A+)
 * - Optional TTS read-aloud toggle
 * - Seen question IDs for non-repeating practice
 * - Kangaroo Coins & best exam scores
 */
final class MathStore {

    static final int TOPIC_NUMBERS = 0;
    static final int TOPIC_GEOMETRY = 1;
    static final int TOPIC_PATTERNS = 2;
    static final int TOPIC_LOGIC = 3;
    static final int TOPIC_MEASURE = 4;
    static final int TOPIC_WORDS_FRACTIONS = 5;

    static final String[] TOPIC_TITLES = {
            "Numbers & Operations",
            "Geometry & Spatial",
            "Patterns & Sequences",
            "Logic & Deduction",
            "Time, Money & Measure",
            "Word & Fractions"
    };

    static final String[] TOPIC_ICONS = {"🔢", "🧊", "🔷", "🧠", "⏰", "📖"};

    static final int[] TOPIC_ACCENTS = {
            0xFF38BDF8, // Sky
            0xFFA78BFA, // Violet
            0xFF34D399, // Emerald
            0xFFF472B6, // Pink
            0xFFFBBF24, // Amber
            0xFFFB923C  // Orange
    };

    static final int[] EXAM_DURATION_OPTIONS = {30, 45, 60, 75, 90};
    private static final float[] TEXT_SCALES = {0.85f, 0.93f, 1.0f, 1.12f, 1.25f};

    private static final String PREFS = "math_tutor_prefs_v1";

    private MathStore() {}

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static int getExamDurationMin(Context c) {
        int m = prefs(c).getInt("exam_duration_min", 60);
        for (int opt : EXAM_DURATION_OPTIONS) {
            if (opt == m) return m;
        }
        return 60;
    }

    static void setExamDurationMin(Context c, int minutes) {
        prefs(c).edit().putInt("exam_duration_min", minutes).apply();
    }

    static int getTextSizeLevel(Context c) {
        int lvl = prefs(c).getInt("text_size_level", 2);
        return Math.max(0, Math.min(TEXT_SCALES.length - 1, lvl));
    }

    static void setTextSizeLevel(Context c, int lvl) {
        int clamped = Math.max(0, Math.min(TEXT_SCALES.length - 1, lvl));
        prefs(c).edit().putInt("text_size_level", clamped).apply();
    }

    static float getTextScale(Context c) {
        return TEXT_SCALES[getTextSizeLevel(c)];
    }

    static boolean isTtsEnabled(Context c) {
        return prefs(c).getBoolean("tts_enabled", false);
    }

    static void setTtsEnabled(Context c, boolean enabled) {
        prefs(c).edit().putBoolean("tts_enabled", enabled).apply();
    }

    static final String[] VOICE_LABELS = {
            "Voice 1: Calm",
            "Voice 2: Warm UK",
            "Voice 3: Kid",
            "Voice 4: Deep"
    };

    static int getVoicePreset(Context c) {
        int v = prefs(c).getInt("voice_preset", 0);
        return Math.max(0, Math.min(VOICE_LABELS.length - 1, v));
    }

    static void setVoicePreset(Context c, int preset) {
        int clamped = Math.max(0, Math.min(VOICE_LABELS.length - 1, preset));
        prefs(c).edit().putInt("voice_preset", clamped).apply();
    }

    static int getCoins(Context c) {
        return prefs(c).getInt("coins", 0);
    }

    static void addCoins(Context c, int delta) {
        if (delta <= 0) return;
        prefs(c).edit().putInt("coins", getCoins(c) + delta).apply();
    }

    static int getBestExamScore(Context c, int examIdx) {
        return prefs(c).getInt("best_exam_" + examIdx, -1);
    }

    static boolean recordExamScore(Context c, int examIdx, int score) {
        int prev = getBestExamScore(c, examIdx);
        if (score > prev) {
            prefs(c).edit().putInt("best_exam_" + examIdx, score).apply();
            return true;
        }
        return false;
    }

    static Set<String> getSeenIds(Context c) {
        return new HashSet<>(prefs(c).getStringSet("seen_ids", Collections.emptySet()));
    }

    static void markSeen(Context c, String id) {
        if (id == null || id.isEmpty()) return;
        Set<String> seen = getSeenIds(c);
        if (seen.add(id)) {
            prefs(c).edit().putStringSet("seen_ids", seen).apply();
        }
    }

    static int countSeenInPool(Context c, List<MathQuestion> pool) {
        Set<String> seen = getSeenIds(c);
        int count = 0;
        for (MathQuestion q : pool) {
            if (seen.contains(q.id)) count++;
        }
        return count;
    }

    static void clearSeenForTopic(Context c, List<MathQuestion> topicPool) {
        Set<String> seen = getSeenIds(c);
        for (MathQuestion q : topicPool) {
            seen.remove(q.id);
        }
        prefs(c).edit().putStringSet("seen_ids", seen).apply();
    }
}
