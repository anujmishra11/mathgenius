package com.gathin.mathtutor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/**
 * Shared procedural Canvas emblem for Asty Labs (astylabs.com).
 * Rounded emerald-gold hexagonal prism with stylized "A" apex and orbital sparkle.
 */
final class AstyLogoView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private LinearGradient bgGrad;
    private LinearGradient goldGrad;

    AstyLogoView(Context context) {
        super(context);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) return;
        bgGrad = new LinearGradient(0, 0, w, h, 0xFF194B3E, 0xFF0B221C, Shader.TileMode.CLAMP);
        goldGrad = new LinearGradient(0, 0, w, h, 0xFFFDE047, 0xFFD97706, Shader.TileMode.CLAMP);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;
        if (bgGrad == null) onSizeChanged((int) w, (int) h, 0, 0);

        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float rad = Math.min(w, h) * 0.44f;

        // Rounded badge background
        paint.setShader(bgGrad);
        rect.set(cx - rad, cy - rad, cx + rad, cy + rad);
        canvas.drawRoundRect(rect, rad * 0.42f, rad * 0.42f, paint);
        paint.setShader(null);

        // Gold border ring
        strokePaint.setShader(goldGrad);
        strokePaint.setStrokeWidth(Math.max(1.5f, rad * 0.11f));
        canvas.drawRoundRect(rect, rad * 0.42f, rad * 0.42f, strokePaint);

        // Stylized "A" apex mark
        strokePaint.setStrokeWidth(Math.max(2f, rad * 0.17f));
        path.reset();
        path.moveTo(cx - rad * 0.42f, cy + rad * 0.42f);
        path.lineTo(cx, cy - rad * 0.46f);
        path.lineTo(cx + rad * 0.42f, cy + rad * 0.42f);
        canvas.drawPath(path, strokePaint);
        canvas.drawLine(cx - rad * 0.24f, cy + rad * 0.10f, cx + rad * 0.24f, cy + rad * 0.10f, strokePaint);
        strokePaint.setShader(null);

        // Orbit sparkle dot
        paint.setColor(0xFF34D399);
        canvas.drawCircle(cx + rad * 0.52f, cy - rad * 0.50f, Math.max(2f, rad * 0.14f), paint);
    }
}
