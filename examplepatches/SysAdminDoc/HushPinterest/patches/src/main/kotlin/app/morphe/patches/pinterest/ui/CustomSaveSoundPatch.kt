/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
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
import com.android.tools.smali.dexlib2.iface.reference.StringReference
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

/** The resource name of the sound Pinterest plays as a Save button is tapped. */
internal const val SAVE_TAP = "button_click_5"

internal const val SAVE_TAP_SOUND_HOOK = "$UI_HOOKS->saveTapSound(Landroid/content/Context;I)$MEDIA_PLAYER"

internal const val BOARD_PICK_SOUND_HOOK = "$UI_HOOKS->boardPickSound(ILandroid/content/Context;)V"

internal const val SAVE_PICKER_HOOK = "$UI_HOOKS->savePickerOpening()V"

/**
 * The extra a Save to sheet reads to learn whether a pin page's own Save button opened it. Only the
 * sheets a save opens read it into a field of their own.
 */
internal const val CLOSEUP_SOURCE = "com.pinterest.EXTRA_CLOSEUP_TOPLEVEL_SOURCE"

/**
 * An EventBus subscriber, a name Pinterest keeps since the bus finds it by name. The pin pages'
 * save event plays the chime there as Save is tapped, before the save lands.
 */
internal const val EVENT_SUBSCRIBER = "onEventMainThread"

/** What a pin's own Save button hands the save it starts, a class whose name Pinterest keeps. */
internal const val REPIN_ANIMATION = "Lcom/pinterest/feature/pin/animation/RepinAnimationData;"

/**
 * What Pinterest's helper for the sound on a save into a board takes: whether to play, the view, a
 * context. The patch calls it the click helper, though in 14.45.0 the sound it posts is the chime.
 */
internal val CLICK_HELPER_SHAPE = listOf("Z", "Landroid/view/View;", "Landroid/content/Context;")

/**
 * One player for a save's sound: the [method], where in it MediaPlayer.create is called, and the
 * [sound]'s resource name. A [tap] sound plays as Save is tapped, before the save has landed: the
 * tap sound, or the chime a pin page's save event plays. The chime anywhere else plays as the save
 * lands or a board is picked.
 */
internal data class SaveChime(val method: Method, val index: Int, val sound: String = SAVE_CHIME) {
    val tap: Boolean get() = sound == SAVE_TAP || method.name == EVENT_SUBSCRIBER
}

/**
 * Where Pinterest's sound for a save into a board asks whether sound may play: the [helper], the
 * [index] of the move-result holding the answer in [allowed], and the [context] register it asked with.
 */
internal data class BoardSaveClick(val helper: Method, val index: Int, val allowed: Int, val context: Int)

