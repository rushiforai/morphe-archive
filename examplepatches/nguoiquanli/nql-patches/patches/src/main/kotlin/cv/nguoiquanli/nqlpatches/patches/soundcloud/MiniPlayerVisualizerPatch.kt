package cv.nguoiquanli.nqlpatches.patches.soundcloud

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val AUDIO_TRACK = "Landroid/media/AudioTrack;"
private const val MEDIA_SESSION = "Landroid/media/session/MediaSession;"
private const val NOTIF_BUILDER = "Landroid/app/Notification\$Builder;"
private const val AUDIO_TAP = "Lcv/nguoiquanli/nqlpatches/extension/soundcloud/AudioTrackTap;"
private const val ANALYZER = "Lcv/nguoiquanli/nqlpatches/extension/soundcloud/RealtimeAudioAnalyzer;"
private const val STANDALONE_VIZ = "Lcv/nguoiquanli/nqlpatches/extension/soundcloud/StandaloneMiniPlayerVisualizer;"
private const val PALETTE_TRACKER = "Lcv/nguoiquanli/nqlpatches/extension/soundcloud/CoverPaletteTracker;"
private const val METADATA_COMPAT = "Landroid/support/v4/media/MediaMetadataCompat;"

@Suppress("unused")
val miniPlayerVisualizerPatch = bytecodePatch(
    name = "Realtime miniplayer audio visualizer",
    description = "Real-time audio visualizer using Fast Fourier Transform frequency analysis to react to music, bass, and rhythm. Works standalone on the stock mini-player and integrated with Liquid glass tab bar.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    dependsOn(soundCloudMenuPatch)

    execute {
        installSoundCloudOption("Visualizer")

        val trackTargets = mapOf(
            "write(Ljava/nio/ByteBuffer;II)I" to ImmutableMethodReference(
                AUDIO_TAP, "writeByteBuffer",
                listOf(AUDIO_TRACK, "Ljava/nio/ByteBuffer;", "I", "I"), "I",
            ),
            "write(Ljava/nio/ByteBuffer;IIJ)I" to ImmutableMethodReference(
                AUDIO_TAP, "writeByteBufferTs",
                listOf(AUDIO_TRACK, "Ljava/nio/ByteBuffer;", "I", "I", "J"), "I",
            ),
            "write([BII)I" to ImmutableMethodReference(
                AUDIO_TAP, "writeByteArray",
                listOf(AUDIO_TRACK, "[B", "I", "I"), "I",
            ),
            "write([BIII)I" to ImmutableMethodReference(
                AUDIO_TAP, "writeByteArrayMode",
                listOf(AUDIO_TRACK, "[B", "I", "I", "I"), "I",
            ),
            "write([FIII)I" to ImmutableMethodReference(
                AUDIO_TAP, "writeFloatArray",
                listOf(AUDIO_TRACK, "[F", "I", "I", "I"), "I",
            ),
            "flush()V" to ImmutableMethodReference(AUDIO_TAP, "flush", listOf(AUDIO_TRACK), "V"),
            "play()V" to ImmutableMethodReference(AUDIO_TAP, "play", listOf(AUDIO_TRACK), "V"),
            "pause()V" to ImmutableMethodReference(AUDIO_TAP, "pause", listOf(AUDIO_TRACK), "V"),
            "stop()V" to ImmutableMethodReference(AUDIO_TAP, "stop", listOf(AUDIO_TRACK), "V"),
            "release()V" to ImmutableMethodReference(AUDIO_TAP, "release", listOf(AUDIO_TRACK), "V"),
        )

        val setMetadataTarget = ImmutableMethodReference(
            PALETTE_TRACKER,
            "onSetMediaMetadata",
            listOf(MEDIA_SESSION, "Landroid/media/MediaMetadata;"),
            "V",
        )
        val setLargeIconBmpTarget = ImmutableMethodReference(
            PALETTE_TRACKER,
            "onSetLargeIcon",
            listOf(NOTIF_BUILDER, "Landroid/graphics/Bitmap;"),
            NOTIF_BUILDER,
        )
        val setLargeIconIconTarget = ImmutableMethodReference(
            PALETTE_TRACKER,
            "onSetLargeIconIcon",
            listOf(NOTIF_BUILDER, "Landroid/graphics/drawable/Icon;"),
            NOTIF_BUILDER,
        )

        var hookedAudioCalls = 0
        var hookedTabBar = 0

        classDefForEach { cls ->
            val type = cls.type
            if (type.startsWith("Lcv/nguoiquanli/nqlpatches/extension/soundcloud/") ||
                (type.startsWith("Landroid/") && !type.startsWith("Landroid/support/v4/media/")) ||
                type.startsWith("Ljava/") ||
                type.startsWith("Lkotlin/")
            ) {
                return@classDefForEach
            }

            val needsCallRewrite = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                        return@any false
                    }
                    val owner = ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass
                    owner == AUDIO_TRACK || owner == MEDIA_SESSION || owner == NOTIF_BUILDER
                } == true
            }

            val isBottomBar = type == "Lcom/soundcloud/android/ui/components/navigations/BottomTabBarRestyle;" ||
                type == "Lcom/soundcloud/android/ui/components/navigations/BottomTabBar;" ||
                type == "Lcom/soundcloud/android/ui/components/navigations/RailTabBar;"

            val isMediaPlaybackPkg = type.startsWith("Lcom/soundcloud/android/playback/")
            val hasMetadataMethod = isMediaPlaybackPkg && cls.methods.any { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.implementation != null &&
                    m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf(METADATA_COMPAT)
            }

            if (!needsCallRewrite && !isBottomBar && !hasMetadataMethod) {
                return@classDefForEach
            }

            val mutableCls = mutableClassDefBy(type)

            if (needsCallRewrite) {
                for (method in mutableCls.methods) {
                    val insns = method.implementation?.instructions?.toList() ?: continue
                    for (i in insns.lastIndex downTo 0) {
                        val insn = insns[i]
                        if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                            continue
                        }
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        val sig = "${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"

                        val staticTarget = when (ref.definingClass) {
                            AUDIO_TRACK -> trackTargets[sig]
                            MEDIA_SESSION -> if (sig == "setMetadata(Landroid/media/MediaMetadata;)V") setMetadataTarget else null
                            NOTIF_BUILDER -> when (sig) {
                                "setLargeIcon(Landroid/graphics/Bitmap;)$NOTIF_BUILDER" -> setLargeIconBmpTarget
                                "setLargeIcon(Landroid/graphics/drawable/Icon;)$NOTIF_BUILDER" -> setLargeIconIconTarget
                                else -> null
                            }
                            else -> null
                        } ?: continue

                        val replacement = when (insn.opcode) {
                            Opcode.INVOKE_VIRTUAL -> {
                                val ins = insn as FiveRegisterInstruction
                                BuilderInstruction35c(
                                    Opcode.INVOKE_STATIC,
                                    ins.registerCount,
                                    ins.registerC,
                                    ins.registerD,
                                    ins.registerE,
                                    ins.registerF,
                                    ins.registerG,
                                    staticTarget,
                                )
                            }
                            Opcode.INVOKE_VIRTUAL_RANGE -> {
                                val ins = insn as RegisterRangeInstruction
                                BuilderInstruction3rc(
                                    Opcode.INVOKE_STATIC_RANGE,
                                    ins.startRegister,
                                    ins.registerCount,
                                    staticTarget,
                                )
                            }
                            else -> null
                        }
                        if (replacement != null) {
                            method.replaceInstruction(i, replacement)
                            if (ref.definingClass == AUDIO_TRACK) hookedAudioCalls++
                        }
                    }
                }
            }

            if (isBottomBar) {
                mutableCls.methods.filter {
                    it.name == "<init>" &&
                        it.implementation != null &&
                        it.parameterTypes.map(CharSequence::toString) ==
                        listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I")
                }.forEach { ctor ->
                    ctor.addInstruction(0, "invoke-static {}, $ANALYZER->enable()V")
                    val retIndices = ctor.instructions.withIndex()
                        .filter { it.value.opcode == Opcode.RETURN_VOID }
                        .map { it.index }
                        .sortedDescending()
                    for (retIdx in retIndices) {
                        ctor.replaceInstruction(
                            retIdx,
                            "invoke-static/range { p0 .. p0 }, $STANDALONE_VIZ->attach(Landroid/view/View;)V",
                        )
                        ctor.addInstruction(retIdx + 1, "return-void")
                    }
                    hookedTabBar++
                }
            }

            if (hasMetadataMethod) {
                mutableCls.methods.filter {
                    !AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.implementation != null &&
                        it.returnType == "V" &&
                        it.parameterTypes.map(CharSequence::toString) == listOf(METADATA_COMPAT)
                }.forEach { m ->
                    m.addInstruction(0, "invoke-static/range { p1 .. p1 }, $PALETTE_TRACKER->onMediaMetadata(Ljava/lang/Object;)V")
                }
            }
        }

        if (hookedAudioCalls == 0) {
            throw PatchException("SoundCloud: no AudioTrack write/control call sites found")
        }
        if (hookedTabBar == 0) {
            throw PatchException("SoundCloud: BottomTabBar constructors not found for visualizer activation")
        }
    }
}