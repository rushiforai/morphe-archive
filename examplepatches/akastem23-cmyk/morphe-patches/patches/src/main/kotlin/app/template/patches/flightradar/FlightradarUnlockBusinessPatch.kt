package app.template.patches.flightradar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.FLIGHTRADAR_COMPATIBILITY
import app.template.patches.shared.clearBody
import app.template.patches.shared.ensureRegisters

// ════════════════════════════════════════════════════════════════════════════════
// Strategy
// ════════════════════════════════════════════════════════════════════════════════
// Flightradar24 enforces subscription state through three independent layers:
//
//   Layer 1 — User tier checks (UserContainerImpl, l3j in 11.16.1): boolean methods
//             like isGold(), isBusiness(), isSilver(), isBasic() that gate in-memory
//             state shown in the UI.
//
//   Layer 2 — Subscription tier mapper (m3j.b in 11.16.1): derives the tier string
//             ("Business") from UserData. Called on every login/refresh. The enum
//             mapper (m3j.a) delegates to it, so patching the string mapper also
//             fixes the SubscriptionLevel enum.
//
//   Layer 3 — UserFeatures (u3j in 11.16.1): R8-obfuscated data class holding the
//             feature flags. Field names and getters are gone; the full constructor
//             is patched to overwrite every premium flag and numeric limit.
//
// Additionally:
//   • FR24Application.onCreate() receives an init() call so the extension helper
//     can install its signature-spoof hook before the app registers anything.
//   • ClickhandlerExtendedFlightInfo getters for EMS/squawk/airspace/vspeed are
//     redirected through FlightradarHelper.getAvailability() which grants access
//     even when the server marks individual fields unavailable.
//
// Removed in 11.16.1:
//   • UserFeatures getters and their per-feature fingerprints — the class is now
//     obfuscated and the getters were inlined, so the constructor patch replaces
//     the whole Layer 3 block.
//   • UserData.getUserData() / UserSessionData session mocking — those model
//     classes no longer exist.
//   • User.isAdvertsEnabled() and User.hasAlerts() fingerprints — both states are
//     fields of UserFeatures and are covered by the constructor patch.
// ════════════════════════════════════════════════════════════════════════════════

private const val HELPER = "Lapp/template/extension/extension/FlightradarHelper;"

// UserFeatures constructor parameter order (11.16.1), matching the property order
// of the generated toString(). Booleans become const/4, ints become const/16.
private val PREMIUM_FEATURE_VALUES = listOf(
    true,   // isMapInfoAircraftFull
    4,      // mapLabelsRows
    100,    // mapFiltersMax
    true,   // isFiltersCategoriesEnabled
    false,  // isAdvertsEnabled
    true,   // isMapLayerWeatherVolcanoEnabled
    true,   // isMapLayerNavdataEnabled
    60,     // historyFlightKml
    60,     // userAlertsMax
    100,    // userBookmarksMax
    true,   // isMapLayerWeatherEnabled
    true,   // isMapLayerWeatherSatelliteEnabled
    true,   // isMapLayerWeatherRadarEnabled
    true,   // isMapLayerWeatherAirmetEnabled
    true,   // isMapLayerWeatherHighLevelEnabled
    true,   // isMapLayerWeatherWindEnabled
    true,   // isMapLayerWeatherLightningEnabled
    true,   // isMapLayerAtcEnabled
    true,   // isMapLayerTracksOceanicEnabled
    true,   // isMapLayerWeatherInCloudTurbulenceEnabled
    true,   // isMapLayerWeatherClearAirTurbulenceEnabled
    true,   // isMapLayerWeatherIcingEnabled
    true,   // isMapLayerWeatherNorthAmericanRadarEnabled
    true,   // isMapLayerWeatherAustralianRadarEnabled
    1095,   // historyPlaybackDays
    true,   // isFull3dEnabled
    true,   // isAirportPanelRunwayDetailsEnabled
    true,   // isAirportPanelMovementsPerDayEnabled
    true,   // isAirportPanelRunwayUsageEnabled
    true,   // isAirportPanelLatestEventsEnabled
    1095,   // airportFlightHistory
)

