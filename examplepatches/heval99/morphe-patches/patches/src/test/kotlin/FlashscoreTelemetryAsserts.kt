import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

private const val APPSFLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"
private const val APPTENTIVE = "Lapptentive/com/android/feedback/Apptentive;"
private const val CRASHLYTICS_KEY = "firebase_crashlytics_collection_enabled"
private const val CRASHLYTICS_WRAPPER_MARKER = "FirebaseCrashlytics component is not present."
private const val CLARITY = "Lcom/microsoft/clarity/Clarity;"

internal fun FlashscoreRun.assertAppsFlyerSilent() {
    // Disable telemetry: AppsFlyer start / logEvent / logSession / logAdRevenue are no-ops,
    // its push APIs are untouched.
    val appsFlyer = classes.singleOrNull { it.superclass == APPSFLYER_LIB }
        ?: error("no single AppsFlyerLib subclass in emitted dexes\n$diagnostics")
    val appsFlyerSends = appsFlyer.methods.filter {
        it.name in setOf("start", "logEvent", "logSession", "logAdRevenue") && it.implementation != null
    }
    assertTrue(appsFlyerSends.any { it.name == "start" }, "${appsFlyer.type} has no start()\n$diagnostics")
    assertTrue(appsFlyerSends.count { it.name == "logEvent" } >= 2, "${appsFlyer.type} lost a logEvent overload\n$diagnostics")
    for (method in appsFlyerSends) {
        assertReturnsEarlyVoid(method, label = "${appsFlyer.type}.${method.name}(${method.params().joinToString()})", diagnostics)
    }
    for (method in appsFlyer.methods.filter { it.name == "sendPushNotificationData" }) {
        assertTrue(
            method.instructions().firstOrNull()?.opcode != Opcode.RETURN_VOID,
            "${appsFlyer.type}.sendPushNotificationData must stay untouched\n$diagnostics"
        )
    }
}

internal fun FlashscoreRun.assertClaritySilent() {
    // Microsoft Clarity (unobfuscated): both initialize overloads and the session calls answer
    // Boolean.FALSE first; sendCustomEvent and setCustomTag (primitive Z) return false.
    val clarity = klass(CLARITY)
    val clarityObjectMethods = listOf(
        "initialize", "resume", "consent", "startNewSession", "setCustomUserId",
        "setCustomSessionId", "setCurrentScreenName", "setOnSessionStartedCallback",
    )
    for (name in clarityObjectMethods) {
        val methods = clarity.methods.filter { it.name == name && it.returnType == "Ljava/lang/Boolean;" }
        assertTrue(methods.isNotEmpty(), "Clarity.$name is gone\n$diagnostics")
        if (name == "initialize") {
            assertEquals(
                setOf("Landroid/app/Activity;", "Landroid/content/Context;"), methods.map { it.params().first() }.toSet(),
                "Clarity.initialize overloads\n$diagnostics",
            )
        }
        for (method in methods) {
            val insns = method.instructions()
            val field = (insns.getOrNull(0) as? ReferenceInstruction)?.reference as? FieldReference
            assertTrue(
                insns.getOrNull(0)?.opcode == Opcode.SGET_OBJECT && field?.definingClass == "Ljava/lang/Boolean;" &&
                    field.name == "FALSE" && insns.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT &&
                    (insns[1] as OneRegisterInstruction).registerA == (insns[0] as OneRegisterInstruction).registerA,
                "Clarity.$name(${method.params().joinToString()}) does not return Boolean.FALSE first\n$diagnostics",
            )
        }
    }
    for (name in listOf("sendCustomEvent", "setCustomTag")) {
        val methods = clarity.methods.filter { it.name == name && it.returnType == "Z" }
        assertTrue(methods.isNotEmpty(), "Clarity.$name is gone\n$diagnostics")
        methods.forEach { assertForcedBoolean(it, expected = false, label = "Clarity.$name", diagnostics) }
    }
}

