// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.booking;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import app.zaxor.aurora.AuroraExclusiveSettingsEntry;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import app.zaxor.aurora.AuroraControlHub;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraProfileBackup;
import app.zaxor.aurora.AuroraSafeMode;
import app.zaxor.aurora.AuroraTokens;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

public final class BookingHooks implements Application.ActivityLifecycleCallbacks {
    static final int PILL = 1, DATES = 2, CARDS = 4, MOTION = 8, FLIGHT = 16, LOADING = 32, ATTRACTION = 64, SPACING = 128;
    private static final String TAG = "booking.x0r.pill";
    private static final AtomicBoolean reported = new AtomicBoolean();
    private static volatile int applied, enabled;
    private static final int DEFAULT_LIMIT = 3, MAX_LIMIT = 9;
    private static volatile int cardLimit = DEFAULT_LIMIT;
    private static SharedPreferences prefs;
    private boolean pendingShortcut, shortcutRequested;

    private static void report() {
        if (reported.compareAndSet(false, true)) Log.w("BookingX0R", "Travel control unavailable");
    }

    public static void datesApplied() { applied |= DATES; }
    public static void cardsApplied() { applied |= CARDS; }
    public static void motionApplied() { applied |= MOTION; }
    public static void attractionApplied() { applied |= ATTRACTION; }
    public static void spacingApplied() { applied |= SPACING; }
    private static final AtomicBoolean stayObserved = new AtomicBoolean(), rentalObserved = new AtomicBoolean();
    public static boolean spaceStay() { return spacing(stayObserved, "Stay summary spacing applied"); }
    public static boolean spaceRental() { return spacing(rentalObserved, "Rental summary spacing applied"); }
    private static boolean spacing(AtomicBoolean observed, String marker) {
        if (!active(SPACING)) return false;
        if (observed.compareAndSet(false, true)) Log.d("BookingX0R", marker);
        return true;
    }
    public static String attraction(String url) {
        if (!active(ATTRACTION)) return url;
        try { return BookingLinks.attraction(url, true); }
        catch (RuntimeException | LinkageError error) { report(); return url; }
    }
    public static void flightApplied() { applied |= FLIGHT; }
    public static void loadingApplied() { applied |= LOADING; }
    private static boolean isApplied(int bit) { return (applied & bit) != 0; }
    private static boolean active(int bit) {
        // Pause keeps the pill: it is how the user gets back in.
        return isApplied(bit) && (enabled & bit) != 0 && (bit == PILL || !paused);
    }
    private static volatile boolean paused;

    static int readEnabled(SharedPreferences storage) {
        try {
            int value = storage.getInt("enabled", 0);
            int known = PILL | DATES | CARDS | MOTION | FLIGHT | LOADING | ATTRACTION | SPACING;
            return (value & ~known) == 0 ? value : 0;
        } catch (RuntimeException | LinkageError unavailable) {
            // Leave the old value intact until the user explicitly changes a control.
            return 0;
        }
    }

    static int readLimit(SharedPreferences storage) {
        try {
            int limit = storage.getInt("card_limit", DEFAULT_LIMIT);
            return limit >= 1 && limit <= MAX_LIMIT ? limit : DEFAULT_LIMIT;
        } catch (RuntimeException | LinkageError unavailable) {
            return DEFAULT_LIMIT;
        }
    }

    public static synchronized void install(Application app) {
        try {
            if (app == null || prefs != null) return;
            SharedPreferences storage = app.getSharedPreferences("booking_x0r", Context.MODE_PRIVATE);
            int restored = readEnabled(storage);
            int limit = readLimit(storage);
            boolean restoredPause = Boolean.TRUE.equals(storage.getAll().get("paused"));
            app.registerActivityLifecycleCallbacks(new BookingHooks());
            prefs = storage;
            cardLimit = limit;
            enabled = restored;
            paused = restoredPause;
            applied |= PILL;
        } catch (RuntimeException | LinkageError error) { report(); }
    }

