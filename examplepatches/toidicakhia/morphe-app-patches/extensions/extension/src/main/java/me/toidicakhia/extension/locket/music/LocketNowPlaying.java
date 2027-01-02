/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Feeds the active media session of other music apps into Locket's Now Playing music caption.

package me.toidicakhia.extension.locket.music;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.concurrent.CopyOnWriteArrayList;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

@SuppressWarnings("unused")
public final class LocketNowPlaying {

    private static final String TAG = "LocketNowPlaying";

    public static final class Track {
        public final String packageName;
        public final String title;
        public final String artist;
        public final String album;
        public final String artUri;
        public final boolean playing;

        public Track(String packageName, String title, String artist, String album, String artUri,
                boolean playing) {
            this.packageName = packageName == null ? "" : packageName;
            this.title = title == null ? "" : title;
            this.artist = artist == null ? "" : artist;
            this.album = album == null ? "" : album;
            this.artUri = artUri == null ? "" : artUri;
            this.playing = playing;
        }

        String key() {
            return packageName + '|' + title + '|' + artist + '|' + album + '|' + artUri + '|' + playing;
        }

        boolean hasText() {
            return !title.isEmpty() || !artist.isEmpty();
        }
    }

    private static final class MainHandlerHolder {
        static final Handler INSTANCE = new Handler(Looper.getMainLooper());
    }

    private static final CopyOnWriteArrayList<Runnable> LISTENERS = new CopyOnWriteArrayList<>();
    private static final Object LOCK = new Object();

    private static volatile Track currentTrack;
    private static volatile Object stockWrapper;
    private static volatile Object stockFlow;
    private static volatile Object customFlow;
    private static volatile Object customWrapper;
    private static volatile Object savedStockState;
    private static volatile Object lastCustomState;
    private static volatile String overrideKey = "";
    private static volatile boolean overrideActive;

    private LocketNowPlaying() {}

    public static void addListener(Runnable listener) {
        if (listener != null && !LISTENERS.contains(listener)) {
            LISTENERS.add(listener);
        }
    }

    private static void notifyListeners() {
        for (Runnable listener : LISTENERS) {
            try {
                listener.run();
            } catch (Throwable ignored) {
            }
        }
    }

    /** Hook: MainActivity.onResume. */
    public static void onResume() {
        refreshPreferencesAndPermission();
        runOnMain(LocketNowPlaying::applyCurrentTrack);
    }

    public static void refresh(Context context) {
        if (context != null) {
            LocketPreferences.init(context);
        }
        refreshPreferencesAndPermission();
        runOnMain(LocketNowPlaying::applyCurrentTrack);
    }

    private static void refreshPreferencesAndPermission() {
        if (!LocketSettings.NOW_PLAYING.isActive()) {
            return;
        }
        Context context = LocketPreferences.getAppContext();
        if (context == null) {
            return;
        }
        if (!LocketMediaListenerService.isGranted(context)) {
            onTrackChanged(null);
            return;
        }
        LocketMediaListenerService.queryAsync(context);
    }

    public static void onTrackChanged(Track track) {
        Track previous = currentTrack;
        if (track == null ? previous == null : previous != null && track.key().equals(previous.key())) {
            return;
        }
        currentTrack = track;
        if (track != null) {
            LocketLogger.d(TAG, "Detected media session: " + track.packageName + " / " + track.title
                    + " - " + track.artist);
        }
        notifyListeners();
        runOnMain(LocketNowPlaying::applyCurrentTrack);
    }

    public static String currentTitle() {
        Track track = activeTrack();
        return track == null ? "" : track.title;
    }

    public static String currentArtist() {
        Track track = activeTrack();
        return track == null ? "" : track.artist;
    }

    public static String currentAlbum() {
        Track track = activeTrack();
        return track == null ? "" : track.album;
    }

    public static Track currentTrackForTest() {
        return currentTrack;
    }

    private static Track activeTrack() {
        if (!LocketSettings.NOW_PLAYING.isActive()) {
            return null;
        }
        return currentTrack;
    }

