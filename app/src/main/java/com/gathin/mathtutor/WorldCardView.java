package com.gathin.mathtutor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

/**
 * Custom Canvas-illustrated destination card for each of the 6 Math Worlds.
 * Draws original procedural scenery (forest river, geometric peaks, rainbow valley,
 * mystery castle, harbor lighthouse, story cottages), Kingdom tier, and mastery bar.
 */
final class WorldCardView extends View {

    private final int topic;
    private int solved = 0;
    private int total = 105;
    private boolean focused = false;
    private float textScale = 1.0f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private LinearGradient skyGrad;
    private LinearGradient scrimGrad;

    private static final int[][] SKY_COLORS = {
            {0xFF0F3D35, 0xFF0A2420}, // 0: Number Forest
            {0xFF282252, 0xFF151230}, // 1: Shape Mountain
            {0xFF0F3E38, 0xFF0C2629}, // 2: Pattern Valley
            {0xFF3E1E44, 0xFF1D1029}, // 3: Mystery Castle
            {0xFF422A12, 0xFF1E1712}, // 4: Time Harbor
            {0xFF442214, 0xFF211310}  // 5: Story Village
    };

    WorldCardView(Context context, int topic) {
        super(context);
        this.topic = topic;
        setFocusable(true);
        setFocusableInTouchMode(true);
        setClickable(true);
        strokePaint.setStyle(Paint.Style.STROKE);
        textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    }

    void bind(int solved, int total, float textScale) {
        this.solved = solved;
        this.total = Math.max(1, total);
        this.textScale = textScale;
        invalidate();
    }

    void setCardFocused(boolean focused) {
        this.focused = focused;
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) return;
        int[] cols = SKY_COLORS[topic % SKY_COLORS.length];
        skyGrad = new LinearGradient(0, 0, w, h, cols[0], cols[1], Shader.TileMode.CLAMP);
        scrimGrad = new LinearGradient(0, h * 0.35f, 0, h, 0x11000000, 0xCC07120F, Shader.TileMode.CLAMP);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onSizeChanged(getWidth(), getHeight(), 0, 0);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;
        float d = getResources().getDisplayMetrics().density;
        float r = 18f * d;

        if (skyGrad == null) onSizeChanged((int) w, (int) h, 0, 0);

        // Clip rounded card
        path.reset();
        rect.set(0, 0, w, h);
        path.addRoundRect(rect, r, r, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(path);

        // Sky backdrop
        paint.setShader(skyGrad);
        canvas.drawRect(rect, paint);
        paint.setShader(null);

        // World-specific procedural illustration
        drawWorldScenery(canvas, w, h, d);

        // Readability scrim on lower half
        paint.setShader(scrimGrad);
        canvas.drawRect(rect, paint);
        paint.setShader(null);

        // World title & progress copy
        float pad = 16f * d;
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setColor(0xFFFAF7F0);
        textPaint.setTextSize(16f * d * textScale);
        canvas.drawText(MathStore.TOPIC_ICONS[topic] + " " + MathStore.TOPIC_TITLES[topic], pad, h - 38f * d, textPaint);

        int pct = Math.min(100, Math.round((solved * 100f) / total));
        String tier = getTierName(pct);
        textPaint.setColor(0xFFD1FAE5);
        textPaint.setTextSize(12.5f * d * textScale);
        canvas.drawText(tier + " · " + pct + "% (" + solved + "/" + total + ")", pad, h - 19f * d, textPaint);

        // Progress bar at bottom
        float barY = h - 10f * d;
        float barW = w - pad * 2f;
        paint.setColor(0x44FFFFFF);
        canvas.drawRoundRect(pad, barY, pad + barW, barY + 4.5f * d, 3f * d, 3f * d, paint);
        if (solved > 0) {
            paint.setColor(MathStore.TOPIC_ACCENTS[topic]);
            float fillW = Math.max(6f * d, barW * Math.min(1f, (float) solved / total));
            canvas.drawRoundRect(pad, barY, pad + fillW, barY + 4.5f * d, 3f * d, 3f * d, paint);
        }

        canvas.restore();

        // Card border (gold focus glow vs subtle accent)
        strokePaint.setColor(focused ? 0xFFFBBF24 : (MathStore.TOPIC_ACCENTS[topic] & 0x99FFFFFF));
        strokePaint.setStrokeWidth((focused ? 3f : 1.2f) * d);
        rect.set(1.5f * d, 1.5f * d, w - 1.5f * d, h - 1.5f * d);
        canvas.drawRoundRect(rect, r, r, strokePaint);
    }

