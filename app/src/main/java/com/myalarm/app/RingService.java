package com.myalarm.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;

public class RingService extends Service {
    public static final String STOP = "com.myalarm.app.STOP";
    public static final String SNOOZE = "com.myalarm.app.SNOOZE";
    public static final String DONE = "com.myalarm.app.DONE";
    private static final long MAX_RING_MS = 2 * 60 * 1000L;
    private static final int FLAGS = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;

    private final Handler h = new Handler(Looper.getMainLooper());
    private MediaPlayer player;
    private Torch torch;
    private PowerManager.WakeLock wake;
    private Alarm alarm;

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }

    @Override
    public int onStartCommand(Intent i, int flags, int startId) {
        String act = i == null ? null : i.getAction();
        if (SNOOZE.equals(act) && alarm != null) Scheduler.snooze(this, alarm.id, alarm.snooze);
        Alarm next = i == null || act != null ? null : Store.find(this, i.getIntExtra("id", -1));
        if (next == null) {
            finish();
            return START_NOT_STICKY;
        }
        silence();
        alarm = next;
        ring();
        return START_NOT_STICKY;
    }

    private PendingIntent action(String name, int code) {
        return PendingIntent.getService(this, code,
                new Intent(this, RingService.class).setAction(name), FLAGS);
    }

    private void ring() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        NotificationChannel ch = new NotificationChannel("ring", "Ringing alarm",
                NotificationManager.IMPORTANCE_HIGH);
        ch.setSound(null, null);
        ch.enableVibration(false);
        nm.createNotificationChannel(ch);

        PendingIntent full = PendingIntent.getActivity(this, 1,
                new Intent(this, RingActivity.class).putExtra("id", alarm.id)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), FLAGS);
        Notification n = new Notification.Builder(this, "ring")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(alarm.label.isEmpty() ? "MY ALARM" : alarm.label)
                .setContentText("Alarm is ringing")
                .setCategory(Notification.CATEGORY_ALARM)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setContentIntent(full)
                .setFullScreenIntent(full, true)
                .addAction(new Notification.Action.Builder(null, "Stop", action(STOP, 2)).build())
                .addAction(new Notification.Action.Builder(null,
                        "Snooze " + alarm.snooze + " min", action(SNOOZE, 3)).build())
                .build();
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        } else {
            startForeground(1, n);
        }

        wake = getSystemService(PowerManager.class)
                .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "myalarm:ring");
        wake.acquire(MAX_RING_MS + 10000);

        playSound();
        if (alarm.vibrate) {
            getSystemService(Vibrator.class).vibrate(
                    VibrationEffect.createWaveform(new long[]{0, 700, 500}, 0),
                    new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
        }
        if (alarm.light != Alarm.LIGHT_OFF) {
            torch = new Torch(this);
            if (alarm.light == Alarm.LIGHT_BLINK) torch.blink(alarm.blinkMs);
            else torch.on();
        }
        h.postDelayed(this::finish, MAX_RING_MS);
    }

    /** The chosen sound first; default sounds if it was deleted or cannot play. */
    private void playSound() {
        if (!alarm.sound.isEmpty() && play(Uri.parse(alarm.sound))) return;
        int[] types = {RingtoneManager.TYPE_ALARM, RingtoneManager.TYPE_RINGTONE,
                RingtoneManager.TYPE_NOTIFICATION};
        for (int type : types) {
            Uri u = RingtoneManager.getDefaultUri(type);
            if (u != null && play(u)) return;
        }
    }

    private boolean play(Uri u) {
        MediaPlayer p = new MediaPlayer();
        try {
            p.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM).build());
            p.setDataSource(this, u);
            p.setLooping(true);
            p.prepare();
            p.start();
            player = p;
            return true;
        } catch (Exception e) {
            Log.e("MyAlarm", "Sound failed: " + u, e);
            p.release();
            return false;
        }
    }

    private void silence() {
        h.removeCallbacksAndMessages(null);
        if (player != null) player.release();
        player = null;
        getSystemService(Vibrator.class).cancel();
        if (torch != null) torch.off();
        torch = null;
        if (wake != null && wake.isHeld()) wake.release();
    }

    private void finish() {
        silence();
        sendBroadcast(new Intent(DONE).setPackage(getPackageName()));
        stopForeground(STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    @Override
    public void onDestroy() {
        silence();
        super.onDestroy();
    }
}
