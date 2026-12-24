package patches.netmonster

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val COMPATIBILITY_NETMONSTER = Compatibility(
    name = "NetMonster",
    packageName = "cz.mroczis.netmonster",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0x00BCD4, // NetMonster cyan
    // emptySet() = accept any signing key, so Manager lists an installed NetMonster as patchable.
    signatures = emptySet(),
    targets = listOf(
        AppTarget(
            version = "4.0.4",
            minSdk = 27,
        ),
        AppTarget(
            version = "5.0.0",
            minSdk = 32,
        ),
        AppTarget(
            version = "5.0.1",
            minSdk = 32,
        ),
        // Proxma-derived layers validated by Bourbon against 5.4.0/b287 on 2026-11-29:
        // premium emit collector (unique single-boxing emit calling Adapty isActive +
        // isInGracePeriod), repo ctor with exactly one iget-boolean + setOnProfileUpdatedListener,
        // PairIP LicenseClient stub targets. The premium-card date composable fingerprint also matched
        // 5.4.0 (field-verified in-game 2026-11-29: "Active till <date>" card renders). The card
        // sub-patch stays runCatching-optional only for lines where the shape differs, e.g. 4.0.x.
        // 5.3.1 (b286) untested, kept experimental.
        AppTarget(
            version = "5.3.1",
            minSdk = 32,
            isExperimental = true,
        ),
        AppTarget(
            version = "5.4.0",
            minSdk = 32,
        ),
        // 5.5.0 validated by Bourbon against b289 on 2026-12-04: Adapty SDK rebuilt (suspend-form
        // collectors, tri-state premium flow written via value setter, permanent collector lambda in
        // the repo ctor). All shape predicates re-verified unique on the 5.5.0 disassembly — same
        // bytecode injections, plus the (1b) setter-force step for the new write path.
        AppTarget(
            version = "5.5.0",
            minSdk = 32,
        ),
    ),
)
