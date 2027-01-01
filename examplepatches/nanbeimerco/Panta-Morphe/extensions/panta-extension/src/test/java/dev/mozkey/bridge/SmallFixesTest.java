package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.RectF;
import android.inputmethodservice.InputMethodService;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.CompletionInfo;
import android.view.inputmethod.CorrectionInfo;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputContentInfo;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/** The small fixes of v1.7.4: the word fields, private fields, glide pages, settings, tutorial. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w400dp-h800dp-xhdpi")
public class SmallFixesTest {
    /** The app's editor: what reaches it is written down. */
    private static final class Editor extends BaseInputConnection {
        final List<String> got = new ArrayList<>();

        Editor(View v) {
            super(v, true);
        }

        @Override public boolean performContextMenuAction(int id) {
            return got.add("menu " + id);
        }

        @Override public boolean deleteSurroundingTextInCodePoints(int b, int a) {
            return got.add("delete");
        }

        @Override public boolean deleteSurroundingText(int b, int a) {
            return got.add("delete");
        }

        @Override public boolean commitCorrection(CorrectionInfo i) {
            return got.add("correction");
        }

        @Override public boolean commitCompletion(CompletionInfo i) {
            return got.add("completion");
        }

        @Override public boolean commitContent(InputContentInfo i, int f, Bundle b) {
            return got.add("picture");
        }

        @Override public boolean replaceText(int s, int e, CharSequence t, int c,
                android.view.inputmethod.TextAttribute a) {
            return got.add("replace");
        }

        @Override public ExtractedText getExtractedText(ExtractedTextRequest r, int f) {
            got.add("extract");
            return new ExtractedText();
        }

        @Override public boolean sendKeyEvent(KeyEvent e) {
            return got.add("key " + e.getKeyCode());
        }
    }

    public static class Ime extends InputMethodService {
        EditorInfo info = new EditorInfo();

        @Override public EditorInfo getCurrentInputEditorInfo() {
            return info;
        }
    }

    private Ime ime;
    private Context ctx;

    @Before public void setUp() throws Exception {
        ctx = RuntimeEnvironment.getApplication();
        ime = Robolectric.buildService(Ime.class).get();
        ime.info.packageName = "an.app";
        ime.info.inputType = EditorInfo.TYPE_CLASS_TEXT;
        field(SegmentStrip.class, "service").set(null, ime);
    }

    @After public void tearDown() throws Exception {
        put("capturing", false);
        put("fromSegment", false);
        put("state", WordOffer.NONE);
        put("selected", false);
        put("composing", "");
        put("composingText", "");
        field(SegmentStrip.class, "service").set(null, null);
        field(SegmentStrip.class, "tempAscii").setBoolean(null, false);
        field(WordStore.class, "words").set(null, null);
        Tutorial.set(ctx, null);
        MeltypeBridge.setPrivateField(false);
        MeltypeBridge.updateEditorContext("", "", false);
        Settings.prefs(ctx).edit().clear().commit();
        MeltypeBridge.refreshSettings(ctx);
    }

    private static Field field(Class<?> c, String name) throws Exception {
        Field f = c.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    private static Object call(Class<?> c, Object on, String name) throws Exception {
        Method m = c.getDeclaredMethod(name);
        m.setAccessible(true);
        return m.invoke(on);
    }

    private static void put(String name, Object v) throws Exception {
        field(WordOffer.class, name).set(null, v);
    }

    /** The fields open on [word] and [reading], the cursor at the end of field [f]. */
    private static void open(String word, String reading, int f) throws Exception {
        String[] typed = (String[]) field(WordOffer.class, "typed").get(null);
        int[] at = (int[]) field(WordOffer.class, "at").get(null);
        typed[0] = word;
        typed[1] = reading;
        at[0] = word.length();
        at[1] = reading.length();
        put("field", f);
        put("state", WordOffer.EDIT);
        put("composing", "");
        put("composingText", "");
        put("draining", false);
        put("selected", false);
        put("fromSegment", true);
        put("capturing", true);
    }

    private static String typed(int f) throws Exception {
        String s = ((String[]) field(WordOffer.class, "typed").get(null))[f];
        int at = ((int[]) field(WordOffer.class, "at").get(null))[f];
        return s.substring(0, at) + "|" + s.substring(at);
    }

    // ---- B12, B13

    @Test public void anNAtTheEnd() {
        String[][] all = {{"", "らーめn", "らーめん"}, {"", "ラーメn", "ラーメん"}, {"", "こーn", "こーん"}, {"", "n", "ん"},
            {"", "漢n", "漢ん"}, {"", "Python", "Python"}, {"", "Pantan", "Pantan"}, {"", "3n", "3n"}, {"C#", "n", "C#n"},
            {"Pytho", "n", "Python"}, {"らーめ", "n", "らーめん"}, {"", "らーめ", "らーめ"}, {"", "", ""}};
        for (String[] a : all) {
            String kept = WordMaker.settled(a[0], a[1]);
            assertEquals(a[2], a[0].isEmpty() || !a[1].equals("n") ? kept : a[0] + kept);
        }
        assertEquals("ん", WordMaker.settled("こ", "n"));
        assertEquals("こん", WordMaker.settled("", "こn"));
        assertEquals("こk", WordMaker.settled("", "こk"));
    }

    @Test public void aReadingInLetters() throws Exception {
        String[][] all = {{"Obsidian", "obsidian"}, {"obsidian", "obsidian"}, {"win11", "win11"},
            {"こn", "こん"}, {"n", "ん"}, {"ラーメn", "らーめん"}, {"らーめん", "らーめん"}};
        for (String[] a : all) {
            assertEquals(a[1], WordMaker.reading(a[0]));
            assertTrue(a[0], WordMaker.isReading(a[1]));
        }
        for (String bad : new String[] {"", "きょうa", "おbしぢあん", "3d", "a b", "漢字", "c++"}) {
            assertFalse(bad, WordMaker.isReading(WordMaker.reading(bad)));
        }
        assertEquals("Obsidian", WordMaker.pasted(" Obsidian ", true, 40));
        assertEquals("こもれび", WordMaker.pasted("木洩日(こもれび)", true, 40));

        // Typed with Shift, or in English: the n at the end stays, with Enter and with ✓.
        open("Obsidian", "", WordOffer.READING);
        WordOffer.captureComposing("Obsidian");
        WordOffer.captureCommit("Obsidian", false, false);
        assertEquals("Obsidian|", typed(WordOffer.READING));
        open("Obsidian", "", WordOffer.READING);
        WordOffer.captureComposing("Obsidian");
        WordOffer.tapField(WordOffer.WORD, 0);
        assertEquals("Obsidian|", typed(WordOffer.READING));
        open("Windows 11", "", WordOffer.READING);
        WordOffer.captureCommit("win", false, false);
        WordOffer.captureCommit("11", false, false);
        WordOffer.captureCommit("、", false, false);
        assertEquals("win11|", typed(WordOffer.READING));
    }

    /** Registered with letters: the letters are English, whatever they would read as. */
    @Test public void lettersRegisteredAreEnglish() throws Exception {
        dev.mozkey.bridge.meltype.CompositionDetector d;
        try (java.io.InputStream in = new java.io.FileInputStream("../../patches/src/main/resources/panta/meltype/meltype_dict.zip")) {
            d = new dev.mozkey.bridge.meltype.CompositionDetector(
                dev.mozkey.bridge.meltype.DictionaryLoader.fromZipStream(in));
        }
        assertEquals("ja", language(d, "panta"));
        d.words.updateUserDictionary(java.util.Arrays.asList("masa"), java.util.Arrays.asList("panta", "obsidian"));
        assertEquals("en", language(d, "panta"));
        assertEquals("en", language(d, "Panta"));
        assertEquals("en", language(d, "obsidian"));
        assertEquals("ja en", language(d, "kyouhaobsidian"));
        assertEquals("en ja", language(d, "obsidianwotukau"));
        assertEquals("ja", language(d, "pant"));
        assertEquals("ja", language(d, "pantagurafu"));
        assertEquals("ja", language(d, "masa"));  // Gboard's own shortcuts stay kana
        d.words.updateUserDictionary(java.util.Collections.emptyList(), java.util.Collections.emptyList());
        assertEquals("ja", language(d, "panta"));
    }

    private static String language(dev.mozkey.bridge.meltype.CompositionDetector d, String raw) {
        StringBuilder b = new StringBuilder();
        for (dev.mozkey.bridge.meltype.ReadingLattice.CompositionSegment s : d.segmentForBridge(
                new dev.mozkey.bridge.meltype.LanguageMemory.View(
                    new dev.mozkey.bridge.meltype.LanguageMemory(null), null), raw, false, null, null,
                false, false, false, true)) {
            b.append(b.length() == 0 ? "" : " ").append(s.isEnglish ? "en" : "ja");
        }
        return b.toString();
    }

    @Test public void theFieldsKeepTheN() throws Exception {
        open("", "ぱいそん", WordOffer.WORD);
        WordOffer.captureComposing("Python");
        WordOffer.captureCommit("Python", true, false);
        assertEquals("Python|", typed(WordOffer.WORD));

        open("", "らーめん", WordOffer.WORD);
        WordOffer.captureComposing("らーめn");
        WordOffer.captureCommit("らーめn", true, false);
        assertEquals("らーめん|", typed(WordOffer.WORD));

        // こ|もれび, n and Enter: a reading.
        open("木漏れ日", "こもれび", WordOffer.READING);
        ((int[]) field(WordOffer.class, "at").get(null))[1] = 1;
        WordOffer.captureComposing("n");
        WordOffer.captureCommit("n", true, false);
        assertEquals("こん|もれび", typed(WordOffer.READING));

        // To the other field with the n still waiting.
        open("木漏れ日", "こ", WordOffer.READING);
        WordOffer.captureComposing("n");
        WordOffer.tapField(WordOffer.WORD, 0);
        assertEquals("こん|", typed(WordOffer.READING));
        assertEquals("|木漏れ日", typed(WordOffer.WORD));
    }

    // ---- B15

    private void clip(String s) {
        ((ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("", s));
    }

    @Test public void theAppIsLeftAlone() throws Exception {
        Editor app = new Editor(new View(ctx));
        InputConnection ic = SoftCommit.wrap(app);
        open("木漏れ日", "こもれび", WordOffer.WORD);
        for (int id : new int[] {android.R.id.selectAll, android.R.id.cut, android.R.id.copy, android.R.id.undo}) {
            assertTrue(ic.performContextMenuAction(id));
        }
        assertEquals("木漏れ日|", typed(WordOffer.WORD));
        ic.commitCorrection(new CorrectionInfo(0, "a", "b"));
        ic.commitCompletion(new CompletionInfo(0, 0, "a"));
        ic.commitContent(new InputContentInfo(android.net.Uri.parse("content://a/b"),
            new android.content.ClipDescription("", new String[] {"image/png"})), 0, null);
        ic.replaceText(0, 2, "x", 1, null);
        assertNull(ic.getExtractedText(new ExtractedTextRequest(), 0));
        assertEquals("木漏れ日", ic.getSurroundingText(10, 10, 0).getText().toString());
        assertEquals("木漏れ日|", typed(WordOffer.WORD));
        ic.deleteSurroundingTextInCodePoints(1, 0);
        assertEquals("木漏れ|", typed(WordOffer.WORD));
        ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MOVE_HOME));
        assertEquals("|木漏れ", typed(WordOffer.WORD));
        ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MOVE_END));
        assertEquals("木漏れ|", typed(WordOffer.WORD));
        assertEquals("nothing reached the app", "[]", app.got.toString());

        put("capturing", false);
        ic.performContextMenuAction(android.R.id.cut);
        assertEquals("as ever without the fields", "[menu " + android.R.id.cut + "]", app.got.toString());
    }

    @Test public void pastedIntoTheFields() throws Exception {
        Editor app = new Editor(new View(ctx));
        InputConnection ic = SoftCommit.wrap(app);
        clip("  珈琲\n店 ");
        open("木漏れ日", "こもれび", WordOffer.WORD);
        ic.performContextMenuAction(android.R.id.paste);
        ShadowLooper.idleMainLooper();
        assertEquals("木漏れ日珈琲店|", typed(WordOffer.WORD));

        // In place of what is selected, behind what is being typed.
        open("木漏れ日", "こもれび", WordOffer.WORD);
        put("selected", true);
        ic.performContextMenuAction(android.R.id.pasteAsPlainText);
        ShadowLooper.idleMainLooper();
        assertEquals("珈琲店|", typed(WordOffer.WORD));
        open("", "こ", WordOffer.WORD);
        WordOffer.captureComposing("らーめn");
        ic.performContextMenuAction(android.R.id.paste);
        ShadowLooper.idleMainLooper(1, TimeUnit.SECONDS);
        assertEquals("らーめん珈琲店|", typed(WordOffer.WORD));

        // A reading takes kana only; no field more than it can hold.
        clip("コーヒー店 (coffee) てん");
        open("珈琲", "", WordOffer.READING);
        ic.performContextMenuAction(android.R.id.paste);
        ShadowLooper.idleMainLooper();
        assertEquals("こーひーてん|", typed(WordOffer.READING));
        clip(new String(new char[100]).replace("\0", "あ"));
        open("珈琲", "", WordOffer.WORD);
        ic.performContextMenuAction(android.R.id.paste);
        ShadowLooper.idleMainLooper();
        assertEquals(40, typed(WordOffer.WORD).length() - 1);
        app.got.remove("extract");  // where the app's cursor is: read, nothing changed
        assertEquals("[]", app.got.toString());
        assertEquals("👨", WordMaker.pasted("👨👨", false, 3));
    }

    // ---- A9

    @Test public void nothingLearnedInPrivate() {
        SharedPreferences p = Settings.prefs(ctx);
        p.edit().putBoolean(Settings.MELTYPE_AUTO_DETECT, true).commit();
        MeltypeBridge.refreshSettings(ctx);
        assertTrue(MeltypeBridge.mayLearn());

        ime.info.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        SoftCommit.wrap(new Editor(new View(ctx)));
        assertFalse("a private tab", MeltypeBridge.mayLearn());
        ime.info.imeOptions = 0;
        SoftCommit.wrap(new Editor(new View(ctx)));
        assertTrue(MeltypeBridge.mayLearn());

        for (int type : new int[] {EditorInfo.TYPE_CLASS_TEXT | EditorInfo.TYPE_TEXT_VARIATION_PASSWORD,
                EditorInfo.TYPE_CLASS_NUMBER | EditorInfo.TYPE_NUMBER_VARIATION_PASSWORD}) {
            ime.info.inputType = type;
            SoftCommit.wrap(new Editor(new View(ctx)));
            assertFalse("a password", MeltypeBridge.mayLearn());
        }
        ime.info.inputType = EditorInfo.TYPE_CLASS_NUMBER;
        SoftCommit.wrap(new Editor(new View(ctx)));
        assertTrue("a number is none", MeltypeBridge.mayLearn());

        for (String level : new String[] {"NO_HISTORY", "READ_ONLY"}) {
            p.edit().putString("history_learning_level", level).commit();
            MeltypeBridge.refreshSettings(ctx);
            assertFalse(level, MeltypeBridge.mayLearn());
        }
        p.edit().remove("history_learning_level").putBoolean(Settings.MELTYPE_AUTO_DETECT, false).commit();
        MeltypeBridge.refreshSettings(ctx);
        assertFalse("detection off", MeltypeBridge.mayLearn());
    }

    // ---- A10, A11

    @Test public void symbolsAreNoLetters() {
        String[] rows = {"qwertyuiop", "asdfghjkl", "zxcvbnm"};
        String[] symbols = {"1234567890", "@#$%&-+()", "*\"':;!?"};
        Map<Character, RectF> keys = new HashMap<>();
        Map<RectF, String> none = new IdentityHashMap<>(), letters = new IdentityHashMap<>(), other = new IdentityHashMap<>();
        for (int r = 0; r < 3; r++) {
            for (int i = 0; i < rows[r].length(); i++) {
                RectF k = new RectF(i * 10, r * 10, i * 10 + 10, r * 10 + 10);
                keys.put(rows[r].charAt(i), k);
                none.put(k, "");
                letters.put(k, i % 2 == 0 ? "大文字 " + rows[r].charAt(i) : "");
                other.put(k, "" + symbols[r].charAt(i));
            }
        }
        assertTrue("no names: by place, as before", Glide.mayBeLetters(keys, none));
        assertTrue(Glide.mayBeLetters(keys, letters));
        assertFalse("a page of symbols", Glide.mayBeLetters(keys, other));
    }

    private boolean romaji(char page) throws Exception {
        field(Glide.class, "pageKey").setChar(null, page);
        return (boolean) call(Glide.class, null, "romaji");
    }

    @Test public void whereAGlideIsJapanese() throws Exception {
        assertTrue("a key to English: the kana page", romaji('a'));
        assertFalse("a key to kana: the English page", romaji('k'));
        assertTrue("no such key, no engine yet", romaji((char) 0));
        field(SegmentStrip.class, "tempAscii").setBoolean(null, true);
        assertFalse("Shift-English", romaji('a'));
        field(SegmentStrip.class, "tempAscii").setBoolean(null, false);
        ime.info.inputType = EditorInfo.TYPE_CLASS_TEXT | EditorInfo.TYPE_TEXT_VARIATION_WEB_PASSWORD;
        assertFalse("a password", romaji('a'));
        ime.info.inputType = EditorInfo.TYPE_CLASS_TEXT;
        ime.info.packageName = ime.getPackageName();
        assertFalse("Gboard's own field", romaji('a'));
        ime.info.privateImeOptions = Tutorial.FIELD;
        assertTrue("the practice field", romaji('a'));
    }

    // ---- B20, C19

    private static String shown(SharedPreferences p, String key) {
        for (Settings.Section s : Settings.SECTIONS) {
            for (Settings.Item i : s.items) if (i.key.equals(key)) return Settings.get(p, i);
        }
        return null;
    }

    @Test public void theSettingsShowWhatIsDone() {
        SharedPreferences p = Settings.prefs(ctx);
        assertEquals("207", shown(p, "direct_commit_key"));
        assertEquals("false", shown(p, "use_realtime_conversion"));
        assertEquals("true", shown(p, "use_zenz_feedback_learning"));
        // Every parent known, and the ones that are on at first open their items.
        assertTrue(Settings.on(p, Settings.STRIP_HIDE_CANDIDATES));
        assertFalse(Settings.on(p, Settings.MELTYPE_AUTO_DETECT));
        p.edit().putBoolean(Settings.STRIP_HIDE_CANDIDATES, false).commit();
        assertFalse(Settings.on(p, Settings.STRIP_HIDE_CANDIDATES));
        assertEquals("nothing new is sent to the engine", "", Settings.engineText(ctx));
    }

    private static TextView text(View v, String s) {
        if (v instanceof TextView && s.contentEquals(((TextView) v).getText())) return (TextView) v;
        if (v instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) {
                TextView t = text(((ViewGroup) v).getChildAt(i), s);
                if (t != null) return t;
            }
        }
        return null;
    }

    private static int bottom(View v, View in) {
        int y = v.getHeight();
        for (View x = v; x != in; x = (View) x.getParent()) y += x.getTop() - ((View) x.getParent()).getScrollY();
        return y;
    }

    /** The height of the words' dialog with [n] words, "閉じる" within it. */
    private int words(int n) throws Exception {
        for (int i = 0; i < n; i++) assertTrue(WordStore.add(ctx, "たんご", "単語" + i));
        SettingsActivity a = Robolectric.buildActivity(SettingsActivity.class).setup().get();
        call(SettingsActivity.class, a, "showWordsDialog");
        ShadowLooper.idleMainLooper(1, TimeUnit.SECONDS);
        Dialog d = org.robolectric.shadows.ShadowDialog.getLatestDialog();
        View content = ((ViewGroup) d.findViewById(android.R.id.content)).getChildAt(0);
        int most = 1400;
        content.measure(View.MeasureSpec.makeMeasureSpec(700, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(most, View.MeasureSpec.AT_MOST));
        content.layout(0, 0, content.getMeasuredWidth(), content.getMeasuredHeight());
        TextView close = text(content, "閉じる");
        assertNotNull(close);
        assertTrue("height " + close.getHeight(), close.getHeight() >= 80);
        int b = bottom(close, content);
        assertTrue(b + " in " + content.getHeight(), b <= content.getHeight() && content.getHeight() <= most);
        d.dismiss();
        return content.getHeight();
    }

    @Test public void closeStaysOnTheScreen() throws Exception {
        int few = words(2);
        assertTrue("no taller than its words: " + few, few < 700);
        assertEquals(1400, words(60));
    }

    // ---- B16, C10

    private static void idle(int ms) {
        ShadowLooper.idleMainLooper(ms, TimeUnit.MILLISECONDS);
    }

    @Test public void thePracticeWordIsAskedAboutInTheList() throws Exception {
        TutorialActivity a = Robolectric.buildActivity(TutorialActivity.class).setup().get();
        a.show(TutorialActivity.HUB);
        idle(500);
        View root = a.findViewById(android.R.id.content);
        assertNull(text(root, "消す"));
        assertTrue(WordStore.add(ctx, TutorialLesson.WORD_READING, TutorialLesson.WORD_VALUE));
        TutorialActivity.prefs(ctx).edit()
            .putString("practice", TutorialLesson.WORD_READING + "\t" + TutorialLesson.WORD_VALUE).commit();
        a.show(TutorialActivity.HUB);
        idle(500);
        TextView drop = text(root, "消す");
        assertNotNull(drop);
        assertTrue(drop.performClick() || ((View) drop.getParent()).performClick());
        assertEquals(0, WordStore.list(ctx).size());
        a.show(TutorialActivity.HUB);
        idle(500);
        assertNull("asked once", text(root, "消す"));
        // Deleted in the settings meanwhile: nothing to ask.
        TutorialActivity.prefs(ctx).edit()
            .putString("practice", TutorialLesson.WORD_READING + "\t" + TutorialLesson.WORD_VALUE).commit();
        a.show(TutorialActivity.HUB);
        idle(500);
        assertNull(text(root, "消す"));
    }

    @SuppressWarnings("unchecked")
    private static List<String[]> sentence() throws Exception {
        return (List<String[]>) field(SegmentStrip.class, "segments").get(null);
    }

    @Test public void aTapInThePracticeFieldStartsTheLessonAgain() throws Exception {
        TutorialActivity a = Robolectric.buildActivity(TutorialActivity.class).setup().get();
        a.show(TutorialLesson.WORD);
        idle(300);
        Field ready = field(TutorialActivity.class, "ready"), run = field(TutorialActivity.class, "run"),
            step = field(TutorialActivity.class, "step");
        List<String[]> open = new ArrayList<>();
        open.add(new String[] {"木漏れ日", "こもれび", "0"});
        open.add(new String[] {"コーヒー", "こーひー", "0"});
        a.onStrip(open);
        assertEquals(0, step.getInt(a));
        open.clear();
        open.add(new String[] {"木漏れ日コーヒー", TutorialLesson.WORD_READING, "1"});
        a.onStrip(open);
        assertEquals(2, step.getInt(a));

        // "Back": the sentence is open again, and its step shown.
        a.onRegistering(true);
        assertEquals(3, step.getInt(a));
        a.onRegistering(false);
        sentence().addAll(open);
        a.onStrip(open);
        int now = run.getInt(a);
        idle(3000);
        assertEquals(2, step.getInt(a));
        assertEquals("the same lesson goes on", now, run.getInt(a));

        // A tap in the field: the sentence is gone.
        a.onRegistering(true);
        sentence().clear();
        a.onRegistering(false);
        idle(800);
        assertFalse(ready.getBoolean(a));
        idle(1300);
        assertTrue("begun again", run.getInt(a) > now);
    }
}
