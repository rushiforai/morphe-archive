package app.morphe.patches.youtube.player

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.patches.youtube.settings.registerInstalledPatchKey
import app.morphe.patches.youtube.sponsorblock.LocalDirectorBroadcastProgressFingerprint
import app.morphe.util.addCatchAllToMoveException
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val ADV_PLAYER_DESCRIPTOR = "Lapp/patchlab/youtube/player/AdvancedPlayerController;"

@Suppress("unused")
val advancedPlayerPatch = patch(
    name = "PatchLab Advanced Player",
    description = "Adds Wi-Fi/Mobile quality memory, custom playback speeds, brightness/volume gestures, " +
        "configurable seek steps, A-B segment loop, touch lock, timestamped bookmarks, resume position, " +
        "configurable miniplayer, sleep timer, skip silence toggle, and advanced technical stats HUD.",
    default = true,
) {
    category("Player")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        registerInstalledPatchKey("advanced_player")

        // Hook LocalDirector.broadcastCurrentProgress for position resume, A-B loop, bookmark seeks,
        // sleep timer, and technical stats telemetry.
        LocalDirectorBroadcastProgressFingerprint.let { match ->
            val cls = match.classDef
            val progressMethod = match.method
            val playbackStateType = progressMethod.parameterTypes.first().toString()

            val videoIdMethod = cls.methods.firstOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Ljava/lang/String;" &&
                    m.parameterTypes.isEmpty() &&
                    m.implementation?.instructions?.any { it.opcode == Opcode.IF_EQZ } == true &&
                    m.implementation?.instructions?.any {
                        it.getReference<MethodReference>()?.returnType == playbackStateType
                    } == true
            } ?: throw PatchException("Could not find active videoId getter on ${cls.type}")

            val seekCandidates = cls.methods.filter { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Z" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[0].toString() == "J" &&
                    m.parameterTypes[1].toString().startsWith("L")
            }
            val seekMethod = seekCandidates.firstOrNull { cand ->
                seekCandidates.any { other ->
                    other != cand &&
                        other.parameterTypes[1].toString() == cand.parameterTypes[1].toString() &&
                        other.implementation?.instructions?.any { insn ->
                            val mr = insn.getReference<MethodReference>()
                            mr != null && mr.definingClass == cls.type && mr.name == cand.name
                        } == true
                }
            } ?: throw PatchException("Could not find absolute seek(J, Reason) on ${cls.type}")

            val reasonType = seekMethod.parameterTypes[1].toString()
            val reasonField = cls.methods.firstNotNullOfOrNull { m ->
                if (m.returnType != "V" || m.parameterTypes.isNotEmpty()) return@firstNotNullOfOrNull null
                val insns = m.implementation?.instructions?.toList() ?: return@firstNotNullOfOrNull null
                val hasSeekReason = insns.any {
                    it.opcode == Opcode.SGET_OBJECT &&
                        it.getReference<FieldReference>()?.type == reasonType
                }
                val hasMedialibSeek = insns.any { insn ->
                    insn.getReference<MethodReference>()?.let { mr ->
                        mr.parameterTypes.size == 2 &&
                            mr.parameterTypes[0].toString() == "J" &&
                            mr.parameterTypes[1].toString() == reasonType
                    } == true
                }
                if (hasSeekReason && hasMedialibSeek) {
                    insns.firstNotNullOfOrNull { insn ->
                        if (insn.opcode == Opcode.SGET_OBJECT) {
                            insn.getReference<FieldReference>()?.takeIf { it.type == reasonType }
                        } else null
                    }
                } else null
            } ?: throw PatchException("Could not resolve seek reason enum field of type $reasonType")

            val latmwType = progressMethod.parameterTypes[0].toString()
            var latmxGetterName: String? = null
            var latmxType: String? = null
            var durationFieldName: String? = null

            val invokedOnLatmw = progressMethod.instructions.mapNotNull { insn ->
                insn.getReference<MethodReference>()?.takeIf {
                    it.definingClass == latmwType && it.parameterTypes.isEmpty() && it.returnType.startsWith("L")
                }
            }.distinctBy { it.name to it.returnType }

            for (mr in invokedOnLatmw) {
                val candClass = classDefByOrNull(mr.returnType) ?: continue
                val durField = candClass.methods.firstNotNullOfOrNull { m ->
                    if (m.returnType != "V" || m.parameterTypes.size != 1) return@firstNotNullOfOrNull null
                    val insns = m.implementation?.instructions?.toList() ?: return@firstNotNullOfOrNull null
                    val callIdx = insns.indexOfFirst { insn ->
                        insn.opcode == Opcode.INVOKE_INTERFACE &&
                            insn.getReference<MethodReference>()?.let { call ->
                                call.parameterTypes.isEmpty() && call.returnType == "J"
                            } == true
                    }
                    if (callIdx < 0) return@firstNotNullOfOrNull null
                    insns.drop(callIdx + 1).firstNotNullOfOrNull { insn ->
                        if (insn.opcode == Opcode.IPUT_WIDE) {
                            insn.getReference<FieldReference>()?.takeIf {
                                it.definingClass == candClass.type && it.type == "J"
                            }
                        } else null
                    }
                }
                if (durField != null) {
                    latmxGetterName = mr.name
                    latmxType = candClass.type
                    durationFieldName = durField.name
                    break
                }
            }
            if (latmxGetterName == null || latmxType == null || durationFieldName == null) {
                throw PatchException("Could not resolve durationMs field from $latmwType")
            }

            val playbackRateMethod = cls.methods.singleOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString() == "F"
            }

            val applySpeedSmali = if (playbackRateMethod != null) {
                """
                    invoke-static {}, $ADV_PLAYER_DESCRIPTOR->consumePendingPlaybackSpeed()F
                    move-result v0
                    const/4 v1, 0x0
                    cmpl-float v1, v0, v1
                    if-lez v1, :skip_speed
                    invoke-virtual { p0, v0 }, ${cls.type}->${playbackRateMethod.name}(F)V
                    :skip_speed
                """.trimIndent()
            } else {
                ""
            }

            val helperName = "patchlab_advancedPlayerTick"
            if (cls.methods.none { it.name == helperName }) {
                cls.methods.add(
                    ImmutableMethod(
                        cls.type,
                        helperName,
                        listOf(
                            ImmutableMethodParameter(latmwType, null, null),
                            ImmutableMethodParameter("J", null, null),
                        ),
                        "V",
                        AccessFlags.PRIVATE.value,
                        null,
                        null,
                        MutableMethodImplementation(10),
                    ).toMutable().apply {
                        addInstructionsWithLabels(
                            0,
                            """
                                :try_start
                                invoke-virtual { p0 }, ${cls.type}->${videoIdMethod.name}()Ljava/lang/String;
                                move-result-object v0
                                if-eqz v0, :done
                                const-wide/16 v3, 0x0
                                if-eqz p1, :tick
                                invoke-interface { p1 }, $latmwType->$latmxGetterName()$latmxType
                                move-result-object v5
                                if-eqz v5, :tick
                                iget-wide v3, v5, $latmxType->$durationFieldName:J
                                :tick
                                move-wide v1, p2
                                invoke-static/range { v0 .. v4 }, $ADV_PLAYER_DESCRIPTOR->onPlaybackProgress(Ljava/lang/String;JJ)J
                                move-result-wide v0
                                const-wide/16 v2, 0x0
                                cmp-long v4, v0, v2
                                if-ltz v4, :check_speed
                                sget-object v2, ${reasonField.definingClass}->${reasonField.name}:$reasonType
                                invoke-virtual { p0, v0, v1, v2 }, ${cls.type}->${seekMethod.name}(J$reasonType)Z
                                :check_speed
                                $applySpeedSmali
                                goto :done
                                :catch_all
                                move-exception v0
                                :done
                                return-void
                            """.trimIndent(),
                        )
                        addCatchAllToMoveException()
                    },
                )
            }

            progressMethod.requireLocalRegisters(4)
            progressMethod.addInstructions(
                0,
                """
                    move-object/from16 v0, p0
                    move-object/from16 v1, p1
                    move-wide/from16 v2, p4
                    invoke-direct/range { v0 .. v3 }, ${cls.type}->$helperName(${latmwType}J)V
                """.trimIndent(),
            )
        }
    }
}
