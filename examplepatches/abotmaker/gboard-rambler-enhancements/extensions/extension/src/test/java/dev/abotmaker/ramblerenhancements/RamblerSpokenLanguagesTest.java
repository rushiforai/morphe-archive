package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.app.Application;
import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.text.Editable;
import android.text.InputType;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.io.File;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Several languages for offline dictation: switching, writing it down again, and suggestions. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "en-rUS")
public class RamblerSpokenLanguagesTest {
    private Application context;
    private boolean savedFeature;
    private boolean savedTools;
    private EditText editor;
    /** Held here because the app only keeps a weak reference to the keyboard. */
    private InputMethodService keyboard;
    private int inputType;
    private final List<RamblerTinyAsrRuntime.Part> parts =
            new ArrayList<RamblerTinyAsrRuntime.Part>();
    private final List<String> messages = new ArrayList<String>();
    /** What the model would write down, by language. */
    private final Map<String, String> inLanguage = new HashMap<String, String>();
    private final List<String> readAgain = new ArrayList<String>();
    private RamblerTinyAsrTake lastTake;
    private Consumer<String> soundsLike;

    @Before
    public void setUp() throws Exception {
        context = RuntimeEnvironment.getApplication();
        savedFeature = RamblerDynamicConfig.FEATURE_LOCAL_TINYASR;
        savedTools = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        RamblerDynamicConfig.FEATURE_LOCAL_TINYASR = true;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        Shadows.shadowOf(context).grantPermissions(Manifest.permission.RECORD_AUDIO);
        install(RamblerTinyAsrModels.findPackById("en-es-it-pt"));
        install(RamblerTinyAsrModels.findPackById("hi-mr-ur"));
        RamblerEnhancementsSettings.writeVoiceEngine(
                context, RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL);
        RamblerTinyAsrRuntime.resetForTesting(parts::add, new RamblerTinyAsrRuntime.Listener() {
            @Override
            public void readAgain(RamblerTinyAsrTake take,
                    RamblerTinyAsrModels.ResolvedModel model, Consumer<String> done) {
                readAgain.add(model.languageCode);
                done.accept(inLanguage.get(model.languageCode));
            }

            @Override
            public void checkLanguage(
                    Context c, RamblerTinyAsrTake take, Consumer<String> done) {
                lastTake = take;
                soundsLike = done;
            }
        });
        RamblerPostDictationByok.clearForTesting();
        RamblerPostDictationByok.setOverridesForTesting(
                (config, task) -> RamblerWritingToolsByokClient.CallResult.ok(
                        "AI(" + task.userMessage + ")", 200, 10),
                null, (c, message) -> messages.add(message), true);
        editor = new EditText(context);
        openField();
    }

    @After
    public void tearDown() {
        RamblerTinyAsrRuntime.resetForTesting(null);
        RamblerPostDictationByok.clearForTesting();
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(null);
        RamblerDynamicConfig.FEATURE_LOCAL_TINYASR = savedFeature;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = savedTools;
        for (File f : RamblerTinyAsrModels.modelsDir(context).listFiles()) {
            f.delete();
        }
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
    }

    private void install(RamblerTinyAsrModels.ModelPack pack) throws Exception {
        RamblerTinyAsrModels.modelsDir(context).mkdirs();
        setSize(RamblerTinyAsrModels.vadFile(context), 200_000);
        setSize(RamblerTinyAsrModels.packFile(context, pack), 2_000_000);
    }

    private static void setSize(File file, long size) throws Exception {
        try (RandomAccessFile f = new RandomAccessFile(file, "rw")) {
            f.setLength(size);
        }
    }

    private EditorInfo field() {
        EditorInfo info = new EditorInfo();
        info.packageName = "com.example.chat";
        info.fieldId = 7;
        info.inputType = inputType;
        return info;
    }

    private void openField() {
        keyboard = new InputMethodService() {
            @Override
            public InputConnection getCurrentInputConnection() {
                return new BaseInputConnection(editor, true) {
                    @Override
                    public Editable getEditable() {
                        return editor.getEditableText();
                    }
                };
            }

            @Override
            public EditorInfo getCurrentInputEditorInfo() {
                return field();
            }
        };
        RamblerPostDictationByok.onImeStartInputView(keyboard, field());
    }

