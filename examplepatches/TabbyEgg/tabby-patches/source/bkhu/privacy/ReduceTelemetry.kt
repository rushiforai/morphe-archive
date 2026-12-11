package app.bkhu.privacy

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.toInstructions
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.util.MethodUtil
import org.w3c.dom.Element

private const val ANDROID = "http://schemas.android.com/apk/res/android"

@Suppress("unused")
val reduceTelemetry = patch(
    name = "Reduce analytics and diagnostics",
    description = "Disables mParticle analytics and batch uploads, Firebase analytics, Sessions, performance collection and automatic crash reports, Meta automatic events, and Google Advertising ID retrieval.",
    default = true
) {
    compatibleWith(Compatibility(
        packageName = "com.expremio.burgerking",
        name = "Burger King Magyarország",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFFA900,
        targets = listOf(AppTarget(version = "6.0.784"))
    ))
    execute {
        disableMParticleAnalytics()
        disableFirebaseSessions()
        disableGoogleAdvertisingId()

        val settings = mapOf(
            "firebase_analytics_collection_deactivated" to "true",
            "firebase_crashlytics_collection_enabled" to "false",
            "firebase_sessions_enabled" to "false",
            "firebase_performance_collection_deactivated" to "true",
            "google_analytics_adid_collection_enabled" to "false",
            "google_analytics_automatic_screen_reporting_enabled" to "false",
            "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
            "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false"
        )
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            val entries = application.childNodes
            val existing = (0 until entries.length)
                .mapNotNull { entries.item(it) as? Element }
                .filter { it.tagName == "meta-data" }
                .associateBy { it.getAttributeNS(ANDROID, "name") }
            existing["CLEVERTAP_USE_GOOGLE_AD_ID"]?.let { application.removeChild(it) }
            for ((name, value) in settings) {
                val entry = existing[name] ?: manifest.createElement("meta-data").also {
                    it.setAttributeNS(ANDROID, "android:name", name)
                    application.appendChild(it)
                }
                entry.removeAttributeNS(ANDROID, "resource")
                entry.setAttributeNS(ANDROID, "android:value", value)
            }
        }
    }
}

private fun disableMParticleAnalytics() {
    val config = "Lcom/mparticle/internal/ConfigManager;"
    val database = "Lcom/mparticle/f0;"
    val uploader = "Lcom/mparticle/internal/k;"
    val uploadSettings = "Lcom/mparticle/u0;"

    // The enabled check covers SDK events and kit analytics even if server settings allow opt-out events.
    replaceBody(config, "U()Z", "const/4 v0, 0x0\nreturn v0", "${config}->D()Z")

    // Suppress writes to the analytics message, breadcrumb and reporting tables. The same
    // database also stores identity and session state, so leave those operations alone.
    replaceBody(database, "a(Ljava/lang/String;Lcom/mparticle/c;Ljava/lang/String;Ljava/lang/Integer;)V",
        "return-void", "Lcom/mparticle/j0;->a(")
    replaceBody(database, "a(Lcom/mparticle/c;Ljava/lang/String;)V",
        "return-void", "Lcom/mparticle/f;->a(")
    replaceBody(database, "a(Ljava/util/List;J)V",
        "return-void", "Lcom/mparticle/n0;->a(")

    // Bypass batch preparation both in the upload loop and on workspace changes.
    replaceBody(database, "e()Z", "const/4 v0, 0x0\nreturn v0", "Lcom/mparticle/j0;->e(")
    replaceBody(uploader, "a(${uploadSettings})V", "return-void", "${database}->a(Lcom/mparticle/internal/ConfigManager;")

    // Remove queued analytics batches using the existing per-row delete. The sibling
    // alias request sender, shared dispatcher, and push registration paths keep working.
    replaceBody(uploader, "b(ILjava/lang/String;${uploadSettings})V", """
        iget-object v0, p0, ${uploader}->d:${database}
        invoke-virtual {v0, p1}, ${database}->a(I)I
        return-void
    """.trimIndent(), "->sendMessageBatch(")
}

private fun disableFirebaseSessions() {
    val sessions = mutableClassDefBy("Lcx/o;").methods.singleOrNull { method ->
        method.name == "<init>" && method.parameterTypes.joinToString("") == "Lku/f;Lfx/j;Li10/h;Lcx/x0;"
    } ?: throw PatchException("Firebase Sessions 3.0.8 constructor not found")
    val callback = sessions.implementation!!.instructions.withIndex().filter { (_, instruction) ->
        (instruction as? ReferenceInstruction)?.reference?.toString() ==
            "Landroid/app/Application;->registerActivityLifecycleCallbacks(Landroid/app/Application\$ActivityLifecycleCallbacks;)V"
    }.singleOrNull() ?: throw PatchException("Firebase Sessions callback registration not found")
    sessions.replaceInstruction(callback.index, "nop")

    // Crash-event integration can also report lifecycle changes directly to the repository.
    replaceBody("Lcx/f1;", "b()V", "return-void", "App backgrounded on ")
    replaceBody("Lcx/f1;", "c()V", "return-void", "App foregrounded on ")
}

private fun disableGoogleAdvertisingId() {
    val client = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient;"
    val info = client.removeSuffix(";") + "\$Info;"
    // Return the limited-tracking result expected by both Java and reflective callers.
    replaceBody(client, "getAdvertisingIdInfo(Landroid/content/Context;)${info}", """
        new-instance v0, ${info}
        const-string v1, "00000000-0000-0000-0000-000000000000"
        const/4 v2, 0x1
        invoke-direct {v0, v1, v2}, ${info}-><init>(Ljava/lang/String;Z)V
        return-object v0
    """.trimIndent(), "AdvertisingIdClient already created.")
}

private fun replaceBody(
    classType: String,
    signature: String,
    smali: String,
    marker: String
) {
    val owner = mutableClassDefBy(classType)
    val method = owner.methods.singleOrNull {
        "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == signature
    } ?: throw PatchException("Missing expected telemetry method ${classType}->${signature}")
    val implementation = method.implementation ?: throw PatchException("Missing implementation for ${signature}")
    val matches = implementation.instructions.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference
        val value = if (reference is StringReference) reference.string else reference?.toString()
        value?.contains(marker) == true
    }
    if (!matches) throw PatchException("Unexpected telemetry method body ${classType}->${signature}")

    val replacement = MutableMethod(ImmutableMethod(
        classType,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        ImmutableMethodImplementation(implementation.registerCount, smali.toInstructions(method), null, null)
    ))
    val methodsByKind = if (MethodUtil.isDirect(method)) owner.directMethods else owner.virtualMethods
    owner.methods.remove(method)
    methodsByKind.remove(method)
    owner.methods.add(replacement)
    methodsByKind.add(replacement)
}
