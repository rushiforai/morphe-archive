package app.aapam.patches.cred.credprotect

import app.aapam.patches.cred.manifest.manifestFixPatch
import app.aapam.patches.cred.shared.Constants
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnBoxedBooleanEarly
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference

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
internal val disableCredProtectResourcePatch = patch {
    compatibleWith(Constants.COMPATIBILITY_CRED)

    execute {
        val baseManifest = resourceFile("AndroidManifest.xml")
        val apkDir = baseManifest.parentFile ?: baseManifest
        val abiEntries = listOf("lib/arm64-v8a/libapp.so", "lib/armeabi-v7a/libapp.so")

        abiEntries.forEach { relPath ->
            val candidates = linkedSetOf(
                resourceFile(relPath),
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
val disableCredProtectPatch = patch(
    name = "Disable CRED Protect",
    description = "Suppresses CRED Protect consent prompts before they open, forces CP consent shown " +
        "status to true, strips card CP nudge banners, and blocks gmail.readonly OAuth with clean cancellation callbacks.",
    default = true,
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

        val insertIdx = igetNavIdx + 1
        val navImpl = navLambda.implementation!!
        val passLabel = navImpl.newLabelForIndex(insertIdx)
        navImpl.addInstructions(
            insertIdx,
            listOf(
                BuilderInstruction21c(
                    Opcode.SGET_OBJECT,
                    navAbsReg,
                    ImmutableFieldReference("Lkotlin/Unit;", "INSTANCE", "Lkotlin/Unit;"),
                ),
                BuilderInstruction11x(Opcode.RETURN_OBJECT, navAbsReg),
            ),
        )
        val blockLabel = navImpl.newLabelForIndex(insertIdx)
        val navGuardInsns = buildList {
            cpNavClasses.forEach { navType ->
                add(
                    BuilderInstruction22c(
                        Opcode.INSTANCE_OF,
                        stateAbsReg,
                        navAbsReg,
                        ImmutableTypeReference(navType),
                    ),
                )
                add(BuilderInstruction21t(Opcode.IF_NEZ, stateAbsReg, blockLabel))
            }
            add(BuilderInstruction10t(Opcode.GOTO, passLabel))
        }
        navImpl.addInstructions(insertIdx, navGuardInsns)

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

            targetMethod.returnBoxedBooleanEarly(true)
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
            val p0 = m.p0Register
            m.addInstructions(
                0,
                listOf(
                    BuilderInstruction11n(Opcode.CONST_4, 0, 0),
                    BuilderInstruction35c(
                        Opcode.INVOKE_INTERFACE,
                        2,
                        p0,
                        0,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(
                            authHelperInterface,
                            "setAuthInProgress",
                            listOf("Z"),
                            "V",
                        ),
                    ),
                    BuilderInstruction35c(
                        Opcode.INVOKE_INTERFACE,
                        1,
                        p0,
                        0,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(
                            authHelperInterface,
                            "onUserCancelled",
                            emptyList(),
                            "V",
                        ),
                    ),
                    BuilderInstruction10x(Opcode.RETURN_VOID),
                ),
            )
        }

        // 5. Fallback auto-pop / dismiss on direct fragment & bottom-sheet entry points
        val navigatorDef = classDefBy(navigatorClass)
        val popDefaultMethod = navigatorDef.methods.firstOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf(navigatorClass, "Ljava/lang/String;", "I")
        } ?: error("Failed to locate popBackStack\$default on $navigatorClass")
        val popDefaultRef = ImmutableMethodReference(
            popDefaultMethod.definingClass,
            popDefaultMethod.name,
            listOf(navigatorClass, "Ljava/lang/String;", "I"),
            "V",
        )

        CP_UI_FRAGMENTS.forEach { fragType ->
            val fragClass = mutableClassDefByOrNull(fragType) ?: return@forEach
            val navGetter = fragClass.methods.firstOrNull { m ->
                m.parameterTypes.isEmpty() && m.returnType == navigatorClass
            } ?: return@forEach
            val invokeOp = if ((navGetter.accessFlags and AccessFlags.PRIVATE.value) != 0) {
                Opcode.INVOKE_DIRECT
            } else {
                Opcode.INVOKE_VIRTUAL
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
                val p0 = onViewCreated.p0Register
                val p1 = p0 + 1
                val p2 = p0 + 2
                onViewCreated.addInstructions(
                    superIdx + 1,
                    listOf(
                        BuilderInstruction35c(
                            invokeOp,
                            1,
                            p0,
                            0,
                            0,
                            0,
                            0,
                            ImmutableMethodReference(fragType, navGetter.name, emptyList(), navigatorClass),
                        ),
                        BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                        BuilderInstruction11n(Opcode.CONST_4, p1, 0),
                        BuilderInstruction11n(Opcode.CONST_4, p2, 3),
                        BuilderInstruction35c(
                            Opcode.INVOKE_STATIC,
                            3,
                            0,
                            p1,
                            p2,
                            0,
                            0,
                            popDefaultRef,
                        ),
                        BuilderInstruction10x(Opcode.RETURN_VOID),
                    ),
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
                val p0 = onViewCreated.p0Register
                onViewCreated.addInstructions(
                    superIdx + 1,
                    listOf(
                        BuilderInstruction35c(
                            Opcode.INVOKE_VIRTUAL,
                            1,
                            p0,
                            0,
                            0,
                            0,
                            0,
                            ImmutableMethodReference(HEADLESS_CP_FRAGMENT, "onUserCancelled", emptyList(), "V"),
                        ),
                        BuilderInstruction10x(Opcode.RETURN_VOID),
                    ),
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
                    val p0 = onViewCreated.p0Register
                    onViewCreated.addInstructions(
                        superIdx + 1,
                        listOf(
                            BuilderInstruction35c(
                                Opcode.INVOKE_VIRTUAL,
                                1,
                                p0,
                                0,
                                0,
                                0,
                                0,
                                ImmutableMethodReference(dialogType, "dismissAllowingStateLoss", emptyList(), "V"),
                            ),
                            BuilderInstruction10x(Opcode.RETURN_VOID),
                        ),
                    )
                }
            }
        }
    }
}

private fun resolvePigeonImplMethods(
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

private fun interceptTriggerAuthBridge(bridge: TriggerAuthBridge) {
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
            Opcode.INVOKE_INTERFACE
        } else {
            Opcode.INVOKE_VIRTUAL
        }

        val totalRegs = targetMethod.implementation!!.registerCount
        val p0 = targetMethod.p0Register
        val localsCount = p0
        val messengerReg: Int
        val codecReg: Int
        val channelNameReg: Int
        val channelObjReg: Int
        if (localsCount >= 4) {
            messengerReg = 0
            codecReg = 1
            channelNameReg = 2
            channelObjReg = 3
        } else {
            require(localsCount >= 3 && localsCount + 1 < 16) {
                "Unsupported register layout in ${implClass.type}.${targetMethod.name} (total=$totalRegs, locals=$localsCount)"
            }
            messengerReg = 0
            codecReg = 1
            channelNameReg = 2
            channelObjReg = p0 + 1
        }

        val basicMessageChannelType = "Lio/flutter/plugin/common/BasicMessageChannel;"
        val sendRef = ImmutableMethodReference(
            basicMessageChannelType,
            "send",
            listOf("Ljava/lang/Object;", "Lio/flutter/plugin/common/BasicMessageChannel\$Reply;"),
            "V",
        )
        val replyPayloadInsns = if (bridge.sendFailureMessage) {
            listOf(
                BuilderInstruction21c(
                    Opcode.CONST_STRING,
                    messengerReg,
                    ImmutableStringReference("CRED Protect disabled"),
                ),
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    1,
                    messengerReg,
                    0,
                    0,
                    0,
                    0,
                    ImmutableMethodReference(
                        "Ljava/util/Collections;",
                        "singletonList",
                        listOf("Ljava/lang/Object;"),
                        "Ljava/util/List;",
                    ),
                ),
                BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, messengerReg),
                BuilderInstruction21c(
                    Opcode.NEW_INSTANCE,
                    codecReg,
                    ImmutableTypeReference("Ljava/util/ArrayList;"),
                ),
                BuilderInstruction35c(
                    Opcode.INVOKE_DIRECT,
                    2,
                    codecReg,
                    messengerReg,
                    0,
                    0,
                    0,
                    ImmutableMethodReference(
                        "Ljava/util/ArrayList;",
                        "<init>",
                        listOf("Ljava/util/Collection;"),
                        "V",
                    ),
                ),
                BuilderInstruction11n(Opcode.CONST_4, messengerReg, 0),
                BuilderInstruction35c(
                    Opcode.INVOKE_VIRTUAL,
                    3,
                    channelObjReg,
                    codecReg,
                    messengerReg,
                    0,
                    0,
                    sendRef,
                ),
            )
        } else {
            listOf(
                BuilderInstruction11n(Opcode.CONST_4, messengerReg, 0),
                BuilderInstruction35c(
                    Opcode.INVOKE_VIRTUAL,
                    3,
                    channelObjReg,
                    messengerReg,
                    messengerReg,
                    0,
                    0,
                    sendRef,
                ),
            )
        }

        targetMethod.addInstructions(
            0,
            buildList {
                add(
                    BuilderInstruction22c(
                        Opcode.IGET_OBJECT,
                        messengerReg,
                        p0,
                        ImmutableFieldReference(implClass.type, providerField.name, providerField.type),
                    ),
                )
                add(
                    BuilderInstruction35c(
                        providerInvokeOp,
                        1,
                        messengerReg,
                        0,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(
                            providerField.type,
                            dartExecMethod.name,
                            emptyList(),
                            DART_EXECUTOR_TYPE,
                        ),
                    ),
                )
                add(BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, messengerReg))
                add(
                    BuilderInstruction35c(
                        Opcode.INVOKE_VIRTUAL,
                        1,
                        messengerReg,
                        0,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(
                            DART_EXECUTOR_TYPE,
                            "getBinaryMessenger",
                            emptyList(),
                            BINARY_MESSENGER_TYPE,
                        ),
                    ),
                )
                add(BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, messengerReg))
                add(
                    BuilderInstruction35c(
                        Opcode.INVOKE_STATIC,
                        0,
                        0,
                        0,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(
                            codecGetter.definingClass,
                            codecGetter.name,
                            emptyList(),
                            MESSAGE_CODEC_TYPE,
                        ),
                    ),
                )
                add(BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, codecReg))
                add(
                    BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        channelNameReg,
                        ImmutableStringReference(bridge.flutterReplyChannel),
                    ),
                )
                add(
                    BuilderInstruction21c(
                        Opcode.NEW_INSTANCE,
                        channelObjReg,
                        ImmutableTypeReference(basicMessageChannelType),
                    ),
                )
                add(
                    BuilderInstruction35c(
                        Opcode.INVOKE_DIRECT,
                        4,
                        channelObjReg,
                        messengerReg,
                        channelNameReg,
                        codecReg,
                        0,
                        ImmutableMethodReference(
                            basicMessageChannelType,
                            "<init>",
                            listOf(BINARY_MESSENGER_TYPE, "Ljava/lang/String;", MESSAGE_CODEC_TYPE),
                            "V",
                        ),
                    ),
                )
                addAll(replyPayloadInsns)
                add(BuilderInstruction10x(Opcode.RETURN_VOID))
            },
        )
    }
}

