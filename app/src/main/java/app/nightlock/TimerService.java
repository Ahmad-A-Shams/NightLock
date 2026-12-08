package app.nightlock;

import android.app.*;
import android.app.admin.DevicePolicyManager;
import android.content.*;
import android.os.*;
import androidx.core.app.NotificationCompat;

public class TimerService extends Service {
    public static final String ACTION_START = "nightlock.START";
    public static final String ACTION_EXTEND = "nightlock.EXTEND";
    public static final String ACTION_REQUEST_EXTENSION = "nightlock.REQUEST_EXTENSION";
    public static final String ACTION_LOCK_NOW = "nightlock.LOCK_NOW";
    public static final String EXTRA_MINUTES = "minutes";
    private static final String CHANNEL = "nightlock_timer";
    private static final int NOTIFICATION_ID = 41;
    private static final long WARNING_MS = 10_000L;
    private static final long EXTENSION_WINDOW_MS = 60_000L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private long deadline;
    private long warningDeadline;
    private boolean warning;
    private Runnable ticker;

    @Override public void onCreate() {
        super.onCreate();
        createChannel();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? null : intent.getAction();

        if (ACTION_LOCK_NOW.equals(action)) {
            lockDevice();
            return START_NOT_STICKY;
        }

        if (ACTION_START.equals(action)) {
            int minutes = intent.getIntExtra(EXTRA_MINUTES, 30);
            deadline = System.currentTimeMillis() + minutes * 60_000L;
            warning = false;
            saveState();
        } else if (ACTION_REQUEST_EXTENSION.equals(action)) {
            warningDeadline = System.currentTimeMillis() + EXTENSION_WINDOW_MS;
            saveState();
        } else if (ACTION_EXTEND.equals(action)) {
            int minutes = Math.max(1, intent.getIntExtra(EXTRA_MINUTES, 10));
            deadline = System.currentTimeMillis() + minutes * 60_000L;
            warning = false;
            warningDeadline = 0;
            saveState();
        } else if (deadline == 0) {
            restoreState();
        }

        startForeground(NOTIFICATION_ID, buildTimerNotification());
        scheduleTick();
        return START_STICKY;
    }

    private void scheduleTick() {
        if (ticker != null) handler.removeCallbacks(ticker);
        ticker = new Runnable() {
            @Override public void run() {
                long now = System.currentTimeMillis();
                if (warning) {
                    if (warningDeadline > 0 && now >= warningDeadline) {
                        lockDevice();
                        return;
                    }
                    updateNotification(buildWarningNotification());
                } else if (deadline > 0 && now >= deadline) {
                    warning = true;
                    warningDeadline = now + WARNING_MS;
                    saveState();
                    updateNotification(buildWarningNotification());
                } else {
                    updateNotification(buildTimerNotification());
                }
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(ticker);
    }

    private Notification buildTimerNotification() {
        long left = Math.max(0, deadline - System.currentTimeMillis());
        return new NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("NightLock is running")
            .setContentText("Screen locks in " + format(left))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openAppPendingIntent(false))
            .build();
    }

    private Notification buildWarningNotification() {
        Intent lock = new Intent(this, LockActionReceiver.class);
        PendingIntent lockPi = PendingIntent.getBroadcast(this, 3, lock,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return new NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("NightLock: time is up")
            .setContentText("Your screen will lock in 10 seconds. Tap to add time.")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setUsesChronometer(true)
            .setWhen(System.currentTimeMillis() + Math.max(0, warningDeadline - System.currentTimeMillis()))
            .setChronometerCountDown(true)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openAppPendingIntent(true))
            .addAction(android.R.drawable.ic_menu_edit, "Add time", openAppPendingIntent(true))
            .addAction(android.R.drawable.ic_lock_lock, "Lock now", lockPi)
            .build();
    }

    private PendingIntent openAppPendingIntent(boolean extension) {
        Intent i = new Intent(this, MainActivity.class);
        i.putExtra("open_extension", extension);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(this, extension ? 2 : 1, i,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private void updateNotification(Notification n) {
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.notify(NOTIFICATION_ID, n);
    }

    private void lockDevice() {
        handler.removeCallbacksAndMessages(null);
        DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE);
        ComponentName admin = new ComponentName(this, NightLockAdminReceiver.class);
        if (dpm != null && dpm.isAdminActive(admin)) {
            dpm.lockNow();
        }
        stopForeground(STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    private void saveState() {
        getSharedPreferences("timer", MODE_PRIVATE).edit()
            .putLong("deadline", deadline)
            .putLong("warningDeadline", warningDeadline)
            .putBoolean("warning", warning).apply();
    }

    private void restoreState() {
        android.content.SharedPreferences p = getSharedPreferences("timer", MODE_PRIVATE);
        deadline = p.getLong("deadline", 0);
        warningDeadline = p.getLong("warningDeadline", 0);
        warning = p.getBoolean("warning", false);
    }

    private String format(long millis) {
        long sec = Math.max(0, millis / 1000);
        return String.format(java.util.Locale.getDefault(), "%02d:%02d", sec / 60, sec % 60);
    }

    private void createChannel() {
        NotificationChannel c = new NotificationChannel(CHANNEL, "Sleep timer",
            NotificationManager.IMPORTANCE_HIGH);
        c.setDescription("Timer status and the final screen-lock warning");
        getSystemService(NotificationManager.class).createNotificationChannel(c);
    }

    @Override public void onDestroy() {
        if (ticker != null) handler.removeCallbacks(ticker);
        super.onDestroy();
    }

    @Override public android.os.IBinder onBind(Intent intent) { return null; }
}
