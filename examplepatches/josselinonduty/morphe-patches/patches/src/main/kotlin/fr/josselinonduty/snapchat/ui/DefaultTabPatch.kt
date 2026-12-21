package fr.josselinonduty.snapchat.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.Opcode
import fr.josselinonduty.shared.prependIf
import fr.josselinonduty.snapchat.core.featureFlagPatch
import fr.josselinonduty.snapchat.snapBytecodePatch

private const val START_TAB = "Lfr/josselinonduty/snapchat/StartTab;"

// Anchor: the toString() of the result that names the tab to open at launch.
object LaunchTabResultFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("NewUserLaunchTabResult(homeTab="),
)

// Anchor: the name of the scheduler of the class that brings back the last open tab.
object TabRestorerFingerprint : Fingerprint(
    strings = listOf("ColdStartTabRestorer"),
)

val defaultTabPatch = snapBytecodePatch(
    name = "Default tab",
    description = "Chooses the tab Snapchat opens on, from the patch settings screen.",
) {
    dependsOn(featureFlagPatch("start_tab"))

    execute {
        val constructor = LaunchTabResultFingerprint.classDef.methods.single { it.name == "<init>" }
        val end = constructor.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        constructor.addInstructions(end, "invoke-static/range { p0 .. p0 }, $START_TAB->apply(Ljava/lang/Object;)V")

        // It would win over the launch tab. Older versions have none.
        TabRestorerFingerprint.classDefOrNull?.methods
            ?.single { it.parameterTypes.isEmpty() && it.returnType.startsWith("L") }
            ?.prependIf(
                "$START_TAB->overrides()Z",
                """
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
    }
}
