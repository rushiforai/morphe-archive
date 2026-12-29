package dev.materialtidal.patches.tidal.featureflags

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import dev.materialtidal.patches.shared.COMPATIBILITY_TIDAL
import dev.materialtidal.patches.shared.EXTENSION_PATH
import dev.materialtidal.patches.shared.FEATURE_FLAGS_BRIDGE_CLASS
import dev.materialtidal.patches.shared.FEATURE_FLAGS_CONFIG_CLASS

@Suppress("unused")
val featureFlagsPatch = patch(
    name = "Developer flags & telemetry blocker",
    description = "Unlocks TIDAL power-user flags (32-bit float audio, Debug Menu, log export) and blocks Datadog telemetry.",
    default = true,
) {
    category("Settings")
    compatibleWith(COMPATIBILITY_TIDAL)

    extendWith(EXTENSION_PATH)

    val enableFloatAudioOutput by booleanOption(
        key = "enableFloatAudioOutput",
        default = true,
        title = "32-bit float audio output",
        description = "Enable 32-bit floating-point audio output.",
        required = true,
    )

    val enableDebugMenu by booleanOption(
        key = "enableDebugMenu",
        default = true,
        title = "Unlock Debug Menu",
        description = "Enable TIDAL's hidden Debug Menu, also accessible from MaterialTidal settings.",
        required = true,
    )

    val enableExportLogs by booleanOption(
        key = "enableExportLogs",
        default = true,
        title = "Export logs setting",
        description = "Enable the Export logs option in TIDAL's settings.",
        required = true,
    )

    val blockDatadogTelemetry by booleanOption(
        key = "blockDatadogTelemetry",
        default = true,
        title = "Block Datadog telemetry",
        description = "Disable Datadog telemetry and interceptors to save battery and data.",
        required = true,
    )

    execute {
        mutableClassDefBy(FEATURE_FLAGS_CONFIG_CLASS).apply {
            methods.single { it.name == "isPatchInstalled" }.returnEarly(true)
            methods.single { it.name == "defaultFloatOutputEnabled" }.returnEarly(enableFloatAudioOutput ?: true)
            methods.single { it.name == "defaultDebugMenuEnabled" }.returnEarly(enableDebugMenu ?: true)
            methods.single { it.name == "defaultExportLogsEnabled" }.returnEarly(enableExportLogs ?: true)
            methods.single { it.name == "defaultBlockDatadogTelemetry" }.returnEarly(blockDatadogTelemetry ?: true)
        }

        // 1. Resolve obfuscated BooleanFlag base class & Flag interface dynamically.
        val debugFlagClass = DebugMenuFlagClinitFingerprint.matchSingle().classDef
        val booleanFlagType = debugFlagClass.superclass
            ?: throw PatchException("DebugMenu flag class ${debugFlagClass.type} has no superclass")
        val booleanFlagClass = mutableClassDefBy(booleanFlagType)
        val keyGetterMethod = booleanFlagClass.methods.singleOrNull {
            it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
        } ?: throw PatchException("Missing String key getter on BooleanFlag class $booleanFlagType")
        val defaultValueMethod = booleanFlagClass.methods.singleOrNull {
            it.name == "getDefaultValue" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;"
        } ?: throw PatchException("Missing getDefaultValue() on BooleanFlag class $booleanFlagType")
        val boolFieldRef = defaultValueMethod.implementation?.instructions
            ?.firstOrNull { it.opcode == Opcode.IGET_BOOLEAN }
            ?.let { (it as? ReferenceInstruction)?.reference as? FieldReference }
            ?: throw PatchException("Missing boolean default field read in $booleanFlagType.getDefaultValue()")

        // 2. Override BooleanFlag.getDefaultValue() so default reads honor live MaterialTidal flags.
        hookBooleanFlagDefaultValue(defaultValueMethod, booleanFlagType, keyGetterMethod.name, boolFieldRef)

        // 3. Intercept DefaultFeatureFlagsClient & OverridableFeatureFlagsClient flow (b) & await (d).
        val defaultFlowMethod = DefaultFeatureFlagsClientFlowFingerprint.matchSingle().method
        val flagInterfaceType = defaultFlowMethod.parameterTypes[0].toString()

        hookClientFlowOverride(defaultFlowMethod, flagInterfaceType)
        hookClientFlowOverride(OverridableFeatureFlagsClientFlowFingerprint.matchSingle().method, flagInterfaceType)
        hookClientAwaitOverride(DefaultFeatureFlagsClientAwaitFingerprint.matchSingle().method, flagInterfaceType)
        hookClientAwaitOverride(OverridableFeatureFlagsClientAwaitFingerprint.matchSingle().method, flagInterfaceType)

        // 4. Short-circuit DatadogInterceptor.intercept(Chain) & TracingInterceptor.a(Chain, Request).
        hookDatadogInterceptor(DatadogInterceptorInterceptFingerprint.matchSingle().method)
        hookTracingInterceptorHelper(TracingInterceptorInterceptHelperFingerprint.matchSingle().method)
    }
}

