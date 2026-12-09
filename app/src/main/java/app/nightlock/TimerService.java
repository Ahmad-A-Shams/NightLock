package app.nightlock;

import android.app.*;
import android.app.admin.DevicePolicyManager;
import android.content.*;
import android.os.*;
import androidx.core.app.NotificationCompat;

public class TimerService extends Service {
    public static final String ACTION_START="nightlock.START", ACTION_EXTEND="nightlock.EXTEND", ACTION_LOCK_NOW="nightlock.LOCK_NOW";
    public static final String EXTRA_MINUTES="minutes", EXTRA_WARNING_DEADLINE="warning_deadline";
    private static final String TIMER_CHANNEL="nightlock_timer_v2";
    private static final String WARNING_CHANNEL="nightlock_warning_v3";
    private static final int NOTIFICATION_ID=41;
    private static final int WARNING_NOTIFICATION_ID=42;
    private static final long WARNING_MS=10_000L;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private long deadline, warningDeadline;
    private boolean warning;
    private Runnable ticker;

    @Override public void onCreate(){super.onCreate();createChannels();}
    @Override public int onStartCommand(Intent intent,int flags,int startId){
        String action=intent==null?null:intent.getAction();
        if(ACTION_LOCK_NOW.equals(action)){lockDevice();return START_NOT_STICKY;}
        long now=System.currentTimeMillis();
        if(ACTION_START.equals(action)||ACTION_EXTEND.equals(action)){
            int mins=Math.max(1,Math.min(720,intent.getIntExtra(EXTRA_MINUTES,30)));
            deadline=now+mins*60_000L; warning=false; warningDeadline=0; saveState();
        }else restoreState();
        if(deadline<=0){stopSelf();return START_NOT_STICKY;}
        if(warning)startForeground(WARNING_NOTIFICATION_ID,buildWarningNotification());
        else startForeground(NOTIFICATION_ID,buildTimerNotification());
        scheduleTick(); return START_STICKY;
    }
    private void scheduleTick(){
        if(ticker!=null)handler.removeCallbacks(ticker);
        ticker=new Runnable(){@Override public void run(){
            long now=System.currentTimeMillis();
            if(warning){
                if(warningDeadline<=0||now>=warningDeadline){lockDevice();return;}
                updateNotification(buildWarningNotification(),WARNING_NOTIFICATION_ID);
            }else if(deadline<=0||now>=deadline){
                warning=true;warningDeadline=now+WARNING_MS;saveState();
                // Post the warning as a NEW foreground notification. Updating the timer's
                // existing notification does not reliably trigger Android's full-screen intent.
                startForeground(WARNING_NOTIFICATION_ID,buildWarningNotification());
                NotificationManager nm=getSystemService(NotificationManager.class);
                if(nm!=null)nm.cancel(NOTIFICATION_ID);
            }else updateNotification(buildTimerNotification(),NOTIFICATION_ID);
            handler.postDelayed(this,1000);
        }};
        handler.post(ticker);
    }
    private Notification buildTimerNotification(){
        long left=Math.max(0,deadline-System.currentTimeMillis());
        return new NotificationCompat.Builder(this,TIMER_CHANNEL).setSmallIcon(R.drawable.ic_stat_nightlock)
            .setContentTitle("NightLock is running").setContentText("Screen locks in "+format(left))
            .setOngoing(true).setOnlyAlertOnce(true).setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(openAppPendingIntent()).build();
    }
    private Notification buildWarningNotification(){
        Intent open=new Intent(this,WarningActivity.class);open.putExtra(EXTRA_WARNING_DEADLINE,warningDeadline);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent warningPi=PendingIntent.getActivity(this,22,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Intent lock=new Intent(this,TimerService.class);lock.setAction(ACTION_LOCK_NOW);
        PendingIntent lockPi=PendingIntent.getService(this,23,lock,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        long remaining=Math.max(0,warningDeadline-System.currentTimeMillis());
        return new NotificationCompat.Builder(this,WARNING_CHANNEL).setSmallIcon(R.drawable.ic_stat_nightlock)
            .setContentTitle("NightLock: screen locking soon")
            .setContentText("Locking in "+Math.max(1,(remaining+999)/1000)+" seconds")
            .setPriority(NotificationCompat.PRIORITY_MAX).setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC).setOngoing(true).setOnlyAlertOnce(true)
            .setContentIntent(warningPi).setFullScreenIntent(warningPi,true)
            .addAction(android.R.drawable.ic_menu_edit,"Add time",warningPi)
            .addAction(android.R.drawable.ic_lock_lock,"Lock now",lockPi).build();
    }
    private PendingIntent openAppPendingIntent(){
        Intent i=new Intent(this,MainActivity.class);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(this,1,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    }
    private void updateNotification(Notification n,int id){NotificationManager nm=getSystemService(NotificationManager.class);if(nm!=null)nm.notify(id,n);}
    private void lockDevice(){
        handler.removeCallbacksAndMessages(null);
        DevicePolicyManager dpm=(DevicePolicyManager)getSystemService(DEVICE_POLICY_SERVICE);
        ComponentName admin=new ComponentName(this,NightLockAdminReceiver.class);
        if(dpm!=null&&dpm.isAdminActive(admin))dpm.lockNow();
        getSharedPreferences("timer",MODE_PRIVATE).edit().clear().apply();
        NotificationManager nm=getSystemService(NotificationManager.class);
        if(nm!=null){nm.cancel(NOTIFICATION_ID);nm.cancel(WARNING_NOTIFICATION_ID);}
        stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();
    }
    private void saveState(){getSharedPreferences("timer",MODE_PRIVATE).edit().putLong("deadline",deadline).putLong("warningDeadline",warningDeadline).putBoolean("warning",warning).apply();}
    private void restoreState(){android.content.SharedPreferences p=getSharedPreferences("timer",MODE_PRIVATE);deadline=p.getLong("deadline",0);warningDeadline=p.getLong("warningDeadline",0);warning=p.getBoolean("warning",false);}
    private String format(long ms){long s=Math.max(0,(ms+999)/1000),h=s/3600,m=(s%3600)/60,sec=s%60;return h>0?String.format(java.util.Locale.getDefault(),"%02d:%02d:%02d",h,m,sec):String.format(java.util.Locale.getDefault(),"%02d:%02d",m,sec);}
    private void createChannels(){
        NotificationManager nm=getSystemService(NotificationManager.class);if(nm==null)return;
        NotificationChannel timer=new NotificationChannel(TIMER_CHANNEL,"Sleep timer",NotificationManager.IMPORTANCE_LOW);
        timer.setDescription("Live sleep timer countdown");timer.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);nm.createNotificationChannel(timer);
        NotificationChannel warn=new NotificationChannel(WARNING_CHANNEL,"Screen-lock warning",NotificationManager.IMPORTANCE_HIGH);
        warn.setDescription("Important 10-second warning before NightLock locks the screen");
        warn.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);warn.enableVibration(true);nm.createNotificationChannel(warn);
    }
    @Override public void onDestroy(){if(ticker!=null)handler.removeCallbacks(ticker);super.onDestroy();}
    @Override public IBinder onBind(Intent intent){return null;}
}