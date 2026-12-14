package app.template.patches.shazam.layout

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_SHAZAM
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// SharedPreferences keys read by the checks below. They are stable even where R8 renames the
// classes, so each check is found by its key.

// The Library card use case reads it (and the card's close button writes it).
private const val UPSELL_DISMISSED_KEY = "my_shazam_am_upsell_dismissed"

// The preview offer check: when the full-screen offer was last shown, and how many previews were
// played since.
private const val PREVIEW_UPSELL_SHOWN_KEY = "preview_upsell_last_displayed_timestamp"
private const val PREVIEW_UPSELL_PRESSES_KEY = "preview_upsell_times_pressed_preview"

// The Apple Music Classical sheet check (set when the sheet is closed), and the tooltip that the
// song page shows once the sheet was closed.
private const val CLASSICAL_SHEET_DISMISSED_KEY = "apple_music_classical_upsell_dismissed_post_release"
private const val CLASSICAL_TOOLTIP_DISMISSED_KEY = "apple_music_classical_tooltip_dismissed"

private const val SHARED_PREFERENCES = "Landroid/content/SharedPreferences;"

private fun Instruction.stringOrNull() =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.methodOrNull() =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.isBooleanValueOf() =
    opcode == Opcode.INVOKE_STATIC &&
        methodOrNull()?.let { it.definingClass == "Ljava/lang/Boolean;" && it.name == "valueOf" } == true

private fun Instruction.isNewInstanceOf(type: String) =
    opcode == Opcode.NEW_INSTANCE && ((this as ReferenceInstruction).reference as TypeReference).type == type

private fun BytecodePatchContext.mutable(classDef: ClassDef, method: Method): MutableMethod =
    mutableClassDefBy(classDef).methods.single {
        it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
    }

/** The one site [find] returns among the classes that hold [key], or a PatchException naming [what]. */
private fun <T> BytecodePatchContext.singleSite(
    what: String,
    key: String,
    find: (ClassDef, Method, List<Instruction>) -> T?,
): Triple<ClassDef, Method, T> {
    val sites = classDefByStrings(key).flatMap { classDef ->
        classDef.methods.mapNotNull { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@mapNotNull null
            find(classDef, method, instructions)?.let { Triple(classDef, method, it) }
        }
    }
    return sites.singleOrNull()
        ?: throw PatchException("Hide promotions: expected one $what next to \"$key\", found ${sites.size}")
}

/**
 * Makes the Boolean.valueOf call at [index] box false. Every path of the check (eligible or not)
 * jumps to or falls into that call, so the inserted constant takes over its label and all of them
 * box false.
 */
private fun BytecodePatchContext.boxFalse(classDef: ClassDef, method: Method, index: Int) {
    val mutableMethod = mutable(classDef, method)
    val register = (mutableMethod.implementation!!.instructions[index] as FiveRegisterInstruction).registerC
    mutableMethod.addInstructionsAtControlFlowLabelChecked(index, "const/16 v$register, 0x0")
}

/**
 * A check that reads [key] with one SharedPreferences call and boxes its result at once: the
 * Boolean.valueOf that follows the key with no other string loaded in between.
 */
private fun BytecodePatchContext.boxFalseAfterKey(what: String, key: String) {
    val (classDef, method, index) = singleSite(what, key) { _, _, instructions ->
        val keyIndex = instructions.indexOfFirst { it.stringOrNull() == key }
        if (keyIndex < 0) return@singleSite null
        val box = (keyIndex + 1 until instructions.size).firstOrNull { instructions[it].isBooleanValueOf() }
            ?: return@singleSite null
        val between = instructions.subList(keyIndex + 1, box)
        val reads = between.count { it.methodOrNull()?.definingClass == SHARED_PREFERENCES }
        if (reads == 1 && between.none { it.stringOrNull() != null }) box else null
    }
    boxFalse(classDef, method, index)
}

/**
 * The Library tab asks one use case for the Apple Music card. It returns the card when Apple Music
 * is not connected and the card was not closed in the last 365 days, otherwise null. Both callers
 * (the Recent Shazams row and its item provider) already handle null by putting the latest Shazam
 * first, as after the card's close button. The use case now returns null where it would build the
 * card.
 */
private fun BytecodePatchContext.hideLibraryCard() {
    val cardType = AppleMusicUpsellCardItemToStringFingerprint.classDef.type
    val (classDef, method, index) = singleSite("method building $cardType", UPSELL_DISMISSED_KEY) { _, _, instructions ->
        instructions.indexOfFirst { it.isNewInstanceOf(cardType) }.takeIf { it >= 0 }
    }
    if (!method.returnType.startsWith("L")) {
        throw PatchException("Hide promotions: the method building $cardType returns ${method.returnType}, not an object")
    }

    val mutableMethod = mutable(classDef, method)
    // The new-instance register is free at this point: it is about to receive the card.
    val register = (mutableMethod.implementation!!.instructions[index] as OneRegisterInstruction).registerA
    mutableMethod.addInstructionsAtControlFlowLabelChecked(
        index,
        """
            const/16 v$register, 0x0
            return-object v$register
        """.trimIndent(),
    )
}

