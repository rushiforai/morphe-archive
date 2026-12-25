package io.github.forsigh.waze

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/** The runtime gate the injected blocks ask before forcing a value. */
private const val GATE = "Lio/github/forsigh/waze/extension/audioapps/settings/ConfigGate;"

/**
 * Builders for the smali blocks injected into Waze's typed config getters.
 *
 * Each block is prepended to a getter; `p0` is the receiver ConfigValue. If it equals one of the
 * listed `CONFIG_VALUE_*` fields the block returns our forced value, otherwise it falls through
 * to the original body.
 *
 * One block per getter, built from the whole [Overrides] registry - never several. Two blocks with
 * labels in the same method leave the earlier block's branches pointing at the wrong instruction
 * (the later insert shifts it without relocating), and the verifier rejects the class at runtime.
 * `prefix` still namespaces the labels so blocks for different getters cannot collide.
 */

/** smali block force-returning a value per Boolean key. Injected into the Boolean getter. */
internal fun forceBoolean(prefix: String, entries: Map<String, Boolean>): String {
    val keys = entries.keys.toList()
    return buildString {
        // One self-contained stanza per key: a short forward branch over its own return, no shared
        // handler table and no trailing goto. The patcher resolves a block's labels when it is
        // added; a long jump to a table at the far end of a big block is what a host rebuilt on
        // patcher 2.3.0 resolved into the middle of an instruction (VerifyError: pc not at an
        // instruction start). Keeping every target 4 instructions ahead removes that reach.
        keys.forEachIndexed { i, key ->
            append("sget-object v0, Lcom/waze/config/ConfigValues;->$key:Lcom/waze/config/b;\n")
            append("if-ne p0, v0, :${prefix}_b$i\n")
            // The panel decides at runtime; null means "this row is off, stock value". Anything else
            // is returned as the forced value, so a build with no switch set behaves exactly as before.
            append("const-string v0, \"$key\"\n")
            append("invoke-static {v0}, Lio/github/forsigh/waze/extension/audioapps/settings/ConfigGate;->boolOrNull(Ljava/lang/String;)Ljava/lang/Boolean;\n")
            append("move-result-object v0\n")
            append("if-eqz v0, :${prefix}_b$i\n")
            append("return-object v0\n")
            append(":${prefix}_b$i\n")
        }
    }
}

/**
 * smali block force-returning a Long per key. Injected into the Long getter. [delegates] (see
 * [Overrides.longDelegates]) are asked first, in the same short-forward-branch shape.
 */
internal fun forceLong(prefix: String, entries: Map<String, Long>, delegates: List<String> = emptyList()): String {
    val keys = entries.keys.toList()
    return buildString {
        delegates.forEachIndexed { i, delegate ->
            append("invoke-static {p0}, $delegate\n")
            append("move-result-object v0\n")
            append("if-eqz v0, :${prefix}_d$i\n")
            append("return-object v0\n")
            append(":${prefix}_d$i\n")
        }
        keys.forEachIndexed { i, key ->
            val value = entries.getValue(key)
            // const-wide/16 carries a signed 16-bit literal, /32 a signed 32-bit one; anything
            // beyond needs the full form. Emitting the wrong width is invalid smali and aborts
            // the whole patch with a classDef-null crash, so pick by value.
            append("sget-object v0, Lcom/waze/config/ConfigValues;->$key:Lcom/waze/config/c;\n")
            append("if-ne p0, v0, :${prefix}_l$i\n")
            append("const-string v0, \"$key\"\n")
            append("invoke-static {v0}, Lio/github/forsigh/waze/extension/audioapps/settings/ConfigGate;->longOrNull(Ljava/lang/String;)Ljava/lang/Long;\n")
            append("move-result-object v0\n")
            append("if-eqz v0, :${prefix}_l$i\n")
            append("return-object v0\n")
            append(":${prefix}_l$i\n")
        }
    }
}

/** smali block force-returning a String per key. Injected into the String getter. */
internal fun forceString(prefix: String, entries: Map<String, String>): String {
    val keys = entries.keys.toList()
    return buildString {
        keys.forEachIndexed { i, key ->
            append("sget-object v0, Lcom/waze/config/ConfigValues;->$key:Lcom/waze/config/d;\n")
            append("if-ne p0, v0, :${prefix}_s$i\n")
            append("const-string v0, \"$key\"\n")
            append("invoke-static {v0}, Lio/github/forsigh/waze/extension/audioapps/settings/ConfigGate;->stringOrNull(Ljava/lang/String;)Ljava/lang/String;\n")
            append("move-result-object v0\n")
            append("if-eqz v0, :${prefix}_s$i\n")
            append("return-object v0\n")
            append(":${prefix}_s$i\n")
        }
    }
}

