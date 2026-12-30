package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.*
import org.w3c.dom.Document
import org.w3c.dom.Element

class NiagaraPatchTest {
    private val androidNs = "http://schemas.android.com/apk/res/android"

    private fun manifest(vararg activities: String): Document {
        val body = activities.joinToString("") { """<activity android:name="$it"/>""" }
        val xml = """<manifest xmlns:android="$androidNs"><application>$body</application></manifest>"""
        return DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder().parse(ByteArrayInputStream(xml.toByteArray()))
    }

    private fun activities(doc: Document): List<Element> =
        doc.getElementsByTagName("activity").let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

    @Test
    fun `declares one private activity in its own task`() {
        val doc = manifest(TouchLockoutEdits.homeActivityName)
        TouchLockoutEdits.addActivity(doc)
        val (home, release) = activities(doc)
        assertEquals(TouchLockoutEdits.homeActivityName, home.getAttributeNS(androidNs, "name"))
        assertEquals(1, home.attributes.length)
        assertEquals("application", release.parentNode.nodeName)
        val attributes = (0 until release.attributes.length).associate {
            release.attributes.item(it).nodeName to release.attributes.item(it).nodeValue
        }
        assertEquals(
            mapOf(
                "android:name" to "io.github.wunderwungiel.patches.niagara.runtime.TouchReleaseActivity",
                "android:exported" to "false",
                "android:excludeFromRecents" to "true",
                "android:launchMode" to "singleTask",
                "android:screenOrientation" to "behind",
                "android:taskAffinity" to "io.github.wunderwungiel.patches.niagara.touchrelease",
                "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
            ),
            attributes,
        )
    }

    @Test
    fun `rejects a manifest without the home activity or with the helper already declared`() {
        for (doc in listOf(manifest("other"), manifest(TouchLockoutEdits.homeActivityName, TouchLockoutEdits.releaseActivityName))) {
            val before = activities(doc).size
            assertFailsWith<PatchException> { TouchLockoutEdits.addActivity(doc) }
            assertEquals(before, activities(doc).size)
        }
    }

    @Test
    fun `declares the settings permission once and keeps the rest of the manifest`() {
        val doc = manifest(TouchLockoutEdits.homeActivityName)
        TouchLockoutEdits.addSettingsPermission(doc)
        val permission = doc.documentElement.firstChild as Element
        assertEquals("uses-permission", permission.nodeName)
        assertEquals("android.permission.WRITE_SECURE_SETTINGS", permission.getAttributeNS(androidNs, "name"))
        assertEquals(1, permission.attributes.length)
        assertEquals(1, activities(doc).size)
        assertFailsWith<PatchException> { TouchLockoutEdits.addSettingsPermission(doc) }
        assertEquals(1, doc.getElementsByTagName("uses-permission").length)
    }

    @Test
    fun `premium patch is restricted to the analyzed build`() {
        assertEquals("Unlock premium", unlockPremiumPatch.name)
        assertEquals("Unlocks Niagara Pro and skips the 7-day trial prompt.", unlockPremiumPatch.description)
        assertTrue(unlockPremiumPatch.default)
        val compatibility = unlockPremiumPatch.compatibility!!.single()
        assertEquals("bitpit.launcher", compatibility.packageName)
        val target = compatibility.targets.single()
        assertEquals("1.16.43", target.version)
        assertEquals(SupportedAbi.entries.associateWith { 1650 }, target.versionCodes)
        assertEquals(26, target.minSdk)
        assertFalse(target.isExperimental)
    }

    @Test
    fun `validate accepts only 1_16_43 build 1650`() {
        NiagaraBuild.validate("bitpit.launcher", "1.16.43", "1650")
        assertFailsWith<PatchException> { NiagaraBuild.validate("bitpit.launcher.beta", "1.16.43", "1650") }
        assertFailsWith<PatchException> { NiagaraBuild.validate("bitpit.launcher", "1.16.44", "1650") }
        assertFailsWith<PatchException> { NiagaraBuild.validate("bitpit.launcher", "1.16.43", "1651") }
    }

