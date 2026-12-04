package app.template.patches.fotmob.misc.theme

import app.morphe.patcher.Fingerprint
import app.template.patches.shared.addInstructionsChecked
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.COMPATIBILITY_FOTMOB
import app.template.patches.shared.misc.theme.Accent
import app.template.patches.shared.misc.theme.AccentSurfaces
import app.template.patches.shared.misc.theme.CLUB_COLOURS
import app.template.patches.shared.misc.theme.accent
import app.template.patches.shared.misc.theme.deriveAccent
import app.template.patches.shared.misc.theme.nightVariant
import app.template.patches.shared.misc.theme.parseHex
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

// Accent colours (2026-12-02, FotMob 243.18582, static only, runtime NOT_RUN). FotMob's green is not one token.
//  - Views: Base.Theme.FotMob.DayNight (values and values-night styles) points each accent attribute at
//    @color/fot_mob_green (#00985f, day), @color/accent_green (#61df6e, the light green for dark surfaces)
//    or @color/ufo_green (#33c771). Those three colours also back meaning attributes (win/loss indicator,
//    live, rating, odds, home stat, substitution, pitch), so the colours are NOT edited. The resource step
//    adds heval_accent* colours and repoints only the brand attributes listed in ACCENT_ATTRIBUTES, after
//    checking that each still has its stock reference.
//  - Compose: the app theme holder (a class with three static instances, light / dark / unspecified, built in
//    its <clinit>) loads the raw pool colours #00985f and #61df6e once each and hands them to the light and
//    dark palettes (slot b, the 35-reader primary, and a few sub-palettes). The bytecode step finds the pool
//    (the <clinit> that stores both literals, via the converter call after each literal) and the theme
//    <clinit> (the only static initializer that loads both pool fields and stores three instances of its own
//    class), and replaces those two loads with the computed colours. The pool fields themselves stay stock:
//    lineup pitch, referee comparison, match difficulty and the playoff bracket read them directly.

private const val DAY_STYLES = "res/values/styles.xml"
private const val NIGHT_STYLES = "res/values-night/styles.xml"
private const val DAY_COLORS = "res/values/colors.xml"
private const val NIGHT_COLORS = "res/values-night/colors.xml"

/** FotMob's surfaces: lightest grey a day accent sits on (#e8e8e8), the lightest night sheet (#333333), black night label. */
internal val FOTMOB_SURFACES = AccentSurfaces(day = 0xE8E8E8, night = 0x333333, nightLabel = 0x000000, minLabelContrast = 4.5)

internal const val STOCK_DAY_ARGB = 0xFF00985FL
internal const val STOCK_NIGHT_ARGB = 0xFF61DF6EL

private const val ACCENT = "heval_accent"
private const val ACCENT_ON_DARK = "heval_accent_on_dark"
private const val ACCENT_VARIANT = "heval_accent_variant"

/** One theme attribute: its style, name, the stock reference per mode (null = the style does not set it in that mode) and the new one. */
internal class AccentAttribute(val style: String, val name: String, val day: String?, val night: String?, val dayNew: String = ACCENT)

private const val THEME = "Base.Theme.FotMob.DayNight"
private const val FG = "@color/fot_mob_green"
private const val AG = "@color/accent_green"
private const val UG = "@color/ufo_green"

private fun theme(name: String, day: String?, night: String?, dayNew: String = ACCENT) =
    AccentAttribute(THEME, name, day, night, dayNew)

/**
 * The brand accent attributes. Kept green on purpose (meaning, not brand): winIndicator*, homeStatColor,
 * liveIndicatorColor, liveChipAccentColor, liveMatchCountBackgroundColor, liveMatchesTimeElapsedBackgroundColor,
 * ratingGoodColor, substitutionOnColor, awaitingResult*, oddsTextColor, oddsValueTextColor, oddsLabelTextColor,
 * highlightPositiveBadgeText, betaTagBackgroundColor, varAnimationColor, knockoutFixtureHighlightColor,
 * lineupBackgroundColor, totwPitchBackgroundColor, backgroundSquadmemberCareerOnboardingBubble.
 */
