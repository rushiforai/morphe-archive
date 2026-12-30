package app.southstar21.extension.instagram.liquidglass;

import android.annotation.SuppressLint;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.SeekBar;

import app.southstar21.extension.shared.liquidglass.BackdropSampler;
import app.southstar21.extension.shared.liquidglass.Siblings;
import app.southstar21.extension.shared.settings.Dims;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * iOS 26's Reels look: each reel runs down behind the floating bar, and the strip of it under
 * the caption, behind the bar, is a frosted copy of its own video. The strip belongs to the
 * reel, not the screen, so it slides away with the reel while scrolling and the next reel comes
 * in sharp.
 * <p>
 * Each page's video layout gets a {@link Strip} in its overlay: drawn over the video but under
 * all of Instagram's UI (caption, buttons, seek bar, legibility gradient), so it can't cover any
 * of it, and moving with the page. It re-records the video each frame; Instagram's gradient then
 * darkens strip and page alike, so the two meet without a seam. The caption, the button column
 * and the seek bar are lifted together, just as far as it takes for them to end above the strip.
 * <p>
 * Needs the TextureView player (Blur videos): a SurfaceView is a layer of its own that can't be
 * recorded.
 * <p>
 * Under the solid bar it runs plain: Instagram keeps its SurfaceView player there, so nothing
 * that copies the video can work. The reel still runs down behind the bar with its caption,
 * buttons and seek bar lifted above it and the zoom filling the page, and the strip is a plain
 * shade, but there is no frost, no video behind the status bar (Full screen) and no backdrop or
 * card above sheets: those are left as Instagram has them. The solid bars have a Full
 * screen of their own, which brings the TextureView player with it: then only the frost and the
 * glass seek bar are left out.
 */
@SuppressLint("NewApi")
final class ReelsBlur {
    private static final String PKG = "com.instagram.android";
    private static final long RESCAN_MS = 500;
    /** Over this much at its top the strip eases from sharp to fully frosted. */
    private static final float FEATHER_DP = 56f;
    /** Light to strong, each fading in a little further down the feather (see EdgeBlurView). */
    private static final float[] RADII_DP = {3f, 9f, 22f};
    private static final float[][] RAMPS = {{0f, 0.45f}, {0.2f, 0.75f}, {0.45f, 1f}};
    /** Recorded above the strip so the top of the blur averages real video, not a clamped row. */
    private static final float PAD_DP = 40f;
    /**
     * The strip's blur is worked out at this part of its resolution and drawn scaled up. Each of
     * its levels blurs all of its pixels on every video frame: at full size the strip was the
     * biggest cost of a reel's frame on the GPU, and on mid range phones reels fell to about 25
     * frames a second. Half still takes in every pixel of the video (a quarter skipped
     * some, and fine bright details shimmered) and looks the same once blurred.
     */
    private static final float STRIP_SCALE = 0.5f;

    private final View root;
    private final float density;
    private final int pagerId, videoId, containerId, infoId, scrubberId, carouselId, carouselImageId;
    /** The "Add comment" bar under a reel opened from a post, a profile or Explore, and its field. */
    private final int footerId, composerId, replyComposerId, seekTouchId;
    /** The Reels header, a sheet's dimmer and the bottom sheet's container, looked up while a sheet is open. */
    private final int headerId, dimmerId, sheetPanelId;
    /** The layer over each reel that holds the "2x speed" hint while a reel is held (see {@link #liftHint}). */
    private final int overlayId;
    /**
     * How far above the comment field the frost under it starts. Higher than above the pill on the
     * Reels tab: the comment bar is short, and a strip only as tall as it went from sharp to
     * frosted in a few dp, which read as a hard edge across the reel.
     */
    private static final float FOOTER_STRIP_ABOVE_DP = 32f;
    /** How far above the comment field the caption ends, as stock has it above the comment bar. */
    private static final float FOOTER_CAPTION_ABOVE_DP = 12f;
    /** Where the caption is lifted to under the comment bar (window y), or -1. */
    private int captionTop = -1;
    /** Where the caption and the frost went last under the shown bar, for the frames it's hidden. */
    private int keptCaptionTop = -1, keptStripTop = -1;
    private WeakReference<View> footerView;
    /** Instagram's taller touch area for the seek bar (see alignSeekTouch), and when it was last looked for. */
    private WeakReference<View> seekTouch;
    private long seekTouchScan;
    /** The top of the comment bar's field (or of the bar), in window coordinates, while the reel is under it. */
    private int keptFieldTop;
    /** The view above the comment bar, stretched under it, with the bottom margin it had. */
    private final WeakHashMap<View, Integer> stretched = new WeakHashMap<>();
    /** The comment bar's backgrounds taken away (and the field's replaced), to put back. */
    private final WeakHashMap<View, Drawable> cleared = new WeakHashMap<>();
    /** The comment bar, padded for the navigation bar, with the bottom padding it had. */
    private final WeakHashMap<View, Integer> padded = new WeakHashMap<>();
    private GradientDrawable fieldGlass;
    /** The radius last given to {@link #fieldGlass}: setting it invalidates even when unchanged. */
    private float fieldRadius = -1f;
    /** Whether the comment bar's layout was changed this frame (see {@link #onPreDraw}). */
    private boolean relaid;
    /** Whether the strips this frame are under the comment bar (see {@link Strip#updateMasks}). */
    private boolean underBar;
    /** Under the comment bar: where (fraction of the strip) the caption's gradient now ends. */
    private float shadeFrom;
    /**
     * The shade Instagram's gradient behind the caption has at its bottom. Lifted above the comment
     * bar, the caption takes that gradient up with it, so it ends where the frost starts, and the
     * reel was lighter from there down, a hard line across it: the frost starts as dark instead.
     */
    private static final int CAPTION_SHADE = 0x33;
    /** How far into the hand over to Instagram's shrink the top band and the comment bar's strip stay. */
    private static final float KEEP_DURING_HANDOFF = 0.25f;
    /** How soft the band behind the status bar goes while it holds still through a swipe. */
    private static final float BAND_BLUR_DP = 14f;
    /** The last part of a swipe (of a page's height) over which the band comes into focus on the arriving reel. */
    private static final float BAND_SETTLE = 0.3f;
    /** How often the band's picture is copied while a reel rests (for the next swipe to hold). */
    private static final long BAND_SNAPSHOT_MS = 250;
    /** Portrait videos needing up to this much zoom to fill the screen are zoomed (wider ones keep their bars). */
    private static final float MAX_FILL_SCALE = 1.4f;
    /** As above, when they only fill the page below the status bar (Full screen off). */
    private static final float MAX_PAGE_FILL_SCALE = 1.25f;
    /** Videos at least this tall for their width (9:16 is 1.78) count as portrait. */
    private static final float PORTRAIT_RATIO = 1.6f;

    private WeakReference<ViewGroup> pager;
    /** The Reels viewer the pager was found in, when it was found through {@link #viewers}. */
    private WeakReference<View> pagerViewer;
    private long lastScan;
    /**
     * The root views of the Reels viewers Instagram has made (see viewerCreated), newest last. A
     * reel opened from a post, a profile or Explore is found here, not by searching the screen.
     */
    private static final ArrayList<WeakReference<View>> viewers = new ArrayList<>();
    private static final int MAX_VIEWERS = 8;
    private final WeakHashMap<View, Strip> strips = new WeakHashMap<>();
    /** The video behind the status bar, and the container whose overlay holds it. */
    private TopBand topBand;
    private WeakReference<View> topHost;
    /** Views scrolled to lift what they hold above the strip, put back when the effect stops. */
    private final WeakHashMap<View, Boolean> lifted = new WeakHashMap<>();
    /** Seek bar hosts moved up above the strip, put back when the effect stops. */
    private final WeakHashMap<View, Boolean> shifted = new WeakHashMap<>();
    /** Per page, the seek bar host moved on it (see {@link #unshiftOld}). */
    private final WeakHashMap<View, WeakReference<View>> shiftedHost = new WeakHashMap<>();
    /** Litho views kept wholly mounted (see keepMounted), and the ones to keep this frame. */
    private final WeakHashMap<View, Boolean> heldMounted = new WeakHashMap<>();
    private final ArrayList<View> holdNow = new ArrayList<>();
    /**
     * Per page, the Litho views holding its caption and seek bar. Held weakly: they sit inside the
     * page, and a value holding them would keep its own key, so no page was ever let go.
     */
    private final WeakHashMap<View, LithoViews> pageLitho = new WeakHashMap<>();
    /** Video containers zoomed to fill their page, put back when the effect stops. */
    private final WeakHashMap<View, Boolean> filled = new WeakHashMap<>();
    /**
     * Per video layer: the scale and offset last written, Instagram's own (see instagramsTransform),
     * and the pivot it had before the zoom set one (NaN: none set).
     */
    private final WeakHashMap<View, float[]> transforms = new WeakHashMap<>();
    private static final int WRITTEN_SCALE = 0, WRITTEN_TY = 1, BASE_SCALE = 2, BASE_TY = 3, PIVOT_X = 4, PIVOT_Y = 5;
    /** How far Instagram shrinks the reel before the zoom has wholly handed over to it. */
    private static final float HANDOFF_SCALE = 0.15f;
    /**
     * The scale Instagram shrinks a reel to above its comments, learned each time its shrink comes
     * to rest (this is the emulator's). The zoom fades out over the whole of that shrink.
     */
    private float shrinkEnd = 0.62f;
    private float lastShrink = 1f;
    private int shrinkStill;
    /** The backdrop around the small reel: how soft, how much smaller it's recorded, and how much darker. */
    private static final float BACKDROP_BLUR_DP = 40f;
    private static final float BACKDROP_DOWNSCALE = 4f;
    private static final int BACKDROP_TINT = 0x38000000;
    /** More copies than this (a reel shrunk to almost nothing) and the backdrop stays black. */
    private static final int MAX_TILES = 36;
    /**
     * The card a reel shrinks into above a sheet Instagram doesn't shrink it for (see card), made
     * to match the one Instagram makes above the comments: its gaps to the status bar and to the
     * sheet, its shape (width to height), how far the sheet must come up (of the reel's height)
     * before it is cut down to that shape all the way, and its corners.
     */
    private static final float CARD_TOP_DP = 4f, CARD_BOTTOM_DP = 9f;
    private static final float CARD_RATIO = 4f / 3f;
    private static final float CARD_CUT_SPAN = 0.45f;
    private static final float CARD_RADIUS_DP = 15f;
    private final float[] cardGeometry = new float[4];
    /** The Reels header, and the sheet dimmer kept off (see fadeForSheet). */
    private WeakReference<View> headerView, fadedDimmer, scrimView, fadedScrim;
    /** The reel's UI and the header, faded while the reel is small (see fadeReelUi), with the alpha each had. */
    private final WeakHashMap<View, Float> faded = new WeakHashMap<>();
    /** The alpha Instagram last gave the sheet dimmer and the status bar's strip before they were kept off (NaN: untouched). */
    private float dimmerAlpha = Float.NaN, scrimAlpha = Float.NaN;
    /** How far the reel showing has shrunk, last frame (see smallReel). */
    private float smallBy;
    /** Layers shaped as a card, with the outline each had before. */
    private final WeakHashMap<View, CardOutline> cardOutlines = new WeakHashMap<>();
    /** The blurred reel around the small one above a sheet, the video layout it's the background of, and its band. */
    private SheetBackdrop backdrop;
    /** The view the backdrop is the background of. */
    private WeakReference<View> backdropOwner;
    private SheetBand sheetBand;
    private WeakReference<View> sheetBandHost;
    private final int[] location = new int[2];
    private final int[] other = new int[2];
    /** Whether the page {@link #fill} last worked on showed a post of photos (see there). */
    private boolean filledPhotos;
    private final Rect visible = new Rect();
    private final Rect viewerRect = new Rect();
    private boolean active;
    private boolean wasOn;
    /**
     * The Reels glass look (see GlassLook): Frost and Milk, read again whenever GlassLook's
     * version changes, and the strip's height, read once (it moves the caption, so it takes a
     * restart).
     */
    private float frost = 1f, milk = 1f;
    private int lookVersion = -1;
    private final float stripScale;
    /** Until then (uptime ms) the pager is looked for every frame: Reels just came up. */
    private long searchUntil;
    private static final long EAGER_SEARCH_MS = 1500;

    ReelsBlur(View root, float density) {
        this.root = root;
        this.density = density;
        android.content.res.Resources res = root.getResources();
        pagerId = res.getIdentifier("clips_viewer_view_pager", "id", PKG);
        videoId = res.getIdentifier("clips_viewer_video_layout", "id", PKG);
        containerId = res.getIdentifier("clips_video_container", "id", PKG);
        carouselId = res.getIdentifier("clips_carousel_viewpager", "id", PKG);
        carouselImageId = res.getIdentifier("clips_carousel_image_media_content", "id", PKG);
        infoId = res.getIdentifier("clips_media_info_component", "id", PKG);
        scrubberId = res.getIdentifier("scrubber", "id", PKG);
        footerId = res.getIdentifier("clips_footer_mask_container", "id", PKG);
        composerId = res.getIdentifier("comment_composer_inner_layout", "id", PKG);
        // A reel opened from a chat has a reply field there instead.
        replyComposerId = res.getIdentifier("reel_viewer_message_composer", "id", PKG);
        seekTouchId = res.getIdentifier("clips_expanded_touch_view", "id", PKG);
        headerId = res.getIdentifier("clips_viewer_action_bar", "id", PKG);
        dimmerId = res.getIdentifier("background_dimmer", "id", PKG);
        sheetPanelId = res.getIdentifier("layout_container_bottom_sheet", "id", PKG);
        overlayId = res.getIdentifier("clips_item_overlay_component", "id", PKG);
        stripScale = GlassLook.reelsStrip();
    }

    /** A Reels viewer has made its view (see LiquidGlassNavBarPatch.onReelsViewerCreated). */
    static void viewerCreated(View root) {
        for (int i = viewers.size() - 1; i >= 0; i--) {
            View v = viewers.get(i).get();
            if (v == null || v == root) viewers.remove(i);
        }
        if (viewers.size() >= MAX_VIEWERS) viewers.remove(0);
        viewers.add(new WeakReference<>(root));
    }

