package app.artur9010.patches.glovo.theme

import app.artur9010.patches.shared.Constants.COMPATIBILITY_GLOVO
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

/**
 * The runtime half of this patch: turns one packed Compose colour into its dark counterpart.
 */
private const val EXTENSION_CLASS = "Lapp/artur9010/extension/glovo/DarkColors;"

/** Compose `Color.Black` and `Color.White`, the only two neutral constants used directly by Glovo. */
private val ComposeNeutrals = setOf(0xFF000000L, 0xFFFFFFFFL)


/**
 * Minimum number of `long getX()` methods for a class to implement the design-system palette.
 *
 * In 2026.49.0 the interface and its three implementations have 609 each: the default palette
 * (`Lx97;`, where 124 tokens are `throw` stubs), the `CUSTOMER` theme (`Lds7;`) and the Prime
 * overlay (`Lvid;`). The themes read palette fields directly instead of calling its getters, so all
 * of them need the hook; none of them calls another getter, so colours are transformed only once.
 */
private const val MIN_TOKEN_GETTERS = 300

/**
 * Minimum number of transformed getters. The three implementations together hold about 1700 in
 * 2026.49.0, so a lower number means the shape of the palette changed.
 */
private const val MIN_PATCHED_GETTERS = 1000

/** Refuse to guess when more classes than this look like a palette. */
private const val MAX_PALETTE_CLASSES = 6

/**
 * Glovo's Compose design system resolves every colour through a palette object: a class of roughly
 * 600 `long getX()` getters, each one a field read. `Lur7;->a` exposes it through a composition
 * local, so every Compose screen and every BDUI renderer that uses design tokens ends up there.
 *
 * The patch wraps each getter with `DarkColors.of(color)`, which inverts neutrals (surfaces, text,
 * borders), keeps brand hues recognisable and leaves translucent overlays alone. Doing it at the
 * token getters means one hook instead of hundreds of call sites, and it survives the token
 * renaming that R8 performs on every release, because the palette is found by shape, not by name.
 *
 * Window background, status bar and popup colours are patched in the theme as well, so cold starts
 * and non-Compose dialogs do not flash white.
 *
 * This is an experiment, not a finished dark theme: Glovo has no dark theme of its own, so the
 * patch approximates one. It is off by default. Known limits, all documented in AGENTS.md:
 * - The map is drawn by MicroG-RE and stays light; letting the style through crashes its renderer.
 * - Images (the Discover header, illustrations) are not recoloured.
 * - A few on-brand tokens/constants can still land on a surface of the same colour.
 */
@Suppress("unused")
val darkModePatch = patch(
    name = "Dark mode (experimental)",
    description = "Experimental. Switches Glovo's Compose design system to a dark palette. Most " +
        "screens turn dark, but Glovo has no dark theme of its own: the map stays light, backend " +
        "images are not recoloured and some screens may still have unreadable elements. Off by " +
        "default.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GLOVO)

    extendWith("extensions/extension.mpe")

    execute {
        val palettes = collectPalettes()

        var patchedGetters = 0
        palettes.forEach { classDef ->
            val palette = mutableClassDefBy(classDef)
            palette.methods
                .filter { it.returnType == "J" && it.parameterTypes.isEmpty() }
                .forEach { method ->
                    val implementation = method.implementation ?: return@forEach

                    val returnIndex = implementation.instructions.indexOfLast {
                        it.opcode == Opcode.RETURN_WIDE
                    }
                    if (returnIndex < 0) return@forEach

                    // Getters that call another getter would be transformed twice, so only plain
                    // field reads are wrapped. Every theme in this release reads fields directly.
                    if (implementation.instructions.any { it.opcode.name.startsWith("INVOKE") }) {
                        return@forEach
                    }

                    val read = implementation.instructions.firstOrNull {
                        it.opcode == Opcode.IGET_WIDE || it.opcode == Opcode.SGET_WIDE
                    } as? ReferenceInstruction ?: return@forEach
                    val field = read.reference as? FieldReference ?: return@forEach

                    val register = (read as OneRegisterInstruction).registerA
                    method.addInstructions(
                        returnIndex,
                        """
                            invoke-static {v$register, v${register + 1}}, $EXTENSION_CLASS->of(J)J
                            move-result-wide v$register
                        """.trimIndent(),
                    )
                    patchedGetters++
                }
        }

        if (patchedGetters < MIN_PATCHED_GETTERS) {
            throw PatchException(
                "Only $patchedGetters colour getters were patched, expected at least " +
                    "$MIN_PATCHED_GETTERS. The app version is probably not supported.",
            )
        }

        println("Dark mode: transformed $patchedGetters colour getters in ${palettes.size} palette(s)")
        darkenMaterialPalette()
        darkenComposeNeutrals()
        darkenBackendColors()
        darkenColors()
        darkenDrawables()
        darkenWhiteBackgrounds()
        darkenTheme()
        forceLightSystemBars()
    }
}

