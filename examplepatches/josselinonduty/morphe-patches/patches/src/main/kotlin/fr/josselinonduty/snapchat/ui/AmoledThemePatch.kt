package fr.josselinonduty.snapchat.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import fr.josselinonduty.snapchat.SNAPCHAT
import fr.josselinonduty.snapchat.core.featureFlagPatch
import fr.josselinonduty.snapchat.snapBytecodePatch

private const val AMOLED = "Lfr/josselinonduty/snapchat/Amoled;"
private const val MAIN_ACTIVITY = "Lcom/snap/mushroom/MainActivity;"
private const val THEME = "Landroid/content/res/Resources\$Theme;"
private const val SURFACE = "#ff121212"
private const val RAISED = "#ff1e1e1e"

// Anchor: the drawable that paints every Valdi view background, the only Drawable with a gradient
// orientation that also fills with a solid color.
object ValdiBackgroundDrawFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;"),
    custom = { method, classDef ->
        classDef.superclass == "Landroid/graphics/drawable/Drawable;" &&
            classDef.fields.any { it.type == "Landroid/graphics/drawable/GradientDrawable\$Orientation;" } &&
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setColor"
            } == true
    },
)

// Adds a style holding black for each grey of the dark theme, which the extension applies on top.
private val amoledStylePatch = resourcePatch {
    compatibleWith(SNAPCHAT)
    execute {
        val colors = mutableMapOf<String, String>()
        resourceXml("res/values/colors.xml").use { document ->
            document.elements("color").forEach { colors[it.attribute("name")!!] = it.text.trim() }
        }
        // The decoder writes opaque colors as #rrggbb in some files and #aarrggbb in others.
        fun resolve(value: String): String = when {
            value.startsWith("@color/") -> colors[value.substringAfter('/')]?.let(::resolve) ?: value
            value.startsWith("#") && value.length == 7 -> "#ff" + value.substring(1).lowercase()
            else -> value.lowercase()
        }

        lateinit var surface: String
        resourceXml("res/values/styles.xml").use { document ->
            // Style names and ids change with every build. Only the dark theme's base holds more
            // than a couple of these greys.
            val greys = document.elements("style")
                .map { style ->
                    style.elements("item")
                        .map { it.attribute("name")!! to resolve(it.text.trim()) }
                        .filter { (_, color) -> color == SURFACE || color == RAISED }
                        .toList()
                }
                .single { it.size > 2 }
            surface = greys.first { (_, color) -> color == SURFACE }.first

            document.elements("resources").first().appendChild("style") {
                setAttribute("name", "morphe_amoled")
                greys.forEach { (attribute, _) ->
                    appendChild("item") {
                        setAttribute("name", attribute)
                        text = "@android:color/black"
                    }
                }
            }
        }

        lateinit var surfaceId: String
        resourceXml("res/values/public.xml").use { document ->
            surfaceId = document.elements("public")
                .first { it.attribute("type") == "attr" && it.attribute("name") == surface }
                .attribute("id")!!
        }

        // The extension reads this attribute to tell whether the dark theme is on.
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().appendChild("meta-data") {
                setAttribute("android:name", "fr.josselinonduty.snapchat.amoled.attribute")
                setAttribute("android:value", surfaceId.removePrefix("0x").toInt(16).toString())
            }
        }
    }
}

val amoledThemePatch = snapBytecodePatch(
    name = "AMOLED dark theme",
    description = "Makes the greys of Snapchat's dark theme true black.",
) {
    dependsOn(amoledStylePatch, featureFlagPatch("amoled"))

    execute {
        // Every setTheme() ends up here, so the overlay follows the app's appearance setting.
        val activity = mutableClassDefBy(MAIN_ACTIVITY)
        val name = "onApplyThemeResource"
        check(activity.methods.none { it.name == name }) { "MainActivity already overrides $name" }
        val override = ImmutableMethod(
            MAIN_ACTIVITY,
            name,
            listOf(THEME, "I", "Z").map { ImmutableMethodParameter(it, null, null) },
            "V",
            AccessFlags.PROTECTED.value,
            null,
            null,
            ImmutableMethodImplementation(4, emptyList(), null, null),
        ).toMutable()
        override.addInstructions(
            0,
            """
                invoke-super {p0, p1, p2, p3}, ${activity.superclass}->$name(${THEME}IZ)V
                invoke-static {p0, p1}, $AMOLED->applyTheme(Landroid/content/Context;$THEME)V
                return-void
            """,
        )
        activity.methods.add(override)

        val draw = ValdiBackgroundDrawFingerprint.method
        val setColors = draw.implementation!!.instructions.toList().withIndex().filter { (_, instruction) ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.definingClass == "Landroid/graphics/Paint;" && it.name == "setColor"
            } == true
        }
        check(setColors.isNotEmpty()) { "No fill color found in the Valdi background" }
        // Last first, so that earlier indices stay valid.
        setColors.asReversed().forEach { (index, instruction) ->
            val color = (instruction as Instruction35c).registerD
            draw.addInstructions(
                index,
                """
                    invoke-static {v$color}, $AMOLED->fill(I)I
                    move-result v$color
                """,
            )
        }
    }
}
