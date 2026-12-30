package app.template.patches.castbox.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.template.patches.shared.Constants.COMPATIBILITY_CASTBOX
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PATCH = "Hide Community tab"
internal const val CASTBOX_MAIN = "Lfm/castbox/audio/radio/podcast/ui/main/MainActivity;"

// Makes the bottom bar's button for a page: icon and title by position, one return per tab.
internal object TabViewFingerprint : Fingerprint(
    definingClass = CASTBOX_MAIN,
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/ViewGroup;", "I", "Landroidx/viewpager/widget/PagerAdapter;"),
)

// 2026-12-23, 11.27.0: only the button goes. The page stays, since the app counts its pages by fixed positions.
@Suppress("unused")
val hideCommunityTabPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the Community tab from the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CASTBOX)

    execute {
        val title = resourceId(ResourceType.STRING, "feed").toInt()
        TabViewFingerprint.method.apply {
            val code = implementation!!.instructions.toList()
            val named = code.indices.singleOrNull { (code[it] as? NarrowLiteralInstruction)?.narrowLiteral == title }
                ?: throw PatchException("$PATCH: the tab's title is not set exactly once in $definingClass->$name")
            val end = (named until code.size).first { code[it].opcode == Opcode.RETURN_OBJECT }
            val button = (code[end] as OneRegisterInstruction).registerA
            val scratch = (code[named] as OneRegisterInstruction).registerA // held the title; the return needs the button only
            if (button > 15 || scratch > 15 || scratch == button) throw PatchException("$PATCH: the button is in v$button, the title in v$scratch")
            requireNoBranchTargetAt(end, "$PATCH (button)")
            addInstructionsChecked(
                end,
                """
                    const/16 v$scratch, 0x8
                    invoke-virtual {v$button, v$scratch}, Landroid/view/View;->setVisibility(I)V
                """,
            )
        }
    }
}
