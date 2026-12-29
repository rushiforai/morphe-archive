package app.morphe.extension.pinedrama.privacy;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.pinedrama.settings.Settings;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowLog;
import org.robolectric.shadows.ShadowSigningInfo;
import org.robolectric.util.ReflectionHelpers;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * What PineDrama's own signature and installer reads get back once "Look like the store app" is on.
 * The extension answers PineDrama's own package with PineDrama's certificate and the Play Store, and
 * leaves every other read, and a paused build, untouched.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class StoreIdentityTest {
    /** The digest Morphe Manager holds a picked APK to, so a bad edit to the constant is caught. */
    private static final String PINEDRAMA_SIGNER_SHA256 =
            "e97ca0c8835c5a9e4f7702a0382b103ede9c5d51e5194c8db54f4c8833f54e18";

    private Context context;
    private String ownPackage;

    @Before public void setUp() {
        context = RuntimeEnvironment.getApplication();
        Utils.setContext(context);
        ownPackage = context.getPackageName();
        Settings.STORE_IDENTITY.save(true);
        StoreIdentity.loggedInstaller = null;
        ShadowLog.clear();
    }

    @After public void tearDown() {
        setPaused(false);
        Settings.STORE_IDENTITY.save(Settings.STORE_IDENTITY.defaultValue);
        Settings.STORE_IDENTITY_INSTALLER.save(Settings.STORE_IDENTITY_INSTALLER.defaultValue);
    }

    @Test public void theEmbeddedCertificateIsPineDramas() throws Exception {
        assertEquals(PINEDRAMA_SIGNER_SHA256, sha256(StoreIdentity.signatures()[0].toByteArray()));
    }

    private static String sha256(byte[] der) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(der);
        StringBuilder hex = new StringBuilder();
        for (byte b : digest) hex.append(String.format(Locale.US, "%02x", b));
        return hex.toString();
    }

    @Test public void aSignatureReadOfTikTokGetsTikToksCertificate() {
        PackageManager pm = context.getPackageManager();
        PackageInfo info = StoreIdentity.packageInfo(pm, ownPackage, PackageManager.GET_SIGNATURES);
        assertNotNull("a read of its own certificate should be answered", info);
        assertArrayEquals(StoreIdentity.signatures()[0].toByteArray(), info.signatures[0].toByteArray());
    }

    @Test public void aReadWithoutSignatureFlagsIsLeftAlone() {
        PackageManager pm = context.getPackageManager();
        assertNull(StoreIdentity.packageInfo(pm, ownPackage, 0));
    }

    @Test public void aReadOfAnotherPackageIsLeftAlone() {
        PackageManager pm = context.getPackageManager();
        assertNull(StoreIdentity.packageInfo(pm, "com.example.other", PackageManager.GET_SIGNATURES));
    }

    @Test public void pausedOrOffItAnswersNothing() {
        PackageManager pm = context.getPackageManager();
        Settings.STORE_IDENTITY.save(false);
        assertNull(StoreIdentity.packageInfo(pm, ownPackage, PackageManager.GET_SIGNATURES));
    }

    @Test public void theInstallerOfTikTokReadsAsThePlayStore() {
        PackageManager pm = context.getPackageManager();
        pm.setInstallerPackageName(ownPackage, "com.morphe.manager");
        assertEquals(StoreIdentity.STORE, StoreIdentity.installerFor(pm, ownPackage));
    }

    @Test public void theInstallerReadsAsThePickedStore() {
        PackageManager pm = context.getPackageManager();
        pm.setInstallerPackageName(ownPackage, "com.morphe.manager");
        Settings.STORE_IDENTITY_INSTALLER.save("com.sec.android.app.samsungapps");
        assertEquals("com.sec.android.app.samsungapps", StoreIdentity.installerFor(pm, ownPackage));
    }

    /** A value off the list, from an edited backup, can't make PineDrama read an arbitrary package. */
    @Test public void aStoreOffTheListReadsAsThePlayStore() {
        PackageManager pm = context.getPackageManager();
        pm.setInstallerPackageName(ownPackage, "com.morphe.manager");
        Settings.STORE_IDENTITY_INSTALLER.save("com.example.anything");
        assertEquals(StoreIdentity.STORE, StoreIdentity.installerFor(pm, ownPackage));
    }

    @Test public void theSettingsRowOffersEveryStoreThePlayStoreFirst() {
        String[] installers = StoreIdentity.installers();
        assertEquals(4, installers.length);
        assertEquals(StoreIdentity.STORE, installers[0]);
        assertEquals(Settings.STORE_IDENTITY_INSTALLER.defaultValue, installers[0]);
    }

    @Test public void anotherPackageGetsTheRealCallWithWhatItThrows() {
        PackageManager pm = context.getPackageManager();
        // Not PineDrama's own package, so it gets exactly what the real call gives, a throw included.
        assertEquals(outcome(() -> pm.getInstallerPackageName("com.example.other")),
                outcome(() -> StoreIdentity.installerFor(pm, "com.example.other")));
        Settings.STORE_IDENTITY.save(false);
        assertEquals(outcome(() -> pm.getInstallerPackageName("com.example.other")),
                outcome(() -> StoreIdentity.installerFor(pm, "com.example.other")));
    }

    /** What a call returned, or the kind of exception it threw. */
    private static Object outcome(java.util.concurrent.Callable<String> call) {
        try {
            return "returned " + call.call();
        } catch (Exception thrown) {
            return thrown.getClass();
        }
    }

    @Test public void offTheInstallerReadsAsItReallyIs() {
        PackageManager pm = context.getPackageManager();
        pm.setInstallerPackageName(ownPackage, "com.morphe.manager");
        Settings.STORE_IDENTITY.save(false);
        assertEquals("com.morphe.manager", StoreIdentity.installerFor(pm, ownPackage));
    }

    /** Log diagnostics names the store PineDrama was told, once per store rather than once per read. */
    @Test public void anAnsweredInstallerReadIsLoggedOncePerStore() {
        PackageManager pm = context.getPackageManager();
        pm.setInstallerPackageName(ownPackage, "com.morphe.manager");
        BaseSettings.DEBUG.save(true);
        try {
            StoreIdentity.installerFor(pm, ownPackage);
            StoreIdentity.installerFor(pm, ownPackage);
            Settings.STORE_IDENTITY_INSTALLER.save("com.sec.android.app.samsungapps");
            StoreIdentity.installerFor(pm, ownPackage);
            Settings.STORE_IDENTITY.save(false);
            StoreIdentity.installerFor(pm, ownPackage);
            assertEquals(Arrays.asList(StoreIdentity.STORE, "com.sec.android.app.samsungapps"), answersLogged());
        } finally {
            BaseSettings.DEBUG.save(false);
        }
    }

    /** PineDrama reads its installer at a cold start, before anyone turns Log diagnostics on. */
    @Test public void aReadBeforeLoggingIsOnStillLeavesTheStoreToLog() {
        PackageManager pm = context.getPackageManager();
        pm.setInstallerPackageName(ownPackage, "com.morphe.manager");
        BaseSettings.DEBUG.save(false);
        StoreIdentity.installerFor(pm, ownPackage);
        BaseSettings.DEBUG.save(true);
        try {
            StoreIdentity.installerFor(pm, ownPackage);
            assertEquals(Arrays.asList(StoreIdentity.STORE), answersLogged());
        } finally {
            BaseSettings.DEBUG.save(false);
        }
    }

    /**
     * From Android 9 a read can ask for the signing certificates and read the SigningInfo instead.
     * PineDrama's passkey sign-in check hashes its own that way, and the wrapper's answer used to
     * pass it through with the patcher's key.
     */
    @Test public void aSigningCertificateReadOfPineDramaGetsItsCertificate() {
        PackageManager pm = context.getPackageManager();
        signWithPatcherKey(ownPackage);
        PackageInfo info = StoreIdentity.packageInfo(pm, ownPackage, StoreIdentity.GET_SIGNING_CERTIFICATES);
        assertNotNull("a signing certificate read of its own package should be answered", info);
        assertNotNull("the answer lost the SigningInfo", info.signingInfo);
        byte[] store = StoreIdentity.signatures()[0].toByteArray();
        Signature[] signers = StoreSigningInfo.apkContentsSignersOf(info.signingInfo);
        assertEquals(1, signers.length);
        assertArrayEquals(store, signers[0].toByteArray());
        Signature[] history = StoreSigningInfo.signingCertificateHistoryOf(info.signingInfo);
        assertEquals(1, history.length);
        assertArrayEquals(store, history[0].toByteArray());
        assertFalse(StoreSigningInfo.hasMultipleSignersOf(info.signingInfo));
    }

    @Test public void anotherPackagesSigningCertificatesReadAsTheyAre() throws Exception {
        PackageManager pm = context.getPackageManager();
        PackageInfo other = new PackageInfo();
        other.packageName = "com.example.other";
        other.applicationInfo = new android.content.pm.ApplicationInfo();
        other.applicationInfo.packageName = other.packageName;
        other.signingInfo = signingInfo(PATCHER_KEY);
        org.robolectric.Shadows.shadowOf(pm).installPackage(other);
        assertNull(StoreIdentity.packageInfo(pm, "com.example.other", StoreIdentity.GET_SIGNING_CERTIFICATES));
        SigningInfo real = pm.getPackageInfo("com.example.other", StoreIdentity.GET_SIGNING_CERTIFICATES).signingInfo;
        assertArrayEquals(PATCHER_KEY, StoreSigningInfo.apkContentsSignersOf(real)[0].toByteArray());
    }

    @Test public void offPineDramasSigningCertificatesReadAsTheyAre() throws Exception {
        PackageManager pm = context.getPackageManager();
        signWithPatcherKey(ownPackage);
        Settings.STORE_IDENTITY.save(false);
        assertNull(StoreIdentity.packageInfo(pm, ownPackage, StoreIdentity.GET_SIGNING_CERTIFICATES));
        SigningInfo real = pm.getPackageInfo(ownPackage, StoreIdentity.GET_SIGNING_CERTIFICATES).signingInfo;
        assertArrayEquals(PATCHER_KEY, StoreSigningInfo.apkContentsSignersOf(real)[0].toByteArray());
    }

    /**
     * Pause is for comparing with stock PineDrama, which carries the store's certificate and
     * installer. A paused #16 search went out with the patcher's certificate instead and was read
     * as the store identity not helping, so a pause leaves it answering.
     */
    @Test public void pausedItStillAnswersAsTheStoreBuild() {
        PackageManager pm = context.getPackageManager();
        pm.setInstallerPackageName(ownPackage, "com.morphe.manager");
        Settings.STORE_IDENTITY.resetToDefault();
        Settings.STORE_IDENTITY_INSTALLER.resetToDefault();
        setPaused(true);
        try {
            assertTrue("paused, PineDrama's own package isn't answered", StoreIdentity.answersFor(ownPackage));
            PackageInfo info = StoreIdentity.packageInfo(pm, ownPackage, PackageManager.GET_SIGNATURES);
            assertNotNull("paused, a read of its own certificate went unanswered", info);
            assertArrayEquals(StoreIdentity.signatures()[0].toByteArray(), info.signatures[0].toByteArray());
            assertEquals(StoreIdentity.STORE, StoreIdentity.installerFor(pm, ownPackage));
        } finally {
            setPaused(false);
        }
    }

    static void setPaused(boolean paused) {
        ReflectionHelpers.callStaticMethod(Setting.class, "setPausedForProcess",
                ReflectionHelpers.ClassParameter.from(boolean.class, paused));
    }

    /** A DER blob standing in for the patcher's key; only its bytes are compared. */
    private static final byte[] PATCHER_KEY = {0x30, 0x03, 0x02, 0x01, 0x07};

    private void signWithPatcherKey(String packageName) {
        org.robolectric.Shadows.shadowOf(context.getPackageManager())
                .getInternalMutablePackageInfo(packageName).signingInfo = signingInfo(PATCHER_KEY);
    }

    private static SigningInfo signingInfo(byte[] der) {
        SigningInfo info = new SigningInfo();
        ShadowSigningInfo shadow = Shadow.extract(info);
        shadow.setSignatures(new Signature[]{new Signature(der)});
        return info;
    }

    static List<String> answersLogged() {
        String prefix = "Store identity: PineDrama's installer read answered ";
        List<String> answers = new ArrayList<>();
        for (ShadowLog.LogItem item : ShadowLog.getLogs()) {
            if (item.msg == null) continue;
            int at = item.msg.indexOf(prefix);
            if (at >= 0) answers.add(item.msg.substring(at + prefix.length()).trim());
        }
        return answers;
    }
}
