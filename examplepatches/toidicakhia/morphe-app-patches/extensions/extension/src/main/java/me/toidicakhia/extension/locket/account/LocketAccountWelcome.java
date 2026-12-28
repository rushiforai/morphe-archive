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
package me.toidicakhia.extension.locket.account;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.util.ArrayList;
import java.util.List;
import kotlin.jvm.functions.Function0;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.extra.LocketExtraEntry;
import me.toidicakhia.extension.locket.ui.LocketUiKit;
import org.json.JSONObject;

/**
 * Locket's signed-out welcome screen. After "add account" it opens the log-in or sign-up flow the
 * user picked, and it offers the way back to a saved account, since the menus need a login.
 */
public final class LocketAccountWelcome {
    private static final String TAG = "LocketAccountWelcome";
    static final String EXTRA_START = "locket_account_start";
    static final String START_LOG_IN = "log_in";
    static final String START_REGISTER = "register";
    private static final long OPEN_DELAY_MS = 500L;
    /** The welcome screen is still being redrawn this long after its button was pressed. */
    private static final long LEAVE_MS = 3000L;

    private static Function0<?> register;
    private static Function0<?> logIn;
    private static boolean scheduled;
    private static boolean offered;
    private static long openedAt;

    private LocketAccountWelcome() {}

    /** Hook: the welcome screen content, on the main thread, each time it is composed. */
    @SuppressWarnings("unused")
    public static void onWelcome(Object config, Object a, Object b, List<?> images, boolean setUpOnly,
            Function0<?> setUp, boolean busy, Function0<?> onRegister, Function0<?> onLogIn) {
        // Without its config the screen still shows a disabled "loading" button.
        if (config == null || setUpOnly || busy) {
            return;
        }
        register = onRegister;
        logIn = onLogIn;
        if (scheduled || offered
                || (openedAt != 0 && SystemClock.uptimeMillis() - openedAt < LEAVE_MS)) {
            return;
        }
        scheduled = true;
        new Handler(Looper.getMainLooper()).postDelayed(LocketAccountWelcome::open, OPEN_DELAY_MS);
    }

    private static void open() {
        scheduled = false;
        Activity activity = LocketExtraEntry.getResumedActivity();
        if (activity == null) {
            return;
        }
        try {
            Intent intent = activity.getIntent();
            String start = intent == null ? null : intent.getStringExtra(EXTRA_START);
            Function0<?> action = pick(start, logIn, register);
            if (action != null) {
                intent.removeExtra(EXTRA_START);
                openedAt = SystemClock.uptimeMillis();
                action.invoke();
                return;
            }
            offered = true;
            LocketAccounts.loadSavedLogins(activity, saved -> offerReturn(activity, saved));
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Welcome screen step failed", error);
        }
    }

    static <T> T pick(String start, T logIn, T register) {
        return START_LOG_IN.equals(start) ? logIn : START_REGISTER.equals(start) ? register : null;
    }

    private static void offerReturn(Activity activity, List<JSONObject> saved) {
        if (saved.isEmpty()) {
            return;
        }
        List<String> labels = new ArrayList<>();
        for (JSONObject entry : saved) {
            labels.add(LocketAccounts.label(entry));
        }
        LocketUiKit.showIfAlive(activity, new AlertDialog.Builder(activity)
                .setTitle(LocketStrings.t("locket.account_return"))
                .setItems(labels.toArray(new String[0]), (dialog, which) ->
                        LocketAccounts.confirmSwitch(activity, saved.get(which).optString("id")))
                .setNegativeButton(LocketStrings.t("locket.account_stay"), null)
                .create());
    }
}
