package app.czyeru.patches.tiktok.interaction.favorites

import app.czyeru.patches.shared.compat.AppCompatibilities
import app.czyeru.patches.tiktok.misc.extension.sharedExtensionPatch
import app.czyeru.patches.tiktok.misc.settings.SettingsStatusLoadFingerprint
import app.czyeru.util.getReference
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FRAGMENT = "Lcom/ss/android/ugc/aweme/favorites/business/FavoritesFragmentV2;"
private const val TAB_DATA =
    "Lcom/ss/android/ugc/aweme/favorites/business/powerviewpager/FavoriteVideoTabRootFragmentData;"

@Suppress("unused")
val favoritesSearchPatch = bytecodePatch(
    name = "Favorites search",
    description = "Turns on TikTok's own search for your favorite videos, which TikTok only gives to some " +
        "accounts. On by default. Turn it off in Erudite settings > Collections.",
    default = true,
) {
    dependsOn(sharedExtensionPatch)

    compatibleWith(*AppCompatibilities.tiktok48())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/czyeru/extension/tiktok/settings/SettingsStatus;->enableFavoritesSearch()V",
        )

        // The video tab's data takes (args, searchEnabled, mergeEnabled). The check read last
        // before it is made is the one that answers searchEnabled.
        val code = classDefBy(FRAGMENT).methods.single { it.name == "onCreate" }
            .implementation!!.instructions.toList()
        val made = code.indexOfFirst {
            it.getReference<MethodReference>()?.let { call -> call.definingClass == TAB_DATA && call.name == "<init>" } == true
        }
        val gate = code.take(maxOf(made, 0)).lastOrNull {
            it.opcode == Opcode.INVOKE_STATIC && it.getReference<MethodReference>()?.let { call ->
                call.returnType == "Z" && call.parameterTypes.isEmpty()
            } == true
        }?.getReference<MethodReference>() ?: throw PatchException("Favorites search: the check was not found.")

        mutableClassDefBy(gate.definingClass).methods
            .single { it.name == gate.name && it.parameterTypes.isEmpty() && it.returnType == "Z" }
            .addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, Lapp/czyeru/extension/tiktok/favorites/FavoritesSearch;->forceOn()Z
                    move-result v0
                    if-eqz v0, :original
                    return v0
                    :original
                    nop
                """,
            )
    }
}
