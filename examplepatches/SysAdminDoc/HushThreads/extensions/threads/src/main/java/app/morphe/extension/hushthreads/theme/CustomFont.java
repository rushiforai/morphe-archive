/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.theme;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.os.CancellationSignal;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.Setting;

/**
 * Threads' text in a font file the person picks (#28).
 *
 * <p>Most of Threads' text never asks for a font itself: its theme names Android's sans-serif
 * families, and the rest draws in Android's default. The families come from the font table Android
 * sets up for each process before the application starts. Right after the extension gets its
 * context, at the start of the application's onCreate, the picked font goes into that table in
 * place of each sans-serif family, at that family's weight and slant, and in place of Android's
 * defaults by style. Android won't let Typeface.DEFAULT, SANS_SERIF or DEFAULT_BOLD change, so the
 * patch points each of Threads' reads of them at {@link #androidDefault} and its two neighbors.
 *
 * <p>Threads loads its own fonts through one repository, by an asset file's name, an Android font
 * family's name or a font resource, and keeps what it loaded. The patch hands each load's result
 * to this class with the name it loaded it by. While the switch is on and a font file is kept, a
 * text font (Threads' own Optimistic and Prism Sans, and Android's sans-serif families) comes back
 * as the picked font, at the weight and slant Threads loaded. Icon and logo fonts stay as they are.
 *
 * <p>The picked file is copied into Threads' own files, so it keeps working after the original is
 * moved or deleted. A variable font gets its weight from its own axis, a fixed one is made bolder
 * or slanted by Android where Threads asks for that.
 *
 * <p>Off, paused, before the settings are ready, with no file kept, a file Android can't load, or a
 * failure in here, and Threads keeps its own font. Threads keeps the fonts it loaded, so a change
 * shows after a restart.
 */
public final class CustomFont {
    /** The kept copy of the picked font, in Threads' files. */
    static final String KEPT = "hushthreads_custom_font";
    /** The picked file's name as its app gave it, beside the copy. */
    static final String KEPT_NAME = "hushthreads_custom_font.name";
    /**
     * The one name a copy in progress had before each pick got a file of its own. Two picks at once
     * wrote into the same file. One left over from then is removed with the next kept font.
     */
    static final String PART = "hushthreads_custom_font.part";
    /** A copy still being written is named like this, unique to its pick, and takes the kept one's place once it loads. */
    static final String PART_PREFIX = "hushthreads_custom_font-";
    static final String PART_SUFFIX = ".part";
    /** A copy older than this is one a stopped process left behind, never one still being written. */
    static final long STALE_PART_MS = 60L * 60 * 1000;
    /** Held while the kept file, its name and what's made from it change, so a pick and a removal take turns. */
    private static final Object FILES = new Object();
    /**
     * Moves on with every change to the kept file. A font made from the file before a change isn't
     * cached after it, so the next ask loads the new file.
     */
    private static volatile int generation;
    /** Larger than any font file people use for text, collections of Chinese, Japanese and Korean included. */
    static final long MAX_BYTES = 64L * 1024 * 1024;
    /** The size a picked file may reach: {@link #MAX_BYTES}, unless a test sets its own. */
    static volatile long maxBytes = MAX_BYTES;

    /** Count label for a font swapped. */
    static final String SWAPPED = "used the picked font";
    /** Count label for Android's sans-serif families put in at Threads' start, one per family. */
    static final String ANDROID_SWAPPED = "put the picked font in Android's font table";
    /** Count label for Android's defaults by style put in at Threads' start. */
    static final String DEFAULTS_SWAPPED = "put the picked font in as Android's default for each style";
    /** Count label for the picked font put in where Threads' code reads Android's default fonts. */
    static final String DEFAULT_READS = "put the picked font in where Threads reads Android's default";
    /** Prefix for a refusal's count label; one label per fixed reason. */
    static final String LEFT_TO_THREADS = "left the font to Threads: ";
    /** Android's sans-serif families couldn't be reached at Threads' start. */
    static final String NO_TABLE = "Android's font table is out of reach";
    /** Android's defaults by style couldn't be reached at Threads' start. */
    static final String NO_DEFAULTS = "Android's defaults by style are out of reach";

    private static final int REGULAR = 400;
    private static final int BOLD = 700;

    /** How a picked file went. */
    public enum Outcome { KEPT, TOO_LARGE, NOT_A_FONT, UNREADABLE }

