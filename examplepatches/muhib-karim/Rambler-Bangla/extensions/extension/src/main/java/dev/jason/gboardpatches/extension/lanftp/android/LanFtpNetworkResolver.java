package dev.jason.gboardpatches.extension.lanftp.android;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public final class LanFtpNetworkResolver {
    private LanFtpNetworkResolver() {}

    public static Snapshot resolve(Context context) {
        if (context == null) return null;
        try {
            ConnectivityManager manager = context.getSystemService(ConnectivityManager.class);
            if (manager == null) return null;
            Network network = manager.getActiveNetwork();
            NetworkCapabilities caps = manager.getNetworkCapabilities(network);
            if (network == null || caps == null || !caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return null;
            LinkProperties props = manager.getLinkProperties(network);
            if (props == null) return null;
            List<InetAddress> addresses = new ArrayList<>();
            for (LinkAddress addr : props.getLinkAddresses()) addresses.add(addr.getAddress());
            return chooseUsableAddress(addresses)
                    .map(inet -> new Snapshot(manager, network, inet, props.getInterfaceName())).orElse(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Optional<InetAddress> chooseUsableAddress(Collection<InetAddress> addresses) {
        if (addresses == null) return Optional.empty();
        Optional<InetAddress> ipv6 = Optional.empty();
        for (InetAddress address : addresses) {
            if (address == null || address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isLinkLocalAddress()) {
                continue;
            }
            if (address instanceof Inet4Address && address.isSiteLocalAddress()) return Optional.of(address);
            if (address instanceof Inet6Address && !address.isMulticastAddress() && !ipv6.isPresent()) {
                byte[] b = address.getAddress();
                if (b.length == 16 && (b[0] & 0xfe) == 0xfc) ipv6 = Optional.of(address);
            }
        }
        return ipv6;
    }

    public static String formatEndpoint(InetAddress address, int port) {
        if (address == null) return "";
        String host = address instanceof Inet6Address ? "[" + address.getHostAddress() + "]" : address.getHostAddress();
        return "ftp://" + host + ":" + port;
    }

    public static final class Snapshot {
        public final ConnectivityManager manager;
        public final Network network;
        public final InetAddress address;
        public final String interfaceName;

        Snapshot(ConnectivityManager manager, Network network, InetAddress address, String interfaceName) {
            this.manager = manager;
            this.network = network;
            this.address = address;
            this.interfaceName = interfaceName == null ? "" : interfaceName;
        }

        public String endpoint(int port) { return formatEndpoint(address, port); }
    }
}
