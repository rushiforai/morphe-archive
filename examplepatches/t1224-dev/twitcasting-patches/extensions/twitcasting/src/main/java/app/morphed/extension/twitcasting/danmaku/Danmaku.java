package app.morphed.extension.twitcasting.danmaku;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The ends of the danmaku patch. {@link #onComment} is called for every live comment the
 * app receives over its pubsub WebSocket; {@link #attach} puts the overlay over the live
 * video. For recordings, {@link #onArchiveMovie} learns when the movie started,
 * {@link #onArchiveComment} collects its comments with their posting times, and
 * {@link #attachArchive} flows each comment when playback reaches it (the controller's
 * seek bar reports the position in seconds).
 *
 * <p>Comments are deduplicated by id: the models are data classes, and their copy() runs
 * the same constructors the patch hooks, so one comment can be constructed more than once.
 * System comments (join notices and the like) are not flowed.
 *
 * <p>A small chip in the video's top corner switches danmaku on and off; the choice is
 * kept in the app's preferences.
 */
public final class Danmaku {
    private static final String TAG = "TwitCastingDanmaku";
    private static final int TAG_KEY = 0x7e000201;
    private static final int SEEN_MAX = 1024;
    private static final int ARCHIVE_MAX = 30_000;
    private static final int ATTACH_RETRIES = 20;
    private static final long ATTACH_RETRY_MS = 250;
    private static final long ARCHIVE_POLL_MS = 250;

    private static final CopyOnWriteArrayList<DanmakuView> VIEWS = new CopyOnWriteArrayList<>();
    private static final LinkedHashSet<Long> SEEN = new LinkedHashSet<>();

    private static volatile boolean enabled = true;
    private static volatile boolean enabledLoaded;

    // Recording state: comments sorted by posting time, and when the movie started
    // (epoch seconds), so a comment's place in the recording is create - movieStartSec.
    private static final class ArchiveComment {
        final long createSec;
        final String text;

        ArchiveComment(long createSec, String text) {
            this.createSec = createSec;
            this.text = text;
        }
    }

    private static final List<ArchiveComment> ARCHIVE = new ArrayList<>();
    private static final HashSet<Long> ARCHIVE_SEEN = new HashSet<>();
    private static volatile long movieStartSec;
    private static int archiveIndex;

    private Danmaku() {
    }

    // ---- live ----

    /** A live comment was received. Called on whatever thread parsed it. */
    public static void onComment(long id, String text, Boolean isSystemComment) {
        try {
            if (!enabled || text == null || text.isEmpty()
                    || Boolean.TRUE.equals(isSystemComment)) return;
            synchronized (SEEN) {
                if (!SEEN.add(id)) return;
                if (SEEN.size() > SEEN_MAX) {
                    Iterator<Long> oldest = SEEN.iterator();
                    oldest.next();
                    oldest.remove();
                }
            }
            for (DanmakuView view : VIEWS) view.onMessage(text);
        } catch (Throwable t) {
            Log.e(TAG, "Flowing a comment failed", t);
        }
    }

    /** The live viewing screen was created; put the overlay over its video. */
    public static void attach(View root) {
        try {
            loadEnabled(root.getContext());
            root.post(() -> attachNow(root, "videoContainer", null, 0));
        } catch (Throwable t) {
            Log.e(TAG, "Attaching the danmaku overlay failed", t);
        }
    }

    // ---- recordings ----

    /**
     * A recording was opened. The argument is the app's Movie object; its summary's
     * created time is when the broadcast started. Read reflectively so the patch does
     * not depend on the app's class layout beyond the field names.
     */
    public static void onArchiveMovie(Object movie) {
        try {
            Object summary = field(movie, "summary");
            Object created = summary == null ? null : field(summary, "created");
            long startSec = epochSec(created);
            if (startSec <= 0) return;
            synchronized (ARCHIVE) {
                // copy() of the same movie runs this again; keep the collected comments.
                if (startSec == movieStartSec && !ARCHIVE.isEmpty()) return;
                movieStartSec = startSec;
                ARCHIVE.clear();
                ARCHIVE_SEEN.clear();
                archiveIndex = 0;
            }
        } catch (Throwable t) {
            Log.e(TAG, "Reading the recording start time failed", t);
        }
    }

    /**
     * A recording's comment was loaded. Also fires for a live stream's past comments,
     * which are simply never flowed because no recording overlay is up.
     *
     * <p>The signature mirrors the hooked constructor's parameters in full (app types as
     * Object) so the patch can pass them with one range invoke: the system-comment flag
     * sits in a register too high for a plain invoke's register list.
     */
    public static void onArchiveComment(long id, String toUserId, String userId, String text,
                                        long createSec, String specialImageUrl, Object user,
                                        Integer premierGrade, String premierGradeImageUrl,
                                        Boolean withTweet, String hashTag, Boolean isAnonymous,
                                        Boolean isSystemComment, Object translatedMessages) {
        try {
            if (text == null || text.isEmpty() || Boolean.TRUE.equals(isSystemComment)) return;
            synchronized (ARCHIVE) {
                if (!ARCHIVE_SEEN.add(id) || ARCHIVE.size() >= ARCHIVE_MAX) return;
                int at = ARCHIVE.size();
                while (at > 0 && ARCHIVE.get(at - 1).createSec > createSec) at--;
                ARCHIVE.add(at, new ArchiveComment(createSec, text));
                if (at < archiveIndex) archiveIndex++;
            }
        } catch (Throwable t) {
            Log.e(TAG, "Collecting a recording comment failed", t);
        }
    }

    /** The recording screen was created; put the overlay over its video. */
    public static void attachArchive(Activity activity) {
        try {
            loadEnabled(activity);
            View decor = activity.getWindow().getDecorView();
            decor.post(() -> attachNow(decor, "video", activity, 0));
        } catch (Throwable t) {
            Log.e(TAG, "Attaching the danmaku overlay failed", t);
        }
    }

    /** Flows the recording's comments up to the seek bar's position. Runs on the main thread. */
    private static int flowArchive(DanmakuView view, View decor, int lastPosSec) {
        try {
            int seekBarId = idOf(decor, "seekBar");
            View found = seekBarId == 0 ? null : decor.findViewById(seekBarId);
            if (!(found instanceof ProgressBar)) return lastPosSec;
            int posSec = ((ProgressBar) found).getProgress();
            synchronized (ARCHIVE) {
                if (movieStartSec <= 0) return posSec;
                if (lastPosSec < 0 || posSec < lastPosSec || posSec > lastPosSec + 3) {
                    // Started, resumed or seeked: skip to here without flooding.
                    view.clearAll();
                    archiveIndex = 0;
                    while (archiveIndex < ARCHIVE.size()
                            && ARCHIVE.get(archiveIndex).createSec - movieStartSec <= posSec) {
                        archiveIndex++;
                    }
                    return posSec;
                }
                while (archiveIndex < ARCHIVE.size()) {
                    ArchiveComment comment = ARCHIVE.get(archiveIndex);
                    long atSec = comment.createSec - movieStartSec;
                    if (atSec > posSec) break;
                    archiveIndex++;
                    if (enabled && atSec > lastPosSec) view.onMessage(comment.text);
                }
                return posSec;
            }
        } catch (Throwable t) {
            Log.e(TAG, "Flowing recording comments failed", t);
            return lastPosSec;
        }
    }

    // ---- overlay ----

    private static void attachNow(View root, String containerName, Activity archive, int attempt) {
        try {
            int containerId = idOf(root, containerName);
            View found = containerId == 0 ? null : root.findViewById(containerId);
            if (!(found instanceof ViewGroup)) {
                // The layout should already be inflated; retry briefly in case it is not.
                if (attempt < ATTACH_RETRIES) {
                    root.postDelayed(() -> attachNow(root, containerName, archive, attempt + 1),
                            ATTACH_RETRY_MS);
                }
                return;
            }
            ViewGroup container = (ViewGroup) found;
            if (container.getTag(TAG_KEY) instanceof DanmakuView) return;

            DanmakuView view = new DanmakuView(root.getContext());
            container.addView(view, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            container.setTag(TAG_KEY, view);
            if (archive == null) VIEWS.addIfAbsent(view);
            TextView chip = addToggleChip(container, view);
            applyEnabled(view, chip);

            // The video fragment is added to the container after this runs, and the video
            // moves without a layout of our own (rotation, full screen, portrait live):
            // stay on top of the container's children and follow the video every frame.
            ViewTreeObserver.OnPreDrawListener follow = () -> {
                followSafely(container, view, chip);
                return true;
            };
            container.getViewTreeObserver().addOnPreDrawListener(follow);

            if (archive != null) {
                View decor = archive.getWindow().getDecorView();
                int[] lastPos = {-1};
                Runnable poll = new Runnable() {
                    @Override
                    public void run() {
                        if (!view.isAttachedToWindow()) return;
                        lastPos[0] = flowArchive(view, decor, lastPos[0]);
                        view.postDelayed(this, ARCHIVE_POLL_MS);
                    }
                };
                view.post(poll);
            }

            view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    VIEWS.remove(view);
                    if (container.getTag(TAG_KEY) == view) container.setTag(TAG_KEY, null);
                    ViewTreeObserver observer = container.getViewTreeObserver();
                    if (observer.isAlive()) observer.removeOnPreDrawListener(follow);
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "Attaching the danmaku overlay failed", t);
        }
    }

    private static void followSafely(ViewGroup container, DanmakuView view, View chip) {
        try {
            if (container.getChildCount() > 0
                    && container.getChildAt(container.getChildCount() - 1) != chip) {
                view.bringToFront();
                chip.bringToFront();
            }
            view.setVideoRect(videoRect(container, view));
        } catch (Throwable t) {
            Log.e(TAG, "Following the video for danmaku failed", t);
        }
    }

    /**
     * The video's rectangle in the overlay's coordinates: the video view inside the
     * container (liveVideoContainer live, liveVideo in recordings), clipped to what is
     * on screen. Falls back to the whole overlay while the video fragment is not up yet.
     */
    private static Rect videoRect(ViewGroup container, DanmakuView view) {
        View video = null;
        for (String name : new String[]{"liveVideoContainer", "liveVideo"}) {
            int videoId = idOf(container, name);
            if (videoId != 0) video = container.findViewById(videoId);
            if (video != null) break;
        }
        if (video == null || video.getWidth() == 0 || video.getHeight() == 0) {
            return new Rect(0, 0, view.getWidth(), view.getHeight());
        }
        Rect visible = new Rect();
        if (!video.getGlobalVisibleRect(visible) || visible.isEmpty()) return null;
        int[] overlayAt = new int[2];
        view.getLocationOnScreen(overlayAt);
        visible.offset(-overlayAt[0], -overlayAt[1]);
        return visible;
    }

    // ---- on/off ----

    private static TextView addToggleChip(ViewGroup container, DanmakuView view) {
        Context context = container.getContext();
        float density = context.getResources().getDisplayMetrics().density;
        TextView chip = new TextView(context);
        chip.setText("弾");
        chip.setTextColor(0xFFFFFFFF);
        chip.setTextSize(14);
        chip.setGravity(Gravity.CENTER);
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.OVAL);
        background.setColor(0x66000000);
        chip.setBackground(background);
        int size = (int) (36 * density);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size);
        params.gravity = Gravity.TOP | Gravity.END;
        params.setMargins(0, (int) (8 * density), (int) (8 * density), 0);
        container.addView(chip, params);
        chip.setOnClickListener(v -> {
            enabled = !enabled;
            context.getSharedPreferences("danmaku", Context.MODE_PRIVATE)
                    .edit().putBoolean("enabled", enabled).apply();
            applyEnabled(view, chip);
            Toast.makeText(context, enabled ? "弾幕 ON" : "弾幕 OFF",
                    Toast.LENGTH_SHORT).show();
        });
        return chip;
    }

    private static void applyEnabled(DanmakuView view, TextView chip) {
        chip.setAlpha(enabled ? 1f : 0.4f);
        view.setVisibility(enabled ? View.VISIBLE : View.GONE);
        if (!enabled) view.clearAll();
    }

    private static void loadEnabled(Context context) {
        if (enabledLoaded) return;
        enabledLoaded = true;
        SharedPreferences prefs = context.getSharedPreferences("danmaku", Context.MODE_PRIVATE);
        enabled = prefs.getBoolean("enabled", true);
    }

    // ---- helpers ----

    private static int idOf(View view, String name) {
        return view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
    }

    private static Object field(Object target, String name) throws Exception {
        if (target == null) return null;
        Field field = target.getClass().getField(name);
        return field.get(target);
    }

    /** Epoch seconds from a Joda DateTime (getMillis) or a java.util.Date (getTime). */
    private static long epochSec(Object dateTime) throws Exception {
        if (dateTime == null) return 0;
        for (String method : new String[]{"getMillis", "getTime"}) {
            try {
                Method m = dateTime.getClass().getMethod(method);
                Object value = m.invoke(dateTime);
                if (value instanceof Number) return ((Number) value).longValue() / 1000;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return 0;
    }
}
