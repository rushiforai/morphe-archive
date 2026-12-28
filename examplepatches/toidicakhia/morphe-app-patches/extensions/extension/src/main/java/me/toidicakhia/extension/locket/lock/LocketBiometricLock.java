/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
// Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
// Handles biometric lock for Locket.

package me.toidicakhia.extension.locket.lock;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.graphics.Insets;
import android.graphics.drawable.ColorDrawable;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.SystemClock;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyPermanentlyInvalidatedException;
import android.security.keystore.KeyProperties;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

public final class LocketBiometricLock {

    private static final Object HINT_TAG = new Object();
    private static final String KEY_ALIAS = "LocketBiometricLockKey";
    private static final byte[] UNLOCK_PROOF_PLAINTEXT = "LocketBiometricLock.unlock".getBytes(StandardCharsets.UTF_8);
    private static final int ERROR_NO_BIOMETRICS = 11;
    private static final int ERROR_HW_NOT_PRESENT = 12;
    private static final int ERROR_NO_DEVICE_CREDENTIAL = 14;
    private static final long UNEXPECTED_DISMISS_WINDOW_MS = 2_000L;
    private static final int MAX_RAPID_UNEXPECTED_DISMISS_RESHOWS = 3;
    private static final LockState lockState = new LockState();
    private static boolean callbacksRegistered;
    private static volatile WeakReference<Object> lockedActivity;
    private static volatile Runnable activePromptCancel;
    private static volatile WeakReference<Dialog> activeLockDialog;
    private static volatile WeakReference<Activity> lockDialogOwnerRef;
    private static volatile WeakReference<Activity> secureFlagOwnerRef;
    private static volatile boolean secureFlagAddedByLock;
    private static long lastUnexpectedDismissAtMs;
    private static int rapidUnexpectedDismissCount;
    private static final List<SavedAccessibilityState> shieldedViews = new ArrayList<>();

    private LocketBiometricLock() {}

    public static boolean isLocked() {
        return lockState.isLocked();
    }

    static final class SavedAccessibilityState {
        final WeakReference<View> viewRef;
        final int previousImportance;

        SavedAccessibilityState(View view, int previousImportance) {
            this.viewRef = new WeakReference<>(view);
            this.previousImportance = previousImportance;
        }
    }

    static final class LockState {
        private final List<WeakReference<Object>> startedActivities = new ArrayList<>();
        private int anonymousStartedCount;
        private boolean unlocked;
        private boolean locked;
        private long lastBackgroundAtMs;

        synchronized void onActivityStarted() {
            anonymousStartedCount++;
        }

        synchronized void onActivityStopped(long nowElapsedMs) {
            if (anonymousStartedCount > 0) {
                anonymousStartedCount--;
            }
            recordBackgroundIfEmpty(nowElapsedMs);
        }

        synchronized void onActivityStarted(Object activity) {
            if (activity == null) {
                return;
            }
            pruneAndCheckPresent(activity, true);
        }

        synchronized void onActivityStopped(Object activity, long nowElapsedMs) {
            if (activity != null) {
                removeActivity(activity);
            }
            recordBackgroundIfEmpty(nowElapsedMs);
        }

        synchronized void onActivityDestroyed(Object activity) {
            if (activity != null) {
                removeActivity(activity);
            }
        }

        synchronized boolean isActivityStarted(Object activity) {
            if (activity == null) {
                return false;
            }
            Iterator<WeakReference<Object>> it = startedActivities.iterator();
            while (it.hasNext()) {
                Object existing = it.next().get();
                if (existing == null) {
                    it.remove();
                } else if (existing == activity) {
                    return true;
                }
            }
            return false;
        }

        private void pruneAndCheckPresent(Object activity, boolean addIfMissing) {
            boolean found = false;
            Iterator<WeakReference<Object>> it = startedActivities.iterator();
            while (it.hasNext()) {
                Object existing = it.next().get();
                if (existing == null) {
                    it.remove();
                } else if (existing == activity) {
                    found = true;
                }
            }
            if (addIfMissing && !found) {
                startedActivities.add(new WeakReference<>(activity));
            }
        }

