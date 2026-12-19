package app.dabrogost.patches.twitch.home

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.enableGqlFilterFlag
import app.dabrogost.patches.twitch.common.fieldRef
import app.dabrogost.patches.twitch.common.findSingleClass
import app.dabrogost.patches.twitch.common.hasToStringLiteral
import app.dabrogost.patches.twitch.common.indexOfFirstInsn
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.dabrogost.patches.twitch.common.twitchGqlFilterBasePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val hideFollowingTurboPatch = bytecodePatch(
    name = "Hide Go Ad-Free / Turbo in Following",
    description = "Hides the Go Ad-Free / Twitch Turbo upsell button from the Following feed.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(twitchGqlFilterBasePatch)

    execute {
        // 1. React Native Following feed TurboUpsellButton GQL filter
        enableGqlFilterFlag("isHideFollowingTurboEnabled")

        // 2. Native Turbo ingress experiment resolver: always return CONTROL
        val variantEnum = findSingleClass("TurboIngressVariant enum") { cls ->
            cls.superclass == "Ljava/lang/Enum;" &&
                cls.fields.any { it.name == "CONTROL" } &&
                cls.fields.any { it.name == "FOLLOWING" } &&
                cls.fields.any { it.name == "FOLLOWING_PLUS_PROFILE" }
        }
        val variantType = variantEnum.type

        val resolverClass = findSingleClass("TurboIngressVariant resolver") { cls ->
            cls.methods.any { m ->
                m.parameters.isEmpty() && m.returnType == variantType
            }
        }
        val resolveMethod = resolverClass.methods.first {
            it.parameters.isEmpty() && it.returnType == variantType
        }
        replaceMethodBody(
            targetClass = resolverClass,
            method = resolveMethod,
            localsCount = 1,
            smaliBody = """
                sget-object v0, $variantType->CONTROL:$variantType
                return-object v0
            """.trimIndent(),
        )

        // 3. Native FollowingPageHeaderItem: force turboIngressState to Hidden (Lr550;->a)
        val headerItemClass = findSingleClass("FollowingPageHeaderItem") { cls ->
            cls.hasToStringLiteral("FollowingPageHeaderItem(title=")
        }
        val headerCtor = headerItemClass.methods.firstOrNull {
            it.name == "<init>" && it.parameters.size >= 3
        } ?: throw PatchException("FollowingPageHeaderItem <init> not found")

        val visibleStateClass = findSingleClass("TurboIngressState.Visible") { cls ->
            cls.hasToStringLiteral("Visible(ingressType=")
        }
        val turboStateBaseType = visibleStateClass.superclass
            ?: throw PatchException("Superclass missing on ${visibleStateClass.type}")
        val turboStateField = headerItemClass.fields.firstOrNull { it.type == turboStateBaseType }
            ?: throw PatchException("turboIngressState field of type $turboStateBaseType not found on ${headerItemClass.type}")

        val hiddenStateClass = findSingleClass("TurboIngressState.Hidden") { cls ->
            cls.type != visibleStateClass.type &&
                cls.fields.any { f ->
                    com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(f.accessFlags) &&
                        f.type == cls.type
                } &&
                (cls.superclass == turboStateBaseType ||
                    cls.superclass?.let { sc -> classDefByOrNull(sc)?.superclass == turboStateBaseType } == true)
        }
        val hiddenSingleton = hiddenStateClass.fields.first {
            com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.type == hiddenStateClass.type
        }

        val putIdx = headerCtor.indexOfFirstInsn("iput ${turboStateField.name}") { ins ->
            ins.opcode == Opcode.IPUT_OBJECT &&
                ins.fieldRef()?.let {
                    it.definingClass == headerItemClass.type && it.name == turboStateField.name
                } == true
        }
        val reg = (headerCtor.instructions[putIdx] as TwoRegisterInstruction).registerA
        headerCtor.addInstructions(
            putIdx,
            "sget-object v$reg, ${hiddenStateClass.type}->${hiddenSingleton.name}:${hiddenStateClass.type}",
        )
    }
}
