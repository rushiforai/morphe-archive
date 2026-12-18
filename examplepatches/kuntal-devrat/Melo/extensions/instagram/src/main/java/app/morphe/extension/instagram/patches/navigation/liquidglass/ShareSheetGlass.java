/*
 * Ported from southstar21-patches (https://github.com/southstar21dev/southstar21-patches)
 * for Melo. See the included NOTICE and LICENSES/AndroidLiquidGlass-Apache-2.0.txt files.
 */
package app.morphe.extension.instagram.patches.navigation.liquidglass;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.WeakHashMap;

/**
 * Liquid Glass for two of Instagram's bottom sheets: the share menu, which opens from a post's or
 * reel's paper plane, and the comments, which open from its speech bubble (on Reels, the feed,
 * profiles, anywhere in the main activity). Each has its own setting.
 * <p>
 * Instagram shows every bottom sheet in the same two views, created once: the activity's
 * bottom_sheet_container holds a dimmer and a panel, and only the content inside the panel is
 * new for each sheet. The visible sheet is that content root, which Instagram slides with
 * translationY. So a pre-draw listener on the window checks, cheaply each frame, which content
 * the panel holds. When it is a share sheet or the comments, a {@link Session} styles it before
 * its first frame is drawn: the content root gets the glass ({@link ShareGlassDrawable}) and the
 * opaque backgrounds inside are cleared. On the share sheet the search field becomes a glass
 * capsule and the action row sits on the same glass; on the comments the field you type in
 * becomes the capsule. Everything changed is saved first and put back when the content changes
 * or the container hides, so other bottom sheets (the three dot menu and the rest) stay stock.
 */
final class ShareSheetGlass {
    /** How often to look again for the activity's bottom sheet container while it is missing. */
    private static final long HOST_LOOKUP_MS = 1000;
    /** Frames to keep looking for the share sheet inside new content that isn't one (yet). */
    private static final int MAX_CHECKS = 20;

    private static final WeakHashMap<Activity, Boolean> watched = new WeakHashMap<>();
    private static final WeakHashMap<Dialog, Boolean> watchedDialogs = new WeakHashMap<>();
    private static final WeakHashMap<Class<?>, Field> customPaintFields = new WeakHashMap<>();
    private static final WeakHashMap<Class<?>, Field> customRadiiFields = new WeakHashMap<>();
    private static Method rvGetItemDecCountMethod;
    private static boolean rvMethodLookedUp;
    private static Field rvDecorListField;
    private static boolean rvDecorFieldLookedUp;

    private ShareSheetGlass() {
    }

    /** Starts watching an activity's window for the share sheet. Safe to call repeatedly. */
    static void watch(Activity activity) {
        if (watched.containsKey(activity)) return;
        watched.put(activity, Boolean.TRUE);
        View decor = activity.getWindow().getDecorView();
        decor.getViewTreeObserver().addOnPreDrawListener(new Watcher(activity, decor));
    }

    /**
     * Watches a bottom sheet hosted in a separate {@link Dialog} window (such as
     * {@code IgCdsBottomSheetFragment} / Account Switcher), blurring the underlying
     * {@code hostActivity}'s window behind it.
     */
    static void watchDialog(Activity hostActivity, Dialog dialog, View sheetRoot) {
        if (hostActivity == null || dialog == null || sheetRoot == null
                || dialog.getWindow() == null || watchedDialogs.containsKey(dialog)) {
            return;
        }
        watchedDialogs.put(dialog, Boolean.TRUE);
        View dialogDecor = dialog.getWindow().getDecorView();
        dialogDecor.getViewTreeObserver().addOnPreDrawListener(
                new DialogWatcher(hostActivity, dialog, dialogDecor, sheetRoot));
    }

    /** Resource ids, resolved once. 0 when Instagram doesn't have one. */
    static final class Ids {
        final int host, hostParent, dimmer, panel, share, recycler, stickySearch, searchRow, bottomControl,
                reshareRow, reshareRowTop, buttonContainer, comments, commentField,
                mainList, recyclerContainer, stickyHeaderList,
                searchBarRow, searchBarFieldContainer, searchBarRoundedBg;
        final int[] dividers;

        Ids(Activity activity) {
            Resources res = activity.getResources();
            String pkg = activity.getPackageName();
            host = id(res, pkg, "bottom_sheet_container");
            hostParent = id(res, pkg, "activity_and_camera_shared_views_main_container");
            dimmer = id(res, pkg, "background_dimmer");
            panel = id(res, pkg, "layout_container_bottom_sheet");
            share = id(res, pkg, "direct_private_share_container_view");
            recycler = id(res, pkg, "direct_private_share_recipients_recycler_view");
            stickySearch = id(res, pkg, "direct_private_share_sticky_search_box");
            searchRow = id(res, pkg, "search_row");
            bottomControl = id(res, pkg, "direct_private_share_bottom_control_container");
            reshareRow = id(res, pkg, "direct_external_reshare_row");
            reshareRowTop = id(res, pkg, "direct_external_reshare_row_top");
            buttonContainer = id(res, pkg, "button_container");
            // The comment list's pull-to-dismiss frame: only the comments sheet has one.
            comments = id(res, pkg, "comment_overswipe_dismiss_container");
            commentField = id(res, pkg, "comment_composer_text_parent");
            mainList = id(res, pkg, "main_list_view");
            recyclerContainer = id(res, pkg, "recycler_view_container_id");
            stickyHeaderList = id(res, pkg, "sticky_header_list");
            searchBarRow = id(res, pkg, "search_bar_row");
            searchBarFieldContainer = id(res, pkg, "search_bar_field_container");
            searchBarRoundedBg = id(res, pkg, "search_bar_rounded_background");
            dividers = new int[]{
                    id(res, pkg, "direct_private_share_title_divider"),
                    id(res, pkg, "direct_private_share_bottom_control_container_divider"),
                    id(res, pkg, "direct_private_share_message_view_divider"),
                    id(res, pkg, "direct_private_share_warning_bottom_divider"),
                    id(res, pkg, "action_sheet_header_divider"),
                    id(res, pkg, "action_sheet_nav_bar_divider"),
                    id(res, pkg, "divider_view"),
            };
        }

        Ids(int share, int comments, int commentField, int mainList) {
            this.share = share;
            this.comments = comments;
            this.commentField = commentField;
            this.mainList = mainList;
            host = hostParent = dimmer = panel = recycler = stickySearch = searchRow = bottomControl = 0;
            reshareRow = reshareRowTop = buttonContainer = recyclerContainer = stickyHeaderList = 0;
            searchBarRow = searchBarFieldContainer = searchBarRoundedBg = 0;
            dividers = new int[0];
        }

        private static int id(Resources res, String pkg, String name) {
            int id = res.getIdentifier(name, "id", pkg);
            return id != 0 ? id : res.getIdentifier(name, "id", "com.instagram.android");
        }
    }

    private static final class Watcher implements ViewTreeObserver.OnPreDrawListener {
        private final Activity activity;
        private final View decor;
        private Ids ids;
        private WeakReference<ViewGroup> host;
        private WeakReference<ViewGroup> hostParent;
        private long hostLookupAt;
        private Session session;
        private WeakReference<View> checked;
        private int checks;
        private int checkedChildren = -1;

        Watcher(Activity activity, View decor) {
            this.activity = activity;
            this.decor = decor;
        }

        @Override
        public boolean onPreDraw() {
            try {
                frame();
            } catch (Throwable t) {
                decor.getViewTreeObserver().removeOnPreDrawListener(this);
                Log.e(LiquidGlassNavBar.TAG, "Sheet glass failed", t);
                Session s = session;
                session = null;
                if (s != null) {
                    try {
                        s.end();
                    } catch (Throwable ignored) {
                        // Already failing: leave the sheet as it is.
                    }
                }
            }
            return true;
        }

        /**
         * The bottom sheet container, which Instagram only adds when the first sheet opens. Its
         * parent is there from the start, so once that is found a glance at its few children
         * each frame finds the container on the very frame it is added.
         */
        private ViewGroup host() {
            ViewGroup h = host == null ? null : host.get();
            if (h != null && h.isAttachedToWindow()) return h;
            host = null;
            ViewGroup p = hostParent == null ? null : hostParent.get();
            if (p == null || !p.isAttachedToWindow()) {
                long now = SystemClock.uptimeMillis();
                if (now - hostLookupAt < HOST_LOOKUP_MS) return null;
                hostLookupAt = now;
                if (ids == null) ids = new Ids(activity);
                View v = ids.host != 0 ? decor.findViewById(ids.host) : null;
                if (v instanceof ViewGroup && v.getParent() instanceof ViewGroup) {
                    p = (ViewGroup) v.getParent();
                } else {
                    v = ids.hostParent != 0 ? decor.findViewById(ids.hostParent) : null;
                    p = v instanceof ViewGroup ? (ViewGroup) v : null;
                }
                hostParent = p == null ? null : new WeakReference<>(p);
                if (p == null) return null;
            }
            for (int i = 0, n = p.getChildCount(); i < n; i++) {
                View c = p.getChildAt(i);
                if (c.getId() == ids.host && c instanceof ViewGroup) {
                    host = new WeakReference<>((ViewGroup) c);
                    return (ViewGroup) c;
                }
            }
            return null;
        }

