/**
 * Originally from https://github.com/rushiranpise/morphe-patches
 * Credits to the original dev
 */
package spooky.morphe.extension;

import android.app.Application;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Base64;
import android.util.Log;
import org.lsposed.hiddenapibypass.HiddenApiBypass;

import java.lang.reflect.Field;
import java.util.Map;

public class SignatureHookApp extends Application {

    private static final String TAG = "SignatureHookApp";

    static {
        String packageName = "<package-name>";
        String signature = "<signature>";

        // Never let a failed spoof kill the app process. Any step here can fail
        // on a new Android release (hidden-API changes, ART reflection rules),
        // but a missing spoof is a functional bug, not a fatal one.
        try {
            killPackageManager(packageName, signature);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to install signature spoof; continuing without it", t);
        }
    }

    private static void killPackageManager(String packageName, String signature) {
        // Install the hidden-API exemptions first: clearPackageInfoCache() and
        // clearParcelCreators() below touch hidden fields, and the Android 17
        // static-field write needs Field.getOffset(). This step is best-effort.
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                HiddenApiBypass.addHiddenApiExemptions(
                        "Landroid/os/Parcel;",
                        "Landroid/content/pm",
                        "Landroid/app",
                        // Android 17 (API 37) refuses writes to static final
                        // fields, so PackageInfo.CREATOR is written through
                        // Unsafe and Field.getOffset() instead (see below).
                        "Ljava/lang/reflect/Field;",
                        "Lsun/misc/Unsafe;"
                );
            }
        } catch (Throwable t) {
            Log.w(TAG, "Hidden API bypass failed; signature spoof may be incomplete", t);
        }

        // Essential step: replace the PackageInfo parcelable creator. If this
        // fails there is nothing to clean up, so bail out quietly.
        try {
            Signature fakeSignature = new Signature(Base64.decode(signature, Base64.DEFAULT));

            Parcelable.Creator<PackageInfo> creator =
                    getPackageInfoCreator(packageName, fakeSignature);

            Field packageInfoField = findField(PackageInfo.class, "CREATOR");
            setStaticField(packageInfoField, creator);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to replace PackageInfo.CREATOR", t);
            return;
        }

        clearPackageInfoCache();
        clearParcelCreators();
    }

    private static Field findField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        try {
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            while ((clazz = clazz.getSuperclass()) != null && !clazz.equals(Object.class)) {
                try {
                    Field field = clazz.getDeclaredField(fieldName);
                    field.setAccessible(true);
                    return field;
                } catch (NoSuchFieldException ignored) {
                }
            }
            throw e;
        }
    }

    /**
     * Writes a static field.
     *
     * Android 17 (API 37) made every {@code static final} field non-writable
     * through reflection for apps targeting API 37+. {@code PackageInfo.CREATOR}
     * is {@code public static final}, so {@link Field#set(Object, Object)} throws:
     *
     * <pre>
     * IllegalAccessException: Cannot set public static final field
     *     android.os.Parcelable$Creator android.content.pm.PackageInfo.CREATOR
     * </pre>
     *
     * The check lives in ART's {@code ThrowIAEIfFieldIsNotOverwritable()}, which
     * allows the write only when the app targets API 36 or lower. Rather than
     * lowering the whole app's target SDK, write the field's backing storage
     * directly: {@code Unsafe.putObject()} performs no final/access checks (ART's
     * {@code Unsafe_putObject} is a plain {@code SetFieldObject}). For a static
     * field the base is the declaring {@code Class} object and the offset is
     * {@code Field.getOffset()} — exactly what ART's
     * {@code staticFieldBase()}/{@code staticFieldOffset()} return.
     */
    private static void setStaticField(Field field, Object value) throws Throwable {
        field.setAccessible(true);

        try {
            field.set(null, value);
            return;
        } catch (IllegalAccessException e) {
            if (Build.VERSION.SDK_INT < 37) {
                throw e;
            }
            // Android 17+: fall through to Unsafe.
            Log.i(TAG, "Field.set() refused " + field.getName() + " (API " + Build.VERSION.SDK_INT + "); using Unsafe");
        }

        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Object unsafe = unsafeClass.getMethod("getUnsafe").invoke(null);

        // Field.getOffset() is @hide; hidden-API exemptions above cover it.
        int offset = (Integer) Field.class.getMethod("getOffset").invoke(field);

        unsafeClass.getMethod("putObject", Object.class, long.class, Object.class)
                .invoke(unsafe, field.getDeclaringClass(), (long) offset, value);
    }

    private static Parcelable.Creator<PackageInfo> getPackageInfoCreator(
            String packageName, Signature fakeSignature) {
        Parcelable.Creator<PackageInfo> originalCreator = PackageInfo.CREATOR;
        return new Parcelable.Creator<>() {
            @Override
            public PackageInfo createFromParcel(Parcel source) {
                PackageInfo packageInfo = originalCreator.createFromParcel(source);

                // This runs for every PackageInfo deserialized in the process, so
                // a shape we do not expect must never crash the app.
                try {
                    if (packageName.equals(packageInfo.packageName)) {
                        if (packageInfo.signatures != null && packageInfo.signatures.length > 0) {
                            packageInfo.signatures[0] = fakeSignature;
                        }

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            if (packageInfo.signingInfo != null) {
                                Signature[] signaturesArray =
                                        packageInfo.signingInfo.getApkContentsSigners();

                                if (signaturesArray != null && signaturesArray.length > 0) {
                                    signaturesArray[0] = fakeSignature;
                                }

                                Signature[] historyArray =
                                        packageInfo.signingInfo.getSigningCertificateHistory();

                                if (historyArray != null && historyArray.length > 0) {
                                    for (int i = 0; i < historyArray.length; i++) {
                                        historyArray[i] = fakeSignature;
                                    }
                                }
                            }
                        }
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "Failed to spoof signature for " + packageInfo.packageName, t);
                }

                return packageInfo;
            }

            @Override
            public PackageInfo[] newArray(int size) {
                return originalCreator.newArray(size);
            }
        };
    }

    private static void clearPackageInfoCache() {
        try {
            Field packageCacheField = findField(PackageManager.class, "sPackageInfoCache");
            Object cache = packageCacheField.get(null);
            if (cache != null) {
                cache.getClass().getMethod("clear").invoke(cache);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void clearParcelCreators() {
        try {
            Map<?, ?> mCreators = (Map<?, ?>) findField(Parcel.class, "mCreators").get(null);
            if (mCreators != null) {
                mCreators.clear();
            }
        } catch (Throwable ignored) {
        }

        try {
            Map<?, ?> sPairedCreators = (Map<?, ?>) findField(Parcel.class, "sPairedCreators").get(null);
            if (sPairedCreators != null) {
                sPairedCreators.clear();
            }
        } catch (Throwable ignored) {
        }
    }
}
