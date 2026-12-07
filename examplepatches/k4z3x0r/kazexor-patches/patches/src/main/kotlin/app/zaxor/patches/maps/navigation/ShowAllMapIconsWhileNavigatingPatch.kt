package app.zaxor.patches.maps.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.car.resolveLabelGenerator
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val FIND_HUB = "Lapp/danielthemaniel/patches/googlemaps/extension/FindHubOnCar;"
private const val NAV_ICONS = "Lapp/danielthemaniel/patches/googlemaps/extension/NavIcons;"
private const val STYLE_ENUM_MARKER = "Can not convert VersatileMapStyle: "

/**
 * Keeps place icons (restaurants, gas stations, shops) and personal pins (Home, Work, saved places,
 * Find Hub people) visible on the map during active turn-by-turn navigation on phone and Android Auto.
 * Toggleable live in Customization Hub.
 * Based on Dan1elTheMan1el/Morphe-Patches (GPL-3.0).
 */
@Suppress("unused")
val showMapIconsWhileNavigatingPatch = bytecodePatch(
    name = "Show all map icons while navigating",
    description = "Keeps place icons (restaurants, shops, gas stations) and your pins (Home, Work, saved places, " +
        "Find Hub people) on the map during navigation on phone and Android Auto. Toggleable in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, applicationStartHookPatch)

    execute {
        val styles = mutableListOf<String>()
        classDefForEach { c ->
            if (ownExtensionClass(c.type) || c.superclass != "Ljava/lang/Enum;") return@classDefForEach
            if (c.methods.any { m ->
                    m.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == STYLE_ENUM_MARKER
                    } == true
                }
            ) {
                styles += c.type
            }
        }
        val styleType = styles.singleOrNull() ?: throw PatchException("expected one map style enum, found $styles")
        val style = mutableClassDefBy(styleType)
        val paint = style.fields.filter { f ->
            !AccessFlags.STATIC.isSet(f.accessFlags) && f.type != styleType &&
                classDefByOrNull(f.type)?.superclass == "Ljava/lang/Enum;"
        }.singleOrNull() ?: throw PatchException("$styleType has no single paint style field")
        paint.accessFlags = paint.accessFlags and AccessFlags.FINAL.value.inv()

        val clinit = style.methods.singleOrNull { it.name == "<clinit>" }
            ?: throw PatchException("$styleType has no static initialiser")
        val returns = clinit.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        if (returns.isEmpty()) throw PatchException("$styleType's static initialiser has no return")
        returns.sortedDescending().forEach {
            clinit.addInstructions(
                it,
                """
                    const-class v0, $styleType
                    invoke-static { v0 }, $NAV_ICONS->navigationStyles(Ljava/lang/Class;)V
                """,
            )
        }

        val labels = resolveLabelGenerator()
        val toggle = mutableClassDefBy(labels.controller).methods.singleOrNull {
            it.name == labels.controllerToggle && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z")
        } ?: throw PatchException("${labels.controller} has no show/hide toggle")
        toggle.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $FIND_HUB->mapsShows(Ljava/lang/Object;Z)V
                invoke-static/range { p1 .. p1 }, $NAV_ICONS->shouldKeepPins(Z)Z
                move-result p1
            """,
        )

        markZaxorPatched("showNavIconsPatched")
    }
}
