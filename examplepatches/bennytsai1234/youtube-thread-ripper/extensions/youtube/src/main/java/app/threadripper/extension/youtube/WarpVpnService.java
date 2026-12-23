package app.threadripper.extension.youtube;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.VpnService;
import android.util.LruCache;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;
import android.system.StructPollfd;

import java.io.FileDescriptor;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.channels.DatagramChannel;

/** Route only this app, and only after WARP forwards a resolver query. */
@SuppressWarnings("unused")
public final class WarpVpnService extends VpnService {
    private static final int MTU = 1280; // WARP's MTU (wgcf, the 1.1.1.1 app)
    /**
     * Not WARP's address: YouTube refuses about a third of WARP's IPv6 exits (docs/measurements.md),
     * so only IPv4 goes through. With a unique local source address the system resolver puts IPv4
     * first (RFC 6724, labels), and {@link StrayFlows} refuses whatever still tries IPv6. Without
     * any IPv6 on the interface Android would block it silently, and connections opened before the
     * VPN came up would hang until their timeout.
     */
    private static final String REFUSED_V6 = "fd74:7212::2";

    private static volatile WarpVpnService instance;
    /** Times Android took the VPN away (the user, or another VPN app). */
    private static volatile int revocations;

    private ParcelFileDescriptor tun;
    private WireGuard wireGuard;
    // Never reuse a different network's mapping. Consume a hint only once so a refusal
    // or occupied port immediately falls back to a fresh system-assigned port.
    private static final LruCache<Network, Integer> ports = new LruCache<>(2);
    private Network route;
    private Thread starter;
    private boolean stopped;

    static void start(Context context) {
        context.startService(new Intent(context, WarpVpnService.class));
    }

    static void stop() {
        WarpVpnService s = instance;
        if (s != null) s.shutdown();
    }

    static boolean running() {
        WarpVpnService s = instance;
        return s != null && s.active();
    }

    static boolean connected() {
        WarpVpnService s = instance;
        if (s == null) return false;
        synchronized (s) {
            return !s.stopped && s.tun != null && s.wireGuard != null && s.wireGuard.connected();
        }
    }

    static boolean dropFailedPath() {
        WarpVpnService s = instance;
        if (s == null) return false;
        synchronized (s) {
            if (s.tun == null || s.wireGuard == null || !s.wireGuard.unresponsive()) return false;
            s.shutdown();
            return true;
        }
    }

    static boolean routeChanged(ConnectivityManager cm) {
        WarpVpnService s = instance;
        if (s == null) return false;
        synchronized (s) {
            if (s.tun == null || s.route == null) return false;
            android.net.NetworkCapabilities old = cm.getNetworkCapabilities(s.route);
            if (old == null) return true;
            // The active network is our own VPN. Its transports reflect the current uplink.
            Network active = cm.getActiveNetwork();
            android.net.NetworkCapabilities caps = active == null ? null : cm.getNetworkCapabilities(active);
            if (caps == null) return false;
            int wifi = android.net.NetworkCapabilities.TRANSPORT_WIFI;
            int cell = android.net.NetworkCapabilities.TRANSPORT_CELLULAR;
            return (old.hasTransport(wifi) && caps.hasTransport(cell) && !caps.hasTransport(wifi))
                    || (old.hasTransport(cell) && caps.hasTransport(wifi) && !caps.hasTransport(cell));
        }
    }

    static int revocations() {
        return revocations;
    }

