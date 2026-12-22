package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.dex.Opcode

internal const val CANVAS = "Landroid/graphics/Canvas;"
private const val RECT = "Landroid/graphics/Rect;"

/**
 * Everything that Compose draws goes through these two. Compose's own classes are obfuscated and keep no
 * strings, so they are recognized by what they hold.
 */
internal val composeCanvases =
    listOf(
        // Wraps Android's canvas: only the canvas, a rectangle and one more field.
        klass("composeCanvas") {
            hasInstanceField(CANVAS)
            hasInstanceField(RECT)
            custom { superclass == "Ljava/lang/Object;" && instanceFields.size == 3 }
        },
        // Draws texts with several styles.
        klass("textCanvas") {
            hasInstanceField(CANVAS)
            custom { superclass == CANVAS }
        },
    )

/** Vodafone's red. The app's list of colors starts with it. */
internal const val RED = 0xffe60000L

private val setColors =
    method("setColors") {
        literals(RED)
        name("<clinit>")
    }

internal val red =
    fieldTarget("red") {
        setColors.point { literal(RED) }.next { opcode(Opcode.SPUT_WIDE) }.field().ref
    }

/** Shows the animated logo on a red background. "**" selects all parts of the animation, to make them white. */
internal val startScreen =
    method("startScreen") {
        strings("**")
        accesses { owner(red.owner); name(red.name) }
    }

internal val appStart = methodOf("com.vodafone.selfservis.app.GlobalApplication", "onCreate")
