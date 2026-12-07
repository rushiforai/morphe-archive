package app.pitchmod.patches.spotify

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Level
import java.util.logging.Logger

private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.typeRef() = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type
private fun MethodReference.descriptor() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private val log = Logger.getLogger("pitchmod")

/** Names of obfuscated classes found by the patches, written into the extension (PitchModNames). */
internal val Names = linkedMapOf<String, String>()

private class Skip(message: String) : Exception(message)
private fun skip(message: String): Nothing = throw Skip(message)

/** Runs one optional feature; if this Spotify build does not have what it needs, it stays off. */
private inline fun failSafe(feature: String, block: () -> Unit) {
    try { block() } catch (e: Skip) { log.warning("$feature off: ${e.message}") }
    catch (e: Exception) { log.log(Level.WARNING, "$feature off", e) }
}

/** Registers an instruction reads and writes (wide pairs included). */
private class Regs(val reads: Set<Int>, val writes: Set<Int>)

private fun Instruction.regList(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> listOfNotNull(
        (this as? OneRegisterInstruction)?.registerA,
        (this as? TwoRegisterInstruction)?.registerB,
        (this as? ThreeRegisterInstruction)?.registerC,
    )
}

private fun Instruction.regs(): Regs {
    val list = regList()
    if (this is FiveRegisterInstruction || this is RegisterRangeInstruction) return Regs(list.toSet(), emptySet())
    val wide = opcode.name.let { "wide" in it || "long" in it || "double" in it }  // smali names
    fun pair(r: Int) = if (wide) listOf(r, r + 1) else listOf(r)
    if (!opcode.setsRegister()) return Regs(list.flatMap(::pair).toSet(), emptySet())
    val a = list[0]
    val writes = if (opcode.setsWideRegister()) setOf(a, a + 1) else setOf(a)
    val reads = list.drop(1).flatMap(::pair).toMutableSet()
    if (opcode == Opcode.CHECK_CAST) reads += a
    return Regs(reads, writes)
}

private fun Instruction.isBranch() = this is OffsetInstruction || opcode.name.startsWith("return") || opcode == Opcode.THROW

/** Whether [reg] is read in [from, to) before being written, skipping [ignore]d indices. */
private fun readBeforeWrite(
    insns: List<Instruction>, from: Int, to: Int, reg: Int, ignore: Set<Int>, stopAtBranch: Boolean = false,
): Boolean {
    for (i in from until minOf(to, insns.size)) {
        if (i in ignore) continue
        val r = insns[i].regs()
        if (reg in r.reads) return true
        if (reg in r.writes) return false
        if (stopAtBranch && insns[i].isBranch()) return true
    }
    return false
}

// region native: liborbit loads libpmshim.so, whose pmsym wraps dlsym (AAudio callback, speed hooks)

private const val LIB_DIR = "lib/arm64-v8a"

internal val nativeShimPatch = patch {
    execute {
        val orbit = resourceFile("$LIB_DIR/liborbit-jni-spotify.so")
        if (!orbit.exists()) throw PatchException("$LIB_DIR/liborbit-jni-spotify.so not found (arm64 APK needed)", null)
        val orbitBytes = orbit.readBytes()
        // Speed hook slots of this build; without them speed still works through the
        // resampler, only speeds saved with Spotify's own playlist sheet would play twice.
        val hooks = SpeedHooks.find(orbitBytes)
        Logger.getLogger("pitchmod").info(hooks.message)
        if (hooks.entries == null) Logger.getLogger("pitchmod").warning("Native speed hooks off: ${hooks.message}")
        orbit.writeBytes(ElfHook.hook(orbitBytes))

        // libpmshim.so: speed and vocals.
        val out = resourceFile("$LIB_DIR/libpmshim.so", copy = false)
        out.parentFile.mkdirs()
        val bundled = ElfHook::class.java.getResourceAsStream("/pitchmod/arm64-v8a/libpmshim.so")
            ?: throw PatchException("libpmshim.so missing from the patches file", null)
        out.writeBytes(SpeedHooks.writeTable(bundled.use { it.readBytes() }, hooks.entries))
    }
}

// endregion

// region player state: every PlayerState -> PitchModRate.onState (speed and vocals of the audible song)

