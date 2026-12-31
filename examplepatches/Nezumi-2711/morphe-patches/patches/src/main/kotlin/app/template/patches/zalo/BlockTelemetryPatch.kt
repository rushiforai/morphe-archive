package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

// Block telemetry (issue 117): Zalo's usage tracking ("ZaloAnalytics": sessions, screens, clicks and events kept in
// analytics.db, then uploaded) and Firebase Crashlytics.
//
// A second switch, off by default, blocks endpoints (issue 130): ad requests, the upload of Zalo's tracking log and Google's
// log transport; plus five quality reports: actions, app commands, network commands, calls and installs. Each one is answered where Zalo already handles "no network", "no ads" or "sent", so nothing retries and
// no local log grows. The other qos paths are left alone: zCloud's reads its answers, and the detail log and bad QR reports are
// sent by the user. Zalo Video, feed and search ads have patches of their own.
private const val TELEMETRY = "Lapp/template/extension/zalo/privacy/Telemetry;"
private const val CRASHLYTICS = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"
private val AD_ID_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
)

/** `zcv.c(time, config)`: turns the tracking on with the server's config. Skipped, it stays off as Zalo starts it. */
private object StartAnalyticsFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Lorg/json/JSONObject;"),
    filters = listOf(string("sessions_tracking"), string("screens_tracking"), string("events_tracking")),
)

/** `cep`: calls the event tracker, which also stores events while the tracking is off. */
private object StoryViewEventFingerprint : Fingerprint(
    filters = listOf(string("story_view_tracking"), methodCall(
        parameters = listOf("L", "Ljava/lang/String;", "Ljava/lang/String;", "L", "L", "I"),
        returnType = "V",
    )),
)

/** `xg6.d(Context)`: turns Crashlytics on. */
private object StartCrashlyticsFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(methodCall(definingClass = CRASHLYTICS, name = "setCrashlyticsCollectionEnabled")),
)

/** `fwt.a()`: asks for the ads of the Messages tab, at most once per interval. */
private object MessageAdsRequestFingerprint : Fingerprint(
    classFingerprint = Fingerprint(filters = listOf(string("next_req_in_millis"), string("has_ads"))),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(methodCall(name = "<init>", parameters = listOf("Ljava/lang/String;", "I"))),
)

/** `z98.T(groupId, continuation)`: asks for a community's ad. Null is its answer without a network: no ad for 30 minutes. */
private object CommunityAdsRequestFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "L"),
    filters = listOf(string("CommunityAds"), fieldAccess(name = "COMMUNITY_ADS_GET_AD")),
)

/** `tsg.l(request)`: every request of the Adtima ad SDK but its config. Null is its answer to a failed request. */
private object AdtimaRequestFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("L"),
    filters = listOf(string("sendRequest"), methodCall(parameters = listOf("Landroid/os/Bundle;"), returnType = "Landroid/os/Bundle;")),
)

/** `tsg.s(url, parameters)`: the config request of the Adtima ad SDK. */
private object AdtimaConfigRequestFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
    filters = listOf(string("sendRequestConfigSync")),
)

/** `uew.h(size, data, type, rows)`: uploads rows of the tracking log; the callback deletes them once they are sent. */
private object TrackingLogUploadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "[B", "I", "L"),
    filters = listOf(
        string("doUploadZaloTrackingLogToServer"),
        methodCall(parameters = listOf("L", "Ljava/lang/String;", "[B", "Ljava/lang/String;", "I"), returnType = "V"),
    ),
)

/** `jn3.f(request)`: the HTTP call of Google's CctTransportBackend; returns (status code, redirect, next request delay). */
private object GoogleLogTransportFingerprint : Fingerprint(
    parameters = listOf("L"),
    filters = listOf(string("CctTransportBackend"), string("Making request to: %s")),
)

/** `rh`: the action log, what the user does in the app. */
private object ActionLogFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string("ActionLog"), methodCall(name = "newSingleThreadExecutor")),
)

/** `knk.c(source)`: uploads the report of the app's commands. Its file is dropped at 1 MB. */
private object CommandReportUploadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(string("Upload QOS: src=")),
)

/** `ano`: hands the server's config of the network commands' report to the native socket. */
private object NetworkReportConfigFingerprint : Fingerprint(
    filters = listOf(string("qos_multisite@enable")),
)

/** `cbt`: uploads the log of a call (1-1, group, sound spectrum). The callback deletes the files. */
private class CallLogUploadFingerprint(method: String, parameters: List<String>) : Fingerprint(
    name = method,
    returnType = "V",
    filters = listOf(string("VoipZaloImpl.$method"), methodCall(parameters = parameters, returnType = "V")),
)

