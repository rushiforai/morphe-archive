package app.morphe.extension.instagram.patches.download;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import app.morphe.extension.crimera.PikoUtils;
import app.morphe.extension.instagram.constants.Constants;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35}, manifest = Config.NONE)
public class DownloadMappingTest {
    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    @Test
    public void mappingsPathUsesMeloRawDevDirectory() {
        assertEquals(
                "https://raw.githubusercontent.com/kuntal-devrat/Melo/dev/docs/mappings/",
                Constants.PIKO_MAPPINGS_PATH
        );
    }

    @Test
    public void writeFileCreatesMissingParentDirectory() throws Exception {
        File nested = new File(temp.getRoot(), "mobileconfig/id_name_mapping.json");
        assertTrue(PikoUtils.writeFile(nested, "{}".getBytes(StandardCharsets.UTF_8), false));
        assertTrue(nested.isFile());
        assertEquals("{}", new String(Files.readAllBytes(nested.toPath()), StandardCharsets.UTF_8));
    }

    @Test
    public void mappingValidatorAcceptsValidArrayAndRejectsUnusableContent() {
        assertTrue(DownloadMapping.isValidMappingContent(
                "[\"23355:igd_android_mwb_enable_message_reporting:0:is_enabled\"]"
        ));
        assertFalse(DownloadMapping.isValidMappingContent(null));
        assertFalse(DownloadMapping.isValidMappingContent(""));
        assertFalse(DownloadMapping.isValidMappingContent("[]"));
        assertFalse(DownloadMapping.isValidMappingContent("{\"not\":\"an_array\"}"));
        assertFalse(DownloadMapping.isValidMappingContent("[\"ok\",\"\"]"));
        assertFalse(DownloadMapping.isValidMappingContent("[\"ok\",123]"));
        assertFalse(DownloadMapping.isValidMappingContent("[\"ok\"] trailing"));
        StringBuilder html = new StringBuilder("<html>");
        for (int i = 0; i < 12_000; i++) html.append('a');
        html.append("</html>");
        assertFalse(DownloadMapping.isValidMappingContent(html.toString()));
    }
}
