package app.mightymorphing.extension.joey;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Build;
import android.text.TextPaint;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Modern UI's own font settings.
 *
 * Joey keeps every font and size choice in one SharedPreferences file ("font_prefs"), read
 * through its FontGuy (ya.c). Every text view, the comment body, AMA view and the rest read
 * from there. In Modern UI that FontGuy is pointed at a second file with the same keys, so
 * Modern has its own choices and Classic keeps Joey's untouched.
 *
 * The corrected system fonts are stored under names that contain a dot. Joey treats such a
 * name as a font file and loads it through zd.o1.c, which hands it to this class.
 */
public final class ModernFonts {
    private static final String TAG = "MorpheFonts";

    static final String PREFS = "morphe_fonts";
    private static final String JOEY_PREFS = "font_prefs";

    // Joey's own keys, used in both files.
    private static final String TITLE_FACE = "PREF_TITLE_TYPEFACE";
    private static final String COMMENT_FACE = "PREF_COMMENT_TYPEFACE";
    private static final String COMMENT_INFO_FACE = "PREF_COMMENT_INFO_TYPEFACE";
    private static final String POST_INFO_FACE = "PREF_POST_INFO_TYPEFACE";
    private static final String QUESTION_FACE = "PREF_QUESTION_TYPEFACE";
    private static final String ANSWER_FACE = "PREF_ANSWER_TYPEFACE";
    private static final String TITLE_SIZE = "PREF_TITLE_FONT_SIZE";
    private static final String COMMENT_SIZE = "PREF_COMMENT_FONT_SIZE";
    private static final String COMMENT_INFO_SIZE = "PREF_COMMENT_INFO_FONT_SIZE";
    private static final String POST_INFO_SIZE = "PREF_POST_INFO_FONT_SIZE";
    private static final String QA_SIZE = "PREF_QA_FONT_SIZE";
    private static final String SAME_INFO = "PREF_POST_INFO_FONT_SAME_AS_COMMENT_INFO";

    // Modern only.
    private static final String KEY_LABELS = "morphe_label_fonts";
    private static final String KEY_PRESET = "morphe_font_preset";
    private static final String LABELS_MODERN = "modern";
    private static final String LABELS_JOEY = "joey";
    private static final String PRESET_MODERN = "modern";
    private static final String PRESET_CLASSIC = "classic";
    private static final String PRESET_CUSTOM = "custom";

    // The corrected system fonts. The dot makes Joey load them as a font file.
    static final String SYSTEM = "morphe.system";
    static final String SYSTEM_MEDIUM = "morphe.system.medium";
    static final String SYSTEM_CONDENSED = "morphe.system.condensed";

    // Joey's built-in fonts, as stored. The number is Joey's font id (zd.o1).
    private static final String[] JOEY_NAMES = {
            "System", "Regular", "Medium", "Condensed", "Slab", "Jost_regular", "Open_dyslexic"};
    private static final int[] JOEY_IDS = {-1, 2, 4, 1, 3, 8, 7};
    private static final String[] JOEY_LABELS = {
            "Joey system", "Roboto", "Roboto Medium", "Roboto Condensed", "Roboto Slab", "Jost", "OpenDyslexic"};

    /** Joey's text roles. Typeface tokens are the values of Joey's typeface_* integers. */
    private static final int ROLE_COMMENT_INFO = 1;
    private static final int ROLE_POST_INFO = 2;
    private static final int ROLE_COMMENT = 3;
    private static final int ROLE_TITLE = 4;
    private static final int ROLE_QUESTION = 5;
    private static final int ROLE_ANSWER = 6;

    private static final int SIZE_MIN = 8;
    private static final int SPACING = 0x4d4f0050;

    private static volatile SharedPreferences sModern;
    private static volatile SharedPreferences sJoey;
    private static Field sPrefsField;
    private static Method sJoeyFont;
    private static final ThreadLocal<Boolean> LOADING_CHOICE = new ThreadLocal<>();
    private static volatile Snapshot sSnapshot;
    private static final Map<String, Typeface> FILE_FACES = new HashMap<>();
    private static final TextPaint REFERENCE = new TextPaint(Paint.ANTI_ALIAS_FLAG);

    private static Typeface sSystemMedium;
    private static Typeface sSystemCondensed;

    private static final String[] FACE_KEYS = {
            TITLE_FACE, COMMENT_FACE, COMMENT_INFO_FACE, POST_INFO_FACE, QUESTION_FACE, ANSWER_FACE};
    private static final String[] SIZE_KEYS = {TITLE_SIZE, COMMENT_SIZE, COMMENT_INFO_SIZE, POST_INFO_SIZE, QA_SIZE};

    /** Live listener for the Modern file. SharedPreferences only holds it weakly. */
    private static final SharedPreferences.OnSharedPreferenceChangeListener WATCH = (prefs, key) -> {
        sSnapshot = null;
        // Joey drops a font key when its file is missing, and a restore can clear the file.
        // Put Modern's own value back, so a missing font never falls to Joey's default.
        if (key == null || isFaceKey(key)) {
            SharedPreferences.Editor editor = null;
            for (String face : FACE_KEYS) {
                if (prefs.contains(face)) continue;
                if (editor == null) editor = prefs.edit();
                editor.putString(face, modernFace(face));
            }
            if (editor != null) editor.apply();
        }
    };

    private ModernFonts() {
    }

    // =========================================================================
    // Hooks
    // =========================================================================

    /**
     * End of ya.c.x(), the FontGuy every caller asks for. Points Joey's font settings at the
     * file for the current mode. Runs on every font lookup, so it only writes on a change.
     */
    public static void bind(Object guy) {
        if (guy == null) return;
        try {
            Context context = ModernUi.getContext();
            if (context == null) return;
            if (sPrefsField == null) {
                Field field = guy.getClass().getDeclaredField("a");
                field.setAccessible(true);
                sPrefsField = field;
            }
            Object current = sPrefsField.get(guy);
            SharedPreferences modern = modernPrefs(context);
            if (sJoey == null) {
                sJoey = current instanceof SharedPreferences && current != modern
                        ? (SharedPreferences) current
                        : context.getSharedPreferences(JOEY_PREFS, Context.MODE_PRIVATE);
            }
            SharedPreferences want = ModernUi.isModernUiEnabled(context) ? modern : sJoey;
            if (current != want) sPrefsField.set(guy, want);
        } catch (Throwable t) {
            Log.w(TAG, "bind", t);
        }
    }

