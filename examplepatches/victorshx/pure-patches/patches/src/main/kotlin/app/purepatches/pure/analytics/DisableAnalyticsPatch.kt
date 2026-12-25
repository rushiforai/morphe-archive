package app.purepatches.pure.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.purepatches.pure.settings.patchesSettingsPatch
import app.purepatches.pure.shared.Constants.COMPATIBILITY_PURE
import app.purepatches.pure.shared.PREFS_CLASS
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private val manifestFlags = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false"
)

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Stops usage tracking, advertising attribution and crash reports. " +
        "Links that open the app through an advertising campaign no longer work.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PURE)

    dependsOn(patchesSettingsPatch)

    execute {
        TrackerListFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, $PREFS_CLASS->analytics()Z
                move-result t0
                if-eqz t0, :vs_off
                invoke-static { }, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object v0
                return-object v0
                :vs_off
            """
        )

        AmplitudeEventFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, $PREFS_CLASS->analytics()Z
                move-result t0
                if-eqz t0, :vs_off
                return-void
                :vs_off
            """
        )

        EventStoreFingerprint.let {
            val unit = it.method.getInstruction<ReferenceInstruction>(it.instructionMatches.last().index).reference
            it.method.addInstructions(
                0,
                """
                    invoke-static { }, $PREFS_CLASS->analytics()Z
                    move-result t0
                    if-eqz t0, :vs_off
                    sget-object v0, $unit
                    return-object v0
                    :vs_off
                """
            )
        }

        AppsFlyerStartFingerprint.let {
            it.method.addInstructions(
                0,
                """
                    invoke-static { }, $PREFS_CLASS->analytics()Z
                    move-result t0
                    if-eqz t0, :vs_off
                    return-void
                    :vs_off
                """
            )
        }

        SentryConfigurationFingerprint.let {
            val index = it.instructionMatches.first().index
            val dsnRegister = it.method.getInstruction<FiveRegisterInstruction>(index).registerD
            it.method.addInstructions(
                index,
                """
                    invoke-static { }, $PREFS_CLASS->analytics()Z
                    move-result t0
                    if-eqz t0, :vs_skip
                    const-string v$dsnRegister, ""
                    :vs_skip
                """
            )
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()

            manifestFlags.forEach { (name, value) ->
                val metaData = application.children("meta-data").firstOrNull {
                    it.attribute("android:name") == name
                } ?: application.appendChild("meta-data") {
                    setAttribute("android:name", name)
                }
                metaData.setAttribute("android:value", value)
            }
        }
    }
}
