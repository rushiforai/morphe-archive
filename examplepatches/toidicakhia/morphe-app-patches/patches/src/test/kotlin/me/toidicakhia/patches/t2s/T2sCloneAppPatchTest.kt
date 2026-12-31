package me.toidicakhia.patches.t2s

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21s
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import me.toidicakhia.patches.t2s.cloneT2sManifest
import me.toidicakhia.patches.t2s.rewriteProcessNameLengthConstant
import me.toidicakhia.patches.t2s.cloneT2sShortcuts
import me.toidicakhia.patches.t2s.findHeaderAddValueRegister
import me.toidicakhia.patches.t2s.t2sCloneAppPatch
import me.toidicakhia.patches.t2s.t2sCloneCodeStringMap
import me.toidicakhia.patches.t2s.t2sSpoofFirebaseCertPatch
import org.w3c.dom.Element
import org.w3c.dom.Document

class T2sCloneAppPatchTest {
    private fun parse(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())

    private fun attr(doc: Document, tag: String, key: String, index: Int = 0): String =
        (doc.getElementsByTagName(tag).item(index) as Element).getAttribute("android:$key")

    @Test
    @Suppress("UNCHECKED_CAST")
    fun `cloning is opt-in and requires a distinct package and literal app name`() {
        val patch = t2sCloneAppPatch
        assertFalse(patch.default)
        assertEquals("hesoft.T2S", patch.compatibility?.single()?.packageName)
        val id = patch.options["packageName"] as Option<String>
        val label = patch.options["appName"] as Option<String>
        assertEquals("hesoft.T2S.morphe", id.default)
        assertEquals("T2S Clone", label.default)
        try {
            id.value = "org.example.T2S_Work_2"
            label.value = "T2S Công việc"
            for (invalid in listOf("hesoft.T2S", "single", "com..app", "com.2", "bad.id!", "com.hesoft.class",
                "hesoft.T2S.true", "hesoft.T2S.null", "a." + "x".repeat(222))) {
                assertFailsWith<OptionException.ValueValidationException> { id.value = invalid }
            }
            for (invalid in listOf(" ", "@string/app_name", "?attr/name", "a\nb")) {
                assertFailsWith<OptionException.ValueValidationException> { label.value = invalid }
            }
        } finally {
            id.reset()
            label.reset()
        }
    }

    @Test
    fun `isolates providers and label without changing app classes or browser alias`() {
        val original = "hesoft.T2S"
        val permission = "DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
        val authorities = listOf("androidx-startup", "cache_manager", "crosspreference", "fileprovider")
        val doc = parse("""
            <manifest package="$original">
                <permission android:name="$original.$permission" android:protectionLevel="signature"/>
                <uses-permission android:name="$original.$permission"/>
                <uses-permission android:name="android.permission.INTERNET"/>
                <application android:label="@string/t2s_app_name">
                    ${authorities.joinToString("") { """<provider android:authorities="$original.$it" android:name="hesoft.T2S.provider.P${it.replace(Regex("[^A-Za-z0-9]"), "")}"/>""" }}
                    <activity-alias android:name="$original.BuiltInBrowser" android:targetActivity="$original.AppActivity" android:label="@string/browser_built_in"/>
                    <activity android:name="$original.AppActivity"><intent-filter>
                        <action android:name="$original.action.file"/>
                        <data android:scheme="$original"/>
                    </intent-filter></activity>
                </application>
            </manifest>
        """.trimIndent())

        cloneT2sManifest(doc, "org.example.work", "T2S Work & Life")
        assertEquals("org.example.work", doc.documentElement.getAttribute("package"))
        assertEquals("T2S Work & Life", attr(doc, "application", "label"))
        authorities.forEachIndexed { index, suffix ->
            assertEquals("org.example.work.$suffix", attr(doc, "provider", "authorities", index))
            assertTrue(attr(doc, "provider", "name", index).startsWith("hesoft.T2S.provider."))
        }
        assertEquals("org.example.work.$permission", attr(doc, "permission", "name"))
        assertEquals("org.example.work.$permission", attr(doc, "uses-permission", "name"))
        assertEquals("android.permission.INTERNET", attr(doc, "uses-permission", "name", 1))
        assertEquals("hesoft.T2S.BuiltInBrowser", attr(doc, "activity-alias", "name"))
        assertEquals("hesoft.T2S.AppActivity", attr(doc, "activity-alias", "targetActivity"))
        assertEquals("@string/browser_built_in", attr(doc, "activity-alias", "label"))
        assertEquals("hesoft.T2S.AppActivity", attr(doc, "activity", "name"))
        assertEquals("hesoft.T2S.action.file", attr(doc, "action", "name"))
        assertEquals("hesoft.T2S", attr(doc, "data", "scheme"))
    }

