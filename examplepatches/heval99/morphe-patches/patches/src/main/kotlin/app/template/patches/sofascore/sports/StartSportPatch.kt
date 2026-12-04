package app.template.patches.sofascore.sports

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_START_SPORT
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val SPORTS_ENUM = "Lcom/sofascore/model/Sports;"

/** The sports offered as the start sport (the extension's StartSport.SLUGS lists the same ones). */
internal val START_SPORT_TITLES = listOf(
    "football" to "Football", "basketball" to "Basketball", "tennis" to "Tennis", "ice-hockey" to "Ice hockey",
    "volleyball" to "Volleyball", "handball" to "Handball", "baseball" to "Baseball",
    "american-football" to "American football", "cricket" to "Cricket", "motorsport" to "Motorsport",
    "rugby" to "Rugby", "mma" to "MMA", "esports" to "Esports",
)

/**
 * One option per sport of the "Start sport" choice (stock is "Normal"). The id is
 * `sofascore.start_sport_<slug>` with `-` as `_`, as StartSport builds it. Restart required: the home
 * sport is read once when the main screen is created.
 */
internal val START_SPORT_FEATURES: List<Pair<String, HevalFeature>> = START_SPORT_TITLES.map { (slug, title) ->
    slug to HevalFeature(
        id = "sofascore.start_sport_" + slug.replace('-', '_'),
        name = title,
        description = "Starts the app on $title.",
        category = SofascoreControlsCategory.SPORTS,
        default = false,
        restartRequired = true,
        icon = "play",
        choice = "Start sport",
    )
}

// The home sport getter (HomeSportFingerprint, shared with Hide sports) reads the static String cache
// first and only then the "PREF_HOME_SPORT_V2" preference; the main screen's ViewModel asks it once
// when it is created and opens that sport. At the top of the getter the extension may answer with the
// chosen sport, which goes into that cache: the stock code then returns it, every other reader sees it,
// and the user's own sport changes (which write the same cache) work as before. A hidden choice gets no
// answer (Hide sports' own hooks on the getter's returns still apply to whatever comes back). The seed
// happens only while the cache is null, so a sport the app already chose (a notification or deep link,
// restored state, the user's own change) is never overwritten. It applies to a cold start; once the
// process is alive the cache holds the user's last sport. The sport chip row (sport_order.isSelected)
// is not runtime-checked.
@Suppress("unused")
val startSportPatch = bytecodePatch(
    name = "Start sport",
    description = "Adds a setting to start the app on the sport you choose.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        val known = mutableClassDefBy(SPORTS_ENUM).methods.single { it.name == "<clinit>" }.instructions
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.toSet()
        val missing = START_SPORT_FEATURES.map { it.first }.filter { it !in known }
        if (missing.isNotEmpty()) throw PatchException("$SPORTS_ENUM no longer lists the start sports $missing")
        val features = START_SPORT_FEATURES

        val homeSport = HomeSportFingerprint.method
        val caches = homeSport.instructions.filter { it.opcode == Opcode.SGET_OBJECT }
            .mapNotNull { ((it as ReferenceInstruction).reference as? FieldReference) }
            .filter { it.type == "Ljava/lang/String;" }
            .map { "${it.definingClass}->${it.name}:${it.type}" }.distinct()
        val cache = caches.singleOrNull()
            ?: throw PatchException("${homeSport.definingClass}->${homeSport.name} does not read one static String cache: $caches")
        if ((homeSport.implementation?.registerCount ?: 0) - homeSport.parameterTypes.size < 1) {
            throw PatchException("${homeSport.definingClass}->${homeSport.name} has no local register")
        }
        homeSport.requireNoBranchTargetAt(0, "start sport hook")

        // v0 is a local here and is overwritten by the stock first instruction (a const-string). The
        // cache is seeded only while it is still null: the main screen's ViewModel and the sport setter
        // (deep link, notification, restored state) fill it without this getter, and that sport wins.
        homeSport.addInstructionsWithLabelsChecked(
            0,
            """
                sget-object v0, $cache
                if-nez v0, :heval_stock
                invoke-static {}, $SOFASCORE_START_SPORT->take()Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :heval_stock
                sput-object v0, $cache
            """.trimIndent(),
            ExternalLabel("heval_stock", homeSport.getInstruction(0)),
        )

        features.forEach { (_, feature) -> sofascoreControls.register(feature) }
    }
}
