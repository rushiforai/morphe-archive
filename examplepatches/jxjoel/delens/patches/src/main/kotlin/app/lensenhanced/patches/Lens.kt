// SPDX-License-Identifier: GPL-3.0-only
package app.lensenhanced.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.*
import app.morphe.patcher.string
import app.morphe.patcher.xml.XmlElement
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.security.MessageDigest

private const val PACKAGE = "com.google.ar.lens"
private const val VERSION = "1.18.250731009"
private const val CODE = 250731009
private const val SIGNER = "debacca80bc71aa7df5f0ffb769f36207ea0ae36180197b61d2667e9b98b4b8e"
private const val STOCK = "com.google.vr.apps.ornament.app.lens.LensLauncherActivity"
private const val GOOGLE_APP = "com.google.android.googlequicksearchbox"
private const val EXT = "app.lensenhanced"
private const val NAME = "android:name"
private val lens = Compatibility(
    packageName = PACKAGE, name = "Google Lens", apkFileType = ApkFileType.APK_REQUIRED,
    signatures = setOf(SIGNER), appIconColor = 0xffffff,
    targets = listOf(AppTarget(VERSION, mapOf(SupportedAbi.ARM64_V8A to CODE),
        isExperimental = true, minSdk = 23, description = "Launcher only. Android validation pending."))
)

private val target = patch {
    execute {
        val meta = packageMetadata
        check(meta.packageName == PACKAGE && meta.versionName == VERSION && meta.versionCode == CODE.toString()) {
            "Lens Enhanced requires the audited Lens APK."
        }
        val digest = MessageDigest.getInstance("SHA-256")
        val certs = meta.signingCertificates.values.flatten()
        check(certs.isNotEmpty() && certs.all { cert ->
            digest.digest(cert.encoded).joinToString("") { "%02x".format(it) } == SIGNER
        }) { "Unexpected or absent Lens signing certificate." }
    }
}

private object LauncherCreate : Fingerprint(
    definingClass = "Lcom/google/vr/apps/ornament/app/lens/LensLauncherActivity;",
    name = "onCreate", parameters = listOf("Landroid/os/Bundle;"), returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Landroid/app/Activity;", name = "onCreate"),
        string("android.intent.action.SEND"),
        string("android.intent.extra.STREAM"),
        methodCall(definingClass = "Landroid/content/Intent;", name = "getParcelableExtra")
    )
)

private object LauncherResume : Fingerprint(
    classFingerprint = LauncherCreate, name = "onResume", parameters = emptyList(), returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Lcom/google/lens/sdk/LensApi;", name = "onResume"),
        string("android.intent.extra.STREAM"),
        methodCall(definingClass = "Lcom/google/lens/sdk/LensApi;", name = "checkPostCaptureAvailability")
    )
)

private fun manifest(edit: (XmlElement, XmlElement) -> Unit) {
    resourceXml("AndroidManifest.xml").use { xml ->
        edit(xml.root, xml.root.children("application").single())
    }
}

private fun XmlElement.flag(key: String) {
    appendChild("meta-data") {
        setAttribute(NAME, "$EXT.$key")
        setAttribute("android:value", "true")
    }
}

private fun XmlElement.dropPermissions(vararg suffixes: String) {
    children("uses-permission").filter { it.attribute(NAME)?.substringAfterLast('.') in suffixes }
        .forEach { it.remove() }
}

// This one stock intent names the app itself. Keep its target local when the
// original components are retained. The Google app is a separate destination.
private object SelfLaunch : Fingerprint(
    definingClass = "Lcom/google/lens/sdk/LensApi;",
    name = "launchLensActivity", parameters = listOf("Landroid/app/Activity;", "I"),
    filters = listOf(
        string(PACKAGE), string("com.google.vr.apps.ornament.app.MainActivity"),
        methodCall(definingClass = "Landroid/content/Intent;", name = "setClassName")
    )
)

private val appId = Regex("[A-Za-z][A-Za-z0-9_]*(?:[.][A-Za-z][A-Za-z0-9_]*)+")

