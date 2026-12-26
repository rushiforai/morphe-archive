package dev.abotmaker.ramblerenhancements;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Runtime hooks for Full Transcript Chip and Verbatim Mode on Gboard 18.8.3 release.
 *
 * <p>Coordinates cloud S3 directives, S3 raw-segment restoration, onVoiceText span filtering,
 * reversed "Cleaned up" chip creation/labels, and DE-first preference lookup.</p>
 */
@SuppressWarnings("unused")
public final class VoiceFirstRuntime {
    private static final String TAG = "VoiceFirstRuntime";
    public static final String PREF_KEY_VERBATIM_MODE = "vf_verbatim_mode";
    public static final String VERBATIM_SESSION_MARKER = "VoiceFirst verbatim mode:";
    public static final String VERBATIM_SESSION_INSTRUCTION =
            "<custom_instruction><user_instruction>"
                    + "VoiceFirst verbatim mode: Transcribe all speech strictly verbatim. "
                    + "Do not rephrase, summarize, remove filler words or self-corrections, "
                    + "or alter wording. Preserve spoken self-corrections and fillers verbatim."
                    + "</user_instruction></custom_instruction>";
    private static final String BUNDLE_USER_PREFERENCES = "user_preferences";
    private static final int INTENT_EDIT = 1;
    private static final int INTENT_REWRITE = 3;
    private static final int ACTION_HAS_DIFF_BIT = 0x10;
    private static final int DIFF_FULL_FLAGS = 7;

    private static final String[] SPOKEN_EDIT_PREFIXES = {
        "edit ",
        "rewrite ",
        "rephrase ",
        "replace ",
        "change ",
        "correct ",
        "fix ",
        "delete ",
        "remove ",
        "make it ",
        "turn this into ",
        "turn that into ",
        "translate ",
    };

    private static final ThreadLocal<String> VF_LAST_S3_RAW_SEGMENT = new ThreadLocal<String>();
    private static volatile String vfPendingCleaned;
    private static volatile boolean vfActiveReversedChip;
    private static volatile Context cachedApplicationContext;
    private static volatile Context applicationContextOverrideForTesting;
    private static volatile Boolean verbatimModeOverrideForTesting;

    private VoiceFirstRuntime() {
    }

    // -------------------------------------------------------------------------
    // Testing hooks
    // -------------------------------------------------------------------------

    static void setVerbatimModeOverrideForTesting(Boolean enabled) {
        verbatimModeOverrideForTesting = enabled;
    }

    static void setApplicationContextForTesting(Context context) {
        applicationContextOverrideForTesting = context;
    }

    static void seedApplicationContext(Context context) {
        if (context == null) {
            return;
        }
        try {
            Context app = context.getApplicationContext();
            cachedApplicationContext = app != null ? app : context;
        } catch (Throwable ignored) {
            cachedApplicationContext = context;
        }
    }

    static boolean isActiveReversedChipForTesting() {
        return vfActiveReversedChip;
    }

    static String getPendingCleanedForTesting() {
        return vfPendingCleaned;
    }

    static String getLastS3RawSegmentForTesting() {
        return VF_LAST_S3_RAW_SEGMENT.get();
    }

    static void clearForTesting() {
        vfPendingCleaned = null;
        vfActiveReversedChip = false;
        VF_LAST_S3_RAW_SEGMENT.remove();
        cachedApplicationContext = null;
        applicationContextOverrideForTesting = null;
        verbatimModeOverrideForTesting = null;
    }

    // -------------------------------------------------------------------------
    // Preference lookup (DE-first, CE fallback)
    // -------------------------------------------------------------------------

    public static boolean isVerbatimModeEnabled() {
        Boolean override = verbatimModeOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        return isVerbatimModeEnabled(resolveContext());
    }

