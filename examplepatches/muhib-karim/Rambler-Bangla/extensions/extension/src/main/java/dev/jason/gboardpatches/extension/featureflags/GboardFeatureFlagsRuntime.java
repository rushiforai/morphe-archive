package dev.jason.gboardpatches.extension.featureflags;

import android.content.Context;
import java.util.*;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;

@SuppressWarnings("unused")
public final class GboardFeatureFlagsRuntime {
    public static final String FLAG_DEVICE_INTELLIGENCE = "enable_device_intelligence";
    public static final String FLAG_GRAMMAR_CHECKER = "enable_grammar_checker";
    public static final String FLAG_INLINE_SUGGESTIONS = "enable_inline_suggestions_on_client_side";
    public static final String FLAG_KEY_SHAPE_SELECTION = "more_pill_keys";
    private static final Map<String, String> FLAG_TO_FEATURE_KEY = createFlagToFeatureKeyMap();
    private static final Map<String, Boolean> FEATURE_ENABLED_CACHE = Collections.synchronizedMap(new HashMap<>());
    private static volatile Context APPLICATION_CONTEXT;
    private GboardFeatureFlagsRuntime() { }

    public static Object applyOverriddenFlagValue(String flagName, Object orig) {
        return orig == Boolean.FALSE && isActiveRecognizedFlag(flagName) ? Boolean.TRUE : orig;
    }
    public static Object applyDeviceIntelligenceFlagValue(String f, Object o) { return applySelectedFlagValue(f, o, FLAG_DEVICE_INTELLIGENCE, GboardPatchesFeatureAvailability.FEATURE_DEVICE_INTELLIGENCE); }
    public static Object applyGrammarCheckerFlagValue(String f, Object o) { return applySelectedFlagValue(f, o, FLAG_GRAMMAR_CHECKER, GboardPatchesFeatureAvailability.FEATURE_GRAMMAR_CHECKER); }
    public static Object applyInlineSuggestionsFlagValue(String f, Object o) { return applySelectedFlagValue(f, o, FLAG_INLINE_SUGGESTIONS, GboardPatchesFeatureAvailability.FEATURE_INLINE_SUGGESTIONS); }
    public static Object applyKeyShapeSelectionFlagValue(String f, Object o) { return applySelectedFlagValue(f, o, FLAG_KEY_SHAPE_SELECTION, GboardPatchesFeatureAvailability.FEATURE_KEY_SHAPE_SELECTION); }

    private static Object applySelectedFlagValue(String flag, Object orig, String selFlag, String selFeat) {
        return orig == Boolean.FALSE && selFlag.equals(flag) && isActiveFeature(selFeat) ? Boolean.TRUE : orig;
    }
    private static boolean isActiveRecognizedFlag(String flag) {
        if (flag == null || flag.isEmpty()) return false;
        String key = FLAG_TO_FEATURE_KEY.get(flag); return key != null && isActiveFeature(key);
    }
    private static boolean isActiveFeature(String featureKey) {
        Boolean cached = FEATURE_ENABLED_CACHE.get(featureKey); if (cached != null) return cached;
        Context ctx = applicationContext(); if (ctx == null) return false;
        boolean enabled = GboardPatchesFeatureAvailability.hasFeature(ctx, featureKey);
        FEATURE_ENABLED_CACHE.put(featureKey, enabled); return enabled;
    }

    private static Map<String, String> createFlagToFeatureKeyMap() {
        Map<String, String> featureKeys = new HashMap<>();
        featureKeys.put(FLAG_DEVICE_INTELLIGENCE, GboardPatchesFeatureAvailability.FEATURE_DEVICE_INTELLIGENCE);
        featureKeys.put(FLAG_GRAMMAR_CHECKER, GboardPatchesFeatureAvailability.FEATURE_GRAMMAR_CHECKER);
        featureKeys.put(FLAG_INLINE_SUGGESTIONS, GboardPatchesFeatureAvailability.FEATURE_INLINE_SUGGESTIONS);
        featureKeys.put(FLAG_KEY_SHAPE_SELECTION, GboardPatchesFeatureAvailability.FEATURE_KEY_SHAPE_SELECTION);
        return Collections.unmodifiableMap(featureKeys);
    }

    private static Context applicationContext() {
        Context c = APPLICATION_CONTEXT; if (c != null) return c;
        c = reflectedApplicationContext("android.app.ActivityThread", "currentApplication");
        if (c == null) c = reflectedApplicationContext("android.app.AppGlobals", "getInitialApplication");
        if (c != null) APPLICATION_CONTEXT = c; return c;
    }
    private static Context reflectedApplicationContext(String cls, String method) {
        Object app = GboardReflect.invoke(GboardReflect.classOrNull(cls), null, method);
        return app instanceof Context c ? c : null;
    }
}
