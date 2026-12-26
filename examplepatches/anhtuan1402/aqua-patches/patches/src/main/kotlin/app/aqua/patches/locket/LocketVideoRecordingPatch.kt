package app.aqua.patches.locket

import app.aqua.patches.shared.Constants.COMPATIBILITY_LOCKET
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.w3c.dom.Element

private val RECORDING_DURATION_REFERENCE = ImmutableMethodReference(
    LOCKET_RECORD_VIDEO,
    "effectiveRecordingDurationMs",
    listOf("J"),
    "J",
)

private fun MutableMethod.applyExtraRecordingDuration(register: Int) {
    val mutableImpl = implementation
        ?: throw PatchException("Recording duration site has no mutable implementation.")
    val body = instructions.toList()
    val superCallIndex = body.indices.firstOrNull { index ->
        (body[index] as? ReferenceInstruction)?.reference?.toString()
            ?.contains("-><init>(") == true
    } ?: throw PatchException("Could not locate super constructor call.")

    mutableImpl.addInstruction(
        superCallIndex + 1,
        BuilderInstruction11x(Opcode.MOVE_RESULT_WIDE, register),
    )
    mutableImpl.addInstruction(
        superCallIndex + 1,
        BuilderInstruction3rc(
            Opcode.INVOKE_STATIC_RANGE,
            register,
            2,
            RECORDING_DURATION_REFERENCE,
        ),
    )
}

@Suppress("unused")
val locketVideoRecordingPatch = patch(
    name = "60s video recording",
    description = "Unlocks video recording up to 60 seconds and safely guards RECORD_AUDIO permission.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    dependsOn(locketSettingsCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerLocketSetting("cameraPatchRegistered")

        // Enable video gates & extend video recording duration up to 60s
        LocketFeatureGatesFingerprint.matchSingle().method.apply {
            val retIdx = implementation?.instructions?.indexOfLast {
                it.opcode == Opcode.RETURN_OBJECT
            } ?: -1
            if (retIdx < 0) throw PatchException("Feature-gates builder has no object return.")
            val reg = (implementation!!.instructions[retIdx] as OneRegisterInstruction).registerA
            addInstruction(
                retIdx,
                """
                    invoke-static/range {v$reg .. v$reg}, $LOCKET_RECORD_VIDEO->enableVideoGates(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$reg
                """.trimIndent(),
            )
        }

        val captureStateInit = LocketCaptureStateInitFingerprint.matchSingle().method
        val captureRegs = captureStateInit.implementation?.registerCount
            ?: throw PatchException("CaptureState constructor has no body.")
        val captureWidths = captureStateInit.parameters.map {
            if (it.type == "J" || it.type == "D") 2 else 1
        }
        val durationReg = captureRegs - captureWidths.sum() - 1 +
            captureWidths.subList(0, captureWidths.lastIndex - 1).sum() + 1
        captureStateInit.applyExtraRecordingDuration(durationReg)

        var patchedBounds = 0
        for (match in LocketRecordingDurationCheckFingerprint.matchAll()) {
            val method = match.method
            val body = method.instructions.toList()
            val setsDuration = body.any { insn ->
                (insn as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Laf5;->z1(J)V") == true
            }
            if (!setsDuration) continue
            for (index in body.indices.reversed()) {
                val insn = body[index]
                val literal = when (insn) {
                    is NarrowLiteralInstruction -> insn.narrowLiteral.toLong()
                    is WideLiteralInstruction -> insn.wideLiteral
                    else -> null
                }
                if (literal == 10001L) {
                    val reg = (insn as OneRegisterInstruction).registerA
                    method.replaceInstruction(index, "const-wide v$reg, 0xea61")
                    patchedBounds++
                }
            }
        }
        if (patchedBounds == 0) {
            throw PatchException("Could not locate recording duration validation.")
        }

        val triggerMethod = LocketCaptureTriggerDurationCheckFingerprint.matchSingle().method
        val triggerBody = triggerMethod.instructions.toList()
        var patchedTrigger = false
        for (index in triggerBody.indices.reversed()) {
            val insn = triggerBody[index]
            val literal = when (insn) {
                is NarrowLiteralInstruction -> insn.narrowLiteral.toLong()
                is WideLiteralInstruction -> insn.wideLiteral
                else -> null
            }
            if (literal == 10001L) {
                val reg = (insn as OneRegisterInstruction).registerA
                triggerMethod.replaceInstruction(index, "const-wide v$reg, 0xea61")
                patchedTrigger = true
            }
        }
        if (!patchedTrigger) {
            throw PatchException("Could not locate capture trigger duration validation.")
        }

        val goldAccessInit = LocketGoldAccessInitFingerprint.matchSingle().method
        val paramRegs = goldAccessInit.implementation?.registerCount
            ?: throw PatchException("GoldAccess constructor has no body.")
        val goldWidths = goldAccessInit.parameters.map {
            if (it.type == "J" || it.type == "D") 2 else 1
        }
        val standardReg = paramRegs - goldWidths.sum() - 1 +
            goldWidths.subList(0, 4).sum() + 1
        val goldReg = standardReg + goldWidths[4]
        goldAccessInit.applyExtraRecordingDuration(standardReg)
        goldAccessInit.applyExtraRecordingDuration(goldReg)

        LocketGoldAccessFingerprint.matchSingle().method.apply {
            val retIdx = implementation?.instructions?.indexOfLast {
                it.opcode == Opcode.RETURN_OBJECT
            } ?: -1
            if (retIdx < 0) throw PatchException("GoldAccess builder has no object return.")
            val reg = (implementation!!.instructions[retIdx] as OneRegisterInstruction).registerA
            addInstruction(
                retIdx,
                """
                    invoke-static/range {v$reg .. v$reg}, $LOCKET_RECORD_VIDEO->extendDurations(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$reg
                """.trimIndent(),
            )
        }

        // Declare RECORD_AUDIO in AndroidManifest.xml and guard audio recording so Video mode never fails
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val nodes = root.getElementsByTagName("uses-permission")
            var hasAudio = false
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == "android.permission.RECORD_AUDIO") {
                    hasAudio = true
                    break
                }
            }
            if (!hasAudio) {
                val perm = manifest.createElement("uses-permission")
                perm.setAttribute("android:name", "android.permission.RECORD_AUDIO")
                root.appendChild(perm)
            }
        }

        run {
            val startMethod = LocketPendingRecordingStartFingerprint.matchSingle().method
            val body = startMethod.instructions.toList()
            val newIdx = body.indexOfFirst { insn ->
                insn.opcode == Opcode.NEW_INSTANCE &&
                    (insn as? ReferenceInstruction)?.reference?.toString() == "Ll61;"
            }
            if (newIdx >= 0) {
                val setIdx = (newIdx until minOf(body.size, newIdx + 16)).firstOrNull { idx ->
                    body[idx].opcode == Opcode.INVOKE_VIRTUAL &&
                        (body[idx] as? ReferenceInstruction)?.reference?.toString() ==
                        "Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V"
                }
                if (setIdx != null) {
                    val audioReg = (body[setIdx] as FiveRegisterInstruction).registerD
                    startMethod.addInstructions(
                        setIdx,
                        """
                            invoke-static {}, $LOCKET_RECORD_VIDEO->isAudioRecordingAllowed()Z
                            move-result v$audioReg
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}
