package app.hushmessenger.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Matrix;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.View;
import java.io.File;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * #129: words or a picture of your own at the top of the chat list, in place of Messenger's "messenger" wordmark. The
 * wordmark's component hands its drawable to {@link #dress} right after loading it, and scales whatever comes back to
 * its slot the way it scales the wordmark. So the words or picture keep the wordmark's own height, and inside it take
 * the height and place of its letters. Words take the wordmark's colors as drawn, its gradient and its dark mode tint
 * included. A picture keeps its own colors and takes the place of the words when both are
 * there. Off, Pause, safe mode, blank words with no picture and every failure keep the wordmark. #266 adds Center it and
 * a color of your own, which work on the wordmark too.
 *
 * <p>Messenger's wordmark is a picture fetched after the header asks for it (586's {@code AppRedrawableDrawable}), so it
 * draws nothing when it's handed over and its look can't be read yet. The mark then waits on it, see {@link Mark}.
 */
public final class HomeHeader {
    static final String KEY = "home_header";
    /** The words as typed. {@link #clean} decides what shows. */
    static final String TEXT = "home_header_text";
    /** The most characters the header takes. */
    static final int MAX_LENGTH = 30;
    /** The copy of the picked picture, in Messenger's files. */
    static final String PICTURE = "hushmessenger-home-header.png";
    /** #212: the copy of a font file picked for the words alone, in Messenger's files beside Use your own font's. */
    static final String FONT = "hushmessenger-home-header-font";
    /** The picked font file's name as its provider gave it. Empty or missing: the words draw in bold sans. */
    static final String FONT_NAME = "home_header_font_name";
    /** The words' height when the wordmark gives none, in dp. */
    static final int FALLBACK_HEIGHT_DP = 24;
    /** The widest the header gets, as a share of the screen's width. Wider words get smaller. */
    static final float MAX_WIDTH_SHARE = 0.55f;
    /** #266: centers the header across the screen, the wordmark included. A switch under this one. */
    static final String CENTER = "home_header_center";
    /** #266: the color picked for the wordmark or the words, as an int. Missing keeps their own colors. */
    static final String COLOR = "home_header_color";
    /** The widest a centered header gets, narrower so it clears the buttons at the end of the bar. */
    static final float CENTERED_WIDTH_SHARE = 0.45f;
    /** Messenger's blue, for words when the wordmark has no color to take. */
    static final int MESSENGER_BLUE = 0xff0866ff;
    /** Where Messenger's letters sit in its wordmark, as shares of its height, for a mark made before it has loaded. */
    static final float DEFAULT_TOP = 0.375f, DEFAULT_BOTTOM = 0.76f;
    /** The most times a mark reads a wordmark that's still loading, so one that never loads can't keep it redrawing. */
    static final int MAX_SAMPLES = 16;

    /**
     * The mark made for each wordmark, kept while its settings stay the same, so a render hands back the same drawable.
     * Held weakly: a mark holds its wordmark, and a value that holds its key would keep both for good.
     */
    private static final Map<Drawable, WeakReference<Drawable>> marks = new WeakHashMap<>();
    private static final Map<Drawable, String> signatures = new WeakHashMap<>();
    /** The picture read last, with the file's time and size when it was read. */
    private static Bitmap picture;
    private static long pictureModified = -1, pictureLength = -1;
    /** The font file read last, null when it didn't load, with the file's time and size when it was read. */
    private static Typeface font;
    private static long fontModified = -1, fontLength = -1;
    private static final java.util.concurrent.atomic.AtomicBoolean WARMING = new java.util.concurrent.atomic.AtomicBoolean();

    private HomeHeader() { }

    /**
     * The wordmark Messenger just loaded, or your words or picture in its place, in Chat folders' wrapper while that's on
     * (#425), so a shown folder's name can take the place. Never throws.
     */
    public static Drawable dress(Drawable wordmark) {
        if (wordmark == null) return null;
        return ChatFolders.header(own(wordmark), wordmark);
    }

