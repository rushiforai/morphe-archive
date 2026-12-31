package app.showshin.patches.chesscom.coach

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.smali.ExternalLabel
import app.showshin.patches.chesscom.shared.Constants
import app.showshin.patches.chesscom.shared.mutableStateFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val LEVY = "${Constants.EXTENSION_PACKAGE}/coach/LevyBlunder;"
private const val COMPOSER = "Landroidx/compose/runtime/a;"
private const val MODIFIER = "Landroidx/compose/ui/b;"

private val levyBlunderResourcePatch = patch(
    description = "Bundles the Levy blunder stare drawable.",
) {
    execute {
        val stream = object {}.javaClass.classLoader
            ?.getResourceAsStream("chesscom/coach/morphe_levy_blunder.png")
            ?: throw PatchException("morphe_levy_blunder.png is missing from patch resources")
        stream.use { input ->
            resourceFile("res/drawable/morphe_levy_blunder.png", false).apply {
                parentFile.mkdirs()
            }.outputStream().use { input.copyTo(it) }
        }
    }
}

/**
 * Hooks LayeredCoachAvatar so Coach Levy smoothly crossfades to the HD blunder stare on blunder
 * reactions ("shocked" / "angry") and smoothly fades back on any other trigger, while seating the
 * coach avatar flush against the chessboard on board screens.
 */
