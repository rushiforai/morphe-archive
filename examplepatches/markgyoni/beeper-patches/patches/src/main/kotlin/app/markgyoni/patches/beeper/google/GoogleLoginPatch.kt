/*
 * Based on the "GmsCore support" patch (GmsCoreSupportPatch.kt and GmsCoreScope.kt) from
 * https://github.com/zahid450/zee-morphe-patches (GPLv3), which is based on:
 *
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 *
 * Modified: only the sign-in-only mode is kept, reduced to the one service that Beeper uses, and it uses
 * the package name of Morphe MicroG 8 (app.morphe.android.gms).
 */
package app.markgyoni.patches.beeper.google

import app.markgyoni.patches.beeper.settings.SettingsSection
import app.markgyoni.patches.beeper.settings.registerLink
import app.markgyoni.patches.beeper.settings.settingsRegistryPatch
import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "Lapp/markgyoni/extension/beeper/MicroGPatch;"

/** Morphe MicroG 8.0 and later. Older versions are app.revanced.android.gms. */
private const val MICROG_PACKAGE = "app.morphe.android.gms"
private const val OLD_MICROG_PACKAGE = "app.revanced.android.gms"
private const val GOOGLE_PACKAGE = "com.google.android.gms"

private const val BEEPER_PACKAGE = "com.beeper.android"

/** SHA-1 of the certificate that signs the original app. */
private const val BEEPER_SIGNATURE = "d6ef1da902f51ff60deb84e4bf80ef71cc00c090"

/** Action of the Play services client that signs the user in. */
private const val SIGN_IN_ACTION = "$GOOGLE_PACKAGE.auth.api.identity.service.signin.START"

/** Action of the newer API that MicroG does not fully support. Beeper 4.70.3 does not have it. */
private const val IDENTITY_CREDENTIALS_ACTION = "$GOOGLE_PACKAGE.identitycredentials.service.START"

private const val PLAY_SERVICES_PROVIDER = "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;"
private const val STRING = "Ljava/lang/String;"

/** Starts the Google login: login(context, continuation). */
private object GoogleLoginFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("Received unexpected type of credential: "),
        string("LoginOAUTH"),
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 2 && method.parameterTypes.first().toString() == "Landroid/content/Context;"
    },
)

/** BaseGmsClient builds the binding to a Google service in this method. */
private object GmsClientConnectFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string(
            "the minimum apk version of this BaseGmsClient is too low to support dynamic lookup",
            StringComparisonType.CONTAINS,
        ),
    ),
)

/** MicroG reads the original package name and signature from the manifest of the app that calls it. */
private val googleLoginManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no <application>")
            mapOf(
                "$MICROG_PACKAGE.SPOOFED_PACKAGE_NAME" to BEEPER_PACKAGE,
                "$MICROG_PACKAGE.SPOOFED_PACKAGE_SIGNATURE" to BEEPER_SIGNATURE,
            ).forEach { (name, value) ->
                application.appendChild(
                    document.createElement("meta-data").apply {
                        setAttribute("android:name", name)
                        setAttribute("android:value", value)
                    },
                )
            }

            // Android 11 and later hide other apps that are not in <queries>.
            val queries = document.getElementsByTagName("queries").item(0) as? Element
                ?: (document.createElement("queries") as Element).also { document.documentElement.appendChild(it) }
            listOf(MICROG_PACKAGE, OLD_MICROG_PACKAGE).forEach { packageName ->
                queries.appendChild(
                    document.createElement("package").apply { setAttribute("android:name", packageName) },
                )
            }
        }
    }
}

@Suppress("unused")
val googleLoginPatch = bytecodePatch(
    name = "Google login",
    description = "Make \"Continue with Google\" work with MicroG 8 or newer.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    // A root (mount) installation keeps the original signature, so Google login works without this patch.
    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.ENABLED
    }

    dependsOn(settingsRegistryPatch, googleLoginManifestPatch)

    execute {
        if (classDefByStrings(IDENTITY_CREDENTIALS_ACTION).isNotEmpty()) {
            throw PatchException("This app version uses the Identity Credentials API, which MicroG does not support")
        }

        disableFrameworkProvider()
        bindSignInClientToMicroG()

        GoogleLoginFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->checkMicroG(Landroid/content/Context;)V",
        )

        registerLink(
            section = SettingsSection.GOOGLE,
            title = "MicroG settings",
            summary = "Google login uses MicroG. Manage its Google accounts here.",
            packageName = MICROG_PACKAGE,
            activityName = "org.microg.gms.ui.SettingsActivity",
            notFoundMessage = "MicroG 8 or newer is not installed",
        )
    }
}

private fun Method.isAvailabilityCheck() =
    name == "isAvailableOnDevice" && returnType == "Z" && parameterTypes.isEmpty()

