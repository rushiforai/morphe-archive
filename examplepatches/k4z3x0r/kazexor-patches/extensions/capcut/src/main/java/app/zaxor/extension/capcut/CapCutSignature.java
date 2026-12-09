// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutSignature.java
// Java / Android API 26+ / Side-by-side clone internal deep-link scoping (zero integrity bypass)

package app.zaxor.extension.capcut;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Scopes unpackaged internal {@code capcut://} deep-link Activity intents to the active app's own
 * package name when side-by-side coexistence is installed so Android's "Open with" chooser does
 * not interrupt internal navigation. Preserves all platform integrity checks, security notices,
 * signing verification, and server-side access controls untouched.
 */
@SuppressWarnings("unused")
public final class CapCutSignature {

    private static final Set<String> INTERNAL_CAPCUT_SCHEMES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "capcut",
            "capcut1380",
            "capcut1760",
            "snssdk2515",
            "snssdk3006",
            "pipohybridsdk3006",
            "com.lemon.lvoverseas"
    )));

    private static volatile String ownPackageName = null;

    private CapCutSignature() { }

    public static void init(Context context) {
        if (context == null) return;
        String pkg = context.getPackageName();
        if (pkg != null && !pkg.isEmpty()) {
            ownPackageName = pkg;
        }
    }

    static void setOwnPackageNameForTests(String pkg) {
        ownPackageName = pkg;
    }

    public static boolean shouldScopeCloneDeeplinks() {
        return CapCutSettings.isFeatureActive(CapCutPatchFeature.SCOPE_CLONE_DEEPLINKS);
    }

    public static boolean isInternalCapCutScheme(String scheme) {
        return scheme != null && INTERNAL_CAPCUT_SCHEMES.contains(scheme.toLowerCase(Locale.ROOT));
    }

    /**
     * Scopes unpackaged internal {@code capcut://} Activity intents to our own package so side-by-side
     * clones never pop Android's {@code ResolverActivity}. Never suppresses any security or integrity modal.
     */
    public static boolean prepareOutgoingIntent(Context ctx, Intent intent) {
        if (intent == null) return true;
        if (ctx != null && shouldScopeCloneDeeplinks()) {
            try {
                if (intent.getComponent() == null && intent.getPackage() == null) {
                    Uri data = intent.getData();
                    if (data != null && isInternalCapCutScheme(data.getScheme())) {
                        String pkg = ctx.getPackageName();
                        if (pkg != null && !pkg.isEmpty()) {
                            intent.setPackage(pkg);
                            PackageManager pm = ctx.getPackageManager();
                            if (pm != null && intent.resolveActivity(pm) == null) {
                                intent.setPackage(null);
                            } else {
                                CapCutLogger.recordHit(CapCutPatchFeature.SCOPE_CLONE_DEEPLINKS.id);
                            }
                        }
                    }
                }
            } catch (Throwable ignored) { }
        }
        return true;
    }

    // --- Zero-insert call-site wrappers for Context.startActivity / Activity.startActivityForResult ---

    public static void startActivity(Context ctx, Intent intent) {
        if (ctx == null) return;
        prepareOutgoingIntent(ctx, intent);
        ctx.startActivity(intent);
    }

    public static void startActivity(Context ctx, Intent intent, Bundle options) {
        if (ctx == null) return;
        prepareOutgoingIntent(ctx, intent);
        ctx.startActivity(intent, options);
    }

    public static void startActivityForResult(Activity activity, Intent intent, int requestCode) {
        if (activity == null) return;
        prepareOutgoingIntent(activity, intent);
        activity.startActivityForResult(intent, requestCode);
    }

    public static void startActivityForResult(Activity activity, Intent intent, int requestCode, Bundle options) {
        if (activity == null) return;
        prepareOutgoingIntent(activity, intent);
        activity.startActivityForResult(intent, requestCode, options);
    }
}
