package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.dex.methodRef
import app.reseam.patch.dex.parameterTypes

private const val CANVAS = "Landroid/graphics/Canvas;"
private const val RECT = "Landroid/graphics/Rect;"
internal const val PAINT = "Landroid/graphics/Paint;"

/**
 * Compose draws everything but texts through this. Its classes are obfuscated and keep no strings, so it is
 * recognized by what it holds: Android's canvas, a rectangle and one more field.
 */
internal val composeCanvas =
    klass("composeCanvas") {
        hasInstanceField(CANVAS)
        hasInstanceField(RECT)
        custom { instanceFields.size == 3 }
    }

/**
 * Where it passes a drawing on to Android. Its own methods take a paint of Compose, in which Android's paint is
 * hidden in an untyped field, and Android's Canvas can not be hooked. Only these calls have Android's paint, and
 * their names stay the same.
 */
internal val composeDrawings =
    composeCanvas.methods { calls { owner(CANVAS) } }.points("drawing") {
        where { methodRef?.let { it.definingClass == CANVAS && PAINT in it.parameterTypes } == true }
    }

/** Compose draws texts with several styles through this. It overrides Android's canvas, so its methods keep their names. */
internal val textCanvas =
    klass("textCanvas") {
        hasInstanceField(CANVAS)
        extends(CANVAS)
    }

internal val textDrawings = textCanvas.methods { hasParam(PAINT) }

/** Shows the animated logo on a red background. "**" selects all parts of the animation, to make them white. */
internal val startScreen =
    method("startScreen") {
        strings("**")
        inClass(klass("startPage") { strings("startInAppUpdate") })
    }

/** Gives a part of a Compose screen its background color. Like the start screen, it takes a Modifier. */
internal val setBackground =
    method("setBackground") {
        calledBy(startScreen)
        hasParam(Type.Long)
        custom { parameterTypes.any { it in startScreen.parameterTypes } }
    }

internal val appStart = methodOf("com.vodafone.selfservis.app.GlobalApplication", "onCreate")

/** AppCompat's implementation of its delegate. Its superclass holds the night mode of the whole app. */
private val appCompatDelegate =
    klass("appCompatDelegate") {
        implements("Landroid/view/LayoutInflater\$Factory2;")
        strings("AppCompatDelegate")
    }

/** The night mode of AppCompat, which the app sets to "always light" when it starts. */
internal val nightMode =
    appStart.field("nightMode") {
        owner(appCompatDelegate.classDef.superclass!!)
        type(Type.Int)
    }
