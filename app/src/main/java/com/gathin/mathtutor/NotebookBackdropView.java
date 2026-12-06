package com.gathin.mathtutor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/**
 * Subtle decorative open-notebook backdrop with gently jumping math symbols (+ - x ÷)
 * on the Home landing screen. Pauses automatically when hidden.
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

        // Subtle open notebook motif in top-right / center-right background
        float nbW = 240f * d;
        float nbH = 150f * d;
        float nbX = w - nbW - 36f * d;
        float nbY = 18f * d;

        canvas.save();
        canvas.rotate(-5f, nbX + nbW * 0.5f, nbY + nbH * 0.5f);

        paint.setColor(0x16FAF7F0);
        rect.set(nbX, nbY, nbX + nbW, nbY + nbH);
        canvas.drawRoundRect(rect, 12f * d, 12f * d, paint);

        // Center spine & ruled lines
        paint.setColor(0x22FBBF24);
        canvas.drawRect(nbX + nbW * 0.5f - 1f * d, nbY + 6f * d, nbX + nbW * 0.5f + 1f * d, nbY + nbH - 6f * d, paint);
        paint.setColor(0x14FFFFFF);
        for (int i = 1; i <= 5; i++) {
            float ly = nbY + i * (nbH / 6f);
            canvas.drawLine(nbX + 14f * d, ly, nbX + nbW - 14f * d, ly, paint);
        }

        // Jumping math symbols across the open notebook pages
        for (int i = 0; i < SYMBOLS.length; i++) {
            float jump = (float) Math.abs(Math.sin(phase + i * 0.9f)) * 16f * d;
            float sx = nbX + (i + 0.7f) * (nbW / 5.4f);
            float sy = nbY + nbH * 0.55f - jump;
            textPaint.setColor(COLORS[i]);
            textPaint.setTextSize(26f * d);
            canvas.drawText(SYMBOLS[i], sx, sy, textPaint);
        }

        canvas.restore();

        if (animating && getVisibility() == VISIBLE) {
            phase += 0.08f;
            postInvalidateDelayed(40L);
        }
    }
}