    public static Uri property(Uri uri) {
        if (!active(DATES) || uri == null) return uri;
        try {
            String original = uri.toString();
            String result = BookingLinks.property(original, true);
            return result.equals(original) ? uri : Uri.parse(result);
        } catch (RuntimeException | LinkageError error) { report(); return uri; }
    }
    public static String flight(String text) {
        if (!active(FLIGHT)) return text;
        try { return BookingLinks.flight(text, true); }
        catch (RuntimeException | LinkageError error) { report(); return text; }
    }
    public static CharSequence loading(CharSequence text) {
        if (!active(LOADING)) return text;
        try {
            if (text != null) {
                for (int i = 0; i < text.length(); i++) {
                    char c = text.charAt(i);
                    if (!Character.isWhitespace(c) && !Character.isSpaceChar(c)) return text;
                }
            }
            return BookingPatchFeature.loadingLabel();
        } catch (RuntimeException | LinkageError error) { report(); return text; }
    }
    public static int cardCount(int original) { return active(CARDS) ? Math.min(original, cardLimit) : original; }
    private static final AtomicBoolean motionObserved = new AtomicBoolean();
    public static boolean reduceMotion() {
        if (!active(MOTION)) return false;
        if (motionObserved.compareAndSet(false, true)) Log.d("BookingX0R", "Press scale skipped");
        return true;
    }

