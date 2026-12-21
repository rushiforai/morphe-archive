package app.southstar21.extension.instagram.look;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.content.res.ColorStateList;
import android.graphics.BlendMode;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Log;
import android.util.LongSparseArray;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import app.southstar21.extension.instagram.Health;

/**
 * Look's post shapes: rounded media, posts as cards, and the rows that draw the glow.
 *
 * Instagram's feed is one list row per part of a post: an optional header row, the media row
 * (which holds the header itself when there is no header row), the buttons and caption row, then
 * a thin spacer. Most rows are Litho views that mount their content late (at layout, or while
 * they scroll in), so a row is looked at when the list adds it, when it is laid out, and when
 * Litho mounts one of the views that tell what it is. Never while it is drawn. Anything that goes
 * wrong is logged once and puts the rows back the way Instagram drew them.
 *
 * Nothing here changes a row's size or margins: a Litho row measured at another width than the
 * one its layout was made for lays itself out again and again. A card is drawn inset in the row's
 * background, and the media is clipped by an outline inset by the same amount, so the picture
 * loses a few pixels at each side instead of shrinking. The glow is drawn by the same background
 * as the card, in the row above and the row below the media, so the two never fight over a row.
 */
public final class PostShapes {
    private PostShapes() {
    }

    private static final String TAG = "southstar21/Look";
    /** Where it records that it stopped working. */
    private static final Health.Feature FEATURE = Health.feature("Look", "Rounded posts and cards");

    /** A card's inset from the screen's sides, small so Instagram's content keeps its room in the card. */
    static final int SIDE_INSET_DP = 4;
    private static final int MIN_CARD_RADIUS_DP = 12;
    /** Space above a card that starts right under another one, without Instagram's spacer row. */
    private static final int CARD_GAP_DP = 6;
    private static final int MAX_TILE_RADIUS_DP = 8;
    /** A Litho row with nothing mounted and lower than this is a spacer. */
    private static final int SPACER_DP = 40;
    /**
     * Light mode: a card is the page this much darker, so it shows on a white, paper or tinted
     * page. That keeps it lighter than Instagram's secondary background, which Look keeps text
     * readable on, and lighter than its gray buttons (Follow), so they still stand out on it.
     */
    private static final float LIGHT_CARD_SHADE = 0.985f;
    /** The light card's edge when the theme has no separator color. */
    private static final int LIGHT_CARD_LINE = 0xFFDBDFE4;

    private static final int ROLE_UNKNOWN = -1;
    private static final int ROLE_OTHER = 0;
    private static final int ROLE_MEDIA = 1;
    private static final int ROLE_BUTTONS = 2;
    private static final int ROLE_TEXT = 3;
    private static final int ROLE_HEADER = 4;
    /** No row there: the list ends, or that part of it is not laid out. */
    private static final int ROLE_NONE = -2;

    private static final int EDGE_NONE = 0;
    private static final int EDGE_ABOVE = 1;
    private static final int EDGE_BELOW = 2;

    private static final String MAIN_FEED = "com.instagram.common.ui.widget.recyclerview.MainFeedRecyclerView";
    private static final String GRID_BUTTON = "com.instagram.igds.components.imagebutton.IgMultiImageButton";
    private static final String VIDEO_TILE = "com.instagram.discovery.ui.FixedAspectRatioVideoLayout";
    private static final String ZOOM_CONTAINER = "ZoomableViewContainer";

    private static final class RowState {
        int role = ROLE_UNKNOWN;
        /** The row's child count when it was last looked at. */
        int children = -1;
        /** Whether the row ended a card when it was last styled. */
        boolean bottom;
        /** Styled while the row below it was missing: looked at again once the list settles. */
        boolean unsettled;
        /** A header row's media row, when it was last styled. Weak, rows are recycled. */
        WeakReference<View> mediaBelow;
        RowBackground background;
        Drawable originalBackground;
        boolean outlined;
        /** The row or its media view. Weak: the row is the key of STATES. */
        WeakReference<View> roundedView;
        ViewOutlineProvider originalProvider;
        boolean originalClip;
    }

    /** A grid tile's own outline, to put back. */
    private static final class TileState {
        final ViewOutlineProvider provider;
        final boolean clip;

        TileState(ViewOutlineProvider provider, boolean clip) {
            this.provider = provider;
            this.clip = clip;
        }
    }

    private static final Map<View, RowState> STATES = new WeakHashMap<>();
    private static final Map<View, TileState> TILES = new WeakHashMap<>();
    /** Every list rows were added to, and whether it is a feed (it showed a post's buttons row). */
    private static final Map<ViewParent, Boolean> LISTS = new WeakHashMap<>();
    private static final LongSparseArray<ViewOutlineProvider> PROVIDERS = new LongSparseArray<>();
    /** Per list, the check that runs once its layout or scroll is over. */
    private static final Map<ViewParent, Settle> SETTLES = new WeakHashMap<>();
    /** Per view class: whether it is a list or pager of its own, which searches don't go into. */
    private static final Map<Class<?>, Boolean> NESTED = new HashMap<>();

