package dev.jason.gboardpatches.extension.zhuyinbottomrow;

import android.content.SharedPreferences;
import android.os.SystemClock;
import android.util.Log;
import android.view.*;
import android.widget.LinearLayout;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeRuntime;
import dev.jason.gboardpatches.extension.zhuyinbottomrow.GboardZhuyinBottomRowWeightRuntimeSupport.*;
import java.lang.ref.WeakReference;
import java.util.*;
import static dev.jason.gboardpatches.extension.zhuyinbottomrow.GboardZhuyinBottomRowWeightSettings.*;

@SuppressWarnings("unused")
public final class GboardZhuyinBottomRowWeightRuntime {
    private static final String TAG = "GboardZhuyinBottomRow",
            SOFT_KEY_VIEW_CLASS = "com.google.android.libraries.inputmethod.widgets.SoftKeyView",
            SOFT_KEYBOARD_VIEW_CLASS = "com.google.android.libraries.inputmethod.widgets.SoftKeyboardView";
    private static final long SETTINGS_CACHE_WINDOW_MS = 250L;
    private static final String[] NORMAL_EXPECTED_SLOT_NAMES = {
            "key_pos_switch_to_symbol", "A02", "key_pos_switch_to_next_language",
            "key_pos_space", "A06", "key_pos_del", "key_pos_ime_action"
    };
    private static final Map<View, AppliedWeight> APPLIED_WEIGHTS = new WeakHashMap<>();
    private static final Object SETTINGS_LOCK = new Object();
    private static volatile SettingsSnapshot cachedSettingsSnapshot;

    private GboardZhuyinBottomRowWeightRuntime() {}

    public static void afterSoftKeyBound(Object receiver) {
        if (!(receiver instanceof View softKeyView)) return;
        try {
            SettingsSnapshot settings = settingsSnapshot(softKeyView);
            if (settings == null || !settings.enabled) { restoreOwnedWeights(softKeyView); return; }
            ClassLoader cl = receiver.getClass().getClassLoader(); if (cl == null) return;
            ReflectionHandles handles = GboardZhuyinBottomRowWeightRuntimeSupport.reflectionHandles(cl);
            Object meta = resolveKeyMetadataForInterop(handles.softKeyMetadataField.get(softKeyView));
            KeyBehavior behavior = meta == null ? null : GboardZhuyinBottomRowWeightRuntimeSupport.inspectKeyBehavior(handles, meta);
            FooterCandidate footer = resolveFooterCandidate(softKeyView, handles, behavior);
            if (footer != null && applyWeights(footer, settings)) {
                footer.footer.requestLayout(); footer.middleCluster.requestLayout(); footer.spaceCluster.requestLayout();
            }
        } catch (Throwable throwable) { Log.w(TAG, "Failed to apply Zhuyin bottom row weights", throwable); }
    }

    static SettingsSnapshot settingsSnapshotFromPreferences(SharedPreferences p, long now) {
        return p == null
                ? new SettingsSnapshot(now, DEFAULT_ENABLED, DEFAULT_WEIGHT_SWITCH_TO_SYMBOL, DEFAULT_WEIGHT_A02,
                        DEFAULT_WEIGHT_SWITCH_TO_NEXT_LANGUAGE, DEFAULT_WEIGHT_SPACE, DEFAULT_WEIGHT_A06,
                        DEFAULT_WEIGHT_A08, DEFAULT_WEIGHT_IME_ACTION)
                : new SettingsSnapshot(now, readEnabled(p), readWeightSwitchToSymbol(p), readWeightA02(p),
                        readWeightSwitchToNextLanguage(p), readWeightSpace(p), readWeightA06(p),
                        readWeightA08(p), readWeightImeAction(p));
    }

    static boolean isNormalZhuyinFooter(String[] slotNames, String commaLabel, String spaceLabel, String a06Label) {
        if (slotNames == null || !Arrays.equals(NORMAL_EXPECTED_SLOT_NAMES, slotNames)) return false;
        String comma = safeTrim(commaLabel);
        return ("，".equals(comma) || ",".equals(comma) || comma.contains("，"))
                && safeTrim(spaceLabel).contains("注音") && safeTrim(a06Label).contains("ㄦ");
    }

