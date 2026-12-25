package me.toidicakhia.patches.tdtu

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Format
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import me.toidicakhia.patches.shared.Constants.TDTU_COMPATIBILITY
import java.io.File
import java.io.RandomAccessFile

internal const val TDTU_MAIN_ACTIVITY_TYPE = "Ltdtu/edu/vn/apptdtsinhvien/MainActivity;"
internal const val TDTU_RUNTIME_CONFIG_TYPE = "Lme/toidicakhia/extension/tdtu/TdtuRuntimeConfig;"
internal const val TDTU_WINDOW_HOOK_TYPE = "Lme/toidicakhia/extension/tdtu/TdtuWindowHook;"
internal const val TDTU_PREFS_HOOK_TYPE = "Lme/toidicakhia/extension/tdtu/TdtuPrefsHook;"
internal const val TDTU_NOTIFICATION_HOOK_TYPE = "Lme/toidicakhia/extension/tdtu/TdtuNotificationHook;"
internal const val TDTU_EXTRA_ENTRY_TYPE = "Lme/toidicakhia/extension/tdtu/TdtuExtraEntry;"
internal const val TDTU_M3E_HOST_TYPE = "Lme/toidicakhia/extension/tdtu/m3e/TdtuM3eHost;"

internal const val TDTU_BIT_KEEP_SCREEN_ON = 1 shl 6
internal const val TDTU_BIT_DISABLE_UPDATES = 1 shl 7
internal const val TDTU_BIT_NOTIFICATION_FIX = 1 shl 11
internal const val TDTU_BIT_SETTINGS_MENU = 1 shl 15
internal const val TDTU_BIT_M3E_UI = 1 shl 16
internal const val TDTU_BIT_WIDGETS = 1 shl 17

internal val TDTU_ABI_LIBAPP_PATHS = listOf(
    "lib/arm64-v8a/libapp.so",
    "lib/armeabi-v7a/libapp.so",
    "lib/x86/libapp.so",
    "lib/x86_64/libapp.so",
)

private fun indexOfBytes(haystack: ByteArray, needle: ByteArray, fromIndex: Int = 0): Int {
    val limit = haystack.size - needle.size
    if (limit < fromIndex) return -1
    val first = needle[0]
    outer@ for (i in fromIndex..limit) {
        if (haystack[i] != first) continue
        for (j in 1 until needle.size) {
            if (haystack[i + j] != needle[j]) continue@outer
        }
        return i
    }
    return -1
}

internal fun findUniquePatternOffset(
    haystack: ByteArray,
    pattern: ByteArray,
    description: String,
): Int {
    if (pattern.isEmpty()) {
        throw PatchException("Pattern must not be empty for $description.")
    }
    val first = indexOfBytes(haystack, pattern, 0)
    if (first < 0) {
        throw PatchException("Pattern not found in $description.")
    }
    if (indexOfBytes(haystack, pattern, first + 1) >= 0) {
        throw PatchException("Expected unique pattern match in $description, found multiple occurrences.")
    }
    return first
}

internal fun patchLibAppHexFile(
    file: File,
    entryPath: String,
    patternBytes: ByteArray,
    replacementBytes: ByteArray,
    label: String,
) {
    require(patternBytes.size == replacementBytes.size) {
        "Pattern and replacement lengths must match for $label " +
            "(${patternBytes.size} vs ${replacementBytes.size})."
    }
    val offset = findUniquePatternOffset(file.readBytes(), patternBytes, "$entryPath ($label)")
    RandomAccessFile(file, "rw").use { raf ->
        raf.seek(offset.toLong())
        raf.write(replacementBytes)
    }
}

