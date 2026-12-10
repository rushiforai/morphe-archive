package io.github.forsigh.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

/** The runtime half, shipped as an extension dex (see `extensions/waze/alert-distances`). */
private const val ALERT_DISTANCES = ALERT_DISTANCES_EXT
/** Waze 5.29's banner (takeover) arbiter: its alert pick is found by its log string. */
private const val TAKEOVER_ARBITER = "Lcom/waze/ap/b/j;"
/** Waze 5.29's banner presenters for alerts and for enforcement zones: `f()` closes the banner. */
private val BANNER_PRESENTERS = listOf("Lcom/waze/ap/c/a/d;", "Lcom/waze/ap/c/a/e;")
/** Waze 5.29's banner spec (`Spec(iconResId=, title=, description=, ...)`). */
private const val BANNER_SPEC = "Lcom/waze/ap/c/z;"

/**
 * Alert distances, set from inside Waze on 5.29: Settings > Mod settings > Alert distances opens a sheet
 * with a level (a table for the whole family of distances) and a distance per alert type. Waze's
 * alert engines read their settings at start, so the sheet offers a restart once something changed.
 * Where Waze announces enforcement zones instead of cameras (France and similar), the zone row sets the
 * segment approach distance and widens how far ahead segments are detected. The Manager options below are the starting point; whatever the user then picks in Waze holds
 * until a rebuild with different options. All keys are Long (com/waze/config/c), values in meters.
 * Standard writes nothing: Waze keeps its own numbers, which come from its server.
 *
 * The numbers are written twice on purpose: answered by the Java config getter, and written into
 * Waze's native config store on every config sync and every change. The alert engine takes its policy
 * from the native store, so the getter alone applied cleanly and changed nothing on device - issue #24.
 * Waze's time-based trigger window is switched off while any distance is ours: with it on, an alert
 * only appears as far ahead as the car drives in 22 s (30 s for police), so a wide distance is never
 * reached. bearinmindcat/morphe-patches reached the same conclusion in its issue #157. Before a key is
 * first written, Waze's own value is saved, and written back when the user returns it to Waze.
 *
 * On 5.28 the row does what it did before 5.29 got the sheet: the level and the options are written
 * at patch time, through the shared config emitter ([applyFixedDistances]).
 *
 * PROVENANCE: the finer key set and the Custom table ported from bearinmindcat/morphe-patches
 * (GPLv3, release v2.5.5) - see `CREDITS.md`.
 */
