package com.gathin.mathtutor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/**
 * Draws "Draco" the persistent growing Math Dragon mascot across 5 stages:
 * 0: Mystery Dragon Egg (0-14 Qs)
 * 1: Tiny Hatchling (15-49 Qs)
 * 2: Winged Explorer (50-119 Qs)
 * 3: Sky Flyer (120-219 Qs)
 * 4: Golden Math Dragon (220+ Qs)
 */
final class MascotView extends View {

    static final int MOOD_IDLE = 0;
    static final int MOOD_CELEBRATE = 1;
    static final int MOOD_ENCOURAGE = 2;

    private int stage = 0;
    private int mood = MOOD_IDLE;
    private float bob = 0f;
    private boolean animating = true;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();

    MascotView(Context context) {
        super(context);
        strokePaint.setStyle(Paint.Style.STROKE);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    void bind(int totalSolved) {
        this.stage = MathStore.getDragonStage(totalSolved);
        invalidate();
    }

    void setMood(int mood) {
        this.mood = mood;
        if (mood == MOOD_CELEBRATE) {
            animate().cancel();
            setScaleX(0.88f);
            setScaleY(0.88f);
            animate().scaleX(1.16f).scaleY(1.16f).setDuration(200L)
                    .withEndAction(() -> animate().scaleX(1f).scaleY(1f).setDuration(180L).start())
                    .start();
        }
        invalidate();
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

        float cx = w * 0.5f;
        float jumpAmp = (mood == MOOD_CELEBRATE) ? 7.5f * d : 3.5f * d;
        float jumpSpeed = (mood == MOOD_CELEBRATE) ? 2.2f : 1.0f;
        float cy = h * 0.52f + (float) Math.sin(bob * jumpSpeed) * jumpAmp;
        float sz = Math.min(w, h) * 0.34f;

        // Soft aura
        paint.setColor(mood == MOOD_CELEBRATE ? 0x44FBBF24 : (stage == 4 ? 0x33FBBF24 : 0x2234D399));
        canvas.drawCircle(cx, cy, sz * 1.25f, paint);

        if (stage == 0) {
            // Stage 0: Cracked Mystery Dragon Egg
            paint.setColor(0xFFFDE68A);
            rect.set(cx - sz * 0.72f, cy - sz * 0.92f, cx + sz * 0.72f, cy + sz * 0.92f);
            canvas.drawOval(rect, paint);
            paint.setColor(0xFF34D399);
            canvas.drawCircle(cx - sz * 0.25f, cy - sz * 0.2f, sz * 0.14f, paint);
            canvas.drawCircle(cx + sz * 0.22f, cy + sz * 0.25f, sz * 0.16f, paint);
            // Crack zigzag
            strokePaint.setColor(0xFF78350F);
            strokePaint.setStrokeWidth(2.4f * d);
            path.reset();
            path.moveTo(cx - sz * 0.45f, cy - sz * 0.05f);
            path.lineTo(cx - sz * 0.15f, cy + sz * 0.12f);
            path.lineTo(cx + sz * 0.12f, cy - sz * 0.08f);
            path.lineTo(cx + sz * 0.42f, cy + sz * 0.10f);
            canvas.drawPath(path, strokePaint);
        } else {
            int bodyCol = (stage == 4) ? 0xFFF59E0B : 0xFF10B981;
            int bellyCol = (stage == 4) ? 0xFFFEF3C7 : 0xFFA7F3D0;
            int wingCol = (stage >= 3) ? 0xFFFBBF24 : 0xFF38BDF8;

            // Wings (stage 2+)
            if (stage >= 2) {
                float flap = (float) Math.sin(bob * 1.6f) * 5f * d;
                paint.setColor(wingCol);
                path.reset();
                path.moveTo(cx - sz * 0.35f, cy);
                path.lineTo(cx - sz * 1.15f, cy - sz * 0.65f - flap);
                path.lineTo(cx - sz * 0.85f, cy + sz * 0.20f);
                path.close();
                canvas.drawPath(path, paint);

                path.reset();
                path.moveTo(cx + sz * 0.35f, cy);
                path.lineTo(cx + sz * 1.15f, cy - sz * 0.65f - flap);
                path.lineTo(cx + sz * 0.85f, cy + sz * 0.20f);
                path.close();
                canvas.drawPath(path, paint);
            }

            // Body & belly
            paint.setColor(bodyCol);
            canvas.drawCircle(cx, cy + sz * 0.22f, sz * 0.56f, paint);
            paint.setColor(bellyCol);
            canvas.drawCircle(cx, cy + sz * 0.28f, sz * 0.34f, paint);

            // Head
            paint.setColor(bodyCol);
            canvas.drawCircle(cx, cy - sz * 0.34f, sz * 0.46f, paint);

            // Golden Horns (stage 3+)
            if (stage >= 3) {
                paint.setColor(0xFFFBBF24);
                path.reset();
                path.moveTo(cx - sz * 0.26f, cy - sz * 0.72f);
                path.lineTo(cx - sz * 0.42f, cy - sz * 1.05f);
                path.lineTo(cx - sz * 0.10f, cy - sz * 0.78f);
                path.close();
                canvas.drawPath(path, paint);

                path.reset();
                path.moveTo(cx + sz * 0.26f, cy - sz * 0.72f);
                path.lineTo(cx + sz * 0.42f, cy - sz * 1.05f);
                path.lineTo(cx + sz * 0.10f, cy - sz * 0.78f);
                path.close();
                canvas.drawPath(path, paint);
            }

            // Crown for Stage 4 Golden Math Dragon
            if (stage == 4) {
                paint.setColor(0xFFFDE047);
                path.reset();
                path.moveTo(cx - sz * 0.22f, cy - sz * 0.80f);
                path.lineTo(cx - sz * 0.16f, cy - sz * 1.04f);
                path.lineTo(cx, cy - sz * 0.88f);
                path.lineTo(cx + sz * 0.16f, cy - sz * 1.04f);
                path.lineTo(cx + sz * 0.22f, cy - sz * 0.80f);
                path.close();
                canvas.drawPath(path, paint);
            }

            // Friendly eyes & smile
            paint.setColor(Color.WHITE);
            canvas.drawCircle(cx - sz * 0.16f, cy - sz * 0.38f, sz * 0.11f, paint);
            canvas.drawCircle(cx + sz * 0.16f, cy - sz * 0.38f, sz * 0.11f, paint);
            paint.setColor(0xFF0F172A);
            canvas.drawCircle(cx - sz * 0.15f, cy - sz * 0.38f, sz * 0.055f, paint);
            canvas.drawCircle(cx + sz * 0.17f, cy - sz * 0.38f, sz * 0.055f, paint);

            strokePaint.setColor(0xFF0F172A);
            strokePaint.setStrokeWidth(2f * d);
            rect.set(cx - sz * 0.18f, cy - sz * 0.30f, cx + sz * 0.18f, cy - sz * 0.14f);
            canvas.drawArc(rect, 15f, 150f, false, strokePaint);
        }

        if (animating && getVisibility() == VISIBLE) {
            bob += 0.09f;
            postInvalidateDelayed(45L);
        }
    }
}
