package app.morphe.patches.reddit.customclients.sync.syncforreddit.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val COMPLETE_BACKUPS =
    "Lapp/morphe/extension/syncforreddit/settings/CompleteBackups;"

private const val WITH_DEFAULTS_METHOD = "withDefaults(Ljava/util/Map;)Ljava/util/Map;"

private const val PREFERENCES = "Landroid/content/SharedPreferences;"

/** What each of the framework's readers is called, and the letter the extension reads it as. */
private val READERS = mapOf(
    "getBoolean" to 'b',
    "getInt" to 'i',
    "getLong" to 'l',
    "getFloat" to 'f',
    "getString" to 's',
)

/**
 * Keys that are not settings a reader chose, or that this bundle reads differently from Sync.
 *
 * <p>`username` is the account's name, whose default is the words *Logged out*: writing that into
 * a backup would write it over the name on whatever copy the backup is restored into. The flags
 * are set from Sync's own servers rather than by anybody's choice. And `ultra_website_previews`
 * is read by Sync with a default of yes and by this bundle with a default of no — so Sync's
 * answer is not the one in effect, and writing it would turn previews on for everybody who never
 * touched the switch.
 */
private val NOT_SETTINGS = setOf(
    "username",
    "c4266fa",
    "backers",
    "ultra_backup",
    "ultra_restore",
    "ultra_rickroll",
    "ultra_testers",
    "ultra_translate",
    "ultra_website_previews",
)

/** Hints and introductions: whether something has been shown yet, not how the app should look. */
private fun isState(key: String) = key.startsWith("first_time_") || "onboarding" in key

/**
 * Whether a class is Sync's own. The app's classes either keep their names or are renamed into
 * packages of a single short name; the libraries it carries keep theirs, and the settings they
 * read — Firebase's, the ad SDK's, WorkManager's — are their own state rather than anything a
 * reader set.
 */
private val SHORT_PACKAGE = Regex("^L[a-z0-9]{1,3}/[^/]+;$")
private fun isSyncs(type: String) =
    type.startsWith("Lcom/laurencedawson/") || SHORT_PACKAGE.matches(type)

/** A value a register is known to hold: a string, or a number. */
private sealed interface Known {
    data class Text(val value: String) : Known
    data class Number(val value: Long) : Known
}

/** Every address something can jump to, where what a register holds can no longer be known. */
private fun Method.whereBranchesLand(): Set<Int> {
    val implementation = implementation ?: return emptySet()
    val landing = mutableSetOf<Int>()
    val switchAt = mutableMapOf<Int, Int>()

    var address = 0
    implementation.instructions.forEach { instruction ->
        if (instruction is OffsetInstruction) {
            val target = address + instruction.codeOffset
            landing += target
            if (instruction.opcode == Opcode.PACKED_SWITCH ||
                instruction.opcode == Opcode.SPARSE_SWITCH
            ) {
                switchAt[target] = address
            }
        }
        address += instruction.codeUnits
    }

    address = 0
    implementation.instructions.forEach { instruction ->
        if (instruction is SwitchPayload) {
            val from = switchAt[address]
            if (from != null) instruction.switchElements.forEach { landing += from + it.offset }
        }
        address += instruction.codeUnits
    }

    implementation.tryBlocks.forEach { block ->
        block.exceptionHandlers.forEach { landing += it.handlerCodeAddress }
    }
    return landing
}

/** The registers an invoke hands over, in order. */
private fun registersOf(instruction: Any): List<Int> = when (instruction) {
    is FiveRegisterInstruction -> listOf(
        instruction.registerC, instruction.registerD, instruction.registerE,
        instruction.registerF, instruction.registerG,
    ).take(instruction.registerCount)
    is RegisterRangeInstruction ->
        (instruction.startRegister until instruction.startRegister + instruction.registerCount)
            .toList()
    else -> emptyList()
}

/** Writes a string so that it reads back the same inside a smali string literal. */
private fun String.forSmali() = buildString {
    this@forSmali.forEach { c ->
        when {
            c == '\\' -> append("\\\\")
            c == '"' -> append("\\\"")
            c == '\n' -> append("\\n")
            c == '\t' -> append("\\t")
            c.code < 0x20 || c.code > 0x7e -> append("\\u%04x".format(c.code))
            else -> append(c)
        }
    }
}

