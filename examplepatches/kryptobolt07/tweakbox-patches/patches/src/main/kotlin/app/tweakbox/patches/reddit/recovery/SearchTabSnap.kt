package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.util.findFreeRegister
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.util.MethodUtil

private const val SEARCH_TAB_SCROLL = "Lapp/tweakbox/extension/reddit/SearchTabScroll;"
private const val AUTO_SCROLLER_COROUTINE =
    "Lcom/reddit/ui/compose/ds/HugContentsLayoutAutoScroller\$onLaidOut\$1;"

private object AutoScrollerCoroutineInitFingerprint : Fingerprint(
    definingClass = AUTO_SCROLLER_COROUTINE,
    name = "<init>",
    returnType = "V",
)

private object AutoScrollerAnimateCallFingerprint : Fingerprint(
    definingClass = AUTO_SCROLLER_COROUTINE,
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf("I", "L", "L"),
            returnType = "Ljava/lang/Object;",
        ),
    ),
)

/**
 * Snaps Reddit's Search navigation tab strip immediately to its centered target offset on the
 * first selected-tab layout (`lastSelectedTab == null`). User tab taps (`lastSelectedTab != null`)
 * keep Reddit's native spring animation.
 */
internal fun installSearchTabSnap() {
    val coroutineInit = AutoScrollerCoroutineInitFingerprint.match().method
    check(coroutineInit.parameterTypes.size == 5) {
        "Unexpected $AUTO_SCROLLER_COROUTINE.<init> arity: ${coroutineInit.parameterTypes}"
    }
    check(coroutineInit.parameterTypes[2].toString() == "I") {
        "Unexpected tabGroupWidth parameter type in $AUTO_SCROLLER_COROUTINE.<init>"
    }
    val scrollerType = coroutineInit.parameterTypes[0].toString()
    val tabInfoType = coroutineInit.parameterTypes[1].toString()
    val densityType = coroutineInit.parameterTypes[3].toString()

    val invokeSuspend = Fingerprint(
        definingClass = AUTO_SCROLLER_COROUTINE,
        name = "invokeSuspend",
        parameters = listOf("Ljava/lang/Object;"),
        filters = listOf(
            fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = scrollerType),
            fieldAccess(
                opcode = Opcode.IGET,
                definingClass = tabInfoType,
                type = "F",
                location = MatchAfterWithin(6),
            ),
            methodCall(
                opcode = Opcode.INVOKE_INTERFACE,
                definingClass = densityType,
                parameters = listOf("F"),
                returnType = "I",
                location = MatchAfterImmediately(),
            ),
            fieldAccess(
                opcode = Opcode.IGET,
                definingClass = tabInfoType,
                type = "F",
                location = MatchAfterWithin(2),
            ),
            methodCall(
                opcode = Opcode.INVOKE_INTERFACE,
                definingClass = densityType,
                parameters = listOf("F"),
                returnType = "I",
                location = MatchAfterImmediately(),
            ),
            methodCall(
                opcode = Opcode.INVOKE_VIRTUAL,
                parameters = listOf(),
                returnType = "I",
                location = MatchAfterWithin(3),
            ),
        ),
    ).match()

    val scrollerScrollStateField = invokeSuspend.instructionMatches[0].getFieldAccessed()
    val tabInfoLeftField = invokeSuspend.instructionMatches[1].getFieldAccessed()
    val densityRoundToPxMethod = invokeSuspend.instructionMatches[2].getMethodCalled()
    val tabInfoWidthField = invokeSuspend.instructionMatches[3].getFieldAccessed()
    val scrollStateMaxValueMethod = invokeSuspend.instructionMatches[5].getMethodCalled()
    val scrollStateType = scrollerScrollStateField.type
    check(scrollStateMaxValueMethod.definingClass == scrollStateType) {
        "Expected maxValue method on $scrollStateType, got $scrollStateMaxValueMethod"
    }

    val animateScrollToMethod = AutoScrollerAnimateCallFingerprint.match()
        .instructionMatches[0].getMethodCalled()
    check(animateScrollToMethod.definingClass == scrollStateType) {
        "Expected animateScrollTo method on $scrollStateType, got $animateScrollToMethod"
    }

    val scrollValueLookup = Fingerprint(
        definingClass = scrollStateType,
        name = animateScrollToMethod.name,
        parameters = animateScrollToMethod.parameterTypes.map { it.toString() },
        returnType = "Ljava/lang/Object;",
        filters = listOf(
            fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = scrollStateType),
            opcode(Opcode.CHECK_CAST, location = MatchAfterImmediately()),
        ),
    ).match()
    val scrollStateValueField = scrollValueLookup.instructionMatches[0].getFieldAccessed()
    val intStateImplType =
        ((scrollValueLookup.instructionMatches[1].instruction as ReferenceInstruction).reference as TypeReference).type

    val setIntValueMethod = Fingerprint(
        definingClass = scrollStateType,
        parameters = listOf("I"),
        returnType = "V",
        filters = listOf(
            methodCall(
                opcode = Opcode.INVOKE_VIRTUAL,
                definingClass = intStateImplType,
                parameters = listOf("I"),
                returnType = "V",
            ),
        ),
    ).match().instructionMatches[0].getMethodCalled()

    listOf(
        scrollerScrollStateField,
        tabInfoLeftField,
        tabInfoWidthField,
        scrollStateValueField,
    ).forEach { check(AccessFlags.PUBLIC.isSet(it.accessFlags)) { "$it is not public" } }
    listOf(
        densityRoundToPxMethod,
        scrollStateMaxValueMethod,
        setIntValueMethod,
    ).forEach { check(AccessFlags.PUBLIC.isSet(it.accessFlags)) { "$it is not public" } }

    wireBridges(
        scrollerType = scrollerType,
        scrollerScrollStateField = scrollerScrollStateField,
        tabInfoType = tabInfoType,
        tabInfoLeftField = tabInfoLeftField,
        tabInfoWidthField = tabInfoWidthField,
        densityType = densityType,
        densityRoundToPxMethod = densityRoundToPxMethod,
        scrollStateType = scrollStateType,
        scrollStateMaxValueMethod = scrollStateMaxValueMethod,
        scrollStateValueField = scrollStateValueField,
        intStateImplType = intStateImplType,
        setIntValueMethod = setIntValueMethod,
    )

    hookInitialPlacement(scrollerType = scrollerType)
}

