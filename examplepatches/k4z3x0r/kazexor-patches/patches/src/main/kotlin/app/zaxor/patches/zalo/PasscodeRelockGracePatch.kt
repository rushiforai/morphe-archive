/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

// KazeXor passcode relock grace binder: extends passcode lock timeouts and adds a
// "When app closes or screen turns off" option. Every obfuscated member is resolved structurally.

private const val GRACE_PREFERENCE = "SaveActiveTimePasscodeSetting"
private const val LAST_STOP_PREFERENCE = "lastTimeOnStopAct"
private const val DEFAULT_GRACE = 5000

/** Stored grace value of the "When app closes or screen turns off" option; `PasscodeTimeout.LOCK_ON_SCREEN_OFF`. */
private const val LOCK_ON_SCREEN_OFF = Int.MAX_VALUE

/**
 * `mug.W(int, BaseZaloActivity, String)`: Zalo's passcode relock state machine (1 = onCreate,
 * 2 = onStart, 3 = onResume, 5 = onStop). The chain after "passcode_isInCall" is the onStop arming
 * block: the in-call flag is read back from its preference, then `if (!skipNext && !inCall) {
 * lock = true; needToShow(true); lastStop = now; save lastStop }`.
 */
private object PasscodeLockStateFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("I", "Lcom/zing/zalo/ui/BaseZaloActivity;", "Ljava/lang/String;"),
    filters = listOf(
        string(GRACE_PREFERENCE),
        string("needToShowPassCodeScreen"),
        string("passcode_isInCall"),
        // In-call flag restored from its preference: inCall = prefs.getBoolean("passcode_isInCall").
        methodCall(returnType = "Z", parameters = listOf("Ljava/lang/String;", "Z", "Z", "Z")),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.SPUT_BOOLEAN, type = "Z", location = MatchAfterImmediately()), // inCall
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.SGET_BOOLEAN, type = "Z", location = MatchAfterImmediately()), // skip next lock
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.SGET_BOOLEAN, type = "Z", location = MatchAfterImmediately()), // inCall
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.SPUT_BOOLEAN, type = "Z", location = MatchAfterImmediately()), // lock flag
        methodCall(returnType = "V", parameters = listOf("Z"), location = MatchAfterImmediately()), // needToShow pref
        methodCall(definingClass = "Ljava/lang/System;", name = "currentTimeMillis", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_WIDE, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.SPUT_WIDE, type = "J", location = MatchAfterImmediately()), // last stop time
        methodCall(returnType = "V", parameters = listOf("J", "Z", "Ljava/lang/String;"),
            location = MatchAfterImmediately()), // last stop pref
    ),
)

private fun MethodReference.passcodeSmali() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
private fun FieldReference.passcodeSmali() = "$definingClass->$name:$type"
private fun Instruction.passcodeMethodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

/** Zalo members the bridge calls must be reachable from the extension package. */
private fun checkPublicStatic(type: String, member: String, isMember: (Method) -> Boolean) {
    val classDef = classDefBy(type)
    check(AccessFlags.PUBLIC.isSet(classDef.accessFlags)) { "$type is not public" }
    val method = classDef.methods.singleOrNull(isMember)
    check(method != null && AccessFlags.PUBLIC.isSet(method.accessFlags) && AccessFlags.STATIC.isSet(method.accessFlags)) {
        "$type->$member is not public static"
    }
}

private fun checkPublicStaticField(field: FieldReference) {
    val classDef = classDefBy(field.definingClass)
    check(AccessFlags.PUBLIC.isSet(classDef.accessFlags)) { "${field.definingClass} is not public" }
    val definition = classDef.fields.singleOrNull { it.name == field.name && it.type == field.type }
    check(definition != null && AccessFlags.PUBLIC.isSet(definition.accessFlags) && AccessFlags.STATIC.isSet(definition.accessFlags)) {
        "${field.passcodeSmali()} is not public static"
    }
}