@Suppress("unused")
val policeAlertDistancePatch = bytecodePatch(
    name = "Alert distances",
    description = "How early alerts sound, plus a speed-bump switch and per-alert distances. On 5.29 " +
        "they can be changed inside Waze (Settings > Forsigh Patches > Alert distances); the nearest " +
        "alert gets the banner, except a priority type (police by default), so early alerts do not " +
        "block each other, and the banner names the other alert; new reports arrive sooner (checked " +
        "every 30 s instead of 2 min). The options here are the starting values. On 5.28 the " +
        "options are applied as they are; Standard changes nothing.",
    default = true,
) {
    // The sheet and the banner hooks are anchored on 5.29's obfuscated classes; 5.28 gets the fixed values.
    compatibleWith(COMPATIBILITY_WAZE)
    category("Map & Alerts")

    // The emitter patch writes the Java getter block (our delegate goes in it) and the bump key.
    dependsOn(configOverridesPatch)
    // That patch ships the extension and declares the sheet's activity in the manifest. It no longer
    // adds a settings entry of its own: the bundle has one, and the panel opens the sheet from there.
    dependsOn(modSettingsPatch)
    // The panel draws an Alert distances row only when this build carries the sheet.
    dependsOn(featureFlagPatch("alert_distances"))

    val level by stringOption(
        "level", "Moderate",
        mapOf(
            "Standard (1x)" to "Standard",
            "Moderate (about 1.5x)" to "Moderate",
            "Heavier (about 2.5x)" to "Heavier",
        ),
        title = "Alert distance level",
        description = "Starting level, changeable inside Waze on 5.29. Moderate warns about 1.5x earlier, Heavier about 2.5x. Standard keeps Waze's own numbers.",
    )

    val bumps by booleanOption(
        "bumps", false,
        title = "Speed bump (ramp) warnings",
        description = "Waze nags about speed bumps ahead. Off silences them; stock is on.",
    )

    val police by intOption(key = "police", default = 0, title = "Police", description = "0 = keep the preset, Standard 600 m.")
    val hazard by intOption(key = "hazard", default = 0, title = "Hazards", description = "0 = keep the preset, Standard 600 m.")
    val accident by intOption(key = "accident", default = 0, title = "Crashes", description = "0 = keep the preset, Standard 600 m.")
    val traffic by intOption(key = "traffic", default = 0, title = "Traffic jams", description = "0 = keep the preset, Standard 600 m.")
    val streets by intOption(key = "streets", default = 0, title = "Speed cams - streets", description = "0 = keep the preset, Standard 500 m.")
    val highways by intOption(key = "highways", default = 0, title = "Speed cams - highways", description = "0 = keep the preset, Standard 1000 m.")
    val freeways by intOption(key = "freeways", default = 0, title = "Speed cams - freeways", description = "0 = keep the preset, Standard 2000 m.")
    val blocked by intOption(key = "blocked", default = 0, title = "Blocked lanes", description = "0 = keep the preset, Standard 400 m.")
    val between by intOption(key = "between", default = 0, title = "Gap between alerts", description = "0 = keep the preset, Standard 300 m.")
    val cameras by intOption(key = "cameras", default = 0, title = "Speed cameras - all types", description = "0 = keep the preset. In most countries Waze uses this one distance for every camera type; set it if camera alerts do not move.")
    val zones by intOption(key = "zones", default = 0, title = "Enforcement zones", description = "5.29 only. 0 = keep the preset. Where Waze announces a zone instead of a camera (France and similar countries), how far ahead the zone is announced. Waze's own is about 600 m.")

    execute {
        markPresent("alert-distances")
        val chosen = level ?: "Standard"
        if (chosen !in setOf("Standard", "Moderate", "Heavier")) throw PatchException(
            "policeAlertDistancePatch: unknown level '$chosen' - pick Standard, Moderate or Heavier",
        )
        // Same order as AlertDistances.KEYS. 0 keeps the level's value.
        val wanted = listOf(police, hazard, accident, traffic, streets, highways, freeways, blocked, between, cameras, zones)
            .map { (it ?: 0).coerceAtLeast(0) }
        if (!hasPartnerModel529()) {
            applyFixedDistances(chosen, wanted, bumps ?: false)
            return@execute
        }
        val defaults = "$chosen;${wanted.joinToString(",")}"

        val extension = mutableClassDefBy(ALERT_DISTANCES)
        val symbols = configSymbols()
        val keyIndex = configKeyIndex()
        val keyClass = keyIndex.substringBefore("->")

        extension.replaceStub(
            "patchDefaults", 1,
            """
                const-string v0, "$defaults"
                return-object v0
            """,
        )
        extension.replaceStub(
            "setLong", 1,
            """
                ${symbols.loadInstance("v0")}
                if-eqz v0, :done
                check-cast p0, Lcom/waze/config/c;
                invoke-virtual {v0, p0, p1, p2}, Lcom/waze/ConfigManager;->${symbols.longSetter}(Lcom/waze/config/c;J)V
                :done
                return-void
            """,
        )
        extension.replaceStub(
            "getLong", 3,
            """
                ${symbols.loadInstance("v0")}
                if-eqz v0, :none
                check-cast p0, $keyClass
                invoke-virtual {p0}, $keyIndex
                move-result v1
                invoke-virtual {v0, v1}, Lcom/waze/ConfigManager;->getConfigValueLongNTV(I)J
                move-result-wide v1
                return-wide v1
                :none
                const-wide/16 v1, -0x1
                return-wide v1
            """,
        )
        extension.replaceStub(
            "setBool", 1,
            """
                ${symbols.loadInstance("v0")}
                if-eqz v0, :done
                check-cast p0, Lcom/waze/config/b;
                invoke-virtual {v0, p0, p1}, Lcom/waze/ConfigManager;->${symbols.boolSetter}(Lcom/waze/config/b;Z)V
                :done
                return-void
            """,
        )
        extension.replaceStub(
            "getBool", 2,
            """
                ${symbols.loadInstance("v0")}
                if-eqz v0, :none
                check-cast p0, $keyClass
                invoke-virtual {p0}, $keyIndex
                move-result v1
                invoke-virtual {v0, v1}, Lcom/waze/ConfigManager;->getConfigValueBoolNTV(I)Z
                move-result v1
                return v1
                :none
                const/4 v1, -0x1
                return v1
            """,
        )

        // The Java getter asks us first; the native store gets our values on every sync.
        Overrides.longDelegates += "$ALERT_DISTANCES->javaValue(Ljava/lang/Object;)Ljava/lang/Long;"
        hookConfigSync("invoke-static {}, $ALERT_DISTANCES->onConfigSynced()V", "alertDistances")

        hookNearestAlertFirst()

        recordBoolean("dst", bumps ?: false, "CONFIG_VALUE_MAP_SHOW_SPEED_BUMPS_PERMANENT_HAZARD")
        println(
            "policeAlertDistancePatch: starting values = $defaults, editable in Settings > Mod " +
                "settings; speed bumps = ${if (bumps == true) "on" else "off"}",
        )
    }
}