/*
 * Recorders. Patches call these to state what they want forced; nothing is injected here. The
 * blocks above are built once, by configOverridesPatch, from the collected registry.
 *
 * `patchId` is only for readability at the call site / diagnostics - the registry is keyed by
 * CONFIG_VALUE name, so a key forced by two patches would be a bug worth seeing rather than merging.
 */

/** Record that [keys] must read as [value]. */
internal fun recordBoolean(patchId: String, value: Boolean, vararg keys: String) {
    // Mirrored into the native store as well: the typed Java getter only covers Java consumers, and
    // a key whose reader lives in the native layer applied cleanly and changed nothing (issue #24).
    keys.forEach {
        Overrides.booleans[it] = value
        Overrides.nativeBooleans[it] = value
        Overrides.owners.getOrPut(patchId) { mutableSetOf() } += it
    }
}

/** Record that each key must read as its paired Long value. */
internal fun recordLong(patchId: String, vararg entries: Pair<String, Long>) {
    entries.forEach { (key, value) ->
        Overrides.longs[key] = value
        Overrides.nativeLongs[key] = value
        Overrides.owners.getOrPut(patchId) { mutableSetOf() } += key
    }
}

/** Record that each key must read as its paired String value. */
internal fun recordString(patchId: String, vararg entries: Pair<String, String>) {
    entries.forEach { (key, value) ->
        Overrides.strings[key] = value
        Overrides.nativeStrings[key] = value
        Overrides.owners.getOrPut(patchId) { mutableSetOf() } += key
    }
}

/**
 * The ConfigManager members the native-config helpers need, resolved from the class instead of
 * hard-coded: 5.29 dropped `isReady()`/`getInstance()` and re-lettered the setters
 * (`setConfigValueBool` -> `q`, `setConfigValueLong` -> `s`, `setConfigValueString` -> `t`), so a
 * literal reference links fine at patch time and throws `NoSuchMethodError` on the device.
 *
 * Resolution is by shape, not by name, and each setter is the one method carrying that key type.
 * The singleton is the static field typed as ConfigManager, but only where the class itself assigns
 * it (5.28's `getInstance()` does). 5.29 still declares that field and never writes it - the
 * instance comes from the DI container through a static no-argument getter instead - so reading
 * the field there gives null forever and every native write silently skips. Works on 5.28 and 5.29.
 */
internal data class ConfigSymbols(
    /** Static field holding the singleton, when the class assigns one; null otherwise. */
    val instanceField: String?,
    /** Static no-argument method returning the singleton, used when there is no assigned field. */
    val instanceGetter: String?,
    val boolSetter: String,
    val longSetter: String,
    val stringSetter: String,
) {
    /** smali loading the ConfigManager instance into [register] (possibly null on 5.28). */
    fun loadInstance(register: String): String = if (instanceField != null) {
        "sget-object $register, Lcom/waze/ConfigManager;->$instanceField:Lcom/waze/ConfigManager;"
    } else {
        "invoke-static {}, Lcom/waze/ConfigManager;->$instanceGetter()Lcom/waze/ConfigManager;\n" +
            "move-result-object $register"
    }
}

internal fun BytecodePatchContext.configSymbols(): ConfigSymbols {
    val manager = mutableClassDefBy("Lcom/waze/ConfigManager;")
    val assigned = manager.methods.flatMap { method ->
        method.implementation?.instructions?.mapNotNull { instruction ->
            if (instruction.opcode != Opcode.SPUT_OBJECT) return@mapNotNull null
            val field = (instruction as ReferenceInstruction).reference as FieldReference
            field.name.takeIf { field.definingClass == manager.type && field.type == manager.type }
        }.orEmpty()
    }.toSet()
    val instanceField = manager.staticFields
        .firstOrNull { it.type == "Lcom/waze/ConfigManager;" && it.name in assigned }?.name
    val instanceGetter = if (instanceField != null) null else manager.methods.firstOrNull { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() &&
            method.returnType == "Lcom/waze/ConfigManager;"
    }?.name
    if (instanceField == null && instanceGetter == null) throw PatchException(
        "configSymbols: ConfigManager has neither an assigned singleton field nor a static getter - " +
            "the instance cannot be located, refusing to emit a helper that would not link"
    )
    // The setter is the public method Waze's own settings screen calls. 5.28 also carries private
    // synthetic lambdas with the same parameter list (lambda$setConfigValueLong$0(c, J)), and a
    // plain first-match picked one of those: the emitted `invoke-virtual` then failed verification
    // on 5.28 with "can't be used on private method", crashing the app on launch. Match on the
    // shape AND on being a real public method, so the same block links on both builds.
    fun setter(parameters: List<String>): String = manager.methods
        .firstOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.map { it.toString() } == parameters &&
                (method.accessFlags and (AccessFlags.PRIVATE.value or AccessFlags.SYNTHETIC.value)) == 0 &&
                !method.name.startsWith("lambda$")
        }?.name
        ?: throw PatchException("configSymbols: no public setter with parameters $parameters on ConfigManager")

    return ConfigSymbols(
        instanceField = instanceField,
        instanceGetter = instanceGetter,
        boolSetter = setter(listOf("Lcom/waze/config/b;", "Z")),
        longSetter = setter(listOf("Lcom/waze/config/c;", "J")),
        stringSetter = setter(listOf("Lcom/waze/config/d;", "Ljava/lang/String;")),
    )
}

