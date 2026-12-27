package tw.pamogug.manager

import android.content.ContentValues
import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Robolectric
import tw.pamogug.core.SettingsContract
import tw.pamogug.core.SpeedingSound
import tw.pamogug.core.VehicleClass
import tw.pamogug.manager.settings.ManagerSettings
import tw.pamogug.manager.settings.SettingsProvider
import tw.pamogug.manager.settings.SettingsStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

@RunWith(RobolectricTestRunner::class)
class SettingsTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val resolver = context.contentResolver
    private val uri = Uri.parse(SettingsContract.URI)
    private val store get() = context.graph.settings

    @Before fun provider() {
        Robolectric.buildContentProvider(SettingsProvider::class.java).create(SettingsContract.AUTHORITY)
    }

    /** Reads the way the patched Maps does. */
    private fun read(): Map<String, String> = buildMap {
        resolver.query(uri, null, null, null, null)!!.use {
            val key = it.getColumnIndexOrThrow("key")
            val value = it.getColumnIndexOrThrow("value")
            while (it.moveToNext()) put(it.getString(key), it.getString(value))
        }
    }

    @Test fun `the defaults are the safe ones`() =
        assertEquals(mapOf("vehicle_class" to "ordinary", "speed_cameras" to "false", "tech_enforcement" to "false", "speeding_sound" to "5"), read())

    @Test fun `a change is served, announced and kept`() {
        var told = 0
        resolver.registerContentObserver(uri, true, object : ContentObserver(null) {
            override fun onChange(self: Boolean) { told++; assertEquals("large", read()["vehicle_class"]) }
        })
        val large = ManagerSettings(VehicleClass.LARGE, speedCameras = true, techEnforcement = true, SpeedingSound.UNTIL_SLOWER)
        store.set(large)
        store.set(large)
        assertEquals(1, told)
        assertEquals(mapOf("vehicle_class" to "large", "speed_cameras" to "true", "tech_enforcement" to "true", "speeding_sound" to "until_slower"), read())
        assertEquals(large, SettingsStore(context).settings.value)
    }

    @Test fun `the two alerts are independent`() {
        store.set(ManagerSettings(techEnforcement = true))
        assertEquals("false" to "true", read().let { it["speed_cameras"] to it["tech_enforcement"] })
        store.set(ManagerSettings(speedCameras = true))
        assertEquals("true" to "false", read().let { it["speed_cameras"] to it["tech_enforcement"] })
    }

    @Test fun `an unknown stored value falls back to ordinary`() {
        context.getSharedPreferences("settings", Context.MODE_PRIVATE).edit().putString("vehicle_class", "tank").commit()
        assertEquals(VehicleClass.ORDINARY, SettingsStore(context).settings.value.vehicle)
    }

    @Test fun `every write is refused`() {
        val values = ContentValues().apply { put("key", "vehicle_class"); put("value", "large") }
        assertFailsWith<SecurityException> { resolver.insert(uri, values) }
        assertFailsWith<SecurityException> { resolver.bulkInsert(uri, arrayOf(values)) }
        assertFailsWith<SecurityException> { resolver.update(uri, values, null, null) }
        assertFailsWith<SecurityException> { resolver.delete(uri, null, null) }
        assertEquals("ordinary", read()["vehicle_class"])
    }

    @Test fun `other paths hold nothing`() =
        assertNull(resolver.query(Uri.parse("content://${SettingsContract.AUTHORITY}/v2"), null, null, null, null))
}
