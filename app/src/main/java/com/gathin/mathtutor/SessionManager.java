package com.gathin.mathtutor;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Modularizes active quiz/exam session state and persists interrupted exams
 * so learners can resume after app/process restart without losing answers.
 */
final class SessionManager {

    private static final String PREFS = "math_session_recovery_v1";

    static final class SavedExam {
        final int examIdx;
        final int qIdx;
        final int remainingSec;
        final List<MathQuestion> questions;
        final int[] answers;

        SavedExam(int examIdx, int qIdx, int remainingSec, List<MathQuestion> questions, int[] answers) {
            this.examIdx = examIdx;
            this.qIdx = qIdx;
            this.remainingSec = remainingSec;
            this.questions = questions;
            this.answers = answers;
        }
    }

    private SessionManager() {}

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static boolean hasSavedExam(Context c) {
        return prefs(c).getInt("exam_idx", -1) >= 0;
    }

    static String getSavedExamSummary(Context c) {
        SharedPreferences p = prefs(c);
        int idx = p.getInt("exam_idx", -1);
        if (idx < 0) return "";
        int qIdx = p.getInt("q_idx", 0);
        String ids = p.getString("q_ids", "");
        int total = ids.isEmpty() ? 0 : ids.split(",").length;
        String name = (idx == 4) ? "Quick 15m" : ("Exam " + (idx + 1));
        return "▶ Resume " + name + " (Q " + (qIdx + 1) + "/" + total + ")";
    }

    static void saveExam(Context c, int examIdx, int qIdx, int remainingSec,
                         List<MathQuestion> qs, int[] answers) {
        if (qs == null || qs.isEmpty()) return;
        StringBuilder idSb = new StringBuilder();
        StringBuilder ansSb = new StringBuilder();
        for (int i = 0; i < qs.size(); i++) {
            if (i > 0) {
                idSb.append(',');
                ansSb.append(',');
            }
            idSb.append(qs.get(i).id);
            ansSb.append(i < answers.length ? answers[i] : -1);
        }
        prefs(c).edit()
                .putInt("exam_idx", examIdx)
                .putInt("q_idx", qIdx)
                .putInt("remaining_sec", Math.max(1, remainingSec))
                .putString("q_ids", idSb.toString())
                .putString("answers", ansSb.toString())
                .apply();
    }

    static SavedExam loadSavedExam(Context c) {
        SharedPreferences p = prefs(c);
        int idx = p.getInt("exam_idx", -1);
        if (idx < 0) return null;
        String idStr = p.getString("q_ids", "");
        String ansStr = p.getString("answers", "");
        if (idStr.isEmpty()) return null;

        Map<String, MathQuestion> byId = new HashMap<>();
        for (MathQuestion q : MathBank.getAllQuestions()) {
            byId.put(q.id, q);
        }
        String[] idParts = idStr.split(",");
        String[] ansParts = ansStr.split(",");
        List<MathQuestion> qs = new ArrayList<>(idParts.length);
        int[] answers = new int[idParts.length];
        for (int i = 0; i < idParts.length; i++) {
            MathQuestion q = byId.get(idParts[i]);
            if (q == null) return null;
            qs.add(q);
            int a = -1;
            if (i < ansParts.length) {
                try {
                    a = Integer.parseInt(ansParts[i]);
                } catch (NumberFormatException ignored) {
                    a = -1;
                }
            }
            answers[i] = a;
        }
        int qIdx = Math.max(0, Math.min(qs.size() - 1, p.getInt("q_idx", 0)));
        int rem = Math.max(1, p.getInt("remaining_sec", 60));
        return new SavedExam(idx, qIdx, rem, qs, answers);
    }

    static void clearSavedExam(Context c) {
        prefs(c).edit().clear().apply();
    }
}
