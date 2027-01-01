package app.template.patches.keep

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.template.patches.shared.Constants.COMPATIBILITY_GOOGLE_KEEP
import org.w3c.dom.Element

private const val GMS_CORE_PACKAGE = "app.revanced.android.gms"
private const val GSF_CORE_PACKAGE = "app.revanced.android.gsf"
private const val C2DM_PREFIX = "app.revanced.android.c2dm"
private const val GSF_PERMISSION_PREFIX = "app.revanced.android.providers.gsf.permission."
private const val ACCOUNT_TYPE = "app.revanced"
private const val KEEP_PACKAGE = "com.google.android.keep"
private const val KEEP_SIGNATURE_SHA1 = "38918a453d07199354f8b19af05ec6562ced5788"
private const val GMS_HELPER_CLASS = "Lapp/template/extension/KeepGmsCoreHelper;"

@Suppress("unused")
val keepGmsCoreSupportPatch = patch(
    name = "GmsCore support (MicroG RE)",
    description = "Allows Google Keep to sign in and sync using MicroG RE (app.revanced.android.gms).",
    default = true
) {
    compatibleWith(COMPATIBILITY_GOOGLE_KEEP)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Redirect GMS, GSF, C2DM, and Google account type ("com.google" -> "app.revanced") in DEX.
        replaceStrings(
            string("com.google") to ACCOUNT_TYPE,
            string("com.google.android.gms") to GMS_CORE_PACKAGE,
            string("com.google.android.gsf") to GSF_CORE_PACKAGE,
            string("com.google.android.gms.auth.accounts") to "$GMS_CORE_PACKAGE.auth.accounts",
            string("The com.google.android.gms.auth.accounts provider is not available.") to
                "The $GMS_CORE_PACKAGE.auth.accounts provider is not available.",
            string("com.google.android.gms.phenotype") to "$GMS_CORE_PACKAGE.phenotype",
            string(" is an unsupported authority. Only com.google.android.gms.phenotype authority is supported.") to
                " is an unsupported authority. Only $GMS_CORE_PACKAGE.phenotype authority is supported.",
            string("com.google.android.gms.fonts") to "$GMS_CORE_PACKAGE.fonts",
            string("content://com.google.android.gsf.gservices", StringComparisonType.STARTS_WITH) to
                "content://$GSF_CORE_PACKAGE.gservices",
            string("com.google.android.gsf.login") to "$GSF_CORE_PACKAGE.login",
            string("com.google.android.gsf.action.GET_GLS") to "$GSF_CORE_PACKAGE.action.GET_GLS",
            string("com.google.android.c2dm.intent.", StringComparisonType.STARTS_WITH) to "$C2DM_PREFIX.intent.",
            string("com.google.android.c2dm.permission.", StringComparisonType.STARTS_WITH) to "$C2DM_PREFIX.permission.",
            string("com.google.android.providers.gsf.permission.", StringComparisonType.STARTS_WITH) to GSF_PERMISSION_PREFIX
        )

        // 2. Trust MicroG RE in GoogleSignatureVerifier.d(PackageInfo, boolean).
        GoogleSignatureVerifierVerifyFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $GMS_HELPER_CLASS->isGmsCorePackage(Landroid/content/pm/PackageInfo;)Z
                move-result v0
                if-eqz v0, :skip
                const/4 v0, 0x1
                return v0
                :skip
                nop
            """
        )

        // 2b. Bypass Play Store signature & versionCode checks in GooglePlayServicesUtilLight (Lkjb->a)
        // when MicroG RE is installed (otherwise Play Store vs MicroG signature mismatch returns SERVICE_INVALID=9).
        GooglePlayServicesAvailableFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $GMS_HELPER_CLASS->isGmsCoreInstalled(Landroid/content/Context;)Z
                move-result v0
                if-eqz v0, :skip_gms_avail
                const/4 v0, 0x0
                return v0
                :skip_gms_avail
                nop
            """
        )

        // 3. Check MicroG RE availability on BrowseActivity.onCreate(Bundle).
        BrowseActivityOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $GMS_HELPER_CLASS->checkGmsCoreAvailability(Landroid/content/Context;)V
            """
        )

        // 3b. MicroG RE throws SecurityException ("missing google package permission for ACCOUNT")
        // on IAuthManagerService.requestGoogleAccountsAccess for re-signed APKs; return true directly.
        RequestGoogleAccountsAccessFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        // 4. Update AndroidManifest.xml permissions, queries, and MicroG RE spoof metadata.
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement

            fun updateAttr(el: Element, attrName: String) {
                if (!el.hasAttribute(attrName)) return
                val updated = el.getAttribute(attrName)
                    .replace("com.google.android.providers.gsf.permission.", GSF_PERMISSION_PREFIX)
                    .replace("com.google.android.c2dm.permission.", "$C2DM_PREFIX.permission.")
                    .replace("com.google.android.c2dm.intent.", "$C2DM_PREFIX.intent.")
                    .let { if (it == "com.google.android.gms") GMS_CORE_PACKAGE else it }
                el.setAttribute(attrName, updated)
            }

            val allElements = manifest.getElementsByTagName("*")
            for (i in 0 until allElements.length) {
                val node = allElements.item(i) as? Element ?: continue
                updateAttr(node, "android:name")
                updateAttr(node, "android:permission")
                updateAttr(node, "android:authorities")
            }

            val appNodes = manifest.getElementsByTagName("application")
            if (appNodes.length > 0) {
                val appEl = appNodes.item(0) as Element
                if (appEl.getAttribute("android:requiredAccountType") == "com.google") {
                    appEl.setAttribute("android:requiredAccountType", ACCOUNT_TYPE)
                }
                val metadata = listOf(
                    "$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_NAME" to KEEP_PACKAGE,
                    "$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_SIGNATURE" to KEEP_SIGNATURE_SHA1,
                    "org.microg.gms.SPOOFED_PACKAGE_NAME" to KEEP_PACKAGE,
                    "org.microg.gms.SPOOFED_PACKAGE_SIGNATURE" to KEEP_SIGNATURE_SHA1
                )
                for ((metaName, metaValue) in metadata) {
                    val metaEl = document.createElement("meta-data")
                    metaEl.setAttribute("android:name", metaName)
                    metaEl.setAttribute("android:value", metaValue)
                    appEl.appendChild(metaEl)
                }
            }
        }

        // 5. Update keepsyncadapter.xml accountType ("com.google" -> "app.revanced").
        document("res/xml/keepsyncadapter.xml").use { syncDoc ->
            val syncAdapter = syncDoc.documentElement
            if (syncAdapter.getAttribute("android:accountType") == "com.google") {
                syncAdapter.setAttribute("android:accountType", ACCOUNT_TYPE)
            }
        }
    }
}
