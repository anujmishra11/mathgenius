package com.gathin.mathtutor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/**
 * Procedural Skill Kingdom icon that visually upgrades across 5 mastery tiers:
 * 0-19%: Small Hut
 * 20-39%: Village
 * 40-59%: Town
 * 60-79%: Castle
 * 80-100%: Golden Castle
 */
final class KingdomBadgeView extends View {

    private int pct = 0;
    private int accent = 0xFF38BDF8;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    KingdomBadgeView(Context context) {
        super(context);
    }

    void bind(int solved, int total, int accentColor) {
        this.pct = total > 0 ? Math.min(100, Math.round((solved * 100f) / total)) : 0;
        this.accent = accentColor;
        invalidate();
    }

    int getPercent() {
        return pct;
    }

    String getKingdomTierName() {
        if (pct >= 80) return "Golden Castle";
        if (pct >= 60) return "Castle";
        if (pct >= 40) return "Town";
        if (pct >= 20) return "Village";
        return "Small Hut";
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;
        float d = getResources().getDisplayMetrics().density;

        float cx = w * 0.5f;
        float baseY = h * 0.86f;

        // Ground strip
        paint.setColor(0xFF14532D);
        canvas.drawRoundRect(w * 0.1f, baseY - 2f * d, w * 0.9f, baseY + 3f * d, 2f * d, 2f * d, paint);

        if (pct < 20) {
            // Small Hut
            drawHouse(canvas, cx, baseY, 18f * d, 13f * d, 0xFFCBD5E1, accent);
        } else if (pct < 40) {
            // Village (2 huts)
            drawHouse(canvas, cx - 10f * d, baseY, 13f * d, 10f * d, 0xFFE2E8F0, accent);
            drawHouse(canvas, cx + 9f * d, baseY, 15f * d, 12f * d, 0xFFCBD5E1, 0xFFF59E0B);
        } else if (pct < 60) {
            // Town (houses + watchtower)
            drawHouse(canvas, cx - 12f * d, baseY, 12f * d, 10f * d, 0xFFE2E8F0, accent);
            drawHouse(canvas, cx + 12f * d, baseY, 12f * d, 10f * d, 0xFFE2E8F0, accent);
            drawTower(canvas, cx, baseY, 11f * d, 22f * d, 0xFF94A3B8, 0xFFF59E0B);
        } else {
            // Castle (60-79%) or Golden Castle (80-100%)
            boolean gold = pct >= 80;
            int wallCol = gold ? 0xFFFDE047 : 0xFFCBD5E1;
            int roofCol = gold ? 0xFFD97706 : accent;
            drawTower(canvas, cx - 13f * d, baseY, 9f * d, 20f * d, wallCol, roofCol);
            drawTower(canvas, cx + 13f * d, baseY, 9f * d, 20f * d, wallCol, roofCol);
            drawTower(canvas, cx, baseY, 13f * d, 27f * d, wallCol, roofCol);
            if (gold) {
                paint.setColor(0xFFFEF08A);
                canvas.drawCircle(cx, baseY - 35f * d, 3f * d, paint);
            }
        }
    }

    private void drawHouse(Canvas canvas, float cx, float baseY, float w, float h, int wallCol, int roofCol) {
        paint.setColor(wallCol);
        canvas.drawRect(cx - w * 0.5f, baseY - h, cx + w * 0.5f, baseY, paint);
        paint.setColor(roofCol);
        path.reset();
        path.moveTo(cx - w * 0.62f, baseY - h);
        path.lineTo(cx, baseY - h * 1.65f);
        path.lineTo(cx + w * 0.62f, baseY - h);
        path.close();
        canvas.drawPath(path, paint);
    }

    private void drawTower(Canvas canvas, float cx, float baseY, float w, float h, int wallCol, int roofCol) {
        paint.setColor(wallCol);
        canvas.drawRect(cx - w * 0.5f, baseY - h, cx + w * 0.5f, baseY, paint);
        paint.setColor(roofCol);
        path.reset();
        path.moveTo(cx - w * 0.58f, baseY - h);
        path.lineTo(cx, baseY - h - w * 0.7f);
        path.lineTo(cx + w * 0.58f, baseY - h);
        path.close();
        canvas.drawPath(path, paint);
    }
}
