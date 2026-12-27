package io.github.slyakotdev.patches.childgrowthtracker.theme

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.slyakotdev.patches.childgrowthtracker.misc.installValidationBypassPatch
import io.github.slyakotdev.patches.childgrowthtracker.shared.Constants.COMPATIBILITY_CHILD_GROWTH_TRACKER

/**
 * Material3 ColorScheme argument indices, in constructor declaration order.
 *
 * The first register of the call is the instance itself, then each color takes two registers.
 */
private val DARK_SCHEME_BLACK_INDICES = listOf(
    13, // background
    15, // surface
    17, // surfaceVariant
    19, // surfaceTint (otherwise copied from primary and blended into elevated surfaces)
    29, // surfaceBright
    30, // surfaceDim
    31, // surfaceContainer
    32, // surfaceContainerHigh
    33, // surfaceContainerHighest
    34, // surfaceContainerLow
    35, // surfaceContainerLowest
)

/** `Color.Black`: Compose keeps the sRGB value of a color in the upper 32 bits. */
private const val COMPOSE_BLACK = "0xff00000000000000L"

@Suppress("unused")
val trueBlackOledPatch = patch(
    name = "True black OLED",
    description = "Uses pure black (#000000) for dark-theme backgrounds, surfaces, containers, " +
        "top and bottom bars, home screen widgets and the dark splash screen instead of dark blue-grey.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHILD_GROWTH_TRACKER)

    dependsOn(installValidationBypassPatch)

    execute {
        // 1. Use #000000 for every neutral surface token of the dark Material3 ColorScheme.
        //    This leaves text, icons, primary/secondary accents, errors and outlines untouched.
        //    surfaceTint is also black so tonal elevation/shadow blending cannot tint the black
        //    surface back towards dark blue-grey. Only the dark scheme calls the full constructor
        //    from a static initializer; the light one goes through a factory with defaults.
        val colorScheme = classDefByStrings("ColorScheme(primary=", StringComparisonType.STARTS_WITH).single().type
        val schemeInitializer = staticInitializersConstructing(colorScheme).single()
        val schemeCallIndex = schemeInitializer.constructorCalls(colorScheme).single()
        schemeInitializer.blackenArguments(schemeCallIndex, 97, DARK_SCHEME_BLACK_INDICES)

        // 2. The app's own ThemedAppColors paint the top app bar and bottom navigation bar with
        //    #121318 and #1F1F25. Constructor parameters: 0 signInButtonBackground,
        //    1 signInButtonOutline, 2 girl, 3 boy, 4 topAppBar, 5 onTopAppBar, 6 bottomNavBar,
        //    then os, isDarkMode and disabledThumbColor.
        val themedColors = classDefByStrings("ThemedAppColors(", StringComparisonType.STARTS_WITH).single().type
        val colorInitializer = staticInitializersConstructing(themedColors).single()
        val darkCalls = colorInitializer.constructorCalls(themedColors).filter { index ->
            val isDarkModeRegister = colorInitializer.rangeCall(index).startRegister + 1 + 2 * 7 + 1
            colorInitializer.implementation!!.instructions.take(index).last { instruction ->
                (instruction as? OneRegisterInstruction)?.registerA == isDarkModeRegister &&
                    instruction is NarrowLiteralInstruction
            }.let { (it as NarrowLiteralInstruction).narrowLiteral == 1 }
        }
        check(darkCalls.isNotEmpty()) { "Could not locate the dark ThemedAppColors" }
        darkCalls.asReversed().forEach { colorInitializer.blackenArguments(it, 19, listOf(4, 6)) }

        // 3. Match the Android 12+ splash screen in dark mode to pure black instead of #121318.
        resourceXml("res/values-night-v31/styles.xml").use { styles ->
            val startingStyle = styles.elements("style").single { style ->
                style.attribute("name") == "Theme.MyApp.Starting"
            }
            startingStyle.elements("item").single { item ->
                item.attribute("name") == "android:windowSplashScreenBackground"
            }.text = "#ff000000"
        }

        // 4. Home screen widget background (A.2026.12.15 and newer). On Android 12+ the default is a
        //    tint of the wallpaper color.
        for (file in listOf("res/values-night/colors.xml", "res/values-night-v31/colors.xml")) {
            resourceXmlOrNull(file)?.use { colors ->
                for (name in listOf("widget_background", "glance_colorWidgetBackground")) {
                    colors.resourceOrNull(name)?.text = "#ff000000"
                }
            }
        }
    }
}

private fun staticInitializersConstructing(type: String): List<MutableMethod> {
    val classes = mutableListOf<String>()
    classDefForEach { classDef ->
        val initializer = classDef.methods.firstOrNull { it.name == "<clinit>" }
        if (initializer != null && initializer.constructorCalls(type).isNotEmpty()) classes += classDef.type
    }
    return classes.map { name -> mutableClassDefBy(name).methods.single { it.name == "<clinit>" } }
}

private fun Method.constructorCalls(type: String): List<Int> =
    implementation?.instructions?.withIndex()?.filter { (_, instruction) ->
        instruction.opcode == Opcode.INVOKE_DIRECT_RANGE &&
            instruction.getReference<MethodReference>()?.let { it.definingClass == type && it.name == "<init>" } == true
    }?.map { it.index }.orEmpty()

private fun Method.rangeCall(index: Int) =
    implementation!!.instructions.elementAt(index) as RegisterRangeInstruction

/** Sets the color arguments at [arguments] of the constructor call at [callIndex] to black. */
private fun MutableMethod.blackenArguments(callIndex: Int, registerCount: Int, arguments: List<Int>) {
    val call = rangeCall(callIndex)
    check(call.registerCount == registerCount) {
        "Unexpected constructor register count: ${call.registerCount}"
    }
    addInstructions(
        callIndex,
        arguments.joinToString("\n") { "const-wide v${call.startRegister + 1 + 2 * it}, $COMPOSE_BLACK" },
    )
}