@Suppress("unused")
val customSaveSoundPatch = patch(
    name = PATCH,
    description = "Plays a sound file you pick on your phone when you save a pin, in place of Pinterest's chime, " +
        "and for a one-tap save on a board tab, where Pinterest plays no chime. A second sound for saves into a board " +
        "and the volume are optional, and the sounds follow your media or notification volume, whichever you " +
        "pick. Each save plays one sound. A switch of its own, No tap sound when saving, turns off the soft tap you " +
        "hear on Save and on the boards you pick. " +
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
        requireStatusMethod("silentSaveTaps")
        requireHook("saveSound", RAW_PLAYER_SHAPE, MEDIA_PLAYER)
        requireHook("boardSaveSound", listOf("I", "Landroid/content/Context;"), "I")
        requireHook("quickSaveSound", listOf("I"), "V")
        requireHook("saveTapSound", RAW_PLAYER_SHAPE, MEDIA_PLAYER)
        requireHook("boardPickSound", listOf("I", "Landroid/content/Context;"), "V")
        requireHook("savePickerOpening", listOf(), "V")
        requireHook("boardTabSaveSound", listOf("I"), "V")
        requireHook("saveButton", listOf("Landroid/view/View;"), "V", SILENT_SAVES)
        requireHook("sheet", listOf("Landroid/view/View;"), "V", SILENT_SAVES)
        val chimes = saveChimes()
        if (chimes.none { it.sound == SAVE_CHIME }) throw PatchException("$PATCH: this Pinterest build makes no player for its save chime")
        // Each player goes to a hook, which takes the same registers in the same order and answers
        // a player, so the move-result after it stays right. A sound at the tap goes to the tap hook,
        // which holds the save's sound for when the save lands, so one save sounds once (#63). A
        // method's later calls go first, so the earlier indexes still point where they were found.
        chimes.groupBy { it.method }.forEach { (method, sites) ->
            val target = mutable(method)
            sites.sortedByDescending { it.index }.forEach { site ->
                target.instructions().getOrNull(site.index)?.takeIf { it.isRawPlayerCall() } ?: throw PatchException(
                    "$PATCH: ${method.definingClass}->${method.name} doesn't make its player where it was found",
                )
                target.sendToStandIn(site.index, if (site.tap) SAVE_TAP_SOUND_HOOK else SAVE_SOUND_HOOK)
            }
        }
        // A save into a board you pick on a Save to sheet posts the chime through a helper of its
        // own (#48). The helper's answer to whether sound may play goes through the extension, which
        // plays the board sound and answers no, so Pinterest's chime stays quiet.
        var boardSave: BoardSaveClick? = null
        optionalTarget(PATCH, "the sound for a save into a board") {
            val click = boardSaveClick(chimes.filter { it.sound == SAVE_CHIME && !it.tap })
            mutable(click.helper).addInstructionsAtControlFlowLabel(click.index + 1, """
                invoke-static { v${click.allowed}, v${click.context} }, $BOARD_SAVE_SOUND_HOOK
                move-result v${click.allowed}
            """)
            boardSave = click
            enableCapability("boardSaveSound")
        }
        // Pinterest chimes at the board pick only when a pin page's own Save button opened the Save
        // to sheet, so a long press slid onto Save or the Save under a pin on the grid sounded at
        // the tap, before any board was picked (#63). Each Save to sheet tells the extension it's
        // opening, which holds the tapped save's sound, and the chime helper's start hands it
        // Pinterest's sound setting and the context, where the held sound plays on the pick.
        boardSave?.let { click ->
            optionalTarget(PATCH, "the sound at the board pick") {
                val setting = soundSetting(click)
                val implementation = click.helper.implementation ?: throw PatchException("$PATCH: the chime helper has no code")
                if (implementation.registerCount <= CLICK_HELPER_SHAPE.size) {
                    throw PatchException("$PATCH: the chime helper has no register of its own to ask with")
                }
                // The context is the helper's last parameter, so it sits in its last register.
                val context = implementation.registerCount - 1
                if (context > 15) throw PatchException("$PATCH: the chime helper's context doesn't fit a short call")
                val pickers = savePickers()
                mutable(click.helper).addInstructions(0, """
                    invoke-static {}, $setting
                    move-result v0
                    invoke-static { v0, v$context }, $BOARD_PICK_SOUND_HOOK
                """)
                pickers.forEach { picker -> mutable(picker).addInstructions(0, "invoke-static {}, $SAVE_PICKER_HOOK") }
            }
        }
        // A pin on a board tab saves into that board with one tap on its Save button, and Pinterest
        // plays no sound for that, so there was nothing to swap (#48). As the save starts, the
        // extension gets Pinterest's own sound setting, the one its helper asks first, and holds the
        // board sound for the board pick, or plays it a moment later when no Save to sheet opens.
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
        // A board tab's Save button and a board picked on a Save to sheet click only because Android
        // clicks for every tapped view (#67). The extension turns that off before the tap, and plays
        // the picked sound for a board tab's save, which never passes the one-tap save above.
        boardSave?.let { click ->
            var silent = false
            optionalTarget(PATCH, "the taps without a sound") {
                val setting = soundSetting(click)
                installSilentSaves(PATCH, silentSaveTargets(PATCH), setting)
                silent = true
                enableCapability("silentSaveTaps")
            }
            // The grid Save to sheet is a fragment of its own, which some builds don't have.
            if (silent) optionalTarget(PATCH, "the taps on the grid Save to sheet") { silenceSheet(boardPickerViewCreated(PATCH)) }
        }
        enableCapability("saveSound")
        enableStatus("customSaveSound")
    }
}

private val WIDE = setOf("J", "D")

/** Throws unless [owner] has a public static [name] that takes [parameters] and answers [returns]. */
private fun requireHook(name: String, parameters: List<String>, returns: String, owner: String = UI_HOOKS) {
    mutableClassDefBy(owner).methods.singleOrNull { method ->
        method.name == name && method.parameterTypes.map(CharSequence::toString) == parameters &&
            method.returnType == returns &&
            AccessFlags.PUBLIC.isSet(method.accessFlags) && AccessFlags.STATIC.isSet(method.accessFlags)
    } ?: throw PatchException("$owner has no $name(${parameters.joinToString("")})$returns")
}

