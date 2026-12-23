/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.enableCapability
import app.morphe.patches.telegram.misc.extension.enableStatus
import app.morphe.patches.telegram.misc.extension.freeLocalsAt
import app.morphe.patches.telegram.misc.extension.handleTargets
import app.morphe.patches.telegram.misc.extension.parameterRegisterNumber
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.resolveSendRequestGate
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.patches.telegram.misc.settings.settingsPatch
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.ControlFlow
import app.morphe.util.definitionReaches
import app.morphe.util.namedRegisters
import app.morphe.util.indexOfFirstInstruction
import app.morphe.util.indexOfFirstInstructionReversed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.util.names.origRef
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origString
import app.morphe.util.names.origType
import app.morphe.util.names.origDescriptor
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy

private const val PATCH = "Disable analytics"

private const val ANALYTICS = "$EXTENSION_PACKAGE/misc/Analytics;"

/**
 * Ghost mode's answer to every request and its callback on the way out: true keeps a read receipt,
 * story view, typing or online status back, and a typing status's callback gets an error answer.
 */
internal const val GHOST_MODE = "$EXTENSION_PACKAGE/misc/GhostMode;"
internal const val GHOST_MODE_DROP = "$GHOST_MODE->drop(Ljava/lang/Object;Ljava/lang/Object;)Z"

/** How a held read goes out: ConnectionsManager.getInstance(account).sendRequest(request, callback, 0). */
private const val CONNECTIONS = "Lorg/telegram/tgnet/ConnectionsManager;"
private const val CONNECTIONS_INSTANCE = "$CONNECTIONS->getInstance(I)$CONNECTIONS"
private const val CONNECTIONS_SEND =
    "$CONNECTIONS->sendRequest(Lorg/telegram/tgnet/TLObject;Lorg/telegram/tgnet/RequestDelegate;I)I"

/**
 * Power off account and Receive only mode: the connection manager, the request and its callback, and
 * true keeps the request on the phone, with the callback told it failed.
 */
internal const val ACCOUNT_GUARD = "$EXTENSION_PACKAGE/misc/AccountGuard;"
internal const val ACCOUNT_GUARD_DROP = "$ACCOUNT_GUARD->drop(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z"

/**
 * Delete account (#71): account.deleteAccount, built and sent the way a held read goes out, with
 * Telegram's request callback for the answer and its error's text for a refusal.
 */
internal const val DELETE_ACCOUNT = "$EXTENSION_PACKAGE/misc/DeleteAccount;"
internal const val DELETE_ACCOUNT_REQUEST = "Lorg/telegram/tgnet/tl/TL_account\$deleteAccount;"
internal const val DELETE_REASON = "$DELETE_ACCOUNT_REQUEST->reason:Ljava/lang/String;"
internal const val REQUEST_CALLBACK = "Lorg/telegram/tgnet/RequestDelegate;"
internal const val REQUEST_ERROR = "Lorg/telegram/tgnet/TLRPC\$TL_error;"
private const val REQUEST_ERROR_TEXT = "$REQUEST_ERROR->text:Ljava/lang/String;"
private const val CALLBACK_RUN = "run(Lorg/telegram/tgnet/TLObject;$REQUEST_ERROR)V"

/** A channel's batch of read metrics: how long each post stayed on screen as you scrolled. */
internal const val REPORT_READ_METRICS = "Lorg/telegram/tgnet/TLRPC\$TL_messages_reportReadMetrics;"

/**
 * The channel view's send method: takes the read metrics gathered since the last send and sends
 * them as `messages.reportReadMetrics`. Its class is renamed in every build, so it's found by the
 * request it builds.
 */
internal object SendReadMetricsFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(newInstance(REPORT_READ_METRICS)),
)

