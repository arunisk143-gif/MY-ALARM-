package com.myalarm.app;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Colours and small view helpers. */
final class Ui {
    static final String[] THEMES = {"Sunrise", "Midnight", "Black", "Forest", "Ocean", "Rose"};
    // background, card, text, soft text, chip, accent, highlight, gradient end
    private static final int[][] COLORS = {
            {0xFFFFF6EC, 0xFFFFFFFF, 0xFF1F1B3A, 0xFF77738F, 0xFFF1ECF7, 0xFFFF5A4E, 0xFFFFD166, 0xFF4B3F8F},
            {0xFF0F1020, 0xFF1C1D33, 0xFFF2F2FA, 0xFF9A9BB8, 0xFF2B2C47, 0xFF7C6CFF, 0xFFFFD166, 0xFF2A2463},
            {0xFF000000, 0xFF121212, 0xFFF5F5F5, 0xFF9E9E9E, 0xFF242424, 0xFFE8590C, 0xFFFFC078, 0xFF3D1500},
            {0xFF0C1712, 0xFF15261D, 0xFFE9F5EE, 0xFF8FAE9C, 0xFF223A2D, 0xFF2F9E6B, 0xFFE9D66B, 0xFF0F4C3A},
            {0xFF081521, 0xFF102437, 0xFFE8F4FF, 0xFF89A8C4, 0xFF1B3650, 0xFF1C8ADB, 0xFF7FE0E8, 0xFF0B3A66},
            {0xFFFFF0F4, 0xFFFFFFFF, 0xFF3A1426, 0xFF93667A, 0xFFFBE0E8, 0xFFE0457B, 0xFFFFC2D4, 0xFF7A2E6E},
    };
    static final int WHITE = 0xFFFFFFFF, DARK = 0xFF1F1B3A;
    static int BG, CARD, INK, SOFT, CHIP, CORAL, SUN, PLUM;

    static int theme(Context c) {
        int t = c.getSharedPreferences("myalarm", 0).getInt("theme", 0);
        return t >= 0 && t < THEMES.length ? t : 0;
    }

    /** Call before super.onCreate(). */
    static void apply(Activity c) {
        int t = theme(c);
        int[] styles = {R.style.Sunrise, R.style.Midnight, R.style.Black, R.style.Forest,
                R.style.Ocean, R.style.Rose};
        c.setTheme(styles[t]);
        int[] k = COLORS[t];
        BG = k[0]; CARD = k[1]; INK = k[2]; SOFT = k[3];
        CHIP = k[4]; CORAL = k[5]; SUN = k[6]; PLUM = k[7];
    }

    static int accent(int theme) {
        return COLORS[theme][5];
    }

    static int background(int theme) {
        return COLORS[theme][0];
    }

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