/**
 * Playing previews opens a full-screen Apple Music offer ("Get up to 1 month of music free"). The
 * request goes through one eligibility check (not connected to Apple Music, never shown or shown
 * over a year ago with enough previews played since) that ends in Boolean.valueOf(eligible), after
 * the preview count is read. That value is now always false, so the offer screen is never opened.
 */
private fun BytecodePatchContext.hidePreviewOffer() {
    val (classDef, method, index) = singleSite("preview offer check", PREVIEW_UPSELL_SHOWN_KEY) { _, _, instructions ->
        if (instructions.none { it.stringOrNull() == PREVIEW_UPSELL_PRESSES_KEY }) return@singleSite null
        val countRead = instructions.indexOfFirst {
            it.methodOrNull()?.let { m -> m.definingClass == SHARED_PREFERENCES && m.name == "getInt" } == true
        }
        if (countRead < 0) return@singleSite null
        val boxes = (countRead + 1 until instructions.size).filter { instructions[it].isBooleanValueOf() }
        boxes.singleOrNull() ?: throw PatchException(
            "Hide promotions: expected one Boolean.valueOf after the preview count, found ${boxes.size}",
        )
    }
    boxFalse(classDef, method, index)
}

/**
 * The "Open song in" sheet shows a "Get 1 month of Apple Music free" banner above the apps. Its
 * state object holds the banner, null when there is none (Apple Music connected), and every state
 * (copies included) goes through the one constructor, whose banner parameter is now set to null.
 */
private fun BytecodePatchContext.hideOpenInBanner() {
    val bannerType = AppleMusicUpsellUiModelToStringFingerprint.classDef.type
    val stateClass = StreamingProviderSelectorUiModelToStringFingerprint.classDef
    val constructors = mutableClassDefBy(stateClass).methods.filter {
        it.name == "<init>" && it.parameterTypes.any { type -> type.toString() == bannerType }
    }
    val constructor = constructors.singleOrNull() ?: throw PatchException(
        "Hide promotions: expected one ${stateClass.type} constructor taking $bannerType, found ${constructors.size}",
    )
    // p0 is this; long and double parameters take two registers.
    val parameterTypes = constructor.parameterTypes.map { it.toString() }
    val bannerIndex = parameterTypes.indexOf(bannerType)
    val register = 1 + parameterTypes.take(bannerIndex).sumOf { if (it == "J" || it == "D") 2 else 1 }
    constructor.addInstructionsChecked(0, "const/16 p$register, 0x0")
}

/**
 * Apple Music Classical: after a classical song is recognised, the song page opens a "Get Apple
 * Music Classical" sheet (and, once it is closed, a tooltip), and the home screen adds a card for
 * the app. The sheet and tooltip checks box false, and the home card source returns an empty list
 * where it would build the card.
 */
private fun BytecodePatchContext.hideClassicalPromotions() {
    boxFalseAfterKey("Apple Music Classical sheet check", CLASSICAL_SHEET_DISMISSED_KEY)
    boxFalseAfterKey("Apple Music Classical tooltip check", CLASSICAL_TOOLTIP_DISMISSED_KEY)

    val cardType = AppleMusicClassicalAnnouncementToStringFingerprint.classDef.type
    val sites = classDefForEachSites(cardType)
    val (classDef, method, index) = sites.singleOrNull() ?: throw PatchException(
        "Hide promotions: expected one method building $cardType, found ${sites.size}",
    )
    if (!method.returnType.startsWith("L")) {
        throw PatchException("Hide promotions: the method building $cardType returns ${method.returnType}, not an object")
    }
    val mutableMethod = mutable(classDef, method)
    // The new-instance register is free at this point: it is about to receive the card.
    val register = (mutableMethod.implementation!!.instructions[index] as OneRegisterInstruction).registerA
    mutableMethod.addInstructionsAtControlFlowLabelChecked(
        index,
        """
            invoke-static { }, Ljava/util/Collections;->emptyList()Ljava/util/List;
            move-result-object v$register
            return-object v$register
        """.trimIndent(),
    )
}

/** Every (class, method, index) that runs new-instance of [type], outside [type] itself. */
private fun BytecodePatchContext.classDefForEachSites(type: String): List<Triple<ClassDef, Method, Int>> {
    val sites = mutableListOf<Triple<ClassDef, Method, Int>>()
    classDefForEach { classDef ->
        if (classDef.type == type) return@classDefForEach
        classDef.methods.forEach { method ->
            val index = method.implementation?.instructions?.indexOfFirst { it.isNewInstanceOf(type) } ?: -1
            if (index >= 0) sites += Triple(classDef, method, index)
        }
    }
    return sites
}

@Suppress("unused")
val hidePromotionsPatch = bytecodePatch(
    name = "Hide promotions",
    description = "Hides the Apple Music and Apple Music Classical offers.",
) {
    compatibleWith(COMPATIBILITY_SHAZAM)

    execute {
        hideLibraryCard()
        hidePreviewOffer()
        hideOpenInBanner()
        hideClassicalPromotions()
    }
}
