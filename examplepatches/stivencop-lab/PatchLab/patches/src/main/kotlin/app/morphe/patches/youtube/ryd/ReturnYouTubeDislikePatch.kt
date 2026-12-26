package app.morphe.patches.youtube.ryd

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.ads.ConversionContextRootTemplateFingerprint
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.patches.youtube.settings.registerInstalledPatchKey
import app.morphe.patches.youtube.sponsorblock.LocalDirectorBroadcastProgressFingerprint
import app.morphe.util.addCatchAllToMoveException
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import app.morphe.util.localRegisterCount
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val RYD_ENGINE_DESCRIPTOR = "Lapp/patchlab/youtube/ryd/RydEngine;"
private const val COMPONENT_HOST_DESCRIPTOR = "Lcom/facebook/litho/ComponentHost;"
private const val YOGA_NATIVE_DESCRIPTOR = "Lcom/facebook/yoga/YogaNative;"
private const val YOGA_NODE_JNI_BASE_DESCRIPTOR = "Lcom/facebook/yoga/YogaNodeJNIBase;"

/**
 * Litho TextComponentSpec CharSequence builder (e.g. Lwhl;->k in YouTube 21.49.124).
 */
internal object TextComponentSpecBuildCharSequenceFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/CharSequence;",
    strings = listOf("TextComponentSpec: No converter for extension."),
    custom = { method, _ ->
        method.parameterTypes.size >= 10 &&
            method.parameterTypes[0].startsWith("L") &&
            method.parameterTypes[1] == "Landroid/content/Context;"
    },
)

/**
 * Litho RollingNumber component converter (e.g. Lalfq;->a in YouTube 21.49.124).
 * Formats the native Like button counter directly inside YouTube's segmented Like/Dislike pill.
 */
internal object RollingNumberConverterFingerprint : Fingerprint(
    strings = listOf(
        "RollingNumberType required properties missing! Need updatedCount, fontName, color and fontSize. Properties missing: ",
    ),
)

/**
 * Litho ComponentHost.setContentDescription(CharSequence) — attaches inline Dislike count
 * overlay directly to the native Dislike button host view (zero extra bars or cards).
 */
internal object ComponentHostSetContentDescriptionFingerprint : Fingerprint(
    definingClass = COMPONENT_HOST_DESCRIPTOR,
    name = "setContentDescription",
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;"),
)

/**
 * YogaNodeJNIBase width setter calling YogaNative.jni_YGNodeStyleSetWidthJNI(JF)V.
 * Adds clean right/end margin to the native Dislike icon inside the segmented Like/Dislike pill
 * so the dislike number renders right next to the thumbs-down icon inside YouTube's own pill.
 */
internal object YogaSetWidthFingerprint : Fingerprint(
    definingClass = YOGA_NODE_JNI_BASE_DESCRIPTOR,
    returnType = "V",
    parameters = listOf("F"),
    filters = listOf(
        methodCall(
            definingClass = YOGA_NATIVE_DESCRIPTOR,
            name = "jni_YGNodeStyleSetWidthJNI",
        ),
    ),
)

