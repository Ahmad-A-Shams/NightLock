package app.nightlock;

import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.ViewGroup;
import android.util.TypedValue;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {
    private TextView status;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 9);
    }
    @Override protected void onResume() {
        super.onResume();
        if (status != null) status.setText(isLockServiceEnabled()
            ? "Ready. Fingerprint unlocking is supported with the new screen-lock method."
            : "Enable NightLock's Accessibility Service before starting a timer.");
    }
    private boolean isLockServiceEnabled() {
        String enabled = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (enabled == null) return false;
        String expected = new ComponentName(this, ScreenLockAccessibilityService.class).flattenToString();
        for (String item : enabled.split(":")) if (expected.equalsIgnoreCase(item)) return true;
        return false;
    }
    private void openAccessibilitySettings() {
        try { startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); }
        catch (Exception e) { status.setText("Open Android Settings > Accessibility and enable NightLock."); }
    }
    private void buildUi() {
        int pad=dp(24), primaryText=themeColor(android.R.attr.textColorPrimary,0xFF20202A), secondaryText=themeColor(android.R.attr.textColorSecondary,0xFF666675);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(pad,pad,pad,pad); root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(themeColor(android.R.attr.colorBackground,0xFFF7F5FA));
        TextView title=new TextView(this); title.setText("☾  NightLock"); title.setTextSize(30); title.setTypeface(null,1); title.setTextColor(primaryText); root.addView(title,matchWrap());
        TextView subtitle=new TextView(this); subtitle.setText("A simple sleep timer for your phone's display"); subtitle.setTextSize(15); subtitle.setTextColor(secondaryText); subtitle.setPadding(0,dp(8),0,dp(24)); root.addView(subtitle,matchWrap());
        TextView label=new TextView(this); label.setText("Timer duration (minutes)"); label.setTextSize(16); label.setTextColor(primaryText); root.addView(label,matchWrap());
        android.widget.EditText input=new android.widget.EditText(this); input.setSingleLine(true); input.setInputType(2); input.setText("30"); input.setTextSize(28); input.setGravity(Gravity.CENTER); input.setHint("1–720");
        LinearLayout.LayoutParams ip=matchWrap(); ip.topMargin=dp(8); ip.bottomMargin=dp(16); root.addView(input,ip);
        LinearLayout presets=new LinearLayout(this); presets.setOrientation(0);
        for(int n:new int[]{15,30,45,60}) { Button b=new Button(this); b.setText(n+"m"); b.setOnClickListener(v->input.setText(String.valueOf(n))); presets.addView(b,new LinearLayout.LayoutParams(0,dp(52),1)); }
        root.addView(presets,matchWrap());
        Button start=new Button(this); start.setText("Start sleep timer"); start.setAllCaps(false); start.setOnClickListener(v->{
            int minutes; try{minutes=Integer.parseInt(input.getText().toString().trim());}catch(Exception e){minutes=0;}
            if(minutes<1||minutes>720){input.setError("Enter 1–720 minutes");return;}
            if(!isLockServiceEnabled()){status.setText("Enable NightLock's Accessibility Service, then return here.");openAccessibilitySettings();return;}
            Intent i=new Intent(this,TimerService.class); i.setAction(TimerService.ACTION_START); i.putExtra(TimerService.EXTRA_MINUTES,minutes);
            ContextCompat.startForegroundService(this,i); status.setText("Timer started. You can use other apps."); finish();
        });
        LinearLayout.LayoutParams bp=matchWrap(); bp.topMargin=dp(20); root.addView(start,bp);
        Button accessibility=new Button(this); accessibility.setText("Enable screen-lock service"); accessibility.setAllCaps(false); accessibility.setOnClickListener(v->openAccessibilitySettings());
        LinearLayout.LayoutParams ap=matchWrap(); ap.topMargin=dp(12); root.addView(accessibility,ap);
        if(Build.VERSION.SDK_INT>=34){Button full=new Button(this); full.setText("Allow full-screen warning"); full.setAllCaps(false); full.setOnClickListener(v->{
            Intent s=new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT); s.setData(android.net.Uri.parse("package:"+getPackageName()));
            try{startActivity(s);}catch(Exception e){status.setText("Enable full-screen notifications for NightLock in Android settings.");}
        }); LinearLayout.LayoutParams fp=matchWrap(); fp.topMargin=dp(8); root.addView(full,fp);}
        status=new TextView(this); status.setText("A 30-second warning appears before the screen locks."); status.setTextColor(secondaryText); status.setTextSize(13); status.setGravity(Gravity.CENTER); status.setPadding(0,dp(24),0,0); root.addView(status,matchWrap());
        setContentView(root);
    }
    private int themeColor(int a,int fallback){TypedValue v=new TypedValue();return getTheme().resolveAttribute(a,v,true)?v.data:fallback;}
    private LinearLayout.LayoutParams matchWrap(){return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
}