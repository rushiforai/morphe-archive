package app.morphe.extension.swiftkey.mods.theme;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.Assert.*;

public class ThemeStudioArchiveTest {
    private static final String STYLE = "{\"name\":\"Portable\"}";

    @Test
    public void restoresImagesAssignmentsAndSpaceMode() throws Exception {
        JSONArray rules = new JSONArray();
        for (String label : new String[] {"En / Ru", "₽", "©", "SwiftKey"}) {
            int index = rules.length();
            rules.put(new JSONObject().put("id", "rule" + index).put("label", label).put("file", "key.png"));
        }
        byte[] image = {1, 2, 3};
        ThemeStudioArchive.Snapshot before = new ThemeStudioArchive.Snapshot(STYLE,
                Map.of("key.png", image, "unassigned.png", image), Map.of("day/key.png", image), rules,
                new JSONObject().put("spaceMode", "image"));
        ThemeStudioArchive.Snapshot after = ThemeStudioArchive.read(ThemeStudioArchive.encode(before));
        assertEquals(STYLE, after.styleJson);
        assertArrayEquals(image, after.icons.get("key.png"));
        assertArrayEquals(image, after.icons.get("unassigned.png"));
        assertArrayEquals(image, after.textures.get("day/key.png"));
        assertEquals(rules.toString(), after.rules.toString());
        assertEquals("image", after.config.getString("spaceMode"));
    }

    @Test
    public void legacyZipHasNoPortableSnapshot() throws Exception {
        assertNull(ThemeStudioArchive.read(zip("style.json", STYLE)));
    }

    @Test
    public void rejectsUnsupportedVersionAndUnsafePaths() throws Exception {
        String manifest = "{\"format\":\"swiftkey-theme-studio\",\"version\":99}";
        assertThrows(IOException.class, () -> ThemeStudioArchive.read(zip("theme-studio.json", manifest)));
        assertThrows(IOException.class, () -> ThemeStudioArchive.read(zip("../style.json", STYLE)));
    }

    private static byte[] zip(String name, String data) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream out = new ZipOutputStream(bytes)) {
            out.putNextEntry(new ZipEntry(name));
            new ByteArrayInputStream(data.getBytes(java.nio.charset.StandardCharsets.UTF_8)).transferTo(out);
            out.closeEntry();
        }
        return bytes.toByteArray();
    }
}