internal fun FlashscoreRun.assertCrashlyticsAndApptentiveSilent() {
    // Crashlytics is R8-renamed; locate its classes the same way the patch does.
    val crashlyticsClasses = classes.filter { it.referencesString(CRASHLYTICS_KEY) }
    assertTrue(crashlyticsClasses.isNotEmpty(), "no class references '$CRASHLYTICS_KEY'\n$diagnostics")
    val collectionGetters = crashlyticsClasses.flatMap { cls ->
        cls.methods.filter { it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null }
    }
    assertTrue(collectionGetters.isNotEmpty(), "no Crashlytics ()Z getter found\n$diagnostics")
    collectionGetters.forEach {
        assertForcedBoolean(it, expected = false, label = "Crashlytics ${it.definingClass}.${it.name}()Z", diagnostics)
    }
    val recordException = crashlyticsClasses.flatMap { cls ->
        cls.methods.filter { it.returnType == "V" && it.params() == listOf("Ljava/lang/Throwable;") }
    }
    assertTrue(recordException.isNotEmpty(), "no Crashlytics recordException(Throwable) found\n$diagnostics")
    recordException.forEach {
        assertReturnsEarlyVoid(it, label = "Crashlytics ${it.definingClass}.${it.name}(Throwable)", diagnostics)
    }
    val crashlyticsWrapper = classes.single { it.referencesString(CRASHLYTICS_WRAPPER_MARKER) }
    val enableCollection = crashlyticsWrapper.methods.single {
        it.name != "<init>" && it.returnType == "V" && it.parameterTypes.isEmpty() && CRASHLYTICS_KEY in it.strings()
    }
    assertReturnsEarlyVoid(enableCollection, label = "Crashlytics setCrashlyticsCollectionEnabled(true)", diagnostics)

    // Apptentive never registers or engages events.
    val apptentive = klass(APPTENTIVE).methods.filter {
        (it.name == "register" || it.name == "engage") && it.implementation != null
    }
    assertTrue(apptentive.any { it.name == "register" } && apptentive.any { it.name == "engage" },
        "Apptentive register/engage missing\n$diagnostics")
    apptentive.forEach {
        assertReturnsEarlyVoid(it, label = "Apptentive.${it.name}(${it.params().joinToString()})", diagnostics)
    }
}

internal fun FlashscoreRun.assertTelemetryManifest() {
    // Disable telemetry (manifest): the collection switches are set on <application>.
    val manifestFile = workDir.walkTopDown()
        .filter { it.name == "AndroidManifest.xml" && it.readText().contains("firebase_analytics_collection_deactivated") }
        .firstOrNull() ?: error("no decoded AndroidManifest.xml with the telemetry meta-data under $workDir")
    val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifestFile).documentElement
    val application = manifest.children("application").single()
    val metaData = application.children("meta-data")
        .filter { it.parentNode == application }
        .groupBy({ it.getAttribute("android:name") }, { it.getAttribute("android:value") })
    for ((name, value) in mapOf(
        "firebase_analytics_collection_deactivated" to "true",
        "firebase_performance_collection_deactivated" to "true",
        "google_analytics_adid_collection_enabled" to "false",
        "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
        "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
    )) {
        check(metaData[name] == listOf(value)) { "meta-data $name is ${metaData[name]}, expected [$value]" }
    }
    // FCM auto-init is not touched (the stock manifest does not set it).
    check("firebase_messaging_auto_init_enabled" !in metaData) { "firebase_messaging_auto_init_enabled was added" }

    // Push must keep working: the app's FirebaseMessagingService (the MESSAGING_EVENT service
    // that is not Firebase's own) is byte-for-byte the same opcode stream as in the stock APK.
    val messagingServices = application.children("service").filter { service ->
        service.children("action").any { it.getAttribute("android:name") == "com.google.firebase.MESSAGING_EVENT" }
    }.map { "L" + it.getAttribute("android:name").replace('.', '/') + ";" }
    val appService = messagingServices.singleOrNull { it != "Lcom/google/firebase/messaging/FirebaseMessagingService;" }
        ?: error("no single app MESSAGING_EVENT service in $messagingServices")
    for (type in listOf(appService, "Lcom/google/firebase/messaging/FirebaseMessagingService;")) {
        val before = original[type] ?: error("$type not in the stock APK")
        val after = klass(type)
        for (name in listOf("onMessageReceived", "onNewToken")) {
            assertTrue(
                type != appService || after.methods.any { it.name == name },
                "$type has no $name\n$diagnostics"
            )
        }
        for (method in after.methods) {
            val stock = before.methods.single { it.name == method.name && it.params() == method.params() }
            assertTrue(
                stock.instructions().map { it.opcode } == method.instructions().map { it.opcode },
                "$type.${method.name} changed; push handling must stay untouched\n$diagnostics"
            )
        }
    }
}
