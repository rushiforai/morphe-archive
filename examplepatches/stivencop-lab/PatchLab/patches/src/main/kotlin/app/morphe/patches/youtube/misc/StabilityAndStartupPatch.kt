package app.morphe.patches.youtube.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val STRIP_HELPER_NAME = "patchlab_stripNullEntries"
private const val QUALITY_STATE_HELPER_NAME = "patchlab_ensureQualityState"
private const val QUALITY_SHEET_STATE_METHOD_ID = 1489122403

internal object ContentProviderPutAllFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/content/ContentResolver;", "[Ljava/lang/String;"),
    strings = listOf(
        "Cursor read incomplete (ContentProvider dead?)",
        "ContentProvider query returned null cursor",
    ),
)

internal object ComponentTreeStateLoopFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/litho/ComponentTree;",
    returnType = "V",
    strings = listOf("State update loop during layout detected. Most recent attribution: "),
)

internal object StartupSplashAnimationFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("ThemeColor"),
)

/**
 * Elements JS Blocks proxy for VideoQuality (`block '485924853'`, `Lazgc` in 21.46.524).
 */
internal object VideoQualityBlockProxyFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/google/common/util/concurrent/ListenableFuture;",
    parameters = listOf("I", "[B"),
    strings = listOf("No method found with identifier '", "' on block '485924853'."),
)

/**
 * RxJava `BehaviorProcessor` (`Lbwos` in 21.46.524, `Lbxpx` in 21.49.124), backed by
 * `ReentrantReadWriteLock` and exposing a 1-arg `(Object)` initial-value constructor plus
 * `hasValue(): Boolean` (identified by `IF_EQZ` + `INSTANCE_OF` checking NotificationLite).
 */
internal object BehaviorProcessorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { _, classDef ->
        classDef.methods.any { m ->
            m.name == "<init>" &&
                m.parameters.isEmpty() &&
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.NEW_INSTANCE &&
                        (insn as? ReferenceInstruction)?.reference?.toString() ==
                        "Ljava/util/concurrent/locks/ReentrantReadWriteLock;"
                } == true
        } && classDef.methods.any { m ->
            m.parameterTypes.isEmpty() &&
                m.returnType == "Z" &&
                m.implementation?.instructions?.let { insns ->
                    insns.any { it.opcode == Opcode.IF_EQZ } &&
                        insns.any { it.opcode == Opcode.INSTANCE_OF } &&
                        insns.any { it.opcode == Opcode.INVOKE_STATIC }
                } == true
        }
    },
)

/**
 * `Laphw->A(Lbpic;)V`, logs `"onVideoQualitySettingChange(%d)"` and constructs the quality
 * state event `(presetEnum, isUserSelection)`.
 */
internal object VideoQualitySettingChangeFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size == 1 },
    strings = listOf("onVideoQualitySettingChange(%d)"),
)

