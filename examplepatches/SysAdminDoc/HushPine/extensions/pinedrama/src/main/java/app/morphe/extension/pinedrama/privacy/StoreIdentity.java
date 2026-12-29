/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.extension.pinedrama.privacy;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.util.Base64;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Answers PineDrama's own checks of how it was signed and installed the way the Play Store build
 * would. A patched PineDrama is re-signed with the patcher's key and installed by Morphe Manager, and
 * both go out with PineDrama's reports: AppLog's {@code sig_hash}, the security SDK's callbacks,
 * which hand its native side the signing certificate and the install source, and Firebase's
 * {@code X-Android-Cert} header.
 *
 * <p>Every one of PineDrama's own reads of its certificate goes through one {@code getPackageInfo}
 * wrapper, which caches some flag combinations and which the patch answers from
 * {@link #packageInfo}; {@code StoreIdentityAnchorsTest} lists each reader in the dex with what
 * answers it. A read that asks for the signing certificates instead gets its SigningInfo read
 * through {@link StoreSigningInfo}. Its reads of the installer go through {@link #installerFor}
 * and, from Android 11, {@link StoreInstallSource}. What PineDrama's native code reads for itself,
 * from the APK on disk, is out of reach here.
 *
 * <p>Pausing HushPine leaves the switch as it is (Settings keeps it when paused), since stock
 * PineDrama carries the store's certificate and installer too.
 *
 * <p>Before HushPine has a context the setting can't be read, and every answer here is the
 * real one.
 */
@SuppressWarnings("unused")
public final class StoreIdentity {
    /** The Play Store, which installs the build a store user has. */
    static final String STORE = "com.android.vending";

    /**
     * The stores an installer read can name, the Play Store first. Each one ships PineDrama, so a
     * store PineDrama doesn't know never comes up. A saved value off this list reads as the Play Store.
     */
    private static final String[] INSTALLERS = {
            STORE,
            "com.sec.android.app.samsungapps",
            "com.huawei.appmarket",
            "com.amazon.venezia",
    };

    /** The choices for the settings row, in the order its labels name them. */
    public static String[] installers() {
        return INSTALLERS.clone();
    }

    /** The store picked under the switch, or the Play Store for anything not on the list. */
    static String installer() {
        String picked = Settings.STORE_IDENTITY_INSTALLER.get();
        for (String installer : INSTALLERS) {
            if (installer.equals(picked)) return installer;
        }
        return STORE;
    }

    /**
     * PineDrama's own signing certificate (CN=TikTok Drama) as DER, the bytes
     * {@link Signature#toByteArray()} gives on a store build. Read off the APKMirror 47.1.4 bundle
     * and unchanged on 47.4.3 and 47.5.3. Its SHA-256 is the {@code e97ca0c8...f54e18} digest Morphe
     * Manager holds a picked APK to.
     */
    static final String CERTIFICATE =
            "MIIFxDCCA6ygAwIBAgIUOjW81DNncJPXi472GQwU/AVl3W0wDQYJKoZIhvcNAQELBQAwgZoxCzAJBgNVBAYTAlNH"
            + "MQswCQYDVQQIEwJTRzExMC8GA1UEBwwoMSBSQUZGTEVTIFFVQVksICMyNi0xMCwgU0lOR0FQT1JFIDA0ODU4MzEZ"
            + "MBcGA1UEChMQVGlrVG9rIFB0ZS4gTHRkLjEZMBcGA1UECxMQVGlrVG9rIFB0ZS4gTHRkLjEVMBMGA1UEAxMMVGlr"
            + "VG9rIERyYW1hMCAXDTI1MTAxNDE2MDAwMFoYDzIwNTAxMDE0MTU1OTU5WjCBmjELMAkGA1UEBhMCU0cxCzAJBgNV"
            + "BAgTAlNHMTEwLwYDVQQHDCgxIFJBRkZMRVMgUVVBWSwgIzI2LTEwLCBTSU5HQVBPUkUgMDQ4NTgzMRkwFwYDVQQK"
            + "ExBUaWtUb2sgUHRlLiBMdGQuMRkwFwYDVQQLExBUaWtUb2sgUHRlLiBMdGQuMRUwEwYDVQQDEwxUaWtUb2sgRHJh"
            + "bWEwggIiMA0GCSqGSIb3DQEBAQUAA4ICDwAwggIKAoICAQD3yoQcCUMU2Awk3EvNvmfJVp9Z7lnd/IxIIundwM+b"
            + "Gx8H1TcOo1dVPbs7oY86xJo6wQTQWAIbQVb1LYoWEs82XYbGiqxKayl//yeJ/SEKRfR1ukIl78KzfpH9FG406bn3"
            + "ecu8D2wADgHNY09kwwvCKCZQqspz2SdDtxYzO4aNuelm7B1nQ/+rfnGSXmz0yA/1gkvo+oobh2SpHcmMBHPd50Mz"
            + "lcR9BHKy6F+oQXDKCShoiJNeyNFbWWQ1/CrgZSw2XbgvoSO1jjpbqZivWNYrrUsAnSBePjppmRiUr/uFD0lF/xM6"
            + "qnTC66i2pGZiWi5V77RBZLouXhBCeN71tyxVHs3gDDlQ4pPx/e1dDg7RCnwv2xEC7/TzXHTHaO3aa8GFIrWfKdDk"
            + "SI4Ov9HDPbN0/yRJBFjMzqjwT/rkOPifOpMTa02UR8ngERzwrY773e4nDdrS9SiOXHGGEeo75JnA5IFSVHKZOcn/"
            + "QZcZQ3DiJ/r56iYjph5S9/2NOrtHzBJ4rKE1Duph3qEGYxWeBfhbwBaIT/pclqRjALa0c3MdAWYRgAfpP7oiph+c"
            + "4luQnXYeFRVO2Y92qwmHM+g83WaUYB9MnUmtvC5FoskK8ZIsai1RatQnfdCx4ewOFZa/0uG0d+upkUzqo14YCd2J"
            + "i8jChBHdiW5+W2eGy8Cz5sGvuwIDAQABMA0GCSqGSIb3DQEBCwUAA4ICAQBWf5JZRNkqiFlbE0IQTzcnjl3/f/es"
            + "5Shx0El/XNzMu0M/yhbodESbZNxjYkP23HTqjExQrVqOXMIaa13IH6Lb2TqnJV9iv0/X97K2cLbqNP1/toFL6t3A"
            + "F2i2DvmeBYdI6G6KVXPj0NPzzmV8eqBWSXy+hf7AyK/eGKwpRjQ5tGfvyLAIO8Ah4vxGbqnn1SExBd564ugzDZOV"
            + "eSmq1hkcQIrehe9l+8i7+O5GxaNWmscStEjLr4QZ0ac2hMKFRq5J0r+2t9jlqBOQDYCQ2hxWWRl0CjCd31FlEjZk"
            + "7UI96yXSIRiLulWCWhj9Vvf1CMZhMXBuLldLxmtzZCW1fUYCt2idXK0Y0SxRmuDEYjRVQ4KppNqC5HQNMNPMZXrg"
            + "iS8TQtyRSX0gRncaTZcab9AWUtqYeu5eOYoZZ/SB/g8B5McF2KcY6AsxiDkAL4tTQoZ+jhvUKljlF13gmaQvqqT+"
            + "quHEckhZk9kBFMV+6EL+J4+KhwKuwR7TTTDRhRBlrM5naM7pfKjFuOFoB20raXmbH5p8x7RVF3MdMDSts+aV7Bop"
            + "He2Hnf7XzKkG11hKEF7AXeRsn902+Jd/fNQehwxqdd+PXuF1avRmh2txIF7ygZeuctRsORDIpATwzJHbgZ8dQHv4"
            + "fNhghwCvLC1EH8zwHf8+AfYxKt5vYGfswoMsrw==";

    /**
     * {@code PackageManager.GET_SIGNING_CERTIFICATES}, which arrived in Android 9. Before that
     * PineDrama asks for GET_SIGNATURES alone.
     */
    static final int GET_SIGNING_CERTIFICATES = 0x08000000;

    /** The kinds of read answered, in the order the hook status line names them. */
    static final String CERTIFICATE_READ = "certificate";
    static final String SIGNING_CERTIFICATE_READ = "signing certificate";
    static final String INSTALLER_READ = "installer";
    static final String INSTALL_SOURCE_READ = "install source";
    private static final String[] READS = {
            CERTIFICATE_READ, SIGNING_CERTIFICATE_READ, INSTALLER_READ, INSTALL_SOURCE_READ,
    };
    private static final Set<String> ANSWERED = Collections.newSetFromMap(new ConcurrentHashMap<>());

    @Nullable
    private static volatile Signature[] original;
    /** PineDrama's own package with GET_SIGNATURES alone, which is how most readers of it ask. */
    @Nullable
    private static volatile PackageInfo signedOnly;
    private static volatile boolean logged;
    /** The store the last logged installer read answered. Tests clear it. */
    @Nullable
    static volatile String loggedInstaller;

    /** The diagnostic report's store identity line, one object so it's added once. */
    private static final HookStatus.StateLine STATUS = StoreIdentity::statusLine;

    static {
        HookStatus.addStateLine(STATUS);
    }

    private StoreIdentity() {
    }

    /**
     * Called by the patch when settings load, so a diagnostic report made before PineDrama has
     * asked anything still has the store identity line. Any read here adds it too.
     */
    public static void registerStatus() {
        HookStatus.addStateLine(STATUS);
    }

    /**
     * From the head of PineDrama's cached {@code getPackageInfo}: PineDrama's own package asked for with
     * its signatures comes back carrying PineDrama's certificate, and one asked for with its signing
     * certificates comes back with a SigningInfo that {@link StoreSigningInfo} answers for. Null
     * lets PineDrama's lookup run.
     */
    @Nullable
    public static PackageInfo packageInfo(PackageManager manager, String packageName, int flags) {
        boolean signatures = (flags & PackageManager.GET_SIGNATURES) != 0;
        boolean signingInfo = (flags & GET_SIGNING_CERTIFICATES) != 0 && Build.VERSION.SDK_INT >= 28;
        if ((!signatures && !signingInfo) || !answersFor(packageName)) return null;
        try {
            if (flags == PackageManager.GET_SIGNATURES) {
                PackageInfo cached = signedOnly;
                if (cached != null) {
                    answered(CERTIFICATE_READ);
                    return cached;
                }
            }
            PackageInfo info = manager.getPackageInfo(packageName, flags);
            // signingInfo is only true on Android 9 and later, which is where that class exists.
            if (signingInfo) StoreSigningInfo.remember(info);
            if (!signatures) return info;
            info.signatures = signatures();
            if (flags == PackageManager.GET_SIGNATURES) signedOnly = info;
            answered(CERTIFICATE_READ);
            if (!logged) {
                logged = true;
                Logger.printInfo(() -> "Store identity: the store build's certificate answered a signature read");
            }
            return info;
        } catch (Exception ex) {
            Logger.printException(() -> "Store identity: package lookup failed", ex);
            return null;
        }
    }

    /**
     * In place of {@link PackageManager#getInstallerPackageName(String)}: the picked store for
     * PineDrama's own package, and the real installer for anything else it asks about. The patch
     * puts this in place of each call site, so anything else, and everything with the switch
     * off, gets the real call with whatever it throws.
     */
    @Nullable
    public static String installerFor(PackageManager manager, String packageName) {
        if (!answersFor(packageName)) return manager.getInstallerPackageName(packageName);
        answered(INSTALLER_READ);
        return logged(installer());
    }

    /** Notes a kind of read that got the store's answer, for the hook status line. */
    static void answered(String read) {
        if (!ANSWERED.contains(read)) ANSWERED.add(read);
    }

    /** Forgets what was answered, so a test starts from a fresh process. */
    public static void forgetAnswersForTests() {
        ANSWERED.clear();
    }

    /**
     * The store identity line in the diagnostic report's hook status, or null without the patch:
     * what this run answered, that nothing has asked yet, or that the switch is off. The answers
     * earlier in a run stay named after the switch goes off, since PineDrama keeps what it worked
     * out until the restart the switch asks for.
     */
    @Nullable
    static String statusLine() {
        if (!SettingsStatus.storeIdentityEnabled) return null;
        StringBuilder reads = new StringBuilder();
        for (String read : READS) {
            if (!ANSWERED.contains(read)) continue;
            if (reads.length() > 0) reads.append(", ");
            reads.append(read);
        }
        if (!Settings.STORE_IDENTITY.get()) {
            return reads.length() == 0
                    ? "store identity: off"
                    : "store identity: off, after answering " + reads + " earlier in this run";
        }
        return reads.length() == 0
                ? "store identity: bound but not yet asked"
                : "store identity: answered " + reads;
    }

    /**
     * {@code store}, after Log diagnostics names it once per store rather than once per read.
     * Every installer answer goes through here, {@link StoreInstallSource}'s included, since from
     * Android 11 PineDrama asks that one first. A read with logging off doesn't count, so turning
     * logging on mid-session still shows the store.
     */
    static String logged(String store) {
        if (BaseSettings.DEBUG.get() && !store.equals(loggedInstaller)) {
            loggedInstaller = store;
            Logger.printDebug(() -> "Store identity: PineDrama's installer read answered " + store);
        }
        return store;
    }

    /** Whether the switch is on and {@code packageName} is PineDrama's own. */
    static boolean answersFor(@Nullable String packageName) {
        Context context = Utils.getContext();
        if (context == null || packageName == null || !Settings.STORE_IDENTITY.get()) return false;
        return packageName.equals(context.getPackageName());
    }

    /** The store build's certificate, which can't change while the app runs. */
    static Signature[] signatures() {
        Signature[] known = original;
        if (known == null) {
            known = new Signature[]{new Signature(Base64.decode(CERTIFICATE, Base64.DEFAULT))};
            original = known;
        }
        return known.clone();
    }
}
