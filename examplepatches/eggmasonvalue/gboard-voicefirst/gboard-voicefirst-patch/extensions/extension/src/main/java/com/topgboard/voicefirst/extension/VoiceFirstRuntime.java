package com.topgboard.voicefirst.extension;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.inputmethod.EditorInfo;
import android.util.Log;
import android.widget.LinearLayout;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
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
 *  6. Hot mic: shortly after auto-collapse opens the voice-first pill, synthesizes the same
 *     LAUNCH_JETSON_IME (-10217) launch event a real tap on the pill's Rambler mic produces,
 *     so dictation starts listening without a tap. Generation-guarded and re-checked against
 *     the still-open voice pill, so field changes / manual [⌨] expand cancel it.
 */
public final class VoiceFirstRuntime {

    private static final String START_EXTRA_KEY_NAME = "key_pos_header_start_extra_key";
    private static final String END_EXTRA_KEY_NAME = "key_pos_header_end_extra_key";

    private static final Map<String, Object> VOICE_FIRST_FLAGS = createVoiceFirstFlags();

    private static volatile Context cachedAppContext;
    private static int minimizeKeySlotId;
    private static boolean minimizeKeyPlaced;
    private static volatile Handler hotMicHandler;
    private static volatile int hotMicGeneration;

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
        // Download on-device JetsonLite (MUSE_LITE) ASR/LLM models in the background and
        // allow them as the no-network fallback recognizer. Online default stays S3 cloud
        // (agentic_dictation_backend_type=1); the on-device backend is opt-in via the
        // Cloud/On-device selector in Rambler settings (pref_key_ad_backend_override=3),
        // which stock AgenticDictationExtensionProvider reads before the flag.
        map.put("jetson_no_network_fallback_strategy", Long.valueOf(1L));
        // Voice cherry-picks: don't re-check SBG on every keyboard open, survive
        // rotation's deactivate/reactivate blip, Bluetooth mic option, close button
        // on proactive suggestions.
        map.put("cache_and_coalesce_sbg_availability_checks", Boolean.TRUE);
        map.put("agentic_dictation_deactivation_delay_ms", Long.valueOf(250L));
        map.put("enable_use_bluetooth_setting", Boolean.TRUE);
        map.put("enable_close_proactive_suggestions_access_point", Boolean.TRUE);
        // Rambler voice-corrections learning: full Rambler settings page + correction
        // list UI, and the on-device User Feature Cache that stores MuseStats.
        // (The two byte[] proto flags are fixed up in applyFlagValue below.)
        map.put("enable_rambler_voice_correction_list_setting", Boolean.TRUE);
        map.put("show_personal_dict_biasing_settings_toggle", Boolean.TRUE);
        map.put("show_clear_all_corrected_words_settings", Boolean.TRUE);
        map.put("enable_rambler_voice_correction_list_import_export", Boolean.TRUE);
        map.put("enable_user_feature_cache", Boolean.TRUE);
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
     * Syncs the Cloud/On-device selector pair on the Rambler voice typing settings page
     * with the stock {@code pref_key_ad_backend_override} pref ("1"=S3 cloud,
     * "3"=MUSE_LITE on-device) that AgenticDictationExtensionProvider reads ahead of the
     * agentic_dictation_backend_type flag. Called from CommonPreferenceFragment lifecycle
     * stubs right after the screen is inflated; no-ops on other settings pages.
     */
    public static void syncBackendSelectors(Object fragment) {
        try {
            if (fragment == null || !fragment.getClass().getName().contains("JetsonVoiceSettingsFragment")) {
                return;
            }
            Context context = applicationContext();
            if (context == null) {
                return;
            }
            String stored = PreferenceManager.getDefaultSharedPreferences(context)
                    .getString("pref_key_ad_backend_override", "1");
            applyBackendSelection(fragment, "3".equals(stored));
        } catch (Throwable ignored) {
        }
    }

