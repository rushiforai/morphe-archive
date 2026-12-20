package com.d0r4nn.mergenv1.patches.tiktok

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

internal object AwemeHostApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/app/host/AwemeHostApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_SUPER,
            definingClass = "Landroid/app/Application;",
            name = "onCreate"
        )
    )
)

internal object PlayerControllerGetPositionFingerprint : Fingerprint(
    name = "getCurrentPosition",
    returnType = "J",
    parameters = listOf(),
    custom = { _, classDef ->
        val methods = classDef.methods
        val hasGetDuration = methods.any {
            it.name == "getDuration" && it.returnType == "J" && it.parameterTypes.isEmpty()
        }
        val hasSeekFloat = methods.any {
            it.name == "seek" && it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "F"
        }
        val hasPlayListener = methods.any { m ->
            m.parameterTypes.any { it.toString() == "Lcom/ss/android/ugc/aweme/player/sdk/api/OnUIPlayListener;" }
        }
        val iface = classDef.interfaces.firstOrNull()
        val hasStaticGetter = methods.any { m ->
            (m.accessFlags and 0x0008) != 0 &&
                m.parameterTypes.isEmpty() &&
                (m.returnType == classDef.type || (iface != null && m.returnType == iface))
        }
        hasGetDuration && hasSeekFloat && hasPlayListener && hasStaticGetter
    }
)

internal object BootstrapPlayerHolderFingerprint : Fingerprint(
    definingClass = "Lcom/sarp/tiktokliquidglass/LiquidGlassBootstrap;",
    name = "getResolvedPlayerHolderClass",
    returnType = "Ljava/lang/String;",
    parameters = listOf()
)

internal object BootstrapPlayerGetterFingerprint : Fingerprint(
    definingClass = "Lcom/sarp/tiktokliquidglass/LiquidGlassBootstrap;",
    name = "getResolvedPlayerGetterMethod",
    returnType = "Ljava/lang/String;",
    parameters = listOf()
)