    private static SettingsSnapshot settingsSnapshot(View softKeyView) {
        long now = SystemClock.elapsedRealtime(); SettingsSnapshot cached = cachedSettingsSnapshot;
        if (cached != null && now - cached.loadedAtElapsedMs <= SETTINGS_CACHE_WINDOW_MS) return cached;
        synchronized (SETTINGS_LOCK) {
            cached = cachedSettingsSnapshot;
            if (cached != null && now - cached.loadedAtElapsedMs <= SETTINGS_CACHE_WINDOW_MS) return cached;
            SharedPreferences prefs = preferences(softKeyView.getContext()); ensureDefaults(prefs);
            return cachedSettingsSnapshot = settingsSnapshotFromPreferences(prefs, now);
        }
    }

    private static FooterCandidate resolveFooterCandidate(View softKeyView, ReflectionHandles handles, KeyBehavior behavior) throws Throwable {
        FooterCandidate footer = findFooterCandidate(softKeyView);
        if (footer == null) footer = findFooterCandidateInSubtree(findKeyboardRoot(softKeyView));
        if (footer == null) { restoreOwnedWeights(softKeyView); return null; }
        if (!Arrays.equals(NORMAL_EXPECTED_SLOT_NAMES, footer.slotNames)) return null;
        KeyboardBodyKind bodyKind = inspectKeyboardBody(findKeyboardRoot(softKeyView), footer.footer, handles);
        if (bodyKind == KeyboardBodyKind.LATIN) { restoreOwnedWeights(softKeyView); return null; }
        boolean isZhuyin = bodyKind == KeyboardBodyKind.ZHUYIN
                || (behavior != null && behavior.legacyKeyboardKind == LegacyKeyboardKind.ZHUYIN)
                || isNormalZhuyinFooter(footer.slotNames, bestVisibleLabel(handles, footer.slotViews[1]),
                        bestVisibleLabel(handles, footer.slotViews[3]), bestVisibleLabel(handles, footer.slotViews[4]));
        return isZhuyin ? footer : null;
    }

    private enum KeyboardBodyKind { UNKNOWN, LATIN, ZHUYIN }

    private static KeyboardBodyKind inspectKeyboardBody(View view, View footer, ReflectionHandles handles) throws Throwable {
        if (view == null || view == footer) return KeyboardBodyKind.UNKNOWN;
        if (SOFT_KEY_VIEW_CLASS.equals(view.getClass().getName()) || "SoftKeyView".equals(view.getClass().getSimpleName())) {
            Object meta = resolveKeyMetadataForInterop(handles.softKeyMetadataField.get(view));
            KeyBehavior b = meta == null ? null : GboardZhuyinBottomRowWeightRuntimeSupport.inspectKeyBehavior(handles, meta);
            if (b == null) return KeyboardBodyKind.UNKNOWN;
            if (b.legacyKeyboardKind == LegacyKeyboardKind.ZHUYIN) return KeyboardBodyKind.ZHUYIN;
            return isLatinLetter(b.primaryLabel) || isLatinLetter(b.pressText) ? KeyboardBodyKind.LATIN : KeyboardBodyKind.UNKNOWN;
        }
        KeyboardBodyKind result = KeyboardBodyKind.UNKNOWN;
        if (view instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
            KeyboardBodyKind c = inspectKeyboardBody(g.getChildAt(i), footer, handles);
            if (c == KeyboardBodyKind.ZHUYIN) return c; if (c == KeyboardBodyKind.LATIN) result = c;
        }
        return result;
    }

