/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.moovit;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Method;

import app.fakh.extension.shared.AppMetaData;

/**
 * Checks an API key with the Maps SDK, which has nothing to ask over the web: it draws a map nobody sees and waits for
 * what the SDK logs. The SDK reads the key once per process, so this screen runs in its own, started for each check.
 */
public final class KeyCheckActivity extends Activity {
    static final String KEY = "key";
    /** The result extra that tells whether the Maps SDK takes the key. */
    static final String WORKS = "works";
    private static final String PROCESS = ":maps_check";

    /** Whether this process is only there for the check, so the app itself must not start in it. */
    static boolean running() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && Application.getProcessName().endsWith(PROCESS);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(0, 0);
        setResult(RESULT_CANCELED);
        Thread watch = new Thread(this::watch, "FakhMaps");
        watch.setDaemon(true);
        watch.start();
        try {
            AppMetaData.set(getApplicationContext(), "com.google.android.geo.API_KEY", getIntent().getStringExtra(KEY));
            View map = (View) Class.forName("com.moovit.map.google.GoogleMapView").getConstructor(Context.class).newInstance(this);
            FrameLayout frame = new FrameLayout(this);
            frame.addView(map, 1, 1);
            setContentView(frame);
            created(map.getClass().getSuperclass()).invoke(map, new Object[]{null});
        } catch (ReflectiveOperationException | PackageManager.NameNotFoundException e) {
            Log.w("FakhMaps", "Could not open a map to check the API key", e);
            finish();
            return;
        }
        // The SDK says nothing about a key that works. A refusal comes within a second or so.
        getWindow().getDecorView().postDelayed(() -> answer(true), 5000);
    }

    private void answer(boolean works) {
        if (isFinishing()) return;
        setResult(RESULT_OK, new Intent().putExtra(WORKS, works));
        finish();
    }

    /** Waits for the SDK to refuse the key, which it reports only in this process's log. */
    private void watch() {
        try {
            // A filter for the SDK's tag alone is not possible: logcat splits it at the spaces.
            Process log = new ProcessBuilder("logcat", "--pid=" + android.os.Process.myPid(), "-v", "tag", "*:E").redirectErrorStream(true).start();
            try (BufferedReader lines = new BufferedReader(new InputStreamReader(log.getInputStream()))) {
                for (String line = lines.readLine(); line != null; line = lines.readLine()) {
                    if (!line.startsWith("E/Google ") || !line.contains(": Authorization failure")) continue;
                    runOnUiThread(() -> answer(false));
                    return;
                }
            } finally {
                log.destroy();
            }
        } catch (IOException e) {
            Log.w("FakhMaps", "Could not read the answer to the API key", e);
            runOnUiThread(this::finish);
        }
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }

    /** MapView.onCreate, the only method of the renamed class that takes a Bundle. */
    private static Method created(Class<?> mapView) throws NoSuchMethodException {
        for (Method method : mapView.getDeclaredMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length == 1 && parameters[0] == Bundle.class) return method;
        }
        throw new NoSuchMethodException("MapView.onCreate");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isFinishing()) System.exit(0);
    }
}
