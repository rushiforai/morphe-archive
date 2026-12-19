package p;

public final class EncoreDefaults {
    public static Object get(int which) {
        if (which == 0) {
            throw new IllegalStateException("Encore theme was not provided. Please wrap your content with ProvideEncoreTheme.");
        }
        return EncorePalette.DARK;
    }
}
