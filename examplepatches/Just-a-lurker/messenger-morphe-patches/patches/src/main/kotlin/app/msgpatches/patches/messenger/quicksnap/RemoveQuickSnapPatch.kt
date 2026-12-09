package app.msgpatches.patches.messenger.quicksnap

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.msgpatches.patches.messenger.shared.EXTENSION_CLASSES
import app.msgpatches.patches.messenger.shared.disableComponentsResourcePatch
import app.msgpatches.patches.messenger.shared.disablePluginGates
import app.msgpatches.patches.messenger.shared.enumConstantField
import app.msgpatches.patches.messenger.shared.holdsString
import app.msgpatches.patches.messenger.shared.mutableMethodOf
import app.msgpatches.patches.messenger.shared.returnEarlyBoolean
import app.msgpatches.patches.messenger.shared.returnEarlyVoid
import app.msgpatches.patches.messenger.shared.singleOrPatchException
import app.msgpatches.patches.shared.Constants.COMPATIBILITY_MESSENGER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PATCH = "Remove QuickSnap"
private const val FB_USER_SESSION = "Lcom/facebook/auth/usersession/FbUserSession;"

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

private val disableQuickSnapComponentsPatch =
    disableComponentsResourcePatch(PATCH, QUICKSNAP_MANIFEST_COMPONENTS)

