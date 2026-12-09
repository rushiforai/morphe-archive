package com.topgboard.voicefirst.extension;

import android.app.Application;
import android.content.Context;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Minimal, zero-bloat runtime for Gboard Voice-First.
 *
 * Responsibilities:
 *  1. Baseline GMS Phenotype flag restoration (for renamed side-by-side package) + minimal
 *     voice-first / Rambler flag overrides.
 *  2. Full-keyboard Rambler header minimize key slot management (PR #108 / 36f172c).
 *  3. Widget container fallback so Rambler runs cleanly inside Gboard's rich Standard Voice Toolbar.
 *  4. Momentary "Full transcript" chip predicate whenever Rambler AI altered the spoken transcript.
 *  5. Auto-collapse EditorInfo guard (skips passwords, PINs, numbers, phones, emails, URIs).
 */
public final class VoiceFirstRuntime {

    private static final String START_EXTRA_KEY_NAME = "key_pos_header_start_extra_key";
    private static final String END_EXTRA_KEY_NAME = "key_pos_header_end_extra_key";

    private static final Map<String, Object> VOICE_FIRST_FLAGS = createVoiceFirstFlags();

    private static volatile Context cachedAppContext;
    private static int minimizeKeySlotId;
    private static boolean minimizeKeyPlaced;

    private VoiceFirstRuntime() {
    }

    private static Map<String, Object> createVoiceFirstFlags() {
        HashMap<String, Object> map = new HashMap<String, Object>(32);
        // Enable Rambler dictation engine + settings selector
        map.put("enable_agentic_dictation", Boolean.TRUE);
        map.put("config_agentic_dictation", Boolean.TRUE);
        map.put("show_rambler_dict_settings", Boolean.TRUE);
        map.put("ad_activation_type", Long.valueOf(2L));
        // Put Rambler sparkle mic on the collapsed Voice Toolbar too
        map.put("enable_jetson_in_toolbar", Boolean.TRUE);
        // Keep collapsible Rambler (disable non-collapsible AL toolbar)
        map.put("enable_rambler_al_toolbar", Boolean.FALSE);
        // Enable Google's native Action/Enter/Search/Send button on the collapsed Voice Toolbar
        map.put("enable_action_key_on_voice_toolbar", Boolean.TRUE);
        // Allow toggling back & forth between "Full transcript" and AI-cleaned text
        map.put("rambler_preserve_rewritten_text_on_revert", Boolean.TRUE);
        // Keep Rambler reliable on renamed package
        map.put("enable_pcm_audio_caching_for_offline_fallback", Boolean.TRUE);
        map.put("enable_jetson_s3_quota_experiment_override", Boolean.TRUE);
        map.put("agentic_dictation_disable_pre_session_quota_check", Boolean.TRUE);
        map.put("rambler_motion_with_gradient_color", Boolean.TRUE);
        map.put("agentic_dictation_spot_light2", Boolean.TRUE);
        map.put("agentic_dictation_new_gi_motion", Boolean.TRUE);
        return map;
    }

    /**
     * Hooked into Gboard's flag value getter. Restores baseline Phenotype flags first, then
     * applies our minimal voice-first flag overrides.
     */
    public static Object applyFlagValue(Object receiver, String flagName, Object originalResult) {
        Object resolved = GboardPhenotypeRuntime.applyBaselineFlagValue(receiver, originalResult);
        if (flagName == null || resolved == null) {
            return resolved;
        }
        Object override = VOICE_FIRST_FLAGS.get(flagName);
        if (override == null) {
            return resolved;
        }
        if (override instanceof Boolean && resolved instanceof Boolean) {
            return override;
        }
        if (override instanceof Long && resolved instanceof Long) {
            return override;
        }
        if (override instanceof String && resolved instanceof String) {
            return override;
        }
        return resolved;
    }

    /**
     * Resolves the slot ID for placing the minimize button next to the close key on the
     * full-keyboard Rambler header.
     */
    public static int placeMinimizeKey() {
        int id = resolveMinimizeKeySlotId(null);
        minimizeKeyPlaced = id != 0;
        return id;
    }

    /**
     * Returns the slot ID to clear when tearing down the Rambler header, or 0 if not placed.
     */
    public static int clearMinimizeKey() {
        if (!minimizeKeyPlaced) {
            return 0;
        }
        minimizeKeyPlaced = false;
        return resolveMinimizeKeySlotId(null);
    }

    /**
     * Keeps the minimize button visible after Rambler's header hides non-Rambler slots.
     */
    public static void revealMinimizeKey(ViewGroup header) {
        if (!minimizeKeyPlaced || header == null) {
            return;
        }
        int id = resolveMinimizeKeySlotId(header.getContext());
        if (id == 0) {
            return;
        }
        View key = header.findViewById(id);
        if (key == null) {
            return;
        }
        key.animate().cancel();
        key.setAlpha(1.0f);
        key.setVisibility(View.VISIBLE);
    }

    /**
     * Finds the Rambler widget container inside either the Rambler widget layout (ramblerId)
     * or Gboard's rich Standard Voice Toolbar layout (whose root child is the ConstraintLayout).
     */
    public static View findWidgetContainer(ViewGroup root, int ramblerId) {
        if (root == null) {
            return null;
        }
        View v = root.findViewById(ramblerId);
        if (v != null) {
            return v;
        }
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof ViewGroup) {
                return child;
            }
        }
        return null;
    }

    /**
     * Compacts button widths and horizontal margins on the portrait (horizontal) collapsed voice
     * toolbar so the center contextual suggestions strip gets ~80dp more width, while leaving the
     * landscape vertical thumb pill untouched.
     */
    public static void compactHorizontalToolbar(LinearLayout panel) {
        if (panel == null || panel.getOrientation() != LinearLayout.HORIZONTAL) {
            return;
        }
        float density = panel.getResources().getDisplayMetrics().density;
        int innerButtonWidthPx = Math.round(36f * density);
        int outerButtonWidthPx = Math.round(40f * density);
        int outerEdgeMarginPx = Math.round(2f * density);

        // Compact all buttons inside this WidgetAccessPointsPanel (keyboard toggle, action, backspace)
        for (int i = 0; i < panel.getChildCount(); i++) {
            setCompactHorizontalLayout(panel.getChildAt(i), innerButtonWidthPx, 0, 0);
        }
        setHorizontalMargins(panel, 0, 0);

        // Compact sibling outer SoftKeyViews (drag handle & mic) and center WidgetInnerHolder
        ViewParent parent = panel.getParent();
        if (!(parent instanceof ViewGroup)) {
            return;
        }
        ViewGroup container = (ViewGroup) parent;
        int firstSoftKeyIdx = -1;
        int lastSoftKeyIdx = -1;
        for (int i = 0; i < container.getChildCount(); i++) {
            String simpleName = container.getChildAt(i).getClass().getSimpleName();
            if ("SoftKeyView".equals(simpleName)) {
                if (firstSoftKeyIdx == -1) {
                    firstSoftKeyIdx = i;
                }
                lastSoftKeyIdx = i;
            }
        }
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            String simpleName = child.getClass().getSimpleName();
            if ("SoftKeyView".equals(simpleName)) {
                int startMargin = (i == firstSoftKeyIdx) ? outerEdgeMarginPx : 0;
                int endMargin = (i == lastSoftKeyIdx) ? outerEdgeMarginPx : 0;
                setCompactHorizontalLayout(child, outerButtonWidthPx, startMargin, endMargin);
            } else if ("WidgetInnerHolder".equals(simpleName) || "WidgetAccessPointsPanel".equals(simpleName)) {
                setHorizontalMargins(child, 0, 0);
            }
        }
    }

    private static void setCompactHorizontalLayout(View view, int widthPx, int startMarginPx, int endMarginPx) {
        if (view == null) {
            return;
        }
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp == null) {
            return;
        }
        boolean changed = false;
        if (lp.width != widthPx) {
            lp.width = widthPx;
            changed = true;
        }
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
            if (mlp.getMarginStart() != startMarginPx || mlp.getMarginEnd() != endMarginPx
                    || mlp.leftMargin != startMarginPx || mlp.rightMargin != endMarginPx) {
                mlp.leftMargin = startMarginPx;
                mlp.rightMargin = endMarginPx;
                mlp.setMarginStart(startMarginPx);
                mlp.setMarginEnd(endMarginPx);
                changed = true;
            }
        }
        if (changed) {
            view.setLayoutParams(lp);
        }
    }

    private static void setHorizontalMargins(View view, int startMarginPx, int endMarginPx) {
        if (view == null) {
            return;
        }
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (!(lp instanceof ViewGroup.MarginLayoutParams)) {
            return;
        }
        ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
        if (mlp.getMarginStart() != startMarginPx || mlp.getMarginEnd() != endMarginPx
                || mlp.leftMargin != startMarginPx || mlp.rightMargin != endMarginPx) {
            mlp.leftMargin = startMarginPx;
            mlp.rightMargin = endMarginPx;
            mlp.setMarginStart(startMarginPx);
            mlp.setMarginEnd(endMarginPx);
            view.setLayoutParams(mlp);
        }
    }

    /**
     * Decides whether to show Gboard's native "Full transcript" suggestion chip for a
     * non-rewrite Rambler utterance whenever AI editing actually changed the spoken transcript.
     */
    public static boolean shouldShowFullTranscriptForDictation(
            String rawTranscript,
            String committedText,
            boolean isAppendedSpan
    ) {
        if (!isAppendedSpan || rawTranscript == null || committedText == null) {
            return false;
        }
        String rawTrim = rawTranscript.trim();
        String committedTrim = committedText.trim();
        if (rawTrim.isEmpty() || committedTrim.isEmpty()) {
            return false;
        }
        return !rawTrim.equals(committedTrim);
    }

    /**
     * Decides whether an incoming input session should automatically open into the collapsed
     * voice-first toolbar. Requires an app input field (skips Gboard's internal emoji/GIF search
     * bar when isAppInput is false) and skips non-prose fields (passwords, PINs, numbers, phones,
     * emails, URIs, dates).
     */
    public static boolean shouldAutoCollapseForField(EditorInfo info, boolean isAppInput) {
        if (!isAppInput || info == null) {
            return false;
        }
        int inputType = info.inputType;
        if (inputType == InputType.TYPE_NULL) {
            return false;
        }
        int inputClass = inputType & InputType.TYPE_MASK_CLASS;
        if (inputClass != InputType.TYPE_CLASS_TEXT) {
            // Skips TYPE_CLASS_NUMBER, TYPE_CLASS_PHONE, TYPE_CLASS_DATETIME
            return false;
        }
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        switch (variation) {
            case InputType.TYPE_TEXT_VARIATION_PASSWORD:
            case InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD:
            case InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD:
            case InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS:
            case InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS:
            case InputType.TYPE_TEXT_VARIATION_URI:
                return false;
            default:
                break;
        }
        return true;
    }

    private static int resolveMinimizeKeySlotId(Context context) {
        if (minimizeKeySlotId != 0) {
            return minimizeKeySlotId;
        }
        Context target = context != null ? context : applicationContext();
        if (target == null) {
            return 0;
        }
        try {
            minimizeKeySlotId = target.getResources().getIdentifier(
                    START_EXTRA_KEY_NAME, "id", target.getPackageName());
            if (minimizeKeySlotId == 0) {
                minimizeKeySlotId = target.getResources().getIdentifier(
                        END_EXTRA_KEY_NAME, "id", target.getPackageName());
            }
        } catch (Throwable ignored) {
            minimizeKeySlotId = 0;
        }
        return minimizeKeySlotId;
    }

    private static Context applicationContext() {
        Context cached = cachedAppContext;
        if (cached != null) {
            return cached;
        }
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Method currentApp = at.getMethod("currentApplication");
            Object app = currentApp.invoke(null);
            if (app instanceof Application) {
                cachedAppContext = (Application) app;
                return cachedAppContext;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
