package dev.jason.gboardpatches.extension.japaneseconversion;

import android.content.Context;

import java.util.List;

/**
 * Scores conversion candidates for a reading after the given left context; higher is better.
 * Called on a background thread. Returns null when scoring is unavailable.
 */
interface CandidateScorer {
    float[] score(Context context, String leftContext, String reading, List<String> candidates)
            throws Exception;
}
