// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.booking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HOOK = "Lapp/zaxor/extension/booking/BookingHooks;"
private const val URI = "Landroid/net/Uri;"
private const val BUILDER = "Landroid/net/Uri\$Builder;"
private const val MODIFIER = "Landroidx/compose/ui/Modifier;"
private val target = Compatibility(
    name = "Booking", packageName = "com.booking", description = "Booking.com travel and accommodation",
    apkFileType = ApkFileType.APKS, appIconColor = 0x003B95, formFactor = FormFactor.MOBILE,
    signatures = setOf("6ac8c8a9e6f36e14e52a0a0515a36b7066e720a1b0c8a1b059e0781750a87199"),
    targets = listOf(AppTarget(version = "71.8.1", versionCodes = mapOf(SupportedAbi.ARM64_V8A to 32257), minSdk = 32)),
)
private val startup = Fingerprint(
    definingClass = "Lcom/booking/BookingApplication;", strings = listOf("booking_app_startup"),
    returnType = "V", parameters = emptyList(),
)

private fun skipHook(reason: String) {
    java.util.logging.Logger.getLogger("Booking").warning("Booking 32257: skipped $reason")
}

internal fun validRegisters(count: Int, vararg registers: Int): Boolean =
    registers.all { it in 0 until count && it <= 15 } && registers.toSet().size == registers.size

private fun MutableMethod.callIndex(owner: String, name: String, result: String): Int? =
    instructions.withIndex().singleOrNull { (_, ins) ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == owner && ref.name == name && ref.returnType == result
    }?.index

private fun startupSite(): Pair<MutableMethod, Int>? {
    val boot = startup.methodOrNull ?: return null
    if (boot.name != "onCreate" || AccessFlags.STATIC.isSet(boot.accessFlags) ||
        (boot.implementation?.registerCount ?: 0) < 1) return null
    // The skip-full-init process has already returned. No temporary register is needed.
    val position = boot.callIndex("Lcom/booking/images/ImagesModule;", "prewarm", "V") ?: return null
    return boot to position
}

private fun MutableMethod.resultEdit(owner: String, call: String, hook: String, type: String): (() -> Unit)? {
    val index = callIndex(owner, call, type) ?: return null
    val invoke = instructions.elementAt(index)
    val ref = (invoke as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (invoke.opcode !in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) ||
        ref.parameterTypes.isNotEmpty()) return null
    val move = instructions.elementAtOrNull(index + 1)
    if (move !is OneRegisterInstruction || move.opcode != Opcode.MOVE_RESULT_OBJECT ||
        move.registerA !in 0 until (implementation?.registerCount ?: 0) || move.registerA > 255) return null
    val reg = "v${move.registerA}"
    return { addInstructions(index + 2, "invoke-static/range {$reg .. $reg}, $HOOK->$hook($type)$type\nmove-result-object $reg") }
}

val bookingHub = patch(
    name = "Booking Travel Controls",
    description = "Adds local controls to Booking Settings with a launcher shortcut and an optional floating button.",
    default = true,
) {
    compatibleWith(target)
    category("Booking · Settings")
    extendWith("extensions/booking.mpe")
    execute {
        val (boot, position) = startupSite() ?: return@execute skipHook("Hub startup")
        boot.addInstructions(position, "invoke-static/range {p0 .. p0}, $HOOK->install(Landroid/app/Application;)V")
    }
}

private val propertyLink = Fingerprint(returnType = "Ljava/lang/Object;", parameters = emptyList(),
    strings = listOf("/app_link/hotel/", "checkin", "checkout"))
private val confirmationLink = Fingerprint(returnType = "V", strings = listOf("/app_link/hotel/", "booking_confirmation"))

val stayPrivacy = patch(
    name = "Booking Stay Details Privacy",
    description = "Optionally omit dates, guest counts, child ages and room details from shared property links.",
    default = true,
) {
    compatibleWith(target)
    category("Booking · Sharing")
    dependsOn(bookingHub)
    execute {
        val (boot, position) = startupSite() ?: return@execute skipHook("feature startup")
        val property = propertyLink.methodOrNull ?: return@execute skipHook("property link")
        val confirmation = confirmationLink.methodOrNull ?: return@execute skipHook("confirmation link")
        if (property == confirmation) return@execute skipHook("overlapping links")
        val edits = listOf(property, confirmation).map {
            it.resultEdit(BUILDER, "build", "property", URI) ?: return@execute skipHook("hotel URI result")
        }
        edits.forEach { it() }
        boot.addInstructions(position, "invoke-static {}, $HOOK->datesApplied()V")
    }
}

