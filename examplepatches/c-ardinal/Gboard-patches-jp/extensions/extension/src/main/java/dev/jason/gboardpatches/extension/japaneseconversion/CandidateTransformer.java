package dev.jason.gboardpatches.extension.japaneseconversion;

import java.util.List;

/**
 * One step of the Japanese candidate row pipeline. Returns the list to render: {@code candidates}
 * itself when it has nothing to change. Must not throw; the pipeline also guards each step.
 */
interface CandidateTransformer {
    List<Object> transform(CandidateRender render, List<Object> candidates);
}