    private static boolean isLatinLetter(String v) { if (v == null || v.length() != 1) return false; char c = v.charAt(0); return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'); }
    private static FooterCandidate findFooterCandidate(View v) {
        for (ViewParent p = v.getParent(); p instanceof ViewGroup g; p = g.getParent()) { FooterCandidate c = tryBuildNormalFooterCandidate(g); if (c != null) return c; }
        return null;
    }
    private static ViewGroup findKeyboardRoot(View v) {
        for (ViewParent p = v == null ? null : v.getParent(); p instanceof ViewGroup g; p = g.getParent()) {
            if (SOFT_KEYBOARD_VIEW_CLASS.equals(g.getClass().getName()) || "SoftKeyboardView".equals(g.getClass().getSimpleName())) return g;
        }
        return null;
    }
    private static FooterCandidate findFooterCandidateInSubtree(View root) {
        if (!(root instanceof ViewGroup g)) return null; FooterCandidate c = tryBuildNormalFooterCandidate(g); if (c != null) return c;
        for (int i = 0; i < g.getChildCount(); i++) if ((c = findFooterCandidateInSubtree(g.getChildAt(i))) != null) return c;
        return null;
    }

    private static FooterCandidate tryBuildNormalFooterCandidate(ViewGroup footer) {
        if (footer == null || footer.getChildCount() != 5) return null;
        View sym = footer.getChildAt(0), a02 = footer.getChildAt(1), del = footer.getChildAt(3), ime = footer.getChildAt(4);
        if (!matchesSlot(sym, NORMAL_EXPECTED_SLOT_NAMES[0]) || !matchesSlot(a02, NORMAL_EXPECTED_SLOT_NAMES[1])
                || !matchesSlot(del, NORMAL_EXPECTED_SLOT_NAMES[5]) || !matchesSlot(ime, NORMAL_EXPECTED_SLOT_NAMES[6])
                || !(footer.getChildAt(2) instanceof ViewGroup mid) || mid.getChildCount() != 2
                || !matchesSlot(mid.getChildAt(0), NORMAL_EXPECTED_SLOT_NAMES[2])
                || !(mid.getChildAt(1) instanceof ViewGroup spCluster) || spCluster.getChildCount() != 2) return null;
        View lang = mid.getChildAt(0), sp = spCluster.getChildAt(0), a06 = spCluster.getChildAt(1);
        if (!matchesSlot(sp, NORMAL_EXPECTED_SLOT_NAMES[3]) || !matchesSlot(a06, NORMAL_EXPECTED_SLOT_NAMES[4])) return null;
        return new FooterCandidate(footer, mid, spCluster, new View[] {sym, a02, lang, sp, a06, del, ime},
                Arrays.copyOf(NORMAL_EXPECTED_SLOT_NAMES, NORMAL_EXPECTED_SLOT_NAMES.length));
    }

    private static boolean matchesSlot(View view, String expected) {
        if (view == null || view.getId() == View.NO_ID) return false;
        try { return expected.equals(view.getResources().getResourceEntryName(view.getId())); } catch (Throwable ignored) { return false; }
    }

    private static String bestVisibleLabel(ReflectionHandles handles, View keyView) throws Throwable {
        Object meta = resolveKeyMetadataForInterop(handles.softKeyMetadataField.get(keyView));
        if (meta == null) return "";
        String primary = safeTrim(handles.extractPrimaryLabel(meta));
        return !primary.isEmpty() ? primary : safeTrim(handles.extractSinglePayloadToken(handles.findExactAction(meta, handles.pressActionType)));
    }
    static Object resolveKeyMetadataForInterop(Object keyMetadata) { return GboardTopRowSwipeRuntime.resolveOriginalKeyMetadataForPatchInterop(keyMetadata); }

    private static boolean applyWeights(FooterCandidate f, SettingsSnapshot s) {
        WeightTarget[] weightTargets = {
                new WeightTarget(f.slotViews[0], s.switchToSymbolWeight), new WeightTarget(f.slotViews[1], s.a02Weight),
                new WeightTarget(f.middleCluster, s.switchToNextLanguageWeight + s.spaceWeight + s.a06Weight),
                new WeightTarget(f.slotViews[2], s.switchToNextLanguageWeight),
                new WeightTarget(f.spaceCluster, s.spaceWeight + s.a06Weight), new WeightTarget(f.slotViews[3], s.spaceWeight),
                new WeightTarget(f.slotViews[4], s.a06Weight), new WeightTarget(f.slotViews[5], s.a08Weight),
                new WeightTarget(f.slotViews[6], s.imeActionWeight)
        };
        LinearLayout.LayoutParams[] paramsByTarget = resolveLinearLayoutParams(weightTargets);
        if (paramsByTarget == null) {
            return false;
        }
        boolean changed = false;
        for (int i = 0; i < weightTargets.length; i++) {
            WeightTarget t = weightTargets[i]; LinearLayout.LayoutParams p = paramsByTarget[i];
            if (Float.compare(p.weight, t.weight) != 0) {
                rememberWeight(t.view, p, t.weight, f.footer); p.weight = t.weight; t.view.setLayoutParams(p); changed = true;
            }
        }
        return changed;
    }

    private static void rememberWeight(View view, LinearLayout.LayoutParams params, float applied, ViewGroup footer) {
        synchronized (APPLIED_WEIGHTS) {
            AppliedWeight prev = APPLIED_WEIGHTS.get(view);
            float baseline = prev != null && prev.stillOwns(view, params) ? prev.baseline : params.weight;
            ViewGroup keyboard = findKeyboardRoot(view);
            APPLIED_WEIGHTS.put(view, new AppliedWeight(view, params, baseline, applied, keyboard == null ? footer : keyboard));
        }
    }

    static void restoreOwnedWeights(View softKeyView) {
        ViewGroup scope = findKeyboardRoot(softKeyView);
        if (scope == null && softKeyView != null) { FooterCandidate f = findFooterCandidate(softKeyView); scope = f == null ? null : f.footer; }
        if (scope == null) return;
        synchronized (APPLIED_WEIGHTS) {
            Iterator<Map.Entry<View, AppliedWeight>> it = APPLIED_WEIGHTS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<View, AppliedWeight> entry = it.next(); AppliedWeight applied = entry.getValue();
                if (applied.scope.get() != scope) continue;
                View view = entry.getKey(); ViewGroup.LayoutParams raw = view.getLayoutParams(); it.remove();
                if (raw instanceof LinearLayout.LayoutParams params && applied.stillOwns(view, params)) { params.weight = applied.baseline; view.setLayoutParams(params); }
            }
        }
    }

