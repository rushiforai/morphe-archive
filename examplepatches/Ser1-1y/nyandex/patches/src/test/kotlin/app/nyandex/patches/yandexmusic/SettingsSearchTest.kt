/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic

import java.io.File
import java.lang.reflect.Method
import java.net.URLClassLoader
import javax.tools.ToolProvider
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

/** Unit tests of the settings page search (matching and order), compiled from the extension module source. */
class SettingsSearchTest {
    private val searchClass: Class<*> by lazy { compile() }

    private fun method(owner: Class<*>, name: String, count: Int): Method =
        owner.declaredMethods.single { it.name == name && it.parameterCount == count }.also { it.isAccessible = true }

    private fun field(item: Any, name: String): String =
        item.javaClass.getDeclaredField(name).also { it.isAccessible = true }.get(item) as String

    /** A search over a page; each setting's target is its title, so results are compared by title. */
    private inner class Page {
        val search: Any = searchClass.getDeclaredConstructor().also { it.isAccessible = true }.newInstance()

        fun add(section: String, title: String?, summary: String? = null): Any =
            method(searchClass, "add", 4).invoke(search, section, title, summary, title)!!

        private fun results(query: String?): List<Any> =
            (method(searchClass, "find", 1).invoke(search, query) as List<*>).map { it!! }

        fun find(query: String?): List<String> = results(query).map { field(it, "target") }

        fun sections(query: String): List<String> = results(query).map { field(it, "section") }
    }

    private fun set(item: Any, name: String, value: Any?) {
        method(item.javaClass, name, 1).invoke(item, value)
    }

    private fun ranges(text: String?, query: String?): IntArray =
        method(searchClass, "ranges", 2).invoke(null, text, query) as IntArray

    /** A part of the real page: lyrics, bottom bar and Discord. */
    private fun page() = Page().apply {
        add("Раздел", "Тексты песен", "Тексты загружаются из LRCLIB — открытой базы, которую пополняют слушатели.")
        add("Тексты песен", "Загружать текст следующего трека заранее", "Текст откроется сразу, как только начнётся трек")
        add("Тексты песен", "Скачивать тексты вместе с треками", "У скачанных треков текст будет доступен без интернета.")
        add("Тексты песен", "Хранилище", "Очистка удаляет и тексты скачанных треков.")
        add("Тексты песен · Хранилище", "Очистить сохранённые тексты")
        add("Раздел", "Нижняя панель", "Выберите, какие вкладки показывать.")
        add("Нижняя панель", "Моя волна")
        add("Нижняя панель", "Подкасты и книги")
        add("Раздел", "Discord", "Показывает трек, который сейчас играет, в вашем статусе Discord.")
        add("Discord", "Показывать трек в Discord", "Отображать играющий трек в вашем статусе")
    }

    @Test
    fun `case does not matter`() {
        val page = page()
        assertEquals(listOf("Моя волна"), page.find("МОЯ ВОЛНА"))
        assertEquals(listOf("Моя волна"), page.find("моя волна"))
        assertEquals(listOf("Discord", "Показывать трек в Discord"), page.find("discord"))
        assertEquals(listOf("Discord", "Показывать трек в Discord"), page.find("DiScOrD"))
        assertEquals(listOf("Тексты песен"), page.find("lrclib"))
    }

    @Test
    fun `yo equals ye in both directions`() {
        val page = page()
        // «ё» on the page, «е» typed.
        assertEquals(listOf("Очистить сохранённые тексты"), page.find("сохраненные"))
        assertEquals(listOf("Загружать текст следующего трека заранее"), page.find("начнется"))
        // «е» on the page, «ё» typed.
        assertEquals(listOf("Тексты песен"), page.find("пёсен"))
        assertEquals(listOf("Очистить сохранённые тексты"), page.find("СОХРАНЁННЫЕ"))
    }

    @Test
    fun `title and summary both match and title matches come first`() {
        val page = page()
        // Only in summaries: page order.
        assertEquals(listOf("Скачивать тексты вместе с треками", "Хранилище"), page.find("скачанных"))
        assertEquals(listOf("Discord", "Показывать трек в Discord"), page.find("статусе"))
        // «Показывать трек в Discord» has both words in its title, so it goes before the settings
        // above it on the page that have them only in the summary.
        assertEquals(
            listOf("Скачивать тексты вместе с треками", "Показывать трек в Discord", "Хранилище", "Discord"),
            page.find("трек в"),
        )
    }

