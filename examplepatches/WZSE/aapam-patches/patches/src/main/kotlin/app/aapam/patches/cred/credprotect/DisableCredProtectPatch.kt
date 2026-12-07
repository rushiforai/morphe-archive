package app.aapam.patches.cred.credprotect

import app.aapam.patches.cred.manifest.manifestFixPatch
import app.aapam.patches.cred.shared.Constants
import app.aapam.patches.util.returnEarly
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val SILENT_CP_MODEL =
    "Lcom/dreamplug/fabrik/ui/cards/credprotect/reactivation/SilentCredProtectModel;"
private const val INTERSTITIAL_CP_MODEL =
    "Lcom/dreamplug/fabrik/ui/cards/credprotect/CredProtectInterstitialModel;"

private val CP_UI_FRAGMENTS = listOf(
    "Lcom/dreamplug/fabrik/ui/credprotect/CredProtectOptInFragment;",
    "Lcom/dreamplug/fabrik/ui/hiddencharges/HiddenChargesCredProtectFragment;",
    "Lcom/dreamplug/fabrik/ui/cards/credprotect/reactivation/SilentCredProtectFragment;",
    "Lcom/dreamplug/fabrik/ui/cards/credprotect/interstitial/CredProtectInterstitialFragment;",
)

private val CP_DIALOG_FRAGMENTS = listOf(
    "Lcom/dreamplug/onboarding/widgets/CredProtectVideoBottomSheet;",
    "Lcom/dreamplug/fabrik/ui/credprotect/LinkEmailListDialog;",
)

private const val HEADLESS_CP_FRAGMENT =
    "Lcom/dreamplug/fabrik/ui/credprotect/HeadlessCredProtectActivationFragment;"

private const val VIEW_PARAM = "Landroid/view/View;"
private const val BUNDLE_PARAM = "Landroid/os/Bundle;"
private const val DART_EXECUTOR_TYPE = "Lio/flutter/embedding/engine/dart/DartExecutor;"
private const val BINARY_MESSENGER_TYPE = "Lio/flutter/plugin/common/BinaryMessenger;"
private const val MESSAGE_CODEC_TYPE = "Lio/flutter/plugin/common/MessageCodec;"

private data class TriggerAuthBridge(
    val setupFingerprint: Fingerprint,
    val hostChannel: String,
    val flutterReplyChannel: String,
    val sendFailureMessage: Boolean,
)

private val TRIGGER_AUTH_BRIDGES = listOf(
    TriggerAuthBridge(
        setupFingerprint = CredProtectHostApiSetupFingerprint,
        hostChannel = "dev.flutter.pigeon.card_management.CredProtectHostApi.triggerAuth",
        flutterReplyChannel = "dev.flutter.pigeon.card_management.CredProtectFlutterApi.authCodeCancelled",
        sendFailureMessage = false,
    ),
    TriggerAuthBridge(
        setupFingerprint = OnboardingCredProtectHostApiSetupFingerprint,
        hostChannel = "dev.flutter.pigeon.growth.OnboardingCredProtectHostApi.triggerAuth",
        flutterReplyChannel = "dev.flutter.pigeon.growth.OnboardingCredProtectFlutterApi.authCodeFailure",
        sendFailureMessage = true,
    ),
    TriggerAuthBridge(
        setupFingerprint = SgbCredProtectHostApiSetupFingerprint,
        hostChannel = "dev.flutter.pigeon.networth.SgbCredProtectHostApi.triggerAuth",
        flutterReplyChannel = "dev.flutter.pigeon.networth.SgbCredProtectFlutterApi.authCodeFailure",
        sendFailureMessage = true,
    ),
)

private const val CP_FILTER_HELPER =
    "Lapp/aapam/extension/cred/CredProtectFilterHelper;"
private const val PORTAL_PIGEONS_PREFIX =
    "Lcom/dreamplug/flutter/Pigeons/PortalHelperPigeons$"

