package app.morphe.extension.mapsautomotive.patches;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

/** The pages outside Maps that Maps opens without a check: Android's settings (this app, location) and the app store. */
@SuppressWarnings("unused")
public final class SystemPages {
    private static final String TAG = "MorpheApiCompat";

    private SystemPages() {
    }

    /**
     * In place of Maps' startActivity for such a page; whether it opened. Maps expects every car to have them: the Sealion 7
     * (DiLink 5) has no settings page for an app, and Maps ended there with ActivityNotFoundException. Now Maps stays open
     * and says so.
     */
    public static boolean open(Context context, Intent page) {
        try {
            context.startActivity(page);
            return true;
        } catch (ActivityNotFoundException | SecurityException error) {
            ReportLog.w(TAG, "page not opened: " + page.getAction(), error);
            Toast.makeText(context, UiDensityPatch.language(context).choose("This car can't open that page.", "รถคันนี้เปิดหน้านี้ไม่ได้",
                    "Este coche no puede abrir esa página."), Toast.LENGTH_LONG).show();
            return false;
        }
    }
}
