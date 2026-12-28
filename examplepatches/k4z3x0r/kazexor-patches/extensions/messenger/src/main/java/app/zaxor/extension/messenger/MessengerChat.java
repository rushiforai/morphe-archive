// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashSet;
import java.util.Set;

/** Chat features: keeping unsent text readable, locking chats, and allowing one read receipt on demand. */
public final class MessengerChat {
    static final String UNSENT = "unsentview";
    static final String LOCKED = "lockedchats";
    static final String LAST_CHAT = "lastchat";
    static final String UNSENT_PREFIX = "Đã thu hồi: ";

    // Columns of the message list result set in 591.1.0.72.94; the patch checks them before injecting.
    private static final int UNSENT_COLUMN = 14;
    private static final int ID_COLUMN = 19;
    private static final int KEEP = 5000;
    private static final long READ_WINDOW_MS = 60_000;
    private static final long UNLOCK_MS = 60_000;

    private static volatile long readUntil;
    private static volatile String unlocked = "";
    private static volatile long unlockedUntil;
    private static volatile Context screen;
    private static boolean prompting;

    private MessengerChat() {}

    // Mark as read

    static void allowRead() { readUntil = SystemClock.elapsedRealtime() + READ_WINDOW_MS; }

    static boolean readAllowed() { return SystemClock.elapsedRealtime() < readUntil; }

    // Unsent messages

    /** Called with the text a message row is about to show. */
    public static String text(Object rows, int row, String text) {
        try {
            if (!MessengerSettings.on(UNSENT)) return text;
            SharedPreferences store = store();
            String id = (String) column(rows, "getString", row, ID_COLUMN);
            if (store == null || id == null) return text;
            if (Boolean.TRUE.equals(column(rows, "getBoolean", row, UNSENT_COLUMN))) {
                String kept = store.getString(id, null);
                return kept == null ? text : UNSENT_PREFIX + kept;
            }
            if (text != null && !text.isEmpty() && !text.equals(store.getString(id, null))) {
                // shortcut: the store is dropped whole when full; keep the newest ones if that ever matters.
                SharedPreferences.Editor edit = store.edit();
                if (store.getAll().size() >= KEEP) edit.clear();
                edit.putString(id, text).apply();
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // A row shape this build does not expect: show what the app would have shown.
        }
        return text;
    }

    /** An unsent message whose text was kept is drawn as an ordinary message. */
    public static boolean unsent(Object rows, int row, boolean unsent) {
        try {
            if (!unsent || !MessengerSettings.on(UNSENT)) return unsent;
            SharedPreferences store = store();
            String id = (String) column(rows, "getString", row, ID_COLUMN);
            return store == null || id == null || !store.contains(id);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return unsent;
        }
    }

    private static SharedPreferences store() {
        Context context = MessengerSettings.context();
        return context == null ? null : context.getSharedPreferences("kzx_messenger_unsent", Context.MODE_PRIVATE);
    }

    private static Object column(Object rows, String getter, int row, int column) throws ReflectiveOperationException {
        for (Class<?> type = rows.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!field.getName().equals("resultSet")) continue;
                field.setAccessible(true);
                Object results = field.get(rows);
                Method method = results.getClass().getMethod(getter, int.class, int.class);
                method.setAccessible(true);
                return method.invoke(results, row, column);
            }
        }
        return null;
    }

    // Chat lock

    static Set<String> locked() {
        Set<String> keys = new LinkedHashSet<>();
        for (String key : MessengerSettings.text(LOCKED).split("\n")) if (!key.isEmpty()) keys.add(key);
        return keys;
    }

    static void lockLast() {
        String last = MessengerSettings.text(LAST_CHAT);
        if (last.isEmpty()) return;
        Set<String> keys = locked();
        keys.add(last);
        MessengerSettings.setText(LOCKED, String.join("\n", keys));
    }

    static void unlockAll() { MessengerSettings.setText(LOCKED, ""); }

    /** The context of the conversation screen being built. */
    public static void screen(Context context) { screen = context; }

    /** Called while a conversation screen is built, with its thread key. */
    public static void opened(Object threadKey) {
        String key = String.valueOf(threadKey);
        MessengerSettings.setText(LAST_CHAT, key);
        if (!needsUnlock(key, SystemClock.elapsedRealtime())) return;
        Context context = screen;
        while (context instanceof ContextWrapper && !(context instanceof Activity)) {
            context = ((ContextWrapper) context).getBaseContext();
        }
        if (!(context instanceof Activity)) return;
        Activity activity = (Activity) context;
        new Handler(Looper.getMainLooper()).post(() -> authenticate(activity, () -> {
            unlocked = key;
            unlockedUntil = SystemClock.elapsedRealtime() + UNLOCK_MS;
        }, () -> activity.moveTaskToBack(true)));
    }

    static boolean needsUnlock(String key, long now) {
        return locked().contains(key) && !(key.equals(unlocked) && now < unlockedUntil);
    }

    /** Covers the screen, asks for the device credential, then runs one of the two actions. */
    static void authenticate(Activity activity, Runnable passed, Runnable refused) {
        if (prompting || activity.isFinishing()) return;
        prompting = true;
        Dialog cover = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        cover.getWindow().setBackgroundDrawable(new ColorDrawable(0xff000000));
        cover.setCancelable(false);
        cover.show();
        BiometricPrompt.Builder prompt = new BiometricPrompt.Builder(activity).setTitle("Đoạn chat đã khoá");
        if (Build.VERSION.SDK_INT >= 29) prompt.setDeviceCredentialAllowed(true);
        else prompt.setNegativeButton("Huỷ", activity.getMainExecutor(), (dialog, which) -> finish(cover, refused));
        prompt.build().authenticate(new CancellationSignal(), activity.getMainExecutor(),
                new BiometricPrompt.AuthenticationCallback() {
                    @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                        finish(cover, passed);
                    }

                    @Override public void onAuthenticationError(int code, CharSequence message) {
                        finish(cover, refused);
                    }
                });
    }

    private static void finish(Dialog cover, Runnable next) {
        if (!prompting) return;
        prompting = false;
        if (cover.isShowing()) cover.dismiss();
        next.run();
    }
}
