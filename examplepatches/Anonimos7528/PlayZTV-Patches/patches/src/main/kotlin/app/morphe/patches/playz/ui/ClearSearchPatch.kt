package app.morphe.patches.playz.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

private val playzTvCompatibility = Compatibility(
    name = "PlayZ TV",
    packageName = "com.playz.tv",
    targets = listOf(AppTarget(version = "2.6")),
)

private val searchViewFieldFingerprint = Fingerprint(
    definingClass = "Lcom/playz/tv/activities/MainActivity;",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "Lcom/playz/tv/activities/MainActivity;",
            name = "f0",
            type = "Landroidx/appcompat/widget/SearchView;",
        ),
    ),
)

private val mainActivityWFingerprint = Fingerprint(
    definingClass = "Lcom/playz/tv/activities/MainActivity;",
    name = "w",
    returnType = "V",
    parameters = emptyList(),
)

@Suppress("unused")
val clearSearchOnNavigationPatch = patch(
    name = "Clear search on navigation",
    description = "Closes search before navigating back and clears it when changing screens.",
    default = true,
) {
    compatibleWith(playzTvCompatibility)

    execute {
        searchViewFieldFingerprint.method

        val method = mainActivityWFingerprint.method
        method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/playz/tv/activities/MainActivity;->f0:Landroidx/appcompat/widget/SearchView;
                if-eqz v0, :skip_clear
                const-string v1, ""
                const/4 v2, 0x0
                invoke-virtual {v0, v1, v2}, Landroidx/appcompat/widget/SearchView;->setQuery(Ljava/lang/CharSequence;Z)V
                invoke-virtual {v0}, Landroid/view/ViewGroup;->clearFocus()V
                :skip_clear
                nop
            """.trimIndent(),
        )
    }
}
