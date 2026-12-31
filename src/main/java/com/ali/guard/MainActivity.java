package com.ali.guard;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
    }

    @Override
    protected void onResume() {
        super.onResume();
        PinLock.show(this, this::draw);
    }

    private void draw() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(50, 100, 50, 50);
        Intent guard = new Intent(this, GuardService.class);

        Button start = new Button(this);
        start.setText("🛡️ Start Guard");
        start.setOnClickListener(v -> {
            startForegroundService(guard);
            Toast.makeText(this, "Guard starts in 5 seconds", Toast.LENGTH_LONG).show();
        });
        page.addView(start);

        Button stop = new Button(this);
        stop.setText("⛔ Stop Guard / Alarm");
        stop.setOnClickListener(v -> stopService(guard));
        page.addView(stop);
        setContentView(page);
    }
}
