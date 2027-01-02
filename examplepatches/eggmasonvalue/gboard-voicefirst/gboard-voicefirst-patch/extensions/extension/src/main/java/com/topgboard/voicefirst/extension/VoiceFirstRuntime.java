package com.topgboard.voicefirst.extension;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Minimal, zero-bloat runtime for Gboard Voice-First.
 *
 * Responsibilities:
 *  1. Baseline GMS Phenotype flag restoration (for renamed side-by-side package) + minimal
 *     voice-first / Rambler flag overrides.
 *  2. Full-keyboard Rambler header minimize key slot management (PR #108 / 36f172c).
 *  3. Widget container fallback so Rambler runs cleanly inside Gboard's rich Standard Voice Toolbar.
 *  4. Momentary "Full transcript" chip predicate + universal ThreadLocal raw-ASR capture so the
 *     chip restores true spoken words even when the cloud already edited the final result.
 *  5. Faithful Mode (default ON): injects a bare Smart Verbatim directive into the Cloud S3
 *     session Bundle so dictation preserves exact wording and full detail while cleaning only
 *     pure vocal disfluencies and applying local self-corrections.
 *  6. Auto-collapse EditorInfo guard (skips passwords, PINs, numbers, phones, emails, URIs).
 *  7. Hot mic: shortly after auto-collapse opens the voice-first pill, synthesizes the same
 *     LAUNCH_JETSON_IME (-10217) launch event a real tap on the pill's Rambler mic produces,
 *     so dictation starts listening without a tap. Generation-guarded, re-checked against the
 *     still-open voice pill, and skipped while external media playback or a call is active.
 */
public final class VoiceFirstRuntime {

    private static final String START_EXTRA_KEY_NAME = "key_pos_header_start_extra_key";
    private static final String END_EXTRA_KEY_NAME = "key_pos_header_end_extra_key";

    // Faithful Mode (Smart Verbatim): persisted in DE SharedPreferences by the settings switch.
    private static final String FAITHFUL_PREF = "vf_faithful_mode";
    private static final String HOT_MIC_PREF = "vf_hot_mic";
    private static final String FAITHFUL_DIRECTIVE_MARKER = "<faithful_dictation_mode>";

    private static final String FAITHFUL_DIRECTIVE =
            "<faithful_dictation_mode>\n"
            + "CRITICAL MANDATE \u2014 FAITHFUL DICTATION MODE:\n"
            + "Transcribe the speaker's dictation faithfully at the cursor. Preserve their exact wording, phrasing, nuance, and full length of detail. NEVER summarize, condense, compress, paraphrase, or rewrite their sentences.\n"
            + "Rules:\n"
            + "1. Preserve Full Content & Voice: Keep every spoken idea, clause, qualifier, hedge (e.g., \"probably\", \"I think\", \"honestly\", \"kind of\"), colloquialism, technical term, code-switching, and conversational explanation in the speaker's own words and sentence order. Do not tighten prose or make casual speech sound formal or corporate.\n"
            + "2. Clean Only True Disfluencies: Remove pure vocal hesitations (\"um\", \"uh\", \"ah\", \"er\") and accidental stutters or word duplications (\"I-I\", \"the the\"). Keep intentional words and emphasis.\n"
            + "3. Local Self-Corrections Only: When the speaker makes an unmistakable self-correction (e.g., \"scratch that\", \"no wait, make it Wednesday\", \"actually change 2 to 3\"), amend ONLY the specific targeted phrase or slot and strip the correction cue. NEVER drop surrounding sentences or treat normal discourse markers (\"actually\", \"wait\", \"I mean\", \"honestly\") as deletion commands.\n"
            + "4. Accuracy & Punctuation: Apply context-aware spelling, homophone resolution, personal dictionary/contact names, natural capitalization, natural punctuation, canonical formatting for numbers/dates/times/currency, and seamless spacing/punctuation at the cursor boundary.\n"
            + "5. No Unsolicited Reformatting: Output continuous prose as spoken. Do not convert speech into bulleted or numbered lists or insert unsolicited paragraph breaks unless explicitly requested.\n"
            + "6. Dictation-First Routing: Default to inserting dictated text at the cursor. Do not modify or delete existing text in <CURRENT_TEXT> outside the selection unless the utterance is unmistakably an explicit editing command.\n"
            + "Contrastive examples:\n"
            + "- Spoken: \"So, um, I was looking at the deployment logs earlier and honestly I think the main reason it failed is because the config didn't get reloaded, not because of the new patch, and I probably want to double-check that before we roll anything back.\"\n"
            + "  Output: \"So I was looking at the deployment logs earlier and honestly I think the main reason it failed is because the config didn't get reloaded, not because of the new patch, and I probably want to double-check that before we roll anything back.\"\n"
            + "- Spoken: \"Let's move the sync to Tuesday, scratch that, Wednesday afternoon, and actually I also want to walk through the new audio pipeline with everyone.\"\n"
            + "  Output: \"Let's move the sync to Wednesday afternoon, and actually I also want to walk through the new audio pipeline with everyone.\"\n"
            + "</faithful_dictation_mode>";

    private static final String BACKEND_OVERRIDE_PREF = "pref_key_ad_backend_override";
    private static final String DEBUG_LOG_TAG = "VoiceFirstDebug";
    private static final long HOT_MIC_DELAY_MS = 75L;
    private static final int OVERFLOW_ICON_FAITHFUL_RES_ID = 0x7f080411;

    private static final Map<String, Object> VOICE_FIRST_FLAGS = createVoiceFirstFlags();
    private static final ThreadLocal<String> vfS3RawSegment = new ThreadLocal<String>();
    private static final AtomicInteger hotMicGeneration = new AtomicInteger();

    private static volatile Context cachedAppContext;
    private static volatile boolean hotMicDispatchInFlight;
    private static int minimizeKeySlotId;
    private static boolean minimizeKeyPlaced;
    private static volatile Handler hotMicHandler;

    private VoiceFirstRuntime() {
    }

    private static boolean isDebugLoggingEnabled() {
        try {
            return Log.isLoggable(DEBUG_LOG_TAG, Log.DEBUG);
        } catch (Throwable t) {
            return false;
        }
    }

    private static void debugLog(String message) {
        if (isDebugLoggingEnabled()) {
            try {
                Log.i("VoiceFirst", message);
            } catch (Throwable ignored) {
            }
        }
    }

    private static SharedPreferences dePreferences(Context context) {
        if (context == null) {
            return null;
        }
        Context deContext = context.isDeviceProtectedStorage()
                ? context
                : context.createDeviceProtectedStorageContext();
        return deContext == null ? null : PreferenceManager.getDefaultSharedPreferences(deContext);
    }

    private static Map<String, Object> createVoiceFirstFlags() {
        HashMap<String, Object> map = new HashMap<String, Object>(32);
        // Enable Rambler dictation engine + settings selector
        map.put("enable_agentic_dictation", Boolean.TRUE);
        map.put("config_agentic_dictation", Boolean.TRUE);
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
        // Download on-device JetsonLite (MUSE_LITE) ASR/LLM models in the background and
        // allow them as the no-network fallback recognizer. Online default stays S3 cloud
        // (agentic_dictation_backend_type=1); the on-device backend is opt-in via the
        // Cloud/On-device selector in Rambler settings (pref_key_ad_backend_override=3),
        // which stock AgenticDictationExtensionProvider reads before the flag.
        map.put("jetson_no_network_fallback_strategy", Long.valueOf(1L));
        // Voice cherry-picks: survive rotation's deactivate/reactivate blip, Bluetooth mic
        // option, close button on proactive suggestions.
        map.put("agentic_dictation_deactivation_delay_ms", Long.valueOf(250L));
        map.put("enable_use_bluetooth_setting", Boolean.TRUE);
        map.put("enable_close_proactive_suggestions_access_point", Boolean.TRUE);
        // Rambler voice-corrections dictionary, biasing & native custom instructions:
        // unlock native Voice corrections list UI (with import/export), Remember corrected
        // words toggle, Clear all corrected words, User Feature Cache (MuseStats), and
        // Cloud S3 pref_key_rambler_custom_instruction injection. The two byte[] proto
        // flags are fixed up in applyFlagValue, and enable_user_contact_biasing defaults
        // ON unless overridden.
        map.put("enable_rambler_voice_correction_list_setting", Boolean.TRUE);
        map.put("enable_rambler_voice_correction_list_import_export", Boolean.TRUE);
        map.put("show_rambler_dict_settings", Boolean.TRUE);
        map.put("show_personal_dict_biasing_settings_toggle", Boolean.TRUE);
        map.put("show_clear_all_corrected_words_settings", Boolean.TRUE);
        map.put("enable_user_feature_cache", Boolean.TRUE);
        map.put("agentic_dictation_enable_custom_instruction", Boolean.TRUE);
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
        if (resolved instanceof byte[]) {
            try {
                byte[] fixed = null;
                if ("enabled_user_feature_cache_features".equals(flagName)) {
                    fixed = VoiceCorrectionsProto.withMuseStatsFeature((byte[]) resolved);
                } else if ("input_actions_processor_params".equals(flagName)) {
                    fixed = VoiceCorrectionsProto.withMuseStatsWordLimit((byte[]) resolved);
                }
                if (fixed != null) {
                    return fixed;
                }
            } catch (Throwable ignored) {
            }
            return resolved;
        }
        if ("enable_user_contact_biasing".equals(flagName)) {
            if (resolved instanceof Boolean && readFlagPriorityHost(receiver) == 0) {
                return Boolean.TRUE;
            }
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

    // Rewritten at patch time by VoiceFirstFlagsPatch to a direct Flag.getPriority()I call
    // (0 == DEFAULT, 4 == OVERRIDE) so OverrideFlagPreference toggles still take precedence.
    static int readFlagPriorityHost(Object receiver) {
        return 0;
    }

    /**
     * Syncs the Cloud/On-device selector pair on the Rambler voice typing settings page
     * with the stock {@code pref_key_ad_backend_override} pref ("1"=S3 cloud,
     * "3"=MUSE_LITE on-device) in Device-Protected SharedPreferences.
     */
    public static void syncBackendSelectors(Object fragment) {
        try {
            if (fragment == null || !fragment.getClass().getName().contains("JetsonVoiceSettingsFragment")) {
                return;
            }
            SharedPreferences prefs = dePreferences(applicationContext());
            if (prefs == null) {
                return;
            }
            String stored = prefs.getString(BACKEND_OVERRIDE_PREF, "1");
            applyBackendSelection(fragment, "3".equals(stored));
        } catch (Throwable ignored) {
        }
    }

    /**
     * Handles clicks on the Cloud/On-device selector rows from
     * JetsonVoiceSettingsFragment's preference-click handler. Persists to
     * Device-Protected SharedPreferences so Gboard's provider reads the override.
     */
    public static boolean onBackendPreferenceClicked(String key, Object fragment) {
        boolean onDevice;
        if ("vf_backend_ondevice".equals(key)) {
            onDevice = true;
        } else if ("vf_backend_cloud".equals(key)) {
            onDevice = false;
        } else {
            return false;
        }
        try {
            SharedPreferences prefs = dePreferences(applicationContext());
            if (prefs == null) {
                return false;
            }
            prefs.edit()
                    .putString(BACKEND_OVERRIDE_PREF, onDevice ? "3" : "1")
                    .commit();
            applyBackendSelection(fragment, onDevice);
        } catch (Throwable ignored) {
        }
        return true;
    }

    private static void applyBackendSelection(Object fragment, boolean onDevice) throws Exception {
        Class<?> screenClass = Class.forName("androidx.preference.PreferenceScreen");
        Class<?> preferenceClass = Class.forName("androidx.preference.Preference");
        Object screen = invokeScreenGetter(fragment, screenClass);
        if (screen == null) {
            return;
        }
        Method findPreference = findMethodBySignature(screen.getClass(), preferenceClass,
                new Class<?>[]{CharSequence.class});
        if (findPreference == null) {
            return;
        }
        Object cloudRow = findPreference.invoke(screen, "vf_backend_cloud");
        Object onDeviceRow = findPreference.invoke(screen, "vf_backend_ondevice");
        if (cloudRow != null) {
            setSelectorChecked(cloudRow, !onDevice);
            installWidgetClickListener(cloudRow, "vf_backend_cloud", fragment);
        }
        if (onDeviceRow != null) {
            setSelectorChecked(onDeviceRow, onDevice);
            installWidgetClickListener(onDeviceRow, "vf_backend_ondevice", fragment);
        }
    }

    private static Object invokeScreenGetter(Object fragment, Class<?> screenClass) throws Exception {
        for (Class<?> c = fragment.getClass(); c != null; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getParameterCount() == 0 && screenClass.isAssignableFrom(m.getReturnType())) {
                    m.setAccessible(true);
                    return m.invoke(fragment);
                }
            }
        }
        return null;
    }

    private static Method findMethodBySignature(Class<?> clazz, Class<?> returnType, Class<?>[] paramTypes) {
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getReturnType() == returnType && Arrays.equals(m.getParameterTypes(), paramTypes)) {
                    m.setAccessible(true);
                    return m;
                }
            }
        }
        return null;
    }

    /**
     * Installs a dynamic proxy listener on SelectorWithWidgetPreference's single public
     * single-abstract-method (0-arg void) listener interface field so tapping the radio
     * widget itself persists the selection and deselects the sibling row. No hardcoded
     * obfuscated field or method names.
     */
    private static void installWidgetClickListener(Object row, final String rowKey, final Object fragment) {
        try {
            Field listenerField = null;
            Method callbackMethod = null;
            for (Class<?> c = row.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                Field foundField = null;
                Method foundMethod = null;
                int matches = 0;
                for (Field f : c.getDeclaredFields()) {
                    int mods = f.getModifiers();
                    if (!Modifier.isPublic(mods) || Modifier.isStatic(mods)) {
                        continue;
                    }
                    Class<?> type = f.getType();
                    if (!type.isInterface()) {
                        continue;
                    }
                    Method sam = findSingleAbstractZeroArgVoidMethod(type);
                    if (sam != null) {
                        foundField = f;
                        foundMethod = sam;
                        matches++;
                    }
                }
                if (matches == 1) {
                    listenerField = foundField;
                    callbackMethod = foundMethod;
                    break;
                }
                if (c.getName().endsWith(".SelectorWithWidgetPreference")) {
                    break;
                }
            }
            if (listenerField == null || callbackMethod == null) {
                return;
            }
            final String targetMethodName = callbackMethod.getName();
            Class<?> listenerType = listenerField.getType();
            Object listener = Proxy.newProxyInstance(listenerType.getClassLoader(),
                    new Class<?>[]{listenerType}, new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            if (method.getParameterCount() == 0
                                    && targetMethodName.equals(method.getName())) {
                                onBackendPreferenceClicked(rowKey, fragment);
                            }
                            return null;
                        }
                    });
            listenerField.setAccessible(true);
            listenerField.set(row, listener);
        } catch (Throwable ignored) {
        }
    }

    private static Method findSingleAbstractZeroArgVoidMethod(Class<?> iface) {
        Method candidate = null;
        for (Method m : iface.getMethods()) {
            if (!Modifier.isAbstract(m.getModifiers())) {
                continue;
            }
            if (m.getParameterCount() != 0 || m.getReturnType() != void.class) {
                return null;
            }
            if (candidate != null) {
                return null;
            }
            candidate = m;
        }
        return candidate;
    }

    private static void setSelectorChecked(Object row, boolean checked) {
        setSelectorCheckedHost(row, checked);
    }

    // Rewritten at patch time by CloudLocalBackendPatch to a direct TwoStatePreference.setChecked(Z)V call.
    static void setSelectorCheckedHost(Object row, boolean checked) {
        // Default no-op if CloudLocalBackendPatch is not applied.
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

        for (int i = 0; i < panel.getChildCount(); i++) {
            setCompactHorizontalLayout(panel.getChildAt(i), innerButtonWidthPx, 0, 0);
        }
        setHorizontalMargins(panel, 0, 0);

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
    static boolean computeShouldShowFullTranscript(
            String rawTranscript, String committedText, boolean isAppendedSpan) {
        if (!isAppendedSpan || rawTranscript == null || committedText == null) {
            return false;
        }
        String rawTrim = rawTranscript.trim();
        String committedTrim = committedText.trim();
        if (rawTrim.isEmpty() || committedTrim.isEmpty()) {
            return false;
        }
        return !stripOneTrailingPeriod(rawTrim).equals(stripOneTrailingPeriod(committedTrim));
    }

    private static String stripOneTrailingPeriod(String text) {
        return text.endsWith(".") ? text.substring(0, text.length() - 1) : text;
    }

    public static boolean shouldShowFullTranscriptForDictation(
            String rawTranscript,
            String committedText,
            boolean isAppendedSpan
    ) {
        boolean result = computeShouldShowFullTranscript(rawTranscript, committedText, isAppendedSpan);
        if (isDebugLoggingEnabled()) {
            debugLog("shouldShowFullTranscriptForDictation: raw=" + rawTranscript
                    + " committed=" + committedText + " appended=" + isAppendedSpan
                    + " -> " + result);
        }
        return result;
    }

    // ------------------------------------------------------------------
    // Faithful Mode (default ON, Smart Verbatim bare session directive)
    // ------------------------------------------------------------------

    /**
     * Reads the Faithful Mode preference from DE-first SharedPreferences, defaulting to
     * {@code true} when absent or unreadable.
     */
    public static boolean isFaithfulModeEnabled() {
        return isFaithfulModeEnabledInternal(applicationContext());
    }

    static boolean isFaithfulModeEnabledInternal(Context context) {
        if (context == null) {
            return true;
        }
        try {
            SharedPreferences dePrefs = dePreferences(context);
            if (dePrefs != null && dePrefs.contains(FAITHFUL_PREF)) {
                return dePrefs.getBoolean(FAITHFUL_PREF, true);
            }
        } catch (Throwable ignored) {
        }
        try {
            SharedPreferences cePrefs = PreferenceManager.getDefaultSharedPreferences(context);
            if (cePrefs != null && cePrefs.contains(FAITHFUL_PREF)) {
                return cePrefs.getBoolean(FAITHFUL_PREF, true);
            }
        } catch (Throwable ignored) {
        }
        return true;
    }

    /**
     * Session Bundle hook (Cloud S3 prompt): when Faithful Mode is ON, appends the bare
     * Smart Verbatim directive to the Bundle's "user_preferences" ArrayList (deduped via
     * {@link #FAITHFUL_DIRECTIVE_MARKER}).
     */
    public static Bundle applyFaithfulSessionPreferences(Bundle bundle) {
        return applyFaithfulSessionPreferencesInternal(bundle, isFaithfulModeEnabled());
    }

    static Bundle applyFaithfulSessionPreferencesInternal(Bundle bundle, boolean faithfulEnabled) {
        if (bundle == null) {
            return null;
        }
        if (!faithfulEnabled) {
            debugLog("applyFaithfulSessionPreferences: faithful=false");
            return bundle;
        }
        try {
            ArrayList<String> prefs = bundle.getStringArrayList("user_preferences");
            if (prefs == null) {
                prefs = new ArrayList<String>();
            }
            boolean present = false;
            for (String pref : prefs) {
                if (pref != null && pref.contains(FAITHFUL_DIRECTIVE_MARKER)) {
                    present = true;
                    break;
                }
            }
            if (!present) {
                prefs.add(FAITHFUL_DIRECTIVE);
            }
            bundle.putStringArrayList("user_preferences", prefs);
        } catch (Throwable ignored) {
        }
        debugLog("applyFaithfulSessionPreferences: faithful=true");
        return bundle;
    }

    // ------------------------------------------------------------------
    // Universal raw-ASR capture for Full Transcript chip (ThreadLocal)
    // ------------------------------------------------------------------

    /** Entry hook on S3 final-result mapper: stash raw ASR segment text on current thread. */
    public static void stashS3RawSegment(Object bbis) {
        try {
            String segment = bbis == null ? null : readS3SegmentTextHost(bbis);
            if (segment != null) {
                vfS3RawSegment.set(segment);
            } else {
                vfS3RawSegment.remove();
            }
        } catch (Throwable t) {
            vfS3RawSegment.remove();
            if (isDebugLoggingEnabled()) {
                Log.w("VoiceFirst", "stashS3RawSegment failed", t);
            }
        }
    }

    /**
     * Return hook on S3 final-result mapper: unconditionally restores the true spoken ASR
     * segment into the action's raw-transcript field when it differs from the server-edited
     * text, preserving any leading whitespace so tapping "Full transcript" on subsequent
     * sentences keeps the separating space. Works in both Faithful Mode and stock mode.
     */
    public static Object inspectS3FinalResult(Object bbhu) {
        String stashed = vfS3RawSegment.get();
        vfS3RawSegment.remove();
        return inspectS3FinalResultInternal(bbhu, stashed);
    }

    static Object inspectS3FinalResultInternal(Object bbhu, String bbisText) {
        if (bbhu == null) {
            return null;
        }
        try {
            String origRaw = readS3ActionRawHost(bbhu);
            String restored = computeRestoredS3Raw(origRaw, bbisText);
            if (restored != null) {
                writeS3ActionRawHost(bbhu, restored);
            }
            if (isDebugLoggingEnabled()) {
                String spanText = readS3SpanTextHost(bbhu);
                int intent = readS3IntentHost(bbhu);
                debugLog("s3Final: bbis=" + (bbisText == null ? "" : bbisText)
                        + " span=" + (spanText == null ? "" : spanText)
                        + " origRaw=" + (origRaw == null ? "" : origRaw)
                        + " restored=" + (restored == null ? "" : restored)
                        + " intent=" + intent);
            }
        } catch (Throwable t) {
            if (isDebugLoggingEnabled()) {
                Log.w("VoiceFirst", "inspectS3FinalResult failed", t);
            }
        }
        return bbhu;
    }

    /**
     * Computes the restored raw transcript to write into the S3 action proto, or {@code null}
     * if no rewrite is needed. Preserves leading whitespace from {@code origRaw} when
     * {@code segment} does not already start with whitespace.
     */
    static String computeRestoredS3Raw(String origRaw, String segment) {
        if (origRaw == null || segment == null || segment.isEmpty() || segment.equals(origRaw)) {
            return null;
        }
        int leadingWsEnd = 0;
        while (leadingWsEnd < origRaw.length() && Character.isWhitespace(origRaw.charAt(leadingWsEnd))) {
            leadingWsEnd++;
        }
        String candidate = segment;
        if (leadingWsEnd > 0 && !Character.isWhitespace(segment.charAt(0))) {
            candidate = origRaw.substring(0, leadingWsEnd) + segment;
        }
        return candidate.equals(origRaw) ? null : candidate;
    }

    // Rewritten at patch time by FullTranscriptChipPatch with discovered S3 proto fields.
    static String readS3SegmentTextHost(Object bbis) {
        return null;
    }

    static String readS3ActionRawHost(Object bbhu) {
        return null;
    }

    static void writeS3ActionRawHost(Object bbhu, String text) {
    }

    static String readS3SpanTextHost(Object bbhu) {
        return null;
    }

    static int readS3IntentHost(Object bbhu) {
        return 0;
    }

    // ------------------------------------------------------------------
    // Auto-collapse & Hot Mic
    // ------------------------------------------------------------------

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

    public static void cancelHotMic() {
        hotMicGeneration.incrementAndGet();
    }

    public static boolean isHotMicDispatchInFlight() {
        return hotMicDispatchInFlight;
    }

    public static boolean hotMicEligible(boolean shouldAutoCollapse, boolean isAppInput) {
        if (!shouldAutoCollapse && isAppInput) {
            cancelHotMic();
        }
        return shouldAutoCollapse;
    }

    /**
     * Reads the Hot Mic preference from DE-first SharedPreferences, defaulting to
     * {@code true} when absent or unreadable.
     */
    public static boolean isHotMicEnabled() {
        return isHotMicEnabledInternal(applicationContext());
    }

    static boolean isHotMicEnabledInternal(Context context) {
        if (context == null) {
            return true;
        }
        try {
            SharedPreferences dePrefs = dePreferences(context);
            if (dePrefs != null && dePrefs.contains(HOT_MIC_PREF)) {
                return dePrefs.getBoolean(HOT_MIC_PREF, true);
            }
        } catch (Throwable ignored) {
        }
        try {
            SharedPreferences cePrefs = PreferenceManager.getDefaultSharedPreferences(context);
            if (cePrefs != null && cePrefs.contains(HOT_MIC_PREF)) {
                return cePrefs.getBoolean(HOT_MIC_PREF, true);
            }
        } catch (Throwable ignored) {
        }
        return true;
    }

    /**
     * Returns {@code true} when external media playback or a phone/VoIP call is active,
     * so Hot Mic stays quiet instead of interrupting audio. Fail-open (returns {@code false})
     * if {@link AudioManager} is unavailable.
     */
    static boolean isExternalAudioActive(Context context) {
        if (context == null) {
            return false;
        }
        try {
            Object service = context.getSystemService(Context.AUDIO_SERVICE);
            if (!(service instanceof AudioManager)) {
                return false;
            }
            AudioManager audioManager = (AudioManager) service;
            if (audioManager.isMusicActive()) {
                return true;
            }
            return isCallAudioMode(audioManager.getMode());
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isCallAudioMode(int mode) {
        return mode == AudioManager.MODE_RINGTONE
                || mode == AudioManager.MODE_IN_CALL
                || mode == AudioManager.MODE_IN_COMMUNICATION
                || mode == AudioManager.MODE_CALL_SCREENING;
    }

    public static void scheduleHotMic(final Object adca) {
        if (adca == null) {
            return;
        }
        if (!isHotMicEnabled()) {
            cancelHotMic();
            return;
        }
        final int generation = hotMicGeneration.incrementAndGet();
        try {
            Handler handler = hotMicHandler;
            if (handler == null) {
                handler = new Handler(Looper.getMainLooper());
                hotMicHandler = handler;
            }
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (generation != hotMicGeneration.get()) {
                        return;
                    }
                    try {
                        if (!isVoiceToolbarActive()) {
                            return;
                        }
                        if (isExternalAudioActive(applicationContext())) {
                            debugLog("scheduleHotMic: skipped (media or call audio active)");
                            return;
                        }
                        dispatchLaunchJetson(adca);
                    } catch (Throwable t) {
                        Log.w("VoiceFirstHotMic", "Failed to dispatch hot-mic launch", t);
                    }
                }
            }, HOT_MIC_DELAY_MS);
        } catch (Throwable ignored) {
        }
    }

    private static boolean isVoiceToolbarActive() {
        return isVoiceToolbarActiveHost();
    }

    private static void dispatchLaunchJetson(Object adca) {
        hotMicDispatchInFlight = true;
        try {
            dispatchLaunchJetsonHost(adca);
        } finally {
            hotMicDispatchInFlight = false;
        }
    }

    // Rewritten at patch time by AutoCollapseVoiceFirstPatch. Fail-closed by default.
    static boolean isVoiceToolbarActiveHost() {
        return false;
    }

    static void dispatchLaunchJetsonHost(Object adca) {
    }

    // ------------------------------------------------------------------
    // [≡] Voice Toolbar overflow menu quick toggles
    // ------------------------------------------------------------------

    private static boolean isOnDeviceBackendEnabled(Context context) {
        SharedPreferences prefs = dePreferences(context);
        if (prefs == null) {
            return false;
        }
        try {
            return "3".equals(prefs.getString(BACKEND_OVERRIDE_PREF, "1"));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void showShortToast(Context context, String message) {
        if (context == null || message == null) {
            return;
        }
        try {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
        }
    }

    /**
     * Appends two native AccessPointDef quick-toggle rows to the collapsed Voice Toolbar's
     * overflow ([≡]) menu: Faithful mode and Voice backend (Cloud / On-device).
     * Fail-safe: returns {@code existingList} unchanged on any error.
     */
    public static Object appendOverflowQuickToggles(Object existingList) {
        if (!(existingList instanceof Iterable)) {
            return existingList;
        }
        try {
            Context context = applicationContext();
            boolean faithfulOn = isFaithfulModeEnabledInternal(context);
            boolean hotMicOn = isHotMicEnabledInternal(context);
            boolean onDevice = isOnDeviceBackendEnabled(context);

            ArrayList<Object> items = new ArrayList<Object>();
            for (Object item : (Iterable<?>) existingList) {
                items.add(item);
            }

            Object faithfulItem = buildAccessPointDefHost(
                    "vf_faithful_toggle",
                    faithfulOn ? "Faithful mode: On" : "Faithful mode: Off",
                    OVERFLOW_ICON_FAITHFUL_RES_ID,
                    new Runnable() {
                        @Override
                        public void run() {
                            Context ctx = applicationContext();
                            boolean next = !isFaithfulModeEnabledInternal(ctx);
                            try {
                                SharedPreferences prefs = dePreferences(ctx);
                                if (prefs != null) {
                                    prefs.edit().putBoolean(FAITHFUL_PREF, next).commit();
                                }
                            } catch (Throwable ignored) {
                            }
                            showShortToast(ctx, next ? "Faithful mode: On" : "Faithful mode: Off");
                        }
                    });

            int voiceIconResId = getVoiceOverflowIconResIdHost();
            Object hotMicItem = buildAccessPointDefHost(
                    "vf_hot_mic_toggle",
                    hotMicOn ? "Hot mic: On" : "Hot mic: Off",
                    voiceIconResId,
                    new Runnable() {
                        @Override
                        public void run() {
                            Context ctx = applicationContext();
                            boolean next = !isHotMicEnabledInternal(ctx);
                            try {
                                SharedPreferences prefs = dePreferences(ctx);
                                if (prefs != null) {
                                    prefs.edit().putBoolean(HOT_MIC_PREF, next).commit();
                                }
                            } catch (Throwable ignored) {
                            }
                            if (!next) {
                                cancelHotMic();
                            }
                            showShortToast(ctx, next ? "Hot mic: On" : "Hot mic: Off");
                        }
                    });

            Object backendItem = buildAccessPointDefHost(
                    "vf_backend_toggle",
                    onDevice ? "Voice: On-device" : "Voice: Cloud",
                    voiceIconResId,
                    new Runnable() {
                        @Override
                        public void run() {
                            Context ctx = applicationContext();
                            boolean nextOnDevice = !isOnDeviceBackendEnabled(ctx);
                            try {
                                SharedPreferences prefs = dePreferences(ctx);
                                if (prefs != null) {
                                    prefs.edit().putString(BACKEND_OVERRIDE_PREF, nextOnDevice ? "3" : "1").commit();
                                }
                            } catch (Throwable ignored) {
                            }
                            showShortToast(
                                    ctx,
                                    nextOnDevice
                                            ? "Voice: On-device (restart keyboard to apply)"
                                            : "Voice: Cloud (restart keyboard to apply)");
                        }
                    });

            if (faithfulItem == null || hotMicItem == null || backendItem == null) {
                return existingList;
            }
            items.add(faithfulItem);
            items.add(hotMicItem);
            items.add(backendItem);

            Object copied = copyToImmutableListHost(items);
            return copied != null ? copied : existingList;
        } catch (Throwable t) {
            if (isDebugLoggingEnabled()) {
                Log.w("VoiceFirst", "appendOverflowQuickToggles failed", t);
            }
            return existingList;
        }
    }

    // Rewritten at patch time by RamblerInVoiceToolbarPatch with zero hardcoded R8 names.
    static Object buildAccessPointDefHost(String id, String label, int iconResId, Runnable onClick) {
        return null;
    }

    static Object copyToImmutableListHost(List<?> items) {
        return null;
    }

    static int getVoiceOverflowIconResIdHost() {
        return 0;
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
