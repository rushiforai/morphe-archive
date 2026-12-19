package io.github.wunderwungiel.patches.safeintercom

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import io.github.wunderwungiel.patches.util.AppArchive
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.*
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.w3c.dom.Document

class SafeIntercomPatchTest {
    private val androidNs = "http://schemas.android.com/apk/res/android"

    private fun manifest(vararg permissions: String): Document {
        val body = permissions.joinToString("") { """<uses-permission android:name="$it"/>""" }
        val xml = """<manifest xmlns:android="$androidNs" package="pl.safe.intercom">$body<application/></manifest>"""
        return DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder().parse(ByteArrayInputStream(xml.toByteArray()))
    }

    private fun declared(doc: Document): List<String> =
        (0 until doc.getElementsByTagName("uses-permission").length).map {
            doc.getElementsByTagName("uses-permission").item(it).attributes.getNamedItemNS(androidNs, "name").nodeValue
        }

    @Test
    fun `adds the permission once after the existing permissions`() {
        val doc = manifest("android.permission.INTERNET", "android.permission.CAMERA")
        LocalNetworkEdits.addPermission(doc)
        assertEquals(
            listOf("android.permission.INTERNET", "android.permission.CAMERA", LocalNetworkEdits.permission),
            declared(doc),
        )
        assertEquals("android.permission.ACCESS_LOCAL_NETWORK", LocalNetworkEdits.permission)
        assertEquals(doc.documentElement, doc.getElementsByTagName("uses-permission").item(2).parentNode)
    }

    @Test
    fun `rejects a manifest that already declares the permission`() {
        val doc = manifest("android.permission.INTERNET", LocalNetworkEdits.permission)
        assertFailsWith<PatchException> { LocalNetworkEdits.addPermission(doc) }
        assertEquals(2, declared(doc).size)
    }

    @Test
    fun `hook is the first instruction of onResume and nothing else changes`() {
        val activity = activity()
        val before = activity.methods.single { it.name == "onResume" }.implementation!!.instructions.map { it.opcode }
        val other = activity.methods.single { it.name == "onPause" }.implementation!!.instructions.map { it.opcode }
        LocalNetworkEdits.hookOnResume { requireNotNull(mapOf(LocalNetworkEdits.activityType to activity)[it]) }
        val after = activity.methods.single { it.name == "onResume" }.implementation!!.instructions.toList()
        val call = after.first() as ReferenceInstruction
        val reference = call.reference as MethodReference
        assertEquals(Opcode.INVOKE_STATIC, call.opcode)
        assertEquals(LocalNetworkEdits.helperType, reference.definingClass)
        assertEquals("request", reference.name)
        assertEquals(listOf("Landroid/app/Activity;"), reference.parameterTypes.map { it.toString() })
        assertEquals(1, (call as FiveRegisterInstruction).registerCount)
        assertEquals(5, call.registerC) // p0 of a method with 5 locals
        assertEquals(before, after.drop(1).map { it.opcode })
        assertEquals(other, activity.methods.single { it.name == "onPause" }.implementation!!.instructions.map { it.opcode })
    }

    @Test
    fun `hook rejects missing bodiless and wrong-signature targets without mutating`() {
        val variants = listOf(
            activity(methods = listOf(method("onPause"))),
            activity(methods = listOf(ImmutableMethod(LocalNetworkEdits.activityType, "onResume", emptyList(), "V", 1, emptySet(), emptySet(), null))),
            activity(methods = listOf(method("onResume", returns = "Z"))),
            activity(methods = listOf(method("onResume", parameters = listOf("I")))),
        )
        for (variant in variants) {
            val snapshot = variant.methods.map { it.name to it.implementation?.instructions?.count() }
            assertFailsWith<PatchException> {
                LocalNetworkEdits.hookOnResume { variant }
            }
            assertEquals(snapshot, variant.methods.map { it.name to it.implementation?.instructions?.count() })
        }
        assertFailsWith<PatchException> {
            LocalNetworkEdits.hookOnResume { type -> activity(name = "L${type};") }
        }
    }

