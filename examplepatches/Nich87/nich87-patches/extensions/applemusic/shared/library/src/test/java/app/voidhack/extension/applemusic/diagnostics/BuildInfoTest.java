package app.voidhack.extension.applemusic.diagnostics;

import org.junit.Test;

import static org.junit.Assert.*;

public class BuildInfoTest {
    @Test public void formatsPatchedBuildAndRuntimePackage() throws Exception {
        BuildInfo info = BuildInfo.parse("{\"patchVersion\":\"1.0-dev.2\",\"gitCommit\":\"abc1234\","
                + "\"appliedPatches\":[\"Binaural playback\",\"Playback quality switch\"]}",
                "7.1.0 (1635)", "com.example.clone\nAndroid 15 (API 35)");
        assertEquals("v1.0-dev.2 (abc1234) • Apple Music 7.1.0 (1635)", info.summary());
        String text = info.report("Applied patches");
        assertTrue(text.contains("com.example.clone\nAndroid 15 (API 35)"));
        assertTrue(text.contains("Applied patches (2)\n• Binaural playback\n• Playback quality switch"));
    }
}
