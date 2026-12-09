package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.util.Log;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Reflection bridge between the Rambler Floating Voice Toolbar / Voice Orb UI and Gboard's
 * internal keyboard language manager ({@code InputMethodEntryManager}) and native Voice Toolbar
 * controller.
 *
 * <p>Uses dynamically fingerprinted symbols from {@link RamblerDynamicConfig} and an injectable
 * {@link Backend} so Robolectric unit tests can exercise language switching and toolbar transitions
 * deterministically without Gboard classes on the classpath.</p>
 */
public final class RamblerVoiceOrbLanguageBridge {
    private static final String TAG = "RamblerVoiceOrb";
    private static final int MAX_BADGE_LENGTH = 7;

    /** Immutable representation of an enabled Gboard keyboard language/layout entry. */
    public static final class LanguageOption {
        public final Object nativeEntry;
        public final String badge;
        public final String displayName;
        public final String languageTag;
        public final String layoutId;
        public final boolean active;

        public LanguageOption(
                Object nativeEntry,
                String badge,
                String displayName,
                String languageTag,
                String layoutId,
                boolean active) {
            this.nativeEntry = nativeEntry;
            this.languageTag = languageTag == null ? "" : languageTag.trim();
            this.layoutId = layoutId == null ? "" : layoutId.trim();
            String safeDisplay = displayName == null ? "" : displayName.trim();
            String safeBadge = (badge == null || badge.trim().isEmpty())
                    ? computeBadge(this.languageTag, this.layoutId, safeDisplay)
                    : clampBadge(badge.trim());
            this.badge = safeBadge;
            this.displayName = safeDisplay.isEmpty() ? safeBadge : safeDisplay;
            this.active = active;
        }

        public LanguageOption withActive(boolean nextActive) {
            if (this.active == nextActive) {
                return this;
            }
            return new LanguageOption(
                    nativeEntry, badge, displayName, languageTag, layoutId, nextActive);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof LanguageOption)) {
                return false;
            }
            LanguageOption that = (LanguageOption) other;
            return active == that.active
                    && Objects.equals(badge, that.badge)
                    && Objects.equals(displayName, that.displayName)
                    && Objects.equals(languageTag, that.languageTag)
                    && Objects.equals(layoutId, that.layoutId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(badge, displayName, languageTag, layoutId, active);
        }

