package app.hagiahaya.extension.jakdojade;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.Nullable;

import app.hagiahaya.extension.shared.Logger;

/**
 * Injection points of the patch that makes Jakdojade get the location from Google Play services,
 * when it is installed and turned on, instead of from GmsCore.
 * <p>
 * The GmsCore support patch does not rename the strings of this class, which name Google Play
 * services itself.
 */
@SuppressWarnings("unused")
public final class GoogleLocationPatch {

    private static final String GOOGLE_PLAY_SERVICES_PACKAGE_NAME = "com.google.android.gms";

    /**
     * Action of the location service of Google Play services, through which the app gets the location,
     * checks the location settings and sets geofences.
     */
    private static final String GOOGLE_LOCATION_ACTION =
            "com.google.android.location.internal.GoogleLocationManagerService.START";

    /**
     * The same action as the GmsCore support patch renames it in the app, for GmsCore.
     */
    private static final String GMS_CORE_LOCATION_ACTION =
            "app.revanced.android.location.internal.GoogleLocationManagerService.START";

    private GoogleLocationPatch() {
    }

    /**
     * Injection point. Called before the Google Play services library of the app builds the intent to
     * bind a service of GmsCore.
     *
     * @return An intent for the location service of Google Play services, if the action is the one of the
     * location service and Google Play services can be bound, or null to bind GmsCore.
     */
    @Nullable
    public static Intent getLocationServiceIntent(Context context, @Nullable String action) {
        try {
            if (!GMS_CORE_LOCATION_ACTION.equals(action)) return null;

            if (!canBindGooglePlayServices(context)) {
                Logger.printInfo(() -> "Google Play services is not available, the location comes from GmsCore");
                return null;
            }
            return createGoogleLocationIntent();
        } catch (Exception ex) {
            Logger.printException(() -> "getLocationServiceIntent failure", ex);
            return null;
        }
    }

    /**
     * @return Whether the app gets the location from Google Play services, so GmsCore does not need
     * access to the location.
     */
    static boolean usesGooglePlayServices(Context context) {
        return isPatchIncluded() && canBindGooglePlayServices(context);
    }

    /**
     * @return Whether Google Play services is installed and turned on, so its location service resolves.
     */
    private static boolean canBindGooglePlayServices(Context context) {
        return context.getPackageManager().resolveService(createGoogleLocationIntent(), 0) != null;
    }

    private static Intent createGoogleLocationIntent() {
        return new Intent(GOOGLE_LOCATION_ACTION).setPackage(GOOGLE_PLAY_SERVICES_PACKAGE_NAME);
    }

    /**
     * The patch makes this return true. Without the patch, the GmsCore support patch keeps checking
     * that GmsCore can access the location.
     */
    private static boolean isPatchIncluded() {
        return false;
    }
}
