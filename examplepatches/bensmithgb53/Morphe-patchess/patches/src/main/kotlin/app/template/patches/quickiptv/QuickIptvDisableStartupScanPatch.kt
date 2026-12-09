package app.template.patches.quickiptv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_QUICK_IPTV

private const val EXTENSION_CLASS = "Lapp/template/extension/QuickIptvSearchChecker;"

@Suppress("unused")
val quickIptvDisableStartupScanPatch = patch(
    name = "Disable Startup Scan & Clear Stale Health Cache",
    description = "Disables automatic full-playlist background scanning on startup/playlist load and clears persisted/cached health results on startup and before fresh Search/Favorites passes.",
    default = true
) {
    compatibleWith(COMPATIBILITY_QUICK_IPTV)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Disable full-playlist background scanner in Lx30;->f(...)V
        HealthManagerBackgroundScanFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $EXTENSION_CLASS->logBackgroundScanBlocked()V
                return-void
            """
        )

        // 2. Wipe persisted health store on startup in Lrj1;->d()Ljava/util/HashMap;
        PersistentHealthStoreLoadFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $EXTENSION_CLASS->clearPersistentStore(Ljava/lang/Object;)Ljava/util/HashMap;
                move-result-object v0
                return-object v0
            """
        )
    }
}
