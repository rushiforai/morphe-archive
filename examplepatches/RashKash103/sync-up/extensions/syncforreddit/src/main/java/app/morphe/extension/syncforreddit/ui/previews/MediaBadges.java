package app.morphe.extension.syncforreddit.ui.previews;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.Ids;

/**
 * Sync's media badges moved off the middle of the picture into a corner, as a small label in
 * words or an icon, so the badge stops covering what the picture shows (issue #90).
 *
 * <p>Sync draws a badge by handing its badge view one of a dozen pictures it decoded as the app
 * started, picked by the kind of post and the host of its media. Which one it handed over is read
 * back by comparing it with the same pictures decoded the same way, so none of Sync's own tests
 * has to be repeated, and the view is then given a label of ours and moved into the bottom right
 * corner, above the link's address where the post shows one.
 */
public final class MediaBadges {
    private MediaBadges() {}

    static final String STYLE = "sync_up_media_badge";
    static final String SYNC = "sync";
    static final String WORDS = "words";
    static final String ICONS = "icons";
    static final String DETAILS = "sync_up_media_badge_details";

    /** Each of Sync's badges by its drawable's name, with the kind it stands for. */
    private static final String[][] KINDS = {
            {"play_gif", "gif"}, {"play_video", "video"}, {"play_album", "album"},
            {"play_nsfw", "nsfw"}, {"play_streamable", "streamable"}, {"play_gfycat", "gfycat"},
            {"play_redgifs", "redgifs"}, {"play_giphy", "giphy"}, {"play_external", "external"},
            {"play_spoiler", "spoiler"}, {"play_reddit", "reddit"}, {"play_text", "text"},
    };

    /** Sync's badges decoded as Sync decodes them, by kind, once. */
    @Nullable
    private static Map<String, Bitmap> decoded;

    /** Which kind each of Sync's badge pictures is, by the picture itself. */
    private static final Map<Bitmap, String> KNOWN = new java.util.IdentityHashMap<>();

    /** Each badge view changed here, with what Sync set it to and how it stood. */
    private static final Map<View, Object[]> CHANGED =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    public static boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    /** Called as Sync sets a badge view up; settled a frame later, after anything else has. */
    public static void settled(View badge, @Nullable xa.d post) {
        if (!isPatchIncluded() || !(badge instanceof ImageView)) return;
        // A spoiler hidden as NSFW previews are says so, where Sync's own badge names only the
        // media's host once there is one.
        boolean spoiler = post != null && HiddenPreviews.spoilerHidden(post);
        // How long a video runs and how many pictures a gallery holds, where known: the badge
        // decides which applies once it knows what kind it is.
        int seconds = 0;
        int pictures = 0;
        String id = null;
        if (post != null && SyncUpSettings.flag(DETAILS, true)) {
            try {
                seconds = post.E0();
                id = post.U();
                if (id != null) {
                    pictures = GalleryCounts.of(id);
                    // Sync keeps a length only for a video Reddit hosts; a GIF's or a RedGifs'
                    // is what the listing said, or what its MP4 says once read.
                    if (seconds <= 0) seconds = GalleryCounts.seconds(id);
                    if (seconds <= 0) readLater((ImageView) badge, id, spoiler, pictures);
                }
            } catch (Throwable ignored) {
                // Without the detail.
            }
        }
        if (id != null) SHOWING.put(badge, id);
        else SHOWING.remove(badge);
        // Settled before the next frame is drawn, from the badge's pre-draw listener: settling a
        // posted moment later let a rebound row, such as one just voted on, draw a frame of
        // Sync's own badge in the middle first. The post is there for a badge not on the screen.
        PENDING.put(badge, new Object[] {spoiler, seconds, pictures});
        badge.post(() -> settlePending((ImageView) badge));
        follow((ImageView) badge);
    }

    /** Which post each badge view was last set up for. */
    private static final Map<View, String> SHOWING =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Reads a GIF's length off the drawing thread, two at a time. */
    private static final java.util.concurrent.ExecutorService READER =
            java.util.concurrent.Executors.newFixedThreadPool(2, task -> {
                Thread thread = new Thread(task, "sync-up-gif-lengths");
                thread.setDaemon(true);
                return thread;
            });