    private static boolean read;
    private static boolean on;
    private static boolean failed;
    private static int cornersDp;
    private static boolean cards;
    private static boolean glow;
    /** Set while clipMedia sets its own outline, which the outline hooks let through. */
    private static boolean applying;

    private static boolean idsResolved;
    private static int idVideoContainer;
    private static int idZoomable;
    private static int idPhoto;
    private static int idMediaGroup;
    private static int idButtons;
    private static int idHeader;
    private static int idText;
    private static int idGridCard;
    private static int idTileContainer;
    private static int idTilePreview;
    private static int idGridRow;
    private static int attrElevated;
    private static int attrSecondary;
    private static int attrPrimary;
    private static int attrSeparator;

    private static int cardColor;
    private static int cardLine;
    private static int cardColorMode = -1;
    private static int pageColor;
    private static int pageColorMode = -1;

    /** 0 not read yet, 1 Instagram's line limit, 2 one line. */
    private static volatile int headerNameMode;

    /**
     * Hook: the line limit of a feed post header's name, as Instagram builds it (any thread, once
     * per build). Instagram lets a long name take two lines, which pushes the line under it
     * (Suggested for you, the place) down onto the media; with cards that reads as text over the
     * picture. With cards or a Look font (most are wider than Instagram's) the name keeps to one
     * line and ends in an ellipsis instead.
     */
    public static int headerNameLines(int lines) {
        if (lines <= 1) return lines;
        int m = headerNameMode;
        if (m == 0) {
            m = 1;
            try {
                if (LookEngine.supported() && LookPatch.SETTINGS.isActive()
                        && (LookSettings.postCards() || FontApply.base != null)) {
                    m = 2;
                }
            } catch (Throwable t) {
                Log.w(TAG, "Post header names left as they are: " + t);
            }
            headerNameMode = m;
        }
        return m == 2 ? 1 : lines;
    }

    /**
     * Whether Look draws the feed's rows inset from the screen's sides (cards or rounded media), for
     * the edge blur under the bars. Read once; false with Look off.
     */
    public static boolean insetRows() {
        try {
            if (!read) readSettings();
            return !failed && (cards || cornersDp > 0);
        } catch (Throwable t) {
            return false;
        }
    }

    private static void readSettings() {
        read = true;
        try {
            if (!LookEngine.supported() || !LookPatch.SETTINGS.isActive()) return;
            cornersDp = LookSettings.postCorners();
            cards = LookSettings.postCards();
            glow = PostGlow.enabled();
            on = cornersDp > 0 || cards || glow;
        } catch (Throwable t) {
            fail(t);
        }
    }

    private static void fail(Throwable t) {
        if (failed) return;
        Health.report(FEATURE, t);
        failed = true;
        on = false;
        // Put back every row and tile that was changed, so none stays half styled.
        for (View row : new ArrayList<>(STATES.keySet())) {
            RowState s = STATES.get(row);
            if (s == null) continue;
            try {
                uninstall(row, s);
                unround(s);
            } catch (Throwable ignored) {
            }
        }
        for (View tile : new ArrayList<>(TILES.keySet())) {
            TileState s = TILES.get(tile);
            if (s == null) continue;
            try {
                tile.setOutlineProvider(s.provider);
                tile.setClipToOutline(s.clip);
            } catch (Throwable ignored) {
            }
        }
        STATES.clear();
        TILES.clear();
    }

    private static boolean ready(View view) {
        if (failed) return false;
        if (!read) readSettings();
        if (!on) return false;
        if (!idsResolved) resolveIds(view.getContext());
        if (glow) GlowVideo.kick();
        return true;
    }

    /** Whether [p] is a list that rows were added to. */
    static boolean isList(ViewParent p) {
        return p != null && LISTS.containsKey(p);
    }

    /** Hook: RecyclerView.onViewAdded, a row was added to a list. Its content may still be mounting. */
    public static void onRow(View list, View row) {
        try {
            if (row == null || !(list instanceof ViewGroup) || !ready(row)) return;
            if (!LISTS.containsKey(list)) addList((ViewParent) list);
            if (cornersDp >= 3) roundTiles(row);
            update((ViewGroup) list, row, false, true);
        } catch (Throwable t) {
            fail(t);
        }
    }

    /** Hook: the end of onLayout of a Litho row of a list, after it mounted its content. */
    public static void onRowLayout(View row) {
        try {
            if (!ready(row)) return;
            ViewParent p = row.getParent();
            if (!(p instanceof ViewGroup)) return;
            if (!LISTS.containsKey(p)) addList(p);
            update((ViewGroup) p, row, true, false);
        } catch (Throwable t) {
            fail(t);
        }
    }

    /** Hook: ComponentHost.onViewAdded, Litho mounted [child]. Only the views that tell a row apart count. */
    public static void onMount(View host, View child) {
        if (failed || child == null) return;
        int id = child.getId();
        if (id == View.NO_ID) return;
        ReelGlow.onMount(child, id);
        try {
            if (!ready(child)) return;
            if (id != idVideoContainer && id != idPhoto && id != idZoomable && id != idButtons && id != idHeader
                    && id != idText) return;
            View row = host;
            while (true) {
                ViewParent p = row.getParent();
                if (!(p instanceof View)) return;
                if (isList(p)) {
                    update((ViewGroup) p, row, false, true);
                    return;
                }
                row = (View) p;
            }
        } catch (Throwable t) {
            fail(t);
        }
    }

