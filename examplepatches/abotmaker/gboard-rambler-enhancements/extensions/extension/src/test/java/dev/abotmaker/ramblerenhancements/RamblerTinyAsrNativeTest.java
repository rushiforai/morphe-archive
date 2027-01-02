package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.Intent;
import android.os.Looper;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.view.View;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "en-rUS")
public class RamblerTinyAsrNativeTest {
    private Context context;
    private boolean savedFeatureFlag;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        savedFeatureFlag = RamblerDynamicConfig.FEATURE_LOCAL_TINYASR;
        RamblerDynamicConfig.FEATURE_LOCAL_TINYASR = true;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        cleanupModelsDir();
    }

    @After
    public void tearDown() {
        RamblerDynamicConfig.FEATURE_LOCAL_TINYASR = savedFeatureFlag;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false;
        cleanupModelsDir();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
    }

    private void cleanupModelsDir() {
        File dir = RamblerTinyAsrModels.modelsDir(context);
        if (dir != null && dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                }
            }
        }
    }

    private void createDummyInstalledPack(String packId) throws Exception {
        File dir = RamblerTinyAsrModels.modelsDir(context);
        assertTrue(dir.isDirectory() || dir.mkdirs());
        writeSizedFile(new File(dir, RamblerTinyAsrModels.VAD_FILE_NAME), 120_000);
        RamblerTinyAsrModels.ModelPack pack = RamblerTinyAsrModels.findPackById(packId);
        assertNotNull(pack);
        writeSizedFile(RamblerTinyAsrModels.packFile(context, pack), 1_100_000);
    }

    private static void writeSizedFile(File f, int size) throws Exception {
        FileOutputStream out = new FileOutputStream(f);
        try {
            out.write(new byte[size]);
        } finally {
            out.close();
        }
    }

    @Test
    public void extractEventsAssemblesCommitsPartialsAndReplace() {
        StringBuilder committed = new StringBuilder();

        String p1 = RamblerTinyAsrNative.extractEvents(
                "[{\"type\":\"partial\",\"open\":[{\"text\":\"Hello\"}],\"tail\":[{\"text\":\"world\"}]}]",
                committed);
        assertEquals("Hello world", p1);
        assertEquals("", committed.toString());

        String p2 = RamblerTinyAsrNative.extractEvents(
                "[{\"type\":\"commit\",\"words\":[{\"text\":\"Hello,\"},{\"text\":\"world.\"}]}]",
                committed);
        assertEquals("", p2);
        assertEquals("Hello, world.", committed.toString());

        RamblerTinyAsrNative.extractEvents(
                "[{\"type\":\"replace\",\"words\":[{\"text\":\"Hello,\"},{\"text\":\"\\n\\n\",\"join\":true},{\"text\":\"World.\"}]}]",
                committed);
        assertEquals("Hello,\n\nWorld.", committed.toString());

        assertNull(RamblerTinyAsrNative.extractEvents("[]", committed));
    }

    @Test
    public void modelCatalogMatchesLocalesAndResolvesInstalledPacks() throws Exception {
        assertTrue(RamblerTinyAsrModels.CATALOG.size() >= 30);
        RamblerTinyAsrModels.ModelPack hePack = RamblerTinyAsrModels.findPackById("he");
        assertNotNull(hePack);
        assertEquals("he", hePack.findMatchingLanguageCode("iw-IL"));

        RamblerTinyAsrModels.ModelPack nlPack = RamblerTinyAsrModels.findPackById("nl-sv-no-da-is-af");
        assertNotNull(nlPack);
        assertEquals("no", nlPack.findMatchingLanguageCode("nb-NO"));
        assertEquals("nl", nlPack.findMatchingLanguageCode("nl-NL"));

        assertFalse(RamblerTinyAsrModels.hasAnyReadyModel(context));
        createDummyInstalledPack("en-ru-uk");
        assertTrue(RamblerTinyAsrModels.hasAnyReadyModel(context));

        RamblerTinyAsrModels.ResolvedModel resolvedUk =
                RamblerTinyAsrModels.resolveReadyModel(context, "auto", "uk-UA");
        assertNotNull(resolvedUk);
        assertEquals("en-ru-uk", resolvedUk.pack.id);
        assertEquals("uk", resolvedUk.languageCode);

        RamblerTinyAsrModels.ResolvedModel resolvedOverride =
                RamblerTinyAsrModels.resolveReadyModel(context, "ru", "en-US");
        assertNotNull(resolvedOverride);
        assertEquals("ru", resolvedOverride.languageCode);

        // Never another language than the one spoken.
        assertNull(RamblerTinyAsrModels.resolveReadyModel(context, "auto", "de-DE"));
        assertNull(RamblerTinyAsrModels.resolveReadyModel(context, "de", "en-US"));

        // Deleting a chosen language goes back to following the keyboard.
        RamblerEnhancementsSettings.writeLocalAsrLanguage(context, "ru");

        // Deleting the last language pack also cleans up Silero VAD.
        assertTrue(RamblerTinyAsrModels.deletePack(context, resolvedUk.pack));
        assertFalse(RamblerTinyAsrModels.hasAnyReadyModel(context));
        assertFalse(RamblerTinyAsrModels.isVadInstalled(context));
        assertEquals(
                RamblerEnhancementsSettings.LOCAL_ASR_LANG_AUTO,
                RamblerEnhancementsSettings.readLocalAsrLanguage(context));
    }

    @Test
    public void offersThePackThatFitsTheUsersLanguagesBest() throws Exception {
        assertEquals("en-ru-uk", RamblerTinyAsrModels.packToDownload(
                "en-US", List.of("en-US", "uk-UA")).id);
        assertEquals("bn", RamblerTinyAsrModels.packToDownload("bn-IN", List.of("bn-IN")).id);
        assertNull(RamblerTinyAsrModels.packToDownload("eo", List.of("eo")));

        createDummyInstalledPack("en-ru-uk");
        List<RamblerTinyAsrModels.ModelPack> suggested =
                RamblerTinyAsrModels.suggestedPacks(context, List.of("en-US", "de-DE", "fr-FR"));
        assertEquals(1, suggested.size());
        assertEquals("fr-de", suggested.get(0).id);
        assertFalse(RamblerTinyAsrModels.downloadableLanguageCodes(context).contains("uk"));
    }

    @Test
    public void backupKeepsTheVoiceSettings() throws Exception {
        RamblerEnhancementsSettings.writeVoiceEngine(
                context, RamblerEnhancementsSettings.VOICE_ENGINE_AUTO);
        RamblerEnhancementsSettings.writeLocalAsrLanguage(context, "uk");
        String backup = RamblerBackupManager.exportJson(context);
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        assertTrue(RamblerBackupManager.importJson(context, backup).success);
        assertEquals(
                RamblerEnhancementsSettings.VOICE_ENGINE_AUTO,
                RamblerEnhancementsSettings.readVoiceEngine(context));
        assertEquals("uk", RamblerEnhancementsSettings.readLocalAsrLanguage(context));
    }

    @Test
    public void voiceEngineSettingsPersistAndResetToDefaults() {
        assertEquals(
                RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER,
                RamblerEnhancementsSettings.readVoiceEngine(context));
        assertTrue(RamblerEnhancementsSettings.writeVoiceEngine(
                context, RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL));
        assertTrue(RamblerEnhancementsSettings.writeLocalAsrLanguage(context, "uk"));

        assertEquals(
                RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL,
                RamblerEnhancementsSettings.readVoiceEngine(context));
        assertEquals("uk", RamblerEnhancementsSettings.readLocalAsrLanguage(context));

        assertTrue(RamblerDefaultSettings.restore(context));
        assertEquals(
                RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER,
                RamblerEnhancementsSettings.readVoiceEngine(context));
        assertEquals(
                RamblerEnhancementsSettings.LOCAL_ASR_LANG_AUTO,
                RamblerEnhancementsSettings.readLocalAsrLanguage(context));
    }

    @Test
    public void localAsrSectionRendersCleanlyInSettingsActivity() {
        Intent intent = new Intent(context, RamblerEnhancementsActivity.class)
                .putExtra(
                        RamblerEnhancementsActivity.EXTRA_SECTION,
                        RamblerEnhancementsActivity.SECTION_LOCAL_ASR);
        RamblerEnhancementsActivity activity =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent).setup().get();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        assertNotNull(activity.findRegisteredRowForTesting("local_asr_engine"));
        assertNotNull(activity.findRegisteredRowForTesting("local_asr_language"));
        assertNotNull(activity.findRegisteredRowForTesting("local_asr_packs"));

        // Languages are only for dictation on the phone.
        assertEquals(View.GONE, languages(activity).getVisibility());
        for (String choice : new String[]{"local_asr_engine_auto", "local_asr_engine_local"}) {
            activity.findRegisteredRowForTesting(choice).performClick();
            assertEquals(choice, View.VISIBLE, languages(activity).getVisibility());
        }
        activity.findRegisteredRowForTesting("local_asr_engine").performClick();
        assertEquals(View.GONE, languages(activity).getVisibility());

        // A search result for a hidden language option points at the choice that shows it.
        intent.putExtra(RamblerEnhancementsActivity.EXTRA_HIGHLIGHT_KEY, "local_asr_add_language");
        RamblerEnhancementsActivity found =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent).setup().get();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals(found.findRegisteredRowForTesting("local_asr_engine_local"),
                found.getHighlightedRowForTesting());
    }

    @Test
    public void twoPacksWithEnglishAreNotBothCalledEnglish() throws Exception {
        createDummyInstalledPack("en-es-it-pt");
        createDummyInstalledPack("en-ru-uk");
        // Or opening the page downloads it.
        assertTrue(RamblerTinyAsrModels.setParagraphs(context, false));
        RamblerEnhancementsSettings.writeVoiceEngine(
                context, RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL);
        RamblerEnhancementsActivity activity = Robolectric.buildActivity(
                RamblerEnhancementsActivity.class,
                new Intent(context, RamblerEnhancementsActivity.class).putExtra(
                        RamblerEnhancementsActivity.EXTRA_SECTION,
                        RamblerEnhancementsActivity.SECTION_LOCAL_ASR)).setup().get();
        assertTrue(hasText(activity, "local_asr_pack_en-es-it-pt", "English"));
        assertTrue(hasText(activity, "local_asr_pack_en-ru-uk", "Russian, Ukrainian"));
    }

    private static boolean hasText(RamblerEnhancementsActivity activity, String row, String text) {
        ArrayList<View> found = new ArrayList<>();
        activity.findRegisteredRowForTesting(row)
                .findViewsWithText(found, text, View.FIND_VIEWS_WITH_TEXT);
        for (View view : found) {
            if (text.contentEquals(((android.widget.TextView) view).getText())) {
                return true;
            }
        }
        return false;
    }

    private static View languages(RamblerEnhancementsActivity activity) {
        return activity.getContentContainerForTesting().findViewWithTag("local_asr_languages");
    }

    @Test
    public void commitFromLocalAsrWritesToInputConnectionWithSmartSpacing() {
        EditText editText = new EditText(context);
        editText.setText("Hello");
        editText.setSelection(5);
        BaseInputConnection ic = new BaseInputConnection(editText, true) {
            @Override
            public android.text.Editable getEditable() {
                return editText.getEditableText();
            }
        };
        EditorInfo ei = new EditorInfo();
        ei.packageName = "com.example.chat";

        boolean ok = RamblerTextPipeline.commitFromLocalAsr(context, ic, ei, "world.");
        assertTrue(ok);
        assertEquals("Hello world.", editText.getText().toString());

        List<RamblerTextPipeline.HistoryEntry> history = RamblerTextPipeline.readHistory(context);
        assertFalse(history.isEmpty());
        assertEquals("world.", history.get(0).text);
    }

    @Test
    public void pausePreviewJoinsCleanly() {
        assertEquals(
                "First sentence. Second sentence.",
                RamblerTinyAsrRuntime.joinPreview("First sentence.", "Second sentence."));
        assertEquals(
                "I went to the store.",
                RamblerTinyAsrRuntime.joinPreview("I went to.", "The store."));
    }
}
