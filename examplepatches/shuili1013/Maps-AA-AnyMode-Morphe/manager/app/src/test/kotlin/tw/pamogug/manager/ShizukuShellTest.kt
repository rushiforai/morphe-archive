package tw.pamogug.manager

import android.content.pm.PackageInfo
import android.os.Parcel
import kotlinx.coroutines.runBlocking
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import tw.pamogug.manager.shizuku.LinkApprover
import tw.pamogug.manager.shizuku.ShellResult
import tw.pamogug.manager.shizuku.ShizukuShell
import tw.pamogug.manager.shizuku.ShizukuState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull

@RunWith(RobolectricTestRunner::class)
class ShizukuShellTest {
    private val context = RuntimeEnvironment.getApplication()
    private val shell = ShizukuShell(context)

    @Test fun `not there, then there but not running`() {
        assertEquals(ShizukuState.MISSING, shell.state())
        shadowOf(context.packageManager).installPackage(PackageInfo().apply { packageName = "moe.shizuku.privileged.api" })
        assertEquals(ShizukuState.STOPPED, shell.state())
        shell.watch {}()
    }

    @Test fun `without a running Shizuku nothing is asked`() = runBlocking { assertEquals(ShellResult.STOPPED, shell.approveLinks()) }

    @Test fun `the service takes one request and no words`() {
        // As Shizuku makes it.
        val service = LinkApprover::class.java.getConstructor().newInstance()
        assertNotNull(LinkApprover.ask(service)) // No such command on this computer, but an answer.
        assertFalse(service.transact(2, Parcel.obtain(), Parcel.obtain(), 0))
    }
}