    private static void runOnMain(Runnable action) {
        try {
            MainHandlerHolder.INSTANCE.post(action);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Main handler unavailable", error);
        }
    }

    /**
     * Hook: Laca.g() returns the music caption StateFlow wrapper. While another app's
     * media session is active, hand Compose our own wrapper backed by the injected state;
     * otherwise return the stock wrapper unchanged.
     */
    public static Object overrideWrapper(Object stock) {
        if (stock == null) {
            return null;
        }
        try {
            synchronized (LOCK) {
                if (stockWrapper != stock) {
                    stockWrapper = stock;
                    stockFlow = null;
                    customFlow = null;
                    customWrapper = null;
                    savedStockState = null;
                    lastCustomState = null;
                    overrideKey = "";
                    overrideActive = false;
                }
                Track track = activeTrack();
                if (track == null || !track.hasText()) {
                    deactivateOverrideLocked();
                    return stock;
                }
                Object flow = ensureStockFlowLocked(stock);
                if (flow == null) {
                    return stock;
                }
                String key = track.key();
                if (overrideActive && customFlow != null && customWrapper != null
                        && key.equals(overrideKey)) {
                    return customWrapper;
                }
                Object stockState = readState(flow);
                if (stockState == lastCustomState && savedStockState != null) {
                    stockState = savedStockState;
                }
                Object custom = buildState(stockState, track);
                if (customFlow == null) {
                    customFlow = createFlow(custom);
                    customWrapper = createWrapper(customFlow);
                } else {
                    writeState(customFlow, custom);
                }
                if (!overrideActive && savedStockState == null) {
                    savedStockState = stockState;
                }
                writeState(flow, custom);
                lastCustomState = custom;
                overrideKey = key;
                overrideActive = true;
                return customWrapper;
            }
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Could not wrap music caption state", error);
            return stock;
        }
    }

    private static void applyCurrentTrack() {
        synchronized (LOCK) {
            try {
                Object flow = stockFlow;
                if (flow == null) {
                    return;
                }
                Track track = activeTrack();
                if (track == null || !track.hasText()) {
                    deactivateOverrideLocked();
                    return;
                }
                String key = track.key();
                if (overrideActive && customFlow != null && key.equals(overrideKey)) {
                    return;
                }
                Object stockState = readState(flow);
                if (stockState == lastCustomState && savedStockState != null) {
                    stockState = savedStockState;
                }
                Object custom = buildState(stockState, track);
                if (customFlow == null) {
                    customFlow = createFlow(custom);
                    customWrapper = createWrapper(customFlow);
                } else {
                    writeState(customFlow, custom);
                }
                if (!overrideActive && savedStockState == null) {
                    savedStockState = stockState;
                }
                writeState(flow, custom);
                lastCustomState = custom;
                overrideKey = key;
                overrideActive = true;
                LocketLogger.d(TAG, "Using media session now playing: " + track.title + " - " + track.artist);
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Could not apply now playing track", error);
            }
        }
    }

    private static void deactivateOverrideLocked() {
        if (!overrideActive && customFlow == null) {
            return;
        }
        try {
            Object flow = stockFlow;
            Object currentStock = flow == null ? null : readState(flow);
            Object restored = currentStock != null && currentStock != lastCustomState
                    ? currentStock : savedStockState;
            if (flow != null && restored != null && currentStock == lastCustomState) {
                writeState(flow, restored);
            }
            if (customFlow != null && restored != null) {
                writeState(customFlow, restored);
            }
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Could not restore music caption state", error);
        }
        lastCustomState = null;
        overrideActive = false;
        overrideKey = "";
        savedStockState = null;
    }