    @Test
    fun `every word must be found, in the title or in the summary`() {
        val page = page()
        // One word in the title, the other in the summary.
        assertEquals(listOf("Нижняя панель"), page.find("панель вкладки"))
        assertEquals(listOf("Нижняя панель"), page.find("  вкладки   нижняя "))
        assertEquals(emptyList(), page.find("панель discord"))
        // Parts of words are enough, anywhere in the word.
        assertEquals(listOf("Подкасты и книги"), page.find("касты книг"))
    }

    @Test
    fun `each result names its section`() {
        val page = page()
        assertEquals(listOf("Тексты песен · Хранилище"), page.sections("очистить"))
        assertEquals(listOf("Раздел", "Discord"), page.sections("discord"))
    }

    @Test
    fun `an empty query finds nothing`() {
        val page = page()
        assertEquals(emptyList(), page.find(""))
        assertEquals(emptyList(), page.find("   "))
        assertEquals(emptyList(), page.find(null))
        assertEquals(emptyList(), page.find("нет такого"))
    }

    @Test
    fun `hidden settings and settings that were not added are not found`() {
        val page = Page()
        page.add("Раздел", "Нижняя панель")
        val hidden = page.add("Нижняя панель", "Цензура", "Все удалённые и изменённые песни из списка F_ckCensor")
        assertEquals(listOf("Цензура"), page.find("цензура"))
        assertEquals(listOf("Цензура"), page.find("f_ckcensor"))
        // The F_ckCensor section is not on the page: its patch is not applied.
        assertEquals(emptyList(), page.find("подменять треки"))

        set(hidden, "setHidden", true)
        assertEquals(emptyList(), page.find("цензура"))
        assertEquals(emptyList(), page.find("f_ckcensor"))
        set(hidden, "setHidden", false)
        assertEquals(listOf("Цензура"), page.find("цензура"))
    }

    @Test
    fun `a changed title is found by its new text`() {
        val page = Page()
        val button = page.add("Discord", "")
        // No title yet: not a result.
        assertEquals(0, page.find("discord").size)
        set(button, "setTitle", "Войти в Discord")
        assertEquals(1, page.find("войти").size)
        set(button, "setTitle", "Выйти из Discord")
        assertEquals(0, page.find("войти").size)
        assertEquals(1, page.find("выйти").size)
    }

    @Test
    fun `other spaces count as spaces`() {
        val page = Page()
        page.add("Раздел", "Сдвиг\u00A0синхронизации", "Например в\tBluetooth-наушниках")
        assertEquals(1, page.find("сдвиг синхронизации").size)
        assertEquals(1, page.find("сдвиг\u00A0синхр").size)
        assertEquals(1, page.find("в bluetooth").size)
    }

    @Test
    fun `found words are marked at their places in the text`() {
        assertContentEquals(intArrayOf(0, 5), ranges("Текст откроется сразу", "текст"))
        assertContentEquals(intArrayOf(16, 24), ranges("Как только трек начнётся", "НАЧНЕТСЯ"))
        // Every place of every word, in order.
        assertContentEquals(
            intArrayOf(0, 4, 8, 12, 16, 20, 23, 29),
            ranges("трек за треком, трек в статусе", "статус трек"),
        )
        // Overlapping places are joined.
        assertContentEquals(intArrayOf(0, 5), ranges("абвгд", "абв вгд"))
        assertContentEquals(intArrayOf(), ranges("Текст", "нет"))
        assertContentEquals(intArrayOf(), ranges("Текст", ""))
        assertContentEquals(intArrayOf(), ranges(null, "текст"))
    }

    private fun compile(): Class<*> {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }
            .first { File(it, "extensions/settings").isDirectory }
        val source = File(
            root,
            "extensions/settings/src/main/java/app/nyandex/extension/yandexmusic/settings/SettingsSearch.java",
        )
        val output = createTempDirectory("settings-search").toFile()
        val result = ToolProvider.getSystemJavaCompiler()
            .run(null, null, null, "-encoding", "UTF-8", "-d", output.path, "--release", "17", source.path)
        assertEquals(0, result, "SettingsSearch.java did not compile")
        return URLClassLoader(arrayOf(output.toURI().toURL()), javaClass.classLoader)
            .loadClass("app.nyandex.extension.yandexmusic.settings.SettingsSearch")
    }
}
