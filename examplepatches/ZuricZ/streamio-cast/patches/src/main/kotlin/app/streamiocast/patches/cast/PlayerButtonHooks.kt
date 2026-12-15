package app.streamiocast.patches.cast

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.util.logging.Logger

internal const val EXTENSION_CAST_BUTTON = "L$EXTENSION_PACKAGE/CastButton;"
internal const val EXTENSION_PLAYER_HOOK = "L$EXTENSION_PACKAGE/PlayerHook;"

/**
 * Hooks for the cast button over Stremio's player (CastButton in the extension). They rely on names
 * that survive the app's R8 build:
 * - the Application class named in the manifest;
 * - native methods of the player libraries, whose class and method names JNI needs (the default
 *   Android R8 rules keep them). The hooks go at the call sites of those methods, never in Java
 *   methods that R8 may rename or inline:
 *   - libVLC: MediaPlayer.nativeSetMedia / nativeNewFromMedia (a stream starts), nativeStop /
 *     nativeRelease (it ends);
 *   - mpv: MPVLib.command (with "loadfile" a stream starts, with "stop" it ends) and destroy.
 * These library hooks are the fallback: in Stremio 2.7.0, [StremioPlayerHooks] hooks the app's own
 * player interface instead, which covers its ExoPlayer, libVLC and mpv engines.
 */
internal object PlayerButtonHooks {
    private val logger = Logger.getLogger(PlayerButtonHooks::class.java.name)

    private const val VLC_PLAYER = "Lorg/videolan/libvlc/MediaPlayer;"

    /** A native method to hook at its call sites, and the hook to call before it. */
    private class Target(
        val matches: (MethodReference) -> Boolean,
        /** Number of argument registers, counting `this`, to pass to the hook. */
        val arguments: Int,
        val hook: String,
    )

    /** What [apply] hooked, for CastConfig. */
    class Result(
        /** The mpv binding class name if mpv was hooked through its library, for mpvLibClass(). */
        val mpvLibClass: String?,
        /** Names of Stremio's player interface if it was hooked, for stremioPlayer(). */
        val stremioPlayer: String?,
    )

    fun apply(appTypes: Set<String>): Result {
        val applicationHooked = hookApplication()
        if (!applicationHooked) {
            logger.warning("Cast button: no Application class in the manifest, so no button in the player")
            return Result(null, null)
        }
        // Stremio's own player interface covers all its engines; the library hooks are a fallback.
        StremioPlayerHooks.apply(appTypes)?.let { return Result(null, it) }

        var mpvClass: String? = null
        var vlc = false
        var media3 = false
        classDefForEach { classDef ->
            if (classDef.type !in appTypes) return@classDefForEach
            if (classDef.type == VLC_PLAYER && classDef.methods.any { it.name == "nativeSetMedia" }) vlc = true
            if (mpvClass == null && classDef.type.endsWith("/MPVLib;") && classDef.methods.any {
                    it.name == "command" && it.parameterTypes.map(CharSequence::toString) == listOf("[Ljava/lang/String;") &&
                        AccessFlags.STATIC.isSet(it.accessFlags)
                }
            ) {
                mpvClass = classDef.type
            }
            if (!media3) {
                media3 = classDef.methods.any { method ->
                    method.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string?.startsWith("AndroidXMedia3/") == true
                    } == true
                }
            }
        }

        val targets = ArrayList<Target>()
        if (vlc) {
            fun vlcMethod(name: String, parameters: Int): (MethodReference) -> Boolean =
                { it.definingClass == VLC_PLAYER && it.name == name && it.parameterTypes.size == parameters }
            val onMedia = "$EXTENSION_PLAYER_HOOK->onVlcMedia(Ljava/lang/Object;Ljava/lang/Object;)V"
            val onStop = "$EXTENSION_PLAYER_HOOK->onVlcStop(Ljava/lang/Object;)V"
            targets += Target(vlcMethod("nativeSetMedia", 1), 2, onMedia)
            targets += Target(vlcMethod("nativeNewFromMedia", 2), 2, onMedia)
            targets += Target(vlcMethod("nativeStop", 0), 1, onStop)
            targets += Target(vlcMethod("nativeRelease", 0), 1, onStop)
        }
        mpvClass?.let { mpv ->
            targets += Target(
                { it.definingClass == mpv && it.name == "command" && it.parameterTypes.size == 1 },
                1, "$EXTENSION_PLAYER_HOOK->onMpvCommand([Ljava/lang/String;)V",
            )
            targets += Target(
                { it.definingClass == mpv && it.name == "destroy" && it.parameterTypes.isEmpty() },
                0, "$EXTENSION_PLAYER_HOOK->onMpvDestroy()V",
            )
        }
        val hooked = hookCallSites(appTypes, targets)
        val vlcSites = hooked.filterKeys { it < 4 && vlc }.values.sum()
        val mpvSites = hooked.filterKeys { it >= (if (vlc) 4 else 0) }.values.sum()

