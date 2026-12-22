package dev.appsurvival;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.app.ServiceCompat;

public class GuardService extends Service {
    static final String EXTRA_TITLE = "title";
    static final String EXTRA_TEXT = "text";
    static final String EXTRA_CHANNEL_NAME = "channelName";
    static final String EXTRA_ICON = "icon";
    private static final String CHANNEL_ID = "app_survival_guard";
    private static final int NOTIFICATION_ID = 7341;
    private static volatile boolean running;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ownTimeout = () -> {
        Log.i("AppSurvival", "guard reached its own time limit");
        stopSelf();
    };

    static boolean isRunning() {
        return running;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String title = extra(intent, EXTRA_TITLE, "Waiting for the system screen");
        String text = extra(intent, EXTRA_TEXT, "The app stays open until you come back.");
        createChannel(extra(intent, EXTRA_CHANNEL_NAME, "System screen guard"));
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(GuardRules.notificationIcon(
                        intent == null ? 0 : intent.getIntExtra(EXTRA_ICON, 0), getApplicationInfo().icon))
                .setContentTitle(title)
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setOngoing(true)
                .setSilent(true)
                .build();
        try {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification,
                    GuardRules.foregroundServiceType(Build.VERSION.SDK_INT));
            running = true;
            Log.i("AppSurvival", "guard started");
            scheduleOwnTimeout(GuardRules.ownTimeoutMs(Build.VERSION.SDK_INT));
        } catch (RuntimeException error) {
            Log.w("AppSurvival", "guard could not start", error);
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onTimeout(int startId) {
        Log.i("AppSurvival", "guard timed out");
        stopSelf();
    }

    @Override
    public void onTimeout(int startId, int fgsType) {
        Log.i("AppSurvival", "guard timed out");
        stopSelf();
    }

    private void scheduleOwnTimeout(long delayMs) {
        handler.removeCallbacks(ownTimeout);
        if (delayMs > 0) {
            handler.postDelayed(ownTimeout, delayMs);
        }
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(ownTimeout);
        running = false;
        Log.i("AppSurvival", "guard stopped");
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private static String extra(Intent intent, String key, String fallback) {
        String value = intent == null ? null : intent.getStringExtra(key);
        return value == null || value.isEmpty() ? fallback : value;
    }

    private void createChannel(String name) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager == null || manager.getNotificationChannel(CHANNEL_ID) != null) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_LOW);
        channel.setShowBadge(false);
        channel.enableVibration(false);
        channel.setSound(null, null);
        manager.createNotificationChannel(channel);
    }
}