private val attractionShare = Fingerprint(
    definingClass = "Lcom/booking/attractions/deeplink/intent/AttractionDetailsShareWebIntentKt;",
    returnType = "Landroid/content/Intent;",
    parameters = listOf("Lcom/booking/attractions/deeplink/contract/AttractionDetailsWebContract;"),
    strings = listOf("android.intent.action.SEND", "android.intent.extra.TEXT", "text/plain"),
)

val attractionPrivacy = patch(
    name = "Booking Attraction Schedule Privacy",
    description = "Optionally remove the visit date and time slot from shared attraction links.",
    default = true,
) {
    compatibleWith(target)
    category("Booking · Sharing")
    dependsOn(bookingHub)
    execute {
        val (boot, position) = startupSite() ?: return@execute skipHook("feature startup")
        val method = attractionShare.methodOrNull ?: return@execute skipHook("attractionShare")
        val intent = "Landroid/content/Intent;"
        val at = method.callIndex(intent, "putExtra", intent)
            ?: return@execute skipHook("${method.name} call site")
        val call = method.instructions.elementAt(at) as? FiveRegisterInstruction
        val ref = (call as? ReferenceInstruction)?.reference as? MethodReference
        val string = "Ljava/lang/String;"
        if (call == null || call.opcode != Opcode.INVOKE_VIRTUAL || call.registerCount != 3 ||
            ref?.parameterTypes?.map { it.toString() } != listOf(string, string) ||
            !validRegisters(method.implementation?.registerCount ?: 0, call.registerC, call.registerD, call.registerE) ||
            at <= (method.callIndex("Lkotlin/jvm/functions/Function1;", "invoke", "Ljava/lang/Object;") ?: Int.MAX_VALUE)
        ) return@execute skipHook("attraction share payload changed")
        // The callback has already received the original URL. Change only the outgoing text.
        val reg = "v${call.registerE}"
        method.addInstructions(at, "invoke-static {$reg}, $HOOK->attraction($string)$string\nmove-result-object $reg")
        boot.addInstructions(position, "invoke-static {}, $HOOK->attractionApplied()V")
    }
}

private val flightShare = Fingerprint(returnType = "Ljava/lang/Object;", parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("android.intent.extra.TEXT", "android.intent.extra.TITLE"))

val flightLink = patch(
    name = "Booking Flight Link Only",
    description = "Optionally share the flight URL without the introductory sentence. Keeps the chooser and title.",
    default = true,
) {
    compatibleWith(target)
    category("Booking · Sharing")
    dependsOn(bookingHub)
    execute {
        val (boot, position) = startupSite() ?: return@execute skipHook("feature startup")
        val method = flightShare.methodOrNull ?: return@execute skipHook("flightShare")
        val type = "Ljava/lang/String;"
        val edit = method.resultEdit("Ljava/lang/StringBuilder;", "toString", "flight", type)
            ?: return@execute skipHook("flight text")
        edit()
        boot.addInstructions(position, "invoke-static {}, $HOOK->flightApplied()V")
    }
}

private val loadingStatus = Fingerprint(
    definingClass = "Lcom/booking/android/ui/widget/LoadingDialogFragment;",
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    strings = listOf("EXTRA_LOADING_MESSAGE", "EXTRA_CANCELABLE"),
)

