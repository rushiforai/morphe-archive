package app.morphe.extension.tiktok.theme;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.content.res.ColorStateList;
import android.view.ViewTreeObserver;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.tiktok.plus.editor.EditorSurface;

/** Roots supplied by verified native lifecycle hooks. No labels, dimensions or class-name guesses. */
public final class ThemeNativeTargets {
    private static final int PROFILE = 1, SIDEBAR = 2, SEARCH = 3, CHAT = 4, NAV = 5, NAV_DIVIDER = 6, HEADER = 7;
    private static final Map<View, Target> TARGETS = new WeakHashMap<>();
    private ThemeNativeTargets() {}

    public static void profilePage(View view) { register(view, PROFILE); }
    public static void sidebar(View view) { register(view, SIDEBAR); }
    public static void search(View view) { register(view, SEARCH); }
    public static void chat(View view) { register(view, CHAT); }
    public static void navigation(View view) { register(view, NAV); }
    public static void navigationDivider(View view) {
        // A background writer can run before showBottomTab assigns the actual tab bar.
        if (view != null && view.getId() == ThemeNavigation.BOTTOM
                && "06Lh".equals(view.getClass().getSimpleName())) register(view, NAV);
        else register(view, NAV_DIVIDER);
    }

    /** Called from the existing activity walk and the native profile's layout observer. */
    static boolean header(View view) {
        if (!ThemeNavigation.isHeader(view)) return false;
        register(view, HEADER);
        return true;
    }

    /** Native pager entry after computeScroll, before any child is drawn in this frame. */
    public static void beforePagerDraw(ViewGroup pager) {
        if (pager == null) return;
        CommentSurface.watch(pager.getRootView());
        try { FeedOverlayContrast.beforeDraw(pager); } catch (Throwable ignored) { }
        try {
            for (Map.Entry<View, Target> entry : TARGETS.entrySet()) {
                View profile = entry.getKey();
                if (entry.getValue().kind == PROFILE && profile != null
                        && profile.isAttachedToWindow() && contains(pager, profile)) {
                    entry.getValue().apply();
                }
            }
        } catch (Throwable ignored) { }
    }

    private static void register(View view, int kind) {
        if (view == null) return;
        try {
            Target target = TARGETS.get(view);
            if (target == null) {
                target = new Target(view, kind);
                TARGETS.put(view, target);
                view.addOnAttachStateChangeListener(target);
                target.attach();
                final int role = kind;
                Logger.printInfo(() -> "[BlueIT Native Target v2] role=" + role + " view=" + view.getClass().getName());
            }
            target.apply();
        } catch (Throwable ignored) { }
    }

    static boolean isOwned(View view) {
        Target target = TARGETS.get(view);
        return target != null;
    }

    static boolean hasChat(View root) {
        for (Map.Entry<View, Target> entry : TARGETS.entrySet()) {
            View view = entry.getKey();
            if (entry.getValue().kind == CHAT && view.isAttachedToWindow()
                    && view.getRootView() == root && view.isShown()) return true;
        }
        return false;
    }

    private static void color(View view, int value, Target target) {
        background(view, value, null, target);
    }

    private static void background(View view, int value, Drawable replacement, Target target) {
        Drawable current = EditorSurface.presetBackground(view);
        ColorStateList tint = EditorSurface.presetTint(view);
        Fill fill = target.fills.get(view);
        boolean changedInPlace = fill != null && current == fill.applied && current instanceof ColorDrawable
                && ((ColorDrawable) current).getColor() != fill.appliedColor;
        if (fill == null || current != fill.applied || changedInPlace) {
            Drawable nativeValue = changedInPlace ? new ColorDrawable(((ColorDrawable) current).getColor()) : current;
            fill = new Fill(nativeValue, tint);
            target.fills.put(view, fill);
        } else if (tint != null) {
            fill.tint = tint;
        }
        if (replacement != null) {
            current = replacement;
        } else if (!(current instanceof ColorDrawable) || ((ColorDrawable) current).getColor() != value) {
            // Do not mutate TikTok's ColorDrawable: keep the native snapshot intact for Default.
            current = new ColorDrawable(value);
        }
        fill.applied = EditorSurface.setPresetBackground(view, current, null);
        fill.appliedColor = value;
    }

    private static final class Fill {
        final Drawable original;
        ColorStateList tint;
        Drawable applied;
        int appliedColor;
        Fill(Drawable original, ColorStateList tint) { this.original = original; this.tint = tint; }
    }

    private static boolean pageFill(int color, ThemeNavigation palette) {
        int rgb = color & 0xffffff;
        return rgb == (palette.background & 0xffffff)
                || rgb == (palette.surface & 0xffffff)
                || rgb == 0 || rgb == 0x121212 || rgb == 0x161823
                || rgb == 0x1e1e1e || rgb == 0x252525 || rgb == 0xffffff;
    }

