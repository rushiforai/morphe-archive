package app.aurorabackends.aurora;

import android.content.Context;

/**
 * LazyItemScope item lambda + themeTick Runnable bridge (implements Function3 only to satisfy TypeIntrinsics arity=3).
 */
public final class AccentItemCallback {
    public final Context context;

    public AccentItemCallback(Context context) {
        this.context = context;
    }
}
