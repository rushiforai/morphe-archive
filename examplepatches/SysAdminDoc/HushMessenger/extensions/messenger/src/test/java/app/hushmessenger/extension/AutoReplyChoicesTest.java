package app.hushmessenger.extension;

import static org.junit.Assert.*;

import android.app.Dialog;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import java.util.Set;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

/** #295 and #332 on the settings page: how a reply is picked when several match, and the chats Auto reply answers. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class AutoReplyChoicesTest {
    private static final String ANA = "ONE_TO_ONE:11:22";
    private static final String CLIMBING = "GROUP:5150";

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.hookErrors.clear();
        Settings.activeAt.clear();
        CrashGuard.resetForTests();
        AutoReply.forgetQueued();
    }

    @After public void forget() {
        Dialog dialog = ShadowDialog.getLatestDialog();
        if (dialog != null && dialog.isShowing()) dialog.dismiss();
        AutoReply.forgetQueued();
    }

    @Test public void thePickSitsUnderEditRepliesAndATapSavesIt() {
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            RadioGroup group = root.findViewWithTag("auto_reply_pick_choices");
            assertNotNull(group);
            View edit = root.findViewWithTag("auto_reply_edit");
            assertSame("in the switch's block, under Edit replies", ((View) edit.getParent()).getParent(), group.getParent());
            assertEquals(AutoReply.PICKS.length, group.getChildCount());
            RadioButton first = root.findViewWithTag(AutoReply.PICK + "_" + AutoReply.FIRST);
            assertTrue("First match shows until one is picked", first.isChecked());
            assertEquals("First match", first.getText().toString());
            RadioButton turns = root.findViewWithTag(AutoReply.PICK + "_" + AutoReply.TURNS);
            assertEquals("Take turns", turns.getText().toString());
            turns.performClick();
            assertEquals(AutoReply.TURNS, Settings.preferences.getString(AutoReply.PICK, null));
            assertTrue(turns.isChecked());
            assertFalse(first.isChecked());
            assertEquals("Auto reply: Take turns", ShadowToast.getTextOfLatestToast());
            assertEquals(AutoReply.TURNS, AutoReply.pickPicked(Settings.preferences));
        }
    }

    @Test public void theRepliesSheetSaysHowAReplyIsPicked() {
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            assertTrue(shows(open(root), "Replies are tried from top to bottom. The first matching reply is sent."));
            ShadowDialog.getLatestDialog().dismiss();
            ShadowLooper.idleMainLooper();
            root.findViewWithTag(AutoReply.PICK + "_" + AutoReply.TURNS).performClick();
            assertTrue(shows(open(root), "Replies are tried from top to bottom, and each chat gets the next matching one in turn."));
        }
    }

    @Test public void aChatThatWroteIsListedAndPickingItLeavesTheOthersUnanswered() {
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            LinearLayout list = root.findViewWithTag("auto_reply_chats_list");
            assertNotNull(list);
            View edit = root.findViewWithTag("auto_reply_edit");
            assertSame("in the switch's block", ((View) edit.getParent()).getParent(), list.getParent());
            assertNotNull("No chat yet says where they'll show", root.findViewWithTag("auto_reply_chats_empty"));
            // Two chats write while settings sits behind Messenger, then Back returns here.
            page.pause().stop();
            AutoReply.remember(Settings.preferences, CLIMBING, "Climbing");
            AutoReply.remember(Settings.preferences, ANA, "Ana");
            page.restart().resume();
            assertNull(root.findViewWithTag("auto_reply_chats_empty"));
            assertEquals("One row a chat", 2, list.getChildCount());
            Switch ana = root.findViewWithTag(AutoReply.CHAT_PREFIX + ANA);
            assertNotNull(ana);
            assertFalse(ana.isChecked());
            assertTrue("With none picked every chat is answered", AutoReply.chosen(Settings.preferences, CLIMBING));
            ana.performClick();
            assertTrue(Settings.preferences.getBoolean(AutoReply.CHAT_PREFIX + ANA, false));
            assertFalse("Turning a chat on leaves the main switch alone", Settings.preferences.getBoolean(AutoReply.KEY, false));
            assertTrue(AutoReply.chosen(Settings.preferences, ANA));
            assertFalse("Once one is picked, the rest aren't answered", AutoReply.chosen(Settings.preferences, CLIMBING));
            // A chat's name finds the Auto reply block.
            ((EditText) root.findViewWithTag("find_control")).setText("climbing");
            Switch climbing = root.findViewWithTag(AutoReply.CHAT_PREFIX + CLIMBING);
            assertTrue(climbing.isShown());
            ((EditText) root.findViewWithTag("find_control")).setText("");
            // The next return builds the rows again from what was saved, still once each.
            page.pause().stop();
            page.restart().resume();
            Switch again = root.findViewWithTag(AutoReply.CHAT_PREFIX + ANA);
            assertNotSame(ana, again);
            assertTrue(again.isChecked());
            assertEquals(2, list.getChildCount());
        }
    }

    @Test public void aBackupCarriesThePickAndThePickedChatsWithTheSwitch() {
        Settings.preferences.edit().putBoolean(AutoReply.KEY, true).putString(AutoReply.PICK, AutoReply.TURNS)
            .putBoolean(AutoReply.CHAT_PREFIX + ANA, true).commit();
        var parsed = ChoiceCodec.parse(ChoiceCodec.encode(Settings.preferences, Set.of(AutoReply.KEY)));
        assertEquals(AutoReply.TURNS, parsed.get(AutoReply.PICK));
        assertEquals(true, parsed.get(AutoReply.CHAT_PREFIX + ANA));
        String other = ChoiceCodec.encode(Settings.preferences, Set.of("stories"));
        assertFalse(other.contains(AutoReply.PICK));
        assertFalse(other.contains(AutoReply.CHAT_PREFIX));
        ChoiceCodec.Value spec = ChoiceCodec.value(AutoReply.PICK);
        assertNotNull(spec);
        assertEquals(AutoReply.FIRST, ChoiceCodec.clean(spec, AutoReply.FIRST));
        assertNull("a pick this build doesn't offer", ChoiceCodec.clean(spec, "random"));
    }

    @Test public void aChatsSwitchNeverGetsTheNewDot() {
        assertFalse(NewRowDots.counts(AutoReply.CHAT_PREFIX + ANA));
        assertTrue(NewRowDots.counts(AutoReply.KEY));
    }

    private static View open(View root) {
        root.findViewWithTag("auto_reply_edit").performClick();
        Dialog dialog = ShadowDialog.getLatestDialog();
        assertTrue(dialog.isShowing());
        return dialog.getWindow().getDecorView();
    }

    private static boolean shows(View view, String words) {
        if (view instanceof TextView && words.equals(((TextView) view).getText().toString())) return true;
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) if (shows(group.getChildAt(i), words)) return true;
        return false;
    }
}
