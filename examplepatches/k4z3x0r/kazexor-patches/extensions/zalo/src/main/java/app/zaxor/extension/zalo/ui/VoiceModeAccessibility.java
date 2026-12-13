/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/ui/VoiceModeAccessibility.java
// Java 8 / Android API 26+ / Clean-room TalkBack & >=48dp TouchDelegate enhancement for Zalo voice/STT mode switcher (ZALO-05)

package app.zaxor.extension.zalo.ui;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Rect;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.TouchDelegate;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityNodeInfo;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.ZaloEnv;

import java.util.Locale;
import java.util.WeakHashMap;

/**
 * Improves screen-reader (TalkBack) discoverability and touch target size (>= 48dp) on Zalo's
 * chat voice-message / voice-to-text mode switcher and VoiceBoard controls without altering any
 * visual layout for sighted users (addresses community accessibility report ZALO-05).
 */
public final class VoiceModeAccessibility {

    private static final int MIN_TARGET_DP = 48;
    private static final int TAG_ENHANCED_KEY = 0x7E4E5A71;
    private static final String TAG_ENHANCED = "zaxor_voice_a11y_enhanced";
    private static final WeakHashMap<View, ViewTreeObserver.OnGlobalLayoutListener> WATCHED_ROOTS =
            new WeakHashMap<>();

    private VoiceModeAccessibility() {
    }

    /** Semantic role inferred purely from view resource entry names and class names (zero hex IDs). */
    public enum VoiceControlRole {
        NONE,
        OPEN_VOICE_PANEL,
        SWITCH_VOICE_OR_STT_MODE,
        VOICE_TO_TEXT_MODE,
        VOICE_MESSAGE_MODE,
        RECORD_VOICE,
        SEND_VOICE,
        CANCEL_VOICE
    }

    /** Pure-JVM classifier so unit tests can verify TalkBack label resolution without Android mocks. */
    public static VoiceControlRole classifyControl(String resEntryName, String classSimpleName, boolean insideVoiceBoard) {
        String r = resEntryName == null ? "" : resEntryName.toLowerCase(Locale.ROOT);
        String c = classSimpleName == null ? "" : classSimpleName.toLowerCase(Locale.ROOT);

        if (r.contains("btn_show_voice") || r.contains("chat_input_btn_voice")) {
            return VoiceControlRole.OPEN_VOICE_PANEL;
        }
        if (r.contains("voice_to_text") || r.contains("speech_to_text") || r.contains("dictat")
                || r.contains("stt_mode") || r.contains("btn_stt") || r.contains("tab_stt")) {
            return VoiceControlRole.VOICE_TO_TEXT_MODE;
        }
        if (r.contains("voice_message_mode") || r.contains("audio_record_mode") || r.contains("tab_voice_record")
                || r.contains("btn_voice_record_mode") || r.contains("switch_to_voice")) {
            return VoiceControlRole.VOICE_MESSAGE_MODE;
        }
        if (r.contains("voice_mode") || r.contains("switch_voice") || r.contains("toggle_voice")
                || r.contains("mode_switch") || (insideVoiceBoard && (r.contains("switch") || r.contains("mode") || r.contains("tab")))) {
            return VoiceControlRole.SWITCH_VOICE_OR_STT_MODE;
        }
        if (insideVoiceBoard) {
            if (r.contains("cancel") || r.contains("delete") || r.contains("trash") || r.contains("close")) {
                return VoiceControlRole.CANCEL_VOICE;
            }
            if (r.contains("send") || r.contains("done") || r.contains("confirm")) {
                return VoiceControlRole.SEND_VOICE;
            }
            if (r.contains("record") || r.contains("mic") || c.contains("record")) {
                return VoiceControlRole.RECORD_VOICE;
            }
        }
        return VoiceControlRole.NONE;
    }

    /** Pure-JVM bilingual TalkBack label generator. */
    public static String labelForRole(VoiceControlRole role, boolean vietnamese) {
        if (role == null) return "";
        switch (role) {
            case OPEN_VOICE_PANEL:
                return vietnamese
                        ? "Mở bảng tin nhắn thoại và chuyển giọng nói thành văn bản"
                        : "Open voice message and voice-to-text panel";
            case VOICE_MESSAGE_MODE:
                return vietnamese
                        ? "Chuyển sang chế độ gửi tin nhắn thoại"
                        : "Switch to voice message recording mode";
            case VOICE_TO_TEXT_MODE:
                return vietnamese
                        ? "Chuyển sang chế độ giọng nói thành văn bản"
                        : "Switch to voice-to-text dictation mode";
            case SWITCH_VOICE_OR_STT_MODE:
                return vietnamese
                        ? "Đổi chế độ tin nhắn thoại và giọng nói thành văn bản"
                        : "Switch between voice message and voice-to-text mode";
            case RECORD_VOICE:
                return vietnamese
                        ? "Ghi âm tin nhắn thoại"
                        : "Record voice message";
            case SEND_VOICE:
                return vietnamese
                        ? "Gửi tin nhắn thoại"
                        : "Send voice message";
            case CANCEL_VOICE:
                return vietnamese
                        ? "Hủy ghi âm tin nhắn thoại"
                        : "Cancel voice recording";
            default:
                return "";
        }
    }

