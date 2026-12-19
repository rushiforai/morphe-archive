package app.morphe.patches.rustoretv

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private val analyticsSenderSendFingerprint = methodFingerprint(
    definingClass = "Lje0/f;",
    name = "c",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;", "Z"),
)

private val screenAnalyticsSenderFingerprint = methodFingerprint(
    definingClass = "Lje0/j;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
)

private val myTrackerInitializerFingerprint = methodFingerprint(
    definingClass = "Lpe0/d;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lru/vk/store/tv/app/presentation/App;"),
)

private val myTrackerInitTrackerFingerprint = Fingerprint(
    definingClass = "Lcom/my/tracker/MyTracker;",
    name = "initTracker",
    returnType = "V",
    custom = { method, _ -> method.implementation != null },
)

private val altcraftEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/lib/analytics/system/altcraft/domain/AltcraftRemoteConfig;",
    name = "isEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkv/e;"),
    strings = listOf("altcraftAnalytics"),
)

private val tracerSampleUploadWorkerFingerprint = methodFingerprint(
    definingClass = "Lru/ok/tracer/upload/SampleUploadWorker;",
    name = "e",
    returnType = "Landroidx/work/c\$a;",
    parameters = emptyList(),
)

private val tracerDiskUsageWorkerFingerprint = methodFingerprint(
    definingClass = "Lru/ok/tracer/disk/usage/DiskUsageWorker;",
    name = "e",
    returnType = "Landroidx/work/c\$a;",
    parameters = emptyList(),
)

private val tracerShrinkDumpWorkerFingerprint = methodFingerprint(
    definingClass = "Lru/ok/tracer/heap/dumps/exceptions/ShrinkDumpWorker;",
    name = "e",
    returnType = "Landroidx/work/c\$a;",
    parameters = emptyList(),
)

private val deviceInfoAndroidIdFingerprint = methodFingerprint(
    definingClass = "Lkf0/h;",
    name = "b",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("android_id"),
)

@Suppress("unused")
val disableAnalyticsPatch = bytecodePatch(
    name = "Отключение аналитики и трекеров",
    description = "Отключает MyTracker (включая трекинг геолокации), Tracer, AltCraft, внутреннюю аналитику и подменяет android_id на нулевой UUID.",
    default = true,
) {
    compatibleWith(RUSTORE_TV_COMPATIBILITY)

    execute {
        val workerSuccess = """
            new-instance v0, Landroidx/work/c${'$'}a${'$'}c;
            invoke-direct {v0}, Landroidx/work/c${'$'}a${'$'}c;-><init>()V
            return-object v0
        """.trimIndent()

        listOf(
            analyticsSenderSendFingerprint,
            screenAnalyticsSenderFingerprint,
            myTrackerInitializerFingerprint,
            myTrackerInitTrackerFingerprint,
        ).forEach { it.method.addInstruction(0, "return-void") }

        altcraftEnabledFingerprint.method.addInstructions(0, FALSE_RESULT.trimIndent())

        listOf(
            tracerSampleUploadWorkerFingerprint,
            tracerDiskUsageWorkerFingerprint,
            tracerShrinkDumpWorkerFingerprint,
        ).forEach { it.method.addInstructions(0, workerSuccess) }

        deviceInfoAndroidIdFingerprint.method.addInstructions(0, ZERO_UUID_RESULT.trimIndent())
    }
}