private fun checkPublicStaticMethod(method: MethodReference) =
    checkPublicStatic(method.definingClass, method.name) {
        it.name == method.name && it.returnType == method.returnType &&
            it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
    }

/** Replaces the body of the `PasscodeBridge` placeholder [name] (no parameters) with [body], using [locals] registers. */
private fun rewritePasscodeBridge(name: String, locals: Int, body: String) {
    val stub = mutableClassDefBy(PASSCODE_BRIDGE).methods.single { it.name == name }
    check(stub.parameterTypes.isEmpty()) { "PasscodeBridge.$name takes parameters" }
    val implementation = stub.implementation as MutableMethodImplementation
    check(implementation.tryBlocks.isEmpty()) { "PasscodeBridge.$name has try blocks" }
    val registerCount = MutableMethodImplementation::class.java.getDeclaredField("registerCount")
    registerCount.isAccessible = true
    registerCount.setInt(implementation, locals)
    repeat(implementation.instructions.size) { implementation.removeInstruction(0) }
    stub.addInstructionsWithLabels(0, body.trimIndent())
}

/** Grace options appended to Zalo's list: label (Vietnamese, English) and value in millis. */
private val extraGraceOptions = listOf(
    Triple("5 phút", "5 minutes", 300000),
    Triple("10 phút", "10 minutes", 600000),
    Triple("30 phút", "30 minutes", 1800000),
    Triple("Khi đóng ứng dụng hoặc tắt màn hình", "When app closes or screen turns off", LOCK_ON_SCREEN_OFF),
)

private val stockGraceValues = listOf("0", "5000", "10000", "15000", "30000")

/** Appends [extraGraceOptions] to the passcode timeout label and value arrays (they must stay the same length). */
private val passcodeGraceOptionsPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    execute {
        // These two qualifiers define both arrays in the pinned stable and preview base APKs.
        listOf("res/values/arrays.xml" to false, "res/values-en/arrays.xml" to true).forEach { (path, english) ->
            document(path).use { document ->
                fun array(tag: String, name: String): Element {
                    val elements = document.getElementsByTagName(tag)
                    return (0 until elements.length).map { elements.item(it) as Element }
                        .singleOrNull { it.getAttribute("name") == name }
                        ?: error("$path: <$tag name=\"$name\"> not found")
                }
                fun Element.items(): List<Element> = (0 until childNodes.length)
                    .map { childNodes.item(it) }
                    .filterIsInstance<Element>()
                    .filter { it.tagName == "item" }

                val labels = array("string-array", "array_active_time_passcode")
                val values = array("integer-array", "array_active_time_passcode_as_second")
                check(labels.items().size == stockGraceValues.size) {
                    "$path: array_active_time_passcode has ${labels.items().size} items, expected ${stockGraceValues.size}"
                }
                check(values.items().map { it.textContent.trim() } == stockGraceValues) {
                    "$path: array_active_time_passcode_as_second is not the stock ${stockGraceValues.joinToString()}"
                }
                extraGraceOptions.forEach { (vietnamese, englishLabel, value) ->
                    labels.appendChild(document.createElement("item").apply {
                        textContent = if (english) englishLabel else vietnamese
                    })
                    values.appendChild(document.createElement("item").apply { textContent = value.toString() })
                }
                check(labels.items().size == values.items().size)
            }
        }
    }
}