    private synchronized boolean active() {
        return !stopped && (starter != null || wireGuard != null);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!Warp.requested()) {
            stopSelf(startId);
            return START_NOT_STICKY;
        }
        instance = this;
        synchronized (this) {
            stopped = false;
            if (starter == null && wireGuard == null) {
                starter = new Thread(this::connect, "TR-WARP-start");
                starter.start();
            }
        }
        return START_NOT_STICKY;
    }

    private void connect() {
        try {
            WarpAccount account = WarpAccount.get(this);
            InetSocketAddress peer = new InetSocketAddress(InetAddress.getByName(account.endpointHost), account.endpointPort);
            Builder b = new Builder()
                    .setSession("Thread Ripper WARP")
                    .setMtu(MTU)
                    .addAddress(account.v4, 32)
                    .addRoute("0.0.0.0", 0)
                    .addDnsServer("1.1.1.1")
                    .addDnsServer("1.0.0.1")
                    .addAddress(REFUSED_V6, 128)
                    .addRoute("::", 0)
                    .addAllowedApplication(getPackageName());
            // VPNs count as metered by default from Android 10; the app would treat Wi-Fi as metered.
            if (Build.VERSION.SDK_INT >= 29) b.setMetered(false);
            ConnectivityManager cm = getSystemService(ConnectivityManager.class);
            Network initial = cm.getActiveNetwork();
            Tun device = new Tun(new StrayFlows(account.v4));
            WireGuard client;
            synchronized (this) {
                if (stopped) return;
                route = initial;
                client = new WireGuard(account.privateKey, account.peerPublicKey, peer, device,
                        p -> {
                            DatagramChannel ch = DatagramChannel.open();
                            try {
                                if (!protect(ch.socket())) throw new IOException("protect failed");
                                Integer port = initial == null ? null : ports.remove(initial);
                                if (port != null) {
                                    try {
                                        ch.socket().bind(new InetSocketAddress(port));
                                    } catch (java.net.SocketException ignored) {
                                        // connect will auto-bind if another app now uses this port.
                                    }
                                }
                                return ch.connect(p);
                            } catch (IOException | RuntimeException failure) {
                                ch.close();
                                throw failure;
                            }
                        });
                wireGuard = client;
                client.start();
            }
            // Do not route any app traffic into an unverified tunnel, including on retries.
            boolean ready = client.verifyPath(InetAddress.getByName(account.v4).getAddress());
            synchronized (this) {
                if (stopped || client != wireGuard) return;
                if (!ready || !Warp.requested() || initial == null || !initial.equals(cm.getActiveNetwork())
                        || Warp.otherVpnActive(this)) {
                    shutdown();
                    return;
                }
                tun = b.establish();
                if (tun == null) {
                    shutdown();
                    return;
                }
                device.attach(tun.getFileDescriptor());
            }
            Log.i("WARP: VPN up");
        } catch (Exception ex) {
            Log.e("WARP: start failure", ex);
            shutdown();
        } finally {
            synchronized (this) {
                starter = null;
            }
        }
    }

    private synchronized void shutdown() {
        stopped = true;
        boolean wasUp = tun != null;
        if (wireGuard != null) {
            int port = wireGuard.connectedPort();
            if (wasUp && !wireGuard.unresponsive() && route != null && port > 0) ports.put(route, port);
            wireGuard.stop();
            wireGuard = null;
        }
        if (tun != null) {
            try {
                synchronized (tun.getFileDescriptor()) {
                    tun.close();
                }
            } catch (IOException ignored) {
            }
            tun = null;
        }
        if (wasUp) Log.i("WARP: VPN down");
        stopSelf();
    }

    @Override
    public void onRevoke() {
        // Another VPN took over, or the user turned it off in system settings.
        revocations++;
        shutdown();
        super.onRevoke();
    }

    @Override
    public void onDestroy() {
        shutdown();
        if (instance == this) instance = null;
        super.onDestroy();
    }

    /**
     * The VPN interface; non-blocking (establish() default), polled while idle. IPv6 and packets
     * from connections opened before the tunnel came up go to {@link StrayFlows} first.
     */
    private static final class Tun implements WireGuard.Tun {
        private volatile FileDescriptor fd;
        private final StrayFlows stray;
        private final StructPollfd[] poll = {new StructPollfd()};

        Tun(StrayFlows stray) {
            this.stray = stray;
        }

        synchronized void attach(FileDescriptor fd) {
            poll[0].fd = fd;
            poll[0].events = (short) OsConstants.POLLIN;
            this.fd = fd;
            notifyAll();
        }

        @Override
        public int read(byte[] buf) throws IOException {
            if (fd == null) {
                synchronized (this) {
                    try {
                        while (fd == null) wait();
                    } catch (InterruptedException stopped) {
                        return 0;
                    }
                }
            }
            stray.tick();
            try {
                int n = Os.read(fd, buf, 0, buf.length);
                return stray.handle(buf, n, this::writeQuietly) ? 0 : n;
            } catch (ErrnoException ex) {
                if (ex.errno != OsConstants.EAGAIN) throw new IOException(ex);
            }
            try {
                Os.poll(poll, 500);
            } catch (ErrnoException ex) {
                if (ex.errno != OsConstants.EINTR) throw new IOException(ex);
            }
            return 0;
        }

        private void writeQuietly(byte[] buf, int off, int len) {
            try {
                write(buf, off, len);
            } catch (IOException ex) {
                Log.e("WARP: answer failure", ex);
            }
        }

        @Override
        public void write(byte[] buf, int off, int len) throws IOException {
            if (fd == null) return;
            try {
                // A final packet may arrive while Android hands the VPN to another app.
                synchronized (fd) {
                    if (fd.valid()) Os.write(fd, buf, off, len);
                }
            } catch (ErrnoException ex) {
                // A full interface queue drops the packet, as a network would.
                if (ex.errno != OsConstants.EAGAIN) throw new IOException(ex);
            }
        }
    }
}
