/*
 * Ather Morphe patches.
 * Copyright 2026 pixincreate.
 * SPDX-License-Identifier: Apache-2.0
 */

package app.morphe.patches.ather.ridestories

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val RIDE_STATS = "Lapp/morphe/ather/RideStats;"

private const val MONTH_ROW = "Lcom/ather/ridestories/ui/allHighlights/composables/a;"
private const val MONTH_ROW_DATA_1350 = "Lcom/ather/ridestories/ui/allHighlights/d;"
private const val MONTH_ROW_DATA_1360 = "Lcom/ather/ridestories/ui/allHighlights/b;"
private const val MONTH_ROW_FLAG_1350 = "$MONTH_ROW_DATA_1350->d:Z"
private const val MONTH_ROW_FLAG_1360 = "$MONTH_ROW_DATA_1360->d:Z"

// Ather 13.5.1 ships the loader and click handler under l; 13.5.0 uses k.
private const val PREVIOUS_RIDES = "Lcom/ather/ridestories/ui/previousRides/l;"
private const val PREVIOUS_RIDES_1350 = "Lcom/ather/ridestories/ui/previousRides/k;"
private const val PREVIOUS_RIDES_DATA =
    "Lcom/ather/connectedplatformlib/dataModels/responseModels/PreviousRidesData;" // keywatch:ignore
private const val PREVIOUS_RIDES_1400 = "Lcom/ather/ridestories/ui/previousRides/m;"
private const val PREVIOUS_RIDES_DATA_1400 =
    "Lcom/ather/core/cuppa/dataModels/responseModels/PreviousRidesData;" // keywatch:ignore
private const val COROUTINE_CONTINUATION = "Lkotlin/coroutines/jvm/internal/c;"
private const val COROUTINE_CONTINUATION_1360 = "Lkotlin/coroutines/jvm/internal/d;"
private const val RIDE_CLICK_EVENT = "Lcom/ather/base/c;"
private const val RIDE_CLICK_EVENT_1360 = "Lcom/ather/base/d;"

private const val JAVA_LIST = "Ljava/util/List;"

/**
 * Matches the composable that draws the "Your month so far" row.
 *
 * ```
 * public final invoke(Object, Object): Object
 * ```
 */
internal object MonthSummaryFingerprint : Fingerprint(
    definingClass = MONTH_ROW,
    name = "invoke",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
)

/**
 * Matches the coroutine that loads the previous rides list.
 *
 * ```
 * public static final i(l, PreviousRidesData, c): Object
 * ```
 */
internal object PreviousRidesFingerprint : Fingerprint(
    definingClass = PREVIOUS_RIDES,
    name = "i",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf(PREVIOUS_RIDES, PREVIOUS_RIDES_DATA, COROUTINE_CONTINUATION),
)

/**
 * Matches the click handler of the previous rides list.
 *
 * ```
 * public final a(com.ather.base.c): void
 * ```
 */
internal object PreviousRideClickFingerprint : Fingerprint(
    definingClass = PREVIOUS_RIDES,
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(RIDE_CLICK_EVENT),
)

/**
 * Matches the same loader in the 13.5.0 build (`previousRides/k`).
 */
internal object PreviousRidesFingerprint1350 : Fingerprint(
    definingClass = PREVIOUS_RIDES_1350,
    name = "i",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf(PREVIOUS_RIDES_1350, PREVIOUS_RIDES_DATA, COROUTINE_CONTINUATION),
)

/**
 * Matches the same click handler in the 13.5.0 build (`previousRides/k`).
 */
internal object PreviousRideClickFp1350 : Fingerprint(
    definingClass = PREVIOUS_RIDES_1350,
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(RIDE_CLICK_EVENT),
)

/**
 * Matches the 13.6.0 loader, which moved back to `previousRides/k` and uses the `d`
 * continuation type.
 *
 * ```
 * public static final i(k, PreviousRidesData, d): Object
 * ```
 */
internal object PreviousRides1360Fingerprint : Fingerprint(
    definingClass = PREVIOUS_RIDES_1350,
    name = "i",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf(PREVIOUS_RIDES_1350, PREVIOUS_RIDES_DATA, COROUTINE_CONTINUATION_1360),
)

/**
 * Matches the 13.6.0 click handler.
 *
 * ```
 * public final a(com.ather.base.d): void
 * ```
 */
internal object PreviousRideClick1360Fingerprint : Fingerprint( // keywatch:ignore
    definingClass = PREVIOUS_RIDES_1350,
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(RIDE_CLICK_EVENT_1360),
)

/** Matches the 14.0.0 previous-rides loader in the ViewModel `m`. */
internal object PreviousRides1400Fingerprint : Fingerprint(
    definingClass = PREVIOUS_RIDES_1400,
    name = "j",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        PREVIOUS_RIDES_1400,
        PREVIOUS_RIDES_DATA_1400,
        COROUTINE_CONTINUATION_1360,
    ),
)

