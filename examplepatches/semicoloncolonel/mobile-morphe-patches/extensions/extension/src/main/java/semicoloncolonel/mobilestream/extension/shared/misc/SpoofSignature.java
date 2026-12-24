/*
 * "Spoof signature" — makes the re-signed app report its ORIGINAL package
 * signing certificate to its own signature checks, so a self tamper/integrity
 * check that compares against the stock certificate still passes.
 *
 * Technique (replacing PackageInfo.CREATOR so every unmarshalled PackageInfo
 * for this package carries the original Signature) adapted from:
 *   - Morphe's Reddit "Spoof signature" extension (GPL-3.0):
 *     https://github.com/MorpheApp/morphe-patches
 *     Copyright 2026 Morphe. See the NOTICE file for the GPLv3 Section 7
 *     terms that apply to Morphe contributions.
 *   - which adapts ApkSignatureKillerEx by L-JINBIN (no license stated):
 *     https://github.com/L-JINBIN/ApkSignatureKillerEx
 *   - whose KillerApplication is itself from MT Manager's
 *     bin.mt.signature.KillerApplication.
 * Changes here: the original package name and certificate are not hard-coded;
 * the patch captures them from the input APK at build time and rewrites
 * targetPackageName() and certificateBase64(). The package matched at runtime
 * is the app's ACTUAL running package (so it still matches when "GmsCore
 * support" + "Clone app" renames the package), falling back to the original.
 * ALL CREDIT FOR THE DESIGN GOES TO THE AUTHORS ABOVE.
 *
 * What this does NOT do: it does not change the app's identity to Google, FCM,
 * or any remote server (those see the re-signed certificate, or the original
 * one through GmsCore). It only answers the app's queries about its own
 * signature. It therefore does not fix push delivery on a de-Googled phone.
 */

package semicoloncolonel.mobilestream.extension.shared.misc;

import android.app.Application;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Base64;
import android.util.Log;

import java.lang.reflect.Field;
import java.util.Map;

@SuppressWarnings("unused")
public class SpoofSignature extends Application {
    private static final String TAG = "MSP-SIGNATURE";

    private static volatile boolean swapInstalled;
    /** The package whose own PackageInfo is spoofed. The app's actual running package. */
    private static volatile String ownPackage;

    /**
     * The framework's real PackageInfo creator, captured before the swap and
     * read back by the spoofing creator. It is volatile and set from a
     * reflective (opaque) read so R8 cannot prove it equals PackageInfo.CREATOR
     * and inline it into a read of that field — which, after the swap, is our
     * own creator, giving infinite self-recursion (StackOverflowError).
     */
    private static volatile Parcelable.Creator<PackageInfo> frameworkCreator;

    // When this class is set as the app's own Application (apps that declare no
    // custom one), its static initializer and attachBaseContext install the
    // swap. Apps that have a custom Application instead get injected
    // invoke-static install() calls (see SpoofSignaturePatch). Every path is
    // idempotent, so running from one or several is safe.
    static {
        install();
    }

    /** The original package name. Body replaced by the patch. */
    private static String targetPackageName() {
        return "";
    }

    /** Base64 (DEFAULT) DER of the original signing certificate. Body replaced by the patch. */
    private static String certificateBase64() {
        return "";
    }

    /** No-context entry: the original package name, from the app's Application &lt;init&gt;. */
    public static void install() {
        if (ownPackage == null) {
            String original = targetPackageName();
            if (!original.isEmpty()) {
                ownPackage = original;
            }
        }
        ensureSwap();
    }

    /**
     * Context-aware entry: matches the app's ACTUAL running package, so the
     * spoof still applies when "Clone app" has renamed it. Called from the app's
     * onCreate / attachBaseContext, where a valid context exists.
     */
    public static void install(Context context) {
        if (context != null) {
            String running = context.getPackageName();
            if (running != null && !running.isEmpty()) {
                ownPackage = running;
            }
        }
        ensureSwap();
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        install(base);
    }

    private static void ensureSwap() {
        if (swapInstalled) {
            return;
        }
        swapInstalled = true;
        try {
            swap();
        } catch (Throwable t) {
            Log.w(TAG, "spoof signature not installed: " + t);
        }
    }