/**
 * Body of the static helper that pushes [entries] into Waze's native config store, by calling the
 * same setter Waze's own settings screen uses. Written once per sync hook, never per key.
 *
 * The instance is checked first: on 5.28 the sync callbacks also fire before the singleton exists,
 * and the setter throws there. Each key is null-checked before use (a missing key ends the block);
 * that check was inverted until now (`if-nez`), so every helper returned before its first write.
 *
 * The value written is the one the runtime gate answers, not the one baked at patch time: the
 * patch's value, or the choice made since in the panel or in Waze's own settings row. Writing the
 * baked value put "Zoom automatique" back on at every sync after the user had turned it off.
 */
internal fun nativeSyncBlock(entries: Map<String, Boolean>, symbols: ConfigSymbols): String = buildString {
    appendLine(symbols.loadInstance("v0"))
    appendLine("if-eqz v0, :native_done")
    entries.keys.forEach { key ->
        appendLine("sget-object v1, Lcom/waze/config/ConfigValues;->$key:Lcom/waze/config/b;")
        appendLine("if-eqz v1, :native_done")
        appendLine("const-string v3, \"$key\"")
        appendLine("invoke-static {v3}, $GATE->nativeBool(Ljava/lang/String;)Ljava/lang/Boolean;")
        appendLine("move-result-object v3")
        appendLine("if-eqz v3, :native_skip_$key")
        appendLine("invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z")
        appendLine("move-result v2")
        appendLine("invoke-virtual {v0, v1, v2}, Lcom/waze/ConfigManager;->${symbols.boolSetter}(Lcom/waze/config/b;Z)V")
        appendLine(":native_skip_$key")
    }
    appendLine(":native_done")
    appendLine("return-void")
}

/**
 * The recorders key a row by a short internal id ("dst", "azm"); the settings panel lists patches by
 * their catalogue id ("alert-distances", "auto-zoom"). Without this translation the panel asked for
 * a row it could never find and silently drew a plain status line where the switch should be - so the
 * whole "config rows are switches" feature was invisible.
 */
internal val ROW_IDS = mapOf(
    "aare" to "accept-aare-as-car-host",
    "ads" to "remove-ads",
    "aas" to "smoother-android-auto-map",
    "azm" to "auto-zoom",
    "brv" to "brief-voice-guidance",
    "cam" to "cameras-hazards",
    "can" to "car-alerts-as-notifications",
    "clu" to "instrument-cluster-support",
    "cmz" to "car-map-zoom",
    "ctt" to "car-trip-screen-text",
    "dst" to "alert-distances",
    "emi" to "extra-map-info",
    "emt" to "extra-map-info-tolls",
    "enf" to "enable-police-enforcement-alerts",
    "fps" to "show-fps-counter",
    "ka" to "keep-waze-alive",
    "lan" to "lane-guidance",
    "lds" to "live-drive-sharing",
    "nus" to "no-usage-stats",
    "nga" to "no-google-assistant",
    "nai" to "no-ai-reporting",
    "sce" to "speed-cameras-everywhere",
    "slm" to "speed-limits",
    "spd" to "speedometer-limit-sign",
    "tm" to "traffic-meter",
    "ytm" to "youtube-music-as-a-waze-audio-partner",
    "New alert icons" to "new-alert-icons",
)

/**
 * Human names for the rows the panel can switch at runtime, keyed by the id the recorders use.
 * A row missing here still shows up in the panel, under its id.
 */
