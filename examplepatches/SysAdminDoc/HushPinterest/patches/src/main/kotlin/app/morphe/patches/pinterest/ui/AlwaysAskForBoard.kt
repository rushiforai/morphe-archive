/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.freeLocalsAt
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val WHAT = "Board order when saving: Always ask for a board"

internal const val SAVE_TO_BOARD = "$EXTENSION_PACKAGE/ui/SaveToBoard;"
internal const val OPENS_PICKER_HOOK = "$SAVE_TO_BOARD->opensPicker(Ljava/lang/Object;)Z"
internal const val ASKS_FOR_BOARD_HOOK = "$SAVE_TO_BOARD->asksForBoard()Z"
internal const val DECLINES_QUICKSAVE_HOOK = "$SAVE_TO_BOARD->declinesQuicksave(Ljava/lang/Object;)Z"
internal const val SKIPS_HOLIDAY_SAVE_HOOK = "$SAVE_TO_BOARD->skipsHolidaySave()Z"

/** The test that sends Save to your profile, read by one method that returns FULL, PARTIAL or CONTROL. */
internal const val BOARD_RESTRICT = "pinner_actionability_board_restrict"

/** Logged by the method every pin page and repin save goes through (14.46.0 `r040.c`). */
internal const val QUICK_SAVE_SWITCH = "ap_android_new_user_disable_quick_save"

/** The extra that carries the board picker's navigation; the grid's save opens the picker with it. */
internal const val PICKER_EXTRA = "com.pinterest.EXTRA_BOARD_CREATE_OR_PICKER_NAVIGATION_OBJECT"

/** Pinterest's quick save experience, which saves a pin page's pin to your profile with no sheet. */
internal const val QUICKSAVE_EXPERIENCE = "ANDROID_QUICKSAVE"

/** The feed whose pins the router saves to its featured board with no sheet, when the server says so. */
internal const val HOLIDAY_FINDS = "feed_holiday_finds"

/** The server's save mode for [HOLIDAY_FINDS] that saves without the sheet. */
private const val PIN_ICON = "PIN_ICON"

private const val FUNCTION0_INVOKE = "Lkotlin/jvm/functions/Function0;->invoke()Ljava/lang/Object;"
private const val PICKER_NAVIGATION = "Lcom/pinterest/feature/board/BoardCreateOrPickerNavigation;"
private const val BOARDLESS = "BOARDLESS"
private val INTERFACE_CALLS = setOf(Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE)
private val STATIC_CALLS = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)

/**
 * Where a Save tap skips the Save to sheet on 14.46.0, found without changing anything.
 *
 * [router] is the method a pin page's Save and a repin go through: past its board saves, one spot
 * ([routerAt]) asks two flags (Pinterest's board-restrict test at FULL, and the account's save
 * setting at Save to profile) and saves to your profile when either is set, else calls the sheet's
 * opener in [picker] at [pickerCall]. [grid] is the save from a grid, a long press and the other
 * pin actions: at [gridAt] it saves to your profile when the test is at FULL, else goes to
 * [gridPicker], which opens the sheet. [quicksave] answers whether an experience runs at a spot; a
 * pin page whose quick save experience runs saves to your profile without either path.
 * [routerFree], [gridFree] and [checkFree] are the scratch registers each spot's answer goes in,
 * picked here so nothing changes when one can't be found. [holiday] is the router's save for a pin
 * from the Holiday finds feed, ahead of [routerAt], or null in a build whose router has none.
 */
internal class AlwaysAskTargets(
    val router: Method,
    val routerAt: Int,
    val picker: Int,
    val pickerCall: Int,
    val grid: Method,
    val gridAt: Int,
    val gridPicker: Int,
    val quicksave: Method,
    val routerFree: Int,
    val gridFree: Int,
    val checkFree: Int,
    val holiday: HolidaySave?,
)

/**
 * The router's Holiday finds save: [at] is the `if-eqz` on whether the pin came from [HOLIDAY_FINDS],
 * [target] where it jumps when it didn't (Pinterest's usual path), and [free] the scratch register.
 */