/** Submits where the app was installed from, with the phone's model, carrier and device id. */
private object InstallReportFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/analytics/CampaignTrackingReceiver;",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    filters = listOf(string("/trk")),
)

private fun MutableMethod.returnWhenBlocked() = addInstructionsWithLabels(0, """
    invoke-static {}, $TELEMETRY->isBlocked()Z
    move-result v0
    if-eqz v0, :track
    return-void
""".trimIndent(), ExternalLabel("track", getInstruction(0)))

@Suppress("unused")
val blockTelemetryPatch = patch(
    name = "Block telemetry",
    description = "Adds a setting to stop Zalo's usage tracking and Crashlytics crash reports, on by default, and " +
        "another to block ad requests, log uploads and quality reports, off by default. Always removes the two advertising ID permissions.",
    default = true,
) {
    category("Privacy & security")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.BLOCK_TELEMETRY)

        document("AndroidManifest.xml").use { document ->
            val permissions = document.getElementsByTagName("uses-permission")
            val adId = (0 until permissions.length).map { permissions.item(it) as Element }
                .filter { it.getAttribute("android:name") in AD_ID_PERMISSIONS }
            check(adId.isNotEmpty()) { "Block telemetry: no advertising ID permission in the manifest" }
            adId.forEach { it.parentNode.removeChild(it) }
        }

        check(StartAnalyticsFingerprint.matchAll(1..1).size == 1)
        val startAnalytics = StartAnalyticsFingerprint.method

        // The tracker's two instance methods: the public one, and the one for events seen before the config arrives.
        val tracker = StoryViewEventFingerprint.matchAll(1..1).single().let { match ->
            val call = match.method.getInstruction<ReferenceInstruction>(match.instructionMatches.last().index)
            call.reference as MethodReference
        }
        val eventTypes = tracker.parameterTypes.map(CharSequence::toString).drop(1).take(4)
        val trackers = mutableClassDefBy(tracker.definingClass).methods.filter {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == eventTypes
        }
        check(trackers.size == 2) { "Block telemetry: expected 2 event trackers, found ${trackers.size}" }

        check(StartCrashlyticsFingerprint.matchAll(1..1).size == 1)
        val startCrashlytics = StartCrashlyticsFingerprint.method
        val enable = StartCrashlyticsFingerprint.instructionMatches.single().index
        val enabled = startCrashlytics.getInstruction<FiveRegisterInstruction>(enable).registerD
        // Zalo reuses the register for its own "started" flag, which must stay true or its queue of crashes keeps growing.
        startCrashlytics.addInstructions(enable, """
            invoke-static {v$enabled}, $TELEMETRY->sendCrashReports(Z)Z
            move-result v$enabled
        """.trimIndent())
        startCrashlytics.addInstructions(enable + 3, "const/4 v$enabled, 0x1")

        startAnalytics.returnWhenBlocked()
        trackers.forEach { it.returnWhenBlocked() }

        val endpoints = blockEndpoints()

        registerHooks(PatchId.BLOCK_TELEMETRY, startAnalytics, startCrashlytics, *trackers.toTypedArray(), *endpoints)
        attachNezumiSettings("attachBlockTelemetry")
    }
}

/** Hooks the endpoints of the second switch and returns the hooked methods. */
private fun blockEndpoints(): Array<MutableMethod> {
    val blocked = "invoke-static {}, $TELEMETRY->areEndpointsBlocked()Z"
    val returnNull = "const/4 v0, 0x0\n        return-object v0"
    listOf(
        MessageAdsRequestFingerprint, CommunityAdsRequestFingerprint, AdtimaRequestFingerprint, AdtimaConfigRequestFingerprint,
        TrackingLogUploadFingerprint, GoogleLogTransportFingerprint,
    ).forEach { check(it.matchAll(1..1).size == 1) }

    val messageAds = MessageAdsRequestFingerprint.method
    messageAds.returnEarlyIf(blocked, "return-void")
    val adRequests = listOf(CommunityAdsRequestFingerprint, AdtimaRequestFingerprint, AdtimaConfigRequestFingerprint).map { it.method }
    adRequests.forEach { it.returnEarlyIf(blocked, returnNull) }

    // Reports the rows as sent instead of sending them: the callback's only method taking an Object is onSuccess(response).
    val upload = TrackingLogUploadFingerprint.method
    val send = TrackingLogUploadFingerprint.instructionMatches.last().index
    val sendCall = upload.getInstruction<FiveRegisterInstruction>(send)
    val callback = ((sendCall as ReferenceInstruction).reference as MethodReference).parameterTypes.first().toString()
    val onSuccess = classDefBy(callback).methods.single {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
    }
    // The last parameter (the rows) is already inside the callback, so its register is free here.
    val free = upload.implementation!!.registerCount - 1
    check(free < 16 && free !in sendCall.run { listOf(registerC, registerD, registerE, registerF, registerG) })
    upload.addInstructionsWithLabels(send, """
        $blocked
        move-result v$free
        if-eqz v$free, :send
        const/4 v$free, 0x0
        invoke-virtual {v${sendCall.registerC}, v$free}, $callback->${onSuccess.name}(Ljava/lang/Object;)V
        return-void
    """.trimIndent(), ExternalLabel("send", upload.getInstruction(send)))

    // Status 200 makes Google's library delete the logs from its queue.
    val transport = GoogleLogTransportFingerprint.method
    val response = transport.returnType
    check(classDefBy(response).methods.any {
        it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("I", "Ljava/net/URL;", "J")
    }) { "Block telemetry: no (status, redirect, delay) response in $response" }
    transport.returnEarlyIf(blocked, """
        new-instance v0, $response
        const/16 v1, 0xc8
        const/4 v2, 0x0
        const-wide/16 v3, 0x0
        invoke-direct {v0, v1, v2, v3, v4}, $response-><init>(ILjava/net/URL;J)V
        return-object v0
    """.trimIndent())

    return arrayOf(messageAds, *adRequests.toTypedArray(), upload, transport, *blockQualityReports(blocked))
}