    /**
     * Start of zd.o1.c(String), Joey's font-file loader. Serves the corrected system fonts.
     * Null leaves Joey to load a real file.
     */
    /**
     * Modern draws post titles in medium weight. Only the system font has a medium. Asked for a
     * medium of any other font, Android hands back the system font instead, which is why a chosen
     * title font did not show on posts. Those fonts are used as they are.
     */
    public static boolean titleTakesMedium(Context context) {
        if (context == null) return true;
        try {
            String face = snapshot(context).face(ROLE_TITLE);
            return face == null || SYSTEM.equals(face) || "System".equals(face);
        } catch (Throwable t) {
            return true;
        }
    }

    public static Typeface special(String name) {
        if (name == null || !name.startsWith(SYSTEM)) return null;
        return systemFace(name);
    }

    /**
     * Body of ya.c$a.c(), a built-in font the user picked. It must load the real font, so
     * the labels mapping in {@link #fixed} is skipped while it loads.
     */
    public static Typeface joey(int id) {
        Boolean before = LOADING_CHOICE.get();
        LOADING_CHOICE.set(Boolean.TRUE);
        try {
            return joeyFont(id);
        } finally {
            LOADING_CHOICE.set(before);
        }
    }

    /**
     * Start of zd.o1.a(int). Joey loads some fonts by number for labels, tags, flair, and a
     * few headings. In Modern those follow the "Labels and tags" setting, as they all used
     * the system font before. Fonts a user picked load through {@link #joey} and skip this.
     * Null leaves Joey's font.
     */
    public static Typeface fixed(int id) {
        // 5 is the icon font. 7 is OpenDyslexic, which Joey only uses when someone picks it.
        if (id == 5 || id == 7 || id < 1 || id > 8 || Boolean.TRUE.equals(LOADING_CHOICE.get())) return null;
        Context context = ModernUi.getContext();
        if (context == null || !ModernUi.isModernUiEnabled(context)) return null;
        if (!LABELS_MODERN.equals(snapshot(context).labels)) return null;
        switch (id) {
            case 1: return systemFace(SYSTEM_CONDENSED);
            case 4: return systemFace(SYSTEM_MEDIUM);
            default: return Typeface.DEFAULT;
        }
    }

    /**
     * End of zd.n.X(): the font Joey draws flair in. Joey uses the post info font for post flair
     * and the comment info font for comment flair. In Modern, with "Labels and tags" on System,
     * flair is a label like the others and uses the system font. On Joey, Joey's choice stays.
     */
    public static Typeface flair(Typeface joey) {
        try {
            Context context = ModernUi.getContext();
            if (joey == null || context == null || !ModernUi.isModernUiEnabled(context)) return joey;
            if (!LABELS_MODERN.equals(snapshot(context).labels)) return joey;
            return Typeface.DEFAULT;
        } catch (Throwable t) {
            return joey;
        }
    }

    /** End of q9.b.a(), after Joey set a text view's font and size for one role. */
    public static void fit(TextView view, int role) {
        if (view == null) return;
        try {
            Context context = view.getContext();
            if (context == null || !ModernUi.isModernUiEnabled(context)) {
                restoreSpacing(view);
                return;
            }
            Snapshot snapshot = snapshot(context);
            String face = snapshot.face(role);
            if (face == null || !face.startsWith(SYSTEM)) {
                restoreSpacing(view);
                return;
            }
            matchSpacing(view, joeyReference(context, role));
        } catch (Throwable t) {
            Log.w(TAG, "fit", t);
        }
    }

    /**
     * End of HtmlDispaly.setStyle: comment and post bodies, and AMA questions and answers.
     * It sets the font without a style, so the font itself shows which role it came from.
     */
    public static void fitBody(TextView view) {
        if (view == null) return;
        try {
            Context context = view.getContext();
            if (context != null && ModernUi.isModernUiEnabled(context)) {
                Snapshot snapshot = snapshot(context);
                Typeface shown = view.getTypeface();
                for (int role : new int[]{ROLE_COMMENT, ROLE_ANSWER, ROLE_QUESTION}) {
                    String face = snapshot.face(role);
                    if (face != null && face.startsWith(SYSTEM) && systemFace(face) == shown) {
                        fit(view, role);
                        return;
                    }
                }
            }
            restoreSpacing(view);
        } catch (Throwable t) {
            Log.w(TAG, "fitBody", t);
        }
    }

    // =========================================================================
    // Fonts
    // =========================================================================

    private static Typeface systemFace(String name) {
        if (SYSTEM_MEDIUM.equals(name)) {
            if (sSystemMedium == null) {
                sSystemMedium = Build.VERSION.SDK_INT >= 28
                        ? Typeface.create(Typeface.DEFAULT, 500, false)
                        : Typeface.create("sans-serif-medium", Typeface.NORMAL);
            }
            return sSystemMedium;
        }
        if (SYSTEM_CONDENSED.equals(name)) {
            if (sSystemCondensed == null) sSystemCondensed = Typeface.create("sans-serif-condensed", Typeface.NORMAL);
            return sSystemCondensed;
        }
        return Typeface.DEFAULT;
    }

