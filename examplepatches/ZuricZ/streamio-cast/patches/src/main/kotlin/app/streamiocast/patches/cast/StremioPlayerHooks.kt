package app.streamiocast.patches.cast

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

internal const val EXTENSION_STREMIO_PLAYER = "L$EXTENSION_PACKAGE/StremioPlayer;"

/**
 * Hooks Stremio's own player interface (`n65` in 2.7.0), which its ExoPlayer, libVLC and mpv
 * engines implement, so the cast button and subtitles work whatever engine plays. Its names are
 * obfuscated, so it is found by what R8 cannot change:
 * - the track class prints itself as `Track(type=…, id=…, uri=…, label=…, language=…)`, which
 *   also names its fields;
 * - the interface has `(Uri, long)` (load at a position), `(track)` (select a track) and the
 *   methods getDuration, isPlaying, pause, stop and release, whose names it shares with media3;
 * Only release() ends a stream: libVLC's stop() only pauses.
 * - seek and the subtitle delay are both `(long)`: their mpv and libVLC implementations tell them
 *   apart (mpv properties "time-pos" and "sub-delay", libVLC setTime and setSpuDelay).
 */
internal object StremioPlayerHooks {
    private val logger = Logger.getLogger(StremioPlayerHooks::class.java.name)

    private const val URI = "Landroid/net/Uri;"
    private val IGET = setOf(
        Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN,
        Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT,
    )

    /** @return The names for CastConfig.stremioPlayer(), or null if the interface was not found. */
    fun apply(appTypes: Set<String>): String? {
        val classes = ArrayList<ClassDef>()
        classDefForEach { if (it.type in appTypes) classes += it }

        val trackFields = HashMap<String, String>()
        val track = classes.firstNotNullOfOrNull { c -> trackFieldsOf(c)?.let { trackFields.putAll(it); c.type } }
            ?: return null.also { logger.info("Cast button: no Track(type=…) class in Stremio's player") }

        val player = classes.firstOrNull { c ->
            AccessFlags.INTERFACE.isSet(c.accessFlags) &&
                c.methods.any { signature(it) == "($URI J)V" } &&
                c.methods.any { signature(it) == "($track)V" } &&
                listOf("getDuration()J", "isPlaying()Z", "pause()V", "release()V", "stop()V").all { k -> c.methods.any { key(it) == k } }
        } ?: return null.also { logger.info("Cast button: no player interface using $track") }

        val implementations = implementationsOf(player.type, classes)
        val roles = LinkedHashMap<String, Method>()
        fun unique(role: String, filter: (Method) -> Boolean) {
            player.methods.filter(filter).singleOrNull()?.let { roles[role] = it }
        }
        unique("load") { signature(it) == "($URI J)V" }
        unique("track") { signature(it) == "($track)V" }
        unique("tracks") { signature(it) == "(Ljava/util/ArrayList;)V" || signature(it) == "(Ljava/util/List;)V" }
        unique("position") { signature(it) == "()J" && it.name != "getDuration" }
        unique("play") { signature(it) == "()V" && it.name !in setOf("pause", "release", "stop") }
        unique("pause") { key(it) == "pause()V" }
        unique("stop") { key(it) == "stop()V" }
        unique("release") { key(it) == "release()V" }
        // Seek and subtitle delay: told apart by what their implementations call.
        for (method in player.methods.filter { signature(it) == "(J)V" }) {
            val uses = implementations.flatMap { c -> c.methods.filter { key(it) == key(method) } }.flatMap(::uses)
            when {
                "time-pos" in uses || "setTime" in uses || "nativeSetTime" in uses -> roles.putIfAbsent("seek", method)
                "sub-delay" in uses || uses.any { it.contains("SpuDelay") } -> roles.putIfAbsent("subDelay", method)
            }
        }
        if ("load" !in roles) return null

        // Hooks at the start of each implementation.
        val hooks = mapOf(
            "load" to "onLoad(Ljava/lang/Object;Landroid/net/Uri;J)V",
            "tracks" to "onTracks(Ljava/lang/Object;Ljava/lang/Object;)V",
            "track" to "onTrack(Ljava/lang/Object;Ljava/lang/Object;)V",
            "subDelay" to "onSubtitleDelay(Ljava/lang/Object;J)V",
            "release" to "onStop(Ljava/lang/Object;)V",
        )
        var hooked = 0
        for (implementation in implementations) {
            val mutable by lazy { mutableClassDefBy(implementation.type) }
            for ((role, hook) in hooks) {
                val wanted = roles[role] ?: continue
                if (implementation.methods.none { key(it) == key(wanted) && it.implementation != null }) continue
                val method = mutable.methods.first { key(it) == key(wanted) }
                val last = wanted.parameterTypes.map { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }.sum()
                method.addInstructions(0, "invoke-static/range { p0 .. p$last }, $EXTENSION_STREMIO_PLAYER->$hook")
                hooked++
            }
        }
        logger.info(
            "Cast button: hooked Stremio's player interface ${player.type} in ${implementations.size} engines " +
                "($hooked methods); roles ${roles.mapValues { it.value.name }}, track fields $trackFields",
        )
        listOf("position", "pause", "play", "seek", "track").filter { it !in roles }.takeIf { it.isNotEmpty() }?.let {
            logger.warning("Cast button: no player method found for $it")
        }
        return roles.entries.joinToString(";") { "${it.key}=${it.value.name}" } + "|" +
            trackFields.entries.joinToString(";") { "${it.key}=${it.value}" }
    }

    /** Fields of a class whose toString prints `Track(type=…, label=…)`, by label. */
    private fun trackFieldsOf(classDef: ClassDef): Map<String, String>? {
        val toString = classDef.methods.firstOrNull { key(it) == "toString()Ljava/lang/String;" } ?: return null
        val instructions = toString.implementation?.instructions?.toList() ?: return null
        val first = instructions.firstNotNullOfOrNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        if (first?.startsWith("Track(type=") != true) return null
        val fields = HashMap<String, String>()
        var label: String? = null
        for (instruction in instructions) {
            val reference = (instruction as? ReferenceInstruction)?.reference
            when {
                instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO ->
                    label = (reference as StringReference).string.substringAfterLast("(").removePrefix(", ").removeSuffix("=")
                        .takeIf { it.isNotEmpty() && it.all(Char::isLetter) }
                reference is FieldReference && reference.definingClass == classDef.type && instruction.opcode in IGET -> {
                    label?.let { fields.putIfAbsent(it, reference.name) }
                    label = null
                }
            }
        }
        return fields.takeIf { "type" in it && "uri" in it }
    }

    /** Classes implementing [type], directly or through a superclass. */
    private fun implementationsOf(type: String, classes: List<ClassDef>): List<ClassDef> {
        val found = LinkedHashMap<String, ClassDef>()
        classes.filter { type in it.interfaces }.forEach { found[it.type] = it }
        do {
            val more = classes.filter { it.type !in found && it.superclass in found }
            more.forEach { found[it.type] = it }
        } while (more.isNotEmpty())
        return found.values.toList()
    }

    /** Strings and called method names in a method. */
    private fun uses(method: Method): List<String> = method.implementation?.instructions?.mapNotNull {
        when (val reference = (it as? ReferenceInstruction)?.reference) {
            is StringReference -> reference.string
            is MethodReference -> reference.name
            else -> null
        }
    }.orEmpty()

    private fun signature(method: Method) = method.parameterTypes.joinToString(" ", "(", ")") + method.returnType
    private fun key(method: Method) = method.name + method.parameterTypes.joinToString("", "(", ")") + method.returnType
}
