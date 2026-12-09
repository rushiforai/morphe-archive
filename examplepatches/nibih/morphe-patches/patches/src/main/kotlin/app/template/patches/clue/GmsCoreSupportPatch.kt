package app.template.patches.clue

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.CLUE_COMPATIBILITY
import app.template.patches.shared.cert.extractApkCertificatePatch
import app.template.patches.shared.cert.extractedCertSha1
import app.template.patches.shared.gms.GooglePlayUtilityFingerprint
import app.template.patches.shared.gms.IsGooglePlayServicesAvailableFingerprint
import app.template.patches.shared.gms.ServiceCheckFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.net.URI

private const val DEFAULT_GMS_CORE_VENDOR = "app.morphe.android.gms"
private const val EXTENSION_CLASS = "Lapp/template/extension/GmsCoreSupportPatch;"

private fun gmsVendorGroup(vendor: String): String = when {
    vendor.endsWith(".android.gms") -> vendor.removeSuffix(".android.gms")
    vendor.endsWith(".manager") -> vendor.removeSuffix(".manager")
    else -> vendor
}

private val GmsCoreVendorGetterFingerprint = Fingerprint(
    custom = { method: Method, classDef: ClassDef ->
        classDef.type == EXTENSION_CLASS && method.name == "getGmsCoreVendorGroupId"
    },
)

private val MainActivityOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/helloclue/ui/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val GMS_PERMISSIONS = setOf(
    "com.google.android.c2dm.permission.RECEIVE",
    "com.google.android.c2dm.permission.SEND",
    "com.google.android.gms.auth.api.phone.permission.SEND",
    "com.google.android.gms.permission.ACTIVITY_RECOGNITION",
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.gms.permission.AD_ID_NOTIFICATION",
    "com.google.android.googleapps.permission.GOOGLE_AUTH",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.cp",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.local",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.mail",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.writely",
    "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE",
    "com.google.android.gtalkservice.permission.GTALK_SERVICE",
    "com.google.android.providers.gsf.permission.READ_GSERVICES",
)

private val GMS_ACTIONS = setOf(
    "com.google.android.c2dm.intent.RECEIVE",
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.intent.REGISTRATION",
    "com.google.android.c2dm.intent.UNREGISTER",
    "com.google.android.gcm.intent.SEND",
    "com.google.android.gms.accounts.ACCOUNT_SERVICE",
    "com.google.android.gms.accountsettings.ACCOUNT_PREFERENCES_SETTINGS",
    "com.google.android.gms.accountsettings.action.BROWSE_SETTINGS",
    "com.google.android.gms.accountsettings.action.VIEW_SETTINGS",
    "com.google.android.gms.accountsettings.MY_ACCOUNT",
    "com.google.android.gms.accountsettings.PRIVACY_SETTINGS",
    "com.google.android.gms.accountsettings.SECURITY_SETTINGS",
    "com.google.android.gms.analytics.service.START",
    "com.google.android.gms.auth.account.authapi.START",
    "com.google.android.gms.auth.account.data.service.START",
    "com.google.android.gms.auth.api.credentials.service.START",
    "com.google.android.gms.auth.api.identity.service.authorization.START",
    "com.google.android.gms.auth.api.identity.service.credentialsaving.START",
    "com.google.android.gms.auth.api.identity.service.signin.START",
    "com.google.android.gms.auth.api.phone.service.InternalService.START",
    "com.google.android.gms.auth.api.signin.service.START",
    "com.google.android.gms.auth.be.appcert.AppCertService",
    "com.google.android.gms.auth.blockstore.service.START",
    "com.google.android.gms.auth.config.service.START",
    "com.google.android.gms.auth.cryptauth.cryptauthservice.START",
    "com.google.android.gms.auth.GOOGLE_SIGN_IN",
    "com.google.android.gms.auth.login.LOGIN",
    "com.google.android.gms.auth.service.START",
    "com.google.android.gms.checkin.BIND_TO_SERVICE",
    "com.google.android.gms.clearcut.service.START",
    "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
    "com.google.android.gms.common.service.START",
    "com.google.android.gms.config.START",
    "com.google.android.gms.droidguard.service.START",
    "com.google.android.gms.fido.fido2.privileged.START",
    "com.google.android.gms.fido.fido2.regular.START",
    "com.google.android.gms.fonts.service.START",
    "com.google.android.gms.identity.service.BIND",
    "com.google.android.gms.measurement.START",
    "com.google.android.gms.notifications.service.START",
    "com.google.android.gms.people.service.START",
    "com.google.android.gms.phenotype.service.START",
    "com.google.android.gms.signin.service.START",
    "com.google.android.gsf.action.GET_GLS",
    "com.google.firebase.auth.api.gms.service.START",
    "com.google.iid.TOKEN_REQUEST",
)

