// Based on bearinmindcat/morphe-patches (GPL-3.0), https://github.com/bearinmindcat/morphe-patches:
// patches/src/main/kotlin/org/ungoogled/patches/samsungkeyboard/sboard/VoiceInputPatch.kt,
// patches/src/main/kotlin/org/ungoogled/patches/samsungkeyboard/sboard/FrostedGlassPatch.kt.
// Modified for Heval's Morphe Patches on 2026-12-20: switches in Patch settings, own anchors and further
// patches added.

package app.template.patches.samsungkeyboard.look

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.samsungkeyboard.controls.SamsungKeyboardControlsCategory
import app.template.patches.samsungkeyboard.controls.samsungKeyboardControls
import app.template.patches.shared.Constants.COMPATIBILITY_SAMSUNG_KEYBOARD
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.hevalcontrols.filterThroughHevalHelper
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.IntEncodedValue
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element

private val log = java.util.logging.Logger.getLogger("SamsungKeyboard")

internal const val LOOK = "Lapp/template/extension/samsungkeyboard/look/Look;"
internal const val GLASS = "Lapp/template/extension/samsungkeyboard/look/Glass;"
private const val IME = "Landroid/inputmethodservice/InputMethodService;"
private const val APPEARANCE = SamsungKeyboardControlsCategory.APPEARANCE

/** The keyboard's background, an image view behind the toolbar, the keys and the navigation bar's area. */
internal const val BACKGROUND_VIEW = "layout_background"

/** The keyboard window's theme while Frosted glass is on: Android's input method theme, translucent. */
internal const val GLASS_WINDOW_STYLE = "KeyboardGlassWindow"

/** The title of "Turn on Show input method button on navigation bar?", the guide voice input opens instead. */
internal const val VOICE_GUIDE_TITLE = "honey_voice_guide_dialog_title"

/** Dark and Solid dark keyboards' background, and the toolbar and suggestion bar above them. */
internal val DARK_BACKGROUNDS = listOf("keyboard_background_dark", "keyboard_background_dark_solid", "rp_toolbar_background_color_dark")

/** Read by the key-press vibration: 1-255 plays a one-shot of that many ms; anything else is the phone's own click. */
internal const val VIBRATION_LENGTH_KEY = "custom_vibrate_duration_setting"
private const val KEY_VIBRATION_SWITCH = "SETTINGS_DEFAULT_SUPPORT_KEY_VIBRATE"

private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.method() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.register() = (this as OneRegisterInstruction).registerA
private fun Method.code() = implementation?.instructions?.toList().orEmpty()
private fun MutableMethod.sig() = "$definingClass->$name"

/** The registers an invoke passes, in order. */
private fun Instruction.arguments(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

private fun Document.elements(tag: String): List<Element> =
    getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }

private fun switch(id: String, name: String, description: String, category: String, restartRequired: Boolean) =
    HevalFeature(id = id, name = name, description = description, category = category, default = false, restartRequired = restartRequired)

private val glassWindowThemePatch = resourcePatch(
    description = "Adds a translucent input method window theme.",
) {
    execute {
        decode("res/values/styles.xml")
        document("res/values/styles.xml").use { xml ->
            xml.documentElement.appendChild(xml.createElement("style").apply {
                setAttribute("name", GLASS_WINDOW_STYLE)
                setAttribute("parent", "@android:style/Theme.DeviceDefault.InputMethod")
                appendChild(xml.createElement("item").apply {
                    setAttribute("name", "android:windowIsTranslucent")
                    textContent = "true"
                })
            })
        }
    }
}

@Suppress("unused")
val frostedGlassPatch = samsungKeyboardControls.featurePatch(
    switch(
        "samsungkeyboard.frosted_glass", "Frosted glass",
        "Makes the keyboard background see-through and blurred. No blur while power saving or Reduce transparency and blur is on.",
        APPEARANCE, restartRequired = true,
    ),
    description = "Makes the keyboard background see-through and blurred. Turn it on in Patch settings.",
    dependencies = setOf(glassWindowThemePatch),
) {
    val what = "Frosted glass"
    // 1. Glass finds the background view by its id.
    val background = resourceId(ResourceType.ID, BACKGROUND_VIEW)
    if (background <= 0) throw PatchException("$what: the keyboard has no view $BACKGROUND_VIEW")
    mutableClassDefBy(GLASS).methods.single { it.name == "backgroundId" }
        .addInstructionsChecked(0, "const v0, $background\nreturn v0")

    // 2. Before onCreate creates the window: the translucent theme (Android blurs only behind those).
    GlassServiceCreateFingerprint.method.addInstructionsChecked(0, "invoke-static/range { p0 .. p0 }, $GLASS->theme($IME)V")

    // 3. Each time the keyboard works out its area, Glass sets the window's blur up. At the start: R8 reuses the
    //    parameter registers later in the method.
    KeyboardServiceInsetsFingerprint.method.addInstructionsChecked(0, "invoke-static/range { p0 .. p0 }, $GLASS->shown($IME)V")
    log.info("$what: theme in onCreate, blur set up in onComputeInsets, background 0x${background.toString(16)}")
}

