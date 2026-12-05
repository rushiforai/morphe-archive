package app.plus.extension;

/**
 * Заглушка, чтобы модуль расширения собирался.
 * Вспомогательный код патчей (AntiDeleteHelper, SecureHelper) лежит в
 * patches/src/main/resources/extensions/plus-helpers.dex и собран из smali
 * (см. patches/src/main/smali и README).
 */
@SuppressWarnings("unused")
public final class Placeholder {
    private Placeholder() {}
}