internal val ACCENT_ATTRIBUTES: List<AccentAttribute> = listOf(
    theme("buttonGreenVariantBackgroundColor", FG, AG),
    theme("colorAccent", FG, AG),
    theme("colorAccentVariant", FG, null),
    theme("compoundButtonContainerColor", FG, AG),
    theme("fabExtendedBackgroundColor", FG, AG),
    theme("featureOnboardingFillColor", FG, FG),
    theme("leagueOnboardingChipCountTextColor", FG, AG),
    theme("onboardingBottomSheetPrimaryButton", FG, AG),
    theme("selectedAlternativeColor", FG, AG),
    theme("switchTrackBackgroundColorChecked", FG, FG),
    theme("systemMessageLinkColor", FG, UG),
    theme("textButtonTextColorGreen", FG, AG),
    // Light-green accent drawn on dark surfaces (snack bars, toolbars): the night accent in both modes.
    theme("colorOnSurfaceVariant", AG, AG, ACCENT_ON_DARK),
    theme("notSelectedAlternativeColor", AG, FG, ACCENT_ON_DARK),
    theme("quickStartButtonBackgroundColor", AG, AG, ACCENT_ON_DARK),
    theme("snackBarButtonTextColor", AG, AG, ACCENT_ON_DARK),
    theme("warningCardButtonTextColor", AG, null, ACCENT_ON_DARK),
    theme("onboardingCheckSelectedColor", UG, AG),
    theme("onboardingItemStrokeSelectedColor", UG, UG),
    // Night only (the day theme leaves these at its neutral defaults).
    theme("bottomNavigationIconSelected", null, AG),
    theme("searchBarCaretColor", null, AG),
    theme("segmentedButtonsInsideCardSelectedTextColor", null, AG),
    theme("tabIndicatorColor", null, AG),
    // Legacy dialog overlay and the toolbar widget style.
    AccentAttribute("ThemeOverlay.FotMob.Dialog.Legacy", "colorAccent", FG, null),
    AccentAttribute("ThemeOverlay.FotMob.Dialog.Legacy", "colorPrimary", FG, null),
    AccentAttribute("ThemeOverlay.FotMob.Dialog.Legacy", "colorPrimaryDark", FG, null, ACCENT_VARIANT),
    AccentAttribute("Widget.FotMob.Toolbar", "colorControlNormal", AG, null, ACCENT_ON_DARK),
    AccentAttribute("Widget.FotMob.Toolbar", "colorOnSurfaceVariant", AG, null, ACCENT_ON_DARK),
    // The day theme's status-bar colour; the night theme has none.
    theme("colorPrimaryDark", "@color/spanish_green", null, ACCENT_VARIANT),
)

private val schemeOption = stringOption(
    key = "scheme",
    default = CLUB_COLOURS.first().name,
    values = CLUB_COLOURS.associate { it.name to it.name } + mapOf(SCHEME_CUSTOM to SCHEME_CUSTOM),
    title = "Colour scheme",
    description = "A club's colours, or the colour entered below. Material You is not available in FotMob.",
    required = true,
) { it != null } // An unknown value fails in accentForScheme (a rejected option value would silently use the default).

private val customColourOption = stringOption(
    key = "customColour",
    default = null,
    title = "Custom colour",
    description = "A colour as #RRGGBB, for example #2E7D32. Used only when the scheme is \"Custom colour\". " +
        "It is darkened in the light theme and lightened in the dark theme where it would be hard to read.",
    required = false,
) { true } // Checked in execute, which can say what is wrong.

internal const val SCHEME_CUSTOM = "Custom colour"

internal fun accentForScheme(scheme: String, customColour: String?): Accent = when (scheme) {
    SCHEME_CUSTOM -> deriveAccent(
        parseHex(customColour)
            ?: throw PatchException(
                "\"Custom colour\" is not a colour: \"${customColour.orEmpty().trim()}\". Use #RRGGBB, for example #2E7D32.",
            ),
        surfaces = FOTMOB_SURFACES,
    )
    else -> (CLUB_COLOURS.singleOrNull { it.name == scheme }
        ?: throw PatchException("Unknown colour scheme \"$scheme\"; use a listed club or \"$SCHEME_CUSTOM\"."))
        .accent(FOTMOB_SURFACES)
}

private fun currentAccent() =
    accentForScheme(schemeOption.value?.trim().orEmpty().ifEmpty { CLUB_COLOURS.first().name }, customColourOption.value)

/** `#ffrrggbb` for an RGB colour. */
internal fun opaque(rgb: Int): String = "#ff%06x".format(rgb and 0xFFFFFF)

private fun ResourcePatchContext.styleItems(path: String, edit: (Map<String, Element>) -> Unit) {
    decode(path)
    document(path).use { doc ->
        val styles = doc.getElementsByTagName("style")
        val byName = LinkedHashMap<String, Element>()
        for (i in 0 until styles.length) (styles.item(i) as Element).let { byName[it.getAttribute("name")] = it }
        edit(byName)
    }
}

