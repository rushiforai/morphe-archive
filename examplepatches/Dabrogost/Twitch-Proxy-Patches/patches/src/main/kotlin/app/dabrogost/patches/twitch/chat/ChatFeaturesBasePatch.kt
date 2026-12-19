package app.dabrogost.patches.twitch.chat

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.addHelperMethod
import app.dabrogost.patches.twitch.common.ref
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.dabrogost.patches.twitch.common.twitchGqlFilterBasePatch
import app.dabrogost.patches.twitch.player.rnPlayerOverlayBasePatch
import app.dabrogost.patches.twitch.proxy.OkHttpResolver
import app.dabrogost.patches.twitch.proxy.OkHttpSymbols
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val CHAT_EXT_PKG = "Lapp/dabrogost/extension/twitch/chat/"

internal val chatFeaturesBasePatch = bytecodePatch {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(twitchGqlFilterBasePatch, rnPlayerOverlayBasePatch)

    execute {
        val s = OkHttpResolver.resolve(this)

        // Initialize ChatFeaturesConfig SharedPreferences in TwitchApplication.onCreate.
        s.twitchAppOnCreate.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, ${CHAT_EXT_PKG}ChatFeaturesConfig;->init(Landroid/content/Context;)V",
        )

        // Retarget ChatFeaturesSettingsPageFragment superclass to Twitch's bundled androidx Fragment
        // and install the "Chat Features" row in Twitch Settings alongside Proxy & Third-Party Emotes.
        patchChatSettingsPageFragmentSuperclass(s)
        installChatFeaturesSettingsRow(s)
    }
}

private fun BytecodePatchContext.patchChatSettingsPageFragmentSuperclass(s: OkHttpSymbols) {
    val pageFragment = mutableClassDefBy("${CHAT_EXT_PKG}ChatFeaturesSettingsPageFragment;")
    pageFragment.setSuperClass(s.androidxFragmentType)
    val pageCtor = pageFragment.methods.firstOrNull {
        it.name == "<init>" && it.parameters.isEmpty()
    } ?: throw PatchException("ChatFeaturesSettingsPageFragment.<init>() not found")
    replaceMethodBody(
        targetClass = pageFragment,
        method = pageCtor,
        localsCount = 0,
        smaliBody = """
            invoke-direct {p0}, ${s.androidxFragmentType}-><init>()V
            return-void
        """.trimIndent(),
    )
}

private fun installChatFeaturesSettingsRow(s: OkHttpSymbols) {
    val composeType = s.settingsListSectionMethod.parameters[8].type
    val callbackType = s.settingsListSectionMethod.parameters[1].type
    val helperParams = List(7) { callbackType } + composeType

    addHelperMethod(
        targetClass = s.settingsListClass,
        name = "morpheAddChatFeaturesRow",
        paramTypes = helperParams,
        returnType = "V",
        accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        localsCount = 8,
        smaliBody = """
            const-string v0, "Chat Features"
            const/4 v1, 0x0
            invoke-static {p0}, ${CHAT_EXT_PKG}ChatFeaturesSettingsPage;->createComposeClickCallback(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v2
            check-cast v2, $callbackType
            invoke-static {p0}, ${CHAT_EXT_PKG}ChatFeaturesSettingsPage;->composeRowIcon(Ljava/lang/Object;)I
            move-result v3
            const/4 v4, 0x0
            move-object v5, p7
            const/4 v6, 0x0
            const/16 v7, 0x12
            invoke-static/range {v0 .. v7}, ${s.settingsListRowMethod.ref()}
            return-void
        """.trimIndent(),
    )

    val rowCallIndices = s.settingsListSectionMethod.instructions.withIndex()
        .filter { (_, instruction) ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference != null &&
                reference.definingClass == s.settingsListClass.type &&
                reference.name == s.settingsListRowMethod.name &&
                reference.parameterTypes.size == s.settingsListRowMethod.parameters.size
        }
        .map { it.index }
    if (rowCallIndices.size < 2) {
        throw PatchException("Could not locate the Settings account section rows")
    }

    val insertIndex = rowCallIndices[rowCallIndices.size - 2] + 1
    s.settingsListSectionMethod.addInstructions(
        insertIndex,
        "invoke-static/range {p1 .. p8}, ${s.settingsListClass.type}->morpheAddChatFeaturesRow(${helperParams.joinToString("")})V",
    )
}