internal fun patchLibAppHexAcrossAbis(
    patternBytes: ByteArray,
    replacementBytes: ByteArray,
    label: String,
    requirePresent: Boolean,
    resolveFile: (String) -> File,
): Int {
    var patchedCount = 0
    for (path in TDTU_ABI_LIBAPP_PATHS) {
        val file = resolveFile(path)
        if (!file.exists()) continue
        patchLibAppHexFile(file, path, patternBytes, replacementBytes, label)
        patchedCount++
    }
    if (requirePresent && patchedCount == 0) {
        throw PatchException(
            "Could not patch $label: none of ${TDTU_ABI_LIBAPP_PATHS.joinToString()} " +
                "were found in the APK. Provide a merged APK or ABI split containing libapp.so.",
        )
    }
    return patchedCount
}

internal fun patchLibAppHex(
    patternBytes: ByteArray,
    replacementBytes: ByteArray,
    label: String,
    requirePresent: Boolean,
): Int = patchLibAppHexAcrossAbis(patternBytes, replacementBytes, label, requirePresent) { path ->
    resourceFile(path, copy = true)
}

internal fun escapeSmaliString(value: String): String = buildString(value.length + 8) {
    for (ch in value) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> {
                if (ch.code < 0x20) {
                    append("\\u%04x".format(ch.code))
                } else {
                    append(ch)
                }
            }
        }
    }
}

internal fun formatSmaliInt(value: Int): String = when {
    value == Int.MIN_VALUE -> "-0x80000000"
    value < 0 -> "-0x${(-value).toString(16)}"
    else -> "0x${value.toString(16)}"
}

internal fun ensureMinRegisterCount(
    classDef: MutableClass,
    methodName: String,
    minRegisters: Int,
): MutableMethod {
    val method = classDef.methods.firstOrNull { candidate ->
        candidate.name == methodName &&
            AccessFlags.STATIC.isSet(candidate.accessFlags) &&
            candidate.parameterTypes.isEmpty() &&
            candidate.returnType == "V"
    } ?: throw PatchException("Could not find static $methodName()V in ${classDef.type}.")

    val impl = method.implementation
        ?: throw PatchException("Method ${classDef.type}->$methodName()V has no implementation.")

    if (impl.registerCount >= minRegisters) {
        return method
    }

    val resizedImpl = MutableMethodImplementation(
        object : MethodImplementation by impl {
            override fun getRegisterCount(): Int = minRegisters
        },
    )

    val replacement = ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        resizedImpl,
    ).toMutable()

    classDef.methods.remove(method)
    classDef.methods.add(replacement)
    return replacement
}

private fun replaceReturnVoidWithHookAndReturn(method: MutableMethod, returnIndex: Int, smali: String) {
    val lines = smali.trimIndent().lines().map { it.trim() }.filter { it.isNotEmpty() }
    if (lines.isEmpty()) {
        throw PatchException("Empty smali hook for ${method.definingClass}->${method.name}.")
    }
    val hasInternalLabel = lines.any { it.startsWith(":") }
    val firstLine = lines.first()
    val canReplaceDirectly = !hasInternalLabel && !firstLine.startsWith(".")

    if (canReplaceDirectly) {
        method.replaceInstruction(returnIndex, firstLine)
        val trailing = buildString {
            for (line in lines.drop(1)) {
                appendLine(line)
            }
            append("return-void")
        }
        method.addInstructions(returnIndex + 1, trailing)
    } else {
        method.replaceInstruction(returnIndex, "nop")
        val trailing = buildString {
            for (line in lines) {
                appendLine(line)
            }
            append("return-void")
        }
        method.addInstructions(returnIndex + 1, trailing)
    }
}

internal fun appendSmaliBeforeReturnVoid(method: MutableMethod, smali: String) {
    val returnIndex = method.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (returnIndex < 0) {
        throw PatchException("No return-void instruction found in ${method.definingClass}->${method.name}.")
    }
    replaceReturnVoidWithHookAndReturn(method, returnIndex, smali)
}

