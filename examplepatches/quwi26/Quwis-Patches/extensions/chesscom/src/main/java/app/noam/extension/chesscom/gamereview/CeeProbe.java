package app.noam.extension.chesscom.gamereview;

import android.util.Log;

import java.lang.reflect.Field;

/**
 * What the explanation engine needs from the app: the review repository that owns its engine, and
 * the coach text asset the app downloaded, so the engine speaks in the selected coach's words.
 * Every call is wrapped in try/catch and changes no review behaviour.
 */
public final class CeeProbe {
    private static final String TAG = "CeeProbe";

    private static volatile Object repository;
    private static volatile Object coachAsset;

    private CeeProbe() {}

    public static void noteRepository(Object value) {
        if (value != null) repository = value;
    }

    /** The review repository captured for the CEE experiment. */
    static Object repository() {
        return repository;
    }

    public static void noteCoachAsset(Object asset) {
        if (asset == null) return;
        coachAsset = asset;
        Log.i(TAG, "coach asset: text_id=" + field(asset, "text_id")
            + ", locale=" + field(asset, "locale"));
    }

    static Object coachAsset() {
        return coachAsset;
    }

    /** The asset loader's arguments: coach text id, locale and the downloaded asset JSON. */
    public static void noteCoachAssets(String textId, String locale, String json) {
        try {
            Object empty = Class.forName("okio.ByteString").getField("c").get(null);
            Object asset = Class.forName("chesscom.explanation_engine.v1.TextAsset")
                .getConstructor(Class.forName("okio.ByteString"), String.class, String.class,
                    String.class, String.class, Class.forName("okio.ByteString"))
                .newInstance(empty, json, null, textId, locale, empty);
            noteCoachAsset(asset);
        } catch (Throwable t) {
            Log.w(TAG, "could not build the coach asset", t);
        }
    }

    /** Captures the coach request the app sends, if it ever does during a review. */
    public static void noteCoachRequest(Object request) {
        if (request == null) return;
        try {
            Object asset = field(request, "text_asset");
            if (asset != null) {
                noteCoachAsset(asset);
            } else {
                Log.i(TAG, "coach request: text_id=" + field(request, "text_id")
                    + ", locale=" + field(request, "locale"));
            }
        } catch (Throwable t) {
            Log.w(TAG, "could not read the coach request", t);
        }
    }

    private static Object field(Object target, String name) {
        if (target == null) return null;
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field f = type.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
                // Try the superclass.
            } catch (Throwable t) {
                Log.w(TAG, "field " + name + " failed", t);
                return null;
            }
        }
        return null;
    }
}