@Suppress("unused")
val stabilityAndStartupPatch = patch(
    name = "Stability and startup fixes",
    description = "Fixes ContentProvider null-map startup crashes, prevents Litho layout-loop crashes " +
        "(2026 Recap and animated Shorts), skips the launch splash animation, bypasses forced app updates, and fixes empty Elements video quality sheets.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        // 1. Strip null keys/values before ConcurrentMap.putAll during startup flag loading.
        ContentProviderPutAllFingerprint.let { match ->
            val method = match.method
            val ownerClass = match.classDef
            val putAllIdx = method.indexOfFirstInstructionOrThrow {
                opcode == Opcode.INVOKE_INTERFACE &&
                    getReference<MethodReference>()?.let {
                        it.definingClass == "Ljava/util/concurrent/ConcurrentMap;" && it.name == "putAll"
                    } == true
            }
            val putAllInstr = method.implementation?.instructions?.get(putAllIdx) as? FiveRegisterInstruction
                ?: throw PatchException("Unexpected ConcurrentMap.putAll instruction in ${ownerClass.type}")
            val mapReg = putAllInstr.registerD

            if (ownerClass.methods.none { it.name == STRIP_HELPER_NAME }) {
                val helper = ImmutableMethod(
                    ownerClass.type,
                    STRIP_HELPER_NAME,
                    listOf(ImmutableMethodParameter("Ljava/util/Map;", null, null)),
                    "V",
                    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    MutableMethodImplementation(5),
                ).toMutable()
                helper.addInstructionsWithLabels(
                    0,
                    """
                        if-eqz p0, :cond_ret
                        invoke-interface { p0 }, Ljava/util/Map;->entrySet()Ljava/util/Set;
                        move-result-object v0
                        invoke-interface { v0 }, Ljava/util/Set;->iterator()Ljava/util/Iterator;
                        move-result-object v0
                        :loop
                        invoke-interface { v0 }, Ljava/util/Iterator;->hasNext()Z
                        move-result v1
                        if-eqz v1, :cond_ret
                        invoke-interface { v0 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                        move-result-object v1
                        check-cast v1, Ljava/util/Map${'$'}Entry;
                        invoke-interface { v1 }, Ljava/util/Map${'$'}Entry;->getKey()Ljava/lang/Object;
                        move-result-object v2
                        if-eqz v2, :remove
                        invoke-interface { v1 }, Ljava/util/Map${'$'}Entry;->getValue()Ljava/lang/Object;
                        move-result-object v2
                        if-nez v2, :loop
                        :remove
                        invoke-interface { v0 }, Ljava/util/Iterator;->remove()V
                        goto :loop
                        :cond_ret
                        return-void
                    """.trimIndent(),
                )
                ownerClass.methods.add(helper)
            }

            method.addInstructionsWithLabels(
                putAllIdx,
                "invoke-static/range { v$mapReg .. v$mapReg }, ${ownerClass.type}->$STRIP_HELPER_NAME(Ljava/util/Map;)V",
            )
        }

        // 2. Prevent fatal RuntimeException on Litho 50-iteration state update loops (Recap / Shorts).
        ComponentTreeStateLoopFingerprint.let { match ->
            val m = match.method
            val insns = m.instructions.toList()
            val msgIdx = insns.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    (it as? ReferenceInstruction)
                        ?.reference?.toString()?.startsWith("State update loop during layout detected.") == true
            }
            if (msgIdx < 0) throw PatchException("Missing state loop attribution string")
            val sgetIdx = (msgIdx + 1 until insns.size).firstOrNull {
                insns[it].opcode == Opcode.SGET_BOOLEAN &&
                    insns[it].getReference<FieldReference>()?.type == "Z"
            } ?: throw PatchException("Missing state loop debug flag read")
            val flagReg = (insns[sgetIdx] as OneRegisterInstruction).registerA
            m.replaceInstruction(sgetIdx, "const/4 v$flagReg, 0x0")
        }

        // 3. Skip in-app Rive/Lottie startup splash animation for faster cold starts.
        StartupSplashAnimationFingerprint.method.returnEarly()

        // 4. Bypass forced app update routing and auto-close NewVersionAvailableActivity if launched.
        ForcedUpgradeRoutingFingerprint.method.apply {
            val stringIndex = indexOfFirstStringInstructionOrThrow("show_force_upgrade")
            val branchIndex = indexOfFirstInstructionOrThrow(stringIndex) { opcode == Opcode.IF_GEZ }
            val insns = instructions.toList()
            val distance = branchIndex - stringIndex
            val launchesUpgradeActivity = (branchIndex + 1..minOf(insns.size - 1, branchIndex + 6)).any { idx ->
                insns[idx].getReference<com.android.tools.smali.dexlib2.iface.reference.TypeReference>()?.type ==
                    "Lcom/google/android/apps/youtube/app/application/upgrade/NewVersionAvailableActivity;"
            }
            if (distance !in 1..16 || !launchesUpgradeActivity) {
                throw PatchException(
                    "Unexpected code after the forced upgrade version check in $definingClass->$name (distance=$distance, launchesUpgrade=$launchesUpgradeActivity)",
                )
            }
            val upToDate = getInstruction<BuilderOffsetInstruction>(branchIndex).target
            replaceInstruction(branchIndex, BuilderInstruction30t(Opcode.GOTO_32, upToDate))
        }

        NewVersionActivityOnCreateFingerprint.method.apply {
            val superOnCreateIndex = indexOfFirstInstructionOrThrow {
                opcode == Opcode.INVOKE_SUPER && getReference<MethodReference>()?.name == "onCreate"
            }
            if (implementation!!.registerCount - 2 < 1) {
                throw PatchException("$definingClass->$name has no free local register")
            }
            addInstructionsWithLabels(
                superOnCreateIndex + 1,
                """
                    invoke-virtual { p0 }, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
                    move-result-object p1
                    if-eqz p1, :finish
                    const-string v0, "forward_intent"
                    invoke-virtual { p1, v0 }, Landroid/content/Intent;->getParcelableExtra(Ljava/lang/String;)Landroid/os/Parcelable;
                    move-result-object p1
                    if-eqz p1, :finish
                    check-cast p1, Landroid/content/Intent;
                    invoke-virtual { p0, p1 }, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
                    :finish
                    invoke-virtual { p0 }, Landroid/app/Activity;->finish()V
                    return-void
                """.trimIndent(),
            )
        }

        // 5. Seed the Elements VideoQuality sheet's BehaviorProcessor<QualityState> stream when empty.
        // Without an initial QualityState emission on playback start, Flowable.combineLatest(E(), M())
        // inside block '485924853' waits indefinitely and leaves Quality -> Advanced empty.
        VideoQualityBlockProxyFingerprint.let { match ->
            val proxyClass = match.classDef
            val streamHandler = proxyClass.methods.firstOrNull { m ->
                m.returnType == "V" && m.parameterTypes == listOf("I", "J", "[B")
            } ?: throw PatchException("Quality block stream handler not found on ${proxyClass.type}")

            val handlerInsns = streamHandler.instructions.toList()
            val methodIdIdx = handlerInsns.indexOfFirst { insn ->
                (insn as? NarrowLiteralInstruction)?.narrowLiteral == QUALITY_SHEET_STATE_METHOD_ID
            }
            if (methodIdIdx < 0) {
                throw PatchException("Method id $QUALITY_SHEET_STATE_METHOD_ID not found in ${proxyClass.type}->${streamHandler.name}")
            }

            val combineIdx = (methodIdIdx + 1 until handlerInsns.size).firstOrNull { idx ->
                val insn = handlerInsns[idx]
                insn.opcode == Opcode.INVOKE_STATIC &&
                    insn.getReference<MethodReference>()?.let { ref ->
                        ref.parameterTypes.size == 3 &&
                            ref.parameterTypes[0] == ref.parameterTypes[1] &&
                            ref.returnType.startsWith("L") &&
                            !ref.returnType.startsWith("Ljava/")
                    } == true
            } ?: throw PatchException("combineLatest call not found in ${proxyClass.type}->${streamHandler.name}")

            val combineInstr = handlerInsns[combineIdx] as? FiveRegisterInstruction
                ?: throw PatchException("Unexpected combineLatest register layout in ${proxyClass.type}->${streamHandler.name}")
            val combineRef = handlerInsns[combineIdx].getReference<MethodReference>()!!
            val streamMReg = combineInstr.registerD
            val flowableType = combineRef.returnType
            val flowableDef = classDefBy(flowableType)

            val startWithItemRef = flowableDef.methods.firstOrNull { m ->
                m.returnType == flowableType &&
                    m.parameterTypes == listOf("Ljava/lang/Object;") &&
                    m.implementation?.instructions?.any { it.opcode == Opcode.NEW_ARRAY } == true
            } ?: throw PatchException("Flowable.startWithItem not found on $flowableType")

            val upstreamDef = flowableDef.methods
                .asSequence()
                .filter { it.returnType == flowableType && it.parameterTypes.isEmpty() }
                .flatMap { m ->
                    m.implementation?.instructions?.asSequence().orEmpty()
                        .filter { it.opcode == Opcode.NEW_INSTANCE }
                        .mapNotNull { insn -> insn.getReference<com.android.tools.smali.dexlib2.iface.reference.TypeReference>()?.type }
                }
                .mapNotNull { wrapperType -> classDefByOrNull(wrapperType)?.superclass?.let { classDefByOrNull(it) } }
                .firstOrNull { superDef ->
                    AccessFlags.ABSTRACT.isSet(superDef.accessFlags) &&
                        superDef.superclass == flowableType &&
                        superDef.instanceFields.count() == 1 &&
                        superDef.instanceFields.first().type == flowableType
                }
                ?: throw PatchException("AbstractFlowableWithUpstream not found for $flowableType")
            val upstreamField = upstreamDef.instanceFields.first()

            val behaviorDef = BehaviorProcessorFingerprint.classDef
            if (behaviorDef.superclass?.let { classDefByOrNull(it)?.superclass } != flowableType) {
                throw PatchException(
                    "Resolved ${behaviorDef.type} is not a FlowableProcessor subclass of $flowableType"
                )
            }
            val hasValueMethod = behaviorDef.methods.singleOrNull { m ->
                m.parameterTypes.isEmpty() &&
                    m.returnType == "Z" &&
                    m.implementation?.instructions?.let { insns ->
                        insns.any { it.opcode == Opcode.IF_EQZ } &&
                            insns.any { it.opcode == Opcode.INSTANCE_OF }
                    } == true
            } ?: behaviorDef.methods.singleOrNull { m ->
                m.parameterTypes.isEmpty() && m.returnType == "Z"
            } ?: throw PatchException("BehaviorProcessor.hasValue() not found on ${behaviorDef.type}")

            val settingMatch = VideoQualitySettingChangeFingerprint
            val presetType = settingMatch.method.parameterTypes[0].toString()
            val presetDef = classDefBy(presetType)
            val presetAutoField = presetDef.staticFields.firstOrNull { it.type == presetType }
                ?: throw PatchException("Default VideoQualitySetting field not found on $presetType")
            val qualityStateCtor = settingMatch.method.instructions
                .asSequence()
                .filter { it.opcode == Opcode.INVOKE_DIRECT }
                .mapNotNull { it.getReference<MethodReference>() }
                .firstOrNull { ref ->
                    ref.name == "<init>" && ref.parameterTypes == listOf(presetType, "Z")
                }
                ?: throw PatchException("QualityState constructor not found in ${settingMatch.classDef.type}->${settingMatch.method.name}")

            if (proxyClass.methods.none { it.name == QUALITY_STATE_HELPER_NAME }) {
                val helper = ImmutableMethod(
                    proxyClass.type,
                    QUALITY_STATE_HELPER_NAME,
                    listOf(ImmutableMethodParameter(flowableType, null, null)),
                    flowableType,
                    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    MutableMethodImplementation(4),
                ).toMutable()
                helper.addInstructionsWithLabels(
                    0,
                    """
                        move-object v0, p0
                        :unwrap_loop
                        instance-of v1, v0, ${upstreamDef.type}
                        if-eqz v1, :check_behavior
                        check-cast v0, ${upstreamDef.type}
                        iget-object v0, v0, ${upstreamDef.type}->${upstreamField.name}:$flowableType
                        if-eqz v0, :seed_default
                        goto :unwrap_loop
                        :check_behavior
                        instance-of v1, v0, ${behaviorDef.type}
                        if-eqz v1, :seed_default
                        check-cast v0, ${behaviorDef.type}
                        invoke-virtual { v0 }, ${behaviorDef.type}->${hasValueMethod.name}()Z
                        move-result v1
                        if-eqz v1, :seed_default
                        return-object p0
                        :seed_default
                        new-instance v0, ${qualityStateCtor.definingClass}
                        sget-object v1, $presetType->${presetAutoField.name}:$presetType
                        const/4 v2, 0x0
                        invoke-direct { v0, v1, v2 }, $qualityStateCtor
                        invoke-virtual { p0, v0 }, $flowableType->${startWithItemRef.name}(Ljava/lang/Object;)$flowableType
                        move-result-object v0
                        return-object v0
                    """.trimIndent(),
                )
                proxyClass.methods.add(helper)
            }

            streamHandler.addInstructions(
                combineIdx,
                """
                    invoke-static/range { v$streamMReg .. v$streamMReg }, ${proxyClass.type}->$QUALITY_STATE_HELPER_NAME($flowableType)$flowableType
                    move-result-object v$streamMReg
                """.trimIndent(),
            )
        }
    }
}
