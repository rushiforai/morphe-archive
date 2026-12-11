package dev.jason.gboardpatches.extension.japaneseconversion;

import java.util.List;

/** One call of JapanesePrimeKeyboard.c(List, ozm, boolean): what the row was asked to render. */
final class CandidateRender {
    final Object ime;
    final Object keyboard;
    final List<?> original;
    final Object selected;
    final boolean flag;

    CandidateRender(Object ime, Object keyboard, List<?> original, Object selected, boolean flag) {
        this.ime = ime;
        this.keyboard = keyboard;
        this.original = original;
        this.selected = selected;
        this.flag = flag;
    }
}