internal val playerStatePatch = patch {
    execute {
        PlayerStateConstructorFingerprint.method.apply {
            // Replace each return-void (keeps branch labels on it) by the hook, then return.
            instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
                .reversed().forEach { i ->
                    replaceInstruction(i, "invoke-static/range {p0 .. p0}, $EXTENSION->onState(Ljava/lang/Object;)V")
                    addInstruction(i + 1, "return-void")
                }
        }
        MainActivityOnResumeFingerprint.method.addInstruction(
            0, "invoke-static/range {p0 .. p0}, $EXTENSION->onActivity(Landroid/app/Activity;)V"
        )
    }
}

// endregion

// region remote config: force the two android-zephyr flags of "Change song speed" on

internal val zephyrFlagsPatch = patch {
    execute { failSafe("Speed menu flags") {
        val insns = (ZephyrConfigModelsFingerprint.methodOrNull ?: skip("remote config not found")).instructions
        for (flag in listOf("enabled", "track_context_menu_enabled")) {
            val at = insns.indexOfFirst { it.opcode == Opcode.CONST_STRING && it.string() == flag }
            val getter = insns.drop(at + 1).firstOrNull { it.opcode == Opcode.INVOKE_VIRTUAL }?.methodRef()
            if (at < 0 || getter == null || getter.returnType != "Z" || getter.parameterTypes.isNotEmpty())
                skip("getter for \"$flag\" not found")
            mutableClassDefBy(getter.definingClass).methods
                .first { it.name == getter.name && it.parameterTypes.isEmpty() && it.returnType == "Z" }
                .returnEarly(true)
        }
    } }
}

// endregion

// region song menu: "Change song speed" on every song, opening the extension's speed sheet

private const val TRACK = "Lspotify/collection/esperanto/proto/CollectionTrack;"
private const val TRACK_META = "Lcom/spotify/cosmos/util/proto/TrackMetadata;"

private fun Instruction.isAdd() = opcode == Opcode.INVOKE_VIRTUAL && methodRef()?.let {
    it.name == "add" && it.parameterTypes == listOf("Ljava/lang/Object;")
} == true

private fun Instruction.isInit() = (opcode == Opcode.INVOKE_DIRECT || opcode == Opcode.INVOKE_DIRECT_RANGE) &&
    methodRef()?.name == "<init>"

private fun Instruction.isNewInstance(reg: Int, type: String? = null) = opcode == Opcode.NEW_INSTANCE &&
    (this as OneRegisterInstruction).registerA == reg && (type == null || typeRef() == type)

private fun width(type: CharSequence) = if (type.toString() == "J" || type.toString() == "D") 2 else 1

/** The item's click callback: an interface-typed constructor argument built in place by new-instance T + T.<init>. */
private class Callback(val newT: Int, val tInit: Int, val type: String)

private fun findCallback(insns: List<Instruction>, s: Int): Callback {
    val itemInit = (s until insns.size).firstOrNull { insns[it].isInit() } ?: skip("item constructor not found")
    val itemType = insns[itemInit].methodRef()!!.definingClass
    val a = (itemInit downTo 0).firstOrNull { insns[it].isNewInstance(insns[itemInit].regList()[0], itemType) }
        ?: skip("item new-instance not found")
    for (h in itemInit - 1 downTo a + 1) {
        if (!insns[h].isInit()) continue
        val params = insns[h].methodRef()!!.parameterTypes
        val regs = insns[h].regList()
        var at = 1
        val found = params.mapIndexedNotNull { k, type ->
            val reg = regs.getOrNull(at).also { at += width(params[k]) } ?: return@mapIndexedNotNull null
            val def = classDefByOrNull(type.toString()) ?: return@mapIndexedNotNull null
            if (def.accessFlags and AccessFlags.INTERFACE.value == 0) return@mapIndexedNotNull null
            val w = (h - 1 downTo a + 1).firstOrNull { reg in insns[it].regs().writes } ?: return@mapIndexedNotNull null
            if (!insns[w].isNewInstance(reg)) return@mapIndexedNotNull null
            val t = insns[w].typeRef()
            val ti = (w + 1 until h).firstOrNull {
                insns[it].isInit() && insns[it].methodRef()!!.definingClass == t && insns[it].regList()[0] == reg
            } ?: return@mapIndexedNotNull null
            Callback(w, ti, type.toString())
        }.lastOrNull()
        if (found != null) return found
    }
    skip("click callback not found")
}

/** The stock item's block in the track menu: from after the previous item's list.add to after its own. */
private class Block(val start: Int, val end: Int)

private fun blockAround(insns: List<Instruction>, at: Int): Block {
    val start = ((at downTo 0).firstOrNull { insns[it].isAdd() } ?: skip("previous item not found")) + 1
    val end = ((at until insns.size).firstOrNull { insns[it].isAdd() } ?: skip("list.add not found")) + 1
    return Block(start, end)
}

