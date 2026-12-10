package app.template.extension.zalo.navigation;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;

import java.util.WeakHashMap;

import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Independent floating Liquid Glass folder tab bar mounted directly on {@code MainTabFrameLayout}
 * (sibling to {@code ActionBar} and {@code dockGlass}, above {@code pager}).
 *
 * <p>Decouples the folder tab bar from Zalo's scrolling {@code MessagesTab} container so it stays
 * permanently anchored below the profile header on both Cover and Fold screens, never scrolls away,
 * never gets clipped or covered by the conversation list, and samples {@code pager} cleanly at 120Hz.
 */
public final class FloatingFolderTabBar {
    private static final int BAR_HEIGHT_DP = 38;
    private static final int TOP_GAP_DP = 4;
    private static final int SIDE_INSET_COVER_DP = 8;
    private static final int SIDE_INSET_FOLD_DP = 8;

    private static final WeakHashMap<View, Entry> BY_STRIP = new WeakHashMap<>();
    private static final WeakHashMap<ViewGroup, Controller> BY_FRAME = new WeakHashMap<>();

    private FloatingFolderTabBar() { }

    private static final class Entry {
        final View strip;
        final ViewGroup content;
        final View tabBar;
        final View tabs;

        Entry(View strip, ViewGroup content, View tabBar, View tabs) {
            this.strip = strip;
            this.content = content;
            this.tabBar = tabBar;
            this.tabs = tabs;
        }
    }

    /** Registers a newly built folder tab surface to be hosted independently on MainTabFrameLayout. */
    static boolean register(View strip, ViewGroup tabDock, View tabBar, View tabs) {
        if (strip == null || tabDock == null) return false;
        Entry entry = new Entry(strip, tabDock, tabBar, tabs);
        BY_STRIP.put(strip, entry);
        ViewGroup frame = findMainFrame(strip);
        if (frame != null) {
            Controller ctrl = BY_FRAME.get(frame);
            if (ctrl != null) {
                ctrl.bind(entry);
            }
        }
        return true;
    }

    static boolean isRegistered(View strip) {
        return strip != null && BY_STRIP.containsKey(strip);
    }

    static View existingTabBar(View strip) {
        Entry e = strip == null ? null : BY_STRIP.get(strip);
        return e == null ? null : e.tabBar;
    }

    static View existingTabs(View strip) {
        Entry e = strip == null ? null : BY_STRIP.get(strip);
        return e == null ? null : e.tabs;
    }

    /** Returns the live rendered width of the floating bar (used by Fold compact rail detection). */
    static int renderedWidth(View strip) {
        Entry e = strip == null ? null : BY_STRIP.get(strip);
        if (e != null && e.content.getParent() instanceof View host && host.getWidth() > 0) {
            return host.getWidth();
        }
        return strip != null ? strip.getWidth() : 0;
    }

    static Controller installOn(ViewGroup frame, View pager) {
        Controller existing = BY_FRAME.get(frame);
        if (existing != null) return existing;
        Controller ctrl = new Controller(frame, pager);
        BY_FRAME.put(frame, ctrl);
        return ctrl;
    }

    private static ViewGroup findMainFrame(View view) {
        for (ViewParent p = view.getParent(); p instanceof ViewGroup vg; p = p.getParent()) {
            if (BY_FRAME.containsKey(vg)) return vg;
        }
        return null;
    }

    static final class Controller {
        private final ViewGroup frame;
        private final View pager;
        private final int[] frameLoc = new int[2];
        private final int[] targetLoc = new int[2];
        private LiquidGlassView glass;
        private FrameLayout solidBar;
        private android.graphics.drawable.GradientDrawable solidBg;
        private android.graphics.drawable.ColorDrawable solidDivider;
        private Entry bound;
        private boolean darkMode;
        private Boolean lastSolidDark;
        private View lastHeader;
        private View lastListColumn;
        private boolean lastFoldDock;
        private boolean lastHideForSearch;
        private boolean lastPhotoEditorOpen;
        private Runnable onPagerScroll;

        Controller(ViewGroup frame, View pager) {
            this.frame = frame;
            this.pager = pager;
            this.darkMode = ZaloUi.isDarkMode(frame.getContext());
            if (pager != null) {
                pager.setOnScrollChangeListener((v, sx, sy, osx, osy) -> {
                    if (sx != osx) {
                        if (glass != null || solidBar != null) {
                            sync(lastHeader, lastListColumn, lastFoldDock, lastHideForSearch, lastPhotoEditorOpen, darkMode);
                        }
                        if (onPagerScroll != null) onPagerScroll.run();
                    }
                });
            }
        }

        void setOnPagerScroll(Runnable r) {
            this.onPagerScroll = r;
        }

