package me.toidicakhia.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

private const val TEST_LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"
private const val TEST_LICENSE_ACTIVITY = "Lcom/pairip/licensecheck/LicenseActivity;"

class PairIpSupportTest {
    private data class MethodKey(
        val definingClass: String,
        val name: String,
        val parameters: List<String>,
        val returnType: String,
    )

    private fun buildVoidMethod(
        definingClass: String,
        name: String,
        parameters: List<String> = emptyList(),
    ): MutableMethod = MutableMethod(
        ImmutableMethod(
            definingClass,
            name,
            parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
            "V",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                parameters.size + 2,
                listOf(
                    ImmutableInstruction10x(Opcode.NOP),
                    ImmutableInstruction10x(Opcode.RETURN_VOID),
                ),
                emptyList(),
                emptyList(),
            ),
        ),
    )

    private fun buildBooleanMethod(
        definingClass: String,
        name: String,
        parameters: List<String> = emptyList(),
    ): MutableMethod = MutableMethod(
        ImmutableMethod(
            definingClass,
            name,
            parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
            "Z",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                parameters.size + 2,
                listOf(
                    ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                    ImmutableInstruction11x(Opcode.RETURN, 0),
                ),
                emptyList(),
                emptyList(),
            ),
        ),
    )

    private fun Fingerprint.readDefiningClass(): String? =
        Fingerprint::class.java.getMethod("getDefiningClass").invoke(this) as String?

    private fun Fingerprint.readName(): String? =
        Fingerprint::class.java.getMethod("getName").invoke(this) as String?

    private fun Fingerprint.readReturnType(): String? =
        Fingerprint::class.java.getMethod("getReturnType").invoke(this) as String?

    @Suppress("UNCHECKED_CAST")
    private fun Fingerprint.readParameters(): List<String>? =
        Fingerprint::class.java.getMethod("getParameters").invoke(this) as List<String>?

    private fun methodMapOf(vararg methods: MutableMethod): Map<MethodKey, MutableMethod> = methods.associateBy {
        MethodKey(
            definingClass = it.definingClass,
            name = it.name,
            parameters = it.parameterTypes.map { p -> p.toString() },
            returnType = it.returnType,
        )
    }

    private fun resolverFor(
        methods: Map<MethodKey, MutableMethod>,
        queriedNames: MutableList<String> = mutableListOf(),
    ): (Fingerprint) -> MutableMethod? = { fp ->
        val definingClass = fp.readDefiningClass()
        val name = fp.readName()
        val parameters = fp.readParameters()
        val returnType = fp.readReturnType()
        queriedNames += "$definingClass->$name"
        if (definingClass != null && name != null && parameters != null && returnType != null) {
            methods[MethodKey(definingClass, name, parameters, returnType)]
        } else {
            null
        }
    }

    private fun assertReturnsVoidEarly(method: MutableMethod) {
        val insns = method.implementation!!.instructions
        assertEquals(
            Opcode.RETURN_VOID,
            insns[0].opcode,
            "Expected ${method.definingClass}->${method.name} to start with RETURN_VOID",
        )
    }

    private fun assertReturnsTrueEarly(method: MutableMethod) {
        val insns = method.implementation!!.instructions
        assertEquals(
            Opcode.CONST_4,
            insns[0].opcode,
            "Expected ${method.definingClass}->${method.name} to start with CONST_4 v0, 1",
        )
        assertEquals(0, (insns[0] as OneRegisterInstruction).registerA)
        assertEquals(1, (insns[0] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.RETURN, insns[1].opcode)
        assertEquals(0, (insns[1] as OneRegisterInstruction).registerA)
    }

    private fun assertUntouchedBoolean(method: MutableMethod) {
        val insns = method.implementation!!.instructions
        assertEquals(2, insns.size)
        assertEquals(Opcode.CONST_4, insns[0].opcode)
        assertEquals(0, (insns[0] as OneRegisterInstruction).registerA)
        assertEquals(0, (insns[0] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.RETURN, insns[1].opcode)
    }

    @Test
    fun `pairip 2x fingerprints match exact LicenseClient and LicenseActivity signatures`() {
        assertEquals(TEST_LICENSE_CLIENT, PairIpInitiateFreshLicensingServiceConnectionFingerprint.readDefiningClass())
        assertEquals(
            "initiateFreshLicensingServiceConnection",
            PairIpInitiateFreshLicensingServiceConnectionFingerprint.readName(),
        )
        assertEquals("V", PairIpInitiateFreshLicensingServiceConnectionFingerprint.readReturnType())
        assertEquals(listOf("Z"), PairIpInitiateFreshLicensingServiceConnectionFingerprint.readParameters())

        assertEquals(TEST_LICENSE_CLIENT, PairIpBindToLicensingServiceFingerprint.readDefiningClass())
        assertEquals("bindToLicensingService", PairIpBindToLicensingServiceFingerprint.readName())
        assertEquals("V", PairIpBindToLicensingServiceFingerprint.readReturnType())
        assertEquals(listOf("Z"), PairIpBindToLicensingServiceFingerprint.readParameters())

        assertEquals(TEST_LICENSE_CLIENT, PairIpHandleTrialEndFingerprint.readDefiningClass())
        assertEquals("handleTrialEnd", PairIpHandleTrialEndFingerprint.readName())
        assertEquals("V", PairIpHandleTrialEndFingerprint.readReturnType())
        assertEquals(emptyList(), PairIpHandleTrialEndFingerprint.readParameters())

        assertEquals(TEST_LICENSE_CLIENT, PairIpStopTrialFingerprint.readDefiningClass())
        assertEquals("stopTrial", PairIpStopTrialFingerprint.readName())
        assertEquals("V", PairIpStopTrialFingerprint.readReturnType())
        assertEquals(listOf("Landroid/content/Context;"), PairIpStopTrialFingerprint.readParameters())

        assertEquals(TEST_LICENSE_CLIENT, PairIpStartPaywallActivityFingerprint.readDefiningClass())
        assertEquals("startPaywallActivity", PairIpStartPaywallActivityFingerprint.readName())
        assertEquals("V", PairIpStartPaywallActivityFingerprint.readReturnType())
        assertEquals(listOf("Landroid/app/PendingIntent;"), PairIpStartPaywallActivityFingerprint.readParameters())

        assertEquals(TEST_LICENSE_CLIENT, PairIpStartErrorDialogActivityFingerprint.readDefiningClass())
        assertEquals("startErrorDialogActivity", PairIpStartErrorDialogActivityFingerprint.readName())
        assertEquals("V", PairIpStartErrorDialogActivityFingerprint.readReturnType())
        assertEquals(emptyList(), PairIpStartErrorDialogActivityFingerprint.readParameters())

        assertEquals(TEST_LICENSE_ACTIVITY, PairIpLicenseActivityShowPaywallFingerprint.readDefiningClass())
        assertEquals("showPaywallAndCloseApp", PairIpLicenseActivityShowPaywallFingerprint.readName())
        assertEquals("V", PairIpLicenseActivityShowPaywallFingerprint.readReturnType())
        assertEquals(emptyList(), PairIpLicenseActivityShowPaywallFingerprint.readParameters())

        assertEquals(TEST_LICENSE_ACTIVITY, PairIpLicenseActivityShowErrorFingerprint.readDefiningClass())
        assertEquals("showErrorDialog", PairIpLicenseActivityShowErrorFingerprint.readName())
        assertEquals("V", PairIpLicenseActivityShowErrorFingerprint.readReturnType())
        assertEquals(emptyList(), PairIpLicenseActivityShowErrorFingerprint.readParameters())
    }

    @Test
    fun `bypassPairIpLicenseClientWith stubs PairIP 2x void and local checks without touching onStart`() {
        val voidTargets = listOf(
            buildVoidMethod(TEST_LICENSE_CLIENT, "checkLicense", listOf("Landroid/content/Context;")),
            buildVoidMethod(TEST_LICENSE_CLIENT, "initializeLicenseCheck"),
            buildVoidMethod(TEST_LICENSE_CLIENT, "initiateFreshLicensingServiceConnection", listOf("Z")),
            buildVoidMethod(TEST_LICENSE_CLIENT, "bindToLicensingService", listOf("Z")),
            buildVoidMethod(TEST_LICENSE_CLIENT, "handleTrialEnd"),
            buildVoidMethod(TEST_LICENSE_CLIENT, "stopTrial", listOf("Landroid/content/Context;")),
            buildVoidMethod(TEST_LICENSE_CLIENT, "startPaywallActivity", listOf("Landroid/app/PendingIntent;")),
            buildVoidMethod(TEST_LICENSE_CLIENT, "startErrorDialogActivity"),
            buildVoidMethod(TEST_LICENSE_ACTIVITY, "showPaywallAndCloseApp"),
            buildVoidMethod(TEST_LICENSE_ACTIVITY, "showErrorDialog"),
        )
        val isLocalCheckPassed = buildBooleanMethod(TEST_LICENSE_CLIENT, "isLocalCheckPassed")
        val performLocalInstallerCheck = buildBooleanMethod(TEST_LICENSE_CLIENT, "performLocalInstallerCheck")
        val licenseActivityOnStart = buildVoidMethod(TEST_LICENSE_ACTIVITY, "onStart")
        val methods = methodMapOf(*(voidTargets + listOf(isLocalCheckPassed, performLocalInstallerCheck, licenseActivityOnStart)).toTypedArray())
        val queried = mutableListOf<String>()

        bypassPairIpLicenseClientWith(
            resolveMethod = resolverFor(methods, queried),
            includeLocalChecks = true,
            minRequired = 8,
        )

        voidTargets.forEach { assertReturnsVoidEarly(it) }
        assertReturnsTrueEarly(isLocalCheckPassed)
        assertReturnsTrueEarly(performLocalInstallerCheck)
        assertEquals(Opcode.NOP, licenseActivityOnStart.implementation!!.instructions[0].opcode)
        assertTrue(queried.none { it.endsWith("->onStart") })
    }

    @Test
    fun `bypassPairIpLicenseClientWith leaves local checks untouched when includeLocalChecks is false`() {
        val voidTargets = listOf(
            buildVoidMethod(TEST_LICENSE_CLIENT, "checkLicense", listOf("Landroid/content/Context;")),
            buildVoidMethod(TEST_LICENSE_CLIENT, "initializeLicenseCheck"),
            buildVoidMethod(TEST_LICENSE_CLIENT, "initiateFreshLicensingServiceConnection", listOf("Z")),
            buildVoidMethod(TEST_LICENSE_CLIENT, "bindToLicensingService", listOf("Z")),
            buildVoidMethod(TEST_LICENSE_CLIENT, "handleTrialEnd"),
            buildVoidMethod(TEST_LICENSE_CLIENT, "stopTrial", listOf("Landroid/content/Context;")),
            buildVoidMethod(TEST_LICENSE_CLIENT, "startPaywallActivity", listOf("Landroid/app/PendingIntent;")),
            buildVoidMethod(TEST_LICENSE_CLIENT, "startErrorDialogActivity"),
            buildVoidMethod(TEST_LICENSE_ACTIVITY, "showPaywallAndCloseApp"),
            buildVoidMethod(TEST_LICENSE_ACTIVITY, "showErrorDialog"),
        )
        val isLocalCheckPassed = buildBooleanMethod(TEST_LICENSE_CLIENT, "isLocalCheckPassed")
        val performLocalInstallerCheck = buildBooleanMethod(TEST_LICENSE_CLIENT, "performLocalInstallerCheck")
        val methods = methodMapOf(*(voidTargets + listOf(isLocalCheckPassed, performLocalInstallerCheck)).toTypedArray())

        bypassPairIpLicenseClientWith(
            resolveMethod = resolverFor(methods),
            includeLocalChecks = false,
            minRequired = 8,
        )

        voidTargets.forEach { assertReturnsVoidEarly(it) }
        assertUntouchedBoolean(isLocalCheckPassed)
        assertUntouchedBoolean(performLocalInstallerCheck)
    }

    @Test
    fun `bypassPairIpLicenseClientWith preserves PairIP 1x connectToLicensingService support`() {
        val checkLicense = buildVoidMethod(TEST_LICENSE_CLIENT, "checkLicense", listOf("Landroid/content/Context;"))
        val initLicense = buildVoidMethod(TEST_LICENSE_CLIENT, "initializeLicenseCheck")
        val connectService = buildVoidMethod(TEST_LICENSE_CLIENT, "connectToLicensingService")
        val methods = methodMapOf(checkLicense, initLicense, connectService)

        bypassPairIpLicenseClientWith(
            resolveMethod = resolverFor(methods),
            requireAtLeastOne = true,
            includeLocalChecks = false,
            minRequired = 1,
        )

        assertReturnsVoidEarly(checkLicense)
        assertReturnsVoidEarly(initLicense)
        assertReturnsVoidEarly(connectService)
    }

    @Test
    fun `bypassPairIpLicenseClientWith enforces minRequired unless requireAtLeastOne is false`() {
        val partialMethods = methodMapOf(
            buildVoidMethod(TEST_LICENSE_CLIENT, "checkLicense", listOf("Landroid/content/Context;")),
            buildVoidMethod(TEST_LICENSE_CLIENT, "initializeLicenseCheck"),
            buildVoidMethod(TEST_LICENSE_CLIENT, "initiateFreshLicensingServiceConnection", listOf("Z")),
            buildVoidMethod(TEST_LICENSE_CLIENT, "bindToLicensingService", listOf("Z")),
            buildVoidMethod(TEST_LICENSE_CLIENT, "handleTrialEnd"),
            buildVoidMethod(TEST_LICENSE_CLIENT, "stopTrial", listOf("Landroid/content/Context;")),
            buildVoidMethod(TEST_LICENSE_CLIENT, "startPaywallActivity", listOf("Landroid/app/PendingIntent;")),
        )

        assertFailsWith<PatchException> {
            bypassPairIpLicenseClientWith(
                resolveMethod = resolverFor(partialMethods),
                requireAtLeastOne = true,
                includeLocalChecks = false,
                minRequired = 8,
            )
        }

        // Must not throw when requireAtLeastOne is false, even with 0 matches.
        bypassPairIpLicenseClientWith(
            resolveMethod = { null },
            requireAtLeastOne = false,
            includeLocalChecks = true,
            minRequired = 8,
        )
    }
}
