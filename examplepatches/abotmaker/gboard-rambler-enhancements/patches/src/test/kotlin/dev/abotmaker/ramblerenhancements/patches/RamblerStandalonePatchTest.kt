package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory

class RamblerStandalonePatchTest {
    private val newId = "dev.example.keyboard"

    @Test
    fun gboardWuAlwaysWinsOverRunningOnOurOwn() {
        for (forced in listOf(true, false)) for (selected in listOf(true, false)) {
            assertEquals(RamblerBasePack.GBOARDWU, decideBasePack(true, forced, selected))
        }
        assertEquals(RamblerBasePack.OTHER, decideBasePack(false, true, true))
        assertEquals(RamblerBasePack.STANDALONE, decideBasePack(false, false, true))
        assertEquals(RamblerBasePack.NONE, decideBasePack(false, false, false))
    }

    @Test
    fun gboardWuIsRecognisedByItsCodeAndNotByOurs() {
        assertTrue(isGboardWuClass("Ldev/jason/gboardpatches/extension/settings/Anything;"))
        assertFalse(isGboardWuClass("Ldev/abotmaker/ramblerenhancements/RamblerFlagRuntime;"))
        assertFalse(isGboardWuClass("Ldev/jason/other/Thing;"))
    }

    @Test
    fun renameMovesEverythingThatHasToBeUnique() {
        val manifest = parse(MANIFEST)
        renameApp(manifest, newId)
        val root = manifest.documentElement
        assertEquals(newId, root.getAttribute("package"))
        assertEquals("", root.androidAttr("requiredSplitTypes").orEmpty())

        assertEquals("$newId.permission.C2D", manifest.only("permission").androidAttr("name"))
        assertEquals(
            listOf("$newId.permission.C2D", "android.permission.INTERNET"),
            manifest.all("uses-permission").map { it.androidAttr("name") },
        )
        val provider = manifest.only("provider")
        assertEquals("$newId.files;com.other.app.files", provider.androidAttr("authorities"))
        assertEquals("$newId.permission.C2D", provider.androidAttr("readPermission"))
        assertEquals("deeplink.$newId", manifest.only("data").androidAttr("host"))

        // Classes and their private action names stay where they are in the code.
        assertEquals("$GBOARD_PACKAGE.Settings", manifest.only("activity").androidAttr("name"))
        assertEquals("$GBOARD_PACKAGE.OPEN", manifest.only("action").androidAttr("name"))
        assertEquals(listOf("keep"), manifest.all("meta-data").map { it.androidAttr("name") })
    }

    @Test
    fun keepingGooglesIdChangesNothing() {
        val manifest = parse(MANIFEST)
        renameApp(manifest, GBOARD_PACKAGE)
        assertEquals(GBOARD_PACKAGE, manifest.documentElement.getAttribute("package"))
        assertEquals("$GBOARD_PACKAGE.permission.C2D", manifest.only("permission").androidAttr("name"))
    }

    @Test
    fun setsNameAndIdOnlyWhenNobodyElseDoes() {
        val stock = parse(MANIFEST)
        assertTrue(setsAppIdentity(RamblerBasePack.STANDALONE, stock, DEFAULT_APP_ID))
        assertTrue(setsAppIdentity(RamblerBasePack.GBOARDWU, stock, DEFAULT_APP_ID))
        assertTrue(setsAppIdentity(RamblerBasePack.GBOARDWU, stock, newId))
        // Google's ID typed on purpose, or another pack that is meant to keep it.
        assertFalse(setsAppIdentity(RamblerBasePack.GBOARDWU, stock, GBOARD_PACKAGE))
        assertFalse(setsAppIdentity(RamblerBasePack.OTHER, stock, DEFAULT_APP_ID))
        assertFalse(setsAppIdentity(RamblerBasePack.NONE, stock, DEFAULT_APP_ID))

        val renamed = parse(MANIFEST).also { renameApp(it, newId) }
        assertFalse(setsAppIdentity(RamblerBasePack.GBOARDWU, renamed, DEFAULT_APP_ID))

        // GboardWu's Package Rename told to keep Google's ID still changes the name.
        val kept = parse(MANIFEST)
        kept.only("application").setAndroidAttr("label", "@string/gboard_patches_app_display_name")
        assertFalse(setsAppIdentity(RamblerBasePack.GBOARDWU, kept, DEFAULT_APP_ID))
    }

    @Test
    fun findsTheFileWithTheSpellCheckersName() {
        assertEquals("res/xml/spelling.xml", metaDataXmlPath(parse(GBOARD_META_DATA), SPELL_CHECKER_META_DATA))
        assertEquals(null, metaDataXmlPath(parse(MANIFEST), SPELL_CHECKER_META_DATA))
    }

