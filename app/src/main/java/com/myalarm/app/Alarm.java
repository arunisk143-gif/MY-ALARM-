package com.myalarm.app;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;

public class Alarm {
    public static final int LIGHT_OFF = 0, LIGHT_BLINK = 1, LIGHT_STEADY = 2;

    public int id;
    public int hour = 6;
    public int minute = 0;
    public String label = "";
    public boolean enabled = true;
    public boolean vibrate = true;
    public int light = LIGHT_BLINK;
    public int blinkMs = 400;
    public int snooze = 5;
    /** Bit 0 = Sunday ... bit 6 = Saturday. 0 means ring once. */
    public int days = 0;
    /** Sound URI chosen by the user. Empty means the phone's default alarm sound. */
    public String sound = "";
    public String soundName = "Default alarm sound";

    public boolean on(int day) {
        return (days & (1 << day)) != 0;
    }

    public JSONObject toJson() throws JSONException {
        return new JSONObject().put("id", id).put("hour", hour).put("minute", minute)
                .put("label", label).put("enabled", enabled).put("vibrate", vibrate)
                .put("light", light).put("blinkMs", blinkMs).put("snooze", snooze)
                .put("days", days).put("sound", sound).put("soundName", soundName);
    }

    public static Alarm fromJson(JSONObject o) throws JSONException {
        Alarm a = new Alarm();
        a.id = o.getInt("id");
        a.hour = o.getInt("hour");
        a.minute = o.getInt("minute");
        a.label = o.optString("label", "");
        a.enabled = o.optBoolean("enabled", true);
        a.vibrate = o.optBoolean("vibrate", true);
        a.light = o.optInt("light", LIGHT_BLINK);
        a.blinkMs = o.optInt("blinkMs", 400);
        a.snooze = o.optInt("snooze", 5);
        a.days = o.optInt("days", 0);
        a.sound = o.optString("sound", "");
        a.soundName = o.optString("soundName", a.soundName);
        return a;
    }

    /** Next ring time strictly after "now". */
    public long nextTrigger(long now) {
        for (int add = 0; add < 9; add++) {
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(now);
            c.add(Calendar.DAY_OF_YEAR, add);
            c.set(Calendar.HOUR_OF_DAY, hour);
            c.set(Calendar.MINUTE, minute);
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);
            if (c.getTimeInMillis() <= now) continue;
            if (days == 0 || on(c.get(Calendar.DAY_OF_WEEK) - 1)) return c.getTimeInMillis();
        }
        return -1;
    }
}
