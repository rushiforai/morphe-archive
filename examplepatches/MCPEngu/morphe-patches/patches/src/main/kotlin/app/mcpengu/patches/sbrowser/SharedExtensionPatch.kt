package app.mcpengu.patches.sbrowser

import app.morphe.patcher.patch.bytecodePatch

/**
 * Merges the shared extension DEX (`extensions/extension.mpe`) once per patching run.
 *
 * All Samsung Internet bytecode patches that call into `app.mcpengu.extension.*` depend on this
 * internal patch instead of declaring `extendWith("extensions/extension.mpe")` individually,
 * preventing repeated DEX reads and class-merge passes.
 */
internal val sharedExtensionPatch = bytecodePatch(
    description = "Merges shared MCPEngu extension classes once.",
) {
    extendWith("extensions/extension.mpe")
}
