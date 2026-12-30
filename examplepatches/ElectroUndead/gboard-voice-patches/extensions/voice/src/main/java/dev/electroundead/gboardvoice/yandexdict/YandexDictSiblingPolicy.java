package dev.electroundead.gboardvoice.yandexdict;

import java.lang.reflect.Method;

/**
 * Pure visibility decision policy for direct children of Gboard's ManagedFrameLayout header host.
 *
 * CRITICAL INVARIANT: Gboard's ManagedFrameLayout coordinates AccessPointsBar (toolbar shortcuts)
 * and ProactiveSuggestionsHolderView via {@code app:suppressedSiblingId="@id/softkey_holder_fixed_candidates"}.
 * Whenever {@code softkey_holder_fixed_candidates} is changed from {@code GONE} to {@code INVISIBLE}
 * or {@code VISIBLE}, ManagedFrameLayout suppresses AccessPointsBar and all toolbar shortcuts vanish.
 *
 * Therefore YDIC NEVER mutates {@code setVisibility()} on any direct child of ManagedFrameLayout:
 * - While the YDIC strip is visible, all siblings are dimmed with {@code alpha = 0f} only (the
 *   clickable YDIC strip on top absorbs touches).
 * - While the YDIC strip is hidden, non-candidate siblings always get their alpha restored to 1f,
 *   and stock-candidate hiding ({@code keepStockHidden}) only sets {@code alpha = 0f} on the
 *   candidate holder (plus hiding leaf {@code .for-candidate-key} SoftKeyViews inside it).
 */
final class YandexDictSiblingPolicy {
    enum Action {
        DIM_NON_CANDIDATE,
        DIM_CANDIDATE_ONLY,
        RESTORE_NON_CANDIDATE,
        RESTORE_CANDIDATE
    }

    private YandexDictSiblingPolicy() {}

    static Action resolve(boolean stripVisible, boolean keepStockHidden, boolean isStrictCandidate) {
        if (stripVisible) {
            return isStrictCandidate ? Action.DIM_CANDIDATE_ONLY : Action.DIM_NON_CANDIDATE;
        }
        if (keepStockHidden && isStrictCandidate) {
            return Action.DIM_CANDIDATE_ONLY;
        }
        return isStrictCandidate ? Action.RESTORE_CANDIDATE : Action.RESTORE_NON_CANDIDATE;
    }

    static boolean shouldMutateDirectSiblingVisibility(Action action) {
        // NEVER mutate visibility on ManagedFrameLayout direct children in candidate dimming/restoring.
        return false;
    }

    /**
     * When the user taps the dismiss button (x) on the YDIC strip:
     * - If "Hide stock Gboard suggestions" is ON, keep Google's stock candidate strip hidden
     *   (and reveal Gboard's toolbar shortcuts instead of flashing Google words back).
     * - If "Hide stock Gboard suggestions" is OFF, allow stock suggestions to remain visible.
     */
    static boolean shouldKeepStockHiddenOnDismiss(boolean hideStockEnabled) {
        return hideStockEnabled;
    }

    /**
     * When the YDIC strip is hidden while stock candidates must stay hidden (after tapping x
     * or when YDIC has no suggestions for a Cyrillic token), ask Gboard's AccessPointsManager
     * to natively show the toolbar shortcuts instead of leaving a blank bar or flashing Google words.
     */
    static boolean shouldRevealToolbar(boolean stripVisible, boolean keepStockHidden) {
        return !stripVisible && keepStockHidden;
    }

    private static volatile Method cachedAccessPointsShowMethod;
    private static volatile Object cachedAccessPointsPreemptivePriority;
    private static volatile Class<?> cachedAccessPointsClass;

    /**
     * Version-agnostic reflective invocation of Gboard's
     * {@code AccessPointsManager.showAccessPointsBar(boolean, boolean, ShowPriority, boolean)}
     * with {@code ShowPriority.PREEMPTIVE} so KeyboardViewController natively hides the stock
     * candidates strip and opens the clickable toolbar shortcuts.
     */
    static boolean invokeNativeAccessPointsShowBar(Object manager) {
        if (manager == null) return false;
        try {
            Class<?> cls = manager.getClass();
            Method method = cachedAccessPointsShowMethod;
            Object priority = cachedAccessPointsPreemptivePriority;
            if (method == null || priority == null || cachedAccessPointsClass != cls) {
                method = null;
                priority = null;
                for (Method m : cls.getDeclaredMethods()) {
                    if (m.getReturnType() != void.class) continue;
                    Class<?>[] params = m.getParameterTypes();
                    if (params.length == 4
                            && params[0] == boolean.class
                            && params[1] == boolean.class
                            && params[2].isEnum()
                            && params[3] == boolean.class) {
                        Object[] constants = params[2].getEnumConstants();
                        if (constants == null) continue;
                        Object foundPreemptive = null;
                        for (Object c : constants) {
                            if ("PREEMPTIVE".equals(((Enum<?>) c).name())) {
                                foundPreemptive = c;
                                break;
                            }
                        }
                        if (foundPreemptive != null) {
                            m.setAccessible(true);
                            method = m;
                            priority = foundPreemptive;
                            break;
                        }
                    }
                }
                cachedAccessPointsShowMethod = method;
                cachedAccessPointsPreemptivePriority = priority;
                cachedAccessPointsClass = cls;
            }
            if (method == null || priority == null) return false;
            method.invoke(manager, Boolean.FALSE, Boolean.FALSE, priority, Boolean.FALSE);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isStrictStockCandidate(
            String simpleClassName,
            String tag,
            String idEntryName,
            boolean containsAccessPoints) {
        if (containsAccessPoints) {
            return false;
        }
        if (simpleClassName != null && simpleClassName.contains("AccessPoints")) {
            return false;
        }
        if (tag != null && (tag.contains(".access-point") || tag.contains(".for-access-point"))) {
            return false;
        }
        if (simpleClassName != null && simpleClassName.contains("Candidates")) {
            return true;
        }
        if (tag != null && tag.contains(".for-candidate-key")) {
            return true;
        }
        return "softkey_holder_fixed_candidates".equals(idEntryName);
    }

    /**
     * Returns true for inline space characters that continue a sentence on the same line
     * (excludes newlines/tabs so pressing Enter cleanly restores the Gboard toolbar).
     */
    static boolean isInlineSpace(char c) {
        return c == ' ' || c == '\u00A0';
    }

    /**
     * Returns true only when the active text before cursor is a Cyrillic word (1+ letters)
     * or trailing inline space immediately following a Cyrillic word. Latin / empty / numeric /
     * newline input returns false so stock Gboard suggestions or toolbar remain visible.
     */
    static boolean isCyrillicInputContext(String textBeforeCursor) {
        if (textBeforeCursor == null || textBeforeCursor.isEmpty()) {
            return false;
        }
        if (hasTrailingCyrillicLetter(textBeforeCursor)) {
            return true;
        }
        if (isInlineSpace(textBeforeCursor.charAt(textBeforeCursor.length() - 1))) {
            int end = textBeforeCursor.length() - 1;
            while (end > 0 && isInlineSpace(textBeforeCursor.charAt(end - 1))) {
                end--;
            }
            if (end > 0) {
                return hasTrailingCyrillicLetter(textBeforeCursor.substring(0, end));
            }
        }
        return false;
    }

    private static boolean hasTrailingCyrillicLetter(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        char last = text.charAt(text.length() - 1);
        return (last >= '\u0430' && last <= '\u044f')
                || (last >= '\u0410' && last <= '\u042f')
                || last == '\u0451' || last == '\u0401';
    }
}
