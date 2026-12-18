package app.morphe.extension.youtube.patches.fullscreen;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.morphe.extension.shared.Logger;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/**
 * Replaces YouTube's "You" tab channel profile photo in PivotBar with a crisp vector person icon
 * (outlined unselected / filled selected) and handles PivotBar tab-selection hooks.
 */
final class YouTubeLibraryIconHelper {

    private static final String LIBRARY_ICON_TAG = "morphe_yt_library_icon_view";

    private static volatile String lastNavigationEnumName = null;
    private static volatile boolean homeTabSelected = true;
    private static volatile boolean shortsTabSelected = false;
    private static final WeakHashMap<View, Boolean> YOU_TAB_VIEWS = new WeakHashMap<>();
    private static final WeakHashMap<View, String> TAB_ENUM_BY_VIEW = new WeakHashMap<>();

    private YouTubeLibraryIconHelper() {
    }

    private static boolean isSwapActive() {
        return YouTubeFullscreenFilter.swapProfileWithLibraryEnabled
                && YouTubeAddonSettings.LIBRARY_ICON_ENABLED.get();
    }

    static boolean isHomeTabSelected() {
        return homeTabSelected;
    }

    static boolean isShortsTabSelected() {
        return shortsTabSelected;
    }

    static void onNavigationEnumLoaded(Enum<?> ytNavigationEnum) {
        if (!YouTubeFullscreenFilter.swapProfileWithLibraryEnabled
                && !YouTubeFullscreenFilter.homeScrollToolbarEnabled
                && !YouTubeFullscreenFilter.transparentStatusBarEnabled
                && !YouTubeFullscreenFilter.navIconShadowEnabled) {
            return;
        }
        try {
            if (ytNavigationEnum != null) {
                lastNavigationEnumName = ytNavigationEnum.name();
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed reading navigation enum name: " + e.getMessage());
        }
    }

    static void onImageResourceTabLoaded(final View tabView) {
        String enumName = lastNavigationEnumName;
        lastNavigationEnumName = null;
        if (tabView == null) {
            return;
        }
        try {
            if (enumName != null) {
                TAB_ENUM_BY_VIEW.put(tabView, enumName);
                if (tabView.isSelected()) {
                    homeTabSelected = isHomeTabEnum(enumName);
                    shortsTabSelected = isShortsTabEnum(enumName, tabView);
                }
            }
            if (enumName == null || isYouProfileTabEnum(enumName)) {
                YOU_TAB_VIEWS.put(tabView, Boolean.TRUE);
                if (isSwapActive()) {
                    registerAndSwapYouTab(tabView);
                }
            }
            if (YouTubeFullscreenFilter.navIconShadowEnabled) {
                YouTubeNavIconShadowHelper.onNavigationTabLoaded(tabView);
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed handling image resource tab load: " + e.getMessage());
        }
    }

    static void onNavigationTabLoaded(final View tabView) {
        String enumName = lastNavigationEnumName;
        lastNavigationEnumName = null;
        if (tabView == null) {
            return;
        }
        try {
            if (enumName != null) {
                TAB_ENUM_BY_VIEW.put(tabView, enumName);
                if (tabView.isSelected()) {
                    homeTabSelected = isHomeTabEnum(enumName);
                    shortsTabSelected = isShortsTabEnum(enumName, tabView);
                }
            }
            if (isYouProfileTabEnum(enumName)) {
                YOU_TAB_VIEWS.put(tabView, Boolean.TRUE);
                if (isSwapActive()) {
                    registerAndSwapYouTab(tabView);
                }
            }
            if (YouTubeFullscreenFilter.navIconShadowEnabled) {
                YouTubeNavIconShadowHelper.onNavigationTabLoaded(tabView);
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed handling navigation tab load: " + e.getMessage());
        }
    }

    static void onPivotTabSelected(View tabView, boolean isSelected) {
        if ((!YouTubeFullscreenFilter.swapProfileWithLibraryEnabled
                && !YouTubeFullscreenFilter.homeScrollToolbarEnabled
                && !YouTubeFullscreenFilter.transparentStatusBarEnabled
                && !YouTubeFullscreenFilter.navIconShadowEnabled)
                || tabView == null) {
            return;
        }
        if (isSelected) {
            String enumName = TAB_ENUM_BY_VIEW.get(tabView);
            if (enumName != null) {
                homeTabSelected = isHomeTabEnum(enumName);
                shortsTabSelected = isShortsTabEnum(enumName, tabView);
            } else {
                shortsTabSelected = isShortsTabEnum(null, tabView);
            }
            YouTubeTransparentStatusBarHelper.onShortsTabStateChanged(shortsTabSelected);
        } else if (shortsTabSelected) {
            String enumName = TAB_ENUM_BY_VIEW.get(tabView);
            if (isShortsTabEnum(enumName, tabView)) {
                shortsTabSelected = false;
                YouTubeTransparentStatusBarHelper.onShortsTabStateChanged(false);
            }
        }
        if (isSwapActive() && Boolean.TRUE.equals(YOU_TAB_VIEWS.get(tabView))) {
            try {
                ViewGroup avatarContainer = findYouTabAvatarContainer(tabView);
                if (avatarContainer != null) {
                    swapYouTabToLibraryIcon(tabView);
                    View icon = avatarContainer.findViewWithTag(LIBRARY_ICON_TAG);
                    if (icon instanceof LibraryIconView) {
                        ((LibraryIconView) icon).setTabSelected(isSelected);
                    }
                }
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "Failed updating You tab selected state: " + e.getMessage());
            }
        }
        if (YouTubeFullscreenFilter.navIconShadowEnabled) {
            YouTubeNavIconShadowHelper.onPivotTabSelected(tabView);
        }
        if (isSelected && (YouTubeFullscreenFilter.homeScrollToolbarEnabled
                || (YouTubeFullscreenFilter.transparentStatusBarEnabled && !shortsTabSelected))) {
            try {
                YouTubeFullscreenFilter.scheduleTabSync();
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "Failed scheduling tab sync: " + e.getMessage());
            }
        }
    }

    static void scanNavBarForYouTab(View decor, YouTubeFullscreenFilter.ActivityState state) {
        if (!isSwapActive() || decor == null || YOU_TAB_VIEWS.isEmpty()) {
            return;
        }
        try {
            // Refresh ONLY already-verified You tab views (never blindly scan all nav bar tabs).
            for (View tab : YOU_TAB_VIEWS.keySet()) {
                if (tab != null && tab.isAttachedToWindow()) {
                    swapYouTabToLibraryIcon(tab);
                }
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed refreshing You tab views: " + e.getMessage());
        }
    }

    /**
     * Live-updates or restores the You tab icon immediately when changed in Morphe settings.
     */
    static void refreshFromSettings() {
        YouTubeFullscreenFilter.MAIN_HANDLER.post(() -> {
            if (YOU_TAB_VIEWS.isEmpty()) {
                return;
            }
            boolean active = isSwapActive();
            for (View tab : YOU_TAB_VIEWS.keySet()) {
                if (tab == null || !tab.isAttachedToWindow()) {
                    continue;
                }
                try {
                    if (active) {
                        swapYouTabToLibraryIcon(tab);
                    } else {
                        restoreOriginalYouTab(tab);
                    }
                } catch (RuntimeException e) {
                    Logger.printDebug(() -> "Failed refreshing You tab from settings: " + e.getMessage());
                }
            }
        });
    }

    private static void restoreOriginalYouTab(View tabView) {
        ViewGroup avatarContainer = findYouTabAvatarContainer(tabView);
        if (avatarContainer == null) {
            return;
        }
        avatarContainer.setOnHierarchyChangeListener(null);
        View existingIcon = avatarContainer.findViewWithTag(LIBRARY_ICON_TAG);
        if (existingIcon != null) {
            avatarContainer.removeView(existingIcon);
        }
        int childCount = avatarContainer.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = avatarContainer.getChildAt(i);
            if (child == null) {
                continue;
            }
            child.setAlpha(1f);
            child.setScaleX(1f);
            child.setScaleY(1f);
            child.setVisibility(View.VISIBLE);
        }
    }

    private static boolean isHomeTabEnum(String enumName) {
        if (enumName == null) {
            return false;
        }
        String upper = enumName.toUpperCase(java.util.Locale.US);
        return "HOME".equals(upper)
                || upper.contains("PIVOT_HOME")
                || upper.contains("TAB_HOME")
                || upper.contains("HOME_CAIRO")
                || upper.startsWith("HOME_")
                || upper.contains("WHAT_TO_WATCH");
    }

    private static boolean isShortsTabEnum(String enumName, View tabView) {
        if (enumName != null) {
            String upper = enumName.toUpperCase(java.util.Locale.US);
            if (upper.contains("SHORTS") || upper.contains("REEL")) {
                return true;
            }
        }
        if (tabView != null) {
            if (hasShortsTextOrDescription(tabView, 0)) {
                return true;
            }
            if (YouTubeFullscreenFilter.tabLabelTextId != 0) {
                View tv = tabView.findViewById(YouTubeFullscreenFilter.tabLabelTextId);
                if (tv instanceof TextView) {
                    CharSequence t = ((TextView) tv).getText();
                    if (t != null && t.toString().toLowerCase(java.util.Locale.US).contains("shorts")) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean hasShortsTextOrDescription(View node, int depth) {
        if (node == null || depth > 3) {
            return false;
        }
        CharSequence cd = node.getContentDescription();
        if (cd != null && cd.toString().toLowerCase(java.util.Locale.US).contains("shorts")) {
            return true;
        }
        if (node instanceof TextView) {
            CharSequence t = ((TextView) node).getText();
            if (t != null && t.toString().toLowerCase(java.util.Locale.US).contains("shorts")) {
                return true;
            }
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasShortsTextOrDescription(vg.getChildAt(i), depth + 1)) {
                    return true;
                }
            }
        }
        return false;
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
                if (isSwapActive() && Boolean.TRUE.equals(YOU_TAB_VIEWS.get(tabView))) {
                    swapYouTabToLibraryIcon(tabView);
                }
            }
        });
    }

