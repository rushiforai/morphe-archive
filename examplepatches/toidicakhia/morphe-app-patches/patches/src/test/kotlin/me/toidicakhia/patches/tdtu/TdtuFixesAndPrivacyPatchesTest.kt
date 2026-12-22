package me.toidicakhia.patches.tdtu

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.toidicakhia.patches.shared.Constants.TDTU_COMPATIBILITY
import me.toidicakhia.patches.tdtu.fixes.applyNotificationManifestFixes
import me.toidicakhia.patches.tdtu.fixes.tdtuNotificationFixPatch
import me.toidicakhia.patches.tdtu.fixes.tdtuNotificationManifestPatch
import me.toidicakhia.patches.tdtu.privacy.ACTIVITY_LOG_ENDPOINT
import me.toidicakhia.patches.tdtu.privacy.BLOCKED_ACTIVITY_LOG_ENDPOINT
import me.toidicakhia.patches.tdtu.privacy.VERIFIED_UNUSED_ASSETS
import me.toidicakhia.patches.tdtu.privacy.applyPrivacyManifestHardening
import me.toidicakhia.patches.tdtu.privacy.buildNetworkSecurityConfigXml
import me.toidicakhia.patches.tdtu.privacy.disableDeadLocationPluginRegistration
import me.toidicakhia.patches.tdtu.privacy.patchTelemetryAcrossAbis
import me.toidicakhia.patches.tdtu.privacy.patchTelemetryInLibApp
import me.toidicakhia.patches.tdtu.privacy.tdtuDisableTelemetryPatch
import me.toidicakhia.patches.tdtu.privacy.tdtuPrivacyHardeningPatch
import me.toidicakhia.patches.tdtu.privacy.tdtuPrivacyManifestResourcePatch
import me.toidicakhia.patches.tdtu.privacy.tdtuUnusedAssetsCleanupPatch
import org.junit.jupiter.api.io.TempDir
import org.w3c.dom.Element
import java.io.File
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TdtuFixesAndPrivacyPatchesTest {

    @Test
    fun `fixes, privacy, and telemetry patches declare exact metadata, defaults, compatibility, options, and dependencies`() {
        // 1. TdtuNotificationFixPatch
        assertEquals("Fix notification channels", tdtuNotificationFixPatch.name)
        assertNotNull(tdtuNotificationFixPatch.description)
        assertTrue(tdtuNotificationFixPatch.default)
        assertNull(tdtuNotificationFixPatch.category)
        assertTrue(tdtuNotificationFixPatch.compatibility?.contains(TDTU_COMPATIBILITY) == true)
        assertTrue(tdtuNotificationManifestPatch in tdtuNotificationFixPatch.dependencies)
        assertTrue(tdtuNotificationHookPatch in tdtuNotificationFixPatch.dependencies)
        assertTrue(tdtuRuntimeConfigPatch in tdtuNotificationHookPatch.dependencies)
        assertTrue(tdtuNotificationManifestPatch.compatibility?.contains(TDTU_COMPATIBILITY) == true)

        @Suppress("UNCHECKED_CAST")
        val channelName = tdtuNotificationFixPatch.options["channelName"] as Option<String>
        assertEquals("TDTU Notifications", channelName.default)
        try {
            channelName.value = "Custom Channel"
            assertEquals("Custom Channel", channelName.value)
            assertFailsWith<OptionException.ValueValidationException> { channelName.value = "" }
            assertFailsWith<OptionException.ValueValidationException> { channelName.value = "   " }
        } finally {
            channelName.reset()
        }

        @Suppress("UNCHECKED_CAST")
        val channelDescription = tdtuNotificationFixPatch.options["channelDescription"] as Option<String>
        assertEquals("Notifications from TDTU Student", channelDescription.default)
        try {
            channelDescription.value = "Custom Description"
            assertEquals("Custom Description", channelDescription.value)
            assertFailsWith<OptionException.ValueValidationException> { channelDescription.value = "" }
            assertFailsWith<OptionException.ValueValidationException> { channelDescription.value = "\t  " }
        } finally {
            channelDescription.reset()
        }

        @Suppress("UNCHECKED_CAST")
        val registerReceivers = tdtuNotificationFixPatch.options["registerScheduledReceivers"] as Option<Boolean>
        assertEquals(true, registerReceivers.default)
        assertEquals("Register missing scheduled notification receivers", registerReceivers.title)

        // 2. TdtuPrivacyHardeningPatch
        assertEquals("Remove dead permissions and harden privacy", tdtuPrivacyHardeningPatch.name)
        assertNotNull(tdtuPrivacyHardeningPatch.description)
        assertTrue(tdtuPrivacyHardeningPatch.default)
        assertNull(tdtuPrivacyHardeningPatch.category)
        assertTrue(tdtuPrivacyHardeningPatch.compatibility?.contains(TDTU_COMPATIBILITY) == true)
        assertTrue(tdtuPrivacyManifestResourcePatch in tdtuPrivacyHardeningPatch.dependencies)
        assertTrue(tdtuUnusedAssetsCleanupPatch in tdtuPrivacyHardeningPatch.dependencies)
        assertTrue(tdtuPrivacyManifestResourcePatch.compatibility?.contains(TDTU_COMPATIBILITY) == true)
        assertTrue(tdtuUnusedAssetsCleanupPatch.compatibility?.contains(TDTU_COMPATIBILITY) == true)

        @Suppress("UNCHECKED_CAST")
        val allowUserCerts = tdtuPrivacyHardeningPatch.options["allowUserCerts"] as Option<Boolean>
        assertEquals(false, allowUserCerts.default)
        assertEquals("Trust user-installed CA certificates (WebViews)", allowUserCerts.title)

        @Suppress("UNCHECKED_CAST")
        val removeUnusedAssets = tdtuPrivacyHardeningPatch.options["removeUnusedAssets"] as Option<Boolean>
        assertEquals(true, removeUnusedAssets.default)
        assertEquals("Remove unreferenced leftover assets", removeUnusedAssets.title)

        assertEquals(
            listOf(
                "assets/flutter_assets/assets/images/cau_hoi_khao_sat.xlsx",
                "assets/flutter_assets/assets/images/tdtstaff.png",
                "assets/flutter_assets/assets/images/bangluong.png",
                "assets/flutter_assets/assets/images/mai_vang_tet-removebg-preview.png",
            ),
            VERIFIED_UNUSED_ASSETS,
        )
        assertFalse(
            VERIFIED_UNUSED_ASSETS.any { it.contains("Logo-tron.png", ignoreCase = true) },
            "Logo-tron.png is referenced in libapp.so and must NEVER be deleted",
        )

        // 3. TdtuDisableTelemetryPatch
        assertEquals("Disable activity telemetry", tdtuDisableTelemetryPatch.name)
        assertEquals(
            "Blocks client usage telemetry uploads (ActivityLog/WriteLog) inside libapp.so. Requires a merged APK or arm64-v8a split containing libapp.so.",
            tdtuDisableTelemetryPatch.description,
        )
        assertFalse(tdtuDisableTelemetryPatch.default)
        assertNull(tdtuDisableTelemetryPatch.category)
        assertTrue(tdtuDisableTelemetryPatch.compatibility?.contains(TDTU_COMPATIBILITY) == true)
    }

    @Test
    fun `applyNotificationManifestFixes adds channel meta-data, idempotent receivers, or strips SCHEDULE_EXACT_ALARM`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="tdtu.edu.vn.apptdtsinhvien">
                <uses-permission android:name="android.permission.INTERNET" />
                <uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" />
                <application android:label="TDTU Student">
                    <receiver android:name="com.dexterous.flutterlocalnotifications.ActionBroadcastReceiver" android:exported="false" />
                </application>
            </manifest>
        """.trimIndent()

        for (nsAware in listOf(false, true)) {
            val doc = parseXml(xml, namespaceAware = nsAware)
            applyNotificationManifestFixes(doc, registerReceivers = true)
            // Idempotent when called twice.
            applyNotificationManifestFixes(doc, registerReceivers = true)

            val app = doc.getElementsByTagName("application").item(0) as Element
            val metaData = directChildElements(app, "meta-data")
            val channelMeta = metaData.filter {
                it.androidAttr("name") == "com.google.firebase.messaging.default_notification_channel_id"
            }
            assertEquals(1, channelMeta.size, "Expected single FCM channel meta-data (nsAware=$nsAware)")
            assertEquals("your channel id", channelMeta.single().androidAttr("value"))

            val receivers = directChildElements(app, "receiver")
            val receiverNames = receivers.map { it.androidAttr("name") }
            assertEquals(3, receivers.size, "Must have exactly 3 unique receivers (nsAware=$nsAware)")
            assertTrue("com.dexterous.flutterlocalnotifications.ScheduledNotificationReceiver" in receiverNames)
            assertTrue("com.dexterous.flutterlocalnotifications.ScheduledNotificationBootReceiver" in receiverNames)
            assertTrue("com.dexterous.flutterlocalnotifications.ActionBroadcastReceiver" in receiverNames)
            assertTrue(receivers.all { it.androidAttr("exported") == "false" })

            val bootReceiver = receivers.single {
                it.androidAttr("name") == "com.dexterous.flutterlocalnotifications.ScheduledNotificationBootReceiver"
            }
            val intentFilters = directChildElements(bootReceiver, "intent-filter")
            assertEquals(1, intentFilters.size)
            val actions = directChildElements(intentFilters.single(), "action").map { it.androidAttr("name") }
            assertEquals(
                listOf(
                    "android.intent.action.BOOT_COMPLETED",
                    "android.intent.action.MY_PACKAGE_REPLACED",
                    "android.intent.action.QUICKBOOT_POWERON",
                    "com.htc.intent.action.QUICKBOOT_POWERON",
                ),
                actions,
            )

            val permissions = (0 until doc.getElementsByTagName("uses-permission").length)
                .map { (doc.getElementsByTagName("uses-permission").item(it) as Element).androidAttr("name") }
            assertTrue("android.permission.SCHEDULE_EXACT_ALARM" in permissions)
        }

        // registerReceivers = false removes SCHEDULE_EXACT_ALARM and does not register new receivers
        for (nsAware in listOf(false, true)) {
            val doc = parseXml(xml, namespaceAware = nsAware)
            applyNotificationManifestFixes(doc, registerReceivers = false)

            val app = doc.getElementsByTagName("application").item(0) as Element
            val receivers = directChildElements(app, "receiver")
            assertEquals(1, receivers.size, "Should keep existing receiver only when registerReceivers=false")

            val permissions = (0 until doc.getElementsByTagName("uses-permission").length)
                .map { (doc.getElementsByTagName("uses-permission").item(it) as Element).androidAttr("name") }
            assertFalse("android.permission.SCHEDULE_EXACT_ALARM" in permissions)
            assertTrue("android.permission.INTERNET" in permissions)
        }
    }

    @Test
    fun `hookNotificationChannelSetup injects sanitizeChannelDetails on p1 at index 0 and rejects non-static methods`() {
        val params = listOf(
            ImmutableMethodParameter("Landroid/content/Context;", null, "context"),
            ImmutableMethodParameter(
                "Lcom/dexterous/flutterlocalnotifications/models/NotificationChannelDetails;",
                null,
                "details",
            ),
        )
        val staticMethod = buildMutableMethod(
            definingClass = "Lcom/dexterous/flutterlocalnotifications/FlutterLocalNotificationsPlugin;",
            name = "setupNotificationChannel",
            parameters = params,
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            registerCount = 4, // locals=2 (v0,v1), params=2 (p0=v2, p1=v3)
            smaliBody = "return-void",
        )

        hookNotificationChannelSetup(staticMethod)

        val insns = staticMethod.instructions.toList()
        assertEquals(2, insns.size)
        val hook = insns[0] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, hook.opcode)
        assertEquals(1, hook.registerCount)
        assertEquals(3, hook.startRegister, "p1 should resolve to register v3")
        val ref = (insns[0] as ReferenceInstruction).reference as MethodReference
        assertEquals(TDTU_NOTIFICATION_HOOK_TYPE, ref.definingClass)
        assertEquals("sanitizeChannelDetails", ref.name)
        assertEquals(listOf("Ljava/lang/Object;"), ref.parameterTypes.map { it.toString() })
        assertEquals("V", ref.returnType)
        assertEquals(Opcode.RETURN_VOID, insns[1].opcode)

        val instanceMethod = buildMutableMethod(
            definingClass = "Lcom/dexterous/flutterlocalnotifications/FlutterLocalNotificationsPlugin;",
            name = "setupNotificationChannel",
            parameters = params,
            accessFlags = AccessFlags.PRIVATE.value,
            registerCount = 4,
            smaliBody = "return-void",
        )
        assertFailsWith<PatchException> {
            hookNotificationChannelSetup(instanceMethod)
        }
    }

    @Test
    fun `applyPrivacyManifestHardening strips dead permissions and service, caps storage, and hardens application`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="tdtu.edu.vn.apptdtsinhvien">
                <uses-permission android:name="android.permission.INTERNET" />
                <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
                <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
                <uses-permission android:name="android.permission.READ_PHONE_STATE" />
                <uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
                <application android:allowBackup="true" android:label="TDTU Student">
                    <service android:name="com.lyokone.location.FlutterLocationService" android:exported="false" />
                    <service android:name="com.google.firebase.messaging.FirebaseMessagingService" android:exported="false" />
                </application>
            </manifest>
        """.trimIndent()

        for (nsAware in listOf(false, true)) {
            val doc = parseXml(xml, namespaceAware = nsAware)
            applyPrivacyManifestHardening(doc)

            val permissionElems = (0 until doc.getElementsByTagName("uses-permission").length)
                .map { doc.getElementsByTagName("uses-permission").item(it) as Element }
            val permNames = permissionElems.map { it.androidAttr("name") }

            assertFalse("android.permission.ACCESS_FINE_LOCATION" in permNames)
            assertFalse("android.permission.ACCESS_COARSE_LOCATION" in permNames)
            assertFalse("android.permission.READ_PHONE_STATE" in permNames)
            assertTrue("android.permission.INTERNET" in permNames)

            val readStorage = permissionElems.single { it.androidAttr("name") == "android.permission.READ_EXTERNAL_STORAGE" }
            assertEquals("32", readStorage.androidAttr("maxSdkVersion"), "READ_EXTERNAL_STORAGE must be capped at SDK 32")

            val services = (0 until doc.getElementsByTagName("service").length)
                .map { (doc.getElementsByTagName("service").item(it) as Element).androidAttr("name") }
            assertFalse("com.lyokone.location.FlutterLocationService" in services)
            assertTrue("com.google.firebase.messaging.FirebaseMessagingService" in services)

            val app = doc.getElementsByTagName("application").item(0) as Element
            assertEquals("false", app.androidAttr("allowBackup"))
            assertEquals("false", app.androidAttr("usesCleartextTraffic"))
            assertEquals("@xml/network_security_config", app.androidAttr("networkSecurityConfig"))
        }
    }

    @Test
    fun `buildNetworkSecurityConfigXml produces valid cleartext-disabled XML and toggles user trust anchors`() {
        val strictXml = buildNetworkSecurityConfigXml(allowUserCerts = false)
        val strictDoc = parseXml(strictXml)
        val strictBase = strictDoc.getElementsByTagName("base-config").item(0) as Element
        assertEquals("false", strictBase.getAttribute("cleartextTrafficPermitted"))
        val strictCerts = (0 until strictDoc.getElementsByTagName("certificates").length)
            .map { (strictDoc.getElementsByTagName("certificates").item(it) as Element).getAttribute("src") }
        assertEquals(listOf("system"), strictCerts)

        val userXml = buildNetworkSecurityConfigXml(allowUserCerts = true)
        val userDoc = parseXml(userXml)
        val userBase = userDoc.getElementsByTagName("base-config").item(0) as Element
        assertEquals("false", userBase.getAttribute("cleartextTrafficPermitted"))
        val userCerts = (0 until userDoc.getElementsByTagName("certificates").length)
            .map { (userDoc.getElementsByTagName("certificates").item(it) as Element).getAttribute("src") }
        assertEquals(listOf("system", "user"), userCerts)
    }

    @Test
    fun `disableDeadLocationPluginRegistration replaces only LocationPlugin add call with nop and keeps neighboring plugin`() {
        val method = buildMutableMethod(
            definingClass = "Lio/flutter/plugins/GeneratedPluginRegistrant;",
            name = "registerWith",
            parameters = listOf(
                ImmutableMethodParameter("Lio/flutter/embedding/engine/FlutterEngine;", null, "flutterEngine"),
            ),
            registerCount = 5,
            smaliBody = """
                invoke-virtual {p0}, Lio/flutter/embedding/engine/FlutterEngine;->getPlugins()Lio/flutter/embedding/engine/plugins/PluginRegistry;
                move-result-object v0
                new-instance v1, Lcom/lyokone/location/LocationPlugin;
                invoke-direct {v1}, Lcom/lyokone/location/LocationPlugin;-><init>()V
                invoke-virtual {v0, v1}, Lio/flutter/embedding/engine/FlutterEngineConnectionRegistry;->add(Lio/flutter/embedding/engine/plugins/FlutterPlugin;)V
                goto :next_plugin
                move-exception v0
                const-string v1, "GeneratedPluginRegistrant"
                const-string v2, "Error registering plugin location, com.lyokone.location.LocationPlugin"
                :next_plugin
                invoke-virtual {p0}, Lio/flutter/embedding/engine/FlutterEngine;->getPlugins()Lio/flutter/embedding/engine/plugins/PluginRegistry;
                move-result-object v0
                new-instance v1, Lio/flutter/plugins/sharedpreferences/SharedPreferencesPlugin;
                invoke-direct {v1}, Lio/flutter/plugins/sharedpreferences/SharedPreferencesPlugin;-><init>()V
                invoke-virtual {v0, v1}, Lio/flutter/embedding/engine/FlutterEngineConnectionRegistry;->add(Lio/flutter/embedding/engine/plugins/FlutterPlugin;)V
                return-void
            """.trimIndent(),
        )

        disableDeadLocationPluginRegistration(method)

        val insns = method.instructions.toList()
        assertEquals(Opcode.INVOKE_VIRTUAL, insns[0].opcode, "getPlugins() must stay intact")
        assertEquals(Opcode.INVOKE_DIRECT, insns[3].opcode, "LocationPlugin.<init>() must stay intact")
        assertEquals(Opcode.NOP, insns[4].opcode, "LocationPlugin registry.add() must be replaced with nop")
        assertEquals(Opcode.GOTO, insns[5].opcode, "Control flow goto must stay intact")
        assertEquals(Opcode.INVOKE_VIRTUAL, insns[13].opcode, "Neighboring plugin registry.add() must stay intact")
        assertEquals(Opcode.RETURN_VOID, insns[14].opcode)

        val missingPluginMethod = buildMutableMethod(
            definingClass = "Lio/flutter/plugins/GeneratedPluginRegistrant;",
            name = "registerWith",
            parameters = listOf(
                ImmutableMethodParameter("Lio/flutter/embedding/engine/FlutterEngine;", null, "flutterEngine"),
            ),
            registerCount = 4,
            smaliBody = """
                const-string v0, "Error registering plugin other, com.example.OtherPlugin"
                return-void
            """.trimIndent(),
        )
        assertFailsWith<PatchException> {
            disableDeadLocationPluginRegistration(missingPluginMethod)
        }

        // Interface invocation (invoke-interface) is also recognized and replaced with nop.
        val interfaceMethod = buildMutableMethod(
            definingClass = "Lio/flutter/plugins/GeneratedPluginRegistrant;",
            name = "registerWith",
            parameters = listOf(
                ImmutableMethodParameter("Lio/flutter/embedding/engine/FlutterEngine;", null, "flutterEngine"),
            ),
            accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            registerCount = 5,
            smaliBody = """
                invoke-interface {v0, v1}, Lio/flutter/embedding/engine/plugins/PluginRegistry;->add(Lio/flutter/embedding/engine/plugins/FlutterPlugin;)V
                goto :done
                move-exception v0
                const-string v2, "Error registering plugin location, com.lyokone.location.LocationPlugin"
                :done
                return-void
            """.trimIndent(),
        )
        disableDeadLocationPluginRegistration(interfaceMethod)
        assertEquals(Opcode.NOP, interfaceMethod.instructions.first().opcode)

        // Error string present but no matching pluginRegistry.add() within 12 instructions throws PatchException.
        val missingAddMethod = buildMutableMethod(
            definingClass = "Lio/flutter/plugins/GeneratedPluginRegistrant;",
            name = "registerWith",
            parameters = listOf(
                ImmutableMethodParameter("Lio/flutter/embedding/engine/FlutterEngine;", null, "flutterEngine"),
            ),
            accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            registerCount = 4,
            smaliBody = """
                nop
                const-string v2, "Error registering plugin location, com.lyokone.location.LocationPlugin"
                return-void
            """.trimIndent(),
        )
        assertFailsWith<PatchException> {
            disableDeadLocationPluginRegistration(missingAddMethod)
        }
    }

    @Test
    fun `TdtuDisableTelemetryPatch verifies 55-byte equality, patches binary preserving size, and throws on missing pattern or ABI`(
        @TempDir tempDir: Path,
    ) {
        val patternBytes = ACTIVITY_LOG_ENDPOINT.toByteArray(Charsets.US_ASCII)
        val replacementBytes = BLOCKED_ACTIVITY_LOG_ENDPOINT.toByteArray(Charsets.US_ASCII)
        assertEquals(55, patternBytes.size)
        assertEquals(55, replacementBytes.size)
        assertEquals(patternBytes.size, replacementBytes.size)
        assertTrue(BLOCKED_ACTIVITY_LOG_ENDPOINT.contains(".invalid/"))

        val prefix = byteArrayOf(0x7F, 'E'.code.toByte(), 'L'.code.toByte(), 'F'.code.toByte(), 0x00, 0x01)
        val suffix = byteArrayOf(0x00, 0x02, 0x03, 0x04)
        val originalBytes = prefix + patternBytes + suffix
        val libApp = File(tempDir.toFile(), "libapp.so").apply { writeBytes(originalBytes) }

        patchTelemetryInLibApp(libApp, "lib/arm64-v8a/libapp.so")

        val patchedBytes = libApp.readBytes()
        assertEquals(originalBytes.size, patchedBytes.size, "Binary size must remain identical")
        assertContentEquals(prefix + replacementBytes + suffix, patchedBytes)

        // Missing pattern throws PatchException
        val noMatchFile = File(tempDir.toFile(), "libapp-nomatch.so").apply {
            writeBytes("no telemetry endpoint here".toByteArray(Charsets.US_ASCII))
        }
        assertFailsWith<PatchException> {
            patchTelemetryInLibApp(noMatchFile, "lib/arm64-v8a/libapp.so")
        }

        // Missing ABI split throws clear PatchException naming ABI paths
        val missingAbiError = assertFailsWith<PatchException> {
            patchTelemetryAcrossAbis { path -> File(tempDir.toFile(), "missing/$path") }
        }
        assertTrue(
            TDTU_ABI_LIBAPP_PATHS.any { missingAbiError.message.orEmpty().contains(it) },
            "Error message should mention missing ABI paths: ${missingAbiError.message}",
        )
    }
}