    private void drawWorldScenery(Canvas canvas, float w, float h, float d) {
        switch (topic) {
            case MathStore.TOPIC_NUMBERS:
                // Winding sky river + pine silhouettes + fireflies
                paint.setColor(0x4438BDF8);
                path.reset();
                path.moveTo(w * 0.55f, h);
                path.quadTo(w * 0.65f, h * 0.58f, w * 0.85f, h * 0.42f);
                path.lineTo(w * 0.96f, h * 0.42f);
                path.quadTo(w * 0.78f, h * 0.62f, w * 0.72f, h);
                path.close();
                canvas.drawPath(path, paint);
                drawPine(canvas, w * 0.72f, h * 0.65f, 24f * d, 0xFF15803D);
                drawPine(canvas, w * 0.86f, h * 0.72f, 30f * d, 0xFF166534);
                paint.setColor(0xAAFDE047);
                canvas.drawCircle(w * 0.64f, h * 0.25f, 2.5f * d, paint);
                canvas.drawCircle(w * 0.79f, h * 0.18f, 2f * d, paint);
                break;

            case MathStore.TOPIC_GEOMETRY:
                // Twin geometric peaks with snow caps
                drawPeak(canvas, w * 0.70f, h * 0.78f, 44f * d, 52f * d, 0xFF4C1D95, 0xFFE2E8F0);
                drawPeak(canvas, w * 0.86f, h * 0.82f, 34f * d, 40f * d, 0xFF5B21B6, 0xFFCBD5E1);
                paint.setColor(0x55A78BFA);
                canvas.drawRect(w * 0.58f, h * 0.18f, w * 0.58f + 12f * d, h * 0.18f + 12f * d, paint);
                break;

            case MathStore.TOPIC_PATTERNS:
                // Rainbow arch + rolling mint hill
                strokePaint.setStrokeWidth(4.5f * d);
                int[] rb = {0x66FB7185, 0x66FBBF24, 0x6634D399, 0x6638BDF8};
                for (int i = 0; i < rb.length; i++) {
                    strokePaint.setColor(rb[i]);
                    float inset = i * 4.5f * d;
                    rect.set(w * 0.55f + inset, h * 0.14f + inset, w * 0.96f - inset, h * 0.90f - inset);
                    canvas.drawArc(rect, 180f, 180f, false, strokePaint);
                }
                break;

            case MathStore.TOPIC_LOGIC:
                // Starry crescent moon + stone castle silhouette
                paint.setColor(0xCCFDE68A);
                canvas.drawCircle(w * 0.86f, h * 0.24f, 11f * d, paint);
                paint.setColor(0xFF3E1E44);
                canvas.drawCircle(w * 0.88f, h * 0.22f, 9f * d, paint);
                paint.setColor(0x66F472B6);
                canvas.drawRect(w * 0.66f, h * 0.36f, w * 0.74f, h * 0.76f, paint);
                canvas.drawRect(w * 0.78f, h * 0.28f, w * 0.87f, h * 0.76f, paint);
                paint.setColor(0xFFF472B6);
                drawTriangle(canvas, w * 0.70f, h * 0.36f, 12f * d, 12f * d);
                drawTriangle(canvas, w * 0.825f, h * 0.28f, 13f * d, 13f * d);
                break;

            case MathStore.TOPIC_MEASURE:
                // Harbor waves + lighthouse + golden light beam
                paint.setColor(0x28FBBF24);
                path.reset();
                path.moveTo(w * 0.80f, h * 0.28f);
                path.lineTo(w * 0.48f, h * 0.14f);
                path.lineTo(w * 0.48f, h * 0.42f);
                path.close();
                canvas.drawPath(path, paint);
                paint.setColor(0xFFE2E8F0);
                canvas.drawRect(w * 0.78f, h * 0.32f, w * 0.85f, h * 0.74f, paint);
                paint.setColor(0xFFFBBF24);
                canvas.drawCircle(w * 0.815f, h * 0.29f, 5f * d, paint);
                paint.setColor(0x4438BDF8);
                canvas.drawRect(0, h * 0.68f, w, h, paint);
                break;

            case MathStore.TOPIC_WORDS_FRACTIONS:
                // Cozy story cottage with warm lit window
                paint.setColor(0xFFFED7AA);
                canvas.drawRect(w * 0.68f, h * 0.44f, w * 0.88f, h * 0.76f, paint);
                paint.setColor(0xFFFB923C);
                drawTriangle(canvas, w * 0.78f, h * 0.44f, 26f * d, 18f * d);
                paint.setColor(0xFFFBBF24);
                canvas.drawRect(w * 0.75f, h * 0.52f, w * 0.81f, h * 0.60f, paint);
                break;
        }
    }

    private void drawPine(Canvas canvas, float cx, float baseY, float sz, int col) {
        paint.setColor(col);
        drawTriangle(canvas, cx, baseY, sz * 0.9f, sz * 1.1f);
        drawTriangle(canvas, cx, baseY - sz * 0.45f, sz * 0.7f, sz * 0.9f);
    }

    private void drawPeak(Canvas canvas, float cx, float baseY, float hw, float ph, int rockCol, int snowCol) {
        paint.setColor(rockCol);
        drawTriangle(canvas, cx, baseY, hw * 2f, ph);
        paint.setColor(snowCol);
        drawTriangle(canvas, cx, baseY - ph * 0.62f, hw * 0.76f, ph * 0.38f);
    }

    private void drawTriangle(Canvas canvas, float cx, float baseY, float width, float height) {
        path.reset();
        path.moveTo(cx, baseY - height);
        path.lineTo(cx + width * 0.5f, baseY);
        path.lineTo(cx - width * 0.5f, baseY);
        path.close();
        canvas.drawPath(path, paint);
    }

    private String getTierName(int pct) {
        if (pct >= 80) return "Golden Castle";
        if (pct >= 60) return "Castle";
        if (pct >= 40) return "Town";
        if (pct >= 20) return "Village";
        return "Small Hut";
    }
}