    /**
     * Hook: ComponentHost.setOutlineProvider. Some posts give their row an outline of their own,
     * which Litho takes off and sets again each time the post renders again, with no layout and
     * nothing mounted that onMount would see. On a row we clip, ours stays and Instagram's is kept
     * to put back.
     */
    public static ViewOutlineProvider outlineProvider(View view, ViewOutlineProvider provider) {
        try {
            RowState s = clipped(view);
            if (s == null || PROVIDERS.indexOfValue(provider) >= 0) return provider;
            s.originalProvider = provider;
            ViewOutlineProvider current = view.getOutlineProvider();
            return PROVIDERS.indexOfValue(current) >= 0 ? current : provider;
        } catch (Throwable t) {
            fail(t);
            return provider;
        }
    }

    /** Hook: ComponentHost.setClipToOutline, the same for the clip flag that comes with it. */
    public static boolean clipToOutline(View view, boolean clip) {
        try {
            RowState s = clipped(view);
            if (s == null) return clip;
            s.originalClip = clip;
            return true;
        } catch (Throwable t) {
            fail(t);
            return clip;
        }
    }

    /** The state of [view] if it is a row we clip, else null. */
    private static RowState clipped(View view) {
        if (failed || !on || applying) return null;
        RowState s = STATES.get(view);
        if (s == null || !s.outlined || s.roundedView == null || s.roundedView.get() != view) return null;
        return s;
    }

    /** The home feed is known by its class, other lists become feeds once they show a post. */
    private static void addList(ViewParent list) {
        LISTS.put(list, MAIN_FEED.equals(list.getClass().getName()) ? Boolean.TRUE : Boolean.FALSE);
    }

    private static RowState state(View row) {
        RowState s = STATES.get(row);
        if (s == null) {
            s = new RowState();
            STATES.put(row, s);
        }
        return s;
    }

    private static void resolveIds(Context context) {
        idsResolved = true;
        Resources r = context.getResources();
        String pkg = context.getPackageName();
        idVideoContainer = r.getIdentifier("video_container", "id", pkg);
        idZoomable = r.getIdentifier("zoomable_view_container", "id", pkg);
        idPhoto = r.getIdentifier("row_feed_photo_imageview", "id", pkg);
        idMediaGroup = r.getIdentifier("media_group", "id", pkg);
        idButtons = r.getIdentifier("row_feed_view_group_buttons", "id", pkg);
        idHeader = r.getIdentifier("row_feed_profile_header", "id", pkg);
        idText = r.getIdentifier("row_feed_comment_textview_layout", "id", pkg);
        idGridCard = r.getIdentifier("grid_card_layout_container", "id", pkg);
        idTileContainer = r.getIdentifier("layout_container", "id", pkg);
        idTilePreview = r.getIdentifier("image_preview", "id", pkg);
        idGridRow = r.getIdentifier("media_set_row_content_identifier", "id", pkg);
        attrElevated = r.getIdentifier("igds_color_elevated_background", "attr", pkg);
        attrSecondary = r.getIdentifier("igds_color_secondary_background", "attr", pkg);
        attrPrimary = r.getIdentifier("igds_color_primary_background", "attr", pkg);
        attrSeparator = r.getIdentifier("igds_color_separator", "attr", pkg);
    }

    /** Whether views of this class are lists or pagers of their own (Reels or suggestions in the feed). */
    private static boolean nested(View v) {
        Class<?> c = v.getClass();
        Boolean known = NESTED.get(c);
        if (known != null) return known;
        boolean result = false;
        for (Class<?> k = c; k != null && k != ViewGroup.class; k = k.getSuperclass()) {
            String name = k.getName();
            if (name.equals("androidx.recyclerview.widget.RecyclerView")
                    || name.equals("androidx.viewpager.widget.ViewPager")
                    || name.equals("androidx.viewpager2.widget.ViewPager2")) {
                result = true;
                break;
            }
        }
        NESTED.put(c, result);
        return result;
    }

