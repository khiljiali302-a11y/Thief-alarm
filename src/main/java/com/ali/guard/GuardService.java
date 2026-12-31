package com.ali.guard;

import android.app.*;
import android.content.*;
import android.hardware.*;
import android.media.*;
import android.os.*;

public class GuardService extends Service implements SensorEventListener {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private SensorManager sensors;
    private PowerManager.WakeLock wake;
    private MediaPlayer player;
    private float[] first;
    private boolean started, armed;

    private final BroadcastReceiver unplug = new BroadcastReceiver() {
        @Override
        public void onReceive(Context c, Intent i) {
            if (armed) alarm();
        }
    };

    @Override
    public int onStartCommand(Intent intent, int flags, int id) {
        if (started) return START_STICKY;
        started = true;
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(
                "g", "Guard", NotificationManager.IMPORTANCE_LOW));
        startForeground(1, new Notification.Builder(this, "g")
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .setContentTitle("Guard is on").build());

        wake = getSystemService(PowerManager.class)
                .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "guard:on");
        wake.acquire();
        sensors = getSystemService(SensorManager.class);
        sensors.registerListener(this,
                sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
                SensorManager.SENSOR_DELAY_NORMAL);
        registerReceiver(unplug, new IntentFilter(Intent.ACTION_POWER_DISCONNECTED));
        handler.postDelayed(() -> armed = true, 5000);
        return START_STICKY;
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        if (!armed) return;
        if (first == null) { first = e.values.clone(); return; }
        float move = Math.abs(e.values[0] - first[0])
                + Math.abs(e.values[1] - first[1])
                + Math.abs(e.values[2] - first[2]);
        if (move > 3) alarm();
    }

    private void alarm() {
        if (player != null) return;
        try {
            player = new MediaPlayer();
            player.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM).build());
            player.setDataSource(this,
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM));
            player.setLooping(true);
            player.prepare();
            player.start();
            keepLoud();
        } catch (Exception e) {
            player = null;
        }
    }

    private void keepLoud() {
        AudioManager audio = getSystemService(AudioManager.class);
        audio.setStreamVolume(AudioManager.STREAM_ALARM,
                audio.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0);
        handler.postDelayed(this::keepLoud, 500);
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (started) {
            sensors.unregisterListener(this);
            unregisterReceiver(unplug);
            wake.release();
        }
        if (player != null) player.release();
        super.onDestroy();
    }

    @Override
    public void onAccuracyChanged(Sensor s, int a) { }

    @Override
    public IBinder onBind(Intent i) { return null; }
}
