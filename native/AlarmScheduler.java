package com.yawmi.planner;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import org.json.JSONArray;
import org.json.JSONObject;

final class AlarmScheduler {
    private static final String PREFS = "hourly_alarms";
    private static final String KEY = "list";

    static int flags() {
        int f = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) f |= PendingIntent.FLAG_IMMUTABLE;
        return f;
    }

    private static PendingIntent alarmPi(Context c, int id, String title, String body) {
        Intent i = new Intent(c, AlarmReceiver.class);
        i.putExtra("id", id);
        i.putExtra("title", title);
        i.putExtra("body", body);
        return PendingIntent.getBroadcast(c, id, i, flags());
    }

    private static void setOne(Context c, AlarmManager am, JSONObject o) throws Exception {
        int id = o.getInt("id");
        long at = o.getLong("at");
        PendingIntent pi = alarmPi(c, id, o.optString("title", ""), o.optString("body", ""));
        PendingIntent show = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), flags());
        am.setAlarmClock(new AlarmManager.AlarmClockInfo(at, show), pi);
    }

    static void cancelAll(Context c) {
        try {
            SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            JSONArray old = new JSONArray(sp.getString(KEY, "[]"));
            for (int i = 0; i < old.length(); i++) {
                JSONObject o = old.getJSONObject(i);
                am.cancel(alarmPi(c, o.getInt("id"), "", ""));
            }
            sp.edit().putString(KEY, "[]").apply();
        } catch (Exception ignored) {
        }
    }

    static int scheduleAll(Context c, JSONArray arr) throws Exception {
        cancelAll(c);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        long now = System.currentTimeMillis();
        JSONArray keep = new JSONArray();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            if (o.getLong("at") <= now) continue;
            setOne(c, am, o);
            keep.put(o);
        }
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, keep.toString()).apply();
        return keep.length();
    }

    static void restore(Context c) {
        try {
            SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            JSONArray arr = new JSONArray(sp.getString(KEY, "[]"));
            long now = System.currentTimeMillis();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                if (o.getLong("at") > now) setOne(c, am, o);
            }
        } catch (Exception ignored) {
        }
    }
}
