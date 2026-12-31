/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Looper;
import android.preference.Preference;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.misc.AssistantStore;
import app.hushtelegram.extension.telegram.misc.LocalServiceForTests;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowToast;

/** The Assistant service and Assistant prompts rows (#133): what they save, what they refuse and what they ask the service. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class AssistantEditorTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final String KEY = "sk-edit-51f3c0";

    private final List<Dialog> opened = new ArrayList<>();
    private ActivityController<Activity> controller;
    private Preference row;

    @Before public void open() throws Exception {
        clear();
        controller = Robolectric.buildActivity(Activity.class).setup();
        row = new Preference(controller.get());
    }

    @After public void close() throws Exception {
        controller.close();
        settle();
        clear();
    }

    private static void clear() {
        while (AssistantStore.removeService(0)) { }
        // Removing them all brings the starters back. Trimming to three kept renamed ones, and the
        // store's static copy handed "Sum up, Fact-check, Reply ideas" to later classes.
        for (int left = AssistantStore.prompts().size(); left > 0; left--) AssistantStore.removePrompt(0);
        HookStatus.clear();
        ShadowToast.reset();
        ShadowDialog.reset();
    }

    private static void settle() throws Exception {
        for (int round = 0; round < 3; round++) {
            Utils.awaitBackgroundTasksForTests();
            Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200));
        }
    }

    private AlertDialog services() {
        AssistantEditor.openServices(controller.get(), row, opened::add);
        return latest();
    }

    private AlertDialog prompts() {
        AssistantEditor.openPrompts(controller.get(), row, opened::add);
        return latest();
    }

    private AlertDialog latest() {
        AlertDialog dialog = (AlertDialog) ShadowDialog.getLatestDialog();
        assertSame("the page hears of every dialog, so it can close them with itself", dialog, opened.get(opened.size() - 1));
        return dialog;
    }

    private static EditText field(Dialog dialog, int id) {
        return dialog.findViewById(id);
    }

    private static void type(Dialog editor, String name, String address, String key, String model) {
        field(editor, android.R.id.input).setText(name);
        field(editor, android.R.id.text1).setText(address);
        field(editor, android.R.id.edit).setText(key);
        field(editor, android.R.id.text2).setText(model);
    }

    private static void press(AlertDialog dialog, int button) throws Exception {
        dialog.getButton(button).performClick();
        settle();
    }

    private static String words(Dialog dialog) {
        StringBuilder all = new StringBuilder();
        ArrayList<View> views = new ArrayList<>(Arrays.asList(dialog.getWindow().getDecorView()));
        for (int i = 0; i < views.size(); i++) {
            View view = views.get(i);
            if (view instanceof TextView && view.getVisibility() == View.VISIBLE) all.append(((TextView) view).getText()).append('\n');
            if (view instanceof android.view.ViewGroup) {
                for (int c = 0; c < ((android.view.ViewGroup) view).getChildCount(); c++) views.add(((android.view.ViewGroup) view).getChildAt(c));
            }
        }
        return all.toString();
    }

    @Test public void theFirstServiceOpensAnEmptyEditorThatSuggestsNoAddress() {
        assertEquals("None yet. Tap to add one with its address and your own key.", AssistantEditor.serviceSummary());
        AlertDialog editor = services();
        for (int id : new int[]{android.R.id.input, android.R.id.text1, android.R.id.edit, android.R.id.text2}) {
            assertEquals("", field(editor, id).getText().toString());
            assertFalse("a hint is no address either", String.valueOf(field(editor, id).getHint()).contains("://"));
        }
        assertEquals("nothing to remove yet", View.GONE, editor.getButton(AlertDialog.BUTTON_NEUTRAL).getVisibility());
        assertEquals(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE,
                editor.getWindow().getAttributes().softInputMode & WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST);
    }

    @Test public void theKeyIsMaskedAndNothingElseKeepsIt() {
        EditText key = field(services(), android.R.id.edit);
        assertTrue(key.getTransformationMethod() instanceof PasswordTransformationMethod);
        assertEquals(InputType.TYPE_TEXT_VARIATION_PASSWORD, key.getInputType() & InputType.TYPE_MASK_VARIATION);
        assertEquals(View.IMPORTANT_FOR_AUTOFILL_NO, key.getImportantForAutofill());
        assertFalse("no saved state holds it", key.isSaveEnabled());
        assertTrue((key.getImeOptions() & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0);
    }

    @Test public void aRefusedFieldKeepsTheEditorAndSavesNothing() throws Exception {
        AlertDialog editor = services();
        String[][] typed = {
                {"", "http://ai.example.com", KEY, "m", "Start with https://. Plain http:// only works for this phone or an IP address on your own network."},
                {"", "https://ai.example.com", "two words", "m", "The key can't hold spaces or special letters."},
                {"", "https://ai.example.com", KEY, "", "Type a model name."},
        };
        for (String[] each : typed) {
            type(editor, each[0], each[1], each[2], each[3]);
            press(editor, AlertDialog.BUTTON_POSITIVE);
            assertTrue(editor.isShowing());
            assertTrue(words(editor), words(editor).contains(each[4]));
            assertEquals(each[1], field(editor, android.R.id.text1).getText().toString());
            assertNull(AssistantStore.service());
        }
    }

    @Test public void aSavedServiceShowsItsHostAndModelButNeverItsKey() throws Exception {
        AlertDialog editor = services();
        type(editor, "", " https://ai.example.com/v1 ", " " + KEY + " ", " model-1 ");
        press(editor, AlertDialog.BUTTON_POSITIVE);
        assertFalse(editor.isShowing());
        assertEquals("Saved.", ShadowToast.getTextOfLatestToast());
        assertEquals(KEY, AssistantStore.service().key);
        assertEquals("https://ai.example.com/v1", AssistantStore.service().address);
        assertEquals("Your AI service at ai.example.com, model model-1.", String.valueOf(row.getSummary()).replaceAll("\\p{Cf}", ""));
        String shown = String.valueOf(services().getListView().getAdapter().getItem(0));
        assertTrue(shown, shown.contains("model-1"));
        assertFalse(shown, shown.contains(KEY));
    }

    private static EditText voiceModel(Dialog editor) {
        return editor.findViewById(AssistantEditor.VOICE_MODEL);
    }

    @Test public void theVoiceModelSaysReadingVoiceMessagesNeedsItAndIsSavedWithTheService() throws Exception {
        AlertDialog editor = services();
        assertEquals("", voiceModel(editor).getText().toString());
        // Read as text through the service only toasts without it, so the field can't call itself optional.
        assertEquals("Model for reading voice messages", String.valueOf(voiceModel(editor).getHint()));
        assertTrue(words(editor), words(editor).contains("Model for reading voice messages\n"));
        assertTrue(words(editor), words(editor).contains("Needed to read voice messages with this service.\n"));
        assertFalse(words(editor), words(editor).contains("voice messages (optional)"));
        type(editor, "", "https://ai.example.com", KEY, "model-1");
        voiceModel(editor).setText("v".repeat(513));
        press(editor, AlertDialog.BUTTON_POSITIVE);
        assertTrue(editor.isShowing());
        assertTrue(words(editor), words(editor).contains("This field is too long. Use 512 characters or fewer."));
        assertNull(AssistantStore.service());
        voiceModel(editor).setText(" hears-1 ");
        press(editor, AlertDialog.BUTTON_POSITIVE);
        assertFalse(editor.isShowing());
        assertEquals("hears-1", AssistantStore.service().voiceModel);
        services().getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        AlertDialog again = latest();
        assertEquals("hears-1", voiceModel(again).getText().toString());
        voiceModel(again).setText("");
        press(again, AlertDialog.BUTTON_POSITIVE);
        assertEquals("", AssistantStore.service().voiceModel);
    }

    @Test public void aTapInTheListSwitchesAndEditOpensTheOneChecked() throws Exception {
        for (String name : new String[]{"One", "Two", "Three"}) {
            assertTrue(AssistantStore.saveService(-1, new AssistantStore.Service(name, "https://" + name.toLowerCase() + ".example.com", "m-" + name, KEY + name)));
        }
        AlertDialog list = services();
        ListView rows = list.getListView();
        assertEquals(2, rows.getCheckedItemPosition());
        rows.performItemClick(null, 0, 0);
        settle();
        assertTrue("the list stays, so Edit means the one checked", list.isShowing());
        assertEquals(0, AssistantStore.using());
        assertTrue(String.valueOf(row.getSummary()).contains("one.example.com"));
        list.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        AlertDialog editor = latest();
        assertFalse(list.isShowing());
        assertEquals("One", field(editor, android.R.id.input).getText().toString());
        assertEquals(KEY + "One", field(editor, android.R.id.edit).getText().toString());
        press(editor, AlertDialog.BUTTON_NEUTRAL);
        assertEquals("Removed.", ShadowToast.getTextOfLatestToast());
        assertEquals(2, AssistantStore.services().size());
        assertEquals("Two", AssistantStore.service().name);
    }

    @Test public void aSixthServiceIsntOffered() {
        for (int i = 0; i < AssistantStore.MAX_SERVICES; i++) {
            assertEquals(i > 0, i > 0 && services().getButton(AlertDialog.BUTTON_NEUTRAL).getVisibility() == View.VISIBLE);
            assertTrue(AssistantStore.saveService(-1, new AssistantStore.Service("s" + i, "https://ai.example.com", "m", "")));
        }
        assertEquals(View.GONE, services().getButton(AlertDialog.BUTTON_NEUTRAL).getVisibility());
    }

    /** Waits for the request's own thread and what it posts. */
    private static void until(java.util.function.BooleanSupplier done) throws Exception {
        for (int i = 0; i < 300 && !done.getAsBoolean(); i++) {
            Thread.sleep(20);
            settle();
        }
        assertTrue("the service never answered", done.getAsBoolean());
    }

    @Test(timeout = 60_000) public void fetchModelsAsksTheAddressTypedAndFillsInTheOnePicked() throws Exception {
        try (LocalServiceForTests service = new LocalServiceForTests((request, out) -> out.write(
                LocalServiceForTests.answer("200 OK", "application/json", "{\"data\":[{\"id\":\"small\"},{\"id\":\"big\"},{\"id\":\"bigger\"}]}")))) {
            AlertDialog editor = services();
            TextView fetch = editor.getWindow().getDecorView().findViewWithTag(AssistantEditor.FETCH);
            fetch.performClick();
            settle();
            assertTrue("no address yet, so nobody to ask", words(editor).contains("Start with https://."));
            assertEquals(0, service.seen.size());

            type(editor, "", service.address(), KEY, "bigger");
            fetch.performClick();
            assertFalse("one at a time", fetch.isEnabled());
            assertTrue(words(editor), words(editor).contains("Loading..."));
            until(() -> ShadowDialog.getLatestDialog() != editor);
            assertEquals("GET /v1/models", service.seen.get(0).line);
            assertEquals("Bearer " + KEY, service.seen.get(0).header("Authorization"));
            assertTrue(fetch.isEnabled());
            AlertDialog picker = (AlertDialog) ShadowDialog.getLatestDialog();
            ListView list = picker.getWindow().getDecorView().findViewWithTag(AssistantEditor.MODELS);
            assertEquals(3, list.getAdapter().getCount());
            assertEquals("the one typed is checked", 1, list.getCheckedItemPosition());
            ((EditText) picker.getWindow().getDecorView().findViewWithTag(AssistantEditor.MODEL_SEARCH)).setText("SM");
            assertEquals(1, list.getAdapter().getCount());
            list.performItemClick(null, 0, 0);
            assertFalse(picker.isShowing());
            assertEquals("small", field(editor, android.R.id.text2).getText().toString());
            assertNull("only Save saves", AssistantStore.service());
        }
    }

    @Test(timeout = 60_000) public void aListThatDoesntComeSaysWhyInTheEditor() throws Exception {
        String[][] answers = {{"404 Not Found", "nope", "The service answered with error 404."},
                {"200 OK", "{\"data\":[]}", "The service lists no models. Type the name yourself."}};
        for (String[] each : answers) {
            try (LocalServiceForTests service = new LocalServiceForTests((request, out) -> out.write(LocalServiceForTests.answer(each[0], "application/json", each[1])))) {
                AlertDialog editor = services();
                type(editor, "", service.address(), KEY, "");
                TextView fetch = editor.getWindow().getDecorView().findViewWithTag(AssistantEditor.FETCH);
                fetch.performClick();
                until(fetch::isEnabled);
                assertTrue(words(editor), words(editor).contains(each[2]));
                assertSame(editor, ShadowDialog.getLatestDialog());
                editor.dismiss();
            }
        }
    }

    @Test public void promptsAreListedEditedAddedAndRemoved() throws Exception {
        assertEquals("Summarize, Explain, Fact-check", AssistantEditor.promptsSummary());
        AlertDialog list = prompts();
        assertEquals(3, list.getListView().getAdapter().getCount());
        list.getListView().performItemClick(null, 0, 0);
        settle();
        AlertDialog editor = latest();
        assertEquals("Summarize", field(editor, android.R.id.text1).getText().toString());
        field(editor, android.R.id.text1).setText(" ");
        press(editor, AlertDialog.BUTTON_POSITIVE);
        assertTrue(editor.isShowing());
        assertTrue(words(editor).contains("Type a name."));
        field(editor, android.R.id.text1).setText("Sum up");
        field(editor, android.R.id.edit).setText("");
        press(editor, AlertDialog.BUTTON_POSITIVE);
        assertTrue(words(editor).contains("Type a prompt."));
        field(editor, android.R.id.edit).setText("One line,\nplease.");
        press(editor, AlertDialog.BUTTON_POSITIVE);
        assertFalse(editor.isShowing());
        assertEquals("One line,\nplease.", AssistantStore.prompts().get(0).text);
        assertEquals("Sum up, Explain, Fact-check", String.valueOf(row.getSummary()));

        press(prompts(), AlertDialog.BUTTON_POSITIVE);
        editor = latest();
        field(editor, android.R.id.text1).setText("Reply ideas");
        field(editor, android.R.id.edit).setText("Suggest three replies.");
        press(editor, AlertDialog.BUTTON_POSITIVE);
        assertEquals("Sum up, Explain, Fact-check, Reply ideas", AssistantEditor.promptsSummary());

        prompts().getListView().performItemClick(null, 1, 1);
        settle();
        press(latest(), AlertDialog.BUTTON_NEUTRAL);
        assertEquals("Sum up, Fact-check, Reply ideas", AssistantEditor.promptsSummary());
    }
}
