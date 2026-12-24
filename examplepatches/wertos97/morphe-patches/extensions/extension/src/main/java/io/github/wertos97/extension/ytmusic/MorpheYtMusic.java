package io.github.wertos97.extension.ytmusic;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Makes Waze's Audio Extension SDK accept the Morphe-repackaged YouTube Music
 * (package app.morphe.android.apps.youtube.music) by adding an alias entry
 * cloned from the official YouTube Music partner entry.
 */
public final class MorpheYtMusic {
    private static final String TAG = "YtMusicMorphe";
    private static final String ORIGINAL_PACKAGE = "com.google.android.apps.youtube.music";
    private static final String MORPHE_PACKAGE = "app.morphe.android.apps.youtube.music";
    private static final String AA_LIBRARY_PLAYLISTS = "morphe-aa-library://collection/PLAYLISTS";
    private static final String AA_LIBRARY_LAST_PLAYED = "morphe-aa-library://collection/LAST_PLAYED";
    private static final String AA_SPEED_DIAL = "morphe:aa:speed-dial";
    // Audio SDK, transport, browse and playback controls (same scope as Waze's official YT Music entry).
    private static final int FALLBACK_SCOPE = 0x200007;
    // Waze hides an uninstalled partner when either of the top scope bits is set
    // (aw.h: avVar.g(context) || (z && !aw.v(scope))). This keeps the alias out of the
    // "install audio app" list until Morphe YouTube Music is actually installed.
    private static final int INSTALLED_ONLY_FLAG = 0x40000000;

    private static boolean loggedPartners;
    private static Field partnerMapField;
    private static Constructor<?> partnerConstructor;
    private static Constructor<?> mediaDescriptionConstructor;
    private static Constructor<?> mediaItemConstructor;

    private MorpheYtMusic() {
    }

    public static void ensureAlias() {
        try {
            Object mapObject = getPartnerMapField().get(null);
            if (!(mapObject instanceof Map)) return;
            Map map = (Map) mapObject;
            synchronized (map) {
                if (!loggedPartners) {
                    loggedPartners = true;
                    Log.i(TAG, "partner packages: " + map.keySet());
                }
                if (map.containsKey(MORPHE_PACKAGE)) return;
                Object original = map.get(ORIGINAL_PACKAGE);
                String appName = "YouTube Music (Morphe)";
                int scope = FALLBACK_SCOPE;
                if (original != null) {
                    try {
                        String originalName = (String) readField(original, "b");
                        if (originalName != null && !originalName.trim().isEmpty()) {
                            appName = originalName + " (Morphe)";
                        }
                        Object scopeValue = readField(original, "c");
                        if (scopeValue instanceof Number) scope = ((Number) scopeValue).intValue();
                        // Do not copy installUrl (field "d"): it points at stock YouTube Music
                        // in Play Store, not at the Morphe-repackaged app.
                    } catch (Throwable t) {
                        Log.w(TAG, "could not copy YouTube Music partner metadata", t);
                    }
                }
                scope |= INSTALLED_ONLY_FLAG;
                Object alias = getPartnerConstructor().newInstance(MORPHE_PACKAGE, appName, scope, null);
                map.put(MORPHE_PACKAGE, alias);
                Log.i(TAG, "added alias " + MORPHE_PACKAGE + " name=" + appName
                        + " scope=0x" + Integer.toHexString(scope)
                        + " original=" + (original != null));
            }
        } catch (Throwable t) {
            Log.e(TAG, "ensureAlias failed", t);
        }
    }

    private static Field getPartnerMapField() throws Exception {
        Field field = partnerMapField;
        if (field == null) {
            Class<?> awClass = Class.forName("com.waze.sdk.aw");
            field = awClass.getDeclaredField("d");
            field.setAccessible(true);
            partnerMapField = field;
        }
        return field;
    }

    private static Constructor<?> getPartnerConstructor() throws Exception {
        Constructor<?> ctor = partnerConstructor;
        if (ctor == null) {
            Class<?> avClass = Class.forName("com.waze.sdk.av");
            ctor = avClass.getDeclaredConstructor(
                    String.class, String.class, int.class, String.class);
            ctor.setAccessible(true);
            partnerConstructor = ctor;
        }
        return ctor;
    }

    /**
     * Waze's MediaBrowser root callback asks the audio app for root items. YT Music returns an
     * empty list for unknown clients such as com.waze, so Waze shows "No playlists found".
     * For Morphe YouTube Music (whose bundled Morphe Android Auto patch handles these custom
     * media ids), replace the root list with browsable groups that resolve to real YT Music
     * phone-browse content: library playlists, recently played and "Listen again".
     */
    public static List rewriteRootItems(Object callback, List original) {
        try {
            if (!isMorpheBrowserClient(callback)) return original;
            List items = new ArrayList(3);
            items.add(makeBrowsable("Playlists", AA_LIBRARY_PLAYLISTS));
            items.add(makeBrowsable("Recently played", AA_LIBRARY_LAST_PLAYED));
            items.add(makeBrowsable("Listen again", AA_SPEED_DIAL));
            Log.i(TAG, "media browser root rewritten: playlists, recently played, listen again");
            return items;
        } catch (Throwable t) {
            Log.e(TAG, "rewriteRootItems failed", t);
            return original;
        }
    }

    private static boolean isMorpheBrowserClient(Object callback) throws Exception {
        for (Field field : callback.getClass().getDeclaredFields()) {
            if (!field.getType().getName().equals("com.waze.sdk.a.i")) continue;
            field.setAccessible(true);
            Object client = field.get(callback);
            if (client == null) return false;
            for (Field clientField : client.getClass().getDeclaredFields()) {
                if (clientField.getType() != String.class) continue;
                clientField.setAccessible(true);
                if (MORPHE_PACKAGE.equals(clientField.get(client))) return true;
            }
        }
        return false;
    }

    private static Object makeBrowsable(String title, String mediaId) throws Exception {
        // Waze's support-v4 MediaDescriptionCompat has a package-private 8-arg constructor;
        // its Builder (android.support.v4.media.n) has no constructor at all in DEX (R8 calls
        // Object.<init> directly), so reflection cannot instantiate the builder.
        Class<?> descriptionClass = Class.forName("android.support.v4.media.MediaDescriptionCompat");
        Constructor<?> descCtor = mediaDescriptionConstructor;
        if (descCtor == null) {
            descCtor = descriptionClass.getDeclaredConstructor(
                    String.class, CharSequence.class, CharSequence.class, CharSequence.class,
                    Bitmap.class, Uri.class, Bundle.class, Uri.class);
            descCtor.setAccessible(true);
            mediaDescriptionConstructor = descCtor;
        }
        Object description = descCtor.newInstance(mediaId, title, null, null, null, null, null, null);

        Constructor<?> ctor = mediaItemConstructor;
        if (ctor == null) {
            Class<?> itemClass = Class.forName("android.support.v4.media.MediaBrowserCompat$MediaItem");
            ctor = itemClass.getDeclaredConstructor(descriptionClass, int.class);
            ctor.setAccessible(true);
            mediaItemConstructor = ctor;
        }
        return ctor.newInstance(description, 1); // MediaItem.FLAG_BROWSABLE
    }

    private static Object readField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
