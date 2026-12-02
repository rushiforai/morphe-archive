package app.aninetmod.extension;

@SuppressWarnings("unused")
public final class AniNetExtension {
    // Placeholder extension. The AniNet patches only rewrite the AppLovin Flutter bridge and
    // manifest resources, so no runtime helper is required yet. Kept so the project layout
    // matches the Morphe patches template and can grow later.
    public static boolean isMod() {
        return true;
    }
}
