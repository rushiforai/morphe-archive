package dev.abotmaker.ramblerenhancements;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable clone-and-recase engine for Gboard's native suggestion strip. Snapshots Gboard's
 * original {@code Candidate} objects and clones recasable entries with preserved styling and
 * metadata instead of mutating Gboard objects in place.
 */
final class RamblerSwiftKeyStripRecase {

    interface CloneAdapter {
        CharSequence getText(Object candidate);

        CharSequence getLabel(Object candidate);

        int getRenderStyle(Object candidate);

        Object cloneWithRecasedText(
                Object original,
                String recasedText,
                String recasedLabel,
                int mode,
                int leftLen,
                int rightLen);
    }

    static final class RecasedResult {
        final List<Object> candidates;
        final Object bestCandidate;
        final int recasedCount;

        RecasedResult(List<Object> candidates, Object bestCandidate, int recasedCount) {
            this.candidates = candidates;
            this.bestCandidate = bestCandidate;
            this.recasedCount = recasedCount;
        }
    }

    private static volatile boolean activeMutations;

    private RamblerSwiftKeyStripRecase() {}

    static boolean hasMutations() {
        return activeMutations;
    }

    static void setHasMutations(boolean value) {
        activeMutations = value;
    }

    static void resetForTesting() {
        activeMutations = false;
    }

    /** Only default, auto-completion, and literal text candidates are eligible for re-casing. */
    static boolean isRecasableRenderStyle(int style) {
        return style == 0 || style == 1 || style == 7 || style == 8;
    }

    static RecasedResult cloneAndRecase(
            List<?> originals,
            Object originalBest,
            CloneAdapter adapter,
            int mode,
            int leftLen,
            int rightLen) {
        if (originals == null || originals.isEmpty() || adapter == null
                || mode == RamblerSwiftKeyStripCase.CASE_NONE) {
            return null;
        }
        List<Object> out = new ArrayList<>(originals.size());
        Object newBest = originalBest;
        boolean bestMatched = false;
        int recasedCount = 0;
        for (int i = 0, n = originals.size(); i < n; i++) {
            Object orig = originals.get(i);
            if (orig == null) {
                continue;
            }
            Object replacement = orig;
            if (isRecasableRenderStyle(adapter.getRenderStyle(orig))) {
                CharSequence cs = adapter.getText(orig);
                String text = cs != null ? cs.toString() : null;
                if (RamblerSwiftKeyStripCase.isRecasable(text)) {
                    String recased = RamblerSwiftKeyStripCase.applyCase(text, mode);
                    CharSequence origLabel = adapter.getLabel(orig);
                    String recasedLabel = null;
                    if (origLabel != null && origLabel.length() > 0) {
                        String labelStr = origLabel.toString();
                        if (labelStr.equalsIgnoreCase(text)
                                && RamblerSwiftKeyStripCase.isRecasable(labelStr)) {
                            recasedLabel = RamblerSwiftKeyStripCase.applyCase(labelStr, mode);
                        }
                    }
                    Object cloned = adapter.cloneWithRecasedText(
                            orig, recased, recasedLabel, mode, leftLen, rightLen);
                    if (cloned != null) {
                        replacement = cloned;
                        recasedCount++;
                    }
                }
            }
            if (!bestMatched && originalBest != null
                    && (orig == originalBest || orig.equals(originalBest))) {
                newBest = replacement;
                bestMatched = true;
            }
            out.add(replacement);
        }
        if (recasedCount == 0) {
            return null;
        }
        return new RecasedResult(Collections.unmodifiableList(out), newBest, recasedCount);
    }

    static boolean hasRecasableUppercase(List<?> originals, CloneAdapter adapter) {
        if (originals == null || adapter == null) {
            return false;
        }
        for (int i = 0, n = originals.size(); i < n; i++) {
            Object orig = originals.get(i);
            if (orig == null || !isRecasableRenderStyle(adapter.getRenderStyle(orig))) {
                continue;
            }
            CharSequence cs = adapter.getText(orig);
            String text = cs != null ? cs.toString() : null;
            if (RamblerSwiftKeyStripCase.isRecasable(text)
                    && RamblerSwiftKeyStripCase.hasUppercaseLetter(text)) {
                return true;
            }
        }
        return false;
    }
}
