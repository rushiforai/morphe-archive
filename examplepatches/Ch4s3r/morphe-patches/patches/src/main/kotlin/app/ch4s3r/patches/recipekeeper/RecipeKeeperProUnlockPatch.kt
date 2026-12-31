package app.ch4s3r.patches.recipekeeper

import app.ch4s3r.patches.shared.Constants.COMPATIBILITY_RECIPEKEEPER
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private const val ASSEMBLY_STORE = "lib/arm64-v8a/libassembly-store.so"
private const val CORE_AOT_IMAGE = "lib/arm64-v8a/libaot-RecipeKeeper.Core.dll.so"

@Suppress("unused")
val recipeKeeperProUnlockPatch = patch(
    name = "Unlock Recipe Keeper Pro",
    description = "Unlocks all Pro features (unlimited recipes and cross-device sync) by forcing the " +
        "licensing checks in RecipeKeeper.Core to report a Pro licence. For testing on your own device.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RECIPEKEEPER)

    execute {
        val store = resourceFile(ASSEMBLY_STORE)
        if (!store.exists()) {
            throw PatchException("$ASSEMBLY_STORE not found; the arm64-v8a split is required to patch this app")
        }

        store.writeBytes(patchRecipeKeeperAssemblyStore(store.readBytes()))

        // The AOT image would otherwise run the original, unpatched native code for the gate
        // methods; removing it makes Mono JIT-compile the patched IL instead.
        deleteResource(CORE_AOT_IMAGE)
    }
}