    /** The wordmark, or your words or picture in its place. Never throws. */
    private static Drawable own(Drawable wordmark) {
        try {
            if (!Settings.wouldUse(KEY)) return wordmark;
            Context context = Settings.appContext;
            String signature = signature(context);
            if (signature == null) return wordmark;
            synchronized (marks) {
                WeakReference<Drawable> made = marks.get(wordmark);
                Drawable mark = made == null ? null : made.get();
                if (mark == null || !signature.equals(signatures.get(wordmark))) {
                    mark = make(wordmark, context, signature);
                    if (mark == null) return wordmark;
                    marks.put(wordmark, new WeakReference<>(mark));
                    signatures.put(wordmark, signature);
                }
                Settings.activeAt.put(KEY, System.currentTimeMillis());
                return mark;
            }
        } catch (RuntimeException | OutOfMemoryError error) {
            Settings.hookFailed(KEY, "Can't put your home header in", error);
            return wordmark;
        }
    }

    /**
     * What the header shows, as one line for the restart row and the mark cache: the picture's time and size, else the
     * cleaned words and the picked font file's time and size, each followed by Center it and the color. With neither,
     * Messenger's wordmark centered or colored, and null when it's left as it is.
     */
    static String signature(Context context) {
        String center = centered() ? "\ncenter" : "";
        Integer color = color();
        String styled = center + (color == null ? "" : "\ncolor\n" + ThemeFile.hex(color));
        File copy = context == null ? null : file(context);
        // A picture keeps its own colors, so only Center it changes how it shows.
        if (copy != null && copy.isFile()) return "picture\n" + copy.lastModified() + "\n" + copy.length() + center;
        SharedPreferences prefs = Settings.preferences;
        String words = clean(prefs == null ? null : prefs.getString(TEXT, ""));
        if (words.isEmpty()) return styled.isEmpty() ? null : "wordmark" + styled;
        // The words never hold a line break, so the font's part can't run into them.
        File face = picked(context);
        return "text\n" + words + (face == null ? "" : "\nfont\n" + face.lastModified() + "\n" + face.length()) + styled;
    }

    /** Whether Center it is on. */
    static boolean centered() {
        SharedPreferences prefs = Settings.preferences;
        return prefs != null && prefs.getBoolean(CENTER, false);
    }

    /** The picked color, opaque, or null for the wordmark's or the words' own. */
    static Integer color() {
        SharedPreferences prefs = Settings.preferences;
        if (prefs == null || !prefs.contains(COLOR)) return null;
        try {
            return prefs.getInt(COLOR, 0) | 0xff000000;
        } catch (ClassCastException wrong) {
            return null;
        }
    }

    /** What a restart would show, for the restart row: nothing while the switch is off, paused or in safe mode. */
    static String inUse(Context context) {
        if (!Settings.wouldUse(KEY)) return "";
        String signature = signature(context);
        return signature == null ? "" : signature;
    }

    static File file(Context context) {
        return new File(context.getFilesDir(), PICTURE);
    }

    /** Where the words' font file is kept. Tests get a folder of their own, the way Use your own font's do. */
    static File fontFile(Context context) {
        File folder = FontFile.testFolder;
        return new File(folder != null ? folder : context.getFilesDir(), FONT);
    }

    /** The words' font file when one is picked and its copy is there, else null. */
    static File picked(Context context) {
        SharedPreferences prefs = Settings.preferences;
        if (context == null || prefs == null || prefs.getString(FONT_NAME, "").isEmpty()) return null;
        File copy = fontFile(context);
        return copy.isFile() ? copy : null;
    }

    /**
     * The picked font for the words, read again only when the file changed. Null when none is picked or the file won't
     * load, so the words draw in bold sans as they always have. Only the words use it. Holds marks' lock.
     */
    static Typeface typeface(Context context) {
        File copy = picked(context);
        if (copy == null) return null;
        long modified = copy.lastModified(), length = copy.length();
        if (modified == fontModified && length == fontLength) return font;
        Typeface read;
        try {
            read = new Typeface.Builder(copy).build();
        } catch (RuntimeException unreadable) {
            read = null;
        }
        if (read == null) android.util.Log.w("HushMessenger", "The home header font won't load, so the words stay in bold sans");
        font = read;
        fontModified = modified;
        fontLength = length;
        return read;
    }