    /** Joey's own font for a number, without the labels mapping. */
    private static Typeface joeyFont(int id) {
        try {
            if (sJoeyFont == null) {
                sJoeyFont = Class.forName("zd.o1").getMethod("a", int.class);
            }
            Boolean before = LOADING_CHOICE.get();
            LOADING_CHOICE.set(Boolean.TRUE);
            try {
                Object face = sJoeyFont.invoke(null, id);
                return face instanceof Typeface ? (Typeface) face : Typeface.DEFAULT;
            } finally {
                LOADING_CHOICE.set(before);
            }
        } catch (Throwable t) {
            return Typeface.DEFAULT;
        }
    }

    /** The font a stored name stands for, in either file. */
    private static Typeface resolve(Context context, String name) {
        if (name == null) return null;
        if (name.startsWith(SYSTEM)) return systemFace(name);
        for (int i = 0; i < JOEY_NAMES.length; i++) {
            if (JOEY_NAMES[i].equals(name)) return joeyFont(JOEY_IDS[i]);
        }
        if (!name.contains(".")) return null;
        synchronized (FILE_FACES) {
            Typeface cached = FILE_FACES.get(name);
            if (cached != null) return cached;
            try {
                File file = new File(fontDir(context), name);
                if (!file.isFile()) return null;
                Typeface face = Typeface.createFromFile(file);
                FILE_FACES.put(name, face);
                return face;
            } catch (Throwable t) {
                return null;
            }
        }
    }

    /**
     * The font Classic would draw this role in: the one saved in Joey's own settings, or
     * Joey's default. Its line height is what the corrected system font keeps.
     */
    private static Typeface joeyReference(Context context, int role) {
        SharedPreferences joey = joeyPrefs(context);
        String key = faceKey(role);
        if (role == ROLE_POST_INFO && joey.getBoolean(SAME_INFO, false)) key = COMMENT_INFO_FACE;
        Typeface face = resolve(context, joey.getString(key, joeyDefaultFace(key)));
        return face != null ? face : resolve(context, joeyDefaultFace(key));
    }

    /**
     * Gives the view the line height its Joey font would have had at this size. Joey's own
     * spacing on the view is kept and only the font's difference is added.
     */
    private static void matchSpacing(TextView view, Typeface reference) {
        float size = view.getTextSize();
        if (reference == null || size <= 0) return;
        Spacing original = spacing(view);
        REFERENCE.setTypeface(reference);
        REFERENCE.setTextSize(size);
        int wanted = REFERENCE.getFontMetricsInt(null);
        int actual = view.getPaint().getFontMetricsInt(null);
        float extra = original.extra + (wanted - actual) * original.multiplier;
        if (view.getLineSpacingExtra() != extra || view.getLineSpacingMultiplier() != original.multiplier) {
            view.setLineSpacing(extra, original.multiplier);
        }
    }

    private static void restoreSpacing(TextView view) {
        Object saved = view.getTag(SPACING);
        if (!(saved instanceof Spacing)) return;
        Spacing original = (Spacing) saved;
        if (view.getLineSpacingExtra() != original.extra || view.getLineSpacingMultiplier() != original.multiplier) {
            view.setLineSpacing(original.extra, original.multiplier);
        }
    }

    private static Spacing spacing(TextView view) {
        Object saved = view.getTag(SPACING);
        if (saved instanceof Spacing) return (Spacing) saved;
        Spacing original = new Spacing(view.getLineSpacingExtra(), view.getLineSpacingMultiplier());
        view.setTag(SPACING, original);
        return original;
    }

    private static final class Spacing {
        final float extra;
        final float multiplier;

        Spacing(float extra, float multiplier) {
            this.extra = extra;
            this.multiplier = multiplier;
        }
    }

    // =========================================================================
    // Settings
    // =========================================================================

    static SharedPreferences modernPrefs(Context context) {
        SharedPreferences prefs = sModern;
        if (prefs != null) return prefs;
        synchronized (ModernFonts.class) {
            if (sModern != null) return sModern;
            prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            if (!prefs.contains(KEY_PRESET)) seedModern(prefs);
            prefs.registerOnSharedPreferenceChangeListener(WATCH);
            sModern = prefs;
            return prefs;
        }
    }

    private static SharedPreferences joeyPrefs(Context context) {
        SharedPreferences prefs = sJoey;
        if (prefs != null) return prefs;
        prefs = context.getApplicationContext().getSharedPreferences(JOEY_PREFS, Context.MODE_PRIVATE);
        sJoey = prefs;
        return prefs;
    }

    private static SharedPreferences.Editor prefsEdit(Context context) {
        return modernPrefs(context).edit();
    }

    /** Close to the system font Modern used before, with weight, width, and spacing kept. */
    private static void seedModern(SharedPreferences prefs) {
        SharedPreferences.Editor editor = prefs.edit();
        for (String key : FACE_KEYS) editor.putString(key, modernFace(key));
        editor.putInt(TITLE_SIZE, 16)
                .putInt(COMMENT_SIZE, 14)
                .putInt(COMMENT_INFO_SIZE, 10)
                .putInt(POST_INFO_SIZE, 12)
                .putInt(QA_SIZE, 14)
                .putBoolean(SAME_INFO, false)
                .putString(KEY_LABELS, LABELS_MODERN)
                .putString(KEY_PRESET, PRESET_MODERN)
                .commit();
    }

    private static boolean isFaceKey(String key) {
        for (String face : FACE_KEYS) if (face.equals(key)) return true;
        return false;
    }

    /** The Modern preset. Joey's condensed info line keeps a condensed system font. */
    private static String modernFace(String key) {
        return COMMENT_INFO_FACE.equals(key) ? SYSTEM_CONDENSED : SYSTEM;
    }

    /** Joey's own defaults, from FontGuy. */
    private static String joeyDefaultFace(String key) {
        switch (key) {
            case COMMENT_FACE:
            case ANSWER_FACE: return "Slab";
            case COMMENT_INFO_FACE: return "Condensed";
            case QUESTION_FACE: return "System";
            default: return "Jost_regular";
        }
    }

    private static int joeyDefaultSize(String key) {
        switch (key) {
            case TITLE_SIZE: return 16;
            case COMMENT_INFO_SIZE: return 10;
            case POST_INFO_SIZE: return 12;
            default: return 14;
        }
    }

