package com.yawmi.planner;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;

public class AlarmActivity extends Activity {
    private final BroadcastReceiver fin = new BroadcastReceiver() {
        @Override
        public void onReceive(Context c, Intent i) {
            finish();
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                    | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        String title = getIntent().getStringExtra("title");
        String body = getIntent().getStringExtra("body");

        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.setBackgroundColor(0xFF0F766E);
        l.setPadding(48, 48, 48, 48);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        TextView t1 = new TextView(this);
        t1.setText(title);
        t1.setTextColor(0xFFFFFFFF);
        t1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        t1.setGravity(Gravity.CENTER);

        TextView t2 = new TextView(this);
        t2.setText(body);
        t2.setTextColor(0xFFFFFFFF);
        t2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 38);
        t2.setGravity(Gravity.CENTER);
        t2.setPadding(0, 48, 0, 96);

        Button btn = new Button(this);
        btn.setText("\u062a\u0645\u0627\u0645 \u2705");
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent s = new Intent(AlarmActivity.this, AlarmService.class);
                s.setAction(AlarmService.ACTION_STOP);
                startService(s);
                finish();
            }
        });

        l.addView(t1);
        l.addView(t2);
        l.addView(btn, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 220));
        setContentView(l);

        ContextCompat.registerReceiver(this, fin, new IntentFilter(AlarmService.ACTION_FINISH),
                ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onDestroy() {
        try {
            unregisterReceiver(fin);
        } catch (Exception ignored) {
        }
        super.onDestroy();
    }
}
