/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakhradio.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.fakhradio.patches.shared.Constants.COMPATIBILITY_RADIO_ID
import app.fakhradio.patches.shared.disableProviders
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * Whether this method reads `Build.MANUFACTURER`, which only the per-manufacturer
 * blocklist checks do among the `()Z` methods of their packages.
 */
private fun Method.readsManufacturer(): Boolean =
    implementation?.instructions?.any {
        (it as? ReferenceInstruction)?.reference?.toString() ==
            "Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;"
    } == true

/**
 * The factory the application starts Weplan (Cumberland) through. It returns a no-op for Android 10 on a blocklisted
 * manufacturer (it reads `Build.MANUFACTURER`) and the real wrapper otherwise, so it is the one static method that
 * returns a type of the `weplan` package and reads the manufacturer.
 */
private val weplanFactoryFingerprint = Fingerprint(
    custom = { method, _ ->
        method.returnType.startsWith("Lcom/appmind/weplan/") && method.readsManufacturer()
    },
)

/**
 * `com.appmind.speedchecker.wrapper.i.d()`: the Speedchecker blocklist check.
 * When true, the wrapper disables the SDK's service and receivers and cancels
 * its WorkManager jobs instead of starting it.
 */
private val speedcheckerBlockedFingerprint = Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    custom = { method, classDef ->
        classDef.type.startsWith("Lcom/appmind/speedchecker/wrapper/") && method.readsManufacturer()
    },
)

/**
 * The remote config flags that start LowLagLabs and GeoTruth. The app reads each only when the key is set by the
 * server, so a key that is never set leaves the SDK off.
 */
private val sdkFlagKeys = listOf("INIT_LOW_LAG_LABS_SDK", "INIT_GEOTRUTH_SDK")

private val sdkFlagFingerprints = sdkFlagKeys.map { Fingerprint(strings = listOf(it)) }

/** Monedata's Wavebrook, which carries CellRebel, M2Catalyst, Umlaut, Teragence, Rootlake and ipinfo. */
private const val WAVEBROOK = "Lcom/wavebrook/Wavebrook;"

@Suppress("unused")
val disableDataSdksPatch = patch(
    name = "Disable data collection SDKs",
    description = "Turns off the location, Wi-Fi and network data SDKs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RADIO_ID)
    category("Privacy")

    execute {
        // These SDKs start themselves from a content provider, before the app code runs. Umlaut's insight core
        // (network and telephony measurements) was running at every launch before this.
        document("AndroidManifest.xml").use { manifest ->
            manifest.disableProviders(
                "com.umlaut.crowd.InsightStarter",
                "io.rootlake.sdk.InitProvider",
                "com.wavebrook.InitializationProvider",
                "de.geo.truth.components.provider.GeoTruthContentProvider",
                "com.cumberland.sdk.core.provider.HeartbeatProvider",
                "com.cumberland.sdk.core.provider.HostProvider",
                "com.cumberland.sdk.core.provider.SdkProvider",
            )
        }
        val noop = weplanFactoryFingerprint.method
        noop.addInstructionsWithLabels(
            0,
            "goto :noop",
            ExternalLabel("noop", noop.getInstruction(noop.instructions.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE })),
        )
        speedcheckerBlockedFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
        sdkFlagFingerprints.zip(sdkFlagKeys).forEach { (fingerprint, key) ->
            val method = fingerprint.method
            val index = method.instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as StringReference).string == key
            }
            val register = (method.getInstruction(index) as OneRegisterInstruction).registerA
            method.replaceInstruction(index, "const-string v$register, \"${key}_OFF\"")
        }
        mutableClassDefBy(WAVEBROOK).methods
            .filter { it.name == "initialize" || it.name == "start" }
            .forEach { it.addInstructions(0, "return-void") }
    }
}
