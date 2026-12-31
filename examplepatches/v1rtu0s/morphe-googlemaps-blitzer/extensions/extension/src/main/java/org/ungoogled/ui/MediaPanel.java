package org.ungoogled.ui;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.graphics.Rect;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.LinearLayout;

import java.lang.ref.WeakReference;

/**
 * Navigation's media panel (issue #136). Opening it grows the bottom sheet / shows the media card; Maps lifts
 * the speedometer on the left above it but can leave the right-hand button column behind or covered by the
 * media card -- hiding the media button, the only control that closes the panel again. While the panel is open
 * (or closing), this lifts the button column smoothly above the visible media card/sheet with Z-order priority
 * and unclipped touch bounds so the close button always remains visible and clickable.
 */
public final class MediaPanel {
    /** id/nav_sheet, id/header and id/media_app_remote_control: populated at patch time via Res.*. */
    private static final int NAV_SHEET = Res.id_nav_sheet != 0 ? Res.id_nav_sheet : 0x7f0b06c5;
    private static final int HEADER = Res.id_header != 0 ? Res.id_header : 0x7f0b04a5;
    private static final int MEDIA_CARD = Res.id_media_app_remote_control != 0 ? Res.id_media_app_remote_control : 0x7f0b062a;
    /** string/MINIMIZE_MEDIA_REMOTE_CONTROL_CONTENT_DESCRIPTION, string/EXPAND_..., string/MEDIA_BROWSE. */
    private static final int MINIMIZE = Res.string_MINIMIZE_MEDIA_REMOTE_CONTROL_CONTENT_DESCRIPTION != 0
            ? Res.string_MINIMIZE_MEDIA_REMOTE_CONTROL_CONTENT_DESCRIPTION : 0x7f14136e;
    private static final int EXPAND = Res.string_EXPAND_MEDIA_REMOTE_CONTROL_CONTENT_DESCRIPTION != 0
            ? Res.string_EXPAND_MEDIA_REMOTE_CONTROL_CONTENT_DESCRIPTION : 0x7f140c75;
    private static final int BROWSE = Res.string_MEDIA_BROWSE;

    private static final float GAP_DP = 12f;
    private static final float Z_BUMP_DP = 4f;
    private static final long FIND_RETRY_MS = 250L;

    private static WeakReference<View> decor = new WeakReference<>(null);
    private static WeakReference<View> button = new WeakReference<>(null), column = new WeakReference<>(null);
    private static WeakReference<View> sheet = new WeakReference<>(null);
    private static WeakReference<View> mediaCard = new WeakReference<>(null);
    private static WeakReference<View> sheetHeader = new WeakReference<>(null);
    private static String minimize, expand, browse;
    private static int navSheetId, headerId, mediaCardId;
    private static boolean lifting;
    private static long lastFindElapsedMs;

    private MediaPanel() {}

    /** Named listener avoiding D8 anonymous-class issues. */
    private static final class PreDrawWatcher implements ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<View> rootRef;

        PreDrawWatcher(View root) {
            this.rootRef = new WeakReference<>(root);
        }

