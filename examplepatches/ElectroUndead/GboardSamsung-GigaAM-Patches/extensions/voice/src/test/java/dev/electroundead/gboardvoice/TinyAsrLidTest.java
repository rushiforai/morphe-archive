package dev.electroundead.gboardvoice;

import org.junit.Test;

import static org.junit.Assert.*;

public class TinyAsrLidTest {

    @Test
    public void parseLidResultHandlesValidAndMalformedInputs() {
        assertNull(TinyAsrNative.parseLidResult(null));
        assertNull(TinyAsrNative.parseLidResult(""));
        assertNull(TinyAsrNative.parseLidResult("   "));

        TinyAsrNative.LidResult r1 = TinyAsrNative.parseLidResult("ru:0.9530");
        assertNotNull(r1);
        assertEquals("ru", r1.lang);
        assertEquals(0.9530f, r1.probability, 0.0001f);

        TinyAsrNative.LidResult r2 = TinyAsrNative.parseLidResult("uz-Latn:0.8125");
        assertNotNull(r2);
        assertEquals("uz-Latn", r2.lang);
        assertEquals(0.8125f, r2.probability, 0.0001f);

        TinyAsrNative.LidResult r3 = TinyAsrNative.parseLidResult("en");
        assertNotNull(r3);
        assertEquals("en", r3.lang);
        assertEquals(1.0f, r3.probability, 0.0001f);
    }

    @Test
    public void matchPackLanguageResolvesLocaleTagsAndSubtags() {
        TinyAsrModelManager.ModelPack ruEnUk = TinyAsrModelManager.findPack("en-ru-uk");
        assertEquals("ru", TinyAsrModelManager.matchPackLanguage(ruEnUk, "ru-RU"));
        assertEquals("en", TinyAsrModelManager.matchPackLanguage(ruEnUk, "en_US"));
        assertEquals("uk", TinyAsrModelManager.matchPackLanguage(ruEnUk, "uk-UA"));
        assertEquals("ru", TinyAsrModelManager.matchPackLanguage(ruEnUk, "de-DE")); // fallback to default

        TinyAsrModelManager.ModelPack uz = TinyAsrModelManager.findPack("uz");
        assertEquals("uz-Latn", TinyAsrModelManager.matchPackLanguage(uz, "uz"));
        assertEquals("uz-Cyrl", TinyAsrModelManager.matchPackLanguage(uz, "uz-Cyrl"));
        assertEquals("uz-Latn", TinyAsrModelManager.matchPackLanguage(uz, "uz_Latn_UZ"));
    }

    @Test
    public void formatTinyAsrLangLabelsMatchSwiftKeyConventions() {
        assertEquals("Авто·голос", VoiceSettings.formatTinyAsrLangShort(VoiceSettings.TINYASR_LANG_AUTO_VOICE));
        assertEquals("Авто·раскл.", VoiceSettings.formatTinyAsrLangShort(VoiceSettings.TINYASR_LANG_AUTO_LAYOUT));
        assertEquals("RU", VoiceSettings.formatTinyAsrLangShort("ru"));
        assertEquals("Авто (по голосу · TinyLID)", VoiceSettings.formatTinyAsrLangFull(VoiceSettings.TINYASR_LANG_AUTO_VOICE));
        assertEquals("Авто (по раскладке)", VoiceSettings.formatTinyAsrLangFull(VoiceSettings.TINYASR_LANG_AUTO_LAYOUT));
    }

    @Test
    public void shouldAcceptLidResultRejectsLowConfidenceNoise() {
        assertFalse(TinyAsrModelManager.shouldAcceptLidResult("uk", 0.0441f));
        assertFalse(TinyAsrModelManager.shouldAcceptLidResult("en", 0.21f));
        assertFalse(TinyAsrModelManager.shouldAcceptLidResult("", 0.99f));
        assertFalse(TinyAsrModelManager.shouldAcceptLidResult(null, 0.99f));
        assertTrue(TinyAsrModelManager.shouldAcceptLidResult("ky", 0.22f));
        assertTrue(TinyAsrModelManager.shouldAcceptLidResult("ky", 0.329f));
        assertTrue(TinyAsrModelManager.shouldAcceptLidResult("ru", 0.7851f));
    }

