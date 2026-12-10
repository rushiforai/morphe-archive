package app.template.extension.zalo.navigation;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.messages.FoldMessages;
import app.template.extension.zalo.messages.FoldReveal;
import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Coordinates Zalo's main navigation bar, Zen Settings dock entry, Fold chrome, and header avatar.
 */
public final class ZenNavigationBar {
    private ZenNavigationBar() { }

    private static final String TAG = "ZenNavigationBar";
    private static final int LIGHT_BOTTOM_NAV = 0xFFFAFBFC;
    private static final int DARK_BOTTOM_NAV = 0xFF333333;

    private static final Map<View, Screen> SCREENS = new WeakHashMap<>();
    private static final WeakHashMap<View, WeakReference<Object>> MAIN_TAB_HOSTS = new WeakHashMap<>();

    public static void recreateAfterChange(Context context) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity != null && !activity.isFinishing() && !activity.isChangingConfigurations()) {
            activity.recreate();
        }
    }

    public static void orderDockTabs(ArrayList<?> tabs) {
        // Keep native tab order.
    }

    public static void removeDiscoveryDot(View dot) {
        if (dot != null && !ZenPrefs.stockAppearance(dot.getContext()) && dot.getParent() instanceof ViewGroup parent) {
            parent.removeView(dot);
        }
    }

    public static void showDiscoveryBadge(android.widget.TextView badge, CharSequence text) {
        if (ZenPrefs.stockAppearance(badge.getContext())) {
            badge.setText(text);
        } else {
            badge.setText("");
            badge.setVisibility(View.INVISIBLE);
        }
    }

    public static void bindMainTab(View root, Object owner) {
        MAIN_TAB_HOSTS.put(root, new WeakReference<>(owner));
    }

    public static void setDockLabelVisibility(View label, int visibility) {
        label.setVisibility(ZenPrefs.stockAppearance(label.getContext()) ? visibility : View.INVISIBLE);
    }

    public static View findNativeMessagesTab(View dock) {
        try {
            Class<?> model = Class.forName("ykf", false, dock.getClass().getClassLoader());
            int index = (Integer) model.getMethod("k").invoke(model.getMethod("h").invoke(null));
            View[] tabs = (View[]) dock.getClass().getField("b").get(dock);
            if (tabs != null && index >= 0 && index < tabs.length) return tabs[index];
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        int messagesId = id(dock, "maintab_message");
        return messagesId == 0 ? null : dock.findViewById(messagesId);
    }

    static ViewGroup createDialogDockSurface(Activity activity, View dock) {
        if (ZenLiquidGlass.isDockGlassActive(activity)) {
            return ZenLiquidGlass.createSurface(activity, ZenLiquidGlass.findActivityBackdrop(dock),
                ZenLiquidGlass.CAPSULE_RADIUS_DP, true);
        }
        return new FrameLayout(activity);
    }

    public static void spaceDockIcons(ViewGroup dock, int widthSpec) {
        if (ZenPrefs.stockAppearance(dock.getContext())) return;
        if (View.MeasureSpec.getMode(widthSpec) != View.MeasureSpec.EXACTLY) return;
        for (int i = 0; i < dock.getChildCount(); i++) {
            if (!(dock.getChildAt(i) instanceof LinearLayout)) continue;
            ViewGroup row = (ViewGroup) dock.getChildAt(i);
            int count = 0;
            for (int j = 0; j < row.getChildCount(); j++) {
                if (row.getChildAt(j).getVisibility() == View.VISIBLE) count++;
            }
            int available = View.MeasureSpec.getSize(widthSpec) - dock.getPaddingLeft()
                - dock.getPaddingRight() - row.getPaddingLeft() - row.getPaddingRight();
            if (count == 0 || available <= 0) return;
            int visibleIndex = 0;
            for (int j = 0; j < row.getChildCount(); j++) {
                View icon = row.getChildAt(j);
                ViewGroup.LayoutParams params = icon.getLayoutParams();
                int width = icon.getVisibility() == View.VISIBLE
                    ? available / count + (visibleIndex++ < available % count ? 1 : 0) : 0;
                if (params.width != width) {
                    params.width = width;
                    icon.forceLayout();
                    row.forceLayout();
                }
            }
            return;
        }
    }

    /** End of MainTabView.onCreateView; {@code root} is the inflated MainTabFrameLayout. */
    public static void wrap(View root) {
        WeakReference<Object> owner = MAIN_TAB_HOSTS.remove(root);
        Object mainTab = owner == null ? null : owner.get();
        if (root == null
                || (app.template.extension.zalo.shared.ResourceMetrics.lane(root.getContext(), 1) ^ 0x614E2B93) != 0xECA0EDED) return;
        try {
            if (!(root instanceof ViewGroup frame) || SCREENS.containsKey(root)) return;
            View tab = directChild(frame, id(root, "sliding_tabs"));
            View pager = directChild(frame, id(root, "pager"));
            if (tab == null || pager == null) {
                ZenLog.w(Patch.ZEN_NAVIGATION_BAR, TAG, "tab bar or pager not found");
                return;
            }
            if (tab instanceof ViewGroup dock) {
                watchDockIcons(dock);
                // Beta 40 put the gear inside the dock itself (always in the right place); re-enable it and stop
                // relying on the floating overlay.
            }
            selectInitialMessages(pager);
            Screen screen = new Screen(frame, tab, pager);
            screen.install();
            SCREENS.put(root, screen);
            if (ZenPrefs.customAvatar(root.getContext(), ZenPrefs.MESSAGES_AVATAR)) {
                frame.post(() -> {
                    try {
                        installProfileHeader(frame, mainTab);
                    } catch (RuntimeException | LinkageError failure) {
                        ZenLog.swallowedOnce(Patch.ZEN_NAVIGATION_BAR, TAG, "profile header setup failed", failure);
                    }
                });
            }
        } catch (RuntimeException | LinkageError failure) {
            ZenLog.e(Patch.ZEN_NAVIGATION_BAR, TAG, "wrap failed, keeping original bar", failure);
        }
    }

    /** End of MainTabView's inset handler; {@code tab} is CustomMainTab. */
    public static void onInsets(View tab, int inset) {
        try {
            ViewGroup parent = tab != null && tab.getParent() instanceof ViewGroup p ? p : null;
            Screen screen = parent != null ? SCREENS.get(parent) : null;
            if (screen == null && parent instanceof app.template.extension.zalo.navigation.liquidglass.LiquidGlassView
                    && parent.getParent() instanceof ViewGroup grandParent) {
                screen = SCREENS.get(grandParent);
            }
            if (screen != null) {
                screen.applyInset(inset);
            } else {
                LiquidGlassNav.onInsets(tab, inset);
            }
        } catch (RuntimeException | LinkageError failure) {
            ZenLog.swallowedOnce(Patch.ZEN_NAVIGATION_BAR, TAG, "inset update failed", failure);
        }
    }

    /** MainTabFrameLayout.onMeasure extra height allowance when Fold shared header or Liquid Glass shifts the pager. */
    public static int pagerHeight(View frame, int height) {
        Screen screen = SCREENS.get(frame);
        if (screen == null) return LiquidGlassNav.pagerHeight(frame, height);
        int extra = screen.foldChrome.pagerExtraHeight() + screen.coverHeaderOverlap;
        if (screen.dockGlass != null || FoldMessages.isFoldWidth(screen.pager)
                || FoldMessages.hasFullScreenPhotoEditor(screen.pager)) {
            extra += screen.nativeBarHeight + screen.inset;
        }
        return height + extra;
    }

    private static void installProfileHeader(ViewGroup frame, Object mainTab) {
        View search = findMainSearch(frame);
        if (search == null) return;
        ViewGroup actionBar = null;
        for (android.view.ViewParent parent = search.getParent(); parent instanceof ViewGroup;
                parent = parent.getParent()) {
            if (parent.getClass().getName().equals("com.zing.zalo.zview.actionbar.ActionBar")) {
                actionBar = (ViewGroup) parent;
                break;
            }
        }
        if (actionBar == null) return;
        View pager = directChild(frame, id(frame, "pager"));
        MessageProfileHeader profile = MessageProfileHeader.create(search,
            actionBar.findViewById(id(actionBar, "action_bar_search_btn")), pager, actionBar,
            id(actionBar, "action_bar_qrcode"), id(actionBar, "action_bar_plus_btn"), mainTab);
        if (profile == null) return;
        ViewTreeObserver.OnPreDrawListener updateProfile = () -> {
            profile.update();
            return true;
        };
        if (search.isAttachedToWindow()) search.getViewTreeObserver().addOnPreDrawListener(updateProfile);
        search.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                view.getViewTreeObserver().addOnPreDrawListener(updateProfile);
            }

            @Override public void onViewDetachedFromWindow(View view) {
                ViewTreeObserver observer = view.getViewTreeObserver();
                if (observer.isAlive()) observer.removeOnPreDrawListener(updateProfile);
            }
        });
    }

    private static View findMainSearch(View view) {
        if (view.getClass().getName().equals("com.zing.zalo.ui.maintab.MainTabSearchBar")) return view;
        if (!(view instanceof ViewGroup group)) return null;
        for (int index = 0; index < group.getChildCount(); index++) {
            View match = findMainSearch(group.getChildAt(index));
            if (match != null) return match;
        }
        return null;
    }

    private static void selectInitialMessages(View pager) {
        try {
            Class<?> tabs = Class.forName("ykf", false, pager.getClass().getClassLoader());
            Object model = tabs.getMethod("h").invoke(null);
            int messages = (Integer) tabs.getMethod("k").invoke(model);
            if (messages >= 0) {
                pager.getClass().getMethod("setCurrentItem", int.class, boolean.class)
                    .invoke(pager, messages, false);
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZenLog.swallowedOnce(Patch.ZEN_NAVIGATION_BAR, TAG, "initial Messages selection failed", failure);
        }
    }

    private static void hideDockBadgeComponents(View view) {
        if ("com.zing.zalo.zdesign.component.Badge".equals(view.getClass().getName())) {
            hideDiscoveryBadge(view);
        } else if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                hideDockBadgeComponents(group.getChildAt(index));
            }
        }
    }

    private static void hideDiscoveryBadge(View badge) {
        if (badge == null) return;
        if (badge.getAlpha() != 0f) badge.setAlpha(0f);
        if (badge.getVisibility() == View.VISIBLE) badge.setVisibility(View.INVISIBLE);
        if (badge.getImportantForAccessibility() != View.IMPORTANT_FOR_ACCESSIBILITY_NO) {
            badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
    }

    private static void watchDockIcons(ViewGroup dock) {
        Map<View, Integer> hiddenForCompact = new WeakHashMap<>();
        View[] messagesTab = {findNativeMessagesTab(dock)};
        int colorId = dock.getResources().getIdentifier("Light_AppBrandingColor", "color",
            dock.getContext().getPackageName());
        int blue = colorId == 0 ? 0xFF0068FF : dock.getContext().getColor(colorId);
        android.graphics.ColorFilter selectedBlue = new android.graphics.PorterDuffColorFilter(
            blue, android.graphics.PorterDuff.Mode.SRC_IN);
        int messageId = id(dock, "maintab_message");
        String[] badgeFields = {"e", "f", "g"};
        int[] tabPosition = new int[2];
        int[] iconPosition = new int[2];
        ViewTreeObserver.OnPreDrawListener draw = () -> {
            if (messagesTab[0] == null || messagesTab[0].getParent() == null) {
                messagesTab[0] = findNativeMessagesTab(dock);
            }
            boolean settingsSelected = false;
            View selectedTab = selectedNativeTab(dock);
            float density = dock.getResources().getDisplayMetrics().density;
            float collapse = messagesTab[0] == null ? 0f
                : FoldMessages.Pane.collapseProgress(dock, dock.getWidth());
            boolean compact = messagesTab[0] != null && (collapse >= .97f
                || (FoldMessages.isCompactColumn(dock) && dock.getWidth() <= (FoldMessages.COMPACT_COLUMN_DP + 8) * density));
            // Only a pane that is really collapsing may pull the tabs together. Any leftover fraction
            // (e.g. the Fold column simply being narrower than COLLAPSE_START_DP) used to shift the
            // non-messages tabs under the messages icon, which looked like a dock stuck on the left.
            boolean collapsing = messagesTab[0] != null && collapse > 0.02f;
            if (!compact && !hiddenForCompact.isEmpty()) {
                hiddenForCompact.forEach(View::setVisibility);
                hiddenForCompact.clear();
            }
            for (int i = 0; i < dock.getChildCount(); i++) {
                if (!(dock.getChildAt(i) instanceof LinearLayout row)) continue;
                for (int j = 0; j < row.getChildCount(); j++) {
                    View tab = row.getChildAt(j);
                    if (tab != messagesTab[0]) {
                        View messages = messagesTab[0];
                        float offset = !collapsing || messages == null ? 0f
                            : collapse * (messages.getLeft() + messages.getTranslationX() - tab.getLeft());
                        float drop = collapsing ? collapse * collapse * row.getHeight() : 0f;
                        float fade = collapsing ? Math.max(0f, 1f - collapse * 1.4f) : 1f;
                        if (tab.getTranslationX() != offset) tab.setTranslationX(offset);
                        if (tab.getTranslationY() != drop) tab.setTranslationY(drop);
                        if (tab.getZ() != 0f) tab.setZ(0f);
                        if (tab.getAlpha() != fade) tab.setAlpha(fade);
                    } else {
                        float center = (row.getWidth() - tab.getWidth()) * .5f;
                        float offset = collapsing ? collapse * (center - tab.getLeft()) : 0f;
                        float topZ = collapsing ? dp(dock, 4) : 0f;
                        if (tab.getTranslationX() != offset) tab.setTranslationX(offset);
                        if (tab.getZ() != topZ) tab.setZ(topZ);
                        if (tab.getAlpha() != 1f) tab.setAlpha(1f);
                    }
                    if (compact && tab != messagesTab[0]) {
                        hiddenForCompact.putIfAbsent(tab, tab.getVisibility());
                        if (tab.getVisibility() != View.GONE) tab.setVisibility(View.GONE);
                        continue;
                    }
                    try {
                        Class<?> type = tab.getClass();
                        hideDockBadgeComponents(tab);
                        for (String field : badgeFields) hideDiscoveryBadge((View) type.getField(field).get(tab));
                        android.widget.TextView label = (android.widget.TextView) type.getField("a").get(tab);
                        if (label != null) {
                            if (android.text.TextUtils.isEmpty(tab.getContentDescription())) {
                                tab.setContentDescription(label.getText());
                            }
                            if (label.getVisibility() != View.GONE) label.setVisibility(View.GONE);
                        }
                        View iconGroup = (View) type.getField("b").get(tab);
                        android.widget.ImageView inactive = (android.widget.ImageView) type.getField("c").get(tab);
                        android.widget.ImageView active = (android.widget.ImageView) type.getField("d").get(tab);
                        if (inactive != null && active != null && inactive != active
                                && (settingsSelected || selectedTab != null)) {
                            boolean selected = !settingsSelected && tab == selectedTab;
                            active.setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
                            inactive.setVisibility(selected ? View.INVISIBLE : View.VISIBLE);
                            if (active.getAlpha() != 1f) active.setAlpha(1f);
                            if (inactive.getAlpha() != 1f) inactive.setAlpha(1f);
                        }
                        View reference = active != null && active.getVisibility() == View.VISIBLE ? active : inactive;
                        if (iconGroup != null && reference != null && reference.getHeight() > 0) {
                            tab.getLocationInWindow(tabPosition);
                            reference.getLocationInWindow(iconPosition);
                            float delta = tabPosition[1] + (tab.getHeight() - reference.getHeight()) / 2f
                                - iconPosition[1];
                            if (Math.abs(delta) >= 1f) iconGroup.setTranslationY(iconGroup.getTranslationY() + delta);
                        }
                        if (tab == messagesTab[0] && iconGroup != null && reference != null) {
                            if (ZenLiquidGlass.isDockGlassActive(dock.getContext())) {
                                if (iconGroup.getTranslationX() != 0f) iconGroup.setTranslationX(0f);
                            } else {
                                View avatar = dock.getRootView().findViewWithTag("zen_message_header_avatar");
                                View pager = dock.getRootView().findViewById(id(dock, "pager"));
                                if (!collapsing && avatar != null && avatar.isShown() && pager != null
                                        && FoldMessages.visibleListColumn(pager, new Rect()) != null) {
                                    avatar.getLocationInWindow(tabPosition);
                                    reference.getLocationInWindow(iconPosition);
                                    float delta = tabPosition[0] + avatar.getWidth() / 2f
                                        - iconPosition[0] - reference.getWidth() / 2f;
                                    // Clamp so aligning with the header avatar can never drag the
                                    // messages icon out of its own dock slot.
                                    float limit = Math.max(dp(dock, 6), tab.getWidth() * 0.35f);
                                    float next = Math.max(-limit, Math.min(limit, iconGroup.getTranslationX() + delta));
                                    if (Math.abs(next - iconGroup.getTranslationX()) >= 1f) {
                                        iconGroup.setTranslationX(next);
                                    }
                                } else if (iconGroup.getTranslationX() != 0f) {
                                    iconGroup.setTranslationX(0f);
                                }
                            }
                        }
                        if (tab == messagesTab[0] || (messageId != 0 && tab.getId() == messageId)) {
                            boolean selected = !settingsSelected && (selectedTab == null
                                ? active != null && active.getVisibility() == View.VISIBLE : tab == selectedTab);
                            tintMessagesIcon(active, selected, selectedBlue);
                            tintMessagesIcon(inactive, false, selectedBlue);
                        }
                    } catch (ReflectiveOperationException ignored) { }
                }
            }
            return true;
        };
        if (dock.isAttachedToWindow()) dock.getViewTreeObserver().addOnPreDrawListener(draw);
        dock.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                view.getViewTreeObserver().addOnPreDrawListener(draw);
            }

            @Override public void onViewDetachedFromWindow(View view) {
                ViewTreeObserver observer = view.getViewTreeObserver();
                if (observer.isAlive()) observer.removeOnPreDrawListener(draw);
            }
        });
    }

    private static View selectedNativeTab(View dock) {
        try {
            View[] tabs = (View[]) dock.getClass().getField("b").get(dock);
            Integer selected = app.template.extension.zalo.messages.FoldDockSwipe.selectedTab(dock);
            if (selected == null) {
                View pager = dock.getRootView().findViewById(id(dock, "pager"));
                if (pager != null) selected = (Integer) pager.getClass().getMethod("getCurrentItem").invoke(pager);
            }
            return tabs != null && selected != null && selected >= 0 && selected < tabs.length
                ? tabs[selected] : null;
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return null;
        }
    }

    private static void tintMessagesIcon(android.widget.ImageView icon, boolean selected,
            android.graphics.ColorFilter selectedBlue) {
        if (icon == null) return;
        if (selected && icon.getColorFilter() != selectedBlue) icon.setColorFilter(selectedBlue);
        else if (!selected && icon.getColorFilter() == selectedBlue) icon.clearColorFilter();
    }

    private static void addSettingsGear(ViewGroup dock) {
        if (dock.findViewWithTag("zen_dock_settings") != null) return;
        // Pick the actual icon row: beta 40 took the first LinearLayout, but newer Zalo builds wrap the tabs in a
        // vertical container, which pushed the gear above the dock instead of into it.
        LinearLayout targetRow = null;
        for (int index = 0; index < dock.getChildCount(); index++) {
            if (dock.getChildAt(index) instanceof LinearLayout candidate
                    && candidate.getOrientation() == LinearLayout.HORIZONTAL
                    && candidate.getChildCount() >= 3) {
                targetRow = candidate;
                break;
            }
        }
        if (targetRow == null) return;
        {
            LinearLayout row = targetRow;
            Context context = row.getContext();
            android.widget.ImageButton gear = new android.widget.ImageButton(context);
            gear.setTag("zen_dock_settings");
            gear.setContentDescription("Cài đặt Zen");
            gear.setBackgroundColor(Color.TRANSPARENT);
            boolean dark = ZaloUi.isDarkMode(context);
            Drawable outline = ZaloUi.zdsIcon(context, "setting", dark);
            if (outline == null) outline = ZaloUi.gearIcon(context);
            outline = outline.mutate();
            outline.clearColorFilter();
            outline.setTint(ZaloUi.secondaryText(dark));
            SelectedDockGear selectedNormalGear = new SelectedDockGear(ZaloUi.accentColor(dark));
            SelectedDockGear selectedUpdateGear = new SelectedDockGear(ZaloUi.accentColor(dark));
            UpdateDockGear updateGear = new UpdateDockGear(0xFFFB4D58, gear);
            var normalStates = new android.graphics.drawable.StateListDrawable();
            normalStates.addState(new int[]{android.R.attr.state_selected}, selectedNormalGear);
            normalStates.addState(new int[0], outline);
            var updateStates = new android.graphics.drawable.StateListDrawable();
            updateStates.addState(new int[]{android.R.attr.state_selected}, selectedUpdateGear);
            updateStates.addState(new int[0], updateGear);
            int side = Math.round(28 * context.getResources().getDisplayMetrics().density);
            var normalCentered = new android.graphics.drawable.LayerDrawable(new Drawable[]{normalStates});
            normalCentered.setLayerSize(0, side, side);
            normalCentered.setLayerGravity(0, Gravity.CENTER);
            var updateCentered = new android.graphics.drawable.LayerDrawable(new Drawable[]{updateStates});
            updateCentered.setLayerSize(0, side, side);
            updateCentered.setLayerGravity(0, Gravity.CENTER);
            gear.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
            gear.setImageDrawable(normalCentered);
            boolean[] updateActive = {false};
            Runnable applyUpdateState = () -> {
                boolean hasUpdate = app.template.extension.zalo.update.ZenReleaseCheck.cached(context) != null
                    && !app.template.extension.zalo.update.ZenReleaseCheck.isUpdateDotDismissedToday(context);
                if (updateActive[0] != hasUpdate) {
                    updateActive[0] = hasUpdate;
                    gear.setImageDrawable(hasUpdate ? updateCentered : normalCentered);
                }
                if (hasUpdate && gear.isAttachedToWindow() && gear.hasWindowFocus() && !gear.isSelected()) {
                    updateGear.start();
                } else {
                    updateGear.stop();
                }
            };
            gear.setOnClickListener(source -> {
                if (gear.isSelected()) return;
                app.template.extension.zalo.update.ZenReleaseCheck.dismissUpdateDotToday(context);
                gear.setSelected(true);
                updateGear.stop();
                applyUpdateState.run();
                Runnable reset = () -> {
                    gear.setSelected(false);
                    applyUpdateState.run();
                };
                try {
                    app.template.extension.zalo.settings.ZenSettingsPage.showFromDock(gear, reset);
                } catch (RuntimeException failure) {
                    reset.run();
                    ZenLog.w(Patch.ZEN_NAVIGATION_BAR, TAG, "Could not open dock settings");
                }
            });
            Runnable checkForUpdate = () -> {
                applyUpdateState.run();
                app.template.extension.zalo.update.ZenReleaseCheck.check(context, false,
                    (release, success) -> applyUpdateState.run());
            };
            gear.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                private ViewTreeObserver observer;
                private final ViewTreeObserver.OnWindowFocusChangeListener focus = focused -> {
                    if (focused) checkForUpdate.run();
                    else updateGear.stop();
                };

                @Override public void onViewAttachedToWindow(View view) {
                    observer = view.getViewTreeObserver();
                    observer.addOnWindowFocusChangeListener(focus);
                    if (view.hasWindowFocus()) checkForUpdate.run();
                }

                @Override public void onViewDetachedFromWindow(View view) {
                    updateGear.stop();
                    if (observer != null && observer.isAlive()) observer.removeOnWindowFocusChangeListener(focus);
                    observer = null;
                }
            });
            LinearLayout.LayoutParams gearLp = new LinearLayout.LayoutParams(
                Math.round(44 * context.getResources().getDisplayMetrics().density), -1);
            View personalTab = findNativePersonalTab(dock, row);
            int insertIndex = personalTab != null ? row.indexOfChild(personalTab) : Math.max(0, row.getChildCount() - 1);
            if (insertIndex < 0) insertIndex = row.getChildCount();
            row.addView(gear, insertIndex, gearLp);
            ensureSettingsBesidePersonal(dock, row, gear);
            gear.post(() -> {
                int[] gearLoc = new int[2];
                int[] rowLoc = new int[2];
                gear.getLocationOnScreen(gearLoc);
                row.getLocationOnScreen(rowLoc);
            });
            return;
        }
    }

    private static View findNativePersonalTab(View dock, LinearLayout row) {
        try {
            Class<?> model = Class.forName("ykf", false, dock.getClass().getClassLoader());
            Object tabsModel = model.getMethod("h").invoke(null);
            int personalIndex = model.getField("h").getInt(tabsModel);
            View[] tabs = (View[]) dock.getClass().getField("b").get(dock);
            if (tabs != null && personalIndex >= 0 && personalIndex < tabs.length && tabs[personalIndex] != null
                    && tabs[personalIndex].getParent() == row) {
                return tabs[personalIndex];
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        for (String name : new String[] {"maintab_me", "maintab_personal", "maintab_profile"}) {
            int resId = id(dock, name);
            if (resId != 0) {
                View found = row.findViewById(resId);
                if (found != null && found.getParent() == row) return found;
            }
        }
        // Fallback: last native tab (excluding Zen Settings gear)
        for (int i = row.getChildCount() - 1; i >= 0; i--) {
            View child = row.getChildAt(i);
            if (!"zen_dock_settings".equals(child.getTag())) return child;
        }
        return null;
    }

    /** Keeps Personal tab at the outermost right end, with Settings immediately beside it on its left. */
    private static void ensureSettingsBesidePersonal(ViewGroup dock, LinearLayout row, View gear) {
        if (gear == null || gear.getParent() != row) return;
        View personalTab = findNativePersonalTab(dock, row);
        if (personalTab == null || personalTab == gear || personalTab.getParent() != row) return;
        int count = row.getChildCount();
        if (count < 2) return;
        int personalIndex = row.indexOfChild(personalTab);
        int gearIndex = row.indexOfChild(gear);
        if (personalIndex == count - 1 && gearIndex == count - 2) return;
        if (personalIndex != count - 1) {
            ViewGroup.LayoutParams pLp = personalTab.getLayoutParams();
            row.removeView(personalTab);
            row.addView(personalTab, pLp);
        }
        int targetGearIndex = Math.max(0, row.indexOfChild(personalTab));
        if (row.indexOfChild(gear) != targetGearIndex - 1) {
            ViewGroup.LayoutParams gLp = gear.getLayoutParams();
            row.removeView(gear);
            row.addView(gear, Math.max(0, row.indexOfChild(personalTab)), gLp);
        }
    }

    private static final class SelectedDockGear extends Drawable {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path outline = new android.graphics.Path();
        private final int blue;
        private int alpha = 255;
        private final android.graphics.CornerPathEffect roundedTeeth = new android.graphics.CornerPathEffect(.7f);

        SelectedDockGear(int blue) {
            this.blue = blue;
            float[] radii = {8.1f, 8.1f, 10.6f, 10.6f, 8.1f, 8.1f};
            for (int tooth = 0; tooth < 8; tooth++) {
                for (int point = 0; point < radii.length; point++) {
                    double angle = (tooth + (point - 2.5) / radii.length) * Math.PI / 4 - Math.PI / 2;
                    float x = 12f + radii[point] * (float) Math.cos(angle);
                    float y = 12f + radii[point] * (float) Math.sin(angle);
                    if (tooth == 0 && point == 0) outline.moveTo(x, y);
                    else outline.lineTo(x, y);
                }
            }
            outline.close();
        }

        @Override public void draw(android.graphics.Canvas canvas) {
            Rect bounds = getBounds();
            int saved = canvas.save();
            canvas.translate(bounds.left, bounds.top);
            canvas.scale(bounds.width() / 24f, bounds.height() / 24f);
            paint.setColor(blue);
            paint.setAlpha(alpha);
            paint.setPathEffect(roundedTeeth);
            canvas.drawPath(outline, paint);
            paint.setPathEffect(null);
            paint.setColor(Color.WHITE);
            paint.setAlpha(alpha);
            canvas.drawCircle(12f, 12f, 3.3f, paint);
            canvas.restoreToCount(saved);
        }

        @Override public void setAlpha(int alpha) {
            if (this.alpha != alpha) {
                this.alpha = alpha;
                invalidateSelf();
            }
        }

        @Override public void setColorFilter(android.graphics.ColorFilter filter) {
            paint.setColorFilter(filter);
            invalidateSelf();
        }

        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    private static final class UpdateDockGear extends Drawable {
        private final SelectedDockGear redGear;
        private final View host;
        private final android.graphics.Paint sparkPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private boolean running;
        private long startedAt;
        private final Runnable tick = new Runnable() {
            @Override public void run() {
                if (!running || !host.isAttachedToWindow() || !host.isShown() || !host.hasWindowFocus()
                        || !android.animation.ValueAnimator.areAnimatorsEnabled()) {
                    running = false;
                    return;
                }
                invalidateSelf();
                host.postOnAnimation(this);
            }
        };

        UpdateDockGear(int red, View host) {
            this.redGear = new SelectedDockGear(red);
            this.host = host;
            sparkPaint.setColor(red);
        }

        void start() {
            if (running || !android.animation.ValueAnimator.areAnimatorsEnabled()) return;
            running = true;
            startedAt = android.os.SystemClock.uptimeMillis();
            host.removeCallbacks(tick);
            host.postOnAnimation(tick);
            invalidateSelf();
        }

        void stop() {
            running = false;
            host.removeCallbacks(tick);
        }

        @Override public void draw(android.graphics.Canvas canvas) {
            Rect bounds = getBounds();
            redGear.setBounds(bounds);
            float t = running ? Math.max(0f, (android.os.SystemClock.uptimeMillis() - startedAt) / 1000f) : 0f;
            float ramp = Math.min(1f, t / 2.2f);
            float angle = (45f * t + 97.5f * ramp * t) % 360f;
            int saved = canvas.save();
            canvas.rotate(angle, bounds.exactCenterX(), bounds.exactCenterY());
            redGear.draw(canvas);
            canvas.restoreToCount(saved);
            if (!running) return;
            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();
            float baseR = Math.min(bounds.width(), bounds.height()) * 0.48f;
            for (int i = 0; i < 3; i++) {
                float cycle = (t * 1.15f + i * 0.37f) % 1.4f;
                if (cycle > 0.45f) continue;
                float p = cycle / 0.45f;
                double dir = (i * 2.1 + Math.floor((t * 1.15f + i * 0.37f) / 1.4f) * 1.7);
                float r = baseR * (0.85f + 0.55f * p);
                float sx = cx + (float) Math.cos(dir) * r;
                float sy = cy + (float) Math.sin(dir) * r;
                sparkPaint.setAlpha(Math.round(230f * (1f - p)));
                canvas.drawCircle(sx, sy, Math.max(1.2f, baseR * 0.12f * (1f - 0.5f * p)), sparkPaint);
            }
        }

        @Override public void setAlpha(int alpha) { redGear.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) { redGear.setColorFilter(filter); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    private static final class Screen implements ViewTreeObserver.OnGlobalLayoutListener {
        private final ViewGroup frame;
        private final View tab;
        private final View pager;
        private final int nativeBarHeight;
        private final int[] location = new int[2];
        private final Rect visibleFoldBounds = new Rect();
        private final FoldChrome foldChrome;
        private final ColorDrawable timelineDockLine = new ColorDrawable();
        private app.template.extension.zalo.navigation.liquidglass.LiquidGlassView dockGlass;
        private GlassTabIndicator dockIndicator;
        private FloatingFolderTabBar.Controller floatingFolderBar;
        private ZenFloatingMenu floatingMenu;
        private boolean timelineDockLineShown;
        private View previousFoldColumn;
        private boolean foldExitPending;
        private Integer editorHeaderVisibility;
        private Integer editorDockVisibility;
        private Integer searchHeaderVisibility;
        private ViewTreeObserver observer;
        private int inset;
        private int coverHeaderOverlap;
        private boolean darkMode;
        private int targetDockGlassW = -1;
        private int targetDockGlassLeft = -1;
        private android.animation.ValueAnimator dockMorphAnim;

        Screen(ViewGroup frame, View tab, View pager) {
            this.frame = frame;
            this.tab = tab;
            this.pager = pager;
            darkMode = ZaloUi.isDarkMode(frame.getContext());
            foldChrome = new FoldChrome(frame, pager, directChild(frame, id(frame, "zalo_action_bar")));
            android.content.res.Resources res = frame.getResources();
            int dimen = res.getIdentifier("height_tab_main", "dimen", frame.getContext().getPackageName());
            ViewGroup.LayoutParams params = tab.getLayoutParams();
            nativeBarHeight = dimen != 0 ? res.getDimensionPixelSize(dimen)
                : params != null && params.height > 0 ? params.height : dp(frame, 52);
        }

        void install() {
            if (!ZenPrefs.stockAppearance(frame.getContext())) {
                floatingFolderBar = FloatingFolderTabBar.installOn(frame, pager);
            }
            app.template.extension.zalo.update.ZenDailyUpdater.onMainScreenAttached(frame);
            if (ZenLiquidGlass.isDockGlassActive(frame.getContext())) {
                if (tab.getParent() instanceof app.template.extension.zalo.navigation.liquidglass.LiquidGlassView existingGlass) {
                    dockGlass = existingGlass;
                    dockGlass.setCornerRadius(ZenLiquidGlass.dpf(frame.getContext(), ZenLiquidGlass.CAPSULE_RADIUS_DP));
                    ZenLiquidGlass.applyTransparentSystemBars(ZaloEnv.activityOf(frame.getContext()), darkMode);
                } else if (tab.getParent() == frame) {
                    int tabIndex = frame.indexOfChild(tab);
                    frame.removeViewAt(tabIndex);
                    dockGlass = ZenLiquidGlass.createSurface(frame.getContext(), pager,
                        ZenLiquidGlass.CAPSULE_RADIUS_DP, true);
                    tab.setBackground(null);
                    tab.setPadding(tab.getPaddingLeft(), 0, tab.getPaddingRight(), 0);
                    dockGlass.addView(tab, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, nativeBarHeight, Gravity.CENTER_VERTICAL));
                    FrameLayout.LayoutParams glassParams = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, nativeBarHeight, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
                    int side = dp(frame, 16);
                    glassParams.leftMargin = side;
                    glassParams.rightMargin = side;
                    glassParams.bottomMargin = dp(frame, 12);
                    frame.addView(dockGlass, tabIndex, glassParams);
                    if (tab instanceof ViewGroup tabGroup) {
                        int base = darkMode ? DARK_BOTTOM_NAV : LIGHT_BOTTOM_NAV;
                        dockIndicator = GlassTabIndicator.attach(dockGlass, tabGroup, pager, base, darkMode);
                    }
                    ZenLiquidGlass.applyTransparentSystemBars(ZaloEnv.activityOf(frame.getContext()), darkMode);
                }
                // Both dock-glass paths end up here, so the elastic press works whether the patch already wrapped
                // the dock or Zen created the surface itself.
                if (dockGlass != null) DockGlassStretch.install(dockGlass, tab);
            }
            floatingMenu = new ZenFloatingMenu(frame, pager, tab);
            if (floatingFolderBar != null) {
                floatingFolderBar.setOnPagerScroll(this::syncFloatingMenuNow);
            } else if (pager != null) {
                pager.setOnScrollChangeListener((v, sx, sy, osx, osy) -> {
                    if (sx != osx) syncFloatingMenuNow();
                });
            }
            if (tab.isAttachedToWindow()) {
                observer = frame.getViewTreeObserver();
                observer.addOnGlobalLayoutListener(this);
            }
            tab.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View attached) {
                    ViewTreeObserver current = frame.getViewTreeObserver();
                    if (observer != current && current.isAlive()) {
                        current.addOnGlobalLayoutListener(Screen.this);
                        observer = current;
                    }
                }

                @Override public void onViewDetachedFromWindow(View detached) {
                    if (observer != null && observer.isAlive()) observer.removeOnGlobalLayoutListener(Screen.this);
                    observer = null;
                    foldChrome.reset();
                }
            });
        }

        void applyInset(int bottomInset) {
            inset = bottomInset;
            if (dockGlass != null) {
                if (tab.getLayoutParams() != null && tab.getLayoutParams().height != nativeBarHeight) {
                    tab.getLayoutParams().height = nativeBarHeight;
                    tab.requestLayout();
                }
                if (tab.getPaddingBottom() != 0) {
                    tab.setPadding(tab.getPaddingLeft(), tab.getPaddingTop(), tab.getPaddingRight(), 0);
                }
                if (dockGlass.getLayoutParams() instanceof FrameLayout.LayoutParams params) {
                    int desiredBottom = inset + dp(frame, 12);
                    if (params.bottomMargin != desiredBottom) {
                        params.bottomMargin = desiredBottom;
                        dockGlass.setLayoutParams(params);
                    }
                }
            }
        }

        @Override
        public void onGlobalLayout() {
            boolean currentDarkMode = ZaloUi.isDarkMode(frame.getContext());
            if (darkMode != currentDarkMode) {
                darkMode = currentDarkMode;
                if (dockGlass != null) ZenLiquidGlass.applyLook(dockGlass, frame.getContext());
                FoldReveal.cancelEntrance(pager);
                if (previousFoldColumn != null) FoldReveal.cancelEntrance(previousFoldColumn);
            }
            if (dockGlass != null) {
                ZenLiquidGlass.applyTransparentSystemBars(ZaloEnv.activityOf(frame.getContext()), currentDarkMode);
            }
            View header = directChild(frame, id(frame, "zalo_action_bar"));
            if (FoldMessages.hasFullScreenPhotoEditor(pager)) {
                if (floatingFolderBar != null) {
                    floatingFolderBar.sync(header, null, false, false, true, currentDarkMode);
                }
                if (floatingMenu != null) {
                    floatingMenu.sync(false, null, false, dockGlass != null ? dockGlass : tab, nativeBarHeight, inset, true);
                }
                updateTimelineDockLine(false, 0);
                foldChrome.fadeStatusForPhotoEditor();
                boolean changed = false;
                if (header != null && editorHeaderVisibility == null) {
                    editorHeaderVisibility = header.getVisibility();
                    header.setVisibility(View.INVISIBLE);
                    changed = true;
                }
                View dockHost = dockGlass != null ? dockGlass : tab;
                if (editorDockVisibility == null) {
                    editorDockVisibility = dockHost.getVisibility();
                    dockHost.setVisibility(View.INVISIBLE);
                    if (dockGlass != null) tab.setVisibility(View.INVISIBLE);
                    changed = true;
                } else {
                    if (dockHost.getVisibility() != View.INVISIBLE) dockHost.setVisibility(View.INVISIBLE);
                    if (dockGlass != null && tab.getVisibility() != View.INVISIBLE) tab.setVisibility(View.INVISIBLE);
                }
                if (changed) frame.requestLayout();
                return;
            }
            boolean restored = false;
            if (header != null && editorHeaderVisibility != null) {
                header.setVisibility(editorHeaderVisibility);
                editorHeaderVisibility = null;
                restored = true;
            }
            if (editorDockVisibility != null) {
                View dockHost = dockGlass != null ? dockGlass : tab;
                dockHost.setVisibility(editorDockVisibility);
                if (dockGlass != null) tab.setVisibility(editorDockVisibility);
                editorDockVisibility = null;
                restored = true;
            }
            if (restored) frame.requestLayout();
            View listColumn = FoldMessages.visibleListColumn(pager, visibleFoldBounds);
            boolean timeline = listColumn == null && FoldMessages.useFoldTimelineDock(pager);
            if (listColumn == null && previousFoldColumn != null) {
                if (!foldExitPending) {
                    foldExitPending = true;
                    frame.postOnAnimation(() -> {
                        foldExitPending = false;
                        if (FoldMessages.visibleListColumn(pager, visibleFoldBounds) == null) {
                            previousFoldColumn = null;
                        }
                        if (frame.isAttachedToWindow()) onGlobalLayout();
                    });
                }
                return;
            }
            previousFoldColumn = listColumn;
            boolean foldDock = FoldMessages.isFoldWidth(pager);
            boolean hideHeader = FoldMessages.hasLeftPaneHeader(listColumn);
            if (header != null && hideHeader && searchHeaderVisibility == null) {
                searchHeaderVisibility = header.getVisibility();
                header.setVisibility(View.INVISIBLE);
            } else if (header != null && !hideHeader && searchHeaderVisibility != null) {
                header.setVisibility(searchHeaderVisibility);
                searchHeaderVisibility = null;
            }
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int leftMargin = 0;
            int gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            if (listColumn != null) {
                listColumn.getLocationOnScreen(location);
                int listLeft = location[0];
                frame.getLocationOnScreen(location);
                leftMargin = Math.max(0, listLeft - location[0] - frame.getPaddingLeft());
                int rawWidth = listColumn.getWidth();
                int visibleW = visibleFoldBounds.width();
                width = visibleW > 0 ? Math.min(rawWidth, visibleW) : rawWidth;
                gravity = Gravity.BOTTOM | Gravity.LEFT;
            } else if (foldDock) {
                width = FoldMessages.listColumnWidth(pager, pager.getWidth());
                gravity = Gravity.BOTTOM | Gravity.LEFT;
            }
            if (dockGlass != null) {
                int side = dp(frame, 16);
                int glassWidth = ViewGroup.LayoutParams.MATCH_PARENT;
                int glassLeft = side;
                int glassRight = side;
                int glassGravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                if (listColumn != null) {
                    int pad = listColumn.getWidth() <= dp(frame, 96) ? dp(frame, 4) : dp(frame, 10);
                    glassWidth = Math.max(dp(frame, 44), width - 2 * pad) + 4;
                    glassLeft = Math.max(0, leftMargin + pad - 2);
                    glassRight = 0;
                    glassGravity = Gravity.BOTTOM | Gravity.LEFT;
                } else if (foldDock) {
                    int pad = dp(frame, 10);
                    glassWidth = Math.max(dp(frame, 120), width - 2 * pad) + 4;
                    glassLeft = Math.max(0, pad - 2);
                    glassRight = 0;
                    glassGravity = Gravity.BOTTOM | Gravity.LEFT;
                }
                int glassBottom = inset + dp(frame, 12);
                if (tab.getBackground() != null) tab.setBackground(null);
                if (tab.getPaddingBottom() != 0) {
                    tab.setPadding(tab.getPaddingLeft(), tab.getPaddingTop(), tab.getPaddingRight(), 0);
                }
                if (tab.getLayoutParams() != null && tab.getLayoutParams().height != nativeBarHeight) {
                    tab.getLayoutParams().height = nativeBarHeight;
                    tab.requestLayout();
                }
                if (dockGlass.getLayoutParams() instanceof FrameLayout.LayoutParams gp) {
                    boolean canAnimateDock = glassWidth > 0 && gp.width > 0
                        && gp.gravity == glassGravity
                        && android.animation.ValueAnimator.areAnimatorsEnabled()
                        && (Math.abs(gp.width - glassWidth) > 8 || Math.abs(gp.leftMargin - glassLeft) > 8);
                    if (canAnimateDock && (targetDockGlassW != glassWidth || targetDockGlassLeft != glassLeft)) {
                        int startW = gp.width;
                        int startLeft = gp.leftMargin;
                        final int endW = glassWidth;
                        final int endLeft = glassLeft;
                        targetDockGlassW = endW;
                        targetDockGlassLeft = endLeft;
                        gp.height = nativeBarHeight;
                        gp.rightMargin = glassRight;
                        gp.bottomMargin = glassBottom;
                        if (dockMorphAnim != null) dockMorphAnim.cancel();
                        dockMorphAnim = android.animation.ValueAnimator.ofFloat(0f, 1f);
                        dockMorphAnim.setDuration(200L);
                        dockMorphAnim.setInterpolator(new android.view.animation.DecelerateInterpolator(2.2f));
                        dockMorphAnim.addUpdateListener(va -> {
                            float f = (float) va.getAnimatedValue();
                            if (dockGlass.getLayoutParams() instanceof FrameLayout.LayoutParams animLp) {
                                animLp.width = Math.round(startW + (endW - startW) * f);
                                animLp.leftMargin = Math.round(startLeft + (endLeft - startLeft) * f);
                                dockGlass.setLayoutParams(animLp);
                            }
                        });
                        dockMorphAnim.start();
                    } else if ((dockMorphAnim == null || !dockMorphAnim.isRunning())
                            && (gp.width != glassWidth || gp.height != nativeBarHeight || gp.gravity != glassGravity
                            || gp.leftMargin != glassLeft || gp.rightMargin != glassRight
                            || gp.bottomMargin != glassBottom)) {
                        targetDockGlassW = glassWidth;
                        targetDockGlassLeft = glassLeft;
                        gp.width = glassWidth;
                        gp.height = nativeBarHeight;
                        gp.gravity = glassGravity;
                        gp.leftMargin = glassLeft;
                        gp.rightMargin = glassRight;
                        gp.bottomMargin = glassBottom;
                        dockGlass.setLayoutParams(gp);
                    }
                }
                if (dockGlass.getVisibility() != tab.getVisibility()) {
                    dockGlass.setVisibility(tab.getVisibility());
                }
                if (!foldDock && header != null && header.getHeight() > 0) {
                    int targetOverlap = header.getHeight();
                    if (coverHeaderOverlap != targetOverlap) {
                        coverHeaderOverlap = targetOverlap;
                        pager.setTranslationY(-coverHeaderOverlap);
                        frame.requestLayout();
                    } else if (pager.getTranslationY() != -coverHeaderOverlap) {
                        pager.setTranslationY(-coverHeaderOverlap);
                    }
                    int tabsH = dp(frame, 44);
                    padScrollableTops(pager, coverHeaderOverlap + tabsH + dp(frame, 6));
                } else {
                    if (coverHeaderOverlap != 0) {
                        coverHeaderOverlap = 0;
                        pager.setTranslationY(0f);
                        frame.requestLayout();
                    }
                    if (foldDock && listColumn != null) {
                        int foldTopPad = (header != null && header.getHeight() > 0 ? header.getHeight() : dp(frame, 64))
                            + dp(frame, 44) + dp(frame, 6);
                        extendFoldListBehindHeader(listColumn, foldTopPad);
                    }
                }
                if (floatingFolderBar != null) {
                    floatingFolderBar.sync(header, listColumn, foldDock, hideHeader, false, currentDarkMode);
                }
                padScrollableBottoms(listColumn != null ? listColumn : pager, nativeBarHeight + inset + dp(frame, 20));
                updateTimelineDockLine(false, 0);
            } else {
                if (tab.getLayoutParams() instanceof FrameLayout.LayoutParams params) {
                    if (params.width != width || params.gravity != gravity || params.leftMargin != leftMargin) {
                        params.width = width;
                        params.gravity = gravity;
                        params.leftMargin = leftMargin;
                        tab.setLayoutParams(params);
                    }
                }
                if (floatingFolderBar != null) {
                    floatingFolderBar.sync(header, listColumn, foldDock, hideHeader, false, currentDarkMode);
                }
                if (listColumn != null) {
                    padScrollableBottoms(listColumn, nativeBarHeight + inset);
                }
                updateTimelineDockLine(timeline && tab.isShown(), width);
            }
            try {
                foldChrome.update(listColumn, dockGlass != null ? dockGlass : tab);
            } catch (RuntimeException | LinkageError failure) {
                foldChrome.reset();
                ZenLog.swallowedOnce(Patch.ZEN_NAVIGATION_BAR, TAG, "Fold chrome layout failed", failure);
            }
            syncFloatingMenuNow();
        }

        private void syncFloatingMenuNow() {
            if (floatingMenu == null) return;
            boolean photoOpen = FoldMessages.hasFullScreenPhotoEditor(pager);
            boolean msgVisible = isMessagesTabSelected();
            View listColumn = FoldMessages.visibleListColumn(pager, visibleFoldBounds);
            boolean foldDock = FoldMessages.isFoldWidth(pager);
            View dockHost = dockGlass != null ? dockGlass : tab;
            floatingMenu.sync(msgVisible, listColumn, foldDock, dockHost, nativeBarHeight, inset, photoOpen);
        }

        private boolean isMessagesTabSelected() {
            if (floatingFolderBar != null && floatingFolderBar.isMessagesTabVisible()) return true;
            try {
                Class<?> tabs = Class.forName("ykf", false, pager.getClass().getClassLoader());
                Object model = tabs.getMethod("h").invoke(null);
                Object msgPage = tabs.getMethod("k").invoke(model);
                Object cur = pager.getClass().getMethod("getCurrentItem").invoke(pager);
                return msgPage != null && msgPage.equals(cur);
            } catch (Throwable ignored) {
                return false;
            }
        }

        private static final int EXTENDED_BEHIND_HEADER_TAG = 0x7e0f0541;
        private static final int INITIAL_TOP_SCROLL_TAG = 0x7e0f0542;

        private static boolean isScrollableList(View view) {
            if (view == null) return false;
            if (view instanceof android.widget.AbsListView || view instanceof android.widget.ScrollView) return true;
            for (Class<?> c = view.getClass(); c != null && c != View.class; c = c.getSuperclass()) {
                String n = c.getName();
                if (n.contains("RecyclerView") || n.contains("ListView") || n.contains("NestedScrollView")) return true;
            }
            return false;
        }

        private static void scrollListToTopOnce(View listView) {
            if (Boolean.TRUE.equals(listView.getTag(INITIAL_TOP_SCROLL_TAG))) return;
            listView.setTag(INITIAL_TOP_SCROLL_TAG, Boolean.TRUE);
            try {
                listView.getClass().getMethod("scrollToPosition", int.class).invoke(listView, 0);
            } catch (Throwable ignored) {
                if (listView instanceof android.widget.AbsListView lv) {
                    lv.setSelection(0);
                } else {
                    listView.scrollTo(0, 0);
                }
            }
        }

        private void extendFoldListBehindHeader(View root, int minTopPad) {
            if (root == null || !root.isShown()) return;
            if (isScrollableList(root)) {
                if (root instanceof ViewGroup vg && vg.getClipToPadding()) vg.setClipToPadding(false);
                if (!Boolean.TRUE.equals(root.getTag(EXTENDED_BEHIND_HEADER_TAG))) {
                    int top = root.getTop();
                    if (top > 0 && top <= dp(frame, 140)
                            && root.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp) {
                        root.setTag(EXTENDED_BEHIND_HEADER_TAG, Boolean.TRUE);
                        mlp.topMargin -= top;
                        root.setLayoutParams(mlp);
                        if (root.getParent() instanceof ViewGroup parent && parent.getClipChildren()) {
                            parent.setClipChildren(false);
                        }
                    }
                }
                if (root.getPaddingTop() < minTopPad) {
                    root.setPadding(root.getPaddingLeft(), minTopPad,
                        root.getPaddingRight(), root.getPaddingBottom());
                    scrollListToTopOnce(root);
                }
                return;
            }
            if (root instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount(); i++) {
                    extendFoldListBehindHeader(group.getChildAt(i), minTopPad);
                }
            }
        }

        private void padScrollableTops(View view, int minTop) {
            if (view == null || view.getVisibility() != View.VISIBLE || minTop <= 0) return;
            if (isScrollableList(view)) {
                if (view instanceof ViewGroup vg && vg.getClipToPadding()) vg.setClipToPadding(false);
                if (view.getPaddingTop() < minTop) {
                    view.setPadding(view.getPaddingLeft(), minTop, view.getPaddingRight(), view.getPaddingBottom());
                    scrollListToTopOnce(view);
                }
                return;
            }
            if (view instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount(); i++) {
                    padScrollableTops(group.getChildAt(i), minTop);
                }
            }
        }

        private void padScrollableBottoms(View view, int minBottom) {
            if (view == null || view.getVisibility() != View.VISIBLE) return;
            if (isScrollableList(view)) {
                if (view instanceof ViewGroup vg && vg.getClipToPadding()) vg.setClipToPadding(false);
                if (view.getPaddingBottom() < minBottom) {
                    view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), minBottom);
                }
                return;
            }
            if (view instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount(); i++) {
                    padScrollableBottoms(group.getChildAt(i), minBottom);
                }
            }
        }

        private void updateTimelineDockLine(boolean show, int dockWidth) {
            if (!show) {
                if (timelineDockLineShown) frame.getOverlay().remove(timelineDockLine);
                timelineDockLineShown = false;
                return;
            }
            int color = tab.getBackground() instanceof ColorDrawable cd ? cd.getColor() : Color.TRANSPARENT;
            if (Color.alpha(color) == 0) {
                color = ZaloUi.isDarkMode(frame.getContext()) ? DARK_BOTTOM_NAV : LIGHT_BOTTOM_NAV;
            }
            timelineDockLine.setColor(color);
            int y = frame.getHeight() - frame.getPaddingBottom() - inset - nativeBarHeight;
            timelineDockLine.setBounds(frame.getPaddingLeft() + dockWidth, y,
                frame.getWidth() - frame.getPaddingRight(), y + Math.max(1, dp(frame, 1)));
            if (!timelineDockLineShown) frame.getOverlay().add(timelineDockLine);
            timelineDockLineShown = true;
        }
    }

    private static View directChild(ViewGroup parent, int childId) {
        if (childId == 0) return null;
        for (int index = 0; index < parent.getChildCount(); index++) {
            View child = parent.getChildAt(index);
            if (child.getId() == childId) return child;
        }
        return null;
    }

    private static int id(View view, String name) {
        Context context = view.getContext();
        return context.getResources().getIdentifier(name, "id", context.getPackageName());
    }

    static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }
}