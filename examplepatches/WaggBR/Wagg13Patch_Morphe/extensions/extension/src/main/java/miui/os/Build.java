package miui.os;

import android.content.res.Resources;

/**
 * Stand-in for the MIUI framework class. Only loaded on devices without MIUI: where the real
 * class exists, the boot class loader serves it first and this copy is never used.
 */
public final class Build {
    private Build() {}

    /** The app switches to its Pad UI on this flag, so mirror the usual 600dp tablet threshold. */
    public static final boolean IS_TABLET = Resources.getSystem()
            .getConfiguration().smallestScreenWidthDp >= 600;

    /**
     * true = international behaviour: skips the China-only privacy dialog that appears when the
     * flag is false and the "xiaoai" consent preference is off.
     */
    public static final boolean IS_GLOBAL_BUILD = true;

    public static final String DEVICE = android.os.Build.DEVICE;
    public static final String TAGS = android.os.Build.TAGS;
}
