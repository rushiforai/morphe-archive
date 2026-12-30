package app.southstar21.extension.youtubemusic.liquidglass;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ComposeShader;
import android.graphics.LightingColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageView;

import java.util.Arrays;

import app.southstar21.extension.youtubemusic.Res;
import app.southstar21.extension.youtubemusic.player.FullScreenArt;
import app.southstar21.extension.youtubemusic.playercolor.PlayerColorPatch;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * The full player with the album art across the whole top of the screen (see {@link FullScreenArt}).
 * YouTube Music lays two shades over the page there, near black under the art, which hid the blurred
 * cover. While that look shows, both shades are drawn here instead: the art softens and melts into
 * the page's blurred cover, which carries on to the bottom, only as dark as the text over it needs.
 * And the glass gets what is on screen at its place: the art for the top row, the darkened blurred
 * cover for the buttons under the song.
 * <p>
 * YouTube Music fades its shades as the cover turns square and as the player slides, and ours, being
 * the same views' backgrounds, fade with them; once they're gone they get their own back. Every
 * picture is rendered once per song. With YouTube Music's own background (a neutral player color)
 * its shades stay, and the glass draws those; Lightweight glass, painted and see-through, needs none
 * of this.
 */
@SuppressLint("NewApi")
final class FullScreenCover {
    /** The art's picture for the glass and the blend is this many times smaller. */
    private static final int LIGHT_SCALE = 4;
    private static final long FADE_MS = 450, SHOW_MS = 200;
    /** YouTube Music may hide the art this long without there being a video. */
    private static final long BLINK_MS = 100;
    /** YouTube Music fades its shades to a new song's color within this. */
    private static final long OWN_FADE_MS = 700;
    /** Steps of each fade. */
    private static final int STEPS = 20;
    /** The art itself is brighter in places than its blurred picture. */
    private static final float SHARPER = 1.1f;
    /** Dark covers keep a little shade behind the status bar. */
    private static final float MIN_TOP_SHADE = 0.15f, MAX_TOP_SHADE = 0.85f;
    /** The queue sheet is a little darker than the page, to stand apart from it. */
    private static final float SHEET_DIM = 0.82f;
    private static final float ARTIST_MAX = CoverBlend.brightestBehind(CoverBlend.ARTIST_ALPHA);
    private static final float TIME_MAX = CoverBlend.brightestUnder(CoverBlend.TIME_GREY);
    private static final float WHITE_MAX = CoverBlend.brightestBehind(1f);

    private final MiniPlayerGlass host;
    private final MiniPlayerBackground background;
    private final ViewGroup page;
    private final float density;
    private final int topId, bottomId, songId, controlsId, rowId, pagerId, pageArtId;
    private View top, bottom, song, controls, row;
    private ViewGroup pager;
    private final Shade topShade = new Shade(true), bottomShade = new Shade(false);

    /** 1 with the art across the screen, 0 with the square one. */
    private float amount;
    private final VideoLight video;
    /** The same for the queue sheet, which keeps its look while it's pulled up. */
    private float sheetAmount;
    private int sheetVersion;

    // Where things are on the page, as they rest with the art across the screen.
    private boolean measured;
    /** The blend's start and end (just over the title), the times' top, the top shade's end. */
    private int start, textTop, timesTop, shadeEnd, rowTop, rowBottom;
    private int geometry;

