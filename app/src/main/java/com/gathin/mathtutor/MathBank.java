package com.gathin.mathtutor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Generates and caches 630+ unique, mathematically verified Math Kangaroo Grade 2 problems
 * (105 per syllabus topic) + 4 disjoint 24-question Mock Exams + Quick 15-min Sprints.
 */
final class MathBank {

    private static List<MathQuestion> cachedAll;

    private MathBank() {}

    static synchronized List<MathQuestion> getAllQuestions() {
        if (cachedAll == null) {
            List<MathQuestion> all = new ArrayList<>(650);
            MathVisualBank.populateNumbersAndGeometry(all);
            MathVisualBank.populatePatternsAndLogic(all);
            MathVisualBank.populateMeasureAndFractions(all);
            cachedAll = Collections.unmodifiableList(all);
        }
        return cachedAll;
    }

    static List<MathQuestion> getTopicQuestions(int topic) {
        List<MathQuestion> out = new ArrayList<>();
        for (MathQuestion q : getAllQuestions()) {
            if (q.topic == topic) out.add(q);
        }
        return out;
    }

    /**
     * Picks practice questions prioritizing unseen items first.
     */
    static List<MathQuestion> buildPracticeSet(int topic, Set<String> seenIds, int count, Random rng) {
        List<MathQuestion> pool = getTopicQuestions(topic);
        List<MathQuestion> unseen = new ArrayList<>();
        List<MathQuestion> seen = new ArrayList<>();
        for (MathQuestion q : pool) {
            if (seenIds.contains(q.id)) seen.add(q);
            else unseen.add(q);
        }
        Collections.shuffle(unseen, rng);
        Collections.shuffle(seen, rng);
        List<MathQuestion> result = new ArrayList<>(count);
        for (MathQuestion q : unseen) {
            if (result.size() >= count) break;
            result.add(q);
        }
        for (MathQuestion q : seen) {
            if (result.size() >= count) break;
            result.add(q);
        }
        return result;
    }

    /**
     * Builds one of 4 disjoint 24-question Mock Exams (8 x 3-pt, 8 x 4-pt, 8 x 5-pt = 96 pts max).
     * Exam index 0..3 selects distinct deterministic slices across topics so exams never overlap.
     */
    static List<MathQuestion> buildMockExam(int examIdx) {
        List<MathQuestion> all = getAllQuestions();
        List<MathQuestion> t3 = new ArrayList<>();
        List<MathQuestion> t4 = new ArrayList<>();
        List<MathQuestion> t5 = new ArrayList<>();
        for (MathQuestion q : all) {
            if (q.points == 3) t3.add(q);
            else if (q.points == 4) t4.add(q);
            else t5.add(q);
        }
        Collections.shuffle(t3, new Random(202703L));
        Collections.shuffle(t4, new Random(202704L));
        Collections.shuffle(t5, new Random(202705L));

        int offset = (examIdx % 4) * 8;
        List<MathQuestion> exam = new ArrayList<>(24);
        for (int i = 0; i < 8; i++) exam.add(t3.get((offset + i) % t3.size()));
        for (int i = 0; i < 8; i++) exam.add(t4.get((offset + i) % t4.size()));
        for (int i = 0; i < 8; i++) exam.add(t5.get((offset + i) % t5.size()));
        return exam;
    }

    /**
     * Returns all question IDs reserved for Mock Exams 1-4 so Quick Sprint stays disjoint.
     */
    static Set<String> getMockExamQuestionIds() {
        Set<String> ids = new HashSet<>();
        for (int e = 0; e < 4; e++) {
            for (MathQuestion q : buildMockExam(e)) {
                ids.add(q.id);
            }
        }
        return ids;
    }

    /**
     * Builds a 10-question Quick 15-min Sprint (4 x 3-pt, 3 x 4-pt, 3 x 5-pt)
     * strictly outside Mock Exams 1-4, prioritizing unseen sprint questions.
     */
    static List<MathQuestion> buildQuickSprint(Set<String> sprintSeenIds, Random rng) {
        Set<String> examIds = getMockExamQuestionIds();
        List<MathQuestion> all = new ArrayList<>();
        for (MathQuestion q : getAllQuestions()) {
            if (!examIds.contains(q.id)) {
                all.add(q);
            }
        }
        Collections.shuffle(all, rng);
        List<MathQuestion> p3 = new ArrayList<>(), p4 = new ArrayList<>(), p5 = new ArrayList<>();
        // Unseen in sprint first
        for (int pass = 0; pass < 2; pass++) {
            boolean wantSeen = (pass == 1);
            for (MathQuestion q : all) {
                if (sprintSeenIds.contains(q.id) != wantSeen) continue;
                if (q.points == 3 && p3.size() < 4) p3.add(q);
                else if (q.points == 4 && p4.size() < 3) p4.add(q);
                else if (q.points == 5 && p5.size() < 3) p5.add(q);
            }
        }
        List<MathQuestion> out = new ArrayList<>(10);
        out.addAll(p3);
        out.addAll(p4);
        out.addAll(p5);
        return out;
    }

    /**
     * Builds 5 strictly unique integer choices around `answer` and shuffles them deterministically.
     */
    static PackedChoices intChoices(int answer, int[] offsets, long seed, String unitSuffix) {
        LinkedHashSet<Integer> set = new LinkedHashSet<>();
        set.add(answer);
        for (int off : offsets) {
            int cand = answer + off;
            if (cand >= 0) set.add(cand);
            if (set.size() == 5) break;
        }
        int step = 1;
        while (set.size() < 5) {
            int cand = answer + step;
            if (cand >= 0) set.add(cand);
            if (set.size() < 5 && answer - step >= 0) set.add(answer - step);
            step++;
        }
        List<String> list = new ArrayList<>(5);
        String ansStr = answer + unitSuffix;
        for (int v : set) {
            list.add(v + unitSuffix);
        }
        Collections.shuffle(list, new Random(seed));
        int idx = list.indexOf(ansStr);
        return new PackedChoices(list.toArray(new String[0]), idx);
    }

    static PackedChoices strChoices(String answer, String[] distractors, long seed) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        set.add(answer);
        for (String d : distractors) {
            set.add(d);
            if (set.size() == 5) break;
        }
        List<String> list = new ArrayList<>(set);
        Collections.shuffle(list, new Random(seed));
        return new PackedChoices(list.toArray(new String[0]), list.indexOf(answer));
    }

    static final class PackedChoices {
        final String[] choices;
        final int correctIdx;

        PackedChoices(String[] choices, int correctIdx) {
            this.choices = choices;
            this.correctIdx = correctIdx;
        }
    }
}