private fun hookPortalCredProtectFilter() {
    // Hook binary / cache response builder (`PortalHelperPigeons$component2$A`)
    val bytesBuilderMethod = PortalBytesResponseBuilderFingerprint.method
    val bytesBuilderCls = bytesBuilderMethod.definingClass
    val bytesField = classDefBy(bytesBuilderCls).fields.firstOrNull { it.type == "[B" }
        ?: error("Failed to locate [B field on $bytesBuilderCls")
    val bytesP0 = bytesBuilderMethod.p0Register
    require(bytesP0 >= 1) { "Expected >= 1 local register in $bytesBuilderCls.${bytesBuilderMethod.name}" }
    val bytesFieldRef = ImmutableFieldReference(bytesBuilderCls, bytesField.name, "[B")
    bytesBuilderMethod.addInstructions(
        0,
        listOf(
            BuilderInstruction22c(Opcode.IGET_OBJECT, 0, bytesP0, bytesFieldRef),
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC,
                1,
                0,
                0,
                0,
                0,
                0,
                ImmutableMethodReference(CP_FILTER_HELPER, "filterBytes", listOf("[B"), "[B"),
            ),
            BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            BuilderInstruction22c(Opcode.IPUT_OBJECT, 0, bytesP0, bytesFieldRef),
        ),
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

        val buildP0 = buildMethod.p0Register
        require(buildP0 >= 2) { "Expected >= 2 locals in ${classDef.type}.${buildMethod.name}" }
        val buildImpl = buildMethod.implementation!!
        val skipStrLabel = buildImpl.newLabelForIndex(0)
        val bodyFieldRef = ImmutableFieldReference(targetWrapField.type, targetBodyField.name, "Ljava/lang/String;")
        buildImpl.addInstructions(
            0,
            listOf(
                BuilderInstruction22c(
                    Opcode.IGET_OBJECT,
                    0,
                    buildP0,
                    ImmutableFieldReference(classDef.type, targetWrapField.name, targetWrapField.type),
                ),
                BuilderInstruction21t(Opcode.IF_EQZ, 0, skipStrLabel),
                BuilderInstruction22c(Opcode.IGET_OBJECT, 1, 0, bodyFieldRef),
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    1,
                    1,
                    0,
                    0,
                    0,
                    0,
                    ImmutableMethodReference(
                        CP_FILTER_HELPER,
                        "filterJson",
                        listOf("Ljava/lang/String;"),
                        "Ljava/lang/String;",
                    ),
                ),
                BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
                BuilderInstruction22c(Opcode.IPUT_OBJECT, 1, 0, bodyFieldRef),
            ),
        )
        hookedEnvelope = true
    }
    require(hookedEnvelope) { "Failed to locate PortalHelperPigeons response envelope builder" }
}

