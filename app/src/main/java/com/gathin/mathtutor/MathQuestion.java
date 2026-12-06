package com.gathin.mathtutor;

/**
 * Immutable Math Kangaroo Grade 2 problem with 5 choices (A-E),
 * 2 progressive hints (concept + visual clue), and step-by-step explanation.
 */
final class MathQuestion {

    static final int VIS_NONE = 0;
    static final int VIS_CUBES = 1;       // vArgs: 9 ints (3x3 column heights)
    static final int VIS_CLOCK = 2;       // vArgs: {hour, minute, addMinutes}
    static final int VIS_FRACTION = 3;    // vArgs: {totalParts, shadedParts, shapeType (0=circle, 1=bar)}
    static final int VIS_COINS = 4;       // vArgs: {quarters, dimes, nickels, pennies}
    static final int VIS_BALANCE = 5;     // vArgs: {leftCount, leftWeight, rightExtraWeight}
    static final int VIS_PATTERN = 6;     // vArgs: {cycleLen, step0..step5} (0=Circle, 1=Square, 2=Triangle, 3=Star, 4=Diamond)
    static final int VIS_SYMMETRY = 7;    // vArgs: {shapeId (0=rect,1=square,2=heart,3=arrow,4=L-shape,5=cross)}
    static final int VIS_NUMBER_LINE = 8; // vArgs: {start, step, count, missingIdx}

    final String id;
    final int topic;
    final int points; // 3, 4, or 5
    final String prompt;
    final String[] choices; // length 5
    final int correctIdx;   // 0..4
    final String hint1;
    final String hint2;
    final String explanation;
    final int visualType;
    final int[] vArgs;

    MathQuestion(String id, int topic, int points, String prompt,
                 String[] choices, int correctIdx,
                 String hint1, String hint2, String explanation,
                 int visualType, int[] vArgs) {
        this.id = id;
        this.topic = topic;
        this.points = points;
        this.prompt = prompt;
        this.choices = choices;
        this.correctIdx = correctIdx;
        this.hint1 = hint1;
        this.hint2 = hint2;
        this.explanation = explanation;
        this.visualType = visualType;
        this.vArgs = vArgs;
    }
}
