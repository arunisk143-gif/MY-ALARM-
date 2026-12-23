package com.myalarm.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.NotificationManager;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;
import java.util.List;

public class MainActivity extends Activity {
    private static final String[] DAYS = {"S", "M", "T", "W", "T", "F", "S"};
    private static final String[] NAMES = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

    private Torch torch;
    private FrameLayout page;
    private LinearLayout list;
    private TextView next, tabAlarm, tabTorch;
    private int tab;
    private boolean torchOn, blinking;
    private final int[] speed = {400};

    private int dp(int v) {
        return Ui.dp(this, v);
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        torch = new Torch(this);
        if (state != null) tab = state.getInt("tab");

        LinearLayout root = Ui.column(this);
        root.setFitsSystemWindows(true);
        page = new FrameLayout(this);
        root.addView(page, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout nav = Ui.row(this);
        nav.setBackgroundColor(Ui.CARD);
        nav.setPadding(dp(16), dp(8), dp(16), dp(8));
        tabAlarm = Ui.pill(this, "⏰  Alarms", Ui.CARD, Ui.INK);
        tabTorch = Ui.pill(this, "🔦  Torch", Ui.CARD, Ui.INK);
        nav.addView(tabAlarm, new LinearLayout.LayoutParams(0, -2, 1));
        nav.addView(tabTorch, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(nav);
        tabAlarm.setOnClickListener(v -> show(0));
        tabTorch.setOnClickListener(v -> show(1));
        setContentView(root);

        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        show(tab);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("tab", tab);
    }

    private void show(int which) {
        tab = which;
        tabAlarm.setBackground(Ui.round(this, tab == 0 ? Ui.SUN : Ui.CARD, 28));
        tabTorch.setBackground(Ui.round(this, tab == 1 ? Ui.SUN : Ui.CARD, 28));
        page.removeAllViews();
        page.addView(tab == 0 ? alarmPage() : torchPage());
    }

    // ---------- Alarms ----------

    private View alarmPage() {
        FrameLayout frame = new FrameLayout(this);
        ScrollView sv = new ScrollView(this);
        LinearLayout col = Ui.column(this);
        col.setPadding(dp(18), dp(14), dp(18), dp(96));
        sv.addView(col);
        frame.addView(sv);

        col.addView(Ui.text(this, "MY ALARM", 26, Ui.INK, true));

        LinearLayout hero = Ui.column(this);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Ui.CORAL, Ui.PLUM});
        g.setCornerRadius(dp(32));
        hero.setBackground(g);
        hero.setPadding(dp(18), dp(22), dp(18), dp(18));
        hero.addView(new ClockView(this), new LinearLayout.LayoutParams(dp(190), dp(190)));
        TextClock date = new TextClock(this);
        date.setFormat12Hour("EEEE, d MMMM  •  h:mm a");
        date.setFormat24Hour("EEEE, d MMMM  •  HH:mm");
        date.setTextColor(Ui.CARD);
        date.setTextSize(15);
        date.setPadding(0, dp(14), 0, dp(4));
        hero.addView(date);
        next = Ui.text(this, "", 14, Ui.SUN, true);
        hero.addView(next);
        col.addView(hero, Ui.wide(this, 12));

        addPermissionHint(col);

        list = Ui.column(this);
        col.addView(list);
        fillList();

        TextView add = Ui.text(this, "+", 34, Ui.CARD, false);
        add.setGravity(Gravity.CENTER);
        add.setContentDescription("Add alarm");
        add.setBackground(Ui.round(this, Ui.CORAL, 32));
        add.setElevation(dp(6));
        add.setOnClickListener(v -> edit(new Alarm()));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(dp(64), dp(64),
                Gravity.BOTTOM | Gravity.END);
        p.setMargins(0, 0, dp(20), dp(16));
        frame.addView(add, p);
        return frame;
    }

    /** Android 14+ can block the full-screen ringing page. */
    private void addPermissionHint(LinearLayout col) {
        if (Build.VERSION.SDK_INT < 34
                || getSystemService(NotificationManager.class).canUseFullScreenIntent()) return;
        TextView t = Ui.pill(this, "Tap to allow the full-screen alarm", Ui.SUN, Ui.INK);
        t.setOnClickListener(v -> startActivity(new Intent(
                Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                Uri.parse("package:" + getPackageName()))));
        col.addView(t, Ui.wide(this, 12));
    }

