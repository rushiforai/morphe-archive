package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * Allow screenshots also covers screen recordings (#262). Messenger locks two windows the screenshot hooks never reach,
 * and it reports a recording to the chat on its own paths. Every site here is a void method Messenger keeps for that one
 * job, so the screenshot switch returns from it at its first instruction, the way it does for the other sites.
 */

/** Before Android 15 Messenger learns of a new screen recording from the media store, through this observer. */
internal const val SCREEN_RECORD_OBSERVER = "Lcom/facebook/screenshot/ScreenRecordContentObserver;"

/** The chat head service. A bubble showing a protected chat gets this intent extra, and the service locks its window. */
internal const val CHAT_HEAD_SERVICE = "Lcom/facebook/messaging/chatheads/service/ChatHeadService;"
internal const val SCREENSHOT_BLOCKED_EXTRA = "com.facebook.orca.chatheads.EXTRA_SCREENSHOT_BLOCKED"
private const val GET_BOOLEAN_EXTRA = "Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z"

/** The Instants viewer's filter details sheet. It locks its own dialog's window and the viewer's window under it. */
internal const val INSTANTS_FILTER_SHEET =
    "Lcom/facebook/messaging/quicksnap/consumption/viewer/uicomponents/MsgrInstantsFilterDetailsSheet;"
private const val WINDOW_ADD_FLAGS = "Landroid/view/Window;->addFlags(I)V"
private const val WINDOW_SECURE_FLAG = 0x2000

/**
 * Android 15's screen recording callback. The chat's screenshot detector registers one Consumer with it, and on a
 * recording that stops after the chat was on screen that Consumer has the detector post its notice to the chat.
 */
internal const val ADD_SCREEN_RECORDING_CALLBACK =
    "Landroid/view/WindowManager;->addScreenRecordingCallback(Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)I"
internal const val JAVA_CONSUMER = "Ljava/util/function/Consumer;"

private fun Method.recordingParams() = parameterTypes.map { it.toString() }

private fun Method.recordingRefs() =
    implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }.orEmpty()

private fun Method.recordingStrings() =
    implementation?.instructions?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.orEmpty()

private fun Method.isInstanceVoid() = implementation != null && returnType == "V" && !AccessFlags.STATIC.isSet(accessFlags)

/** The observer's own onChange(boolean, Uri). */
internal fun Method.isRecordingObserver() = definingClass == SCREEN_RECORD_OBSERVER && name == "onChange" &&
    isInstanceVoid() && recordingParams() == listOf("Z", "Landroid/net/Uri;")

/** The service's (Intent) step that reads the extra and hands it to the bubble window. */
internal fun Method.isChatHeadSecureStep() = definingClass == CHAT_HEAD_SERVICE && isInstanceVoid() &&
    recordingParams() == listOf("Landroid/content/Intent;") && SCREENSHOT_BLOCKED_EXTRA in recordingStrings() &&
    GET_BOOLEAN_EXTRA in recordingRefs()

/** The sheet's no-argument step that adds FLAG_SECURE to the windows. */
internal fun Method.isInstantsSheetLock() = definingClass == INSTANTS_FILTER_SHEET && isInstanceVoid() &&
    parameterTypes.isEmpty() && implementation!!.instructions.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == WINDOW_SECURE_FLAG } &&
    WINDOW_ADD_FLAGS in recordingRefs()

private const val RECORDING_OBJECT = "Ljava/lang/Object;"

/** A Redex merged lambda's case field, read at the top of its methods to pick which lambda's body runs. */
private const val MERGED_CASE_FIELD = "\$t"

private fun Method.isRecordingAccept() = name == "accept" && isInstanceVoid() && recordingParams() == listOf(RECORDING_OBJECT) &&
    implementation!!.instructions.none { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH }

/** The case field a merged lambda's accept reads first off this, into the register it then branches on, or null. */
private fun Method.mergedCaseRead(): TwoRegisterInstruction? {
    val first = implementation?.instructions?.firstOrNull() ?: return null
    val field = (first as? ReferenceInstruction)?.reference as? FieldReference ?: return null
    if (first.opcode != Opcode.IGET || field.definingClass != definingClass || field.name != MERGED_CASE_FIELD || field.type != "I") return null
    return (first as TwoRegisterInstruction).takeIf { it.registerB == implementation!!.registerCount - 2 }
}

/** Where the detector's part of a merged recording Consumer starts, and the class it casts its held object to. */
internal class RecordingEntry(val at: Int, val selector: Int, val detector: String)

/**
 * 589's Redex merged the recording Consumer with another lambda: the class holds `$t` and one Object, and accept
 * branches on `$t` before anything else. The detector's case is the one taken when `$t` is zero, and it's the only one
 * that reads the Object back as the detector. The other lambda's case has to keep running, so the switch goes where the
 * detector's case starts, and it can reuse the `$t` register there, which holds zero on that path whichever way it goes.
 */
