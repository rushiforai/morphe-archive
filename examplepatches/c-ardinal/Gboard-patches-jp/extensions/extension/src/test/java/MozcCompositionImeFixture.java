/** SimpleJapaneseIme shape used by GboardMozcComposition: b = executor, d = renderer, h = callback. */
public final class MozcCompositionImeFixture {
    public final imz b = new imz();
    public final ikp d = new ikp();
    public final Object h = new Object();

    public MozcCompositionImeFixture(String composing) {
        d.composing = composing;
    }
}