    private static Object ensureStockFlowLocked(Object stock) {
        if (stockFlow != null) {
            return stockFlow;
        }
        try {
            ReflectField field = Reflect.findField(stock.getClass(), "a");
            if (field == null) {
                return null;
            }
            Object flow = field.get(stock);
            if (flow != null) {
                stockFlow = flow;
            }
            return flow;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "No stock music caption flow", error);
            return null;
        }
    }

    private static Object readState(Object flow) throws Exception {
        ReflectMethod getter = Reflect.findMethod(flow.getClass(), "getValue");
        return getter == null ? null : getter.invoke(flow);
    }

    private static void writeState(Object flow, Object value) throws Exception {
        ReflectMethod setter = Reflect.findMethod(flow.getClass(), "l", Object.class);
        if (setter == null) {
            setter = Reflect.findMethod(flow.getClass(), "setValue", Object.class);
        }
        if (setter == null) {
            setter = Reflect.findMethod(flow.getClass(), "e", Object.class);
        }
        if (setter == null) {
            throw new IllegalStateException("No StateFlow setter on " + flow.getClass().getName());
        }
        setter.invoke(flow, value);
    }

    private static Object createFlow(Object initial) throws Exception {
        Class<?> bweClass = Reflect.loadClass("bwe");
        ReflectConstructor constructor = Reflect.constructor(bweClass, Object.class);
        return constructor.newInstance(initial);
    }

    private static Object createWrapper(Object flow) throws Exception {
        Class<?> zhcClass = Reflect.loadClass("zhc");
        ReflectConstructor constructor = Reflect.constructor(zhcClass, flow.getClass());
        return constructor.newInstance(flow);
    }

    private static Object buildState(Object base, Track track) throws Exception {
        Class<?> locaClass = Reflect.loadClass("oca");
        Class<?> bteClass = Reflect.loadClass("bte");
        Class<?> pcaClass = Reflect.loadClass("pca");
        Class<?> jseClass = Reflect.loadClass("jse");

        ReflectConstructor locaCtor = Reflect.constructor(locaClass,
                String.class, String.class, String.class, String.class, String.class, String.class,
                java.util.List.class);
        String art = track.artUri.startsWith("http://") || track.artUri.startsWith("https://")
                ? track.artUri : "";
        Object loca = locaCtor.newInstance(
                track.title,
                track.artist,
                track.album,
                art,
                "",
                "",
                Collections.emptyList());

        ReflectField connectedField = Reflect.findField(bteClass, "c");
        Object connected = connectedField == null ? Reflect.enumConstantByName(bteClass, "CONNECTED")
                : connectedField.getStatic();
        if (connected == null) {
            connected = Reflect.enumConstantByName(bteClass, "CONNECTED");
        }
        if (connected == null) {
            throw new IllegalStateException("bte.CONNECTED unavailable");
        }

        int counter = 0;
        if (base != null) {
            try {
                ReflectField g = Reflect.findField(base.getClass(), "g");
                if (g != null) {
                    counter = g.getInt(base);
                }
            } catch (Throwable ignored) {
            }
        }
        ReflectConstructor pcaCtor = Reflect.constructor(pcaClass,
                bteClass, locaClass, boolean.class, boolean.class, jseClass, boolean.class, int.class);
        // pca.c is the loading flag and pca.d is unavailable; both must be false for SONG rendering.
        return pcaCtor.newInstance(
                connected,
                loca,
                Boolean.FALSE,
                Boolean.FALSE,
                (Object) null,
                Boolean.FALSE,
                Integer.valueOf(counter));
    }

    public static boolean isNotificationAccessGranted(Context context) {
        if (context == null) {
            return false;
        }
        try {
            return LocketMediaListenerService.isGranted(context);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void openNotificationAccessSettings(Context context) {
        if (context == null) {
            return;
        }
        try {
            Intent intent = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Could not open notification access settings", error);
        }
    }

    static void setTrackForTest(Track track) {
        currentTrack = track;
    }

    static void resetForTest() {
        currentTrack = null;
        stockWrapper = null;
        stockFlow = null;
        customFlow = null;
        customWrapper = null;
        savedStockState = null;
        lastCustomState = null;
        overrideKey = "";
        overrideActive = false;
    }
}
