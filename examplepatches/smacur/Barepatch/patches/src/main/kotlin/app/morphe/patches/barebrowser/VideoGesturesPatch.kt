package app.morphe.patches.barebrowser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val NINETY_DOUBLE_BITS = 0x4056800000000000L // 90.0
private const val THOUSAND_DOUBLE_BITS = 0x408f400000000000L // 1000.0

internal object PlayerOnScrollFingerprint : Fingerprint(
    name = "onScroll",
    returnType = "Z",
    parameters = listOf(
        "Landroid/view/MotionEvent;",
        "Landroid/view/MotionEvent;",
        "F",
        "F",
    ),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it is WideLiteralInstruction && it.wideLiteral == NINETY_DOUBLE_BITS
        } == true
    },
)

internal object VideoGesturesPlayerViewResolveFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("D"),
    strings = listOf("%d:%02d:%02d", "%d:%02d"),
)

@Suppress("unused")
val videoGesturesPatch = bytecodePatch(
    name = "Better video gestures",
    description = "Makes Bare Browser fullscreen player scrubbing 2x full-video range, ultra-responsive, and reveals the seekbar while scrubbing.",
    default = false,
) {
    execute {
        val fullVideoDoubleBits = java.lang.Double.doubleToRawLongBits(36000.0)

        // 1. Zwiększ zakres i czułość przewijania w onScroll (90s -> 36000s, 2x)
        val gestureClass = PlayerOnScrollFingerprint.classDef
        val onScrollMethod = PlayerOnScrollFingerprint.method
        val scrollInsns = onScrollMethod.instructions.toList()
        val ninetyIndex = scrollInsns.indexOfFirst {
            it is WideLiteralInstruction && it.wideLiteral == NINETY_DOUBLE_BITS
        }

        if (ninetyIndex != -1) {
            val ninetyReg = (scrollInsns[ninetyIndex] as OneRegisterInstruction).registerA
            onScrollMethod.replaceInstruction(
                ninetyIndex,
                "const-wide v$ninetyReg, 0x${fullVideoDoubleBits.toString(16)}L",
            )

            val moveResultIndex = (ninetyIndex + 1 until scrollInsns.size).firstOrNull {
                scrollInsns[it].opcode == Opcode.MOVE_RESULT_WIDE
            }

            if (moveResultIndex != null) {
                val resReg = (scrollInsns[moveResultIndex] as OneRegisterInstruction).registerA
                onScrollMethod.addInstructions(
                    moveResultIndex + 1,
                    """
                        add-double v$resReg, v$resReg, v$resReg
                    """.trimIndent(),
                )
            }
        }

        // 2. Znajdź widok odtwarzacza i metodę scrubowania (D)V z opóźnieniem 200ms
        val playerClass = VideoGesturesPlayerViewResolveFingerprint.classDef
        val playerType = playerClass.type
        val formatTimeMethod = VideoGesturesPlayerViewResolveFingerprint.method

        val scrubMethod = playerClass.methods.firstOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == "D" &&
                method.implementation?.instructions?.any { insn ->
                    (insn is WideLiteralInstruction && insn.wideLiteral == 200L) ||
                        (insn is NarrowLiteralInstruction && insn.narrowLiteral == 200)
                } == true
        } ?: error("VideoGestures: nie znaleziono scrubMethod (D)V w $playerType")

        scrubMethod.instructions.forEachIndexed { index, instruction ->
            if (instruction is WideLiteralInstruction && instruction.wideLiteral == 200L) {
                val register = (instruction as OneRegisterInstruction).registerA
                scrubMethod.replaceInstruction(
                    index,
                    "const-wide/16 v$register, 0x10",
                )
            }
        }

        // 3. Wykryj metodę pokazywania kontrolek (Z)V z onSingleTapConfirmed / onSingleTapUp (nigdy nie złapie kłódki)
        val handlerField = playerClass.fields.firstOrNull { it.type == "Landroid/os/Handler;" }
        val seekBarField = playerClass.fields.firstOrNull { it.type == "Landroid/widget/SeekBar;" }

        var showControlsMethodName: String? = null
        val tapMethods = gestureClass.methods.filter {
            it.name == "onSingleTapConfirmed" || it.name == "onSingleTapUp"
        }
        for (tapMethod in tapMethods) {
            val insns = tapMethod.implementation?.instructions ?: continue
            for (insn in insns) {
                if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass == playerType &&
                        ref.returnType == "V" &&
                        ref.parameterTypes.size == 1 &&
                        ref.parameterTypes[0].toString() == "Z"
                    ) {
                        showControlsMethodName = ref.name
                        break
                    }
                }
            }
            if (showControlsMethodName != null) break
        }

        val showControlsMethod = if (showControlsMethodName != null) {
            playerClass.methods.firstOrNull {
                it.name == showControlsMethodName &&
                    it.returnType == "V" &&
                    it.parameterTypes.size == 1 &&
                    it.parameterTypes[0].toString() == "Z"
            }
        } else {
            null
        }

        var controlsVisibleField: FieldReference? = null
        var hideControlsRunnableField: FieldReference? = null

        if (showControlsMethod != null) {
            val insns = showControlsMethod.implementation?.instructions?.toList() ?: emptyList()
            val regToField = mutableMapOf<Int, FieldReference>()
            for (insn in insns) {
                if (insn.opcode == Opcode.IPUT_BOOLEAN && controlsVisibleField == null) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    if (ref != null && ref.definingClass == playerType && ref.type == "Z") {
                        controlsVisibleField = ref
                    }
                } else if (insn.opcode == Opcode.IGET_OBJECT) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    val dest = (insn as? OneRegisterInstruction)?.registerA
                    if (dest != null) {
                        if (ref != null && ref.definingClass == playerType) {
                            regToField[dest] = ref
                        } else {
                            regToField.remove(dest)
                        }
                    }
                } else if (insn.opcode == Opcode.INVOKE_VIRTUAL && hideControlsRunnableField == null) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null && ref.definingClass == "Landroid/os/Handler;" && ref.name == "removeCallbacks") {
                        val argReg = when (insn) {
                            is FiveRegisterInstruction -> insn.registerD
                            is RegisterRangeInstruction -> insn.startRegister + 1
                            else -> -1
                        }
                        hideControlsRunnableField = regToField[argReg]
                    }
                } else if (insn.opcode.setsRegister() && insn is OneRegisterInstruction) {
                    regToField.remove(insn.registerA)
                }
            }
        }

        // Pole długości wideo (D) — używane w metodzie wywołującej setProgress ze stałą 1000.0
        var durationField: FieldReference? = null
        for (method in playerClass.methods) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            val hasThousand = insns.any { it is WideLiteralInstruction && it.wideLiteral == THOUSAND_DOUBLE_BITS }
            val hasSetProgress = insns.any { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setProgress"
            }
            if (!hasThousand || !hasSetProgress) continue

            for (insn in insns) {
                if (insn.opcode == Opcode.IGET_WIDE) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    if (ref != null && ref.definingClass == playerType && ref.type == "D") {
                        durationField = ref
                        break
                    }
                }
            }
            if (durationField != null) break
        }

        // Pole TextView aktualnego czasu — pierwszy TextView dostający wynik formatTimeMethod
        var currentTimeTextField: FieldReference? = null
        for (method in playerClass.methods) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            val regToTextViewField = mutableMapOf<Int, FieldReference>()
            var formattedTimeReg = -1
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode == Opcode.IGET_OBJECT) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    val dest = (insn as? OneRegisterInstruction)?.registerA
                    if (dest != null) {
                        if (ref != null && ref.definingClass == playerType && ref.type == "Landroid/widget/TextView;") {
                            regToTextViewField[dest] = ref
                        } else {
                            regToTextViewField.remove(dest)
                        }
                    }
                } else if (insn.opcode == Opcode.INVOKE_STATIC) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null &&
                        ref.definingClass == playerType &&
                        ref.name == formatTimeMethod.name &&
                        i + 1 < insns.size &&
                        insns[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT
                    ) {
                        formattedTimeReg = (insns[i + 1] as OneRegisterInstruction).registerA
                    }
                } else if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null && ref.definingClass == "Landroid/widget/TextView;" && ref.name == "setText") {
                        val tvReg = when (insn) {
                            is FiveRegisterInstruction -> insn.registerC
                            is RegisterRangeInstruction -> insn.startRegister
                            else -> -1
                        }
                        val textReg = when (insn) {
                            is FiveRegisterInstruction -> insn.registerD
                            is RegisterRangeInstruction -> insn.startRegister + 1
                            else -> -1
                        }
                        if (textReg == formattedTimeReg && regToTextViewField[tvReg] != null) {
                            currentTimeTextField = regToTextViewField[tvReg]
                            break
                        }
                    }
                } else if (insn.opcode.setsRegister() && insn is OneRegisterInstruction) {
                    regToTextViewField.remove(insn.registerA)
                    if (insn.registerA == formattedTimeReg) formattedTimeReg = -1
                }
            }
            if (currentTimeTextField != null) break
        }

        // 4. Zbuduj metodę pomocniczą showSeekbarForTime z wykrytych elementów
        val smaliBuilder = StringBuilder()

        if (showControlsMethod != null && controlsVisibleField != null) {
            smaliBuilder.appendLine(
                """
                    iget-boolean v0, p0, $playerType->${controlsVisibleField.name}:Z
                    if-nez v0, :keep_open
                    const/4 v0, 0x1
                    invoke-virtual { p0, v0 }, $playerType->${showControlsMethod.name}(Z)V
                    :keep_open
                """.trimIndent(),
            )
        }

        if (handlerField != null && hideControlsRunnableField != null) {
            smaliBuilder.appendLine(
                """
                    iget-object v0, p0, $playerType->${handlerField.name}:Landroid/os/Handler;
                    if-eqz v0, :update_text
                    iget-object v1, p0, $playerType->${hideControlsRunnableField.name}:${hideControlsRunnableField.type}
                    if-eqz v1, :update_text
                    invoke-virtual { v0, v1 }, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V
                    :update_text
                """.trimIndent(),
            )
        }

        if (currentTimeTextField != null) {
            smaliBuilder.appendLine(
                """
                    iget-object v0, p0, $playerType->${currentTimeTextField.name}:Landroid/widget/TextView;
                    if-eqz v0, :update_bar
                    invoke-static { p1, p2 }, $playerType->${formatTimeMethod.name}(D)Ljava/lang/String;
                    move-result-object v1
                    invoke-virtual { v0, v1 }, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
                    :update_bar
                """.trimIndent(),
            )
        }

        if (durationField != null && seekBarField != null) {
            smaliBuilder.appendLine(
                """
                    iget-wide v0, p0, $playerType->${durationField.name}:D
                    const-wide/16 v2, 0x0
                    cmpl-double v4, v0, v2
                    if-lez v4, :end
                    iget-object v4, p0, $playerType->${seekBarField.name}:Landroid/widget/SeekBar;
                    if-eqz v4, :end
                    const-wide v2, 0x408f400000000000L
                    mul-double v2, p1, v2
                    div-double v2, v2, v0
                    double-to-int v5, v2
                    invoke-virtual { v4, v5 }, Landroid/widget/ProgressBar;->setProgress(I)V
                """.trimIndent(),
            )
        }

        smaliBuilder.appendLine(":end")
        smaliBuilder.appendLine("return-void")

        val showSeekbarForTimeMethod = ImmutableMethod(
            playerType,
            "showSeekbarForTime",
            listOf(
                ImmutableMethodParameter(playerType, null, "player"),
                ImmutableMethodParameter("D", null, "time"),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(10, emptyList(), null, null),
        ).toMutable()

        showSeekbarForTimeMethod.addInstructions(0, smaliBuilder.toString().trimIndent())
        playerClass.methods.add(showSeekbarForTimeMethod)

        scrubMethod.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p2 }, $playerType->showSeekbarForTime(${playerType}D)V
            """.trimIndent(),
        )
    }
}