    /** Makes a typeface from a font file. Android's, unless a test stands in. */
    interface Loader {
        /** The font in [file] at [weight], slanted when [italic], or null when Android can't load it. */
        @Nullable
        Typeface load(File file, int weight, boolean italic);
    }

    static final Loader ANDROID = (file, weight, italic) -> {
        Typeface.Builder builder = new Typeface.Builder(file);
        // A variable font draws the weight itself. A fixed one is left as it is, and
        // Typeface.create below makes it bolder or slanted where it has to.
        if (variable(file)) builder.setFontVariationSettings("'wght' " + weight).setWeight(weight);
        Typeface base = builder.build();
        return base == null ? null : Typeface.create(base, weight, italic);
    };

    static volatile Loader loader = ANDROID;

    /** Android's own fonts in this process: its sans-serif families by name, and its defaults. */
    interface AndroidFonts {
        /** The table Typeface.create(String, int) and a theme's font family names are looked up in. */
        Map<String, Typeface> families() throws ReflectiveOperationException;

        /**
         * Puts the four in as what Typeface.defaultFromStyle answers for each style, which a
         * TextView with no font of its own draws in.
         */
        void defaults(Typeface regular, Typeface bold, Typeface italic, Typeface boldItalic) throws ReflectiveOperationException;
    }

    /**
     * Android's fields, reached by reflection: Android has no call that sets them. Typeface.DEFAULT,
     * SANS_SERIF and DEFAULT_BOLD can't be among them: Android 16 refuses a write to a static final
     * field and keeps setDefault from apps (S25, 2026-11-24), so the patch points each of Threads'
     * reads of those at {@link #androidDefault} and its two neighbors instead.
     */
    static final AndroidFonts ANDROID_FONTS = new AndroidFonts() {
        @SuppressWarnings("unchecked")
        @Override
        public Map<String, Typeface> families() throws ReflectiveOperationException {
            Field table = Typeface.class.getDeclaredField("sSystemFontMap");
            table.setAccessible(true);
            return (Map<String, Typeface>) table.get(null);
        }

        @Override
        public void defaults(Typeface regular, Typeface bold, Typeface italic, Typeface boldItalic)
                throws ReflectiveOperationException {
            Field byStyle = Typeface.class.getDeclaredField("sDefaults");
            byStyle.setAccessible(true);
            Typeface[] styles = (Typeface[]) byStyle.get(null);
            if (styles == null) throw new NoSuchFieldException("sDefaults is empty");
            Typeface[] own = {regular, bold, italic, boldItalic};
            System.arraycopy(own, 0, styles, 0, Math.min(styles.length, own.length));
        }
    };

    static volatile AndroidFonts androidFonts = ANDROID_FONTS;

    /** The picked font at each weight and slant asked for, by weight * 2 plus one when slanted. */
    private static final Map<Integer, Typeface> made = new ConcurrentHashMap<>();
    /** The kept file wouldn't load, so it isn't tried again for every font Threads asks for. */
    private static volatile boolean unusable;

    /*
     * What Threads' code reads in place of Typeface.DEFAULT, SANS_SERIF and DEFAULT_BOLD: the patch
     * points each of its reads of those at these. Compose draws text with no font family of its own
     * in Typeface.DEFAULT, and Android won't let that field change. Android's own until Threads'
     * start puts the picked font in, and for the whole run when it doesn't.
     */
    public static volatile Typeface androidDefault = Typeface.DEFAULT;
    public static volatile Typeface androidSansSerif = Typeface.SANS_SERIF;
    public static volatile Typeface androidDefaultBold = Typeface.DEFAULT_BOLD;
    @Nullable
    private static volatile String lastLogged;

    private CustomFont() { }

