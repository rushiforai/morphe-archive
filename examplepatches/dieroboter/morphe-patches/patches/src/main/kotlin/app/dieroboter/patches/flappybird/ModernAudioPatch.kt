package app.dieroboter.patches.flappybird

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_FLAPPY_BIRD
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.value.ImmutableFloatEncodedValue
import com.android.tools.smali.dexlib2.immutable.value.ImmutableLongEncodedValue

/*
 * Modern audio behaviour for the sound effects:
 *  - the SoundPool is created with AudioAttributes USAGE_GAME / CONTENT_TYPE_SONIFICATION
 *    (the stock one uses the legacy stream-type constructor);
 *  - effects play at 40% while another app is actively playing media
 *    (music, podcasts, video);
 * The gain is re-checked at most every 500 ms.
 */

private const val M = SOUND_MANAGER

// SoundPool tagged as game sound effects. AudioAttributes/SoundPool.Builder
// are API 21; below that (the patched manifest declares minSdk 14) fall back
// to the stock legacy constructor instead of crashing at launch.
private val POOL = """
    sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
    const/16 v1, 0x15
    if-lt v0, v1, :legacy
    new-instance v0, Landroid/media/AudioAttributes${'$'}Builder;
    invoke-direct {v0}, Landroid/media/AudioAttributes${'$'}Builder;-><init>()V
    const/16 v1, 0xe
    invoke-virtual {v0, v1}, Landroid/media/AudioAttributes${'$'}Builder;->setUsage(I)Landroid/media/AudioAttributes${'$'}Builder;
    const/4 v1, 0x4
    invoke-virtual {v0, v1}, Landroid/media/AudioAttributes${'$'}Builder;->setContentType(I)Landroid/media/AudioAttributes${'$'}Builder;
    invoke-virtual {v0}, Landroid/media/AudioAttributes${'$'}Builder;->build()Landroid/media/AudioAttributes;
    move-result-object v0
    new-instance v1, Landroid/media/SoundPool${'$'}Builder;
    invoke-direct {v1}, Landroid/media/SoundPool${'$'}Builder;-><init>()V
    invoke-virtual {v1, p0}, Landroid/media/SoundPool${'$'}Builder;->setMaxStreams(I)Landroid/media/SoundPool${'$'}Builder;
    invoke-virtual {v1, v0}, Landroid/media/SoundPool${'$'}Builder;->setAudioAttributes(Landroid/media/AudioAttributes;)Landroid/media/SoundPool${'$'}Builder;
    invoke-virtual {v1}, Landroid/media/SoundPool${'$'}Builder;->build()Landroid/media/SoundPool;
    move-result-object v0
    return-object v0
    :legacy
    new-instance v0, Landroid/media/SoundPool;
    const/4 v1, 0x3
    const/4 v2, 0x0
    invoke-direct {v0, p0, v1, v2}, Landroid/media/SoundPool;-><init>(III)V
    return-object v0
"""

// Cached gain: recomputed when 500 ms or more have passed since the last check.
private val GAIN = """
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
    move-result-wide v0
    sget-wide v2, $M->fbxGainTime:J
    sub-long v2, v0, v2
    const-wide/16 v4, 0x1f4
    cmp-long v2, v2, v4
    if-ltz v2, :cached
    sput-wide v0, $M->fbxGainTime:J
    invoke-static {}, $M->fbxComputeGain()F
    move-result v0
    sput v0, $M->fbxGain:F
    return v0
    :cached
    sget v0, $M->fbxGain:F
    return v0
"""

// 0.4 while another app actively plays media; else 1. The list from
// getActivePlaybackConfigurations() is already filtered to active players by
// the system server for non-system apps, so no per-config state check is
// needed (AudioPlaybackConfiguration.isActive() is not public API).
private val COMPUTE = """
    const/high16 v3, 0x3f800000
    sget-object v0, $M->fbxContext:Landroid/content/Context;
    if-eqz v0, :done
    const-string v1, "audio"
    invoke-virtual {v0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Landroid/media/AudioManager;
    if-eqz v0, :done
    sget v1, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
    const/16 v2, 0x1a
    if-lt v1, v2, :done
    invoke-virtual {v0}, Landroid/media/AudioManager;->getActivePlaybackConfigurations()Ljava/util/List;
    move-result-object v0
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;
    move-result-object v0
    :loop
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z
    move-result v1
    if-eqz v1, :done
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;
    move-result-object v1
    check-cast v1, Landroid/media/AudioPlaybackConfiguration;
    invoke-virtual {v1}, Landroid/media/AudioPlaybackConfiguration;->getAudioAttributes()Landroid/media/AudioAttributes;
    move-result-object v1
    invoke-virtual {v1}, Landroid/media/AudioAttributes;->getUsage()I
    move-result v1
    const/4 v2, 0x1
    if-ne v1, v2, :loop
    const v3, 0x3ecccccd
    :done
    return v3
"""

private val SCALE = """
    invoke-static {}, $M->fbxGain()F
    move-result v0
    mul-float/2addr v0, p0
    return v0
"""

