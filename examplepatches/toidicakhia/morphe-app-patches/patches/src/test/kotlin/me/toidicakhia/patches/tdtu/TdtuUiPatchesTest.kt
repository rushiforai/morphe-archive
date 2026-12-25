package me.toidicakhia.patches.tdtu

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.toidicakhia.patches.shared.Constants.TDTU_COMPATIBILITY
import me.toidicakhia.patches.tdtu.ui.HOME_WIDGET_RESOURCES
import me.toidicakhia.patches.tdtu.ui.addNoOpSetRequestedOrientation
import me.toidicakhia.patches.tdtu.ui.applyHomeWidgetsManifest
import me.toidicakhia.patches.tdtu.ui.applyRotationAndMultiWindowManifest
import me.toidicakhia.patches.tdtu.ui.applySettingsTileManifest
import me.toidicakhia.patches.tdtu.ui.hookExtraEntryOnNewIntent
import me.toidicakhia.patches.tdtu.ui.hookExtraEntryOnPostResume
import me.toidicakhia.patches.tdtu.ui.tdtuKeepScreenAwakePatch
import me.toidicakhia.patches.tdtu.ui.tdtuRotationManifestResourcePatch
import me.toidicakhia.patches.tdtu.ui.tdtuRotationPatch
import me.toidicakhia.patches.tdtu.ui.tdtuSettingsMenuPatch
import me.toidicakhia.patches.tdtu.ui.tdtuSettingsTileResourcePatch
import org.w3c.dom.Element
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class TdtuUiPatchesTest {

    private fun buildMainActivityClass(existingMethods: List<ImmutableMethod> = emptyList()): MutableClass =
        ImmutableClassDef(
            TDTU_MAIN_ACTIVITY_TYPE,
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            "Lp5/m;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            existingMethods,
        ).toMutable()

    @Test
    fun `ui patches declare exact metadata, defaults, compatibility, options, and dependencies`() {
        // 1. TdtuRotationPatch
        assertEquals("Unlock screen rotation and multi-window", tdtuRotationPatch.name)
        assertTrue(tdtuRotationPatch.default)
        assertNotNull(tdtuRotationPatch.description)
        assertTrue(tdtuRotationPatch.compatibility?.contains(TDTU_COMPATIBILITY) == true)
        assertTrue(tdtuRotationManifestResourcePatch in tdtuRotationPatch.dependencies)
        assertTrue(tdtuRotationManifestResourcePatch.compatibility?.contains(TDTU_COMPATIBILITY) == true)

        // 2. TdtuKeepScreenAwakePatch
        assertEquals("Keep screen awake", tdtuKeepScreenAwakePatch.name)
        assertFalse(tdtuKeepScreenAwakePatch.default)
        assertNotNull(tdtuKeepScreenAwakePatch.description)
        assertTrue(tdtuKeepScreenAwakePatch.compatibility?.contains(TDTU_COMPATIBILITY) == true)
        assertTrue(tdtuWindowHookPatch in tdtuKeepScreenAwakePatch.dependencies)

        // 3. TdtuSettingsMenuPatch
        assertEquals("Patches settings menu", tdtuSettingsMenuPatch.name)
        assertTrue(tdtuSettingsMenuPatch.default)
        assertNotNull(tdtuSettingsMenuPatch.description)
        assertTrue(tdtuSettingsMenuPatch.compatibility?.contains(TDTU_COMPATIBILITY) == true)
        assertEquals(
            setOf(
                tdtuSettingsTileResourcePatch,
                tdtuWindowHookPatch,
                tdtuPrefsHookPatch,
                tdtuPrefsSetStringHookPatch,
                tdtuNotificationHookPatch,
            ),
            tdtuSettingsMenuPatch.dependencies.toSet(),
        )
        assertTrue(tdtuSettingsTileResourcePatch.compatibility?.contains(TDTU_COMPATIBILITY) == true)

        @Suppress("UNCHECKED_CAST")
        val registerQuickSettingsTile = tdtuSettingsMenuPatch.options["registerQuickSettingsTile"] as Option<Boolean>
        assertEquals(true, registerQuickSettingsTile.default)
        assertEquals("Register Quick Settings tile", registerQuickSettingsTile.title)
    }

    @Test
    fun `applyRotationAndMultiWindowManifest preserves hex bitmask without corruption and updates attributes`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="tdtu.edu.vn.apptdtsinhvien">
                <application android:resizeableActivity="false">
                    <activity android:name="tdtu.edu.vn.apptdtsinhvien.MainActivity"
                        android:screenOrientation="portrait"
                        android:resizeableActivity="false"
                        android:maxAspectRatio="2.4"
                        android:minAspectRatio="0.5"
                        android:configChanges="0x40003fb4" />
                    <activity android:name=".OtherActivity" android:screenOrientation="portrait" />
                </application>
            </manifest>
        """.trimIndent()

        for (nsAware in listOf(false, true)) {
            val doc = parseXml(xml, namespaceAware = nsAware)
            applyRotationAndMultiWindowManifest(doc)

            val app = doc.getElementsByTagName("application").item(0) as Element
            assertEquals("true", app.getAttribute("android:resizeableActivity"))

            val main = doc.getElementsByTagName("activity").item(0) as Element
            assertEquals("unspecified", main.getAttribute("android:screenOrientation"))
            assertEquals("true", main.getAttribute("android:resizeableActivity"))
            assertEquals("", main.getAttribute("android:maxAspectRatio"))
            assertEquals("", main.getAttribute("android:minAspectRatio"))

            val configChanges = main.getAttribute("android:configChanges")
            assertFalse(configChanges.contains("|"), "Hex mask must not be corrupted with pipe flags: $configChanges")
            val mask = configChanges.removePrefix("0x").removePrefix("0X").toLong(16)
            assertEquals(0x40003fb4L, mask)
            assertEquals(0x0d80L, mask and 0x0d80L, "All 4 rotation/resize bits must be set")

            // Unrelated activity retains its own screenOrientation.
            val other = doc.getElementsByTagName("activity").item(1) as Element
            assertEquals("portrait", other.getAttribute("android:screenOrientation"))
        }
    }

    @Test
    fun `applyRotationAndMultiWindowManifest augments partial hex mask and pipe-separated configChanges cleanly`() {
        // Partial hex bitmask (locale | keyboardHidden = 0x24) -> ORs in orientation|screenLayout|screenSize|smallestScreenSize (0x0d80)
        val partialHexDoc = parseXml(
            """
                <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                    <application>
                        <activity android:name="tdtu.edu.vn.apptdtsinhvien.MainActivity"
                            android:screenOrientation="portrait"
                            android:configChanges="0x24" />
                    </application>
                </manifest>
            """.trimIndent(),
        )
        applyRotationAndMultiWindowManifest(partialHexDoc)
        val partialMain = partialHexDoc.getElementsByTagName("activity").item(0) as Element
        val augmentedHex = partialMain.getAttribute("android:configChanges")
        assertFalse(augmentedHex.contains("|"), "Hex mask must stay hex: $augmentedHex")
        assertEquals(0x0da4L, augmentedHex.removePrefix("0x").toLong(16))

        // Pipe-separated flags with relative .MainActivity name
        val pipeDoc = parseXml(
            """
                <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                    <application>
                        <activity android:name=".MainActivity"
                            android:screenOrientation="portrait"
                            android:configChanges="keyboardHidden|locale" />
                    </application>
                </manifest>
            """.trimIndent(),
        )
        applyRotationAndMultiWindowManifest(pipeDoc)
        val pipeMain = pipeDoc.getElementsByTagName("activity").item(0) as Element
        assertEquals("unspecified", pipeMain.getAttribute("android:screenOrientation"))
        assertEquals("true", pipeMain.getAttribute("android:resizeableActivity"))
        val flags = pipeMain.getAttribute("android:configChanges").split("|")
        assertEquals(
            listOf("keyboardHidden", "locale", "orientation", "screenSize", "smallestScreenSize", "screenLayout"),
            flags,
        )

        // Idempotent on second call
        applyRotationAndMultiWindowManifest(pipeDoc)
        assertEquals(
            "keyboardHidden|locale|orientation|screenSize|smallestScreenSize|screenLayout",
            pipeMain.getAttribute("android:configChanges"),
        )

        // Decimal integer configChanges (36 = 0x24) -> ORs in 0x0d80 = 0xda4
        val decimalDoc = parseXml(
            """
                <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                    <application>
                        <activity android:name=".MainActivity" android:configChanges="36" />
                    </application>
                </manifest>
            """.trimIndent(),
        )
        applyRotationAndMultiWindowManifest(decimalDoc)
        val decimalMain = decimalDoc.getElementsByTagName("activity").item(0) as Element
        assertEquals("0xda4", decimalMain.getAttribute("android:configChanges"))

        // Absent configChanges -> synthesizes all 4 required pipe-separated flags
        val absentDoc = parseXml(
            """
                <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                    <application>
                        <activity android:name=".MainActivity" android:screenOrientation="portrait" />
                    </application>
                </manifest>
            """.trimIndent(),
        )
        applyRotationAndMultiWindowManifest(absentDoc)
        val absentMain = absentDoc.getElementsByTagName("activity").item(0) as Element
        assertEquals(
            "orientation|screenSize|smallestScreenSize|screenLayout",
            absentMain.getAttribute("android:configChanges"),
        )
    }

    @Test
    fun `applyRotationAndMultiWindowManifest throws PatchException when MainActivity is missing`() {
        val doc = parseXml(
            """
                <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                    <application>
                        <activity android:name=".OtherActivity" />
                    </application>
                </manifest>
            """.trimIndent(),
        )
        assertFailsWith<PatchException> {
            applyRotationAndMultiWindowManifest(doc)
        }
    }

    @Test
    fun `addNoOpSetRequestedOrientation adds public no-op method and replaces existing implementation cleanly`() {
        val mainActivity = buildMainActivityClass()
        addNoOpSetRequestedOrientation(mainActivity)

        val added = mainActivity.methods.single { it.name == "setRequestedOrientation" }
        assertEquals(AccessFlags.PUBLIC.value, added.accessFlags)
        assertEquals(listOf("I"), added.parameterTypes.map { it.toString() })
        assertEquals("V", added.returnType)
        val impl = assertNotNull(added.implementation)
        assertEquals(2, impl.registerCount)
        assertEquals(listOf(Opcode.RETURN_VOID), added.instructions.map { it.opcode })

        // Calling again when setRequestedOrientation(I)V already exists replaces it without duplicating.
        val existingMethod = ImmutableMethod(
            TDTU_MAIN_ACTIVITY_TYPE,
            "setRequestedOrientation",
            listOf(ImmutableMethodParameter("I", null, null)),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(4),
        )
        val classWithExisting = buildMainActivityClass(existingMethods = listOf(existingMethod))
        classWithExisting.methods.single().addInstructions(0, "nop\nreturn-void")

        addNoOpSetRequestedOrientation(classWithExisting)
        val replaced = classWithExisting.methods.filter { it.name == "setRequestedOrientation" }
        assertEquals(1, replaced.size)
        assertEquals(2, replaced.single().implementation?.registerCount)
        assertEquals(listOf(Opcode.RETURN_VOID), replaced.single().instructions.map { it.opcode })
    }

    @Test
    fun `applySettingsTileManifest adds TdtuSettingsTile service idempotently for NS-aware and non-NS-aware manifests`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="tdtu.edu.vn.apptdtsinhvien">
                <application android:label="TDTU Student">
                    <service android:name="com.example.OtherService" android:exported="false" />
                </application>
            </manifest>
        """.trimIndent()

        for (nsAware in listOf(false, true)) {
            val doc = parseXml(xml, namespaceAware = nsAware)
            applySettingsTileManifest(doc)
            applySettingsTileManifest(doc)

            val app = doc.getElementsByTagName("application").item(0) as Element
            val services = directChildElements(app, "service")
            val tileServices = services.filter {
                it.androidAttr("name") == "me.toidicakhia.extension.tdtu.TdtuSettingsTile"
            }
            assertEquals(1, tileServices.size, "Expected exactly 1 TdtuSettingsTile service (nsAware=$nsAware)")
            assertEquals(2, services.size, "Existing unrelated services must remain intact (nsAware=$nsAware)")

            val tileService = tileServices.single()
            assertEquals("TDTU Patches", tileService.androidAttr("label"))
            assertEquals("android.permission.BIND_QUICK_SETTINGS_TILE", tileService.androidAttr("permission"))
            assertEquals("true", tileService.androidAttr("exported"))

            val intentFilters = directChildElements(tileService, "intent-filter")
            assertEquals(1, intentFilters.size)
            val actions = directChildElements(intentFilters.single(), "action").map { it.androidAttr("name") }
            assertEquals(listOf("android.service.quicksettings.action.QS_TILE"), actions)
        }

        val missingAppDoc = parseXml("<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\" />")
        assertFailsWith<PatchException> {
            applySettingsTileManifest(missingAppDoc)
        }
    }

    @Test
    fun `applyHomeWidgetsManifest adds unexported widget components idempotently for NS-aware and non-NS-aware manifests`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="tdtu.edu.vn.apptdtsinhvien">
                <application android:label="TDTU Student" />
            </manifest>
        """.trimIndent()
        val pkg = "me.toidicakhia.extension.tdtu.widget"

        fun actions(component: Element) = directChildElements(component, "intent-filter")
            .flatMap { directChildElements(it, "action") }
            .map { it.androidAttr("name") }

        for (nsAware in listOf(false, true)) {
            val doc = parseXml(xml, namespaceAware = nsAware)
            applyHomeWidgetsManifest(doc)
            applyHomeWidgetsManifest(doc)

            val app = doc.getElementsByTagName("application").item(0) as Element
            val receivers = directChildElements(app, "receiver")
            assertEquals(
                listOf("Agenda", "Month", "Today", "Week", "Countdown").map { "$pkg.TdtuWidgetProvider$$it" },
                receivers.map { it.androidAttr("name") },
            )
            for (receiver in receivers) {
                val key = receiver.androidAttr("name").substringAfter('$').lowercase()
                assertEquals("false", receiver.androidAttr("exported"))
                assertEquals("@string/tdtu_w_${key}_label", receiver.androidAttr("label"))
                val expectedActions = listOf("android.appwidget.action.APPWIDGET_UPDATE") +
                    if (key == "agenda") listOf("android.intent.action.TIME_SET") else emptyList()
                assertEquals(expectedActions, actions(receiver))
                val metaData = directChildElements(receiver, "meta-data").single()
                assertEquals("android.appwidget.provider", metaData.androidAttr("name"))
                assertEquals("@xml/tdtu_w_info_$key", metaData.androidAttr("resource"))
            }

            val service = directChildElements(app, "service").single()
            assertEquals("$pkg.TdtuWidgetListService", service.androidAttr("name"))
            assertEquals("android.permission.BIND_REMOTEVIEWS", service.androidAttr("permission"))
            assertEquals("false", service.androidAttr("exported"))

            val activity = directChildElements(app, "activity").single()
            assertEquals("$pkg.TdtuWidgetConfigActivity", activity.androidAttr("name"))
            assertEquals("false", activity.androidAttr("exported"))
            assertEquals("true", activity.androidAttr("excludeFromRecents"))
            assertEquals(
                "@android:style/Theme.DeviceDefault.Wallpaper.NoTitleBar",
                activity.androidAttr("theme"),
            )
            assertEquals(listOf("android.appwidget.action.APPWIDGET_CONFIGURE"), actions(activity))
        }

        val missingAppDoc = parseXml("<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\" />")
        assertFailsWith<PatchException> {
            applyHomeWidgetsManifest(missingAppDoc)
        }
    }

    @Test
    fun `home widget resource list matches the bundled files exactly`() {
        val root = File(assertNotNull(javaClass.getResource("/tdtu/widgets")).toURI())
        val bundled = root.walkTopDown().filter { it.isFile }.map { it.relativeTo(root).invariantSeparatorsPath }
        assertEquals(bundled.sorted().toList(), HOME_WIDGET_RESOURCES.sorted())
    }

    @Test
    fun `hookExtraEntryOnPostResume injects install before every return-void, preserves branches, and rejects invalid methods`() {
        val method = buildMutableMethod(
            definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
            name = "onPostResume",
            parameters = emptyList(),
            returnType = "V",
            registerCount = 4, // p0 = v3
            smaliBody = """
                invoke-super {p0}, Landroidx/fragment/app/FragmentActivity;->onPostResume()V
                if-eqz v0, :done
                nop
                :done
                return-void
            """.trimIndent(),
        )

        hookExtraEntryOnPostResume(method)

        val insns = method.instructions.toList()
        val ifEqz = insns[1] as BuilderOffsetInstruction
        val hook = insns[3] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, hook.opcode)
        assertEquals(3, hook.startRegister, "p0 should resolve to register v3")
        assertEquals(1, hook.registerCount)
        val ref = (insns[3] as ReferenceInstruction).reference as MethodReference
        assertEquals(TDTU_EXTRA_ENTRY_TYPE, ref.definingClass)
        assertEquals("install", ref.name)
        assertEquals(listOf("Landroid/app/Activity;"), ref.parameterTypes.map { it.toString() })
        assertEquals("V", ref.returnType)
        assertEquals(Opcode.RETURN_VOID, insns[4].opcode)
        assertEquals(3, ifEqz.target.location.index, "Branch targeting return-void must land on install(p0)")

        val staticMethod = buildMutableMethod(
            definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
            name = "onPostResume",
            parameters = emptyList(),
            returnType = "V",
            accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            registerCount = 2,
            smaliBody = "return-void",
        )
        assertFailsWith<PatchException> { hookExtraEntryOnPostResume(staticMethod) }
    }

    @Test
    fun `hookExtraEntryOnNewIntent injects handleIntent range call, preserves branches, handles high registers, and guards signatures`() {
        val intentParams = listOf(ImmutableMethodParameter("Landroid/content/Intent;", null, "intent"))

        for (regCount in listOf(6, 20)) {
            val method = buildMutableMethod(
                definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
                name = "onNewIntent",
                parameters = intentParams,
                returnType = "V",
                registerCount = regCount,
                smaliBody = """
                    invoke-super/range {p0 .. p1}, Landroidx/fragment/app/FragmentActivity;->onNewIntent(Landroid/content/Intent;)V
                    if-eqz v0, :done
                    nop
                    :done
                    return-void
                """.trimIndent(),
            )

            hookExtraEntryOnNewIntent(method)

            val insns = method.instructions.toList()
            val ifEqz = insns[1] as BuilderOffsetInstruction
            val hook = insns[3] as RegisterRangeInstruction
            assertEquals(Opcode.INVOKE_STATIC_RANGE, hook.opcode)
            assertEquals(regCount - 2, hook.startRegister, "p0 should resolve to v${regCount - 2}")
            assertEquals(2, hook.registerCount, "Range {p0 .. p1} must pass 2 registers")
            val ref = (insns[3] as ReferenceInstruction).reference as MethodReference
            assertEquals(TDTU_EXTRA_ENTRY_TYPE, ref.definingClass)
            assertEquals("handleIntent", ref.name)
            assertEquals(
                listOf("Landroid/app/Activity;", "Landroid/content/Intent;"),
                ref.parameterTypes.map { it.toString() },
            )
            assertEquals("V", ref.returnType)
            assertEquals(Opcode.RETURN_VOID, insns[4].opcode)
            assertEquals(3, ifEqz.target.location.index, "Branch targeting return-void must land on handleIntent(p0, p1)")
        }

        val staticMethod = buildMutableMethod(
            definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
            name = "onNewIntent",
            parameters = intentParams,
            returnType = "V",
            accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            registerCount = 4,
            smaliBody = "return-void",
        )
        assertFailsWith<PatchException> { hookExtraEntryOnNewIntent(staticMethod) }

        val wrongParamMethod = buildMutableMethod(
            definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
            name = "onNewIntent",
            parameters = listOf(ImmutableMethodParameter("Ljava/lang/String;", null, "notIntent")),
            returnType = "V",
            registerCount = 4,
            smaliBody = "return-void",
        )
        assertFailsWith<PatchException> { hookExtraEntryOnNewIntent(wrongParamMethod) }
    }
}
