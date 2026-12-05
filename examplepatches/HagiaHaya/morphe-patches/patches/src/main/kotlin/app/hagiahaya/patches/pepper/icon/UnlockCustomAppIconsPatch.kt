package app.hagiahaya.patches.pepper.icon

import app.hagiahaya.patches.pepper.settings.addPatchedFeature
import app.hagiahaya.patches.pepper.settings.settingsPatch
import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_PEPPER_SITES
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/pepper/UnlockCustomAppIconsPatch;"

@Suppress("unused")
val unlockCustomAppIconsPatch = patch(
    name = "Unlock custom app icons",
    description = "Unlocks all app icons regardless of the contributor level, " +
        "and offers the seasonal icons, such as the Black Friday one, all year round.",
    default = true
) {
    compatibleWith(*COMPATIBILITY_PEPPER_SITES)

    dependsOn(settingsPatch)

    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "getMinTierLevel", "isEventThemingAppIcon")

        addPatchedFeature("unlockCustomAppIcons")

        // The class and the type of the minTierLevel field of CustomAppIcon, from the constructor
        // call the fingerprint matched.
        val constructorReference = CustomAppIconListFingerprint.instructionMatches.first().methodReference
        val customAppIconClass = constructorReference.definingClass.toString()
        val tierLevelClass = constructorReference.parameterTypes[3].toString()

        // Find where the method reads isEventThemingAppIcon and minTierLevel of each icon, in that
        // order, restricted to the method the fingerprint above already matched.
        val fieldReadsFingerprint = Fingerprint(
            filters = listOf(
                fieldAccess(definingClass = customAppIconClass, type = "Z", opcode = Opcode.IGET_BOOLEAN),
                fieldAccess(definingClass = customAppIconClass, type = tierLevelClass, opcode = Opcode.IGET_OBJECT),
            ),
        )
        val fieldReadsMatch = fieldReadsFingerprint.match(CustomAppIconListFingerprint.method)
        val isEventThemingAppIconMatch = fieldReadsMatch.instructionMatches[0]
        val minTierLevelMatch = fieldReadsMatch.instructionMatches[1]

        CustomAppIconListFingerprint.method.apply {
            // Add the later instruction first, so the earlier index stays valid.

            // Read the level an icon needs as DEFAULT, so all icons are listed and unlocked,
            // also when signed out.
            val minTierLevelRegister = minTierLevelMatch.getInstruction<OneRegisterInstruction>().registerA
            addInstructions(
                minTierLevelMatch.index + 1,
                """
                    invoke-static/range { v$minTierLevelRegister .. v$minTierLevelRegister }, $EXTENSION_CLASS->getMinTierLevel(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$minTierLevelRegister
                    check-cast v$minTierLevelRegister, $tierLevelClass
                """
            )

            // Read isEventThemingAppIcon as false, so the seasonal icons are listed like the others.
            val isEventThemingAppIconRegister =
                isEventThemingAppIconMatch.getInstruction<OneRegisterInstruction>().registerA
            addInstructions(
                isEventThemingAppIconMatch.index + 1,
                """
                    invoke-static/range { v$isEventThemingAppIconRegister .. v$isEventThemingAppIconRegister }, $EXTENSION_CLASS->isEventThemingAppIcon(Z)Z
                    move-result v$isEventThemingAppIconRegister
                """
            )
        }

        // Tell the start check that the icon in use is not a seasonal one, so the app keeps it
        // after its sales event instead of restoring the default icon and restarting.
        RestoreEventAppIconFingerprint.let {
            val shouldRestoreMatch = it.instructionMatches[2]
            val isEventIconRegister = shouldRestoreMatch.instruction.registersUsed[1]
            it.method.addInstructions(
                shouldRestoreMatch.index,
                """
                    invoke-static/range { v$isEventIconRegister .. v$isEventIconRegister }, $EXTENSION_CLASS->isEventThemingAppIcon(Z)Z
                    move-result v$isEventIconRegister
                """
            )
        }
    }
}