/** Register of the track menu's CollectionTrack parameter (third). */
private fun trackParam(m: MutableMethod): String {
    if (m.parameterTypes.getOrNull(2)?.toString() != TRACK) skip("track menu has no CollectionTrack")
    val metaGetter = classDefByOrNull(TRACK)?.methods?.firstOrNull {
        it.parameterTypes.isEmpty() && it.returnType == TRACK_META && it.accessFlags and AccessFlags.STATIC.value == 0
    } ?: skip("CollectionTrack metadata getter not found")
    val p = (if (m.accessFlags and AccessFlags.STATIC.value != 0) 0 else 1) + m.parameterTypes.take(2).sumOf { width(it) }
    return "invoke-virtual/range {p$p .. p$p}, $TRACK->${metaGetter.name}()$TRACK_META"
}

/**
 * Registers the new code may use: set by the gate (so free when it is skipped), below 16,
 * preferring ones no later code reads.
 */
private fun gateTemps(insns: List<Instruction>, block: Block, a: Int, ignore: Set<Int>): List<Int> {
    val gateWrites = (block.start until a).flatMap { insns[it].regs().writes }.toSet()
    fun deadAfter(r: Int) = !readBeforeWrite(insns, block.end, insns.size, r, emptySet(), stopAtBranch = true)
    return gateWrites.filter { it < 16 }.sortedByDescending { deadAfter(it) }
}

/**
 * The stock item is shown only on editable playlists with a speed set (the gate). The gate's
 * first instruction becomes: get the extension's callback for this track (null: no item, not
 * a song) and jump past the gate to the item's code. Title, icon and item type stay Spotify's.
 *
 * Inline (9.2.2): the item is built in the track menu itself; its callback is replaced there.
 * Outlined (9.2.4): the track menu calls a small factory; the factory takes the callback the
 * extension has pending (stock lambda otherwise) and the gate-computed arguments become null.
 */
internal val songMenuPatch = patch {
    execute {
        failSafe("Song menu item") {
            val item = SpeedItemFingerprint.methodOrNull ?: skip("speed item not found")
            if (item.parameterTypes.getOrNull(2)?.toString() == TRACK) inlineItem(item) else outlinedItem(item)
        }
    }
}

private fun prologue(trackCall: String, x: Int) = """
    $trackCall
    move-result-object v$x
    invoke-static {v$x}, $EXTENSION->menuFor(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v$x
    if-eqz v$x, :pitchmod_end
""".trimIndent().lines()

private fun inlineItem(method: MutableMethod) {
    val insns = method.instructions
    val s = insns.indexOfFirst { it.string() == "track_playback_speed_control" }
    val block = blockAround(insns, s)
    val end = block.end
    val cb = findCallback(insns, s)
    val itemInit = (s until end).first { insns[it].isInit() }
    val a = (itemInit downTo block.start).first { insns[it].isNewInstance(insns[itemInit].regList()[0]) }
    if (a == block.start) skip("no gate before the item")

    // Instructions between new-instance T and T.<init> that only build T's arguments go too.
    val removed = sortedSetOf(cb.tInit)
    for (i in cb.tInit - 1 downTo cb.newT + 1) {
        val w = insns[i].regs().writes
        val pure = insns[i].opcode.name.startsWith("move") || insns[i].opcode.name.startsWith("const") ||
            insns[i].opcode == Opcode.SGET_OBJECT || insns[i].opcode == Opcode.NEW_INSTANCE
        if (pure && w.isNotEmpty() && w.none { readBeforeWrite(insns, i + 1, end, it, removed) }) removed += i
    }
    // The item's code must be straight-line and need nothing the gate computed.
    if ((a until end).any { insns[it].isBranch() }) skip("item construction has branches")
    val gateWrites = (block.start until a).flatMap { insns[it].regs().writes }.toSet()
    val ignore = removed + cb.newT
    val needed = gateWrites.filter { readBeforeWrite(insns, a, end, it, ignore) }
    if (needed.isNotEmpty()) skip("item construction uses registers set by the gate: $needed")
    val kept = (a until end).filter { it !in ignore }
    val x = gateTemps(insns, block, a, ignore).firstOrNull { r ->
        kept.none { r in insns[it].regs().reads || r in insns[it].regs().writes }
    } ?: skip("no free register")

    val itemInsn = insns[a]
    val endInsn = insns[end]
    val newTInsn = insns[cb.newT]
    val removedInsns = removed.map { insns[it] }
    val code = prologue(trackParam(method), x) + listOf("check-cast v$x, ${cb.type}", "goto :pitchmod_item")
    method.replaceInstruction(block.start, code.first())
    method.addInstructionsWithLabels(
        block.start + 1, code.drop(1).joinToString("\n"),
        ExternalLabel("pitchmod_end", endInsn), ExternalLabel("pitchmod_item", itemInsn),
    )
    for (insn in removedInsns.reversed()) method.removeInstruction(insns.indexOfFirst { it === insn })
    val r = (newTInsn as OneRegisterInstruction).registerA
    method.replaceInstruction(insns.indexOfFirst { it === newTInsn }, "move-object/from16 v$r, v$x")
    Names["menuFn"] = cb.type
    log.info("song menu (inline): callback ${cb.type}, register v$x")
}