val loadingReadable = patch(
    name = "Booking Readable Loading Status",
    description = "Optionally supplies a readable fallback when Booking's loading message is empty.",
    default = true,
) {
    compatibleWith(target)
    category("Booking · Accessibility")
    dependsOn(bookingHub)
    execute {
        val (boot, position) = startupSite() ?: return@execute skipHook("feature startup")
        val method = loadingStatus.methodOrNull ?: return@execute skipHook("loadingStatus")
        val type = "Ljava/lang/CharSequence;"
        val invoke = method.callIndex("Lbui/android/component/indicator/loading/BuiIndicatorLoading;", "setDescription", "V")
            ?: return@execute skipHook("${method.name} call site")
        val call = method.instructions.elementAt(invoke) as? FiveRegisterInstruction
        val ref = (call as? ReferenceInstruction)?.reference as? MethodReference
        if (call == null || call.opcode != Opcode.INVOKE_VIRTUAL || call.registerCount != 2 ||
            !validRegisters(method.implementation?.registerCount ?: 0, call.registerC, call.registerD) ||
            ref?.parameterTypes?.singleOrNull()?.toString() != type
        ) return@execute skipHook("loading description signature changed")
        val reg = "v${call.registerD}"
        method.addInstructions(invoke, "invoke-static {$reg}, $HOOK->loading($type)$type\nmove-result-object $reg")
        boot.addInstructions(position, "invoke-static {}, $HOOK->loadingApplied()V")
    }
}

private val recentCards = Fingerprint(
    definingClass = "Lcom/booking/appindexcomponents/recentsearches/RecentSearchTwoRowCarouselContainer;",
    parameters = listOf(MODIFIER, "Lkotlin/jvm/functions/Function1;", "Ljava/util/Map;", "Ljava/util/List;", "Z",
        "Lkotlin/jvm/functions/Function1;", "Lkotlin/jvm/functions/Function1;",
        "Lcom/booking/appindexcomponents/recentsearches/CompactRecentSearches;", "Landroidx/compose/runtime/Composer;", "I"),
    returnType = "V", filters = listOf(methodCall(definingClass = "Lkotlin/collections/CollectionsKt;", name = "take")),
)

val recentLimit = patch(
    name = "Booking Recent Search Limit",
    description = "Choose a limit of 1–9 recent searches on Home without deleting saved history.",
    default = true,
) {
    compatibleWith(target)
    category("Booking · Display")
    dependsOn(bookingHub)
    execute {
        val (boot, position) = startupSite() ?: return@execute skipHook("feature startup")
        val method = recentCards.methodOrNull ?: return@execute skipHook("recentCards")
        val at = method.callIndex("Lkotlin/collections/CollectionsKt;", "take", "Ljava/util/List;")
            ?: return@execute skipHook("${method.name} call site")
        val call = method.instructions.elementAt(at) as? FiveRegisterInstruction
        val limit = method.instructions.elementAtOrNull(at - 1)
        if (call == null || call.opcode != Opcode.INVOKE_STATIC || call.registerCount != 2 ||
            !validRegisters(method.implementation?.registerCount ?: 0, call.registerC, call.registerD) ||
            ((call as? ReferenceInstruction)?.reference as? MethodReference)?.parameterTypes?.map { it.toString() } !=
                listOf("Ljava/lang/Iterable;", "I") || limit !is NarrowLiteralInstruction || limit.narrowLiteral != 10 ||
            limit !is OneRegisterInstruction || limit.registerA != call.registerD || limit.opcode != Opcode.CONST_16
        ) return@execute skipHook("recent search limit changed")
        val reg = "v${call.registerD}"
        method.addInstructions(at, "invoke-static {$reg}, $HOOK->cardCount(I)I\nmove-result $reg")
        boot.addInstructions(position, "invoke-static {}, $HOOK->cardsApplied()V")
    }
}