private fun wireBridges(
    scrollerType: String,
    scrollerScrollStateField: FieldReference,
    tabInfoType: String,
    tabInfoLeftField: FieldReference,
    tabInfoWidthField: FieldReference,
    densityType: String,
    densityRoundToPxMethod: MethodReference,
    scrollStateType: String,
    scrollStateMaxValueMethod: MethodReference,
    scrollStateValueField: FieldReference,
    intStateImplType: String,
    setIntValueMethod: MethodReference,
) {
    replaceSignedOutBridge(SEARCH_TAB_SCROLL, "scrollState", locals = 1) {
        """
            check-cast p0, $scrollerType
            iget-object v0, p0, $scrollerScrollStateField
            return-object v0
        """
    }
    replaceSignedOutBridge(SEARCH_TAB_SCROLL, "maxScroll", locals = 1) {
        """
            check-cast p0, $scrollStateType
            invoke-virtual {p0}, $scrollStateMaxValueMethod
            move-result v0
            return v0
        """
    }
    replaceSignedOutBridge(SEARCH_TAB_SCROLL, "tabLeftPx", locals = 1) {
        """
            check-cast p0, $tabInfoType
            check-cast p1, $densityType
            iget v0, p0, $tabInfoLeftField
            invoke-interface {p1, v0}, $densityRoundToPxMethod
            move-result v0
            return v0
        """
    }
    replaceSignedOutBridge(SEARCH_TAB_SCROLL, "tabWidthPx", locals = 1) {
        """
            check-cast p0, $tabInfoType
            check-cast p1, $densityType
            iget v0, p0, $tabInfoWidthField
            invoke-interface {p1, v0}, $densityRoundToPxMethod
            move-result v0
            return v0
        """
    }
    replaceSignedOutBridge(SEARCH_TAB_SCROLL, "setScrollValue", locals = 1) {
        """
            check-cast p0, $scrollStateType
            iget-object v0, p0, $scrollStateValueField
            check-cast v0, $intStateImplType
            invoke-virtual {v0, p1}, $setIntValueMethod
            return-void
        """
    }
}