@Suppress("unused")
val flightradarUnlockBusinessPatch = bytecodePatch(
    name = "Unlock Business Premium",
    description = "Unlocks Business-tier features in Flightradar24: ad-free experience, " +
        "weather layers, ATC routes, 3D view, flight history playback, and unlimited saved locations.",
    default = true,
) {
    compatibleWith(FLIGHTRADAR_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {

        // ── Layer 1: User tier checks ─────────────────────────────────────────
        // Business and Gold → true; Silver and Basic → false (Gold wins).
        listOf(
            UserIsBusinessFingerprint to true,
            UserIsGoldFingerprint to true,
            UserIsSilverFingerprint to false,
            UserIsBasicFingerprint to false,
        ).forEach { (fingerprint, value) ->
            fingerprint.method.apply {
                clearBody()
                addInstructions(0, "const/4 v0, 0x${if (value) 1 else 0}\nreturn v0")
            }
        }

        // ── Layer 2: Subscription tier mapper ─────────────────────────────────
        // Force the tier string to "Business". The enum mapper delegates here.
        EcfGetSubscriptionTierFingerprint.method.apply {
            clearBody()
            addInstructions(0, "const-string v0, \"Business\"\nreturn-object v0")
        }

        // ── Layer 3: UserFeatures constructor ─────────────────────────────────
        // R8 renamed the class and its fields, so patch the full constructor:
        // every parameter is overwritten with its premium value before the
        // original constructor copies it into the final fields. This covers both
        // app-start defaults and server-response deserialization.
        val featuresClass = mutableClassDefByOrNull(UserFeaturesToStringFingerprint.method.definingClass)
            ?: throw PatchException("Flightradar24: UserFeatures class not found.")

        val featuresConstructor = featuresClass.methods
            .filter { it.name == "<init>" }
            .maxByOrNull { it.parameterTypes.size }
            ?: throw PatchException("Flightradar24: UserFeatures constructor not found.")

        if (featuresConstructor.parameterTypes.size != PREMIUM_FEATURE_VALUES.size) {
            throw PatchException(
                "Flightradar24: UserFeatures constructor has ${featuresConstructor.parameterTypes.size} " +
                    "parameters, expected ${PREMIUM_FEATURE_VALUES.size}.",
            )
        }

        val premiumInstructions = featuresConstructor.parameterTypes
            .mapIndexed { index, type ->
                val register = "p${index + 1}"
                val typeName = type.toString()
                when (val value = PREMIUM_FEATURE_VALUES[index]) {
                    is Boolean -> {
                        if (typeName != "Z") {
                            throw PatchException("Flightradar24: UserFeatures parameter $index is $typeName, expected Z.")
                        }
                        "const/4 $register, 0x${if (value) 1 else 0}"
                    }
                    is Int -> {
                        if (typeName != "I") {
                            throw PatchException("Flightradar24: UserFeatures parameter $index is $typeName, expected I.")
                        }
                        "const/16 $register, 0x${value.toString(16)}"
                    }
                    else -> throw PatchException("Flightradar24: Unsupported UserFeatures parameter $index.")
                }
            }
            .joinToString("\n")

        featuresConstructor.addInstructions(0, premiumInstructions)

        // ── Bootstrap: signature spoof init ──────────────────────────────────
        // Inject before any app code in FR24Application.onCreate() so the helper
        // can install its PackageManager intercept ahead of billing / signature checks.
        FR24ApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static {}, ${HELPER}->init()V",
        )

        // ── ClickhandlerExtendedFlightInfo getters ────────────────────────────
        // EMS data — clean up / grant access via extension
        ClickhandlerEmsFingerprint.method.apply {
            clearBody()
            addInstructions(
                0,
                """
                iget-object v0, p0, Lcom/flightradar24free/models/clickhandler/ClickhandlerExtendedFlightInfo;->ems:Lcom/flightradar24free/models/entity/EmsData;
                invoke-static {v0}, ${HELPER}->cleanupEmsData(Ljava/lang/Object;)V
                return-object v0
                """.trimIndent(),
            )
        }

        // Squawk availability — return true when squawk string is non-null/non-empty
        ClickhandlerSquawkFingerprint.method.apply {
            ensureRegisters(3)
            clearBody()
            addInstructions(
                0,
                """
                iget-object v0, p0, Lcom/flightradar24free/models/clickhandler/ClickhandlerExtendedFlightInfo;->squawkAvailability:Ljava/lang/Boolean;
                iget-object v1, p0, Lcom/flightradar24free/models/clickhandler/ClickhandlerExtendedFlightInfo;->squawk:Ljava/lang/String;
                invoke-static {v0, v1}, ${HELPER}->getAvailability(Ljava/lang/Boolean;Ljava/lang/Object;)Ljava/lang/Boolean;
                move-result-object v0
                return-object v0
                """.trimIndent(),
            )
        }

        // Vspeed availability
        ClickhandlerVspeedFingerprint.method.apply {
            ensureRegisters(3)
            clearBody()
            addInstructions(
                0,
                """
                iget-object v0, p0, Lcom/flightradar24free/models/clickhandler/ClickhandlerExtendedFlightInfo;->vspeedAvailability:Ljava/lang/Boolean;
                iget-object v1, p0, Lcom/flightradar24free/models/clickhandler/ClickhandlerExtendedFlightInfo;->vspeed:Ljava/lang/Integer;
                invoke-static {v0, v1}, ${HELPER}->getAvailability(Ljava/lang/Boolean;Ljava/lang/Object;)Ljava/lang/Boolean;
                move-result-object v0
                return-object v0
                """.trimIndent(),
            )
        }

        // Airspace availability
        ClickhandlerAirspaceFingerprint.method.apply {
            ensureRegisters(3)
            clearBody()
            addInstructions(
                0,
                """
                iget-object v0, p0, Lcom/flightradar24free/models/clickhandler/ClickhandlerExtendedFlightInfo;->airspaceAvailability:Ljava/lang/Boolean;
                iget-object v1, p0, Lcom/flightradar24free/models/clickhandler/ClickhandlerExtendedFlightInfo;->airspace:Ljava/lang/String;
                invoke-static {v0, v1}, ${HELPER}->getAvailability(Ljava/lang/Boolean;Ljava/lang/Object;)Ljava/lang/Boolean;
                move-result-object v0
                return-object v0
                """.trimIndent(),
            )
        }
    }
}
