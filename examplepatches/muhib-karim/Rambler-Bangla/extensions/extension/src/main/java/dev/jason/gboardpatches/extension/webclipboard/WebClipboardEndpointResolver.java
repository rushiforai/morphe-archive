package dev.jason.gboardpatches.extension.webclipboard;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;

public final class WebClipboardEndpointResolver {
    private WebClipboardEndpointResolver() {}

    public static List<String> resolveUrls(int port) {
        int safePort = WebClipboardPreferences.sanitizePort(port);
        int safeHttpsPort = ClipboardSyncHttpsSocketFactory.defaultHttpsPortFor(safePort);
        LinkedHashSet<String> urls = new LinkedHashSet<>();
        try {
            Enumeration<NetworkInterface> ifaces = NetworkInterface.getNetworkInterfaces();
            while (ifaces != null && ifaces.hasMoreElements()) {
                NetworkInterface iface = ifaces.nextElement();
                if (iface == null || !iface.isUp() || iface.isLoopback()) continue;
                Enumeration<InetAddress> addrs = iface.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress() && !addr.isLinkLocalAddress()) {
                        urls.add("http://" + addr.getHostAddress() + ":" + safePort + "/");
                        urls.add("https://" + addr.getHostAddress() + ":" + safeHttpsPort + "/");
                    }
                }
            }
        } catch (Throwable ignored) {}
        if (urls.isEmpty()) {
            urls.add("http://<phone LAN IP>:" + safePort + "/");
            urls.add("https://<phone LAN IP>:" + safeHttpsPort + "/");
        }
        return Collections.unmodifiableList(new ArrayList<>(urls));
    }
}