    public static boolean isVerbatimModeEnabled(Context context) {
        Boolean override = verbatimModeOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        if (context == null) {
            return false;
        }
        try {
            Context deContext = context.isDeviceProtectedStorage()
                    ? context
                    : context.createDeviceProtectedStorageContext();
            if (deContext != null) {
                SharedPreferences dePrefs = PreferenceManager.getDefaultSharedPreferences(deContext);
                if (dePrefs != null && dePrefs.contains(PREF_KEY_VERBATIM_MODE)) {
                    return dePrefs.getBoolean(PREF_KEY_VERBATIM_MODE, false);
                }
            }
        } catch (Throwable ignored) {
            // Fall through to CE storage.
        }
        try {
            SharedPreferences cePrefs = PreferenceManager.getDefaultSharedPreferences(context);
            if (cePrefs != null && cePrefs.contains(PREF_KEY_VERBATIM_MODE)) {
                return cePrefs.getBoolean(PREF_KEY_VERBATIM_MODE, false);
            }
        } catch (Throwable ignored) {
            // Default off when storage is unavailable.
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // Full Transcript Chip (b758f19 trailing-period fix)
    // -------------------------------------------------------------------------

    public static boolean shouldShowFullTranscriptForDictation(
            String raw, String cleaned, boolean isRewrite) {
        return computeShouldShowFullTranscript(raw, cleaned, isRewrite);
    }

    public static boolean computeShouldShowFullTranscript(
            String raw, String cleaned, boolean isRewrite) {
        if (isRewrite) {
            return true;
        }
        if (raw == null || cleaned == null) {
            return false;
        }
        String normRaw = stripOneTrailingPeriod(raw);
        String normCleaned = stripOneTrailingPeriod(cleaned);
        if (normRaw.isEmpty() || normCleaned.isEmpty()) {
            return false;
        }
        return !normRaw.equals(normCleaned);
    }

    public static String stripOneTrailingPeriod(String text) {
        if (text == null) {
            return "";
        }
        String trimmed = text.trim();
        if (trimmed.length() > 1 && trimmed.endsWith(".") && !trimmed.endsWith("..")) {
            return trimmed.substring(0, trimmed.length() - 1).trim();
        }
        return trimmed;
    }

    // -------------------------------------------------------------------------
    // 1. Cloud S3 session directive (kov.u / Lfiu.u)
    // -------------------------------------------------------------------------

    public static Bundle applyVerbatimSessionPreferences(Bundle bundle) {
        if (bundle == null || !isVerbatimModeEnabled()) {
            return bundle;
        }
        try {
            ArrayList<String> existing = bundle.getStringArrayList(BUNDLE_USER_PREFERENCES);
            if (existing != null) {
                for (String entry : existing) {
                    if (entry != null && entry.contains(VERBATIM_SESSION_MARKER)) {
                        return bundle;
                    }
                }
            }
            ArrayList<String> updated = existing == null
                    ? new ArrayList<String>(1)
                    : new ArrayList<String>(existing);
            updated.add(VERBATIM_SESSION_INSTRUCTION);
            bundle.putStringArrayList(BUNDLE_USER_PREFERENCES, updated);
        } catch (Throwable throwable) {
            logWarn("applyVerbatimSessionPreferences failed", throwable);
        }
        return bundle;
    }

    // -------------------------------------------------------------------------
    // 2. S3 raw segment capture & restore (rii.apply / Lioh.apply)
    // -------------------------------------------------------------------------

    public static void stashS3RawSegment(Object bbis) {
        VF_LAST_S3_RAW_SEGMENT.remove();
        if (bbis == null || !isVerbatimModeEnabled()) {
            return;
        }
        try {
            String raw = readStringField(bbis, VoiceFirstConfig.S3_INPUT_RAW_FIELD);
            if (raw != null && !raw.isEmpty()) {
                VF_LAST_S3_RAW_SEGMENT.set(raw);
            }
        } catch (Throwable throwable) {
            logWarn("stashS3RawSegment failed", throwable);
        }
    }

    public static Object inspectS3FinalResult(Object bbhu) {
        String raw = VF_LAST_S3_RAW_SEGMENT.get();
        VF_LAST_S3_RAW_SEGMENT.remove();
        if (bbhu == null || raw == null || raw.isEmpty() || !isVerbatimModeEnabled()) {
            return bbhu;
        }
        try {
            Object action = readObjectField(bbhu, VoiceFirstConfig.S3_OUTPUT_ACTION_FIELD);
            if (action == null) {
                return bbhu;
            }
            String current = readStringField(action, VoiceFirstConfig.S3_OUTPUT_ACTION_RAW_FIELD);
            if (!raw.equals(current)) {
                writeField(action, VoiceFirstConfig.S3_OUTPUT_ACTION_RAW_FIELD, raw);
            }
        } catch (Throwable throwable) {
            logWarn("inspectS3FinalResult failed", throwable);
        }
        return bbhu;
    }

    // -------------------------------------------------------------------------
    // 3. Finalized span filter (kov.j / Lfiu.j onVoiceText)
    // -------------------------------------------------------------------------

    public static void filterVerbatimVoiceText(Object extension, Object voiceTextProto) {
        vfPendingCleaned = null;
        vfActiveReversedChip = false;
        captureContextFromExtension(extension);
        if (extension == null || voiceTextProto == null || !isVerbatimModeEnabled()) {
            return;
        }
        try {
            Object rawSpans = readObjectField(
                    voiceTextProto, VoiceFirstConfig.VOICE_TEXT_SPANS_FIELD);
            if (!(rawSpans instanceof List<?>)) {
                return;
            }
            List<?> spans = (List<?>) rawSpans;
            if (spans.size() != 1) {
                return;
            }
            Object span = spans.get(0);
            if (span == null || !readBooleanField(span, VoiceFirstConfig.SPAN_IS_FINAL_FIELD)) {
                return;
            }
            Object action = readObjectField(span, VoiceFirstConfig.SPAN_ACTION_FIELD);
            if (action == null) {
                return;
            }
            int intent = readIntField(action, VoiceFirstConfig.ACTION_INTENT_FIELD);
            if (intent == INTENT_EDIT) {
                return;
            }
            String rawField = readStringField(action, VoiceFirstConfig.ACTION_RAW_TEXT_FIELD);
            if (rawField == null || rawField.trim().isEmpty()) {
                return;
            }
            if (isSpokenEditCommand(rawField)) {
                return;
            }

            int actionFlags = readIntField(action, VoiceFirstConfig.ACTION_FLAGS_FIELD);
            boolean hasDiff = (actionFlags & ACTION_HAS_DIFF_BIT) != 0;
            Object diff = hasDiff ? readObjectField(action, VoiceFirstConfig.ACTION_DIFF_FIELD) : null;

            String[] surr = readSurroundingText(extension, hasDiff);
            String before = surr[0];
            String selected = surr[1];
            String after = surr[2];
            if (!selected.isEmpty()) {
                return;
            }

            String cleanedCombined;
            if (diff != null) {
                cleanedCombined = nonNull(readStringField(diff, VoiceFirstConfig.DIFF_PREFIX_FIELD))
                        + nonNull(readStringField(diff, VoiceFirstConfig.DIFF_MIDDLE_FIELD))
                        + nonNull(readStringField(diff, VoiceFirstConfig.DIFF_SUFFIX_FIELD));
            } else {
                cleanedCombined = nonNull(readStringField(span, VoiceFirstConfig.SPAN_TEXT_FIELD));
            }

            String effectiveRaw = stripSurrounding(rawField, before, after);
            String effectiveCleaned = stripSurrounding(cleanedCombined, before, after);
            if (effectiveRaw.isEmpty() || effectiveRaw.equals(effectiveCleaned)) {
                return;
            }

            if (before.isEmpty() && after.isEmpty()) {
                writeField(action, VoiceFirstConfig.ACTION_DIFF_FIELD, null);
                writeIntField(action, VoiceFirstConfig.ACTION_FLAGS_FIELD,
                        actionFlags & ~ACTION_HAS_DIFF_BIT);
            } else {
                if (diff == null) {
                    diff = createDiffForAction(action);
                }
                if (diff != null) {
                    writeIntField(diff, VoiceFirstConfig.DIFF_FLAGS_FIELD, DIFF_FULL_FLAGS);
                    writeField(diff, VoiceFirstConfig.DIFF_PREFIX_FIELD,
                            joinBeforeAndSpoken(before, effectiveRaw));
                    writeField(diff, VoiceFirstConfig.DIFF_MIDDLE_FIELD, "");
                    writeField(diff, VoiceFirstConfig.DIFF_SUFFIX_FIELD, after);
                    writeField(action, VoiceFirstConfig.ACTION_DIFF_FIELD, diff);
                    writeIntField(action, VoiceFirstConfig.ACTION_FLAGS_FIELD,
                            actionFlags | ACTION_HAS_DIFF_BIT);
                }
            }
            writeField(span, VoiceFirstConfig.SPAN_TEXT_FIELD, effectiveRaw);

            if (!effectiveCleaned.isEmpty()) {
                String cleanedInsert = computeInsertForContext(before, effectiveCleaned);
                vfPendingCleaned = cleanedInsert;
                writeIntField(action, VoiceFirstConfig.ACTION_INTENT_FIELD, INTENT_REWRITE);
            }
        } catch (Throwable throwable) {
            vfPendingCleaned = null;
            logWarn("filterVerbatimVoiceText failed", throwable);
        }
    }

    // -------------------------------------------------------------------------
    // 4. Reverse "Cleaned up" chip & dynamic label swap (kof, kqj, kqi)
    // -------------------------------------------------------------------------

    public static String vfTakePendingCleaned() {
        String pending = vfPendingCleaned;
        vfPendingCleaned = null;
        return pending;
    }

    public static String vfResolveChipArg1(Object latestUndoRange, String originalArg1) {
        String pending = vfTakePendingCleaned();
        if (latestUndoRange != null && pending != null) {
            vfActiveReversedChip = true;
            return pending;
        }
        return originalArg1;
    }

    public static int vfActionChipLabel(int labelRes) {
        if (vfActiveReversedChip && labelRes == VoiceFirstConfig.LABEL_FULL_TRANSCRIPT) {
            return VoiceFirstConfig.LABEL_CLEANED_UP;
        }
        return labelRes;
    }

    public static int vfCustomUndoLabel(int labelRes) {
        if (vfActiveReversedChip && labelRes == VoiceFirstConfig.LABEL_CLEANED_UP) {
            return VoiceFirstConfig.LABEL_FULL_TRANSCRIPT;
        }
        return labelRes;
    }

    public static void vfClearReversedChip() {
        vfActiveReversedChip = false;
        vfPendingCleaned = null;
    }

    // -------------------------------------------------------------------------
    // Pure text helpers (tested directly by JVM unit tests)
    // -------------------------------------------------------------------------

    public static boolean isSpokenEditCommand(String raw) {
        if (raw == null) {
            return false;
        }
        String lower = raw.trim().toLowerCase(Locale.ROOT);
        for (String prefix : SPOKEN_EDIT_PREFIXES) {
            if (lower.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    public static String stripSurrounding(String text, String before, String after) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        int start = 0;
        int end = text.length();
        if (before != null && !before.isEmpty()) {
            if (text.startsWith(before)) {
                start = before.length();
            } else {
                String trimmedBefore = before.trim();
                if (!trimmedBefore.isEmpty() && text.startsWith(trimmedBefore)) {
                    start = trimmedBefore.length();
                }
            }
        }
        if (after != null && !after.isEmpty()) {
            String slice = text.substring(start, end);
            if (slice.endsWith(after)) {
                end -= after.length();
            } else {
                String trimmedAfter = after.trim();
                if (!trimmedAfter.isEmpty() && slice.endsWith(trimmedAfter)) {
                    end -= trimmedAfter.length();
                }
            }
        }
        if (start >= end) {
            return "";
        }
        return text.substring(start, end).trim();
    }

    public static String joinBeforeAndSpoken(String before, String spoken) {
        String safeBefore = before == null ? "" : before;
        String safeSpoken = spoken == null ? "" : spoken;
        if (safeBefore.isEmpty()) {
            return safeSpoken;
        }
        if (safeSpoken.isEmpty()) {
            return safeBefore;
        }
        char lastBefore = safeBefore.charAt(safeBefore.length() - 1);
        char firstSpoken = safeSpoken.charAt(0);
        if (Character.isWhitespace(lastBefore)
                || Character.isWhitespace(firstSpoken)
                || lastBefore == '(' || lastBefore == '[' || lastBefore == '{'
                || lastBefore == '"' || lastBefore == '\'' || lastBefore == '\u201C'
                || lastBefore == '\u2018' || lastBefore == '/'
                || isAttachingPunctuation(firstSpoken)) {
            return safeBefore + safeSpoken;
        }
        return safeBefore + " " + safeSpoken;
    }

    static String computeInsertForContext(String before, String cleaned) {
        if (before == null || before.isEmpty()) {
            return cleaned;
        }
        String joined = joinBeforeAndSpoken(before, cleaned);
        if (joined.startsWith(before)) {
            return joined.substring(before.length());
        }
        return cleaned;
    }

    private static boolean isAttachingPunctuation(char ch) {
        return ch == '.' || ch == ',' || ch == '!' || ch == '?' || ch == ';' || ch == ':'
                || ch == ')' || ch == ']' || ch == '}' || ch == '\'' || ch == '"'
                || ch == '\u201D' || ch == '\u2019' || ch == '%';
    }

    // -------------------------------------------------------------------------
    // Reflection utilities
    // -------------------------------------------------------------------------

    private static String[] readSurroundingText(Object extension, boolean hasDiff) {
        Object surr = null;
        try {
            surr = readObjectField(extension, VoiceFirstConfig.EXTENSION_SURROUNDING_FIELD);
        } catch (Throwable ignored) {
            // Fall through to live operator lookup.
        }
        if (surr == null) {
            try {
                Object textOp = invokeNoArg(extension, VoiceFirstConfig.EXTENSION_OPERATOR_METHOD);
                if (textOp != null) {
                    surr = invokeSurroundingHelper(extension.getClass().getClassLoader(), textOp, hasDiff);
                }
            } catch (Throwable ignored) {
                // Fall back to empty surrounding text.
            }
        }
        if (surr == null) {
            return new String[] {"", "", ""};
        }
        String before = readCharSequenceCall(surr, VoiceFirstConfig.SURROUNDING_BEFORE_METHOD);
        String selected = readCharSequenceCall(surr, VoiceFirstConfig.SURROUNDING_SELECTED_METHOD);
        String after = readCharSequenceCall(surr, VoiceFirstConfig.SURROUNDING_AFTER_METHOD);
        return new String[] {before, selected, after};
    }

    private static Object invokeSurroundingHelper(
            ClassLoader loader, Object textOp, boolean hasDiff) throws Exception {
        Class<?> helperClass = loadClass(loader, VoiceFirstConfig.SURROUNDING_HELPER_CLASS);
        Class<?> operatorClass = loadClass(loader, VoiceFirstConfig.TEXT_OPERATOR_CLASS);
        if (helperClass == null || operatorClass == null) {
            return null;
        }
        Method m = helperClass.getDeclaredMethod(
                VoiceFirstConfig.SURROUNDING_HELPER_METHOD, operatorClass, boolean.class);
        m.setAccessible(true);
        return m.invoke(null, textOp, Boolean.valueOf(hasDiff));
    }

    private static Object createDiffForAction(Object action) {
        try {
            Field f = findField(action.getClass(), VoiceFirstConfig.ACTION_DIFF_FIELD);
            if (f == null) {
                return null;
            }
            Class<?> diffClass = f.getType();
            java.lang.reflect.Constructor<?> ctor = diffClass.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (Throwable throwable) {
            logWarn("createDiffForAction failed", throwable);
            return null;
        }
    }

    private static Class<?> loadClass(ClassLoader loader, String name) throws ClassNotFoundException {
        if (loader != null) {
            return Class.forName(name, false, loader);
        }
        return Class.forName(name);
    }

    private static String readCharSequenceCall(Object target, String methodName) {
        try {
            Object val = invokeNoArg(target, methodName);
            return val != null ? val.toString() : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static Object invokeNoArg(Object target, String methodName) throws Exception {
        Method m = findMethodNoArg(target.getClass(), methodName);
        if (m == null) {
            return null;
        }
        m.setAccessible(true);
        return m.invoke(target);
    }

    private static Method findMethodNoArg(Class<?> owner, String methodName) {
        Class<?> cursor = owner;
        while (cursor != null && cursor != Object.class) {
            try {
                return cursor.getDeclaredMethod(methodName);
            } catch (NoSuchMethodException ignored) {
                cursor = cursor.getSuperclass();
            }
        }
        return null;
    }

    private static Object readObjectField(Object target, String fieldName) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        return f == null ? null : f.get(target);
    }

    private static String readStringField(Object target, String fieldName) throws Exception {
        Object value = readObjectField(target, fieldName);
        return value instanceof String ? (String) value : null;
    }

    private static boolean readBooleanField(Object target, String fieldName) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        return f != null && f.getBoolean(target);
    }

    private static int readIntField(Object target, String fieldName) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        return f != null ? f.getInt(target) : 0;
    }

    private static void writeField(Object target, String fieldName, Object value) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        if (f != null) {
            f.set(target, value);
        }
    }

    private static void writeIntField(Object target, String fieldName, int value) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        if (f != null) {
            f.setInt(target, value);
        }
    }

    private static Field findField(Class<?> owner, String fieldName) {
        Class<?> cursor = owner;
        while (cursor != null && cursor != Object.class) {
            try {
                Field f = cursor.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                cursor = cursor.getSuperclass();
            }
        }
        return null;
    }

    private static String nonNull(String s) {
        return s == null ? "" : s;
    }

    private static void captureContextFromExtension(Object extension) {
        if (extension == null || cachedApplicationContext != null) {
            return;
        }
        try {
            Object raw = readObjectField(extension, RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD);
            if (raw instanceof Context ctx) {
                Context app = ctx.getApplicationContext();
                cachedApplicationContext = app != null ? app : ctx;
            }
        } catch (Throwable ignored) {
            // Fall back to ActivityThread lookup.
        }
    }

    private static Context resolveContext() {
        Context override = applicationContextOverrideForTesting;
        if (override != null) {
            return override;
        }
        Context cached = cachedApplicationContext;
        if (cached != null) {
            return cached;
        }
        Context resolved = reflectedApplication("android.app.ActivityThread", "currentApplication");
        if (resolved == null) {
            resolved = reflectedApplication("android.app.AppGlobals", "getInitialApplication");
        }
        if (resolved != null) {
            Context app = resolved.getApplicationContext();
            cachedApplicationContext = app != null ? app : resolved;
        }
        return cachedApplicationContext;
    }

    private static Context reflectedApplication(String className, String methodName) {
        try {
            Class<?> cls = Class.forName(className);
            Method m = cls.getMethod(methodName);
            Object val = m.invoke(null);
            return val instanceof Application ? (Application) val : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void logWarn(String message, Throwable throwable) {
        try {
            Log.w(TAG, message, throwable);
        } catch (Throwable ignored) {
            // Hooks must never throw into Gboard.
        }
    }
}
