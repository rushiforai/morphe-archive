package app.trespssr.patches.batteryguru.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import app.trespssr.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val disableMobileAdsInitPatch = patch(
    name = "Disable MobileAds Initialization",
    description = "Skips Google Mobile Ads SDK initialization cleanly while resolving internal readiness futures and stubs ad-readiness checks to prevent background GMA/WebView warmup.",
    default = true,
) {
    compatibleWith(AppCompatibilities.BATTERY_GURU)
    category("Ads")

    execute {
        val initMatch = Fingerprint(
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", "Ljava/util/List;", "Z"),
            strings = listOf("GoogleAdsHelper", "MobileAds.initialize failed"),
        ).matchAll().single()

        // Force the first IF_NEZ (after AtomicBoolean.compareAndSet) not to branch into
        // MobileAds.initialize so execution falls through to complete CompletableDeferred(Unit).
        val initMethod = initMatch.method
        val initInstructions = initMethod.implementation!!.instructions
        val ifNezIndex = initInstructions.indices.first { initInstructions[it].opcode == Opcode.IF_NEZ }
        val condReg = initInstructions[ifNezIndex].registersUsed.single()
        check(condReg in 0..15) { "Expected 4-bit register for IF_NEZ in GoogleAdsHelper, got v$condReg" }
        initMethod.addInstruction(ifNezIndex, "const/4 v$condReg, 0x0")

        val adsHelper = mutableClassDefBy(initMatch.classDef.type)

        adsHelper.methods.single { method ->
            method.returnType == "V" &&
                method.parameterTypes.isEmpty() &&
                method.instructionsOrNull?.any {
                    it.getReference<StringReference>()?.string == "Setting the ad volume failed"
                } == true
        }.returnEarly()

        val waitForSdkInit = adsHelper.methods.single { method ->
            method.returnType == "Ljava/lang/Object;" &&
                method.parameterTypes.size == 2 &&
                method.parameterTypes[0].toString() == "J"
        }
        val ensureAdsReady = adsHelper.methods.single { method ->
            method.returnType == "Ljava/lang/Object;" &&
                method.parameterTypes.size == 1
        }
        // Suspend helpers unbox their Object return as java.lang.Boolean; returning null would throw NPE.
        listOf(waitForSdkInit, ensureAdsReady).forEach { method ->
            check(method.implementation!!.registerCount >= 1)
            method.addInstructions(
                0,
                """
                    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    return-object v0
                """.trimIndent(),
            )
        }

        val interstitialChecks = adsHelper.methods.filter { method ->
            method.returnType == "Z" && (
                method.parameterTypes.map { it.toString() } == listOf("J") ||
                    method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;")
                )
        }
        check(interstitialChecks.size == 2)
        interstitialChecks.forEach { it.returnEarly(false) }
    }
}
