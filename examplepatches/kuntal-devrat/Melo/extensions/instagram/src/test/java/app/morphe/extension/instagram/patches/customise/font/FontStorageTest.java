package app.morphe.extension.instagram.patches.customise.font;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assume.assumeTrue;

import android.graphics.Typeface;
import android.graphics.fonts.Font;
import android.graphics.fonts.FontStyle;
import android.os.Build;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35}, manifest = Config.NONE)
public class FontStorageTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void invalidFontFileReturnsNull() throws IOException {
        File bogus = tmp.newFile("not-a-font.ttf");
        Files.write(bogus.toPath(), "not-a-font".getBytes(StandardCharsets.UTF_8));
        assertNull(FontStorage.parse(bogus));
    }

    @Test
    public void boldFontFileLoadsAsRegularBaseWeightOnAndroid10Plus() throws IOException {
        assumeTrue("Requires Android 10+", Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q);
        File boldFile = findBoldFontFile();
        assumeTrue("Host bold font missing", boldFile != null);

        Font parsedFont = new Font.Builder(boldFile).build();
        assumeTrue("Expected bold source font", parsedFont.getStyle().getWeight() >= 700);
        FontStyle resolved = FontStorage.resolvedStyle(parsedFont);
        assertEquals(FontStyle.FONT_WEIGHT_NORMAL, resolved.getWeight());
        assertEquals(parsedFont.getStyle().getSlant(), resolved.getSlant());

        Typeface loaded = FontStorage.parse(boldFile);
        assertNotNull(loaded);
        assertFalse("Bold file should register as normal base weight to avoid double-bolding", loaded.isBold());
    }

    private static File findBoldFontFile() {
        for (String candidate : new String[]{
                "/usr/share/fonts/truetype/jetbrains-mono/JetBrainsMono-Bold.ttf",
                "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
                "/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf",
                "/system/fonts/Roboto-Bold.ttf"
        }) {
            File f = new File(candidate);
            if (f.isFile()) return f;
        }
        return null;
    }
}