private fun hookBooleanFlagDefaultValue(
    method: MutableMethod,
    booleanFlagType: String,
    keyGetterName: String,
    boolFieldRef: FieldReference,
) {
    val (m, _) = method.addFreeRegisters(2)
    val p0 = m.p0Register
    val regCount = m.implementation!!.registerCount
    val vKey = if (p0 >= 2) 0 else regCount - 2
    val vDef = if (p0 >= 2) 1 else regCount - 1
    if (vKey > 15 || vDef > 15 || p0 > 15) {
        m.addInstructionsWithLabels(
            0,
            """
                invoke-virtual/range { v$p0 .. v$p0 }, $booleanFlagType->$keyGetterName()Ljava/lang/String;
                move-result-object v$vKey
                iget-boolean v$vDef, v$p0, ${boolFieldRef.definingClass}->${boolFieldRef.name}:Z
                invoke-static/range { v$vKey .. v$vDef }, $FEATURE_FLAGS_BRIDGE_CLASS->resolveBooleanFlagDefault(Ljava/lang/String;Z)Z
                move-result v$vDef
                invoke-static/range { v$vDef .. v$vDef }, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v$vKey
                return-object v$vKey
            """.trimIndent(),
        )
    } else {
        m.addInstructionsWithLabels(
            0,
            """
                invoke-virtual { v$p0 }, $booleanFlagType->$keyGetterName()Ljava/lang/String;
                move-result-object v$vKey
                iget-boolean v$vDef, v$p0, ${boolFieldRef.definingClass}->${boolFieldRef.name}:Z
                invoke-static { v$vKey, v$vDef }, $FEATURE_FLAGS_BRIDGE_CLASS->resolveBooleanFlagDefault(Ljava/lang/String;Z)Z
                move-result v$vDef
                invoke-static { v$vDef }, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v$vKey
                return-object v$vKey
            """.trimIndent(),
        )
    }
}

private fun hookClientFlowOverride(method: MutableMethod, flagInterfaceType: String) {
    val (m, _) = method.addFreeRegisters(1)
    val flagReg = m.p0Register + 1
    val v0 = 0
    val useRange = flagReg > 15 || v0 > 15
    val invokeKey = if (useRange) {
        "invoke-interface/range { v$flagReg .. v$flagReg }, $flagInterfaceType->a()Ljava/lang/String;"
    } else {
        "invoke-interface { v$flagReg }, $flagInterfaceType->a()Ljava/lang/String;"
    }
    m.addInstructionsWithLabels(
        0,
        """
            $invokeKey
            move-result-object v$v0
            invoke-static { v$v0 }, $FEATURE_FLAGS_BRIDGE_CLASS->getBooleanOverride(Ljava/lang/String;)Ljava/lang/Boolean;
            move-result-object v$v0
            if-eqz v$v0, :mt_ff_flow_orig
            invoke-static { v$v0 }, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;
            move-result-object v$v0
            return-object v$v0
            :mt_ff_flow_orig
            nop
        """.trimIndent(),
    )
}

