package app.dabrogost.patches.twitch.emotes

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

private const val EMOTES_EXT_PKG = "Lapp/dabrogost/extension/twitch/emotes/"

@Suppress("unused")
val thirdPartyEmotesPatch = bytecodePatch(
    name = "Third-party emotes",
    description = "Adds 7TV, BTTV, and FFZ emotes in chat with animated emotes, zero-width overlays, " +
        "emote picker, autocomplete, tap-to-preview, image caching, and a settings toggle page.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(twitchGqlFilterBasePatch, rnPlayerOverlayBasePatch)

    execute {
        val s = OkHttpResolver.resolve(this)

        // 1. Enable the compile-time third-party emotes flag.
        val configClass = mutableClassDefBy("${EMOTES_EXT_PKG}ThirdPartyEmoteConfig;")
        replaceMethodBody(
            targetClass = configClass,
            methodName = "isPatchEnabled",
            localsCount = 1,
            smaliBody = """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // 2. Initialize SharedPreferences + prefetch global 7TV/BTTV/FFZ sets on app startup.
        s.twitchAppOnCreate.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, ${EMOTES_EXT_PKG}ThirdPartyEmoteConfig;->init(Landroid/content/Context;)V",
        )

        // 3. Incoming React Native IRC WebSocket frames (PRIVMSG / USERNOTICE / ROOMSTATE) are
        //    transformed via the unified hook in twitchGqlFilterBasePatch
        //    (MorpheGqlFilterHooks.onWebSocketTextMessage).

        // 4. Retarget ThirdPartyEmotesSettingsPageFragment superclass to Twitch's bundled androidx Fragment
        //    and add a "Third-Party Emotes" entry in Twitch Settings right alongside Proxy.
        patchSettingsPageFragmentSuperclass(s)
        installThirdPartyEmotesSettingsRow(s)
    }
}

private fun BytecodePatchContext.patchSettingsPageFragmentSuperclass(s: OkHttpSymbols) {
    val pageFragment = mutableClassDefBy("${EMOTES_EXT_PKG}ThirdPartyEmotesSettingsPageFragment;")
    pageFragment.setSuperClass(s.androidxFragmentType)
    val pageCtor = pageFragment.methods.firstOrNull {
        it.name == "<init>" && it.parameters.isEmpty()
    } ?: throw PatchException("ThirdPartyEmotesSettingsPageFragment.<init>() not found")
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

private fun installThirdPartyEmotesSettingsRow(s: OkHttpSymbols) {
    val composeType = s.settingsListSectionMethod.parameters[8].type
    val callbackType = s.settingsListSectionMethod.parameters[1].type
    val helperParams = List(7) { callbackType } + composeType

    addHelperMethod(
        targetClass = s.settingsListClass,
        name = "morpheAddThirdPartyEmotesRow",
        paramTypes = helperParams,
        returnType = "V",
        accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        localsCount = 8,
        smaliBody = """
            const-string v0, "Third-Party Emotes"
            const/4 v1, 0x0
            invoke-static {p0}, ${EMOTES_EXT_PKG}ThirdPartyEmotesSettingsPage;->createComposeClickCallback(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v2
            check-cast v2, $callbackType
            invoke-static {p0}, ${EMOTES_EXT_PKG}ThirdPartyEmotesSettingsPage;->composeRowIcon(Ljava/lang/Object;)I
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

    // Insert after the unconditional Security & Privacy row so Third-Party Emotes stays visible
    // across restarts (and coexists cleanly with Proxy).
    val insertIndex = rowCallIndices[rowCallIndices.size - 2] + 1

    s.settingsListSectionMethod.addInstructions(
        insertIndex,
        "invoke-static/range {p1 .. p8}, ${s.settingsListClass.type}->morpheAddThirdPartyEmotesRow(${helperParams.joinToString("")})V",
    )
}
