/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import app.hushtelegram.extension.shared.Logger;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.IntFunction;

/**
 * Which kind of address Telegram connects over first. Telegram picks for itself each time the
 * network changes: IPv4, unless the network has only IPv6 or its server said to try IPv6. A choice
 * here answers in its place, and only with a kind the network has, so the other networks keep
 * Telegram's own pick. When nothing answers on the kind it was told, Telegram's connection code
 * tries the other one. With no choice made, and while paused, Telegram's pick goes through untouched.
 */
public final class IpFirst {
    /** The choices, as saved: Telegram's own pick, then one kind or the other first. */
    public static final String TELEGRAM = "";
    public static final String IPV4 = "ipv4";
    public static final String IPV6 = "ipv6";
    public static final List<String> CHOICES = Collections.unmodifiableList(Arrays.asList(TELEGRAM, IPV4, IPV6));

    /** Telegram's own numbers for the two, from ConnectionsManager.getIpStrategy. */
    static final byte USE_IPV4 = 0;
    static final byte USE_IPV6 = 1;

    private static final String USER_CONFIG = "org.telegram.messenger.UserConfig";

    /** The addresses this phone has right now. A test sets its own. */
    interface Network {
        List<InetAddress> addresses() throws Exception;
    }

    static final Network PHONE = () -> {
        List<InetAddress> found = new ArrayList<>();
        for (NetworkInterface each : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            if (!each.isUp() || each.isLoopback()) continue;
            for (InterfaceAddress address : each.getInterfaceAddresses()) found.add(address.getAddress());
        }
        return found;
    };

    static volatile Network network = PHONE;

    private IpFirst() {
    }

    /**
     * Injected in ConnectionsManager.checkConnection right after Telegram picks, before it tells
     * its connection code. [stock] is Telegram's pick.
     */
    public static byte strategy(int stock) {
        HookStatus.invoked(FamilyNames.FREE_PROXIES);
        try {
            if (!Utils.settingsReady() || !PatchFamily.FREE_PROXIES.inBuild()) return (byte) stock;
            String choice = Settings.IP_FIRST.get();
            if (!IPV4.equals(choice) && !IPV6.equals(choice)) return (byte) stock;
            byte picked = pick(choice, stock, network.addresses());
            if (picked != stock) HookStatus.counted(FamilyNames.FREE_PROXIES, "connecting over " + (picked == USE_IPV6 ? "IPv6" : "IPv4") + " first");
            return picked;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FREE_PROXIES, "IPv4 or IPv6 first", failure);
            return (byte) stock;
        }
    }

    /** What [choice] makes of Telegram's pick on a network with [addresses], read the way Telegram reads them. */
    static byte pick(String choice, int stock, List<InetAddress> addresses) {
        boolean four = false;
        boolean six = false;
        for (InetAddress address : addresses) {
            if (address == null || address.isLinkLocalAddress() || address.isLoopbackAddress() || address.isMulticastAddress()) continue;
            four |= address instanceof Inet4Address;
            six |= address instanceof Inet6Address;
        }
        if (IPV6.equals(choice) && six) return USE_IPV6;
        if (IPV4.equals(choice) && four) return USE_IPV4;
        return (byte) stock;
    }

    /** The choice changed: every signed-in account picks again, which Telegram also does when the network changes. */
    public static void changed() {
        Utils.runOnMainThread(() -> {
            try {
                pickAgain(Class.forName(USER_CONFIG), Accounts::connections);
            } catch (Throwable failure) {
                // Telegram asks again on its own the next time the network changes or it starts.
                Logger.printException(() -> "The connection picks IPv4 or IPv6 again later", failure);
            }
        });
    }

    /** Runs Telegram's own check of the network on the connections of every account signed in to [config]. */
    static void pickAgain(Class<?> config, IntFunction<Object> connections) throws ReflectiveOperationException {
        for (Accounts.Entry account : Accounts.signedIn(config)) {
            Object its = connections.apply(account.index);
            if (its != null) HostNames.method(its.getClass(), "checkConnection").invoke(its);
        }
    }
}
