package com.gathin.mathtutor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import java.util.Random;

/**
 * Lightweight procedural Canvas particle engine (max 20 particles).
 * Emits stars, leaves, math symbols, and sparkles for celebrations without bitmaps.
 */
final class ParticleView extends View {

    static final int MODE_CELEBRATE = 0; // Stars + sparkles
    static final int MODE_FRUIT = 1;     // Leaves + stars + sparkles
    static final int MODE_MATH = 2;      // Math symbols + stars

    private static final int MAX_PARTICLES = 20;

    private static final class Particle {
        float x, y, vx, vy, size, alpha, rot, vrot;
        int kind; // 0=star, 1=leaf, 2=symbol, 3=sparkle
        int color;
        String sym;
        boolean alive;
    }

    private final Particle[] pool = new Particle[MAX_PARTICLES];
    private final Random rng = new Random();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private boolean running = false;

    private static final int[] COLORS = {0xFFFBBF24, 0xFF34D399, 0xFF38BDF8, 0xFFFB7185, 0xFFC084FC};
    private static final String[] SYMS = {"+", "×", "★", "÷", "="};

    ParticleView(Context context) {
        super(context);
        for (int i = 0; i < MAX_PARTICLES; i++) {
            pool[i] = new Particle();
        }
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
    }

    void burst(int mode, float originX, float originY) {
        float w = getWidth() > 0 ? getWidth() : 1280f;
        float h = getHeight() > 0 ? getHeight() : 720f;
        float ox = originX > 0 ? originX : w * 0.5f;
        float oy = originY > 0 ? originY : h * 0.42f;
        float d = getResources().getDisplayMetrics().density;

        for (int i = 0; i < MAX_PARTICLES; i++) {
            Particle p = pool[i];
            double ang = (Math.PI * 2.0 * i) / MAX_PARTICLES + rng.nextFloat() * 0.35;
            float spd = (2.8f + rng.nextFloat() * 5.2f) * d;
            p.x = ox;
            p.y = oy;
            p.vx = (float) Math.cos(ang) * spd;
            p.vy = (float) Math.sin(ang) * spd - 2.2f * d;
            p.size = (6f + rng.nextFloat() * 6f) * d;
            p.alpha = 1.0f;
            p.rot = rng.nextFloat() * 360f;
            p.vrot = (rng.nextFloat() - 0.5f) * 14f;
            p.color = COLORS[i % COLORS.length];
            p.sym = SYMS[i % SYMS.length];
            if (mode == MODE_FRUIT) {
                p.kind = (i % 3 == 0) ? 1 : (i % 2 == 0 ? 0 : 3);
            } else if (mode == MODE_MATH) {
                p.kind = (i % 2 == 0) ? 2 : 0;
            } else {
                p.kind = (i % 2 == 0) ? 0 : 3;
            }
            p.alive = true;
        }
        running = true;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!running) return;
        float d = getResources().getDisplayMetrics().density;
        boolean anyAlive = false;

        for (Particle p : pool) {
            if (!p.alive) continue;
            anyAlive = true;

            p.x += p.vx;
            p.y += p.vy;
            p.vy += 0.18f * d;
            p.rot += p.vrot;
            p.alpha -= 0.022f;
            if (p.alpha <= 0.02f) {
                p.alive = false;
                continue;
            }

            int a = Math.max(0, Math.min(255, (int) (p.alpha * 255)));
            int col = (p.color & 0x00FFFFFF) | (a << 24);
            paint.setColor(col);

            canvas.save();
            canvas.translate(p.x, p.y);
            canvas.rotate(p.rot);

            if (p.kind == 0) {
                drawStar(canvas, p.size);
            } else if (p.kind == 1) {
                canvas.drawOval(-p.size * 0.7f, -p.size * 0.4f, p.size * 0.7f, p.size * 0.4f, paint);
            } else if (p.kind == 2) {
                textPaint.setColor(col);
                textPaint.setTextSize(p.size * 1.9f);
                canvas.drawText(p.sym, 0, p.size * 0.6f, textPaint);
            } else {
                canvas.drawCircle(0, 0, p.size * 0.45f, paint);
            }
            canvas.restore();
        }

        if (anyAlive) {
            postInvalidateDelayed(33L);
        } else {
            running = false;
        }
    }

    private void drawStar(Canvas canvas, float r) {
        path.reset();
        for (int k = 0; k < 10; k++) {
            double a = Math.toRadians(-90 + k * 36);
            float rad = (k % 2 == 0) ? r : r * 0.42f;
            float px = (float) Math.cos(a) * rad;
            float py = (float) Math.sin(a) * rad;
            if (k == 0) path.moveTo(px, py);
            else path.lineTo(px, py);
        }
        path.close();
        canvas.drawPath(path, paint);
    }
}