    /**
     * Handles clicks on the Cloud/On-device selector rows from
     * JetsonVoiceSettingsFragment's preference-click handler. Returns true when the
     * click was consumed (and the selection persisted + rows re-synced).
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
            Context context = applicationContext();
            if (context == null) {
                return false;
            }
            PreferenceManager.getDefaultSharedPreferences(context).edit()
                    .putString("pref_key_ad_backend_override", onDevice ? "3" : "1")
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
     * The selector widget (radio circle) click path fires only the row's gpq listener
     * (SelectorWithWidgetPreference.c()), bypassing the fragment click handler that
     * row-body clicks use. Install the same handler there so widget taps also persist
     * the selection and deselect the other row, like stock's Rambler/Standard pair.
     */
    private static void installWidgetClickListener(Object row, final String rowKey, final Object fragment) {
        try {
            java.lang.reflect.Field listenerField = row.getClass().getField("c");
            Class<?> listenerType = listenerField.getType();
            if (!listenerType.isInterface()) {
                return;
            }
            Object listener = Proxy.newProxyInstance(listenerType.getClassLoader(),
                    new Class<?>[]{listenerType}, new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            if ("a".equals(method.getName()) && method.getParameterCount() == 0) {
                                onBackendPreferenceClicked(rowKey, fragment);
                            }
                            return null;
                        }
                    });
            listenerField.set(row, listener);
        } catch (Throwable ignored) {
        }
    }

    private static void setSelectorChecked(Object row, boolean checked) throws Exception {
        // TwoStatePreference.setChecked is dex-named "k" in 18.8.3.
        try {
            row.getClass().getMethod("k", boolean.class).invoke(row, Boolean.valueOf(checked));
            return;
        } catch (NoSuchMethodException ignored) {
        }
        for (Class<?> c = row.getClass(); c != null; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getReturnType() == void.class && m.getParameterCount() == 1
                        && m.getParameterTypes()[0] == boolean.class && !"L".equals(m.getName())) {
                    m.setAccessible(true);
                    m.invoke(row, Boolean.valueOf(checked));
                    return;
                }
            }
        }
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

    private static final long HOT_MIC_DELAY_MS = 300L;
    private static final int LAUNCH_JETSON_IME = -10217;

    /**
     * Cancels any pending hot-mic launch. Called (via {@link #hotMicEligible}) when a
     * new input session turns out to be a field the hot mic must never fire into
     * (password/PIN/number/internal search), so a pending launch from a previous field
     * can never fire there. Deliberately NOT called on other auto-collapse skips: a
     * repeated onStartInputView for the same session (already in VOICE mode) must not
     * cancel the launch already in flight for that session.
     */
    public static void cancelHotMic() {
        hotMicGeneration++;
    }

    /**
     * Gate for the hot mic on a new input session: passes through the auto-collapse
     * eligibility result, cancelling any pending launch when the field is ineligible.
     */
    public static boolean hotMicEligible(boolean shouldAutoCollapse, boolean isAppInput) {
        // Only a real app field that we skip for its type (password, PIN, number, ...)
        // cancels a pending launch. Internal inputs (emoji/GIF search, candidates
        // consumer) also report shouldAutoCollapse=false, but their onStartInputView
        // calls are part of the same keyboard opening and must not cancel it.
        if (!shouldAutoCollapse && isAppInput) {
            cancelHotMic();
        }
        return shouldAutoCollapse;
    }

    /**
     * Schedules a hot-mic launch for the just-opened auto-collapsed voice pill. The
     * 300ms delay lets the input view finish showing and the Rambler extension finish
     * its own onStartInputView activation (the synchronous moment is too early: its
     * handler may not be registered yet). The launch is dropped if a newer field
     * superseded this one, or if the user already expanded to full QWERTY / left the
     * voice mode in the meantime. All reflection is fail-safe: any mismatch with the
     * host's obfuscated names simply leaves the pill idle (mic off), never crashes.
     */
    public static void scheduleHotMic(final Object adca) {
        if (adca == null) {
            return;
        }
        final int generation = ++hotMicGeneration;
        try {
            Handler handler = hotMicHandler;
            if (handler == null) {
                handler = new Handler(Looper.getMainLooper());
                hotMicHandler = handler;
            }
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (generation != hotMicGeneration) {
                        return;
                    }
                    try {
                        if (!isVoiceToolbarActive()) {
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

    /**
     * Re-check that the collapsed voice toolbar is still the active accessory mode
     * (aabw.B() == isVoice in 18.8.3). If reflection is unavailable, fail open and let
     * the launch event's own host-side gates decide.
     */
    private static boolean isVoiceToolbarActive() {
        try {
            Class<?> aabwClass = Class.forName("aabw");
            Method isVoice = aabwClass.getMethod("B");
            Object result = isVoice.invoke(null);
            return !(result instanceof Boolean) || ((Boolean) result).booleanValue();
        } catch (Throwable ignored) {
            return true;
        }
    }

    /**
     * Builds the exact event a tap on the pill's push_to_ramble mic produces and
     * dispatches it through the keyboard context (adca.T), so Rambler's own handler
     * (AgenticDictationExtension) applies its stock gates: onboarding, quota check,
     * permission, availability. The adao.l token is set to wft.e, the sentinel the
     * stock permission-granted re-dispatch path uses to mean "permission already
     * checked" (our auto-collapse gate already verified RECORD_AUDIO via aniq.c).
     */
    private static void dispatchLaunchJetson(Object adca) throws Exception {
        ClassLoader classLoader = adca.getClass().getClassLoader();
        Class<?> agmcClass = Class.forName("agmc", true, classLoader);
        Class<?> agmbClass = Class.forName("agmb", true, classLoader);
        Object agmc = agmcClass.getConstructor(int.class, agmbClass, Object.class, int.class)
                .newInstance(Integer.valueOf(LAUNCH_JETSON_IME), null, null,
                        Integer.valueOf(Integer.MAX_VALUE));
        Class<?> adaoClass = Class.forName("adao", true, classLoader);
        Object adao = adaoClass.getMethod("d", agmcClass).invoke(null, agmc);
        try {
            Object sentinel = Class.forName("wft", true, classLoader).getField("e").get(null);
            adaoClass.getField("l").set(adao, sentinel);
        } catch (Throwable ignored) {
            // Without the sentinel the host gate may still pass via its other conditions.
        }
        Class<?> adcaClass = Class.forName("adca", true, classLoader);
        adcaClass.getMethod("T", adaoClass).invoke(adca, adao);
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
