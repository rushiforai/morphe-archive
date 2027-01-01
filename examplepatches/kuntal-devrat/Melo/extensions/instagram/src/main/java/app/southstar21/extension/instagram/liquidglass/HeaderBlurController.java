package app.southstar21.extension.instagram.liquidglass;

import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewStub;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import app.southstar21.extension.shared.liquidglass.BackdropSampler;
import app.southstar21.extension.shared.liquidglass.Siblings;
import app.southstar21.extension.shared.liquidglass.SurfaceSnapshots;
import app.southstar21.extension.shared.settings.Dims;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

/**
 * The top counterpart of the blur behind the tab bar: content scrolling under the Home and
 * Explore headers is progressively blurred and faded towards the top of the screen.
 * <p>
 * Both pages lay their list out full height with the header floating over it. The header is made
 * see-through and a top {@link EdgeBlurView} is slipped in between it and the list. Instagram
 * starts its pages below the status bar; like iOS, the list and the blur are pulled up behind the
 * status bar (and a hole punch camera), so content scrolls all the way to the top edge and the
 * blur starts there. The header itself stays where it is.
 * <p>
 * The header's and the blur's sizes are measured from the live views and window insets each
 * frame, so any font size, display size, font or cutout works; only the glass circles keep a few
 * fixed sizes (their 44dp diameter, gaps and margins, as on iOS). While this patch has hidden the
 * status bar, those two top measurements stay at the last values taken with the status bar shown.
 */
final class HeaderBlurController {
    private static final long SCAN_INTERVAL_MS = 500;
    /** After a full screen page closes, look for the header every frame for this long. */
    private static final long EAGER_SCAN_MS = 600;
    /** Drop a frozen status-bar inset this long after show, if the live inset never returns. */
    private static final long STATUS_BAR_UNFREEZE_MS = 600;
    /** How far from the top of the feed the circles fade in. */
    private static final float REVEAL_RANGE_DP = 32f;
    /** How far the glass circles stay from the screen's sides. */
    private static final int EDGE_MARGIN_DP = 10;
    /** Bounded walk when looking for a header's list. */
    private static final int MAX_SCROLLER_SEARCH = 300;
    /** How long a list that's still on screen is kept before the page is searched again. */
    private static final long SCROLLER_SEARCH_MS = 500;

    private final View root;
    private final float density;
    private final int[] headerIds;
    private final int dividerId;
    private final boolean glassButtons;
    /** Whether headers copy the videos under them (see the constructor). */
    private final boolean snapshots;
    /** Containers of the feed header's icon buttons, and Explore's buttons and search field. */
    private final int[] buttonContainerIds;
    private final int[] buttonIds;
    private final int searchFieldId;
    /** The stories tray Instagram drops in under the feed's header over a scrolled feed. */
    private final int storiesTrayId;
    /** Title text, chevrons, and the wordmark (title_logo, logo_chevron, logo_chevron_view_stub). */
    private final int titleTextId, titleChevronId, titleLogoId, logoChevronId, logoChevronStubId;
    /** The stories row at the top of the feed. */
    private final int storiesRowId;
    /** Keyed by the header view; null values mark headers that can't be handled. */
    private final WeakHashMap<View, Header> headers = new WeakHashMap<>();
    private final ArrayList<View> found = new ArrayList<>();
    /** Instagram's backgrounds replaced or cleared here (header, wrapper, buttons), to put back on release. */
    private final WeakHashMap<View, Drawable> ownBackgrounds = new WeakHashMap<>();
    /** What was shifted, by list; only weakly holds its views. */
    private static final WeakHashMap<View, TopShift> shifts = new WeakHashMap<>();
    /** Lists where TopShift fought Instagram and backed off; sticky across TopShift recreation. */
    private static final WeakHashMap<View, Boolean> backedOffLists = new WeakHashMap<>();
    private final int[] location = new int[2];
    /** Page-local point reused while placing a proxied glass circle. */
    private final float[] place = new float[2];
    private final Rect visRect = new Rect();
    /** Reused while resolving the feed list and the stories row. Cleared after each search. */
    private final ArrayDeque<View> searchQueue = new ArrayDeque<>();
    private final ArrayList<View> searchHits = new ArrayList<>();
    /** Hide progress, 0 while Shrink is the choice. Set by the bar controller. */
    private FloatSupplier hideProgress = () -> 0f;
    /** True only while Hide is the scroll choice. Shrink stays false, so the title is not moved. */
    private BooleanSupplier hideActive = () -> false;
    /**
     * True while the bar patch has hidden the status bar, or for the first 600 ms of a request.
     * The top inset then keeps the last value measured with the status bar shown.
     */
    private BooleanSupplier statusBarFrozen = () -> false;
    /**
     * The hide ladder gave up and the status bar is still shown. The next read drops the hold
     * and uses the live inset, so the header is not left offset.
     */
    private BooleanSupplier statusBarFreezeAbort = () -> false;
    /** Last raw top (status bar and cutout) measured for {@link #statusBarInset} while shown. */
    private int frozenInset = -1;
    /** Last raw top measured for {@link #cameraBottom} while the status bar was shown. */
    private int frozenCamera = -1;
    /** Keep {@link #frozenInset} and {@link #frozenCamera} after show, until the live top returns. */
    private boolean statusBarHold;
    private long statusBarUnfreezeAt;
    private long lastScan;
    private long scanEveryFrameUntil;
    /** This frame changed a size, margin or padding (a stale frame would show the old layout). */
    private boolean relaidOut;

    private static final class Header {
        /** Instagram's header view, and the view it slides away while scrolling. */
        final View header;
        final View wrapper;
        final FrameLayout page;
        final EdgeBlurView blur;
        /** Copies of the videos under the header, or null where none are made (Frosted edges). */
        final SurfaceSnapshots snapshots;
        final RectF snapshotRegion = new RectF();
        /** What the blur records (see {@link ChangeWatch}): the page's top, a little past the blur. */
        final ChangeWatch watch = new ChangeWatch();
        final RectF watchRegion = new RectF();
        final Rect clip = new Rect();
        /** Instagram's hairline under the header, or null. */
        final View divider;
        WeakReference<View> scroller;
        TopShift shift;
        /** The icon buttons wearing glass circles, found again now and then. */
        final ArrayList<View> buttons = new ArrayList<>();
        final ArrayList<GlassButtonDrawable> glass = new ArrayList<>();
        final HeaderGlass group;
        /** The color behind the content, for the glass' backdrop. */
        int base;
        long stepAt;
        long buttonsFoundAt;
        /** How far the glass circles have come in: 0 at the top of the feed, 1 scrolled (see updateReveal). */
        float reveal;
        /** The last status bar inset seen while the status bar was showing. */
        int lastInset;
        /** Wordmark and chevron views found by id. A view stays until it detaches. */
        final ArrayList<Logo> logos = new ArrayList<>();
        /** Stories row that is actually on screen, or null. Set when the feed list is resolved. */
        View storiesOnScreen;
        /** When the page was last searched for its list (see {@link #scroller}). */
        long scrollerSearchedAt;
        /** Glass press springs still moving, so the button overlay has to draw again. */
        boolean glassMoving;
        /** Hide, scrolled off the top: the button rows are drawn by {@link #overlay}. */
        boolean buttonsProxied;
        HeaderButtonsOverlay overlay;
        View proxiedLeft, proxiedRight;
        /** Page-local origin of each proxied row, after this frame's spring offset. */
        float leftX, leftY, rightX, rightY;
        /** Alpha forced to 0 on a proxied row, put back by {@link #clearScrollHide}. */
        final HeldAlpha leftHold = new HeldAlpha();
        final HeldAlpha rightHold = new HeldAlpha();
        /** The header row's fill while the stories tray hangs below it (see trayColor). */
        final ColorDrawable solid = new ColorDrawable();
        /** That fill's color while the tray is down, else 0: the glass circles refract it then. */
        int trayFill;
        /** The white we give the title and its chevron. */
        final ColorStateList titleWhite = ColorStateList.valueOf(Color.WHITE);
        final PorterDuffColorFilter chevronWhite = new PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
        /** Instagram's own title colors and shadow, for the top of the feed. */
        ColorStateList titleOwn;
        float shadowRadius, shadowDx, shadowDy;
        int shadowColor;
        android.graphics.ColorFilter chevronOwn;
        /** The hairline's alpha before it was hidden (NaN: never hidden). */
        float dividerAlpha = Float.NaN;
        final BlurLpGuard blurLpGuard = new BlurLpGuard();

        Header(View header, View wrapper, FrameLayout page, EdgeBlurView blur, int dividerId, float density,
                boolean snapshot) {
            this.header = header;
            this.divider = dividerId == 0 ? null : wrapper.findViewById(dividerId);
            this.wrapper = wrapper;
            this.page = page;
            this.blur = blur;
            // Videos the blur can't record are found among the siblings below the header.
            this.snapshots = snapshot ? new SurfaceSnapshots(wrapper) : null;
            if (snapshots != null) blur.setSnapshots(snapshots);
            this.group = new HeaderGlass(density, this::drawBackdrop, glass);
        }

        /** What the glass circles refract: the page below the blur, in page coordinates. */
        void drawBackdrop(Canvas rc) {
            // With the stories tray down the header is solid, and the feed scrolled behind it
            // doesn't show: refracting the feed put a dark smear and bits of a post's photo in
            // the circles.
            if (trayFill != 0) {
                rc.drawColor(trayFill);
                return;
            }
            int index = page.indexOfChild(blur);
            for (int i = 0; i < index; i++) {
                View child = page.getChildAt(i);
                if (child.getVisibility() != View.VISIBLE || child.getAlpha() == 0f) continue;
                if (child instanceof EdgeBlurView || child instanceof HeaderButtonsOverlay) continue;
                RenderLoop.recorded(child);
                // Without its videos' own views, which would move their surfaces (see Siblings).
                Siblings.draw(rc, child, true);
            }
            // Videos are holes in the recording: copies where those work, then the base color.
            if (snapshots == null) return;
            snapshots.draw(rc);
            snapshots.drawBase(rc, base);
        }
    }

    /**
     * Moves the page's list container's top edge up by the status bar height and pads the list
     * inside it back down by the same amount, so the list reaches behind the status bar without
     * its items moving. (Instagram wraps its lists in sticky header and pull to refresh layouts,
     * which pass the padding on instead of scrolling under it, hence the two views.) Values
     * Instagram sets later become the new base.
     */
    static final class TopShift {
        private static final int MAX_CONSECUTIVE_REVERTS = 3;
        private static final long REVERT_WINDOW_MS = 1000L;

        final WeakReference<View> container, list;
        private int baseMargin, basePadding;
        private int appliedMargin = Integer.MIN_VALUE, appliedPadding = Integer.MIN_VALUE;
        private int lastInset = Integer.MIN_VALUE;
        private long lastAppliedAt;
        private long lastNonZeroAppliedAt;
        private boolean hasApplied;
        private int revertStreak;
        private int insetFlipStreak;
        private boolean backedOff;
        /** Waiting for a layout pass to scroll the list back after a padding change. */
        private boolean correcting;
        private WeakReference<View.OnLayoutChangeListener> pendingKeep;

