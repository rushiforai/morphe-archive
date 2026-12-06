/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.settings.EXTENSION_ROOT
import app.morphe.patches.pinterest.misc.settings.sendToStandIn
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Custom save sound"

internal const val MEDIA_PLAYER = "Landroid/media/MediaPlayer;"

/** The resource name of the chime Pinterest plays when a pin is saved. */
internal const val SAVE_CHIME = "success_2"

/** What MediaPlayer.create takes for a raw resource. UiHooks.saveSound takes the same. */
internal val RAW_PLAYER_SHAPE = listOf("Landroid/content/Context;", "I")

internal const val SAVE_SOUND_HOOK = "$UI_HOOKS->saveSound(Landroid/content/Context;I)$MEDIA_PLAYER"

internal const val BOARD_SAVE_SOUND_HOOK = "$UI_HOOKS->boardSaveSound(ILandroid/content/Context;)I"

internal const val QUICK_SAVE_SOUND_HOOK = "$UI_HOOKS->quickSaveSound(I)V"

/** What a pin's own Save button hands the save it starts, a class whose name Pinterest keeps. */
internal const val REPIN_ANIMATION = "Lcom/pinterest/feature/pin/animation/RepinAnimationData;"

/**
 * What Pinterest's helper for the sound on a save into a board takes: whether to play, the view, a
 * context. The patch calls it the click helper, though in 14.45.0 the sound it posts is the chime.
 */
internal val CLICK_HELPER_SHAPE = listOf("Z", "Landroid/view/View;", "Landroid/content/Context;")

/** One player for the save chime: the [method] and where in it MediaPlayer.create is called. */
internal data class SaveChime(val method: Method, val index: Int)

/**
 * Where Pinterest's sound for a save into a board asks whether sound may play: the [helper], the
 * [index] of the move-result holding the answer in [allowed], and the [context] register it asked with.
 */
internal data class BoardSaveClick(val helper: Method, val index: Int, val allowed: Int, val context: Int)

@Suppress("unused")
val customSaveSoundPatch = bytecodePatch(
    name = PATCH,
    description = "Plays a sound file you pick on your phone when you save a pin, in place of Pinterest's chime, " +
        "and for a one-tap save on a board tab, where Pinterest plays nothing. A second sound for saves into a board " +
        "and the volume are optional. " +
        "Pinterest's other sounds stay. Starts off. Pick the sound with Pick a save sound in HushPinterest " +
        "settings > Interface, which turns the switch on for you.",
) {
    category("Theme")
    dependsOn(settingsPatch, pinterestExtensionPatch)
    compatibleWith(*AppCompatibilities.pinterest())

    execute {
        requireStatusMethod("customSaveSound")
        requireStatusMethod("saveSound")
        requireStatusMethod("boardSaveSound")
        requireHook("saveSound", RAW_PLAYER_SHAPE, MEDIA_PLAYER)
        requireHook("boardSaveSound", listOf("I", "Landroid/content/Context;"), "I")
        requireHook("quickSaveSound", listOf("I"), "V")
        val chimes = saveChimes()
        if (chimes.isEmpty()) throw PatchException("$PATCH: this Pinterest build makes no player for its save chime")
        // Each player goes to the hook, which takes the same registers in the same order and answers
        // a player, so the move-result after it stays right. A method's later calls go first, so
        // the earlier indexes still point where they were found.
        chimes.groupBy { it.method }.forEach { (method, sites) ->
            val target = mutable(method)
            sites.sortedByDescending { it.index }.forEach { site ->
                target.instructions().getOrNull(site.index)?.takeIf { it.isRawPlayerCall() } ?: throw PatchException(
                    "$PATCH: ${method.definingClass}->${method.name} doesn't make its player where it was found",
                )
                target.sendToStandIn(site.index, SAVE_SOUND_HOOK)
            }
        }
        // A save into a board you pick on a Save to sheet posts the chime through a helper of its
        // own (#48). The helper's answer to whether sound may play goes through the extension, which
        // plays the board sound and answers no, so Pinterest's chime stays quiet.
        var boardSave: BoardSaveClick? = null
        optionalTarget(PATCH, "the sound for a save into a board") {
            val click = boardSaveClick(chimes)
            mutable(click.helper).addInstructionsAtControlFlowLabel(click.index + 1, """
                invoke-static { v${click.allowed}, v${click.context} }, $BOARD_SAVE_SOUND_HOOK
                move-result v${click.allowed}
            """)
            boardSave = click
            enableCapability("boardSaveSound")
        }
        // A pin on a board tab saves into that board with one tap on its Save button, and Pinterest
        // plays no sound for that, so there was nothing to swap (#48). As the save starts, the
        // extension gets Pinterest's own sound setting, the one its helper asks first, and plays the
        // board sound when Pinterest would play a sound at all.
        boardSave?.let { click ->
            optionalTarget(PATCH, "the sound for a one-tap save") {
                val setting = soundSetting(click)
                val save = oneTapSave()
                val implementation = save.implementation ?: throw PatchException("$PATCH: the one-tap save has no code")
                val parameterRegisters = 1 + save.parameterTypes.sumOf { if (it.toString() in WIDE) 2 else 1 }
                if (implementation.registerCount <= parameterRegisters) {
                    throw PatchException("$PATCH: the one-tap save has no register of its own to ask with")
                }
                mutable(save).addInstructions(0, """
                    invoke-static {}, $setting
                    move-result v0
                    invoke-static { v0 }, $QUICK_SAVE_SOUND_HOOK
                """)
            }
        }
        enableCapability("saveSound")
        enableStatus("customSaveSound")
    }
}

