package com.zboard.extension.ai;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.UserManager;
import android.util.Log;

import com.zboard.extension.theme.ZBoardPrefs;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Ported AI Writing Tools & Proofread runtime from PixelBoard 1.4.3 (Gboard 18.8.3+).
 *
 * <p>Hooked into {@code Lomn;->g()}, {@code Lome;->g()}, {@code Lrcj;->b()}, {@code Lrcj;->a()},
 * and {@code Lhxd;} clear site so Writing Tools / Proofread / Stylization work out of the box
 * using the server backend ({@code gboardimagen-pa.googleapis.com}) on all Android 12+ devices
 * (including non-Pixel phones) and survive device reboots cleanly.
 */
public final class ZBoardAiWritingToolsRuntime {
    private static final String TAG = "ZBoardAI";

    public static final int BACKEND_SERVER = 0;
    public static final int BACKEND_AICORE = 1;
    public static final int BACKEND_ASTREA = 2;

    static final int HANDLER_TYPE_UNSET = 1;
    static final int HANDLER_TYPE_IMAGEN_SERVER = 2;

    private static final String ALL_ALLOWLIST = "*";
    private static final String PROD_IMAGEN_HOST = "gboardimagen-pa.googleapis.com";
    private static final String PROOFREAD_MODEL_CONFIG = "202408051448_prod_sd_config";
    private static final String TEXT_STYLIZATION_MODEL_CONFIG = "202504090000_writing_tools_config";
    private static final String MODELESS_SMART_EDIT_REGEX = "v3";
    private static final Long WORDS_LIMIT = 2000L;