    /**
     * Asks a GIF's MP4 how long it runs, once per post, and gives the badge its length when the
     * answer comes, if it is still showing that post.
     */
    private static void readLater(ImageView badge, String id, boolean spoiler, int pictures) {
        String address = GalleryCounts.takeMp4(id);
        if (address == null) return;
        READER.execute(() -> {
            int seconds = GalleryCounts.readSeconds(id, address);
            if (seconds <= 0) return;
            badge.post(() -> {
                if (!id.equals(SHOWING.get(badge))) return;
                PENDING.put(badge, new Object[] {spoiler, seconds, pictures});
                settlePending(badge);
            });
        });
    }

    /** What each badge view was last set up with, until it is settled. */
    private static final Map<View, Object[]> PENDING =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static void settlePending(ImageView badge) {
        Object[] pending = PENDING.remove(badge);
        if (pending == null) return;
        settle(badge, (Boolean) pending[0], (Integer) pending[1], (Integer) pending[2]);
    }

    static String style() {
        return SyncUpSettings.word(STYLE, SYNC);
    }

    private static void settle(ImageView badge, boolean spoiler, int seconds, int pictures) {
        try {
            String style = SyncUpSettings.word(STYLE, SYNC);
            if (spoiler) {
                Bitmap own = decoded(badge.getContext()).get("spoiler");
                if (own != null && !(badge.getDrawable() instanceof Label)) {
                    badge.setImageBitmap(own);
                    badge.setVisibility(View.VISIBLE);
                }
            }
            Drawable showing = badge.getDrawable();
            if (showing instanceof Label) {
                // A row handed another post keeps the label it was given, which may now name the
                // wrong thing: Sync's own picture is put back and read again.
                giveBack(badge);
                showing = badge.getDrawable();
            }
            String kind = showing instanceof BitmapDrawable
                    ? kindOf(badge.getContext(), ((BitmapDrawable) showing).getBitmap()) : null;
            if (SYNC.equals(style) || kind == null || badge.getVisibility() != View.VISIBLE) {
                giveBack(badge);
                return;
            }
            Object[] had = CHANGED.get(badge);
            if (had == null) {
                had = new Object[] {badge.getScaleType(), badge.getTranslationX(),
                        badge.getTranslationY(), null};
                CHANGED.put(badge, had);
            }
            had[3] = showing;
            badge.setScaleType(ImageView.ScaleType.CENTER);
            badge.setImageDrawable(new Label(badge.getContext(), kind, ICONS.equals(style),
                    detailFor(kind, seconds, pictures)));
            place(badge);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "badges: could not settle a badge: " + ex);
        }
    }

    /** Sync's own picture and place back, where nothing of ours is wanted. */
    private static void giveBack(ImageView badge) {
        Object[] had = CHANGED.remove(badge);
        if (had == null) return;
        badge.setScaleType((ImageView.ScaleType) had[0]);
        badge.setTranslationX((Float) had[1]);
        badge.setTranslationY((Float) had[2]);
        if (badge.getDrawable() instanceof Label && had[3] instanceof Drawable) {
            badge.setImageDrawable((Drawable) had[3]);
        }
    }

    /** Keeps a badge in its corner as its picture's frame changes size. */
    private static void follow(ImageView badge) {
        if (badge.getTag(FOLLOWING) != null) return;
        badge.setTag(FOLLOWING, Boolean.TRUE);
        badge.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                // A row scrolled away goes on being asked, as the window's frames do.
                if (!badge.isAttachedToWindow()) return true;
                settlePending(badge);
                if (CHANGED.containsKey(badge)) place(badge);
                return true;
            }
        });
    }

    private static final int FOLLOWING = 0x7E00000B;

    /** Into the bottom right corner of what it is drawn over, by translation alone. */
    private static void place(ImageView badge) {
        if (!(badge.getParent() instanceof ViewGroup)) return;
        ViewGroup frame = (ViewGroup) badge.getParent();
        float density = badge.getResources().getDisplayMetrics().density;
        Drawable label = badge.getDrawable();
        if (label == null) return;
        int inset = Math.round(8 * density);
        float labelWidth = label.getIntrinsicWidth();
        float labelHeight = label.getIntrinsicHeight();
        // The label is drawn in the middle of the badge view, so its edges are worked out from there.
        float centerX = badge.getLeft() + badge.getWidth() / 2f;
        float centerY = badge.getTop() + badge.getHeight() / 2f;
        float wantRight = frame.getWidth() - inset;
        float wantBottom = frame.getHeight() - inset - addressAbove(frame, badge);
        float x = wantRight - labelWidth / 2f - centerX;
        float y = wantBottom - labelHeight / 2f - centerY;
        if (badge.getTranslationX() != x) badge.setTranslationX(x);
        if (badge.getTranslationY() != y) badge.setTranslationY(y);
    }

    /** How much of the foot of the frame the link's address takes, where it is shown there. */
    private static int addressAbove(ViewGroup frame, View badge) {
        int id = Ids.id("url_label");
        View address = id == 0 ? null : frame.findViewById(id);
        if (address == null || address == badge || address.getVisibility() != View.VISIBLE) return 0;
        return Math.max(0, frame.getHeight() - address.getTop());
    }

    /** Which of Sync's badges a picture is, or null where it is none of them. */
    @Nullable
    private static String kindOf(Context context, @Nullable Bitmap shown) {
        if (shown == null) return null;
        synchronized (KNOWN) {
            if (KNOWN.containsKey(shown)) return KNOWN.get(shown);
        }
        Map<String, Bitmap> all = decoded(context);
        String found = null;
        for (Map.Entry<String, Bitmap> each : all.entrySet()) {
            if (each.getValue() != null && shown.sameAs(each.getValue())) {
                found = each.getKey();
                break;
            }
        }
        synchronized (KNOWN) {
            KNOWN.put(shown, found);
        }
        return found;
    }

    private static synchronized Map<String, Bitmap> decoded(Context context) {
        if (decoded != null) return decoded;
        Map<String, Bitmap> all = new HashMap<>();
        Resources resources = context.getResources();
        // As Sync decodes them as the app starts, so the two compare alike.
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = true;
        for (String[] kind : KINDS) {
            int id = Ids.drawable(kind[0]);
            if (id == 0) continue;
            try {
                all.put(kind[1], BitmapFactory.decodeResource(resources, id, options));
            } catch (Throwable ignored) {
                // That badge is then left as Sync drew it.
            }
        }
        decoded = all;
        return all;
    }

    /** What a kind says in words. */
    /** How long a video runs, or how many pictures a gallery holds; null where neither. */
    @Nullable
    static String detailFor(String kind, int seconds, int pictures) {
        if ((isVideo(kind) || kind.equals("gif") || kind.equals("giphy")) && seconds > 0) {
            int hours = seconds / 3600;
            int minutes = seconds / 60 % 60;
            int rest = seconds % 60;
            return hours > 0 ? String.format(java.util.Locale.US, "%d:%02d:%02d", hours, minutes, rest)
                    : String.format(java.util.Locale.US, "%d:%02d", minutes, rest);
        }
        if (kind.equals("album") && pictures > 1) return String.valueOf(pictures);
        return null;
    }

    static boolean isVideo(String kind) {
        return kind.equals("video") || kind.equals("reddit") || kind.equals("streamable")
                || kind.equals("redgifs") || kind.equals("gfycat");
    }

    static String wordsFor(String kind) {
        switch (kind) {
            case "gif": return "GIF";
            case "video": return "Video \u25B6";
            case "album": return "Album";
            case "nsfw": return "NSFW";
            case "streamable": return "Streamable \u25B6";
            case "gfycat": return "Gfycat \u25B6";
            case "redgifs": return "RedGifs \u25B6";
            case "giphy": return "Giphy";
            case "external": return "Link";
            case "spoiler": return "Spoiler";
            case "reddit": return "Reddit \u25B6";
            default: return "Text";
        }
    }

    /**
     * A small label in a corner: words on a dark pill, or an icon where the kind has one that
     * says it plainly. NSFW and spoiler are always words, since no icon says either, and NSFW is
     * red, as Reddit marks it.
     */
    static final class Label extends Drawable {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF pill = new RectF();
        private final Path shape = new Path();
        private final String words;
        private final String icon;
        private final float density;
        private final int width;
        private final int height;

        Label(Context context, String kind, boolean icons, @Nullable String detail) {
            density = context.getResources().getDisplayMetrics().density;
            boolean video = isVideo(kind);
            icon = !icons ? null : video ? "play" : kind.equals("album") ? "album"
                    : kind.equals("external") ? "link" : kind.equals("text") ? "text" : null;
            String named = wordsFor(kind);
            if (icon != null) {
                words = detail == null ? "" : detail;
            } else if (detail == null) {
                words = named;
            } else if (video) {
                words = named.replace(" \u25B6", "") + " " + detail + " \u25B6";
            } else {
                words = named + " \u00B7 " + detail;
            }
            fill.setColor(kind.equals("nsfw") ? 0xE6D32F2F : 0xB3000000);
            ink.setColor(0xFFFFFFFF);
            ink.setTextSize(11 * density);
            ink.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            ink.setStrokeCap(Paint.Cap.ROUND);
            ink.setStrokeJoin(Paint.Join.ROUND);
            height = Math.round(20 * density);
            width = icon == null ? Math.round(ink.measureText(words) + 12 * density)
                    : words.isEmpty() ? Math.round(24 * density)
                    : Math.round(20 * density + ink.measureText(words) + 8 * density);
        }

        @Override public int getIntrinsicWidth() { return width; }
        @Override public int getIntrinsicHeight() { return height; }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect bounds = getBounds();
            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();
            pill.set(cx - width / 2f, cy - height / 2f, cx + width / 2f, cy + height / 2f);
            canvas.drawRoundRect(pill, height / 2f, height / 2f, fill);
            if (icon == null) {
                ink.setStyle(Paint.Style.FILL);
                Paint.FontMetrics metrics = ink.getFontMetrics();
                float baseline = cy - (metrics.ascent + metrics.descent) / 2f;
                ink.setTextAlign(Paint.Align.CENTER);
                canvas.drawText(words, cx, baseline, ink);
                return;
            }
            float s = 5 * density;
            shape.reset();
            if (!words.isEmpty()) {
                // The icon at the start of the pill and the detail after it.
                ink.setStyle(Paint.Style.FILL);
                Paint.FontMetrics metrics = ink.getFontMetrics();
                float baseline = cy - (metrics.ascent + metrics.descent) / 2f;
                ink.setTextAlign(Paint.Align.LEFT);
                canvas.drawText(words, pill.left + 20 * density, baseline, ink);
                cx = pill.left + 11 * density;
            }
            switch (icon) {
                case "play":
                    ink.setStyle(Paint.Style.FILL);
                    shape.moveTo(cx - s * 0.7f, cy - s);
                    shape.lineTo(cx + s, cy);
                    shape.lineTo(cx - s * 0.7f, cy + s);
                    shape.close();
                    canvas.drawPath(shape, ink);
                    break;
                case "album":
                    ink.setStyle(Paint.Style.STROKE);
                    ink.setStrokeWidth(1.5f * density);
                    canvas.drawRoundRect(new RectF(cx - s, cy - s * 0.5f, cx + s * 0.5f, cy + s),
                            1.5f * density, 1.5f * density, ink);
                    shape.moveTo(cx - s * 0.5f, cy - s);
                    shape.lineTo(cx + s, cy - s);
                    shape.lineTo(cx + s, cy + s * 0.5f);
                    canvas.drawPath(shape, ink);
                    break;
                case "link":
                    ink.setStyle(Paint.Style.STROKE);
                    ink.setStrokeWidth(1.5f * density);
                    shape.moveTo(cx - s * 0.6f, cy + s * 0.6f);
                    shape.lineTo(cx + s * 0.8f, cy - s * 0.8f);
                    shape.moveTo(cx - s * 0.1f, cy - s * 0.8f);
                    shape.lineTo(cx + s * 0.8f, cy - s * 0.8f);
                    shape.lineTo(cx + s * 0.8f, cy + s * 0.1f);
                    canvas.drawPath(shape, ink);
                    break;
                default:
                    ink.setStyle(Paint.Style.STROKE);
                    ink.setStrokeWidth(1.5f * density);
                    for (int line = -1; line <= 1; line++) {
                        float y = cy + line * s * 0.6f;
                        canvas.drawLine(cx - s, y, cx + (line == 1 ? s * 0.3f : s), y, ink);
                    }
                    break;
            }
        }

        @Override public void setAlpha(int alpha) { fill.setAlpha(alpha); ink.setAlpha(alpha); }
        @Override public void setColorFilter(@Nullable ColorFilter filter) { ink.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
