/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/maps/src/main/java/app/zaxor/extension/maps/MapsRegionAndProxy.java
// Java / Android API 26+ / 100% Clean-Room Map Region/Locale Override & Per-App Java HTTP/SOCKS5 Proxy Router

package app.zaxor.extension.maps;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 100% clean-room KazeXor Map Region (ISO-3166-1 alpha-2) Locale override and per-app Java
 * HTTP/SOCKS5 {@link ProxySelector} router (zero root, automatic loopback bypass, Master Pause safe).
 */
public final class MapsRegionAndProxy {
    public static final String[] SUPPORTED_REGIONS = {
        "", "VN", "US", "JP", "SG", "KR", "GB", "DE", "FR", "AU", "CA"
    };

    private static volatile ProxySelector originalSelector;
    private static volatile boolean selectorInstalled;
    private static volatile Locale originalDefaultLocale;

    private MapsRegionAndProxy() {}

    /** Applies optional clean-room ISO-2 country region override to process Locale. */
    public static void applyRegionOverride() {
        if (originalDefaultLocale == null) {
            originalDefaultLocale = Locale.getDefault();
        }
        if (!ZaxorMapsPrefs.regionProxyPatched() || ZaxorMapsPrefs.isMasterPaused()) {
            if (originalDefaultLocale != null) {
                Locale.setDefault(originalDefaultLocale);
            }
            return;
        }
        String code = ZaxorMapsPrefs.MAP_REGION_CODE;
        if (code == null || code.isEmpty() || !ZaxorMapsPrefs.isValidMapRegion(code)) {
            if (originalDefaultLocale != null) {
                Locale.setDefault(originalDefaultLocale);
            }
            return;
        }
        try {
            Locale base = originalDefaultLocale != null ? originalDefaultLocale : Locale.getDefault();
            Locale override = new Locale(base.getLanguage(), code);
            Locale.setDefault(override);
            ZaxorMapsPrefs.recordHit("region_override." + code);
        } catch (Throwable ignored) {}
    }

