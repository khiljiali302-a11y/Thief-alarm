package com.ali.guard;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.text.InputType;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView circle;
    private boolean active;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (getActionBar() != null) getActionBar().hide();
        requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
    }

    @Override
    protected void onResume() {
        super.onResume();
        PinLock.show(this, this::draw);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacksAndMessages(null);
        super.onPause();
    }

    private void draw() {
        int[] colors = {Color.rgb(250, 204, 21), Color.rgb(15, 40, 90),
                Color.rgb(127, 29, 29)};
        int chosen = getSharedPreferences("style", 0).getInt("bg", 1);

        FrameLayout page = new FrameLayout(this);
                page.setBackground(Design.background(colors[chosen]));
        getWindow().setStatusBarColor(colors[chosen]);

        TextView dots = new TextView(this);
        dots.setText("⋮");
        dots.setTextSize(36);
        dots.setTextColor(chosen == 0 ? Color.BLACK : Color.WHITE);
        dots.setPadding(60, 30, 60, 30);
        dots.setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(this, dots);
            menu.getMenu().add("Settings");
            menu.setOnMenuItemClickListener(item -> { settings(); return true; });
            menu.show();
        });
        page.addView(dots, new FrameLayout.LayoutParams(-2, -2,
                Gravity.TOP | Gravity.END));

        circle = new TextView(this);
        circle.setTextSize(40);
        circle.setTextColor(Color.WHITE);
        circle.setGravity(Gravity.CENTER);
        int size = (int) (220 * getResources().getDisplayMetrics().density);
        page.addView(circle, new FrameLayout.LayoutParams(size, size, Gravity.CENTER));
        circle.setOnClickListener(v -> toggle());

        active = isRunning();
        paint(active);
        setContentView(page);
    }

    private void toggle() {
        Intent guard = new Intent(this, GuardService.class);
        handler.removeCallbacksAndMessages(null);
        if (active) {
            stopService(guard);
            active = false;
            paint(false);
        } else {
            startForegroundService(guard);
            active = true;
            count(5);
        }
    }

    private void count(int n) {
        if (n == 0) { paint(true); return; }
        circle.setText(String.valueOf(n));
        handler.postDelayed(() -> count(n - 1), 1000);
    }

        private void paint(boolean on) {
        circle.setBackground(on
                ? Design.button(Color.rgb(74, 222, 128), Color.rgb(21, 101, 52),
                        Color.rgb(210, 255, 225))
                : Design.button(Color.rgb(190, 90, 235), Color.rgb(75, 45, 160),
                        Color.rgb(235, 210, 255)));
        circle.setTypeface(null, android.graphics.Typeface.BOLD);
        circle.setShadowLayer(8, 0, 5, Color.argb(120, 0, 0, 0));
        circle.setText(on ? "STOP" : "START");
        }

    @SuppressWarnings("deprecation")
    private boolean isRunning() {
        ActivityManager am = getSystemService(ActivityManager.class);
        for (ActivityManager.RunningServiceInfo s : am.getRunningServices(100))
            if (s.service.getClassName().equals(GuardService.class.getName()))
                return true;
        return false;
    }

    private void settings() {
        new AlertDialog.Builder(this).setTitle("Settings")
            .setItems(new String[]{"Change PIN", "Background color"}, (d, which) -> {
                if (which == 0) changePin();
                else new AlertDialog.Builder(this).setTitle("Background")
                    .setItems(new String[]{"Yellow", "Blue", "Red"}, (d2, color) -> {
                        getSharedPreferences("style", 0).edit()
                                .putInt("bg", color).apply();
                        handler.removeCallbacksAndMessages(null);
                        draw();
                    }).show();
            }).show();
    }

    private void changePin() {
        EditText input = new EditText(this);
        input.setHint("New PIN (at least 4 digits)");
        input.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        new AlertDialog.Builder(this).setTitle("Change PIN").setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", (d, w) -> {
                String pin = input.getText().toString();
                boolean ok = pin.length() >= 4;
                if (ok) getSharedPreferences("lock", 0).edit()
                        .putString("pin", pin).apply();
                Toast.makeText(this, ok ? "PIN changed" : "PIN too short",
                        Toast.LENGTH_SHORT).show();
            }).show();
    }
}