internal val passcodeRelockGracePatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    dependsOn(passcodeGraceOptionsPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        // The extension logs its own breadcrumb when the screen-off receiver fires.
        registerApplied(PatchId.PASSCODE_RELOCK_GRACE, selfReportedHook = true)

        // ---------- resolve Zalo's members from mug.W ----------
        check(PasscodeLockStateFingerprint.matchAll(1..1).size == 1)
        val lockState = PasscodeLockStateFingerprint.originalMethod
        val instructions = lockState.implementation!!.instructions.toList()
        val matches = PasscodeLockStateFingerprint.instructionMatches

        val inCallRestored = matches[5].instruction.passcodeFieldRef()
        val skipNext = matches[7].instruction.passcodeFieldRef()
        val inCall = matches[9].instruction.passcodeFieldRef()
        val lockFlag = matches[11].instruction.passcodeFieldRef()
        val needToShow = matches[12].getMethodCalled()
        val lastStop = matches[15].instruction.passcodeFieldRef()
        val saveLastStop = matches[16].getMethodCalled()

        check(inCallRestored.passcodeSmali() == inCall.passcodeSmali()) { "mug.W: in-call flag mismatch" }
        val flags = listOf(skipNext, inCall, lockFlag).map { it.passcodeSmali() }
        check(flags.toSet().size == 3) { "mug.W: lock flags are not distinct: $flags" }
        check(listOf(skipNext, inCall, lockFlag, lastStop).map { it.definingClass }.toSet().size == 1) {
            "mug.W: lock state fields are not on one class"
        }
        check(needToShow.returnType == "V" && needToShow.parameterTypes.map(CharSequence::toString) == listOf("Z"))

        // The arming block saves the stop time under "lastTimeOnStopAct".
        val saveCall = matches[16].instruction as FiveRegisterInstruction
        check(saveCall.opcode == Opcode.INVOKE_STATIC && saveCall.registerCount == 4)
        check(constStringRegisters(instructions, LAST_STOP_PREFERENCE).contains(saveCall.registerF)) {
            "mug.W: last-stop save is not keyed by $LAST_STOP_PREFERENCE"
        }

        // Passcode-enabled gate: the method's first instruction, a static ()Z on its own class.
        val enabledCall = instructions.first()
        val enabled = enabledCall.passcodeMethodRef()
        check(enabledCall.opcode == Opcode.INVOKE_STATIC && enabled != null &&
            enabled.definingClass == lockState.definingClass && enabled.returnType == "Z" &&
            enabled.parameterTypes.isEmpty()) { "mug.W: passcode-enabled gate moved" }
        val enabledResult = instructions[1]
        val enabledBranch = instructions[2]
        val enabledBranchAddress = enabledCall.codeUnits + enabledResult.codeUnits
        check(enabledResult.opcode == Opcode.MOVE_RESULT && enabledBranch.opcode == Opcode.IF_EQZ &&
            (enabledResult as OneRegisterInstruction).registerA == (enabledBranch as OneRegisterInstruction).registerA &&
            enabledBranchAddress + (enabledBranch as OffsetInstruction).codeOffset ==
                instructions.dropLast(1).sumOf { it.codeUnits } &&
            instructions.last().opcode == Opcode.RETURN_VOID) {
            "Passcode-disabled path no longer exits before lock processing"
        }

        // Grace read: the first static (int, String, boolean)int, called with (5000, "SaveActiveTimePasscodeSetting", false).
        val graceIndex = instructions.indexOfFirst {
            val reference = it.passcodeMethodRef()
            it.opcode == Opcode.INVOKE_STATIC && reference != null && reference.returnType == "I" &&
                reference.parameterTypes.map(CharSequence::toString) == listOf("I", "Ljava/lang/String;", "Z")
        }
        check(graceIndex >= 0) { "mug.W: grace read not found" }
        val graceCall = instructions[graceIndex] as FiveRegisterInstruction
        val grace = graceCall.passcodeMethodRef()!!
        check(constStringRegisters(instructions, GRACE_PREFERENCE).contains(graceCall.registerD)) {
            "mug.W: grace read is not keyed by $GRACE_PREFERENCE"
        }
        check(instructions.any {
            it is NarrowLiteralInstruction && it is OneRegisterInstruction &&
                it.registerA == graceCall.registerC && it.narrowLiteral == DEFAULT_GRACE
        }) { "mug.W: grace default is not $DEFAULT_GRACE" }

        // Live call check (static (boolean)boolean) between "passcode_isInCall" and the arming block.
        val liveCallCall = instructions.subList(matches[2].index, matches[3].index).singleOrNull {
            val reference = it.passcodeMethodRef()
            it.opcode == Opcode.INVOKE_STATIC && reference != null && reference.returnType == "Z" &&
                reference.parameterTypes.map(CharSequence::toString) == listOf("Z")
        }
        check(liveCallCall != null) { "mug.W: live call check not found" }
        val liveCall = liveCallCall.passcodeMethodRef()!!

        listOf(enabled, grace, needToShow, saveLastStop, liveCall).forEach(::checkPublicStaticMethod)
        listOf(skipNext, inCall, lockFlag, lastStop).forEach(::checkPublicStaticField)

        val showWriter = classDefBy(needToShow.definingClass).methods.single {
            it.name == needToShow.name && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Z")
        }
        val showImpl = checkNotNull(showWriter.implementation)
        val showCode = showImpl.instructions.toList()
        val write = showCode.single { it.opcode == Opcode.INVOKE_STATIC } as FiveRegisterInstruction
        check(write.passcodeMethodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z", "Z") &&
            write.registerCount == 3 && write.registerD == showImpl.registerCount - 1 &&
            write.registerC in constStringRegisters(showCode, "needToShowPassCodeScreen")) {
            "Native lock writer no longer stores its input as the passcode-screen request"
        }

        // ---------- bridges ----------
        rewritePasscodeBridge("enabled", 1, """
            invoke-static {}, ${enabled.passcodeSmali()}
            move-result v0
            return v0
        """)
        rewritePasscodeBridge("grace", 3, """
            const/16 v0, $DEFAULT_GRACE
            const-string v1, "$GRACE_PREFERENCE"
            const/4 v2, 0x0
            invoke-static {v0, v1, v2}, ${grace.passcodeSmali()}
            move-result v0
            return v0
        """)
        rewritePasscodeBridge("skipLock", 1, """
            sget-boolean v0, ${skipNext.passcodeSmali()}
            if-nez v0, :skip
            sget-boolean v0, ${inCall.passcodeSmali()}
            if-nez v0, :skip
            const/4 v0, 0x1
            invoke-static {v0}, ${liveCall.passcodeSmali()}
            move-result v0
            if-nez v0, :skip
            const/4 v0, 0x0
            return v0
            :skip
            const/4 v0, 0x1
            return v0
        """)
        // What the onStop arming does, with a stop time of 0 so no grace period can unlock again.
        rewritePasscodeBridge("lockNow", 4, """
            const/4 v0, 0x1
            sput-boolean v0, ${lockFlag.passcodeSmali()}
            invoke-static {v0}, ${needToShow.passcodeSmali()}
            const-wide/16 v0, 0x0
            sput-wide v0, ${lastStop.passcodeSmali()}
            const/4 v2, 0x0
            const-string v3, "$LAST_STOP_PREFERENCE"
            invoke-static {v0, v1, v2, v3}, ${saveLastStop.passcodeSmali()}
            return-void
        """)

        // ---------- startup: screen-off receiver, after everything else in attachBaseContext ----------
        val attach = mainApplicationAttachBaseContext()
        val attachReturn = attach.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        check(attachReturn > attachBaseContextSuperIndex(attach))
        app.zaxor.patches.shared.insertSafeReturnVoidHook(
            attach,
            "invoke-static {p0}, $PASSCODE_TIMEOUT->install(Landroid/content/Context;)V",
            "Zalo/PasscodeAttachBaseContext",
            0,
        )
        registerTouched(PatchId.PASSCODE_RELOCK_GRACE, attach)
    }
}

private fun Instruction.passcodeFieldRef(): FieldReference =
    (this as ReferenceInstruction).reference as FieldReference

/** Registers loaded with the string [value] by a `const-string` anywhere in [instructions]. */
private fun constStringRegisters(instructions: List<Instruction>, value: String): Set<Int> =
    instructions.filter {
        (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((it as ReferenceInstruction).reference as? StringReference)?.string == value
    }.map { (it as OneRegisterInstruction).registerA }.toSet()
