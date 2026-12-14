package app.template.patches.scores365.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_365SCORES
import app.template.patches.shared.addInstructionsChecked

private const val ENTITLEMENT_STATE = "Lcom/scores365/billingClient/entitlement/EntitlementState;"

// Every reader outside the class goes through these (no direct field reads); isPremium() is
// adsFree || tipster || plus on the fields.
private val FEATURE_GETTERS = setOf(
    "isPremium",
    "getAdsFree",
    "getTipster",
    "getPlus",
    "getDelayedNotifications",
    "getNotificationSounds",
)

// The purchase gateway's entries are mapped into one EntitlementState(adsFree, tipster, plus,
// delayedNotifications, notificationSounds, rawFeatures, activePurchases, updatedAt, gracePeriod).
// Most instances come from its constructor (EMPTY, copy(), the gateway mapper), but the startup
// cache (SharedPreferences "365scores_entitlement" / "entitlement_cache_v1") is read with
// Gson.fromJson, which allocates the object without calling any constructor and restores the
// stored flags. So the feature getters are forced as well; the constructor change keeps the
// fields, equals() and the persisted cache consistent with them.
@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Unlocks premium features."
) {
    compatibleWith(COMPATIBILITY_365SCORES)

    execute {
        EntitlementStateConstructorFingerprint.method.addInstructionsChecked(
            0,
            """
                const/16 p1, 0x1
                const/16 p2, 0x1
                const/16 p3, 0x1
                const/16 p4, 0x1
                const/16 p5, 0x1
            """,
        )

        val getters = mutableClassDefBy(ENTITLEMENT_STATE).methods.filter {
            it.name in FEATURE_GETTERS && it.returnType == "Z" && it.parameters.isEmpty() &&
                it.implementation != null
        }
        val missing = FEATURE_GETTERS - getters.map { it.name }.toSet()
        if (missing.isNotEmpty()) throw PatchException("$ENTITLEMENT_STATE is missing $missing")
        getters.forEach { it.returnEarly(true) }

        // 15.0.4's Remove ads screen checks getAdsFree() before the grace date and selects
        // APPROVEMENT_SCREEN; the async callback does the same. With every getter forced true, the
        // ad-free confirmation shows without the old iabc_fnrts key rename.
    }
}