    private static String faceKey(int role) {
        switch (role) {
            case ROLE_COMMENT_INFO: return COMMENT_INFO_FACE;
            case ROLE_POST_INFO: return POST_INFO_FACE;
            case ROLE_TITLE: return TITLE_FACE;
            case ROLE_QUESTION: return QUESTION_FACE;
            case ROLE_ANSWER: return ANSWER_FACE;
            default: return COMMENT_FACE;
        }
    }

    /** Copies Joey's own saved fonts and sizes into Modern. */
    private static void applyClassic(Context context) {
        SharedPreferences joey = joeyPrefs(context);
        SharedPreferences.Editor editor = prefsEdit(context);
        for (String key : FACE_KEYS) {
            String value = joey.getString(key, joeyDefaultFace(key));
            if (resolve(context, value) == null) value = joeyDefaultFace(key);
            editor.putString(key, value);
        }
        for (String key : SIZE_KEYS) editor.putInt(key, joey.getInt(key, joeyDefaultSize(key)));
        editor.putBoolean(SAME_INFO, joey.getBoolean(SAME_INFO, false))
                .putString(KEY_LABELS, LABELS_JOEY)
                .putString(KEY_PRESET, PRESET_CLASSIC)
                .apply();
    }

    private static void applyModern(Context context) {
        SharedPreferences.Editor editor = prefsEdit(context);
        for (String key : FACE_KEYS) editor.putString(key, modernFace(key));
        editor.putInt(TITLE_SIZE, 16)
                .putInt(COMMENT_SIZE, 14)
                .putInt(COMMENT_INFO_SIZE, 10)
                .putInt(POST_INFO_SIZE, 12)
                .putInt(QA_SIZE, 14)
                .putBoolean(SAME_INFO, false)
                .putString(KEY_LABELS, LABELS_MODERN)
                .putString(KEY_PRESET, PRESET_MODERN)
                .apply();
    }

    /** What the font hooks read, kept until the Modern file changes. */
    private static Snapshot snapshot(Context context) {
        Snapshot snapshot = sSnapshot;
        if (snapshot != null) return snapshot;
        SharedPreferences prefs = modernPrefs(context);
        snapshot = new Snapshot();
        snapshot.labels = prefs.getString(KEY_LABELS, LABELS_MODERN);
        snapshot.same = prefs.getBoolean(SAME_INFO, false);
        for (int role = ROLE_COMMENT_INFO; role <= ROLE_ANSWER; role++) {
            String key = faceKey(role);
            snapshot.faces[role] = prefs.getString(key, modernFace(key));
        }
        sSnapshot = snapshot;
        return snapshot;
    }

    private static final class Snapshot {
        String labels;
        boolean same;
        final String[] faces = new String[ROLE_ANSWER + 1];

        String face(int role) {
            if (role < ROLE_COMMENT_INFO || role > ROLE_ANSWER) return null;
            if (role == ROLE_POST_INFO && same) return faces[ROLE_COMMENT_INFO];
            return faces[role];
        }
    }

    // =========================================================================
    // Font files
    // =========================================================================

    private static File fontDir(Context context) {
        return new File(context.getApplicationContext().getFilesDir(), "d_fonts");
    }

