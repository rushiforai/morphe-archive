package app.template.patches.sofascore.misc.links

import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.addHevalGate
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_EXTERNAL_LINKS
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal val OPEN_LINKS_IN_BROWSER = HevalFeature(
    id = "sofascore.open_links_in_browser",
    name = "Open links in browser",
    description = "Opens links in your default browser instead of the in-app browser.",
    category = SofascoreControlsCategory.BEHAVIOUR,
    default = false,
    icon = "globe",
)

private const val USER_ACCOUNT = "Lcom/sofascore/local_persistance/UserAccount;"

// A Heval Controls feature, off by default. The app opens its links through one static
// (Context, String)V method. It first reads the user's "data sharing opt-out" and does nothing for an
// opted-out user (the stock rule, kept), then builds a Custom Tab (falling back to its own browser
// launcher: the default browser by package, else the system browser selector). The gate sits right
// after that early return, in front of the Custom Tab building (the opener's first new-instance and
// its constructor call are skipped over, because the opener's early-return branch lands on the
// new-instance), so the switch only changes where a link opens, never whether. While on,
// ExternalLinks.open starts the link in the default browser by the same rule as the stock launcher
// (never the system chooser or Sofascore itself); when it cannot, the stock code runs. The opener's
// 22 callers all go through it (26.11.16). The click-through of an ad SDK's web page (u46.d, called
// from an ad session coroutine) is not one of the app's own links and is left alone.
@Suppress("unused")
val openLinksInBrowserPatch = sofascoreControls.featurePatch(
    OPEN_LINKS_IN_BROWSER,
    name = "Open links in browser",
    description = "Opens links in your default browser instead of the in-app browser.",
    default = false,
) {
    classDefBy(SOFASCORE_EXTERNAL_LINKS)

    val opener = CustomTabOpenerFingerprint.method
    val insns = opener.implementation!!.instructions

    // The stock opt-out early return: getDataSharingOptOut() ... if-eqz (to the Custom Tab code) ; return-void.
    val optOut = insns.indexOfFirst { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)
            ?.let { it.definingClass == USER_ACCOUNT && it.name == "getDataSharingOptOut" } == true
    }
    if (optOut < 0) throw PatchException("Open links in browser: the opener no longer reads getDataSharingOptOut")
    val branch = (optOut + 1 until insns.size).firstOrNull { insns[it].opcode == Opcode.IF_EQZ }
        ?: throw PatchException("Open links in browser: no if-eqz after the opt-out read")
    val early = branch + 1
    // The opt-out if-eqz must jump to the instruction right after the return-void (the Custom Tab setup); any
    // other target means the shape changed and the gate could sit on a path an opted-out user reaches.
    val branchTarget = (insns[branch] as? BuilderOffsetInstruction)?.target?.location?.index
    if (branchTarget != early + 1) {
        throw PatchException("Open links in browser: the opt-out branch does not land right after its return-void ($branchTarget)")
    }
    if (insns.getOrNull(early)?.opcode != Opcode.RETURN_VOID) {
        throw PatchException("Open links in browser: the opt-out branch is not followed by return-void (${insns.getOrNull(early)?.opcode})")
    }
    // The branch lands on the first instruction after that return; it must build the Custom Tab (new-instance,
    // then the constructor call on the same class). The gate goes after both, which no branch targets.
    val created = insns.getOrNull(early + 1)
    val init = insns.getOrNull(early + 2)
    val createdType = ((created as? ReferenceInstruction)?.reference as? TypeReference)?.type
    val initRef = (init as? ReferenceInstruction)?.reference as? MethodReference
    if (created?.opcode != Opcode.NEW_INSTANCE || init?.opcode != Opcode.INVOKE_DIRECT || initRef?.name != "<init>" ||
        initRef.definingClass != createdType
    ) {
        throw PatchException("Open links in browser: the code after the opt-out return is not a new-instance and its constructor")
    }
    val at = early + 3

    // p0 (Context) and p1 (String) must still be intact at the gate.
    val registers = opener.implementation!!.registerCount
    val params = setOf(registers - 2, registers - 1)
    if (insns.subList(0, at).any { insn ->
            insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA?.let { a ->
                a in params || (insn.opcode.setsWideRegister() && a + 1 in params)
            } == true
        }
    ) throw PatchException("Open links in browser: p0 or p1 is overwritten before the gate")

    opener.requireNoBranchTargetAt(at, "Open links in browser")
    // p0 = Context, p1 = String (static method): consecutive, so /range works at any register count.
    opener.addHevalGate(OPEN_LINKS_IN_BROWSER.id, index = at) { register ->
        """
            invoke-static/range { p0 .. p1 }, $SOFASCORE_EXTERNAL_LINKS->open(Landroid/content/Context;Ljava/lang/String;)Z
            move-result $register
            if-eqz $register, :heval_stock
            return-void
        """
    }
}
