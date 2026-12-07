package biz.kushan.ltkey;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiManager;

import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Android Wi-Fi network helper for local OCF discovery:
 * <ul>
 *   <li>Locates the active {@code TRANSPORT_WIFI} {@link Network} so discovery sockets bind
 *       explicitly to Wi-Fi even when cellular or a VPN is active.</li>
 *   <li>Reads the phone's Wi-Fi IPv4 address + prefix length for the directed subnet-sweep
 *       fallback when multicast is blocked/dropped.</li>
 *   <li>Acquires and releases a {@link WifiManager.MulticastLock} around the probe (guarded
 *       against missing permission).</li>
 * </ul>
 *
 * <p>Fully guarded — any failure degrades gracefully (returns null / no-op) and never throws into
 * the host app.
 */
final class DtWifiNet {

    final Network wifiNetwork;
    final String localIpv4;
    final int prefixLength;
    private WifiManager.MulticastLock multicastLock;

    private DtWifiNet(Network wifiNetwork, String localIpv4, int prefixLength) {
        this.wifiNetwork = wifiNetwork;
        this.localIpv4 = localIpv4;
        this.prefixLength = prefixLength;
    }

    /** Inspect current Wi-Fi network state. Returns an empty-fields instance if Wi-Fi is unavailable. */
    static DtWifiNet detect(Context ctx) {
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return new DtWifiNet(null, null, 0);

            Network[] nets = cm.getAllNetworks();
            if (nets == null) return new DtWifiNet(null, null, 0);

            for (Network net : nets) {
                if (net == null) continue;
                NetworkCapabilities caps = cm.getNetworkCapabilities(net);
                if (caps == null || !caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) continue;

                String ipv4 = null;
                int prefix = 0;
                LinkProperties lp = cm.getLinkProperties(net);
                if (lp != null) {
                    for (LinkAddress la : lp.getLinkAddresses()) {
                        InetAddress addr = la.getAddress();
                        if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                            ipv4 = addr.getHostAddress();
                            prefix = la.getPrefixLength();
                            break;
                        }
                    }
                }
                return new DtWifiNet(net, ipv4, prefix);
            }
        } catch (Throwable t) {
            DtLog.w("DtWifiNet.detect", t);
        }
        return new DtWifiNet(null, null, 0);
    }

    /** Acquire a non-reference-counted MulticastLock if permitted. Safe to call unconditionally. */
    void acquireMulticastLock(Context ctx) {
        try {
            WifiManager wm = (WifiManager) ctx.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wm == null) return;
            WifiManager.MulticastLock lock = wm.createMulticastLock("dt_ltkey_ocf");
            lock.setReferenceCounted(false);
            lock.acquire();
            this.multicastLock = lock;
        } catch (Throwable ignored) {
            // Missing CHANGE_WIFI_MULTICAST_STATE or restricted — unicast/sweep still works.
        }
    }

    void releaseMulticastLock() {
        try {
            WifiManager.MulticastLock lock = this.multicastLock;
            this.multicastLock = null;
            if (lock != null && lock.isHeld()) lock.release();
        } catch (Throwable ignored) {
        }
    }

    /** SocketBinder that binds UDP/TCP sockets to the active Wi-Fi Network when available. */
    DtCoap.SocketBinder socketBinder() {
        final Network net = this.wifiNetwork;
        if (net == null) return null;
        return new DtCoap.SocketBinder() {
            @Override public void bind(DatagramSocket sock) {
                try { net.bindSocket(sock); } catch (Throwable ignored) {}
            }
            @Override public void bind(Socket sock) {
                try { net.bindSocket(sock); } catch (Throwable ignored) {}
            }
        };
    }
}