    private static View limitControl(Context context, int pad) {
        LinearLayout line = new LinearLayout(context);
        line.setGravity(Gravity.CENTER_VERTICAL);
        TextView value = new TextView(context);
        value.setText(Integer.toString(cardLimit));
        value.setMinWidth(3 * pad);
        value.setGravity(Gravity.CENTER);
        SeekBar slider = new SeekBar(context);
        slider.setMax(MAX_LIMIT);
        slider.setMin(1);
        slider.setProgress(cardLimit);
        slider.setContentDescription(BookingPatchFeature.RECENT.label());
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (progress < 1 || progress > MAX_LIMIT || !fromUser || !active(CARDS) || progress == cardLimit) return;
                try {
                    prefs.edit().putInt("card_limit", progress).apply();
                    cardLimit = progress;
                    value.setText(Integer.toString(progress));
                } catch (RuntimeException | LinkageError error) {
                    bar.setProgress(cardLimit);
                    report();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        line.addView(slider, new LinearLayout.LayoutParams(0, 4 * pad, 1));
        line.addView(value);
        return line;
    }

    private static void show(Activity a) {
        try {
            if (a == null || a.isFinishing() || a.isDestroyed() || prefs == null) return;
            AuroraControlHub.show(a, new Host(a), null);
        } catch (RuntimeException | LinkageError error) { report(); }
    }

    private static void setEnabledMask(Activity a, int next) {
        prefs.edit().putInt("enabled", next).apply();
        enabled = next;
        motionObserved.set(false);
        stayObserved.set(false);
        rentalObserved.set(false);
        try { syncPill(a); } catch (RuntimeException | LinkageError error) { report(); }
    }

    private static void setPausedState(boolean value) {
        try {
            prefs.edit().putBoolean("paused", value).apply();
            paused = value;
        } catch (RuntimeException | LinkageError error) { report(); }
    }

    /** Booking state for the shared Aurora hub. */
    static final class Host extends AuroraControlHub.Host {
        private static final String APP_NAME = "Booking X0R";
        private final Activity activity;

        Host(Activity activity) { this.activity = activity; }

        @Override public AuroraTokens.BrandSpec brand() {
            return new AuroraTokens.BrandSpec(APP_NAME, BookingPatchFeature.subtitle(), BuildConfig.BUNDLE_VERSION,
                    AuroraHubChrome.resolveHostVersion(activity), 0xff003b80, 0xff0077cc, 0xfffebb02,
                    "https://github.com/K4Z3X0R/kazexor-patches",
                    new String[]{"Aurora v7.0", "KazeXor Patches (GPL-3.0)"});
        }

        @Override public List<AuroraControlHub.Section> sections() {
            List<AuroraControlHub.Feature> features = new ArrayList<>();
            for (BookingPatchFeature f : BookingPatchFeature.values()) {
                if (!isApplied(f.bit)) continue;
                features.add(new AuroraControlHub.Feature("bk_" + f.name().toLowerCase(Locale.ROOT),
                        f.title(), f.detail(), f));
            }
            return Collections.singletonList(
                    new AuroraControlHub.Section("travel", BookingPatchFeature.subtitle(), features));
        }

        private static BookingPatchFeature of(AuroraControlHub.Feature feature) {
            return (BookingPatchFeature) feature.tag();
        }

        @Override public boolean isEnabled(AuroraControlHub.Feature feature) { return active(of(feature).bit); }

        @Override public boolean setEnabled(AuroraControlHub.Feature feature, boolean on, Runnable rebuild) {
            int bit = of(feature).bit;
            if (!isApplied(bit) || (paused && bit != PILL)) return false;
            try {
                setEnabledMask(activity, on ? enabled | bit : enabled & ~bit);
                return true;
            } catch (RuntimeException | LinkageError error) { report(); return false; }
        }

        @Override public boolean matches(AuroraControlHub.Feature feature, String query) {
            BookingPatchFeature item = of(feature);
            return isApplied(item.bit) && item.matches(query, item.label());
        }

        @Override public boolean isPaused() { return paused; }

        @Override public void setPaused(boolean value, Runnable rebuild) { setPausedState(value); }

        @Override public void setAllEnabled(boolean on) {
            if (paused) return;
            // The floating entry is an explicit opt-in, independent of bulk switches.
            int mask = applied & ~PILL;
            try { setEnabledMask(activity, on ? enabled | mask : enabled & ~mask); }
            catch (RuntimeException | LinkageError error) { report(); }
        }

        @Override public View details(AuroraControlHub.Feature feature, AuroraTokens.AuroraPalette p,
                Runnable rebuild) {
            if (of(feature).bit != CARDS || !active(CARDS)) return null;
            return limitControl(activity, Math.round(12 * activity.getResources().getDisplayMetrics().density));
        }

        @Override public void registerIntegrations() {
            AuroraSafeMode.registerAppHandler(APP_NAME, (context, safe) -> setPausedState(safe));
            AuroraProfileBackup.registerAppAdapter(APP_NAME, AuroraProfileBackup.sharedPrefsAdapter("booking_x0r"));
        }
    }

    private static void syncPill(Activity a) {
        View decor = a.getWindow().getDecorView();
        if (!(decor instanceof FrameLayout)) return;
        FrameLayout root = (FrameLayout) decor;
        View old = root.findViewWithTag(TAG);
        if (!active(PILL)) { if (old != null) root.removeView(old); return; }
        if (old != null) return;
        TextView button = new TextView(a);
        button.setTag(TAG);
        button.setText("X0R");
        button.setContentDescription("Booking X0R");
        button.setFocusable(true);
        button.setTextColor(0xffffffff);
        button.setBackgroundColor(0xff003b80);
        int pad = Math.round(12 * a.getResources().getDisplayMetrics().density);
        button.setMinWidth(4 * pad);
        button.setMinHeight(4 * pad);
        button.setGravity(Gravity.CENTER);
        button.setPadding(pad, pad, pad, pad);
        button.setOnClickListener(v -> show(a));
        root.addView(button, new FrameLayout.LayoutParams(-2, -2, Gravity.END | Gravity.CENTER_VERTICAL));
    }

    @Override public void onActivityResumed(Activity a) {
        try {
            pendingShortcut |= AuroraExclusiveSettingsEntry.consumeOpenHubIntent(a);
            if (a.isFinishing() || a.isDestroyed()) return;
            syncPill(a);
            if (a.getClass().getName().equals("com.booking.settings.presentation.SettingsActivity")) {
                AuroraExclusiveSettingsEntry.attachToSettingsActivity(a, new AuroraExclusiveSettingsEntry.EntrySpec(
                        "Booking X0R", BookingPatchFeature.subtitle(), "X0R",
                        0xff003b80, 0xff0077cc, false, () -> show(a)));
            }
            if (!shortcutRequested) {
                AuroraExclusiveSettingsEntry.ensureLauncherShortcut(a, "booking_x0r", "Booking X0R", "Booking X0R", null);
                shortcutRequested = true;
            }
            // HomeActivity only forwards to SearchActivity; a hub shown on it closes at once.
            if (pendingShortcut && !a.getClass().getName().equals("com.booking.startup.HomeActivity"))
                a.getWindow().getDecorView().post(() -> {
                if (pendingShortcut && !a.isFinishing() && !a.isDestroyed()) {
                    pendingShortcut = false;
                    show(a);
                }
            });
        } catch (RuntimeException | LinkageError error) { report(); }
    }
    @Override public void onActivityCreated(Activity a, Bundle state) {
        try {
            pendingShortcut |= AuroraExclusiveSettingsEntry.consumeOpenHubIntent(a);
        } catch (RuntimeException | LinkageError error) { report(); }
    }
    @Override public void onActivityDestroyed(Activity a) {
        try { AuroraExclusiveSettingsEntry.detachFromActivity(a); }
        catch (RuntimeException | LinkageError error) { report(); }
    }
    @Override public void onActivityStarted(Activity a) {}
    @Override public void onActivityPaused(Activity a) {}
    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle out) {}
}