/**
 * Finds the design-system palette classes by shape.
 *
 * They are the only classes with both a large number of `long` fields and a large number of
 * parameterless `long` getters. Method and field names are R8-renamed on every release, so nothing
 * here may depend on them.
 */
private fun isStatic(accessFlags: Int) = accessFlags and AccessFlags.STATIC.value != 0

private fun collectPalettes(): List<ClassDef> {
    val palettes = mutableListOf<ClassDef>()

    classDefForEach { classDef ->
        // Never touch the extension itself, whatever it happens to look like.
        if (classDef.type.startsWith("Lapp/artur9010/")) return@classDefForEach

        // Interfaces have abstract tokens, so they have no bodies to patch and match too. They are
        // harmless here: a class without instructions is skipped below.
        if (classDef.methods.count { it.returnType == "J" && it.parameterTypes.isEmpty() } < MIN_TOKEN_GETTERS) {
            return@classDefForEach
        }

        palettes += classDef
    }

    if (palettes.isEmpty()) {
        throw PatchException(
            "Could not find the design-system colour palette (a class with at least " +
                "$MIN_TOKEN_GETTERS long getters). The app version is probably not supported.",
        )
    }
    if (palettes.size > MAX_PALETTE_CLASSES) {
        throw PatchException(
            "Found ${palettes.size} classes that look like a colour palette " +
                "(${palettes.joinToString { it.type }}). The app version is probably not supported.",
        )
    }

    return palettes
}

/**
 * Glovo builds a Material 3 `ColorScheme` from a second palette, and that palette is not one of the
 * design-system token classes: it is a class of static `long` fields copied verbatim from another
 * palette in its static initialiser. Material's `MaterialTheme` takes `LocalContentColor` from it,
 * which is why Compose text drawn without an explicit colour (the profile header, checkout titles)
 * stayed black on the new dark background.
 *
 * The palette is identified by that exact shape: only static `long` fields, and a static
 * initialiser that does nothing but copy them.
 */
private fun darkenMaterialPalette() {
    val candidates = mutableListOf<ClassDef>()

    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/artur9010/")) return@classDefForEach

        val statics = classDef.fields.count { it.type == "J" && it.accessFlags.let(::isStatic) }
        if (statics < 30) return@classDefForEach
        if (classDef.fields.any { it.type == "J" && !isStatic(it.accessFlags) }) return@classDefForEach

        val clinit = classDef.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
        val opcodes = clinit.implementation?.instructions?.map { it.opcode } ?: return@classDefForEach
        val copyOnly = opcodes.all { opcode ->
            opcode == Opcode.SGET_WIDE || opcode == Opcode.SPUT_WIDE ||
                opcode == Opcode.MOVE_WIDE || opcode == Opcode.RETURN_VOID || opcode == Opcode.NOP
        }
        if (!copyOnly || Opcode.SGET_WIDE !in opcodes || Opcode.SPUT_WIDE !in opcodes) return@classDefForEach

        candidates += classDef
    }

    if (candidates.size != 1) {
        throw PatchException(
            "Expected exactly one Material colour palette, found ${candidates.map { it.type }}. " +
                "The app version is probably not supported.",
        )
    }

    val palette = mutableClassDefBy(candidates.single())
    val clinit = palette.methods.first { it.name == "<clinit>" }
    val instructions = clinit.implementation!!.instructions

    // Reverse order keeps the indices of the not-yet-inserted instructions valid.
    for (index in instructions.indices.reversed()) {
        val instruction = instructions[index]
        if (instruction.opcode != Opcode.SPUT_WIDE) continue

        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference ?: continue
        if (field.definingClass != palette.type) continue

        val register = (instruction as OneRegisterInstruction).registerA
        clinit.addInstructions(
            index,
            """
                invoke-static {v$register, v${register + 1}}, $EXTENSION_CLASS->of(J)J
                move-result-wide v$register
            """.trimIndent(),
        )
    }
}