        @Override
        public boolean onPreDraw() {
            View root = rootRef.get();
            if (root == null || decor.get() != root || !root.isAttachedToWindow()) {
                if (root != null) {
                    try {
                        root.getViewTreeObserver().removeOnPreDrawListener(this);
                    } catch (Throwable ignored) {}
                }
                return true;
            }
            follow();
            return true;
        }
    }

    /** The media button's state changed (or was set), with the button's Context (or View). */
    public static void changed(Object contextOrView) {
        try {
            Context ctx = contextOrView instanceof Context ? (Context) contextOrView
                    : (contextOrView instanceof View ? ((View) contextOrView).getContext() : null);
            Activity a = activityOf(ctx);
            View d = a != null && a.getWindow() != null ? a.getWindow().getDecorView() : Shapes.pickDecor(Shapes.rootViews());
            if (d == null) return;

            Context resCtx = a != null ? a : (ctx != null ? ctx : d.getContext());
            ensureIdsAndStrings(resCtx);

            if (decor.get() != d) {
                decor = new WeakReference<>(d);
                button = new WeakReference<>(null);
                column = new WeakReference<>(null);
                sheet = new WeakReference<>(null);
                mediaCard = new WeakReference<>(null);
                sheetHeader = new WeakReference<>(null);
                lifting = false;
                d.getViewTreeObserver().addOnPreDrawListener(new PreDrawWatcher(d));
            }
            lastFindElapsedMs = 0L;
            d.post(MediaPanel::find);
            d.invalidate();
        } catch (Throwable t) {
            android.util.Log.w("UA", "media panel", t);
        }
    }

    private static void ensureIdsAndStrings(Context ctx) {
        if (ctx == null) return;
        Resources res = ctx.getResources();
        String pkg = ctx.getPackageName();
        if (navSheetId == 0) navSheetId = resolveId(res, pkg, "nav_sheet", "id", NAV_SHEET);
        if (headerId == 0) headerId = resolveId(res, pkg, "header", "id", HEADER);
        if (mediaCardId == 0) mediaCardId = resolveId(res, pkg, "media_app_remote_control", "id", MEDIA_CARD);
        if (minimize == null) {
            int minId = resolveId(res, pkg, "MINIMIZE_MEDIA_REMOTE_CONTROL_CONTENT_DESCRIPTION", "string", MINIMIZE);
            try { minimize = ctx.getString(minId); } catch (Throwable ignored) {}
        }
        if (expand == null) {
            int expId = resolveId(res, pkg, "EXPAND_MEDIA_REMOTE_CONTROL_CONTENT_DESCRIPTION", "string", EXPAND);
            try { expand = ctx.getString(expId); } catch (Throwable ignored) {}
        }
    }

    private static int resolveId(Resources res, String pkg, String name, String defType, int fallbackId) {
        try {
            int resolved = res.getIdentifier(name, defType, pkg);
            if (resolved != 0) return resolved;
        } catch (Throwable ignored) {}
        return fallbackId;
    }

    private static void find() {
        View d = decor.get();
        if (d == null || !d.isAttachedToWindow()) return;
        ensureIdsAndStrings(d.getContext());

        View s = d.findViewById(navSheetId);
        if (s != null) sheet = new WeakReference<>(s);

        View card = s != null ? s.findViewById(mediaCardId) : null;
        if (card == null) card = d.findViewById(mediaCardId);
        if (card != null) mediaCard = new WeakReference<>(card);

        View header = s != null ? s.findViewById(headerId) : null;
        if (header == null) header = d.findViewById(headerId);
        if (header != null) sheetHeader = new WeakReference<>(header);

        View b = withLabel(d);
        if (b == null) {
            View prevB = button.get();
            if (prevB != null && prevB.isAttachedToWindow()) {
                b = prevB;
            }
        }
        if (b == null) return;

        View c = findColumnContainer(b, d);
        if (c == null) return;

        View old = column.get();
        if (old != null && old != c) {
            old.setTranslationY(0f);
            old.setTranslationZ(0f);
        }
        allowUnclippedPath(c, d);
        button = new WeakReference<>(b);
        column = new WeakReference<>(c);
        d.invalidate();
    }

    /**
     * Locates the vertical button column holding the media button, promoting through any
     * tight wrapper ViewGroup so translating moves both rendering and touch hit-testing bounds.
     */
    private static View findColumnContainer(View b, View d) {
        int dw = d.getWidth();
        int dh = d.getHeight();
        View c = null;
        for (ViewParent p = b.getParent(); p instanceof View; p = p.getParent()) {
            View v = (View) p;
            if (v == d) break;
            if (v instanceof LinearLayout && ((LinearLayout) v).getOrientation() == LinearLayout.VERTICAL) {
                c = v;
                break;
            }
        }
        if (c == null) {
            ViewParent p = b.getParent();
            if (p instanceof View && p != d) {
                c = (View) p;
            } else {
                c = b;
            }
        }
        // If c sits inside a tight wrapper whose own parent spans vertically, move the tight wrapper
        // so touches on the lifted column stay inside the parent's hit rectangle.
        while (c.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) c.getParent();
            if (parent == d) break;
            if (dw > 0 && parent.getWidth() > Math.round(dw * 0.45f)) break;
            if (dh > 0 && parent.getHeight() > Math.round(dh * 0.65f)) break;
            if (parent.getHeight() > c.getHeight() + Math.round(64f * d.getResources().getDisplayMetrics().density)) break;
            if (!(parent.getParent() instanceof ViewGroup)) break;
            c = parent;
        }
        return c;
    }

    private static void allowUnclippedPath(View from, View decorView) {
        View cur = from;
        while (cur != null && cur != decorView) {
            if (cur instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) cur;
                try {
                    vg.setClipChildren(false);
                    vg.setClipToPadding(false);
                } catch (Throwable ignored) {}
            }
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }
    }

    /** The media button: the view labelled Expand or Minimize media controls. */
    private static View withLabel(View v) {
        CharSequence label = v.getContentDescription();
        if (label != null) {
            String text = label.toString().trim();
            if ((minimize != null && text.equals(minimize)) || (expand != null && text.equals(expand))) {
                return v;
            }
            if ((minimize == null || expand == null) && text.toLowerCase(java.util.Locale.US).contains("media remote control")) {
                return v;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View found = withLabel(g.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    /** Before every frame: keeps the media button column above the media card / expanded sheet. */
    private static void follow() {
        View d = decor.get();
        if (d == null || !d.isAttachedToWindow()) return;

        View c = column.get(), b = button.get(), s = sheet.get();
        if (c == null || b == null || !c.isAttachedToWindow() || !b.isAttachedToWindow()
                || (s != null && !s.isAttachedToWindow())) {
            if (c != null && c.isAttachedToWindow()) {
                c.setTranslationY(0f);
                c.setTranslationZ(0f);
            }
            long now = SystemClock.uptimeMillis();
            if (now - lastFindElapsedMs >= FIND_RETRY_MS) {
                lastFindElapsedMs = now;
                find();
            }
            c = column.get();
            b = button.get();
            s = sheet.get();
            if (c == null || b == null || !c.isAttachedToWindow() || !b.isAttachedToWindow()) return;
        }

        CharSequence label = b.getContentDescription();
        String labelStr = label != null ? label.toString().trim() : "";
        boolean open = minimize != null && labelStr.equals(minimize);

        View card = mediaCard.get();
        if (card == null || !card.isAttachedToWindow()) {
            card = s != null ? s.findViewById(mediaCardId) : d.findViewById(mediaCardId);
            if (card == null) card = d.findViewById(mediaCardId);
            if (card != null) mediaCard = new WeakReference<>(card);
        }

        View header = sheetHeader.get();
        if (header == null || !header.isAttachedToWindow()) {
            header = s != null ? s.findViewById(headerId) : d.findViewById(headerId);
            if (header == null) header = d.findViewById(headerId);
            if (header != null) sheetHeader = new WeakReference<>(header);
        }

        float density = d.getResources().getDisplayMetrics().density;
        int gapPx = Math.round(GAP_DP * density);

        int[] at = new int[2];
        float curTransY = c.getTranslationY();

        c.getLocationOnScreen(at);
        int colLeft = at[0];
        int colTopBase = Math.round(at[1] - curTransY);
        int colRight = at[0] + c.getWidth();
        int colBottomBase = Math.round(at[1] + c.getHeight() - curTransY);

        b.getLocationOnScreen(at);
        int btnTopBase = Math.round(at[1] - curTransY);
        int btnBottomBase = Math.round(at[1] + b.getHeight() - curTransY);

        boolean cardVisible = card != null && card.isShown() && card.getHeight() > 0 && card.getAlpha() > 0.02f;
        int cardLeft = 0, cardTop = 0, cardRight = 0, cardBottom = 0;
        float maxObstacleZ = 0f;
        if (cardVisible) {
            card.getLocationOnScreen(at);
            cardLeft = at[0];
            cardTop = at[1];
            cardRight = at[0] + card.getWidth();
            cardBottom = at[1] + card.getHeight();
            maxObstacleZ = Math.max(maxObstacleZ, card.getZ());
        }

        boolean headerVisible = header != null && header.isShown() && header.getHeight() > 0 && header.getAlpha() > 0.02f;
        int headerLeft = 0, headerTop = 0, headerRight = 0, headerHeight = 0;
        if (headerVisible) {
            header.getLocationOnScreen(at);
            headerLeft = at[0];
            headerTop = at[1];
            headerRight = at[0] + header.getWidth();
            headerHeight = header.getHeight();
            maxObstacleZ = Math.max(maxObstacleZ, header.getZ());
        }

        // Fallback obstacle bounds if ID lookup failed or Maps rendered media inside a child sheet container
        int fallbackSheetTop = Integer.MAX_VALUE;
        int fallbackSheetLeft = 0, fallbackSheetRight = 0, fallbackSheetBottom = 0;
        if ((open || lifting) && s != null && s.isShown() && (!cardVisible && !headerVisible)) {
            int[] found = findVisibleBottomPanelBounds(s, d, colLeft, colRight, Math.round(40f * density));
            if (found != null) {
                fallbackSheetLeft = found[0];
                fallbackSheetTop = found[1];
                fallbackSheetRight = found[2];
                fallbackSheetBottom = found[3];
                maxObstacleZ = Math.max(maxObstacleZ, s.getZ());
            }
        } else if (s != null && s.isShown()) {
            maxObstacleZ = Math.max(maxObstacleZ, s.getZ());
        }

        int safeTopY = safeTopOnScreen(d);
        float lift = computeLiftPx(
                colLeft, colRight, colBottomBase,
                btnTopBase, btnBottomBase,
                open, lifting,
                cardVisible, cardLeft, cardTop, cardRight, cardBottom,
                headerVisible, headerLeft, headerTop, headerRight, headerHeight,
                fallbackSheetTop != Integer.MAX_VALUE, fallbackSheetLeft, fallbackSheetTop, fallbackSheetRight, fallbackSheetBottom,
                safeTopY, gapPx);

        lifting = open || cardVisible || lift < -1f;

        if (Math.abs(c.getTranslationY() - lift) > 0.5f) {
            c.setTranslationY(lift);
        }
        float wantZ = lift < -1f ? Math.max(0f, (maxObstacleZ - c.getElevation()) + Z_BUMP_DP * density) : 0f;
        if (Math.abs(c.getTranslationZ() - wantZ) > 0.5f) {
            c.setTranslationZ(wantZ);
        }
    }

    /**
     * Pure-geometry lift calculation (package-private for JVM unit verification).
     * Returns <= 0f pixels of vertical translation needed so the media button clears any overlapping
     * media card or lifted sheet header, while never pushing the media button itself off-screen above safeTopY.
     */
    static float computeLiftPx(
            int colLeft, int colRight, int colBottomBase,
            int btnTopBase, int btnBottomBase,
            boolean open, boolean wasLifting,
            boolean cardVisible, int cardLeft, int cardTop, int cardRight, int cardBottom,
            boolean headerVisible, int headerLeft, int headerTop, int headerRight, int headerHeight,
            boolean panelVisible, int panelLeft, int panelTop, int panelRight, int panelBottom,
            int safeTopY, int gapPx) {
        int stackBottom = Math.max(colBottomBase, btnBottomBase);
        int obstacleTop = Integer.MAX_VALUE;

        if (cardVisible && horizOverlap(colLeft, colRight, cardLeft, cardRight)) {
            obstacleTop = Math.min(obstacleTop, cardTop);
        }
        if ((open || cardVisible || wasLifting) && headerVisible && horizOverlap(colLeft, colRight, headerLeft, headerRight)) {
            obstacleTop = Math.min(obstacleTop, headerTop);
        }
        if ((open || wasLifting) && panelVisible && horizOverlap(colLeft, colRight, panelLeft, panelRight)) {
            obstacleTop = Math.min(obstacleTop, panelTop);
        }

        if (obstacleTop == Integer.MAX_VALUE) {
            return 0f;
        }
        float needed = (obstacleTop - gapPx) - stackBottom;
        if (needed >= 0f) {
            return 0f;
        }
        // Keep the media button itself cleanly on screen below the status bar
        float minLift = safeTopY - btnTopBase;
        if (minLift < 0f && needed < minLift) {
            return minLift;
        }
        return needed;
    }

    private static boolean horizOverlap(int leftA, int rightA, int leftB, int rightB) {
        return rightA > leftB && leftA < rightB;
    }

    private static int[] findVisibleBottomPanelBounds(View root, View d, int colLeft, int colRight, int minPanelH) {
        int dh = d.getHeight();
        int dw = d.getWidth();
        if (dh <= 0 || dw <= 0) return null;
        int[] dAt = new int[2];
        d.getLocationOnScreen(dAt);
        int bestTop = Integer.MAX_VALUE;
        int[] best = null;
        java.util.ArrayDeque<View> q = new java.util.ArrayDeque<>();
        q.add(root);
        int[] at = new int[2];
        while (!q.isEmpty()) {
            View v = q.poll();
            if (v == null || !v.isShown() || v.getAlpha() <= 0.05f) continue;
            if (v.getWidth() >= Math.round(dw * 0.45f) && v.getHeight() >= minPanelH) {
                v.getLocationOnScreen(at);
                int topRel = at[1] - dAt[1];
                if (topRel > Math.round(dh * 0.25f)
                        && at[1] + v.getHeight() >= dAt[1] + Math.round(dh * 0.80f)
                        && horizOverlap(colLeft, colRight, at[0], at[0] + v.getWidth())
                        && v.getBackground() != null) {
                    if (at[1] < bestTop) {
                        bestTop = at[1];
                        best = new int[] { at[0], at[1], at[0] + v.getWidth(), at[1] + v.getHeight() };
                    }
                    continue;
                }
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) {
                    q.add(g.getChildAt(i));
                }
            }
        }
        return best;
    }

    private static int safeTopOnScreen(View d) {
        int[] dAt = new int[2];
        d.getLocationOnScreen(dAt);
        int topInset = 0;
        try {
            WindowInsets wi = d.getRootWindowInsets();
            if (wi != null) {
                if (Build.VERSION.SDK_INT >= 30) {
                    topInset = wi.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()).top;
                } else {
                    topInset = wi.getSystemWindowInsetTop();
                }
            }
        } catch (Throwable ignored) {}
        return dAt[1] + topInset;
    }

    /**
     * The media card's part of the lowered navigation sheet, its measured height as Maps would use it (issue #78):
     * ends a few pixels below the Browse row, and never so low that what follows the card shows under the nav bar.
     */
    public static int cardPeek(int measured) {
        try {
            View d = decor.get();
            if (d == null) return measured;
            ensureIdsAndStrings(d.getContext());
            View card = d.findViewById(mediaCardId);
            if (!(card instanceof ViewGroup) || card.getMeasuredHeight() != measured || !card.isLaidOut()) return measured;
            if (browse == null && BROWSE != 0) browse = card.getContext().getString(BROWSE);
            if (browse == null) return measured;
            View row = null;
            ViewGroup g = (ViewGroup) card;
            for (int i = 0; i < g.getChildCount() && row == null; i++) {
                View child = g.getChildAt(i);
                if (child.getVisibility() == View.VISIBLE && child.getBottom() > 0 && hasText(child, browse)) row = child;
            }
            if (row == null) return measured;
            float density = card.getResources().getDisplayMetrics().density;
            int peek = row.getBottom() + Math.round(4f * density);
            int[] at = new int[2];
            card.getLocationOnScreen(at);
            int cardTop = at[1];
            View s = d.findViewById(navSheetId);
            int next = s == null ? Integer.MAX_VALUE : nextBelow(s, card, cardTop + card.getHeight()) - cardTop;
            int bar = 0;
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsets insets = d.getRootWindowInsets();
                if (insets != null) bar = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
            }
            if (peek + bar > next - 1) peek = Math.max(row.getBottom(), next - 1 - bar);
            return Math.min(peek, measured);
        } catch (Throwable t) {
            android.util.Log.w("UA", "media panel peek", t);
        }
        return measured;
    }

    /** The screen top of the highest shown view in {@code v} that starts at or below {@code below}, outside {@code card}. */
    private static int nextBelow(View v, View card, int below) {
        if (v == card || v.getVisibility() != View.VISIBLE || v.getHeight() <= 0) return Integer.MAX_VALUE;
        int[] at = new int[2];
        v.getLocationOnScreen(at);
        if (at[1] >= below) return at[1];
        int best = Integer.MAX_VALUE;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) best = Math.min(best, nextBelow(g.getChildAt(i), card, below));
        }
        return best;
    }

    private static boolean hasText(View v, String text) {
        if (v instanceof android.widget.TextView) {
            CharSequence t = ((android.widget.TextView) v).getText();
            return t != null && text.contentEquals(t);
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) if (hasText(g.getChildAt(i), text)) return true;
        }
        return false;
    }

    private static Activity activityOf(Context c) {
        while (c instanceof ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return null;
    }
}