private fun Element.item(name: String): Element? {
    val items = getElementsByTagName("item")
    for (i in 0 until items.length) {
        val node = items.item(i) as Element
        if (node.getAttribute("name") == name) return node
    }
    return null
}

private fun ResourcePatchContext.addColours(path: String, colours: Map<String, String>) {
    decode(path)
    document(path).use { doc ->
        val root = doc.documentElement ?: throw PatchException("$path has no root element")
        val present = doc.getElementsByTagName("color").let { nodes ->
            (0 until nodes.length).map { (nodes.item(it) as Element).getAttribute("name") }.toSet()
        }
        colours.forEach { (name, value) ->
            if (name in present) throw PatchException("$path: $name already exists")
            root.appendChild(doc.createElement("color").apply {
                setAttribute("name", name)
                textContent = value
            })
        }
    }
}

private fun ResourcePatchContext.repoint(path: String, night: Boolean) {
    styleItems(path) { styles ->
        for (attribute in ACCENT_ATTRIBUTES) {
            val stock = if (night) attribute.night else attribute.day
            val style = styles[attribute.style]
            if (stock == null) {
                if (style?.item(attribute.name)?.textContent?.trim()?.let { it.contains("green") } == true) {
                    // Not expected: a mode that did not set it before sets a green now.
                    throw PatchException("$path: ${attribute.style}.${attribute.name} unexpectedly references a green")
                }
                continue
            }
            val node = (style ?: throw PatchException("$path: style ${attribute.style} not found")).item(attribute.name)
                ?: throw PatchException("$path: ${attribute.style} has no ${attribute.name}")
            val current = node.textContent?.trim()
            if (current != stock) throw PatchException("$path: ${attribute.style}.${attribute.name} is $current, expected $stock")
            // Night keeps the stock distinction between the two greens: accent_green / ufo_green (the light one) read
            // the night accent, fot_mob_green (the darker one: not-selected state, switch track) the dimmer night variant.
            node.textContent = "@color/" + if (!night) attribute.dayNew else if (stock == FG) ACCENT_VARIANT else ACCENT
        }
    }
}

private val accentResourcePatch = resourcePatch {
    compatibleWith(COMPATIBILITY_FOTMOB)

    execute {
        val accent = currentAccent()
        addColours(DAY_COLORS, mapOf(
            ACCENT to opaque(accent.day),
            ACCENT_VARIANT to opaque(accent.dayVariant),
            ACCENT_ON_DARK to opaque(accent.night),
        ))
        addColours(NIGHT_COLORS, mapOf(
            ACCENT to opaque(accent.night),
            ACCENT_VARIANT to opaque(nightVariant(accent.night, FOTMOB_SURFACES)),
            ACCENT_ON_DARK to opaque(accent.night),
        ))
        repoint(DAY_STYLES, night = false)
        repoint(NIGHT_STYLES, night = true)
    }
}

/**
 * The Compose colour pool's static initializer: it stores #00985f and #61df6e (raw ARGB wide literals, each
 * passed to the Color(long) converter and then stored in a static long). R8 renames the class, the fields and
 * the converter, so everything is read from this method.
 */
internal object ColourPoolFingerprint : Fingerprint(
    name = "<clinit>",
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf(),
    custom = { method, _ ->
        val literals = method.implementation?.instructions
            ?.filterIsInstance<WideLiteralInstruction>()?.map { it.wideLiteral }?.toSet().orEmpty()
        STOCK_DAY_ARGB in literals && STOCK_NIGHT_ARGB in literals
    },
)

private fun fieldOf(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction) =
    (instruction as ReferenceInstruction).reference as FieldReference

private class PoolColour(val field: FieldReference, val converter: MethodReference)

private fun poolColour(instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>, argb: Long): PoolColour {
    val at = instructions.indices.filter { (instructions[it] as? WideLiteralInstruction)?.wideLiteral == argb }
    if (at.size != 1) throw PatchException("Colour pool: literal ${java.lang.Long.toHexString(argb)} found ${at.size} times")
    val call = instructions[at.single() + 1]
    val store = instructions[at.single() + 3]
    if (call.opcode != Opcode.INVOKE_STATIC || instructions[at.single() + 2].opcode != Opcode.MOVE_RESULT_WIDE ||
        store.opcode != Opcode.SPUT_WIDE
    ) throw PatchException("Colour pool: unexpected shape after ${java.lang.Long.toHexString(argb)}")
    val converter = (call as ReferenceInstruction).reference as MethodReference
    if (converter.parameterTypes != listOf("J") || converter.returnType != "J") {
        throw PatchException("Colour pool: converter is not (J)J: $converter")
    }
    return PoolColour((store as ReferenceInstruction).reference as FieldReference, converter)
}