internal fun Method.recordingDetectorEntry(): RecordingEntry? {
    if (!isRecordingAccept()) return null
    val read = mergedCaseRead() ?: return null
    val code = implementation!!.instructions.toList()
    val branch = code.getOrNull(1) ?: return null
    if ((branch.opcode != Opcode.IF_EQZ && branch.opcode != Opcode.IF_NEZ) || (branch as OneRegisterInstruction).registerA != read.registerA) return null
    val jump = code.branchTarget(1)
    if (jump <= 2) return null
    // On if-eqz the jump is the zero case; on if-nez the fall-through is.
    val entry = if (branch.opcode == Opcode.IF_EQZ) jump else 2
    val self = implementation!!.registerCount - 2
    val casts = code.indices.mapNotNull { at ->
        val held = (code[at] as? ReferenceInstruction)?.reference as? FieldReference
        val cast = code.getOrNull(at + 1)
        if (code[at].opcode != Opcode.IGET_OBJECT || held == null || held.definingClass != definingClass || held.type != RECORDING_OBJECT ||
            (code[at] as TwoRegisterInstruction).registerB != self || cast?.opcode != Opcode.CHECK_CAST ||
            (cast as OneRegisterInstruction).registerA != (code[at] as TwoRegisterInstruction).registerA) return@mapNotNull null
        at to (cast as ReferenceInstruction).reference.toString()
    }
    val zeroCase = if (entry == jump) jump until code.size else 2 until jump
    if (casts.isEmpty() || casts.any { it.first !in zeroCase }) return null
    val detector = casts.map { it.second }.distinct().singleOrNull() ?: return null
    // Nothing else may land where the case starts, so the zero in the case register holds for every way in.
    val landings = code.indices.count { code[it] is OffsetInstruction && code.branchTarget(it) == entry }
    if (landings != (if (entry == jump) 1 else 0)) return null
    return RecordingEntry(entry, read.registerA, detector)
}

/** Whether this is a merged lambda's accept, which takes the switch at its detector case and never at its first instruction. */
internal fun Method.isMergedRecordingAccept() = isRecordingAccept() && mergedCaseRead() != null

/**
 * The switch at the detector's case: on yes the case returns before the detector hears of the recording, on no it runs
 * as Messenger wrote it. The branch that picked the case lands on the check.
 */
internal fun MutableMethod.injectMergedRecordingAccept() {
    val entry = recordingDetectorEntry() ?: throw PatchException("Messenger controls: ${hookId()} isn't a recording Consumer this patch knows")
    addInstructionsAtControlFlowLabel(entry.at, """
        invoke-static {}, $SETTINGS->allowScreenshot()Z
        move-result v${entry.selector}
        if-eqz v${entry.selector}, :stock_recording
        return-void
    """.trimIndent(), ExternalLabel("stock_recording", getInstruction(entry.at)))
}

/**
 * The recording Consumer, of the classes implementing Consumer whose accept(Object) has no switch in it. 588's held the
 * detector, the one class that registers with addScreenRecordingCallback, as its only instance field, and its whole
 * accept is the hook. 589's is a merged lambda (see [recordingDetectorEntry]) whose zero case casts its Object to the
 * detector.
 */
private fun recordingConsumer(classes: Iterable<ClassDef>): Method? {
    val register = MemberMatch(ADD_SCREEN_RECORDING_CALLBACK)
    val detectors = codeReferrers(classes, methods = listOf(ADD_SCREEN_RECORDING_CALLBACK))
        .filter { (_, method) -> method.implementation?.instructions?.any { register.matches((it as? ReferenceInstruction)?.reference) } == true }
        .map { it.first.type }.distinct()
    val detector = detectors.singleOrNull() ?: return null
    return classes.filter { JAVA_CONSUMER in it.interfaces }.mapNotNull { cls ->
        val fields = cls.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }.map { "${it.name}:${it.type}" }.sorted()
        val accept = cls.methods.singleOrNull { it.name == "accept" && it.isInstanceVoid() && it.recordingParams() == listOf(RECORDING_OBJECT) }
            ?.takeIf { it.isRecordingAccept() } ?: return@mapNotNull null
        when {
            fields.size == 1 && fields.single().endsWith(":$detector") && !accept.isMergedRecordingAccept() -> accept
            fields.size == 2 && "$MERGED_CASE_FIELD:I" in fields && fields.count { it.endsWith(":$RECORDING_OBJECT") } == 1 &&
                accept.recordingDetectorEntry()?.detector == detector -> accept
            else -> null
        }
    }.singleOrNull()
}

/** The recording sites allow_screenshot takes beside the screenshot ones. Each named class keeps its name in every 589 build. */
internal fun findScreenRecordingSites(classes: Iterable<ClassDef>): List<Method> {
    val named = setOf(SCREEN_RECORD_OBSERVER, CHAT_HEAD_SERVICE, INSTANTS_FILTER_SHEET)
    val sites = classes.filter { it.type in named }.flatMap { it.methods }
        .filter { it.isRecordingObserver() || it.isChatHeadSecureStep() || it.isInstantsSheetLock() }
    return sites + listOfNotNull(recordingConsumer(classes))
}
