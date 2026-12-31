package com.ali.guard;

import android.app.Activity;
import android.content.SharedPreferences;
import android.text.InputType;
import android.view.Gravity;
import android.widget.*;

public class PinLock {
    static void show(Activity a, Runnable open) {
        SharedPreferences prefs = a.getSharedPreferences("lock", 0);
        String saved = prefs.getString("pin", null);
        LinearLayout page = new LinearLayout(a);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setPadding(60, 60, 60, 60);

        TextView title = new TextView(a);
        title.setText(saved == null ? "🔐 Set a new PIN" : "🔒 Enter PIN");
        title.setTextSize(24);
        page.addView(title);

        EditText input = new EditText(a);
        input.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        page.addView(input, new LinearLayout.LayoutParams(-1, -2));

        Button ok = new Button(a);
        ok.setText("OK");
        ok.setOnClickListener(v -> {
            String pin = input.getText().toString();
            if (saved == null && pin.length() >= 4) {
                prefs.edit().putString("pin", pin).apply();
                open.run();
            } else if (pin.equals(saved)) {
                open.run();
            } else {
                input.setText("");
                input.setError(saved == null ? "At least 4 digits" : "Wrong PIN");
            }
        });
        page.addView(ok);
        a.setContentView(page);
    }
}
