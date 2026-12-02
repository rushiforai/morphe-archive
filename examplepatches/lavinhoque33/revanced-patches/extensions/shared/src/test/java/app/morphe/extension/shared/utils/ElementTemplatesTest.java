/*
 * Copyright (C) 2026 lavinhoque33
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-01.
 *
 * Ported from Morphe. See NOTICE for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.extension.shared.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ElementTemplatesTest {
    private static final String[] BOTH_EXTENSIONS = {"lockup.eml|8c3f", "lockup.e|8c3f"};
    private static final String[] VARIANTS = {
            "lockup.eml-fe|8c3f", "lockup.e-fe|8c3f", "lockup.eml-js|8c3f", "lockup.e-js-fe|8c3f", "lockup.e-w|8c3f",
            "lockup.eml-js-fe|8c3f", "lockup.e-a_1|8c3f",
    };
    private static final String[] OTHER_NAMES = {
            "lockup.eml_x|8c3f", "lockup.element|8c3f", "lockup.e_x|8c3f", "lockup.emlx|8c3f", "lockup.ex|8c3f",
            "lockup.e.|8c3f", "lockup_thumbnail.eml|8c3f", "video_lockup.e|8c3f", "Lockup.e|8c3f", "lockup.|8c3f",
            "lockup.eml", "lockup.e", "lockup.e-w", "lockup.e-w!|8c3f", "lockup.e-w x|8c3f",
    };

    @Test
    public void bothExtensionsAndEveryVariantAreTheSameTemplate() {
        for (String name : concat(BOTH_EXTENSIONS, VARIANTS)) {
            int separator = name.indexOf('|');
            assertEquals(name, separator, ElementTemplates.endOfName(name, 0, "lockup.e"));
            assertEquals(name, 5 + separator, ElementTemplates.endOfName("root|" + name, 5, "lockup.e"));
            assertTrue(name, ElementTemplates.startsWithTemplate(name, "lockup.e"));
            assertTrue(name, ElementTemplates.isTemplateUri(name, "lockup.e"));
            assertTrue(name, ElementTemplates.isTemplateUri(name + "|", "lockup.e"));
        }
    }

    @Test
    public void namesThatOnlyStartWithTheTemplateAreNotTheTemplate() {
        for (String name : OTHER_NAMES) {
            assertEquals(name, -1, ElementTemplates.endOfName(name, 0, "lockup.e"));
            assertFalse(name, ElementTemplates.isTemplateUri(name, "lockup.e"));
        }
        // The template is the root, which no other name is a part of.
        assertEquals(-1, ElementTemplates.endOfName("lockup.e|8c3f", 0, "kup.e"));
        assertEquals(-1, ElementTemplates.endOfName("lockup.eml|8c3f", 0, "video_lockup.e"));
        assertEquals(-1, ElementTemplates.endOfName("lockup.e|8c3f", 1, "lockup.e"));
    }

    @Test
    public void identifiersWithoutTheHashAreTemplatesToo() {
        for (String name : new String[] {"lockup.e", "lockup.eml", "lockup.e-w", "lockup.eml-js-fe", "lockup.e|"}) {
            assertTrue(name, ElementTemplates.startsWithTemplate(name, "lockup.e"));
        }
        for (String name : new String[] {"lockup", "lockup.", "lockup.element", "lockup.eml_x", "lockup.e_x",
                "lockup.emlx", "", "video_lockup.e"}) {
            assertFalse(name, ElementTemplates.startsWithTemplate(name, "lockup.e"));
        }
    }

    @Test
    public void templateUriNeedsAHexHash() {
        assertTrue(ElementTemplates.isTemplateUri("lockup.e|8c3f407b04ae7a1f", "lockup.e"));
        assertTrue(ElementTemplates.isTemplateUri("lockup.e-w|0", "lockup.e"));
        assertTrue(ElementTemplates.isTemplateUri("lockup.eml-fe|214590|", "lockup.e"));

        for (String uri : new String[] {"lockup.e|", "lockup.e|default", "lockup.e|8C3F", "lockup.e|8c3f|CellType|",
                "lockup.e|8c3f|8c3f", "lockup.e|-8c3f", "lockup.e|8c3f ", " lockup.e|8c3f", "lockup.e|8c3f\n"}) {
            assertFalse(uri, ElementTemplates.isTemplateUri(uri, "lockup.e"));
        }
        assertFalse(ElementTemplates.isTemplateUri("video_lockup.e|8c3f", "lockup.e"));
        assertFalse(ElementTemplates.isTemplateUri("lockup.e|8c3f", "video_lockup.e"));
    }

    @Test
    public void templateIsFoundOnlyAsAWholeComponentOfAPath() {
        String eml = "lockup.eml-fe|8c3f407b04ae7a1f|CellType|button.eml-fe|d9973e6a|button_inner.eml-fe|8be5|";
        String e = "lockup.e-fe|8c3f407b04ae7a1f|CellType|button.e-fe|d9973e6a|button_inner.e-fe|8be5|";
        for (String path : new String[] {eml, e}) {
            assertEquals(0, ElementTemplates.indexOfTemplate(path, "lockup.e"));
            assertEquals(path.indexOf("|button.") + 1, ElementTemplates.indexOfTemplate(path, "button.e"));
            assertEquals(path.indexOf("button_inner."), ElementTemplates.indexOfTemplate(path, "button_inner.e"));
            assertEquals(-1, ElementTemplates.indexOfTemplate(path, "toggle_button.e"));
            assertEquals(-1, ElementTemplates.indexOfTemplate(path, "inner.e"));
            assertEquals(-1, ElementTemplates.indexOfTemplate(path, "utton.e"));
        }
        assertEquals(-1, ElementTemplates.indexOfTemplate("button_inner.e|1|button_banner.e-fe|2|", "button.e"));
        assertEquals(-1, ElementTemplates.indexOfTemplate("a|button.eml_x|1|button.element|2|", "button.e"));
        assertEquals(-1, ElementTemplates.indexOfTemplate("a|button.e", "button.e"));
        assertEquals(-1, ElementTemplates.indexOfTemplate("", "button.e"));
        assertEquals(2, ElementTemplates.indexOfTemplate("a|button.e|1|", "button.e"));
    }

    @Test
    public void textOfAnElementHasATemplateNameOnlyWithAVariantOrAHash() {
        for (String text : new String[] {"lockup.eml", "lockup.eml-fe|8c3f", "lockup.e|8c3f", "lockup.e-w|8c3f",
                "lockup.e-js-fe|8c3f", "lockup.e-a|", "video_lockup.eml_x|8c3f", "a|b.e|8c3f", "x lockup.e|8c3f"}) {
            assertTrue(text, ElementTemplates.hasTemplate(text));
        }
        for (String text : new String[] {"", "example.com", "e.g. the .e", "a .e b", "https://example.com/.e", ".e",
                "video.element|x", "Hello.exe|1", "lockup.e-", "lockup.e_x|8c3f", "a.e-w", "a.e-w text|b",
                "mail.e-w!"}) {
            assertFalse(text, ElementTemplates.hasTemplate(text));
        }

        assertEquals(6, ElementTemplates.indexOfExtension("lockup.e-w|8c3f", 0));
        assertEquals(6, ElementTemplates.indexOfExtension("lockup.eml-fe|8c3f", 0));
        assertEquals(12, ElementTemplates.indexOfExtension("title lockup.e|8c3f", 5));
        assertEquals(-1, ElementTemplates.indexOfExtension("lockup.e-w|8c3f", 7));
    }

    private static String[] concat(String[] first, String[] second) {
        String[] result = new String[first.length + second.length];
        System.arraycopy(first, 0, result, 0, first.length);
        System.arraycopy(second, 0, result, first.length, second.length);
        return result;
    }
}
