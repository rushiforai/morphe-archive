package org.local.x2;

import android.app.Activity;
import android.content.Context;
import java.io.IOException;

/**
 * One immutable origin per request, including retries and cached responses.
 * The patch binds the host's Callback and Interceptor interfaces to this instance
 * in the output DEX. Neither network library belongs in the extension.
 */
public final class Catalogue {
    private final Object delegate;
    private final String feature;
    private volatile boolean stopped;

    private Catalogue(Object delegate, int codeType) {
        this.delegate = delegate;
        feature = key(codeType);
    }

    private static String key(int codeType) {
        switch (codeType) {
            case 1: return "ir";
            case 3: return "bt";
            default: return null;
        }
    }

    public static boolean active(Activity activity, String feature) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
        if (FeaturePolicy.enabled(feature)) return true;
        activity.finish();
        return false;
    }

    public static boolean allow(Context context, int codeType) {
        String feature = key(codeType);
        return feature != null && FeaturePolicy.allow(context, feature);
    }

    public static boolean enabled(int codeType) {
        String feature = key(codeType);
        return feature != null && FeaturePolicy.enabled(feature);
    }

    public boolean allowed() {
        if (feature == null || !FeaturePolicy.enabled(feature)) stopped = true;
        return !stopped;
    }

    public void cancel() {
        stopped = true;
    }

    public void checkAttempt() throws IOException {
        if (!allowed()) throw new IOException("Catalogue disabled");
    }
}
