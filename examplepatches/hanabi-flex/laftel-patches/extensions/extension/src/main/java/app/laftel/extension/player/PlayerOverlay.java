package app.laftel.extension.player;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Rect;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import app.laftel.extension.clipboard.ClipboardHost;
import app.laftel.extension.shared.Utils;

/**
 * Native buttons drawn over Laftel's video player controls.
 *
 * The controls are React Native views (Hermes JS); a same-length bundle edit cannot add buttons.
 * Instead a transparent layer is added on top of the activity's content view, and its buttons
 * follow the JS controller. A left row (seek buttons) sits before the controller's "에피소드" button,
 * a right row (long press switch, quality, speed) between its last button and the full screen
 * button, and a top row (subtitle) left of the top bar's icons (lock, ⋮; also cast when shown):
 * <ul>
 *   <li>Shown only while the player fills a landscape window (full screen) and the episode
 *       controller's bottom row ("에피소드" and "다음 화" buttons side by side) is on screen. The
 *       controller is unmounted while hidden or locked and while the drawer is open. Premiere and
 *       live TV use their own controllers without that row; the app does not offer seeking in them.
 *       There only the auto brightness switch is shown, left of the top bar's ⋮, which then takes
 *       the place of the "에피소드" button ({@code Host.onAir}), and in live TV the quality button
 *       left of the full screen button (the premiere offers no other quality).</li>
 *   <li>The layer's alpha follows the controller's fade.</li>
 *   <li>Touches outside the buttons are not consumed and reach the app as before.</li>
 * </ul>
 * On the portrait player page the seek buttons (separate setting) sit in the empty space below
 * the page's "에피소드" list, follow the page's scrolling, and hide while something covers that
 * space (comment window, drawer, dialogs) or the space is not empty. On the tablet side-by-side
 * player page (landscape window, the "에피소드" list in a pane right of the video) there is no
 * empty space: they sit on a strip pinned to the bottom of that pane
 * (docs/analysis/findings/2026-12-17-tablet-verification.md).
 * Evidence: docs/analysis/findings/2026-12-15-player-controls-feasibility.md §8,
 * docs/analysis/findings/2026-12-16-moment-trim-and-portrait-seek.md §2.
 */
@SuppressWarnings("unused")
public final class PlayerOverlay {

    /**
     * Labels of the episode controller's bottom row buttons (landscape only). The buttons have no
     * content description of their own (RN's accessibility delegate reports their child text), so
     * the label is the text of the button's text view.
     */
    private static final String ANCHOR_DESCRIPTION = "에피소드";
    private static final String ANCHOR_SIBLING_DESCRIPTION = "다음 화";
    /** Section title above the episode list on the portrait player page. */
    private static final String PAGE_EPISODES_TITLE = "에피소드";

    private static final List<WeakReference<View>> players = new ArrayList<>();

    private PlayerOverlay() {
    }

    /**
     * Injection point: end of the {@code LaftelPlayerView(Context, AppContext)} constructor.
     *
     * @param player the player view; it implements {@link PlayerAccess}.
     */
    public static void onPlayerCreated(Object player) {
        try {
            if (!(player instanceof View) || !(player instanceof PlayerAccess)) {
                Utils.logException("Player overlay: unexpected player view " + player,
                        new IllegalStateException());
                return;
            }
            final View view = (View) player;
            Utils.runOnMainThread(() -> track(view));
        } catch (Throwable ex) {
            Utils.logException("Player overlay: onPlayerCreated failure", ex);
        }
    }