val changePackageName = patch(
    name = "Change package name",
    description = "Install as DeLens alongside Lens. Use a unique package name. Untick to keep the original package and app name.",
    default = true
) {
    category("General")
    compatibleWith(lens)
    dependsOn(target)
    val id = stringOption(
        key = "packageName", title = "Package name", default = "app.lensenhanced.delens",
        description = "Unique Android application ID for DeLens. Keep it unchanged for updates.",
        required = true
    ) { it != null && it.length <= 127 && it != PACKAGE && it != GOOGLE_APP && appId.matches(it) }

    execute {
        val match = SelfLaunch.matchAll().single()
        val literal = match.instructionMatches.first()
        val register = literal.getInstruction<OneRegisterInstruction>().registerA
        match.method.replaceInstruction(literal.index, "const-string v$register, \"${id.value!!}\"")
    }

    // Run after every provider and privacy patch, independent of selection order.
    finalize {
        val selected = id.value!!
        manifest { root, app ->
            check(root.attribute("package") == PACKAGE) { "Use only one package name patch." }
            root.setAttribute("package", selected)
            app.setAttribute("android:label", "DeLens")
            app.flag("delens")

            val suffix = ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
            val permission = root.children("permission").single()
            check(permission.attribute(NAME) == PACKAGE + suffix)
            permission.setAttribute(NAME, selected + suffix)
            root.children("uses-permission").filter { it.attribute(NAME) == PACKAGE + suffix }
                .forEach { it.setAttribute(NAME, selected + suffix) }

            // The stock authority is a class name, outside the original ID namespace.
            for (provider in app.children("provider")) {
                val authority = when (provider.attribute(NAME)) {
                    "$EXT.StockBridge" -> "$selected.lensenhanced"
                    "com.google.vr.apps.ornament.app.lens.StickersAvailabilityProvider" -> "$selected.stickers"
                    else -> error("Unexpected provider in the pinned Lens manifest")
                }
                provider.setAttribute("android:authorities", authority)
            }
        }
    }
}

val telemetry = patch(
    name = "Reduce launcher telemetry",
    description = "Remove advertising ID and GServices permissions, measurement services and the Primes receiver. Does not change other apps."
) {
    category("Privacy")
    compatibleWith(lens)
    dependsOn(target)
    execute {
        manifest { root, app ->
            root.dropPermissions("AD_ID", "READ_GSERVICES")
            app.children.filter {
                val name = it.attribute(NAME).orEmpty()
                it.tag in setOf("receiver", "service") &&
                    (name.startsWith("com.google.android.gms.measurement.") ||
                     name.endsWith(".transmitter.LifeboatReceiver"))
            }.forEach { it.remove() }
            app.appendChild("meta-data") {
                setAttribute(NAME, "firebase_analytics_collection_deactivated")
                setAttribute("android:value", "true")
            }
        }
    }
}

// Add these to the target resource table so the browser can resolve the caller's animation IDs.
private fun addResultTransitions() {
    val namespace = "http://schemas.android.com/apk/res/android"
    fun add(name: String, body: String) {
        val file = resourceFile("res/anim/le_results_$name.xml", copy = false)
        file.parentFile.mkdirs()
        file.writeText(body.trimIndent())
    }
    add("up", """
        <translate xmlns:android="$namespace" android:duration="285"
            android:interpolator="@android:interpolator/linear_out_slow_in"
            android:fromYDelta="100%p" android:toYDelta="0%p" />
    """)
    add("down", """
        <translate xmlns:android="$namespace" android:duration="230"
            android:interpolator="@android:interpolator/fast_out_linear_in"
            android:fromYDelta="0%p" android:toYDelta="100%p" />
    """)
    add("hold", """
        <alpha xmlns:android="$namespace" android:duration="285"
            android:fromAlpha="1.0" android:toAlpha="1.0" />
    """)
}

val selector = patch(
    name = "Search provider selector",
    description = "Review shared or picked images full screen. Adjust the crop and choose a patched provider. Only the named Search button sends the cleaned selection."
) {
    category("Search")
    compatibleWith(lens)
    dependsOn(target)
    extendWith("extensions/lens.mpe")
    execute {
        LauncherResume.matchAll().single()
        addResultTransitions()
        // Sanitize before either of the original STREAM consumers can run.
        LauncherCreate.matchAll().single().method.addInstruction(
            0, "invoke-static {p0}, Lapp/lensenhanced/StockBridge;->prepare(Landroid/app/Activity;)V"
        )
        manifest { root, app ->
            val stock = app.children("activity").single { it.attribute(NAME) == STOCK }
            val filters = stock.children("intent-filter")
            check(filters.flatMap { it.children("action") }.map { it.attribute(NAME) }.toSet() ==
                setOf("android.intent.action.MAIN", "android.intent.action.SEND"))
            app.appendChild("activity") {
                setAttribute(NAME, "$EXT.SearchActivity")
                setAttribute("android:exported", "true")
                setAttribute("android:excludeFromRecents", "true")
                filters.forEach { appendCopy(it) }
            }
            filters.forEach { it.remove() }
            stock.setAttribute("android:exported", "false")
            app.setAttribute("android:allowBackup", "false")
            root.children("queries").single().appendChild("intent") {
                appendChild("action") { setAttribute(NAME, "android.intent.action.VIEW") }
                appendChild("category") { setAttribute(NAME, "android.intent.category.BROWSABLE") }
                appendChild("data") { setAttribute("android:scheme", "https") }
            }
        }
    }
}