/**
 * 5.28: the level's table and the per-alert options, written at patch time into the Java config getter
 * and, on every config sync, into Waze's native store, which the alert engine reads. [wanted] is in
 * the order of `AlertDistances.KEYS`; the zone distance (last) exists on 5.29 only.
 */
private fun applyFixedDistances(chosen: String, wanted: List<Int>, bumps: Boolean) {
    val keys = listOf(
        "CONFIG_VALUE_ALERTS_POLICE_ALERT_DISTANCE_METERS",
        "CONFIG_VALUE_ALERTS_HAZARD_ALERT_DISTANCE_METERS",
        "CONFIG_VALUE_ALERTS_ACCIDENT_ALERT_DISTANCE_METERS",
        "CONFIG_VALUE_ALERTS_HEAVY_TRAFFIC_ALERT_DISTANCE_METERS",
        "CONFIG_VALUE_ALERTS_ENFORCEMENT_ALERTS_DISTANCE_STREETS",
        "CONFIG_VALUE_ALERTS_ENFORCEMENT_ALERTS_DISTANCE_HIGHWAY",
        "CONFIG_VALUE_ALERTS_ENFORCEMENT_ALERTS_DISTANCE_FREEWAY",
        "CONFIG_VALUE_ALERTS_BLOCKED_LANE_ALERT_DISTANCE",
        "CONFIG_VALUE_ALERTS_DISTANCE_BETWEEN_ALERTS",
    )
    val tables = mapOf(
        "Standard" to listOf(600L, 600L, 600L, 600L, 500L, 1000L, 2000L, 400L, 300L),
        // Every value is at or above Standard: a level may never shrink a warning distance.
        "Moderate" to listOf(900L, 900L, 1200L, 1200L, 750L, 1500L, 3000L, 700L, 300L),
        "Heavier" to listOf(1200L, 1200L, 2000L, 3000L, 1000L, 2000L, 4000L, 1000L, 300L),
    )
    val values = tables.getValue(chosen)
    // Standard means "leave Waze alone": only the distances set by hand are written, because Waze
    // ships no numeric defaults in the APK (they arrive from the server).
    val effective: List<Pair<String, Long>> = if (chosen == "Standard") {
        keys.indices.filter { wanted[it] > 0 }.map { keys[it] to wanted[it].toLong() }
    } else {
        keys.indices.map { keys[it] to (wanted[it].takeIf { m -> m > 0 }?.toLong() ?: values[it]) }
    }
    if (effective.isNotEmpty()) {
        recordLong("dst", *effective.toTypedArray())
        recordNativeLong("dst", *effective.toTypedArray())
    }
    // Waze's time-based trigger window: on, an alert is only announced as far ahead as the car drives in
    // 22 s (30 s for police), so a wider distance never shows. Off for the enlarged levels.
    if (chosen != "Standard") {
        recordNativeBoolean("dst", false, "CONFIG_VALUE_ALERTS_MAX_TRIGGER_TIME_ENABLED")
    }
    val cameras = wanted[9]
    if (cameras > 0) {
        recordLong("dst", "CONFIG_VALUE_ALERTS_ALERTER_ALERT_DISTANCE" to cameras.toLong())
        recordNativeLong("dst", "CONFIG_VALUE_ALERTS_ALERTER_ALERT_DISTANCE" to cameras.toLong())
    }
    recordBoolean("dst", bumps, "CONFIG_VALUE_MAP_SHOW_SPEED_BUMPS_PERMANENT_HAZARD")
    println("policeAlertDistancePatch: 5.28, fixed alert distances = $chosen, speed bumps = ${if (bumps) "on" else "off"}")
}

