package dev.arch.gboardairewrite;

import android.app.Activity;
import android.app.Application;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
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
 * Runtime Activity bridge that injects Material You One-Tap AI Rewrite controls directly into:
 * <ul>
 *   <li>{@code GboardPatchesSettingsActivity} (GboardWu Patches home screen)</li>
 *   <li>{@code RamblerEnhancementsActivity} (Rambler Enhancements home &amp; AI Write screens)</li>
 * </ul>
 * with zero manifest provider conflicts or patch-ordering assumptions.
 */
public final class AiRewriteHostBridge {
    private static final String TAG = "GboardAiRewrite";
    private static final String GBOARD_PATCHES_ACTIVITY_CLASS =
            "dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity";
    private static final String RAMBLER_ACTIVITY_CLASS =
            "dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity";
    private static final String RAMBLER_TOP_SECTION_TAG = "rambler_enh_patches_top_section";
    private static final String PATCHES_SECTION_TAG = "ai_rewrite_patches_section";
    private static final String RAMBLER_SECTION_TAG = "ai_rewrite_rambler_section";

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final Map<LinearLayout, HostAttachment> ATTACHMENTS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private AiRewriteHostBridge() {
    }

    public static void install(Object appObj) {
        if (!(appObj instanceof Application application)) {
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
        } catch (Throwable err) {
            INSTALLED.set(false);
            Log.w(TAG, "Failed installing AiRewriteHostBridge", err);
        }
    }

    private static void maybeAttach(Activity activity) {
        if (activity == null) {
            return;
        }
        String name = activity.getClass().getName();
        if (GBOARD_PATCHES_ACTIVITY_CLASS.equals(name)) {
            attachContainerObserver(activity, "panelContainer", true);
        } else if (RAMBLER_ACTIVITY_CLASS.equals(name)) {
            attachContainerObserver(activity, "contentContainer", false);
        }
    }

    private static void maybeDetach(Activity activity) {
        if (activity == null) {
            return;
        }
        String name = activity.getClass().getName();
        if (GBOARD_PATCHES_ACTIVITY_CLASS.equals(name)) {
            LinearLayout c = readLinearLayoutField(activity, "panelContainer");
            if (c != null) {
                ATTACHMENTS.remove(c);
            }
        } else if (RAMBLER_ACTIVITY_CLASS.equals(name)) {
            LinearLayout c = readLinearLayoutField(activity, "contentContainer");
            if (c != null) {
                ATTACHMENTS.remove(c);
            }
        }
    }

