package app.template.patches.shared

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.Assert.assertThrows
import org.junit.Test

class PairIpLicensePreflightTest {
    @Test
    fun `complete license and custom trial anchors pass`() {
        validatePairIpLicenseMethods(
            requiredMethods(),
            arrayOf("Lcom/pairip/licensecheck/LicenseClient;" to "handleTrialEnd"),
        ) { listOf(method("handleTrialEnd", "V")) }
    }

    @Test
    fun `missing base license method fails closed`() {
        assertThrows(PatchException::class.java) {
            validatePairIpLicenseMethods(
                requiredMethods().filterNot { it.name == "initializeLicenseCheck" },
                emptyArray(),
            ) { emptyList() }
        }
    }

    @Test
    fun `missing custom trial method fails closed`() {
        assertThrows(PatchException::class.java) {
            validatePairIpLicenseMethods(
                requiredMethods(),
                arrayOf("Lcom/pairip/licensecheck/LicenseClient;" to "handleTrialEnd"),
            ) { emptyList() }
        }
    }

    private fun requiredMethods(): List<Method> = listOf(
        method("checkLicense", "V", listOf("Landroid/content/Context;")),
        method("initializeLicenseCheck", "V"),
        method("processResponse", "V", listOf("I", "Landroid/os/Bundle;")),
        method("performLocalInstallerCheck", "Z"),
        method("startPaywallActivity", "V", listOf("Landroid/app/PendingIntent;")),
        method("<clinit>", "V"),
    )

    private fun method(
        name: String,
        returnType: String,
        parameters: List<String> = emptyList(),
    ): Method = ImmutableMethod(
        "Lcom/pairip/licensecheck/LicenseClient;",
        name,
        parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
        returnType,
        AccessFlags.PUBLIC.value,
        emptySet(),
        emptySet(),
        ImmutableMethodImplementation(1, emptyList(), emptyList(), emptyList()),
    )
}
