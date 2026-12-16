package dev.syrup.tekelsilen.patches.vodafone.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.methodOf
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch
import org.w3c.dom.Element

private const val APP_COMPAT_DELEGATE = "Landroidx/appcompat/app/v;"

private const val DARK_MODE = "Ldev/syrup/tekelsilen/extension/DarkMode;"
private const val PAINT = "Landroid/graphics/Paint;"
private const val BITMAP = "Landroid/graphics/Bitmap;"
private const val PATH = "Landroid/graphics/Path;"

/** Everything that Compose draws goes through these two. */
private const val COMPOSE_CANVAS = "Lp3/c;"
private const val COMPOSE_TEXT_CANVAS = "Lu4/k;"

/** What is shown while the app starts. */
private const val START_THEME = "AppTheme.App.Starting"
private const val START_COLOR = "tekel_silen_start"
private const val START_SCREEN = "Lvy/e;"
private const val RED = "Lfq/a;->a:J"

private const val FORCE_DARK = "android:forceDarkAllowed"

/** The theme that all light themes of the app are based on. */
private const val LIGHT_THEME = "Platform.AppCompat.Light"

/**
 * Pictures that the app has a night version of. Those are leftovers of a shared library that do not fit the app,
 * like a red background for cards.
 */
private val nightDrawables = listOf(
    "bg_red_button_rounded_corners",
    "bg_secondary_button_with_stroke_selector",
    "bg_tertiary_button_selector",
    "btn_red_primary_txt_color",
    "btn_secondary_stroke_txt_color",
    "ic_arrow_left",
    "ic_arrow_right_group_item",
    "ic_business_account",
    "ic_chevron_right",
    "ic_close",
    "ic_close_circle",
    "ic_personal_account",
    "ic_progress_step_active",
    "ic_progress_step_inactive",
    "ic_progress_step_selected",
    "ic_refresh",
    "ic_remove_user_success",
    "ic_step_active",
    "ic_step_inactive",
    "ic_step_selected",
    "ic_tick_solution_shakefinder_green",
    "ic_tobi_less_default_icon",
    "ic_toggle_off",
    "ic_toggle_on",
    "ic_warning_hi",
    "quick_action_background",
    "sub_tray_background_rounded",
    "sub_tray_locked_background_rounded",
    "vf_waves_red_selector",
)

@Suppress("unused")
val darkModePatch =
    patch(
        name = "Dark mode",
        description = "Darkens the app while the dark theme of the phone is on, or as chosen in the settings. " +
            "Needs Android 10 or newer.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("dark_mode")

            document("res/values/styles.xml").use { styles ->
                val elements = styles.getElementsByTagName("style")
                val light =
                    (0 until elements.length).map { elements.item(it) as Element }
                        .firstOrNull { it.getAttribute("name") == LIGHT_THEME }
                        ?: throw PatchException("$LIGHT_THEME not found")
                light.appendChild(
                    styles.createElement("item").apply {
                        setAttribute("name", FORCE_DARK)
                        textContent = "true"
                    },
                )
            }

            // The app turns it off again for most of its own themes.
            document("res/values-v29/styles.xml").use { styles ->
                val items = styles.getElementsByTagName("item")
                (0 until items.length).map { items.item(it) as Element }
                    .filter { it.getAttribute("name") == FORCE_DARK }
                    .ifEmpty { throw PatchException("No $FORCE_DARK found") }
                    .forEach { it.textContent = "true" }
            }

            nightDrawables.forEach {
                resourceFile("res/drawable/$it.xml").copyTo(resourceFile("res/drawable-night/$it.xml"), overwrite = true)
            }

            darkenStartScreen()

            // At the start, the app sets the night mode of AppCompat to "always light". The extension decides instead.
            methodOf("Lcom/vodafone/selfservis/app/GlobalApplication;", "onCreate").apply {
                val index =
                    instructions.indexOfFirst {
                        it.opcode == Opcode.SPUT &&
                            ((it as ReferenceInstruction).reference as FieldReference).definingClass == APP_COMPAT_DELEGATE
                    }
                if (index < 0) throw PatchException("The app does not set a night mode")
                val mode = getInstruction<OneRegisterInstruction>(index).registerA
                addInstructions(
                    index,
                    """
                        invoke-static/range { p0 .. p0 }, $DARK_MODE->watch(Landroid/app/Application;)I
                        move-result v$mode
                    """,
                )
                // The app uses the same register as "true" afterwards.
                addInstructions(index + 3, "const/4 v$mode, 0x1")
            }

            // Compose does not allow darkening, and it would not work well either. The colors are changed while drawing.
            listOf(COMPOSE_CANVAS, COMPOSE_TEXT_CANVAS).forEach { adaptPaints(it) }
        }
    }

