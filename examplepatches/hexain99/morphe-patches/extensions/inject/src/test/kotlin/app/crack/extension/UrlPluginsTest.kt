package app.crack.extension

import android.content.Context
import android.content.res.AssetManager
import com.facebook.react.bridge.JSBundleLoaderDelegate
import com.facebook.react.common.annotations.FrameworkAPI
import com.facebook.react.turbomodule.core.CallInvokerHolderImpl
import com.facebook.soloader.SoLoader
import com.facebook.soloader.nativeloader.NativeLoader
import com.facebook.soloader.nativeloader.NativeLoaderDelegate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.mock
import org.mockito.Mockito.mockingDetails
import org.mockito.Mockito.`when`
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileNotFoundException
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Runs the plugins of an `index.json` through [ScriptLoader], as a launch and the plugin manager do. */
@OptIn(FrameworkAPI::class)
class UrlPluginsTest {
    @get:Rule
    val temp = TemporaryFolder()

    private val delegate = mock(JSBundleLoaderDelegate::class.java)
    private val directory by lazy { File(temp.root, "files/crack-inject/url-plugins") }

    @Before
    fun startApp() {
        // React Native's classes load their native libraries, which the JVM has none of.
        SoLoader.setInTestMode()
        NativeLoader.initIfUninitialized(mock(NativeLoaderDelegate::class.java))
        val assets = mock(AssetManager::class.java)
        `when`(assets.open(anyString())).thenAnswer {
            val name = it.getArgument<String>(0)
            if (name != "index.android.bundle") throw FileNotFoundException(name)
            ByteArrayInputStream(bytecode())
        }
        val context = mock(Context::class.java)
        `when`(context.assets).thenReturn(assets)
        `when`(context.filesDir).thenReturn(File(temp.root, "files"))
        `when`(context.cacheDir).thenReturn(File(temp.root, "cache"))
        ScriptLoader.onApplicationCreate(context)
    }

    @Test
    fun `malformed entries are skipped one by one and later plugins run`() {
        // Every plugin named here has good bytecode on disk, so only its entry can keep it from running.
        val first = plugin("first", '1')
        val last = plugin("last", '2')
        plugin("7", '3')
        plugin("no-hash", '4')
        plugin("number-hash", '5')
        val digits = "5".repeat(64)
        writeIndex(
            """{"id": "first", "sha256": "$first", "enabled": true}""",
            "null",
            "true",
            "7",
            "\"last\"",
            """["last", "$last", true]""",
            "{}",
            """{"sha256": "$last", "enabled": true}""",
            """{"id": 7, "sha256": "${"3".repeat(64)}", "enabled": true}""",
            """{"id": "no-hash", "enabled": true}""",
            """{"id": "number-hash", "sha256": $digits, "enabled": true}""",
            """{"id": "last", "sha256": null, "enabled": true}""",
            """{"id": "last", "sha256": "$last", "enabled": true}""",
        )

        assertEquals(listOf("first", "last"), launch())
        assertEquals(listOf("last"), runNow("last"))
        assertThrows(IllegalArgumentException::class.java) { UrlPlugins.run("7") }
        assertThrows(IllegalArgumentException::class.java) { UrlPlugins.run("no-hash") }
        assertThrows(IllegalArgumentException::class.java) { UrlPlugins.run("missing") }
    }

    @Test
    fun `only a boolean true enables a plugin at launch`() {
        val values = listOf("\"true\"", "\"TRUE\"", "1", "\"1\"", "null", "{}", "[true]", "false")
        val entries = values.mapIndexed { i, value ->
            """{"id": "off-$i", "sha256": "${plugin("off-$i", 'a')}", "enabled": $value}"""
        }
        val absent = """{"id": "absent", "sha256": "${plugin("absent", 'b')}"}"""
        val on = """{"id": "on", "sha256": "${plugin("on", 'c')}", "enabled": true}"""
        writeIndex(*entries.toTypedArray(), absent, on)

        assertEquals(listOf("on"), launch())
        // The plugin manager can still run one that is not enabled.
        assertEquals(listOf("off-0"), runNow("off-0"))
    }

    /** The IDs of the plugins a launch runs, in order. */
    private fun launch(): List<String> {
        ScriptLoader.beforeBundle(delegate, mock(CallInvokerHolderImpl::class.java))
        return ran("loadScriptFromFile")
    }

    /** The IDs of the plugins that running this one runs in the running app. */
    private fun runNow(id: String): List<String> {
        UrlPlugins.run(id)
        return ran("loadSplitBundleFromFile")
    }

    private fun ran(method: String): List<String> = mockingDetails(delegate).invocations
        .filter { it.method.name == method }
        .map { File(it.getArgument<String>(0)).parentFile!!.name }

    /** Stores bytecode for the plugin and answers its SHA-256, which the loader takes from the index as it is. */
    private fun plugin(id: String, digit: Char): String {
        val sha256 = digit.toString().repeat(64)
        val file = File(directory, "$id/$sha256.hbc")
        file.parentFile!!.mkdirs()
        file.writeBytes(bytecode())
        return sha256
    }

    private fun writeIndex(vararg entries: String) {
        directory.mkdirs()
        File(directory, "index.json").writeText("""{"plugins": [${entries.joinToString()}]}""")
    }

    /** A Hermes bytecode header and nothing else: the magic number, the version, the source hash, and the length. */
    private fun bytecode(): ByteArray = ByteBuffer.allocate(36).order(ByteOrder.LITTLE_ENDIAN)
        .putLong(0, 0x1F1903C103BC1FC6L)
        .putInt(8, 96)
        .putInt(32, 36)
        .array()
}