    private static Drawable make(Drawable wordmark, Context context, String signature) {
        boolean centered = centered();
        Integer color = color();
        if (signature.startsWith("wordmark")) return new WordmarkMark(wordmark, color, centered);
        int height = wordmark.getIntrinsicHeight();
        if (height <= 0) height = Math.round(FALLBACK_HEIGHT_DP * Resources.getSystem().getDisplayMetrics().density);
        int maxWidth = Math.round(Resources.getSystem().getDisplayMetrics().widthPixels * (centered ? CENTERED_WIDTH_SHARE : MAX_WIDTH_SHARE));
        Look look = look(wordmark);
        Mark mark;
        if (signature.startsWith("picture\n")) {
            Bitmap shown = load(file(context));
            SharedPreferences prefs = Settings.preferences;
            String words = clean(prefs == null ? null : prefs.getString(TEXT, ""));
            // A copy that won't decode leaves the words, if there are any, else the wordmark as styled.
            if (shown != null) mark = new PictureMark(shown, height, maxWidth, look, wordmark);
            else if (!words.isEmpty()) mark = new TextMark(words, height, maxWidth, look, wordmark, typeface(context), color);
            else return centered || color != null ? new WordmarkMark(wordmark, color, centered) : null;
        } else {
            String words = signature.substring(5);
            int end = words.indexOf('\n');
            mark = new TextMark(end < 0 ? words : words.substring(0, end), height, maxWidth, look, wordmark, typeface(context), color);
        }
        mark.centered = centered;
        return mark;
    }

    /** The saved picture, read again only when the file changed. Null when it's gone or won't decode. Holds marks' lock. */
    private static Bitmap load(File copy) {
        long modified = copy.lastModified(), length = copy.length();
        if (picture != null && modified == pictureModified && length == pictureLength) return picture;
        Bitmap read = decode(copy);
        if (read == null) {
            android.util.Log.w("HushMessenger", "The home header picture won't decode, so the words or wordmark stay");
            return null;
        }
        picture = read;
        pictureModified = modified;
        pictureLength = length;
        return read;
    }

    /** The picture in [copy], or null. The bytes are read and the file closed first, so removing it never waits on a decoder. */
    private static Bitmap decode(File copy) {
        try {
            byte[] bytes = java.nio.file.Files.readAllBytes(copy.toPath());
            Bitmap read = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            return read == null || read.getWidth() <= 0 || read.getHeight() <= 0 ? null : read;
        } catch (java.io.IOException | RuntimeException unreadable) {
            return null;
        }
    }

    /**
     * Decodes the saved picture on a worker, so the chat list's first header doesn't wait on it. HostScreens starts it
     * once CrashGuard has run. A picture that won't decode is left for the render, which says so and keeps the words.
     */
    static void warmUp() {
        if (!WARMING.compareAndSet(false, true)) return;
        Thread worker = new Thread(() -> {
            try {
                warm();
            } catch (RuntimeException | OutOfMemoryError | LinkageError error) {
                android.util.Log.w("HushMessenger", "home_header: couldn't read the picture ahead of time: " + error.getClass().getSimpleName());
            }
        }, "HushMessengerHeader");
        worker.setDaemon(true);
        worker.start();
    }

    /** The warm-up's read, only while the switch is in effect. A pick or a remove while it reads wins. */
    static void warm() {
        Context context = Settings.appContext;
        if (context == null || !Settings.wouldUse(KEY)) return;
        File copy = file(context);
        long modified = copy.lastModified(), length = copy.length();
        if (!copy.isFile()) return;
        Bitmap read = decode(copy);
        if (read == null) return;
        synchronized (marks) {
            if (picture != null || copy.lastModified() != modified || copy.length() != length) return;
            picture = read;
            pictureModified = modified;
            pictureLength = length;
        }
    }

    /** The copy changed or went. Marks made from it go too, so the next render reads the file again. */
    static void forget() {
        synchronized (marks) {
            picture = null;
            pictureModified = pictureLength = -1;
            font = null;
            fontModified = fontLength = -1;
            marks.clear();
            signatures.clear();
        }
    }