    @Test
    public void languageBundlePresetsAndStrictTinyLidFilterExcludeUnselectedNeighbors() {
        // Preset RU + KY resolves cleanly to the single custom ElectroUndead/TinyASR-ru-ky pack (~36 MB)
        java.util.List<String> ruKy = VoiceSettings.parseEnabledLangsCsv("ru, ky, ru");
        assertEquals(java.util.Arrays.asList("ru", "ky"), ruKy);
        assertEquals("ru,ky", VoiceSettings.formatEnabledLangsCsv(ruKy));

        TinyAsrModelManager.ModelPack ruKyPack = TinyAsrModelManager.findPack("ru-ky");
        assertEquals("ru-ky", ruKyPack.id);
        assertEquals("https://huggingface.co/ElectroUndead/TinyASR-ru-ky/resolve/main/models/ru-ky.tzf.gz",
                ruKyPack.downloadUrl);

        java.util.List<TinyAsrModelManager.ModelPack> reqPacks =
                TinyAsrModelManager.resolveRequiredPacksForLanguages(ruKy, "ru-ky");
        assertEquals(1, reqPacks.size());
        assertEquals("ru-ky", reqPacks.get(0).id);

        java.util.List<String> activeLangs = TinyAsrModelManager.filterEnabledLanguagesForRuntime(
                ruKy, reqPacks, reqPacks.get(0));
        assertEquals(java.util.Arrays.asList("ru", "ky"), activeLangs);
        assertArrayEquals(new String[]{"ru", "ky"},
                TinyAsrModelManager.collectLidCandidatesForLanguages(activeLangs));

        // Preset RU + EN + KY combines en-ru-uk + ru-ky
        java.util.List<TinyAsrModelManager.ModelPack> reqRuEnKy =
                TinyAsrModelManager.resolveRequiredPacksForLanguages(java.util.Arrays.asList("ru", "en", "ky"));
        assertEquals(2, reqRuEnKy.size());
        assertEquals("en-ru-uk", reqRuEnKy.get(0).id);
        assertEquals("kk-ky", reqRuEnKy.get(1).id);

        // Single-pack KK + KY stays on kk-ky, while RU + KK now resolves to the single custom ru-kk pack
        java.util.List<TinyAsrModelManager.ModelPack> reqKkKy =
                TinyAsrModelManager.resolveRequiredPacksForLanguages(java.util.Arrays.asList("kk", "ky"));
        assertEquals(1, reqKkKy.size());
        assertEquals("kk-ky", reqKkKy.get(0).id);

        java.util.List<TinyAsrModelManager.ModelPack> reqRuKk =
                TinyAsrModelManager.resolveRequiredPacksForLanguages(java.util.Arrays.asList("ru", "kk"));
        assertEquals(2, reqRuKk.size()); // stock packs by default
        assertEquals("en-ru-uk", reqRuKk.get(0).id);
        assertEquals("kk-ky", reqRuKk.get(1).id);

        java.util.List<TinyAsrModelManager.ModelPack> reqRuKkAuthor =
                TinyAsrModelManager.resolveRequiredPacksForLanguages(java.util.Arrays.asList("ru", "kk"), "ru-kk");
        assertEquals(1, reqRuKkAuthor.size());
        assertEquals("ru-kk", reqRuKkAuthor.get(0).id);
        assertEquals("https://huggingface.co/ElectroUndead/TinyASR-ru-kk/resolve/main/models/ru-kk.tzf.gz",
                reqRuKkAuthor.get(0).downloadUrl);

        java.util.List<TinyAsrModelManager.ModelPack> reqRuKkDigits =
                TinyAsrModelManager.resolveRequiredPacksForLanguages(
                        java.util.Arrays.asList("ru", "kk"), "ru-kk-digits");
        assertEquals(1, reqRuKkDigits.size());
        assertEquals("ru-kk-digits", reqRuKkDigits.get(0).id);
        assertEquals("ru-kk-digits.tzf", reqRuKkDigits.get(0).getFileName());

        // Three-language bundle keeps the official kk-ky for KK instead of the custom ru-kk
        java.util.List<TinyAsrModelManager.ModelPack> reqRuEnKk =
                TinyAsrModelManager.resolveRequiredPacksForLanguages(java.util.Arrays.asList("ru", "en", "kk"));
        assertEquals(2, reqRuEnKk.size());
        assertEquals("en-ru-uk", reqRuEnKk.get(0).id);
        assertEquals("kk-ky", reqRuEnKk.get(1).id);

        // Preset RU + IT (alesha-pro/TinyASR-RU-IT) resolves cleanly to en-ru-uk-it when preferred
        TinyAsrModelManager.ModelPack ruItPack = TinyAsrModelManager.findPack(TinyAsrModelManager.PACK_ID_RU_IT);
        assertEquals("en-ru-uk-it", ruItPack.id);
        assertEquals("en-ru-uk-it.tzf", ruItPack.getFileName());
        assertEquals("https://huggingface.co/alesha-pro/TinyASR-RU-IT/resolve/main/en-ru-uk.tzf.gz",
                ruItPack.downloadUrl);

        java.util.List<TinyAsrModelManager.ModelPack> reqRuIt =
                TinyAsrModelManager.resolveRequiredPacksForLanguages(
                        java.util.Arrays.asList("ru", "en", "uk"), TinyAsrModelManager.PACK_ID_RU_IT);
        assertEquals(1, reqRuIt.size());
        assertEquals("en-ru-uk-it", reqRuIt.get(0).id);

        java.util.List<TinyAsrModelManager.ModelPack> reqRuItStock =
                TinyAsrModelManager.resolveRequiredPacksForLanguages(
                        java.util.Arrays.asList("ru", "en", "uk"), "en-ru-uk");
        assertEquals(1, reqRuItStock.size());
        assertEquals("en-ru-uk", reqRuItStock.get(0).id);

        java.util.List<TinyAsrModelManager.ModelPack> reqRuItPlusKk =
                TinyAsrModelManager.resolveRequiredPacksForLanguages(
                        java.util.Arrays.asList("ru", "kk"), TinyAsrModelManager.PACK_ID_RU_IT);
        assertEquals(2, reqRuItPlusKk.size());
        assertEquals("en-ru-uk-it", reqRuItPlusKk.get(0).id);
        assertEquals("kk-ky", reqRuItPlusKk.get(1).id);

        // Preset RU + UZ resolves cleanly to the single custom ElectroUndead/TinyASR-ru-uz pack (~36 MB)
        // while normalizing uz-Latn -> uz for tinylid.bin and preserving official uz for uz-Cyrl
        TinyAsrModelManager.ModelPack ruUzPack = TinyAsrModelManager.findPack("ru-uz");
        assertEquals("ru-uz", ruUzPack.id);
        assertEquals("https://huggingface.co/ElectroUndead/TinyASR-ru-uz/resolve/main/models/ru-uz.tzf.gz",
                ruUzPack.downloadUrl);
        assertNull(TinyAsrModelManager.matchPackLanguageStrict(ruUzPack, "uz-Cyrl"));
        assertEquals("uz-Latn", TinyAsrModelManager.matchPackLanguageStrict(ruUzPack, "uz_UZ"));

        java.util.List<String> ruUz = java.util.Arrays.asList("ru", "uz-Latn");
        java.util.List<TinyAsrModelManager.ModelPack> reqUz =
                TinyAsrModelManager.resolveRequiredPacksForLanguages(ruUz, "ru-uz");
        assertEquals(1, reqUz.size());
        assertEquals("ru-uz", reqUz.get(0).id);
        assertArrayEquals(new String[]{"ru", "uz"},
                TinyAsrModelManager.collectLidCandidatesForLanguages(ruUz));

        java.util.List<TinyAsrModelManager.ModelPack> reqRuUzCyrl =
                TinyAsrModelManager.resolveRequiredPacksForLanguages(java.util.Arrays.asList("ru", "uz-Cyrl"));
        assertEquals(2, reqRuUzCyrl.size());
        assertEquals("en-ru-uk", reqRuUzCyrl.get(0).id);
        assertEquals("uz", reqRuUzCyrl.get(1).id);

        java.util.List<TinyAsrModelManager.ModelPack> reqUzBoth =
                TinyAsrModelManager.resolveRequiredPacksForLanguages(java.util.Arrays.asList("uz-Latn", "uz-Cyrl"));
        assertEquals(1, reqUzBoth.size());
        assertEquals("uz", reqUzBoth.get(0).id);
    }

