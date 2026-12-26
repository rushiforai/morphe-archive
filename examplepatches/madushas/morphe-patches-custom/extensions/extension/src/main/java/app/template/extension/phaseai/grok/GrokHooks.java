package app.template.extension.phaseai.grok;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.Iterator;
import java.lang.reflect.Field;

import app.template.extension.phaseai.PhaseAiBackup;
import app.template.extension.phaseai.PhaseAiDiagnostics;
import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.PhaseAiSettingsEntry;

/** Grok-specific adapter between injected hooks and the shared runtime core. */
public final class GrokHooks {
    public static final String DEBUG_FLAG = "ANDROID_SHOW_DEBUG_MENU";
    public static final String WATERMARK_FLAG = "IMAGINE_WATERMARK_ENABLED";
    public static final String PROMOTIONS_FLAG = "ANDROID_IMAGINE_SUPERGROK_REQUIRED";

    // UI-only premium/upsell flags; forcing these false removes the reminder surfaces
    // (toolbar pill, sidebar/settings banners, model-picker card, offer nags) without
    // changing account state, model access or server-enforced quotas.
    public static final Set<String> PREMIUM_REMINDER_FLAGS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    "ANDROID_SUBSCRIBE_UPSELL_TOOLBAR_PILL_ENABLED",
                    "ANDROID_SUPERGROK_SETTINGS_ENABLED",
                    "ANDROID_SUPERGROK_MODELSELECTOR_ENABLED",
                    "ANDROID_SUBSCRIPTION_DEFERRED_BANNER_ENABLED",
                    "ANDROID_SUBSCRIPTION_FREE_TRIAL_BANNER_ENABLED",
                    "ANDROID_SUBSCRIPTION_PROMOTION_BANNER_ENABLED",
                    "ANDROID_OFFER_AWARE_TOOLBAR_PILL_ENABLED",
                    "ANDROID_OFFER_INTRO_PRICE_SIDEBAR_ENABLED",
                    "ANDROID_OFFER_INTRO_PRICE_SETTINGS_ENABLED",
                    "ANDROID_OFFER_AWARE_PAID_UPGRADE_ENABLED",
                    "ANDROID_OFFER_AWARE_USAGE_LIMIT_ENABLED",
                    "ANDROID_OFFER_AWARE_VOICE_SHEET_ENABLED",
                    "ANDROID_OFFER_UPSELL_GENERAL_COPY_ENABLED",
                    "ANDROID_USE_WINBACK_UPSELLS_ENABLED",
                    "ANDROID_USE_DISCOUNT_UPSELLS_ENABLED",
                    "ANDROID_IMAGINE_USAGE_LIMIT_UPSELL_ENABLED",
                    "ANDROID_VOICE_USAGE_LIMIT_UPSELL_ENABLED",
                    "ANDROID_SAND_USAGE_LIMIT_UPSELL_ENABLED",
                    "ANDROID_CHAT_USAGE_LIMIT_UPSELL_ENABLED",
                    "ANDROID_AUTOMATION_MODE_UPSELL",
                    "ANDROID_AUTOMATION_TRIGGER_UPSELL",
                    "ANDROID_GROK_BOT_UPSELL",
                    "ANDROID_GROK_BOT_UPSELL_ICON"
            )));

    // Grok credential parser candidates: 1.2.66 uses bu.a, 1.2.60 used a80.d.
    // A decoy owner may still exist in the new dex without the Bundle parser method,
    // so each candidate is validated before use.
    static final String[] CREDENTIAL_PARSER_CLASSES = {"bu.a", "a80.d"};
    // Result delivery component methods: 1.2.66 uses e0.y.x1(ks.l, ks.s, Exception),
    // 1.2.60 used c0.t.L(vr.k, vr.s, Exception). The component class itself is
    // provided by the hook; its option/result parameter types identify the current
    // ks.l/ks.s or vr.k/vr.s classes without hard-coding an owner name.
    static final String[] RESULT_DELIVERY_METHOD_NAMES = {"x1", "L"};

    private static volatile Context appContext;

    private GrokHooks() {
    }

    public static void onApplicationCreate(Context context) {
        try {
            Context application = context.getApplicationContext();
            appContext = application != null ? application : context;
            app.template.extension.phaseai.PhaseAiRuntime.initialize(context);
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.SETTINGS);
        }
        try {
            PhaseAiSettingsEntry.publishLauncherShortcut(context, GrokSettingsActivity.class);
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.SETTINGS);
        }
    }

    /**
     * Grok replaces the whole dynamic-shortcut list with his own entries, which
     * wipes the Morphe settings shortcut published at application start. This
     * republishes ours on the main looper, after Grok's own list is set, merging
     * with whatever shortcuts remain so neither side loses.
     */
    public static void republishShortcutAfter(final Context context) {
        try {
            final Context app = context.getApplicationContext() != null
                    ? context.getApplicationContext() : context;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() ->
                    PhaseAiSettingsEntry.publishLauncherShortcut(app, GrokSettingsActivity.class));
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.SETTINGS);
        }
    }

    /** AUTO and every unknown flag return null, preserving Grok's original reader. */
    public static Boolean flagOverride(String flag) {
        PhaseAiDiagnostics.invoked(PhaseAiDiagnostics.Counter.FLAG_READER);
        try {
            if (PhaseAiSettings.isPaused() || flag == null) return null;
            String mode;
            if (DEBUG_FLAG.equals(flag)) {
                if (!GrokSettingsStatus.debugMenu()) return null;
                mode = PhaseAiSettings.savedString(PhaseAiSettings.DEBUG_MENU_MODE, "AUTO");
            } else if (WATERMARK_FLAG.equals(flag)) {
                if (!GrokSettingsStatus.watermark()) return null;
                mode = PhaseAiSettings.savedString(PhaseAiSettings.WATERMARK_MODE, "AUTO");
            } else if (PROMOTIONS_FLAG.equals(flag)) {
                if (!GrokSettingsStatus.promotions()) return null;
                mode = PhaseAiSettings.savedString(PhaseAiSettings.PROMOTIONS_MODE, "AUTO");
            } else if (PREMIUM_REMINDER_FLAGS.contains(flag)) {
                if (!GrokSettingsStatus.premiumReminders()
                        || !PhaseAiSettings.effectiveBoolean(
                                PhaseAiSettings.GROK_HIDE_PREMIUM_REMINDERS, true)) {
                    return null;
                }
                return Boolean.FALSE;
            } else {
                return null;
            }
            if ("ON".equals(mode)) return Boolean.TRUE;
            if ("OFF".equals(mode)) return Boolean.FALSE;
            return null;
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.FLAG_READER);
            return null;
        }
    }

    /** True when the premium-reminders switch is installed and enabled. */
    public static boolean isPremiumRemindersHidden() {
        try {
            return premiumRemindersHidden();
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.SETTINGS);
            return false;
        }
    }

    /**
     * Grok's model-selector upsell banner is the be.v1 lambda branch 3. Hiding that
     * branch removes the whole banner card (title, subtitle and Upgrade button) while
     * leaving the model list and locked models untouched.
     */
    public static boolean hideModelSelectorUpsell(int branch) {
        try {
            return branch == 3 && premiumRemindersHidden();
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.SETTINGS);
            return false;
        }
    }

    /** True when the runtime switch is installed and enabled; fail open on errors. */
    public static boolean premiumRemindersHidden() {
        try {
            return GrokSettingsStatus.premiumReminders()
                    && PhaseAiSettings.effectiveBoolean(
                            PhaseAiSettings.GROK_HIDE_PREMIUM_REMINDERS, true);
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.SETTINGS);
            return false;
        }
    }

    /** Skips the "Try {tier}" suggestion chip (Grok's zg.a2 suggestion model). */
    public static boolean hidePremiumSuggestion(Object suggestion) {
        try {
            return suggestion != null
                    && "zg.a2".equals(suggestion.getClass().getName())
                    && premiumRemindersHidden();
        } catch (Throwable failure) {
            return false;
        }
    }

    /** Removes home suggestion chips that ask the user to try a paid tier. */
    public static java.util.List<?> filterPremiumSuggestions(java.util.List<?> suggestions) {
        try {
            if (suggestions == null) return null;
            if (!premiumRemindersHidden()) return suggestions;
            java.util.ArrayList<Object> kept = new java.util.ArrayList<>();
            for (Object item : suggestions) {
                if (isPremiumSuggestionItem(item)) continue;
                kept.add(item);
            }
            return kept;
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.SETTINGS);
            return suggestions;
        }
    }

    static boolean isPremiumSuggestionItem(Object item) {
        if (item == null) return false;
        if ("zg.a2".equals(item.getClass().getName())) return true;
        try {
            String type = null;
            for (Field field : item.getClass().getFields()) {
                Object value = field.get(item);
                if ("a".equals(field.getName()) && value != null) {
                    type = value.toString();
                } else if (field.getType() == String.class && value instanceof String) {
                    String text = (String) value;
                    if (text.contains("Try Premium") || text.contains("Try SuperGrok")
                            || text.contains("Try {tier}")) {
                        return true;
                    }
                }
            }
            return "UPSELL".equals(type);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** App-open paywall gate: true stops the campaign popup from opening. */
    public static boolean appOpenPaywallSuppressed() {
        try {
            return GrokSettingsStatus.paywall()
                    && PhaseAiSettings.effectiveBoolean(
                            PhaseAiSettings.GROK_APP_OPEN_PAYWALL, true);
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.SETTINGS);
            return false; // fail open: run Grok's original decision
        }
    }

    public static boolean telemetryDisabled() {
        try {
            return GrokSettingsStatus.trackers()
                    && PhaseAiSettings.effectiveBoolean(PhaseAiSettings.TELEMETRY, true);
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.TELEMETRY);
            return false;
        }
    }

    public static boolean sessionReplayDisabled() {
        try {
            return GrokSettingsStatus.sessionReplay()
                    && PhaseAiSettings.effectiveBoolean(PhaseAiSettings.SESSION_REPLAY, true);
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.SESSION_REPLAY);
            return false;
        }
    }

    public static void quickSetup(String name) {
        if ("Stock".equals(name)) {
            setModes("AUTO", "AUTO", "AUTO");
            PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, false);
            PhaseAiSettings.setBoolean(PhaseAiSettings.SESSION_REPLAY, false);
        } else if ("Privacy".equals(name) || "Power user".equals(name)) {
            setModes("Power user".equals(name) ? "ON" : "AUTO", "OFF", "OFF");
            PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, true);
            PhaseAiSettings.setBoolean(PhaseAiSettings.SESSION_REPLAY, true);
        } else {
            throw new IllegalArgumentException("Unknown quick setup: " + name);
        }
    }

    private static void setModes(String debug, String watermark, String promotions) {
        PhaseAiSettings.setString(PhaseAiSettings.DEBUG_MENU_MODE, debug);
        PhaseAiSettings.setString(PhaseAiSettings.WATERMARK_MODE, watermark);
        PhaseAiSettings.setString(PhaseAiSettings.PROMOTIONS_MODE, promotions);
    }

    public static String exportSettings() {
        return PhaseAiBackup.exportJson(PhaseAiSettings.exportValues());
    }

    public static boolean importSettings(String json) {
        try {
            PhaseAiSettings.importValues(json);
            PhaseAiDiagnostics.invoked(PhaseAiDiagnostics.Counter.BACKUP);
            return true;
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.BACKUP);
            return false;
        }
    }

    public static String diagnosticsSnapshot() {
        StringBuilder text = new StringBuilder();
        for (Map.Entry<PhaseAiDiagnostics.Counter, long[]> entry
                : PhaseAiDiagnostics.snapshot().entrySet()) {
            long[] values = entry.getValue();
            text.append(entry.getKey().name())
                    .append(": invoked=").append(values[0])
                    .append(", suppressed=").append(values[1])
                    .append(", errors=").append(values[2]).append('\n');
        }
        return text.length() == 0 ? "No runtime events recorded yet." : text.toString();
    }

    private static Object pendingSignInComponent;
    private static Object pendingSignInOption;

    public static void startNativeSignInFromButton(Object component) {
        startNativeSignIn(component, null);
    }

    /** Opens MicroG's classic account activity instead of Android's Credential Manager. */
    public static synchronized void startNativeSignIn(Object component, Object option) {
        // A failed attempt must not block future taps.
        pendingSignInComponent = component;
        pendingSignInOption = option;
        try {
            Context context = findContext(component);
            context.startActivity(new Intent(context, GrokGoogleSignInActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable failure) {
            deliverNativeSignInResult(null, failure);
        }
    }

    private static Context findContext(Object component) throws Exception {
        Field holderField = component.getClass().getField("m");
        Object holder = holderField.get(component);
        return (Context) holder.getClass().getField("a").get(holder);
    }

    /** Validates a credential parser class and returns its static a(Bundle) method. */
    static Method resolveCredentialParserMethod(Class<?> parserClass) {
        if (parserClass == null) return null;
        try {
            Method parser = parserClass.getMethod("a", Bundle.class);
            if (!Modifier.isStatic(parser.getModifiers())) return null;
            Class<?> returnType = parser.getReturnType();
            if (returnType == void.class || returnType.isPrimitive()) return null;
            return parser;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Finds a public constructor taking the parsed credential list. */
    static Constructor<?> findResultWrapperConstructor(Class<?> resultType) {
        if (resultType == null) return null;
        try {
            return resultType.getConstructor(List.class);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Finds the component's result delivery method without trusting a specific
     * obfuscated owner. Only the old L and new x1 names with the exact
     * (option, resultWrapper, Exception) void shape are accepted; ambiguous or
     * malformed matches fail closed by returning null.
     */
    static Method findResultDeliveryMethod(Class<?> componentClass) {
        if (componentClass == null) return null;
        try {
            Method match = null;
            for (Method method : componentClass.getMethods()) {
                if (!isResultDeliveryMethod(method)) continue;
                if (match != null && !match.equals(method)) return null;
                match = method;
            }
            return match;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static boolean isResultDeliveryMethod(Method method) {
        if (method == null) return false;
        boolean knownName = false;
        for (String candidate : RESULT_DELIVERY_METHOD_NAMES) {
            if (candidate.equals(method.getName())) {
                knownName = true;
                break;
            }
        }
        if (!knownName) return false;
        if (method.getReturnType() != void.class) return false;
        Class<?>[] parameters = method.getParameterTypes();
        if (parameters.length != 3) return false;
        if (parameters[2] != Exception.class) return false;
        if (parameters[0].isPrimitive() || parameters[1].isPrimitive()) return false;
        if (parameters[0] == String.class || parameters[1] == String.class) return false;
        return findResultWrapperConstructor(parameters[1]) != null;
    }

    private static Object parseCredential(ClassLoader preferredLoader, Bundle credential)
            throws Exception {
        ClassLoader loader = preferredLoader != null
                ? preferredLoader : GrokHooks.class.getClassLoader();
        Throwable lastFailure = null;
        for (String className : CREDENTIAL_PARSER_CLASSES) {
            try {
                Class<?> parserClass = Class.forName(className, false, loader);
                Method parser = resolveCredentialParserMethod(parserClass);
                if (parser == null) continue;
                try {
                    parser.setAccessible(true);
                } catch (Throwable ignored) {
                    // Public app methods are still callable without this.
                }
                Object parsed = parser.invoke(null, credential);
                if (parsed != null) return parsed;
            } catch (Throwable failure) {
                lastFailure = failure;
            }
        }
        if (lastFailure instanceof Exception) throw (Exception) lastFailure;
        throw new IllegalStateException("Grok credential parser is unavailable", lastFailure);
    }

    /** Converts MicroG's account result into Grok's native sign-in result shape. */
    public static synchronized void deliverNativeSignInResult(Bundle credential, Throwable error) {
        Object component = pendingSignInComponent;
        Object option = pendingSignInOption;
        if (component == null) return;
        pendingSignInComponent = null;
        pendingSignInOption = null;
        try {
            Method delivery = findResultDeliveryMethod(component.getClass());
            if (delivery == null) return;
            Constructor<?> resultConstructor =
                    findResultWrapperConstructor(delivery.getParameterTypes()[1]);
            if (resultConstructor == null) return;
            Object result = null;
            if (credential != null) {
                Object parsedCredential = parseCredential(component.getClass().getClassLoader(),
                        credential);
                result = resultConstructor.newInstance(
                        Collections.singletonList(parsedCredential));
            }
            Exception resultError = error == null ? null
                    : error instanceof Exception ? (Exception) error : new RuntimeException(error);
            try {
                delivery.setAccessible(true);
            } catch (Throwable ignored) {
                // Public app methods are still callable without this.
            }
            delivery.invoke(component, option, result, resultError);
        } catch (Throwable ignored) {
            // Fail closed: never crash the host app or block future sign-in attempts.
        }
    }

    public static void resetDiagnostics() {
        PhaseAiDiagnostics.reset();
    }
}