/**
 * Waze 5.29 picks the alert banner by alert type priority, and once a banner is up only a stronger
 * type replaces it; distance never counts. With long alert distances a far alert therefore hides a
 * nearer one. Both decisions of the banner arbiter go through [ALERT_DISTANCES], which hands the
 * banner to the nearest alert that may show: the first pick (found by "Highest alert priority: ")
 * and the replacement check (found by " with a preemptive insight=").
 */
private fun BytecodePatchContext.hookNearestAlertFirst() {
    hookArbiter("Highest alert priority: ", "nearestPick", "{p0, p1}", "Ljava/lang/Object;Ljava/util/List;")
    hookArbiter(
        " with a preemptive insight=", "nearestReplacement", "{p0, p1, p2, p3}",
        "Ljava/lang/Object;Ljava/util/List;Ljava/util/List;Ljava/lang/Object;",
    )
    // A banner that loses its place is closed through its presenter, which ends the alert for good
    // (alerts and enforcement zones each have one). The close goes through the extension, which
    // keeps an alert it displaced alive so it can take the banner again when it is the nearest.
    for (presenter in BANNER_PRESENTERS) {
        val close = mutableClassDefBy(presenter).methods.singleOrNull { m ->
            m.name == "f" && m.parameterTypes.isEmpty() && m.returnType == "V" &&
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.INVOKE_INTERFACE && ((it as ReferenceInstruction).reference as MethodReference).name == "l"
                } == true
        } ?: throw PatchException("policeAlertDistancePatch: no banner close in $presenter")
        close.addInstructions(
            0,
            """
                invoke-static {p0}, $ALERT_DISTANCES->closeBanner(Ljava/lang/Object;)V
                return-void
            """.trimIndent(),
        )
    }
    // The banner's description line names the alert that comes after it (built by the presenters'
    // spec builders: alerts in `v`, enforcement zones in `k`).
    for ((presenter, builder) in listOf(BANNER_PRESENTERS[0] to "v", BANNER_PRESENTERS[1] to "k")) {
        val method = mutableClassDefBy(presenter).methods.singleOrNull { m ->
            m.name == builder && m.returnType == BANNER_SPEC
        } ?: throw PatchException("policeAlertDistancePatch: no banner spec builder in $presenter")
        val instructions = method.implementation!!.instructions.toList()
        val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
        if (returns.size != 1) throw PatchException("policeAlertDistancePatch: $presenter.$builder() has ${returns.size} returns")
        val spec = (instructions[returns.single()] as OneRegisterInstruction).registerA
        method.addInstructions(
            returns.single(),
            """
                invoke-static/range {v$spec .. v$spec}, $ALERT_DISTANCES->withNext(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$spec
                check-cast v$spec, $BANNER_SPEC
            """.trimIndent(),
        )
        // range form: p0 sits above v15 in `d.v` (23 registers)
        method.addInstructions(0, "invoke-static/range {p0 .. p0}, $ALERT_DISTANCES->specOwner(Ljava/lang/Object;)V")
    }
    println("policeAlertDistancePatch: nearest alert takes the banner")
}

