package io.github.slyakotdev.patches.weathernetwork.misc

internal data class PairIp8Trampoline(
    val className: String,
    val methodName: String,
    val parameterTypes: List<String>,
    val returnType: String,
    val resource: String,
    val extraLocalRegisters: Int = 0,
    val catchType: String? = null,
    val tryStartIndex: Int = 0,
    val tryEndIndex: Int = 0,
    val catchHandlerIndex: Int = 0,
)

/**
 * The ten framework methods in 8.0.0.12544 that PairIP replaced with a
 * `Method.invoke` trampoline through a runtime-loaded hidden dex. The hidden
 * dex method bodies only call public synthetic helpers that remain in the
 * original class, so each body is inlined directly here.
 */
internal val pairIp8Trampolines = listOf(
    PairIp8Trampoline(
        "Lcom/pelmorex/gap/MainApplication;",
        "onCreate",
        emptyList(),
        "V",
        "trampolines/com_pelmorex_gap_MainApplication_c2020060317.smali",
        extraLocalRegisters = 1,
        catchType = "Ljava/lang/IllegalArgumentException;",
        tryStartIndex = 36,
        tryEndIndex = 44,
        catchHandlerIndex = 45,
    ),
    PairIp8Trampoline(
        "Lcom/pelmorex/gap/MainActivity;",
        "onCreate",
        listOf("Landroid/os/Bundle;"),
        "V",
        "trampolines/com_pelmorex_gap_MainActivity_c2020060317.smali",
    ),
    PairIp8Trampoline(
        "Lcom/pelmorex/gap/widget/WidgetConfigActivity;",
        "onCreate",
        listOf("Landroid/os/Bundle;"),
        "V",
        "trampolines/com_pelmorex_gap_widget_WidgetConfigActivity_c2020060317.smali",
    ),
    PairIp8Trampoline(
        "Lcom/pelmorex/gap/widget/WidgetConfigActivity;",
        "onResume",
        emptyList(),
        "V",
        "trampolines/com_pelmorex_gap_widget_WidgetConfigActivity_c2020060318.smali",
    ),
    PairIp8Trampoline(
        "Lapp/notifee/core/NotificationReceiverActivity;",
        "onCreate",
        listOf("Landroid/os/Bundle;"),
        "V",
        "trampolines/app_notifee_core_NotificationReceiverActivity_c2020060317.smali",
    ),
    PairIp8Trampoline(
        "Lcom/google/android/gms/auth/api/signin/RevocationBoundService;",
        "onBind",
        listOf("Landroid/content/Intent;"),
        "Landroid/os/IBinder;",
        "trampolines/com_google_android_gms_auth_api_signin_RevocationBoundService_c2020060317.smali",
    ),
    PairIp8Trampoline(
        "Lcom/amazon/device/ads/DTBInterstitialActivity;",
        "onCreate",
        listOf("Landroid/os/Bundle;"),
        "V",
        "trampolines/com_amazon_device_ads_DTBInterstitialActivity_c2020060317.smali",
        catchType = "Ljava/lang/RuntimeException;",
        tryStartIndex = 2,
        tryEndIndex = 117,
        catchHandlerIndex = 23,
    ),
    PairIp8Trampoline(
        "Lcom/amazon/device/ads/DTBInterstitialActivity;",
        "onDestroy",
        emptyList(),
        "V",
        "trampolines/com_amazon_device_ads_DTBInterstitialActivity_c2020060318.smali",
        catchType = "Ljava/lang/RuntimeException;",
        tryStartIndex = 0,
        tryEndIndex = 20,
        catchHandlerIndex = 9,
    ),
    PairIp8Trampoline(
        "Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;",
        "onCreate",
        listOf("Landroid/os/Bundle;"),
        "V",
        "trampolines/com_amazon_aps_ads_activity_ApsInterstitialActivity_c2020060317.smali",
        catchType = "Ljava/lang/RuntimeException;",
        tryStartIndex = 1,
        tryEndIndex = 19,
        catchHandlerIndex = 12,
    ),
    PairIp8Trampoline(
        "Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;",
        "onDestroy",
        emptyList(),
        "V",
        "trampolines/com_amazon_aps_ads_activity_ApsInterstitialActivity_c2020060318.smali",
        catchType = "Ljava/lang/RuntimeException;",
        tryStartIndex = 0,
        tryEndIndex = 26,
        catchHandlerIndex = 27,
    ),
)
