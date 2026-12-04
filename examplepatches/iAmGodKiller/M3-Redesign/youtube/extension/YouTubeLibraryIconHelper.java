package app.morphe.extension.youtube.patches.fullscreen;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/**
 * Replaces YouTube's "You" tab channel profile photo in PivotBar with a crisp vector person icon
 * (outlined unselected / filled selected) and handles PivotBar tab-selection hooks.
 */
final class YouTubeLibraryIconHelper {

    private static final String LIBRARY_ICON_TAG = "morphe_yt_library_icon_view";

    private static volatile String lastNavigationEnumName = null;
    private static final WeakHashMap<View, Boolean> YOU_TAB_VIEWS = new WeakHashMap<>();

    private YouTubeLibraryIconHelper() {
    }

    static void onNavigationEnumLoaded(Enum<?> ytNavigationEnum) {
        if (!YouTubeFullscreenFilter.swapProfileWithLibraryEnabled) {
            return;
        }
        try {
            if (ytNavigationEnum != null) {
                lastNavigationEnumName = ytNavigationEnum.name();
            }
        } catch (Throwable ignored) {
        }
    }

    static void onImageResourceTabLoaded(final View tabView) {
        if (!YouTubeFullscreenFilter.swapProfileWithLibraryEnabled || tabView == null) {
            lastNavigationEnumName = null;
            return;
        }
        try {
            String enumName = lastNavigationEnumName;
            lastNavigationEnumName = null;
            if (enumName == null || isYouProfileTabEnum(enumName)) {
                registerAndSwapYouTab(tabView);
            }
        } catch (Throwable ignored) {
        }
    }

    static void onNavigationTabLoaded(final View tabView) {
        if (!YouTubeFullscreenFilter.swapProfileWithLibraryEnabled || tabView == null) {
            lastNavigationEnumName = null;
            return;
        }
        try {
            String enumName = lastNavigationEnumName;
            lastNavigationEnumName = null;
            if (isYouProfileTabEnum(enumName)) {
                registerAndSwapYouTab(tabView);
            }
        } catch (Throwable ignored) {
        }
    }