    @Test
    fun `rejects an unexpected provider authority or original manifest package`() {
        val badAuthority = parse("""
            <manifest package="hesoft.T2S">
                <application android:label="@string/t2s_app_name">
                    <provider android:authorities="com.other.provider"/>
                </application>
            </manifest>
        """.trimIndent())
        assertFailsWith<PatchException> { cloneT2sManifest(badAuthority, "org.example.work", "T2S Clone") }

        val semicolon = parse("""
            <manifest package="hesoft.T2S">
                <application android:label="@string/t2s_app_name">
                    <provider android:authorities="hesoft.T2S.one;com.other.two"/>
                </application>
            </manifest>
        """.trimIndent())
        assertFailsWith<PatchException> { cloneT2sManifest(semicolon, "org.example.work", "T2S Clone") }

        val wrongPackage = parse("""
            <manifest package="com.other.app">
                <application android:label="@string/t2s_app_name"/>
            </manifest>
        """.trimIndent())
        assertFailsWith<PatchException> { cloneT2sManifest(wrongPackage, "org.example.work", "T2S Clone") }
    }

    @Test
    fun `retargets shortcut intents to the clone package while keeping target classes`() {
        val doc = parse("""
            <shortcuts xmlns:android="http://schemas.android.com/apk/res/android">
                <shortcut android:shortcutId="settings">
                    <intent android:targetPackage="hesoft.T2S" android:action="hesoft.T2S.action.settings" android:targetClass="hesoft.T2S.settings.SettingsActivity"/>
                </shortcut>
                <shortcut android:shortcutId="typespeak">
                    <intent android:targetPackage="hesoft.T2S" android:action="hesoft.T2S.action.type_speak" android:targetClass="hesoft.T2S.AppActivity"/>
                </shortcut>
                <shortcut android:shortcutId="external">
                    <intent android:targetPackage="com.other.app" android:action="com.other.ACTION" android:targetClass="com.other.Activity"/>
                </shortcut>
            </shortcuts>
        """.trimIndent())

        cloneT2sShortcuts(doc, "org.example.work")
        assertEquals("org.example.work", attr(doc, "intent", "targetPackage", 0))
        assertEquals("org.example.work", attr(doc, "intent", "targetPackage", 1))
        assertEquals("com.other.app", attr(doc, "intent", "targetPackage", 2))
        assertEquals("hesoft.T2S.settings.SettingsActivity", attr(doc, "intent", "targetClass", 0))
        assertEquals("hesoft.T2S.AppActivity", attr(doc, "intent", "targetClass", 1))
        assertEquals("com.other.ACTION", attr(doc, "intent", "action", 2))

        val noT2s = parse("""
            <shortcuts xmlns:android="http://schemas.android.com/apk/res/android">
                <shortcut android:shortcutId="external">
                    <intent android:targetPackage="com.other.app" android:targetClass="com.other.Activity"/>
                </shortcut>
            </shortcuts>
        """.trimIndent())
        assertFailsWith<PatchException> { cloneT2sShortcuts(noT2s, "org.example.work") }
    }

    @Test
    fun `rewrites cache manager authority and internal broadcast actions but not manifest actions or classes`() {
        val clone = "org.example.work"
        val replacements = t2sCloneCodeStringMap(clone)
        assertEquals("$clone.cache_manager", replacements["hesoft.T2S.cache_manager"])
        for (suffix in T2S_CLONE_BROADCAST_ACTION_SUFFIXES) {
            assertEquals("$clone.$suffix", replacements["hesoft.T2S.$suffix"])
        }
        for (kept in listOf("hesoft.T2S", "hesoft.T2S.action.file", "hesoft.T2S.show_speaking",
            "hesoft.T2S.SpeakService", "hesoft.T2S.C2S", "hesoft.T2S.BuiltInBrowser",
            "hesoft.T2S.ads.GoProFragment\$VM", "hesoft.T2S.AutoSleep.delay3")) {
            assertFalse(kept in replacements, "Unexpected clone rewrite for $kept")
        }
    }

