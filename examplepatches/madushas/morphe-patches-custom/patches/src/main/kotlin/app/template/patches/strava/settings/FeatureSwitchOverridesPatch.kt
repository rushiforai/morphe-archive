package app.template.patches.strava.settings


import app.template.patches.shared.patchLog
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.strava.shared.COMPATIBILITY_STRAVA
import app.template.patches.strava.shared.StravaTargets
import app.template.patches.strava.shared.mutableStravaMethod
import app.template.patches.strava.shared.requireExactlyOne
import app.template.patches.strava.shared.resolveStravaMethod
import com.android.tools.smali.dexlib2.iface.ClassDef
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
 * A second namespace in the same file does: the single read path every switch
 * gate goes through (`StravaTargets.featureSwitchRead` — `Lcdh;.d(Ladh;)Z` on
 * 486.9/486.11/490.15, `Ljoh;.d(Lgoh;)Z` on 494.14) is RENAME'd and wrapped to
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
private const val MORPHE_PREFIX = "MorpheFeature."

/** The field type that identifies the manager's own preferences file. */
private const val SHARED_PREFERENCES_TYPE = "Landroid/content/SharedPreferences;"

/**
 * The obfuscated types the wrapper body is pinned to.
 *
 * Strava renames the manager class, the switch model and (between releases)
 * the manager's own field letters, so none of them can be a hardcoded
 * constant: 486.9/486.11/490.15 use `Lcdh;`/`Ladh;`, 494.14 uses
 * `Ljoh;`/`Lgoh;` — with a different SharedPreferences field letter in each.
 */
internal data class FeatureSwitchWrapperTypes(
    val managerType: String,
    val switchType: String,
    val prefsFieldRef: String,
)

/**
 * Derive the wrapper's types from the resolved read method.
 *
 * The manager class and the switch model come from the resolved method itself;
 * the preferences field is the single SharedPreferences field on that class.
 * A release that only renames classes keeps working, and a release that
 * changes the *shape* (no prefs field, several prefs fields, no switch
 * parameter) fails closed with a re-audit message instead of assembling smali
 * that throws at runtime.
 */
internal fun resolveFeatureSwitchWrapperTypes(
    classDef: ClassDef,
    switchType: String?,
): FeatureSwitchWrapperTypes {
    val managerType = classDef.type
    val resolvedSwitchType = switchType
        ?: throw PatchException(
            "Strava feature switch read method on $managerType has no switch parameter — " +
                "re-audit.",
        )
    val prefsField = requireExactlyOne(
        "Strava feature switch preferences field ($managerType)",
        classDef.fields.filter { it.type == SHARED_PREFERENCES_TYPE },
    )

    return FeatureSwitchWrapperTypes(
        managerType = managerType,
        switchType = resolvedSwitchType,
        // Field.type already carries its trailing semicolon (L...;).
        prefsFieldRef = "${managerType}->${prefsField.name}:${prefsField.type}",
    )
}

/** Assemble the wrapper body for one release's resolved types. */
internal fun buildFeatureSwitchReadWrapperSmali(
    types: FeatureSwitchWrapperTypes,
    renamedRead: String = RENAMED_READ,
    morphePrefix: String = MORPHE_PREFIX,
): String = """
    iget-object v2, p0, ${types.prefsFieldRef}

    invoke-interface {p1}, ${types.switchType}->a()Ljava/lang/String;
    move-result-object v4
    const-string v3, "$morphePrefix"
    invoke-virtual {v3, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v4

    invoke-interface {v2, v4}, Landroid/content/SharedPreferences;->contains(Ljava/lang/String;)Z
    move-result v2
    if-eqz v2, :morphe_stock_switch

    invoke-interface {p1}, ${types.switchType}->a()Ljava/lang/String;
    move-result-object v2
    const-string v3, "$morphePrefix"
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v2

    invoke-interface {p1}, ${types.switchType}->b()Z
    move-result v4
    iget-object v3, p0, ${types.prefsFieldRef}
    invoke-interface {v3, v2, v4}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
    move-result v0
    return v0

    :morphe_stock_switch
    # The receiver AND the switch travel to the renamed original: ART
    # rejects a short register list with "expected 1 argument
    # registers, method signature has 2 or more".
    invoke-virtual/range { p0 .. p1 }, ${types.managerType}->$renamedRead(${types.switchType})Z
    move-result v0
    return v0
""".trimIndent()

private fun BytecodePatchContext.wrapFeatureSwitchRead() {
    val target = resolveStravaMethod(
        "Strava feature switch read wrapper",
        StravaTargets.featureSwitchRead,
    )
    val classDef = mutableClassDefBy(target.classDef)
    val original = mutableStravaMethod(target)

    if (classDef.methods.none { it.name == RENAMED_READ }) {
        val types = resolveFeatureSwitchWrapperTypes(
            classDef = target.classDef,
            switchType = target.method.parameterTypes.singleOrNull()?.toString(),
        )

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

        wrapper.addInstructions(0, buildFeatureSwitchReadWrapperSmali(types))
        classDef.methods.add(wrapper)
        patchLog(
            "Feature switch overrides: ${types.managerType}.d(${types.switchType})Z " +
                "wrapped ($RENAMED_READ)",
        )
    }
}