@Suppress("unused")
val completeBackupsPatch = bytecodePatch(
    name = "Back up every setting",
    description = "Writes every setting into a backup, including the ones left at their " +
        "default, so restoring it puts back exactly what was backed up. Older backups restore " +
        "as they always have.",
    default = true,
) {
    category("8. Advanced")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods("$COMPLETE_BACKUPS->$WITH_DEFAULTS_METHOD")

        // **What a setting defaults to is written where Sync reads it**, as the second argument
        // to `getBoolean` and its siblings, and nowhere else that can be trusted: the settings
        // screens declare defaults of their own and some of them disagree with the code, which
        // is the one in effect. So every read in the app is found, and a key is kept only
        // where every read of it names the same constant. A key read anywhere with a default
        // worked out at run time -- the base font size and tablet mode take theirs from the
        // size of the screen -- is left out, since a phone's answer is the wrong one for a
        // tablet the backup may be restored onto. So is a key the app asks `contains` about,
        // since there being no such key is itself what it is asking.
        val found = mutableMapOf<String, MutableSet<Pair<Char, String>>>()
        val unreliable = mutableSetOf<String>()

        classDefForEach { classDef ->
            if (!isSyncs(classDef.type)) return@classDefForEach

            classDef.methods.forEach eachMethod@{ method ->
                val implementation = method.implementation ?: return@eachMethod
                val landing = method.whereBranchesLand()
                val known = mutableMapOf<Int, Known>()

                var address = 0
                implementation.instructions.forEach { instruction ->
                    if (address in landing) known.clear()
                    address += instruction.codeUnits

                    val called = instruction.getReference<MethodReference>()
                    if (called != null && called.definingClass == PREFERENCES) {
                        val registers = registersOf(instruction)
                        val key = (known[registers.getOrNull(1)] as? Known.Text)?.value
                            ?: return@forEach

                        if (called.name == "contains") {
                            unreliable += key
                            return@forEach
                        }
                        val kind = READERS[called.name] ?: return@forEach
                        val given = known[registers.getOrNull(2)]
                        val default = when {
                            kind == 's' && given is Known.Text -> given.value
                            kind == 'b' && given is Known.Number -> (given.value != 0L).toString()
                            kind == 'i' && given is Known.Number -> given.value.toInt().toString()
                            kind == 'l' && given is Known.Number -> given.value.toString()
                            kind == 'f' && given is Known.Number ->
                                Float.fromBits(given.value.toInt()).toString()
                            else -> null
                        }
                        if (default == null) {
                            unreliable += key
                        } else {
                            found.getOrPut(key) { mutableSetOf() } += kind to default
                        }
                        return@forEach
                    }

                    if (!instruction.opcode.setsRegister()) return@forEach
                    val written = (instruction as? OneRegisterInstruction)?.registerA
                        ?: return@forEach
                    known.remove(written)
                    if (instruction.opcode.setsWideRegister()) known.remove(written + 1)

                    when (instruction) {
                        is WideLiteralInstruction ->
                            known[written] = Known.Number(instruction.wideLiteral)
                        is NarrowLiteralInstruction ->
                            known[written] = Known.Number(instruction.narrowLiteral.toLong())
                        else -> instruction.getReference<StringReference>()?.let {
                            if (instruction.opcode == Opcode.CONST_STRING ||
                                instruction.opcode == Opcode.CONST_STRING_JUMBO
                            ) {
                                known[written] = Known.Text(it.string)
                            }
                        }
                    }
                }
            }
        }

        val table = found
            .filter { (key, defaults) ->
                defaults.size == 1 && key !in unreliable && key !in NOT_SETTINGS && !isState(key)
            }
            .toSortedMap()
            .map { (key, defaults) ->
                val (kind, default) = defaults.single()
                "$key\t$kind\t$default"
            }

        // A scan that found next to nothing has stopped reading the app rather than found it
        // has no settings, and a backup quietly as partial as before is the failure to avoid.
        if (table.size < 150) {
            throw PatchException("found the defaults of only ${table.size} settings")
        }

        Fingerprint(
            definingClass = COMPLETE_BACKUPS,
            name = "table",
            parameters = emptyList(),
            returnType = "Ljava/lang/String;",
        ).method.addInstructions(
            0,
            """
            const-string        v0, "${table.joinToString("\n").forSmali()}"
            return-object       v0
            """,
        )

        // Sync's own *Backup now*. The settings are read with one `getAll` and then walked, so
        // what that hands back is what the defaults are added to; the key filter that keeps the
        // account's name and the rest out of a backup is applied afterwards, to the added keys
        // as much as to the stored ones.
        Fingerprint(
            definingClass = "Lpa/q;",
            name = "i4",
            parameters = emptyList(),
            returnType = "V",
        ).method.apply {
            val reads = instructions.indexOfFirst {
                val called = it.getReference<MethodReference>()
                called?.definingClass == PREFERENCES && called.name == "getAll"
            }
            val result = instructions.elementAtOrNull(reads + 1)
            if (reads < 0 || result?.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("the backup does not read the settings where expected")
            }
            val map = (result as OneRegisterInstruction).registerA

            addInstructions(
                reads + 2,
                """
                invoke-static       { v$map }, $COMPLETE_BACKUPS->$WITH_DEFAULTS_METHOD
                move-result-object  v$map
                """,
            )
        }
    }
}