private val LIBAPP_NUDGE_REPLACEMENTS = listOf(
    byteArrayOf(0x9a.toByte()) + "cp_nudge_data".toByteArray(Charsets.US_ASCII) to
        byteArrayOf(0x9a.toByte()) + "cp_nudge_none".toByteArray(Charsets.US_ASCII),
    byteArrayOf(0xae.toByte()) + "cred_protect_nudge_item".toByteArray(Charsets.US_ASCII) to
        byteArrayOf(0xae.toByte()) + "cred_protect_nudge_none".toByteArray(Charsets.US_ASCII),
    byteArrayOf(0xae.toByte()) + "bank_cred_protect_nudge".toByteArray(Charsets.US_ASCII) to
        byteArrayOf(0xae.toByte()) + "bank_cred_protect_noopx".toByteArray(Charsets.US_ASCII),
).onEach { (search, replace) ->
    require(search.size == replace.size) { "libapp.so replacement length mismatch" }
}

/**
 * Neutralizes Flutter-side CRED Protect card nudge template keys in `libapp.so`
 * as a backup for responses or local caches not routed through PortalNetwork.
 */
internal val disableCredProtectResourcePatch = rawResourcePatch {
    compatibleWith(Constants.COMPATIBILITY_CRED)

    execute {
        val baseManifest = this["AndroidManifest.xml"]
        val apkDir = baseManifest.parentFile ?: baseManifest
        val abiEntries = listOf("lib/arm64-v8a/libapp.so", "lib/armeabi-v7a/libapp.so")

        abiEntries.forEach { relPath ->
            val candidates = linkedSetOf(
                this[relPath],
                apkDir.resolve(relPath),
                apkDir.resolve("root/$relPath"),
            ).filter { it.exists() }
            if (candidates.isEmpty()) return@forEach

            val bytes = candidates.first().readBytes()
            var modified = false
            for ((search, replace) in LIBAPP_NUDGE_REPLACEMENTS) {
                for (i in 0..(bytes.size - search.size)) {
                    var match = true
                    for (j in search.indices) {
                        if (bytes[i + j] != search[j]) {
                            match = false
                            break
                        }
                    }
                    if (match) {
                        for (j in replace.indices) {
                            bytes[i + j] = replace[j]
                        }
                        modified = true
                    }
                }
            }
            if (modified) {
                candidates.forEach { it.writeBytes(bytes) }
                val rootOut = apkDir.resolve("root/$relPath")
                if (rootOut.parentFile?.exists() == true || candidates.none { it.absolutePath == rootOut.absolutePath }) {
                    rootOut.parentFile?.mkdirs()
                    rootOut.writeBytes(bytes)
                }
            }
        }
    }
}