        val players = listOfNotNull(
            "libVLC ($vlcSites call sites)".takeIf { vlcSites > 0 },
            "mpv ($mpvSites call sites)".takeIf { mpvSites > 0 },
        )
        when {
            players.isEmpty() -> logger.warning(
                "Cast button: no supported player library found (libVLC, mpv)" +
                    (if (media3) "; the app uses media3 ExoPlayer, which is not supported yet" else "") +
                    ". Casting still works through \"Play in external player\".",
            )
            else -> logger.info("Cast button: hooked ${players.joinToString()}" + if (media3) " (media3 ExoPlayer is also present, not hooked)" else "")
        }
        if (vlc && vlcSites == 0) logger.warning("Cast button: libVLC is present but no nativeSetMedia call site was hooked")
        return Result(mpvClass?.takeIf { mpvSites > 0 }?.let { it.substring(1, it.length - 1).replace('/', '.') }, null)
    }

    private fun hookApplication(): Boolean {
        val type = applicationClassType ?: return false
        classDefByOrNull(type) ?: return false.also { logger.warning("Cast button: $type is not in the dex files") }
        val application = mutableClassDefBy(type)
        val call = "invoke-static/range { p0 .. p0 }, $EXTENSION_CAST_BUTTON->onApplicationCreate(Landroid/app/Application;)V"
        val onCreate = application.methods.firstOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        if (onCreate?.implementation != null) {
            onCreate.addInstructions(0, call)
        } else {
            val method = ImmutableMethod(
                type, "onCreate", emptyList(), "V", AccessFlags.PUBLIC.value, null, null,
                MutableMethodImplementation(1),
            ).toMutable()
            method.addInstructions(
                0,
                """
                    invoke-super { p0 }, ${application.superclass}->onCreate()V
                    $call
                    return-void
                """,
            )
            application.methods += method
        }
        return true
    }

    /**
     * Inserts each target's hook before every call to it in the app's code, passing the call's first
     * [Target.arguments] registers. @return Hooked call sites per target index.
     */
    private fun hookCallSites(appTypes: Set<String>, targets: List<Target>): Map<Int, Int> {
        if (targets.isEmpty()) return emptyMap()
        data class Site(val type: String, val method: String, val index: Int, val target: Int)
        val sites = ArrayList<Site>()
        classDefForEach { classDef ->
            if (classDef.type !in appTypes) return@classDefForEach
            for (method in classDef.methods) {
                val instructions = method.implementation?.instructions ?: continue
                instructions.forEachIndexed { index, instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                    val target = targets.indexOfFirst { it.matches(reference) }
                    if (target >= 0) sites += Site(classDef.type, key(method), index, target)
                }
            }
        }

        val hooked = HashMap<Int, Int>()
        sites.groupBy { it.type to it.method }.forEach { (where, inMethod) ->
            val method = mutableClassDefBy(where.first).methods.first { key(it) == where.second }
            inMethod.sortedByDescending { it.index }.forEach { site ->
                val target = targets[site.target]
                val registers = registers(method.instructions[site.index]) ?: return@forEach
                if (registers.size < target.arguments) return@forEach
                val call = invoke(registers.take(target.arguments), target.hook) ?: run {
                    logger.info("Cast button: skipped a call site in ${where.first}: registers out of range")
                    return@forEach
                }
                method.addInstructionsAtControlFlowLabel(site.index, call)
                hooked[site.target] = (hooked[site.target] ?: 0) + 1
            }
        }
        return hooked
    }

    private fun registers(instruction: Instruction): List<Int>? = when (instruction) {
        is FiveRegisterInstruction -> listOf(
            instruction.registerC, instruction.registerD, instruction.registerE,
            instruction.registerF, instruction.registerG,
        ).take(instruction.registerCount)
        is RegisterRangeInstruction -> List(instruction.registerCount) { instruction.startRegister + it }
        else -> null
    }

    /** An invoke-static of [hook] with [registers], or null if no invoke form can encode them. */
    private fun invoke(registers: List<Int>, hook: String): String? {
        if (registers.isEmpty()) return "invoke-static { }, $hook"
        val consecutive = registers.zipWithNext().all { (a, b) -> b == a + 1 }
        return when {
            consecutive -> "invoke-static/range { v${registers.first()} .. v${registers.last()} }, $hook"
            registers.all { it < 16 } -> "invoke-static { ${registers.joinToString { "v$it" }} }, $hook"
            else -> null
        }
    }

    private fun key(method: Method) = method.name + method.parameterTypes.joinToString("", "(", ")") + method.returnType
}