        /**
         * The sheet's panel: layout_container_bottom_sheet, or (Instagram sometimes changes its
         * id) the container's child that isn't the dimmer and holds content over its full height.
         */
        private ViewGroup panelOf(ViewGroup h) {
            ViewGroup best = null;
            for (int i = 0, n = h.getChildCount(); i < n; i++) {
                View c = h.getChildAt(i);
                if (!(c instanceof ViewGroup) || c.getId() == ids.dimmer) continue;
                if (ids.panel != 0 && c.getId() == ids.panel) return (ViewGroup) c;
                if (best == null && ((ViewGroup) c).getChildCount() > 0 && c.getHeight() >= h.getHeight() / 2) {
                    best = (ViewGroup) c;
                }
            }
            return best;
        }


        private void frame() {
            boolean allowGlass = "com.instagram.mainactivity.InstagramMainActivity".equals(activity.getClass().getName())
                    || LiquidGlassNavBar.glassModalSheets();
            boolean share = allowGlass && LiquidGlassNavBar.glassShareMenu();
            boolean comments = allowGlass && LiquidGlassNavBar.glassComments();
            boolean otherSheets = allowGlass && LiquidGlassNavBar.glassOtherSheets();
            ViewGroup h = host();
            ViewGroup panel = null;
            View content = null;
            if (h != null && h.getVisibility() == View.VISIBLE) {
                panel = panelOf(h);
                if (panel != null && panel.getVisibility() == View.VISIBLE && panel.getChildCount() > 0) {
                    content = panel.getChildAt(0);
                }
            }
            if (session != null) {
                boolean modeValid = session.comments
                        ? (session.styleGlass == comments)
                        : (session.generic ? otherSheets : share);
                boolean upgradeGeneric = session.generic && (
                        (share && ids.share != 0 && content != null && content.findViewById(ids.share) != null)
                        || isCommentsSheet(content, ids)
                );
                if (!session.isFor(panel, content) || !modeValid || upgradeGeneric) {
                    Session s = session;
                    session = null;
                    s.end();
                    if (upgradeGeneric && content != null) {
                        // Child fragments attach inside bottom_sheet_container_view without changing
                        // content.getChildCount(), so reset checks or the upgraded session is skipped.
                        checked = new WeakReference<>(content);
                        checkedChildren = childCountOf(content);
                        checks = 0;
                    }
                }
            }
            if (content == null) {
                // Hidden: look again when it shows, even if it is the same content.
                checked = null;
                checkedChildren = -1;
                return;
            }
            if (session == null) {
                int childCount = childCountOf(content);
                if (checked == null || checked.get() != content) {
                    checked = new WeakReference<>(content);
                    checks = 0;
                    checkedChildren = childCount;
                } else if (checks >= MAX_CHECKS && childCount != checkedChildren) {
                    checkedChildren = childCount;
                    checks = 0;
                }
                if (checks >= MAX_CHECKS) return;
                checks++;
                boolean isComments = false;
                boolean isGeneric = false;
                View found = share && ids.share != 0 ? content.findViewById(ids.share) : null;
                if (found == null) {
                    found = findCommentsMarker(content, ids);
                    isComments = found != null;
                }
                if (found == null) {
                    if (!otherSheets || hasUnsafeSheetContent(content, 0)) return;
                    // Give Share/Comments child fragments a few frames to inflate inside BottomSheetFragment.
                    if (shouldDeferGenericFallback(checks)) return;
                    found = content;
                    isGeneric = true;
                }
                checks = MAX_CHECKS;
                boolean styleGlass = !isComments || comments;
                session = new Session(activity, ids, h, panel, content, decor, null, isComments, isGeneric, styleGlass);
            }
            session.frame();
        }

        private static int childCountOf(View content) {
            return content instanceof ViewGroup ? ((ViewGroup) content).getChildCount() : 0;
        }
    }

    private static final class DialogWatcher implements ViewTreeObserver.OnPreDrawListener {
        private final Activity hostActivity;
        private final Dialog dialog;
        private final View dialogDecor;
        private final View sheetRoot;
        private Ids ids;
        private Session session;

        DialogWatcher(Activity hostActivity, Dialog dialog, View dialogDecor, View sheetRoot) {
            this.hostActivity = hostActivity;
            this.dialog = dialog;
            this.dialogDecor = dialogDecor;
            this.sheetRoot = sheetRoot;
        }

        @Override
        public boolean onPreDraw() {
            try {
                frame();
            } catch (Throwable t) {
                if (dialogDecor.getViewTreeObserver().isAlive()) {
                    dialogDecor.getViewTreeObserver().removeOnPreDrawListener(this);
                }
                Log.e(LiquidGlassNavBar.TAG, "Dialog sheet glass failed", t);
                endSession();
            }
            return true;
        }

        private void frame() {
            if (!dialog.isShowing() || !sheetRoot.isAttachedToWindow() || hostActivity.isDestroyed()) {
                if (dialogDecor.getViewTreeObserver().isAlive()) {
                    dialogDecor.getViewTreeObserver().removeOnPreDrawListener(this);
                }
                endSession();
                return;
            }
            boolean enabled = LiquidGlassNavBar.effectsActive()
                    && LiquidGlassNavBar.glassOtherSheets()
                    && ("com.instagram.mainactivity.InstagramMainActivity".equals(hostActivity.getClass().getName())
                    || LiquidGlassNavBar.glassModalSheets());
            View hostDecor = hostActivity.getWindow() != null ? hostActivity.getWindow().getDecorView() : null;
            if (!enabled || hostDecor == null || !hostDecor.isAttachedToWindow()
                    || sheetRoot.getVisibility() != View.VISIBLE
                    || sheetRoot.getWidth() <= 0 || sheetRoot.getHeight() <= 0
                    || hasUnsafeSheetContent(sheetRoot, 0)) {
                endSession();
                return;
            }
            if (session == null) {
                float density = sheetRoot.getResources().getDisplayMetrics().density;
                View target = resolveDialogSheetTarget(sheetRoot, dialogDecor, density);
                if (target == null) return;
                if (ids == null) ids = new Ids(hostActivity);
                session = new Session(hostActivity, ids, null, null, target, dialogDecor, hostDecor, false, true, true);
            } else if (!session.isFor(null, session.contentView())) {
                endSession();
                return;
            }
            session.frame();
        }