internal fun hookBeforeAllReturnVoid(method: MutableMethod, smali: String) {
    val returnIndices = method.instructions
        .mapIndexedNotNull { idx, insn -> if (insn.opcode == Opcode.RETURN_VOID) idx else null }
    if (returnIndices.isEmpty()) {
        throw PatchException("No return-void instruction found in ${method.definingClass}->${method.name}.")
    }
    for (idx in returnIndices.asReversed()) {
        replaceReturnVoidWithHookAndReturn(method, idx, smali)
    }
}

internal fun appendRuntimeConfigInit(smali: String) {
    val configClass = mutableClassDefBy(TDTU_RUNTIME_CONFIG_TYPE)
    val initMethod = ensureMinRegisterCount(configClass, "init", 2)
    appendSmaliBeforeReturnVoid(initMethod, smali)
}

internal fun setTdtuConfigBoolean(field: String, value: Boolean) {
    val literal = if (value) "0x1" else "0x0"
    appendRuntimeConfigInit(
        """
            const/4 v0, $literal
            sput-boolean v0, $TDTU_RUNTIME_CONFIG_TYPE->$field:Z
        """.trimIndent(),
    )
}

internal fun setTdtuConfigInt(field: String, value: Int) {
    appendRuntimeConfigInit(
        """
            const v0, ${formatSmaliInt(value)}
            sput v0, $TDTU_RUNTIME_CONFIG_TYPE->$field:I
        """.trimIndent(),
    )
}

internal fun setTdtuConfigString(field: String, value: String) {
    val escaped = escapeSmaliString(value)
    appendRuntimeConfigInit(
        """
            const-string v0, "$escaped"
            sput-object v0, $TDTU_RUNTIME_CONFIG_TYPE->$field:Ljava/lang/String;
        """.trimIndent(),
    )
}

private fun appliedPatchBitSmali(bit: Int): String = """
    sget v0, $TDTU_RUNTIME_CONFIG_TYPE->appliedPatchesMask:I
    const v1, ${formatSmaliInt(bit)}
    or-int v0, v0, v1
    sput v0, $TDTU_RUNTIME_CONFIG_TYPE->appliedPatchesMask:I
""".trimIndent()

internal fun appendAppliedPatchBitSmali(method: MutableMethod, bit: Int) {
    appendSmaliBeforeReturnVoid(method, appliedPatchBitSmali(bit))
}

internal fun setTdtuAppliedPatchBit(bit: Int) {
    appendRuntimeConfigInit(appliedPatchBitSmali(bit))
}

internal fun findFlutterFragmentActivityClass(): MutableClass =
    mutableClassDefBy(FlutterFragmentActivityOnCreateFingerprint.matchSingle().classDef.type)

internal fun findMethodOnClass(
    classDef: MutableClass,
    name: String,
    params: List<String>,
    returnType: String,
): MutableMethod = classDef.methods.firstOrNull { candidate ->
    candidate.name == name &&
        candidate.parameterTypes.size == params.size &&
        candidate.parameterTypes.indices.all { i -> candidate.parameterTypes[i].toString() == params[i] } &&
        candidate.returnType == returnType
} ?: throw PatchException(
    "Could not find $name(${params.joinToString("")})$returnType in ${classDef.type}.",
)

private fun parameterRegisterCount(method: MutableMethod): Int {
    val explicit = method.parameterTypes.sumOf { type ->
        if (type == "J" || type == "D") 2 else 1
    }
    return explicit + if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
}

private fun instructionWritesRegister(insn: Instruction, targetReg: Int): Boolean {
    if (insn !is OneRegisterInstruction) return false
    return (insn.opcode.setsRegister() && insn.registerA == targetReg) ||
        (insn.opcode.setsWideRegister() && (insn.registerA == targetReg || insn.registerA + 1 == targetReg))
}

private fun branchTargets(insn: Instruction): List<Int> {
    if (insn !is BuilderOffsetInstruction) return emptyList()
    return when (val targetInsn = insn.target.location.instruction) {
        is BuilderSwitchPayload -> targetInsn.switchElements.map { it.target.location.index }
        else -> if (insn.opcode.format == Format.Format31t) {
            emptyList()
        } else {
            listOf(insn.target.location.index)
        }
    }
}