private fun outlinedItem(factory: MutableMethod) {
    // The track menu: third parameter the track, calls the factory.
    val fClass = factory.definingClass
    val fName = factory.name
    val fParams = factory.parameterTypes.map { it.toString() }
    fun callsFactory(i: Instruction) = i.methodRef()?.let {
        it.definingClass == fClass && it.name == fName && it.parameterTypes.map { p -> p.toString() } == fParams
    } == true
    val menu = Fingerprint(custom = { m, _ ->
        m.parameterTypes.getOrNull(2)?.toString() == TRACK && m.implementation?.instructions?.any(::callsFactory) == true
    }).methodOrNull ?: skip("track menu calling ${fClass}->$fName not found")
    if (fParams.any { it.length == 1 }) skip("factory has primitive parameters")

    // Factory: callback from the extension when one is pending, stock lambda otherwise.
    val fi = factory.instructions
    val fs = fi.indexOfFirst { it.string() == "track_playback_speed_control" }
    val cb = findCallback(fi, fs)
    val r = (fi[cb.newT] as OneRegisterInstruction).registerA
    val spanWrites = (cb.newT + 1..cb.tInit).flatMap { fi[it].regs().writes }.toSet() - r
    if (spanWrites.any { readBeforeWrite(fi, cb.tInit + 1, fi.size, it, emptySet()) })
        skip("factory lambda arguments are used later")
    if (r >= 256) skip("unexpected register v$r")

    // Track menu: gate -> prologue, then the factory call with null arguments.
    val insns = menu.instructions
    val call = insns.indexOfFirst(::callsFactory)
    val block = blockAround(insns, call)
    if (call == block.start) skip("no gate before the item")
    val isStatic = insns[call].opcode.name.startsWith("invoke-static")
    val args = insns[call].regList().drop(if (isStatic) 0 else 1)
    val gateWrites = (block.start until call).flatMap { insns[it].regs().writes }.toSet()
    val needed = gateWrites.filter { it !in args && readBeforeWrite(insns, call, block.end, it, emptySet()) }
    if (needed.isNotEmpty()) skip("factory call uses registers set by the gate: $needed")
    if (args.any { it >= 256 }) skip("unexpected argument registers")
    val x = gateTemps(insns, block, call, emptySet()).firstOrNull() ?: skip("no free register")
    val trackCall = trackParam(menu)

    // Edits, factory first (nothing in the menu depends on it unless it succeeds).
    val tType = fi[cb.newT].typeRef()
    factory.addInstruction(cb.tInit + 1, "check-cast v$r, ${cb.type}")
    val have = fi[cb.tInit + 1]
    factory.replaceInstruction(cb.newT, "invoke-static {}, $EXTENSION->pendingMenu()Ljava/lang/Object;")
    factory.addInstructionsWithLabels(
        cb.newT + 1, "move-result-object v$r\nif-nez v$r, :pitchmod_have\nnew-instance v$r, $tType",
        ExternalLabel("pitchmod_have", have),
    )

    val callInsn = insns[call]
    val endInsn = insns[block.end]
    val code = prologue(trackCall, x) + args.map { if (it < 16) "const/4 v$it, 0x0" else "const/16 v$it, 0x0" } +
        "goto :pitchmod_item"
    menu.replaceInstruction(block.start, code.first())
    menu.addInstructionsWithLabels(
        block.start + 1, code.drop(1).joinToString("\n"),
        ExternalLabel("pitchmod_end", endInsn), ExternalLabel("pitchmod_item", callInsn),
    )
    Names["menuFn"] = cb.type
    log.info("song menu (outlined): factory $fClass->$fName, callback ${cb.type}, register v$x")
}

