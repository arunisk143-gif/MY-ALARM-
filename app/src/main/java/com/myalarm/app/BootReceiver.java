package com.myalarm.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Sets the alarms again after restart, app update or clock change. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        for (Alarm a : Store.load(c)) if (a.enabled) Scheduler.schedule(c, a);
    }
}
