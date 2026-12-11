package com.yawmi.planner;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationManagerCompat;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import org.json.JSONArray;
import org.json.JSONObject;

@CapacitorPlugin(name = "HourlyAlarm")
public class AlarmPlugin extends Plugin {

    @PluginMethod
    public void schedule(PluginCall call) {
        try {
            JSArray arr = call.getArray("alarms");
            JSONArray list = arr == null ? new JSONArray() : arr;
            int n = AlarmScheduler.scheduleAll(getContext(), list);
            JSObject o = new JSObject();
            o.put("count", n);
            call.resolve(o);
        } catch (Exception e) {
            call.reject(String.valueOf(e.getMessage()));
        }
    }

    @PluginMethod
    public void cancelAll(PluginCall call) {
        AlarmScheduler.cancelAll(getContext());
        call.resolve();
    }

    @PluginMethod
    public void test(PluginCall call) {
        try {
            int sec = call.getInt("seconds", 20);
            JSONArray arr = new JSONArray();
            JSONObject o = new JSONObject();
            o.put("id", 7);
            o.put("at", System.currentTimeMillis() + sec * 1000L);
            o.put("title", "\u23f0 Test");
            o.put("body", "\u0627\u0644\u0645\u0646\u0628\u0647 \u0634\u063a\u0627\u0644");
            arr.put(o);
            AlarmManager am = (AlarmManager) getContext().getSystemService(Context.ALARM_SERVICE);
            android.app.PendingIntent pi = android.app.PendingIntent.getBroadcast(getContext(), 7,
                    new Intent(getContext(), AlarmReceiver.class)
                            .putExtra("title", o.getString("title"))
                            .putExtra("body", o.getString("body")),
                    AlarmScheduler.flags());
            android.app.PendingIntent show = android.app.PendingIntent.getActivity(getContext(), 0,
                    new Intent(getContext(), MainActivity.class), AlarmScheduler.flags());
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(o.getLong("at"), show), pi);
            call.resolve();
        } catch (Exception e) {
            call.reject(String.valueOf(e.getMessage()));
        }
    }

    @PluginMethod
    public void status(PluginCall call) {
        Context c = getContext();
        JSObject o = new JSObject();
        o.put("notifications", NotificationManagerCompat.from(c).areNotificationsEnabled());
        boolean fs = true;
        if (Build.VERSION.SDK_INT >= 34) {
            fs = ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).canUseFullScreenIntent();
        }
        o.put("fullScreen", fs);
        boolean ex = true;
        if (Build.VERSION.SDK_INT >= 31) {
            ex = ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).canScheduleExactAlarms();
        }
        o.put("exact", ex);
        PowerManager pm = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
        o.put("battery", pm.isIgnoringBatteryOptimizations(c.getPackageName()));
        call.resolve(o);
    }

    @PluginMethod
    public void requestNotifications(PluginCall call) {
        if (Build.VERSION.SDK_INT >= 33 && getActivity() != null) {
            ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1001);
        }
        call.resolve();
    }

    @PluginMethod
    public void openSettings(PluginCall call) {
        String what = call.getString("what", "");
        String pkg = getContext().getPackageName();
        Intent i;
        if ("fullScreen".equals(what) && Build.VERSION.SDK_INT >= 34) {
            i = new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:" + pkg));
        } else if ("exact".equals(what) && Build.VERSION.SDK_INT >= 31) {
            i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + pkg));
        } else if ("battery".equals(what)) {
            i = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
        } else if ("notifications".equals(what) && Build.VERSION.SDK_INT >= 26) {
            i = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, pkg);
        } else {
            i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + pkg));
        }
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        getContext().startActivity(i);
        call.resolve();
    }
}