private fun hookNetworkManagerCredProtectFilter() {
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

        for (i in 0 until insns.size - 1) {
            val ins = insns[i]
            val next = insns[i + 1]
            if (ins.opcode != Opcode.INVOKE_VIRTUAL || next.opcode != Opcode.MOVE_RESULT_OBJECT) continue
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass != "Lokhttp3/ResponseBody;" || ref.parameterTypes.isNotEmpty()) continue

            val targetReg = (next as OneRegisterInstruction).registerA
            val filterRef = when (ref.returnType) {
                "Ljava/lang/String;" -> ImmutableMethodReference(
                    CP_FILTER_HELPER,
                    "filterJson",
                    listOf("Ljava/lang/String;"),
                    "Ljava/lang/String;",
                )
                "[B" -> ImmutableMethodReference(
                    CP_FILTER_HELPER,
                    "filterBytes",
                    listOf("[B"),
                    "[B",
                )
                else -> null
            }
            if (filterRef != null) {
                val invokeInsn = if (targetReg < 16) {
                    BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, targetReg, 0, 0, 0, 0, filterRef)
                } else {
                    BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, targetReg, 1, filterRef)
                }
                method.addInstructions(
                    i + 2,
                    listOf(
                        invokeInsn,
                        BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, targetReg),
                    ),
                )
                hookedCount++
                break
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

