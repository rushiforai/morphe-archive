package app.leoo0x1.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Element

/**
 * SHA-1 of the certificate Discord signs its app with. Google's push service and Firebase Installations only accept
 * requests that present it, and a patched app is signed with another key.
 */
internal const val DISCORD_SIGNATURE_SHA1 = "b07fc6aeccd21fcbd40543c85112cafe099ba56f"

/** microG RE (and ReVanced GmsCore) answer to this prefix instead of "com.google". */
private const val MICROG_VENDOR = "app.revanced"
internal const val MICROG_PACKAGE = "$MICROG_VENDOR.android.gms"

/** The meta-data microG RE reads to register the push token as the original app. */
internal const val MICROG_SPOOFED_PACKAGE_NAME = "$MICROG_PACKAGE.SPOOFED_PACKAGE_NAME"
private const val MICROG_SPOOFED_PACKAGE_SIGNATURE = "$MICROG_PACKAGE.SPOOFED_PACKAGE_SIGNATURE"

/**
 * Play services names in the apps' code that microG RE registers under [MICROG_VENDOR]: the package, push (c2dm, iid)
 * and the services they bind to. Interface descriptors (…internal.IFooService) and module names stay as they are,
 * because microG answers to those unchanged. Taken from Morphe's GmsCore support patch, kept to what Discord and WhatsApp use.
 */
private val GMS_STRINGS = setOf(
    "com.google.android.gms",
    "com.google.android.c2dm.intent.RECEIVE",
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.intent.UNREGISTER",
    "com.google.android.c2dm.permission.RECEIVE",
    "com.google.android.c2dm.permission.SEND",
    "com.google.android.gcm.intent.SEND",
    "com.google.iid.TOKEN_REQUEST",
    "com.google.android.gms.analytics.service.START",
    "com.google.android.gms.auth.api.credentials.service.START",
    "com.google.android.gms.auth.api.identity.service.signin.START",
    "com.google.android.gms.auth.api.signin.service.START",
    "com.google.android.gms.auth.GOOGLE_SIGN_IN",
    "com.google.android.gms.chimera",
    "com.google.android.gms.common.telemetry.service.START",
    "com.google.android.gms.fido.fido2.regular.START",
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.gms.phenotype.service.START",
    "com.google.android.gms.signin.service.START",
    "content://com.google.android.gms.phenotype/",
)

private fun String.toMicroG() = replace("com.google", MICROG_VENDOR)

/**
 * GoogleApiAvailabilityLight.isGooglePlayServicesAvailable(Context, int): checks that the Play services package is
 * signed by Google, which microG RE isn't. ensurePlayServicesAvailable only throws when this isn't 0.
 * R8 inlines it differently per app (an instance method in Discord, a static one in WhatsApp), so there are no access
 * flags to match. Unordered strings, because R8 also loads "com.google.android.gms" at a different place in each.
 */
private val playServicesAvailability = Fingerprint(
    returnType = "I",
    parameters = listOf("L", "I"),
    strings = listOf("MetadataValueReader", "This should never happen.", "com.google.android.gms"),
)

/**
 * Firebase Installations builds the request to firebaseinstallations.googleapis.com here and sends the package name
 * and the SHA-1 of the app's signature, which the app's API key is restricted to:
 *   const-string vName, "X-Android-Cert"
 *   (code reading getPackageName() or hashing the certificate, sometimes with branches)
 *   invoke-virtual {conn, vName, vValue}, Ljava/net/URLConnection;->addRequestProperty(Ljava/lang/String;Ljava/lang/String;)V
 */
private val firebaseInstallationsHeaders = Fingerprint(
    strings = listOf("X-Android-Package", "X-Android-Cert", "x-goog-api-key"),
)

private const val ADD_REQUEST_PROPERTY = "addRequestProperty(Ljava/lang/String;Ljava/lang/String;)V"

/** The (connection, name, value) registers of a 3-register invoke, or null for any other instruction. */
private fun requestPropertyRegisters(instruction: Instruction): List<Int>? {
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (reference.name != "addRequestProperty" || !reference.toString().endsWith("->$ADD_REQUEST_PROPERTY")) return null
    return when (instruction) {
        is FiveRegisterInstruction -> if (instruction.registerCount == 3)
            listOf(instruction.registerC, instruction.registerD, instruction.registerE) else null
        is RegisterRangeInstruction -> if (instruction.registerCount == 3)
            (instruction.startRegister until instruction.startRegister + 3).toList() else null
        else -> null
    }
}

/**
 * Makes addRequestProperty(name, value) send [value] instead. The call is found from the const-string that loads
 * [name], by the register it lands in. The call's own slot becomes `const-string vValue` and the call moves right after
 * it, so branches that jump straight to the call (WhatsApp computes the certificate behind a few) still pass through
 * the override.
 */
