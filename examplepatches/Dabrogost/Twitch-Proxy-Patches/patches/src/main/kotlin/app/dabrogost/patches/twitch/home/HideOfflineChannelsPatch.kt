package app.dabrogost.patches.twitch.home

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.constStrings
import app.dabrogost.patches.twitch.common.enableGqlFilterFlag
import app.dabrogost.patches.twitch.common.findSingleClass
import app.dabrogost.patches.twitch.common.hasToStringLiteral
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.dabrogost.patches.twitch.common.twitchGqlFilterBasePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val hideOfflineChannelsPatch = bytecodePatch(
    name = "Hide Offline Channels",
    description = "Hides Offline Channels from the Following feed and Following drawer.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(twitchGqlFilterBasePatch)

    execute {
        // 1. React Native Following feed MwebFollowedOfflineChannelsQuery GQL filter
        enableGqlFilterFlag("isHideOfflineChannelsEnabled")

        // 2. Native Following feed OfflineChannels section: always report empty (Lh4i;->a()Z)
        val offlineSectionClass = findSingleClass("Following OfflineChannels section") { cls ->
            cls.hasToStringLiteral("OfflineChannels(channels=")
        }
        val isEmptyMethod = offlineSectionClass.methods.firstOrNull {
            it.parameters.isEmpty() && it.returnType == "Z"
        } ?: throw PatchException("isEmpty() method not found on ${offlineSectionClass.type}")

        replaceMethodBody(
            targetClass = offlineSectionClass,
            method = isEmptyMethod,
            localsCount = 1,
            smaliBody = """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // 3. Native Following drawer: clear the offline channels list parameter in Ls5i;->X1
        val offlineHeaderClass = findSingleClass("Following drawer OfflineHeader") { cls ->
            cls.methods.any { m -> "follow_drawer_header_id_offline" in m.constStrings() }
        }
        val offlineHeaderType = offlineHeaderClass.type

        val drawerVmClass = findSingleClass("Following drawer ViewModel") { cls ->
            cls.methods.any { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameters.size == 3 &&
                    m.parameters[0].type == "Ljava/util/List;" &&
                    m.parameters[1].type == "Ljava/util/List;" &&
                    m.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.NEW_INSTANCE &&
                            ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type == offlineHeaderType
                    } == true
            }
        }
        val buildDrawerList = drawerVmClass.methods.first { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameters.size == 3 &&
                m.parameters[0].type == "Ljava/util/List;" &&
                m.parameters[1].type == "Ljava/util/List;" &&
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.NEW_INSTANCE &&
                        ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type == offlineHeaderType
                } == true
        }
        // Replace p1 (offline channels List) with Collections.emptyList() at entry.
        buildDrawerList.addInstructions(
            0,
            """
            invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
            move-result-object p1
            """.trimIndent(),
        )
    }
}
