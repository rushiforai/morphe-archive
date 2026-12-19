package app.dabrogost.extension.twitch.ui;

import android.view.View;
import android.view.ViewGroup;

import app.dabrogost.extension.twitch.chat.ChatFeaturesConfig;
import app.dabrogost.extension.twitch.chat.ChatFeaturesHooks;
import app.dabrogost.extension.twitch.emotes.EmoteCardLabelOverlay;
import app.dabrogost.extension.twitch.emotes.ThirdPartyEmoteConfig;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Reflection-free UI filters for Twitch's Compose button rows above chat and React Native
 * Fabric player overlay controls.
 *
 * <p>The {@code shouldKeep*} and {@code isHideRn*} predicates have their bytecode bodies replaced
 * at patch time by their respective Morphe patches.
 */
public final class UiFilterHelpers {
    private static final WeakHashMap<View, View.OnLayoutChangeListener> HIDDEN_RN_VIEWS =
            new WeakHashMap<>();

    private static volatile boolean pointerEventsResolved;
    private static volatile Class<?> pointerEventsClass;
    private static volatile Object pointerEventsNone;
    private static volatile Object pointerEventsAuto;
    private static final ConcurrentHashMap<Class<?>, Object> SET_POINTER_EVENTS_METHODS =
            new ConcurrentHashMap<>();
    private static final Object NO_METHOD_SENTINEL = new Object();

    private UiFilterHelpers() {
    }

    public static ArrayList<Object> filterMetadataButtons(ArrayList<?> buttons) {
        if (buttons == null || buttons.isEmpty()) {
            return new ArrayList<>();
        }
        ArrayList<Object> kept = new ArrayList<>(buttons.size());
        for (int i = 0; i < buttons.size(); i++) {
            Object item = buttons.get(i);
            if (item != null && shouldKeepMetadataButton(item)) {
                kept.add(item);
            }
        }
        return kept;
    }

    public static List<Object> filterChatHeaderButtons(List<?> buttons) {
        if (buttons == null || buttons.isEmpty()) {
            return Collections.emptyList();
        }
        ArrayList<Object> kept = new ArrayList<>(buttons.size());
        for (int i = 0; i < buttons.size(); i++) {
            Object item = buttons.get(i);
            if (item != null && shouldKeepChatHeaderButton(item)) {
                kept.add(item);
            }
        }
        return kept;
    }

    public static boolean shouldKeepMetadataButton(Object button) {
        return true;
    }

    public static boolean shouldKeepChatHeaderButton(Object button) {
        return true;
    }

    public static boolean isHideRnCastButtonEnabled() {
        return false;
    }

    public static boolean isHideRnShareButtonEnabled() {
        return false;
    }

    public static boolean isHideRnCreateClipButtonEnabled() {
        return false;
    }

    public static boolean isHideRnRecapsShelfEnabled() {
        return false;
    }

    public static boolean isHideRnHypeTrainEnabled() {
        return false;
    }

    public static boolean isHideRnChatHeaderSubControlsEnabled() {
        return false;
    }

    public static boolean isHideRnBitsButtonEnabled() {
        return false;
    }

    public static boolean isHideRnProfileTurboEnabled() {
        return false;
    }

    public static boolean isShowRnProxyStatusEnabled() {
        return false;
    }

    public static boolean isShowProxyStatusWhenDisabledEnabled() {
        return true;
    }

    public static boolean shouldHideRnTestId(String testId) {
        return shouldHideRnTestId(
                testId,
                isHideRnCastButtonEnabled(),
                isHideRnShareButtonEnabled(),
                isHideRnCreateClipButtonEnabled(),
                isHideRnRecapsShelfEnabled(),
                isHideRnHypeTrainEnabled(),
                isHideRnChatHeaderSubControlsEnabled(),
                isHideRnBitsButtonEnabled(),
                isHideRnProfileTurboEnabled()
        );
    }

    public static boolean shouldHideRnTestId(
            String testId,
            boolean hideCast,
            boolean hideShare,
            boolean hideClip
    ) {
        return shouldHideRnTestId(testId, hideCast, hideShare, hideClip, false, false, false, false);
    }