    /** Fonts already in Joey's font folder, downloaded through Joey's own font settings. */
    private static List<String> fileFonts(Context context) {
        List<String> names = new ArrayList<>();
        File[] files = fontDir(context).listFiles();
        if (files == null) return names;
        for (File file : files) {
            if (file.isFile() && file.getName().contains(".") && usable(file)) names.add(file.getName());
        }
        java.util.Collections.sort(names, String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    private static final long FONT_MAX_BYTES = 20L * 1024 * 1024;

    /**
     * Keeps a font the user picked in Joey's font folder, so Joey's own font settings list it too.
     * Returns the stored name, or null when it is not a .ttf or .otf that draws letters and digits.
     * Never replaces a font that already has the name.
     */
    static String keep(Context context, String displayName, java.io.InputStream in) {
        if (in == null) return null;
        try (java.io.InputStream source = in) {
            String clean = displayName == null ? "" : displayName.replaceAll("[^A-Za-z0-9._ -]", "_").trim();
            if (!clean.toLowerCase(java.util.Locale.ROOT).endsWith(".ttf")
                    && !clean.toLowerCase(java.util.Locale.ROOT).endsWith(".otf")) return null;
            File dir = fontDir(context);
            if (!dir.isDirectory() && !dir.mkdirs()) return null;
            File target = new File(dir, clean);
            if (target.exists()) return usable(target) ? clean : null;
            File part = new File(dir, clean + ".part");
            long total = 0;
            try (java.io.OutputStream out = new java.io.FileOutputStream(part)) {
                byte[] buffer = new byte[8192];
                int n;
                while ((n = source.read(buffer)) > 0) {
                    total += n;
                    if (total > FONT_MAX_BYTES) {
                        out.close();
                        part.delete();
                        return null;
                    }
                    out.write(buffer, 0, n);
                }
            }
            if (!usable(part)) {
                part.delete();
                return null;
            }
            if (!part.renameTo(target)) {
                part.delete();
                return null;
            }
            return clean;
        } catch (Throwable t) {
            Log.w(TAG, "Could not keep the font", t);
            return null;
        }
    }

    /** Joey's own check: the font must draw letters and digits, or Joey deletes it. */
    private static boolean usable(File file) {
        try {
            Typeface face = Typeface.createFromFile(file);
            Paint paint = new Paint();
            paint.setTypeface(face);
            Rect bounds = new Rect();
            for (String sample : new String[]{"a,", "z", "0", "9"}) {
                paint.getTextBounds(sample, 0, 1, bounds);
                if (bounds.width() == 0) return false;
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    // =========================================================================
    // Popup
    // =========================================================================

    /** Settings row summary. */
    public static String summary(Context context) {
        String preset = modernPrefs(context).getString(KEY_PRESET, PRESET_MODERN);
        if (PRESET_CLASSIC.equals(preset)) return "Joey's fonts";
        if (PRESET_CUSTOM.equals(preset)) return "Custom";
        return "Modern";
    }

    /** The AMA rows, folded under one row in the popup. */
    private static final String[][] AMA_ROWS = {
            {"Questions", QUESTION_FACE, null},
            {"Answers", ANSWER_FACE, null},
            {"Text size", null, QA_SIZE},
    };

    private interface Pick {
        void picked(int index);
    }

    /**
     * Fonts popup. A live preview, where the fonts started from (Modern, Joey's fonts, or Custom once
     * anything is changed), one font for all text, then the rows grouped by where the text appears.
     * AMA is folded into one row. "Undo changes" puts back what was set when the popup opened.
     */
    public static void show(Activity activity, Runnable done) {
        SharedPreferences prefs = modernPrefs(activity);
        Map<String, ?> before = new HashMap<>(prefs.getAll());
        LinearLayout page = MorpheDialog.page(activity, "Fonts",
                "Fonts and sizes in Modern. Classic Joey keeps Joey's own font settings.");
        float density = activity.getResources().getDisplayMetrics().density;

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        boolean[] amaOpen = {false};
        Runnable[] paint = new Runnable[1];
        paint[0] = () -> {
            list.removeAllViews();
            list.addView(previewCard(activity, prefs));

            String preset = prefs.getString(KEY_PRESET, PRESET_MODERN);
            int started = PRESET_MODERN.equals(preset) ? 0 : PRESET_CLASSIC.equals(preset) ? 1 : 2;
            list.addView(labelled(activity, "Start from", null, segments(activity,
                    new String[]{"Modern", "Joey's fonts", "Custom"}, started, new boolean[]{true, true, false},
                    index -> {
                        if (index == started || index == 2) return;
                        Runnable apply = () -> {
                            if (index == 0) applyModern(activity);
                            else applyClassic(activity);
                            paint[0].run();
                        };
                        if (started != 2) apply.run();
                        else confirmReplace(activity, index == 0 ? "Modern's" : "Joey's", apply);
                    })));

            String all = commonFace(prefs);
            View allChip = fontChip(activity, all == null ? null : resolve(activity, all),
                    all == null ? "Mixed" : label(activity, all));
            allChip.setOnClickListener(v -> chooseFont(activity, prefs, null, paint));
            list.addView(labelled(activity, "All text", "Sets every font below at once.", allChip));

            list.addView(MorpheDialog.section(activity, "Posts", MorpheDialog.accent(activity)));
            list.addView(fontRow(activity, prefs, "Titles", TITLE_FACE, TITLE_SIZE, paint));
            list.addView(fontRow(activity, prefs, "Info line", POST_INFO_FACE, POST_INFO_SIZE, paint));
            CheckBox same = MorpheDialog.check(activity, "Same as the comment info line",
                    prefs.getBoolean(SAME_INFO, false), null);
            same.setTextSize(13);
            same.setOnCheckedChangeListener((b, checked) -> {
                prefs.edit().putBoolean(SAME_INFO, checked).putString(KEY_PRESET, PRESET_CUSTOM).apply();
                paint[0].run();
            });
            list.addView(same);

            list.addView(MorpheDialog.section(activity, "Comments", MorpheDialog.accent(activity)));
            list.addView(fontRow(activity, prefs, "Text", COMMENT_FACE, COMMENT_SIZE, paint));
            list.addView(fontRow(activity, prefs, "Info line", COMMENT_INFO_FACE, COMMENT_INFO_SIZE, paint));

            list.addView(MorpheDialog.section(activity, "Tags and flair", MorpheDialog.accent(activity)));
            CheckBox phoneFont = MorpheDialog.check(activity, "Use the phone's font for tags and flair",
                    LABELS_MODERN.equals(prefs.getString(KEY_LABELS, LABELS_MODERN)), null);
            phoneFont.setTextSize(13);
            phoneFont.setOnCheckedChangeListener((b, checked) -> {
                prefs.edit().putString(KEY_LABELS, checked ? LABELS_MODERN : LABELS_JOEY)
                        .putString(KEY_PRESET, PRESET_CUSTOM).apply();
                paint[0].run();
            });
            list.addView(phoneFont);
            TextView phoneNote = new TextView(activity);
            phoneNote.setText("The small coloured tags and flair chips on posts. Off: they use the info line font.");
            phoneNote.setTextSize(12);
            phoneNote.setTextColor(MorpheDialog.sub(activity));
            list.addView(phoneNote);

            list.addView(amaHeader(activity, prefs, amaOpen[0], () -> {
                amaOpen[0] = !amaOpen[0];
                paint[0].run();
            }));
            if (amaOpen[0]) {
                for (String[] row : AMA_ROWS) list.addView(fontRow(activity, prefs, row[0], row[1], row[2], paint));
            }
        };
        paint[0].run();
        page.addView(MorpheDialog.scroller(activity, list));

        TextView doneButton = MorpheDialog.action(activity, "Done", MorpheDialog.GOLD);
        TextView undoButton = MorpheDialog.action(activity, "Undo changes", MorpheDialog.SUB);
        page.addView(MorpheDialog.actions(activity, undoButton, doneButton));
        AlertDialog dialog = MorpheDialog.show(activity, page, 460);
        // Back to what was set when the popup opened.
        undoButton.setOnClickListener(v -> {
            restore(prefs, before);
            paint[0].run();
        });
        doneButton.setOnClickListener(v -> dialog.dismiss());
        // MorpheDialog keeps its own dismiss listener, so closing is caught on the window.
        if (dialog.getWindow() != null) {
            dialog.getWindow().getDecorView().addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    v.removeOnAttachStateChangeListener(this);
                    // Rebuilding the open screens is slow, so only when something changed.
                    if (!before.equals(new HashMap<>(prefs.getAll()))) changed(activity);
                    if (done != null) done.run();
                }
            });
        }
    }

    /** The font every role uses, or null when they differ. Post info that follows comment info counts as that. */
    private static String commonFace(SharedPreferences prefs) {
        String common = null;
        for (String key : FACE_KEYS) {
            String face = prefs.getString(key, modernFace(key));
            if (POST_INFO_FACE.equals(key) && prefs.getBoolean(SAME_INFO, false)) continue;
            if (common == null) common = face;
            else if (!common.equals(face)) return null;
        }
        return common;
    }

    private static void restore(SharedPreferences prefs, Map<String, ?> saved) {
        SharedPreferences.Editor editor = prefs.edit().clear();
        for (Map.Entry<String, ?> entry : saved.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof String) editor.putString(entry.getKey(), (String) value);
            else if (value instanceof Integer) editor.putInt(entry.getKey(), (Integer) value);
            else if (value instanceof Boolean) editor.putBoolean(entry.getKey(), (Boolean) value);
            else if (value instanceof Float) editor.putFloat(entry.getKey(), (Float) value);
            else if (value instanceof Long) editor.putLong(entry.getKey(), (Long) value);
        }
        editor.apply();
    }

    private static void confirmReplace(Activity activity, String whose, Runnable apply) {
        LinearLayout page = MorpheDialog.page(activity, "Replace your fonts?",
                "This replaces the fonts and sizes you've set with " + whose + ". Undo changes can bring them back until you close Fonts.");
        AlertDialog[] shown = new AlertDialog[1];
        TextView cancel = MorpheDialog.action(activity, "Cancel", MorpheDialog.SUB);
        cancel.setOnClickListener(v -> {
            if (shown[0] != null) shown[0].dismiss();
        });
        TextView replace = MorpheDialog.action(activity, "Replace", MorpheDialog.GOLD);
        replace.setOnClickListener(v -> {
            if (shown[0] != null) shown[0].dismiss();
            apply.run();
        });
        page.addView(MorpheDialog.actions(activity, cancel, replace));
        shown[0] = MorpheDialog.show(activity, page, 400);
    }

    /** A sample post and comment drawn with the current choices. */
    private static View previewCard(Activity activity, SharedPreferences prefs) {
        float density = activity.getResources().getDisplayMetrics().density;
        int text = MorpheDialog.text(activity);
        int sub = MorpheDialog.sub(activity);
        int accent = MorpheDialog.accent(activity);
        boolean same = prefs.getBoolean(SAME_INFO, false);
        String postInfoFace = same ? COMMENT_INFO_FACE : POST_INFO_FACE;
        String postInfoSize = same ? COMMENT_INFO_SIZE : POST_INFO_SIZE;

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(12 * density);
        card.setPadding(pad, Math.round(10 * density), pad, pad);
        android.graphics.drawable.GradientDrawable frame = new android.graphics.drawable.GradientDrawable();
        frame.setCornerRadius(12 * density);
        frame.setStroke(Math.max(1, Math.round(density)), (sub & 0x00FFFFFF) | 0x55000000);
        card.setBackground(frame);

        TextView heading = new TextView(activity);
        heading.setText("Preview");
        heading.setTextSize(11);
        heading.setTextColor(sub);
        card.addView(heading);

        TextView title = sample(activity, prefs, "Sums up the last couple days", TITLE_FACE, TITLE_SIZE, text);
        if (Build.VERSION.SDK_INT >= 28 && titleTakesMedium(activity)) {
            title.setTypeface(Typeface.create(title.getTypeface(), 500, false));
        }
        title.setPadding(0, Math.round(4 * density), 0, Math.round(4 * density));
        card.addView(title);

        TextView flair = new TextView(activity);
        flair.setText("Flair");
        flair.setTextSize(11);
        flair.setTextColor(0xFF1A140C);
        android.graphics.drawable.GradientDrawable chip = new android.graphics.drawable.GradientDrawable();
        chip.setCornerRadius(4 * density);
        chip.setColor(0xFFE9D86A);
        flair.setBackground(chip);
        flair.setPadding(Math.round(6 * density), Math.round(1 * density), Math.round(6 * density), Math.round(1 * density));
        Typeface flairFace = LABELS_MODERN.equals(prefs.getString(KEY_LABELS, LABELS_MODERN))
                ? Typeface.DEFAULT : resolve(activity, prefs.getString(postInfoFace, modernFace(postInfoFace)));
        if (flairFace != null) flair.setTypeface(flairFace);
        LinearLayout.LayoutParams flairLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flairLp.bottomMargin = Math.round(3 * density);
        card.addView(flair, flairLp);

        card.addView(sample(activity, prefs, "r/JoeyForReddit · 2.2k points · 8h", postInfoFace, postInfoSize, accent));

        View rule = new View(activity);
        rule.setBackgroundColor((sub & 0x00FFFFFF) | 0x44000000);
        LinearLayout.LayoutParams ruleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, Math.round(density)));
        ruleLp.topMargin = Math.round(8 * density);
        ruleLp.bottomMargin = Math.round(6 * density);
        card.addView(rule, ruleLp);

