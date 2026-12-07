package app.morphe.patches.mfp.layout.today

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patches.mfp.misc.settings.settingsPatch
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import app.morphe.util.setExtensionIsPatchIncluded

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/mfp/patches/TodayLayoutPatch;"

/**
 * toString() of the Today screen content state, which holds the list of sections.
 */
internal object TodayContentStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(
        string("Content(sections="),
        string(", pendingScrollToSectionId=")
    )
)

@Suppress("unused")
val customizeTodayPatch = bytecodePatch(
    name = "Customize Today tab",
    description = "Adds options to show, hide and reorder the sections of the Today tab."
) {
    compatibleWith(COMPATIBILITY_MFP)

    dependsOn(settingsPatch)

    execute {
        val stateClass = TodayContentStateToStringFingerprint.originalClassDef.type

        // Filter and reorder the sections when the state is created.
        mutableClassDefBy(stateClass).methods.first { method ->
            method.name == "<init>" &&
                method.parameterTypes.map { it.toString() } ==
                listOf("Ljava/util/List;", "Ljava/lang/String;")
        }.addInstructions(
            0,
            """
                invoke-static { p1 }, $EXTENSION_CLASS->customizeSections(Ljava/util/List;)Ljava/util/List;
                move-result-object p1
            """
        )

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
