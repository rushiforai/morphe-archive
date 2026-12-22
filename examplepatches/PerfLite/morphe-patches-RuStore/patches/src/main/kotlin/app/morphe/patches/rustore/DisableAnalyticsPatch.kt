package app.morphe.patches.rustore

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val WORK_MANAGER_CANCEL_UNIQUE = "Lrb/k0;->a(Ljava/lang/String;)Lrb/b0;"
private const val APPLICATION_SUPER_ON_CREATE = "Lq21/m;->onCreate()V"
private const val PUSH_METRICS_JOB_ID = 88517301

private val appMetricaActivateFingerprint = Fingerprint(
    definingClass = "Lio/appmetrica/analytics/AppMetrica;",
    name = "activate",
    returnType = "V",
    custom = { method, _ -> method.implementation != null },
)

private val myTrackerInitializeFingerprint = Fingerprint(
    definingClass = "Lcom/my/tracker/MyTracker;",
    name = "initTracker",
    returnType = "V",
    custom = { method, _ -> method.implementation != null },
)

private val metricsEventCollectionFingerprint = methodFingerprint(
    definingClass = "Lr01/c1;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    strings = listOf("metrics_event_table", "job_config_version"),
)

private val metricsEventSendFingerprint = methodFingerprint(
    definingClass = "Lr01/j1;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
    strings = listOf("X-Metrics-Request-Time"),
)

private val mediaScopeTrackFingerprint = methodFingerprint(
    definingClass = "Lcl1/d;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lqp0/d;"),
    strings = listOf("mediaScopeCustomLaunch"),
)

private val pushMetricsEventFingerprint = methodFingerprint(
    definingClass = "Ls60/i;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lm60/c;"),
)

private val pushMetricsBatchSendFingerprint = methodFingerprint(
    definingClass = "Ls70/b;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
)

private val applicationOnCreateFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/App;",
    name = "onCreate",
    returnType = "V",
    strings = listOf("App process started: version="),
)

private val requestDeviceIdFingerprint = methodFingerprint(
    definingClass = "Lev2/f;",
    name = "b",
    returnType = "Ljava/lang/String;",
    strings = listOf("android_id"),
)

private val rustoreSdkDeviceIdFingerprint = methodFingerprint(
    definingClass = "Lt01/m1;",
    name = "a",
    returnType = "Ljava/lang/String;",
    strings = listOf("android_id", "value"),
)

private val vkSdkDeviceIdFingerprint = methodFingerprint(
    definingClass = "Lgx/c;",
    name = "a",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("__vk_device_id__", "next_device_id is null or empty: "),
)

private val analyticsDispatchFingerprint = Fingerprint(
    custom = { method, classDef ->
        classDef.type == "Lct2/f;" && method.name == "d" && method.returnType == "V"
    },
)

private val analyticsUserIdFingerprint = Fingerprint(
    custom = { method, classDef ->
        classDef.type == "Lct2/f;" && method.name == "b" && method.returnType == "V"
    },
)

private val tracerDiskUsageInitializerFingerprint = methodFingerprint(
    definingClass = "Lru/ok/tracer/disk/usage/DiskUsage;",
    name = "initialize\$tracer_disk_usage_release",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private val tracerSampleUploadFingerprint = methodFingerprint(
    definingClass = "Lru/ok/tracer/upload/SampleUploader;",
    name = "upload",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lru/ok/tracer/TracerFeature;",
        "Ljava/io/File;",
        "J",
        "Ljava/lang/String;",
        "Z",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/Long;",
        "Ljava/lang/Long;",
        "Ljava/util/Map;",
        "Lru/ok/tracer/opentelemetry/util/TraceParent;",
    ),
)

private val aboutSendLogsSampleEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/about/impl/domain/AboutRemoteConfig;",
    name = "isSendLogsSampleEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
    strings = listOf("featureAboutSendLogsSampleEnabled"),
)

private val powerMetricEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/lib/analytics/system/power/domain/PowerRemoteConfig;",
    name = "isEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
    strings = listOf("powerMetricEnabled"),
)

private val omicronNetworkRequestFingerprint = methodFingerprint(
    definingClass = "Llz0/b;",
    name = "b",
    returnType = "Llz0/e;",
    parameters = listOf("Lbz0/d;", "Llz0/a;", "Ldz0/d;"),
)

private val omicronDefaultScheduleFingerprint = methodFingerprint(
    definingClass = "Lru/mail/omicron/DefaultWorkManagerExecutor;",
    name = "b",
    returnType = "V",
    parameters = listOf("J", "Z"),
)

private val omicronMultiAccountScheduleFingerprint = methodFingerprint(
    definingClass = "Lru/mail/omicron/MultiAccountWorkManagerExecutor;",
    name = "a",
    returnType = "V",
    parameters = listOf("J", "J", "Z"),
)