        TopShift(View container, View list) {
            this.container = new WeakReference<>(container);
            this.list = new WeakReference<>(list);
            this.backedOff = backedOffLists.containsKey(list);
        }

        boolean isBackedOff() {
            View l = list.get();
            return backedOff || (l != null && backedOffLists.containsKey(l));
        }

        /** @return whether the layout changed */
        boolean apply(int inset) {
            View c = container.get();
            View l = list.get();
            if (c == null || l == null || !(c.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return false;
            if (backedOff || backedOffLists.containsKey(l)) {
                backedOff = true;
                return false;
            }
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) c.getLayoutParams();
            int curMargin = lp.topMargin;
            int curPadding = l.getPaddingTop();
            if (curMargin != appliedMargin) baseMargin = curMargin;
            if (curPadding != appliedPadding) basePadding = curPadding;
            int margin = baseMargin - inset;
            int padding = basePadding + inset;
            if (curPadding == padding && curMargin == margin) {
                appliedMargin = margin;
                appliedPadding = padding;
                if (inset == 0) {
                    hasApplied = false;
                    lastInset = 0;
                }
                revertStreak = 0;
                return false;
            }
            long now = SystemClock.uptimeMillis();
            boolean rapidRevert = inset != 0 && hasApplied && now - lastAppliedAt <= REVERT_WINDOW_MS;
            boolean rapidFlip = inset != 0 && !hasApplied && lastInset == 0
                    && lastNonZeroAppliedAt > 0L && now - lastNonZeroAppliedAt <= REVERT_WINDOW_MS;
            if (rapidRevert) {
                revertStreak++;
            } else {
                revertStreak = 0;
            }
            if (rapidFlip) {
                insetFlipStreak++;
            } else if (inset != 0 && (lastNonZeroAppliedAt == 0L || now - lastNonZeroAppliedAt > REVERT_WINDOW_MS)) {
                insetFlipStreak = 0;
            }
            if (revertStreak >= MAX_CONSECUTIVE_REVERTS || insetFlipStreak >= MAX_CONSECUTIVE_REVERTS) {
                return backOff(c, l, lp, curMargin, curPadding);
            }
            boolean insetChanged = inset != lastInset;
            appliedMargin = margin;
            appliedPadding = padding;
            lastInset = inset;
            lastAppliedAt = now;
            if (inset != 0) lastNonZeroAppliedAt = now;
            hasApplied = inset != 0;
            // A list keeps its items' coordinates across a padding change, which scrolls it by the
            // difference. Note how far the first item sits below the list's padding and scroll it
            // back there once the list has been laid out again. Only then: Explore's topic pills
            // move the list's container while it scrolls, and scrolling the list back each time
            // undid the swipe and pulled the page down into its refresh spinner (#163).
            int added = padding - curPadding;
            boolean keep = needsCorrection(added, insetChanged, !l.canScrollVertically(-1));
            View anchor = keep && l instanceof ViewGroup && ((ViewGroup) l).getChildCount() > 0
                    ? ((ViewGroup) l).getChildAt(0) : null;
            if (anchor != null && !correcting) keepInPlace(l, anchor, added);
            if (curPadding != padding) {
                l.setPadding(l.getPaddingLeft(), padding, l.getPaddingRight(), l.getPaddingBottom());
            }
            if (curMargin != margin) {
                lp.topMargin = margin;
                c.setLayoutParams(lp);
            }
            return true;
        }

        /**
         * Whether the list has to be scrolled after {@code added} px of padding: when the inset
         * itself changed, or for a list at its top, whose first item belongs right below the
         * padding. Further down, the items already are where the last inset put them.
         */
        static boolean needsCorrection(int added, boolean insetChanged, boolean atTop) {
            return added != 0 && (insetChanged || atTop);
        }

        /**
         * How far to scroll for a first item that drifted by {@code drift} after {@code added} px
         * of padding. The padding moves it by that much at most, the rest is the user's own swipe.
         * {@code room} is how far the list can scroll back up (-1: unknown): a list told to go
         * past its top hands the rest to the pull to refresh around it.
         */
        static int correction(int drift, int added, int room) {
            int fix = added > 0 ? Math.max(-added, Math.min(0, drift)) : Math.min(-added, Math.max(0, drift));
            return fix < 0 && room >= 0 ? Math.max(fix, -room) : fix;
        }

        private boolean backOff(View c, View l, ViewGroup.MarginLayoutParams lp, int curMargin, int curPadding) {
            clearPendingKeep(l);
            boolean rolledBack = false;
            // Only roll back the side that still holds our value; leave Instagram's alone.
            if (curMargin == appliedMargin && curMargin != baseMargin) {
                lp.topMargin = baseMargin;
                c.setLayoutParams(lp);
                rolledBack = true;
            }
            if (curPadding == appliedPadding && curPadding != basePadding) {
                l.setPadding(l.getPaddingLeft(), basePadding, l.getPaddingRight(), l.getPaddingBottom());
                rolledBack = true;
            }
            appliedMargin = Integer.MIN_VALUE;
            appliedPadding = Integer.MIN_VALUE;
            hasApplied = false;
            revertStreak = 0;
            insetFlipStreak = 0;
            backedOff = true;
            backedOffLists.put(l, Boolean.TRUE);
            return rolledBack;
        }

        private void clearPendingKeep(View list) {
            View.OnLayoutChangeListener listener = pendingKeep != null ? pendingKeep.get() : null;
            if (listener != null) {
                list.removeOnLayoutChangeListener(listener);
            }
            pendingKeep = null;
            correcting = false;
        }

        private void keepInPlace(View list, View anchor, int added) {
            clearPendingKeep(list);
            correcting = true;
            final WeakReference<View> anchorRef = new WeakReference<>(anchor);
            final int before = anchor.getTop() - list.getPaddingTop();
            View.OnLayoutChangeListener listener = new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                    v.removeOnLayoutChangeListener(this);
                    if (pendingKeep != null && pendingKeep.get() == this) pendingKeep = null;
                    // Scroll after this layout pass has finished positioning the items.
                    v.post(() -> {
                        correcting = false;
                        if (!v.isAttachedToWindow() || !(v instanceof ViewGroup)) return;
                        // The first item may be gone by then: Instagram builds a new feed list
                        // whenever a story closes, and its first item is a placeholder it swaps for
                        // the real one. Measure the item that took its place instead, or the feed
                        // comes back scrolled by the inset, a little more after each story (#73).
                        ViewGroup group = (ViewGroup) v;
                        View saved = anchorRef.get();
                        View item = saved != null && saved.getParent() == v ? saved
                                : group.getChildCount() > 0 ? group.getChildAt(0) : null;
                        if (item == null) return;
                        int drift = item.getTop() - v.getPaddingTop() - before;
                        int room;
                        if (!v.canScrollVertically(-1)) {
                            room = 0;
                        } else {
                            int offset = scrollOffsetPx(v);
                            room = offset > 0 ? offset : -1;
                        }
                        int fix = correction(drift, added, room);
                        if (fix != 0) v.scrollBy(0, fix);
                    });
                }
            };
            pendingKeep = new WeakReference<>(listener);
            list.addOnLayoutChangeListener(listener);
        }
    }

    /** The Header glass's controller of each window (by its root view), for {@link #glassPageShown}. */
    private static final java.util.WeakHashMap<View, java.lang.ref.WeakReference<HeaderBlurController>> GLASS =
            new java.util.WeakHashMap<>();

    /** The Header glass's own: Home's and Search's headers. */
    HeaderBlurController(View root, float density, boolean glassButtons) {
        this(root, density, glassButtons, new String[0], true);
        GLASS.put(root, new java.lang.ref.WeakReference<>(this));
    }

    /**
     * Whether the Header glass in {@code root}'s window shows a page with its frosted header now
     * (Frosted edges reads it when the Header glass owns the top band). False with none.
     */
    static boolean glassPageShown(View root) {
        java.lang.ref.WeakReference<HeaderBlurController> ref = GLASS.get(root);
        HeaderBlurController glass = ref == null ? null : ref.get();
        return glass != null && glass.pageShown();
    }

    /**
     * {@code moreHeaders}: ids of other headers to give the same frosted band (Activity's).
     * {@code snapshots}: whether to copy the videos under a header every frame they play; Frosted
     * edges doesn't, like its bottom band, and leaves them as holes in the blur.
     */
    HeaderBlurController(View root, float density, boolean glassButtons, String[] moreHeaders, boolean snapshots) {
        this.root = root;
        this.snapshots = snapshots;
        this.density = density;
        Resources res = root.getResources();
        headerIds = new int[2 + moreHeaders.length];
        headerIds[0] = id(res, "main_feed_action_bar");
        headerIds[1] = id(res, "explore_action_bar");
        for (int i = 0; i < moreHeaders.length; i++) headerIds[2 + i] = id(res, moreHeaders[i]);
        dividerId = id(res, "action_bar_divider");
        this.glassButtons = glassButtons;
        buttonContainerIds = new int[]{id(res, "action_bar_buttons_container_left"),
                id(res, "action_bar_buttons_container_right")};
        buttonIds = new int[]{id(res, "explore_action_bar_secondary_button_stub"),
                id(res, "explore_action_bar_right_button_stub")};
        searchFieldId = id(res, "action_bar_search_hints_text_layout");
        storiesTrayId = id(res, "overlay_stories_tray_container");
        titleTextId = id(res, "title_text");
        titleChevronId = id(res, "title_chevron");
        titleLogoId = id(res, "title_logo");
        logoChevronId = id(res, "logo_chevron");
        logoChevronStubId = id(res, "logo_chevron_view_stub");
        storiesRowId = id(res, "reels_tray_container");
    }

    /** 0 = buttons in place, 1 = slid off the top. Shrink mode supplies 0. */
    void setHideProgress(FloatSupplier progress) {
        if (progress != null) hideProgress = progress;
    }

    /** Hide is the scroll choice. The wordmark is held hidden only while this is true. */
    void setHideActive(BooleanSupplier active) {
        if (active != null) hideActive = active;
    }

    /** The bar calls this with true only while a status-bar hide is in effect or starting. */
    void setStatusBarFrozen(BooleanSupplier frozen) {
        if (frozen != null) statusBarFrozen = frozen;
    }

    /** The bar calls this with true when the hide gave up and the status bar is still shown. */
    void setStatusBarFreezeAbort(BooleanSupplier abort) {
        if (abort != null) statusBarFreezeAbort = abort;
    }

    /** Same shape as a float supplier. {@code java.util.function} has no float form. */
    @FunctionalInterface
    interface FloatSupplier {
        float getAsFloat();
    }

    private static int id(Resources res, String name) {
        return res.getIdentifier(name, "id", "com.instagram.android");
    }

    /**
     * A full screen page (a reel opened from the feed) is closing: Home or Explore comes back,
     * possibly with a new header. Find it on the first frame it shows instead of up to a scan
     * interval later, when the frosted header would pop in.
     */
    void rescanSoon() {
        scanEveryFrameUntil = SystemClock.uptimeMillis() + EAGER_SCAN_MS;
    }

    /**
     * Once a frame: picks up new headers now and then, and keeps the installed ones in shape.
     *
     * @return whether the layout changed, so the frame about to be drawn is stale
     */
    boolean onPreDraw(boolean dark) {
        return onPreDraw(dark, true);
    }

    /**
     * @param live whether the blurs must record what's under them again this frame (a relayout):
     *             otherwise only when that changed, or a copy of a video plays under one
     */
    boolean onPreDraw(boolean dark, boolean live) {
        this.live = live;
        relaidOut = false;
        long now = SystemClock.uptimeMillis();
        if (now - lastScan > SCAN_INTERVAL_MS || now < scanEveryFrameUntil) {
            lastScan = now;
            found.clear();
            collectHeaders(root);
            for (int i = 0; i < found.size(); i++) {
                View header = found.get(i);
                if (!headers.containsKey(header)) install(header);
            }
            found.clear();
        }
        Iterator<Map.Entry<View, Header>> it = headers.entrySet().iterator();
        while (it.hasNext()) {
            Header h = it.next().getValue();
            if (h == null) continue;
            if (!h.page.isAttachedToWindow()) {
                // Gone with its fragment: let it go (it holds the views). If the page comes back,
                // the next scan installs it again.
                clearScrollHide(h);
                h.page.removeView(h.blur);
                it.remove();
                continue;
            }
            enforce(h, dark);
        }
        return relaidOut;
    }

    /** Whether a page with a frosted header is on screen now. */
    boolean pageShown() {
        for (Header h : headers.values()) {
            if (h != null && h.page.isShown() && h.wrapper.getHeight() > 0 && onScreen(h.page)) return true;
        }
        return false;
    }

    /** Whether a page with a frosted header was invalidated, scrolled or moved since its last frame. */
    boolean pagesDirty() {
        for (Header h : headers.values()) {
            if (h != null && h.page.isDirty()) return true;
        }
        return false;
    }

    private void collectHeaders(View view) {
        if (view.getVisibility() == View.GONE) return;
        int viewId = view.getId();
        if (viewId != View.NO_ID) {
            for (int headerId : headerIds) {
                if (headerId != 0 && viewId == headerId) {
                    found.add(view);
                    return;
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectHeaders(group.getChildAt(i));
        }
    }

    private void install(View header) {
        // Wait until it's laid out: the wrapper is told apart by size.
        if (!(header.getParent() instanceof ViewGroup) || header.getHeight() == 0) return;
        View wrapper = header;
        ViewGroup parent = (ViewGroup) header.getParent();
        // The feed's header sits in a wrapper of its own the size of the header; Explore's is
        // right next to the grid.
        if (parent.getHeight() <= header.getHeight() * 2 && parent.getParent() instanceof FrameLayout) {
            wrapper = parent;
        }
        if (!(wrapper.getParent() instanceof FrameLayout)) {
            headers.put(header, null);
            return;
        }
        FrameLayout page = (FrameLayout) wrapper.getParent();
        for (int i = page.getChildCount() - 1; i >= 0; i--) {
            View child = page.getChildAt(i);
            if (child instanceof EdgeBlurView && ((EdgeBlurView) child).isAtTop()) page.removeView(child);
        }
        EdgeBlurView blur = new EdgeBlurView(header.getContext(), density, true);
        page.addView(blur, page.indexOfChild(wrapper), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1, Gravity.TOP));
        relaidOut = true;
        headers.put(header, new Header(header, wrapper, page, blur, dividerId, density, snapshots));
    }

    private void enforce(Header h, boolean dark) {
        View wrapper = h.wrapper;
        // Instagram may move the header to another page or drop it: undo nothing, just hide.
        if (wrapper.getParent() != h.page || h.blur.getParent() != h.page || !h.page.isAttachedToWindow()) {
            if (h.blur.getVisibility() != View.GONE) h.blur.setVisibility(View.GONE);
            clearScrollHide(h);
            // The buttons' circles draw a recording of this page. Moved to another page, or
            // deeper into this one, they could end up drawing themselves: give them back. (Not
            // for a page that is only off screen: nothing of it draws.)
            if (wrapper.getParent() != h.page || h.blur.getParent() != h.page) releaseButtons(h);
            return;
        }
        // Keep the blur right under the header if Instagram reorders the page.
        if (h.page.indexOfChild(h.blur) > h.page.indexOfChild(wrapper)) {
            h.page.removeView(h.blur);
            h.page.addView(h.blur, h.page.indexOfChild(wrapper));
        }

        // Instagram paints the header white/black; keep it see-through so the blur shows. Not
        // while its stories tray hangs below the header, though: the tray is a solid panel, and
        // a see-through header above it showed the feed scrolled behind it as a smeared band.
        int tray = trayColor(h, dark);
        h.trayFill = tray;
        clearBackground(wrapper);
        if (tray != 0) {
            h.solid.setColor(tray);
            if (h.header.getBackground() != h.solid) replaceBackground(h.header, h.solid);
        } else if (h.header != wrapper) {
            clearBackground(h.header);
        }

        // Instagram shows a hairline under the header once content scrolls under it. iOS has none.
        if (h.divider != null && h.divider.getAlpha() != 0f) {
            h.dividerAlpha = h.divider.getAlpha();
            h.divider.setAlpha(0f);
        }
        if (glassButtons) enforceButtons(h, dark);

        int inset = statusBarInset(h.page);
        // A story (or any full screen view) hides the status bar for a while: keep the list's shift
        // as it was, or the feed's padding goes to 0 and back and the feed comes back scrolled.
        // Below a camera cutout the inset only drops to the cutout's height, not to 0: keep it then too.
        if (h.lastInset > 0 && inset != h.lastInset && statusBarHidden()) inset = h.lastInset;
        else h.lastInset = inset;
        View scroller = scroller(h);
        enforceTitle(h, scroller, tray != 0);
        if (h.shift != null && h.shift.apply(inset)) relaidOut = true;
        if (scroller != null && inset > 0 && (h.shift == null || !h.shift.isBackedOff())) {
            // The list's padding now covers the status bar: let content show there.
            if (scroller instanceof ViewGroup && ((ViewGroup) scroller).getClipToPadding()) {
                ((ViewGroup) scroller).setClipToPadding(false);
            }
            unclipAbove(scroller, h.page);
        }

        // The blur covers the status bar and the camera cutout, and fades out just below them.
        // The header row sits over the content itself (its buttons have their glass circles).
        // Its tail follows the Glass studio's Reach, so read that before sizing it.
        h.blur.syncLook();
        // Edge only covers the status bar and eases out over 16dp. Thin top edge is 16dp from
        // the physical edge, so the status bar stays uncovered. The bottom lip is elsewhere.
        int cover = inset + cameraBottom(h.page);
        int height = h.blur.thinTop() && tray == 0 ? h.blur.edgeBandPx()
                : cover + (h.blur.edgeOnly() && tray == 0 ? h.blur.edgeBandPx() : h.blur.extraTop);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) h.blur.getLayoutParams();
        int wantHeight = wrapper.getHeight() > 0 ? height : lp.height;
        if (h.blurLpGuard.shouldApply(lp.height, lp.topMargin, wantHeight, -inset,
                wrapper.getHeight() > 0, SystemClock.uptimeMillis())) {
            if (wrapper.getHeight() > 0) lp.height = height;
            lp.topMargin = -inset;
            lp.gravity = Gravity.TOP;
            h.blur.setLayoutParams(lp);
            relaidOut = true;
        }

        h.blur.setExtent(-1);
        if (h.blur.getTranslationY() != 0f) h.blur.setTranslationY(0f);
        // After the scroller is known, so "at the top" is this frame's reveal.
        // The top blur above stays where it is.
        updateReveal(h, SystemClock.uptimeMillis());
        applyScrollHide(h);
        clipHeader(h, inset);

        // Like iOS, there's no edge effect at the top of the list: nothing is under the header
        // yet, and the tail would soften the stories. It comes in over the first stretch of
        // scrolling, following the finger.
        float strength = tray != 0 ? 1f : scrolledFraction(scroller,
                h.blur.edgeOnly() ? h.blur.edgeBandPx() : h.blur.extraTop);
        if (h.blur.getAlpha() != strength) h.blur.setAlpha(strength);

        boolean shown = h.page.isShown() && wrapper.getHeight() > 0 && onScreen(h.page) && strength > 0f;
        int visibility = shown ? View.VISIBLE : View.GONE;
        if (h.blur.getVisibility() != visibility) h.blur.setVisibility(visibility);
        if (!shown) return;
        h.blur.setDark(dark);
        h.blur.setSolid(tray);
        if (tray != 0) return;
        h.blur.setBackgroundColorBehind(colorBehind(h.page, dark));
        if (h.snapshots == null) {
            if (live) h.blur.invalidate();
            return;
        }
        h.snapshotRegion.set(0, -inset, h.page.getWidth(), -inset + height);
        // Only what was redrawn under the blur counts: a video tile playing further down the page
        // redraws the window on every one of its frames.
        h.watchRegion.set(0, -inset, h.page.getWidth(), -inset + height + EdgeBlurView.topPad(density));
        boolean changed = h.watch.changed(h.page, 0, h.page.indexOfChild(h.blur), h.watchRegion, null) || live;
        if (!changed && !h.snapshots.copying(h.snapshotRegion)) return;
        h.snapshots.update(h.snapshotRegion);
        h.blur.invalidate();
    }

    /** See {@link #onPreDraw(boolean, boolean)}. */
    private boolean live = true;

    /**
     * iOS 26 puts each header icon on a glass circle. Instagram may swap a button's background
     * (its ripple) or rebuild the buttons, so they're checked every frame and looked up again now
     * and then.
     */
    private void enforceButtons(Header h, boolean dark) {
        long now = SystemClock.uptimeMillis();
        if (now - h.buttonsFoundAt > SCAN_INTERVAL_MS) {
            h.buttonsFoundAt = now;
            findButtons(h);
        }
        if (h.buttons.isEmpty()) {
            h.glassMoving = false;
            return;
        }
        float diameter = buttonDiameter(h);
        // Instagram's buttons run to the screen edges; iOS keeps its circles clear of them. Move
        // each side's buttons in together, so their spacing stays as it was.
        float margin = EDGE_MARGIN_DP * density;
        // Measured on the page, not the window: while the page slides off (the swipe to the
        // camera) its buttons must go along instead of being pulled back to the screen edges.
        int width = h.page.getWidth();
        h.page.getLocationInWindow(location);
        float pageLeft = location[0];
        float leftEdge = Float.MAX_VALUE, rightEdge = -Float.MAX_VALUE;
        for (View button : h.buttons) {
            float c = restingCenterX(button) - pageLeft;
            if (c < width / 2f) leftEdge = Math.min(leftEdge, c - diameter / 2f);
            else rightEdge = Math.max(rightEdge, c + diameter / 2f);
        }
        float leftShift = leftEdge == Float.MAX_VALUE ? 0 : Math.max(0, margin - leftEdge);
        float rightShift = rightEdge == -Float.MAX_VALUE ? 0 : Math.min(0, width - margin - rightEdge);
        for (View button : h.buttons) {
            float shift = restingCenterX(button) - pageLeft < width / 2f ? leftShift : rightShift;
            // Within a pixel is where it is: the window position the shift is measured from is in
            // whole pixels, so the shift came out half a pixel apart every other frame, and
            // following it moved the button (and redrew the window) on every frame.
            if (Math.abs(button.getTranslationX() - shift) >= 1f) button.setTranslationX(shift);
        }
        float reveal = updateReveal(h, now);
        // Before setPlacement, so a proxied circle samples where the overlay draws it.
        applyScrollHide(h);
        boolean live = reveal > 0.01f;
        if (live) {
            // Nothing is recorded for the glass while it is hidden.
            int bg = colorBehind(h.page, dark);
            h.base = Color.alpha(bg) == 0xFF ? bg : dark ? Color.BLACK : Color.WHITE;
            h.group.beginFrame(h.page.getWidth(),
                    Math.min(h.page.getHeight(), h.wrapper.getTop() + h.wrapper.getHeight() + Dims.dp(density, 24)));
        }
        long nanos = System.nanoTime();
        float dt = h.stepAt == 0 ? 0f : Math.min(1f / 30f, (nanos - h.stepAt) / 1e9f);
        boolean moving = false;
        for (int i = 0; i < h.buttons.size(); i++) {
            View button = h.buttons.get(i);
            GlassButtonDrawable glass = h.glass.get(i);
            glass.setDark(dark);
            glass.setReveal(reveal);
            glass.setDiameter(diameter);
            if (button.getBackground() != glass) replaceBackground(button, glass);
            // Where the circle's center is on the page, for the shared backdrop and bridging.
            // A proxied button is drawn in the overlay, so the walk through Instagram's
            // translated ancestors would sample the backdrop at the hidden row, not the circle.
            float px;
            float py;
            if (proxiedPlacement(h, button, place)) {
                px = place[0];
                py = place[1];
            } else if (h.buttonsProxied && glass.placed) {
                // The ancestor walk samples the hidden row. Keep the last overlay placement
                // so the circle stays on the icon.
                px = glass.pageX;
                py = glass.pageY;
            } else {
                px = button.getWidth() / 2f;
                py = button.getHeight() / 2f;
                for (View v = button; v != h.page; ) {
                    px += v.getLeft() + v.getTranslationX();
                    py += v.getTop() + v.getTranslationY();
                    ViewParent parent = v.getParent();
                    if (!(parent instanceof View)) break;
                    v = (View) parent;
                }
            }
            glass.setPlacement(px, py);
            // A press swells the circle and, with it, the icon: the button view is scaled.
            moving |= glass.step(dt);
            float scale = glass.scaleValue();
            if (scale != glass.appliedScale) {
                glass.appliedScale = scale;
                button.setScaleX(scale);
                button.setScaleY(scale);
            }
            // The circle can be larger than the button (Explore's are small) and is nudged in
            // from the edge: nothing between the button and the header may clip it. The header
            // itself stays clipped to its bounds (clipHeader).
            for (ViewParent p = button.getParent(); p instanceof ViewGroup; p = p.getParent()) {
                ViewGroup g = (ViewGroup) p;
                if (g.getClipChildren()) g.setClipChildren(false);
                if (g.getClipToPadding()) g.setClipToPadding(false);
                if (g == h.wrapper) break;
            }
        }
        h.stepAt = moving ? nanos : 0;
        h.glassMoving = moving;
        if (moving) {
            for (View button : h.buttons) button.postInvalidateOnAnimation();
            if (h.overlay != null) h.overlay.invalidate();
        }
    }

    /**
     * The circles show whenever the feed is scrolled away from its top, and fade out only as it
     * comes back to the very top, following the finger over the last {@link #REVEAL_RANGE_DP}.
     * At the top the icons blend into the header.
     */
    private float updateReveal(Header h, long now) {
        View list = h.scroller != null ? h.scroller.get() : null;
        // A list miss used to force reveal to 0, drop the proxy, and leave bare icons until
        // the next successful pick. Keep the last reveal; a real top still reports 0.
        if (list == null) return h.reveal;
        h.reveal = scrolledFraction(list, Dims.dp(density, REVEAL_RANGE_DP));
        return h.reveal;
    }

    private void findButtons(Header h) {
        ArrayList<View> now = new ArrayList<>();
        for (int containerId : buttonContainerIds) {
            View container = containerId == 0 ? null : h.wrapper.findViewById(containerId);
            if (!(container instanceof ViewGroup)) continue;
            ViewGroup group = (ViewGroup) container;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child.getVisibility() == View.VISIBLE && child.getWidth() > 0) now.add(child);
            }
        }
        for (int buttonId : buttonIds) {
            View button = buttonId == 0 ? null : h.wrapper.findViewById(buttonId);
            if (button != null && button.getVisibility() == View.VISIBLE && button.getWidth() > 0) now.add(button);
        }
        if (now.equals(h.buttons)) return;
        // Keep the circles of buttons still there, give new ones their own. Buttons gone from
        // the header get back what they had.
        ArrayList<GlassButtonDrawable> glass = new ArrayList<>();
        for (View button : now) {
            int old = h.buttons.indexOf(button);
            glass.add(old >= 0 ? h.glass.get(old) : new GlassButtonDrawable(density, h.group));
        }
        for (int i = 0; i < h.buttons.size(); i++) {
            if (!now.contains(h.buttons.get(i))) releaseButton(h.buttons.get(i), h.glass.get(i));
        }
        h.buttons.clear();
        h.buttons.addAll(now);
        h.glass.clear();
        h.glass.addAll(glass);
    }

    /** Gives every button of {@code h} back what it had; found again if the header comes back. */
    private void releaseButtons(Header h) {
        if (h.buttons.isEmpty()) return;
        for (int i = 0; i < h.buttons.size(); i++) releaseButton(h.buttons.get(i), h.glass.get(i));
        h.buttons.clear();
        h.glass.clear();
        h.buttonsFoundAt = 0;
    }

    /** Gives a button back its own background, place and size. */
    private void releaseButton(View button, GlassButtonDrawable glass) {
        glass.released(button);
        if (button.getBackground() == glass) putBackBackground(button);
        if (button.getTranslationX() != 0f) button.setTranslationX(0f);
        if (glass.appliedScale != 1f) {
            glass.appliedScale = 1f;
            button.setScaleX(1f);
            button.setScaleY(1f);
        }
    }

    /**
     * 44dp like iOS, or the height of Explore's search field so the row lines up. Never so large
     * that neighbouring circles touch or a circle leaves the header.
     */
    private float buttonDiameter(Header h) {
        float d = 44 * density;
        View field = searchFieldId == 0 ? null : h.wrapper.findViewById(searchFieldId);
        if (field != null && field.getVisibility() == View.VISIBLE && field.getHeight() > 0) d = field.getHeight();
        d = Math.min(d, h.wrapper.getHeight() - 4 * density);
        for (int i = 0; i + 1 < h.buttons.size(); i++) {
            float a = centerX(h.buttons.get(i));
            for (int j = i + 1; j < h.buttons.size(); j++) {
                float gap = Math.abs(centerX(h.buttons.get(j)) - a);
                if (gap > 0) d = Math.min(d, gap - 6 * density);
            }
        }
        return Math.max(0, d);
    }

    private float centerX(View v) {
        v.getLocationInWindow(location);
        return location[0] + v.getWidth() / 2f;
    }

    /** Where the button's center would be without our nudge. */
    private float restingCenterX(View v) {
        return centerX(v) - v.getTranslationX();
    }

    private static java.lang.reflect.Method scrollOffsetMethod;
    private static boolean scrollOffsetLookedUp;

    /**
     * How far the list is scrolled from its top, in px. 0 at the top.
     * -1 when the list is scrolled but the offset cannot be read. {@link #scrolledFraction}
     * treats that as fully scrolled.
     */
    private static int scrollOffsetPx(View list) {
        if (list == null || !list.canScrollVertically(-1)) return 0;
        return rawScrollOffset(list);
    }

    /**
     * {@code computeVerticalScrollOffset}, or -1 when it cannot be read. A computed 0 is
     * returned as 0. A caller that already knows the list can scroll up must not treat that
     * 0 as the top of the feed.
     */
    private static int rawScrollOffset(View list) {
        if (list == null) return -1;
        if (!scrollOffsetLookedUp) {
            scrollOffsetLookedUp = true;
            try {
                // Protected on View, public on RecyclerView; the call reaches the list's own.
                scrollOffsetMethod = View.class.getDeclaredMethod("computeVerticalScrollOffset");
                scrollOffsetMethod.setAccessible(true);
            } catch (Throwable t) {
                scrollOffsetMethod = null;
            }
        }
        if (scrollOffsetMethod == null) return -1;
        try {
            int offset = (Integer) scrollOffsetMethod.invoke(list);
            return Math.max(0, offset);
        } catch (Throwable t) {
            return -1;
        }
    }

    /** How far the list is scrolled from its top, over {@code range} px, from 0 to 1. */
    private static float scrolledFraction(View list, int range) {
        if (list == null) return 1f;
        if (!list.canScrollVertically(-1)) return 0f;
        if (range <= 0) return 1f;
        int offset = scrollOffsetPx(list);
        if (offset < 0) return 1f;
        return Math.max(0f, Math.min(1f, offset / (float) range));
    }

    /**
     * The list scrolling under the header, among lists that are attached and actually on
     * screen. A list that is only still attached (a previous feed, or another pager page) is not
     * used. Searching the page walks up to {@link #MAX_SCROLLER_SEARCH} views, so it isn't done
     * on every frame: the last list is kept while it's still on screen under the header, and the
     * page is searched again when it isn't, or every {@link #SCROLLER_SEARCH_MS} to pick up a
     * list that came in on top of it.
     */
    private View scroller(Header h) {
        View prev = h.scroller != null ? h.scroller.get() : null;
        long now = SystemClock.uptimeMillis();
        View next;
        if (prev != null && now - h.scrollerSearchedAt < SCROLLER_SEARCH_MS && prev.isAttachedToWindow()
                && isInside(prev, h.page) && visibleOverlap(h, prev) > 0) {
            next = prev;
            h.storiesOnScreen = storiesRowIn(h, prev);
        } else {
            next = pickScroller(h);
            h.scrollerSearchedAt = now;
        }
        if (next == prev) return next;
        if (h.shift != null && h.shift.apply(0)) relaidOut = true;
        h.scroller = next != null ? new WeakReference<>(next) : null;
        h.shift = null;
        if (next != null) {
            // Kept per list, so a page installed again doesn't take our own shift for Instagram's.
            View container = childOfPage(next, h.page);
            TopShift shift = shifts.get(next);
            if (shift == null || shift.container.get() != container) {
                if (shift != null && shift.apply(0)) relaidOut = true;
                shift = new TopShift(container, next);
                shifts.put(next, shift);
            }
            h.shift = shift;
        }
        return next;
    }

    private static boolean isInside(View view, ViewGroup ancestor) {
        for (ViewParent p = view.getParent(); p != null; p = p.getParent()) {
            if (p == ancestor) return true;
        }
        return false;
    }

    /** The page's child holding {@code view}: the one laid out by the page, which takes margins. */
    private static View childOfPage(View view, ViewGroup page) {
        View v = view;
        while (v.getParent() != page && v.getParent() instanceof View) v = (View) v.getParent();
        return v;
    }

    /**
     * The vertically scrolling list in the header's page that overlaps the window below the
     * header the most. Wrappers such as the sticky header layout are skipped in favor of the
     * innermost list. A list that holds the on-screen stories row wins.
     */
    private View pickScroller(Header h) {
        h.storiesOnScreen = null;
        searchHits.clear();
        searchQueue.clear();
        try {
            for (int i = 0; i < h.page.getChildCount(); i++) {
                View child = h.page.getChildAt(i);
                if (child != h.wrapper && child != h.blur) searchQueue.add(child);
            }
            int visited = 0;
            while (!searchQueue.isEmpty() && visited++ < MAX_SCROLLER_SEARCH) {
                View v = searchQueue.poll();
                if (v.getVisibility() != View.VISIBLE) continue;
                if (v instanceof ViewGroup && isVerticalList(v)) {
                    View inner = innermostList(v);
                    if (!searchHits.contains(inner)) searchHits.add(inner);
                    continue;
                }
                if (v instanceof ViewGroup) {
                    ViewGroup g = (ViewGroup) v;
                    for (int i = 0; i < g.getChildCount(); i++) searchQueue.add(g.getChildAt(i));
                }
            }
            View best = null;
            int bestArea = -1;
            View rowList = null;
            View bestRow = null;
            int bestRowArea = 0;
            for (int i = 0; i < searchHits.size(); i++) {
                View c = searchHits.get(i);
                int area = visibleOverlap(h, c);
                if (area > 0 && (best == null || area > bestArea
                        || (area == bestArea && pageOrder(h, c) > pageOrder(h, best)))) {
                    best = c;
                    bestArea = area;
                }
                if (storiesRowId == 0) continue;
                View row = c.findViewById(storiesRowId);
                int rowArea = visibleOverlap(h, row);
                if (rowArea > bestRowArea) {
                    bestRow = row;
                    bestRowArea = rowArea;
                    rowList = c;
                }
            }
            if (bestRow == null && storiesRowId != 0) {
                View row = h.wrapper.findViewById(storiesRowId);
                if (visibleOverlap(h, row) > 0) bestRow = row;
            }
            // The list that holds the on-screen stories row is the feed the user is looking at.
            // Otherwise keep the previous list when it is still nearly as visible, so two
            // full-screen lists do not swap the top inset every frame.
            View prev = h.scroller != null ? h.scroller.get() : null;
            if (rowList != null && visibleOverlap(h, rowList) > 0) best = rowList;
            else if (prev != null && best != null && prev != best) {
                int prevArea = visibleOverlap(h, prev);
                if (prevArea > 0 && bestArea > 0 && prevArea * 10 >= bestArea * 8) best = prev;
            }
            h.storiesOnScreen = bestRow;
            return best;
        } finally {
            searchHits.clear();
            searchQueue.clear();
        }
    }

    /**
     * The stories row on screen in {@code list}, or in the header itself, or null. The row is the
     * feed's first item, so only the first few items are looked in.
     */
    private View storiesRowIn(Header h, View list) {
        if (storiesRowId == 0) return null;
        if (list instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) list;
            for (int i = 0; i < Math.min(3, g.getChildCount()); i++) {
                View row = g.getChildAt(i).findViewById(storiesRowId);
                if (visibleOverlap(h, row) > 0) return row;
            }
        }
        View row = h.wrapper.findViewById(storiesRowId);
        return visibleOverlap(h, row) > 0 ? row : null;
    }

    private static View innermostList(View found) {
        for (int depth = 0; depth < 8 && found instanceof ViewGroup; depth++) {
            View inner = innerList((ViewGroup) found);
            if (inner == null) break;
            found = inner;
        }
        return found;
    }

    /** Higher means drawn later by the page, so it is the list on top when areas tie. */
    private static int pageOrder(Header h, View v) {
        if (v == null) return -1;
        return h.page.indexOfChild(childOfPage(v, h.page));
    }

    /** A list filling {@code group}, possibly inside wrappers that fill it too (pull to refresh). */
    private static View innerList(ViewGroup group) {
        return innerList(group, group.getHeight(), 0);
    }

    private static View innerList(ViewGroup group, int height, int depth) {
        if (depth > 4) return null;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE || !(child instanceof ViewGroup)) continue;
            // Only a child about as tall as the list: a list's items aren't the list.
            if (child.getHeight() < height * 3 / 4) continue;
            if (isVerticalList(child)) return child;
            View inner = innerList((ViewGroup) child, height, depth + 1);
            if (inner != null) return inner;
        }
        return null;
    }

    private static boolean isVerticalList(View v) {
        // A list that can't scroll yet (still loading) is still the list.
        String name = v.getClass().getName();
        return v.canScrollVertically(1) || v.canScrollVertically(-1)
                || name.endsWith("RecyclerView") || name.endsWith("ListView");
    }

    /**
     * Where the status bar and camera cutout end, measured from the page's top (0 or less when
     * the page starts below them).
     */
    private int cameraBottom(View page) {
        WindowInsets insets = root.getRootWindowInsets();
        if (insets == null) return 0;
        int top;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            top = insets.getInsets(WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout()).top;
        } else {
            top = insets.getSystemWindowInsetTop();
        }
        top = freezeTop(top, true);
        page.getLocationInWindow(location);
        return Math.max(0, top - Math.round(location[1] - page.getTranslationY()));
    }

    /** Whether something (a story, a full screen video) has hidden the status bar. */
    private boolean statusBarHidden() {
        WindowInsets insets = root.getRootWindowInsets();
        return insets != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                && !insets.isVisible(WindowInsets.Type.statusBars());
    }

    /**
     * How far below the top of the window the page starts because of the status bar (or a
     * camera cutout), or 0 when the page starts elsewhere or the window already stops there.
     */
    private int statusBarInset(View page) {
        WindowInsets insets = root.getRootWindowInsets();
        if (insets == null) return 0;
        int top;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            top = insets.getInsets(WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout()).top;
        } else {
            top = insets.getSystemWindowInsetTop();
        }
        top = freezeTop(top, false);
        if (top <= 0) return 0;
        page.getLocationInWindow(location);
        // Ignore the page's own slide (pager animations) when measuring where it sits.
        int y = Math.round(location[1] - page.getTranslationY());
        return y > 0 && y <= top + Dims.dp(density, 4) ? y : 0;
    }

    /**
     * The raw top inset to feed {@link #statusBarInset} or {@link #cameraBottom}. While the
     * status bar is hidden by the bar patch, and until that inset is back after show, this
     * returns the last top measured with the status bar shown. The live value is recorded
     * whenever the status bar is not hidden. After show, the freeze ends when the live top is
     * back at that value, or after {@link #STATUS_BAR_UNFREEZE_MS}.
     *
     * @param camera true for {@link #cameraBottom}, false for {@link #statusBarInset}
     */
    private int freezeTop(int live, boolean camera) {
        if (statusBarFreezeAbort.getAsBoolean()) {
            statusBarHold = false;
            statusBarUnfreezeAt = 0;
            if (camera) frozenCamera = live;
            else frozenInset = live;
            return live;
        }
        if (statusBarFrozen.getAsBoolean()) {
            statusBarHold = true;
            statusBarUnfreezeAt = 0;
            int kept = camera ? frozenCamera : frozenInset;
            if (kept < 0) kept = camera ? frozenInset : frozenCamera;
            if (kept < 0) kept = live;
            if (camera) frozenCamera = kept;
            else frozenInset = kept;
            return kept;
        }
        if (statusBarHold) {
            long now = SystemClock.uptimeMillis();
            if (statusBarUnfreezeAt == 0) statusBarUnfreezeAt = now + STATUS_BAR_UNFREEZE_MS;
            int mark = frozenInset >= 0 ? frozenInset : frozenCamera;
            if (frozenCamera > mark) mark = frozenCamera;
            if (mark < 0 || live >= mark || now >= statusBarUnfreezeAt) {
                statusBarHold = false;
                statusBarUnfreezeAt = 0;
            } else {
                int kept = camera ? frozenCamera : frozenInset;
                return kept >= 0 ? kept : live;
            }
        }
        if (camera) frozenCamera = live;
        else frozenInset = live;
        return live;
    }

    /**
     * Hide, once the wordmark is held off: {@link HeaderButtonsOverlay} draws the button
     * rows on the page and slides them with the bar. At the top, and in Shrink, Instagram
     * keeps the header. Giving the rows back waits until that overlay position is the
     * native row's on-screen position, then restores alpha in the same pass.
     */
    private void applyScrollHide(Header h) {
        boolean hide = hideActive.getAsBoolean();
        float progress = hideProgress.getAsFloat();
        if (progress < 0f) progress = 0f;
        else if (progress > 1f) progress = 1f;
        // Shrink supplies 0. At the top of the feed the buttons stay put even if the spring has not.
        if (!hide || h.reveal == 0f) progress = 0f;

        // Same pass as the buttons, every frame. Shrink and Hide-off restore the wordmark.
        holdLogos(h, hide);

        boolean pageOk = h.page.isShown() && onScreen(h.page);
        boolean wantProxy = hide && h.reveal > 0f && pageOk && !logoHeldVisible(h);

        View left = buttonContainer(h, 0);
        View right = buttonContainer(h, 1);
        float leftX = restingPage(left, h.page, false);
        float leftY = restingPage(left, h.page, true);
        float rightX = restingPage(right, h.page, false);
        float rightY = restingPage(right, h.page, true);
        boolean leftOk = rowReady(left) && !Float.isNaN(leftX) && !Float.isNaN(leftY);
        boolean rightOk = rowReady(right) && !Float.isNaN(rightX) && !Float.isNaN(rightY);

        if (!wantProxy) {
            // Instagram's header may still be translated or faded. Keep the one proxy copy
            // until it sits on the native row, then hand back in this same pass.
            if (hide && pageOk && h.buttonsProxied && (leftOk || rightOk)
                    && !rowsSettled(left, leftOk, leftX, leftY, right, rightOk, rightX, rightY, h.page)) {
                drawAtNative(h, left, leftOk, right, rightOk);
                return;
            }
            releaseButtonProxy(h, true);
            return;
        }

        if (!leftOk && !rightOk) {
            releaseButtonProxy(h, false);
            return;
        }

        ensureButtonOverlay(h);
        if (h.overlay == null || h.overlay.getWidth() <= 0 || h.overlay.getHeight() <= 0) {
            // No measured surface: native rows keep their own circles. Never leave alpha at 0
            // with nothing drawing the glass.
            releaseButtonProxy(h, false);
            return;
        }

        if (leftOk) leftY -= travelAboveWindow(h.page, left, leftY) * progress;
        if (rightOk) rightY -= travelAboveWindow(h.page, right, rightY) * progress;
        publishProxy(h, left, leftOk, leftX, leftY, right, rightOk, rightX, rightY, progress, 1f);
    }

    /** Proxy rows at Instagram's current on-screen position, faded with their ancestors. */
    private void drawAtNative(Header h, View left, boolean leftOk, View right, boolean rightOk) {
        ensureButtonOverlay(h);
        if (h.overlay == null || h.overlay.getWidth() <= 0 || h.overlay.getHeight() <= 0) {
            releaseButtonProxy(h, false);
            return;
        }
        float leftX = 0f, leftY = 0f, rightX = 0f, rightY = 0f;
        if (leftOk) {
            leftX = pagePoint(left, h.page, false, true);
            leftY = pagePoint(left, h.page, true, true);
            leftOk = !Float.isNaN(leftX) && !Float.isNaN(leftY);
        }
        if (rightOk) {
            rightX = pagePoint(right, h.page, false, true);
            rightY = pagePoint(right, h.page, true, true);
            rightOk = !Float.isNaN(rightX) && !Float.isNaN(rightY);
        }
        if (!leftOk && !rightOk) {
            releaseButtonProxy(h, false);
            return;
        }
        View sample = leftOk ? left : right;
        publishProxy(h, left, leftOk, leftX, leftY, right, rightOk, rightX, rightY, 0f,
                ancestorAlpha(sample, h.page));
    }

    private void publishProxy(Header h, View left, boolean leftOk, float leftX, float leftY,
            View right, boolean rightOk, float rightX, float rightY, float progress, float fade) {
        h.buttonsProxied = true;
        h.proxiedLeft = leftOk ? left : null;
        h.proxiedRight = rightOk ? right : null;
        h.leftX = leftOk ? leftX : 0f;
        h.leftY = leftOk ? leftY : 0f;
        h.rightX = rightOk ? rightX : 0f;
        h.rightY = rightOk ? rightY : 0f;
        if (leftOk) h.leftHold.zero(left);
        else h.leftHold.release();
        if (rightOk) h.rightHold.zero(right);
        else h.rightHold.release();
        if (fade < 0f) fade = 0f;
        else if (fade > 1f) fade = 1f;
        if (h.overlay.getAlpha() != fade) h.overlay.setAlpha(fade);
        if (progress > 0f || leftY < 0f || rightY < 0f) unclipOverlay(h.overlay);
        h.overlay.setRows(h.proxiedLeft, h.leftX, h.leftY, h.proxiedRight, h.rightX, h.rightY, progress);
        if (live || h.glassMoving) h.overlay.invalidate();
    }

    /** True when each live row's translated page position matches its layout origin. */
    private static boolean rowsSettled(View left, boolean leftOk, float leftX, float leftY,
            View right, boolean rightOk, float rightX, float rightY, View page) {
        View sample = leftOk ? left : right;
        if (ancestorAlpha(sample, page) < 0.98f) return false;
        if (leftOk && !near(pagePoint(left, page, false, true), leftX)) return false;
        if (leftOk && !near(pagePoint(left, page, true, true), leftY)) return false;
        if (rightOk && !near(pagePoint(right, page, false, true), rightX)) return false;
        if (rightOk && !near(pagePoint(right, page, true, true), rightY)) return false;
        return true;
    }

    private static boolean near(float got, float want) {
        return !Float.isNaN(got) && Math.abs(got - want) <= 1f;
    }

    /** Product of alphas from {@code row}'s parent through {@code page}. The row itself is excluded. */
    private static float ancestorAlpha(View row, View page) {
        float a = 1f;
        if (row == null) return a;
        ViewParent parent = row.getParent();
        int guard = 0;
        while (parent instanceof View && guard++ < 32) {
            View v = (View) parent;
            a *= v.getAlpha();
            if (v == page) break;
            parent = v.getParent();
        }
        return a;
    }

    /** A button row in the header, or null. Index 0 is the left container, 1 the right. */
    private View buttonContainer(Header h, int index) {
        if (index < 0 || index >= buttonContainerIds.length) return null;
        int id = buttonContainerIds[index];
        if (id == 0) return null;
        return h.wrapper.findViewById(id);
    }

    /**
     * Hide: wordmark and chevrons stay visible only at the top of the feed while the stories
     * row is on screen. Every other pass sets alpha to 0. Shrink and Hide-off restore it.
     * Scroll offset is not part of this decision.
     */
    private void holdLogos(Header h, boolean hide) {
        try {
            ensureLogos(h, hide);
            if (!hide) {
                releaseLogos(h);
                return;
            }
            int slop = Dims.dp(density, 8f);
            int headerBottom = headerBottomPx(h);
            View row = h.storiesOnScreen;
            View overlay = visibleOverlay(h);
            boolean rowAtRest = false;
            if (row != null) {
                row.getLocationInWindow(location);
                rowAtRest = Math.abs(location[1] - headerBottom) <= slop;
            }
            View list = h.scroller != null ? h.scroller.get() : null;
            boolean listAtTop = list != null && list.isShown() && !list.canScrollVertically(-1);
            boolean trayOnScreen = row != null || overlay != null;
            boolean show = (row != null && rowAtRest) || (listAtTop && trayOnScreen);
            for (int i = 0; i < h.logos.size(); i++) applyLogo(h.logos.get(i), show);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Adds wordmark and chevron views by id, every pass. Does not drop a view that is still
     * attached, and does not drop one for height 0 or a non-visible flag. The stub is resolved
     * only while Hide is on, so Shrink does not inflate it.
     */
    private void ensureLogos(Header h, boolean hide) {
        for (int i = h.logos.size() - 1; i >= 0; i--) {
            Logo logo = h.logos.get(i);
            if (logo.view.isAttachedToWindow()) continue;
            releaseOne(logo);
            h.logos.remove(i);
        }
        addLogoId(h, titleLogoId);
        addLogoId(h, logoChevronId);
        addLogoId(h, titleChevronId);
        addLogoId(h, titleTextId);
        if (hide) addLogoId(h, logoChevronStubId);
    }

    private void addLogoId(Header h, int id) {
        if (id == 0) return;
        View v = h.wrapper.findViewById(id);
        if (v instanceof ViewStub) v = viewFromStub(h, (ViewStub) v);
        if (v == null || v instanceof ViewStub || !v.isAttachedToWindow()) return;
        if (v == h.wrapper || v == h.blur || v == h.divider) return;
        for (int i = 0; i < h.logos.size(); i++) {
            if (h.logos.get(i).view == v) return;
        }
        h.logos.add(new Logo(v));
    }

    /**
     * The view a chevron stub stands for. A stub still in the tree is inflated once. One that
     * is already inflated is found by {@link ViewStub#getInflatedId()} on the stub's parent.
     */
    private View viewFromStub(Header h, ViewStub stub) {
        int inflatedId = stub.getInflatedId();
        ViewParent parent = stub.getParent();
        if (parent instanceof View && inflatedId != View.NO_ID && inflatedId != 0) {
            View found = ((View) parent).findViewById(inflatedId);
            if (found != null && found != stub && !(found instanceof ViewStub)) return found;
        }
        if (parent instanceof ViewGroup) {
            try {
                View created = stub.inflate();
                if (created != null && !(created instanceof ViewStub)) return created;
            } catch (Throwable ignored) {
            }
        }
        View host = parent instanceof View ? (View) parent : h.wrapper;
        if (inflatedId == View.NO_ID || inflatedId == 0 || host == null) return null;
        View found = host.findViewById(inflatedId);
        if (found == null || found instanceof ViewStub) return null;
        return found;
    }

    private void applyLogo(Logo logo, boolean show) {
        View v = logo.view;
        if (v == null || !v.isAttachedToWindow()) return;
        try {
            if (show) {
                if (!Float.isNaN(logo.savedAlpha) && v.getAlpha() != logo.savedAlpha) {
                    v.setAlpha(logo.savedAlpha);
                }
            } else {
                if (Float.isNaN(logo.savedAlpha)) {
                    float now = v.getAlpha();
                    logo.savedAlpha = now > 0.01f ? now : 1f;
                }
                if (v.getAlpha() != 0f) v.setAlpha(0f);
            }
            logo.wantShow = show;
        } catch (Throwable ignored) {
        }
    }

    private void releaseLogos(Header h) {
        for (int i = 0; i < h.logos.size(); i++) releaseOne(h.logos.get(i));
    }

    /** Puts back the alpha this controller cleared. Does nothing if it never changed that view. */
    private void releaseOne(Logo logo) {
        View v = logo.view;
        try {
            if (v != null && !Float.isNaN(logo.savedAlpha) && v.getAlpha() != logo.savedAlpha) {
                v.setAlpha(logo.savedAlpha);
            }
        } catch (Throwable ignored) {
        }
        logo.savedAlpha = Float.NaN;
        logo.wantShow = true;
    }

    private View visibleOverlay(Header h) {
        if (storiesTrayId == 0) return null;
        View tray = h.wrapper.findViewById(storiesTrayId);
        return visibleOverlap(h, tray) > 0 ? tray : null;
    }

    private int headerBottomPx(Header h) {
        View v = h.header.getHeight() > 0 ? h.header : h.wrapper;
        v.getLocationInWindow(location);
        int top = location[1];
        int bottom = top + v.getHeight();
        // A tall header view can extend past the bar. The buttons mark the bar's bottom edge.
        for (int i = 0; i < 2; i++) {
            View c = buttonContainer(h, i);
            if (c == null || !c.isShown() || c.getHeight() <= 0) continue;
            c.getLocationInWindow(location);
            int b = location[1] + c.getHeight();
            if (b > top && b < bottom) bottom = b;
        }
        return bottom;
    }

    /**
     * Area of {@code v} that is attached, shown, and overlaps the window below the header.
     * 0 when the view is missing, detached, or off screen.
     */
    private int visibleOverlap(Header h, View v) {
        if (v == null || !v.isAttachedToWindow() || !v.isShown()) return 0;
        if (!v.getGlobalVisibleRect(visRect)) return 0;
        if (visRect.width() <= 0 || visRect.height() <= 0) return 0;
        int top = Math.max(visRect.top, headerBottomPx(h));
        int bottom = Math.min(visRect.bottom, root.getHeight());
        int left = Math.max(visRect.left, 0);
        int right = Math.min(visRect.right, root.getWidth());
        if (right <= left || bottom <= top) return 0;
        return (right - left) * (bottom - top);
    }

    /**
     * Puts back everything it changed on every header and takes its views out, for good: the bar's
     * controller drops it when it fails. Each part on its own, so one that fails can't leave the
     * others' changes on screen.
     */
    void release() {
        for (Header h : headers.values()) {
            if (h == null) continue;
            attempt(() -> clearScrollHide(h));
            attempt(() -> {
                if (h.blur.getParent() instanceof ViewGroup) ((ViewGroup) h.blur.getParent()).removeView(h.blur);
            });
            attempt(() -> {
                View list = h.scroller != null ? h.scroller.get() : null;
                if (h.shift != null) h.shift.apply(0);
                if (list != null) shifts.remove(list);
                h.shift = null;
            });
            attempt(() -> {
                for (int i = 0; i < h.buttons.size(); i++) releaseButton(h.buttons.get(i), h.glass.get(i));
                h.buttons.clear();
                h.glass.clear();
            });
            attempt(() -> {
                if (h.divider != null && !Float.isNaN(h.dividerAlpha) && h.divider.getAlpha() == 0f) {
                    h.divider.setAlpha(h.dividerAlpha);
                }
            });
            attempt(() -> {
                if (h.clip.equals(h.wrapper.getClipBounds())) h.wrapper.setClipBounds(null);
            });
            attempt(() -> titleBack(h));
        }
        attempt(() -> {
            for (View v : new ArrayList<>(ownBackgrounds.keySet())) {
                if (v != null) putBackBackground(v);
            }
            ownBackgrounds.clear();
        });
        headers.clear();
        java.lang.ref.WeakReference<HeaderBlurController> glass = GLASS.get(root);
        if (glass != null && glass.get() == this) GLASS.remove(root);
    }

    private static void attempt(Runnable part) {
        try {
            part.run();
        } catch (Throwable t) {
            android.util.Log.w(LiquidGlassNavBarPatch.TAG, "Could not put back part of the header", t);
        }
    }

    /** The wordmark is on screen, so the header buttons stay Instagram's. */
    private boolean logoHeldVisible(Header h) {
        if (h.logos.isEmpty()) return h.reveal == 0f;
        for (int i = 0; i < h.logos.size(); i++) {
            if (h.logos.get(i).wantShow) return true;
        }
        return false;
    }

    private static boolean rowReady(View row) {
        return row != null && row.isAttachedToWindow() && row.getWidth() > 0 && row.getHeight() > 0;
    }

    /** Layout origin in page coordinates, translations excluded. NaN if {@code row} is outside. */
    private static float restingPage(View row, View page, boolean vertical) {
        return pagePoint(row, page, vertical, false);
    }

    /** Page position of {@code row}. {@code translation} includes each ancestor's translation. */
    private static float pagePoint(View row, View page, boolean vertical, boolean translation) {
        if (row == null || page == null || row == page) return Float.NaN;
        float sum = 0f;
        int guard = 0;
        for (View v = row; v != null && guard++ < 32; ) {
            if (v == page) return sum;
            sum += vertical ? v.getTop() : v.getLeft();
            if (translation) sum += vertical ? v.getTranslationY() : v.getTranslationX();
            ViewParent parent = v.getParent();
            if (!(parent instanceof View)) break;
            v = (View) parent;
        }
        return Float.NaN;
    }

    /** Resting window top plus row height, so progress 1 puts the row fully above the screen. */
    private float travelAboveWindow(View page, View row, float pageY) {
        page.getLocationInWindow(location);
        float travel = location[1] + pageY + row.getHeight();
        return travel > 0f ? travel : 0f;
    }

    /** Lets the overlay draw the rows above the page while they slide off the top of the window. */
    private void unclipOverlay(View overlay) {
        for (ViewParent p = overlay.getParent(); p instanceof ViewGroup; p = p.getParent()) {
            ViewGroup g = (ViewGroup) p;
            if (g.getClipChildren()) g.setClipChildren(false);
            if (g.getClipToPadding()) g.setClipToPadding(false);
            g.getLocationInWindow(location);
            if (location[1] - g.getTranslationY() <= 0) break;
        }
    }

    private void ensureButtonOverlay(Header h) {
        if (h.overlay != null && h.overlay.getParent() != h.page) removeButtonOverlay(h);
        if (h.overlay == null) {
            h.overlay = new HeaderButtonsOverlay(h.page.getContext());
            h.page.addView(h.overlay, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        // Size it in this pass. A 0×0 overlay used to skip the frame and drop the circles.
        layoutOverlayNow(h);
        if (h.overlay.getWidth() <= 0 || h.overlay.getHeight() <= 0) relaidOut = true;
        int wrapperAt = h.page.indexOfChild(h.wrapper);
        int overlayAt = h.page.indexOfChild(h.overlay);
        if (overlayAt >= 0 && wrapperAt >= 0 && overlayAt < wrapperAt) {
            h.page.bringChildToFront(h.overlay);
        }
        // Elevation would otherwise paint the header over a later sibling.
        float above = 0f;
        for (int i = 0; i < h.page.getChildCount(); i++) {
            View child = h.page.getChildAt(i);
            if (child == h.overlay) continue;
            if (child.getZ() > above) above = child.getZ();
        }
        float want = above + 1f;
        if (h.overlay.getZ() < want) h.overlay.setTranslationZ(want - h.overlay.getElevation());
    }

    /** Match the page's current size so the first proxy frame can draw circles. */
    private static void layoutOverlayNow(Header h) {
        View overlay = h.overlay;
        if (overlay == null) return;
        int w = h.page.getWidth();
        int ht = h.page.getHeight();
        if (w <= 0 || ht <= 0) return;
        int pl = h.page.getPaddingLeft();
        int pt = h.page.getPaddingTop();
        int lw = Math.max(0, w - pl - h.page.getPaddingRight());
        int lh = Math.max(0, ht - pt - h.page.getPaddingBottom());
        if (overlay.getWidth() == lw && overlay.getHeight() == lh
                && overlay.getLeft() == pl && overlay.getTop() == pt) {
            return;
        }
        overlay.measure(View.MeasureSpec.makeMeasureSpec(lw, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(lh, View.MeasureSpec.EXACTLY));
        overlay.layout(pl, pt, pl + lw, pt + lh);
    }

    private void removeButtonOverlay(Header h) {
        if (h.overlay == null) return;
        h.overlay.clearRows();
        if (h.overlay.getAlpha() != 1f) h.overlay.setAlpha(1f);
        ViewParent parent = h.overlay.getParent();
        if (parent instanceof ViewGroup) ((ViewGroup) parent).removeView(h.overlay);
        h.overlay = null;
    }

    /** @param remove false while the overlay cannot draw yet; native rows stay up */
    private void releaseButtonProxy(Header h, boolean remove) {
        float fallback = remove ? 1f : Float.NaN;
        h.leftHold.release(fallback);
        h.rightHold.release(fallback);
        h.buttonsProxied = false;
        h.proxiedLeft = null;
        h.proxiedRight = null;
        if (remove) removeButtonOverlay(h);
        else if (h.overlay != null) {
            if (h.overlay.getAlpha() != 1f) h.overlay.setAlpha(1f);
            h.overlay.clearRows();
        }
    }

    /** Page position of the button center as the overlay draws it. */
    private boolean proxiedPlacement(Header h, View button, float[] out) {
        if (!h.buttonsProxied || h.overlay == null) return false;
        View row;
        float originX, originY;
        if (isUnder(h.proxiedLeft, button)) {
            row = h.proxiedLeft;
            originX = h.leftX;
            originY = h.leftY;
        } else if (isUnder(h.proxiedRight, button)) {
            row = h.proxiedRight;
            originX = h.rightX;
            originY = h.rightY;
        } else {
            return false;
        }
        float px = button.getWidth() / 2f;
        float py = button.getHeight() / 2f;
        for (View v = button; v != row; ) {
            px += v.getLeft() + v.getTranslationX();
            py += v.getTop() + v.getTranslationY();
            ViewParent parent = v.getParent();
            if (!(parent instanceof View)) return false;
            v = (View) parent;
        }
        out[0] = originX + px;
        out[1] = originY + py;
        return true;
    }

    private static boolean isUnder(View ancestor, View view) {
        if (ancestor == null || view == null) return false;
        for (View v = view; v != null; ) {
            if (v == ancestor) return true;
            ViewParent parent = v.getParent();
            if (!(parent instanceof View)) return false;
            v = (View) parent;
        }
        return false;
    }

    /** Removes the button overlay {@link #applyScrollHide} added, and any logo alpha it cleared. */
    private void clearScrollHide(Header h) {
        releaseLogos(h);
        releaseButtonProxy(h, true);
    }

    /**
     * The page no longer clips at the status bar, so a header sliding away would show up over it,
     * and Explore's header paints a status bar colored band above itself. Clip the header to its
     * own bounds.
     */
    private void clipHeader(Header h, int inset) {
        View v = h.wrapper;
        if (inset <= 0) {
            if (v.getClipBounds() != null) v.setClipBounds(null);
            return;
        }
        float y = v.getTop() + v.getTranslationY();
        int top = Math.min(v.getHeight(), Math.max(0, (int) Math.ceil(-y)));
        if (h.clip.top != top || h.clip.right != v.getWidth() || h.clip.bottom != v.getHeight()
                || v.getClipBounds() == null) {
            h.clip.set(0, top, v.getWidth(), v.getHeight());
            v.setClipBounds(h.clip);
        }
    }

    /**
     * One wordmark view. {@link #savedAlpha} is NaN until this controller forces alpha to 0.
     * Visibility and translation are not written.
     */
    private static final class Logo {
        final View view;
        float savedAlpha = Float.NaN;
        boolean wantShow = true;

        Logo(View view) {
            this.view = view;
        }
    }

    /** Alpha forced to 0 on one proxied row. Release restores it only while it is still 0. */
    private static final class HeldAlpha {
        private View view;
        private float saved = Float.NaN;
        private int savedMode = View.IMPORTANT_FOR_ACCESSIBILITY_AUTO;
        private boolean lifted;

        void zero(View next) {
            if (next != view) {
                release();
                view = next;
                if (next == null) return;
                saved = next.getAlpha();
                savedMode = next.getImportantForAccessibility();
                lifted = true;
            }
            // Instagram writes the fade it wants. Remember that, then keep the row out of its draw.
            if (view != null && view.getAlpha() != 0f) {
                saved = view.getAlpha();
                view.setAlpha(0f);
            }
            // Alpha 0 drops the row from TalkBack. Keep it important so the real buttons stay.
            if (view != null
                    && view.getImportantForAccessibility() != View.IMPORTANT_FOR_ACCESSIBILITY_YES) {
                if (!lifted) {
                    savedMode = view.getImportantForAccessibility();
                    lifted = true;
                }
                view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
            }
        }

        void release() {
            release(Float.NaN);
        }

        /** {@code fallback} is used when the saved alpha is 0, so a handoff does not leave the row invisible. */
        void release(float fallback) {
            if (view != null && view.getAlpha() == 0f) {
                float back = !Float.isNaN(saved) && saved > 0.01f ? saved : fallback;
                if (!Float.isNaN(back) && back > 0.01f) view.setAlpha(back);
            }
            if (view != null && lifted) view.setImportantForAccessibility(savedMode);
            view = null;
            saved = Float.NaN;
            lifted = false;
        }
    }

    /**
     * The header row sits over the feed itself, where Instagram's dark "For you" all but
     * disappeared over dark photos: it's white (with a soft shadow) once posts scroll under it.
     * At the very top, over the stories row, and while the stories tray hangs below the header,
     * the background is plain, so it keeps Instagram's own color there.
     */
    private void enforceTitle(Header h, View scroller, boolean trayShown) {
        if (h.header == h.wrapper) return;
        boolean white = LiquidGlassNavBarPatch.WHITE_HEADER_TITLE.get()
                && !trayShown && !storiesUnderHeader(h, scroller);
        View title = titleTextId != 0 ? h.header.findViewById(titleTextId) : null;
        if (title instanceof TextView) {
            TextView text = (TextView) title;
            if (text.getTextColors() != h.titleWhite) h.titleOwn = text.getTextColors();
            if (white && text.getTextColors() != h.titleWhite) {
                h.shadowRadius = text.getShadowRadius();
                h.shadowDx = text.getShadowDx();
                h.shadowDy = text.getShadowDy();
                h.shadowColor = text.getShadowColor();
                text.setTextColor(h.titleWhite);
                text.setShadowLayer(4f * density, 0f, 0.5f * density, 0x59000000);
            } else if (!white && text.getTextColors() == h.titleWhite && h.titleOwn != null) {
                text.setTextColor(h.titleOwn);
                text.setShadowLayer(h.shadowRadius, h.shadowDx, h.shadowDy, h.shadowColor);
            }
        }
        View view = titleChevronId != 0 ? h.header.findViewById(titleChevronId) : null;
        if (view instanceof ImageView) {
            ImageView chevron = (ImageView) view;
            if (chevron.getColorFilter() != h.chevronWhite) h.chevronOwn = chevron.getColorFilter();
            if (white && chevron.getColorFilter() != h.chevronWhite) {
                chevron.setColorFilter(h.chevronWhite);
            } else if (!white && chevron.getColorFilter() == h.chevronWhite) {
                chevron.setColorFilter(h.chevronOwn);
            }
        }
    }

    /** Gives the title Instagram's color and shadow back, and the chevron its own tint, if they're ours. */
    private void titleBack(Header h) {
        View title = titleTextId != 0 ? h.header.findViewById(titleTextId) : null;
        if (title instanceof TextView && ((TextView) title).getTextColors() == h.titleWhite && h.titleOwn != null) {
            TextView text = (TextView) title;
            text.setTextColor(h.titleOwn);
            text.setShadowLayer(h.shadowRadius, h.shadowDx, h.shadowDy, h.shadowColor);
        }
        View view = titleChevronId != 0 ? h.header.findViewById(titleChevronId) : null;
        if (view instanceof ImageView && ((ImageView) view).getColorFilter() == h.chevronWhite) {
            ((ImageView) view).setColorFilter(h.chevronOwn);
        }
    }

    /** The feed is at its top: nothing above it, or its on-screen stories row still reaches under the header. */
    private boolean storiesUnderHeader(Header h, View scroller) {
        if (scroller == null || !scroller.canScrollVertically(-1)) return true;
        View row = h.storiesOnScreen;
        if (row == null || row.getHeight() == 0) return false;
        row.getLocationInWindow(location);
        int rowBottom = location[1] + row.getHeight();
        h.header.getLocationInWindow(location);
        return rowBottom > location[1] + h.header.getHeight();
    }

    /**
     * The color of the stories tray when it's showing below the header (it slides out from
     * behind it), else 0. The header and the status bar above then take its color, as they
     * have in Instagram.
     */
    private int trayColor(Header h, boolean dark) {
        if (storiesTrayId == 0 || h.header == h.wrapper) return 0;
        View tray = h.wrapper.findViewById(storiesTrayId);
        if (tray == null || !tray.isShown() || tray.getHeight() == 0 || tray.getAlpha() == 0f) return 0;
        // Instagram leaves the tray laid out and shown after its story children are gone.
        if (tray instanceof ViewGroup && !hasVisibleChild(tray)) return 0;
        // While hide-on-scroll moves the header the tray is still laid out; a solid fill sticks.
        // At the top (reveal 0, or progress 0) the stories fill stays.
        if (hideActive.getAsBoolean()) {
            float progress = hideProgress.getAsFloat();
            if (progress < 0f) progress = 0f;
            else if (progress > 1f) progress = 1f;
            if (h.reveal == 0f) progress = 0f;
            if (progress > 0f) return 0;
        }
        tray.getLocationInWindow(location);
        int trayBottom = location[1] + tray.getHeight();
        h.header.getLocationInWindow(location);
        if (trayBottom <= location[1] + h.header.getHeight() + Math.round(density)) return 0;
        for (View v = tray; v != h.wrapper && v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            if (v.getBackground() instanceof ColorDrawable) {
                int color = ((ColorDrawable) v.getBackground()).getColor();
                if (Color.alpha(color) == 0xFF) return color;
            }
        }
        int behind = colorBehind(h.page, dark);
        return behind != 0 ? behind : dark ? Color.BLACK : Color.WHITE;
    }

    /** A child that still draws. An empty stories tray is not a solid panel. */
    private static boolean hasVisibleChild(View tray) {
        if (!(tray instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) tray;
        for (int i = 0, n = group.getChildCount(); i < n; i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE && child.getHeight() > 0 && child.getAlpha() > 0f) {
                return true;
            }
        }
        return false;
    }

    /**
     * The opaque color that shows behind the page where its content is see-through: the first
     * solid background among its ancestors, else the window's. Only trusted when it matches the
     * theme (0 otherwise, for plain black or white).
     */
    private static int colorBehind(View page, boolean dark) {
        for (View v = page; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            Drawable bg = v.getBackground();
            if (bg instanceof ColorDrawable) {
                int color = ((ColorDrawable) bg).getColor();
                if (Color.alpha(color) == 0xFF) return matchesTheme(color, dark) ? color : 0;
            }
        }
        android.view.Window window = BackdropSampler.windowOf(page.getContext());
        Drawable bg = window != null ? window.getDecorView().getBackground() : null;
        if (bg instanceof ColorDrawable) {
            int color = ((ColorDrawable) bg).getColor();
            if (Color.alpha(color) == 0xFF && matchesTheme(color, dark)) return color;
        }
        return 0;
    }

    private static boolean matchesTheme(int color, boolean dark) {
        float l = (0.2126f * Color.red(color) + 0.7152f * Color.green(color) + 0.0722f * Color.blue(color)) / 255f;
        return dark ? l < 0.25f : l > 0.75f;
    }

    /** Off to the side in a pager: nothing to blur. */
    private boolean onScreen(View page) {
        page.getLocationInWindow(location);
        int width = root.getWidth();
        return location[0] + page.getWidth() > 0 && location[0] < width;
    }

    /**
     * Lets {@code view} draw above its parents' bounds, up to the top of the window. The views
     * inside the page were moved up themselves, so only an ancestor of the page that starts at
     * the window's top ends the walk.
     */
    private void unclipAbove(View view, ViewGroup page) {
        boolean pastPage = false;
        for (ViewParent p = view.getParent(); p instanceof ViewGroup; p = p.getParent()) {
            ViewGroup g = (ViewGroup) p;
            if (g.getClipChildren()) g.setClipChildren(false);
            if (g.getClipToPadding()) g.setClipToPadding(false);
            if (g == page) pastPage = true;
            if (!pastPage) continue;
            g.getLocationInWindow(location);
            if (location[1] - g.getTranslationY() <= 0) break;
        }
    }

    private void clearBackground(View v) {
        Drawable bg = v.getBackground();
        if (bg == null) return;
        if (bg instanceof ColorDrawable && Color.alpha(((ColorDrawable) bg).getColor()) == 0) return;
        replaceBackground(v, null);
    }

    /**
     * Puts {@code background} on {@code v}, keeping the one Instagram gave it last to put back.
     * None counts too (the header's buttons have none), unless it's one cleared here.
     */
    private void replaceBackground(View v, Drawable background) {
        Drawable current = v.getBackground();
        if (!ours(current) && (current != null || !ownBackgrounds.containsKey(v))) ownBackgrounds.put(v, current);
        setBackgroundKeepingPadding(v, background);
    }

    /** Gives {@code v} Instagram's background back, unless Instagram has set another since. */
    private void putBackBackground(View v) {
        if (!ownBackgrounds.containsKey(v)) return;
        Drawable own = ownBackgrounds.remove(v);
        Drawable current = v.getBackground();
        if (current == null || ours(current)) setBackgroundKeepingPadding(v, own);
    }

    private boolean ours(Drawable d) {
        if (d instanceof GlassButtonDrawable) return true;
        for (Header h : headers.values()) {
            if (h != null && d == h.solid) return true;
        }
        return false;
    }

    /** Guards {@code h.blur}'s layout params against external reverts or rapid inset flips without blocking Reach drags. */
    private static final class BlurLpGuard {
        private static final int MAX_CONFLICTS = 6;

        private long lastUpdateAt;
        private int streak;
        private boolean backedOff;
        private int appliedHeight = Integer.MIN_VALUE;
        private int appliedTopMargin = Integer.MIN_VALUE;
        private int prevTopMargin = Integer.MIN_VALUE;
        private int appliedSpan = Integer.MIN_VALUE;

        boolean shouldApply(int curHeight, int curTopMargin, int wantHeight, int wantTopMargin,
                            boolean hasHeight, long now) {
            if (backedOff || (curHeight == wantHeight && curTopMargin == wantTopMargin)) return false;
            boolean hasApplied = appliedTopMargin != Integer.MIN_VALUE;
            boolean externallyReverted = hasApplied
                    && (curHeight != appliedHeight || curTopMargin != appliedTopMargin);
            int wantSpan = wantHeight + wantTopMargin;
            boolean insetOscillating = hasHeight && hasApplied
                    && wantTopMargin != appliedTopMargin
                    && wantTopMargin == prevTopMargin
                    && wantSpan == appliedSpan;
            if ((externallyReverted || insetOscillating)
                    && lastUpdateAt > 0L && now - lastUpdateAt <= TopShift.REVERT_WINDOW_MS) {
                streak++;
            } else {
                streak = 0;
            }
            lastUpdateAt = now;
            if (streak >= MAX_CONFLICTS) {
                backedOff = true;
                return false;
            }
            prevTopMargin = appliedTopMargin;
            appliedHeight = wantHeight;
            appliedTopMargin = wantTopMargin;
            appliedSpan = hasHeight ? wantSpan : Integer.MIN_VALUE;
            return true;
        }
    }

    /** setBackground() resets the padding to the drawable's; keep the view's layout. */
    private static void setBackgroundKeepingPadding(View v, Drawable background) {
        int l = v.getPaddingLeft(), t = v.getPaddingTop(), r = v.getPaddingRight(), b = v.getPaddingBottom();
        v.setBackground(background);
        v.setPadding(l, t, r, b);
    }
}
