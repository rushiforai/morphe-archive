/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.shared.patches.components;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import app.morphe.extension.music.patches.components.MusicShelfTitleFilter;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class MusicShelfTitleFilterTest {
    private static final String IDENTIFIER = "music_horizontal_shelf.eml-fe|2d51c4a6f80b3e17";
    private static final String ROOT_PATH = IDENTIFIER + "|CellType|";
    private static final String HEADER_TEMPLATE = "music_shelf_header.eml-fe|ea5638087b264c17";

    /**
     * Header titles, in the order of {@link #shelfSettings()}.
     */
    private static final String[] SHELF_TITLES = {
            "Albums for you",
            "Ask for music",
            "Keep listening",
            "Live performances",
            "Recaps",
            "Shows for you",
    };

    /**
     * Settings need the application context, which a test only sets in {@link #setUp()},
     * so they must not be read by a static initializer of the test class.
     */
    private static BooleanSetting[] shelfSettings() {
        return new BooleanSetting[]{
                Settings.HIDE_ALBUMS_FOR_YOU_SHELF,
                Settings.HIDE_ASK_FOR_MUSIC_SHELF,
                Settings.HIDE_KEEP_LISTENING_SHELF,
                Settings.HIDE_LIVE_PERFORMANCES_SHELF,
                Settings.HIDE_RECAPS_SHELF,
                Settings.HIDE_SHOWS_FOR_YOU_SHELF,
        };
    }

    @Before
    public void setUp() throws Exception {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "9.40.51";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);

        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, application);

        for (BooleanSetting setting : shelfSettings()) {
            setting.save(false);
        }
    }

    private static StringFilterGroup group(Filter filter, BooleanSetting setting) {
        return filter.pathCallbacks.stream()
                .filter(group -> group.setting == setting)
                .findFirst().orElseThrow();
    }

    /**
     * Protocol buffer of a shelf root cell: the header template, some unrelated fields, then the title
     * behind its length byte and the item cells that follow the header.
     */
    private static byte[] shelfBuffer(String title) {
        return concat(
                ascii("\u0012\u0007music_horizontal_shelf.eml-fe|2d51c4a6f80b3e17 "),
                ascii("*" + HEADER_TEMPLATE + "* capabilities|0"),
                new byte[]{0x0A, 0x01, 0x08, 0x12},
                protoString(title),
                new byte[]{0x18, 0x01},
                protoString("music_shelf_header_key"),
                ascii(",music_list_item_card.eml-fe|7c19b0a2")
        );
    }

    private static byte[] protoString(String text) {
        byte[] bytes = ascii(text);
        return concat(new byte[]{(byte) bytes.length}, bytes);
    }

    /**
     * FlatBuffers store the same string behind a little endian 32 bit length.
     */
    private static byte[] flatBufferString(String text) {
        byte[] bytes = ascii(text);
        return concat(new byte[]{(byte) bytes.length, 0, 0, 0}, bytes, new byte[]{0});
    }

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.ISO_8859_1);
    }

    private static byte[] concat(byte[]... parts) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] part : parts) {
            out.write(part, 0, part.length);
        }
        return out.toByteArray();
    }

    private static boolean filters(Filter filter, BooleanSetting setting, String identifier, String path,
                                   byte[] buffer) {
        return filter.isFiltered(null, identifier, "", path, buffer, group(filter, setting),
                Filter.FilterContentType.PATH, 0);
    }

    @Test
    public void shelvesStayVisibleByDefault() {
        Filter filter = new MusicShelfTitleFilter();

        for (BooleanSetting setting : shelfSettings()) {
            assertFalse(setting.key, setting.get());
            // A switch that needs a restart is left out of the search, so a disabled shelf costs nothing.
            assertFalse(setting.key, group(filter, setting).includeInSearch());
        }
    }

    @Test
    public void everySettingHasOneRootCellGroup() {
        Filter filter = new MusicShelfTitleFilter();

        for (BooleanSetting setting : shelfSettings()) {
            long groups = filter.pathCallbacks.stream().filter(group -> group.setting == setting).count();
            assertEquals(setting.key, 1, groups);
        }
        assertEquals(shelfSettings().length, filter.pathCallbacks.size());
        assertTrue(filter.identifierCallbacks.isEmpty());
    }

    @Test
    public void everyShelfIsHiddenByItsOwnTitleOnly() {
        Filter filter = new MusicShelfTitleFilter();
        BooleanSetting[] settings = shelfSettings();

        for (int shelf = 0; shelf < SHELF_TITLES.length; shelf++) {
            byte[] buffer = shelfBuffer(SHELF_TITLES[shelf]);

            for (int setting = 0; setting < settings.length; setting++) {
                boolean filtered = filters(filter, settings[setting], IDENTIFIER, ROOT_PATH, buffer);
                assertEquals(SHELF_TITLES[shelf] + " with " + settings[setting].key, shelf == setting, filtered);
            }
        }
    }

    @Test
    public void optInEnablesTheGroupOfTheShelfOnly() {
        Settings.HIDE_RECAPS_SHELF.save(true);
        Filter filter = new MusicShelfTitleFilter();

        for (BooleanSetting setting : shelfSettings()) {
            assertEquals(setting.key, setting == Settings.HIDE_RECAPS_SHELF, group(filter, setting).includeInSearch());
        }
        assertTrue(filters(filter, Settings.HIDE_RECAPS_SHELF, IDENTIFIER, ROOT_PATH, shelfBuffer("Recaps")));
    }

    @Test
    public void onlyTheRootCellOfTheShelfIsHidden() {
        Filter filter = new MusicShelfTitleFilter();
        byte[] buffer = shelfBuffer("Keep listening");

        assertTrue(filters(filter, Settings.HIDE_KEEP_LISTENING_SHELF, IDENTIFIER, ROOT_PATH, buffer));
        assertFalse(filters(filter, Settings.HIDE_KEEP_LISTENING_SHELF, IDENTIFIER,
                ROOT_PATH + "music_list_item_card.eml-fe|7c19b0a2|CellType|", buffer));
        assertFalse(filters(filter, Settings.HIDE_KEEP_LISTENING_SHELF, IDENTIFIER,
                "feed.eml-fe|0123|CellType|" + ROOT_PATH, buffer));
        assertFalse(filters(filter, Settings.HIDE_KEEP_LISTENING_SHELF, IDENTIFIER,
                IDENTIFIER + "|ContainerType|", buffer));
    }

    @Test
    public void shelfWithoutHeaderIsKept() {
        Filter filter = new MusicShelfTitleFilter();
        byte[] noHeader = concat(
                ascii("\u0012\u0007music_horizontal_shelf.eml-fe|2d51c4a6f80b3e17 "),
                protoString("Keep listening")
        );

        assertFalse(filters(filter, Settings.HIDE_KEEP_LISTENING_SHELF, IDENTIFIER, ROOT_PATH, noHeader));
        assertFalse(filters(filter, Settings.HIDE_KEEP_LISTENING_SHELF, IDENTIFIER, ROOT_PATH, new byte[0]));
    }

    @Test
    public void otherShelfTitleIsKept() {
        Filter filter = new MusicShelfTitleFilter();

        assertFalse(filters(filter, Settings.HIDE_KEEP_LISTENING_SHELF, IDENTIFIER, ROOT_PATH,
                shelfBuffer("Your daily discover")));
        assertFalse(filters(filter, Settings.HIDE_KEEP_LISTENING_SHELF, IDENTIFIER, ROOT_PATH,
                shelfBuffer("Keep listening to this")));
        assertFalse(filters(filter, Settings.HIDE_RECAPS_SHELF, IDENTIFIER, ROOT_PATH,
                shelfBuffer("Weekly Recaps")));
    }

    @Test
    public void songWithTheTitleOfAShelfIsNotAHeader() {
        Filter filter = new MusicShelfTitleFilter();

        // The word shows up without a length in front of it, as a part of a longer text.
        byte[] inLongerText = concat(
                ascii("*" + HEADER_TEMPLATE + "* "),
                protoString("Your daily discover"),
                protoString("Best of Recaps and Keep listening mixes")
        );
        assertFalse(filters(filter, Settings.HIDE_RECAPS_SHELF, IDENTIFIER, ROOT_PATH, inLongerText));
        assertFalse(filters(filter, Settings.HIDE_KEEP_LISTENING_SHELF, IDENTIFIER, ROOT_PATH, inLongerText));
    }

    @Test
    public void titleFarAfterTheHeaderBelongsToAnItem() {
        Filter filter = new MusicShelfTitleFilter();
        byte[] filler = new byte[4096];
        Arrays.fill(filler, (byte) 0x20);

        byte[] itemTitle = concat(
                ascii("*" + HEADER_TEMPLATE + "* "),
                protoString("Your daily discover"),
                filler,
                protoString("Recaps")
        );
        assertFalse(filters(filter, Settings.HIDE_RECAPS_SHELF, IDENTIFIER, ROOT_PATH, itemTitle));
    }

    @Test
    public void flatBufferHeaderIsRecognized() {
        Filter filter = new MusicShelfTitleFilter();
        byte[] buffer = concat(
                ascii("music_shelf_header.eml-fe|ea5638087b264c17"),
                new byte[]{0, 0, 0},
                flatBufferString("Live performances"),
                ascii("music_list_item_card.eml-fe|7c19b0a2")
        );

        assertTrue(filters(filter, Settings.HIDE_LIVE_PERFORMANCES_SHELF, IDENTIFIER, ROOT_PATH, buffer));
        assertFalse(filters(filter, Settings.HIDE_RECAPS_SHELF, IDENTIFIER, ROOT_PATH, buffer));
    }

    @Test
    public void legacyBridgeHidesOnlyTheShelfRootCell() {
        Filter filter = new MusicShelfTitleFilter();
        StringFilterGroup group = group(filter, Settings.HIDE_SHOWS_FOR_YOU_SHELF);
        byte[] buffer = shelfBuffer("Shows for you");

        assertTrue(filter.isFiltered(ROOT_PATH, IDENTIFIER, "", buffer, group, Filter.FilterContentType.PATH, 0));
        assertFalse(filter.isFiltered(ROOT_PATH, IDENTIFIER, "", shelfBuffer("Your daily discover"), group,
                Filter.FilterContentType.PATH, 0));
        assertFalse(filter.isFiltered(ROOT_PATH + "item.eml-fe|1|CellType|", IDENTIFIER, "", buffer, group,
                Filter.FilterContentType.PATH, 0));
    }
}