private fun overrideFirebaseHeader(method: MutableMethod, name: String, value: String) {
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("Firebase Installations request has no code")
    val nameIndex = instructions.indexOfFirst {
        (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((it as ReferenceInstruction).reference as StringReference).string == name
    }
    if (nameIndex < 0) throw PatchException("Firebase Installations $name header changed")
    val nameRegister = (instructions[nameIndex] as OneRegisterInstruction).registerA
    val callIndex = (nameIndex + 1 until instructions.size).firstOrNull {
        requestPropertyRegisters(instructions[it])?.get(1) == nameRegister
    } ?: throw PatchException("Firebase Installations $name header call changed")
    val call = instructions[callIndex]
    val (connection, _, valueRegister) = requestPropertyRegisters(call)!!
    if (valueRegister > 255) throw PatchException("Firebase Installations $name header value register out of range")
    val target = ((call as ReferenceInstruction).reference as MethodReference).toString()
    val invoke = if (call is RegisterRangeInstruction) "${call.opcode.name} {v$connection .. v$valueRegister}, $target"
        else "${call.opcode.name} {v$connection, v$nameRegister, v$valueRegister}, $target"
    method.replaceInstruction(callIndex, "const-string v$valueRegister, \"$value\"")
    method.addInstruction(callIndex + 1, invoke)
}

/** Returns 0 (ConnectionResult.SUCCESS) right away, from the first register that isn't a parameter. */
private fun alwaysAvailable(method: MutableMethod) {
    val implementation = method.implementation ?: throw PatchException("Play services check has no code")
    val types = method.parameterTypes.map { it.toString() }
    val parameterRegisters = types.size + types.count { it == "J" || it == "D" } +
        if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    if (method.returnType != "I" || implementation.registerCount - parameterRegisters < 1)
        throw PatchException("Play services check ABI changed")
    requireUnpatched(method, "leoo0x1-")
    method.addInstructions(0, """
        const/4 v0, 0x0
        return v0
    """)
}

/** Points every const-string in [GMS_STRINGS] at microG RE. Returns how many it changed. */
private fun BytecodePatchContext.redirectGmsStrings(): Int {
    var changed = 0
    val classes = GMS_STRINGS.flatMap { getAllClassesWithString(it) }.distinctBy { it.type }
    for (classDef in classes) for (method in mutableClassDefBy(classDef).methods) {
        val instructions = method.implementation?.instructions?.toList() ?: continue
        instructions.forEachIndexed { index, instruction ->
            if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) return@forEachIndexed
            val value = ((instruction as ReferenceInstruction).reference as StringReference).string
            if (value !in GMS_STRINGS) return@forEachIndexed
            val register = (instruction as OneRegisterInstruction).registerA
            val reference = ImmutableStringReference(value.toMicroG())
            method.replaceInstruction(index,
                if (instruction.opcode == Opcode.CONST_STRING) BuilderInstruction21c(Opcode.CONST_STRING, register, reference)
                else BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, register, reference))
            changed++
        }
    }
    return changed
}

/**
 * Points push at microG RE in the manifest and adds what microG RE needs to register the app as the original:
 * [originalPackage] signed with [signatureSha1].
 */
private fun microGManifest(appName: String, originalPackage: String, signatureSha1: String) = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            // The push receiver's permission and action, and the app's own uses-permission.
            val all = manifest.getElementsByTagName("*")
            for (i in 0 until all.length) {
                val element = all.item(i) as Element
                val attributes = element.attributes
                for (a in 0 until attributes.length) {
                    val attribute = attributes.item(a)
                    val value = attribute.nodeValue
                    if (value.contains("com.google.android.c2dm"))
                        attribute.nodeValue = value.replace("com.google.android.c2dm", "$MICROG_VENDOR.android.c2dm")
                }
            }

            // Android 11+ only lets the app see and bind to microG RE if it asks for it.
            val root = manifest.documentElement
            val queries = manifest.getElementsByTagName("queries").item(0) as? Element
                ?: manifest.createElement("queries").also { root.insertBefore(it, root.firstChild) }
            queries.appendChild(manifest.createElement("package").apply { setAttribute("android:name", MICROG_PACKAGE) })

            // Read by microG RE, so Google sees the original package and certificate. Custom branding leaves these be.
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("$appName's manifest has no application")
            for ((name, value) in listOf(
                MICROG_SPOOFED_PACKAGE_NAME to originalPackage,
                MICROG_SPOOFED_PACKAGE_SIGNATURE to signatureSha1,
            )) application.appendChild(manifest.createElement("meta-data").apply {
                setAttribute("android:name", name)
                setAttribute("android:value", value)
            })
        }
    }
}

/**
 * The MicroG support patch for one app. [signatureSha1] is the SHA-1 of the certificate the original app is signed
 * with, lowercase hex, as `PackageInfo.signatures[0]` reports it (the oldest one, for an app that rotated its key).
 */
private fun microGSupportPatch(
    app: Compatibility,
    appName: String,
    originalPackage: String,
    signatureSha1: String,
) = bytecodePatch(
    name = "MicroG support",
    description = "Only for phones without Google Play services: gets notifications through microG RE instead. " +
        "Install microG RE and turn on its Cloud Messaging first. Leave this off if you have Google Play services.",
    default = false,
) {
    compatibleWith(app)
    section(PLUGINS)
    // A root mount keeps the app's own signature and manifest, so it needs none of this.
    // DISABLED means offered but unticked, like Custom branding.
    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.DISABLED
    }
    dependsOn(microGManifest(appName, originalPackage, signatureSha1))

    execute {
        // Before the strings change: this fingerprint looks for "com.google.android.gms".
        alwaysAvailable(playServicesAvailability.method)
        // Uppercase hex, as Firebase sends it. The package too, for a renamed copy.
        val installations = firebaseInstallationsHeaders.method
        overrideFirebaseHeader(installations, "X-Android-Cert", signatureSha1.uppercase())
        overrideFirebaseHeader(installations, "X-Android-Package", originalPackage)
        if (redirectGmsStrings() == 0) throw PatchException("$appName has no Play services references to redirect")
    }
}

@Suppress("unused")
val microGSupport = microGSupportPatch(discord, "Discord", DISCORD_PACKAGE, DISCORD_SIGNATURE_SHA1)

@Suppress("unused")
val whatsAppMicroGSupport = microGSupportPatch(whatsApp, "WhatsApp", WHATSAPP_PACKAGE, WHATSAPP_SIGNATURE_SHA1)
