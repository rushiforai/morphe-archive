// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.misc.fixmedialinks

import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.misc.extension.EXTENSION
import app.edbfi.patches.rifisfun.misc.extension.extensionPatch
import app.edbfi.patches.rifisfun.misc.fixslinks.LinkOpenerFingerprint
import app.edbfi.patches.rifisfun.misc.fixslinks.localRegisters
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * Unwraps the link at the start of the app's in-app link opener (see Fix /s/ links), before the app classifies it.
 * The app's Reddit video player looks a video up through Reddit's API, which finds no video embedded in a comment, so
 * its cache answers a Reddit video link it holds nothing for with the video's playlists. Before a player first sets up
 * such a video, the extension reads its DASH playlist off the main thread, so a video without sound loops like a GIF.
 */
@Suppress("unused")
val fixMediaLinksPatch =
    patch(
        name = "Fix media links",
        description = "Opens reddit.com/media links and Reddit's video player links as the image or video they show.",
        default = true,
    ) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(extensionPatch)

        execute {
            val opener = LinkOpenerFingerprint.matchSingle().method
            if (opener.localRegisters() < 1) throw PatchException("The in-app link opener has no local register")
            val key = VideoKeyFingerprint.matchSingle().originalMethod
            val lookup = CachedVideoFingerprint(key.definingClass).matchSingle().method
            // The lookup keys the link, reads the cache map, gets the key's entry and returns it, and nothing more: a
            // new start does all that in the extension, which also needs the link the key came from.
            val code = lookup.instructions
            val keyCall = code.getOrNull(0)?.getReference<MethodReference>()
            val mapRead = code.getOrNull(2)?.getReference<FieldReference>()
            val entryGet = code.getOrNull(3)?.getReference<MethodReference>()
            val keysAndGets =
                code.map { it.opcode } == listOf(
                    Opcode.INVOKE_DIRECT,
                    Opcode.MOVE_RESULT_OBJECT,
                    Opcode.IGET_OBJECT,
                    Opcode.INVOKE_VIRTUAL,
                    Opcode.MOVE_RESULT_OBJECT,
                    Opcode.CHECK_CAST,
                    Opcode.RETURN_OBJECT,
                ) &&
                    keyCall?.definingClass == key.definingClass && keyCall.name == key.name &&
                    keyCall.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") && keyCall.returnType == "Ljava/lang/String;" &&
                    mapRead?.definingClass == key.definingClass && mapRead.type == "Ljava/util/HashMap;" &&
                    entryGet?.definingClass == "Ljava/util/HashMap;" && entryGet.name == "get" &&
                    entryGet.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;") && entryGet.returnType == "Ljava/lang/Object;" &&
                    code[5].getReference<TypeReference>()?.type == REDDIT_VIDEO
            if (!keysAndGets) throw PatchException("The video cache lookup does more than return the link's cached entry")
            // The new start keeps the key in a local, then reuses `this` for the map: p0 and p1 must be v0..v15.
            val registers = lookup.implementation!!.registerCount
            if (registers - 2 < 1 || registers > 16) throw PatchException("The video cache lookup has $registers registers")
            val mapField = "${mapRead!!.definingClass}->${mapRead.name}:${mapRead.type}"
            val keyMethod = "${key.definingClass}->${key.name}(Ljava/lang/String;)Ljava/lang/String;"

            // Each player keeps the cache's video, or else starts the app's lookup, and goes on once it has one. A made-up
            // video goes to the extension before the player keeps it: the extension reads its playlist, then calls the
            // player back as the app's lookup does.
            val hosts = VideoHostFingerprint(key.definingClass).matchAllOrNull().orEmpty().map { it.method }
            if (hosts.size != 2) throw PatchException("Expected the app's two Reddit video players, found ${hosts.size}")
            val reloads = hosts.map { host -> videoHostReload(host, key.definingClass) }.distinct()
            val reload = reloads.singleOrNull() ?: throw PatchException("The Reddit video players call back $reloads")
            val reloadStub = extensionReload()

            // The URL is p0, which may be above v15.
            opener.addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $EXTENSION/MediaLinks;->unwrap(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    move-object/from16 p0, v0
                """,
            )
            hosts.forEach { host ->
                // The video, in the register the player keeps it from; the player is the last parameter.
                val video = host.getInstruction<TwoRegisterInstruction>(HOST_KEEP).registerA
                val player = host.implementation!!.registerCount - 1
                host.addInstructionsWithLabels(
                    HOST_KEEP,
                    """
                        invoke-static { v$video, v$player }, $EXTENSION/MediaLinks;->describe($REDDIT_VIDEO Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :keep
                        return-void
                    """,
                    ExternalLabel("keep", host.getInstruction(HOST_KEEP)),
                )
            }
            reloadStub.addInstructions(
                0,
                """
                    check-cast p0, ${reload.definingClass}
                    invoke-interface { p0 }, ${reload.definingClass}->${reload.name}()V
                    return-void
                """,
            )
            lookup.addInstructions(
                0,
                """
                    invoke-direct { p0, p1 }, $keyMethod
                    move-result-object v0
                    iget-object p0, p0, $mapField
                    invoke-static { p0, v0, p1 }, $EXTENSION/MediaLinks;->cachedVideo(Ljava/util/HashMap;Ljava/lang/String;Ljava/lang/String;)$REDDIT_VIDEO
                    move-result-object v0
                    return-object v0
                """,
            )
        }
    }

/** Where a Reddit video player keeps the cache's video: `iput-object`, after the lookup and its result. */
private const val HOST_KEEP = 8

/**
 * Checks that [host] is the setup a Reddit video player had in the app's tested version, and returns the player's
 * callback for when its video is in. It keeps the cache's video, or starts a lookup that calls the player back.
 */
private fun videoHostReload(
    host: MutableMethod,
    cache: String,
): MethodReference {
    val code = host.instructions
    val shape = code.map { it.opcode } == listOf(
        Opcode.IGET_OBJECT,
        Opcode.IF_NEZ,
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.IPUT_OBJECT,
        Opcode.IGET_OBJECT,
        Opcode.IF_NEZ,
        Opcode.NEW_INSTANCE,
        Opcode.INVOKE_DIRECT,
        Opcode.INVOKE_STATIC,
        Opcode.GOTO,
        Opcode.INVOKE_INTERFACE,
        Opcode.RETURN_VOID,
    )
    val fail = PatchException("${host.definingClass}->${host.name} isn't the Reddit video player setup the patch knows")
    if (!shape) throw fail
    val lookup = code[6].getReference<MethodReference>()
    val kept = code[HOST_KEEP].getReference<FieldReference>()
    val reload = code[15].getReference<MethodReference>()
    val registers = host.implementation!!.registerCount
    val player = registers - 1
    val playerType = host.parameterTypes.lastOrNull()?.toString()
    val keep = code[HOST_KEEP] as TwoRegisterInstruction
    // v0 only carries the link's text to the lookup, and nothing after the field write reads it: the code reuses it.
    // The video kept by the field write is the lookup's result, and the callback is called on the player parameter.
    val fits = registers in 6..16 && (code[5] as OneRegisterInstruction).registerA == 0 &&
        code.drop(HOST_KEEP + 1).none { 0 in it.registers() } &&
        keep.registerA != 0 && keep.registerA == (code[7] as OneRegisterInstruction).registerA &&
        keep.registerB == registers - 5 && (code[15] as FiveRegisterInstruction).let { it.registerCount == 1 && it.registerC == player }
    if (!fits || lookup == null || kept == null || reload == null ||
        lookup.definingClass != cache || lookup.returnType != REDDIT_VIDEO ||
        kept.definingClass != host.definingClass || kept.type != REDDIT_VIDEO ||
        reload.definingClass != playerType || reload.parameterTypes.isNotEmpty() || reload.returnType != "V"
    ) {
        throw fail
    }
    return reload
}

/** The registers an instruction names, as the host's opcodes use them. */
private fun Instruction.registers(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

/** The extension's `MediaLinks.reload(Object)`, empty as built: the patch makes it call the player back. */
private fun extensionReload(): MutableMethod {
    val type = "$EXTENSION/MediaLinks;"
    fun Method.matches() = name == "reload" && parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;") &&
        returnType == "V" && AccessFlags.STATIC.isSet(accessFlags)
    if (classDefByOrNull(type)?.methods?.count { it.matches() } != 1) throw PatchException("Expected the extension's $type->reload(Object)")
    return mutableClassDefBy(type).methods.first { it.matches() }
}