// endregion

// region Settings > Playback: "Song speed" row after Crossfade

/**
 * The row is built by the extension with the types of the Equalizer row (a row whose click
 * runs code instead of opening a page), passed to it by name. The Playback section's rows go
 * into an Object[] for a list factory: the extension gets that array first and adds its row.
 */
internal val settingsRowPatch = patch {
    execute {
        failSafe("Settings row") {
            val method = SettingsCatalogFingerprint.methodOrNull ?: skip("settings catalog not found")
            val insns = method.instructions
            fun initAt(i: Int) = insns[i].methodRef()?.takeIf {
                it.name == "<init>" && (insns[i].opcode == Opcode.INVOKE_DIRECT || insns[i].opcode == Opcode.INVOKE_DIRECT_RANGE)
            }
            val e = insns.indexOfFirst { it.string() == "equalizer" }
            if (e < 0) skip("Equalizer row not found")
            val row = (e until insns.size).firstOrNull { initAt(it)?.parameterTypes?.size == 13 } ?: skip("row constructor not found")
            val callbacks = (e downTo 0).firstOrNull {
                initAt(it)?.parameterTypes?.let { p -> p.size == 3 && p[0] == "Z" } == true
            } ?: skip("row callbacks not found")
            val action = (callbacks + 1 until row).firstOrNull { initAt(it)?.parameterTypes?.size == 2 } ?: skip("row action not found")
            val analytics = (action downTo 0).firstOrNull {
                initAt(it)?.parameterTypes?.map { p -> p.toString() } == listOf("I", "Z")
            } ?: skip("row analytics not found")

            val c = insns.indexOfFirst { it.string() == "crossfade" }
            val j = (c until insns.size).firstOrNull {
                insns[it].opcode == Opcode.INVOKE_STATIC && insns[it].methodRef()?.parameterTypes == listOf("[Ljava/lang/Object;")
            } ?: skip("Playback section list not found")
            val r = insns[j].regList()[0]
            val array = (j downTo c).firstOrNull { insns[it].opcode == Opcode.NEW_ARRAY && (insns[it] as OneRegisterInstruction).registerA == r }
                ?.let { insns[it].typeRef() } ?: "[Ljava/lang/Object;"
            if (r >= 16) skip("unexpected register v$r")

            val found = mapOf(
                "row" to initAt(row)!!.descriptor(),
                "rowAction" to initAt(action)!!.descriptor(),
                "rowAnalytics" to initAt(analytics)!!.descriptor(),
                "rowCallbacks" to initAt(callbacks)!!.descriptor(),
            )
            val ref = insns[j].methodRef()!!
            method.replaceInstruction(j, "invoke-static {v$r}, $EXTENSION->settingsRows([Ljava/lang/Object;)[Ljava/lang/Object;")
            method.addInstructions(j + 1, """
                move-result-object v$r
                check-cast v$r, $array
                invoke-static {v$r}, ${ref.definingClass}->${ref.name}([Ljava/lang/Object;)${ref.returnType}
            """.trimIndent())
            Names += found
            log.info("settings row: ${found["row"]}")
        }
    }
}

// endregion

@Suppress("unused")
val pitchModPatch = patch(
    name = "Vinyl speed and vocals",
    description = "Song speed changes pitch like a turntable. \"Change song speed\" on every song and " +
        "\"Song speed\" in Settings > Playback open a speed sheet with per-song and all-songs speeds, " +
        "and Vocals: remove (instrumental) or only vocals.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    extendWith("extensions/pitchmod.mpe")
    dependsOn(nativeShimPatch, playerStatePatch, zephyrFlagsPatch, songMenuPatch, settingsRowPatch)

    // The extension is merged now: give it the names found by the patches above.
    execute {
        failSafe("kotlin.Unit") {
            Names["unit"] = (KotlinUnitFingerprint.originalClassDefOrNull ?: skip("not found")).type
        }
        val spec = Names.entries.joinToString("\\n") { "${it.key}=${it.value}" }
        Names.clear()
        val m = mutableClassDefBy("Lp/PitchModNames;").methods.first { it.name == "spec" }
        val i = m.instructions.indexOfFirst { it.opcode == Opcode.CONST_STRING }
        m.replaceInstruction(i, "const-string v${(m.instructions[i] as OneRegisterInstruction).registerA}, \"$spec\"")
    }
}
