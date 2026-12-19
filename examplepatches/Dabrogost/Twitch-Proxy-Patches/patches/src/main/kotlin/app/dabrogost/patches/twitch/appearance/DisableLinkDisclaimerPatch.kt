package app.dabrogost.patches.twitch.appearance

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.constStrings
import app.dabrogost.patches.twitch.common.findSingleClass
import app.dabrogost.patches.twitch.common.methodRef
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val disableLinkDisclaimerPatch = bytecodePatch(
    name = "Disable supported link disclaimer",
    description = "Opens external links directly without showing Twitch's external-link disclaimer dialog.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)

    execute {
        // 1. Callback-based external link handler (Lqz3;->e(Activity, Uri, showDisclaimer, onFail, useCustomTabs))
        val browserHelper = findSingleClass("External link disclaimer helper") { cls ->
            cls.methods.any { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameters.size == 5 &&
                    m.parameters[1].type == "Landroid/net/Uri;" &&
                    m.parameters[2].type == "Z" &&
                    m.parameters[4].type == "Z" &&
                    "targetUrl" in m.constStrings() &&
                    "twitch.tv" in m.constStrings()
            }
        }
        val showOrOpenMethod = browserHelper.methods.first { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameters.size == 5 &&
                m.parameters[1].type == "Landroid/net/Uri;" &&
                m.parameters[2].type == "Z" &&
                m.parameters[4].type == "Z" &&
                "targetUrl" in m.constStrings() &&
                "twitch.tv" in m.constStrings()
        }
        val openDirectlyRef = showOrOpenMethod.instructions
            .firstOrNull { ins ->
                ins.opcode == Opcode.INVOKE_VIRTUAL &&
                    ins.methodRef()?.let {
                        it.definingClass == browserHelper.type &&
                            it.returnType == "Z" &&
                            it.parameterTypes.size == 3 &&
                            it.parameterTypes[1] == "Landroid/net/Uri;" &&
                            it.parameterTypes[2] == "Z"
                    } == true
            }?.methodRef()
            ?: throw PatchException("Direct URI open method not found in ${browserHelper.type}->${showOrOpenMethod.name}")

        // Force showDisclaimer (p3, v20 >= 16) to false so Lqz3->e skips the dialog and opens directly.
        showOrOpenMethod.addInstructions(0, "const/16 p3, 0x0")

        // 2. Suspend external link handler (Lmz3;->c(Lmz3, Activity, String, Continuation))
        val suspendInterface = findSingleClass("External link suspend disclaimer handler") { cls ->
            cls.methods.any { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Ljava/lang/Object;" &&
                    m.parameters.size == 4 &&
                    m.parameters[2].type == "Ljava/lang/String;" &&
                    "targetUrl" in m.constStrings() &&
                    "twitch.tv" in m.constStrings()
            }
        }
        val suspendOpenMethod = suspendInterface.methods.first { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "Ljava/lang/Object;" &&
                m.parameters.size == 4 &&
                m.parameters[2].type == "Ljava/lang/String;" &&
                "targetUrl" in m.constStrings() &&
                "twitch.tv" in m.constStrings()
        }
        val openDirectlySig =
            "${openDirectlyRef.definingClass}->${openDirectlyRef.name}(${openDirectlyRef.parameterTypes.joinToString("")})${openDirectlyRef.returnType}"

        replaceMethodBody(
            targetClass = suspendInterface,
            method = suspendOpenMethod,
            localsCount = 2,
            smaliBody = """
                check-cast p0, ${browserHelper.type}
                invoke-static {p2}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
                move-result-object v0
                const/4 v1, 0x0
                invoke-virtual {p0, p1, v0, v1}, $openDirectlySig
                move-result v0
                invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )
    }
}