private val WIDE = setOf("J", "D")

/** Throws unless UiHooks has a public static [name] that takes [parameters] and answers [returns]. */
private fun BytecodePatchContext.requireHook(name: String, parameters: List<String>, returns: String) {
    mutableClassDefBy(UI_HOOKS).methods.singleOrNull { method ->
        method.name == name && method.parameterTypes.map(CharSequence::toString) == parameters &&
            method.returnType == returns &&
            AccessFlags.PUBLIC.isSet(method.accessFlags) && AccessFlags.STATIC.isSet(method.accessFlags)
    } ?: throw PatchException("$UI_HOOKS has no $name(${parameters.joinToString("")})$returns")
}

/**
 * Pinterest's sound for a pin saved into a board. The runnable whose run() makes a player for the
 * save chime plays it, and its helper is the one static method shaped like [CLICK_HELPER_SHAPE] that
 * posts a new one. In 14.45.0 every caller of that helper is a save into a board: a board, Profile
 * or a suggested name on the list Save to sheet, a board on the grid one, a section, and a board or
 * section made while saving.
 */
internal fun BytecodePatchContext.boardSaveClick(chimes: List<SaveChime>): BoardSaveClick {
    val runnable = chimes.map { it.method }.filter { it.name == "run" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        .map { it.definingClass }.distinct().one("$PATCH: the runnable that plays the save chime")
    val helpers = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        classDef.methods.filterTo(helpers) { it.isClickHelper(runnable) }
    }
    return boardSaveClickIn(helpers.one("$PATCH: the helper for the click on a save into a board"), runnable)
}

/** True for a static void method shaped like [CLICK_HELPER_SHAPE] that makes a new [runnable]. */
internal fun Method.isClickHelper(runnable: String): Boolean =
    AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" &&
        parameterTypes.map(CharSequence::toString) == CLICK_HELPER_SHAPE && instructions().any { it.makes(runnable) }

/**
 * In the sound's [helper], the last static call before the new [runnable] that takes the context
 * alone and answers a boolean: the check of Pinterest's sound setting, the ringer and the volume,
 * whose answer goes straight to an if-eqz that skips the sound.
 */
internal fun boardSaveClickIn(helper: Method, runnable: String): BoardSaveClick {
    val body = helper.instructions()
    val made = body.indexOfFirst { it.makes(runnable) }
    val gate = (made - 1 downTo 0).firstOrNull { index -> body[index].isContextCheck() }
        ?: throw PatchException("$PATCH: the sound asks nothing before it plays")
    val answer = body.getOrNull(gate + 1)
    val test = body.getOrNull(gate + 2)
    if (answer?.opcode != Opcode.MOVE_RESULT || test?.opcode != Opcode.IF_EQZ ||
        (test as OneRegisterInstruction).registerA != (answer as OneRegisterInstruction).registerA
    ) {
        throw PatchException("$PATCH: the sound's check doesn't go straight to a test")
    }
    val context = (body[gate] as FiveRegisterInstruction).registerC
    if (answer.registerA > 15 || context > 15) throw PatchException("$PATCH: the sound's registers don't fit a short call")
    return BoardSaveClick(helper, gate + 1, answer.registerA, context)
}

/**
 * Pinterest's own sound setting: the first call in the check [click] asks before its sound, a public
 * static one that takes nothing and answers a boolean, ahead of the ringer and the volume.
 */
