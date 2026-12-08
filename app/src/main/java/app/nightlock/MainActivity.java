package app.nightlock;

import android.app.*;
import android.app.admin.DevicePolicyManager;
import android.content.*;
import android.os.Build;
import android.os.Bundle;
import android.widget.*;
import androidx.core.content.ContextCompat;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.ViewGroup;

public class MainActivity extends Activity {
    private EditText minutesInput;
    private TextView status;
    private boolean extensionMode;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        extensionMode = getIntent().getBooleanExtra("open_extension", false);
        buildUi();
        requestNotificationPermission();
        if (extensionMode) requestExtensionWindow();
    }

    private void buildUi() {
        int pad = dp(24);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(0xFFF7F5FA);

        TextView title = new TextView(this);
        title.setText("☾  NightLock");
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(0xFF20202A);
        root.addView(title, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText(extensionMode ? "Add time before your screen locks" :
            "A simple sleep timer for your phone's display");
        subtitle.setTextSize(15);
        subtitle.setTextColor(0xFF666675);
        subtitle.setPadding(0, dp(8), 0, dp(24));
        root.addView(subtitle, matchWrap());

        TextView label = new TextView(this);
        label.setText(extensionMode ? "Extension duration (minutes)" : "Timer duration (minutes)");
        label.setTextSize(16);
        label.setTextColor(0xFF30303A);
        root.addView(label, matchWrap());

        minutesInput = new EditText(this);
        minutesInput.setSingleLine(true);
        minutesInput.setInputType(2);
        minutesInput.setText(extensionMode ? "10" : "30");
        minutesInput.setTextSize(28);
        minutesInput.setGravity(Gravity.CENTER);
        minutesInput.setHint("e.g. 30");
        LinearLayout.LayoutParams inputParams = matchWrap();
        inputParams.topMargin = dp(8);
        inputParams.bottomMargin = dp(16);
        root.addView(minutesInput, inputParams);

        if (!extensionMode) {
            LinearLayout presets = new LinearLayout(this);
            presets.setOrientation(LinearLayout.HORIZONTAL);
            for (int n : new int[]{15, 30, 45, 60}) {
                Button b = new Button(this);
                b.setText(n + "m");
                b.setOnClickListener(v -> minutesInput.setText(String.valueOf(n)));
                presets.addView(b, new LinearLayout.LayoutParams(0, dp(52), 1));
            }
            root.addView(presets, matchWrap());
        }

        Button primary = new Button(this);
        primary.setText(extensionMode ? "Add time" : "Start sleep timer");
        primary.setAllCaps(false);
        primary.setOnClickListener(v -> submitTimer());
        LinearLayout.LayoutParams bp = matchWrap();
        bp.topMargin = dp(20);
        root.addView(primary, bp);

        Button admin = new Button(this);
        admin.setText("Enable screen-lock permission");
        admin.setAllCaps(false);
        admin.setOnClickListener(v -> requestAdmin());
        LinearLayout.LayoutParams ap = matchWrap();
        ap.topMargin = dp(12);
        root.addView(admin, ap);

        status = new TextView(this);
        status.setText("A 10-second notification warning appears before locking.");
        status.setTextColor(0xFF666675);
        status.setTextSize(13);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, dp(24), 0, 0);
        root.addView(status, matchWrap());

        setContentView(root);
    }

    private void submitTimer() {
        String raw = minutesInput.getText().toString().trim();
        int minutes;
        try { minutes = Integer.parseInt(raw); }
        catch (Exception e) { minutes = 0; }
        if (minutes < 1 || minutes > 720) {
            minutesInput.setError("Enter 1–720 minutes");
            return;
        }
        DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE);
        ComponentName admin = new ComponentName(this, NightLockAdminReceiver.class);
        if (!dpm.isAdminActive(admin)) {
            status.setText("Please enable screen-lock permission first.");
            requestAdmin();
            return;
        }
        Intent i = new Intent(this, TimerService.class);
        i.setAction(extensionMode ? TimerService.ACTION_EXTEND : TimerService.ACTION_START);
        i.putExtra(TimerService.EXTRA_MINUTES, minutes);
        ContextCompat.startForegroundService(this, i);
        status.setText(extensionMode ? "Timer extended." : "Timer started. You can use other apps.");
        finish();
    }

    private void requestAdmin() {
        Intent i = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
        i.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN,
            new ComponentName(this, NightLockAdminReceiver.class));
        i.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
            "NightLock needs permission to lock the screen when your sleep timer expires.");
        startActivity(i);
    }

    private void requestExtensionWindow() {
        Intent i = new Intent(this, TimerService.class);
        i.setAction(TimerService.ACTION_REQUEST_EXTENSION);
        ContextCompat.startForegroundService(this, i);
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 9);
        }
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT);
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
}
