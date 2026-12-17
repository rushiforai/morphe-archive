package app.morphe.extension.instagram.patches.layout;

import android.app.Activity;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Replaces the profile photo and its circular border ring inside Instagram's {@code profile_tab}
 * with a clean vector {@link InstagramTabIcons.ProfilePersonDrawable} matched to sibling tab icon size and color.
 */
final class InstagramProfileIconController {

    private static final Map<ViewGroup, TabBarAttachment> ATTACHED_BARS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static volatile boolean layerPaintFieldResolved;
    @Nullable
    private static volatile Field cachedLayerPaintField;
    private static final float[] MATRIX_VALUES = new float[9];

    private InstagramProfileIconController() {
    }

    static void ensureAttached(@Nullable Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!InstagramLayoutCoordinator.isSwapProfileIconEnabled(activity)) {
            cleanupForActivity(activity);
            return;
        }
        if (activity.getWindow() == null) return;
        try {
            View decor = activity.getWindow().getDecorView();
            if (decor == null) return;
            int tabBarId = InstagramLayoutCoordinator.resolveId(activity, InstagramLayoutCoordinator.ID_TAB_BAR);
            if (tabBarId == 0) return;

            View tabBarView = decor.findViewById(tabBarId);
            if (!(tabBarView instanceof ViewGroup)) return;
            ViewGroup tabBar = (ViewGroup) tabBarView;

            TabBarAttachment attachment;
            synchronized (ATTACHED_BARS) {
                attachment = ATTACHED_BARS.get(tabBar);
                if (attachment == null) {
                    attachment = new TabBarAttachment(activity, tabBar);
                    ATTACHED_BARS.put(tabBar, attachment);
                    attachment.registerListeners();
                }
            }
            attachment.syncFrame();
        } catch (Throwable ignored) {
        }
    }

    static void schedulePreDrawReorder(@Nullable Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity.getWindow() == null) return;
        try {
            View decor = activity.getWindow().getDecorView();
            if (decor == null) return;
            int tabBarId = InstagramLayoutCoordinator.resolveId(activity, InstagramLayoutCoordinator.ID_TAB_BAR);
            if (tabBarId == 0) return;
            View tabBarView = decor.findViewById(tabBarId);
            if (!(tabBarView instanceof ViewGroup)) return;
            TabBarAttachment attachment;
            synchronized (ATTACHED_BARS) {
                attachment = ATTACHED_BARS.get((ViewGroup) tabBarView);
            }
            if (attachment != null) {
                attachment.schedulePreDrawReorder();
            }
        } catch (Throwable ignored) {
        }
    }

    static void cleanupForActivity(@NonNull Activity activity) {
        List<TabBarAttachment> toCleanup = new ArrayList<>();
        synchronized (ATTACHED_BARS) {
            for (TabBarAttachment att : ATTACHED_BARS.values()) {
                if (att != null && att.activityRef.get() == activity) {
                    toCleanup.add(att);
                }
            }
            for (TabBarAttachment att : toCleanup) {
                ViewGroup bar = att.tabBarRef.get();
                if (bar != null) {
                    ATTACHED_BARS.remove(bar);
                }
            }
        }
        for (TabBarAttachment att : toCleanup) {
            att.cleanup();
        }
    }

    private static final class TabBarAttachment {
        final WeakReference<Activity> activityRef;
        final WeakReference<ViewGroup> tabBarRef;
        final Map<View, Float> hiddenAvatarAlphas = new WeakHashMap<>();
        final InstagramGlassGeometry.GlassTintInfo glass = new InstagramGlassGeometry.GlassTintInfo();

        @Nullable
        WeakReference<View> swappedProfileTabRef;
        @Nullable
        InstagramTabIcons.ProfilePersonDrawable profileIconDrawable;
        @Nullable
        Drawable lastObservedBarBg;
        boolean reorderedListener;

        final ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
            syncFrame();
            return true;
        };

        final View.OnAttachStateChangeListener attachListener = new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(@NonNull View v) {
                schedulePreDrawReorder();
            }

            @Override
            public void onViewDetachedFromWindow(@NonNull View v) {
            }
        };

        TabBarAttachment(@NonNull Activity activity, @NonNull ViewGroup tabBar) {
            this.activityRef = new WeakReference<>(activity);
            this.tabBarRef = new WeakReference<>(tabBar);
        }

        void registerListeners() {
            ViewGroup tabBar = tabBarRef.get();
            if (tabBar == null) return;
            tabBar.addOnAttachStateChangeListener(attachListener);
            ViewTreeObserver vto = tabBar.getViewTreeObserver();
            if (vto.isAlive()) {
                vto.addOnPreDrawListener(preDrawListener);
            }
            schedulePreDrawReorder();
        }

        void schedulePreDrawReorder() {
            ViewGroup tabBar = tabBarRef.get();
            if (tabBar == null) return;
            tabBar.post(this::movePreDrawListenerToEnd);
            tabBar.postDelayed(this::movePreDrawListenerToEnd, 120L);
            tabBar.postDelayed(this::movePreDrawListenerToEnd, 400L);
        }

        void movePreDrawListenerToEnd() {
            ViewGroup tabBar = tabBarRef.get();
            if (tabBar == null || !tabBar.isAttachedToWindow()) return;
            try {
                ViewTreeObserver vto = tabBar.getViewTreeObserver();
                if (vto.isAlive()) {
                    vto.removeOnPreDrawListener(preDrawListener);
                    vto.addOnPreDrawListener(preDrawListener);
                }
            } catch (Throwable ignored) {
            }
        }

        void syncFrame() {
            try {
                Activity activity = activityRef.get();
                ViewGroup tabBar = tabBarRef.get();
                if (activity == null || activity.isFinishing() || activity.isDestroyed() || tabBar == null) {
                    cleanup();
                    return;
                }

                if (!InstagramLayoutCoordinator.isSwapProfileIconEnabled(activity)) {
                    cleanup();
                    return;
                }

                Drawable currentBg = tabBar.getBackground();
                if (currentBg != lastObservedBarBg) {
                    lastObservedBarBg = currentBg;
                    if (!reorderedListener) {
                        reorderedListener = true;
                        tabBar.post(() -> {
                            reorderedListener = false;
                            movePreDrawListenerToEnd();
                        });
                    }
                }

                if (!tabBar.isShown() || tabBar.getWidth() <= 0 || tabBar.getHeight() <= 0) {
                    return;
                }

                int profileId = InstagramLayoutCoordinator.resolveId(
                        activity, InstagramLayoutCoordinator.ID_PROFILE_TAB);
                View profileTab = profileId != 0 ? tabBar.findViewById(profileId) : null;
                if (profileTab == null) {
                    restoreProfileAvatar();
                    return;
                }

                List<View> visibleTabs = new ArrayList<>(tabBar.getChildCount());
                for (int i = 0; i < tabBar.getChildCount(); i++) {
                    View child = tabBar.getChildAt(i);
                    if (child.getVisibility() == View.VISIBLE && child.getWidth() > 0) {
                        visibleTabs.add(child);
                    }
                }

                InstagramGlassGeometry.readGlassTint(tabBar, glass);
                int resolvedIconPx = computeTargetIconPx(activity, visibleTabs);
                int resolvedIconColor = InstagramLayoutCoordinator.resolveIconColor(activity, tabBar, glass);
                Paint siblingLayerPaint = glass.iconColor != 0
                        ? null
                        : findSiblingLayerPaint(activity, visibleTabs);

                View prevProfile = swappedProfileTabRef != null ? swappedProfileTabRef.get() : null;
                if (prevProfile != null && prevProfile != profileTab) {
                    restoreProfileAvatar();
                }

                float density = activity.getResources().getDisplayMetrics().density;
                int badgeMaxPx = Math.round(14f * density);

                hideProfileAvatarChildren(profileTab, badgeMaxPx);

                boolean overlayChanged = false;
                if (profileIconDrawable == null) {
                    profileIconDrawable = new InstagramTabIcons.ProfilePersonDrawable(density);
                }
                if (prevProfile != profileTab) {
                    try {
                        profileTab.getOverlay().add(profileIconDrawable);
                        swappedProfileTabRef = new WeakReference<>(profileTab);
                        overlayChanged = true;
                    } catch (Throwable ignored) {
                    }
                }

                int pw = profileTab.getWidth();
                int ph = profileTab.getHeight();
                if (pw > 0 && ph > 0) {
                    int half = resolvedIconPx / 2;
                    int cx = pw / 2;
                    int cy = ph / 2;
                    Rect bounds = profileIconDrawable.getBounds();
                    if (bounds.left != cx - half || bounds.top != cy - half
                            || bounds.right != cx - half + resolvedIconPx
                            || bounds.bottom != cy - half + resolvedIconPx) {
                        profileIconDrawable.setBounds(
                                cx - half,
                                cy - half,
                                cx - half + resolvedIconPx,
                                cy - half + resolvedIconPx
                        );
                        overlayChanged = true;
                    }
                }
                if (profileIconDrawable.setColorAndCheck(resolvedIconColor)) {
                    overlayChanged = true;
                }
                if (profileIconDrawable.setSelectedStateAndCheck(profileTab.isSelected())) {
                    overlayChanged = true;
                }
                ColorFilter cf = siblingLayerPaint != null ? siblingLayerPaint.getColorFilter() : null;
                if (profileIconDrawable.setColorFilterAndCheck(cf)) {
                    overlayChanged = true;
                }
                if (overlayChanged) {
                    profileTab.invalidate();
                }
            } catch (Throwable ignored) {
            }
        }

        private void hideProfileAvatarChildren(@NonNull View root, int badgeMaxPx) {
            if (!(root instanceof ViewGroup)) return;
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View child = vg.getChildAt(i);
                if (isLikelyBadgeView(child, badgeMaxPx)) {
                    continue;
                }
                if (child instanceof ViewGroup && containsBadgeDescendant((ViewGroup) child, badgeMaxPx)) {
                    hideProfileAvatarChildren(child, badgeMaxPx);
                } else {
                    if (!hiddenAvatarAlphas.containsKey(child)) {
                        hiddenAvatarAlphas.put(child, child.getAlpha());
                    }
                    if (child.getAlpha() != 0f) {
                        child.setAlpha(0f);
                    }
                }
            }
        }

        private boolean containsBadgeDescendant(@NonNull ViewGroup group, int badgeMaxPx) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (isLikelyBadgeView(child, badgeMaxPx)) return true;
                if (child instanceof ViewGroup && containsBadgeDescendant((ViewGroup) child, badgeMaxPx)) {
                    return true;
                }
            }
            return false;
        }

        private boolean isLikelyBadgeView(@NonNull View view, int badgeMaxPx) {
            try {
                int w = view.getWidth();
                int h = view.getHeight();
                if (view instanceof ViewGroup && ((ViewGroup) view).getChildCount() > 0) {
                    return w > 0 && h > 0 && w <= badgeMaxPx && h <= badgeMaxPx;
                }
                int id = view.getId();
                if (id != View.NO_ID && id != 0) {
                    String name = view.getResources().getResourceEntryName(id);
                    if (name != null) {
                        String lower = name.toLowerCase();
                        if (lower.contains("avatar") || lower.contains("profile")
                                || lower.contains("ring") || lower.contains("border")
                                || lower.contains("spinner") || lower.contains("icon")) {
                            return false;
                        }
                        if (lower.equals("notification") || lower.equals("led_badge")
                                || lower.contains("badge") || lower.contains("notification")
                                || lower.contains("dot")) {
                            return w <= badgeMaxPx * 2 && h <= badgeMaxPx * 2;
                        }
                    }
                }
                if (w > 0 && h > 0 && w <= badgeMaxPx && h <= badgeMaxPx) {
                    return true;
                }
            } catch (Throwable ignored) {
            }
            return false;
        }

        void restoreProfileAvatar() {
            View prev = swappedProfileTabRef != null ? swappedProfileTabRef.get() : null;
            if (prev != null && profileIconDrawable != null) {
                try {
                    prev.getOverlay().remove(profileIconDrawable);
                    prev.invalidate();
                } catch (Throwable ignored) {
                }
            }
            swappedProfileTabRef = null;
            for (Map.Entry<View, Float> e : new ArrayList<>(hiddenAvatarAlphas.entrySet())) {
                View v = e.getKey();
                Float orig = e.getValue();
                if (v != null && orig != null) {
                    v.setAlpha(orig);
                }
            }
            hiddenAvatarAlphas.clear();
        }

        private int computeTargetIconPx(@NonNull Activity activity, @NonNull List<View> tabs) {
            float density = activity.getResources().getDisplayMetrics().density;
            int minPx = Math.round(20f * density);
            int maxPx = Math.round(32f * density);
            int targetPx = Math.round(24f * density);

            int tabIconId = InstagramLayoutCoordinator.resolveId(activity, InstagramLayoutCoordinator.ID_TAB_ICON);
            if (tabIconId == 0) return targetPx;

            ImageView siblingIcon = null;
            for (View tab : tabs) {
                View found = tab.findViewById(tabIconId);
                if (found instanceof ImageView && found.isShown()) {
                    siblingIcon = (ImageView) found;
                    break;
                }
            }
            if (siblingIcon == null) return targetPx;

            int baseSize = Math.max(siblingIcon.getWidth(), siblingIcon.getHeight());
            float extraScale = Math.abs(siblingIcon.getScaleX());
            if (extraScale <= 0.1f) extraScale = 1f;

            if (siblingIcon.getScaleType() == ImageView.ScaleType.MATRIX
                    && siblingIcon.getDrawable() != null
                    && siblingIcon.getDrawable().getIntrinsicWidth() > 0) {
                Matrix m = siblingIcon.getImageMatrix();
                m.getValues(MATRIX_VALUES);
                float mx = Math.abs(MATRIX_VALUES[Matrix.MSCALE_X]);
                if (mx > 0.1f) {
                    int renderedW = Math.round(siblingIcon.getDrawable().getIntrinsicWidth() * mx);
                    if (renderedW >= minPx && renderedW <= maxPx) {
                        return renderedW;
                    }
                }
            } else if (baseSize >= minPx && baseSize <= maxPx) {
                return Math.max(minPx, Math.min(maxPx, Math.round(baseSize * extraScale)));
            }
            return targetPx;
        }

        @Nullable
        private Paint findSiblingLayerPaint(@NonNull Activity activity, @NonNull List<View> tabs) {
            int tabIconId = InstagramLayoutCoordinator.resolveId(activity, InstagramLayoutCoordinator.ID_TAB_ICON);
            if (tabIconId == 0) return null;
            for (View tab : tabs) {
                View found = tab.findViewById(tabIconId);
                if (found instanceof ImageView && found.isShown()
                        && found.getLayerType() == View.LAYER_TYPE_HARDWARE) {
                    Paint p = extractLayerPaint(found);
                    if (p != null && p.getColorFilter() != null) {
                        return p;
                    }
                }
            }
            return null;
        }

        @Nullable
        private static Paint extractLayerPaint(@NonNull View view) {
            try {
                if (!layerPaintFieldResolved) {
                    layerPaintFieldResolved = true;
                    Field f = View.class.getDeclaredField("mLayerPaint");
                    f.setAccessible(true);
                    cachedLayerPaintField = f;
                }
                Field f = cachedLayerPaintField;
                if (f != null) {
                    Object val = f.get(view);
                    if (val instanceof Paint) return (Paint) val;
                }
            } catch (Throwable ignored) {
            }
            return null;
        }

        void cleanup() {
            ViewGroup tabBar = tabBarRef.get();
            if (tabBar != null) {
                try {
                    tabBar.removeOnAttachStateChangeListener(attachListener);
                    if (tabBar.getViewTreeObserver().isAlive()) {
                        tabBar.getViewTreeObserver().removeOnPreDrawListener(preDrawListener);
                    }
                } catch (Throwable ignored) {
                }
            }
            restoreProfileAvatar();
        }
    }
}
