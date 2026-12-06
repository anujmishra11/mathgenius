package com.gathin.mathtutor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/**
 * Draws a growing Fruit Tree that becomes fuller as solved questions increase
 * and hangs each unlocked fruit (1..25) onto the canopy.
 */
final class FruitTreeView extends View {

    private int unlockedCount = 0;
    private int totalSolved = 0;
    private float newestFruitScale = 1.0f;
    private java.util.Set<String> decorations = java.util.Collections.emptySet();

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    // Normalized canopy positions (x offset from center, y fraction of height)
    private static final float[][] FRUIT_SPOTS = {
            {-0.22f, 0.40f}, {0.18f, 0.38f}, {-0.02f, 0.25f}, {-0.34f, 0.50f}, {0.32f, 0.48f},
            {-0.15f, 0.22f}, {0.14f, 0.23f}, {-0.28f, 0.34f}, {0.26f, 0.32f}, {0.00f, 0.38f},
            {-0.40f, 0.42f}, {0.39f, 0.40f}, {-0.10f, 0.48f}, {0.11f, 0.48f}, {-0.23f, 0.54f},
            {0.22f, 0.54f}, {-0.05f, 0.16f}, {0.07f, 0.17f}, {-0.36f, 0.58f}, {0.35f, 0.57f},
            {-0.19f, 0.30f}, {0.20f, 0.29f}, {-0.29f, 0.46f}, {0.28f, 0.45f}, {0.00f, 0.11f}
    };

    FruitTreeView(Context context) {
        super(context);
        strokePaint.setStyle(Paint.Style.STROKE);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    void bind(int totalSolved, java.util.Set<String> decorations) {
        this.totalSolved = Math.max(0, totalSolved);
        this.unlockedCount = FruitCatalog.countUnlocked(this.totalSolved);
        this.decorations = decorations != null ? decorations : java.util.Collections.emptySet();
        this.newestFruitScale = 1.0f;
        invalidate();
    }

    void animateNewestFruit() {
        android.animation.ValueAnimator anim = android.animation.ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(1400L);
        anim.setInterpolator(new android.view.animation.OvershootInterpolator(1.8f));
        anim.addUpdateListener(a -> {
            newestFruitScale = (float) a.getAnimatedValue();
            invalidate();
        });
        anim.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;
        float d = getResources().getDisplayMetrics().density;

        float cx = w * 0.5f;
        float groundY = h * 0.88f;
        float growth = Math.min(1f, 0.35f + (totalSolved / 250f) * 0.65f);

        // Soft sky glow + warm sun + cloud inside garden frame
        paint.setColor(0x1A38BDF8);
        canvas.drawRoundRect(2f * d, 2f * d, w - 2f * d, groundY, 12f * d, 12f * d, paint);
        paint.setColor(0x33FDE047);
        canvas.drawCircle(w * 0.84f, h * 0.16f, 18f * d, paint);
        paint.setColor(0xFFFBBF24);
        canvas.drawCircle(w * 0.84f, h * 0.16f, 10f * d, paint);
        paint.setColor(0x24FFFFFF);
        canvas.drawCircle(w * 0.18f, h * 0.18f, 12f * d, paint);
        canvas.drawCircle(w * 0.24f, h * 0.16f, 14f * d, paint);
        canvas.drawCircle(w * 0.30f, h * 0.18f, 11f * d, paint);

        // Ground mound
        paint.setColor(0xFF14532D);
        canvas.drawOval(cx - w * 0.38f, groundY - 10f * d, cx + w * 0.38f, groundY + 18f * d, paint);

        // Trunk & branches
        float trunkTop = groundY - h * 0.42f * growth;
        paint.setColor(0xFF78350F);
        path.reset();
        path.moveTo(cx - 14f * d, groundY + 4f * d);
        path.lineTo(cx - 8f * d, trunkTop);
        path.lineTo(cx + 8f * d, trunkTop);
        path.lineTo(cx + 14f * d, groundY + 4f * d);
        path.close();
        canvas.drawPath(path, paint);

        strokePaint.setColor(0xFF78350F);
        strokePaint.setStrokeWidth(6f * d);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawLine(cx, trunkTop + 14f * d, cx - w * 0.20f * growth, trunkTop - 22f * d, strokePaint);
        canvas.drawLine(cx, trunkTop + 14f * d, cx + w * 0.20f * growth, trunkTop - 22f * d, strokePaint);

        // Layered Canopy
        float canopyR = Math.min(w, h) * 0.24f * (0.72f + 0.28f * growth);
        paint.setColor(0xFF15803D);
        canvas.drawCircle(cx - canopyR * 0.72f, trunkTop - 8f * d, canopyR * 0.82f, paint);
        canvas.drawCircle(cx + canopyR * 0.72f, trunkTop - 8f * d, canopyR * 0.82f, paint);
        paint.setColor(0xFF16A34A);
        canvas.drawCircle(cx, trunkTop - canopyR * 0.58f, canopyR * 0.96f, paint);
        paint.setColor(0xFF22C55E);
        canvas.drawCircle(cx, trunkTop - canopyR * 0.15f, canopyR * 0.84f, paint);

        // Draw unlocked fruits hanging on the canopy
        for (int i = 0; i < unlockedCount && i < FRUIT_SPOTS.length; i++) {
            FruitCatalog.Fruit f = FruitCatalog.FRUITS[i];
            float fx = cx + FRUIT_SPOTS[i][0] * w;
            float fy = h * FRUIT_SPOTS[i][1];
            float sc = (i == unlockedCount - 1) ? newestFruitScale : 1.0f;
            if (sc <= 0.02f) continue;

            canvas.save();
            canvas.scale(sc, sc, fx, fy);
            paint.setColor(f.color);
            canvas.drawCircle(fx, fy, 11f * d, paint);
            strokePaint.setColor(0xBBFFFFFF);
            strokePaint.setStrokeWidth(1.2f * d);
            canvas.drawCircle(fx, fy, 11f * d, strokePaint);

            textPaint.setColor(Color.WHITE);
            textPaint.setTextSize(12f * d);
            canvas.drawText(f.emoji, fx, fy + 4.5f * d, textPaint);
            canvas.restore();
        }

        // Draw unlocked Mystery Box decorations on & around the tree
        float[][] decoSpots = {
                {cx - w * 0.30f, groundY - 22f * d}, // Parrot
                {cx + w * 0.30f, trunkTop + 6f * d},  // Lantern
                {cx, h * 0.07f},                      // Rainbow
                {cx - w * 0.24f, trunkTop - 28f * d}, // Owl
                {cx + w * 0.28f, h * 0.25f},          // Butterflies
                {cx, trunkTop - canopyR * 1.15f}      // Star Topper
        };
        for (int i = 0; i < MathStore.DECORATION_EMOJIS.length; i++) {
            if (decorations.contains(String.valueOf(i))) {
                textPaint.setTextSize(16f * d);
                canvas.drawText(MathStore.DECORATION_EMOJIS[i], decoSpots[i][0], decoSpots[i][1], textPaint);
            }
        }

        // Caption below tree
        textPaint.setColor(0xFFE2E8F0);
        textPaint.setTextSize(11.5f * d);
        textPaint.setFakeBoldText(true);
        canvas.drawText("🌳 " + unlockedCount + " / " + FruitCatalog.MAX_FRUITS + " Fruits Grown", cx, h - 6f * d, textPaint);
    }
}