    @Test
    fun gboardWusOwnNameIsRecognised() {
        val manifest = parse(MANIFEST)
        assertFalse(hasGboardWuName(manifest))
        manifest.only("application").setAndroidAttr("label", "@string/gboard_patches_app_display_name")
        assertTrue(hasGboardWuName(manifest))
    }

    @Test
    fun onlySharingWithGoogleIsOffByDefault() {
        val strings = parse(
            """
            <resources>
                <string name="s1">enable_user_metrics</string>
                <string name="s2">user_enable_federated_training</string>
                <string name="s3">show_suggestions</string>
            </resources>
            """,
        )
        val names = stringNames(strings, SHARING_KEYS)
        assertEquals(mapOf(SHARING_KEYS[0] to "s1", SHARING_KEYS[1] to "s2"), names)

        val arrays = parse(
            """
            <resources>
                <array name="a"><item>@string/s3</item><item>@bool/b3</item><item>@string/s1</item><item>@bool/b1</item></array>
                <array name="b"><item>@string/s1</item><item>@bool/b1</item></array>
                <array name="c"><item>@string/s2</item><item>@bool/b2</item></array>
            </resources>
            """,
        )
        assertEquals("b1", defaultOfSetting(arrays, "s1"))
        assertEquals("b2", defaultOfSetting(arrays, "s2"))

        val bools = parse(
            """<resources><bool name="b1">true</bool><bool name="b2">true</bool><bool name="b3">true</bool></resources>""",
        )
        assertTrue(turnOffBool(bools, "b1"))
        assertEquals(listOf("false", "true", "true"), bools.all("bool").map { it.textContent })
    }

    @Test
    fun aDefaultThatOtherSettingsUseTooStaysAsItIs() {
        val arrays = parse(
            """
            <resources>
                <array name="a"><item>@string/s1</item><item>@bool/yes</item><item>@string/s3</item><item>@bool/yes</item></array>
            </resources>
            """,
        )
        assertEquals(null, defaultOfSetting(arrays, "s1"))
        assertEquals(null, defaultOfSetting(arrays, "unknown"))
        assertFalse(turnOffBool(parse("""<resources><bool name="a">true</bool></resources>"""), "b"))
    }

    @Test
    fun gboardWusSettingsRowFollowsTheNewId() {
        val screen = parse(
            """<PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <intent android:targetPackage="$GBOARD_PACKAGE" android:targetClass="a.B"/>
                <intent android:targetPackage="com.other.app"/><intent/></PreferenceScreen>""",
        )
        retargetOwnIntents(screen, newId)
        assertEquals(
            listOf(newId, "com.other.app", null),
            screen.all("intent").map { it.androidAttr("targetPackage")?.ifEmpty { null } },
        )
    }

    @Test
    fun aTypedIdIsNeverSilentlyIgnored() {
        requireSameAppId(currentId = "com.custom.gboardwu", requestedId = DEFAULT_APP_ID)
        requireSameAppId(currentId = "com.custom.gboardwu", requestedId = "com.custom.gboardwu")
        val error = assertThrows(PatchException::class.java) {
            requireSameAppId(currentId = DEFAULT_APP_ID, requestedId = newId)
        }
        assertTrue(error.message!!.contains(newId) && error.message!!.contains(DEFAULT_APP_ID))
    }

    @Test
    fun nameAndIdOptionsRefuseWhatAndroidRefuses() {
        assertTrue(isValidAppName(DEFAULT_APP_NAME))
        assertTrue(isValidAppName("Mom's \"best\" клавиатура"))
        for (bad in listOf(null, "", " ", " Padded", "@string/x", "?attr", "a\nb", "x".repeat(41))) {
            assertFalse("$bad", isValidAppName(bad))
        }
        assertTrue(isValidAppId(DEFAULT_APP_ID))
        for (bad in listOf(null, "", "single", "com..x", "com.1abc", "com.a b", "com.x.", "com.é.x")) {
            assertFalse("$bad", isValidAppId(bad))
        }
        assertEquals("\"Mom\\'s \\\"best\\\" \\\\\"", quoteAndroidString("Mom's \"best\" \\"))
    }

    @Test
    fun homeEntryGoesOnTopOnce() {
        val tag = "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
        val screen = parse(
            """<PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <$tag android:key="languages"/><$tag android:key="theme"/></PreferenceScreen>""",
        )
        injectHomeSettingsEntry(screen)
        injectHomeSettingsEntry(screen)
        assertEquals(
            listOf(HOME_ENTRY_KEY, "languages", "theme"),
            screen.all(tag).map { it.androidAttr("key") },
        )
        val unknown = parse("<PreferenceScreen/>")
        injectHomeSettingsEntry(unknown)
        assertEquals(0, unknown.documentElement.childNodes.length)
    }

