package me.toidicakhia.patches.wifikey

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

private const val DARK_MODE_CLASS = "Lme/toidicakhia/extension/wifikey/WiFiKeyDarkMode;"
private const val WIFI_KEY_THEME_CLASS = "Lcom/halo/wifikey/wkui/theme/WifiKeyThemeKt;"
private const val EXTENDED_COLORS_CLASS = "Lcom/halo/wifikey/wkui/theme/ExtendedColorsKt;"
private const val MATERIAL_THEME_CLASS = "Landroidx/compose/material3/MaterialThemeKt;"

/**
 * Synthetic Compose lambda in the app's theme file. Case 2 invokes
 * MaterialTheme with {@code WifiKeyThemeKt.a} (the static light ColorScheme),
 * which is where the dark palette is substituted.
 */
private val wifiKeyComposeThemeLambdaFingerprint = Fingerprint(
    definingClass = "Landroidx/compose/foundation/layout/l;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        var hasThemeField = false
        var hasMaterialTheme = false
        method.implementation?.instructions?.forEach { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            if (reference is FieldReference) {
                if (reference.definingClass == WIFI_KEY_THEME_CLASS && reference.name == "a") {
                    hasThemeField = true
                }
            } else if (reference is MethodReference) {
                if (reference.definingClass == MATERIAL_THEME_CLASS && reference.name == "b") {
                    hasMaterialTheme = true
                }
            }
        }
        hasThemeField && hasMaterialTheme
    },
)

/**
 * WifiKeyTheme composable, which provides ExtendedColorsKt.a through a
 * CompositionLocal. Substituting it makes the extended palette follow dark
 * mode too.
 */
private val wifiKeyComposeThemeWrapperFingerprint = Fingerprint(
    definingClass = WIFI_KEY_THEME_CLASS,
    name = "a",
    parameters = listOf(
        "Landroidx/compose/runtime/internal/ComposableLambdaImpl;",
        "Landroidx/compose/runtime/Composer;",
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            val field = ((instruction as? ReferenceInstruction)?.reference as? FieldReference)
            field?.definingClass == EXTENDED_COLORS_CLASS && field.name == "a"
        } == true
    },
)

@Suppress("unused")
val wifiKeyFollowSystemDarkModePatch = patch(
    name = "Follow system dark mode",
    description = "Lets the app follow the system dark mode setting: forces the AppCompat night mode to " +
        "FOLLOW_SYSTEM, swaps the Compose Material and extended colour schemes to dark palettes and " +
        "recolours native views, custom backgrounds and dialog windows while dark mode is enabled " +
        "(restoring the stock light colours when the system switches back).",
    default = false,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val method = WiFiKeyAppOnCreateFingerprint.matchSingle().method
        val instructions = method.implementation?.instructions
            ?: throw PatchException("WifiApp.onCreate has no implementation")
        val fieldIndex = instructions.indexOfFirst { instruction ->
            val field = ((instruction as? ReferenceInstruction)?.reference as? FieldReference)
            field?.definingClass == "Landroidx/appcompat/app/AppCompatDelegate;" && field.name == "b"
        }
        if (fieldIndex == -1) {
            throw PatchException("Could not find AppCompatDelegate night-mode assignment in WifiApp.onCreate")
        }
        val constIndex = (fieldIndex + 1 until minOf(fieldIndex + 8, instructions.size)).firstOrNull { index ->
            val candidate = instructions[index] as? BuilderInstruction11n
            candidate?.opcode == Opcode.CONST_4 && candidate.narrowLiteral == 1
        } ?: throw PatchException("Could not find forced night-mode constant in WifiApp.onCreate")
        val constant = instructions[constIndex] as BuilderInstruction11n
        // Keep the stock MODE_NIGHT_NO (1) when the Extra switch is off, and
        // follow the system (-1) while it is on.
        method.replaceInstructions(
            constIndex,
            """
                invoke-static {p0}, $DARK_MODE_CLASS->defaultNightMode(Landroid/content/Context;)I
                move-result v${constant.registerA}
            """.trimIndent(),
        )
        method.addInstructions(
            0,
            "invoke-static {p0}, $DARK_MODE_CLASS->install(Landroid/content/Context;)V",
        )

        // Compose MaterialTheme(colorScheme = WifiKeyThemeKt.a).
        val themeLambda = wifiKeyComposeThemeLambdaFingerprint.matchSingle().method
        val lambdaInstructions = themeLambda.implementation?.instructions?.toList()
            ?: throw PatchException("Compose theme lambda has no implementation")
        val materialThemeIndex = lambdaInstructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == MATERIAL_THEME_CLASS && reference.name == "b"
        }
        if (materialThemeIndex == -1) {
            throw PatchException("Could not find MaterialTheme call in Compose theme lambda")
        }
        var themeFieldIndex = -1
        for (index in materialThemeIndex - 1 downTo maxOf(0, materialThemeIndex - 12)) {
            val reference = (lambdaInstructions[index] as? ReferenceInstruction)?.reference
            if (reference is FieldReference &&
                reference.definingClass == WIFI_KEY_THEME_CLASS &&
                reference.name == "a"
            ) {
                themeFieldIndex = index
                break
            }
        }
        if (themeFieldIndex == -1) {
            throw PatchException("Could not find WifiKeyThemeKt ColorScheme load before MaterialTheme")
        }
        val schemeInstruction = lambdaInstructions[themeFieldIndex]
        val schemeRegister = (schemeInstruction as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Unexpected ColorScheme load instruction")
        themeLambda.addInstructions(
            themeFieldIndex + 1,
            """
            invoke-static {v$schemeRegister}, $DARK_MODE_CLASS->colorScheme(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$schemeRegister
            check-cast v$schemeRegister, Landroidx/compose/material3/ColorScheme;
            """.trimIndent(),
        )

        // ExtendedColors provided by WifiKeyTheme.
        val themeWrapper = wifiKeyComposeThemeWrapperFingerprint.matchSingle().method
        val wrapperInstructions = themeWrapper.implementation?.instructions?.toList()
            ?: throw PatchException("Compose theme wrapper has no implementation")
        val extendedIndex = wrapperInstructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            reference is FieldReference &&
                reference.definingClass == EXTENDED_COLORS_CLASS &&
                reference.name == "a"
        }
        if (extendedIndex == -1) {
            throw PatchException("Could not find ExtendedColors load in Compose theme wrapper")
        }
        val extendedRegister = (wrapperInstructions[extendedIndex] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Unexpected ExtendedColors load instruction")
        themeWrapper.addInstructions(
            extendedIndex + 1,
            """
            invoke-static {v$extendedRegister}, $DARK_MODE_CLASS->extendedColors(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$extendedRegister
            """.trimIndent(),
        )
    }
}
