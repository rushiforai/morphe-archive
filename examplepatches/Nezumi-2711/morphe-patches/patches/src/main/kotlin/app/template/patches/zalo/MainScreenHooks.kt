package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

// Main-screen hook sites shared by several patches (Liquid glass navigation bar, Modern UI,
// Custom accent color). A shared site is hooked once, with a call into the extension's MainScreen
// dispatcher; the second patch finds the call already there (its own fingerprint would no longer
// match the edited method) and only records itself as a user of the hook.
//
// Resource IDs in this APK are sget reads of non-final R fields on obfuscated R classes, so the
// fingerprints match the R field name (stable) instead of resourceLiteral.

private const val PAGER_HEIGHT = "$MAIN_SCREEN->pagerHeight(Landroid/view/View;I)I"
private const val DEFAULT_LIGHT_STATUS_BAR = "$MAIN_SCREEN->defaultLightStatusBar(Z)Z"

/** MainTabFrameLayout.onMeasure: the pager's EXACTLY height = H - actionBar - height_tab_main - bottomSpacing. */
internal object MainTabFrameLayoutMeasureFingerprint : Fingerprint(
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

/** MainTabFrameLayout.onMeasure once the shared pager height call is in it. */
private object HookedPagerHeightFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/uicontrol/MainTabFrameLayout;",
    name = "onMeasure",
    returnType = "V",
    parameters = listOf("I", "I"),
    filters = listOf(methodCall(definingClass = MAIN_SCREEN, name = "pagerHeight")),
)

/** MainTabView.onCreateView (o5 on 26.12.01, n5 on 26.11.01): inflates maintab_zview and wires the tab bar. */
internal object MainTabCreateViewFingerprint : Fingerprint(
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

/**
 * ZaloLauncherActivity's system-bar state: a null light-status request defaults to false (white
 * icons over the blue header). The run is `Boolean.valueOf(lightNav)`, then `if-eqz lightStatus`.
 */
internal object LauncherStatusBarFingerprint : Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        opcode(Opcode.CHECK_CAST),
        fieldAccess(definingClass = "Lcom/zing/zalo/ui/ZaloLauncherActivity;", name = "Companion"),
        fieldAccess(name = "PrimaryBackgroundColor", type = "I"),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "valueOf"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "booleanValue", location = MatchAfterImmediately()),
    ),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.opcode == Opcode.CHECK_CAST &&
                (it as ReferenceInstruction).reference.toString() == "Lcom/zing/zalo/ui/ZaloLauncherActivity;"
        } == true
    },
)

/** The launcher's system-bar lambda once the shared status bar call is in it. */
private object HookedStatusBarFingerprint : Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        fieldAccess(definingClass = "Lcom/zing/zalo/ui/ZaloLauncherActivity;", name = "Companion"),
        methodCall(definingClass = MAIN_SCREEN, name = "defaultLightStatusBar"),
    ),
)

/**
 * MainTabFrameLayout.onMeasure: before the pager's makeMeasureSpec(height, EXACTLY), the
 * extension may give back the action bar (Modern UI) and the tab bar and bottom spacing
 * (Liquid glass navigation bar) of a screen it set up.
 */
internal fun installPagerHeightHook(patchId: String) {
    HookedPagerHeightFingerprint.methodOrNull?.let { method ->
        registerHooks(patchId, method)
        return
    }
    check(MainTabFrameLayoutMeasureFingerprint.matchAll(1..1).size == 1)
    val method = MainTabFrameLayoutMeasureFingerprint.method
    val matches = MainTabFrameLayoutMeasureFingerprint.instructionMatches
    val subtract = matches[5].getInstruction<TwoRegisterInstruction>()
    val makeSpecIndex = matches[6].index
    val makeSpec = method.getInstruction<FiveRegisterInstruction>(makeSpecIndex)
    check(makeSpec.registerCount == 2 && makeSpec.registerC == subtract.registerA) {
        "Unexpected pager height register in MainTabFrameLayout.onMeasure"
    }
    val height = makeSpec.registerC
    check(height < 16)
    method.addInstructions(makeSpecIndex, """
        invoke-static {p0, v$height}, $PAGER_HEIGHT
        move-result v$height
    """.trimIndent())
    registerHooks(patchId, method)
}

/** Main screen status bar: the light-status default (no explicit request) goes through the dispatcher. */
internal fun installMainStatusBarHook(patchId: String) {
    HookedStatusBarFingerprint.methodOrNull?.let { method ->
        registerHooks(patchId, method)
        return
    }
    check(LauncherStatusBarFingerprint.matchAll(1..1).size == 1)
    val method = LauncherStatusBarFingerprint.method
    val branch = LauncherStatusBarFingerprint.instructionMatches[5]
    val read = LauncherStatusBarFingerprint.instructionMatches[6]
    val next = method.getInstruction<OneRegisterInstruction>(read.index + 1)
    check(next.opcode == Opcode.MOVE_RESULT)
    val result = next.registerA
    check(result < 16)
    method.addInstructions(branch.index, """
        invoke-static {v$result}, $DEFAULT_LIGHT_STATUS_BAR
        move-result v$result
    """.trimIndent())
    registerHooks(patchId, method)
}

/** Before MainTabView.onCreateView returns the inflated MainTabFrameLayout: `invoke-static {root}, [hook]`. */
internal fun hookMainTabCreated(patchId: String, hook: String) {
    check(MainTabCreateViewFingerprint.matchAll(1..1).size == 1)
    val method = MainTabCreateViewFingerprint.method
    val instructions = method.implementation!!.instructions
    val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
    check(returns.size == 1) { "Expected one return in MainTabView.onCreateView, found ${returns.size}" }
    val returnIndex = returns.single()
    check(returnIndex > MainTabCreateViewFingerprint.instructionMatches.last().index)
    val root = method.getInstruction<OneRegisterInstruction>(returnIndex).registerA
    check(root < 16)
    method.addInstruction(returnIndex, "invoke-static {v$root}, $hook")
    registerHooks(patchId, method)
}