    private String time(Alarm a) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, a.hour);
        c.set(Calendar.MINUTE, a.minute);
        return DateFormat.getTimeFormat(this).format(c.getTime());
    }

    private String summary(Alarm a) {
        StringBuilder s = new StringBuilder();
        if (a.days == 0) s.append("Once");
        else if (a.days == 127) s.append("Every day");
        else for (int i = 0; i < 7; i++) if (a.on(i)) s.append(NAMES[i]).append(' ');
        s.append(a.light == Alarm.LIGHT_OFF ? "  •  Light off"
                : a.light == Alarm.LIGHT_BLINK ? "  •  🔦 Blink" : "  •  🔦 Steady");
        return s.toString().trim();
    }

    private String until(long ms) {
        long m = (ms - System.currentTimeMillis() + 59999) / 60000;
        return (m >= 1440 ? m / 1440 + " d " : "") + (m % 1440) / 60 + " h " + m % 60 + " min";
    }

    private void fillList() {
        list.removeAllViews();
        List<Alarm> alarms = Store.load(this);
        long soonest = Long.MAX_VALUE;
        for (Alarm a : alarms) {
            if (a.enabled) soonest = Math.min(soonest, a.nextTrigger(System.currentTimeMillis()));
            LinearLayout card = Ui.row(this);
            card.setBackground(Ui.round(this, Ui.CARD, 24));
            card.setPadding(dp(20), dp(14), dp(14), dp(14));
            card.setElevation(dp(2));
            LinearLayout info = Ui.column(this);
            if (!a.label.isEmpty()) info.addView(Ui.text(this, a.label, 14, Ui.CORAL, true));
            info.addView(Ui.text(this, time(a), 36, a.enabled ? Ui.INK : Ui.SOFT, true));
            info.addView(Ui.text(this, summary(a), 13, Ui.SOFT, false));
            card.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
            Switch sw = new Switch(this);
            sw.setChecked(a.enabled);
            sw.setOnCheckedChangeListener((b, on) -> {
                a.enabled = on;
                Store.put(this, a);
                if (on) Scheduler.schedule(this, a);
                else Scheduler.cancel(this, a.id);
                fillList();
            });
            card.addView(sw);
            card.setOnClickListener(v -> edit(a));
            list.addView(card, Ui.wide(this, 12));
        }
        if (alarms.isEmpty()) {
            TextView t = Ui.text(this, "No alarms yet. Tap + to add one.", 15, Ui.SOFT, false);
            t.setGravity(Gravity.CENTER);
            list.addView(t, Ui.wide(this, 28));
        }
        next.setText(soonest == Long.MAX_VALUE ? "No alarm set" : "Rings in " + until(soonest));
    }

    private void edit(Alarm a) {
        final boolean isNew = a.id == 0;
        final int[] hm = {a.hour, a.minute}, days = {a.days}, light = {a.light},
                blink = {a.blinkMs}, snooze = {a.snooze};

        LinearLayout v = Ui.column(this);
        v.setPadding(dp(18), dp(12), dp(18), dp(8));

        TextView when = Ui.pill(this, time(a), Ui.CHIP, Ui.INK);
        when.setTextSize(40);
        when.setOnClickListener(x -> new TimePickerDialog(this, (p, h, m) -> {
            hm[0] = h;
            hm[1] = m;
            Alarm t = new Alarm();
            t.hour = h;
            t.minute = m;
            when.setText(time(t));
        }, hm[0], hm[1], DateFormat.is24HourFormat(this)).show());
        v.addView(when, Ui.wide(this, 0));

        EditText label = new EditText(this);
        label.setHint("Alarm name (optional)");
        label.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        label.setText(a.label);
        v.addView(label, Ui.wide(this, 8));

        v.addView(Ui.text(this, "Repeat", 13, Ui.SOFT, true), Ui.wide(this, 12));
        LinearLayout dayRow = Ui.row(this);
        for (int i = 0; i < 7; i++) {
            final int bit = 1 << i;
            TextView d = Ui.text(this, DAYS[i], 14, Ui.INK, true);
            d.setContentDescription(NAMES[i]);
            d.setGravity(Gravity.CENTER);
            Runnable paint = () -> {
                boolean on = (days[0] & bit) != 0;
                d.setBackground(Ui.round(this, on ? Ui.CORAL : Ui.CHIP, 20));
                d.setTextColor(on ? Ui.CARD : Ui.INK);
            };
            paint.run();
            d.setOnClickListener(x -> {
                days[0] ^= bit;
                paint.run();
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(40), 1);
            p.setMargins(dp(2), 0, dp(2), 0);
            dayRow.addView(d, p);
        }
        v.addView(dayRow, Ui.wide(this, 6));

        v.addView(Ui.text(this, "Flashlight when ringing", 13, Ui.SOFT, true), Ui.wide(this, 14));
        Ui.choices(this, v, new String[]{"Blink", "Steady", "Off"},
                new int[]{Alarm.LIGHT_BLINK, Alarm.LIGHT_STEADY, Alarm.LIGHT_OFF}, light);
        v.addView(Ui.text(this, "Blink speed", 13, Ui.SOFT, true), Ui.wide(this, 14));
        Ui.choices(this, v, new String[]{"Slow", "Normal", "Fast"}, new int[]{800, 400, 150}, blink);
        v.addView(Ui.text(this, "Snooze (minutes)", 13, Ui.SOFT, true), Ui.wide(this, 14));
        Ui.choices(this, v, new String[]{"5", "10", "15"}, new int[]{5, 10, 15}, snooze);

        Switch vib = new Switch(this);
        vib.setText("Vibrate");
        vib.setChecked(a.vibrate);
        v.addView(vib, Ui.wide(this, 16));

        ScrollView sv = new ScrollView(this);
        sv.addView(v);
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle(isNew ? "New alarm" : "Edit alarm")
                .setView(sv)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, w) -> {
                    a.hour = hm[0];
                    a.minute = hm[1];
                    a.label = label.getText().toString().trim();
                    a.days = days[0];
                    a.light = light[0];
                    a.blinkMs = blink[0];
                    a.snooze = snooze[0];
                    a.vibrate = vib.isChecked();
                    a.enabled = true;
                    Store.put(this, a);
                    Scheduler.schedule(this, a);
                    Toast.makeText(this, "Rings in " + until(a.nextTrigger(System.currentTimeMillis())),
                            Toast.LENGTH_SHORT).show();
                    fillList();
                });
        if (!isNew) {
            b.setNeutralButton("Delete", (d, w) -> {
                Scheduler.cancel(this, a.id);
                Store.remove(this, a.id);
                fillList();
            });
        }
        b.show();
    }

    // ---------- Torch ----------

    private View torchPage() {
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        LinearLayout col = Ui.column(this);
        col.setGravity(Gravity.CENTER);
        col.setPadding(dp(24), dp(24), dp(24), dp(24));
        sv.addView(col);

        TextView big = Ui.text(this, "", 30, Ui.INK, true);
        big.setGravity(Gravity.CENTER);
        TextView blinkBtn = Ui.pill(this, "", Ui.CHIP, Ui.INK);
        Runnable paint = () -> {
            boolean on = torchOn || blinking;
            sv.setBackgroundColor(on ? Ui.SUN : Ui.INK);
            big.setText(torchOn ? "ON" : "OFF");
            big.setBackground(Ui.round(this, torchOn ? Ui.CARD : Ui.CHIP, 120));
            blinkBtn.setText(blinking ? "Stop blinking" : "Start blinking");
        };

        big.setOnClickListener(x -> {
            if (!hasFlash()) return;
            torchOn = !torchOn;
            blinking = false;
            if (torchOn) torch.on();
            else torch.off();
            paint.run();
        });
        blinkBtn.setOnClickListener(x -> {
            if (!hasFlash()) return;
            blinking = !blinking;
            torchOn = false;
            if (blinking) torch.blink(speed[0]);
            else torch.off();
            paint.run();
        });

        col.addView(big, new LinearLayout.LayoutParams(dp(220), dp(220)));
        LinearLayout box = Ui.column(this);
        box.setBackground(Ui.round(this, Ui.CARD, 28));
        box.setPadding(dp(14), dp(16), dp(14), dp(16));
        box.addView(Ui.text(this, "Blink speed (set before starting)", 13, Ui.SOFT, true));
        Ui.choices(this, box, new String[]{"Slow", "Normal", "Fast"}, new int[]{800, 400, 150}, speed);
        box.addView(blinkBtn, Ui.wide(this, 12));
        col.addView(box, Ui.wide(this, 36));
        paint.run();
        return sv;
    }

    private boolean hasFlash() {
        if (!torch.available()) Toast.makeText(this, "No flashlight on this phone", Toast.LENGTH_SHORT).show();
        return torch.available();
    }

    @Override
    protected void onDestroy() {
        torch.off();
        super.onDestroy();
    }
}
