package app.ch4s3r.patches.recipekeeper

import app.ch4s3r.patches.shared.Constants.COMPATIBILITY_RECIPEKEEPER
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private const val ASSEMBLY_STORE = "lib/arm64-v8a/libassembly-store.so"

// The head assembly holds the concrete licence state (get_IsProUpgradeLicenseActive) that every
// gate reads; Core holds the IsPro / MaxRecipes aggregates. Both are patched in the store, so both
// AOT images must be dropped — otherwise Mono runs the original native code, including gate checks
// that cross-assembly inlined the licence getter at AOT-compile time.
private val aotImagesToDelete = listOf(
    "lib/arm64-v8a/libaot-RecipeKeeper.dll.so",
    "lib/arm64-v8a/libaot-RecipeKeeper.Core.dll.so",
)

@Suppress("unused")
val recipeKeeperProUnlockPatch = patch(
    name = "Unlock Recipe Keeper Pro",
    description = "Unlocks all Pro features (unlimited recipes and cross-device sync) by forcing the " +
        "licensing checks to report a Pro licence. For testing on your own device.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RECIPEKEEPER)

    execute {
        val store = resourceFile(ASSEMBLY_STORE)
        if (!store.exists()) {
            throw PatchException("$ASSEMBLY_STORE not found; the arm64-v8a split is required to patch this app")
        }

        store.writeBytes(patchRecipeKeeperAssemblyStore(store.readBytes()))

        aotImagesToDelete.forEach(::deleteResource)
    }
}