// SoundPool.play with both volumes scaled. Scaling inside the helper
// leaves the caller's registers untouched, so no liveness question about
// the volume registers after the call.
private val PLAY = """
    invoke-static {p2}, $M->fbxScale(F)F
    move-result p2
    invoke-static {p3}, $M->fbxScale(F)F
    move-result p3
    invoke-virtual/range {p0 .. p6}, Landroid/media/SoundPool;->play(IFFIIF)I
    move-result p0
    return p0
"""

@Suppress("unused")
val modernAudioPatch = bytecodePatch(
    name = "Modern audio behavior",
    description = "Tags the sound effects as game audio and plays them at " +
        "40% while another app is playing media.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FLAPPY_BIRD)

    execute {
        mutableClassDefBy(M).apply {
            addStaticField("fbxContext", "Landroid/content/Context;")
            addStaticField("fbxGainTime", "J", ImmutableLongEncodedValue(-1000L))
            addStaticField("fbxGain", "F", ImmutableFloatEncodedValue(1f))
            addSmaliMethod("fbxPool", listOf("I"), "Landroid/media/SoundPool;", 3, POOL)
            addSmaliMethod("fbxGain", emptyList(), "F", 6, GAIN)
            addSmaliMethod("fbxComputeGain", emptyList(), "F", 5, COMPUTE)
            addSmaliMethod("fbxScale", listOf("F"), "F", 1, SCALE)
            addSmaliMethod(
                "fbxPlay",
                listOf("Landroid/media/SoundPool;", "I", "F", "F", "I", "I", "F"),
                "I", 0, PLAY,
            )

            // Constructor: replace the legacy SoundPool(maxStreams, STREAM_MUSIC, 0) with the tagged one.
            requireMethod("<init>", "I").apply {
                // The replacement below encodes p1 in 4 bits; p1 is the
                // last parameter register of this instance constructor.
                if (AccessFlags.STATIC.isSet(accessFlags) ||
                    implementation!!.registerCount - 1 > 15
                ) {
                    throw PatchException("Unexpected SoundManager.<init> register layout")
                }
                val ctor = requireFirstIndex {
                    it.opcode == Opcode.INVOKE_DIRECT && it.refString() == "Landroid/media/SoundPool;-><init>(III)V"
                }
                val created = requireFirstIndex {
                    it.opcode == Opcode.NEW_INSTANCE && it.refString() == "Landroid/media/SoundPool;"
                }
                val reg = getInstruction<com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction>(created).registerA
                if (ctor != created + 3) throw PatchException("Unexpected SoundPool construction shape")
                // The two slots between new-instance and <init> must be the
                // const loads of the legacy (maxStreams, 3, 0) arguments;
                // anything else means the shape changed and overwriting
                // them could corrupt a live register.
                val constRegisters = listOf(created + 1, created + 2).map { slot ->
                    val instruction = implementation!!.instructions[slot]
                    if (instruction.opcode != Opcode.CONST_4 &&
                        instruction.opcode != Opcode.CONST_16
                    ) {
                        throw PatchException(
                            "Unexpected SoundPool argument load at $slot: ${instruction.opcode}"
                        )
                    }
                    (instruction as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
                }
                // The slots must be the legacy STREAM_MUSIC (3) and
                // srcQuality (0) loads feeding the constructor's last two
                // operands; anything else is a different construction.
                val ctorInsn = implementation!!.instructions[ctor]
                val literals = listOf(created + 1, created + 2).map { slot ->
                    (implementation!!.instructions[slot] as? NarrowLiteralInstruction)
                        ?.narrowLiteral
                }
                if (ctorInsn !is FiveRegisterInstruction ||
                    ctorInsn.registerCount != 4 ||
                    ctorInsn.registerC != reg ||
                    ctorInsn.registerD != implementation!!.registerCount - 1 ||
                    literals != listOf(3, 0) ||
                    constRegisters[0] != ctorInsn.registerE ||
                    constRegisters[1] != ctorInsn.registerF
                ) {
                    throw PatchException("Unexpected SoundPool argument shape in SoundManager.<init>")
                }
                // No branch or handler may land inside the rewritten
                // block (a jump onto move-result-object would not
                // verify), and no backward branch may loop across it:
                // the const loads are nopped, so a later iteration
                // reading those registers before the block would see
                // stale values.
                val branchEdges = mutableListOf<Pair<Int, Int>>()
                implementation!!.instructions.forEachIndexed { index, insn ->
                    if (insn is BuilderOffsetInstruction) {
                        val target = insn.target.location.instruction
                        if (target is BuilderSwitchPayload) {
                            target.switchElements.forEach { element ->
                                branchEdges += index to element.target.location.index
                            }
                        } else if (insn.opcode != Opcode.FILL_ARRAY_DATA) {
                            branchEdges += index to insn.target.location.index
                        }
                    }
                }
                val handlerMerges = implementation!!.tryBlocks.any { block ->
                    block.exceptionHandlers.any { handler ->
                        handler.handler.location.index in created + 1..ctor
                    }
                }
                if (handlerMerges || branchEdges.any { (from, target) ->
                        target in created + 1..ctor ||
                            (from > ctor && target <= ctor)
                    }
                ) {
                    throw PatchException(
                        "Control flow around SoundPool construction in SoundManager.<init>"
                    )
                }
                // Those registers are overwritten/nopped below; neither may
                // be mentioned again in the constructor. Conservative scan:
                // any later mention fails the patch loudly.
                val instructions = implementation!!.instructions
                for (index in ctor + 1 until instructions.size) {
                    val instruction = instructions[index]
                    // Most-specific first: ThreeRegisterInstruction extends
                    // TwoRegisterInstruction extends OneRegisterInstruction.
                    // Wide (long/double) operands occupy a register pair, so
                    // the high half counts as mentioned too: setsWideRegister
                    // covers the destination, the opcode name the sources
                    // (move-wide, aget-wide, add-long, cmp-double, ...).
                    val wide = instruction.opcode.setsWideRegister() ||
                        instruction.opcode.name.contains("WIDE") ||
                        instruction.opcode.name.contains("LONG") ||
                        instruction.opcode.name.contains("DOUBLE")
                    fun withWideHighHalves(registers: List<Int>) =
                        if (wide) registers + registers.map { it + 1 } else registers
                    val mentioned = when (instruction) {
                        is com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction ->
                            withWideHighHalves(
                                listOf(
                                    instruction.registerA, instruction.registerB,
                                    instruction.registerC
                                )
                            )
                        is com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction ->
                            withWideHighHalves(
                                listOf(instruction.registerA, instruction.registerB)
                            )
                        is com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction ->
                            withWideHighHalves(listOf(instruction.registerA))
                        is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction ->
                            listOf(
                                instruction.registerC, instruction.registerD,
                                instruction.registerE, instruction.registerF,
                                instruction.registerG
                            ).take(instruction.registerCount)
                        is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction ->
                            (instruction.startRegister until
                                instruction.startRegister + instruction.registerCount).toList()
                        else -> emptyList()
                    }
                    if (mentioned.any { it in constRegisters }) {
                        throw PatchException(
                            "SoundPool argument register read after construction at $index"
                        )
                    }
                }
                // Keep the instruction count: new-instance -> static call,
                // first const slot -> move-result, second const and <init> -> nop.
                replaceInstruction(created, "invoke-static {p1}, $M->fbxPool(I)Landroid/media/SoundPool;")
                replaceInstruction(created + 1, "move-result-object v$reg")
                replaceInstruction(created + 2, "nop")
                replaceInstruction(ctor, "nop")
            }
        }

        // Route SoundPool.play through the scaling helper. Replace-in-place
        // with the same register range, so any branch label targeting play
        // lands on the helper call and caller registers stay untouched.
        mutableClassDefBy(SOUND).requireMethod("d").apply {
            val play = requireFirstIndex { it.refString() == "Landroid/media/SoundPool;->play(IFFIIF)I" }
            if (implementation!!.instructions[play].opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                throw PatchException("SoundPool.play is not a range invoke")
            }
            val range = getInstruction<RegisterRangeInstruction>(play)
            if (range.registerCount != 7) {
                throw PatchException(
                    "SoundPool.play range has ${range.registerCount} registers, expected 7"
                )
            }
            replaceInstruction(
                play,
                "invoke-static/range " +
                    "{v${range.startRegister} .. v${range.startRegister + range.registerCount - 1}}, " +
                    "$M->fbxPlay(Landroid/media/SoundPool;IFFIIF)I",
            )
        }

        // The gain check needs a Context.
        GameActivityOnCreateFingerprint.method.apply {
            val paramRegisters = parameterTypes.sumOf {
                if (it.toString() == "J" || it.toString() == "D") 2 else 1
            } + 1
            if (implementation!!.registerCount - paramRegisters < 1) {
                throw PatchException("GameActivity.onCreate has insufficient local scratch registers")
            }
            // The hook below encodes p0 in 4 bits; p0 is the first
            // parameter register.
            if (AccessFlags.STATIC.isSet(accessFlags) ||
                implementation!!.registerCount - paramRegisters > 15
            ) {
                throw PatchException("Unexpected GameActivity.onCreate register layout")
            }
            val superCall = requireFirstIndex {
                it.opcode == Opcode.INVOKE_SUPER && it.refString()?.endsWith("->onCreate(Landroid/os/Bundle;)V") == true
            }
            // The hook writes v0; it must be dead after the super
            // call on every path, without relying on another patch
            // overwriting it first.
            requireRegisterDeadOnAllPaths(0, superCall + 1, "GameActivity.onCreate")
            addInstructions(
                superCall + 1,
                """
                    invoke-virtual {p0}, $GAME_ACTIVITY->getApplicationContext()Landroid/content/Context;
                    move-result-object v0
                    sput-object v0, $M->fbxContext:Landroid/content/Context;
                """,
            )
        }
    }
}
