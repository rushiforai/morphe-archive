package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission

/** The releases this tree has audited targets for beyond the generated 18.6.3 projection. */
internal const val GBOARD_18_8_TARGET = "18.8.0.1022711984-arm64-v8a"

/**
 * The next upload of the same build number. Its `classes2..4.dex` are byte-identical to
 * [GBOARD_18_8_TARGET], `classes.dex` keeps the same size, and the class list is the same 42,458
 * types, so every audited table resolves unchanged and only the advertised target differs.
 */
internal const val GBOARD_18_8_1_TARGET = "18.8.1.1022711984-arm64-v8a"

/**
 * The 18.8.3 upload. Its `classes2..4.dex` are byte-identical to 18.8.1, `classes.dex` keeps
 * the same size, and the class list is the same 42,458 types, so every audited table resolves
 * unchanged and only the advertised target differs.
 */
internal const val GBOARD_18_8_3_TARGET = "18.8.3.1022711984-arm64-v8a"

/**
 * The 18.8.3 release upload (version code 176125038). Nine classes present in the upload are absent
 * from the release (Lakzk;, Lalyi;, Lafvk;, Lafri;, Latta;, Lalzk;, Lbffa;, Lakzj;, Lalhf;), so
 * patches that bind to those classes (Advanced Voice Typing, Split Keyboard) are gated out of the
 * release target. All other patches resolve unchanged.
 */
internal const val GBOARD_18_8_3_RELEASE_TARGET = "18.8.3.1022711984-release-arm64-v8a"

/** Every 18.8-line build the audited target tables have been checked against. */
internal val GBOARD_18_8_TARGETS = listOf(GBOARD_18_8_TARGET, GBOARD_18_8_1_TARGET, GBOARD_18_8_3_TARGET, GBOARD_18_8_3_RELEASE_TARGET)

/**
 * The arm64-v8a manifest version code of each 18.8-line build.
 *
 * [dev.jason.gboardpatches.patches.shared.originalInput] checks the manifest build as well as the
 * name, so the code belongs to the target instead of being left out: a target without one is
 * unreachable for every patch that preflights the input.
 */
internal val GBOARD_18_8_VERSION_CODES = mapOf(
    GBOARD_18_8_TARGET to 176124766,
    GBOARD_18_8_1_TARGET to 176124934,
    GBOARD_18_8_3_TARGET to 176125046,
    GBOARD_18_8_3_RELEASE_TARGET to 176125038,
)

/**
 * Compatibility for a feature that binds to classes the 18.8.3 release does not ship.
 *
 * Advanced Voice Typing and Split Keyboard resolve on 18.8.1 only, whose class list holds the
 * nine types (Lakzk;, Lalyi;, Latta;, Lalzk;, Lbffa;, Lakzj;, Lalhf;, and the two above) the
 * release dropped, so these two features stay off the release target. 18.8.0 shares 18.8.1's
 * class list and audited members but is no longer offered.
 */
internal fun gboardCompatibility18_8(): Compatibility = Compatibility(
    name = "Gboard",
    packageName = GboardTargetAdmission.packageName,
    apkFileType = GboardTargetAdmission.apkFileType,
    appIconColor = 0x1A73E8,
    signatures = GboardTargetAdmission.signatures,
    targets = listOf(
        AppTarget(
            version = GBOARD_18_8_1_TARGET,
            isExperimental = false,
        ),
        AppTarget(
            version = GBOARD_18_8_3_RELEASE_TARGET,
            isExperimental = false,
        ),
    ),
)

/**
 * Compatibility for features that resolve on both the 18.8.3 upload and the 18.8.3 release.
 *
 * The release (version code 176125038) lacks nine classes present in the upload
 * (Lakzk;, Lalyi;, Lafvk;, Lafri;, Latta;, Lalzk;, Lbffa;, Lakzj;, Lalhf;), so patches that bind
 * to those classes (Advanced Voice Typing, Split Keyboard) must stay on [gboardCompatibility18_8]
 * instead. All other features resolve unchanged on the release and may use this target set.
 */
internal fun gboardCompatibility18_8Release(): Compatibility = Compatibility(
    name = "Gboard",
    packageName = GboardTargetAdmission.packageName,
    apkFileType = GboardTargetAdmission.apkFileType,
    appIconColor = 0x1A73E8,
    signatures = GboardTargetAdmission.signatures,
    targets = listOf(
        AppTarget(
            version = GBOARD_18_8_1_TARGET,
            isExperimental = false,
        ),
        AppTarget(
            version = GBOARD_18_8_3_RELEASE_TARGET,
            isExperimental = false,
        ),
    ),
)

