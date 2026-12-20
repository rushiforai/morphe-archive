package dev.filmcraft.extension.spotify.mornye;

import android.app.Activity;
import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Static entry points called by FilmCraft Spotify bytecode/smali hooks.
 * None of these methods throw into Spotify.
 */
public final class MornyeAppHooks {
    public static final String INSTRUCTIONS_URL = "https://blank.page/@/cha-wqxf-bur";
    private static final String PREMIUM_TAB_URI = "spotify:upsell:premium_in_app_destination";
    private static final int AUDIO_PERMISSION_REQUEST_CODE = 73105;
    private static final String TAG = "FilmCraftMornye";
    private static final String ACTION_TRACK = "download_track";
    private static final String ACTION_ALBUM = "download_album";
    private static final String ACTION_LIST = "download_list";

    private static volatile Context appContext;
    private static volatile WeakReference<Activity> currentActivityRef;
    private static final AtomicBoolean lifecycleRegistered = new AtomicBoolean(false);
    private static final AtomicBoolean audioPermRequested = new AtomicBoolean(false);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private MornyeAppHooks() {}

    public static void onApplicationCreate(Context context) {
        if (context == null) return;
        try {
            appContext = context.getApplicationContext();
            registerActivityTracker(appContext);
        } catch (Throwable t) {
            Log.w(TAG, "onApplicationCreate failed", t);
        }
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static Activity getCurrentActivity() {
        WeakReference<Activity> ref = currentActivityRef;
        Activity act = ref != null ? ref.get() : null;
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return null;
        }
        return act;
    }