    /**
     * At the start of Threads' application onCreate, right after the extension gets its context and
     * before Threads draws any text. Puts the picked font in Android's font table and defaults while
     * the switch is on and a font file is kept. Never throws.
     */
    public static void onThreadsStart(@Nullable Context context) {
        try {
            HookStatus.invoked(FamilyNames.CUSTOM_FONT);
            String off = offBecause();
            Typeface regular = off == null ? picked(REGULAR, false) : null;
            Typeface bold = regular != null ? picked(BOLD, false) : null;
            Typeface italic = bold != null ? picked(REGULAR, true) : null;
            Typeface boldItalic = italic != null ? picked(BOLD, true) : null;
            if (off == null && boldItalic == null) off = unusable ? "the font file won't load" : "no font file picked";
            if (off != null) {
                HookStatus.counted(FamilyNames.CUSTOM_FONT, LEFT_TO_THREADS + off);
                log(off);
                return;
            }
            androidDefault = regular;
            androidSansSerif = regular;
            androidDefaultBold = bold;
            HookStatus.counted(FamilyNames.CUSTOM_FONT, DEFAULT_READS);
            int families = 0;
            try {
                families = replaceTextFamilies(androidFonts.families());
                if (families > 0) HookStatus.counted(FamilyNames.CUSTOM_FONT, ANDROID_SWAPPED, families);
            } catch (ReflectiveOperationException | RuntimeException unreachable) {
                HookStatus.counted(FamilyNames.CUSTOM_FONT, LEFT_TO_THREADS + NO_TABLE);
                Logger.printInfo(() -> "Custom font: " + NO_TABLE + ", " + unreachable.getClass().getSimpleName());
            }
            try {
                androidFonts.defaults(regular, bold, italic, boldItalic);
                HookStatus.counted(FamilyNames.CUSTOM_FONT, DEFAULTS_SWAPPED);
            } catch (ReflectiveOperationException | RuntimeException unreachable) {
                HookStatus.counted(FamilyNames.CUSTOM_FONT, LEFT_TO_THREADS + NO_DEFAULTS);
                Logger.printInfo(() -> "Custom font: " + NO_DEFAULTS + ", " + unreachable.getClass().getSimpleName());
            }
            int swapped = families;
            Logger.printDebug(() -> "Custom font: put in for " + swapped + " of Android's sans-serif families");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.CUSTOM_FONT, "custom font at start", failure);
        }
    }

    /**
     * Puts the picked font in place of each text font of [families], at the weight and slant of the
     * one it replaces, and returns how many. Every one is loaded before the first goes in, so a file
     * that won't load leaves the table as it was. Only names already there are written, so the
     * table never grows under a thread reading it.
     */
    static int replaceTextFamilies(Map<String, Typeface> families) {
        Map<String, Typeface> own = new LinkedHashMap<>();
        for (String name : new ArrayList<>(families.keySet())) {
            if (!isTextFont(name)) continue;
            Typeface typeface = picked(families.get(name));
            if (typeface == null) return 0;
            own.put(name, typeface);
        }
        for (Map.Entry<String, Typeface> entry : own.entrySet()) families.put(entry.getKey(), entry.getValue());
        return own.size();
    }

    /** After Threads loads the asset font [name] into [loaded]. Never throws. */
    public static Typeface assetFont(@Nullable Typeface loaded, @Nullable String name) {
        try {
            return swap(loaded, name);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.CUSTOM_FONT, "custom font", failure);
            return loaded;
        }
    }

    /**
     * Android's font family [name] at [style], in place of Threads' own call for it: 460 loads it
     * over the register that held the name, so nothing after the call can say what was asked for.
     * Android's own load runs first and is all that can throw.
     */
    public static Typeface systemFont(@Nullable String name, int style) {
        Typeface loaded = Typeface.create(name, style);
        try {
            return swap(loaded, name);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.CUSTOM_FONT, "custom font", failure);
            return loaded;
        }
    }

    /** After Threads loads the font resource [id] into [loaded]. Never throws. */
    public static Typeface resourceFont(@Nullable Typeface loaded, int id) {
        try {
            Context context = Utils.getContext();
            String name = null;
            if (context != null) {
                try {
                    name = context.getResources().getResourceEntryName(id);
                } catch (Resources.NotFoundException unknown) {
                    // Not one of Threads' resources, so not one of its text fonts.
                }
            }
            return swap(loaded, name);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.CUSTOM_FONT, "custom font", failure);
            return loaded;
        }
    }

    private static Typeface swap(@Nullable Typeface loaded, @Nullable String name) {
        HookStatus.invoked(FamilyNames.CUSTOM_FONT);
        String off = offBecause();
        if (off == null && !isTextFont(name)) off = "not a text font";
        Typeface own = null;
        if (off == null) {
            own = picked(loaded);
            if (own == null) off = unusable ? "the font file won't load" : "no font file picked";
        }
        HookStatus.counted(FamilyNames.CUSTOM_FONT, off == null ? SWAPPED : LEFT_TO_THREADS + off);
        log(off);
        return own != null ? own : loaded;
    }

    /** Why the switch doesn't apply now, or null when it's on. Reads no setting before they're ready. */
    @Nullable
    private static String offBecause() {
        if (!Utils.settingsReady()) return "settings not ready";
        if (!Settings.CUSTOM_FONT.get()) return Setting.isPaused() ? "HushThreads paused" : "switch off";
        return null;
    }

    /**
     * Whether [name] is a font Threads sets text in: its own Optimistic and Prism Sans (IGUI is
     * Prism Sans' file name), and Android's sans-serif families. Icon fonts, logo fonts and the
     * others aren't.
     */
    static boolean isTextFont(@Nullable String name) {
        if (name == null) return false;
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.startsWith("sans-serif") || lower.contains("optimistic") || lower.startsWith("igui")
                || lower.startsWith("prism");
    }

    /** The picked font at [loaded]'s weight and slant, or null when none is kept or it won't load. */
    @Nullable
    private static Typeface picked(@Nullable Typeface loaded) {
        return picked(loaded != null ? loaded.getWeight() : REGULAR, loaded != null && loaded.isItalic());
    }

    /** The picked font at [weight], slanted when [italic], or null when none is kept or it won't load. */
    @Nullable
    private static Typeface picked(int weight, boolean italic) {
        if (unusable) return null;
        // Typeface.create takes 1 to 1000 and throws on anything else.
        if (weight < 1 || weight > 1000) weight = REGULAR;
        int key = weight * 2 + (italic ? 1 : 0);
        Typeface ready = made.get(key);
        if (ready != null) return ready;
        Context context = Utils.getContext();
        if (context == null) return null;
        File file = new File(context.getFilesDir(), KEPT);
        if (!file.isFile()) return null;
        int before = generation;
        Typeface typeface = loader.load(file, weight, italic);
        // A pick or a removal while this loaded has already cleared the cache. What this made
        // is from the file before it, so it's handed back for this one ask and never kept.
        synchronized (FILES) {
            if (generation == before) {
                if (typeface == null) unusable = true;
                else made.put(key, typeface);
            }
        }
        return typeface;
    }

    /**
     * Whether the font in [file] has a weight axis of its own: its table list names "fvar". A
     * collection's first font is the one Android loads, so that's the one read.
     */
    static boolean variable(File file) {
        try (RandomAccessFile font = new RandomAccessFile(file, "r")) {
            long start = 0;
            if (font.length() < 12) return false;
            if (font.readInt() == 0x74746366) { // "ttcf"
                font.seek(12);
                start = font.readInt() & 0xffffffffL;
            }
            font.seek(start + 4);
            int tables = font.readUnsignedShort();
            for (int index = 0; index < tables; index++) {
                font.seek(start + 12 + 16L * index);
                if (font.readInt() == 0x66766172) return true; // "fvar"
            }
            return false;
        } catch (IOException | RuntimeException unreadable) {
            return false;
        }
    }

    /**
     * Copies a picked font from [in] into Threads' files under [name], in place of any kept one, once
     * Android loads it. Nothing changes when it's too large, isn't a font, can't be read, or
     * [cancel] is cancelled before it's kept, which the copy checks between reads. Each pick copies
     * into a file of its own, and the swap into the kept one's place takes turns with another
     * pick's and with {@link #remove}. Never on the main thread.
     */
    public static Outcome keep(Context context, InputStream in, @Nullable String name, CancellationSignal cancel) {
        File folder = context.getFilesDir();
        File part = null;
        try {
            part = File.createTempFile(PART_PREFIX, PART_SUFFIX, folder);
            long total = 0;
            boolean cancelled = false;
            // Closed before anything deletes it: Windows, where the tests run, keeps an open file.
            try (OutputStream out = new FileOutputStream(part)) {
                byte[] buffer = new byte[64 * 1024];
                while (true) {
                    if (cancel.isCanceled()) {
                        cancelled = true;
                        break;
                    }
                    int read = in.read(buffer);
                    if (read == -1) break;
                    total += read;
                    if (total > maxBytes) break;
                    out.write(buffer, 0, read);
                }
            }
            if (cancelled) return dropped(part, Outcome.UNREADABLE);
            if (total > maxBytes) return dropped(part, Outcome.TOO_LARGE);
            if (loader.load(part, 400, false) == null) return dropped(part, Outcome.NOT_A_FONT);
            synchronized (FILES) {
                if (cancel.isCanceled()) return dropped(part, Outcome.UNREADABLE);
                File kept = new File(folder, KEPT);
                if (!part.renameTo(kept) && !(kept.delete() && part.renameTo(kept))) return dropped(part, Outcome.UNREADABLE);
                part = null;
                writeName(folder, name);
                changed();
            }
        } catch (IOException | RuntimeException failure) {
            Logger.printInfo(() -> "Font file not copied: " + failure.getClass().getSimpleName());
            return part == null ? Outcome.UNREADABLE : dropped(part, Outcome.UNREADABLE);
        }
        clearStaleParts(folder);
        Logger.printDebug(() -> "Custom font: a new font file is kept");
        return Outcome.KEPT;
    }

    /** Writes [name] beside the kept font, or removes the old one when there's none. Under {@link #FILES}. */
    private static void writeName(File folder, @Nullable String name) {
        File label = new File(folder, KEPT_NAME);
        if (name == null || name.trim().isEmpty()) {
            //noinspection ResultOfMethodCallIgnored
            label.delete();
            return;
        }
        try (OutputStream out = new FileOutputStream(label)) {
            out.write(name.trim().getBytes(StandardCharsets.UTF_8));
        } catch (IOException failure) {
            // The font is kept all the same; its row names it generically.
            //noinspection ResultOfMethodCallIgnored
            label.delete();
        }
    }

    /** The kept file changed: nothing made from the one before is used again. Under {@link #FILES}. */
    private static void changed() {
        generation++;
        made.clear();
        unusable = false;
    }

    /**
     * Removes copies a stopped process left behind: the old fixed name, and unique ones over an hour
     * old. A pick still copying wrote its file moments ago, so it stays.
     */
    private static void clearStaleParts(File folder) {
        File[] files = folder.listFiles();
        if (files == null) return;
        long cutoff = System.currentTimeMillis() - STALE_PART_MS;
        for (File file : files) {
            String name = file.getName();
            boolean stale = name.equals(PART)
                    || (name.startsWith(PART_PREFIX) && name.endsWith(PART_SUFFIX) && file.lastModified() < cutoff);
            //noinspection ResultOfMethodCallIgnored
            if (stale) file.delete();
        }
    }

    /**
     * Lets go of the kept font and its name, so Threads keeps its own font from the next start.
     * Answers false when the kept copy couldn't be deleted, and then nothing changed. Every read of
     * the file closes it before returning, so nothing here still holds it open. Takes turns with a
     * pick's swap, so the two never leave a name without its font or the other way round.
     */
    public static boolean remove(Context context) {
        File folder = context.getFilesDir();
        File kept = new File(folder, KEPT);
        synchronized (FILES) {
            if (kept.exists() && !kept.delete()) return false;
            //noinspection ResultOfMethodCallIgnored
            new File(folder, KEPT_NAME).delete();
            changed();
        }
        Logger.printDebug(() -> "Custom font: the kept font file is removed");
        return true;
    }

    private static Outcome dropped(File part, Outcome outcome) {
        //noinspection ResultOfMethodCallIgnored
        part.delete();
        return outcome;
    }

    /**
     * The kept font's name as its app gave it, an empty string for a kept font with no name, or
     * null when none is kept.
     */
    @Nullable
    public static String keptName(Context context) {
        File folder = context.getFilesDir();
        if (!new File(folder, KEPT).isFile()) return null;
        File label = new File(folder, KEPT_NAME);
        if (!label.isFile() || label.length() > 4096) return "";
        try (InputStream in = new FileInputStream(label)) {
            byte[] bytes = new byte[(int) label.length()];
            int at = 0;
            for (int read; at < bytes.length && (read = in.read(bytes, at, bytes.length - at)) != -1; ) at += read;
            return new String(bytes, 0, at, StandardCharsets.UTF_8);
        } catch (IOException failure) {
            return "";
        }
    }

    private static void log(@Nullable String off) {
        String outcome = off == null ? "swapped" : "left to Threads, " + off;
        if (outcome.equals(lastLogged)) return;
        lastLogged = outcome;
        Logger.printDebug(() -> "Custom font: " + outcome);
    }

    /** Forgets every font made and puts Android's loader back. Tests only. */
    static void forget() {
        synchronized (FILES) {
            changed();
        }
        androidDefault = Typeface.DEFAULT;
        androidSansSerif = Typeface.SANS_SERIF;
        androidDefaultBold = Typeface.DEFAULT_BOLD;
        lastLogged = null;
        loader = ANDROID;
        androidFonts = ANDROID_FONTS;
    }
}
