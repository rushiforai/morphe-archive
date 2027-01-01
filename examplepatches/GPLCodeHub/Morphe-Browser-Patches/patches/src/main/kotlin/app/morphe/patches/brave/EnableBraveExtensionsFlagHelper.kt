package app.morphe.patches.brave

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import kotlin.math.max
import kotlin.math.min

/**
 * Helper for auto-enabling Chromium's `BraveAndroidExtensions` feature flag on
 * Brave Nightly (1.103.15+) and Brave Beta (1.103.51+) before `InitializeFeatureList`.
 */
internal object EnableBraveExtensionsFlagHelper {
    private const val PKG_NIGHTLY = "com.brave.browser_nightly"
    private const val PKG_BETA = "com.brave.browser_beta"
    private const val MIN_NIGHTLY_TOOLBAR = "1.103.15"
    private const val MIN_NIGHTLY_FLAG = "1.102.25"
    private const val MIN_BETA_TOOLBAR = "1.103.51"
    private const val MIN_BETA_FLAG = "1.102.61"
    private const val FEATURE_NAME = "BraveAndroidExtensions"
    private const val ENABLE_FEATURES_SWITCH = "enable-features"
    private const val STRING_DESC = "Ljava/lang/String;"
    private const val PREF_QA_COMMAND_LINE = "qa_command_line"
    private const val SWITCH_VARIATIONS_PR = "variations-pr"
    private const val SWITCH_ACCEPT_EMPTY_SIG = "accept-empty-variations-seed-signature"
    private const val HELPER_METHOD_NAME = "morpheEnableBraveAndroidExtensions"

    val compatibilities: List<Compatibility> = run {
        val nightlyTargets = listOf(
            AppTarget(
                version = null,
                isExperimental = true,
                description = "Minimum version: 1.103.15+ (extensions flag added in 1.102.25)",
            ),
        )
        val betaTargets = listOf(
            AppTarget(
                version = null,
                isExperimental = true,
                description = "Minimum version: 1.103.51+ (extensions flag added in 1.102.61)",
            ),
        )
        listOf(
            Compatibility(
                packageName = PKG_NIGHTLY,
                name = "Brave Nightly",
                apkFileType = ApkFileType.APK,
                appIconColor = BRAVE_APP_ICON_COLOR,
                targets = nightlyTargets,
            ),
            Compatibility(
                packageName = PKG_NIGHTLY,
                name = "Brave Nightly APKM",
                apkFileType = ApkFileType.APKM,
                appIconColor = BRAVE_APP_ICON_COLOR,
                targets = nightlyTargets,
            ),
            Compatibility(
                packageName = PKG_BETA,
                name = "Brave Beta",
                apkFileType = ApkFileType.APK,
                appIconColor = BRAVE_APP_ICON_COLOR,
                targets = betaTargets,
            ),
            Compatibility(
                packageName = PKG_BETA,
                name = "Brave Beta APKM",
                apkFileType = ApkFileType.APKM,
                appIconColor = BRAVE_APP_ICON_COLOR,
                targets = betaTargets,
            ),
        )
    }

    fun checkMinVersion(context: BytecodePatchContext?) {
        val metadata = context?.packageMetadata ?: return
        checkMinVersionStrings(metadata.packageName, metadata.versionName)
    }

    internal fun checkMinVersionStrings(packageName: String?, versionName: String?) {
        if (packageName == null || versionName.isNullOrEmpty()) return
        val (minToolbar, minFlag, label) = when (packageName) {
            PKG_NIGHTLY -> Triple(MIN_NIGHTLY_TOOLBAR, MIN_NIGHTLY_FLAG, "Brave Nightly")
            PKG_BETA -> Triple(MIN_BETA_TOOLBAR, MIN_BETA_FLAG, "Brave Beta")
            else -> return
        }
        if (compareVersions(versionName, minToolbar) < 0) {
            throw PatchException(
                "$label $minToolbar or newer is required for this patch (found $versionName). " +
                    "Extensions flag arrived in $minFlag, toolbar menu API in $minToolbar.",
            )
        }
    }

