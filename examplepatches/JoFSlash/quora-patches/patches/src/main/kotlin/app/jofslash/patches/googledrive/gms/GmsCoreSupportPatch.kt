package app.jofslash.patches.googledrive.gms

import app.jofslash.patches.googledrive.gms.GmsCoreLists.ACTIONS
import app.jofslash.patches.googledrive.gms.GmsCoreLists.AUTHORITIES
import app.jofslash.patches.googledrive.gms.GmsCoreLists.PERMISSIONS
import app.jofslash.patches.googledrive.shared.Constants.COMPATIBILITY_GOOGLE_DRIVE
import app.jofslash.patches.googledrive.shared.Constants.PACKAGE_NAME
import app.jofslash.patches.googledrive.shared.Constants.PATCHED_PACKAGE_NAME
import app.jofslash.patches.googledrive.shared.Constants.SIGNATURE
import app.jofslash.patches.googledrive.shared.replaceStrings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element
import java.util.logging.Logger

/** Package prefix of MicroG-RE 8.0 and newer. MicroG-RE 7.x and older used "app.revanced". */
private const val VENDOR = "app.morphe"
private const val GMS_CORE_PACKAGE = "$VENDOR.android.gms"

private const val EXTENSION_CLASS = "Lapp/jofslash/extension/googledrive/GmsCoreCheck;"

private const val DEFAULT_APP_NAME = "Drive Clone"

/** The launcher label in the original manifest. */
private const val ORIGINAL_LABEL = "@string/app_name"

private lateinit var appNameOption: Option<String>

// GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int), obfuscated. It checks that
// Play services is installed and signed by Google; MicroG-RE has its own signature.
internal object GooglePlayServicesAvailableFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf(
        "The Google Play services resources were not found. Check your project configuration to ensure that the resources are included.",
    ),
)

// GooglePlayServicesUtilLight.ensurePlayServicesAvailable(Context, int): throws when the check above fails.
internal object EnsurePlayServicesAvailableFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf("Google Play Services not available"),
)

internal object NavigationActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/docs/drive/app/navigation/NavigationActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

// toString() of IP protection's enforcement policy, as the server sends it: ENFORCE (1), NOT_SET (2),
// UNKNOWN (3) or DO_NOT_ENFORCE (4).
internal object IpProtectionPolicyToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("ENFORCE", "NOT_SET", "UNKNOWN", "DO_NOT_ENFORCE"),
)

/** The app's own content providers that its code names in full. */
private val OWN_AUTHORITIES = listOf("storage", "storage.legacy", "statesyncer").map { "$PACKAGE_NAME.$it" }

/** Maps a string in the code to its MicroG-RE or clone counterpart, or null to keep it. */
private fun replacement(value: String): String? {
    if (value == "com.google") return VENDOR
    if (value == "com.google.android.gms") return GMS_CORE_PACKAGE
    // The app tells Drive from the Docs editors by its package name, and starts its own screens with
    // it. With the original name in the code the renamed app takes itself for an editor and crashes
    // when a file is opened.
    if (value == PACKAGE_NAME || value in OWN_AUTHORITIES) return value.replace(PACKAGE_NAME, PATCHED_PACKAGE_NAME)
    if (value in PERMISSIONS || value in ACTIONS || value in AUTHORITIES) {
        return value.replace("com.google", VENDOR)
    }
    if (value.startsWith("content://")) {
        AUTHORITIES.firstOrNull { value.startsWith("content://$it") }?.let {
            return value.replace("content://$it", "content://" + it.replace("com.google", VENDOR))
        }
    }
    return null
}