    private void speak(String... codes) {
        assertTrue(RamblerTinyAsrModels.pickLanguages(context, List.of(codes)));
    }

    private RamblerTinyAsrRuntime.Part start() {
        RamblerTinyAsrRuntime.toggle(context);
        return parts.get(parts.size() - 1);
    }

    private void finish(RamblerTinyAsrRuntime.Part part, String words) {
        part.audio.add(new short[RamblerTinyAsrAudio.CHUNK_SAMPLES]);
        RamblerTinyAsrRuntime.stopAndCommit();
        RamblerTinyAsrRuntime.onPartDone(part, words);
    }

    private void dictate(String words) {
        finish(start(), words);
    }

    private String text() {
        return editor.getText().toString();
    }

    private static List<String> labels(Context context) {
        List<String> labels = new ArrayList<String>();
        for (RamblerPostDictationUndoChip.ChipItem item
                : RamblerPostDictationByok.chipItemsForTesting(context)) {
            labels.add(item.selected ? "[" + item.label + "]" : item.label);
        }
        return labels;
    }

    private void tap(String chip) {
        RamblerPostDictationByok.triggerActionChip(context, chip);
    }

    private static String chip(String language) {
        return RamblerPostDictationByok.LANGUAGE_CHIP_PREFIX + language;
    }

    private String language() {
        return RamblerEnhancementsSettings.readLocalAsrLanguage(context);
    }

