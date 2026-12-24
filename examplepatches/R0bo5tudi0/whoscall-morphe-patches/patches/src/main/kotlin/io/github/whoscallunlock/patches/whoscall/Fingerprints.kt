package io.github.whoscallunlock.patches.whoscall

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Whoscall 8.50（versionCode 85001976）的混淆符号定位点。
 *
 * 8.50 的类名/方法名经过混淆（如 wv7$a、ej6、ij6、a88），因此每个指纹都同时锁定：
 *  - 精确的声明类（definingClass 使用完整 L...; 形式时为全等比较）
 *  - 方法名
 *  - 返回类型与参数列表
 *  - 访问标志（public final / public static final）
 *
 * 任一指纹匹配失败时 Morphe Patcher 会抛出异常并中止整包，不会产出部分修改的 APK。
 * 升级 Whoscall 后混淆名几乎必然变化，需要重新分析并更新本文件。
 */

/** Lwv7$a 是 IsSubscribedUseCase 的 Flow 收集器，emit 根据订阅列表发出“是否已订阅高级版”。 */
internal object IsSubscribedUseCaseEmitFingerprint : Fingerprint(
    definingClass = "Lwv7\$a;",
    name = "emit",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Le03;")
)

/** Lpc4$a 是 DefaultEntitlementRepository 的 Flow 收集器，emit 决定当前权益是否有效。 */
internal object DefaultEntitlementRepositoryEmitFingerprint : Fingerprint(
    definingClass = "Lpc4\$a;",
    name = "emit",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Le03;")
)

/** Llv7$a 是 IsAdFreeUseCase 的 Flow 收集器，emit 决定是否处于免广告状态。 */
internal object IsAdFreeUseCaseEmitFingerprint : Fingerprint(
    definingClass = "Llv7\$a;",
    name = "emit",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Le03;")
)

/** Lej6 是 GetPremiumFeatureEnabledUseCase 的挂起块，invokeSuspend 决定单个高级功能是否启用。 */
internal object PremiumFeatureEnabledUseCaseFingerprint : Fingerprint(
    definingClass = "Lej6;",
    name = "invokeSuspend",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;")
)

/** Lij6 是 GetPremiumFeatureStatesUseCase，静态挂起方法 a 返回 z4b(enabled, hint)。 */
internal object PremiumFeatureStatesUseCaseFingerprint : Fingerprint(
    definingClass = "Lij6;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lij6;", "Law5;", "Z", "Lpba;", "Lg03;")
)

/** La88(LegacyPremiumUtils) 的旧版权限判断：b 对应高级版权益。 */
internal object LegacyPremiumUtilsIsEnabledFingerprint : Fingerprint(
    definingClass = "La88;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Law5;")
)

/** La88(LegacyPremiumUtils) 的旧版权益判断：c 对应去广告/免广告权益。 */
internal object LegacyPremiumUtilsIsAdFreeFingerprint : Fingerprint(
    definingClass = "La88;",
    name = "c",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Law5;")
)