    @Test
    fun signatureCheckAnswersYesOnEveryPath() {
        val method = twoReturns("Z")
        assertFalse(isSignatureCheckForced(method))
        forceSignatureCheck(method)
        val once = method.implementation!!.instructions.map { it.opcode }
        assertTrue(isSignatureCheckForced(method))
        assertEquals(2, once.count { it == Opcode.RETURN })
        // Running again, or after a pack that did the same, adds nothing.
        forceSignatureCheck(method)
        assertEquals(once, method.implementation!!.instructions.map { it.opcode })
        assertJumpLandsOn(method, Opcode.CONST_4)
    }

    @Test
    fun rewriteHandlerIsAskedOnEveryPath() {
        val method = twoReturns("I")
        routeRewriteHandler(method)
        val instructions = method.implementation!!.instructions.toList()
        val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN }
        assertEquals(2, returns.size)
        for (index in returns) {
            assertEquals(Opcode.MOVE_RESULT, instructions[index - 1].opcode)
            assertTrue((instructions[index - 2] as ReferenceInstruction).reference.toString()
                .endsWith("->rewriteHandler(I)I"))
        }
        assertJumpLandsOn(method, Opcode.INVOKE_STATIC_RANGE)
    }

    private fun assertJumpLandsOn(method: MutableMethod, expected: Opcode) {
        val instructions = method.implementation!!.instructions.toList()
        val jump = instructions.indexOfFirst { it.opcode == Opcode.IF_EQZ }
        val target = (instructions[jump] as BuilderInstruction21t).target.location.index
        assertTrue((instructions[jump] as OffsetInstruction).codeOffset > 0)
        assertEquals(expected, instructions[target].opcode)
    }

    /** `if (v0 == 0) return v0; else return v1`, with a jump straight onto the second return. */
    private fun twoReturns(type: String): MutableMethod {
        val body = MutableMethodImplementation(2)
        body.addInstruction(BuilderInstruction11n(Opcode.CONST_4, 0, 0))
        body.addInstruction(BuilderInstruction21t(Opcode.IF_EQZ, 0, body.newLabelForIndex(0)))
        body.addInstruction(BuilderInstruction11x(Opcode.RETURN, 0))
        body.addInstruction(BuilderInstruction10x(Opcode.NOP))
        body.addInstruction(BuilderInstruction11x(Opcode.RETURN, 0))
        body.replaceInstruction(1, BuilderInstruction21t(Opcode.IF_EQZ, 0, body.newLabelForIndex(4)))
        return ImmutableMethod(
            "Lx;", "a", emptyList(), type,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, body,
        ).toMutable()
    }

    private fun Document.all(tag: String): List<Element> =
        getElementsByTagName(tag).let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

    private fun Document.only(tag: String): Element = all(tag).single()

    private fun parse(xml: String): Document = DocumentBuilderFactory.newInstance()
        .apply { isNamespaceAware = true }
        .newDocumentBuilder()
        .parse(InputSource(StringReader(xml.trim())))

    private companion object {
        const val GBOARD_META_DATA = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application>
                    <meta-data android:name="other" android:resource="@xml/other"/>
                    <service>
                        <meta-data android:name="android.view.textservice.scs" android:resource="@xml/spelling"/>
                    </service>
                </application>
            </manifest>
            """
        const val MANIFEST = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android"
                package="com.google.android.inputmethod.latin" android:requiredSplitTypes="base__abi">
                <permission android:name="com.google.android.inputmethod.latin.permission.C2D"/>
                <uses-permission android:name="com.google.android.inputmethod.latin.permission.C2D"/>
                <uses-permission android:name="android.permission.INTERNET"/>
                <application>
                    <meta-data android:name="com.android.vending.splits.required" android:value="true"/>
                    <meta-data android:name="keep"/>
                    <activity android:name=".Settings"><intent-filter>
                        <action android:name="com.google.android.inputmethod.latin.OPEN"/>
                        <data android:host="deeplink.com.google.android.inputmethod.latin"/>
                    </intent-filter></activity>
                    <provider android:name="a.B"
                        android:authorities="com.google.android.inputmethod.latin.files;com.other.app.files"
                        android:readPermission="com.google.android.inputmethod.latin.permission.C2D"/>
                </application>
            </manifest>"""
    }
}