internal val ROW_TITLES = mapOf(
    "aare" to "Accept AARE as car host",
    "ads" to "Remove ads",
    "azm" to "Auto zoom",
    "cam" to "Cameras & hazards",
    "caa" to "Audio partner list",
    "can" to "Car alerts as notifications",
    "clu" to "Instrument cluster",
    "cmz" to "Car map zoom",
    "dst" to "Alert distances",
    "emi" to "Extra map info",
    "emt" to "Toll prices on route",
    "enf" to "Police & enforcement alerts",
    "fps" to "Show FPS counter",
    "ka" to "Keep Waze alive",
    "slm" to "Speed limits",
    "spd" to "Speedometer & limit sign",
    "tm" to "Traffic meter",
    "brv" to "Brief voice guidance",
    "lds" to "Live drive sharing",
    "lan" to "Lane guidance",
    "nus" to "No usage stats",
    "nga" to "No Google Assistant",
    "nai" to "No AI reporting",
    "sce" to "Speed cameras everywhere",
    "ctt" to "Car trip screen text",
    "aas" to "Smoother Android Auto map",
    "ytm" to "YouTube Music as audio partner",
)

/**
 * Rows that are built in by default but start OFF: the switch exists, the forced value does not
 * apply until the user turns it on, so a fresh install behaves like stock Waze (issue #51).
 * Everything not listed here keeps its historical "built in means on" default.
 */
internal val DEFAULT_OFF_ROWS = setOf(
    "extra-map-info",
    "extra-map-info-tolls",
    "keep-waze-alive",
    "show-fps-counter",
    "no-google-assistant",
    "no-ai-reporting",
    "speed-cameras-everywhere",
)

/**
 * Rows whose change only takes effect from the next Waze start.
 *
 * <p>Every config row is read through the injected getter, but Waze does not ask twice for everything:
 * the car-session keys are read while the head unit connects, keep-alive starts a service at launch,
 * and the partner list is built once. Those rows park a change and the panel offers a restart. The rest
 * are read at the moment they matter - an alert being drawn, an ad being requested - and must not nag
 * for a restart they do not need.
 */
internal val RESTART_ROWS = setOf(
    "accept-aare-as-car-host",
    "instrument-cluster-support",
    "car-map-zoom",
    "car-trip-screen-text",
    "smoother-android-auto-map",
    "keep-waze-alive",
    "youtube-music-as-a-waze-audio-partner",
    "live-drive-sharing",
    "no-google-assistant",
    "no-ai-reporting",
    "speed-cameras-everywhere",
)

/** Escapes a value for the JSON the panel reads. Keys are identifiers, so only titles need this. */
private fun jsonEscape(value: String): String =
    value.replace("\\", "\\\\").replace("\"", "\\\"")

/**
 * The row list the panel reads, as JSON: one entry per patch that forces config keys, with the value
 * each key forces. Emitted into `ConfigManager.uaRows()` so the gate and the panel both work from what
 * the build actually contains instead of a hard-coded copy that can drift.
 */
internal fun rowsJson(): String {
    fun valueOf(key: String): Pair<String, String>? =
        when {
            Overrides.booleans.containsKey(key) -> "bool" to Overrides.booleans.getValue(key).toString()
            Overrides.longs.containsKey(key) -> "long" to Overrides.longs.getValue(key).toString()
            Overrides.strings.containsKey(key) -> "string" to Overrides.strings.getValue(key)
            Overrides.nativeBooleans.containsKey(key) -> "bool" to Overrides.nativeBooleans.getValue(key).toString()
            Overrides.nativeLongs.containsKey(key) -> "long" to Overrides.nativeLongs.getValue(key).toString()
            else -> null
        }
    val rows = Overrides.owners.toSortedMap().mapNotNull { (id, keys) ->
        val entries = keys.sorted().mapNotNull { key ->
            valueOf(key)?.let { (type, value) ->
                """{"key":"$key","type":"$type","value":"${jsonEscape(value)}"}"""
            }
        }
        if (entries.isEmpty()) null
        else {
            val slug = ROW_IDS[id] ?: id
            val restart = if (slug in RESTART_ROWS) "true" else "false"
            val default = if (slug in DEFAULT_OFF_ROWS) "false" else "true"
            """{"id":"$slug","title":"${jsonEscape(ROW_TITLES[id] ?: id)}","restart":$restart,"default":$default,"keys":[${entries.joinToString(",")}]}"""
        }
    }
    return "[" + rows.joinToString(",") + "]"
}

/** Registers a Boolean key that has to reach the native config store, not just the Java getter. */
internal fun recordNativeBoolean(prefix: String, value: Boolean, vararg keys: String) {
    keys.forEach {
        Overrides.nativeBooleans[it] = value
        Overrides.owners.getOrPut(prefix) { mutableSetOf() } += it
    }
    patchLog("${prefix}Native: native config writes = ${keys.joinToString()}")
}

