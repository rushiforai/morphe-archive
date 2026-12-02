package io.github.liongalahad.nuviotv.extension.settings

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.jvm.functions.Function0

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MorpheSettingsRuntimeTest {
    private lateinit var application: Application

    @Before
    fun setUp() {
        application = ApplicationProvider.getApplicationContext()
        MorpheSettingsRuntime.initialize(application)
    }

    @Test
    fun `visibility remap exposes only the hidden experience slot`() {
        assertTrue(MorpheSettingsRuntime.mapVisibilityOrdinal(12) == 4)
        assertTrue(MorpheSettingsRuntime.mapVisibilityOrdinal(0) == 0)
        assertTrue(MorpheSettingsRuntime.mapVisibilityOrdinal(3) == 3)
    }

    @Test
    fun `category and control descriptions remain available`() {
        assertEquals("Subtitles", MorpheSettingsRuntime.subtitlesCategoryTitle())
        assertEquals("Configure subtitle patch settings", MorpheSettingsRuntime.subtitlesCategoryDescription())
    }

    @Test
    fun `category list leaves native medium spacing arrangement explicit`() {
        assertEquals(494, MorpheSettingsRows.categoryListDefaultMaskForTesting())
        assertEquals(0, MorpheSettingsRows.categoryListDefaultMaskForTesting() and 16)
    }

    @Test
    fun `native settings bridges use the verified 1_1_1 owners`() {
        fun owners(fieldName: String): Array<String> {
            val field = MorpheSettingsRows::class.java.getDeclaredField(fieldName)
            field.isAccessible = true
            @Suppress("UNCHECKED_CAST")
            return field.get(null) as Array<String>
        }

        assertArrayEquals(arrayOf("gb.hd"), owners("NATIVE_SWITCH_CLASS_NAMES"))
        assertArrayEquals(arrayOf("gb.hd"), owners("NATIVE_SELECTOR_CLASS_NAMES"))
        assertArrayEquals(arrayOf("gb.me"), owners("NATIVE_COLLAPSIBLE_CLASS_NAMES"))
    }

    @Test
    fun `native switch bridge accepts the stable row shape`() {
        assertTrue(MorpheSettingsRows.matchesNativeSwitchParametersForTesting(arrayOf(
            String::class.java, String::class.java, Boolean::class.javaPrimitiveType!!,
            Function0::class.java, Any::class.java, Function0::class.java, Boolean::class.javaPrimitiveType!!,
            Any::class.java, Long::class.javaPrimitiveType!!, Boolean::class.javaPrimitiveType!!,
            Any::class.java, Int::class.javaPrimitiveType!!, Int::class.javaPrimitiveType!!
        )))
        assertFalse(
            MorpheSettingsRows.matchesNativeSwitchParametersForTesting(
                arrayOf(String::class.java, String::class.java, Boolean::class.javaPrimitiveType!!)
            )
        )
    }

    @Test
    fun `native selector bridge accepts the 0_8_10 card shape`() {
        assertTrue(
            MorpheSettingsRows.matchesNativeSelectorParametersForTesting(
                arrayOf(
                    String::class.java,
                    String::class.java,
                    String::class.java,
                    Function0::class.java,
                    Any::class.java,
                    Function0::class.java,
                    Boolean::class.javaPrimitiveType!!,
                    Any::class.java,
                    Any::class.java,
                    Long::class.javaPrimitiveType!!,
                    Any::class.java,
                    Integer::class.java,
                    Float::class.javaPrimitiveType!!,
                    Long::class.javaPrimitiveType!!,
                    Any::class.java,
                    Int::class.javaPrimitiveType!!,
                    Int::class.javaPrimitiveType!!,
                    Int::class.javaPrimitiveType!!
                )
            )
        )
    }

}
