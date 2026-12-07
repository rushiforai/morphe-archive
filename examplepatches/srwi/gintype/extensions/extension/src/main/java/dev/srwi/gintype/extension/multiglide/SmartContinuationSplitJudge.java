package dev.srwi.gintype.extension.multiglide;

import dev.srwi.gintype.extension.multiglide.MultiGlideInputToken.WordCandidate;
import java.util.List;

/**
 * Evaluates whether a fast consecutive MultiGlide stroke inside {@code autoSpaceDelayMs}
 * represents a separate word rather than a continuation of the active composing word.
 */
final class SmartContinuationSplitJudge {

    static final float MIN_PREV_WORD_SCORE = 0.20f;
    static final float MIN_NEW_WORD_SCORE = 0.15f;
    static final float SPLIT_RATIO = 1.35f;
    static final float SPLIT_MARGIN = 0.08f;

    private SmartContinuationSplitJudge() {}

    static boolean shouldSplit(
            String prevWord,
            float prevWordScore,
            List<WordCandidate> combinedCandidates,
            List<WordCandidate> splitCandidates
    ) {
        if (prevWord == null || prevWord.isEmpty() || prevWordScore < MIN_PREV_WORD_SCORE) {
            return false;
        }
        if (splitCandidates == null || splitCandidates.isEmpty()) {
            return false;
        }
        WordCandidate splitTop = splitCandidates.get(0);
        if (splitTop == null
                || splitTop.word == null
                || splitTop.word.isEmpty()
                || splitTop.totalScore < MIN_NEW_WORD_SCORE) {
            return false;
        }
        WordCandidate combinedTop = (combinedCandidates != null && !combinedCandidates.isEmpty())
                ? combinedCandidates.get(0)
                : null;
        if (combinedTop == null || combinedTop.word == null || combinedTop.word.isEmpty()) {
            return true;
        }
        float splitConfidence = Math.min(prevWordScore, splitTop.totalScore);
        return splitConfidence >= combinedTop.totalScore * SPLIT_RATIO + SPLIT_MARGIN;
    }
}