        private void removeActivity(Object activity) {
            Iterator<WeakReference<Object>> it = startedActivities.iterator();
            while (it.hasNext()) {
                Object existing = it.next().get();
                if (existing == null || existing == activity) {
                    it.remove();
                }
            }
        }

        private void recordBackgroundIfEmpty(long nowElapsedMs) {
            Iterator<WeakReference<Object>> it = startedActivities.iterator();
            while (it.hasNext()) {
                if (it.next().get() == null) {
                    it.remove();
                }
            }
            if (startedActivities.isEmpty() && anonymousStartedCount == 0 && unlocked && !locked) {
                lastBackgroundAtMs = nowElapsedMs;
            }
        }

        synchronized void onLockShown() {
            locked = true;
        }

        synchronized void onLockAborted() {
            locked = false;
        }

        synchronized void onUnlocked(long nowElapsedMs) {
            unlocked = true;
            locked = false;
            lastBackgroundAtMs = 0L;
        }

        synchronized boolean isLocked() {
            return locked;
        }

        synchronized boolean shouldLockOnResume(long nowElapsedMs, long timeoutMs) {
            if (locked || !unlocked) {
                return true;
            }
            if (lastBackgroundAtMs != 0L && nowElapsedMs - lastBackgroundAtMs > timeoutMs) {
                return true;
            }
            lastBackgroundAtMs = 0L;
            return false;
        }
    }

    static boolean shouldDisableLockOnError(int errorCode, int sdkInt) {
        if (errorCode == ERROR_HW_NOT_PRESENT) {
            return true;
        }
        if (sdkInt >= 30) {
            return errorCode == ERROR_NO_DEVICE_CREDENTIAL;
        }
        return errorCode == ERROR_NO_BIOMETRICS;
    }

    static boolean shouldConsumeLockKey(int keyCode) {
        return keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_ESCAPE;
    }

    /**
     * Pure-JVM helper determining whether a decor child should be hidden from accessibility
     * while the lock screen is active.
     */
    static boolean shouldShieldChild(int currentImportance) {
        return currentImportance != View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS;
    }

    static boolean isLockDialogShowingFor(Object dialogOwner, boolean dialogShowing, Object targetActivity) {
        return dialogShowing && dialogOwner != null && dialogOwner == targetActivity;
    }

    static boolean shouldCleanupDialogOnDestroy(Object dialogOwner, Object destroyedActivity) {
        return destroyedActivity != null && dialogOwner == destroyedActivity;
    }

    static boolean shouldClearLockedActivityOnDestroy(Object currentLockedActivity, Object destroyedActivity) {
        return destroyedActivity != null && currentLockedActivity == destroyedActivity;
    }

    static boolean shouldHandleUnexpectedDismiss(Object activeDialog, Object dismissedDialog) {
        return dismissedDialog != null && activeDialog == dismissedDialog;
    }

    static boolean shouldKeepShieldOnUnexpectedDismiss(boolean isLocked, boolean lockActive,
            boolean ownerAlive, boolean ownerChangingConfigs) {
        return isLocked && lockActive && ownerAlive && !ownerChangingConfigs;
    }

    static boolean shouldReshowOnUnexpectedDismiss(boolean isLocked, boolean lockActive,
            boolean ownerAlive, boolean ownerChangingConfigs, boolean ownerStarted) {
        return shouldKeepShieldOnUnexpectedDismiss(isLocked, lockActive, ownerAlive, ownerChangingConfigs)
                && ownerStarted;
    }

