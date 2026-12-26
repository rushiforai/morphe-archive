/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowPackageManager;
import org.robolectric.shadows.ShadowToast;

import java.util.EnumSet;

import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.preference.LogBufferManager;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class GoogleSignInReadinessTest {
    private static final String MICRO_G = "app.revanced.android.gms";
    private static final String MICRO_G_8 = "app.morphe.android.gms";
    private static final String SERVICE = MICRO_G + ".auth.api.identity.service.signin.START";
    private static final String SPOOF = MICRO_G + ".SPOOFED_PACKAGE_SIGNATURE";
    private static final String MISSING_TOAST = "Install MicroG 7 to use Google sign-in.";
    private static final String DISABLED_TOAST = "Turn on microG-RE to use Google sign-in.";
    private static final String SILENT_TOAST = "microG-RE didn't answer. Open it, then try again.";

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private Context context;
    private ShadowPackageManager pm;

    @Before public void setUp() {
        context = RuntimeEnvironment.getApplication();
        pm = Shadows.shadowOf(context.getPackageManager());
        PushReadiness.gmsCoreForTests = true;
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.GMS_CORE_SUPPORT, PatchFamily.SPOOF_SIGNATURE);
    }

    @After public void restore() {
        PushReadiness.gmsCoreForTests = null;
        MicroGTarget.vendorForTests = null;
        PatchFamily.inBuildForTests = null;
        GoogleSignInReadiness.lastRequest = "none this launch";
        ShadowToast.reset();
    }

    private void installMicroG(boolean enabled) {
        installMicroG(MICRO_G, "7.3.0", enabled);
    }

    private void installMicroG(String packageName, String version, boolean enabled) {
        PackageInfo info = new PackageInfo();
        info.packageName = packageName;
        info.versionName = version;
        info.applicationInfo = new ApplicationInfo();
        info.applicationInfo.packageName = packageName;
        info.applicationInfo.enabled = enabled;
        pm.installPackage(info);
    }

    private void addSignInService(String owner) {
        ComponentName service = new ComponentName(owner, owner + ".SignIn");
        pm.addServiceIfNotPresent(service).enabled = true;
        pm.addIntentFilterForService(service, new IntentFilter(SERVICE));
    }

    private String report() {
        return String.join("\n", GoogleSignInReadiness.REPORT.lines());
    }

    private static String toast() {
        ShadowLooper.shadowMainLooper().idle();
        return ShadowToast.getTextOfLatestToast();
    }

    @Test public void microGMissingSaysToInstallItAndNothingRetries() {
        GoogleSignInReadiness.requestFailed(new Exception("17: API: Identity not available on this device"));
        assertEquals(MISSING_TOAST, toast());
        assertEquals("One failure, one message", 1, ShadowToast.shownToastCount());
        String report = report();
        assertTrue(report, report.contains("last_request: failed api_unavailable"));
        assertTrue(report, report.contains("microg_re: missing"));
        assertTrue(report, report.contains("signin_service: none"));
    }

    @Test public void microGDisabledSaysToTurnItOn() {
        installMicroG(false);
        GoogleSignInReadiness.requestFailed(new Exception("3: disabled"));
        assertEquals(DISABLED_TOAST, toast());
        String report = report();
        assertTrue(report, report.contains("microg_re: installed, version 7.3.0, disabled"));
        assertTrue(report, report.contains("last_request: failed service_disabled"));
    }

    /** The two versions install side by side, so the report and the messages name the one this build talks to. */
    @Test public void thePickedMicroGInstalledIsTheOneTheReportChecks() {
        MicroGTarget.vendorForTests = "app.morphe";
        installMicroG(MICRO_G_8, "8.0.0", true);
        String report = report();
        assertTrue(report, report.contains("microg_target: MicroG 8 (app.morphe.android.gms)"));
        assertTrue(report, report.contains("microg_re: installed, version 8.0.0, enabled"));
        assertTrue(report, report.contains("microg_other: MicroG 7 missing"));
        assertNull(MicroGTarget.mismatch(context));
        assertTrue(GoogleSignInReadiness.signsInThroughMicroG());
        GoogleSignInReadiness.requestFailed(new Exception("8: refused"));
        assertEquals(SILENT_TOAST, toast());
    }

    @Test public void onlyTheOtherMicroGInstalledIsSaidInPlainWords() {
        installMicroG(MICRO_G_8, "8.0.0", true);
        assertMismatch("MicroG 7", "MicroG 8", "microg_other: MicroG 8 installed, version 8.0.0, enabled. This build can't use it, only MicroG 7");
        installMicroG(true);
        assertNull("both installed", MicroGTarget.mismatch(context));
        pm.deletePackage(MICRO_G_8);
        ShadowToast.reset();
        MicroGTarget.vendorForTests = "app.morphe";
        assertMismatch("MicroG 8", "MicroG 7", "microg_other: MicroG 7 installed, version 7.3.0, enabled. This build can't use it, only MicroG 8");
        PushReadiness.gmsCoreForTests = false;
        assertNull("a stock build has no microG-RE to miss", MicroGTarget.mismatch(context));
    }

    private void assertMismatch(String picked, String other, String line) {
        String report = report();
        assertTrue(report, report.contains("microg_re: missing"));
        assertTrue(report, report.contains(line));
        assertEquals("This build uses " + picked + ", but this phone only has " + other + ", so Google sign-in and push "
                + "notifications don't work. Install " + picked + ", or patch again and pick " + other
                + " in GmsCore support's options.", MicroGTarget.mismatch(context));
        assertFalse("the provider answers for itself", GoogleSignInReadiness.signsInThroughMicroG());
        GoogleSignInReadiness.requestFailed(new Exception("17: nope"));
        assertEquals("Install " + picked + ". This build can't use " + other + ".", toast());
    }

    @Test public void aRefusalWithMicroGOnSaysItDidntAnswer() {
        installMicroG(true);
        addSignInService(MICRO_G);
        GoogleSignInReadiness.requestFailed(new Exception("8: refused"));
        assertEquals(SILENT_TOAST, toast());
        String report = report();
        assertTrue(report, report.contains("microg_re: installed, version 7.3.0, enabled"));
        assertTrue(report, report.contains("signin_service: microg-re"));
        assertTrue(report, report.contains("last_request: failed internal"));
    }

    @Test public void cancelingIsNotedAndShowsNothing() {
        installMicroG(true);
        GoogleSignInReadiness.requestFailed(new Exception("16: Cancelled by the user"));
        assertNull(toast());
        String report = report();
        assertTrue(report, report.contains("last_request: failed canceled"));
    }

    @Test public void anotherPackageAnsweringIsReportedWithoutItsName() {
        installMicroG(true);
        addSignInService("private.account123.other");
        String report = report();
        assertTrue(report, report.contains("signin_service: other package (redacted)"));
        assertFalse(report, report.contains("account123"));
    }

    @Test public void noExceptionTextOrUnknownStatusReachesTheReport() {
        for (String text : new String[]{"person@example.com: token=abc", "99999: person@example.com", "999: person@example.com", null, ""}) {
            ShadowToast.reset();
            GoogleSignInReadiness.requestFailed(new Exception(text));
            String report = report();
            assertTrue(report, report.contains("last_request: failed other"));
            assertFalse(report, report.contains("person@example.com"));
            assertFalse(report, report.contains("token"));
        }
    }

    @Test public void statusReadsOnlyLeadingDigits() {
        assertEquals(17, GoogleSignInReadiness.statusOf(new Exception("17: API not available")));
        assertEquals(8, GoogleSignInReadiness.statusOf(new Exception("8: ")));
        assertEquals(-1, GoogleSignInReadiness.statusOf(new Exception(": no digits")));
        assertEquals(-1, GoogleSignInReadiness.statusOf(new Exception("a1: letters")));
        assertEquals(-1, GoogleSignInReadiness.statusOf(new Exception("no colon")));
        assertEquals(-1, GoogleSignInReadiness.statusOf(null));
    }

    @Test public void aStockBuildDoesNothingAndReportsThePlayServicesPath() {
        PushReadiness.gmsCoreForTests = false;
        PatchFamily.inBuildForTests = EnumSet.noneOf(PatchFamily.class);
        GoogleSignInReadiness.requestFailed(new Exception("17: nope"));
        assertNull(toast());
        String report = report();
        assertTrue(report, report.contains("gmscore_support: not in build"));
        assertTrue(report, report.contains("spoof_signature: not in build"));
        assertTrue(report, report.contains("provider_path: play services"));
        assertFalse(report, report.contains("microg_re"));
        assertFalse(report, report.contains("last_request"));
    }

    @Test public void reportNamesWhatWasPatchedAndNeverClaimsASignIn() throws Exception {
        String report = report();
        assertTrue(report, report.contains("gmscore_support: in build"));
        assertTrue(report, report.contains("spoof_signature: in build"));
        assertTrue(report, report.contains("provider_path: microg-re"));
        assertTrue(report, report.contains("spoof_metadata: missing"));
        assertTrue(report, report.contains("last_request: none this launch"));
        assertTrue(report, report.contains("local checks don't prove a sign-in finishes"));

        ApplicationInfo own = context.getPackageManager().getApplicationInfo(context.getPackageName(), PackageManager.GET_META_DATA);
        own.metaData = new Bundle();
        own.metaData.putString(SPOOF, "abc");
        PackageInfo installed = context.getPackageManager().getPackageInfo(context.getPackageName(), PackageManager.GET_META_DATA);
        installed.applicationInfo.metaData = own.metaData;
        pm.installPackage(installed);
        report = report();
        assertTrue(report, report.contains("spoof_metadata: present"));
        assertFalse("the value stays out", report.contains("abc"));
    }

    @Test public void reportSaysWhetherMicroGShowsGooglePinterestsOwnPackage() throws Exception {
        assertTrue(report(), report().contains("spoof_package: missing"));
        for (String[] shape : new String[][] {{"com.pinterest", "pinterest"}, {"com.pinterest.hushpinterest", "other"}}) {
            ApplicationInfo own = context.getPackageManager().getApplicationInfo(context.getPackageName(), PackageManager.GET_META_DATA);
            own.metaData = new Bundle();
            own.metaData.putString(SPOOF, "abc");
            own.metaData.putString(MICRO_G + ".SPOOFED_PACKAGE_NAME", shape[0]);
            PackageInfo installed = context.getPackageManager().getPackageInfo(context.getPackageName(), PackageManager.GET_META_DATA);
            installed.applicationInfo.metaData = own.metaData;
            pm.installPackage(installed);
            String report = report();
            assertTrue(report, report.contains("spoof_package: " + shape[1]));
            assertTrue(report, report.contains("spoof_metadata: present"));
            assertFalse("a copy's own package stays out", report.contains("hushpinterest"));
        }
    }

    @Test public void withoutMicroGTheFrameworkCredentialProviderAnswersForItself() {
        PatchFamily.registerDiagnostics();
        assertFalse(GoogleSignInReadiness.signsInThroughMicroG());
        String export = LogBufferManager.buildExportText();
        assertTrue(export, export.contains("Android's credential provider kept without microG-RE"));
    }

    @Test public void withMicroGTheFrameworkCredentialProviderStepsAside() {
        installMicroG(true);
        assertTrue(GoogleSignInReadiness.signsInThroughMicroG());
        installMicroG(false);
        assertTrue("A disabled microG-RE is still the sign-in route", GoogleSignInReadiness.signsInThroughMicroG());
    }

    @Test public void beforeTheSettingsAreReadyTheProviderStepsAsideAsBefore() {
        boolean[] answer = new boolean[1];
        SettingsContextRule.beforeThePauseIsDecided(() -> answer[0] = GoogleSignInReadiness.signsInThroughMicroG());
        assertTrue(answer[0]);
    }

    @Test public void whenAndroidCantSayTheProviderStepsAsideAsBefore() {
        Context failing = new ContextWrapper(context) {
            @Override public PackageManager getPackageManager() {
                throw new IllegalStateException("package manager gone");
            }
        };
        Context broken = new ContextWrapper(context) {
            @Override public PackageManager getPackageManager() {
                throw new NoClassDefFoundError("package manager class");
            }
        };
        SettingsContextRule.withContext(failing, () -> assertTrue("microG-RE's state unknown", GoogleSignInReadiness.signsInThroughMicroG()));
        SettingsContextRule.withContext(broken, () -> assertTrue("the check itself failed", GoogleSignInReadiness.signsInThroughMicroG()));
        SettingsContextRule.withContext(null, () -> assertTrue("no context", GoogleSignInReadiness.signsInThroughMicroG()));
        assertFalse("and with Android answering again, the provider answers for itself", GoogleSignInReadiness.signsInThroughMicroG());
    }

    @Test public void aStockBuildLeavesTheFrameworkCredentialProviderAlone() {
        installMicroG(true);
        PushReadiness.gmsCoreForTests = false;
        assertFalse(GoogleSignInReadiness.signsInThroughMicroG());
    }

    /** The credential types androidx's options carry, from androidx.credentials and googleid. */
    @Test public void onlyAGoogleIdOptionGoesToMicroGWithOrWithoutIt() {
        PatchFamily.registerDiagnostics();
        String google = "com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL";
        assertTrue("without microG-RE, so its message shows", GoogleSignInReadiness.isGoogleIdOption(google));
        installMicroG(true);
        assertTrue("with it", GoogleSignInReadiness.isGoogleIdOption(google));
        for (String other : new String[]{"android.credentials.TYPE_PASSWORD_CREDENTIAL",
                "androidx.credentials.TYPE_PUBLIC_KEY_CREDENTIAL", "androidx.credentials.TYPE_RESTORE_CREDENTIAL",
                "androidx.credentials.TYPE_DIGITAL_CREDENTIAL", google + "x", "", null}) {
            assertFalse(String.valueOf(other), GoogleSignInReadiness.isGoogleIdOption(other));
        }
        String export = LogBufferManager.buildExportText();
        assertTrue(export, export.contains("Google sign-in option in a credential request"));
        PushReadiness.gmsCoreForTests = false;
        assertFalse("a stock build", GoogleSignInReadiness.isGoogleIdOption(google));
    }

    @Test public void theSectionIsInTheExportAndAFailureCounts() {
        PatchFamily.registerDiagnostics();
        GoogleSignInReadiness.requestFailed(new Exception("17: person@example.com"));
        ShadowLooper.shadowMainLooper().idle();
        String export = LogBufferManager.buildExportText();
        assertTrue(export, export.contains("[GOOGLE SIGN-IN READINESS]"));
        assertTrue(export, export.contains("last_request: failed api_unavailable"));
        assertFalse(export, export.contains("person@example.com"));
        assertTrue(export, export.contains("Google sign-in request failed"));
    }
}