private val gmsCoreSupportResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            manifest.setAttribute("package", PATCHED_PACKAGE_NAME)
            val appName = appNameOption.value?.takeIf { it.isNotBlank() } ?: DEFAULT_APP_NAME

            val all = document.getElementsByTagName("*")
            for (i in 0 until all.length) {
                val element = all.item(i) as Element
                // Name the launcher icon, so the two apps can be told apart.
                if (element.getAttribute("android:label") == ORIGINAL_LABEL) {
                    element.setAttribute("android:label", appName)
                }
                // Two installs can't declare the same authority.
                if (element.tagName == "provider") {
                    element.setAttribute(
                        "android:authorities",
                        element.getAttribute("android:authorities").split(';')
                            .joinToString(";") { it.replace(PACKAGE_NAME, PATCHED_PACKAGE_NAME) }
                    )
                }
                val attributes = element.attributes
                for (j in 0 until attributes.length) {
                    val attribute = attributes.item(j)
                    val value = attribute.nodeValue
                    when {
                        // Push messages and permissions come from MicroG-RE instead of Play services.
                        value.contains("com.google.android.c2dm") ->
                            attribute.nodeValue = value.replace("com.google.android.c2dm", "$VENDOR.android.c2dm")
                        value in PERMISSIONS ->
                            attribute.nodeValue = value.replace("com.google", VENDOR)
                        // The app's own permissions: two apps can't declare the same one either.
                        value.startsWith("$PACKAGE_NAME.permission.") ||
                                value == "$PACKAGE_NAME.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" ->
                            attribute.nodeValue = value.replace(PACKAGE_NAME, PATCHED_PACKAGE_NAME)
                    }
                }
            }

            val application = document.getElementsByTagName("application").item(0) as Element
            fun metaData(name: String, value: String) = application.appendChild(
                document.createElement("meta-data").apply {
                    setAttribute("android:name", name)
                    setAttribute("android:value", value)
                }
            )
            // MicroG-RE answers Google with the original package and certificate, which is
            // what Drive's sign-in is registered for.
            metaData("$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_NAME", PACKAGE_NAME)
            metaData("$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_SIGNATURE", SIGNATURE)
            // Every MicroG uses this key; MicroG-RE 8.0 reads it to find apps still patched for 7.x.
            metaData("app.revanced.MICROG_PACKAGE_NAME", GMS_CORE_PACKAGE)

            // Android 11+ only lets the app see MicroG-RE when it is listed in <queries>.
            val queries = document.getElementsByTagName("queries").item(0) as Element?
                ?: document.createElement("queries").also { manifest.insertBefore(it, application) }
            queries.appendChild(
                document.createElement("package").apply { setAttribute("android:name", GMS_CORE_PACKAGE) }
            )
        }

        // Background sync runs for MicroG-RE's accounts.
        document("res/xml/syncadapter.xml").use {
            it.documentElement.setAttribute("android:accountType", VENDOR)
            it.documentElement.setAttribute("android:contentAuthority", PATCHED_PACKAGE_NAME)
        }

        // The launcher icon's long-press menu.
        document("res/xml/shortcuts.xml").use { shortcuts ->
            val intents = shortcuts.getElementsByTagName("intent")
            for (i in 0 until intents.length) {
                val intent = intents.item(i) as Element
                if (intent.getAttribute("android:targetPackage") == PACKAGE_NAME) {
                    intent.setAttribute("android:targetPackage", PATCHED_PACKAGE_NAME)
                }
            }
        }
    }
}

@Suppress("unused")
val gmsCoreSupportPatch = bytecodePatch(
    name = "GmsCore support",
    description = "Installs the patched app next to the official Drive, which can't be replaced because it is a " +
            "system app on most phones, and signs in through MicroG-RE instead of Google Play services. Needs " +
            "MicroG-RE installed, with your Google account added to it. The patched app doesn't work without " +
            "this patch.",
    default = true
) {
    category("App")
    compatibleWith(COMPATIBILITY_GOOGLE_DRIVE)

    appNameOption = stringOption(
        key = "appName",
        default = DEFAULT_APP_NAME,
        values = mapOf("Default" to DEFAULT_APP_NAME, "Drive" to "Drive"),
        title = "App name",
        description = "Name shown under the patched app's launcher icon.",
        required = true,
    ) { !it.isNullOrBlank() }

    extendWith("extensions/googledrive.mpe")
    dependsOn(gmsCoreSupportResourcePatch)

    execute {
        GooglePlayServicesAvailableFingerprint.method.returnEarly(0)
        EnsurePlayServicesAvailableFingerprint.method.returnEarly()

        val changed = replaceStrings(::replacement)
        Logger.getLogger("GmsCoreSupport").info("Changed $changed strings for MicroG-RE and the package name")

        // Google can ask Drive to enforce IP protection, which needs a device Google has certified. Under
        // MicroG-RE the check fails, and Drive shows "This device isn't Play Protect certified" instead of
        // the files. Drive keeps the answer, so it comes back after every restart. Read ENFORCE as
        // DO_NOT_ENFORCE wherever the policy is made, from the server or from Drive's cache.
        val policy = IpProtectionPolicyToStringFingerprint.classDef
        val constructor = policy.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("I")
        } ?: throw PatchException("Couldn't find the IP protection policy's constructor")
        // The constructor has no spare register, so test p1 by subtracting 1 and put it back.
        constructor.addInstructionsWithLabels(
            0,
            """
                add-int/lit8 p1, p1, -0x1
                if-nez p1, :keep
                const/4 p1, 0x4
                goto :done
                :keep
                add-int/lit8 p1, p1, 0x1
                :done
                nop
            """
        )

        // Tell the user when MicroG-RE is missing.
        NavigationActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->check(Landroid/content/Context;)V"
        )
    }
}