private val altCraftSendFingerprint = methodFingerprint(
    definingClass = "Lht2/a;",
    name = "b",
    returnType = "V",
    parameters = listOf("Z", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/Map;"),
)

private val altCraftScheduleFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/lib/analytics/system/altcraft/presentation/AltCraftFlushEventsWorker\$a;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lrb/k0;", "J"),
    strings = listOf("AltCraftFlushEventsWorker"),
)

private val altCraftFrequentScheduleFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/lib/analytics/system/altcraft/presentation/AltCraftFlushEventsWorker\$a;",
    name = "b",
    returnType = "V",
    parameters = listOf("Lrb/k0;"),
    strings = listOf("AltCraftFlushEventsWorker"),
)

private val altCraftWorkerFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/lib/analytics/system/altcraft/presentation/AltCraftFlushEventsWorker;",
    name = "b",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
)

private val radarScheduleFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/lib/analytics/system/radar/presentation/RadarFlushSnapshotWorker\$a;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lrb/k0;", "J"),
    strings = listOf("RadarFlushSnapshotsWorker"),
)

private val radarWorkerFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/lib/analytics/system/radar/presentation/RadarFlushSnapshotWorker;",
    name = "b",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
)

@Suppress("unused")
val disableAnalyticsPatch = bytecodePatch(
    name = "Отключение аналитики и трекеров",
    description = "Отключает AppMetrica, MyTracker, Tracer, Omicron, AltCraft, Radar, метрики VK Push и подменяет device ID на нулевой UUID.",
    default = true,
) {
    compatibleWith(RUSTORE_COMPATIBILITY)

    execute {
        val workerSuccess = """
            new-instance v0, Landroidx/work/c${'$'}a${'$'}c;
            invoke-direct {v0}, Landroidx/work/c${'$'}a${'$'}c;-><init>()V
            return-object v0
        """.trimIndent()

        listOf(
            metricsEventCollectionFingerprint,
            mediaScopeTrackFingerprint,
        ).forEach { it.method.addInstructions(0, UNIT_RESULT.trimIndent()) }

        listOf(
            metricsEventSendFingerprint,
            pushMetricsEventFingerprint,
            pushMetricsBatchSendFingerprint,
            appMetricaActivateFingerprint,
            myTrackerInitializeFingerprint,
            analyticsDispatchFingerprint,
            analyticsUserIdFingerprint,
            tracerDiskUsageInitializerFingerprint,
            tracerSampleUploadFingerprint,
            altCraftSendFingerprint,
        ).forEach { it.method.addInstruction(0, "return-void") }

        applicationOnCreateFingerprint.method.apply {
            val superCalls = implementation!!.instructions.withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_SUPER &&
                    (instruction as? ReferenceInstruction)?.reference?.toString() == APPLICATION_SUPER_ON_CREATE
            }
            require(superCalls.size == 1)
            addInstructions(
                superCalls.single().index + 1,
                """
                    const-string v1, "jobscheduler"
                    invoke-virtual {p0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, Landroid/app/job/JobScheduler;
                    const v1, $PUSH_METRICS_JOB_ID
                    invoke-virtual {v0, v1}, Landroid/app/job/JobScheduler;->cancel(I)V
                """.trimIndent(),
            )
        }

        listOf(
            requestDeviceIdFingerprint,
            rustoreSdkDeviceIdFingerprint,
            vkSdkDeviceIdFingerprint,
        ).forEach { it.method.addInstructions(0, ZERO_UUID_RESULT.trimIndent()) }

        listOf(
            aboutSendLogsSampleEnabledFingerprint,
            powerMetricEnabledFingerprint,
        ).forEach { it.method.addInstructions(0, FALSE_RESULT.trimIndent()) }

        omicronNetworkRequestFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Llz0/e;->ERROR:Llz0/e;
                return-object v0
            """.trimIndent(),
        )
        omicronDefaultScheduleFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                invoke-virtual {v0}, Lru/mail/omicron/DefaultWorkManagerExecutor;->cancel()V
                return-void
            """.trimIndent(),
        )
        omicronMultiAccountScheduleFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                invoke-virtual {v0}, Lru/mail/omicron/MultiAccountWorkManagerExecutor;->cancel()V
                return-void
            """.trimIndent(),
        )

        listOf(altCraftScheduleFingerprint, altCraftFrequentScheduleFingerprint).forEach {
            it.method.addInstructions(
                0,
                """
                    const-string v0, "AltCraftFlushEventsWorker"
                    invoke-virtual {p0, v0}, $WORK_MANAGER_CANCEL_UNIQUE
                    return-void
                """.trimIndent(),
            )
        }
        altCraftWorkerFingerprint.method.addInstructions(0, workerSuccess)

        radarScheduleFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "RadarFlushSnapshotsWorker"
                invoke-virtual {p0, v0}, $WORK_MANAGER_CANCEL_UNIQUE
                return-void
            """.trimIndent(),
        )
        radarWorkerFingerprint.method.addInstructions(0, workerSuccess)
    }
}