private fun hookInitialPlacement(scrollerType: String) {
    val placement = Fingerprint(
        parameters = listOf("Ljava/lang/Object;"),
        returnType = "Ljava/lang/Object;",
        filters = listOf(
            fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = scrollerType, type = "Ljava/lang/Object;"),
            methodCall(
                opcode = Opcode.INVOKE_STATIC,
                definingClass = "Lkotlin/jvm/internal/Intrinsics;",
                name = "areEqual",
                parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
                returnType = "Z",
                location = MatchAfterImmediately(),
            ),
            fieldAccess(
                opcode = Opcode.IPUT_OBJECT,
                definingClass = scrollerType,
                type = "Ljava/lang/Object;",
                location = MatchAfterWithin(4),
            ),
            opcode(Opcode.NEW_INSTANCE, location = MatchAfterWithin(3)),
            fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(3)),
            methodCall(
                definingClass = AUTO_SCROLLER_COROUTINE,
                name = "<init>",
                location = MatchAfterImmediately(),
            ),
        ),
    ).match()

    val iputMatch = placement.instructionMatches[2]
    val iputInsn = iputMatch.instruction as TwoRegisterInstruction
    val selectedTabReg = iputInsn.registerA
    val scrollerReg = iputInsn.registerB
    val lastSelectedField = iputMatch.getFieldAccessed()
    check(AccessFlags.PUBLIC.isSet(lastSelectedField.accessFlags)) {
        "$lastSelectedField is not public"
    }

    val newInstanceType =
        ((placement.instructionMatches[3].instruction as ReferenceInstruction).reference as TypeReference).type
    check(newInstanceType == AUTO_SCROLLER_COROUTINE) {
        "Expected new-instance $AUTO_SCROLLER_COROUTINE, got $newInstanceType"
    }

    val densityGetInsn = placement.instructionMatches[4].instruction as TwoRegisterInstruction
    val thisReg = densityGetInsn.registerB
    val densityField = placement.instructionMatches[4].getFieldAccessed()
    check(densityField.definingClass == placement.classDef.type) {
        "Unexpected density field owner: $densityField"
    }

    val initCall = placement.instructionMatches[5].instruction
    val (tabInfoReg, tabGroupWidthReg) = when (initCall) {
        is RegisterRangeInstruction -> {
            check(initCall.startRegister + 1 == scrollerReg) {
                "Unexpected scroller register in range init call"
            }
            (initCall.startRegister + 2) to (initCall.startRegister + 3)
        }
        is FiveRegisterInstruction -> {
            check(initCall.registerD == scrollerReg) {
                "Unexpected scroller register in init call"
            }
            initCall.registerE to initCall.registerF
        }
        else -> error("Unexpected coroutine <init> instruction: $initCall")
    }

    val unitField = placement.method.instructions.lastOrNull {
        it.opcode == Opcode.SGET_OBJECT &&
            ((it as ReferenceInstruction).reference as FieldReference).type == "Lkotlin/Unit;"
    }?.let { (it as ReferenceInstruction).reference as FieldReference }
        ?: error("Missing kotlin.Unit field load in ${placement.method}")

    val method = placement.method
    val scratch = method.findFreeRegister(iputMatch.index)
    val liveRegs = setOf(scrollerReg, tabInfoReg, tabGroupWidthReg, thisReg, selectedTabReg)
    check(scratch !in liveRegs) { "findFreeRegister returned live register v$scratch" }
    check(listOf(scrollerReg, tabInfoReg, tabGroupWidthReg, scratch).all { it < 16 }) {
        "Hook registers exceed invoke-static 4-bit range in ${MethodUtil.getShorty(method.parameterTypes, method.returnType)}"
    }

    method.addInstructions(
        iputMatch.index,
        """
            iget-object v$scratch, v$scrollerReg, $lastSelectedField
            if-nez v$scratch, :tweakbox_animate
            iput-object v$selectedTabReg, v$scrollerReg, $lastSelectedField
            iget-object v$scratch, v$thisReg, $densityField
            invoke-static {v$scrollerReg, v$tabInfoReg, v$tabGroupWidthReg, v$scratch}, $SEARCH_TAB_SCROLL->snapInitial(Ljava/lang/Object;Ljava/lang/Object;ILjava/lang/Object;)Z
            move-result v$scratch
            if-eqz v$scratch, :tweakbox_animate
            sget-object v$scratch, $unitField
            return-object v$scratch
            :tweakbox_animate
            nop
        """.trimIndent(),
    )
}