@Suppress("unused")
val fasterBackspacePatch = samsungKeyboardControls.featurePatch(
    switch(
        "samsungkeyboard.faster_backspace", "Faster backspace",
        "Backspace deletes twice as fast at every speed.",
        SamsungKeyboardControlsCategory.TYPING, restartRequired = false,
    ),
    description = "Backspace deletes twice as fast. Turn it on in Patch settings.",
) {
    // Slow / Normal / Fast repeat every 140 / 100 / 60 ms (halved while the key keeps repeating); every answer goes
    // through Look.backspaceInterval, which halves it again while the switch is on.
    val reader = BackspaceIntervalFingerprint.method
    val helper = ImmutableMethodReference(LOOK, "backspaceInterval", listOf("I"), "I")
    val returns = reader.code().withIndex().filter { it.value.opcode == Opcode.RETURN }
    if (returns.isEmpty()) throw PatchException("Faster backspace: ${reader.sig()} has no int return")
    for ((index, ins) in returns.reversed()) reader.filterThroughHevalHelper(index, ins.register(), helper)
    log.info("Faster backspace: ${reader.sig()}, ${returns.size} returns")
}

@Suppress("unused")
val biggerSizeRangePatch = samsungKeyboardControls.featurePatch(
    switch(
        "samsungkeyboard.bigger_size_range", "Bigger size range",
        "Lets the keyboard be resized smaller and taller.",
        APPEARANCE, restartRequired = true,
    ),
    description = "Lets the keyboard be resized smaller and taller. Turn it on in Patch settings.",
) {
    val what = "Bigger size range"
    // Each table is {smallest, default, largest} as a fraction of the device's base size; every reader (the resize
    // handles, the check that resets a size out of range, the restore) asks the tables' one "table for size type N".
    val tables = mutableClassDefBy(SizeTablesFingerprint.method.definingClass)
    val getters = tables.methods.filter {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null && it.returnType == "[F" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("I")
    }
    val getter = getters.singleOrNull() ?: throw PatchException("$what: expected one (I)[F getter in ${tables.type}, found ${getters.size}")
    // Only the named tables are filtered: each is `invoke-virtual {p0}` of the class's ()[F table getter, move-result-object,
    // return-object. The fallback for an unknown type builds {0, 1, 2} in place and reuses p1 for it; it stays as it is.
    val type = getter.implementation!!.registerCount - 1
    val code = getter.code()
    val returns = code.withIndex().filter { (index, ins) ->
        val read = code.getOrNull(index - 2)?.method()
        ins.opcode == Opcode.RETURN_OBJECT && code.getOrNull(index - 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
            code[index - 1].register() == ins.register() && code[index - 2].opcode == Opcode.INVOKE_VIRTUAL &&
            read != null && read.definingClass == tables.type && read.returnType == "[F" && read.parameterTypes.isEmpty()
    }
    if (returns.size < 15) throw PatchException("$what: only ${returns.size} named tables returned by ${getter.sig()}")
    // The size type must still be in p1 at those returns: a write to p1 may only sit in straight code that ends in a return
    // which is not filtered (no branch between the write and that return, so it cannot reach a filtered one).
    val filtered = returns.map { it.index }.toSet()
    val branches = setOf(
        Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32, Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.IF_EQ, Opcode.IF_NE,
        Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE, Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ,
        Opcode.IF_GTZ, Opcode.IF_LEZ,
    )
    for ((w, ins) in code.withIndex()) {
        val a = (ins as? OneRegisterInstruction)?.registerA ?: continue
        if (!((ins.opcode.setsRegister() && a == type) || (ins.opcode.setsWideRegister() && a + 1 == type))) continue
        val end = (w + 1 until code.size).firstOrNull { code[it].opcode == Opcode.RETURN_OBJECT || code[it].opcode in branches }
        if (end == null || code[end].opcode != Opcode.RETURN_OBJECT || end in filtered) {
            throw PatchException("$what: ${getter.sig()} overwrites its size type (p1) at $w before a filtered table")
        }
    }
    for ((index, ins) in returns.reversed()) {
        val r = ins.register()
        getter.addInstructionsAtControlFlowLabelChecked(
            index,
            "invoke-static { p1, v$r }, $LOOK->sizeRange(I[F)[F\nmove-result-object v$r",
        )
    }
    log.info("$what: ${getter.sig()}, ${returns.size} tables")
}

@Suppress("unused")
val fasterSuggestionsPatch = samsungKeyboardControls.featurePatch(
    switch(
        "samsungkeyboard.faster_suggestions", "Faster suggestion animations",
        "Halves the suggestion bar's animation time.",
        APPEARANCE, restartRequired = true,
    ),
    description = "Halves the suggestion bar's animation time. Turn it on in Patch settings.",
) {
    val what = "Faster suggestion animations"
    // The feature table reads the speed class once (so a change needs a restart); the answer goes through
    // Look.suggestionSpeed before it is stored.
    val clinit = SuggestionSpeedFingerprint.method
    val code = clinit.code()
    val keys = code.indices.filter { code[it].string() == CANDIDATE_DURATION_KEY }
    if (keys.size != 1) throw PatchException("$what: expected one \"$CANDIDATE_DURATION_KEY\" in ${clinit.sig()}, found ${keys.size}")
    val key = keys.single()
    val keyRegister = code[key].register()
    val read = (key + 1..minOf(key + 4, code.size - 2)).firstOrNull {
        val ref = code[it].method()
        ref != null && ref.returnType == "Ljava/lang/String;" && keyRegister in code[it].arguments()
    } ?: throw PatchException("$what: \"$CANDIDATE_DURATION_KEY\" is not read in ${clinit.sig()}")
    val result = code[read + 1]
    if (result.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("$what: the read in ${clinit.sig()} keeps no result")
    val r = result.register()
    clinit.addInstructionsAtControlFlowLabelChecked(
        read + 2,
        "invoke-static/range { v$r .. v$r }, $LOOK->suggestionSpeed(Ljava/lang/String;)Ljava/lang/String;\nmove-result-object v$r",
    )
    log.info("$what: ${clinit.sig()} reads the speed class through Look")
}

private const val LAZY = "Lkotlin/Lazy;"

/**
 * One UI's voice input (space bar touch and hold) asks to turn on the keyboard button on the navigation bar and stops
 * there while that button is off. The guide decides with one check, "is the navigation bar's keyboard button on?", read
 * from the system settings the guide holds (a lazy field of the guide's class). Every such read goes through
 * Look.navigationButtonOn. Off One UI the button setting doesn't exist and reads as on already.
 */
@Suppress("unused")
val voiceInputWithoutNavButtonPatch = samsungKeyboardControls.featurePatch(
    switch(
        "samsungkeyboard.voice_without_nav_button", "Voice input without navigation bar button",
        "Starts voice input without asking for the keyboard button on the navigation bar.",
        SamsungKeyboardControlsCategory.TYPING, restartRequired = false,
    ),
    description = "Starts voice input without asking for the keyboard button on the navigation bar. Turn it on in Patch settings.",
) {
    val what = "Voice input without navigation bar button"
    val sites = voiceGuideChecks()
    if (sites.isEmpty()) throw PatchException("$what: the voice input guide's navigation bar button check was not found")
    val helper = ImmutableMethodReference(LOOK, "navigationButtonOn", listOf("Z"), "Z")
    for ((method, checks) in sites) {
        for ((index, register) in checks.sortedByDescending { it.first }) method.filterThroughHevalHelper(index, register, helper)
    }
    log.info("$what: ${sites.sumOf { it.second.size }} checks in ${sites.map { it.first.sig() }}")
}

/** Each read of the guide's system settings check: the methods and (index after the result, result register) pairs. */
private fun BytecodePatchContext.voiceGuideChecks(): List<Pair<MutableMethod, List<Pair<Int, Int>>>> {
    val what = "Voice input without navigation bar button"
    val title = resourceId(ResourceType.STRING, VOICE_GUIDE_TITLE).toInt()
    if (title <= 0) throw PatchException("$what: the keyboard has no string $VOICE_GUIDE_TITLE")

    // Some builds read resource ids from a (renamed) R class instead of a constant.
    val titleFields = mutableSetOf<String>()
    val dialogs = mutableListOf<Method>()
    classDefForEach { c ->
        c.staticFields.forEach { f ->
            if (f.type == "I" && (f.initialValue as? IntEncodedValue)?.value == title) titleFields += "${c.type}->${f.name}:I"
        }
    }
    val constants = setOf(Opcode.CONST, Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST_HIGH16)
    fun Instruction.isTitle() = (opcode in constants && (this as NarrowLiteralInstruction).narrowLiteral == title) ||
        (opcode == Opcode.SGET && ((this as ReferenceInstruction).reference as FieldReference).toString() in titleFields)

    // The guide: the class whose ()V dialog method shows that title.
    classDefForEach { c ->
        c.methods.filterTo(dialogs) { m -> m.returnType == "V" && m.parameterTypes.isEmpty() && m.code().any { it.isTitle() } }
    }
    val guide = dialogs.map { it.definingClass }.distinct().singleOrNull()
        ?: throw PatchException("$what: expected one class showing the voice input guide, found ${dialogs.map { it.definingClass }.distinct()}")
    val dialogKeys = dialogs.map { "${it.definingClass}->${it.name}" }.toSet()
    val lazies = classDefBy(guide).fields.filter { it.type == LAZY }.map { "$guide->${it.name}:$LAZY" }.toSet()
    if (lazies.isEmpty()) throw PatchException("$what: the voice input guide $guide holds no lazy fields")

    fun Instruction.readsLazy() = opcode == Opcode.IGET_OBJECT && ((this as ReferenceInstruction).reference as FieldReference).toString() in lazies

    // iget-object (the guide's Lazy), Lazy.getValue, move-result-object, check-casts, a ()Z call on it, move-result.
    val readers = mutableListOf<Pair<String, Method>>()
    classDefForEach { c ->
        c.methods.filter { m -> "${m.definingClass}->${m.name}" !in dialogKeys && m.code().any { it.readsLazy() } }
            .forEach { readers += c.type to it }
    }
    val found = mutableListOf<Pair<MutableMethod, List<Pair<Int, Int>>>>()
    for ((type, reader) in readers) {
        val code = reader.code()
        val checks = mutableListOf<Pair<Int, Int>>()
        for (index in code.indices) {
            if (!code[index].readsLazy()) continue
            var at = index + 1
            val get = code.getOrNull(at)?.method()
            if (get == null || get.definingClass != LAZY || get.name != "getValue") continue
            val value = code.getOrNull(++at)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }?.register() ?: continue
            at++
            while (code.getOrNull(at)?.opcode == Opcode.CHECK_CAST) at++
            val check = code.getOrNull(at) ?: continue
            val ref = check.method() ?: continue
            if (check.opcode !in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_INTERFACE) || ref.parameterTypes.isNotEmpty() ||
                ref.returnType != "Z" || check.arguments() != listOf(value)
            ) continue
            val result = code.getOrNull(at + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT } ?: continue
            checks += (at + 2) to result.register()
        }
        if (checks.isEmpty()) continue
        val mutable = mutableClassDefBy(type).methods.single {
            it.name == reader.name && it.returnType == reader.returnType &&
                it.parameterTypes.map(CharSequence::toString) == reader.parameterTypes.map(CharSequence::toString)
        }
        found += mutable to checks
    }
    return found
}