/** Makes the background dark instead of red while the app starts. */
private fun darkenStartScreen() {
    document("res/values/colors.xml").use { colors ->
        colors.documentElement.appendChild(
            colors.createElement("color").apply {
                setAttribute("name", START_COLOR)
                textContent = "@color/red_approx"
            },
        )
    }
    // The app has no colors for the night yet.
    val nightColors = resourceFile("res/values-night/colors.xml")
    if (nightColors.exists()) throw PatchException("The app has night colors now")
    nightColors.parentFile.mkdirs()
    nightColors.writeText(
        """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
                <color name="$START_COLOR">#1b1b1b</color>
            </resources>
        """.trimIndent(),
    )

    document("res/values/styles.xml").use { styles ->
        val items = styles.getElementsByTagName("item")
        (0 until items.length).map { items.item(it) as Element }
            .filter {
                it.getAttribute("name") == "windowSplashScreenBackground" &&
                    (it.parentNode as Element).getAttribute("name") == START_THEME
            }
            .ifEmpty { throw PatchException("$START_THEME has no background") }
            .forEach { it.textContent = "@color/$START_COLOR" }
    }

    // Afterwards, the app shows an animated logo on the same red.
    var count = 0
    mutableClassDefBy(START_SCREEN).methods.forEach { method ->
        val colors =
            method.implementation?.instructions?.withIndex()?.filter {
                (it.value as? ReferenceInstruction)?.reference?.toString() == RED
            }.orEmpty()
        colors.reversed().forEach { (index, color) ->
            val register = (color as OneRegisterInstruction).registerA
            method.addInstructions(
                index + 1,
                """
                    invoke-static/range { v$register .. v${register + 1} }, $DARK_MODE->startColor(J)J
                    move-result-wide v$register
                """,
            )
            count++
        }
    }
    if (count == 0) throw PatchException("The start screen is not red")
}

/** Passes the paint of everything that a class draws through the extension. */
private fun adaptPaints(classType: String) {
    var count = 0
    mutableClassDefBy(classType).methods.forEach { method ->
        val calls = method.implementation?.instructions?.withIndex()?.toList().orEmpty()
        // From the end, so that the positions of the calls before it stay the same.
        calls.reversed().forEach { (index, call) ->
            val target = (call as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEach
            if (target.definingClass != "Landroid/graphics/Canvas;") return@forEach
            if (target.parameterTypes.lastOrNull()?.toString() != PAINT) return@forEach

            val registers =
                when (call) {
                    is FiveRegisterInstruction ->
                        call.run { listOf(registerC, registerD, registerE, registerF, registerG) }.take(call.registerCount)
                    is RegisterRangeInstruction -> List(call.registerCount) { call.startRegister + it }
                    else -> throw PatchException("Unexpected call in $classType")
                }
            val paint = registers.last()
            val first = target.parameterTypes.first().toString()
            val (name, type) =
                when {
                    target.name.startsWith("drawText") || target.name == "drawPosText" -> "text" to ""
                    target.name == "drawBitmap" && first == BITMAP -> "picture" to BITMAP
                    target.name == "drawPath" -> "path" to PATH
                    target.name.startsWith("drawLine") -> "line" to ""
                    target.name in setOf("drawRect", "drawRoundRect", "drawCircle", "drawOval", "drawArc") -> "shape" to ""
                    else -> return@forEach
                }
            val adapt =
                if (type.isEmpty()) {
                    "invoke-static/range { v$paint .. v$paint }, $DARK_MODE->$name($PAINT)$PAINT"
                } else {
                    "invoke-static { v${registers[1]}, v$paint }, $DARK_MODE->$name($type$PAINT)$PAINT"
                }
            // The app jumps straight to some of these calls. The jumps have to end before the added instructions,
            // so the call is moved behind them.
            val implementation = method.implementation!!
            val draw = implementation.instructions[index]
            method.replaceInstruction(index, "nop")
            method.addInstructions(index + 1, "$adapt\nmove-result-object v$paint")
            implementation.addInstruction(index + 3, draw)
            count++
        }
    }
    if (count == 0) throw PatchException("$classType does not draw anything")
}