/**
 * smali block writing Long keys into the native config store.
 *
 * Values are absolute. Scaling Waze's own value instead would need a remembered baseline: the
 * sync callbacks fire more than once per session, so a multiplier applied to the current value
 * compounds (250% of 250% on the second sync). That needs a static baseline per key and a device
 * test, so the patch takes absolute numbers and leaves the time caps as explicit options.
 *
 * Registers: v0 = ConfigManager, v1 = key, v2/v3 = value.
 */
internal fun nativeLongSyncBlock(entries: Map<String, Long>, symbols: ConfigSymbols): String = buildString {
    appendLine(symbols.loadInstance("v0"))
    appendLine("if-eqz v0, :nlong_done")
    entries.keys.forEach { key ->
        appendLine("sget-object v1, Lcom/waze/config/ConfigValues;->$key:Lcom/waze/config/c;")
        appendLine("if-eqz v1, :nlong_done")
        appendLine("const-string v4, \"$key\"")
        appendLine("invoke-static {v4}, $GATE->nativeLong(Ljava/lang/String;)Ljava/lang/Long;")
        appendLine("move-result-object v4")
        appendLine("if-eqz v4, :nlong_skip_$key")
        appendLine("invoke-virtual {v4}, Ljava/lang/Long;->longValue()J")
        appendLine("move-result-wide v2")
        appendLine("invoke-virtual {v0, v1, v2, v3}, Lcom/waze/ConfigManager;->${symbols.longSetter}(Lcom/waze/config/c;J)V")
        appendLine(":nlong_skip_$key")
    }
    appendLine(":nlong_done")
    appendLine("return-void")
}

/** Registers Long keys that have to reach the native config store with an absolute value. */
internal fun recordNativeLong(prefix: String, vararg entries: Pair<String, Long>) {
    entries.forEach { (key, value) ->
        Overrides.nativeLongs[key] = value
        Overrides.owners.getOrPut(prefix) { mutableSetOf() } += key
    }
    patchLog("${prefix}NativeLong: absolute native writes = ${entries.joinToString { it.first }}")
}

/** smali block writing String keys into the native config store. v0 = ConfigManager, v1 = key, v2 = value. */
internal fun nativeStringSyncBlock(entries: Map<String, String>, symbols: ConfigSymbols): String = buildString {
    appendLine(symbols.loadInstance("v0"))
    appendLine("if-eqz v0, :nstr_done")
    entries.keys.forEach { key ->
        appendLine("sget-object v1, Lcom/waze/config/ConfigValues;->$key:Lcom/waze/config/d;")
        appendLine("if-eqz v1, :nstr_done")
        appendLine("const-string v3, \"$key\"")
        appendLine("invoke-static {v3}, $GATE->nativeString(Ljava/lang/String;)Ljava/lang/String;")
        appendLine("move-result-object v2")
        appendLine("if-eqz v2, :nstr_skip_$key")
        appendLine("invoke-virtual {v0, v1, v2}, Lcom/waze/ConfigManager;->${symbols.stringSetter}(Lcom/waze/config/d;Ljava/lang/String;)V")
        appendLine(":nstr_skip_$key")
    }
    appendLine(":nstr_done")
    appendLine("return-void")
}

/**
 * Block prepended to one of ConfigManager's setters: when the key written is one the build forces,
 * the write is reported to the gate so the user's choice in Waze's own settings is kept instead of
 * being overwritten by the forced value. [type] is "Bool", "Long" or "String"; [keys] are the forced
 * keys of that setter's type. Only v0 is used, free at method entry. Short forward branches only.
 */
internal fun userWriteBlock(prefix: String, type: String, keys: Collection<String>): String = buildString {
    val (field, args, sig) = when (type) {
        "Bool" -> Triple("b", "{v0, p2}", "Z")
        "Long" -> Triple("c", "{v0, p2, p3}", "J")
        else -> Triple("d", "{v0, p2}", "Ljava/lang/String;")
    }
    keys.forEachIndexed { i, key ->
        appendLine("sget-object v0, Lcom/waze/config/ConfigValues;->$key:Lcom/waze/config/$field;")
        appendLine("if-ne p1, v0, :${prefix}_w$i")
        appendLine("const-string v0, \"$key\"")
        appendLine("invoke-static $args, $GATE->userSet$type(Ljava/lang/String;$sig)V")
        appendLine(":${prefix}_w$i")
    }
}