/**
 * Compose's `Color.Black` and `Color.White` constants are used directly by code that does not go
 * through the design system: `Color.Black` is the default `LocalContentColor`, and `Color.White` is
 * used for surfaces and on-brand icons. Text drawn without an explicit colour (profile header,
 * checkout titles) stayed black, and surfaces such as the settings toolbar stayed white.
 *
 * Both constants live in the Compose `Color` value class: a class with a `long` value field and
 * several static `long` colour constants, whose static initialiser builds `0xFF000000` and
 * `0xFFFFFFFF`. Only those two assignments are rewritten; colours that are derived at runtime
 * (`Color.Black.copy(alpha = …)` and friends) create new values and are not affected.
 */
private fun darkenComposeNeutrals() {
    val candidates = mutableListOf<ClassDef>()

    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/artur9010/")) return@classDefForEach
        if (classDef.fields.count { it.type == "J" && !isStatic(it.accessFlags) } != 1) return@classDefForEach
        if (classDef.fields.count { it.type == "J" && isStatic(it.accessFlags) } < 5) return@classDefForEach

        val clinit = classDef.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
        val literals = clinit.implementation?.instructions
            ?.filterIsInstance<WideLiteralInstruction>()
            ?.map { it.wideLiteral }
            ?.toSet()
            ?: emptySet()
        if (!literals.containsAll(ComposeNeutrals)) return@classDefForEach

        candidates += classDef
    }

    if (candidates.size != 1) {
        throw PatchException(
            "Expected exactly one Compose Color class, found ${candidates.map { it.type }}. " +
                "The app version is probably not supported.",
        )
    }

    val colorClass = mutableClassDefBy(candidates.single())
    val clinit = colorClass.methods.first { it.name == "<clinit>" }
    val instructions = clinit.implementation!!.instructions

    // Collect the assignments first: the literal is in the instruction before the store, so the scan
    // has to run forwards, while the insertions have to run backwards to keep indices valid.
    val targets = mutableListOf<Pair<Int, Int>>()
    var lastLiteral: Long? = null
    instructions.forEachIndexed { index, instruction ->
        when (instruction.opcode) {
            Opcode.CONST_WIDE, Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE_HIGH16 ->
                lastLiteral = (instruction as WideLiteralInstruction).wideLiteral

            Opcode.SPUT_WIDE -> {
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                if (lastLiteral in ComposeNeutrals && field?.definingClass == colorClass.type) {
                    targets += index to (instruction as OneRegisterInstruction).registerA
                }
                lastLiteral = null
            }

            else -> Unit
        }
    }

    var patched = 0
    targets.reversed().forEach { (index, register) ->
        clinit.addInstructions(
            index,
            """
                invoke-static {v$register, v${register + 1}}, $EXTENSION_CLASS->of(J)J
                move-result-wide v$register
            """.trimIndent(),
        )
        patched++
    }

    if (patched != ComposeNeutrals.size) {
        throw PatchException(
            "Expected ${ComposeNeutrals.size} Compose neutral assignments, patched $patched. " +
                "The app version is probably not supported.",
        )
    }
}

/**
 * Colours that the backend sends inside BDUI payloads (`Color(lightColorHex = …)`) never pass through
 * the design system: they are parsed from hex at one place and turned into a Compose colour there.
 * Without this the Discover header, promo tiles and other server-styled components keep their light
 * colours while the text around them turns light as well.
 *
 * The parser is identified by shape: a static `String -> colour object` method that calls
 * `Color.parseColor` and wraps the result in the value class it returns.
 */
