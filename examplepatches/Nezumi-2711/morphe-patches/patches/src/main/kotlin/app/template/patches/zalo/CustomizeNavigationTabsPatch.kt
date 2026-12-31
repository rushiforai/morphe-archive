package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

/**
 * The main-tab list builder (ykf.p on 26.12.01): adds the enabled tabs to the list, then reads its
 * size and every tab's index with indexOf. The only ArrayList.size() in the method carries the
 * label the MORE-tab gate jumps to.
 */
private object TabListBuilderFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("ENABLE_GROUP_TAB"),
        string("ENABLE_TIMELINE_TAB"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "add"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "size", returnType = "I"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IPUT, MatchAfterImmediately()),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "indexOf", location = MatchAfterImmediately()),
    ),
)

/**
 * MainTabView's resume (D5 on 26.12.01): after the user left with Back, it animates the pager back
 * to the Messages tab index when the current page differs.
 */
private object MainTabResumeFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/MainTabView;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Lcom/zing/v4/view/ViewPager;", name = "getCurrentItem"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_NE, MatchAfterImmediately()),
        methodCall(definingClass = "Landroid/view/View;", name = "animate"),
        methodCall(definingClass = "Landroid/view/ViewPropertyAnimator;", name = "alpha"),
        methodCall(definingClass = "Landroid/view/ViewPropertyAnimator;", name = "withLayer"),
    ),
)

/**
 * Tab red-dot notifier (jkf.d(int tab, View tabView, String source, boolean attention) on 26.12.01):
 * calls tabView.getClass() as a null check before it tests tab >= 0. A hidden MORE or DISCOVERY tab
 * keeps its "enabled" flag but gets index -1, so MainTabView.f7 passes a null view and the NPE skips
 * the rest of the unread-badge update.
 */
private object TabBadgeNotifyFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("I", "Landroid/view/View;", "Ljava/lang/String;", "Z"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Object;", name = "getClass"),
        methodCall(definingClass = "Ljava/lang/String;", name = "length"),
    ),
)

@Suppress("unused")
val customizeNavigationTabsPatch = patch(
    name = "Customize navigation tabs",
    description = "Hides and reorders the tabs of Zalo's main navigation bar. The first tab opens when Zalo starts.",
    default = true,
) {
    category("Appearance")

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
        registerApplied(PatchId.CUSTOMIZE_NAVIGATION_TABS)
        check(TabListBuilderFingerprint.matchAll(1..1).size == 1)
        check(MainTabResumeFingerprint.matchAll(1..1).size == 1)

        // 1. Tab list: once every enabled tab is added, let the extension hide and reorder the list in
        //    place. The size, the tab indexes and the per-position arrays are all read after it.
        //    The MORE gate branches to the size() call's label, so the call is replaced in place (the
        //    label stays on the extension call) and size() is re-added right after it.
        TabListBuilderFingerprint.let { fingerprint ->
            val method = fingerprint.method
            val sizeMatch = fingerprint.instructionMatches[3]
            val sizeIndex = sizeMatch.index
            val size = sizeMatch.getInstruction<FiveRegisterInstruction>()
            check(size.registerCount == 1) { "Unexpected ArrayList.size() call in the tab list builder" }
            val list = size.registerC
            check(list < 16)
            method.replaceInstruction(sizeIndex,
                "invoke-static {v$list}, $NAVIGATION_TABS->applyTabConfig(Ljava/util/List;)V")
            method.addInstruction(sizeIndex + 1, "invoke-virtual {v$list}, Ljava/util/ArrayList;->size()I")
            check(method.getInstruction(sizeIndex + 2).opcode == Opcode.MOVE_RESULT)
            registerHooks(PatchId.CUSTOMIZE_NAVIGATION_TABS, method)
        }

        // 2. Resume: go back to the first tab (position 0) instead of the Messages tab index. With
        //    Zalo's own order position 0 is Messages, so the stock behaviour is unchanged.
        //    3. Also let the extension sync the header state once when the first tab is not Messages.
        MainTabResumeFingerprint.let { fingerprint ->
            val method = fingerprint.method
            val matches = fingerprint.instructionMatches
            val getCurrentItemIndex = matches[0].index
            val pager = matches[0].getInstruction<FiveRegisterInstruction>().registerC
            val current = matches[1].getInstruction<OneRegisterInstruction>().registerA
            val compare = matches[2].getInstruction<TwoRegisterInstruction>()
            check(compare.registerA == current) { "Unexpected tab comparison in MainTabView resume" }
            val home = compare.registerB
            check(home < 16 && home != pager) { "Unexpected home tab register in MainTabView resume" }
            // The pager field read and its null check sit between the home index and getCurrentItem.
            val pagerReadIndex = getCurrentItemIndex - 2
            val pagerRead = method.getInstruction(pagerReadIndex)
            check(pagerRead.opcode == Opcode.IGET_OBJECT &&
                (pagerRead as TwoRegisterInstruction).registerA == pager) { "Unexpected pager read in MainTabView resume" }
            check(method.getInstruction(getCurrentItemIndex - 1).opcode == Opcode.IF_EQZ)
            check((method.getInstruction(pagerReadIndex) as BuilderInstruction).location.labels.isEmpty()) {
                "Pager read in MainTabView resume is a branch target"
            }
            method.addInstruction(pagerReadIndex, "const/4 v$home, 0x0")
            method.addInstruction(0, "invoke-static {p0}, $NAVIGATION_TABS->onMainTabResumed(Ljava/lang/Object;)V")
            registerHooks(PatchId.CUSTOMIZE_NAVIGATION_TABS, method)
        }

        // 4. Badge notifier: a hidden tab has no view, so skip it like Zalo skips a negative index.
        TabBadgeNotifyFingerprint.let { fingerprint ->
            check(fingerprint.matchAll(1..1).size == 1)
            val method = fingerprint.method
            method.addInstructionsWithLabels(0, """
                if-nez p1, :nezumi_tab_view
                return-void
            """.trimIndent(), ExternalLabel("nezumi_tab_view", method.getInstruction(0)))
            registerHooks(PatchId.CUSTOMIZE_NAVIGATION_TABS, method)
        }

        attachNezumiSettings("attachNavigationTabs")
    }
}
