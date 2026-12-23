package com.myalarm.app;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Store {
    public static List<Alarm> load(Context c) {
        List<Alarm> list = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(c.getSharedPreferences("myalarm", 0).getString("alarms", "[]"));
            for (int i = 0; i < a.length(); i++) list.add(Alarm.fromJson(a.getJSONObject(i)));
        } catch (Exception e) {
            Log.e("MyAlarm", "Could not read alarms", e);
        }
        Collections.sort(list, (x, y) -> (x.hour * 60 + x.minute) - (y.hour * 60 + y.minute));
        return list;
    }

    private static void save(Context c, List<Alarm> list) {
        try {
            JSONArray a = new JSONArray();
            for (Alarm x : list) a.put(x.toJson());
            c.getSharedPreferences("myalarm", 0).edit().putString("alarms", a.toString()).apply();
        } catch (Exception e) {
            Log.e("MyAlarm", "Could not save alarms", e);
        }
    }

    public static Alarm find(Context c, int id) {
        for (Alarm a : load(c)) if (a.id == id) return a;
        return null;
    }

    /** Adds the alarm, or replaces the one with the same id. id 0 gets a new id. */
    public static void put(Context c, Alarm alarm) {
        List<Alarm> list = load(c);
        if (alarm.id == 0) {
            for (Alarm a : list) alarm.id = Math.max(alarm.id, a.id);
            alarm.id++;
        }
        list.removeIf(a -> a.id == alarm.id);
        list.add(alarm);
        save(c, list);
    }

    public static void remove(Context c, int id) {
        List<Alarm> list = load(c);
        list.removeIf(a -> a.id == id);
        save(c, list);
    }
}
