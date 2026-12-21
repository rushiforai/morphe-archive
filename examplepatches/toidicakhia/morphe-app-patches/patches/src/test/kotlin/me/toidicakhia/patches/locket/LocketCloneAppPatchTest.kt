package me.toidicakhia.patches.locket

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.OptionException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.fixes.cloneLocketManifest
import me.toidicakhia.patches.locket.fixes.findFirebaseAndroidPackageHeaderSites
import me.toidicakhia.patches.locket.fixes.findRemoteConfigBodyPackageNameSites
import me.toidicakhia.patches.locket.fixes.isFirebaseRegistrationValidator
import me.toidicakhia.patches.locket.fixes.locketCloneAppPatch
import me.toidicakhia.patches.locket.network.locketSpoofFirebaseCertPatch
import org.w3c.dom.Element

class LocketCloneAppPatchTest {
    @Test
    @Suppress("UNCHECKED_CAST")
    fun `cloning is opt-in and requires a distinct package and literal app name`() {
        val patch = locketCloneAppPatch
        assertFalse(patch.default)
        assertEquals(LocketCategories.EXPERT, patch.category)
        assertEquals("com.locket.Locket", patch.compatibility?.single()?.packageName)
        val id = patch.options["packageName"] as Option<String>
        val label = patch.options["appName"] as Option<String>
        assertEquals("com.locket.Locket.morphe", id.default)
        assertEquals("Locket Clone", label.default)
        try {
            id.value = "org.example.Work_2"
            label.value = "Locket Công việc"
            for (invalid in listOf("com.locket.Locket", "single", "com..app", "com.2", "bad.id!", "com.locket.class",
                "com.new.app", "com.locket.true", "com.locket.null", "a." + "x".repeat(222))) {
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
    fun `isolates providers and icons without changing real classes or external links`() {
        val original = "com.locket.Locket"
        val permission = "DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
        val authorities = listOf("androidx-startup", "photos", "cropper.fileprovider")
        val xml = """
            <manifest package="$original">
                <permission android:name="$original.$permission" android:protectionLevel="signature"/>
                <uses-permission android:name="$original.$permission"/>
                <uses-permission android:name="android.permission.CAMERA"/>
                <application android:label="@string/app_name">
                    ${authorities.joinToString("") { """<provider android:authorities="$original.$it"/>""" }}
                    <activity-alias android:name="$original.MainActivity" android:targetActivity="com.locket.app.MainActivity"/>
                    <activity-alias android:name="$original.MainActivityDefault" android:enabled="false"/>
                    <activity-alias android:name="$original.MainActivityFlatBlue" android:enabled="false"/>
                    <activity-alias android:name="$original.AppEntry"/>
                    <receiver android:name="$original.Widget"/>
                    <activity android:name="com.locket.app.MainActivity"><intent-filter>
                        <data android:scheme="$original" android:host="spotify-login-callback"/>
                    </intent-filter></activity>
                </application>
            </manifest>
        """.trimIndent()
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())
        fun attr(tag: String, key: String, index: Int = 0) =
            (doc.getElementsByTagName(tag).item(index) as Element).getAttribute("android:$key")

        cloneLocketManifest(doc, "org.example.work", "Work & Life")
        assertEquals("org.example.work", doc.documentElement.getAttribute("package"))
        assertEquals("Work & Life", attr("application", "label"))
        authorities.forEachIndexed { i, suffix ->
            assertEquals("org.example.work.$suffix", attr("provider", "authorities", i))
        }
        assertEquals("org.example.work.$permission", attr("permission", "name"))
        assertEquals("signature", attr("permission", "protectionLevel"))
        assertEquals("org.example.work.$permission", attr("uses-permission", "name"))
        assertEquals("android.permission.CAMERA", attr("uses-permission", "name", 1))
        for (i in 0..2) assertEquals("Work & Life", attr("activity-alias", "label", i))
        assertEquals("$original.MainActivity", attr("activity-alias", "name"))
        assertEquals("com.locket.app.MainActivity", attr("activity-alias", "targetActivity"))
        assertEquals("org.example.work.MainActivityDefault", attr("activity-alias", "name", 1))
        assertEquals("org.example.work.MainActivityFlatBlue", attr("activity-alias", "name", 2))
        assertEquals("false", attr("activity-alias", "enabled", 2))
        assertEquals("$original.AppEntry", attr("activity-alias", "name", 3))
        assertEquals("$original.Widget", attr("receiver", "name"))
        assertEquals(original, attr("data", "scheme"))
    }

    @Test
    fun `renames all original package-prefixed permission elements and matching uses-permission`() {
        val original = "com.locket.Locket"
        val xml = """
            <manifest package="$original">
                <permission android:name="$original.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" android:protectionLevel="signature"/>
                <permission android:name="$original.permission.C2D_MESSAGE" android:protectionLevel="signature"/>
                <permission android:name="com.other.CUSTOM_PERM" android:protectionLevel="normal"/>
                <uses-permission android:name="$original.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"/>
                <uses-permission android:name="$original.permission.C2D_MESSAGE"/>
                <uses-permission android:name="com.other.CUSTOM_PERM"/>
                <uses-permission android:name="android.permission.CAMERA"/>
                <application android:label="@string/app_name"/>
            </manifest>
        """.trimIndent()
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())
        fun attr(tag: String, key: String, index: Int) =
            (doc.getElementsByTagName(tag).item(index) as Element).getAttribute("android:$key")

        cloneLocketManifest(doc, "org.example.work", "Work")
        assertEquals("org.example.work.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION", attr("permission", "name", 0))
        assertEquals("org.example.work.permission.C2D_MESSAGE", attr("permission", "name", 1))
        assertEquals("com.other.CUSTOM_PERM", attr("permission", "name", 2))
        assertEquals("org.example.work.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION", attr("uses-permission", "name", 0))
        assertEquals("org.example.work.permission.C2D_MESSAGE", attr("uses-permission", "name", 1))
        assertEquals("com.other.CUSTOM_PERM", attr("uses-permission", "name", 2))
        assertEquals("android.permission.CAMERA", attr("uses-permission", "name", 3))
    }

    @Test
    fun `finds X-Android-Package header sites across both orderings, add and set, and range invokes`() {
        val getPkg = ImmutableMethodReference("Landroid/content/Context;", "getPackageName",
            emptyList(), "Ljava/lang/String;")
        val addProp = ImmutableMethodReference("Ljava/net/URLConnection;", "addRequestProperty",
            listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V")
        val setHttpProp = ImmutableMethodReference("Ljava/net/HttpURLConnection;", "setRequestProperty",
            listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V")
        val setProp = ImmutableMethodReference("Ljava/net/URLConnection;", "setRequestProperty",
            listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V")

        // Ordering A: key loaded before getPackageName(), addRequestProperty on URLConnection.
        val orderingA = listOf(
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("X-Android-Package")),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 2, 0, 0, 0, 0, getPkg),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 6, 1, 3, 0, 0, addProp))
        assertEquals(listOf(3 to 3), findFirebaseAndroidPackageHeaderSites(orderingA))

        // Ordering B: getPackageName() before key load, setRequestProperty on HttpURLConnection.
        val orderingB = listOf(ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 2, 0, 0, 0, 0, getPkg),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            ImmutableInstruction21c(Opcode.CONST_STRING, 3, ImmutableStringReference("X-Android-Package")),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 10, 3, 0, 0, 0, setHttpProp))
        assertEquals(listOf(3 to 0), findFirebaseAndroidPackageHeaderSites(orderingB))