        @Override
        public String toString() {
            return "LanguageOption{badge='" + badge
                    + "', displayName='" + displayName
                    + "', languageTag='" + languageTag
                    + "', layoutId='" + layoutId
                    + "', active=" + active + '}';
        }
    }

    /** Pluggable backend for Gboard keyboard enumeration, switching, and native voice toolbar. */
    public interface Backend {
        List<LanguageOption> getEnabledLanguages(Context context);

        LanguageOption getActiveLanguage(Context context);

        boolean switchTo(Context context, LanguageOption option);

        boolean openNativeVoiceToolbar(Context context);

        boolean exitNativeVoiceToolbar(Context context);
    }

    private static final Backend DEFAULT_BACKEND = new GboardReflectionBackend();
    private static volatile Backend backend = DEFAULT_BACKEND;

    private RamblerVoiceOrbLanguageBridge() {
    }

    /** Overrides the language bridge backend for unit tests; pass {@code null} to restore default. */
    public static void setBackendForTesting(Backend testBackend) {
        backend = testBackend != null ? testBackend : DEFAULT_BACKEND;
    }

    /** Returns all enabled Gboard keyboard entries, or an empty list if unavailable. */
    public static List<LanguageOption> getEnabledLanguages(Context context) {
        try {
            List<LanguageOption> options = backend.getEnabledLanguages(context);
            return options == null
                    ? Collections.<LanguageOption>emptyList()
                    : Collections.unmodifiableList(new ArrayList<LanguageOption>(options));
        } catch (Throwable err) {
            logWarningSafely("Failed to read enabled languages", err);
            return Collections.emptyList();
        }
    }

    /** Returns the currently active Gboard keyboard entry, or {@code null} if unavailable. */
    public static LanguageOption getActiveLanguage(Context context) {
        try {
            return backend.getActiveLanguage(context);
        } catch (Throwable err) {
            logWarningSafely("Failed to read active language", err);
            return null;
        }
    }

    /**
     * Switches Gboard's active keyboard entry to {@code option} and immediately syncs
     * {@link GboardRamblerScriptFix} so the next dictated utterance uses the selected layout.
     */
    public static boolean switchTo(Context context, LanguageOption option) {
        if (option == null) {
            return false;
        }
        try {
            boolean switched = backend.switchTo(context, option);
            if (switched) {
                syncScriptFix(option);
            }
            return switched;
        } catch (Throwable err) {
            logWarningSafely("Failed to switch keyboard language", err);
            return false;
        }
    }

    /**
     * Cycles Gboard's active keyboard entry to the next entry in {@link #getEnabledLanguages}
     * (wrapping around from the last entry back to index 0).
     *
     * @return the newly active {@link LanguageOption} (with {@code active == true}), or
     *         {@code null} if fewer than 2 enabled languages exist or switching fails.
     */
    public static LanguageOption cycleNextLanguage(Context context) {
        return cycleLanguage(context, 1);
    }

    /**
     * Cycles Gboard's active keyboard entry forward ({@code delta >= 0}) or backward
     * ({@code delta < 0}) through {@link #getEnabledLanguages}, wrapping around cleanly and
     * immediately syncing {@link GboardRamblerScriptFix}.
     *
     * @return the newly active {@link LanguageOption} (with {@code active == true}), or
     *         {@code null} if fewer than 2 enabled languages exist or switching fails.
     */
    public static LanguageOption cycleLanguage(Context context, int delta) {
        List<LanguageOption> enabled = getEnabledLanguages(context);
        int size = enabled.size();
        if (size < 2) {
            return null;
        }
        int activeIndex = -1;
        for (int i = 0; i < size; i++) {
            if (enabled.get(i).active) {
                activeIndex = i;
                break;
            }
        }
        if (activeIndex < 0) {
            LanguageOption active = getActiveLanguage(context);
            if (active != null) {
                for (int i = 0; i < size; i++) {
                    LanguageOption candidate = enabled.get(i);
                    if (candidate.languageTag.equalsIgnoreCase(active.languageTag)
                            && candidate.layoutId.equalsIgnoreCase(active.layoutId)) {
                        activeIndex = i;
                        break;
                    }
                }
            }
        }
        int step = delta < 0 ? -1 : 1;
        int baseIndex = activeIndex >= 0 ? activeIndex : 0;
        int nextIndex = (baseIndex + step + size) % size;
        LanguageOption target = enabled.get(nextIndex);
        if (!switchTo(context, target)) {
            return null;
        }
        return target.withActive(true);
    }

    /** Opens Gboard's native collapsed Voice Toolbar safely. */
    public static boolean openNativeVoiceToolbar(Context context) {
        try {
            return backend.openNativeVoiceToolbar(context);
        } catch (Throwable err) {
            logWarningSafely("Failed to open native voice toolbar", err);
            return false;
        }
    }

    /** Exits Gboard's native collapsed Voice Toolbar safely. */
    public static boolean exitNativeVoiceToolbar(Context context) {
        try {
            return backend.exitNativeVoiceToolbar(context);
        } catch (Throwable err) {
            logWarningSafely("Failed to exit native voice toolbar", err);
            return false;
        }
    }

    /**
     * Computes a compact pill badge (&lt;= 7 chars) aligned with Rambler's 3-mode Bangla engine:
     * <ul>
     *   <li>{@code "বাংলা"} for Pure Bangla ({@code ime_bengali_bangladesh} / native Bangla)</li>
     *   <li>{@code "abc→বাং"} for Mixed transliteration / phonetic ({@code bn-XU}, {@code transliteration}, {@code bengali_latin})</li>
     *   <li>{@code "EN"} for English</li>
     *   <li>Uppercase 2-3 char ISO language code or short label otherwise</li>
     * </ul>
     */
    public static String computeBadge(String languageTag, String layoutId, String displayName) {
        String loc = languageTag == null
                ? ""
                : languageTag.trim().toLowerCase(Locale.US).replace('_', '-');
        String lay = layoutId == null ? "" : layoutId.trim().toLowerCase(Locale.US);
        String disp = displayName == null ? "" : displayName.trim();

        boolean isBanglaFamily = loc.equals("bn")
                || loc.startsWith("bn-")
                || lay.contains("bengali")
                || lay.contains("bangla");
        boolean isTranslitOrLatinBangla = lay.contains("transliteration")
                || lay.contains("translit")
                || lay.contains("bengali_latin")
                || lay.contains("bangla_latin")
                || lay.contains("phonetic")
                || loc.equals("bn-xu")
                || loc.startsWith("bn-xu-")
                || loc.equals("bn-xa")
                || loc.startsWith("bn-xa-")
                || (isBanglaFamily && (loc.contains("-latn")
                        || lay.equals("qwerty")
                        || lay.contains("|qwerty")
                        || lay.contains("qwerty|")));
        if (isTranslitOrLatinBangla) {
            return "abc\u2192\u09ac\u09be\u0982";
        }
        if (isBanglaFamily) {
            return "\u09ac\u09be\u0982\u09b2\u09be";
        }
        if (loc.equals("en") || loc.startsWith("en-")) {
            return "EN";
        }
        if (!loc.isEmpty()) {
            int sep = loc.indexOf('-');
            String primary = sep > 0 ? loc.substring(0, sep) : loc;
            if (primary.length() >= 2 && primary.length() <= 3 && isAsciiLetters(primary)) {
                return primary.toUpperCase(Locale.US);
            }
        }
        if (!disp.isEmpty()) {
            return clampBadge(disp);
        }
        return "LANG";
    }

    private static boolean isAsciiLetters(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'))) {
                return false;
            }
        }
        return true;
    }

    private static String clampBadge(String raw) {
        if (raw.length() <= MAX_BADGE_LENGTH) {
            return raw;
        }
        int space = raw.indexOf(' ');
        if (space > 0 && space <= MAX_BADGE_LENGTH) {
            return raw.substring(0, space);
        }
        return raw.substring(0, MAX_BADGE_LENGTH);
    }

    /** Immediately syncs {@link GboardRamblerScriptFix} to {@code option}'s language and layout. */
    public static void syncScriptFix(LanguageOption option) {
        if (option == null) {
            return;
        }
        try {
            GboardRamblerScriptFix.setActiveGboardKeyboard(option.languageTag, option.layoutId);
        } catch (Throwable ignored) {
            // Optional Bangla script engine sync.
        }
    }

    /** Default reflective implementation targeting Gboard's internal IME entry & toolbar classes. */
    public static final class GboardReflectionBackend implements Backend {
        @Override
        public List<LanguageOption> getEnabledLanguages(Context context) {
            ClassLoader loader = resolveClassLoader(context);
            List<LanguageOption> results = new ArrayList<LanguageOption>();
            try {
                String entriesClassName = RamblerDynamicConfig.VOICE_ORB_ENABLED_ENTRIES_CLASS;
                String entriesMethodName = RamblerDynamicConfig.VOICE_ORB_ENABLED_ENTRIES_METHOD;
                if (isBlank(entriesClassName) || isBlank(entriesMethodName)) {
                    return Collections.emptyList();
                }
                Class<?> entriesCls = Class.forName(entriesClassName, false, loader);
                Method getEntriesMethod = findStaticMethod(entriesCls, entriesMethodName);
                if (getEntriesMethod == null) {
                    return Collections.emptyList();
                }
                Object rawEntries = getEntriesMethod.invoke(null);
                if (!(rawEntries instanceof Collection<?>)) {
                    return Collections.emptyList();
                }
                Collection<?> entries = (Collection<?>) rawEntries;
                if (entries.isEmpty()) {
                    return Collections.emptyList();
                }

                Object manager = resolveImeManager(context, loader);
                Object activeEntry = readCurrentEntry(manager);
                boolean matchedActive = false;

                for (Object entry : entries) {
                    if (entry == null) {
                        continue;
                    }
                    boolean isActive = sameEntry(entry, activeEntry);
                    if (isActive) {
                        matchedActive = true;
                    }
                    results.add(buildOption(entry, isActive));
                }

                if (!matchedActive && activeEntry != null && !results.isEmpty()) {
                    LanguageOption activeOpt = buildOption(activeEntry, true);
                    for (int i = 0; i < results.size(); i++) {
                        LanguageOption candidate = results.get(i);
                        if (candidate.languageTag.equalsIgnoreCase(activeOpt.languageTag)
                                && candidate.layoutId.equalsIgnoreCase(activeOpt.layoutId)) {
                            results.set(i, candidate.withActive(true));
                            break;
                        }
                    }
                }
                return Collections.unmodifiableList(results);
            } catch (Throwable ignored) {
                return Collections.emptyList();
            }
        }

        @Override
        public LanguageOption getActiveLanguage(Context context) {
            ClassLoader loader = resolveClassLoader(context);
            try {
                Object manager = resolveImeManager(context, loader);
                Object activeEntry = readCurrentEntry(manager);
                if (activeEntry != null) {
                    return buildOption(activeEntry, true);
                }
            } catch (Throwable ignored) {
                // Fall back to enabled list scan.
            }
            List<LanguageOption> enabled = getEnabledLanguages(context);
            for (LanguageOption opt : enabled) {
                if (opt.active) {
                    return opt;
                }
            }
            return enabled.isEmpty() ? null : enabled.get(0);
        }

        @Override
        public boolean switchTo(Context context, LanguageOption option) {
            if (option == null || option.nativeEntry == null) {
                return false;
            }
            ClassLoader loader = resolveClassLoader(context);
            try {
                Object manager = resolveImeManager(context, loader);
                if (manager == null) {
                    return false;
                }
                Object switchSource = resolveSwitchSource(loader);
                if (switchSource == null) {
                    return false;
                }
                Method switchMethod = findSwitchMethod(
                        manager.getClass(),
                        RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_SWITCH_METHOD,
                        option.nativeEntry,
                        switchSource);
                if (switchMethod == null) {
                    return false;
                }
                switchMethod.invoke(manager, option.nativeEntry, switchSource);
                syncScriptFix(option);
                return true;
            } catch (Throwable err) {
                logWarningSafely("Failed to invoke Gboard IME language switch", err);
                return false;
            }
        }

        @Override
        public boolean openNativeVoiceToolbar(Context context) {
            return invokeNativeToolbarStatic(
                    context, RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD);
        }

        @Override
        public boolean exitNativeVoiceToolbar(Context context) {
            return invokeNativeToolbarStatic(
                    context, RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLOSE_METHOD);
        }

        private static boolean invokeNativeToolbarStatic(Context context, String methodName) {
            String clsName = RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLASS;
            if (isBlank(clsName) || isBlank(methodName)) {
                return false;
            }
            try {
                ClassLoader loader = resolveClassLoader(context);
                Class<?> toolbarCls = Class.forName(clsName, false, loader);
                Method noArg = findStaticMethod(toolbarCls, methodName);
                if (noArg != null) {
                    noArg.invoke(null);
                    return true;
                }
                if (context != null) {
                    Method withCtx = findStaticMethod(toolbarCls, methodName, Context.class);
                    if (withCtx != null) {
                        withCtx.invoke(null, context);
                        return true;
                    }
                }
                return false;
            } catch (Throwable err) {
                logWarningSafely("Failed to invoke native voice toolbar method " + methodName, err);
                return false;
            }
        }

        private static Object resolveImeManager(Context context, ClassLoader loader) {
            String mgrClassName = RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_CLASS;
            String getInstanceName = RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_GET_INSTANCE_METHOD;
            if (isBlank(mgrClassName) || isBlank(getInstanceName)) {
                return null;
            }
            try {
                Class<?> mgrCls = Class.forName(mgrClassName, false, loader);
                Method getInstance = findStaticMethod(mgrCls, getInstanceName, Context.class);
                if (getInstance != null && context != null) {
                    Context appCtx = context.getApplicationContext();
                    return getInstance.invoke(null, appCtx != null ? appCtx : context);
                }
                Method noArg = findStaticMethod(mgrCls, getInstanceName);
                if (noArg != null) {
                    return noArg.invoke(null);
                }
                return null;
            } catch (Throwable ignored) {
                return null;
            }
        }

        private static Object readCurrentEntry(Object manager) {
            if (manager == null) {
                return null;
            }
            String methodName = RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_GET_CURRENT_METHOD;
            if (isBlank(methodName)) {
                return null;
            }
            try {
                Method getter = findNoArgInstanceMethod(manager.getClass(), methodName);
                return getter == null ? null : getter.invoke(manager);
            } catch (Throwable ignored) {
                return null;
            }
        }

        private static Object resolveSwitchSource(ClassLoader loader) {
            String srcClassName = RamblerDynamicConfig.VOICE_ORB_SWITCH_SOURCE_CLASS;
            String srcFieldName = RamblerDynamicConfig.VOICE_ORB_SWITCH_SOURCE_FIELD;
            if (isBlank(srcClassName)) {
                return null;
            }
            try {
                Class<?> srcCls = Class.forName(srcClassName, false, loader);
                if (!isBlank(srcFieldName)) {
                    try {
                        Field field = srcCls.getDeclaredField(srcFieldName);
                        field.setAccessible(true);
                        if (Modifier.isStatic(field.getModifiers())) {
                            Object val = field.get(null);
                            if (val != null) {
                                return val;
                            }
                        }
                    } catch (Throwable ignored) {
                        // Fall back to first enum constant.
                    }
                }
                Object[] enumConstants = srcCls.getEnumConstants();
                if (enumConstants != null && enumConstants.length > 0) {
                    return enumConstants[0];
                }
                Method valuesMethod = findStaticMethod(srcCls, "values");
                if (valuesMethod != null) {
                    Object arr = valuesMethod.invoke(null);
                    if (arr != null && arr.getClass().isArray() && Array.getLength(arr) > 0) {
                        return Array.get(arr, 0);
                    }
                }
                return null;
            } catch (Throwable ignored) {
                return null;
            }
        }

        private static Method findSwitchMethod(
                Class<?> owner, String methodName, Object entry, Object switchSource) {
            if (owner == null || isBlank(methodName) || entry == null || switchSource == null) {
                return null;
            }
            Class<?> entryCls = entry.getClass();
            Class<?> srcCls = switchSource.getClass();
            for (Class<?> cursor = owner; cursor != null && cursor != Object.class; cursor = cursor.getSuperclass()) {
                for (Method m : cursor.getDeclaredMethods()) {
                    if (!methodName.equals(m.getName()) || Modifier.isStatic(m.getModifiers())) {
                        continue;
                    }
                    Class<?>[] params = m.getParameterTypes();
                    if (params.length == 2
                            && params[0].isAssignableFrom(entryCls)
                            && params[1].isAssignableFrom(srcCls)) {
                        m.setAccessible(true);
                        return m;
                    }
                }
            }
            for (Method m : owner.getMethods()) {
                if (!methodName.equals(m.getName()) || Modifier.isStatic(m.getModifiers())) {
                    continue;
                }
                Class<?>[] params = m.getParameterTypes();
                if (params.length == 2
                        && params[0].isAssignableFrom(entryCls)
                        && params[1].isAssignableFrom(srcCls)) {
                    m.setAccessible(true);
                    return m;
                }
            }
            return null;
        }

        private static LanguageOption buildOption(Object entry, boolean active) {
            String languageTag = extractLanguageTag(entry);
            String layoutId = extractLayoutId(entry);
            String rawLabel = extractDisplayName(entry, languageTag);
            String badge = computeBadge(languageTag, layoutId, rawLabel);
            String displayName = isBlank(rawLabel) ? badge : rawLabel;
            return new LanguageOption(entry, badge, displayName, languageTag, layoutId, active);
        }

        private static String extractLanguageTag(Object entry) {
            for (String mName : new String[] { "r", "h", "i" }) {
                try {
                    Method m = findNoArgInstanceMethod(entry.getClass(), mName);
                    if (m == null) {
                        continue;
                    }
                    Object val = m.invoke(entry);
                    if (val instanceof Locale) {
                        Locale locale = (Locale) val;
                        String tag = locale.toLanguageTag();
                        if (!isBlank(tag) && !"und".equalsIgnoreCase(tag)) {
                            return tag.trim();
                        }
                    } else if (val != null) {
                        String text = val.toString();
                        if (!isBlank(text) && !looksLikeDefaultObjectToString(text)) {
                            return text.trim();
                        }
                    }
                } catch (Throwable ignored) {
                    // Try next accessor.
                }
            }
            return "";
        }

        private static String extractLayoutId(Object entry) {
            StringBuilder sb = new StringBuilder();
            try {
                Method gMethod = findNoArgInstanceMethod(entry.getClass(), "g");
                if (gMethod != null) {
                    Object imeDef = gMethod.invoke(entry);
                    if (imeDef != null) {
                        Field cField = findField(imeDef.getClass(), "c");
                        if (cField != null) {
                            Object stringId = cField.get(imeDef);
                            if (stringId instanceof String) {
                                String s = (String) stringId;
                                if (!s.trim().isEmpty()) {
                                    sb.append(s.trim());
                                }
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
                // Best-effort ImeDef.c extraction.
            }
            for (String mName : new String[] { "p", "q" }) {
                try {
                    Method m = findNoArgInstanceMethod(entry.getClass(), mName);
                    if (m != null && m.getReturnType() == String.class) {
                        Object val = m.invoke(entry);
                        if (val instanceof String) {
                            String trimmed = ((String) val).trim();
                            if (!trimmed.isEmpty()) {
                                if (sb.length() == 0) {
                                    sb.append(trimmed);
                                } else if (!sb.toString().equals(trimmed)) {
                                    sb.append('|').append(trimmed);
                                }
                            }
                        }
                    }
                } catch (Throwable ignored) {
                    // Best-effort variant extraction.
                }
            }
            return sb.toString();
        }

        private static String extractDisplayName(Object entry, String languageTag) {
            for (String mName : new String[] { "n", "o" }) {
                try {
                    Method m = findOneArgInstanceMethod(entry.getClass(), mName, int.class);
                    if (m == null) {
                        continue;
                    }
                    Object val = m.invoke(entry, Integer.valueOf(0));
                    if (val instanceof CharSequence) {
                        String text = val.toString().trim();
                        if (!text.isEmpty()) {
                            return text;
                        }
                    }
                } catch (Throwable ignored) {
                    // Try next label method.
                }
            }
            if (!isBlank(languageTag)) {
                try {
                    Locale locale = Locale.forLanguageTag(languageTag.replace('_', '-'));
                    String langDisplay = locale.getDisplayLanguage(locale);
                    if (!isBlank(langDisplay) && !"und".equalsIgnoreCase(langDisplay)) {
                        return langDisplay.trim();
                    }
                    String fallback = locale.getDisplayName();
                    if (!isBlank(fallback) && !"und".equalsIgnoreCase(fallback)) {
                        return fallback.trim();
                    }
                } catch (Throwable ignored) {
                    // Fall back to badge.
                }
            }
            return "";
        }

        private static boolean sameEntry(Object a, Object b) {
            if (a == null || b == null) {
                return false;
            }
            if (a == b) {
                return true;
            }
            try {
                return a.equals(b);
            } catch (Throwable ignored) {
                return false;
            }
        }

        private static boolean looksLikeDefaultObjectToString(String text) {
            int at = text.indexOf('@');
            if (at <= 0 || at + 1 >= text.length()) {
                return false;
            }
            String tail = text.substring(at + 1);
            if (tail.length() < 4 || tail.length() > 16) {
                return false;
            }
            for (int i = 0; i < tail.length(); i++) {
                char c = tail.charAt(i);
                boolean hex = (c >= '0' && c <= '9')
                        || (c >= 'a' && c <= 'f')
                        || (c >= 'A' && c <= 'F');
                if (!hex) {
                    return false;
                }
            }
            return true;
        }
    }

    private static ClassLoader resolveClassLoader(Context context) {
        if (context != null && context.getClassLoader() != null) {
            return context.getClassLoader();
        }
        return RamblerVoiceOrbLanguageBridge.class.getClassLoader();
    }

    private static Method findStaticMethod(Class<?> cls, String name, Class<?>... params) {
        if (cls == null || isBlank(name)) {
            return null;
        }
        for (Class<?> cursor = cls; cursor != null && cursor != Object.class; cursor = cursor.getSuperclass()) {
            try {
                Method m = cursor.getDeclaredMethod(name, params);
                if (Modifier.isStatic(m.getModifiers())) {
                    m.setAccessible(true);
                    return m;
                }
            } catch (NoSuchMethodException ignored) {
                // Walk superclass.
            }
        }
        return null;
    }

    private static Method findNoArgInstanceMethod(Class<?> cls, String name) {
        if (cls == null || isBlank(name)) {
            return null;
        }
        for (Class<?> cursor = cls; cursor != null && cursor != Object.class; cursor = cursor.getSuperclass()) {
            try {
                Method m = cursor.getDeclaredMethod(name);
                if (!Modifier.isStatic(m.getModifiers())) {
                    m.setAccessible(true);
                    return m;
                }
            } catch (NoSuchMethodException ignored) {
                // Walk superclass.
            }
        }
        try {
            Method m = cls.getMethod(name);
            if (!Modifier.isStatic(m.getModifiers())) {
                m.setAccessible(true);
                return m;
            }
        } catch (NoSuchMethodException ignored) {
            // Not found.
        }
        return null;
    }

    private static Method findOneArgInstanceMethod(Class<?> cls, String name, Class<?> param) {
        if (cls == null || isBlank(name)) {
            return null;
        }
        for (Class<?> cursor = cls; cursor != null && cursor != Object.class; cursor = cursor.getSuperclass()) {
            try {
                Method m = cursor.getDeclaredMethod(name, param);
                if (!Modifier.isStatic(m.getModifiers())) {
                    m.setAccessible(true);
                    return m;
                }
            } catch (NoSuchMethodException ignored) {
                // Walk superclass.
            }
        }
        try {
            Method m = cls.getMethod(name, param);
            if (!Modifier.isStatic(m.getModifiers())) {
                m.setAccessible(true);
                return m;
            }
        } catch (NoSuchMethodException ignored) {
            // Not found.
        }
        return null;
    }

    private static Field findField(Class<?> cls, String name) {
        if (cls == null || isBlank(name)) {
            return null;
        }
        for (Class<?> cursor = cls; cursor != null && cursor != Object.class; cursor = cursor.getSuperclass()) {
            try {
                Field f = cursor.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                // Walk superclass.
            }
        }
        return null;
    }

    private static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    private static void logWarningSafely(String message, Throwable err) {
        try {
            Log.w(TAG, message, err);
        } catch (Throwable ignored) {
            // Never propagate logging failures into Gboard.
        }
    }
}
