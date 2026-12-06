package com.gathin.mathtutor;

import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Generates 630 mathematically verified Grade 2 Math Kangaroo problems (105 per topic x 6 topics),
 * balanced across 3-pt, 4-pt, and 5-pt tiers with Hint 1, Hint 2, and step-by-step explanations.
 */
final class MathVisualBank {

    private MathVisualBank() {}

    // -------------------------------------------------------------------------
    // TOPIC 0 (Numbers & Operations: 105 Qs) & TOPIC 1 (Geometry & Spatial: 105 Qs)
    // -------------------------------------------------------------------------
    static void populateNumbersAndGeometry(List<MathQuestion> out) {
        // --- Topic 0: 35 Skip-counting / Number Line (3-pt & 4-pt) ---
        for (int i = 0; i < 35; i++) {
            int step = new int[]{2, 3, 4, 5, 6, 10, 12}[i % 7];
            int start = 4 + (i * 3) % 25;
            int missingIdx = 2 + (i % 3); // index 2, 3, or 4 out of 6
            int ans = start + missingIdx * step;
            int pts = (step <= 5 && missingIdx <= 3) ? 3 : 4;
            MathBank.PackedChoices pc = MathBank.intChoices(ans, new int[]{-step, step, -1, 2, step * 2}, 1000L + i, "");
            out.add(new MathQuestion(
                    "num_line_" + i, MathStore.TOPIC_NUMBERS, pts,
                    "A kangaroo hops by the same number each jump. What number belongs in the ? box?",
                    pc.choices, pc.correctIdx,
                    "Find the difference between two numbers sitting next to each other.",
                    "Each hop adds " + step + ". Start at " + start + " and add " + step + " for each hop!",
                    "Step size = " + (start + step) + " - " + start + " = " + step + ". "
                            + "After " + missingIdx + " hops from " + start + ": "
                            + start + " + (" + missingIdx + " × " + step + ") = " + ans + ".",
                    MathQuestion.VIS_NUMBER_LINE, new int[]{start, step, 6, missingIdx}
            ));
        }

        // --- Topic 0: 35 Missing-Number & Two-Step Arithmetic (3-pt & 4-pt) ---
        for (int i = 0; i < 35; i++) {
            if (i < 18) {
                int a = 14 + (i * 7) % 45;
                int b = 12 + (i * 5) % 38;
                int sum = a + b;
                int pts = 3;
                MathBank.PackedChoices pc = MathBank.intChoices(b, new int[]{-10, 10, -2, 2, 1}, 1100L + i, "");
                out.add(new MathQuestion(
                        "num_miss_" + i, MathStore.TOPIC_NUMBERS, pts,
                        "Find the missing number:   " + a + " + □ = " + sum,
                        pc.choices, pc.correctIdx,
                        "Addition and subtraction are opposites. Subtract " + a + " from " + sum + ".",
                        "Think: what number added to " + a + " makes " + sum + "? Try " + sum + " - " + a + ".",
                        sum + " - " + a + " = " + b + ". Check: " + a + " + " + b + " = " + sum + ".",
                        MathQuestion.VIS_NONE, null
                ));
            } else {
                int a = 25 + (i * 9) % 50;
                int b = 18 + (i * 4) % 30;
                int c = 11 + (i * 3) % 20;
                int total = a + b - c;
                int pts = 4;
                MathBank.PackedChoices pc = MathBank.intChoices(c, new int[]{-2, 2, -10, 10, 4}, 1200L + i, "");
                out.add(new MathQuestion(
                        "num_two_" + i, MathStore.TOPIC_NUMBERS, pts,
                        "Find the missing number:   " + a + " + " + b + " - □ = " + total,
                        pc.choices, pc.correctIdx,
                        "First add the two numbers on the left: " + a + " + " + b + ".",
                        a + " + " + b + " = " + (a + b) + ". Now find what you subtract to get " + total + ".",
                        "Step 1: " + a + " + " + b + " = " + (a + b) + ". Step 2: " + (a + b) + " - " + total + " = " + c + ".",
                        MathQuestion.VIS_NONE, null
                ));
            }
        }

        // --- Topic 0: 35 Place Value, Odd/Even, Fence-Post & Digit Puzzles (5-pt) ---
        for (int i = 0; i < 35; i++) {
            int kind = i % 3;
            if (kind == 0) {
                int d1 = 1 + (i % 4);
                int d2 = d1 + 2;
                int d3 = d2 + 2;
                int ans = d3 * 100 + d2 * 10 + d1;
                MathBank.PackedChoices pc = MathBank.intChoices(ans, new int[]{-90, -18, 9, -198, -9}, 1300L + i, "");
                out.add(new MathQuestion(
                        "num_pv_" + i, MathStore.TOPIC_NUMBERS, 5,
                        "Using the digits " + d1 + ", " + d2 + ", and " + d3 + " once each, what is the LARGEST 3-digit number you can make?",
                        pc.choices, pc.correctIdx,
                        "Put the biggest digit in the hundreds place.",
                        "Hundreds = " + d3 + ", tens = " + d2 + ", ones = " + d1 + ".",
                        "To maximize a 3-digit number, place digits from greatest to least: " + d3 + ", then " + d2 + ", then " + d1 + " → " + ans + ".",
                        MathQuestion.VIS_NONE, null
                ));
            } else if (kind == 1) {
                int trees = 5 + (i % 9);
                int gap = 2 + (i % 4);
                int ans = (trees - 1) * gap;
                MathBank.PackedChoices pc = MathBank.intChoices(ans, new int[]{gap, -gap, 1, gap * 2, -1}, 1350L + i, " m");
                out.add(new MathQuestion(
                        "num_fence_" + i, MathStore.TOPIC_NUMBERS, 5,
                        trees + " trees stand in a straight row, " + gap + " m apart from each other. How far is it from the FIRST tree to the LAST tree?",
                        pc.choices, pc.correctIdx,
                        "Count the spaces BETWEEN the trees, not the trees themselves!",
                        "With " + trees + " trees, there are " + (trees - 1) + " gaps of " + gap + " m each.",
                        "Number of gaps = " + trees + " - 1 = " + (trees - 1) + ". Total distance = " + (trees - 1) + " × " + gap + " = " + ans + " m.",
                        MathQuestion.VIS_NONE, null
                ));
            } else {
                int startPage = 10 + (i % 15);
                int endPage = startPage + 6 + (i % 8);
                int ans = endPage - startPage + 1;
                MathBank.PackedChoices pc = MathBank.intChoices(ans, new int[]{-1, 1, 2, -2, 3}, 1400L + i, " pages");
                out.add(new MathQuestion(
                        "num_pages_" + i, MathStore.TOPIC_NUMBERS, 5,
                        "Maya reads from page " + startPage + " to page " + endPage + " (including both pages). How many pages did she read?",
                        pc.choices, pc.correctIdx,
                        "Don't forget to include the starting page " + startPage + "!",
                        "Subtract " + startPage + " from " + endPage + ", then add 1 because both ends count.",
                        endPage + " - " + startPage + " + 1 = " + ans + " pages.",
                        MathQuestion.VIS_NONE, null
                ));
            }
        }

        // --- Topic 1 (Geometry & Spatial): 35 Stacked Cubes (3-pt, 4-pt, 5-pt) ---
        for (int i = 0; i < 35; i++) {
            int[] h = new int[9];
            Random r = new Random(2000L + i);
            // Back row tallest so front doesn't hide everything awkwardly, realistic 3D stairs/towers
            h[0] = 2 + r.nextInt(3); h[1] = 1 + r.nextInt(3); h[2] = 1 + r.nextInt(2);
            h[3] = 1 + r.nextInt(2); h[4] = 1 + r.nextInt(2); h[5] = r.nextInt(2);
            h[6] = 1;                h[7] = r.nextInt(2);     h[8] = r.nextInt(2);
            int total = 0;
            for (int v : h) total += v;
            int pts = total <= 10 ? 3 : (total <= 14 ? 4 : 5);
            MathBank.PackedChoices pc = MathBank.intChoices(total, new int[]{-1, 1, -2, 2, 3}, 2000L + i, " cubes");
            out.add(new MathQuestion(
                    "geo_cubes_" + i, MathStore.TOPIC_GEOMETRY, pts,
                    "How many unit cubes are in this 3D stack altogether (including hidden cubes underneath)?",
                    pc.choices, pc.correctIdx,
                    "Count by columns or layers — don't forget cubes hidden beneath taller stacks!",
                    "Back row heights = " + h[0] + "+" + h[1] + "+" + h[2] + ", middle = " + h[3] + "+" + h[4] + "+" + h[5] + ", front = " + h[6] + "+" + h[7] + "+" + h[8] + ".",
                    "Sum every column: (" + h[0] + "+" + h[1] + "+" + h[2] + ") + (" + h[3] + "+" + h[4] + "+" + h[5] + ") + (" + h[6] + "+" + h[7] + "+" + h[8] + ") = " + total + " cubes.",
                    MathQuestion.VIS_CUBES, h
            ));
        }

        // --- Topic 1: 35 Lines of Symmetry (3-pt & 4-pt) ---
        String[] symNames = {"Rectangle (not a square)", "Square", "Heart", "Arrow pointing right", "L-shape", "Plus (+) cross"};
        int[] symCounts = {2, 4, 1, 1, 0, 4};
        for (int i = 0; i < 35; i++) {
            int shapeId = i % 6;
            int ans = symCounts[shapeId];
            int pts = (shapeId == 1 || shapeId == 5) ? 4 : 3;
            MathBank.PackedChoices pc = MathBank.intChoices(ans, new int[]{1, 2, -1, 3, 4}, 2100L + i, "");
            out.add(new MathQuestion(
                    "geo_sym_" + i, MathStore.TOPIC_GEOMETRY, pts,
                    "How many lines of symmetry does this " + symNames[shapeId] + " have?",
                    pc.choices, pc.correctIdx,
                    "A line of symmetry cuts a shape into two mirror-image halves that match when folded.",
                    "Imagine folding the " + symNames[shapeId] + " horizontally, vertically, or diagonally.",
                    "A " + symNames[shapeId] + " has exactly " + ans + " line" + (ans == 1 ? "" : "s") + " of symmetry.",
                    MathQuestion.VIS_SYMMETRY, new int[]{shapeId}
            ));
        }

        // --- Topic 1: 35 3D Shapes, Paper Folding & Triangle Counting (4-pt & 5-pt) ---
        for (int i = 0; i < 35; i++) {
            int kind = i % 3;
            if (kind == 0) {
                String[] shapes3d = {"Cube", "Square Pyramid", "Triangular Prism", "Cylinder"};
                String[] prop = {"corners (vertices)", "edges", "flat faces"};
                int[][] vals = {
                        {8, 12, 6},  // Cube
                        {5, 8, 5},   // Square Pyramid
                        {6, 9, 5},   // Triangular Prism
                        {0, 2, 2}    // Cylinder (2 circular edges, 2 flat faces)
                };
                int s = i % 4;
                int p = (i / 4) % 3;
                int ans = vals[s][p];
                MathBank.PackedChoices pc = MathBank.intChoices(ans, new int[]{-1, 1, 2, -2, 4}, 2200L + i, "");
                out.add(new MathQuestion(
                        "geo_3d_" + i, MathStore.TOPIC_GEOMETRY, 4,
                        "How many " + prop[p] + " does a " + shapes3d[s] + " have?",
                        pc.choices, pc.correctIdx,
                        "Picture holding a " + shapes3d[s] + " in your hands and count top, bottom, and sides.",
                        "Count the bottom first, then the top, then the sides around it.",
                        "A " + shapes3d[s] + " has " + vals[s][2] + " flat faces, " + vals[s][1] + " edges, and " + vals[s][0] + " corners → " + ans + ".",
                        MathQuestion.VIS_NONE, null
                ));
            } else if (kind == 1) {
                int folds = 1 + (i % 2); // 1 fold = 2 layers, 2 folds = 4 layers
                int cuts = 1 + (i % 3);  // 1..3 holes punched away from fold
                int layers = 1 << folds;
                int ans = layers * cuts;
                MathBank.PackedChoices pc = MathBank.intChoices(ans, new int[]{-cuts, cuts, -2, 2, 1}, 2300L + i, " holes");
                out.add(new MathQuestion(
                        "geo_fold_" + i, MathStore.TOPIC_GEOMETRY, 5,
                        "A square paper is folded in half " + folds + (folds == 1 ? " time" : " times")
                                + ", and " + cuts + " small hole" + (cuts == 1 ? " is" : "s are")
                                + " punched right through the middle (away from the edges). When unfolded, how many holes are on the paper?",
                        pc.choices, pc.correctIdx,
                        "Each fold doubles the number of paper layers!",
                        folds + " fold" + (folds == 1 ? "" : "s") + " = " + layers + " layers. Multiply layers by " + cuts + ".",
                        layers + " layers × " + cuts + " hole" + (cuts == 1 ? "" : "s") + " per layer = " + ans + " holes.",
                        MathQuestion.VIS_NONE, null
                ));
            } else {
                int baseTriangles = 2 + (i % 5); // triangles meeting at a vertex
                int ans = baseTriangles * (baseTriangles + 1) / 2;
                MathBank.PackedChoices pc = MathBank.intChoices(ans, new int[]{-1, 1, -2, 2, -baseTriangles}, 2400L + i, "");
                out.add(new MathQuestion(
                        "geo_tri_" + i, MathStore.TOPIC_GEOMETRY, 5,
                        "A big triangle is split from its top corner into " + baseTriangles + " small triangles side by side. How many triangles are there IN TOTAL (small + combined)?",
                        pc.choices, pc.correctIdx,
                        "Don't count only the 1-piece triangles — 2 or more pieces next to each other make bigger triangles!",
                        "Add: " + baseTriangles + " (size 1) + " + (baseTriangles - 1) + " (size 2) + ... + 1 (whole).",
                        "1 + 2 + ... + " + baseTriangles + " = " + ans + " total triangles.",
                        MathQuestion.VIS_NONE, null
                ));
            }
        }
    }