    /**
     * The newest Reels viewer showing in this window, or null. Cheap: a handful of views, each
     * checked up its parents. Nothing is searched. On screen counts, not only shown: the Reels
     * tab's viewer stays shown in the tab pager, off to the side, while another tab is up. Taken
     * for an opened reel on a page without the bar (the settings, a chat), its comment bar,
     * flat there, was kept for the next reel opened from Explore, which then never went full
     * screen.
     */
    View shownViewer() {
        for (int i = viewers.size() - 1; i >= 0; i--) {
            View v = viewers.get(i).get();
            if (v != null && v.isShown() && v.getRootView() == root && v.getGlobalVisibleRect(viewerRect)) return v;
        }
        return null;
    }

    /**
     * How far the reel showing has shrunk above a sheet (0: not at all, 1: wholly), for the bar to
     * fade with the reel's own UI, as on iOS.
     */
    float smallReel() {
        return smallBy;
    }

    /** Whether the ids it needs exist in this Instagram build. */
    boolean usable() {
        return pagerId != 0 && videoId != 0 && infoId != 0;
    }

    /**
     * Whether the glass bar's version can run: its frost, zoom and bands need Android 12's blur.
     * The solid bar's plain strip is only a shade, and runs on any version.
     */
    static boolean frostSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    /**
     * Once a frame.
     *
     * @param on        Reels is the page showing, with the bar over it, or a reel opened without the bar
     * @param opened    a reel opened from a post, a profile or Explore (no bar): its pager is only
     *                  taken from {@link #shownViewer}, the screen is never searched for one
     * @param plain     the solid bar's version: nothing that copies the video (see the class doc)
     * @param stripTop  where the strip starts, in window coordinates (just above the pill)
     * @return whether it changed the layout (the comment bar's), so the frame is drawn once that's in
     */
    boolean onPreDraw(boolean on, boolean opened, boolean plain, int stripTop) {
        relaid = false;
        if (lookVersion != GlassLook.version()) {
            lookVersion = GlassLook.version();
            frost = GlassLook.frost(GlassLook.REELS);
            milk = GlassLook.milk(GlassLook.REELS);
        }
        if (on && !wasOn) searchUntil = SystemClock.uptimeMillis() + EAGER_SEARCH_MS;
        wasOn = on;
        ViewGroup pager = on ? pager(opened) : null;
        if (pager == null || pager.getChildCount() == 0 || !(pager.getChildAt(0) instanceof ViewGroup)) {
            stop();
            return relaid;
        }
        active = true;
        boolean fullScreen = plain ? LiquidGlassNavBarPatch.solidFullScreen()
                : LiquidGlassNavBarPatch.REELS_FULL_SCREEN.get();
        // Whether the video can be copied: the solid bars only have the player for it with Full screen.
        boolean copies = !plain || fullScreen;
        // Frosted strip off: the reel stays sharp behind the bar, with nothing recorded or blurred.
        boolean frost = plain || LiquidGlassNavBarPatch.REELS_FROSTED_STRIP.get();
        // An opened reel has no bar, but Instagram's own comment bar under it: the reel goes under
        // that instead, with the frost behind its field.
        underBar = false;
        captionTop = -1;
        if (opened && fullScreen) {
            int top = underCommentBar(pager);
            if (top >= 0) {
                stripTop = top;
                underBar = true;
            }
        } else {
            restoreCommentBar();
        }
        pager.getLocationInWindow(location);
        // No bar on screen (slid off): no strip, and nothing to lift above it.
        int height = stripTop < 0 ? 0 : location[1] + pager.getHeight() - stripTop;
        // Under the comment bar the reel may not have grown into its room yet: no strip this frame.
        if (opened && height < 0) height = 0;
        if (stripTop >= 0 && height <= 0 && !opened) {
            stop();
            return relaid;
        }
        // The strip's height (Glass studio) grows or shrinks its soft top, so the fully frosted
        // part under the pill stays where it is; the caption is lifted to the strip's new top.
        if (!plain && height > 0 && stripScale != 1f) {
            height = Math.max(1, height + Math.round((stripScale - 1f) * FEATHER_DP * density));
        }
        int pagerLeft = location[0];
        int pagerBottom = location[1] + pager.getHeight();
        // Under the comment bar the caption ends just above the field, lower than the frost starts.
        int liftHeight = underBar && captionTop >= 0 ? Math.max(0, pagerBottom - captionTop) : height;
        shadeFrom = underBar && captionTop >= 0 && height > 0
                ? Math.min(1f, Math.max(0f, (height - liftHeight) / (float) height)) : 0f;
        int pagerTop = location[1];
        int pagesTop = location[1];
        // Where the pages rest. Pulling down on the first reel (to refresh) slides the whole pager
        // down under Instagram's spinner; measured from there, the zoom grew for a taller screen
        // and the status bar's band reached down into the gap. The pager's container stays put.
        if (pager.getParent() instanceof View) {
            ((View) pager.getParent()).getLocationInWindow(other);
            pagerTop = Math.min(pagerTop, other[1]);
        }
        // The pages are the RecyclerView's children (ViewPager2's only child).
        ViewGroup list = (ViewGroup) pager.getChildAt(0);
        int sheetTop = sheetTop();
        // Instagram's own shrink above the comments is still handed over to; only the card
        // (for sheets it leaves the reel full size under) is left out, a SurfaceView can't be cut
        // to its rounded shape.
        int cardTop = copies ? cardSheetTop(sheetTop) : -1;
        View shrunk = null;
        View shrunkPage = null;
        boolean shrunkPhotos = false;
        float shrunkBy = 0f;
        holdNow.clear();
        boolean glassSeek = !plain && LiquidGlassNavBarPatch.REELS_GLASS_SEEK.get();
        boolean glassButtons = !plain && ReelButtonsGlass.supported() && LiquidGlassNavBarPatch.REELS_GLASS_BUTTONS.get();
        for (int i = 0; i < list.getChildCount(); i++) {
            View page = list.getChildAt(i);
            if (!(page instanceof ViewGroup)) continue;
            page.getLocationInWindow(other);
            int below = other[1] - pagesTop;
            if (below > 0 && below < page.getHeight() / 2) addLitho((ViewGroup) page, holdNow);
            View video = page.findViewById(videoId);
            float pageShrunkBy = 0f;
            if (video != null) {
                Strip strip = strips.get(video);
                if (strip == null) {
                    strip = new Strip();
                    strips.put(video, strip);
                    video.getOverlay().add(strip);
                }
                float handoff = fill(video, page, pagerTop, fullScreen, cardTop);
                pageShrunkBy = handoff;
                if (handoff > shrunkBy) {
                    shrunk = video;
                    shrunkPage = page;
                    shrunkBy = handoff;
                    shrunkPhotos = filledPhotos;
                }
                // Under the comment bar the strip stays for the start of the shrink: the bar is
                // still there then, and it showed for a frame over the sharp reel.
                if (handoff > 0f && !(underBar && handoff < KEEP_DURING_HANDOFF)) {
                    // The sheet covers the bottom of the page, and the strip would only frost
                    // the backdrop there.
                    strip.hide();
                } else if (!frost) {
                    strip.hide();
                } else {
                    strip.update(page, video, height, plain);
                }
            }
            padPlain((ViewGroup) page, video == null ? liftHeight : 0);
            int hintRoom = liftHint(page, page.getHeight() - liftHeight);
            lift(page, page.getHeight() - liftHeight, seekRoom(page, hintRoom));
            glassSeek(page, video, glassSeek);
            glassButtons(page, video, glassButtons);
            fadeReelUi(page, pageShrunkBy);
        }
        if (underBar) alignSeekTouch(list);
        keepMounted(holdNow);
        // A post of photos gets no backdrop: it's drawn from the video, which such a page hasn't
        // got, and as the video layout's background, which lies over the photos' pager: the
        // photo Instagram shrinks above the comments was hidden behind a black screen, and the
        // post looked as if it never shrank.
        View owner = shrunk != null && copies && !shrunkPhotos ? backdropOwner(shrunk, shrunkPage) : null;
        updateSheetBackdrop(pager, owner != null ? shrunk : null, owner, shrunkBy);
        // With no backdrop, the sheet's dimmer and the status bar's stay as Instagram has them.
        fadeForSheet(shrunkBy, copies && sheetTop >= 0);
        smallBy = shrunkBy;
        // While Instagram shows the reel small above a sheet, the screen above the sheet is the
        // backdrop's, behind the clock too.
        // The band also stays for the start of the shrink, before the backdrop reaches behind the
        // clock: the status bar showed black for a frame as the comments opened and closed.
        if (fullScreen && (shrunk == null || shrunkBy < KEEP_DURING_HANDOFF)) {
            updateTopBand(pager, list, pagerLeft, pagerTop);
        } else if (topBand != null) {
            topBand.hide();
        }
        return relaid;
    }

    /**
     * Fills the screen around the small reel Instagram shows above an open sheet (see
     * {@link SheetBackdrop}), or takes the backdrop away when there is none.
     *
     * @param video   the video layout of the reel Instagram is shrinking, or null
     * @param owner   the view whose background the backdrop is (see {@link #backdropOwner})
     * @param handoff how far Instagram has taken the reel over from the zoom (0 to 1)
     */
    private void updateSheetBackdrop(ViewGroup pager, View video, View owner, float handoff) {
        View current = backdropOwner != null ? backdropOwner.get() : null;
        if (current != null && current != owner && current.getBackground() == backdrop) {
            current.setBackground(null);
        }
        if (video == null || owner == null) {
            backdropOwner = null;
            if (sheetBand != null) sheetBand.hide();
            return;
        }
        if (backdrop == null) backdrop = new SheetBackdrop();
        if (owner.getBackground() != backdrop) {
            // Only take the place of nothing: never drop a background Instagram put there.
            if (owner.getBackground() != null) return;
            owner.setBackground(backdrop);
        }
        backdropOwner = new WeakReference<>(owner);
        backdrop.update(video, owner, handoff);

        View old = sheetBandHost != null ? sheetBandHost.get() : null;
        View host = old != null && old.isAttachedToWindow() ? old : bandHost(pager);
        if (host == null) return;
        if (sheetBand == null) sheetBand = new SheetBand();
        if (old != host) {
            if (old != null) old.getOverlay().remove(sheetBand);
            host.getOverlay().add(sheetBand);
            sheetBandHost = new WeakReference<>(host);
        }
        pager.getLocationInWindow(location);
        sheetBand.update(host, video, location[1]);
    }

    /**
     * As on iOS, the reel's own UI (caption, buttons, seek bar) and the Reels header go as the reel
     * starts to shrink, and come back as it grows to full size again. Instagram starts shrinking
     * it a moment before the sheet shows, and lets it grow back after the sheet has gone, so they
     * stood over the small reel, then over the backdrop.
     *
     * @param page the reel's page
     * @param by   how far it has shrunk (0 to 1)
     */
    private void fadeReelUi(View page, float by) {
        View info = infoId != 0 ? page.findViewById(infoId) : null;
        View infoHost = info != null && info.getParent() instanceof View && info.getParent() != page
                ? (View) info.getParent() : null;
        View scrubber = scrubberId != 0 ? page.findViewById(scrubberId) : null;
        View scrubberHost = scrubber != null ? pageLevel(scrubber, page) : null;
        fade(infoHost, by);
        fade(scrubberHost, by);
    }

    /** Fades {@code view} out by {@code by}, keeping the alpha it had to put back (see {@link #faded}). */
    private void fade(View view, float by) {
        if (view == null) return;
        Float own = faded.get(view);
        if (by <= 0f && own == null) return;
        if (own == null) own = view.getAlpha();
        float alpha = own * (1f - Math.min(1f, by));
        if (view.getAlpha() != alpha) view.setAlpha(alpha);
        if (by > 0f) faded.put(view, own);
        else faded.remove(view);
    }

    /**
     * The header goes with the reel's own UI while the reel is small. And a sheet over a reel gets
     * no dimmer: above the comments Instagram leaves the screen undimmed around the small reel, but
     * other sheets (sharing) it dims, and it fades the dimmer in as the sheet starts up, before the
     * sheet is high enough for the card: the reel darkened for a moment, then lit up again as the
     * card formed. The dimmer stays off until it's out of sight: the sheet goes a frame or two
     * before its dimmer does, and a dimmer put back then flashed the screen dark.
     *
     * @param shrunkBy  how far the reel has shrunk (0 to 1)
     * @param sheetOpen whether a sheet is showing over the reel
     */
    private void fadeForSheet(float shrunkBy, boolean sheetOpen) {
        View header = shrunkBy > 0f || faded.containsKey(headerView != null ? headerView.get() : null) ? header() : null;
        fade(header, shrunkBy);
        if (sheetOpen) {
            View dimmer = dimmer();
            if (dimmer != null) {
                if (fadedDimmer == null || fadedDimmer.get() != dimmer) dimmerAlpha = Float.NaN;
                // Anything but the 0 set here is Instagram's: the alpha it fades the dimmer to.
                if (dimmer.getAlpha() != 0f) {
                    dimmerAlpha = dimmer.getAlpha();
                    dimmer.setAlpha(0f);
                }
                fadedDimmer = new WeakReference<>(dimmer);
            }
            View scrim = statusScrim();
            if (scrim != null) {
                if (fadedScrim == null || fadedScrim.get() != scrim) scrimAlpha = Float.NaN;
                if (scrim.getAlpha() != 0f) {
                    scrimAlpha = scrim.getAlpha();
                    scrim.setAlpha(0f);
                }
                fadedScrim = new WeakReference<>(scrim);
            }
            return;
        }
        restoreSheetFades(false);
    }