    internal fun compareVersions(a: String, b: String): Int {
        val pa = parseVersionParts(a)
        val pb = parseVersionParts(b)
        if (pa == null || pb == null) return 0
        val len = max(pa.size, pb.size)
        for (i in 0 until len) {
            val va = if (i < pa.size) pa[i] else 0
            val vb = if (i < pb.size) pb[i] else 0
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }

    private fun parseVersionParts(version: String): IntArray? {
        val segments = version.trim().split('.')
        if (segments.isEmpty()) return null
        val out = IntArray(segments.size)
        for (i in segments.indices) {
            val seg = segments[i]
            var end = 0
            while (end < seg.length && seg[end].isDigit()) end++
            if (end == 0) return null
            out[i] = seg.substring(0, end).toIntOrNull() ?: return null
        }
        return out
    }

    fun apply(context: BytecodePatchContext) {
        val initFp = Fingerprint(
            returnType = "V",
            strings = listOf(PREF_QA_COMMAND_LINE, SWITCH_VARIATIONS_PR, SWITCH_ACCEPT_EMPTY_SIG),
        )
        applyToMethod(context, initFp.method)
    }

    internal fun applyToMethod(context: BytecodePatchContext, method: MutableMethod) {
        val impl = method.implementation
            ?: error("BraveCommandLineInitUtil method has no implementation")
        val instructions = ArrayList(impl.instructions)
        val commandLineType = findCommandLineClass(instructions)
            ?: error("Cannot identify Chromium CommandLine class in BraveCommandLineInitUtil")
        val commandLineClass = context.classDefBy(commandLineType)
        val instanceLoaderSmali = findInstanceLoaderSmali(instructions, commandLineClass, commandLineType)
            ?: error("Cannot identify CommandLine instance loader for $commandLineType")
        val getSwitchValue = findGetSwitchValue(commandLineClass, commandLineType)
            ?: error("Cannot identify CommandLine.getSwitchValue(String) on $commandLineType")
        val appendSwitchWithValue = findAppendSwitchWithValue(commandLineClass, commandLineType)
            ?: error("Cannot identify CommandLine.appendSwitchWithValue(String, String) on $commandLineType")
        val acceptEmptyCallIdx = findAcceptEmptySigCallIndex(instructions, commandLineType)
        check(acceptEmptyCallIdx >= 0) {
            "Cannot identify accept-empty-variations-seed-signature call site"
        }

        val helperRef = ensureHelperMethod(
            context = context,
            commandLineType = commandLineType,
            instanceLoaderSmali = instanceLoaderSmali,
            getSwitchValue = getSwitchValue,
            appendSwitchWithValue = appendSwitchWithValue,
        )
        val helperCall = "invoke-static {}, $helperRef"

        for (i in (acceptEmptyCallIdx + 1) until instructions.size) {
            val insn = instructions[i]
            val ref = getMethodRef(insn)
            if (insn.opcode == Opcode.INVOKE_STATIC &&
                ref != null &&
                ref.returnType == "V" &&
                ref.parameterTypes.isEmpty()
            ) {
                method.addInstructionsWithLabels(i + 1, "invoke-static {}, ${formatMethodRef(ref)}")
                method.replaceInstruction(i, helperCall)
                return
            }
            if (insn.opcode == Opcode.RETURN_VOID) {
                method.addInstructionsWithLabels(i + 1, "return-void")
                method.replaceInstruction(i, helperCall)
                return
            }
        }

        val variationsPrIdx = findStringIndex(instructions, SWITCH_VARIATIONS_PR)
        if (variationsPrIdx > 0) {
            val floor = max(0, variationsPrIdx - 4)
            for (i in (variationsPrIdx - 1) downTo floor) {
                val insn = instructions[i]
                val ref = getMethodRef(insn)
                if (insn.opcode == Opcode.INVOKE_STATIC &&
                    ref != null &&
                    ref.returnType == "V" &&
                    ref.parameterTypes.isEmpty()
                ) {
                    method.addInstructionsWithLabels(i + 1, helperCall)
                    return
                }
            }
        }

        error("Cannot find safe pre-InitializeFeatureList hook site in BraveCommandLineInitUtil")
    }

    private fun ensureHelperMethod(
        context: BytecodePatchContext,
        commandLineType: String,
        instanceLoaderSmali: String,
        getSwitchValue: Method,
        appendSwitchWithValue: Method,
    ): String {
        val helperRef = "$commandLineType->$HELPER_METHOD_NAME()V"
        val mutableClass = context.mutableClassDefBy(commandLineType)
        val alreadyPresent = mutableClass.methods.any {
            it.name == HELPER_METHOD_NAME &&
                it.parameterTypes.isEmpty() &&
                it.returnType == "V"
        }
        if (alreadyPresent) return helperRef

        val getOp = if (AccessFlags.STATIC.isSet(getSwitchValue.accessFlags)) {
            "invoke-static"
        } else {
            "invoke-virtual"
        }
        val appendOp = if (AccessFlags.STATIC.isSet(appendSwitchWithValue.accessFlags)) {
            "invoke-static"
        } else {
            "invoke-virtual"
        }
        val smali = buildEnableFeatureSmali(
            instanceLoaderSmali = instanceLoaderSmali,
            getOp = getOp,
            getRef = formatMethodRef(getSwitchValue),
            appendOp = appendOp,
            appendRef = formatMethodRef(appendSwitchWithValue),
        )
        val helperMethod = MutableMethod(
            ImmutableMethod(
                commandLineType,
                HELPER_METHOD_NAME,
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                MutableMethodImplementation(4),
            ),
        )
        helperMethod.addInstructionsWithLabels(0, smali)
        mutableClass.methods.add(helperMethod)
        return helperRef
    }

    private fun buildEnableFeatureSmali(
        instanceLoaderSmali: String,
        getOp: String,
        getRef: String,
        appendOp: String,
        appendRef: String,
    ): String {
        val setOnly = "morphe_ext_set_only"
        val done = "morphe_ext_done"
        return """
            invoke-static {}, $MORPHE_PREFS_CLASS->isExtensionsAutoFlagEnabled()Z
            move-result v0
            if-eqz v0, :$done
            $instanceLoaderSmali
            const-string v1, "$ENABLE_FEATURES_SWITCH"
            $getOp {v0, v1}, $getRef
            move-result-object v2
            if-eqz v2, :$setOnly
            invoke-virtual {v2}, Ljava/lang/String;->length()I
            move-result v3
            if-eqz v3, :$setOnly
            new-instance v3, Ljava/lang/StringBuilder;
            invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V
            const-string v1, ","
            invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
            move-result-object v3
            const-string v1, ",$FEATURE_NAME,"
            invoke-virtual {v3, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
            move-result v3
            if-nez v3, :$done
            new-instance v3, Ljava/lang/StringBuilder;
            invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V
            invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            const-string v1, ",$FEATURE_NAME"
            invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
            move-result-object v2
            const-string v1, "$ENABLE_FEATURES_SWITCH"
            $appendOp {v0, v1, v2}, $appendRef
            goto :$done
            :$setOnly
            const-string v1, "$ENABLE_FEATURES_SWITCH"
            const-string v2, "$FEATURE_NAME"
            $appendOp {v0, v1, v2}, $appendRef
            :$done
            return-void
        """.trimIndent()
    }

    private fun findStringIndex(instructions: List<Instruction>, target: String): Int {
        for (i in instructions.indices) {
            if (target == getStringLiteral(instructions[i])) return i
        }
        return -1
    }

    private fun findAcceptEmptySigCallIndex(
        instructions: List<Instruction>,
        commandLineType: String,
    ): Int {
        for (i in instructions.indices) {
            if (SWITCH_ACCEPT_EMPTY_SIG != getStringLiteral(instructions[i])) continue
            val limit = min(instructions.size, i + 7)
            for (j in (i + 1) until limit) {
                val ref = getMethodRef(instructions[j]) ?: continue
                if (ref.definingClass == commandLineType &&
                    ref.returnType == "V" &&
                    (matchesParams(ref.parameterTypes, STRING_DESC) ||
                        matchesParams(ref.parameterTypes, STRING_DESC, STRING_DESC))
                ) {
                    return j
                }
            }
        }
        return -1
    }

    private fun findCommandLineClass(instructions: List<Instruction>): String? {
        for (i in instructions.indices) {
            if (SWITCH_VARIATIONS_PR != getStringLiteral(instructions[i])) continue
            val limit = min(instructions.size, i + 7)
            for (j in (i + 1) until limit) {
                val insn = instructions[j]
                val ref = getMethodRef(insn) ?: continue
                if (insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ref.returnType == "Z" &&
                    matchesParams(ref.parameterTypes, STRING_DESC)
                ) {
                    return ref.definingClass
                }
            }
        }
        for (i in instructions.indices) {
            if (SWITCH_ACCEPT_EMPTY_SIG != getStringLiteral(instructions[i])) continue
            val limit = min(instructions.size, i + 7)
            for (j in (i + 1) until limit) {
                val insn = instructions[j]
                val ref = getMethodRef(insn) ?: continue
                if (insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ref.returnType == "V" &&
                    (matchesParams(ref.parameterTypes, STRING_DESC) ||
                        matchesParams(ref.parameterTypes, STRING_DESC, STRING_DESC))
                ) {
                    return ref.definingClass
                }
            }
        }
        return null
    }

    private fun findInstanceLoaderSmali(
        instructions: List<Instruction>,
        commandLineClass: ClassDef,
        commandLineType: String,
    ): String? {
        for (i in instructions.indices) {
            if (SWITCH_VARIATIONS_PR != getStringLiteral(instructions[i])) continue
            val start = max(0, i - 5)
            val end = min(instructions.size, i + 6)
            for (j in start until end) {
                val insn = instructions[j]
                when (insn.opcode) {
                    Opcode.INVOKE_STATIC -> {
                        val ref = getMethodRef(insn)
                        if (ref != null &&
                            ref.definingClass == commandLineType &&
                            ref.returnType == commandLineType &&
                            ref.parameterTypes.isEmpty()
                        ) {
                            return "invoke-static {}, ${formatMethodRef(ref)}\nmove-result-object v0"
                        }
                    }

                    Opcode.SGET_OBJECT -> {
                        val ref = getFieldRef(insn)
                        if (ref != null &&
                            ref.definingClass == commandLineType &&
                            ref.type == commandLineType
                        ) {
                            return "sget-object v0, ${formatFieldRef(ref)}"
                        }
                    }

                    else -> Unit
                }
            }
        }

        val uniqueMethod = commandLineClass.methods.singleOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == commandLineType &&
                it.parameterTypes.isEmpty()
        }
        if (uniqueMethod != null) {
            return "invoke-static {}, ${formatMethodRef(uniqueMethod)}\nmove-result-object v0"
        }

        val uniqueField = commandLineClass.fields.singleOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.type == commandLineType
        }
        if (uniqueField != null) {
            return "sget-object v0, ${formatFieldRef(uniqueField)}"
        }

