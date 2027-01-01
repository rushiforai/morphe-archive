package app.aj.cubes.patches.macrodroid.ads

import app.aj.cubes.patches.shared.Constants.MACRODROID_COMPATIBILITY
import app.aj.cubes.patches.shared.gms.gmsCorePatch
import app.aj.cubes.patches.shared.installer.spoofInstallSourcePatch
import app.aj.cubes.patches.shared.signature.spoofSignatureVerificationPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

private fun <T> resolveQuiet(block: () -> T): T? = runCatching(block).getOrNull()

private fun BytecodePatchContext.resolveMutableMethod(
    definingClass: String,
    name: String,
    returnType: String,
    parameterTypes: List<CharSequence>,
) = mutableClassDefByOrNull(definingClass)?.methods?.firstOrNull {
    it.name == name &&
        it.returnType == returnType &&
        it.parameterTypes == parameterTypes
}

@Suppress("unused")
val macroDroidAdsPatch = bytecodePatch(
    name = "Block house ads",
    description = "Suppresses MacroDroid house adverts and fallback promo activities. Includes signature/installer spoofs and GmsCore compatibility for re-signed builds.",
) {
    compatibleWith(MACRODROID_COMPATIBILITY)

    dependsOn(
        spoofSignatureVerificationPatch,
        spoofInstallSourcePatch,
        gmsCorePatch,
    )

    execute {
        val advertGateMatch = resolveQuiet { AdvertGateFingerprint.method }
        val advertGateMethod = advertGateMatch?.let {
            resolveMutableMethod(it.definingClass, it.name, it.returnType, it.parameterTypes)
        }
        if (advertGateMethod != null) {
            if (advertGateMethod.returnType != "Z" || advertGateMethod.parameterTypes.isNotEmpty()) {
                println(
                    "[MacroDroidAdsPatch] WARN AdvertGate unexpected match: " +
                        "${advertGateMethod.definingClass}.${advertGateMethod.name}" +
                        "${advertGateMethod.parameterTypes}:${advertGateMethod.returnType}",
                )
            }
            advertGateMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidAdsPatch] FAIL AdvertGate")
        }

        val advertLauncherMatch = resolveQuiet { AdvertFallbackLauncherFingerprint.method }
        val advertLauncherMethod = advertLauncherMatch?.let {
            resolveMutableMethod(it.definingClass, it.name, it.returnType, it.parameterTypes)
        }
        if (advertLauncherMethod != null) {
            if (advertLauncherMethod.returnType != "V" || advertLauncherMethod.parameterTypes != listOf("Z")) {
                println(
                    "[MacroDroidAdsPatch] WARN AdvertLauncher unexpected match: " +
                        "${advertLauncherMethod.definingClass}.${advertLauncherMethod.name}" +
                        "${advertLauncherMethod.parameterTypes}:${advertLauncherMethod.returnType}",
                )
            }
            advertLauncherMethod.addInstructions(0, "return-void")
        } else {
            println("[MacroDroidAdsPatch] FAIL AdvertLauncher")
        }

        val advertCompanionMatch = resolveQuiet { AdvertCompanionEntryFingerprint.method }
        val advertCompanionMethod = advertCompanionMatch?.let {
            resolveMutableMethod(it.definingClass, it.name, it.returnType, it.parameterTypes)
        }
        if (advertCompanionMethod != null) {
            val isStatic = AccessFlags.STATIC.isSet(advertCompanionMethod.accessFlags)
            if (advertCompanionMethod.returnType != "V" || !isStatic) {
                println(
                    "[MacroDroidAdsPatch] WARN AdvertCompanionEntry unexpected match: " +
                        "${advertCompanionMethod.definingClass}.${advertCompanionMethod.name}" +
                        "${advertCompanionMethod.parameterTypes}:${advertCompanionMethod.returnType} flags=0x${advertCompanionMethod.accessFlags.toString(16)}",
                )
            }
            advertCompanionMethod.addInstructions(0, "return-void")
        } else {
            println("[MacroDroidAdsPatch] FAIL AdvertCompanionEntry")
        }
    }
}