/** Matches the 14.0.0 previous-rides event handler in the ViewModel `m`. */
internal object PreviousRideClick1400Fingerprint : Fingerprint(
    definingClass = PREVIOUS_RIDES_1400,
    name = "g",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(RIDE_CLICK_EVENT_1360),
)

/**
 * Shows the rides recorded on this phone in the ride story screens.
 *
 * Ather keeps no rides for an incognito scooter, so the server reports a monthly total of zero
 * and sends every day of the chart at zero. The patch fills both from the ride log that
 * [RideStats] writes, and opens its own detail screen when one of those rides is tapped, because
 * Ather's screen would ask the server for a ride id the server does not know.
 *
 * Equivalent smali (verified against 13.5.1, versionCode 324), inserted after the monthly row
 * data is read:
 * ```
 * invoke-static {v12, v13}, Lapp/morphe/ather/RideStats;->adjustMonth(Ljava/lang/String;Ljava/lang/Integer;)[Ljava/lang/Object;
 * move-result-object v18
 * if-eqz v18, :morphe_month_unchanged
 * const/16 v19, 0x0
 * aget-object v12, v18, v19
 * check-cast v12, Ljava/lang/String;
 * const/16 v19, 0x1
 * aget-object v13, v18, v19
 * check-cast v13, Ljava/lang/Integer;
 * const/4 v14, 0x0
 * :morphe_month_unchanged
 * invoke-static {v11}, Lapp/morphe/ather/RideStats;->adjustChart(Ljava/util/List;)Ljava/util/List;
 * move-result-object v11
 * ```
 * inserted after the previous rides list is cast, and in place of the null list:
 * ```
 * invoke-static {v6}, Lapp/morphe/ather/RideStats;->withLocalRides(Ljava/util/List;)Ljava/util/List;
 * move-result-object v6
 * ```
 * ```
 * invoke-static {}, Lapp/morphe/ather/RideStats;->localGroups()Ljava/util/List;
 * move-result-object v10
 * ```
 * and inserted at the start of the click handler:
 * ```
 * invoke-static {p1}, Lapp/morphe/ather/RideStats;->handleRideClick(Ljava/lang/Object;)Z
 * move-result v0
 * if-eqz v0, :morphe_not_ours
 * return-void
 * :morphe_not_ours
 * ```
 */
@Suppress("unused")
val rideLogPatch = bytecodePatch(
    name = "Ride log",
    description = "Shows the rides recorded on this phone in the ride story screens, including " +
        "their detail screen.",
) {
    compatibleWith(Compatibility(name = "Ather", packageName = "com.athermobileapp"))

    extendWith("extensions/ather.mpe")

    execute {
        val monthSummary = MonthSummaryFingerprint.matchOrNull()
        if (monthSummary != null && monthSummary.method.hasMonthRowMarker()) {
            monthSummary.method.applyMonthOverrides()
        }

        val rides1400 = PreviousRides1400Fingerprint.matchOrNull()
        if (rides1400 != null) {
            rides1400.method.applyLocalRides()
            PreviousRideClick1400Fingerprint.method.interceptRideClick()
            return@execute
        }

        val rides1360 = PreviousRides1360Fingerprint.matchOrNull()
        if (rides1360 != null) {
            rides1360.method.applyLocalRides()
            PreviousRideClick1360Fingerprint.method.interceptRideClick() // keywatch:ignore
            return@execute
        }

        val rides = PreviousRidesFingerprint.matchOrNull()
        if (rides != null) {
            rides.method.applyLocalRides()
            PreviousRideClickFingerprint.method.interceptRideClick()
        } else {
            PreviousRidesFingerprint1350.method.applyLocalRides()
            PreviousRideClickFp1350.method.interceptRideClick()
        }
    }
}

/**
 * Returns whether this method still reads the old monthly row data.
 */
private fun MutableMethod.hasMonthRowMarker(): Boolean {
    val body = implementation ?: return false
    return body.instructions.any { instruction ->
        instruction.opcode == Opcode.IGET_BOOLEAN &&
            (instruction as? ReferenceInstruction)?.reference?.toString()
                ?.let { it == MONTH_ROW_FLAG_1350 || it == MONTH_ROW_FLAG_1360 } == true
    }
}

/**
 * Replaces the server's monthly figures and chart with the rides recorded on this phone.
 */
