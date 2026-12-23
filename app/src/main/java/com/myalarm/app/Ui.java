package com.myalarm.app;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Colours and small view helpers. */
final class Ui {
    static final int BG = 0xFFFFF6EC, CARD = 0xFFFFFFFF, INK = 0xFF1F1B3A, SOFT = 0xFF77738F,
            CORAL = 0xFFFF5A4E, SUN = 0xFFFFD166, CHIP = 0xFFF1ECF7, PLUM = 0xFF4B3F8F;

    static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static GradientDrawable round(Context c, int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, radius));
        return g;
    }

    static TextView text(Context c, String s, int sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        return t;
    }

    static TextView pill(Context c, String s, int bg, int fg) {
        TextView t = text(c, s, 15, fg, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(round(c, bg, 28));
        t.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));
        t.setClickable(true);
        t.setFocusable(true);
        return t;
    }

    static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    static LinearLayout.LayoutParams wide(Context c, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(c, top);
        return p;
    }

    /** One-of-many buttons in a row. */
    static void choices(Context c, LinearLayout parent, String[] names, int[] values,
                        int[] selected) {
        LinearLayout r = row(c);
        TextView[] items = new TextView[names.length];
        Runnable paint = () -> {
            for (int i = 0; i < items.length; i++) {
                boolean on = values[i] == selected[0];
                items[i].setBackground(round(c, on ? INK : CHIP, 28));
                items[i].setTextColor(on ? CARD : INK);
            }
        };
        for (int i = 0; i < names.length; i++) {
            final int value = values[i];
            items[i] = pill(c, names[i], CHIP, INK);
            items[i].setOnClickListener(v -> {
                selected[0] = value;
                paint.run();
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
            p.setMargins(dp(c, 3), 0, dp(c, 3), 0);
            r.addView(items[i], p);
        }
        paint.run();
        parent.addView(r, wide(c, 6));
    }
}
