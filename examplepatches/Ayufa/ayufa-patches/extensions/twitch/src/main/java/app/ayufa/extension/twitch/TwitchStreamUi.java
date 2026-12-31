package app.ayufa.extension.twitch;

import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewManager;
import android.view.ViewParent;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Runtime hooks for hiding player clutter (Share, Clip, Cast buttons),
 * promotional upsells (Subscribe, Gift a Sub, Upgrade, Turbo / Try Ad-Free),
 * content classification labels ("Intended for certain audiences" / mature warning),
 * and Twitch's recurring player settings/chat-mode onboarding tooltip bubbles.
 */
@SuppressWarnings("unused")
public final class TwitchStreamUi {
    private static final String[] TOOLTIP_KEYWORDS = {
            "チャットモードの切り替え",
            "チャットの表示をカスタマイズ",
            "設定でチャットモード",
            "チャットモード",
            "チャットの表示",
            "customize chat",
            "chat mode switching",
            "chat display in settings",
            "all 3 chat modes"
    };

    private static final Map<View, Boolean> SETTINGS_BUTTONS =
            Collections.synchronizedMap(new WeakHashMap<View, Boolean>());

    private static final ThreadLocal<WeakReference<View>> LAST_POPUP_ANCHOR =
            new ThreadLocal<WeakReference<View>>();

    private static final ThreadLocal<WeakReference<Object>> LAST_WINDOW_MANAGER =
            new ThreadLocal<WeakReference<Object>>();

    private TwitchStreamUi() {
    }

    /** Registers a player overlay's settings_button so tooltips anchored to it are recognized immediately. */
    public static void registerSettingsButton(View settingsButton) {
        if (settingsButton != null) {
            SETTINGS_BUTTONS.put(settingsButton, Boolean.TRUE);
        }
    }

    // -------------------------------------------------------------------------
    // Share button
    // -------------------------------------------------------------------------

    public static boolean isHideShareEnabled() {
        return TwitchSettings.isHideShareButtonEnabled();
    }

    public static boolean shareButtonVisible(boolean original) {
        return original && !TwitchSettings.isHideShareButtonEnabled();
    }

    public static void hideShareButton(View view) {
        if (view != null && TwitchSettings.isHideShareButtonEnabled()) {
            view.setVisibility(View.GONE);
        }
    }

    // -------------------------------------------------------------------------
    // Clip button
    // -------------------------------------------------------------------------

    public static boolean clipButtonVisible(boolean original) {
        return original && !TwitchSettings.isHideClipButtonEnabled();
    }

    // -------------------------------------------------------------------------
    // Cast button (Chromecast / MediaRouteButton)
    // -------------------------------------------------------------------------

    public static int castVisibility(int visibility) {
        return TwitchSettings.isHideCastButtonEnabled() ? View.GONE : visibility;
    }

    public static void hideCastButton(View view) {
        if (view != null && TwitchSettings.isHideCastButtonEnabled()) {
            view.setVisibility(View.GONE);
        }
    }

    // -------------------------------------------------------------------------
    // Content label ("Intended for certain audiences") & mature warning
    // -------------------------------------------------------------------------

    public static boolean isHideContentLabelEnabled() {
        return TwitchSettings.isHideContentLabelEnabled();
    }

    public static boolean hideContentLabel(View view) {
        if (!TwitchSettings.isHideContentLabelEnabled()) return false;
        if (view != null) {
            view.setVisibility(View.GONE);
        }
        return true;
    }

    // -------------------------------------------------------------------------
    // Stream promotions (Subscribe / Gift a Sub / Upgrade / Turbo)
    // -------------------------------------------------------------------------

    public static boolean isHidePromotionsEnabled() {
        return TwitchSettings.isHidePromotionsEnabled();
    }

