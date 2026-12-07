package app.zaxor.patches.maps.navigation

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

private const val AUDIO_ROUTING = "Lapp/zaxor/extension/maps/MapsAudioRouting;"
private const val MEDIA_PLAYER = "Landroid/media/MediaPlayer;"
private const val AUDIO_ATTRS = "Landroid/media/AudioAttributes;"
private const val AUDIO_ATTRS_BUILDER = "Landroid/media/AudioAttributes\$Builder;"
private const val SET_STREAM_TYPE = "$MEDIA_PLAYER->setAudioStreamType(I)V"
private const val SET_AUDIO_ATTRS = "$MEDIA_PLAYER->setAudioAttributes($AUDIO_ATTRS)V"
private const val SET_USAGE = "$AUDIO_ATTRS_BUILDER->setUsage(I)$AUDIO_ATTRS_BUILDER"
private const val SET_CONTENT_TYPE = "$AUDIO_ATTRS_BUILDER->setContentType(I)$AUDIO_ATTRS_BUILDER"

private fun Instruction.callSig(): String? =
    ((this as? ReferenceInstruction)?.reference as? MethodReference)?.let {
        "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}"
    }

private fun Method.hasCall(sig: String): Boolean =
    implementation?.instructions?.any { it.callSig() == sig } == true

private fun Method.hasStrings(vararg expected: String): Boolean {
    val strs = implementation?.instructions?.mapNotNullTo(HashSet()) {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    } ?: return false
    return expected.all { it in strs }
}

private fun staticInvoke2(insn: Instruction, target: String): String = when (insn) {
    is FiveRegisterInstruction -> {
        if (insn.registerCount != 2) throw PatchException("Unexpected register count ${insn.registerCount} for $target")
        "invoke-static { v${insn.registerC}, v${insn.registerD} }, $target"
    }
    is RegisterRangeInstruction -> {
        if (insn.registerCount != 2) throw PatchException("Unexpected range count ${insn.registerCount} for $target")
        "invoke-static/range { v${insn.startRegister} .. v${insn.startRegister + 1} }, $target"
    }
    else -> throw PatchException("Unsupported instruction format for $target: ${insn.opcode}")
}

/**
 * Routes Google Maps' MediaAlert spoken guidance & alert audio through MapsAudioRouting.
 * Supports automatic BYD DiLink vendor navigation stream (14) on BYD head units AND
 * optional custom audio channels (Alarm, Notification, Voice Call, Stock) in Customization
 * so phone users can control navigation volume independently from music.
 */
@Suppress("unused")
val navigationAudioRoutingPatch = bytecodePatch(
    name = "Navigation audio channel & BYD routing",
    description = "Routes spoken directions to BYD DiLink's dedicated navigation stream (14) automatically " +
        "on BYD head units, and lets phone users choose a separate audio channel (Alarm / Notification / " +
        "Voice Call / Stock) in Customization to control navigation volume independently from music.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, applicationStartHookPatch)

    execute {
        val log = Logger.getLogger("app.zaxor.patches.maps.navigation.NavigationAudioRoutingPatch")

        fun findUnique(label: String, predicate: (Method) -> Boolean): Method {
            val found = mutableListOf<Method>()
            classDefForEach { cls ->
                if (ownExtensionClass(cls.type)) return@classDefForEach
                cls.methods.filterTo(found, predicate)
            }
            return found.singleOrNull()
                ?: throw PatchException("Expected one $label hook, found ${found.size}")
        }

        val fileMethod = findUnique("file MediaAlert audio stream") {
            it.hasStrings("MediaAlert file doesn't exist", "Exception creating MediaAlert from file") &&
                it.hasCall(SET_STREAM_TYPE)
        }
        val resMethod = findUnique("resource MediaAlert audio stream") {
            it.hasStrings("Error loading sound file from resource") &&
                it.hasCall(SET_STREAM_TYPE)
        }
        val attrsMethod = findUnique("MediaAlert AudioAttributes") {
            it.name == "<init>" && it.returnType == "V" && it.parameterTypes.size == 4 &&
                it.parameterTypes[0].toString() == MEDIA_PLAYER &&
                it.parameterTypes[2].toString() == "Ljava/util/concurrent/Executor;" &&
                it.hasCall(SET_USAGE) && it.hasCall(SET_CONTENT_TYPE) && it.hasCall(SET_AUDIO_ATTRS)
        }

        listOf(
            Triple("file MediaAlert", fileMethod, SET_STREAM_TYPE to "$AUDIO_ROUTING->setAudioStreamType(${MEDIA_PLAYER}I)V"),
            Triple("resource MediaAlert", resMethod, SET_STREAM_TYPE to "$AUDIO_ROUTING->setAudioStreamType(${MEDIA_PLAYER}I)V"),
            Triple("MediaAlert AudioAttributes", attrsMethod, SET_AUDIO_ATTRS to "$AUDIO_ROUTING->setAudioAttributes($MEDIA_PLAYER$AUDIO_ATTRS)V"),
        ).forEach { (label, site, sigPair) ->
            val (origSig, wrapperSig) = sigPair
            val mutable = mutableClassDefBy(site.definingClass).methods.single {
                it.name == site.name && it.returnType == site.returnType && it.parameterTypes == site.parameterTypes
            }
            val matches = mutable.implementation!!.instructions.withIndex().filter { it.value.callSig() == origSig }
            val (idx, insn) = matches.singleOrNull()
                ?: throw PatchException("Expected one $origSig in $label ($site), found ${matches.size}")
            mutable.replaceInstruction(idx, staticInvoke2(insn, wrapperSig))
            log.info("NavigationAudioRouting: patched $label in $site @$idx")
        }

        markZaxorPatched("navAudioRoutingPatched")
    }
}