private fun MutableMethod.applyMonthOverrides() {
    val body = implementation ?: throw IllegalStateException(
        "Monthly ride summary has no body to patch.",
    )

    val monthRow = body.instructions.withIndex().firstOrNull { (_, instruction) ->
        instruction.opcode == Opcode.IGET_BOOLEAN &&
            (instruction as? ReferenceInstruction)?.reference?.toString()
                ?.let { it == MONTH_ROW_FLAG_1350 || it == MONTH_ROW_FLAG_1360 } == true
    } ?: throw IllegalStateException("Monthly ride summary does not read its row data.")
    val monthRowIndex = monthRow.index

    val modern = (monthRow.value as? ReferenceInstruction)?.reference?.toString() == MONTH_ROW_FLAG_1360
    val chartRegister = if (modern) "v1" else "v11"
    val monthRegister = if (modern) "v2" else "v12"
    val monthNumberRegister = if (modern) "v3" else "v13"
    val resultRegister = if (modern) "v31" else "v18"
    val indexRegister = if (modern) "v33" else "v19"
    val flagRegister = if (modern) "v4" else "v14"

    // Insert the chart override first, so it becomes the target of the branch below.
    addInstructions(
        monthRowIndex + 1,
        """
            invoke-static {$chartRegister}, $RIDE_STATS->adjustChart(Ljava/util/List;)Ljava/util/List;
            move-result-object $chartRegister
        """.trimIndent(),
    )

    // Then the month override. The branch skips the array unpacking and lands on the chart
    // override inserted above, which is why the label must not be declared in the smali:
    // addInstructionsWithLabels appends its own label with the same name.
    addInstructionsWithLabels(
        monthRowIndex + 1,
        """
            invoke-static {$monthRegister, $monthNumberRegister}, $RIDE_STATS->adjustMonth(Ljava/lang/String;Ljava/lang/Integer;)[Ljava/lang/Object;
            move-result-object $resultRegister
            if-eqz $resultRegister, :morphe_month_unchanged
            const/16 $indexRegister, 0x0
            aget-object $monthRegister, $resultRegister, $indexRegister
            check-cast $monthRegister, Ljava/lang/String;
            const/16 $indexRegister, 0x1
            aget-object $monthNumberRegister, $resultRegister, $indexRegister
            check-cast $monthNumberRegister, Ljava/lang/Integer;
            const/4 $flagRegister, 0x0
        """.trimIndent(),
        ExternalLabel("morphe_month_unchanged", getInstruction(monthRowIndex + 1)),
    )
}

/**
 * Falls back to the rides recorded on this phone when the server sends none.
 *
 * The list is also kept when the server does send rides, so the detail screen can still open a
 * ride the server never stored.
 */
private fun MutableMethod.applyLocalRides() {
    val body = implementation ?: throw IllegalStateException(
        "Previous rides loader has no body to patch.",
    )

    val nullListIndex = body.instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.CONST_4 &&
            (instruction as? OneRegisterInstruction)?.registerA == 10 &&
            (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 0
    }.takeIf { it >= 0 } ?: body.instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.MOVE_OBJECT &&
            (instruction as? TwoRegisterInstruction)?.let { it.registerA == 10 && it.registerB == 7 } == true
    }
    if (nullListIndex < 0) {
        throw IllegalStateException("Previous rides loader does not build an empty list.")
    }

    // The empty list is a branch target, so the injected call has to take its place.
    replaceInstruction(
        nullListIndex,
        "invoke-static {}, $RIDE_STATS->localGroups()Ljava/util/List;",
    )
    addInstructions(nullListIndex + 1, "move-result-object v10")

    // The loader casts the server list twice. Only the second cast feeds the null check below,
    // and the injected call is written against its register.
    val listIndex = body.instructions.withIndex().firstOrNull { (index, instruction) ->
        instruction.opcode == Opcode.CHECK_CAST &&
            (instruction as? ReferenceInstruction)?.reference?.toString() == JAVA_LIST &&
            (instruction as? OneRegisterInstruction)?.registerA == 6 &&
            body.instructions.elementAtOrNull(index + 1)?.opcode == Opcode.IF_EQZ
    }?.index ?: throw IllegalStateException("Previous rides loader does not read the server list.")

    addInstructions(
        listIndex + 1,
        """
            invoke-static {v6}, $RIDE_STATS->withLocalRides(Ljava/util/List;)Ljava/util/List;
            move-result-object v6
        """.trimIndent(),
    )
}

/**
 * Opens the patch's own detail screen for a ride recorded on this phone.
 */
private fun MutableMethod.interceptRideClick() {
    if (implementation == null) {
        throw IllegalStateException("Previous ride click handler has no body to patch.")
    }

    // The branch lands on the original first instruction, which is why the label must not be
    // declared in the smali: addInstructionsWithLabels appends its own label with the same name.
    addInstructionsWithLabels(
        0,
        """
            invoke-static {p1}, $RIDE_STATS->handleRideClick(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :morphe_not_ours
            return-void
        """.trimIndent(),
        ExternalLabel("morphe_not_ours", getInstruction(0)),
    )
}
