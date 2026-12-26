/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 */
package me.toidicakhia.extension.warp;

import android.content.Context;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Resolves custom DoH/DoT resolver hostnames through the active non-VPN network.
 * While the VPN is up, the system resolver uses this app's own tun interface and
 * cannot reach the upstream resolver until the hostname is already resolved.
 */
public final class WarpDnsResolver {
    private static volatile Context appContext;

    private WarpDnsResolver() {
    }

    public static void attach(Context context) {
        if (context == null) {
            return;
        }
        Context application = context.getApplicationContext();
        appContext = application != null ? application : context;
    }

    public static List<InetAddress> resolve(String host) {
        InetAddress[] addresses = resolveArray(host);
        if (addresses == null || addresses.length == 0) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(addresses));
    }

    public static InetAddress resolveOne(String host) {
        InetAddress[] addresses = resolveArray(host);
        if (addresses != null && addresses.length > 0) {
            return addresses[0];
        }
        return null;
    }

    private static InetAddress[] resolveArray(String host) {
        if (host == null || host.trim().isEmpty()) {
            return null;
        }
        String name = host.trim();
        InetAddress[] addresses = resolveOnUnderlyingNetwork(name);
        if (addresses != null && addresses.length > 0) {
            return addresses;
        }
        try {
            return InetAddress.getAllByName(name);
        } catch (UnknownHostException ignored) {
            return null;
        }
    }

    private static InetAddress[] resolveOnUnderlyingNetwork(String host) {
        Context context = appContext;
        if (context == null) {
            return null;
        }
        ConnectivityManager manager;
        try {
            manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        } catch (RuntimeException ignored) {
            return null;
        }
        if (manager == null) {
            return null;
        }
        Network[] networks;
        try {
            networks = manager.getAllNetworks();
        } catch (RuntimeException ignored) {
            return null;
        }
        if (networks == null) {
            return null;
        }
        for (Network network : networks) {
            if (network == null) {
                continue;
            }
            NetworkCapabilities capabilities;
            try {
                capabilities = manager.getNetworkCapabilities(network);
            } catch (RuntimeException ignored) {
                continue;
            }
            if (capabilities == null
                    || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
                    || !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                continue;
            }
            try {
                InetAddress[] addresses = network.getAllByName(host);
                if (addresses != null && addresses.length > 0) {
                    return addresses;
                }
            } catch (UnknownHostException ignored) {
                // Try the next underlying network.
            } catch (RuntimeException ignored) {
                // Try the next underlying network.
            }
        }
        return null;
    }
}