private fun feature(title: String, detail: String, key: String, categoryName: String,
                    configure: (XmlElement, XmlElement) -> Unit = { _, _ -> }) =
    patch(name = title, description = detail, default = true) {
        category(categoryName)
        compatibleWith(lens)
        dependsOn(selector)
        execute { manifest { root, app -> app.flag(key); configure(root, app) } }
    }

val yandex = feature("Yandex Images", "Send the reviewed JPEG directly to Yandex. Open results in a Custom Tab.", "yandex", "Search")
val google = feature(
    "Google Lens",
    "Add Google Lens to the provider box. Only Search shares the cropped JPEG with the installed Google app. Requires a compatible image receiver.",
    "google", "Search"
) { root, app ->
    val queries = root.children("queries").single()
    if (queries.children("package").none { it.attribute(NAME) == GOOGLE_APP })
        queries.appendChild("package") { setAttribute(NAME, GOOGLE_APP) }
    app.appendChild("provider") {
        setAttribute(NAME, "$EXT.StockBridge")
        setAttribute("android:authorities", "$PACKAGE.lensenhanced")
        setAttribute("android:exported", "false")
        setAttribute("android:grantUriPermissions", "true")
    }
}
val bing = feature("Bing Visual Search", "Experimental Bing form upload. Open validated results in a Custom Tab.", "bing", "Search")
val tinEye = feature("TinEye website", "Open the TinEye website manually. No pixels, files or search terms are sent by the patch.", "tineye", "Search")
val qr = feature("Offline QR and barcode scan", "Automatically detect QR codes and barcodes offline in the camera and on gallery images. Results appear as a chip. Links open only after a tap.", "scan", "Local tools")
val black = feature("AMOLED review screen", "Use a black background in the local review interface.", "black", "Appearance")
val glass = feature(
    "Liquid glass (translucent fallback)",
    "Adds Settings → Liquid glass. Starts on when patched. Translucent camera controls and review sheet, without live blur or refraction.",
    "glass", "Appearance"
)
val minimal = feature("Compact review screen", "Hide the introductory help and shorten local controls. Keep destination warnings.", "compact", "Appearance")
val screenshots = feature(
    "Allow screenshots",
    "Allow screenshots and screen recording in Lens Enhanced review, its dialogs and local camera. Other apps and system policies are unchanged.",
    "screenshots", "Privacy"
)
val camera = feature("Local camera", "Open directly in the rear camera. Capture the preview for local cropping. Only the separate Search button sends a photo.", "camera", "Local tools") { root, _ ->
    root.appendChild("uses-permission") { setAttribute(NAME, "android.permission.CAMERA") }
}

val strict = patch(
    name = "Strict privacy mode",
    description = "Remove stock startup, secondary activities and background components. Google photo sharing requires the separate Google Lens patch and a Search tap."
) {
    category("Privacy")
    compatibleWith(lens)
    dependsOn(selector, telemetry)
    execute {
        manifest { root, app ->
            app.flag("strict")
            root.dropPermissions("GET_PACKAGE_SIZE", "ACCESS_NETWORK_STATE", "RECEIVE_BOOT_COMPLETED", "VIBRATE", "WAKE_LOCK")
            app.removeAttribute(NAME)
            app.removeAttribute("android:appComponentFactory")
            app.children.filter { it.tag in setOf("service", "receiver", "activity-alias") ||
                it.tag == "provider" && it.attribute(NAME) != "$EXT.StockBridge" ||
                it.tag == "activity" && it.attribute(NAME) != "$EXT.SearchActivity" }.forEach { it.remove() }
            val share = app.children("meta-data").any { it.attribute(NAME) == "$EXT.google" }
            root.children("queries").single().children("package")
                .filter { !share || it.attribute(NAME) != GOOGLE_APP }.forEach { it.remove() }
        }
    }
}

val localOnly = patch(
    name = "Offline only", default = false,
    description = "Remove INTERNET and all online options, including the browser shortcut. Overrides provider selections. Includes local code scanning."
) {
    category("Advanced")
    compatibleWith(lens)
    dependsOn(strict, qr)
    execute { manifest { root, app -> root.dropPermissions("INTERNET"); app.flag("offline") } }
}
