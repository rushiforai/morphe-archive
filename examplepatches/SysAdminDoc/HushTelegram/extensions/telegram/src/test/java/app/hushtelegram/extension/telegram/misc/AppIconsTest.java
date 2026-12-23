/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.hushtelegram.extension.shared.SettingsContextRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Telegram's icon list with HushTelegram's icons after its own (#157). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class AppIconsTest {
    /** Stands in for Telegram's icon enum: what its constructor is given. */
    static final class Icon {
        final List<Object> made;
        Icon(Object... made) { this.made = Arrays.asList(made); }
    }

    private static final String ICONS = "Red:11;Blue:22";

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private final Icon[] stock = { new Icon("DEFAULT"), new Icon("VINTAGE") };
    private final List<String> asked = new ArrayList<>();

    /** Every picture has an id, counted up from 100 in the order they're asked for. */
    private int picture(String name) {
        asked.add(name);
        return 99 + asked.size();
    }

    private static Object make(String constant, int position, String entry, int background, int foreground, int title) {
        return new Icon(constant, position, entry, background, foreground, title);
    }

    @Test public void eachColorFollowsTelegramsOwnIconsWithItsEntryPicturesAndName() {
        Object[] all = AppIcons.added(stock, ICONS, this::picture, AppIconsTest::make);
        assertEquals("Telegram's field takes nothing else", Icon[].class, all.getClass());
        assertEquals(4, all.length);
        assertSame(stock[0], all[0]);
        assertSame(stock[1], all[1]);
        assertEquals(Arrays.asList("HUSH_RED", 2, "HushRedIcon", 100, 101, 11), ((Icon) all[2]).made);
        assertEquals(Arrays.asList("HUSH_BLUE", 3, "HushBlueIcon", 102, 103, 22), ((Icon) all[3]).made);
        assertEquals(Arrays.asList("hush_icon_red_background", "hush_icon_red_foreground",
                "hush_icon_blue_background", "hush_icon_blue_foreground"), asked);
        assertEquals("the list Telegram handed over is left alone", 2, stock.length);
    }

    @Test public void aMissingPictureAddsNoneOfThem() {
        for (String missing : new String[]{"hush_icon_red_background", "hush_icon_blue_foreground"}) {
            assertSame(missing, stock, AppIcons.added(stock, ICONS,
                    name -> name.equals(missing) ? 0 : 7, AppIconsTest::make));
        }
    }

    @Test public void anIconThatCantBeMadeAddsNoneOfThem() {
        assertSame(stock, AppIcons.added(stock, ICONS, this::picture,
                (constant, position, entry, background, foreground, title) -> position == 3 ? null : new Icon()));
    }

    @Test public void theAppsOwnListComesBackWhenAnythingGoesWrong() {
        // This app has none of the pictures, and a list that can't be read throws on the way.
        assertSame(stock, AppIcons.withOurs(stock, ICONS));
        assertSame(stock, AppIcons.withOurs(stock, "Red"));
        assertSame(stock, AppIcons.withOurs(stock, null));
        assertNull(AppIcons.withOurs(null, ICONS));
    }
}
