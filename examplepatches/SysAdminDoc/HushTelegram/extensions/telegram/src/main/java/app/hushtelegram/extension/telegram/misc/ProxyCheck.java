/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.annotation.Nullable;
import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.util.List;

/**
 * Check all now on Telegram's proxy screen (#163). Telegram times each saved proxy when the screen
 * opens, but skips one it timed in the last two minutes. The button marks every proxy as due and has
 * the screen update its rows the way it does itself, so Telegram's own check runs for each and each
 * row shows Telegram's own "checking" state until its answer comes. A tap while any proxy is still
 * being checked does nothing. Off by default.
 */
public final class ProxyCheck {
    /** Telegram checks a proxy again once its last check is this old. */
    static final long RECHECK_MS = 120_000L;
    static final String TAG = "hushtelegram_proxy_check_all";

    /** Telegram's side. A test sets its own. Called on the main thread. */
    interface Host {
        /** The screen's own view, which holds its list. */
        @Nullable
        View viewOf(Object screen);

        /** The saved proxy entries. */
        @Nullable
        List<?> entries();

        /** Whether Telegram is timing [entry] now. */
        boolean checking(Object entry);

        /** Sets when [entry] was last timed, on SystemClock.elapsedRealtime. */
        void checkedAt(Object entry, long at);

        /** Has the screen update its rows, which times every proxy that's due. */
        void update(Object screen);

        /** Has [view] show its proxy's state now, when it's one of the screen's proxy rows. */
        boolean refresh(View view);
    }

    static final Host TELEGRAM = new Host() {
        @Nullable
        @Override public View viewOf(Object screen) {
            return screenView(screen);
        }

        @Nullable
        @Override public List<?> entries() {
            return TelegramProxies.proxies();
        }

        @Override public boolean checking(Object entry) {
            return isChecking(entry);
        }

        @Override public void checkedAt(Object entry, long at) {
            setCheckedAt(entry, at);
        }

        @Override public void update(Object screen) {
            updateRows(screen);
        }

        @Override public boolean refresh(View view) {
            return refreshRow(view);
        }
    };

    static volatile Host host = TELEGRAM;

    private ProxyCheck() {
    }

    /**
     * Called first thing each time Telegram's proxy screen resumes. Telegram has made the screen's
     * view by then, and the button goes in it once the call is done.
     */
    public static void resumed(Object screen) {
        if (!PatchFamily.Capability.PROXY_CHECK_ALL.installed()) return;
        HookStatus.invoked(FamilyNames.FREE_PROXIES);
        Utils.runOnMainThread(() -> place(screen));
    }

    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.PROXY_CHECK_ALL.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FREE_PROXIES, "Check all now switch", failure);
            return false;
        }
    }

    /** Puts the button in [screen]'s view, once, while the switch is on. */
    static void place(Object screen) {
        try {
            View view = host.viewOf(screen);
            if (!(view instanceof FrameLayout)) return;
            FrameLayout frame = (FrameLayout) view;
            View found = frame.findViewWithTag(TAG);
            CheckAll button = found instanceof CheckAll ? (CheckAll) found : null;
            if (button == null) {
                if (!on()) return;
                button = new CheckAll(frame.getContext(), screen);
                button.into(frame);
                HookStatus.counted(FamilyNames.FREE_PROXIES, "Check all now shown on the proxy screen");
            }
            button.update();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FREE_PROXIES, "Check all now button", failure);
        }
    }

    /** Whether Telegram is timing any saved proxy now. */
    static boolean running(@Nullable List<?> entries) {
        if (entries == null) return false;
        for (Object entry : entries) {
            if (entry != null && host.checking(entry)) return true;
        }
        return false;
    }

    /** The tap: every proxy due, then the screen's own row update. False when a round is still going. */
    static boolean checkAll(Object screen) {
        List<?> entries = host.entries();
        if (entries == null || entries.isEmpty()) return false;
        if (running(entries)) {
            HookStatus.counted(FamilyNames.FREE_PROXIES, "Check all now waited for the round going on");
            return false;
        }
        // Two minutes before now counts as due; 0, Telegram's own "never", unless the phone started less than two minutes ago.
        long due = Math.min(0L, SystemClock.elapsedRealtime() - RECHECK_MS);
        for (Object entry : entries) {
            if (entry != null) host.checkedAt(entry, due);
        }
        host.update(screen);
        // The row update starts each check, but a row writes its state only when it comes on screen or its answer lands.
        int shown = refreshRows(host.viewOf(screen));
        if (shown == 0) HookStatus.counted(FamilyNames.FREE_PROXIES, "Check all now found no proxy row on screen");
        HookStatus.counted(FamilyNames.FREE_PROXIES, "every proxy checked again");
        return true;
    }

    /** Has every proxy row under [view] show its state now, and says how many there were. */
    private static int refreshRows(@Nullable View view) {
        if (view == null) return 0;
        if (host.refresh(view)) return 1;
        if (!(view instanceof ViewGroup)) return 0;
        ViewGroup group = (ViewGroup) view;
        int shown = 0;
        for (int i = 0; i < group.getChildCount(); i++) shown += refreshRows(group.getChildAt(i));
        return shown;
    }

    /** The button, bottom right, above the navigation bar. It turns gray while proxies are being checked. */
    static final class CheckAll extends CornerButton {
        @Nullable
        private Boolean busy;

        CheckAll(Context context, Object screen) {
            super(context, TAG, L10n.t("Check all now"), L10n.t("Check all proxies now"));
            setOnClickListener(tapped -> {
                if (checkAll(screen)) update();
            });
        }

        /** Shown while the switch is on and a proxy is saved; gray while one is being checked. */
        @Override void update() {
            try {
                List<?> entries = host.entries();
                boolean show = on() && entries != null && !entries.isEmpty();
                visible(show);
                if (!show) return;
                boolean nowBusy = running(entries);
                if (busy == null || busy != nowBusy) {
                    busy = nowBusy;
                    setText(nowBusy ? L10n.t("Checking proxies") : L10n.t("Check all now"));
                }
                paint(nowBusy);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.FREE_PROXIES, "Check all now button", failure);
                setVisibility(GONE);
            }
        }
    }

    // ---- Stubs: the patch writes each body for this build of Telegram. ----------------------------

    /** The proxy screen's own view. */
    @Nullable
    public static View screenView(Object screen) {
        return null;
    }

    /** Whether Telegram is timing the proxy list entry [entry] now. */
    public static boolean isChecking(Object entry) {
        return false;
    }

    /** Sets when Telegram last timed [entry], on SystemClock.elapsedRealtime. */
    public static void setCheckedAt(Object entry, long at) {
    }

    /** The proxy screen's own row update, which times every proxy that's due and redraws the rows. */
    public static void updateRows(Object screen) {
    }

    /** Has [view] show its proxy's state now, when it's one of the proxy screen's rows. */
    public static boolean refreshRow(Object view) {
        return false;
    }
}
