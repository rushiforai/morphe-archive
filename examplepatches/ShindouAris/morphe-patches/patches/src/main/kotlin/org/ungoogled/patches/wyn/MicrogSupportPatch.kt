package org.ungoogled.patches.wyn

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AvailabilityResolver
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.ungoogled.patches.maps.microg.MicrogSelection
import org.ungoogled.patches.shared.MicrogRe
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val WYN_PACKAGE = "com.wynauto.wyn"
private const val WYN_STOCK_SHA1 = "9dbed633a345a9ac63d153b690ff53bfb168c355"
private const val BRIDGE = "Lorg/ungoogled/wyn/WynMicrog;"
private const val PACKAGE_SIGNATURE_PERMISSION = "android.permission.FAKE_PACKAGE_SIGNATURE"

private object WynMicrogResources

private val installedApkOnly = AvailabilityResolver { installer, _ ->
    if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.DISABLED
}

// MicroG-RE 7.4.0 exports these actions under its own namespace.
private val serviceActions = mapOf(
    "com.google.android.gms.auth.GOOGLE_SIGN_IN" to "${MicrogRe.PACKAGE}.auth.GOOGLE_SIGN_IN",
    "com.google.android.gms.auth.api.signin.service.START" to "${MicrogRe.PACKAGE}.auth.api.signin.service.START",
    "com.google.android.gms.auth.api.identity.service.signin.START" to "${MicrogRe.PACKAGE}.auth.api.identity.service.signin.START",
    "com.google.android.gms.auth.api.identity.service.credentialsaving.START" to "${MicrogRe.PACKAGE}.auth.api.identity.service.credentialsaving.START",
    "com.google.android.gms.auth.account.authapi.START" to "${MicrogRe.PACKAGE}.auth.account.authapi.START",
    "com.google.android.gms.auth.api.phone.service.SmsRetrieverApiService.START" to "${MicrogRe.PACKAGE}.auth.api.phone.service.SmsRetrieverApiService.START",
    "com.google.android.location.internal.GoogleLocationManagerService.START" to "${MicrogRe.VENDOR}.android.location.internal.GoogleLocationManagerService.START",
)

private fun route(value: String): String? =
    serviceActions[value] ?: MicrogRe.PUSH_ACTION_ROUTES[value] ?: MicrogRe.route(value)

private fun Document.elements(tag: String): List<Element> = getElementsByTagName(tag).let { nodes ->
    (0 until nodes.length).map { nodes.item(it) as Element }
}

private fun Document.addApplicationMetadata(name: String, value: String) {
    val application = elements("application").single()
    val existing = elements("meta-data").firstOrNull {
        it.parentNode == application && it.getAttribute("android:name") == name
    }
    val metadata = existing ?: createElement("meta-data").also(application::appendChild)
    metadata.setAttribute("android:name", name)
    metadata.setAttribute("android:value", value)
}

private val wynMicrogReManifest = resourcePatch {
    execute {
        MicrogSelection.select(this)
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            if (root.getAttribute("package") != WYN_PACKAGE) throw PatchException("Unexpected WYN package")
            val application = manifest.elements("application").single()
            val queries = manifest.elements("queries").firstOrNull { it.parentNode == root }
                ?: manifest.createElement("queries").also { root.insertBefore(it, application) }
            if (manifest.elements("package").none { it.parentNode == queries && it.getAttribute("android:name") == MicrogRe.PACKAGE }) {
                queries.appendChild(manifest.createElement("package").apply {
                    setAttribute("android:name", MicrogRe.PACKAGE)
                })
            }

            for (element in manifest.elements("*")) {
                val attributes = if (element.tagName.startsWith("uses-permission")) listOf("android:name")
                else listOf("android:permission", "android:readPermission", "android:writePermission")
                for (attribute in attributes) {
                    val to = MicrogRe.PERMISSION_ROUTES[element.getAttribute(attribute)] ?: continue
                    element.setAttribute(attribute, to)
                }
            }
            var receivers = 0
            for (action in manifest.elements("action")) {
                val to = MicrogRe.PUSH_ACTION_ROUTES[action.getAttribute("android:name")] ?: continue
                action.setAttribute("android:name", to)
                receivers++
            }
            if (receivers == 0) throw PatchException("WYN's Firebase push receivers were not found")

            manifest.addApplicationMetadata("${MicrogRe.PACKAGE}.SPOOFED_PACKAGE_NAME", WYN_PACKAGE)
            manifest.addApplicationMetadata("${MicrogRe.PACKAGE}.SPOOFED_PACKAGE_SIGNATURE", WYN_STOCK_SHA1)
            manifest.addApplicationMetadata("${MicrogRe.PACKAGE}.MICROG_PACKAGE_NAME", MicrogRe.PACKAGE)
        }
    }
}