    @Test
    public void multiPackRoutingResolvesRuEnUkPlusKkKyAndNormalizesLidCandidates() {
        java.util.Set<String> downloaded = new java.util.LinkedHashSet<>();
        downloaded.add("kk-ky");
        downloaded.add("en-ru-uk");
        java.util.List<TinyAsrModelManager.ModelPack> ready =
                TinyAsrModelManager.listReadyPacksFromIds("en-ru-uk", downloaded);

        assertEquals(2, ready.size());
        assertEquals("Primary pack must stay first", "en-ru-uk", ready.get(0).id);
        assertEquals("Secondary downloaded pack follows", "kk-ky", ready.get(1).id);

        // Combined TinyLID candidates include RU, EN, UK, KK, KY without duplicates
        String[] cands = TinyAsrModelManager.collectLidCandidatesForPacks(ready);
        assertArrayEquals(new String[]{"ru", "en", "uk", "kk", "ky"}, cands);

        // Language routing across packs
        assertArrayEquals(new String[]{"en-ru-uk", "ru"},
                TinyAsrModelManager.resolvePackAndLang(ready, ready.get(0), "ru-RU"));
        assertArrayEquals(new String[]{"en-ru-uk", "en"},
                TinyAsrModelManager.resolvePackAndLang(ready, ready.get(0), "en"));
        assertArrayEquals(new String[]{"kk-ky", "kk"},
                TinyAsrModelManager.resolvePackAndLang(ready, ready.get(0), "kk"));
        assertArrayEquals(new String[]{"kk-ky", "ky"},
                TinyAsrModelManager.resolvePackAndLang(ready, ready.get(0), "ky-KG"));
        // Unknown language falls back to primary pack default
        assertArrayEquals(new String[]{"en-ru-uk", "ru"},
                TinyAsrModelManager.resolvePackAndLang(ready, ready.get(0), "ja"));

        // Script subtags (uz-Latn/uz-Cyrl, zh-Hans/zh-Hant) normalize cleanly for tinylid.bin
        java.util.List<TinyAsrModelManager.ModelPack> withUzZh = java.util.Arrays.asList(
                TinyAsrModelManager.findPack("en-ru-uk"),
                TinyAsrModelManager.findPack("uz"),
                TinyAsrModelManager.findPack("zh"));
        assertArrayEquals(new String[]{"ru", "en", "uk", "uz", "zh"},
                TinyAsrModelManager.collectLidCandidatesForPacks(withUzZh));
        assertArrayEquals(new String[]{"uz", "uz-Latn"},
                TinyAsrModelManager.resolvePackAndLang(withUzZh, withUzZh.get(0), "uz"));
    }