    private static void swap() {
        final String certificate = certificateBase64();
        if (certificate.isEmpty()) {
            return;
        }

        // Capture the framework's real creator REFLECTIVELY and keep it in a
        // volatile static. A plain `PackageInfo.CREATOR` read here lets R8 prove
        // the delegate equals that field and inline it into a read of the field
        // inside createFromParcel; after the swap below that field is our own
        // creator, so every unmarshal recurses into itself until
        // StackOverflowError. A reflective read is opaque to R8, and a volatile
        // read is not inlined, so the delegate stays the real framework creator.
        // The instanceof guard also stops us wrapping an already-installed spoof.
        Parcelable.Creator<PackageInfo> real = readPackageInfoCreator();
        if (real == null || real instanceof SpoofingCreator) {
            return;
        }
        frameworkCreator = real;

        final Signature original = new Signature(Base64.decode(certificate, Base64.DEFAULT));
        Parcelable.Creator<PackageInfo> spoofing = new SpoofingCreator(original);

        // CREATOR is a public field, so this needs no hidden-API access. Every
        // PackageInfo the system hands back is unmarshalled through it, so the
        // swap takes effect on the app's next getPackageInfo() call. The hooks
        // run at Application start, before the app's own signature check.
        setStaticField(PackageInfo.class, "CREATOR", spoofing);

        // Best effort: drop anything already cached before the swap. These are
        // hidden fields, so the reflection may be blocked on newer Android; the
        // swap above still applies to fresh lookups, which is the common path.
        invalidateCache("android.app.ApplicationPackageManager", "sPackageInfoCache");
        invalidateCache(PackageManager.class.getName(), "sPackageInfoCache");
        clearMapField(Parcel.class, "mCreators");
        clearMapField(Parcel.class, "sPairedCreators");
    }

    private static void setStaticField(Class<?> owner, String name, Object value) {
        try {
            findField(owner, name).set(null, value);
        } catch (Throwable t) {
            Log.w(TAG, "could not set " + owner.getSimpleName() + "." + name + ": " + t);
        }
    }

    private static void invalidateCache(String className, String fieldName) {
        try {
            Class<?> owner = Class.forName(className);
            Object cache = findField(owner, fieldName).get(null);
            if (cache != null) {
                cache.getClass().getMethod("clear").invoke(cache);
            }
        } catch (Throwable ignored) {
            // Field absent on this version, or hidden-API access blocked.
        }
    }

    private static void clearMapField(Class<?> owner, String fieldName) {
        try {
            Object value = findField(owner, fieldName).get(null);
            if (value instanceof Map) {
                ((Map<?, ?>) value).clear();
            }
        } catch (Throwable ignored) {
            // Field absent on this version, or hidden-API access blocked.
        }
    }

    /**
     * Wraps the framework's PackageInfo creator and overwrites the first
     * signature with the original certificate. It delegates to the creator
     * captured when it was installed, never to the live PackageInfo.CREATOR, so
     * it can never delegate to itself. It is a named class (not anonymous) so
     * swap() can recognise an already-installed instance and refuse to wrap it
     * again, which is what prevents the self-delegating chain that overflowed
     * the stack.
     */
    private static final class SpoofingCreator implements Parcelable.Creator<PackageInfo> {
        private final Signature original;

        SpoofingCreator(Signature original) {
            this.original = original;
        }

        @Override
        @SuppressWarnings("deprecation")
        public PackageInfo createFromParcel(Parcel source) {
            // Read the volatile static (set from a reflective value) so R8 does
            // not replace this with PackageInfo.CREATOR, which would be us.
            PackageInfo info = frameworkCreator.createFromParcel(source);
            String own = ownPackage;
            if (info != null && own != null && own.equals(info.packageName)) {
                if (info.signatures != null && info.signatures.length > 0) {
                    info.signatures[0] = original;
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && info.signingInfo != null) {
                    Signature[] signers = info.signingInfo.getApkContentsSigners();
                    if (signers != null && signers.length > 0) {
                        signers[0] = original;
                    }
                }
            }
            return info;
        }

        @Override
        public PackageInfo[] newArray(int size) {
            return frameworkCreator.newArray(size);
        }
    }

    /** Reads PackageInfo.CREATOR reflectively so R8 cannot track the value. */
    @SuppressWarnings("unchecked")
    private static Parcelable.Creator<PackageInfo> readPackageInfoCreator() {
        try {
            Object value = findField(PackageInfo.class, "CREATOR").get(null);
            if (value instanceof Parcelable.Creator) {
                return (Parcelable.Creator<PackageInfo>) value;
            }
        } catch (Throwable t) {
            Log.w(TAG, "could not read PackageInfo.CREATOR: " + t);
        }
        return null;
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // Try the superclass.
            }
        }
        throw new NoSuchFieldException(type.getName() + "." + name);
    }
}