/**
 * Pinterest's sound for a pin saved into a board. The runnable whose run() makes a player for the
 * save chime plays it, and its helper is the one static method shaped like [CLICK_HELPER_SHAPE] that
 * posts a new one. In 14.45.0 every caller of that helper is a save into a board: a board, Profile
 * or a suggested name on the list Save to sheet, a board on the grid one, a section, and a board or
 * section made while saving.
 */
internal fun boardSaveClick(chimes: List<SaveChime>): BoardSaveClick {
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
internal fun soundSetting(click: BoardSaveClick): MethodReference {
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
internal fun oneTapSave(): Method {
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

/**
 * Where each Save to sheet starts: the onCreate(Bundle) of every fragment that reads [CLOSEUP_SOURCE]
 * into a boolean field of its own. In 14.46.0 that's the board list, a new section and a new board
 * made while saving.
 */
internal fun savePickers(): List<Method> {
    val found = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        if (classDef.methods.none { it.readsCloseupSourceInto(classDef.type) }) return@classDefForEach
        classDef.methods.singleOrNull { it.isFragmentStart() }?.let(found::add)
    }
    if (found.isEmpty()) throw PatchException("$PATCH: no Save to sheet starts in this build")
    return found
}

internal fun Method.isFragmentStart(): Boolean =
    name == "onCreate" && returnType == "V" && !AccessFlags.STATIC.isSet(accessFlags) &&
        parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;") && implementation != null

/** True when [CLOSEUP_SOURCE] is loaded and, a few instructions on, a boolean field of [owner] is written. */
internal fun Method.readsCloseupSourceInto(owner: String): Boolean {
    val body = instructions()
    return body.indices.any { index ->
        val loaded = (body[index] as? ReferenceInstruction)?.reference as? StringReference
        loaded?.string == CLOSEUP_SOURCE && body.subList(index + 1, minOf(body.size, index + 12)).any { instruction ->
            instruction.opcode == Opcode.IPUT_BOOLEAN &&
                ((instruction as ReferenceInstruction).reference as? FieldReference)?.definingClass == owner
        }
    }
}

private fun Instruction.makes(type: String): Boolean =
    opcode == Opcode.NEW_INSTANCE && ((this as ReferenceInstruction).reference as? TypeReference)?.type == type

private fun Instruction.isContextCheck(): Boolean {
    if (opcode != Opcode.INVOKE_STATIC || this !is FiveRegisterInstruction || registerCount != 1) return false
    val call = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return call.returnType == "Z" && call.parameters() == listOf("Landroid/content/Context;")
}

/**
 * Every call in Pinterest that makes a player for a save's sound, the chime or the tap sound:
 * MediaPlayer.create on a raw resource whose id was read from that sound's R field by the
 * instruction right before it. The R fields keep their resource names in every build, while the
 * classes around them are renamed.
 */
internal fun saveChimes(): List<SaveChime> {
    val found = mutableListOf<SaveChime>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        classDef.methods.forEach { method -> saveSoundSites(method).forEach { (index, sound) -> found += SaveChime(method, index, sound) } }
    }
    return found
}

/** Where [method] makes a player for a save's sound, with that sound's resource name. */
internal fun saveSoundSites(method: Method): List<Pair<Int, String>> {
    val body = method.instructions()
    return body.indices.mapNotNull { index ->
        if (index == 0 || !body[index].isRawPlayerCall()) return@mapNotNull null
        val sound = body[index - 1].savedSoundReadInto((body[index] as FiveRegisterInstruction).registerD) ?: return@mapNotNull null
        index to sound
    }
}

/** True for an invoke-static of MediaPlayer.create(Context, int) on two plain registers. */
internal fun Instruction.isRawPlayerCall(): Boolean {
    if (opcode != Opcode.INVOKE_STATIC || this !is FiveRegisterInstruction || registerCount != 2) return false
    val call = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return call.definingClass == MEDIA_PLAYER && call.name == "create" && call.returnType == MEDIA_PLAYER &&
        call.parameters() == RAW_PLAYER_SHAPE
}

/** The save chime's or the tap sound's resource name, for an sget of its int R field into [register]. */
private fun Instruction.savedSoundReadInto(register: Int): String? {
    if (opcode != Opcode.SGET) return null
    val field = (this as ReferenceInstruction).reference as? FieldReference ?: return null
    if (field.type != "I" || (this as OneRegisterInstruction).registerA != register) return null
    return field.name.takeIf { it == SAVE_CHIME || it == SAVE_TAP }
}
