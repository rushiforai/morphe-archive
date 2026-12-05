package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

// Resource IDs in this APK are sget reads of non-final R fields on obfuscated R classes, so the
// fingerprints match the R field name (stable) instead of resourceLiteral.

/** MainTabFrameLayout.onMeasure: the pager's EXACTLY height = H - actionBar - height_tab_main - bottomSpacing. */
private object MainTabFrameLayoutMeasureFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/uicontrol/MainTabFrameLayout;",
    name = "onMeasure",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I", "I"),
    filters = listOf(
        methodCall(definingClass = "Landroid/view/View;", name = "getResources"),
        fieldAccess(opcode = Opcode.SGET, name = "height_tab_main", type = "I"),
        methodCall(definingClass = "Landroid/content/res/Resources;", name = "getDimensionPixelSize"),
        opcode(Opcode.SUB_INT_2ADDR),
        fieldAccess(opcode = Opcode.IGET, definingClass = "this", type = "I"),
        opcode(Opcode.SUB_INT_2ADDR, MatchAfterImmediately()),
        methodCall(definingClass = "Landroid/view/View\$MeasureSpec;", name = "makeMeasureSpec",
            location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        methodCall(definingClass = "Landroid/view/View;", name = "measure"),
    ),
)

/** MainTabView's inset handler (d6 on 26.11.01): sets bottomSpacing and bar height = 52dp + inset.bottom. */
private object MainTabInsetsFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/MainTabView;",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/view/View;", "L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "maintab_root_layout", type = "I"),
        checkCast("Lcom/zing/zalo/uicontrol/MainTabFrameLayout;"),
        methodCall(definingClass = "Lcom/zing/zalo/uicontrol/MainTabFrameLayout;", name = "setBottomSpacing"),
        methodCall(definingClass = "Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;", name = "getOriginMainTabHeight"),
        opcode(Opcode.IGET),
        opcode(Opcode.ADD_INT_2ADDR, MatchAfterImmediately()),
        methodCall(definingClass = "Landroid/view/View;", name = "setLayoutParams"),
    ),
)

/** MainTabView.onCreateView (n5 on 26.11.01): inflates maintab_zview and wires the tab bar. */
private object MainTabCreateViewFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/MainTabView;",
    returnType = "Landroid/view/View;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    filters = listOf(
        string("onCreateView"),
        fieldAccess(opcode = Opcode.SGET, name = "maintab_zview", type = "I"),
        methodCall(definingClass = "Landroid/view/LayoutInflater;", name = "inflate"),
        fieldAccess(opcode = Opcode.SGET, name = "sliding_tabs", type = "I"),
        checkCast("Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;"),
        methodCall(definingClass = "Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;", name = "setViewPager"),
        fieldAccess(opcode = Opcode.SGET, name = "maintab_tip_container", type = "I"),
    ),
)

private object DiscoveryDotFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;",
    name = "<init>",
    filters = listOf(
        string("discovery_reddot_tabbar"),
        methodCall(definingClass = "Lcom/zing/zalo/zdesign/component/Badge;", name = "setIdTracking"),
    ),
)

private object DiscoveryNewBadgeFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;",
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "numnotification", type = "I"),
        string("N"),
        methodCall(definingClass = "Landroid/widget/TextView;", name = "setText",
            location = MatchAfterImmediately()),
    ),
)

private object DockOrderFingerprint : Fingerprint(
    definingClass = "Ly5f;",
    name = "p",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "MESSAGE"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "add", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "PHONEBOOK", location = MatchAfterImmediately()),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "add", location = MatchAfterImmediately()),
    ),
)

private const val CONTACTS_GLASS = "Lapp/template/extension/zalo/navigation/ContactsGlass;"

private object ContactsCreateFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/zalocontact/ui/zaloview/ContactTabZaloView;",
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    filters = listOf(fieldAccess(opcode = Opcode.SGET, name = "chip_tab_all")),
)

private object ContactAlphabetFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "item_contact_tab_alphabet_header"),
        methodCall(definingClass = "Landroid/view/LayoutInflater;", name = "inflate"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

private object StickyAlphabetFillFingerprint : Fingerprint(
    definingClass = "Lb26;",
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "item_contact_tab_alphabet_header"),
        methodCall(definingClass = "Landroid/view/View;", name = "setBackgroundColor"),
    ),
)

private object StickyAlphabetDrawFingerprint : Fingerprint(
    definingClass = "Lb26;",
    filters = listOf(
        methodCall(definingClass = "Landroid/graphics/Canvas;", name = "translate"),
        methodCall(definingClass = "Landroid/view/View;", name = "draw", location = MatchAfterImmediately()),
    ),
)

