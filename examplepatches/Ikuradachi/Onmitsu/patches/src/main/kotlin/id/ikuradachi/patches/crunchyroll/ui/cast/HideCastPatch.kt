package id.ikuradachi.patches.crunchyroll.ui.cast

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import id.ikuradachi.patches.crunchyroll.shared.Constants.COMPATIBILITY_CRUNCHYROLL

private fun MutableMethod.returnFalseAtZero(label: String) {
    val impl = requireNotNull(implementation) {
        "Missing implementation for $label"
    }
    check(impl.registerCount >= 1) {
        "Unexpected register count in $label: ${impl.registerCount}"
    }
    addInstructions(
        0,
        """
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
    )
}

@Suppress("unused")
val hideCastPatch = bytecodePatch(
    name = "Hide Cast",
    description = "Hides Google Cast / Chromecast buttons, player overlays, and mini-controller UI.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CRUNCHYROLL)
    category("UI")

    execute {
        // 1. Primary platform capability gate: make CastPlatformSupportKt return false.
        val ctorMatch = CastDependenciesCtorGateFingerprint.matchAll(1..1).single()
        val gateMethodRef = ctorMatch.instructionMatches[1].getMethodCalled()
        val gateClass = mutableClassDefBy(gateMethodRef.definingClass)
        val gateMethod = gateClass.methods.single {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.name == gateMethodRef.name &&
                it.returnType == gateMethodRef.returnType &&
                it.parameterTypes.map { p -> p.toString() } ==
                gateMethodRef.parameterTypes.map { p -> p.toString() }
        }
        gateMethod.returnFalseAtZero("CastPlatformSupportKt")

        // 2. Defense-in-depth: short-circuit PlayServicesStatusCheckerImpl.isCastApiAvailable() to false.
        PlayServicesStatusCheckerIsCastApiAvailableFingerprint.matchAll(1..1)
            .single()
            .method
            .returnFalseAtZero("PlayServicesStatusCheckerImpl.isCastApiAvailable")
    }
}
