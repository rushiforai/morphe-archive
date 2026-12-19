package app.dabrogost.patches.twitch.home

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.constStrings
import app.dabrogost.patches.twitch.common.enableGqlFilterFlag
import app.dabrogost.patches.twitch.common.fieldRef
import app.dabrogost.patches.twitch.common.findSingleClass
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
val hideStoriesPatch = bytecodePatch(
    name = "Hide Stories",
    description = "Hides the Stories shelf on Home/Following and disables Stories avatar rings.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(twitchGqlFilterBasePatch)

    execute {
        // 1. React Native Home/Following feed & preloaded feed JSON filter
        enableGqlFilterFlag("isHideStoriesEnabled")

        // 2. Native Stories viewer eligibility gate (Lp7b;->b()Z)
        val eligibilityClass = findSingleClass("Stories viewerEligibility gate") { cls ->
            cls.methods.any { m ->
                m.parameters.isEmpty() &&
                    m.returnType == "Z" &&
                    "viewerEligibility" in m.constStrings()
            }
        }
        val eligibilityMethod = eligibilityClass.methods.first { m ->
            m.parameters.isEmpty() &&
                m.returnType == "Z" &&
                "viewerEligibility" in m.constStrings()
        }
        replaceMethodBody(
            targetClass = eligibilityClass,
            method = eligibilityMethod,
            localsCount = 1,
            smaliBody = """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        // 3. Remove Stories rings from AvatarStories (force status to NONE)
        val avatarStories = mutableClassDefByOrNull(
            "Ltv/twitch/android/core/ui/kit/primitives/avatar/AvatarStories;",
        ) ?: throw PatchException("AvatarStories class not found")
        val setStoryStatus = avatarStories.methods.firstOrNull {
            it.name == "setStoryStatus" && it.parameters.size == 1 && it.returnType == "V"
        } ?: throw PatchException("AvatarStories.setStoryStatus not found")
        val storyStatusEnumType = setStoryStatus.parameters[0].type
        val enumClass = classDefByOrNull(storyStatusEnumType)
            ?: throw PatchException("Story status enum $storyStatusEnumType not found")
        if (enumClass.fields.none { it.name == "NONE" && it.type == storyStatusEnumType }) {
            throw PatchException("NONE constant not found on $storyStatusEnumType")
        }
        setStoryStatus.addInstructions(
            0,
            "sget-object p1, $storyStatusEnumType->NONE:$storyStatusEnumType",
        )

        // 4. Native DiscoveryFeed presenter: disable both Compose and legacy Stories shelves
        // (e.g., Lw4e; on 32.1.0, Le5e; on 32.3.0).
        val discoveryFeedPresenter = findSingleClass("Native DiscoveryFeed presenter") { cls ->
            cls.methods.any { m ->
                m.name == "<init>" &&
                    m.parameters.size >= 20 &&
                    m.parameters.any { p -> p.type == "Ltv/twitch/android/models/feed/DiscoveryFeedPage;" } &&
                    m.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.NEW_INSTANCE &&
                            ((ins as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference)
                                ?.type == "Ltv/twitch/android/core/mvp/presenter/StateMachine;"
                    } == true
            }
        }
        val feedCtor = discoveryFeedPresenter.methods.firstOrNull {
            it.name == "<init>" &&
                it.parameters.size >= 20 &&
                it.parameters.any { p -> p.type == "Ltv/twitch/android/models/feed/DiscoveryFeedPage;" }
        } ?: throw PatchException("DiscoveryFeed presenter <init> not found on ${discoveryFeedPresenter.type}")

        val stateMachineNewIdx = feedCtor.indexOfFirstInsn("StateMachine NEW_INSTANCE in DiscoveryFeed presenter") { ins ->
            ins.opcode == Opcode.NEW_INSTANCE &&
                ((ins as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference)
                    ?.type == "Ltv/twitch/android/core/mvp/presenter/StateMachine;"
        }

        val feedInsns = feedCtor.instructions
        val legacyShelfPutIdx = (stateMachineNewIdx - 1 downTo maxOf(0, stateMachineNewIdx - 8)).firstOrNull { idx ->
            feedInsns[idx].opcode == Opcode.IPUT_OBJECT &&
                feedInsns[idx].fieldRef()?.definingClass == discoveryFeedPresenter.type
        } ?: throw PatchException("Legacy Stories shelf IPUT_OBJECT not found before StateMachine in ${discoveryFeedPresenter.type}.<init>")
        val legacyShelfReg = (feedInsns[legacyShelfPutIdx] as TwoRegisterInstruction).registerA

        val composeShelfPutIdx = (legacyShelfPutIdx - 1 downTo maxOf(0, legacyShelfPutIdx - 25)).firstOrNull { idx ->
            feedInsns[idx].opcode == Opcode.IPUT_BOOLEAN &&
                feedInsns[idx].fieldRef()?.let {
                    it.definingClass == discoveryFeedPresenter.type && it.type == "Z"
                } == true
        } ?: throw PatchException("Compose Stories shelf IPUT_BOOLEAN not found before legacy shelf in ${discoveryFeedPresenter.type}.<init>")
        val composeShelfReg = (feedInsns[composeShelfPutIdx] as TwoRegisterInstruction).registerA

        // Insert from higher index to lower index to keep indices valid.
        val insertPairs = listOf(
            composeShelfPutIdx to composeShelfReg,
            legacyShelfPutIdx to legacyShelfReg,
        ).sortedByDescending { it.first }
        for ((idx, reg) in insertPairs) {
            val constOp = if (reg < 16) "const/4 v$reg, 0x0" else "const/16 v$reg, 0x0"
            feedCtor.addInstructions(idx, constOp)
        }
    }
}
