package app.template.extension.extension;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class GmsCoreSupportPatchTest {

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
}
