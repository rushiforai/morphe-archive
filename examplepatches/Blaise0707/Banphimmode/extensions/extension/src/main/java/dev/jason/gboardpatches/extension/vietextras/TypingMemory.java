package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.text.InputType;
import android.util.Log;
import android.view.inputmethod.EditorInfo;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Learns from what is written, once it is finished: when it is sent, or when the keyboard closes.
 * What was in the text field before does not count, and neither does what gets deleted again.
 * Everything stays in one file in Gboard's private storage, which Android keeps out of its backups.
 */
final class TypingMemory {
    /** How much of the text before the cursor is looked at. */
    static final int WINDOW = 400;
    private static final String FILE = "viet_extras_memory.txt";
    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    /** All changes happen here, one after the other, and the first one is loading the file. */
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(work -> {
        Thread thread = new Thread(work, "typing-memory");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        return thread;
    });
    private static final PhraseMemory MEMORY = new PhraseMemory();
    private static volatile TelexDecoder.Habits habits;
    private static boolean loading;
    /** Until then the main thread stays away, or it would have to wait for the file. */
    private static volatile boolean loaded;

    /** Null where nothing may be learned. */
    private static Context context;
    /** What was there before, or null if that is not known. */
    private static String base;
    /** The text as last seen, or null if not seen yet. */
    private static String last;

    private TypingMemory() {
    }

    static String status(Context context) {
        int[] size = MEMORY.size();
        TelexDecoder.Habits now = habits;
        return (ExtrasSettings.memory(context) ? "" : "off, ") + size[0] + " words, " + size[1]
                + " steps, " + (now == null ? 0 : now.ownWords()) + " own words, here "
                + (TypingMemory.context != null);
    }

    static int[] size() {
        return MEMORY.size();
    }

    /** How the text may go on, or null. */
    static PhraseMemory.Guess guess(String text, boolean complete) {
        return context == null || !loaded ? null : MEMORY.guess(text, complete);
    }

    /** As the user writes it, if this word is in no dictionary: "FINN", not "finn". */
    static String form(TelexDecoder decoder, String word) {
        return habits == null || decoder.contains(word) ? word : MEMORY.form(word);
    }

    static boolean isActive() {
        return context != null;
    }

    /** Null if there is nothing to go by. */
    static TelexDecoder.Habits habits(Context context) {
        return ExtrasSettings.memory(context) ? habits : null;
    }