@Suppress("unused")
val removeQuickSnapPatch = bytecodePatch(
    name = PATCH,
    description = "Removes Messenger's Locket-style ephemeral photo sharing (QuickSnap / Instants / S'more) " +
        "from the inbox tray, corner peek, toolbar, home drawer, jewels, widgets, and push notifications.",
    default = true,
) {
    dependsOn(disableQuickSnapComponentsPatch)
    compatibleWith(COMPATIBILITY_MESSENGER)

    execute {
        val surfaceEnums = mutableListOf<ClassDef>()
        val modeEnums = mutableListOf<ClassDef>()

        classDefForEach { classDef ->
            if (classDef.type.startsWith(EXTENSION_CLASSES)) return@classDefForEach
            val clinit = classDef.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
            if (holdsString(clinit, "INBOX_TAB_CORNER_PEEK") && holdsString(clinit, "INBOX_TRAY")) {
                surfaceEnums += classDef
            }
            if (holdsString(clinit, "CORNER_PEEK") && holdsString(clinit, "TRAY") && holdsString(clinit, "NEITHER")) {
                modeEnums += classDef
            }
        }

        val surfaceEnum = surfaceEnums.singleOrPatchException("$PATCH (surface enum)")
        val modeEnum = modeEnums.singleOrPatchException("$PATCH (display mode enum)")
        val peopleCornerPeek = enumConstantField(surfaceEnum, "PEOPLE_TAB_CORNER_PEEK")
            ?: throw PatchException("$PATCH: PEOPLE_TAB_CORNER_PEEK field not found on ${surfaceEnum.type}")
        val storiesCornerPeek = enumConstantField(surfaceEnum, "STORIES_TAB_CORNER_PEEK")
            ?: throw PatchException("$PATCH: STORIES_TAB_CORNER_PEEK field not found on ${surfaceEnum.type}")
        val neitherField = enumConstantField(modeEnum, "NEITHER")
            ?: throw PatchException("$PATCH: NEITHER field not found on ${modeEnum.type}")

        val surfaceGates = mutableListOf<Method>()
        val cornerPeekClasses = mutableListOf<ClassDef>()
        val modeGetters = mutableListOf<Method>()
        val sentPushHandlers = mutableListOf<Method>()
        val reactionPushHandlers = mutableListOf<Method>()

        val expectedSurfaceGateParams = listOf(FB_USER_SESSION, surfaceEnum.type, "Z")
        val expectedModeGetterParams = listOf(FB_USER_SESSION)

        classDefForEach { classDef ->
            if (classDef.type.startsWith(EXTENSION_CLASSES)) return@classDefForEach
            var readsPeoplePeek = false
            var readsStoriesPeek = false
            var hasStaticSelfGate = false
            var hasInstanceSessionCheck = false

            for (method in classDef.methods) {
                val params = method.parameterTypes.map { it.toString() }
                if (method.implementation == null) continue

                if (method.returnType == "Z" && params == expectedSurfaceGateParams) {
                    surfaceGates += method
                }
                if (AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.returnType == "Z" &&
                    params == listOf(FB_USER_SESSION, classDef.type)
                ) {
                    hasStaticSelfGate = true
                }
                if (!AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.returnType == "Z" &&
                    params == expectedModeGetterParams
                ) {
                    hasInstanceSessionCheck = true
                }
                if (!AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.returnType == modeEnum.type &&
                    params == expectedModeGetterParams
                ) {
                    modeGetters += method
                }
                if (method.returnType == "V" && method.name != "<init>" && method.name != "<clinit>") {
                    if (holdsString(method, QUICKSNAP_SENT_PUSH_IMPL)) sentPushHandlers += method
                    if (holdsString(method, QUICKSNAP_REACTION_PUSH_IMPL)) reactionPushHandlers += method
                }

                for (inst in method.implementation!!.instructions) {
                    if (inst.opcode == Opcode.SGET_OBJECT) {
                        val ref = (inst as ReferenceInstruction).reference as? FieldReference ?: continue
                        if (ref.definingClass == surfaceEnum.type) {
                            if (ref.name == peopleCornerPeek.name) readsPeoplePeek = true
                            if (ref.name == storiesCornerPeek.name) readsStoriesPeek = true
                        }
                    }
                }
            }
            if (classDef.type != surfaceEnum.type && readsPeoplePeek && readsStoriesPeek && hasStaticSelfGate && hasInstanceSessionCheck) {
                cornerPeekClasses += classDef
            }
        }

        // 1. Surface eligibility gate -> false
        val surfaceGate = surfaceGates.singleOrPatchException("$PATCH (surface eligibility gate)")
        mutableMethodOf(surfaceGate).returnEarlyBoolean(false)

        // 2. Corner peek controller -> false
        val cornerPeekClass = cornerPeekClasses.singleOrPatchException("$PATCH (corner peek controller)")
        val expectedCornerPeekStaticParams = listOf(FB_USER_SESSION, cornerPeekClass.type)
        val expectedCornerPeekInstanceParams = listOf(FB_USER_SESSION)
        var cornerPeekPatched = 0
        for (method in cornerPeekClass.methods) {
            if (method.returnType != "Z" || method.implementation == null) continue
            val params = method.parameterTypes.map { it.toString() }
            val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
            if ((isStatic && params == expectedCornerPeekStaticParams) ||
                (!isStatic && params == expectedCornerPeekInstanceParams)
            ) {
                mutableMethodOf(method).returnEarlyBoolean(false)
                cornerPeekPatched++
            }
        }
        if (cornerPeekPatched == 0) {
            throw PatchException("$PATCH: expected corner peek boolean gates on ${cornerPeekClass.type}, found 0")
        }

        // 3. Display mode controller -> always NEITHER + feature gates -> false
        val modeGetter = modeGetters.singleOrPatchException("$PATCH (display mode getter)")
        val mutableModeGetter = mutableMethodOf(modeGetter)
        if ((mutableModeGetter.implementation?.registerCount ?: 0) < 1) {
            throw PatchException("$PATCH: ${modeGetter.definingClass}->${modeGetter.name} needs >= 1 register")
        }
        mutableModeGetter.addInstructions(
            0,
            """
                sget-object v0, ${neitherField.definingClass}->${neitherField.name}:${neitherField.type}
                return-object v0
            """,
        )

        val modeControllerClass = classDefBy(modeGetter.definingClass)
        val expectedModeStaticParams = listOf(FB_USER_SESSION, modeControllerClass.type)
        var modeGatesPatched = 0
        for (method in modeControllerClass.methods) {
            if (AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "Z" &&
                method.parameterTypes.map { it.toString() } == expectedModeStaticParams &&
                method.implementation != null
            ) {
                mutableMethodOf(method).returnEarlyBoolean(false)
                modeGatesPatched++
            }
        }
        if (modeGatesPatched == 0) {
            throw PatchException("$PATCH: expected static QuickSnap gates on ${modeControllerClass.type}, found 0")
        }

        // 4. PluginSocket KillSwitches -> false
        disablePluginGates(
            PATCH,
            "messaging.quicksnap.QuicksnapKillSwitch",
            "com.facebook.messaging.quicksnap.plugins.QuicksnapKillSwitch",
            "com.facebook.messaging.inbox.tab.plugins.core.tabtoolbarbutton.quicksnapbutton.InboxTabCoreTabtoolbarbuttonQuicksnapbuttonKillSwitch",
            "com.facebook.messaging.inbox.jewel.plugins.quicksnapsent.InboxJewelQuicksnapsentKillSwitch",
            "com.facebook.messaging.inbox.jewel.plugins.quicksnapreaction.InboxJewelQuicksnapreactionKillSwitch",
        )

        // 5. Push notification data handlers -> return-void
        val sentHandler = sentPushHandlers.singleOrPatchException("$PATCH (QuickSnap sent notification handler)")
        val reactionHandler = reactionPushHandlers.singleOrPatchException("$PATCH (QuickSnap reaction notification handler)")
        mutableMethodOf(sentHandler).returnEarlyVoid()
        mutableMethodOf(reactionHandler).returnEarlyVoid()
    }
}