private val GMS_AUTHORITIES = setOf(
    "com.google.android.gms.fileprovider",
    "com.google.android.gms.auth.accounts",
    "com.google.android.gms.chimera",
    "com.google.android.gms.fonts",
    "com.google.android.gms.phenotype",
    "com.google.android.gsf.gservices",
    "com.google.settings",
    "subscribedfeeds",
)

/**
 * Routes Clue's Google Play Services calls (Google Sign-In, FCM) through Morphe / ReVanced GmsCore (MicroG).
 * Leaves Health Connect (com.google.android.apps.healthdata) untouched.
 */
@Suppress("unused")
val clueGmsCoreSupportPatch = bytecodePatch(
    name = "GmsCore support",
    description = "Routes Google Play Services (Google Sign-In, push notifications) through Morphe or ReVanced MicroG/GmsCore. Health Connect is left untouched.",
    default = false,
) {
    compatibleWith(CLUE_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    val gmsCoreVendorOption by stringOption(
        key = "gmsCoreVendor",
        default = DEFAULT_GMS_CORE_VENDOR,
        values = mapOf(
            "app.morphe.android.gms (Morphe MicroG)" to "app.morphe.android.gms",
            "app.revanced.android.gms (ReVanced MicroG)" to "app.revanced.android.gms",
            "org.microg.gms (MicroG)" to "org.microg.gms",
        ),
        title = "MicroG / GmsCore package",
        description = "Which MicroG / GmsCore package is installed on your device.",
        required = true,
    )

    val manualCertSha1 by stringOption(
        key = "manualCertSha1",
        default = null,
        title = "Original certificate SHA-1 (optional)",
        description = "Auto-extracted from the input APK. Only set this (40-char hex) if patching an already re-signed APK.",
        required = false,
    ) { it == null || it.matches(Regex("^[0-9A-Fa-f]{40}$")) }

    lateinit var originalPackageName: String

    dependsOn(
        extractApkCertificatePatch,
        resourcePatch {
            execute {
                val vendor = gmsCoreVendorOption ?: DEFAULT_GMS_CORE_VENDOR
                val vendorGroup = gmsVendorGroup(vendor)
                val isCustomVendor = !vendor.contains("microg") && !vendor.startsWith("com.google")
                val sig = manualCertSha1?.uppercase() ?: extractedCertSha1

                document("AndroidManifest.xml").use { doc ->
                    val manifestNode = doc.getElementsByTagName("manifest").item(0) as Element
                    val applicationNode = doc.getElementsByTagName("application").item(0)
                    originalPackageName = manifestNode.getAttribute("package")

                    val existingPerms = doc.getElementsByTagName("uses-permission")
                    val permAdded = (0 until existingPerms.length).any { i ->
                        existingPerms.item(i).attributes
                            ?.getNamedItem("android:name")
                            ?.nodeValue == "org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE"
                    }
                    if (!permAdded) {
                        val perm = doc.createElement("uses-permission")
                        perm.setAttribute("android:name", "org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE")
                        manifestNode.appendChild(perm)
                    }

                    fun Node.upsertMeta(name: String, value: String) {
                        val existing = (0 until childNodes.length)
                            .map { childNodes.item(it) }
                            .firstOrNull { node ->
                                node.nodeName == "meta-data" &&
                                    node.attributes?.getNamedItem("android:name")?.nodeValue == name
                            } as? Element
                        if (existing != null) {
                            existing.setAttribute("android:value", value)
                            return
                        }
                        val meta = (ownerDocument ?: doc).createElement("meta-data") as Element
                        meta.setAttribute("android:name", name)
                        meta.setAttribute("android:value", value)
                        appendChild(meta)
                    }

                    applicationNode.upsertMeta("$vendor.SPOOFED_PACKAGE_NAME", originalPackageName)
                    if (sig != null) {
                        applicationNode.upsertMeta("$vendor.SPOOFED_PACKAGE_SIGNATURE", sig)
                    }
                    applicationNode.upsertMeta("$vendor.MICROG_PACKAGE_NAME", vendor)

                    if (isCustomVendor) {
                        (0 until doc.getElementsByTagName("uses-permission").length)
                            .mapNotNull { doc.getElementsByTagName("uses-permission").item(it) as? Element }
                            .forEach { el ->
                                val name = el.getAttribute("android:name").takeIf { it.isNotBlank() } ?: return@forEach
                                if (name in GMS_PERMISSIONS) {
                                    el.setAttribute("android:name", name.replace("com.google", vendorGroup))
                                }
                            }
                    }
                }

                val manifestFile = get("AndroidManifest.xml")
                var text = manifestFile.readText()
                if ("</queries>" in text && vendor !in text) {
                    text = text.replace("</queries>", "<package android:name=\"$vendor\"/></queries>")
                }
                if (isCustomVendor) {
                    text = text.replace("com.google.android.c2dm", "$vendorGroup.android.c2dm")
                }
                manifestFile.writeText(text)
            }
        },
    )

    execute {
        val vendor = gmsCoreVendorOption ?: DEFAULT_GMS_CORE_VENDOR
        val vendorGroup = gmsVendorGroup(vendor)

        val rewriteStrings = buildMap {
            put("com.google", vendorGroup)
            put("com.google.android.gms", vendor)
            put("subscribedfeeds", "$vendorGroup.android.gsf.subscribedfeeds")
            (GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES).forEach { s ->
                if (s != "subscribedfeeds") put(s, s.replace("com.google", vendorGroup))
            }
        }

        fun transformContentUri(str: String): String? {
            if (!str.startsWith("content://")) return null
            return runCatching { URI.create(str) }.getOrNull()?.let { uri ->
                when (uri.authority) {
                    in GMS_AUTHORITIES -> when {
                        uri.authority == "subscribedfeeds" ->
                            str.replace("subscribedfeeds", "$vendorGroup.android.gsf.subscribedfeeds")
                        uri.authority.startsWith("com.google") -> str.replace("com.google", vendorGroup)
                        else -> str.replace(uri.authority, "$vendorGroup.${uri.authority}")
                    }
                    else -> null
                }
            }
        }

        fun transform(str: String): String? = rewriteStrings[str] ?: transformContentUri(str)

        getAllClassesWithStrings().forEach { classDef ->
            val hasMatch = classDef.methods.any { method ->
                method.implementation?.instructions?.any { instr ->
                    val s = ((instr as? Instruction21c)?.reference as? StringReference)?.string
                    s != null && transform(s) != null
                } == true
            }
            if (!hasMatch) return@forEach

            val mutableClass = mutableClassDefBy(classDef)
            for (mutableMethod in mutableClass.methods) {
                val impl = mutableMethod.implementation ?: continue
                val replacements = mutableListOf<Pair<Int, BuilderInstruction21c>>()
                impl.instructions.forEachIndexed { index, instr ->
                    val instr21c = instr as? Instruction21c ?: return@forEachIndexed
                    val s = (instr21c.reference as? StringReference)?.string
                        ?: return@forEachIndexed
                    val transformed = transform(s) ?: return@forEachIndexed
                    replacements += index to BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        instr21c.registerA,
                        ImmutableStringReference(transformed),
                    )
                }
                replacements.forEach { (idx, replacement) ->
                    mutableMethod.replaceInstruction(idx, replacement)
                }
            }
        }

        ServiceCheckFingerprint.methodOrNull?.addInstruction(0, "return-void")

        GooglePlayUtilityFingerprint.methodOrNull?.let { method ->
            method.addInstruction(0, "return v0")
            method.addInstruction(0, "const/4 v0, 0x0")
        }
        IsGooglePlayServicesAvailableFingerprint.methodOrNull?.let { method ->
            method.addInstruction(0, "return v0")
            method.addInstruction(0, "const/4 v0, 0x0")
        }

        GmsCoreVendorGetterFingerprint.methodOrNull?.apply {
            addInstruction(0, "return-object v0")
            addInstruction(0, "const-string v0, \"$vendorGroup\"")
        }

        MainActivityOnCreateFingerprint.methodOrNull?.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->checkGmsCore(Landroid/content/Context;)V",
        )
    }
}