private fun hookCronetCredProtectFilter() {
    val proxyClass = mutableClassDefByOrNull("Lio/flutter/plugins/cronet_http/UrlRequestCallbackProxy;")
        ?: return
    val callbackField = proxyClass.fields.firstOrNull {
        (it.accessFlags and AccessFlags.STATIC.value) == 0
    } ?: return

    proxyClass.methods.firstOrNull { it.name == "onResponseStarted" }?.let { method ->
        val p0 = method.p0Register
        val p1 = p0 + 1
        val p2 = p0 + 2
        method.addInstructions(
            0,
            listOf(
                BuilderInstruction22c(
                    Opcode.IGET_OBJECT,
                    0,
                    p0,
                    ImmutableFieldReference(proxyClass.type, callbackField.name, callbackField.type),
                ),
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    3,
                    p1,
                    p2,
                    0,
                    0,
                    0,
                    ImmutableMethodReference(
                        CP_CRONET_HELPER,
                        "onResponseStarted",
                        listOf(CRONET_URL_REQUEST, CRONET_URL_RESPONSE_INFO, "Ljava/lang/Object;"),
                        "V",
                    ),
                ),
            ),
        )
    }

    proxyClass.methods.firstOrNull { it.name == "onReadCompleted" }?.let { method ->
        val p0 = method.p0Register
        val p1 = p0 + 1
        val p2 = p0 + 2
        val p3 = p0 + 3
        val impl = method.implementation!!
        val passLabel = impl.newLabelForIndex(0)
        impl.addInstructions(
            0,
            listOf(
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    3,
                    p1,
                    p2,
                    p3,
                    0,
                    0,
                    ImmutableMethodReference(
                        CP_CRONET_HELPER,
                        "onReadCompleted",
                        listOf(CRONET_URL_REQUEST, CRONET_URL_RESPONSE_INFO, "Ljava/nio/ByteBuffer;"),
                        "Z",
                    ),
                ),
                BuilderInstruction11x(Opcode.MOVE_RESULT, 0),
                BuilderInstruction21t(Opcode.IF_EQZ, 0, passLabel),
                BuilderInstruction10x(Opcode.RETURN_VOID),
            ),
        )
    }

    proxyClass.methods.firstOrNull { it.name == "onSucceeded" }?.let { method ->
        val p0 = method.p0Register
        val p1 = p0 + 1
        val p2 = p0 + 2
        val impl = method.implementation!!
        val passLabel = impl.newLabelForIndex(0)
        impl.addInstructions(
            0,
            listOf(
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    2,
                    p1,
                    p2,
                    0,
                    0,
                    0,
                    ImmutableMethodReference(
                        CP_CRONET_HELPER,
                        "onSucceeded",
                        listOf(CRONET_URL_REQUEST, CRONET_URL_RESPONSE_INFO),
                        "Z",
                    ),
                ),
                BuilderInstruction11x(Opcode.MOVE_RESULT, 0),
                BuilderInstruction21t(Opcode.IF_EQZ, 0, passLabel),
                BuilderInstruction10x(Opcode.RETURN_VOID),
            ),
        )
    }

    proxyClass.methods.firstOrNull { it.name == "onFailed" }?.let { method ->
        val p1 = method.p0Register + 1
        method.addInstruction(
            0,
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC,
                1,
                p1,
                0,
                0,
                0,
                0,
                ImmutableMethodReference(
                    CP_CRONET_HELPER,
                    "onFailed",
                    listOf(CRONET_URL_REQUEST),
                    "V",
                ),
            ),
        )
    }
}

private fun findDartExecutorProvider(implClass: ClassDef): Pair<Field, Method>? {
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
