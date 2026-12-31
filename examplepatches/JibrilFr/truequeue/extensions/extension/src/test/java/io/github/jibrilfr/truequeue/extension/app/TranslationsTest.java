package io.github.jibrilfr.truequeue.extension.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.File;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilderFactory;

/** Every text exists in every language, with the same values to fill in. */
public class TranslationsTest {

    private static final File RESOURCES = new File("../../patches/src/main/resources/truequeue");

    private static Map<String, String> read(String folder) throws Exception {
        NodeList strings = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new File(RESOURCES, folder + "/strings.xml")).getElementsByTagName("string");
        Map<String, String> texts = new TreeMap<>();
        for (int index = 0; index < strings.getLength(); index++) {
            Element string = (Element) strings.item(index);
            texts.put(string.getAttribute("name"), string.getTextContent());
        }
        return texts;
    }

    private static int countPlaceholders(String text) {
        Matcher matcher = Pattern.compile("%s").matcher(text);
        int count = 0;
        while (matcher.find()) count++;
        return count;
    }

    @Test
    public void frenchHasEveryText() throws Exception {
        Map<String, String> english = read("values");
        Map<String, String> french = read("values-fr");
        assertFalse(english.isEmpty());
        assertEquals(english.keySet(), french.keySet());
        english.forEach((name, text) -> assertEquals(name, countPlaceholders(text), countPlaceholders(french.get(name))));
    }
}
