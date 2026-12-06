package com.gathin.mathtutor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/**
 * Multi-layer parallax backdrop (~22 fps) for the Home & Welcome screens:
 * Layer A: Open notebook page with subtle ruled lines
 * Layer B: Floating colorful math symbols (+ - x ÷ =)
 * Layer C: Silhouette Fruit Tree on bottom-left horizon
 * Layer D: Soft ambient sparkles
 * Pauses automatically when hidden.
 */
final class NotebookBackdropView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private float phase = 0f;
    private boolean animating = true;

    private static final String[] SYMBOLS = {"+", "−", "×", "÷", "="};
    private static final int[] COLORS = {0x55FB7185, 0x5538BDF8, 0x5534D399, 0x55FBBF24, 0x55C084FC};

    NotebookBackdropView(Context context) {
        super(context);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
    }

    void setAnimating(boolean active) {
        this.animating = active;
        if (active) invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;
        float d = getResources().getDisplayMetrics().density;

        // Layer C: Soft silhouette Fruit Tree on bottom-left horizon (slowest parallax)
        float treeShift = (float) Math.sin(phase * 0.4f) * 4f * d;
        paint.setColor(0x1810B981);
        canvas.drawCircle(90f * d + treeShift, h - 40f * d, 75f * d, paint);
        canvas.drawCircle(155f * d + treeShift, h - 25f * d, 58f * d, paint);
        paint.setColor(0x1678350F);
        canvas.drawRect(102f * d + treeShift, h - 55f * d, 120f * d + treeShift, h, paint);

        // Layer A: Open notebook motif in top-right (medium parallax)
        float nbShiftX = (float) Math.cos(phase * 0.5f) * 5f * d;
        float nbShiftY = (float) Math.sin(phase * 0.6f) * 3f * d;
        float nbW = 246f * d;
        float nbH = 152f * d;
        float nbX = w - nbW - 36f * d + nbShiftX;
        float nbY = 18f * d + nbShiftY;

        canvas.save();
        canvas.rotate(-5f, nbX + nbW * 0.5f, nbY + nbH * 0.5f);

        paint.setColor(0x16FAF7F0);
        rect.set(nbX, nbY, nbX + nbW, nbY + nbH);
        canvas.drawRoundRect(rect, 12f * d, 12f * d, paint);

        paint.setColor(0x22FBBF24);
        canvas.drawRect(nbX + nbW * 0.5f - 1f * d, nbY + 6f * d, nbX + nbW * 0.5f + 1f * d, nbY + nbH - 6f * d, paint);
        paint.setColor(0x14FFFFFF);
        for (int i = 1; i <= 5; i++) {
            float ly = nbY + i * (nbH / 6f);
            canvas.drawLine(nbX + 14f * d, ly, nbX + nbW - 14f * d, ly, paint);
        }

        // Layer B: Jumping math symbols across open notebook pages (faster parallax)
        for (int i = 0; i < SYMBOLS.length; i++) {
            float jump = (float) Math.abs(Math.sin(phase + i * 0.9f)) * 16f * d;
            float sx = nbX + (i + 0.7f) * (nbW / 5.4f);
            float sy = nbY + nbH * 0.55f - jump;
            textPaint.setColor(COLORS[i]);
            textPaint.setTextSize(26f * d);
            canvas.drawText(SYMBOLS[i], sx, sy, textPaint);
        }

        canvas.restore();

        // Layer D: Subtle ambient sparkles
        paint.setColor(0x2AFDE68A);
        for (int s = 0; s < 5; s++) {
            float sx = w * (0.14f + s * 0.19f) + (float) Math.sin(phase * 0.7f + s) * 8f * d;
            float sy = h * (0.22f + (s % 3) * 0.25f) + (float) Math.cos(phase * 0.6f + s) * 6f * d;
            canvas.drawCircle(sx, sy, 2.5f * d, paint);
        }

        if (animating && getVisibility() == VISIBLE) {
            phase += 0.06f;
            postInvalidateDelayed(45L); // ~22 fps
        }
    }
}
