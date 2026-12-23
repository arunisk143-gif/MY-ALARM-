package com.myalarm.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import java.util.Calendar;

/** Analog clock. */
public class ClockView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public ClockView(Context c) {
        super(c);
    }

    private void hand(Canvas g, float cx, float cy, double turn, float len, float width, int color) {
        double a = turn * 2 * Math.PI - Math.PI / 2;
        p.setColor(color);
        p.setStrokeWidth(width);
        g.drawLine(cx, cy, cx + (float) Math.cos(a) * len, cy + (float) Math.sin(a) * len, p);
    }

    @Override
    protected void onDraw(Canvas g) {
        float cx = getWidth() / 2f, cy = getHeight() / 2f, r = Math.min(cx, cy);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Ui.CARD);
        g.drawCircle(cx, cy, r, p);
        p.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6;
            p.setColor(Ui.SOFT);
            p.setStrokeWidth(r * (i % 3 == 0 ? 0.035f : 0.015f));
            float x = (float) Math.cos(a), y = (float) Math.sin(a);
            g.drawLine(cx + x * r * 0.82f, cy + y * r * 0.82f, cx + x * r * 0.9f, cy + y * r * 0.9f, p);
        }
        Calendar n = Calendar.getInstance();
        int s = n.get(Calendar.SECOND), m = n.get(Calendar.MINUTE), h = n.get(Calendar.HOUR);
        hand(g, cx, cy, (h + m / 60.0) / 12, r * 0.45f, r * 0.07f, Ui.INK);
        hand(g, cx, cy, m / 60.0, r * 0.66f, r * 0.045f, Ui.INK);
        hand(g, cx, cy, s / 60.0, r * 0.74f, r * 0.018f, Ui.CORAL);
        p.setColor(Ui.CORAL);
        g.drawCircle(cx, cy, r * 0.055f, p);
        postInvalidateDelayed(1000 - System.currentTimeMillis() % 1000);
    }
}
