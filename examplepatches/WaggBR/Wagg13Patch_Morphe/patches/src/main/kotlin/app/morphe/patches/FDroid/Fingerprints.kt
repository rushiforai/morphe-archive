package app.morphe.patches.fdroid

import app.morphe.patcher.Fingerprint

// F-Droid 2.0.3 (Compose). Sem ofuscação: definingClass + nome + assinatura bastam.
// Sem accessFlags: o Morphe exige igualdade exata e os modificadores das lambdas variam.

internal const val THEME_KT = "Lorg/fdroid/ui/ThemeKt;"
internal const val SETTINGS_KT = "Lorg/fdroid/ui/settings/SettingsKt;"
internal const val UI_UTILS_KT = "Lorg/fdroid/ui/utils/UiUtilsKt;"
internal const val APP_CLASS = "Lorg/fdroid/App;"

// App.onCreate(): ponto de entrada de TODO processo (inclusive :acra). Aqui registramos os
// callbacks de Activity da extensão, logo depois de Hilt_App.onCreate().
internal object AppOnCreateFingerprint : Fingerprint(
    definingClass = APP_CLASS,
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

// UiUtilsKt.applyNewTheme(String): traduz "light"/"dark"/"followSystem" para
// AppCompatDelegate.setDefaultNightMode. Chamado no boot (App.onCreate) e a cada mudança da
// preferência (SettingsViewModel). É por onde o valor "black" entra e vira "dark" para o AppCompat.
internal object ApplyNewThemeFingerprint : Fingerprint(
    definingClass = UI_UTILS_KT,
    name = "applyNewTheme",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

// ThemeKt.FDroidContent(darkTheme, dynamicColor, content, composer, $changed, $default):
// escolhe dynamicDark/dynamicLight/darkScheme/lightScheme e chama MaterialTheme(colorScheme, ...).
internal object FDroidContentFingerprint : Fingerprint(
    definingClass = THEME_KT,
    name = "FDroidContent",
    returnType = "V",
    parameters = listOf(
        "Z",
        "Z",
        "Lkotlin/jvm/functions/Function2;",
        "Landroidx/compose/runtime/Composer;",
        "I",
        "I",
    ),
)

// Lambda da tela de Configurações que monta a lista de valores do seletor de tema:
// filled-new-array {"light", "dark", "followSystem"} -> CollectionsKt.listOf(...).
// returnType Unit + as três strings a distinguem da lambda de rótulos (que devolve AnnotatedString).
internal object ThemeOptionsFingerprint : Fingerprint(
    definingClass = SETTINGS_KT,
    returnType = "Lkotlin/Unit;",
    strings = listOf("pref_category_display", "light", "dark", "followSystem"),
)

// Lambda (Resources, String, Composer, int) -> AnnotatedString que dá o texto de cada valor do
// seletor de tema ("light" -> theme_light, "dark"/"night" -> theme_dark, "followSystem" ->
// theme_follow_system) e lança IllegalStateException("Unknown value: ...") para o resto.
// Sem tratar "black" aqui o app quebra ao abrir o diálogo de tema.
internal object ThemeLabelFingerprint : Fingerprint(
    definingClass = SETTINGS_KT,
    returnType = "Landroidx/compose/ui/text/AnnotatedString;",
    parameters = listOf(
        "Landroid/content/res/Resources;",
        "Ljava/lang/String;",
        "Landroidx/compose/runtime/Composer;",
        "I",
    ),
    strings = listOf("followSystem", "night"),
)