        return null
    }

    private fun findGetSwitchValue(classDef: ClassDef, commandLineType: String): Method? =
        findUniqueMethod(classDef, isStatic = false, returnType = STRING_DESC, STRING_DESC)
            ?: findUniqueMethod(classDef, isStatic = true, returnType = STRING_DESC, commandLineType, STRING_DESC)

    private fun findAppendSwitchWithValue(classDef: ClassDef, commandLineType: String): Method? =
        findUniqueMethod(classDef, isStatic = false, returnType = "V", STRING_DESC, STRING_DESC)
            ?: findUniqueMethod(classDef, isStatic = true, returnType = "V", commandLineType, STRING_DESC, STRING_DESC)

    private fun findUniqueMethod(
        classDef: ClassDef,
        isStatic: Boolean,
        returnType: String,
        vararg params: String,
    ): Method? = classDef.methods.singleOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) == isStatic &&
            it.returnType == returnType &&
            matchesParams(it.parameterTypes, *params)
    }

    private fun matchesParams(actual: List<CharSequence>, vararg expected: String): Boolean {
        if (actual.size != expected.size) return false
        for (i in expected.indices) {
            if (expected[i] != actual[i].toString()) return false
        }
        return true
    }

    private fun getStringLiteral(instruction: Instruction): String? {
        if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) {
            return null
        }
        val ref = (instruction as? ReferenceInstruction)?.reference as? StringReference ?: return null
        return ref.string
    }

    private fun getMethodRef(instruction: Instruction): MethodReference? =
        (instruction as? ReferenceInstruction)?.reference as? MethodReference

    private fun getFieldRef(instruction: Instruction): FieldReference? =
        (instruction as? ReferenceInstruction)?.reference as? FieldReference

    internal fun formatMethodRef(ref: MethodReference): String = buildString {
        append(ref.definingClass)
        append("->")
        append(ref.name)
        append('(')
        ref.parameterTypes.forEach { append(it) }
        append(')')
        append(ref.returnType)
    }

    private fun formatFieldRef(ref: FieldReference): String =
        "${ref.definingClass}->${ref.name}:${ref.type}"
}