    /**
     * The words the header shows for [typed]: one line, without control or invisible formatting characters, trimmed, and
     * at most {@link #MAX_LENGTH} characters. Empty keeps the wordmark.
     */
    static String clean(String typed) {
        if (typed == null) return "";
        StringBuilder line = new StringBuilder();
        boolean space = false;
        int count = 0;
        for (int at = 0; at < typed.length() && count < MAX_LENGTH; ) {
            int point = typed.codePointAt(at);
            at += Character.charCount(point);
            int type = Character.getType(point);
            if (Character.isWhitespace(point) || Character.isSpaceChar(point)) {
                space = line.length() > 0;
                continue;
            }
            if (type == Character.CONTROL || type == Character.FORMAT || type == Character.UNASSIGNED
                    || type == Character.PRIVATE_USE || type == Character.SURROGATE) continue;
            if (space) {
                // A space needs room for the character after it, so the words never end on one.
                if (count + 1 >= MAX_LENGTH) break;
                line.append(' ');
                count++;
                space = false;
            }
            line.appendCodePoint(point);
            count++;
        }
        return line.toString();
    }

    /**
     * How the wordmark looks where it's drawn: its colors, and the band of its height its letters fill. Messenger's
     * wordmark leaves room above and below its letters, so words or a picture sized to the whole drawable come out far
     * bigger than the wordmark ever looks.
     */
    static final class Look {
        static final Look WHOLE = new Look(new int[] {MESSENGER_BLUE}, 0f, 1f, 0f);
        /** Messenger's letters' place with no color known yet, so words draw nothing until the wordmark loads. */
        static final Look DEFAULT = new Look(null, DEFAULT_TOP, DEFAULT_BOTTOM, 0f);
        /** One color, or three for a gradient. Null when it isn't known yet. */
        final int[] colors;
        /** The top and bottom of the letters, as shares of the wordmark's height. */
        final float top, bottom;
        /** The space before the letters, in the wordmark's own pixels. */
        final float start;
        /** Where the letters end, in the wordmark's own pixels, or -1 when it isn't known. */
        final float end;

        Look(int[] colors, float top, float bottom, float start) {
            this(colors, top, bottom, start, -1f);
        }

        Look(int[] colors, float top, float bottom, float start, float end) {
            this.colors = colors;
            this.top = top;
            this.bottom = bottom;
            this.start = start;
            this.end = end;
        }
    }