internal class HolidaySave(val at: Int, val target: Int, val free: Int)

private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference

private fun MethodReference.sameAs(other: MethodReference) = definingClass == other.definingClass &&
    name == other.name && returnType == other.returnType && parameters() == other.parameters()

/** True when only falling through from the instruction before reaches instruction [at]. */
private fun ControlFlow.onlyFallsInto(at: Int) = normal.indices.none { from -> from != at - 1 && at in normal[from] } &&
    at > 0 && at in normal[at - 1] && exceptional.none { at in it }

/** The method that reads [BOARD_RESTRICT] and answers its enum, the one whose names hold FULL. */
private fun BytecodePatchContext.boardRestrict(): Method = methodsWithString(BOARD_RESTRICT).filter { method ->
    !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() &&
        classDefByOrNull(method.returnType)?.fields?.any { it.name == "FULL" && it.type == method.returnType } == true
}.toList().one("$WHAT: the board-restrict test")

/** The router's spot: two `if-nez` onto a profile save, then the opener's `invoke()` and a `return-void`. */
private fun routerSpot(method: Method): Triple<Int, Int, Int>? {
    if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.implementation == null) return null
    val body = method.instructions()
    val flow = ControlFlow.of(method)
    val spots = (2 until body.size - 1).filter { call ->
        body[call].opcode in INTERFACE_CALLS && body[call].reference().toString() == FUNCTION0_INVOKE &&
            body[call + 1].opcode == Opcode.RETURN_VOID &&
            body[call - 1].opcode == Opcode.IF_NEZ && body[call - 2].opcode == Opcode.IF_NEZ &&
            flow.normal[call - 1].first() == flow.normal[call - 2].first() &&
            profileSaveFrom(body, flow.normal[call - 1].first(), method.definingClass)
    }
    val call = spots.singleOrNull() ?: return null
    if (!flow.onlyFallsInto(call - 1) || !flow.onlyFallsInto(call)) return null
    return Triple(call - 2, body[call].passed().single(), call)
}

/**
 * The router's Holiday finds save: [HOLIDAY_FINDS] loaded and compared by a static call answering a
 * boolean, then an `if-eqz` on the answer whose fall through reads the server's [PIN_ICON] save mode.
 * Answers the `if-eqz` and where it jumps, null when the router never names the feed, and throws
 * when it names it in some other shape, since that save would skip the sheet unasked.
 */
private fun holidaySpot(method: Method): Pair<Int, Int>? {
    val body = method.instructions()
    val names = body.indices.filter {
        body[it].opcode in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) &&
            (body[it].reference() as? StringReference)?.string == HOLIDAY_FINDS
    }
    if (names.isEmpty()) return null
    val flow = ControlFlow.of(method)
    val spots = names.filter { k ->
        val compare = body.getOrNull(k + 1)
        val asked = compare?.reference() as? MethodReference
        val result = body.getOrNull(k + 2) as? OneRegisterInstruction
        val branch = body.getOrNull(k + 3) as? OneRegisterInstruction
        compare != null && compare.opcode in STATIC_CALLS && asked?.returnType == "Z" && asked.parameterTypes.size == 2 &&
            (body[k] as OneRegisterInstruction).registerA in compare.passed() &&
            result != null && body[k + 2].opcode == Opcode.MOVE_RESULT &&
            branch != null && body[k + 3].opcode == Opcode.IF_EQZ && branch.registerA == result.registerA &&
            flow.onlyFallsInto(k + 2) && flow.onlyFallsInto(k + 3) &&
            body.drop(k + 4).take(20).any { it.opcode == Opcode.SGET_OBJECT && (it.reference() as? FieldReference)?.name == PIN_ICON }
    }
    val at = (spots.singleOrNull() ?: throw PatchException(
        "$WHAT: ${method.definingClass}->${method.name} names $HOLIDAY_FINDS but doesn't save its pins the way 14.46.0 does",
    )) + 3
    val target = flow.normal[at].singleOrNull { it != at + 1 }
        ?: throw PatchException("$WHAT: the $HOLIDAY_FINDS check in ${method.definingClass}->${method.name} has nowhere to jump")
    return at to target
}

