package dev.mozkey.bridge;

import android.content.Context;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;

/**
 * Runs Gboard's Japanese input on Mozkey.
 *
 * A Morphe bytecode patch calls {@link #bind()} at the start of Gboard's MozcJni loader.
 * Native libraries ({@code libmozkey.so} / {@code libzenz.so}) are loaded from the APK's
 * {@code nativeLibraryDir} (SELinux W^X compliant on Android 10-16), with fallback to APK assets.
 * Data files ({@code mozc.data} / {@code zenz.gguf}) are loaded from {@code noBackupFilesDir/mozkey/}
 * (downloaded or imported via SettingsActivity), falling back cleanly to Gboard's stock engine
 * when {@code mozc.data} has not yet been installed.
 */
public final class MozkeyBridge {
    private static final String TAG = "MozkeyBridge";
    private static final String MOZC_JNI = "com.google.android.apps.inputmethod.libs.mozc.session.MozcJni";
    private static volatile boolean bound;
    private static volatile boolean zenzReady;
    private static boolean simpleStarted;
    private static volatile boolean combined;

    private MozkeyBridge() {}

    public static boolean isBound() {
        return bound;
    }

    /** In the simple mode: whether mozc.data's words go among Gboard's candidates. */
    static boolean isCombined() {
        return combined;
    }

    public static boolean isZenzReady() {
        return zenzReady;
    }