    private static synchronized boolean allowRapidUnexpectedDismissReshow(long nowElapsedMs) {
        if (lastUnexpectedDismissAtMs == 0L
                || nowElapsedMs - lastUnexpectedDismissAtMs > UNEXPECTED_DISMISS_WINDOW_MS) {
            rapidUnexpectedDismissCount = 0;
        }
        lastUnexpectedDismissAtMs = nowElapsedMs;
        rapidUnexpectedDismissCount++;
        return rapidUnexpectedDismissCount <= MAX_RAPID_UNEXPECTED_DISMISS_RESHOWS;
    }

    private static synchronized void resetUnexpectedDismissBudget() {
        lastUnexpectedDismissAtMs = 0L;
        rapidUnexpectedDismissCount = 0;
    }

    static boolean shouldAddSecureFlag(int currentWindowFlags) {
        return (currentWindowFlags & WindowManager.LayoutParams.FLAG_SECURE) == 0;
    }

    static boolean shouldClearSecureFlag(boolean addedByLock) {
        return addedByLock;
    }

    /** Requires Android 9 (API 28+); device credential fallback requires Android 11 (API 30+). */
    public static void apply(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 28) {
            return;
        }
        synchronized (LocketBiometricLock.class) {
            if (!callbacksRegistered) {
                Application application = activity.getApplication();
                if (application != null) {
                    callbacksRegistered = true;
                    lockState.onActivityStarted(activity);
                    application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                        @Override
                        public void onActivityResumed(Activity resumed) {
                            lockState.onActivityStarted(resumed);
                            lockIfTimedOut(resumed);
                        }

                        @Override
                        public void onActivityCreated(Activity a, Bundle b) {}

                        @Override
                        public void onActivityStarted(Activity a) {
                            lockState.onActivityStarted(a);
                        }

                        @Override
                        public void onActivityPaused(Activity a) {
                            handleActivityPaused(a);
                        }

                        @Override
                        public void onActivityStopped(Activity a) {
                            lockState.onActivityStopped(a, SystemClock.elapsedRealtime());
                        }

                        @Override
                        public void onActivitySaveInstanceState(Activity a, Bundle b) {}

                        @Override
                        public void onActivityDestroyed(Activity a) {
                            if (a == null) {
                                return;
                            }
                            Activity dialogOwner = lockDialogOwnerRef != null ? lockDialogOwnerRef.get() : null;
                            Activity secureOwner = secureFlagOwnerRef != null ? secureFlagOwnerRef.get() : null;
                            if (shouldCleanupDialogOnDestroy(dialogOwner, a)
                                    || shouldCleanupDialogOnDestroy(secureOwner, a)) {
                                clearActiveLockWindow();
                            }
                            handleActivityDestroyed(a);
                        }
                    });
                }
            }
        }
        lockState.onActivityStarted(activity);
        lockIfTimedOut(activity);
    }

    static boolean shouldClearLockWindowOnResume(boolean lockActive, boolean shouldLock) {
        return !lockActive || !shouldLock;
    }

    private static void lockIfTimedOut(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity)) {
            return;
        }
        boolean lockActive = LocketSettings.BIOMETRIC_LOCK.isActive();
        boolean shouldLock = lockActive
                && lockState.shouldLockOnResume(SystemClock.elapsedRealtime(),
                        Math.max(0, LocketSettings.BIOMETRIC_TIMEOUT.get()) * 1000L);
        if (shouldClearLockWindowOnResume(lockActive, shouldLock)) {
            if (!lockActive) {
                cancelActivePrompt();
                lockState.onLockAborted();
            }
            lockedActivity = null;
            clearActiveLockWindow();
            return;
        }
        if (isLockDialogShowingFor(activity)) {
            return;
        }
        showLock(activity);
    }

    private static boolean isLockDialogShowing() {
        Dialog dlg = activeLockDialog != null ? activeLockDialog.get() : null;
        return dlg != null && dlg.isShowing();
    }

    private static boolean isLockDialogShowingFor(Activity activity) {
        Activity owner = lockDialogOwnerRef != null ? lockDialogOwnerRef.get() : null;
        return isLockDialogShowingFor(owner, isLockDialogShowing(), activity);
    }

    private static void dismissLockDialogOnly() {
        Dialog dlg = activeLockDialog != null ? activeLockDialog.get() : null;
        activeLockDialog = null;
        lockDialogOwnerRef = null;
        if (dlg != null) {
            try {
                if (dlg.isShowing()) {
                    dlg.dismiss();
                }
            } catch (RuntimeException ignored) {
            }
        }
    }

    private static void clearActiveLockWindow() {
        dismissLockDialogOnly();
        restoreAccessibilityShield();
        restoreSecureFlag();
    }

    private static void applySecureFlag(Activity activity) {
        restoreSecureFlag();
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        Window window = activity.getWindow();
        WindowManager.LayoutParams attrs = window.getAttributes();
        int currentFlags = attrs != null ? attrs.flags : 0;
        boolean needAdd = shouldAddSecureFlag(currentFlags);
        secureFlagOwnerRef = new WeakReference<>(activity);
        secureFlagAddedByLock = needAdd;
        if (needAdd) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    private static void restoreSecureFlag() {
        Activity owner = secureFlagOwnerRef != null ? secureFlagOwnerRef.get() : null;
        boolean added = secureFlagAddedByLock;
        secureFlagOwnerRef = null;
        secureFlagAddedByLock = false;
        if (shouldClearSecureFlag(added) && owner != null && owner.getWindow() != null) {
            try {
                owner.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            } catch (RuntimeException ignored) {
            }
        }
    }

    private static void applyAccessibilityShield(Activity activity) {
        restoreAccessibilityShield();
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) {
            return;
        }
        ViewGroup decor = (ViewGroup) decorView;
        for (int i = 0; i < decor.getChildCount(); i++) {
            View child = decor.getChildAt(i);
            if (child == null) {
                continue;
            }
            int prev = child.getImportantForAccessibility();
            if (shouldShieldChild(prev)) {
                shieldedViews.add(new SavedAccessibilityState(child, prev));
                child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            }
        }
    }

    private static void restoreAccessibilityShield() {
        for (SavedAccessibilityState saved : shieldedViews) {
            View child = saved.viewRef.get();
            if (child != null) {
                child.setImportantForAccessibility(saved.previousImportance);
            }
        }
        shieldedViews.clear();
    }

    private static void showLock(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity) || activity.getWindow() == null) {
            return;
        }
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) {
            return;
        }
        ViewGroup decor = (ViewGroup) decorView;
        lockedActivity = new WeakReference<>(activity);
        lockState.onLockShown();
        boolean posted = decor.post(() -> {
            if (!LocketSettings.BIOMETRIC_LOCK.isActive()) {
                lockState.onLockAborted();
                clearLockedActivityIfMatches(activity);
                return;
            }
            if (!LocketUiKit.isActivityAlive(activity) || !lockState.isLocked()) {
                // Keep lockState.locked = true if activity is recreating (e.g. rotation).
                return;
            }
            Object currentTarget = lockedActivity != null ? lockedActivity.get() : null;
            if (currentTarget != null && currentTarget != activity) {
                return;
            }
            if (isLockDialogShowingFor(activity)) {
                return;
            }
            clearActiveLockWindow();
            applySecureFlag(activity);
            applyAccessibilityShield(activity);

            Dialog lockDialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
            lockDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            lockDialog.setCancelable(false);
            lockDialog.setCanceledOnTouchOutside(false);
            lockDialog.setOnKeyListener((d, keyCode, event) -> {
                if (shouldConsumeLockKey(keyCode)) {
                    if (keyCode == KeyEvent.KEYCODE_BACK
                            && event != null
                            && event.getAction() == KeyEvent.ACTION_UP
                            && LocketUiKit.isActivityAlive(activity)) {
                        try {
                            activity.moveTaskToBack(true);
                        } catch (RuntimeException ignored) {
                        }
                    }
                    return true;
                }
                return false;
            });
            lockDialog.setOnDismissListener(dismissed -> {
                Dialog current = activeLockDialog != null ? activeLockDialog.get() : null;
                if (shouldHandleUnexpectedDismiss(current, dismissed)) {
                    Activity owner = lockDialogOwnerRef != null ? lockDialogOwnerRef.get() : null;
                    activeLockDialog = null;
                    lockDialogOwnerRef = null;
                    boolean locked = lockState.isLocked();
                    boolean lockActive = LocketSettings.BIOMETRIC_LOCK.isActive();
                    boolean ownerAlive = LocketUiKit.isActivityAlive(owner);
                    boolean ownerChangingConfigs = owner != null && owner.isChangingConfigurations();
                    if (shouldKeepShieldOnUnexpectedDismiss(locked, lockActive, ownerAlive, ownerChangingConfigs)) {
                        boolean ownerStarted = lockState.isActivityStarted(owner);
                        if (shouldReshowOnUnexpectedDismiss(locked, lockActive, ownerAlive,
                                ownerChangingConfigs, ownerStarted)
                                && allowRapidUnexpectedDismissReshow(SystemClock.elapsedRealtime())) {
                            showLock(owner);
                        }
                    } else {
                        resetUnexpectedDismissBudget();
                        restoreAccessibilityShield();
                        restoreSecureFlag();
                    }
                }
            });

            int basePadH = LocketUiKit.dp(activity, 32);
            int basePadV = LocketUiKit.dp(activity, 24);
            LinearLayout column = new LinearLayout(activity);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setGravity(Gravity.CENTER);
            column.setBackgroundColor(LocketUiKit.COLOR_BG);
            column.setClickable(true);
            column.setFocusable(true);
            column.setFocusableInTouchMode(true);
            column.setPaddingRelative(basePadH, basePadV, basePadH, basePadV);

            TextView title = new TextView(activity);
            title.setText(LocketStrings.t("locket.locket_is_locked"));
            title.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
            title.setTypeface(LocketFonts.brandBold(activity));
            title.setGravity(Gravity.CENTER);
            LocketUiKit.setHeadingRole(title);
            column.addView(title);

            TextView hint = new TextView(activity);
            hint.setTag(HINT_TAG);
            hint.setText(
                    Build.VERSION.SDK_INT >= 30
                            ? LocketStrings.t("locket.unlock_with_fingerprint_face_or_your_device_pin")
                            : LocketStrings.t("locket.unlock_with_fingerprint_or_face"));
            hint.setTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
            hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            hint.setTypeface(LocketFonts.brandRegular(activity));
            hint.setGravity(Gravity.CENTER);
            hint.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            hintLp.topMargin = LocketUiKit.dp(activity, 8);
            column.addView(hint, hintLp);

            TextView unlockBtn = LocketUiKit.buildModalButton(activity, LocketStrings.t("locket.unlock"),
                    LocketUiKit.BUTTON_PRIMARY, () -> prompt(activity));
            unlockBtn.setContentDescription(LocketStrings.t("locket.unlock_locket"));
            LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            buttonParams.topMargin = LocketUiKit.dp(activity, 24);
            column.addView(unlockBtn, buttonParams);

            lockDialog.setContentView(
                    column,
                    new ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            Window dialogWindow = lockDialog.getWindow();
            if (dialogWindow != null) {
                dialogWindow.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                dialogWindow.setBackgroundDrawable(new ColorDrawable(LocketUiKit.COLOR_BG));
                dialogWindow.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                applyLockWindowInsets(dialogWindow, column, basePadH, basePadV);
            }

            if (LocketUiKit.showIfAlive(activity, lockDialog)) {
                activeLockDialog = new WeakReference<>(lockDialog);
                lockDialogOwnerRef = new WeakReference<>(activity);
                column.requestFocus();
                LocketLogger.d("LocketBiometricLock", "Lock screen shown");
                prompt(activity);
            } else {
                restoreAccessibilityShield();
                restoreSecureFlag();
                if (LocketUiKit.isActivityAlive(activity)) {
                    lockState.onLockAborted();
                    clearLockedActivityIfMatches(activity);
                }
            }
        });
        if (!posted) {
            lockState.onLockAborted();
            clearLockedActivityIfMatches(activity);
        }
    }

    static void handleActivityPaused(Object activity) {
        // Intentionally do NOT cancel the active prompt here: launching the system
        // DEVICE_CREDENTIAL (PIN/pattern) screen or OEM biometric dialog pauses the
        // host Activity while authentication is in progress.
    }

    static void handleActivityDestroyed(Object activity) {
        lockState.onActivityDestroyed(activity);
        Object currentLocked = lockedActivity != null ? lockedActivity.get() : null;
        if (shouldClearLockedActivityOnDestroy(currentLocked, activity)) {
            cancelActivePrompt();
            lockedActivity = null;
        }
    }

    private static void clearLockedActivityIfMatches(Object activity) {
        WeakReference<Object> ref = lockedActivity;
        if (ref != null && ref.get() == activity) {
            lockedActivity = null;
        }
    }

    static void setActiveLockForTest(Object activity, Runnable cancelAction) {
        lockedActivity = activity == null ? null : new WeakReference<>(activity);
        activePromptCancel = cancelAction;
    }

    static void resetActiveLockForTest() {
        lockedActivity = null;
        activePromptCancel = null;
    }

    private static void cancelActivePrompt() {
        Runnable cancel = activePromptCancel;
        activePromptCancel = null;
        if (cancel != null) {
            try {
                cancel.run();
            } catch (RuntimeException ignored) {
            }
        }
    }

    private static void applyLockWindowInsets(Window window, View container, int basePadH, int basePadV) {
        if (window == null || container == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            ModernLockInsets.apply(window, container, basePadH, basePadV);
        } else {
            applyLegacyLockInsets(container, basePadH, basePadV);
        }
    }

    @SuppressWarnings("deprecation")
    private static void applyLegacyLockInsets(View container, int basePadH, int basePadV) {
        container.setOnApplyWindowInsetsListener((view, insets) -> {
            if (insets == null) {
                return null;
            }
            view.setPadding(basePadH + insets.getSystemWindowInsetLeft(), basePadV + insets.getSystemWindowInsetTop(),
                    basePadH + insets.getSystemWindowInsetRight(), basePadV + insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        container.requestApplyInsets();
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class ModernLockInsets {
        private ModernLockInsets() {}

        static void apply(Window window, View container, int basePadH, int basePadV) {
            window.setDecorFitsSystemWindows(false);
            final int types = WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout();
            container.setOnApplyWindowInsetsListener((view, insets) -> {
                Insets bars = insets.getInsets(types);
                view.setPadding(basePadH + bars.left, basePadV + bars.top,
                        basePadH + bars.right, basePadV + bars.bottom);
                return WindowInsets.CONSUMED;
            });
            container.requestApplyInsets();
        }
    }

    private static void updateHint(Activity activity, String message) {
        if (!LocketUiKit.isActivityAlive(activity)) {
            return;
        }
        activity.runOnUiThread(() -> {
            if (!LocketUiKit.isActivityAlive(activity)) {
                return;
            }
            Dialog dlg = activeLockDialog != null ? activeLockDialog.get() : null;
            if (dlg != null && dlg.isShowing() && dlg.getWindow() != null) {
                View decor = dlg.getWindow().getDecorView();
                View hintView = decor != null ? decor.findViewWithTag(HINT_TAG) : null;
                if (hintView instanceof TextView) {
                    ((TextView) hintView).setText(message);
                }
            }
        });
    }

    private static void unlock(Activity activity) {
        cancelActivePrompt();
        resetUnexpectedDismissBudget();
        lockState.onUnlocked(SystemClock.elapsedRealtime());
        lockedActivity = null;
        clearActiveLockWindow();
        LocketLogger.d("LocketBiometricLock", "Unlocked");
    }

    private static void prompt(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 28 || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        cancelActivePrompt();
        BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                .setTitle(LocketStrings.t("locket.unlock_locket"))
                .setSubtitle(
                        Build.VERSION.SDK_INT >= 30
                                ? LocketStrings.t("locket.use_fingerprint_face_or_device_pin")
                                : LocketStrings.t("locket.use_fingerprint_or_face"));
        boolean hasStrongBiometric = true;
        if (Build.VERSION.SDK_INT >= 30) {
            BiometricManager biometricManager = activity.getSystemService(BiometricManager.class);
            if (biometricManager != null) {
                int canAuth = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG
                        | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
                if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
                    if (canAuth == BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE
                            || canAuth == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED) {
                        LocketLogger.w(
                                "LocketBiometricLock",
                                "No strong biometric or device credential available (status " + canAuth
                                        + "); disabling biometric lock");
                        LocketSettings.BIOMETRIC_LOCK.set(activity, false);
                        activity.runOnUiThread(() -> unlock(activity));
                    } else {
                        LocketLogger.w(
                                "LocketBiometricLock",
                                "Authenticator temporarily unavailable (status " + canAuth
                                        + "); keeping lock screen active");
                        updateHint(activity, LocketStrings.t(
                                "locket.authentication_temporarily_unavailable_tap_unlock_to_retry"));
                    }
                    return;
                }
                hasStrongBiometric = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                        == BiometricManager.BIOMETRIC_SUCCESS;
            } else {
                hasStrongBiometric = false;
            }
            int allowedAuthenticators = hasStrongBiometric
                    ? (BiometricManager.Authenticators.BIOMETRIC_STRONG
                            | BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                    : BiometricManager.Authenticators.DEVICE_CREDENTIAL;
            builder.setAllowedAuthenticators(allowedAuthenticators);
        } else {
            builder.setNegativeButton(LocketStrings.t("locket.cancel"), activity.getMainExecutor(),
                    (executor, click) -> {});
        }

        if (Build.VERSION.SDK_INT >= 30 && !hasStrongBiometric) {
            try {
                CancellationSignal signal = new CancellationSignal();
                activePromptCancel = signal::cancel;
                builder.build().authenticate(signal, activity.getMainExecutor(), createAuthCallback(activity, false));
            } catch (Throwable error) {
                LocketLogger.e("LocketBiometricLock", "Device credential prompt failed to start", error);
                updateHint(activity, LocketStrings.t(
                        "locket.could_not_start_authentication_tap_unlock_to_retry"));
            }
            return;
        }

        Cipher cipher;
        try {
            cipher = createAuthCipher();
        } catch (Exception e) {
            LocketLogger.w("LocketBiometricLock", "Cipher setup failed: " + e);
            updateHint(activity, LocketStrings.t("locket.authentication_setup_failed_tap_unlock_to_retry"));
            return;
        }

        try {
            CancellationSignal signal = new CancellationSignal();
            activePromptCancel = signal::cancel;
            builder.build()
                    .authenticate(new BiometricPrompt.CryptoObject(cipher), signal,
                            activity.getMainExecutor(), createAuthCallback(activity, true));
        } catch (Throwable error) {
            LocketLogger.e("LocketBiometricLock", "Biometric prompt failed to start", error);
            updateHint(activity, LocketStrings.t("locket.could_not_start_authentication_tap_unlock_to_retry"));
        }
    }

    private static BiometricPrompt.AuthenticationCallback createAuthCallback(Activity activity,
            boolean requireCryptoProof) {
        return new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                if (!requireCryptoProof) {
                    activity.runOnUiThread(() -> unlock(activity));
                    return;
                }
                try {
                    if (result == null
                            || result.getCryptoObject() == null
                            || result.getCryptoObject().getCipher() == null) {
                        LocketLogger.w("LocketBiometricLock", "Auth succeeded without a crypto object; not unlocking");
                        updateHint(activity, LocketStrings.t("locket.verification_failed_tap_unlock_to_retry"));
                        return;
                    }

                    byte[] proof = result.getCryptoObject().getCipher().doFinal(UNLOCK_PROOF_PLAINTEXT);
                    if (proof != null && proof.length > 0) {
                        activity.runOnUiThread(() -> unlock(activity));
                    } else {
                        LocketLogger.w("LocketBiometricLock", "Empty cipher proof; not unlocking");
                        updateHint(activity, LocketStrings.t("locket.verification_failed_tap_unlock_to_retry"));
                    }
                } catch (Exception e) {
                    if (e instanceof KeyPermanentlyInvalidatedException) {
                        LocketLogger.w("LocketBiometricLock", "Auth key invalidated: " + e);
                        deleteKeyQuietly();
                        activity.runOnUiThread(() -> prompt(activity));
                    } else {
                        LocketLogger.w("LocketBiometricLock", "Cipher proof failed: " + e);
                        updateHint(activity, LocketStrings.t("locket.verification_failed_tap_unlock_to_retry"));
                    }
                }
            }

            @Override
            public void onAuthenticationError(int errorCode, CharSequence errString) {
                LocketLogger.w("LocketBiometricLock", "Auth error " + errorCode + ": " + errString);
                if (shouldDisableLockOnError(errorCode, Build.VERSION.SDK_INT)) {
                    LocketSettings.BIOMETRIC_LOCK.set(activity, false);
                    activity.runOnUiThread(() -> unlock(activity));
                } else {
                    String message = (errString != null && errString.length() > 0)
                            ? LocketStrings.t("locket.s_tap_unlock_to_retry", errString)
                            : LocketStrings.t("locket.authentication_failed_tap_unlock_to_retry");
                    updateHint(activity, message);
                }
            }
        };
    }

    private static Cipher createAuthCipher() throws Exception {
        Cipher cipher = Cipher.getInstance(KeyProperties.KEY_ALGORITHM_AES + "/" + KeyProperties.BLOCK_MODE_GCM + "/"
                + KeyProperties.ENCRYPTION_PADDING_NONE);
        try {
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
        } catch (KeyPermanentlyInvalidatedException e) {
            deleteKeyQuietly();
            cipher.init(Cipher.ENCRYPT_MODE, generateKey());
        }
        return cipher;
    }

    private static SecretKey getOrCreateKey() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);
        SecretKey key = (SecretKey) keyStore.getKey(KEY_ALIAS, null);
        return key != null ? key : generateKey();
    }

    private static SecretKey generateKey() throws Exception {
        KeyGenParameterSpec.Builder spec = new KeyGenParameterSpec.Builder(KEY_ALIAS,
                        KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setUserAuthenticationRequired(true)
                .setInvalidatedByBiometricEnrollment(true);
        if (Build.VERSION.SDK_INT >= 30) {
            spec.setUserAuthenticationParameters(0,
                    KeyProperties.AUTH_BIOMETRIC_STRONG | KeyProperties.AUTH_DEVICE_CREDENTIAL);
        }
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        generator.init(spec.build());
        return (SecretKey) generator.generateKey();
    }

    private static void deleteKeyQuietly() {
        try {
            KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
            keyStore.load(null);
            if (keyStore.containsAlias(KEY_ALIAS)) {
                keyStore.deleteEntry(KEY_ALIAS);
            }
        } catch (Exception e) {
            LocketLogger.w("LocketBiometricLock", "Failed to delete auth key: " + e);
        }
    }
}
