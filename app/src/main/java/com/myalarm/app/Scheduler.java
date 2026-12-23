package com.myalarm.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class Scheduler {
    private static final int FLAGS = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;

    private static PendingIntent intent(Context c, int id, boolean snooze) {
        Intent i = new Intent(c, AlarmReceiver.class).putExtra("id", id).putExtra("snooze", snooze);
        return PendingIntent.getBroadcast(c, (snooze ? 100000 : 0) + id, i, FLAGS);
    }

    private static void setAt(Context c, int id, long when, boolean snooze) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        PendingIntent show = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), FLAGS);
        try {
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(when, show), intent(c, id, snooze));
        } catch (SecurityException e) {
            Log.e("MyAlarm", "Exact alarms are not allowed", e);
        }
    }

    public static void schedule(Context c, Alarm a) {
        cancel(c, a.id);
        if (a.enabled) setAt(c, a.id, a.nextTrigger(System.currentTimeMillis()), false);
    }

    public static void cancel(Context c, int id) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        am.cancel(intent(c, id, false));
        am.cancel(intent(c, id, true));
    }

    public static void snooze(Context c, int id, int minutes) {
        setAt(c, id, System.currentTimeMillis() + minutes * 60000L, true);
    }
}
