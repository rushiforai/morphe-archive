package app.morphe.patches.youtube.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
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
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal object EmptyComponentCtorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("EmptyComponent"),
)

internal object ConversionContextRootTemplateFingerprint : Fingerprint(
    strings = listOf("Elements.toComponent:eml=", ":rooteml="),
)

internal object LithoComponentCreateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.parameterTypes.size == 6 &&
            method.parameterTypes[3] == "Ljava/util/List;" &&
            method.parameterTypes[5] == "Z" &&
            method.returnType.startsWith("L")
    },
    filters = listOf(
        methodCall(name = "d", returnType = "Ljava/lang/String;"),
        methodCall(name = "c"),
    ),
)

/**
 * Hooks [LithoComponentCreateFingerprint] so any Litho element matching
 * `$predicateDescriptor->$predicateName(String, StringBuilder, String):Z` returns `EmptyComponent`.
 */
internal fun installLithoComponentFilter(
    helperMethodName: String,
    predicateDescriptor: String,
    predicateMethodName: String,
    enabledCheckDescriptor: String? = null,
    enabledCheckMethodName: String? = null,
) {
    val emptyCreatorMethod: MethodReference
    val emptyBuildMethod: MethodReference
    EmptyComponentCtorFingerprint.classDef.let { emptyCls ->
        emptyCreatorMethod = emptyCls.methods.firstOrNull {
            AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.size == 1 &&
                it.returnType.startsWith("L")
        } ?: throw PatchException("No static EmptyComponent builder method on ${emptyCls.type}")

        val builderClass = classDefByOrNull(emptyCreatorMethod.returnType)
            ?: throw PatchException("Class not found: ${emptyCreatorMethod.returnType}")
        emptyBuildMethod = builderClass.methods.firstOrNull {
            it.parameterTypes.isEmpty() && it.returnType.startsWith("L")
        } ?: throw PatchException("No EmptyComponent build() method on ${builderClass.type}")
    }

    LithoComponentCreateFingerprint.let { match ->
        val cls = match.classDef
        val m = match.method
        val componentRetType = emptyBuildMethod.returnType
        val hmmType = emptyCreatorMethod.parameterTypes.first().toString()
        val ctxType = m.parameterTypes[1].toString()
        val elType = m.parameterTypes[2].toString()

        val ctxClass = classDefByOrNull(ctxType)
            ?: throw PatchException("Class not found: $ctxType")
        val pathBuilderField = ctxClass.fields.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/StringBuilder;"
        } ?: throw PatchException("Could not find path StringBuilder on $ctxType")

        val rootTemplateField = ConversionContextRootTemplateFingerprint.method.let { tm ->
            val tmInsns = tm.instructions.toList()
            val rootIdx = tm.indexOfFirstStringInstructionOrThrow(":rooteml=")
            tmInsns.drop(rootIdx + 1).firstOrNull { insn ->
                insn.opcode == Opcode.IGET_OBJECT &&
                    insn.getReference<FieldReference>()?.definingClass == ctxType &&
                    insn.getReference<FieldReference>()?.type == "Ljava/lang/String;"
            }?.getReference<FieldReference>()
        }

        val idCall = m.instructions.firstOrNull {
            (it.opcode == Opcode.INVOKE_INTERFACE || it.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                it.getReference<MethodReference>()?.definingClass == elType &&
                it.getReference<MethodReference>()?.returnType == "Ljava/lang/String;" &&
                it.getReference<MethodReference>()?.parameterTypes?.isEmpty() == true
        }?.getReference<MethodReference>()
            ?: throw PatchException("Could not find element identifier getter on $elType")

        val rootReadSmali = if (rootTemplateField != null) {
            "iget-object v2, p2, $ctxType->${rootTemplateField.name}:Ljava/lang/String;"
        } else {
            "const/4 v2, 0x0"
        }

        val enabledGuardSmali = if (enabledCheckDescriptor != null && enabledCheckMethodName != null) {
            """
                invoke-static {}, $enabledCheckDescriptor->$enabledCheckMethodName()Z
                move-result v0
                if-eqz v0, :pass
            """.trimIndent()
        } else {
            ""
        }

        cls.methods.add(
            ImmutableMethod(
                cls.type,
                helperMethodName,
                listOf(
                    ImmutableMethodParameter(componentRetType, null, null),
                    ImmutableMethodParameter(hmmType, null, null),
                    ImmutableMethodParameter(ctxType, null, null),
                    ImmutableMethodParameter(elType, null, null),
                ),
                componentRetType,
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(7),
            ).toMutable().apply {
                addInstructionsWithLabels(
                    0,
                    """
                        :try_start
                        if-eqz p3, :pass
                        $enabledGuardSmali
                        invoke-interface { p3 }, ${idCall.definingClass}->${idCall.name}()Ljava/lang/String;
                        move-result-object v0
                        if-eqz p2, :no_sb
                        iget-object v1, p2, $ctxType->${pathBuilderField.name}:Ljava/lang/StringBuilder;
                        $rootReadSmali
                        goto :check_filter
                        :no_sb
                        const/4 v1, 0x0
                        const/4 v2, 0x0
                        :check_filter
                        invoke-static { v0, v1, v2 }, $predicateDescriptor->$predicateMethodName(Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :pass
                        invoke-static { p1 }, ${emptyCreatorMethod.definingClass}->${emptyCreatorMethod.name}($hmmType)${emptyCreatorMethod.returnType}
                        move-result-object v0
                        invoke-virtual { v0 }, ${emptyBuildMethod.definingClass}->${emptyBuildMethod.name}()$componentRetType
                        move-result-object v0
                        return-object v0
                        :catch_all
                        move-exception v0
                        :pass
                        return-object p0
                    """.trimIndent(),
                )
                addCatchAllToMoveException()
            },
        )

        // A return can be the target of a branch, and code added before it with addInstructions() runs only
        // on the path that falls through to it. The hook reads p1 to p3: if the method never writes them,
        // they hold the parameters at every return, and the hook can take the label of the return.
        val locals = m.localRegisterCount()
        val hookParameterRegisters = (locals + 1)..(locals + 3)
        val parametersKept = m.instructions.none { insn ->
            if (!insn.opcode.setsRegister()) return@none false
            val written = (insn as? OneRegisterInstruction)?.registerA ?: return@none false
            written in hookParameterRegisters ||
                (insn.opcode.setsWideRegister() && written + 1 in hookParameterRegisters)
        }

        val retInsns = m.instructions.withIndex()
            .filter { (_, i) -> i.opcode == Opcode.RETURN_OBJECT }
            .asReversed()
        for ((retIdx, retInsn) in retInsns) {
            val reg = (retInsn as OneRegisterInstruction).registerA
            // move-object/from16 also reads registers above v15, which a later app version can use here.
            val moveOrig = if (reg != 0) "move-object/from16 v0, v$reg\n" else ""
            val hook = """
                ${moveOrig}move-object/from16 v1, p1
                move-object/from16 v2, p2
                move-object/from16 v3, p3
                invoke-static { v0, v1, v2, v3 }, ${cls.type}->$helperMethodName($componentRetType$hmmType$ctxType$elType)$componentRetType
                move-result-object v$reg
            """.trimIndent()
            if (parametersKept) {
                m.addInstructionsAtControlFlowLabel(retIdx, hook)
            } else {
                m.addInstructions(retIdx, hook)
            }
        }
    }
}