@Suppress("unused")
val returnYouTubeDislikePatch = patch(
    name = "Return YouTube Dislike — Advanced Counters",
    description = "Displays full or abbreviated like counts and estimated dislike counts directly inside " +
        "YouTube's native Like/Dislike buttons, powered by Return YouTube Dislike " +
        "(https://returnyoutubedislikeapi.com). Updates automatically on video change with local caching, " +
        "rate-limit backoff, and zero Google account telemetry.",
    default = true,
) {
    category("Ratings")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        registerInstalledPatchKey("ryd")

        // 1. Hook LocalDirector.broadcastCurrentProgress so RYD fetches & updates whenever active videoId changes.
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
            } ?: throw PatchException("Could not find active videoId getter on ${cls.type} for RYD")

            val helperName = "patchlab_notifyRydVideo"
            if (cls.methods.none { it.name == helperName }) {
                cls.methods.add(
                    ImmutableMethod(
                        cls.type,
                        helperName,
                        emptyList(),
                        "V",
                        AccessFlags.PRIVATE.value,
                        null,
                        null,
                        MutableMethodImplementation(3),
                    ).toMutable().apply {
                        addInstructionsWithLabels(
                            0,
                            """
                                :try_start
                                invoke-virtual { p0 }, ${cls.type}->${videoIdMethod.name}()Ljava/lang/String;
                                move-result-object v0
                                if-eqz v0, :done
                                invoke-static { v0 }, $RYD_ENGINE_DESCRIPTOR->onVideoChanged(Ljava/lang/String;)V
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

            progressMethod.addInstructions(
                0,
                "invoke-direct/range { p0 .. p0 }, ${cls.type}->$helperName()V",
            )
        }

        // Resolve ConversionContext path StringBuilder & optional rootTemplate String field once.
        var resolvedCtxType: String? = null
        var resolvedPathField: FieldReference? = null
        var resolvedRootField: FieldReference? = null

        fun resolveConversionContextFields(ctxType: String): Pair<FieldReference, FieldReference?>? {
            if (resolvedCtxType == ctxType && resolvedPathField != null) {
                return resolvedPathField!! to resolvedRootField
            }
            val ctxClass = classDefByOrNull(ctxType) ?: return null
            val pathField = ctxClass.fields.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/StringBuilder;"
            } ?: return null

            val rootField = ConversionContextRootTemplateFingerprint.methodOrNull?.let { tm ->
                runCatching {
                    val tmInsns = tm.instructions.toList()
                    val rootIdx = tm.indexOfFirstStringInstructionOrThrow(":rooteml=")
                    tmInsns.drop(rootIdx + 1).firstOrNull { insn ->
                        insn.opcode == Opcode.IGET_OBJECT &&
                            insn.getReference<FieldReference>()?.definingClass == ctxType &&
                            insn.getReference<FieldReference>()?.type == "Ljava/lang/String;"
                    }?.getReference<FieldReference>()
                }.getOrNull()
            }

            resolvedCtxType = ctxType
            resolvedPathField = pathField
            resolvedRootField = rootField
            return pathField to rootField
        }

        // 2. Hook Litho TextComponentSpec CharSequence creation for text-based Dislike / Like buttons.
        TextComponentSpecBuildCharSequenceFingerprint.methodOrNull?.let { textMethod ->
            val textCls = TextComponentSpecBuildCharSequenceFingerprint.classDef
            val ctxType = textMethod.parameterTypes[0].toString()
            val ctxFields = resolveConversionContextFields(ctxType)
            if (ctxFields != null) {
                val (pathField, rootField) = ctxFields
                val locals = textMethod.localRegisterCount()
                val p0Unmodified = textMethod.instructions.none { insn ->
                    if (!insn.opcode.setsRegister()) return@none false
                    val written = (insn as? OneRegisterInstruction)?.registerA ?: return@none false
                    written == locals || (insn.opcode.setsWideRegister() && written + 1 == locals)
                }

                if (p0Unmodified && locals >= 2) {
                    val helperName = "patchlab_onLithoText"
                    val rootReadSmali = if (rootField != null) {
                        "iget-object v1, p0, $ctxType->${rootField.name}:Ljava/lang/String;"
                    } else {
                        "const/4 v1, 0x0"
                    }

                    if (textCls.methods.none { it.name == helperName }) {
                        textCls.methods.add(
                            ImmutableMethod(
                                textCls.type,
                                helperName,
                                listOf(
                                    ImmutableMethodParameter(ctxType, null, null),
                                    ImmutableMethodParameter("Ljava/lang/CharSequence;", null, null),
                                ),
                                "Ljava/lang/CharSequence;",
                                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                                null,
                                null,
                                MutableMethodImplementation(5),
                            ).toMutable().apply {
                                addInstructionsWithLabels(
                                    0,
                                    """
                                        :try_start
                                        if-eqz p0, :pass
                                        iget-object v0, p0, $ctxType->${pathField.name}:Ljava/lang/StringBuilder;
                                        $rootReadSmali
                                        invoke-static { v0, v1, p1 }, $RYD_ENGINE_DESCRIPTOR->onLithoTextLoaded(Ljava/lang/StringBuilder;Ljava/lang/String;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                                        move-result-object v0
                                        if-eqz v0, :pass
                                        return-object v0
                                        :catch_all
                                        move-exception v0
                                        :pass
                                        return-object p1
                                    """.trimIndent(),
                                )
                                addCatchAllToMoveException()
                            },
                        )
                    }

                    val retInsns = textMethod.instructions.withIndex()
                        .filter { (_, insn) -> insn.opcode == Opcode.RETURN_OBJECT }
                        .asReversed()
                    for ((retIdx, retInsn) in retInsns) {
                        val retReg = (retInsn as OneRegisterInstruction).registerA
                        val hook = when {
                            retReg == 0 -> """
                                move-object/from16 v1, p0
                                invoke-static { v1, v0 }, ${textCls.type}->$helperName(${ctxType}Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                                move-result-object v0
                            """.trimIndent()
                            retReg < 16 -> """
                                move-object/from16 v0, p0
                                invoke-static { v0, v$retReg }, ${textCls.type}->$helperName(${ctxType}Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                                move-result-object v$retReg
                            """.trimIndent()
                            else -> """
                                move-object/from16 v0, p0
                                move-object/from16 v1, v$retReg
                                invoke-static { v0, v1 }, ${textCls.type}->$helperName(${ctxType}Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                                move-result-object v0
                                move-object/from16 v$retReg, v0
                            """.trimIndent()
                        }
                        textMethod.addInstructionsAtControlFlowLabel(retIdx, hook)
                    }
                }
            }
        }

        // 3. Hook Litho RollingNumber converter for native Like counts inside segmented_like_dislike_button.
        RollingNumberConverterFingerprint.methodOrNull?.let { rnMethod ->
            val rnCls = RollingNumberConverterFingerprint.classDef
            val ctxType = resolvedCtxType ?: rnMethod.parameterTypes.firstOrNull { pt ->
                val c = classDefByOrNull(pt.toString())
                c?.fields?.any { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/StringBuilder;" } == true
            }?.toString()

            val ctxParamPos = if (ctxType != null) {
                rnMethod.parameterTypes.indexOfFirst { it.toString() == ctxType }
            } else -1

            if (ctxType != null && ctxParamPos >= 0) {
                val ctxFields = resolveConversionContextFields(ctxType)
                val ctxPName = "p${ctxParamPos + 1}"
                val ctxRegNum = rnMethod.localRegisterCount() + 1 + ctxParamPos
                val ctxUnmodified = rnMethod.instructions.none { insn ->
                    if (!insn.opcode.setsRegister()) return@none false
                    val written = (insn as? OneRegisterInstruction)?.registerA ?: return@none false
                    written == ctxRegNum || (insn.opcode.setsWideRegister() && written + 1 == ctxRegNum)
                }

                val insnList = rnMethod.instructions.toList()
                val stringFieldsOnComponent = insnList.mapNotNull { insn ->
                    if (insn.opcode == Opcode.IPUT_OBJECT) {
                        insn.getReference<FieldReference>()?.takeIf { it.type == "Ljava/lang/String;" }
                    } else null
                }
                val updatedCountField = stringFieldsOnComponent.firstOrNull()
                val componentType = updatedCountField?.definingClass
                val previousCountField = if (componentType != null) {
                    stringFieldsOnComponent.drop(1).firstOrNull { it.definingClass == componentType }
                } else null

                val boolFieldsOnComponent = if (componentType != null) {
                    insnList.mapNotNull { insn ->
                        if (insn.opcode == Opcode.IPUT_BOOLEAN) {
                            insn.getReference<FieldReference>()?.takeIf { it.definingClass == componentType }
                        } else null
                    }
                } else emptyList()
                // In RollingNumber converter (`Lalfq;->a`), 1st boolean is `shouldAnimate` and 2nd is `allowWrapTwoLines`.
                val allowWrapField = if (boolFieldsOnComponent.size >= 2) boolFieldsOnComponent[1] else null

                val comparableValueField = if (componentType != null) {
                    insnList.firstOrNull { insn ->
                        insn.opcode == Opcode.IPUT_OBJECT &&
                            insn.getReference<FieldReference>()?.definingClass == componentType &&
                            insn.getReference<FieldReference>()?.type == "Ljava/lang/Long;"
                    }?.getReference<FieldReference>()
                } else null

                val builderComponentField = if (componentType != null) {
                    insnList.firstOrNull { insn ->
                        insn.opcode == Opcode.IGET_OBJECT &&
                            insn.getReference<FieldReference>()?.type == componentType
                    }?.getReference<FieldReference>()
                } else null

                if (ctxFields != null && ctxUnmodified && updatedCountField != null &&
                    componentType != null && builderComponentField != null && rnMethod.localRegisterCount() >= 3
                ) {
                    val (pathField, rootField) = ctxFields
                    val helperName = "patchlab_onRollingNumber"
                    val rootReadSmali = if (rootField != null) {
                        "iget-object v1, p0, $ctxType->${rootField.name}:Ljava/lang/String;"
                    } else {
                        "const/4 v1, 0x0"
                    }
                    val longReadSmali = if (comparableValueField != null) {
                        "iget-object v3, p1, $componentType->${comparableValueField.name}:Ljava/lang/Long;"
                    } else {
                        "const/4 v3, 0x0"
                    }
                    val clearPrevSmali = if (previousCountField != null) {
                        """
                            const-string v1, ""
                            iput-object v1, p1, $componentType->${previousCountField.name}:Ljava/lang/String;
                        """.trimIndent()
                    } else {
                        ""
                    }
                    val disableWrapSmali = if (allowWrapField != null) {
                        """
                            const/4 v1, 0x0
                            iput-boolean v1, p1, $componentType->${allowWrapField.name}:Z
                        """.trimIndent()
                    } else {
                        ""
                    }

                    if (rnCls.methods.none { it.name == helperName }) {
                        rnCls.methods.add(
                            ImmutableMethod(
                                rnCls.type,
                                helperName,
                                listOf(
                                    ImmutableMethodParameter(ctxType, null, null),
                                    ImmutableMethodParameter(componentType, null, null),
                                ),
                                "V",
                                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                                null,
                                null,
                                MutableMethodImplementation(6),
                            ).toMutable().apply {
                                addInstructionsWithLabels(
                                    0,
                                    """
                                        :try_start
                                        if-eqz p0, :done
                                        if-eqz p1, :done
                                        iget-object v0, p0, $ctxType->${pathField.name}:Ljava/lang/StringBuilder;
                                        $rootReadSmali
                                        iget-object v2, p1, $componentType->${updatedCountField.name}:Ljava/lang/String;
                                        $longReadSmali
                                        invoke-static { v0, v1, v2, v3 }, $RYD_ENGINE_DESCRIPTOR->onRollingNumberLoaded(Ljava/lang/StringBuilder;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Long;)Ljava/lang/String;
                                        move-result-object v0
                                        if-eqz v0, :done
                                        iput-object v0, p1, $componentType->${updatedCountField.name}:Ljava/lang/String;
                                        $clearPrevSmali
                                        $disableWrapSmali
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

                    val retInsns = rnMethod.instructions.withIndex()
                        .filter { (_, insn) -> insn.opcode == Opcode.RETURN_OBJECT }
                        .asReversed()
                    for ((retIdx, retInsn) in retInsns) {
                        val retReg = (retInsn as OneRegisterInstruction).registerA
                        val scratch = (0 until minOf(16, rnMethod.localRegisterCount())).filter { it != retReg }
                        if (scratch.size >= 2 && retReg < 16) {
                            val r0 = scratch[0]
                            val r1 = scratch[1]
                            val hook = """
                                move-object/from16 v$r0, $ctxPName
                                iget-object v$r1, v$retReg, ${builderComponentField.definingClass}->${builderComponentField.name}:$componentType
                                invoke-static { v$r0, v$r1 }, ${rnCls.type}->$helperName($ctxType$componentType)V
                            """.trimIndent()
                            rnMethod.addInstructionsAtControlFlowLabel(retIdx, hook)
                        }
                    }
                }
            }
        }

        // 4. Hook YogaNodeJNIBase width setter to give the native Dislike icon inside the segmented pill
        //    clean horizontal margin so the dislike count renders right beside the thumbs-down icon.
        YogaSetWidthFingerprint.methodOrNull?.let { yogaMethod ->
            val insns = yogaMethod.instructions.toList()
            val setWidthIdx = insns.indexOfFirst { insn ->
                val ref = insn.getReference<MethodReference>()
                ref?.definingClass == YOGA_NATIVE_DESCRIPTOR && ref.name == "jni_YGNodeStyleSetWidthJNI"
            }
            if (setWidthIdx >= 0) {
                val callInsn = insns[setWidthIdx] as? FiveRegisterInstruction
                if (callInsn != null) {
                    val regLo = callInsn.registerC
                    val regHi = regLo + 1
                    yogaMethod.addInstructions(
                        setWidthIdx,
                        "invoke-static { v$regLo, v$regHi, p1 }, $RYD_ENGINE_DESCRIPTOR->onYogaSetWidth(JF)V",
                    )
                }
            }
        }

        // 5. Hook Litho ComponentHost.setContentDescription to draw the Dislike count natively right
        //    inside YouTube's own Dislike button (beside the thumbs-down icon, or cleanly below it).
        ComponentHostSetContentDescriptionFingerprint.methodOrNull?.let { hostMethod ->
            hostMethod.addInstructions(
                0,
                """
                    invoke-static { p0, p1 }, $RYD_ENGINE_DESCRIPTOR->onComponentHostContentDescription(Landroid/view/View;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                    move-result-object p1
                """.trimIndent(),
            )
        }
    }
}