/** True when the code from [start] saves to your profile: a static call into [owner], then BOARDLESS. */
private fun profileSaveFrom(body: List<Instruction>, start: Int, owner: String): Boolean {
    val ahead = body.drop(start).take(30)
    val save = ahead.indexOfFirst { it.opcode in STATIC_CALLS && (it.reference() as? MethodReference)?.definingClass == owner }
    return save >= 0 && ahead.drop(save).any { it.opcode == Opcode.SGET_OBJECT && (it.reference() as? FieldReference)?.name == BOARDLESS }
}

/**
 * The grid save's spot: the board-restrict answer compared with FULL by an `if-ne` whose branch
 * opens the sheet (a static call taking the picker's navigation) and whose fall through saves to
 * your profile through the router's class.
 */
private fun gridSpot(method: Method, restrict: MethodReference, routerClass: String): Pair<Int, Int>? {
    if (method.implementation == null) return null
    val body = method.instructions()
    val full = "${restrict.returnType}->FULL:${restrict.returnType}"
    val spots = (3 until body.size).filter { at ->
        val compare = body[at] as? TwoRegisterInstruction
        val result = body[at - 2] as? OneRegisterInstruction
        val constant = body[at - 1] as? OneRegisterInstruction
        body[at].opcode == Opcode.IF_NE && compare != null && result != null && constant != null &&
            (body[at - 3].reference() as? MethodReference)?.sameAs(restrict) == true &&
            body[at - 2].opcode == Opcode.MOVE_RESULT_OBJECT && body[at - 1].opcode == Opcode.SGET_OBJECT &&
            body[at - 1].reference().toString() == full &&
            setOf(compare.registerA, compare.registerB) == setOf(result.registerA, constant.registerA)
    }
    val at = spots.singleOrNull() ?: return null
    val flow = ControlFlow.of(method)
    val picker = flow.normal[at].first()
    val opens = body.drop(picker).take(40).any {
        it.opcode in STATIC_CALLS && PICKER_NAVIGATION in ((it.reference() as? MethodReference)?.parameters() ?: emptyList())
    }
    if (!opens || !profileSaveFrom(body.subList(0, picker), at + 1, routerClass)) return null
    return at to picker
}

/**
 * The quick save check: the one static method taking a spot's id as a String and an experience,
 * from the enum whose names hold [QUICKSAVE_EXPERIENCE], answering whether that experience runs
 * there (it parses the id and reads the experience's value).
 */
private fun BytecodePatchContext.quicksaveCheck(): Method {
    val checks = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_PACKAGE)) return@classDefForEach
        for (method in owner.methods) {
            if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "Z" || method.implementation == null) continue
            val types = method.parameters()
            if (types.size != 2 || types[0] != "Ljava/lang/String;") continue
            val experience = types[1]
            if (classDefByOrNull(experience)?.fields?.any { it.name == QUICKSAVE_EXPERIENCE && it.type == experience } != true) continue
            val calls = method.calls()
            if (calls.any { it.definingClass == "Ljava/lang/Integer;" && it.name == "parseInt" } &&
                calls.any { it.definingClass == experience && it.name == "value" && it.returnType == "I" }
            ) checks += method
        }
    }
    return checks.one("$WHAT: the check whether an experience runs at a spot")
}