    static void onPivotTabSelected(View tabView, boolean isSelected) {
        if ((!YouTubeFullscreenFilter.swapProfileWithLibraryEnabled
                && !YouTubeFullscreenFilter.homeScrollToolbarEnabled
                && !YouTubeFullscreenFilter.transparentStatusBarEnabled)
                || tabView == null) {
            return;
        }
        if (YouTubeFullscreenFilter.swapProfileWithLibraryEnabled
                && Boolean.TRUE.equals(YOU_TAB_VIEWS.get(tabView))) {
            try {
                ViewGroup avatarContainer = findYouTabAvatarContainer(tabView);
                if (avatarContainer != null) {
                    swapYouTabToLibraryIcon(tabView);
                    View icon = avatarContainer.findViewWithTag(LIBRARY_ICON_TAG);
                    if (icon instanceof LibraryIconView) {
                        ((LibraryIconView) icon).setTabSelected(isSelected);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        if ((YouTubeFullscreenFilter.homeScrollToolbarEnabled
                || YouTubeFullscreenFilter.transparentStatusBarEnabled) && isSelected) {
            try {
                YouTubeFullscreenFilter.scheduleTabSync();
            } catch (Throwable ignored) {
            }
        }
    }

    static void scanNavBarForYouTab(View decor, YouTubeFullscreenFilter.ActivityState state) {
        if (!YouTubeFullscreenFilter.swapProfileWithLibraryEnabled
                || decor == null || YOU_TAB_VIEWS.isEmpty()) {
            return;
        }
        try {
            // Refresh ONLY already-verified You tab views (never blindly scan all nav bar tabs).
            for (View tab : YOU_TAB_VIEWS.keySet()) {
                if (tab != null && tab.isAttachedToWindow()) {
                    swapYouTabToLibraryIcon(tab);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isYouProfileTabEnum(String enumName) {
        if (enumName == null) {
            return false;
        }
        return "ACCOUNT_CIRCLE".equals(enumName)
                || "ACCOUNT_CIRCLE_CAIRO".equals(enumName)
                || "PIVOT_LIBRARY".equals(enumName)
                || "VIDEO_LIBRARY_WHITE".equals(enumName);
    }

    private static void registerAndSwapYouTab(final View tabView) {
        YOU_TAB_VIEWS.put(tabView, Boolean.TRUE);
        Context ctx = tabView.getContext();
        if (ctx != null) {
            YouTubeFullscreenFilter.resolveResourceIdsOnce(ctx.getResources(), ctx.getPackageName());
        }
        swapYouTabToLibraryIcon(tabView);
        // Run once more after current message loop in case YouTube binds avatar children
        // immediately after returning the newly inflated tab view.
        tabView.post(new Runnable() {
            @Override
            public void run() {
                if (Boolean.TRUE.equals(YOU_TAB_VIEWS.get(tabView))) {
                    swapYouTabToLibraryIcon(tabView);
                }
            }
        });
    }

    private static void hideOriginalAvatarChild(View child, boolean isLinear) {
        if (child == null || (child instanceof LibraryIconView && LIBRARY_ICON_TAG.equals(child.getTag()))) {
            return;
        }
        // Keep original avatar/ring children hidden even if Glide reloads the bitmap asynchronously.
        if (child.getAlpha() != 0f) {
            child.setAlpha(0f);
        }
        if (child.getScaleX() != 0f) {
            child.setScaleX(0f);
        }
        if (child.getScaleY() != 0f) {
            child.setScaleY(0f);
        }
        int hiddenVis = isLinear ? View.GONE : View.INVISIBLE;
        if (child.getVisibility() != hiddenVis) {
            child.setVisibility(hiddenVis);
        }
    }

    private static boolean swapYouTabToLibraryIcon(View tabView) {
        final ViewGroup avatarContainer = findYouTabAvatarContainer(tabView);
        if (avatarContainer == null) {
            return false;
        }

        final boolean isLinear = avatarContainer instanceof LinearLayout;
        LibraryIconView existingIcon = null;

        int childCount = avatarContainer.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = avatarContainer.getChildAt(i);
            if (child == null) {
                continue;
            }
            if (child instanceof LibraryIconView && LIBRARY_ICON_TAG.equals(child.getTag())) {
                existingIcon = (LibraryIconView) child;
                continue;
            }
            hideOriginalAvatarChild(child, isLinear);
        }

        TextView labelView = null;
        if (YouTubeFullscreenFilter.tabLabelTextId != 0) {
            View tv = tabView.findViewById(YouTubeFullscreenFilter.tabLabelTextId);
            if (tv instanceof TextView) {
                labelView = (TextView) tv;
            }
        }

        Context ctx = avatarContainer.getContext();
        int targetSize = resolveSiblingTabIconSizePx(tabView, ctx != null ? ctx.getResources() : null);

        if (existingIcon == null) {
            LibraryIconView iconView = new LibraryIconView(ctx, labelView);
            iconView.setTag(LIBRARY_ICON_TAG);
            iconView.setDuplicateParentStateEnabled(true);
            iconView.setTabSelected(tabView.isSelected());

            ViewGroup.LayoutParams iconLp;
            if (avatarContainer instanceof FrameLayout) {
                iconLp = new FrameLayout.LayoutParams(targetSize, targetSize, Gravity.CENTER);
            } else if (avatarContainer instanceof LinearLayout) {
                LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(targetSize, targetSize);
                llp.gravity = Gravity.CENTER;
                iconLp = llp;
            } else {
                iconLp = new ViewGroup.LayoutParams(targetSize, targetSize);
            }
            avatarContainer.addView(iconView, iconLp);

            // Guard against YouTube dynamically adding a late avatar child inside this You tab container.
            avatarContainer.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override
                public void onChildViewAdded(View parent, View child) {
                    hideOriginalAvatarChild(child, isLinear);
                }

                @Override
                public void onChildViewRemoved(View parent, View child) {
                }
            });
        } else {
            ViewGroup.LayoutParams lp = existingIcon.getLayoutParams();
            if (lp != null && (lp.width != targetSize || lp.height != targetSize)) {
                lp.width = targetSize;
                lp.height = targetSize;
                existingIcon.setLayoutParams(lp);
            }
            existingIcon.updateLabelRef(labelView);
            existingIcon.setTabSelected(tabView.isSelected());
        }
        return true;
    }

    /**
     * Matches the exact icon size of sibling PivotBar tabs (Home, Shorts, Subscriptions) instead of
     * inheriting the You tab's larger profile-photo ring dimensions (which are often 26-28dp).
     */
    private static int resolveSiblingTabIconSizePx(View youTabView, Resources res) {
        int defaultPx = YouTubeFullscreenFilter.dpToPx(res, 24);
        int minPx = YouTubeFullscreenFilter.dpToPx(res, 22);
        int maxPx = YouTubeFullscreenFilter.dpToPx(res, 25);
        try {
            ViewParent p = youTabView != null ? youTabView.getParent() : null;
            if (p instanceof ViewGroup) {
                ViewGroup strip = (ViewGroup) p;
                int count = strip.getChildCount();
                for (int i = 0; i < count; i++) {
                    View sibling = strip.getChildAt(i);
                    if (sibling == null || sibling == youTabView || Boolean.TRUE.equals(YOU_TAB_VIEWS.get(sibling))) {
                        continue;
                    }
                    int measured = findStandardIconImageSizePx(sibling, minPx, maxPx, 0);
                    if (measured > 0) {
                        return measured;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return defaultPx;
    }

    private static int findStandardIconImageSizePx(View node, int minPx, int maxPx, int depth) {
        if (node == null || depth > 4 || node.getVisibility() == View.GONE) {
            return 0;
        }
        if (node instanceof ImageView) {
            int w = node.getWidth();
            int h = node.getHeight();
            if (w <= 0 || h <= 0) {
                ViewGroup.LayoutParams lp = node.getLayoutParams();
                if (lp != null) {
                    w = lp.width;
                    h = lp.height;
                }
            }
            if (w >= minPx && w <= maxPx && h >= minPx && h <= maxPx && Math.abs(w - h) <= 3) {
                return Math.min(w, h);
            }
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                int found = findStandardIconImageSizePx(vg.getChildAt(i), minPx, maxPx, depth + 1);
                if (found > 0) {
                    return found;
                }
            }
        }
        return 0;
    }

    private static ViewGroup findYouTabAvatarContainer(View tabView) {
        if (tabView == null) {
            return null;
        }
        int[] ids = YouTubeFullscreenFilter.youTabAvatarContainerIds;
        for (int i = 0; i < ids.length; i++) {
            View v = tabView.findViewById(ids[i]);
            if (v instanceof ViewGroup) {
                return (ViewGroup) v;
            }
        }
        return null;
    }

    /**
     * Crisp hardware-accelerated vector profile/person icon (24dp grid):
     * - Unselected: clean outlined circular head + smooth rounded-shoulder bowl torso matching
     *   YouTube's native navigation bar stroke weight.
     * - Selected: solid filled circular head + smooth rounded-shoulder bowl torso with identical
     *   outer silhouette bounds so switching tabs has zero size shift.
     */
    private static final class LibraryIconView extends View {
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path torsoPath = new Path();
        private WeakReference<TextView> siblingLabelRef;
        private boolean selectedState = false;

        LibraryIconView(Context context, TextView siblingLabel) {
            super(context);
            this.siblingLabelRef = new WeakReference<>(siblingLabel);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            fillPaint.setStyle(Paint.Style.FILL);
        }

        void updateLabelRef(TextView siblingLabel) {
            if (siblingLabel != null) {
                this.siblingLabelRef = new WeakReference<>(siblingLabel);
            }
        }

        void setTabSelected(boolean selected) {
            if (this.selectedState != selected) {
                this.selectedState = selected;
                invalidate();
            }
        }

        @Override
        protected void drawableStateChanged() {
            super.drawableStateChanged();
            boolean nowSelected = isSelected();
            if (nowSelected != selectedState) {
                selectedState = nowSelected;
                invalidate();
            }
        }

        private int resolveIconColor() {
            TextView tv = siblingLabelRef != null ? siblingLabelRef.get() : null;
            if (tv != null && tv.isAttachedToWindow()) {
                int c = tv.getCurrentTextColor();
                if ((c >>> 24) > 0x20) {
                    return c;
                }
            }
            int mode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            boolean dark = mode == Configuration.UI_MODE_NIGHT_YES;
            return dark ? Color.WHITE : 0xFF0F0F0F;
        }

        private static void buildTorsoBowlPath(
                Path path,
                float left,
                float top,
                float right,
                float bottom,
                float scale
        ) {
            float w = right - left;
            float h = bottom - top;
            float cx = (left + right) * 0.5f;
            float shoulderR = Math.min(w * 0.215f, h * 0.39f);
            float sideMidY = top + shoulderR;

            path.reset();
            // Flat horizontal top shoulder edge -> smooth G1-continuous rounded shoulders & curved bowl base.
            path.moveTo((left + shoulderR) * scale, top * scale);
            path.lineTo((right - shoulderR) * scale, top * scale);
            path.cubicTo(
                    (right - shoulderR * 0.38f) * scale, top * scale,
                    right * scale, (top + shoulderR * 0.40f) * scale,
                    right * scale, sideMidY * scale
            );
            path.cubicTo(
                    right * scale, (sideMidY + (bottom - sideMidY) * 0.62f) * scale,
                    (cx + (right - cx) * 0.56f) * scale, bottom * scale,
                    cx * scale, bottom * scale
            );
            path.cubicTo(
                    (cx - (cx - left) * 0.56f) * scale, bottom * scale,
                    left * scale, (sideMidY + (bottom - sideMidY) * 0.62f) * scale,
                    left * scale, sideMidY * scale
            );
            path.cubicTo(
                    left * scale, (top + shoulderR * 0.40f) * scale,
                    (left + shoulderR * 0.38f) * scale, top * scale,
                    (left + shoulderR) * scale, top * scale
            );
            path.close();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }

            float size = Math.min(w, h);
            float scale = size / 24f;
            float ox = (w - size) * 0.5f;
            float oy = (h - size) * 0.5f;

            int color = resolveIconColor();
            strokePaint.setColor(color);
            fillPaint.setColor(color);

            canvas.save();
            canvas.translate(ox, oy);

            // Outer silhouette coordinates on a 24x24 grid calibrated to YouTube's native 24dp tab icons
            // (optical bounds 17.0dp wide x 18.4dp tall, centered cleanly at (12.0, 12.0)):
            // Circular head centered at (12.0, 6.90) with radius 4.10 -> y = 2.80 .. 11.00
            // Crisp 1.85dp gap -> torso bowl from x = 3.50 .. 20.50, y = 12.85 .. 21.20
            final float cx = 12.0f;
            final float headCy = 6.90f;
            final float headR = 4.10f;
            final float tLeft = 3.50f;
            final float tTop = 12.85f;
            final float tRight = 20.50f;
            final float tBottom = 21.20f;

            if (selectedState || isSelected()) {
                canvas.drawCircle(cx * scale, headCy * scale, headR * scale, fillPaint);
                buildTorsoBowlPath(torsoPath, tLeft, tTop, tRight, tBottom, scale);
                canvas.drawPath(torsoPath, fillPaint);
            } else {
                // Inset outline by half-stroke (1.55dp matches YouTube's native Cairo nav-bar stroke)
                // so the unselected icon matches the exact outer bounds of the selected silhouette.
                final float strokeDp = 1.55f;
                final float half = strokeDp * 0.5f;
                strokePaint.setStrokeWidth(strokeDp * scale);

                canvas.drawCircle(cx * scale, headCy * scale, (headR - half) * scale, strokePaint);
                buildTorsoBowlPath(
                        torsoPath,
                        tLeft + half,
                        tTop + half,
                        tRight - half,
                        tBottom - half,
                        scale
                );
                canvas.drawPath(torsoPath, strokePaint);
            }

            canvas.restore();
        }
    }
}
