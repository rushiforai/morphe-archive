package app.template.patches.sofascore.sports

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_START_SPORT
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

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
        icon = sportIcon(slug),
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
// process is alive the cache holds the user's last sport.
//
// The app keeps the selected sport twice (2026-12-26): in that cache and in its database (sport_order.isSelected), which the
// sport row and the page type follow. The main screen's ViewModel writes the database at start only when no sport is
// selected there, so the row marked the last used sport and a tap on it did nothing. StartSport.selected answers "none" once
// after a start sport was given, and the stock code then stores it. The ViewModel's setter (tap, link, notification) stores
// its sport itself, so it takes that answer back.
@Suppress("unused")
val startSportPatch = bytecodePatch(
    name = "Start sport",
    description = "Adds a setting to start the app on the sport you choose.",
    default = true,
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

        val setter = SelectSportFingerprint.method
        // Right after the setter stored a sport it knows: not at its top, where Hide sports puts its own hook.
        val chosen = 1 + (setter.instructions.indices.singleOrNull { i ->
            val field = (setter.instructions[i] as? ReferenceInstruction)?.reference as? FieldReference
            setter.instructions[i].opcode == Opcode.SPUT_OBJECT && field != null && "${field.definingClass}->${field.name}:${field.type}" == cache
        } ?: throw PatchException("${setter.definingClass}->${setter.name} does not store $cache once"))
        setter.requireNoBranchTargetAt(chosen, "start sport hook of the selected sport setter")
        val (store, storeCheck) = selectedSportCheck(setter.definingClass)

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

        // The check is a branch target (the coroutine continues there), so it is replaced: its labels move to the call.
        val check = store.getInstruction(storeCheck) as BuilderInstruction21t
        val register = check.registerA
        val stored = ExternalLabel("heval_stored", check.target.location.instruction ?: throw PatchException("the selected sport check jumps to the end"))
        store.replaceInstruction(storeCheck, "invoke-static/range { v$register .. v$register }, $SOFASCORE_START_SPORT->selected(Ljava/lang/Object;)Ljava/lang/Object;")
        store.addInstructionsWithLabelsChecked(storeCheck + 1, "move-result-object v$register\nif-nez v$register, :heval_stored", stored)
        setter.addInstructionsChecked(chosen, "invoke-static {}, $SOFASCORE_START_SPORT->chosenByApp()V")

        features.forEach { (_, feature) -> sofascoreControls.register(feature) }
    }
}

/**
 * The `if-nez` in the coroutine the ViewModel [model] starts when it is made: `if (repository.selected() == null)
 * repository.select(sport)`. R8 merges such coroutines into one class, so it is found by its shape: a one-argument call on
 * a field of the model, the check, then on the same field a call with a String and the coroutine.
 */
private fun BytecodePatchContext.selectedSportCheck(model: String): Pair<MutableMethod, Int> {
    val started = mutableClassDefBy(model).methods.filter { it.name == "<init>" }.flatMap { it.instructions }
        .filter { it.opcode == Opcode.NEW_INSTANCE }.map { ((it as ReferenceInstruction).reference as TypeReference).type }.distinct()
    val sites = started.mapNotNull { classDefByOrNull(it) }.filter { cls -> cls.methods.any { it.name == "invokeSuspend" } }.flatMap { cls ->
        val method = mutableClassDefBy(cls).methods.single { it.name == "invokeSuspend" }
        val code = method.instructions
        fun call(i: Int) = ((code.getOrNull(i) as? ReferenceInstruction)?.reference as? MethodReference)
        fun repository(i: Int) = ((code.getOrNull(i) as? ReferenceInstruction)?.reference as? FieldReference)
            ?.takeIf { code[i].opcode == Opcode.IGET_OBJECT && it.definingClass == model }
        code.indices.filter { i ->
            if (code[i].opcode != Opcode.IF_NEZ) return@filter false
            val field = repository(i + 1) ?: return@filter false
            val read = (maxOf(0, i - 4) until i).firstNotNullOfOrNull { j -> call(j)?.takeIf { it.definingClass == field.type } }
            val write = (i + 2..i + 6).firstNotNullOfOrNull { j -> call(j)?.takeIf { it.definingClass == field.type } }
            val held = (code[i] as OneRegisterInstruction).registerA
            val result = (i - 1 downTo maxOf(0, i - 4)).firstOrNull { code[it].opcode == Opcode.MOVE_RESULT_OBJECT }
            read != null && read.parameterTypes.size == 1 && read.returnType == "Ljava/lang/Object;" &&
                write != null && write.parameterTypes.size == 2 && write.parameterTypes.first().toString() == "Ljava/lang/String;" &&
                result != null && (code[result] as OneRegisterInstruction).registerA == held
        }.map { method to it }
    }
    return sites.singleOrNull()
        ?: throw PatchException("$model starts ${sites.size} coroutines that store the selected sport when there is none, expected 1")
}
