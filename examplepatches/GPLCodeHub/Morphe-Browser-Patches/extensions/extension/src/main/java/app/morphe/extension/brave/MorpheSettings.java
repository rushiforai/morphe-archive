package app.morphe.extension.brave;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Process;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Injects a native-looking "Morphe Patches" section at the very top of Brave's Settings page
 * (above Features) and presents a Material 3 Expressive fullscreen dialog matching Brave's
 * light, dark, and AMOLED themes.
 *
 * <p>Uses pure Android framework {@link View} injection inside {@code BraveSettingsActivity}
 * so it needs zero {@code androidx.preference} reflection, zero extra Gradle dependencies,
 * zero compiled resource IDs, and zero manifest edits.
 */
public final class MorpheSettings {

    private static final String TAG = "MorpheSettings";
    private static final String CONTAINER_TAG = "morphe_settings_entry_container";
    private static final int PADDING_TAG_ID = 0x5F4D5031; // stable unique tag id (top byte >= 0x02)
    private static final String ORIGIN_PREFS_CLASS =
            "org.chromium.chrome.browser.settings.BraveOriginPreferences";

    private static final java.util.WeakHashMap<Activity, android.view.ViewTreeObserver.OnGlobalLayoutListener>
            sLayoutListeners = new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<Activity, android.view.ViewTreeObserver.OnScrollChangedListener>
            sScrollListeners = new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<Activity, java.lang.ref.WeakReference<View>>
            sFirstItemRefs = new java.util.WeakHashMap<>();

    private static final int ICON_MORPHE = 0;
    private static final int ICON_VIDEO = 1;
    private static final int ICON_EXTENSIONS = 2;
    private static final int ICON_SPEED = 3;
    private static final int ICON_ORIGIN = 4;
    private static final int ICON_PALETTE = 5;
    private static final int ICON_GRID = 6;
    private static final int ICON_WALLPAPER = 7;
    private static final int ICON_BACK = 8;
    private static final int ICON_RESTART = 9;
    private static final int ICON_GESTURE = 10;
    private static final int ICON_BAR = 11;
    private static final int ICON_BOLT = 12;
    private static final int ICON_SEEK = 13;
    private static final int ICON_FIT = 14;
    private static final int ICON_HINT = 15;
    private static final int ICON_FLAG = 16;
    private static final int ICON_CHEVRON = 17;

    private MorpheSettings() {}

    /**
     * Hook invoked from {@code BraveSettingsActivity.onResume()V}.
     *
     * <p>Injects a native-styled "Morphe Patches" section directly into Brave's Android
     * {@link View} hierarchy using zero {@code androidx.preference} or {@code androidx.recyclerview}
     * reflection so it works even under aggressive R8 minification in Brave Nightly.
     */
    public static void attachToActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            MorphePrefs.init(activity);
            final View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (decor == null) return;

            decor.post(() -> updateCardInActivity(activity));

