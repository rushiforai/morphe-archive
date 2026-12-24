package semicoloncolonel.mobilestream.extension.walmart;

import android.util.Log;
import android.view.View;

/** Closes Walmart bottom sheets that a patch hides. */
@SuppressWarnings("unused")
public final class WalmartSheets {
    private static final String TAG = "MSP-Walmart";

    private WalmartSheets() {
    }

    /**
     * Injection point: the start of a bottom sheet fragment's onViewCreated.
     * The sheet's content is hidden at once, and the sheet is dismissed on the
     * next frame, once the fragment has finished being shown.
     */
    public static void close(Object fragment, View view) {
        try {
            if (view != null) view.setVisibility(View.INVISIBLE);
            final java.lang.reflect.Method dismiss =
                    fragment.getClass().getMethod("dismissAllowingStateLoss");
            Runnable run = () -> {
                try {
                    dismiss.invoke(fragment);
                } catch (Throwable t) {
                    Log.w(TAG, "could not close a sheet: " + t);
                }
            };
            if (view != null) view.post(run);
            else run.run();
        } catch (Throwable t) {
            Log.w(TAG, "could not close a sheet: " + t);
        }
    }
}