    /** Map only flat page fills within a native-owned subtree; media and Compose palettes stay native. */
    private static void page(View root, boolean overlay, Target target) {
        color(root, overlay ? target.palette.surface : target.palette.background, target);
        if (root instanceof ViewGroup) pageChildren((ViewGroup) root, overlay, target, 0);
    }

    private static void pageChildren(ViewGroup parent, boolean overlay, Target target, int depth) {
        if (depth > 64) return;
        for (int i = 0; i < parent.getChildCount(); i++) {
            View view = parent.getChildAt(i);
            if (!(view instanceof ViewGroup) || isOwned(view)) continue;
            Drawable background = EditorSurface.presetBackground(view);
            if (background instanceof ColorDrawable && !ThemePanelContrast.ownsPlane(view) && pageFill(((ColorDrawable) background).getColor(), target.palette)) {
                color(view, overlay ? Color.TRANSPARENT : target.palette.background, target);
            }
            pageChildren((ViewGroup) view, overlay, target, depth + 1);
        }
    }

    private static View visibleSidebar(View main, int[] origin, int[] location) {
        int width = main.getRootView().getWidth();
        main.getRootView().getLocationOnScreen(origin);
        for (Map.Entry<View, Target> entry : TARGETS.entrySet()) {
            View sidebar = entry.getKey();
            if (entry.getValue().kind != SIDEBAR || !sidebar.isAttachedToWindow()
                    || sidebar.getRootView() != main.getRootView() || !sidebar.isShown()) continue;
            sidebar.getLocationOnScreen(location);
            if (location[0] < origin[0] + width && location[0] + sidebar.getWidth() > origin[0]) return sidebar;
        }
        return null;
    }

    private static boolean contains(ViewGroup parent, View child) {
        for (android.view.ViewParent p = child.getParent(); p != null; p = p.getParent()) {
            if (p == parent) return true;
        }
        return false;
    }