    FullScreenCover(Activity activity, MiniPlayerGlass host, MiniPlayerBackground background) {
        this.host = host;
        this.background = background;
        page = host.page;
        density = page.getResources().getDisplayMetrics().density;
        video = new VideoLight(page, density);
        topId = Res.id(activity, "player_page_scrim_top");
        bottomId = Res.id(activity, "player_page_scrim_bottom");
        songId = Res.id(activity, "current_song_view");
        controlsId = Res.id(activity, "music_playback_controls");
        rowId = Res.id(activity, "player_top_controls");
        pagerId = Res.id(activity, "player_view_pager");
        pageArtId = Res.id(activity, "swipeable_thumbnail");
        modulate.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.MULTIPLY));
    }

    /**
     * Runs every frame the full player shows.
     *
     * @param own    YouTube Music's own background shows instead of the blurred cover
     * @param pulled the queue sheet is pulled up
     * @param still  the queue sheet isn't up, and no finger is on the screen to move anything
     * @return whether the glass has to be drawn again
     */
    boolean update(boolean relayout, boolean own, boolean pulled, boolean still, long now) {
        if (Settings.lightweightGlass() || topId == 0 || bottomId == 0
                || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return release();
        }
        if (relayout || top == null || !top.isAttachedToWindow()) {
            top = page.findViewById(topId);
            bottom = page.findViewById(bottomId);
            song = page.findViewById(songId);
            controls = page.findViewById(controlsId);
            row = page.findViewById(rowId);
            View covers = pagerId == 0 ? null : page.findViewById(pagerId);
            // A ViewPager2: its pages are in the list inside it.
            pager = covers instanceof ViewGroup && ((ViewGroup) covers).getChildAt(0) instanceof ViewGroup
                    ? (ViewGroup) ((ViewGroup) covers).getChildAt(0) : null;
        }
        float showing = bottom == null || bottom.getHeight() == 0 || song == null || controls == null || row == null
                ? 0f : FullScreenArt.amount(top);
        boolean slid = swipe(now);
        ahead();
        if (showing == 0f) {
            // All the way up the queue sheet has the whole screen, and YouTube Music's shades are
            // gone: the sheet goes on as it is.
            float sheet = pulled && !own && !neutralSheet() ? sheetAmount : 0f;
            if (sheet == 0f) return release();
            heavy();
            return releaseShades();
        }
        boolean changed = showing != amount;
        amount = showing;
        if (!pulled) sheetTo(own || neutralSheet() ? 0f : showing);
        boolean upper = false;
        if ((!measured || showing == 1f && still) && measure()) upper = true;
        if (slid) changed = true;
        if (light(now, still)) upper = true;
        if (follow()) changed = true;
        if (video.update(video(), !pulled && still || !Interaction.touching() && video.alpha() == 0f, now)) changed = true;
        if (anchor()) changed = true;
        if (upper) changed = true;
        if (own) {
            topShade.giveBack();
            bottomShade.giveBack();
            if (top.getBackground() != ownTop || bottom.getBackground() != ownBottom) {
                ownTop = top.getBackground();
                ownBottom = bottom.getBackground();
                ownSince = now;
            }
            return changed || now - ownSince < OWN_FADE_MS;
        }
        if (heavy()) changed = true;
        topShade.put(top);
        bottomShade.put(bottom);
        if (upper) topShade.invalidateSelf();
        if (changed) bottomShade.invalidateSelf();
        return changed;
    }

    /** YouTube Music's shades as they were. Returns whether they weren't. */
    boolean release() {
        sheetTo(0f);
        video.clear();
        return releaseShades();
    }

    private boolean releaseShades() {
        topShade.giveBack();
        bottomShade.giveBack();
        if (amount == 0f) return false;
        amount = 0f;
        return true;
    }

    /** The queue sheet has a neutral color of its own (Neutral player color). */
    private static boolean neutralSheet() {
        return PlayerColorPatch.isIncluded() && Settings.queueColor();
    }

    private void sheetTo(float amount) {
        if (sheetAmount == amount) return;
        sheetAmount = amount;
        sheetVersion++;
    }

    // region Where things are

    private int atX, atY;

    /** {@code view}'s place on the page, into {@link #atX} and {@link #atY}. */
    private boolean locate(View view) {
        float x = 0f, y = 0f;
        for (View v = view; v != page; ) {
            x += v.getLeft() + v.getTranslationX();
            y += v.getTop() + v.getTranslationY();
            ViewParent p = v.getParent();
            if (!(p instanceof View)) return false;
            v = (View) p;
        }
        atX = Math.round(x);
        atY = Math.round(y);
        return true;
    }

    /** Where the art is now, from where it rests with the art across the screen (see {@link #litThumb}). */
    private final Matrix moved = new Matrix(), way = new Matrix(), step = new Matrix();
    private final float[] values = new float[9];
    private float moveX, moveY, scaleX = 1f, scaleY = 1f;
    /** The art's sides now. */
    private final RectF sides = new RectF(), sidesNow = new RectF();

    /** The view the art shows in: YouTube Music's thumbnail, or the page the songs' pager rests on. */
    private View art;
    /** The pager's page nearest the middle, where it was, and whether the pager rested on it. */
    private View nearest;
    private float nearestX;
    private boolean rested;

    /**
     * Finds {@link #art}. Returns whether the songs' covers are being swiped: YouTube Music slides
     * them past in a pager then, and hides the thumbnail. It doesn't always give the art back to the
     * thumbnail afterwards. With a video both are left out: the pager is there, but see-through.
     */
    private boolean pages() {
        Drawable cover = host.coverImage();
        View thumbnail = host.thumbnail;
        art = thumbnail;
        if (thumbnail != null) coverNow = cover;
        if (pager == null || thumbnail == null || !hidden(thumbnail) || !pager.isShown() || alphaOf(pager) == 0f) {
            nearest = null;
            rested = false;
            return false;
        }
        View page = null;
        for (int i = 0; i < pager.getChildCount(); i++) {
            View child = pager.getChildAt(i);
            if (page == null || Math.abs(child.getX()) < Math.abs(page.getX())) page = child;
        }
        if (page == null) return true;
        float x = page.getX();
        rested = CoverBlend.rests(rested, page == nearest, x, nearestX, Interaction.touching());
        nearest = page;
        nearestX = x;
        if (!rested) {
            // Nothing else may move any more: looked at once more.
            if (Math.abs(x) <= 0.5f && !Interaction.touching()) this.page.postInvalidateOnAnimation();
            return true;
        }
        View image = page.findViewById(pageArtId);
        art = image;
        coverNow = image instanceof ImageView ? sized(((ImageView) image).getDrawable()) : null;
        return false;
    }

    /** A video plays where the art would be. */
    private boolean video() {
        return host.thumbnail != null && !swiping && art == host.thumbnail && hidden(art);
    }

    /** The cover in {@link #art}, or null. */
    private Drawable coverNow;

    private static Drawable sized(Drawable d) {
        return d != null && d.getIntrinsicWidth() > 0 && d.getIntrinsicHeight() > 0 ? d : null;
    }

    /** The same picture: each of YouTube Music's views may have a drawable of its own for it. */
    private static boolean same(Drawable a, Drawable b) {
        return a == b || a instanceof BitmapDrawable && b instanceof BitmapDrawable
                && ((BitmapDrawable) a).getBitmap() == ((BitmapDrawable) b).getBitmap();
    }

    /** While songs are swiped: the page the recorded art is on. */
    private View swiped;
    /** The recorded art showed when the swipe began, not a video. */
    private boolean swipedArt;
    private boolean swiping;
    /** The recorded art was swiped off the screen, and the next one isn't recorded yet. */
    private boolean gone;
    private long goneSince;
    /** The art recorded before went off the screen: it doesn't fade out under the new one. */
    private boolean replaced;
    /** How much of the recorded art's blend there is after a swipe. */
    private float blend = 1f;
    private long blendStep;

    /** YouTube Music hides the art and slides the songs' covers past while they're swiped. */
    private boolean swipe(long now) {
        boolean before = swiping;
        swiping = pages();
        if (swiping) {
            if (!before) {
                swiped = null;
                swipedArt = lightAlpha > 0f;
                for (int i = 0; i < pager.getChildCount(); i++) {
                    View child = pager.getChildAt(i);
                    if (swiped == null || Math.abs(child.getX()) < Math.abs(swiped.getX())) swiped = child;
                }
            }
            lastShown = now;
            return false;
        }
        if (before) {
            gone = swiped == null || swiped.getParent() != pager || Math.abs(swiped.getX()) > 1f;
            goneSince = now;
            swiped = null;
            if (gone) blend = 0f;
        }
        // The next song has the same cover: there won't be another.
        if (gone && coverNow != null && now - goneSince > 1000) gone = false;
        float last = blend;
        if (!gone && blend < 1f) blend = Math.min(1f, blend + Math.min(50, now - blendStep) / (float) SHOW_MS);
        blendStep = now;
        if (gone || blend < 1f) page.postInvalidateOnAnimation();
        return before || blend != last;
    }

    /** Hidden, or in a view that is. */
    private boolean hidden(View view) {
        if (view.getVisibility() != View.VISIBLE) return true;
        for (View v = view; v.getParent() instanceof View; ) {
            v = (View) v.getParent();
            if (v == page) return false;
            if (v.getVisibility() != View.VISIBLE) return true;
        }
        return false;
    }

    /**
     * Keeps the blend on the art while that turns square or shrinks into the mini player: left where
     * it was, a blurred copy of the art showed beside it. Returns whether the art moved.
     */
    private boolean follow() {
        View view = art;
        if (lights[light] == null || litThumb.isEmpty() || view == null || view.getHeight() == 0) return false;
        if (swiping) {
            if (swiped == null) return false;
            // Off the pager altogether: off the screen.
            float x = swiped.getParent() == pager ? swiped.getX() : -page.getWidth();
            way.setTranslate(x, 0f);
            sidesNow.set(litThumb);
            sidesNow.offset(x, 0f);
            return moveTo();
        }
        // Its height decides how large the picture is in it: the sides are what's cut off.
        float crop = view.getHeight() / (float) litThumb.height();
        way.setScale(crop, crop);
        way.preTranslate(-litThumb.left, -litThumb.top);
        way.postTranslate((view.getWidth() - litThumb.width() * crop) / 2f, 0f);
        sidesNow.set(0, 0, view.getWidth(), view.getHeight());
        for (View v = view; v != page; ) {
            step.set(v.getMatrix());
            step.postTranslate(v.getLeft(), v.getTop());
            way.postConcat(step);
            step.mapRect(sidesNow);
            ViewParent p = v.getParent();
            if (!(p instanceof View)) return false;
            v = (View) p;
        }
        return moveTo();
    }

    private boolean moveTo() {
        if (way.equals(moved) && sidesNow.equals(sides)) return false;
        moved.set(way);
        sides.set(sidesNow);
        moved.getValues(values);
        moveX = values[Matrix.MTRANS_X];
        moveY = values[Matrix.MTRANS_Y];
        scaleX = values[Matrix.MSCALE_X];
        scaleY = values[Matrix.MSCALE_Y];
        return true;
    }

    /**
     * Where the blend is on the art: a height on the page at rest is at {@code y * anchorScale + anchorY}
     * of the recorded art's place. With the art across the screen it goes where the song's title goes;
     * then, as the art shrinks, it stays on the art.
     */
    private float anchorScale = 1f, anchorY;
    /** How far down the blend starts under its place on the art. */
    private int lower;
    /** The bottom of the top row now. */
    private int rowEnd;
    private final float[] placed = new float[4];

    /**
     * Keeps the blend where it belongs, moved as it is: nothing is measured or made again for it.
     * YouTube Music's lower shade, which the blend is drawn in, can start further down than the blend
     * while the page shrinks into the mini player. The blend starts with it then: cut off at its
     * edge, it left a line across the art. Returns whether the blend moved.
     */
    private boolean anchor() {
        if (amount == 1f && locate(song)) {
            anchorScale = 1f / scaleY;
            anchorY = (atY - songTop - moveY) / scaleY;
        }
        if (locate(row)) rowEnd = atY + row.getHeight();
        lower = locate(bottom) ? Math.max(0, atY - Math.round(moveY + scaleY * onArt(start))) : 0;
        float scale = scaleY * anchorScale, y = moveY + scaleY * onArt(0) + lower;
        if (placed[0] == anchorScale && placed[1] == anchorY && placed[2] == scale && placed[3] == y) return false;
        placed[0] = anchorScale;
        placed[1] = anchorY;
        placed[2] = scale;
        placed[3] = y;
        return true;
    }

    /** Where the blend's height {@code y} is on the recorded art. */
    private float onArt(float y) {
        return y * anchorScale + anchorY;
    }

    /** From the art's place at rest to where it is now, only as wide as it is. */
    private void toArt(Canvas canvas) {
        canvas.clipRect(sides.left, -page.getHeight(), sides.right, 2 * page.getHeight());
        canvas.translate(moveX, moveY);
        canvas.scale(scaleX, scaleY);
    }

    /** The song's title's top at rest. */
    private int songTop;
    /** What the last frame found, to see that nothing moves. */
    private final int[] found = new int[6], seen = new int[6];

    /**
     * Where things rest. Only while they do: measured on their way, with the queue sheet pulled up
     * say, every frame changed all that's worked out from it.
     */
    private boolean measure() {
        if (!locate(song)) return false;
        int title = atY, text = atY - Math.round(8 * density);
        if (!locate(controls)) return false;
        int times = Math.max(text + 1, atY);
        if (!locate(row)) return false;
        int rowAt = atY, rowEnd = atY + row.getHeight();
        if (!locate(bottom)) return false;
        // YouTube Music starts its shade well above the title; never too short to look smooth.
        int from = Math.max(0, Math.min(atY, text - Math.round(120 * density)));
        if (measured && from == start && text == textTop && times == timesTop && rowAt == rowTop
                && rowEnd == rowBottom && top.getHeight() == shadeEnd) return false;
        found[0] = from;
        found[1] = text;
        found[2] = times;
        found[3] = rowAt;
        found[4] = rowEnd;
        found[5] = top.getHeight();
        if (measured && !Arrays.equals(found, seen)) {
            System.arraycopy(found, 0, seen, 0, found.length);
            page.postInvalidateOnAnimation();
            return false;
        }
        measured = true;
        songTop = title;
        start = from;
        textTop = text;
        timesTop = times;
        rowTop = rowAt;
        rowBottom = rowEnd;
        shadeEnd = Math.max(1, top.getHeight());
        geometry++;
        shades();
        return true;
    }

    // endregion

    // region The art, lightly blurred: the glass over it, and the first half of the blend

    /** A picture rendered once: a bitmap, or (Android 13) a node whose blur a layer keeps. */
    private static final class Picture {
        Bitmap bitmap;
        RenderNode node, held;
        /** Where it goes on the page, with what the art's view cuts off its sides. */
        final RectF at = new RectF();
        /** How much that is on each side. */
        int beside;

        void at(Rect thumb) {
            at.set(thumb.left - beside, thumb.top, thumb.right + beside, thumb.bottom);
        }

        /** How bright each of the bitmap's rows is. */
        float[] rows;
        /** The black over the art's top, and the glass's own: from those. */
        float shade = MAX_TOP_SHADE, glass;
    }

    private final Picture[] lights = new Picture[2];
    private int light;
    private Drawable lit;
    private long lightSince = -FADE_MS;
    private final Rect thumb = new Rect(), litThumb = new Rect();
    private long lastShown;
    /** How much of the art shows: gone for a video, or hidden by Player tweaks. */
    private float lightAlpha;
    private long lightStep;

    /** The picture being made: of this cover, for this place. */
    private Drawable asked;
    private final Rect askedThumb = new Rect();
    private int asks;
    private boolean arrived;

    private boolean light(long now, boolean still) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false;
        Drawable cover = coverNow;
        View view = art;
        boolean changed = arrived;
        arrived = false;
        if (cover != null && view.getVisibility() == View.VISIBLE) lastShown = now;
        // Another patch draws in the art's place (Morphe Patches' Animated artwork or Apple Music player).
        boolean taken = view instanceof ImageView && ((ImageView) view).getImageAlpha() == 0;
        // Recorded where it rests: the same place two frames in a row.
        if (cover != null && !taken && !swiping && amount == 1f && still && view.getWidth() > 0 && view.getHeight() > 0 && locate(view)) {
            boolean rests = thumb.left == atX && thumb.top == atY && thumb.width() == view.getWidth()
                    && thumb.height() == view.getHeight();
            thumb.set(atX, atY, atX + view.getWidth(), atY + view.getHeight());
            // One picture per cover and size.
            boolean same = same(cover, lit) && thumb.width() == litThumb.width() && thumb.height() == litThumb.height();
            boolean coming = same(cover, asked) && thumb.equals(askedThumb);
            if (same && thumb.equals(litThumb) || coming) {
                // As it is.
            } else if (!rests) {
                // Nothing else may move on the page now: looked at once more.
                page.postInvalidateOnAnimation();
            } else if (same) {
                litThumb.set(thumb);
                lights[light].at(thumb);
                shades(lights[light]);
                changed = true;
            } else {
                record(view, cover, thumb);
            }
        }
        boolean shown = lights[light] != null && cover != null && now - lastShown < BLINK_MS
                && !taken && (!swiping || swipedArt) && alphaOf(view) > 0.5f;
        float target = shown ? 1f : 0f;
        if (lightAlpha != target) {
            float step = Math.min(50, now - lightStep) / (float) SHOW_MS;
            lightAlpha = shown ? Math.min(1f, lightAlpha + step) : Math.max(0f, lightAlpha - step);
            page.postInvalidateOnAnimation();
            changed = true;
        }
        lightStep = now;
        if (now - lightSince < FADE_MS + 50) {
            page.postInvalidateOnAnimation();
            changed = true;
        }
        return changed;
    }

    private float alphaOf(View view) {
        float alpha = 1f;
        for (View v = view; v != page && v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            alpha *= v.getAlpha();
        }
        return alpha;
    }

    private float lightFade(long now) {
        return Math.max(0f, Math.min(1f, (now - lightSince) / (float) FADE_MS));
    }

    /** The page's size {@link #litThumb} was seen at. */
    private int litWidth, litHeight;

    /**
     * A new song's picture, made as soon as there's a cover for it: for where the last one rests,
     * wherever the art is now. With the queue sheet up, or the player closed, the last song's would
     * show over the new cover on the way back until all of it rests.
     */
    private void ahead() {
        View view = art;
        Drawable cover = coverNow;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || cover == null || same(cover, lit) || same(cover, asked)
                || litThumb.isEmpty() || litWidth != page.getWidth() || litHeight != page.getHeight() || swiping
                || view.getWidth() == 0 || view.getHeight() == 0
                || view instanceof ImageView && ((ImageView) view).getImageAlpha() == 0) return;
        record(view, cover, litThumb);
    }

    /**
     * Has the art made into a small blurred picture for its place at rest; the last one shows until
     * it's there. The art's height decides how large the cover is in it, so it can be any size now.
     */
    private void record(View view, Drawable cover, Rect rest) {
        Picture p = new Picture();
        float size = rest.height() / (float) view.getHeight();
        p.beside = beside(view, cover, rest, size);
        p.at(rest);
        int side = p.beside / LIGHT_SCALE;
        int w = Math.max(1, Math.round(p.at.width()) / LIGHT_SCALE), h = Math.max(1, rest.height() / LIGHT_SCALE);
        p.node = new RenderNode("FullScreenCover");
        // The glass's own blur, as on the tab bar.
        float blur = Math.max(1f, NavbarStyle.get().blurDp * density / LIGHT_SCALE);
        p.node.setRenderEffect(RenderEffect.createBlurEffect(blur, blur, Shader.TileMode.CLAMP));
        p.node.setPosition(0, 0, w, h);
        RecordingCanvas rc = p.node.beginRecording(w, h);
        try {
            rc.scale(w / p.at.width(), h / p.at.height());
            rc.translate((p.at.width() - view.getWidth() * size) / 2f, 0f);
            rc.scale(size, size);
            if (p.beside > 0) {
                // Its view cuts a wide cover off at its own sides: what's beside it would stay empty.
                rc.concat(((ImageView) view).getImageMatrix());
                cover.draw(rc);
            } else {
                // As its view shows it: with its black bars cut off.
                view.draw(rc);
            }
        } finally {
            p.node.endRecording();
        }
        asked = cover;
        askedThumb.set(rest);
        int ask = ++asks;
        if (!BlurredCover.supported()) {
            arrive(p, cover);
            return;
        }
        BlurredCover.render(p.node, w, h, side, (bitmap, rows) -> {
            // The song changed again meanwhile.
            if (ask != asks) return;
            p.bitmap = bitmap;
            p.rows = rows;
            arrive(p, cover);
        });
    }

    private final RectF image = new RectF();

    /**
     * How much of the cover its view cuts off on each side, as far as it can show: it gets as low as
     * it's wide while the queue sheet is pulled up, and shows the cover's sides on the way. With them
     * in the picture, that's only moved along.
     */
    private int beside(View view, Drawable cover, Rect rest, float size) {
        if (!(view instanceof ImageView)) return 0;
        image.set(0, 0, cover.getIntrinsicWidth(), cover.getIntrinsicHeight());
        ((ImageView) view).getImageMatrix().mapRect(image);
        float middle = view.getWidth() / 2f;
        float half = Math.min(middle - image.left, image.right - middle) * size;
        return Math.max(0, (int) (Math.min(half, rest.height() / 2f) - rest.width() / 2f));
    }

    /** The picture is there: it fades in. */
    private void arrive(Picture p, Drawable cover) {
        if (p.bitmap != null) {
            p.node.discardDisplayList();
            p.node = null;
        } else {
            p.held = Layers.holder("FullScreenCoverLayer");
            Layers.hold(p.held, p.node);
        }
        long now = android.os.SystemClock.uptimeMillis();
        // A second image while fading in replaces the first, as in the page's backdrop.
        if (lights[light] != null && !same(cover, lit) && now - lightSince >= FADE_MS) {
            light ^= 1;
            lightSince = now;
            replaced = gone;
        }
        if (!same(cover, lit)) {
            gone = false;
            blend = 1f;
        }
        lit = cover;
        litThumb.set(askedThumb);
        litWidth = page.getWidth();
        litHeight = page.getHeight();
        asked = null;
        lights[light] = p;
        shades(p);
        arrived = true;
        page.postInvalidateOnAnimation();
    }

    private void shades() {
        for (Picture p : lights) if (p != null) shades(p);
    }

    /** How dark the top has to be over this art: for the white status bar, and for the glass's icons. */
    private void shades(Picture p) {
        float atStatus = 1f - CoverBlend.smooth(rowTop / (float) shadeEnd);
        float rowFrom = (rowTop - p.at.top) / p.at.height(), rowTo = (rowBottom - p.at.top) / p.at.height();
        // The brightest of what's behind the status bar and behind the top row.
        float status = p.rows == null ? 1f : CoverBlend.brightest(p.rows, 0f, rowFrom);
        float row = p.rows == null ? 1f : CoverBlend.brightest(p.rows, rowFrom, rowTo);
        p.shade = Math.max(MIN_TOP_SHADE, Math.min(MAX_TOP_SHADE,
                CoverBlend.shade(status * SHARPER, WHITE_MAX) / Math.max(0.2f, atStatus)));
        float atRow = p.shade * (1f - CoverBlend.smooth((rowTop + rowBottom) / 2f / shadeEnd));
        p.glass = CoverBlend.shade(row * (1f - atRow), CoverBlend.GLASS_MAX);
    }

    // endregion

    // region The page's blurred cover, as dark as the text needs

    /** For each of the page's covers: what to multiply it by at the title, at the times and in the sheet. */
    private final float[][] dims = {{1f, 1f, SHEET_DIM}, {1f, 1f, SHEET_DIM}};
    private int dimsVersion = -1, dimsGeometry = -1;
    private boolean heavyFaded;

    /** Keeps up with the page's backdrop. Returns whether it changed. */
    private boolean heavy() {
        // Its last frame too, once it's all in.
        boolean fading = background.fading(), changed = fading || heavyFaded;
        heavyFaded = fading;
        if (dimsVersion != background.version() || dimsGeometry != geometry) {
            dimsVersion = background.version();
            dimsGeometry = geometry;
            changed = true;
            float h = Math.max(1, page.getHeight());
            // Unknown (Android 12 and 13): dark enough for a white cover.
            float white = 1f - Color.alpha(MiniPlayerBackground.BACKDROP_WASH) / 255f;
            for (int i = 0; i < 2; i++) {
                float[] rows = background.brightness(i);
                float text = rows == null ? white : CoverBlend.brightest(rows, textTop / h, timesTop / h);
                float times = rows == null ? white : CoverBlend.brightest(rows, timesTop / h, 1f);
                float all = rows == null ? white : CoverBlend.brightest(rows, 0f, 1f);
                dims[i][0] = CoverBlend.dim(text, ARTIST_MAX);
                dims[i][1] = Math.min(dims[i][0], CoverBlend.dim(times, TIME_MAX));
                dims[i][2] = CoverBlend.dim(all, TIME_MAX) * SHEET_DIM;
                int grey = Math.round(255 * dims[i][2]);
                sheetDim[i] = new LightingColorFilter(Color.rgb(grey, grey, grey), 0);
            }
        }
        if (changed) sheetVersion++;
        return changed;
    }

    // endregion

    // region Drawing

    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
    private final Paint flat = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint modulate = new Paint(Paint.DITHER_FLAG);
    private final Matrix matrix = new Matrix();
    private final RectF rect = new RectF();
    private final Rect whole = new Rect();
    private final int[] colors = new int[STEPS + 3];
    private final float[] stops = new float[STEPS + 3];
    /** The shaders of each stage's old and new picture, and what they were made for. */
    private final Shader[] made = new Shader[4];
    private final Object[] madeOf = new Object[4];
    private final float[] madeAt = new float[4];
    private final int[] madeFor = new int[4];
    /** The blend and the picture in each, and where they were last moved to. */
    private final Shader[] fades = new Shader[4], images = new Shader[4];
    private final float[] fadeScale = new float[4], fadeY = new float[4];
    private final RectF[] imageAt = {new RectF(), new RectF(), new RectF(), new RectF()};

    /** How much of the lightly blurred art, or of the blurred cover, there is at {@code t} of the blend. */
    private static float mask(boolean soft, float t) {
        return soft ? CoverBlend.smooth(t / 0.45f) : CoverBlend.smooth((t - 0.1f) / 0.9f);
    }

    /**
     * The blend's part of one picture: {@code soft} for the lightly blurred art, else the page's
     * blurred cover. {@code t} is how far the new one is in; the {@code old} one goes under it.
     */
    private Shader fade(boolean soft, boolean old, float t, float[] dim) {
        float end = soft ? textTop : Math.max(page.getHeight(), timesTop + 1);
        float length = Math.max(1f, end - start);
        for (int i = 0; i < stops.length; i++) {
            float y = i <= STEPS ? start + (textTop - start) * i / (float) STEPS : i == STEPS + 1 ? timesTop : end;
            if (soft) y = Math.min(y, textTop);
            float at = (y - start) / Math.max(1f, textTop - start);
            float mask = mask(soft, at);
            float shown = old ? CoverBlend.before(mask, t) : mask * t;
            float light = dim == null ? 1f : at <= 1f ? 1f + (dim[0] - 1f) * CoverBlend.clamp(at)
                    : dim[1];
            int grey = Math.round(light * 255);
            colors[i] = Color.argb(Math.round(shown * 255), grey, grey, grey);
            stops[i] = CoverBlend.clamp((y - start) / length);
        }
        return new LinearGradient(0, start, 0, end, colors, stops, Shader.TileMode.CLAMP);
    }

    /** One picture, from the blend's start down, faded by its mask. */
    private void stage(Canvas canvas, boolean soft, boolean old, int slot, float t, float alpha) {
        if (alpha <= 0f) return;
        Picture picture = soft ? lights[slot] : null;
        Bitmap bitmap = soft ? picture.bitmap : background.cover(slot);
        if (soft) rect.set(picture.at);
        else rect.set(0, 0, page.getWidth(), page.getHeight());
        // The blend was made for where it rests: moved to where it is.
        float scale = soft ? anchorScale : scaleY * anchorScale;
        float move = soft ? anchorY + lower / scaleY : moveY + scaleY * anchorY + lower;
        float left = rect.left, right = rect.right, end = soft ? move + scale * textTop : page.getHeight();
        // Moved down, it would run on under the art.
        if (soft && lower > 0) end = Math.min(end, rect.bottom);
        float start = move + scale * this.start;
        if (start >= end) return;
        int saved = canvas.save();
        if (soft) toArt(canvas);
        int key = (soft ? 0 : 2) + (old ? 1 : 0);
        Object of = bitmap != null ? bitmap : soft ? picture : background;
        int place = soft ? geometry : 31 * geometry + dimsVersion;
        if (made[key] == null || madeOf[key] != of || madeAt[key] != t || madeFor[key] != place) {
            Shader fade = fade(soft, old, t, soft ? null : dims[slot]);
            fades[key] = fade;
            if (bitmap != null) {
                images[key] = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                fade = new ComposeShader(images[key], fade, PorterDuff.Mode.MULTIPLY);
            }
            made[key] = fade;
            imageAt[key].setEmpty();
            madeOf[key] = of;
            madeAt[key] = t;
            madeFor[key] = place;
            fadeScale[key] = Float.NaN;
        }
        if (fadeScale[key] != scale || fadeY[key] != move) {
            fadeScale[key] = scale;
            fadeY[key] = move;
            matrix.setScale(1f, scale);
            matrix.postTranslate(0f, move);
            fades[key].setLocalMatrix(matrix);
        }
        if (bitmap != null && !rect.equals(imageAt[key])) {
            imageAt[key].set(rect);
            matrix.setScale(rect.width() / bitmap.getWidth(), rect.height() / bitmap.getHeight());
            matrix.postTranslate(rect.left, rect.top);
            images[key].setLocalMatrix(matrix);
        }
        if (bitmap != null) {
            paint.setShader(made[key]);
            paint.setAlpha(Math.round(alpha * 255));
            canvas.drawRect(left, start, right, end, paint);
            canvas.restoreToCount(saved);
            return;
        }
        canvas.saveLayerAlpha(left, start, right, end, Math.round(alpha * 255));
        if (soft) {
            node(canvas, picture, 1f);
        } else {
            whole.set(0, 0, page.getWidth(), page.getHeight());
            background.drawSlot(canvas, slot, 1f, whole);
        }
        modulate.setShader(made[key]);
        canvas.drawRect(left, start, right, end, modulate);
        canvas.restoreToCount(saved);
    }

    private static void node(Canvas canvas, Picture picture, float alpha) {
        if (picture.held == null || !picture.held.hasDisplayList()) return;
        picture.held.setAlpha(alpha);
        int save = canvas.save();
        canvas.translate(picture.at.left, picture.at.top);
        canvas.scale(picture.at.width() / picture.held.getWidth(), picture.at.height() / picture.held.getHeight());
        canvas.drawRenderNode(picture.held);
        canvas.restoreToCount(save);
    }

    /** The blurred cover's part of the blend, and all of it from the title down. */
    private void drawHeavy(Canvas canvas, float alpha) {
        int now = background.slot(), before = now ^ 1;
        if (!background.drawable(now)) return;
        float t = background.drawable(before) ? background.fade() : 1f;
        if (t < 1f) stage(canvas, false, true, before, t, alpha);
        stage(canvas, false, false, now, t, alpha);
    }

    /** What YouTube Music's lower shade is drawn as. */
    private void drawBottom(Canvas canvas) {
        long time = android.os.SystemClock.uptimeMillis();
        if (lights[light] != null) {
            float t = lights[light ^ 1] == null ? 1f : lightFade(time);
            if (t < 1f && !replaced) stage(canvas, true, true, light ^ 1, t, lightAlpha);
            stage(canvas, true, false, light, t, lightAlpha * blend);
        }
        drawHeavy(canvas, 1f);
    }

    /** How far below the top row its glass may show the page from. */
    private static final float ROW_REACH_DP = 24;
    private Shader rowFade;
    private Shader topFade;
    private int topFadeFor = -1;
    private final Paint topPaint = new Paint(Paint.DITHER_FLAG);

    /** What YouTube Music's upper shade is drawn as: black, just enough for the status bar. */
    private void drawTop(Canvas canvas, float alpha) {
        if (topFade == null || topFadeFor != geometry) {
            topFadeFor = geometry;
            int[] c = new int[STEPS + 1];
            for (int i = 0; i <= STEPS; i++) {
                c[i] = Color.argb(Math.round(255 * (1f - CoverBlend.smooth(i / (float) STEPS))), 0, 0, 0);
            }
            topFade = new LinearGradient(0, 0, 0, shadeEnd, c, null, Shader.TileMode.CLAMP);
        }
        topPaint.setShader(topFade);
        topPaint.setAlpha(Math.round(alpha * 255 * between(true)));
        canvas.drawRect(0, 0, page.getWidth(), shadeEnd, topPaint);
    }

    /** The top's shade (or the glass's), on its way from the old art's to the new one's. */
    private float between(boolean shade) {
        Picture now = lights[light], before = lights[light ^ 1];
        // No art to go by, a video say: as for a white one, and the glass shows the blurred cover.
        float none = shade ? CoverBlend.shade(1f, WHITE_MAX) : 0f;
        if (now == null) return none;
        float to = shade ? now.shade : now.glass;
        if (before != null) {
            float from = shade ? before.shade : before.glass;
            to = from + (to - from) * lightFade(android.os.SystemClock.uptimeMillis());
        }
        return none + (to - none) * lightAlpha;
    }

    /** The glass's own shade over a video, as {@link #shades(Picture)} works it out for an art. */
    private float videoGlass() {
        float shown = video.alpha();
        if (shown == 0f) return 0f;
        float atRow = between(true) * (1f - CoverBlend.smooth((rowTop + rowBottom) / 2f / shadeEnd));
        return shown * CoverBlend.shade(video.brightest(rowTop, rowBottom) * (1f - atRow), CoverBlend.GLASS_MAX);
    }

    private Drawable ownTop, ownBottom;
    private long ownSince = -OWN_FADE_MS;

    /**
     * What's on the page between its background and the glass, in the page's coordinates, for the
     * glass to look through: the art, and the shades over it.
     */
    void drawUnder(Canvas canvas, boolean own) {
        if (amount <= 0f || !measured) return;
        video.draw(canvas, amount);
        if (lights[light] != null && lightAlpha > 0f) {
            float t = lights[light ^ 1] == null ? 1f : lightFade(android.os.SystemClock.uptimeMillis());
            float alpha = amount * lightAlpha * blend;
            if (t < 1f && !replaced) art(canvas, lights[light ^ 1], alpha);
            art(canvas, lights[light], alpha * t);
        }
        if (own) {
            drawOwn(canvas, top, ownTop);
            drawOwn(canvas, bottom, ownBottom);
        } else {
            drawHeavy(canvas, amount);
            drawTop(canvas, amount);
        }
        float glass = Math.max(between(false), videoGlass()) * amount;
        if (glass > 0f) {
            // Its end never shows inside a button: it covers the row, and fades out below.
            float reach = ROW_REACH_DP * density;
            if (rowFade == null) {
                int[] c = new int[STEPS + 1];
                for (int i = 0; i <= STEPS; i++) {
                    c[i] = Color.argb(Math.round(255 * CoverBlend.rowShade(reach * (1f + i / (float) STEPS), 0f, reach)), 0, 0, 0);
                }
                rowFade = new LinearGradient(0, reach, 0, 2f * reach, c, null, Shader.TileMode.CLAMP);
            }
            matrix.setTranslate(0f, rowEnd);
            rowFade.setLocalMatrix(matrix);
            topPaint.setShader(rowFade);
            topPaint.setAlpha(Math.round(255 * glass));
            canvas.drawRect(0, 0, page.getWidth(), rowEnd + 2f * reach, topPaint);
        }
    }

    private void art(Canvas canvas, Picture picture, float alpha) {
        int save = canvas.save();
        toArt(canvas);
        if (picture.bitmap == null) {
            node(canvas, picture, alpha);
        } else {
            flat.setAlpha(Math.round(alpha * 255));
            canvas.drawBitmap(picture.bitmap, null, picture.at, flat);
        }
        canvas.restoreToCount(save);
    }

    private void drawOwn(Canvas canvas, View view, Drawable shade) {
        if (view == null || shade == null || view.getAlpha() <= 0f || !locate(view)) return;
        int save = view.getAlpha() >= 1f ? canvas.save()
                : canvas.saveLayerAlpha(atX, atY, atX + view.getWidth(), atY + view.getHeight(),
                        Math.round(view.getAlpha() * 255));
        canvas.translate(atX, atY);
        shade.draw(canvas);
        canvas.restoreToCount(save);
    }

    /** Whether {@link #drawSheet} shows anything. */
    boolean inSheet() {
        return sheetAmount > 0f;
    }

    /** Changes with everything {@link #drawSheet} shows. */
    int sheetVersion() {
        return sheetVersion;
    }

    /**
     * The queue sheet as part of the same picture: the page's blurred cover where the sheet is,
     * {@code top} down the page, a little darker, over the sheet's own color.
     */
    void drawSheet(Canvas canvas, Path shape, int top) {
        if (sheetAmount <= 0f) return;
        int now = background.slot(), before = now ^ 1;
        if (background.cover(now) == null) return;
        float t = background.cover(before) == null ? 1f : background.fade();
        if (t < 1f) sheet(canvas, shape, top, before, sheetAmount);
        sheet(canvas, shape, top, now, sheetAmount * t);
    }

    private final Bitmap[] sheetOf = new Bitmap[2];
    private final BitmapShader[] sheetImage = new BitmapShader[2];
    private final LightingColorFilter[] sheetDim = new LightingColorFilter[2];
    private final Paint sheetPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    private void sheet(Canvas canvas, Path shape, int top, int slot, float alpha) {
        Bitmap bitmap = background.cover(slot);
        if (sheetOf[slot] != bitmap) {
            sheetOf[slot] = bitmap;
            sheetImage[slot] = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        }
        matrix.setScale(page.getWidth() / (float) bitmap.getWidth(), page.getHeight() / (float) bitmap.getHeight());
        matrix.postTranslate(0, -top);
        sheetImage[slot].setLocalMatrix(matrix);
        sheetPaint.setShader(sheetImage[slot]);
        sheetPaint.setColorFilter(sheetDim[slot]);
        sheetPaint.setAlpha(Math.round(alpha * 255));
        canvas.drawPath(shape, sheetPaint);
    }

    /** Stands in for one of YouTube Music's shades, in its view. */
    private final class Shade extends Drawable {
        private final boolean upper;
        private View view;
        private Drawable original;
        private int x, y;

        Shade(boolean upper) {
            this.upper = upper;
        }

        /** YouTube Music paints its shade again with each song's color: taken over each time. */
        void put(View on) {
            if (view != null && view != on) giveBack();
            if (on.getBackground() != this) {
                original = on.getBackground();
                view = on;
                on.setBackground(this);
            }
            if (locate(on) && (atX != x || atY != y)) {
                x = atX;
                y = atY;
                invalidateSelf();
            }
        }

        void giveBack() {
            if (view == null) return;
            if (view.getBackground() == this) view.setBackground(original);
            view = null;
            original = null;
        }

        @Override
        public void draw(Canvas canvas) {
            if (!measured) return;
            int save = canvas.save();
            canvas.translate(-x, -y);
            if (upper) drawTop(canvas, 1f);
            else drawBottom(canvas);
            canvas.restoreToCount(save);
        }

        @Override
        public boolean getPadding(Rect padding) {
            padding.set(0, 0, 0, 0);
            return false;
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    // endregion
}
