package io.github.slyakotdev.patches.weathernetwork.misc

internal data class PairIp8VirtualizedMethod(
    val className: String,
    val resource: String,
    val methodName: String? = null,
    val parameterTypes: List<String> = emptyList(),
    val returnType: String? = null,
    val catchType: String? = null,
    val tryStartIndex: Int = 0,
    val tryEndIndex: Int = 0,
    val catchHandlerIndex: Int = 0,
)

/**
 * The remaining 20 PairIP VMRunner wrappers in 8.0.0.12544. Their bodies were
 * reconstructed from the synthetic helpers and call sites in the 8.0 DEX.
 */
internal val pairIp8VirtualizedMethods = listOf(
    PairIp8VirtualizedMethod("LC2/B${'$'}e;", "virtualized/C2_B_e.smali"),
    PairIp8VirtualizedMethod("LD4/e${'$'}a;", "virtualized/D4_e_a.smali"),
    PairIp8VirtualizedMethod("Landroidx/appcompat/app/i${'$'}p${'$'}a;", "virtualized/androidx_appcompat_app_i_p_a.smali"),
    PairIp8VirtualizedMethod("Landroidx/media3/exoplayer/g2${'$'}d;", "virtualized/androidx_media3_exoplayer_g2_d.smali"),
    PairIp8VirtualizedMethod("Landroidx/media3/session/c${'$'}b;", "virtualized/androidx_media3_session_c_b.smali"),
    PairIp8VirtualizedMethod("Landroidx/mediarouter/media/t${'$'}a;", "virtualized/androidx_mediarouter_media_t_a.smali"),
    PairIp8VirtualizedMethod("Landroidx/work/impl/workers/CombineContinuationsWorker;", "virtualized/androidx_work_impl_workers_CombineContinuationsWorker.smali"),
    PairIp8VirtualizedMethod("Lapp/notifee/core/NotificationAlarmReceiver;", "virtualized/app_notifee_core_NotificationAlarmReceiver.smali"),
    PairIp8VirtualizedMethod("Lcom/amazon/a/a/a/b${'$'}3;", "virtualized/com_amazon_a_a_a_b_3.smali"),
    PairIp8VirtualizedMethod(
        "Lcom/facebook/react/bridge/GuardedAsyncTask;",
        "virtualized/com_facebook_react_bridge_GuardedAsyncTask.smali",
        methodName = "doInBackground",
        parameterTypes = listOf("[Ljava/lang/Object;"),
        returnType = "Ljava/lang/Void;",
        catchType = "Ljava/lang/RuntimeException;",
        tryStartIndex = 0,
        tryEndIndex = 1,
        catchHandlerIndex = 3,
    ),
    PairIp8VirtualizedMethod("Lcom/google/ads/interactivemedia/v3/internal/zzjh;", "virtualized/com_google_ads_interactivemedia_v3_internal_zzjh.smali"),
    PairIp8VirtualizedMethod("Lcom/google/android/gms/internal/pal/R3;", "virtualized/com_google_android_gms_internal_pal_R3.smali"),
    PairIp8VirtualizedMethod("Lcom/learnium/RNDeviceInfo/RNDeviceModule${'$'}b;", "virtualized/com_learnium_RNDeviceInfo_RNDeviceModule_b.smali"),
    PairIp8VirtualizedMethod("Lcom/learnium/RNDeviceInfo/RNDeviceModule${'$'}c;", "virtualized/com_learnium_RNDeviceInfo_RNDeviceModule_c.smali"),
    PairIp8VirtualizedMethod("Lcom/learnium/RNDeviceInfo/RNDeviceModule${'$'}d;", "virtualized/com_learnium_RNDeviceInfo_RNDeviceModule_d.smali"),
    PairIp8VirtualizedMethod("Lcom/pelmorex/abl/activitydetection/ActivityRecognitionBroadcastReceiver;", "virtualized/com_pelmorex_abl_activitydetection_ActivityRecognitionBroadcastReceiver.smali"),
    PairIp8VirtualizedMethod("Lcom/pelmorex/abl/locationproviders/LocationUpdatesBroadcastReceiver;", "virtualized/com_pelmorex_abl_locationproviders_LocationUpdatesBroadcastReceiver.smali"),
    PairIp8VirtualizedMethod("Lcom/pelmorex/abl/workers/HeartbeatWorker;", "virtualized/com_pelmorex_abl_workers_HeartbeatWorker.smali"),
    PairIp8VirtualizedMethod("Lcom/pelmorex/abl/workers/SavedLocationWorker;", "virtualized/com_pelmorex_abl_workers_SavedLocationWorker.smali"),
    PairIp8VirtualizedMethod("Lorg/chromium/net/NetworkChangeNotifierAutoDetect;", "virtualized/org_chromium_net_NetworkChangeNotifierAutoDetect.smali"),
)