    @Test
    fun `finds X-Android-Package header value register across orderings and range invokes`() {
        val getPkg = ImmutableMethodReference("Landroid/content/Context;", "getPackageName",
            emptyList(), "Ljava/lang/String;")
        val addProp = ImmutableMethodReference("Ljava/net/URLConnection;", "addRequestProperty",
            listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V")
        val setHttpProp = ImmutableMethodReference("Ljava/net/HttpURLConnection;", "setRequestProperty",
            listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V")
        val setProp = ImmutableMethodReference("Ljava/net/URLConnection;", "setRequestProperty",
            listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V")

        val orderingA = listOf(
            ImmutableInstruction21c(Opcode.CONST_STRING, 2, ImmutableStringReference("X-Android-Package")),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 2, 0, 0, 0, 0, getPkg),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 9, 2, 0, 0, 0, addProp),
        )
        assertEquals(3 to 0, findHeaderAddValueRegister(orderingA))

        val orderingB = listOf(
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 2, 0, 0, 0, 0, getPkg),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            ImmutableInstruction21c(Opcode.CONST_STRING, 3, ImmutableStringReference("X-Android-Package")),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 11, 3, 0, 0, 0, setHttpProp),
        )
        assertEquals(3 to 0, findHeaderAddValueRegister(orderingB))

        val rangeInvoke = listOf(
            ImmutableInstruction21c(Opcode.CONST_STRING, 17, ImmutableStringReference("X-Android-Package")),
            ImmutableInstruction3rc(Opcode.INVOKE_VIRTUAL_RANGE, 16, 3, setProp),
        )
        assertEquals(1 to 18, findHeaderAddValueRegister(rangeInvoke))

        val clobbered = listOf(
            ImmutableInstruction21c(Opcode.CONST_STRING, 2, ImmutableStringReference("X-Android-Package")),
            ImmutableInstruction21c(Opcode.CONST_STRING, 2, ImmutableStringReference("X-Android-Cert")),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 9, 2, 0, 0, 0, addProp),
        )
        assertEquals(null, findHeaderAddValueRegister(clobbered))

        val unrelated = listOf(
            ImmutableInstruction21c(Opcode.CONST_STRING, 2, ImmutableStringReference("X-Android-Cert")),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 9, 2, 0, 0, 0, addProp),
        )
        assertEquals(null, findHeaderAddValueRegister(unrelated))
    }

    @Test
    fun `rewrites the App onCreate process-name length check only`() {
        val lengthRef = ImmutableMethodReference("Ljava/lang/String;", "length", emptyList(), "I")
        val method = ImmutableMethod(
            "Lhesoft/T2S/App;",
            "onCreate",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(4),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    invoke-virtual {v0}, Ljava/lang/String;->length()I
                    move-result v0
                    const/16 v2, 0xa
                    if-ne v0, v2, :match
                    const/4 v3, 0x0
                    const/4 v3, 0x0
                    const/4 v3, 0x0
                    const/4 v3, 0x0
                    const/4 v3, 0x0
                    const/16 v1, 0xa
                    :match
                    return-void
                """.trimIndent(),
            )
        }
        val patched = rewriteProcessNameLengthConstant(method, originalLength = 10, cloneLength = 17)
        val widths = method.implementation!!.instructions.toList()
            .filterIsInstance<com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction>()
            .filter { it.opcode == Opcode.CONST_16 }
            .map { it.narrowLiteral }
        assertEquals(1, patched)
        assertEquals(listOf(17, 10), widths)
        assertEquals(0, rewriteProcessNameLengthConstant(method, originalLength = 10, cloneLength = 17))
    }

    @Test
    fun `clone patch depends on Firebase cert and package spoofing`() {
        assertTrue(t2sSpoofFirebaseCertPatch in t2sCloneAppPatch.dependencies)
        assertTrue(t2sCloneAppPatch.dependencies.size >= 2)
    }
}
