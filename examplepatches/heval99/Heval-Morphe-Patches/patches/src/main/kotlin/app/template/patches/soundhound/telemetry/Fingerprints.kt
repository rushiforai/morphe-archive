package app.template.patches.soundhound.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

// SoundHound's own logger, its wrappers and the update check keep their class and method names
// (com.soundhound.logger, appcommon.logger, appcommon.application); only the rest of the app is
// R8-obfuscated. The Facebook SDK is public library API.

private const val LOG_EVENT = "Lcom/soundhound/logger/LogEvent;"
private const val LOGGER_MGR = "Lcom/melodis/midomiMusicIdentifier/appcommon/logger/LoggerMgr;"
private const val PROFILE_SCOPE = "Lcom/localytics/androidx/Localytics\$ProfileScope;"
private const val FACEBOOK = "Lcom/facebook/FacebookSdk;"

// Every first-party event (the GA-style event groups, the player logger, the first-tap
// callback) goes through LoggerBase.log, which queues it for the processors: the log-file
// writer the uploader sends and the Localytics forwarder.
internal object LoggerBaseLogFingerprint : Fingerprint(
    definingClass = "Lcom/soundhound/logger/LoggerBase;",
    name = "log",
    returnType = "V",
    parameters = listOf(LOG_EVENT),
)

// Uploads one queued log file. Its only caller, FileUploader.uploadFiles, deletes the file when
// it answers true and then reports the batch to the logger service.
internal object FileUploaderUploadFileFingerprint : Fingerprint(
    definingClass = "Lcom/soundhound/logger/processor/fileprocessor/FileUploader;",
    name = "uploadFile",
    returnType = "Z",
    parameters = listOf("Ljava/io/File;"),
)

// The two static helpers that write a Localytics profile attribute (permissions, account and
// partner-app state, user revenue).
internal object SetLLProfileAttributeStringFingerprint : Fingerprint(
    definingClass = LOGGER_MGR,
    name = "setLLProfileAttribute",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", PROFILE_SCOPE),
)

internal object SetLLProfileAttributeLongFingerprint : Fingerprint(
    definingClass = LOGGER_MGR,
    name = "setLLProfileAttribute",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "J", PROFILE_SCOPE),
)

// The server-supplied list of partner packages the update check probes on the device. The
// update thread is its only reader; the response parser fills the field through addPartner.
internal object UpdatePartnersFingerprint : Fingerprint(
    definingClass = "Lcom/soundhound/serviceapi/response/CheckForUpdateResponse\$UpdateInformation;",
    name = "getPartners",
    returnType = "Ljava/util/List;",
    parameters = listOf(),
)

// CheckForUpdateThread.update(): after the update response is applied it sends the installed
// partners as LogRequest("partners") through ServiceApi.makeRequest.
internal object PartnersUploadFingerprint : Fingerprint(
    definingClass = "Lcom/melodis/midomiMusicIdentifier/appcommon/application/CheckForUpdateThread;",
    name = "update",
    returnType = "V",
    filters = listOf(
        string("partners"),
        methodCall(definingClass = "Lcom/soundhound/serviceapi/ServiceApi;", name = "makeRequest"),
    ),
)

// Facebook SDK (sign-in only): its automatic app events and advertiser id collection flags.
internal object FacebookAutoLogEventsFingerprint : Fingerprint(
    definingClass = FACEBOOK,
    name = "getAutoLogAppEventsEnabled",
    returnType = "Z",
    parameters = listOf(),
)

internal object FacebookAdvertiserIdFingerprint : Fingerprint(
    definingClass = FACEBOOK,
    name = "getAdvertiserIDCollectionEnabled",
    returnType = "Z",
    parameters = listOf(),
)
