package app.adrianoowo.patches.creative.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal val AnalyticsLogEventFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "I", "Ljava/lang/Object;"),
    strings = listOf("eventName", "[dbg_Analytic] ", "HASH_SERIAL_NUMBER_KEY"),
)

internal val AnalyticsLogScreenViewFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z"),
    strings = listOf("screenName", "[dbg_Analytic] ", ", isEnter = "),
)

internal val InternalAnalyticsPrefFingerprint = Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("INTERNAL_ANALYTICS_LOGGING_KEY"),
)

internal val AnalyticsInstanceIdQueryFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/creative/apps/network/network/models/outgoing/DeviceInstanceIdQueryModel;",
        "L",
    ),
    strings = listOf("[dbg_Analytics] queryCreativeDeviceInstanceId failed"),
    filters = listOf(
        string("[dbg_Analytics] queryCreativeDeviceInstanceId failed"),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            name = "a",
        ),
    ),
)

internal val AnalyticsHashSerialFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "L"),
    strings = listOf("[dbg_Analytics] getDeviceHashSerialNumber failed"),
    filters = listOf(
        string("[dbg_Analytics] getDeviceHashSerialNumber failed"),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            name = "a",
        ),
    ),
)

internal val AnalyticsRealtimeLogFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "L"),
    strings = listOf("[dbg_Analytics] realtimeLogData Failed = "),
    filters = listOf(
        string("[dbg_Analytics] realtimeLogData Failed = "),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            name = "a",
        ),
    ),
)
