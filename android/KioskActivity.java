package jk.cordova.plugin.kiosk;

import android.app.ActionBar;
import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import org.apache.cordova.*;
import android.widget.*;
import android.view.Window;
import android.view.View;
import android.view.WindowManager;
import android.view.KeyEvent;
import android.view.ViewGroup.LayoutParams;
import java.lang.Integer;
import java.util.Collections;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;

public class KioskActivity extends CordovaActivity {

    public static volatile boolean running = false;
    public static volatile Set<Integer> allowedKeys = Collections.EMPTY_SET;

    @Override
    protected void onStart() {
        super.onStart();
        System.out.println("KioskActivity started");
        running = true;
    }

    @Override
    protected void onStop() {
        super.onStop();
        System.out.println("KioskActivity stopped");
        running = false;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        super.init();

        if (running) {
            finish(); // prevent more instances of kiosk activity
        }

        loadUrl(launchUrl);

        // https://github.com/apache/cordova-plugin-statusbar/blob/master/src/android/StatusBar.java
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);

        // https://github.com/hkalina/cordova-plugin-kiosk/issues/14
        View decorView = getWindow().getDecorView();
        // Hide the status bar.
        decorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        // Remember that you should never show the action bar if the
        // status bar is hidden, so hide that too if necessary.
        ActionBar actionBar = getActionBar();
        if (actionBar != null) actionBar.hide();

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyLockTask();
    }

    @Override
    protected void onPause() {
            super.onPause();
            // Only hold the foreground in kiosk mode, so that e.g. the dock's
            // desktop mode can take over the screen otherwise.
            if (!isDefaultLauncher()) {
                return;
            }
            ActivityManager activityManager = (ActivityManager) getApplicationContext()
                    .getSystemService(Context.ACTIVITY_SERVICE);
            activityManager.moveTaskToFront(getTaskId(), 0);
    }

    boolean isDefaultLauncher() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_HOME);
        // Without a chosen default, this resolves to the system's chooser.
        ResolveInfo res = getPackageManager().resolveActivity(
                intent, PackageManager.MATCH_DEFAULT_ONLY);
        return res != null && res.activityInfo != null
                && getPackageName().equals(res.activityInfo.packageName);
    }

    // Lock Task Mode
    //
    // When enabled, the activity runs in Android's Lock Task Mode, which
    // blocks the notification shade, quick settings and the recents screen.
    // If a device policy controller (MDM) allowlists this package via
    // DevicePolicyManager.setLockTaskPackages(), the lock engages silently.
    // Otherwise Android falls back to screen pinning, which asks the user for
    // confirmation first.
    //
    // The setting is persisted, so that the lock engages on a cold start
    // before the web content has loaded. Two in-memory flags last until the
    // process ends:
    // - unlockedByUser: set by unlockLockTask(), keeps the lock off so that
    //   a technician can leave the app.
    // - lockTaskRequested: startLockTask() was already called once. Prevents
    //   an endless loop of pinning dialogs if the user declines, because
    //   declining resumes the activity again.

    private static final String PREFS_NAME = "KioskPlugin";
    private static final String PREF_LOCK_TASK = "lockTaskEnabled";

    private static volatile boolean unlockedByUser = false;
    private static volatile boolean lockTaskRequested = false;

    boolean isLockTaskEnabled() {
        return getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(PREF_LOCK_TASK, false);
    }

    boolean isInLockTask() {
        ActivityManager activityManager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        return activityManager.getLockTaskModeState() != ActivityManager.LOCK_TASK_MODE_NONE;
    }

    /** Persist the setting and apply it immediately. Must run on the UI thread. */
    void setLockTaskEnabled(boolean enabled) {
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean(PREF_LOCK_TASK, enabled).apply();
        if (enabled) {
            applyLockTask();
        } else {
            // Turning it on again later in this process asks once more.
            lockTaskRequested = false;
            if (isInLockTask()) {
                stopLockTaskSafely();
            }
        }
    }

    /** Leave the lock until the process ends. Must run on the UI thread. */
    void unlockLockTask() {
        unlockedByUser = true;
        if (isInLockTask()) {
            stopLockTaskSafely();
        }
    }

    private void applyLockTask() {
        if (!isLockTaskEnabled() || unlockedByUser || lockTaskRequested || isInLockTask()) {
            return;
        }
        lockTaskRequested = true;
        try {
            startLockTask();
        } catch (Exception e) {
            System.err.println("KioskActivity: startLockTask failed: " + e.getMessage());
        }
    }

    private void stopLockTaskSafely() {
        try {
            stopLockTask();
        } catch (Exception e) {
            System.err.println("KioskActivity: stopLockTask failed: " + e.getMessage());
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        System.out.println("onKeyDown event: keyCode = " + event.getKeyCode());
        return ! allowedKeys.contains(event.getKeyCode()); // prevent event from being propagated if not allowed
    }

    @Override
    public void finish() {
        System.out.println("Never finish...");
        // super.finish();
    }
}

