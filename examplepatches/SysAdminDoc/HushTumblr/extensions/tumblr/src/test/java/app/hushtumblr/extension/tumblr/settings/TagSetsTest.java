/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushtumblr.extension.shared.SettingsContextRule;

/** The saved tag sets: one a line, a name, a colon and the tags with commas between them. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class TagSetsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before @After
    public void noSets() {
        TextSettings.TAG_SETS.resetToDefault();
    }

    @Test
    public void linesAreReadTheWayPeopleTypeThem() {
        assertEquals("art: my art, sketches\ncats: cats of tumblr",
                TagSets.validate("  art :#my art,, sketches , MY ART\r\n\n cats: # cats of tumblr,"));
        assertEquals("a colon in a tag stays there", "time: 10:30, late", TagSets.validate("time: 10:30, late"));
        assertEquals("East Asian marks", "猫: 猫, 日常, 写真", TagSets.validate("猫：猫，日常、写真"));
        assertEquals("", TagSets.validate(" \n "));
        assertEquals(Arrays.asList("art", "cats"), TagSets.names("art: my art\nnot a set\ncats: cats"));
        assertEquals("art: my art\ncats: cats", TagSets.readable("art: my art\nnot a set\ncats: cats"));
    }

    @Test
    public void aLineThatIsntASetIsRefused() {
        for (String line : new String[] {"no colon", ": a, b", "empty:", "empty: , #,", "art: a\nno colon"}) {
            assertNull(line, TagSets.validate(line));
        }
        assertNull("a tag longer than Tumblr takes", TagSets.validate("long: " + String.join("", Collections.nCopies(141, "a"))));
        StringBuilder thirty = new StringBuilder("many: t1");
        for (int i = 2; i <= 30; i++) thirty.append(", t").append(i);
        assertEquals(thirty.toString(), TagSets.validate(thirty.toString()));
        assertNull("more tags than a post can have", TagSets.validate(thirty + ", t31"));
    }

    @Test
    public void aPostsTagsAreKeptUnderAFreeName() {
        TagSets.Added first = TagSets.add(Arrays.asList("My: art", "sketches"));
        assertEquals("My art", first.name);
        assertFalse(first.already);
        assertEquals("My art: My: art, sketches", TextSettings.TAG_SETS.savedValue());

        assertEquals("My art 2", TagSets.add(Arrays.asList("my: art", "inks")).name.replace("my", "My"));
        TagSets.Added again = TagSets.add(Arrays.asList("SKETCHES", "#my: art"));
        assertTrue("the same tags in another order are the same set", again.already);
        assertEquals("My art", again.name);
        assertEquals(2, TagSets.all().size());
        assertNull(TagSets.add(Collections.emptyList()).name);
    }

    @Test
    public void aHiddenWordTakenBackOutIsFoundBetweenEastAsianCommasToo() {
        assertEquals("cat,bird", HiddenWords.without("cat，dog、bird", "dog"));
        assertEquals("cat，bird", HiddenWords.without("cat，bird", "dog"));
    }

    @Test
    public void linesThatArentSetsAreKeptWhenOneIsAdded() {
        TextSettings.TAG_SETS.save("half a line");
        TagSets.add(Collections.singletonList("cats"));
        assertEquals("half a line\ncats: cats", TextSettings.TAG_SETS.savedValue());
    }
}
