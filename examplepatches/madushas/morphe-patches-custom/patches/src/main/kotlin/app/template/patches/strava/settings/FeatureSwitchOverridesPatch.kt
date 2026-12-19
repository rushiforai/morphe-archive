package app.template.patches.strava.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.strava.shared.COMPATIBILITY_STRAVA
import app.template.patches.strava.shared.StravaTargets
import app.template.patches.strava.shared.mutableStravaMethod
import app.template.patches.strava.shared.resolveStravaMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

/**
 * The read wrapper that makes a Morphe-owned feature-switch override stick.
 *
 * Strava keeps every server-driven switch in its own preferences under
 * `StravaFeature.<name>`, and its updater copies the server's booleans straight
 * back over those keys (on activity create, on login and on demand from the
 * switch panel). Writing into that namespace therefore cannot survive a sync.
 *
 * A second namespace in the same file does: `defpackage.cdh.d(Ladh;)Z` — the
 * single read path every switch gate goes through — is RENAME'd and wrapped to
 * consult `MorpheFeature.<name>` first. The app's own value, including whatever
 * its server sync last wrote, is used only when we have not overridden it.
 *
 * This patch is the mechanism alone. It is what the feature-switch panel writes
 * through, and what the internal-tools patch needs for its master switch to
 * survive; both depend on it.
 */
@Suppress("unused")
val featureSwitchOverridesPatch = bytecodePatch(
    name = "Feature switch overrides",
    description = "Lets Morphe settings override Strava's own feature switches. Without " +
        "this, anything written into Strava's preferences is overwritten by its server " +
        "sync, so the switch panel and the internal-tools unlock cannot stick.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STRAVA)

    execute {
        wrapFeatureSwitchRead()
    }
}

/** Raw-string templates cannot hold `$`, so the names live in constants. */
private const val RENAMED_READ = "d\$morphe"
private const val PREFS_FIELD = "Lcdh;->b:Landroid/content/SharedPreferences;"
private const val SWITCH_TYPE = "Ladh;"
private const val MANAGER_TYPE = "Lcdh;"
private const val MORPHE_PREFIX = "MorpheFeature."

private fun BytecodePatchContext.wrapFeatureSwitchRead() {
    val target = resolveStravaMethod(
        "FeatureSwitchManager.d(Ladh;)Z",
        StravaTargets.featureSwitchRead,
    )
    val classDef = mutableClassDefBy(target.classDef)
    val original = mutableStravaMethod(target)

    if (classDef.methods.none { it.name == RENAMED_READ }) {
        original.name = RENAMED_READ
        // Frame: p0 manager, p1 switch, v0..v6 scratch → 9 registers. The
        // original carries .locals 2 and no room for the lookup, so the frame
        // is built fresh rather than grown.
        val wrapper = ImmutableMethod(
            original.definingClass,
            "d",
            original.parameters,
            original.returnType,
            original.accessFlags,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(9, emptyList(), emptyList(), emptyList()),
        ).toMutable()

        val wrapperText = """
            iget-object v2, p0, $PREFS_FIELD

            invoke-interface {p1}, $SWITCH_TYPE->a()Ljava/lang/String;
            move-result-object v4
            const-string v3, "$MORPHE_PREFIX"
            invoke-virtual {v3, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v4

            invoke-interface {v2, v4}, Landroid/content/SharedPreferences;->contains(Ljava/lang/String;)Z
            move-result v2
            if-eqz v2, :morphe_stock_switch

            invoke-interface {p1}, $SWITCH_TYPE->a()Ljava/lang/String;
            move-result-object v2
            const-string v3, "$MORPHE_PREFIX"
            invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v2

            invoke-interface {p1}, $SWITCH_TYPE->b()Z
            move-result v4
            iget-object v3, p0, $PREFS_FIELD
            invoke-interface {v3, v2, v4}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
            move-result v0
            return v0

            :morphe_stock_switch
            # The receiver AND the switch travel to the renamed original: ART
            # rejects a short register list with "expected 1 argument
            # registers, method signature has 2 or more".
            invoke-virtual/range { p0 .. p1 }, $MANAGER_TYPE->$RENAMED_READ($SWITCH_TYPE)Z
            move-result v0
            return v0
        """.trimIndent()

        wrapper.addInstructions(0, wrapperText)
        classDef.methods.add(wrapper)
        println("Feature switch overrides: FeatureSwitchManager.d wrapped ($RENAMED_READ)")
    }
}