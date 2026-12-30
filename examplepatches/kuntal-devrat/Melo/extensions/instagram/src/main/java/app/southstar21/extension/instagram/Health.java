package app.southstar21.extension.instagram;

import android.util.Log;

/** Minimal boundary stub for unmodified southstar21 liquidglass package. */
public final class Health {
    public static final class Feature {
        public final String patch;
        public final String name;

        Feature(String patch, String name) {
            this.patch = patch;
            this.name = name;
        }
    }

    private Health() {
    }

    public static Feature feature(String patch, String name) {
        return new Feature(patch, name);
    }

    public static void report(Feature feature, Throwable t) {
        Log.w(InstagramHooks.TAG,
                (feature != null ? feature.patch + "/" + feature.name : "glass") + ": " + t);
    }
}
