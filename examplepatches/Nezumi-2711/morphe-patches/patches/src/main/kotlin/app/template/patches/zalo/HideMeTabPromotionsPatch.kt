package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

// Hide Me tab promotions (issue 108). The Me tab is a Zinstant template that asks the native side for its rows
// (action.zinstant.tabme.get_items); the rows come from TabMeView.Q6, which flags the rows to drop (zkm.b) and
// removes them. Three hooks:
//  - Q6: right before its hidden-row removal, the extension flags the zBusiness and zCloud rows the options
//    hide, so they vanish with no gap; the same path Zalo uses for rows it hides itself.
//  - TabMeView.Y6: shows the Business tools activation tooltip; skipped while zBusiness is hidden.
//  - zStyle is baked into the server-downloaded zinstant layout, with no data hook, so the extension edits the
//    layout tree (ZOM) at the start of ZinstantRootLayout.setZinstantRootView, for the Me tab sections only: by
//    then the nodes are laid out. The view nodes (sbx/wfx) copy bounds and visibility once, in the dax
//    constructor, so after an edit a fresh dax is built over the edited document and replaces the parameter.
//    The row is flagged GONE, the rows below move up and the body gets shorter. A tree counts as done only
//    after a real edit.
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

/**
 * `ZinstantRootLayout.setZinstantRootView(dax)`: gives the Zinstant root tree to the layout, before the view
 * nodes are shown; the hook may replace the parameter with a `dax` rebuilt over an edited document.
 */
private object ZinstantSetRootFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/zinstant/view/ZinstantRootLayout;",
    name = "setZinstantRootView",
)

@Suppress("unused")
val hideMeTabPromotionsPatch = patch(
    name = "Hide Me tab promotions",
    description = "Hides the zBusiness, zCloud and zStyle promotion rows of the Me tab, each with its own " +
        "switch in Nezumi's Settings.",
    default = true,
) {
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

        registerHooks(PatchId.HIDE_ME_TAB_PROMOTIONS, rowList, activationTip, setRoot)

        attachNezumiSettings("attachMeTabPromotions")
    }
}