    @Test
    public void autoFallbackPrefersEnabledBundleOverUnselectedKeyboardLayout() {
        java.util.List<String> ruUz = java.util.Arrays.asList("ru", "uz-Latn");
        // Keyboard layout is en_US, which is NOT in RU+UZ bundle -> must fall back to "ru", NOT "en"
        assertEquals("ru", TinyAsrModelManager.resolveFallbackLanguageForEnabled(ruUz, "en_US"));
        assertEquals("ru", TinyAsrModelManager.resolveFallbackLanguageForEnabled(ruUz, "ru-RU"));
        assertEquals("uz-Latn", TinyAsrModelManager.resolveFallbackLanguageForEnabled(ruUz, "uz_UZ"));
        assertEquals("ru", TinyAsrModelManager.resolveFallbackLanguageForEnabled(ruUz, null));
    }

    @Test
    public void tinyLidProbeTriggersOnSoftSpeechAndNeverStallsPastDeadline() {
        // High calibrated noiseFloor (e.g. user spoke immediately during calibration) must not block LID trigger
        assertTrue(TinyAsrNative.isLidSpeechEnergy(38.0, 80.0));
        assertTrue(TinyAsrNative.isLidSpeechEnergy(22.0, 10.0));
        assertFalse(TinyAsrNative.isLidSpeechEnergy(10.0, 8.0));

        // Fires immediately once ~0.7s speech buffered
        assertFalse(TinyAsrNative.shouldFlushLidProbe(true, 8000, 500L));
        assertTrue(TinyAsrNative.shouldFlushLidProbe(true, TinyAsrNative.LID_SPEECH_SAMPLES, 700L));
        // Even if RMS stays below threshold (very quiet mic), hard deadline opens TinyLID instead of hanging
        assertFalse(TinyAsrNative.shouldFlushLidProbe(false, TinyAsrNative.LID_SPEECH_SAMPLES, 900L));
        assertTrue(TinyAsrNative.shouldFlushLidProbe(
                false, TinyAsrNative.LID_SPEECH_SAMPLES, TinyAsrNative.LID_MAX_WAIT_MS));
    }

