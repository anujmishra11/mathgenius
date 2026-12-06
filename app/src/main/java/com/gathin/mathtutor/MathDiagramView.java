package com.gathin.mathtutor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolution-independent vector Canvas renderer for Math Kangaroo Grade 2 diagrams
 * (3D stacked cubes, analog clocks, symmetry shapes, fractions, coins, balance scales, patterns, number lines).
 * Supports visual Hint 2 overlays and post-answer Visual Explanation perspective/breakdown views.
 */
final class MathDiagramView extends View {

    private static final Pattern EQ_PATTERN =
            Pattern.compile("(\\d+)\\s*([+\\-×x*÷/])\\s*(\\d+)\\s*=\\s*(\\d+)");

    private int visualType = MathQuestion.VIS_NONE;
    private int[] args = new int[0];
    private boolean showVisualHint = false;
    private boolean explainMode = false;
    private float textScale = 1.0f;
    private String explainSource = "";
    private String answerSource = "";

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();

    MathDiagramView(Context context) {
        super(context);
        strokePaint.setStyle(Paint.Style.STROKE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        hintPaint.setStyle(Paint.Style.STROKE);
        hintPaint.setColor(0xFFFBBF24);
    }

    void bind(int visualType, int[] args, boolean showVisualHint) {
        this.visualType = visualType;
        this.args = args != null ? args : new int[0];
        this.showVisualHint = showVisualHint;
        this.explainMode = false;
        this.explainSource = "";
        this.answerSource = "";
        invalidate();
    }

    void bindExplain(MathQuestion q) {
        if (q == null) return;
        this.visualType = q.visualType;
        this.args = q.vArgs != null ? q.vArgs : new int[0];
        this.showVisualHint = true;
        this.explainMode = true;
        this.explainSource = q.explanation != null ? q.explanation : "";
        this.answerSource = (q.choices != null && q.correctIdx >= 0 && q.correctIdx < q.choices.length)
                ? q.choices[q.correctIdx] : "";
        invalidate();
    }

    void setVisualHint(boolean show) {
        this.showVisualHint = show;
        invalidate();
    }

    void setTextScale(float scale) {
        this.textScale = Math.max(0.8f, Math.min(1.3f, scale));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;
        float d = getResources().getDisplayMetrics().density * textScale;

        // Subtle blueprint graph-paper grid
        strokePaint.setColor(0x1494E2CD);
        strokePaint.setStrokeWidth(1f);
        float gStep = 22f * d;
        for (float gx = gStep; gx < w; gx += gStep) {
            canvas.drawLine(gx, 0, gx, h, strokePaint);
        }
        for (float gy = gStep; gy < h; gy += gStep) {
            canvas.drawLine(0, gy, w, gy, strokePaint);
        }

        if (explainMode) {
            drawExplain(canvas, w, h, d);
            return;
        }
        if (visualType == MathQuestion.VIS_NONE) return;

        switch (visualType) {
            case MathQuestion.VIS_CUBES:
                drawCubes(canvas, w, h, d);
                break;
            case MathQuestion.VIS_CLOCK:
                drawClock(canvas, w, h, d);
                break;
            case MathQuestion.VIS_FRACTION:
                drawFraction(canvas, w, h, d);
                break;
            case MathQuestion.VIS_COINS:
                drawCoins(canvas, w, h, d);
                break;
            case MathQuestion.VIS_BALANCE:
                drawBalance(canvas, w, h, d);
                break;
            case MathQuestion.VIS_PATTERN:
                drawPattern(canvas, w, h, d);
                break;
            case MathQuestion.VIS_SYMMETRY:
                drawSymmetry(canvas, w, h, d);
                break;
            case MathQuestion.VIS_NUMBER_LINE:
                drawNumberLine(canvas, w, h, d);
                break;
        }
    }

    private void drawCubes(Canvas canvas, float w, float h, float d) {
        if (args.length < 9) return;
        float unit = Math.min(w / 9.5f, h / 7.5f);
        float dx = unit * 0.86f;
        float dy = unit * 0.45f;
        float startX = w * 0.5f;
        float baseY = h * 0.68f;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int height = args[row * 3 + col];
                for (int z = 0; z < height; z++) {
                    float cx = startX + (col - row) * dx;
                    float cy = baseY + (col + row) * dy - z * unit * 0.92f;
                    drawUnitCube(canvas, cx, cy, dx, dy, unit * 0.92f, d);
                }
                if (showVisualHint && height > 0) {
                    float cx = startX + (col - row) * dx;
                    float cy = baseY + (col + row) * dy - (height - 1) * unit * 0.92f;
                    textPaint.setColor(0xFF0F172A);
                    textPaint.setTextSize(12f * d);
                    textPaint.setFakeBoldText(true);
                    canvas.drawText(String.valueOf(height), cx, cy - unit * 0.1f, textPaint);
                }
            }
        }
    }

    private void drawUnitCube(Canvas canvas, float cx, float cy, float dx, float dy, float ch, float d) {
        // Top face
        path.reset();
        path.moveTo(cx, cy - dy);
        path.lineTo(cx + dx, cy);
        path.lineTo(cx, cy + dy);
        path.lineTo(cx - dx, cy);
        path.close();
        paint.setColor(0xFF7DD3FC);
        canvas.drawPath(path, paint);

        // Left face
        path.reset();
        path.moveTo(cx - dx, cy);
        path.lineTo(cx, cy + dy);
        path.lineTo(cx, cy + dy + ch);
        path.lineTo(cx - dx, cy + ch);
        path.close();
        paint.setColor(0xFF38BDF8);
        canvas.drawPath(path, paint);

        // Right face
        path.reset();
        path.moveTo(cx + dx, cy);
        path.lineTo(cx, cy + dy);
        path.lineTo(cx, cy + dy + ch);
        path.lineTo(cx + dx, cy + ch);
        path.close();
        paint.setColor(0xFF0284C7);
        canvas.drawPath(path, paint);

        strokePaint.setColor(0xFF0F172A);
        strokePaint.setStrokeWidth(1.4f * d);
        path.reset();
        path.moveTo(cx, cy - dy);
        path.lineTo(cx + dx, cy);
        path.lineTo(cx + dx, cy + ch);
        path.lineTo(cx, cy + dy + ch);
        path.lineTo(cx - dx, cy + ch);
        path.lineTo(cx - dx, cy);
        path.close();
        canvas.drawPath(path, strokePaint);
        canvas.drawLine(cx - dx, cy, cx, cy + dy, strokePaint);
        canvas.drawLine(cx + dx, cy, cx, cy + dy, strokePaint);
        canvas.drawLine(cx, cy + dy, cx, cy + dy + ch, strokePaint);
    }

    private void drawClock(Canvas canvas, float w, float h, float d) {
        if (args.length < 3) return;
        int hour = args[0];
        int min = args[1];
        int addMin = args[2];
        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float rad = Math.min(w, h) * 0.42f;

        paint.setColor(0xFF1E293B);
        canvas.drawCircle(cx, cy, rad, paint);
        strokePaint.setColor(0xFFFBBF24);
        strokePaint.setStrokeWidth(2.5f * d);
        canvas.drawCircle(cx, cy, rad, strokePaint);

        if (showVisualHint) {
            float startDeg = (min / 60f) * 360f - 90f;
            float sweepDeg = (addMin / 60f) * 360f;
            paint.setColor(0x3334D399);
            rect.set(cx - rad * 0.85f, cy - rad * 0.85f, cx + rad * 0.85f, cy + rad * 0.85f);
            canvas.drawArc(rect, startDeg, sweepDeg, true, paint);
        }

        textPaint.setColor(0xFFF8FAFC);
        textPaint.setTextSize(12f * d);
        textPaint.setFakeBoldText(true);
        for (int n = 1; n <= 12; n++) {
            double a = Math.toRadians(n * 30 - 90);
            float tx = cx + (float) Math.cos(a) * (rad * 0.78f);
            float ty = cy + (float) Math.sin(a) * (rad * 0.78f) + 4f * d;
            canvas.drawText(String.valueOf(n), tx, ty, textPaint);
        }

        double minAng = Math.toRadians((min / 60.0) * 360.0 - 90.0);
        double hrAng = Math.toRadians(((hour % 12) + min / 60.0) * 30.0 - 90.0);

        strokePaint.setColor(0xFFF8FAFC);
        strokePaint.setStrokeWidth(3.5f * d);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawLine(cx, cy, cx + (float) Math.cos(hrAng) * rad * 0.46f, cy + (float) Math.sin(hrAng) * rad * 0.46f, strokePaint);

        strokePaint.setColor(0xFF38BDF8);
        strokePaint.setStrokeWidth(2.4f * d);
        canvas.drawLine(cx, cy, cx + (float) Math.cos(minAng) * rad * 0.68f, cy + (float) Math.sin(minAng) * rad * 0.68f, strokePaint);

        paint.setColor(0xFFFBBF24);
        canvas.drawCircle(cx, cy, 4f * d, paint);
    }

    private void drawFraction(Canvas canvas, float w, float h, float d) {
        if (args.length < 3) return;
        int total = args[0];
        int shaded = args[1];
        int shape = args[2];

        if (shape == 0) {
            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float rad = Math.min(w, h) * 0.40f;
            rect.set(cx - rad, cy - rad, cx + rad, cy + rad);
            float sweep = 360f / total;
            for (int i = 0; i < total; i++) {
                paint.setColor(i < shaded ? 0xFF38BDF8 : 0xFFF8FAFC);
                canvas.drawArc(rect, -90f + i * sweep, sweep, true, paint);
                strokePaint.setColor(0xFF0F172A);
                strokePaint.setStrokeWidth(2f * d);
                canvas.drawArc(rect, -90f + i * sweep, sweep, true, strokePaint);
            }
        } else {
            float bw = w * 0.78f;
            float bh = h * 0.42f;
            float left = (w - bw) * 0.5f;
            float top = (h - bh) * 0.5f;
            float sw = bw / total;
            for (int i = 0; i < total; i++) {
                paint.setColor(i < shaded ? 0xFFF59E0B : 0xFFF8FAFC);
                canvas.drawRect(left + i * sw, top, left + (i + 1) * sw, top + bh, paint);
                strokePaint.setColor(0xFF0F172A);
                strokePaint.setStrokeWidth(2f * d);
                canvas.drawRect(left + i * sw, top, left + (i + 1) * sw, top + bh, strokePaint);
            }
        }
    }

    private void drawCoins(Canvas canvas, float w, float h, float d) {
        if (args.length < 4) return;
        int[] counts = {args[0], args[1], args[2], args[3]};
        String[] labels = {"25¢", "10¢", "5¢", "1¢"};
        int[] colors = {0xFF94A3B8, 0xFFCBD5E1, 0xFF64748B, 0xFFD97706};
        float[] radii = {21f * d, 16f * d, 18f * d, 15f * d};

        int totalCoins = counts[0] + counts[1] + counts[2] + counts[3];
        float spacing = Math.min(w / Math.max(1, totalCoins + 1), 46f * d);
        float startX = w * 0.5f - ((totalCoins - 1) * spacing) * 0.5f;
        float cy = h * 0.5f;

        int idx = 0;
        for (int t = 0; t < 4; t++) {
            for (int k = 0; k < counts[t]; k++) {
                float cx = startX + idx * spacing;
                paint.setColor(colors[t]);
                canvas.drawCircle(cx, cy, radii[t], paint);
                strokePaint.setColor(0xFF0F172A);
                strokePaint.setStrokeWidth(1.6f * d);
                canvas.drawCircle(cx, cy, radii[t], strokePaint);
                textPaint.setColor(Color.WHITE);
                textPaint.setTextSize(11f * d);
                textPaint.setFakeBoldText(true);
                canvas.drawText(labels[t], cx, cy + 4f * d, textPaint);
                idx++;
            }
        }
    }

    private void drawBalance(Canvas canvas, float w, float h, float d) {
        if (args.length < 3) return;
        int leftCubes = args[0];
        int rightCubes = args[1];
        int rightG = args[2];

        float cx = w * 0.5f;
        float beamY = h * 0.62f;
        float halfSpan = w * 0.30f;

        // Fulcrum triangle
        path.reset();
        path.moveTo(cx, beamY);
        path.lineTo(cx - 18f * d, beamY + 28f * d);
        path.lineTo(cx + 18f * d, beamY + 28f * d);
        path.close();
        paint.setColor(0xFFF59E0B);
        canvas.drawPath(path, paint);

        // Beam & pans
        strokePaint.setColor(0xFFE2E8F0);
        strokePaint.setStrokeWidth(3f * d);
        canvas.drawLine(cx - halfSpan, beamY, cx + halfSpan, beamY, strokePaint);
        canvas.drawLine(cx - halfSpan - 36f * d, beamY - 4f * d, cx - halfSpan + 36f * d, beamY - 4f * d, strokePaint);
        canvas.drawLine(cx + halfSpan - 36f * d, beamY - 4f * d, cx + halfSpan + 36f * d, beamY - 4f * d, strokePaint);

        // Left cubes
        float box = 20f * d;
        float lx0 = cx - halfSpan - (leftCubes * (box + 4f * d)) * 0.5f;
        for (int i = 0; i < leftCubes; i++) {
            paint.setColor(0xFF38BDF8);
            canvas.drawRect(lx0 + i * (box + 4f * d), beamY - 6f * d - box, lx0 + i * (box + 4f * d) + box, beamY - 6f * d, paint);
        }

        // Right: 1 cube + weight block
        float rx = cx + halfSpan;
        paint.setColor(0xFF38BDF8);
        canvas.drawRect(rx - box - 6f * d, beamY - 6f * d - box, rx - 6f * d, beamY - 6f * d, paint);
        paint.setColor(0xFF34D399);
        canvas.drawRoundRect(rx + 2f * d, beamY - 6f * d - box * 1.2f, rx + 42f * d, beamY - 6f * d, 4f * d, 4f * d, paint);
        textPaint.setColor(0xFF0F172A);
        textPaint.setTextSize(11f * d);
        textPaint.setFakeBoldText(true);
        canvas.drawText(rightG + "g", rx + 22f * d, beamY - 12f * d, textPaint);
        if (rightCubes < 0) {} // unused lint silence
    }

    private void drawPattern(Canvas canvas, float w, float h, float d) {
        if (args.length < 6) return;
        float cy = h * 0.5f;
        float spacing = w / 7f;
        float sz = Math.min(spacing * 0.34f, h * 0.28f);

        for (int i = 0; i < 6; i++) {
            float cx = spacing * (i + 1);
            if (i < 5) {
                drawShapeToken(canvas, cx, cy, sz, args[i + 1], d);
            } else {
                paint.setColor(0xFF1E293B);
                canvas.drawCircle(cx, cy, sz, paint);
                strokePaint.setColor(0xFFFBBF24);
                strokePaint.setStrokeWidth(2f * d);
                canvas.drawCircle(cx, cy, sz, strokePaint);
                textPaint.setColor(0xFFFBBF24);
                textPaint.setTextSize(18f * d);
                textPaint.setFakeBoldText(true);
                canvas.drawText("?", cx, cy + 6f * d, textPaint);
            }
        }
        if (showVisualHint) {
            int cyc = args[0];
            hintPaint.setStrokeWidth(2f * d);
            hintPaint.setPathEffect(new DashPathEffect(new float[]{6f * d, 4f * d}, 0));
            canvas.drawRoundRect(spacing * 0.5f, cy - sz * 1.35f, spacing * (cyc + 0.5f), cy + sz * 1.35f, 8f * d, 8f * d, hintPaint);
            hintPaint.setPathEffect(null);
        }
    }

    private void drawShapeToken(Canvas canvas, float cx, float cy, float sz, int type, float d) {
        int[] cols = {0xFF38BDF8, 0xFF34D399, 0xFFF472B6, 0xFFFBBF24, 0xFFA78BFA};
        paint.setColor(cols[type % 5]);
        if (type == 0) {
            canvas.drawCircle(cx, cy, sz, paint);
        } else if (type == 1) {
            canvas.drawRect(cx - sz, cy - sz, cx + sz, cy + sz, paint);
        } else if (type == 2) {
            path.reset();
            path.moveTo(cx, cy - sz);
            path.lineTo(cx + sz, cy + sz);
            path.lineTo(cx - sz, cy + sz);
            path.close();
            canvas.drawPath(path, paint);
        } else if (type == 3) {
            path.reset();
            for (int k = 0; k < 10; k++) {
                double a = Math.toRadians(-90 + k * 36);
                float r = (k % 2 == 0) ? sz : sz * 0.42f;
                float x = cx + (float) Math.cos(a) * r;
                float y = cy + (float) Math.sin(a) * r;
                if (k == 0) path.moveTo(x, y);
                else path.lineTo(x, y);
            }
            path.close();
            canvas.drawPath(path, paint);
        } else {
            path.reset();
            path.moveTo(cx, cy - sz);
            path.lineTo(cx + sz, cy);
            path.lineTo(cx, cy + sz);
            path.lineTo(cx - sz, cy);
            path.close();
            canvas.drawPath(path, paint);
        }
        if (d < 0) {} // unused lint silence
    }

    private void drawSymmetry(Canvas canvas, float w, float h, float d) {
        if (args.length < 1) return;
        int shapeId = args[0];
        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float sz = Math.min(w, h) * 0.34f;

        paint.setColor(0xFF38BDF8);
        if (shapeId == 0) { // Rectangle
            canvas.drawRect(cx - sz * 1.4f, cy - sz * 0.8f, cx + sz * 1.4f, cy + sz * 0.8f, paint);
        } else if (shapeId == 1) { // Square
            canvas.drawRect(cx - sz, cy - sz, cx + sz, cy + sz, paint);
        } else if (shapeId == 2) { // Heart
            path.reset();
            path.moveTo(cx, cy + sz);
            path.cubicTo(cx - sz * 1.6f, cy + sz * 0.1f, cx - sz * 1.1f, cy - sz * 1.1f, cx, cy - sz * 0.35f);
            path.cubicTo(cx + sz * 1.1f, cy - sz * 1.1f, cx + sz * 1.6f, cy + sz * 0.1f, cx, cy + sz);
            path.close();
            canvas.drawPath(path, paint);
        } else if (shapeId == 3) { // Arrow right
            path.reset();
            path.moveTo(cx - sz * 1.2f, cy - sz * 0.4f);
            path.lineTo(cx + sz * 0.2f, cy - sz * 0.4f);
            path.lineTo(cx + sz * 0.2f, cy - sz * 0.9f);
            path.lineTo(cx + sz * 1.2f, cy);
            path.lineTo(cx + sz * 0.2f, cy + sz * 0.9f);
            path.lineTo(cx + sz * 0.2f, cy + sz * 0.4f);
            path.lineTo(cx - sz * 1.2f, cy + sz * 0.4f);
            path.close();
            canvas.drawPath(path, paint);
        } else if (shapeId == 4) { // L-shape (0 lines)
            path.reset();
            path.moveTo(cx - sz, cy - sz);
            path.lineTo(cx - sz * 0.2f, cy - sz);
            path.lineTo(cx - sz * 0.2f, cy + sz * 0.2f);
            path.lineTo(cx + sz, cy + sz * 0.2f);
            path.lineTo(cx + sz, cy + sz);
            path.lineTo(cx - sz, cy + sz);
            path.close();
            canvas.drawPath(path, paint);
        } else { // Plus cross
            float t = sz * 0.38f;
            canvas.drawRect(cx - t, cy - sz, cx + t, cy + sz, paint);
            canvas.drawRect(cx - sz, cy - t, cx + sz, cy + t, paint);
        }

        if (showVisualHint) {
            hintPaint.setStrokeWidth(2.2f * d);
            hintPaint.setPathEffect(new DashPathEffect(new float[]{6f * d, 4f * d}, 0));
            if (shapeId == 0 || shapeId == 1 || shapeId == 5) {
                canvas.drawLine(cx, cy - sz * 1.25f, cx, cy + sz * 1.25f, hintPaint);
                canvas.drawLine(cx - sz * 1.5f, cy, cx + sz * 1.5f, cy, hintPaint);
                if (shapeId == 1 || shapeId == 5) {
                    canvas.drawLine(cx - sz * 1.15f, cy - sz * 1.15f, cx + sz * 1.15f, cy + sz * 1.15f, hintPaint);
                    canvas.drawLine(cx - sz * 1.15f, cy + sz * 1.15f, cx + sz * 1.15f, cy - sz * 1.15f, hintPaint);
                }
            } else if (shapeId == 2) {
                canvas.drawLine(cx, cy - sz * 1.2f, cx, cy + sz * 1.2f, hintPaint);
            } else if (shapeId == 3) {
                canvas.drawLine(cx - sz * 1.4f, cy, cx + sz * 1.4f, cy, hintPaint);
            }
            hintPaint.setPathEffect(null);
        }
    }

    private void drawNumberLine(Canvas canvas, float w, float h, float d) {
        if (args.length < 4) return;
        int start = args[0];
        int step = args[1];
        int count = args[2];
        int missingIdx = args[3];

        float y = h * 0.60f;
        float margin = w * 0.10f;
        float span = (w - 2 * margin) / (count - 1);

        strokePaint.setColor(0xFF94A3B8);
        strokePaint.setStrokeWidth(2.2f * d);
        canvas.drawLine(margin, y, w - margin, y, strokePaint);

        for (int i = 0; i < count; i++) {
            float x = margin + i * span;
            paint.setColor(i == missingIdx ? 0xFFF59E0B : 0xFF38BDF8);
            canvas.drawCircle(x, y, 5f * d, paint);

            textPaint.setColor(i == missingIdx ? 0xFFFBBF24 : Color.WHITE);
            textPaint.setTextSize(14f * d);
            textPaint.setFakeBoldText(true);
            String lbl = (i == missingIdx) ? "?" : String.valueOf(start + i * step);
            canvas.drawText(lbl, x, y + 24f * d, textPaint);

            if (showVisualHint && i < count - 1) {
                hintPaint.setStrokeWidth(1.6f * d);
                rect.set(x, y - 34f * d, x + span, y);
                canvas.drawArc(rect, 180f, 180f, false, hintPaint);
                textPaint.setColor(0xFFFBBF24);
                textPaint.setTextSize(11f * d);
                canvas.drawText("+" + step, x + span * 0.5f, y - 38f * d, textPaint);
            }
        }
    }

    // -------------------------------------------------------------------------
    // POST-ANSWER VISUAL EXPLANATIONS (PERSPECTIVE / BREAKDOWN)
    // -------------------------------------------------------------------------
    private void drawExplain(Canvas canvas, float w, float h, float d) {
        switch (visualType) {
            case MathQuestion.VIS_CUBES:
                drawExplainCubes(canvas, w, h, d);
                break;
            case MathQuestion.VIS_CLOCK:
                drawExplainClock(canvas, w, h, d);
                break;
            case MathQuestion.VIS_PATTERN:
                drawExplainPattern(canvas, w, h, d);
                break;
            case MathQuestion.VIS_COINS:
                drawExplainCoins(canvas, w, h, d);
                break;
            case MathQuestion.VIS_BALANCE:
                drawExplainBalance(canvas, w, h, d);
                break;
            case MathQuestion.VIS_NUMBER_LINE:
                drawExplainNumberLine(canvas, w, h, d);
                break;
            case MathQuestion.VIS_FRACTION:
                drawFraction(canvas, w, h, d);
                textPaint.setColor(0xFFFDE68A);
                textPaint.setTextSize(11.5f * d);
                textPaint.setFakeBoldText(true);
                if (args.length >= 2) {
                    canvas.drawText("Shaded " + args[1] + " of " + args[0] + " equal parts", w * 0.5f, h - 8f * d, textPaint);
                }
                break;
            case MathQuestion.VIS_SYMMETRY:
                drawSymmetry(canvas, w, h, d);
                break;
            default:
                drawExplainTextVisual(canvas, w, h, d);
                break;
        }
    }

    private void drawExplainCubes(Canvas canvas, float w, float h, float d) {
        if (args.length < 9) return;
        // Top-down bird's-eye grid on left + row sums on right so hidden back cubes are obvious
        float cell = Math.min(w * 0.14f, h * 0.24f);
        float gx0 = w * 0.16f;
        float gy0 = (h - cell * 3f) * 0.54f;

        textPaint.setColor(0xFF94E2CD);
        textPaint.setTextSize(10.5f * d);
        textPaint.setFakeBoldText(true);
        canvas.drawText("TOP VIEW (heights)", gx0 + cell * 1.5f, gy0 - 8f * d, textPaint);

        int[] cellCols = {0xFF1E293B, 0xFF0284C7, 0xFF0D9488, 0xFFD97706, 0xFFDB2777};
        int grandTotal = 0;
        for (int r = 0; r < 3; r++) {
            int rowSum = 0;
            for (int c = 0; c < 3; c++) {
                int v = args[r * 3 + c];
                rowSum += v;
                grandTotal += v;
                float x = gx0 + c * cell;
                float y = gy0 + r * cell;
                paint.setColor(cellCols[Math.min(v, cellCols.length - 1)]);
                canvas.drawRoundRect(x + 2f * d, y + 2f * d, x + cell - 2f * d, y + cell - 2f * d, 4f * d, 4f * d, paint);
                strokePaint.setColor(0x66FFFFFF);
                strokePaint.setStrokeWidth(1.2f * d);
                canvas.drawRoundRect(x + 2f * d, y + 2f * d, x + cell - 2f * d, y + cell - 2f * d, 4f * d, 4f * d, strokePaint);
                textPaint.setColor(Color.WHITE);
                textPaint.setTextSize(12.5f * d);
                canvas.drawText(String.valueOf(v), x + cell * 0.5f, y + cell * 0.65f, textPaint);
            }
            textPaint.setColor(0xFFFDE68A);
            textPaint.setTextSize(11.5f * d);
            canvas.drawText("→ " + rowSum, gx0 + cell * 3.45f, gy0 + r * cell + cell * 0.64f, textPaint);
        }

        // Right summary pill
        float rx = w * 0.68f;
        float ry = h * 0.5f;
        paint.setColor(0x2234D399);
        canvas.drawRoundRect(rx - 52f * d, ry - 26f * d, rx + 52f * d, ry + 26f * d, 10f * d, 10f * d, paint);
        strokePaint.setColor(0xFF34D399);
        strokePaint.setStrokeWidth(1.5f * d);
        canvas.drawRoundRect(rx - 52f * d, ry - 26f * d, rx + 52f * d, ry + 26f * d, 10f * d, 10f * d, strokePaint);
        textPaint.setColor(0xFF34D399);
        textPaint.setTextSize(11f * d);
        canvas.drawText("TOTAL CUBES", rx, ry - 4f * d, textPaint);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(16f * d);
        canvas.drawText(String.valueOf(grandTotal), rx, ry + 16f * d, textPaint);
    }

    private void drawExplainClock(Canvas canvas, float w, float h, float d) {
        if (args.length < 3) return;
        int hr = args[0];
        int min = args[1];
        int add = args[2];
        int totalMin = hr * 60 + min + add;
        int endHr = ((totalMin / 60 - 1) % 12 + 12) % 12 + 1;
        int endMin = totalMin % 60;

        float rad = Math.min(w * 0.16f, h * 0.36f);
        drawMiniClock(canvas, w * 0.24f, h * 0.48f, rad, hr, min, 0, "START", d);
        drawMiniClock(canvas, w * 0.76f, h * 0.48f, rad, endHr, endMin, 0, "AFTER +" + add + "m", d);

        // Center arrow
        strokePaint.setColor(0xFF34D399);
        strokePaint.setStrokeWidth(2.4f * d);
        canvas.drawLine(w * 0.43f, h * 0.48f, w * 0.57f, h * 0.48f, strokePaint);
        textPaint.setColor(0xFFFDE68A);
        textPaint.setTextSize(12f * d);
        textPaint.setFakeBoldText(true);
        canvas.drawText("+" + add + " min", w * 0.5f, h * 0.40f, textPaint);
    }

    private void drawMiniClock(Canvas canvas, float cx, float cy, float rad, int hr, int min, int addMin, String label, float d) {
        paint.setColor(0xFF1E293B);
        canvas.drawCircle(cx, cy, rad, paint);
        strokePaint.setColor(0xFFFBBF24);
        strokePaint.setStrokeWidth(2f * d);
        canvas.drawCircle(cx, cy, rad, strokePaint);

        double minAng = Math.toRadians((min / 60.0) * 360.0 - 90.0);
        double hrAng = Math.toRadians(((hr % 12) + min / 60.0) * 30.0 - 90.0);
        strokePaint.setColor(0xFFF8FAFC);
        strokePaint.setStrokeWidth(2.8f * d);
        canvas.drawLine(cx, cy, cx + (float) Math.cos(hrAng) * rad * 0.48f, cy + (float) Math.sin(hrAng) * rad * 0.48f, strokePaint);
        strokePaint.setColor(0xFF38BDF8);
        strokePaint.setStrokeWidth(2f * d);
        canvas.drawLine(cx, cy, cx + (float) Math.cos(minAng) * rad * 0.72f, cy + (float) Math.sin(minAng) * rad * 0.72f, strokePaint);

        textPaint.setColor(0xFF94E2CD);
        textPaint.setTextSize(10f * d);
        textPaint.setFakeBoldText(true);
        canvas.drawText(label + String.format(" (%d:%02d)", hr, min), cx, cy + rad + 14f * d, textPaint);
        if (addMin < 0) {}
    }

    private void drawExplainPattern(Canvas canvas, float w, float h, float d) {
        if (args.length < 6) return;
        int cyc = Math.max(1, args[0]);
        int nextShape = args[1 + (5 % cyc)];
        float cy = h * 0.45f;
        float spacing = w / 7f;
        float sz = Math.min(spacing * 0.32f, h * 0.25f);

        for (int i = 0; i < 6; i++) {
            float cx = spacing * (i + 1);
            int shapeType = (i < 5) ? args[i + 1] : nextShape;
            drawShapeToken(canvas, cx, cy, sz, shapeType, d);
            if (i == 5) {
                strokePaint.setColor(0xFF34D399);
                strokePaint.setStrokeWidth(2.4f * d);
                canvas.drawCircle(cx, cy, sz * 1.28f, strokePaint);
            }
        }
        // Bracket showing repeating cycle
        hintPaint.setStrokeWidth(2f * d);
        hintPaint.setPathEffect(new DashPathEffect(new float[]{5f * d, 3f * d}, 0));
        canvas.drawRoundRect(spacing * 0.55f, cy - sz * 1.35f, spacing * (cyc + 0.45f), cy + sz * 1.35f, 8f * d, 8f * d, hintPaint);
        hintPaint.setPathEffect(null);

        textPaint.setColor(0xFFFDE68A);
        textPaint.setTextSize(10.5f * d);
        textPaint.setFakeBoldText(true);
        canvas.drawText("Repeats every " + cyc + " shapes", w * 0.5f, h - 8f * d, textPaint);
    }

    private void drawExplainCoins(Canvas canvas, float w, float h, float d) {
        if (args.length < 4) return;
        int[] counts = {args[0], args[1], args[2], args[3]};
        int[] vals = {25, 10, 5, 1};
        String[] labels = {"25¢", "10¢", "5¢", "1¢"};
        int[] colors = {0xFF94A3B8, 0xFFCBD5E1, 0xFF64748B, 0xFFD97706};
        int totalCoins = counts[0] + counts[1] + counts[2] + counts[3];
        float spacing = Math.min(w / Math.max(1, totalCoins + 1), 46f * d);
        float startX = w * 0.5f - ((totalCoins - 1) * spacing) * 0.5f;
        float cy = h * 0.40f;

        int running = 0;
        int idx = 0;
        for (int t = 0; t < 4; t++) {
            for (int k = 0; k < counts[t]; k++) {
                float cx = startX + idx * spacing;
                running += vals[t];
                paint.setColor(colors[t]);
                canvas.drawCircle(cx, cy, 15f * d, paint);
                textPaint.setColor(Color.WHITE);
                textPaint.setTextSize(10f * d);
                textPaint.setFakeBoldText(true);
                canvas.drawText(labels[t], cx, cy + 3.5f * d, textPaint);

                textPaint.setColor(0xFF34D399);
                textPaint.setTextSize(9.5f * d);
                canvas.drawText(running + "¢", cx, cy + 29f * d, textPaint);
                idx++;
            }
        }
    }

    private void drawExplainBalance(Canvas canvas, float w, float h, float d) {
        if (args.length < 3) return;
        int leftCubes = args[0];
        int rightG = args[2];
        int remCubes = Math.max(1, leftCubes - 1);
        int perCube = rightG / remCubes;

        textPaint.setColor(0xFFFDE68A);
        textPaint.setTextSize(11f * d);
        textPaint.setFakeBoldText(true);
        canvas.drawText("Remove 1 cube from both sides:", w * 0.5f, 18f * d, textPaint);

        float box = 20f * d;
        float cy = h * 0.54f;
        float lx = w * 0.25f - (remCubes * (box + 4f * d)) * 0.5f;
        for (int i = 0; i < remCubes; i++) {
            paint.setColor(0xFF38BDF8);
            canvas.drawRect(lx + i * (box + 4f * d), cy - box * 0.5f, lx + i * (box + 4f * d) + box, cy + box * 0.5f, paint);
        }
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(16f * d);
        canvas.drawText("=", w * 0.45f, cy + 6f * d, textPaint);

        paint.setColor(0xFF34D399);
        canvas.drawRoundRect(w * 0.53f, cy - 14f * d, w * 0.67f, cy + 14f * d, 6f * d, 6f * d, paint);
        textPaint.setColor(0xFF0F172A);
        textPaint.setTextSize(12f * d);
        canvas.drawText(rightG + "g", w * 0.60f, cy + 4f * d, textPaint);

        textPaint.setColor(0xFF34D399);
        textPaint.setTextSize(12.5f * d);
        canvas.drawText("→ 1 cube = " + perCube + "g", w * 0.83f, cy + 4f * d, textPaint);
    }

    private void drawExplainNumberLine(Canvas canvas, float w, float h, float d) {
        if (args.length < 4) return;
        int start = args[0];
        int step = args[1];
        int count = args[2];
        int missingIdx = args[3];

        float y = h * 0.62f;
        float margin = w * 0.10f;
        float span = (w - 2 * margin) / Math.max(1, count - 1);

        strokePaint.setColor(0xFF94A3B8);
        strokePaint.setStrokeWidth(2.2f * d);
        canvas.drawLine(margin, y, w - margin, y, strokePaint);

        for (int i = 0; i < count; i++) {
            float x = margin + i * span;
            paint.setColor(i == missingIdx ? 0xFF34D399 : 0xFF38BDF8);
            canvas.drawCircle(x, y, i == missingIdx ? 6.5f * d : 4.5f * d, paint);

            textPaint.setColor(i == missingIdx ? 0xFF34D399 : Color.WHITE);
            textPaint.setTextSize(13.5f * d);
            textPaint.setFakeBoldText(true);
            canvas.drawText(String.valueOf(start + i * step), x, y + 22f * d, textPaint);

            if (i < count - 1) {
                hintPaint.setStrokeWidth(1.6f * d);
                rect.set(x, y - 32f * d, x + span, y);
                canvas.drawArc(rect, 180f, 180f, false, hintPaint);
                textPaint.setColor(0xFFFBBF24);
                textPaint.setTextSize(10.5f * d);
                canvas.drawText("+" + step, x + span * 0.5f, y - 36f * d, textPaint);
            }
        }
    }

    private void drawExplainTextVisual(Canvas canvas, float w, float h, float d) {
        // Parse arithmetic like "14 + 8 = 22" or step clauses into visual blocks
        Matcher m = EQ_PATTERN.matcher(explainSource);
        if (m.find()) {
            String a = m.group(1);
            String op = m.group(2);
            String b = m.group(3);
            String res = m.group(4);
            float cy = h * 0.50f;
            drawVisualPill(canvas, w * 0.18f, cy, a, 0xFF38BDF8, d);
            drawOpText(canvas, w * 0.34f, cy, op, d);
            drawVisualPill(canvas, w * 0.50f, cy, b, 0xFFA78BFA, d);
            drawOpText(canvas, w * 0.66f, cy, "=", d);
            drawVisualPill(canvas, w * 0.82f, cy, res, 0xFF34D399, d);
            return;
        }

        // Fallback: split explanation into up to 3 visual step cards
        String[] raw = explainSource.split("[.;→]+");
        List<String> steps = new ArrayList<>();
        for (String s : raw) {
            String t = s.trim();
            if (!t.isEmpty() && steps.size() < 3) steps.add(t);
        }
        if (steps.isEmpty()) return;

        float boxW = (w - 36f * d) / steps.size();
        float cy = h * 0.48f;
        int[] cols = {0xFF0284C7, 0xFF0D9488, 0xFFD97706};
        for (int i = 0; i < steps.size(); i++) {
            float x0 = 12f * d + i * (boxW + 6f * d);
            paint.setColor(0x22FFFFFF);
            canvas.drawRoundRect(x0, cy - 28f * d, x0 + boxW, cy + 28f * d, 8f * d, 8f * d, paint);
            strokePaint.setColor(cols[i % cols.length]);
            strokePaint.setStrokeWidth(1.5f * d);
            canvas.drawRoundRect(x0, cy - 28f * d, x0 + boxW, cy + 28f * d, 8f * d, 8f * d, strokePaint);

            textPaint.setColor(cols[i % cols.length]);
            textPaint.setTextSize(9.5f * d);
            textPaint.setFakeBoldText(true);
            canvas.drawText("STEP " + (i + 1), x0 + boxW * 0.5f, cy - 11f * d, textPaint);

            String snippet = steps.get(i);
            if (snippet.length() > 26) snippet = snippet.substring(0, 24) + "…";
            textPaint.setColor(Color.WHITE);
            textPaint.setTextSize(10f * d);
            textPaint.setFakeBoldText(false);
            canvas.drawText(snippet, x0 + boxW * 0.5f, cy + 10f * d, textPaint);
        }
        if (!answerSource.isEmpty()) {
            textPaint.setColor(0xFF34D399);
            textPaint.setTextSize(10.5f * d);
            textPaint.setFakeBoldText(true);
            canvas.drawText("Answer: " + answerSource, w * 0.5f, h - 8f * d, textPaint);
        }
    }

    private void drawVisualPill(Canvas canvas, float cx, float cy, String val, int color, float d) {
        paint.setColor(color);
        canvas.drawRoundRect(cx - 32f * d, cy - 20f * d, cx + 32f * d, cy + 20f * d, 10f * d, 10f * d, paint);
        textPaint.setColor(0xFF0F172A);
        textPaint.setTextSize(15f * d);
        textPaint.setFakeBoldText(true);
        canvas.drawText(val, cx, cy + 5.5f * d, textPaint);
    }

    private void drawOpText(Canvas canvas, float cx, float cy, String op, float d) {
        textPaint.setColor(0xFFFBBF24);
        textPaint.setTextSize(18f * d);
        textPaint.setFakeBoldText(true);
        canvas.drawText(op, cx, cy + 6f * d, textPaint);
    }
}