        void bind(Entry entry) {
            if (entry == null || entry == bound) return;
            bound = entry;
            Context ctx = frame.getContext();
            boolean glassActive = ZenLiquidGlass.isMessagesGlassActive(ctx);
            ViewGroup host = ensureHost(ctx, glassActive);
            host.removeAllViews();
            if (entry.content.getParent() instanceof ViewGroup oldParent) {
                oldParent.removeView(entry.content);
            }
            host.addView(entry.content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            syncStripSpacer(entry, ctx, glassActive);
        }

        private ViewGroup ensureHost(Context ctx, boolean glassActive) {
            if (glassActive) {
                if (solidBar != null && solidBar.getVisibility() != View.GONE) solidBar.setVisibility(View.GONE);
                if (glass == null) {
                    glass = ZenLiquidGlass.createSurface(ctx, pager, ZenLiquidGlass.CAPSULE_RADIUS_DP, true);
                    glass.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                    glass.setElevation(ZenLiquidGlass.dpf(ctx, 8f));
                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(0, ZenLiquidGlass.dp(ctx, BAR_HEIGHT_DP),
                        Gravity.TOP | Gravity.LEFT);
                    frame.addView(glass, lp);
                }
                return glass;
            }
            if (glass != null && glass.getVisibility() != View.GONE) glass.setVisibility(View.GONE);
            if (solidBar == null) {
                solidBar = new FrameLayout(ctx);
                solidBar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                solidBar.setElevation(ZenLiquidGlass.dpf(ctx, 2f));
                solidBg = new android.graphics.drawable.GradientDrawable();
                solidDivider = new android.graphics.drawable.ColorDrawable();
                android.graphics.drawable.LayerDrawable layers = new android.graphics.drawable.LayerDrawable(
                    new android.graphics.drawable.Drawable[] { solidBg, solidDivider });
                int divH = Math.max(1, ZenLiquidGlass.dp(ctx, 1));
                layers.setLayerGravity(1, Gravity.BOTTOM);
                layers.setLayerHeight(1, divH);
                solidBar.setBackground(layers);
                applySolidStyle(ctx, darkMode);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(0, ZenLiquidGlass.dp(ctx, BAR_HEIGHT_DP),
                    Gravity.TOP | Gravity.LEFT);
                frame.addView(solidBar, lp);
            }
            return solidBar;
        }

        private void applySolidStyle(Context ctx, boolean dark) {
            if (solidBg == null || solidDivider == null) return;
            lastSolidDark = dark;
            solidBg.setColor(ZaloUi.surface(ctx, dark));
            solidDivider.setColor(dark ? 0x1FFFFFFF : 0x16000000);
            if (solidBar != null) solidBar.invalidate();
        }

        private static void syncStripSpacer(Entry entry, Context ctx, boolean glassActive) {
            // Keep original strip INVISIBLE so getLocationInWindow still tracks ViewPager horizontal page position.
            // In Liquid Glass mode collapse to 1px so list scrolls behind glass; in Default solid mode reserve
            // exact BAR_HEIGHT_DP so the first conversation row starts cleanly underneath the solid tab bar.
            entry.strip.setVisibility(View.INVISIBLE);
            int targetH = glassActive ? 1 : ZenLiquidGlass.dp(ctx, BAR_HEIGHT_DP);
            ViewGroup.LayoutParams stripLp = entry.strip.getLayoutParams();
            if (stripLp != null && stripLp.height != targetH) {
                stripLp.height = targetH;
                entry.strip.setLayoutParams(stripLp);
            }
        }

        void refreshVisibility() {
            if (glass != null || solidBar != null) {
                sync(lastHeader, lastListColumn, lastFoldDock, lastHideForSearch, lastPhotoEditorOpen, darkMode);
            }
        }

        void sync(View header, View listColumn, boolean foldDock, boolean hideForSearch,
                  boolean photoEditorOpen, boolean currentDark) {
            this.lastHeader = header;
            this.lastListColumn = listColumn;
            this.lastFoldDock = foldDock;
            this.lastHideForSearch = hideForSearch;
            this.lastPhotoEditorOpen = photoEditorOpen;
            Context ctx = frame.getContext();
            if (app.template.extension.zalo.settings.ZenPrefs.stockAppearance(ctx)) {
                hide();
                return;
            }
            boolean glassActive = ZenLiquidGlass.isMessagesGlassActive(ctx);
            if (bound == null || !bound.strip.isAttachedToWindow()) {
                Entry found = findAttachedEntry();
                if (found != null) bind(found);
            }
            if (bound == null) return;

            ViewGroup host = ensureHost(ctx, glassActive);
            if (bound.content.getParent() != host) {
                if (bound.content.getParent() instanceof ViewGroup oldParent) oldParent.removeView(bound.content);
                host.removeAllViews();
                host.addView(bound.content, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
            syncStripSpacer(bound, ctx, glassActive);

            if (darkMode != currentDark) {
                darkMode = currentDark;
                if (glass != null) ZenLiquidGlass.applyLook(glass, ctx);
                if (solidBar != null) applySolidStyle(ctx, currentDark);
            } else if (!glassActive && (lastSolidDark == null || lastSolidDark != currentDark)) {
                applySolidStyle(ctx, currentDark);
            }

            boolean messagesTabVisible = isMessagesTabVisible();
            if (photoEditorOpen || hideForSearch || !messagesTabVisible
                    || header == null || !header.isShown() || header.getHeight() <= 0) {
                hide();
                return;
            }

            frame.getLocationInWindow(frameLoc);
            header.getLocationInWindow(targetLoc);
            int topGap = glassActive ? ZenLiquidGlass.dp(ctx, TOP_GAP_DP) : 0;
            int topMargin = Math.max(0, (targetLoc[1] - frameLoc[1]) + header.getHeight() + topGap);
            int height = ZenLiquidGlass.dp(ctx, BAR_HEIGHT_DP);

            int leftMargin;
            int width;
            if (!glassActive) {
                // Default solid mode: edge-to-edge full width under header (or left column on Fold).
                if (foldDock && listColumn != null && listColumn.getWidth() > 0) {
                    listColumn.getLocationInWindow(targetLoc);
                    leftMargin = Math.max(0, targetLoc[0] - frameLoc[0]);
                    width = Math.max(ZenLiquidGlass.dp(ctx, 40), listColumn.getWidth());
                } else {
                    leftMargin = 0;
                    width = frame.getWidth();
                }
            } else {
                View avatarAnchor = header.findViewWithTag("zen_message_header_avatar");
                int avatarLeftInFrame = -1;
                if (avatarAnchor != null && avatarAnchor.isShown() && avatarAnchor.getWidth() > 0) {
                    avatarAnchor.getLocationInWindow(targetLoc);
                    avatarLeftInFrame = Math.max(0, targetLoc[0] - frameLoc[0]);
                }
                if (foldDock && listColumn != null && listColumn.getWidth() > 0) {
                    listColumn.getLocationInWindow(targetLoc);
                    int colLeft = Math.max(0, targetLoc[0] - frameLoc[0]);
                    boolean compactRail = listColumn.getWidth() <= ZenLiquidGlass.dp(ctx, 96);
                    int rightPad = compactRail ? ZenLiquidGlass.dp(ctx, 4) : ZenLiquidGlass.dp(ctx, SIDE_INSET_FOLD_DP);
                    leftMargin = (!compactRail && avatarLeftInFrame >= colLeft && avatarLeftInFrame < colLeft + listColumn.getWidth() / 2)
                        ? avatarLeftInFrame
                        : (colLeft + rightPad);
                    int rightEdge = (colLeft + listColumn.getWidth()) - rightPad;
                    width = Math.max(ZenLiquidGlass.dp(ctx, 40), rightEdge - leftMargin);
                } else {
                    int rightPad = ZenLiquidGlass.dp(ctx, SIDE_INSET_COVER_DP);
                    leftMargin = (avatarLeftInFrame >= 0 && avatarLeftInFrame < frame.getWidth() / 3)
                        ? avatarLeftInFrame : rightPad;
                    int rightEdge = frame.getWidth() - rightPad;
                    width = Math.max(0, rightEdge - leftMargin);
                }
            }

            if (width <= 0) {
                hide();
                return;
            }

            if (host.getLayoutParams() instanceof FrameLayout.LayoutParams lp) {
                if (lp.width != width || lp.height != height
                        || lp.leftMargin != leftMargin || lp.topMargin != topMargin
                        || lp.gravity != (Gravity.TOP | Gravity.LEFT)) {
                    lp.width = width;
                    lp.height = height;
                    lp.leftMargin = leftMargin;
                    lp.topMargin = topMargin;
                    lp.gravity = Gravity.TOP | Gravity.LEFT;
                    host.setLayoutParams(lp);
                }
            }
            if (host.getVisibility() != View.VISIBLE) {
                host.setVisibility(View.VISIBLE);
                if (glassActive && android.animation.ValueAnimator.areAnimatorsEnabled()) {
                    host.animate().cancel();
                    host.setAlpha(0f);
                    host.animate().alpha(1f).setDuration(140L).start();
                } else {
                    host.setAlpha(1f);
                }
            }
        }

        boolean isMessagesTabVisible() {
            if (bound == null || !bound.strip.isAttachedToWindow()) return false;
            // Check if strip's MessagesTab page is currently onscreen inside pager.
            bound.strip.getLocationInWindow(targetLoc);
            frame.getLocationInWindow(frameLoc);
            int relX = targetLoc[0] - frameLoc[0];
            int frameW = frame.getWidth();
            return frameW > 0 && relX > -frameW / 2 && relX < frameW / 2;
        }

        private Entry findAttachedEntry() {
            for (Entry e : BY_STRIP.values()) {
                if (e != null && e.strip.isAttachedToWindow() && isDescendant(frame, e.strip)) {
                    return e;
                }
            }
            return null;
        }

        private static boolean isDescendant(ViewGroup ancestor, View child) {
            for (ViewParent p = child.getParent(); p != null; p = p.getParent()) {
                if (p == ancestor) return true;
            }
            return false;
        }

        private void hide() {
            if (glass != null && glass.getVisibility() != View.GONE) {
                glass.setVisibility(View.GONE);
            }
            if (solidBar != null && solidBar.getVisibility() != View.GONE) {
                solidBar.setVisibility(View.GONE);
            }
        }
    }
}