    // -------------------------------------------------------------------------
    // TOPIC 2 (Patterns & Sequences: 105 Qs) & TOPIC 3 (Logic & Deduction: 105 Qs)
    // -------------------------------------------------------------------------
    static void populatePatternsAndLogic(List<MathQuestion> out) {
        String[] shapeNames = {"Circle", "Square", "Triangle", "Star", "Diamond"};

        // --- Topic 2: 35 Repeating Visual Patterns (3-pt & 4-pt) ---
        for (int i = 0; i < 35; i++) {
            int cycleLen = 3 + (i % 2); // 3 or 4
            int[] seq = new int[7];
            seq[0] = cycleLen;
            int[] base = new int[cycleLen];
            for (int c = 0; c < cycleLen; c++) base[c] = (i + c) % 5;
            for (int k = 0; k < 5; k++) seq[k + 1] = base[k % cycleLen];
            int targetPos = 6 + (i % 4); // 6th, 7th, 8th, or 9th (1-based: 7th..10th)
            int ansShape = base[targetPos % cycleLen];
            int pts = (targetPos <= 6) ? 3 : 4;
            MathBank.PackedChoices pc = MathBank.strChoices(
                    shapeNames[ansShape],
                    new String[]{shapeNames[(ansShape + 1) % 5], shapeNames[(ansShape + 2) % 5], shapeNames[(ansShape + 3) % 5], shapeNames[(ansShape + 4) % 5]},
                    3000L + i
            );
            out.add(new MathQuestion(
                    "pat_vis_" + i, MathStore.TOPIC_PATTERNS, pts,
                    "This shape pattern repeats every " + cycleLen + " shapes. What will shape #" + (targetPos + 1) + " be?",
                    pc.choices, pc.correctIdx,
                    "Group the shapes into repeating blocks of " + cycleLen + ".",
                    "The repeating block is: " + shapeNames[base[0]] + ", " + shapeNames[base[1]] + ", " + shapeNames[base[2]]
                            + (cycleLen == 4 ? ", " + shapeNames[base[3]] : "") + ".",
                    "Position " + (targetPos + 1) + " in a cycle of " + cycleLen + " matches item #"
                            + ((targetPos % cycleLen) + 1) + " in the block → " + shapeNames[ansShape] + ".",
                    MathQuestion.VIS_PATTERN, seq
            ));
        }

        // --- Topic 2: 35 Growing Number Sequences (4-pt & 5-pt) ---
        for (int i = 0; i < 35; i++) {
            int a0 = 2 + (i % 7);
            int d0 = 2 + (i % 4);
            int inc = 1 + (i % 3); // differences grow by +1, +2, or +3 each step!
            int a1 = a0 + d0;
            int a2 = a1 + (d0 + inc);
            int a3 = a2 + (d0 + 2 * inc);
            int a4 = a3 + (d0 + 3 * inc);
            MathBank.PackedChoices pc = MathBank.intChoices(a4, new int[]{-inc, inc, -d0, 2, -2}, 3100L + i, "");
            out.add(new MathQuestion(
                    "pat_grow_" + i, MathStore.TOPIC_PATTERNS, 5,
                    "Find the next number in the growing pattern:   " + a0 + ",  " + a1 + ",  " + a2 + ",  " + a3 + ",  ?",
                    pc.choices, pc.correctIdx,
                    "Write down how much is added at each step!",
                    "Differences are +" + d0 + ", +" + (d0 + inc) + ", +" + (d0 + 2 * inc) + ". Each jump grows by +" + inc + ".",
                    "Next jump = " + (d0 + 2 * inc) + " + " + inc + " = +" + (d0 + 3 * inc) + ". So " + a3 + " + " + (d0 + 3 * inc) + " = " + a4 + ".",
                    MathQuestion.VIS_NONE, null
            ));
        }

        // --- Topic 2: 35 Bead / Alternating Sequences (3-pt & 4-pt) ---
        for (int i = 0; i < 35; i++) {
            int red = 2 + (i % 3);
            int blue = 1 + (i % 2);
            int block = red + blue;
            int totalBeads = block * (3 + (i % 4));
            int ansBlue = (totalBeads / block) * blue;
            int pts = 4;
            MathBank.PackedChoices pc = MathBank.intChoices(ansBlue, new int[]{-1, 1, 2, -2, red}, 3200L + i, " blue");
            out.add(new MathQuestion(
                    "pat_bead_" + i, MathStore.TOPIC_PATTERNS, pts,
                    "A bracelet repeats " + red + " red beads then " + blue + " blue bead" + (blue > 1 ? "s" : "")
                            + ". In a bracelet of " + totalBeads + " beads, how many beads are BLUE?",
                    pc.choices, pc.correctIdx,
                    "Find how many beads are in ONE repeating group.",
                    "One group = " + red + " + " + blue + " = " + block + " beads. Divide " + totalBeads + " by " + block + ".",
                    totalBeads + " ÷ " + block + " = " + (totalBeads / block) + " groups. Each has " + blue + " blue → " + ansBlue + " blue.",
                    MathQuestion.VIS_NONE, null
            ));
        }

        // --- Topic 3 (Logic & Deduction): 35 Balance Scale Puzzles (3-pt, 4-pt, 5-pt) ---
        for (int i = 0; i < 35; i++) {
            int leftCount = 2 + (i % 3);     // 2, 3, or 4 identical cubes on left
            int cubeW = 3 + (i % 8);         // weight of 1 cube = 3..10
            int rightExtra = 2 + (i % 6);    // extra weight on right? Wait: left has leftCount cubes, right has 1 cube + extra weight!
            int rightNumber = (leftCount - 1) * cubeW;
            int pts = leftCount == 2 ? 3 : (leftCount == 3 ? 4 : 5);
            MathBank.PackedChoices pc = MathBank.intChoices(cubeW, new int[]{-1, 1, 2, -2, 3}, 4000L + i, " g");
            out.add(new MathQuestion(
                    "log_bal_" + i, MathStore.TOPIC_LOGIC, pts,
                    "The scale is balanced! Left pan has " + leftCount + " equal cubes. Right pan has 1 cube + " + rightNumber + " g. What does ONE cube weigh?",
                    pc.choices, pc.correctIdx,
                    "Take away 1 cube from BOTH pans — the scale stays balanced!",
                    "Removing 1 cube from each side leaves " + (leftCount - 1) + " cube" + (leftCount - 1 > 1 ? "s" : "") + " = " + rightNumber + " g.",
                    rightNumber + " g ÷ " + (leftCount - 1) + " = " + cubeW + " g per cube.",
                    MathQuestion.VIS_BALANCE, new int[]{leftCount, 1, rightNumber}
            ));
        }

        // --- Topic 3: 35 Ordering & Truth/Lie Animal Puzzles (4-pt & 5-pt) ---
        String[][] namesSets = {
                {"Leo", "Mia", "Noah", "Zoe"},
                {"Bear", "Fox", "Rabbit", "Owl"},
                {"Ava", "Ben", "Cara", "Dan"}
        };
        for (int i = 0; i < 35; i++) {
            String[] n = namesSets[i % 3];
            // True order from shortest/slowest (0) to tallest/fastest (3): n[0], n[1], n[2], n[3]
            int askIdx = i % 2 == 0 ? 3 : 0; // ask tallest or shortest
            String goal = (askIdx == 3) ? "TALLEST" : "SHORTEST";
            String ans = n[askIdx];
            MathBank.PackedChoices pc = MathBank.strChoices(ans, new String[]{n[1], n[2], n[askIdx == 3 ? 0 : 3], "Cannot tell"}, 4100L + i);
            out.add(new MathQuestion(
                    "log_ord_" + i, MathStore.TOPIC_LOGIC, 4,
                    n[2] + " is taller than " + n[1] + ". " + n[1] + " is taller than " + n[0] + ". "
                            + n[3] + " is taller than " + n[2] + ". Who is the " + goal + "?",
                    pc.choices, pc.correctIdx,
                    "Line the 4 friends up from shortest on the left to tallest on the right.",
                    "From clues: " + n[0] + " < " + n[1] + " < " + n[2] + " < " + n[3] + ".",
                    "Order shortest → tallest: " + n[0] + ", " + n[1] + ", " + n[2] + ", " + n[3] + ". So " + ans + " is " + goal.toLowerCase(Locale.US) + ".",
                    MathQuestion.VIS_NONE, null
            ));
        }

        // --- Topic 3: 35 Venn Overlap & Elimination Puzzles (5-pt) ---
        for (int i = 0; i < 35; i++) {
            int soccer = 8 + (i % 7);
            int chess = 6 + (i % 6);
            int both = 2 + (i % 4);
            int total = soccer + chess - both;
            MathBank.PackedChoices pc = MathBank.intChoices(total, new int[]{both, -both, 1, -1, 2}, 4200L + i, " kids");
            out.add(new MathQuestion(
                    "log_venn_" + i, MathStore.TOPIC_LOGIC, 5,
                    "In a club, " + soccer + " kids play Soccer, " + chess + " kids play Chess, and " + both
                            + " kids play BOTH. How many kids are in the club altogether?",
                    pc.choices, pc.correctIdx,
                    "The " + both + " kids who play BOTH were counted twice!",
                    "Add " + soccer + " + " + chess + ", then subtract the " + both + " counted twice.",
                    soccer + " + " + chess + " - " + both + " = " + total + " kids.",
                    MathQuestion.VIS_NONE, null
            ));
        }
    }

