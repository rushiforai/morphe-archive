package app.morphe.extension.syncforreddit.ui.aipatterns;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapRegionDecoder;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.ScreenMap;
import app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen;

/**
 * Checks the still picture on the screen in the viewer for signs it was made with AI, and labels
 * it *Likely AI Generated* where they are there.
 *
 * <p>Three checks, each on by itself or on request:
 * <ul>
 *   <li><b>on the phone</b>, {@link PatternMatch}: the pattern Google's and OpenAI's image tools
 *       leave, looked for in the file the viewer already fetched, with nothing uploaded;</li>
 *   <li><b>a deeper look on the phone</b>, the same pattern searched for at thousands of sizes,
 *       which finds it in a screenshot or a resized picture, and takes a minute or more, so it
 *       is only ever asked for;</li>
 *   <li><b>an online service</b> the reader chose, OpenAI's or Google's, which the picture is
 *       uploaded to on their own account ({@link OnlineCheck}).</li>
 * </ul>
 *
 * <p>The viewer's panel always has a row saying where the picture stands and offering the next
 * step, and a second for the online service where one is chosen. Only a match is shown over the
 * picture by itself, because a picture without one is not shown to be anything.
 *
 * <p><b>One picture at a time, and only the one being looked at.</b> A picture is checked once it
 * is on the screen, so an album's other pages wait until they are swiped to, and a check still
 * running when something else is opened is given up on.
 *
 * <p><b>A slow phone is asked first.</b> Before the first check on the phone by itself, a
 * built-in test picture is timed once, and where that takes longer than {@link #SLOW_MS} the
 * setting is put to *Only when I ask*.
 *
 * @noinspection unused
 */
public final class AiPatterns {

    /** When pictures are checked on the phone, under Settings > Media. */
    static final String KEY = "sync_up_ai_check";
    static final String EVERY = "every";
    static final String ASKED = "asked";
    static final String NEVER = "never";

    private static final String PATTERNS = "sync_up_ai_patterns.bin";

    /** This phone's own notes, which have no business in a backup. */
    private static final String DEVICE = "sync_up_ai_device";
    private static final String SPEED = "test_check_ms";

    /** A test check slower than this makes a phone one that is only checked when asked. */
    private static final long SLOW_MS = 5000;

    /**
     * How long a picture is looked at before it is checked by itself. A check keeps several cores
     * busy for a second or more, which a picture only swiped past or glanced at is not worth.
     */
    private static final long SETTLED_MS = 1000;

    /** How long the patterns' spectra are kept once nothing has been checked. */
    private static final long KEEP_FOR = 90_000;

    private static ExecutorService worker(String name) {
        return Executors.newSingleThreadExecutor(task -> {
            Thread thread = new Thread(() -> {
                Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
                task.run();
            }, name);
            thread.setDaemon(true);
            return thread;
        });
    }

    /** Checks on the phone, one at a time. */
    private static final ExecutorService WORK = worker("sync-up-ai-patterns");

    /** Online checks, one at a time and apart from the phone's. */
    private static final ExecutorService NET = worker("sync-up-ai-online");

