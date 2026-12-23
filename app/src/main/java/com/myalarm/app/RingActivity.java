package com.myalarm.app;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;

public class RingActivity extends Activity {
    private final BroadcastReceiver done = new BroadcastReceiver() {
        @Override
        public void onReceive(Context c, Intent i) {
            finish();
        }
    };

    private void send(String action) {
        startService(new Intent(this, RingService.class).setAction(action));
        finish();
    }

    @Override
    protected void onCreate(Bundle state) {
        Ui.apply(this);
        super.onCreate(state);
        setShowWhenLocked(true);
        setTurnScreenOn(true);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().getDecorView().setSystemUiVisibility(0);
        getWindow().setStatusBarColor(Ui.PLUM);
        getWindow().setNavigationBarColor(Ui.CORAL);
        Alarm a = Store.find(this, getIntent().getIntExtra("id", -1));

        LinearLayout root = Ui.column(this);
        root.setFitsSystemWindows(true);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Ui.PLUM, Ui.CORAL}));

        LinearLayout top = Ui.column(this);
        top.setGravity(Gravity.CENTER);
        TextClock clock = new TextClock(this);
        clock.setTextSize(68);
        clock.setTextColor(Ui.WHITE);
        clock.setGravity(Gravity.CENTER);
        top.addView(clock);
        TextView label = Ui.text(this, a == null || a.label.isEmpty() ? "Wake up!" : a.label,
                24, Ui.SUN, true);
        label.setGravity(Gravity.CENTER);
        top.addView(label);
        root.addView(top, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView stop = Ui.text(this, "STOP", 30, Ui.CORAL, true);
        stop.setGravity(Gravity.CENTER);
        stop.setBackground(Ui.round(this, Ui.WHITE, 90));
        stop.setOnClickListener(v -> send(RingService.STOP));
        root.addView(stop, new LinearLayout.LayoutParams(Ui.dp(this, 180), Ui.dp(this, 180)));

        TextView snooze = Ui.pill(this, "Snooze " + (a == null ? 5 : a.snooze) + " min", Ui.DARK, Ui.WHITE);
        snooze.setOnClickListener(v -> send(RingService.SNOOZE));
        LinearLayout.LayoutParams p = Ui.wide(this, 32);
        p.setMargins(Ui.dp(this, 40), p.topMargin, Ui.dp(this, 40), Ui.dp(this, 48));
        root.addView(snooze, p);
        setContentView(root);

        IntentFilter f = new IntentFilter(RingService.DONE);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(done, f, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(done, f);
    }

    @Override
    protected void onDestroy() {
        unregisterReceiver(done);
        super.onDestroy();
    }
}
