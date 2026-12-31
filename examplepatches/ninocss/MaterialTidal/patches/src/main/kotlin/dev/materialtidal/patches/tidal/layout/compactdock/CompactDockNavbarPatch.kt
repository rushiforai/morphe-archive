package dev.materialtidal.patches.tidal.layout.compactdock

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.materialtidal.patches.shared.COMPACT_DOCK_CONTROLLER_CLASS
import dev.materialtidal.patches.shared.COMPATIBILITY_TIDAL
import dev.materialtidal.patches.shared.EXTENSION_PATH
import dev.materialtidal.patches.shared.MATERIAL_YOU_CONFIG_CLASS
import dev.materialtidal.patches.tidal.layout.navbar.expressiveNavbarPatch

private val COMPACT_DOCK_SENSITIVITY_CHOICES = mapOf(
    "Responsive" to 0,
    "Balanced (Recommended)" to 1,
    "Calm" to 2,
)

@Suppress("unused")
val compactDockNavbarPatch = patch(
    name = "Compact scrolling dock (Apple Music style)",
    description = "Moves the mini-player between the Menu and Search buttons when scrolling, returning with a spring animation and haptic feedback on scroll-up or Menu press.",
    default = true,
) {
    category("Navigation")
    compatibleWith(COMPATIBILITY_TIDAL)

    extendWith(EXTENSION_PATH)

    dependsOn(expressiveNavbarPatch)

    val hapticsOption by booleanOption(
        key = "compactDockHaptics",
        default = true,
        title = "Haptic feedback on dock morph",
        description = "Subtle haptic feedback when the mini-player docks between Menu and Search or returns.",
        required = true,
    )

    val sensitivityOption by intOption(
        key = "compactDockSensitivity",
        default = 1,
        values = COMPACT_DOCK_SENSITIVITY_CHOICES,
        title = "Scroll sensitivity",
        description = "Scroll distance required before switching between compact and expanded dock.",
        required = true,
    )

    execute {
        // 1. Mark patch installed and set defaults on MaterialYouConfig.
        val configClass = mutableClassDefBy(MATERIAL_YOU_CONFIG_CLASS)
        configClass.methods.single { it.name == "isCompactDockPatchInstalled" }
            .returnEarly(true)
        configClass.methods.single { it.name == "defaultCompactDockEnabled" }
            .returnEarly(true)
        configClass.methods.single { it.name == "defaultCompactDockHapticsEnabled" }
            .returnEarly(hapticsOption ?: true)
        configClass.methods.single { it.name == "defaultCompactDockSensitivity" }
            .returnEarly(sensitivityOption ?: 1)

        // 2. Hook Jetpack Compose vertical scroll deltas (Home, Explore, Search, Library, Dynamic Pages).
        ScrollingLogicPerformScrollFingerprint.matchSingle().method.let { m ->
            val postScrollIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/input/nestedscroll/NestedScrollDispatcher;" &&
                            it.name == "dispatchPostScroll-DzOQY0M"
                    } == true
            }
            if (postScrollIdx < 0) {
                throw PatchException(
                    "Could not find dispatchPostScroll-DzOQY0M in ${m.definingClass}.${m.name}"
                )
            }
            val callInsn = m.getInstruction(postScrollIdx) as RegisterRangeInstruction
            val startReg = callInsn.startRegister
            val thisReg = m.p0Register
            val consumedStart = startReg + 1
            val sourceReg = startReg + 5
            val liveRegs = (startReg..sourceReg).toSet() + setOf(0, 1, thisReg)
            val scratch = (0 until (m.implementation?.registerCount ?: 0))
                .filter { it !in liveRegs && it <= 15 }
                .take(2)
            if (scratch.size < 2) {
                throw PatchException(
                    "Could not find 2 scratch registers for compact dock hook in ${m.definingClass}.${m.name}"
                )
            }
            val rA = scratch[0]
            val rB = scratch[1]
            m.addInstructionsWithLabels(
                postScrollIdx,
                """
                    iget-object v$rA, v$thisReg, Landroidx/compose/foundation/gestures/ScrollingLogic;->orientation:Landroidx/compose/foundation/gestures/Orientation;
                    sget-object v$rB, Landroidx/compose/foundation/gestures/Orientation;->Vertical:Landroidx/compose/foundation/gestures/Orientation;
                    if-ne v$rA, v$rB, :mt_compact_skip_scroll
                    invoke-static/range { v$consumedStart .. v$sourceReg }, $COMPACT_DOCK_CONTROLLER_CLASS->onComposeVerticalScroll(JJI)V
                    :mt_compact_skip_scroll
                    nop
                """.trimIndent(),
            )
        }

        // 3. Hook RecyclerView scroll events (Playlists, Albums, Artists, My Tracks, Unified Search).
        RecyclerViewDispatchOnScrolledFingerprint.matchSingle().method.let { m ->
            val p0 = m.p0Register
            val p2 = p0 + 2
            m.addInstructions(
                0,
                "invoke-static/range { v$p0 .. v$p2 }, $COMPACT_DOCK_CONTROLLER_CLASS->onRecyclerViewScrolled(Ljava/lang/Object;II)V",
            )
        }

        // 4. Hook NestedScrollView scroll events.
        NestedScrollViewOnScrollChangedFingerprint.matchSingle().method.let { m ->
            val p0 = m.p0Register
            val p4 = p0 + 4
            m.addInstructions(
                0,
                "invoke-static/range { v$p0 .. v$p4 }, $COMPACT_DOCK_CONTROLLER_CLASS->onNestedScrollViewChanged(Ljava/lang/Object;IIII)V",
            )
        }
    }
}
