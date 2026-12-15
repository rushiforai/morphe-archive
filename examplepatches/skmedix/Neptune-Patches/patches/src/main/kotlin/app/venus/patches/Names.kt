package app.venus.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions as morpheAddInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction as morpheReplaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Venus names Discord's classes and members the way Discord 351.11 named them, the last build shipped without
 * R8 renaming. Patches, tests and extensions use only these names. The target build's names come from
 * resources/venus/discord.tiny, which is updated for every Discord update.
 *
 * The mapping is Tiny v2 (the format of Fabric's Matcher, Enigma and mapping-io) with two namespaces, venus and
 * discord, and the target's versionCode in a discord_version property:
 *   tiny	2	0	venus	discord
 *   	discord_version	357017
 *   c	com/discord/crash_reporting/TelemetryRing	com/discord/crash_reporting/t
 *   	m	(Ljava/lang/String;J)V	append	a
 *   	f	Ljava/lang/Boolean;	isCrashedLastRun	a
 * Descriptors are written in Venus names; the target's descriptor is the same with its classes renamed, so a Venus
 * name always has the target method's real signature. Where R8 changed a signature (narrowed a parameter, reordered
 * parameters) the Venus name takes the new one. Anything not listed keeps its name. A Venus name must never also be
 * a real name in the target build: 351.11's few obfuscated library names get descriptive Venus names instead
 * (Lse/a; is AdvertisingIdClient).
 */
internal object Names {
    private val classes = HashMap<String, String>()
    private val methods = HashMap<String, Pair<String, String>>()
    private val fields = HashMap<String, Pair<String, String>>()
    /** The Discord versionCode the mapping describes. */
    var target = ""; private set

    init {
        val text = Names::class.java.getResourceAsStream("/venus/discord.tiny")?.bufferedReader()?.use { it.readText() }
            ?: throw PatchException("Neptune name mapping missing from bundle")
        val lines = text.lines()
        if (lines.first() != "tiny\t2\t0\tvenus\tdiscord") throw PatchException("discord.tiny: expected a Tiny v2 venus → discord header")
        var owner: String? = null
        var inHeader = true
        for ((number, line) in lines.withIndex().drop(1)) {
            if (line.isEmpty()) continue
            val depth = line.takeWhile { it == '\t' }.length
            val f = line.substring(depth).split('\t')
            fun bad(): Nothing = throw PatchException("discord.tiny:${number + 1}: malformed line")
            fun renamed(from: String, to: String) = to.ifEmpty { from }
            if (inHeader && depth == 1) {
                if (f[0] == "escaped-names") bad()
                if (f[0] == "discord_version") target = f.getOrNull(1) ?: bad()
                continue
            }
            inHeader = false
            when {
                depth == 0 && f[0] == "c" -> {
                    if (f.size != 3) bad()
                    owner = "L${f[1]};"
                    val to = "L${renamed(f[1], f[2])};"
                    if (to != owner && classes.put(owner, to) != null) bad()
                }
                depth == 1 && (f[0] == "m" || f[0] == "f") -> {
                    if (f.size != 4 || owner == null) bad()
                    val to = renamed(f[2], f[3])
                    if (to == f[2]) continue
                    val key = if (f[0] == "m") "$owner->${f[2]}${f[1]}" else "$owner->${f[2]}:${f[1]}"
                    if ((if (f[0] == "m") methods else fields).put(key, cls(owner) to to) != null) bad()
                }
                // Comments, parameters and local variables say nothing about where a name points.
                depth >= 1 && f[0] in setOf("c", "p", "v") -> Unit
                else -> bad()
            }
        }
        if (target.isEmpty()) throw PatchException("discord.tiny: missing discord_version")
    }

    private val classPattern = Regex("""L[^;\s"(){}:,\[]+;""")
    private const val TYPE = """\[*(?:L[^;\s"(){}:,\[]+;|[ZBSCIJFDV])"""
    private val referencePattern = Regex(
        """(L[^;\s"(){}:,\[]+;)->([^\s(:]+)(\((?:$TYPE)*\)$TYPE)|(L[^;\s"(){}:,\[]+;)->([^\s(:]+):($TYPE)|L[^;\s"(){}:,\[]+;""")

    /** A class descriptor in the target build. */
    fun cls(name: String): String = classes[name] ?: name

    /** A type or method descriptor with every class in it renamed for the target build. */
    fun type(descriptor: String): String = classPattern.replace(descriptor) { cls(it.value) }

    /** The target owner, name and descriptor of a method, given its Venus owner, name and descriptor "(params)return". */
    fun method(owner: String, name: String, descriptor: String): Triple<String, String, String> {
        val (targetOwner, targetName) = methods["$owner->$name$descriptor"] ?: (cls(owner) to name)
        return Triple(targetOwner, targetName, type(descriptor))
    }

    /** The target owner and name of a field. */
    fun field(owner: String, name: String, type: String): Pair<String, String> =
        fields["$owner->$name:$type"] ?: (cls(owner) to name)