    /**
     * Gives the sheet's dimmer and the status bar's strip back the alpha Instagram last gave them.
     * The dimmer waits until it's out of sight, unless {@code now}.
     */
    private void restoreSheetFades(boolean now) {
        View dimmer = fadedDimmer != null ? fadedDimmer.get() : null;
        if (dimmer != null && dimmer.isShown() && !now) return;
        if (dimmer != null && !Float.isNaN(dimmerAlpha) && dimmer.getAlpha() == 0f) dimmer.setAlpha(dimmerAlpha);
        fadedDimmer = null;
        dimmerAlpha = Float.NaN;
        // The status bar's dim goes with the sheet's, so it can't flash dark either.
        View scrim = fadedScrim != null ? fadedScrim.get() : null;
        if (scrim != null && !Float.isNaN(scrimAlpha) && scrim.getAlpha() == 0f) scrim.setAlpha(scrimAlpha);
        fadedScrim = null;
        scrimAlpha = Float.NaN;
    }

    /**
     * Instagram's strip over the status bar: a plain view as tall as the status bar, last in its
     * root layout, so over everything. Clear above the comments, but other sheets (sharing) dim it
     * with their dimmer, which left a dark band over the backdrop behind the clock.
     */
    private View statusScrim() {
        View cached = scrimView != null ? scrimView.get() : null;
        if (cached != null && cached.isAttachedToWindow()) return cached;
        scrimView = null;
        View content = root.findViewById(android.R.id.content);
        if (!(content instanceof ViewGroup)) return null;
        // It sits beside Instagram's root layout in the content view (or, in another build, in it).
        View scrim = statusScrimIn((ViewGroup) content);
        if (scrim == null && ((ViewGroup) content).getChildCount() > 0
                && ((ViewGroup) content).getChildAt(0) instanceof ViewGroup) {
            scrim = statusScrimIn((ViewGroup) ((ViewGroup) content).getChildAt(0));
        }
        if (scrim != null) scrimView = new WeakReference<>(scrim);
        return scrim;
    }

    private View statusScrimIn(ViewGroup g) {
        int statusBar = statusBarHeight();
        for (int i = g.getChildCount() - 1; i >= 0; i--) {
            View v = g.getChildAt(i);
            if (v.getClass() == View.class && v.getTop() == 0 && v.getWidth() == g.getWidth()
                    && v.getHeight() > 0 && Math.abs(v.getHeight() - statusBar) <= 2) {
                return v;
            }
        }
        return null;
    }

    private int statusBarHeight() {
        android.view.WindowInsets insets = root.getRootWindowInsets();
        return insets != null ? insets.getInsets(android.view.WindowInsets.Type.statusBars()).top : -1;
    }

    /** Instagram's Reels header (the tabs and buttons above the reels), if it's showing. */
    private View header() {
        View header = headerView != null ? headerView.get() : null;
        if (header == null || !header.isAttachedToWindow()) {
            header = headerId != 0 ? root.findViewById(headerId) : null;
            headerView = header != null ? new WeakReference<>(header) : null;
        }
        return header != null && header.isShown() ? header : null;
    }

    /** The open sheet's dimmer, beside it under the sheet's container. */
    private View dimmer() {
        View panel = sheetPanel != null ? sheetPanel.get() : null;
        if (panel == null || !(panel.getParent() instanceof View)) return null;
        return dimmerId != 0 ? ((View) panel.getParent()).findViewById(dimmerId) : null;
    }

    /** The first container above the pager that reaches the top of the screen, for the bands. */
    private View bandHost(ViewGroup pager) {
        for (ViewParent p = pager.getParent(); p instanceof View; p = p.getParent()) {
            View v = (View) p;
            v.getLocationInWindow(other);
            if (other[1] <= 0) return v;
        }
        return null;
    }

    /** Puts the band over the strip of screen above the pages (see {@link TopBand}). */
    private void updateTopBand(ViewGroup pager, ViewGroup list, int pagerLeft, int pagerTop) {
        View host = topHost != null ? topHost.get() : null;
        if (host == null || !host.isAttachedToWindow()) {
            host = bandHost(pager);
            if (host == null) return;
            if (topBand == null) topBand = new TopBand();
            View old = topHost != null ? topHost.get() : null;
            if (old != null) old.getOverlay().remove(topBand);
            host.getOverlay().add(topBand);
            topHost = new WeakReference<>(host);
        }
        if (pagerTop <= 0) {
            topBand.hide();
            return;
        }
        topBand.update(host, list, pagerLeft, pagerTop, pager.getWidth());
    }

    /**
     * Full screen, as on iOS: Instagram fits a 9:16 reel into the page, which now runs on behind
     * the bar, so it got black bars above and below. Zoom it to fill the whole screen instead, from
     * behind the status bar down to the bottom edge, cropping its sides, as iOS does. The page
     * starts below the status bar and clips there; {@link TopBand} shows the part above it.
     * <p>
     * Every layer of the video layout is zoomed, not just the player: Instagram moves its one
     * player to the incoming reel mid-scroll and shows a thumbnail in the outgoing one, which
     * would otherwise bring its black bars back (into the strip, too).
     *
     * Full screen off, it fills the page only, below the status bar, zoomed from its middle.
     * <p>
     * Opening the comments (or another sheet) over a reel, Instagram shrinks it into the space
     * above the sheet, rounded and cropped, as iOS does: it scales and moves the same video
     * container, frame by frame as the sheet comes up. The zoom used to overwrite that every
     * frame, leaving a cropped, oversized reel with black above it. Now what Instagram sets is
     * read back each frame (whatever differs from what was written last is Instagram's), and the
     * zoom hands over to it as the reel starts to shrink, and takes back over as it grows again.
     * <p>
     * Other sheets (sharing) Instagram opens over the full size reel, only dimmed. There the reel
     * is shrunk the same way here: a card above the sheet (see {@link #card}).
     *
     * @param pagerTop where the pages rest, in window coordinates (the status bar's bottom)
     * @param sheetTop where an open sheet's top shows, in window coordinates, or -1 with none
     * @return how far the small reel has taken over from the zoom (0: not at all, 1: wholly)
     */
    private float fill(View video, View page, int pagerTop, boolean fullScreen, int sheetTop) {
        filledPhotos = false;
        if (!(video instanceof ViewGroup)) return 0f;
        ViewGroup layout = (ViewGroup) video;
        int pageH = page.getHeight();
        // Where the video layout sits in the page (the same however far the page has scrolled).
        video.getLocationInWindow(location);
        page.getLocationInWindow(other);
        int layoutTop = location[1] - other[1];
        int layoutY = location[1];
        boolean resting = Math.abs(other[1] - pagerTop) <= 1;
        int screenH = pageH + (fullScreen ? Math.max(0, pagerTop) : 0);
        float maxScale = fullScreen ? MAX_FILL_SCALE : MAX_PAGE_FILL_SCALE;

        float handoff = 0f;
        View container = null;
        for (int i = 0; i < layout.getChildCount(); i++) {
            View layer = layout.getChildAt(i);
            float[] own = instagramsTransform(layer);
            if (layer.getId() == containerId) {
                container = layer;
                if (own[BASE_SCALE] < 1f) handoff = smooth(Math.min(1f, (1f - own[BASE_SCALE]) / HANDOFF_SCALE));
            }
        }
        // A reel shorter than the page (square, 4:5) Instagram shrinks by a host above the video
        // layout, leaving the layers alone: taken for a reel left full size, it got the card too,
        // shrunk twice, off to one side.
        View host = shrunkHost(video, page);
        if (host != null) handoff = Math.max(handoff, smooth(Math.min(1f, (1f - host.getScaleY()) / HANDOFF_SCALE)));
        // A post of photos shows them in a pager of its own, outside the video layout (whose
        // container is then only a small box in the middle, never shown). Instagram shrinks the
        // photo showing there, or a host above the pager: the handoff is taken from that, and
        // the layout's layers get no card of their own.
        View carousel = carouselId != 0 ? page.findViewById(carouselId) : null;
        if (carousel != null && (!carousel.isShown() || carousel.getHeight() <= 0)) carousel = null;
        filledPhotos = carousel != null;
        if (carousel != null) {
            View photo = shownPhoto(carousel);
            float s = photo != null ? photo.getScaleY() : 1f;
            View carouselHost = shrunkHost(carousel, page);
            if (carouselHost != null) s = Math.min(s, carouselHost.getScaleY());
            if (s < 1f) handoff = Math.max(handoff, smooth(Math.min(1f, (1f - s) / HANDOFF_SCALE)));
        }
        // Instagram leaves this sheet's reel full size: shrink it into a card of its own.
        int cardTop = pagerTop + Dims.dp(density, CARD_TOP_DP);
        int room = sheetTop - Dims.dp(density, CARD_BOTTOM_DP) - cardTop;
        boolean card = carousel == null && handoff == 0f && sheetTop >= 0 && resting
                && container != null && container.getHeight() > 0 && room < container.getHeight();
        if (card) {
            card(container, room, cardTop - layoutY, cardGeometry);
            handoff = smooth(Math.min(1f, (1f - cardGeometry[0]) / HANDOFF_SCALE));
            if (handoff == 0f) card = false;
        }
        for (int i = 0; i < layout.getChildCount(); i++) {
            View layer = layout.getChildAt(i);
            int w = layer.getWidth();
            int h = layer.getHeight();
            float scale = 1f;
            float ty = 0f;
            if (layer.getVisibility() != View.GONE && w > 0 && h > 0 && h / (float) w >= PORTRAIT_RATIO) {
                float want = screenH / (float) h;
                if (want >= 1f && want <= maxScale) {
                    scale = want;
                    // Zoomed from its top, which then goes to the top of the screen (or the page).
                    ty = -(fullScreen ? pagerTop : 0) - (layoutTop + layer.getTop());
                }
            }
            float[] own = transforms.get(layer);
            if (card && w > 0 && h > 0) {
                card(layer, room, cardTop - layoutY, cardGeometry);
                scale += (cardGeometry[0] - scale) * handoff;
                ty += (cardGeometry[1] - ty) * handoff;
                cardOutline(layer, cardGeometry[2], cardGeometry[3]);
            } else {
                dropCardOutline(layer);
                if (own != null && own[BASE_SCALE] < 1f) {
                    // Instagram's shrink goes on top of the zoom, and the zoom fades out with how
                    // far that shrink has got. Mixing the two transforms instead (scale with
                    // scale, offset with offset) moved the reel's top down and then back up while
                    // the comments opened, and the other way round as they closed.
                    float s = own[BASE_SCALE];
                    float left = 1f - Math.min(1f, (1f - s) / Math.max(0.05f, 1f - shrinkEnd));
                    float zoom = 1f + (scale - 1f) * left;
                    ty = own[BASE_TY] + s * ty * left;
                    scale = s * zoom;
                } else if (handoff > 0f && own != null) {
                    scale += (own[BASE_SCALE] - scale) * handoff;
                    ty += (own[BASE_TY] - ty) * handoff;
                }
            }
            if (layer == container && own != null) learnShrinkEnd(own[BASE_SCALE]);
            // Instagram's own shrink works from the same pivot: its top, in the middle.
            if (layer.getScaleX() != scale || layer.getScaleY() != scale || layer.getPivotY() != 0f) {
                layer.setPivotX(w / 2f);
                layer.setPivotY(0f);
                layer.setScaleX(scale);
                layer.setScaleY(scale);
            }
            if (layer.getTranslationY() != ty) layer.setTranslationY(ty);
            if (own != null) {
                own[WRITTEN_SCALE] = scale;
                own[WRITTEN_TY] = ty;
            }
            if (scale != 1f || ty != 0f) filled.put(layer, Boolean.TRUE);
        }
        return handoff;
    }