    private static void hideOriginalAvatarChild(View child, boolean isLinear) {
        if (child == null || (child instanceof LibraryIconView && LIBRARY_ICON_TAG.equals(child.getTag()))) {
            return;
        }
        boolean hideRing = YouTubeAddonSettings.LIBRARY_ICON_HIDE_RING.get();
        if (!hideRing && !(child instanceof ImageView)) {
            // Preserve decorative ring/badge views when user chose to keep avatar border ring.
            child.setAlpha(1f);
            child.setScaleX(1f);
            child.setScaleY(1f);
            child.setVisibility(View.VISIBLE);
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
        Resources res = ctx != null ? ctx.getResources() : null;
        int targetSize = YouTubeAddonSettings.LIBRARY_ICON_MATCH_SIZE.get()
                ? resolveSiblingTabIconSizePx(tabView, res)
                : YouTubeFullscreenFilter.dpToPx(res, 24);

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
                    if (isSwapActive()) {
                        hideOriginalAvatarChild(child, isLinear);
                    }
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
            existingIcon.invalidate();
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
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed measuring sibling tab icon size: " + e.getMessage());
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
        private final Path iconPath = new Path();
        private final Path auxPath = new Path();
        private final RectF cardRect = new RectF();
        private WeakReference<TextView> siblingLabelRef;
        private boolean selectedState = false;
        private Bitmap cachedShadowBitmap;
        private int cachedShadowPad = 0;
        private int cachedShadowW = 0;
        private int cachedShadowH = 0;
        private int cachedShadowColor = 0;
        private int cachedShadowRevision = -1;
        private boolean cachedShadowFilled = false;
        private String cachedShadowStyle = null;

        LibraryIconView(Context context, TextView siblingLabel) {
            super(context);
            this.siblingLabelRef = new WeakReference<>(siblingLabel);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            fillPaint.setStyle(Paint.Style.FILL);
            YouTubeNavIconShadowHelper.registerCustomIconView(this);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            YouTubeNavIconShadowHelper.registerCustomIconView(this);
        }

        @Override
        protected void onDetachedFromWindow() {
            releaseShadowCache();
            super.onDetachedFromWindow();
        }

        private void releaseShadowCache() {
            if (cachedShadowBitmap != null && !cachedShadowBitmap.isRecycled()) {
                cachedShadowBitmap.recycle();
            }
            cachedShadowBitmap = null;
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

        private void drawPersonIcon(Canvas canvas, float scale, boolean filled) {
            final float cx = 12.0f;
            final float headCy = 6.90f;
            final float headR = 4.10f;
            final float tLeft = 3.50f;
            final float tTop = 12.85f;
            final float tRight = 20.50f;
            final float tBottom = 21.20f;

            if (filled) {
                canvas.drawCircle(cx * scale, headCy * scale, headR * scale, fillPaint);
                buildTorsoBowlPath(iconPath, tLeft, tTop, tRight, tBottom, scale);
                canvas.drawPath(iconPath, fillPaint);
            } else {
                final float strokeDp = 1.55f;
                final float half = strokeDp * 0.5f;
                strokePaint.setStrokeWidth(strokeDp * scale);

                canvas.drawCircle(cx * scale, headCy * scale, (headR - half) * scale, strokePaint);
                buildTorsoBowlPath(
                        iconPath,
                        tLeft + half,
                        tTop + half,
                        tRight - half,
                        tBottom - half,
                        scale
                );
                canvas.drawPath(iconPath, strokePaint);
            }
        }

        private void drawLibraryIcon(Canvas canvas, float scale, boolean filled) {
            final float strokeDp = 1.55f;
            strokePaint.setStrokeWidth(strokeDp * scale);

            // Rear stacked L-bracket (bottom-left shelf)
            auxPath.reset();
            auxPath.moveTo(3.5f * scale, 7.5f * scale);
            auxPath.lineTo(3.5f * scale, 18.8f * scale);
            auxPath.quadTo(3.5f * scale, 20.5f * scale, 5.2f * scale, 20.5f * scale);
            auxPath.lineTo(16.8f * scale, 20.5f * scale);
            canvas.drawPath(auxPath, strokePaint);

            // Front rounded video card
            cardRect.set(6.8f * scale, 3.5f * scale, 20.5f * scale, 17.2f * scale);
            float cornerR = 2.0f * scale;
            if (filled) {
                canvas.drawRoundRect(cardRect, cornerR, cornerR, fillPaint);
                // Cutout play triangle in contrasting background tone
                int mode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
                boolean dark = mode == Configuration.UI_MODE_NIGHT_YES;
                int savedColor = fillPaint.getColor();
                fillPaint.setColor(dark ? 0xFF0F0F0F : Color.WHITE);
                iconPath.reset();
                iconPath.moveTo(11.6f * scale, 7.6f * scale);
                iconPath.lineTo(16.5f * scale, 10.35f * scale);
                iconPath.lineTo(11.6f * scale, 13.1f * scale);
                iconPath.close();
                canvas.drawPath(iconPath, fillPaint);
                fillPaint.setColor(savedColor);
            } else {
                canvas.drawRoundRect(cardRect, cornerR, cornerR, strokePaint);
                iconPath.reset();
                iconPath.moveTo(11.8f * scale, 7.9f * scale);
                iconPath.lineTo(16.2f * scale, 10.35f * scale);
                iconPath.lineTo(11.8f * scale, 12.8f * scale);
                iconPath.close();
                canvas.drawPath(iconPath, fillPaint);
            }
        }

        private void drawFolderIcon(Canvas canvas, float scale, boolean filled) {
            final float strokeDp = 1.55f;
            strokePaint.setStrokeWidth(strokeDp * scale);

            iconPath.reset();
            iconPath.moveTo(3.5f * scale, 6.2f * scale);
            iconPath.quadTo(3.5f * scale, 4.5f * scale, 5.2f * scale, 4.5f * scale);
            iconPath.lineTo(9.4f * scale, 4.5f * scale);
            iconPath.lineTo(11.2f * scale, 6.6f * scale);
            iconPath.lineTo(18.8f * scale, 6.6f * scale);
            iconPath.quadTo(20.5f * scale, 6.6f * scale, 20.5f * scale, 8.3f * scale);
            iconPath.lineTo(20.5f * scale, 17.8f * scale);
            iconPath.quadTo(20.5f * scale, 19.5f * scale, 18.8f * scale, 19.5f * scale);
            iconPath.lineTo(5.2f * scale, 19.5f * scale);
            iconPath.quadTo(3.5f * scale, 19.5f * scale, 3.5f * scale, 17.8f * scale);
            iconPath.close();

            if (filled) {
                canvas.drawPath(iconPath, fillPaint);
            } else {
                canvas.drawPath(iconPath, strokePaint);
            }
        }

        private void drawIconContent(Canvas target, float ox, float oy, float scale, boolean filled, String style) {
            target.save();
            target.translate(ox, oy);
            if ("LIBRARY".equals(style)) {
                drawLibraryIcon(target, scale, filled);
            } else if ("FOLDER".equals(style)) {
                drawFolderIcon(target, scale, filled);
            } else {
                drawPersonIcon(target, scale, filled);
            }
            target.restore();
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

            boolean filled = selectedState || isSelected();
            String style = YouTubeAddonSettings.LIBRARY_ICON_STYLE.get();

            if (YouTubeNavIconShadowHelper.isActive()) {
                try {
                    final int rev = YouTubeNavIconShadowHelper.getSettingsRevision();
                    if (cachedShadowBitmap == null
                            || cachedShadowBitmap.isRecycled()
                            || cachedShadowW != w
                            || cachedShadowH != h
                            || cachedShadowColor != color
                            || cachedShadowFilled != filled
                            || cachedShadowRevision != rev
                            || (style != null ? !style.equals(cachedShadowStyle) : cachedShadowStyle != null)) {
                        rebuildShadowBitmap(w, h, ox, oy, scale, color, filled, style, rev);
                    }
                    if (cachedShadowBitmap != null && !cachedShadowBitmap.isRecycled()) {
                        canvas.drawBitmap(cachedShadowBitmap, -cachedShadowPad, -cachedShadowPad, null);
                    }
                } catch (Throwable t) {
                    Logger.printDebug(() -> "LibraryIconView shadow skipped: " + t.getMessage());
                }
            } else if (cachedShadowBitmap != null) {
                releaseShadowCache();
            }

            drawIconContent(canvas, ox, oy, scale, filled, style);
        }

        private void rebuildShadowBitmap(
                int w,
                int h,
                float ox,
                float oy,
                float scale,
                int color,
                boolean filled,
                String style,
                int rev
        ) {
            releaseShadowCache();
            final float density = YouTubeNavIconShadowHelper.resolveDensity(getResources());
            final float radiusPx = Math.max(1f, YouTubeNavIconShadowHelper.getShadowRadiusDp() * density);
            final String shadowStyle = YouTubeNavIconShadowHelper.getShadowStyle();
            final int pad = (int) Math.ceil(radiusPx * 1.4f) + 4;
            final int totalW = w + pad * 2;
            final int totalH = h + pad * 2;
            if (totalW <= 0 || totalH <= 0 || totalW > 512 || totalH > 512) {
                return;
            }
            Bitmap iconBmp = null;
            try {
                iconBmp = Bitmap.createBitmap(totalW, totalH, Bitmap.Config.ARGB_8888);
                Canvas iconCanvas = new Canvas(iconBmp);
                drawIconContent(iconCanvas, ox + pad, oy + pad, scale, filled, style);
                final boolean lightIcon = Color.luminance(color) >= 0.48f;
                final int shadowColor = YouTubeNavIconShadowHelper.resolveShadowColor(lightIcon, shadowStyle);
                cachedShadowBitmap = YouTubeNavIconShadowHelper.buildShadowBitmapFromIcon(
                        iconBmp, pad, radiusPx, shadowStyle, shadowColor
                );
                cachedShadowPad = pad;
                cachedShadowW = w;
                cachedShadowH = h;
                cachedShadowColor = color;
                cachedShadowFilled = filled;
                cachedShadowStyle = style;
                cachedShadowRevision = rev;
            } catch (OutOfMemoryError oom) {
                Logger.printDebug(() -> "LibraryIconView shadow OOM skipped");
            } catch (Exception ex) {
                Logger.printDebug(() -> "LibraryIconView shadow rebuild failed: " + ex.getMessage());
            } finally {
                if (iconBmp != null && !iconBmp.isRecycled()) {
                    iconBmp.recycle();
                }
            }
        }
    }
}
