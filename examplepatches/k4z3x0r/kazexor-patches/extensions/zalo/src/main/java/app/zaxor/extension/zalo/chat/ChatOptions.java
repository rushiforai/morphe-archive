/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.inputmethod.InputMethodManager;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/** Simple on/off chat options read by the chat patches. */
public final class ChatOptions {
    private ChatOptions() { }

    /** Zalo SendTypingUseCase request type for text typing. */
    public static final int TYPING_EVENT_TEXT = 0;
    /** Zalo SendTypingUseCase request type for voice recording ("Recording voice..."). */
    public static final int TYPING_EVENT_VOICE = 2;

    private static float lastChatTouchDownX = Float.NaN;
    private static float lastChatTouchDownY = Float.NaN;
    private static boolean hidKeyboardThisDrag;

    public static boolean isTypingHidden(Context context) {
        boolean globalHidden = ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_TYPING, false);
        return PerChatStealthRules.resolveForActiveChat(context, globalHidden);
    }

    public static boolean isVoiceRecordingHidden(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_VOICE_RECORDING, false);
    }

    /** Returns true when outgoing typing/recording activity of {@code eventType} should be suppressed. */
    public static boolean shouldHideTypingEvent(Context context, int eventType) {
        return shouldHideTypingEvent(eventType, isTypingHidden(context), isVoiceRecordingHidden(context));
    }

    /** Pure decision helper for unit tests. */
    public static boolean shouldHideTypingEvent(int eventType, boolean hideTextTyping, boolean hideVoiceRecording) {
        if (eventType == TYPING_EVENT_TEXT) return hideTextTyping;
        if (eventType == TYPING_EVENT_VOICE) return hideVoiceRecording;
        return false;
    }

    public static boolean isKeepScreenOnEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.KEEP_SCREEN_ON_IN_CHAT, false);
    }

    /** Applies the "Keep screen on in chat" preference to the ChatView root view (auto-cleared on detach). */
    public static void applyKeepScreenOn(View root) {
        if (root == null) return;
        root.setKeepScreenOn(isKeepScreenOnEnabled(root.getContext()));
    }

    public static boolean isReadReceiptsHidden(Context context) {
        boolean globalHidden = ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_READ_RECEIPTS, false);
        return PerChatStealthRules.resolveForActiveChat(context, globalHidden);
    }

    public static boolean isMarkAsReadButtonShown(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.SHOW_MARK_AS_READ_BUTTON, false);
    }

    /** Opt-in 1-tap Quick "Hide Seen" toggle button right inside the Chat Header toolbar; default off. */
    public static boolean isQuickSeenToggleShown(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.SHOW_QUICK_SEEN_TOGGLE, false);
    }

    /** Flips {@link ZaxorPrefs#HIDE_READ_RECEIPTS} live and returns the new stealth state. */
    public static boolean toggleReadReceiptsHidden(Context context) {
        if (context == null) return false;
        boolean next = !ZaxorPrefs.rawBool(context, ZaxorPrefs.HIDE_READ_RECEIPTS, false);
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.HIDE_READ_RECEIPTS, next).apply();
        return next;
    }

    public static boolean isDeliveryReceiptsHidden(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_DELIVERY_RECEIPTS, false);
    }

    /** "Text formatting toolbar": shows the Aa button and sends toolbar styles as rich text. */
    public static boolean isRichTextEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.RICH_TEXT, false);
    }

    public static final String PHOTO_QUALITY_ORIGINAL = "original";
    public static final String PHOTO_QUALITY_HD = "hd";
    public static final String PHOTO_QUALITY_DEFAULT = "default";

    /** Normalizes stored default photo quality preference ("original", "hd", "default"). */
    public static String normalizePhotoQualityMode(String raw, boolean legacyOriginalEnabled) {
        if (raw == null || raw.trim().isEmpty()) {
            return legacyOriginalEnabled ? PHOTO_QUALITY_ORIGINAL : PHOTO_QUALITY_DEFAULT;
        }
        String lower = raw.trim().toLowerCase(java.util.Locale.ROOT);
        if (PHOTO_QUALITY_ORIGINAL.equals(lower) || PHOTO_QUALITY_HD.equals(lower) || PHOTO_QUALITY_DEFAULT.equals(lower)) {
            return lower;
        }
        return legacyOriginalEnabled ? PHOTO_QUALITY_ORIGINAL : PHOTO_QUALITY_DEFAULT;
    }

    public static String photoQualityMode(Context context) {
        String adaptive = app.zaxor.extension.zalo.settings.LocalPolicy.quality(context);
        if (adaptive != null) return adaptive;
        if (context == null) return PHOTO_QUALITY_ORIGINAL;
        String stored = ZaxorPrefs.of(context).getString(ZaxorPrefs.DEFAULT_PHOTO_QUALITY, null);
        boolean legacy = ZaxorPrefs.bool(context, ZaxorPrefs.SEND_ORIGINAL_PHOTOS, true);
        return normalizePhotoQualityMode(stored, legacy);
    }

    public static void setPhotoQualityMode(Context context, String mode) {
        if (context == null) return;
        String normalized = normalizePhotoQualityMode(mode, true);
        ZaxorPrefs.of(context).edit()
            .putString(ZaxorPrefs.DEFAULT_PHOTO_QUALITY, normalized)
            .putBoolean(ZaxorPrefs.SEND_ORIGINAL_PHOTOS, PHOTO_QUALITY_ORIGINAL.equals(normalized))
            .apply();
    }

    /** Unlock and select native original photo quality by default; default on. */
    public static boolean isOriginalPhotoQualityEnabled() {
        Context context = ZaloEnv.appContext(Patch.SEND_PHOTOS_IN_ORIGINAL_QUALITY);
        return PHOTO_QUALITY_ORIGINAL.equals(photoQualityMode(context));
    }

    /** Keeps manual Original photo entitlement unlocked when user chooses either Original or Always HD. */
    public static boolean isOriginalOrHdPhotoEnabled() {
        Context context = ZaloEnv.appContext(Patch.SEND_PHOTOS_IN_ORIGINAL_QUALITY);
        String mode = photoQualityMode(context);
        return PHOTO_QUALITY_ORIGINAL.equals(mode) || PHOTO_QUALITY_HD.equals(mode);
    }

    /** Select HD photo quality by default when mode is HD or Original. */
    public static boolean isHdPhotoDefaultEnabled() {
        Context context = ZaloEnv.appContext(Patch.SEND_PHOTOS_IN_ORIGINAL_QUALITY);
        String mode = photoQualityMode(context);
        return PHOTO_QUALITY_HD.equals(mode) || PHOTO_QUALITY_ORIGINAL.equals(mode);
    }

    /** Upgrades ShareView's incoming original photo flag when mode is Original. */
    public static boolean preferOriginalPhotoFlag(boolean original) {
        return preferOriginalPhotoFlag(original, isOriginalPhotoQualityEnabled());
    }

    /** Upgrades ShareView's incoming HD photo flag when mode is HD or Original. */
    public static boolean preferHdPhotoFlag(boolean hd) {
        return preferOriginalPhotoFlag(hd, isHdPhotoDefaultEnabled());
    }

    /** Pure helper for unit tests. */
    public static boolean preferOriginalPhotoFlag(boolean original, boolean enabled) {
        return enabled || original;
    }

    /** Returns true when an in-app camera capture sent to chat should be forced to original quality. */
    public static boolean shouldForceOriginalCameraPhoto(String source) {
        return shouldForceOriginalCameraPhoto(source, isOriginalPhotoQualityEnabled());
    }

    /** Returns true when an in-app camera capture sent to chat should be forced to HD quality. */
    public static boolean shouldForceHdCameraPhoto(String source) {
        return shouldForceOriginalCameraPhoto(source, isHdPhotoDefaultEnabled());
    }

    /** Pure helper for unit tests. */
    public static boolean shouldForceOriginalCameraPhoto(String source, boolean enabled) {
        return enabled && "chat_send".equals(source);
    }

    /** Returns true when a clipboard-pasted photo (src == 50) should be forced to original quality. */
    public static boolean shouldForceOriginalClipboardPhoto(int src) {
        return shouldForceOriginalClipboardPhoto(src, isOriginalPhotoQualityEnabled());
    }

    /** Returns true when a clipboard-pasted photo (src == 50) should be forced to HD quality. */
    public static boolean shouldForceHdClipboardPhoto(int src) {
        return shouldForceOriginalClipboardPhoto(src, isHdPhotoDefaultEnabled());
    }

    /** Pure helper for unit tests. */
    public static boolean shouldForceOriginalClipboardPhoto(int src, boolean enabled) {
        return enabled && src == 50;
    }

    /** Auto-hide the soft keyboard when scrolling the chat message list; opt-in default off. */
    public static boolean isAutoHideKeyboardEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.AUTO_HIDE_KEYBOARD, false);
    }

    /** Pure vertical-drag threshold decision helper for unit tests (filters horizontal swipe-to-reply). */
    public static boolean shouldHideKeyboardForDrag(int actionMasked, float downX, float downY,
            float currentX, float currentY, int touchSlop) {
        if (actionMasked != MotionEvent.ACTION_MOVE || Float.isNaN(downY)) return false;
        int threshold = Math.max(16, touchSlop);
        float dy = Math.abs(currentY - downY);
        float dx = Float.isNaN(downX) ? 0f : Math.abs(currentX - downX);
        return dy >= threshold && dy > dx * 1.5f;
    }

    /** Hooked at entry of {@code SwipeItemListView.onInterceptTouchEvent} and {@code onTouchEvent}. */
    public static void onChatListTouch(View listView, MotionEvent event) {
        try {
            if (listView == null || event == null) return;
            Context context = listView.getContext();
            if (!isAutoHideKeyboardEnabled(context)) return;
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                lastChatTouchDownX = event.getX();
                lastChatTouchDownY = event.getY();
                hidKeyboardThisDrag = false;
                return;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                lastChatTouchDownX = Float.NaN;
                lastChatTouchDownY = Float.NaN;
                hidKeyboardThisDrag = false;
                return;
            }
            if (!hidKeyboardThisDrag && action == MotionEvent.ACTION_MOVE) {
                int slop = ViewConfiguration.get(context).getScaledTouchSlop();
                if (shouldHideKeyboardForDrag(action, lastChatTouchDownX, lastChatTouchDownY,
                        event.getX(), event.getY(), slop)) {
                    hidKeyboardThisDrag = true;
                    InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null && listView.getWindowToken() != null) {
                        imm.hideSoftInputFromWindow(listView.getWindowToken(), 0);
                    }
                }
            }
        } catch (Throwable ignored) { }
    }
}
