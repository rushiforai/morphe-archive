package arpit.morphe.extension.macrofactor.diet;

import org.json.JSONObject;

import arpit.morphe.extension.macrofactor.shared.CustomerInfoUnlocker;
import app.morphe.extension.shared.Logger;

/**
 * Runtime hook injected by the MacroFactor ({@code com.sbs.diet}) "Unlock Premium (Root)"
 * patch into RevenueCat's {@code CustomerInfoFactory.buildCustomerInfo} overload.
 *
 * <p>Thin wrapper around {@link CustomerInfoUnlocker}, which rewrites the subscriber JSON
 * so the SDK parses an active premium entitlement while leaving genuine backend data
 * intact. The existing {@code subscriptions}/{@code entitlements} maps are mutated rather
 * than replaced, so any products the backend really returns are preserved. The class name
 * and method descriptor are kept stable for injected bytecode.
 *
 * <p>Context-free: MacroFactor diet has no activity context hook; only
 * {@code updateCustomerInfo} is called.
 */
@SuppressWarnings("unused")
public class UnlockPremiumPatch {

    /**
     * MacroFactor's yearly subscription product id. It is a RevenueCat dashboard id, so it
     * does not appear in the app's binaries; the value is the one the upstream MacroFactor
     * patch has been shipping against.
     */
    private static final String PRODUCT_ID = "com.sbs.diet.1y0599.2w0";

    /**
     * Entitlement ids to activate. {@code subscription} is the id the app gates on;
     * {@code subscription_workouts} is also present in this binary (shared MacroFactor
     * core code) and is included so either lookup resolves.
     */
    private static final String[] ENTITLEMENT_IDS = {
            "subscription",
            "subscription_workouts"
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
                    () -> "Failed to unlock MacroFactor premium", ex);
        }
    }
}