private fun darkenBackendColors() {
    val candidates = mutableListOf<ClassDef>()

    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/artur9010/")) return@classDefForEach

        classDef.methods.forEach { method ->
            if (!isStatic(method.accessFlags) || method.parameterTypes.size != 1) return@forEach
            if (method.parameterTypes.first().toString() != "Ljava/lang/String;") return@forEach
            if (method.returnType.toString().startsWith("L") == false) return@forEach

            val instructions = method.implementation?.instructions ?: return@forEach
            val parsesHex = instructions.any { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == "Landroid/graphics/Color;" && reference.name == "parseColor"
            }
            if (!parsesHex) return@forEach
            val wrapsResult = instructions.any { instruction ->
                instruction.opcode == Opcode.NEW_INSTANCE &&
                    ((instruction as ReferenceInstruction).reference as TypeReference).type == method.returnType
            }
            if (!wrapsResult) return@forEach

            candidates += classDef
        }
    }

    if (candidates.isEmpty()) {
        throw PatchException(
            "Could not find the colour parser for backend-provided colours. " +
                "The app version is probably not supported.",
        )
    }

    var patched = 0
    candidates.distinct().forEach { classDef ->
        val parser = mutableClassDefBy(classDef).methods.first { method ->
            isStatic(method.accessFlags) &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes.first().toString() == "Ljava/lang/String;" &&
                method.returnType.toString().startsWith("L") &&
                method.implementation?.instructions?.any { instruction ->
                    (instruction as? ReferenceInstruction)?.reference.let { reference ->
                        reference is MethodReference &&
                            reference.definingClass == "Landroid/graphics/Color;" &&
                            reference.name == "parseColor"
                    }
                } == true
        }

        val instructions = parser.implementation!!.instructions
        val callIndex = instructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference != null && reference.returnType == "J" &&
                reference.parameterTypes.map { it.toString() } == listOf("I")
        }
        if (callIndex < 0 || callIndex + 1 >= instructions.size) return@forEach

        val moveResult = instructions[callIndex + 1]
        if (moveResult.opcode != Opcode.MOVE_RESULT_WIDE) return@forEach
        val register = (moveResult as OneRegisterInstruction).registerA

        parser.addInstructions(
            callIndex + 2,
            """
                invoke-static {v$register, v${register + 1}}, $EXTENSION_CLASS->of(J)J
                move-result-wide v$register
            """.trimIndent(),
        )
        patched++
    }

    if (patched == 0) {
        throw PatchException(
            "Found the backend colour parser but could not hook it. " +
                "The app version is probably not supported.",
        )
    }
    println("Dark mode: transformed colours from $patched backend colour parser(s)")
}

/**
 * Glovo still has View-based screens (profile, settings, dialogs) that read the semantic colours
 * from resources instead of the Compose design system. Without these the text would turn light
 * while the background stayed white, which is worse than no dark mode at all.
 */
private val RESOURCE_COLORS = mapOf(
    // Page and surface backgrounds. The global background is the Glovo yellow used by the profile
    // header, onboarding and splash screens.
    "globalBackground" to "#FF121212",
    "globalConsistentBackground" to "#FF121212",
    "mediumGlobalBackground" to "#FF1B1B1B",
    "softGlobalBackground" to "#FF1F1F1F",
    "primaryBackground" to "#FF121212",
    "secondaryBackground" to "#FF1C1C1C",
    // Text and icons.
    "primaryText" to "#FFF2F2F3",
    "secondaryText" to "#FFA0A0A0",
    "primaryIcon" to "#FFE6E6E6",
    "secondaryIcon" to "#FF8A8A8A",
    // Borders and disabled states.
    "primaryBorder" to "#FF2A2A2A",
    "disabled" to "#FF4D4D4D",
    "disabledText" to "#FF4D4D4D",
)

private fun darkenColors() {
    document("res/values/colors.xml").use { document ->
        val colors = document.getElementsByTagName("color")

        RESOURCE_COLORS.forEach { (name, value) ->
            val element = (0 until colors.length)
                .map { colors.item(it) as Element }
                .firstOrNull { it.getAttribute("name") == name }
                ?: throw PatchException("Color $name not found in res/values/colors.xml")

            element.textContent = value
        }
    }
}

