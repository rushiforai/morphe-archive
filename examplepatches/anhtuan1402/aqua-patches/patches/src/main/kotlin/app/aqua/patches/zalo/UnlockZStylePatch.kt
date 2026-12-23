package app.aqua.patches.zalo

import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

private object ZStyleConfigFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lorg/json/JSONObject;"),
    filters = listOf(
        string("zStyle Basic"),
        string("zstyle_avatar_frame"),
    ),
)

private object ZStyleConfigKeyFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("CONFIG_ZSTYLE_"),
    ),
)

@Suppress("unused")
val unlockZStylePatch = patch(
    name = "Unlock zStyle",
    description = "Unlock ZStyle features. Does not unlock the profile customization feature exclusive to ZStyle (server side checks).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val targetClassType = ZStyleConfigFingerprint.matchOrNull()?.method?.definingClass
            ?: ZStyleConfigKeyFingerprint.matchOrNull()?.method?.definingClass
        if (targetClassType != null) {
            val zStyleClass = mutableClassDefBy(targetClassType)
            for (method in zStyleClass.methods) {
                if (method.returnType != "Z" || method.parameterTypes.isNotEmpty()) continue
                if (AccessFlags.STATIC.isSet(method.accessFlags)) continue
                method.addInstructions(
                    0,
                    """
                        invoke-static {}, $ZSTYLE_UNLOCK->isEnabled()Z
                        move-result v0
                        if-eqz v0, :aqua_zstyle_default
                        const/4 v0, 0x1
                        return v0
                        :aqua_zstyle_default
                        nop
                    """.trimIndent(),
                )
            }
        }

        attachAquaSettings("attachZStyle")
    }
}
