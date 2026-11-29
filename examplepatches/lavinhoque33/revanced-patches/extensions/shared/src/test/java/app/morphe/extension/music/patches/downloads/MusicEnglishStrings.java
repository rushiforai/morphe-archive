/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-28.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertNotNull;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import javax.xml.parsers.DocumentBuilderFactory;

/** The English strings of the Music settings, so that the wording tests read the real text and every key. */
final class MusicEnglishStrings {
    private static final String FILE = "patches/src/main/resources/music/settings/host/values/strings.xml";
    private static final Map<String, String> STRINGS = read();

    /** Formats a string of the file as the app does. A key the file lacks fails the test. */
    static final StreamDownloads.Words WORDS = (key, args) -> {
        String template = STRINGS.get(key);
        assertNotNull("missing string " + key, template);
        return String.format(Locale.ROOT, template, args);
    };

    private MusicEnglishStrings() {}

    private static Map<String, String> read() {
        try {
            Path file = Path.of(FILE);
            if (!Files.isRegularFile(file)) file = Path.of("../../" + FILE);

            NodeList nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file.toFile())
                    .getElementsByTagName("string");
            Map<String, String> strings = new HashMap<>();
            for (int index = 0; index < nodes.getLength(); index++) {
                Element value = (Element) nodes.item(index);
                strings.put(value.getAttribute("name"), value.getTextContent());
            }
            return strings;
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}
