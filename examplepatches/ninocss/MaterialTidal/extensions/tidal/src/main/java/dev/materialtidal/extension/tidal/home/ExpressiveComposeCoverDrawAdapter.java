package dev.materialtidal.extension.tidal.home;

/**
 * Pure Android-SDK stub for a Jetpack Compose {@code Function1<ContentDrawScope, Unit>}
 * attached via {@code DrawModifierKt.drawWithContent}.
 *
 * <p>At patch time, {@code ExpressiveHomePatch} wires Tidal's exact obfuscated {@code Function1}
 * interface and populates {@link #invoke(Object)} to read live playback state and clip/spin
 * the cover artwork canvas via {@code ExpressiveCoverShapeViews}.
 */
@SuppressWarnings("unused")
public final class ExpressiveComposeCoverDrawAdapter {

    public final Object imageKey;
    public final Object imageLoader;
    public final int shapeSeed;

    public ExpressiveComposeCoverDrawAdapter(Object imageKey, Object imageLoader) {
        this.imageKey = imageKey;
        this.imageLoader = imageLoader;
        this.shapeSeed = ExpressiveHomeBridge.computeComposeCoverSeed(imageKey, imageLoader);
    }

    public Object invoke(Object contentDrawScope) {
        return null;
    }
}
