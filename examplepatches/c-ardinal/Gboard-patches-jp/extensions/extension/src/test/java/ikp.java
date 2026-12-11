/** Minimal ABI fixture for the Japanese IME renderer: a() = current composing text. */
public final class ikp {
    public String composing = "";

    public String a() {
        return composing;
    }
}
