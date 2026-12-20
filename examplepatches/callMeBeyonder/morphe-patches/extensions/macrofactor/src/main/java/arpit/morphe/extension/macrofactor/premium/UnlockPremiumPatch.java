package arpit.morphe.extension.macrofactor.premium;

import org.json.JSONObject;

import arpit.morphe.extension.macrofactor.shared.CustomerInfoUnlocker;
import app.morphe.extension.shared.Logger;

/**
 * Runtime hook injected by the "Unlock Premium (Root)" patch into RevenueCat's
 * {@code CustomerInfoFactory.buildCustomerInfo} overload.
 *
 * <p>Thin wrapper around {@link CustomerInfoUnlocker}, which rewrites the subscriber JSON
 * so the SDK parses an active premium entitlement while leaving genuine backend data
 * intact. The class name and method descriptor are kept stable for injected bytecode.
 *
 * <p>Context-free: MacroFactor Workouts has no activity context hook; only
 * {@code updateCustomerInfo} is called.
 */
@SuppressWarnings("unused")
public class UnlockPremiumPatch {

    /**
     * The workouts subscription product. Zero occurrences in the app's DEX/binaries means
     * the id is not validated client-side (it is a RevenueCat dashboard/server-side id).
     */
    private static final String PRODUCT_ID = "com.sbs.train.subscription.1";

    /**
     * Entitlement ids to activate. {@code subscription_workouts} is the app-specific id
     * found in the app binary; {@code subscription} is added for parity with the upstream
     * implementation.
     */
    private static final String[] ENTITLEMENT_IDS = {
            "subscription_workouts",
            "subscription"
    };

    /**
     * Injection point. Called with the raw parsed customer-info body before the SDK
     * validates or reads it.
     *
     * @param json the {@code subscriber}-containing customer info JSON, may be null
     *             (the SDK's own null check runs after this hook).
     */
    public static void updateCustomerInfo(JSONObject json) {
        if (json == null) {
            return;
        }

        try {
            CustomerInfoUnlocker.updateCustomerInfo(json, PRODUCT_ID, ENTITLEMENT_IDS);
        } catch (Exception ex) {
            // This hook runs before the SDK's own validation; never break the parse.
            Logger.printException(
                    () -> "Failed to unlock MacroFactor Workouts premium", ex);
        }
    }
}