private fun BytecodePatchContext.gmsMethod(type: String, name: String, arguments: List<String>, result: String) =
    mutableClassDefBy(type).methods.singleOrNull {
        it.name == name && it.parameterTypes.map(CharSequence::toString) == arguments && it.returnType == result
    } ?: throw PatchException("WYN's Google Play Services client method $type->$name was not found")

@Suppress("unused")
val wynMicrogReSupportPatch = bytecodePatch(
    name = "Add microG-RE support for WYN",
    description = "Uses official MicroG-RE for Google sign-in, location and Firebase push. Requires MicroG-RE 7.4.0 or newer signed by Morphe.",
    default = false,
) {
    compatibleWith(wynCompatibility)
    category("microG-RE")
    availability(installedApkOnly)
    dependsOn(wynMicrogReManifest, wynExtensionPatch)

    execute {
        MicrogSelection.select(this)
        gmsMethod("Llb/i;", "c", listOf("Landroid/content/Context;", "I"), "I").addInstructions(0, """
            invoke-static/range {p0 .. p1}, $BRIDGE->availability(Landroid/content/Context;I)I
            move-result v0
            return v0
        """)
        gmsMethod("Llb/f;", "b", listOf("Landroid/content/Context;", "I", "Ljava/lang/String;"), "Landroid/content/Intent;")
            .addInstructions(0, """
                invoke-static/range {p2 .. p2}, $BRIDGE->resolution(I)Landroid/content/Intent;
                move-result-object v0
                return-object v0
            """)
        gmsMethod("Llb/j;", "c", listOf("Landroid/content/pm/PackageInfo;", "Z"), "Z").apply {
            addInstructionsWithLabels(0, """
                if-eqz p0, :stock
                iget-object v0, p0, Landroid/content/pm/PackageInfo;->packageName:Ljava/lang/String;
                const-string v1, "${MicrogRe.PACKAGE}"
                invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :stock
                invoke-static/range {p0 .. p0}, $BRIDGE->isTrustedProvider(Landroid/content/pm/PackageInfo;)Z
                move-result v0
                return v0
            """, ExternalLabel("stock", getInstruction(0)))
        }
    }

    finalize {
        val holders = mutableListOf<String>()
        classDefForEach { classDef ->
            val type = classDef.type
            if (type == "Llb/j;" || type.startsWith("Lcom/google/android/play/") || type.startsWith("Lcom/qonversion/")) {
                return@classDefForEach
            }
            if (classDef.methods.any { method ->
                    method.implementation?.instructions?.any { instruction ->
                        val value = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                        value != null && route(value) != null
                    } == true
                }) holders += type
        }
        val rewritten = mutableSetOf<String>()
        for (type in holders) {
            for (method in mutableClassDefBy(type).methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                instructions.forEachIndexed { index, instruction ->
                    val opcode = when (instruction.opcode) {
                        Opcode.CONST_STRING -> "const-string"
                        Opcode.CONST_STRING_JUMBO -> "const-string/jumbo"
                        else -> return@forEachIndexed
                    }
                    val value = ((instruction as ReferenceInstruction).reference as StringReference).string
                    val replacement = route(value) ?: return@forEachIndexed
                    val register = (instruction as OneRegisterInstruction).registerA
                    method.replaceInstruction(index, "$opcode v$register, \"$replacement\"")
                    rewritten += value
                }
            }
        }
        val required = serviceActions.keys + setOf(
            "com.google.android.gms", "com.google.android.c2dm.intent.REGISTER",
            "com.google.android.c2dm.intent.REGISTRATION", "com.google.android.c2dm.intent.RECEIVE",
            "com.google.iid.TOKEN_REQUEST",
        )
        val missing = required - rewritten
        if (missing.isNotEmpty()) throw PatchException("WYN's Google service routes were not found: $missing")
    }
}

@Suppress("unused")
val wynOriginalMicrogSupportPatch = resourcePatch(
    name = "Add original microG support for WYN",
    description = "Uses system microG on ROMs that permit signature spoofing for WYN. Keeps the com.wynauto.wyn package name.",
    default = false,
) {
    compatibleWith(wynCompatibility)
    category("microG")
    availability(installedApkOnly)

    execute {
        MicrogSelection.select(this, MicrogSelection.Flavor.ORIGINAL)
        val cert = WynMicrogResources::class.java.getResourceAsStream("/wyn/microg_cert.txt")
            ?.bufferedReader()?.use { it.readText().trim() }
            ?: throw PatchException("WYN's stock certificate was not found")
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            if (root.getAttribute("package") != WYN_PACKAGE) throw PatchException("Unexpected WYN package")
            if (manifest.elements("uses-permission").none { it.getAttribute("android:name") == PACKAGE_SIGNATURE_PERMISSION }) {
                root.insertBefore(manifest.createElement("uses-permission").apply {
                    setAttribute("android:name", PACKAGE_SIGNATURE_PERMISSION)
                }, manifest.elements("application").single())
            }
            manifest.addApplicationMetadata("fake-signature", cert)
        }
    }
}