    // Core Writing Tools flags
    private static final Set<String> WT_TRUE_FLAGS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "config_proofread",
            "writing_tools",
            "writing_helper",
            "writing_helper_enable_text_stylization_internal",
            "writing_helper_on_selected_text",
            "enable_writing_tools_for_minors",
            "enable_writing_tools_cooperative_mode",
            "writing_tools_enable_stable_entrance",
            "enable_writing_tools_replace_button",
            "writing_tools_replace_button",
            "writing_tools_context_opt_in",
            "writing_tools_use_v2_landscape_layout",
            "enable_writing_tools_voice_commands"
    )));

    // V2 flags kept false (matches PixelBoard 1.4.3 server-backed stability default)
    private static final Set<String> WT_FALSE_FLAGS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "enable_nga_lab_modeless_smartedit",
            "writing_helper_enable_partial_selection_on_long_input",
            "truncate_text_after_cursor_in_gmail_if_no_content_before_cursor",
            "enable_writing_tools_v2",
            "enable_writing_tools_v2_on_toolbar",
            "enable_writing_tools_v2_tutorial_prompts",
            "enable_writing_tools_suggest_style",
            "enable_writing_tools_my_style",
            "enable_writing_tools_my_style_plus",
            "enable_writing_tools_my_style_plus_without_screen_context",
            "writing_tools_suggest_style",
            "writing_tools_my_style",
            "writing_tools_my_style_plus",
            "agentic_dictation_enable_custom_instruction",
            "writing_tools_v2",
            "writing_tools_v2_enable_suggested_instructions",
            "writing_tools_v2_enable_suggested_instructions_in_draft_response",
            "writing_tools_v2_display_instruction_suggestions_in_zero_state",
            "writing_tools_v2_allow_empty_user_instruction",
            "writing_tools_v2_show_predefined_prompts"
    )));

    // Stock feature flags that default off without official Phenotype server sync
    private static final Set<String> ALWAYS_TRUE_FLAGS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "enable_spellchecker_chips_ui",
            "enable_spellchecker_chips_ui_web_view",
            "enable_spell_checker_extension",
            "writing_helper_chip_in_spellchecker",
            "enable_spell_checker_highlight_on_web_input",
            "enable_fast_access_bar",
            "enable_emojify",
            "enable_emojify_settings_option",
            "stop_deferring_access_points_tasks"
    )));

    private static final Set<String> PIXEL_NANO_CODENAMES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "husky", "tokay", "caiman", "komodo", "comet", "frankel", "blazer", "mustang", "rango"
    )));
    private static final Pattern PIXEL_NUM_PATTERN = Pattern.compile("(?i).*pixel\\s+(\\d+).*");

    private static final ConcurrentHashMap<Class<?>, Field> FLAG_NAME_FIELDS = new ConcurrentHashMap<>();
    private static final AtomicReference<Method> PENDING_UNLOCK_REFRESH = new AtomicReference<>();
    private static final AtomicBoolean UNLOCK_RECEIVER_REGISTERED = new AtomicBoolean(false);
    private static final AtomicBoolean DEFAULTS_INITIALIZED = new AtomicBoolean(false);

    private static volatile Context sAppContext;
    private static volatile Snapshot sCachedSnapshot;
    private static volatile int sCachedPrefsVersion = -1;

    private ZBoardAiWritingToolsRuntime() {
    }

    public static void invalidateCache() {
        sCachedSnapshot = null;
        sCachedPrefsVersion = -1;
    }

    public static boolean isOnDeviceNanoSupported() {
        try {
            String dev = Build.DEVICE != null ? Build.DEVICE.trim().toLowerCase(Locale.US) : "";
            if (PIXEL_NANO_CODENAMES.contains(dev)) return true;
            String model = Build.MODEL != null ? Build.MODEL.trim() : "";
            if (model.toLowerCase(Locale.US).startsWith("pixel 8 pro")) return true;
            Matcher m = PIXEL_NUM_PATTERN.matcher(model);
            if (m.matches()) {
                return Integer.parseInt(m.group(1)) >= 9;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /** Hooked from Lomn;->g() and Lome;->g(). */
    public static Object applyOverriddenFlagValue(Object receiver, Object originalResult) {
        try {
            if (receiver == null) return originalResult;
            String flagName = readFlagName(receiver);
            if (flagName == null || flagName.isEmpty()) return originalResult;

            // Fast unconditional overrides matching PixelBoard 1.4.3 server targets & limits
            if (originalResult instanceof String) {
                if ("writing_helper_server_target".equals(flagName)
                        || "gboard_imagen_api_host".equals(flagName)) {
                    return PROD_IMAGEN_HOST;
                }
                if ("writing_helper_model_version".equals(flagName)
                        || "writing_helper_voice_input_model_version".equals(flagName)) {
                    return PROOFREAD_MODEL_CONFIG;
                }
                if ("writing_helper_text_stylization_model_version".equals(flagName)) {
                    return TEXT_STYLIZATION_MODEL_CONFIG;
                }
                if ("fast_access_bar_app_whitelist".equals(flagName)
                        || "proofread_supported_apps".equals(flagName)
                        || "enable_emojify_language_tags".equals(flagName)
                        || "emojify_app_allowlist".equals(flagName)) {
                    return ALL_ALLOWLIST;
                }
                if ("emojify_enabled_patterns_in_order".equals(flagName)) {
                    return "1,2,3";
                }
                if ("nga_lab_modeless_smartedit_regex_version".equals(flagName)
                        && ((String) originalResult).isEmpty()) {
                    return MODELESS_SMART_EDIT_REGEX;
                }
            } else if (originalResult instanceof Long) {
                if ("writing_helper_input_words_limit".equals(flagName)
                        || "writing_helper_input_words_limit_v2".equals(flagName)
                        || "writing_helper_input_words_limit_for_on_device_proofread".equals(flagName)) {
                    return WORDS_LIMIT;
                }
            } else if (originalResult instanceof Boolean && ALWAYS_TRUE_FLAGS.contains(flagName)) {
                return Boolean.TRUE;
            }

            Snapshot snap = readSnapshot();
            if (!snap.enabled) {
                return originalResult;
            }

            // Dynamic language & backend overrides
            if (originalResult instanceof String
                    && ("writing_helper_supported_language_tags".equals(flagName)
                    || "llm_pc_supported_language_tags".equals(flagName))) {
                return snap.allKeyboards ? ALL_ALLOWLIST : originalResult;
            }

            if ("writing_tools_v2_backend_type".equals(flagName) && originalResult instanceof Long) {
                if (snap.effectiveBackend == BACKEND_AICORE) return 2L;
                if (snap.effectiveBackend == BACKEND_ASTREA) return 3L;
                return 1L;
            }
            if ("writing_tools_enable_hybrid".equals(flagName) && originalResult instanceof Boolean) {
                return snap.effectiveBackend != BACKEND_SERVER ? Boolean.TRUE : Boolean.FALSE;
            }
            if ("enable_on_device_proofread".equals(flagName) && originalResult instanceof Boolean) {
                return snap.effectiveBackend == BACKEND_AICORE ? Boolean.TRUE : Boolean.FALSE;
            }

            if (originalResult instanceof Boolean) {
                if (WT_FALSE_FLAGS.contains(flagName)) return Boolean.FALSE;
                if (WT_TRUE_FLAGS.contains(flagName)) return Boolean.TRUE;
            }
            return originalResult;
        } catch (Throwable ignored) {
            return originalResult;
        }
    }

    /** Hooked from Lrcj;->b()I — promotes UNSET (1) to IMAGEN_SERVER (2) for server backend. */
    public static int resolveCurrentHandlerType(int currentHandlerType) {
        if (currentHandlerType != HANDLER_TYPE_UNSET) return currentHandlerType;
        return shouldUseServerHandlerFallback() ? HANDLER_TYPE_IMAGEN_SERVER : HANDLER_TYPE_UNSET;
    }

    /** Hooked from Lhxd; clearTag site — keeps HandlerEverProvisionedTag posted on server backend. */
    public static boolean shouldPreserveHandlerEverProvisioned() {
        return shouldUseServerHandlerFallback();
    }

    /** Hooked from entry of Lrcj;->a()V so tags refresh immediately after device unlock. */
    public static void trackHandlerTagUpdate(Class<?> tagClass, String updateMethodName) {
        try {
            Context ctx = resolveContext();
            if (ctx == null || isUserUnlocked(ctx) || PENDING_UNLOCK_REFRESH.get() != null) return;
            Method m = tagClass.getDeclaredMethod(updateMethodName);
            m.setAccessible(true);
            PENDING_UNLOCK_REFRESH.compareAndSet(null, m);
            registerUnlockReceiver(ctx);
        } catch (Throwable ignored) {
        }
    }

    private static boolean shouldUseServerHandlerFallback() {
        try {
            Snapshot snap = readSnapshot();
            return snap.enabled && snap.effectiveBackend == BACKEND_SERVER;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Snapshot readSnapshot() {
        Context ctx = resolveContext();
        int ver = ZBoardPrefs.version();
        Snapshot local = sCachedSnapshot;
        if (local != null && sCachedPrefsVersion == ver) {
            return local;
        }
        if (ctx == null || !isUserUnlocked(ctx)) {
            if (ctx != null) registerUnlockReceiver(ctx);
            return Snapshot.DEFAULT_ON;
        }
        maybeEnsureConsentPrefs(ctx);
        ZBoardPrefs.Config cfg = ZBoardPrefs.snapshot(ctx);
        int requested = cfg.aiWriterBackend;
        int eff = (requested == BACKEND_SERVER || isOnDeviceNanoSupported()) ? requested : BACKEND_SERVER;
        Snapshot next = new Snapshot(cfg.aiWriterEnabled, cfg.aiWriterAllKeyboards, eff);
        sCachedSnapshot = next;
        sCachedPrefsVersion = ver;
        return next;
    }

    private static void maybeEnsureConsentPrefs(Context ctx) {
        if (DEFAULTS_INITIALIZED.get()) return;
        try {
            Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
            SharedPreferences sp = app.getSharedPreferences(app.getPackageName() + "_preferences", Context.MODE_PRIVATE);
            if (!sp.getBoolean("zboard_ai_wt_optin_init", false)) {
                sp.edit()
                        .putBoolean("zboard_ai_wt_optin_init", true)
                        .putBoolean("pref_key_writing_tools_opt_in", true)
                        .putBoolean("pref_key_writing_tools_screen_context_opt_in", true)
                        .putBoolean("pref_key_writing_tools_screen_context_opt_in_v1", true)
                        .putBoolean("genai_handler_ever_provisioned", true)
                        .apply();
            }
            DEFAULTS_INITIALIZED.set(true);
        } catch (Throwable ignored) {
        }
    }

    private static void registerUnlockReceiver(Context ctx) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return;
        if (!UNLOCK_RECEIVER_REGISTERED.compareAndSet(false, true)) return;
        try {
            Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
            BroadcastReceiver rx = new BroadcastReceiver() {
                @Override
                public void onReceive(Context c, Intent intent) {
                    if (Intent.ACTION_USER_UNLOCKED.equals(intent != null ? intent.getAction() : null)) {
                        invalidateCache();
                        Method pending = PENDING_UNLOCK_REFRESH.getAndSet(null);
                        if (pending != null) {
                            try {
                                pending.invoke(null);
                            } catch (Throwable t) {
                                Log.w(TAG, "Unlock tag refresh failed: " + t.getClass().getSimpleName());
                            }
                        }
                        try {
                            app.unregisterReceiver(this);
                        } catch (Throwable ignored) {
                        }
                    }
                }
            };
            IntentFilter filter = new IntentFilter(Intent.ACTION_USER_UNLOCKED);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                app.registerReceiver(rx, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                app.registerReceiver(rx, filter);
            }
        } catch (Throwable ignored) {
            UNLOCK_RECEIVER_REGISTERED.set(false);
        }
    }

    private static String readFlagName(Object receiver) {
        Class<?> cls = receiver.getClass();
        Field f = FLAG_NAME_FIELDS.get(cls);
        if (f == null) {
            try {
                f = cls.getDeclaredField("a");
                f.setAccessible(true);
                FLAG_NAME_FIELDS.put(cls, f);
            } catch (Throwable ignored) {
                return null;
            }
        }
        try {
            Object v = f.get(receiver);
            return v instanceof String s ? s : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Context resolveContext() {
        Context cached = sAppContext;
        if (cached != null) return cached;
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Method m = at.getMethod("currentApplication");
            Object app = m.invoke(null);
            if (app instanceof Context c) {
                sAppContext = c;
                return c;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean isUserUnlocked(Context context) {
        if (context == null) return false;
        try {
            UserManager um = context.getSystemService(UserManager.class);
            return um == null || um.isUserUnlocked();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final class Snapshot {
        static final Snapshot DEFAULT_ON = new Snapshot(true, true, BACKEND_SERVER);
        final boolean enabled;
        final boolean allKeyboards;
        final int effectiveBackend;

        Snapshot(boolean enabled, boolean allKeyboards, int effectiveBackend) {
            this.enabled = enabled;
            this.allKeyboards = allKeyboards;
            this.effectiveBackend = effectiveBackend;
        }
    }
}