/**
 * On Android 14 and later, androidx.credentials sends the login to the system, which always uses the real
 * Google Play services. They refuse an app with another signature. If the system provider is not available,
 * androidx.credentials uses its own Play services client, which [bindSignInClientToMicroG] changes.
 */
private fun BytecodePatchContext.disableFrameworkProvider() {
    val providerInterface = classDefBy(PLAY_SERVICES_PROVIDER).interfaces.single { type ->
        classDefByOrNull(type)?.methods?.any { it.isAvailabilityCheck() } == true
    }
    val providers = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (providerInterface in classDef.interfaces &&
            classDef.fields.any { it.type == "Landroid/credentials/CredentialManager;" }
        ) {
            providers += classDef
        }
    }
    val provider = providers.singleOrNull()
        ?: throw PatchException("Expected one system credential provider, found ${providers.map { it.type }}")
    mutableClassDefBy(provider).methods.single { it.isAvailabilityCheck() }.returnEarly(false)
}

private fun Method.strings() = implementation?.instructions?.mapNotNull {
    if (it.opcode != Opcode.CONST_STRING && it.opcode != Opcode.CONST_STRING_JUMBO) return@mapNotNull null
    ((it as ReferenceInstruction).reference as StringReference).string
}.orEmpty()

/** Makes only the sign-in client use MicroG. All other Google clients keep using Google Play services. */
private fun BytecodePatchContext.bindSignInClientToMicroG() {
    val connect = GmsClientConnectFingerprint.method
    val baseClient = connect.definingClass

    // connect() calls getPackage(), getAction() and useDynamicLookup(), and then
    // BindingConfig(package, action, dynamicLookup).
    val instructions = connect.implementation!!.instructions.toList()
    val getters = instructions.mapIndexedNotNull { index, instruction ->
        val constructor = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        if (constructor?.name != "<init>" ||
            constructor.parameterTypes.map { it.toString() } != listOf(STRING, STRING, "Z")
        ) {
            return@mapIndexedNotNull null
        }
        instructions.take(index).mapNotNull {
            if (it.opcode != Opcode.INVOKE_VIRTUAL) return@mapNotNull null
            ((it as ReferenceInstruction).reference as MethodReference).takeIf { call ->
                call.definingClass == baseClient && call.parameterTypes.isEmpty()
            }
        }.takeLast(3).takeIf { calls -> calls.map { it.returnType } == listOf(STRING, STRING, "Z") }
    }.singleOrNull() ?: throw PatchException("Could not find the service binding of $baseClient")
    val (packageGetter, actionGetter, dynamicLookupGetter) = getters

    val clients = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.methods.any {
                it.name == actionGetter.name && it.parameterTypes.isEmpty() && SIGN_IN_ACTION in it.strings()
            }
        ) {
            clients += classDef
        }
    }
    val client = clients.singleOrNull()
        ?: throw PatchException("Expected one sign-in client, found ${clients.map { it.type }}")
    var superclass = client.superclass
    while (superclass != null && superclass != baseClient) superclass = classDefByOrNull(superclass)?.superclass
    if (superclass == null) throw PatchException("${client.type} is not a $baseClient")

    val baseMethods = classDefBy(baseClient).methods
    fun baseMethod(getter: MethodReference) = baseMethods.single {
        it.name == getter.name && it.parameterTypes.isEmpty() && it.returnType == getter.returnType
    }
    mutableClassDefBy(client).apply {
        override(baseMethod(packageGetter), "const-string v0, \"$MICROG_PACKAGE\"\nreturn-object v0")
        override(
            baseMethod(actionGetter),
            "const-string v0, \"${SIGN_IN_ACTION.replace(GOOGLE_PACKAGE, MICROG_PACKAGE)}\"\nreturn-object v0",
        )
        // Dynamic lookup asks the real Google Play services which app has the service.
        override(baseMethod(dynamicLookupGetter), "const/4 v0, 0x0\nreturn v0")
    }
}

/** Replaces the getter [baseMethod] in this class, or adds it. */
private fun MutableClass.override(baseMethod: Method, smali: String) {
    if (AccessFlags.FINAL.isSet(baseMethod.accessFlags) || AccessFlags.PRIVATE.isSet(baseMethod.accessFlags)) {
        throw PatchException("${baseMethod.definingClass}->${baseMethod.name} cannot be overridden")
    }
    methods.removeAll {
        it.name == baseMethod.name && it.parameterTypes.isEmpty() && it.returnType == baseMethod.returnType
    }
    methods.add(
        ImmutableMethod(
            type,
            baseMethod.name,
            emptyList(),
            baseMethod.returnType,
            baseMethod.accessFlags and AccessFlags.ABSTRACT.value.inv(),
            null,
            null,
            ImmutableMethodImplementation(2, emptyList(), null, null),
        ).toMutable().apply { addInstructions(0, smali) },
    )
}
