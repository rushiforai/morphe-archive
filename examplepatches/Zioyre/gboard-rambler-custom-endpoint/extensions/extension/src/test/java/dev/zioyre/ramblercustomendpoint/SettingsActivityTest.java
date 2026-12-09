package dev.zioyre.ramblercustomendpoint;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Dialog;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, manifest = Config.NONE)
public class SettingsActivityTest {
    @Test
    public void screenBuildsAndDialogsAndSwitchesPersistPrefRceKeys() {
        ActivityController<CustomEndpointSettingsActivity> c =
                Robolectric.buildActivity(CustomEndpointSettingsActivity.class).setup();
        CustomEndpointSettingsActivity a = c.get();
        View root = a.getWindow().getDecorView();

        assertFalse(CustomEndpointSettings.read(a).enabled);

        // Backend single-choice dialog writes pref_rce_enabled.
        clickRowWithTitle(root, "Voice typing backend");
        Dialog backendDialog = a.getActiveDialog();
        assertNotNull(backendDialog);
        assertTrue(backendDialog.isShowing());
        clickClickableWithText(backendDialog.getWindow().getDecorView(), "Custom Self-Hosted Endpoint");
        assertTrue(CustomEndpointSettings.read(a).enabled);

        // URL edit dialog writes pref_rce_url and updates summary.
        clickRowWithTitle(root, "Gateway WebSocket URL");
        Dialog urlDialog = a.getActiveDialog();
        assertNotNull(urlDialog);
        EditText urlInput = findType(urlDialog.getWindow().getDecorView(), EditText.class);
        assertNotNull(urlInput);
        urlInput.setText("wss://voice.example.com/gw");
        clickClickableWithText(urlDialog.getWindow().getDecorView(), "OK");
        assertEquals("wss://voice.example.com/gw", CustomEndpointSettings.read(a).url);
        assertNotNull(findText(root, "wss://voice.example.com/gw"));

        // Pipeline mode single-choice dialog writes pref_rce_mode.
        clickRowWithTitle(root, "Pipeline mode");
        Dialog modeDialog = a.getActiveDialog();
        assertNotNull(modeDialog);
        clickClickableWithText(modeDialog.getWindow().getDecorView(), "Voxtral");
        assertEquals(CustomEndpointSettings.MODE_VOXTRAL, CustomEndpointSettings.read(a).mode);

        // Silence auto-stop single-choice dialog writes pref_rce_silence_timeout_ms.
        clickRowWithTitle(root, "Silence auto-stop");
        Dialog silenceDialog = a.getActiveDialog();
        assertNotNull(silenceDialog);
        clickClickableWithText(silenceDialog.getWindow().getDecorView(), "5 seconds");
        assertEquals(5000, CustomEndpointSettings.read(a).silenceTimeoutMs);

        // Switch row writes pref_rce_fallback_to_google.
        assertFalse(CustomEndpointSettings.read(a).fallbackToGoogle);
        clickRowWithTitle(root, "Fall back to Google Rambler");
        assertTrue(CustomEndpointSettings.read(a).fallbackToGoogle);

        // Edit selected text by voice: default ON, switch writes pref_rce_edit_selection.
        assertTrue(CustomEndpointSettings.read(a).editSelection);
        clickRowWithTitle(root, "Edit selected text by voice");
        assertFalse(CustomEndpointSettings.read(a).editSelection);

        // Cleanup prompt: multi-line edit dialog writes pref_rce_system_prompt …
        assertNotNull(findText(root, "Default"));
        clickRowWithTitle(root, "Cleanup prompt");
        Dialog promptDialog = a.getActiveDialog();
        assertNotNull(promptDialog);
        EditText promptInput = findType(promptDialog.getWindow().getDecorView(), EditText.class);
        assertEquals(CustomEndpointSettings.DEFAULT_SYSTEM_PROMPT, promptInput.getText().toString());
        assertTrue((promptInput.getInputType() & android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0);
        promptInput.setText("Fix punctuation only.\nKeep slang.");
        clickClickableWithText(promptDialog.getWindow().getDecorView(), "OK");
        assertEquals("Fix punctuation only.\nKeep slang.", CustomEndpointSettings.read(a).systemPrompt);
        assertNotNull(findText(root, "Custom: Fix punctuation only. Keep slang."));
        // … and "Reset to default" restores the built-in prompt.
        clickRowWithTitle(root, "Cleanup prompt");
        Dialog resetDialog = a.getActiveDialog();
        clickClickableWithText(resetDialog.getWindow().getDecorView(), "Reset to default");
        assertEquals(CustomEndpointSettings.DEFAULT_SYSTEM_PROMPT, CustomEndpointSettings.read(a).systemPrompt);
        assertNotNull(findText(root, "Default"));

        // Test connection row exists and validates empty URL.
        CustomEndpointSettings.Snapshot s = CustomEndpointSettings.read(a);
        c.pause().stop().destroy();
        CustomEndpointSettings.write(a, new CustomEndpointSettings.Snapshot(
                s.enabled, "", s.token, s.mode, s.language, s.streamingPartials, s.cleanup,
                s.silenceTimeoutMs, s.customInstruction, s.reuseRamblerEnhancementsRules,
                s.forwardAppContext, s.appendOnly, s.forwardDictionaryWords,
                s.ramblerEnhancementsTextPipeline, s.statusOverlay, s.fallbackToGoogle));

        ActivityController<CustomEndpointSettingsActivity> c2 =
                Robolectric.buildActivity(CustomEndpointSettingsActivity.class).setup();
        CustomEndpointSettingsActivity a2 = c2.get();
        View root2 = a2.getWindow().getDecorView();
        clickRowWithTitle(root2, "Test connection");
        assertNotNull(findText(root2, "✗ Enter a valid ws:// or wss:// URL first"));
        c2.pause().stop().destroy();
    }

    @Test
    @Config(qualifiers = "night")
    public void screenBuildsCleanlyInDarkMode() {
        ActivityController<CustomEndpointSettingsActivity> c =
                Robolectric.buildActivity(CustomEndpointSettingsActivity.class).setup();
        CustomEndpointSettingsActivity a = c.get();
        assertNotNull(findText(a.getWindow().getDecorView(), "Rambler Custom Endpoint"));
        assertNotNull(findText(a.getWindow().getDecorView(), "Test connection"));
        c.pause().stop().destroy();
    }

    private static void clickRowWithTitle(View root, String title) {
        TextView tv = findClickableRowTitle(root, title);
        assertNotNull("Expected clickable row with title: " + title, tv);
        View clickable = findClickableAncestor(tv);
        assertNotNull("Expected clickable ancestor for: " + title, clickable);
        assertTrue(clickable.performClick());
    }

    private static void clickClickableWithText(View root, String text) {
        TextView tv = findText(root, text);
        assertNotNull("Expected text: " + text, tv);
        View clickable = findClickableAncestor(tv);
        assertNotNull("Expected clickable ancestor for: " + text, clickable);
        assertTrue(clickable.performClick());
    }

    private static TextView findClickableRowTitle(View root, String title) {
        if (root instanceof TextView && title.contentEquals(((TextView) root).getText())) {
            if (findClickableAncestor(root) != null) {
                return (TextView) root;
            }
        }
        if (root instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                TextView found = findClickableRowTitle(g.getChildAt(i), title);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static TextView findText(View root, String text) {
        if (root instanceof TextView && text.contentEquals(((TextView) root).getText())) {
            return (TextView) root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                TextView found = findText(g.getChildAt(i), text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static <T extends View> T findType(View root, Class<T> type) {
        if (type.isInstance(root)) {
            return type.cast(root);
        }
        if (root instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                T found = findType(g.getChildAt(i), type);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static View findClickableAncestor(View v) {
        View cur = v;
        while (cur != null) {
            if (cur.isClickable()) {
                return cur;
            }
            if (!(cur.getParent() instanceof View)) {
                return null;
            }
            cur = (View) cur.getParent();
        }
        return null;
    }
}