@Suppress("unused")
val pureBlackThemePatch = resourcePatch(
    name = "Pure black theme",
    description = "Makes the Dark and Solid dark themes pure black.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SAMSUNG_KEYBOARD)

    execute {
        decode("res/values/colors.xml")
        document("res/values/colors.xml").use { xml ->
            val colours = xml.elements("color").filter { it.getAttribute("name") in DARK_BACKGROUNDS }
            if (colours.size != DARK_BACKGROUNDS.size) {
                throw PatchException("Pure black theme: dark theme colours not found, only ${colours.map { it.getAttribute("name") }}")
            }
            colours.forEach { it.textContent = "#ff000000" }
        }
    }
}

@Suppress("unused")
val keyVibrationLengthPatch = resourcePatch(
    name = "Key vibration length",
    description = "Adds a key vibration length slider to Touch feedback. Non-Samsung phones also need Restore key vibration.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SAMSUNG_KEYBOARD)

    execute {
        // The texts sit in the preference itself: decoding strings.xml would turn its float items into strings.
        document("res/xml/settings_key_tap_feedback.xml").use { xml ->
            val vibration = xml.elements("*").singleOrNull { it.getAttribute("android:key") == KEY_VIBRATION_SWITCH }
                ?: throw PatchException("Key vibration length: Touch feedback has no $KEY_VIBRATION_SWITCH switch")
            // An int preference, as the keyboard stores this value (0: the phone's own click; 1-60 ms one-shot).
            val slider = xml.createElement("androidx.preference.SeekBarPreference").apply {
                setAttribute("android:key", VIBRATION_LENGTH_KEY)
                setAttribute("android:title", "Vibration length")
                setAttribute("android:summary", "All the way left: the phone's own key vibration.")
                setAttribute("android:persistent", "true")
                setAttribute("android:defaultValue", "0")
                setAttribute("android:max", "60")
            }
            vibration.parentNode.insertBefore(slider, vibration.nextSibling)
        }
    }
}
