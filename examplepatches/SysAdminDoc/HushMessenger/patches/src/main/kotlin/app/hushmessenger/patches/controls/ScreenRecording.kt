package app.hushmessenger.patches.controls

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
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

/**
 * The recording Consumer: the one class implementing Consumer whose only instance field holds the detector, the class
 * that registers with addScreenRecordingCallback. Its accept(Object) is the hook. Merged Redex lambdas switch on an
 * extra field, so one with more fields, or a switch in accept, isn't it.
 */
private fun recordingConsumer(classes: Iterable<ClassDef>): Method? {
    val register = MemberMatch(ADD_SCREEN_RECORDING_CALLBACK)
    val detectors = codeReferrers(classes, methods = listOf(ADD_SCREEN_RECORDING_CALLBACK))
        .filter { (_, method) -> method.implementation?.instructions?.any { register.matches((it as? ReferenceInstruction)?.reference) } == true }
        .map { it.first.type }.distinct()
    val detector = detectors.singleOrNull() ?: return null
    return classes.filter { cls ->
        JAVA_CONSUMER in cls.interfaces &&
            cls.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }.map { it.type } == listOf(detector)
    }.mapNotNull { cls ->
        cls.methods.singleOrNull { it.name == "accept" && it.isInstanceVoid() && it.recordingParams() == listOf("Ljava/lang/Object;") }
            ?.takeIf { accept -> accept.implementation!!.instructions.none { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH } }
    }.singleOrNull()
}

/** The recording sites allow_screenshot takes beside the screenshot ones. Each named class keeps its name in every 588 build. */
internal fun findScreenRecordingSites(classes: Iterable<ClassDef>): List<Method> {
    val named = setOf(SCREEN_RECORD_OBSERVER, CHAT_HEAD_SERVICE, INSTANTS_FILTER_SHEET)
    val sites = classes.filter { it.type in named }.flatMap { it.methods }
        .filter { it.isRecordingObserver() || it.isChatHeadSecureStep() || it.isInstantsSheetLock() }
    return sites + listOfNotNull(recordingConsumer(classes))
}
