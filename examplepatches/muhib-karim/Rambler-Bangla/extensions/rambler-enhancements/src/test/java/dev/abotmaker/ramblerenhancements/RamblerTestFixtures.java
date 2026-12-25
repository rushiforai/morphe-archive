/*
 * Shared Robolectric/JVM test fixtures, fakes, and data-driven assertion helpers.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.inputmethodservice.InputMethodService;
import android.net.Uri;
import android.os.*;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import com.akshaykadam.pixelboard.extension.rambler.*;
import com.akshaykadam.pixelboard.extension.ramblerlite.GboardRamblerLiteScriptRuntime;
import java.io.*;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.*;
import org.robolectric.Robolectric;
import org.robolectric.shadows.ShadowLooper;

@SuppressWarnings({"unused", "deprecation"})
public final class RamblerTestFixtures {
    private RamblerTestFixtures() {}

    public static final String[] NEW_LISTENING_STYLES = {
        RamblerWaveformSettings.LISTENING_LIQUID_RIBBON, RamblerWaveformSettings.LISTENING_SPECTRUM_BARS, RamblerWaveformSettings.LISTENING_AURORA_WAVE,
        RamblerWaveformSettings.LISTENING_VOICE_FILAMENT, RamblerWaveformSettings.LISTENING_PARTICLE_STREAM, RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR,
        RamblerWaveformSettings.LISTENING_CLAUDE_SPARK, RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT, RamblerWaveformSettings.LISTENING_SIRI_AURA,
        RamblerWaveformSettings.LISTENING_LIQUID_GLASS, RamblerWaveformSettings.LISTENING_MATRIX_WAVE, RamblerWaveformSettings.LISTENING_MATRIX_CORNER,
        RamblerWaveformSettings.LISTENING_MATRIX_FRAME, RamblerWaveformSettings.LISTENING_MATRIX_DIAMOND, RamblerWaveformSettings.LISTENING_MATRIX_SPARKLE,
        RamblerWaveformSettings.LISTENING_PLASMA_FILAMENT, RamblerWaveformSettings.LISTENING_PLASMA_RIPPLES, RamblerWaveformSettings.LISTENING_PLASMA_HALO,
        RamblerWaveformSettings.LISTENING_PLASMA_VORTEX, RamblerWaveformSettings.LISTENING_PLASMA_FLARE, RamblerWaveformSettings.LISTENING_SPHERE_FIBONACCI,
        RamblerWaveformSettings.LISTENING_SPHERE_MORPH, RamblerWaveformSettings.LISTENING_SPHERE_MERIDIAN, RamblerWaveformSettings.LISTENING_SPHERE_SWARM, RamblerWaveformSettings.LISTENING_SPHERE_GYRO
    };
    public static final String[] ALL_LISTENING_STYLES = concat(
            new String[]{RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE},
            NEW_LISTENING_STYLES, new String[]{RamblerWaveformSettings.LISTENING_STOCK, RamblerWaveformSettings.LISTENING_STOCK_GRADIENT});
    public static final String[] NEW_PROCESSING_STYLES = {
        RamblerWaveformSettings.PROCESSING_COMET_ORBIT, RamblerWaveformSettings.PROCESSING_THINKING_WAVE, RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE,
        RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER, RamblerWaveformSettings.PROCESSING_PERPLEXITY_SONAR, RamblerWaveformSettings.PROCESSING_CLAUDE_SPARK,
        RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT, RamblerWaveformSettings.PROCESSING_SIRI_AURA, RamblerWaveformSettings.PROCESSING_LIQUID_GLASS,
        RamblerWaveformSettings.PROCESSING_MATRIX_WAVE, RamblerWaveformSettings.PROCESSING_MATRIX_CORNER, RamblerWaveformSettings.PROCESSING_MATRIX_FRAME,
        RamblerWaveformSettings.PROCESSING_MATRIX_DIAMOND, RamblerWaveformSettings.PROCESSING_MATRIX_SPARKLE, RamblerWaveformSettings.PROCESSING_PLASMA_FILAMENT,
        RamblerWaveformSettings.PROCESSING_PLASMA_RIPPLES, RamblerWaveformSettings.PROCESSING_PLASMA_HALO, RamblerWaveformSettings.PROCESSING_PLASMA_VORTEX,
        RamblerWaveformSettings.PROCESSING_PLASMA_FLARE, RamblerWaveformSettings.PROCESSING_SPHERE_FIBONACCI, RamblerWaveformSettings.PROCESSING_SPHERE_MORPH,
        RamblerWaveformSettings.PROCESSING_SPHERE_MERIDIAN, RamblerWaveformSettings.PROCESSING_SPHERE_SWARM, RamblerWaveformSettings.PROCESSING_SPHERE_GYRO
    };
    public static final String[] ALL_PROCESSING_STYLES = concat(
            new String[]{RamblerWaveformSettings.PROCESSING_FLOW, RamblerWaveformSettings.PROCESSING_PULSE, RamblerWaveformSettings.PROCESSING_SWEEP}, NEW_PROCESSING_STYLES);

    private static String[] concat(String[]... parts) {
        int n = 0; for (String[] p : parts) n += p.length;
        String[] out = new String[n]; int idx = 0;
        for (String[] p : parts) { System.arraycopy(p, 0, out, idx, p.length); idx += p.length; }
        return out;
    }

    public static void resetDynamicConfig() {
        for (Field f : RamblerDynamicConfig.class.getFields()) { try { if (f.getType() == boolean.class) f.setBoolean(null, false); } catch (IllegalAccessException ignored) {} }
        RamblerDynamicConfig.FLAG_NAME_FIELD = "a"; RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD = "x"; RamblerDynamicConfig.FLAG_NOTIFY_METHOD = "t";
        RamblerDynamicConfig.HIDDEN_FLAG_FACTORY_CLASS = "okf"; RamblerDynamicConfig.HIDDEN_FLAG_PRIORITY_CLASS = "olk";
        RamblerDynamicConfig.HIDDEN_FLAG_WRITER_FACTORY_METHOD = "g"; RamblerDynamicConfig.HIDDEN_FLAG_SET_BOOL_METHOD = "e";
        RamblerDynamicConfig.DRAWABLE_SHADER_FIELD = "e"; RamblerDynamicConfig.DRAWABLE_CORNER_RADIUS_FIELD = "h";
        RamblerDynamicConfig.SHADER_PROCESSING_FIELD = "l"; RamblerDynamicConfig.SHADER_COLLAPSING_FIELD = "i";
        RamblerDynamicConfig.SHADER_EXIT_FADE_FIELD = "j"; RamblerDynamicConfig.SHADER_GLOBAL_ALPHA_FIELD = "o"; RamblerDynamicConfig.LEGACY_CONTROLLER_VIEW_FIELD = "e";
        RamblerDynamicConfig.MODULE_LOAD_METHOD = "b"; RamblerDynamicConfig.UFC_INTERFACE_CLASS = "see"; RamblerDynamicConfig.UFC_FEATURE_ENUM_CLASS = "sdo";
        RamblerDynamicConfig.UFC_ENUM_FROM_ID_METHOD = "a"; RamblerDynamicConfig.UFC_READ_METHOD = "c"; RamblerDynamicConfig.UFC_UPDATE_METHOD = "n";
        RamblerDynamicConfig.FUNCTION_INTERFACE_CLASS = "wgh"; RamblerDynamicConfig.MUSE_STATS_CLASS = "scf"; RamblerDynamicConfig.MUSE_STATS_DEFAULT_FIELD = "a";
        RamblerDynamicConfig.MUSE_STATS_WORDS_FIELD = "b"; RamblerDynamicConfig.MUSE_STATS_EXTRA_DELETE_FIELDS = ""; RamblerDynamicConfig.MUSE_WORD_CLASS = "sce";
        RamblerDynamicConfig.MUSE_WORD_DEFAULT_FIELD = "a"; RamblerDynamicConfig.MUSE_WORD_TEXT_FIELD = "b"; RamblerDynamicConfig.PROTO_BASE_CLASS = "aaln";
        RamblerDynamicConfig.PROTO_BUILDER_CLASS = "aali"; RamblerDynamicConfig.PROTO_LIST_CLASS = "aamd"; RamblerDynamicConfig.PROTO_PARSE_METHOD = "t";
        RamblerDynamicConfig.PROTO_TO_BUILDER_METHOD = "o"; RamblerDynamicConfig.PROTO_MUTABLE_COPY_METHOD = "E"; RamblerDynamicConfig.BUILDER_COPY_ON_WRITE_METHOD = "t";
        RamblerDynamicConfig.BUILDER_BUILD_METHOD = "o"; RamblerDynamicConfig.BUILDER_INSTANCE_FIELD = "b"; RamblerDynamicConfig.LIST_IS_MODIFIABLE_METHOD = "c";
        RamblerDynamicConfig.PREFS_CLASS = "qvt"; RamblerDynamicConfig.PREFS_GET_INSTANCE_METHOD = "I"; RamblerDynamicConfig.PREFS_READ_STRING_METHOD = "d";
        RamblerDynamicConfig.PREFS_WRITE_STRING_METHOD = "i"; RamblerDynamicConfig.PREF_CONTEXT_FIELD = "j"; RamblerDynamicConfig.PREF_INTENT_FIELD = "s";
        RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = "b"; RamblerDynamicConfig.AGENTIC_EDITOR_INFO_FIELD = "h"; RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD = "k";
        RamblerDynamicConfig.PCN_PERFORM_ACTION_METHOD = "y"; RamblerDynamicConfig.PCN_GET_SURROUNDING_METHOD = "l"; RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD = "n";
        RamblerDynamicConfig.PDX_AFTER_CURSOR_METHOD = "m"; RamblerDynamicConfig.AP_CONTROLLER_CLASS = "mwv"; RamblerDynamicConfig.AP_CONTROLLER_ORDER_HELPER_FIELD = "g";
        RamblerDynamicConfig.AP_CONTROLLER_REGISTER_METHOD = "g"; RamblerDynamicConfig.AP_ORDER_HELPER_CLASS = "mwg"; RamblerDynamicConfig.AP_ORDER_HELPER_CATALOG_FIELD = "c";
        RamblerDynamicConfig.AP_IMMUTABLE_SET_CLASS = "wpa"; RamblerDynamicConfig.AP_IMMUTABLE_SET_COPY_METHOD = "n"; RamblerDynamicConfig.AP_DESCRIPTOR_CLASS = "mtr";
        RamblerDynamicConfig.AP_DESCRIPTOR_BUILDER_FACTORY_METHOD = "c"; RamblerDynamicConfig.AP_BUILDER_BASE_CLASS = "mtm"; RamblerDynamicConfig.AP_BUILDER_CONCRETE_CLASS = "mtm";
        RamblerDynamicConfig.AP_BUILDER_TOKEN_METHOD = "l"; RamblerDynamicConfig.AP_BUILDER_RUNNABLE_METHOD = "q"; RamblerDynamicConfig.AP_BUILDER_BUILD_METHOD = "a";
        RamblerDynamicConfig.AP_BUILDER_ICON_FIELD = "c"; RamblerDynamicConfig.AP_BUILDER_LABEL_FIELD = "d"; RamblerDynamicConfig.AP_TO_BUILDER_METHOD = "d";
        RamblerDynamicConfig.AP_BUILDER_ICON_RES_METHOD = "i"; RamblerDynamicConfig.AP_BUILDER_PRESS_KEY_METHOD = "p"; RamblerDynamicConfig.AP_BUILDER_ACTIONS_FIELD = "a";
        RamblerDynamicConfig.AP_ACTION_ENUM_CLASS = "qae"; RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD = "g"; RamblerDynamicConfig.SPACEBAR_LP_EVENT_ACTION_FIELD = "a";
        RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD = "c"; RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD = "e"; RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD = "ac";
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "ag"; RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = "C"; RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = "fhv";
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = "c"; RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = "h";
        RamblerDynamicConfig.AT_MENTION_IME_ACTIVE_BUNDLE_METHOD = "ah"; RamblerDynamicConfig.AT_MENTION_TEXT_CANDIDATES_UPDATED_METHOD = "K";
        RamblerDynamicConfig.AT_MENTION_BUNDLE_WRAPPER_FIELD = "k"; RamblerDynamicConfig.AT_MENTION_WRAPPER_CONTROLLER_FIELD = "s";
        RamblerDynamicConfig.AT_MENTION_WRAPPER_ACTIVE_METHOD = "p"; RamblerDynamicConfig.AT_MENTION_CONTROLLER_APPEND_METHOD = "c";
        RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS = "owu"; RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS = "owr";
        RamblerDynamicConfig.AT_MENTION_BUILDER_COPY_METHOD = "b"; RamblerDynamicConfig.AT_MENTION_WRAPPER_KEYBOARD_FIELD = "d";
        RamblerDynamicConfig.AT_MENTION_KEYBOARD_GET_STATES_METHOD = "en"; RamblerDynamicConfig.AT_MENTION_KEYBOARD_HAS_STATE_METHOD = "eA";
        RamblerDynamicConfig.AT_MENTION_KEYBOARD_CHANGE_STATE_METHOD = "ev"; RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_CLASS = "pga";
        RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_GET_INSTANCE_METHOD = "F"; RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_GET_CURRENT_METHOD = "C";
        RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_SWITCH_METHOD = "l"; RamblerDynamicConfig.VOICE_ORB_ENABLED_ENTRIES_CLASS = "peu";
        RamblerDynamicConfig.VOICE_ORB_ENABLED_ENTRIES_METHOD = "a"; RamblerDynamicConfig.VOICE_ORB_SWITCH_SOURCE_CLASS = "pfi"; RamblerDynamicConfig.VOICE_ORB_SWITCH_SOURCE_FIELD = "c";
        RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLASS = "msg"; RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD = "p";
        RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLOSE_METHOD = "k"; RamblerDynamicConfig.VOICE_TOOLBAR_RAMBLER_SELECTOR_CLASS = "nca";
        RamblerDynamicConfig.VOICE_TOOLBAR_RAMBLER_SELECTOR_METHOD = "b"; RamblerDynamicConfig.VOICE_TOOLBAR_EVENT_SOURCE_FIELD = "l";
        RamblerDynamicConfig.VOICE_TOOLBAR_ACCESS_POINT_SOURCE_CLASS = "mua"; RamblerDynamicConfig.VOICE_TOOLBAR_ACCESS_POINT_SOURCE_FIELD = "a";
        RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_GET_METHOD = "d"; RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_LIST_FIELD = "a";
        RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_IS_RAMBLER_METHOD = "t"; RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_END_RAMBLER_METHOD = "g";
        RamblerDynamicConfig.VOICE_TOOLBAR_MODE_ENUM_CLASS = "mqz"; RamblerDynamicConfig.VOICE_TOOLBAR_MODE_ENUM_VOICE_FIELD = "c"; RamblerDynamicConfig.UNDO_EXTENSION_CLASS = "ryr";
        RamblerDynamicConfig.UNDO_EXTENSION_STACK_FIELD = "c"; RamblerDynamicConfig.UNDO_EXTENSION_SUSPENDED_FIELD = "f"; RamblerDynamicConfig.UNDO_EXTENSION_STEP_METHOD = "u";
        RamblerDynamicConfig.UNDO_STACK_GET_RANGE_METHOD = "b"; RamblerDynamicConfig.UNDO_RANGE_OLDER_FIELD = "b"; RamblerDynamicConfig.UNDO_RANGE_NEWER_FIELD = "c";
        RamblerDynamicConfig.UNDO_RANGE_CURRENT_ID_FIELD = "d"; RamblerDynamicConfig.LATIN_IME_RESULT_LIST_FIELD = "b"; RamblerDynamicConfig.LATIN_IME_TOKEN_TEXT_FIELD = "c";
        RamblerDynamicConfig.LATIN_IME_TOKEN_FINAL_FIELD = "d"; RamblerDynamicConfig.LATIN_IME_TOKEN_PARTIAL_FIELD = "e"; RamblerDynamicConfig.OFFLINE_EVENT_KEYDATA_FIELD = "b";
        RamblerDynamicConfig.OFFLINE_KEYDATA_CODE_FIELD = "c"; RamblerDynamicConfig.PREF_FRAG_FIND_PREFERENCE_METHOD = "d"; RamblerDynamicConfig.PREF_SET_SUMMARY_METHOD = "n";
        RamblerDynamicConfig.PREF_SET_ENABLED_METHOD = "L"; RamblerDynamicConfig.PREF_FRAGMENT_FIELD = "t"; RamblerDynamicConfig.SELECTOR_LISTENER_FIELD = "c";
        RamblerDynamicConfig.SELECTOR_EXTRA_CLICK_METHOD = "an"; RamblerDynamicConfig.TWO_STATE_SET_CHECKED_METHOD = "k"; RamblerDynamicConfig.VOICE_ICON_REFRESH_METHOD = "a";
        RamblerDynamicConfig.VOICE_ICON_CONTEXT_FIELD = "b"; RamblerDynamicConfig.VOICE_ICON_STATE_FIELD = "d";
    }

    public static void setupOkiFlagFields() {
        RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName"; RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD = "recompute"; RamblerDynamicConfig.FLAG_NOTIFY_METHOD = "notifyListeners";
    }
    public static void setupRenamedWaveformFields() {
        RamblerDynamicConfig.DRAWABLE_SHADER_FIELD = "renamedShader"; RamblerDynamicConfig.DRAWABLE_CORNER_RADIUS_FIELD = "renamedRadius";
        RamblerDynamicConfig.SHADER_PROCESSING_FIELD = "renamedProc"; RamblerDynamicConfig.SHADER_COLLAPSING_FIELD = "renamedCollapse";
        RamblerDynamicConfig.SHADER_EXIT_FADE_FIELD = "renamedFade"; RamblerDynamicConfig.SHADER_GLOBAL_ALPHA_FIELD = "renamedAlpha";
    }
    public static void setupShaderFieldsShort() {
        RamblerDynamicConfig.DRAWABLE_SHADER_FIELD = "shader"; RamblerDynamicConfig.DRAWABLE_CORNER_RADIUS_FIELD = "radius";
        RamblerDynamicConfig.SHADER_PROCESSING_FIELD = "proc"; RamblerDynamicConfig.SHADER_COLLAPSING_FIELD = "collapse";
        RamblerDynamicConfig.SHADER_EXIT_FADE_FIELD = "exitFade"; RamblerDynamicConfig.SHADER_GLOBAL_ALPHA_FIELD = "alpha";
    }

    public static void clearPrefs(Context ctx) {
        if (ctx == null) return;
        SharedPreferences[] list = {
            RamblerEnhancementsSettings.preferencesOrNull(ctx), RamblerEnhancementsSettings.defaultPreferencesOrNull(ctx),
            RamblerWaveformSettings.preferencesOrNull(ctx), HexOfflineSettings.preferencesOrNull(ctx),
            ctx.getSharedPreferences(RamblerEnhancementsSettings.GBOARD_PATCHES_PREF_FILE, Context.MODE_PRIVATE)
        };
        for (SharedPreferences p : list) if (p != null) p.edit().clear().commit();
    }

    public static void resetAllRuntimes(Context ctx) {
        Runnable[] resets = {
            RamblerWaveformRuntime::clearForTesting, RamblerLegacyWaveformRuntime::clearForTesting, RamblerFlagRuntime::clearForTesting,
            RamblerPreferenceLauncher::clearForTesting, RamblerCustomInstructionRules::clearForTesting, RamblerTextPipeline::clearForTesting,
            RamblerDictationStats::clearForTesting, () -> RamblerMuseStatsBridge.setBackendForTesting(null), RamblerHiddenFlagOverrideRuntime::resetForTesting,
            RamblerEnhancementsSettings::clearGboardBridgeForTesting, () -> RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null),
            () -> RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(null), RamblerSpacebarTrigger::resetForTesting,
            RamblerVoiceOrbRuntime::resetForTesting, () -> RamblerVoiceOrbLanguageBridge.setBackendForTesting(null), RamblerVoiceCommandRuntime::resetForTesting,
            RamblerToolbarAccessPoint::clearCacheForTesting, RamblerAtMentionStore::resetCacheForTesting, RamblerSwiftKeyShortcutsStore::resetCacheForTesting,
            RamblerAtMentionStripRuntime::resetSessionForTesting, RamblerAtMentionStripRuntime::resetStripCaseForTesting,
            RamblerSwiftKeyStripCase::resetForTesting, RamblerSwiftKeyStripRecase::resetForTesting, RamblerStripMacroResolver::resetClockForTesting,
            RamblerLearnedFixesTracker::clearForTesting, RamblerRowSwipeRuntime::resetForTesting, RamblerDictationSounds::clearForTesting,
            RamblerEnhancementsActivity::resetOtaStateForTesting, RamblerOfflineVoiceSelectorRuntime::resetVoiceIconStateForTesting,
            RamblerOfflineVoiceController::resetForTesting, RamblerStandardVoiceRuntime::resetForTesting, RamblerVoiceTranslateSheet::dismiss, RamblerVoiceTranslateStripOverlay::onInputViewFinished, RamblerMicWheelRuntime::resetForTesting,
            RamblerVoiceTranslateRuntime::clearPendingUndo, () -> RamblerVoiceTranslateEngine.setOfflineBackend(null),
            () -> RamblerVoiceTranslateEngine.setHttpTransportForTesting(null), RamblerByokCleanupEngine::resetForTesting,
            RamblerDirectAsrModelManager::resetForTesting, RamblerDirectAsrEngine::resetForTesting, RamblerDirectAsrController::resetForTesting,
            RamblerBanglaAiSheet::dismiss, HexInlineMenuView::dismiss, () -> GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(null),
            () -> { GboardRamblerScriptFix.jvmLayoutKind = 0; GboardRamblerScriptFix.setActiveGboardKeyboard(null, null); },
            GboardRamblerLiteScriptRuntime::resetActiveKeyboardModeForTesting, GboardRamblerSegmentLock::resetPin,
            RamblerPrefCache::resetAllForTesting, RamblerReflect::clearCache
        };
        for (Runnable r : resets) try { r.run(); } catch (Throwable ignored) {}
        if (ctx != null) clearPrefs(ctx);
        resetDynamicConfig();
    }

    public static EditorInfo editor(String pkg, int it, int im) { EditorInfo i = new EditorInfo(); i.packageName = pkg; i.fieldId = 42; i.inputType = it; i.imeOptions = im; return i; }
    public static EditorInfo textEditor(String pkg) { return editor(pkg, InputType.TYPE_CLASS_TEXT, 0); }
    public static void idle() { ShadowLooper.idleMainLooper(); }
    public static void idle(long ms) { ShadowLooper.idleMainLooper(ms, TimeUnit.MILLISECONDS); }
    public static void layoutView(View v, int w, int h) { v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)); v.layout(0, 0, w, h); }
    public static void layoutAtMost(View v, int w, int h) { v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.AT_MOST), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.AT_MOST)); v.layout(0, 0, v.getMeasuredWidth(), v.getMeasuredHeight()); }
    public static Bitmap drawBitmap(View v) { Bitmap b = Bitmap.createBitmap(Math.max(1, v.getWidth()), Math.max(1, v.getHeight()), Bitmap.Config.ARGB_8888); v.draw(new Canvas(b)); return b; }
    public static void dispatchTouch(View v, long d, long e, int a, float x, float y) { MotionEvent ev = MotionEvent.obtain(d, e, a, x, y, 0); try { v.onTouchEvent(ev); } finally { ev.recycle(); } }
    public static void tap(View v, float x, float y) { long t = SystemClock.uptimeMillis(); dispatchTouch(v, t, t, MotionEvent.ACTION_DOWN, x, y); dispatchTouch(v, t, t + 25L, MotionEvent.ACTION_UP, x, y); }
    public static void tapCenter(View v) { tap(v, v.getWidth() * 0.5f, v.getHeight() * 0.5f); }
    public static void tapBtn(RamblerFloatingVoiceToolbarView v, int id) {
        RectF r = v.getButtonBoundsForTesting(id); assertFalse("Button " + id + " rect must be laid out", r.isEmpty());
        long t = SystemClock.uptimeMillis(); dispatchTouch(v, t, t, MotionEvent.ACTION_DOWN, r.centerX(), r.centerY()); dispatchTouch(v, t, t + 30L, MotionEvent.ACTION_UP, r.centerX(), r.centerY());
    }
    public static void drag(View v, float x0, float y0, float x1, float y1, long dtMs) {
        long t = SystemClock.uptimeMillis(); dispatchTouch(v, t, t, MotionEvent.ACTION_DOWN, x0, y0);
        dispatchTouch(v, t, t + Math.max(10L, dtMs / 2L), MotionEvent.ACTION_MOVE, x1, y1);
        dispatchTouch(v, t, t + Math.max(20L, dtMs), MotionEvent.ACTION_UP, x1, y1);
    }

    public static String collectText(View v) { StringBuilder sb = new StringBuilder(); collectTextRec(v, sb, false); return sb.toString(); }
    public static String collectVisibleText(View v) { StringBuilder sb = new StringBuilder(); collectTextRec(v, sb, true); return sb.toString(); }
    private static void collectTextRec(View v, StringBuilder sb, boolean skipGone) {
        if (v == null || (skipGone && v.getVisibility() == View.GONE)) return;
        if (v instanceof TextView && ((TextView) v).getText() != null) sb.append(((TextView) v).getText()).append('\n');
        if (v instanceof ViewGroup) { ViewGroup vg = (ViewGroup) v; for (int i = 0; i < vg.getChildCount(); i++) collectTextRec(vg.getChildAt(i), sb, skipGone); }
    }
    public static <T extends View> List<T> findViews(View r, Class<T> t) { List<T> o = new ArrayList<>(); findViewsRec(r, t, o); return o; }
    private static <T extends View> void findViewsRec(View v, Class<T> t, List<T> o) {
        if (v == null) return; if (t.isInstance(v)) o.add(t.cast(v));
        if (v instanceof ViewGroup) { ViewGroup vg = (ViewGroup) v; for (int i = 0; i < vg.getChildCount(); i++) findViewsRec(vg.getChildAt(i), t, o); }
    }
    public static TextView findTextContaining(View r, String n) { for (TextView tv : findViews(r, TextView.class)) if (tv.getText() != null && tv.getText().toString().contains(n)) return tv; return null; }
    public static TextView findTextExact(View r, String e) { for (TextView tv : findViews(r, TextView.class)) if (e.equals(String.valueOf(tv.getText()))) return tv; return null; }
    public static Button findButtonByText(View r, String n) { for (Button b : findViews(r, Button.class)) if (b.getText() != null && b.getText().toString().contains(n)) return b; return null; }
    public static Switch findSwitchForRowText(View r, String title) {
        if (!(r instanceof ViewGroup)) return null;
        ViewGroup vg = (ViewGroup) r;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c instanceof ViewGroup && collectText(c).contains(title)) { List<Switch> sw = findViews(c, Switch.class); if (sw.size() == 1) return sw.get(0); }
            Switch nested = findSwitchForRowText(c, title); if (nested != null) return nested;
        }
        return null;
    }

    public static final class ForwardingWindow extends Window {
        private final Window delegate; private final View customDecor;
        public ForwardingWindow(Context c, Window d, View dec) { super(c); delegate = d; customDecor = dec; }
        @Override public View getDecorView() { return customDecor; } @Override public View peekDecorView() { return customDecor; }
        @Override public <T extends View> T findViewById(int id) { return customDecor.findViewById(id); }
        @Override public boolean isFloating() { return delegate != null && delegate.isFloating(); }
        @Override public LayoutInflater getLayoutInflater() { return delegate.getLayoutInflater(); } @Override public View getCurrentFocus() { return null; }
        @Override public void setContentView(int r) {} @Override public void setContentView(View v) {} @Override public void setContentView(View v, ViewGroup.LayoutParams p) {}
        @Override public void addContentView(View v, ViewGroup.LayoutParams p) {} @Override public void setTitle(CharSequence t) {} @Override public void setTitleColor(int c) {}
        @Override public void openPanel(int f, KeyEvent e) {} @Override public void closePanel(int f) {} @Override public void togglePanel(int f, KeyEvent e) {}
        @Override public void invalidatePanelMenu(int f) {} @Override public boolean performPanelShortcut(int f, int k, KeyEvent e, int fl) { return false; }
        @Override public boolean performPanelIdentifierAction(int f, int id, int fl) { return false; } @Override public void closeAllPanels() {}
        @Override public boolean performContextMenuIdentifierAction(int id, int fl) { return false; } @Override public void onConfigurationChanged(Configuration c) {}
        @Override public void setBackgroundDrawable(Drawable d) {} @Override public void setFeatureDrawableResource(int f, int r) {}
        @Override public void setFeatureDrawableUri(int f, Uri u) {} @Override public void setFeatureDrawable(int f, Drawable d) {}
        @Override public void setFeatureDrawableAlpha(int f, int a) {} @Override public void setFeatureInt(int f, int v) {} @Override public void takeKeyEvents(boolean g) {}
        @Override public boolean superDispatchKeyEvent(KeyEvent e) { return false; } @Override public boolean superDispatchKeyShortcutEvent(KeyEvent e) { return false; }
        @Override public boolean superDispatchTouchEvent(MotionEvent e) { return false; } @Override public boolean superDispatchTrackballEvent(MotionEvent e) { return false; }
        @Override public boolean superDispatchGenericMotionEvent(MotionEvent e) { return false; } @Override public Bundle saveHierarchyState() { return new Bundle(); }
        @Override public void restoreHierarchyState(Bundle s) {} @Override protected void onActive() {} @Override public void setChildDrawable(int f, Drawable d) {}
        @Override public void setChildInt(int f, int v) {} @Override public boolean isShortcutKey(int k, KeyEvent e) { return false; }
        @Override public void setVolumeControlStream(int s) {} @Override public int getVolumeControlStream() { return 0; }
        @Override public void setStatusBarColor(int c) {} @Override public int getStatusBarColor() { return 0; }
        @Override public void setNavigationBarColor(int c) {} @Override public int getNavigationBarColor() { return 0; }
        @Override public void setDecorCaptionShade(int d) {} @Override public void setResizingCaptionDrawable(Drawable d) {}
        @Override public void takeSurface(SurfaceHolder.Callback2 cb) {} @Override public void takeInputQueue(InputQueue.Callback cb) {}
        @Override public void setNavigationBarDividerColor(int c) {} @Override public WindowInsetsController getInsetsController() { return null; }
    }

    public static final class RecInputConn extends BaseInputConnection {
        public final StringBuilder beforeBuf = new StringBuilder(), afterBuf = new StringBuilder(), composing = new StringBuilder(), committed = new StringBuilder();
        public final List<String> ops = new ArrayList<>(); public final List<Integer> sentKeyCodes = new ArrayList<>(), contextMenuActions = new ArrayList<>();
        public String selected = ""; public boolean enterKeySent, returnNullText, strictDelete, rejectNextCommit;
        public int readCalls, mutateCalls, beforeCalls, afterCalls, deleteCalls, deleteCount, finishComposingCount, lastDeletedLeft, lastDeletedRight, lastEditorAction;
        public RecInputConn(View v, String init) { super(v, true); if (init != null) beforeBuf.append(init); }
        public RecInputConn(Context c) { this(new View(c), ""); }
        public String getText() { return beforeBuf.toString(); }
        public void setText(String s) { beforeBuf.setLength(0); if (s != null) beforeBuf.append(s); }
        public int totalIpcCount() { return beforeCalls + afterCalls; }
        public void resetCounts() { readCalls = mutateCalls = beforeCalls = afterCalls = deleteCalls = deleteCount = finishComposingCount = 0; }
        @Override public CharSequence getSelectedText(int f) { readCalls++; return (selected == null || selected.isEmpty()) ? null : selected; }
        @Override public SurroundingText getSurroundingText(int left, int right, int flags) {
            if (returnNullText) return null;
            String before = getTextBeforeCursor(left, flags).toString();
            String selection = selected == null ? "" : selected;
            return new SurroundingText(before + selection + getTextAfterCursor(right, flags), before.length(),
                    before.length() + selection.length(), beforeBuf.length() - before.length());
        }
        @Override public ExtractedText getExtractedText(ExtractedTextRequest request, int flags) {
            if (returnNullText) return null;
            ExtractedText result = new ExtractedText();
            result.selectionStart = beforeBuf.length();
            result.selectionEnd = result.selectionStart + (selected == null ? 0 : selected.length());
            result.text = getText() + (selected == null ? "" : selected) + afterBuf;
            return result;
        }
        @Override public boolean setSelection(int start, int end) {
            String text = getText() + (selected == null ? "" : selected) + afterBuf;
            if (start < 0 || start > end || end > text.length()) return false;
            ops.add("select(" + start + "," + end + ")");
            setText(text.substring(0, start));
            selected = text.substring(start, end);
            afterBuf.setLength(0); afterBuf.append(text.substring(end));
            return true;
        }
        @Override public CharSequence getTextBeforeCursor(int n, int f) { readCalls++; beforeCalls++; return returnNullText ? null : ((n <= 0 || beforeBuf.length() == 0) ? "" : beforeBuf.substring(Math.max(0, beforeBuf.length() - n))); }
        @Override public CharSequence getTextAfterCursor(int n, int f) { readCalls++; afterCalls++; return returnNullText ? null : ((n <= 0 || afterBuf.length() == 0) ? "" : afterBuf.substring(0, Math.min(afterBuf.length(), n))); }
        @Override public boolean beginBatchEdit() { ops.add("beginBatch"); return true; }
        @Override public boolean endBatchEdit() { ops.add("endBatch"); return true; }
        @Override public boolean setComposingText(CharSequence t, int p) { composing.setLength(0); if (t != null) composing.append(t); return true; }
        @Override public boolean finishComposingText() { finishComposingCount++; if (composing.length() > 0) { beforeBuf.append(composing); committed.append(composing); composing.setLength(0); } return true; }
        @Override public boolean deleteSurroundingTextInCodePoints(int b, int a) { return deleteSurroundingText(b, a); }
        @Override public boolean deleteSurroundingText(int b, int a) {
            mutateCalls++; deleteCalls++; deleteCount += Math.max(0, b); lastDeletedLeft = b; lastDeletedRight = a; ops.add("delete(" + b + "," + a + ")");
            if (strictDelete && ((b > 0 && b > beforeBuf.length()) || (a > 0 && a > afterBuf.length()))) return false;
            if (b > 0 && beforeBuf.length() > 0) beforeBuf.delete(beforeBuf.length() - Math.min(b, beforeBuf.length()), beforeBuf.length());
            if (b > 0 && committed.length() > 0) committed.delete(committed.length() - Math.min(b, committed.length()), committed.length());
            if (a > 0 && afterBuf.length() > 0) afterBuf.delete(0, Math.min(a, afterBuf.length()));
            return true;
        }
        @Override public boolean commitText(CharSequence t, int p) {
            if (rejectNextCommit) return false;
            mutateCalls++; ops.add("commit"); composing.setLength(0);
            if (selected != null && !selected.isEmpty()) selected = "";
            if (t != null) { beforeBuf.append(t); committed.append(t); }
            return true;
        }
        @Override public boolean performEditorAction(int a) { lastEditorAction = a; return true; }
        @Override public boolean sendKeyEvent(KeyEvent ev) { if (ev != null && ev.getAction() == KeyEvent.ACTION_DOWN) { sentKeyCodes.add(ev.getKeyCode()); if (ev.getKeyCode() == KeyEvent.KEYCODE_ENTER) enterKeySent = true; } return true; }
        @Override public boolean performContextMenuAction(int id) { contextMenuActions.add(id); return true; }
    }

    public static final class FakeCandidate {
        public CharSequence a, b; public String c; public Object m; public int w = 1; public final String decoderMeta;
        public FakeCandidate(CharSequence a, CharSequence b, Object m, int w) { this(a, b, m, w, "default"); }
        public FakeCandidate(CharSequence a, CharSequence b, Object m, int w, String meta) { this.a = a; this.b = b; this.c = a == null ? null : a.toString(); this.m = m; this.w = w; this.decoderMeta = meta; }
    }
    public static final class FakeBuilder {
        public CharSequence a, b; public String c; public boolean f; public int k, l, w = 1; public Object m; public String decoderMeta = "default";
        public FakeBuilder() {}
        public void b(FakeCandidate o) { a = o.a; b = o.b; c = o.c; m = o.m; w = o.w; decoderMeta = o.decoderMeta; }
        public FakeCandidate a() { return new FakeCandidate(a, b, m, w, decoderMeta); }
    }
    public static final class FakeKeyboard {
        public long state; public boolean supportsCapsLock = true; public final List<String> evLog = new ArrayList<>();
        public long en() { return state; }
        public boolean eA(long mask) { return mask != RamblerSwiftKeyStripCase.KEYBOARD_CAPS_LOCK || supportsCapsLock; }
        public void ev(long mask, boolean en) { evLog.add(mask + ":" + en); if (en) state |= mask; else state &= ~mask; }
    }
    public static final class FakeController {
        public final List<Object> lastShown = new ArrayList<>(); public Object lastBest; public boolean lastHasMore, pendingClear, enforceGboardClearGate; public int appendCalls;
        public void c(List<?> list, FakeCandidate best, boolean hasMore) {
            appendCalls++;
            if (!enforceGboardClearGate || pendingClear) { lastShown.clear(); pendingClear = false; if (list != null) lastShown.addAll(list); lastBest = best; lastHasMore = hasMore; return; }
            if (list == null || list.isEmpty() || lastShown.size() >= 3) return;
            boolean wasEmpty = lastShown.isEmpty(); int limit = Math.min(3 - lastShown.size(), list.size());
            for (int i = 0; i < limit; i++) lastShown.add(list.get(i));
            if (wasEmpty) { lastBest = best; lastHasMore = hasMore; }
        }
    }
    public static final class FakeWrapper { public final FakeController s = new FakeController(); public final FakeKeyboard d = new FakeKeyboard(); public boolean p() { return true; } }
    public static final class FakeBundle {
        public final FakeWrapper k = new FakeWrapper(); public int kCalls; public boolean lastKHasCandidates, mirrorRealGboardClear; public Runnable onEffectiveTrue;
        public void K(boolean has) {
            kCalls++;
            if (mirrorRealGboardClear) {
                lastKHasCandidates = has; if (has) k.s.pendingClear = true;
                RamblerAtMentionStripRuntime.onTextCandidatesUpdated(this, has); if (has && onEffectiveTrue != null) onEffectiveTrue.run();
            } else {
                boolean eff = RamblerAtMentionStripRuntime.onTextCandidatesUpdated(this, has); lastKHasCandidates = eff;
                if (eff && onEffectiveTrue != null) onEffectiveTrue.run();
            }
        }
    }
    public static final class FakeDelegate { public final FakeBundle a; public FakeDelegate(FakeBundle a) { this.a = a; } }
    public static final class AlternateDelegate { public final FakeBundle a; public AlternateDelegate(FakeBundle a) { this.a = a; } }
    public static final class FakeKeyData { public final int c; public final Object e; public FakeKeyData(int c, Object e) { this.c = c; this.e = e; } }
    public static final class FakeEvent { public final FakeKeyData[] b; public FakeEvent(FakeKeyData... data) { this.b = data; } }
    public static void deliverStockCandidates(FakeBundle b, FakeDelegate d, List<FakeCandidate> orig, FakeCandidate best, boolean more) {
        b.k.s.pendingClear = true; if (!RamblerAtMentionStripRuntime.onNativeAppendTextCandidates(d, orig, best, more)) b.k.s.c(orig, best, more);
    }

    public static final class FakeImeService extends InputMethodService {
        public FakeBundle bundle; public RecInputConn ic; public InputConnection customIc; public FrameLayout decorView; public Dialog dialog; public EditorInfo editorInfo;
        public FakeImeService() {}
        public FakeImeService(Context base, FakeBundle bundle, RecInputConn ic) {
            attachBaseContext(base); this.bundle = bundle; this.ic = ic;
            this.decorView = new FrameLayout(base); this.decorView.layout(0, 0, 1080, 1920);
            this.dialog = new Dialog(base) { @Override public Window getWindow() { return new ForwardingWindow(base, super.getWindow(), decorView); } };
        }
        public FakeImeService(Context base, InputConnection ic, EditorInfo info) { attachBaseContext(base); this.customIc = ic; this.editorInfo = info; }
        public void initBuffer(String t) { ic = new RecInputConn(new View(this), t); }
        public FakeBundle ah() { return bundle; }
        @Override public Dialog getWindow() { return dialog; }
        @Override public InputConnection getCurrentInputConnection() { return customIc != null ? customIc : ic; }
        @Override public EditorInfo getCurrentInputEditorInfo() { return editorInfo != null ? editorInfo : super.getCurrentInputEditorInfo(); }
    }

    public static final class ImeHarness {
        public final FakeImeService service; public final ViewGroup decorView; public final FrameLayout inputArea;
        public final View primaryInputView; public final RecInputConn ic; public final EditorInfo editorInfo; public final Dialog dialog;
        public ImeHarness(FakeImeService s, Dialog d, ViewGroup dv, FrameLayout ia, View pi, RecInputConn ic, EditorInfo ei) {
            service = s; dialog = d; decorView = dv; inputArea = ia; primaryInputView = pi; this.ic = ic; editorInfo = ei;
        }
        public void layoutOverlay() { FrameLayout o = RamblerVoiceOrbRuntime.getOverlayContainerForTesting(); if (o != null) layoutView(o, decorView.getWidth(), decorView.getHeight()); }
    }

    public static ImeHarness createImeHarness(Context ctx, int w, int h, Activity attachedHost) {
        FakeImeService svc = Robolectric.buildService(FakeImeService.class).create().get();
        Context uiCtx = attachedHost != null ? attachedHost : ctx;
        Dialog dialog = new Dialog(uiCtx); FrameLayout inputArea = new FrameLayout(uiCtx); inputArea.setId(android.R.id.inputArea);
        View primary = new View(uiCtx); inputArea.addView(primary, new FrameLayout.LayoutParams(w, 600)); dialog.setContentView(inputArea);
        if (attachedHost != null) dialog.show();
        ViewGroup decor = (ViewGroup) dialog.getWindow().getDecorView(); layoutView(decor, w, h);
        RecInputConn ic = new RecInputConn(primary, ""); EditorInfo info = textEditor(null);
        svc.dialog = dialog; svc.ic = ic; svc.editorInfo = info; RamblerVoiceOrbRuntime.onInputViewStarted(svc, info);
        return new ImeHarness(svc, dialog, decor, inputArea, primary, ic, info);
    }

    public static List<RamblerVoiceOrbLanguageBridge.LanguageOption> sampleLanguages(int count) {
        String[][] specs = {
            {"US", "English (US)", "en-US", "qwerty"}, {"\u09ac\u09be\u0982\u09b2\u09be", "\u09ac\u09be\u0982\u09b2\u09be", "bn-BD", "ime_bengali_bangladesh"},
            {"abc\u2192\u09ac\u09be\u0982", "Bangla (abc\u2192\u09ac\u09be\u0982)", "bn-XU", "transliteration"},
            {"HI", "Hindi", "hi-IN", "hindi"}, {"AR", "Arabic", "ar", "arabic"}, {"ES", "Spanish", "es-ES", "qwerty"}
        };
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> list = new ArrayList<>(count);
        for (int i = 0; i < count && i < specs.length; i++) list.add(new RamblerVoiceOrbLanguageBridge.LanguageOption("entry_" + i, specs[i][0], specs[i][1], specs[i][2], specs[i][3], i == 0));
        return list;
    }

    public static class FakeLanguageBackend implements RamblerVoiceOrbLanguageBridge.Backend {
        public final List<RamblerVoiceOrbLanguageBridge.LanguageOption> options; public RamblerVoiceOrbLanguageBridge.LanguageOption active;
        public FakeLanguageBackend(List<RamblerVoiceOrbLanguageBridge.LanguageOption> initial) { options = new ArrayList<>(initial); active = initial.isEmpty() ? null : initial.get(0); }
        @Override public List<RamblerVoiceOrbLanguageBridge.LanguageOption> getEnabledLanguages(Context ctx) {
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> copy = new ArrayList<>(options.size());
            for (RamblerVoiceOrbLanguageBridge.LanguageOption o : options) copy.add(o.withActive(active != null && o.badge.equals(active.badge)));
            return Collections.unmodifiableList(copy);
        }
        @Override public RamblerVoiceOrbLanguageBridge.LanguageOption getActiveLanguage(Context ctx) { return active; }
        @Override public boolean switchTo(Context ctx, RamblerVoiceOrbLanguageBridge.LanguageOption o) { if (o == null) return false; active = o.withActive(true); return true; }
        @Override public boolean openNativeVoiceToolbar(Context ctx) { return true; } @Override public boolean exitNativeVoiceToolbar(Context ctx) { return true; }
    }

    public static final class FakeMuseBackend implements RamblerMuseStatsBridge.Backend {
        public final List<String> words = new ArrayList<>(); public String customInstruction = ""; public boolean addWordsOk = true;
        public final AtomicReference<Context> capturedCtx = new AtomicReference<>();
        public FakeMuseBackend(String... init) { Collections.addAll(words, init); }
        @Override public List<String> readWords(Context c) { return new ArrayList<>(words); }
        @Override public boolean addWords(Context c, Collection<String> w) { capturedCtx.set(c); if (!addWordsOk) return false; for (String x : w) if (!words.contains(x)) words.add(x); return true; }
        @Override public boolean removeWord(Context c, String w) { return words.remove(w); }
        @Override public boolean clearAllWords(Context c) { words.clear(); return true; }
        @Override public String readCustomInstruction(Context c) { return customInstruction; }
        @Override public boolean writeCustomInstruction(Context c, String v) { customInstruction = v; return true; }
    }

    public static final class FakePdx {
        private final CharSequence before, selected, after;
        public FakePdx(CharSequence b, CharSequence s, CharSequence a) { before = b; selected = s; after = a; }
        public CharSequence l() { return selected; } public CharSequence m() { return after; } public CharSequence n() { return before; }
        @Override public String toString() { return String.valueOf(before) + selected + after; }
    }
    public static final class FakePcn {
        public EditorInfo editorInfo; public String before = "", selected = "", after = ""; public int lastPerformedAction, readCalls;
        public FakePcn() { editorInfo = textEditor("com.example.notes"); } public FakePcn(EditorInfo ei) { editorInfo = ei; }
        public EditorInfo k() { return editorInfo; } public void y(int a) { lastPerformedAction = a; }
        public FakePdx l(int b, int a, int f) { readCalls++; return new FakePdx(before, selected, after); }
    }

    public interface FakeSelectorCallback { void a(); }
    public static class FakeTwoStatePref { public boolean checked; public void k(boolean v) { checked = v; } }
    public static class FakeObfPreference { public String t; public CharSequence summary; public boolean enabled = true; public void n(CharSequence s) { summary = s; } public void L(boolean v) { enabled = v; } }
    public static class FakeObfTwoStatePref extends FakeObfPreference { public boolean checked; public void k(boolean v) { checked = v; } }
    public static final class FakeObfSelectorPref extends FakeObfTwoStatePref { public View.OnClickListener i; public FakeSelectorCallback c; public void an(View.OnClickListener l) { i = l; } }
    public static final class FakeVoiceFragment {
        private final Context ctx; private final Map<String, Object> prefs; private final View rootView;
        public FakeVoiceFragment(Context c, Map<String, Object> p) { this(c, p, null); }
        public FakeVoiceFragment(Context c, Map<String, Object> p, View r) { ctx = c; prefs = p; rootView = r; }
        public Context getContext() { return ctx; } public View getView() { return rootView; }
        public Object d(CharSequence k) { return k == null ? null : prefs.get(k.toString()); }
    }
    public static final class FakeR8VoiceFragment {
        private final Context ctx; private final Map<String, Object> prefs;
        public FakeR8VoiceFragment(Context c, Map<String, Object> p) { ctx = c; prefs = p; }
        public Context w() { return ctx; } public Object d(CharSequence k) { return k == null ? null : prefs.get(k.toString()); }
    }
    public static final class FakeToken { public String c; public boolean e; public FakeToken(String t, boolean i) { c = t; e = i; } }
    public static final class FakeLaaru { public List<FakeToken> b; public FakeLaaru(List<FakeToken> items) { b = items; } }
    public static final class FakeRealLaaryToken { public final String c; public final boolean d, e; public FakeRealLaaryToken(String c, boolean f, boolean v) { this.c = c; d = f; e = v; } }
    public static final class FakeRealLaaru { public final List<FakeRealLaaryToken> b; public FakeRealLaaru(List<FakeRealLaaryToken> b) { this.b = b; } }
    public static final class FakeSpacebarKeyData { public final int c; public final Object e; public FakeSpacebarKeyData(int c, Object e) { this.c = c; this.e = e; } }
    public static final class FakeSpacebarLangPicker { private final Context ctx; public boolean active = true; public FakeSpacebarLangPicker(Context c) { ctx = c; } public Context ac() { return ctx; } public boolean ag() { return active; } }
    public enum FakeSpacebarAction { PRESS, LONG_PRESS }
    public static final class FakeSpacebarEvent {
        public final FakeSpacebarAction a; public final FakeSpacebarKeyData kd;
        public FakeSpacebarEvent(FakeSpacebarKeyData kd) { this(kd, FakeSpacebarAction.LONG_PRESS); }
        public FakeSpacebarEvent(FakeSpacebarKeyData kd, FakeSpacebarAction a) { this.kd = kd; this.a = a; }
        public FakeSpacebarKeyData g() { return kd; }
    }
    public static final class FakeOkiFlag {
        public final String flagName; public final Object rawValue; public Object resolved; public int notifyCount;
        public FakeOkiFlag(String fn, Object rv) { flagName = fn; rawValue = rv; resolved = rv; }
        public boolean recompute() { Object n = RamblerFlagRuntime.applyResolvedFlag(this, rawValue); boolean ch = resolved == null ? n != null : !resolved.equals(n); resolved = n; return ch; }
        public void notifyListeners() { notifyCount++; }
    }

    public static final class DirectBootCtx extends ContextWrapper {
        public boolean locked; private final ContextWrapper deCtx;
        public DirectBootCtx(Context base) {
            super(base);
            this.deCtx = new ContextWrapper(base) {
                @Override public Context getApplicationContext() { return this; }
                @Override public SharedPreferences getSharedPreferences(String n, int m) { return super.getSharedPreferences("de_sim_" + n, m); }
            };
        }
        @Override public Context getApplicationContext() { return this; }
        @Override public SharedPreferences getSharedPreferences(String n, int m) { if (locked) throw new IllegalStateException("Simulated Direct Boot: CE storage locked"); return super.getSharedPreferences("ce_sim_" + n, m); }
        @Override public Context createDeviceProtectedStorageContext() { return deCtx; }
    }

    public static final class RecordingCanvas extends Canvas {
        public int circleCount, clipCount, greenDominantDots, drawOps, sweepGradientOps;
        public float lastNonGlowStrokeWidth, minX = Float.POSITIVE_INFINITY, maxX = Float.NEGATIVE_INFINITY, minY = Float.POSITIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY, maxCircleRadius;
        public final Set<Integer> observedRgbColors = new HashSet<>(); private final RectF pathBounds = new RectF();
        public void resetCounts() { circleCount = clipCount = greenDominantDots = drawOps = sweepGradientOps = 0; lastNonGlowStrokeWidth = maxCircleRadius = 0f; minX = minY = Float.POSITIVE_INFINITY; maxX = maxY = Float.NEGATIVE_INFINITY; observedRgbColors.clear(); }
        private void expand(float l, float t, float r, float b) { minX = Math.min(minX, Math.min(l, r)); maxX = Math.max(maxX, Math.max(l, r)); minY = Math.min(minY, Math.min(t, b)); maxY = Math.max(maxY, Math.max(t, b)); }
        private void recPaint(Paint p) {
            drawOps++; if (p == null) return; observedRgbColors.add(p.getColor() & 0x00FFFFFF);
            if (p.getShader() instanceof SweepGradient) sweepGradientOps++;
            if (p.getStyle() == Paint.Style.STROKE && Math.max(p.getAlpha(), Color.alpha(p.getColor())) > 140) lastNonGlowStrokeWidth = p.getStrokeWidth();
        }
        @Override public boolean clipPath(android.graphics.Path path) { clipCount++; return true; }
        @Override public void drawPath(android.graphics.Path p, Paint pt) { if (p == null) return; recPaint(pt); p.computeBounds(pathBounds, true); if (pathBounds.width() > 0f || pathBounds.height() > 0f) expand(pathBounds.left, pathBounds.top, pathBounds.right, pathBounds.bottom); }
        @Override public void drawLine(float x0, float y0, float x1, float y1, Paint pt) { assertTrue(Float.isFinite(x0) && Float.isFinite(y0) && Float.isFinite(x1) && Float.isFinite(y1)); recPaint(pt); expand(x0, y0, x1, y1); }
        @Override public void drawRect(float l, float t, float r, float b, Paint pt) { recPaint(pt); expand(l, t, r, b); }
        @Override public void drawRect(Rect r, Paint pt) { recPaint(pt); if (r != null) expand(r.left, r.top, r.right, r.bottom); }
        @Override public void drawRect(RectF r, Paint pt) { recPaint(pt); if (r != null) expand(r.left, r.top, r.right, r.bottom); }
        @Override public void drawRoundRect(RectF r, float rx, float ry, Paint pt) { if (r == null) return; assertTrue(Float.isFinite(r.left) && Float.isFinite(r.top) && Float.isFinite(r.right) && Float.isFinite(r.bottom) && Float.isFinite(rx) && Float.isFinite(ry)); recPaint(pt); expand(r.left, r.top, r.right, r.bottom); }
        @Override public void drawRoundRect(float l, float t, float r, float b, float rx, float ry, Paint pt) { recPaint(pt); expand(l, t, r, b); }
        @Override public void drawArc(RectF o, float s, float sw, boolean uc, Paint pt) { recPaint(pt); if (o != null && o.width() > 0f && o.height() > 0f) expand(o.left, o.top, o.right, o.bottom); }
        @Override public void drawOval(RectF o, Paint pt) { if (o != null && o.width() > 0f && o.height() > 0f) { recPaint(pt); expand(o.left, o.top, o.right, o.bottom); } }
        @Override public void drawCircle(float cx, float cy, float radius, Paint pt) {
            assertTrue(Float.isFinite(cx) && Float.isFinite(cy) && Float.isFinite(radius)); if (radius <= 0f) return;
            recPaint(pt); maxCircleRadius = Math.max(maxCircleRadius, radius); expand(cx - radius, cy - radius, cx + radius, cy + radius);
            if (pt != null && Color.alpha(pt.getColor()) > 0) { int c = pt.getColor(); circleCount++; if (Color.green(c) > Color.red(c) && Color.green(c) > Color.blue(c)) greenDominantDots++; }
        }
    }

    public static final class RenamedShaderState { public boolean renamedProc, renamedCollapse, renamedFade; public float renamedAlpha = 1.0f; }
    public static final class RenamedRamblerDrawable extends Drawable {
        public final RenamedShaderState renamedShader = new RenamedShaderState(); public float renamedRadius = 32f;
        @Override public void draw(Canvas c) {} @Override public void setAlpha(int a) {} @Override public void setColorFilter(ColorFilter cf) {} @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
    public static final class FakeShaderState { public boolean proc, collapse, exitFade; public float alpha = 1.0f; }
    public static final class FakeShaderDrawable extends Drawable {
        public final FakeShaderState shader = new FakeShaderState(); public float radius = 24f;
        @Override public void draw(Canvas c) {} @Override public void setAlpha(int a) {} @Override public void setColorFilter(ColorFilter cf) {} @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    public static void deleteRecursively(File f) { if (f == null || !f.exists()) return; File[] ch = f.listFiles(); if (ch != null) for (File c : ch) deleteRecursively(c); f.setWritable(true); f.delete(); }
    public static void writeUtf8(File f, String c) throws IOException { File p = f.getParentFile(); if (p != null && !p.exists()) p.mkdirs(); try (FileOutputStream fos = new FileOutputStream(f)) { fos.write(c.getBytes(StandardCharsets.UTF_8)); } }
    public static byte[] gzip(byte[] raw) throws IOException { ByteArrayOutputStream b = new ByteArrayOutputStream(); try (GZIPOutputStream gz = new GZIPOutputStream(b)) { gz.write(raw); } return b.toByteArray(); }
    public static byte[] buildZip(Object... pairs) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        try (ZipOutputStream z = new ZipOutputStream(b)) { for (int i = 0; i + 1 < pairs.length; i += 2) { z.putNextEntry(new ZipEntry((String) pairs[i])); z.write((byte[]) pairs[i + 1]); z.closeEntry(); } }
        return b.toByteArray();
    }
    public static void installStubPack(Context ctx, String packId) throws Exception {
        RamblerDirectAsrModelManager.ModelPackDescriptor p = RamblerOfflineModelCatalog.findPack(packId); assertNotNull(p);
        File d = RamblerDirectAsrModelManager.getPackDir(ctx, p.id); assertNotNull(d); assertTrue(d.exists() || d.mkdirs());
        for (String rel : p.requiredFiles) writeUtf8(new File(d, rel), "stub");
    }
    public static void assertThrows(Class<? extends Throwable> exType, Runnable action) {
        try { action.run(); fail("Expected " + exType.getSimpleName()); } catch (Throwable t) { if (!exType.isInstance(t)) fail("Expected " + exType.getSimpleName() + ", got " + t); }
    }
    public static Field declaredField(Class<?> cls, String name) throws Exception { Field f = cls.getDeclaredField(name); f.setAccessible(true); return f; }
    public static Method declaredMethod(Class<?> cls, String name, Class<?>... p) throws Exception { Method m = cls.getDeclaredMethod(name, p); m.setAccessible(true); return m; }
    public static Object parseJson(String s) { return new MiniJsonParser(s).parseValue(); }

    public static final class MiniJsonParser {
        private final String s; private int pos;
        public MiniJsonParser(String s) { this.s = s; }
        public Object parseValue() {
            skipWs(); if (pos >= s.length()) throw new IllegalArgumentException("Unexpected end of JSON");
            char c = s.charAt(pos);
            if (c == '{') return parseObject(); if (c == '[') return parseArray(); if (c == '"') return parseString();
            if (c == 't') { pos += 4; return Boolean.TRUE; } if (c == 'f') { pos += 5; return Boolean.FALSE; } if (c == 'n') { pos += 4; return null; }
            int start = pos;
            while (pos < s.length()) { char ch = s.charAt(pos); if ((ch >= '0' && ch <= '9') || ch == '-' || ch == '+' || ch == '.' || ch == 'e' || ch == 'E') pos++; else break; }
            String num = s.substring(start, pos);
            return (num.indexOf('.') >= 0 || num.indexOf('e') >= 0 || num.indexOf('E') >= 0) ? Double.valueOf(num) : Long.valueOf(num);
        }
        private Map<String, Object> parseObject() {
            pos++; Map<String, Object> map = new LinkedHashMap<>(); skipWs();
            if (pos < s.length() && s.charAt(pos) == '}') { pos++; return map; }
            while (true) {
                skipWs(); String k = parseString(); skipWs(); if (s.charAt(pos) != ':') throw new IllegalArgumentException("Expected ':' at " + pos);
                pos++; map.put(k, parseValue()); skipWs();
                char c = s.charAt(pos++); if (c == '}') return map; if (c != ',') throw new IllegalArgumentException("Expected ',' or '}' at " + (pos - 1));
            }
        }
        private List<Object> parseArray() {
            pos++; List<Object> list = new ArrayList<>(); skipWs();
            if (pos < s.length() && s.charAt(pos) == ']') { pos++; return list; }
            while (true) { list.add(parseValue()); skipWs(); char c = s.charAt(pos++); if (c == ']') return list; if (c != ',') throw new IllegalArgumentException("Expected ',' or ']' at " + (pos - 1)); }
        }
        private String parseString() {
            if (s.charAt(pos++) != '"') throw new IllegalArgumentException("Expected '\"' at " + (pos - 1));
            StringBuilder sb = new StringBuilder();
            while (pos < s.length()) {
                char c = s.charAt(pos++); if (c == '"') return sb.toString();
                if (c == '\\') {
                    char e = s.charAt(pos++);
                    if (e == '"' || e == '\\' || e == '/') sb.append(e); else if (e == 'n') sb.append('\n'); else if (e == 'r') sb.append('\r');
                    else if (e == 't') sb.append('\t'); else if (e == 'b') sb.append('\b'); else if (e == 'f') sb.append('\f');
                    else if (e == 'u') { sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16)); pos += 4; }
                } else sb.append(c);
            }
            throw new IllegalArgumentException("Unterminated string");
        }
        private void skipWs() { while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++; }
    }
}
