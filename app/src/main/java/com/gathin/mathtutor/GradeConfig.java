package com.gathin.mathtutor;

/**
 * Grade-level exam & scoring configuration.
 * Currently only Grade 2 is active; future grades can customize negative marking,
 * skip warnings, and exam lengths without hardcoding rules in the UI.
 */
final class GradeConfig {

    final int grade;
    final String label;
    final boolean hasNegativeMarking;
    final boolean recommendAttemptAll;
    final int defaultExamMinutes;
    final int examQuestionCount;

    private GradeConfig(int grade, String label, boolean hasNegativeMarking,
                        boolean recommendAttemptAll, int defaultExamMinutes, int examQuestionCount) {
        this.grade = grade;
        this.label = label;
        this.hasNegativeMarking = hasNegativeMarking;
        this.recommendAttemptAll = recommendAttemptAll;
        this.defaultExamMinutes = defaultExamMinutes;
        this.examQuestionCount = examQuestionCount;
    }

    static final GradeConfig GRADE_2 = new GradeConfig(
            2,
            "Grade 2",
            false,
            true,
            60,
            24
    );

    static GradeConfig getActive() {
        return GRADE_2;
    }
}