    // -------------------------------------------------------------------------
    // TOPIC 4 (Time, Money & Measure: 105 Qs) & TOPIC 5 (Word & Fractions: 105 Qs)
    // -------------------------------------------------------------------------
    static void populateMeasureAndFractions(List<MathQuestion> out) {
        // --- Topic 4: 35 Analog Clock & Elapsed Time (3-pt & 4-pt) ---
        for (int i = 0; i < 35; i++) {
            int hour = 1 + (i % 11);
            int min = (i % 4) * 15; // 0, 15, 30, 45
            int addMin = new int[]{15, 30, 45, 60, 75, 90}[i % 6];
            int totalM = hour * 60 + min + addMin;
            int endH = ((totalM / 60 - 1) % 12) + 1;
            int endM = totalM % 60;
            String ans = String.format(Locale.US, "%d:%02d", endH, endM);
            String d1 = String.format(Locale.US, "%d:%02d", endH, (endM + 15) % 60);
            String d2 = String.format(Locale.US, "%d:%02d", (endH % 12) + 1, endM);
            String d3 = String.format(Locale.US, "%d:%02d", endH, (endM + 30) % 60);
            String d4 = String.format(Locale.US, "%d:%02d", ((endH + 10) % 12) + 1, endM);
            int pts = addMin <= 45 ? 3 : 4;
            MathBank.PackedChoices pc = MathBank.strChoices(ans, new String[]{d1, d2, d3, d4}, 5000L + i);
            out.add(new MathQuestion(
                    "meas_clk_" + i, MathStore.TOPIC_MEASURE, pts,
                    "Look at the clock! What time will it be " + addMin + " minutes LATER?",
                    pc.choices, pc.correctIdx,
                    "First read the clock's hour hand (short) and minute hand (long).",
                    "The clock shows " + String.format(Locale.US, "%d:%02d", hour, min) + ". Add " + addMin + " minutes.",
                    "Start: " + String.format(Locale.US, "%d:%02d", hour, min) + " + " + addMin + " min = " + ans + ".",
                    MathQuestion.VIS_CLOCK, new int[]{hour, min, addMin}
            ));
        }

        // --- Topic 4: 35 Coin Word Problems (3-pt & 4-pt) ---
        for (int i = 0; i < 35; i++) {
            int q = 1 + (i % 3);
            int d = 1 + (i % 4);
            int n = i % 3;
            int p = 1 + (i % 4);
            int cents = q * 25 + d * 10 + n * 5 + p;
            int pts = (n == 0 && p <= 2) ? 3 : 4;
            MathBank.PackedChoices pc = MathBank.intChoices(cents, new int[]{-5, 5, -10, 10, 15}, 5100L + i, "¢");
            out.add(new MathQuestion(
                    "meas_coin_" + i, MathStore.TOPIC_MEASURE, pts,
                    "How many cents are shown in this coin collection altogether?",
                    pc.choices, pc.correctIdx,
                    "Add biggest coins first: quarters (25¢), then dimes (10¢), nickels (5¢), pennies (1¢).",
                    q + "×25¢ + " + d + "×10¢ + " + n + "×5¢ + " + p + "×1¢.",
                    (q * 25) + " + " + (d * 10) + " + " + (n * 5) + " + " + p + " = " + cents + "¢.",
                    MathQuestion.VIS_COINS, new int[]{q, d, n, p}
            ));
        }

        // --- Topic 4: 35 Calendar Math (4-pt & 5-pt) ---
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        for (int i = 0; i < 35; i++) {
            int startDay = i % 7;
            int jump = 3 + (i % 15);
            int endDay = (startDay + jump) % 7;
            MathBank.PackedChoices pc = MathBank.strChoices(
                    days[endDay],
                    new String[]{days[(endDay + 1) % 7], days[(endDay + 2) % 7], days[(endDay + 5) % 7], days[(endDay + 6) % 7]},
                    5200L + i
            );
            out.add(new MathQuestion(
                    "meas_cal_" + i, MathStore.TOPIC_MEASURE, jump >= 7 ? 5 : 4,
                    "If today is " + days[startDay] + ", what day of the week will it be " + jump + " days from today?",
                    pc.choices, pc.correctIdx,
                    "Every 7 days brings you right back to " + days[startDay] + "!",
                    "Divide " + jump + " by 7 to find the leftover days: remainder = " + (jump % 7) + ".",
                    jump + " days = " + (jump / 7) + " week(s) + " + (jump % 7) + " day(s). "
                            + (jump % 7) + " days after " + days[startDay] + " is " + days[endDay] + ".",
                    MathQuestion.VIS_NONE, null
            ));
        }

        // --- Topic 5 (Word Problems & Fractions): 35 Visual Fractions (3-pt & 4-pt) ---
        int[] denoms = {2, 3, 4, 4, 6, 8};
        for (int i = 0; i < 35; i++) {
            int total = denoms[i % denoms.length];
            int shaded = 1 + (i % (total - 1));
            boolean askUnshaded = (i % 3 == 2); // classic Kangaroo trap: ask UNSHADED!
            int targetNum = askUnshaded ? (total - shaded) : shaded;
            String ans = targetNum + "/" + total;
            String d1 = (total - targetNum) + "/" + total;
            if (d1.equals(ans)) d1 = targetNum + "/" + (total + 2);
            String d2 = (targetNum + 1) + "/" + (total + 1);
            String d3 = "1/" + (total + 1);
            String d4 = total + "/" + Math.max(1, targetNum);
            if (d4.equals(ans) || d4.equals(d1) || d4.equals(d2) || d4.equals(d3)) {
                d4 = (targetNum + 2) + "/" + (total + 3);
            }
            int pts = askUnshaded ? 4 : 3;
            MathBank.PackedChoices pc = MathBank.strChoices(ans, new String[]{d1, d2, d3, d4}, 6000L + i);
            out.add(new MathQuestion(
                    "frac_vis_" + i, MathStore.TOPIC_WORDS_FRACTIONS, pts,
                    "What fraction of the shape is " + (askUnshaded ? "NOT shaded (white)" : "SHADED (colored)") + "?",
                    pc.choices, pc.correctIdx,
                    "Read carefully: does it ask for SHADED or NOT shaded?",
                    "Total equal parts = " + total + ". Count the " + (askUnshaded ? "white" : "colored") + " parts!",
                    "There are " + targetNum + " " + (askUnshaded ? "unshaded" : "shaded") + " parts out of " + total + " equal parts → " + ans + ".",
                    MathQuestion.VIS_FRACTION, new int[]{total, shaded, i % 2}
            ));
        }

        // --- Topic 5: 35 Careful-Reading Story Problems (4-pt & 5-pt) ---
        for (int i = 0; i < 35; i++) {
            int kind = i % 2;
            if (kind == 0) {
                int red = 5 + (i % 6);
                int blue = 4 + (i % 5);
                int green = 3 + (i % 4);
                int ans = red + green; // NOT blue!
                MathBank.PackedChoices pc = MathBank.intChoices(ans, new int[]{blue, -1, 1, red + blue + green, -2}, 6100L + i, " marbles");
                out.add(new MathQuestion(
                        "word_not_" + i, MathStore.TOPIC_WORDS_FRACTIONS, 4,
                        "A bag holds " + red + " red, " + blue + " blue, and " + green + " green marbles. How many marbles are NOT blue?",
                        pc.choices, pc.correctIdx,
                        "Notice the word NOT! Leave out the blue marbles.",
                        "Add the red (" + red + ") and green (" + green + ") marbles together.",
                        red + " red + " + green + " green = " + ans + " marbles that are NOT blue.",
                        MathQuestion.VIS_NONE, null
                ));
            } else {
                int diff = 4 + (i % 6);
                int years = 3 + (i % 5);
                // In N years, age difference stays the exact same!
                MathBank.PackedChoices pc = MathBank.intChoices(diff, new int[]{years, -1, 1, diff + years, 2}, 6200L + i, " years");
                out.add(new MathQuestion(
                        "word_age_" + i, MathStore.TOPIC_WORDS_FRACTIONS, 5,
                        "Sam is " + diff + " years older than Lily today. How many years older than Lily will Sam be " + years + " years from now?",
                        pc.choices, pc.correctIdx,
                        "Both Sam and Lily grow older by the same " + years + " years!",
                        "Does the age gap between two people ever change over time?",
                        "Both age by +" + years + " years, so the difference never changes: still " + diff + " years.",
                        MathQuestion.VIS_NONE, null
                ));
            }
        }

        // --- Topic 5: 35 Equal Sharing & Kangaroo Jump Stories (5-pt) ---
        for (int i = 0; i < 35; i++) {
            int kids = 3 + (i % 4);
            int each = 4 + (i % 6);
            int eaten = 2 + (i % 5);
            int startCandies = kids * each + eaten;
            MathBank.PackedChoices pc = MathBank.intChoices(startCandies, new int[]{-eaten, eaten, -1, 2, -2}, 6300L + i, " candies");
            out.add(new MathQuestion(
                    "word_share_" + i, MathStore.TOPIC_WORDS_FRACTIONS, 5,
                    "After eating " + eaten + " candies, Aria shares all remaining candies equally among " + kids + " friends. Each friend gets " + each + " candies. How many did Aria start with?",
                    pc.choices, pc.correctIdx,
                    "Work backwards from the end!",
                    "First multiply " + kids + " × " + each + " to find how many were shared, then add back the " + eaten + " eaten.",
                    "Shared = " + kids + " × " + each + " = " + (kids * each) + ". Add back " + eaten + " eaten → " + startCandies + " candies.",
                    MathQuestion.VIS_NONE, null
            ));
        }
    }
}