    private static void track(View player) {
        try {
            synchronized (players) {
                players.add(new WeakReference<>(player));
            }
            player.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    install(v);
                    BookmarkFloat.install(v);
                    BottomButtons.install(v);
                    SkipButton.install(v);
                    FullScreenChat.install(v);
                    CommentTimestamps.install(v);
                    LevelOverlay.install(v);
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    Host host = Host.find(v.getRootView());
                    if (host != null) host.update();
                    BookmarkFloat.update(v.getRootView());
                    SkipButton.uninstall(v);
                    LevelOverlay.updateLater(v.getRootView());
                }
            });
            if (player.isAttachedToWindow()) {
                install(player);
                BookmarkFloat.install(player);
                BottomButtons.install(player);
                SkipButton.install(player);
                FullScreenChat.install(player);
                CommentTimestamps.install(player);
                LevelOverlay.install(player);
            }
        } catch (Throwable ex) {
            Utils.logException("Player overlay: track failure", ex);
        }
    }

    private static void install(View player) {
        try {
            if (!SeekButtons.isAvailable() && !SpeedBoost.isAvailable() && !MenuButtons.isAvailable()
                    && !SubtitleButton.isAvailable() && !Bookmarks.isAvailable() && !AutoBrightness.isAvailable()) {
                return;
            }
            View root = player.getRootView();
            View content = root.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) {
                Utils.logException("Player overlay: no content view", new IllegalStateException());
                return;
            }
            Host host = Host.find(root);
            if (host == null) {
                host = new Host((ViewGroup) content, root);
                Utils.logInfo("Player overlay installed");
            }
            host.update();
        } catch (Throwable ex) {
            Utils.logException("Player overlay: install failure", ex);
        }
    }

    /**
     * Called when a button showed or hid itself (subtitle, quality): its row is placed again. A row
     * whose only button was hidden is itself GONE, so its width cannot tell that the button came
     * back (sub-3 D2: the subtitle button stayed away after a toggle until the drawer was opened).
     */
    static void requestUpdate(View button) {
        button.post(() -> {
            Host host = Host.find(button.getRootView());
            if (host != null) host.update();
        });
    }

    /**
     * Called when an app button on the controller's bottom row was hidden or shown again
     * (BottomButtons): the right row's room is measured again now, not after its one second cache
     * (bottom-3: the room was measured a millisecond before "모먼트" was hidden and kept).
     */
    static void lineChanged(View view) {
        Host host = Host.find(view.getRootView());
        if (host == null) return;
        host.lineCache = null;
        host.update();
    }

    /** Called when a setting that changes the overlay was saved. */
    public static void refreshAll() {
        Utils.runOnMainThread(() -> {
            for (View player : attachedPlayers()) {
                Host host = Host.find(player.getRootView());
                if (host != null) {
                    host.rebuild();
                } else if (player.isAttachedToWindow()) {
                    install(player);
                }
                BookmarkFloat.update(player.getRootView());
            }
        });
    }

    /** Shown episode players in root's window (for other features, e.g. the copy text patch). */
    public static List<View> shownPlayers(View root) {
        List<View> result = new ArrayList<>();
        for (View player : attachedPlayers()) {
            if (player.getRootView() == root && player.isShown()) result.add(player);
        }
        return result;
    }

    /**
     * The player of the player page (phone portrait page or tablet side-by-side page) in root's
     * window, or null. Shared with Copy text so both recognize the same page.
     */
    public static View pagePlayer(View root) {
        return Host.findPortraitPlayer(root);
    }

    /** Whether a video is being watched in this window: a full screen player or a player page. */
    public static boolean isPlayerOpen(View root) {
        return Host.findFullScreenPlayer(root) != null || Host.findPortraitPlayer(root) != null;
    }

    /** Whether a sheet, drawer or their dim is drawn over most of the view (patch overlays do not count). */
    public static boolean isCovered(View root, View view) {
        return Host.isViewCovered(root, view);
    }

    /**
     * Likewise for the part of the view that shows between two window rows: the middle of a long text
     * may be scrolled under the app's own bars. A view without such a part counts as not covered.
     */
    public static boolean isCovered(View root, View view, int top, int bottom) {
        Rect shown = new Rect();
        if (!view.isAttachedToWindow() || !view.getGlobalVisibleRect(shown)
                || !shown.intersect(shown.left, top, shown.right, bottom)) return false;
        return Host.isCovered(root, view, shown.left + shown.width() / 4, shown.centerY())
                && Host.isCovered(root, view, shown.left + shown.width() * 3 / 4, shown.centerY());
    }

    static List<View> attachedPlayers() {
        List<View> result = new ArrayList<>();
        synchronized (players) {
            Iterator<WeakReference<View>> it = players.iterator();
            while (it.hasNext()) {
                View view = it.next().get();
                if (view == null) {
                    it.remove();
                } else if (view.isAttachedToWindow()) {
                    result.add(view);
                }
            }
        }
        return result;
    }

    /** The overlay of one window: a transparent layer over android.R.id.content. */
    static final class Host implements ViewTreeObserver.OnGlobalLayoutListener,
            ViewTreeObserver.OnPreDrawListener {

        private final View root;
        private final ViewGroup content;
        private final FrameLayout layer;
        private final LinearLayout bottomLeft;
        /** Between the controller's bottom row buttons ("모먼트") and its full screen button. */
        private final LinearLayout bottomRight;
        /** In the top bar, ending left of its icons (lock, ⋮) and starting after the title. */
        private final LinearLayout topRight;
        /** Below the episode list of the portrait player page: the seek row, then the bookmarks. */
        private final LinearLayout portraitColumn;
        private final LinearLayout portraitRow;
        /** The bookmark list in the portrait column, or null. */
        private BookmarkViews.Bar bookmarkBar;
        /** A portrait player is on screen: placement is checked on every frame (page scrolling). */
        private boolean portraitWatch;
        private WeakReference<View> portraitList = new WeakReference<>(null);
        private WeakReference<View> portraitTitle = new WeakReference<>(null);
        private WeakReference<View> portraitScroll = new WeakReference<>(null);
        private int portraitGeometry;
        private long portraitCheckedAt;
        private String portraitHidReason;
        private static final long PORTRAIT_RECHECK_MS = 300;
        /** Space between the episode list and the column; less when the page has no more room. */
        private static final int PORTRAIT_GAP_DP = 12;
        private static final int PORTRAIT_MIN_GAP_DP = 4;
        /** Window y of the portrait column's top, from the last {@link #portraitFit} that succeeded. */
        private int portraitTop;
        /** {@link #portraitRecheck} is posted. */
        private boolean portraitRecheckPosted;
        private final Runnable portraitRecheck = () -> {
            portraitRecheckPosted = false;
            if (portraitWatch) update();
        };
        /**
         * The page found is the tablet side-by-side layout: {@link #portraitList} and
         * {@link #portraitScroll} are then the episode pane and {@link #sideInfo} the info column.
         */
        private boolean portraitSide;
        private WeakReference<View> sideInfo = new WeakReference<>(null);
        /** The column is styled as the episode pane's bottom strip ({@link #styleColumn}). */
        private boolean columnStyledSide;
        /** The app theme the page views are colored for ({@link PageTheme}); null: not yet styled. */
        private Boolean pageDark;
        /** When the fallback for the theme (the navigation bar) was last read (rate-limited, review theme #2). */
        private long themeCheckedAt;
        /** {@link #pageDark} came from the page text: the navigation bar never overrides it (review theme #1). */
        private boolean pageDarkFromText;
        /** Window y of the strip's top, from the last {@link #sideFit}. */
        private int sideTop;
        /**
         * The episode pane given extra bottom padding as tall as the strip ({@link #padPane}), so
         * that its last row scrolls up above the strip; null when none. With its own bottom
         * padding and clipToPadding from before, restored when the strip goes away for good.
         */
        private WeakReference<View> paddedPane = new WeakReference<>(null);
        private int paneOwnPadBottom;
        private boolean paneOwnClip;

        /** The player that the buttons act on, while they are shown. */
        private WeakReference<View> activePlayer = new WeakReference<>(null);
        private WeakReference<View> anchor = new WeakReference<>(null);
        /** The anchor's window position when the bottom rows were placed. */
        private final int[] rowsAnchorAt = new int[2];
        private boolean loggedShown;
        /** The settings the rows were built with ({@link #layoutKey}). */
        private int builtLayout;
        /**
         * The full screen player is a premiere or live TV player: the rows hold only the auto brightness
         * switch and the live quality button, and {@link #anchor} is the top bar's icon. Stays as it was
         * while no player is full screen.
         */
        private boolean onAir;
        /** With {@link #onAir}: the player is live TV, not a premiere. */
        private boolean live;
        /** The live full screen button that the quality button ends at, and its window position then. */
        private WeakReference<View> liveIcon = new WeakReference<>(null);
        private final int[] liveIconAt = new int[2];
        /** The long press speed switch in the right row, or null. Hidden first when the row does not fit. */
        private View holdSwitch;
        /** The bookmark switch in the top row, or null. Hidden first when the row does not fit. */
        private View bookmarkSwitch;
        /** The auto brightness switch in the top row, or null. Hidden after the bookmark switch. */
        private View brightnessSwitch;
        /** {@link #lineBounds} cache. */
        private WeakReference<View> lineAnchor = new WeakReference<>(null);
        private long lineAt;
        /** Player and anchor window positions and player width the cache was computed for. */
        private int lineGeometry;
        private int[] lineCache;
        /** The full screen button {@link #lineCache} ends at, or null, and its window x then. */
        private WeakReference<View> lineIcon = new WeakReference<>(null);
        private int lineIconX;
        /** {@link #topBounds} cache. */
        private long topAt;
        private int topGeometry;
        private int[] topCache;
        /** The icon {@link #topCache} was measured from, and its window position then. */
        private WeakReference<View> topIcon = new WeakReference<>(null);
        private final int[] topIconAt = new int[2];
        private boolean topMissing;
        /** The top row is on a line of its own below the top bar: no room beside the title. */
        private boolean topBelow;
        /** {@link #topCache} was measured while the top bar was faded out. */
        private boolean topFaded;
        /** A {@link #retryTop} is posted; retries left before giving up until the top bar is found. */
        private boolean topRetryPosted;
        private int topRetriesLeft = TOP_RETRIES;
        private static final int TOP_RETRIES = 20;
        private final Runnable retryTop = () -> {
            topRetryPosted = false;
            update();
        };
        /** Posted by {@link #placeWhenSettled}. */
        private final Runnable settled = () -> {
            topAt = 0; // Measure the room again.
            update();
        };
        /** Hidden because the app's drawer is open; checked every frame until it closes. */
        private boolean hiddenForDrawer;
        /** The last {@link #position} hid a row because it was wider than its room. */
        private boolean tooWide;
        /**
         * Laid-out widths the rows had at the last check; a row whose width changed (label change)
         * is placed again, once per change.
         */
        private int seenLeftWidth = -1;
        private int seenRightWidth = -1;
        private int seenTopWidth = -1;
        private boolean loggedNoAnchor;
        private boolean loggedNoRoom;

        /** What the rows are built from; they are rebuilt when this changes. */
        private static int layoutKey() {
            int seek = SeekButtons.isAvailable() ? SeekButtons.layoutKey() : 0;
            int menu = MenuButtons.layoutKey() | (SubtitleButton.isShown() ? 4 : 0);
            return (((seek * 8 + menu) * 2 + (SpeedBoost.isPlayerButtonShown() ? 1 : 0)) * 4 + Bookmarks.layoutKey()) * 2
                    + (AutoBrightness.isShown() ? 1 : 0);
        }

        /** The host whose layer is a child of the window's content view, or null. */
        static Host find(View root) {
            View content = root == null ? null : root.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return null;
            ViewGroup group = (ViewGroup) content;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                Object tag = group.getChildAt(i).getTag();
                if (tag instanceof Host) return (Host) tag;
            }
            return null;
        }

        Host(ViewGroup content, View root) {
            this.root = root;
            this.content = content;
            Context context = content.getContext();

            layer = new TouchGateLayout(context);
            // The layer is how the host is found again; nothing static keeps the window alive.
            layer.setTag(this);
            layer.setClipChildren(false);
            layer.setVisibility(View.GONE);
            // Not clickable: touches outside the buttons fall through to the app.
            layer.setClickable(false);
            layer.setFocusable(false);
            layer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

            bottomLeft = new LinearLayout(context);
            bottomLeft.setOrientation(LinearLayout.HORIZONTAL);
            bottomLeft.setGravity(Gravity.CENTER_VERTICAL);
            layer.addView(bottomLeft, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.START));
            bottomRight = new LinearLayout(context);
            bottomRight.setOrientation(LinearLayout.HORIZONTAL);
            bottomRight.setGravity(Gravity.CENTER_VERTICAL);
            layer.addView(bottomRight, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.START));
            topRight = new LinearLayout(context);
            topRight.setOrientation(LinearLayout.HORIZONTAL);
            topRight.setGravity(Gravity.CENTER_VERTICAL);
            layer.addView(topRight, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.START));
            portraitColumn = new LinearLayout(context);
            portraitColumn.setOrientation(LinearLayout.VERTICAL);
            portraitColumn.setVisibility(View.GONE);
            layer.addView(portraitColumn, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.START));
            portraitRow = new LinearLayout(context);
            portraitRow.setOrientation(LinearLayout.HORIZONTAL);
            portraitRow.setGravity(Gravity.CENTER_VERTICAL);
            // (A vertical LinearLayout gives children MATCH_PARENT width by default: trim-1 D1.)
            portraitColumn.addView(portraitRow, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            buildButtons();

            content.addView(layer, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            ViewTreeObserver observer = root.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(this);
            observer.addOnPreDrawListener(this);
        }

        /** Detaches the listeners and the layer when the content view was replaced or removed. */
        private void dispose() {
            hide();
            padPane(null, 0);
            layer.removeCallbacks(portraitRecheck);
            portraitRecheckPosted = false;
            ViewTreeObserver observer = root.getViewTreeObserver();
            observer.removeOnGlobalLayoutListener(this);
            observer.removeOnPreDrawListener(this);
            ViewParent parent = layer.getParent();
            if (parent instanceof ViewGroup) ((ViewGroup) parent).removeView(layer);
        }

        private void buildButtons() {
            bottomLeft.removeAllViews();
            bottomRight.removeAllViews();
            topRight.removeAllViews();
            portraitRow.removeAllViews();
            if (bookmarkBar != null) portraitColumn.removeView(bookmarkBar);
            bookmarkBar = null;
            pageDark = null; // New views: color them on the next update.
            pageDarkFromText = false;
            builtLayout = layoutKey();
            // Without a button for those players there is nothing to show on them. The episode rows are
            // built again, or empty rows would keep update() from looking for the next player.
            if (onAir && !hasOnAirButtons(live)) onAir = false;
            if (!onAir) live = false;
            if (!onAir && SeekButtons.isAvailable() && SeekButtons.isOn()) {
                SeekButtons.addButtons(bottomLeft, this::currentPlayer, false);
            }
            if (SeekButtons.isAvailable() && SeekButtons.isPortraitOn()) {
                SeekButtons.addButtons(portraitRow, this::currentPlayer, true);
            }
            holdSwitch = null;
            if (!onAir && SpeedBoost.isPlayerButtonShown()) {
                holdSwitch = HoldSwitch.create(bottomRight.getContext());
                bottomRight.addView(holdSwitch);
            }
            if (!onAir) {
                MenuButtons.addButtons(bottomRight, this::currentPlayer);
            } else if (live) {
                MenuButtons.addLiveQuality(bottomRight, this::currentPlayer);
            }
            bookmarkSwitch = null;
            if (!onAir && Bookmarks.isAvailable()) {
                bookmarkSwitch = BookmarkViews.topSwitch(topRight.getContext());
                topRight.addView(bookmarkSwitch);
            }
            brightnessSwitch = null;
            if (AutoBrightness.isShown()) {
                brightnessSwitch = AutoBrightness.topSwitch(topRight.getContext());
                topRight.addView(brightnessSwitch);
            }
            if (!onAir) SubtitleButton.addButton(topRight, this::currentPlayer);
            portraitRow.setVisibility(portraitRow.getChildCount() > 0 ? View.VISIBLE : View.GONE);
            if (Bookmarks.isAvailable() && Bookmarks.isPortraitListOn()) {
                bookmarkBar = new BookmarkViews.Bar(portraitColumn.getContext());
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (portraitRow.getChildCount() > 0) params.topMargin = dp(8);
                portraitColumn.addView(bookmarkBar, params);
            }
        }

        /** Whether there is a button to show on a live TV player, or on a premiere. */
        private static boolean hasOnAirButtons(boolean live) {
            return AutoBrightness.isShown() || live && MenuButtons.isLiveQualityShown();
        }

        /** Builds the rows for the kind of player that is full screen now, if it changed. */
        private void setPlayerKind(PlayerAccess player) {
            boolean noEpisode = !player.patch_hasOsMediaControls();
            boolean liveNow = noEpisode && player.patch_isPipEnabled();
            boolean wanted = noEpisode && hasOnAirButtons(liveNow);
            boolean wantedLive = wanted && liveNow;
            if (onAir == wanted && live == wantedLive) return;
            onAir = wanted;
            live = wantedLive;
            // Measured for the other kind of player.
            anchor = new WeakReference<>(null);
            liveIcon = new WeakReference<>(null);
            lineCache = null;
            topCache = null;
            buildButtons();
            Utils.logDebug("Player overlay: rows for " + (live ? "a live player" : onAir ? "a premiere"
                    : noEpisode ? "an episode (no buttons for this player)" : "an episode"));
        }

        void rebuild() {
            buildButtons();
            update();
        }

        PlayerAccess currentPlayer() {
            View player = activePlayer.get();
            if (player == null || !player.isAttachedToWindow()) return null;
            return (PlayerAccess) player;
        }

        @Override
        public void onGlobalLayout() {
            // The top bar is the only anchor there, and it may slide in after this layout.
            if (onAir) topRetriesLeft = TOP_RETRIES;
            update();
        }

        @Override
        public boolean onPreDraw() {
            try {
                if (portraitWatch) {
                    // The page scrolls and sheets slide in without a layout pass.
                    long now = android.os.SystemClock.uptimeMillis();
                    if (portraitGeometry() != portraitGeometry || now - portraitCheckedAt >= PORTRAIT_RECHECK_MS) {
                        update();
                    } else if (!portraitRecheckPosted) {
                        // This may be the last frame of a closing sheet: with a paused video nothing
                        // else would be drawn, and the row stayed hidden (cmt-2 T6).
                        portraitRecheckPosted = true;
                        layer.postDelayed(portraitRecheck, PORTRAIT_RECHECK_MS - (now - portraitCheckedAt));
                    }
                    return true;
                }
                if (layer.getVisibility() == View.VISIBLE) {
                    View a = anchor.get();
                    int leftWidth = shownWidth(bottomLeft);
                    int rightWidth = shownWidth(bottomRight);
                    int topWidth = shownWidth(topRight);
                    boolean resized = leftWidth != seenLeftWidth || rightWidth != seenRightWidth
                            || topWidth != seenTopWidth;
                    seenLeftWidth = leftWidth;
                    seenRightWidth = rightWidth;
                    seenTopWidth = topWidth;
                    if (a == null || !a.isAttachedToWindow() || AppMenu.isKnownDrawerOpen(root) || resized) {
                        update();
                    } else {
                        float alpha = effectiveAlpha(a);
                        // The live controls stay mounted while hidden, and the title may have changed
                        // with the programme meanwhile, without a layout pass.
                        boolean appeared = onAir && alpha > 0.5f && layer.getAlpha() <= 0.5f;
                        layer.setAlpha(alpha);
                        if (onAir) {
                            followLiveIcon();
                        } else {
                            followAnchor(a);
                        }
                        if (appeared || topFaded && alpha > 0.5f) {
                            topFaded = false;
                            placeWhenSettled();
                        }
                    }
                    // After update() too: it may have placed the row from the cached icon position.
                    if (layer.getVisibility() == View.VISIBLE) followTopIcon();
                } else if (hiddenForDrawer && !AppMenu.isKnownDrawerOpen(root)) {
                    // The drawer slides away without a layout pass.
                    update();
                }
            } catch (Throwable ex) {
                Utils.logException("Player overlay: pre-draw failure", ex);
            }
            return true;
        }

        /**
         * Keeps the bottom rows on the anchor's line while it moves without a layout pass. On a tablet
         * with 3.126.0 the controller's bottom row settles 27px lower after the rows are placed, and
         * they stayed above it until the next layout (v3126-tab 06-u1 to 06-a3).
         */
        private void followAnchor(View found) {
            int[] at = new int[2];
            found.getLocationInWindow(at);
            int dx = at[0] - rowsAnchorAt[0];
            int dy = at[1] - rowsAnchorAt[1];
            // The right row ends at the full screen button, which moves further than the anchor
            // when the app scales the player (v3126-tab3 s2d-2: the speed text ran into it).
            int dxRight = dx;
            View icon = lineIcon.get();
            if (lineCache != null && icon != null && icon.isAttachedToWindow()) {
                int[] iconAt = new int[2];
                icon.getLocationInWindow(iconAt);
                dxRight = iconAt[0] - lineIconX;
                lineIconX = iconAt[0];
                lineCache[1] += dxRight;
            }
            if (dx == 0 && dy == 0 && dxRight == 0) return;
            rowsAnchorAt[0] = at[0];
            rowsAnchorAt[1] = at[1];
            shift(bottomLeft, dx, dy);
            shift(bottomRight, dxRight, dy);
            if (dx != 0 || dxRight != 0) placeWhenSettled();
        }

        /** Keeps the live quality button beside the full screen button, as {@link #followAnchor} does. */
        private void followLiveIcon() {
            View icon = liveIcon.get();
            if (icon == null || !icon.isAttachedToWindow() || bottomRight.getVisibility() != View.VISIBLE) return;
            int[] at = new int[2];
            icon.getLocationInWindow(at);
            int dx = at[0] - liveIconAt[0];
            int dy = at[1] - liveIconAt[1];
            if (dx == 0 && dy == 0) return;
            liveIconAt[0] = at[0];
            liveIconAt[1] = at[1];
            shift(bottomRight, dx, dy);
            if (dx != 0) placeWhenSettled();
        }

        private static void shift(View row, int dx, int dy) {
            row.setTranslationX(row.getTranslationX() + dx);
            row.setTranslationY(row.getTranslationY() + dy);
        }

        /**
         * Places the rows again once the app's buttons stop moving sideways: the room changed too.
         * Not on every frame: the app scales the player while it is swiped into or out of full
         * screen, and measuring the room scans the whole window (review of v3126-tab, #1).
         */
        private void placeWhenSettled() {
            layer.removeCallbacks(settled);
            layer.postDelayed(settled, 100);
        }

        /**
         * Keeps the top row on the line of the app's icons while those move without a layout pass:
         * the top bar slides in with the controller, and in 3.126.0 its status bar inset goes away
         * after the first frames of full screen. The row stayed where the icons were when they were
         * measured: 9px too high in both versions, up to 47px too low in 3.126.0 (v3126-1 05, 08-c).
         */
        private void followTopIcon() {
            View icon = topIcon.get();
            if (topCache == null || icon == null || !icon.isAttachedToWindow()
                    || topRight.getVisibility() != View.VISIBLE) return;
            int[] at = new int[2];
            icon.getLocationInWindow(at);
            int dx = at[0] - topIconAt[0];
            int dy = at[1] - topIconAt[1];
            if (dx == 0 && dy == 0) return;
            topIconAt[0] = at[0];
            topIconAt[1] = at[1];
            topCache[1] += dx;
            topCache[2] += dy;
            topCache[3] += dx;
            topCache[4] += dy;
            shift(topRight, dx, dy);
            if (dx != 0) placeWhenSettled();
        }

        /** Decides visibility and position. Runs on every layout of the window. */
        void update() {
            try {
                if (layer.getParent() != content || content.getParent() == null) {
                    dispose();
                    return;
                }
                // The setting may have changed while no player was on screen.
                if (layoutKey() != builtLayout) buildButtons();
                View player = null;
                View found = null;
                boolean pip = isInPictureInPicture();
                if ((hasShownChild(bottomLeft) || hasShownChild(bottomRight) || hasShownChild(topRight))
                        && !pip) {
                    player = fullScreenPlayer();
                    if (player != null) {
                        setPlayerKind((PlayerAccess) player);
                        if (onAir) {
                            found = topBarIcon(player);
                            if (found == null) scheduleTopRetry();
                        } else {
                            View cached = anchor.get();
                            found = cached != null && activePlayer.get() == player && isAnchor(cached, player)
                                    ? cached : findAnchor(root, player);
                        }
                    }
                }
                if (player != null && found == null && !onAir && !loggedNoAnchor) {
                    loggedNoAnchor = true;
                    Utils.logDebug("Player overlay: full screen player without the episode controller row");
                }
                if (player == null || found == null) {
                    if (!pip && updatePortrait()) return;
                    hide();
                    return;
                }
                portraitWatch = false;
                portraitColumn.setVisibility(View.GONE);
                // The app's settings drawer stays mounted while closed; the controller under an
                // open drawer may stay mounted too. The buttons must not draw over the drawer.
                if (AppMenu.isDrawerOpen(root)) {
                    hide();
                    hiddenForDrawer = true;
                    return;
                }
                activePlayer = new WeakReference<>(player);
                anchor = new WeakReference<>(found);
                if (needsFront(content, layer)) layer.bringToFront();
                if (!position(player, found)) {
                    // (Not when the rows are only empty: buttons that hide themselves, such as the
                    // subtitle button for an episode without subtitles.)
                    if (!loggedNoRoom && tooWide) {
                        loggedNoRoom = true;
                        Utils.logDebug("Player overlay: no room beside the controller row");
                    }
                    hide();
                    return;
                }
                layer.setAlpha(effectiveAlpha(found));
                if (layer.getVisibility() != View.VISIBLE) {
                    layer.setVisibility(View.VISIBLE);
                    if (!loggedShown) {
                        loggedShown = true;
                        Utils.logInfo("Player overlay shown");
                    }
                }
            } catch (Throwable ex) {
                Utils.logException("Player overlay: update failure", ex);
                hide();
            }
        }

        /**
         * Looks for the top bar again in half a second. Its icons may not be there yet when the rows
         * are placed (the controller remounts after the drawer closes), and showing or hiding the
         * controls is a fade without a layout pass, so nothing else would place the row (sub-2 D2).
         * Not frame-driven: the layer may be hidden meanwhile when the top row is the only one.
         * Only while a top row button is shown (or the icons are the only anchor), and at most
         * {@link #TOP_RETRIES} times in a row.
         */
        private void scheduleTopRetry() {
            if (topRetryPosted || topRetriesLeft <= 0) return;
            boolean shown = onAir;
            for (int i = 0; i < topRight.getChildCount(); i++) {
                if (topRight.getChildAt(i).getVisibility() != View.GONE) shown = true;
            }
            if (!shown) return;
            topRetriesLeft--;
            topRetryPosted = true;
            layer.postDelayed(retryTop, 500);
        }

        /**
         * Whether the row has a button that may show. The switch hidden for lack of room counts, and
         * so do buttons with a label update ({@link MenuButtons#refreshing}): some hide themselves
         * for an episode (subtitle without subtitles, quality for a downloaded episode) and learn
         * about the next episode only while the rows are being placed.
         */
        private boolean hasShownChild(LinearLayout row) {
            for (int i = 0; i < row.getChildCount(); i++) {
                View child = row.getChildAt(i);
                if (child == holdSwitch || child == bookmarkSwitch || child == brightnessSwitch || child.getTag() instanceof Runnable
                        || child.getVisibility() != View.GONE) {
                    return true;
                }
            }
            return false;
        }

        private static int shownWidth(View row) {
            return row.getVisibility() == View.VISIBLE ? row.getWidth() : -1;
        }

        private void hide() {
            hiddenForDrawer = false;
            if (layer.getVisibility() != View.GONE) layer.setVisibility(View.GONE);
            anchor = new WeakReference<>(null);
            activePlayer = new WeakReference<>(null);
        }

        /** A player in this window that fills a landscape window, or null. */
        private View fullScreenPlayer() {
            return findFullScreenPlayer(root);
        }

        /** A player in root's window that fills a landscape window (see {@link #barFreeArea}), or null. */
        static View findFullScreenPlayer(View root) {
            int width = root.getWidth();
            int height = root.getHeight();
            if (width <= height || width == 0) return null;
            for (View player : attachedPlayers()) {
                if (player.getRootView() != root || !player.isShown()) continue;
                if (player.getWidth() >= width - 2 && player.getHeight() >= height - 2) return player;
                Rect area = barFreeArea(root);
                if (player.getWidth() < area.width() - 2 || player.getHeight() < area.height() - 2) continue;
                // Full screen runs under the status bar. The live TV page of a 16:10 tablet has a player
                // of nearly this size too, but below the status bar ([0,41][2560,1481] of 2560x1600).
                int[] at = new int[2];
                player.getLocationInWindow(at);
                if (at[1] <= 2) return player;
            }
            return null;
        }

        /**
         * The window without the system bars shown over it now. The app hides them in full screen, but
         * on Android 9 they stay after its cast dialog was closed: the player then ends at the
         * navigation bar ([0,0][1808,1080] of 1920x1080), and all buttons and gestures were gone until
         * full screen was entered again (swipe-long-old, finding 1).
         */
        static Rect barFreeArea(View root) {
            Rect area = new Rect(0, 0, root.getWidth(), root.getHeight());
            android.view.WindowInsets insets = root.getRootWindowInsets();
            if (insets == null) return area;
            // System window insets: bars shown now, but also the keyboard and the cutout. Stable
            // insets: the bars alone, also while hidden.
            area.left += Math.min(insets.getSystemWindowInsetLeft(), insets.getStableInsetLeft());
            area.top += Math.min(insets.getSystemWindowInsetTop(), insets.getStableInsetTop());
            area.right -= Math.min(insets.getSystemWindowInsetRight(), insets.getStableInsetRight());
            area.bottom -= Math.min(insets.getSystemWindowInsetBottom(), insets.getStableInsetBottom());
            return area;
        }

        /** The icon the top row ends at (⋮), the anchor of {@link #onAir}; null while it is not mounted. */
        private View topBarIcon(View player) {
            measure(topRight); // topBounds() looks for free space as high as the row.
            int[] playerAt = new int[2];
            player.getLocationInWindow(playerAt);
            return topBounds(player, playerAt) == null ? null : topIcon.get();
        }

        /** The controller's "에피소드" button (see {@link #isAnchor}), or null. */
        private View findAnchor(View view, View player) {
            if (view == layer || view.getVisibility() != View.VISIBLE) return null;
            if (isAnchor(view, player)) return view;
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = group.getChildCount() - 1; i >= 0; i--) {
                    View hit = findAnchor(group.getChildAt(i), player);
                    if (hit != null) return hit;
                }
            }
            return null;
        }

        /**
         * A shown, clickable "에피소드" button in the lower half of the player, with a "다음 화" button
         * in the same row (the episode controller's bottom row). "다음 화" is disabled (not
         * clickable) on a title's last episode, so only its presence counts (sub-4: no buttons on
         * the latest episode of a weekly new series).
         */
        private boolean isAnchor(View view, View player) {
            if (!view.isAttachedToWindow() || !view.isShown()) return false;
            if (!hasDescription(view, ANCHOR_DESCRIPTION)) return false;
            if (!view.isClickable()) {
                logRejected("에피소드 not clickable");
                return false;
            }
            int[] at = new int[2];
            view.getLocationInWindow(at);
            int[] playerAt = new int[2];
            player.getLocationInWindow(playerAt);
            int centerY = at[1] + view.getHeight() / 2;
            if (centerY <= playerAt[1] + player.getHeight() / 2) return false;
            ViewParent parent = view.getParent();
            if (!(parent instanceof ViewGroup)) return false;
            ViewGroup row = (ViewGroup) parent;
            for (int i = 0; i < row.getChildCount(); i++) {
                View sibling = row.getChildAt(i);
                if (sibling != view && sibling.isShown() && hasDescription(sibling, ANCHOR_SIBLING_DESCRIPTION)) {
                    return true;
                }
            }
            StringBuilder seen = new StringBuilder("no 다음 화 beside 에피소드:");
            for (int i = 0; i < row.getChildCount(); i++) {
                View sibling = row.getChildAt(i);
                seen.append(" [").append(sibling.getClass().getSimpleName()).append(' ')
                        .append(sibling.getContentDescription()).append(sibling.isShown() ? " shown" : " hidden")
                        .append(sibling.isClickable() ? " clickable" : "").append(sibling.isEnabled() ? "" : " disabled")
                        .append(']');
            }
            logRejected(seen.toString());
            return false;
        }

        /** Why an "에피소드" button was not taken as the anchor, logged once per reason (diagnostics). */
        private String lastRejected;

        private void logRejected(String reason) {
            if (reason.equals(lastRejected)) return;
            lastRejected = reason;
            Utils.logDebug("Player overlay: " + reason);
        }

        private static boolean hasAnyText(View view, int depth) {
            if (view instanceof TextView) {
                CharSequence text = ((TextView) view).getText();
                return text != null && text.toString().trim().length() > 0;
            }
            if (!(view instanceof ViewGroup) || depth == 0) return false;
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (hasAnyText(group.getChildAt(i), depth - 1)) return true;
            }
            return false;
        }

        /** The view's content description, else the text of a text view inside it (two levels). */
        private static boolean hasDescription(View view, String expected) {
            CharSequence description = view.getContentDescription();
            if (description != null) return expected.contentEquals(description);
            return hasChildText(view, expected, 2);
        }

        private static boolean hasChildText(View view, String expected, int depth) {
            if (!(view instanceof ViewGroup) || depth == 0) return false;
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child instanceof TextView) {
                    CharSequence text = ((TextView) child).getText();
                    if (text != null && expected.contentEquals(text.toString().trim())) return true;
                } else if (hasChildText(child, expected, depth - 1)) {
                    return true;
                }
            }
            return false;
        }

        /**
         * Puts the rows on the anchor's line: the left row from the player's left edge up to the
         * anchor ("에피소드"), the right row ending at the controller's full screen button and
         * starting after its last button ("모먼트"); the top row on the line of the top bar's icons,
         * ending left of them. A row that does not fit is hidden; the long press switch goes first.
         * Returns false when no row is shown.
         */
        private boolean position(View player, View found) {
            tooWide = false;
            int[] layerAt = new int[2];
            layer.getLocationInWindow(layerAt);
            int[] playerAt = new int[2];
            player.getLocationInWindow(playerAt);
            int[] anchorAt = new int[2];
            found.getLocationInWindow(anchorAt);
            rowsAnchorAt[0] = anchorAt[0];
            rowsAnchorAt[1] = anchorAt[1];
            float centerY = anchorAt[1] - layerAt[1] + found.getHeight() / 2f;
            boolean shown = false;
            boolean liveIconMissing = false;

            if (bottomLeft.getChildCount() > 0) {
                measure(bottomLeft);
                float x = playerAt[0] - layerAt[0] + dp(2);
                float limit = anchorAt[0] - layerAt[0] - dp(8);
                shown |= place(bottomLeft, x, limit - x, centerY, false);
            } else {
                bottomLeft.setVisibility(View.GONE);
            }

            if (onAir && bottomRight.getChildCount() > 0) {
                measure(bottomRight);
                int[] line = liveLine(player, playerAt, found);
                if (line == null) {
                    bottomRight.setVisibility(View.GONE);
                    liveIconMissing = true;
                } else {
                    float left = line[0] - layerAt[0] + dp(8);
                    float right = line[1] - layerAt[0] - dp(8);
                    shown |= place(bottomRight, left, right - left, line[2] - layerAt[1], true);
                }
            } else if (bottomRight.getChildCount() > 0) {
                // Current labels before the fit check: a row hidden for lack of room does not refresh.
                MenuButtons.refreshLabels(bottomRight);
                int[] bounds = lineBounds(player, found, playerAt, anchorAt);
                int lastRight = bounds[0];
                int fullScreenLeft = bounds[1];
                float left = lastRight - layerAt[0] + dp(8);
                float right = fullScreenLeft - layerAt[0] - dp(4);
                measure(bottomRight);
                shown |= place(bottomRight, left, right - left, centerY, true);
            } else {
                bottomRight.setVisibility(View.GONE);
            }

            if (topRight.getChildCount() > 0) {
                MenuButtons.refreshLabels(topRight);
                measure(topRight); // topBounds() looks for free space as high as the row.
                int[] top = topBounds(player, playerAt);
                if (top == null) {
                    topRight.setVisibility(View.GONE);
                    scheduleTopRetry();
                } else {
                    if (!liveIconMissing) topRetriesLeft = TOP_RETRIES;
                    float left = top[0] - layerAt[0] + dp(8);
                    float right = top[1] - layerAt[0] - dp(4);
                    float topY = top[2] - layerAt[1];
                    // A long episode title takes the line up to the icons: the whole row goes on a line
                    // of its own below them, nothing is dropped (user decision 2026-12-27).
                    topBelow = fullWidth(topRight) > right - left;
                    if (topBelow) {
                        left = top[5] - layerAt[0] + dp(8);
                        right = top[3] - layerAt[0] - dp(4);
                        topY = top[4] - layerAt[1] + topRight.getMeasuredHeight() / 2f;
                    }
                    shown |= place(topRight, left, right - left, topY, true);
                }
            } else {
                topRight.setVisibility(View.GONE);
            }
            if (liveIconMissing) scheduleTopRetry();
            return shown;
        }

        /**
         * The free part of the live controls' bottom line, in window coordinates: {start, end, center y}.
         * The end is the left edge of the full screen button: the rightmost icon button (no text, 20 to
         * 64dp wide) in the right half of the player's bottom fifth. The start is the right edge of
         * anything else on that line (the LIVE badge). Only the controls are searched: the page stays
         * mounted behind the full screen player. Null without the button.
         */
        private int[] liveLine(View player, int[] playerAt, View menu) {
            View controls = menu;
            while (controls.getParent() instanceof View && controls != content
                    && (controls.getWidth() < player.getWidth() - 2 || controls.getHeight() < player.getHeight() - 2)) {
                controls = (View) controls.getParent();
            }
            int bottom = playerAt[1] + player.getHeight();
            int middle = playerAt[0] + player.getWidth() / 2;
            List<int[]> items = new ArrayList<>();
            List<View> views = new ArrayList<>();
            collectTop(controls, AppMenu.drawerPanel(root), bottom - player.getHeight() / 5, bottom, items, views);
            int[] icon = null;
            for (int i = 0; i < items.size(); i++) {
                int[] item = items.get(i);
                int width = item[1] - item[0];
                if (item[4] == 0 && width >= dp(20) && width <= dp(64) && (item[0] + item[1]) / 2 > middle
                        && (icon == null || item[0] > icon[0])) {
                    icon = item;
                    liveIcon = new WeakReference<>(views.get(i));
                }
            }
            if (icon == null) {
                liveIcon = new WeakReference<>(null);
                return null;
            }
            int centerY = (icon[2] + icon[3]) / 2;
            int start = playerAt[0];
            for (int i = 0; i < items.size(); i++) {
                int[] item = items.get(i);
                if (item[1] <= icon[0] && item[2] <= centerY && item[3] >= centerY) {
                    start = Math.max(start, drawnRight(views.get(i), item));
                }
            }
            liveIconAt[0] = icon[0];
            liveIconAt[1] = icon[2];
            return new int[]{start, icon[0], centerY};
        }

        /**
         * Shows the row within [x, x + room] (right-aligned if asked). When the row is too wide the
         * long press switch goes first; in the top row (too wide even for a line of its own) the
         * bookmark switch, then the auto brightness switch. The last button of a row is not dropped
         * (the row is hidden instead).
         */
        private boolean place(LinearLayout row, float x, float room, float centerY, boolean alignRight) {
            View[] droppables = {holdSwitch, bookmarkSwitch, brightnessSwitch};
            int all = fullWidth(row);
            boolean changed = false;
            for (View droppable : droppables) {
                if (droppable == null || droppable.getParent() != row) continue;
                int switchWidth = childWidth(droppable);
                int wanted = all <= room || all == switchWidth ? View.VISIBLE : View.GONE;
                if (wanted == View.GONE) all -= switchWidth;
                if (droppable.getVisibility() != wanted) {
                    droppable.setVisibility(wanted);
                    changed = true;
                }
            }
            if (changed) measure(row);
            // The laid-out width when the row's layout is current (exact); else the estimate.
            int width = row.getVisibility() == View.VISIBLE && !row.isLayoutRequested() && row.getWidth() > 0
                    ? row.getWidth() : contentWidth(row);
            if (width == 0 || width > room) {
                if (width > room) tooWide = true;
                if (row.getVisibility() != View.GONE) row.setVisibility(View.GONE);
                return false;
            }
            if (row.getVisibility() != View.VISIBLE) row.setVisibility(View.VISIBLE);
            row.setTranslationX(alignRight ? x + room - width : x);
            row.setTranslationY(centerY - row.getMeasuredHeight() / 2f);
            return true;
        }

        /** {@link #contentWidth} with the switches hidden for lack of room. */
        private int fullWidth(LinearLayout row) {
            int width = contentWidth(row);
            for (View droppable : new View[]{holdSwitch, bookmarkSwitch, brightnessSwitch}) {
                if (droppable != null && droppable.getParent() == row && droppable.getVisibility() == View.GONE) {
                    width += childWidth(droppable);
                }
            }
            return width;
        }

        /**
         * The window y below the top row if it is on its own line and reaches into [left, right]
         * (window x), else 0. The brightness and volume slider goes below it, also while the controls
         * are hidden: they may come up before the slider is gone (review).
         */
        static int bottomOfLowTopRow(View root, float left, float right) {
            Host host = find(root);
            if (host == null || !host.topBelow || host.topRight.getVisibility() != View.VISIBLE) return 0;
            int[] at = new int[2];
            host.topRight.getLocationInWindow(at);
            if (at[0] >= right || at[0] + host.topRight.getWidth() <= left) return 0;
            return at[1] + host.topRight.getHeight();
        }

        private static void measure(View view) {
            int spec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
            view.measure(spec, spec);
        }

        /**
         * The width the row takes at its next layout, from its children's text. Not from
         * measure(): a view keeps measure results per spec, and one cached while a label was
         * shorter ("속도 -") was returned after the label grew, until the row was rebuilt; the row
         * was then placed 32dp too far right, over the full screen button (menu-2, menu-3).
         */
        private static int contentWidth(LinearLayout row) {
            int width = row.getPaddingLeft() + row.getPaddingRight();
            for (int i = 0; i < row.getChildCount(); i++) {
                View child = row.getChildAt(i);
                if (child.getVisibility() == View.GONE) continue;
                ViewGroup.LayoutParams params = child.getLayoutParams();
                if (params instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
                    width += margins.leftMargin + margins.rightMargin;
                }
                width += childWidth(child);
            }
            return width;
        }

        private static int childWidth(View view) {
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (params != null && params.width >= 0) return params.width; // fixed (position readout)
            if (view instanceof TextView) {
                TextView text = (TextView) view;
                int wanted = (int) Math.ceil(android.text.Layout.getDesiredWidth(text.getText(), text.getPaint()))
                        + text.getCompoundPaddingLeft() + text.getCompoundPaddingRight();
                return Math.max(wanted, text.getMinimumWidth());
            }
            measure(view);
            return view.getMeasuredWidth();
        }

        // ---- portrait player page ----

        /**
         * Places the portrait row below the page's episode list. Returns false (the caller hides the
         * layer) when there is no portrait player, no list, no free room, or the room is covered.
         * Sets {@link #portraitWatch} while a portrait player is on screen.
         */
        private boolean updatePortrait() {
            portraitWatch = false;
            portraitCheckedAt = android.os.SystemClock.uptimeMillis();
            if (portraitRow.getChildCount() == 0 && bookmarkBar == null) {
                padPane(null, 0); // Both turned off: no strip any more.
                return false;
            }
            View player = portraitPlayer();
            if (player == null) {
                // Tablet page: the app moves the player with the finger while the video is dragged down,
                // and it slides back without a layout pass. Keep watching, or the strip stayed hidden
                // until the next layout (swipe-tab-1 D1).
                portraitWatch = findSidePlayer(root, false) != null;
                portraitGeometry = portraitGeometry();
                return false;
            }
            portraitWatch = true;
            boolean side = isSideLayout();
            View list = portraitList.get();
            if (list == null || side != portraitSide || !isPortraitList(list)) {
                portraitSide = side;
                list = side ? findSideList(player) : findPortraitList(player);
            }
            portraitGeometry = portraitGeometry();
            // The phone page: the row sits below the list, nothing covered (review #2: also when
            // its list is not found yet after a switch from the tablet layout).
            if (!side) padPane(null, 0);
            if (list == null) {
                return portraitHidden(side ? "no episode pane beside the player" : "no episode list on the portrait page");
            }
            View title = portraitTitle.get();
            View scroll = portraitScroll.get();
            if (title == null || scroll == null) return false;
            styleColumn(side, title);
            if (side) {
                View info = sideInfo.get();
                // React Native may remount the info column alone (review #2).
                if (info == null || !info.isAttachedToWindow() || !info.isShown()) {
                    int[] at = new int[2];
                    player.getLocationInWindow(at);
                    int bottom = at[1] + player.getHeight();
                    sideInfo = new WeakReference<>(findVerticalScroll(root, at[0] - dp(8), bottom - dp(8), bottom + dp(8)));
                }
                return updateSide(player, scroll, title);
            }

            int[] layerAt = new int[2];
            layer.getLocationInWindow(layerAt);
            int[] playerAt = new int[2];
            player.getLocationInWindow(playerAt);
            int[] listAt = new int[2];
            list.getLocationInWindow(listAt);
            int[] titleAt = new int[2];
            title.getLocationInWindow(titleAt);
            int[] scrollAt = new int[2];
            scroll.getLocationInWindow(scrollAt);

            int left = titleAt[0];
            int listBottom = listAt[1] + list.getHeight();
            int visibleTop = Math.max(scrollAt[1], playerAt[1] + player.getHeight());
            int visibleBottom = Math.min(scrollAt[1] + scroll.getHeight(), root.getHeight() - bottomInset());
            String why;
            if (bookmarkBar != null) {
                String episode = Bookmarks.episodeOf(player);
                String key = episode + "#" + Bookmarks.version();
                // The page's name only when the episode or its bookmarks changed (it walks the page).
                String label = key.equals(labelKey) ? null : pageLabel(scroll, title);
                labelKey = key;
                // As wide as its content, at most to the page's right margin; scrolls sideways beyond.
                bookmarkBar.bind(player, root.getWidth() - 2 * left, label);
                boolean bar = true;
                why = portraitFit(scroll, list, left, listBottom, visibleTop, visibleBottom, true);
                if (why != null && portraitRow.getChildCount() > 0) {
                    // The seek row alone may still fit: the bookmarks go first (review #2).
                    bar = false;
                    why = portraitFit(scroll, list, left, listBottom, visibleTop, visibleBottom, false);
                }
                if (why == null) showBar(bar);
            } else {
                why = portraitFit(scroll, list, left, listBottom, visibleTop, visibleBottom, false);
            }
            if (why != null) return portraitHidden(why.isEmpty() ? null : why);

            bottomLeft.setVisibility(View.GONE);
            bottomRight.setVisibility(View.GONE);
            topRight.setVisibility(View.GONE);
            hiddenForDrawer = false;
            activePlayer = new WeakReference<>(player);
            anchor = new WeakReference<>(list);
            if (needsFront(content, layer)) layer.bringToFront();
            if (portraitColumn.getVisibility() != View.VISIBLE) portraitColumn.setVisibility(View.VISIBLE);
            portraitColumn.setTranslationX(left - layerAt[0]);
            portraitColumn.setTranslationY(portraitTop - layerAt[1]);
            layer.setAlpha(1f);
            if (layer.getVisibility() != View.VISIBLE) {
                layer.setVisibility(View.VISIBLE);
                portraitHidReason = null;
                Utils.logDebug("Player overlay: portrait row shown");
            }
            return true;
        }

        /** The episode and store version the page label was last read for. */
        private String labelKey;

        /**
         * Shows or hides the bookmark bar, only once it is known whether it fits: every change
         * requests a layout, which runs update() again. Showing it to measure it and hiding it when
         * it did not fit would repeat that on every frame while the row is shown without the bar.
         */
        private void showBar(boolean show) {
            int visibility = show ? View.VISIBLE : View.GONE;
            if (bookmarkBar.getVisibility() != visibility) bookmarkBar.setVisibility(visibility);
        }

        /** The height of the portrait column with or without the bookmark bar, whatever is shown now. */
        private int columnHeight(boolean bar) {
            int height = portraitColumn.getPaddingTop() + portraitColumn.getPaddingBottom();
            if (portraitRow.getChildCount() > 0) {
                measure(portraitRow);
                height += portraitRow.getMeasuredHeight();
            }
            if (bar) {
                bookmarkBar.measure(View.MeasureSpec.makeMeasureSpec(bookmarkBar.fixedWidth(), View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                height += bookmarkBar.getMeasuredHeight()
                        + ((ViewGroup.MarginLayoutParams) bookmarkBar.getLayoutParams()).topMargin;
            }
            return height;
        }

        /**
         * Whether the portrait column, with or without the bookmark bar, fits below the list: null if
         * it does ({@link #portraitTop} is set), else why not ("" when there is no room in view, now
         * or at this scroll position).
         */
        private String portraitFit(View scroll, View list, int left, int listBottom, int visibleTop,
                                   int visibleBottom, boolean bar) {
            int width = Math.max(portraitRow.getChildCount() > 0 ? contentWidth(portraitRow) : 0,
                    bar ? bookmarkBar.fixedWidth() : 0);
            int height = columnHeight(bar);
            int right = left + width;
            // 16:9 phones: 117 px below the list, the row and the full gap take 122 (cmt-old).
            int gap = Math.max(dp(PORTRAIT_MIN_GAP_DP), Math.min(dp(PORTRAIT_GAP_DP), visibleBottom - listBottom - height));
            int top = listBottom + gap;
            int bottom = top + height;
            if (width == 0) return "nothing to show below the episode list";
            if (right > root.getWidth() - dp(4)) return "row wider than the page";
            if (top < visibleTop || bottom > visibleBottom) return ""; // Scrolled away.
            int[] rect = {left - dp(4), top - dp(4), right + dp(4), bottom + dp(4)};
            if (isOccupied(scroll, list, rect)) return "room below the episode list is not empty";
            int centerY = (top + bottom) / 2;
            int[] xs = {left + dp(8), (left + right) / 2, right - dp(8)};
            for (int x : xs) {
                if (isCovered(scroll, x, centerY)) return "room below the episode list is covered";
            }
            portraitTop = top;
            return null;
        }

        // ---- tablet side-by-side player page ----

        /**
         * Tablet player page (landscape window): the video on the left, the "에피소드" list in a
         * pane to its right, the titles and comments below the video (tab-4 09). Neither column
         * has empty room (the info column ends ~47 px above the window bottom, the list fills the
         * pane), so the column is a strip pinned to the bottom of the episode pane (user decision
         * 2026-12-17). It takes the touches it covers. The pane gets bottom padding as tall as the
         * strip, so the end of the list scrolls up above it instead of staying under it
         * ({@link #padPane}).
         */
        private boolean updateSide(View player, View pane, View title) {
            // The moment editor may open beside the pane without covering it (review #5). It is
            // closed again soon (3.124.0 only): the pane keeps its padding, as for a cover.
            if (app.laftel.extension.moment.MomentTrim.hasEditorPreview(root)) return portraitHidden("moment editor is open");
            int[] layerAt = new int[2];
            layer.getLocationInWindow(layerAt);
            int[] paneAt = new int[2];
            pane.getLocationInWindow(paneAt);
            int[] titleAt = new int[2];
            title.getLocationInWindow(titleAt);
            // A footer across the whole pane: the phone row (~276 dp) barely fits a 304 dp pane
            // (tab-7: 463 px inside the list margins was too narrow at 1.7x).
            int margin = 0;
            int inner = pane.getWidth() - 2 * sidePadding();
            if (inner <= dp(80)) {
                padPane(null, 0);
                return portraitHidden("episode pane too narrow");
            }
            // setMinimumWidth always requests a layout, which runs update() again (review #1).
            int minWidth = pane.getWidth();
            if (portraitColumn.getMinimumWidth() != minWidth) portraitColumn.setMinimumWidth(minWidth);
            String why;
            if (bookmarkBar != null) {
                String episode = Bookmarks.episodeOf(player);
                String key = episode + "#" + Bookmarks.version();
                View info = sideInfo.get();
                String label = null;
                if (!key.equals(labelKey) && info != null) {
                    label = pageLabel(info, Integer.MAX_VALUE);
                    labelKey = key;
                }
                bookmarkBar.bind(player, inner, label);
                boolean bar = true;
                why = sideFit(pane, paneAt, title, titleAt, margin, inner, true);
                if (why != null && portraitRow.getChildCount() > 0) {
                    bar = false;
                    why = sideFit(pane, paneAt, title, titleAt, margin, inner, false);
                }
                if (why == null) showBar(bar);
            } else {
                why = sideFit(pane, paneAt, title, titleAt, margin, inner, false);
            }
            if (why != null) {
                // A covered pane gets its strip back soon: keep the padding (no jump of the list).
                if (!SIDE_COVERED.equals(why)) padPane(null, 0);
                return portraitHidden(why);
            }
            padPane(pane, paneAt[1] + pane.getHeight() - sideTop);

            bottomLeft.setVisibility(View.GONE);
            bottomRight.setVisibility(View.GONE);
            topRight.setVisibility(View.GONE);
            hiddenForDrawer = false;
            activePlayer = new WeakReference<>(player);
            anchor = new WeakReference<>(pane);
            if (needsFront(content, layer)) layer.bringToFront();
            if (portraitColumn.getVisibility() != View.VISIBLE) portraitColumn.setVisibility(View.VISIBLE);
            portraitColumn.setTranslationX(paneAt[0] + margin - layerAt[0]);
            portraitColumn.setTranslationY(sideTop - layerAt[1]);
            layer.setAlpha(1f);
            if (layer.getVisibility() != View.VISIBLE) {
                layer.setVisibility(View.VISIBLE);
                portraitHidReason = null;
                Utils.logDebug("Player overlay: episode pane row shown");
            }
            return true;
        }

        /** Side padding of the pane strip, in px. */
        private int sidePadding() {
            return dp(6);
        }

        /** Whether the strip fits at the bottom of the pane; sets {@link #sideTop}. Null if it does, else why not. */
        private String sideFit(View pane, int[] paneAt, View title, int[] titleAt, int margin, int inner,
                               boolean bar) {
            // The pane runs under the gesture area: the strip's background goes down to the pane's
            // bottom (no list row peeking out below it, tab-8), its buttons stay above that area.
            int paneBottom = paneAt[1] + pane.getHeight();
            int visibleBottom = Math.min(paneBottom, root.getHeight() - bottomInset());
            int padBottom = dp(8) + Math.max(0, paneBottom - visibleBottom);
            if (portraitColumn.getPaddingBottom() != padBottom) {
                portraitColumn.setPadding(sidePadding(), dp(8), sidePadding(), padBottom);
            }
            int rowWidth = portraitRow.getChildCount() > 0 ? contentWidth(portraitRow) : 0;
            if (rowWidth == 0 && !bar) return "nothing to show in the episode pane";
            if (rowWidth > inner) return "row wider than the episode pane";
            int height = columnHeight(bar);
            int top = paneBottom - height;
            // Keep at least about one episode row of the list in view.
            if (top < titleAt[1] + title.getHeight() + dp(120)) return "episode pane too short";
            int centerY = (top + visibleBottom) / 2;
            int left = paneAt[0] + margin + dp(8);
            int right = paneAt[0] + pane.getWidth() - margin - dp(8);
            int[] xs = {left + dp(8), (left + right) / 2, right - dp(8)};
            for (int x : xs) {
                if (isCovered(pane, x, centerY)) return SIDE_COVERED;
            }
            sideTop = top;
            return null;
        }

        private static final String SIDE_COVERED = "episode pane is covered";

        /**
         * Gives the episode pane (a React Native scroll view) extra bottom padding of pad px, so its
         * scroll range ends with the last row above the strip; pane null or pad 0 restores the
         * padded pane. React Native's scroll view counts the padding in its scroll range
         * (getMaxScrollY: content height - (height - paddingTop - paddingBottom), 3.126.0 and
         * 3.124.0) and its view manager never sets padding (ViewManager.setPadding is empty), so
         * the padding stays. clipToPadding is turned off: the rows still draw down to the pane's
         * bottom, under the strip, as before. Compares with the pane's real padding (React Native
         * sets its own only with view culling, off in both versions: setReactScrollViewScrollState)
         * and changes it only when it differs: setPadding requests a layout, which runs update()
         * again.
         * <p>
         * The padding is not taken away when the pane is detached: a screen pushed over the player
         * page detaches it for a while, and the scroll position at the end of the list would be
         * clamped on the way back. React Native does not recycle scroll views in these versions
         * (enableViewRecyclingForScrollView false), so an unmounted pane is not reused elsewhere;
         * check this on a version bump.
         */
        private void padPane(View pane, int pad) {
            View old = paddedPane.get();
            if (old != null && (old != pane || pad <= 0)) {
                old.setPadding(old.getPaddingLeft(), old.getPaddingTop(), old.getPaddingRight(), paneOwnPadBottom);
                if (old instanceof ViewGroup) ((ViewGroup) old).setClipToPadding(paneOwnClip);
                Utils.logDebug("Player overlay: episode pane padding removed");
                old = null;
            }
            if (old == null) paddedPane = new WeakReference<>(null);
            if (pane == null || pad <= 0) return;
            if (old == null) {
                paneOwnPadBottom = pane.getPaddingBottom();
                paneOwnClip = !(pane instanceof ViewGroup) || ((ViewGroup) pane).getClipToPadding();
                paddedPane = new WeakReference<>(pane);
            }
            if (pane instanceof ViewGroup && ((ViewGroup) pane).getClipToPadding()) {
                ((ViewGroup) pane).setClipToPadding(false);
            }
            if (pane.getPaddingBottom() != paneOwnPadBottom + pad) {
                pane.setPadding(pane.getPaddingLeft(), pane.getPaddingTop(), pane.getPaddingRight(), paneOwnPadBottom + pad);
                Utils.logDebug("Player overlay: episode pane bottom padding " + pad + " px");
            }
        }

        /**
         * Styles the column for the tablet pane (a strip in the page's background color with a divider
         * line on top, as the app's sections, taking its touches) or for the phone page (bare, as
         * before), and colors the page views for the app's theme ({@link PageTheme}): read from the
         * page's "에피소드" title on every update (a span lookup), else from the navigation bar at most
         * every {@link #PORTRAIT_RECHECK_MS}.
         */
        private void styleColumn(boolean side, View title) {
            Boolean fromText = PageTheme.fromText(title);
            boolean dark;
            if (fromText != null) {
                dark = fromText;
            } else if (pageDark != null && pageDarkFromText) {
                dark = pageDark; // A remount without the span yet: keep what the page said.
            } else {
                long now = android.os.SystemClock.uptimeMillis();
                if (pageDark == null || now - themeCheckedAt >= PORTRAIT_RECHECK_MS) {
                    dark = PageTheme.isDark(portraitColumn.getContext());
                    themeCheckedAt = now;
                } else {
                    dark = pageDark;
                }
            }
            if (fromText != null) pageDarkFromText = true;
            if (pageDark == null || pageDark != dark) {
                Utils.logDebug("Player overlay: page theme " + (dark ? "dark" : "light")
                        + (fromText != null ? " (page text)" : " (navigation bar)"));
            }
            boolean recolor = pageDark == null || pageDark != dark;
            boolean relayout = side != columnStyledSide;
            if (side == columnStyledSide && !recolor) return;
            columnStyledSide = side;
            pageDark = dark;
            if (recolor) {
                SeekButtons.restylePage(portraitRow, dark);
                if (bookmarkBar != null) bookmarkBar.setDark(dark);
            }
            if (side) {
                android.graphics.drawable.GradientDrawable fill = new android.graphics.drawable.GradientDrawable();
                fill.setColor(PageTheme.strip(dark));
                android.graphics.drawable.GradientDrawable line = new android.graphics.drawable.GradientDrawable();
                line.setColor(PageTheme.divider(dark));
                android.graphics.drawable.LayerDrawable strip = new android.graphics.drawable.LayerDrawable(
                        new android.graphics.drawable.Drawable[]{line, fill});
                strip.setLayerInset(1, 0, Math.max(1, dp(1)), 0, 0);
                portraitColumn.setBackground(strip);
                if (!relayout) return; // A recolor only: sideFit owns the bottom padding (review theme #3).
                int pad = sidePadding();
                portraitColumn.setPadding(pad, dp(8), pad, dp(8));
                portraitColumn.setGravity(Gravity.CENTER_HORIZONTAL);
                portraitColumn.setClickable(true);
            } else {
                portraitColumn.setBackground(null);
                portraitColumn.setPadding(0, 0, 0, 0);
                portraitColumn.setGravity(Gravity.START);
                portraitColumn.setMinimumWidth(0);
                portraitColumn.setClickable(false);
            }
        }

        /**
         * The tablet page's episode pane: a vertical scroll view right of the player, starting just
         * below a "에피소드" title (tab-4 09: title [2070,68][2533,102], pane [2043,116][2560,1600]).
         * Also remembers the info column below the player ([0,1190][2043,1600]) for the page label.
         */
        private View findSideList(View player) {
            List<View> titles = new ArrayList<>();
            collectTexts(root, PAGE_EPISODES_TITLE, titles);
            int[] playerAt = new int[2];
            player.getLocationInWindow(playerAt);
            int playerRight = playerAt[0] + player.getWidth();
            int playerBottom = playerAt[1] + player.getHeight();
            for (View title : titles) {
                int[] titleAt = new int[2];
                title.getLocationInWindow(titleAt);
                if (titleAt[0] < playerRight - dp(4)) continue;
                int titleBottom = titleAt[1] + title.getHeight();
                // The pane is the title's sibling (or a sibling's descendant), not its ancestor.
                for (ViewParent parent = title.getParent(); parent instanceof ViewGroup && parent != root;
                        parent = parent.getParent()) {
                    View pane = findVerticalScroll((View) parent, playerRight - dp(8), titleBottom - dp(4), titleBottom + dp(40));
                    if (pane == null) continue;
                    portraitTitle = new WeakReference<>(title);
                    portraitScroll = new WeakReference<>(pane);
                    portraitList = new WeakReference<>(pane);
                    sideInfo = new WeakReference<>(findVerticalScroll(root, playerAt[0] - dp(8),
                            playerBottom - dp(8), playerBottom + dp(8)));
                    return pane;
                }
            }
            portraitList = new WeakReference<>(null);
            return null;
        }

        /** A shown vertical scroll view whose left is at or after minLeft and whose top is within [minTop, maxTop]. */
        private View findVerticalScroll(View view, int minLeft, int minTop, int maxTop) {
            if (view == layer || view.getVisibility() != View.VISIBLE) return null;
            if (view instanceof android.widget.ScrollView && view.isShown()) {
                int[] at = new int[2];
                view.getLocationInWindow(at);
                if (at[0] >= minLeft && at[1] >= minTop && at[1] <= maxTop) return view;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    View hit = findVerticalScroll(group.getChildAt(i), minLeft, minTop, maxTop);
                    if (hit != null) return hit;
                }
            }
            return null;
        }

        /** Logs why the portrait row is hidden, once per reason (null: no log). Returns false. */
        private boolean portraitHidden(String reason) {
            if (reason != null && !reason.equals(portraitHidReason)) {
                portraitHidReason = reason;
                Utils.logDebug("Player overlay: " + reason);
            }
            return false;
        }

        /**
         * The page's two topmost texts above the "에피소드" header: the work's name and the
         * episode title ("야생의 라스트 보스가 나타났다! 2기 · 14화 …"). Sorted by screen position:
         * React Native's child order is not the drawing order (bm-3: the comment row came first).
         * Null when there are none. Only a readable name for backup files.
         */
        private static String pageLabel(View scroll, View title) {
            int[] titleAt = new int[2];
            title.getLocationInWindow(titleAt);
            return pageLabel(scroll, titleAt[1]);
        }

        /** The two topmost texts of scroll laid out above window y (the tablet info column: all of it). */
        private static String pageLabel(View scroll, int above) {
            List<int[]> places = new ArrayList<>();
            List<String> texts = new ArrayList<>();
            collectPageTexts(scroll, above, places, texts);
            if (texts.isEmpty()) return null;
            Integer[] order = new Integer[texts.size()];
            for (int i = 0; i < order.length; i++) order[i] = i;
            java.util.Arrays.sort(order, (a, b) -> places.get(a)[1] != places.get(b)[1]
                    ? Integer.compare(places.get(a)[1], places.get(b)[1])
                    : Integer.compare(places.get(a)[0], places.get(b)[0]));
            String first = texts.get(order[0]);
            return order.length == 1 ? first : first + " · " + texts.get(order[1]);
        }

        /** Texts laid out above window y, with their window positions; at most 200. */
        private static void collectPageTexts(View view, int above, List<int[]> places, List<String> out) {
            if (out.size() >= 200 || view.getVisibility() != View.VISIBLE) return;
            if (view instanceof TextView) {
                CharSequence text = ((TextView) view).getText();
                if (text == null || text.toString().trim().isEmpty()) return;
                int[] at = new int[2];
                view.getLocationInWindow(at);
                if (at[1] < above) {
                    places.add(at);
                    out.add(text.toString().trim());
                }
                return;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount() && out.size() < 200; i++) {
                    collectPageTexts(group.getChildAt(i), above, places, out);
                }
            }
        }

        /** Window positions the portrait placement depends on, to notice scrolling. */
        private int portraitGeometry() {
            View list = portraitList.get();
            int[] at = new int[2];
            if (list != null && list.isAttachedToWindow()) list.getLocationInWindow(at);
            return java.util.Arrays.hashCode(new int[]{at[0], at[1], list == null ? 0 : list.getHeight(),
                    root.getWidth(), root.getHeight()});
        }

        /** A player in this portrait window that spans its width (the player page), or null. */
        private View portraitPlayer() {
            return findPortraitPlayer(root);
        }

        /**
         * The player of the player page, or null: in a portrait window a player that spans its
         * width; in a landscape window (tablet side-by-side page, tab-4 09: player
         * [0,41][2043,1190] of 2560x1600, the episode list in a pane to its right) a player at the
         * window's left edge that is at least half its width but not full screen.
         */
        static View findPortraitPlayer(View root) {
            int width = root.getWidth();
            int height = root.getHeight();
            if (width == 0 || height == 0) return null;
            if (width > height) return findSidePlayer(root, true);
            for (View player : attachedPlayers()) {
                if (player.getRootView() != root || !player.isShown() || player.getHeight() <= 0) continue;
                if (player.getWidth() >= width - 2 && player.getHeight() < height * 0.6f) return player;
            }
            return null;
        }

        /**
         * The tablet page's player in this landscape window, or null. inPlace: only while it is at the
         * window's left edge (not while the app drags it).
         */
        private static View findSidePlayer(View root, boolean inPlace) {
            int width = root.getWidth();
            int height = root.getHeight();
            if (width <= height) return null;
            for (View player : attachedPlayers()) {
                if (player.getRootView() != root || !player.isShown() || player.getHeight() <= 0) continue;
                if (player.getWidth() < width * 0.5f || player.getWidth() >= width * 0.85f
                        || player.getHeight() >= height * 0.85f) continue;
                if (!inPlace) return player;
                int[] at = new int[2];
                player.getLocationInWindow(at);
                if (at[0] <= 2) return player;
            }
            return null;
        }

        /** Whether the player page is the tablet side-by-side layout (a landscape window). */
        private boolean isSideLayout() {
            return root.getWidth() > root.getHeight();
        }

        private boolean isPortraitList(View list) {
            View title = portraitTitle.get();
            View scroll = portraitScroll.get();
            return list.isAttachedToWindow() && list.isShown() && title != null && title.isShown()
                    && scroll != null && scroll.isShown() && title instanceof TextView
                    && PAGE_EPISODES_TITLE.contentEquals(((TextView) title).getText().toString().trim());
        }

        /** The navigation bar / gesture area height at the bottom of the window. The page runs under it. */
        private int bottomInset() {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return 0;
            android.view.WindowInsets insets = root.getRootWindowInsets();
            if (insets == null) return 0;
            int bottom = insets.getSystemWindowInsetBottom();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                bottom = Math.max(bottom, insets.getMandatorySystemGestureInsets().bottom);
            }
            return bottom;
        }

        /**
         * The page's episode list: a horizontal scroll view starting just below a "에피소드" text,
         * both inside the same vertical scroll view (the page), which starts right below the player
         * (not a screen further back in the stack). Remembers the title and the page.
         * Evidence: S8 dump, player [0,0..656], page ScrollView [0,656][1080,2340].
         */
        private View findPortraitList(View player) {
            List<View> titles = new ArrayList<>();
            collectTexts(root, PAGE_EPISODES_TITLE, titles);
            int[] playerAt = new int[2];
            player.getLocationInWindow(playerAt);
            int playerBottom = playerAt[1] + player.getHeight();
            for (View title : titles) {
                View scroll = verticalScrollAncestor(title);
                if (scroll == null) continue;
                int[] scrollAt = new int[2];
                scroll.getLocationInWindow(scrollAt);
                if (Math.abs(scrollAt[1] - playerBottom) > dp(8)) continue;
                int[] titleAt = new int[2];
                title.getLocationInWindow(titleAt);
                int titleBottom = titleAt[1] + title.getHeight();
                View list = findHorizontalList(scroll, titleAt[0], titleBottom, titleBottom + dp(40));
                if (list != null) {
                    portraitTitle = new WeakReference<>(title);
                    portraitScroll = new WeakReference<>(scroll);
                    portraitList = new WeakReference<>(list);
                    return list;
                }
            }
            portraitList = new WeakReference<>(null);
            return null;
        }

        private void collectTexts(View view, String expected, List<View> out) {
            if (view == layer || view.getVisibility() != View.VISIBLE) return;
            if (view instanceof TextView) {
                CharSequence text = ((TextView) view).getText();
                if (text != null && expected.contentEquals(text.toString().trim()) && view.isShown()) out.add(view);
                return;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) collectTexts(group.getChildAt(i), expected, out);
            }
        }

        private static View verticalScrollAncestor(View view) {
            ViewParent parent = view.getParent();
            while (parent instanceof View) {
                if (parent instanceof android.widget.ScrollView) return (View) parent;
                parent = parent.getParent();
            }
            return null;
        }

        /** A shown horizontal scroll view whose top is within [minTop, maxTop] and that starts at or before x. */
        private View findHorizontalList(View view, int x, int minTop, int maxTop) {
            if (view.getVisibility() != View.VISIBLE) return null;
            if (view instanceof android.widget.HorizontalScrollView && view.isShown()) {
                int[] at = new int[2];
                view.getLocationInWindow(at);
                if (at[1] >= minTop && at[1] <= maxTop && at[0] <= x) return view;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    View hit = findHorizontalList(group.getChildAt(i), x, minTop, maxTop);
                    if (hit != null) return hit;
                }
            }
            return null;
        }

        /**
         * Whether page content other than the list is drawn within rect {left, top, right, bottom}
         * (window): text, images, clickable views and childless views with a background. Containers
         * that only paint the page background do not count.
         */
        private boolean isOccupied(View scroll, View list, int[] rect) {
            int[] at = new int[2];
            scroll.getLocationInWindow(at);
            // getLocationInWindow includes the scroll view's own translation; occupies() adds it again.
            return occupies(scroll, list, at[0] - scroll.getLeft() - scroll.getTranslationX(),
                    at[1] - scroll.getTop() - scroll.getTranslationY(), rect, true);
        }

        /** (parentX, parentY): window position of view's parent content origin. */
        private boolean occupies(View view, View list, float parentX, float parentY, int[] rect, boolean isRoot) {
            if (view == list || view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0.01f) return false;
            float x = parentX + view.getLeft() + view.getTranslationX();
            float y = parentY + view.getTop() + view.getTranslationY();
            if (x >= rect[2] || y >= rect[3] || x + view.getWidth() <= rect[0] || y + view.getHeight() <= rect[1]) {
                return false;
            }
            boolean group = view instanceof ViewGroup && ((ViewGroup) view).getChildCount() > 0;
            if (!isRoot) {
                if (view instanceof TextView && hasAnyText(view, 0)) return true;
                if (view instanceof android.widget.ImageView && ((android.widget.ImageView) view).getDrawable() != null) return true;
                if (view.isClickable()) return true;
                if (!group && paints(view)) return true;
            }
            if (group) {
                ViewGroup g = (ViewGroup) view;
                float childX = x - view.getScrollX();
                float childY = y - view.getScrollY();
                for (int i = 0; i < g.getChildCount(); i++) {
                    if (occupies(g.getChildAt(i), list, childX, childY, rect, false)) return true;
                }
            }
            return false;
        }

        /**
         * Whether the topmost drawn view at window (x, y) is drawn over the page: a comment or
         * "더 보기" sheet (always mounted, slid below the window while closed), the ⋮ drawer's dim
         * (alpha 0 while closed), a dialog. A view drawn before the page (a background block behind
         * the transparent scroll view) does not count.
         */
        /**
         * Whether something is drawn over the page just below the portrait player: the ⋮ sheet's
         * dim, a comment sheet, a dialog (bm-1 D1: the bookmark button stayed over the ⋮ sheet).
         */
        boolean isPageBelowCovered(View player) {
            if (!player.isAttachedToWindow()) return false;
            int[] at = new int[2];
            player.getLocationInWindow(at);
            int y = at[1] + player.getHeight() + dp(24);
            if (y >= root.getHeight()) return false;
            if (isSideLayout()) {
                // Tablet: the info column below the video (the pane beside it is replaced by comments).
                View info = portraitSide ? sideInfo.get() : null;
                if (info == null || !info.isAttachedToWindow()) return false;
                int width = player.getWidth();
                return isCovered(info, at[0] + width / 4, y) || isCovered(info, at[0] + width * 3 / 4, y);
            }
            View scroll = portraitScroll.get();
            if (scroll == null || !scroll.isAttachedToWindow()) return false;
            int width = root.getWidth();
            return isCovered(scroll, width / 4, y) || isCovered(scroll, width * 3 / 4, y);
        }

        /**
         * Whether something (the ⋮ sheet or drawer, their dim, a dialog) is drawn over most of the view.
         * Static: the overlay itself exists only with the patches that add something to it.
         */
        static boolean isViewCovered(View root, View view) {
            if (!view.isAttachedToWindow() || view.getWidth() == 0) return false;
            int[] at = new int[2];
            view.getLocationInWindow(at);
            int y = at[1] + view.getHeight() / 2;
            return isCovered(root, view, at[0] + view.getWidth() / 4, y)
                    && isCovered(root, view, at[0] + view.getWidth() * 3 / 4, y);
        }

        private boolean isCovered(View page, int x, int y) {
            return isCovered(root, page, x, y);
        }

        private static boolean isCovered(View root, View page, int x, int y) {
            View hit = hitTest(root, root, x, y, 0, 0);
            if (hit == null || isDescendant(hit, page) || isDescendant(page, hit)) return false;
            // Lowest common ancestor and the two branches below it.
            View pageBranch = page;
            for (ViewParent parent = page.getParent(); parent instanceof ViewGroup; parent = parent.getParent()) {
                ViewGroup group = (ViewGroup) parent;
                View hitBranch = branchUnder(hit, group);
                if (hitBranch != null) {
                    return drawingPosition(group, hitBranch) > drawingPosition(group, pageBranch);
                }
                pageBranch = group;
            }
            return true;
        }

        /** The views drawn over {@code view}: at each level up, what its parent draws after it. */
        static List<View> branchesAbove(View view) {
            List<View> result = new ArrayList<>();
            View branch = view;
            for (ViewParent parent = view.getParent(); parent instanceof ViewGroup; parent = parent.getParent()) {
                ViewGroup group = (ViewGroup) parent;
                boolean above = false;
                for (int index : drawingOrder(group)) {
                    View child = group.getChildAt(index);
                    if (above) result.add(child);
                    if (child == branch) above = true;
                }
                branch = group;
            }
            return result;
        }

        /** The child of group that contains view, or null if view is not inside group. */
        private static View branchUnder(View view, ViewGroup group) {
            View current = view;
            while (current != null) {
                ViewParent parent = current.getParent();
                if (parent == group) return current;
                current = parent instanceof View ? (View) parent : null;
            }
            return null;
        }

        /** Position of child in group's drawing order. */
        private static int drawingPosition(ViewGroup group, View child) {
            int index = group.indexOfChild(child);
            int[] order = drawingOrder(group);
            for (int position = 0; position < order.length; position++) {
                if (order[position] == index) return position;
            }
            return index;
        }

        /**
         * Child indices in the order the group draws them: by Z (elevation, translationZ) first,
         * then the group's custom drawing order (React Native zIndex), else index order.
         * Some groups' drawing-order overrides throw when custom order is off (ViewPager); then
         * the index order is used.
         */
        private static int[] drawingOrder(ViewGroup group) {
            int count = group.getChildCount();
            Integer[] order = new Integer[count];
            for (int i = 0; i < count; i++) order[i] = i;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    for (int position = 0; position < count; position++) {
                        int index = group.getChildDrawingOrder(position);
                        if (index < 0 || index >= count) throw new IllegalStateException("bad order");
                        order[position] = index;
                    }
                } catch (Throwable ex) {
                    for (int i = 0; i < count; i++) order[i] = i;
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                // Stable sort keeps the drawing order among equal Z.
                java.util.Arrays.sort(order, (a, b) -> Float.compare(group.getChildAt(a).getZ(), group.getChildAt(b).getZ()));
            }
            int[] result = new int[count];
            for (int i = 0; i < count; i++) result[i] = order[i];
            return result;
        }

        /** The topmost view that paints something at window (x, y); (parentX, parentY) as in occupies. */
        private static View hitTest(View root, View view, int x, int y, float parentX, float parentY) {
            if (view.getTag() instanceof Host || view.getTag() instanceof BookmarkFloat.Host || view.getTag() instanceof FullScreenChat.Host
                    || view.getTag() instanceof ClipboardHost || view.getTag() instanceof CommentTimestamps.Host || view.getTag() instanceof LevelOverlay.Host
                    || view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0.01f) return null;
            float left = view == root ? 0 : parentX + view.getLeft() + view.getTranslationX();
            float top = view == root ? 0 : parentY + view.getTop() + view.getTranslationY();
            if (x < left || y < top || x >= left + view.getWidth() || y >= top + view.getHeight()) return null;
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                float childX = left - view.getScrollX();
                float childY = top - view.getScrollY();
                int[] order = drawingOrder(group);
                for (int position = order.length - 1; position >= 0; position--) {
                    View hit = hitTest(root, group.getChildAt(order[position]), x, y, childX, childY);
                    if (hit != null) return hit;
                }
            }
            return paints(view) || (view instanceof TextView && hasAnyText(view, 0)) ? view : null;
        }

        private static boolean paints(View view) {
            android.graphics.drawable.Drawable background = view.getBackground();
            if (background != null && background.getOpacity() != android.graphics.PixelFormat.TRANSPARENT) return true;
            if (view instanceof android.widget.ImageView) return ((android.widget.ImageView) view).getDrawable() != null;
            return view instanceof android.view.SurfaceView || view instanceof android.view.TextureView;
        }

        /** Whether view is ancestor itself or inside it. */
        private static boolean isDescendant(View view, View ancestor) {
            View current = view;
            while (current != null) {
                if (current == ancestor) return true;
                ViewParent parent = current.getParent();
                current = parent instanceof View ? (View) parent : null;
            }
            return false;
        }

        /**
         * The free part of the anchor's line for the right row, in window x: {last right, end}.
         * The end is the left edge of the full screen button: an icon button (no text) at least
         * 32dp wide that ends at the player's right edge. Without one, its usual room stays free.
         * Recomputed when the anchor changes and at most once a second otherwise (the scan covers
         * the window).
         */
        private int[] lineBounds(View player, View found, int[] playerAt, int[] anchorAt) {
            long now = android.os.SystemClock.uptimeMillis();
            int geometry = java.util.Arrays.hashCode(new int[]{playerAt[0], playerAt[1], player.getWidth(), anchorAt[0], anchorAt[1]});
            if (lineAnchor.get() == found && lineGeometry == geometry && now - lineAt < 1000 && lineCache != null) {
                return lineCache;
            }
            // (A result without the full screen button is not kept: the controller may be mid fade-in.)
            int top = anchorAt[1];
            int bottom = anchorAt[1] + found.getHeight();
            int playerRight = playerAt[0] + player.getWidth();
            List<int[]> line = new ArrayList<>();
            List<View> views = new ArrayList<>();
            collectLine(root, top, bottom, line, views);
            // While a navigation bar stays on the right, the app leaves its width free a second time inside
            // the player that already ends at the bar (button at 1584..1696 of a player to 1808).
            int inset = root.getWidth() - barFreeArea(root).right;
            int end = playerRight - inset - dp(56);
            int[] fullScreen = null;
            View fullScreenView = null;
            for (int i = 0; i < line.size(); i++) {
                int[] item = line.get(i);
                boolean icon = item[2] == 0 && item[1] - item[0] >= dp(32) && item[1] >= playerRight - inset - dp(24);
                if (icon && (fullScreen == null || item[1] - item[0] > fullScreen[1] - fullScreen[0])) {
                    fullScreen = item;
                    fullScreenView = views.get(i);
                }
            }
            if (fullScreen != null) end = fullScreen[0];
            int lastRight = anchorAt[0] + found.getWidth();
            for (int[] item : line) {
                if (item[2] == 1 && item[1] <= end && item[1] > lastRight) lastRight = item[1];
            }
            lastRight = Math.max(lastRight, rowRight(found, end));
            int[] result = {lastRight, end};
            if (lineCache == null || lineCache[0] != result[0] || lineCache[1] != result[1]) {
                Utils.logDebug("Player overlay: right row room " + result[0] + ".." + result[1]
                        + (fullScreen == null ? " (no full screen button)" : ""));
            }
            lineAnchor = new WeakReference<>(fullScreen != null ? found : null);
            lineAt = now;
            lineGeometry = geometry;
            lineCache = result;
            lineIcon = new WeakReference<>(fullScreenView);
            lineIconX = end;
            return result;
        }

        /**
         * The top bar's free part for the top row, in window coordinates: {start, end, center y}.
         * The end is the left edge of the leftmost icon button (no text, 20 to 64dp wide) in the
         * right half of the player's top fifth: the lock, or cast when it is shown; the center is
         * that icon's. The start is the right edge of anything else on that line left of it (the
         * title, the close button). The drawer's own X is not counted. Null without such an icon
         * (not kept: the controller may be mid fade-in); otherwise kept for a second.
         * The icons are exactly 24dp in 3.124.0; in 3.126.0 the clickable boxes are 48x26dp (close: 56dp,
         * cast: 24dp). RN snaps each edge to the pixel grid, so at a density where
         * 24dp is not whole pixels one can come out a pixel narrower: hence 20dp, not 24.
         * Evidence: device dumps sub-1 02-row (lock 2156..2204, ⋮ 2260..2308, title ..510).
         */
        private int[] topBounds(View player, int[] playerAt) {
            long now = android.os.SystemClock.uptimeMillis();
            int geometry = java.util.Arrays.hashCode(new int[]{playerAt[0], playerAt[1], player.getWidth(), player.getHeight()});
            View measured = topIcon.get();
            if (topGeometry == geometry && now - topAt < 1000 && topCache != null
                    && measured != null && measured.isAttachedToWindow()) return topCache;
            int bandTop = playerAt[1];
            int bandBottom = playerAt[1] + player.getHeight() / 5;
            int middle = playerAt[0] + player.getWidth() / 2;
            List<int[]> items = new ArrayList<>();
            List<View> views = new ArrayList<>();
            collectTop(root, AppMenu.drawerPanel(root), bandTop, bandBottom, items, views);
            int[] icon = null;
            View iconView = null;
            for (int i = 0; i < items.size(); i++) {
                int[] item = items.get(i);
                int width = item[1] - item[0];
                boolean isIcon = item[4] == 0 && width >= dp(20) && width <= dp(64) && (item[0] + item[1]) / 2 > middle
                        // While the live stream loads its controls are not mounted; the page behind is.
                        && (!live || isDrawnOver(views.get(i), player));
                if (isIcon && (icon == null || item[0] < icon[0])) {
                    icon = item;
                    iconView = views.get(i);
                }
            }
            if (icon == null) {
                if (!topMissing) Utils.logDebug("Player overlay: no top bar icons");
                topMissing = true;
                topCache = null;
                topAt = 0;
                return null;
            }
            int centerY = (icon[2] + icon[3]) / 2;
            int start = playerAt[0];
            // The app keeps its hold-to-speed label ("2배") mounted, faded out, at the top center: its
            // place is free. While the bar itself fades in, it is told by its place (isBoostLabel):
            // counted as taken, the row started on the line below and jumped up (review). Measured again
            // once the bar is shown.
            topFaded = effectiveAlpha(iconView) <= 0.5f;
            for (int i = 0; i < items.size(); i++) {
                int[] item = items.get(i);
                // The premiere's title view is as wide as the bar allows, however short the title is
                // (158..2182 with the ⋮ at 2219, chat-probe tree-full).
                int right = onAir ? drawnRight(views.get(i), item) : item[1];
                if (item[1] <= icon[0] && item[2] <= centerY && item[3] >= centerY && right > start
                        && (topFaded ? !isBoostLabel(item, middle) : effectiveAlpha(views.get(i)) > 0.01f)) start = right;
            }
            topMissing = false;
            // The line below, for a row that does not fit beside the title: up to the right edge of the
            // last icon ("⋮"), from the last thing the app shows on that line.
            int barRight = icon[1];
            int below = icon[3];
            int belowBottom = below + topRight.getMeasuredHeight();
            int belowStart = playerAt[0];
            for (int i = 0; i < items.size(); i++) {
                int[] item = items.get(i);
                if (item[0] >= icon[0] && item[2] <= centerY && item[3] >= centerY
                        && item[1] <= playerAt[0] + player.getWidth()) {
                    barRight = Math.max(barRight, item[1]);
                } else if (item[2] >= centerY && item[2] < belowBottom && item[3] > below && item[1] > belowStart
                        && (topFaded ? !isBoostLabel(item, middle) : effectiveAlpha(views.get(i)) > 0.01f)) {
                    belowStart = item[1];
                }
            }
            int[] result = {start, icon[0], centerY, barRight, below, belowStart};
            if (topCache == null || !java.util.Arrays.equals(topCache, result)) {
                Utils.logDebug("Player overlay: top row room " + result[0] + ".." + result[1] + " at y " + result[2]);
            }
            topAt = now;
            topGeometry = geometry;
            topCache = result;
            topIcon = new WeakReference<>(iconView);
            topIconAt[0] = icon[0];
            topIconAt[1] = icon[2];
            return result;
        }

        /** Window x where the text of a text view ends; the right edge of any other view. */
        private static int drawnRight(View view, int[] item) {
            android.text.Layout text = view instanceof TextView ? ((TextView) view).getLayout() : null;
            if (text == null) return item[1];
            float right = 0;
            for (int line = 0; line < text.getLineCount(); line++) right = Math.max(right, text.getLineRight(line));
            return Math.min(item[1], item[0] + ((TextView) view).getCompoundPaddingLeft() + (int) Math.ceil(right));
        }

        /** Whether the view is drawn after the player: in it, or in a later branch of their common ancestor. */
        private static boolean isDrawnOver(View view, View player) {
            for (View branch = view; branch.getParent() instanceof ViewGroup; branch = (View) branch.getParent()) {
                ViewGroup parent = (ViewGroup) branch.getParent();
                if (parent == player) return true;
                View other = player;
                while (other.getParent() instanceof View && other.getParent() != parent) other = (View) other.getParent();
                if (other.getParent() == parent) return parent.indexOfChild(branch) > parent.indexOfChild(other);
            }
            return false;
        }

        /** A narrow item at the player's center: the title is wide there, or ends far left of it. */
        private boolean isBoostLabel(int[] item, int middle) {
            return item[1] - item[0] < dp(80) && Math.abs((item[0] + item[1]) / 2 - middle) < dp(60);
        }

        /**
         * Window {left, right, top, bottom, hasText} of clickable views and text views on screen
         * (not ours, not in {@code skip}) centered within [bandTop, bandBottom], and the views.
         */
        private void collectTop(View view, View skip, int bandTop, int bandBottom, List<int[]> out,
                List<View> views) {
            // Another overlay's button may lie in the band: it is not one of the app's icons.
            if (view == skip || isPatchLayer(view) || view.getVisibility() != View.VISIBLE) return;
            // Full screen chat keeps the app's chat list mounted with no height below the premiere. The
            // list is inverted, so its undrawn rows lie over the top bar by their window positions.
            if (onAir && view instanceof android.widget.ScrollView && view.getHeight() == 0) return;
            boolean text = view instanceof TextView && hasAnyText(view, 0);
            if ((view.isClickable() || text) && view.getWidth() > 0) {
                int[] at = new int[2];
                view.getLocationInWindow(at);
                int center = at[1] + view.getHeight() / 2;
                android.graphics.Rect visible = new android.graphics.Rect();
                if (center >= bandTop && center <= bandBottom && view.isShown() && view.getGlobalVisibleRect(visible)) {
                    out.add(new int[]{at[0], at[0] + view.getWidth(), at[1], at[1] + view.getHeight(),
                            text || hasAnyText(view, 3) ? 1 : 0});
                    views.add(view);
                }
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    collectTop(group.getChildAt(i), skip, bandTop, bandBottom, out, views);
                }
            }
        }

        /**
         * Window {left, right, hasText} of clickable views on screen (not ours) centered within
         * [top, bottom].
         */
        /**
         * The right edge of the anchor row's drawn labelled buttons ending at or before end, or
         * MIN_VALUE. collectLine counts clickable views only, but "다음 화" is not clickable on a
         * title's last episode; it was covered by "모먼트" further right until "모먼트" could be hidden
         * (bottom-2: room 1086..2244 with "다음 화" at 1086..1278). A button scaled to nothing
         * (hidden by BottomButtons), or inside one, does not count.
         */
        private static int rowRight(View anchor, int end) {
            ViewParent parent = anchor.getParent();
            if (!(parent instanceof ViewGroup)) return Integer.MIN_VALUE;
            ViewGroup row = (ViewGroup) parent;
            int right = Integer.MIN_VALUE;
            int[] at = new int[2];
            for (int i = 0; i < row.getChildCount(); i++) {
                View button = labelledIn(row.getChildAt(i), 2);
                if (button == null || !button.isShown()) continue;
                button.getLocationInWindow(at);
                int buttonRight = at[0] + button.getWidth();
                if (buttonRight <= end) right = Math.max(right, buttonRight);
            }
            return right;
        }

        /** The view or a descendant (depth levels) with a text child; null if it or a step is scaled to nothing. */
        private static View labelledIn(View view, int depth) {
            if (view.getScaleX() == 0f || view.getScaleY() == 0f) return null;
            if (!(view instanceof ViewGroup)) return null;
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (group.getChildAt(i) instanceof TextView && hasAnyText(group.getChildAt(i), 0)) return view;
            }
            if (depth == 0) return null;
            for (int i = 0; i < group.getChildCount(); i++) {
                View hit = labelledIn(group.getChildAt(i), depth - 1);
                if (hit != null) return hit;
            }
            return null;
        }

        private void collectLine(View view, int top, int bottom, List<int[]> out, List<View> views) {
            if (isPatchLayer(view) || view.getVisibility() != View.VISIBLE) return;
            // A view scaled to nothing (a button hidden by BottomButtons) is neither drawn nor
            // touched (RN skips a child whose transform cannot be inverted): its place is free.
            if (view.getScaleX() == 0f || view.getScaleY() == 0f) return;
            if (view.isClickable() && view.getWidth() > 0) {
                int[] at = new int[2];
                view.getLocationInWindow(at);
                int center = at[1] + view.getHeight() / 2;
                // Not by alpha: the controller fades in, and its buttons count while it does.
                android.graphics.Rect visible = new android.graphics.Rect();
                if (center >= top && center <= bottom && view.isShown() && view.getGlobalVisibleRect(visible)) {
                    out.add(new int[]{at[0], at[0] + view.getWidth(), hasAnyText(view, 3) ? 1 : 0});
                    views.add(view);
                }
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    collectLine(group.getChildAt(i), top, bottom, out, views);
                }
            }
        }

        private float effectiveAlpha(View view) {
            float alpha = 1f;
            View current = view;
            while (current != null && current != content) {
                alpha *= current.getAlpha();
                ViewParent parent = current.getParent();
                current = parent instanceof View ? (View) parent : null;
            }
            return alpha;
        }

        private boolean isInPictureInPicture() {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false;
            Activity activity = activityOf(content.getContext());
            return activity != null && activity.isInPictureInPictureMode();
        }

        private int dp(float value) {
            return Math.round(value * content.getResources().getDisplayMetrics().density);
        }
    }

    /**
     * The overlay layer. While the controller is faded out (it can stay mounted at opacity 0),
     * the buttons are invisible and must not take touches meant for the video.
     */
    private static final class TouchGateLayout extends FrameLayout {
        TouchGateLayout(Context context) {
            super(context);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            if (getAlpha() < 0.5f) return false;
            return super.dispatchTouchEvent(event);
        }
    }

    /**
     * Whether layer should be brought to the front: a view other than one of the patch overlays
     * is above it. Two overlays never swap places (each swap is a layout pass for both).
     */
    public static boolean needsFront(ViewGroup content, View layer) {
        for (int i = content.getChildCount() - 1; i >= 0; i--) {
            View child = content.getChildAt(i);
            if (child == layer) return false;
            if (!isPatchLayer(child)) return true;
        }
        return false;
    }

    /** Whether view is the layer of one of the patch overlays, which are tagged with their host. */
    private static boolean isPatchLayer(View view) {
        Object tag = view.getTag();
        return tag != null && tag.getClass().getName().startsWith("app.laftel.extension.");
    }

    static Activity activityOf(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) return (Activity) current;
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }
}