    private static final class Target implements View.OnAttachStateChangeListener,
            ViewTreeObserver.OnPreDrawListener, ViewTreeObserver.OnScrollChangedListener,
            ViewTreeObserver.OnGlobalLayoutListener {
        // WeakHashMap values must not retain their keys.
        final WeakReference<View> reference;
        WeakReference<View> profileHeader;
        final ThemeNavigation palette;
        FeedGlass glass;
        FeedStatusInset statusInset;
        final int[] position = new int[2], origin = new int[2];
        final int kind;
        ViewTreeObserver observer;
        float correction;
        float lastApplied;
        final Map<View, Fill> fills = new WeakHashMap<>();
        final Map<ViewGroup, boolean[]> clips = new WeakHashMap<>();
        Target(View view, int kind) {
            reference = new WeakReference<>(view);
            this.kind = kind;
            palette = kind == PROFILE || kind == CHAT ? null : new ThemeNavigation();
        }
        void attach() {
            View view = reference.get();
            if (view == null) return;
            detach();
            observer = view.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
            if (kind == PROFILE) {
                observer.addOnScrollChangedListener(this);
                observer.addOnGlobalLayoutListener(this);
                onGlobalLayout();
            } else if (kind == HEADER && view.getId() == 0x7f0a524a) {
                observer.addOnGlobalLayoutListener(this);
            }
        }
        @Override public void onGlobalLayout() {
            if (kind == HEADER) {
                // A tab change may draw only once before the ordinary rescan is due.
                nextHistoryRefresh = 0;
                return;
            }
            try {
                View root = reference.get();
                if (root == null || kind != PROFILE) return;
                View current = profileHeader == null ? null : profileHeader.get();
                if (current != null && current.isAttachedToWindow()) return;
                View bar = root.findViewById(ThemeNavigation.PROFILE_HEADER);
                if (header(bar)) profileHeader = new WeakReference<>(bar);
            } catch (Throwable ignored) { }
        }
        void detach() {
            stopFeed();
            if (observer != null && observer.isAlive()) {
                observer.removeOnPreDrawListener(this);
                observer.removeOnScrollChangedListener(this);
                if (kind == PROFILE || kind == HEADER) observer.removeOnGlobalLayoutListener(this);
            }
            observer = null;
            restoreClips();
        }
        void stopFeed() {
            if (glass != null) glass.stop();
            if (statusInset != null) statusInset.clear();
        }
        void restoreClips() {
            if (clips.isEmpty()) return;
            for (Map.Entry<ViewGroup, boolean[]> entry : clips.entrySet()) {
                entry.getKey().setClipChildren(entry.getValue()[0]);
                entry.getKey().setClipToPadding(entry.getValue()[1]);
            }
            clips.clear();
        }
        void allowProfileUnderDrawer(View profile, View sidebar) {
            // Only the ancestry between the two native lifecycle roots. The shifted page's
            // clipping would otherwise cut off the corrected profile underneath the overlay.
            for (android.view.ViewParent p = profile.getParent(); p instanceof ViewGroup; p = p.getParent()) {
                ViewGroup group = (ViewGroup) p;
                if (!clips.containsKey(group)) {
                    clips.put(group, new boolean[]{group.getClipChildren(), group.getClipToPadding()});
                }
                if (group.getClipChildren()) group.setClipChildren(false);
                if (group.getClipToPadding()) group.setClipToPadding(false);
                if (contains(group, sidebar)) break;
            }
        }
        private long nextHistoryRefresh;

        void apply() {
            View view = reference.get();
            if (view == null) return;
            String preset = ThemeStateStore.currentPreset(view.getContext());
            boolean enabled = !"default".equals(preset);
            if (enabled && (kind == CHAT || kind == NAV || kind == SEARCH || kind == PROFILE)) {
                if (kind == PROFILE && view.isAttachedToWindow()) ProfileContrast.observe(view.getRootView(), false);
                ThemePanelContrast.refreshRoot(view.getRootView());
            }
            if (palette != null) {
                if (enabled) palette.refresh(view.getContext(), preset);
                else palette.restore();
            }
            if (kind == PROFILE) {
                if (enabled) ThemePanelContrast.profile(view);
                View sidebar = enabled ? visibleSidebar(view, origin, position) : null;
                if (sidebar != null) allowProfileUnderDrawer(view, sidebar);
                else restoreClips();
                // Undo mathematically, never write a displaced intermediate frame to the View.
                view.getLocationOnScreen(position);
                view.getRootView().getLocationOnScreen(origin);
                float current = view.getTranslationX();
                float ownCorrection = current == lastApplied ? correction : 0;
                float nativeTranslation = current - ownCorrection;
                float baseX = position[0] - origin[0] - ownCorrection;
                float next = sidebar != null ? Math.max(0, -baseX) : 0;
                float applied = nativeTranslation + next;
                if (current != applied) view.setTranslationX(applied);
                // A native direct translation neutralized at zero needs no ancestor undo later.
                correction = applied == 0 ? 0 : next;
                lastApplied = applied;
            } else if (enabled && kind == SIDEBAR) {
                page(view, true, this);
                ThemePanelContrast.sidebar(view);
                if (view.isShown() && view.hasWindowFocus()) {
                    view.getLocationOnScreen(position);
                    View root = view.getRootView();
                    root.getLocationOnScreen(origin);
                    if (position[0] < origin[0] + root.getWidth()
                            && position[0] + view.getWidth() > origin[0]) SparkPanel.visibleDrawer(view);
                }
            } else if (enabled && kind == SEARCH) {
                page(view, false, this);
                ThemePanelContrast.search(view);
            } else if (enabled && kind == NAV) {
                if (glass == null && view.getId() == ThemeNavigation.BOTTOM) glass = new FeedGlass();
                if (glass != null && glass.update(view, palette)) {
                    if (statusInset == null) statusInset = new FeedStatusInset();
                    statusInset.update(glass.feedHost());
                    background(view, 0, glass.tabs, this);
                    if (view instanceof ViewGroup) pageChildren((ViewGroup) view, true, this, 0);
                } else {
                    if (statusInset != null) statusInset.clear();
                    page(view, true, this);
                }
                palette.tabs(view);
            } else if (enabled && kind == NAV_DIVIDER) {
                color(view, palette.divider, this);
            } else if (enabled && kind == HEADER) {
                View content = view.findViewById(ThemeNavigation.CONTENT);
                if (content != null) {
                    color(view, palette.background, this);
                    color(content, Color.TRANSPARENT, this);
                    palette.header(content);
                    if (view.getId() == 0x7f0a524a && android.os.SystemClock.uptimeMillis() >= nextHistoryRefresh) {
                        nextHistoryRefresh = android.os.SystemClock.uptimeMillis() + 220;
                        ThemePanelContrast.settingsInsets(view.getRootView());
                    }
                }
            }
            if (!enabled) stopFeed();
            if (!enabled && (kind == PROFILE || kind == SIDEBAR || kind == SEARCH)) {
                ThemePanelContrast.restore(view);
            }
            if (!enabled && !fills.isEmpty()) {
                for (Map.Entry<View, Fill> entry : fills.entrySet()) {
                    View target = entry.getKey();
                    Fill fill = entry.getValue();
                    Drawable current = EditorSurface.presetBackground(target);
                    if (current == fill.applied && EditorSurface.presetTint(target) == null
                            && (!(current instanceof ColorDrawable)
                            || ((ColorDrawable) current).getColor() == fill.appliedColor)) {
                        EditorSurface.setPresetBackground(target, fill.original, fill.tint);
                    }
                }
                fills.clear();
            }
        }
        @Override public boolean onPreDraw() { try { apply(); } catch (Throwable ignored) { } return true; }
        @Override public void onScrollChanged() { try { apply(); } catch (Throwable ignored) { } }
        @Override public void onViewAttachedToWindow(View view) { attach(); }
        @Override public void onViewDetachedFromWindow(View view) { detach(); }
    }
}