    @Test
    public void catalogCoversAllOfficialPacksAndKkKyPresetAndRegionFilters() {
        // KK + KY quick preset resolves to the official single kk-ky pack
        TinyAsrModelManager.LanguagePreset kkKy = null;
        for (TinyAsrModelManager.LanguagePreset p : TinyAsrModelManager.LANGUAGE_PRESETS) {
            if ("kk_ky".equals(p.id)) kkKy = p;
        }
        assertNotNull(kkKy);
        assertFalse(kkKy.isAuthor());
        assertArrayEquals(new String[]{"kk", "ky"}, kkKy.languages);
        java.util.List<TinyAsrModelManager.ModelPack> kkKyResolved =
                TinyAsrModelManager.resolveRequiredPacksForLanguages(
                        java.util.Arrays.asList(kkKy.languages), kkKy.preferredPackId);
        assertEquals(1, kkKyResolved.size());
        assertEquals("kk-ky", kkKyResolved.get(0).id);

        // Every official TelegramMessenger pack (38 ASR packs in models.json) + custom ones are reachable
        String[] officialIds = {
                "en-ru-uk", "en-es-it-pt", "fr-de", "pl-cs-sk", "nl-sv-no-da-is-af", "ro-sq", "hu-fi-et",
                "el", "bg-sr-hr-bs-sl-mk", "be", "lt-lv", "hi-mr-ur", "bn", "gu-bn-pa-si-or-as",
                "ta-te-kn-ml", "zh", "ja", "yue", "ko", "ar", "fa", "am", "ku", "he", "id-ms", "vi",
                "th-lo", "my", "en-km", "tr-az", "uz", "kk-ky", "tg", "tk", "mn", "tt-ba", "ka-hy"};
        for (String id : officialIds) {
            assertNotNull("Missing official pack " + id, TinyAsrModelManager.findPackExact(id));
            assertNull("Official pack must use the default TelegramMessenger URL: " + id,
                    TinyAsrModelManager.findPackExact(id).downloadUrl);
        }
        for (String id : new String[]{"ru-ky", "ru-uz", "ru-kk", "ru-kk-digits"}) {
            assertNotNull("Missing custom pack " + id, TinyAsrModelManager.findPackExact(id));
        }

        java.util.List<TinyAsrModelManager.CatalogLanguage> langs = TinyAsrModelManager.collectAllCatalogLanguages();
        java.util.Set<String> codes = new java.util.HashSet<>();
        for (TinyAsrModelManager.CatalogLanguage l : langs) codes.add(l.code);
        for (String c : new String[]{"kk", "ky", "tg", "tk", "mn", "tt", "ba", "km", "vi", "fa", "el", "hi"}) {
            assertTrue("Catalog must list " + c, codes.contains(c));
        }

        assertEquals("cis", TinyAsrModelManager.regionForLanguage("kk"));
        assertEquals("cis", TinyAsrModelManager.regionForLanguage("uz-Latn"));
        assertEquals("europe", TinyAsrModelManager.regionForLanguage("no-Bokmål"));
        assertEquals("asia", TinyAsrModelManager.regionForLanguage("zh-Hans"));
        assertEquals("mideast", TinyAsrModelManager.regionForLanguage("ku-Kurmanji"));
        assertEquals("other", TinyAsrModelManager.regionForLanguage(null));

        // Stock-by-default: author packs never auto-resolve and catalog rows always point at stock packs
        for (TinyAsrModelManager.CatalogLanguage l : langs) {
            assertFalse("Catalog row " + l.code + " must use a stock pack", TinyAsrModelManager.isCustomPackId(l.packId));
        }
        for (String id : new String[]{"ru-ky", "ru-uz", "ru-kk", "ru-kk-digits", "en-ru-uk-it"}) {
            assertTrue(id, TinyAsrModelManager.isCustomPackId(id));
        }
        assertFalse(TinyAsrModelManager.isCustomPackId("kk-ky"));
        assertFalse(TinyAsrModelManager.isCustomPackId("en-ru-uk"));
        assertFalse(TinyAsrModelManager.isCustomPackId(null));

        java.util.List<TinyAsrModelManager.ModelPack> stockRuKy =
                TinyAsrModelManager.resolveRequiredPacksForLanguages(java.util.Arrays.asList("ru", "ky"));
        assertEquals(2, stockRuKy.size());
        assertEquals("en-ru-uk", stockRuKy.get(0).id);
        assertEquals("kk-ky", stockRuKy.get(1).id);

        java.util.List<TinyAsrModelManager.ModelPack> stockRuUz =
                TinyAsrModelManager.resolveRequiredPacksForLanguages(java.util.Arrays.asList("ru", "uz-Latn"));
        assertEquals(2, stockRuUz.size());
        assertEquals("en-ru-uk", stockRuUz.get(0).id);
        assertEquals("uz", stockRuUz.get(1).id);

        int authorPresets = 0;
        for (TinyAsrModelManager.LanguagePreset p : TinyAsrModelManager.LANGUAGE_PRESETS) {
            if (p.isAuthor()) authorPresets++;
        }
        assertEquals(5, authorPresets); // RU+IT, RU+KK, RU+KK (digits), RU+KY, RU+UZ
    }

