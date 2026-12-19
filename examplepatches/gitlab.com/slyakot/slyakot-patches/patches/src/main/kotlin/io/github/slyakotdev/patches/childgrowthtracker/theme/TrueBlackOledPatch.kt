package io.github.slyakotdev.patches.childgrowthtracker.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import io.github.slyakotdev.patches.childgrowthtracker.shared.Constants.COMPATIBILITY_CHILD_GROWTH_TRACKER

/**
 * Material3 ColorScheme (Lyr0;) argument indices, in constructor declaration order.
 *
 * The first argument (index 0) is the instance itself, then each long argument takes two
 * consecutive registers. Only the dark ColorScheme built in Lrr;.<clinit> is changed; the light
 * scheme is built afterwards from different Lxx fields and is left untouched.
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

@Suppress("unused")
val trueBlackOledPatch = patch(
    name = "True black OLED",
    description = "Uses pure black (#000000) for dark-theme backgrounds, surfaces, containers, " +
        "top and bottom bars, and the dark splash screen instead of dark blue-grey.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHILD_GROWTH_TRACKER)

    execute {
        // 1. Use #000000 for every neutral surface token of the dark Material3 ColorScheme.
        //    This leaves text, icons, primary/secondary accents, errors and outlines untouched.
        //    surfaceTint is also black so tonal elevation/shadow blending cannot tint the black
        //    surface back towards dark blue-grey.
        val themeClass = mutableClassDefBy("Lrr;")
        val themeInitializer = themeClass.methods.single { it.name == "<clinit>" }
        val themeInstructions = themeInitializer.implementation!!.instructions

        val colorSchemeConstructorIndex = themeInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_DIRECT_RANGE &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.startsWith("Lyr0;-><init>") == true
        }
        check(colorSchemeConstructorIndex >= 0) {
            "Could not locate the dark ColorScheme constructor call in Lrr;.<clinit>"
        }
        val colorSchemeCall = themeInstructions[colorSchemeConstructorIndex] as RegisterRangeInstruction
        val colorSchemeStart = colorSchemeCall.startRegister
        check(colorSchemeCall.registerCount == 97) {
            "Unexpected ColorScheme constructor register count: ${colorSchemeCall.registerCount}"
        }

        // Use temporary registers so the patcher can allocate/free registers safely.
        val moveBlackToSurfaces = DARK_SCHEME_BLACK_INDICES.joinToString("\n") { index ->
            val register = colorSchemeStart + 1 + 2 * index
            "move-wide/from16 v$register, t0"
        }
        themeInitializer.addInstructions(
            colorSchemeConstructorIndex,
            """
                const-wide t0, 0xff000000L
                invoke-static {t0, t1}, Lk63;->g(J)J
                move-result-wide t0
                $moveBlackToSurfaces
            """.trimIndent(),
        )

        // 2. The app's custom ThemedAppColors object (Lur0;->x0:Lvd6;) paints the top app bar and
        //    bottom navigation bar with #121318 and #1F1F25. Replace those two constructor
        //    arguments (#000000) while it is built in Lur0;.<clinit>. Parameter order:
        //    a=signInButtonBackground, b=signInButtonOutline, c=girl, d=boy, e=topAppBar,
        //    f=onTopAppBar, g=bottomNavBar, h=os, i=isDarkMode, j=disabledThumbColor.
        val colorClass = mutableClassDefBy("Lur0;")
        val colorInitializer = colorClass.methods.single { it.name == "<clinit>" }
        val colorInstructions = colorInitializer.implementation!!.instructions
        val x0StoreIndex = colorInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.SPUT_OBJECT &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == "Lur0;->x0:Lvd6;"
        }
        check(x0StoreIndex >= 0) {
            "Could not locate Lur0;->x0 initialization"
        }
        val x0ConstructorIndex = (x0StoreIndex - 1 downTo 0).firstOrNull { index ->
            val instruction = colorInstructions[index]
            instruction.opcode == Opcode.INVOKE_DIRECT_RANGE &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.startsWith("Lvd6;-><init>") == true
        }
        check(x0ConstructorIndex != null) {
            "Could not locate the ThemedAppColors constructor call in Lur0;.<clinit>"
        }
        val x0Call = colorInstructions[x0ConstructorIndex] as RegisterRangeInstruction
        check(x0Call.registerCount == 19) {
            "Unexpected ThemedAppColors constructor register count: ${x0Call.registerCount}"
        }
        val topAppBarRegister = x0Call.startRegister + 1 + 2 * 4
        val bottomNavBarRegister = x0Call.startRegister + 1 + 2 * 6

        colorInitializer.addInstructions(
            x0ConstructorIndex,
            """
                const-wide t0, 0xff000000L
                invoke-static {t0, t1}, Lk63;->g(J)J
                move-result-wide t0
                move-wide/from16 v$topAppBarRegister, t0
                move-wide/from16 v$bottomNavBarRegister, t0
            """.trimIndent(),
        )

        // 3. Match the Android 12+ splash screen in dark mode to pure black instead of #121318.
        resourceXml("res/values-night-v31/styles.xml").use { styles ->
            val startingStyle = styles.elements("style").single { style ->
                style.attribute("name") == "Theme.MyApp.Starting"
            }
            startingStyle.elements("item").single { item ->
                item.attribute("name") == "android:windowSplashScreenBackground"
            }.text = "#ff000000"
        }
    }
}
