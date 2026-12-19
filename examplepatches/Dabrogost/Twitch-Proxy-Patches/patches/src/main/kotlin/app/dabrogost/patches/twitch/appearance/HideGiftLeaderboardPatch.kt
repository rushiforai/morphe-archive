package app.dabrogost.patches.twitch.appearance

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.constStrings
import app.dabrogost.patches.twitch.common.enableGqlFilterFlag
import app.dabrogost.patches.twitch.common.findSingleClass
import app.dabrogost.patches.twitch.common.methodRef
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.dabrogost.patches.twitch.common.twitchGqlFilterBasePatch
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val hideGiftLeaderboardPatch = bytecodePatch(
    name = "Hide gift leaderboard",
    description = "Hides the Gift Subs and Bits leaderboard above chat.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(twitchGqlFilterBasePatch)

    execute {
        // 1. React Native ChannelLeaderboards GQL filter
        enableGqlFilterFlag("isHideGiftLeaderboardEnabled")

        // 2. Native LeaderboardsPresenter shouldFetchLeaderboards filter (Lrqj;->G)
        val leaderboardsPresenter = findSingleClass("LeaderboardsPresenter") { cls ->
            cls.methods.any { m -> "shouldFetchLeaderboards" in m.constStrings() }
        }
        val presenterType = leaderboardsPresenter.type

        val filterRefClass = findSingleClass("LeaderboardsPresenter shouldFetchLeaderboards function ref") { cls ->
            cls.methods.any { m ->
                m.parameters.size == 1 &&
                    m.parameters[0].type == "Ljava/lang/Object;" &&
                    m.returnType == "Ljava/lang/Object;" &&
                    m.implementation?.instructions?.let { insns ->
                        insns.any { ins ->
                            ins.opcode == Opcode.CHECK_CAST &&
                                ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type == presenterType
                        } && insns.any { ins ->
                            ins.opcode == Opcode.INVOKE_INTERFACE &&
                                ins.methodRef()?.let {
                                    it.definingClass == "Ltv/twitch/android/models/channel/ChannelInfo;" &&
                                        it.name == "isMonetized"
                                } == true
                        }
                    } == true
            }
        }
        val shouldFetchMethod = filterRefClass.methods.first { m ->
            m.parameters.size == 1 &&
                m.parameters[0].type == "Ljava/lang/Object;" &&
                m.returnType == "Ljava/lang/Object;" &&
                m.implementation?.instructions?.let { insns ->
                    insns.any { ins ->
                        ins.opcode == Opcode.CHECK_CAST &&
                            ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type == presenterType
                    } && insns.any { ins ->
                        ins.opcode == Opcode.INVOKE_INTERFACE &&
                            ins.methodRef()?.let {
                                it.definingClass == "Ltv/twitch/android/models/channel/ChannelInfo;" &&
                                    it.name == "isMonetized"
                            } == true
                    }
                } == true
        }

        replaceMethodBody(
            targetClass = filterRefClass,
            method = shouldFetchMethod,
            localsCount = 1,
            smaliBody = """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """.trimIndent(),
        )
    }
}