    @Test
    fun `one ui touch delay patch is non-experimental and not selected by default`() {
        assertEquals("Fix One UI touch delay", fixTouchDelayPatch.name)
        assertFalse(fixTouchDelayPatch.default)
        val compatibility = fixTouchDelayPatch.compatibility!!.single()
        assertEquals("bitpit.launcher", compatibility.packageName)
        val target = compatibility.targets.single()
        assertFalse(target.isExperimental)
        assertEquals("1.16.43", target.version)
        assertEquals(SupportedAbi.entries.associateWith { 1650 }, target.versionCodes)
        assertEquals(26, target.minSdk)
    }

    @Test
    fun `declares the shizuku client once`() {
        val doc = manifest(TouchLockoutEdits.homeActivityName)
        ShizukuClient.declare(doc)
        val permission = doc.documentElement.firstChild as Element
        assertEquals("uses-permission", permission.nodeName)
        assertEquals(ShizukuClient.permission, permission.getAttributeNS(androidNs, "name"))
        val provider = doc.getElementsByTagName("provider").item(0) as Element
        assertEquals("application", provider.parentNode.nodeName)
        assertEquals("rikka.shizuku.ShizukuProvider", provider.getAttributeNS(androidNs, "name"))
        assertEquals("bitpit.launcher.shizuku", provider.getAttributeNS(androidNs, "authorities"))
        assertEquals("true", provider.getAttributeNS(androidNs, "exported"))
        assertEquals("android.permission.INTERACT_ACROSS_USERS_FULL", provider.getAttributeNS(androidNs, "permission"))
        assertEquals(1, activities(doc).size)
        assertFailsWith<PatchException> { ShizukuClient.declare(doc) }
        assertEquals(1, doc.getElementsByTagName("provider").length)
    }

    @Test
    fun `close to icon patch is restricted to the analyzed build and not selected by default`() {
        assertEquals("Close apps into their icon", closeToIconPatch.name)
        assertFalse(closeToIconPatch.default)
        val target = closeToIconPatch.compatibility!!.single().targets.single()
        assertEquals("1.16.43", target.version)
        assertFalse(target.isExperimental)
    }

    @Test
    fun `both weather patches are selected by default and restricted to the analyzed build`() {
        for ((patch, name) in listOf(openMeteoPatch to "Use Open-Meteo weather", openBreezyWeatherPatch to "Open Breezy Weather")) {
            assertEquals(name, patch.name)
            assertTrue(patch.default)
            assertEquals(NiagaraBuild.compatibility, patch.compatibility!!.single())
        }
    }

    @Test
    fun `search keyboard patch is selected by default and restricted to the analyzed build`() {
        assertEquals("Fix search keyboard", fixSearchKeyboardPatch.name)
        assertEquals(
            "Shows the keyboard when search is opened right after swiping home, where Niagara sometimes leaves it hidden.",
            fixSearchKeyboardPatch.description,
        )
        assertTrue(fixSearchKeyboardPatch.default)
        assertEquals(NiagaraBuild.compatibility, fixSearchKeyboardPatch.compatibility!!.single())
    }

    @Test
    fun `runtime brings every class it needs`() {
        val dex = javaClass.classLoader.getResourceAsStream("extensions/niagara.mpe")!!.use { it.readBytes() }
        val file = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), ByteArrayInputStream(dex))
        val own = file.classes.map { it.type }.toSet()
        val used = file.classes.flatMap { type ->
            listOfNotNull(type.superclass) + type.interfaces + type.fields.map { it.type } + type.methods.flatMap { method ->
                method.parameterTypes.map { it.toString() } + method.returnType +
                    method.implementation?.instructions?.toList().orEmpty().mapNotNull { instruction ->
                        when (val reference = (instruction as? ReferenceInstruction)?.reference) {
                            is MethodReference -> reference.definingClass
                            is FieldReference -> reference.definingClass
                            is TypeReference -> reference.type
                            else -> null
                        }
                    }
            }
        }.map { it.trimStart('[') }.filter { it.startsWith("L") }.toSet()
        val android = listOf("Landroid/", "Ljava/", "Ljavax/", "Ldalvik/", "Lorg/json/")
        assertEquals(emptySet(), used.filter { type -> type !in own && android.none(type::startsWith) }.toSet())
    }
}