/** Hooks the quality reports of the second switch and returns the hooked methods. */
private fun blockQualityReports(blocked: String): Array<MutableMethod> {
    listOf(
        ActionLogFingerprint, CommandReportUploadFingerprint, NetworkReportConfigFingerprint, InstallReportFingerprint,
    ).forEach { check(it.matchAll(1..1).size == 1) }

    // Add an action, save the actions, upload them: the class's only methods using its list or its executor.
    val actionLog = mutableClassDefBy(ActionLogFingerprint.method.definingClass).methods.filter { method ->
        method.name != "<clinit>" && method.returnType == "V" && method.implementation?.instructions.orEmpty().any {
            val call = (it as? ReferenceInstruction)?.reference as? MethodReference
            call?.name == "execute" || call?.definingClass == "Ljava/util/ArrayList;" && call.name == "add"
        }
    }
    check(actionLog.size == 3) { "Block telemetry: expected 3 action log methods, found ${actionLog.size}" }
    val reports = actionLog + CommandReportUploadFingerprint.method + InstallReportFingerprint.method
    reports.forEach { it.returnEarlyIf(blocked, "return-void") }

    val networkReport = NetworkReportConfigFingerprint.method
    networkReport.filterResultAfter(
        NetworkReportConfigFingerprint.instructionMatches.single().index, "$TELEMETRY->networkReport(I)I",
    )

    val text = "Ljava/lang/String;"
    val callLogs = listOf(
        CallLogUploadFingerprint("uploadCallLog", listOf(text, "L", "Ljava/util/Hashtable;", text, text, text)),
        CallLogUploadFingerprint("uploadCallGroupLog", listOf(text, "L", "Ljava/util/Hashtable;", text, text, text)),
        CallLogUploadFingerprint("uploadSpectrumLog", listOf(text, text, "L", "Ljava/util/Hashtable;", text, text, text)),
    )
    callLogs.forEach { check(it.matchAll(1..1).size == 1) }
    val callback = callLogs.first().let { match ->
        val call = match.method.getInstruction<ReferenceInstruction>(match.instructionMatches.last().index)
        (call.reference as MethodReference).parameterTypes[1].toString()
    }
    val onSuccess = classDefBy(callback).methods.single {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
    }
    callLogs.forEach { match ->
        // Reports the log as sent, which deletes its files. v0 is free: the call takes p1 and up, and nothing reads v0 after it.
        val send = match.instructionMatches.last().index
        val call = match.method.getInstruction<RegisterRangeInstruction>(send)
        val types = ((call as ReferenceInstruction).reference as MethodReference).parameterTypes.map(CharSequence::toString)
        val callbackRegister = call.startRegister + types.indexOf("Ljava/util/Hashtable;")
        check(call.startRegister > 0 && callbackRegister < 16)
        match.method.addInstructionsWithLabels(send, """
            $blocked
            move-result v0
            if-eqz v0, :send
            const/4 v0, 0x0
            invoke-interface {v$callbackRegister, v0}, $callback->${onSuccess.name}(Ljava/lang/Object;)V
            return-void
        """.trimIndent(), ExternalLabel("send", match.method.getInstruction(send)))
    }

    return arrayOf(*reports.toTypedArray(), networkReport, *callLogs.map { it.method }.toTypedArray())
}
