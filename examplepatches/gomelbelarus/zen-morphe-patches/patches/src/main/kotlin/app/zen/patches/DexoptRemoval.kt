package app.zen.patches

import app.morphe.patcher.patch.bytecodeContext
import app.morphe.patcher.patch.deleteResource
import java.lang.reflect.Field
import java.util.logging.Handler
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger

/** Файлы baseline-профиля ART в APK. */
private val DEXOPT_FILES = listOf("assets/dexopt/baseline.prof", "assets/dexopt/baseline.profm")

private const val BYTECODE_CONTEXT_LOGGER = "app.morphe.patcher.patch.BytecodePatchContext"
private const val PROFILE_ENTRIES_CLASS = "app.morphe.patcher.profile.ProfileEntries"

/**
 * Удаляет из APK папку assets/dexopt (baseline.prof / baseline.profm).
 *
 * Обычное deleteResource здесь не помогает. Собрав dex, патчер Morphe переносит профиль из исходного
 * APK в пропатченный («Carried the baseline profile over to N DEX files»): он удаляет старые файлы
 * профиля и записывает новые из BytecodePatchContext.profileEntries. Поэтому сразу после этого
 * сообщения список новых файлов профиля подменяется пустым: старые файлы удаляются, а новые
 * не добавляются.
 *
 * Если внутреннее устройство патчера изменится, подмена просто не сработает: APK соберётся
 * с профилем, как раньше, а в журнале будет предупреждение.
 *
 * Профиль только ускоряет первый запуск после установки. Без него ART компилирует код по мере
 * использования, а приложение работает так же.
 */
@Suppress("DEPRECATION")
internal fun removeBaselineProfile(logger: Logger) {
    // Если патчер профиль не переносит, файлы просто удаляются.
    DEXOPT_FILES.forEach(::deleteResource)

    val context: Any
    val field: Field
    val empty: Any
    try {
        context = bytecodeContext
        field = profileEntriesField(context.javaClass) ?: error("no ProfileEntries field")
        field.isAccessible = true
        val entriesClass = Class.forName(PROFILE_ENTRIES_CLASS, true, context.javaClass.classLoader)
        empty = entriesClass.getConstructor(Map::class.java).newInstance(emptyMap<String, ByteArray>())
    } catch (e: Throwable) {
        logger.warning("Clean: assets/dexopt can't be removed by this Morphe version ($e)")
        return
    }

    val target = Logger.getLogger(BYTECODE_CONTEXT_LOGGER)
    // Обработчик от прошлого запуска патчера (если профиль тогда не переносился).
    target.handlers.filter { it.javaClass.name.contains("DexoptRemoval") }.forEach(target::removeHandler)
    val handler = object : Handler() {
        override fun publish(record: LogRecord?) {
            if (record?.message?.startsWith("Carried the baseline profile") != true) return
            target.removeHandler(this)
            val before = field.get(context)
            // Сообщение пишется перед присваиванием profileEntries: ждём присваивания и сразу
            // подменяем значение (патчер читает поле заметно позже, после закрытия dex-файлов).
            Thread({
                val deadline = System.nanoTime() + 120_000_000_000L
                while (System.nanoTime() < deadline) {
                    val current = field.get(context)
                    if (current != null && current !== before) {
                        if (current.javaClass.name == PROFILE_ENTRIES_CLASS) {
                            field.set(context, empty)
                            logger.info("Clean: removed baseline profile (assets/dexopt, assets/art-profile)")
                        }
                        return@Thread
                    }
                    Thread.yield()
                }
                logger.warning("Clean: baseline profile was not replaced")
            }, "Zen dexopt removal").apply { isDaemon = true; priority = Thread.MAX_PRIORITY }.start()
        }

        override fun flush() = Unit
        override fun close() = Unit
    }
    handler.level = Level.ALL
    target.addHandler(handler)
}

/** Приватное поле BytecodePatchContext.profileEntries (ищется по типу). */
private fun profileEntriesField(start: Class<*>): Field? {
    var type: Class<*>? = start
    while (type != null) {
        type.declaredFields.firstOrNull { it.type.name == PROFILE_ENTRIES_CLASS }?.let { return it }
        type = type.superclass
    }
    return null
}
