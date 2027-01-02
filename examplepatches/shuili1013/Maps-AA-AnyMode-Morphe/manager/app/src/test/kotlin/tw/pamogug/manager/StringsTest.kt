package tw.pamogug.manager

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class StringsTest {
    private fun settings() = RuntimeEnvironment.getApplication().getString(R.string.settings_title)

    @Test fun `every text exists in both languages with the same arguments`() {
        fun texts(dir: String) = Regex("<string name=\"(\\w+)\">(.*?)</string>").findAll(File("src/main/res/$dir").listFiles { it.name.startsWith("strings") }!!.joinToString("") { it.readText() })
            .associate { it.groupValues[1] to Regex("%\\d\\$(?:[sd]|\\.1f)").findAll(it.groupValues[2]).map { arg -> arg.value }.toSet() }
        assertEquals(texts("values"), texts("values-en"))
    }

    @Test @Config(qualifiers = "zh-rTW") fun taiwan() = assertEquals("設定", settings())
    @Test @Config(qualifiers = "ja") fun `any other language gets the default`() = assertEquals("設定", settings())
    @Test @Config(qualifiers = "en-rUS") fun english() = assertEquals("Settings", settings())
}