private fun findClobberReachingReturnObject(
    instructions: List<Instruction>,
    impl: MethodImplementation,
    targetReg: Int,
): Pair<Int, Instruction>? {
    if (instructions.isEmpty()) return null
    val addresses = IntArray(instructions.size)
    val addrToIdx = HashMap<Int, Int>(instructions.size * 2)
    var runningAddr = 0
    for (i in instructions.indices) {
        addresses[i] = runningAddr
        addrToIdx[runningAddr] = i
        runningAddr += instructions[i].codeUnits
    }

    val tryRanges = impl.tryBlocks.map { tb ->
        val start = tb.startCodeAddress
        val end = start + tb.codeUnitCount
        val handlers = tb.exceptionHandlers.mapNotNull { addrToIdx[it.handlerCodeAddress] }
        Triple(start, end, handlers)
    }

    // State per instruction: bit 0 = reached with targetReg intact, bit 1 = reached with targetReg clobbered.
    val visited = IntArray(instructions.size)
    val clobberAt = IntArray(instructions.size) { -1 }
    val queue = ArrayDeque<Int>()

    fun enqueue(idx: Int, clobbered: Boolean, sourceClobberIdx: Int) {
        if (idx !in instructions.indices) return
        val bit = if (clobbered) 2 else 1
        if ((visited[idx] and bit) != 0) return
        visited[idx] = visited[idx] or bit
        if (clobbered && clobberAt[idx] < 0) {
            clobberAt[idx] = sourceClobberIdx
        }
        queue.addLast(idx * 2 + if (clobbered) 1 else 0)
    }

    enqueue(0, clobbered = false, sourceClobberIdx = -1)
    while (queue.isNotEmpty()) {
        val state = queue.removeFirst()
        val idx = state ushr 1
        val wasClobbered = (state and 1) != 0
        val insn = instructions[idx]
        if (insn.opcode == Opcode.RETURN_OBJECT) {
            if (wasClobbered) {
                val src = clobberAt[idx]
                return src to instructions[src]
            }
            continue
        }

        // An instruction that throws aborts before writing its destination register.
        val codeAddr = addresses[idx]
        if (insn.opcode.canThrow()) {
            for ((start, end, handlers) in tryRanges) {
                if (codeAddr in start until end) {
                    for (handlerIdx in handlers) {
                        enqueue(handlerIdx, wasClobbered, clobberAt[idx])
                    }
                }
            }
        }

        val writesTarget = instructionWritesRegister(insn, targetReg)
        val nextClobbered = wasClobbered || writesTarget
        val nextClobberIdx = if (wasClobbered) clobberAt[idx] else if (writesTarget) idx else -1

        for (targetIdx in branchTargets(insn)) {
            enqueue(targetIdx, nextClobbered, nextClobberIdx)
        }
        if (insn.opcode.canContinue()) {
            enqueue(idx + 1, nextClobbered, nextClobberIdx)
        }
    }
    return null
}

internal fun validateInstanceVoidHook(
    method: MutableMethod,
    expectedParams: List<String>,
    methodLabel: String = method.name,
) {
    if (AccessFlags.STATIC.isSet(method.accessFlags)) {
        throw PatchException(
            "Expected non-static $methodLabel method, got static ${method.definingClass}->${method.name}.",
        )
    }
    if (method.implementation == null) {
        throw PatchException(
            "$methodLabel method ${method.definingClass}->${method.name} has no implementation.",
        )
    }
    val params = method.parameterTypes.map { it.toString() }
    if (params != expectedParams || method.returnType != "V") {
        throw PatchException(
            "Unexpected signature for ${method.definingClass}->${method.name}: " +
                "expected (${expectedParams.joinToString("")})V, got (${params.joinToString("")})${method.returnType}.",
        )
    }
    if (method.instructions.none { it.opcode == Opcode.RETURN_VOID }) {
        throw PatchException("No return-void instruction found in ${method.definingClass}->${method.name}.")
    }
}