internal val levyBlunderCorePatch = bytecodePatch(
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(levyBlunderResourcePatch)

    execute {
        val stateFactory = mutableStateFactory()
            ?: throw PatchException("Compose mutableStateOf was not found")
        val createStateSmali = if (stateFactory.arguments == 1) {
            """
                const/4 v0, 0x0
                invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v0
                invoke-static { v0 }, ${stateFactory.call}
            """
        } else {
            """
                const/4 v0, 0x0
                invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v0
                const/4 v1, 0x0
                const/4 v2, 0x2
                const/4 v3, 0x0
                invoke-static { v0, v1, v2, v3 }, ${stateFactory.call}
            """
        }

        // Locate Compose Modifier.alpha (F, Modifier) -> Modifier (calls graphicsLayer when != 1f).
        var alphaRef: String? = null
        var alphaFloatFirst = true
        classDefForEach { classDef ->
            if (alphaRef != null) return@classDefForEach
            classDef.methods.forEach { method ->
                if (alphaRef != null || method.returnType != MODIFIER || method.parameterTypes.size != 2) return@forEach
                val p0 = method.parameterTypes[0].toString()
                val p1 = method.parameterTypes[1].toString()
                val floatFirst = p0 == "F" && p1 == MODIFIER
                val modFirst = p0 == MODIFIER && p1 == "F"
                if (!floatFirst && !modFirst) return@forEach
                val insns = method.implementation?.instructions ?: return@forEach
                var hasOneF = false
                var hasCmp = false
                var callsGraphicsLayer = false
                for (insn in insns) {
                    if (insn is NarrowLiteralInstruction && insn.narrowLiteral == 0x3f800000) hasOneF = true
                    if (insn.opcode == Opcode.CMPG_FLOAT || insn.opcode == Opcode.CMPL_FLOAT) hasCmp = true
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null && ref.definingClass.startsWith("Landroidx/compose/ui/graphics/") && ref.returnType == MODIFIER) {
                        callsGraphicsLayer = true
                    }
                }
                if (hasOneF && hasCmp && callsGraphicsLayer) {
                    alphaFloatFirst = floatFirst
                    alphaRef = "${classDef.type}->${method.name}($p0$p1)$MODIFIER"
                }
            }
        }
        val alphaCall = alphaRef ?: throw PatchException("Compose Modifier.alpha was not found")

        // Locate Compose OffsetElement and Modifier.offset(x, y) helper.
        val offsetElemType = classDefByOrNull { classDef ->
            classDef.methods.any { m ->
                m.name == "toString" && m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "OffsetModifierElement(x="
                } == true
            }
        }?.type ?: throw PatchException("Compose OffsetModifierElement was not found")

        var offsetRef: String? = null
        var offsetModFirst = false
        classDefForEach { classDef ->
            if (offsetRef != null) return@classDefForEach
            classDef.methods.forEach { method ->
                if (offsetRef != null || method.returnType != MODIFIER || method.parameterTypes.size != 3) return@forEach
                val ps = method.parameterTypes.map(CharSequence::toString)
                val ffm = ps == listOf("F", "F", MODIFIER)
                val mff = ps == listOf(MODIFIER, "F", "F")
                if (!ffm && !mff) return@forEach
                val instantiates = method.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.NEW_INSTANCE &&
                        ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type == offsetElemType
                } == true
                if (instantiates) {
                    offsetModFirst = mff
                    offsetRef = "${classDef.type}->${method.name}(${ps.joinToString("")})$MODIFIER"
                }
            }
        }
        val offsetCall = offsetRef ?: throw PatchException("Compose Modifier.offset(x, y) was not found")

        // 1. Hook LayeredCoachAvatar expression collector's emit() before ViewModelInstance.fireTrigger(String).
        val emitters = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            if (!classDef.type.contains("LayeredCoachAvatar")) return@classDefForEach
            classDef.methods.forEach { method ->
                if (method.name == "emit" && method.implementation?.instructions?.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.definingClass == "Lapp/rive/ViewModelInstance;" && ref.name == "fireTrigger"
                    } == true
                ) {
                    emitters += classDef to method
                }
            }
        }
        if (emitters.size != 1) {
            throw PatchException("Expected 1 LayeredCoachAvatar trigger emitter, found ${emitters.size}")
        }
        val (emitClass, emitMethod) = emitters.single()
        mutableClassDefBy(emitClass).methods.single {
            it.name == emitMethod.name && it.parameterTypes == emitMethod.parameterTypes
        }.apply {
            val castIdx = instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.CHECK_CAST &&
                    ((insn as? ReferenceInstruction)?.reference)?.toString() == "Ljava/lang/String;"
            }
            if (castIdx < 0) throw PatchException("No String check-cast in ${emitClass.type}->emit")
            val reg = getInstruction<OneRegisterInstruction>(castIdx).registerA
            addInstructions(
                castIdx + 1,
                "invoke-static/range { v$reg .. v$reg }, $LEVY->onTrigger(Ljava/lang/String;)V",
            )
        }

        // 2. Locate CoachAvatar(imageUrl=...) data class.
        val coachAvatarType = classDefByOrNull { classDef ->
            classDef.methods.any { m ->
                m.name == "toString" && m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "CoachAvatar(imageUrl="
                } == true
            }
        }?.type ?: throw PatchException("CoachAvatar class was not found")

        // 3. Hook static avatar Coil3 loader (palette/components/coach/*): replace imageUrl during overlay draw.
        val staticLoaders = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            if (!classDef.type.startsWith("Lcom/chess/palette/components/coach/")) return@classDefForEach
            classDef.methods.forEach { method ->
                val insns = method.implementation?.instructions ?: return@forEach
                val readsAvatarUrl = insns.any {
                    it.opcode == Opcode.IGET_OBJECT &&
                        ((it as? ReferenceInstruction)?.reference as? FieldReference)?.let { f ->
                            f.definingClass == coachAvatarType && f.type == "Ljava/lang/String;"
                        } == true
                }
                val callsCoil = insns.any {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)
                        ?.definingClass?.startsWith("Lcoil3/compose/") == true
                }
                if (readsAvatarUrl && callsCoil) staticLoaders += classDef to method
            }
        }
        if (staticLoaders.size != 1) {
            throw PatchException("Expected 1 static coach avatar loader, found ${staticLoaders.size}")
        }
        val (loaderClass, loaderMethod) = staticLoaders.single()
        val staticAvatarCall = "${loaderClass.type}->${loaderMethod.name}" +
            "(${loaderMethod.parameterTypes.joinToString("")})${loaderMethod.returnType}"

        mutableClassDefBy(loaderClass).methods.single {
            it.name == loaderMethod.name && it.parameterTypes == loaderMethod.parameterTypes
        }.apply {
            val urlReadIdx = instructions.indexOfFirst {
                it.opcode == Opcode.IGET_OBJECT &&
                    ((it as? ReferenceInstruction)?.reference as? FieldReference)?.let { f ->
                        f.definingClass == coachAvatarType && f.type == "Ljava/lang/String;"
                    } == true
            }
            if (urlReadIdx < 0) throw PatchException("No CoachAvatar url read in ${loaderClass.type}")
            val reg = getInstruction<TwoRegisterInstruction>(urlReadIdx).registerA
            addInstructions(
                urlReadIdx + 1,
                """
                    invoke-static/range { v$reg .. v$reg }, $LEVY->avatarData(Ljava/lang/String;)Ljava/lang/Object;
                    move-result-object v$reg
                """,
            )
        }

        // 4. Locate LayeredCoachAvatar BoxWithConstraints lambda (calls RiveKt.Rive) & its outer composer method.
        val boxLambdas = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            if (!classDef.type.startsWith("Lcom/chess/palette/components/coach/")) return@classDefForEach
            classDef.methods.forEach { method ->
                if (method.name == "invoke" && method.parameterTypes.size == 3 &&
                    method.implementation?.instructions?.any {
                        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.definingClass == "Lapp/rive/RiveKt;" && ref.name == "Rive"
                    } == true
                ) {
                    boxLambdas += classDef to method
                }
            }
        }
        if (boxLambdas.size != 1) {
            throw PatchException("Expected 1 LayeredCoachAvatar Rive lambda, found ${boxLambdas.size}")
        }
        val (boxClass, boxMethod) = boxLambdas.single()
        val avatarField = boxClass.fields.singleOrNull { it.type == coachAvatarType }
            ?: throw PatchException("No CoachAvatar field on ${boxClass.type}")
        val sizeFieldType = loaderMethod.parameterTypes[2].toString()
        val sizeField = boxClass.fields.singleOrNull { it.type == sizeFieldType }
            ?: throw PatchException("No size field ($sizeFieldType) on ${boxClass.type}")

        // 4a. Hook outer LayeredCoachAvatar composable (creates boxClass & calls BoxWithConstraints):
        //     apply vertical offset on board screens so Coach sits flush against the chessboard.
        val outerMethod = loaderClass.methods.singleOrNull { m ->
            m.implementation?.instructions?.any {
                it.opcode == Opcode.NEW_INSTANCE &&
                    ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == boxClass.type
            } == true
        } ?: throw PatchException("No outer LayeredCoachAvatar method in ${loaderClass.type}")

        mutableClassDefBy(loaderClass).methods.single {
            it.name == outerMethod.name && it.parameterTypes == outerMethod.parameterTypes
        }.apply {
            val newBoxIdx = instructions.indexOfFirst {
                it.opcode == Opcode.NEW_INSTANCE &&
                    ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == boxClass.type
            }
            val bwcIdx = instructions.withIndex().firstOrNull { (idx, insn) ->
                idx > newBoxIdx && insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.parameterTypes.size >= 6 &&
                            ref.parameterTypes[0].toString() == MODIFIER &&
                            ref.parameterTypes[3].toString() == "Landroidx/compose/runtime/internal/ComposableLambdaImpl;"
                    } == true
            }?.index ?: throw PatchException("No BoxWithConstraints call in ${loaderClass.type}->${outerMethod.name}")
            val modReg = getInstruction<RegisterRangeInstruction>(bwcIdx).startRegister
            val bwcInsn = getInstruction(bwcIdx)
            val invokeOffset = if (offsetModFirst) {
                "invoke-static { v$modReg, v2, v0 }, $offsetCall"
            } else {
                "invoke-static { v2, v0, v$modReg }, $offsetCall"
            }
            addInstructionsWithLabels(
                bwcIdx,
                """
                    invoke-static { }, $LEVY->avatarOffsetYDp()F
                    move-result v0
                    const/4 v2, 0x0
                    cmpl-float v3, v0, v2
                    if-lez v3, :morphe_no_avatar_offset
                    $invokeOffset
                    move-result-object v$modReg
                """,
                ExternalLabel("morphe_no_avatar_offset", bwcInsn),
            )
        }

        // 4b. Hook LayeredCoachAvatar BoxWithConstraints lambda (b.invoke):
        //     - bind Compose MutableState at entry
        //     - apply Modifier.alpha(LevyBlunder.riveAlpha) to RiveKt.Rive (keeping Rive always alive!)
        //     - draw smooth crossfading HD blunder overlay right after RiveKt.Rive when blunderAlpha > 0f
        mutableClassDefBy(boxClass).methods.single {
            it.name == boxMethod.name && it.parameterTypes == boxMethod.parameterTypes
        }.apply {
            val startGroupRef = instructions.firstNotNullOfOrNull { insn ->
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { ref ->
                    ref.definingClass == COMPOSER &&
                        ref.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                        ref.returnType == "V"
                }
            } ?: throw PatchException("No startReplaceGroup in ${boxClass.type}")
            val skipRef = instructions.lastOrNull { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass == COMPOSER && ref.parameterTypes.isEmpty() && ref.returnType == "V"
            }?.let { (it as ReferenceInstruction).reference as MethodReference }
            val endGroupRef = instructions.firstNotNullOfOrNull { insn ->
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { ref ->
                    ref.definingClass == COMPOSER &&
                        ref.parameterTypes.isEmpty() &&
                        ref.returnType == "V" &&
                        ref.name != skipRef?.name
                }
            } ?: throw PatchException("No endReplaceGroup in ${boxClass.type}")
            val startGroup = "$COMPOSER->${startGroupRef.name}(I)V"
            val endGroup = "$COMPOSER->${endGroupRef.name}()V"

            // Read fillMaxSize & palette avatar modifier from existing static avatar call in b.invoke.
            val staticCallIdx = instructions.indexOfFirst { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass == loaderClass.type && ref.name == loaderMethod.name
            }
            if (staticCallIdx < 0) throw PatchException("No static avatar call in ${boxClass.type}")

            val fillMaxSizeRef = (staticCallIdx - 1 downTo maxOf(0, staticCallIdx - 12)).firstNotNullOfOrNull { idx ->
                val ref = (instructions[idx] as? ReferenceInstruction)?.reference as? MethodReference
                ref?.takeIf {
                    it.returnType == MODIFIER && it.parameterTypes.size == 2 &&
                        (it.parameterTypes.map(CharSequence::toString) == listOf("F", MODIFIER) ||
                            it.parameterTypes.map(CharSequence::toString) == listOf(MODIFIER, "F"))
                }
            } ?: throw PatchException("No fillMaxSize call before static avatar in ${boxClass.type}")
            val fillFloatFirst = fillMaxSizeRef.parameterTypes[0].toString() == "F"
            val fillCall = "${fillMaxSizeRef.definingClass}->${fillMaxSizeRef.name}" +
                "(${fillMaxSizeRef.parameterTypes.joinToString("")})$MODIFIER"

            val paletteModRef = (staticCallIdx - 1 downTo maxOf(0, staticCallIdx - 8)).firstNotNullOfOrNull { idx ->
                val ref = (instructions[idx] as? ReferenceInstruction)?.reference as? MethodReference
                ref?.takeIf {
                    it.returnType == MODIFIER &&
                        it.parameterTypes.map(CharSequence::toString) == listOf(MODIFIER)
                }
            } ?: throw PatchException("No palette modifier call before static avatar in ${boxClass.type}")
            val paletteModCall = "${paletteModRef.definingClass}->${paletteModRef.name}($MODIFIER)$MODIFIER"

            // Locate RiveKt.Rive(...) and its Modifier builder call (requiredSize(FF, Modifier) -> move-result-object).
            val riveIdx = instructions.indexOfFirst { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Lapp/rive/RiveKt;" && ref.name == "Rive"
            }
            if (riveIdx < 0) throw PatchException("No RiveKt.Rive in ${boxClass.type}")
            val riveInsn = getInstruction<RegisterRangeInstruction>(riveIdx)
            val riveModReg = riveInsn.startRegister + 1
            val composerReg = riveInsn.startRegister + 13
            if (riveModReg >= 16 || composerReg >= 16) {
                throw PatchException("Unexpected high registers in Rive call: mod=v$riveModReg, composer=v$composerReg")
            }

            val riveModBuildIdx = (riveIdx - 1 downTo maxOf(0, riveIdx - 45)).firstOrNull { idx ->
                val ref = (instructions[idx] as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.returnType == MODIFIER &&
                    instructions[idx + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                    getInstruction<OneRegisterInstruction>(idx + 1).registerA == riveModReg
            } ?: throw PatchException("No Rive modifier builder before RiveKt.Rive in ${boxClass.type}")

            val invokeFill = if (fillFloatFirst) {
                "invoke-static { v3, v2 }, $fillCall"
            } else {
                "invoke-static { v2, v3 }, $fillCall"
            }
            val invokeOverlayAlpha = if (alphaFloatFirst) {
                "invoke-static { v1, v2 }, $alphaCall"
            } else {
                "invoke-static { v2, v1 }, $alphaCall"
            }
            val invokeRiveAlpha = if (alphaFloatFirst) {
                "invoke-static { v2, v$riveModReg }, $alphaCall"
            } else {
                "invoke-static { v$riveModReg, v2 }, $alphaCall"
            }

            // Bottom-up edits so earlier instruction indices remain valid:
            // Edit B (bottom): right after RiveKt.Rive(...), draw smooth crossfading HD blunder overlay when alpha > 0f.
            addInstructions(
                riveIdx + 1,
                """
                    const v1, 0x4c657679
                    invoke-interface { v$composerReg, v1 }, $startGroup
                    move-object/from16 v4, p0
                    iget-object v4, v4, ${boxClass.type}->${avatarField.name}:$coachAvatarType
                    invoke-static { v4 }, $LEVY->blunderAlpha(Ljava/lang/Object;)F
                    move-result v1
                    const/4 v2, 0x0
                    cmpl-float v3, v1, v2
                    if-lez v3, :morphe_no_blunder_overlay
                    sget-object v2, Landroidx/compose/ui/b${'$'}a;->a:Landroidx/compose/ui/b${'$'}a;
                    const/high16 v3, 0x3f800000
                    $invokeFill
                    move-result-object v2
                    invoke-static { v2 }, $paletteModCall
                    move-result-object v2
                    $invokeOverlayAlpha
                    move-result-object v2
                    move-object/from16 v5, p0
                    iget-object v5, v5, ${boxClass.type}->${sizeField.name}:$sizeFieldType
                    const/4 v6, 0x0
                    invoke-static { }, $LEVY->beginOverlay()V
                    invoke-static { v4, v2, v5, v$composerReg, v6 }, $staticAvatarCall
                    invoke-static { }, $LEVY->endOverlay()V
                    :morphe_no_blunder_overlay
                    invoke-interface { v$composerReg }, $endGroup
                """,
            )

            // Edit A: right after Rive modifier build, apply smooth riveAlpha(coachAvatar) to Rive's Modifier.
            addInstructions(
                riveModBuildIdx + 2,
                """
                    move-object/from16 v2, p0
                    iget-object v2, v2, ${boxClass.type}->${avatarField.name}:$coachAvatarType
                    invoke-static { v2 }, $LEVY->riveAlpha(Ljava/lang/Object;)F
                    move-result v2
                    $invokeRiveAlpha
                    move-result-object v$riveModReg
                """,
            )

            // Edit 0 (top): bind Compose state once before any local register is used.
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $LEVY->needsState()Z
                    move-result v0
                    if-eqz v0, :morphe_levy_state
                    $createStateSmali
                    move-result-object v0
                    invoke-static { v0 }, $LEVY->bind(Ljava/lang/Object;)V
                    :morphe_levy_state
                """,
            )
        }
    }
}