@Suppress("unused")
val disableCredProtectPatch = bytecodePatch(
    name = "Disable CRED Protect",
    description = "Suppresses CRED Protect consent prompts before they open, forces CP consent shown " +
        "status to true, strips card CP nudge banners, and blocks gmail.readonly OAuth with clean cancellation callbacks.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_CRED)
    dependsOn(manifestFixPatch, disableCredProtectResourcePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val navigatorClass = CredProtectCustomLoadNavFingerprint.method.parameterTypes
            .firstOrNull()?.toString()
            ?: error("Failed to resolve Navigator class from CredProtectCustomLoadNavFingerprint")

        val navBaseClass = HiddenChargesNavDataFingerprint.classDef.superclass
            ?: error("Failed to resolve NavigationData base class")

        // 1. Collect all CRED Protect NavigationData classes dynamically
        val cpNavClasses = linkedSetOf(
            HiddenChargesNavDataFingerprint.classDef.type,
            CredProtectRelinkNavDataFingerprint.classDef.type,
            CredProtectHeadlessNavDataFingerprint.classDef.type,
            EmailSelectionListNavDataFingerprint.classDef.type,
        )

        CredProtectCustomLoadNavFingerprint.method.instructions.forEach { ins ->
            if (ins.opcode == Opcode.NEW_INSTANCE) {
                val targetType = ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type
                if (targetType != null && classDefByOrNull(targetType)?.superclass == navBaseClass) {
                    cpNavClasses.add(targetType)
                }
            }
        }

        classDefForEach { classDef ->
            if (classDef.superclass == navBaseClass &&
                classDef.fields.any { it.type == SILENT_CP_MODEL || it.type == INTERSTITIAL_CP_MODEL }
            ) {
                cpNavClasses.add(classDef.type)
            }
        }

        // 2. Primary native front-door block: drop CRED Protect navigation events in Navigator$1.invokeSuspend
        val navLambda = NavigatorSuspendLambdaFingerprint.method
        val navInsns = navLambda.instructions

        val stateTestIdx = navInsns.indexOfFirst { it.opcode == Opcode.IF_EQZ }
            .also { require(it >= 0) { "Coroutine state check not found in Navigator lambda" } }
        val stateAbsReg = (navInsns[stateTestIdx] as OneRegisterInstruction).registerA

        val throwOnFailureIdx = navInsns.indexOfFirst { ins ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ins.opcode == Opcode.INVOKE_STATIC &&
                ref?.definingClass == "Lkotlin/ResultKt;" &&
                ref.name == "throwOnFailure"
        }.also { require(it >= 0) { "ResultKt.throwOnFailure not found in Navigator lambda" } }

        val igetNavIdx = (throwOnFailureIdx + 1 until navInsns.size).firstOrNull { idx ->
            navInsns[idx].opcode == Opcode.IGET_OBJECT
        } ?: error("NavigationData IGET_OBJECT not found in Navigator lambda")
        val navAbsReg = (navInsns[igetNavIdx] as OneRegisterInstruction).registerA

        require(stateAbsReg != navAbsReg && stateAbsReg < 16 && navAbsReg < 16) {
            "Unexpected register layout in Navigator lambda (state=$stateAbsReg, nav=$navAbsReg)"
        }

        val navLocalsCount = navLambda.implementation!!.registerCount - parameterRegisterCount(navLambda)
        val scratchReg = formatRegister(stateAbsReg, navLocalsCount)
        val navReg = formatRegister(navAbsReg, navLocalsCount)

        val navGuardInsns = buildString {
            cpNavClasses.forEach { navType ->
                appendLine("instance-of $scratchReg, $navReg, $navType")
                appendLine("if-nez $scratchReg, :aapam_cp_nav_block")
            }
            appendLine("goto :aapam_cp_nav_pass")
            appendLine(":aapam_cp_nav_block")
            appendLine("sget-object $navReg, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;")
            appendLine("return-object $navReg")
            appendLine(":aapam_cp_nav_pass")
            append("nop")
        }
        navLambda.addInstructionsWithLabels(igetNavIdx + 1, navGuardInsns)

        // 3. Primary Flutter front-door block: CardsHandler.getCpConsentShownStatus() -> true
        resolvePigeonImplMethods(
            pigeonSetup = CardManagementPigeonSetupFingerprint.method,
            channelName = "dev.flutter.pigeon.card_management.CardsHandler.getCpConsentShownStatus",
            interfaceParams = emptyList(),
            interfaceReturnType = "Ljava/lang/Boolean;",
        ).forEach { (_, targetMethod) ->
            // Also stub any static boolean state holder read by getCpConsentShownStatus (Lo/ownsAnchor;)
            targetMethod.instructions.forEach { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                if (ins.opcode == Opcode.INVOKE_STATIC &&
                    ref != null &&
                    ref.parameterTypes.isEmpty() &&
                    ref.returnType == "Z"
                ) {
                    mutableClassDefByOrNull(ref.definingClass)?.methods?.firstOrNull { hm ->
                        hm.name == ref.name && hm.parameterTypes.isEmpty() && hm.returnType == "Z"
                    }?.returnEarly(true)
                }
            }

            targetMethod.addInstructions(
                0,
                """
                    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    return-object v0
                """,
            )
        }

        // 3b. Intercept Flutter CredProtectHostApi.triggerAuth bridges (CardManagement, Growth, Networth)
        TRIGGER_AUTH_BRIDGES.forEach { bridge ->
            interceptTriggerAuthBridge(bridge)
        }

        // 3c. Strip CRED Protect nudge banners from PortalNetwork responses and cache reads
        hookPortalCredProtectFilter()

        // 3d. Strip/log CRED Protect payloads from NetworkManager MethodChannel responses
        hookNetworkManagerCredProtectFilter()

        // 3e. Strip CRED Protect payloads from Flutter cronet_http responses (e.g. profile_v4)
        hookCronetCredProtectFilter()

        // 4. Hard-block CredProtectAuthorizationHelper (gmail.readonly OAuth, WebViews, video bottomsheet)
        val authGoogleMethod = CredProtectAuthGoogleOnlyFingerprint.method
        val authHelperInterface = authGoogleMethod.parameterTypes.first().toString()
        val authDefaultImplClass = mutableClassDefBy(CredProtectAuthGoogleOnlyFingerprint.classDef)

        val authEntryMethods = linkedSetOf(authGoogleMethod)
        authDefaultImplClass.methods.forEach { m ->
            val params = m.parameterTypes.map { it.toString() }
            val isStaticVoidOnHelper = (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.returnType == "V" &&
                params.firstOrNull() == authHelperInterface
            if (!isStaticVoidOnHelper) return@forEach

            val insns = m.implementation?.instructions.orEmpty()
            val isGoogleWrapper = params.size == 1 && insns.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ins.opcode == Opcode.INVOKE_STATIC &&
                    ref?.definingClass == authDefaultImplClass.type &&
                    ref.name == authGoogleMethod.name &&
                    ref.parameterTypes.map { it.toString() } == authGoogleMethod.parameterTypes.map { it.toString() }
            }
            val isThirdPartyRouter = params == listOf(authHelperInterface, "Ljava/lang/String;")
            val isWebViewLauncher = params == listOf(
                authHelperInterface,
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
            )
            if (isGoogleWrapper || isThirdPartyRouter || isWebViewLauncher) {
                authEntryMethods.add(m)
            }
        }

        authEntryMethods.forEach { m ->
            m.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    invoke-interface { p0, v0 }, $authHelperInterface->setAuthInProgress(Z)V
                    invoke-interface { p0 }, $authHelperInterface->onUserCancelled()V
                    return-void
                """,
            )
        }

        // 5. Fallback auto-pop / dismiss on direct fragment & bottom-sheet entry points
        val navigatorDef = classDefBy(navigatorClass)
        val popDefaultMethod = navigatorDef.methods.firstOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf(navigatorClass, "Ljava/lang/String;", "I")
        } ?: error("Failed to locate popBackStack\$default on $navigatorClass")
        val popDefaultRef = "${popDefaultMethod.definingClass}->${popDefaultMethod.name}" +
            "(${navigatorClass}Ljava/lang/String;I)V"

        CP_UI_FRAGMENTS.forEach { fragType ->
            val fragClass = mutableClassDefByOrNull(fragType) ?: return@forEach
            val navGetter = fragClass.methods.firstOrNull { m ->
                m.parameterTypes.isEmpty() && m.returnType == navigatorClass
            } ?: return@forEach
            val invokeOp = if ((navGetter.accessFlags and AccessFlags.PRIVATE.value) != 0) {
                "invoke-direct"
            } else {
                "invoke-virtual"
            }
            val onViewCreated = fragClass.methods.firstOrNull { m ->
                m.name == "onViewCreated" &&
                    m.parameterTypes.map { it.toString() } == listOf(VIEW_PARAM, BUNDLE_PARAM) &&
                    m.returnType == "V"
            } ?: return@forEach

            val superIdx = onViewCreated.instructions.indexOfFirst { ins ->
                ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE
            }
            if (superIdx >= 0) {
                onViewCreated.addInstructions(
                    superIdx + 1,
                    """
                        $invokeOp { p0 }, $fragType->${navGetter.name}()$navigatorClass
                        move-result-object v0
                        const/4 p1, 0x0
                        const/4 p2, 0x3
                        invoke-static { v0, p1, p2 }, $popDefaultRef
                        return-void
                    """,
                )
            }
        }

        mutableClassDefByOrNull(HEADLESS_CP_FRAGMENT)?.let { headlessClass ->
            val onViewCreated = headlessClass.methods.firstOrNull { m ->
                m.name == "onViewCreated" &&
                    m.parameterTypes.map { it.toString() } == listOf(VIEW_PARAM, BUNDLE_PARAM) &&
                    m.returnType == "V"
            }
            val superIdx = onViewCreated?.instructions?.indexOfFirst { ins ->
                ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE
            } ?: -1
            if (onViewCreated != null && superIdx >= 0) {
                onViewCreated.addInstructions(
                    superIdx + 1,
                    """
                        invoke-virtual { p0 }, $HEADLESS_CP_FRAGMENT->onUserCancelled()V
                        return-void
                    """,
                )
            }
        }

        CP_DIALOG_FRAGMENTS.forEach { dialogType ->
            mutableClassDefByOrNull(dialogType)?.let { dialogClass ->
                val onViewCreated = dialogClass.methods.firstOrNull { m ->
                    m.name == "onViewCreated" &&
                        m.parameterTypes.map { it.toString() } == listOf(VIEW_PARAM, BUNDLE_PARAM) &&
                        m.returnType == "V"
                }
                val superIdx = onViewCreated?.instructions?.indexOfFirst { ins ->
                    ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE
                } ?: -1
                if (onViewCreated != null && superIdx >= 0) {
                    onViewCreated.addInstructions(
                        superIdx + 1,
                        """
                            invoke-virtual { p0 }, $dialogType->dismissAllowingStateLoss()V
                            return-void
                        """,
                    )
                }
            }
        }
    }
}

private fun BytecodePatchContext.resolvePigeonImplMethods(
    pigeonSetup: Method,
    channelName: String,
    interfaceParams: List<String>,
    interfaceReturnType: String,
): List<Pair<ClassDef, MutableMethod>> {
    val insns = pigeonSetup.instructions.toList()
    val channelStrIdx = insns.indexOfFirst { ins ->
        ins.opcode == Opcode.CONST_STRING &&
            ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == channelName
    }.also { require(it >= 0) { "Channel string not found: $channelName" } }

    val handlerWrapperType = (channelStrIdx until minOf(insns.size, channelStrIdx + 25))
        .firstNotNullOfOrNull { idx ->
            val ins = insns[idx]
            if (ins.opcode == Opcode.NEW_INSTANCE) {
                val type = ((ins as ReferenceInstruction).reference as? TypeReference)?.type
                if (type != null && type != "Lio/flutter/plugin/common/BasicMessageChannel;") type else null
            } else {
                null
            }
        } ?: error("Failed to locate MessageHandler wrapper for $channelName")

    val adapterCall = classDefBy(handlerWrapperType).methods
        .firstOrNull { it.name == "onMessage" }
        ?.implementation?.instructions
        ?.firstNotNullOfOrNull { ins ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            if (ins.opcode == Opcode.INVOKE_STATIC && ref != null) ref else null
        } ?: error("Failed to locate static adapter in $handlerWrapperType.onMessage")

    val adapterMethod = classDefBy(adapterCall.definingClass).methods.first { m ->
        m.name == adapterCall.name &&
            m.parameterTypes.map { it.toString() } == adapterCall.parameterTypes.map { it.toString() } &&
            m.returnType == adapterCall.returnType
    }

    val ifaceMethod = adapterMethod.implementation?.instructions?.firstNotNullOfOrNull { ins ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        if (ins.opcode == Opcode.INVOKE_INTERFACE &&
            ref != null &&
            ref.parameterTypes.map { it.toString() } == interfaceParams &&
            ref.returnType == interfaceReturnType
        ) {
            ref
        } else {
            null
        }
    } ?: error("Failed to locate interface method for $channelName")

    val matches = mutableListOf<Pair<ClassDef, MutableMethod>>()
    classDefForEach { classDef ->
        if (classDef.interfaces.contains(ifaceMethod.definingClass)) {
            val mutableCls = mutableClassDefBy(classDef)
            val targetMethod = mutableCls.methods.firstOrNull { m ->
                m.name == ifaceMethod.name &&
                    m.parameterTypes.map { it.toString() } == interfaceParams &&
                    m.returnType == interfaceReturnType
            }
            if (targetMethod != null) {
                matches.add(classDef to targetMethod)
            }
        }
    }
    return matches
}

private fun BytecodePatchContext.interceptTriggerAuthBridge(bridge: TriggerAuthBridge) {
    val setupMethod = bridge.setupFingerprint.method
    val insns = setupMethod.instructions.toList()
    val channelStrIdx = insns.indexOfFirst { ins ->
        ins.opcode == Opcode.CONST_STRING &&
            ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == bridge.hostChannel
    }.also { require(it >= 0) { "Channel string not found: ${bridge.hostChannel}" } }

    val codecGetter = (channelStrIdx until minOf(insns.size, channelStrIdx + 25))
        .firstNotNullOfOrNull { idx ->
            val ins = insns[idx]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            if (ins.opcode == Opcode.INVOKE_STATIC &&
                ref != null &&
                ref.parameterTypes.isEmpty() &&
                ref.returnType == MESSAGE_CODEC_TYPE
            ) {
                ref
            } else {
                null
            }
        } ?: error("Failed to locate MessageCodec getter for ${bridge.hostChannel}")

    val implMatches = resolvePigeonImplMethods(
        pigeonSetup = setupMethod,
        channelName = bridge.hostChannel,
        interfaceParams = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
        interfaceReturnType = "V",
    ).also {
        require(it.isNotEmpty()) { "No implementation found for ${bridge.hostChannel}" }
    }

    implMatches.forEach { (implClass, targetMethod) ->
        val (providerField, dartExecMethod) = findDartExecutorProvider(implClass)
            ?: error("Failed to locate DartExecutor provider field on ${implClass.type}")

        val providerCls = classDefBy(providerField.type)
        val providerInvokeOp = if ((providerCls.accessFlags and AccessFlags.INTERFACE.value) != 0) {
            "invoke-interface"
        } else {
            "invoke-virtual"
        }

        val totalRegs = targetMethod.implementation!!.registerCount
        val localsCount = totalRegs - parameterRegisterCount(targetMethod)
        val messengerReg: String
        val codecReg: String
        val channelNameReg: String
        val channelObjReg: String
        if (localsCount >= 4) {
            messengerReg = "v0"
            codecReg = "v1"
            channelNameReg = "v2"
            channelObjReg = "v3"
        } else {
            require(localsCount >= 3 && localsCount + 1 < 16) {
                "Unsupported register layout in ${implClass.type}.${targetMethod.name} (total=$totalRegs, locals=$localsCount)"
            }
            messengerReg = "v0"
            codecReg = "v1"
            channelNameReg = "v2"
            channelObjReg = "p1"
        }

        val replyPayloadInsns = if (bridge.sendFailureMessage) {
            """
                const-string $messengerReg, "CRED Protect disabled"
                invoke-static { $messengerReg }, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
                move-result-object $messengerReg
                new-instance $codecReg, Ljava/util/ArrayList;
                invoke-direct { $codecReg, $messengerReg }, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
                const/4 $messengerReg, 0x0
                invoke-virtual { $channelObjReg, $codecReg, $messengerReg }, Lio/flutter/plugin/common/BasicMessageChannel;->send(Ljava/lang/Object;Lio/flutter/plugin/common/BasicMessageChannel${'$'}Reply;)V
            """.trimIndent()
        } else {
            """
                const/4 $messengerReg, 0x0
                invoke-virtual { $channelObjReg, $messengerReg, $messengerReg }, Lio/flutter/plugin/common/BasicMessageChannel;->send(Ljava/lang/Object;Lio/flutter/plugin/common/BasicMessageChannel${'$'}Reply;)V
            """.trimIndent()
        }

        targetMethod.addInstructions(
            0,
            """
                iget-object $messengerReg, p0, ${implClass.type}->${providerField.name}:${providerField.type}
                $providerInvokeOp { $messengerReg }, ${providerField.type}->${dartExecMethod.name}()$DART_EXECUTOR_TYPE
                move-result-object $messengerReg
                invoke-virtual { $messengerReg }, $DART_EXECUTOR_TYPE->getBinaryMessenger()$BINARY_MESSENGER_TYPE
                move-result-object $messengerReg
                invoke-static { }, ${codecGetter.definingClass}->${codecGetter.name}()$MESSAGE_CODEC_TYPE
                move-result-object $codecReg
                const-string $channelNameReg, "${bridge.flutterReplyChannel}"
                new-instance $channelObjReg, Lio/flutter/plugin/common/BasicMessageChannel;
                invoke-direct { $channelObjReg, $messengerReg, $channelNameReg, $codecReg }, Lio/flutter/plugin/common/BasicMessageChannel;-><init>(${BINARY_MESSENGER_TYPE}Ljava/lang/String;${MESSAGE_CODEC_TYPE})V
                $replyPayloadInsns
                return-void
            """.trimIndent(),
        )
    }
}

private fun BytecodePatchContext.hookPortalCredProtectFilter() {
    // Hook binary / cache response builder (`PortalHelperPigeons$component2$A`)
    val bytesBuilderMethod = PortalBytesResponseBuilderFingerprint.method
    val bytesBuilderCls = bytesBuilderMethod.definingClass
    val bytesField = classDefBy(bytesBuilderCls).fields.firstOrNull { it.type == "[B" }
        ?: error("Failed to locate [B field on $bytesBuilderCls")
    val bytesLocals = bytesBuilderMethod.implementation!!.registerCount - parameterRegisterCount(bytesBuilderMethod)
    require(bytesLocals >= 1) { "Expected >= 1 local register in $bytesBuilderCls.${bytesBuilderMethod.name}" }
    bytesBuilderMethod.addInstructions(
        0,
        """
            iget-object v0, p0, $bytesBuilderCls->${bytesField.name}:[B
            invoke-static { v0 }, $CP_FILTER_HELPER->filterBytes([B)[B
            move-result-object v0
            iput-object v0, p0, $bytesBuilderCls->${bytesField.name}:[B
        """,
    )

    // Hook unified Portal envelope builder (`PortalHelperPigeons$getTopUpAmountannotations$copydefault`)
    // to also filter plain JSON string responses before returning to Flutter.
    val bytesWrapperType = bytesBuilderMethod.returnType
    var hookedEnvelope = false
    classDefForEach { classDef ->
        if (!classDef.type.startsWith(PORTAL_PIGEONS_PREFIX)) return@classDefForEach
        val fields = classDef.fields.toList()
        if (fields.size != 4 || fields.none { it.type == bytesWrapperType }) return@classDefForEach

        var strWrapField: Field? = null
        var strBodyField: Field? = null
        for (field in fields) {
            if (!field.type.startsWith(PORTAL_PIGEONS_PREFIX)) continue
            val wrapCls = classDefByOrNull(field.type) ?: continue
            val wrapFields = wrapCls.fields.toList()
            val bodyField = wrapFields.singleOrNull { it.type == "Ljava/lang/String;" }
            val hasHeadersAndStatus = wrapFields.any { it.type == "Ljava/lang/Long;" } &&
                wrapFields.any { it.type == "Ljava/util/Map;" } &&
                wrapFields.none { it.type == "[B" }
            if (bodyField != null && hasHeadersAndStatus) {
                strWrapField = field
                strBodyField = bodyField
                break
            }
        }
        val targetWrapField = strWrapField ?: return@classDefForEach
        val targetBodyField = strBodyField ?: return@classDefForEach

        val buildMethod = mutableClassDefBy(classDef).methods.firstOrNull { m ->
            m.name != "<init>" &&
                m.parameterTypes.isEmpty() &&
                m.returnType.startsWith(PORTAL_PIGEONS_PREFIX)
        } ?: return@classDefForEach

        val buildLocals = buildMethod.implementation!!.registerCount - parameterRegisterCount(buildMethod)
        require(buildLocals >= 2) { "Expected >= 2 locals in ${classDef.type}.${buildMethod.name}" }
        buildMethod.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, ${classDef.type}->${targetWrapField.name}:${targetWrapField.type}
                if-eqz v0, :aapam_portal_skip_str
                iget-object v1, v0, ${targetWrapField.type}->${targetBodyField.name}:Ljava/lang/String;
                invoke-static { v1 }, $CP_FILTER_HELPER->filterJson(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v1
                iput-object v1, v0, ${targetWrapField.type}->${targetBodyField.name}:Ljava/lang/String;
                :aapam_portal_skip_str
                nop
            """,
        )
        hookedEnvelope = true
    }
    require(hookedEnvelope) { "Failed to locate PortalHelperPigeons response envelope builder" }
}

private fun BytecodePatchContext.hookNetworkManagerCredProtectFilter() {
    val nmClass = mutableClassDefBy(NetworkManagerHandlerFingerprint.classDef)
    var hookedCount = 0

    nmClass.methods.forEach { method ->
        val insns = method.implementation?.instructions?.toList() ?: return@forEach
        val hasResultSuccess = insns.any { ins ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ins.opcode == Opcode.INVOKE_INTERFACE &&
                ref?.definingClass == "Lio/flutter/plugin/common/MethodChannel\$Result;" &&
                ref.name == "success"
        }
        if (!hasResultSuccess) return@forEach

        val localsCount = method.implementation!!.registerCount - parameterRegisterCount(method)
        for (i in 0 until insns.size - 1) {
            val ins = insns[i]
            val next = insns[i + 1]
            if (ins.opcode != Opcode.INVOKE_VIRTUAL || next.opcode != Opcode.MOVE_RESULT_OBJECT) continue
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass != "Lokhttp3/ResponseBody;" || ref.parameterTypes.isNotEmpty()) continue

            val targetReg = formatRegister((next as OneRegisterInstruction).registerA, localsCount)
            when (ref.returnType) {
                "Ljava/lang/String;" -> {
                    method.addInstructions(
                        i + 2,
                        """
                            invoke-static { $targetReg }, $CP_FILTER_HELPER->filterJson(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object $targetReg
                        """,
                    )
                    hookedCount++
                    break
                }
                "[B" -> {
                    method.addInstructions(
                        i + 2,
                        """
                            invoke-static { $targetReg }, $CP_FILTER_HELPER->filterBytes([B)[B
                            move-result-object $targetReg
                        """,
                    )
                    hookedCount++
                    break
                }
            }
        }
    }

    require(hookedCount >= 2) {
        "Expected >= 2 NetworkManager ResponseBody hooks, found $hookedCount"
    }
}

private const val CP_CRONET_HELPER =
    "Lapp/aapam/extension/cred/CredProtectCronetHelper;"
private const val CRONET_URL_REQUEST = "Lorg/chromium/net/UrlRequest;"
private const val CRONET_URL_RESPONSE_INFO = "Lorg/chromium/net/UrlResponseInfo;"

private fun BytecodePatchContext.hookCronetCredProtectFilter() {
    val proxyClass = mutableClassDefByOrNull("Lio/flutter/plugins/cronet_http/UrlRequestCallbackProxy;")
        ?: return
    val callbackField = proxyClass.fields.firstOrNull {
        (it.accessFlags and AccessFlags.STATIC.value) == 0
    } ?: return

    proxyClass.methods.firstOrNull { it.name == "onResponseStarted" }?.addInstructions(
        0,
        """
            iget-object v0, p0, ${proxyClass.type}->${callbackField.name}:${callbackField.type}
            invoke-static { p1, p2, v0 }, $CP_CRONET_HELPER->onResponseStarted($CRONET_URL_REQUEST${CRONET_URL_RESPONSE_INFO}Ljava/lang/Object;)V
        """,
    )

    proxyClass.methods.firstOrNull { it.name == "onReadCompleted" }?.addInstructionsWithLabels(
        0,
        """
            invoke-static { p1, p2, p3 }, $CP_CRONET_HELPER->onReadCompleted($CRONET_URL_REQUEST${CRONET_URL_RESPONSE_INFO}Ljava/nio/ByteBuffer;)Z
            move-result v0
            if-eqz v0, :aapam_cronet_pass_read
            return-void
            :aapam_cronet_pass_read
            nop
        """,
    )

    proxyClass.methods.firstOrNull { it.name == "onSucceeded" }?.addInstructionsWithLabels(
        0,
        """
            invoke-static { p1, p2 }, $CP_CRONET_HELPER->onSucceeded($CRONET_URL_REQUEST$CRONET_URL_RESPONSE_INFO)Z
            move-result v0
            if-eqz v0, :aapam_cronet_pass_succ
            return-void
            :aapam_cronet_pass_succ
            nop
        """,
    )

    proxyClass.methods.firstOrNull { it.name == "onFailed" }?.addInstructions(
        0,
        """
            invoke-static { p1 }, $CP_CRONET_HELPER->onFailed($CRONET_URL_REQUEST)V
        """,
    )
}

private fun BytecodePatchContext.findDartExecutorProvider(implClass: ClassDef): Pair<Field, Method>? {
    implClass.fields.forEach { field ->
        if ((field.accessFlags and AccessFlags.STATIC.value) != 0) return@forEach
        val fieldClass = classDefByOrNull(field.type) ?: return@forEach
        val dartExecMethod = fieldClass.methods.firstOrNull { m ->
            m.parameterTypes.isEmpty() && m.returnType == DART_EXECUTOR_TYPE
        }
        if (dartExecMethod != null) {
            return field to dartExecMethod
        }
    }
    return null
}

private fun parameterRegisterCount(method: Method): Int {
    val isStatic = (method.accessFlags and AccessFlags.STATIC.value) != 0
    var count = if (isStatic) 0 else 1
    method.parameterTypes.forEach { param ->
        val desc = param.toString()
        count += if (desc == "J" || desc == "D") 2 else 1
    }
    return count
}

private fun formatRegister(absReg: Int, localsCount: Int): String =
    if (absReg < localsCount) "v$absReg" else "p${absReg - localsCount}"