    private void useAi() {
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        true, RamblerWritingToolsByokClient.PROVIDER_OPENAI, "sk-test",
                        RamblerWritingToolsByokClient.GROQ_BASE_URL,
                        RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));
    }

    @Test
    public void withOneLanguageNothingChanges() {
        dictate("Hello.");
        assertEquals("Hello.", text());
        assertEquals(List.of(), labels(context));
        assertEquals(RamblerEnhancementsSettings.LOCAL_ASR_LANG_AUTO, language());

        speak("hi");
        assertEquals("hi", language());
        assertEquals(List.of(), RamblerTinyAsrModels.spokenLanguages(context));
        assertEquals("hi", start().resolved.languageCode);
        RamblerTinyAsrRuntime.switchLanguage();
        assertEquals("hi", language());

        speak();
        assertEquals(RamblerEnhancementsSettings.LOCAL_ASR_LANG_AUTO, language());
    }

    @Test
    public void theLanguageStaysUntilTheKeyboardChanges() {
        speak("en", "hi");
        assertEquals("en", RamblerTinyAsrModels.languageToUse(context, "en-US"));
        RamblerTinyAsrModels.useLanguage(context, "hi", "en-US");
        assertEquals("hi", RamblerTinyAsrModels.languageToUse(context, "en-US"));
        assertEquals("en", RamblerTinyAsrModels.languageToUse(context, "en-GB"));
        assertEquals("hi", RamblerTinyAsrModels.languageToUse(context, "hi-IN"));
        // A keyboard in a language that is not one of them says nothing.
        assertEquals("hi", RamblerTinyAsrModels.languageToUse(context, "de-DE"));
    }

    @Test
    public void theButtonSwitchesWhileListeningAndIsRemembered() {
        speak("en", "hi");
        RamblerTinyAsrRuntime.Part part = start();
        assertEquals("en", part.resolved.languageCode);
        assertTrue(part.keptChunks > 0);
        RamblerTinyAsrRuntime.switchLanguage();
        assertEquals("hi", part.resolved.languageCode);
        assertEquals("hi", language());
        RamblerTinyAsrRuntime.switchLanguage();
        assertEquals("en", part.resolved.languageCode);
        RamblerTinyAsrRuntime.switchLanguage();

        // Too late once it is being written out.
        RamblerTinyAsrRuntime.stopAndCommit();
        RamblerTinyAsrRuntime.switchLanguage();
        assertEquals("hi", part.resolved.languageCode);
        RamblerTinyAsrRuntime.onPartDone(part, "नमस्ते");
        assertEquals("hi", start().resolved.languageCode);
    }

    @Test
    public void switchingWhilePausedCountsForWhatComesNext() {
        speak("en", "hi");
        RamblerTinyAsrRuntime.Part first = start();
        first.audio.add(new short[10]);
        RamblerTinyAsrRuntime.pauseListening();
        RamblerTinyAsrRuntime.onPartDone(first, "Hello");
        RamblerTinyAsrRuntime.switchLanguage();
        RamblerTinyAsrRuntime.resumeFromPaused(context);
        RamblerTinyAsrRuntime.Part second = parts.get(1);
        assertEquals("hi", second.resolved.languageCode);
        finish(second, "नमस्ते");
        assertEquals("Hello नमस्ते", text());
        // In two languages, so either could be meant for all of it.
        assertEquals(List.of("Retry in English", "Retry in Hindi"), labels(context));
    }

    @Test
    public void retryPutsTheOtherLanguageInItsPlaceAndBack() {
        editor.setText("Before ");
        editor.setSelection(7);
        speak("en", "hi");
        inLanguage.put("hi", "नमस्ते दुनिया");
        dictate("No must a dunya");
        assertEquals("Before No must a dunya", text());
        assertEquals(List.of("Retry in Hindi"), labels(context));
        assertFalse(RamblerPostDictationByok.showsOriginalForTesting());

        tap(chip("hi"));
        assertEquals("Before नमस्ते दुनिया", text());
        assertEquals(List.of("[Hindi]"), labels(context));
        assertTrue(RamblerPostDictationByok.showsOriginalForTesting());
        assertEquals("hi", language());
        assertEquals("नमस्ते दुनिया", RamblerTextPipeline.readHistory(context).get(0).text);
        assertEquals(1, RamblerTextPipeline.readHistory(context).size());

        tap(null);
        assertEquals("Before No must a dunya", text());
        assertEquals(List.of("Hindi"), labels(context));
        assertFalse(RamblerPostDictationByok.showsOriginalForTesting());
        assertEquals("en", language());

        // Known by now, so the recording isn't read once more.
        tap(chip("hi"));
        assertEquals("Before नमस्ते दुनिया", text());
        assertEquals(List.of("hi"), readAgain);
    }

    @Test
    public void retryWithoutWordsLeavesTheText() {
        speak("en", "hi");
        dictate("Hello");
        tap(chip("hi"));
        inLanguage.put("hi", " ");
        tap(chip("hi"));
        assertEquals("Hello", text());
        assertEquals("en", language());
        assertEquals(2, messages.size());
        assertEquals(List.of("Retry in Hindi"), labels(context));
    }

    @Test
    public void retryDoesNotTouchTextTheUserChanged() {
        speak("en", "hi");
        inLanguage.put("hi", "नमस्ते");
        dictate("Hello");
        editor.setText("Hello, all");
        editor.setSelection(10);
        tap(chip("hi"));
        assertEquals("Hello, all", text());
        assertEquals("en", language());
        assertEquals(List.of(), labels(context));
    }

    @Test
    public void theRecordingGoesWithTheBar() {
        speak("en", "hi");
        dictate("Hello");
        start();
        assertEquals(List.of(), labels(context));
        assertFalse(RamblerPostDictationByok.triggerActionChip(context, chip("hi")));
    }

    @Test
    public void passwordsAndVeryLongDictationsAreNotOffered() {
        speak("en", "hi");
        RamblerTinyAsrRuntime.Part part = start();
        part.audio.add(new short[10]);
        part.audio.add(new short[10]);
        part.audio.freeBefore(1);
        RamblerTinyAsrRuntime.stopAndCommit();
        RamblerTinyAsrRuntime.onPartDone(part, "Hello");
        assertEquals("Hello", text());
        assertEquals(List.of(), labels(context));

        inputType = android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD;
        openField();
        dictate("secret");
        assertEquals(List.of(), labels(context));
    }

    @Test
    public void worksWithoutProductivityTools() {
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false;
        speak("en", "hi");
        inLanguage.put("hi", "नमस्ते");
        dictate("No must a");
        assertEquals(List.of("Retry in Hindi"), labels(context));
        tap(chip("hi"));
        assertEquals("नमस्ते", text());
        assertEquals(List.of(), RamblerTextPipeline.readHistory(context));
    }

    @Test
    public void automaticTranslationRunsForTheNewLanguageToo() {
        useAi();
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "French");
        speak("en", "hi");
        inLanguage.put("hi", "नमस्ते");
        dictate("No must a");
        assertEquals("AI(No must a)", text());
        assertTrue(labels(context).contains("Retry in Hindi"));

        tap(chip("hi"));
        assertEquals("AI(नमस्ते)", text());
        assertTrue(labels(context).contains("Hindi"));
        tap(null);
        assertEquals("नमस्ते", text());
        assertTrue(labels(context).contains("[Hindi]"));
        tap(null);
        assertEquals("No must a", text());
        assertEquals("en", language());
    }

    @Test
    public void aQuickActionForTheWholeBoxKeepsWhatIsAroundTheWords() {
        useAi();
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, true);
        RamblerEnhancementsSettings.writePostActionChipsMode(
                context, RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_AUTO);
        editor.setText("Before ");
        editor.setSelection(7);
        speak("en", "hi");
        inLanguage.put("hi", "नमस्ते");
        dictate("No must a");
        List<RamblerPostDictationUndoChip.ChipItem> items =
                RamblerPostDictationByok.chipItemsForTesting(context);
        assertEquals("Retry in Hindi", items.get(0).label);
        assertTrue(items.size() > 1);

        tap(items.get(1).id);
        assertEquals("AI(Before No must a)", text());
        tap(chip("hi"));
        assertEquals("Before नमस्ते", text());
        tap(null);
        assertEquals("Before No must a", text());
    }

    @Test
    public void aSnippetCountsAsWhatWasSaidWhenTheLanguageIsSwitched() {
        RamblerTextPipeline.writeSnippets(context, Collections.singletonList(
                new RamblerTextPipeline.SnippetRule(
                        "s1", "my bio", "one two three four five six seven eight nine ten", true)));
        speak("en", "hi");
        inLanguage.put("hi", "नमस्ते राहुल जी");
        dictate("Ten more words that were said before this one here.");
        assertEquals(10L, RamblerDictationStats.readSnapshot(context).totalWords);

        editor.setText("");
        dictate("my bio");
        assertTrue(text().contains("nine ten"));
        assertEquals(12L, RamblerDictationStats.readSnapshot(context).totalWords);

        tap(chip("hi"));
        assertEquals("नमस्ते राहुल जी", text());
        assertEquals(13L, RamblerDictationStats.readSnapshot(context).totalWords);
        // And back again.
        tap(chip(RamblerTinyAsrTake.FIRST));
        assertTrue(text().contains("nine ten"));
        assertEquals(12L, RamblerDictationStats.readSnapshot(context).totalWords);
        assertEquals(2L, RamblerDictationStats.readSnapshot(context).totalSessions);
    }

    @Test
    public void wordsEditedWhileTheAiWorksAreNotOfferedAgain() throws Exception {
        useAi();
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "French");
        RamblerPostDictationByok.setOverridesForTesting(
                (config, task) -> {
                    if (labels(context).isEmpty()) {
                        return RamblerWritingToolsByokClient.CallResult.fail("HTTP 503", 503, 10);
                    }
                    editor.setText("Typed something else");
                    editor.setSelection(editor.length());
                    return RamblerWritingToolsByokClient.CallResult.ok("AI", 200, 10);
                },
                null, (c, message) -> messages.add(message), true);
        speak("en", "hi");
        install(RamblerTinyAsrModels.LANGUAGE_CHECK);
        assertTrue(RamblerTinyAsrModels.setSuggestsLanguage(context, true));
        dictate("No must a");
        assertTrue(labels(context).contains("Retry in Hindi"));

        tap(RamblerPostDictationByok.RETRY_CHIP_ID);
        assertEquals("Typed something else", text());
        assertEquals(List.of(), labels(context));
        assertTrue(lastTake.isReleased());
    }

    @Test
    public void withTextBehindTheWordsNoTranslationIsAskedFor() {
        useAi();
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, true);
        RamblerEnhancementsSettings.writePostActionChipsMode(
                context, RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_AUTO);
        editor.setText("Before  after");
        editor.setSelection(7);
        speak("en", "hi");
        inLanguage.put("hi", "नमस्ते");
        dictate("No must a");
        tap(RamblerPostDictationByok.chipItemsForTesting(context).get(1).id);
        assertEquals("AI(Before No must a after)", text());

        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "French");
        tap(chip("hi"));
        assertEquals("Before नमस्ते after", text());
        assertTrue(labels(context).contains("[Hindi]"));
        tap(null);
        assertEquals("Before No must a after", text());
    }

    @Test
    public void aSuggestionOnlyNamesTheButton() throws Exception {
        speak("en", "mr", "hi");
        dictate("No must a");
        assertNull(soundsLike); // Off unless turned on.

        install(RamblerTinyAsrModels.LANGUAGE_CHECK);
        assertTrue(RamblerTinyAsrModels.setSuggestsLanguage(context, true));
        editor.setText("");
        dictate("No must a");
        soundsLike.accept(null);
        assertEquals(List.of("Retry in Hindi", "Retry in Marathi"), sorted(labels(context)));
        soundsLike.accept("hi");
        assertEquals(List.of("Heard Hindi, switch?", "Retry in Marathi"), labels(context));
        assertEquals("No must a", text());
        assertEquals("en", language());

        RamblerPostDictationByok.onNewDictationStarted();
        assertTrue(lastTake.isReleased());
        soundsLike.accept("hi"); // Too late.
        assertEquals(List.of(), labels(context));

        assertTrue(RamblerTinyAsrModels.setSuggestsLanguage(context, false));
        assertFalse(RamblerTinyAsrModels.packFile(
                context, RamblerTinyAsrModels.LANGUAGE_CHECK).exists());
    }

    private static List<String> sorted(List<String> list) {
        Collections.sort(list);
        return list;
    }

    @Test
    public void onlyAClearlyLikelierLanguageIsSuggested() {
        List<String> languages = List.of("en", "hi", "ku-Sorani");
        assertEquals("hi", RamblerTinyAsrRuntime.soundsLike(
                languages, new float[]{0.2f, 0.7f, 0f}, "en"));
        assertNull(RamblerTinyAsrRuntime.soundsLike(
                languages, new float[]{0.3f, 0.7f, 0f}, "en"));
        assertNull(RamblerTinyAsrRuntime.soundsLike(
                languages, new float[]{0.1f, 0.9f, 0f}, "hi"));
        // It doesn't know the language that was used, so it can't tell.
        assertNull(RamblerTinyAsrRuntime.soundsLike(
                languages, new float[]{0.1f, 0.9f, 0f}, "ku-Sorani"));
        assertNull(RamblerTinyAsrRuntime.soundsLike(languages, null, "en"));
    }

    @Test
    public void deletingALanguageTakesItOffTheButton() {
        speak("en", "es", "hi");
        RamblerTinyAsrModels.useLanguage(context, "hi", "en-US");
        assertTrue(RamblerTinyAsrModels.deletePack(
                context, RamblerTinyAsrModels.findPackById("hi-mr-ur")));
        assertEquals(List.of("en", "es"), RamblerTinyAsrModels.spokenLanguages(context));
        assertEquals("en", language());
    }

    /** A restored backup names languages that this phone doesn't have yet. */
    @Test
    public void deletingALanguageNeverLeavesOneThatIsNotHere() {
        RamblerEnhancementsSettings.writeLocalAsrLanguages(context, List.of("en", "fr"));
        RamblerEnhancementsSettings.writeLocalAsrLanguage(context, "en");
        assertTrue(RamblerTinyAsrModels.deletePack(
                context, RamblerTinyAsrModels.findPackById("en-es-it-pt")));
        assertEquals(RamblerEnhancementsSettings.LOCAL_ASR_LANG_AUTO, language());
    }

    @Test
    public void paragraphsOnlyGoWhereTheAppTakesSeveralLines() {
        speak("en", "hi");
        inLanguage.put("hi", "नमस्ते।\n\nठीक है।");
        inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE;
        openField();
        dictate("One.\n\nTwo.");
        assertEquals("One.\n\nTwo.", text());
        tap(chip("hi"));
        assertEquals("नमस्ते।\n\nठीक है।", text());

        // A search box, and a terminal, where a line break counts as Enter.
        for (int type : new int[]{InputType.TYPE_CLASS_TEXT, InputType.TYPE_NULL}) {
            inputType = type;
            openField();
            editor.setText("");
            dictate("One.\n\nTwo.");
            assertEquals("One. Two.", text());
            tap(chip("hi"));
            assertEquals("नमस्ते। ठीक है।", text());
        }
        assertEquals("你好。再見。", RamblerTextPipeline.withoutLineBreaks("你好。\n\n再見。"));
    }

    @Test
    public void paragraphsNeedTheirFileAndCanBeTurnedOff() throws Exception {
        assertNull(RamblerTinyAsrModels.resolveReadyModel(context, "en", "en").paragraphsFile);
        install(RamblerTinyAsrModels.PARAGRAPHS);
        File file = RamblerTinyAsrModels.packFile(context, RamblerTinyAsrModels.PARAGRAPHS);
        // Its real size, which is much smaller than a language.
        file.delete();
        setSize(file, 809_036);
        assertEquals(file,
                RamblerTinyAsrModels.resolveReadyModel(context, "en", "en").paragraphsFile);
        assertEquals(2, RamblerTinyAsrModels.installedPacks(context).size());

        assertTrue(RamblerTinyAsrModels.setParagraphs(context, false));
        assertNull(RamblerTinyAsrModels.resolveReadyModel(context, "en", "en").paragraphsFile);
        assertFalse(file.exists());

        // Nothing stays behind once the last language is gone.
        setSize(file, 809_036);
        for (RamblerTinyAsrModels.ModelPack pack : RamblerTinyAsrModels.installedPacks(context)) {
            assertTrue(RamblerTinyAsrModels.deletePack(context, pack));
        }
        assertEquals(0L, RamblerTinyAsrModels.totalInstalledBytes(context));
        assertFalse(file.exists());
    }

    @Test
    public void backupKeepsLanguagesAndStats() throws Exception {
        speak("en", "hi");
        RamblerEnhancementsSettings.writeLocalAsrSuggestLanguage(context, true);
        assertTrue(RamblerEnhancementsSettings.readLocalAsrParagraphs(context));
        RamblerEnhancementsSettings.writeLocalAsrParagraphs(context, false);
        RamblerDictationStats.onDictationCommitted(context, "one two three four");
        String backup = RamblerBackupManager.exportJson(context);
        assertFalse(backup.contains("one two"));

        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        assertTrue(RamblerBackupManager.importJson(context, backup).success);
        assertEquals(List.of("en", "hi"),
                RamblerEnhancementsSettings.readLocalAsrLanguages(context));
        assertTrue(RamblerEnhancementsSettings.readLocalAsrSuggestLanguage(context));
        assertFalse(RamblerEnhancementsSettings.readLocalAsrParagraphs(context));
        assertEquals(4L, RamblerDictationStats.readSnapshot(context).totalWords);

        // This phone has more by now, and the file must not take that away or add to it.
        RamblerDictationStats.onDictationCommitted(context, "five six");
        assertTrue(RamblerBackupManager.importJson(context, backup).success);
        assertEquals(6L, RamblerDictationStats.readSnapshot(context).totalWords);

        JSONObject old = new JSONObject(backup);
        assertNotNull(old.remove("stats"));
        assertTrue(RamblerBackupManager.importJson(context, old.toString()).success);
        assertEquals(6L, RamblerDictationStats.readSnapshot(context).totalWords);
        old.put("stats", "broken");
        assertTrue(RamblerBackupManager.importJson(context, old.toString()).success);
        assertEquals(6L, RamblerDictationStats.readSnapshot(context).totalWords);
    }
}
