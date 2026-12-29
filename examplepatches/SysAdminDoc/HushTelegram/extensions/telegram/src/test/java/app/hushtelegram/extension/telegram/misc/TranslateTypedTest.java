/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.Menu;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.PopupWindow;
import android.widget.TextView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsEntry;
import app.hushtelegram.extension.telegram.settings.SettingsLockForTests;

/** What's typed goes to the outside service from the box's text menu, and comes back only by Use this. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class TranslateTypedTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final long SECRET = 0x4000000000000000L | 5;

    /** Bold over part of the text, under the name of Telegram's own, which is how a kind is told. */
    private static final class TL_messageEntityBold {
        final int offset;
        final int length;

        TL_messageEntityBold(int offset, int length) {
            this.offset = offset;
            this.length = length;
        }
    }

    private static final class TL_messageEntityMention {
        final int offset;
        final int length;

        TL_messageEntityMention(int offset, int length) {
            this.offset = offset;
            this.length = length;
        }
    }

    private final MessageBox.Holders stockHolders = MessageBox.holders;
    private final TranslateTyped.Host stockHost = TranslateTyped.host;
    private final TranslateMarkup.Entities stockFormatting = TranslateTyped.formatting;
    private final java.util.concurrent.Executor stockWorker = TranslateTyped.worker;
    private final OutsideTranslate.Fetcher stockFetcher = OutsideTranslate.fetcher;

    private final SettingsEntry.OpenWhenResumed watcher = new SettingsEntry.OpenWhenResumed();
    private final List<Runnable> waiting = new ArrayList<>();
    private final List<String> sent = new ArrayList<>();
    private final List<Object> entities = new ArrayList<>();
    private ActivityController<Activity> screen;
    private EditText box;
    private int kind = MessageBox.MESSAGE;
    private Object place = "chat 1";
    private long dialog = 42;
    private long user = 100;
    private String answer = "hallo";
    private Exception refusal;

    @Before public void setUp() {
        PauseForTests.resume();
        HookStatus.clear();
        OutsideTranslate.resetForTests();
        PatchFamilyForTests.installed(PatchFamily.Capability.TRANSLATE_TYPED);
        Settings.OUTSIDE_TRANSLATE.save(true);
        Settings.TRANSLATE_TYPED.save(true);
        Settings.TRANSLATE_TYPED_TARGET.save("de");
        MessageBox.holders = new MessageBox.Holders() {
            @Override public int kindOf(Object parent) { return parent instanceof Bar ? kind : MessageBox.OTHER; }
            @Override public Object placeOf(Object bar) { return place; }
            @Override public long dialogOf(Object bar) { return dialog; }
            @Override public int accountOf(Object bar) { return 1; }
        };
        TranslateTyped.host = new TranslateTyped.Host() {
            @Override public long user(int account) { return account == 1 ? user : 0; }
            @Override public ArrayList<?> entities(int account, CharSequence[] text) { return new ArrayList<>(entities); }
            @Override public CharSequence styled(EditText box, CharSequence text, ArrayList<Object> entities) {
                SpannableStringBuilder styled = new SpannableStringBuilder(text);
                for (Object entity : entities) {
                    int from = TranslateTypedTest.formatting(entity)[0];
                    styled.setSpan(new StyleSpan(Typeface.BOLD), from, from + TranslateTypedTest.formatting(entity)[1], Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                return styled;
            }
        };
        TranslateTyped.formatting = new TranslateMarkup.Entities() {
            @Override public int offset(Object entity) { return TranslateTypedTest.formatting(entity)[0]; }
            @Override public int length(Object entity) { return TranslateTypedTest.formatting(entity)[1]; }
            @Override public Object copy(Object entity, int offset, int length) {
                return entity instanceof TL_messageEntityBold ? new TL_messageEntityBold(offset, length) : new TL_messageEntityMention(offset, length);
            }
            @Override public Object italic(int offset, int length) { throw new AssertionError("nothing is set in italics"); }
        };
        TranslateTyped.worker = waiting::add;
        OutsideTranslate.fetcher = (service, target, text) -> {
            sent.add(target + " " + text);
            if (refusal != null) throw refusal;
            return new GoogleTranslate.Result(answer, "en");
        };
        screen = Robolectric.buildActivity(Activity.class).setup();
        watcher.onActivityResumed(screen.get());
        box = new EditText(screen.get());
        Bar bar = new Bar(screen.get());
        bar.addView(box);
        screen.get().setContentView(bar);
        ShadowLooper.idleMainLooper();
        ShadowDialog.reset();
        ShadowToast.reset();
    }

    private static int[] formatting(Object entity) {
        return entity instanceof TL_messageEntityBold ? new int[] {((TL_messageEntityBold) entity).offset, ((TL_messageEntityBold) entity).length}
                : new int[] {((TL_messageEntityMention) entity).offset, ((TL_messageEntityMention) entity).length};
    }

    /** Stands in for the message bar the box sits in. */
    private static final class Bar extends FrameLayout {
        Bar(Activity context) {
            super(context);
        }
    }

    @After public void restore() {
        watcher.onActivityPaused(screen.get());
        screen.close();
        MessageBox.holders = stockHolders;
        TranslateTyped.host = stockHost;
        TranslateTyped.formatting = stockFormatting;
        TranslateTyped.worker = stockWorker;
        OutsideTranslate.fetcher = stockFetcher;
        PauseForTests.resume();
        SettingsLockForTests.forget();
        PatchFamilyForTests.resetCapabilities();
        Settings.OUTSIDE_TRANSLATE.resetToDefault();
        Settings.TRANSLATE_TYPED.resetToDefault();
        Settings.TRANSLATE_TYPED_TARGET.resetToDefault();
        OutsideTranslate.resetForTests();
        HookStatus.clear();
    }

    private Menu menu() {
        Menu menu = new PopupMenu(screen.get(), box).getMenu();
        TranslateTyped.addItems(box, menu, 4);
        return menu;
    }

    private void nothingOffered(String when) {
        assertEquals(when, 0, menu().size());
        assertTrue(when + ": an old item is still ours", TranslateTyped.clicked(box, TranslateTyped.ITEM));
        answerAll();
        assertNull(when, ShadowAlertDialog.getLatestDialog());
        assertEquals(when, new ArrayList<>(), sent);
    }

    private AlertDialog tap() {
        assertNotNull(menu().findItem(TranslateTyped.ITEM));
        assertTrue(TranslateTyped.clicked(box, TranslateTyped.ITEM));
        ShadowLooper.idleMainLooper();
        return (AlertDialog) ShadowAlertDialog.getLatestDialog();
    }

    private void answerAll() {
        while (!waiting.isEmpty()) waiting.remove(0).run();
        ShadowLooper.idleMainLooper();
    }

    private static TextView part(AlertDialog sheet, String name) {
        return sheet.getWindow().getDecorView().findViewWithTag("hushtelegram_typed_" + name);
    }

    private static boolean shown(AlertDialog sheet, String name) {
        return part(sheet, name).getVisibility() == View.VISIBLE;
    }

    private static String said() {
        return ShadowToast.getTextOfLatestToast();
    }

    @Test public void theAnswerIsShownFirstAndOnlyUseThisPutsItInTheBox() {
        box.setText("hello");
        assertEquals("Translate with Google", String.valueOf(menu().findItem(TranslateTyped.ITEM).getTitle()));
        AlertDialog sheet = tap();
        assertTrue(sheet.isShowing());
        assertTrue(shown(sheet, "status"));
        assertFalse("there's nothing to use yet", shown(sheet, "use"));
        answerAll();
        assertEquals(java.util.Collections.singletonList("de hello"), sent);
        assertEquals("hallo", part(sheet, "text").getText().toString());
        assertEquals("the box waits for the tap", "hello", box.getText().toString());
        assertTrue(shown(sheet, "use"));
        assertFalse(shown(sheet, "retry"));
        assertFalse("nothing to add", shown(sheet, "status"));

        part(sheet, "use").performClick();
        ShadowLooper.idleMainLooper();
        assertFalse(sheet.isShowing());
        assertEquals("hallo", box.getText().toString());
        assertEquals("the cursor goes after it", 5, box.getSelectionStart());
        assertNull("nothing else to say", said());
    }

    @Test public void closingTheSheetLeavesTheBoxAndAnAnswerThatComesLaterIsThrownAway() {
        box.setText("hello");
        AlertDialog sheet = tap();
        sheet.dismiss();
        ShadowLooper.idleMainLooper();
        answerAll();
        assertEquals("not even sent, since it wasn't out yet", new ArrayList<>(), sent);
        assertEquals("hello", box.getText().toString());
        assertNull(said());
    }

    @Test public void theFirstTextIsOneTapAwayUntilTheBoxChanges() {
        SpannableString typed = new SpannableString("hello you");
        typed.setSpan(new StyleSpan(Typeface.BOLD), 0, 5, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        box.setText(typed);
        AlertDialog sheet = tap();
        answerAll();
        part(sheet, "use").performClick();
        ShadowLooper.idleMainLooper();
        PopupWindow bar = Shadows.shadowOf(RuntimeEnvironment.getApplication()).getLatestPopupWindow();
        assertTrue(bar.isShowing());
        assertFalse("typing goes on under it", bar.isFocusable());
        TextView pill = (TextView) bar.getContentView();
        assertEquals("Put back my text", pill.getText().toString());
        assertEquals("hallo", box.getText().toString());
        pill.performClick();
        assertEquals("hello you", box.getText().toString());
        StyleSpan[] bold = box.getText().getSpans(0, 5, StyleSpan.class);
        assertEquals("formatting comes back with it", 1, bold.length);
        assertEquals(5, box.getText().getSpanEnd(bold[0]));
        assertFalse(bar.isShowing());
        assertNull("there's nothing left to put back", menu().findItem(TranslateTyped.PUT_BACK));

        // Without the bar, the text menu still has it. The first change to the text ends it.
        sheet = tap();
        answerAll();
        part(sheet, "use").performClick();
        ShadowLooper.idleMainLooper();
        assertNotNull(menu().findItem(TranslateTyped.PUT_BACK));
        assertTrue(TranslateTyped.clicked(box, TranslateTyped.PUT_BACK));
        assertEquals("hello you", box.getText().toString());
        sheet = tap();
        answerAll();
        part(sheet, "use").performClick();
        bar = Shadows.shadowOf(RuntimeEnvironment.getApplication()).getLatestPopupWindow();
        box.append("!");
        assertFalse(bar.isShowing());
        assertNull(menu().findItem(TranslateTyped.PUT_BACK));
        assertTrue(TranslateTyped.clicked(box, TranslateTyped.PUT_BACK));
        assertEquals("hallo!", box.getText().toString());
    }

    @Test public void textChangedWhileWaitingIsNeverWrittenOver() {
        box.setText("hello");
        AlertDialog sheet = tap();
        answerAll();
        box.setText("hello there");
        part(sheet, "use").performClick();
        ShadowLooper.idleMainLooper();
        assertEquals("hello there", box.getText().toString());
        assertEquals("Your text changed, so it stays as it is.", said());

        ShadowToast.reset();
        sheet = tap();
        answerAll();
        assertTrue(shown(sheet, "use"));
        place = "chat 2";
        part(sheet, "use").performClick();
        ShadowLooper.idleMainLooper();
        assertEquals("the same words in another chat aren't the ones that were translated", "hello there", box.getText().toString());
    }

    @Test public void aFailureLeavesTheTextAndOffersToTryAgain() {
        box.setText("hello");
        refusal = new IOException("offline");
        AlertDialog sheet = tap();
        answerAll();
        assertEquals("Translation isn't available right now", part(sheet, "status").getText().toString());
        assertTrue(shown(sheet, "retry"));
        assertFalse(shown(sheet, "use"));
        assertEquals("hello", box.getText().toString());

        refusal = new AiTranslate.KeyRefused(401);
        part(sheet, "retry").performClick();
        answerAll();
        assertEquals("Your AI service didn't accept the key", part(sheet, "status").getText().toString());

        refusal = null;
        part(sheet, "retry").performClick();
        answerAll();
        assertTrue(shown(sheet, "use"));
        assertEquals("hallo", part(sheet, "text").getText().toString());
        assertEquals(3, sent.size());
    }

    @Test public void pauseAnotherAccountAnotherServiceOrAnotherChatStopsARequestThatIsNotOutYet() {
        box.setText("hello");
        Runnable[] ends = {
                () -> PauseForTests.pause(HushTelegramPause.Reason.SWITCH),
                () -> user = 0,
                () -> user = 200,
                () -> Settings.TRANSLATE_TYPED.save(false),
                () -> OutsideTranslate.saveService("https://example.com/v1", "model", "key"),
        };
        for (int i = 0; i < ends.length; i++) {
            AlertDialog sheet = tap();
            ends[i].run();
            answerAll();
            assertEquals("way " + i, new ArrayList<>(), sent);
            assertFalse("way " + i, sheet.isShowing());
            assertEquals("way " + i, "Stopped. Your text is as you left it.", said());
            assertEquals("way " + i, "hello", box.getText().toString());
            ShadowToast.reset();
            // Each way is a tap of its own, long after Android hid the last one's toast. Nothing
            // hides a toast here, so the fifth would wait behind the first four.
            SettingsContextRule.forgetToasts();
            PauseForTests.resume();
            user = 100;
            Settings.TRANSLATE_TYPED.save(true);
        }
        assertEquals("the menu names the new one", "Translate with example.com", String.valueOf(menu().findItem(TranslateTyped.ITEM).getTitle()));

        // Text that's out can't be called back, but its answer isn't used.
        AlertDialog sheet = tap();
        OutsideTranslate.Fetcher answers = OutsideTranslate.fetcher;
        OutsideTranslate.fetcher = (service, target, text) -> {
            user = 200;
            return answers.fetch(service, target, text);
        };
        answerAll();
        assertEquals(1, sent.size());
        assertFalse(sheet.isShowing());
        assertEquals("hello", box.getText().toString());
        user = 100;
        OutsideTranslate.fetcher = answers;
        sheet = tap();
        place = "chat 2";
        answerAll();
        assertFalse("the box is another chat's now", sheet.isShowing());
    }

    @Test public void formattingFollowsItsWordsAndWhatIsLostIsSaid() {
        box.setText("hello @you");
        entities.add(new TL_messageEntityBold(0, 5));
        entities.add(new TL_messageEntityMention(6, 4));
        answer = "<b0>hallo</b0> <x1/>";
        AlertDialog sheet = tap();
        answerAll();
        assertEquals("the name stays on the phone", "de <b0>hello</b0> <x1/>", sent.get(0));
        assertEquals("hallo @you", part(sheet, "text").getText().toString());
        assertFalse(shown(sheet, "status"));
        part(sheet, "use").performClick();
        ShadowLooper.idleMainLooper();
        StyleSpan[] bold = box.getText().getSpans(0, 1, StyleSpan.class);
        assertEquals(1, bold.length);
        assertEquals(5, box.getText().getSpanEnd(bold[0]));

        box.setText("hello @you");
        answer = "hallo <x1/>";
        sheet = tap();
        answerAll();
        assertEquals("Some of your formatting didn't come through.", part(sheet, "status").getText().toString());
        assertTrue("it's still the person's choice", shown(sheet, "use"));
        sheet.dismiss();

        answer = "hallo du";
        sheet = tap();
        answerAll();
        assertEquals("The service changed words that have to stay as they are. Try again.", part(sheet, "status").getText().toString());
        assertFalse(shown(sheet, "use"));
        assertEquals("hello @you", box.getText().toString());
    }

    @Test public void theLanguageIsAskedForOnceAndChangedFromTheSheet() throws Exception {
        Settings.TRANSLATE_TYPED_TARGET.resetToDefault();
        box.setText("hello");
        AlertDialog list = tap();
        ListView choices = list.getWindow().getDecorView().findViewWithTag("hushtelegram_translate_target_list");
        assertFalse("Telegram's language isn't the other person's", String.valueOf(choices.getItemAtPosition(0)).equals("Telegram's language"));
        pick(list, "Deutsch");
        assertEquals("de", Settings.TRANSLATE_TYPED_TARGET.savedValue());
        assertEquals("messages keep their own", "", Settings.TRANSLATE_TARGET.savedValue());
        AlertDialog sheet = (AlertDialog) ShadowAlertDialog.getLatestDialog();
        assertNotSame(list, sheet);
        answerAll();
        assertEquals("de hello", sent.get(0));
        assertTrue(part(sheet, "language").getText().toString(), part(sheet, "language").getText().toString().contains("Deutsch"));

        part(sheet, "language").performClick();
        ShadowLooper.idleMainLooper();
        pick((AlertDialog) ShadowAlertDialog.getLatestDialog(), "Italiano");
        assertFalse("the old answer is gone", shown(sheet, "use"));
        answerAll();
        assertEquals("it hello", sent.get(1));
        assertTrue(shown(sheet, "use"));
        assertTrue(part(sheet, "language").getText().toString().contains("Italiano"));
    }

    private void pick(AlertDialog list, String name) throws Exception {
        EditText search = list.getWindow().getDecorView().findViewWithTag("hushtelegram_translate_target_search");
        ListView choices = list.getWindow().getDecorView().findViewWithTag("hushtelegram_translate_target_list");
        search.setText(name);
        choices.performItemClick(null, 0, 0);
        Utils.awaitBackgroundTasksForTests();
        ShadowLooper.idleMainLooper();
        assertFalse(list.isShowing());
    }

    @Test public void whileSettingsAreLockedNoLanguageIsSaved() throws Exception {
        box.setText("hello");
        AlertDialog sheet = tap();
        answerAll();
        assertTrue(SettingsLockForTests.lock());
        part(sheet, "language").performClick();
        ShadowLooper.idleMainLooper();
        assertEquals("no list over the sheet", sheet, ShadowAlertDialog.getLatestDialog());
        assertTrue(said(), said().startsWith("Settings are locked."));
        sheet.dismiss();

        SettingsLockForTests.forget();
        Settings.TRANSLATE_TYPED_TARGET.resetToDefault();
        assertTrue(SettingsLockForTests.lock());
        ShadowDialog.reset();
        ShadowToast.reset();
        assertNull("nor the first time", tap());
        assertTrue(said(), said().startsWith("Settings are locked."));
        assertEquals("", Settings.TRANSLATE_TYPED_TARGET.savedValue());
    }

    @Test public void onlyAChatsMessageBoxWithWordsInItHasTheItem() {
        nothingOffered("empty");
        box.setText("  \n ");
        nothingOffered("blank");
        box.setText("hello");
        dialog = SECRET;
        nothingOffered("a secret chat");
        dialog = -SECRET;
        assertEquals("a group's id has the same bit", 1, menu().size());
        dialog = 0;
        nothingOffered("no chat");
        dialog = 42;
        kind = MessageBox.CAPTION;
        nothingOffered("a caption");
        kind = MessageBox.OTHER;
        nothingOffered("a name");
        kind = MessageBox.MESSAGE;
        Settings.TRANSLATE_TYPED.resetToDefault();
        assertFalse("off until it's turned on", Settings.TRANSLATE_TYPED.get());
        nothingOffered("off");
        Settings.TRANSLATE_TYPED.save(true);
        Settings.OUTSIDE_TRANSLATE.save(false);
        nothingOffered("outside translation off");
        Settings.OUTSIDE_TRANSLATE.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        nothingOffered("paused");
        PauseForTests.resume();
        PatchFamilyForTests.installed();
        nothingOffered("a build without the stubs");
        PatchFamilyForTests.installed(PatchFamily.Capability.TRANSLATE_TYPED);
        assertEquals(1, menu().size());
        assertFalse("Android handles its own", TranslateTyped.clicked(box, android.R.id.paste));
    }

    @Test public void tooMuchTextOrTheSameTextBackIsSaid() {
        box.setText(new String(new char[TranslateTyped.MAX_TEXT + 1]).replace('\0', 'a'));
        assertNull(tap());
        assertEquals("That's too much text. Shorten it and try again.", said());
        box.setText("hallo");
        AlertDialog sheet = tap();
        answerAll();
        assertEquals("The translation is the same as your text.", part(sheet, "status").getText().toString());
        assertFalse(shown(sheet, "use"));
    }

    @Test public void nothingTypedIsInAReport() {
        box.setText("my secret plan");
        answer = "mein geheimer Plan";
        AlertDialog sheet = tap();
        answerAll();
        part(sheet, "use").performClick();
        ShadowLooper.idleMainLooper();
        refusal = new org.json.JSONException("Value my secret plan of type java.lang.String cannot be converted");
        box.setText("my secret plan");
        tap();
        answerAll();
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("typed text"));
        for (String word : new String[] {"secret", "plan", "geheim", "Plan"}) assertFalse(report, report.contains(word));
    }
}