        // Range invoke with high value register (v18).
        val rangeInvoke = listOf(
            ImmutableInstruction21c(Opcode.CONST_STRING, 17, ImmutableStringReference("X-Android-Package")),
            ImmutableInstruction3rc(Opcode.INVOKE_VIRTUAL_RANGE, 16, 3, setProp))
        assertEquals(listOf(1 to 18), findFirebaseAndroidPackageHeaderSites(rangeInvoke))
    }

    @Test
    fun `ignores clobbered key register, unrelated headers, and aliased value register`() {
        val setProp = ImmutableMethodReference("Ljava/net/URLConnection;", "setRequestProperty",
            listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V")

        val clobberedKey = listOf(
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("X-Android-Package")),
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("X-Android-Cert")),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 6, 1, 2, 0, 0, setProp))
        assertEquals(emptyList(), findFirebaseAndroidPackageHeaderSites(clobberedKey))

        val aliasedValue = listOf(
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("X-Android-Package")),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 6, 1, 1, 0, 0, setProp))
        assertEquals(emptyList(), findFirebaseAndroidPackageHeaderSites(aliasedValue))
    }

    @Test
    fun `matches FirebaseRegistration package validator structurally and rejects non-matching shapes`() {
        val validatorBody = listOf(
            ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("Failed requirement.")),
            ImmutableInstruction21c(Opcode.CONST_STRING, 3, ImmutableStringReference("1:[0-9]+:android:[a-f0-9]+")),
            ImmutableInstruction21c(Opcode.CONST_STRING, 3, ImmutableStringReference("REPLACE_")))
        assertTrue(
            isFirebaseRegistrationValidator(
                classType = "Lqt6;",
                isStatic = false,
                parameterTypes = listOf("Ljava/lang/String;"),
                returnType = "Lqt6;",
                instructions = validatorBody,
            ),
        )
        assertFalse(
            isFirebaseRegistrationValidator(
                classType = "Lqt6;",
                isStatic = true,
                parameterTypes = listOf("Ljava/lang/String;"),
                returnType = "Lqt6;",
                instructions = validatorBody,
            ),
        )
        assertFalse(
            isFirebaseRegistrationValidator(
                classType = "Lqt6;",
                isStatic = false,
                parameterTypes = listOf("Ljava/lang/String;"),
                returnType = "V",
                instructions = validatorBody,
            ),
        )
        assertFalse(
            isFirebaseRegistrationValidator(
                classType = "Lqt6;",
                isStatic = false,
                parameterTypes = listOf("Ljava/lang/String;"),
                returnType = "Lqt6;",
                instructions = validatorBody.dropLast(1),
            ),
        )
    }

    @Test
    fun `finds Remote Config JSON body packageName map put sites and ignores unrelated puts`() {
        val getPkg = ImmutableMethodReference("Landroid/content/Context;", "getPackageName",
            emptyList(), "Ljava/lang/String;")
        val mapPut = ImmutableMethodReference("Ljava/util/HashMap;", "put",
            listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "Ljava/lang/Object;")
        val valid = listOf(ImmutableInstruction21c(Opcode.CONST_STRING, 4, ImmutableStringReference("packageName")),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 3, 0, 0, 0, 0, getPkg),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 0, 4, 3, 0, 0, mapPut))
        assertEquals(listOf(3 to 3), findRemoteConfigBodyPackageNameSites(valid))

        val clobbered = listOf(ImmutableInstruction21c(Opcode.CONST_STRING, 4, ImmutableStringReference("packageName")),
            ImmutableInstruction21c(Opcode.CONST_STRING, 4, ImmutableStringReference("sdkVersion")),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 0, 4, 3, 0, 0, mapPut))
        assertEquals(emptyList(), findRemoteConfigBodyPackageNameSites(clobbered))
    }

    @Test
    fun `clone patch depends on Firebase cert and package spoofing patches`() {
        assertTrue(locketSpoofFirebaseCertPatch in locketCloneAppPatch.dependencies,
            "Clone app must depend on Spoof Firebase signing certificate so X-Android-Package and X-Android-Cert match")
        assertTrue(locketCloneAppPatch.dependencies.size >= 2,
            "Clone app must depend on both the Firebase package spoofing bytecode patch and cert spoof patch")
    }
}
