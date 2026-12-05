package app.hagiahaya.patches.pepper.share

import app.hagiahaya.patches.pepper.settings.addPatchedFeature
import app.hagiahaya.patches.pepper.settings.settingsPatch
import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_PEPPER_SITES
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addFreeRegisters

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/pepper/SanitizeSharingLinksPatch;"

@Suppress("unused")
val sanitizeSharingLinksPatch = patch(
    name = "Sanitize sharing links",
    description = "Shares the direct link to deals and discussions, " +
        "instead of a link that redirects through a tracking service.",
    default = true
) {
    compatibleWith(*COMPATIBILITY_PEPPER_SITES)

    dependsOn(settingsPatch)

    extendWith("extensions/extension.mpe")

    execute {
        addPatchedFeature("sanitizeSharingLinks")

        threadApiRepresentationClasses.forEach { threadApiRepresentationClass ->
            GetShareableLinkFingerprint(threadApiRepresentationClass).let {
                val shareableLinkField = it.instructionMatches.first().fieldReference

                // The getter only has the register holding "this", so add free registers to pass
                // the canonical address of the thread on the website, such as
                // https://www.pepper.pl/promocje/ocieplacz-na-twarz-1371572, and the redirecting
                // link to the extension, which returns the direct link to use instead.
                val firstFreeRegister = it.method.implementation!!.registerCount
                val secondFreeRegister = firstFreeRegister + 1
                val (clonedMethod, addedInstructions) = it.method.addFreeRegisters(2)

                clonedMethod.addInstructions(
                    addedInstructions,
                    """
                        invoke-virtual { p0 }, $threadApiRepresentationClass->getDealUri()Ljava/lang/String;
                        move-result-object v$firstFreeRegister
                        iget-object v$secondFreeRegister, p0, $shareableLinkField
                        invoke-static { v$firstFreeRegister, v$secondFreeRegister }, $EXTENSION_CLASS->getThreadShareUrl(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$firstFreeRegister
                        return-object v$firstFreeRegister
                    """
                )
            }
        }
    }
}