    private static void attachContainerObserver(
            Activity activity, String fieldName, boolean isPatchesHost) {
        try {
            LinearLayout container = readLinearLayoutField(activity, fieldName);
            if (container == null) {
                return;
            }
            HostAttachment existing = ATTACHMENTS.get(container);
            if (existing == null) {
                HostAttachment attachment = new HostAttachment(activity, container, isPatchesHost);
                ATTACHMENTS.put(container, attachment);
                container.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                    @Override
                    public void onChildViewAdded(View parent, View child) {
                        if (isOwnView(child)) {
                            return;
                        }
                        attachment.scheduleSync();
                    }

                    @Override
                    public void onChildViewRemoved(View parent, View child) {
                        if (isOwnView(child)) {
                            return;
                        }
                        attachment.scheduleSync();
                    }
                });
                existing = attachment;
            }
            existing.syncNow();
            existing.scheduleSync();
        } catch (Throwable err) {
            Log.w(TAG, "attachContainerObserver failed", err);
        }
    }

    private static boolean isOwnView(View child) {
        if (child == null) {
            return false;
        }
        Object tag = child.getTag();
        return PATCHES_SECTION_TAG.equals(tag) || RAMBLER_SECTION_TAG.equals(tag);
    }

    private static void syncPatchesHost(Activity activity, LinearLayout panelContainer) {
        if (activity == null || panelContainer == null || activity.isFinishing()) {
            return;
        }
        try {
            View existing = findChildByTag(panelContainer, PATCHES_SECTION_TAG);
            boolean rootVisible = isPatchesRootScreenShowing(activity);
            int foreignCount = 0;
            for (int i = 0; i < panelContainer.getChildCount(); i++) {
                View c = panelContainer.getChildAt(i);
                if (c != null && !PATCHES_SECTION_TAG.equals(c.getTag())) {
                    foreignCount++;
                }
            }
            if (!rootVisible || foreignCount <= 0) {
                if (existing != null) {
                    panelContainer.removeView(existing);
                }
                return;
            }

            int desiredIdx = 0;
            if (panelContainer.getChildCount() > 0
                    && RAMBLER_TOP_SECTION_TAG.equals(panelContainer.getChildAt(0).getTag())) {
                desiredIdx = 1;
            }

            AiRewriteTheme.Palette pal = resolvePatchesHostPalette(activity);
            if (existing != null && panelContainer.indexOfChild(existing) == desiredIdx) {
                refreshCardDynamicText(activity, existing, pal);
                return;
            }
            if (existing != null) {
                panelContainer.removeView(existing);
                if (panelContainer.getChildCount() > 0
                        && RAMBLER_TOP_SECTION_TAG.equals(panelContainer.getChildAt(0).getTag())) {
                    desiredIdx = 1;
                } else {
                    desiredIdx = 0;
                }
            }
            View section = buildHostSectionView(
                    activity, pal, PATCHES_SECTION_TAG, "One-Tap AI Rewrite (custom patch)");
            desiredIdx = Math.min(desiredIdx, panelContainer.getChildCount());
            panelContainer.addView(section, desiredIdx);
        } catch (Throwable err) {
            Log.w(TAG, "syncPatchesHost failed", err);
        }
    }

    private static void syncRamblerHost(Activity activity, LinearLayout contentContainer) {
        if (activity == null || contentContainer == null || activity.isFinishing()) {
            return;
        }
        try {
            Object activeSectionObj = readFieldValue(activity, "activeSection");
            String activeSection = activeSectionObj instanceof String s ? s : null;
            boolean eligibleScreen = activeSection == null || "writing_tools".equals(activeSection);

            View existing = findChildByTag(contentContainer, RAMBLER_SECTION_TAG);
            if (!eligibleScreen || contentContainer.getChildCount() == 0) {
                if (existing != null) {
                    contentContainer.removeView(existing);
                }
                return;
            }

            AiRewriteTheme.Palette pal = AiRewriteTheme.palette(activity);
            if (existing != null) {
                refreshCardDynamicText(activity, existing, pal);
                return;
            }
            int insertIdx = activeSection == null ? Math.min(2, contentContainer.getChildCount()) : 0;
            View section = buildHostSectionView(
                    activity, pal, RAMBLER_SECTION_TAG, "One-Tap AI Rewrite Button");
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) section.getLayoutParams();
            lp.topMargin = AiRewriteTheme.dp(activity, 8);
            lp.bottomMargin = AiRewriteTheme.dp(activity, 10);
            contentContainer.addView(section, insertIdx, lp);
        } catch (Throwable err) {
            Log.w(TAG, "syncRamblerHost failed", err);
        }
    }

    private static View buildHostSectionView(
            Activity activity,
            AiRewriteTheme.Palette pal,
            String sectionTag,
            String sectionHeaderText) {
        int dp8 = AiRewriteTheme.dp(activity, 8);
        int dp16 = AiRewriteTheme.dp(activity, 16);
        int dp18 = AiRewriteTheme.dp(activity, 18);
        int dp22 = AiRewriteTheme.dp(activity, 22);
        int dp24 = AiRewriteTheme.dp(activity, 24);
        int dp40 = AiRewriteTheme.dp(activity, 40);

        LinearLayout container = new LinearLayout(activity);
        container.setTag(sectionTag);
        container.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        containerParams.topMargin = dp18;
        container.setLayoutParams(containerParams);

        TextView sectionTitle = new TextView(activity);
        sectionTitle.setText(sectionHeaderText);
        sectionTitle.setTextColor(pal.accent);
        sectionTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        sectionTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.leftMargin = dp16;
        titleParams.rightMargin = dp16;
        titleParams.bottomMargin = dp8;
        container.addView(sectionTitle, titleParams);

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setMinimumHeight(AiRewriteTheme.dp(activity, 72));
        card.setPadding(dp16, dp16, dp16, dp16);
        card.setClickable(true);
        card.setFocusable(true);
        card.setBackground(AiRewriteTheme.pillBackground(
                activity, pal.surface, Color.TRANSPARENT, pal.pressed, 24));

        FrameLayout iconBadge = new FrameLayout(activity);
        GradientDrawable badgeCircle = new GradientDrawable();
        badgeCircle.setShape(GradientDrawable.OVAL);
        badgeCircle.setColor(pal.accentContainer);
        iconBadge.setBackground(badgeCircle);
        iconBadge.addView(
                new AiRewriteTheme.VectorIconView(
                        activity, AiRewriteTheme.IconType.SPARKLES, pal.onAccentContainer),
                new FrameLayout.LayoutParams(dp22, dp22, Gravity.CENTER));
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(dp40, dp40);
        badgeParams.rightMargin = dp16;
        card.addView(iconBadge, badgeParams);

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = new TextView(activity);
        titleView.setText("One-Tap AI Rewrite");
        titleView.setTextColor(pal.primary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textCol.addView(titleView);

        TextView summaryView = new TextView(activity);
        summaryView.setTag("ai_rewrite_host_summary");
        summaryView.setText(buildLiveSummary(activity));
        summaryView.setTextColor(pal.secondary);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        LinearLayout.LayoutParams sumLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sumLp.topMargin = AiRewriteTheme.dp(activity, 2);
        textCol.addView(summaryView, sumLp);

        LinearLayout.LayoutParams textColLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textColLp.rightMargin = AiRewriteTheme.dp(activity, 12);
        card.addView(textCol, textColLp);

        View verticalDivider = new View(activity);
        verticalDivider.setBackgroundColor(pal.stroke);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                AiRewriteTheme.dp(activity, 1), AiRewriteTheme.dp(activity, 28));
        divLp.rightMargin = AiRewriteTheme.dp(activity, 12);
        card.addView(verticalDivider, divLp);

        AiRewriteTheme.PillSwitch toggle = new AiRewriteTheme.PillSwitch(
                activity, pal, PromptConfigStore.isButtonEnabled(activity));
        toggle.setTag("ai_rewrite_host_switch");
        toggle.setClickable(true);
        toggle.setFocusable(true);
        toggle.setOnClickListener(v -> {
            boolean next = !toggle.isChecked();
            toggle.setChecked(next);
            PromptConfigStore.setButtonEnabled(activity, next);
            OneTapRewriteButtonController.refreshVisibility();
            summaryView.setText(buildLiveSummary(activity));
        });
        card.addView(toggle);

        card.setOnClickListener(v -> AiRewriteSettingsActivity.launchFrom(activity));

        container.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return container;
    }

    private static void refreshCardDynamicText(
            Activity activity, View sectionView, AiRewriteTheme.Palette pal) {
        TextView summary = sectionView.findViewWithTag("ai_rewrite_host_summary");
        if (summary != null) {
            summary.setText(buildLiveSummary(activity));
        }
        View sw = sectionView.findViewWithTag("ai_rewrite_host_switch");
        if (sw instanceof AiRewriteTheme.PillSwitch pill) {
            pill.updatePalette(pal);
            pill.setChecked(PromptConfigStore.isButtonEnabled(activity));
        }
    }

    private static String buildLiveSummary(Activity activity) {
        boolean enabled = PromptConfigStore.isButtonEnabled(activity);
        if (!enabled) {
            return "Button hidden • Toggle ON or tap to customize";
        }
        PromptConfigStore.ActivePrompt active = PromptConfigStore.resolveActivePrompt(activity);
        String style = PromptConfigStore.rewriteStyleLabel(
                PromptConfigStore.readRewriteStyle(activity));
        String send = PromptConfigStore.readAutoSendMode(activity);
        String sendText = PromptConfigStore.AUTO_SEND_OFF.equals(send)
                ? "Auto-Send Off"
                : PromptConfigStore.AUTO_SEND_SMART.equals(send)
                        ? "Smart Send"
                        : PromptConfigStore.AUTO_SEND_ENTER.equals(send)
                                ? "Hit Enter"
                                : "IME Send";
        return active.label + " • " + style + " • " + sendText;
    }

    private static AiRewriteTheme.Palette resolvePatchesHostPalette(Activity activity) {
        AiRewriteTheme.Palette fallback = AiRewriteTheme.palette(activity);
        Object hostPalette = readFieldValue(activity, "palette");
        if (hostPalette == null) {
            return fallback;
        }
        int surface = readIntField(hostPalette, "surface", fallback.surface);
        int accent = readIntField(hostPalette, "accent", fallback.accent);
        int accentContainer = readIntField(hostPalette, "accentContainer", fallback.accentContainer);
        int onAccentContainer = readIntField(
                hostPalette, "onAccentContainer", fallback.onAccentContainer);
        int textPrimary = readIntField(hostPalette, "textPrimary", fallback.primary);
        int textSecondary = readIntField(hostPalette, "textSecondary", fallback.secondary);
        if (Color.alpha(accentContainer) == 0) {
            accentContainer = fallback.accentContainer;
        }
        if (Color.alpha(onAccentContainer) == 0) {
            onAccentContainer = accent;
        }
        return new AiRewriteTheme.Palette(
                fallback.background,
                textPrimary,
                textSecondary,
                fallback.surfaceAlt,
                surface,
                fallback.stroke,
                accentContainer,
                accent,
                fallback.pressed,
                onAccentContainer,
                fallback.isDark);
    }

    private static boolean isPatchesRootScreenShowing(Activity activity) {
        Boolean searching = invokeBooleanNoArg(activity, "isSearching");
        if (Boolean.TRUE.equals(searching)) {
            return false;
        }
        Boolean root = invokeBooleanNoArg(activity, "isShowingRootScreen");
        if (root != null) {
            return root;
        }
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
                return false;
            }
        }
        return false;
    }

    private static View findChildByTag(LinearLayout container, String tag) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child != null && tag.equals(child.getTag())) {
                return child;
            }
        }
        return null;
    }

    private static LinearLayout readLinearLayoutField(Activity activity, String fieldName) {
        Object val = readFieldValue(activity, fieldName);
        return val instanceof LinearLayout layout ? layout : null;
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
                // Walk superclass chain.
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
                // Walk superclass chain.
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
                // Walk superclass chain.
            }
        }
        return null;
    }

    private static final class HostAttachment {
        private final WeakReference<Activity> activityRef;
        private final WeakReference<LinearLayout> containerRef;
        private final boolean isPatchesHost;
        private final Runnable syncRunnable;
        private boolean syncPending;

        HostAttachment(Activity activity, LinearLayout container, boolean isPatchesHost) {
            this.activityRef = new WeakReference<>(activity);
            this.containerRef = new WeakReference<>(container);
            this.isPatchesHost = isPatchesHost;
            this.syncRunnable = () -> {
                syncPending = false;
                syncNow();
            };
        }

        void syncNow() {
            Activity activity = activityRef.get();
            LinearLayout container = containerRef.get();
            if (activity == null || container == null) {
                return;
            }
            if (isPatchesHost) {
                syncPatchesHost(activity, container);
            } else {
                syncRamblerHost(activity, container);
            }
        }

        void scheduleSync() {
            LinearLayout container = containerRef.get();
            if (container == null || syncPending) {
                return;
            }
            syncPending = true;
            container.post(syncRunnable);
        }
    }
}