    /**
     * findViewById that doesn't go into lists or pagers inside the row, so a unit of Reels or
     * suggestions in the feed isn't taken for a post. Instagram's own carousel is not one of them.
     */
    private static View find(View v, int id) {
        if (id == 0) return null;
        if (v.getId() == id) return v;
        if (!(v instanceof ViewGroup) || nested(v)) return null;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0, n = g.getChildCount(); i < n; i++) {
            View found = find(g.getChildAt(i), id);
            if (found != null) return found;
        }
        return null;
    }

    private static boolean has(View row, int id) {
        return find(row, id) != null;
    }

    /** What the row's mounted content says it is, or ROLE_UNKNOWN while nothing is mounted. */
    private static int classify(View row, boolean laidOut) {
        // A video or a photo sits in a Litho host with the video or photo id, a carousel in pages
        // that each hold a zoomable view. Pinch to zoom lifts the media out for a while, the hosts stay.
        if (mediaContainer(row) != null) return ROLE_MEDIA;
        if (has(row, idButtons)) return ROLE_BUTTONS;
        if (has(row, idHeader)) return ROLE_HEADER;
        if (has(row, idText)) return ROLE_TEXT;
        if (row instanceof ViewGroup && ((ViewGroup) row).getChildCount() == 0) {
            // A Litho spacer mounts nothing, and neither does a row that isn't mounted yet.
            if (laidOut && row.getHeight() < dp(row.getContext(), SPACER_DP)) return ROLE_OTHER;
            return ROLE_UNKNOWN;
        }
        return ROLE_OTHER;
    }

    private static View mediaContainer(View row) {
        View v = find(row, idVideoContainer);
        if (v == null) v = find(row, idPhoto);
        if (v == null) v = find(row, idZoomable);
        return v;
    }

    private static int children(View row) {
        return row instanceof ViewGroup ? ((ViewGroup) row).getChildCount() : 0;
    }

    /** [force]: look at the row's content again even if it was already told apart. */
    private static void update(ViewGroup list, View row, boolean laidOut, boolean force) {
        // Only feeds get styled: other lists (Reels, comments, DMs) may hold a media view too.
        // Until a post's buttons row shows up, a list costs one search per row and nothing else.
        if (LISTS.get(list) != Boolean.TRUE) {
            if (!has(row, idButtons)) return;
            LISTS.put(list, Boolean.TRUE);
            for (int i = 0; i < list.getChildCount(); i++) {
                View child = list.getChildAt(i);
                RowState s = state(child);
                s.children = children(child);
                int r = classify(child, true);
                if (r != ROLE_UNKNOWN) s.role = r;
            }
            for (int i = 0; i < list.getChildCount(); i++) restyle(list, i);
            return;
        }
        RowState s = state(row);
        int count = children(row);
        if (force || s.role == ROLE_UNKNOWN || s.children != count) {
            s.children = count;
            int role = classify(row, laidOut);
            if (role != ROLE_UNKNOWN) s.role = role;
        }
        int at = list.indexOfChild(row);
        if (at < 0) return;
        restyle(list, at - 1);
        restyle(list, at);
        restyle(list, at + 1);
    }

    private static int roleAt(ViewGroup list, int index) {
        if (index < 0 || index >= list.getChildCount()) return ROLE_NONE;
        RowState s = STATES.get(list.getChildAt(index));
        return s == null ? ROLE_UNKNOWN : s.role;
    }

    private static boolean member(int role) {
        return role == ROLE_MEDIA || role == ROLE_BUTTONS || role == ROLE_TEXT || role == ROLE_HEADER;
    }

    /**
     * Whether a row of [role] right after a row of [prev] starts a new post. A media row only does
     * when the row above is known and isn't its header: with nothing laid out above it (the list's
     * first row) the header may just have scrolled away.
     */
    private static boolean starts(int role, int prev) {
        return role == ROLE_HEADER
                || role == ROLE_MEDIA && prev != ROLE_HEADER && prev != ROLE_NONE && prev != ROLE_UNKNOWN;
    }

    private static void restyle(ViewGroup list, int index) {
        restyle(list, index, false);
    }

    /** [settled]: the list is done laying out and scrolling, a missing row below means the list ends there. */
    private static void restyle(ViewGroup list, int index, boolean settled) {
        if (index < 0 || index >= list.getChildCount()) return;
        View row = list.getChildAt(index);
        RowState s = STATES.get(row);
        if (s == null) return;
        int role = s.role;
        int prev = roleAt(list, index - 1);
        int next = roleAt(list, index + 1);
        // While the list lays out it takes its rows off and puts them back one by one, top down,
        // and while it scrolls it adds the next row after this one: nothing below the row may
        // only mean the next one isn't there yet. What depends on it stays as it was until the
        // list settles.
        boolean nextMissing = next == ROLE_NONE && !settled;
        s.unsettled = nextMissing;
        if (nextMissing) settleLater(list);
        boolean isMember = member(role);
        Context context = row.getContext();

        // Unknown neighbours are most likely parts of the same post that aren't mounted yet.
        float cardRadius = dp(context, Math.max(cornersDp, MIN_CARD_RADIUS_DP));
        float side = dp(context, SIDE_INSET_DP);
        boolean top = isMember && (starts(role, prev) || !member(prev) && prev != ROLE_NONE && prev != ROLE_UNKNOWN);
        boolean bottom = nextMissing ? s.bottom : isMember && (next == ROLE_NONE
                ? role == ROLE_BUTTONS || role == ROLE_TEXT
                : starts(next, role) || !member(next) && next != ROLE_UNKNOWN);
        s.bottom = bottom;

        int edge = EDGE_NONE;
        View mediaRow = null;
        if (glow && role == ROLE_HEADER && next == ROLE_MEDIA) {
            edge = EDGE_ABOVE;
            mediaRow = list.getChildAt(index + 1);
            if (s.mediaBelow == null || s.mediaBelow.get() != mediaRow) s.mediaBelow = new WeakReference<>(mediaRow);
        } else if (glow && role == ROLE_HEADER && nextMissing && s.mediaBelow != null && s.mediaBelow.get() != null) {
            edge = EDGE_ABOVE;
            mediaRow = s.mediaBelow.get();
        } else if (glow && (role == ROLE_BUTTONS || role == ROLE_TEXT) && prev == ROLE_MEDIA) {
            edge = EDGE_BELOW;
            mediaRow = list.getChildAt(index - 1);
        }

        // The media row gets it too: some have room under the media (the carousel dots).
        boolean card = cards && isMember;
        if (card || edge != EDGE_NONE) {
            // Without cards the light keeps to the rounded media's inset, nothing in the margins.
            float inset = card || cornersDp > 0 ? side : 0;
            // Two cards that touch (no spacer row between them) get a gap, drawn, not laid out.
            float gap = card && top && member(prev) ? dp(context, CARD_GAP_DP) : 0;
            int color = card ? cardColor(context) : 0;
            install(row, s).configure(color, card ? cardLine : 0, inset, card && top ? cardRadius : 0,
                    card && bottom ? cardRadius : 0, gap, edge, mediaRow, dp(context, PostGlow.stripDp()));
        } else {
            idle(row, s);
        }

        if (role == ROLE_MEDIA) {
            // In a card the media only rounds where it starts the card, with the card's corners,
            // and leaves the gap above the card open.
            float gap = top && member(prev) ? dp(context, CARD_GAP_DP) : 0;
            if (cards) clipMedia(row, s, top ? cardRadius : 0, true, side, gap);
            else clipMedia(row, s, dp(context, cornersDp), false, cornersDp > 0 ? side : 0, 0);
        } else {
            unround(s);
        }
    }

    /** Looks at the list's unsettled rows again once its layout or scroll is over. */
    private static void settleLater(ViewGroup list) {
        Settle settle = SETTLES.get(list);
        if (settle == null) {
            settle = new Settle(list);
            SETTLES.put(list, settle);
        }
        if (settle.queued) return;
        settle.queued = true;
        list.post(settle);
    }

    private static final class Settle implements Runnable {
        final WeakReference<ViewGroup> list;
        boolean queued;

        Settle(ViewGroup list) {
            this.list = new WeakReference<>(list);
        }

        @Override
        public void run() {
            queued = false;
            ViewGroup l = list.get();
            if (l == null || failed) return;
            try {
                for (int i = 0, n = l.getChildCount(); i < n; i++) {
                    RowState s = STATES.get(l.getChildAt(i));
                    if (s != null && s.unsettled) restyle(l, i, true);
                }
            } catch (Throwable t) {
                fail(t);
            }
        }
    }

    // Background

    private static RowBackground install(View row, RowState s) {
        Drawable current = row.getBackground();
        if (s.background == null) s.background = new RowBackground();
        if (current != s.background) {
            // The first time, or Instagram set its own since: that one goes underneath.
            RowBackground bg = s.background;
            if (bg.original != null && bg.original != current) bg.original.setCallback(null);
            s.originalBackground = current;
            bg.original = current;
            if (current != null) current.setBounds(0, 0, row.getWidth(), row.getHeight());
            row.setBackground(bg);
            // setBackground took the view off the old one: its invalidations go through ours now.
            if (current != null) current.setCallback(bg);
        }
        return s.background;
    }

    /**
     * The row needs no card or glow now. A background once installed stays and draws only
     * Instagram's: putting the original back would lay the list out again when either is null.
     */
    private static void idle(View row, RowState s) {
        if (s.background == null) return;
        if (row.getBackground() == s.background) {
            s.background.configure(0, 0, 0, 0, 0, 0, EDGE_NONE, null, 0);
        } else if (s.originalBackground != null) {
            // Instagram set its own since: ours is out already, let go of the one it held (unless
            // that same drawable is the row's background again, still drawing for it).
            if (s.originalBackground != row.getBackground()) s.originalBackground.setCallback(null);
            s.originalBackground = null;
            s.background.original = null;
        }
    }

    private static void uninstall(View row, RowState s) {
        if (s.background == null) return;
        Drawable original = s.originalBackground;
        if (original != null) original.setCallback(null);
        if (row.getBackground() == s.background) row.setBackground(original);
        s.originalBackground = null;
        s.background.original = null;
    }

    /**
     * A card's color: by night the raised surface of the current theme, by day a shade under the
     * page, where the raised surface is the page itself. Both follow Look's backgrounds.
     */
    static int cardColor(Context context) {
        int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (mode == cardColorMode) return cardColor;
        if (!idsResolved) resolveIds(context);
        boolean night = mode == Configuration.UI_MODE_NIGHT_YES;
        if (night) {
            cardColor = themeColor(context, attrElevated, attrSecondary, 0);
            cardLine = 0;
        } else {
            cardColor = lightCard(pageColor(context, false));
            // A hairline in Instagram's separator color keeps the card's edge clear on any page.
            cardLine = themeColor(context, attrSeparator, 0, LIGHT_CARD_LINE);
        }
        cardColorMode = mode;
        return cardColor;
    }

    /** The card on a light [page]: the same color, a shade darker. Also the studio's preview's. */
    static int lightCard(int page) {
        return Color.rgb(Math.round(Color.red(page) * LIGHT_CARD_SHADE),
                Math.round(Color.green(page) * LIGHT_CARD_SHADE), Math.round(Color.blue(page) * LIGHT_CARD_SHADE));
    }

    /** The page behind the feed, black or white if the theme doesn't say. */
    static int pageColor(Context context, boolean night) {
        int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (mode == pageColorMode) return pageColor;
        if (!idsResolved) resolveIds(context);
        int color = themeColor(context, attrPrimary, 0, night ? Color.BLACK : Color.WHITE);
        // Only an opaque color can be measured against.
        pageColor = Color.alpha(color) == 255 ? color : night ? Color.BLACK : Color.WHITE;
        pageColorMode = mode;
        return pageColor;
    }

    private static int themeColor(Context context, int attr1, int attr2, int fallback) {
        TypedValue value = new TypedValue();
        for (int attr : new int[]{attr1, attr2}) {
            if (attr != 0 && context.getTheme().resolveAttribute(attr, value, true)
                    && value.type >= TypedValue.TYPE_FIRST_COLOR_INT
                    && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return value.data;
            }
        }
        return fallback;
    }

    /**
     * A row's background: Instagram's own (if any), the card, the glow next to the picture, then
     * the card's edge. Everything a view tells its background (state, visibility, alpha, tint,
     * hotspot) reaches Instagram's one too, and its own invalidations come back through this one.
     */
    private static final class RowBackground extends Drawable implements Drawable.Callback {
        Drawable original;
        private int color;
        private int line;
        private float inset;
        private float topRadius;
        private float bottomRadius;
        private float gap;
        private int edge;
        private WeakReference<View> mediaRow;
        private float reach;
        private int alpha = 255;
        private boolean rounded;
        private final Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glowPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final Path linePath = new Path();
        private final RectF rect = new RectF();
        private final RectF dest = new RectF();
        private final float[] radii = new float[8];

        RowBackground() {
            linePaint.setStyle(Paint.Style.STROKE);
            linePaint.setStrokeWidth(1);
        }

        /** [color] 0: no card. [line]: the card's edge, 0 for none. [edge] EDGE_NONE: no glow. */
        void configure(int color, int line, float inset, float topRadius, float bottomRadius, float gap, int edge,
                       View mediaRow, float reach) {
            View old = this.mediaRow != null ? this.mediaRow.get() : null;
            if (this.color == color && this.line == line && this.inset == inset && this.topRadius == topRadius
                    && this.bottomRadius == bottomRadius && this.gap == gap && this.edge == edge && old == mediaRow
                    && this.reach == reach) {
                return;
            }
            this.color = color;
            this.line = line;
            this.inset = inset;
            this.topRadius = topRadius;
            this.bottomRadius = bottomRadius;
            this.gap = gap;
            this.edge = edge;
            if (old != mediaRow || mediaRow == null) {
                this.mediaRow = mediaRow != null ? new WeakReference<>(mediaRow) : null;
            }
            this.reach = reach;
            applyAlpha();
            buildPath(getBounds());
            invalidateSelf();
        }

        private void applyAlpha() {
            cardPaint.setColor(color);
            cardPaint.setAlpha(Color.alpha(color) * alpha / 255);
            linePaint.setColor(line);
            linePaint.setAlpha(Color.alpha(line) * alpha / 255);
            glowPaint.setAlpha(alpha);
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            if (original != null) original.setBounds(bounds);
            buildPath(bounds);
        }

        private void buildPath(Rect b) {
            path.reset();
            linePath.reset();
            rect.set(b.left + inset, b.top + gap, b.right - inset, b.bottom);
            rounded = topRadius > 0 || bottomRadius > 0;
            radii[0] = radii[1] = radii[2] = radii[3] = topRadius;
            radii[4] = radii[5] = radii[6] = radii[7] = bottomRadius;
            if (rounded) path.addRoundRect(rect, radii, Path.Direction.CW);
            if (line == 0 || color == 0) return;
            // The edge runs half a pixel inside the card. Where the card goes on into the next
            // row, it runs past the row and the row's bounds cut it, so only the sides show.
            float top = topRadius > 0 ? rect.top + 0.5f : b.top - 2;
            float bottom = bottomRadius > 0 ? rect.bottom - 0.5f : b.bottom + 2;
            dest.set(rect.left + 0.5f, top, rect.right - 0.5f, bottom);
            linePath.addRoundRect(dest, radii, Path.Direction.CW);
        }

        @Override
        public void draw(Canvas canvas) {
            if (original != null) original.draw(canvas);
            if (color != 0) {
                if (rounded) canvas.drawPath(path, cardPaint);
                else canvas.drawRect(rect, cardPaint);
            }
            drawGlow(canvas);
            if (line != 0 && color != 0) {
                int save = canvas.save();
                canvas.clipRect(getBounds());
                canvas.drawPath(linePath, linePaint);
                canvas.restoreToCount(save);
            }
        }

        private void drawGlow(Canvas canvas) {
            if (edge == EDGE_NONE || mediaRow == null) return;
            Callback host = getCallback();
            if (!(host instanceof View)) return;
            Bitmap strip = PostGlow.strip((View) host, mediaRow.get(), edge == EDGE_ABOVE);
            if (strip == null) return;
            int save = canvas.save();
            if (rounded) canvas.clipPath(path);
            else canvas.clipRect(rect);
            // A row lower than the strip gets the whole strip pressed into it, so the light still
            // fades out inside the row instead of ending at its edge. Pressing it is safe for the
            // icons: a strip's bound only gets stricter away from the picture, see PostGlow.texels.
            float length = Math.min(reach, rect.height());
            if (edge == EDGE_ABOVE) dest.set(rect.left, rect.bottom - length, rect.right, rect.bottom);
            else dest.set(rect.left, rect.top, rect.right, rect.top + length);
            canvas.drawBitmap(strip, null, dest, glowPaint);
            canvas.restoreToCount(save);
        }

        @Override
        public void setAlpha(int alpha) {
            if (this.alpha == alpha) return;
            this.alpha = alpha;
            if (original != null) original.setAlpha(alpha);
            applyAlpha();
            invalidateSelf();
        }

        @Override
        public int getAlpha() {
            return alpha;
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            if (original != null) original.setColorFilter(colorFilter);
        }

        @Override
        public void setTintList(ColorStateList tint) {
            if (original != null) original.setTintList(tint);
        }

        @Override
        public void setTintMode(PorterDuff.Mode mode) {
            if (original != null) original.setTintMode(mode);
        }

        @Override
        public void setTintBlendMode(BlendMode mode) {
            if (original != null && Build.VERSION.SDK_INT >= 29) original.setTintBlendMode(mode);
        }

        @Override
        public boolean isProjected() {
            return original != null && original.isProjected();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public boolean isStateful() {
            return original != null && original.isStateful();
        }

        @Override
        protected boolean onStateChange(int[] state) {
            return original != null && original.setState(state);
        }

        @Override
        public void jumpToCurrentState() {
            if (original != null) original.jumpToCurrentState();
        }

        @Override
        protected boolean onLevelChange(int level) {
            return original != null && original.setLevel(level);
        }

        @Override
        public boolean setVisible(boolean visible, boolean restart) {
            boolean changed = super.setVisible(visible, restart);
            if (original != null) changed |= original.setVisible(visible, restart);
            return changed;
        }

        @Override
        public void setHotspot(float x, float y) {
            if (original != null) original.setHotspot(x, y);
        }

        @Override
        public void setHotspotBounds(int left, int top, int right, int bottom) {
            if (original != null) original.setHotspotBounds(left, top, right, bottom);
        }

        @Override
        public boolean onLayoutDirectionChanged(int layoutDirection) {
            return original != null && original.setLayoutDirection(layoutDirection);
        }

        @Override
        public boolean getPadding(Rect padding) {
            if (original != null) return original.getPadding(padding);
            return super.getPadding(padding);
        }

        @Override
        public int getMinimumWidth() {
            return original != null ? original.getMinimumWidth() : 0;
        }

        @Override
        public int getMinimumHeight() {
            return original != null ? original.getMinimumHeight() : 0;
        }

        @Override
        public void getOutline(Outline outline) {
            if (original != null) original.getOutline(outline);
            else super.getOutline(outline);
        }

        @Override
        public void invalidateDrawable(Drawable who) {
            invalidateSelf();
        }

        @Override
        public void scheduleDrawable(Drawable who, Runnable what, long when) {
            scheduleSelf(what, when);
        }

        @Override
        public void unscheduleDrawable(Drawable who, Runnable what) {
            unscheduleSelf(what);
        }
    }

    // Clipping

    /**
     * Clips the media row to an outline inset by [insetPx] at each side, with [radiusPx] corners,
     * starting [topPx] down. The row's bounds are the media's, so the picture, the video and their
     * overlays clip together. Pinch to zoom lifts the media out of its zoom container into an
     * overlay, so the clip never cuts the zoom. [topOnly]: a card's media row, the bottom corners
     * stay square.
     */
    private static void clipMedia(View row, RowState s, float radiusPx, boolean topOnly, float insetPx, float topPx) {
        int r = Math.round(radiusPx);
        int inset = Math.round(insetPx);
        int top = Math.round(topPx);
        if (r <= 0 && inset <= 0 && top <= 0) {
            unround(s);
            return;
        }
        View target = row;
        View container = topOnly ? null : mediaContainer(row);
        // A row with more than the media in it: the media's outermost view clips instead. In a
        // card the whole row clips, so whatever Instagram lays over or under the media stays
        // inside the card too.
        if (container != null && container.getHeight() > 0 && Math.abs(container.getHeight() - row.getHeight()) > 1) {
            target = mediaHost(row, container);
            if (target == null) return;
        }
        View rounded = s.roundedView != null ? s.roundedView.get() : null;
        if (s.outlined && rounded != target) unround(s);
        ViewOutlineProvider p = provider(r, topOnly, inset, top);
        if (!s.outlined) {
            s.outlined = true;
            s.roundedView = new WeakReference<>(target);
            ViewOutlineProvider was = target.getOutlineProvider();
            // A pooled host may still carry our clip from its last row: that one isn't Instagram's.
            boolean ours = PROVIDERS.indexOfValue(was) >= 0;
            s.originalProvider = ours ? ViewOutlineProvider.BACKGROUND : was;
            s.originalClip = !ours && target.getClipToOutline();
        }
        applying = true;
        try {
            if (target.getOutlineProvider() != p) target.setOutlineProvider(p);
            if (!target.getClipToOutline()) target.setClipToOutline(true);
        } finally {
            applying = false;
        }
    }

    /**
     * The outermost view under [row] that holds [container] and is as high as it: the video or
     * photo host, or the carousel's pager with every page in it. These stay in the row while
     * the media is zoomed. Null if the container isn't in the row.
     */
    private static View mediaHost(View row, View container) {
        int h = container.getHeight();
        View v = container;
        while (true) {
            ViewParent p = v.getParent();
            if (p == row) return v;
            if (!(p instanceof View)) return null;
            View parent = (View) p;
            // Zoom lifts a zoom container's child out into its overlay: that one never clips.
            boolean lifted = parent.getClass().getName().endsWith(ZOOM_CONTAINER);
            if (!lifted && Math.abs(parent.getHeight() - h) > 1) return v;
            v = parent;
        }
    }

    private static void unround(RowState s) {
        if (!s.outlined) return;
        View target = s.roundedView != null ? s.roundedView.get() : null;
        // Not outlined first, or the hooks above would keep our clip.
        s.outlined = false;
        s.roundedView = null;
        if (target != null) {
            target.setOutlineProvider(s.originalProvider);
            target.setClipToOutline(s.originalClip);
        }
        s.originalProvider = null;
    }

    /** One provider per shape, so a restyle finds the one in place and changes nothing. */
    private static ViewOutlineProvider provider(int r, boolean topOnly, int inset, int top) {
        long key = ((long) (inset & 0xFFFF) << 48) | ((long) (top & 0xFFFF) << 32) | ((long) (r & 0xFFFF) << 1)
                | (topOnly ? 1 : 0);
        ViewOutlineProvider p = PROVIDERS.get(key);
        if (p == null) {
            final float radius = r;
            final int extra = topOnly ? r : 0;
            p = new ViewOutlineProvider() {
                @Override
                public void getOutline(View v, Outline outline) {
                    // Running past the bottom edge, so only the top corners show round.
                    if (radius > 0) {
                        outline.setRoundRect(inset, top, v.getWidth() - inset, v.getHeight() + extra, radius);
                    } else {
                        outline.setRect(inset, top, v.getWidth() - inset, v.getHeight());
                    }
                }
            };
            PROVIDERS.put(key, p);
        }
        return p;
    }

    /**
     * Grids: a tile of Search is a list row of its own, a line of the profile grid is a row of
     * tile buttons. Only a row's own views are looked at, so this costs little in other lists.
     */
    private static void roundTiles(View row) {
        if (!(row instanceof ViewGroup)) return;
        ViewGroup g = (ViewGroup) row;
        int id = row.getId();
        boolean tile = id != View.NO_ID && (id == idGridCard
                || id == idTileContainer && VIDEO_TILE.equals(row.getClass().getName()) && hasChild(g, idTilePreview));
        boolean line = !tile && id != View.NO_ID && id == idGridRow;
        if (!tile && !line) return;
        float radius = Math.min(MAX_TILE_RADIUS_DP, cornersDp / 3f);
        if (radius < 1f) return;
        int px = Math.round(dp(row.getContext(), radius));
        if (tile) {
            roundView(row, px);
            return;
        }
        for (int i = 0; i < g.getChildCount(); i++) {
            View button = g.getChildAt(i);
            if (GRID_BUTTON.equals(button.getClass().getName())) roundView(button, px);
        }
    }

    private static boolean hasChild(ViewGroup g, int id) {
        if (id == 0) return false;
        for (int i = 0, n = Math.min(3, g.getChildCount()); i < n; i++) {
            if (g.getChildAt(i).getId() == id) return true;
        }
        return false;
    }

    private static void roundView(View view, int r) {
        if (r <= 0) return;
        ViewOutlineProvider p = provider(r, false, 0, 0);
        if (view.getOutlineProvider() == p && view.getClipToOutline()) return;
        if (!TILES.containsKey(view)) {
            TILES.put(view, new TileState(view.getOutlineProvider(), view.getClipToOutline()));
        }
        view.setOutlineProvider(p);
        view.setClipToOutline(true);
    }

    private static float dp(Context context, float dp) {
        return dp * context.getResources().getDisplayMetrics().density;
    }
}
