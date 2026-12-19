package app.dabrogost.patches.twitch.appearance

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import java.security.MessageDigest

private val darkSurfaceColors = listOf(
    "hinted_grey_1",
    "hinted_grey_2",
    "hinted_grey_3",
    "hinted_grey_4",
)

// Material 3 dark surface tokens used by dialogs, sheets and menus. Skipped if absent.
private val optionalDarkSurfaceColors = listOf(
    "m3_sys_color_dark_background",
    "m3_sys_color_dark_surface",
    "m3_sys_color_dark_surface_dim",
    "m3_sys_color_dark_surface_bright",
    "m3_sys_color_dark_surface_container",
    "m3_sys_color_dark_surface_container_high",
    "m3_sys_color_dark_surface_container_highest",
    "m3_sys_color_dark_surface_container_low",
    "m3_sys_color_dark_surface_container_lowest",
)

private val twitchAmoledBlackResourcesPatch = resourcePatch {
    compatibleWith(TWITCH_COMPATIBILITY)

    execute {
        val colorsFile = get("res/values/colors.xml", copy = true)
        if (!colorsFile.isFile) {
            throw PatchException("Could not find Twitch's color resources")
        }

        var xml = colorsFile.readText()
        for (colorName in darkSurfaceColors + optionalDarkSurfaceColors) {
            val colorEntry = Regex(
                "(<color\\s+name=\"${Regex.escape(colorName)}\"[^>]*>)(.*?)(</color>)",
                setOf(RegexOption.DOT_MATCHES_ALL),
            )
            val matches = colorEntry.findAll(xml).toList()
            if (matches.isEmpty() && colorName in optionalDarkSurfaceColors) continue
            if (matches.size != 1) {
                throw PatchException(
                    "Expected one dark color resource '$colorName', found ${matches.size}",
                )
            }
            xml = colorEntry.replace(xml) { match ->
                "${match.groupValues[1]}#000000${match.groupValues[3]}"
            }
        }
        colorsFile.writeText(xml)

        patchReactNativeBundle(get("assets/index.android.bundle", copy = true))
    }
}

// Twitch's React Native screens (home, settings, chat, login, dialogs) take their colors from
// hex strings in the Hermes bytecode string table, not from Android resources. Same-length
// in-place replacement keeps every offset valid; only the trailing SHA-1 needs refreshing.
private val reactNativeSurfaceColors = listOf("#0e0e10", "#18181b", "#1f1f23", "#26262c")

private fun patchReactNativeBundle(bundle: java.io.File) {
    if (!bundle.isFile) {
        throw PatchException("Could not find Twitch's React Native bundle")
    }

    val data = bundle.readBytes()
    val replacement = "#000000".toByteArray(Charsets.US_ASCII)
    var replaced = 0

    // Hermes packs strings back-to-back without null terminators (lengths live in a separate
    // metadata table), so the byte immediately after a 7-byte "#rrggbb" literal can be any
    // ASCII character from the next string, including a hex digit. Match the 7-byte token
    // directly instead of checking a trailing boundary.
    for (color in reactNativeSurfaceColors) {
        val needle = color.toByteArray(Charsets.US_ASCII)
        var i = 0
        while (i <= data.size - needle.size) {
            var match = true
            for (j in needle.indices) {
                if (data[i + j].toInt().toChar().lowercaseChar() != needle[j].toInt().toChar()) {
                    match = false
                    break
                }
            }
            if (match) {
                replacement.copyInto(data, i)
                replaced++
                i += needle.size
            } else {
                i++
            }
        }
    }

    if (replaced == 0) {
        throw PatchException("Found no surface colors in Twitch's React Native bundle")
    }

    // Hermes bytecode ends with a SHA-1 of everything before it.
    val hashOffset = data.size - 20
    MessageDigest.getInstance("SHA-1").digest(data.copyOfRange(0, hashOffset))
        .copyInto(data, hashOffset)
    bundle.writeBytes(data)
}

private val composeSurfaceColors = setOf(0xFF0E0E10L, 0xFF18181BL, 0xFF1F1F23L, 0xFF26262CL)

// Some screens (e.g. the discovery feed host and the native Compose palette) hardcode the
// surface colors in bytecode, so those literals are rewritten to pure black as well.
@Suppress("unused")
val twitchAmoledBlackPatch = bytecodePatch(
    name = "Twitch AMOLED Black",
    description = "Replaces Twitch's dark gray base and elevated surfaces with pure black.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(twitchAmoledBlackResourcesPatch)

    execute {
        val targets = mutableListOf<Pair<com.android.tools.smali.dexlib2.iface.ClassDef, String>>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val impl = method.implementation ?: continue
                if (impl.instructions.any { composeLiteral(it) != null }) {
                    targets += classDef to method.name + method.parameterTypes.joinToString("", "(", ")") +
                        method.returnType
                }
            }
        }

        var replaced = 0
        for ((classDef, signature) in targets) {
            val mutableClass = mutableClassDefBy(classDef)
            val method = mutableClass.methods.first {
                it.name + it.parameterTypes.joinToString("", "(", ")") + it.returnType == signature
            }
            val impl = method.implementation ?: continue
            impl.instructions.forEachIndexed { index, instruction ->
                val literal = composeLiteral(instruction) ?: return@forEachIndexed
                val register = (instruction as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)
                    .registerA
                val smali = if (literal.second) {
                    "const-wide v$register, 0xFF000000L"
                } else {
                    "const v$register, -0x1000000"
                }
                method.replaceInstruction(index, smali)
                replaced++
            }
        }

        if (replaced == 0) {
            throw PatchException("Found no hardcoded surface colors in Twitch's bytecode")
        }
    }
}

/** Returns (value, isWide) when [instruction] loads one of the surface colors, else null. */
private fun composeLiteral(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction): Pair<Long, Boolean>? {
    val literal = (instruction as? com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction)
        ?.wideLiteral ?: return null
    return when (instruction.opcode) {
        com.android.tools.smali.dexlib2.Opcode.CONST_WIDE ->
            if (literal in composeSurfaceColors) literal to true else null
        com.android.tools.smali.dexlib2.Opcode.CONST ->
            if ((literal and 0xFFFFFFFFL) in composeSurfaceColors) literal to false else null
        else -> null
    }
}