    public static boolean shouldHideRnTestId(
            String testId,
            boolean hideCast,
            boolean hideShare,
            boolean hideClip,
            boolean hideRecapsShelf
    ) {
        return shouldHideRnTestId(testId, hideCast, hideShare, hideClip, hideRecapsShelf, false, false, false);
    }

    public static boolean shouldHideRnTestId(
            String testId,
            boolean hideCast,
            boolean hideShare,
            boolean hideClip,
            boolean hideRecapsShelf,
            boolean hideHypeTrain
    ) {
        return shouldHideRnTestId(
                testId, hideCast, hideShare, hideClip, hideRecapsShelf, hideHypeTrain, false, false);
    }

    public static boolean shouldHideRnTestId(
            String testId,
            boolean hideCast,
            boolean hideShare,
            boolean hideClip,
            boolean hideRecapsShelf,
            boolean hideHypeTrain,
            boolean hideChatHeaderSubControls,
            boolean hideBitsButton
    ) {
        return shouldHideRnTestId(
                testId,
                hideCast,
                hideShare,
                hideClip,
                hideRecapsShelf,
                hideHypeTrain,
                hideChatHeaderSubControls,
                hideBitsButton,
                false
        );
    }

    public static boolean shouldHideRnTestId(
            String testId,
            boolean hideCast,
            boolean hideShare,
            boolean hideClip,
            boolean hideRecapsShelf,
            boolean hideHypeTrain,
            boolean hideChatHeaderSubControls,
            boolean hideBitsButton,
            boolean hideProfileTurbo
    ) {
        if (testId == null || testId.isEmpty()) {
            return false;
        }
        if (hideCast && ("player-controls-cast".equals(testId)
                || "skyline-controls-overlay-cast".equals(testId)
                || testId.endsWith("-controls-cast")
                || testId.endsWith("-controls-overlay-cast"))) {
            return true;
        }
        if (hideShare && ("player-controls-share".equals(testId)
                || "skyline-controls-overlay-share".equals(testId)
                || testId.endsWith("-controls-share")
                || testId.endsWith("-controls-overlay-share"))) {
            return true;
        }
        if (hideClip && ("theatre-clip-button".equals(testId)
                || "theatre-clip-button-overlay-region".equals(testId)
                || "player-controls-clips".equals(testId))) {
            return true;
        }
        if (hideRecapsShelf && ("feed-recaps-shelf-absorb".equals(testId)
                || "feed-recaps-shelf".equals(testId)
                || "feed-recaps-shelf-ftue".equals(testId))) {
            return true;
        }
        if (hideHypeTrain && ("skyline-hype-train".equals(testId)
                || "hype-train-overlay".equals(testId)
                || "hype-train-callout".equals(testId))) {
            return true;
        }
        if (hideChatHeaderSubControls && ("gift-button".equals(testId)
                || "subscribe-button".equals(testId)
                || "upgrade-sub-button".equals(testId)
                || "column-chat-overlay-gift".equals(testId)
                || "column-chat-overlay-subscribe".equals(testId)
                || "column-chat-overlay-upgrade".equals(testId))) {
            return true;
        }
        if (hideBitsButton && ("chat-tray-button-bits".equals(testId)
                || testId.endsWith("-tray-button-bits"))) {
            return true;
        }
        if (hideProfileTurbo && "channel-profile-turbo-button".equals(testId)) {
            return true;
        }
        return false;
    }

