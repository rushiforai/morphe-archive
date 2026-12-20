package dev.abotmaker.ramblerenhancements;

import android.content.Context;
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

/** Reflection bridge between the Rambler Floating Voice Toolbar / Voice Orb UI and Gboard IME entries. */
public final class RamblerVoiceOrbLanguageBridge {
    private static final String TAG = "RamblerVoiceOrb";
    private static final int MAX_BADGE_LENGTH = 7;
    private static final String[] TAG_METHODS = {"r", "h", "i"}, LAYOUT_METHODS = {"p", "q"}, DISPLAY_METHODS = {"n", "o"};

    public static final class LanguageOption {
        public final Object nativeEntry;
        public final String badge, displayName, languageTag, layoutId;
        public final boolean active;
        public LanguageOption(Object nativeEntry, String badge, String displayName, String languageTag, String layoutId, boolean active) {
            this.nativeEntry = nativeEntry; this.languageTag = languageTag == null ? "" : languageTag.trim(); this.layoutId = layoutId == null ? "" : layoutId.trim();
            String sd = displayName == null ? "" : displayName.trim();
            this.badge = isBlank(badge) ? computeBadge(this.languageTag, this.layoutId, sd) : clampBadge(badge.trim());
            this.displayName = sd.isEmpty() ? this.badge : sd; this.active = active;
        }
        public LanguageOption withActive(boolean next) { return active == next ? this : new LanguageOption(nativeEntry, badge, displayName, languageTag, layoutId, next); }
        @Override public boolean equals(Object o) { return this == o || (o instanceof LanguageOption t && active == t.active && Objects.equals(badge, t.badge) && Objects.equals(displayName, t.displayName) && Objects.equals(languageTag, t.languageTag) && Objects.equals(layoutId, t.layoutId)); }
        @Override public int hashCode() { return Objects.hash(badge, displayName, languageTag, layoutId, active); }
        @Override public String toString() { return "LanguageOption{badge='" + badge + "', displayName='" + displayName + "', languageTag='" + languageTag + "', layoutId='" + layoutId + "', active=" + active + '}'; }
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
    public static void setBackendForTesting(Backend testBackend) { backend = testBackend != null ? testBackend : DEFAULT_BACKEND; }
    public static List<LanguageOption> getEnabledLanguages(Context c) {
        try { List<LanguageOption> o = backend.getEnabledLanguages(c); return o == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(o)); }
        catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to read enabled languages", err); return Collections.emptyList(); }
    }
    public static LanguageOption getActiveLanguage(Context c) { try { return backend.getActiveLanguage(c); } catch (Throwable e) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to read active language", e); return null; } }
    public static boolean switchTo(Context c, LanguageOption o) { if (o == null) return false; try { boolean ok = backend.switchTo(c, o); if (ok) syncScriptFix(o); return ok; } catch (Throwable e) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to switch keyboard language", e); return false; } }
    public static LanguageOption cycleNextLanguage(Context c) { return cycleLanguage(c, 1); }
    public static LanguageOption cycleLanguage(Context c, int delta) {
        List<LanguageOption> en = getEnabledLanguages(c); int sz = en.size(); if (sz < 2) return null;
        int actIdx = -1; for (int i = 0; i < sz; i++) if (en.get(i).active) { actIdx = i; break; }
        if (actIdx < 0) { LanguageOption a = getActiveLanguage(c); if (a != null) actIdx = findMatchingIndex(en, a); }
        LanguageOption target = en.get(((actIdx >= 0 ? actIdx : 0) + (delta < 0 ? -1 : 1) + sz) % sz);
        return switchTo(c, target) ? target.withActive(true) : null;
    }
    public static boolean openNativeVoiceToolbar(Context c) { try { return backend.openNativeVoiceToolbar(c); } catch (Throwable e) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to open native voice toolbar", e); return false; } }
    public static boolean exitNativeVoiceToolbar(Context c) { try { return backend.exitNativeVoiceToolbar(c); } catch (Throwable e) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to exit native voice toolbar", e); return false; } }

    public static String computeBadge(String languageTag, String layoutId, String displayName) {
        String loc = languageTag == null ? "" : languageTag.trim().toLowerCase(Locale.US).replace('_', '-'), lay = layoutId == null ? "" : layoutId.trim().toLowerCase(Locale.US), disp = displayName == null ? "" : displayName.trim();
        boolean isBn = loc.equals("bn") || loc.startsWith("bn-") || lay.contains("bengali") || lay.contains("bangla");
        boolean isTr = lay.contains("transliteration") || lay.contains("translit") || lay.contains("bengali_latin") || lay.contains("bangla_latin") || lay.contains("phonetic")
                || loc.equals("bn-xu") || loc.startsWith("bn-xu-") || loc.equals("bn-xa") || loc.startsWith("bn-xa-") || (isBn && (loc.contains("-latn") || lay.equals("qwerty") || lay.contains("|qwerty") || lay.contains("qwerty|")));
        if (isTr) return "abc\u2192\u09ac\u09be\u0982"; if (isBn) return "\u09ac\u09be\u0982\u09b2\u09be"; if (loc.equals("en") || loc.startsWith("en-")) return "EN";
        if (!loc.isEmpty()) { int sep = loc.indexOf('-'); String p = sep > 0 ? loc.substring(0, sep) : loc; if (p.length() >= 2 && p.length() <= 3 && isAsciiLetters(p)) return p.toUpperCase(Locale.US); }
        return !disp.isEmpty() ? clampBadge(disp) : "LANG";
    }
    public static void syncScriptFix(LanguageOption o) { if (o != null) try { GboardRamblerScriptFix.setActiveGboardKeyboard(o.languageTag, o.layoutId); } catch (Throwable ignored) {} }
    private static int findMatchingIndex(List<LanguageOption> l, LanguageOption t) { for (int i = 0; i < l.size(); i++) { LanguageOption c = l.get(i); if (c.languageTag.equalsIgnoreCase(t.languageTag) && c.layoutId.equalsIgnoreCase(t.layoutId)) return i; } return -1; }
    private static boolean isAsciiLetters(String t) { for (int i = 0; i < t.length(); i++) { char c = t.charAt(i); if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'))) return false; } return true; }
    private static String clampBadge(String raw) { if (raw.length() <= MAX_BADGE_LENGTH) return raw; int sp = raw.indexOf(' '); return (sp > 0 && sp <= MAX_BADGE_LENGTH) ? raw.substring(0, sp) : raw.substring(0, MAX_BADGE_LENGTH); }

    public static final class GboardReflectionBackend implements Backend {
        @Override public List<LanguageOption> getEnabledLanguages(Context ctx) {
            ClassLoader ld = resolveClassLoader(ctx);
            try {
                Method ge = findMethod(RamblerReflect.classOrNull(RamblerDynamicConfig.VOICE_ORB_ENABLED_ENTRIES_CLASS, ld), RamblerDynamicConfig.VOICE_ORB_ENABLED_ENTRIES_METHOD, true);
                if (ge == null || !(ge.invoke(null) instanceof Collection<?> entries) || entries.isEmpty()) return Collections.emptyList();
                Object act = readCurrentEntry(resolveImeManager(ctx, ld)); List<LanguageOption> res = new ArrayList<>(entries.size()); boolean matched = false;
                for (Object e : entries) { if (e == null) continue; boolean isAct = sameEntry(e, act); matched |= isAct; res.add(buildOption(e, isAct)); }
                if (!matched && act != null && !res.isEmpty()) { int i = findMatchingIndex(res, buildOption(act, true)); if (i >= 0) res.set(i, res.get(i).withActive(true)); }
                return Collections.unmodifiableList(res);
            } catch (Throwable ignored) { return Collections.emptyList(); }
        }

        @Override public LanguageOption getActiveLanguage(Context ctx) {
            try { Object act = readCurrentEntry(resolveImeManager(ctx, resolveClassLoader(ctx))); if (act != null) return buildOption(act, true); } catch (Throwable ignored) {}
            List<LanguageOption> en = getEnabledLanguages(ctx); for (LanguageOption o : en) if (o.active) return o;
            return en.isEmpty() ? null : en.get(0);
        }

        @Override public boolean switchTo(Context ctx, LanguageOption opt) {
            if (opt == null || opt.nativeEntry == null) return false;
            ClassLoader ld = resolveClassLoader(ctx);
            try {
                Object mgr = resolveImeManager(ctx, ld), src = mgr != null ? resolveSwitchSource(ld) : null;
                Method sm = src != null ? findSwitchMethod(mgr.getClass(), RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_SWITCH_METHOD, opt.nativeEntry.getClass(), src.getClass()) : null;
                if (sm == null) return false;
                sm.invoke(mgr, opt.nativeEntry, src); syncScriptFix(opt); return true;
            } catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to invoke Gboard IME language switch", err); return false; }
        }

        @Override public boolean openNativeVoiceToolbar(Context ctx) { return invokeNativeToolbarStatic(ctx, RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD); }
        @Override public boolean exitNativeVoiceToolbar(Context ctx) { return invokeNativeToolbarStatic(ctx, RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLOSE_METHOD); }

        private static boolean invokeNativeToolbarStatic(Context ctx, String name) {
            Class<?> cls = RamblerReflect.classOrNull(RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLASS, resolveClassLoader(ctx));
            if (cls == null || isBlank(name)) return false;
            try {
                Method m = findMethod(cls, name, true); if (m != null) { m.invoke(null); return true; }
                if (ctx != null && (m = findMethod(cls, name, true, Context.class)) != null) { m.invoke(null, ctx); return true; }
            } catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to invoke native voice toolbar method " + name, err); }
            return false;
        }

        private static Object resolveImeManager(Context ctx, ClassLoader ld) {
            Class<?> cls = RamblerReflect.classOrNull(RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_CLASS, ld); String mn = RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_GET_INSTANCE_METHOD;
            if (cls == null || isBlank(mn)) return null;
            try {
                Method wc = ctx != null ? findMethod(cls, mn, true, Context.class) : null;
                if (wc != null) { Context app = ctx.getApplicationContext(); return wc.invoke(null, app != null ? app : ctx); }
                Method na = findMethod(cls, mn, true); return na != null ? na.invoke(null) : null;
            } catch (Throwable ignored) { return null; }
        }

        private static Object readCurrentEntry(Object mgr) {
            if (mgr == null || isBlank(RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_GET_CURRENT_METHOD)) return null;
            try { Method g = findMethod(mgr.getClass(), RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_GET_CURRENT_METHOD, false); return g == null ? null : g.invoke(mgr); } catch (Throwable ignored) { return null; }
        }

        private static Object resolveSwitchSource(ClassLoader ld) {
            Class<?> cls = RamblerReflect.classOrNull(RamblerDynamicConfig.VOICE_ORB_SWITCH_SOURCE_CLASS, ld); if (cls == null) return null;
            try {
                String sf = RamblerDynamicConfig.VOICE_ORB_SWITCH_SOURCE_FIELD;
                if (!isBlank(sf)) { Field f = RamblerReflect.findField(cls, sf); if (f != null && Modifier.isStatic(f.getModifiers())) { Object v = f.get(null); if (v != null) return v; } }
                Object[] ec = cls.getEnumConstants(); if (ec != null && ec.length > 0) return ec[0];
                Method vals = findMethod(cls, "values", true); Object arr = vals != null ? vals.invoke(null) : null;
                return arr != null && arr.getClass().isArray() && Array.getLength(arr) > 0 ? Array.get(arr, 0) : null;
            } catch (Throwable ignored) { return null; }
        }

        private static Method findSwitchMethod(Class<?> owner, String name, Class<?> ec, Class<?> sc) {
            if (owner == null || isBlank(name)) return null;
            for (Class<?> c = owner; c != null && c != Object.class; c = c.getSuperclass()) {
                for (Method m : c.getDeclaredMethods()) { Class<?>[] p; if (name.equals(m.getName()) && !Modifier.isStatic(m.getModifiers()) && (p = m.getParameterTypes()).length == 2 && p[0].isAssignableFrom(ec) && p[1].isAssignableFrom(sc)) { m.setAccessible(true); return m; } }
            }
            for (Method m : owner.getMethods()) { Class<?>[] p; if (name.equals(m.getName()) && !Modifier.isStatic(m.getModifiers()) && (p = m.getParameterTypes()).length == 2 && p[0].isAssignableFrom(ec) && p[1].isAssignableFrom(sc)) { m.setAccessible(true); return m; } }
            return null;
        }

        private static LanguageOption buildOption(Object entry, boolean active) {
            String tag = extractLanguageTag(entry), layout = extractLayoutId(entry), disp = extractDisplayName(entry, tag), badge = computeBadge(tag, layout, disp);
            return new LanguageOption(entry, badge, isBlank(disp) ? badge : disp, tag, layout, active);
        }
        private static String extractLanguageTag(Object entry) {
            for (String mn : TAG_METHODS) try {
                Method m = findMethod(entry.getClass(), mn, false); Object val = m != null ? m.invoke(entry) : null;
                if (val instanceof Locale l) { String t = l.toLanguageTag(); if (!isBlank(t) && !"und".equalsIgnoreCase(t)) return t.trim(); }
                else if (val != null) { String s = val.toString(); if (!isBlank(s) && !looksLikeDefaultToString(s)) return s.trim(); }
            } catch (Throwable ignored) {}
            return "";
        }
        private static String extractLayoutId(Object entry) {
            StringBuilder sb = new StringBuilder();
            try { Method g = findMethod(entry.getClass(), "g", false); Object def = g != null ? g.invoke(entry) : null; if (RamblerReflect.getField(def, "c") instanceof String s && !s.trim().isEmpty()) sb.append(s.trim()); } catch (Throwable ignored) {}
            for (String mn : LAYOUT_METHODS) try {
                Method m = findMethod(entry.getClass(), mn, false);
                if (m != null && m.getReturnType() == String.class && m.invoke(entry) instanceof String s && !s.trim().isEmpty()) { if (sb.length() == 0) sb.append(s.trim()); else if (!sb.toString().equals(s.trim())) sb.append('|').append(s.trim()); }
            } catch (Throwable ignored) {}
            return sb.toString();
        }
        private static String extractDisplayName(Object entry, String tag) {
            for (String mn : DISPLAY_METHODS) try { Method m = findMethod(entry.getClass(), mn, false, int.class); if (m != null && m.invoke(entry, 0) instanceof CharSequence cs && !cs.toString().trim().isEmpty()) return cs.toString().trim(); } catch (Throwable ignored) {}
            if (!isBlank(tag)) try { Locale l = Locale.forLanguageTag(tag.replace('_', '-')); String ld = l.getDisplayLanguage(l); if (!isBlank(ld) && !"und".equalsIgnoreCase(ld)) return ld.trim(); String fb = l.getDisplayName(); if (!isBlank(fb) && !"und".equalsIgnoreCase(fb)) return fb.trim(); } catch (Throwable ignored) {}
            return "";
        }
        private static boolean sameEntry(Object a, Object b) { if (a == null || b == null) return false; if (a == b) return true; try { return a.equals(b); } catch (Throwable ignored) { return false; } }
        private static boolean looksLikeDefaultToString(String t) {
            int at = t.indexOf('@'), tl = t.length() - at - 1; if (at <= 0 || tl < 4 || tl > 16) return false;
            for (int i = at + 1; i < t.length(); i++) { char c = t.charAt(i); if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F'))) return false; }
            return true;
        }
    }

    private static ClassLoader resolveClassLoader(Context ctx) { return (ctx != null && ctx.getClassLoader() != null) ? ctx.getClassLoader() : RamblerVoiceOrbLanguageBridge.class.getClassLoader(); }
    private static Method findMethod(Class<?> cls, String name, boolean wantStatic, Class<?>... params) {
        if (cls == null || isBlank(name)) return null;
        Method m = RamblerReflect.findMethod(cls, name, params);
        return (m != null && Modifier.isStatic(m.getModifiers()) == wantStatic) ? m : null;
    }
    private static boolean isBlank(String text) { return text == null || text.trim().isEmpty(); }
}
