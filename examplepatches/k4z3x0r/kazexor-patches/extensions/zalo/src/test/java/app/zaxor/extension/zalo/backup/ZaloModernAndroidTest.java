package app.zaxor.extension.zalo.backup;

import static org.junit.Assert.*;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.net.Uri;
import app.zaxor.extension.zalo.chat.ChatHeadAction;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35, 36}, manifest = Config.NONE)
public class ZaloModernAndroidTest {
    private final Context context = RuntimeEnvironment.getApplication();

    private void install(MicroGProvider provider, boolean enabled) {
        PackageInfo info = new PackageInfo();
        info.packageName = provider.packageName;
        info.applicationInfo = new ApplicationInfo();
        info.applicationInfo.packageName = info.packageName;
        info.applicationInfo.enabled = enabled;
        Shadows.shadowOf(context.getPackageManager()).installPackage(info);
    }

    @Test public void legacyOnlyThenBoth() {
        assertNull(ZaloMicroGSupport.provider(context));
        install(MicroGProvider.REVANCED, true);
        assertEquals("app.revanced", ZaloMicroGSupport.accountType(context));
        install(MicroGProvider.MORPHE, true);
        assertEquals("app.morphe", ZaloMicroGSupport.accountType(context));
        assertEquals("app.morphe.android.gms", ZaloMicroGSupport.providerPackage(context));
    }

    @Test public void disabledModernDoesNotMaskLegacy() {
        install(MicroGProvider.MORPHE, false);
        install(MicroGProvider.REVANCED, true);
        assertSame(MicroGProvider.REVANCED, ZaloMicroGSupport.provider(context));
    }

    @Test public void consentRejectsUnresolvedImplicitForeignAndSelectorIntents() {
        Intent unknown = new Intent("test.nonexistent.CONSENT");
        assertNull(ZaloMicroGSupport.sanitizeConsentIntent(context, unknown));
        assertNull(ZaloMicroGSupport.sanitizeConsentIntent(context, new Intent(unknown).setPackage("other.app")));
        assertNull(ZaloMicroGSupport.sanitizeConsentIntent(context,
            new Intent(unknown).setClassName("app.morphe.android.gms", "missing.Activity")));
        unknown.setSelector(new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.org")));
        assertNull(ZaloMicroGSupport.sanitizeConsentIntent(context, unknown));
    }

    @Test public void privateMiniChatReceiverRegistersAndUnregisters() {
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override public void onReceive(Context c, Intent i) { }
        };
        ChatHeadAction.registerMiniChatReceiver(context, receiver, new IntentFilter("test.MINI_CHAT"));
        context.unregisterReceiver(receiver);
    }
}