    /** Installs or updates the clean-room process-local Java ProxySelector with loopback bypass. */
    public static synchronized void syncJavaProxySelector() {
        if (originalSelector == null) {
            originalSelector = ProxySelector.getDefault();
        }
        boolean active = ZaxorMapsPrefs.regionProxyPatched()
                && !ZaxorMapsPrefs.isMasterPaused()
                && !"DIRECT".equals(ZaxorMapsPrefs.JAVA_PROXY_TYPE)
                && isValidProxyEndpoint(ZaxorMapsPrefs.JAVA_PROXY_HOST, ZaxorMapsPrefs.JAVA_PROXY_PORT);
        if (!active) {
            if (selectorInstalled && originalSelector != null) {
                ProxySelector.setDefault(originalSelector);
                selectorInstalled = false;
            }
            return;
        }
        final Proxy.Type proxyType = "SOCKS".equals(ZaxorMapsPrefs.JAVA_PROXY_TYPE)
                ? Proxy.Type.SOCKS
                : Proxy.Type.HTTP;
        final String host = ZaxorMapsPrefs.JAVA_PROXY_HOST;
        final int port = ZaxorMapsPrefs.JAVA_PROXY_PORT;
        final ProxySelector fallback = originalSelector;

        ProxySelector.setDefault(new ProxySelector() {
            @Override
            public List<Proxy> select(URI uri) {
                if (uri == null || isLoopbackHost(uri.getHost())) {
                    return Collections.singletonList(Proxy.NO_PROXY);
                }
                try {
                    return Collections.singletonList(new Proxy(proxyType, InetSocketAddress.createUnresolved(host, port)));
                } catch (Throwable t) {
                    return fallback != null ? fallback.select(uri) : Collections.singletonList(Proxy.NO_PROXY);
                }
            }

            @Override
            public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
                if (fallback != null) {
                    fallback.connectFailed(uri, sa, ioe);
                }
            }
        });
        selectorInstalled = true;
        ZaxorMapsPrefs.recordHit("java_proxy.installed");
    }

    public static boolean isValidProxyEndpoint(String host, int port) {
        if (host == null || port <= 0 || port > 65535) return false;
        String h = host.trim();
        if (h.isEmpty() || h.length() > 128) return false;
        for (int i = 0; i < h.length(); i++) {
            char c = h.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '.' || c == '-' || c == ':';
            if (!ok) return false;
        }
        return true;
    }

    public static boolean isLoopbackHost(String host) {
        if (host == null || host.isEmpty()) return true;
        String low = host.trim().toLowerCase(Locale.ROOT);
        return "localhost".equals(low) || "127.0.0.1".equals(low) || "::1".equals(low) || "[::1]".equals(low);
    }

    public static void showConfigDialog(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (MapsAppLock.isLockedOrUnauthenticated(activity)) return;
        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(14 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);

        TextView lblRegion = new TextView(activity);
        lblRegion.setText(vi ? "Mã vùng bản đồ ISO-2 (để trống = Tự động, vd: VN, US, JP):"
                : "Map Region ISO-2 code (blank = Auto, e.g. VN, US, JP):");
        box.addView(lblRegion);

        final EditText regionEt = new EditText(activity);
        regionEt.setText(ZaxorMapsPrefs.MAP_REGION_CODE);
        regionEt.setHint("VN / US / JP / SG");
        box.addView(regionEt);

        TextView lblProxy = new TextView(activity);
        lblProxy.setText(vi ? "Proxy Java HTTP/SOCKS5 (ví dụ Orbot: 127.0.0.1 : 8118, để trống = Tắt):"
                : "Java HTTP/SOCKS5 Proxy (e.g. Orbot 127.0.0.1 : 8118, blank = Direct):");
        box.addView(lblProxy);

        final EditText typeEt = new EditText(activity);
        typeEt.setText(ZaxorMapsPrefs.JAVA_PROXY_TYPE);
        typeEt.setHint("DIRECT / HTTP / SOCKS");
        box.addView(typeEt);

        final EditText hostEt = new EditText(activity);
        hostEt.setText(ZaxorMapsPrefs.JAVA_PROXY_HOST);
        hostEt.setHint("127.0.0.1");
        box.addView(hostEt);

        final EditText portEt = new EditText(activity);
        portEt.setInputType(InputType.TYPE_CLASS_NUMBER);
        if (ZaxorMapsPrefs.JAVA_PROXY_PORT > 0) portEt.setText(String.valueOf(ZaxorMapsPrefs.JAVA_PROXY_PORT));
        portEt.setHint("8118");
        box.addView(portEt);

        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(vi ? "Vùng Bản Đồ & Proxy HTTP/SOCKS5" : "Map Region & HTTP/SOCKS5 Proxy")
                .setView(box)
                .setPositiveButton(vi ? "Áp Dụng" : "Apply", (d, w) -> {
                    String reg = regionEt.getText().toString().trim().toUpperCase(Locale.ROOT);
                    if (!ZaxorMapsPrefs.isValidMapRegion(reg)) reg = "";
                    String type = ZaxorMapsPrefs.normalizeProxyType(typeEt.getText().toString());
                    String host = hostEt.getText().toString().trim();
                    int port = 0;
                    try {
                        port = ZaxorMapsPrefs.clampPort(Integer.parseInt(portEt.getText().toString().trim()));
                    } catch (NumberFormatException ignored) {}
                    if (!isValidProxyEndpoint(host, port)) {
                        type = "DIRECT";
                        host = "";
                        port = 0;
                    }
                    ZaxorMapsPrefs.setString(activity, ZaxorMapsPrefs.KEY_MAP_REGION_CODE, reg);
                    ZaxorMapsPrefs.setString(activity, ZaxorMapsPrefs.KEY_JAVA_PROXY_TYPE, type);
                    ZaxorMapsPrefs.setString(activity, ZaxorMapsPrefs.KEY_JAVA_PROXY_HOST, host);
                    ZaxorMapsPrefs.setInt(activity, ZaxorMapsPrefs.KEY_JAVA_PROXY_PORT, port);
                    applyRegionOverride();
                    syncJavaProxySelector();
                    Toast.makeText(activity,
                            vi ? "Đã cập nhật Vùng/Proxy!" : "Updated Region & Proxy!",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .create();
        MapsWindowSecurity.secureDialog(activity, dlg);
        dlg.show();
    }
}