/**
 * Legacy screens paint their own backgrounds with drawables. The profile menu card is a white shape
 * and the home header ends in a white vector wave, both of which stay white no matter what the
 * palette does.
 */
private fun darkenDrawables() {
    val darkSurface = "#FF121212"

    // Rounded white card used by the profile and settings menus.
    document("res/drawable/bg_rounded_corners_top.xml").use { document ->
        val solid = document.getElementsByTagName("solid").item(0) as? Element
            ?: throw PatchException("bg_rounded_corners_top.xml has no <solid> color")
        solid.setAttribute("android:color", darkSurface)
    }

    // White "wave" that closes the home header. Every path is white, so recolouring them makes the
    // curve disappear into the dark header instead of drawing a bright band.
    document("res/drawable/home_curve.xml").use { document ->
        val paths = document.getElementsByTagName("path")
        var recoloured = 0
        for (index in 0 until paths.length) {
            val path = paths.item(index) as Element
            val fill = path.getAttribute("android:fillColor")
            if (fill.equals("#ffffffff", ignoreCase = true) || fill.equals("#FFFFFF", ignoreCase = true)) {
                path.setAttribute("android:fillColor", darkSurface)
                recoloured++
            }
        }
        if (recoloured == 0) {
            throw PatchException("home_curve.xml has no white paths to darken")
        }
    }
}

/**
 * A few View layouts hardcode `@color/primitive_white` as a toolbar or dialog background instead of
 * using a theme attribute, so they stay white whatever the theme says. The profile toolbar is the
 * most visible one: it appears as a white band when the profile is scrolled.
 */
private fun darkenWhiteBackgrounds() {
    val darkSurface = "#FF121212"

    listOf(
        "res/layout/profile_fragment_content.xml",
        "res/layout/fragment_popup_dialog.xml",
    ).forEach { path ->
        document(path).use { document ->
            val elements = document.getElementsByTagName("*")
            var patched = 0
            for (index in 0 until elements.length) {
                val element = elements.item(index) as? Element ?: continue
                if (element.getAttribute("android:background") != "@color/primitive_white") continue
                element.setAttribute("android:background", darkSurface)
                patched++
            }
            if (patched == 0) {
                throw PatchException("No white background found in $path")
            }
        }
    }
}

/**
 * Glovo themes the system bars per screen: it asks for dark status bar icons on screens with a light
 * header (the yellow Discover page). With a dark UI that leaves the clock and battery invisible on
 * every dark screen, so the compat implementations are made to always request light icons.
 *
 * They are found by the AndroidX call they make, `WindowInsetsController.setSystemBarsAppearance`,
 * and every `(boolean) -> void` method in those classes (status and navigation bar) is forced to the
 * "light icons" branch.
 */
private fun forceLightSystemBars() {
    var patched = 0

    classDefForEach { classDef ->
        val hasAppearanceCall = classDef.methods.any { method ->
            method.implementation?.instructions?.any { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference != null &&
                    reference.definingClass == "Landroid/view/WindowInsetsController;" &&
                    reference.name == "setSystemBarsAppearance"
            } == true
        }
        if (!hasAppearanceCall) return@classDefForEach

        val mutable = mutableClassDefBy(classDef)
        mutable.methods
            .filter { method ->
                method.returnType == "V" &&
                    method.parameterTypes.map { it.toString() } == listOf("Z")
            }
            .forEach { method ->
                method.addInstructions(0, "const/4 p1, 0x0")
                patched++
            }
    }

    if (patched < 2) {
        throw PatchException(
            "Expected at least two system bar appearance methods, patched $patched. " +
                "The app version is probably not supported.",
        )
    }
    println("Dark mode: forced $patched system bar appearance method(s) to light icons")
}

/**
 * Window background, status bar icon colours and Material attributes.
 *
 * `Theme.Customer` is defined twice: in `values/` and again, completely, in `values-v29/`. Resource
 * variants do not merge, so the v29 definition would otherwise replace every item added here and the
 * device (API 29+) would keep dark status bar icons and white toolbars.
 */
