/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.ui.Dim;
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
                frame.addView(button, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END));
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
        HookStatus.counted(FamilyNames.FREE_PROXIES, "every proxy checked again");
        return true;
    }

    /** The button, bottom right, above the navigation bar. It dims while proxies are being checked. */
    static final class CheckAll extends TextView implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        private final Object screen;
        private final GradientDrawable shape = new GradientDrawable();
        @Nullable
        private Boolean dark;
        @Nullable
        private Boolean busy;

        CheckAll(Context context, Object screen) {
            super(context);
            this.screen = screen;
            setTag(TAG);
            setText(L10n.t("Check all now"));
            setContentDescription(L10n.t("Check all proxies now"));
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            setGravity(Gravity.CENTER);
            setSingleLine(true);
            setMinHeight(Dim.dp(40));
            setPadding(Dim.dp(18), Dim.dp(10), Dim.dp(18), Dim.dp(10));
            shape.setCornerRadius(Dim.dp(20));
            setBackground(shape);
            setElevation(Dim.dp(4));
            setClickable(true);
            setFocusable(true);
            setOnClickListener(tapped -> {
                if (checkAll(this.screen)) update();
            });
            addOnAttachStateChangeListener(this);
            if (isAttachedToWindow()) onViewAttachedToWindow(this);
        }

        @Override public void onViewAttachedToWindow(View view) {
            getViewTreeObserver().addOnPreDrawListener(this);
        }

        @Override public void onViewDetachedFromWindow(View view) {
            getViewTreeObserver().removeOnPreDrawListener(this);
        }

        @Override public boolean onPreDraw() {
            update();
            return true;
        }

        /** Shown while the switch is on and a proxy is saved; dimmed while one is being checked. */
        void update() {
            try {
                List<?> entries = host.entries();
                boolean show = on() && entries != null && !entries.isEmpty();
                int visibility = show ? VISIBLE : GONE;
                if (getVisibility() != visibility) setVisibility(visibility);
                if (!show) return;
                boolean nowDark = Utils.isDarkModeEnabled();
                if (dark == null || dark != nowDark) {
                    dark = nowDark;
                    shape.setColor(nowDark ? 0xFF2F6EA5 : 0xFF3390EC);
                    setTextColor(Color.WHITE);
                }
                boolean nowBusy = running(entries);
                if (busy == null || busy != nowBusy) {
                    busy = nowBusy;
                    setText(nowBusy ? L10n.t("Checking proxies") : L10n.t("Check all now"));
                    setAlpha(nowBusy ? 0.6f : 1f);
                }
                position();
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.FREE_PROXIES, "Check all now button", failure);
                setVisibility(GONE);
            }
        }

        /** 16 dp in from the screen's corner, and above the navigation bar where the screen reaches under it. */
        private void position() {
            ViewGroup.LayoutParams params = getLayoutParams();
            if (!(params instanceof FrameLayout.LayoutParams)) return;
            FrameLayout.LayoutParams frame = (FrameLayout.LayoutParams) params;
            int margin = Dim.dp(16);
            int bottom = margin + underNavigation();
            if (frame.bottomMargin == bottom && frame.getMarginEnd() == margin && frame.rightMargin == margin) return;
            frame.bottomMargin = bottom;
            frame.rightMargin = margin;
            frame.setMarginEnd(margin);
            setLayoutParams(frame);
        }

        /** How far the screen's view reaches under the navigation bar. */
        private int underNavigation() {
            View parent = (View) getParent();
            if (parent == null) return 0;
            WindowInsets insets = parent.getRootWindowInsets();
            if (insets == null) return 0;
            int[] at = new int[2];
            parent.getLocationInWindow(at);
            int windowHeight = parent.getRootView().getHeight();
            @SuppressWarnings("deprecation") int navigation = insets.getSystemWindowInsetBottom();
            return Math.max(0, at[1] + parent.getHeight() - (windowHeight - navigation));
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
}
