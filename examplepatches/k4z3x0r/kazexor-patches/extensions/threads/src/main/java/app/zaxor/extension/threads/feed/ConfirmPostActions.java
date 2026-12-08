/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.feed;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Window;
import android.widget.Button;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.shared.L10n;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;
import app.zaxor.extension.threads.system.ThreadsWindowController;
import app.zaxor.extension.threads.theme.AccentColors;

/**
 * Wraps Like and Repost {@code kotlin.jvm.functions.Function0} click lambdas with an optional
 * confirmation dialog so stray thumb taps never accidentally like or repost threads.
 *
 * <p>Wrappers are cached per delegate in a {@link WeakHashMap} so Jetpack Compose observes
 * stable object identity across recompositions (zero recomposition churn), and switches are read
 * dynamically inside {@link ConfirmingAction#invoke()} for instant live toggling.
 */
public final class ConfirmPostActions {
    static final int KIND_LIKE = 1;
    static final int KIND_REPOST = 2;

    /**
     * Values are held via WeakReference so ConfirmingAction's strong reference to delegate never
     * pins WeakHashMap keys forever across Compose recompositions / feed scrolls.
     */
    private static final Map<Object, WeakReference<ConfirmingAction>> LIKE_WRAPPERS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, WeakReference<ConfirmingAction>> REPOST_WRAPPERS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static volatile WeakReference<Activity> activeDialogHost;
    private static volatile WeakReference<AlertDialog> activeDialog;

    private ConfirmPostActions() {
    }

    public static Object wrapLike(Object delegate) {
        return wrap(delegate, KIND_LIKE, LIKE_WRAPPERS);
    }

    public static Object wrapRepost(Object delegate) {
        return wrap(delegate, KIND_REPOST, REPOST_WRAPPERS);
    }

    private static Object wrap(Object delegate, int kind, Map<Object, WeakReference<ConfirmingAction>> cache) {
        if (delegate == null || delegate instanceof ConfirmingAction) return delegate;
        try {
            synchronized (cache) {
                WeakReference<ConfirmingAction> ref = cache.get(delegate);
                ConfirmingAction existing = ref != null ? ref.get() : null;
                if (existing != null) return existing;
                ConfirmingAction wrapper = new ConfirmingAction(delegate, kind);
                cache.put(delegate, new WeakReference<>(wrapper));
                return wrapper;
            }
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.CONFIRM_POST_ACTIONS, "wrap", t);
            return delegate;
        }
    }

    static boolean shouldConfirm(int kind) {
        if (!Utils.settingsReady()) return false;
        return kind == KIND_LIKE ? Settings.CONFIRM_LIKE.get() : Settings.CONFIRM_REPOST.get();
    }

    /** Dismisses any open confirmation dialog belonging to a destroying Activity. */
    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        WeakReference<Activity> hostRef = activeDialogHost;
        if (hostRef != null && hostRef.get() == activity) {
            dismissActiveDialog();
        }
    }

    private static void dismissActiveDialog() {
        WeakReference<AlertDialog> ref = activeDialog;
        activeDialog = null;
        activeDialogHost = null;
        if (ref != null) {
            AlertDialog dlg = ref.get();
            if (dlg != null && dlg.isShowing()) {
                try {
                    dlg.dismiss();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static void showConfirmation(Activity host, int kind, Object delegate) {
        dismissActiveDialog();
        String title = kind == KIND_LIKE
                ? L10n.t(host, "Confirm like")
                : L10n.t(host, "Confirm repost");
        String message = kind == KIND_LIKE
                ? L10n.t(host, "Like this post?")
                : L10n.t(host, "Repost this thread?");
        String confirmLabel = kind == KIND_LIKE
                ? L10n.t(host, "Like")
                : L10n.t(host, "Repost");
        String cancelLabel = L10n.t(host, "Cancel");

        AlertDialog dialog = new AlertDialog.Builder(host, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(confirmLabel, (d, which) -> {
                    activeDialog = null;
                    activeDialogHost = null;
                    HookStatus.counted(FamilyNames.CONFIRM_POST_ACTIONS,
                            kind == KIND_LIKE ? "likes confirmed" : "reposts confirmed");
                    invokeDelegate(delegate);
                })
                .setNegativeButton(cancelLabel, (d, which) -> {
                    activeDialog = null;
                    activeDialogHost = null;
                    HookStatus.counted(FamilyNames.CONFIRM_POST_ACTIONS,
                            kind == KIND_LIKE ? "accidental likes prevented" : "accidental reposts prevented");
                })
                .setOnCancelListener(d -> {
                    activeDialog = null;
                    activeDialogHost = null;
                })
                .create();

        Window w = dialog.getWindow();
        if (w != null) {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF18181C);
            bg.setCornerRadius(16f * host.getResources().getDisplayMetrics().density);
            w.setBackgroundDrawable(bg);
            ThreadsWindowController.applyToDialogWindow(w, host);
        }
        activeDialogHost = new WeakReference<>(host);
        activeDialog = new WeakReference<>(dialog);
        dialog.show();

        int accent = AccentColors.headingArgb();
        Button pos = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (pos != null) pos.setTextColor(accent);
        Button neg = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        if (neg != null) neg.setTextColor(Color.LTGRAY);
    }

    /**
     * Click wrapper whose class implements {@code kotlin.jvm.functions.Function0} (added at patch
     * time by {@code ConfirmPostActionsPatch}).
     */
    public static final class ConfirmingAction {
        private final Object delegate;
        private final int kind;

        ConfirmingAction(Object delegate, int kind) {
            this.delegate = delegate;
            this.kind = kind;
        }

        public Object invoke() {
            try {
                HookStatus.invoked(FamilyNames.CONFIRM_POST_ACTIONS);
                if (!shouldConfirm(kind)) {
                    return invokeDelegate(delegate);
                }
                Activity host = ThreadsWindowController.getResumedActivity();
                if (host == null || host.isFinishing() || host.isDestroyed()) {
                    // Fail safe: never silently drop a user click if no foreground Activity is available.
                    return invokeDelegate(delegate);
                }
                Utils.runOnMainThread(() -> {
                    if (host.isFinishing() || host.isDestroyed()) {
                        invokeDelegate(delegate);
                        return;
                    }
                    try {
                        showConfirmation(host, kind, delegate);
                    } catch (Throwable t) {
                        HookStatus.threw(FamilyNames.CONFIRM_POST_ACTIONS, "showDialog", t);
                        invokeDelegate(delegate);
                    }
                });
                return null;
            } catch (Throwable t) {
                HookStatus.threw(FamilyNames.CONFIRM_POST_ACTIONS, "invoke", t);
                return invokeDelegate(delegate);
            }
        }
    }

    /** Rewritten by ConfirmPostActionsPatch to call {@code Function0.invoke()}. */
    static Object invokeDelegate(Object delegate) {
        return null;
    }

    static void clearCachesForTests() {
        LIKE_WRAPPERS.clear();
        REPOST_WRAPPERS.clear();
    }
}
