/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.SystemClock;
import android.util.Base64;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * The editor tools' AI files. Play services normally tells Photos' downloader which files exist; MicroG does not. The
 * same list is built into Photos, so it is handed to the downloader here, which then fetches them. Photos only asks for
 * some of the files a tool needs, so all of them are requested, on unmetered connections only (about 300 MB, once).
 */
@SuppressWarnings("unused")
public final class PhotosModels {
    /** The definitions' owner: field 6 (tag "2"), its length, then the package name. */
    private static final String STOCK_OWNER = "2\u001ecom.google.android.apps.photos";
    private static boolean registered;

    /** The switch: may the files also download on mobile data? Off until the user turns it on. */
    public static final String MOBILE = "photos_editor_mobile";

    private static volatile Object downloader;
    private static volatile List<String> groups;

    private PhotosModels() {}

    // These three are filled in by the patch: Photos' class that reads a file group definition, the number it is
    // built with, and the definitions themselves, base64, one per line.
    private static String parserClass() {
        return "";
    }

    private static int parserKind() {
        return 0;
    }

    private static String definitions() {
        return "";
    }

    /** Called when Photos creates its download manager. */
    public static synchronized void register(Object manager) {
        if (registered) return;
        registered = true;
        // Later and off the main thread: not inside the manager's constructor, where things are still being built, and
        // Photos refuses this work on the main thread.
        new Thread(() -> {
            SystemClock.sleep(2000);
            add(manager, parserClass(), parserKind(), definitions());
        }, "loki-editor-tools").start();
    }

    private static void add(Object manager, String parserClass, int parserKind, String definitions) {
        try {
            Constructor<?> constructor = Class.forName(parserClass).getDeclaredConstructor(int.class);
            constructor.setAccessible(true);
            Object parser = constructor.newInstance(parserKind);
            Method parse = null;
            for (Method method : parser.getClass().getMethods()) {
                Class<?>[] types = method.getParameterTypes();
                if (types.length == 1 && types[0] == byte[].class) parse = method;
            }
            if (parse == null) throw new NoSuchMethodException("parser of " + parserClass);

            Method add = null;
            List<String> names = new ArrayList<>();
            for (String definition : definitions.split("\n")) {
                byte[] bytes = owned(Base64.decode(definition, Base64.DEFAULT));
                Object group = parse.invoke(parser, (Object) bytes);
                if (add == null) add = adder(manager.getClass(), group.getClass());
                // Wait: a download can only be asked for once its group is in.
                ((Future<?>) add.invoke(manager, group)).get(30, TimeUnit.SECONDS);
                // A definition starts with its name: tag, length, text.
                names.add(new String(bytes, 2, bytes[1], StandardCharsets.UTF_8));
            }
            LokiLog.debug("editor tools: " + names.size() + " file groups registered");
            downloader = manager;
            groups = names;
            download();
        } catch (Throwable error) {
            LokiLog.note("editor tools: file groups not registered: " + error);
        }
    }

    /** The switch was turned on: ask again now instead of at the next start. */
    public static void allowedMobileData() {
        new Thread(() -> {
            try {
                download();
            } catch (Throwable error) {
                LokiLog.note("editor tools: files not requested: " + error);
            }
        }, "loki-editor-tools").start();
    }

    /** Fetches every group: on an unmetered connection, or on any connection when the user allowed it. */
    private static void download() throws Exception {
        Object manager = downloader;
        List<String> names = groups;
        if (manager == null || names == null) return;
        boolean anyNetwork = LokiSwitches.imoOff(MOBILE);
        Context context = (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
        if (!anyNetwork && !unmetered(context.getSystemService(ConnectivityManager.class))) {
            LokiLog.note("editor tools: files not requested, no unmetered connection");
            return;
        }
        for (Method method : manager.getClass().getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (types.length == 2 && types[0] == String.class && types[1] == boolean.class
                    && Future.class.isAssignableFrom(method.getReturnType())) {
                // The second argument is Photos' own "any network" download condition.
                for (String name : names) method.invoke(manager, name, anyNetwork);
                LokiLog.note("editor tools: " + names.size() + " file groups requested"
                        + (anyNetwork ? ", mobile data allowed" : ""));
                return;
            }
        }
        throw new NoSuchMethodException("download a file group");
    }

    /** True on unmetered Wi-Fi or Ethernet, also when a VPN on top of it calls itself metered. */
    private static boolean unmetered(ConnectivityManager network) {
        if (network.getActiveNetwork() == null) return false;
        if (!network.isActiveNetworkMetered()) return true;
        for (Network each : network.getAllNetworks()) {
            NetworkCapabilities it = network.getNetworkCapabilities(each);
            if (it != null && !it.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
                    && (it.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                    || it.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
                    && it.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    && it.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)) return true;
        }
        return false;
    }

    /**
     * The same definition owned by this copy's package: the downloader refuses, or never finishes, a group that
     * names another app, and a renamed copy is another app to it.
     */
    private static byte[] owned(byte[] definition) throws Exception {
        String own = (String) Class.forName("android.app.ActivityThread").getMethod("currentPackageName").invoke(null);
        String text = new String(definition, StandardCharsets.ISO_8859_1);
        return text.replace(STOCK_OWNER, "2" + (char) own.length() + own).getBytes(StandardCharsets.ISO_8859_1);
    }

    /** The manager's one method that takes a file group. */
    private static Method adder(Class<?> manager, Class<?> group) throws NoSuchMethodException {
        for (Method method : manager.getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (types.length == 1 && types[0] == group) return method;
        }
        throw new NoSuchMethodException("add " + group.getName());
    }
}
