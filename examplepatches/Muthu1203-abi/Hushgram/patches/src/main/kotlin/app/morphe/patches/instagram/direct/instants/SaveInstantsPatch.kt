/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * The item each Instant is found by follows Piko's Save instants, by way of Melo. See NOTICE.
 * https://github.com/crimera/piko
 * https://github.com/kuntal-devrat/Melo
 */
package app.morphe.patches.instagram.direct.instants

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.instagram.download.MEDIA
import app.morphe.patches.instagram.download.imageBridges
import app.morphe.patches.instagram.download.mediaBridges
import app.morphe.patches.instagram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.instagram.misc.extension.classesHolding
import app.morphe.patches.instagram.misc.extension.enableStatus
import app.morphe.patches.instagram.misc.extension.instagramExtensionPatch
import app.morphe.patches.instagram.misc.extension.requireStatusMethod
import app.morphe.patches.instagram.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Save Instants"
internal const val NOTE_INSTANT = "$EXTENSION_PACKAGE/download/KeptInstants;->note(Ljava/lang/Object;)V"

/** The two ways an Instant can be seen, whose names the item built around each one keeps. */
internal val INSTANT_VIEW_MODES = arrayOf("ONCE", "REPLAYABLE")

@Suppress("unused")
val saveInstantsPatch = bytecodePatch(
    name = "Save Instants",
    description = "Lists the Instants your friends send, so you can save one to your phone. An Instant stays on the " +
        "list for up to a week, or until Instagram's link to it runs out. The list stays on your phone. Starts off. " +
        "Turn it on in HushGram settings > Messages.",
    default = true,
) {
    category("Messages")
    dependsOn(settingsPatch, instagramExtensionPatch)
    compatibleWith(*AppCompatibilities.instagram())

    execute {
        requireStatusMethod("saveInstants")
        val items = findInstantItems(MEDIA)
        val media = mediaBridges(PATCH)
        val images = imageBridges(PATCH)
        noteInstants(items, MEDIA)
        media()
        images()
        enableStatus("saveInstants")
    }
}

/**
 * The classes Instagram builds around each Instant it loads: the ones whose hashCode reads a field of
 * their own holding [media], Instagram's post or story, and names both of [INSTANT_VIEW_MODES]. Each
 * is made from that media, so it has to have a constructor taking it first.
 */
internal fun BytecodePatchContext.findInstantItems(media: String): List<String> {
    val items = classesHolding(*INSTANT_VIEW_MODES).filter { classDef -> classDef.methods.any { it.hashesInstant(classDef, media) } }
    if (items.isEmpty()) throw PatchException("$PATCH: no item holding an Instant's media and view mode")
    return items.filter { classDef -> classDef.methods.any { it.takesFirst(media) } }.map { it.type }.ifEmpty {
        throw PatchException("$PATCH: ${items.joinToString { it.type }} isn't made from an Instant's media")
    }
}

/**
 * Hands each Instant's media to the extension as the item around it is made, first thing in every
 * constructor of [items] taking [media] first. One constructor calling another tells it twice, and the
 * extension keeps one row for each Instant.
 */
internal fun BytecodePatchContext.noteInstants(items: List<String>, media: String) {
    for (type in items) {
        mutableClassDefBy(type).methods.filter { it.takesFirst(media) }.forEach { made ->
            made.addInstructions(0, "invoke-static/range { p1 .. p1 }, $NOTE_INSTANT")
        }
    }
}

private fun Method.takesFirst(media: String) =
    name == "<init>" && parameterTypes.firstOrNull()?.toString() == media && implementation != null

private fun Method.hashesInstant(owner: ClassDef, media: String): Boolean {
    if (name != "hashCode" || returnType != "I" || parameterTypes.isNotEmpty()) return false
    val references = implementation?.instructions?.mapNotNull { step ->
        (step as? ReferenceInstruction)?.let { it.opcode to it.reference }
    } ?: return false
    val holdsMedia = references.any { (opcode, field) ->
        opcode == Opcode.IGET_OBJECT && field is FieldReference && field.definingClass == owner.type && field.type == media
    }
    val named = references.mapNotNull { (_, string) -> (string as? StringReference)?.string }
    return holdsMedia && named.containsAll(INSTANT_VIEW_MODES.toList())
}