/**
 * Keeps Telegram's usage reports on the phone.
 *
 * Telegram 13.0 dropped the old storage report (logDeviceStats), so there's nothing left to stop there.
 * Read metrics were added on 2026-10-01, when Telegram's own request log on a signed-in phone showed
 * `messages.reportReadMetrics` going out as a channel was scrolled. One method builds it, and it
 * asks the extension just before, with the batch in hand. View counts are a separate request and
 * stay as they are. Premium screen views, item taps, accepts and canceled purchases carry four
 * verified interaction types. Their guards skip only the telemetry send, keeping billing callbacks
 * and all other operations. The camera's `android_dual_camera` report (13.0.1: whether dual camera
 * works, with Build.MANUFACTURER + MODEL, sent when the server sets collectDeviceStats) is skipped
 * the same way; the camera still saves its own dual-camera state after it. Each place stands
 * alone, and the patch log names any missing target.
 * Each successful hook also sets its
 * own build flag, so settings and diagnostic reports show which targets remain covered.
 *
 * Neither the Play nor the telegram.org build carries Firebase Crashlytics or Sessions, so there's
 * no crash or session reporter to stop. Firebase app init, Installations, Messaging and
 * DataTransport stay as they are, so push registration doesn't change.
 */
@Suppress("unused")
val disableAnalyticsPatch = bytecodePatch(
    name = PATCH,
    description = "Stops Telegram from reporting how you use the app, like how long you read channel posts and what you" +
        " tap on Premium screens, and keeps the camera from reporting your phone's maker and model. " +
        "Messages, calls and notifications work as before. On by default. Turn it off in " +
        "HushTelegram settings > Privacy, where Receive only mode, Power off accounts, Instant lock, Don't notify " +
        "contacts, Duress passcode with its Decoy accounts, and Clean photos sent as files also live, all off by " +
        "default. Telegram can see most of these, and those have a red ! in settings.",
    default = true,
) {
    category("Privacy")
    dependsOn(settingsPatch, telegramExtensionPatch)
    compatibleWith(*AppCompatibilities.telegram())

    execute {
        requireStatusMethod("disableAnalytics")
        requireStatusMethod("readMetrics")
        AppLogEvent.entries.forEach { requireStatusMethod(it.capability) }
        requireStatusMethod("ghostMode")
        requireStatusMethod("receiveOnly")
        requireStatusMethod("powerOff")
        requireStatusMethod("instantLock")
        controlHook(INSTANT_LOCK, "autoLockIn", listOf("I"), "I")
        requireStatusMethod("quietSignUp")
        requireStatusMethod("sessionDevice")
        controlHook(QUIET_SIGN_UP, "noJoinedNotifications", listOf("I"), "Z")
        controlHook(GHOST_MODE, "drop", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "Z")
        controlHook(GHOST_MODE, "sendRequest", listOf("I", "Ljava/lang/Object;", "Ljava/lang/Object;"), "Z")
        controlHook(ACCOUNT_GUARD, "drop", listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"), "Z")
        requireStatusMethod("deleteAccount")
        controlHook(DELETE_ACCOUNT, "request", listOf("Ljava/lang/String;"), "Ljava/lang/Object;")
        controlHook(DELETE_ACCOUNT, "requestDelegate", emptyList(), "Ljava/lang/Class;")
        controlHook(DELETE_ACCOUNT, "sendRequest", listOf("I", "Ljava/lang/Object;", "Ljava/lang/Object;"), "Z")
        controlHook(DELETE_ACCOUNT, "errorText", listOf("Ljava/lang/Object;"), "Ljava/lang/String;")
        requireStatusMethod("duressWipe")
        controlHook(DURESS_WIPE, "enter", listOf("Ljava/lang/String;"), "V")
        controlHook(DURESS_WIPE, "afterCheck", listOf("I"), "Z")
        requireStatusMethod("sentPhotoDetails")
        controlHook(SENT_PHOTOS, "clean", listOf("Ljava/lang/String;"), "Ljava/lang/String;")

        val metrics = SendReadMetricsFingerprint.methodOrNull
        val metricsMissing = metrics?.skipReadMetricsWhen("$ANALYTICS->skipReadMetrics(Ljava/util/List;)Z", dryRun = true)
        val premium = resolveAppLogHooks()

        handleTargets(PATCH, "usage reports", Report.entries) { report ->
            when (report) {
                Report.READ_METRICS -> metrics.let { method ->
                    if (method == null) "no method builds $REPORT_READ_METRICS"
                    else if (metricsMissing != null) metricsMissing
                    else method.skipReadMetricsWhen("$ANALYTICS->skipReadMetrics(Ljava/util/List;)Z").also { missing ->
                        if (missing == null) enableCapability("readMetrics")
                    }
                }
                else -> {
                    val event = report.premium!!
                    val hook = premium[event]
                    if (hook == null) "no verified ${event.type} report builder"
                    else {
                        hook.method.addInstructionsAtControlFlowLabel(hook.index, hook.code,
                            ExternalLabel("hush_continue", hook.method.getInstruction(hook.continuation)))
                        // Spelled out per event: PatchStatusWiringTest reads each flag from the source.
                        when (event) {
                            AppLogEvent.SHOW -> enableCapability("premiumPromoShow")
                            AppLogEvent.TAP -> enableCapability("premiumPromoTap")
                            AppLogEvent.ACCEPT -> enableCapability("premiumPromoAccept")
                            AppLogEvent.FAIL -> enableCapability("premiumPromoFail")
                            AppLogEvent.DUAL_CAMERA -> enableCapability("dualCameraReport")
                        }
                        null
                    }
                }
            }
        }

        // Ghost mode stands on its own: a build without the gate keeps every other report stopped.
        val ghost = resolveSendRequestGate(GHOST_MODE_DROP)
        if (ghost.missing == null) {
            ghost.apply(GHOST_MODE_DROP)
            enableCapability("ghostMode")
            if (writeHeldReadSend()) {
                writeReadsMenu()
                writeFolderReads()
            }
        } else {
            patchLog.warning("$PATCH: ${ghost.missing}. The patch goes on without Ghost mode.")
        }

        // The per-account guard is a second gate on the same send, with the same stand-alone rule.
        val guard = resolveSendRequestGate(ACCOUNT_GUARD_DROP)
        if (guard.missing == null) {
            guard.apply(ACCOUNT_GUARD_DROP)
            enableCapability("receiveOnly")
            enableCapability("powerOff")
        } else {
            patchLog.warning("$PATCH: ${guard.missing}. The patch goes on without Receive only mode and Power off accounts.")
        }

        // Instant lock stands on its own as well: a build whose lock checks moved keeps the rest.
        val lock = try {
            resolveInstantLock()
        } catch (unfit: PatchException) {
            patchLog.warning("$PATCH: ${unfit.message}. The patch goes on without Instant lock.")
            null
        }
        if (lock != null) {
            lock.forEach { it.apply() }
            enableCapability("instantLock")
        }

        // So does Don't notify contacts, which only touches the sign-up request.
        val quiet = try {
            resolveQuietSignUp()
        } catch (unfit: PatchException) {
            patchLog.warning("$PATCH: ${unfit.message}. The patch goes on without Don't notify contacts.")
            null
        }
        if (quiet != null) {
            quiet.apply()
            enableCapability("quietSignUp")
        }

        // The device in Active sessions too, which only touches ConnectionsManager.init.
        val device = try {
            resolveSessionDevice()
        } catch (unfit: PatchException) {
            patchLog.warning("$PATCH: ${unfit.message}. The patch goes on without the device in Active sessions.")
            null
        }
        if (device != null) {
            device.apply()
            enableCapability("sessionDevice")
        }

        // And Delete account, which needs only the request and the send.
        if (writeDeleteAccount()) enableCapability("deleteAccount")

        // Duress passcode only wraps Telegram's passcode check, so a build where that moved keeps the rest.
        val duress = try {
            resolveDuressWipe()
        } catch (unfit: PatchException) {
            patchLog.warning("$PATCH: ${unfit.message}. The patch goes on without Duress passcode.")
            null
        }
        if (duress != null) {
            applyDuressWipe(duress)
            enableCapability("duressWipe")
        }

        // Clean photos sent as files only passes the file send's path through, so it stands alone too.
        val photos = try {
            resolveSentPhotos()
        } catch (unfit: PatchException) {
            patchLog.warning("$PATCH: ${unfit.message}. The patch goes on without Clean photos sent as files.")
            null
        }
        if (photos != null) {
            photos.apply()
            enableCapability("sentPhotoDetails")
        }

        // Decoy accounts hang on the duress passcode and hide accounts everywhere or not at all.
        val decoy = if (duress == null) null else try {
            resolveDecoyAccounts()
        } catch (unfit: PatchException) {
            patchLog.warning("$PATCH: ${unfit.message}. The patch goes on without Decoy accounts.")
            null
        }
        if (decoy != null) {
            applyDecoyAccounts(decoy)
            enableCapability("decoyAccounts")
        }

        enableStatus("disableAnalytics")
    }
}

/**
 * Lets Ghost mode send a read it held back, after a reply or from the read receipts button (#69).
 * A build whose send can't be reached keeps Ghost mode, with held reads staying held: false then.
 */
private fun BytecodePatchContext.writeHeldReadSend(): Boolean {
    return try {
        requireReachable(CONNECTIONS_INSTANCE, true)
        requireReachable(CONNECTIONS_SEND, false)
        writeStub(GHOST_MODE, "sendRequest", 5, """
            invoke-static { p0 }, $CONNECTIONS_INSTANCE
            move-result-object v0
            check-cast p1, Lorg/telegram/tgnet/TLObject;
            check-cast p2, Lorg/telegram/tgnet/RequestDelegate;
            const/4 v1, 0x0
            invoke-virtual { v0, p1, p2, v1 }, $CONNECTIONS_SEND
            const/4 v0, 0x1
            return v0
        """)
        true
    } catch (unreachable: PatchException) {
        patchLog.warning("$PATCH: ${unreachable.message}. Ghost mode keeps held reads on the phone.")
        false
    }
}

/**
 * Puts Send read receipts in each chat's menu at the top, for that chat's held read (#69). A build
 * whose chat menu moved keeps Ghost mode and the chat list's button.
 */
private fun BytecodePatchContext.writeReadsMenu() {
    val site = try {
        resolveReadsMenu(PATCH)
    } catch (unfit: PatchException) {
        patchLog.warning("$PATCH: ${unfit.message}. Ghost mode goes on without Send read receipts in the chat menu.")
        return
    }
    installReadsMenu(site)
}

/** Send read receipts under Mark all as read in a folder tab's long-press menu (#65). */
private fun BytecodePatchContext.writeFolderReads() {
    val site = try {
        resolveFolderReads()
    } catch (unfit: PatchException) {
        patchLog.warning("$PATCH: ${unfit.message}. Ghost mode goes on without Send read receipts in the folder tab menu.")
        return
    }
    installFolderReads(site)
}

/**
 * Gives Delete account its request, callback type, send and error text (#71). The request is the
 * old account.deleteAccount, a reason and nothing else, which Telegram 13.2 still sends from its
 * sign-in screen. False, with a warning, for a build that moved any of it.
 */
private fun BytecodePatchContext.writeDeleteAccount(): Boolean = try {
    // The extension answers with a Proxy that knows only the callback's one method.
    val callback = tgClassDefByOrNull(REQUEST_CALLBACK)
    controlShape(callback != null && AccessFlags.PUBLIC.isSet(callback.accessFlags) &&
        AccessFlags.INTERFACE.isSet(callback.accessFlags) &&
        callback.methods.map { "${it.origName}${it.origDescriptor}" } == listOf(CALLBACK_RUN),
        "Telegram's request callback changed")
    for ((reference, static) in listOf(CONNECTIONS_INSTANCE to true, CONNECTIONS_SEND to false,
        "$DELETE_ACCOUNT_REQUEST-><init>()V" to false, DELETE_REASON to false, REQUEST_ERROR_TEXT to false)) {
        requireReachable(reference, static)
    }
    writeStub(DELETE_ACCOUNT, "request", 2, """
        new-instance v0, $DELETE_ACCOUNT_REQUEST
        invoke-direct { v0 }, $DELETE_ACCOUNT_REQUEST-><init>()V
        iput-object p0, v0, $DELETE_REASON
        return-object v0
    """)
    writeStub(DELETE_ACCOUNT, "requestDelegate", 1, """
        const-class v0, $REQUEST_CALLBACK
        return-object v0
    """)
    writeStub(DELETE_ACCOUNT, "sendRequest", 5, """
        invoke-static { p0 }, $CONNECTIONS_INSTANCE
        move-result-object v0
        check-cast p1, Lorg/telegram/tgnet/TLObject;
        check-cast p2, $REQUEST_CALLBACK
        const/4 v1, 0x0
        invoke-virtual { v0, p1, p2, v1 }, $CONNECTIONS_SEND
        const/4 v0, 0x1
        return v0
    """)
    writeStub(DELETE_ACCOUNT, "errorText", 1, """
        check-cast p0, $REQUEST_ERROR
        iget-object p0, p0, $REQUEST_ERROR_TEXT
        return-object p0
    """)
    true
} catch (unfit: PatchException) {
    patchLog.warning("$PATCH: ${unfit.message}. The patch goes on without Delete account.")
    false
}

/** The reports Telegram sends about how the app is used. */
private enum class Report(val premium: AppLogEvent? = null) {
    READ_METRICS, PREMIUM_SHOW(AppLogEvent.SHOW), PREMIUM_TAP(AppLogEvent.TAP),
    PREMIUM_ACCEPT(AppLogEvent.ACCEPT), PREMIUM_FAIL(AppLogEvent.FAIL), DUAL_CAMERA(AppLogEvent.DUAL_CAMERA),
}

/**
 * Puts [hook] in front of the `new-instance` of `messages.reportReadMetrics`, handing it the batch
 * the method has just found not empty. On true the method returns without building or sending
 * anything; the hook has emptied the batch, as Telegram does after a send.
 *
 * 13.4 first moves the batch into short lists of one chat's reads, empties the batch, and
 * builds one request per list, each cast to a List right above its request. The hook gets that
 * list, and on true the method returns before any request goes out, the rest of the lists with it.
 *
 * @return why the method couldn't be hooked, or null once it has been
 */
private fun MutableMethod.skipReadMetricsWhen(hook: String, dryRun: Boolean = false): String? {
    val request = indexOfFirstInstruction {
        opcode == Opcode.NEW_INSTANCE && (this as ReferenceInstruction).reference.origString() == REPORT_READ_METRICS
    }
    val check = if (request < 0) -1 else indexOfFirstInstructionReversed(request) {
        opcode == Opcode.INVOKE_VIRTUAL && (this as ReferenceInstruction).reference.origString() == "Ljava/util/ArrayList;->isEmpty()Z"
    }
    val cast = (request - 1).takeIf { at ->
        at >= 0 && getInstruction(at).let { it.opcode == Opcode.CHECK_CAST && (it as ReferenceInstruction).reference.origString() == "Ljava/util/List;" }
    }
    val from = when {
        check >= 0 && request - check <= 3 -> check
        cast != null -> cast
        else -> return "the read metrics sender doesn't check its batch just before building $REPORT_READ_METRICS"
    }
    val pending = if (from == check) (getInstruction(check) as FiveRegisterInstruction).registerC
        else (getInstruction(from) as OneRegisterInstruction).registerA
    val overwritten = (from + 1 until request).any { (getInstruction(it) as? OneRegisterInstruction)?.registerA == pending }
    if (pending > 15 || overwritten) {
        return "the read metrics sender's batch isn't in a register the hook can pass on at $REPORT_READ_METRICS"
    }
    val answer = freeLocalsAt(PATCH, request, 1, highest = 255).single()
    if (dryRun) return null
    addInstructionsAtControlFlowLabel(
        request,
        """
            invoke-static {v$pending}, $hook
            move-result v$answer
            if-eqz v$answer, :hush_send
            return-void
            :hush_send
            nop
        """,
    )
    return null
}

internal const val SAVE_APP_LOG = "Lorg/telegram/tgnet/TLRPC\$TL_help_saveAppLog;"
private const val APP_EVENT = "Lorg/telegram/tgnet/TLRPC\$TL_inputAppEvent;"
internal const val LOG_DUAL_CAMERA = "Lorg/telegram/messenger/ApplicationLoader;->logDualCamera(ZZ)V"
internal const val APP_LOADER_INSTANCE =
    "Lorg/telegram/messenger/ApplicationLoader;->applicationLoaderInstance:Lorg/telegram/messenger/ApplicationLoader;"

/**
 * The `help.saveAppLog` events the switch stops, each with the payload its builder must carry: the
 * JSON type of its data, a key that data must name, and the extension method asked before the send.
 * [after] is a stock call the send continues into before the builder returns.
 */
internal enum class AppLogEvent(
    val type: String, val capability: String, val parameters: List<String>, val data: String, val key: String? = null,
    val hook: String = "skipPremiumAppLog", val after: String? = null,
) {
    SHOW("premium.promo_screen_show", "premiumPromoShow", listOf("Ljava/lang/String;"), "TL_jsonObject", "source"),
    TAP("premium.promo_screen_tap", "premiumPromoTap", listOf("I", "I"), "TL_jsonObject", "item"),
    ACCEPT("premium.promo_screen_accept", "premiumPromoAccept", emptyList(), "TL_jsonNull"),
    FAIL("premium.promo_screen_fail", "premiumPromoFail", emptyList(), "TL_jsonNull"),
    // The camera reports whether the phone handles dual camera, with its maker and model, when the
    // server's collectDeviceStats flag asks for it. Saving that state on the phone stays.
    DUAL_CAMERA("android_dual_camera", "dualCameraReport", listOf("Z"), "TL_jsonObject", "device",
        hook = "skipDeviceAppLog", after = LOG_DUAL_CAMERA),
}
internal data class AppLogHook(val method: MutableMethod, val index: Int, val continuation: Int, val code: String)

/** Exact payload literals select these builders; operational and unknown app-log events aren't selected. */
internal fun BytecodePatchContext.resolveAppLogHooks(): Map<AppLogEvent, AppLogHook> {
    val candidates = AppLogEvent.entries.associateWith { mutableListOf<Method>() }
    forEachClassMentioning(Mention.reference(SAVE_APP_LOG)) { classDef ->
        if (classDef.origType.startsWith("Lapp/hushtelegram/extension/")) return@forEachClassMentioning
        for (method in classDef.methods) {
            val instructions = method.appLogInstructions()
            if (instructions.none { it.opcode == Opcode.NEW_INSTANCE && it.appLogReference() == SAVE_APP_LOG }) continue
            for (event in AppLogEvent.entries) if (instructions.any { it.appLogString() == event.type }) candidates.getValue(event) += method
        }
    }
    val hooks = mutableMapOf<AppLogEvent, AppLogHook>()
    for ((event, matches) in candidates) {
        promoShape(matches.size <= 1, "ambiguous ${event.type} builder")
        val found = matches.singleOrNull() ?: continue
        val method = tgMutableClassDefBy(found.definingClass).methods.single { it.origName == found.origName && it.origReturnType == found.origReturnType &&
            it.parameterTypes.map { type -> type.toString() } == found.parameterTypes.map { type -> type.toString() } }
        val instructions = method.appLogInstructions()
        val types = instructions.indices.filter { instructions[it].opcode == Opcode.IPUT_OBJECT && instructions[it].appLogField()?.let { field ->
            field.origDefiningClass == APP_EVENT && field.origName == "type" && field.origType == "Ljava/lang/String;"
        } == true }
        promoShape(types.size == 1, "${event.type} includes other or unverified event types")
        val type = types.single()
        promoShape(type > 0 && instructions[type - 1].appLogString() == event.type &&
            instructions[type - 1].namedRegisters().single() == instructions[type].namedRegisters()[0], "${event.type} payload type assignment changed")
        val requests = instructions.indices.filter { instructions[it].opcode == Opcode.NEW_INSTANCE && instructions[it].appLogReference() == SAVE_APP_LOG }
        val events = instructions.indices.filter { instructions[it].opcode == Opcode.NEW_INSTANCE && instructions[it].appLogReference() == APP_EVENT }
        promoShape(requests.size == 1 && events.size == 1 &&
            instructions[events.single()].namedRegisters().single() == instructions[type].namedRegisters()[1], "${event.type} event/request batch changed")
        val sends = instructions.indices.filter { instructions[it].appLogCall()?.let { call ->
            call.origDefiningClass == "Lorg/telegram/tgnet/ConnectionsManager;" && call.origName == "sendRequest" &&
                call.parameterTypes.map { it.toString() } == listOf("Lorg/telegram/tgnet/TLObject;", "Lorg/telegram/tgnet/RequestDelegate;") && call.origReturnType == "I"
        } == true }
        promoShape(sends.size == 1, "${event.type} telemetry send is ambiguous")
        val send = sends.single()
        val requestRegister = instructions[requests.single()].namedRegisters().single()
        val eventRegister = instructions[events.single()].namedRegisters().single()
        promoShape(send > type && instructions[send].namedRegisters().size == 3 &&
            instructions[send].namedRegisters()[1] == requestRegister, "${event.type} request is not the object sent")
        val batch = instructions.indices.filter { instructions[it].opcode == Opcode.IGET_OBJECT && instructions[it].appLogField()?.let { field ->
            field.origDefiningClass == SAVE_APP_LOG && field.origName == "events" && field.origType == "Ljava/util/ArrayList;"
        } == true }
        promoShape(batch.size == 1 && instructions[batch.single()].namedRegisters()[1] == requestRegister &&
            instructions.getOrNull(batch.single() + 1)?.appLogCall()?.toString() == "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z" &&
            instructions[batch.single() + 1].namedRegisters() == listOf(instructions[batch.single()].namedRegisters()[0], eventRegister),
            "${event.type} no longer sends exactly the verified event")
        val data = instructions.indices.filter { instructions[it].opcode == Opcode.IPUT_OBJECT && instructions[it].appLogField()?.let { field ->
            field.origDefiningClass == APP_EVENT && field.origName == "data" && field.origType == "Lorg/telegram/tgnet/TLRPC\$JSONValue;"
        } == true }
        promoShape(data.size == 1 && instructions[data.single()].namedRegisters()[1] == eventRegister,
            "${event.type} data assignment changed")
        val dataRegister = instructions[data.single()].namedRegisters()[0]
        val dataObject = (type + 1 until data.single()).lastOrNull { instructions[it].opcode.setsRegister() &&
            instructions[it].namedRegisters().firstOrNull() == dataRegister }
        promoShape(dataObject != null && instructions[dataObject].opcode == Opcode.NEW_INSTANCE &&
            instructions[dataObject].appLogReference() == "Lorg/telegram/tgnet/TLRPC\$${event.data};" &&
            (event.key == null || instructions.any { it.appLogString() == event.key }), "${event.type} verified payload changed")
        val flow = ControlFlow.of(method)
        promoShape(flow.definitionReaches(type - 1, type, instructions[type].namedRegisters()[0]),
            "${event.type} payload type can bypass its verified literal")
        promoShape(listOf(type, data.single(), batch.single() + 1).all {
            flow.definitionReaches(events.single(), it, eventRegister)
        }, "${event.type} event identity changed before its payload or batch use")
        promoShape(flow.definitionReaches(requests.single(), batch.single(), requestRegister) &&
            flow.definitionReaches(requests.single(), send, requestRegister), "${event.type} request identity changed before sending")
        promoShape(flow.definitionReaches(dataObject!!, data.single(), dataRegister),
            "${event.type} data can bypass its verified allocation")
        promoShape(flow.definitionReaches(batch.single(), batch.single() + 1, instructions[batch.single()].namedRegisters()[0]),
            "${event.type} batch can bypass its verified read")
        promoShape(listOf(type, data.single(), batch.single() + 1).all { flow.definitionReaches(it, send) },
            "${event.type} telemetry send can bypass its verified payload or batch append")
        promoShape(flow.normal[send].size == 1, "${event.type} send continuation changed")
        val continuation = flow.normal[send].single()
        if (event != AppLogEvent.FAIL) {
            // A report that continues into a stock call must reach it straight from the send and
            // return right after, so skipping the send skips nothing else.
            val end = if (event.after == null) continuation else stockTailEnd(instructions, flow, continuation, event.after)
            promoShape(AccessFlags.STATIC.isSet(method.accessFlags) && method.origReturnType == "V" &&
                method.parameterTypes.map { it.toString() } == event.parameters &&
                end != null && instructions.getOrNull(end)?.opcode == Opcode.RETURN_VOID &&
                instructions.count { it.appLogCall()?.origName == "sendRequest" } == 1, "${event.type} is no longer a standalone report")
        } else {
            val request = requests.single()
            val cancellation = request - 1
            val cleanup = instructions[continuation]
            // 13.2's R8 narrowed the callback to the one Runnable class ever passed, which the
            // method then runs directly.
            val callback = method.parameterTypes.getOrNull(2)?.toString()
            val runs = callback == "Ljava/lang/Runnable;" || instructions.any { it.appLogCall()?.let { call ->
                call.definingClass == callback && call.name == "run" && call.parameterTypes.isEmpty() && call.returnType == "V"
            } == true }
            promoShape(method.origDefiningClass == "Lorg/telegram/messenger/BillingController;" && method.origReturnType == "V" &&
                !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.size == 3 &&
                method.parameterTypes[1].toString() == "Ljava/util/List;" && runs && instructions.getOrNull(cancellation)?.opcode == Opcode.IF_NE &&
                continuation in flow.normal[cancellation] && cleanup.opcode == Opcode.IGET_OBJECT && cleanup.appLogField()?.let { field ->
                    field.origDefiningClass == method.origDefiningClass && field.origName == "onCanceled" && field.origType == "Ljava/lang/Runnable;"
                } == true, "Premium cancellation report no longer joins billing cleanup")
            val response = instructions[cancellation].namedRegisters()[0]
            promoShape(instructions.getOrNull(cancellation - 1)?.opcode == Opcode.IF_EQZ &&
                instructions[cancellation - 1].namedRegisters() == listOf(response) &&
                flow.normal[cancellation - 1].single { it != cancellation } > continuation, "Premium success path no longer bypasses cancellation telemetry")
            val responseRead = (0 until cancellation).lastOrNull { instructions[it].opcode.setsRegister() &&
                instructions[it].namedRegisters().firstOrNull() == response }
            promoShape(responseRead != null && instructions[responseRead].opcode == Opcode.IGET && instructions[responseRead].appLogField()?.let { field ->
                field.origType == "I" && field.origDefiningClass == method.origParameterTypes.first().toString()
            } == true, "Premium fail event no longer reads the billing result")
            val responseIndex = responseRead!!
            val result = instructions[responseIndex].namedRegisters()[1]
            val resultMove = (0 until responseIndex).lastOrNull { instructions[it].opcode.setsRegister() && instructions[it].namedRegisters().firstOrNull() == result }
            promoShape(result == method.parameterRegisterNumber(0) || resultMove != null &&
                instructions[resultMove].opcode in listOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16) &&
                instructions[resultMove].namedRegisters()[1] == method.parameterRegisterNumber(0), "Premium billing result receiver changed")
            val responseCode = instructions[cancellation].namedRegisters()[1]
            val code = (0 until cancellation).lastOrNull { instructions[it].opcode.setsRegister() &&
                instructions[it].namedRegisters().firstOrNull() == responseCode }
            promoShape(code != null && (instructions[code] as? NarrowLiteralInstruction)?.narrowLiteral == 1,
                "Premium fail event is no longer the cancellation response")
        }
        val answer = method.freeLocalsAt(PATCH, send, 1, targets = listOf(continuation), highest = 255).single()
        hooks[event] = AppLogHook(method, send, continuation, """
            const-string v$answer, "${event.type}"
            invoke-static/range {v$answer .. v$answer}, $ANALYTICS->${event.hook}(Ljava/lang/String;)Z
            move-result v$answer
            if-nez v$answer, :hush_continue
        """)
    }
    return hooks
}

