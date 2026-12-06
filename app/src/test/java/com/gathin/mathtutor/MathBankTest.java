package com.gathin.mathtutor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;

public class MathBankTest {

    @Test
    public void everyTopicHasAtLeast100UniqueVerifiedQuestions() {
        List<MathQuestion> all = MathBank.getAllQuestions();
        assertTrue(all.size() >= 600);

        Set<String> allIds = new HashSet<>();
        int[] topicCounts = new int[6];

        for (MathQuestion q : all) {
            assertTrue("Duplicate ID: " + q.id, allIds.add(q.id));
            assertTrue(q.topic >= 0 && q.topic < 6);
            topicCounts[q.topic]++;
            assertTrue(q.points == 3 || q.points == 4 || q.points == 5);
            assertNotNull(q.prompt);
            assertFalse(q.prompt.trim().isEmpty());
            assertEquals("Need 5 choices for " + q.id, 5, q.choices.length);
            assertTrue(q.correctIdx >= 0 && q.correctIdx < 5);

            Set<String> uniqueChoices = new HashSet<>();
            for (String c : q.choices) {
                assertNotNull(c);
                assertFalse(c.trim().isEmpty());
                assertTrue("Duplicate choice '" + c + "' in " + q.id, uniqueChoices.add(c));
            }
            assertFalse("Missing hint1 in " + q.id, q.hint1.trim().isEmpty());
            assertFalse("Missing hint2 in " + q.id, q.hint2.trim().isEmpty());
            assertFalse("Missing explanation in " + q.id, q.explanation.trim().isEmpty());
        }

        for (int t = 0; t < 6; t++) {
            assertTrue("Topic " + t + " has only " + topicCounts[t], topicCounts[t] >= 100);
        }
    }

    @Test
    public void fourMockExamsAreDisjointAndMatch24QuestionScoring() {
        Set<String> usedAcrossExams = new HashSet<>();
        for (int e = 0; e < 4; e++) {
            List<MathQuestion> exam = MathBank.buildMockExam(e);
            assertEquals(24, exam.size());
            int c3 = 0, c4 = 0, c5 = 0;
            for (MathQuestion q : exam) {
                assertTrue("Exam overlap on " + q.id, usedAcrossExams.add(q.id));
                if (q.points == 3) c3++;
                else if (q.points == 4) c4++;
                else if (q.points == 5) c5++;
            }
            assertEquals(8, c3);
            assertEquals(8, c4);
            assertEquals(8, c5);
        }
    }

    @Test
    public void quickSprintExcludesMockExamQuestionsAndRotates() {
        Set<String> examIds = MathBank.getMockExamQuestionIds();
        assertEquals(96, examIds.size());
        java.util.Random rng = new java.util.Random(42L);
        Set<String> seenSprint = new HashSet<>();
        List<MathQuestion> first = MathBank.buildQuickSprint(seenSprint, rng);
        assertEquals(10, first.size());
        for (MathQuestion q : first) {
            assertFalse("Sprint must exclude mock exam Q " + q.id, examIds.contains(q.id));
            seenSprint.add(q.id);
        }
        List<MathQuestion> second = MathBank.buildQuickSprint(seenSprint, rng);
        assertEquals(10, second.size());
        for (MathQuestion q : second) {
            assertFalse("Sprint must rotate away from recent Q " + q.id, seenSprint.contains(q.id));
        }
    }

    @Test
    public void examUnlockThresholdsRequireAllSixSections() {
        int[] low = {25, 30, 19, 40, 50, 60};
        assertFalse(MathStore.isExamThresholdMet(0, low, 105));
        int[] e1 = {20, 20, 20, 20, 20, 20};
        assertTrue(MathStore.isExamThresholdMet(0, e1, 105));
        assertFalse(MathStore.isExamThresholdMet(1, e1, 105));
        int[] e2 = {40, 40, 40, 40, 40, 40};
        assertTrue(MathStore.isExamThresholdMet(1, e2, 105));
        assertFalse(MathStore.isExamThresholdMet(2, e2, 105));
        int[] e3 = {70, 70, 70, 70, 70, 70};
        assertTrue(MathStore.isExamThresholdMet(2, e3, 105));
        assertFalse(MathStore.isExamThresholdMet(3, e3, 105));
        int[] e4 = {100, 100, 100, 100, 100, 100};
        assertTrue(MathStore.isExamThresholdMet(3, e4, 105));
        assertTrue(MathStore.isExamThresholdMet(3, e4, 200));
    }

    @Test
    public void fruitCatalogProgressionAndCap() {
        assertEquals(25, FruitCatalog.FRUITS.length);
        assertEquals(0, FruitCatalog.countUnlocked(9));
        assertEquals(1, FruitCatalog.countUnlocked(10));
        assertEquals(25, FruitCatalog.countUnlocked(250));
        assertEquals(25, FruitCatalog.countUnlocked(400));
        assertEquals(7, FruitCatalog.remainingForNext(13));
        assertEquals(0, FruitCatalog.remainingForNext(250));
    }

    @Test
    public void grade2ConfigRules() {
        GradeConfig cfg = GradeConfig.getActive();
        assertEquals(2, cfg.grade);
        assertFalse(cfg.hasNegativeMarking);
        assertTrue(cfg.recommendAttemptAll);
        assertEquals(60, cfg.defaultExamMinutes);
    }

    @Test
    public void dragonMascotGrowthStagesAndDecorations() {
        assertEquals(0, MathStore.getDragonStage(0));
        assertEquals(1, MathStore.getDragonStage(15));
        assertEquals(2, MathStore.getDragonStage(50));
        assertEquals(3, MathStore.getDragonStage(120));
        assertEquals(4, MathStore.getDragonStage(220));
        assertEquals(15, MathStore.getNextDragonThreshold(10));
        assertEquals(50, MathStore.getNextDragonThreshold(18));
        assertEquals(6, MathStore.DECORATION_EMOJIS.length);
        assertEquals(6, MathStore.DECORATION_NAMES.length);
    }
}