    /**
     * The wordmark's look, drawn small from a copy of it so the one on screen is never touched. The copy takes the
     * wordmark's color filter, the one Messenger tints it with in dark mode, so the colors are the ones on screen. Colors
     * come from its left, middle and right thirds: one when the thirds match, three for a gradient when they don't.
     * Messenger's blue and the whole height when it has no size to draw at. Null when it has a size but nothing in it
     * is solid enough to read, the way Messenger's wordmark is until its picture arrives.
     */
    static Look look(Drawable wordmark) {
        int width = wordmark.getIntrinsicWidth(), height = wordmark.getIntrinsicHeight();
        if (width <= 0 || height <= 0) return Look.WHOLE;
        float scale = Math.min(1f, 48f / height);
        int w = Math.max(3, Math.round(width * scale)), h = Math.max(1, Math.round(height * scale));
        Drawable.ConstantState state = wordmark.getConstantState();
        Drawable copy = state == null ? null : state.newDrawable();
        Drawable drawn = copy != null ? copy.mutate() : wordmark;
        if (drawn != wordmark) drawn.setColorFilter(wordmark.getColorFilter());
        Rect kept = new Rect(drawn.getBounds());
        Bitmap sample = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        try {
            drawn.setBounds(0, 0, w, h);
            drawn.draw(new Canvas(sample));
            int[] pixels = new int[w * h];
            sample.getPixels(pixels, 0, w, 0, 0, w, h);
            long[][] sums = new long[3][4];
            int top = h, bottom = -1, start = w, end = -1;
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int pixel = pixels[y * w + x];
                    if (Color.alpha(pixel) < 160) continue;
                    long[] third = sums[Math.min(2, x * 3 / w)];
                    third[0] += Color.red(pixel);
                    third[1] += Color.green(pixel);
                    third[2] += Color.blue(pixel);
                    third[3]++;
                    top = Math.min(top, y);
                    bottom = y;
                    start = Math.min(start, x);
                    end = Math.max(end, x);
                }
            }
            long[] all = new long[4];
            for (long[] third : sums) for (int i = 0; i < 4; i++) all[i] += third[i];
            if (all[3] == 0) return null;
            int whole = average(all, all);
            int left = average(sums[0], all), middle = average(sums[1], all), right = average(sums[2], all);
            int[] colors = apart(left, right) || apart(left, middle) || apart(middle, right) ? new int[] {left, middle, right} : new int[] {whole};
            return new Look(colors, top / (float) h, (bottom + 1) / (float) h, start * width / (float) w, (end + 1) * width / (float) w);
        } finally {
            if (drawn == wordmark) wordmark.setBounds(kept);
            sample.recycle();
        }
    }

    /**
     * The look to draw with while the wordmark loads: the color its filter paints everything, which is how Messenger
     * tints it in dark mode, where Messenger's letters sit. Without a filter the color isn't known, so words wait and
     * show nothing meanwhile, just as Messenger shows nothing there until its picture arrives.
     */
    static Look provisional(Drawable wordmark) {
        ColorFilter filter = wordmark.getColorFilter();
        if (filter == null) return Look.DEFAULT;
        Bitmap dot = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        try {
            Paint white = new Paint();
            white.setColor(Color.WHITE);
            white.setColorFilter(filter);
            new Canvas(dot).drawRect(0, 0, 1, 1, white);
            int color = dot.getPixel(0, 0);
            if (Color.alpha(color) < 160) return Look.DEFAULT;
            return new Look(new int[] {color | 0xff000000}, DEFAULT_TOP, DEFAULT_BOTTOM, 0f);
        } finally {
            dot.recycle();
        }
    }

    /** The opaque average of [sum], or of [fallback] when [sum] counted no pixels. */
    private static int average(long[] sum, long[] fallback) {
        long[] used = sum[3] == 0 ? fallback : sum;
        return Color.rgb((int) (used[0] / used[3]), (int) (used[1] / used[3]), (int) (used[2] / used[3]));
    }

    /** Whether two colors differ enough to read as a gradient, not as the same color drawn smooth. */
    static boolean apart(int one, int two) {
        return Math.abs(Color.red(one) - Color.red(two)) + Math.abs(Color.green(one) - Color.green(two))
            + Math.abs(Color.blue(one) - Color.blue(two)) > 48;
    }

    /**
     * Where a mark sits in bounds the header gives it: its whole slot scaled to fit, centered. Both marks keep the
     * wordmark's height as their own, so the header scales them the way it scales the wordmark.
     */
    private static RectF fitted(Rect bounds, int width, int height, RectF into) {
        float scale = Math.min(bounds.width() / (float) width, bounds.height() / (float) height);
        float halfWidth = width * scale / 2f, halfHeight = height * scale / 2f;
        into.set(bounds.exactCenterX() - halfWidth, bounds.exactCenterY() - halfHeight,
            bounds.exactCenterX() + halfWidth, bounds.exactCenterY() + halfHeight);
        return into;
    }

    /**
     * #266: how far to move what's drawn from [left] to [right], in the canvas's units, so its middle sits in the middle of
     * the screen. The header lays the wordmark out at the start of the bar and draws it in the view it's mounted on, so
     * that view's place in the window and the canvas's own transform give where the drawing lands. Zero when the
     * drawable isn't on a view that's laid out yet.
     */
    static float centerShift(Drawable drawn, Canvas canvas, float left, float right) {
        View host = host(drawn);
        if (host == null || right <= left) return 0f;
        int across = host.getRootView().getWidth();
        if (across <= 0) return 0f;
        int[] at = new int[2];
        host.getLocationInWindow(at);
        float[] ends = {left, 0f, right, 0f};
        @SuppressWarnings("deprecation") Matrix transform = canvas.getMatrix();
        transform.mapPoints(ends);
        float scale = (ends[2] - ends[0]) / (right - left);
        if (!(scale > 0f)) return 0f;
        float middle = at[0] + (ends[0] + ends[2]) / 2f;
        return (across / 2f - middle) / scale;
    }

    /** The view [drawn] is drawn on, through any drawables wrapped around it, or null. */
    static View host(Drawable drawn) {
        Drawable.Callback callback = drawn.getCallback();
        for (int depth = 0; depth < 8 && callback instanceof Drawable; depth++) callback = ((Drawable) callback).getCallback();
        return callback instanceof View ? (View) callback : null;
    }

    /**
     * What the header shows in the wordmark's place, in a slot as tall as the wordmark. One made while the wordmark is
     * still loading waits on it as its callback: it draws with a guessed look, reads the wordmark again each time it
     * says it changed, and takes its letters' height and place once they're there. It keeps the width it was made
     * with, since the header has measured it by then, so what it shows gets smaller rather than wider.
     */
    abstract static class Mark extends Drawable implements Drawable.Callback {
        final int height;
        int width;
        /** #266: drawn in the middle of the screen rather than at the start of the bar. */
        boolean centered;
        /** Where what's shown starts and ends in the slot, before the header scales it. {@link #lay} sets both. */
        float shownStart, shownEnd;
        private final RectF whole = new RectF();
        /** The wordmark while its look is still unknown, null once it's read. */
        private volatile Drawable waiting;
        private volatile boolean stale = true;
        private boolean sampling;
        private int samples;

        Mark(int height, Drawable waiting) {
            this.height = height;
            this.waiting = waiting;
            if (waiting != null) waiting.setCallback(this);
        }

        /** Lays the mark out to [look] in at most [maxWidth], and gives the width that takes. */
        abstract int lay(Look look, int maxWidth);

        abstract void drawMark(Canvas canvas);

        /** Whether the wordmark's look is still unknown. */
        final boolean waiting() { return waiting != null; }

        @Override public final void draw(Canvas canvas) {
            Drawable wordmark = waiting;
            if (wordmark != null && stale && samples < MAX_SAMPLES) {
                stale = false;
                samples++;
                settle(wordmark);
            }
            if (!centered) {
                drawMark(canvas);
                return;
            }
            fitted(getBounds(), width, height, whole);
            float scale = whole.height() / height;
            int saved = canvas.save();
            canvas.translate(centerShift(this, canvas, whole.left + shownStart * scale, whole.left + shownEnd * scale), 0f);
            drawMark(canvas);
            canvas.restoreToCount(saved);
        }

        private void settle(Drawable wordmark) {
            Look found;
            sampling = true;
            try {
                found = look(wordmark);
            } finally {
                sampling = false;
            }
            if (found == null) return;
            waiting = null;
            wordmark.setCallback(null);
            lay(found, width);
            android.util.Log.i("HushMessenger", "home_header: the wordmark loaded, its letters fill " + found.top + " to " + found.bottom + " of its height");
        }

        /** The wordmark changed, as when its picture arrives, so it's read again at the next draw. */
        @Override public void invalidateDrawable(Drawable who) {
            if (who != waiting || sampling) return;
            stale = true;
            invalidateSelf();
        }

        @Override public void scheduleDrawable(Drawable who, Runnable what, long when) {
            Callback host = getCallback();
            if (host != null) host.scheduleDrawable(this, what, when);
        }

        @Override public void unscheduleDrawable(Drawable who, Runnable what) {
            Callback host = getCallback();
            if (host != null) host.unscheduleDrawable(this, what);
        }

        /** The wordmark loads while the header is shown, the way it does in Messenger's own header. */
        @Override public boolean setVisible(boolean visible, boolean restart) {
            Drawable wordmark = waiting;
            if (wordmark != null) wordmark.setVisible(visible, restart);
            return super.setVisible(visible, restart);
        }

        @Override public int getIntrinsicWidth() { return width; }

        @Override public int getIntrinsicHeight() { return height; }

        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /**
     * The picture as tall as the wordmark's letters and where they sit, its shape kept, in a slot as tall as the
     * wordmark. One wider than {@link #MAX_WIDTH_SHARE} of the screen gets smaller. It keeps its own colors, so a filter
     * or tint meant for the wordmark doesn't reach it.
     */
    static final class PictureMark extends Mark {
        final Bitmap picture;
        /** The picture's place in the slot, before the header scales it. */
        final RectF shown = new RectF();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final RectF slot = new RectF(), place = new RectF();

        PictureMark(Bitmap picture, int height, int maxWidth, Look look) {
            this(picture, height, maxWidth, look, null);
        }

        /** With no look yet, the picture waits for [wordmark] to load, shown meanwhile where Messenger's letters sit. */
        PictureMark(Bitmap picture, int height, int maxWidth, Look look, Drawable wordmark) {
            super(height, look == null ? wordmark : null);
            this.picture = picture;
            width = lay(look != null ? look : Look.DEFAULT, maxWidth);
        }

        @Override int lay(Look look, int maxWidth) {
            float start = look.start;
            float high = Math.max(1f, (look.bottom - look.top) * height);
            float wide = picture.getWidth() * high / picture.getHeight();
            float room = Math.max(1f, maxWidth - start);
            if (maxWidth > 0 && wide > room) {
                high = high * room / wide;
                wide = room;
            }
            float middle = (look.top + look.bottom) / 2f * height;
            shown.set(start, middle - high / 2f, start + wide, middle + high / 2f);
            shownStart = start;
            shownEnd = start + wide;
            return Math.max(1, Math.round(start + wide));
        }

        @Override void drawMark(Canvas canvas) {
            fitted(getBounds(), width, height, slot);
            float scale = slot.height() / height;
            place.set(slot.left + shown.left * scale, slot.top + shown.top * scale,
                slot.left + shown.right * scale, slot.top + shown.bottom * scale);
            canvas.drawBitmap(picture, null, place, paint);
        }

        @Override public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override public int getAlpha() { return paint.getAlpha(); }

        /** A filter meant for the wordmark would paint the whole picture one color, so it's left out. */
        @Override public void setColorFilter(ColorFilter filter) { }

        @Override public void setTintList(android.content.res.ColorStateList tint) { }
    }

    /**
     * The words in bold sans, or the font picked for them, as tall as the wordmark's letters and where they sit, in a
     * slot as tall as the wordmark, in its color or its gradient from start to end. The words and a capital H together
     * set the size, so short words without capitals or with descenders still fill the letters' height the way the
     * wordmark does.
     */
    static final class TextMark extends Mark {
        final String text;
        /** The words' color or gradient, null while it isn't known, when they draw nothing. */
        int[] colors;
        /** The color picked for them, or null for the wordmark's. */
        final Integer color;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        private final RectF slot = new RectF();
        private float x, y;
        private int alpha = 255;

        TextMark(String text, int height, int maxWidth, Look look) {
            this(text, height, maxWidth, look, null, null, null);
        }

        TextMark(String text, int height, int maxWidth, Look look, Drawable wordmark, Typeface face) {
            this(text, height, maxWidth, look, wordmark, face, null);
        }

        /**
         * With no look yet, the words wait for [wordmark] to load, drawn meanwhile with its {@link #provisional} look.
         * A picked font file's [face] draws as it comes, with no bold added; null is bold sans. A picked [color] (#266)
         * stands in for the wordmark's, its dark mode tint included.
         */
        TextMark(String text, int height, int maxWidth, Look look, Drawable wordmark, Typeface face, Integer color) {
            super(height, look == null ? wordmark : null);
            this.text = text;
            this.color = color;
            paint.setTypeface(face != null ? face : Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            width = lay(look != null ? look : wordmark != null ? provisional(wordmark) : Look.DEFAULT, maxWidth);
        }

        /** The typeface the words draw in. */
        Typeface typeface() { return paint.getTypeface(); }

        @Override int lay(Look look, int maxWidth) {
            colors = color != null ? new int[] {color} : look.colors;
            float start = look.start;
            float band = Math.max(1f, (look.bottom - look.top) * height);
            paint.setShader(null);
            if (colors != null) paint.setColor(colors[0]);
            paint.setAlpha(alpha);
            paint.setTextSize(100f);
            Rect reach = reach();
            float size = reach.height() > 0 ? 100f * band / reach.height() : band;
            paint.setTextSize(size);
            Rect ink = new Rect();
            paint.getTextBounds(text, 0, text.length(), ink);
            float room = Math.max(1f, maxWidth - start);
            if (maxWidth > 0 && ink.width() > room) {
                paint.setTextSize(size * room / ink.width());
                paint.getTextBounds(text, 0, text.length(), ink);
            }
            Rect fitted = reach();
            int needed = Math.max(1, Math.round(start + ink.width()));
            shownStart = start;
            shownEnd = start + ink.width();
            x = start - ink.left;
            y = (look.top + look.bottom) / 2f * height - (fitted.top + fitted.bottom) / 2f;
            // The gradient runs the words' width, start to end, in the slot's own pixels.
            if (colors != null && colors.length > 1) paint.setShader(new LinearGradient(start, 0, needed, 0, colors, null, Shader.TileMode.CLAMP));
            return needed;
        }

        /** The words' ink with a capital H's, at the paint's size. */
        private Rect reach() {
            Rect union = new Rect();
            paint.getTextBounds(text, 0, text.length(), union);
            Rect capital = new Rect();
            paint.getTextBounds("H", 0, 1, capital);
            union.union(capital);
            return union;
        }

        @Override void drawMark(Canvas canvas) {
            if (colors == null) return;
            fitted(getBounds(), width, height, slot);
            int saved = canvas.save();
            canvas.translate(slot.left, slot.top);
            float scale = slot.height() / height;
            canvas.scale(scale, scale);
            canvas.drawText(text, x, y, paint);
            canvas.restoreToCount(saved);
        }

        @Override public void setAlpha(int alpha) {
            this.alpha = alpha;
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override public int getAlpha() { return alpha; }

        /** Messenger's dark mode tint is meant for its own colors, so a picked color leaves it out. */
        @Override public void setColorFilter(ColorFilter filter) {
            if (color != null) return;
            paint.setColorFilter(filter);
            invalidateSelf();
        }

        @Override public ColorFilter getColorFilter() { return paint.getColorFilter(); }
    }

    /**
     * #266: Messenger's own wordmark, centered across the screen, in the picked color, or both, for when there are no
     * words or picture. It draws the wordmark itself, and a color goes over the wordmark's shape, gradient and all, so
     * the letters come out in that one color. Messenger's dark mode tint still reaches the wordmark without one.
     */
    static final class WordmarkMark extends Drawable implements Drawable.Callback {
        final Drawable wordmark;
        final Integer color;
        final boolean centered;
        /** Paints the drawn wordmark the picked color, null without one. */
        private final Paint tint;
        /** The letters' start and end in the wordmark, read once it has loaded; null until then. */
        private volatile Look letters;
        private volatile boolean stale = true;
        private boolean sampling;
        private int samples;

        WordmarkMark(Drawable wordmark, Integer color, boolean centered) {
            this.wordmark = wordmark;
            this.color = color;
            this.centered = centered;
            if (color == null) {
                tint = null;
            } else {
                tint = new Paint();
                tint.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
            }
            wordmark.setCallback(this);
        }

        @Override protected void onBoundsChange(Rect bounds) {
            wordmark.setBounds(bounds);
        }

        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            int saved = canvas.save();
            if (centered) {
                float left = bounds.left, right = bounds.right;
                Look found = letters();
                int across = wordmark.getIntrinsicWidth();
                if (found != null && found.end > found.start && across > 0) {
                    float scale = bounds.width() / (float) across;
                    left = bounds.left + found.start * scale;
                    right = bounds.left + found.end * scale;
                }
                canvas.translate(centerShift(this, canvas, left, right), 0f);
            }
            if (tint != null) canvas.saveLayer(new RectF(bounds), tint);
            wordmark.draw(canvas);
            canvas.restoreToCount(saved);
        }

        /** Where the letters sit, read again each time the wordmark says it changed, a few times at most. */
        private Look letters() {
            Look known = letters;
            if (known != null || !stale || samples >= MAX_SAMPLES) return known;
            stale = false;
            samples++;
            sampling = true;
            try {
                known = look(wordmark);
            } finally {
                sampling = false;
            }
            // A wordmark with no size or nothing drawn yet says nothing about its letters, so it's read again later.
            if (known == null || known.end <= known.start) return null;
            letters = known;
            return known;
        }

        @Override public void invalidateDrawable(Drawable who) {
            if (sampling) return;
            stale = true;
            invalidateSelf();
        }

        @Override public void scheduleDrawable(Drawable who, Runnable what, long when) {
            scheduleSelf(what, when);
        }

        @Override public void unscheduleDrawable(Drawable who, Runnable what) {
            unscheduleSelf(what);
        }

        @Override public boolean setVisible(boolean visible, boolean restart) {
            wordmark.setVisible(visible, restart);
            return super.setVisible(visible, restart);
        }

        @Override public int getIntrinsicWidth() { return wordmark.getIntrinsicWidth(); }

        @Override public int getIntrinsicHeight() { return wordmark.getIntrinsicHeight(); }

        @Override public void setAlpha(int alpha) { wordmark.setAlpha(alpha); }

        @Override public int getAlpha() { return wordmark.getAlpha(); }

        @Override public void setColorFilter(ColorFilter filter) { wordmark.setColorFilter(filter); }

        @Override public ColorFilter getColorFilter() { return wordmark.getColorFilter(); }

        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
