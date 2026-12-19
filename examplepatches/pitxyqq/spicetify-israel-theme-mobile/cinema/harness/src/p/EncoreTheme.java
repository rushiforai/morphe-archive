package p;

public enum EncoreTheme {
    AdvertisingDark, BaseDark, XirpDark;

    public EncorePalette palette() {
        switch (this) {
            case AdvertisingDark:
                return EncorePalette.advertising();
            case XirpDark:
                return EncorePalette.make();
            default:
                return EncorePalette.DARK;
        }
    }
}