    @Test
    fun `hook rejects an already hooked method`() {
        val activity = activity()
        val lookup = { _: String -> activity }
        LocalNetworkEdits.hookOnResume(lookup)
        val count = activity.methods.single { it.name == "onResume" }.implementation!!.instructions.count()
        assertFailsWith<PatchException> { LocalNetworkEdits.hookOnResume(lookup) }
        assertEquals(count, activity.methods.single { it.name == "onResume" }.implementation!!.instructions.count())
    }

    @Test
    fun `validate accepts only 2_0_0_6528 build 6528`() {
        SafeIntercomBuild.validate("pl.safe.intercom", "2.0.0.6528", "6528")
        assertFailsWith<PatchException> { SafeIntercomBuild.validate("pl.safe.intercom.test", "2.0.0.6528", "6528") }
        assertFailsWith<PatchException> { SafeIntercomBuild.validate("pl.safe.intercom", "2.0.0.6529", "6528") }
        assertFailsWith<PatchException> { SafeIntercomBuild.validate("pl.safe.intercom", "2.0.0.6528", "6529") }
    }

    @Test
    fun `patch is selected by default non-experimental and restricted to the analyzed ARM64 build`() {
        assertEquals("Allow local network access", allowLocalNetworkPatch.name)
        assertEquals("Adds and requests local network access on Android 17 so intercoms work without a VPN.", allowLocalNetworkPatch.description)
        assertTrue(allowLocalNetworkPatch.default)
        val compatibility = allowLocalNetworkPatch.compatibility!!.single()
        assertEquals("pl.safe.intercom", compatibility.packageName)
        val target = compatibility.targets.single()
        assertFalse(target.isExperimental)
        assertEquals("2.0.0.6528", target.version)
        assertEquals(mapOf(SupportedAbi.ARM64_V8A to 6528), target.versionCodes)
        assertEquals(29, target.minSdk)
        assertNull(target.description)
    }

    @Test
    fun `integration - dex hash and onResume hook against the authorized original`() {
        val path = System.getProperty("safeintercom.test.archive")
        assumeTrue(!path.isNullOrBlank(), "Set SAFE_INTERCOM_TEST_ARCHIVE to the authorized original base.apk")
        val dex = AppArchive(path!!).use { it.read("classes.dex") }
        assertEquals(SafeIntercomBuild.dexSha256, NativePatcher.sha256(dex))
        val classes = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), ByteArrayInputStream(dex)).classes
        val activity = MutableClass(classes.single { it.type == LocalNetworkEdits.activityType })
        val onResume = activity.methods.single { it.name == "onResume" }
        val original = onResume.implementation!!.instructions.toList()
        LocalNetworkEdits.hookOnResume { activity }
        val patched = onResume.implementation!!.instructions.toList()
        assertEquals(original, patched.drop(1))
        assertEquals(Opcode.INVOKE_STATIC, patched.first().opcode)
        assertFailsWith<PatchException> { LocalNetworkEdits.hookOnResume { activity } }
    }

    private fun method(
        name: String, returns: String = "V", parameters: List<String> = emptyList(),
    ): Method = ImmutableMethod(
        LocalNetworkEdits.activityType, name, parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
        returns, 1, emptySet(), emptySet(),
        ImmutableMethodImplementation(6, listOf(
            ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 5, 0, 0, 0, 0,
                ImmutableMethodReference("Landroid/app/Activity;", "isFinishing", emptyList(), "Z")),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        ), emptyList(), emptyList()),
    )

    private fun activity(
        name: String = LocalNetworkEdits.activityType,
        methods: List<Method> = listOf(method("onResume"), method("onPause")),
    ) = MutableClass(ImmutableClassDef(name, 1, "Ljava/lang/Object;", emptyList(), null, emptySet(), emptyList(), methods))
}