    /** Smali, or a reference written as smali, with every Venus name replaced by the target build's. */
    fun smali(text: String): String = referencePattern.replace(text) { m ->
        val g = m.groups
        when {
            g[1] != null -> {
                val (owner, name, descriptor) = method(g[1]!!.value, g[2]!!.value, g[3]!!.value)
                "$owner->$name$descriptor"
            }
            g[4] != null -> {
                val (owner, name) = field(g[4]!!.value, g[5]!!.value, g[6]!!.value)
                "$owner->$name:${type(g[6]!!.value)}"
            }
            else -> cls(m.value)
        }
    }

    /** Venus names the mapping renames, for tests that check the mapping against an APK. */
    val renamedClasses: Map<String, String> get() = classes
    val renamedMethods: Map<String, Pair<String, String>> get() = methods
    val renamedFields: Map<String, Pair<String, String>> get() = fields

    /** Prefix of a const-string in extension code that names a Discord class or member; see [discordNames]. */
    const val EXTENSION_PREFIX = "discord:"

    /**
     * What an extension's "discord:" string becomes: a class descriptor turns into the dotted name
     * Class.forName takes, a method or field reference into the member's bare name.
     */
    fun extensionString(value: String): String {
        val name = value.removePrefix(EXTENSION_PREFIX)
        val match = referencePattern.matchEntire(name) ?: throw PatchException("Bad Discord name in extension: $name")
        val g = match.groups
        return when {
            g[1] != null -> method(g[1]!!.value, g[2]!!.value, g[3]!!.value).second
            g[4] != null -> field(g[4]!!.value, g[5]!!.value, g[6]!!.value).second
            else -> cls(name).removePrefix("L").removeSuffix(";").replace('/', '.')
        }
    }
}

/**
 * A fingerprint written with Venus names. Owner, name, return and parameter types are renamed for the target build;
 * the method is looked up by its full descriptor when [returnType] and [parameters] are both given.
 */
internal fun named(
    definingClass: String? = null,
    name: String? = null,
    returnType: String? = null,
    parameters: List<String>? = null,
): Fingerprint {
    if (definingClass != null && name != null && returnType != null && parameters != null) {
        val (owner, target, descriptor) = Names.method(definingClass, name, "(${parameters.joinToString("")})$returnType")
        val types = Regex("""\[*(?:L[^;]+;|[ZBSCIJFDV])""").findAll(descriptor.substringAfter('(').substringBefore(')')).map { it.value }.toList()
        return Fingerprint(definingClass = owner, name = target, returnType = descriptor.substringAfter(')'), parameters = types)
    }
    return Fingerprint(definingClass = definingClass?.let(Names::cls), name = name, returnType = returnType?.let(Names::type),
        parameters = parameters?.map(Names::type))
}

/** Morphe's addInstructions, with Venus names in [smali] renamed for the target build. */
internal fun MutableMethod.addInstructions(index: Int, smali: String) = morpheAddInstructions(index, Names.smali(smali))

/** Morphe's replaceInstruction, with Venus names in [smali] renamed for the target build. */
internal fun MutableMethod.replaceInstruction(index: Int, smali: String) = morpheReplaceInstruction(index, Names.smali(smali))

/**
 * Renames the "discord:" strings in Venus extension code (see [Names.extensionString]) once every extension is merged.
 * Patches that merge an extension naming Discord classes depend on this.
 */
internal val discordNames = bytecodePatch {
    finalize {
        /** Fails the patch, rather than a reflective lookup at run time, when an extension names something missing. */
        fun requireDiscordName(value: String) {
            val name = Names.smali(value.removePrefix(Names.EXTENSION_PREFIX))
            val owner = name.substringBefore("->")
            val classDef = classDefByOrNull(owner) ?: throw PatchException("Extension names missing Discord class $value")
            if ("->" !in name) return
            val member = name.substringAfter("->")
            val found = if ('(' in member) classDef.methods.any { "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == member }
                else classDef.fields.any { "${it.name}:${it.type}" == member }
            if (!found) throw PatchException("Extension names missing Discord member $value ($name)")
            // Extensions look fields up by name alone, and R8 gives fields of different types the same name.
            if ('(' !in member && classDef.fields.count { it.name == member.substringBefore(':') } > 1)
                throw PatchException("Extension field $value ($name) shares its name with another field of its class")
        }
        // A prefix match: getAllClassesWithString only finds whole strings.
        for (classDef in classDefByStrings(Names.EXTENSION_PREFIX, app.morphe.patcher.StringComparisonType.STARTS_WITH).toList()) {
            if (!classDef.type.startsWith("Lapp/venus/")) continue
            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                val code = method.implementation?.instructions?.toList() ?: continue
                for ((index, instruction) in code.withIndex()) {
                    if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) continue
                    val value = ((instruction as ReferenceInstruction).reference as StringReference).string
                    if (!value.startsWith(Names.EXTENSION_PREFIX)) continue
                    val register = (instruction as OneRegisterInstruction).registerA
                    requireDiscordName(value)
                    val renamed = Names.extensionString(value).replace("\\", "\\\\").replace("\"", "\\\"")
                    method.morpheReplaceInstruction(index, "const-string v$register, \"$renamed\"")
                }
            }
        }
    }
}
