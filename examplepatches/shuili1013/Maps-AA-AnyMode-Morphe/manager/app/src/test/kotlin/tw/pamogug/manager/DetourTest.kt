package tw.pamogug.manager

import android.app.NotificationManager
import android.content.ContentValues
import android.content.Context
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import android.app.Notification
import androidx.core.net.toUri
import tw.pamogug.core.DetoursContract
import tw.pamogug.core.Packages
import tw.pamogug.core.SettingsContract
import tw.pamogug.core.VehicleClass
import tw.pamogug.manager.detour.Detour
import tw.pamogug.manager.detour.DetourNotification
import tw.pamogug.manager.settings.SettingsProvider
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "zh-rTW")
class DetourTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val provider = Robolectric.buildContentProvider(SettingsProvider::class.java).create(SettingsContract.AUTHORITY).get()
    private val notifications = shadowOf(context.getSystemService(NotificationManager::class.java))
    private fun from(caller: String) = shadowOf(provider).setCallingPackage(caller)
    private fun values(roads: String = "台74", how: String = "through", seconds: Int = 360, metres: Int = -3000) = ContentValues().apply {
        put(DetoursContract.ROADS, roads); put(DetoursContract.HOW, how); put(DetoursContract.SECONDS, seconds); put(DetoursContract.METRES, metres)
    }
    private fun put(values: ContentValues) = provider.insert(DetoursContract.URI.toUri(), values)
    private fun ride(vehicle: VehicleClass) = context.graph.settings.run { set(settings.value.copy(vehicle = vehicle)) }

    @Before fun large() { from(Packages.PATCHED_MAPS); ride(VehicleClass.LARGE) }

    @Test fun theViaductWithoutANumberIsTaken() {
        assertEquals(listOf("高雄大中路高架", "國道10"), Detour.of("高雄大中路高架、國道10", "through", 60, 200)?.roads)
        assertNull(Detour.of("高雄大中路", "through", 60, 200))
    }

    @Test fun saysWhereItWentRoundAndWhatItCosts() {
        assertNotNull(put(values()))
        val shown = notifications.getNotification(DetourNotification.ID)
        assertEquals("偵測到非大型重機路線", shown.extras.getString(Notification.EXTRA_TITLE))
        assertEquals("原路線經過大型重機禁行路段（台74），已設置途經點繞過。多 6 分鐘，少 3.0 公里。", shown.extras.getString(Notification.EXTRA_TEXT))
    }

    @Test fun theNewestTakesThePlaceOfTheLast() {
        put(values()); put(values(roads = "國道1、台74", how = "none"))
        assertEquals(1, notifications.size())
        val shown = notifications.getNotification(DetourNotification.ID)
        assertEquals("找不到大型重機能走的路線", shown.extras.getString(Notification.EXTRA_TITLE))
        assertEquals("目前的路線經過大型重機禁行路段（國道1、台74）。請不要駛入，依現場標誌改道。", shown.extras.getString(Notification.EXTRA_TEXT))
    }

    @Test fun smallDifferencesAreNotNumbers() {
        assertEquals("原路線經過大型重機禁行路段（台88），已改走其他路線。時間差不多，距離差不多。", Detour(listOf("台88"), Detour.How.OTHER, 20, -30).text(context.resources))
    }

    @Test fun onlyMapsAndOnlyForALargeMotorcycle() {
        from("org.example")
        assertFailsWith<SecurityException> { put(values()) }
        from(Packages.PATCHED_MAPS); ride(VehicleClass.ORDINARY)
        assertNull(put(values()))
        assertEquals(0, notifications.size())
    }

    @Test fun nothingElseIsShown() {
        for (bad in listOf(values(roads = "點這裡"), values(roads = ""), values(how = "else"), values(seconds = 100_000), values(metres = 2_000_000), ContentValues())) assertNull(put(bad))
        assertEquals(0, notifications.size())
    }
}
