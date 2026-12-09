/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.morphe.patches.airtel

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val ORIGINAL_SIGNING_SHA256 =
    "71:70:F9:C3:5A:C5:96:6C:16:87:37:20:89:AF:55:71:3D:AC:C1:76:35:BA:D2:48:37:0D:A6:7D:DF:84:72:B6"

private val airtelCompatibility = Compatibility(
    packageName = "com.myairtelapp",
    name = "Airtel",
)

@Suppress("unused")
val spoofAppSignaturePatch = patch(
    name = "Spoof app signature",
    description = "Spoofs the Airtel app signing digest and Play Store installer check for re-signed APKs.",
) {
    compatibleWith(airtelCompatibility)

    execute {
        val signatureClass = mutableClassDefBy("Lcom/myairtelapp/utils/Z;")
        val signatureMethod = signatureClass.methods.firstOrNull {
            it.name == "B" && it.returnType == "Ljava/lang/String;" && it.parameters.isEmpty()
        } ?: throw PatchException("Could not find method: Lcom/myairtelapp/utils/Z;->B()Ljava/lang/String;")

        signatureMethod.addInstructions(
            0,
            """
                const-string v0, "$ORIGINAL_SIGNING_SHA256"
                return-object v0
            """.trimIndent(),
        )

        val installerClass = mutableClassDefBy("LM5/n;")
        val installerMethod = installerClass.methods.firstOrNull {
            it.name == "S" &&
                it.returnType == "Z" &&
                it.parameterTypes == listOf("Landroid/content/pm/PackageManager;", "Ljava/lang/String;")
        } ?: throw PatchException(
            "Could not find method: LM5/n;->S(Landroid/content/pm/PackageManager;Ljava/lang/String;)Z",
        )

        installerMethod.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
    }
}
