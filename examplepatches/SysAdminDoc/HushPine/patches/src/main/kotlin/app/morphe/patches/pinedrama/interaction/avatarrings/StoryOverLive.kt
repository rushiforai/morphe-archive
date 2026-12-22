/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.interaction.avatarrings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.util.addInstruction
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val STORY_OVER_LIVE_PATCH = "Remove avatar rings"
private const val STORY_OVER_LIVE = "Lapp/morphe/extension/pinedrama/feed/StoryOverLive;"

/**
 * The tap on the picture at the top of a creator's profile (#233), a static `(listener, View)V`
 * in one of R8's merged click listener classes (ACListenerS47S0100000_13.onClick$80 on PineDrama
 * 48.2.3). It logs "click_head", then asks the picture's avatar view for its map of what it shows
 * and opens the LIVE when that holds LIVE (the "c68718.d0" jump token), before it ever looks for
 * a story.
 */
internal object ProfileAvatarClickFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("click_head", "c68718.d0"),
    custom = { method, _ -> storyOverLiveSite(method) != null },
)

/** Where the hook goes: the LIVE key's load, and the map and scratch registers it uses. */
internal data class StoryOverLiveSite(val index: Int, val map: Int, val scratch: Int, val view: Int)

/**
 * The `sget-object LIVE` that the LIVE check's `Map.containsKey` takes, in a static method whose
 * last parameter is the tapped View, on the map that `getCurrentActiveBusiness` handed back.
 * Null when the method isn't that shape, when the View's register is written before the check,
 * or when the map or scratch register is too high for the hook's plain invoke.
 */
internal fun storyOverLiveSite(method: Method): StoryOverLiveSite? {
    if (!AccessFlags.STATIC.isSet(method.accessFlags)) return null
    if (method.parameterTypes.lastOrNull()?.toString() != "Landroid/view/View;") return null
    val implementation = method.implementation ?: return null
    val code = implementation.instructions.toList()
    val view = implementation.registerCount - 1
    for (index in 0 until code.size - 1) {
        val load = code[index]
        if (load.opcode != Opcode.SGET_OBJECT) continue
        val key = load.getReference<FieldReference>() ?: continue
        if (key.name != "LIVE" || key.type != key.definingClass) continue
        val check = code[index + 1]
        val contains = check.getReference<MethodReference>() ?: continue
        if (check.opcode != Opcode.INVOKE_INTERFACE || contains.definingClass != "Ljava/util/Map;" ||
            contains.name != "containsKey"
        ) {
            continue
        }
        val call = check as FiveRegisterInstruction
        val scratch = (load as OneRegisterInstruction).registerA
        if (call.registerCount != 2 || call.registerD != scratch || call.registerC == scratch) continue
        if (!readsBusinessInto(code, index, call.registerC)) continue
        if (code.take(index).any { it.writes(view) }) return null
        if (call.registerC > 15 || scratch > 15) return null
        return StoryOverLiveSite(index, call.registerC, scratch, view)
    }
    return null
}

/**
 * Whether the map register last came from a no-argument `getCurrentActiveBusiness()` returning a
 * Map. On TikTok that was AvatarComponentView's; PineDrama 48.2.3 renames the view (X.0Lh6), so
 * the call is matched by its name and shape on any class.
 */
private fun readsBusinessInto(code: List<Instruction>, before: Int, map: Int): Boolean {
    for (index in before - 1 downTo 1) {
        val instruction = code[index]
        if (!instruction.writes(map)) continue
        if (instruction.opcode != Opcode.MOVE_RESULT_OBJECT) return false
        val call = code[index - 1].getReference<MethodReference>() ?: return false
        return call.name == "getCurrentActiveBusiness" && call.parameterTypes.isEmpty() &&
            call.returnType == "Ljava/util/Map;"
    }
    return false
}

private fun Instruction.writes(register: Int) = opcode.setsRegister() &&
    (this as? OneRegisterInstruction)?.registerA.let {
        it == register || (opcode.setsWideRegister() && it == register - 1)
    }

/**
 * Hooks the profile picture's tap, [ProfileAvatarClickFingerprint]'s method, for the Story first
 * switch (#233), and turns on its row. TikTok's Inbox chat picture hook isn't here: PineDrama
 * 48.2.3 has no Inbox chat row with a LIVE jump (no "c71313.d0", "dm_head" or
 * NewChatListSingleChatVH).
 */
internal fun MutableMethod.hookStoryOverLive() {
    openStoryBeforeLive()
    SettingsStatusLoadFingerprint.method.addInstruction(
        0,
        "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableStoryOverLive()V",
    )
}

/**
 * Asks StoryOverLive ahead of the LIVE check, with the map and the tapped View. A yes means the
 * Story opened and the tap returns; a no runs PineDrama's own check from the LIVE key's load on.
 * The scratch register is the one that load writes next, so nothing live is overwritten.
 */
internal fun MutableMethod.openStoryBeforeLive() {
    val site = storyOverLiveSite(this)
        ?: throw PatchException("$STORY_OVER_LIVE_PATCH: the profile picture's LIVE check is gone.")
    addInstructionsWithLabels(
        site.index,
        """
            move-object/from16 v${site.scratch}, v${site.view}
            invoke-static { v${site.map}, v${site.scratch} }, $STORY_OVER_LIVE->openStory(Ljava/util/Map;Landroid/view/View;)Z
            move-result v${site.scratch}
            if-eqz v${site.scratch}, :stock
            return-void
        """,
        ExternalLabel("stock", getInstruction(site.index)),
    )
}
