package app.apkmirror

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

val removeAdsPatch = patch(
    name = "Unlock Ultimate",
    description = "Use local Ultimate status and disable ads. Also enable the official Morphe Patches universal Spoof signature patch. Does not grant a purchase or server-side entitlement.",
    default = true,
) {
    compatibleWith(
        Compatibility(
            name = "APKMirror Installer",
            packageName = "com.apkmirror.helper.prod",
            appIconColor = 0xF08A24,
            targets = listOf(
                AppTarget(
                    version = "3.0.2 (44-17ea75d)",
                    versionCode = 44,
                    isExperimental = false,
                    minSdk = 32,
                ),
            ),
        ),
    )

    execute {
        if (packageMetadata.packageName != "com.apkmirror.helper.prod" ||
            packageMetadata.versionName != "3.0.2 (44-17ea75d)" ||
            packageMetadata.versionCode != "44"
        ) {
            throw PatchException(
                "Unlock Ultimate supports only APKMirror Installer " +
                    "3.0.2 (44-17ea75d) (version code 44).",
            )
        }

        val method = entitlementResolverFingerprint.matchAll(1..1).single().method
        val subscriptionType = method.implementation!!.instructions.mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)
        }.filter {
            it.name == "<init>" &&
                it.parameterTypes == listOf("Ljava/lang/String;") &&
                it.returnType == "V"
        }.single().definingClass

        val subscriptionClass = classDefBy(subscriptionType)
        if (method.returnType !in subscriptionClass.interfaces) {
            throw PatchException("Resolved subscription does not implement the entitlement type.")
        }
        val constructor = subscriptionClass.methods.firstOrNull {
            it.name == "<init>" &&
                it.parameterTypes == listOf("Ljava/lang/String;") &&
                it.returnType == "V"
        } ?: throw PatchException("Resolved subscription has no String constructor.")

        // This dedicated resolver already constructs the same object for a real
        // yearly_3 purchase. Keep its original body intact after the local return.
        check(constructor.implementation != null) {
            "Resolved subscription String constructor has no implementation."
        }
        method.addInstructions(
            0,
            """
                new-instance v0, $subscriptionType
                const-string v1, "yearly_3"
                invoke-direct {v0, v1}, $subscriptionType-><init>(Ljava/lang/String;)V
                return-object v0
            """.trimIndent(),
        )
    }
}