        card.addView(sample(activity, prefs, "u/someone · 6h", COMMENT_INFO_FACE, COMMENT_INFO_SIZE, sub));
        card.addView(sample(activity, prefs, "This is how comments will read.", COMMENT_FACE, COMMENT_SIZE, text));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Math.round(10 * density);
        card.setLayoutParams(lp);
        return card;
    }

    private static TextView sample(Activity activity, SharedPreferences prefs, String words,
                                   String faceKey, String sizeKey, int color) {
        TextView view = new TextView(activity);
        view.setText(words);
        view.setTextColor(color);
        view.setTextSize(prefs.getInt(sizeKey, joeyDefaultSize(sizeKey)));
        Typeface face = resolve(activity, prefs.getString(faceKey, modernFace(faceKey)));
        if (face != null) view.setTypeface(face);
        return view;
    }

    /** A row with a name (and an optional note) on the left and a control on the right. */
    private static View labelled(Activity activity, String name, String note, View control) {
        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout line = new LinearLayout(activity);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(0, Math.round(6 * density), 0, Math.round(6 * density));
        LinearLayout text = new LinearLayout(activity);
        text.setOrientation(LinearLayout.VERTICAL);
        if (name != null) {
            TextView title = new TextView(activity);
            title.setText(name);
            title.setTextSize(15);
            title.setTextColor(MorpheDialog.text(activity));
            text.addView(title);
        }
        if (note != null) {
            TextView sub = new TextView(activity);
            sub.setText(note);
            sub.setTextSize(12);
            sub.setTextColor(MorpheDialog.sub(activity));
            text.addView(sub);
        }
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textLp.rightMargin = Math.round(10 * density);
        line.addView(text, textLp);
        line.addView(control);
        return line;
    }

    /** Joined buttons, one of them chosen. A false in [enabled] is a status that cannot be picked. */
    private static View segments(Activity activity, String[] labels, int selected, boolean[] enabled, Pick pick) {
        float density = activity.getResources().getDisplayMetrics().density;
        int accent = MorpheDialog.accent(activity);
        int sub = MorpheDialog.sub(activity);
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        android.graphics.drawable.GradientDrawable outline = new android.graphics.drawable.GradientDrawable();
        outline.setCornerRadius(18 * density);
        outline.setStroke(Math.max(1, Math.round(density)), sub);
        bar.setBackground(outline);
        bar.setPadding(Math.round(2 * density), Math.round(2 * density), Math.round(2 * density), Math.round(2 * density));
        for (int i = 0; i < labels.length; i++) {
            int index = i;
            boolean on = i == selected;
            boolean can = enabled == null || enabled[i];
            TextView cell = new TextView(activity);
            cell.setText(labels[i]);
            cell.setTextSize(13);
            cell.setGravity(Gravity.CENTER);
            cell.setSingleLine(true);
            cell.setPadding(Math.round(10 * density), Math.round(6 * density), Math.round(10 * density), Math.round(6 * density));
            if (on) {
                android.graphics.drawable.GradientDrawable fill = new android.graphics.drawable.GradientDrawable();
                fill.setCornerRadius(16 * density);
                fill.setColor(accent);
                cell.setBackground(fill);
                cell.setTextColor(ModernUi.modernLook(activity) ? ModernUi.getPalette(activity).onAccent : 0xFF1A140C);
            } else {
                cell.setTextColor(can ? MorpheDialog.text(activity) : sub);
                if (!can) cell.setAlpha(0.6f);
            }
            if (can) {
                cell.setClickable(true);
                cell.setOnClickListener(v -> pick.picked(index));
            }
            bar.addView(cell);
        }
        return bar;
    }

    /** The chosen font as a button: a sample in that font, its name in the plain font, and an arrow. */
    private static View fontChip(Activity activity, Typeface face, String name) {
        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout chip = new LinearLayout(activity);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setPadding(Math.round(10 * density), Math.round(5 * density), Math.round(8 * density), Math.round(5 * density));
        android.graphics.drawable.GradientDrawable outline = new android.graphics.drawable.GradientDrawable();
        outline.setCornerRadius(10 * density);
        outline.setStroke(Math.max(1, Math.round(density)), MorpheDialog.sub(activity));
        chip.setBackground(outline);
        chip.setClickable(true);
        chip.setFocusable(true);
        TextView sample = new TextView(activity);
        sample.setText("Aa");
        sample.setTextSize(15);
        sample.setTextColor(MorpheDialog.accent(activity));
        if (face != null) sample.setTypeface(face);
        chip.addView(sample);
        TextView label = new TextView(activity);
        label.setText(name);
        label.setTextSize(13);
        label.setTextColor(MorpheDialog.text(activity));
        label.setSingleLine(true);
        label.setEllipsize(android.text.TextUtils.TruncateAt.END);
        label.setMaxWidth(Math.round(130 * density));
        label.setPadding(Math.round(6 * density), 0, Math.round(4 * density), 0);
        chip.addView(label);
        TextView arrow = new TextView(activity);
        arrow.setText("▾");
        arrow.setTextSize(13);
        arrow.setTextColor(MorpheDialog.sub(activity));
        chip.addView(arrow);
        return chip;
    }

    /** One kind of text: its name with the font button under it, and the size on the right. */
    private static View fontRow(Activity activity, SharedPreferences prefs, String name, String faceKey,
                                String sizeKey, Runnable[] paint) {
        float density = activity.getResources().getDisplayMetrics().density;
        boolean follows = (POST_INFO_FACE.equals(faceKey) || POST_INFO_SIZE.equals(sizeKey))
                && prefs.getBoolean(SAME_INFO, false);

        LinearLayout line = new LinearLayout(activity);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(0, Math.round(6 * density), 0, Math.round(6 * density));

        LinearLayout text = new LinearLayout(activity);
        text.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        title.setText(name);
        title.setTextSize(15);
        title.setTextColor(MorpheDialog.text(activity));
        text.addView(title);
        if (follows) {
            TextView note = new TextView(activity);
            note.setText("Same as the comment info line");
            note.setTextSize(12);
            note.setTextColor(MorpheDialog.sub(activity));
            text.addView(note);
        } else if (faceKey != null) {
            String face = prefs.getString(faceKey, modernFace(faceKey));
            View chip = fontChip(activity, resolve(activity, face), label(activity, face));
            chip.setOnClickListener(v -> chooseFont(activity, prefs, faceKey, paint));
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            chipLp.topMargin = Math.round(4 * density);
            text.addView(chip, chipLp);
        }
        line.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (sizeKey != null && !follows) {
            int size = prefs.getInt(sizeKey, joeyDefaultSize(sizeKey));
            line.addView(stepButton(activity, "−", () -> stepSize(prefs, sizeKey, -1, paint)));
            TextView value = new TextView(activity);
            value.setText(size + " sp");
            value.setTextColor(MorpheDialog.text(activity));
            value.setTextSize(14);
            value.setGravity(Gravity.CENTER);
            value.setMinWidth(Math.round(48 * density));
            line.addView(value);
            line.addView(stepButton(activity, "+", () -> stepSize(prefs, sizeKey, 1, paint)));
        }
        return line;
    }

    private static TextView stepButton(Activity activity, String sign, Runnable step) {
        float density = activity.getResources().getDisplayMetrics().density;
        TextView button = MorpheDialog.action(activity, sign, MorpheDialog.TEXT);
        int size = Math.round(36 * density);
        button.setPadding(0, 0, 0, 0);
        button.setMinWidth(size);
        button.setMinHeight(size);
        button.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        button.setOnClickListener(v -> step.run());
        return button;
    }

    /** The folded AMA row: what it is set to, and an arrow to open it. */
    private static View amaHeader(Activity activity, SharedPreferences prefs, boolean open, Runnable toggle) {
        float density = activity.getResources().getDisplayMetrics().density;
        String question = prefs.getString(QUESTION_FACE, modernFace(QUESTION_FACE));
        String answer = prefs.getString(ANSWER_FACE, modernFace(ANSWER_FACE));
        String faces = question.equals(answer) ? label(activity, question) : "Mixed fonts";
        TextView summary = new TextView(activity);
        summary.setText(faces + " · " + prefs.getInt(QA_SIZE, joeyDefaultSize(QA_SIZE)) + " sp  " + (open ? "▴" : "▾"));
        summary.setTextSize(13);
        summary.setTextColor(MorpheDialog.sub(activity));
        View row = labelled(activity, "AMA posts", null, summary);
        row.setPadding(0, Math.round(12 * density), 0, Math.round(6 * density));
        row.setClickable(true);
        row.setOnClickListener(v -> toggle.run());
        return row;
    }

    /** Joey's own limits from its Font settings. */
    private static int sizeMax(String key) {
        switch (key) {
            case TITLE_SIZE: return 24;
            case COMMENT_INFO_SIZE:
            case POST_INFO_SIZE: return 16;
            default: return 20;
        }
    }

    private static void stepSize(SharedPreferences prefs, String key, int step, Runnable[] paint) {
        int size = prefs.getInt(key, joeyDefaultSize(key)) + step;
        if (size < SIZE_MIN || size > sizeMax(key)) return;
        prefs.edit().putInt(key, size).putString(KEY_PRESET, PRESET_CUSTOM).apply();
        paint[0].run();
    }

    private static void chooseFont(Activity activity, SharedPreferences prefs, String key, Runnable[] paint) {
        List<String> names = new ArrayList<>(Arrays.asList(SYSTEM, SYSTEM_MEDIUM, SYSTEM_CONDENSED));
        names.addAll(Arrays.asList(JOEY_NAMES));
        names.addAll(fileFonts(activity));
        String current = key == null ? commonFace(prefs) : prefs.getString(key, modernFace(key));

        LinearLayout page = MorpheDialog.page(activity, key == null ? "Font for all text" : "Font", null);
        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        AlertDialog[] shown = new AlertDialog[1];
        for (String name : names) {
            TextView option = MorpheDialog.action(activity, label(activity, name),
                    name.equals(current) ? MorpheDialog.GOLD : MorpheDialog.TEXT);
            option.setGravity(Gravity.CENTER_VERTICAL);
            Typeface preview = resolve(activity, name);
            if (preview != null) option.setTypeface(preview);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = Math.round(8 * density);
            option.setOnClickListener(v -> {
                setFace(prefs, key, name);
                if (shown[0] != null) shown[0].dismiss();
                paint[0].run();
            });
            list.addView(option, lp);
        }
        page.addView(MorpheDialog.scroller(activity, list));
        TextView add = MorpheDialog.action(activity, "Add a font from this device", MorpheDialog.GOLD);
        add.setOnClickListener(v -> {
            if (shown[0] != null) shown[0].dismiss();
            FontFiles.pick(activity, name -> {
                synchronized (FILE_FACES) {
                    FILE_FACES.remove(name);
                }
                setFace(prefs, key, name);
                paint[0].run();
            });
        });
        TextView cancel = MorpheDialog.action(activity, "Cancel", MorpheDialog.SUB);
        cancel.setOnClickListener(v -> {
            if (shown[0] != null) shown[0].dismiss();
        });
        page.addView(MorpheDialog.actions(activity, add, cancel));
        shown[0] = MorpheDialog.show(activity, page);
    }

    /** One role's font, or every role's when [key] is null. */
    private static void setFace(SharedPreferences prefs, String key, String name) {
        SharedPreferences.Editor editor = prefs.edit();
        if (key == null) {
            for (String each : FACE_KEYS) editor.putString(each, name);
        } else {
            editor.putString(key, name);
        }
        editor.putString(KEY_PRESET, PRESET_CUSTOM).apply();
    }

    /** A readable name for a stored font. */
    private static String label(Context context, String name) {
        if (SYSTEM.equals(name)) return "System";
        if (SYSTEM_MEDIUM.equals(name)) return "System medium";
        if (SYSTEM_CONDENSED.equals(name)) return "System condensed";
        for (int i = 0; i < JOEY_NAMES.length; i++) {
            if (JOEY_NAMES[i].equals(name)) return JOEY_LABELS[i];
        }
        if (name == null) return "";
        String stem = name.replaceAll("(?i)\\.(ttf|otf)$", "").replace('_', ' ');
        return stem.replaceAll("(?<=[a-z])(?=[A-Z])", " ").replace('-', ' ').trim();
    }

    /** Joey reads fonts as views are drawn, so the open screens are rebuilt once. */
    private static void changed(Activity activity) {
        sSnapshot = null;
        try {
            ModernUi.refreshLive(activity);
        } catch (Throwable t) {
            Log.w(TAG, "refresh", t);
        }
    }
}