/**
 * Where the stock call [after], which a report's send continues into, hands over to the return: right
 * after the call, with nothing else jumping in or out. ApplicationLoader's logDualCamera only passes
 * its flags to an empty method on the app's instance, so 13.2's R8 inlined it down to the read of
 * that instance and its null check, and those two stand in for the call.
 */
private fun stockTailEnd(instructions: List<Instruction>, flow: ControlFlow, at: Int, after: String): Int? {
    val first = instructions[at]
    if (first.appLogCall()?.toString() == after) return (at + 1).takeIf { flow.normal[at] == listOf(it) }
    if (after != LOG_DUAL_CAMERA) return null
    val check = instructions.getOrNull(at + 1) ?: return null
    val inlined = first.opcode == Opcode.SGET_OBJECT && first.appLogReference() == APP_LOADER_INSTANCE &&
        check.opcode == Opcode.INVOKE_VIRTUAL && check.appLogCall()?.toString() == "Ljava/lang/Object;->getClass()Ljava/lang/Class;" &&
        check.namedRegisters() == first.namedRegisters()
    return (at + 2).takeIf { inlined && flow.normal[at] == listOf(at + 1) && flow.normal[at + 1] == listOf(it) }
}

private fun promoShape(valid: Boolean, reason: String) {
    if (!valid) throw PatchException("$PATCH: $reason; refuses changed app-log geometry before editing")
}
private fun Method.appLogInstructions(): List<Instruction> = implementation?.instructions?.toList().orEmpty()
private fun Instruction.appLogReference() = origRef()
private fun Instruction.appLogString() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.appLogField() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.appLogCall() = (this as? ReferenceInstruction)?.reference as? MethodReference
