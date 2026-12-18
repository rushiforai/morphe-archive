package app.morphe.patches.tinder.settings

import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Troca os fundos do tema escuro do Tinder por preto puro via recursos. */
private val AMOLED_COLORS = mapOf(
    "ds_rebrand1_color_background_primary" to "#000000",
    "ds_rebrand1_color_background_tertiary" to "#000000",
    "ds_rebrand1_color_background_bottom_sheet_default" to "#000000",
    "ds_rebrand1_color_background_card_default" to "#000000",
    "ds_rebrand1_color_background_card_sparks" to "#000000",
    "ds_rebrand1_color_background_elevated" to "#000000",
    "ds_rebrand1_color_background_menu_default" to "#000000",
    "ds_rebrand1_color_background_modal_container_default" to "#000000",
    "ds_rebrand1_color_background_header_sparks" to "#000000",
    "ds_rebrand1_color_background_icon_button_secondary" to "#000000",
    "ds_rebrand1_color_background_solid" to "#000000",
    "ds_rebrand1_color_background_sparks_primary" to "#000000",
    "ds_rebrand1_color_background_sparks_top_nav" to "#000000",
    "ds_rebrand1_color_background_sparks_bottom_nav" to "#000000",
    "ds_rebrand1_color_background_sparks_prompt" to "#000000",
    "ds_rebrand1_color_background_table_row_default" to "#000000",
    "ds_rebrand1_color_background_passions_shared" to "#000000",
    "ds_rebrand1_color_background_gamepad_secondary_default" to "#000000",
    "ds_rebrand1_color_background_search_default" to "#000000",
    "ds_rebrand1_color_background_vault" to "#000000",
    "ds_rebrand1_color_background_text_field_quiet_default" to "#000000",
    "ds_rebrand1_color_background_text_field_quiet_highlight" to "#000000",
    "ds_rebrand1_color_background_text_field_loud_highlight" to "#000000",
    "ds_rebrand1_color_background_primary_static_dark" to "#000000",
    "ds_rebrand1_color_background_tertiary_static_dark" to "#000000",
    "ds_rebrand1_color_background_elevated_static_dark" to "#000000",
    "ds_rebrand1_color_background_overlay_primary" to "#000000",
    "ds_rebrand1_color_background_passions_shared_overlay" to "#000000",
)

@Suppress("unused")
val tinderAmoledResourcesPatch = resourcePatch {
    compatibleWith(TinderCompatibility.TINDER_BOTH)
    dependsOn(spoofSignaturePatch)

    execute {
        document("res/values-night/colors.xml").use { document ->
            val colors = document.getElementsByTagName("color")
            val replaced = mutableSetOf<String>()
            for (i in 0 until colors.length) {
                val element = colors.item(i) as? Element ?: continue
                val name = element.getAttribute("name")
                val replacement = AMOLED_COLORS[name] ?: continue
                element.textContent = replacement
                replaced += name
            }

            AMOLED_COLORS.filterKeys { it !in replaced }.forEach { (name, value) ->
                document.documentElement.appendChild(
                    document.createElement("color").apply {
                        setAttribute("name", name)
                        textContent = value
                    },
                )
            }
        }
    }
}

/** Patch bytecode para a paleta Compose (tela de perfil, ajustes em Compose).
 * Descoberta dinâmica: encontra a classe pela string literal `#ff131110`/`#ff242020`. */
@Suppress("unused")
val tinderAmoledThemePatch = bytecodePatch(
    name = "Tinder AMOLED Theme",
    description = "Turns the dark theme backgrounds (main surface, cards, sheets, menus and profile screens) pure black.",
    default = false,
) {
    compatibleWith(TinderCompatibility.TINDER_BOTH)
    dependsOn(spoofSignaturePatch)
    dependsOn(tinderAmoledResourcesPatch)

    execute {
        // Cores wide (const-wide) usadas na paleta escura do Compose
        val COMPOSE_DARK_COLORS = setOf(0xFF242020L, 0xFF131110L)
        // Cores string (const-string) usadas na paleta escura do Compose
        val COMPOSE_DARK_SURFACES = setOf(
            "#ff131110", "#ff1b1817", "#ff242020",
            "#ff24262a", "#ff1c212e", "#ff101113"
        )

        // Encontra todas as classes que contêm a paleta Compose escura do Tinder
        val composePaletteClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            val hasPalette = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    if (insn is WideLiteralInstruction) {
                        val lit = insn.wideLiteral
                        if (lit == 0xFF131110L || lit == 0xFF242020L) return@any true
                    }
                    if (insn is ReferenceInstruction) {
                        val ref = insn.reference
                        if (ref is StringReference) {
                            val str = ref.string
                            if (str.startsWith("#ff1") || str.startsWith("#ff2")) return@any true
                        }
                    }
                    false
                } == true
            }
            if (hasPalette) composePaletteClasses += cls.type
        }

        if (composePaletteClasses.isEmpty()) {
            throw PatchException("Tinder AMOLED: Could not locate any Compose palette class with #ff131110/#ff242020")
        }

        for (clsType in composePaletteClasses) {
            val cls = mutableClassDefBy(clsType)
            val clinit = cls.methods.firstOrNull { it.name == "<clinit>" && it.returnType == "V" }
                ?: continue

            // Substitui wide literals 0xff131110L e 0xff242020L por 0x000000L
            clinit.apply {
                val instructions = implementation!!.instructions.toList()
                var replaced = 0
                instructions.forEachIndexed { index, instruction ->
                    val literal = (instruction as? WideLiteralInstruction)?.wideLiteral ?: return@forEachIndexed
                    if (literal !in COMPOSE_DARK_COLORS) return@forEachIndexed
                    val register = (instruction as OneRegisterInstruction).registerA
                    replaceInstruction(index, "const-wide v$register, 0x00000000L")
                    replaced++
                }
                if (replaced > 0) {
                    println("Tinder AMOLED: Replaced $replaced wide literals in $clsType")
                }
            }

            // Substitui string literals por "#ff000000"
            clinit.apply {
                val instructions = implementation!!.instructions.toList()
                var replaced = 0
                instructions.forEachIndexed { index, instruction ->
                    if (instruction !is OneRegisterInstruction) return@forEachIndexed
                    val value = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                        ?: return@forEachIndexed
                    if (value !in COMPOSE_DARK_SURFACES) return@forEachIndexed
                    replaceInstruction(index, "const-string v${instruction.registerA}, \"#ff000000\"")
                    replaced++
                }
                if (replaced > 0) {
                    println("Tinder AMOLED: Replaced $replaced string literals in $clsType")
                }
            }
        }
    }
}