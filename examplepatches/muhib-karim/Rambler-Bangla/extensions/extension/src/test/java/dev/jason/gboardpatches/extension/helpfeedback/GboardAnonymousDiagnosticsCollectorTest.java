package dev.jason.gboardpatches.extension.helpfeedback;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.SharedPreferences;
import android.net.Uri;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerKeyboardPrefs;
import dev.jason.gboardpatches.extension.lanftp.config.LanFtpPreferences;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettings;
import dev.jason.gboardpatches.extension.webclipboard.WebClipboardPreferences;
import dev.jason.gboardpatches.extension.writingtools.GboardAiWritingToolsSettings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class GboardAnonymousDiagnosticsCollectorTest {
    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        GboardAnonymousDiagnosticsCollector.resetTestOverridesForTesting();
    }

    @After
    public void tearDown() {
        GboardAnonymousDiagnosticsCollector.resetTestOverridesForTesting();
    }

    @Test
    public void collectsAllowlistedStateOnlyAndNeverLeaksSensitivePreferences() {
        SharedPreferences wt = GboardAiWritingToolsSettings.preferences(app);
        GboardAiWritingToolsSettings.writeEnabled(wt, true);
        GboardAiWritingToolsSettings.writeBackendType(wt, GboardAiWritingToolsSettings.BACKEND_GBOARD_SERVER);

        GboardRamblerKeyboardPrefs.writeLiveThemesEnabled(app, true);
        GboardRamblerKeyboardPrefs.writeLiveThemeScene(app, "koi");
        GboardRamblerKeyboardPrefs.writeLiveThemeSurface(app, "borderless");
        GboardRamblerKeyboardPrefs.writeLiveThemeAccent(app, "match_theme");
        GboardRamblerKeyboardPrefs.writeAmoledDarkKeyboardEnabled(app, true);
        GboardRamblerKeyboardPrefs.writeBluetoothAudioMode(app, GboardRamblerKeyboardPrefs.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST);
        GboardRamblerKeyboardPrefs.writePerAppAutocorrectEnabled(app, true);
        GboardRamblerKeyboardPrefs.writePerAppAutocorrectPackages(app, new LinkedHashSet<>(Arrays.asList("com.example.bank")));

        // Populate sensitive stores that must NEVER be read or leaked.
        SharedPreferences rp = GboardRamblerKeyboardPrefs.preferencesOrNull(app);
        assertNotNull(rp);
        rp.edit()
                .putString("pref_rambler_custom_instruction_fallback_ce", "SECRET_PROMPT_VALUE")
                .putString("pref_rambler_contacts_seeded_names", "SECRET_CONTACT_NAME")
                .commit();
        app.getSharedPreferences(LanFtpPreferences.PREF_FILE, Application.MODE_PRIVATE).edit()
                .putString("pref_lan_ftp_password", "SECRET_FTP_PASS_99")
                .commit();
        app.getSharedPreferences(WebClipboardPreferences.PREF_FILE, Application.MODE_PRIVATE).edit()
                .putString("pref_web_clipboard_pairing_code", "SECRET_PAIR_88")
                .putString("pref_web_clipboard_loopback_ingress_token", "SECRET_LOOPBACK_77")
                .commit();
        app.getSharedPreferences(GboardTopRowSwipeSettings.PREF_FILE, Application.MODE_PRIVATE).edit()
                .putString("pref_top_row_swipe_slots", "SECRET_SNIPPET_JS")
                .commit();
        GboardPatchesSettings.writeDetailedMenuEnabled(app, true);

        GboardAnonymousDiagnosticsCollector.setTestOverridesForTesting(
                cmd -> Arrays.asList(
                        "W/RamblerScriptFix(123): fallback triggered on \u0986\u09ae\u09bf",
                        "I/LatinIme(123): SECRET_STOCK_LINE",
                        "E/AndroidRuntime(123): NullPointerException user=alice@example.com"),
                ctx -> Collections.singletonList("5m_ago proc=main reason=CRASH status=1 pss=140MB desc=SECRET_EMAIL alice@example.com"),
                Runnable::run);

        GboardAnonymousDiagnosticsCollector.Report report = GboardAnonymousDiagnosticsCollector.collect(app);
        String full = report.formatFullReport();
        String bugUrl = GboardIssueReportUrlBuilder.buildBugReportUrl(report, true);

        assertTrue(full.contains("Rambler Bangla: v"));
        assertTrue(full.contains("Android: "));
        assertTrue(full.contains("writing_tools: on=true"));
        assertTrue(full.contains("BACKEND_GBOARD_SERVER") || full.contains("backend=GBOARD_SERVER"));
        assertTrue(full.contains("live_themes: on=true"));
        assertTrue(full.contains("surface=borderless"));
        assertTrue(full.contains("accent=match_theme"));
        assertTrue(full.contains("amoled=true"));
        assertTrue(full.contains("bt=earbuds_fast"));
        assertTrue(full.contains("perAppPkgCount=1"));
        assertTrue(full.contains("detailedMenu=true"));
        assertTrue(full.contains("[redacted-text]"));
        assertTrue(full.contains("<email>"));

        String[] forbidden = {
                "com.example.bank",
                "SECRET_PROMPT_VALUE",
                "SECRET_CONTACT_NAME",
                "SECRET_FTP_PASS_99",
                "SECRET_PAIR_88",
                "SECRET_LOOPBACK_77",
                "SECRET_SNIPPET_JS",
                "SECRET_STOCK_LINE",
                "alice@example.com",
                "\u0986\u09ae\u09bf"
        };
        for (String leak : forbidden) {
            assertFalse("Report leaked " + leak, full.contains(leak));
            assertFalse("URL leaked " + leak, bugUrl.contains(leak));
        }
    }

    @Test
    public void buildsIssueUrlsWithinLimitAndRespectsIncludeLogsAndSigningFlag() {
        List<String> bigLogs = new ArrayList<>();
        for (int i = 0; i < 150; i++) {
            bigLogs.add("W/RamblerBtAudio: warning-entry-" + i + "-padding-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
        }
        GboardAnonymousDiagnosticsCollector.Report signedReport = new GboardAnonymousDiagnosticsCollector.Report(
                "v47.2.0",
                "18.5.4 (12345)",
                "rambler-bangla",
                true,
                "Google Pixel 8 — Android 15 (API 35)",
                "arm64-v8a",
                "night=true, sw=411dp, locale=en",
                "\u09ac\u09be\u0982\u09b2\u09be (\u09ac\u09be\u0982\u09b2\u09be\u09a6\u09c7\u09b6) \u00b7 \u09ac\u09be\u0982\u09b2\u09be (Pure Bangla mode)",
                "en-US, bn-BD",
                Collections.singletonList("writing_tools: on=true backend=GBOARD_SERVER"),
                Collections.singletonList("2m_ago proc=main reason=CRASH status=1 pss=120MB"),
                bigLogs);

        String bugWithLogs = GboardIssueReportUrlBuilder.buildBugReportUrl(signedReport, true);
        assertTrue("Expected URL <= " + GboardIssueReportUrlBuilder.MAX_GITHUB_URL_LENGTH + ", got " + bugWithLogs.length(),
                bugWithLogs.length() <= GboardIssueReportUrlBuilder.MAX_GITHUB_URL_LENGTH);
        Uri bugUri = Uri.parse(bugWithLogs);
        assertEquals(GboardIssueReportUrlBuilder.TEMPLATE_BUG, bugUri.getQueryParameter("template"));
        assertEquals("v47.2.0", bugUri.getQueryParameter("version"));
        assertEquals("Google Pixel 8 — Android 15 (API 35)", bugUri.getQueryParameter("device_android"));
        assertEquals(GboardIssueReportUrlBuilder.INSTALL_METHOD_DIRECT_SIGNED, bugUri.getQueryParameter("install_method"));
        String bugLogsParam = bugUri.getQueryParameter("logs");
        assertNotNull(bugLogsParam);
        assertTrue(bugLogsParam.contains("warning-entry-149"));
        assertTrue(bugLogsParam.contains(GboardIssueReportUrlBuilder.TRIM_NOTICE));

        String bugNoLogs = GboardIssueReportUrlBuilder.buildBugReportUrl(signedReport, false);
        assertNull(Uri.parse(bugNoLogs).getQueryParameter("logs"));

        GboardAnonymousDiagnosticsCollector.Report customReport = new GboardAnonymousDiagnosticsCollector.Report(
                "v47.2.0", "18.5.4", "custom-renamed", false, "Pixel 8 — Android 15", "arm64-v8a",
                "night=false", null, "", Collections.emptyList(), Collections.emptyList(),
                Collections.singletonList("W/RamblerScriptFix: voice-tail-line"));
        assertNull(Uri.parse(GboardIssueReportUrlBuilder.buildBugReportUrl(customReport, true)).getQueryParameter("install_method"));

        String voiceUrl = GboardIssueReportUrlBuilder.buildBanglaVoiceReportUrl(signedReport, true);
        assertTrue(voiceUrl.length() <= GboardIssueReportUrlBuilder.MAX_GITHUB_URL_LENGTH);
        Uri voiceUri = Uri.parse(voiceUrl);
        assertEquals(GboardIssueReportUrlBuilder.TEMPLATE_BANGLA_VOICE, voiceUri.getQueryParameter("template"));
        assertEquals("v47.2.0", voiceUri.getQueryParameter("version"));
        assertNotNull(voiceUri.getQueryParameter("keyboard_mode"));
        assertNotNull(voiceUri.getQueryParameter("logs"));

        String featureUrl = GboardIssueReportUrlBuilder.buildFeatureRequestUrl();
        Uri featureUri = Uri.parse(featureUrl);
        assertEquals(GboardIssueReportUrlBuilder.TEMPLATE_FEATURE, featureUri.getQueryParameter("template"));
        assertNull(featureUri.getQueryParameter("logs"));
    }

    @Test
    public void reportsStandardVoiceModeForLegacyFallbackWithoutMutatingPreferences() {
        SharedPreferences rp = GboardRamblerKeyboardPrefs.preferencesOrNull(app);
        assertNotNull(rp);
        rp.edit().remove("pref_rambler_voice_typing_mode").commit();
        SharedPreferences gb = GboardPatchesSettings.preferencesOrNull(app);
        assertNotNull(gb);
        gb.edit().putBoolean("pref_advanced_voice_typing_enabled", false).commit();
        GboardAnonymousDiagnosticsCollector.setTestOverridesForTesting(
                cmd -> Collections.emptyList(), ctx -> Collections.emptyList(), Runnable::run);

        String full = GboardAnonymousDiagnosticsCollector.collect(app).formatFullReport();
        assertTrue(full.contains("voiceMode=standard"));
        assertFalse(rp.contains("pref_rambler_voice_typing_mode"));
    }
}