internal fun BytecodePatchContext.soundSetting(click: BoardSaveClick): MethodReference {
    val check = (click.helper.instructions()[click.index - 1] as ReferenceInstruction).reference as MethodReference
    val body = classDefByOrNull(check.definingClass)?.methods?.singleOrNull {
        it.name == check.name && it.parameters() == check.parameters() && it.returnType == check.returnType
    }?.instructions() ?: throw PatchException("$PATCH: the sound's check isn't in this build")
    val first = body.indexOfFirst { it.opcode == Opcode.INVOKE_STATIC }
    val setting = (body.getOrNull(first) as? ReferenceInstruction)?.reference as? MethodReference
    val readsRinger = body.drop(first + 1).any { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
            ?.let { it.definingClass == "Landroid/media/AudioManager;" && it.name == "getRingerMode" } == true
    }
    if (setting == null || setting.parameterTypes.isNotEmpty() || setting.returnType != "Z" ||
        body.getOrNull(first + 1)?.opcode != Opcode.MOVE_RESULT || !readsRinger
    ) {
        throw PatchException("$PATCH: the sound's check doesn't start with Pinterest's sound setting")
    }
    val owner = classDefByOrNull(setting.definingClass)
    val method = owner?.methods?.singleOrNull { it.name == setting.name && it.parameterTypes.isEmpty() && it.returnType == "Z" }
    if (owner == null || method == null || !AccessFlags.PUBLIC.isSet(owner.accessFlags) ||
        !AccessFlags.PUBLIC.isSet(method.accessFlags) || !AccessFlags.STATIC.isSet(method.accessFlags)
    ) {
        throw PatchException("$PATCH: Pinterest's sound setting can't be read from another class")
    }
    return setting
}

/**
 * Where a pin's own Save button saves it with one tap: the one method in Pinterest that takes what
 * the button knows about the pin, a [REPIN_ANIMATION] and what to do once it's saved, and answers
 * nothing. In 14.45.0 the grid's Save button, the save event a pin's cell posts and the newer grid's
 * Save all call it.
 */
internal fun BytecodePatchContext.oneTapSave(): Method {
    val found = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        classDef.methods.filterTo(found) { it.isOneTapSave() }
    }
    return found.one("$PATCH: the one-tap save")
}

internal fun Method.isOneTapSave(): Boolean {
    val parameters = parameterTypes.map(CharSequence::toString)
    return !AccessFlags.STATIC.isSet(accessFlags) && !AccessFlags.ABSTRACT.isSet(accessFlags) && returnType == "V" &&
        parameters.size == 3 && parameters[1] == REPIN_ANIMATION &&
        parameters[0].startsWith("L") && parameters[2].startsWith("L") && implementation != null
}

private fun Instruction.makes(type: String): Boolean =
    opcode == Opcode.NEW_INSTANCE && ((this as ReferenceInstruction).reference as? TypeReference)?.type == type

private fun Instruction.isContextCheck(): Boolean {
    if (opcode != Opcode.INVOKE_STATIC || this !is FiveRegisterInstruction || registerCount != 1) return false
    val call = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return call.returnType == "Z" && call.parameters() == listOf("Landroid/content/Context;")
}

/**
 * Every call in Pinterest that makes a player for the save chime: MediaPlayer.create on a raw
 * resource whose id was read from the chime's R field by the instruction right before it. The R
 * field keeps its resource name in every build, while the classes around it are renamed.
 */
internal fun BytecodePatchContext.saveChimes(): List<SaveChime> {
    val found = mutableListOf<SaveChime>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        classDef.methods.forEach { method -> saveChimeIndexes(method).forEach { found += SaveChime(method, it) } }
    }
    return found
}

/** Where [method] makes a player for the save chime. */
internal fun saveChimeIndexes(method: Method): List<Int> {
    val body = method.instructions()
    return body.indices.filter { index ->
        index > 0 && body[index].isRawPlayerCall() && body[index - 1].readsSaveChimeInto((body[index] as FiveRegisterInstruction).registerD)
    }
}

/** True for an invoke-static of MediaPlayer.create(Context, int) on two plain registers. */
internal fun Instruction.isRawPlayerCall(): Boolean {
    if (opcode != Opcode.INVOKE_STATIC || this !is FiveRegisterInstruction || registerCount != 2) return false
    val call = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return call.definingClass == MEDIA_PLAYER && call.name == "create" && call.returnType == MEDIA_PLAYER &&
        call.parameters() == RAW_PLAYER_SHAPE
}

/** True for an sget of the save chime's int R field into [register]. */
private fun Instruction.readsSaveChimeInto(register: Int): Boolean {
    if (opcode != Opcode.SGET) return false
    val field = (this as ReferenceInstruction).reference as? FieldReference ?: return false
    return field.name == SAVE_CHIME && field.type == "I" && (this as OneRegisterInstruction).registerA == register
}