/**
 * Compatibility for patches audited only against the 18.8.3 release upload: the grouped flag packs,
 * whose one hook is the flag-store getter audited in tools/bindings/audits (18.8.3 shape
 * `Lomn;->g()`). Their tables were only checked against the release.
 */
internal fun gboardCompatibility18_8_3(): Compatibility = Compatibility(
    name = "Gboard",
    packageName = GboardTargetAdmission.packageName,
    apkFileType = GboardTargetAdmission.apkFileType,
    appIconColor = 0x1A73E8,
    signatures = GboardTargetAdmission.signatures,
    targets = listOf(
        AppTarget(
            version = GBOARD_18_8_3_RELEASE_TARGET,
            isExperimental = false,
        ),
    ),
)

/**
 * Compatibility for a dependency that its dependants advertise on 18.8.3 as well: the shared
 * flag-family hook, the SoftKey composer, and the Hide Long-Press Accents marker.
 *
 * Each one resolves the 18.8.1 shape and the 18.8.3 release one, so the dependency claims the
 * builds its dependants claim.
 */
internal fun gboardCompatibility18_8And18_8_3(): Compatibility = Compatibility(
    name = "Gboard",
    packageName = GboardTargetAdmission.packageName,
    apkFileType = GboardTargetAdmission.apkFileType,
    appIconColor = 0x1A73E8,
    signatures = GboardTargetAdmission.signatures,
    targets = listOf(
        AppTarget(
            version = GBOARD_18_8_1_TARGET,
            isExperimental = false,
        ),
        AppTarget(
            version = GBOARD_18_8_3_RELEASE_TARGET,
            isExperimental = false,
        ),
    ),
)

/**
 * Compatibility for a patch the 18.8.3 apply check (tools/check-18-8-3-targets.sh) shows failing on
 * the 18.8.3 release upload, either on its own targets or through a dependency that does not
 * resolve there. The patch keeps its audited 18.8.1 target and stops claiming 18.8.3 until it is
 * re-audited: offering a feature on a build where its chain cannot apply is what the gate exists
 * to stop.
 */
internal fun gboardCompatibility18_8_1(): Compatibility = Compatibility(
    name = "Gboard",
    packageName = GboardTargetAdmission.packageName,
    apkFileType = GboardTargetAdmission.apkFileType,
    appIconColor = 0x1A73E8,
    signatures = GboardTargetAdmission.signatures,
    targets = listOf(
        AppTarget(
            version = GBOARD_18_8_1_TARGET,
            isExperimental = false,
        ),
        AppTarget(
            version = GBOARD_18_8_3_RELEASE_TARGET,
            isExperimental = false,
        ),
    ),
)

/**
 * Compatibility for features whose target members exist on the 18.8.3 release upload only.
 *
 * The release `classes.dex` differs from the beta: the Shift+Backspace input entry
 * `Lpki;->dQ(Lojj;)V` is present on 176125038 and absent on the 18.8.1 and 18.8.3 beta uploads,
 * so a patch that binds to it must not be offered for them.
 */
internal fun gboardCompatibility18_8_3Release(): Compatibility = Compatibility(
    name = "Gboard",
    packageName = GboardTargetAdmission.packageName,
    apkFileType = GboardTargetAdmission.apkFileType,
    appIconColor = 0x1A73E8,
    signatures = GboardTargetAdmission.signatures,
    targets = listOf(
        AppTarget(
            version = GBOARD_18_8_3_RELEASE_TARGET,
            isExperimental = false,
        ),
    ),
)

/**
 * Picks the target set for the APK in front of us.
 *
 * The generated projection only ever describes the release it was built for, so it is used only
 * when the build actually declares its probe member; anything else falls through to the table the
 * feature carries for 18.8.0 instead of resolving names that are not there. Choosing by what the
 * APK declares rather than by a version string keeps the decision honest for builds the projection
 * cannot describe, such as the 18.5.4 and 18.8.0 targets below the generated version.
 *
 * Both arguments are evaluated lazily on the projection side (`projection` is a function reference)
 * because a build that does not select the feature must still be able to load the patch class.
 */
internal fun <T> selectReleaseTargets(
    context: BytecodePatchContext,
    projection: () -> T,
    probe: (T) -> GboardMethodTarget,
    audited: T,
): T {
    val projected = projection()
    return if (probe(projected).resolveOrNull(context) != null) projected else audited
}

internal fun <T> selectReleaseFieldTargets(
    context: BytecodePatchContext,
    projection: () -> T,
    probe: (T) -> GboardFieldTarget,
    audited: T,
): T {
    val projected = projection()
    return if (probe(projected).resolveOrNull(context) != null) projected else audited
}
