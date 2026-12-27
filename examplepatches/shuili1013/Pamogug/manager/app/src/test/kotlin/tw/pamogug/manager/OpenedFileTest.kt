package tw.pamogug.manager

import android.content.Context
import android.content.Intent
import android.net.Uri
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import tw.pamogug.core.SupportedMaps
import tw.pamogug.manager.flow.fileToOpen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@RunWith(RobolectricTestRunner::class)
class OpenedFileTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val download = "content://media/external/downloads/12"

    private fun view(uri: String, type: String? = "application/octet-stream") = Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(uri), type)

    private fun offered(intent: Intent) =
        context.packageManager.queryIntentActivities(intent.setPackage(context.packageName).addCategory(Intent.CATEGORY_DEFAULT), 0).isNotEmpty()

    @Test fun `is offered for the types such downloads come as`() {
        for (type in listOf("octet-stream", "vnd.apkm", "x-apkm", "vnd.apks", "x-apks", "vnd.xapk", "x-xapk", "xapk-package-archive")) {
            assertEquals(true, offered(view(download, "application/$type")), type)
        }
    }

    @Test fun `is not offered for anything else`() {
        for (type in listOf("application/zip", "application/vnd.android.package-archive", "application/pdf", "image/png", "video/mp4", "text/plain", null)) assertEquals(false, offered(view(download, type)), type)
        for (uri in listOf("https://www.apkmirror.com/a.apkm", "file:///sdcard/Download/a.apkm")) assertEquals(false, offered(view(uri)), uri)
        assertEquals(false, offered(view(download).setAction(Intent.ACTION_SEND)))
    }

    @Test fun `takes only what another app shares`() {
        val own = context.packageName
        assertEquals(Uri.parse(download), view(download).fileToOpen(own))
        // An intent naming this activity reaches it whatever the filter says.
        for (uri in listOf("file:///data/data/$own/files/keys/current", "content://$own.files/a", "content://0@$own.files/a", "content://$own.settings/v1", "https://a.b/c.apkm")) {
            assertNull(view(uri).fileToOpen(own), uri)
        }
        assertNull(Intent(Intent.ACTION_MAIN).fileToOpen(own))
        assertNull(Intent(Intent.ACTION_VIEW).fileToOpen(own))
        assertNull(view(download).addFlags(Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY).fileToOpen(own), "opened again from the recent apps")
    }

    @Test fun `the download page is that of the supported version`() = assertEquals(
        "https://www.apkmirror.com/apk/google-inc/maps/google-maps-26-49-01-1032234246-release/",
        Pages.apkMirror(SupportedMaps("26.49.01.1032234246", 1068917329)),
    )
}