    private static boolean mayLearn(Context context, EditorInfo info) {
        if (!ExtrasSettings.memory(context) || !KeyboardHost.isPlainText(info)
                || (info.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0) {
            return false;
        }
        int variation = info.inputType & InputType.TYPE_MASK_VARIATION;
        return variation != InputType.TYPE_TEXT_VARIATION_URI
                && variation != InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                && variation != InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS;
    }

    /** The keyboard comes up for a field, or the app has started the same one again. */
    static void started(InputMethodService service, boolean restarting) {
        if (!KeyboardHost.isUnlocked()) return;
        EditorInfo info = service.getCurrentInputEditorInfo();
        String before = initialText(info);
        // Chat apps do this after every message.
        if (restarting && context != null && !"".equals(before)) return;
        finish();
        context = mayLearn(service, info) ? service.getApplicationContext() : null;
        base = before;
        if (context != null) load(context);
    }

    private static String initialText(EditorInfo info) {
        if (info == null || Build.VERSION.SDK_INT < 30) return null;
        CharSequence before = info.getInitialTextBeforeCursor(WINDOW, 0);
        return before == null ? null : before.toString();
    }

    /** The cursor is at the very start, mostly because a message was sent. */
    static void cleared(int from) {
        if (context == null) return;
        // From the end in one step, or was it all deleted?
        if (last != null && from >= last.length() * 0.6f) learn();
        base = "";
        last = null;
    }

    /** What is before the cursor now, not more than {@link #WINDOW}. */
    static void seen(String text) {
        if (context == null) return;
        if (base == null) base = text;
        String before = last == null ? base : last;
        if (before.length() >= WINDOW && text.length() >= WINDOW) {
            // The beginning has moved out of sight.
            int gone = before.indexOf(text.substring(0, 40));
            if (gone > 0) {
                base = base.length() > gone ? base.substring(gone) : "";
                last = text;
                return;
            }
        }
        if (!isSameText(before, text)) {
            // The cursor went elsewhere, to something that was there already.
            learn();
            base = text;
        }
        last = text;
    }

    private static boolean isSameText(String before, String now) {
        return shared(before, now) >= 0.6f * Math.min(before.length(), now.length());
    }

    private static int shared(String a, String b) {
        int most = Math.min(a.length(), b.length());
        int i = 0;
        while (i < most && a.charAt(i) == b.charAt(i)) i++;
        return i;
    }

    private static void learn() {
        if (last == null || base == null) return;
        String text = last;
        int known = shared(base, text);
        last = null;
        if (known >= text.length()) return;
        int today = (int) (System.currentTimeMillis() / DAY_MS);
        WORKER.execute(() -> {
            MEMORY.learn(withoutUnfinished(text), known, today);
            renewHabits();
        });
    }

    /** The end may have been seen in the middle of a word. */
    private static String withoutUnfinished(String text) {
        int start = text.length();
        while (start > 0 && Character.isLetter(text.charAt(start - 1))) start--;
        if (start == text.length()) return text;
        TelexDecoder decoder = TelexLexicon.loaded();
        String end = ExtrasSettings.normalize(text.substring(start));
        return decoder != null && decoder.contains(end) || MEMORY.wordCounts(2).containsKey(end)
                ? text : text.substring(0, start);
    }

    private static void renewHabits() {
        TelexDecoder decoder = TelexLexicon.loaded();
        if (decoder != null) habits = decoder.new Habits(MEMORY);
    }

    /** The word list came later than the memory. */
    static void decoderReady() {
        WORKER.execute(TypingMemory::renewHabits);
    }

    private static void finish() {
        if (context != null) learn();
        base = null;
        last = null;
    }

    /** The keyboard closes. */
    static void stop() {
        finish();
        Context app = context;
        context = null;
        if (app != null) WORKER.execute(() -> save(app));
    }

    // The file

    private static File file(Context context) {
        return new File(context.getNoBackupFilesDir(), FILE);
    }

    private static void load(Context app) {
        if (loading) return;
        loading = true;
        WORKER.execute(() -> {
            try {
                read(app);
                renewHabits();
            } catch (IOException | RuntimeException e) {
                Log.w(KeyboardHost.TAG, "Memory not read", e);
            }
            loaded = true;
        });
    }

    private static void read(Context app) throws IOException {
        File file = file(app);
        if (!file.isFile()) return;
        MEMORY.load(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
    }

    private static void save(Context app) {
        String text = MEMORY.saveIfChanged();
        if (text != null) write(app, text);
    }

    private static void write(Context app, String text) {
        File temp = new File(file(app).getPath() + ".tmp");
        try {
            Files.write(temp.toPath(), text.getBytes(StandardCharsets.UTF_8));
            // In one step, so that there is always a whole file.
            if (!temp.renameTo(file(app))) throw new IOException("not renamed");
        } catch (IOException e) {
            Log.w(KeyboardHost.TAG, "Memory not saved", e);
        }
    }

    static void forgetAll(Context context) {
        Context app = context.getApplicationContext();
        base = null;
        last = null;
        WORKER.execute(() -> {
            MEMORY.clear();
            habits = null;
            MEMORY.saveIfChanged();
            file(app).delete();
        });
    }

    static void forget(PhraseMemory.Guess guess) {
        WORKER.execute(() -> {
            MEMORY.forget(guess);
            renewHabits();
        });
    }

    /** For a backup. Not on the main thread. */
    static String export(Context context) throws IOException {
        // The settings can be open before the keyboard has read it.
        if (!loaded) read(context);
        return MEMORY.save();
    }

    static void restore(Context context, String saved) throws IOException {
        export(context);
        MEMORY.load(saved);
        write(context, MEMORY.save());
        WORKER.execute(TypingMemory::renewHabits);
    }
}