@Suppress("unused")
val accentColoursPatch = bytecodePatch(
    name = "Accent colours",
    description = "Recolours the app's accent with your club's colours or a colour you choose.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FOTMOB)
    dependsOn(accentResourcePatch)

    schemeOption()
    customColourOption()

    execute {
        val accent = currentAccent()
        val pool = ColourPoolFingerprint.method.implementation!!.instructions.toList()
        val day = poolColour(pool, STOCK_DAY_ARGB)
        val night = poolColour(pool, STOCK_NIGHT_ARGB)

        // The theme holder's static initializer: loads both pool fields and stores three instances of its own class.
        val themeClasses = mutableListOf<String>()
        classDefForEach { classDef ->
            val clinit = classDef.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
            val code = clinit.implementation?.instructions ?: return@classDefForEach
            val reads = code.filter { it.opcode == Opcode.SGET_WIDE }
                .map { ((it as ReferenceInstruction).reference as FieldReference) }
            val stores = code.count {
                it.opcode == Opcode.SPUT_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).let { f ->
                    f.definingClass == classDef.type && f.type == classDef.type
                }
            }
            if (stores == 3 && reads.count { it == day.field } == 1 && reads.count { it == night.field } == 1) {
                themeClasses += classDef.type
            }
        }
        val themeType = themeClasses.singleOrNull()
            ?: throw PatchException("Compose theme holder: expected exactly one match, found $themeClasses")
        val clinit = mutableClassDefBy(themeType).methods.single { it.name == "<clinit>" }

        // The converter, the register and the colour as a smali snippet: const-wide (8-bit register, any 64-bit
        // literal, so rule 11 does not bite) and a /range invoke (the register can be above v15).
        fun build(register: Int, rgb: Int, converter: MethodReference) =
            "const-wide v$register, 0x${"%08x".format(0xFF000000L or rgb.toLong())}L\n" +
                "invoke-static/range {v$register .. v${register + 1}}, " +
                "${converter.definingClass}->${converter.name}(J)J\nmove-result-wide v$register"

        val code = clinit.implementation!!.instructions.toList()
        val dayLoad = code.indices.filter { code[it].opcode == Opcode.SGET_WIDE && fieldOf(code[it]) == day.field }
        val nightLoad = code.indices.filter { code[it].opcode == Opcode.SGET_WIDE && fieldOf(code[it]) == night.field }
        if (dayLoad.size != 1 || nightLoad.size != 1) {
            throw PatchException("Compose theme holder: expected 1 + 1 pool loads, found ${dayLoad.size} + ${nightLoad.size}")
        }
        val dayRegister = (code[dayLoad.single()] as OneRegisterInstruction).registerA

        // The dark palette's switch track: stock gives it #00985f (the pool's day green), which for a dark club is
        // nearly invisible on a dark surface. In the second instance's construction (between the first and second
        // store of the holder), the constructor taking five longs whose second long is that register gets the
        // dimmer night accent for the call and the day accent back afterwards.
        val stores = code.indices.filter {
            code[it].opcode == Opcode.SPUT_OBJECT && fieldOf(code[it]).definingClass == themeType
        }
        val darkCalls = (stores[0] + 1 until stores[1]).filter { index ->
            val instruction = code[index]
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_DIRECT_RANGE && ref != null && ref.name == "<init>" &&
                ref.parameterTypes == List(5) { "J" } &&
                (instruction as RegisterRangeInstruction).startRegister + 3 == dayRegister
        }
        if (darkCalls.size != 1) throw PatchException("Compose theme holder: expected 1 dark switch-track constructor, found ${darkCalls.size}")
        val darkCall = darkCalls.single()

        // Highest index first, so every earlier index stays valid after an insert.
        clinit.addInstructionsChecked(darkCall + 1, build(dayRegister, accent.day, day.converter))
        clinit.addInstructionsChecked(darkCall, build(dayRegister, nightVariant(accent.night, FOTMOB_SURFACES), night.converter))
        for ((index, colour, rgb) in listOf(
            Triple(nightLoad.single(), night, accent.night),
            Triple(dayLoad.single(), day, accent.day),
        ).sortedByDescending { it.first }) {
            val register = (clinit.getInstruction(index) as OneRegisterInstruction).registerA
            clinit.replaceInstruction(index, "const-wide v$register, 0x${"%08x".format(0xFF000000L or rgb.toLong())}L")
            clinit.addInstructionsChecked(index + 1, build(register, rgb, colour.converter).substringAfter('\n'))
        }
    }
}
