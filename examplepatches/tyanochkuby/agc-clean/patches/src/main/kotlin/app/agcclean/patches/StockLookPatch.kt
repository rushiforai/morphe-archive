package app.agcclean.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

private val AGC_VIEWS = listOf(
    "com.agc.widget.GrayscaleButton",
    "com.agc.widget.HdrButton",
    "com.agc.widget.AwbButton",
    "com.agc.widget.WatermarkButton",
    "com.agc.widget.PatchButton",
    "com.agc.widget.colorbar.Button",
    "com.agc.widget.FeatureButton",
    "com.agc.widget.ApertureButton",
)

private val AGC_SETTINGS = listOf(
    "global_agc_key",
    "all_agc_key",
    "screen_experimental_key",
    "pref_show_af_data_key",
    "pref_show_debug_data_key",
    "pref_show_cct_button_key",
    "pref_show_curve_button_key",
    "pref_screen_about_us_key",
    "pref_category_meo",
)

/** Under "Advanced", AGC put its own settings behind this heading and Google's before it. */
private const val AGC_HEADING_IN_ADVANCED = "Extends Settings"

private val AGC_ONLY_FILES = listOf("assets/fonts", "assets/logos")

private fun Element.descendants(tag: String = "*") = getElementsByTagName(tag).let { found -> List(found.length) { found.item(it) as Element } }

private fun Element.remove() = parentNode.removeChild(this)

@Suppress("unused")
val stockLookPatch = patch(
    name = "Stock look",
    description = "Removes AGC's buttons, its roughly 1,100 extra settings, filters, watermarks and the first-start advert.",
    default = true,
) {
    compatibleWith(AGC)

    execute {
        listOf("activity_main", "camera").forEach { layout ->
            document("res/layout/$layout.xml").use { document ->
                val views = AGC_VIEWS.flatMap { document.documentElement.descendants(it) }
                check(views.isNotEmpty()) { "No AGC buttons in $layout" }
                views.forEach { it.remove() }
            }
        }

        val strings = document("res/values/strings.xml").use { document ->
            document.documentElement.descendants("string").associate { it.getAttribute("name") to it.textContent }
        }
        fun Element.text(attribute: String) = getAttribute("android:$attribute").let { strings[it.removePrefix("@string/")] ?: it }

        document("res/xml/camera_preferences.xml").use { document ->
            val settings = document.documentElement.descendants()
            AGC_SETTINGS.forEach { key -> settings.single { it.text("key") == key }.remove() }

            val heading = settings.single { it.text("title") == AGC_HEADING_IN_ADVANCED }
            generateSequence(heading.nextSibling) { it.nextSibling }.toList().forEach { it.parentNode.removeChild(it) }
            heading.remove()
        }

        AGC_ONLY_FILES.forEach { folder -> listApkEntries("$folder/").forEach { deleteResource(it) } }

        // The advert is part of the welcome screen. Without these three checks the app always takes its "nothing to show" path.
        mutableClassDefBy("Lmom;").methods.single { method ->
            method.implementation?.instructions?.any { it.getReference<TypeReference>()?.type == "Lcom/agc/widget/FirstRunEducationView;" } == true
        }.apply {
            val opcodes = instructions.map { it.opcode }
            val check = opcodes.windowed(3).withIndex().single { it.value == listOf(Opcode.IF_NEZ, Opcode.IF_EQZ, Opcode.GOTO) }.index
            removeInstructions(check, 3)
        }

        // A long press on the camera switch opened one of the removed settings.
        method("Lcom/agc/asv/CameraSwitchButton;", "onLongClick", "Landroid/view/View;").addInstructions(0, "const/4 v0, 0x0\nreturn v0")
    }
}