    /**
     * Hooked from {@code com.facebook.react.uimanager.BaseViewManager.setTestId(View, String)} to
     * hide targeted React Native player overlay buttons (Cast, Share, Create Clip) and cleanly
     * restore recycled views if reassigned a different {@code testID}.
     */
    public static void onRnViewTestId(View view, String testId) {
        if (view == null) {
            return;
        }
        if (isShowRnProxyStatusEnabled()) {
            ProxyStatusOverlayBadge.onRnViewTestId(view, testId);
        }
        if (ThirdPartyEmoteConfig.isPatchEnabled()) {
            EmoteCardLabelOverlay.onRnViewTestId(view, testId);
        }
        if (ChatFeaturesConfig.isAnyChatFeaturePatchEnabled()) {
            ChatFeaturesHooks.onRnViewTestId(view, testId);
        }
        if (shouldHideRnTestId(testId)) {
            applyHiddenState(view);
            synchronized (HIDDEN_RN_VIEWS) {
                if (!HIDDEN_RN_VIEWS.containsKey(view)) {
                    View.OnLayoutChangeListener guard = (v, l, t, r, b, ol, ot, or_, ob) -> {
                        if (v.getVisibility() != View.GONE) {
                            v.setVisibility(View.GONE);
                        }
                        if (v.getAlpha() != 0f) {
                            v.setAlpha(0f);
                        }
                        if (v.isEnabled()) {
                            v.setEnabled(false);
                        }
                        setReactPointerEventsRecursive(v, true, 0);
                    };
                    HIDDEN_RN_VIEWS.put(view, guard);
                    view.addOnLayoutChangeListener(guard);
                }
            }
            // Re-enforce after Fabric finishes applying any remaining props in the same mount batch.
            view.post(() -> {
                boolean stillHidden;
                synchronized (HIDDEN_RN_VIEWS) {
                    stillHidden = HIDDEN_RN_VIEWS.containsKey(view);
                }
                if (stillHidden) {
                    applyHiddenState(view);
                }
            });
            return;
        }

        View.OnLayoutChangeListener existing;
        synchronized (HIDDEN_RN_VIEWS) {
            existing = HIDDEN_RN_VIEWS.remove(view);
        }
        if (existing != null) {
            view.removeOnLayoutChangeListener(existing);
            restoreVisibleState(view);
        }
    }

    private static void applyHiddenState(View view) {
        view.setVisibility(View.GONE);
        view.setAlpha(0f);
        view.setClickable(false);
        view.setFocusable(false);
        view.setEnabled(false);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        setReactPointerEventsRecursive(view, true, 0);
    }

    private static void restoreVisibleState(View view) {
        view.setVisibility(View.VISIBLE);
        view.setAlpha(1f);
        view.setClickable(true);
        view.setEnabled(true);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        setReactPointerEventsRecursive(view, false, 0);
    }

    /**
     * React Native Fabric's {@code TouchTargetHelper} ignores {@link View#GONE} and
     * {@link View#isClickable()} when hit-testing; it relies on {@link View#isEnabled()} and
     * {@code PointerEvents.NONE}. Disabling both on the hidden view and its descendants ensures
     * hidden overlay buttons (Cast, Share, Clip) cannot intercept taps as ghost touch targets.
     */
    private static void setReactPointerEventsRecursive(View view, boolean none, int depth) {
        if (view == null || depth > 4) {
            return;
        }
        if (depth > 0) {
            view.setEnabled(!none);
            if (none) {
                view.setClickable(false);
                view.setFocusable(false);
            }
        }
        applyReactPointerEvents(view, none);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) {
                setReactPointerEventsRecursive(group.getChildAt(i), none, depth + 1);
            }
        }
    }

    private static void applyReactPointerEvents(View view, boolean none) {
        try {
            ensurePointerEventsLoaded();
            Class<?> peCls = pointerEventsClass;
            Object targetValue = none ? pointerEventsNone : pointerEventsAuto;
            if (peCls == null || targetValue == null) {
                return;
            }
            Class<?> viewCls = view.getClass();
            Object cached = SET_POINTER_EVENTS_METHODS.get(viewCls);
            if (cached == null) {
                try {
                    Method m = viewCls.getMethod("setPointerEvents", peCls);
                    SET_POINTER_EVENTS_METHODS.put(viewCls, m);
                    cached = m;
                } catch (NoSuchMethodException ignored) {
                    SET_POINTER_EVENTS_METHODS.put(viewCls, NO_METHOD_SENTINEL);
                    cached = NO_METHOD_SENTINEL;
                }
            }
            if (cached instanceof Method) {
                ((Method) cached).invoke(view, targetValue);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void ensurePointerEventsLoaded() {
        if (pointerEventsResolved) {
            return;
        }
        pointerEventsResolved = true;
        try {
            Class<?> cls = Class.forName("com.facebook.react.uimanager.PointerEvents");
            pointerEventsClass = cls;
            pointerEventsNone = cls.getField("NONE").get(null);
            pointerEventsAuto = cls.getField("AUTO").get(null);
        } catch (Throwable ignored) {
        }
    }
}
