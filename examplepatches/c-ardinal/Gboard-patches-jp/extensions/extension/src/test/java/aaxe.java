/** Minimal ABI fixture for the generated proto parser lookup. */
public final class aaxe {
    public static aayo H(Class<?> type) {
        return (bytes, registry) -> {
            if (registry == null) throw new IllegalArgumentException("Missing registry");
            return new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
        };
    }
}