private fun darkenTheme() {
    val files = listOf("res/values/styles.xml", "res/values-v29/styles.xml")
        .mapNotNull { path -> runCatching { document(path) }.getOrNull()?.let { path to it } }

    if (files.isEmpty()) {
        throw PatchException("Could not open any styles.xml to darken")
    }

    files.forEach { (path, document) ->
        document.use {
            val styles = document.getElementsByTagName("style")

            fun styleOrNull(name: String): Element? = (0 until styles.length)
                .map { styles.item(it) as Element }
                .firstOrNull { it.getAttribute("name") == name }

            fun style(name: String): Element = styleOrNull(name)
                ?: throw PatchException("Style $name not found in $path")

            fun Element.item(name: String): Element? = (0 until childNodes.length)
                .map { childNodes.item(it) }
                .filterIsInstance<Element>()
                .firstOrNull { it.tagName == "item" && it.getAttribute("name") == name }

            fun setItem(styleName: String, itemName: String, value: String, required: Boolean = true) {
                val style = styleOrNull(styleName) ?: run {
                    if (required) throw PatchException("Style $styleName not found in $path")
                    return
                }
                val existing = style.item(itemName)
                if (existing != null) {
                    existing.textContent = value
                } else {
                    style.appendChild(document.createElement("item").apply {
                        setAttribute("name", itemName)
                        textContent = value
                    })
                }
            }

            // The app window sits behind Compose; without this it flashes white on cold start.
            setItem("Theme.Base", "android:windowBackground", "#FF121212", required = false)
            // Light status/navigation bar icons are unreadable on a dark background.
            setItem("Theme.Customer", "android:windowLightStatusBar", "false")
            setItem("Theme.Customer", "android:windowLightNavigationBar", "false")
            setItem(
                "Theme.Customer.TransparentStatusBar",
                "android:windowLightStatusBar",
                "false",
                required = false,
            )
            // Legacy View screens inherit their text and dialog colours from these theme attributes.
            setItem("Theme.Customer", "android:textColorPrimary", "#FFF2F2F3")
            setItem("Theme.Customer", "android:textColorSecondary", "#FFA0A0A0")
            setItem("Theme.Customer", "android:textColorHint", "#FF6F6F6F")
            setItem("Theme.Customer", "android:colorBackground", "#FF121212")
            // Material attributes: toolbars take their background from colorSurface, and icons drawn
            // with colorControlNormal are black by default.
            setItem("Theme.Customer", "colorSurface", "#FF121212")
            setItem("Theme.Customer", "colorOnSurface", "#FFF2F2F3")
            setItem("Theme.Customer", "colorSurfaceVariant", "#FF1C1C1C")
            setItem("Theme.Customer", "colorOnSurfaceVariant", "#FFA0A0A0")
            setItem("Theme.Customer", "colorOnBackground", "#FFF2F2F3")
            setItem("Theme.Customer", "colorOutline", "#FF2A2A2A")
            setItem("Theme.Customer", "colorOutlineVariant", "#FF202020")
            setItem("Theme.Customer", "colorControlNormal", "#FFE6E6E6")
            setItem("Theme.Customer", "android:colorControlNormal", "#FFE6E6E6")
            // Popup dialogs are still platform views.
            setItem("PopupTheme", "android:windowBackground", "#FF121212", required = false)
            setItem("PopupTheme", "android:windowLightStatusBar", "false", required = false)

            // Several themes still ask for dark status bar icons. With a dark UI they must always be
            // light, otherwise the clock and battery disappear whenever a screen switches appearance.
            val lightBarAttributes =
                setOf("android:windowLightStatusBar", "android:windowLightNavigationBar")
            var flipped = 0
            for (styleIndex in 0 until styles.length) {
                val style = styles.item(styleIndex) as Element
                for (itemIndex in 0 until style.childNodes.length) {
                    val item = style.childNodes.item(itemIndex) as? Element ?: continue
                    if (item.tagName != "item") continue
                    if (item.getAttribute("name") !in lightBarAttributes) continue
                    if (!item.textContent.trim().equals("true", ignoreCase = true)) continue

                    item.textContent = "false"
                    flipped++
                }
            }
            println("Dark mode: forced $flipped status/navigation bar style(s) to light icons in $path")
        }
    }
}
