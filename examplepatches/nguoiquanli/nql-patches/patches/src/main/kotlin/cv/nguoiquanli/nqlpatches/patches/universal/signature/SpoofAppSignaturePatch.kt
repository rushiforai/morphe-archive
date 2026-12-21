/* Universal signature spoofing with automatic certificate extraction. */
package cv.nguoiquanli.nqlpatches.patches.universal.signature

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.Opcode
import java.util.Base64

private const val EXTENSION = "Lcv/nguoiquanli/nqlpatches/extension/universal/SignatureSpoof;"

@Suppress("unused")
val spoofAppSignaturePatch = patch(
    name = "Spoof App Signature",
    description = "Automatically uses the original certificate from the APK being patched. No Base64 DER input is required.",
    default = false,
) {
    category("Universal")
    extendWith("extensions/extension.mpe")

    execute {
        val certificate = packageMetadata.signingCertificates.values.flatten().firstOrNull()?.encoded
            ?: throw PatchException("Spoof App Signature: could not read the input APK certificate")
        val encoded = Base64.getEncoder().encodeToString(certificate)
        var hooked = 0

        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lcv/nguoiquanli/nqlpatches/extension/")) return@classDefForEach
            val candidates = classDef.methods.filter {
                it.name == "attachBaseContext" && it.returnType == "V" &&
                    it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/content/Context;")
            }
            if (candidates.isEmpty()) return@classDefForEach
            val mutable = mutableClassDefBy(classDef)
            candidates.forEach { original ->
                val method = mutable.methods.firstOrNull { it.name == original.name && it.parameterTypes == original.parameterTypes }
                    ?: return@forEach
                val returns = method.implementation?.instructions?.withIndex()
                    ?.filter { it.value.opcode == Opcode.RETURN_VOID }
                    ?.map { it.index }
                    ?: return@forEach
                returns.reversed().forEach { index ->
                    // This runs at the end of attachBaseContext, so p0 can safely hold the
                    // certificate string after the app has finished using `this` and p1.
                    method.addInstructions(
                        index,
                        "const-string p0, \"$encoded\"\n" +
                            "invoke-static { p1, p0 }, $EXTENSION->install(Landroid/content/Context;Ljava/lang/String;)V",
                    )
                    hooked++
                }
            }
        }
        if (hooked == 0) throw PatchException("Spoof App Signature: no Application.attachBaseContext(Context) method was found")
    }
}
