/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-13.
 */

package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.ClipData;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.RemoteException;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.runtime.MusicTargetProtocol;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class MusicButtonMountRouteTest {
    private static final String PLAYER = "test.music_player";
    private static final Uri NATIVE_LINK = Uri.parse("vnd.youtube.music://music.youtube.com/watch?v=aB0_12-xyzQ");
    private static final Uri WATCH_LINK = Uri.parse("https://music.youtube.com/watch?v=aB0_12-xyzQ");

    private final PackageManager manager = RuntimeEnvironment.getApplication().getPackageManager();

    @Test
    public void nativeLinkWinsOverWebFallbackWhenThePlayerHandlesBoth() {
        registerLauncher(true);
        register(view(NATIVE_LINK), PLAYER + ".NativeLinkHandler", true);
        register(view(WATCH_LINK), PLAYER + ".WebLinkHandler", true);

        Intent result = route();
        assertEquals(PLAYER, result.getPackage());
        assertEquals(NATIVE_LINK, result.getData());
    }

    @Test
    public void webFallbackRemainsPackageScopedImplicitWhenThePlayerHasSeveralHandlers() {
        registerLauncher(true);
        register(view(WATCH_LINK), PLAYER + ".Albums", true);
        register(view(WATCH_LINK), PLAYER + ".Songs", true);

        Intent result = route();
        assertEquals(PLAYER, result.getPackage());
        assertNull(result.getComponent()); // Do not bypass Android's resolver by choosing one handler ourselves.
        assertEquals(Intent.ACTION_VIEW, result.getAction());
        assertEquals(WATCH_LINK, result.getData());
        assertNull(result.getCategories());
    }

    @Test
    public void launcherOnlyTargetIsStartedWithItsLauncherFilterNotAnUnmatchedView() {
        registerLauncher(true);
        register(view(WATCH_LINK), PLAYER + ".PrivateLinkHandler", false);

        Intent result = route();
        assertEquals(new ComponentName(PLAYER, PLAYER + ".Launcher"), result.getComponent());
        assertEquals(Intent.ACTION_MAIN, result.getAction());
        assertTrue(result.hasCategory(Intent.CATEGORY_LAUNCHER));
        assertNull(result.getData());
    }

    @Test
    public void inaccessibleLauncherFallsBackToTheNormalWebResolverWithoutForwardingGrants() {
        registerLauncher(false);
        register(view(NATIVE_LINK), PLAYER + ".LinkHandler", true);

        Intent result = route();
        assertNull(result.getComponent());
        assertNull(result.getPackage());
        assertEquals(Intent.ACTION_VIEW, result.getAction());
        assertEquals(WATCH_LINK, result.getData());
        assertNull(result.getClipData());
        assertEquals(0, result.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION);
    }

    @Test
    public void endpointRejectsAnOrdinaryAppEvenWhenItsRequestedTargetExists() throws RemoteException {
        registerLauncher(true);
        assertNotNull(MusicTargetProtocol.find(manager, PLAYER, null, null));

        MusicTargetProtocol.Endpoint endpoint = new MusicTargetProtocol.Endpoint(RuntimeEnvironment.getApplication());
        assertNull(MusicTargetProtocol.lookup(endpoint, PLAYER, null, null));
    }

    private Intent route() {
        MusicTargetProtocol.Target target = MusicTargetProtocol.find(
                manager, PLAYER, NATIVE_LINK.toString(), WATCH_LINK.toString());
        Intent stock = new Intent(Intent.ACTION_VIEW, NATIVE_LINK).setPackage("com.google.android.apps.youtube.music");
        stock.addCategory(Intent.CATEGORY_BROWSABLE);
        stock.setClipData(ClipData.newRawUri("private", Uri.parse("content://private.test/data")));
        stock.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return OverrideYouTubeMusicButtonsPatch.applyMountedRoute(stock, NATIVE_LINK, WATCH_LINK, target);
    }

    private static IntentFilter view(Uri uri) {
        IntentFilter filter = new IntentFilter(Intent.ACTION_VIEW);
        filter.addCategory(Intent.CATEGORY_DEFAULT);
        filter.addDataScheme(uri.getScheme());
        filter.addDataAuthority(uri.getHost(), null);
        return filter;
    }

    private void registerLauncher(boolean exported) {
        IntentFilter launcher = new IntentFilter(Intent.ACTION_MAIN);
        launcher.addCategory(Intent.CATEGORY_LAUNCHER);
        register(launcher, PLAYER + ".Launcher", exported);
    }

    private void register(IntentFilter filter, String name, boolean exported) {
        ApplicationInfo application = new ApplicationInfo();
        application.packageName = PLAYER;
        application.enabled = true;
        application.flags = ApplicationInfo.FLAG_INSTALLED;

        ActivityInfo activity = new ActivityInfo();
        activity.packageName = PLAYER;
        activity.name = name;
        activity.applicationInfo = application;
        activity.enabled = true;
        activity.exported = exported;

        shadowOf(manager).addOrUpdateActivity(activity);
        shadowOf(manager).addIntentFilterForActivity(new ComponentName(PLAYER, name), filter);
    }
}