    private static void registerActivityTracker(Context ctx) {
        if (!(ctx instanceof Application)) return;
        if (!lifecycleRegistered.compareAndSet(false, true)) return;
        ((Application) ctx).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                currentActivityRef = new WeakReference<>(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                WeakReference<Activity> ref = currentActivityRef;
                if (ref != null && ref.get() == activity) {
                    currentActivityRef = null;
                }
            }

            @Override public void onActivityCreated(Activity a, Bundle b) {}
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {
                WeakReference<Activity> ref = currentActivityRef;
                if (ref != null && ref.get() == a) {
                    currentActivityRef = null;
                }
            }
        });
    }

    public static void onCosmos(Object nativeRouter) {
        try {
            ensureContext(nativeRouter);
            SpotifyMetadataBridge.onCosmos(nativeRouter);
        } catch (Throwable t) {
            Log.w(TAG, "onCosmos failed", t);
        }
    }

    public static void onShutdown(Object nativeRouter) {
        try {
            SpotifyMetadataBridge.onShutdown(nativeRouter);
        } catch (Throwable t) {
            Log.w(TAG, "onShutdown failed", t);
        }
    }

    public static void openSettings(Activity activity) {
        MAIN.post(() -> {
            try {
                if (activity != null) {
                    if (appContext == null) appContext = activity.getApplicationContext();
                    registerActivityTracker(appContext);
                    currentActivityRef = new WeakReference<>(activity);
                    SpotifyMetadataBridge.scheduleAutoEnableLocalFiles(appContext, 0L);
                    requestAudioReadPermissionIfNeeded(activity);
                    MornyeSettingsDialog.show(activity);
                }
            } catch (Throwable t) {
                Log.w(TAG, "Failed to open SongCraft Mornye dialog", t);
            }
        });
    }

    public static boolean hasAudioReadPermission(Context ctx) {
        if (ctx == null) return false;
        if (android.os.Build.VERSION.SDK_INT < 23) return true;
        String perm = android.os.Build.VERSION.SDK_INT >= 33
                ? "android.permission.READ_MEDIA_AUDIO"
                : "android.permission.READ_EXTERNAL_STORAGE";
        return ctx.checkSelfPermission(perm) == android.content.pm.PackageManager.PERMISSION_GRANTED;
    }

    public static void requestAudioReadPermissionIfNeeded(Activity activity) {
        if (activity == null || activity.isFinishing() || android.os.Build.VERSION.SDK_INT < 23) return;
        if (hasAudioReadPermission(activity)) return;
        if (!audioPermRequested.compareAndSet(false, true)) return;
        MAIN.post(() -> {
            try {
                if (activity.isFinishing() || activity.isDestroyed() || hasAudioReadPermission(activity)) {
                    return;
                }
                String perm = android.os.Build.VERSION.SDK_INT >= 33
                        ? "android.permission.READ_MEDIA_AUDIO"
                        : "android.permission.READ_EXTERNAL_STORAGE";
                activity.requestPermissions(new String[] { perm }, AUDIO_PERMISSION_REQUEST_CODE);
                Log.i(TAG, "Requested audio read permission for Spotify Local Files");
            } catch (Throwable t) {
                Log.w(TAG, "Could not request audio read permission", t);
            }
        });
    }

    public static void openInstructions(Activity activity) {
        Context ctx = activity != null ? activity : appContext;
        if (ctx == null) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(INSTRUCTIONS_URL));
            if (!(ctx instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            ctx.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(ctx, "No browser found. Guide: " + INSTRUCTIONS_URL, Toast.LENGTH_LONG).show();
        } catch (Throwable t) {
            Log.w(TAG, "Failed to open instructions link", t);
            Toast.makeText(ctx, "Could not open guide: " + INSTRUCTIONS_URL, Toast.LENGTH_LONG).show();
        }
    }

    public static boolean onBottomTabSelected(Object djo1) {
        try {
            String uri = extractUriString(djo1);
            if (PREMIUM_TAB_URI.equals(uri)) {
                Activity act = getCurrentActivity();
                if (act != null) {
                    openSettings(act);
                }
                return true;
            }
        } catch (Throwable t) {
            Log.w(TAG, "onBottomTabSelected failed", t);
        }
        return false;
    }

    public static List<String[]> trackItems(Object collectionTrack) {
        List<String[]> items = new ArrayList<>();
        try {
            MornyeModels.TrackSpec spec = SpotifyMetadataBridge.extractTrack(collectionTrack);
            if (!spec.spotifyUri.isEmpty() || !spec.title.isEmpty()) {
                items.add(new String[] { ACTION_TRACK, "Download with Mornye" });
                if (!spec.albumUri.isEmpty() && spec.albumUri.startsWith("spotify:album:")) {
                    items.add(new String[] { ACTION_ALBUM, "Download album with Mornye" });
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "trackItems failed", t);
        }
        return items;
    }

    public static void onTrackItem(String id, Object collectionTrack) {
        try {
            Context ctx = appContext;
            if (ctx == null) return;
            MornyeModels.TrackSpec spec = SpotifyMetadataBridge.extractTrack(collectionTrack);
            MornyeDownloadManager manager = MornyeDownloadManager.get(ctx);
            if (ACTION_TRACK.equals(id)) {
                manager.enqueueTrack(spec, true);
            } else if (ACTION_ALBUM.equals(id) && !spec.albumUri.isEmpty()) {
                manager.enqueueAlbum(spec.albumUri);
            }
        } catch (Throwable t) {
            Log.w(TAG, "onTrackItem failed", t);
        }
    }

    public static List<String[]> albumItems(Object albumUriHolder) {
        List<String[]> items = new ArrayList<>();
        try {
            String uri = extractUriString(albumUriHolder);
            if (uri != null && uri.startsWith("spotify:album:")) {
                items.add(new String[] { ACTION_ALBUM, "Download album with Mornye" });
            }
        } catch (Throwable t) {
            Log.w(TAG, "albumItems failed", t);
        }
        return items;
    }

    public static void onAlbumItem(String id, Object albumUriHolder) {
        try {
            Context ctx = appContext;
            if (ctx == null) return;
            String uri = extractUriString(albumUriHolder);
            if (ACTION_ALBUM.equals(id) && uri != null && uri.startsWith("spotify:album:")) {
                MornyeDownloadManager.get(ctx).enqueueAlbum(uri);
            }
        } catch (Throwable t) {
            Log.w(TAG, "onAlbumItem failed", t);
        }
    }

    public static String[] listItem(String uri) {
        try {
            if (uri == null || uri.isEmpty()) return null;
            if (uri.startsWith("spotify:playlist:") || "spotify:collection:tracks".equals(uri)) {
                return new String[] { ACTION_LIST, "Download playlist with Mornye" };
            }
            if (uri.startsWith("spotify:album:")) {
                return new String[] { ACTION_ALBUM, "Download album with Mornye" };
            }
        } catch (Throwable t) {
            Log.w(TAG, "listItem failed", t);
        }
        return null;
    }

    public static void onListItem(String id, Object uriObj) {
        try {
            Context ctx = appContext;
            if (ctx == null || !(uriObj instanceof String)) return;
            String uri = (String) uriObj;
            MornyeDownloadManager manager = MornyeDownloadManager.get(ctx);
            if (ACTION_ALBUM.equals(id) || uri.startsWith("spotify:album:")) {
                manager.enqueueAlbum(uri);
            } else {
                manager.enqueuePlaylist(uri);
            }
        } catch (Throwable t) {
            Log.w(TAG, "onListItem failed", t);
        }
    }

    private static String extractUriString(Object obj) {
        if (obj == null) return null;
        if (obj instanceof String) return (String) obj;
        try {
            Field f = obj.getClass().getDeclaredField("a");
            f.setAccessible(true);
            Object v = f.get(obj);
            if (v instanceof String) return (String) v;
        } catch (Throwable ignored) {
        }
        String s = obj.toString();
        return s != null && s.startsWith("spotify:") ? s : null;
    }

    private static void ensureContext(Object loaderSource) {
        if (appContext != null || loaderSource == null) return;
        try {
            Class<?> at = Class.forName("android.app.ActivityThread", false,
                    loaderSource.getClass().getClassLoader());
            Object app = at.getMethod("currentApplication").invoke(null);
            if (app instanceof Context) {
                appContext = ((Context) app).getApplicationContext();
            }
        } catch (Throwable ignored) {
        }
    }
}
