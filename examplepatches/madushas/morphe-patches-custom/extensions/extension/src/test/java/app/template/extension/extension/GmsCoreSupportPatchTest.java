package app.template.extension.extension;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class GmsCoreSupportPatchTest {

    @Test
    public void stockGmsNameIsBuiltAtRuntime() {
        org.junit.Assert.assertEquals(
                "com.google.android.gms", GmsCoreSupportPatch.getStockGmsPackageName());
        org.junit.Assert.assertTrue(GmsCoreSupportPatch.isStockGmsPackage("com.google.android.gms"));
        org.junit.Assert.assertFalse(GmsCoreSupportPatch.isStockGmsPackage("app.morphe.android.gms"));
        org.junit.Assert.assertFalse(GmsCoreSupportPatch.isStockGmsPackage(null));
    }

    @Test
    public void locationNoticeShowsForMorpheMicroGWithMissingGrants() {
        int granted = android.content.pm.PackageManager.PERMISSION_GRANTED;
        int denied = android.content.pm.PackageManager.PERMISSION_DENIED;

        // Regression: the DEX string rewrite must not turn the vendor into "stock GMS"
        // and suppress the notice for app.morphe.android.gms.
        org.junit.Assert.assertTrue(GmsCoreSupportPatch.shouldShowLocationPermissionNotice(
                "app.morphe.android.gms", 35, true, true,
                new int[]{denied, denied, denied}));
        org.junit.Assert.assertTrue(GmsCoreSupportPatch.shouldShowLocationPermissionNotice(
                "app.morphe.android.gms", 35, true, true,
                new int[]{granted, granted, denied}));
        org.junit.Assert.assertFalse(GmsCoreSupportPatch.shouldShowLocationPermissionNotice(
                "app.morphe.android.gms", 35, true, true,
                new int[]{granted, granted, granted}));
        org.junit.Assert.assertTrue(GmsCoreSupportPatch.shouldShowLocationPermissionNotice(
                "app.revanced.android.gms", 33, true, true,
                new int[]{denied, denied, denied}));

        // Stock GMS, no host location grant/declaration, old SDK and null package stay quiet.
        org.junit.Assert.assertFalse(GmsCoreSupportPatch.shouldShowLocationPermissionNotice(
                "com.google.android.gms", 35, true, true,
                new int[]{denied, denied, denied}));
        org.junit.Assert.assertFalse(GmsCoreSupportPatch.shouldShowLocationPermissionNotice(
                "app.morphe.android.gms", 35, false, true,
                new int[]{denied, denied, denied}));
        org.junit.Assert.assertFalse(GmsCoreSupportPatch.shouldShowLocationPermissionNotice(
                "app.morphe.android.gms", 35, true, false,
                new int[]{denied, denied, denied}));
        org.junit.Assert.assertFalse(GmsCoreSupportPatch.shouldShowLocationPermissionNotice(
                "app.morphe.android.gms", 22, true, true,
                new int[]{denied, denied}));
        org.junit.Assert.assertFalse(GmsCoreSupportPatch.shouldShowLocationPermissionNotice(
                null, 35, true, true,
                new int[]{denied, denied, denied}));
    }

    @Test
    public void defaultsTargetMorpheMicroG8() {
        assertEquals("app.morphe", GmsCoreSupportPatch.getGmsCoreVendorGroupId());
        assertEquals("app.morphe.android.gms", GmsCoreSupportPatch.getGmsCorePackageName());
        assertEquals("app.morphe.gms.EXTENDED_ACCESS", GmsCoreSupportPatch.getExtendedAccessPermission());
    }

    @Test
    public void resolvesPackageAndPermissionAcrossVendorForms() {
        assertEquals("app.morphe.android.gms", GmsCoreSupportPatch.resolveGmsCorePackageName("app.morphe"));
        assertEquals("app.morphe.android.gms", GmsCoreSupportPatch.resolveGmsCorePackageName("app.morphe.android.gms"));
        assertEquals("app.revanced.android.gms", GmsCoreSupportPatch.resolveGmsCorePackageName("app.revanced"));
        assertEquals("app.revanced.android.gms", GmsCoreSupportPatch.resolveGmsCorePackageName("app.revanced.android.gms"));
        assertEquals("org.microg.gms", GmsCoreSupportPatch.resolveGmsCorePackageName("org.microg.gms"));
        assertEquals("app.morphe.android.gms", GmsCoreSupportPatch.resolveGmsCorePackageName(""));
        assertEquals("app.morphe.android.gms", GmsCoreSupportPatch.resolveGmsCorePackageName(null));

        assertEquals("app.morphe.gms.EXTENDED_ACCESS", GmsCoreSupportPatch.resolveExtendedAccessPermission("app.morphe"));
        assertEquals("app.morphe.gms.EXTENDED_ACCESS", GmsCoreSupportPatch.resolveExtendedAccessPermission("app.morphe.android.gms"));
        assertEquals("app.revanced.gms.EXTENDED_ACCESS", GmsCoreSupportPatch.resolveExtendedAccessPermission("app.revanced"));
        assertEquals("app.revanced.gms.EXTENDED_ACCESS", GmsCoreSupportPatch.resolveExtendedAccessPermission("app.revanced.android.gms"));
        assertEquals("org.microg.gms.EXTENDED_ACCESS", GmsCoreSupportPatch.resolveExtendedAccessPermission("org.microg.gms"));
        assertEquals("app.morphe.gms.EXTENDED_ACCESS", GmsCoreSupportPatch.resolveExtendedAccessPermission(""));
        assertEquals("app.morphe.gms.EXTENDED_ACCESS", GmsCoreSupportPatch.resolveExtendedAccessPermission(null));
    }

    @Test
    public void detectsHostLocationDeclaration() {
        org.junit.Assert.assertTrue(GmsCoreSupportPatch.hostDeclaresLocationPermission(
                new String[]{"android.permission.INTERNET", "android.permission.ACCESS_FINE_LOCATION"}));
        org.junit.Assert.assertTrue(GmsCoreSupportPatch.hostDeclaresLocationPermission(
                new String[]{"android.permission.ACCESS_COARSE_LOCATION"}));
        org.junit.Assert.assertFalse(GmsCoreSupportPatch.hostDeclaresLocationPermission(
                new String[]{"android.permission.INTERNET"}));
        org.junit.Assert.assertFalse(GmsCoreSupportPatch.hostDeclaresLocationPermission(null));
    }

    @Test
    public void microgLocationPermissionsTrackAndroidVersionAndMissingGrants() {
        assertEquals(2, GmsCoreSupportPatch.requiredMicrogLocationPermissions(28).length);
        assertEquals(3, GmsCoreSupportPatch.requiredMicrogLocationPermissions(29).length);
        assertEquals(3, GmsCoreSupportPatch.requiredMicrogLocationPermissions(35).length);

        int granted = android.content.pm.PackageManager.PERMISSION_GRANTED;
        int denied = android.content.pm.PackageManager.PERMISSION_DENIED;
        org.junit.Assert.assertFalse(GmsCoreSupportPatch.isMicrogLocationPermissionMissing(
                new int[]{granted, granted, granted}, 35));
        org.junit.Assert.assertTrue(GmsCoreSupportPatch.isMicrogLocationPermissionMissing(
                new int[]{denied, denied, denied}, 35));
        org.junit.Assert.assertTrue(GmsCoreSupportPatch.isMicrogLocationPermissionMissing(
                new int[]{granted, granted, denied}, 35));
        org.junit.Assert.assertFalse(GmsCoreSupportPatch.isMicrogLocationPermissionMissing(
                new int[]{granted, granted}, 28));
        org.junit.Assert.assertFalse(GmsCoreSupportPatch.isMicrogLocationPermissionMissing(
                null, 35));
    }
}
