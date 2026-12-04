/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-02.
 * Written by lavinhoque33, 2026-11-29.
 */
package app.morphe.extension.music.patches.navigation;

import static org.junit.Assert.assertEquals;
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
public class SamplesTabTest {
    /** What the stock pivot item class reads back from the serialized Samples tab. */
    private record Parsed(String id, String title, int icon, String params, int sequenceProvider,
                          String sequenceParams, int inputType, int pageUiType, String parentTab, int videoType,
                          int presenterType, int experienceType) { }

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
        Settings.RESTORE_NAVIGATION_SAMPLES_TAB.resetToDefault();
        Settings.HIDE_NAVIGATION_SAMPLES_BUTTON.resetToDefault();
        Settings.HIDE_NAVIGATION_SEARCH_TAB.resetToDefault();
        Settings.REPLACE_NAVIGATION_SAMPLES_BUTTON.resetToDefault();
        setInternetReachable(true);
    }

    @Test
    public void missingSamplesTabIsInsertedOnceAfterHome() throws IOException {
        var factory = new FactoryTab("FEmusic_library_landing");
        var home = new Tab("FEmusic_home");
        var explore = new Tab("FEmusic_explore");
        var tabs = List.of(home, explore, factory);

        List<?> restored = SamplesTab.withSamplesTab(tabs, false, true, "Samples");

        assertEquals(4, restored.size());
        assertSame(home, restored.get(0));
        assertEquals("FEmusic_immersive", ((NavigationPatch.PivotTab) restored.get(1)).rvxPivotBrowseId());
        assertSame(explore, restored.get(2));
        assertSame(factory, restored.get(3));
        assertEquals(1, factory.built().size());
        assertEquals(List.of(home, explore, factory), tabs);
    }

    @Test
    public void builtTabCarriesTheGlobalSamplesFeedAsATabCommand() throws IOException {
        var factory = new FactoryTab("FEmusic_home");

        SamplesTab.withSamplesTab(List.of(factory), false, true, "Samples");

        assertEquals(new Parsed(
                "FEmusic_immersive", // the identifier the app keeps for the Samples tab
                "Samples",
                1060, // TAB_SAMPLES
                "KgIIAjAJ", // reel parameters of the Samples feed
                2, // REEL_WATCH_SEQUENCE_PROVIDER_RPC: the next videos come from the sequence request
                "QgIIAg==", // sequence parameters of the global feed, as the server accepts them
                2, // REEL_WATCH_INPUT_TYPE_SEEDLESS: no seed video, so the feed is the global one
                171502,
                "FEmusic_immersive", // names the tab the command comes from: tab mode, not a preview
                8, // REEL_VIDEO_TYPE_MUSIC_SAMPLES
                2, // REEL_WATCH_PRESENTER_TYPE_SAMPLES
                3 // REEL_WATCH_EXPERIENCE_TYPE_MUSIC_SAMPLES
        ), factory.built().get(0));
    }

    @Test
    public void presentSamplesTabLeavesTheListUntouched() throws IOException {
        var factory = new FactoryTab("FEmusic_home");
        var tabs = List.of(factory, new Tab("FEmusic_immersive"), new Tab("FEmusic_explore"));

        assertSame(tabs, SamplesTab.withSamplesTab(tabs, false, true, "Samples"));
        assertTrue(factory.built().isEmpty());
    }

    @Test
    public void tabHiddenByTheUserOrOfflineIsNotAdded() throws IOException {
        var factory = new FactoryTab("FEmusic_home");
        var tabs = List.of(factory, new Tab("FEmusic_explore"));

        assertSame(tabs, SamplesTab.withSamplesTab(tabs, true, true, "Samples"));
        assertSame(tabs, SamplesTab.withSamplesTab(tabs, false, false, "Samples"));
        assertTrue(factory.built().isEmpty());
    }

    @Test
    public void listWithoutAFactoryOrWithoutHomeStaysSafe() throws IOException {
        var plain = List.of(new Tab("FEmusic_home"), new Tab("FEmusic_explore"), "FEmusic_library_landing");
        assertSame(plain, SamplesTab.withSamplesTab(plain, false, true, "Samples"));

        var factory = new FactoryTab("FEmusic_explore");
        List<?> restored = SamplesTab.withSamplesTab(List.of(factory), false, true, "Samples");
        assertEquals(2, restored.size());
        assertEquals("FEmusic_immersive", ((NavigationPatch.PivotTab) restored.get(0)).rvxPivotBrowseId());
        assertSame(factory, restored.get(1));
    }

    @Test
    public void hooksKeepTheListWhileTheSettingIsOff() {
        var tabs = List.of(new FactoryTab("FEmusic_home"), new Tab("FEmusic_explore"));

        assertSame(tabs, NavigationPatch.filterSearchTab(tabs));
        assertSame(tabs, NavigationPatch.filterLegacySearchTab(tabs));
        assertNull(SamplesTab.restore(null));
    }

    @Test
    public void olderAppWithoutSamplesNeverGetsTheTabEvenWhenTheSettingIsOn() {
        var context = RuntimeEnvironment.getApplication();
        PackageInfo olderApp = new PackageInfo();
        olderApp.packageName = context.getPackageName();
        olderApp.versionName = "6.20.51";
        olderApp.applicationInfo = context.getApplicationInfo();
        Shadows.shadowOf(context.getPackageManager()).installPackage(olderApp);
        Settings.RESTORE_NAVIGATION_SAMPLES_TAB.save(true);
        var tabs = List.of(new FactoryTab("FEmusic_home"), new Tab("FEmusic_explore"));

        assertSame(tabs, SamplesTab.restore(tabs));
        assertSame(tabs, NavigationPatch.filterSearchTab(tabs));
    }

    @Test
    public void hooksInsertTheTabBetweenHomeAndExploreWhenTheSettingIsOn() {
        Settings.RESTORE_NAVIGATION_SAMPLES_TAB.save(true);
        var home = new FactoryTab("FEmusic_home");
        var explore = new Tab("FEmusic_explore");
        var library = new Tab("FEmusic_library_landing");
        var tabs = List.of(home, explore, library);

        List<?> restored = NavigationPatch.filterSearchTab(tabs);
        assertEquals(List.of("FEmusic_home", "FEmusic_immersive", "FEmusic_explore", "FEmusic_library_landing"),
                ids(restored));

        // Applying the hook to a list that already has the tab adds nothing.
        assertSame(restored, SamplesTab.restore(restored));
        assertEquals(1, home.built().size());

        assertEquals(ids(restored), ids(NavigationPatch.filterLegacySearchTab(tabs)));
    }

    @Test
    public void hooksComposeWithHidingTheSearchTab() {
        Settings.RESTORE_NAVIGATION_SAMPLES_TAB.save(true);
        Settings.HIDE_NAVIGATION_SEARCH_TAB.save(true);
        var tabs = List.of(new FactoryTab("FEmusic_home"), new Tab("FEsearch"), new Tab("FEmusic_explore"));

        List<?> restored = NavigationPatch.filterSearchTab(tabs);

        assertEquals(List.of("FEmusic_home", "FEmusic_immersive", "FEmusic_explore"), ids(restored));
        assertNotSame(tabs, restored);
    }

    @Test
    public void hooksSkipTheTabForHiddenSamplesButtonAndOfflineDevice() {
        Settings.RESTORE_NAVIGATION_SAMPLES_TAB.save(true);
        var tabs = List.of(new FactoryTab("FEmusic_home"), new Tab("FEmusic_explore"));

        Settings.HIDE_NAVIGATION_SAMPLES_BUTTON.save(true);
        assertSame(tabs, NavigationPatch.filterSearchTab(tabs));

        Settings.HIDE_NAVIGATION_SAMPLES_BUTTON.save(false);
        setInternetReachable(false);
        assertSame(tabs, NavigationPatch.filterSearchTab(tabs));
    }

    @Test
    public void replacingTheSamplesButtonStillGetsTheTabToReplace() {
        Settings.RESTORE_NAVIGATION_SAMPLES_TAB.save(true);
        Settings.REPLACE_NAVIGATION_SAMPLES_BUTTON.save(true);
        var tabs = List.of(new FactoryTab("FEmusic_home"), new Tab("FEmusic_explore"));

        assertEquals(List.of("FEmusic_home", "FEmusic_immersive", "FEmusic_explore"),
                ids(NavigationPatch.filterSearchTab(tabs)));
    }

    private static List<String> ids(List<?> tabs) {
        List<String> ids = new ArrayList<>();
        for (Object tab : tabs) {
            ids.add(((NavigationPatch.PivotTab) tab).rvxPivotBrowseId());
        }
        return ids;
    }

    private static void setInternetReachable(boolean reachable) {
        ConnectivityManager manager = RuntimeEnvironment.getApplication().getSystemService(ConnectivityManager.class);
        ShadowConnectivityManager shadow = Shadows.shadowOf(manager);
        NetworkCapabilities capabilities = ShadowNetworkCapabilities.newInstance();
        if (reachable) {
            Shadows.shadowOf(capabilities).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
            Shadows.shadowOf(capabilities).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        }
        shadow.setNetworkCapabilities(manager.getActiveNetwork(), capabilities);
    }

    /** Reads a serialized pivot item the way its stock class would: identifier, command, title and icon. */
    private static Parsed parseTab(byte[] bytes) throws IOException {
        String id = null;
        String title = null;
        int icon = -1;
        Command command = null;

        CodedInputStream in = CodedInputStream.newInstance(bytes);
        for (int tag = in.readTag(); tag != 0; tag = in.readTag()) {
            switch (tag >>> 3) {
                case 1 -> id = in.readString();
                case 2 -> command = parseCommand(in.readByteArray());
                case 3 -> title = firstString(in.readByteArray(), 1, 1);
                case 5 -> icon = firstVarint(in.readByteArray(), 1);
                default -> throw new AssertionError("unexpected pivot item field " + (tag >>> 3));
            }
        }

        return new Parsed(id, title, icon, command.params, command.sequenceProvider, command.sequenceParams,
                command.inputType, command.pageUiType, command.parentTab, command.videoType, command.presenterType,
                command.experienceType);
    }

    private static final class Command {
        String params;
        int sequenceProvider = -1;
        String sequenceParams;
        int inputType = -1;
        int pageUiType = -1;
        String parentTab;
        int videoType = -1;
        int presenterType = -1;
        int experienceType = -1;
    }

    /** The command of the tab: only the reel watch endpoint extension (139608561) is expected. */
    private static Command parseCommand(byte[] bytes) throws IOException {
        Command command = new Command();
        CodedInputStream in = CodedInputStream.newInstance(bytes);
        for (int tag = in.readTag(); tag != 0; tag = in.readTag()) {
            if (tag >>> 3 != 139608561) {
                throw new AssertionError("unexpected command field " + (tag >>> 3));
            }

            CodedInputStream endpoint = CodedInputStream.newInstance(in.readByteArray());
            for (int field = endpoint.readTag(); field != 0; field = endpoint.readTag()) {
                switch (field >>> 3) {
                    case 11 -> command.params = endpoint.readString();
                    case 12 -> command.sequenceProvider = endpoint.readInt32();
                    case 13 -> command.sequenceParams = endpoint.readString();
                    case 15 -> command.inputType = endpoint.readInt32();
                    case 27 -> command.pageUiType = endpoint.readInt32();
                    case 30 -> command.parentTab = endpoint.readString();
                    case 31 -> command.videoType = endpoint.readInt32();
                    case 39 -> command.presenterType = firstVarint(endpoint.readByteArray(), 1);
                    case 50 -> command.experienceType = firstVarint(endpoint.readByteArray(), 2);
                    default -> throw new AssertionError("unexpected reel field " + (field >>> 3));
                }
            }
        }
        return command;
    }

    /** The string at {@code innerField} of the message at {@code outerField}, e.g. the text of the first run. */
    private static String firstString(byte[] bytes, int outerField, int innerField) throws IOException {
        CodedInputStream outer = CodedInputStream.newInstance(bytes);
        for (int tag = outer.readTag(); tag != 0; tag = outer.readTag()) {
            if (tag >>> 3 != outerField) {
                outer.skipField(tag);
                continue;
            }

            CodedInputStream inner = CodedInputStream.newInstance(outer.readByteArray());
            for (int field = inner.readTag(); field != 0; field = inner.readTag()) {
                if (field >>> 3 == innerField) {
                    return inner.readString();
                }
                inner.skipField(field);
            }
        }
        return null;
    }

    private static int firstVarint(byte[] bytes, int field) throws IOException {
        CodedInputStream in = CodedInputStream.newInstance(bytes);
        for (int tag = in.readTag(); tag != 0; tag = in.readTag()) {
            if (tag >>> 3 == field) {
                return in.readInt32();
            }
            in.skipField(tag);
        }
        return -1;
    }
}