internal fun hookSharedPrefsGetAll(method: MutableMethod) {
    if (AccessFlags.STATIC.isSet(method.accessFlags)) {
        throw PatchException(
            "Expected non-static SharedPreferences getAll method, got static ${method.definingClass}->${method.name}.",
        )
    }
    val impl = method.implementation
        ?: throw PatchException("SharedPreferences getAll method ${method.definingClass}->${method.name} has no implementation.")
    val p1Register = impl.registerCount - parameterRegisterCount(method) + 1
    val instructions = method.instructions.toList()
    val returnIndices = instructions
        .mapIndexedNotNull { idx, insn -> if (insn.opcode == Opcode.RETURN_OBJECT) idx else null }
    if (returnIndices.isEmpty()) {
        throw PatchException("No return-object instruction found in ${method.definingClass}->${method.name}.")
    }

    if (p1Register >= 16) {
        throw PatchException(
            "Cannot encode invoke-static {p1 (v$p1Register), ...} in " +
                "${method.definingClass}->${method.name}: register index >= 16.",
        )
    }
    val clobber = findClobberReachingReturnObject(instructions, impl, p1Register)
    if (clobber != null) {
        val (clobberIdx, clobberInsn) = clobber
        throw PatchException(
            "Parameter register p1 (v$p1Register) is overwritten at index $clobberIdx " +
                "(${clobberInsn.opcode.name}) before return-object in ${method.definingClass}->${method.name}.",
        )
    }
    val returnTargets = returnIndices.map { idx ->
        val retReg = (instructions[idx] as OneRegisterInstruction).registerA
        if (retReg >= 16) {
            throw PatchException(
                "Cannot encode invoke-static {p1 (v$p1Register), v$retReg} in " +
                    "${method.definingClass}->${method.name}: register index >= 16.",
            )
        }
        idx to retReg
    }

    for ((idx, retReg) in returnTargets.asReversed()) {
        method.replaceInstruction(
            idx,
            "invoke-static {p1, v$retReg}, $TDTU_PREFS_HOOK_TYPE->onGetAll(Ljava/lang/String;Ljava/util/HashMap;)V",
        )
        method.addInstruction(idx + 1, "return-object v$retReg")
    }
}

internal fun hookSharedPrefsSetString(method: MutableMethod) {
    if (AccessFlags.STATIC.isSet(method.accessFlags)) {
        throw PatchException(
            "Expected non-static SharedPreferences setString method, got static ${method.definingClass}->${method.name}.",
        )
    }
    if (method.implementation == null) {
        throw PatchException("SharedPreferences setString method ${method.definingClass}->${method.name} has no implementation.")
    }
    method.addInstruction(
        0,
        "invoke-static/range {p1 .. p2}, $TDTU_PREFS_HOOK_TYPE->onSetString(Ljava/lang/String;Ljava/lang/String;)V",
    )
}

internal val tdtuRuntimeConfigPatch = patch(
    description = "Bundles the TDTU Student runtime configuration and hook extension classes.",
) {
    compatibleWith(TDTU_COMPATIBILITY)
    extendWith("extensions/extension.mpe")
}

internal fun hookWindowOnCreate(method: MutableMethod) {
    hookBeforeAllReturnVoid(
        method,
        "invoke-static/range {p0 .. p0}, $TDTU_WINDOW_HOOK_TYPE->applyOnCreate(Landroid/app/Activity;)V",
    )
    method.addInstruction(
        0,
        "invoke-static/range {p0 .. p0}, $TDTU_WINDOW_HOOK_TYPE->onCreateStart(Landroid/app/Activity;)V",
    )
}

