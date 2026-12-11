package com.yawmi.planner;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import androidx.core.content.ContextCompat;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Intent s = new Intent(context, AlarmService.class);
        s.putExtra("title", intent.getStringExtra("title"));
        s.putExtra("body", intent.getStringExtra("body"));
        ContextCompat.startForegroundService(context, s);
    }
}
