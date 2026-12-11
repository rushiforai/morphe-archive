package local.dialer.callrecording

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import java.io.File
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue

class DroidGuardConnectionTest {
    private val methods by lazy {
        val apk = File(System.getProperty("originalApk"))
        assumeTrue(apk.isFile, "The original APK is intentionally excluded from GitHub")
        readMethods(apk).values
    }

    private fun broker() = methods.single {
        val strings = it.exactStrings()
        BROKER_SERVICE in strings && "IGmsServiceBroker.getService failed" in strings
    }

    @Test fun `actual broker has an isolated security rethrow`() {
        assertTrue(securityHandlerIndex(broker()) > 0)
    }

    @Test fun `handler with different failure semantics is rejected`() {
        val target = broker().toMutable()
        val handler = securityHandlerIndex(target)
        target.replaceInstruction(handler + 1, "return-void")
        assertFailsWith<PatchException> { securityHandlerIndex(target) }
    }

    @Test fun `already repaired broker cannot be patched twice`() {
        val target = broker().toMutable()
        val client = methods.single {
            it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty() &&
                DROIDGUARD_SERVICE in it.exactStrings()
        }
        insertDroidGuardFailureHandling(target, client.definingClass)
        assertFailsWith<PatchException> { insertDroidGuardFailureHandling(target, client.definingClass) }
    }
}