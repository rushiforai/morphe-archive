package app.hushmessenger.extension;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** GmsCore support's two checks pass only while microG-RE is installed. */
@RunWith(RobolectricTestRunner.class)
public class GmsCoreTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private Context stored;
    private java.util.Set<String> storedInstalled;
    private boolean storedPreview;

    @Before public void storeTheApplication() {
        stored = Settings.appContext;
        storedInstalled = Settings.installed;
        storedPreview = Settings.preview;
        Settings.appContext = context;
    }

    @After public void removeMicroG() {
        shadowOf(context.getPackageManager()).removePackage(GmsCore.PACKAGE);
        Settings.appContext = stored;
        Settings.installed = storedInstalled;
        Settings.preview = storedPreview;
    }

    private void install(String packageName) {
        PackageInfo info = new PackageInfo();
        info.packageName = packageName;
        shadowOf(context.getPackageManager()).installPackage(info);
    }

    /** #423: a push token Firebase saved while another MicroG install was there reads as stale; one from this install doesn't. */
    @Test public void aPushTokenFromAnotherMicroGInstallReadsAsStale() throws Exception {
        PackageInfo info = new PackageInfo();
        info.packageName = GmsCore.PACKAGE;
        info.firstInstallTime = 1_700_000_000_000L;
        shadowOf(context.getPackageManager()).installPackage(info);
        JSONObject saved = GmsCore.putTokenVersion(new JSONObject(), "appVersion", "348119500");
        assertEquals("348119500|1700000000000", saved.getString("appVersion"));
        assertTrue(GmsCore.pushTokenVersionCurrent("348119500", "348119500|1700000000000"));
        assertFalse("saved before this build, or by another MicroG", GmsCore.pushTokenVersionCurrent("348119500", "348119500"));
        assertFalse(GmsCore.pushTokenVersionCurrent("348119500", "348119500|1600000000000"));
        assertFalse("another Messenger version still asks", GmsCore.pushTokenVersionCurrent("348119580", "348119500|1700000000000"));
        Settings.appContext = null;
        assertTrue("before the settings provider stores a Context", GmsCore.pushTokenVersionCurrent("348119500", "348119500|1600000000000"));
    }

    private void sendPermission(String name, String owner, int protection) {
        android.content.pm.PermissionInfo send = new android.content.pm.PermissionInfo();
        send.name = name;
        send.packageName = owner;
        send.protectionLevel = protection;
        shadowOf(context.getPackageManager()).addPermissionInfo(send);
    }

    /** Messenger's push receiver lets MicroG's pushes through only when this build's MicroG owns the send permission at signature protection. */
    @Test public void pushesAreTrustedOnlyFromTheMicroGThatOwnsTheSendPermission() {
        String send = "app.revanced" + GmsCore.SEND_PERMISSION;
        int signature = android.content.pm.PermissionInfo.PROTECTION_SIGNATURE;
        assertFalse("no send permission at all", GmsCore.trustsPush(context));
        sendPermission(send, GmsCore.PACKAGE, signature);
        assertTrue("microG-RE owns it, signature only", GmsCore.trustsPush(context));
        assertFalse("before Messenger hands over a Context", GmsCore.trustsPush(null));
        sendPermission(send, GmsCore.PACKAGE, android.content.pm.PermissionInfo.PROTECTION_NORMAL);
        assertFalse("any app could hold it", GmsCore.trustsPush(context));
        sendPermission(send, "com.example.first", signature);
        assertFalse("another app defined it first", GmsCore.trustsPush(context));
        sendPermission(send, GmsCore.PACKAGE, signature);
        GmsCore.vendorForTests = GmsCore.MORPHE_VENDOR;
        try {
            assertFalse("a Morphe MicroG build asks about Morphe MicroG's permission", GmsCore.trustsPush(context));
            sendPermission(GmsCore.MORPHE_VENDOR + GmsCore.SEND_PERMISSION, GmsCore.MORPHE_VENDOR + ".android.gms",
                    signature | android.content.pm.PermissionInfo.PROTECTION_FLAG_PRIVILEGED);
            assertTrue("a flag beside signature protection still counts", GmsCore.trustsPush(context));
        } finally {
            GmsCore.vendorForTests = null;
        }
    }

    @Test public void withMicroGTheCheckPassesSoMessengerUsesIt() {
        install(GmsCore.PACKAGE);
        assertEquals("ConnectionResult.SUCCESS", 0, GmsCore.availability(context));
    }

    @Test public void withoutMicroGTheCheckSaysPlayServicesIsMissing() {
        assertEquals("ConnectionResult.SERVICE_MISSING", 1, GmsCore.availability(context));
    }

    @Test public void realPlayServicesAloneDoesNotCount() {
        install("com.google.android.gms");
        try {
            assertEquals("the reroute only talks to microG-RE", 1, GmsCore.availability(context));
            assertFalse(GmsCore.signsInThroughMicroG());
        } finally {
            shadowOf(context.getPackageManager()).removePackage("com.google.android.gms");
        }
    }

    @Test public void aMicroGTurnedOffInAppSettingsCountsAsDisabled() {
        install(GmsCore.PACKAGE);
        context.getPackageManager().setApplicationEnabledSetting(GmsCore.PACKAGE,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER, 0);
        assertEquals("ConnectionResult.SERVICE_DISABLED", 3, GmsCore.availability(context));
        assertFalse("the framework provider answers for itself", GmsCore.signsInThroughMicroG());
    }

    @Test public void withMicroGTheFrameworkProviderStepsAsideForIt() {
        install(GmsCore.PACKAGE);
        assertTrue("sign-in goes to microG-RE's provider", GmsCore.signsInThroughMicroG());
    }

    @Test public void withoutMicroGTheFrameworkProviderAnswersForItself() {
        assertFalse("a password manager can still offer a saved login", GmsCore.signsInThroughMicroG());
    }

    @Test public void beforeTheSettingsProviderStartsTheFrameworkProviderAnswersForItself() {
        install(GmsCore.PACKAGE);
        Settings.appContext = null;
        assertFalse(GmsCore.signsInThroughMicroG());
    }

    /** Messenger itself as GmsCore support's manifest edit leaves it, a patched (not preview) install with one control. */
    private void patchIn() throws Exception {
        PackageManager manager = context.getPackageManager();
        PackageInfo own = manager.getPackageInfo(context.getPackageName(),
                PackageManager.GET_META_DATA | PackageManager.GET_PROVIDERS | PackageManager.GET_PERMISSIONS);
        String[] had = own.requestedPermissions == null ? new String[0] : own.requestedPermissions;
        own.requestedPermissions = java.util.Arrays.copyOf(had, had.length + 1);
        own.requestedPermissions[had.length] = GmsCore.MICROG_RECEIVE;
        own.applicationInfo.metaData = new android.os.Bundle();
        own.applicationInfo.metaData.putBoolean("hush.feature.people", true);
        shadowOf(manager).installPackage(own);
    }

    @Test public void withoutThePatchPushComesFromPlayServicesWhenItsThere() {
        assertFalse(GmsCore.patchedIn(context));
        assertFalse(GmsCore.withoutPush(context));
        assertEquals("none, no Google Play services", GmsCore.pushRoute(context));
        install(GmsCore.PLAY_SERVICES);
        try {
            assertEquals("Google Play services", GmsCore.pushRoute(context));
        } finally {
            shadowOf(context.getPackageManager()).removePackage(GmsCore.PLAY_SERVICES);
        }
    }

    @Test public void withoutThePatchAPlayServicesTurnedOffGivesNoPush() {
        install(GmsCore.PLAY_SERVICES);
        try {
            context.getPackageManager().setApplicationEnabledSetting(GmsCore.PLAY_SERVICES,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER, 0);
            assertEquals("none, Google Play services is turned off", GmsCore.pushRoute(context));
            assertFalse("no warning without the patch", GmsCore.withoutPush(context));
        } finally {
            shadowOf(context.getPackageManager()).removePackage(GmsCore.PLAY_SERVICES);
        }
    }

    @Test public void aPackageManagerThatStopsAnsweringBreaksNeitherCopySetupNorTheHeader() {
        Context dead = new android.content.ContextWrapper(context) {
            @Override public PackageManager getPackageManager() {
                throw new IllegalStateException("package manager has died");
            }
        };
        assertEquals("unknown, the package manager didn't answer", GmsCore.pushRoute(dead));
        assertFalse(GmsCore.withoutPush(dead));
    }

    @Test public void patchedInWithoutMicroGMessengerHasNoPush() throws Exception {
        patchIn();
        install(GmsCore.PLAY_SERVICES);
        try {
            assertTrue(GmsCore.patchedIn(context));
            assertTrue("real Play services doesn't help once the patch points at microG-RE", GmsCore.withoutPush(context));
            assertEquals("none, GmsCore support is patched in and microG-RE isn't installed", GmsCore.pushRoute(context));
        } finally {
            shadowOf(context.getPackageManager()).removePackage(GmsCore.PLAY_SERVICES);
        }
    }

    /** #420: Dual Messenger runs as Android user 95 and can't see a microG-RE installed only in the main profile. */
    @Test public void inDualMessengerTheReportSaysMicroGIsMissingFromThatProfile() throws Exception {
        patchIn();
        int uid = android.os.Process.myUid();
        org.robolectric.shadows.ShadowProcess.setUid(95 * 100000 + uid % 100000);
        try {
            assertEquals(95, GmsCore.androidUser());
            assertEquals("none, GmsCore support is patched in and microG-RE isn't installed in this profile "
                    + "(Android user 95), which only sees apps installed in it", GmsCore.pushRoute(context));
        } finally {
            org.robolectric.shadows.ShadowProcess.setUid(uid);
        }
    }

    /**
     * #423: patched for Morphe MicroG 8.0, only its app.morphe package counts. Morphe MicroG installs beside microG-RE
     * instead of updating it, so Copy setup says when the other one is what the phone has.
     */
    @Test public void patchedForMorpheMicroGOnlyMorpheMicroGCounts() throws Exception {
        GmsCore.vendorForTests = GmsCore.MORPHE_VENDOR;
        try {
            patchIn();
            install(GmsCore.PACKAGE);
            assertEquals("microG-RE doesn't stand in for Morphe MicroG", GmsCore.SERVICE_MISSING, GmsCore.availability(context));
            assertTrue(GmsCore.withoutPush(context));
            assertEquals("none, GmsCore support is patched in and Morphe MicroG isn't installed. microG-RE is, but this build "
                    + "was patched for Morphe MicroG: patch again with GmsCore support's MicroG option on microG-RE, or install "
                    + "Morphe MicroG", GmsCore.pushRoute(context));
            install("app.morphe.android.gms");
            assertEquals(GmsCore.SUCCESS, GmsCore.availability(context));
            assertEquals("Morphe MicroG", GmsCore.pushRoute(context));
        } finally {
            GmsCore.vendorForTests = null;
            shadowOf(context.getPackageManager()).removePackage("app.morphe.android.gms");
        }
    }

    @Test public void patchedInWithMicroGPushGoesThroughIt() throws Exception {
        patchIn();
        install(GmsCore.PACKAGE);
        assertFalse(GmsCore.withoutPush(context));
        assertEquals("microG-RE", GmsCore.pushRoute(context));
    }

    @Test public void patchedInWithMicroGTurnedOffMessengerHasNoPush() throws Exception {
        patchIn();
        install(GmsCore.PACKAGE);
        context.getPackageManager().setApplicationEnabledSetting(GmsCore.PACKAGE,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER, 0);
        assertTrue(GmsCore.withoutPush(context));
        assertEquals("none, GmsCore support is patched in and microG-RE is turned off", GmsCore.pushRoute(context));
    }

    /** #173: a no-push warning on a phone where GmsCore support went in without microG-RE. */
    @Test public void theSettingsHeaderSaysSoWhenGmsCoreSupportHasNoMicroG() throws Exception {
        patchIn();
        Settings.initialize(context);
        try (var screen = org.robolectric.Robolectric.buildActivity(SettingsActivity.class).setup()) {
            android.view.View root = screen.get().getWindow().getDecorView();
            assertNull(root.findViewWithTag("preview_notice"));
            android.widget.TextView notice = root.findViewWithTag("gmscore_without_microg");
            assertNotNull(notice);
            assertEquals(android.view.View.VISIBLE, notice.getVisibility());
            assertTrue(notice.getText().toString().startsWith("GmsCore support is patched in, but microG-RE isn't installed"));
            install(GmsCore.PACKAGE);
            screen.pause().resume();
            assertEquals("installing microG-RE and coming back clears it", android.view.View.GONE, notice.getVisibility());
        }
        try (var screen = org.robolectric.Robolectric.buildActivity(SettingsActivity.class).setup()) {
            android.view.View notice = screen.get().getWindow().getDecorView().findViewWithTag("gmscore_without_microg");
            assertTrue("microG-RE installed", notice == null || notice.getVisibility() == android.view.View.GONE);
        }
    }
}
