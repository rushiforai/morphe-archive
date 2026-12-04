/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;

import com.google.protobuf.CodedInputStream;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowConnectivityManager;
import org.robolectric.shadows.ShadowNetworkCapabilities;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class SettingsTabTest {
    /** What the stock pivot item class reads back from the serialized Settings tab. */
    private record Parsed(String id, String title, int icon, boolean hasCommand) { }

    private record Tab(String rvxPivotBrowseId) implements NavigationPatch.PivotTab { }

    private record BuiltTab(Parsed parsed) implements NavigationPatch.PivotTab {
        @Override
        public String rvxPivotBrowseId() {
            return parsed.id();
        }
    }

    /** A stock pivot item: knows its ID and builds another tab of its class from serialized bytes. */
    private record FactoryTab(String rvxPivotBrowseId, List<Parsed> built)
            implements NavigationPatch.PivotTab, SamplesTab.PivotTabFactory {
        FactoryTab(String id) {
            this(id, new ArrayList<>());
        }

        @Override
        public Object rvxPivotTabFromBytes(byte[] bytes) {
            try {
                Parsed parsed = parseTab(bytes);
                built.add(parsed);
                return new BuiltTab(parsed);
            } catch (IOException ex) {
                throw new AssertionError(ex);
            }
        }
    }

    @Before
    public void setUp() {
        var context = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = context.getPackageName();
        packageInfo.versionName = "9.45.51";
        packageInfo.applicationInfo = context.getApplicationInfo();
        Shadows.shadowOf(context.getPackageManager()).installPackage(packageInfo);
        Utils.setContext(context);
        Settings.SHOW_NAVIGATION_SETTINGS_BUTTON.resetToDefault();
        Settings.RESTORE_NAVIGATION_SAMPLES_TAB.resetToDefault();
        Settings.HIDE_NAVIGATION_SEARCH_TAB.resetToDefault();
        setInternetReachable();
    }

    @Test
    public void builtTabHasTheSettingsIconTheLabelAndNoPage() throws IOException {
        var factory = new FactoryTab("FEmusic_home");

        SettingsTab.withSettingsTab(List.of(factory), "Settings");

        assertEquals(new Parsed("rvx_settings", "Settings", 44, false), factory.built().get(0));
    }

    @Test
    public void settingsTabIsAppendedOnceAfterTheOtherTabs() throws IOException {
        var home = new FactoryTab("FEmusic_home");
        var explore = new Tab("FEmusic_explore");
        var library = new Tab("FEmusic_library_landing");
        var tabs = List.of(home, explore, library);

        List<?> withSettings = SettingsTab.withSettingsTab(tabs, "Settings");

        assertEquals(List.of("FEmusic_home", "FEmusic_explore", "FEmusic_library_landing", "rvx_settings"),
                ids(withSettings));
        assertEquals(List.of(home, explore, library), tabs);

        // Applying the hook to a list that already has the tab adds nothing.
        assertSame(withSettings, SettingsTab.withSettingsTab(withSettings, "Settings"));
        assertEquals(1, home.built().size());
    }

    @Test
    public void listWithoutAFactoryStaysTheSame() throws IOException {
        var tabs = List.of(new Tab("FEmusic_home"), new Tab("FEmusic_explore"), "FEmusic_library_landing");

        assertSame(tabs, SettingsTab.withSettingsTab(tabs, "Settings"));
    }

    @Test
    public void hooksKeepTheListWhileTheSettingIsOff() {
        var tabs = List.of(new FactoryTab("FEmusic_home"), new Tab("FEmusic_explore"));

        assertSame(tabs, NavigationPatch.filterSearchTab(tabs));
        assertSame(tabs, NavigationPatch.filterLegacySearchTab(tabs));
        assertNull(SettingsTab.add(null));
    }

    @Test
    public void hooksAppendTheSettingsTabWhenTheSettingIsOn() {
        Settings.SHOW_NAVIGATION_SETTINGS_BUTTON.save(true);
        var tabs = List.of(new FactoryTab("FEmusic_home"), new Tab("FEmusic_explore"));

        assertEquals(List.of("FEmusic_home", "FEmusic_explore", "rvx_settings"),
                ids(NavigationPatch.filterSearchTab(tabs)));
        assertEquals(List.of("FEmusic_home", "FEmusic_explore", "rvx_settings"),
                ids(NavigationPatch.filterLegacySearchTab(tabs)));
    }

    @Test
    public void hooksComposeWithRestoringSamplesAndHidingTheSearchTab() {
        Settings.SHOW_NAVIGATION_SETTINGS_BUTTON.save(true);
        Settings.RESTORE_NAVIGATION_SAMPLES_TAB.save(true);
        Settings.HIDE_NAVIGATION_SEARCH_TAB.save(true);
        var tabs = List.of(new FactoryTab("FEmusic_home"), new Tab("FEsearch"), new Tab("FEmusic_explore"));

        List<?> result = NavigationPatch.filterSearchTab(tabs);

        assertEquals(List.of("FEmusic_home", "FEmusic_immersive", "FEmusic_explore", "rvx_settings"), ids(result));
        assertNotSame(tabs, result);
    }

    @Test
    public void onlyTheSettingsIconOfTheButtonIsTakenOverWhileTheSettingIsOn() {
        assertFalse(SettingsTab.isSettingsTab("SETTINGS"));

        Settings.SHOW_NAVIGATION_SETTINGS_BUTTON.save(true);

        assertTrue(SettingsTab.isSettingsTab("SETTINGS"));
        assertFalse(SettingsTab.isSettingsTab("TAB_MUSIC_PREMIUM"));
        assertFalse(SettingsTab.isSettingsTab(""));
    }

    /** Samples is only restored while the device is online. */
    private static void setInternetReachable() {
        ConnectivityManager manager = RuntimeEnvironment.getApplication().getSystemService(ConnectivityManager.class);
        ShadowConnectivityManager shadow = Shadows.shadowOf(manager);
        NetworkCapabilities capabilities = ShadowNetworkCapabilities.newInstance();
        Shadows.shadowOf(capabilities).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        Shadows.shadowOf(capabilities).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        shadow.setNetworkCapabilities(manager.getActiveNetwork(), capabilities);
    }

    private static List<String> ids(List<?> tabs) {
        List<String> ids = new ArrayList<>();
        for (Object tab : tabs) {
            ids.add(((NavigationPatch.PivotTab) tab).rvxPivotBrowseId());
        }
        return ids;
    }

    /** Reads a serialized pivot item the way its stock class would: identifier, command, title and icon. */
    private static Parsed parseTab(byte[] bytes) throws IOException {
        String id = null;
        String title = null;
        int icon = -1;
        boolean hasCommand = false;

        CodedInputStream in = CodedInputStream.newInstance(bytes);
        for (int tag = in.readTag(); tag != 0; tag = in.readTag()) {
            switch (tag >>> 3) {
                case 1 -> id = in.readString();
                case 2 -> {
                    hasCommand = true;
                    in.skipField(tag);
                }
                case 3 -> title = nestedString(in.readByteArray());
                case 5 -> icon = nestedVarint(in.readByteArray());
                default -> throw new AssertionError("unexpected pivot item field " + (tag >>> 3));
            }
        }

        return new Parsed(id, title, icon, hasCommand);
    }

    /** The text of the first run of a title. */
    private static String nestedString(byte[] title) throws IOException {
        CodedInputStream runs = CodedInputStream.newInstance(title);
        CodedInputStream run = CodedInputStream.newInstance(readField(runs, 1));
        for (int tag = run.readTag(); tag != 0; tag = run.readTag()) {
            if (tag >>> 3 == 1) {
                return run.readString();
            }
            run.skipField(tag);
        }
        return null;
    }

    private static int nestedVarint(byte[] icon) throws IOException {
        CodedInputStream in = CodedInputStream.newInstance(icon);
        for (int tag = in.readTag(); tag != 0; tag = in.readTag()) {
            if (tag >>> 3 == 1) {
                return in.readInt32();
            }
            in.skipField(tag);
        }
        return -1;
    }

    private static byte[] readField(CodedInputStream in, int field) throws IOException {
        for (int tag = in.readTag(); tag != 0; tag = in.readTag()) {
            if (tag >>> 3 == field) {
                return in.readByteArray();
            }
            in.skipField(tag);
        }
        throw new AssertionError("missing field " + field);
    }
}