private val press = Fingerprint(
    definingClass = "Lcom/booking/bui/compose/core/ui/AnimationModifierKt;", returnType = MODIFIER,
    parameters = listOf(MODIFIER, "Landroidx/compose/foundation/interaction/MutableInteractionSource;",
        "Lcom/booking/bui/compose/core/ui/PressAnimationScale;"), accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

val reducedMotion = patch(
    name = "Booking Reduced Press Motion",
    description = "Optionally skip the scale animation on Booking buttons, chips, checkboxes and radio controls.",
    default = true,
) {
    compatibleWith(target)
    category("Booking · Display")
    dependsOn(bookingHub)
    execute {
        val (boot, position) = startupSite() ?: return@execute skipHook("feature startup")
        val method = press.methodOrNull ?: return@execute skipHook("press")
        if ((method.implementation?.registerCount ?: 0) !in 4..258 || method.instructions.none() || method.name != "pressAnimation") {
            return@execute skipHook("unexpected press modifier layout")
        }
        method.addInstructionsWithLabels(0, """
            invoke-static {}, $HOOK->reduceMotion()Z
            move-result v0
            if-eqz v0, :original
            return-object p0
        """.trimIndent(), ExternalLabel("original", method.instructions.first()))
        boot.addInstructions(position, "invoke-static {}, $HOOK->motionApplied()V")
    }
}

private const val ARRANGEMENT = "Landroidx/compose/foundation/layout/Arrangement;"
private const val SPACED = "Landroidx/compose/foundation/layout/Arrangement\$SpacedAligned;"
private val spacedBy = Fingerprint(
    definingClass = ARRANGEMENT, parameters = listOf("F"), returnType = SPACED,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)
private val staySummary = Fingerprint(
    definingClass = "Lcom/booking/bookingprocess/compose/components/BpBS1BookingSummaryKt;",
    strings = listOf("BpBS1BookingSummary"), returnType = "V",
)
private val rentalSummary = Fingerprint(
    definingClass = "Lcom/booking/cars/bookingsummary/presentation/compose/BookingSummaryPageKt;",
    strings = listOf("bookingSummaryContent", "carCard"), returnType = "V",
)

private fun MutableMethod.summaryEdit(hook: String, dp: Float, factory: String): (() -> Unit)? {
    val index = callIndex("Landroidx/compose/foundation/layout/ColumnKt;", "columnMeasurePolicy",
        "Landroidx/compose/foundation/layout/ColumnMeasurePolicy;") ?: return null
    val column = instructions.elementAt(index) as? FiveRegisterInstruction
    val start = instructions.elementAtOrNull(index - 1)
    val field = (start as? ReferenceInstruction)?.reference as? FieldReference
    if (column == null || column.opcode != Opcode.INVOKE_STATIC || column.registerCount != 4 ||
        start !is OneRegisterInstruction || start.opcode != Opcode.SGET_OBJECT ||
        field?.definingClass != "Landroidx/compose/ui/Alignment\$Companion;" || field.name != "Start" ||
        start.registerA != column.registerD || !validRegisters(implementation?.registerCount ?: 0, column.registerC, column.registerD,
            column.registerE, column.registerF)
    ) return null
    // Start overwrites the scratch register on both paths before the original column call.
    val scratch = "v${column.registerD}"
    return { addInstructionsWithLabels(index - 1, """
        invoke-static {}, $HOOK->$hook()Z
        move-result $scratch
        if-eqz $scratch, :original
        const $scratch, ${dp.toRawBits()}
        invoke-static {$scratch}, $ARRANGEMENT->$factory(F)$SPACED
        move-result-object v${column.registerC}
    """.trimIndent(), ExternalLabel("original", start)) }
}

val summarySpacing = patch(
    name = "Booking Summary Spacing",
    description = "Set vertical gaps between sections on the first stay summary and the car rental summary.",
    default = true,
) {
    compatibleWith(target)
    category("Booking · Accessibility")
    dependsOn(bookingHub)
    execute {
        val (boot, position) = startupSite() ?: return@execute skipHook("feature startup")
        val factory = spacedBy.methodOrNull?.name ?: return@execute skipHook("spacing factory")
        if (!factory.startsWith("spacedBy-")) return@execute skipHook("spacing factory changed")
        val stay = staySummary.methodOrNull?.summaryEdit("spaceStay", 8f, factory)
            ?: return@execute skipHook("stay summary")
        val rental = rentalSummary.methodOrNull?.summaryEdit("spaceRental", 24f, factory)
            ?: return@execute skipHook("rental summary")
        stay()
        rental()
        boot.addInstructions(position, "invoke-static {}, $HOOK->spacingApplied()V")
    }
}

val bookingClone = patch(
    name = "Booking Isolated Travel Profile",
    description = "Install a separate com.booking.x0r instance with independent provider authorities and local permissions.",
    default = false,
) {
    compatibleWith(target)
    category("Booking · Packaging")
    execute {
        document("AndroidManifest.xml").use { manifest -> isolateProfile(manifest.documentElement) }
    }
}
