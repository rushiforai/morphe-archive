package app.danielthemaniel.patches.youtube

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS =
    "Lapp/danielthemaniel/patches/youtube/extension/HideLiveStreamReplays;"

/** Key of the switch. Must match HideLiveStreamReplays.KEY in the extension. */
private const val SETTING_KEY = "danielthemaniel_hide_live_stream_replays"

/**
 * Morphe's element hook. Morphe clones YouTube's element parser into this helper and turns the
 * original method into: parse with the helper, run the element hooks on the bytes, return them.
 */
private const val ELEMENT_PARSER_HELPER_METHOD = "patch_parseNewElement"

/** Called by Morphe's element hook after the element hooks, on YouTube. */
private const val ELEMENT_PARSER_EXTENSION_CLASS =
    "Lapp/morphe/extension/shared/patches/ElementProtoParserPatch;"
private const val SET_HOOKED_ELEMENT_METHOD = "setHookedElement"

/**
 * Morphe's add-on settings declaration (SettingsPatch.ADD_ON_PREFERENCES_FILE_PATH). Morphe's
 * settings patch merges it into its preference screens when it finalizes, then removes it.
 */
private const val ADD_ON_PREFERENCES_FILE = "morphe_addon_prefs.xml"
private const val ADD_ON_PREFERENCES_ROOT = "morphe-add-on-preferences"

/**
 * Placed right after Morphe's own "Hide live streams" (Feed > Shelves). That category sorts by
 * title, and "Hide live stream replays" sorts right before "Hide live streams", so they stay together.
 */
private val ADD_ON_PREFERENCES = """
    <screen after="morphe_hide_live_streams">
        <SwitchPreference
            android:key="$SETTING_KEY"
            android:title="Hide live stream replays"
            android:summaryOn="Past live streams (Streamed … ago) are hidden in the Subscriptions feed"
            android:summaryOff="Past live streams are shown in the Subscriptions feed"
            android:defaultValue="false" />
    </screen>
""".trimIndent()

@Suppress("unused")
val hideLiveStreamReplaysPatch = patch(
    name = "Hide live stream replays",
    description = "Adds a setting to hide past live streams (\"Streamed … ago\") from the " +
        "Subscriptions feed, under Morphe settings > Feed. Needs Morphe's YouTube patches, " +
        "including \"Hide layout components\".",
    default = true,
) {
    extendWith("extensions/youtube.dex")
    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        // Declare the switch for Morphe's settings. Another add-on may have declared its own
        // preferences already, so add to the declaration instead of replacing it.
        val declaration = resourceFile(ADD_ON_PREFERENCES_FILE, copy = false)
        val closingTag = "</$ADD_ON_PREFERENCES_ROOT>"
        val existing = declaration.takeIf { it.isFile }?.readText().orEmpty()

        if (existing.contains(closingTag)) {
            if (!existing.contains("\"$SETTING_KEY\"")) {
                declaration.writeText(
                    existing.replaceFirst(closingTag, "$ADD_ON_PREFERENCES\n$closingTag"),
                )
            }
        } else {
            declaration.parentFile?.mkdirs()
            declaration.writeText(
                buildString {
                    appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
                    appendLine(
                        """<$ADD_ON_PREFERENCES_ROOT xmlns:android="http://schemas.android.com/apk/res/android">""",
                    )
                    appendLine(ADD_ON_PREFERENCES)
                    appendLine(closingTag)
                },
            )
        }
    }

    // Morphe's patches add the element hook and its own hooks when they execute, in an order this
    // bundle cannot control. Every patch has executed by the time any of them finalizes.
    finalize {
        val parserClass = mutableClassDefByOrNull { classDef ->
            classDef is MutableClass && classDef.methods.any { it.name == ELEMENT_PARSER_HELPER_METHOD }
        } ?: throw PatchException(
            "Morphe's element hook was not found. Apply this patch together with Morphe's YouTube patches.",
        )

        val hookedMethod = parserClass.methods.firstOrNull { method ->
            method.name != ELEMENT_PARSER_HELPER_METHOD &&
                method.implementation?.instructions?.any { instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    reference?.definingClass == parserClass.type &&
                        reference.name == ELEMENT_PARSER_HELPER_METHOD
                } == true
        } ?: throw PatchException("Morphe's element hook method was not found")

        val instructions = hookedMethod.implementation!!.instructions.toList()

        // Run after Morphe's element hooks, which end with setHookedElement on YouTube.
        // Without it, the hooks end with the first return, which returns the hooked bytes.
        val insertIndex = instructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == ELEMENT_PARSER_EXTENSION_CLASS &&
                reference.name == SET_HOOKED_ELEMENT_METHOD
        }.takeIf { it >= 0 }
            ?: instructions.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }.takeIf { it >= 0 }
            ?: throw PatchException("Morphe's element hooks have no end")

        hookedMethod.addInstructions(
            insertIndex,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->onElementLoaded([B)[B
                move-result-object p0
            """,
        )
    }
}
