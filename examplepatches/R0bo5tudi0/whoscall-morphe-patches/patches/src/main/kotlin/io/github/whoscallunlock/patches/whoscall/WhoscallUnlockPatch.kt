package io.github.whoscallunlock.patches.whoscall

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import io.github.whoscallunlock.patches.shared.Constants.COMPATIBILITY_WHOSCALL

/**
 * Whoscall 8.50 高级版解锁补丁。
 *
 * 该补丁只改写客户端 Dalvik 字节码中的权益/功能开关判断，共 7 个方法：
 *  1. Lwv7$a;->emit            订阅状态流恒定发出 TRUE（视为已订阅高级版）
 *  2. Lpc4$a;->emit            默认权益仓库状态流恒定发出 TRUE（视为权益有效，含 AD_FREE）
 *  3. Llv7$a;->emit            免广告状态流恒定发出 TRUE（视为处于免广告状态）
 *  4. Lej6;->invokeSuspend     所有高级功能开关恒定返回 TRUE
 *  5. Lij6;->a                 所有高级功能状态恒定返回 z4b(TRUE, y4b.a=NONE)
 *  6. La88;->b                 旧版高级版权益判断恒定返回 TRUE
 *  7. La88;->c                 旧版免广告权益判断恒定返回 TRUE
 *
 * 这些都是纯客户端分支；依赖服务器鉴权的功能、账号页/云端同步状态不会被本补丁改变。
 */

/**
 * 构造“始终向收集器发送 Boolean.TRUE”的 emit 方法体。
 *
 * 复用原方法的参数寄存器（p0=this, p1=value, p2=continuation），
 * 将保存的下游 FlowCollector 取出后直接转发 TRUE，并把其返回值原样返回。
 */
private fun alwaysTrueEmitBody(innerClass: String): String = """
    iget-object p0, p0, $innerClass;->a:Lkotlinx/coroutines/flow/FlowCollector;
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
    invoke-interface {p0, p1, p2}, Lkotlinx/coroutines/flow/FlowCollector;->emit(Ljava/lang/Object;Le03;)Ljava/lang/Object;
    move-result-object p0
    return-object p0
""".trimIndent()

/** Lej6.invokeSuspend：不再按 Law5 序数分支，恒定返回 TRUE。 */
private const val PREMIUM_FEATURE_ENABLED_BODY = """
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
    return-object p0
"""

/** Lij6.a：恒定构造 PremiumFeatureState(enabled=true, hint=NONE)。 */
private const val PREMIUM_FEATURE_STATES_BODY = """
    new-instance p0, Lz4b;
    const/4 p1, 0x1
    sget-object p2, Ly4b;->a:Ly4b;
    invoke-direct {p0, p1, p2}, Lz4b;-><init>(ZLy4b;)V
    return-object p0
"""

/** La88.b / La88.c：恒定返回 true。 */
private const val LEGACY_PREMIUM_TRUE_BODY = """
    const/4 p0, 0x1
    return p0
"""

/**
 * 清空原方法体并写入替换指令。
 *
 * 原方法的寄存器总数（.locals + 参数寄存器）保持不变；替换代码只使用参数寄存器，
 * 因此不会出现寄存器越界。目标方法原本均不含 try/catch 块。
 */
private fun MutableMethod.replaceBody(smali: String) {
    val original = implementation ?: throw PatchException(
        "无法改写 $definingClass->$name：方法没有字节码实现"
    )
    removeInstructions(0, original.instructions.size)
    addInstructions(0, smali)
}

@Suppress("unused")
val whoscallUnlockPatch = patch(
    name = "解锁高级版",
    description = "绕过 Whoscall 8.50 的客户端高级版/免广告权益校验，并默认开启由高级版权限控制的功能开关。仅在本地客户端生效，不保证服务器鉴权、账号页显示或云端同步。",
    default = true
) {
    compatibleWith(COMPATIBILITY_WHOSCALL)

    execute {
        // 1-3. 三个权益/订阅状态流的 emit 恒为 TRUE。
        IsSubscribedUseCaseEmitFingerprint.method
            .replaceBody(alwaysTrueEmitBody("Lwv7\$a"))
        DefaultEntitlementRepositoryEmitFingerprint.method
            .replaceBody(alwaysTrueEmitBody("Lpc4\$a"))
        IsAdFreeUseCaseEmitFingerprint.method
            .replaceBody(alwaysTrueEmitBody("Llv7\$a"))

        // 4. GetPremiumFeatureEnabledUseCase：功能开关恒为 true。
        PremiumFeatureEnabledUseCaseFingerprint.method
            .replaceBody(PREMIUM_FEATURE_ENABLED_BODY)

        // 5. GetPremiumFeatureStatesUseCase：状态恒为 enabled，hint=NONE。
        PremiumFeatureStatesUseCaseFingerprint.method
            .replaceBody(PREMIUM_FEATURE_STATES_BODY)

        // 6-7. LegacyPremiumUtils：旧版权益判断（高级版 / 免广告）恒为 true。
        LegacyPremiumUtilsIsEnabledFingerprint.method
            .replaceBody(LEGACY_PREMIUM_TRUE_BODY)
        LegacyPremiumUtilsIsAdFreeFingerprint.method
            .replaceBody(LEGACY_PREMIUM_TRUE_BODY)
    }
}