@Suppress("unused")
val liquidGlassNavigationBarPatch = bytecodePatch(
    name = "Thanh điều hướng kính lỏng",
    description = "Biến thanh tab thành dock nổi, làm mờ nội dung cuộn phía sau. Có thể bật, tắt và tùy chỉnh trong Zen Setting.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.11.01")),
    ))

    dependsOn(nativeSignaturePatch, foldMessagesPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val dockProgress = mutableClassDefBy("Lcom/zing/zalo/ui/maintab/widget/CustomMainTab\$TabMainView;")
            .methods.single { it.name == "setProgess" && it.parameterTypes == listOf("F") }
        val dockProgressBody = checkNotNull(dockProgress.implementation).instructions
        val dockLabels = dockProgressBody.indices.filter { index ->
            val call = dockProgressBody[index] as? FiveRegisterInstruction
            call?.registerC == 6 && (call as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference.toString() == "Landroid/view/View;->setVisibility(I)V"
        }
        check(dockLabels.size == 2)
        for (index in dockLabels) {
            val call = dockProgressBody[index] as FiveRegisterInstruction
            dockProgress.replaceInstruction(index,
                "invoke-static {v${call.registerC}, v${call.registerD}}, $LIQUID_GLASS_NAV->setDockLabelVisibility(Landroid/view/View;I)V")
        }

        val dockMeasure = mutableClassDefBy("Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;")
            .methods.single { it.name == "onMeasure" && it.parameterTypes == listOf("I", "I") }
        dockMeasure.addInstruction(0,
            "invoke-static {p0, p1}, $LIQUID_GLASS_NAV->spaceDockIcons(Landroid/view/ViewGroup;I)V")

        registerApplied(PatchId.LIQUID_GLASS_NAVIGATION_BAR)
        check(MainTabFrameLayoutMeasureFingerprint.matchAll(1..1).size == 1)
        check(MainTabInsetsFingerprint.matchAll(1..1).size == 1)
        check(MainTabCreateViewFingerprint.matchAll(1..1).size == 1)

        if (DiscoveryDotFingerprint.matchAll(0..1).size == 1) {
            val tracking = DiscoveryDotFingerprint.instructionMatches[1]
            val call = tracking.getInstruction<FiveRegisterInstruction>()
            DiscoveryDotFingerprint.method.addInstruction(tracking.index + 1,
                "invoke-static {v${call.registerC}}, $LIQUID_GLASS_NAV->removeDiscoveryDot(Landroid/view/View;)V")
        }

        check(DiscoveryNewBadgeFingerprint.matchAll(1..1).size == 1)
        DiscoveryNewBadgeFingerprint.let { fingerprint ->
            val badgeText = fingerprint.instructionMatches[1]
            val setText = fingerprint.instructionMatches[2]
            val call = setText.getInstruction<FiveRegisterInstruction>()
            val value = badgeText.getInstruction<OneRegisterInstruction>().registerA
            check(call.registerCount == 2 && call.registerD == value)
            fingerprint.method.replaceInstruction(setText.index,
                "invoke-static {v${call.registerC}, v$value}, $LIQUID_GLASS_NAV->showDiscoveryBadge(Landroid/widget/TextView;Ljava/lang/CharSequence;)V")
        }

        check(DockOrderFingerprint.matchAll(1..1).size == 1)
        DockOrderFingerprint.let { fingerprint ->
            val second = fingerprint.instructionMatches[3]
            val list = second.getInstruction<FiveRegisterInstruction>().registerC
            fingerprint.method.addInstruction(second.index + 1,
                "invoke-static {v$list}, $LIQUID_GLASS_NAV->orderDockTabs(Ljava/util/ArrayList;)V")
        }

        // 1. Pager height: before the pager's makeMeasureSpec(height, EXACTLY), let the extension
        //    give back the bar height and bottom spacing when this screen was wrapped.
        MainTabFrameLayoutMeasureFingerprint.let { fingerprint ->
            val method = fingerprint.method
            val matches = fingerprint.instructionMatches
            val subtract = matches[5].getInstruction<TwoRegisterInstruction>()
            val makeSpecIndex = matches[6].index
            val makeSpec = method.getInstruction<FiveRegisterInstruction>(makeSpecIndex)
            check(makeSpec.registerCount == 2 && makeSpec.registerC == subtract.registerA) {
                "Unexpected pager height register in MainTabFrameLayout.onMeasure"
            }
            val height = makeSpec.registerC
            check(height < 16)
            method.addInstructions(makeSpecIndex, """
                invoke-static {p0, v$height}, $LIQUID_GLASS_NAV->pagerHeight(Landroid/view/View;I)I
                move-result v$height
            """.trimIndent())
            registerHooks(PatchId.LIQUID_GLASS_NAVIGATION_BAR, method)
        }

        // 2. Insets: after the original sets bottomSpacing and bar height = 52dp + inset, put the bar
        //    back to 52dp and lift the pill by inset + 12dp instead.
        MainTabInsetsFingerprint.let { fingerprint ->
            val method = fingerprint.method
            val matches = fingerprint.instructionMatches
            val inset = matches[4].getInstruction<TwoRegisterInstruction>().registerA
            check(matches[5].getInstruction<TwoRegisterInstruction>().registerB == inset)
            val setLayoutParams = matches[6].getInstruction<FiveRegisterInstruction>()
            val tab = setLayoutParams.registerC
            val returnIndex = matches[6].index + 1
            check(method.getInstruction(returnIndex).opcode == Opcode.RETURN_VOID &&
                returnIndex == method.implementation!!.instructions.size - 1) {
                "Unexpected end of MainTabView's inset handler"
            }
            check(tab < 16 && inset < 16)
            method.addInstruction(returnIndex,
                "invoke-static {v$tab, v$inset}, $LIQUID_GLASS_NAV->onInsets(Landroid/view/View;I)V")
            registerHooks(PatchId.LIQUID_GLASS_NAVIGATION_BAR, method)
        }

        // 3. Wrap: before onCreateView returns the inflated MainTabFrameLayout, move the tab bar into
        //    the glass view.
        MainTabCreateViewFingerprint.let { fingerprint ->
            val method = fingerprint.method
            val instructions = method.implementation!!.instructions
            val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
            check(returns.size == 1) { "Expected one return in MainTabView.onCreateView, found ${returns.size}" }
            val returnIndex = returns.single()
            check(returnIndex > fingerprint.instructionMatches.last().index)
            val root = method.getInstruction<OneRegisterInstruction>(returnIndex).registerA
            check(root < 16)
            method.addInstruction(returnIndex, "invoke-static {v$root}, $LIQUID_GLASS_NAV->wrap(Landroid/view/View;)V")
            // Capture the controller before its parameter register is reused for the returned View.
            val rootStore = method.implementation!!.instructions.withIndex().single { (_, instruction) ->
                instruction.opcode == Opcode.IPUT_OBJECT &&
                    (instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference.toString() ==
                        "Lcom/zing/zalo/ui/maintab/MainTabView;->s1:Landroid/view/View;"
            }
            val store = rootStore.value as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
            method.addInstruction(rootStore.index + 1,
                "invoke-static {v${store.registerA}, v${store.registerB}}, $LIQUID_GLASS_NAV->bindMainTab(Landroid/view/View;Ljava/lang/Object;)V")
            registerHooks(PatchId.LIQUID_GLASS_NAVIGATION_BAR, method)
        }

        check(ContactsCreateFingerprint.matchAll(1..1).size == 1)
        val contacts = ContactsCreateFingerprint.method
        val contactReturns = contacts.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
        for ((index, instruction) in contactReturns.asReversed()) {
            val root = (instruction as OneRegisterInstruction).registerA
            contacts.addInstruction(index, "invoke-static/range {v$root .. v$root}, $CONTACTS_GLASS->attach(Landroid/view/View;)V")
        }
        for (match in ContactAlphabetFingerprint.matchAll(2..2)) {
            val result = match.instructionMatches.last()
            val header = result.getInstruction<OneRegisterInstruction>().registerA
            match.method.addInstruction(result.index + 1,
                "invoke-static/range {v$header .. v$header}, $CONTACTS_GLASS->styleAlphabet(Landroid/view/View;)V")
        }

        check(StickyAlphabetFillFingerprint.matchAll(1..1).size == 1)
        StickyAlphabetFillFingerprint.let { fingerprint ->
            val fill = fingerprint.instructionMatches.last()
            val title = fill.getInstruction<FiveRegisterInstruction>().registerC
            fingerprint.method.addInstruction(fill.index + 1,
                "invoke-static/range {v$title .. v$title}, $CONTACTS_GLASS->clearAlphabetFill(Landroid/view/View;)V")
        }

        check(StickyAlphabetDrawFingerprint.matchAll(1..1).size == 1)
        StickyAlphabetDrawFingerprint.let { fingerprint ->
            val translate = fingerprint.instructionMatches[0].getInstruction<FiveRegisterInstruction>()
            val draw = fingerprint.instructionMatches[1]
            val call = draw.getInstruction<FiveRegisterInstruction>()
            check(translate.registerCount == 3 && call.registerCount == 2 && translate.registerC == call.registerD)
            fingerprint.method.replaceInstruction(draw.index,
                "invoke-static {v${call.registerC}, v${call.registerD}, v${translate.registerE}}, $CONTACTS_GLASS->drawStickyAlphabet(Landroid/view/View;Landroid/graphics/Canvas;F)V")
        }

        attachZenSettings("attachLiquidGlassNav")
    }
}
