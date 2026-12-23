package com.myalarm.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        Alarm a = Store.find(c, i.getIntExtra("id", -1));
        if (a == null) return;
        if (!i.getBooleanExtra("snooze", false)) {
            if (a.days != 0) {
                Scheduler.schedule(c, a);
            } else {
                a.enabled = false;
                Store.put(c, a);
            }
        }
        c.startForegroundService(new Intent(c, RingService.class).putExtra("id", a.id));
    }
}
