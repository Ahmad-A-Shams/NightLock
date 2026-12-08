package app.nightlock;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class WarningActivity extends AppCompatActivity {
    private TextView countdown;
    private EditText extensionInput;
    private CountDownTimer timer;
    private long warningDeadline;
    @Override protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        if(android.os.Build.VERSION.SDK_INT>=27){setShowWhenLocked(true);setTurnScreenOn(true);}
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON|WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED|WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON|WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
        warningDeadline=getIntent().getLongExtra(TimerService.EXTRA_WARNING_DEADLINE,System.currentTimeMillis()+10_000L);
        buildUi();startCountdown();
    }
    private void buildUi(){
        int pad=dp(28);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setGravity(Gravity.CENTER);root.setPadding(pad,pad,pad,pad);root.setBackgroundColor(0xFF171923);
        TextView title=new TextView(this);title.setText("Time is up");title.setTextColor(-1);title.setTextSize(30);title.setGravity(Gravity.CENTER);title.setTypeface(null,1);root.addView(title,match());
        TextView msg=new TextView(this);msg.setText("NightLock is about to lock your screen.");msg.setTextColor(0xFFD6D8E2);msg.setTextSize(16);msg.setGravity(Gravity.CENTER);msg.setPadding(0,dp(12),0,dp(18));root.addView(msg,match());
        countdown=new TextView(this);countdown.setTextSize(54);countdown.setTextColor(-1);countdown.setGravity(Gravity.CENTER);countdown.setTypeface(android.graphics.Typeface.MONOSPACE,1);root.addView(countdown,match());
        TextView label=new TextView(this);label.setText("Need more time? Choose an extension (minutes)");label.setTextColor(0xFFD6D8E2);label.setPadding(0,dp(24),0,dp(4));root.addView(label,match());
        extensionInput=new EditText(this);extensionInput.setSingleLine(true);extensionInput.setInputType(2);extensionInput.setText("10");extensionInput.setTextSize(22);extensionInput.setGravity(Gravity.CENTER);extensionInput.setTextColor(-1);root.addView(extensionInput,match());
        Button add=new Button(this);add.setText("Add time");add.setAllCaps(false);add.setOnClickListener(v->addTime());LinearLayout.LayoutParams a=match();a.topMargin=dp(14);root.addView(add,a);
        Button lock=new Button(this);lock.setText("Lock now");lock.setAllCaps(false);lock.setOnClickListener(v->lockNow());LinearLayout.LayoutParams l=match();l.topMargin=dp(8);root.addView(lock,l);
        setContentView(root);
    }
    private void startCountdown(){long left=Math.max(0,warningDeadline-System.currentTimeMillis());timer=new CountDownTimer(left,200){
        @Override public void onTick(long ms){countdown.setText(String.format(java.util.Locale.getDefault(),"00:%02d",Math.max(0,(ms+999)/1000)));}
        @Override public void onFinish(){countdown.setText("00:00");lockNow();}
    }.start();}
    private void addTime(){int mins;try{mins=Integer.parseInt(extensionInput.getText().toString().trim());}catch(Exception e){mins=0;}if(mins<1||mins>720){extensionInput.setError("Enter 1–720 minutes");return;}
        if(timer!=null)timer.cancel();Intent i=new Intent(this,TimerService.class);i.setAction(TimerService.ACTION_EXTEND);i.putExtra(TimerService.EXTRA_MINUTES,mins);ContextCompat.startForegroundService(this,i);finish();}
    private void lockNow(){if(timer!=null)timer.cancel();Intent i=new Intent(this,TimerService.class);i.setAction(TimerService.ACTION_LOCK_NOW);startService(i);finish();}
    private LinearLayout.LayoutParams match(){return new LinearLayout.LayoutParams(-1,-2);}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    @Override protected void onDestroy(){if(timer!=null)timer.cancel();super.onDestroy();}
}
