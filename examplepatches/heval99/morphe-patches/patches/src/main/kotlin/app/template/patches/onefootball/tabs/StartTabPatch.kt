package app.template.patches.onefootball.tabs

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.COMPATIBILITY_ONEFOOTBALL
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PATCH = "Start tab"
private const val NAVIGATION = "Lcom/onefootball/android/navigation/Navigation;"
private const val PREFERENCES = "Lcom/onefootball/repository/Preferences;"

/** A start tab: its BottomNavigationTabType constant and the Navigation method that opens it (all its flags are passed as false). */
private class StartTab(val method: String, val flags: String)

private val START_TABS = mapOf(
    "MATCHES" to StartTab("openMatches", "Z"),
    "TV" to StartTab("openDiscovery", "Z"),
)

private val startTabOption = stringOption(
    key = "startTab",
    default = "MATCHES",
    values = mapOf("Matches" to "MATCHES", "TV" to "TV"),
    title = "Start tab",
    description = "The tab the app opens on. Keep TV visible in Hide main tabs, or the app can open on Home instead.",
    required = true,
) { it in START_TABS }

// 2026-12-24, 15.155.0: only a normal start after onboarding reaches goHome(); links and notifications open their
// page elsewhere. With the native bar it starts Home, and the chosen page is started on top of it, so Back goes to
// Home as after a tap on the tab. The tab is also saved as the active one, as the bar itself does: a page without a
// tab of its own highlights that one. With the Flutter bar (remote flag) all tabs are one screen, so that is opened
// on the chosen tab instead of Home. The one flag of both methods opens the page as a top-level one; false starts it on
// top of Home. (Until 15.155 openDiscovery had a second flag for the new TV screen; 15.156.1 always opens that one.)
@Suppress("unused")
val startTabPatch = bytecodePatch(
    name = PATCH,
    description = "Opens the app on the tab you choose.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ONEFOOTBALL)
    startTabOption()

    execute {
        val chosen = startTabOption.value
        val tab = START_TABS[chosen] ?: throw PatchException("$PATCH: unknown tab \"$chosen\"")
        if (classDefBy(NAVIGATION).methods.none { it.name == tab.method && it.returnType == "V" && it.parameterTypes.joinToString("") == tab.flags }) {
            throw PatchException("$PATCH: Navigation has no ${tab.method}(${tab.flags})")
        }

        GoHomeFingerprint.method.apply {
            val insns = implementation!!.instructions.toList()
            fun called(index: Int) = (insns.getOrNull(index) as? ReferenceInstruction)?.reference as? MethodReference
            val enabled = insns.indices.first { called(it)?.name == "isEnabled" }
            val branch = (enabled until insns.size).firstOrNull { insns[it].opcode == Opcode.IF_EQZ } ?: -1
            val returns = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
            val native = (insns.getOrNull(branch) as? BuilderOffsetInstruction)?.target?.location?.index
            fun registerOf(index: Int) = (insns[index] as? OneRegisterInstruction)?.registerA
            // [is the Flutter bar on? no: jump] Flutter start, return [native] Home start, return
            if (branch < 0 || registerOf(branch) != registerOf(enabled + 1) || returns.size != 2 || native != returns[0] + 1 ||
                returns.any { called(it - 1)?.name != "startActivity" } || implementation!!.registerCount < 3
            ) {
                throw PatchException("$PATCH: goHome() starts the home page differently")
            }
            returns.forEach { requireNoBranchTargetAt(it, PATCH) }
            requireNoBranchTargetAt(branch + 1, PATCH)

            // v0 and v1 are free: goHome() has three registers besides `this` and both places come right before a return.
            val open = """
                invoke-virtual { p0 }, $SPLASH_ACTIVITY->getNavigation()$NAVIGATION
                move-result-object v0
                const/4 v1, 0x0
                invoke-interface { v0${", v1".repeat(tab.flags.length)} }, $NAVIGATION->${tab.method}(${tab.flags})V
            """
            addInstructionsChecked(
                returns[1],
                """
                    invoke-virtual { p0 }, $SPLASH_ACTIVITY->getPreferences()$PREFERENCES
                    move-result-object v0
                    const-string v1, "$chosen"
                    invoke-interface { v0, v1 }, $PREFERENCES->setActiveTab(Ljava/lang/String;)V
                    $open
                """,
            )
            addInstructionsChecked(branch + 1, "$open\nreturn-void")
        }
    }
}
