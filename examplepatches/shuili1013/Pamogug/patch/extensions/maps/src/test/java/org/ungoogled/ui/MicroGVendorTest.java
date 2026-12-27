package org.ungoogled.ui;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** MicroG-RE 8 moved from app.revanced.android.gms to app.morphe.android.gms; Maps follows the installed one. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public final class MicroGVendorTest {
    private final Context context = RuntimeEnvironment.getApplication();

    private void install(String name, boolean enabled) {
        PackageInfo info = new PackageInfo();
        info.packageName = name;
        info.applicationInfo = new ApplicationInfo();
        info.applicationInfo.packageName = name;
        info.applicationInfo.enabled = enabled;
        shadowOf(context.getPackageManager()).installPackage(info);
    }

    @Test public void withoutMicrogTheEarlierNamesStay() {
        assertEquals("app.revanced", MicroG.findVendor(context));
        assertFalse(MicroG.installed(context));
    }

    @Test public void theNewPackageIsUsedWhenItIsTheOnlyOne() {
        install("app.morphe.android.gms", true);
        assertEquals("app.morphe", MicroG.findVendor(context));
        assertTrue(MicroG.installed(context));
    }

    @Test public void theEarlierPackageKeepsAnExistingAccountWorking() {
        install("app.morphe.android.gms", true);
        install("app.revanced.android.gms", true);
        assertEquals("app.revanced", MicroG.findVendor(context));
    }

    @Test public void aDisabledPackageIsPassedOver() {
        install("app.revanced.android.gms", false);
        install("app.morphe.android.gms", true);
        assertEquals("app.morphe", MicroG.findVendor(context));
    }

    @Test public void everyPlayServicesNameFollowsTheVendor() {
        String[][] names = {
            {"com.google", "app.morphe"},
            {"subscribedfeeds", "app.morphe.subscribedfeeds"},
            {"com.google.android.gms", "app.morphe.android.gms"},
            {"com.google.android.gms.auth.accounts", "app.morphe.android.gms.auth.accounts"},
            {"com.google.android.c2dm.permission.SEND", "app.morphe.android.c2dm.permission.SEND"},
            {"com.google.android.providers.gsf.permission.READ_GSERVICES", "app.morphe.android.providers.gsf.permission.READ_GSERVICES"},
            {"content://com.google.android.gsf.gservices/prefix", "content://app.morphe.android.gsf.gservices/prefix"},
            {"content://com.google.android.gms.phenotype/x", "content://app.morphe.android.gms.phenotype/x"},
            {"content://com.google.settings/partner", "content://app.morphe.settings/partner"},
            {"content://subscribedfeeds/feeds", "content://app.morphe.subscribedfeeds/feeds"},
            {"com.googlemail", "com.googlemail"},
        };
        for (String[] name : names) assertEquals(name[1], MicroG.nameFor("app.morphe", name[0]));
        assertSame("app.revanced.android.gms", MicroG.nameFor("app.revanced", "com.google.android.gms"));
    }

    @Test public void bothRenamedLocationServicesAreRecognised() {
        for (String vendor : new String[]{"com.google", "app.revanced", "app.morphe"})
            assertTrue(vendor, MicroG.isLocationAction(vendor + ".android.location.internal.GoogleLocationManagerService.START"));
        assertFalse(MicroG.isLocationAction("com.google.android.gms.location.reporting.service.START"));
        assertFalse(MicroG.isLocationAction(null));
    }
}
