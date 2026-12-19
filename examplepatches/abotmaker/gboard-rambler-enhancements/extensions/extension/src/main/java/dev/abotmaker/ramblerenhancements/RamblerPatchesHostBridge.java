package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Patch-order-independent runtime bridge that injects a dedicated top section
 * ("Rambler Enhancements (abotmaker patches)") into GboardWu's {@code Patches} settings screen
 * ({@code GboardPatchesSettingsActivity}) whenever that screen is showing its root home page.
 *
 * <p>Installed once during Gboard's {@link Application#onCreate()} via
 * {@link Application.ActivityLifecycleCallbacks}, so it works identically whether GboardWu is
 * patched before or after Rambler Enhancements, requires zero manifest provider authorities
 * (immune to Package Rename), and is a complete no-op when GboardWu is absent.</p>
 */
public final class RamblerPatchesHostBridge {
    private static final String TAG = "RamblerEnhancements";
    static final String GBOARD_PATCHES_ACTIVITY_CLASS =
            "dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity";
    static final String TOP_SECTION_TAG = "rambler_enh_patches_top_section";
    static final String TOP_CARD_TAG = "rambler_enh_patches_top_card";
    static final String SECTION_TITLE = "Rambler Enhancements (abotmaker patches)";
    static final String CARD_TITLE = "Rambler Enhancements";
    static final String CARD_SUMMARY =
            "Waveforms, instructions, dictation behavior, voice actions, dictionary, stats, history & backup";

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final Map<LinearLayout, HostAttachment> ATTACHMENTS =
            Collections.synchronizedMap(new WeakHashMap<LinearLayout, HostAttachment>());

    private RamblerPatchesHostBridge() {
    }

    static void clearForTesting() {
        INSTALLED.set(false);
        ATTACHMENTS.clear();
    }

