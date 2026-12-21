package app.southstar21.extension.youtubemusic.litho;

import app.southstar21.extension.youtubemusic.home.HomeShelvesPatch;
import app.southstar21.extension.youtubemusic.player.PlayerTweaksPatch;

/**
 * The one hook on the Litho components YouTube Music builds from its server data. Each patch
 * that hides components answers for itself (and returns false when it isn't included).
 */
@SuppressWarnings("unused")
public final class ComponentFilter {
    private ComponentFilter() {
    }

    /**
     * Called by the patch for each component built, from Litho's threads, with its conversion
     * context and its component context. True asks for its data ({@link #hide}).
     */
    public static boolean mayHide(Object context, Object componentContext) {
        boolean home = HomeShelvesPatch.mayHide(context, componentContext);
        return PlayerTweaksPatch.mayHide(context) || home;
    }

    /** Called by the patch with a component {@link #mayHide} asked for. True swaps it for an empty one. */
    public static boolean hide(Object context, byte[] data) {
        boolean home = HomeShelvesPatch.hide(context, data);
        return PlayerTweaksPatch.hide(context, data) || home;
    }
}