    /** Computes an expanded >= minTargetPx hit rect centered on the original child bounds inside parent. */
    public static Rect computeExpandedHitRect(Rect childBounds, int minTargetPx, int parentWidth, int parentHeight) {
        int left = childBounds.left;
        int top = childBounds.top;
        int right = childBounds.right;
        int bottom = childBounds.bottom;
        int w = right - left;
        int h = bottom - top;
        if (w < minTargetPx) {
            int pad = (minTargetPx - w + 1) / 2;
            left = Math.max(0, left - pad);
            right = parentWidth > 0 ? Math.min(parentWidth, right + pad) : (right + pad);
        }
        if (h < minTargetPx) {
            int pad = (minTargetPx - h + 1) / 2;
            top = Math.max(0, top - pad);
            bottom = parentHeight > 0 ? Math.min(parentHeight, bottom + pad) : (bottom + pad);
        }
        return new Rect(left, top, right, bottom);
    }

    public static void attachToActivity(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        attachToRoot(activity.getWindow().getDecorView());
    }

    public static void attachToRoot(final View root) {
        if (root == null) return;
        try {
            synchronized (WATCHED_ROOTS) {
                if (!WATCHED_ROOTS.containsKey(root)) {
                    ViewTreeObserver.OnGlobalLayoutListener listener = new ViewTreeObserver.OnGlobalLayoutListener() {
                        private long lastScanMs = 0L;

                        @Override
                        public void onGlobalLayout() {
                            long now = SystemClock.uptimeMillis();
                            if (now - lastScanMs < 400L) return;
                            lastScanMs = now;
                            try {
                                enhanceTree(root);
                            } catch (Throwable ignored) {
                            }
                        }
                    };
                    root.getViewTreeObserver().addOnGlobalLayoutListener(listener);
                    WATCHED_ROOTS.put(root, listener);
                }
            }
            enhanceTree(root);
        } catch (Throwable ignored) {
        }
    }

    /** Scans the view tree and applies TalkBack labels + >=48dp TouchDelegate to voice mode controls. */
    public static int enhanceTree(View root) {
        if (root == null) return 0;
        Context ctx = root.getContext();
        boolean vi = ctx == null || ZaloEnv.isVietnamese(Patch.CORE, ctx);
        int minPx = ctx != null ? Math.round(MIN_TARGET_DP * ctx.getResources().getDisplayMetrics().density) : 144;
        return walk(root, false, vi, minPx, 0);
    }

    private static int walk(View view, boolean insideVoiceBoard, boolean vi, int minPx, int depth) {
        if (view == null || depth > 22 || view.getVisibility() == View.GONE) return 0;
        String clsName = view.getClass().getSimpleName();
        String entryName = safeResourceEntryName(view);
        boolean nowInVoice = insideVoiceBoard
                || clsName.toLowerCase(Locale.ROOT).contains("voiceboard")
                || clsName.toLowerCase(Locale.ROOT).contains("voicerecord")
                || entryName.toLowerCase(Locale.ROOT).contains("voice_board")
                || entryName.toLowerCase(Locale.ROOT).contains("voice_input_container");

        int enhanced = 0;
        VoiceControlRole role = classifyControl(entryName, clsName, nowInVoice);
        // Catch unlabeled tiny clickable switch buttons inside VoiceBoardView even if their ID was obfuscated.
        if (role == VoiceControlRole.NONE && nowInVoice && view.isClickable()
                && TextUtils.isEmpty(view.getContentDescription())
                && view.getWidth() > 0 && view.getHeight() > 0
                && (view.getWidth() < minPx || view.getHeight() < minPx)) {
            role = VoiceControlRole.SWITCH_VOICE_OR_STT_MODE;
        }

        if (role != VoiceControlRole.NONE) {
            if (applyAccessibilityToView(view, labelForRole(role, vi), minPx)) {
                enhanced++;
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                enhanced += walk(vg.getChildAt(i), nowInVoice, vi, minPx, depth + 1);
            }
        }
        return enhanced;
    }

    private static boolean applyAccessibilityToView(final View view, final String label, final int minPx) {
        if (view == null || label == null || label.isEmpty()) return false;
        boolean changed = false;
        CharSequence existing = view.getContentDescription();
        if (TextUtils.isEmpty(existing)) {
            view.setContentDescription(label);
            changed = true;
        }
        if (view.getImportantForAccessibility() != View.IMPORTANT_FOR_ACCESSIBILITY_YES) {
            view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
            changed = true;
        }
        if (!view.isFocusable()) {
            view.setFocusable(true);
            changed = true;
        }
        if (!TAG_ENHANCED.equals(view.getTag(TAG_ENHANCED_KEY))) {
            view.setTag(TAG_ENHANCED_KEY, TAG_ENHANCED);
            view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName("android.widget.Button");
                    info.setClickable(true);
                    info.setFocusable(true);
                    if (TextUtils.isEmpty(info.getContentDescription())) {
                        info.setContentDescription(label);
                    }
                }
            });
            changed = true;
        }
        // Expand small touch target to >= 48dp via parent TouchDelegate without shifting visual layout.
        if (view.getParent() instanceof View && view.getWidth() > 0 && view.getHeight() > 0
                && (view.getWidth() < minPx || view.getHeight() < minPx)) {
            final View parent = (View) view.getParent();
            Rect bounds = new Rect();
            view.getHitRect(bounds);
            Rect expanded = computeExpandedHitRect(bounds, minPx, parent.getWidth(), parent.getHeight());
            parent.setTouchDelegate(new TouchDelegate(expanded, view));
        }
        return changed;
    }

    private static String safeResourceEntryName(View view) {
        int id = view.getId();
        if (id == View.NO_ID || id == 0) return "";
        try {
            Resources res = view.getResources();
            return res != null ? res.getResourceEntryName(id) : "";
        } catch (Throwable ignored) {
            return "";
        }
    }
}
