package app.schweizerle.patches.beeper.glass

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal const val COLOR_SCHEME_COLOR_COUNT = 48
internal const val THEME_CALL = "Lakd;->a(Lbkd;Lje5;Lqg2;II)V"

/**
 * Constructor of Material 3's ColorScheme: 48 colors, each a Compose Color packed into a long.
 * No other class of the app has a constructor of exactly 48 longs.
 */
internal object ColorSchemeConstructorFingerprint : Fingerprint(
    name = "<init>",
    parameters = List(COLOR_SCHEME_COLOR_COUNT) { "J" },
)

/** Beeper's theme: (settings, content, composer, flags, defaults). Its last lambda gets the finished scheme. */
internal object ThemeFingerprint : Fingerprint(
    definingClass = "Lakd;",
    returnType = "V",
    parameters = listOf("Lbkd;", "Lje5;", "Lqg2;", "I", "I"),
    filters = listOf(
        // LocalThemeConfig provides settings
        methodCall(smali = "Lhtc;->a(Ljava/lang/Object;)Lwta;"),
        methodCall(smali = "Lgvb;-><init>(Ljava/lang/Object;ILjava/lang/Object;)V"),
    ),
)

/** The content of the main window and of a chat bubble's window. They set the theme everything else sits in. */
internal class RootThemeFingerprint(owner: String) : Fingerprint(
    definingClass = owner,
    filters = listOf(methodCall(smali = THEME_CALL)),
    custom = { method, _ -> method.name == "invoke" },
)