    @Test
    public void hasValidFileHeaderValidatesTzfTinylidAndOnnxMagicBytes() throws Exception {
        java.io.File dir = java.nio.file.Files.createTempDirectory("tinyasr_hdr_test").toFile();
        try {
            java.io.File goodTzf = new java.io.File(dir, "en-ru-uk.tzf");
            java.nio.file.Files.write(goodTzf.toPath(), new byte[]{'T', 'Z', 'F', '3', 0, 1});
            assertTrue(TinyAsrModelManager.hasValidFileHeader(goodTzf));

            java.io.File badTzf = new java.io.File(dir, "uz.tzf");
            java.nio.file.Files.write(badTzf.toPath(), new byte[]{'<', 'h', 't', 'm', 'l', '>'});
            assertFalse(TinyAsrModelManager.hasValidFileHeader(badTzf));

            java.io.File goodLid = new java.io.File(dir, "tinylid.bin");
            java.nio.file.Files.write(goodLid.toPath(), new byte[]{'T', 'L', 'I', 'D', 1, 0});
            assertTrue(TinyAsrModelManager.hasValidFileHeader(goodLid));

            java.io.File badLid = new java.io.File(dir, "tinylid.bin.part");
            java.nio.file.Files.write(badLid.toPath(), new byte[]{0, 0, 0, 0});
            assertFalse(TinyAsrModelManager.hasValidFileHeader(badLid));

            java.io.File goodOnnx = new java.io.File(dir, "silero_vad.onnx");
            java.nio.file.Files.write(goodOnnx.toPath(), new byte[]{0x08, 0x08, 0x12, 0x06});
            assertTrue(TinyAsrModelManager.hasValidFileHeader(goodOnnx));

            java.io.File badOnnx = new java.io.File(dir, "silero_vad.onnx.part");
            java.nio.file.Files.write(badOnnx.toPath(), new byte[]{0x1f, (byte) 0x8b, 0x08, 0x00});
            assertFalse(TinyAsrModelManager.hasValidFileHeader(badOnnx));
        } finally {
            for (java.io.File f : dir.listFiles()) f.delete();
            dir.delete();
        }
    }

    @Test
    public void ruItV2UpdateDetection() throws Exception {
        java.io.File dir = java.nio.file.Files.createTempDirectory("tinyasr_ruit_v2_test").toFile();
        try {
            java.io.File ruit = new java.io.File(dir, "en-ru-uk-it.tzf");
            java.nio.file.Files.write(ruit.toPath(), new byte[]{'T', 'Z', 'F', '3', 0, 1});

            // Downloaded before v2 release (2026-12-31T15:00:00Z) with no recorded version -> update available
            assertTrue(ruit.setLastModified(TinyAsrModelManager.TINYASR_RUIT_V2_RELEASE_MS - 86_400_000L));
            assertTrue(TinyAsrModelManager.isRuItFileOutdated(ruit, 0));
            assertTrue(TinyAsrModelManager.isRuItFileOutdated(ruit, 1));
            assertFalse(TinyAsrModelManager.isRuItFileOutdated(ruit, TinyAsrModelManager.TINYASR_RUIT_LATEST_VERSION));

            // Downloaded after v2 release -> already v2
            assertTrue(ruit.setLastModified(TinyAsrModelManager.TINYASR_RUIT_V2_RELEASE_MS + 3_600_000L));
            assertFalse(TinyAsrModelManager.isRuItFileOutdated(ruit, 0));
        } finally {
            for (java.io.File f : dir.listFiles()) f.delete();
            dir.delete();
        }
    }
}
