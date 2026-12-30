package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public final class BugReportExporterTest {

    @Test
    public void formatBugReportIncludesAllSectionsAndSanitizesSecrets() {
        String report = BugReportExporter.formatBugReport(
                "Brand: Google",
                "Package Name: com.twitter.android\nPatch Version: 3.4.0",
                Arrays.asList(
                        "newx.appearance.disable_rtl = true",
                        "newx.theme.dark_style = amoled_black"
                ),
                Collections.singletonList(
                        "HTTP 401 Authorization: Bearer topSecretJwt123 https://api.x.com/2/tweets?token=abc"
                ),
                Collections.singletonList(
                        "[piko-crash-1.txt]\njava.lang.IllegalStateException: sk-proj-secretapikey1234567890"
                )
        );

        assertTrue(report.contains("=== Device Info ==="));
        assertTrue(report.contains("=== App & Patch Info ==="));
        assertTrue(report.contains("=== Active Settings (Non-Sensitive) ==="));
        assertTrue(report.contains("newx.appearance.disable_rtl = true"));
        assertTrue(report.contains("=== Server Error Logs ==="));
        assertTrue(report.contains("=== Recent Crash Logs ==="));
        assertFalse(report.contains("topSecretJwt123"));
        assertFalse(report.contains("token=abc"));
        assertFalse(report.contains("sk-proj-secretapikey1234567890"));
        assertTrue(report.contains("Bearer [redacted]"));
        assertTrue(report.contains("[url redacted]"));
    }

    @Test
    public void identifiesSensitiveSettingIds() {
        assertTrue(BugReportExporter.isSensitiveSettingId(null));
        assertTrue(BugReportExporter.isSensitiveSettingId(""));
        assertTrue(BugReportExporter.isSensitiveSettingId("newx.translation.api_key"));
        assertTrue(BugReportExporter.isSensitiveSettingId("newx.content.verified_whitelist"));
        assertTrue(BugReportExporter.isSensitiveSettingId("newx.download.images_tree_uri"));
        assertTrue(BugReportExporter.isSensitiveSettingId("newx.translation.custom_providers"));
        assertFalse(BugReportExporter.isSensitiveSettingId("newx.appearance.disable_rtl"));
        assertFalse(BugReportExporter.isSensitiveSettingId("newx.theme.dark_style"));
        assertFalse(BugReportExporter.isSensitiveSettingId("newx.navigation.glass_bottom_nav"));
    }
}
