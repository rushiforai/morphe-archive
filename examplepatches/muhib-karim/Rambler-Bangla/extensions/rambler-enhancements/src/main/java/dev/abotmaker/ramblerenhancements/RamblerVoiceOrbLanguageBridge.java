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
 * internal {@code InputMethodEntryManager} and native Voice Toolbar controller.
 */
public final class RamblerVoiceOrbLanguageBridge {
    private static final String TAG = "RamblerVoiceOrb";
    private static final int MAX_BADGE_LENGTH = 7;

    public static final class LanguageOption {
        public final Object nativeEntry;
        public final String badge, displayName, languageTag, layoutId;
        public final boolean active;

        public LanguageOption(
                Object nativeEntry, String badge, String displayName,
                String languageTag, String layoutId, boolean active) {
            this.nativeEntry = nativeEntry;
            this.languageTag = languageTag == null ? "" : languageTag.trim();
            this.layoutId = layoutId == null ? "" : layoutId.trim();
            String safeDisplay = displayName == null ? "" : displayName.trim();
            String safeBadge = isBlank(badge)
                    ? computeBadge(this.languageTag, this.layoutId, safeDisplay)
                    : clampBadge(badge.trim());
            this.badge = safeBadge;
            this.displayName = safeDisplay.isEmpty() ? safeBadge : safeDisplay;
            this.active = active;
        }

