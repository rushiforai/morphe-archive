/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import me.toidicakhia.extension.locket.history.LocketHistoryEmptyState;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocketLocalizationTest {
    @Test
    void compactPrivacyLabels() {
        assertEquals("Show manual mark icon", LocketStrings.tForLanguage(LocketStrings.LANG_EN, "locket.manual_mark_icon"));
        assertEquals("Hiện biểu tượng đánh dấu thủ công", LocketStrings.tForLanguage(LocketStrings.LANG_VI, "locket.manual_mark_icon"));
    }
    @Test
    void groupedPrivacyLabels() {
        assertEquals("Ghost mode", LocketStrings.tForLanguage(LocketStrings.LANG_EN, "locket.ghost_mode"));
        assertEquals("Chế độ ma", LocketStrings.tForLanguage(LocketStrings.LANG_VI, "locket.ghost_mode"));
        assertEquals("Mute reminders", LocketStrings.tForLanguage(LocketStrings.LANG_EN, "locket.mute_reminders"));
        assertEquals("Tắt lời nhắc", LocketStrings.tForLanguage(LocketStrings.LANG_VI, "locket.mute_reminders"));
    }

    private static final Path I18N_DIR =
            Path.of("../../patches/src/main/resources/locket/i18n");
    private static final Path MAIN_PACKAGE = Path.of("src/main/java/me/toidicakhia/extension/locket");
    private static final Pattern LITERAL_TRANSLATION_CALL =
            Pattern.compile("LocketStrings\\.t\\(\\s*\"([^\"]+)\"");

    private InMemorySharedPreferences prefs;
    private InMemorySharedPreferences flutterPrefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = new InMemorySharedPreferences();
        flutterPrefs = new InMemorySharedPreferences();
        setStaticField("appContext", null);
        setStaticField("cachedPreferences", prefs);
        LocketSettings.setFlutterPrefsForTest(flutterPrefs);
        LocketStrings.resetForTest();
    }

    @AfterEach
    void tearDown() throws Exception {
        LocketSettings.resetFlutterPrefsForTest();
        LocketStrings.resetForTest();
        setStaticField("appContext", null);
        setStaticField("cachedPreferences", null);
    }

    @Test
    void explicitLanguageWinsOverFlutterPref() {
        prefs.edit().putString(LocketSettings.DISPLAY_LANGUAGE.key(), "vi").commit();
        flutterPrefs.edit().putString("flutter.APP_LANGUAGE_CODE", "en-US").commit();
        assertEquals("vi", LocketSettings.resolveEffectiveLanguage());

        prefs.edit().putString(LocketSettings.DISPLAY_LANGUAGE.key(), "en").commit();
        flutterPrefs.edit().putString("flutter.APP_LANGUAGE_CODE", "vi-VN").commit();
        assertEquals("en", LocketSettings.resolveEffectiveLanguage());
    }

    @Test
    void autoFollowsHostFlutterLanguageOrFallsBackToEnglish() {
        prefs.edit().putString(LocketSettings.DISPLAY_LANGUAGE.key(), "auto").commit();

        flutterPrefs.edit().putString("flutter.APP_LANGUAGE_CODE", "vi").commit();
        assertEquals("vi", LocketSettings.resolveEffectiveLanguage());

        flutterPrefs.edit().putString("flutter.APP_LANGUAGE_CODE", "vi_VN").commit();
        assertEquals("vi", LocketSettings.resolveEffectiveLanguage());

        flutterPrefs.edit().putString("flutter.APP_LANGUAGE_CODE", "en-GB").commit();
        assertEquals("en", LocketSettings.resolveEffectiveLanguage());

        flutterPrefs.edit().remove("flutter.APP_LANGUAGE_CODE").commit();
        assertEquals("en", LocketSettings.resolveEffectiveLanguage());

        LocketSettings.resetFlutterPrefsForTest();
        assertEquals("en", LocketSettings.resolveEffectiveLanguage());
    }

    @Test
    void vietnameseTranslatesIdsAndFormatsPlaceholders() {
        LocketStrings.setLanguage(LocketStrings.LANG_VI);
        assertTrue(LocketStrings.isVietnamese());
        assertEquals("vi", LocketStrings.language());
        assertEquals("Tiếng Việt", LocketStrings.languageLabel("vi"));
        assertEquals("English", LocketStrings.languageLabel("en"));
        assertEquals("Tự động", LocketStrings.languageLabel("auto"));
        assertEquals("Tất cả", LocketStrings.t("locket.all"));
        assertEquals("Chính", LocketStrings.t("locket.master"));
        assertEquals("Tải thêm (3 còn lại)", LocketStrings.t("locket.load_more_d_remaining", 3));
        assertEquals("Phải từ 5 đến 10.", LocketStrings.t("locket.must_be_between_d_and_d", 5, 10));
        assertEquals("Đang bật · Đang hiện 3 ngày", LocketStrings.t("locket.active_showing_d_days", 3));
        assertEquals("Bật · Chọn thành phố hoặc nhập toạ độ",
                LocketStrings.t("locket.on_pick_a_city_or_enter_coordinates"));
        assertEquals("Tắt · Đồng hồ thiết bị thật",
                LocketStrings.t("locket.off_real_device_clock"));
        assertEquals("Không có trang công khai cho @foo.",
                LocketStrings.t("locket.no_public_page_for_s", "foo"));
        assertEquals("Không tìm thấy người dùng Locket cho @bar.",
                LocketStrings.t("locket.no_locket_user_found_for_s", "bar"));
        assertEquals("Đang tra cứu @foo…", LocketStrings.t("locket.looking_up_s", "@foo"));
        assertEquals("Giá trị cho key", LocketStrings.t("locket.value_for_s", "key"));
        assertEquals("locket.unknown_test_id", LocketStrings.t("locket.unknown_test_id"));
        assertEquals("", LocketStrings.t(""));
        assertEquals(null, LocketStrings.t((String) null));
    }

    @Test
    void englishModeUsesEnglishResourceValues() {
        LocketStrings.setLanguage(LocketStrings.LANG_EN);
        assertFalse(LocketStrings.isVietnamese());
        assertEquals("en", LocketStrings.language());
        assertEquals("All", LocketStrings.t("locket.all"));
        assertEquals("Load more (3 remaining)", LocketStrings.t("locket.load_more_d_remaining", 3));
        assertEquals("Must be between 5 and 10.", LocketStrings.t("locket.must_be_between_d_and_d", 5, 10));
        assertEquals("Original", LocketStrings.t("locket.original"));
    }

    @Test
    void coreSettingsIdsExistWithVietnameseEntries() {
        String[] ids = {
            "locket.locket_extra", "locket.search_patches_options", "locket.settings", "locket.display_language",
            "locket.pause_locket_extra", "locket.viewfinder_icons", "locket.quick_action_pill",
            "locket.restart_locket", "locket.reset_settings", "locket.clean_now",
            "locket.bookmarks_vault", "locket.saved_drafts_2", "locket.custom_captions_studio",
            "locket.profile_picture", "locket.location_spoofer", "locket.streak_spoofer",
            "locket.time_spoofer", "locket.vip_friends_auto_save"
        };
        for (String id : ids) {
            assertTrue(LocketStrings.hasEnglishForTest(id), "Missing English key: " + id);
            assertTrue(LocketStrings.hasTranslationForTest(id), "Missing Vietnamese key: " + id);
            assertNotEquals("", LocketStrings.englishForTest(id), "Empty English value: " + id);
        }
        assertTrue(LocketStrings.dictionarySizeForTest() > 1000);
        assertEquals(LocketStrings.dictionarySizeForTest(), LocketStrings.vietnameseSizeForTest());

        LocketStrings.setLanguage(LocketStrings.LANG_VI);
        for (String id : ids) {
            assertNotEquals(id, LocketStrings.t(id), "Expected Vietnamese value for: " + id);
        }
        assertEquals("Tạm dừng Locket Extra", LocketStrings.t("locket.pause_locket_extra"));
        assertEquals("Ngôn ngữ hiển thị", LocketStrings.t("locket.display_language"));
    }

    @Test
    void propertiesFilesHaveFullKeyParityAndNoDuplicates() throws Exception {
        Properties en = loadProperties(I18N_DIR.resolve("strings_en.properties"));
        Properties vi = loadProperties(I18N_DIR.resolve("strings_vi.properties"));
        assertTrue(en.size() > 1000, "Expected full English dictionary");
        assertEquals(en.stringPropertyNames(), vi.stringPropertyNames(),
                "English and Vietnamese string IDs must match exactly");
        for (String id : en.stringPropertyNames()) {
            assertTrue(id.startsWith("locket."), "Unexpected resource key: " + id);
            assertFalse(en.getProperty(id).isEmpty(), "Blank English value: " + id);
            assertFalse(vi.getProperty(id).isEmpty(), "Blank Vietnamese value: " + id);
        }
        assertNoDuplicateKeys(I18N_DIR.resolve("strings_en.properties"));
        assertNoDuplicateKeys(I18N_DIR.resolve("strings_vi.properties"));
    }

    @Test
    void everyLiteralTranslationCallUsesAnExistingResourceId() throws Exception {
        Properties en = loadProperties(I18N_DIR.resolve("strings_en.properties"));
        Properties vi = loadProperties(I18N_DIR.resolve("strings_vi.properties"));
        List<String> problems = new ArrayList<>();
        Pattern p = LITERAL_TRANSLATION_CALL;
        try (Stream<Path> files = Files.walk(MAIN_PACKAGE)) {
            for (Path file : (Iterable<Path>) files.filter(f -> f.toString().endsWith(".java"))::iterator) {
                String source = Files.readString(file, StandardCharsets.UTF_8);
                Matcher m = p.matcher(source);
                while (m.find()) {
                    String id = m.group(1);
                    if (!id.startsWith("locket.") || !en.containsKey(id) || !vi.containsKey(id)) {
                        problems.add(file.getFileName() + ": " + id);
                    }
                }
            }
        }
        assertTrue(problems.isEmpty(), "Literal translation calls need property IDs: " + problems);
    }

    @Test
    void localizedEmptyStateUsesVietnameseWhileEnglishHelperStaysStable() {
        LocketStrings.setLanguage(LocketStrings.LANG_VI);
        LocketHistoryEmptyState.EmptyStateCopy localized =
                LocketHistoryEmptyState.resolveEmptyStateCopyLocalized(true, false, "", 4);
        assertEquals(LocketStrings.t("locket.no_bookmarked_moments"), localized.headline);
        assertEquals(LocketStrings.t("locket.open_bookmarks_vault_cta"), localized.secondaryCtaLabel);
        assertEquals("Không có khoảnh khắc nào được đánh dấu", localized.headline);
        assertEquals("Mở Kho đánh dấu", localized.secondaryCtaLabel);

        LocketHistoryEmptyState.EmptyStateCopy english =
                LocketHistoryEmptyState.resolveEmptyStateCopy(true, false, "", 4);
        assertEquals("No bookmarked moments", english.headline);
        assertEquals("Open Bookmarks Vault", english.secondaryCtaLabel);
    }

    @Test
    void auxiliaryUiResourceIdsExistWithVietnameseEntries() {
        String[] ids = {
            "locket.custom_captions", "locket.view_full_res_profile_picture",
            "locket.no_uploads_yet", "locket.uploading_s", "locket.uploading_media",
            "locket.uploaded_size_unavailable", "locket.no_bookmarked_moments",
            "locket.no_matching_moments", "locket.show_all_moments",
            "locket.open_bookmarks_vault_cta", "locket.filters_cleared",
            "locket.locket_is_locked", "locket.unlock_locket", "locket.mark_chat_as_read",
            "locket.locket_snap", "locket.copy_at_user", "locket.chat_preview_s"
        };
        for (String id : ids) {
            assertTrue(LocketStrings.hasEnglishForTest(id), "Missing English key: " + id);
            assertTrue(LocketStrings.hasTranslationForTest(id), "Missing Vietnamese key: " + id);
            assertNotEquals("", LocketStrings.englishForTest(id), "Empty English value: " + id);
        }
    }

    @Test
    void displayLanguageChoicesAndLiveRebuildAreWired() throws Exception {
        assertEquals("auto", LocketSettings.DISPLAY_LANGUAGE.defaultValue());
        assertEquals(3, LocketSettings.DISPLAY_LANGUAGE.choices().size());
        assertTrue(LocketSettings.DISPLAY_LANGUAGE.choices().contains("auto"));
        assertTrue(LocketSettings.DISPLAY_LANGUAGE.choices().contains("vi"));
        assertTrue(LocketSettings.DISPLAY_LANGUAGE.choices().contains("en"));

        String dialogSrc = me.toidicakhia.extension.locket.extra.LocketExtraSources.readAll();
        int masterStart = dialogSrc.indexOf("void buildMasterAndPillSection(");
        int toolsStart = dialogSrc.indexOf("void buildToolsSection(", masterStart);
        assertTrue(masterStart >= 0 && toolsStart > masterStart);
        assertTrue(dialogSrc.substring(masterStart, toolsStart).contains("addDisplayLanguageRow(host, card);"));
        int helperStart = dialogSrc.indexOf("void addDisplayLanguageRow(");
        int pickerStart = dialogSrc.indexOf("void showDisplayLanguagePicker(", helperStart);
        int applyStart = dialogSrc.indexOf("void applyDisplayLanguage(", pickerStart);
        assertTrue(helperStart > toolsStart && pickerStart > helperStart && applyStart > pickerStart);
        String applyBody = dialogSrc.substring(applyStart, dialogSrc.indexOf("void showLogLevelPicker(", applyStart));
        assertTrue(applyBody.contains("LocketSettings.DISPLAY_LANGUAGE.set(host, value);"));
        assertTrue(applyBody.contains("LocketStrings.setLanguage(LocketSettings.resolveEffectiveLanguage());"));
        assertTrue(applyBody.contains("buildUi(host);"));
        assertTrue(applyBody.contains("LocketLocale.applyHostLanguage(host, value);"));
    }

    @Test
    void hostLanguageResolutionCoversExplicitAndAutoChoices() {
        assertEquals("vi", LocketLocale.explicitHostLanguage("vi"));
        assertEquals("en", LocketLocale.explicitHostLanguage("en"));
        assertEquals(null, LocketLocale.explicitHostLanguage("auto"));
        assertEquals(null, LocketLocale.explicitHostLanguage("fr"));
        assertEquals("vi", LocketLocale.languageTagFor("vi"));
        assertEquals("en", LocketLocale.languageTagFor("en"));
        assertEquals(null, LocketLocale.languageTagFor("auto"));
    }

    private static Properties loadProperties(Path path) throws Exception {
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        return properties;
    }

    private static void assertNoDuplicateKeys(Path path) throws Exception {
        Set<String> seen = new HashSet<>();
        int lineNo = 0;
        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            lineNo++;
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            int eq = line.indexOf('=');
            assertTrue(eq > 0, "Malformed properties line " + lineNo + " in " + path.getFileName());
            String key = line.substring(0, eq).trim();
            assertTrue(seen.add(key), "Duplicate key " + key + " at line " + lineNo + " in " + path.getFileName());
        }
    }

    private static void setStaticField(String name, Object value) throws Exception {
        ReflectField field = Reflect.declaredField(LocketPreferences.class, name);
        field.set(null, value);
    }
}
