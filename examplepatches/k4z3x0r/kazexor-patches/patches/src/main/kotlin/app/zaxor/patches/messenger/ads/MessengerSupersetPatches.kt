// patches/src/main/kotlin/app/zaxor/patches/messenger/ads/MessengerSupersetPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Wave M Superset Patches for Messenger X0R (+2)
// Adapted from Just-a-lurker/messenger-morphe-patches (GPL-3.0) with zero hardcoded Redex names.

package app.zaxor.patches.messenger.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_ADS_AI
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.disableManifestComponents
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.hookPluginGates
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// ==================== 1. Disable Audience Network ====================

private val AUDIENCE_NETWORK_COMPONENTS = setOf(
    "com.facebook.ads.AudienceNetworkActivity",
)

private val disableAudienceNetworkResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.disableManifestComponents("Disable Audience Network", AUDIENCE_NETWORK_COMPONENTS)
        }
    }
}

@Suppress("unused")
val disableAudienceNetworkPatch = bytecodePatch(
    name = "Disable Audience Network",
    description = "Disables Meta Audience Network ad SDK activities in Messenger's manifest so third-party ad activities cannot launch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_ADS_AI)
    dependsOn(messengerSettingsMenuPatch, disableAudienceNetworkResourcePatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.DISABLE_AUDIENCE_NETWORK)
    }
}

// ==================== 2. Remove QuickSnap ====================

private const val QUICKSNAP_PATCH = "Remove QuickSnap"
private const val ATOMIC_INTEGER = "Ljava/util/concurrent/atomic/AtomicInteger;"
private const val QUICKSNAP_SENT_PUSH_IMPL =
    "com.facebook.messaging.quicksnap.notify.plugins.quicksnapsent.notificationdatahandler.MsgrQuicksnapSentNotificationPushDataHandlerImpl"
private const val QUICKSNAP_REACTION_PUSH_IMPL =
    "com.facebook.messaging.quicksnap.notify.plugins.quicksnapreaction.notificationdatahandler.MsgrQuicksnapReactionNotificationPushDataHandlerImpl"

private val QUICKSNAP_MANIFEST_COMPONENTS = setOf(
    "com.facebook.messaging.quicksnap.appwidget.QuicksnapTileService",
    "com.facebook.messaging.quicksnap.appwidget.QuicksnapAppWidgetProvider",
    "com.facebook.messaging.quicksnap.appwidget.QuicksnapAppWidgetProvider2x2",
    "com.facebook.messaging.quicksnap.appwidget.QuicksnapWidgetReinstallReceiver",
    "com.facebook.messaging.quicksnap.QuicksnapActivity",
    "com.facebook.messaging.quicksnap.smoreentry.loading.SmoreModuleLoadingActivity",
)

private val disableQuickSnapManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.disableManifestComponents(QUICKSNAP_PATCH, QUICKSNAP_MANIFEST_COMPONENTS)
        }
    }
}

private fun msgHoldsString(method: Method, literal: String): Boolean =
    method.implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == literal
    } == true

private fun msgEnumConstantField(enumClass: ClassDef, literal: String): FieldReference? {
    enumClass.staticFields.firstOrNull { it.name == literal && it.type == enumClass.type }?.let { return it }
    val init = enumClass.methods.firstOrNull { it.name == "<clinit>" }?.implementation ?: return null
    var lastString: String? = null
    for (insn in init.instructions) {
        val ref = (insn as? ReferenceInstruction)?.reference
        if (ref is StringReference) {
            lastString = ref.string
        } else if (ref is FieldReference && ref.definingClass == enumClass.type && ref.type == enumClass.type && lastString == literal) {
            return ref
        }
    }
    return null
}