    public static synchronized void bind() {
        if (bound) return;
        try {
            Context context = (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
            if (context == null) {
                Log.e(TAG, "no application context yet");
                return;
            }
            bindWithContext(context);
        } catch (Throwable t) {
            Log.e(TAG, "could not bind Mozkey engine; Gboard's own engine stays in use", t);
        }
    }

    static synchronized boolean tryBind(Context context) {
        if (bound) return true;
        if (context == null) return false;
        try {
            Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            bindWithContext(app);
            return bound;
        } catch (Throwable t) {
            Log.e(TAG, "tryBind failed", t);
            return false;
        }
    }

    private static void bindWithContext(Context context) throws Exception {
        if (InputMode.simple()) {
            if (simpleStarted) return;
            simpleStarted = true;
            startTrace(context);
            trace("simple input mode: Gboard's own engine");
            Settings.attach(context);  // the keyboard's own parts follow their settings
            bindCombined(context);
            return;
        }
        File dir = DataAssets.dataDir(context);
        File data = DataAssets.resolveMozcData(context);
        if (data == null || !data.isFile()) {
            Log.i(TAG, "mozc.data not installed yet; Gboard stock Japanese engine stays active");
            return;
        }
        loadMozkeyNativeLib(context, dir);
        File profile = new File(context.getFilesDir(), "mozkey_profile");
        if (!profile.isDirectory()) profile.mkdirs();
        linkGboardUserDictionary(context, profile);
        startTrace(context);
        Class<?> target = Class.forName(MOZC_JNI, false, MozkeyBridge.class.getClassLoader());
        bound = nativeBind(target, data.getAbsolutePath(), profile.getAbsolutePath());
        Log.i(TAG, "bound Mozkey engine: " + bound);
        if (bound) {
            bindHabit(context, profile);
            Settings.attach(context);
            MeltypeBridge.init(context);
            UserDictTracker.sync(context);
            try {
                nativeBindMeltype(MeltypeBridge.class);
            } catch (UnsatisfiedLinkError e) {
                Log.w(TAG, "nativeBindMeltype unavailable in libmozkey.so", e);
            }
            prepareZenz(context, dir);
            StockEngine.storeDefaults(context);
            StockEngine.startForCandidates(context);
            StockEngine.probeIfAsked(context);
        }
    }

    /**
     * Where the counts of the user's own slips are (Settings.TYPO_BEATS): a folder Android leaves
     * out of its backups.
     */
    static File habitFile(Context context) {
        return new File(new File(context.getNoBackupFilesDir(), "mozkey_habit"), "typo_habit.txt");
    }

    /** They were in the profile's folder before: moved from there. */
    static void moveHabit(File old, File now) {
        now.getParentFile().mkdirs();
        if (old.isFile() && !now.exists()) old.renameTo(now);
        old.delete();
        new File(old.getPath() + ".new").delete();
    }

    private static void bindHabit(Context context, File profile) {
        try {
            File now = habitFile(context);
            moveHabit(new File(profile, "typo_habit.txt"), now);
            nativeSetHabitDir(now.getParent());
            nativeSetNoHabit(noHabit);
        } catch (UnsatisfiedLinkError e) {
            Log.w(TAG, "nativeSetHabitDir unavailable in libmozkey.so", e);
        }
    }

    private static volatile boolean noHabit = true;

    /** In a password field or a private tab no slips are counted, nor when the field is not known. */
    static void setNoHabit(boolean on) {
        noHabit = on;
        if (!bound) return;
        try {
            nativeSetNoHabit(on);
        } catch (UnsatisfiedLinkError ignored) {
        }
    }

    private static native void nativeSetHabitDir(String dir);

    private static native void nativeSetNoHabit(boolean on);

    /** The combined dictionary; Gboard's engine alone when it is off or there is no mozc.data. */
    private static void bindCombined(Context context) throws Exception {
        if (!Settings.bool(context, Settings.COMBINED, true)) return;
        File data = DataAssets.resolveMozcData(context);
        if (data == null || !data.isFile()) return;
        loadMozkeyNativeLib(context, DataAssets.dataDir(context));
        File profile = new File(context.getFilesDir(), "mozkey_profile");
        if (!profile.isDirectory()) profile.mkdirs();
        Class<?> target = Class.forName(MOZC_JNI, false, MozkeyBridge.class.getClassLoader());
        combined = nativeBindCombined(target, StockEngine.class, data.getAbsolutePath(),
            new File(profile, "combined_picks.tsv").getAbsolutePath());
        trace("combined dictionary bound: " + combined);
    }

    private static void startTrace(Context context) {
        traceEnabled = "dev.mozkey.pixelboard".equals(context.getPackageName());
        if (traceEnabled) traceDir = context.getExternalFilesDir(null);
    }

    /**
     * Symlinks {@code mozkey_profile/user_dictionary.db} to Gboard's own
     * {@code <dataDir>/.mozc/user_dictionary.db} so Personal Dictionary edits saved by Gboard
     * (and followed by MozcJni RELOAD) reach Mozkey immediately without mixing other profile files.
     */
    private static void linkGboardUserDictionary(Context context, File profileDir) {
        try {
            String dataDir = context.getApplicationInfo().dataDir;
            if (dataDir == null || dataDir.isEmpty()) return;
            File mozcDir = new File(dataDir, ".mozc");
            if (!mozcDir.isDirectory()) mozcDir.mkdirs();
            File gboardDict = new File(mozcDir, "user_dictionary.db");
            File mozkeyDict = new File(profileDir, "user_dictionary.db");
            try {
                String existing = android.system.Os.readlink(mozkeyDict.getAbsolutePath());
                if (gboardDict.getAbsolutePath().equals(existing)) {
                    return;
                }
                mozkeyDict.delete();
            } catch (Throwable notSymlink) {
                if (mozkeyDict.exists()) {
                    if (!gboardDict.exists() && mozkeyDict.length() > 0) {
                        mozkeyDict.renameTo(gboardDict);
                    } else {
                        mozkeyDict.delete();
                    }
                }
            }
            android.system.Os.symlink(gboardDict.getAbsolutePath(), mozkeyDict.getAbsolutePath());
            Log.i(TAG, "linked user_dictionary.db -> " + gboardDict.getAbsolutePath());
        } catch (Throwable t) {
            Log.w(TAG, "could not link Gboard user_dictionary.db", t);
        }
    }

    private static void loadMozkeyNativeLib(Context context, File dir) throws Exception {
        try {
            System.loadLibrary("mozkey");
            return;
        } catch (UnsatisfiedLinkError first) {
            Log.w(TAG, "System.loadLibrary(\"mozkey\") failed, trying fallback", first);
        }
        String nativeDir = context.getApplicationInfo().nativeLibraryDir;
        if (nativeDir != null) {
            File direct = new File(nativeDir, "libmozkey.so");
            if (direct.isFile()) {
                System.load(direct.getAbsolutePath());
                return;
            }
        }
        File extracted = DataAssets.extractAsset(context, "mozkey/libmozkey.so", new File(dir, "libmozkey.so"));
        System.load(extracted.getAbsolutePath());
    }

    private static String resolveZenzLibPath(Context context, File dir) throws Exception {
        String nativeDir = context.getApplicationInfo().nativeLibraryDir;
        if (nativeDir != null) {
            File direct = new File(nativeDir, "libzenz.so");
            if (direct.isFile()) {
                return direct.getAbsolutePath();
            }
        }
        try {
            System.loadLibrary("zenz");
            return "libzenz.so";
        } catch (UnsatisfiedLinkError ignored) {
        }
        if (DataAssets.hasAsset(context, "mozkey/libzenz.so")) {
            File extracted = DataAssets.extractAsset(context, "mozkey/libzenz.so", new File(dir, "libzenz.so"));
            return extracted.getAbsolutePath();
        }
        return null;
    }

    /** After a model was installed, when none is in use. Not on the main thread. */
    static void loadZenz(Context app) {
        if (bound) setUpZenz(app, DataAssets.dataDir(app));
    }

    /**
     * Zenz (in-process llama.cpp) runs from files: the model is large, so it is initialized off the
     * main thread; the engine reports zenz unavailable until then.
     */
    private static void prepareZenz(Context context, File dir) {
        new Thread(() -> setUpZenz(context, dir), "mozkey-zenz-setup").start();
    }

    private static void setUpZenz(Context context, File dir) {
        try {
            File model = DataAssets.resolveZenzModel(context);
            if (model == null || !model.isFile()) {
                zenzReady = false;
                trace("zenz model not installed");
                return;
            }
            String libPath = resolveZenzLibPath(context, dir);
            if (libPath == null) {
                zenzReady = false;
                trace("libzenz.so not found");
                return;
            }
            nativeSetZenzRuntime(libPath, model.getAbsolutePath(), 4);
            zenzReady = true;
            trace("zenz runtime ready");
        } catch (Throwable t) {
            zenzReady = false;
            trace("zenz runtime unavailable: " + t);
        }
    }

    /** Settings for the engine: "config_field=value" lines (see {@link Settings}). */
    static void setSettings(String text) {
        if (bound) nativeSetSettings(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /** Whether Gboard's bar is hidden until a segment is selected, and whether registered words raise it. */
    static void rowState(boolean hidden, boolean wordsRaise) {
        if (bound) nativeRowState((hidden ? 1 : 0) | (wordsRaise ? 2 : 0));
    }

    /** The user's registered words: lines "reading TAB word TAB 1 for a shortcut". */
    static void rowWords(String text) {
        if (bound) nativeRowWords(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /** Delay (ms) of a command the engine wants run later, or -1; reads once. */
    static int takeCallbackDelay() {
        return bound ? nativeTakeCallbackDelay() : -1;
    }

    /** The next cursor move Gboard reports runs the engine's delayed command. */
    static void requestCallback(boolean on) {
        if (bound) nativeRequestCallback(on);
    }

    private static native void nativeSetSettings(byte[] text);

    private static native void nativeRowState(int state);

    private static native void nativeRowWords(byte[] text);

    private static native void nativeSetZenzRuntime(String libPath, String modelPath, int threads);

    private static native int nativeTakeCallbackDelay();

    private static native void nativeRequestCallback(boolean on);

    /** Package-private test hooks when native is not loaded; each read consumes once. */
    static boolean testEnterCommit;
    static int testCommitCursor = -1;

    /** True once after Enter committed a sentence (the engine turned that Enter into SUBMIT). */
    static boolean takeEnterCommit() {
        if (!bound) {
            boolean v = testEnterCommit;
            testEnterCommit = false;
            return v;
        }
        try {
            return nativeTakeEnterCommit();
        } catch (Throwable t) {
            return false;
        }
    }

    private static native boolean nativeTakeEnterCommit();

    /**
     * Once after the three layers committed the sentence at a punctuation mark: where the
     * editor's cursor goes in the committed text (UTF-16), or -1.
     */
    static int takeCommitCursor() {
        if (!bound) {
            int v = testCommitCursor;
            testCommitCursor = -1;
            return v;
        }
        try {
            return nativeTakeCommitCursor();
        } catch (Throwable t) {
            return -1;
        }
    }

    private static native int nativeTakeCommitCursor();

    /** True once after Space fixed a sentence (Settings.SPACE): the space is still to be typed. */
    static boolean takeSpaceCommit() {
        if (!bound) return false;
        try {
            return nativeTakeSpaceCommit();
        } catch (Throwable t) {
            return false;
        }
    }

    /** True once after a Meltype-handled sentence ended with an English segment. */
    static boolean takeMeltypeEnglishCommit() {
        if (!bound) return false;
        try {
            return nativeTakeMeltypeEnglishCommit();
        } catch (Throwable t) {
            return false;
        }
    }

    private static native boolean nativeTakeSpaceCommit();

    private static native boolean nativeTakeMeltypeEnglishCommit();

    private static native void nativeBindMeltype(Class<?> meltypeBridgeClass);

    /** The engine's input mode as Gboard last saw it (commands.proto CompositionMode; -1: unknown). */
    static int inputMode() {
        if (!bound) return -1;
        try {
            return nativeInputMode();
        } catch (Throwable t) {
            return -1;
        }
    }

    private static native int nativeInputMode();

    /** Package-private test override used only when the native engine is not bound. */
    static String testSegments = "";

    /** Current sentence: per segment "value TAB reading TAB focused". */
    static String segments() {
        return bound ? utf8(nativeSegments()) : testSegments;
    }

    /** Per segment "value TAB reading TAB gap TAB candidates(0x1f-separated)"; empty if not analyzable. */
    static String analyze() {
        return bound ? utf8(nativeAnalyze()) : "";
    }

    private static boolean completeMissing;

    /**
     * The completion for the sentence's end: "start TAB tail reading TAB key TAB value TAB
     * sentence reading", "" for none, "\u0018" when a key cancelled it. Worker thread.
     */
    static String complete() {
        if (!bound || completeMissing) return "";
        try {
            return utf8(nativeComplete());
        } catch (UnsatisfiedLinkError e) {  // a libmozkey.so from before completions
            completeMissing = true;
            return "";
        }
    }

    private static native byte[] nativeComplete();

    private static boolean completionListMissing;

    /**
     * On the next poke, Gboard's candidate bar lists these completions (lines "reading TAB
     * word"); false when this libmozkey.so cannot.
     */
    static boolean requestCompletionList(String spec) {
        if (!bound || completionListMissing) return false;
        try {
            nativeRequestCompletionList(spec == null ? null : spec.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return true;
        } catch (UnsatisfiedLinkError e) {
            completionListMissing = true;
            return false;
        }
    }

    /** The completion picked in Gboard's candidate bar (its index in the list), or -1. */
    static int takeCompletionPick() {
        if (!bound || completionListMissing) return -1;
        try {
            return nativeTakeCompletionPick();
        } catch (UnsatisfiedLinkError e) {
            completionListMissing = true;
            return -1;
        }
    }

    /** Whether Gboard's candidate bar is listing the completions. */
    static boolean completionListShown() {
        if (!bound || completionListMissing) return false;
        try {
            return nativeCompletionListShown();
        } catch (UnsatisfiedLinkError e) {
            completionListMissing = true;
            return false;
        }
    }

    private static volatile boolean insertMissing;

    /** A long-press insert sent as segments: 1 done, -1 refused (not at the end), 0 not yet. */
    static int takeInsertResult() {
        if (!bound || insertMissing) return -1;
        try {
            return nativeTakeInsertResult();
        } catch (UnsatisfiedLinkError e) {
            insertMissing = true;  // an older libmozkey.so: commit instead
            return -1;
        }
    }

    private static native int nativeTakeInsertResult();

    private static native void nativeRequestCompletionList(byte[] spec);

    private static native int nativeTakeCompletionPick();

    private static native boolean nativeCompletionListShown();

    /** Picks [value] for segment [index] in Gboard's session; returns the new segments or "". */
    static String select(int index, String value) {
        return bound ? utf8(nativeSelect(index, value.getBytes(java.nio.charset.StandardCharsets.UTF_8))) : "";
    }

    /**
     * Mozc's conversion cost of readings, each converted after [context] in a session of the
     * bridge's own: one line per reading (the context's own first), "total TAB segments TAB ...".
     */
    static String readingCosts(String context, java.util.List<String> readings) {
        if (!bound) return "";
        StringBuilder b = new StringBuilder(context == null ? "" : context);
        for (String r : readings) b.append('\n').append(r);
        return utf8(nativeReadingCosts(b.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    }

    private static String utf8(byte[] b) {
        return b == null ? "" : new String(b, java.nio.charset.StandardCharsets.UTF_8);
    }

    /** The next MOVE_CURSOR from Gboard focuses segment [index]. */
    static void requestFocus(int index) {
        if (bound) nativeRequestFocus(index);
    }

    /** The next MOVE_CURSOR from Gboard puts the cursor at the end of segment [index] (-1: none). */
    /** requestCursorEnd's index for "where the user tapped last" (mozcjni.cc kCursorTapped). */
    static final int CURSOR_TAPPED = (1 << 20) + 1;

    static void requestCursorEnd(int index) {
        if (bound) nativeRequestCursorEnd(index);
    }

    private static native void nativeRequestCursorEnd(int index);

    private static native void nativeRequestFocus(int index);

    private static final Object TRACE_LOCK = new Object();
    private static volatile boolean traceEnabled;
    private static File traceDir;

    /** A test build writing its trace (glide records go next to it: GlideLog). */
    static boolean tracing() {
        return traceEnabled && traceDir != null;
    }

    static boolean traceBuild() {
        return traceEnabled;
    }

    static File traceDir() {
        return traceDir;
    }

    /** A line in trace.log, beside the native bridge's (logcat drops lines on some devices). */
    static void trace(String line) {
        if (!traceEnabled) return;
        Log.i("MozkeyBridge", line);
        File dir = traceDir;
        if (dir == null) return;
        synchronized (TRACE_LOCK) {
            try (FileOutputStream out = new FileOutputStream(new File(dir, "trace.log"), true)) {
                out.write((line + "\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
            } catch (java.io.IOException ignored) {
            }
        }
    }

    /** Widen segment [index] by [amount] reading characters (narrow when negative), on the next poke. */
    static void requestResize(int index, int amount) {
        if (bound) nativeRequestResize(index, amount);
    }

    private static native void nativeRequestResize(int index, int amount);

    /**
     * Segment the sentence as given, on the next poke: lines "flag TAB reading TAB value".
     * F: a segment the user set (Mozc picks its value); K: kept as it is; A: Mozc segments it.
     */
    static void requestSegments(String spec) {
        if (bound) nativeRequestSegments(spec == null ? null : spec.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private static native void nativeRequestSegments(byte[] spec);

    /**
     * Kanji runs' readings split over their kanji: lines "kanji TAB reading" in, one line out
     * each: the pieces' reading lengths ("2,2"), or empty when the run cannot be split.
     */
    static String kanjiSplit(String text) {
        if (!bound) return "";
        try {
            return utf8(nativeKanjiSplit(text.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (UnsatisfiedLinkError e) {
            return "";
        }
    }

    private static native byte[] nativeKanjiSplit(byte[] text);

    /** For tests without the engine: what takeHead knows. */
    static String testHead;

    /**
     * Whether [text] is what the engine fixed of the open sentence by itself, its first segments
     * (Settings.AUTO_COMMIT): the sentence goes on. True once for each.
     */
    static boolean takeHead(CharSequence text) {
        if (text == null || text.length() == 0) return false;
        if (!bound) {
            boolean is = text.toString().equals(testHead);
            if (is) testHead = null;
            return is;
        }
        try {
            return nativeTakeHead(text.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } catch (UnsatisfiedLinkError e) {
            return false;
        }
    }

    private static native boolean nativeTakeHead(byte[] text);

    /**
     * What changed in the open sentence by itself since the last call: {the reading fixed at its
     * start (Settings.AUTO_COMMIT), then of the kana a typo correction just put right the start,
     * the length and the sentence's reading up to them}; the first alone when there are none.
     */
    static String[] takeMarks() {
        if (!bound) return new String[] {""};
        try {
            return utf8(nativeTakeMarks()).split("\t", -1);
        } catch (UnsatisfiedLinkError e) {
            return new String[] {""};
        }
    }

    private static native byte[] nativeTakeMarks();

    /** The segments of the sentence just fixed, "value TAB reading" lines ("": not known). */
    static String takeCommitSegments() {
        if (!bound) return "";
        try {
            return utf8(nativeTakeCommitSegments());
        } catch (UnsatisfiedLinkError e) {
            return "";
        }
    }

    private static native byte[] nativeTakeCommitSegments();

    /** 0: [reading] converts to [value] as it comes, 1: the dictionary has it, more: neither, -1: not known. Worker thread. */
    static int wordRank(String reading, String value) {
        if (!bound) return -1;
        try {
            return nativeWordRank(reading.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } catch (UnsatisfiedLinkError e) {
            return -1;
        }
    }

    private static native int nativeWordRank(byte[] reading, byte[] value);

    /** The next cursor move Gboard reports drops its composition, nothing written. */
    static void requestDrop(boolean on) {
        if (!bound) return;
        try {
            nativeRequestDrop(on);
        } catch (UnsatisfiedLinkError ignored) {
        }
    }

    private static native void nativeRequestDrop(boolean on);

    /**
     * The next cursor move Gboard reports puts the open sentence aside, segment [index] being the
     * one a word is registered from (-1: not after all). False when this libmozkey.so cannot.
     */
    static boolean requestStash(int index) {
        if (!bound) return false;
        try {
            nativeRequestStash(index);
            return true;
        } catch (UnsatisfiedLinkError e) {
            return false;
        }
    }

    private static native void nativeRequestStash(int index);

    /** A sentence is put aside. */
    static boolean stashed() {
        if (!bound) return false;
        try {
            return nativeStashed();
        } catch (UnsatisfiedLinkError e) {
            return false;
        }
    }

    private static native boolean nativeStashed();

    /**
     * The next cursor move Gboard reports opens the sentence again, its segment as [spec] says
     * (WordPlace.spec; "": as it was). Null: it stays in the editor, fixed.
     */
    static void requestRestore(String spec) {
        if (!bound) return;
        try {
            nativeRequestRestore(spec == null ? null : spec.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } catch (UnsatisfiedLinkError ignored) {
        }
    }

    private static native void nativeRequestRestore(byte[] spec);

    /** The registered words changed (WordStore): the engine reads them again. */
    static void reloadWords() {
        if (!bound) return;
        try {
            nativeReloadWords();
        } catch (UnsatisfiedLinkError ignored) {
        }
        UserDictTracker.sync(SegmentStrip.service());
    }

    private static native void nativeReloadWords();

    /**
     * The user registered [value] as [reading]: it comes first, also when it was registered before
     * and another word was picked for its reading then (the engine keeps that).
     */
    static void wordAdded(String reading, String value) {
        if (!bound) return;
        try {
            nativeWordAdded(reading.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } catch (UnsatisfiedLinkError ignored) {
        }
        reloadWords();
    }

    private static native void nativeWordAdded(byte[] reading, byte[] value);

    /**
     * The particle [value] ends with by the grammar of its conversion (木を: を), "" when it is one
     * word (又は), null when the engine does not know it.
     */
    static String wordPart(String value, String reading) {
        if (!bound || value.isEmpty() || reading.isEmpty()) return null;
        try {
            String s = utf8(nativeWordPart(value.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                reading.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
            return s.startsWith("=") ? s.substring(1) : null;
        } catch (UnsatisfiedLinkError e) {
            return null;
        }
    }

    private static native byte[] nativeWordPart(byte[] value, byte[] reading);

    /** True while Shift-English (temporary ASCII) is active inside the sentence. */
    static boolean temporaryAscii() {
        return bound && nativeTemporaryAscii();
    }

    /** The next cursor move Gboard reports switches the engine back to hiragana. */
    static void requestHiragana(boolean on) {
        if (bound) nativeRequestHiragana(on);
    }

    /** The next cursor move Gboard reports fixes the sentence as it is (strip's check button). */
    static void requestSubmit(boolean on) {
        if (bound) nativeRequestSubmit(on);
    }

    /** Package-private test override used only when the native engine is not bound. */
    static int testDisplayCursor = -1;

    /** Where Gboard's cursor is inside the sentence just rendered, or -1 for its end. */
    static int displayCursor() {
        return bound ? nativeDisplayCursor() : testDisplayCursor;
    }

    /** Package-private test overrides used only when the native engine is not bound. */
    static int testThreeZenzDelay = -1;
    static boolean testThreeZenzApplied = false;

    /** Delay (ms) before running Zenz on the three-layer suffix, -2 to cancel, or -1 if none. */
    static int takeThreeZenzDelay() {
        if (!bound) {
            int d = testThreeZenzDelay;
            testThreeZenzDelay = -1;
            return d;
        }
        try {
            return nativeTakeThreeZenzDelay();
        } catch (UnsatisfiedLinkError e) {
            return -1;
        }
    }

    /** Runs Zenz on the three-layer suffix off the main thread; true if suffix changed. */
    static boolean runThreeZenz() {
        if (!bound) return false;
        try {
            return nativeRunThreeZenz();
        } catch (UnsatisfiedLinkError e) {
            return false;
        }
    }

    /**
     * Atomically arms the callback poke for a staged three-layer Zenz result, only while the
     * result is still valid (returns false if superseded by a keystroke or cursor move).
     */
    static boolean armThreeZenzCallback() {
        if (!bound) return false;
        try {
            return nativeArmThreeZenzCallback();
        } catch (UnsatisfiedLinkError e) {
            return false;
        }
    }

    /** True once after a three-layer Zenz rewrite applied, so SegmentStrip skips chosen. */
    static boolean takeThreeZenzApplied() {
        if (!bound) {
            boolean v = testThreeZenzApplied;
            testThreeZenzApplied = false;
            return v;
        }
        try {
            return nativeTakeThreeZenzApplied();
        } catch (UnsatisfiedLinkError e) {
            return false;
        }
    }

    private static native int nativeTakeThreeZenzDelay();

    private static native boolean nativeRunThreeZenz();

    private static native boolean nativeArmThreeZenzCallback();

    private static native boolean nativeTakeThreeZenzApplied();

    /**
     * -1 / 1 when an arrow key fixed the sentence at its left / right edge, 2 when Backspace did
     * at its head; reads once.
     */
    static int takeEdgeMove() {
        return bound ? nativeTakeEdgeMove() : 0;
    }

    private static native int nativeTakeEdgeMove();

    private static native void nativeRequestSubmit(boolean on);

    private static native int nativeDisplayCursor();

    private static native boolean nativeTemporaryAscii();

    private static native void nativeRequestHiragana(boolean on);

    /** The user tapped at displayed [offset] in the open sentence. */
    static void tapCursor(int offset) {
        if (bound) nativeTapCursor(offset);
    }

    /**
     * The editor's selection at displayed [offset] was a report of our own edit: the engine
     * drops Gboard's MOVE_CURSOR to it for a moment.
     */
    static void ignoreMove(int offset) {
        if (!bound) return;
        try {
            nativeIgnoreMove(offset);
        } catch (UnsatisfiedLinkError e) {
            // Older native library: moves are taken as before.
        }
    }

    private static native void nativeIgnoreMove(int offset);

    /**
     * SoftCommit.pokeCursor tells Gboard of a move to [offset] for a request of the strip: once
     * the request is served, the engine drops such a move.
     */
    static void ignorePoke(int offset) {
        if (!bound) return;
        try {
            nativeIgnorePoke(offset);
        } catch (UnsatisfiedLinkError ignored) {
        }
    }

    private static native void nativeIgnorePoke(int offset);

    /** 1: a request of the strip still waits for its poke, 0: none, -1: the engine is at work. */
    static int pokeState() {
        if (!bound) return 0;
        try {
            return nativePokeState();
        } catch (UnsatisfiedLinkError e) {
            return 0;
        }
    }

    private static native int nativePokeState();

    /** The strip's requests whose poke never came are given up. */
    static void dropPokeRequests() {
        if (!bound) return;
        try {
            nativeDropPokeRequests();
        } catch (UnsatisfiedLinkError ignored) {
        }
    }

    private static native void nativeDropPokeRequests();

    /** True while the engine's cursor is inside the sentence (not at its end). */
    static boolean cursorInside() {
        return bound && nativeCursorInside();
    }

    private static native boolean nativeCursorInside();

    /** True while a tap reported by {@link #tapCursor} has not reached the engine yet. */
    static boolean tapPending() {
        return bound && nativeTapPending();
    }

    private static native boolean nativeTapPending();

    private static native void nativeTapCursor(int offset);

    private static native byte[] nativeSegments();

    private static native byte[] nativeAnalyze();

    private static native byte[] nativeReadingCosts(byte[] text);

    private static native byte[] nativeSelect(int index, byte[] value);

    private static native boolean nativeBindCombined(Class<?> target, Class<?> stock, String dataPath,
        String picksPath);

    private static native boolean nativeBind(Class<?> target, String dataPath, String profileDir);
}
