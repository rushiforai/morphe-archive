package app.template.patches.mlbb.utility

import app.morphe.patcher.Fingerprint

/*
 * Data-collection helpers in com.moba.unityplugin: logcat drains, CPU/memory
 * telemetry collectors, blow-detector sampling and location requests.
 */
object UtileGetLogcatFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/Utile;",
    name = "getLogcat",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Z", "Ljava/lang/String;"),
)

object UtileGetAnrTraceFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/Utile;",
    name = "getANRTrace",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

object AndroidUtileGetLogcatFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "GetLogcat",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Z", "Ljava/lang/String;"),
)

object AndroidUtileStartCollectCpuUsageFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "StartCollectCPUUsage",
    returnType = "V",
    parameters = listOf("J"),
)

object AndroidUtileStopCollectCpuUsageFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "StopCollectCPUUsage",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

object AndroidUtileStartCollectCpuFreqFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "StartCollectCPUFreqScheduled",
    returnType = "V",
    parameters = listOf("J"),
)

object AndroidUtileStopCollectCpuFreqFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "StopCollectCPUFreqScheduled",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

object AndroidUtileDumpDeviceMemoryFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "DumpDeviceMemoryInfo",
    returnType = "Ljava/lang/StringBuilder;",
    parameters = listOf("Landroid/app/ActivityManager;", "Ljava/lang/StringBuilder;"),
)

object AndroidUtileDumpProcessMemoryFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "DumpProcessMemoryInfo",
    returnType = "Ljava/lang/StringBuilder;",
    parameters = listOf("Landroid/content/Context;", "Landroid/app/ActivityManager;", "Ljava/lang/StringBuilder;"),
)

object AndroidUtileDumpRuntimeMemoryFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "DumpRuntimeMemoryInfo",
    returnType = "Ljava/lang/StringBuilder;",
    parameters = listOf("Landroid/app/ActivityManager;", "Ljava/lang/StringBuilder;"),
)

object AndroidUtileStatsMemoryFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "StatsMemory",
    returnType = "Ljava/util/HashMap;",
    parameters = listOf("Landroid/content/Context;", "Ljava/util/HashMap;"),
)

object AndroidUtileBlowDetectorFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "BlowDetector",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "I",
        "I",
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
)

object GoogleLocationRequestFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/GoogleLocationUtil;",
    name = "requestLocation",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
)

object GoogleLocationSetFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/GoogleLocationUtil;",
    name = "setGoogleLocation",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)
