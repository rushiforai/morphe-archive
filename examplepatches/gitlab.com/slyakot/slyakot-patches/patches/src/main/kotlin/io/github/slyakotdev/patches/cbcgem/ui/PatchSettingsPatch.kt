package io.github.slyakotdev.patches.cbcgem.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import io.github.slyakotdev.patches.cbcgem.shared.EXTENSION
import io.github.slyakotdev.patches.cbcgem.shared.RETURN_TRUE
import io.github.slyakotdev.patches.cbcgem.shared.appCodePatch
import io.github.slyakotdev.patches.cbcgem.shared.args
import io.github.slyakotdev.patches.cbcgem.shared.calls
import io.github.slyakotdev.patches.cbcgem.shared.fillStub
import io.github.slyakotdev.patches.cbcgem.shared.indexOf
import io.github.slyakotdev.patches.cbcgem.shared.indexOfCall
import io.github.slyakotdev.patches.cbcgem.shared.isPrivate
import io.github.slyakotdev.patches.cbcgem.shared.isTvApp
import io.github.slyakotdev.patches.cbcgem.shared.methodFrom
import io.github.slyakotdev.patches.cbcgem.shared.prepend
import io.github.slyakotdev.patches.cbcgem.shared.registerAt
import io.github.slyakotdev.patches.cbcgem.shared.strings

/**
 * Adds a "Patch settings" entry to the top of the app's settings, or on Android TV to the list of
 * pages under My Gem (Sign in). The patches with something to
 * choose depend on this one and switch their section on through a stub in `PatchSettings.java`.
 */
internal val patchSettingsPatch = patch(description = "Adds Patch settings to CBC Gem's settings.") {
    dependsOn(appCodePatch)
    extendWith("extensions/extension.mpe")

    execute {
        if (isTvApp) {
            addTvEntry()
            return@execute
        }

        methodFrom("OttSettingsFragment.kt", "the settings page") { name == "onCreateView" }.apply {
            val end = indexOf("the finished page") { opcode == Opcode.RETURN_OBJECT }
            addInstructions(
                end,
                "invoke-static {v${registerAt(end)}}, ${EXTENSION}PatchSettings;->attach(Landroid/view/View;)V",
            )
        }
    }
}

private const val ACCOUNT_PAGE = "AccountFragmentTv.kt"
private const val SELECT = "Landroidx/leanback/widget/VerticalGridView;->setSelectedPosition(I)V"

private fun addTvEntry() {
    // The names of the pages on the left, one list for signed in and one for signed out.
    methodFrom(ACCOUNT_PAGE, "the list of account pages") {
        isPrivate && args == listOf("Z") && calls.any { it.name == "getStringArray" }
    }.apply {
        val names = indexOfCall("the page names") { name == "getStringArray" } + 1
        val register = registerAt(names)
        addInstructions(
            names + 1,
            """
                invoke-static {v$register}, ${EXTENSION}PatchSettings;->tvPages([Ljava/lang/String;)[Ljava/lang/String;
                move-result-object v$register
            """,
        )

        // The entry is the first one, but the page still opens on the app's own first entry.
        val shown = indexOfCall("the list being shown") { name == "setAdapter" }
        val list = getInstruction<FiveRegisterInstruction>(shown).registerC
        addInstructions(
            shown + 1,
            """
                const/4 t0, 0x1
                invoke-virtual {v$list, t0}, $SELECT
            """,
        )
    }
    // Signing out goes back to the first entry.
    methodFrom(ACCOUNT_PAGE, "the entry after signing out") {
        name == "invokeSuspend" && calls.any { it.name == "setSelectedPosition" }
    }.apply {
        val select = indexOfCall("the selected entry") { name == "setSelectedPosition" }
        addInstructions(select, "const/4 v${getInstruction<FiveRegisterInstruction>(select).registerD}, 0x1")
    }
    // OK was pressed on one of them. The app itself only reacts to Sign out.
    methodFrom(ACCOUNT_PAGE, "the click on an account page") {
        isPrivate && args == listOf("Ljava/lang/String;") && "Sign Out" in strings
    }.prepend(
        """
            invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->requireContext()Landroid/content/Context;
            move-result-object t0
            invoke-static {t0, p1}, ${EXTENSION}PatchSettings;->onTvPageClicked(Landroid/content/Context;Ljava/lang/String;)V
        """,
    )
    fillStub("PatchSettings", "onTv", RETURN_TRUE)
}