private fun hookClientAwaitOverride(method: MutableMethod, flagInterfaceType: String) {
    val (m, _) = method.addFreeRegisters(1)
    val flagReg = m.p0Register + 1
    val v0 = 0
    val useRange = flagReg > 15 || v0 > 15
    val invokeKey = if (useRange) {
        "invoke-interface/range { v$flagReg .. v$flagReg }, $flagInterfaceType->a()Ljava/lang/String;"
    } else {
        "invoke-interface { v$flagReg }, $flagInterfaceType->a()Ljava/lang/String;"
    }
    m.addInstructionsWithLabels(
        0,
        """
            $invokeKey
            move-result-object v$v0
            invoke-static { v$v0 }, $FEATURE_FLAGS_BRIDGE_CLASS->getBooleanOverride(Ljava/lang/String;)Ljava/lang/Boolean;
            move-result-object v$v0
            if-eqz v$v0, :mt_ff_await_orig
            return-object v$v0
            :mt_ff_await_orig
            nop
        """.trimIndent(),
    )
}

private fun hookDatadogInterceptor(method: MutableMethod) {
    val (m, _) = method.addFreeRegisters(2)
    val chainReg = m.p0Register + 1
    val useRange = chainReg > 15
    val invokeReq = if (useRange) {
        "invoke-interface/range { v$chainReg .. v$chainReg }, Lokhttp3/Interceptor${'$'}Chain;->request()Lokhttp3/Request;"
    } else {
        "invoke-interface { v$chainReg }, Lokhttp3/Interceptor${'$'}Chain;->request()Lokhttp3/Request;"
    }
    val invokeProceed = if (useRange) {
        """
            move-object/from16 v0, v$chainReg
            invoke-interface { v0, v1 }, Lokhttp3/Interceptor${'$'}Chain;->proceed(Lokhttp3/Request;)Lokhttp3/Response;
        """.trimIndent()
    } else {
        "invoke-interface { v$chainReg, v1 }, Lokhttp3/Interceptor${'$'}Chain;->proceed(Lokhttp3/Request;)Lokhttp3/Response;"
    }
    m.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $FEATURE_FLAGS_BRIDGE_CLASS->shouldBlockDatadogTraffic()Z
            move-result v0
            if-eqz v0, :mt_dd_allow
            $invokeReq
            move-result-object v1
            $invokeProceed
            move-result-object v0
            return-object v0
            :mt_dd_allow
            nop
        """.trimIndent(),
    )
}

private fun hookTracingInterceptorHelper(method: MutableMethod) {
    val (m, _) = method.addFreeRegisters(2)
    val chainReg = m.p0Register + 1
    val reqReg = m.p0Register + 2
    val proceedBlock = if (reqReg > 15) {
        """
            move-object/from16 v0, v$chainReg
            move-object/from16 v1, v$reqReg
            invoke-interface { v0, v1 }, Lokhttp3/Interceptor${'$'}Chain;->proceed(Lokhttp3/Request;)Lokhttp3/Response;
        """.trimIndent()
    } else {
        "invoke-interface { v$chainReg, v$reqReg }, Lokhttp3/Interceptor${'$'}Chain;->proceed(Lokhttp3/Request;)Lokhttp3/Response;"
    }
    m.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $FEATURE_FLAGS_BRIDGE_CLASS->shouldBlockDatadogTraffic()Z
            move-result v0
            if-eqz v0, :mt_dd_trace_allow
            $proceedBlock
            move-result-object v0
            return-object v0
            :mt_dd_trace_allow
            nop
        """.trimIndent(),
    )
}
