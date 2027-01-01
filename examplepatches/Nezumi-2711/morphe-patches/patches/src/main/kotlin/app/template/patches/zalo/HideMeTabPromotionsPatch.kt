package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Hide Me tab promotions (issue 108). The Me tab is a Zinstant template that asks the native side for its rows
// (action.zinstant.tabme.get_items); the rows come from TabMeView.Q6, which flags the rows to drop (zkm.b) and
// removes them. The hooks:
//  - Q6: right before its hidden-row removal, the extension flags the zBusiness and zCloud rows the options
//    hide, so they vanish with no gap; the same path Zalo uses for rows it hides itself.
//  - TabMeView.Y6: shows the Business tools activation tooltip; skipped while zBusiness is hidden.
//  - The zCloud red dot of the Me tab is a tip (tip.tabme.zcloud), and the zCloud reminder is one lookup that feeds
//    the row text and the sheet; both answer "nothing to show" while zCloud is hidden (issue 130).
//  - zStyle is baked into the server-downloaded zinstant layout, with no data hook, so the extension edits the
//    layout tree (ZOM) at the start of ZinstantRootLayout.setZinstantRootView, for the Me tab sections only: by
//    then the nodes are laid out. The view nodes (sbx/wfx) copy bounds and visibility once, in the dax
//    constructor, so after an edit a fresh dax is built over the edited document and replaces the parameter.
//    The row is flagged GONE, the rows below move up and the body gets shorter.
//    A theme change lays the same cached document out again, replacing only the values Zalo sees as changed: the
//    row comes back but the body stays short. So ZOMDocument.onUpdateData, which syncs the changed nodes to the
//    views, first has the extension undo its edit, redo it and mark the edited nodes dirty.
//  - The user's own profile (issue 141): the decoration button of the header is not built, and the zStyle button
//    is dropped from the quick access list, while zStyle is hidden. The music bar shows nothing instead of asking
//    for a song or suggesting one; a song that is set takes another path and still shows.
private const val ME_TAB_VIEW = "Lcom/zing/zalo/ui/maintab/me/TabMeView;"
private const val ME_TAB = "Lapp/template/extension/zalo/metab/MeTab;"

/** `TabMeView.Q6(TabMeView)`: builds the row list; holds the row tags of the promotion rows. */
private object MeTabRowListFingerprint : Fingerprint(
    definingClass = ME_TAB_VIEW,
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf(ME_TAB_VIEW),
    filters = listOf(
        string("tab_me_business_tools"),
        string("tab_me_promote_ba"),
        string("tab_me_z_cloud"),
    ),
)

/** `TabMeView.Y6(String)`: shows the tooltip of the "tip.tabme.businesstool.activation" tip. */
private object MeTabActivationTipFingerprint : Fingerprint(
    definingClass = ME_TAB_VIEW,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("tip.any"),
        string("tip.tabme.businesstool.activation"),
    ),
)

/** Sets the red dots of the main tabs from their tips. */
private object MainTabDotsFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/MainTabView;",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(string("tip.any"), string("tip.tabme.zcloud")),
)

/** The zCloud reminder on screen, or null for none. */
private object CloudReminderFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/zalocloud/remind/a;",
    returnType = "L",
    parameters = emptyList(),
    filters = listOf(string("not a zCloud Basic user"), string("a Tab Me tip shows on the zCloud item")),
)

/** `MyProfileView.n5(ActionBarMenu)`: builds the header buttons of the user's own profile. */
private object MyProfileMenuFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/social/presentation/profile/own_profile/MyProfileView;",
    returnType = "V",
    parameters = listOf("Lcom/zing/zalo/zview/actionbar/ActionBarMenu;"),
)

/** `MusicProfileLayoutSwitcher.f()`: only runs for a profile without a song; shows a suggested song or the "add music" text. */
private object ProfileMusicPromptFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/social/presentation/profile/music/MusicProfileLayoutSwitcher;",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("PROFILE_MUSIC"), string("MusicProfileLayoutSwitcher")),
)

/** `ym1.B(ym1, JSONObject)`: parses the quick access buttons (`obk`) of a profile. */
private object ProfileQuickAccessFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("L", "Lorg/json/JSONObject;"),
    filters = listOf(string("quick_access"), string("action.open.story_archive")),
)

/**
 * `ZinstantRootLayout.setZinstantRootView(dax)`: gives the Zinstant root tree to the layout, before the view
 * nodes are shown; the hook may replace the parameter with a `dax` rebuilt over an edited document.
 */
private object ZinstantSetRootFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/zinstant/view/ZinstantRootLayout;",
    name = "setZinstantRootView",
)

/** `ZOMDocument.onUpdateData()`: a document was laid out again; syncs its changed nodes to the views. */
private object ZinstantDocumentUpdateFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/zinstant/zom/node/ZOMDocument;",
    name = "onUpdateData",
    returnType = "V",
    parameters = emptyList(),
)

