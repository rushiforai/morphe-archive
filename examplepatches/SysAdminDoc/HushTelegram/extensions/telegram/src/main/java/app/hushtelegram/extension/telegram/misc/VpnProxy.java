/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import app.hushtelegram.extension.shared.Logger;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.Setting;
import app.hushtelegram.extension.shared.settings.StringSetting;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Proxy off while a VPN is on (#163). Android says when Telegram's default network is a VPN; while
 * one is, the proxy Telegram had on is switched off the way its own Use proxy switch does it, and
 * once the VPN has gone the same proxy is switched back on. The proxy turned off is kept, so a
 * Telegram restart in between still brings it back. Only that one comes back: when Use proxy
 * changes any other way in between (by hand, or a proxy picked), nothing is brought back. Off by
 * default. A VPN that leaves Telegram out (a split tunnel) isn't Telegram's network, so the proxy
 * stays on then.
 */
public final class VpnProxy {
    /** How long Android's answer has to hold before it counts, so a VPN that reconnects doesn't flip the proxy. */
    static final long SETTLE_MS = 1500L;
    private static final String PROXY_ENABLED = "proxy_enabled";

    /**
     * HushTelegram's own state: the proxy this switch turned off, by {@link ProxyOrder}'s key, or
     * empty. It keeps its value while paused and never goes in a settings file.
     */
    static final class Stored {
        static final StringSetting HELD = new StringSetting("hushtelegram_vpn_proxy_held", "", false, false);

        static {
            Setting.keepWhenPaused(HELD);
        }

        private Stored() {
        }
    }

    /** Telegram's side. A test sets its own. Called on the main thread. */
    interface Telegram {
        /** Telegram's global settings, where Use proxy is kept as proxy_enabled. */
        @Nullable
        SharedPreferences settings();

        /** Whether Use proxy is on. */
        boolean enabled();

        /** The entry Telegram connects through when Use proxy is on, or null. */
        @Nullable
        Object current();

        /** The saved entries. */
        @Nullable
        List<?> entries();

        /** What tells [entry]'s proxy from every other, the same after a restart. */
        String key(Object entry);

        /** Turns Use proxy off, with [entry] staying the proxy it would use. */
        void disable(Object entry);

        /** Connects through [entry] and turns Use proxy on. */
        void use(Object entry);
    }

    static volatile Telegram telegram = new TelegramSide();

    /** Whether the default network is a VPN, as last settled: null before Android has said. Main thread only. */
    @Nullable
    private static volatile Boolean vpn;
    /** Set while this class writes Use proxy itself, so the settings listener knows the change is its own. */
    private static boolean writing;
    private static final AtomicInteger reports = new AtomicInteger();
    @Nullable
    private static ConnectivityManager.NetworkCallback callback;
    @Nullable
    private static SharedPreferences watched;
    /** Held here: Android keeps a settings listener only weakly. */
    private static final SharedPreferences.OnSharedPreferenceChangeListener CHANGED = (prefs, key) -> changed(key);

    private VpnProxy() {
    }

    /**
     * Called once per Telegram start, from SettingsEntry after the context is set: starts listening
     * when the switch is on or a proxy it turned off is still waiting to come back.
     */
    public static void onTelegramStart() {
        try {
            if (!Utils.settingsReady() || !Utils.isMainProcess() || !PatchFamily.FREE_PROXIES.inBuild()) return;
            if (on() || !Stored.HELD.get().isEmpty()) watch();
        } catch (Throwable failure) {
            Logger.printException(() -> "Proxy off with a VPN: could not start", failure);
        }
    }

    /** The switch changed on HushTelegram's settings page. Called once it's saved. */
    public static void switched() {
        try {
            if (on()) {
                watch();
                Boolean now = vpn;
                if (now != null) seen(now);
            } else {
                String held = Stored.HELD.get();
                if (!held.isEmpty()) restore(held);
                stop();
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FREE_PROXIES, "proxy off with a VPN switch change", failure);
        }
    }

    /**
     * Whether Free proxies should leave Use proxy off: the switch is on and a VPN is Telegram's
     * network now, so a proxy turned on for it would go straight back off.
     */
    public static boolean holding() {
        return Boolean.TRUE.equals(vpn) && on();
    }

    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.VPN_PROXY_OFF.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FREE_PROXIES, "proxy off with a VPN switch", failure);
            return false;
        }
    }

    // ---- Listening ------------------------------------------------------------------------------

    private static synchronized void watch() {
        if (callback != null) return;
        Context context = Utils.getContext();
        ConnectivityManager connectivity = context == null ? null : context.getSystemService(ConnectivityManager.class);
        if (connectivity == null) return;
        ConnectivityManager.NetworkCallback listening = new ConnectivityManager.NetworkCallback() {
            @Override public void onCapabilitiesChanged(@NonNull Network network, @NonNull NetworkCapabilities capabilities) {
                reported(capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN));
            }
            // A lost network says nothing about the next one, whose capabilities come next.
        };
        try {
            connectivity.registerDefaultNetworkCallback(listening);
        } catch (RuntimeException refused) {
            // An app holding Android's 100 callbacks gets refused; the next start or switch change tries again.
            HookStatus.threw(FamilyNames.FREE_PROXIES, "VPN watch", refused);
            return;
        }
        callback = listening;
        Utils.runOnMainThread(VpnProxy::listen);
    }

    private static void listen() {
        SharedPreferences settings = telegram.settings();
        if (settings == null || settings == watched) return;
        settings.registerOnSharedPreferenceChangeListener(CHANGED);
        watched = settings;
    }

    private static synchronized void stop() {
        ConnectivityManager.NetworkCallback listening = callback;
        callback = null;
        vpn = null;
        reports.incrementAndGet();
        if (listening != null) {
            Context context = Utils.getContext();
            ConnectivityManager connectivity = context == null ? null : context.getSystemService(ConnectivityManager.class);
            try {
                if (connectivity != null) connectivity.unregisterNetworkCallback(listening);
            } catch (IllegalArgumentException gone) {
                Logger.printDebug(() -> "Proxy off with a VPN: callback already gone: " + gone);
            }
        }
        SharedPreferences settings = watched;
        watched = null;
        if (settings != null) settings.unregisterOnSharedPreferenceChangeListener(CHANGED);
    }

    /** Android's answer, from its callback thread: acted on once it has held for {@link #SETTLE_MS}. */
    static void reported(boolean vpnUp) {
        int report = reports.incrementAndGet();
        Utils.runOnMainThreadDelayed(() -> {
            if (reports.get() == report) seen(vpnUp);
        }, SETTLE_MS);
    }

    /** Use proxy changed in Telegram's settings. A change this class didn't make means nothing comes back. */
    private static void changed(@Nullable String key) {
        if (writing || (key != null && !PROXY_ENABLED.equals(key))) return;
        try {
            if (!Stored.HELD.get().isEmpty() && Stored.HELD.save("")) {
                HookStatus.counted(FamilyNames.FREE_PROXIES, "proxy changed by hand while a VPN held it off");
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FREE_PROXIES, "proxy change while a VPN held it off", failure);
        }
    }

    // ---- What a settled answer does --------------------------------------------------------------

    /** The default network settled as a VPN or not. Main thread. */
    static void seen(boolean vpnUp) {
        vpn = vpnUp;
        try {
            String held = Stored.HELD.get();
            if (!vpnUp) {
                if (!held.isEmpty()) restore(held);
                return;
            }
            // Paused or off, the switch answers off and the proxy stays as it is.
            if (!held.isEmpty() || !on()) return;
            Telegram side = telegram;
            if (!side.enabled()) return;
            Object current = side.current();
            String key = current == null ? "" : side.key(current);
            // Kept first: a proxy turned off that couldn't be found again after a restart would stay off.
            if (key.isEmpty() || !Stored.HELD.save(key)) return;
            writing = true;
            try {
                side.disable(current);
            } finally {
                writing = false;
            }
            HookStatus.counted(FamilyNames.FREE_PROXIES, "proxy turned off while a VPN is on");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FREE_PROXIES, "proxy off with a VPN", failure);
        }
    }

    /** Switches the proxy kept as [held] back on, unless Use proxy is on already or the proxy is gone. */
    private static void restore(String held) {
        if (!Stored.HELD.save("")) return;
        Telegram side = telegram;
        if (side.enabled()) return;
        List<?> entries = side.entries();
        if (entries == null) return;
        for (Object entry : entries) {
            if (entry == null || !held.equals(side.key(entry))) continue;
            writing = true;
            try {
                side.use(entry);
            } finally {
                writing = false;
            }
            HookStatus.counted(FamilyNames.FREE_PROXIES, "proxy turned back on after the VPN");
            return;
        }
    }

    /** Test seam: forgets what was heard and stops listening. */
    static void forget() {
        stop();
        writing = false;
    }

    /** Telegram's calls, as the patch wrote them. */
    static final class TelegramSide implements Telegram {
        private final ProxyOrder.TelegramStore store = new ProxyOrder.TelegramStore();

        @Nullable
        @Override public SharedPreferences settings() {
            return TelegramProxies.settings();
        }

        @Override public boolean enabled() {
            return TelegramProxies.enabled();
        }

        @Nullable
        @Override public Object current() {
            return TelegramProxies.current();
        }

        @Nullable
        @Override public List<?> entries() {
            return TelegramProxies.proxies();
        }

        @Override public String key(Object entry) {
            return store.key(entry);
        }

        @Override public void disable(Object entry) {
            TelegramProxies.disable(entry);
        }

        @Override public void use(Object entry) {
            TelegramProxies.use(entry);
        }
    }
}
