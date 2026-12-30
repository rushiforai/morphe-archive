package app.southstar21.extension.instagram.liquidglass;

import android.app.Activity;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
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

import app.southstar21.extension.shared.liquidglass.JellyFeel;
import app.southstar21.extension.shared.liquidglass.Spring;
import java.lang.ref.WeakReference;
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
 * <p>
 * A page opened from inside the comments (the GIF picker, the photos) comes in the same content
 * root: Instagram swaps the page inside it and gives the root a background of its own. The
 * glass goes as the comments leave and comes back with them (see {@link Watcher#frame}). The GIF
 * picker is glass too, with the comments' setting: its search field becomes a glass capsule and,
 * in dark mode, its text and icons light (Instagram keeps them dark on a light pill there).
 * <p>
 * In Material 3 Expressive the same sheets get a flat tonal surface and shapes instead, with
 * nothing behind them recorded or blurred.
 */
final class ShareSheetGlass {
    /** How often to look again for the activity's bottom sheet container while it is missing. */
    private static final long HOST_LOOKUP_MS = 1000;
    /** Frames to keep looking for the share sheet inside new content that isn't one (yet). */
    private static final int MAX_CHECKS = 20;
    /** After those frames, how often to look again, and for how long: a slow phone loads the comments late. */
    private static final long LATE_CHECK_MS = 200;
    private static final long LATE_CHECK_UNTIL_MS = 15000;

    private static final WeakHashMap<Activity, Boolean> watched = new WeakHashMap<>();

    private ShareSheetGlass() {
    }

    /** Starts watching an activity's window for the share sheet. Safe to call repeatedly. */
    static void watch(Activity activity) {
        if (watched.containsKey(activity)) return;
        watched.put(activity, Boolean.TRUE);
        View decor = activity.getWindow().getDecorView();
        decor.getViewTreeObserver().addOnPreDrawListener(new Watcher(activity, decor));
    }

    /** Resource ids, resolved once. 0 when Instagram doesn't have one. */
    static final class Ids {
        final int host, hostParent, dimmer, panel, share, recycler, stickySearch, searchRow, bottomControl,
                reshareRow, reshareRowTop, buttonContainer, comments, commentField, commentComposer,
                gifs, searchBox, gifTabs;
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
            // Another way to tell the comments: some layouts have the composer without the pull-to-dismiss frame.
            commentComposer = id(res, pkg, "comment_composer_parent_updated");
            // The GIF picker opened from the comment field.
            gifs = id(res, pkg, "direct_gifs_tray_results_container");
            searchBox = id(res, pkg, "search_box");
            gifTabs = id(res, pkg, "tab_container");
            dividers = new int[]{
                    id(res, pkg, "direct_private_share_title_divider"),
                    id(res, pkg, "direct_private_share_bottom_control_container_divider"),
                    id(res, pkg, "direct_private_share_message_view_divider"),
                    id(res, pkg, "direct_private_share_warning_bottom_divider"),
                    id(res, pkg, "divider_view"),
            };
        }

        private static int id(Resources res, String pkg, String name) {
            int id = res.getIdentifier(name, "id", "com.instagram.android");
            return id != 0 ? id : res.getIdentifier(name, "id", pkg);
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
        /** The content's background when it was last checked: Instagram gives it a new one with each page. */
        private Drawable checkedBackground;
        private int checks;
        private long checkedSince, lastLateCheck;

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
                Log.e(LiquidGlassNavBarPatch.TAG, "Sheet glass failed", t);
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


        /** The last session: Instagram can put another page in the sheet while it's still coming up. */
        private Session ended;
        private long endedAt;
        /** When a sheet that isn't styled yet was last below the screen. */
        private long belowAt = -1000;
        private final int[] place = new int[2];


        private void frame() {
            boolean share = LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.GLASS_SHARE_MENU);
            boolean comments = LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.GLASS_COMMENTS);
            boolean flatShare = !share && InstagramStyle.expressive(InstagramStyle.SHARE);
            boolean flatComments = !comments && InstagramStyle.expressive(InstagramStyle.COMMENTS);
            share |= flatShare;
            comments |= flatComments;
            ViewGroup h = share || comments ? host() : null;
            ViewGroup panel = null;
            View content = null;
            if (h != null && h.getVisibility() == View.VISIBLE) {
                panel = panelOf(h);
                if (panel != null && panel.getVisibility() == View.VISIBLE && panel.getChildCount() > 0) {
                    content = panel.getChildAt(0);
                }
            }
            if (session != null && (!session.isFor(panel, content) || !(session.comments ? comments : share)
                    || session.pageLeft())) {
                Session s = session;
                session = null;
                s.end();
                ended = s;
                endedAt = SystemClock.uptimeMillis();
                // The next page is looked for from this very frame on, so it never shows stock.
                checked = null;
            }
            if (content == null) {
                // Hidden: look again when it shows, even if it is the same content.
                checked = null;
                ended = null;
                return;
            }
            if (session == null) {
                content.getLocationInWindow(place);
                if (place[1] >= decor.getHeight() - 1) belowAt = SystemClock.uptimeMillis();
                // A new page in the same content (back from the GIF picker to the comments) comes
                // with a new background: looked at again then, however long the last one stayed.
                if (checked == null || checked.get() != content || content.getBackground() != checkedBackground) {
                    checked = new WeakReference<>(content);
                    checkedBackground = content.getBackground();
                    checks = 0;
                    checkedSince = SystemClock.uptimeMillis();
                }
                if (checks >= MAX_CHECKS) {
                    // The sheet's list can arrive long after its frame (slow phone, slow network).
                    long now = SystemClock.uptimeMillis();
                    if (now - checkedSince > LATE_CHECK_UNTIL_MS || now - lastLateCheck < LATE_CHECK_MS) return;
                    lastLateCheck = now;
                } else {
                    checks++;
                }
                boolean isComments = false;
                boolean isGifs = false;
                View found = share && ids.share != 0 ? content.findViewById(ids.share) : null;
                if (found == null && comments && ids.comments != 0) {
                    found = content.findViewById(ids.comments);
                    isComments = found != null;
                }
                if (found == null && comments && ids.commentField != 0) {
                    found = content.findViewById(ids.commentField);
                    isComments = found != null;
                }
                if (found == null && comments && ids.commentComposer != 0) {
                    found = content.findViewById(ids.commentComposer);
                    isComments = found != null;
                }
                if (found == null && comments && ids.gifs != 0) {
                    found = content.findViewById(ids.gifs);
                    isComments = isGifs = found != null;
                }
                if (found == null) return;
                checks = MAX_CHECKS;
                session = new Session(activity, ids, h, panel, content, found, isComments, isGifs,
                        isComments ? flatComments : flatShare,
                        SystemClock.uptimeMillis() - belowAt < 150);
                if (ended != null) session.goOnFrom(ended, SystemClock.uptimeMillis() - endedAt);
                ended = null;
            }
            session.frame();
        }
    }

    /** What a view looked like before the sheet was styled. */
    private static final class Saved {
        final View view;
        final Drawable background;
        final ViewOutlineProvider outline;
        final boolean clip;
        final float alpha;
        /**
         * Only the background is put back: a list's row, which Instagram may be fading in as it is
         * saved, and whose alpha it keeps itself.
         */
        final boolean backgroundOnly;

        Saved(View v, boolean backgroundOnly) {
            view = v;
            background = v.getBackground();
            outline = v.getOutlineProvider();
            clip = v.getClipToOutline();
            alpha = v.getAlpha();
            this.backgroundOnly = backgroundOnly;
        }

        void restore() {
            // Only over what the glass put there: a background Instagram has set since (the next
            // page's, in the same content) is its own and stays.
            Drawable now = view.getBackground();
            if (now != background && (now == null || isOurs(now))) view.setBackground(background);
            if (backgroundOnly) return;
            if (view.getOutlineProvider() != outline) view.setOutlineProvider(outline);
            if (view.getClipToOutline() != clip) view.setClipToOutline(clip);
            if (view.getAlpha() != alpha) view.setAlpha(alpha);
        }
    }

    /** A round button that's held, or on its way back, in Jelly mode. */
    private static final class HeldButton {
        final View box;
        /** Its icon, which Instagram makes smaller under a finger. */
        private final View icon;
        private float iconWas = 1f;
        private final Spring swell = new Spring(460f, JellyFeel.DAMPING, 0.0005f);
        /** The views around it that cut off what's outside them, up to the list. */
        private final ArrayList<ViewGroup> unclipped = new ArrayList<>();

        HeldButton(View box, ViewGroup list) {
            this.box = box;
            icon = icon(box);
            swell.snap(1f);
            for (Object p = box.getParent(); p instanceof ViewGroup; p = ((ViewGroup) p).getParent()) {
                ViewGroup g = (ViewGroup) p;
                if (g.getClipChildren()) {
                    unclipped.add(g);
                    g.setClipChildren(false);
                }
                if (g == list) break;
            }
        }

        /**
         * Instagram doesn't mark these buttons as pressed, it only shrinks their icon: small and
         * not on its way back, there's a finger on it.
         */
        static boolean pressed(View box) {
            View icon = icon(box);
            return ((ShareCapsuleDrawable) box.getBackground()).held() || icon != null && icon.getScaleX() < 0.98f;
        }

        private static View icon(View box) {
            return box instanceof ViewGroup ? ((ViewGroup) box).getChildAt(0) : null;
        }

        /** False once it's back at its size. */
        boolean step(float dt) {
            float size = icon != null ? icon.getScaleX() : 1f;
            boolean back = size > iconWas + 0.0005f;
            iconWas = size;
            boolean down = box.isAttachedToWindow() && box.getBackground() instanceof ShareCapsuleDrawable
                    && !back && pressed(box);
            swell.target = down ? JellyFeel.Sheet.BUTTON : 1f;
            swell.step(dt);
            if (!down && swell.isAtRest()) {
                end();
                return false;
            }
            box.setScaleX(swell.value);
            box.setScaleY(swell.value);
            // Held still, it needs no more frames.
            if (!swell.isAtRest()) box.postInvalidateOnAnimation();
            return true;
        }

        void end() {
            box.setScaleX(1f);
            box.setScaleY(1f);
            for (int i = 0; i < unclipped.size(); i++) unclipped.get(i).setClipChildren(true);
            unclipped.clear();
        }
    }

    /** A text's or an icon's colors before the GIF picker's search field was made light. */
    private static final class SavedColors {
        final View view;
        final android.content.res.ColorStateList text, hint;
        final android.graphics.ColorFilter filter;

        SavedColors(View v) {
            view = v;
            if (v instanceof android.widget.TextView) {
                text = ((android.widget.TextView) v).getTextColors();
                hint = ((android.widget.TextView) v).getHintTextColors();
                filter = null;
            } else {
                text = hint = null;
                filter = v instanceof android.widget.ImageView ? ((android.widget.ImageView) v).getColorFilter() : null;
            }
        }

        void restore() {
            if (view instanceof android.widget.TextView) {
                android.widget.TextView t = (android.widget.TextView) view;
                if (text != null) t.setTextColor(text);
                if (hint != null) t.setHintTextColor(hint);
            } else if (view instanceof android.widget.ImageView) {
                ((android.widget.ImageView) view).setColorFilter(filter);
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
    private static final class Session implements ViewTreeObserver.OnGlobalLayoutListener {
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
        /** The view that told the sheet apart (the share list, the comment list or field): it goes with its page. */
        private final WeakReference<View> page;
        /** The comments sheet (or the GIF picker opened from it), else the share sheet. */
        final boolean comments;
        /** The GIF picker, styled with the comments' glass. */
        private final boolean gifs;
        private final ArrayList<SavedColors> savedColors = new ArrayList<>();
        /** Views the glass hid (the GIF picker's one-tab bar), shown again at the end. */
        private final ArrayList<WeakReference<View>> hidden = new ArrayList<>();
        private final View decor;
        private final float density;
        /** From the Glass studio, read when the sheet opens: glass on the share buttons, on the comment field. */
        private final boolean glassButtons, glassField;
        private final ArrayList<Saved> saved = new ArrayList<>();

        /** Material 3 Expressive in place of glass: its colors once the sheet is styled. */
        private final boolean flat;
        private ExpressiveColors colors;
        private ExpressiveSheet shapes;
        /** The sheet's own background, whichever of the two it has. */
        private Drawable surface;
        private ShareGlassDrawable glass;
        private ShareGlassDrawable.Band band;
        private ShareGlassDrawable.Strip strip;
        private View bandView;
        private final Rows recipients = new Rows();
        private final Rows actions = new Rows();
        private boolean styled;
        private boolean dark;
        private boolean layoutChanged;
        private long restyledAt;
        private long refreshedAt;
        private final int[] loc = new int[2];
        private int lastX = Integer.MIN_VALUE, lastY, lastW, lastH;
        private final float[] bandOff = new float[2];
        /** Jelly mode: the sheet's own motion on top of Instagram's, or null. */
        private SheetRise rise;
        private long risenAt;
        /** The sheet was below the screen just before it was looked at, so it's coming up now. */
        private final boolean fromBelow;
        /** How far what's on the sheet is scrolled down, px. */
        private int scrolled;
        private final ArrayList<HeldButton> held = new ArrayList<>();
        private long heldAt;
        private float lastBandX = Float.NaN, lastBandY = Float.NaN;

        Session(Activity activity, Ids ids, ViewGroup host, ViewGroup panel, View content, View page, boolean comments,
                boolean gifs, boolean flat, boolean fromBelow) {
            this.flat = flat;
            this.fromBelow = fromBelow;
            this.activity = activity;
            this.ids = ids;
            this.host = host;
            this.panel = panel;
            this.content = content;
            this.page = new WeakReference<>(page);
            this.comments = comments;
            this.gifs = gifs;
            this.decor = activity.getWindow().getDecorView();
            this.density = activity.getResources().getDisplayMetrics().density;
            this.glassButtons = flat || comments || GlassLook.get(GlassLook.SHARE_BUTTONS);
            this.glassField = flat || !comments || GlassLook.get(GlassLook.COMMENTS_FIELD);
        }

        /** Jelly mode's motion goes on from the page before this one, which ended {@code ago} ms ago. */
        void goOnFrom(Session before, long ago) {
            rise = flat ? null : SheetRise.goingOn(before.rise, ago);
            if (rise != null) risenAt = before.risenAt;
        }

        boolean isFor(View panel, View content) {
            return this.panel == panel && this.content == content && content.isAttachedToWindow();
        }

        /**
         * Whether the sheet's page has left its content: Instagram opened another one in it (the
         * GIF picker, the photos), taking the comments out and putting a background of its own
         * over the glass. Left styled, the picker lost its own background and its search text
         * didn't show, and back on the comments they stayed solid.
         */
        boolean pageLeft() {
            if (!styled) return false;
            if (content.getBackground() != surface) return true;
            View p = page.get();
            if (p == null || !p.isAttachedToWindow()) return true;
            for (Object v = p; v instanceof View; v = ((View) v).getParent()) if (v == content) return false;
            return true;
        }

        void frame() {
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
            if (flat) {
                shapes.frame();
                return;
            }
            rise();
            holdButtons();
            keepFresh();
        }

        /** Jelly mode: the sheet comes up domed, lands softly and gets rounder on its way out. */
        private void rise() {
            if (rise == null) return;
            long now = System.nanoTime();
            // After a pause of the app it goes on from where it was, rather than being over.
            float dt = risenAt == 0 ? 1f / 120f : Math.min(1f / 30f, (now - risenAt) / 1e9f);
            risenAt = now;
            boolean rested = rise.atRest();
            content.getLocationInWindow(loc);
            rise.step(dt, loc[1], decor.getHeight());
            if (rested && !rise.atRest() && !LiquidGlassNavBarPatch.jelly(activity)) rise.stop();
            if (rested && rise.atRest()) return;
            scrollTo(Math.round(rise.contentBehind()));
            // The last one draws the plain edge again.
            glass.setRise(rise.atRest() ? null : rise, loc[1] == lastY && loc[0] == lastX
                    && SystemClock.uptimeMillis() - refreshedAt < REFRESH_MS);
            content.invalidate();
            if (strip != null) strip.invalidateSelf();
            if (bandView != null) bandView.invalidate();
            if (!rise.atRest()) content.postInvalidateOnAnimation();
        }

        /**
         * What's on the sheet, {@code by} px lower: a scroll moves all of it, touches included, and
         * neither its background nor anything Instagram moves itself.
         */
        private void scrollTo(int by) {
            int at = content.getScrollY();
            // Someone else scrolled it: it's theirs. Only put back to 0, it goes on from there.
            if (at != -scrolled && at != 0) return;
            scrolled = by;
            if (at != -by) content.setScrollY(-by);
        }

        /** Jelly mode: a round button swells a little with its icon while it's held. */
        private void holdButtons() {
            ViewGroup row = actions.list;
            if (comments || row == null) return;
            for (int i = 0, n = row.getChildCount(); i < n; i++) {
                View box = ids.buttonContainer != 0 ? row.getChildAt(i).findViewById(ids.buttonContainer) : null;
                if (box == null || !(box.getBackground() instanceof ShareCapsuleDrawable)
                        || heldBy(box) || !HeldButton.pressed(box)) continue;
                if (!LiquidGlassNavBarPatch.jelly(activity)) return;
                held.add(new HeldButton(box, row));
            }
            if (held.isEmpty()) {
                heldAt = 0;
                return;
            }
            long now = SystemClock.uptimeMillis();
            float dt = heldAt == 0 ? 1f / 120f : Math.min(1f / 30f, (now - heldAt) / 1000f);
            heldAt = now;
            for (int i = held.size() - 1; i >= 0; i--) if (!held.get(i).step(dt)) held.remove(i);
        }

        private boolean heldBy(View box) {
            for (int i = 0; i < held.size(); i++) if (held.get(i).box == box) return true;
            return false;
        }

        /** Styles the sheet. False when it isn't laid out yet: tried again next frame, before it draws. */
        private boolean style() {
            if (content.getWidth() <= 0 || content.getHeight() <= 0) return false;
            dark = readDark();
            if (flat) {
                colors = ExpressiveColors.now(activity, dark);
                shapes = new ExpressiveSheet(activity, content, colors);
                save(content);
                surface = new Surface(colors.surfaceContainer, 28 * density);
                content.setBackground(surface);
                content.setClipToOutline(false);
                restyle();
                content.getViewTreeObserver().addOnGlobalLayoutListener(this);
                return true;
            }
            glass = new ShareGlassDrawable(content, density, comments ? GlassLook.COMMENTS : GlassLook.SHARE);
            View dimmer = ids.dimmer != 0 ? host.findViewById(ids.dimmer) : null;
            glass.setSkip(dimmer);
            glass.setDark(dark);
            // The glass is only cut to other shapes than a rounded one from Android 13 on.
            if (rise == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    && LiquidGlassNavBarPatch.jelly(activity)) {
                rise = new SheetRise(density, fromBelow);
            }
            save(content);
            surface = glass;
            content.setBackground(glass);
            content.setClipToOutline(false);
            restyle();
            // The container ends above the gesture bar: the glass goes on below it in the
            // window's overlay, so the sheet reaches the bottom of the screen like on iOS.
            strip = new ShareGlassDrawable.Strip(glass, host, content);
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
            if (l < 0f) l = luminance(panel.getBackground());
            if (l >= 0f) return l < 0.4f;
            int mode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return mode == Configuration.UI_MODE_NIGHT_YES;
        }

        /** The parts that can come and go: cleared backgrounds, dividers, search field, action row. */
        private void restyle() {
            int width = content.getWidth();
            // Before the backgrounds go: the search pill is one of them, and becomes the capsule.
            if (gifs) gifSearch();
            clearBackgrounds(content, width, 0);
            for (int d : ids.dividers) {
                if (d == 0) continue;
                View v = content.findViewById(d);
                if (v != null && v.getAlpha() != 0f) {
                    save(v);
                    v.setAlpha(0f);
                }
            }
            if (gifs) {
                gifTabs();
                return;
            }
            if (comments) {
                if (glassField) commentField();
                if (flat) {
                    shapes.comments();
                    recipients.set(shapes.rows());
                }
                return;
            }
            searchField();
            actionRow();
            View r = ids.recycler != 0 ? content.findViewById(ids.recycler) : null;
            recipients.set(r instanceof ViewGroup ? (ViewGroup) r : null);
            View a = ids.reshareRow != 0 ? content.findViewById(ids.reshareRow) : null;
            if (a == null && ids.reshareRowTop != 0) a = content.findViewById(ids.reshareRowTop);
            actions.set(a instanceof ViewGroup ? (ViewGroup) a : null);
            if (flat) shapes.share(recipients.list);
        }

        private void save(View v) {
            save(v, false);
        }

        private void save(View v, boolean backgroundOnly) {
            for (int i = 0, n = saved.size(); i < n; i++) {
                if (saved.get(i).view == v) return;
            }
            saved.add(new Saved(v, backgroundOnly));
        }

        /**
         * Clears the solid backgrounds covering most of the sheet's width (the sheet's surface, the
         * list's), so the glass shows through. The rows of lists are handled as they come.
         */
        private void clearBackgrounds(View v, int width, int depth) {
            if (v != content && v.getId() != ids.stickySearch && v.getId() != ids.bottomControl
                    && v.getWidth() >= width * 0.5f && isSolid(v.getBackground())) {
                save(v);
                v.setBackground(null);
            }
            if (depth >= 6 || !(v instanceof ViewGroup) || isList(v)) return;
            if (v.getId() == ids.stickySearch) return;
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) clearBackgrounds(g.getChildAt(i), width, depth + 1);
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
            field.setBackground(field(bg));
        }

        /**
         * The GIF picker's search pill becomes a glass capsule. In dark mode Instagram keeps it
         * light with dark text, which on the glass couldn't be read: the text, hint and icons in
         * it turn light.
         */
        private void gifSearch() {
            View box = ids.searchBox != 0 ? content.findViewById(ids.searchBox) : null;
            View field = box != null && ids.searchRow != 0 ? box.findViewById(ids.searchRow) : null;
            if (field == null) return;
            Drawable bg = field.getBackground();
            if (bg instanceof ShareCapsuleDrawable) {
                ((ShareCapsuleDrawable) bg).setDark(dark);
            } else if (bg != null) {
                save(field);
                field.setBackground(field(bg));
            }
            if (dark) lighten(field, 0);
        }

        private static final int LIGHT_TEXT = 0xFFF5F5F5;
        private static final int LIGHT_HINT = 0xFFA8A8A8;
        private static final android.graphics.ColorFilter LIGHT_ICON =
                new android.graphics.PorterDuffColorFilter(LIGHT_HINT, android.graphics.PorterDuff.Mode.SRC_IN);

        /** Light text, hints and icons inside {@code v}, the colors saved to be put back. */
        private void lighten(View v, int depth) {
            if (v instanceof android.widget.TextView) {
                android.widget.TextView t = (android.widget.TextView) v;
                // The field you type in gets light text; the animated hint lines are hints.
                boolean editable = v instanceof android.widget.EditText;
                int want = editable ? LIGHT_TEXT : LIGHT_HINT;
                if (t.getCurrentTextColor() != want || t.getCurrentHintTextColor() != LIGHT_HINT) {
                    saveColors(v);
                    t.setTextColor(want);
                    t.setHintTextColor(LIGHT_HINT);
                }
            } else if (v instanceof android.widget.ImageView) {
                android.widget.ImageView i = (android.widget.ImageView) v;
                if (i.getColorFilter() != LIGHT_ICON) {
                    saveColors(v);
                    i.setColorFilter(LIGHT_ICON);
                }
            }
            if (depth >= 4 || !(v instanceof ViewGroup)) return;
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) lighten(g.getChildAt(i), depth + 1);
        }

        /**
         * The GIF picker's tab bar at the bottom: a white bar with one dark GIF tab, which switches
         * to nothing. On the glass it is hidden and the GIFs run on to the sheet's bottom; with
         * more than one tab it stays, on the glass, its icons light in dark mode.
         */
        private void gifTabs() {
            View tabs = ids.gifTabs != 0 ? content.findViewById(ids.gifTabs) : null;
            if (!(tabs instanceof ViewGroup)) return;
            ViewGroup g = (ViewGroup) tabs;
            int shown = 0;
            for (int i = 0; i < g.getChildCount(); i++) if (g.getChildAt(i).getVisibility() == View.VISIBLE) shown++;
            if (shown <= 1) {
                if (tabs.getVisibility() != View.GONE) {
                    tabs.setVisibility(View.GONE);
                    hidden.add(new WeakReference<>(tabs));
                }
                return;
            }
            if (!dark) return;
            for (int i = 0; i < g.getChildCount(); i++) {
                View c = g.getChildAt(i);
                if (!(c instanceof android.widget.ImageView)) continue;
                android.widget.ImageView icon = (android.widget.ImageView) c;
                if (icon.getColorFilter() == INVERT) continue;
                saveColors(icon);
                icon.setColorFilter(INVERT);
            }
        }

        /** Turns a dark icon with light lettering (the GIF tab's) into a light one with dark lettering. */
        private static final android.graphics.ColorFilter INVERT = new android.graphics.ColorMatrixColorFilter(new float[]{
                -1, 0, 0, 0, 255,
                0, -1, 0, 0, 255,
                0, 0, -1, 0, 255,
                0, 0, 0, 1, 0,
        });

        private void saveColors(View v) {
            for (int i = 0, n = savedColors.size(); i < n; i++) {
                if (savedColors.get(i).view == v) return;
            }
            savedColors.add(new SavedColors(v));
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
            field.setBackground(field(bg));
        }

        private static final Rect noInsets = new Rect();

        /** What a field's own pill becomes: glass, or a flat tone. */
        private Drawable field(Drawable own) {
            return flat ? ShareCapsuleDrawable.flat(density, app.southstar21.extension.shared.settings.ColorMath.mix(
                    colors.surfaceContainer, colors.onSurface, 0.09f), solidInsets(own))
                    : new ShareCapsuleDrawable(density, dark, solidInsets(own), glass);
        }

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
            if (flat) {
                if (bottom.getBackground() instanceof Surface) return;
                save(bottom);
                bottom.setBackground(new Surface(colors.surfaceContainer, 0f));
                clearBackgrounds(bottom, bottom.getWidth(), 0);
                return;
            }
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
                save(v, true);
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
                ShareCapsuleDrawable capsule = flat
                        ? ExpressiveSheet.action(colors, density)
                        : new ShareCapsuleDrawable(density, dark, noInsets, glass);
                save(box, true);
                box.setBackground(capsule);
                capsule.setOriginal(bg);
            }
            // Colored now, or whenever Instagram colors it.
            if (flat) shapes.appDisc(box);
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

        @Override
        public void onGlobalLayout() {
            layoutChanged = true;
        }

        /** Puts back everything the session changed. */
        void end() {
            if (content.getViewTreeObserver().isAlive()) {
                content.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
            if (shapes != null) shapes.end();
            for (int i = 0; i < held.size(); i++) held.get(i).end();
            held.clear();
            scrollTo(0);
            if (strip != null) {
                decor.getOverlay().remove(strip);
                strip = null;
            }
            for (int i = saved.size() - 1; i >= 0; i--) {
                try {
                    saved.get(i).restore();
                } catch (Throwable t) {
                    Log.w(LiquidGlassNavBarPatch.TAG, "Could not restore a share sheet view", t);
                }
            }
            saved.clear();
            for (int i = savedColors.size() - 1; i >= 0; i--) {
                try {
                    savedColors.get(i).restore();
                } catch (Throwable t) {
                    Log.w(LiquidGlassNavBarPatch.TAG, "Could not restore a GIF picker color", t);
                }
            }
            savedColors.clear();
            for (WeakReference<View> ref : hidden) {
                View v = ref.get();
                if (v != null && v.getVisibility() == View.GONE) v.setVisibility(View.VISIBLE);
            }
            hidden.clear();
            styled = false;
        }
    }

    /** A background the glass puts on a view. */
    static boolean isOurs(Drawable d) {
        return d instanceof ShareGlassDrawable || d instanceof ShareCapsuleDrawable
                || d instanceof ShareGlassDrawable.Band || d instanceof RowPress || d instanceof Surface;
    }

    /** Material 3 Expressive's flat sheet, or a part of it. */
    private static final class Surface extends GradientDrawable {
        Surface(int color, float cornerPx) {
            setColor(color);
            setCornerRadii(new float[]{cornerPx, cornerPx, cornerPx, cornerPx, 0, 0, 0, 0});
        }
    }

    /** True for a plain color or a GradientDrawable shape with a solid fill. */
    static boolean isSolid(Drawable d) {
        if (d instanceof ColorDrawable) return Color.alpha(((ColorDrawable) d).getColor()) > 0;
        if (d instanceof GradientDrawable) {
            android.content.res.ColorStateList c = ((GradientDrawable) d).getColor();
            return c != null && Color.alpha(c.getDefaultColor()) > 0;
        }
        if (d instanceof android.graphics.drawable.InsetDrawable) {
            return isSolid(((android.graphics.drawable.InsetDrawable) d).getDrawable());
        }
        return false;
    }

    /** A row background that hides the glass: a solid color, or a state list or ripple over one. */
    static boolean isOpaqueish(Drawable d) {
        if (isSolid(d)) return true;
        if (d instanceof android.graphics.drawable.StateListDrawable) {
            Drawable cur = d.getCurrent();
            return cur != null && cur != d && isSolid(cur);
        }
        if (d instanceof android.graphics.drawable.LayerDrawable) {
            android.graphics.drawable.LayerDrawable l = (android.graphics.drawable.LayerDrawable) d;
            for (int i = 0; i < l.getNumberOfLayers(); i++) {
                if (l.getId(i) == android.R.id.mask) continue;
                if (isSolid(l.getDrawable(i))) return true;
            }
        }
        return false;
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
        int color = 0;
        if (d instanceof android.graphics.drawable.InsetDrawable) d = ((android.graphics.drawable.InsetDrawable) d).getDrawable();
        if (d instanceof ColorDrawable) color = ((ColorDrawable) d).getColor();
        else if (d instanceof GradientDrawable && ((GradientDrawable) d).getColor() != null) {
            color = ((GradientDrawable) d).getColor().getDefaultColor();
        }
        if (Color.alpha(color) < 0x80) return -1f;
        return (0.2126f * Color.red(color) + 0.7152f * Color.green(color) + 0.0722f * Color.blue(color)) / 255f;
    }

    static boolean isList(View v) {
        String n = v.getClass().getName();
        return n.contains("RecyclerView") || n.contains("ListView") || n.contains("ScrollView");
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
