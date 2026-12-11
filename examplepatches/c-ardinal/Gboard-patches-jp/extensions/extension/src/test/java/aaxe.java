/** Minimal ABI fixture for the generated proto parser lookup. */
public final class aaxe {
    public static aayo H(Class<?> type) {
        return (bytes, registry) -> {
            if (registry == null) throw new IllegalArgumentException("Missing registry");
            return new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
        };
    }

    /** Mutable copy of a repeated proto field, as GeneratedMessageLite.mutableCopy. */
    public static aaxu E(aaxu list) {
        aaxu copy = new aaxu(true);
        copy.addAll(list);
        return copy;
    }
}
