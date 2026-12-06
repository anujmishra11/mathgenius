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
    static final int[] EXAM_UNLOCK_THRESHOLDS = {20, 40, 70, 100};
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

    static boolean isShowExamConditions(Context c) {
        return prefs(c).getBoolean("show_exam_conditions", false);
    }

    static void setShowExamConditions(Context c, boolean show) {
        prefs(c).edit().putBoolean("show_exam_conditions", show).apply();
    }

    static int getTotalSolvedCount(Context c) {
        return getSeenIds(c).size();
    }

    static int getStreakDays(Context c) {
        return prefs(c).getInt("streak_days", 0);
    }

    static void recordDailyActivity(Context c) {
        long today = System.currentTimeMillis() / 86_400_000L;
        long last = prefs(c).getLong("last_active_day", -1L);
        int streak = prefs(c).getInt("streak_days", 0);
        if (last == today) return;
        int next = (last == today - 1) ? streak + 1 : 1;
        prefs(c).edit()
                .putLong("last_active_day", today)
                .putInt("streak_days", next)
                .apply();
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

    static int getMinSectionSolved(int[] perSectionSolved) {
        if (perSectionSolved == null || perSectionSolved.length == 0) return 0;
        int min = Integer.MAX_VALUE;
        for (int v : perSectionSolved) {
            if (v < min) min = v;
        }
        return min;
    }

    static boolean isExamThresholdMet(int examIdx, int[] perSectionSolved, int minSectionSize) {
        if (examIdx < 0 || examIdx >= EXAM_UNLOCK_THRESHOLDS.length) return true;
        int req = Math.min(EXAM_UNLOCK_THRESHOLDS[examIdx], Math.max(1, minSectionSize));
        return getMinSectionSolved(perSectionSolved) >= req;
    }

    static int getLowestSectionSolved(Context c) {
        int[] counts = new int[6];
        for (int t = 0; t < 6; t++) {
            counts[t] = countSeenInPool(c, MathBank.getTopicQuestions(t));
        }
        return getMinSectionSolved(counts);
    }

    static int getExamRequiredSolved(int examIdx) {
        if (examIdx < 0 || examIdx >= EXAM_UNLOCK_THRESHOLDS.length) return 0;
        int minSize = Integer.MAX_VALUE;
        for (int t = 0; t < 6; t++) {
            minSize = Math.min(minSize, MathBank.getTopicQuestions(t).size());
        }
        return Math.min(EXAM_UNLOCK_THRESHOLDS[examIdx], Math.max(1, minSize));
    }

    /**
     * Checks whether Mock Exam 0..3 is unlocked.
     * Uses sticky persistence so once an exam unlocks, growing the question bank later (e.g. 105 -> 200)
     * never re-locks an already-earned exam. Quick Sprint (examIdx == 4) is always unlocked.
     */
    static boolean isExamUnlocked(Context c, int examIdx) {
        if (examIdx < 0 || examIdx >= EXAM_UNLOCK_THRESHOLDS.length) return true;
        String key = "exam_unlocked_" + examIdx;
        if (prefs(c).getBoolean(key, false)) return true;

        int[] counts = new int[6];
        int minSize = Integer.MAX_VALUE;
        for (int t = 0; t < 6; t++) {
            List<MathQuestion> pool = MathBank.getTopicQuestions(t);
            counts[t] = countSeenInPool(c, pool);
            minSize = Math.min(minSize, pool.size());
        }
        if (isExamThresholdMet(examIdx, counts, minSize)) {
            prefs(c).edit().putBoolean(key, true).apply();
            return true;
        }
        return false;
    }

    static Set<String> getSprintSeenIds(Context c) {
        return new HashSet<>(prefs(c).getStringSet("sprint_seen_ids", Collections.emptySet()));
    }

    static void recordSprintSeen(Context c, List<MathQuestion> qs, int nonExamPoolSize) {
        if (qs == null || qs.isEmpty()) return;
        Set<String> seen = getSprintSeenIds(c);
        if (seen.size() + qs.size() >= Math.max(20, nonExamPoolSize - 5)) {
            seen.clear();
        }
        for (MathQuestion q : qs) {
            seen.add(q.id);
        }
        prefs(c).edit().putStringSet("sprint_seen_ids", seen).apply();
    }
}