    /**
     * Called from Gboard's {@code Application.onCreate()} after {@code super.onCreate()}.
     */
    public static void install(Application application) {
        if (application == null) {
            return;
        }
        if (!INSTALLED.compareAndSet(false, true)) {
            return;
        }
        try {
            application.registerActivityLifecycleCallbacks(
                    new Application.ActivityLifecycleCallbacks() {
                        @Override
                        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                            // panelContainer is created after super.onCreate(); attach on start/resume.
                        }

                        @Override
                        public void onActivityStarted(Activity activity) {
                            maybeAttach(activity);
                        }

                        @Override
                        public void onActivityResumed(Activity activity) {
                            maybeAttach(activity);
                        }

                        @Override
                        public void onActivityPaused(Activity activity) {
                        }

                        @Override
                        public void onActivityStopped(Activity activity) {
                        }

                        @Override
                        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
                        }

                        @Override
                        public void onActivityDestroyed(Activity activity) {
                            maybeDetach(activity);
                        }
                    });
        } catch (Throwable throwable) {
            INSTALLED.set(false);
            logWarningSafely("Failed to install Patches host bridge", throwable);
        }
    }

    private static void maybeAttach(Activity activity) {
        if (activity == null) {
            return;
        }
        if (!GBOARD_PATCHES_ACTIVITY_CLASS.equals(activity.getClass().getName())) {
            return;
        }
        attachToPatchesActivity(activity);
    }

    private static void maybeDetach(Activity activity) {
        if (activity == null) {
            return;
        }
        if (!GBOARD_PATCHES_ACTIVITY_CLASS.equals(activity.getClass().getName())) {
            return;
        }
        try {
            LinearLayout panel = readPanelContainer(activity);
            if (panel != null) {
                ATTACHMENTS.remove(panel);
            }
        } catch (Throwable ignored) {
            // Safe teardown.
        }
    }

    /**
     * Attaches our hierarchy observer to {@code panelContainer} on a Patches settings host
     * activity and syncs the top section immediately and on every subsequent screen render.
     */
    static boolean attachToPatchesActivity(Activity activity) {
        if (activity == null) {
            return false;
        }
        try {
            LinearLayout panelContainer = readPanelContainer(activity);
            if (panelContainer == null) {
                return false;
            }
            HostAttachment existing = ATTACHMENTS.get(panelContainer);
            if (existing == null) {
                HostAttachment attachment = new HostAttachment(activity, panelContainer);
                ATTACHMENTS.put(panelContainer, attachment);
                panelContainer.setOnHierarchyChangeListener(
                        new ViewGroup.OnHierarchyChangeListener() {
                            @Override
                            public void onChildViewAdded(View parent, View child) {
                                if (child != null && TOP_SECTION_TAG.equals(child.getTag())) {
                                    return;
                                }
                                attachment.scheduleSync();
                            }

                            @Override
                            public void onChildViewRemoved(View parent, View child) {
                                if (child != null && TOP_SECTION_TAG.equals(child.getTag())) {
                                    return;
                                }
                                attachment.scheduleSync();
                            }
                        });
                existing = attachment;
            }
            existing.syncNow();
            existing.scheduleSync();
            return true;
        } catch (Throwable throwable) {
            logWarningSafely("Failed to attach to Patches settings host", throwable);
            return false;
        }
    }

    static void syncTopSectionNow(Activity activity, LinearLayout panelContainer) {
        if (activity == null || panelContainer == null || activity.isFinishing()) {
            return;
        }
        try {
            View existingSection = findTopSection(panelContainer);
            boolean rootVisible = isRootScreenShowing(activity);
            int hostChildCount = panelContainer.getChildCount() - (existingSection != null ? 1 : 0);
            if (!rootVisible || hostChildCount <= 0) {
                if (existingSection != null) {
                    panelContainer.removeView(existingSection);
                }
                return;
            }
            if (existingSection != null && panelContainer.indexOfChild(existingSection) == 0) {
                return;
            }
            if (existingSection != null) {
                panelContainer.removeView(existingSection);
            }
            View sectionView = buildTopSectionView(activity);
            panelContainer.addView(sectionView, 0);
        } catch (Throwable throwable) {
            logWarningSafely("Failed to sync Rambler Enhancements top section", throwable);
        }
    }

    private static View findTopSection(LinearLayout panelContainer) {
        for (int i = 0; i < panelContainer.getChildCount(); i++) {
            View child = panelContainer.getChildAt(i);
            if (child != null && TOP_SECTION_TAG.equals(child.getTag())) {
                return child;
            }
        }
        return null;
    }

    private static View buildTopSectionView(Activity activity) {
        HostColors colors = resolveHostColors(activity);
        int dp8 = RamblerUiKit.dp(activity, 8);
        int dp16 = RamblerUiKit.dp(activity, 16);
        int dp18 = RamblerUiKit.dp(activity, 18);
        int dp22 = RamblerUiKit.dp(activity, 22);
        int dp24 = RamblerUiKit.dp(activity, 24);
        int dp40 = RamblerUiKit.dp(activity, 40);
        int dp72 = RamblerUiKit.dp(activity, 72);

        LinearLayout container = new LinearLayout(activity);
        container.setTag(TOP_SECTION_TAG);
        container.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        containerParams.topMargin = dp18;
        container.setLayoutParams(containerParams);

        TextView sectionTitle = new TextView(activity);
        sectionTitle.setText(RamblerText.get(activity, R.string.rambler_enhancements_entry_title));
        sectionTitle.setTextColor(colors.accent);
        sectionTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        sectionTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.leftMargin = dp16;
        titleParams.rightMargin = dp16;
        titleParams.bottomMargin = dp8;
        container.addView(sectionTitle, titleParams);

        LinearLayout card = new LinearLayout(activity);
        card.setTag(TOP_CARD_TAG);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setMinimumHeight(dp72);
        card.setPadding(dp16, dp16, dp16, dp16);
        card.setClickable(true);
        card.setFocusable(true);

        GradientDrawable cardShape = new GradientDrawable();
        cardShape.setShape(GradientDrawable.RECTANGLE);
        cardShape.setCornerRadius(dp24);
        cardShape.setColor(colors.surface);
        int rippleColor = RamblerWaveformDialogs.withAlpha(colors.accent, 28);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(rippleColor), cardShape, null));

        // 40dp circular tonal icon matching GboardWu's root feature rows.
        FrameLayout iconBadge = new FrameLayout(activity);
        GradientDrawable badgeCircle = new GradientDrawable();
        badgeCircle.setShape(GradientDrawable.OVAL);
        badgeCircle.setColor(colors.accentContainer);
        iconBadge.setBackground(badgeCircle);
        iconBadge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        RamblerUiKit.VectorIconView iconView = new RamblerUiKit.VectorIconView(
                activity, RamblerUiKit.IconType.WAVEFORM, colors.onAccentContainer);
        iconBadge.addView(iconView, new FrameLayout.LayoutParams(dp22, dp22, Gravity.CENTER));
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(dp40, dp40);
        badgeParams.gravity = Gravity.CENTER_VERTICAL;
        badgeParams.rightMargin = dp16;
        card.addView(iconBadge, badgeParams);

        LinearLayout textColumn = new LinearLayout(activity);
        textColumn.setOrientation(LinearLayout.VERTICAL);
        textColumn.setPadding(0, 0, dp16, 0);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textParams.gravity = Gravity.CENTER_VERTICAL;

        TextView titleView = new TextView(activity);
        titleView.setText(RamblerText.get(activity, R.string.rambler_host_card_title));
        titleView.setTextColor(colors.textPrimary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textColumn.addView(titleView);

        TextView summaryView = new TextView(activity);
        summaryView.setText(RamblerText.get(activity, R.string.rambler_host_card_summary));
        summaryView.setTextColor(colors.textSecondary);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        summaryParams.topMargin = RamblerUiKit.dp(activity, 2);
        textColumn.addView(summaryView, summaryParams);

        card.addView(textColumn, textParams);

        RamblerUiKit.VectorIconView chevron = new RamblerUiKit.VectorIconView(
                activity, RamblerUiKit.IconType.CHEVRON, colors.textSecondary);
        LinearLayout.LayoutParams chevParams = new LinearLayout.LayoutParams(
                RamblerUiKit.dp(activity, 18), RamblerUiKit.dp(activity, 18));
        chevParams.gravity = Gravity.CENTER_VERTICAL;
        card.addView(chevron, chevParams);

        card.setOnClickListener(v -> launchRamblerHub(activity));

        container.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return container;
    }

    private static void launchRamblerHub(Activity activity) {
        try {
            Intent source = new Intent(RamblerPreferenceLauncher.ACTION_OPEN_SETTINGS);
            Intent explicit = RamblerPreferenceLauncher.buildExplicitIntent(activity, source);
            activity.startActivity(explicit);
        } catch (Throwable throwable) {
            logWarningSafely("Failed to open Rambler Enhancements from Patches host", throwable);
        }
    }

    private static LinearLayout readPanelContainer(Activity activity) {
        Object value = readFieldValue(activity, "panelContainer");
        return value instanceof LinearLayout layout ? layout : null;
    }

    private static boolean isRootScreenShowing(Activity activity) {
        Boolean searching = invokeBooleanNoArg(activity, "isSearching");
        if (Boolean.TRUE.equals(searching)) {
            return false;
        }
        Boolean root = invokeBooleanNoArg(activity, "isShowingRootScreen");
        if (root != null) {
            return root.booleanValue();
        }
        // Fallback if GboardWu renames helper methods: check orchestrator current feature.
        Object orchestrator = readFieldValue(activity, "settingsOrchestrator");
        if (orchestrator != null) {
            try {
                Method snapshot = orchestrator.getClass().getDeclaredMethod("snapshot");
                snapshot.setAccessible(true);
                Object state = snapshot.invoke(orchestrator);
                if (state != null) {
                    Method getCurrent = state.getClass().getMethod("getCurrent");
                    return getCurrent.invoke(state) == null;
                }
            } catch (Throwable ignored) {
                // Fall through conservatively.
            }
        }
        return false;
    }

    private static HostColors resolveHostColors(Activity activity) {
        RamblerWaveformDialogs.Palette fallback = RamblerWaveformDialogs.palette(activity);
        Object hostPalette = readFieldValue(activity, "palette");
        int surface = readIntField(hostPalette, "surface", fallback.surface);
        int accent = readIntField(hostPalette, "accent", fallback.accent);
        int accentContainer = readIntField(hostPalette, "accentContainer", fallback.selected);
        int onAccentContainer = readIntField(hostPalette, "onAccentContainer", accent);
        int textPrimary = readIntField(hostPalette, "textPrimary", fallback.primary);
        int textSecondary = readIntField(hostPalette, "textSecondary", fallback.secondary);
        if (Color.alpha(accentContainer) == 0) {
            accentContainer = fallback.selected;
        }
        if (Color.alpha(onAccentContainer) == 0) {
            onAccentContainer = accent;
        }
        return new HostColors(
                surface, accent, accentContainer, onAccentContainer, textPrimary, textSecondary);
    }

    private static Object readFieldValue(Object target, String fieldName) {
        if (target == null || fieldName == null) {
            return null;
        }
        for (Class<?> cls = target.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (Throwable ignored) {
                // Keep walking superclasses.
            }
        }
        return null;
    }

    private static int readIntField(Object target, String fieldName, int fallback) {
        if (target == null) {
            return fallback;
        }
        for (Class<?> cls = target.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                if (f.getType() == int.class) {
                    f.setAccessible(true);
                    return f.getInt(target);
                }
            } catch (Throwable ignored) {
                // Keep walking superclasses.
            }
        }
        return fallback;
    }

    private static Boolean invokeBooleanNoArg(Object target, String methodName) {
        if (target == null) {
            return null;
        }
        for (Class<?> cls = target.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            try {
                Method m = cls.getDeclaredMethod(methodName);
                if (m.getReturnType() == boolean.class) {
                    m.setAccessible(true);
                    Object result = m.invoke(target);
                    if (result instanceof Boolean b) {
                        return b;
                    }
                }
            } catch (Throwable ignored) {
                // Keep walking superclasses.
            }
        }
        return null;
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try {
            Log.w(TAG, message, throwable);
        } catch (Throwable ignored) {
            // Never throw into host app.
        }
    }

    private static final class HostAttachment {
        private final WeakReference<Activity> activityRef;
        private final WeakReference<LinearLayout> panelRef;
        private final Runnable syncRunnable;
        private boolean syncPending;

        HostAttachment(Activity activity, LinearLayout panel) {
            this.activityRef = new WeakReference<Activity>(activity);
            this.panelRef = new WeakReference<LinearLayout>(panel);
            this.syncRunnable = () -> {
                syncPending = false;
                syncNow();
            };
        }

        void syncNow() {
            Activity activity = activityRef.get();
            LinearLayout panel = panelRef.get();
            if (activity != null && panel != null) {
                syncTopSectionNow(activity, panel);
            }
        }

        void scheduleSync() {
            LinearLayout panel = panelRef.get();
            if (panel == null || syncPending) {
                return;
            }
            syncPending = true;
            panel.post(syncRunnable);
        }
    }

    private static final class HostColors {
        final int surface;
        final int accent;
        final int accentContainer;
        final int onAccentContainer;
        final int textPrimary;
        final int textSecondary;

        HostColors(
                int surface,
                int accent,
                int accentContainer,
                int onAccentContainer,
                int textPrimary,
                int textSecondary) {
            this.surface = surface;
            this.accent = accent;
            this.accentContainer = accentContainer;
            this.onAccentContainer = onAccentContainer;
            this.textPrimary = textPrimary;
            this.textSecondary = textSecondary;
        }
    }
}