    /** The photo a post's pager shows now, or null. */
    private View shownPhoto(View pager) {
        if (!(pager instanceof ViewGroup) || carouselImageId == 0) return null;
        ViewGroup group = (ViewGroup) pager;
        View shown = null;
        float best = Float.MAX_VALUE;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE || child.getWidth() <= 0) continue;
            float off = Math.abs(child.getLeft() + child.getTranslationX() - group.getScrollX());
            if (off < best) {
                best = off;
                shown = child;
            }
        }
        return shown != null ? shown.findViewById(carouselImageId) : null;
    }

    /**
     * The card a reel shrinks into above a sheet Instagram leaves it full size under, as Instagram
     * shrinks it above the comments: cut down to 3:4 (more of it the smaller it gets), fitted into
     * the room between the status bar and the sheet, in the middle, its corners rounded.
     *
     * @param room how tall it can be, from {@code top}
     * @param top  where its top goes, in the video layout's coordinates
     * @param out  its scale, its translation, how much is cut off its top and bottom and its
     *             corners' radius (both in its own pixels)
     */
    private void card(View layer, int room, int top, float[] out) {
        float w = layer.getWidth();
        float h = layer.getHeight();
        float cut = Math.max(0f, h - w * CARD_RATIO) / 2f;
        float q = Math.max(0f, Math.min(1f, (1f - room / h) / CARD_CUT_SPAN));
        float crop = cut * q;
        float scale = Math.max(0.05f, Math.min(1f, room / (h - 2f * crop)));
        out[0] = scale;
        // Scaled from its top: the cut-off top goes above `top`.
        out[1] = top - layer.getTop() - crop * scale;
        out[2] = crop;
        out[3] = CARD_RADIUS_DP * density * q / scale;
    }

    /** The host between the video layout (or a post's photos) and its page that Instagram has shrunk, if any. */
    private static View shrunkHost(View video, View page) {
        for (ViewParent p = video.getParent(); p instanceof View && p != page; p = p.getParent()) {
            if (((View) p).getScaleY() < 1f) return (View) p;
        }
        return null;
    }

    /**
     * Where the backdrop goes: the video layout, or for a reel shorter than the page, the first
     * host above it as big as the page. The host Instagram shrinks such a reel by clips to its
     * rounded outline, so a backdrop under it only showed inside the small reel.
     */
    private static View backdropOwner(View video, View page) {
        if (page == null) return video;
        for (View v = video; v != null && v != page; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            if (v.getScaleY() == 1f && v.getHeight() >= page.getHeight() - 1 && v.getWidth() >= page.getWidth() - 1) {
                return v;
            }
        }
        return video;
    }

    /** Maps {@code r}, in {@code v}'s coordinates, to the window's, through every transform and scroll above it. */
    private static void toWindow(View v, android.graphics.RectF r) {
        while (true) {
            android.graphics.Matrix m = v.getMatrix();
            if (!m.isIdentity()) m.mapRect(r);
            r.offset(v.getLeft(), v.getTop());
            if (!(v.getParent() instanceof View)) return;
            v = (View) v.getParent();
            r.offset(-v.getScrollX(), -v.getScrollY());
        }
    }

    private void cardOutline(View layer, float crop, float radius) {
        CardOutline card = cardOutlines.get(layer);
        if (card == null) {
            card = new CardOutline(layer.getOutlineProvider(), layer.getClipToOutline());
            cardOutlines.put(layer, card);
        }
        if (layer.getOutlineProvider() != card) layer.setOutlineProvider(card);
        if (!layer.getClipToOutline()) layer.setClipToOutline(true);
        if (card.crop != crop || card.radius != radius) {
            card.crop = crop;
            card.radius = radius;
            layer.invalidateOutline();
        }
    }

    /** Gives a layer back the outline it had before it was a card, unless Instagram set another since. */
    private void dropCardOutline(View layer) {
        CardOutline card = cardOutlines.remove(layer);
        if (card == null || layer.getOutlineProvider() != card) return;
        layer.setOutlineProvider(card.original);
        layer.setClipToOutline(card.clip);
    }

    /** A card's shape: its layer with {@code crop} off the top and bottom, rounded. */
    private static final class CardOutline extends android.view.ViewOutlineProvider {
        final android.view.ViewOutlineProvider original;
        final boolean clip;
        float crop, radius;

        CardOutline(android.view.ViewOutlineProvider original, boolean clip) {
            this.original = original;
            this.clip = clip;
        }

        @Override
        public void getOutline(View view, android.graphics.Outline outline) {
            outline.setRoundRect(0, Math.round(crop), view.getWidth(), Math.round(view.getHeight() - crop), radius);
        }
    }

    private WeakReference<View> sheetPanel, sheetView;
    /** Where the open sheet first came to rest (-1 until it has), and how long it has held still. */
    private int restTop = -1, lastSheetTop = -1, stillFrames;
    /** Frames a sheet must hold still to count as having come to rest. */
    private static final int REST_FRAMES = 3;

    /**
     * The sheet top a card is sized for: the sheet's own, but never above where it first came to
     * rest. Pulled up from there, the sheet goes over the card, as the comments sheet goes over
     * the reel Instagram shrinks, instead of shrinking it further; pulled down, the card grows.
     */
    private int cardSheetTop(int sheetTop) {
        if (sheetTop < 0) {
            restTop = -1;
            lastSheetTop = -1;
            stillFrames = 0;
            return sheetTop;
        }
        if (restTop < 0) {
            stillFrames = sheetTop == lastSheetTop ? stillFrames + 1 : 0;
            if (stillFrames >= REST_FRAMES) restTop = sheetTop;
        }
        lastSheetTop = sheetTop;
        return restTop >= 0 ? Math.max(sheetTop, restTop) : sheetTop;
    }

    /** Where the top of an open bottom sheet shows, in window coordinates, or -1 with none open. */
    private int sheetTop() {
        View panel = sheetPanel != null ? sheetPanel.get() : null;
        if (panel == null || !panel.isAttachedToWindow()) {
            panel = sheetPanelId != 0 ? root.findViewById(sheetPanelId) : null;
            sheetPanel = panel != null ? new WeakReference<>(panel) : null;
        }
        if (!(panel instanceof ViewGroup) || !panel.isShown() || ((ViewGroup) panel).getChildCount() == 0) {
            sheetView = null;
            return -1;
        }
        View sheet = ((ViewGroup) panel).getChildAt(0);
        if (!sheet.isShown() || sheet.getHeight() == 0) {
            sheetView = null;
            return -1;
        }
        // A sheet's first frame shows it laid out at the top, not yet moved down out of sight to
        // slide up from there: taken as a sheet pulled all the way up, it made a card for a frame.
        if (sheetView == null || sheetView.get() != sheet) {
            sheetView = new WeakReference<>(sheet);
            return -1;
        }
        sheet.getLocationInWindow(other);
        return other[1];
    }

    /**
     * The scale and offset Instagram itself wants on {@code layer}, kept up to date: a value that
     * differs from what {@link #fill} wrote last was set by Instagram since.
     */
    private float[] instagramsTransform(View layer) {
        float[] own = transforms.get(layer);
        if (own == null) {
            boolean pivot = layer.isPivotSet();
            own = new float[]{Float.NaN, Float.NaN, 1f, 0f,
                    pivot ? layer.getPivotX() : Float.NaN, pivot ? layer.getPivotY() : Float.NaN};
            transforms.put(layer, own);
        }
        float scale = layer.getScaleX();
        float ty = layer.getTranslationY();
        if (scale != own[WRITTEN_SCALE] || ty != own[WRITTEN_TY]) {
            // Only a shrink is Instagram's to keep (the zoom never goes below 1); anything else
            // it sets, the zoom overrides as it always has.
            boolean shrink = scale < 1f;
            own[BASE_SCALE] = shrink ? scale : 1f;
            own[BASE_TY] = shrink ? ty : 0f;
        }
        return own;
    }

    /** Takes Instagram's scale as the end of its shrink once it has stayed put for a few frames. */
    private void learnShrinkEnd(float s) {
        if (s >= 1f || s != lastShrink) {
            lastShrink = s;
            shrinkStill = 0;
            return;
        }
        if (++shrinkStill == 4 && s > 0.3f && s < 0.95f) shrinkEnd = s;
    }

    private static float smooth(float t) {
        return t * t * (3f - 2f * t);
    }

    /**
     * Lifts the caption block (the host of the caption, the button column and any row Instagram
     * adds under them) and the seek bar together, by just enough for the lowest of them to end at
     * {@code stripTop} (page coordinates). Instagram lays some reels out with room to spare (a
     * "Not interested" row, no seek bar), so a fixed lift would push those far too high.
     * <p>
     * The hosts are scrolled, not translated: Litho animates rows (expanding the description)
     * by their position relative to the LithoView, which counts the ancestors' translation but
     * not their scroll. A translated host left the animated rows pushed back down by the lift,
     * out of the host's bounds and out of sight.
     */
    private void lift(View page, int stripTop, int seekRoom) {
        page.getLocationInWindow(other);
        int lowest = Integer.MIN_VALUE;

        View info = infoId != 0 ? page.findViewById(infoId) : null;
        View infoHost = info != null && info.getParent() instanceof View && info.getParent() != page
                ? (View) info.getParent() : null;
        if (infoHost != null) {
            int bottom = contentBottom(infoHost);
            if (bottom != Integer.MIN_VALUE) {
                // A view's own scroll doesn't move it, only what it holds.
                infoHost.getLocationInWindow(location);
                lowest = location[1] - other[1] + bottom;
            }
        }

        View scrubber = scrubberId != 0 ? page.findViewById(scrubberId) : null;
        View scrubberHost = scrubber != null ? pageLevel(scrubber, page) : null;
        // While a page changes height (a reel opened under the comment bar grows into its room),
        // the seek bar's page-sized host can for a moment be the one holding the caption's host.
        // Moved, it lifted the caption twice, and Litho, counting that move, left the caption's
        // rows pushed down out of their host: the caption was gone for good. The seek bar waits
        // for the next frame instead.
        if (scrubberHost != null && infoHost != null && holds(scrubberHost, infoHost)) scrubberHost = null;
        unshiftOld(page, scrubberHost);
        if (scrubberHost != null && scrubber.isShown() && scrubber.getHeight() > 0) {
            // From the layout, not from where it shows. Coming back to Reels, Litho moves the seek
            // bar's frame back to the page bottom (see undoLithoOffset), where the host's lift no
            // longer moves it. Measured on screen, each frame's lift then read as the bar still
            // being that much too low, and the lift grew by as much every frame, scrolling the
            // caption and the buttons thousands of pixels out of sight.
            lowest = Math.max(lowest, layoutBottom(scrubber, page));
        }

        // Nothing can end below the page, so a lift past this would only push things away.
        int max = Math.max(0, page.getHeight() - stripTop);
        int by = lowest == Integer.MIN_VALUE ? 0 : Math.min(max, Math.max(0, lowest - stripTop));
        if (infoHost != null) {
            if (infoHost.getScrollY() != by) infoHost.setScrollY(by);
            lifted.put(infoHost, Boolean.TRUE);
        }
        // The seek bar sits in frames barely taller than itself (scrolling them would clip it,
        // and touches would miss it), so its page-sized host is moved instead.
        if (scrubberHost != null) {
            // Room for the "2x speed" row under it while a reel is held (see liftHint).
            int seekBy = Math.min(page.getHeight(), by + seekRoom);
            if (scrubberHost.getTranslationY() != -seekBy) scrubberHost.setTranslationY(-seekBy);
            shifted.put(scrubberHost, Boolean.TRUE);
            undoLithoOffset(scrubber, scrubberHost, seekBy);
        }
        if (underBar && settling(page)) {
            holdStill(infoHost, 0);
            holdStill(scrubberHost, 0);
        }
        clipAtBar(infoHost);
        clipAtBar(scrubberHost);
    }

    /** Pages that aren't reels, given room for the bar at their bottom (see {@link #padPlain}). */
    private final WeakHashMap<View, Integer> plainPages = new WeakHashMap<>();

    /**
     * A page in the Reels pager that isn't a reel (the "Suggested for you" accounts) has no
     * video to show behind the bar, and nothing of it is lifted the way a reel's caption is: its
     * last row ("Suggested for you", "See all") sat under the pill. It gets the bar's room as
     * bottom padding, so Instagram lays it out above the bar as it does without the patch. A
     * page that is a reel again (pages are recycled) gets its padding back.
     *
     * @param room the bar's room at the bottom of the page (px), 0 for none
     */
    private void padPlain(ViewGroup page, int room) {
        room = Math.max(0, Math.min(room, page.getHeight() / 3));
        Integer own = plainPages.get(page);
        if (room == 0 && own == null) return;
        if (own == null) own = page.getPaddingBottom();
        int want = Math.max(own, room);
        if (page.getPaddingBottom() != want) {
            page.setPadding(page.getPaddingLeft(), page.getPaddingTop(), page.getPaddingRight(), want);
            relaid = true;
        }
        if (room > 0) plainPages.put(page, own);
        else plainPages.remove(page);
    }

    /** Overlays scrolled to lift their "2x speed" row (see {@link #liftHint}). */
    private final WeakHashMap<ViewGroup, Boolean> hintOverlays = new WeakHashMap<>();
    /** The overlays' other children, moved back down by the scroll, with the offset they had. */
    private final WeakHashMap<View, Float> heldDown = new WeakHashMap<>();
    /** The tallest the hint's row can be, and the furthest from the reel's bottom it sits. */
    private static final float HINT_MAX_DP = 40f, HINT_BOTTOM_DP = 80f;

    /**
     * Holding a reel at 2x, Instagram shows "2x speed / Slide down to lock 2x speed" in a full
     * width row along the bottom of the reel's overlay, right where its own tab bar would end. With
     * the reel behind the floating bar, that row sat under the pill. It is moved up to end at
     * {@code top} (page coordinates), as the caption is; the seek bar moves up out of its way (see
     * {@link #seekRoom}), keeping Instagram's order.
     *
     * <p>The overlay is scrolled, not the row translated: Litho animates the row's text as it
     * changes ("Release to lock 2x speed", "Slide down for normal speed") by its position relative
     * to the Litho view, which counts a translation but not a scroll, so a translated row pushed
     * the new text back down out of the row and only the lock showed. The row itself can't be
     * scrolled, as its text would leave its bounds. The overlay's other children (the play button
     * in the middle, the translated stickers over the video) are moved back down by as much, so
     * only the row moves. Worked out from the row's layout position, never from where it shows,
     * so the move can't feed on itself.
     *
     * @return the room the shown row needs above it (its height and a gap), 0 when none shows
     */
    private int liftHint(View page, int top) {
        View found = overlayId != 0 ? page.findViewById(overlayId) : null;
        if (!(found instanceof ViewGroup)) return 0;
        ViewGroup overlay = (ViewGroup) found;
        int width = overlay.getWidth();
        int height = overlay.getHeight();
        if (width <= 0 || height <= 0) return 0;
        // The overlay's top in the page, from layout positions.
        int offset = 0;
        for (View v = overlay; v != page && v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            offset += v.getTop();
        }
        int room = 0;
        int maxHeight = Dims.dp(density, HINT_MAX_DP);
        int maxGap = Dims.dp(density, HINT_BOTTOM_DP);
        View hint = null;
        for (int i = 0; i < overlay.getChildCount(); i++) {
            View row = overlay.getChildAt(i);
            if (row.getWidth() != width || row.getHeight() <= 0 || row.getHeight() > maxHeight
                    || height - row.getBottom() > maxGap) {
                continue;
            }
            hint = row;
            if (row.isShown() && row.getAlpha() > 0f) room = Math.max(room, row.getHeight() + Dims.dp(density, 6f));
            break;
        }
        int want = hint == null ? 0 : Math.max(0, offset + hint.getBottom() - top);
        if (want == 0) {
            // Instagram lays the row out at no height once the speed is locked or let go.
            if (hintOverlays.remove(overlay) != null) unliftHint(overlay);
            return room;
        }
        if (overlay.getScrollY() != want) overlay.setScrollY(want);
        hintOverlays.put(overlay, Boolean.TRUE);
        for (int i = 0; i < overlay.getChildCount(); i++) {
            View child = overlay.getChildAt(i);
            Float own = heldDown.get(child);
            if (child == hint) {
                if (own != null) {
                    child.setTranslationY(own);
                    heldDown.remove(child);
                }
                continue;
            }
            if (own == null) {
                own = child.getTranslationY();
                heldDown.put(child, own);
            }
            if (child.getTranslationY() != own + want) child.setTranslationY(own + want);
        }
        return room;
    }

    /** Puts {@code overlay} and its children back where Instagram has them. */
    private void unliftHint(ViewGroup overlay) {
        if (overlay.getScrollY() != 0) overlay.setScrollY(0);
        for (int i = 0; i < overlay.getChildCount(); i++) {
            View child = overlay.getChildAt(i);
            Float own = heldDown.remove(child);
            if (own != null) child.setTranslationY(own);
        }
    }

    /** Per page: the room the seek bar makes now (px), and when that was last stepped (uptime ms). */
    private final WeakHashMap<View, float[]> seekRooms = new WeakHashMap<>();

    /**
     * How much further up the seek bar goes on {@code page}, easing towards {@code room} (the
     * "2x speed" row's, see {@link #liftHint}) as the row comes and goes, so it slides rather than
     * jumps.
     */
    private int seekRoom(View page, int room) {
        float[] st = seekRooms.get(page);
        if (st == null) {
            if (room == 0) return 0;
            st = new float[]{0f, 0f};
            seekRooms.put(page, st);
        }
        long now = SystemClock.uptimeMillis();
        float dt = st[1] == 0f ? 16.667f : Math.max(0f, Math.min(50f, now - st[1]));
        st[1] = now;
        float value = st[0] + (room - st[0]) * (1f - (float) Math.pow(0.72, dt / 16.667f));
        if (Math.abs(room - value) < 0.5f) value = room;
        st[0] = value;
        if (value == 0f) seekRooms.remove(page);
        // The next frame for the slide: a reel paused under the hold drew no more on its own.
        if (value != room) page.postInvalidateOnAnimation();
        return Math.round(value);
    }

    /**
     * Each reel page's glass strip (see {@link GlassSeekBar}), one per page. Litho swaps a page's
     * seek bar for another view now and then: a strip kept per seek bar stayed on the page, frozen
     * where the old one was, next to the new one's.
     */
    private final WeakHashMap<View, GlassSeekBar> seekGlass = new WeakHashMap<>();
    /** The seek bars whose own drawing is off, to turn back on (a swapped out one may come back). */
    private final WeakHashMap<SeekBar, Boolean> seekHidden = new WeakHashMap<>();

    /** Puts the glass strip over the seek bar of {@code page} ({@code on}), or takes it off. */
    private void glassSeek(View page, View video, boolean on) {
        View found = on && scrubberId != 0 ? page.findViewById(scrubberId) : null;
        SeekBar seekBar = found instanceof SeekBar ? (SeekBar) found : null;
        GlassSeekBar glass = seekGlass.get(page);
        if (seekBar == null) {
            if (glass != null) {
                page.getOverlay().remove(glass);
                glass.discard();
                seekGlass.remove(page);
            }
            if (!on) showSeekBars();
            return;
        }
        if (glass == null) {
            glass = new GlassSeekBar(density);
            seekGlass.put(page, glass);
            page.getOverlay().add(glass);
        }
        GlassSeekBar.hide(seekBar, false);
        seekHidden.put(seekBar, Boolean.TRUE);
        glass.update(seekBar, page, video);
    }

    /** The glass on each page's play and mute buttons. */
    private final WeakHashMap<View, ReelButtonsGlass> buttonGlass = new WeakHashMap<>();

    /** Glass on the play and mute buttons in the middle of {@code page} ({@code on}), or Instagram's circles. */
    private void glassButtons(View page, View video, boolean on) {
        ReelButtonsGlass glass = buttonGlass.get(page);
        // Photos have no video to show in the glass.
        if (!on || video == null) {
            if (glass != null) glass.release();
            return;
        }
        if (glass == null) buttonGlass.put(page, glass = new ReelButtonsGlass(root, density, PKG));
        glass.update(page, video);
    }

    /** Turns the seek bars' own drawing back on. */
    private void showSeekBars() {
        if (seekHidden.isEmpty()) return;
        for (SeekBar seekBar : seekHidden.keySet()) {
            if (seekBar != null) GlassSeekBar.hide(seekBar, true);
        }
        seekHidden.clear();
    }

    /** Views cut off at the comment bar (see {@link #clipAtBar}). */
    private final WeakHashMap<View, Boolean> barClipped = new WeakHashMap<>();
    private final Rect barClip = new Rect();

    /**
     * Under the comment bar, cuts {@code host} off where the caption ends, at a fixed place on
     * screen. A reel swiped in brought its caption and buttons up through the bar, sharp over the
     * frost and through the field's text; Instagram's own bar hid them. They now come out from
     * behind it. A reel at rest ends right there, so nothing of it is cut.
     */
    private void clipAtBar(View host) {
        if (host == null) return;
        if (!underBar || captionTop < 0) {
            if (barClipped.remove(host) != null) host.setClipBounds(null);
            return;
        }
        host.getLocationInWindow(location);
        // A pixel over, for rounding: never cut the caption resting on the line.
        int bottom = captionTop + 1 - location[1];
        if (bottom >= host.getHeight()) {
            if (barClipped.remove(host) != null) host.setClipBounds(null);
            return;
        }
        barClip.set(0, 0, host.getWidth(), Math.max(0, bottom));
        host.setClipBounds(barClip);
        barClipped.put(host, Boolean.TRUE);
    }

    /** Takes every cut at the comment bar away. */
    private void unclipAll() {
        if (barClipped.isEmpty()) return;
        for (View v : barClipped.keySet()) {
            if (v != null) v.setClipBounds(null);
        }
        barClipped.clear();
    }

    /**
     * Per page: its height last frame, and until when (uptime ms) Litho's moves in it are held
     * still (see {@link #settling}).
     */
    private final WeakHashMap<View, long[]> pageSettle = new WeakHashMap<>();
    private static final long SETTLE_MS = 700;

    /**
     * Whether {@code page} has just changed height. A reel opened under the comment bar grows
     * into the bar's room on its first frame, and Litho then animated the caption's rows and the
     * buttons from where the shorter page had them: they slid down into place over a third of a
     * second, the author's row from behind the caption, while the lift had already moved them.
     */
    private boolean settling(View page) {
        long[] st = pageSettle.get(page);
        int h = page.getHeight();
        if (st == null) {
            pageSettle.put(page, new long[]{h, 0});
            return false;
        }
        long now = SystemClock.uptimeMillis();
        if (st[0] != h) {
            if (st[0] > 0 && h > 0) st[1] = now + SETTLE_MS;
            st[0] = h;
        }
        return now < st[1];
    }

    /** Takes Litho's move animations off everything {@code host} holds (not off the host itself). */
    private static void holdStill(View host, int depth) {
        if (!(host instanceof ViewGroup) || depth > 12) return;
        ViewGroup g = (ViewGroup) host;
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c.getTranslationY() != 0f) c.setTranslationY(0f);
            holdStill(c, depth + 1);
        }
    }

    /** Whether {@code view} is {@code host} or inside it. */
    private static boolean holds(View host, View view) {
        for (View v = view; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            if (v == host) return true;
        }
        return false;
    }

    /**
     * Puts back the seek bar host moved on {@code page} before, if it isn't {@code host} any more
     * (the page was laid out again): left moved, it kept its lift on whatever it holds now.
     */
    private void unshiftOld(View page, View host) {
        WeakReference<View> ref = shiftedHost.get(page);
        View old = ref != null ? ref.get() : null;
        if (old == host) return;
        if (old != null) {
            old.setTranslationY(0f);
            shifted.remove(old);
            // Its cut at the comment bar too: only the current hosts are visited again.
            if (barClipped.remove(old) != null) old.setClipBounds(null);
        }
        if (host != null) shiftedHost.put(page, new WeakReference<>(host));
        else shiftedHost.remove(page);
    }

    /**
     * Instagram briefly lays the page out shorter on every tab switch, so coming back to Reels
     * Litho animates the seek bar's frame to its new place. Litho places animated views by their
     * ancestors' getY(), which counts the host's lift, so the frame ends its move translated down
     * by exactly the lift: the seek bar sits back at the page bottom, behind the strip and the
     * bar. Undo that leftover. A frame Litho is still animating only matches it at the very end.
     */
    private static void undoLithoOffset(View scrubber, View host, int by) {
        if (by == 0) return;
        for (View v = scrubber; v != host && v.getParent() instanceof View; v = (View) v.getParent()) {
            if (v.getTranslationY() != 0f && Math.abs(v.getTranslationY() - by) <= 2f) v.setTranslationY(0f);
        }
    }

    /**
     * The ancestor of {@code view} sitting in a page-sized container (or the page), which can be
     * moved up without being clipped. Null if there is none.
     */
    private static View pageLevel(View view, View page) {
        View v = view;
        while (v.getParent() instanceof View && v.getParent() != page) {
            View parent = (View) v.getParent();
            if (parent.getHeight() >= page.getHeight()) return v;
            v = parent;
        }
        return v.getParent() == page ? v : null;
    }

    /**
     * Where {@code view} ends in {@code page}'s coordinates going by layout alone, leaving out
     * every translation and scroll on the way (the lift's own included).
     */
    private static int layoutBottom(View view, View page) {
        int y = view.getHeight();
        for (View v = view; v != page && v.getParent() instanceof View; v = (View) v.getParent()) {
            y += v.getTop();
        }
        return y;
    }

    /**
     * The bottom of what {@code host} shows, in its own coordinates: its lowest visible child
     * with a size (Litho keeps empty spacers at the bottom).
     */
    private static int contentBottom(View host) {
        if (!(host instanceof ViewGroup)) return host.getHeight();
        ViewGroup g = (ViewGroup) host;
        int bottom = Integer.MIN_VALUE;
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c.getVisibility() != View.VISIBLE || c.getHeight() == 0 || c.getWidth() == 0) continue;
            bottom = Math.max(bottom, c.getBottom());
        }
        return bottom;
    }

    /**
     * Keeps everything in {@code views} mounted, and lets go of every Litho view held before that
     * isn't in it.
     * <p>
     * Litho only mounts what it thinks is on screen, going by its own layout. The caption and seek
     * bar are lifted by a scroll and a translation inside the page's Litho view, which Litho
     * doesn't count, so on a page sitting lower than where it rests (the one a swipe brings in, or
     * the one pulled down) Litho thought they were below the screen and took them away while they
     * showed above the bar: the caption and seek bar vanished as they came up past the bar. A Litho
     * view with transient state mounts all it holds, so those pages get it while they're on the
     * way. Only while less than half a page below: a RecyclerView doesn't recycle a page with
     * transient state, and a page this far up never leaves the screen in one frame.
     */
    private void keepMounted(List<View> views) {
        if (!heldMounted.isEmpty()) {
            for (View v : new ArrayList<>(heldMounted.keySet())) {
                if (v == null || views.contains(v)) continue;
                heldMounted.remove(v);
                v.setHasTransientState(false);
            }
        }
        for (View v : views) {
            if (heldMounted.containsKey(v)) continue;
            heldMounted.put(v, Boolean.TRUE);
            v.setHasTransientState(true);
        }
    }

    /** Adds the Litho views holding {@code page}'s caption and seek bar to {@code out}. */
    private void addLitho(ViewGroup page, List<View> out) {
        LithoViews kept = pageLitho.get(page);
        View[] found = kept != null ? kept.get() : null;
        if (found == null || found[0] == null && found[1] == null || !inPage(found, page)) {
            View info = infoId != 0 ? page.findViewById(infoId) : null;
            View scrubber = scrubberId != 0 ? page.findViewById(scrubberId) : null;
            View caption = lithoAbove(info, page);
            boolean fallback = caption == null;
            // Litho only mounts the caption once it thinks it's on screen, which for a page on
            // its way up is far too late: then it's the page's Litho view (the video's) to hold.
            // Not kept: the caption's own Litho view is looked for again until it mounts.
            if (fallback) caption = lithoAbove(page.findViewById(videoId), page);
            found = new View[]{caption, lithoAbove(scrubber, page)};
            if (!fallback) pageLitho.put(page, new LithoViews(found));
        }
        for (View v : found) {
            if (v != null && !out.contains(v)) out.add(v);
        }
    }

    /** A page's caption and seek bar Litho views, held weakly (see {@link #pageLitho}). */
    private static final class LithoViews {
        private final WeakReference<View> caption, seekBar;

        LithoViews(View[] views) {
            caption = new WeakReference<>(views[0]);
            seekBar = new WeakReference<>(views[1]);
        }

        View[] get() {
            return new View[]{caption.get(), seekBar.get()};
        }
    }

    private static boolean inPage(View[] views, View page) {
        for (View v : views) {
            if (v == null) continue;
            View p = v;
            while (p.getParent() instanceof View && p != page) p = (View) p.getParent();
            if (p != page) return false;
        }
        return true;
    }

    /** The nearest Litho view (one that mounts its content) holding {@code view} in {@code page}. */
    private static View lithoAbove(View view, View page) {
        for (View v = view; v != null && v != page; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            for (Class<?> c = v.getClass(); c != null && c != View.class; c = c.getSuperclass()) {
                if ("com.facebook.litho.BaseMountingView".equals(c.getName())) return v;
            }
        }
        return null;
    }

    private void stop() {
        smallBy = 0f;
        restoreCommentBar();
        keepMounted(java.util.Collections.emptyList());
        if (!active) return;
        active = false;
        putBack(false);
    }

    /**
     * Puts back everything it changed and takes what it draws off the screen, for good: the bar's
     * controller drops it when it fails. Each part on its own, so one that fails can't leave the
     * others' changes on screen (zoomed reels, lifted captions, a stretched comment bar, pages
     * kept from being recycled, the dimmer kept off).
     */
    void release() {
        smallBy = 0f;
        active = false;
        attempt(this::restoreCommentBar);
        attempt(() -> keepMounted(java.util.Collections.emptyList()));
        putBack(true);
        attempt(() -> {
            for (java.util.Map.Entry<View, Strip> e : strips.entrySet()) {
                if (e.getKey() != null && e.getValue() != null) e.getKey().getOverlay().remove(e.getValue());
            }
            strips.clear();
        });
        attempt(() -> {
            View host = topHost != null ? topHost.get() : null;
            if (host != null && topBand != null) host.getOverlay().remove(topBand);
            topHost = null;
        });
        attempt(() -> {
            View host = sheetBandHost != null ? sheetBandHost.get() : null;
            if (host != null && sheetBand != null) host.getOverlay().remove(sheetBand);
            sheetBandHost = null;
        });
        pageLitho.clear();
    }

    private static void attempt(Runnable part) {
        try {
            part.run();
        } catch (Throwable t) {
            android.util.Log.w(LiquidGlassNavBarPatch.TAG, "Could not put back part of Reels", t);
        }
    }

    /**
     * Puts back what the effect changed on the reels.
     *
     * @param now the sheet's dimmer too, even while it shows (see {@link #restoreSheetFades})
     */
    private void putBack(boolean now) {
        attempt(() -> {
            for (View v : lifted.keySet()) {
                if (v != null) v.setScrollY(0);
            }
            lifted.clear();
            for (java.util.Map.Entry<View, Integer> e : plainPages.entrySet()) {
                View v = e.getKey();
                if (v != null) v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), e.getValue());
            }
            plainPages.clear();
        });
        attempt(() -> {
            for (ViewGroup g : new ArrayList<>(hintOverlays.keySet())) {
                if (g != null) unliftHint(g);
            }
            hintOverlays.clear();
            heldDown.clear();
            seekRooms.clear();
        });
        attempt(() -> {
            for (java.util.Map.Entry<View, GlassSeekBar> e : new ArrayList<>(seekGlass.entrySet())) {
                if (e.getKey() != null && e.getValue() != null) {
                    e.getKey().getOverlay().remove(e.getValue());
                    e.getValue().discard();
                }
            }
            seekGlass.clear();
            showSeekBars();
        });
        attempt(() -> {
            for (ReelButtonsGlass glass : buttonGlass.values()) glass.release();
            buttonGlass.clear();
        });
        attempt(() -> {
            for (View v : shifted.keySet()) {
                if (v != null) v.setTranslationY(0f);
            }
            shifted.clear();
            shiftedHost.clear();
            pageSettle.clear();
        });
        attempt(this::unclipAll);
        attempt(() -> {
            for (View v : filled.keySet()) {
                if (v == null) continue;
                // A reel Instagram has shrunk above a sheet goes back to how Instagram has it,
                // pivot and all (it shrinks from the same one).
                float[] own = transforms.get(v);
                boolean shrunk = own != null && own[BASE_SCALE] < 1f;
                v.setScaleX(shrunk ? own[BASE_SCALE] : 1f);
                v.setScaleY(shrunk ? own[BASE_SCALE] : 1f);
                v.setTranslationY(shrunk ? own[BASE_TY] : 0f);
                if (!shrunk && own != null) {
                    if (Float.isNaN(own[PIVOT_X])) {
                        v.resetPivot();
                    } else {
                        v.setPivotX(own[PIVOT_X]);
                        v.setPivotY(own[PIVOT_Y]);
                    }
                }
            }
            filled.clear();
            transforms.clear();
        });
        attempt(() -> {
            for (View v : new ArrayList<>(cardOutlines.keySet())) {
                if (v != null) dropCardOutline(v);
            }
            cardOutlines.clear();
        });
        attempt(() -> {
            View header = headerView != null ? headerView.get() : null;
            if (header != null) fade(header, 0f);
        });
        attempt(() -> restoreSheetFades(now));
        attempt(() -> {
            for (java.util.Map.Entry<View, Float> e : faded.entrySet()) {
                if (e.getKey() != null) e.getKey().setAlpha(e.getValue());
            }
            faded.clear();
        });
        attempt(() -> {
            View owner = backdropOwner != null ? backdropOwner.get() : null;
            if (owner != null && owner.getBackground() == backdrop) owner.setBackground(null);
            backdropOwner = null;
        });
        attempt(() -> {
            if (sheetBand != null) sheetBand.hide();
            for (Strip strip : strips.values()) {
                if (strip != null) strip.hide();
            }
            if (topBand != null) topBand.hide();
        });
    }

    /**
     * Under a reel opened from a post, a profile, Explore or a chat, Instagram shows a solid "Add
     * comment" bar ("Reply" in a chat) and stops the reel above it, while on the Reels tab the reel
     * goes on under the glass bar.
     * Here the reel goes on under the comment bar too: the view above the bar gets a negative
     * bottom margin as tall as the bar (the column gives the reel that room, and the bar, drawn
     * after it, stays on top), the bar's backgrounds go, and its field becomes a glass capsule.
     *
     * @return where the frost under the bar starts, in window coordinates, or -1 when there's no bar
     */
    private int underCommentBar(ViewGroup pager) {
        if (footerId == 0) return -1;
        View footer = footerView != null ? footerView.get() : null;
        View viewer = shownViewer();
        // A bar left hidden in a viewer further back, or one in another viewer, is not this
        // viewer's: look again.
        if (footer == null || !footer.isAttachedToWindow() || !footer.isShown() || viewer == null || !holds(viewer, footer)) {
            footer = viewer != null ? viewer.findViewById(footerId) : null;
            footerView = footer != null ? new WeakReference<>(footer) : null;
        }
        if (footer == null || !(footer.getParent() instanceof ViewGroup)) {
            restoreCommentBar();
            return -1;
        }
        // Instagram hides the bar for a moment as the comments open and close. Putting the layout
        // back then, and stretching it again after, made the reel jump twice and showed the bar's
        // own black for a frame: it all stays as it is until the reel is left, and so do the
        // caption and the frost (dropped for those frames, the caption fell into the bar).
        if (!footer.isShown() || footer.getHeight() <= 0) {
            if (stretched.isEmpty()) return -1;
            captionTop = keptCaptionTop;
            return keptStripTop;
        }
        ViewParent column = footer.getParent();
        View above = pager;
        while (above != null && above.getParent() != column) {
            above = above.getParent() instanceof View ? (View) above.getParent() : null;
        }
        if (above == null || !(above.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) {
            restoreCommentBar();
            return -1;
        }
        // The page goes on under the navigation bar too (see behindNavigation): the bar takes
        // its height as padding, so the field stays above the gesture pill.
        int nav = navigationInset();
        Integer ownPad = padded.get(footer);
        if (ownPad == null) {
            ownPad = footer.getPaddingBottom();
            padded.put(footer, ownPad);
        }
        // As tall as the bar will be with that padding: measured after, the margin was a frame
        // behind, and the reel went through two sizes before it settled.
        int footerHeight = footer.getHeight() - footer.getPaddingBottom() + ownPad + nav;
        if (footer.getPaddingBottom() != ownPad + nav) {
            footer.setPadding(footer.getPaddingLeft(), footer.getPaddingTop(), footer.getPaddingRight(), ownPad + nav);
            relaid = true;
        }
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) above.getLayoutParams();
        Integer own = stretched.get(above);
        if (own == null) {
            own = lp.bottomMargin;
            stretched.put(above, own);
        }
        int want = own - footerHeight;
        if (lp.bottomMargin != want) {
            lp.bottomMargin = want;
            above.setLayoutParams(lp);
            relaid = true;
        }
        View field = composerId != 0 ? footer.findViewById(composerId) : null;
        if (field == null && replyComposerId != 0) field = footer.findViewById(replyComposerId);
        clearBackgrounds(footer, field, 0);
        if (field != null && field.getHeight() > 0) {
            if (fieldGlass == null) {
                // Dark glass over the frost, with a fine light rim: a light fill washed the field
                // out to a flat grey over bright reels.
                fieldGlass = new GradientDrawable();
                fieldGlass.setColor(0x38000000);
                fieldGlass.setStroke(Math.max(1, Dims.dp(density, 0.8f)), 0x2EFFFFFF);
            }
            // Only on a change: setCornerRadius always invalidates, and from onPreDraw that asked
            // for another frame every frame, so the window never stopped drawing.
            float radius = field.getHeight() / 2f;
            if (radius != fieldRadius) {
                fieldRadius = radius;
                fieldGlass.setCornerRadius(radius);
            }
            if (field.getBackground() != fieldGlass) {
                if (!cleared.containsKey(field)) cleared.put(field, field.getBackground());
                field.setBackground(fieldGlass);
            }
            field.getLocationInWindow(other);
            keptFieldTop = other[1];
            captionTop = other[1] - Dims.dp(density, FOOTER_CAPTION_ABOVE_DP);
            return keep(other[1] - Dims.dp(density, FOOTER_STRIP_ABOVE_DP));
        }
        footer.getLocationInWindow(other);
        keptFieldTop = other[1];
        captionTop = other[1];
        return keep(other[1]);
    }

    private int keep(int stripTop) {
        keptCaptionTop = captionTop;
        keptStripTop = stripTop;
        return stripTop;
    }

    /** Takes the comment bar's backgrounds away, down to its field, which gets the capsule instead. */
    private void clearBackgrounds(View view, View field, int depth) {
        if (view == field || depth > 3) return;
        Drawable bg = view.getBackground();
        // A ripple is a button's touch feedback, not the bar's fill.
        if (bg != null && !(bg instanceof android.graphics.drawable.RippleDrawable)) {
            if (!cleared.containsKey(view)) cleared.put(view, bg);
            view.setBackground(null);
        }
        if (view instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) view;
            for (int i = 0; i < g.getChildCount(); i++) clearBackgrounds(g.getChildAt(i), field, depth + 1);
        }
    }

    /**
     * Whether a reel opened without the bar goes on under the comment bar: then the page goes on
     * under the navigation bar as well (the glass bar's controller drops its margin), or the
     * gesture pill sat on a black band below the frosted comment bar.
     */
    boolean behindNavigation() {
        return !stretched.isEmpty();
    }

    /** The navigation bar's height at the bottom of the window. */
    private int navigationInset() {
        android.view.WindowInsets insets = root.getRootWindowInsets();
        if (insets == null) return 0;
        return insets.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom;
    }

    /**
     * Instagram's seek bar takes touches in a taller strip of its own, kept in its main container
     * a fixed height above that container's bottom. Under the comment bar the reel's container
     * reaches the screen's bottom (the gap above the navigation bar is taken), so the strip went
     * down with it, onto the comment field: a tap on "Add comment" went to the seek bar and the
     * comments never opened. The strip goes onto the seek bar again (lifted above the field with
     * the caption), and never below the field's top.
     */
    private void alignSeekTouch(ViewGroup list) {
        View touch = seekTouch != null ? seekTouch.get() : null;
        if (touch == null || !touch.isAttachedToWindow()) {
            long now = SystemClock.uptimeMillis();
            if (seekTouchId == 0 || now - seekTouchScan < RESCAN_MS) return;
            seekTouchScan = now;
            touch = root.findViewById(seekTouchId);
            seekTouch = touch != null ? new WeakReference<>(touch) : null;
            if (touch == null) return;
        }
        int height = touch.getHeight();
        if (height <= 0) return;
        touch.getLocationInWindow(location);
        float layoutTop = location[1] - touch.getTranslationY();
        float top = layoutTop;
        View scrubber = shownScrubber(list);
        if (scrubber != null) {
            scrubber.getLocationInWindow(other);
            top = other[1] + (scrubber.getHeight() - height) / 2f;
        }
        top = Math.min(top, keptFieldTop - height);
        // Only ever up: below where Instagram has it, it would cover the field all the more.
        float want = Math.min(0f, Math.round(top - layoutTop));
        if (touch.getTranslationY() != want) touch.setTranslationY(want);
    }

    /** The seek bar of the page showing (the one nearest the top of the pager's list), if it shows. */
    private View shownScrubber(ViewGroup pager) {
        if (scrubberId == 0) return null;
        pager.getLocationInWindow(location);
        View page = null;
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < pager.getChildCount(); i++) {
            View child = pager.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;
            child.getLocationInWindow(other);
            int off = Math.abs(other[1] - location[1]);
            if (off < best) {
                best = off;
                page = child;
            }
        }
        View scrubber = page != null ? page.findViewById(scrubberId) : null;
        return scrubber != null && scrubber.isShown() && scrubber.getHeight() > 0 ? scrubber : null;
    }

    /** Puts the comment bar and the view above it back as Instagram had them. */
    private void restoreCommentBar() {
        View touch = seekTouch != null ? seekTouch.get() : null;
        if (touch != null && touch.getTranslationY() != 0f) touch.setTranslationY(0f);
        if (padded.isEmpty() && stretched.isEmpty() && cleared.isEmpty()) return;
        for (java.util.Map.Entry<View, Integer> e : padded.entrySet()) {
            View v = e.getKey();
            if (v != null && v.getPaddingBottom() != e.getValue()) {
                v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), e.getValue());
                // Still on screen: the frame waits for the layout put back.
                if (v.isShown()) relaid = true;
            }
        }
        padded.clear();
        for (java.util.Map.Entry<View, Integer> e : stretched.entrySet()) {
            View v = e.getKey();
            if (v != null && v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
                if (lp.bottomMargin != e.getValue()) {
                    lp.bottomMargin = e.getValue();
                    v.setLayoutParams(lp);
                    if (v.isShown()) relaid = true;
                }
            }
        }
        stretched.clear();
        for (java.util.Map.Entry<View, Drawable> e : cleared.entrySet()) {
            if (e.getKey() != null) e.getKey().setBackground(e.getValue());
        }
        cleared.clear();
    }

    /** The pager of the Reels viewer showing, found again when Instagram replaces it. */
    private ViewGroup pager(boolean opened) {
        ViewGroup cached = pager != null ? pager.get() : null;
        // The pager of the newest viewer showing: looked for in that viewer only, once (now and
        // then while it has none).
        View viewer = shownViewer();
        if (viewer != null) {
            long now = SystemClock.uptimeMillis();
            // A pager taken out of the viewer (Instagram making it again) is looked for again too.
            boolean lost = cached == null || !cached.isAttachedToWindow();
            if (pagerViewer == null || pagerViewer.get() != viewer || (lost && now - lastScan >= RESCAN_MS)) {
                lastScan = now;
                View found = viewer.findViewById(pagerId);
                cached = found instanceof ViewGroup ? (ViewGroup) found : null;
                pager = cached != null ? new WeakReference<>(cached) : null;
                pagerViewer = new WeakReference<>(viewer);
            }
            if (cached != null) return cached.isShown() && cached.getHeight() > 0 ? cached : null;
        }
        if (opened) return null;
        // No viewer reported (an Instagram build the hook missed): search the screen now and then.
        pagerViewer = null;
        if (cached != null && cached.isShown()) return cached;
        long now = SystemClock.uptimeMillis();
        // Right after Reels comes up the pager may not be laid out yet: look again next frame,
        // or the reel shows letterboxed for a moment before it fills the page.
        if (now >= searchUntil && now - lastScan < RESCAN_MS) return null;
        lastScan = now;
        List<View> found = new ArrayList<>();
        collect(root, found);
        for (View v : found) {
            if (v instanceof ViewGroup && v.isShown() && v.getHeight() > 0) {
                pager = new WeakReference<>((ViewGroup) v);
                return (ViewGroup) v;
            }
        }
        pager = null;
        return null;
    }

    private void collect(View view, List<View> out) {
        if (view.getVisibility() != View.VISIBLE) return;
        if (view.getId() == pagerId) {
            out.add(view);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) view;
            for (int i = 0; i < g.getChildCount(); i++) collect(g.getChildAt(i), out);
        }
    }

    /** A page's frosted bottom strip, drawn in its video layout's overlay. */
    private final class Strip extends Drawable {
        /** What the strip recorded, so it never draws itself (see {@link RenderLoop}). */
        private final RenderLoop.Recording loop = new RenderLoop.Recording("reels strip");
        /** Made on the first frosted frame: the solid bar's shade needs neither (nor Android 10). */
        private RenderNode backdrop;
        private RenderNode[] levels;
        private final Paint tint = new Paint();
        /** The solid bar's strip: no video, only a shade (see {@link #drawShade}). */
        private final Paint shade = new Paint();
        private boolean plain;
        private int shadeFor = -1;
        private WeakReference<View> video;
        private int maskFor = -1;
        /** The Frost the levels are blurred with and the Milk the tint was made with. */
        private float frostFor = Float.NaN, milkFor = Float.NaN;
        /** The resolution the level effects were made for (see {@link ReelsBlur#STRIP_SCALE}). */
        private float scaleFor = Float.NaN;
        private boolean underBarFor;
        private float shadeFromFor = -1f;
        private final int pad = Dims.dp(density, PAD_DP);

        void update(View page, View video, int height, boolean plain) {
            this.video = new WeakReference<>(video);
            if (this.plain != plain) {
                this.plain = plain;
                invalidateSelf();
            }
            // The page's bottom `height`, in the video layout's coordinates.
            video.getLocationInWindow(location);
            page.getLocationInWindow(other);
            int bottom = other[1] + page.getHeight() - location[1];
            int top = bottom - height;
            Rect b = getBounds();
            boolean moved = false;
            if (b.left != 0 || b.top != top || b.right != video.getWidth() || b.bottom != bottom) {
                setBounds(0, top, video.getWidth(), bottom);
                moved = true;
            }
            // Record the video again when it has a new frame (its player view redrew) or the strip
            // moved over it. Asking for that every frame kept the window drawing at the display's
            // rate, a paused reel too. A shade doesn't change with the video.
            boolean changed = moved || video.isDirty() || frostFor != frost || milkFor != milk || underBarFor != underBar
                    || shadeFromFor != shadeFrom;
            // The shade only when it moved (the bar shrinking or hiding, a sheet): nothing else
            // redraws the video layout under a paused reel.
            if ((plain ? moved : changed) && page.getGlobalVisibleRect(visible)) invalidateSelf();
        }

        void hide() {
            video = null;
            if (getBounds().isEmpty()) return;
            setBounds(0, 0, 0, 0);
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            View video = this.video != null ? this.video.get() : null;
            Rect b = getBounds();
            int w = b.width();
            int h = b.height();
            if (video == null || w <= 0 || h <= 0) return;
            if (plain) {
                drawShade(canvas, b);
                return;
            }
            if (!canvas.isHardwareAccelerated() || !frostSupported()) return;
            if (backdrop == null) {
                backdrop = new RenderNode("ReelsBlurBackdrop");
                levels = new RenderNode[RADII_DP.length];
                for (int i = 0; i < levels.length; i++) levels[i] = new RenderNode("ReelsBlurLevel" + i);
                RenderNode[] all = new RenderNode[levels.length + 1];
                all[0] = backdrop;
                System.arraycopy(levels, 0, all, 1, levels.length);
                loop.nodes(all);
            }
            updateMasks(h);
            float sc = STRIP_SCALE;
            if (frostFor != frost || effectsFor != maskVersion || scaleFor != sc) {
                frostFor = frost;
                effectsFor = maskVersion;
                scaleFor = sc;
                for (int i = 0; i < levels.length; i++) {
                    float r = RADII_DP[i] * frost * density * sc;
                    // Blurred and faded in by its mask in one effect: no layer of its own per
                    // level to fade it in, which cost a render pass each, every frame.
                    levels[i].setRenderEffect(RenderEffect.createBlendModeEffect(
                            RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP),
                            RenderEffect.createShaderEffect(levelMask(i, h, sc)), android.graphics.BlendMode.DST_IN));
                }
            }

            // The video layout, in the strip's coordinates, from `pad` above the strip down, at
            // the strip's resolution: blurred, a smaller copy looks the same and costs the GPU a
            // fraction (every pass of every level is over all its pixels, on every video frame).
            int rh = h + pad;
            int sw = Math.max(1, (int) Math.ceil(w * sc));
            int srh = Math.max(1, (int) Math.ceil(rh * sc));
            backdrop.setPosition(0, 0, sw, srh);
            RecordingCanvas rc = backdrop.beginRecording(sw, srh);
            loop.begin();
            try {
                rc.drawColor(Color.BLACK);
                rc.scale(sc, sc);
                rc.translate(0, -(b.top - pad));
                drawVideoLayers(rc, video);
            } finally {
                loop.end();
                backdrop.endRecording();
            }
            // Inside the video it recorded, the strip would draw itself until the renderer crashes.
            if (getCallback() instanceof View && !loop.drawIn((View) getCallback())) return;

            int save = canvas.save();
            canvas.translate(b.left, b.top);
            canvas.clipRect(0, 0, w, h);
            for (int i = 0; i < levels.length; i++) {
                RenderNode level = levels[i];
                level.setPosition(0, 0, sw, srh);
                RecordingCanvas lc = level.beginRecording(sw, srh);
                try {
                    lc.drawRenderNode(backdrop);
                } finally {
                    level.endRecording();
                }
                int at = canvas.save();
                canvas.translate(0, -pad);
                canvas.scale(1f / sc, 1f / sc);
                canvas.drawRenderNode(level);
                canvas.restoreToCount(at);
            }
            canvas.drawRect(0, 0, w, h, tint);
            canvas.restoreToCount(save);
        }

        /**
         * Darkens the reel behind the bar, more towards the bottom edge, so the solid pill sits
         * on a calm bit of the video and the lifted caption keeps the dark ground it had above
         * Instagram's black band.
         */
        private void drawShade(Canvas canvas, Rect b) {
            int h = b.height();
            if (h != shadeFor) {
                shadeFor = h;
                float feather = Math.min(h * 0.6f, FEATHER_DP * density) / h;
                shade.setShader(new LinearGradient(0, 0, 0, h,
                        new int[]{0, 0x30000000, 0x60000000},
                        new float[]{0f, feather, 1f}, Shader.TileMode.CLAMP));
            }
            int save = canvas.save();
            canvas.translate(b.left, b.top);
            canvas.drawRect(0, 0, b.width(), h, shade);
            canvas.restoreToCount(save);
        }

        /** Bumped whenever the masks change, and the one the level effects were made with. */
        private int maskVersion, effectsFor = -1;

        /**
         * Level {@code i}'s mask (eased in over its part of the feather) in the level's own
         * coordinates, which start {@code pad} above the strip: clear above the strip.
         */
        private Shader levelMask(int i, int h, float scale) {
            Shader mask = eased(h, RAMPS[i][0] * featherFor, RAMPS[i][1] * featherFor, 0, 0xFF);
            android.graphics.Matrix m = new android.graphics.Matrix();
            m.setTranslate(0, pad);
            m.postScale(scale, scale);
            mask.setLocalMatrix(m);
            return mask;
        }

        /** The feather the masks were made for, as a fraction of the strip's height. */
        private float featherFor;

        private void updateMasks(int h) {
            if (h == maskFor && milk == milkFor && underBar == underBarFor && shadeFrom == shadeFromFor) return;
            maskFor = h;
            milkFor = milk;
            underBarFor = underBar;
            shadeFromFor = shadeFrom;
            float feather = Math.min(h * 0.6f, FEATHER_DP * stripScale * density) / h;
            featherFor = feather;
            maskVersion++;
            // iOS greys the strip a little, more towards the bottom edge.
            int mid = GlassLook.alpha(0x18 * milk) << 24;
            int end = GlassLook.alpha(0x38 * milk) << 24;
            if (underBar) {
                // Darkens to the caption gradient's shade by where that gradient ends, so the
                // reel is as dark on both sides of it.
                float at = Math.max(0.05f, Math.min(0.95f, shadeFrom));
                int shade = Math.max(GlassLook.alpha(0x18 * milk), CAPTION_SHADE) << 24;
                tint.setShader(new LinearGradient(0, 0, 0, h,
                        new int[]{0, shade, Math.max(GlassLook.alpha(0x38 * milk), CAPTION_SHADE) << 24},
                        new float[]{0f, at, 1f}, Shader.TileMode.CLAMP));
            } else {
                tint.setShader(new LinearGradient(0, 0, 0, h,
                        new int[]{0, mid, end},
                        new float[]{0f, feather, 1f}, Shader.TileMode.CLAMP));
            }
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

    /**
     * The video behind the status bar. The pages start below it and clip there (Instagram hides
     * its header by sliding it out of the page, so they must keep clipping), so the zoomed video's
     * top is drawn again here, sharp, in the overlay of the first container that reaches the top
     * of the screen: the video of the page right under it, where it is on screen. Darkened a little, as Instagram's
     * gradient under its header darkens the page below it.
     */
    private final class TopBand extends Drawable {
        private final Paint tint = new Paint();
        private final int[] at = new int[2];
        private WeakReference<ViewGroup> list;
        private int tintFor = -1;
        /** The band's left edge and its bottom (the pages' top), in window coordinates. */
        private int originX, seam;
        /** How far a zoomed reel's video reaches above its page (the status bar's height). */
        private int ext;
        private WeakReference<View> host;
        private final RenderNode live = new RenderNode("ReelsTopBand");
        private final RenderNode held = new RenderNode("ReelsTopBandHeld");
        /** What the band recorded, so it never draws itself (see {@link RenderLoop}). */
        private final RenderLoop.Recording loop = new RenderLoop.Recording("reels top band").nodes(live, held);
        /**
         * What the band showed at rest, copied every {@link #BAND_SNAPSHOT_MS}: a swipe holds it
         * (blurred) instead of showing the reels sliding past, and it dissolves into the reel
         * that settles. Two bitmaps, so a copy in flight never tears the one shown.
         */
        private android.graphics.Bitmap snapshot, spare;
        private boolean copying;
        private long copiedAt;
        private final Rect copyRect = new Rect();
        private final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);

        void update(View host, ViewGroup list, int pagerLeft, int pagerTop, int width) {
            this.list = new WeakReference<>(list);
            this.host = new WeakReference<>(host);
            host.getLocationInWindow(at);
            int left = pagerLeft - at[0];
            Rect b = getBounds();
            int bottom = pagerTop - at[1];
            boolean resized = b.left != left || b.top != -at[1] || b.right != left + width || b.bottom != bottom;
            if (resized) setBounds(left, -at[1], left + width, bottom);
            boolean moved = resized || originX != pagerLeft || seam != pagerTop || ext != pagerTop + at[1];
            originX = pagerLeft;
            seam = pagerTop;
            ext = pagerTop + at[1];
            // Only when the reels moved or one of them has a new frame (their list redrew).
            if (moved || list.isDirty()) invalidateSelf();
        }

        void hide() {
            list = null;
            setBounds(0, 0, 0, 0);
        }

        @Override
        public void draw(Canvas canvas) {
            ViewGroup list = this.list != null ? this.list.get() : null;
            Rect b = getBounds();
            int w = b.width();
            int h = b.height();
            if (list == null || w <= 0 || h <= 0 || !canvas.isHardwareAccelerated()) return;
            if (tintFor != ext) {
                tintFor = ext;
                tint.setShader(new LinearGradient(0, ext, 0, 0, 0x4A000000, 0x60000000, Shader.TileMode.CLAMP));
            }
            int save = canvas.save();
            canvas.translate(b.left, b.top);
            canvas.clipRect(0, 0, w, h);
            // From here on, window coordinates (x from the band's left edge).
            canvas.translate(0, -(seam - ext));

            // The reel nearest to resting under the band: the one showing, or the one a swipe is
            // bringing in. It is drawn where it will rest, not where it is: the band shows where
            // the swipe is heading, never the reels sliding past.
            View target = null;
            int dist = Integer.MAX_VALUE;
            for (int i = 0; i < list.getChildCount(); i++) {
                View page = list.getChildAt(i);
                if (page.getVisibility() != View.VISIBLE) continue;
                page.getLocationInWindow(at);
                int d = Math.abs(at[1] - seam);
                if (d < dist) {
                    dist = d;
                    target = page;
                }
            }
            live.setPosition(0, 0, w, ext);
            RecordingCanvas rc = live.beginRecording(w, ext);
            loop.begin();
            try {
                rc.translate(0, -(seam - ext));
                rc.drawColor(Color.BLACK);
                if (target != null) {
                    target.getLocationInWindow(at);
                    rc.translate(0, seam - at[1]);
                    drawPage(rc, target);
                }
            } finally {
                loop.end();
                live.endRecording();
            }
            // Inside the reel it recorded, the band would draw itself until the renderer crashes.
            View bandHost = getCallback() instanceof View ? (View) getCallback() : null;
            if (bandHost != null && !loop.drawIn(bandHost)) {
                canvas.restoreToCount(save);
                return;
            }

            // Hold and settle. Live, the band showed the reels sliding past the status bar, a run
            // of colors from two videos flicking by in a strip of their own. Now a swipe holds the
            // band on what it showed at rest (copied every so often, blurred), and over the last
            // stretch of the swipe the arriving reel comes into focus, tied to the swipe itself:
            // fully there as it lands, with nothing held after.
            int pageH = target != null ? target.getHeight() : 0;
            float p = target == null || pageH == 0 ? 0f
                    : Math.max(0f, Math.min(1f, 1f - dist / (BAND_SETTLE * pageH)));
            boolean atRest = target != null && dist <= 1;
            float e = p * p * (3f - 2f * p);

            int bandSave = canvas.save();
            canvas.translate(0, seam - ext);
            canvas.clipRect(0, 0, w, ext);
            if (atRest || snapshot == null) {
                live.setRenderEffect(null);
                canvas.drawRenderNode(live);
                canvas.drawRect(0, 0, w, ext, tint);
                if (atRest) maybeCopy(w);
            } else {
                float r = (1f - e) * BAND_BLUR_DP * density;
                live.setRenderEffect(r >= 0.5f ? RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP) : null);
                canvas.drawRenderNode(live);
                canvas.drawRect(0, 0, w, ext, tint);
                // The snapshot already has the tint in it.
                if (e < 1f) {
                    recordHeld(w);
                    int layer = canvas.saveLayerAlpha(0, 0, w, ext, Math.round(255 * (1f - e)));
                    canvas.drawRenderNode(held);
                    canvas.restoreToCount(layer);
                }
            }
            canvas.restoreToCount(bandSave);

            canvas.restoreToCount(save);
        }

        /** The held snapshot, stretched over the band and blurred. */
        private void recordHeld(int w) {
            held.setPosition(0, 0, w, ext);
            float r = BAND_BLUR_DP * density;
            held.setRenderEffect(RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP));
            RecordingCanvas rc = held.beginRecording(w, ext);
            try {
                rc.drawBitmap(snapshot, null, new Rect(0, 0, w, ext), bitmapPaint);
            } finally {
                held.endRecording();
            }
        }

        /** Copies what the band shows now (at rest) into {@link #spare}, then swaps it in. */
        private void maybeCopy(int w) {
            long now = SystemClock.uptimeMillis();
            if (copying || now - copiedAt < BAND_SNAPSHOT_MS || ext <= 0) return;
            View host = this.host != null ? this.host.get() : null;
            android.view.Window window = host != null ? BackdropSampler.windowOf(host.getContext()) : null;
            if (window == null || !host.isAttachedToWindow()) return;
            int bw = Math.max(1, w / 4), bh = Math.max(1, ext / 4);
            if (spare == null || spare.getWidth() != bw || spare.getHeight() != bh) {
                spare = android.graphics.Bitmap.createBitmap(bw, bh, android.graphics.Bitmap.Config.ARGB_8888);
            }
            copyRect.set(originX, seam - ext, originX + w, seam);
            copiedAt = now;
            copying = true;
            final android.graphics.Bitmap target = spare;
            try {
                android.view.PixelCopy.request(window, copyRect, target, result -> {
                    copying = false;
                    if (result != android.view.PixelCopy.SUCCESS) return;
                    spare = snapshot;
                    snapshot = target;
                }, handler);
            } catch (Throwable t) {
                copying = false;
            }
        }

        /** {@code page}'s video where it is on screen, from its zoomed top down (window coordinates). */
        private void drawPage(Canvas canvas, View page) {
            View video = page != null && videoId != 0 ? page.findViewById(videoId) : null;
            if (video == null) return;
            int save = canvas.save();
            page.getLocationInWindow(at);
            canvas.clipRect(at[0] - originX, at[1] - seam, at[0] - originX + page.getWidth(), at[1] + page.getHeight());
            video.getLocationInWindow(at);
            canvas.translate(at[0] - originX, at[1]);
            drawVideoLayers(canvas, video);
            canvas.restoreToCount(save);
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

    /**
     * Behind the small reel Instagram shows above an open sheet, where it leaves black: the reel
     * itself, mirrored out from each of its edges and blurred, as if it ran on past them. The
     * background of the reel's video layout, so it lies under the reel and all of Instagram's UI
     * (the mute button beside it); the page clips it where the page starts, and {@link SheetBand}
     * draws it again behind the status bar. Recorded in window coordinates, at a fraction of the
     * size: it is blurred anyway.
     */
    private final class SheetBackdrop extends Drawable {
        final RenderNode node = new RenderNode("ReelsSheetBackdrop");
        /** What the backdrop recorded, so it never draws itself (see {@link RenderLoop}). */
        private final RenderLoop.Recording loop = new RenderLoop.Recording("reels sheet").nodes(node);
        private final Paint tint = new Paint();
        private final android.graphics.Outline outline = new android.graphics.Outline();
        private final Rect clip = new Rect();
        private final Rect outlineRect = new Rect();
        private final int[] at = new int[2];
        /** The reel as it shows, in window coordinates. */
        final android.graphics.RectF reel = new android.graphics.RectF();
        /** Where the backdrop's view is in the window, and the size of the window. */
        int ox, oy, width, height;
        /** The video layout's top left in the window, and how much it's scaled there. */
        float vx, vy, vs = 1f;
        private final android.graphics.RectF mapped = new android.graphics.RectF();
        private WeakReference<View> video;
        private WeakReference<View> owner;
        private float alpha;
        private float blurFor = -1f;

        void update(View video, View owner, float handoff) {
            tint.setColor(GlassLook.alpha(Color.alpha(BACKDROP_TINT) * milk) << 24);
            this.video = new WeakReference<>(video);
            this.owner = new WeakReference<>(owner);
            alpha = handoff;
            // The video changes every frame without the layout knowing: record it again.
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            View video = this.video != null ? this.video.get() : null;
            if (video == null || !canvas.isHardwareAccelerated() || !measure(video)) return;
            loop.begin();
            try {
                record(video);
            } finally {
                loop.end();
            }
            // Inside the reel it recorded, it would draw itself until the renderer crashes.
            if (getCallback() instanceof View && !loop.drawIn((View) getCallback())) return;
            int save = canvas.save();
            canvas.translate(-ox, -oy);
            paint(canvas);
            canvas.restoreToCount(save);
        }

        /** Draws the backdrop over the window, onto a canvas in window coordinates. */
        void paint(Canvas canvas) {
            int save = alpha < 1f
                    ? canvas.saveLayerAlpha(0, 0, width, height, Math.round(255 * alpha))
                    : canvas.save();
            canvas.save();
            canvas.scale(BACKDROP_DOWNSCALE, BACKDROP_DOWNSCALE);
            canvas.drawRenderNode(node);
            canvas.restore();
            canvas.drawRect(0, 0, width, height, tint);
            canvas.restoreToCount(save);
        }

        /**
         * Where the reel shows: its container's place and transform, and those of every host above
         * it (Instagram shrinks a reel shorter than the page by a host), cut to Instagram's
         * rounded clip.
         */
        private boolean measure(View video) {
            View c = containerId != 0 ? video.findViewById(containerId) : null;
            if (c == null || c.getParent() != video || c.getWidth() == 0 || c.getHeight() == 0) return false;
            View owner = this.owner != null ? this.owner.get() : null;
            (owner != null ? owner : video).getLocationInWindow(at);
            ox = at[0];
            oy = at[1];
            mapped.set(0, 0, video.getWidth(), video.getHeight());
            toWindow(video, mapped);
            vx = mapped.left;
            vy = mapped.top;
            vs = video.getWidth() > 0 ? mapped.width() / video.getWidth() : 1f;
            View rootView = video.getRootView();
            width = rootView.getWidth();
            height = rootView.getHeight();
            clip.set(0, 0, c.getWidth(), c.getHeight());
            if (c.getClipToOutline() && c.getOutlineProvider() != null) {
                outline.setEmpty();
                c.getOutlineProvider().getOutline(c, outline);
                if (outline.getRect(outlineRect) && !outlineRect.isEmpty()) clip.set(outlineRect);
            }
            reel.set(clip);
            toWindow(c, reel);
            return reel.width() >= 32 && reel.height() >= 32 && width > 0 && height > 0;
        }

        /**
         * The reel tiled over the window from where it is, each copy flipped against the one next
         * to it, so every edge of the reel runs on into its own mirror image.
         */
        private void record(View video) {
            int nw = (int) Math.ceil(width / BACKDROP_DOWNSCALE);
            int nh = (int) Math.ceil(height / BACKDROP_DOWNSCALE);
            node.setPosition(0, 0, nw, nh);
            float r = BACKDROP_BLUR_DP * frost * density / BACKDROP_DOWNSCALE;
            if (r != blurFor) {
                blurFor = r;
                node.setRenderEffect(RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP));
            }
            float rw = reel.width();
            float rh = reel.height();
            int ix0 = (int) Math.floor(-reel.left / rw);
            int ix1 = (int) Math.floor((width - reel.left) / rw);
            int iy0 = (int) Math.floor(-reel.top / rh);
            int iy1 = (int) Math.floor((height - reel.top) / rh);
            RecordingCanvas rc = node.beginRecording(nw, nh);
            try {
                rc.scale(1f / BACKDROP_DOWNSCALE, 1f / BACKDROP_DOWNSCALE);
                rc.drawColor(Color.BLACK);
                if ((ix1 - ix0 + 1) * (iy1 - iy0 + 1) > MAX_TILES) return;
                for (int iy = iy0; iy <= iy1; iy++) {
                    for (int ix = ix0; ix <= ix1; ix++) {
                        float l = reel.left + ix * rw;
                        float t = reel.top + iy * rh;
                        int save = rc.save();
                        rc.clipRect(l, t, l + rw, t + rh);
                        rc.translate(l, t);
                        rc.scale((ix & 1) != 0 ? -1f : 1f, (iy & 1) != 0 ? -1f : 1f, rw / 2f, rh / 2f);
                        rc.translate(vx - reel.left, vy - reel.top);
                        rc.scale(vs, vs);
                        drawVideoLayers(rc, video);
                        rc.restoreToCount(save);
                    }
                }
            } finally {
                node.endRecording();
            }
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

    /**
     * The {@link SheetBackdrop} behind the status bar, above the pages, in the overlay of the first
     * container reaching the top of the screen (the pages clip below the status bar). The reel
     * itself is drawn here too where it still reaches up behind the status bar, early in its
     * shrink.
     */
    private final class SheetBand extends Drawable {
        private final int[] at = new int[2];
        private WeakReference<View> video;

        /** @param pagerTop the pages' top (the status bar's bottom), in window coordinates */
        void update(View host, View video, int pagerTop) {
            this.video = new WeakReference<>(video);
            host.getLocationInWindow(at);
            int w = host.getRootView().getWidth();
            Rect b = getBounds();
            if (b.left != -at[0] || b.top != -at[1] || b.right != w - at[0] || b.bottom != pagerTop - at[1]) {
                setBounds(-at[0], -at[1], w - at[0], pagerTop - at[1]);
            }
            invalidateSelf();
        }

        void hide() {
            video = null;
            setBounds(0, 0, 0, 0);
        }

        @Override
        public void draw(Canvas canvas) {
            View video = this.video != null ? this.video.get() : null;
            Rect b = getBounds();
            if (video == null || backdrop == null || b.isEmpty() || !canvas.isHardwareAccelerated()) return;
            int save = canvas.save();
            canvas.clipRect(b);
            // From here on, window coordinates.
            canvas.translate(b.left, b.top);
            backdrop.paint(canvas);
            canvas.clipRect(backdrop.reel);
            canvas.translate(backdrop.vx, backdrop.vy);
            canvas.scale(backdrop.vs, backdrop.vs);
            drawVideoLayers(canvas, video);
            canvas.restoreToCount(save);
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

    /**
     * The video layout's layers (player, thumbnails), each placed and zoomed by hand: drawn
     * through the layout itself, the outgoing reel's zoom went missing mid-scroll and the
     * strip blurred the black bar below the unzoomed video.
     *
     * The layers are what is recorded, not the layout: its own background is never drawn here.
     * That background is where the {@link SheetBackdrop} goes for a full height reel, and taken
     * as recorded with the layout, the backdrop looked like a loop of itself and was dropped,
     * leaving the comments over black.
     */
    static void drawVideoLayers(Canvas canvas, View video) {
        if (!(video instanceof ViewGroup)) {
            RenderLoop.recorded(video);
            video.draw(canvas);
            return;
        }
        ViewGroup layout = (ViewGroup) video;
        for (int i = 0; i < layout.getChildCount(); i++) {
            View layer = layout.getChildAt(i);
            if (layer.getVisibility() != View.VISIBLE || layer.getAlpha() == 0f) continue;
            // A player from before Blur videos was on: its surface can't be recorded (see Siblings).
            if (Siblings.holdsSurface(layer)) continue;
            RenderLoop.recorded(layer);
            int save = canvas.save();
            canvas.translate(layer.getLeft() + layer.getTranslationX(), layer.getTop() + layer.getTranslationY());
            canvas.scale(layer.getScaleX(), layer.getScaleY(), layer.getPivotX(), layer.getPivotY());
            layer.draw(canvas);
            canvas.restoreToCount(save);
        }
    }

    private static final int EASE_STOPS = 13;

    /** Black at {@code a0} above {@code start} (fractions of {@code h}), easing to {@code a1} at {@code end}. */
    private static LinearGradient eased(int h, float start, float end, int a0, int a1) {
        int[] colors = new int[EASE_STOPS + 2];
        float[] stops = new float[EASE_STOPS + 2];
        colors[0] = a0 << 24;
        stops[0] = 0f;
        for (int k = 0; k < EASE_STOPS; k++) {
            float t = k / (float) (EASE_STOPS - 1);
            stops[k + 1] = Math.max(stops[k], start + (end - start) * t);
            float s = t * t * t * (t * (t * 6f - 15f) + 10f);
            colors[k + 1] = Math.round(a0 + (a1 - a0) * s) << 24;
        }
        stops[EASE_STOPS + 1] = 1f;
        colors[EASE_STOPS + 1] = a1 << 24;
        return new LinearGradient(0, 0, 0, h, colors, stops, Shader.TileMode.CLAMP);
    }
}
