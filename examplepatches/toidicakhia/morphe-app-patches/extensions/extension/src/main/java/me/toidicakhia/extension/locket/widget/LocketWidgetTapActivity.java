/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.widget;

import android.app.Activity;
import android.app.ActivityOptions;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Invisible screen between a widget tap and Locket. A second tap reaches it either as a touch or,
 * while the process is still starting, as a second launch from the home screen.
 */
public final class LocketWidgetTapActivity extends Activity {
    private static final long DOUBLE_TAP_MS = 300L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable openLocket = this::openLocket;
    private boolean done;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LocketPreferences.init(this);
        if (state != null) {
            finishQuietly();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!done) {
            handler.removeCallbacks(openLocket);
            handler.postDelayed(openLocket, DOUBLE_TAP_MS);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        String first = getIntent().getStringExtra(LocketWidgetTap.EXTRA_MOMENT);
        if (first != null && first.equals(intent.getStringExtra(LocketWidgetTap.EXTRA_MOMENT))) {
            heart();
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            heart();
        }
        return true;
    }

    private void heart() {
        if (done) {
            return;
        }
        done = true;
        handler.removeCallbacks(openLocket);
        String moment = getIntent().getStringExtra(LocketWidgetTap.EXTRA_MOMENT);
        if (LocketWidgetTap.isMomentUid(moment)) {
            LocketUiKit.toast(getApplicationContext(), LocketStrings.t("locket.widget_heart_sending"));
            LocketWidgetTap.sendHeart(this, moment);
        }
        finishQuietly();
    }

    private void openLocket() {
        if (done) {
            return;
        }
        done = true;
        try {
            PendingIntent open = getIntent().getParcelableExtra(LocketWidgetTap.EXTRA_OPEN);
            Bundle options = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                options = ActivityOptions.makeBasic().setPendingIntentBackgroundActivityStartMode(
                        ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED).toBundle();
            }
            open.send(this, 0, null, null, null, null, options);
        } catch (Throwable error) {
            LocketLogger.w("LocketWidgetTap", "opening Locket directly", error);
            Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (launch != null) {
                startActivity(launch);
            }
        }
        finishQuietly();
    }

    private void finishQuietly() {
        done = true;
        finish();
        overridePendingTransition(0, 0);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(openLocket);
        super.onDestroy();
    }
}
