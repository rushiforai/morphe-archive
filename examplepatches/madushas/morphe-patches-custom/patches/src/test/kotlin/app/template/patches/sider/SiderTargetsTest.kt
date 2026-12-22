package app.template.patches.sider

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.SupportedAbi
import app.template.patches.shared.AD_ID_PERMISSIONS
import app.template.patches.shared.Constants.SIDER_COMPATIBILITY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

class SiderTargetsTest {
    @Test
    fun `compatibility targets the analyzed build`() {
        assertEquals("ai.sider.ChatGPT.android", SIDER_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APKS, SIDER_COMPATIBILITY.apkFileType)
        assertEquals("4.1.0", SIDER_COMPATIBILITY.targets.single().version)
        assertEquals(29, SIDER_COMPATIBILITY.targets.single().minSdk)
        assertEquals(
            170,
            SIDER_COMPATIBILITY.targets.single().versionCodes.orEmpty()[SupportedAbi.ARM64_V8A],
        )
        assertEquals(1, SIDER_COMPATIBILITY.signatures.orEmpty().size)
    }

    @Test
    fun `sign-in anchors match both credential providers`() {
        val params = listOf(
            "Landroid/content/Context;",
            "Lad7;",
            "Landroid/os/CancellationSignal;",
            "Ljava/util/concurrent/Executor;",
            "Lp05;",
        )
        assertFingerprint(
            siderCredentialFrameworkGet,
            "Ld15;",
            "onGetCredential",
            "V",
            params,
        )
        assertFingerprint(
            siderCredentialPlayServicesGet,
            "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
            "onGetCredential",
            "V",
            params,
        )
        assertFingerprint(
            siderGmsAvailability,
            "Lpe7;",
            "b",
            "I",
            listOf("Landroid/content/Context;", "I"),
        )
    }

    @Test
    fun `telemetry anchors have the verified types`() {
        assertFingerprint(
            siderAppsFlyerStart,
            "Lfa0;",
            "a",
            "V",
            listOf("Lue4;"),
        )
        assertFingerprint(
            siderAppsFlyerInit,
            "Lcom/appsflyer/internal/AFa1tSDK;",
            "init",
            "Lcom/appsflyer/AppsFlyerLib;",
            listOf(
                "Ljava/lang/String;",
                "Lcom/appsflyer/share/AppsFlyerConversionListener;",
                "Landroid/content/Context;",
            ),
        )
        assertFingerprint(
            siderAppsFlyerLogEvent,
            "Lcom/appsflyer/internal/AFa1tSDK;",
            "logEvent",
            "V",
            listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;"),
        )
    }

    @Test
    fun `settings and ad-strip anchors are exact`() {
        assertFingerprint(
            siderMainActivityOnCreate,
            "Lai/sider/MainActivity;",
            "onCreate",
            "V",
            listOf("Landroid/os/Bundle;"),
        )
        assertFingerprint(
            siderSelectTab,
            "Lcza;",
            "t",
            "V",
            listOf("Ljm7;"),
        )
        assertTrue(AD_ID_PERMISSIONS.containsAll(
            setOf(
                "com.google.android.gms.permission.AD_ID",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
            ),
        ))
    }

    @Test
    fun `analytics anchors match the firebase and amplify chokepoints`() {
        // Every Firebase Analytics call (events, user properties, screens) is
        // dispatched through this single Scion frontend task runner.
        assertFingerprint(
            siderFirebaseDispatch,
            "Lzch;",
            "a",
            "V",
            listOf("Ltch;"),
        )
        // Amplify Clickstream initialization and every category entry are gated.
        assertFingerprint(
            siderAmplifyInit,
            "Lvm;",
            "c",
            "V",
            listOf("Landroid/content/Context;"),
        )
        assertFingerprint(
            siderAmplifyRecordEvent,
            "Lcom/amplifyframework/analytics/AnalyticsCategory;",
            "recordEvent",
            "V",
            listOf("Ljava/lang/String;"),
        )
        assertFingerprint(
            siderAmplifyRecordEventBehavior,
            "Lcom/amplifyframework/analytics/AnalyticsCategory;",
            "recordEvent",
            "V",
            listOf("Lcom/amplifyframework/analytics/AnalyticsEventBehavior;"),
        )
        assertFingerprint(
            siderAmplifyIdentifyUser,
            "Lcom/amplifyframework/analytics/AnalyticsCategory;",
            "identifyUser",
            "V",
            listOf("Ljava/lang/String;", "Lcom/amplifyframework/analytics/UserProfile;"),
        )
        assertFingerprint(
            siderAmplifyRegisterGlobalProperties,
            "Lcom/amplifyframework/analytics/AnalyticsCategory;",
            "registerGlobalProperties",
            "V",
            listOf("Lcom/amplifyframework/analytics/AnalyticsProperties;"),
        )
        assertFingerprint(
            siderAmplifyFlushEvents,
            "Lcom/amplifyframework/analytics/AnalyticsCategory;",
            "flushEvents",
            "V",
            emptyList(),
        )
    }

    @Test
    fun `upgrade navigation anchors match the nav bus posts and direct intent factory`() {
        assertFingerprint(
            siderUpgradeNavBus,
            "Lq3a;",
            "G",
            "V",
            listOf("Lcza;", "Lqof;"),
        )
        assertFingerprint(
            siderUpgradeNavBusDirect,
            "Lq3a;",
            "J",
            "V",
            listOf("Lqof;"),
        )
        assertFingerprint(
            siderUpgradeIntentFactory,
            "Lbtg;",
            "J",
            "Landroid/content/Intent;",
            listOf("Landroid/content/Context;", "Lqof;"),
        )
    }

    @Test
    fun `upgrade prompt manifest registers the private no-op activity idempotently`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application />
            </manifest>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))
        applySiderPromotionsManifest(document)
        applySiderPromotionsManifest(document)
        assertEquals(1, document.getElementsByTagName("activity").length)
        val activity = document.getElementsByTagName("activity").item(0) as Element
        assertEquals("app.template.extension.phaseai.sider.SiderNoopActivity",
            activity.getAttribute("android:name"))
        assertEquals("false", activity.getAttribute("android:exported"))
        assertEquals("true", activity.getAttribute("android:excludeFromRecents"))
    }

    @Test
    fun `push init anchor targets the startup entry only`() {
        // Push registration is the app's FCM token handshake: channels, token
        // fetch and server registration all start from this startup init.
        assertFingerprint(
            siderPushInitializer,
            "Lai/sider/push/PushInitializer;",
            "b",
            "Ljava/lang/Object;",
            listOf("Landroid/content/Context;"),
        )
    }

    private fun assertFingerprint(
        fingerprint: Fingerprint,
        owner: String,
        name: String,
        returnType: String,
        parameters: List<String>,
    ) {
        val description = fingerprint.toString()
        assertTrue(description.contains(owner))
        assertTrue(description.contains(name))
        assertTrue(description.contains(returnType))
        parameters.forEach { assertTrue(description.contains(it)) }
    }
}