private fun MutableMethod.guardReturnFalse(featureId: String) {
    if (localRegisterCount() < 1) {
        throw PatchException("$QUICKSNAP_PATCH: $definingClass->$name needs >= 1 local register.")
    }
    val orig = getInstruction(0)
    addInstructionsWithLabels(
        0,
        """
            const-string v0, "$featureId"
            invoke-static { v0 }, $RUNTIME_CLASS->isFeatureEnabled(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :zaxor_qs_orig
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
        ExternalLabel("zaxor_qs_orig", orig),
    )
}

private fun MutableMethod.guardReturnVoid(featureId: String) {
    if (localRegisterCount() < 1) {
        throw PatchException("$QUICKSNAP_PATCH: $definingClass->$name needs >= 1 local register.")
    }
    val orig = getInstruction(0)
    addInstructionsWithLabels(
        0,
        """
            const-string v0, "$featureId"
            invoke-static { v0 }, $RUNTIME_CLASS->isFeatureEnabled(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :zaxor_qs_orig
            return-void
        """.trimIndent(),
        ExternalLabel("zaxor_qs_orig", orig),
    )
}

@Suppress("unused")
val removeQuickSnapPatch = bytecodePatch(
    name = QUICKSNAP_PATCH,
    description = "Removes Messenger's QuickSnap / Instants / S'more ephemeral photo sharing from the inbox tray, corner peek, toolbar, jewels, widgets, and push notifications.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch, disableQuickSnapManifestPatch)
    extendWith(EXTENSION_FILE)

    execute {
        val feat = MessengerFeatureId.REMOVE_QUICKSNAP
        val surfaceEnums = mutableListOf<ClassDef>()
        val modeEnums = mutableListOf<ClassDef>()

        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            val clinit = cd.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
            if (msgHoldsString(clinit, "INBOX_TAB_CORNER_PEEK") && msgHoldsString(clinit, "INBOX_TRAY")) {
                surfaceEnums += cd
            }
            if (msgHoldsString(clinit, "CORNER_PEEK") && msgHoldsString(clinit, "TRAY") && msgHoldsString(clinit, "NEITHER")) {
                modeEnums += cd
            }
        }

        val surfaceEnum = surfaceEnums.singleOrNull()
            ?: throw PatchException("$QUICKSNAP_PATCH: expected 1 surface enum, found ${surfaceEnums.size}.")
        val modeEnum = modeEnums.singleOrNull()
            ?: throw PatchException("$QUICKSNAP_PATCH: expected 1 display mode enum, found ${modeEnums.size}.")
        val peopleCornerPeek = msgEnumConstantField(surfaceEnum, "PEOPLE_TAB_CORNER_PEEK")
            ?: throw PatchException("$QUICKSNAP_PATCH: PEOPLE_TAB_CORNER_PEEK not found on ${surfaceEnum.type}.")
        val storiesCornerPeek = msgEnumConstantField(surfaceEnum, "STORIES_TAB_CORNER_PEEK")
            ?: throw PatchException("$QUICKSNAP_PATCH: STORIES_TAB_CORNER_PEEK not found on ${surfaceEnum.type}.")
        val neitherField = msgEnumConstantField(modeEnum, "NEITHER")
            ?: throw PatchException("$QUICKSNAP_PATCH: NEITHER not found on ${modeEnum.type}.")

        val surfaceGates = mutableListOf<Method>()
        val cornerPeekClasses = mutableListOf<ClassDef>()
        val modeGetters = mutableListOf<Method>()
        val sentPushHandlers = mutableListOf<Method>()
        val reactionPushHandlers = mutableListOf<Method>()

        val expectedSurfaceGateParams = listOf(FB_USER_SESSION, surfaceEnum.type, "Z")
        val expectedModeGetterParams = listOf(FB_USER_SESSION)

        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            var readsPeoplePeek = false
            var readsStoriesPeek = false
            var hasStaticSelfGate = false
            var hasInstanceSessionCheck = false

            for (m in cd.methods) {
                val impl = m.implementation ?: continue
                val params = m.parameterTypes.map { it.toString() }
                if (m.returnType == "Z" && params == expectedSurfaceGateParams) {
                    surfaceGates += m
                }
                if (AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "Z" && params == listOf(FB_USER_SESSION, cd.type)) {
                    hasStaticSelfGate = true
                }
                if (!AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "Z" && params == expectedModeGetterParams) {
                    hasInstanceSessionCheck = true
                }
                if (!AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == modeEnum.type && params == expectedModeGetterParams) {
                    modeGetters += m
                }
                if (m.returnType == "V" && m.name != "<init>" && m.name != "<clinit>") {
                    if (msgHoldsString(m, QUICKSNAP_SENT_PUSH_IMPL)) sentPushHandlers += m
                    if (msgHoldsString(m, QUICKSNAP_REACTION_PUSH_IMPL)) reactionPushHandlers += m
                }
                for (insn in impl.instructions) {
                    if (insn.opcode == Opcode.SGET_OBJECT) {
                        val ref = (insn as ReferenceInstruction).reference as? FieldReference ?: continue
                        if (ref.definingClass == surfaceEnum.type) {
                            if (ref.name == peopleCornerPeek.name) readsPeoplePeek = true
                            if (ref.name == storiesCornerPeek.name) readsStoriesPeek = true
                        }
                    }
                }
            }
            if (cd.type != surfaceEnum.type && readsPeoplePeek && readsStoriesPeek && hasStaticSelfGate && hasInstanceSessionCheck) {
                cornerPeekClasses += cd
            }
        }

        fun mutableOf(m: Method): MutableMethod =
            mutableClassDefBy(m.definingClass).methods.single { it.hookId() == m.hookId() }

        // 1. Surface eligibility gate
        val surfaceGate = surfaceGates.singleOrNull()
            ?: throw PatchException("$QUICKSNAP_PATCH: expected 1 surface gate, found ${surfaceGates.size}.")
        mutableOf(surfaceGate).guardReturnFalse(feat)

        // 2. Corner peek controller gates
        val cornerPeekClass = cornerPeekClasses.singleOrNull()
            ?: throw PatchException("$QUICKSNAP_PATCH: expected 1 corner peek controller, found ${cornerPeekClasses.size}.")
        val expectedCornerPeekStaticParams = listOf(FB_USER_SESSION, cornerPeekClass.type)
        var cornerPeekPatched = 0
        for (m in cornerPeekClass.methods) {
            if (m.returnType != "Z" || m.implementation == null) continue
            val params = m.parameterTypes.map { it.toString() }
            val isStatic = AccessFlags.STATIC.isSet(m.accessFlags)
            if ((isStatic && params == expectedCornerPeekStaticParams) || (!isStatic && params == expectedModeGetterParams)) {
                mutableOf(m).guardReturnFalse(feat)
                cornerPeekPatched++
            }
        }
        if (cornerPeekPatched == 0) {
            throw PatchException("$QUICKSNAP_PATCH: expected corner peek boolean gates on ${cornerPeekClass.type}.")
        }

        // 3. Display mode controller -> NEITHER + static gates -> false
        val modeGetter = modeGetters.singleOrNull()
            ?: throw PatchException("$QUICKSNAP_PATCH: expected 1 display mode getter, found ${modeGetters.size}.")
        val mutModeGetter = mutableOf(modeGetter)
        if (mutModeGetter.localRegisterCount() < 1) {
            throw PatchException("$QUICKSNAP_PATCH: mode getter lacks 1 local register.")
        }
        val firstModeInsn = mutModeGetter.getInstruction(0)
        mutModeGetter.addInstructionsWithLabels(
            0,
            """
                const-string v0, "$feat"
                invoke-static { v0 }, $RUNTIME_CLASS->isFeatureEnabled(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :zaxor_qs_mode_orig
                sget-object v0, ${neitherField.definingClass}->${neitherField.name}:${neitherField.type}
                return-object v0
            """.trimIndent(),
            ExternalLabel("zaxor_qs_mode_orig", firstModeInsn),
        )

        val modeControllerClass = classDefBy(modeGetter.definingClass)
        val expectedModeStaticParams = listOf(FB_USER_SESSION, modeControllerClass.type)
        var modeGatesPatched = 0
        for (m in modeControllerClass.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "Z" &&
                m.parameterTypes.map { it.toString() } == expectedModeStaticParams &&
                m.implementation != null
            ) {
                mutableOf(m).guardReturnFalse(feat)
                modeGatesPatched++
            }
        }
        if (modeGatesPatched == 0) {
            throw PatchException("$QUICKSNAP_PATCH: expected static QuickSnap gates on ${modeControllerClass.type}.")
        }

        // 4. PluginSocket KillSwitches (both composite gates & static AtomicInteger kill-switch methods)
        val killSwitchAnchors = setOf(
            "messaging.quicksnap.QuicksnapKillSwitch",
            "com.facebook.messaging.quicksnap.plugins.QuicksnapKillSwitch",
            "com.facebook.messaging.inbox.tab.plugins.core.tabtoolbarbutton.quicksnapbutton.InboxTabCoreTabtoolbarbuttonQuicksnapbuttonKillSwitch",
            "com.facebook.messaging.inbox.jewel.plugins.quicksnapsent.InboxJewelQuicksnapsentKillSwitch",
            "com.facebook.messaging.inbox.jewel.plugins.quicksnapreaction.InboxJewelQuicksnapreactionKillSwitch",
        )
        var pluginHooked = hookPluginGates(feat, killSwitchAnchors, required = false)
        val extraStaticGates = mutableListOf<Method>()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "Z" || m.implementation == null) continue
                val params = m.parameterTypes.map { it.toString() }
                if (params.size >= 2 && params[params.size - 2] == ATOMIC_INTEGER && params.last() == "I") {
                    if (killSwitchAnchors.any { msgHoldsString(m, it) }) {
                        extraStaticGates += m
                    }
                }
            }
        }
        for (m in extraStaticGates.distinctBy { it.hookId() }) {
            mutableOf(m).guardReturnFalse(feat)
            pluginHooked++
        }
        if (pluginHooked == 0) {
            throw PatchException("$QUICKSNAP_PATCH: expected >= 1 QuickSnap PluginSocket gate.")
        }

        // 5. Push notification data handlers
        val sentHandler = sentPushHandlers.singleOrNull()
            ?: throw PatchException("$QUICKSNAP_PATCH: expected 1 sent push handler, found ${sentPushHandlers.size}.")
        val reactionHandler = reactionPushHandlers.singleOrNull()
            ?: throw PatchException("$QUICKSNAP_PATCH: expected 1 reaction push handler, found ${reactionPushHandlers.size}.")
        mutableOf(sentHandler).guardReturnVoid(feat)
        mutableOf(reactionHandler).guardReturnVoid(feat)

        markMessengerFeatureApplied(feat)
    }
}