            if (!sLayoutListeners.containsKey(activity)) {
                final boolean[] pending = new boolean[]{false};
                android.view.ViewTreeObserver.OnGlobalLayoutListener listener = () -> {
                    if (pending[0] || activity.isFinishing() || activity.isDestroyed()) return;
                    pending[0] = true;
                    decor.post(() -> {
                        pending[0] = false;
                        updateCardInActivity(activity);
                    });
                };
                decor.getViewTreeObserver().addOnGlobalLayoutListener(listener);
                sLayoutListeners.put(activity, listener);
            }
            if (!sScrollListeners.containsKey(activity)) {
                android.view.ViewTreeObserver.OnScrollChangedListener scrollListener =
                        () -> syncOverlayScroll(activity);
                decor.getViewTreeObserver().addOnScrollChangedListener(scrollListener);
                sScrollListeners.put(activity, scrollListener);
            }
        } catch (Throwable t) {
            Log.w(TAG, "attachToActivity failed", t);
        }
    }

    /** Hook invoked from {@code BraveSettingsActivity.onPause()V} to avoid leaking listeners. */
    public static void detachFromActivity(Activity activity) {
        if (activity == null) return;
        try {
            android.view.ViewTreeObserver.OnGlobalLayoutListener listener = sLayoutListeners.remove(activity);
            android.view.ViewTreeObserver.OnScrollChangedListener scrollListener = sScrollListeners.remove(activity);
            if (activity.getWindow() != null) {
                View decor = activity.getWindow().getDecorView();
                if (decor != null && decor.getViewTreeObserver().isAlive()) {
                    if (listener != null) {
                        decor.getViewTreeObserver().removeOnGlobalLayoutListener(listener);
                    }
                    if (scrollListener != null) {
                        decor.getViewTreeObserver().removeOnScrollChangedListener(scrollListener);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void updateCardInActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;
            ViewGroup contentGroup = (ViewGroup) content;

            boolean isMain = isMainSettingsScreen(activity, contentGroup);
            View existing = contentGroup.findViewWithTag(CONTAINER_TAG);
            if (!isMain) {
                if (existing != null) {
                    removeInjectedCard(existing);
                }
                sFirstItemRefs.remove(activity);
                return;
            }

            View listView = findSettingsListView(activity, contentGroup);
            if (listView == null || !(listView.getParent() instanceof ViewGroup)) {
                return;
            }
            ViewGroup listParent = (ViewGroup) listView.getParent();

            if (existing != null && existing.getParent() == listParent) {
                updateEntrySummary(existing, activity);
                ensureTopPaddingForOverlay(listParent, listView, existing);
                syncOverlayScroll(activity);
                return;
            }
            if (existing != null) {
                removeInjectedCard(existing);
            }

            final View cardContainer = buildSettingsEntrySection(activity, () -> {
                View cur = contentGroup.findViewWithTag(CONTAINER_TAG);
                if (cur != null) updateEntrySummary(cur, activity);
            });
            cardContainer.setTag(CONTAINER_TAG);

            float density = activity.getResources().getDisplayMetrics().density;
            if (listParent instanceof LinearLayout
                    && ((LinearLayout) listParent).getOrientation() == LinearLayout.VERTICAL) {
                int listIdx = listParent.indexOfChild(listView);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                listParent.addView(cardContainer, Math.max(0, listIdx), lp);
            } else {
                // Overlay with opaque background + matching paddingTop + live scroll sync.
                listParent.setClipChildren(true);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.gravity = Gravity.TOP;
                listParent.addView(cardContainer, lp);
                cardContainer.bringToFront();
                cardContainer.post(() -> {
                    ensureTopPaddingForOverlay(listParent, listView, cardContainer);
                    syncOverlayScroll(activity);
                });
            }

            // Also attach direct framework scroll listener for 120Hz frame-accurate sync.
            listView.setOnScrollChangeListener((v, sx, sy, osx, osy) -> syncOverlayScroll(activity));
        } catch (Throwable t) {
            Log.w(TAG, "updateCardInActivity failed", t);
        }
    }

    private static void syncOverlayScroll(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;
            View card = content.findViewWithTag(CONTAINER_TAG);
            if (card == null || !(card.getParent() instanceof ViewGroup)) return;
            ViewGroup listParent = (ViewGroup) card.getParent();
            if (listParent instanceof LinearLayout
                    && ((LinearLayout) listParent).getOrientation() == LinearLayout.VERTICAL) {
                return;
            }
            View listView = findSettingsListView(activity, listParent);
            if (listView == null) return;

            int cardHeight = card.getHeight();
            if (cardHeight <= 0) return;

            Object savedTop = listView.getTag(PADDING_TAG_ID);
            int origTop = savedTop instanceof Integer ? (Integer) savedTop : 0;
            int expectedItem0Top = origTop + cardHeight;

            View firstChild = (listView instanceof ViewGroup && ((ViewGroup) listView).getChildCount() > 0)
                    ? ((ViewGroup) listView).getChildAt(0)
                    : null;

            float translationY;
            if (!listView.canScrollVertically(-1)) {
                if (firstChild != null) {
                    sFirstItemRefs.put(activity, new java.lang.ref.WeakReference<>(firstChild));
                }
                translationY = 0f;
            } else if (firstChild != null && isFirstSettingsItem(activity, firstChild)) {
                sFirstItemRefs.put(activity, new java.lang.ref.WeakReference<>(firstChild));
                translationY = Math.min(0f, firstChild.getTop() - expectedItem0Top);
            } else {
                int scrollOffset = readVerticalScrollOffset(listView);
                if (scrollOffset >= 0 && scrollOffset < cardHeight) {
                    translationY = -scrollOffset;
                } else {
                    translationY = -cardHeight;
                }
            }

            if (card.getTranslationY() != translationY) {
                card.setTranslationY(translationY);
            }
            int vis = (translationY + cardHeight > 1f) ? View.VISIBLE : View.INVISIBLE;
            if (card.getVisibility() != vis) {
                card.setVisibility(vis);
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isFirstSettingsItem(Activity activity, View child) {
        java.lang.ref.WeakReference<View> ref = sFirstItemRefs.get(activity);
        if (ref != null && ref.get() == child) return true;
        return containsAnyText(child, new String[]{
                "Features",
                "Brave Shields & privacy",
        });
    }

    private static int readVerticalScrollOffset(View view) {
        try {
            java.lang.reflect.Method m = view.getClass().getMethod("computeVerticalScrollOffset");
            Object val = m.invoke(view);
            if (val instanceof Integer) return (Integer) val;
        } catch (Throwable ignored) {
        }
        try {
            java.lang.reflect.Method m = View.class.getDeclaredMethod("computeVerticalScrollOffset");
            m.setAccessible(true);
            Object val = m.invoke(view);
            if (val instanceof Integer) return (Integer) val;
        } catch (Throwable ignored) {
        }
        return view.getScrollY();
    }

    private static void ensureTopPaddingForOverlay(ViewGroup listParent, View listView, View card) {
        if (listParent instanceof LinearLayout
                && ((LinearLayout) listParent).getOrientation() == LinearLayout.VERTICAL) {
            return;
        }
        int measured = card.getHeight();
        if (measured <= 0) {
            card.measure(
                    View.MeasureSpec.makeMeasureSpec(
                            Math.max(1, listParent.getWidth()), View.MeasureSpec.AT_MOST),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            measured = card.getMeasuredHeight();
        }
        if (measured <= 0) return;

        Object saved = listView.getTag(PADDING_TAG_ID);
        int origTop = saved instanceof Integer ? (Integer) saved : listView.getPaddingTop();
        boolean firstApply = !(saved instanceof Integer);
        if (firstApply) {
            listView.setTag(PADDING_TAG_ID, origTop);
        }
        int desiredTop = origTop + measured;
        boolean paddingChanged = listView.getPaddingTop() != desiredTop;
        if (paddingChanged) {
            listView.setPadding(
                    listView.getPaddingLeft(),
                    desiredTop,
                    listView.getPaddingRight(),
                    listView.getPaddingBottom());
        }
        if (listView instanceof ViewGroup) {
            ((ViewGroup) listView).setClipToPadding(false);
        }
        if (firstApply || paddingChanged) {
            final int scrollDelta = -measured;
            // Shift RecyclerView down immediately so item 0 sits below our card on launch.
            try {
                listView.scrollBy(0, scrollDelta);
            } catch (Throwable ignored) {
            }
            listView.post(() -> {
                Activity hostActivity = card.getContext() instanceof Activity
                        ? (Activity) card.getContext()
                        : (listView.getContext() instanceof Activity ? (Activity) listView.getContext() : null);
                try {
                    if (listView.getTag(PADDING_TAG_ID) != null
                            && listView instanceof ViewGroup
                            && ((ViewGroup) listView).getChildCount() > 0) {
                        View firstChild = ((ViewGroup) listView).getChildAt(0);
                        if (firstChild != null && firstChild.getTop() < desiredTop) {
                            boolean looksLikeTopItem = (hostActivity != null && isFirstSettingsItem(hostActivity, firstChild))
                                    || (firstApply && firstChild.getTop() >= origTop - 4);
                            if (looksLikeTopItem) {
                                listView.scrollBy(0, firstChild.getTop() - desiredTop);
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
                if (hostActivity != null) {
                    syncOverlayScroll(hostActivity);
                }
            });
        }
    }

    private static void removeInjectedCard(View existing) {
        if (!(existing.getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) existing.getParent();
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            Object saved = child.getTag(PADDING_TAG_ID);
            if (saved instanceof Integer) {
                child.setPadding(
                        child.getPaddingLeft(),
                        (Integer) saved,
                        child.getPaddingRight(),
                        child.getPaddingBottom());
                child.setTag(PADDING_TAG_ID, null);
            }
        }
        parent.removeView(existing);
    }

    private static boolean isMainSettingsScreen(Activity activity, View root) {
        try {
            Intent intent = activity.getIntent();
            if (intent != null) {
                String frag = intent.getStringExtra("show_fragment");
                if (frag != null && !frag.isEmpty() && !frag.endsWith(".MainSettings")) {
                    return false;
                }
            }
        } catch (Throwable ignored) {
        }
        // Check visible main-settings markers (works in English and avoids sub-screens).
        if (containsAnyText(root, new String[]{
                "Brave Shields & privacy",
                "Search settings",
                "Brave News",
                "Brave Wallet",
        })) {
            return true;
        }
        // Fallback for non-English locales: if there is no show_fragment extra and recycler_view exists.
        try {
            Intent intent = activity.getIntent();
            String frag = intent != null ? intent.getStringExtra("show_fragment") : null;
            if ((frag == null || frag.isEmpty()) && findSettingsListView(activity, root) != null) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static boolean containsAnyText(View v, String[] needles) {
        if (v == null || v.getVisibility() != View.VISIBLE) return false;
        if (CONTAINER_TAG.equals(v.getTag())) return false;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null) {
                String t = cs.toString().trim();
                for (String needle : needles) {
                    if (t.equalsIgnoreCase(needle)) return true;
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (containsAnyText(vg.getChildAt(i), needles)) return true;
            }
        }
        return false;
    }

    private static View findSettingsListView(Activity activity, View root) {
        // 1. Standard Chromium resource id name "recycler_view".
        try {
            int resId = activity.getResources().getIdentifier(
                    "recycler_view", "id", activity.getPackageName());
            if (resId != 0) {
                View found = root.findViewById(resId);
                if (found != null && found.getParent() instanceof ViewGroup) {
                    return found;
                }
            }
        } catch (Throwable ignored) {
        }
        // 2. Fallback: find any View whose resource entry name is "recycler_view" or class contains RecyclerView.
        return findListViewFallback(root);
    }

    private static View findListViewFallback(View v) {
        if (v == null || CONTAINER_TAG.equals(v.getTag())) return null;
        String clsName = v.getClass().getName();
        if (clsName.contains("RecyclerView") || clsName.contains("ListView")) {
            return v;
        }
        if (v.getId() != View.NO_ID) {
            try {
                String entry = v.getResources().getResourceEntryName(v.getId());
                if ("recycler_view".equals(entry) || "list".equals(entry)) {
                    return v;
                }
            } catch (Throwable ignored) {
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findListViewFallback(vg.getChildAt(i));
                if (found != null) return found;
            }
            if (vg.canScrollVertically(1) || vg.canScrollVertically(-1)) {
                return vg;
            }
        }
        return null;
    }

    private static View buildSettingsEntrySection(Activity activity, Runnable onAfterClose) {
        Palette p = Palette.from(activity);
        float density = activity.getResources().getDisplayMetrics().density;

        LinearLayout wrapper = new LinearLayout(activity);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setBackgroundColor(p.background);
        wrapper.setPadding(dp(density, 16), dp(density, 8), dp(density, 16), dp(density, 8));

        TextView header = new TextView(activity);
        header.setText("Morphe Patches");
        header.setTextColor(p.sectionHeader);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        header.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hLp.leftMargin = dp(density, 12);
        hLp.bottomMargin = dp(density, 6);
        wrapper.addView(header, hLp);

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setMinimumHeight(dp(density, 60));
        card.setPadding(dp(density, 16), dp(density, 12), dp(density, 16), dp(density, 12));
        card.setBackground(rippledRect(p.cardBg, p.ripple, dp(density, 22)));
        card.setClickable(true);
        card.setFocusable(true);

        ImageView iconView = new ImageView(activity);
        iconView.setImageDrawable(createIconDrawable(activity, ICON_MORPHE, p.accent, 24));
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                dp(density, 24), dp(density, 24));
        iconLp.rightMargin = dp(density, 16);
        card.addView(iconView, iconLp);

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = new TextView(activity);
        titleView.setText("Morphe Patches");
        titleView.setTextColor(p.textPrimary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        textCol.addView(titleView);

        TextView subView = new TextView(activity);
        subView.setTag("morphe_entry_summary");
        subView.setText(buildEntrySummary(MorphePrefs.countInstalledPatches(activity)));
        subView.setTextColor(p.textSecondary);
        subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.topMargin = dp(density, 1);
        textCol.addView(subView, sLp);

        card.addView(textCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView chevron = new ImageView(activity);
        chevron.setImageDrawable(createIconDrawable(activity, ICON_CHEVRON, p.textSecondary, 20));
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                dp(density, 20), dp(density, 20));
        cLp.leftMargin = dp(density, 8);
        card.addView(chevron, cLp);

        card.setOnClickListener(v -> openSettingsDialog(activity, onAfterClose));
        wrapper.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return wrapper;
    }

    private static void updateEntrySummary(View container, Context context) {
        View sub = container.findViewWithTag("morphe_entry_summary");
        if (sub instanceof TextView) {
            ((TextView) sub).setText(buildEntrySummary(MorphePrefs.countInstalledPatches(context)));
        }
    }

    private static String buildEntrySummary(int installedCount) {
        if (installedCount <= 0) {
            return "Manage patch toggles & features";
        }
        return installedCount + (installedCount == 1 ? " patch" : " patches")
                + " installed · Toggle features";
    }

    /** Opens the full-screen Brave-matched Morphe Patches settings dialog. */
    public static void openSettingsDialog(Activity activity, Runnable onDismissCallback) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        MorphePrefs.init(activity);
        final Palette p = Palette.from(activity);
        final float density = activity.getResources().getDisplayMetrics().density;

        final Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        final boolean[] needsRestart = new boolean[]{false};

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(p.background);
        root.setFitsSystemWindows(true);

        // --- Top app bar matching Brave Settings ---
        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(density, 6), dp(density, 6), dp(density, 8), dp(density, 6));
        LinearLayout.LayoutParams tbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(density, 56));
        root.addView(topBar, tbLp);

        FrameLayout backBtn = createIconButton(activity, density, ICON_BACK, p.textPrimary, p.ripple);
        backBtn.setContentDescription("Back");
        backBtn.setOnClickListener(v -> dialog.dismiss());
        topBar.addView(backBtn, new LinearLayout.LayoutParams(dp(density, 44), dp(density, 44)));

        TextView titleView = new TextView(activity);
        titleView.setText("Morphe Patches");
        titleView.setTextColor(p.textPrimary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.leftMargin = dp(density, 10);
        topBar.addView(titleView, titleLp);

        final FrameLayout restartTopBtn = createIconButton(activity, density, ICON_RESTART, p.accent, p.ripple);
        restartTopBtn.setContentDescription("Restart Brave");
        restartTopBtn.setVisibility(View.GONE);
        restartTopBtn.setOnClickListener(v -> restartBrave(activity));
        topBar.addView(restartTopBtn, new LinearLayout.LayoutParams(dp(density, 44), dp(density, 44)));

        // --- Scrollable body ---
        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(scroll, scrollLp);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(density, 16), dp(density, 4), dp(density, 16), dp(density, 28));
        scroll.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // --- Restart banner (hidden until a restart-required setting changes) ---
        final LinearLayout restartBanner = new LinearLayout(activity);
        restartBanner.setOrientation(LinearLayout.HORIZONTAL);
        restartBanner.setGravity(Gravity.CENTER_VERTICAL);
        restartBanner.setPadding(dp(density, 16), dp(density, 12), dp(density, 12), dp(density, 12));
        restartBanner.setBackground(roundedRect(p.bannerBg, dp(density, 20), dp(density, 1), p.accentSoftBorder));
        restartBanner.setVisibility(View.GONE);

        TextView bannerText = new TextView(activity);
        bannerText.setText("Restart Brave to apply changes");
        bannerText.setTextColor(p.textPrimary);
        bannerText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        bannerText.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        restartBanner.addView(bannerText, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView restartPill = new TextView(activity);
        restartPill.setText("Restart");
        restartPill.setTextColor(p.onAccent);
        restartPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        restartPill.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        restartPill.setPadding(dp(density, 16), dp(density, 8), dp(density, 16), dp(density, 8));
        restartPill.setBackground(rippledRect(p.accent, p.rippleOnAccent, dp(density, 20)));
        restartPill.setOnClickListener(v -> restartBrave(activity));
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.leftMargin = dp(density, 10);
        restartBanner.addView(restartPill, pillLp);

        LinearLayout.LayoutParams bannerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bannerLp.bottomMargin = dp(density, 14);
        content.addView(restartBanner, bannerLp);

        Runnable markNeedsRestart = () -> {
            needsRestart[0] = true;
            restartBanner.setVisibility(View.VISIBLE);
            restartTopBtn.setVisibility(View.VISIBLE);
        };

        boolean hasVideo = MorphePrefs.isPatchInstalled(activity, MorphePrefs.PATCH_VIDEO_PLAYER);
        boolean hasExt = MorphePrefs.isPatchInstalled(activity, MorphePrefs.PATCH_EXTENSIONS_TOOLBAR);
        boolean hasStartup = MorphePrefs.isPatchInstalled(activity, MorphePrefs.PATCH_STARTUP_OPT);
        boolean hasOrigin = MorphePrefs.isPatchInstalled(activity, MorphePrefs.PATCH_BRAVE_ORIGIN);
        boolean hasAmoled = MorphePrefs.isPatchInstalled(activity, MorphePrefs.PATCH_AMOLED_THEME);
        boolean hasNtp4 = MorphePrefs.isPatchInstalled(activity, MorphePrefs.PATCH_NTP_FOUR_COLUMNS);
        boolean hasWallpaper = MorphePrefs.isPatchInstalled(activity, MorphePrefs.PATCH_CUSTOM_NTP_WALLPAPER);

        int installedCount = (hasVideo ? 1 : 0) + (hasExt ? 1 : 0) + (hasStartup ? 1 : 0)
                + (hasOrigin ? 1 : 0) + (hasAmoled ? 1 : 0) + (hasNtp4 ? 1 : 0)
                + (hasWallpaper ? 1 : 0);

        final List<Runnable> refreshers = new ArrayList<>();

        // --- Section: Brave Enhanced Video Player ---
        if (hasVideo) {
            addSectionHeader(activity, content, density, p, "Enhanced Video Player");
            LinearLayout group = createCardGroup(activity, content, density);
            final List<View> subRows = new ArrayList<>();
            final List<MorpheToggleSwitch> subSwitches = new ArrayList<>();

            boolean vpMasterOn = MorphePrefs.getBool(activity, MorphePrefs.KEY_VP_ENABLED, true);
            Runnable syncJs = () -> VideoGestures.pushConfigToActiveTab(activity);

            MorpheToggleSwitch masterSw = addToggleRow(
                    activity, group, density, p,
                    0, 7,
                    ICON_VIDEO,
                    "Enhanced Video Player",
                    "Controls, bar and gestures",
                    vpMasterOn,
                    checked -> {
                        MorphePrefs.setBool(activity, MorphePrefs.KEY_VP_ENABLED, checked);
                        setSubEnabled(subRows, subSwitches, checked);
                        syncJs.run();
                    });
            refreshers.add(() -> {
                boolean on = MorphePrefs.getBool(activity, MorphePrefs.KEY_VP_ENABLED, true);
                masterSw.setChecked(on, true);
                setSubEnabled(subRows, subSwitches, on);
            });

            addVideoSubRow(activity, group, density, p, 1, 7, ICON_BAR,
                    "Floating Player bar", "Show inline controls on videos",
                    MorphePrefs.KEY_VP_FLOATING_BAR, vpMasterOn, subRows, subSwitches, refreshers, syncJs);
            addVideoSubRow(activity, group, density, p, 2, 7, ICON_GESTURE,
                    "Brightness & volume gestures", "Swipe up or down in fullscreen",
                    MorphePrefs.KEY_VP_GESTURES, vpMasterOn, subRows, subSwitches, refreshers, syncJs);
            addVideoSubRow(activity, group, density, p, 3, 7, ICON_BOLT,
                    "Long-press 2× speed", "Hold to speed up playback",
                    MorphePrefs.KEY_VP_LONG_PRESS_SPEED, vpMasterOn, subRows, subSwitches, refreshers, syncJs);
            addVideoSubRow(activity, group, density, p, 4, 7, ICON_SEEK,
                    "Double-tap seek (±10s)", "Tap left or right side to skip",
                    MorphePrefs.KEY_VP_DOUBLE_TAP_SEEK, vpMasterOn, subRows, subSwitches, refreshers, syncJs);
            addVideoSubRow(activity, group, density, p, 5, 7, ICON_FIT,
                    "Default fit to screen", "Fit video in fullscreen",
                    MorphePrefs.KEY_VP_FIT_TO_SCREEN, vpMasterOn, subRows, subSwitches, refreshers, syncJs);
            addVideoSubRow(activity, group, density, p, 6, 7, ICON_HINT,
                    "Hide exit fullscreen hint", "Hide the hint when entering fullscreen",
                    MorphePrefs.KEY_VP_HIDE_EXIT_BUBBLE, vpMasterOn, subRows, subSwitches, refreshers, syncJs);
        }

        // --- Section: Brave Extensions Toolbar ---
        if (hasExt) {
            addSectionHeader(activity, content, density, p, "Extensions Toolbar");
            LinearLayout group = createCardGroup(activity, content, density);

            MorpheToggleSwitch btnSw = addToggleRow(
                    activity, group, density, p,
                    0, 2,
                    ICON_EXTENSIONS,
                    "Show Extensions button",
                    "Display puzzle icon next to tab switcher",
                    MorphePrefs.getBool(activity, MorphePrefs.KEY_EXT_TOOLBAR_ENABLED, true),
                    checked -> {
                        MorphePrefs.setBool(activity, MorphePrefs.KEY_EXT_TOOLBAR_ENABLED, checked);
                        markNeedsRestart.run();
                    });
            MorpheToggleSwitch flagSw = addToggleRow(
                    activity, group, density, p,
                    1, 2,
                    ICON_FLAG,
                    "Auto-enable extensions flag",
                    "Enables brave-android-extensions on startup · Restart",
                    MorphePrefs.getBool(activity, MorphePrefs.KEY_EXT_AUTO_ENABLE_FLAG, true),
                    checked -> {
                        MorphePrefs.setBool(activity, MorphePrefs.KEY_EXT_AUTO_ENABLE_FLAG, checked);
                        markNeedsRestart.run();
                    });
            refreshers.add(() -> {
                btnSw.setChecked(MorphePrefs.getBool(activity, MorphePrefs.KEY_EXT_TOOLBAR_ENABLED, true), true);
                flagSw.setChecked(MorphePrefs.getBool(activity, MorphePrefs.KEY_EXT_AUTO_ENABLE_FLAG, true), true);
            });
        }

        // --- Section: Performance ---
        if (hasStartup) {
            addSectionHeader(activity, content, density, p, "Performance");
            LinearLayout group = createCardGroup(activity, content, density);

            MorpheToggleSwitch optSw = addToggleRow(
                    activity, group, density, p,
                    0, 1,
                    ICON_SPEED,
                    "Startup optimization",
                    "Skip OEM partner customizations · Restart",
                    MorphePrefs.getBool(activity, MorphePrefs.KEY_STARTUP_OPT_ENABLED, true),
                    checked -> {
                        MorphePrefs.setBool(activity, MorphePrefs.KEY_STARTUP_OPT_ENABLED, checked);
                        markNeedsRestart.run();
                    });
            refreshers.add(() -> optSw.setChecked(
                    MorphePrefs.getBool(activity, MorphePrefs.KEY_STARTUP_OPT_ENABLED, true), true));
        }

        // --- Section: Brave Origin ---
        if (hasOrigin) {
            addSectionHeader(activity, content, density, p, "Brave Origin");
            LinearLayout group = createCardGroup(activity, content, density);
            addActionRow(activity, group, density, p, 0, 1, ICON_ORIGIN,
                    "Manage Origin switches",
                    "Rewards, News, Wallet, VPN, Leo AI & telemetry",
                    () -> openBraveOriginSettings(activity));
        }

        // --- Section: Static installed patches ---
        int staticCount = (hasAmoled ? 1 : 0) + (hasNtp4 ? 1 : 0) + (hasWallpaper ? 1 : 0);
        if (staticCount > 0) {
            addSectionHeader(activity, content, density, p, "Applied Statically");
            LinearLayout group = createCardGroup(activity, content, density);
            int idx = 0;
            if (hasAmoled) {
                addInfoRow(activity, group, density, p, idx++, staticCount, ICON_PALETTE,
                        "Brave AMOLED theme", "Baked into dark resources · Re-patch to change");
            }
            if (hasNtp4) {
                addInfoRow(activity, group, density, p, idx++, staticCount, ICON_GRID,
                        "NTP four-column tiles", "Applied statically · Re-patch to change");
            }
            if (hasWallpaper) {
                addInfoRow(activity, group, density, p, idx, staticCount, ICON_WALLPAPER,
                        "Custom NTP wallpaper", "Selected at patch time · Re-patch to change");
            }
        }

        // --- Empty state if no other patch markers found ---
        if (installedCount == 0) {
            addSectionHeader(activity, content, density, p, "Installed Patches");
            LinearLayout group = createCardGroup(activity, content, density);
            addInfoRow(activity, group, density, p, 0, 1, ICON_MORPHE,
                    "No toggleable patches detected",
                    "Select Video Player, Extensions Toolbar, or Startup Optimization when patching in Morphe Manager.");
        }

        // --- Footer & Reset button ---
        if (hasVideo || hasExt || hasStartup) {
            LinearLayout actions = new LinearLayout(activity);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            actLp.topMargin = dp(density, 20);
            content.addView(actions, actLp);

            TextView resetBtn = new TextView(activity);
            resetBtn.setText("Reset toggles to default");
            resetBtn.setTextColor(p.accent);
            resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            resetBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            resetBtn.setPadding(dp(density, 22), dp(density, 12), dp(density, 22), dp(density, 12));
            resetBtn.setBackground(rippledRect(p.cardBg, p.ripple, dp(density, 24)));
            resetBtn.setOnClickListener(v -> showResetConfirm(activity, p, () -> {
                MorphePrefs.resetAll(activity);
                for (Runnable r : refreshers) r.run();
                if (hasVideo) VideoGestures.pushConfigToActiveTab(activity);
                if (hasExt || hasStartup) markNeedsRestart.run();
                Toast.makeText(activity, "All toggles reset to default", Toast.LENGTH_SHORT).show();
            }));
            actions.addView(resetBtn);
        }

        TextView footer = new TextView(activity);
        footer.setText("Morphe Browser Patches · " + installedCount
                + (installedCount == 1 ? " patch" : " patches") + " installed");
        footer.setTextColor(p.textSecondary);
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footLp.topMargin = dp(density, 16);
        content.addView(footer, footLp);

        dialog.setContentView(root);
        dialog.setOnDismissListener(d -> {
            if (onDismissCallback != null) onDismissCallback.run();
        });

        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new ColorDrawable(p.background));
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(p.background);
            window.setNavigationBarColor(p.background);
            if (!p.isDark) {
                View decor = window.getDecorView();
                int flags = decor.getSystemUiVisibility();
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                decor.setSystemUiVisibility(flags);
            }
        }
        dialog.show();
    }

    private static void addVideoSubRow(
            Activity activity,
            LinearLayout group,
            float density,
            Palette p,
            int index,
            int total,
            int iconId,
            String title,
            String subtitle,
            String prefKey,
            boolean masterOn,
            List<View> subRows,
            List<MorpheToggleSwitch> subSwitches,
            List<Runnable> refreshers,
            Runnable syncJs) {
        final View[] rowHolder = new View[1];
        MorpheToggleSwitch sw = addToggleRow(
                activity, group, density, p, index, total, iconId, title, subtitle,
                MorphePrefs.getBool(activity, prefKey, true),
                checked -> {
                    MorphePrefs.setBool(activity, prefKey, checked);
                    syncJs.run();
                });
        rowHolder[0] = (View) sw.getParent();
        subRows.add(rowHolder[0]);
        subSwitches.add(sw);
        setRowInteractive(rowHolder[0], sw, masterOn);
        refreshers.add(() -> sw.setChecked(MorphePrefs.getBool(activity, prefKey, true), true));
    }

    private static void setSubEnabled(
            List<View> rows, List<MorpheToggleSwitch> switches, boolean enabled) {
        for (int i = 0; i < rows.size(); i++) {
            setRowInteractive(rows.get(i), switches.get(i), enabled);
        }
    }

    private static void setRowInteractive(View row, MorpheToggleSwitch sw, boolean enabled) {
        row.setEnabled(enabled);
        row.setClickable(enabled);
        sw.setEnabled(enabled);
        row.animate().alpha(enabled ? 1f : 0.42f).setDuration(160).start();
    }

    private static void addSectionHeader(
            Context ctx, LinearLayout parent, float density, Palette p, String text) {
        TextView header = new TextView(ctx);
        header.setText(text);
        header.setTextColor(p.sectionHeader);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        header.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(density, 12);
        lp.topMargin = dp(density, 18);
        lp.bottomMargin = dp(density, 8);
        parent.addView(header, lp);
    }

    private static LinearLayout createCardGroup(Context ctx, LinearLayout parent, float density) {
        LinearLayout group = new LinearLayout(ctx);
        group.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        parent.addView(group, lp);
        return group;
    }

    private static MorpheToggleSwitch addToggleRow(
            Context ctx,
            LinearLayout group,
            float density,
            Palette p,
            int index,
            int total,
            int iconId,
            String title,
            String subtitle,
            boolean initial,
            OnToggleListener listener) {
        LinearLayout row = buildBaseRow(ctx, group, density, p, index, total, iconId, title, subtitle, true);
        final MorpheToggleSwitch sw = new MorpheToggleSwitch(ctx, density, p, initial);
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                dp(density, 52), dp(density, 32));
        swLp.leftMargin = dp(density, 12);
        row.addView(sw, swLp);

        row.setOnClickListener(v -> {
            if (!row.isEnabled()) return;
            boolean next = !sw.isChecked();
            sw.setChecked(next, true);
            if (listener != null) listener.onToggle(next);
        });
        sw.setOnClickListener(v -> row.performClick());
        return sw;
    }

    private static void addActionRow(
            Context ctx,
            LinearLayout group,
            float density,
            Palette p,
            int index,
            int total,
            int iconId,
            String title,
            String subtitle,
            Runnable onClick) {
        LinearLayout row = buildBaseRow(ctx, group, density, p, index, total, iconId, title, subtitle, true);
        ImageView chevron = new ImageView(ctx);
        chevron.setImageDrawable(createIconDrawable(ctx, ICON_CHEVRON, p.textSecondary, 20));
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                dp(density, 20), dp(density, 20));
        cLp.leftMargin = dp(density, 8);
        row.addView(chevron, cLp);
        row.setOnClickListener(v -> {
            if (onClick != null) onClick.run();
        });
    }

    private static void addInfoRow(
            Context ctx,
            LinearLayout group,
            float density,
            Palette p,
            int index,
            int total,
            int iconId,
            String title,
            String subtitle) {
        LinearLayout row = buildBaseRow(ctx, group, density, p, index, total, iconId, title, subtitle, false);
        TextView badge = new TextView(ctx);
        badge.setText("Static");
        badge.setTextColor(p.accent);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        badge.setPadding(dp(density, 10), dp(density, 4), dp(density, 10), dp(density, 4));
        badge.setBackground(roundedRect(p.badgeBg, dp(density, 12), 0, 0));
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bLp.leftMargin = dp(density, 10);
        row.addView(badge, bLp);
    }

    private static LinearLayout buildBaseRow(
            Context ctx,
            LinearLayout group,
            float density,
            Palette p,
            int index,
            int total,
            int iconId,
            String title,
            String subtitle,
            boolean clickable) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(density, 64));
        row.setPadding(dp(density, 16), dp(density, 12), dp(density, 16), dp(density, 12));

        float outer = dp(density, 22);
        float inner = dp(density, 4);
        float topR = (index == 0) ? outer : inner;
        float botR = (index == total - 1) ? outer : inner;
        float[] radii = {topR, topR, topR, topR, botR, botR, botR, botR};
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(p.cardBg);
        bg.setCornerRadii(radii);
        if (clickable) {
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(Color.WHITE);
            mask.setCornerRadii(radii);
            row.setBackground(new RippleDrawable(ColorStateList.valueOf(p.ripple), bg, mask));
            row.setClickable(true);
            row.setFocusable(true);
        } else {
            row.setBackground(bg);
        }

        ImageView iconView = new ImageView(ctx);
        iconView.setImageDrawable(createIconDrawable(ctx, iconId, p.accent, 24));
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                dp(density, 24), dp(density, 24));
        iconLp.rightMargin = dp(density, 16);
        row.addView(iconView, iconLp);

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = new TextView(ctx);
        titleView.setText(title);
        titleView.setTextColor(p.textPrimary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        textCol.addView(titleView);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView subView = new TextView(ctx);
            subView.setText(subtitle);
            subView.setTextColor(p.textSecondary);
            subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sLp.topMargin = dp(density, 2);
            textCol.addView(subView, sLp);
        }

        row.addView(textCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (index > 0) {
            rowLp.topMargin = dp(density, 2);
        }
        group.addView(row, rowLp);
        return row;
    }

    private static void showResetConfirm(Activity activity, Palette p, Runnable onConfirm) {
        new AlertDialog.Builder(activity)
                .setTitle("Reset Morphe toggles?")
                .setMessage("All patch and feature toggles will be restored to enabled (default).")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset", (d, w) -> {
                    if (onConfirm != null) onConfirm.run();
                })
                .show();
    }

    private static void openBraveOriginSettings(Activity activity) {
        try {
            ClassLoader cl = activity.getClassLoader();
            Class<?> fragClass = Class.forName(ORIGIN_PREFS_CLASS, false, cl);
            Class<?> settingsActClass = Class.forName(
                    "org.chromium.chrome.browser.settings.BraveSettingsActivity", false, cl);
            Intent intent = new Intent(activity, settingsActClass);
            intent.putExtra("show_fragment", fragClass.getName());
            activity.startActivity(intent);
        } catch (Throwable t) {
            Log.w(TAG, "Unable to open BraveOriginPreferences", t);
            Toast.makeText(activity,
                    "Open Brave Settings → Brave Origin to adjust Origin switches",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private static void restartBrave(Activity activity) {
        try {
            Intent launch = activity.getPackageManager()
                    .getLaunchIntentForPackage(activity.getPackageName());
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                activity.startActivity(launch);
            }
            activity.finishAffinity();
            Process.killProcess(Process.myPid());
        } catch (Throwable t) {
            Log.w(TAG, "restartBrave failed", t);
        }
    }

    // --- Drawing & Theme Helpers ---
    private static int dp(float density, float value) {
        return Math.round(value * density);
    }

    private static GradientDrawable roundedRect(int fill, float radius, int strokeW, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(radius);
        if (strokeW > 0) d.setStroke(strokeW, strokeColor);
        return d;
    }

    private static RippleDrawable rippledRect(int fill, int rippleColor, float radius) {
        GradientDrawable content = roundedRect(fill, radius, 0, 0);
        GradientDrawable mask = roundedRect(Color.WHITE, radius, 0, 0);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    private static FrameLayout createIconButton(
            Context ctx, float density, int iconId, int tint, int ripple) {
        FrameLayout box = new FrameLayout(ctx);
        box.setBackground(new RippleDrawable(
                ColorStateList.valueOf(ripple),
                null,
                roundedRect(Color.WHITE, dp(density, 22), 0, 0)));
        box.setClickable(true);
        box.setFocusable(true);
        ImageView iv = new ImageView(ctx);
        iv.setImageDrawable(createIconDrawable(ctx, iconId, tint, 24));
        box.addView(iv, new FrameLayout.LayoutParams(
                dp(density, 24), dp(density, 24), Gravity.CENTER));
        return box;
    }

    private static Drawable createIconDrawable(Context ctx, int iconId, int color, int sizeDp) {
        float density = ctx.getResources().getDisplayMetrics().density;
        int px = Math.max(24, Math.round(sizeDp * density));
        Bitmap bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float s = px / 24f;

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.9f * s);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);

        switch (iconId) {
            case ICON_MORPHE: {
                // Layered diamond / sliders mark matching Brave's clean outline icons
                Path path = new Path();
                path.moveTo(12 * s, 3.5f * s);
                path.lineTo(20.5f * s, 8 * s);
                path.lineTo(12 * s, 12.5f * s);
                path.lineTo(3.5f * s, 8 * s);
                path.close();
                c.drawPath(path, p);
                Path p2 = new Path();
                p2.moveTo(3.5f * s, 12 * s);
                p2.lineTo(12 * s, 16.5f * s);
                p2.lineTo(20.5f * s, 12 * s);
                c.drawPath(p2, p);
                Path p3 = new Path();
                p3.moveTo(3.5f * s, 16 * s);
                p3.lineTo(12 * s, 20.5f * s);
                p3.lineTo(20.5f * s, 16 * s);
                c.drawPath(p3, p);
                break;
            }
            case ICON_VIDEO: {
                c.drawRoundRect(new RectF(3 * s, 5 * s, 21 * s, 19 * s), 3 * s, 3 * s, p);
                Path play = new Path();
                play.moveTo(10 * s, 9 * s);
                play.lineTo(15.5f * s, 12 * s);
                play.lineTo(10 * s, 15 * s);
                play.close();
                c.drawPath(play, p);
                break;
            }
            case ICON_EXTENSIONS: {
                // Simple puzzle outline
                Path path = new Path();
                path.moveTo(5 * s, 9 * s);
                path.lineTo(9 * s, 9 * s);
                path.quadTo(9 * s, 5 * s, 12 * s, 5 * s);
                path.quadTo(15 * s, 5 * s, 15 * s, 9 * s);
                path.lineTo(19 * s, 9 * s);
                path.lineTo(19 * s, 13 * s);
                path.quadTo(15.5f * s, 13 * s, 15.5f * s, 15.5f * s);
                path.quadTo(15.5f * s, 18 * s, 19 * s, 18 * s);
                path.lineTo(19 * s, 20 * s);
                path.lineTo(5 * s, 20 * s);
                path.close();
                c.drawPath(path, p);
                break;
            }
            case ICON_SPEED:
            case ICON_BOLT: {
                Path path = new Path();
                path.moveTo(13 * s, 3 * s);
                path.lineTo(5 * s, 13 * s);
                path.lineTo(11.5f * s, 13 * s);
                path.lineTo(10.5f * s, 21 * s);
                path.lineTo(19 * s, 10.5f * s);
                path.lineTo(12.5f * s, 10.5f * s);
                path.close();
                c.drawPath(path, p);
                break;
            }
            case ICON_ORIGIN: {
                Path shield = new Path();
                shield.moveTo(12 * s, 3.5f * s);
                shield.lineTo(19 * s, 6.5f * s);
                shield.lineTo(19 * s, 12 * s);
                shield.quadTo(19 * s, 17.5f * s, 12 * s, 20.5f * s);
                shield.quadTo(5 * s, 17.5f * s, 5 * s, 12 * s);
                shield.lineTo(5 * s, 6.5f * s);
                shield.close();
                c.drawPath(shield, p);
                c.drawLine(9 * s, 12 * s, 11.2f * s, 14.2f * s, p);
                c.drawLine(11.2f * s, 14.2f * s, 15.5f * s, 9.8f * s, p);
                break;
            }
            case ICON_PALETTE: {
                c.drawCircle(12 * s, 12 * s, 8.5f * s, p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(9 * s, 9.5f * s, 1.3f * s, p);
                c.drawCircle(14.5f * s, 9.5f * s, 1.3f * s, p);
                c.drawCircle(9 * s, 14.5f * s, 1.3f * s, p);
                break;
            }
            case ICON_GRID: {
                c.drawRoundRect(new RectF(4 * s, 4 * s, 10.5f * s, 10.5f * s), 1.8f * s, 1.8f * s, p);
                c.drawRoundRect(new RectF(13.5f * s, 4 * s, 20 * s, 10.5f * s), 1.8f * s, 1.8f * s, p);
                c.drawRoundRect(new RectF(4 * s, 13.5f * s, 10.5f * s, 20 * s), 1.8f * s, 1.8f * s, p);
                c.drawRoundRect(new RectF(13.5f * s, 13.5f * s, 20 * s, 20 * s), 1.8f * s, 1.8f * s, p);
                break;
            }
            case ICON_WALLPAPER: {
                c.drawRoundRect(new RectF(3.5f * s, 5 * s, 20.5f * s, 19 * s), 2.5f * s, 2.5f * s, p);
                c.drawCircle(8.5f * s, 9.5f * s, 1.5f * s, p);
                Path mnt = new Path();
                mnt.moveTo(4.5f * s, 17 * s);
                mnt.lineTo(10.5f * s, 12 * s);
                mnt.lineTo(14.5f * s, 15 * s);
                mnt.lineTo(17 * s, 13 * s);
                mnt.lineTo(20 * s, 16.5f * s);
                c.drawPath(mnt, p);
                break;
            }
            case ICON_BACK: {
                c.drawLine(19 * s, 12 * s, 5.5f * s, 12 * s, p);
                c.drawLine(11.5f * s, 6 * s, 5.5f * s, 12 * s, p);
                c.drawLine(11.5f * s, 18 * s, 5.5f * s, 12 * s, p);
                break;
            }
            case ICON_RESTART: {
                c.drawArc(new RectF(5 * s, 5 * s, 19 * s, 19 * s), 45, 290, false, p);
                c.drawLine(15.5f * s, 4.5f * s, 18.5f * s, 8 * s, p);
                c.drawLine(18.5f * s, 8 * s, 14.5f * s, 8.5f * s, p);
                break;
            }
            case ICON_GESTURE: {
                c.drawLine(8 * s, 5 * s, 8 * s, 19 * s, p);
                c.drawLine(5.5f * s, 7.5f * s, 8 * s, 5 * s, p);
                c.drawLine(10.5f * s, 7.5f * s, 8 * s, 5 * s, p);
                c.drawLine(16 * s, 5 * s, 16 * s, 19 * s, p);
                c.drawLine(13.5f * s, 16.5f * s, 16 * s, 19 * s, p);
                c.drawLine(18.5f * s, 16.5f * s, 16 * s, 19 * s, p);
                break;
            }
            case ICON_BAR: {
                c.drawRoundRect(new RectF(3 * s, 8 * s, 21 * s, 16 * s), 4 * s, 4 * s, p);
                c.drawCircle(8 * s, 12 * s, 1.3f * s, p);
                c.drawCircle(12 * s, 12 * s, 1.3f * s, p);
                c.drawCircle(16 * s, 12 * s, 1.3f * s, p);
                break;
            }
            case ICON_SEEK: {
                Path p1 = new Path();
                p1.moveTo(4 * s, 7 * s);
                p1.lineTo(11 * s, 12 * s);
                p1.lineTo(4 * s, 17 * s);
                p1.close();
                c.drawPath(p1, p);
                Path p2 = new Path();
                p2.moveTo(12.5f * s, 7 * s);
                p2.lineTo(19.5f * s, 12 * s);
                p2.lineTo(12.5f * s, 17 * s);
                p2.close();
                c.drawPath(p2, p);
                break;
            }
            case ICON_FIT: {
                c.drawLine(4 * s, 9 * s, 4 * s, 5 * s, p);
                c.drawLine(4 * s, 5 * s, 8 * s, 5 * s, p);
                c.drawLine(16 * s, 5 * s, 20 * s, 5 * s, p);
                c.drawLine(20 * s, 5 * s, 20 * s, 9 * s, p);
                c.drawLine(20 * s, 15 * s, 20 * s, 19 * s, p);
                c.drawLine(20 * s, 19 * s, 16 * s, 19 * s, p);
                c.drawLine(8 * s, 19 * s, 4 * s, 19 * s, p);
                c.drawLine(4 * s, 19 * s, 4 * s, 15 * s, p);
                break;
            }
            case ICON_HINT: {
                c.drawCircle(12 * s, 12 * s, 8 * s, p);
                c.drawLine(5 * s, 5 * s, 19 * s, 19 * s, p);
                break;
            }
            case ICON_FLAG: {
                c.drawLine(6 * s, 4 * s, 6 * s, 20 * s, p);
                Path f = new Path();
                f.moveTo(6 * s, 5 * s);
                f.lineTo(18 * s, 5 * s);
                f.lineTo(15.5f * s, 9.5f * s);
                f.lineTo(18 * s, 14 * s);
                f.lineTo(6 * s, 14 * s);
                c.drawPath(f, p);
                break;
            }
            case ICON_CHEVRON: {
                c.drawLine(9 * s, 6 * s, 15 * s, 12 * s, p);
                c.drawLine(15 * s, 12 * s, 9 * s, 18 * s, p);
                break;
            }
            default:
                break;
        }
        return new BitmapDrawable(ctx.getResources(), bmp);
    }

    private interface OnToggleListener {
        void onToggle(boolean checked);
    }

    /** Crisp Material 3 pill toggle switch drawn on Canvas with smooth animation. */
    private static final class MorpheToggleSwitch extends View {
        private final float density;
        private final Palette p;
        private boolean checked;
        private float progress;
        private ValueAnimator anim;
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint checkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        MorpheToggleSwitch(Context ctx, float density, Palette p, boolean initial) {
            super(ctx);
            this.density = density;
            this.p = p;
            this.checked = initial;
            this.progress = initial ? 1f : 0f;
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(2f * density);
            checkPaint.setStyle(Paint.Style.STROKE);
            checkPaint.setStrokeWidth(2f * density);
            checkPaint.setStrokeCap(Paint.Cap.ROUND);
            checkPaint.setStrokeJoin(Paint.Join.ROUND);
        }

        boolean isChecked() {
            return checked;
        }

        void setChecked(boolean next, boolean animate) {
            if (this.checked == next && (!animate || anim == null)) return;
            this.checked = next;
            if (anim != null) anim.cancel();
            float target = next ? 1f : 0f;
            if (!animate) {
                progress = target;
                invalidate();
                return;
            }
            anim = ValueAnimator.ofFloat(progress, target);
            anim.setDuration(180);
            anim.setInterpolator(new DecelerateInterpolator());
            anim.addUpdateListener(a -> {
                progress = (Float) a.getAnimatedValue();
                invalidate();
            });
            anim.start();
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth();
            float h = getHeight();
            float r = h / 2f;

            int trackColor = blend(p.switchOffTrack, p.accent, progress);
            trackPaint.setColor(trackColor);
            c.drawRoundRect(0, 0, w, h, r, r, trackPaint);

            if (progress < 0.99f) {
                strokePaint.setColor(p.switchOffOutline);
                strokePaint.setAlpha(Math.round(255 * (1f - progress)));
                float inset = density;
                c.drawRoundRect(inset, inset, w - inset, h - inset, r - inset, r - inset, strokePaint);
            }

            float thumbRadius = lerp(8f * density, 12f * density, progress);
            float startCx = 16f * density;
            float endCx = w - 16f * density;
            float cx = lerp(startCx, endCx, progress);
            float cy = h / 2f;

            thumbPaint.setColor(blend(p.switchOffThumb, p.onAccent, progress));
            c.drawCircle(cx, cy, thumbRadius, thumbPaint);

            if (progress > 0.35f) {
                float alpha = Math.min(1f, (progress - 0.35f) / 0.65f);
                checkPaint.setColor(p.accent);
                checkPaint.setAlpha(Math.round(255 * alpha));
                Path ck = new Path();
                ck.moveTo(cx - 4.2f * density, cy + 0.2f * density);
                ck.lineTo(cx - 1.2f * density, cy + 3.2f * density);
                ck.lineTo(cx + 4.5f * density, cy - 2.8f * density);
                c.drawPath(ck, checkPaint);
            }
        }

        private static float lerp(float a, float b, float t) {
            return a + (b - a) * t;
        }

        private static int blend(int c1, int c2, float t) {
            float inv = 1f - t;
            int a = Math.round(Color.alpha(c1) * inv + Color.alpha(c2) * t);
            int r = Math.round(Color.red(c1) * inv + Color.red(c2) * t);
            int g = Math.round(Color.green(c1) * inv + Color.green(c2) * t);
            int b = Math.round(Color.blue(c1) * inv + Color.blue(c2) * t);
            return Color.argb(a, r, g, b);
        }
    }

    /** Color palette matching Brave Android's Material 3 light, dark, and AMOLED themes. */
    private static final class Palette {
        final boolean isDark;
        final int background;
        final int cardBg;
        final int textPrimary;
        final int textSecondary;
        final int sectionHeader;
        final int accent;
        final int onAccent;
        final int ripple;
        final int rippleOnAccent;
        final int bannerBg;
        final int accentSoftBorder;
        final int badgeBg;
        final int switchOffTrack;
        final int switchOffOutline;
        final int switchOffThumb;

        private Palette(
                boolean isDark, int background, int cardBg, int textPrimary, int textSecondary,
                int sectionHeader, int accent, int onAccent, int ripple, int rippleOnAccent,
                int bannerBg, int accentSoftBorder, int badgeBg, int switchOffTrack,
                int switchOffOutline, int switchOffThumb) {
            this.isDark = isDark;
            this.background = background;
            this.cardBg = cardBg;
            this.textPrimary = textPrimary;
            this.textSecondary = textSecondary;
            this.sectionHeader = sectionHeader;
            this.accent = accent;
            this.onAccent = onAccent;
            this.ripple = ripple;
            this.rippleOnAccent = rippleOnAccent;
            this.bannerBg = bannerBg;
            this.accentSoftBorder = accentSoftBorder;
            this.badgeBg = badgeBg;
            this.switchOffTrack = switchOffTrack;
            this.switchOffOutline = switchOffOutline;
            this.switchOffThumb = switchOffThumb;
        }

        static Palette from(Activity activity) {
            Palette base = defaults(activity);
            if (activity == null) return base;
            try {
                View content = activity.findViewById(android.R.id.content);
                if (!(content instanceof ViewGroup)) return base;
                View list = findSettingsListView(activity, (ViewGroup) content);
                if (!(list instanceof ViewGroup)) return base;

                int bg = base.background;
                int cardBg = base.cardBg;
                int textPrimary = base.textPrimary;
                int textSecondary = base.textSecondary;
                int sectionHeader = base.sectionHeader;
                int accent = base.accent;

                for (View cur = list; cur != null; ) {
                    int c = surface(cur.getBackground());
                    if (Color.alpha(c) == 255) {
                        boolean cDark = Color.luminance(c) < 0.5f;
                        if (cDark == base.isDark) {
                            bg = c;
                            break;
                        }
                    }
                    cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
                }

                ViewGroup vg = (ViewGroup) list;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View row = vg.getChildAt(i);
                    if (row.getVisibility() != View.VISIBLE || !row.isEnabled()) continue;
                    View title = row.findViewById(android.R.id.title);
                    View icon = row.findViewById(android.R.id.icon);
                    if (!(title instanceof TextView)) continue;
                    textPrimary = ((TextView) title).getCurrentTextColor();
                    if (icon != null && icon.getVisibility() == View.VISIBLE) {
                        View summary = row.findViewById(android.R.id.summary);
                        if (summary instanceof TextView) {
                            textSecondary = ((TextView) summary).getCurrentTextColor();
                        }
                        if (icon instanceof android.widget.ImageView) {
                            ColorStateList tint = ((android.widget.ImageView) icon).getImageTintList();
                            if (tint != null) {
                                accent = tint.getDefaultColor();
                            }
                        }
                        int rc = surface(row.getBackground());
                        if (Color.alpha(rc) == 255 && rc != bg) {
                            boolean rcDark = Color.luminance(rc) < 0.5f;
                            if (rcDark == base.isDark) {
                                cardBg = rc;
                            }
                        }
                        break;
                    }
                }
                return new Palette(
                        base.isDark, bg, cardBg, textPrimary, textSecondary, sectionHeader,
                        accent, base.onAccent, base.ripple, base.rippleOnAccent,
                        base.bannerBg, base.accentSoftBorder, base.badgeBg,
                        base.switchOffTrack, base.switchOffOutline, base.switchOffThumb);
            } catch (Throwable ignored) {
                return base;
            }
        }

        private static int surface(android.graphics.drawable.Drawable d) {
            if (d == null) return 0;
            if (d instanceof android.graphics.drawable.ColorDrawable) {
                return ((android.graphics.drawable.ColorDrawable) d).getColor();
            }
            if (d instanceof GradientDrawable) {
                ColorStateList csl = ((GradientDrawable) d).getColor();
                return csl != null ? csl.getDefaultColor() : 0;
            }
            if (d instanceof android.graphics.drawable.LayerDrawable) {
                android.graphics.drawable.LayerDrawable ld = (android.graphics.drawable.LayerDrawable) d;
                for (int i = ld.getNumberOfLayers() - 1; i >= 0; i--) {
                    int c = surface(ld.getDrawable(i));
                    if (Color.alpha(c) == 255) return c;
                }
            }
            return 0;
        }

        static Palette defaults(Context ctx) {
            int night = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            boolean dark = night == Configuration.UI_MODE_NIGHT_YES;
            boolean amoled = dark && MorphePrefs.isPatchInstalled(ctx, MorphePrefs.PATCH_AMOLED_THEME);

            if (amoled) {
                return new Palette(
                        true,
                        0xFF000000, // pure AMOLED black
                        0xFF141518, // subtle elevated card
                        0xFFECEEF1,
                        0xFF9EA4B0,
                        0xFF9AA0AC,
                        0xFFA8C7FA,
                        0xFF062E6F,
                        0x26FFFFFF,
                        0x33000000,
                        0xFF121A29,
                        0xFF28416E,
                        0xFF1B273B,
                        0xFF23252B,
                        0xFF7D828D,
                        0xFF9AA0A6);
            }
            if (dark) {
                return new Palette(
                        true,
                        0xFF131417,
                        0xFF1E2025,
                        0xFFE4E6EB,
                        0xFFA0A5B0,
                        0xFFA2A8B4,
                        0xFFA8C7FA,
                        0xFF062E6F,
                        0x22FFFFFF,
                        0x33000000,
                        0xFF1A2333,
                        0xFF2C4570,
                        0xFF212E45,
                        0xFF2B2E36,
                        0xFF838894,
                        0xFFA0A5B0);
            }
            // Light mode — matches user's Brave Settings screenshot (#EEF1F6 bg, #FFFFFF cards, #0B57D0 blue)
            return new Palette(
                    false,
                    0xFFEEF1F6,
                    0xFFFFFFFF,
                    0xFF1A1C1E,
                    0xFF494D56,
                    0xFF44474E,
                    0xFF0B57D0,
                    0xFFFFFFFF,
                    0x14000000,
                    0x33FFFFFF,
                    0xFFE5EEFF,
                    0xFFB4CCFA,
                    0xFFE8F0FE,
                    0xFFE3E6EC,
                    0xFF74777F,
                    0xFF74777F);
        }
    }
}