    public static boolean promotionVisible(boolean original) {
        return original && !TwitchSettings.isHidePromotionsEnabled();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Enum<?> subscriptionButtons(Enum<?> state) {
        if (state == null || !TwitchSettings.isHidePromotionsEnabled()) return state;
        String name = state.name();
        if ("DISABLED".equals(name) || "SUBSCRIBED".equals(name)) return state;
        String replacement = "GIFTING_ENABLED".equals(name) ? "SUBSCRIBED" : "DISABLED";
        try {
            return Enum.valueOf((Class<? extends Enum>) state.getDeclaringClass(), replacement);
        } catch (Throwable ignored) {
            return state;
        }
    }

    public static Object turboIngress(Object visible) {
        if (!TwitchSettings.isHidePromotionsEnabled()) return visible;
        Object hidden = turboIngressHidden();
        return hidden != null ? hidden : visible;
    }

    /** Replaced at patch time with the hidden Turbo offer state singleton. */
    private static Object turboIngressHidden() {
        return null;
    }

    // -------------------------------------------------------------------------
    // Home bottom navigation create (+) button
    // -------------------------------------------------------------------------

    public static void hideCreateButton(View view) {
        if (view == null || !TwitchSettings.isHideCreateButtonEnabled()) return;
        view.setVisibility(View.GONE);
        // The bottom navigation bar reserves its center slot with a placeholder menu item
        // (viewer_bottom_nav_create_placeholder). Remove it so the remaining four items share
        // the full width evenly instead of leaving an empty gap where the '+' button was.
        try {
            int placeholderId = view.getResources().getIdentifier(
                    "viewer_bottom_nav_create_placeholder", "id", view.getContext().getPackageName());
            if (placeholderId != 0) {
                removeCreatePlaceholder(view.getRootView(), placeholderId);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void removeCreatePlaceholder(View node, int placeholderId) {
        if (node == null) return;
        // Only the phone BottomNavigationView needs its placeholder removed. The tablet
        // NavigationRailView placeholder is already hidden by Twitch itself, and Twitch later
        // calls findItem(...).setVisible(false) on it, which would NPE if we removed it here.
        String className = node.getClass().getName();
        if (className.endsWith("BottomNavigationView")) {
            try {
                Object menu = node.getClass().getMethod("getMenu").invoke(node);
                if (menu instanceof Menu) {
                    ((Menu) menu).removeItem(placeholderId);
                }
            } catch (Throwable ignored) {
            }
        }
        if (node instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) node;
            for (int i = 0; i < group.getChildCount(); i++) {
                removeCreatePlaceholder(group.getChildAt(i), placeholderId);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Bits ("Get Bits" / ビッツを購入), Leaderboards (ギフトランキング), Tooltips
    // -------------------------------------------------------------------------

    public static boolean bitsVisible(boolean original) {
        return original && !TwitchSettings.isHideBitsEnabled();
    }

    public static boolean leaderboardEnabled(boolean original) {
        return original && !TwitchSettings.isHideLeaderboardsEnabled();
    }

    public static boolean playerTooltipVisible(boolean original) {
        return false;
    }

    /** Bytecode hook: records the anchor/parent View passed to PopupWindow.showAsDropDown / showAtLocation. */
    public static void recordPopupAnchor(View anchor) {
        LAST_POPUP_ANCHOR.set(anchor != null ? new WeakReference<View>(anchor) : null);
    }

    /**
     * Bytecode hook: called immediately after any non-framework PopupWindow (or PopupWindow subclass)
     * showAsDropDown / showAtLocation call (including Skydoves Balloon / Twitch onboarding tooltips).
     */
    public static void onPopupShown(final PopupWindow popup) {
        WeakReference<View> anchorRef = LAST_POPUP_ANCHOR.get();
        LAST_POPUP_ANCHOR.remove();
        final View anchor = anchorRef != null ? anchorRef.get() : null;
        if (popup == null) return;
        try {
            final boolean anchoredToPlayerButton = isTooltipAnchor(anchor);
            View content = popup.getContentView();
            if (shouldDismissPopup(content, anchoredToPlayerButton)) {
                dismissPopupQuietly(popup, content);
                return;
            }
            View poster = content != null ? content : anchor;
            if (poster != null) {
                Runnable recheck = new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (!popup.isShowing()) return;
                            View c = popup.getContentView();
                            if (shouldDismissPopup(c, anchoredToPlayerButton)) {
                                dismissPopupQuietly(popup, c);
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                };
                poster.post(recheck);
                poster.postDelayed(recheck, 48L);
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean shouldDismissPopup(View content, boolean anchoredToPlayerButton) {
        if (anchoredToPlayerButton && !isInteractiveMenu(content)) {
            return true;
        }
        return content != null && !isInteractiveMenu(content) && containsTooltipText(content);
    }

    private static void dismissPopupQuietly(final PopupWindow popup, View content) {
        try {
            if (content != null) {
                content.setAlpha(0f);
                content.setVisibility(View.GONE);
            }
            popup.dismiss();
            if (content != null) {
                content.post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (popup.isShowing()) popup.dismiss();
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    /** Bytecode hook: records the WindowManager/ViewManager before addView(view, params). */
    public static void recordWindowManager(Object wm) {
        LAST_WINDOW_MANAGER.set(wm != null ? new WeakReference<Object>(wm) : null);
    }

    /**
     * Bytecode hook: called after WindowManager/ViewManager.addView(View, LayoutParams), catching
     * Jetpack Compose PopupLayout tooltips that bypass android.widget.PopupWindow.
     */
    public static void onWindowViewAdded(final View view) {
        WeakReference<Object> wmRef = LAST_WINDOW_MANAGER.get();
        LAST_WINDOW_MANAGER.remove();
        final Object wm = wmRef != null ? wmRef.get() : null;
        if (view == null) return;
        try {
            if (!isCandidateFloatingTooltipWindow(view)) return;
            if (containsTooltipText(view)) {
                removeTooltipWindowQuietly(wm, view);
                return;
            }
            Runnable recheck = new Runnable() {
                @Override
                public void run() {
                    try {
                        if (!view.isAttachedToWindow()) return;
                        if (isCandidateFloatingTooltipWindow(view) && containsTooltipText(view)) {
                            removeTooltipWindowQuietly(wm, view);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            };
            view.post(recheck);
            view.postDelayed(recheck, 48L);
        } catch (Throwable ignored) {
        }
    }

    private static boolean isCandidateFloatingTooltipWindow(View view) {
        String cls = view.getClass().getName();
        if (cls.contains("DecorView")) return false;
        if (isInteractiveMenu(view)) return false;
        if (cls.contains("PopupLayout") || cls.contains("Balloon") || cls.contains("Tooltip")) {
            return true;
        }
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp instanceof WindowManager.LayoutParams) {
            WindowManager.LayoutParams wlp = (WindowManager.LayoutParams) lp;
            boolean isSubPanel = wlp.type >= WindowManager.LayoutParams.FIRST_SUB_WINDOW
                    && wlp.type <= WindowManager.LayoutParams.LAST_SUB_WINDOW;
            boolean notFocusable = (wlp.flags & WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE) != 0;
            return isSubPanel && notFocusable;
        }
        return false;
    }

    private static void removeTooltipWindowQuietly(Object wm, View view) {
        try {
            view.setAlpha(0f);
            view.setVisibility(View.GONE);
            if (wm instanceof WindowManager) {
                ((WindowManager) wm).removeViewImmediate(view);
            } else if (wm instanceof ViewManager) {
                ((ViewManager) wm).removeView(view);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Dismisses Twitch's floating "Customize chat mode switching and chat display in Settings"
     * tooltip bubble if rendered inside the activity window, without ever touching player
     * control buttons (such as settings_button) or using restricted hidden APIs.
     */
    public static void dismissChatModeTooltips(View anchor) {
        if (anchor == null) return;
        try {
            View activityDecor = anchor.getRootView();
            if (activityDecor != null) {
                hideTooltipSafelyInTree(activityDecor, activityDecor);
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isTooltipAnchor(View anchor) {
        if (anchor == null) return false;
        View cur = anchor;
        for (int depth = 0; cur != null && depth < 2; depth++) {
            if (SETTINGS_BUTTONS.containsKey(cur)) return true;
            int id = cur.getId();
            if (id != View.NO_ID && id != 0) {
                try {
                    String name = cur.getResources().getResourceEntryName(id);
                    if (name != null) {
                        String lower = name.toLowerCase(Locale.ROOT);
                        if (lower.equals("settings_button")
                                || lower.contains("chat_mode")
                                || lower.contains("chat_visibility")) {
                            return true;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            ViewParent p = cur.getParent();
            cur = (p instanceof View) ? (View) p : null;
        }
        return false;
    }

    private static boolean isInteractiveMenu(View v) {
        if (v == null) return false;
        return hasInteractiveMenuNodes(v, new int[]{0});
    }

    private static boolean hasInteractiveMenuNodes(View v, int[] clickableCount) {
        if (v == null) return false;
        if (v instanceof EditText || v instanceof ScrollView) return true;
        String cls = v.getClass().getName();
        if (cls.contains("RecyclerView") || cls.contains("ListView") || cls.contains("WebView")) {
            return true;
        }
        if (v.isClickable()) {
            clickableCount[0]++;
            if (clickableCount[0] >= 2) return true;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                if (hasInteractiveMenuNodes(g.getChildAt(i), clickableCount)) return true;
            }
        }
        return false;
    }

    private static boolean matchesTooltipText(CharSequence cs) {
        if (cs == null || cs.length() == 0) return false;
        String lower = cs.toString().toLowerCase(Locale.ROOT);
        for (String kw : TOOLTIP_KEYWORDS) {
            if (lower.contains(kw)) return true;
        }
        return false;
    }

    private static boolean containsTooltipText(View v) {
        if (v == null) return false;
        if (matchesTooltipText(v.getContentDescription())) return true;
        if (v instanceof TextView && !(v instanceof EditText)) {
            if (matchesTooltipText(((TextView) v).getText())) return true;
        }
        String cls = v.getClass().getName();
        if (cls.contains("Compose") || cls.contains("PopupLayout")) {
            if (containsAccessibilitySemanticsTooltip(v)) return true;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                if (containsTooltipText(g.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private static boolean containsAccessibilitySemanticsTooltip(View v) {
        try {
            AccessibilityNodeProvider provider = v.getAccessibilityNodeProvider();
            if (provider != null) {
                AccessibilityNodeInfo root = provider.createAccessibilityNodeInfo(AccessibilityNodeProvider.HOST_VIEW_ID);
                if (inspectNodeInfo(root, 0)) return true;
            }
            AccessibilityNodeInfo info = v.createAccessibilityNodeInfo();
            if (inspectNodeInfo(info, 0)) return true;
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static boolean inspectNodeInfo(AccessibilityNodeInfo info, int depth) {
        if (info == null || depth > 5) return false;
        if (matchesTooltipText(info.getText()) || matchesTooltipText(info.getContentDescription())) {
            return true;
        }
        int count = Math.min(info.getChildCount(), 16);
        for (int i = 0; i < count; i++) {
            try {
                if (inspectNodeInfo(info.getChild(i), depth + 1)) return true;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private static boolean containsClickableIcon(View v) {
        if (v instanceof ImageView && v.isClickable()) return true;
        if (SETTINGS_BUTTONS.containsKey(v)) return true;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                if (containsClickableIcon(g.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private static boolean isTooltipDismissSkipContainer(View v) {
        if (v instanceof EditText || v instanceof ScrollView) return true;
        String cls = v.getClass().getName();
        return cls.contains("RecyclerView") || cls.contains("ListView")
                || cls.contains("WebView") || cls.contains("Compose");
    }

    private static void hideTooltipSafelyInTree(View cur, View root) {
        if (cur == null || cur.getVisibility() != View.VISIBLE) return;
        // Never walk into chat lists, settings lists, or Compose trees: regular messages/rows can
        // mention tooltip keywords and must not be hidden as tooltips.
        if (isTooltipDismissSkipContainer(cur)) return;
        boolean matchedSelf = matchesTooltipText(cur.getContentDescription())
                || (cur instanceof TextView && !(cur instanceof EditText)
                && matchesTooltipText(((TextView) cur).getText()));
        if (matchedSelf && !containsClickableIcon(cur) && !isInteractiveMenu(cur)) {
            View target = cur;
            ViewParent p = cur.getParent();
            int depth = 0;
            while (p instanceof ViewGroup && p != root && depth < 3) {
                ViewGroup g = (ViewGroup) p;
                if (containsClickableIcon(g) || g.getChildCount() > 3) {
                    break;
                }
                target = g;
                p = g.getParent();
                depth++;
            }
            target.setVisibility(View.GONE);
            target.setAlpha(0f);
            return;
        }
        if (cur instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) cur;
            for (int i = 0; i < g.getChildCount(); i++) {
                hideTooltipSafelyInTree(g.getChildAt(i), root);
            }
        }
    }
}