    private static LinearLayout.LayoutParams[] resolveLinearLayoutParams(WeightTarget[] targets) {
        if (targets == null) return null;
        LinearLayout.LayoutParams[] out = new LinearLayout.LayoutParams[targets.length];
        for (int i = 0; i < targets.length; i++) {
            if (!(targets[i].view.getLayoutParams() instanceof LinearLayout.LayoutParams lp)) return null;
            out[i] = lp;
        }
        return out;
    }
    private static String safeTrim(String v) { return v == null ? "" : v.trim(); }

    static final class SettingsSnapshot {
        final long loadedAtElapsedMs; final boolean enabled;
        final int switchToSymbolWeight, a02Weight, switchToNextLanguageWeight, spaceWeight, a06Weight, a08Weight, imeActionWeight;
        SettingsSnapshot(long t, boolean on, int s, int a02, int lang, int sp, int a06, int a08, int ime) {
            loadedAtElapsedMs = t; enabled = on; switchToSymbolWeight = sanitizeWeight(s); a02Weight = sanitizeWeight(a02);
            switchToNextLanguageWeight = sanitizeWeight(lang); spaceWeight = sanitizeWeight(sp);
            a06Weight = sanitizeWeight(a06); a08Weight = sanitizeWeight(a08); imeActionWeight = sanitizeWeight(ime);
        }
    }
    private static final class FooterCandidate {
        final ViewGroup footer, middleCluster, spaceCluster; final View[] slotViews; final String[] slotNames;
        FooterCandidate(ViewGroup f, ViewGroup mid, ViewGroup sp, View[] v, String[] n) { footer = f; middleCluster = mid; spaceCluster = sp; slotViews = v; slotNames = n; }
    }
    private static final class WeightTarget {
        final View view; final float weight;
        WeightTarget(View view, float weight) { this.view = view; this.weight = weight; }
    }
    private static final class AppliedWeight {
        final WeakReference<LinearLayout.LayoutParams> params; final WeakReference<ViewParent> parent;
        final WeakReference<ViewGroup> scope; final float baseline, applied;
        AppliedWeight(View v, LinearLayout.LayoutParams p, float b, float a, ViewGroup s) {
            params = new WeakReference<>(p); parent = new WeakReference<>(v.getParent()); scope = new WeakReference<>(s); baseline = b; applied = a;
        }
        boolean stillOwns(View v, LinearLayout.LayoutParams cur) { return params.get() == cur && parent.get() == v.getParent() && Float.compare(cur.weight, applied) == 0; }
    }
}
