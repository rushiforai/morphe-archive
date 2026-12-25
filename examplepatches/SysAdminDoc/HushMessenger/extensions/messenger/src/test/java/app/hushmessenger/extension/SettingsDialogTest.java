package app.hushmessenger.extension;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36}, qualifiers = "en-rUS-w390dp-h844dp-mdpi")
public class SettingsDialogTest {
    private MessageLog.Vault originalVault;

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        originalVault = MessageLog.vault;
        MessageLog.vault = new MessageLogTest.SoftwareVault();
        MessageLog.clear();
    }

    @After public void closeDialog() {
        Dialog dialog = ShadowDialog.getLatestDialog();
        if (dialog != null && dialog.isShowing()) dialog.dismiss();
        MessageLog.clear();
        MessageLog.vault = originalVault;
    }

    private Dialog open(SettingsActivity activity) {
        activity.getWindow().getDecorView().findViewWithTag("auto_reply_edit").performClick();
        Dialog dialog = ShadowDialog.getLatestDialog();
        assertTrue(dialog.isShowing());
        return dialog;
    }

    @Test @SuppressWarnings("deprecation") public void theSheetsBarIconsFollowThePalettesThemeNotItsColor() throws Exception {
        android.app.Activity owner = Robolectric.buildActivity(android.app.Activity.class).setup().get();
        SettingsUi dark = new SettingsUi(owner, false), light = new SettingsUi(owner, true);
        // A dark palette that isn't pure black, the kind a softer dark mode would bring.
        java.lang.reflect.Field background = SettingsUi.class.getDeclaredField("background");
        background.setAccessible(true);
        background.setInt(dark, 0xff10151d);
        int bars = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        SettingsDialog sheet = new SettingsDialog(owner, dark, new SettingsText(owner), "Title", "Hint");
        assertEquals(0, sheet.dialog.getWindow().getDecorView().getSystemUiVisibility() & bars);
        sheet = new SettingsDialog(owner, light, new SettingsText(owner), "Title", "Hint");
        assertEquals(bars, sheet.dialog.getWindow().getDecorView().getSystemUiVisibility() & bars);
    }

    @Test public void anIncompleteRuleStaysOpenUntilItsReplyIsWritten() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            Dialog dialog = open(screen.get());
            View root = dialog.getWindow().getDecorView();
            EditText words = root.findViewWithTag("auto_reply_when"), reply = root.findViewWithTag("auto_reply_reply");
            words.setText("hello");
            root.findViewWithTag("auto_reply_save").performClick();
            assertTrue(dialog.isShowing());
            assertTrue(AutoReply.rules(Settings.preferences).isEmpty());
            assertEquals(View.VISIBLE, root.findViewWithTag("auto_reply_error").getVisibility());
            assertTrue(reply.hasFocus());
            reply.setText("Hi there");
            assertEquals(View.GONE, root.findViewWithTag("auto_reply_error").getVisibility());
            root.findViewWithTag("auto_reply_save").performClick();
            assertFalse(dialog.isShowing());
            assertEquals("Hi there", AutoReply.rules(Settings.preferences).get(0).reply);
        }
    }

    @Test public void unfinishedRepliesAndSelectionSurviveRecreationWithoutSaving() {
        Bundle state = new Bundle();
        Dialog old;
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            old = open(screen.get());
            View root = old.getWindow().getDecorView();
            ((EditText) root.findViewWithTag("auto_reply_when")).setText(" hello, hours ");
            EditText reply = root.findViewWithTag("auto_reply_reply");
            reply.setText("Draft with trailing space ");
            reply.requestFocus();
            reply.setSelection(3, 8);
            ((CheckBox) root.findViewWithTag("auto_reply_groups")).setChecked(true);
            screen.get().onSaveInstanceState(state);
        }
        assertFalse(old.isShowing());
        assertTrue(AutoReply.rules(Settings.preferences).isEmpty());
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).create(state).start().resume().visible()) {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            Dialog restored = ShadowDialog.getLatestDialog();
            assertTrue(restored.isShowing());
            View root = restored.getWindow().getDecorView();
            EditText words = root.findViewWithTag("auto_reply_when"), reply = root.findViewWithTag("auto_reply_reply");
            assertEquals(" hello, hours ", words.getText().toString());
            assertEquals("Draft with trailing space ", reply.getText().toString());
            assertEquals(3, reply.getSelectionStart());
            assertEquals(8, reply.getSelectionEnd());
            assertTrue(reply.hasFocus());
            assertTrue(((CheckBox) root.findViewWithTag("auto_reply_groups")).isChecked());
            assertTrue(AutoReply.rules(Settings.preferences).isEmpty());
        }
    }

    @Test public void cancelLeavesPreviouslySavedRepliesAlone() {
        AutoReply.save(Settings.preferences, List.of(new AutoReply.Rule("hello", "Saved reply")), false);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            Dialog dialog = open(screen.get());
            View root = dialog.getWindow().getDecorView();
            ((EditText) root.findViewWithTag("auto_reply_reply")).setText("Discard this");
            root.findViewWithTag("auto_reply_cancel").performClick();
            assertFalse(dialog.isShowing());
            assertEquals("Saved reply", AutoReply.rules(Settings.preferences).get(0).reply);
        }
    }

    @Test public void theRuleLimitDisablesAddingAndRemovalRestoresIt() {
        List<AutoReply.Rule> rules = new ArrayList<>();
        for (int i = 0; i < AutoReply.MAX_RULES; i++) rules.add(new AutoReply.Rule("word" + i, "Reply " + i));
        AutoReply.save(Settings.preferences, rules, false);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = open(screen.get()).getWindow().getDecorView();
            Button add = root.findViewWithTag("auto_reply_add");
            assertFalse(add.isEnabled());
            root.findViewWithTag("auto_reply_remove").performClick();
            assertTrue(add.isEnabled());
            add.performClick();
            assertFalse(add.isEnabled());
        }
    }

    @Test public void shortLargeTextSheetsScrollTheirActionsIntoReach() {
        RuntimeEnvironment.setFontScale(2f);
        RuntimeEnvironment.setQualifiers("en-rUS-w320dp-h300dp-mdpi");
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = open(screen.get()).getWindow().getDecorView();
            View sheet = root.findViewWithTag("settings_dialog");
            sheet.measure(View.MeasureSpec.makeMeasureSpec(320, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(300, View.MeasureSpec.EXACTLY));
            sheet.layout(0, 0, 320, 300);
            ScrollView scroll = root.findViewWithTag("dialog_scroll");
            View actions = root.findViewWithTag("dialog_actions");
            assertSame(scroll.getChildAt(0), actions.getParent());
            assertEquals(LinearLayout.VERTICAL, ((LinearLayout) actions).getOrientation());
            scroll.fullScroll(View.FOCUS_DOWN);
            assertTrue(scroll.getScrollY() > 0);
            assertTrue(root.findViewWithTag("auto_reply_save").getWidth() <= 280);
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsets insets = new WindowInsets.Builder().setInsets(WindowInsets.Type.systemBars(), Insets.of(0, 24, 0, 16))
                    .setInsets(WindowInsets.Type.ime(), Insets.of(0, 0, 0, 180)).build();
                sheet.dispatchApplyWindowInsets(insets);
                assertEquals(196, sheet.getPaddingBottom());
                assertEquals(44, sheet.getPaddingTop());
            }
        }
    }

    @Test public void rtlSheetsSetBothLayoutAndTextDirection() {
        RuntimeEnvironment.setQualifiers("ar-rXB-w390dp-h844dp-mdpi");
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View sheet = open(screen.get()).getWindow().getDecorView().findViewWithTag("settings_dialog");
            assertEquals(View.LAYOUT_DIRECTION_RTL, sheet.getLayoutDirection());
            assertEquals(View.TEXT_DIRECTION_RTL, sheet.getTextDirection());
        }
    }

    @Test public void userContentKeepsItsOwnParagraphDirectionInRtlSheets() throws Exception {
        RuntimeEnvironment.setQualifiers("ar-rXB-w390dp-h844dp-mdpi");
        String latin = "Meet at 5 p.m.!", arabic = "مرحبا بالعالم!";
        MessageLog.write(Settings.appContext, List.of(new MessageLog.Entry(System.currentTimeMillis(), "t", latin)));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            Dialog dialog = open(screen.get());
            View root = dialog.getWindow().getDecorView();
            EditText field = root.findViewWithTag("auto_reply_reply");
            field.setText(latin);
            layout(root);
            assertEquals(1, field.getLayout().getParagraphDirection(0));
            field.setText(arabic);
            layout(root);
            assertEquals(-1, field.getLayout().getParagraphDirection(0));
            dialog.dismiss();
            screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            TextView body = awaitText(root, latin);
            layout(root);
            assertEquals(1, body.getLayout().getParagraphDirection(0));
            assertTrue(body.isTextSelectable());
        }
    }

    @Test public void aLongLogBuildsItsCardsAPageAtATimeAsItScrolls() throws Exception {
        int page = MessageLogSheet.MESSAGE_LOG_PAGE, count = 3 * page + 5;
        long now = System.currentTimeMillis();
        List<MessageLog.Entry> entries = new ArrayList<>();
        for (int i = 0; i < count; i++) entries.add(new MessageLog.Entry(now - (count - i) * 1000L, "t", "Message " + i));
        MessageLog.write(Settings.appContext, entries);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "Message " + (count - 1));
            layout(root);
            ScrollView scroll = root.findViewWithTag("dialog_scroll");
            LinearLayout list = root.findViewWithTag("message_log_results");
            assertEquals(page, list.getChildCount());
            for (int built = page; built < count; built = Math.min(count, built + page)) {
                scroll.scrollTo(0, scroll.getChildAt(0).getHeight());
                // Scrolled twice before the page it asked for is built, it still gets one page.
                scroll.scrollTo(0, scroll.getScrollY() - 1);
                Shadows.shadowOf(Looper.getMainLooper()).idle();
                assertEquals(Math.min(count, built + page), list.getChildCount());
                // Scrolled again before that page is laid out, it doesn't take it for the end and pull in the next.
                scroll.scrollTo(0, scroll.getScrollY() - 1);
                Shadows.shadowOf(Looper.getMainLooper()).idle();
                assertEquals(Math.min(count, built + page), list.getChildCount());
                layout(root);
            }
            // Every entry is reachable, newest first.
            for (int i = 0; i < count; i++) assertNotNull(findText(list.getChildAt(i), "Message " + (count - 1 - i)));
        }
    }

    @Test public void unsentMessagesAreMarkedAndCanBeShownOnTheirOwn() throws Exception {
        long now = System.currentTimeMillis();
        MessageLog.write(Settings.appContext, List.of(
            new MessageLog.Entry(now - 3000, "t", "kept one"),
            new MessageLog.Entry(now - 2000, "t", "taken back", "Ana", "", "mid.1", true),
            new MessageLog.Entry(now - 1000, "t", "still here")));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsText text = new SettingsText(screen.get());
            screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "taken back");
            TextView badge = root.findViewWithTag("message_log_unsent_badge");
            assertEquals(text.get("message_log_unsent"), badge.getText().toString());
            assertNotNull(findText(root, "kept one"));
            TextView filter = root.findViewWithTag("message_log_unsent_only");
            assertEquals(text.get("message_log_unsent_only"), filter.getText().toString());
            filter.performClick();
            awaitText(root, text.get("message_log_show_all"));
            assertNotNull(findText(root, "taken back"));
            assertNull(findText(root, "kept one"));
            assertNull(findText(root, "still here"));
            ((TextView) root.findViewWithTag("message_log_unsent_only")).performClick();
            awaitText(root, "still here");
            assertNotNull(findText(root, "kept one"));
        }
    }

    /** #354: a link the log kept, like a shared reel's, opens when it's tapped, and the bubble stays selectable. */
    @Test public void aKeptLinkOpensWhenItsTapped() throws Exception {
        String reel = "https://www.instagram.com/reel/C0ffee123/";
        String words = "look at this\n" + reel;
        MessageLog.write(Settings.appContext, List.of(
            new MessageLog.Entry(System.currentTimeMillis() - 1000, "t", words, "Ana", "", "mid.1", true)));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            TextView body = awaitText(root, words);
            assertTrue(body.isTextSelectable());
            android.text.style.URLSpan[] links = ((android.text.Spanned) body.getText())
                .getSpans(0, body.length(), android.text.style.URLSpan.class);
            assertEquals("only the link, not the words before it", 1, links.length);
            assertEquals(reel, links[0].getURL());
            assertEquals(words.indexOf(reel), ((android.text.Spanned) body.getText()).getSpanStart(links[0]));
            assertNotEquals("TextView opens a tapped link in selectable text only with a mask", 0, body.getAutoLinkMask());
            links[0].onClick(body);
            Intent opened = Shadows.shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
            assertNotNull(opened);
            assertEquals(Intent.ACTION_VIEW, opened.getAction());
            assertEquals(reel, opened.getDataString());
        }
    }

    /** #272: a log nobody has unsent from yet still shows the filter, and it says there's nothing taken back so far. */
    @Test public void theUnsentFilterShowsBeforeAnythingIsUnsent() throws Exception {
        long now = System.currentTimeMillis();
        MessageLog.write(Settings.appContext, List.of(
            new MessageLog.Entry(now - 2000, "t", "kept one"),
            new MessageLog.Entry(now - 1000, "t", "still here")));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsText text = new SettingsText(screen.get());
            screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "still here");
            TextView filter = root.findViewWithTag("message_log_unsent_only");
            assertNotNull(filter);
            assertEquals(text.get("message_log_unsent_only"), filter.getText().toString());
            filter.performClick();
            awaitText(root, text.get("message_log_no_unsent"));
            assertNull(findText(root, "kept one"));
            assertNull(root.findViewWithTag("message_log_no_match"));
            assertFalse(root.findViewWithTag("message_log_save_text").isEnabled());
            filter.performClick();
            awaitText(root, "kept one");
        }
    }

    private static void awaitToast(String expected) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 5000;
        do {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            if (expected.equals(ShadowToast.getTextOfLatestToast())) return;
            Thread.sleep(20);
        } while (System.currentTimeMillis() < deadline);
        fail("Missing toast: " + expected + "; latest toast: " + ShadowToast.getTextOfLatestToast());
    }

    @Test public void theSearchBoxNarrowsTheLogAndIgnoresAccents() throws Exception {
        long now = System.currentTimeMillis();
        MessageLog.write(Settings.appContext, List.of(
            new MessageLog.Entry(now - 2000, "t1", "Hẹn gặp ở quán cà phê", "Ana", "", "mid.1", false),
            new MessageLog.Entry(now - 1000, "t2", "lunch tomorrow", "Ben", "", "mid.2", false)));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsText text = new SettingsText(screen.get());
            screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "lunch tomorrow");
            android.widget.EditText search = root.findViewWithTag("message_log_search");
            search.setText("QUAN ca phe");
            assertNotNull(findText(root, "Hẹn gặp ở quán cà phê"));
            assertNull(findText(root, "lunch tomorrow"));
            // A sender's name counts as well as the words, and the box keeps its place while the results change.
            search.setText("ben");
            assertSame(search, root.findViewWithTag("message_log_search"));
            assertNotNull(findText(root, "lunch tomorrow"));
            assertNull(findText(root, "Hẹn gặp ở quán cà phê"));
            search.setText("nobody said this");
            TextView none = root.findViewWithTag("message_log_no_match");
            assertEquals(text.get("message_log_no_match"), none.getText().toString());
            assertFalse(root.findViewWithTag("message_log_save_text").isEnabled());
            assertFalse(root.findViewWithTag("message_log_save_csv").isEnabled());
            search.setText("");
            assertNotNull(findText(root, "lunch tomorrow"));
            assertTrue(root.findViewWithTag("message_log_save_csv").isEnabled());
        }
    }

    @Test public void theByChatViewOpensAChatAndGoesBack() throws Exception {
        long now = System.currentTimeMillis();
        MessageLog.write(Settings.appContext, List.of(
            new MessageLog.Entry(now - 3000, "t1", "first from ana", "Ana", "", "mid.1", false),
            new MessageLog.Entry(now - 2000, "t2", "from the group", "Ben", "Trip", "mid.2", false),
            new MessageLog.Entry(now - 1000, "t1", "second from ana", "Ana", "", "mid.3", false)));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsText text = new SettingsText(screen.get());
            screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "second from ana");
            TextView byChat = root.findViewWithTag("message_log_by_chat");
            assertEquals(text.get("message_log_by_chat"), byChat.getText().toString());
            byChat.performClick();
            assertEquals(text.get("message_log_by_date"), byChat.getText().toString());
            // Chats, not messages: only each chat's newest line shows, under its name, as in Messenger's chat list.
            assertNull(findText(root, "first from ana"));
            LinearLayout results = root.findViewWithTag("message_log_results");
            assertEquals(2, results.getChildCount());
            // The most recent chat first, under the group's name when it has one.
            assertNotNull(findText(results.getChildAt(0), "Ana"));
            assertNotNull(findText(results.getChildAt(0), "second from ana"));
            assertNotNull(findText(results.getChildAt(1), "Trip"));
            results.getChildAt(1).performClick();
            assertNotNull(findText(root, "from the group"));
            assertNull(findText(root, "first from ana"));
            root.findViewWithTag("message_log_all_chats").performClick();
            assertEquals(2, ((LinearLayout) root.findViewWithTag("message_log_results")).getChildCount());
            byChat.performClick();
            assertNotNull(findText(root, "first from ana"));
            assertNotNull(findText(root, "from the group"));
        }
    }

    @Test public void theHintSaysWhatOrderEachViewIsIn() throws Exception {
        MessageLog.write(Settings.appContext, List.of(new MessageLog.Entry(System.currentTimeMillis() - 1000, "t1", "hello", "Ana", "", "mid.1", false)));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsText text = new SettingsText(screen.get());
            screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "hello");
            TextView hint = root.findViewWithTag("dialog_hint");
            assertEquals(text.get("message_log_hint"), hint.getText().toString());
            root.findViewWithTag("message_log_by_chat").performClick();
            assertEquals(text.get("message_log_hint_by_chat"), hint.getText().toString());
            // An opened chat lists its messages, newest first, and All chats goes back to the cards.
            root.findViewWithTag("message_log_chat").performClick();
            assertEquals(text.get("message_log_hint"), hint.getText().toString());
            root.findViewWithTag("message_log_all_chats").performClick();
            assertEquals(text.get("message_log_hint_by_chat"), hint.getText().toString());
            root.findViewWithTag("message_log_by_chat").performClick();
            assertEquals(text.get("message_log_hint"), hint.getText().toString());
        }
    }

    /** #200: the log looks like Messenger's chats, in Messenger's softer dark greys, with a face on every row. */
    @Test public void theLogIsMessengersDarkGreyWithAFaceOnEveryRow() throws Exception {
        MaterialYouTheme.forgetDarkModeAnswer();
        long now = System.currentTimeMillis();
        MessageLog.write(Settings.appContext, List.of(
            new MessageLog.Entry(now - 2000, "ONE_TO_ONE:1:2", "hello there", "Ana", "", "mid.1", false),
            new MessageLog.Entry(now - 1000, "GROUP:7", "from the group", "Ben", "Trip", "mid.2", false)));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "hello there");
            assertEquals(0xff1c1c1d, sheetColor(root));
            LinearLayout results = root.findViewWithTag("message_log_results");
            assertEquals(2, results.getChildCount());
            for (int i = 0; i < 2; i++) assertNotNull("a face beside message " + i, results.getChildAt(i).findViewWithTag("message_log_face"));
            root.findViewWithTag("message_log_by_chat").performClick();
            assertEquals(2, results.getChildCount());
            for (int i = 0; i < 2; i++) {
                View row = results.getChildAt(i);
                assertEquals("message_log_chat", row.getTag());
                assertNotNull("a face on chat " + i, row.findViewWithTag("message_log_face"));
            }
            // The newest message stands under the chat's name, like Messenger's chat list.
            assertNotNull(findText(results.getChildAt(0), "from the group"));
            assertNotNull(findText(results.getChildAt(1), "hello there"));
        }
    }

    /** #200: light or dark with Messenger, and Material You's pure black when that's picked. */
    @Test public void theLogFollowsMessengersLightModeAndMaterialYousBlack() throws Exception {
        MessageLog.write(Settings.appContext, List.of(new MessageLog.Entry(System.currentTimeMillis() - 1000, "t1", "hello", "Ana", "", "mid.1", false)));
        try {
            MaterialYouTheme.darkModeAnswer(false);
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
                View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
                awaitText(root, "hello");
                assertEquals("Messenger is light, Hush's own Light theme is off", 0xffffffff, sheetColor(root));
                ShadowDialog.getLatestDialog().dismiss();
            }
            Settings.preferences.edit().putBoolean(MaterialYouTheme.KEY, true).putBoolean(MaterialYouTheme.BLACK_KEY, true).commit();
            MaterialYouTheme.darkModeAnswer(true);
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
                View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
                awaitText(root, "hello");
                assertEquals(0xff000000, sheetColor(root));
            }
        } finally {
            MaterialYouTheme.forgetDarkModeAnswer();
        }
    }

    /** #200: a chat's kept picture shows on its row and beside its messages; a group without one gets two blank faces. */
    @Test @Config(sdk = 36) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void aChatsKeptPictureShowsOnItsRowsAndAGroupWithoutOneGetsTwoBlankFaces() throws Exception {
        MaterialYouTheme.forgetDarkModeAnswer();
        Settings.hookErrors.clear();
        MessageLogFaces.keep(Settings.appContext, "ONE_TO_ONE:1:2", "Ana",
            new MessageLogFaces.Found(MessageLogFacesTest.solid(android.graphics.Color.RED), null));
        long now = System.currentTimeMillis();
        MessageLog.write(Settings.appContext, List.of(
            new MessageLog.Entry(now - 2000, "ONE_TO_ONE:1:2", "hello there", "Ana", "", "mid.1", false),
            new MessageLog.Entry(now - 1000, "GROUP:7", "from the group", "Ben", "Trip", "mid.2", false)));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "hello there");
            LinearLayout results = root.findViewWithTag("message_log_results");
            // Newest first: the group's message from Ben, who has no picture, then Ana's.
            awaitPicture(results.getChildAt(1));
            assertFalse(face(results.getChildAt(0)).hasPicture());
            root.findViewWithTag("message_log_by_chat").performClick();
            View group = results.getChildAt(0), direct = results.getChildAt(1);
            assertTrue("Messenger's two blank faces for a group", face(group).group());
            assertFalse(face(group).hasPicture());
            awaitPicture(direct);
            layout(root);
            View shown = direct.findViewWithTag("message_log_face");
            android.graphics.Bitmap shot = android.graphics.Bitmap.createBitmap(shown.getWidth(), shown.getHeight(), android.graphics.Bitmap.Config.ARGB_8888);
            shown.draw(new android.graphics.Canvas(shot));
            int middle = shot.getPixel(shot.getWidth() / 2, shot.getHeight() / 2);
            assertTrue(Integer.toHexString(middle), android.graphics.Color.red(middle) > 200 && android.graphics.Color.green(middle) < 60);
            assertEquals("round", 0, android.graphics.Color.alpha(shot.getPixel(1, 1)));
            assertTrue(Settings.hookErrors.toString(), Settings.hookErrors.isEmpty());
        }
    }

    private static MessageLogFace face(View row) {
        return (MessageLogFace) row.findViewWithTag("message_log_face").getBackground();
    }

    private static void awaitPicture(View row) throws Exception {
        long deadline = System.currentTimeMillis() + 5000;
        while (!face(row).hasPicture() && System.currentTimeMillis() < deadline) {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            Thread.sleep(10);
        }
        assertTrue("the kept picture shows", face(row).hasPicture());
    }

    private static int sheetColor(View root) {
        return ((android.graphics.drawable.ColorDrawable) root.findViewWithTag("settings_dialog").getBackground()).getColor();
    }

    @Test public void aPhotoTheLogCantOpenSaysSoInItsPlace() throws Exception {
        // A kept photo's name with nothing under it, as when its file was lost.
        String gone = "ab".repeat(32);
        MessageLog.write(Settings.appContext, List.of(
            new MessageLog.Entry(System.currentTimeMillis() - 1000, "t1", "look at this", "Ana", "", "mid.1", false, true, gone)));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsText text = new SettingsText(screen.get());
            screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "look at this");
            View missing = root.findViewWithTag("message_log_photo_missing");
            assertEquals(text.get("message_log_photo_missing"), ((TextView) missing).getText().toString());
            long deadline = System.currentTimeMillis() + 3000;
            while (missing.getVisibility() != View.VISIBLE && System.currentTimeMillis() < deadline) {
                Shadows.shadowOf(Looper.getMainLooper()).idle();
                Thread.sleep(10);
            }
            assertEquals(View.VISIBLE, missing.getVisibility());
            assertEquals(View.GONE, root.findViewWithTag("message_log_photo").getVisibility());
        }
    }

    /** #289: a kept voice message saves out decrypted, and Delete takes it off the log with an Undo that brings it back. */
    @Test public void aKeptClipSavesOutAndDeletesWithUndo() throws Exception {
        String name = "cd".repeat(32);
        byte[] clip = "ftypM4A clip bytes".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        MessageLogMedia.restore(Settings.appContext, java.util.Map.of(name, clip));
        MessageLog.write(Settings.appContext, List.of(new MessageLog.Entry(System.currentTimeMillis() - 1000, "t1",
            "Sent a voice message", "Ana", "", "mid.1", false, true, name, MessageLogAttachment.AUDIO)));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            SettingsText text = new SettingsText(activity);
            activity.getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "Sent a voice message");
            // The seek bar waits for the clip to play.
            assertEquals(View.GONE, root.findViewWithTag("message_log_seek").getVisibility());

            root.findViewWithTag("message_log_media_save").performClick();
            var request = Shadows.shadowOf(activity).getNextStartedActivityForResult();
            assertEquals(android.content.Intent.ACTION_CREATE_DOCUMENT, request.intent.getAction());
            assertEquals("audio/mp4", request.intent.getType());
            assertTrue(request.intent.getStringExtra(android.content.Intent.EXTRA_TITLE).endsWith(".m4a"));
            android.net.Uri file = android.net.Uri.parse("content://test/clip.m4a");
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            Shadows.shadowOf(activity.getContentResolver()).registerOutputStream(file, out);
            activity.onActivityResult(request.requestCode, android.app.Activity.RESULT_OK, new android.content.Intent().setData(file));
            awaitToast(text.get("message_log_media_saved"));
            assertArrayEquals(clip, out.toByteArray());

            root.findViewWithTag("message_log_media_delete").performClick();
            awaitTag(root, "message_log_media_undo");
            assertNull(root.findViewWithTag("message_log_clip"));
            assertFalse(MessageLogMedia.file(Settings.appContext, name).exists());
            assertEquals("", MessageLog.entries().get(0).media);
            assertEquals("Sent a voice message", MessageLog.entries().get(0).text);

            root.findViewWithTag("message_log_media_undo").performClick();
            awaitTag(root, "message_log_clip");
            assertNull(root.findViewWithTag("message_log_media_undo"));
            MessageLog.Entry back = MessageLog.entries().get(0);
            assertEquals(name, back.media);
            assertEquals(MessageLogAttachment.AUDIO, back.mediaType);
            assertArrayEquals(clip, MessageLogMedia.open(Settings.appContext, name));
        }
    }

    /**
     * #338: the log's settings say how much room its kept photos, videos and voice messages take, and one tap deletes
     * them, files nothing points at included, with the messages left in the log and an Undo that brings them back.
     */
    @Test public void keptMediaShowsItsSizeAndDeletesAtOnceWithUndo() throws Exception {
        String name = "cd".repeat(32), orphan = "ef".repeat(32);
        byte[] clip = new byte[300_000];
        clip[0] = 7;
        MessageLogMedia.restore(Settings.appContext, java.util.Map.of(name, clip, orphan, new byte[200_000]));
        MessageLog.write(Settings.appContext, List.of(new MessageLog.Entry(System.currentTimeMillis() - 1000, "t1",
            "Sent a voice message", "Ana", "", "mid.1", false, true, name, MessageLogAttachment.AUDIO)));
        long size = MessageLogMedia.bytes(Settings.appContext);
        assertTrue(size > 500_000);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            SettingsText text = new SettingsText(activity);
            View page = activity.getWindow().getDecorView();
            awaitTagText(page, "message_log_space", text.get("message_log_space", text.megabytes(size)));
            assertEquals(View.VISIBLE, page.findViewWithTag("message_log_space_delete").getVisibility());

            page.findViewWithTag("message_log_space_delete").performClick();
            awaitToast(text.get("message_log_space_freed", text.megabytes(size)));
            assertFalse(MessageLogMedia.file(Settings.appContext, name).exists());
            assertFalse(MessageLogMedia.file(Settings.appContext, orphan).exists());
            assertEquals(0, MessageLogMedia.bytes(Settings.appContext));
            assertEquals("", MessageLog.entries().get(0).media);
            assertEquals("Sent a voice message", MessageLog.entries().get(0).text);
            awaitTagText(page, "message_log_space", text.get("message_log_space_none"));
            assertEquals(View.GONE, page.findViewWithTag("message_log_space_delete").getVisibility());
            TextView undo = page.findViewWithTag("undo");
            assertEquals(text.get("undo_action", text.format("message_log_space_delete")), undo.getText().toString());

            undo.performClick();
            awaitToast(text.get("message_log_space_restored"));
            MessageLog.Entry back = MessageLog.entries().get(0);
            assertEquals(name, back.media);
            assertEquals(MessageLogAttachment.AUDIO, back.mediaType);
            assertArrayEquals(clip, MessageLogMedia.open(Settings.appContext, name));
            assertFalse("a file no message pointed at stays gone", MessageLogMedia.file(Settings.appContext, orphan).exists());
            awaitTagText(page, "message_log_space", text.get("message_log_space", text.megabytes(MessageLogMedia.bytes(Settings.appContext))));
        }
    }

    private static void awaitTagText(View root, String tag, String expected) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 5000;
        TextView view;
        do {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            view = root.findViewWithTag(tag);
            if (view != null && view.getVisibility() == View.VISIBLE && expected.equals(view.getText().toString())) return;
            Thread.sleep(10);
        } while (System.currentTimeMillis() < deadline);
        fail("Expected " + tag + " to say " + expected + "; it says " + (view == null ? null : view.getText()));
    }

    private static void awaitTag(View root, String tag) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 5000;
        do {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            if (root.findViewWithTag(tag) != null) return;
            Thread.sleep(10);
        } while (System.currentTimeMillis() < deadline);
        fail("Missing view: " + tag);
    }

    @Test public void eachSaveButtonWritesWhatTheLogIsShowingToThePickedFile() throws Exception {
        long now = System.currentTimeMillis();
        MessageLog.write(Settings.appContext, List.of(
            new MessageLog.Entry(now - 2000, "t1", "keep this line", "Ana", "", "mid.1", false),
            new MessageLog.Entry(now - 1000, "t2", "not this one", "Ben", "", "mid.2", false)));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            SettingsText text = new SettingsText(activity);
            activity.getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "not this one");
            ((android.widget.EditText) root.findViewWithTag("message_log_search")).setText("keep");

            root.findViewWithTag("message_log_save_text").performClick();
            var request = Shadows.shadowOf(activity).getNextStartedActivityForResult();
            assertEquals(android.content.Intent.ACTION_CREATE_DOCUMENT, request.intent.getAction());
            assertEquals("text/plain", request.intent.getType());
            assertTrue(request.intent.getStringExtra(android.content.Intent.EXTRA_TITLE).endsWith(".txt"));
            android.net.Uri textFile = android.net.Uri.parse("content://test/log.txt");
            java.io.ByteArrayOutputStream textOut = new java.io.ByteArrayOutputStream();
            Shadows.shadowOf(activity.getContentResolver()).registerOutputStream(textFile, textOut);
            activity.onActivityResult(request.requestCode, android.app.Activity.RESULT_OK, new android.content.Intent().setData(textFile));
            awaitToast(text.get("message_log_saved", "1"));
            String saved = textOut.toString("UTF-8");
            assertTrue(saved, saved.contains("keep this line"));
            assertFalse(saved, saved.contains("not this one"));

            root.findViewWithTag("message_log_save_csv").performClick();
            request = Shadows.shadowOf(activity).getNextStartedActivityForResult();
            assertEquals("text/csv", request.intent.getType());
            assertTrue(request.intent.getStringExtra(android.content.Intent.EXTRA_TITLE).endsWith(".csv"));
            android.net.Uri csvFile = android.net.Uri.parse("content://test/log.csv");
            java.io.ByteArrayOutputStream csvOut = new java.io.ByteArrayOutputStream();
            Shadows.shadowOf(activity.getContentResolver()).registerOutputStream(csvFile, csvOut);
            ShadowToast.reset();
            activity.onActivityResult(request.requestCode, android.app.Activity.RESULT_OK, new android.content.Intent().setData(csvFile));
            awaitToast(text.get("message_log_saved", "1"));
            saved = csvOut.toString("UTF-8");
            assertTrue(saved, saved.contains("\"keep this line\""));
            assertFalse(saved, saved.contains("not this one"));

            // Backing out of the picker saves nothing and says nothing.
            root.findViewWithTag("message_log_save_text").performClick();
            request = Shadows.shadowOf(activity).getNextStartedActivityForResult();
            ShadowToast.reset();
            activity.onActivityResult(request.requestCode, android.app.Activity.RESULT_CANCELED, null);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertEquals(0, ShadowToast.shownToastCount());
        }
    }

    @Test public void theExpiryCopySwitchStartsOffAndSitsUnderTheLog() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            android.widget.Switch copy = screen.get().getWindow().getDecorView().findViewWithTag(MessageLog.SAVE_EXPIRING);
            // Android 9 has no way to reach Download/Messenger without a storage permission.
            if (Build.VERSION.SDK_INT < 29) {
                assertNull(copy);
                return;
            }
            assertFalse(copy.isChecked());
            copy.performClick();
            assertTrue(Settings.preferences.getBoolean(MessageLog.SAVE_EXPIRING, false));
            assertEquals(MessageLog.KEY, Settings.SUB_SWITCHES.get(MessageLog.SAVE_EXPIRING));
        }
    }

    @Test public void theChatsButtonSwitchStartsOffAndSitsUnderTheLog() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            android.widget.Switch button = screen.get().getWindow().getDecorView().findViewWithTag(MessageLogButton.KEY);
            assertNotNull(button);
            assertFalse(button.isChecked());
            button.performClick();
            assertTrue(Settings.preferences.getBoolean(MessageLogButton.KEY, false));
            assertEquals(MessageLog.KEY, Settings.SUB_SWITCHES.get(MessageLogButton.KEY));
        }
    }

    /** #172: the chat menu's Message log row opens the log on just that chat, with All chats to widen it. */
    @Test public void openingTheLogOnAChatShowsOnlyThatChat() throws Exception {
        long now = System.currentTimeMillis();
        MessageLog.write(Settings.appContext, List.of(
            new MessageLog.Entry(now - 1000, "t_ana", "lunch at noon"),
            new MessageLog.Entry(now, "t_ben", "running late")));
        Intent intent = HostScreens.intentFor(Settings.appContext, HostScreens.SETTINGS)
            .putExtra(MessageLogSheet.OPEN_EXTRA, true).putExtra(MessageLogSheet.THREAD_EXTRA, "t_ana");
        try (var screen = Robolectric.buildActivity(SettingsActivity.class, intent).setup()) {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            Dialog log = ShadowDialog.getLatestDialog();
            assertNotNull("the log opens by itself", log);
            View root = log.getWindow().getDecorView();
            awaitText(root, "lunch at noon");
            assertNotNull(root.findViewWithTag("message_log_all_chats"));
            assertNull("the other chat stays out", findText(root, "running late"));
            root.findViewWithTag("message_log_all_chats").performClick();
            awaitText(root, "running late");
        }
    }

    /** #248: the clock, the Menu tab row and a chat menu's row open the log alone, and Close goes back to Messenger. */
    @Test public void theLogOpenedOnItsOwnClosesBackToMessenger() throws Exception {
        MessageLog.write(Settings.appContext, List.of(new MessageLog.Entry(System.currentTimeMillis(), "t_ana", "lunch at noon")));
        Intent intent = HostScreens.intentFor(Settings.appContext, HostScreens.SETTINGS).putExtra(MessageLogSheet.OPEN_EXTRA, true);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class, intent).setup()) {
            SettingsActivity page = screen.get();
            View settings = ((ViewGroup) page.findViewById(android.R.id.content)).getChildAt(0);
            assertEquals("Settings doesn't show behind the log", View.INVISIBLE, settings.getVisibility());
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "lunch at noon");
            root.findViewWithTag("message_log_dialog_close").performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue("Close leaves settings too", page.isFinishing());
        }
    }

    @Test public void turningThePhoneWithTheLogOpenedOnItsOwnKeepsTheLog() throws Exception {
        MessageLog.write(Settings.appContext, List.of(new MessageLog.Entry(System.currentTimeMillis(), "t_ana", "lunch at noon")));
        Intent intent = HostScreens.intentFor(Settings.appContext, HostScreens.SETTINGS).putExtra(MessageLogSheet.OPEN_EXTRA, true);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class, intent).setup()) {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            awaitText(ShadowDialog.getLatestDialog().getWindow().getDecorView(), "lunch at noon");
            SettingsActivity before = screen.get();
            screen.recreate();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertFalse("A rotation isn't Close", before.isFinishing());
            assertFalse(screen.get().isFinishing());
            awaitText(ShadowDialog.getLatestDialog().getWindow().getDecorView(), "lunch at noon");
        }
    }

    @Test public void theLogOpenedFromSettingsClosesBackToSettings() throws Exception {
        MessageLog.write(Settings.appContext, List.of(new MessageLog.Entry(System.currentTimeMillis(), "t_ana", "lunch at noon")));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity page = screen.get();
            assertEquals(View.VISIBLE, ((ViewGroup) page.findViewById(android.R.id.content)).getChildAt(0).getVisibility());
            page.getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "lunch at noon");
            root.findViewWithTag("message_log_dialog_close").performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertFalse(page.isFinishing());
        }
    }

    @Test public void aSaveThatCantWriteSaysSo() throws Exception {
        MessageLog.write(Settings.appContext, List.of(new MessageLog.Entry(System.currentTimeMillis(), "t", "a line")));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            SettingsText text = new SettingsText(activity);
            activity.getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "a line");
            root.findViewWithTag("message_log_save_text").performClick();
            var request = Shadows.shadowOf(activity).getNextStartedActivityForResult();
            activity.onActivityResult(request.requestCode, android.app.Activity.RESULT_OK, new android.content.Intent().setData(android.net.Uri.parse("file:///sdcard/log.txt")));
            awaitToast(text.get("message_log_save_failed"));
            // The picker isn't stuck: the button opens it again.
            root.findViewWithTag("message_log_save_text").performClick();
            assertNotNull(Shadows.shadowOf(activity).getNextStartedActivityForResult());
        }
    }

    @Test public void aClearedLogNeverBuildsThePageItHadWaiting() throws Exception {
        int page = MessageLogSheet.MESSAGE_LOG_PAGE, count = 2 * page + 3;
        long now = System.currentTimeMillis();
        List<MessageLog.Entry> entries = new ArrayList<>();
        for (int i = 0; i < count; i++) entries.add(new MessageLog.Entry(now - (count - i) * 1000L, "t", "Message " + i));
        MessageLog.write(Settings.appContext, entries);
        // Clear is held while its key goes, which keeps the log on its loading line.
        MessageLog.Vault working = MessageLog.vault;
        CountDownLatch release = new CountDownLatch(1), finished = new CountDownLatch(1);
        MessageLog.vault = new MessageLog.Vault() {
            @Override public byte[] seal(byte[] plain) throws Exception { return working.seal(plain); }
            @Override public byte[] open(byte[] blob) throws Exception { return working.open(blob); }
            @Override public void forget() throws Exception {
                try {
                    if (!release.await(5, TimeUnit.SECONDS)) throw new AssertionError("Clear wasn't released");
                    working.forget();
                } finally { finished.countDown(); }
            }
        };
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "Message " + (count - 1));
            layout(root);
            // The second page waits to be asked for when Clear starts.
            root.findViewWithTag("message_log_dialog_clear").performClick();
            awaitText(root, new SettingsText(screen.get()).get("message_log_loading"));
            // The short loading line leaves the end in view, which is what asks for a waiting page.
            layout(root);
            root.getViewTreeObserver().dispatchOnGlobalLayout();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            for (int i = 0; i < count; i++) assertNull(findText(root, "Message " + i));
            release.countDown();
            assertTrue(finished.await(5, TimeUnit.SECONDS));
            awaitText(root, new SettingsText(screen.get()).get("message_log_empty"));
        } finally {
            release.countDown();
            finished.await(5, TimeUnit.SECONDS);
            MessageLog.vault = working;
        }
    }

    @Test public void aWindowTallerThanAPageFillsWithoutAScroll() throws Exception {
        int page = MessageLogSheet.MESSAGE_LOG_PAGE, count = 10 * page;
        long now = System.currentTimeMillis();
        List<MessageLog.Entry> entries = new ArrayList<>();
        for (int i = 0; i < count; i++) entries.add(new MessageLog.Entry(now - (count - i) * 1000L, "t", "Message " + i));
        MessageLog.write(Settings.appContext, entries);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "Message " + (count - 1));
            layout(root);
            ScrollView scroll = root.findViewWithTag("dialog_scroll");
            View content = scroll.getChildAt(0);
            LinearLayout list = root.findViewWithTag("message_log_results");
            assertEquals(page, list.getChildCount());
            // A window three first pages taller than the phone's, like a tablet's, shows the first page whole.
            int tall = 844 + 3 * content.getHeight();
            for (int pass = 0, before = -1; pass < 30 && list.getChildCount() != before; pass++) {
                before = list.getChildCount();
                layout(root, tall);
                root.getViewTreeObserver().dispatchOnGlobalLayout();
                Shadows.shadowOf(Looper.getMainLooper()).idle();
            }
            layout(root, tall);
            int built = list.getChildCount();
            assertTrue("Only " + built + " built", built > page);
            // It stops once the end is a screen away, well short of the whole log.
            assertTrue("Built " + built + " of " + count, built < count);
            assertTrue(content.getBottom() - (scroll.getScrollY() + scroll.getHeight()) >= scroll.getHeight());
        }
    }

    @Test public void aPageAskedForJustBeforeTheLogClosesIsNotBuilt() throws Exception {
        int page = MessageLogSheet.MESSAGE_LOG_PAGE, count = 2 * page + 3;
        long now = System.currentTimeMillis();
        List<MessageLog.Entry> entries = new ArrayList<>();
        for (int i = 0; i < count; i++) entries.add(new MessageLog.Entry(now - (count - i) * 1000L, "t", "Message " + i));
        MessageLog.write(Settings.appContext, entries);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View settings = screen.get().getWindow().getDecorView();
            settings.findViewWithTag("message_log_view").performClick();
            Dialog first = ShadowDialog.getLatestDialog();
            View root = first.getWindow().getDecorView();
            awaitText(root, "Message " + (count - 1));
            layout(root);
            ScrollView scroll = root.findViewWithTag("dialog_scroll");
            // The next page is asked for, then the log closes before it's built.
            scroll.scrollTo(0, scroll.getChildAt(0).getHeight());
            first.dismiss();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            LinearLayout closed = root.findViewWithTag("message_log_results");
            assertEquals(page, closed.getChildCount());
            settings.findViewWithTag("message_log_view").performClick();
            Dialog second = ShadowDialog.getLatestDialog();
            assertNotSame(first, second);
            View reopened = second.getWindow().getDecorView();
            awaitText(reopened, "Message " + (count - 1));
            layout(reopened);
            assertEquals(page, ((ViewGroup) reopened.findViewWithTag("message_log_results")).getChildCount());
        }
    }

    @Test public void longRepliesGrowAndTheSheetCanReachTheirLastLine() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = open(screen.get()).getWindow().getDecorView();
            EditText reply = root.findViewWithTag("auto_reply_reply");
            reply.setText("First line\nSecond line");
            layout(root);
            int shortHeight = reply.getHeight();
            reply.setText("A reply line\n".repeat(12) + "Last line");
            layout(root);
            assertEquals(13, reply.getLineCount());
            assertTrue(reply.getHeight() > shortHeight * 3);
            assertEquals(0, reply.getScrollY());
            ScrollView scroll = root.findViewWithTag("dialog_scroll");
            scroll.setSmoothScrollingEnabled(false);
            scroll.fullScroll(View.FOCUS_DOWN);
            assertTrue(scroll.getScrollY() > 0);
            android.graphics.Rect lastLine = new android.graphics.Rect(0, reply.getTotalPaddingTop() + reply.getLayout().getLineTop(12),
                reply.getWidth(), reply.getTotalPaddingTop() + reply.getLayout().getLineBottom(12));
            // View translates the supplied rectangle into ancestor coordinates while scrolling.
            reply.requestRectangleOnScreen(new android.graphics.Rect(lastLine), true);
            android.graphics.Rect visible = new android.graphics.Rect();
            assertTrue("The last reply line is visible", reply.getGlobalVisibleRect(visible));
            int[] position = new int[2];
            reply.getLocationOnScreen(position);
            assertTrue(position[1] + lastLine.bottom <= visible.bottom);
        }
    }

    @Test public void aClearFailureAfterRotationStaysVisibleAndCanBeRetried() throws Exception {
        CountDownLatch started = new CountDownLatch(1), release = new CountDownLatch(1), finished = new CountDownLatch(1);
        MessageLog.Vault working = MessageLog.vault;
        MessageLog.write(Settings.appContext, List.of(new MessageLog.Entry(System.currentTimeMillis(), "t", "A saved message")));
        MessageLog.vault = new MessageLog.Vault() {
            @Override public byte[] seal(byte[] plain) throws Exception { return working.seal(plain); }
            @Override public byte[] open(byte[] blob) throws Exception { return working.open(blob); }
            @Override public void forget() throws Exception {
                started.countDown();
                try {
                    if (!release.await(5, TimeUnit.SECONDS)) throw new AssertionError("Clear wasn't released");
                    throw new java.io.IOException("test key deletion failure");
                } finally { finished.countDown(); }
            }
        };
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            Dialog old = ShadowDialog.getLatestDialog();
            awaitText(old.getWindow().getDecorView(), "A saved message");
            old.getWindow().getDecorView().findViewWithTag("message_log_dialog_clear").performClick();
            assertTrue(started.await(5, TimeUnit.SECONDS));
            screen.recreate();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertFalse(old.isShowing());
            Dialog restored = ShadowDialog.getLatestDialog();
            assertTrue(restored.isShowing());
            assertFalse(restored.getWindow().getDecorView().findViewWithTag("message_log_dialog_clear").isEnabled());
            release.countDown();
            assertTrue(finished.await(5, TimeUnit.SECONDS));
            View root = restored.getWindow().getDecorView();
            awaitText(root, new SettingsText(screen.get()).get("message_log_clear_failed"));
            assertTrue(root.findViewWithTag("message_log_dialog_clear").isEnabled());
            MessageLog.vault = working;
            root.findViewWithTag("message_log_retry").performClick();
            awaitText(root, new SettingsText(screen.get()).get("message_log_empty"));
            assertFalse(root.findViewWithTag("message_log_dialog_clear").isEnabled());
        } finally {
            release.countDown();
            assertTrue(finished.await(5, TimeUnit.SECONDS));
            MessageLog.vault = working;
        }
    }

    /**
     * Before Android 13 the log stays out of Recents through FLAG_SECURE on the screen's window and its own, both set
     * before it loads and kept through a rotation. Closing it leaves a flag the screen already had. Android 13 and newer
     * hide it from Recents without the flag, so screenshots still work there.
     */
    @Test public void theLogStaysOutOfRecentsAndLeavesExistingSecureFlagsAlone() {
        int secure = android.view.WindowManager.LayoutParams.FLAG_SECURE;
        boolean legacy = Build.VERSION.SDK_INT < 33;
        for (boolean alreadySecure : new boolean[] {false, true}) {
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                android.view.Window window = screen.get().getWindow();
                if (alreadySecure) window.addFlags(secure);
                window.getDecorView().findViewWithTag("message_log_view").performClick();
                Dialog dialog = ShadowDialog.getLatestDialog();
                assertEquals(legacy || alreadySecure, (window.getAttributes().flags & secure) != 0);
                assertEquals(legacy, (dialog.getWindow().getAttributes().flags & secure) != 0);
                dialog.getWindow().getDecorView().findViewWithTag("message_log_dialog_close").performClick();
                // Dialog delivers its dismiss listener as a message, so the looper runs it before the flag is checked.
                Shadows.shadowOf(Looper.getMainLooper()).idle();
                assertFalse(dialog.isShowing());
                assertEquals(alreadySecure, (window.getAttributes().flags & secure) != 0);
            }
        }
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            screen.recreate();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            Dialog restored = ShadowDialog.getLatestDialog();
            assertTrue(restored.isShowing());
            android.view.Window window = screen.get().getWindow();
            assertEquals(legacy, (window.getAttributes().flags & secure) != 0);
            assertEquals(legacy, (restored.getWindow().getAttributes().flags & secure) != 0);
            restored.dismiss();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertEquals(0, window.getAttributes().flags & secure);
        }
    }

    @Test public void aSetAsideLogShowsANoticeAboveTheNewMessagesInsteadOfAFailure() throws Exception {
        java.io.File aside = new java.io.File(Settings.appContext.getFilesDir(), MessageLog.DAMAGED);
        java.nio.file.Files.write(new java.io.File(Settings.appContext.getFilesDir(), MessageLog.FILE).toPath(), new byte[] {1, 2, 3});
        assertTrue(MessageLog.loadResult().setAside);
        MessageLog.write(Settings.appContext, List.of(new MessageLog.Entry(System.currentTimeMillis(), "t", "A newer message")));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            screen.get().getWindow().getDecorView().findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            SettingsText text = new SettingsText(screen.get());
            awaitText(root, text.get("message_log_set_aside"));
            awaitText(root, "A newer message");
            assertNull(findText(root, text.get("message_log_load_failed")));
            assertTrue(root.findViewWithTag("message_log_dialog_clear").isEnabled());
            assertTrue("the retention line keeps a gap under the notice", topMargin(findText(root, text.get("message_log_retention"))) > 0);
            root.findViewWithTag("message_log_set_aside_remove").performClick();
            awaitGone(root, "message_log_set_aside_remove");
            awaitText(root, "A newer message");
            assertNull(root.findViewWithTag("message_log_set_aside_remove"));
            assertEquals(0, topMargin(findText(root, text.get("message_log_retention"))));
            assertFalse(aside.exists());
        }
    }

    /** Clear empties the file at once and keeps a copy in memory, which Undo writes back under anything logged since. */
    @Test public void undoPutsBackWhatClearTookUnderAnythingLoggedSince() throws Exception {
        long now = System.currentTimeMillis();
        MessageLog.write(Settings.appContext, List.of(new MessageLog.Entry(now - 2000, "t", "Older message"),
            new MessageLog.Entry(now - 1000, "t", "Newer message")));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View settings = screen.get().getWindow().getDecorView();
            SettingsText text = new SettingsText(screen.get());
            settings.findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "Newer message");
            root.findViewWithTag("message_log_dialog_clear").performClick();
            awaitText(root, text.get("message_log_empty"));
            assertTrue(MessageLog.entries().isEmpty());
            Button offer = settings.findViewWithTag("undo");
            assertEquals(View.VISIBLE, offer.getVisibility());
            assertEquals("Undo Clear log", offer.getText().toString());
            MessageLog.write(Settings.appContext, List.of(new MessageLog.Entry(now, "t", "After the clear")));
            root.findViewWithTag("message_log_undo").performClick();
            assertEquals(View.GONE, offer.getVisibility());
            awaitText(root, "Older message");
            List<String> back = new ArrayList<>();
            for (MessageLog.Entry entry : MessageLog.entries()) back.add(entry.text);
            assertEquals(List.of("After the clear", "Newer message", "Older message"), back);
            assertEquals(text.get("message_log_restored"), org.robolectric.shadows.ShadowToast.getTextOfLatestToast());
            assertNull(root.findViewWithTag("message_log_undo"));
        }
    }

    @Test public void aClearIsFinalOnceUndoRunsOutOrSettingsClose() throws Exception {
        for (boolean close : new boolean[] {false, true}) {
            MessageLog.write(Settings.appContext, List.of(new MessageLog.Entry(System.currentTimeMillis(), "t", "A saved message")));
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                View settings = screen.get().getWindow().getDecorView();
                settings.findViewWithTag("message_log_view").performClick();
                Dialog log = ShadowDialog.getLatestDialog();
                View root = log.getWindow().getDecorView();
                awaitText(root, "A saved message");
                root.findViewWithTag("message_log_dialog_clear").performClick();
                awaitText(root, new SettingsText(screen.get()).get("message_log_empty"));
                assertNotNull(root.findViewWithTag("message_log_undo"));
                if (close) {
                    log.dismiss();
                    screen.pause().stop();
                    screen.start().resume();
                } else {
                    // With the sheet up, a frame moves Robolectric's clock about 16 ms past an idleFor, so this stays a second inside.
                    Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(SettingsActivity.UNDO_MILLIS - 1000));
                    assertNotNull(root.findViewWithTag("message_log_undo"));
                    assertEquals(View.VISIBLE, settings.findViewWithTag("undo").getVisibility());
                    Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(1000));
                    awaitGone(root, "message_log_undo");
                }
                assertEquals(View.GONE, settings.findViewWithTag("undo").getVisibility());
                // A hidden button still takes performClick, so this shows the copy is gone, not just the button.
                settings.findViewWithTag("undo").performClick();
                for (int wait = 0; wait < 30; wait++) {
                    Shadows.shadowOf(Looper.getMainLooper()).idle();
                    Thread.sleep(10);
                }
                assertTrue(MessageLog.entries().isEmpty());
            }
        }
    }

    /** Settings that stop while a Clear runs make it final, even when they're back before it ends. */
    @Test public void aClearStillRunningWhenSettingsStopOffersNoUndo() throws Exception {
        MessageLog.Vault working = MessageLog.vault;
        MessageLog.write(Settings.appContext, List.of(new MessageLog.Entry(System.currentTimeMillis(), "t", "A saved message")));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View settings = screen.get().getWindow().getDecorView();
            settings.findViewWithTag("message_log_view").performClick();
            View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            awaitText(root, "A saved message");
            CountDownLatch release = new CountDownLatch(1);
            // Holds the log's worker, so the clear is still running across the stop and start.
            MessageLog.vault = new MessageLog.Vault() {
                @Override public byte[] seal(byte[] plain) throws Exception { return working.seal(plain); }
                @Override public byte[] open(byte[] blob) throws Exception {
                    release.await(5, TimeUnit.SECONDS);
                    return working.open(blob);
                }
                @Override public void forget() throws Exception { working.forget(); }
            };
            try {
                root.findViewWithTag("message_log_dialog_clear").performClick();
                screen.pause().stop();
                screen.start().resume();
                release.countDown();
                awaitText(root, new SettingsText(screen.get()).get("message_log_empty"));
            } finally {
                release.countDown();
                MessageLog.vault = working;
            }
            assertTrue(MessageLog.entries().isEmpty());
            assertEquals(View.GONE, settings.findViewWithTag("undo").getVisibility());
            assertNull(root.findViewWithTag("message_log_undo"));
        }
    }

    private static void awaitGone(View root, String tag) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
        do {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            if (root.findViewWithTag(tag) == null) return;
            Thread.sleep(10);
        } while (System.nanoTime() < deadline);
        throw new AssertionError("View didn't go away: " + tag);
    }

    private static void layout(View root) { layout(root, 844); }

    private static void layout(View root, int height) {
        for (int pass = 0; pass < 2; pass++) {
            root.measure(View.MeasureSpec.makeMeasureSpec(390, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 390, height);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
    }

    private static TextView awaitText(View root, String value) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
        do {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            TextView match = findText(root, value);
            if (match != null) return match;
            Thread.sleep(10);
        } while (System.nanoTime() < deadline);
        throw new AssertionError("Text didn't appear: " + value);
    }

    private static int topMargin(View view) {
        return ((ViewGroup.MarginLayoutParams) view.getLayoutParams()).topMargin;
    }

    private static TextView findText(View root, String value) {
        if (root instanceof TextView && value.contentEquals(((TextView) root).getText())) return (TextView) root;
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView match = findText(group.getChildAt(i), value);
                if (match != null) return match;
            }
        }
        return null;
    }
}