/**
 * Hooks the arbiter method that logs [marker]. The method reuses its parameter registers, so the
 * inputs go to `<hook>Inputs` on entry and `<hook>` only rewrites the returned register (return
 * first: the entry insert shifts the indices).
 */
private fun BytecodePatchContext.hookArbiter(marker: String, hook: String, params: String, signature: String) {
    val method = mutableClassDefBy(TAKEOVER_ARBITER).methods.singleOrNull { m ->
        m.implementation?.instructions?.any { (it as? ReferenceInstruction)?.reference?.toString() == marker } == true
    } ?: throw PatchException("policeAlertDistancePatch: no banner arbiter method logging \"$marker\"")
    val instructions = method.implementation!!.instructions.toList()
    val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
    if (returns.size != 1) throw PatchException("policeAlertDistancePatch: ${method.name}() has ${returns.size} returns")
    val pick = (instructions[returns.single()] as OneRegisterInstruction).registerA
    method.addInstructions(
        returns.single(),
        """
            invoke-static {v$pick}, $ALERT_DISTANCES->$hook(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$pick
            check-cast v$pick, ${method.returnType}
        """.trimIndent(),
    )
    method.addInstructions(0, "invoke-static $params, $ALERT_DISTANCES->${hook}Inputs(${signature})V")
}

/**
 * The config key's index getter (`com.waze.config.f.e()` on 5.29), taken from Waze's own native
 * write: the call just before `setConfigValueLongNTV` that turns the key into its int index.
 */
private fun BytecodePatchContext.configKeyIndex(): String {
    val manager = mutableClassDefBy("Lcom/waze/ConfigManager;")
    for (name in listOf("getConfigValueLongNTV", "getConfigValueBoolNTV")) {
        if (manager.methods.none { it.name == name }) throw PatchException(
            "policeAlertDistancePatch: ConfigManager.$name is gone - the native store cannot be read",
        )
    }
    manager.methods.forEach { method ->
        val instructions = method.implementation?.instructions?.toList() ?: return@forEach
        val write = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setConfigValueLongNTV"
        }
        if (write < 0) return@forEach
        for (i in write - 1 downTo 0) {
            val reference = (instructions[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (instructions[i].opcode == Opcode.INVOKE_VIRTUAL && reference.returnType == "I" &&
                reference.parameterTypes.isEmpty() && reference.definingClass.startsWith("Lcom/waze/config/")
            ) {
                // The call may name the Long key class; the stubs cast Boolean keys too, so use the
                // class that declares the getter, which both key types extend.
                var declaring = mutableClassDefBy(reference.definingClass)
                while (declaring.methods.none { it.name == reference.name && it.parameterTypes.isEmpty() && it.returnType == "I" }) {
                    declaring = mutableClassDefBy(declaring.superclass ?: break)
                }
                if (listOf("Lcom/waze/config/b;", "Lcom/waze/config/c;").any { mutableClassDefBy(it).superclass != declaring.type }) throw PatchException("policeAlertDistancePatch: ${declaring.type} is not the base of both key types")
                return "${declaring.type}->${reference.name}()I"
            }
        }
    }
    throw PatchException("policeAlertDistancePatch: no config key index getter found next to setConfigValueLongNTV")
}