    /** The patterns are compared side by side on these; at most four, and half the cores. */
    private static final ExecutorService SIDE_BY_SIDE = Executors.newFixedThreadPool(
            Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() / 2)), task -> {
                Thread thread = new Thread(() -> {
                    Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
                    task.run();
                }, "sync-up-ai-patterns-part");
                thread.setDaemon(true);
                return thread;
            });

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static PatternMatch engine;

    /** What each picture came to, by file and size, so a page swiped back to is not redone. */
    private static final Map<String, Known> known =
            new LinkedHashMap<String, Known>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Known> e) {
                    return size() > 200;
                }
            };

    /** What is known of one picture. */
    private static final class Known {
        PatternMatch.Result quick, deep;
        /** Whether pieces of it have been looked at, not only the whole. */
        boolean thorough;
        OnlineCheck.Verdict online;
        String onlineFrom;
    }

    /** The picture each view is showing, and where its checks stand. */
    private static final Map<View, Shown> shown = new ScreenMap<>();

    private static final class Shown {
        final String id;
        final Opener opener;
        final Bytes bytes;
        /** What is running. Read on the main thread, written from the workers. */
        volatile boolean quickBusy, deepBusy, onlineBusy;
        volatile float deepAt;
        volatile String onlineFailed;
        /** What the pill says once a check someone tapped for is over, where nothing matched. */
        volatile String tell;
        /** Whether what is running was tapped for, so the pill shows it working. */
        volatile boolean tappedBusy;
        /** Waiting for the picture to come on the screen. */
        boolean parked;

        Shown(String id, Opener opener, Bytes bytes) {
            this.id = id;
            this.opener = opener;
            this.bytes = bytes;
        }

        Known known() {
            synchronized (AiPatterns.known) {
                Known k = AiPatterns.known.get(id);
                if (k == null) AiPatterns.known.put(id, k = new Known());
                return k;
            }
        }
    }

    /** Views already watched for coming on the screen and for going. */
    private static final Map<View, Boolean> watched = new ScreenMap<>();

    /** The check on the phone running, and the one to run next. Only ever one of each. */
    private static final Object LOCK = new Object();
    private static Job running, waiting;

    private static final Runnable release = () -> WORK.execute(() -> {
        if (engine != null) engine.release();
    });

    private AiPatterns() {}

    public static boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    /** One check on the phone. */
    private static final class Job {
        final WeakReference<View> view;
        final Shown picture;
        final boolean deep, tapped;
        volatile boolean stopped;

        Job(View view, Shown picture, boolean deep, boolean tapped) {
            this.view = new WeakReference<>(view);
            this.picture = picture;
            this.deep = deep;
            this.tapped = tapped;
        }

        boolean wanted() {
            View it = view.get();
            return !stopped && it != null && current(it) == picture;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Where pictures come in

    /**
     * The zooming view is about to decode a still.
     *
     * @param view   The `SubsamplingScaleImageView`.
     * @param source The `ImageSource` it was handed.
     */
    public static void seen(Object view, Object source) {
        try {
            if (!isPatchIncluded() || !(view instanceof View) || source == null) return;
            View it = (View) view;
            forget(it);
            Bitmap bitmap = asked(source, "getBitmap", Bitmap.class);
            if (bitmap != null) {
                considerBitmap(it, bitmap);
                return;
            }
            Uri uri = asked(source, "getUri", Uri.class);
            if (uri == null || !"file".equals(uri.getScheme()) || uri.getPath() == null) {
                return;
            }
            File file = new File(uri.getPath());
            String id = file.getPath() + "#" + file.length() + "#" + file.lastModified();
            consider(it, new Shown(id, () -> fromFile(file), () -> bytesOf(file)));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "ai patterns: could not check a picture: " + ex);
        }
    }

    /** The view drawing a smaller still was handed a drawable. */
    public static void drawn(Object view, Drawable drawable) {
        try {
            if (!isPatchIncluded() || !(view instanceof View)) return;
            View it = (View) view;
            forget(it);
            if (drawable instanceof BitmapDrawable) {
                Bitmap bitmap = ((BitmapDrawable) drawable).getBitmap();
                if (bitmap != null) considerBitmap(it, bitmap);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "ai patterns: could not check a picture: " + ex);
        }
    }

    private static void considerBitmap(View view, Bitmap bitmap) {
        if (bitmap.isRecycled()) return;
        String id = "bitmap#" + System.identityHashCode(bitmap) + "#" + bitmap.getGenerationId();
        int w = bitmap.getWidth(), h = bitmap.getHeight();
        consider(view, new Shown(id, () -> new Picture(w, h, (from, to, into) -> {
            if (bitmap.isRecycled()) throw new IOException("the picture went");
            bitmap.getPixels(into, 0, w, 0, from, w, to - from);
        }, null), () -> {
            if (bitmap.isRecycled()) throw new IOException("the picture went");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            return new Upload(out.toByteArray(), "image/png");
        }));
    }

    /** A new picture for a view: whatever the old one had is taken away, and its checks. */
    private static void forget(View view) {
        Badge badge = Badge.existing(view);
        if (badge != null) badge.hide();
        CheckRow.hide(view);
        synchronized (shown) {
            shown.remove(view);
        }
        stopFor(view);
    }

    private static Shown current(View view) {
        synchronized (shown) {
            return shown.get(view);
        }
    }

    /** What is done with a picture as it is handed over, as the settings say. */
    private static void consider(View view, Shown picture) {
        synchronized (shown) {
            shown.put(view, picture);
        }
        watch(view);
        Known known = picture.known();
        boolean already = known.quick != null || known.online != null;
        if (!already && (byItselfOnPhone(view.getContext()) || onlineByItself(view))) {
            picture.parked = true;
            view.invalidate();
        }
        render(view, picture);
    }

    /** Whether the phone checks pictures by itself. */
    private static boolean byItselfOnPhone(Context context) {
        return EVERY.equals(SyncUpSettings.word(KEY, EVERY)) && !saving(context);
    }

    /** Whether the online service is asked about pictures by itself. */
    private static boolean onlineByItself(View view) {
        return AiSettings.onlineByItself() && !saving(view.getContext())
                && OnlineCheck.ready(view.getContext(), AiSettings.service());
    }

    /** Whether Battery Saver is on, when a picture is only checked if asked. */
    static boolean saving(Context context) {
        android.os.PowerManager power =
                (android.os.PowerManager) context.getSystemService(Context.POWER_SERVICE);
        return power != null && power.isPowerSaveMode();
    }

    /**
     * Watches a view for its picture coming on the screen, which is when its checks by
     * themselves start, and for the view going, which stops them.
     */
    private static void watch(View view) {
        if (watched.containsKey(view)) return;
        watched.put(view, Boolean.TRUE);
        Rect seen = new Rect();
        ViewTreeObserver.OnPreDrawListener onScreen = () -> {
            Shown picture = current(view);
            if (picture != null && picture.parked && mostlyOnScreen(view, seen)) {
                picture.parked = false;
                view.postDelayed(() -> {
                    if (current(view) != picture) return;
                    if (mostlyOnScreen(view, seen)) {
                        startByItself(view, picture);
                    } else {
                        // Swiped past: checked if it is come back to.
                        picture.parked = true;
                    }
                }, SETTLED_MS);
            }
            return true;
        };
        view.getViewTreeObserver().addOnPreDrawListener(onScreen);
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {}

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.getViewTreeObserver().removeOnPreDrawListener(onScreen);
                v.removeOnAttachStateChangeListener(this);
                watched.remove(v);
                stopFor(v);
            }
        });
    }

    private static boolean mostlyOnScreen(View view, Rect seen) {
        return view.isShown() && view.getGlobalVisibleRect(seen)
                && seen.width() * 2 >= view.getWidth()
                && seen.height() * 2 >= view.getHeight();
    }

    /** The checks that run by themselves, once the picture is on the screen. */
    private static void startByItself(View view, Shown picture) {
        if (byItselfOnPhone(view.getContext())) {
            runOnPhone(view, picture, false, false);
        } else if (onlineByItself(view)) {
            runOnline(view, picture, false);
        }
    }

    // ---------------------------------------------------------------------------------------
    // What the panel and the pill say

    /** Puts the panel's rows, and the pill, in step with where the picture's checks stand. */
    private static void render(View view, Shown picture) {
        if (current(view) != picture) return;
        Known known = picture.known();
        boolean found = isFound(known);
        Context context = view.getContext();

        // The row for the phone.
        if (NEVER.equals(SyncUpSettings.word(KEY, EVERY))) {
            CheckRow.show(view, CheckRow.DEVICE, null, null, false);
        } else if (picture.quickBusy) {
            CheckRow.show(view, CheckRow.DEVICE, "Checking…", null, true);
        } else if (picture.deepBusy) {
            CheckRow.show(view, CheckRow.DEVICE, "Looking harder\u2026", null, true);
        } else if (foundOnPhone(known)) {
            CheckRow.show(view, CheckRow.DEVICE, Badge.FOUND,
                    () -> explain(context, known), false);
        } else if (known.deep != null) {
            CheckRow.show(view, CheckRow.DEVICE, "No AI pattern found", null, false);
        } else if (known.quick != null) {
            CheckRow.show(view, CheckRow.DEVICE, "No AI pattern found · Look harder",
                    () -> runOnPhone(view, picture, true, true), false);
        } else {
            CheckRow.show(view, CheckRow.DEVICE, "Check if AI generated",
                    () -> runOnPhone(view, picture, false, true), false);
        }

        // The row for the online service.
        String service = AiSettings.service();
        if (AiSettings.NONE.equals(service)) {
            CheckRow.show(view, CheckRow.ONLINE, null, null, false);
        } else {
            String who = OnlineCheck.named(service);
            boolean answered = known.online != null && service.equals(known.onlineFrom);
            if (!OnlineCheck.ready(context, service)) {
                CheckRow.show(view, CheckRow.ONLINE, "Check with " + who
                        + ": set it up in Settings > Media", null, false);
            } else if (picture.onlineBusy) {
                CheckRow.show(view, CheckRow.ONLINE, "Checking with " + who + "…", null,
                        true);
            } else if (answered) {
                CheckRow.show(view, CheckRow.ONLINE, known.online.says,
                        known.online.found ? () -> explain(context, known) : null, false);
            } else if (picture.onlineFailed != null) {
                String why = picture.onlineFailed;
                CheckRow.show(view, CheckRow.ONLINE, (why.startsWith(who) ? why
                        : "Could not check with " + who + ": " + why) + ". Tap to try again",
                        () -> runOnline(view, picture, true), false);
            } else {
                CheckRow.show(view, CheckRow.ONLINE, "Check with " + who,
                        () -> runOnline(view, picture, true), false);
            }
        }

        // The pill: a match always; otherwise only while a check someone tapped for runs,
        // and for a moment after it, to say how it went.
        boolean shows = found || picture.tell != null || picture.tappedBusy;
        Badge badge = shows ? Badge.of(view) : Badge.existing(view);
        if (badge == null) return;
        badge.progress(picture.tappedBusy && picture.deepBusy ? picture.deepAt : -1);
        if (found) {
            picture.tell = null;
            badge.found(tapped -> explain(tapped.getContext(), known));
        } else if (picture.tappedBusy && picture.quickBusy) {
            badge.busy("Checking\u2026");
        } else if (picture.tappedBusy && picture.deepBusy) {
            badge.busy("Looking harder\u2026");
        } else if (picture.tappedBusy && picture.onlineBusy) {
            badge.busy("Checking with " + OnlineCheck.named(service) + "\u2026");
        } else if (picture.tell != null) {
            String tell = picture.tell;
            picture.tell = null;
            badge.says(tell);
        }
    }

    private static boolean foundOnPhone(Known known) {
        return (known.quick != null && known.quick.found != null)
                || (known.deep != null && known.deep.found != null);
    }

    private static boolean isFound(Known known) {
        return foundOnPhone(known) || (known.online != null && known.online.found);
    }

    private static void rerender(WeakReference<View> view, Shown picture) {
        MAIN.post(() -> {
            View it = view.get();
            if (it != null) render(it, picture);
        });
    }

    // ---------------------------------------------------------------------------------------
    // Checking on the phone, one at a time

    private static void runOnPhone(View view, Shown picture, boolean deep, boolean tapped) {
        if (picture.quickBusy || picture.deepBusy) return;
        picture.tappedBusy = tapped;
        if (deep) {
            picture.deepBusy = true;
            picture.deepAt = 0;
        } else {
            picture.quickBusy = true;
        }
        render(view, picture);
        Job job = new Job(view, picture, deep, tapped);
        synchronized (LOCK) {
            if (running != null && running.picture != picture) running.stopped = true;
            if (waiting != null) waiting.stopped = true;
            waiting = job;
        }
        MAIN.removeCallbacks(release);
        WORK.execute(AiPatterns::next);
    }

    private static void stopFor(View view) {
        synchronized (LOCK) {
            if (running != null && running.view.get() == view) running.stopped = true;
            if (waiting != null && waiting.view.get() == view) {
                waiting.stopped = true;
                waiting = null;
            }
        }
    }

    /** On the worker: runs whatever is waiting, if it is still wanted. */
    private static void next() {
        Job job;
        synchronized (LOCK) {
            job = waiting;
            waiting = null;
            running = job;
        }
        if (job == null) return;
        Shown picture = job.picture;
        if (!job.wanted()) {
            settleStopped(job);
            return;
        }
        View view = job.view.get();
        if (view == null) return;
        Context app = view.getContext().getApplicationContext();
        Picture opened = null;
        long started = System.nanoTime();
        try {
            if (engine == null) {
                try (InputStream in = app.getAssets().open(PATTERNS)) {
                    engine = new PatternMatch(in, SIDE_BY_SIDE);
                }
            }
            if (!job.deep && !job.tapped && tooSlow(app)) {
                picture.quickBusy = false;
                rerender(job.view, picture);
                return;
            }
            opened = picture.opener.open();
            // By itself, only the whole picture is looked at, which is less than half the work.
            // Tapped for, its pieces are too, and looking harder starts with them.
            PatternMatch.Result quick = job.deep && picture.known().thorough ? null
                    : engine.check(opened.width, opened.height, opened.rows,
                    () -> !job.wanted(), job.deep || job.tapped);
            if (job.deep || job.tapped) picture.known().thorough = true;
            PatternMatch.Result result = job.deep && (quick == null || quick.found == null)
                    ? engine.deep(opened.width, opened.height, opened.rows, () -> !job.wanted(),
                    done -> {
                        // Redrawn only when the line would move by a visible step, not for every size tried.
                        boolean moved = Math.round(done * 100) != Math.round(picture.deepAt * 100);
                        picture.deepAt = done;
                        if (moved) rerender(job.view, picture);
                    })
                    : quick;
            long took = (System.nanoTime() - started) / 1_000_000;
            Logger.printInfo(() -> "ai patterns: " + (job.deep ? "looked harder at " : "")
                    + nameOf(picture.id) + " " + result + " in " + took + "ms ("
                    + result.took + ")");
            Known known = picture.known();
            if (job.deep) known.deep = result; else known.quick = result;
            if (job.tapped && result.found == null) picture.tell = "No AI pattern found";
            picture.quickBusy = false;
            picture.deepBusy = false;
            View still = job.view.get();
            // Nothing found on the phone: the online service, where it is to be asked anyway.
            if (!job.deep && result.found == null && still != null && onlineByItself(still)
                    && known.online == null) {
                MAIN.post(() -> runOnline(still, picture, false));
            }
            rerender(job.view, picture);
        } catch (PatternMatch.Stopped stopped) {
            Logger.printInfo(() -> "ai patterns: gave up on " + nameOf(picture.id)
                    + ", something else was opened");
            settleStopped(job);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "ai patterns: could not check " + nameOf(picture.id) + ": "
                    + ex);
            if (job.tapped) picture.tell = "Could not check this picture";
            picture.quickBusy = false;
            picture.deepBusy = false;
            rerender(job.view, picture);
        } finally {
            if (opened != null && opened.done != null) opened.done.run();
            if (!picture.onlineBusy) picture.tappedBusy = false;
            synchronized (LOCK) {
                if (running == job) running = null;
            }
            MAIN.removeCallbacks(release);
            MAIN.postDelayed(release, KEEP_FOR);
        }
    }

    /** A check given up on is put back, so the picture is checked if it is looked at again. */
    private static void settleStopped(Job job) {
        Shown picture = job.picture;
        boolean wasDeep = picture.deepBusy;
        picture.quickBusy = false;
        picture.deepBusy = false;
        MAIN.post(() -> {
            View still = job.view.get();
            if (still == null || current(still) != picture) return;
            Badge badge = Badge.existing(still);
            if (badge != null && !isFound(picture.known())) badge.hide();
            if (!wasDeep && picture.known().quick == null && byItselfOnPhone(still.getContext())
                    && still.isAttachedToWindow()) {
                picture.parked = true;
            }
            render(still, picture);
        });
    }

    /**
     * Whether this phone is too slow to check pictures by itself, timing a test picture the
     * first time it is asked. A phone found slow is put to *Only when I ask*.
     */
    private static boolean tooSlow(Context app) throws IOException {
        SharedPreferences device = app.getSharedPreferences(DEVICE, Context.MODE_PRIVATE);
        long took = device.getLong(SPEED, -1);
        if (took < 0) {
            engine.prepare();
            long started = System.nanoTime();
            engine.check(TEST_SIDE, TEST_SIDE, AiPatterns::testRows, () -> false, false);
            took = (System.nanoTime() - started) / 1_000_000;
            device.edit().putLong(SPEED, took).apply();
            long measured = took;
            Logger.printInfo(() -> "ai patterns: the test picture took " + measured + "ms"
                    + (measured > SLOW_MS ? ", too slow to check every picture" : ""));
            // **Whether the reader chose "every" cannot be told from the setting being
            // there**: the settings screen writes its default the first time it is opened. The
            // test runs once, at the first picture, so "every" is put to asking, and a reader
            // who wants every picture checked can choose it again.
            if (took > SLOW_MS) {
                SharedPreferences settings = SyncUpSettings.store();
                if (settings != null && EVERY.equals(SyncUpSettings.word(KEY, EVERY))) {
                    settings.edit().putString(KEY, ASKED).apply();
                }
            }
        }
        return took > SLOW_MS && ASKED.equals(SyncUpSettings.word(KEY, EVERY));
    }

    /** The test picture's side: a square the size the generators most often deliver. */
    private static final int TEST_SIDE = 1024;

    /** A made-up picture, the same every time: soft gradients with a little grain. */
    private static void testRows(int from, int to, int[] into) {
        int at = 0;
        for (int y = from; y < to; y++) {
            for (int x = 0; x < TEST_SIDE; x++, at++) {
                int grain = ((x * 73856093) ^ (y * 19349663)) >>> 27;
                int r = (x * 255 / TEST_SIDE + grain) & 0xFF;
                int g = (y * 255 / TEST_SIDE + grain) & 0xFF;
                int b = ((x + y) * 127 / TEST_SIDE + grain) & 0xFF;
                into[at] = 0xFF000000 | (r << 16) | (g << 8) | b;
            }
        }
    }

    // ---------------------------------------------------------------------------------------
    // Checking online

    private static void runOnline(View view, Shown picture, boolean tapped) {
        String service = AiSettings.service();
        if (picture.onlineBusy || AiSettings.NONE.equals(service)) return;
        Context app = view.getContext().getApplicationContext();
        if (!OnlineCheck.ready(app, service)) return;
        picture.tappedBusy = tapped;
        picture.onlineBusy = true;
        picture.onlineFailed = null;
        render(view, picture);
        WeakReference<View> held = new WeakReference<>(view);
        NET.execute(() -> {
            try {
                Upload upload = picture.bytes.read();
                OnlineCheck.Verdict verdict = OnlineCheck.ask(app, service, upload.bytes,
                        upload.mime);
                Logger.printInfo(() -> "ai patterns: " + OnlineCheck.named(service) + " on "
                        + nameOf(picture.id) + ": " + verdict.says);
                Known known = picture.known();
                known.online = verdict;
                known.onlineFrom = service;
                if (tapped && !verdict.found) picture.tell = verdict.says;
            } catch (Throwable ex) {
                String why = ex instanceof OnlineCheck.Refused ? ex.getMessage()
                        : "no connection";
                Logger.printInfo(() -> "ai patterns: " + OnlineCheck.named(service)
                        + " could not check " + nameOf(picture.id) + ": " + why);
                picture.onlineFailed = why;
                if (tapped) picture.tell = "Could not check with " + OnlineCheck.named(service);
            } finally {
                picture.onlineBusy = false;
                if (!picture.quickBusy && !picture.deepBusy) picture.tappedBusy = false;
                rerender(held, picture);
            }
        });
    }

    /** The picture's own bytes and type, for uploading. */
    private static final class Upload {
        final byte[] bytes;
        final String mime;

        Upload(byte[] bytes, String mime) {
            this.bytes = bytes;
            this.mime = mime;
        }
    }

    private interface Bytes {
        Upload read() throws IOException;
    }

    /** A file as it is, with its type read from its first bytes; anything else as a PNG. */
    private static Upload bytesOf(File file) throws IOException {
        byte[] bytes;
        try (InputStream in = new FileInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream((int) file.length());
            byte[] buffer = new byte[65536];
            for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
            bytes = out.toByteArray();
        }
        if (bytes.length > 4 && (bytes[0] & 0xFF) == 0x89 && bytes[1] == 'P') {
            return new Upload(bytes, "image/png");
        }
        if (bytes.length > 3 && (bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8) {
            return new Upload(bytes, "image/jpeg");
        }
        if (bytes.length > 12 && bytes[0] == 'R' && bytes[8] == 'W' && bytes[9] == 'E') {
            return new Upload(bytes, "image/webp");
        }
        Bitmap decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        if (decoded == null) throw new IOException("cannot be read");
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        decoded.compress(Bitmap.CompressFormat.PNG, 100, png);
        decoded.recycle();
        return new Upload(png.toByteArray(), "image/png");
    }

    // ---------------------------------------------------------------------------------------
    // Reading the picture

    /** The picture the view was last handed, for the log. */
    private static String nameOf(String id) {
        int slash = id.lastIndexOf('/');
        int hash = id.indexOf('#');
        return hash > slash ? id.substring(slash + 1, hash) : "a picture";
    }

    private interface Opener {
        Picture open() throws IOException;
    }

    /** A picture's size, its rows, and what to let go of afterwards. */
    private static final class Picture {
        final int width, height;
        final PatternMatch.Rows rows;
        final Runnable done;

        Picture(int width, int height, PatternMatch.Rows rows, Runnable done) {
            this.width = width;
            this.height = height;
            this.rows = rows;
            this.done = done;
        }
    }

    /**
     * Up to this many pixels a picture is decoded whole. A PNG cannot be read from the middle,
     * so reading one a strip at a time decodes it from the top again for every strip, which took
     * four seconds for a picture of a megapixel and a half.
     */
    private static final int WHOLE_UP_TO = 8_000_000;

    /** Reads a file whole, or a strip at a time where it is large, so it is never held whole. */
    private static Picture fromFile(File file) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), bounds);
        if (bounds.outWidth > 0 && (long) bounds.outWidth * bounds.outHeight <= WHOLE_UP_TO) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap whole = BitmapFactory.decodeFile(file.getPath(), options);
            if (whole == null) throw new IOException("cannot be read");
            int w = whole.getWidth(), h = whole.getHeight();
            return new Picture(w, h, (from, to, into) ->
                    whole.getPixels(into, 0, w, 0, from, w, to - from), whole::recycle);
        }
        BitmapRegionDecoder decoder;
        try (InputStream in = new FileInputStream(file)) {
            //noinspection deprecation
            decoder = BitmapRegionDecoder.newInstance(in, false);
        }
        if (decoder == null) throw new IOException("cannot be read in parts");
        int w = decoder.getWidth(), h = decoder.getHeight();
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        return new Picture(w, h, (from, to, into) -> {
            Bitmap strip = decoder.decodeRegion(new Rect(0, from, w, to), options);
            if (strip == null) throw new IOException("a part could not be read");
            try {
                strip.getPixels(into, 0, w, 0, 0, w, to - from);
            } finally {
                strip.recycle();
            }
        }, decoder::recycle);
    }

    // ---------------------------------------------------------------------------------------
    // Saying what it came to

    private static void explain(Context context, Known known) {
        StringBuilder words = new StringBuilder();
        PatternMatch.Result phone = known.quick != null && known.quick.found != null
                ? known.quick : known.deep != null && known.deep.found != null ? known.deep
                : null;
        if (phone != null) {
            words.append("This picture has the hidden pattern ").append("Google".equals(
                    phone.maker()) ? "Google’s image tools, such as Gemini and Nano Banana,"
                    : "OpenAI’s image tools, such as ChatGPT,").append(" leave in what they "
                    + "make. Checked on your phone; nothing was uploaded.");
        }
        if (known.online != null && known.online.found) {
            if (words.length() > 0) words.append("\n\n");
            words.append(known.online.detail);
        }
        words.append("\n\nNo label doesn’t mean real: other AI tools leave no sign, and "
                + "screenshots often lose it.");
        // **The viewer's own theme draws a dialog's title white**, which on a light dialog is
        // nothing at all, so the system's dialog theme for the current mode is asked for.
        boolean dark = (context.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        AlertDialog dialog = OnScreen.show(new AlertDialog.Builder(context, dark
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(Badge.FOUND)
                .setMessage(words.toString())
                .setPositiveButton("OK", null));
        // A style may dress the dialog after it is shown and still leave the title and the
        // button in the viewer's white, so both take the message's own color.
        if (dialog != null) {
            Runnable inked = () -> {
                TextView message = dialog.findViewById(android.R.id.message);
                int title = context.getResources().getIdentifier("alertTitle", "id", "android");
                View heading = title == 0 ? null : dialog.findViewById(title);
                if (message != null) {
                    int ink = message.getCurrentTextColor();
                    if (heading instanceof TextView) ((TextView) heading).setTextColor(ink);
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(ink);
                }
            };
            inked.run();
            if (dialog.getWindow() != null) dialog.getWindow().getDecorView().post(inked);
        }
    }

    private static <T> T asked(Object source, String named, Class<T> type) {
        try {
            Method method = source.getClass().getDeclaredMethod(named);
            method.setAccessible(true);
            Object answer = method.invoke(source);
            return type.isInstance(answer) ? type.cast(answer) : null;
        } catch (Throwable ex) {
            return null;
        }
    }
}