/** Finds [AlwaysAskTargets]; throws naming what it couldn't find. */
internal fun BytecodePatchContext.alwaysAskTargets(): AlwaysAskTargets {
    val restrict = boardRestrict()
    val routers = methodsWithString(QUICK_SAVE_SWITCH).filter { method -> method.calls().any { it.sameAs(restrict) } }
        .mapNotNull { method -> routerSpot(method)?.let { method to it } }.toList()
    val (router, spot) = routers.one("$WHAT: the save that asks the board-restrict test and opens the sheet")
    val grids = classDefByStrings(PICKER_EXTRA).flatMap { it.methods }
        .filter { method -> method.calls().any { it.sameAs(restrict) } }
        .mapNotNull { method -> gridSpot(method, restrict, router.definingClass)?.let { method to it } }.toList()
    val (grid, gridSpot) = grids.one("$WHAT: the grid's save that asks the board-restrict test")
    val quicksave = quicksaveCheck()
    val first = ControlFlow.of(quicksave).normal
    if (first.any { 0 in it }) throw PatchException("$WHAT: something in ${quicksave.definingClass}->${quicksave.name} jumps to its start")
    val (routerAt, picker, pickerCall) = spot
    val routerFree = router.freeLocalsAt("$WHAT: the router", routerAt, 1,
        targets = listOf(pickerCall), highest = 255, reads = listOf(picker)).single()
    val gridFree = grid.freeLocalsAt("$WHAT: the grid's save", gridSpot.first, 1,
        targets = listOf(gridSpot.second), highest = 255).single()
    // const/4 names v15 at most.
    val checkFree = quicksave.freeLocalsAt("$WHAT: the quick save check", 0, 1).single()
    val holiday = holidaySpot(router)?.let { (at, target) ->
        // It goes in after the router's own hook, so it has to sit ahead of it.
        if (at >= routerAt || target >= routerAt) throw PatchException("$WHAT: the router's $HOLIDAY_FINDS save comes after its sheet opener")
        val free = router.freeLocalsAt("$WHAT: the router's $HOLIDAY_FINDS save", at, 1, targets = listOf(target), highest = 255)
        HolidaySave(at, target, free.single())
    }
    return AlwaysAskTargets(router, routerAt, picker, pickerCall, grid, gridSpot.first, gridSpot.second, quicksave,
        routerFree, gridFree, checkFree, holiday)
}

/**
 * Asks the extension at each spot. The router and the grid jump to their own sheet code on a yes;
 * the quick save check answers no for [QUICKSAVE_EXPERIENCE] on a yes. The router's Holiday finds
 * save, on a yes, jumps where its check does for any other feed, on to the sheet. Every scratch
 * register is one nothing reads from that spot on.
 */
internal fun BytecodePatchContext.installAlwaysAsk(targets: AlwaysAskTargets) {
    val routerFree = targets.routerFree
    val gridFree = targets.gridFree
    val checkFree = targets.checkFree
    // The experience is the check's last parameter, after the spot's id: p1 of a static method.
    val experience = targets.quicksave.implementation!!.registerCount - 1

    val router = mutable(targets.router)
    router.addInstructionsAtControlFlowLabel(targets.routerAt, """
        invoke-static/range { v${targets.picker} .. v${targets.picker} }, $OPENS_PICKER_HOOK
        move-result v$routerFree
        if-nez v$routerFree, :hush_always_ask
    """, ExternalLabel("hush_always_ask", router.getInstruction(targets.pickerCall)))
    // Ahead of the hook above, so going in second moves nothing it placed.
    targets.holiday?.let { holiday ->
        router.addInstructionsAtControlFlowLabel(holiday.at, """
            invoke-static {}, $SKIPS_HOLIDAY_SAVE_HOOK
            move-result v${holiday.free}
            if-nez v${holiday.free}, :hush_holiday_skipped
        """, ExternalLabel("hush_holiday_skipped", router.getInstruction(holiday.target)))
    }

    val grid = mutable(targets.grid)
    grid.addInstructionsAtControlFlowLabel(targets.gridAt, """
        invoke-static {}, $ASKS_FOR_BOARD_HOOK
        move-result v$gridFree
        if-nez v$gridFree, :hush_always_ask
    """, ExternalLabel("hush_always_ask", grid.getInstruction(targets.gridPicker)))

    val check = mutable(targets.quicksave)
    check.addInstructionsWithLabels(0, """
        invoke-static/range { v$experience .. v$experience }, $DECLINES_QUICKSAVE_HOOK
        move-result v$checkFree
        if-eqz v$checkFree, :hush_quicksave_kept
        const/4 v$checkFree, 0x0
        return v$checkFree
    """, ExternalLabel("hush_quicksave_kept", check.getInstruction(0)))
}