@Suppress("unused")
val hideMeTabPromotionsPatch = patch(
    name = "Hide Me tab promotions",
    description = "Hides the zBusiness, zCloud and zStyle promotion rows of the Me tab, each with its own " +
        "switch in Nezumi's Settings. The zCloud switch also hides its red dot and reminder; the zStyle switch " +
        "also hides its buttons and the music suggestions on the profile page.",
    default = true,
) {
    category("Ads & clutter")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.HIDE_ME_TAB_PROMOTIONS)

        // Q6: flag the row right before the removal loop reads its hidden flag (the only read of zkm.b in Q6).
        check(MeTabRowListFingerprint.matchAll(1..1).size == 1)
        val rowList = MeTabRowListFingerprint.method
        val flagReads = rowList.implementation!!.instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.IGET_BOOLEAN &&
                (instruction as ReferenceInstruction).reference.toString().endsWith("->b:Z") &&
                (instruction as ReferenceInstruction).reference.toString().startsWith("Lzkm;")
        }
        check(flagReads.size == 1) { "Me tab: expected one zkm.b read in Q6, found ${flagReads.size}" }
        val flagRead = flagReads.single()
        val rowRegister = (flagRead.value as TwoRegisterInstruction).registerB
        check(rowRegister < 16)
        rowList.addInstructions(flagRead.index, "invoke-static {v$rowRegister}, $ME_TAB->hideRow(Ljava/lang/Object;)V")

        // Y6: no activation tooltip while zBusiness is hidden.
        check(MeTabActivationTipFingerprint.matchAll(1..1).size == 1)
        val activationTip = MeTabActivationTipFingerprint.method
        check(activationTip.implementation!!.registerCount > activationTip.parameters.size + 1)
        activationTip.addInstructionsWithLabels(0, """
            invoke-static {}, $ME_TAB->isBusinessTipHidden()Z
            move-result v0
            if-eqz v0, :nezumi_show_tip
            return-void
        """.trimIndent(), ExternalLabel("nezumi_show_tip", activationTip.getInstruction(0)))

        // The dots read their tip from one static lookup by id, which the main tab tooltips use too.
        check(MainTabDotsFingerprint.matchAll(1..1).size == 1)
        val tipLookup = MainTabDotsFingerprint.method.implementation!!.instructions
            .filter { it.opcode == Opcode.INVOKE_STATIC }
            .map { (it as ReferenceInstruction).reference as MethodReference }
            .first { reference -> reference.returnType.startsWith("L") && reference.returnType != "Ljava/lang/String;" &&
                reference.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") }
        val findTip = mutableClassDefBy(tipLookup.definingClass).methods.single {
            it.name == tipLookup.name && it.returnType == tipLookup.returnType &&
                it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/String;")
        }
        findTip.returnEarlyIf("invoke-static {p0}, $ME_TAB->isCloudTipHidden(Ljava/lang/String;)Z",
            "const/4 v0, 0x0\n        return-object v0")

        check(CloudReminderFingerprint.matchAll(1..1).size == 1)
        val cloudReminder = CloudReminderFingerprint.method
        cloudReminder.returnEarlyIf("invoke-static {}, $ME_TAB->isCloudReminderHidden()Z", "const/4 v0, 0x0\n        return-object v0")

        // setZinstantRootView(dax): the Me tab hook may swap in a dax rebuilt over the edited document.
        val setRoot = ZinstantSetRootFingerprint.method
        val daxType = setRoot.parameterTypes.single().toString()
        setRoot.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p1}, $ME_TAB->hideZStyle(Landroid/view/View;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p1
                check-cast p1, $daxType
            """.trimIndent(),
        )

        // Redo the removal on a re-layout, before the changed nodes are synced.
        val documentUpdate = ZinstantDocumentUpdateFingerprint.method
        documentUpdate.addInstructions(0, "invoke-static/range {p0 .. p0}, $ME_TAB->onDocumentUpdate(Ljava/lang/Object;)V")

        // The profile decoration button is only built when the server flag, the one boolean n5 reads, is on.
        check(MyProfileMenuFingerprint.matchAll(1..1).size == 1)
        val profileMenu = MyProfileMenuFingerprint.method
        val decorFlag = profileMenu.implementation!!.instructions.withIndex()
            .single { (_, instruction) -> instruction.opcode == Opcode.SGET_BOOLEAN }
        val decorRegister = (decorFlag.value as OneRegisterInstruction).registerA
        profileMenu.addInstructions(decorFlag.index + 1, """
            invoke-static/range {v$decorRegister .. v$decorRegister}, $ME_TAB->showProfileDecor(Z)Z
            move-result v$decorRegister
        """.trimIndent())

        check(ProfileQuickAccessFingerprint.matchAll(1..1).size == 1)
        val quickAccess = ProfileQuickAccessFingerprint.method
        quickAccess.hookReturnedObject { list ->
            "invoke-static {v$list}, $ME_TAB->removeZStyleQuickAccess(Ljava/util/List;)V"
        }

        // Puts the music view in its empty state (0), so a later layout switch does not bring a removed song back.
        check(ProfileMusicPromptFingerprint.matchAll(1..1).size == 1)
        val musicPrompt = ProfileMusicPromptFingerprint.method
        check(musicPrompt.implementation!!.registerCount in 4..16)
        val musicReferences = musicPrompt.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference }
        val musicView = musicReferences.filterIsInstance<FieldReference>().first()
        val showState = musicReferences.filterIsInstance<MethodReference>().first {
            it.definingClass == musicView.type && it.returnType == "V" &&
                it.parameterTypes.map { type -> type.toString() } == listOf("I", "Ljava/lang/Object;")
        }
        musicPrompt.addInstructionsWithLabels(0, """
            invoke-static {}, $ME_TAB->isProfileMusicPromptHidden()Z
            move-result v0
            if-eqz v0, :nezumi_show_prompt
            const/16 v0, 0x8
            invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
            iget-object v0, p0, $musicView
            if-eqz v0, :nezumi_show_prompt
            const/4 v1, 0x0
            const/4 v2, 0x0
            invoke-virtual {v0, v1, v2}, $showState
            return-void
        """.trimIndent(), ExternalLabel("nezumi_show_prompt", musicPrompt.getInstruction(0)))

        registerHooks(PatchId.HIDE_ME_TAB_PROMOTIONS, rowList, activationTip, setRoot, documentUpdate, findTip,
            cloudReminder, profileMenu, quickAccess, musicPrompt)

        attachNezumiSettings("attachMeTabPromotions")
    }
}