        public LanguageOption withActive(boolean nextActive) {
            return this.active == nextActive ? this
                    : new LanguageOption(nativeEntry, badge, displayName, languageTag, layoutId, nextActive);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof LanguageOption that)) return false;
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
            return "LanguageOption{badge='" + badge + "', displayName='" + displayName
                    + "', languageTag='" + languageTag + "', layoutId='" + layoutId
                    + "', active=" + active + '}';
        }
    }

    public interface Backend {
        List<LanguageOption> getEnabledLanguages(Context context);
        LanguageOption getActiveLanguage(Context context);
        boolean switchTo(Context context, LanguageOption option);
        boolean openNativeVoiceToolbar(Context context);
        boolean exitNativeVoiceToolbar(Context context);
    }

    private static final Backend DEFAULT_BACKEND = new GboardReflectionBackend();
    private static volatile Backend backend = DEFAULT_BACKEND;

    private RamblerVoiceOrbLanguageBridge() {}

    public static void setBackendForTesting(Backend testBackend) {
        backend = testBackend != null ? testBackend : DEFAULT_BACKEND;
    }

    public static List<LanguageOption> getEnabledLanguages(Context context) {
        try {
            List<LanguageOption> options = backend.getEnabledLanguages(context);
            return options == null ? Collections.emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(options));
        } catch (Throwable err) {
            logWarningSafely("Failed to read enabled languages", err);
            return Collections.emptyList();
        }
    }

    public static LanguageOption getActiveLanguage(Context context) {
        try { return backend.getActiveLanguage(context); }
        catch (Throwable err) {
            logWarningSafely("Failed to read active language", err);
            return null;
        }
    }

    public static boolean switchTo(Context context, LanguageOption option) {
        if (option == null) return false;
        try {
            boolean switched = backend.switchTo(context, option);
            if (switched) syncScriptFix(option);
            return switched;
        } catch (Throwable err) {
            logWarningSafely("Failed to switch keyboard language", err);
            return false;
        }
    }

    public static LanguageOption cycleNextLanguage(Context context) {
        return cycleLanguage(context, 1);
    }

    public static LanguageOption cycleLanguage(Context context, int delta) {
        List<LanguageOption> enabled = getEnabledLanguages(context);
        int size = enabled.size();
        if (size < 2) return null;
        int activeIndex = -1;
        for (int i = 0; i < size; i++) {
            if (enabled.get(i).active) {
                activeIndex = i;
                break;
            }
        }
        if (activeIndex < 0) {
            LanguageOption active = getActiveLanguage(context);
            if (active != null) activeIndex = findMatchingIndex(enabled, active);
        }
        int step = delta < 0 ? -1 : 1;
        LanguageOption target = enabled.get(((activeIndex >= 0 ? activeIndex : 0) + step + size) % size);
        return switchTo(context, target) ? target.withActive(true) : null;
    }

    public static boolean openNativeVoiceToolbar(Context context) {
        try { return backend.openNativeVoiceToolbar(context); }
        catch (Throwable err) {
            logWarningSafely("Failed to open native voice toolbar", err);
            return false;
        }
    }

    public static boolean exitNativeVoiceToolbar(Context context) {
        try { return backend.exitNativeVoiceToolbar(context); }
        catch (Throwable err) {
            logWarningSafely("Failed to exit native voice toolbar", err);
            return false;
        }
    }

    public static String computeBadge(String languageTag, String layoutId, String displayName) {
        String loc = languageTag == null ? "" : languageTag.trim().toLowerCase(Locale.US).replace('_', '-');
        String lay = layoutId == null ? "" : layoutId.trim().toLowerCase(Locale.US);
        String disp = displayName == null ? "" : displayName.trim();

        boolean isBanglaFamily = loc.equals("bn") || loc.startsWith("bn-")
                || lay.contains("bengali") || lay.contains("bangla");
        boolean isTranslitOrLatinBangla = lay.contains("transliteration") || lay.contains("translit")
                || lay.contains("bengali_latin") || lay.contains("bangla_latin") || lay.contains("phonetic")
                || loc.equals("bn-xu") || loc.startsWith("bn-xu-")
                || loc.equals("bn-xa") || loc.startsWith("bn-xa-")
                || (isBanglaFamily && (loc.contains("-latn")
                        || lay.equals("qwerty") || lay.contains("|qwerty") || lay.contains("qwerty|")));
        if (isTranslitOrLatinBangla) return "abc\u2192\u09ac\u09be\u0982";
        if (isBanglaFamily) return "\u09ac\u09be\u0982\u09b2\u09be";
        if (loc.equals("en") || loc.startsWith("en-")) return "EN";
        if (!loc.isEmpty()) {
            int sep = loc.indexOf('-');
            String primary = sep > 0 ? loc.substring(0, sep) : loc;
            if (primary.length() >= 2 && primary.length() <= 3 && isAsciiLetters(primary)) {
                return primary.toUpperCase(Locale.US);
            }
        }
        return !disp.isEmpty() ? clampBadge(disp) : "LANG";
    }

    public static void syncScriptFix(LanguageOption option) {
        if (option == null) return;
        try { GboardRamblerScriptFix.setActiveGboardKeyboard(option.languageTag, option.layoutId); }
        catch (Throwable ignored) {}
    }

    private static int findMatchingIndex(List<LanguageOption> list, LanguageOption target) {
        for (int i = 0; i < list.size(); i++) {
            LanguageOption c = list.get(i);
            if (c.languageTag.equalsIgnoreCase(target.languageTag)
                    && c.layoutId.equalsIgnoreCase(target.layoutId)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isAsciiLetters(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'))) return false;
        }
        return true;
    }

    private static String clampBadge(String raw) {
        if (raw.length() <= MAX_BADGE_LENGTH) return raw;
        int space = raw.indexOf(' ');
        return (space > 0 && space <= MAX_BADGE_LENGTH)
                ? raw.substring(0, space) : raw.substring(0, MAX_BADGE_LENGTH);
    }

    public static final class GboardReflectionBackend implements Backend {
        @Override
        public List<LanguageOption> getEnabledLanguages(Context context) {
            ClassLoader loader = resolveClassLoader(context);
            try {
                String clsName = RamblerDynamicConfig.VOICE_ORB_ENABLED_ENTRIES_CLASS;
                String methodName = RamblerDynamicConfig.VOICE_ORB_ENABLED_ENTRIES_METHOD;
                if (isBlank(clsName) || isBlank(methodName)) return Collections.emptyList();
                Method getEntries = findMethod(Class.forName(clsName, false, loader), methodName, true);
                if (getEntries == null) return Collections.emptyList();
                if (!(getEntries.invoke(null) instanceof Collection<?> entries) || entries.isEmpty()) {
                    return Collections.emptyList();
                }
                Object activeEntry = readCurrentEntry(resolveImeManager(context, loader));
                List<LanguageOption> results = new ArrayList<>(entries.size());
                boolean matchedActive = false;
                for (Object entry : entries) {
                    if (entry == null) continue;
                    boolean isActive = sameEntry(entry, activeEntry);
                    matchedActive |= isActive;
                    results.add(buildOption(entry, isActive));
                }
                if (!matchedActive && activeEntry != null && !results.isEmpty()) {
                    int idx = findMatchingIndex(results, buildOption(activeEntry, true));
                    if (idx >= 0) results.set(idx, results.get(idx).withActive(true));
                }
                return Collections.unmodifiableList(results);
            } catch (Throwable ignored) {
                return Collections.emptyList();
            }
        }

        @Override
        public LanguageOption getActiveLanguage(Context context) {
            try {
                Object activeEntry = readCurrentEntry(resolveImeManager(context, resolveClassLoader(context)));
                if (activeEntry != null) return buildOption(activeEntry, true);
            } catch (Throwable ignored) {}
            List<LanguageOption> enabled = getEnabledLanguages(context);
            for (LanguageOption opt : enabled) {
                if (opt.active) return opt;
            }
            return enabled.isEmpty() ? null : enabled.get(0);
        }

        @Override
        public boolean switchTo(Context context, LanguageOption option) {
            if (option == null || option.nativeEntry == null) return false;
            ClassLoader loader = resolveClassLoader(context);
            try {
                Object manager = resolveImeManager(context, loader);
                Object switchSource = manager != null ? resolveSwitchSource(loader) : null;
                if (switchSource == null) return false;
                Method switchMethod = findSwitchMethod(
                        manager.getClass(), RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_SWITCH_METHOD,
                        option.nativeEntry, switchSource);
                if (switchMethod == null) return false;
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
            return invokeNativeToolbarStatic(context, RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD);
        }

        @Override
        public boolean exitNativeVoiceToolbar(Context context) {
            return invokeNativeToolbarStatic(context, RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLOSE_METHOD);
        }

        private static boolean invokeNativeToolbarStatic(Context context, String methodName) {
            String clsName = RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLASS;
            if (isBlank(clsName) || isBlank(methodName)) return false;
            try {
                Class<?> toolbarCls = Class.forName(clsName, false, resolveClassLoader(context));
                Method noArg = findMethod(toolbarCls, methodName, true);
                if (noArg != null) {
                    noArg.invoke(null);
                    return true;
                }
                if (context != null) {
                    Method withCtx = findMethod(toolbarCls, methodName, true, Context.class);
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
            String clsName = RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_CLASS;
            String getInstanceName = RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_GET_INSTANCE_METHOD;
            if (isBlank(clsName) || isBlank(getInstanceName)) return null;
            try {
                Class<?> mgrCls = Class.forName(clsName, false, loader);
                Method withCtx = findMethod(mgrCls, getInstanceName, true, Context.class);
                if (withCtx != null && context != null) {
                    Context appCtx = context.getApplicationContext();
                    return withCtx.invoke(null, appCtx != null ? appCtx : context);
                }
                Method noArg = findMethod(mgrCls, getInstanceName, true);
                return noArg != null ? noArg.invoke(null) : null;
            } catch (Throwable ignored) {
                return null;
            }
        }

        private static Object readCurrentEntry(Object manager) {
            String methodName = RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_GET_CURRENT_METHOD;
            if (manager == null || isBlank(methodName)) return null;
            try {
                Method getter = findMethod(manager.getClass(), methodName, false);
                return getter == null ? null : getter.invoke(manager);
            } catch (Throwable ignored) {
                return null;
            }
        }

        private static Object resolveSwitchSource(ClassLoader loader) {
            String srcClassName = RamblerDynamicConfig.VOICE_ORB_SWITCH_SOURCE_CLASS;
            String srcFieldName = RamblerDynamicConfig.VOICE_ORB_SWITCH_SOURCE_FIELD;
            if (isBlank(srcClassName)) return null;
            try {
                Class<?> srcCls = Class.forName(srcClassName, false, loader);
                if (!isBlank(srcFieldName)) {
                    try {
                        Field field = srcCls.getDeclaredField(srcFieldName);
                        field.setAccessible(true);
                        if (Modifier.isStatic(field.getModifiers())) {
                            Object val = field.get(null);
                            if (val != null) return val;
                        }
                    } catch (Throwable ignored) {}
                }
                Object[] constants = srcCls.getEnumConstants();
                if (constants != null && constants.length > 0) return constants[0];
                Method values = findMethod(srcCls, "values", true);
                if (values != null) {
                    Object arr = values.invoke(null);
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
            if (owner == null || isBlank(methodName) || entry == null || switchSource == null) return null;
            Class<?> entryCls = entry.getClass();
            Class<?> srcCls = switchSource.getClass();
            for (Class<?> c = owner; c != null && c != Object.class; c = c.getSuperclass()) {
                Method matched = matchSwitchMethod(c.getDeclaredMethods(), methodName, entryCls, srcCls);
                if (matched != null) return matched;
            }
            return matchSwitchMethod(owner.getMethods(), methodName, entryCls, srcCls);
        }

        private static Method matchSwitchMethod(
                Method[] methods, String name, Class<?> entryCls, Class<?> srcCls) {
            for (Method m : methods) {
                if (!name.equals(m.getName()) || Modifier.isStatic(m.getModifiers())) continue;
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
            return new LanguageOption(
                    entry, badge, isBlank(rawLabel) ? badge : rawLabel, languageTag, layoutId, active);
        }

        private static String extractLanguageTag(Object entry) {
            for (String mName : new String[]{"r", "h", "i"}) {
                try {
                    Method m = findMethod(entry.getClass(), mName, false);
                    if (m == null) continue;
                    Object val = m.invoke(entry);
                    if (val instanceof Locale locale) {
                        String tag = locale.toLanguageTag();
                        if (!isBlank(tag) && !"und".equalsIgnoreCase(tag)) return tag.trim();
                    } else if (val != null) {
                        String text = val.toString();
                        if (!isBlank(text) && !looksLikeDefaultObjectToString(text)) return text.trim();
                    }
                } catch (Throwable ignored) {}
            }
            return "";
        }

        private static String extractLayoutId(Object entry) {
            StringBuilder sb = new StringBuilder();
            try {
                Method gMethod = findMethod(entry.getClass(), "g", false);
                Object imeDef = gMethod != null ? gMethod.invoke(entry) : null;
                Field cField = imeDef != null ? findField(imeDef.getClass(), "c") : null;
                if (cField != null && cField.get(imeDef) instanceof String s && !s.trim().isEmpty()) {
                    sb.append(s.trim());
                }
            } catch (Throwable ignored) {}
            for (String mName : new String[]{"p", "q"}) {
                try {
                    Method m = findMethod(entry.getClass(), mName, false);
                    if (m != null && m.getReturnType() == String.class
                            && m.invoke(entry) instanceof String s) {
                        String trimmed = s.trim();
                        if (!trimmed.isEmpty()) {
                            if (sb.length() == 0) sb.append(trimmed);
                            else if (!sb.toString().equals(trimmed)) sb.append('|').append(trimmed);
                        }
                    }
                } catch (Throwable ignored) {}
            }
            return sb.toString();
        }

        private static String extractDisplayName(Object entry, String languageTag) {
            for (String mName : new String[]{"n", "o"}) {
                try {
                    Method m = findMethod(entry.getClass(), mName, false, int.class);
                    if (m != null && m.invoke(entry, 0) instanceof CharSequence cs) {
                        String text = cs.toString().trim();
                        if (!text.isEmpty()) return text;
                    }
                } catch (Throwable ignored) {}
            }
            if (!isBlank(languageTag)) {
                try {
                    Locale locale = Locale.forLanguageTag(languageTag.replace('_', '-'));
                    String langDisplay = locale.getDisplayLanguage(locale);
                    if (!isBlank(langDisplay) && !"und".equalsIgnoreCase(langDisplay)) return langDisplay.trim();
                    String fallback = locale.getDisplayName();
                    if (!isBlank(fallback) && !"und".equalsIgnoreCase(fallback)) return fallback.trim();
                } catch (Throwable ignored) {}
            }
            return "";
        }

        private static boolean sameEntry(Object a, Object b) {
            if (a == null || b == null) return false;
            if (a == b) return true;
            try { return a.equals(b); } catch (Throwable ignored) { return false; }
        }

        private static boolean looksLikeDefaultObjectToString(String text) {
            int at = text.indexOf('@');
            if (at <= 0 || at + 1 >= text.length()) return false;
            int tailLen = text.length() - at - 1;
            if (tailLen < 4 || tailLen > 16) return false;
            for (int i = at + 1; i < text.length(); i++) {
                char c = text.charAt(i);
                if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F'))) {
                    return false;
                }
            }
            return true;
        }
    }

    private static ClassLoader resolveClassLoader(Context context) {
        return (context != null && context.getClassLoader() != null)
                ? context.getClassLoader()
                : RamblerVoiceOrbLanguageBridge.class.getClassLoader();
    }

    private static Method findMethod(Class<?> cls, String name, boolean wantStatic, Class<?>... params) {
        if (cls == null || isBlank(name)) return null;
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                if (Modifier.isStatic(m.getModifiers()) == wantStatic) {
                    m.setAccessible(true);
                    return m;
                }
            } catch (NoSuchMethodException ignored) {}
        }
        if (!wantStatic) {
            try {
                Method m = cls.getMethod(name, params);
                if (!Modifier.isStatic(m.getModifiers())) {
                    m.setAccessible(true);
                    return m;
                }
            } catch (NoSuchMethodException ignored) {}
        }
        return null;
    }

    private static Field findField(Class<?> cls, String name) {
        if (cls == null || isBlank(name)) return null;
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {}
        }
        return null;
    }

    private static boolean isBlank(String text) { return text == null || text.trim().isEmpty(); }

    private static void logWarningSafely(String message, Throwable err) {
        try { Log.w(TAG, message, err); } catch (Throwable ignored) {}
    }
}
