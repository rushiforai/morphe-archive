package dev.jason.gboardpatches.extension.japaneseconversion;

import java.util.List;

/** Sees the candidate list the row is about to render, after every transformer ran. */
interface CandidateObserver {
    void onCandidates(CandidateRender render, List<Object> candidates);
}
