package app.voidhack.extension.applemusic.lyrics;

/** The patch binds this edit to the target version's DataStore callback interface. */
public final class LargerTextDefault<T extends Enum<T>> {
    private final T option;
    private final Integer ordinal;

    public LargerTextDefault(T option) {
        // Apple Music renamed PRONUNCIATION to TRANSLITERATION but still accepts both from the store.
        this.option = "PRONUNCIATION".equals(option.name())
                ? Enum.valueOf(option.getDeclaringClass(), "TRANSLITERATION")
                : option;
        this.ordinal = this.option.ordinal();
    }
}