        private void endSession() {
            Session s = session;
            session = null;
            if (s != null) {
                try {
                    s.end();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static View resolveDialogSheetTarget(View sheetRoot, View dialogDecor, float density) {
        if (sheetRoot.getHeight() < dialogDecor.getHeight() * 0.96f
                || maxRadius(surfaceCornerRadii(sheetRoot)) > 2f * density) {
            return sheetRoot;
        }
        return findSubHeightDialogSheet(sheetRoot, dialogDecor.getHeight(), sheetRoot.getWidth(), density, 0);
    }

    private static View findSubHeightDialogSheet(
            View v, int decorH, int rootW, float density, int depth) {
        if (v.getVisibility() != View.VISIBLE || depth > 4) return null;
        if (depth > 0 && v.getWidth() >= rootW * 0.7f && v.getHeight() > 0) {
            if (v.getHeight() < decorH * 0.96f || maxRadius(surfaceCornerRadii(v)) > 2f * density) {
                return v;
            }
        }
        if (!(v instanceof ViewGroup)) return null;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0, n = g.getChildCount(); i < n; i++) {
            View found = findSubHeightDialogSheet(g.getChildAt(i), decorH, rootW, density, depth + 1);
            if (found != null) return found;
        }
        return null;
    }

    /** What a view looked like before the sheet was styled. */
    private static final class Saved {
        final View view;
        final Drawable background;
        final Drawable foreground;
        final android.content.res.ColorStateList backgroundTint;
        final ViewOutlineProvider outline;
        final boolean clip;
        final float alpha;
        final android.content.res.ColorStateList cardBg;
        final float cardElevation;
        final boolean isCardView;

        Saved(View v) {
            view = v;
            background = v.getBackground();
            foreground = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? v.getForeground() : null;
            backgroundTint = v.getBackgroundTintList();
            outline = v.getOutlineProvider();
            clip = v.getClipToOutline();
            alpha = v.getAlpha();
            android.content.res.ColorStateList cbg = null;
            float celev = 0f;
            boolean card = v.getClass().getName().endsWith("CardView");
            if (card) {
                try {
                    cbg = (android.content.res.ColorStateList) v.getClass().getMethod("getCardBackgroundColor").invoke(v);
                    celev = (Float) v.getClass().getMethod("getCardElevation").invoke(v);
                } catch (Throwable ignored) {
                }
            }
            cardBg = cbg;
            cardElevation = celev;
            isCardView = card;
        }

        void restore() {
            if (isCardView) {
                try {
                    if (cardBg != null) {
                        view.getClass().getMethod("setCardBackgroundColor", android.content.res.ColorStateList.class)
                                .invoke(view, cardBg);
                    }
                    view.getClass().getMethod("setCardElevation", float.class).invoke(view, cardElevation);
                } catch (Throwable ignored) {
                }
            }
            if (view.getBackground() != background) view.setBackground(background);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && view.getForeground() != foreground) {
                view.setForeground(foreground);
            }
            if (view.getBackgroundTintList() != backgroundTint) view.setBackgroundTintList(backgroundTint);
            if (view.getOutlineProvider() != outline) view.setOutlineProvider(outline);
            if (view.getClipToOutline() != clip) view.setClipToOutline(clip);
            if (view.getAlpha() != alpha) view.setAlpha(alpha);
        }
    }

    private static final class SavedDecorPaint {
        final Paint paint;
        final int color;
        final android.graphics.Shader shader;
        int styledGlassColor;
        final WeakReference<View> list;

        SavedDecorPaint(Paint paint, int color, android.graphics.Shader shader, int styledGlassColor, View list) {
            this.paint = paint;
            this.color = color;
            this.shader = shader;
            this.styledGlassColor = styledGlassColor;
            this.list = new WeakReference<>(list);
        }

        void restore() {
            paint.setShader(shader);
            paint.setColor(color);
            View v = list.get();
            if (v != null) v.invalidate();
        }
    }

    private static final class SavedDecorDrawable {
        final Object holder;
        final Field field;
        final Drawable original;
        final WeakReference<View> list;

        SavedDecorDrawable(Object holder, Field field, Drawable original, View list) {
            this.holder = holder;
            this.field = field;
            this.original = original;
            this.list = new WeakReference<>(list);
        }

        void restore() {
            try {
                field.set(holder, original);
                View v = list.get();
                if (v != null) v.invalidate();
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Watches the children of a list cheaply: {@link #changed()} is true when rows were added,
     * removed or moved since the last call, so they are looked at only then.
     */
    private static final class Rows {
        ViewGroup list;
        private int count = -1;
        private View first, last;
        private int firstX, firstY;

        void set(ViewGroup list) {
            if (this.list != list) {
                this.list = list;
                count = -1;
            }
        }

        boolean changed() {
            ViewGroup l = list;
            if (l == null || !l.isAttachedToWindow()) return false;
            int n = l.getChildCount();
            View f = n > 0 ? l.getChildAt(0) : null;
            View e = n > 0 ? l.getChildAt(n - 1) : null;
            int x = f != null ? f.getLeft() : 0, y = f != null ? f.getTop() : 0;
            if (n == count && f == first && e == last && x == firstX && y == firstY) return false;
            count = n;
            first = f;
            last = e;
            firstX = x;
            firstY = y;
            return true;
        }
    }

    /** One glass sheet on screen: styles it, keeps its glass current and undoes it all at the end. */
    static final class Session implements ViewTreeObserver.OnGlobalLayoutListener {
        /** The least time between two restyles after a layout, so typing doesn't walk the tree. */
        private static final long RESTYLE_MS = 300;
        /**
         * While the sheet holds still, the glass is recorded again at most this often, for changes
         * in the layout behind it. A video playing behind needs nothing: the recording points at
         * the views' own render nodes, so their new frames show up in the glass by themselves.
         */
        private static final long REFRESH_MS = 500;

        private final Activity activity;
        private final Ids ids;
        private final ViewGroup host;
        private final ViewGroup panel;
        private final View content;
        /** The comments sheet, else generic or share sheet. */
        final boolean comments;
        final boolean generic;
        final boolean styleGlass;
        private final View decor;
        private final View externalBackdropRoot;
        private final float density;
        /** From the Glass studio, read when the sheet opens: glass on the share buttons, on the comment field. */
        private final boolean glassButtons, glassField;
        private final ArrayList<Saved> saved = new ArrayList<>();
        private final ArrayList<SavedDecorPaint> savedDecorPaints = new ArrayList<>();
        private final ArrayList<SavedDecorDrawable> savedDecorDrawables = new ArrayList<>();

        private ShareGlassDrawable glass;
        private ShareGlassDrawable.Band band;
        private ShareGlassDrawable.Strip strip;
        private View bandView;
        private final Rows recipients = new Rows();
        private final Rows actions = new Rows();
        private final ArrayList<Rows> genericLists = new ArrayList<>();
        private boolean styled;
        private boolean dark;
        private boolean layoutChanged;
        private long restyledAt;
        private long refreshedAt;
        private long lastCommentNudgeAt;
        private int commentNudges;
        private boolean commentNudgePosted;
        private int lastCommentRowCount = -1;
        private boolean lastCommentSizeMismatch;
        private final int[] loc = new int[2];
        private int lastX = Integer.MIN_VALUE, lastY, lastW, lastH;
        private final float[] bandOff = new float[2];
        private float lastBandX = Float.NaN, lastBandY = Float.NaN;

        Session(Activity activity, Ids ids, ViewGroup host, ViewGroup panel, View content,
                View decor, View externalBackdropRoot, boolean comments, boolean generic, boolean styleGlass) {
            this.activity = activity;
            this.ids = ids;
            this.host = host;
            this.panel = panel;
            this.content = content;
            this.comments = comments;
            this.generic = generic;
            this.styleGlass = styleGlass;
            this.decor = decor;
            this.externalBackdropRoot = externalBackdropRoot;
            this.density = activity.getResources().getDisplayMetrics().density;
            this.glassButtons = !generic && (comments || GlassLook.shareButtons());
            this.glassField = generic || !comments || GlassLook.commentsField();
        }

        View contentView() {
            return content;
        }

        boolean isFor(View panel, View content) {
            return this.panel == panel && this.content == content && content.isAttachedToWindow()
                    && (externalBackdropRoot == null || externalBackdropRoot.isAttachedToWindow());
        }

        void frame() {
            if (!styleGlass) {
                // Non-glass themes (AMOLED / Material You / Stock) still need Litho's comment
                // rows nudged when reopened, without applying any glass styling.
                if (comments) ensureCommentsMounted();
                return;
            }
            if (!styled) {
                styled = style();
                if (!styled) return;
                restyledAt = SystemClock.uptimeMillis();
            } else if (layoutChanged && SystemClock.uptimeMillis() - restyledAt >= RESTYLE_MS) {
                layoutChanged = false;
                restyledAt = SystemClock.uptimeMillis();
                restyle();
            }
            if (recipients.changed()) {
                ViewGroup rv = recipients.list;
                int width = rv.getWidth();
                for (int i = 0, n = rv.getChildCount(); i < n; i++) clearRow(rv.getChildAt(i), width, 0);
            }
            if (actions.changed()) {
                ViewGroup row = actions.list;
                for (int i = 0, n = row.getChildCount(); i < n; i++) glassButton(row.getChildAt(i));
            }
            for (int i = 0; i < genericLists.size(); i++) {
                Rows rows = genericLists.get(i);
                if (rows.changed()) {
                    ViewGroup rv = rows.list;
                    int width = rv.getWidth();
                    styleRecyclerDecorations(rv, dark);
                    for (int j = 0, n = rv.getChildCount(); j < n; j++) clearGenericRow(rv.getChildAt(j), width, 0);
                }
            }
            if (comments) ensureCommentsMounted();
            keepFresh();
        }

        /** Styles the sheet. False when it isn't laid out yet: tried again next frame, before it draws. */
        private boolean style() {
            if (content.getWidth() <= 0 || content.getHeight() <= 0) return false;
            dark = readDark();
            glass = new ShareGlassDrawable(content, density,
                    comments ? GlassLook.COMMENTS : generic ? GlassLook.SHEET : GlassLook.SHARE);
            if (externalBackdropRoot != null) {
                glass.setExternalBackdropRoot(externalBackdropRoot);
            }
            View dimmer = host != null && ids.dimmer != 0 ? host.findViewById(ids.dimmer) : null;
            glass.setSkip(dimmer);
            glass.setDark(dark);
            if (panel != null && panel != content && isOpaqueish(panel.getBackground())) {
                save(panel);
                panel.setBackground(null);
            }
            save(content);
            content.setBackground(glass);
            content.setClipToOutline(false);
            restyle();
            // The container ends above the gesture bar: the glass goes on below it in the
            // window's overlay, so the sheet reaches the bottom of the screen like on iOS.
            strip = new ShareGlassDrawable.Strip(glass, host != null ? host : content, content);
            strip.setBounds(0, 0, decor.getWidth(), decor.getHeight());
            decor.getOverlay().add(strip);
            content.getViewTreeObserver().addOnGlobalLayoutListener(this);
            return true;
        }

        /** The theme, from the sheet's own background before it is cleared, else the system's. */
        private boolean readDark() {
            float l = luminance(content.getBackground());
            View share = ids.share != 0 ? content.findViewById(ids.share) : null;
            if (l < 0f && share != null) l = luminance(share.getBackground());
            if (l < 0f && generic) l = findSurfaceLuminance(content, content.getWidth(), 0);
            if (l < 0f && panel != null) l = luminance(panel.getBackground());
            if (l >= 0f) return l < 0.4f;
            int mode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return mode == Configuration.UI_MODE_NIGHT_YES;
        }

        private static float findSurfaceLuminance(View v, int width, int depth) {
            if (v.getWidth() >= width * 0.5f) {
                float l = luminance(v.getBackground());
                if (l >= 0f && isNeutralBackground(v.getBackground())) return l;
            }
            if (depth >= 4 || !(v instanceof ViewGroup)) return -1f;
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                float l = findSurfaceLuminance(g.getChildAt(i), width, depth + 1);
                if (l >= 0f) return l;
            }
            return -1f;
        }

        /** The parts that can come and go: cleared backgrounds, dividers, search field, action row. */
        private void restyle() {
            int width = content.getWidth();
            clearBackgrounds(content, width, 0);
            for (int d : ids.dividers) {
                if (d == 0) continue;
                View v = content.findViewById(d);
                if (v != null && v.getAlpha() != 0f) {
                    save(v);
                    v.setAlpha(0f);
                }
            }
            if (comments) {
                if (glassField) commentField();
                return;
            }
            if (generic) {
                genericSearchField();
                syncGenericLists();
                return;
            }
            searchField();
            actionRow();
            View r = ids.recycler != 0 ? content.findViewById(ids.recycler) : null;
            recipients.set(r instanceof ViewGroup ? (ViewGroup) r : null);
            View a = ids.reshareRow != 0 ? content.findViewById(ids.reshareRow) : null;
            if (a == null && ids.reshareRowTop != 0) a = content.findViewById(ids.reshareRowTop);
            actions.set(a instanceof ViewGroup ? (ViewGroup) a : null);
        }

        private void save(View v) {
            for (int i = 0, n = saved.size(); i < n; i++) {
                if (saved.get(i).view == v) return;
            }
            saved.add(new Saved(v));
        }

        /**
         * Clears the solid backgrounds covering most of the sheet's width (the sheet's surface, the
         * list's), so the glass shows through. The rows of lists are handled as they come.
         */
        private void clearBackgrounds(View v, int width, int depth) {
            if (v.getId() == ids.comments || v.getId() == ids.mainList) return;
            if (generic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && v.getWidth() >= width * 0.5f) {
                Drawable fg = v.getForeground();
                if (fg != null && isOpaqueish(fg) && isNeutralBackground(fg)) {
                    save(v);
                    v.setForeground(null);
                }
            }
            if (v != content && v.getId() != ids.stickySearch && v.getId() != ids.bottomControl
                    && v.getId() != ids.commentField
                    && clearNeutralCardOrSurface(v, width, generic, content.getHeight(), dark, density)) {
                save(v);
                applyGlassCardOrClear(v, width, generic, content.getHeight(), dark, density);
            }
            int maxDepth = generic ? 24 : 6;
            if (depth >= maxDepth || !(v instanceof ViewGroup) || (!generic && isList(v))) return;
            if (v.getId() == ids.stickySearch) return;
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) clearBackgrounds(g.getChildAt(i), width, depth + 1);
        }

        private void genericSearchField() {
            int[] candidates = {ids.searchBarRoundedBg, ids.searchBarFieldContainer, ids.searchBarRow};
            for (int id : candidates) {
                if (id == 0) continue;
                View field = content.findViewById(id);
                if (field == null || field.getVisibility() != View.VISIBLE || field.getWidth() <= 0) continue;
                Drawable bg = field.getBackground();
                if (bg instanceof ShareCapsuleDrawable) {
                    ((ShareCapsuleDrawable) bg).setDark(dark);
                    return;
                }
                if (isGrey(bg) && isGreyTint(field.getBackgroundTintList())) {
                    save(field);
                    field.setBackground(new ShareCapsuleDrawable(density, dark, solidInsets(bg), glass));
                    return;
                }
            }
        }

        private void clearGenericRow(View v, int width, int depth) {
            if (clearNeutralCardOrSurface(v, width, true, content.getHeight(), dark, density)) {
                save(v);
                float[] radii = surfaceCornerRadii(v);
                float maxR = maxRadius(radii);
                if (maxR > 2f * density && v.getWidth() < width * 0.96f) {
                    replaceNeutralSurfaceWithGlassCard(v, dark, radii, density);
                } else {
                    clearCardColorIfNeeded(v);
                    if (v.getBackgroundTintList() != null) v.setBackgroundTintList(null);
                    v.setBackground(new RowPress(dark));
                }
            }
            if (depth >= 16 || !(v instanceof ViewGroup)) return;
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) clearGenericRow(g.getChildAt(i), width, depth + 1);
        }

        private boolean clearNeutralCardOrSurface(
                View v, int width, boolean isGeneric, int sheetH, boolean isDark, float d) {
            if (v instanceof android.widget.CompoundButton) {
                return false;
            }
            if (v instanceof android.widget.Button && !isGeneric) {
                return false;
            }
            if (isCardViewWithNeutralBg(v)) {
                return v.getWidth() >= width * 0.18f;
            }
            Drawable bg = v.getBackground();
            if (bg == null || bg instanceof GlassCardDrawable || bg instanceof RowPress || bg instanceof ShareCapsuleDrawable) {
                return false;
            }
            boolean sizeOk = v.getWidth() >= width * 0.5f;
            if (!sizeOk && isGeneric && v.getWidth() >= Math.max(width * 0.18f, Math.round(48 * d))
                    && v.getHeight() >= Math.round(36 * d)) {
                sizeOk = maxRadius(surfaceCornerRadii(v)) > 2f * d;
            }
            if (!sizeOk) return false;
            boolean tintNeutralOpaque = hasNeutralOpaqueTint(v, bg);
            if (!tintNeutralOpaque && !isOpaqueish(bg)) return false;
            return !isGeneric || tintNeutralOpaque || isNeutralBackground(bg);
        }

        private void applyGlassCardOrClear(
                View v, int width, boolean isGeneric, int sheetH, boolean isDark, float d) {
            float[] radii = surfaceCornerRadii(v);
            float maxR = maxRadius(radii);
            // Only indent cards (<96% sheet width) become framed GlassCardDrawables; full-width
            // headers/footers clear transparently so they never draw a box seam across the sheet.
            boolean groupedCard = isGeneric && maxR > 2f * d && v.getWidth() < width * 0.96f;
            if (groupedCard) {
                replaceNeutralSurfaceWithGlassCard(v, isDark, radii, d);
            } else {
                clearCardColorIfNeeded(v);
                if (v.getBackgroundTintList() != null) v.setBackgroundTintList(null);
                v.setBackground(null);
            }
        }

        private void syncGenericLists() {
            ArrayList<ViewGroup> lists = new ArrayList<>();
            collectLists(content, 0, lists);
            while (genericLists.size() < lists.size()) genericLists.add(new Rows());
            while (genericLists.size() > lists.size()) genericLists.remove(genericLists.size() - 1);
            for (int i = 0; i < lists.size(); i++) {
                ViewGroup list = lists.get(i);
                styleRecyclerDecorations(list, dark);
                genericLists.get(i).set(list);
            }
        }

        private void styleRecyclerDecorations(ViewGroup list, boolean isDark) {
            if (list == null || !list.getClass().getName().contains("RecyclerView")) return;
            try {
                Class<?> rvClass = list.getClass();
                while (rvClass != null && !"androidx.recyclerview.widget.RecyclerView".equals(rvClass.getName())) {
                    rvClass = rvClass.getSuperclass();
                }
                if (rvClass == null) return;
                if (!rvMethodLookedUp) {
                    rvMethodLookedUp = true;
                    rvGetItemDecCountMethod = rvClass.getMethod("getItemDecorationCount");
                }
                if (rvGetItemDecCountMethod == null) return;
                int count = (Integer) rvGetItemDecCountMethod.invoke(list);
                if (count <= 0) return;

                ArrayList<?> decors = findItemDecorationList(rvClass, list, count);
                if (decors == null) return;
                int glassColor = isDark ? 0x28FFFFFF : 0x42FFFFFF;
                for (int i = 0; i < decors.size(); i++) {
                    Object dec = decors.get(i);
                    if (dec == null || dec.getClass().getName().contains("Divider")) continue;
                    styleDecorPaints(dec, list, glassColor);
                    styleDecorDrawables(dec, list, isDark);
                }
            } catch (Throwable ignored) {
            }
        }

        private ArrayList<?> findItemDecorationList(Class<?> rvClass, ViewGroup list, int count) {
            try {
                if (rvDecorFieldLookedUp) {
                    if (rvDecorListField == null) return null;
                    Object val = rvDecorListField.get(list);
                    return val instanceof ArrayList<?> ? (ArrayList<?>) val : null;
                }
                for (Field f : rvClass.getDeclaredFields()) {
                    if (f.getType() != ArrayList.class) continue;
                    f.setAccessible(true);
                    Object val = f.get(list);
                    if (!(val instanceof ArrayList<?>)) continue;
                    ArrayList<?> candidate = (ArrayList<?>) val;
                    if (candidate.size() != count) continue;
                    for (int i = 0; i < candidate.size(); i++) {
                        Object item = candidate.get(i);
                        if (item != null && findPaintField(item.getClass()) != null) {
                            rvDecorListField = f;
                            rvDecorFieldLookedUp = true;
                            return candidate;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            return null;
        }

        private void styleDecorPaints(Object dec, ViewGroup list, int glassColor) {
            for (Class<?> c = dec.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (f.getType() != Paint.class) continue;
                    try {
                        f.setAccessible(true);
                        Paint p = (Paint) f.get(dec);
                        if (p == null) continue;
                        SavedDecorPaint existing = findSavedDecorPaint(p);
                        if (existing != null) {
                            if (existing.styledGlassColor != glassColor || p.getShader() == null) {
                                existing.styledGlassColor = glassColor;
                                p.setShader(makeSolidGlassShader(glassColor));
                                p.setColor(Color.WHITE);
                                list.invalidate();
                            }
                            continue;
                        }
                        if (p.getStyle() == Paint.Style.FILL && p.getShader() == null
                                && isNeutralOpaqueColor(p.getColor())) {
                            // Some Instagram ItemDecorations (e.g. story mimicry menu) reset paint.setColor(...)
                            // inside onDraw(); attaching a Shader keeps the translucent glass color active even
                            // when onDraw() overwrites the Paint's solid RGB color with full-alpha opaque gray.
                            savedDecorPaints.add(new SavedDecorPaint(p, p.getColor(), p.getShader(), glassColor, list));
                            p.setShader(makeSolidGlassShader(glassColor));
                            p.setColor(Color.WHITE);
                            list.invalidate();
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        }

        private void styleDecorDrawables(Object dec, ViewGroup list, boolean isDark) {
            for (Class<?> c = dec.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (!Drawable.class.isAssignableFrom(f.getType())) continue;
                    try {
                        f.setAccessible(true);
                        Drawable d = (Drawable) f.get(dec);
                        if (d == null || d instanceof GlassCardDrawable || hasSavedDecorDrawable(dec, f)) {
                            continue;
                        }
                        if (isOpaqueish(d) && isNeutralBackground(d)) {
                            float[] radii = cornerRadiiOf(d);
                            if (maxRadius(radii) > 2f * density) {
                                savedDecorDrawables.add(new SavedDecorDrawable(dec, f, d, list));
                                Drawable glassCard = new GlassCardDrawable(isDark, radii, density);
                                glassCard.setBounds(d.getBounds());
                                f.set(dec, glassCard);
                                list.invalidate();
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        }

        private boolean hasSavedDecorDrawable(Object holder, Field field) {
            for (int i = 0, n = savedDecorDrawables.size(); i < n; i++) {
                SavedDecorDrawable s = savedDecorDrawables.get(i);
                if (s.holder == holder && s.field.equals(field)) return true;
            }
            return false;
        }

        private static android.graphics.Shader makeSolidGlassShader(int glassColor) {
            return new android.graphics.LinearGradient(
                    0f, 0f, 1f, 1f, glassColor, glassColor, android.graphics.Shader.TileMode.CLAMP);
        }

        private SavedDecorPaint findSavedDecorPaint(Paint p) {
            for (int i = 0, n = savedDecorPaints.size(); i < n; i++) {
                SavedDecorPaint s = savedDecorPaints.get(i);
                if (s.paint == p) return s;
            }
            return null;
        }

        private static void collectLists(View v, int depth, ArrayList<ViewGroup> out) {
            if (v instanceof ViewGroup && isList(v) && v.getVisibility() == View.VISIBLE) {
                out.add((ViewGroup) v);
            }
            if (depth >= 18 || !(v instanceof ViewGroup)) return;
            ViewGroup g = (ViewGroup) v;
            for (int i = 0, n = g.getChildCount(); i < n; i++) {
                collectLists(g.getChildAt(i), depth + 1, out);
            }
        }

        private static void replaceNeutralSurfaceWithGlassCard(View v, boolean dark, float[] radii, float density) {
            clearCardColorIfNeeded(v);
            if (v.getBackgroundTintList() != null) v.setBackgroundTintList(null);
            v.setBackground(new GlassCardDrawable(dark, radii, density));
        }

        private static void clearCardColorIfNeeded(View v) {
            if (v.getClass().getName().endsWith("CardView")) {
                try {
                    v.getClass().getMethod("setCardBackgroundColor", int.class).invoke(v, Color.TRANSPARENT);
                    v.getClass().getMethod("setCardElevation", float.class).invoke(v, 0f);
                } catch (Throwable ignored) {
                }
            }
        }

        private static ViewGroup findFirstList(View v, int depth) {
            if (v instanceof ViewGroup && isList(v) && v.getVisibility() == View.VISIBLE) {
                return (ViewGroup) v;
            }
            if (depth >= 6 || !(v instanceof ViewGroup)) return null;
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                ViewGroup found = findFirstList(g.getChildAt(i), depth + 1);
                if (found != null) return found;
            }
            return null;
        }

        /** The field inside the search box becomes a glass capsule, and nothing else does. */
        private void searchField() {
            View box = ids.stickySearch != 0 ? content.findViewById(ids.stickySearch) : null;
            if (box == null) return;
            View field = null;
            if (isSolid(box.getBackground()) || box.getBackground() instanceof ShareCapsuleDrawable) {
                field = box;
            } else if (ids.searchRow != 0) {
                View row = box.findViewById(ids.searchRow);
                if (row != null && (isSolid(row.getBackground())
                        || row.getBackground() instanceof ShareCapsuleDrawable)) field = row;
            }
            if (field == null) return;
            Drawable bg = field.getBackground();
            if (bg instanceof ShareCapsuleDrawable) {
                ((ShareCapsuleDrawable) bg).setDark(dark);
                return;
            }
            save(field);
            field.setBackground(new ShareCapsuleDrawable(density, dark, solidInsets(bg), glass));
        }

        /** The comment field's outlined pill becomes a glass capsule. */
        private void commentField() {
            View field = ids.commentField != 0 ? content.findViewById(ids.commentField) : null;
            if (field == null) return;
            Drawable bg = field.getBackground();
            if (bg instanceof ShareCapsuleDrawable) {
                ((ShareCapsuleDrawable) bg).setDark(dark);
                return;
            }
            if (bg == null) return;
            save(field);
            field.setBackground(new ShareCapsuleDrawable(density, dark, solidInsets(bg), glass));
        }

        private static final Rect noInsets = new Rect();

        /** Where an inset drawable draws its shape inside its bounds. */
        private static Rect solidInsets(Drawable bg) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && bg instanceof android.graphics.drawable.InsetDrawable) {
                android.graphics.Insets in = ((android.graphics.drawable.InsetDrawable) bg).getOpticalInsets();
                return new Rect(in.left, in.top, in.right, in.bottom);
            }
            return noInsets;
        }

        /** The bottom action row sits on the sheet's glass, softened at its top edge. */
        private void actionRow() {
            View bottom = ids.bottomControl != 0 ? content.findViewById(ids.bottomControl) : null;
            if (bottom == null) return;
            if (band == null || bottom.getBackground() != band) {
                save(bottom);
                band = new ShareGlassDrawable.Band(bottom, content, glass, density);
                bottom.setBackground(band);
            }
            bandView = bottom;
            clearBackgrounds(bottom, bottom.getWidth(), 0);
        }

        /** A recipient row drawn on white (the search results) gets a clear background that still shows presses. */
        private void clearRow(View v, int width, int depth) {
            Drawable bg = v.getBackground();
            if (bg != null && !(bg instanceof RowPress) && v.getWidth() >= width * 0.5f && isOpaqueish(bg)) {
                v.setBackground(new RowPress(dark));
            }
            if (depth >= 1 || !(v instanceof ViewGroup)) return;
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) clearRow(g.getChildAt(i), width, depth + 1);
        }

        /** An action button's grey disc (its container's background) becomes a glass circle. */
        private void glassButton(View item) {
            View box = ids.buttonContainer != 0 ? item.findViewById(ids.buttonContainer) : null;
            if (box == null) return;
            Drawable bg = box.getBackground();
            if (!glassButtons) {
                // Glass buttons are off: Instagram's own disc, also on a row kept from before.
                if (bg instanceof ShareCapsuleDrawable && ((ShareCapsuleDrawable) bg).original() != null) {
                    box.setBackground(((ShareCapsuleDrawable) bg).original());
                }
                return;
            }
            if (bg instanceof ShareCapsuleDrawable) {
                ((ShareCapsuleDrawable) bg).setDark(dark);
            } else if (isGrey(bg) && isGreyTint(box.getBackgroundTintList())) {
                // Only the grey discs: Instagram may still color the disc for an app (WhatsApp,
                // Meta AI), and then the capsule shows the colored one.
                ShareCapsuleDrawable capsule = new ShareCapsuleDrawable(density, dark, noInsets, glass);
                box.setBackground(capsule);
                capsule.setOriginal(bg);
            }
        }

        /**
         * Redraws the glass when the sheet moved or changed size (open, drag, close, keyboard),
         * and otherwise at most every {@link #REFRESH_MS}, and only on frames that are drawn
         * anyway: this runs before a frame, so on an idle screen it never runs at all.
         */
        private void keepFresh() {
            content.getLocationInWindow(loc);
            int w = content.getWidth(), h = content.getHeight();
            long now = SystemClock.uptimeMillis();
            boolean moved = loc[0] != lastX || loc[1] != lastY || w != lastW || h != lastH;
            if (Math.abs(h - lastH) > 4) commentNudges = 0;
            if (moved || now - refreshedAt >= REFRESH_MS) {
                lastX = loc[0];
                lastY = loc[1];
                lastW = w;
                lastH = h;
                refreshedAt = now;
                content.invalidate();
                if (moved && strip != null) strip.invalidateSelf();
            }
            View b = bandView;
            if (b != null && band != null && b.getBackground() == band
                    && ShareGlassDrawable.Band.offsetIn(b, content, bandOff)) {
                if (moved || bandOff[0] != lastBandX || bandOff[1] != lastBandY) {
                    lastBandX = bandOff[0];
                    lastBandY = bandOff[1];
                    b.invalidate();
                }
            }
        }

        /**
         * On reopened comments sheets, Litho's recycler container can retain its full-sheet height
         * inside a half-sheet main_list_view while comment rows stay unmounted until scrolled.
         * Posting a layout refresh (and a zero-net scroll nudge if rows are still unmounted) outside
         * onPreDraw makes comments appear immediately without waiting for user input.
         */
        private void ensureCommentsMounted() {
            if (commentNudgePosted) return;
            long now = SystemClock.uptimeMillis();
            if (now - lastCommentNudgeAt < 150) return;
            View main = ids.mainList != 0 ? content.findViewById(ids.mainList) : null;
            View rc = ids.recyclerContainer != 0 ? content.findViewById(ids.recyclerContainer) : null;
            View sl = ids.stickyHeaderList != 0 ? content.findViewById(ids.stickyHeaderList) : null;
            int rowCount = sl instanceof ViewGroup ? ((ViewGroup) sl).getChildCount() : -1;
            boolean sizeMismatch = main != null && rc != null && main.getHeight() > 0
                    && Math.abs(rc.getHeight() - main.getHeight()) > 2;
            if (shouldResetCommentNudges(rowCount, lastCommentRowCount, sizeMismatch, lastCommentSizeMismatch)) {
                commentNudges = 0;
            }
            lastCommentRowCount = rowCount;
            lastCommentSizeMismatch = sizeMismatch;
            if (commentNudges >= 3) return;
            boolean unmounted = sl instanceof ViewGroup && hasUnmountedRow((ViewGroup) sl, density);
            boolean emptyVisibleList = !unmounted && main != null && main.getHeight() > Math.round(48f * density)
                    && rowCount == 0;
            if (!sizeMismatch && !unmounted && !emptyVisibleList) return;
            commentNudgePosted = true;
            lastCommentNudgeAt = now;
            commentNudges++;
            content.post(() -> {
                commentNudgePosted = false;
                if (!content.isAttachedToWindow()) return;
                View m = ids.mainList != 0 ? content.findViewById(ids.mainList) : null;
                View r = ids.recyclerContainer != 0 ? content.findViewById(ids.recyclerContainer) : null;
                View s = ids.stickyHeaderList != 0 ? content.findViewById(ids.stickyHeaderList) : null;
                if (r != null) r.requestLayout();
                if (m != null) m.requestLayout();
                if (s != null) {
                    s.requestLayout();
                    // Re-nudge after the scheduled layout pass completes so Litho sees settled bounds.
                    s.post(() -> {
                        if (!content.isAttachedToWindow() || !s.isAttachedToWindow() || s.getHeight() <= 0) return;
                        boolean mismatchNow = m != null && r != null && m.getHeight() > 0
                                && Math.abs(r.getHeight() - m.getHeight()) > 2;
                        boolean unmountedNow = s instanceof ViewGroup && hasUnmountedRow((ViewGroup) s, density);
                        if (mismatchNow || unmountedNow) {
                            nudgeScroll(s);
                        }
                    });
                }
                if (s instanceof ViewGroup && s.getHeight() > 0 && hasUnmountedRow((ViewGroup) s, density)) {
                    nudgeScroll(s);
                }
            });
        }

        private static void nudgeScroll(View list) {
            if (list.canScrollVertically(1)) {
                list.scrollBy(0, 1);
                list.scrollBy(0, -1);
            } else if (list.canScrollVertically(-1)) {
                list.scrollBy(0, -1);
                list.scrollBy(0, 1);
            } else {
                list.scrollBy(0, 1);
                list.scrollBy(0, -1);
            }
        }

        @Override
        public void onGlobalLayout() {
            layoutChanged = true;
        }

        /** Puts back everything the session changed. */
        void end() {
            if (content.getViewTreeObserver().isAlive()) {
                content.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
            if (strip != null) {
                decor.getOverlay().remove(strip);
                strip = null;
            }
            for (int i = savedDecorDrawables.size() - 1; i >= 0; i--) {
                try {
                    savedDecorDrawables.get(i).restore();
                } catch (Throwable t) {
                    Log.w(LiquidGlassNavBar.TAG, "Could not restore sheet decoration drawable", t);
                }
            }
            savedDecorDrawables.clear();
            for (int i = savedDecorPaints.size() - 1; i >= 0; i--) {
                try {
                    savedDecorPaints.get(i).restore();
                } catch (Throwable t) {
                    Log.w(LiquidGlassNavBar.TAG, "Could not restore sheet decoration", t);
                }
            }
            savedDecorPaints.clear();
            for (int i = saved.size() - 1; i >= 0; i--) {
                try {
                    saved.get(i).restore();
                } catch (Throwable t) {
                    Log.w(LiquidGlassNavBar.TAG, "Could not restore a share sheet view", t);
                }
            }
            saved.clear();
            styled = false;
        }
    }

    static boolean shouldDeferGenericFallback(int checks) {
        return checks < 6;
    }

    static boolean isCommentsSheet(View content, Ids ids) {
        return findCommentsMarker(content, ids) != null;
    }

    static View findCommentsMarker(View content, Ids ids) {
        if (content == null || ids == null) return null;
        if (ids.comments != 0) {
            View overswipe = content.findViewById(ids.comments);
            if (overswipe != null) return overswipe;
        }
        if (ids.mainList != 0 && ids.commentField != 0) {
            View field = content.findViewById(ids.commentField);
            if (field != null) {
                View main = content.findViewById(ids.mainList);
                if (main != null) return main;
            }
        }
        return null;
    }

    static boolean shouldResetCommentNudges(
            int rowCount,
            int lastRowCount,
            boolean sizeMismatch,
            boolean lastSizeMismatch) {
        return rowCount != lastRowCount || (sizeMismatch && !lastSizeMismatch);
    }

    static boolean hasUnmountedRow(ViewGroup list, float density) {
        int minRowHeight = Math.round(24f * density);
        for (int i = 0, n = list.getChildCount(); i < n; i++) {
            View row = list.getChildAt(i);
            if (row.getVisibility() == View.VISIBLE && row.getHeight() > minRowHeight
                    && row instanceof ViewGroup && ((ViewGroup) row).getChildCount() == 0) {
                return true;
            }
        }
        return false;
    }

    /** True for a plain color, GradientDrawable, or MaterialShapeDrawable with a solid fill. */
    static boolean isSolid(Drawable d) {
        if (d instanceof ColorDrawable) return Color.alpha(((ColorDrawable) d).getColor()) > 0;
        if (d instanceof GradientDrawable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            android.content.res.ColorStateList c = ((GradientDrawable) d).getColor();
            if (c != null && Color.alpha(c.getDefaultColor()) > 0) return true;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && d instanceof android.graphics.drawable.DrawableWrapper) {
            return isSolid(((android.graphics.drawable.DrawableWrapper) d).getDrawable());
        }
        return Color.alpha(extractSolidColor(d)) > 0;
    }

    /** A row background that hides the glass: a solid color, or a state list or ripple over one. */
    static boolean isOpaqueish(Drawable d) {
        if (d == null) return false;
        if (isSolid(d)) return true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && d instanceof android.graphics.drawable.DrawableWrapper) {
            return isOpaqueish(((android.graphics.drawable.DrawableWrapper) d).getDrawable());
        }
        if (d instanceof android.graphics.drawable.StateListDrawable) {
            Drawable cur = d.getCurrent();
            return cur != null && cur != d && isOpaqueish(cur);
        }
        if (d instanceof android.graphics.drawable.LayerDrawable) {
            android.graphics.drawable.LayerDrawable l = (android.graphics.drawable.LayerDrawable) d;
            for (int i = 0; i < l.getNumberOfLayers(); i++) {
                if (l.getId(i) == android.R.id.mask) continue;
                if (isOpaqueish(l.getDrawable(i))) return true;
            }
        }
        return false;
    }

    private static boolean hasNeutralOpaqueTint(View v, Drawable bg) {
        android.content.res.ColorStateList tint = v.getBackgroundTintList();
        if (tint == null) return false;
        int c = tint.getDefaultColor();
        if (Color.alpha(c) < 0x80) return false;
        int r = Color.red(c), g = Color.green(c), b = Color.blue(c);
        if (Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) > 20) return false;
        return bg instanceof GradientDrawable
                || bg instanceof android.graphics.drawable.ShapeDrawable
                || bg instanceof android.graphics.drawable.LayerDrawable
                || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                && bg instanceof android.graphics.drawable.DrawableWrapper);
    }

    /** A solid grey shape, or a layer list of one. */
    static boolean isGrey(Drawable d) {
        if (d instanceof android.graphics.drawable.LayerDrawable) {
            android.graphics.drawable.LayerDrawable l = (android.graphics.drawable.LayerDrawable) d;
            if (l.getNumberOfLayers() != 1) return false;
            d = l.getDrawable(0);
        }
        int color;
        if (d instanceof ColorDrawable) color = ((ColorDrawable) d).getColor();
        else if (d instanceof GradientDrawable && ((GradientDrawable) d).getColor() != null) {
            color = ((GradientDrawable) d).getColor().getDefaultColor();
        } else return false;
        if (Color.alpha(color) < 0x80) return false;
        int r = Color.red(color), g = Color.green(color), b = Color.blue(color);
        return Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) <= 16;
    }

    /** No tint, or a grey one: Instagram colors the discs of WhatsApp, Meta AI and the like with a tint. */
    static boolean isGreyTint(android.content.res.ColorStateList tint) {
        if (tint == null) return true;
        int c = tint.getDefaultColor();
        int r = Color.red(c), g = Color.green(c), b = Color.blue(c);
        return Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) <= 16;
    }

    /** -1 if the drawable isn't a solid color. */
    static float luminance(Drawable d) {
        int color = extractUnwrappedSolidColor(d);
        if (Color.alpha(color) < 0x80) return -1f;
        return (0.2126f * Color.red(color) + 0.7152f * Color.green(color) + 0.0722f * Color.blue(color)) / 255f;
    }

    private static int extractUnwrappedSolidColor(Drawable d) {
        if (d == null) return 0;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && d instanceof android.graphics.drawable.DrawableWrapper) {
            return extractUnwrappedSolidColor(((android.graphics.drawable.DrawableWrapper) d).getDrawable());
        }
        if (d instanceof android.graphics.drawable.StateListDrawable) {
            Drawable cur = d.getCurrent();
            return cur != null && cur != d ? extractUnwrappedSolidColor(cur) : 0;
        }
        if (d instanceof android.graphics.drawable.LayerDrawable) {
            android.graphics.drawable.LayerDrawable l = (android.graphics.drawable.LayerDrawable) d;
            for (int i = l.getNumberOfLayers() - 1; i >= 0; i--) {
                if (l.getId(i) == android.R.id.mask) continue;
                int c = extractUnwrappedSolidColor(l.getDrawable(i));
                if (Color.alpha(c) >= 0x80) return c;
            }
            return 0;
        }
        return extractSolidColor(d);
    }

    static boolean isList(View v) {
        String n = v.getClass().getName();
        return n.contains("RecyclerView") || n.contains("ListView") || n.contains("ScrollView");
    }

    private static boolean isCardViewWithNeutralBg(View v) {
        if (!v.getClass().getName().endsWith("CardView")) return false;
        if (v.getBackground() instanceof GlassCardDrawable) return false;
        try {
            Object res = v.getClass().getMethod("getCardBackgroundColor").invoke(v);
            if (res instanceof android.content.res.ColorStateList) {
                int c = ((android.content.res.ColorStateList) res).getDefaultColor();
                if (Color.alpha(c) < 0x80) return false;
                int r = Color.red(c), g = Color.green(c), b = Color.blue(c);
                return Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) <= 20;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static float[] surfaceCornerRadii(View v) {
        if (v.getClass().getName().endsWith("CardView")) {
            try {
                Object res = v.getClass().getMethod("getRadius").invoke(v);
                if (res instanceof Float) {
                    float r = (Float) res;
                    return new float[]{r, r, r, r, r, r, r, r};
                }
            } catch (Throwable ignored) {
            }
        }
        return cornerRadiiOf(v.getBackground());
    }

    private static float maxRadius(float[] radii) {
        if (radii == null) return 0f;
        float m = 0f;
        for (float r : radii) {
            if (r > m) m = r;
        }
        return m;
    }

    static boolean isNeutralBackground(Drawable d) {
        if (d == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && d instanceof android.graphics.drawable.DrawableWrapper) {
            return isNeutralBackground(((android.graphics.drawable.DrawableWrapper) d).getDrawable());
        }
        if (d instanceof android.graphics.drawable.StateListDrawable) {
            Drawable cur = d.getCurrent();
            return cur != null && cur != d && isNeutralBackground(cur);
        }
        if (d instanceof android.graphics.drawable.LayerDrawable) {
            android.graphics.drawable.LayerDrawable l = (android.graphics.drawable.LayerDrawable) d;
            boolean foundSolid = false;
            for (int i = 0; i < l.getNumberOfLayers(); i++) {
                if (l.getId(i) == android.R.id.mask) continue;
                Drawable layer = l.getDrawable(i);
                if (isOpaqueish(layer)) {
                    if (!isNeutralBackground(layer)) return false;
                    foundSolid = true;
                }
            }
            return foundSolid;
        }
        int color = extractSolidColor(d);
        return isNeutralOpaqueColor(color);
    }

    static boolean isNeutralOpaqueColor(int color) {
        if (Color.alpha(color) < 0x80) return false;
        int r = Color.red(color), g = Color.green(color), b = Color.blue(color);
        return Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) <= 20;
    }

    private static Field findPaintField(Class<?> cls) {
        if (customPaintFields.containsKey(cls)) {
            return customPaintFields.get(cls);
        }
        Field found = null;
        for (Class<?> c = cls; c != null && c != Object.class && found == null; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getType() == Paint.class) {
                    f.setAccessible(true);
                    found = f;
                    break;
                }
            }
        }
        customPaintFields.put(cls, found);
        return found;
    }

    private static Field findRadiiField(Class<?> cls) {
        if (customRadiiFields.containsKey(cls)) {
            return customRadiiFields.get(cls);
        }
        Field found = null;
        for (Class<?> c = cls; c != null && c != Object.class && found == null; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getType() == float[].class) {
                    f.setAccessible(true);
                    found = f;
                    break;
                }
            }
        }
        customRadiiFields.put(cls, found);
        return found;
    }

    private static int extractSolidColor(Drawable d) {
        if (d instanceof ColorDrawable) return ((ColorDrawable) d).getColor();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                && d instanceof android.graphics.drawable.ColorStateListDrawable) {
            return ((android.graphics.drawable.ColorStateListDrawable) d).getColorStateList().getDefaultColor();
        }
        if (d instanceof android.graphics.drawable.ShapeDrawable) {
            return ((android.graphics.drawable.ShapeDrawable) d).getPaint().getColor();
        }
        if (d instanceof GradientDrawable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            GradientDrawable gd = (GradientDrawable) d;
            android.content.res.ColorStateList c = gd.getColor();
            if (c != null) return c.getDefaultColor();
            int[] colors = gd.getColors();
            if (colors != null && colors.length > 0) return colors[0];
        }
        if (d != null && d.getClass().getName().endsWith("MaterialShapeDrawable")) {
            try {
                java.lang.reflect.Method m = d.getClass().getMethod("getFillColor");
                Object res = m.invoke(d);
                if (res instanceof android.content.res.ColorStateList) {
                    return ((android.content.res.ColorStateList) res).getDefaultColor();
                }
            } catch (Throwable ignored) {
            }
            try {
                java.lang.reflect.Method m = d.getClass().getMethod("getTintList");
                Object res = m.invoke(d);
                if (res instanceof android.content.res.ColorStateList) {
                    return ((android.content.res.ColorStateList) res).getDefaultColor();
                }
            } catch (Throwable ignored) {
            }
        }
        if (d != null) {
            String cn = d.getClass().getName();
            if (!cn.startsWith("android.") && !cn.startsWith("androidx.")) {
                try {
                    Field pf = findPaintField(d.getClass());
                    if (pf != null) {
                        Paint p = (Paint) pf.get(d);
                        if (p != null && p.getStyle() == Paint.Style.FILL && p.getShader() == null) {
                            return p.getColor();
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return 0;
    }

    private static float[] cornerRadiiOf(Drawable d) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && d instanceof android.graphics.drawable.DrawableWrapper) {
            return cornerRadiiOf(((android.graphics.drawable.DrawableWrapper) d).getDrawable());
        }
        if (d instanceof android.graphics.drawable.StateListDrawable) {
            Drawable cur = d.getCurrent();
            return cur != null && cur != d ? cornerRadiiOf(cur) : null;
        }
        if (d instanceof android.graphics.drawable.LayerDrawable) {
            android.graphics.drawable.LayerDrawable l = (android.graphics.drawable.LayerDrawable) d;
            for (int i = 0; i < l.getNumberOfLayers(); i++) {
                if (l.getId(i) == android.R.id.mask) continue;
                float[] r = cornerRadiiOf(l.getDrawable(i));
                if (maxRadius(r) > 0f) return r;
            }
            return null;
        }
        if (d instanceof GradientDrawable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            GradientDrawable gd = (GradientDrawable) d;
            try {
                float[] radii = gd.getCornerRadii();
                if (maxRadius(radii) > 0f) return radii;
            } catch (Throwable ignored) {
            }
            try {
                float r = gd.getCornerRadius();
                if (r > 0f) return new float[]{r, r, r, r, r, r, r, r};
            } catch (Throwable ignored) {
            }
        }
        if (d != null && d.getClass().getName().endsWith("MaterialShapeDrawable")) {
            try {
                float tl = (Float) d.getClass().getMethod("getTopLeftCornerResolvedSize").invoke(d);
                float tr = (Float) d.getClass().getMethod("getTopRightCornerResolvedSize").invoke(d);
                float br = (Float) d.getClass().getMethod("getBottomRightCornerResolvedSize").invoke(d);
                float bl = (Float) d.getClass().getMethod("getBottomLeftCornerResolvedSize").invoke(d);
                float[] r = new float[]{tl, tl, tr, tr, br, br, bl, bl};
                if (maxRadius(r) > 0f) return r;
            } catch (Throwable ignored) {
                try {
                    Object res = d.getClass().getMethod("getTopLeftCornerResolvedSize").invoke(d);
                    if (res instanceof Float && (Float) res > 0f) {
                        float r = (Float) res;
                        return new float[]{r, r, r, r, r, r, r, r};
                    }
                } catch (Throwable ignored2) {
                }
            }
        }
        if (d != null) {
            String cn = d.getClass().getName();
            if (!cn.startsWith("android.") && !cn.startsWith("androidx.")) {
                try {
                    Field rf = findRadiiField(d.getClass());
                    if (rf != null) {
                        Object val = rf.get(d);
                        if (val instanceof float[]) {
                            float[] radii = (float[]) val;
                            if (radii.length == 8 && maxRadius(radii) > 0f) return radii;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static boolean hasUnsafeSheetContent(View v, int depth) {
        if (v instanceof android.webkit.WebView) return true;
        String name = v.getClass().getName();
        if (name.contains("Camera") || name.contains("SurfaceView")) return true;
        if (depth >= 6 || !(v instanceof ViewGroup)) return false;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0; i < g.getChildCount(); i++) {
            if (hasUnsafeSheetContent(g.getChildAt(i), depth + 1)) return true;
        }
        return false;
    }

    /** Luminous frosted glass card preserving per-corner radii inside generic bottom sheets. */
    static final class GlassCardDrawable extends Drawable {
        private final android.graphics.Paint fill = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint pressedPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint stroke = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.RectF rect = new android.graphics.RectF();
        private final android.graphics.Path path = new android.graphics.Path();
        private final float[] radii;
        private final float[] insetRadii = new float[8];
        private final float strokeW;
        private final boolean dark;
        private boolean pressed;
        private int gradH = -1;

        GlassCardDrawable(boolean dark, float radius, float density) {
            this(dark, new float[]{radius, radius, radius, radius, radius, radius, radius, radius}, density);
        }

        GlassCardDrawable(boolean dark, float[] radii, float density) {
            this.dark = dark;
            this.radii = radii != null && radii.length == 8
                    ? radii.clone() : new float[8];
            this.strokeW = Math.max(1f, 0.75f * density);
            pressedPaint.setColor(dark ? 0x1EFFFFFF : 0x14000000);
            stroke.setStyle(android.graphics.Paint.Style.STROKE);
            stroke.setStrokeWidth(strokeW);
        }

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean now = false;
            for (int s : state) {
                if (s == android.R.attr.state_pressed) now = true;
            }
            if (now == pressed) return false;
            pressed = now;
            invalidateSelf();
            return true;
        }

        @Override
        public void draw(android.graphics.Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            int h = b.height();
            if (gradH != h) {
                gradH = h;
                if (dark) {
                    fill.setShader(new android.graphics.LinearGradient(
                            0f, b.top, 0f, b.bottom,
                            new int[]{0x32FFFFFF, 0x1EFFFFFF},
                            null, android.graphics.Shader.TileMode.CLAMP));
                    stroke.setShader(new android.graphics.LinearGradient(
                            0f, b.top, 0f, b.bottom,
                            new int[]{0x62FFFFFF, 0x1EFFFFFF, 0x38FFFFFF},
                            new float[]{0f, 0.5f, 1f}, android.graphics.Shader.TileMode.CLAMP));
                } else {
                    fill.setShader(new android.graphics.LinearGradient(
                            0f, b.top, 0f, b.bottom,
                            new int[]{0x52FFFFFF, 0x2EFFFFFF},
                            null, android.graphics.Shader.TileMode.CLAMP));
                    stroke.setShader(new android.graphics.LinearGradient(
                            0f, b.top, 0f, b.bottom,
                            new int[]{0x8CFFFFFF, 0x36FFFFFF, 0x58FFFFFF},
                            new float[]{0f, 0.5f, 1f}, android.graphics.Shader.TileMode.CLAMP));
                }
            }
            rect.set(b);
            path.reset();
            path.addRoundRect(rect, radii, android.graphics.Path.Direction.CW);
            canvas.drawPath(path, fill);
            if (pressed) {
                canvas.drawPath(path, pressedPaint);
            }
            float half = strokeW / 2f;
            rect.inset(half, half);
            for (int i = 0; i < 8; i++) insetRadii[i] = Math.max(0f, radii[i] - half);
            path.reset();
            path.addRoundRect(rect, insetRadii, android.graphics.Path.Direction.CW);
            canvas.drawPath(path, stroke);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(android.graphics.ColorFilter colorFilter) {}
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    /** A row's background: clear, with a light wash while it is pressed. */
    static final class RowPress extends Drawable {
        private final android.graphics.Paint paint = new android.graphics.Paint();
        private boolean pressed;

        RowPress(boolean dark) {
            paint.setColor(dark ? 0x1FFFFFFF : 0x14000000);
        }

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean now = false;
            for (int s : state) {
                if (s == android.R.attr.state_pressed) now = true;
            }
            if (now == pressed) return false;
            pressed = now;
            invalidateSelf();
            return true;
        }

        @Override
        public void draw(android.graphics.Canvas canvas) {
            if (pressed) canvas.drawRect(getBounds(), paint);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }
}
