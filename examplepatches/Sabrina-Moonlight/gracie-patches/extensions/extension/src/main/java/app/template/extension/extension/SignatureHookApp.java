package app.template.extension.extension;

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
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;

/**
 * Source: https://github.com/L-JINBIN/ApkSignatureKillerEx
 * Hardened for Android 15+ / API 35+ where PackageInfo.CREATOR is a
 * public static final field and Field.set throws IllegalAccessException
 * unless the FINAL modifier is cleared first.
 */
public class SignatureHookApp extends Application {

    private static final String TAG = "SignatureHookApp";

    static {
        String packageName = "<package-name>";
        String signature = "<signature>";

        // Never crash the host app if the hook cannot install (e.g. locked final fields).
        try {
            killPackageManager(packageName, signature);
        } catch (Throwable t) {
            Log.e(TAG, "Signature hook failed; continuing without it", t);
        }
    }

    private static void killPackageManager(String packageName, String signature) throws Exception {
        Signature fakeSignature = new Signature(Base64.decode(signature, Base64.DEFAULT));

        Parcelable.Creator<PackageInfo> creator =
                getPackageInfoCreator(packageName, fakeSignature);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                HiddenApiBypass.addHiddenApiExemptions(
                        "Landroid/os/Parcel;",
                        "Landroid/content/pm",
                        "Landroid/app",
                        "Ljava/lang/reflect"
                );
            } catch (Throwable ignored) {
            }
        }

        Field packageInfoField = findField(PackageInfo.class, "CREATOR");
        unfinalizeAndSet(packageInfoField, null, creator);

        clearPackageInfoCache();
        clearParcelCreators();
    }

    /**
     * Clears FINAL (and tries ArtField accessFlags on newer ART) so Field.set works
     * on public static final Parcelable.Creator fields (Android 15+).
     */
    private static void unfinalizeAndSet(Field field, Object target, Object value) throws Exception {
        field.setAccessible(true);

        // Classic path: strip FINAL from java.lang.reflect.Field.modifiers
        try {
            Field modifiersField = findField(Field.class, "modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
        } catch (Throwable ignored) {
        }

        // ART path (Android 8+): ArtField.accessFlags
        try {
            Field artField = findField(Field.class, "artField");
            artField.setAccessible(true);
            Object art = artField.get(field);
            if (art != null) {
                Field accessFlagsField = findField(art.getClass(), "accessFlags");
                accessFlagsField.setAccessible(true);
                int flags = accessFlagsField.getInt(art);
                accessFlagsField.setInt(art, flags & ~Modifier.FINAL);
            }
        } catch (Throwable ignored) {
        }

        // Some ROMs expose setAccessFlags on Field
        try {
            Method setAccessFlags = Field.class.getDeclaredMethod("setAccessFlags", int.class);
            setAccessFlags.setAccessible(true);
            setAccessFlags.invoke(field, field.getModifiers() & ~Modifier.FINAL);
        } catch (Throwable ignored) {
        }

        field.set(target, value);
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

    private static Parcelable.Creator<PackageInfo> getPackageInfoCreator(
            String packageName, Signature fakeSignature) {
        final Parcelable.Creator<PackageInfo> originalCreator = PackageInfo.CREATOR;

        return new Parcelable.Creator<PackageInfo>() {
            @Override
            public PackageInfo createFromParcel(Parcel source) {
                PackageInfo packageInfo = originalCreator.createFromParcel(source);

                if (packageInfo.packageName != null
                        && packageInfo.packageName.equals(packageName)) {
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
        } catch (Exception ignored) {
        }
    }

    private static void clearParcelCreators() {
        try {
            Map<?, ?> mCreators = (Map<?, ?>) findField(Parcel.class, "mCreators").get(null);
            if (mCreators != null) {
                mCreators.clear();
            }
        } catch (Exception ignored) {
        }

        try {
            Map<?, ?> sPairedCreators =
                    (Map<?, ?>) findField(Parcel.class, "sPairedCreators").get(null);
            if (sPairedCreators != null) {
                sPairedCreators.clear();
            }
        } catch (Exception ignored) {
        }
    }
}