internal fun hookPlatformPluginSystemChromeStyle(method: MutableMethod) {
    if (AccessFlags.STATIC.isSet(method.accessFlags)) {
        throw PatchException(
            "Expected non-static PlatformPlugin SystemChrome style method, got static ${method.definingClass}->${method.name}.",
        )
    }
    if (method.implementation == null) {
        throw PatchException(
            "PlatformPlugin SystemChrome style method ${method.definingClass}->${method.name} has no implementation.",
        )
    }

    val instructions = method.instructions.toList()
    var getWindowIdx = -1
    for (idx in instructions.indices) {
        val ref = (instructions[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (ref.definingClass == "Landroid/app/Activity;" &&
            ref.name == "getWindow" &&
            ref.parameterTypes.isEmpty() &&
            ref.returnType == "Landroid/view/Window;"
        ) {
            getWindowIdx = idx
            break
        }
    }
    if (getWindowIdx < 0) {
        throw PatchException(
            "Could not find Activity.getWindow() in ${method.definingClass}->${method.name}.",
        )
    }

    val moveResult = instructions.getOrNull(getWindowIdx + 1)
    if (moveResult == null || moveResult.opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException(
            "Expected move-result-object immediately after Activity.getWindow() in ${method.definingClass}->${method.name}.",
        )
    }
    val windowReg = (moveResult as OneRegisterInstruction).registerA

    val returnIndices = instructions
        .mapIndexedNotNull { idx, insn -> if (insn.opcode == Opcode.RETURN_VOID) idx else null }
    if (returnIndices.isEmpty()) {
        throw PatchException(
            "No return-void instruction found in ${method.definingClass}->${method.name}.",
        )
    }
    if (returnIndices.any { it <= getWindowIdx + 1 }) {
        throw PatchException(
            "Found return-void before Activity.getWindow() assignment in ${method.definingClass}->${method.name}.",
        )
    }
    val lastReturnIdx = returnIndices.last()

    for (idx in 0 until getWindowIdx) {
        val insn = instructions[idx]
        val badTarget = branchTargets(insn).firstOrNull { it > getWindowIdx }
        if (badTarget != null) {
            throw PatchException(
                "Branch at index $idx (${insn.opcode.name}) jumps past Activity.getWindow() (index $getWindowIdx) " +
                    "to index $badTarget in ${method.definingClass}->${method.name}.",
            )
        }
    }

    var usedForStatusBarColor = false
    for (idx in (getWindowIdx + 2) until lastReturnIdx) {
        val insn = instructions[idx]
        if (instructionWritesRegister(insn, windowReg)) {
            throw PatchException(
                "Register v$windowReg holding Activity.getWindow() is overwritten at index $idx " +
                    "(${insn.opcode.name}) before return-void in ${method.definingClass}->${method.name}.",
            )
        }
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (ref.definingClass == "Landroid/view/Window;" &&
            ref.name == "setStatusBarColor" &&
            ref.parameterTypes.size == 1 &&
            ref.parameterTypes[0].toString() == "I" &&
            ref.returnType == "V"
        ) {
            val receiverReg = when (insn) {
                is FiveRegisterInstruction -> insn.registerC
                is RegisterRangeInstruction -> insn.startRegister
                else -> -1
            }
            if (receiverReg == windowReg) {
                usedForStatusBarColor = true
            }
        }
    }

    if (!usedForStatusBarColor) {
        throw PatchException(
            "Register v$windowReg from Activity.getWindow() is not used as receiver of Window.setStatusBarColor(I)V " +
                "in ${method.definingClass}->${method.name}.",
        )
    }

    hookBeforeAllReturnVoid(
        method,
        "invoke-static/range {v$windowReg .. v$windowReg}, $TDTU_WINDOW_HOOK_TYPE->onSystemUiOverlayStyleApplied(Landroid/view/Window;)V",
    )
}

internal val tdtuWindowHookPatch = patch(
    description = "Hooks FlutterFragmentActivity onCreate/onPostResume and Flutter PlatformPlugin SystemChrome overlay style for TDTU window tweaks.",
) {
    compatibleWith(TDTU_COMPATIBILITY)
    dependsOn(tdtuRuntimeConfigPatch)

    execute {
        val onCreateMatch = FlutterFragmentActivityOnCreateFingerprint.matchSingle()
        val activityClass = mutableClassDefBy(onCreateMatch.classDef.type)
        val onPostResumeMethod = findMethodOnClass(activityClass, "onPostResume", emptyList(), "V")

        hookWindowOnCreate(onCreateMatch.method)
        hookBeforeAllReturnVoid(
            onPostResumeMethod,
            "invoke-static/range {p0 .. p0}, $TDTU_WINDOW_HOOK_TYPE->applyOnResume(Landroid/app/Activity;)V",
        )
        hookPlatformPluginSystemChromeStyle(PlatformPluginSetSystemChromeStyleFingerprint.matchSingle().method)
    }
}

internal val tdtuPrefsHookPatch = patch(
    description = "Hooks Flutter shared_preferences getAll for TDTU runtime preference overrides.",
) {
    compatibleWith(TDTU_COMPATIBILITY)
    dependsOn(tdtuRuntimeConfigPatch)

    execute {
        hookSharedPrefsGetAll(SharedPreferencesGetAllFingerprint.matchSingle().method)
    }
}

internal val tdtuPrefsSetStringHookPatch = patch(
    description = "Hooks Flutter shared_preferences setString to capture auth token updates.",
) {
    compatibleWith(TDTU_COMPATIBILITY)
    dependsOn(tdtuRuntimeConfigPatch)

    execute {
        hookSharedPrefsSetString(SharedPreferencesSetStringFingerprint.matchSingle().method)
    }
}

internal fun hookNotificationChannelSetup(method: MutableMethod) {
    if (!AccessFlags.STATIC.isSet(method.accessFlags)) {
        throw PatchException(
            "Expected static setupNotificationChannel method, got non-static ${method.definingClass}->${method.name}.",
        )
    }
    if (method.parameterTypes.size < 2) {
        throw PatchException(
            "Expected at least 2 parameters on ${method.definingClass}->${method.name}, found ${method.parameterTypes.size}.",
        )
    }
    if (method.implementation == null) {
        throw PatchException("Method ${method.definingClass}->${method.name} has no implementation.")
    }
    method.addInstruction(
        0,
        "invoke-static/range {p1 .. p1}, $TDTU_NOTIFICATION_HOOK_TYPE->sanitizeChannelDetails(Ljava/lang/Object;)V",
    )
}

internal val tdtuNotificationHookPatch = patch(
    description = "Hooks FlutterLocalNotificationsPlugin.setupNotificationChannel to sanitize channel metadata.",
) {
    compatibleWith(TDTU_COMPATIBILITY)
    dependsOn(tdtuRuntimeConfigPatch)

    execute {
        hookNotificationChannelSetup(FlutterLocalNotificationsSetupChannelFingerprint.matchSingle().method)
    }
}

internal fun addM3eOnBackPressedOverride(mainActivity: MutableClass) {
    val superClass = mainActivity.superclass
        ?: throw PatchException("Could not resolve superclass for ${mainActivity.type}.")
    if (superClass == "Ljava/lang/Object;") {
        throw PatchException("Cannot override onBackPressed on ${mainActivity.type} extending java.lang.Object.")
    }

    mainActivity.methods.removeAll { candidate ->
        candidate.name == "onBackPressed" &&
            candidate.parameterTypes.isEmpty() &&
            candidate.returnType == "V"
    }

    val method = ImmutableMethod(
        mainActivity.type,
        "onBackPressed",
        emptyList(),
        "V",
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(2),
    ).toMutable()

    method.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $TDTU_M3E_HOST_TYPE->handleBackPressed(Landroid/app/Activity;)Z
            move-result v0
            if-eqz v0, :tdtu_m3e_super_back
            return-void
            :tdtu_m3e_super_back
            invoke-super/range {p0 .. p0}, $superClass->onBackPressed()V
            return-void
        """.trimIndent(),
    )

    mainActivity.methods.add(method)
}
