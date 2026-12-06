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
}
