/*
 * Forked from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/shared/misc/gms/GmsCoreSupportPatch.kt
 */
package app.morphe.patches.shared.misc.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchBuilder
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.ResourcePatchBuilder
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.asSequence
import app.morphe.util.getNode
import app.morphe.patches.shared.misc.gms.Constants.ACTIONS
import app.morphe.patches.shared.misc.gms.Constants.AUTHORITIES
import app.morphe.patches.shared.misc.gms.Constants.PERMISSIONS
import app.morphe.patches.shared.misc.settings.preference.BasePreferenceScreen
import app.morphe.patches.shared.misc.settings.preference.IntentPreference
import app.morphe.patcher.util.registersUsed
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction31c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.iface.Method
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import org.w3c.dom.Element
import org.w3c.dom.Node

internal const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/shared/patches/GmsCoreSupportPatch;"

/**
 * The prefix of every name Morphe MicroG 8.0 and later declares. Version 7 and older used
 * "app.revanced"; an app patched for one does not work with the other.
 */
internal const val GMS_CORE_VENDOR_GROUP_ID = "app.morphe"

object PackageNameConfig {
    /**
     * If true, forces the official package name (com.google.android.apps.photos).
     * Defaults to false, so the mod package (app.morphe.android.apps.photos) is active by default.
     */
    var useOfficialPackageName: Boolean = false
    var customPackageName: String = ""
    var originalVersionCode: Int = 0

    val isPackageNameChangeEnabled: Boolean
        get() = !useOfficialPackageName

    val effectivePackageName: String
        get() = if (useOfficialPackageName) "" else customPackageName

    fun resolvePackageName(fromPackageName: String, fallbackPackageName: String): String {
        return if (useOfficialPackageName) {
            fromPackageName
        } else if (customPackageName.isNotEmpty()) {
            customPackageName
        } else {
            fallbackPackageName
        }
    }
}

/**
 * A patch that allows patched Google apps to run without root and under a different package name
 * by using GmsCore instead of Google Play Services.
 *
 * @param fromPackageName The package name of the original app.
 * @param toPackageName The package name to fall back to if no custom package name is specified in patch options.
 * @param primeMethodFingerprint The fingerprint of the "prime" method that needs to be patched.
 * @param earlyReturnFingerprints The fingerprints of methods that need to be returned early.
 * @param mainActivityOnCreateFingerprint The fingerprint of the main activity onCreate method.
 * @param extensionPatch The patch responsible for the extension.
 * @param executeBlock The additional execution block of the patch.
 * @param block The additional block to build the patch.
 */
fun gmsCoreSupportPatch(
    fromPackageName: String,
    toPackageName: String,
    spoofedPackageSignature: String = "24bb24c05e47e0aefa68a58a766179d9b613a600",
    primeMethodFingerprint: Fingerprint? = null,
    earlyReturnFingerprints: Set<Fingerprint> = setOf(),
    mainActivityOnCreateFingerprint: Fingerprint,
    extensionPatch: Patch<*>,
    gmsCoreSupportResourcePatchFactory: () -> Patch<*>,
    executeBlock: BytecodePatchContext.() -> Unit = {},
    finalizeBlock: BytecodePatchContext.() -> Unit = {},
    block: BytecodePatchBuilder.() -> Unit = {},
) = bytecodePatch(
    name = "GmsCore support",
    description = "Enables GmsCore / MicroG support and renames package for non-root installs. " +
        "Leave enabled for standard non-root installs; disable only for rooted system installs using genuine Google Play Services.",
    default = true,
) {
    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.REQUIRED
        }
    }

    dependsOn(
        gmsCoreSupportResourcePatchFactory(),
        extensionPatch,
    )

    fun BytecodePatchContext.transformStringReferences(transform: (str: String) -> String?) = classDefForEach {
        val mutableClass by lazy {
            mutableClassDefBy(it)
        }

        it.methods.forEach classLoop@{ method ->
            val implementation = method.implementation ?: return@classLoop

            val mutableMethod by lazy {
                mutableClass.findMutableMethodOf(method)
            }

            implementation.instructions.forEachIndexed { index, instruction ->
                val string = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                    ?: return@forEachIndexed

                // Apply transformation.
                val transformedString = transform(string) ?: return@forEachIndexed

                when (instruction) {
                    is Instruction21c -> mutableMethod.replaceInstruction(
                        index,
                        BuilderInstruction21c(
                            Opcode.CONST_STRING,
                            instruction.registerA,
                            ImmutableStringReference(transformedString),
                        ),
                    )
                    is Instruction31c -> mutableMethod.replaceInstruction(
                        index,
                        BuilderInstruction31c(
                            Opcode.CONST_STRING_JUMBO,
                            instruction.registerA,
                            ImmutableStringReference(transformedString),
                        ),
                    )
                }
            }
        }
    }

    fun commonTransform(referencedString: String): String? {
        // Fast exit: if string doesn't even contain relevant substrings, skip set lookups.
        if (!referencedString.startsWith("com.google") &&
            referencedString != "subscribedfeeds"
        ) {
            return null
        }

        return when (referencedString) {
            "com.google",
            "com.google.android.gms",
            in PERMISSIONS,
            in ACTIONS,
            in AUTHORITIES,
            -> referencedString.replace("com.google", GMS_CORE_VENDOR_GROUP_ID)

            // No vendor prefix for whatever reason...
            "subscribedfeeds" -> "$GMS_CORE_VENDOR_GROUP_ID.subscribedfeeds"
            else -> null
        }
    }

    fun contentUrisTransform(str: String): String? {
        // only when content:// uri
        if (str.startsWith("content://")) {
            // check if matches any authority
            for (authority in AUTHORITIES) {
                val uriPrefix = "content://$authority"
                if (str.startsWith(uriPrefix)) {
                    return str.replace(
                        uriPrefix,
                        "content://${authority.replace("com.google", GMS_CORE_VENDOR_GROUP_ID)}",
                    )
                }
            }

            // gms also has a 'subscribedfeeds' authority, check for that one too
            val subFeedsUriPrefix = "content://subscribedfeeds"
            if (str.startsWith(subFeedsUriPrefix)) {
                return str.replace(subFeedsUriPrefix, "content://$GMS_CORE_VENDOR_GROUP_ID.subscribedfeeds")
            }
        }

        return null
    }

    fun packageNameTransform(fromPackageName: String, toPackageName: String): (String) -> String? = { string ->
        when (string) {
            "$fromPackageName.SuggestionProvider",
            "$fromPackageName.fileprovider",
            -> string.replace(fromPackageName, toPackageName)

            else -> null
        }
    }

    fun BytecodePatchContext.transformPrimeMethod(packageName: String) {
        primeMethodFingerprint!!.method.apply {
            var register = 2

            val index = instructions.indexOfFirst {
                if (it.getReference<StringReference>()?.string != fromPackageName) return@indexOfFirst false

                register = (it as OneRegisterInstruction).registerA
                return@indexOfFirst true
            }

            if (index >= 0) {
                replaceInstruction(index, "const-string v$register, \"$packageName\"")
            }
        }
    }

    execute {
        val transformations: List<(String) -> String?> = listOf(
            ::commonTransform,
            ::contentUrisTransform,
        )
        transformStringReferences transform@{ string ->
            transformations.forEach { transform ->
                transform(string)?.let { transformedString -> return@transform transformedString }
            }

            return@transform null
        }

        // Return these methods early to prevent the app from crashing.
        earlyReturnFingerprints.forEach {
            it.method.apply {
                if (returnType == "Z") {
                    returnEarly(false)
                } else {
                    returnEarly()
                }
            }
        }
        ServiceCheckFingerprint.method.returnEarly()

        // Google Play Utility is not present in all apps, so we need to check if it's present.
        if (GooglePlayUtilityFingerprint.methodOrNull != null) {
            GooglePlayUtilityFingerprint.method.returnEarly(0)
        }

        // Set original and patched package names for extension to use.
        OriginalPackageNameExtensionFingerprint.method.returnEarly(fromPackageName)

        // Verify GmsCore is installed and whitelisted for power optimizations and background usage.
        mainActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS_DESCRIPTOR->" +
                    "checkGmsCore(Landroid/app/Activity;)V"
        )

        // Change the vendor of GmsCore in the extension.
        GmsCoreSupportFingerprint.method.returnEarly(
            GMS_CORE_VENDOR_GROUP_ID
        )

        val patchedProtoSetters = mutableSetOf<String>()

        fun spoofProtoApplicationIdSetter(setterRef: MethodReference) {
            val key = "${setterRef.definingClass}->${setterRef.name}(${setterRef.parameterTypes.joinToString("")})${setterRef.returnType}"
            if (!patchedProtoSetters.add(key)) return

            val defClass = classDefByOrNull(setterRef.definingClass) ?: return
            val targetMethod = defClass.methods.firstOrNull {
                it.name == setterRef.name &&
                    it.returnType == setterRef.returnType &&
                    it.parameterTypes == setterRef.parameterTypes
            } ?: return
            val impl = targetMethod.implementation ?: return
            val insns = impl.instructions.toList()
            // Guard: only patch concise protobuf DSL setters that assign a String field.
            if (insns.size !in 5..15) return
            val writesStringField = insns.any { ins ->
                ins.opcode == Opcode.IPUT_OBJECT &&
                    ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.type == "Ljava/lang/String;"
            }
            if (!writesStringField) return

            val isStatic = (targetMethod.accessFlags and AccessFlags.STATIC.value) != 0
            val paramSlots = (if (isStatic) 0 else 1) + targetMethod.parameterTypes.sumOf { p ->
                if (p == "J" || p == "D") 2 else 1
            }
            // Static DSL setter: (Ljava/lang/String; Lbuilder;)V -> p0 = registerCount - paramSlots.
            // Instance DSL setter: (this, Ljava/lang/String;)V -> p1 = registerCount - paramSlots + 1.
            val stringParamReg = if (isStatic) impl.registerCount - paramSlots else impl.registerCount - paramSlots + 1
            if (stringParamReg !in 0..255) return

            mutableClassDefBy(defClass).findMutableMethodOf(targetMethod).addInstruction(
                0,
                BuilderInstruction21c(
                    Opcode.CONST_STRING,
                    stringParamReg,
                    ImmutableStringReference(fromPackageName),
                ),
            )
        }

        // GNP & Chime expect the original Google package inside AndroidFcmTarget, TargetMetadata,
        // and DeliveryTarget protos even when the app is renamed.
        GnpRegistrationTargetFingerprint.methodOrNull?.let { method ->
            val mutableMethod = mutableClassDefBy(method.definingClass).findMutableMethodOf(method)
            val pkgMatch = GnpRegistrationTargetFingerprint.instructionMatches[1]
            val pkgRegister = (pkgMatch.instruction as OneRegisterInstruction).registerA
            mutableMethod.replaceInstruction(
                pkgMatch.index,
                BuilderInstruction21c(
                    Opcode.CONST_STRING,
                    pkgRegister,
                    ImmutableStringReference(fromPackageName),
                ),
            )
            // Patch the AndroidFcmTarget.application_id DSL setter directly so every caller
            // (both GNP multiloginupdate and Chime storeTarget/fetchThreads) gets the original package.
            val setterRef = (GnpRegistrationTargetFingerprint.instructionMatches[2].instruction as? ReferenceInstruction)
                ?.reference as? MethodReference
            if (setterRef != null) {
                spoofProtoApplicationIdSetter(setterRef)
            }
        }

        ChimeTargetBuilderFingerprint.methodOrNull?.let { builderMethod ->
            val fcmSetterRef = (ChimeTargetBuilderFingerprint.instructionMatches[4].instruction as? ReferenceInstruction)
                ?.reference as? MethodReference
            if (fcmSetterRef != null) {
                spoofProtoApplicationIdSetter(fcmSetterRef)
            }

            // Inspect only this Chime target-builder class to discover TargetMetadata and
            // DeliveryTarget application_id DSL setters (covers storeTarget, fetchThreads, and logs).
            val builderClass = classDefByOrNull(builderMethod.definingClass)
            builderClass?.methods?.forEach { m ->
                val insns = m.implementation?.instructions?.toList() ?: return@forEach
                for (i in 0 until insns.size - 2) {
                    val mr = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (mr.definingClass != "Landroid/content/Context;" || mr.name != "getPackageName") continue
                    val moveIns = insns[i + 1]
                    if (moveIns.opcode != Opcode.MOVE_RESULT_OBJECT || moveIns !is OneRegisterInstruction) continue
                    val pkgReg = moveIns.registerA

                    for (j in i + 2 until minOf(i + 5, insns.size)) {
                        val callIns = insns[j]
                        val callRef = (callIns as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        if (callRef.returnType != "V") continue
                        val matchesStaticSetter = callIns.opcode == Opcode.INVOKE_STATIC &&
                            callRef.parameterTypes.size == 2 &&
                            callRef.parameterTypes[0] == "Ljava/lang/String;" &&
                            callIns is FiveRegisterInstruction &&
                            callIns.registerC == pkgReg
                        val matchesInstanceSetter = callIns.opcode == Opcode.INVOKE_VIRTUAL &&
                            callRef.parameterTypes.size == 1 &&
                            callRef.parameterTypes[0] == "Ljava/lang/String;" &&
                            callIns is FiveRegisterInstruction &&
                            callIns.registerD == pkgReg
                        if (matchesStaticSetter || matchesInstanceSetter) {
                            spoofProtoApplicationIdSetter(callRef)
                            break
                        }
                    }
                }
            }
        }

        // GNP requests made with an API key send the package name and the signature of the app.
        // The API key only accepts the original app, so registering for push notifications fails.
        // GNP formats the signature as upper case hex.
        val originalSignature = spoofedPackageSignature.uppercase()
        arrayOf(GnpRegistrationHeadersFingerprint, GnpRequestHeadersFingerprint).forEach { fingerprint ->
            fingerprint.methodOrNull?.let { method ->
                val mutableMethod = mutableClassDefBy(method.definingClass).findMutableMethodOf(method)
                // The registers of the header calls are the builder, the header name, then the value.
                val certHeaderMatch = fingerprint.instructionMatches[3]
                val certRegisters = certHeaderMatch.instruction.registersUsed
                val packageNameMatch = fingerprint.instructionMatches[1]
                val packageNameRegisters = packageNameMatch.instruction.registersUsed
                if (certRegisters.size < 3 || packageNameRegisters.isEmpty()) return@let

                val certRegister = certRegisters[2]
                val packageNameRegister = packageNameRegisters.first()
                mutableMethod.addInstructionsAtControlFlowLabel(
                    certHeaderMatch.index,
                    "const-string v$certRegister, \"$originalSignature\""
                )

                mutableMethod.addInstruction(
                    packageNameMatch.index + 1,
                    "const-string v$packageNameRegister, \"$fromPackageName\""
                )
            }
        }

        // Firebase Installations HTTP calls also attach X-Android-Package and X-Android-Cert.
        FirebaseInstallationsHeadersFingerprint.methodOrNull?.let { method ->
            val mutableMethod = mutableClassDefBy(method.definingClass).findMutableMethodOf(method)
            val matches = FirebaseInstallationsHeadersFingerprint.instructionMatches
            val certCallMatch = matches[5]
            val certRegisters = certCallMatch.instruction.registersUsed
            val pkgMoveMatch = matches[2]
            if (certRegisters.size < 3) return@let

            val certRegister = certRegisters[2]
            val pkgRegister = (pkgMoveMatch.instruction as OneRegisterInstruction).registerA
            // Insert after the X-Android-Cert const-string branch target and before addRequestProperty.
            mutableMethod.addInstruction(
                certCallMatch.index,
                BuilderInstruction21c(
                    Opcode.CONST_STRING,
                    certRegister,
                    ImmutableStringReference(originalSignature),
                ),
            )
            mutableMethod.replaceInstruction(
                pkgMoveMatch.index,
                BuilderInstruction21c(
                    Opcode.CONST_STRING,
                    pkgRegister,
                    ImmutableStringReference(fromPackageName),
                ),
            )
        }

        executeBlock()
    }

    finalize {
        if (PackageNameConfig.isPackageNameChangeEnabled) {
            val packageName = PackageNameConfig.resolvePackageName(fromPackageName, toPackageName)
            if (packageName != fromPackageName) {
                primeMethodFingerprint?.let { transformPrimeMethod(packageName) }
                transformStringReferences transform@{ string ->
                    packageNameTransform(fromPackageName, packageName)(string)
                }
            }
        }

        finalizeBlock()
    }

    block()
}

/**
 * A collection of permissions, intents and content provider authorities
 * that are present in GmsCore which need to be transformed.
 */
private object Constants {
    /**
     * All permissions.
     */
    val PERMISSIONS = setOf(
        "com.google.android.c2dm.permission.RECEIVE",
        "com.google.android.c2dm.permission.SEND",
        "com.google.android.gms.auth.api.phone.permission.SEND",
        "com.google.android.gms.permission.AD_ID",
        "com.google.android.gms.permission.AD_ID_NOTIFICATION",
        "com.google.android.gms.permission.CAR_FUEL",
        "com.google.android.gms.permission.CAR_INFORMATION",
        "com.google.android.gms.permission.CAR_MILEAGE",
        "com.google.android.gms.permission.CAR_SPEED",
        "com.google.android.gms.permission.CAR_VENDOR_EXTENSION",
        "com.google.android.googleapps.permission.GOOGLE_AUTH",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.cp",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.local",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.mail",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.writely",
        "com.google.android.gtalkservice.permission.GTALK_SERVICE",
        "com.google.android.providers.gsf.permission.READ_GSERVICES",
    )

    /**
     * All intent actions.
     */
    val ACTIONS = setOf(
        "com.google.android.c2dm.intent.RECEIVE",
        "com.google.android.c2dm.intent.REGISTER",
        "com.google.android.c2dm.intent.REGISTRATION",
        "com.google.android.c2dm.intent.UNREGISTER",
        "com.google.android.contextmanager.service.ContextManagerService.START",
        "com.google.android.gcm.intent.SEND",
        "com.google.android.location.GeocodeProvider",
        "com.google.android.location.internal.GoogleLocationManagerService.START",
        "com.google.android.location.reporting.service.START",
        "com.google.android.location.settings.GOOGLE_LOCATION_SETTINGS",
        "com.google.android.location.settings.LOCATION_REPORTING_SETTINGS",
        "com.google.android.gms.accounts.ACCOUNT_SERVICE",
        "com.google.android.gms.accountsettings.ACCOUNT_PREFERENCES_SETTINGS",
        "com.google.android.gms.accountsettings.action.BROWSE_SETTINGS",
        "com.google.android.gms.accountsettings.action.VIEW_SETTINGS",
        "com.google.android.gms.accountsettings.MY_ACCOUNT",
        "com.google.android.gms.accountsettings.PRIVACY_SETTINGS",
        "com.google.android.gms.accountsettings.SECURITY_SETTINGS",
        "com.google.android.gms.ads.gservice.START",
        "com.google.android.gms.ads.identifier.service.EVENT_ATTESTATION",
        "com.google.android.gms.ads.service.CACHE",
        "com.google.android.gms.ads.service.CONSENT_LOOKUP",
        "com.google.android.gms.ads.service.HTTP",
        "com.google.android.gms.analytics.service.START",
        "com.google.android.gms.app.settings.GoogleSettingsLink",
        "com.google.android.gms.appstate.service.START",
        "com.google.android.gms.appusage.service.START",
        "com.google.android.gms.asterism.service.START",
        "com.google.android.gms.audiomodem.service.AudioModemService.START",
        "com.google.android.gms.audit.service.START",
        "com.google.android.gms.auth.account.authapi.START",
        "com.google.android.gms.auth.account.authenticator.auto.service.START",
        "com.google.android.gms.auth.account.authenticator.chromeos.START",
        "com.google.android.gms.auth.account.authenticator.tv.service.START",
        "com.google.android.gms.auth.account.data.service.START",
        "com.google.android.gms.auth.api.credentials.PICKER",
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
        "com.google.android.gms.auth.proximity.devicesyncservice.START",
        "com.google.android.gms.auth.proximity.securechannelservice.START",
        "com.google.android.gms.auth.proximity.START",
        "com.google.android.gms.auth.service.START",
        "com.google.android.gms.backup.ACTION_BACKUP_SETTINGS",
        "com.google.android.gms.backup.G1_BACKUP",
        "com.google.android.gms.backup.G1_RESTORE",
        "com.google.android.gms.backup.GMS_MODULE_RESTORE",
        "com.google.android.gms.beacon.internal.IBleService.START",
        "com.google.android.gms.car.service.START",
        "com.google.android.gms.carrierauth.service.START",
        "com.google.android.gms.cast.firstparty.START",
        "com.google.android.gms.cast.remote_display.service.START",
        "com.google.android.gms.cast.service.BIND_CAST_DEVICE_CONTROLLER_SERVICE",
        "com.google.android.gms.cast_mirroring.service.START",
        "com.google.android.gms.checkin.BIND_TO_SERVICE",
        "com.google.android.gms.chromesync.service.START",
        "com.google.android.gms.clearcut.service.START",
        "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
        "com.google.android.gms.common.download.START",
        "com.google.android.gms.common.service.START",
        "com.google.android.gms.common.telemetry.service.START",
        "com.google.android.gms.config.START",
        "com.google.android.gms.constellation.service.START",
        "com.google.android.gms.credential.manager.service.firstparty.START",
        "com.google.android.gms.deviceconnection.service.START",
        "com.google.android.gms.drive.ApiService.RESET_AFTER_BOOT",
        "com.google.android.gms.drive.ApiService.START",
        "com.google.android.gms.drive.ApiService.STOP",
        "com.google.android.gms.droidguard.service.INIT",
        "com.google.android.gms.droidguard.service.PING",
        "com.google.android.gms.droidguard.service.START",
        "com.google.android.gms.enterprise.loader.service.START",
        "com.google.android.gms.facs.cache.service.START",
        "com.google.android.gms.facs.internal.service.START",
        "com.google.android.gms.feedback.internal.IFeedbackService",
        "com.google.android.gms.fido.credentialstore.internal_service.START",
        "com.google.android.gms.fido.fido2.privileged.START",
        "com.google.android.gms.fido.fido2.regular.START",
        "com.google.android.gms.fido.fido2.zeroparty.START",
        "com.google.android.gms.fido.sourcedevice.service.START",
        "com.google.android.gms.fido.targetdevice.internal_service.START",
        "com.google.android.gms.fido.u2f.privileged.START",
        "com.google.android.gms.fido.u2f.thirdparty.START",
        "com.google.android.gms.fido.u2f.zeroparty.START",
        "com.google.android.gms.fitness.BleApi",
        "com.google.android.gms.fitness.ConfigApi",
        "com.google.android.gms.fitness.GoalsApi",
        "com.google.android.gms.fitness.GoogleFitnessService.START",
        "com.google.android.gms.fitness.HistoryApi",
        "com.google.android.gms.fitness.InternalApi",
        "com.google.android.gms.fitness.RecordingApi",
        "com.google.android.gms.fitness.SensorsApi",
        "com.google.android.gms.fitness.SessionsApi",
        "com.google.android.gms.fonts.service.START",
        "com.google.android.gms.freighter.service.START",
        "com.google.android.gms.games.internal.connect.service.START",
        "com.google.android.gms.games.PLAY_GAMES_UPGRADE",
        "com.google.android.gms.games.service.START",
        "com.google.android.gms.gass.START",
        "com.google.android.gms.gmscompliance.service.START",
        "com.google.android.gms.googlehelp.HELP",
        "com.google.android.gms.googlehelp.service.GoogleHelpService.START",
        "com.google.android.gms.growth.service.START",
        "com.google.android.gms.herrevad.services.LightweightNetworkQualityAndroidService.START",
        "com.google.android.gms.icing.INDEX_SERVICE",
        "com.google.android.gms.icing.LIGHTWEIGHT_INDEX_SERVICE",
        "com.google.android.gms.identity.service.BIND",
        "com.google.android.gms.inappreach.service.START",
        "com.google.android.gms.instantapps.START",
        "com.google.android.gms.kids.service.START",
        "com.google.android.gms.languageprofile.service.START",
        "com.google.android.gms.learning.internal.dynamitesupport.START",
        "com.google.android.gms.learning.intservice.START",
        "com.google.android.gms.learning.predictor.START",
        "com.google.android.gms.learning.trainer.START",
        "com.google.android.gms.learning.training.background.START",
        "com.google.android.gms.location.places.GeoDataApi",
        "com.google.android.gms.location.places.PlaceDetectionApi",
        "com.google.android.gms.location.places.PlacesApi",
        "com.google.android.gms.location.reporting.service.START",
        "com.google.android.gms.location.settings.LOCATION_HISTORY",
        "com.google.android.gms.location.settings.GOOGLE_LOCATION_SETTINGS",
        "com.google.android.gms.location.settings.LOCATION_REPORTING_SETTINGS",
        "com.google.android.gms.locationsharing.api.START",
        "com.google.android.gms.locationsharingreporter.service.START",
        "com.google.android.gms.lockbox.service.START",
        "com.google.android.gms.matchstick.lighter.service.START",
        "com.google.android.gms.mdm.services.DeviceManagerApiService.START",
        "com.google.android.gms.mdm.services.START",
        "com.google.android.gms.mdns.service.START",
        "com.google.android.gms.measurement.START",
        "com.google.android.gms.nearby.bootstrap.service.NearbyBootstrapService.START",
        "com.google.android.gms.nearby.connection.service.START",
        "com.google.android.gms.nearby.fastpair.START",
        "com.google.android.gms.nearby.messages.service.NearbyMessagesService.START",
        "com.google.android.gms.nearby.sharing.service.NearbySharingService.START",
        "com.google.android.gms.nearby.sharing.START_SERVICE",
        "com.google.android.gms.notifications.service.START",
        "com.google.android.gms.ocr.service.internal.START",
        "com.google.android.gms.ocr.service.START",
        "com.google.android.gms.oss.licenses.service.START",
        "com.google.android.gms.payse.service.BIND",
        "com.google.android.gms.people.contactssync.service.START",
        "com.google.android.gms.people.service.START",
        "com.google.android.gms.phenotype.service.START",
        "com.google.android.gms.photos.autobackup.service.START",
        "com.google.android.gms.playlog.service.START",
        "com.google.android.gms.plus.service.default.INTENT",
        "com.google.android.gms.plus.service.image.INTENT",
        "com.google.android.gms.plus.service.internal.START",
        "com.google.android.gms.plus.service.START",
        "com.google.android.gms.potokens.service.START",
        "com.google.android.gms.pseudonymous.service.START",
        "com.google.android.gms.rcs.START",
        "com.google.android.gms.reminders.service.START",
        "com.google.android.gms.romanesco.MODULE_BACKUP_AGENT",
        "com.google.android.gms.romanesco.service.START",
        "com.google.android.gms.safetynet.service.START",
        "com.google.android.gms.scheduler.ACTION_PROXY_SCHEDULE",
        "com.google.android.gms.search.service.SEARCH_AUTH_START",
        "com.google.android.gms.semanticlocation.service.START_ODLH",
        "com.google.android.gms.sesame.service.BIND",
        "com.google.android.gms.settings.EXPOSURE_NOTIFICATION_SETTINGS",
        "com.google.android.gms.setup.auth.SecondDeviceAuth.START",
        "com.google.android.gms.signin.service.START",
        "com.google.android.gms.smartdevice.d2d.SourceDeviceService.START",
        "com.google.android.gms.smartdevice.d2d.TargetDeviceService.START",
        "com.google.android.gms.smartdevice.directtransfer.SourceDirectTransferService.START",
        "com.google.android.gms.smartdevice.directtransfer.TargetDirectTransferService.START",
        "com.google.android.gms.smartdevice.postsetup.PostSetupService.START",
        "com.google.android.gms.smartdevice.setup.accounts.AccountsService.START",
        "com.google.android.gms.smartdevice.wifi.START_WIFI_HELPER_SERVICE",
        "com.google.android.gms.social.location.activity.service.START",
        "com.google.android.gms.speech.service.START",
        "com.google.android.gms.statementservice.EXECUTE",
        "com.google.android.gms.stats.ACTION_UPLOAD_DROPBOX_ENTRIES",
        "com.google.android.gms.tapandpay.service.BIND",
        "com.google.android.gms.telephonyspam.service.START",
        "com.google.android.gms.testsupport.service.START",
        "com.google.android.gms.thunderbird.service.START",
        "com.google.android.gms.trustagent.BridgeApi.START",
        "com.google.android.gms.trustagent.StateApi.START",
        "com.google.android.gms.trustagent.trustlet.trustletmanagerservice.BIND",
        "com.google.android.gms.trustlet.bluetooth.service.BIND",
        "com.google.android.gms.trustlet.connectionlessble.service.BIND",
        "com.google.android.gms.trustlet.face.service.BIND",
        "com.google.android.gms.trustlet.nfc.service.BIND",
        "com.google.android.gms.trustlet.onbody.service.BIND",
        "com.google.android.gms.trustlet.place.service.BIND",
        "com.google.android.gms.trustlet.voiceunlock.service.BIND",
        "com.google.android.gms.udc.service.START",
        "com.google.android.gms.update.START_API_SERVICE",
        "com.google.android.gms.update.START_SERVICE",
        "com.google.android.gms.update.START_SINGLE_USER_API_SERVICE",
        "com.google.android.gms.update.START_TV_API_SERVICE",
        "com.google.android.gms.usagereporting.service.START",
        "com.google.android.gms.userlocation.service.START",
        "com.google.android.gms.vehicle.cabin.service.START",
        "com.google.android.gms.vehicle.climate.service.START",
        "com.google.android.gms.vehicle.info.service.START",
        "com.google.android.gms.wallet.service.BIND",
        "com.google.android.gms.walletp2p.service.firstparty.BIND",
        "com.google.android.gms.walletp2p.service.zeroparty.BIND",
        "com.google.android.gms.wearable.BIND",
        "com.google.android.gms.wearable.BIND_LISTENER",
        "com.google.android.gms.wearable.DATA_CHANGED",
        "com.google.android.gms.wearable.MESSAGE_RECEIVED",
        "com.google.android.gms.wearable.NODE_CHANGED",
        "com.google.android.gsf.action.GET_GLS",
        "com.google.android.location.internal.GoogleLocationManagerService.START",
        "com.google.android.location.reporting.service.START",
        "com.google.android.location.settings.LOCATION_REPORTING_SETTINGS",
        "com.google.android.location.settings.GOOGLE_LOCATION_SETTINGS",
        "com.google.android.location.GeocodeProvider",
        "com.google.android.mdd.service.START",
        "com.google.android.mdh.service.listener.START",
        "com.google.android.mdh.service.START",
        "com.google.android.mobstore.service.START",
        "com.google.firebase.auth.api.gms.service.START",
        "com.google.firebase.dynamiclinks.service.START",
        "com.google.iid.TOKEN_REQUEST",
        "com.google.android.gms.location.places.ui.PICK_PLACE",
    )

    /**
     * All content provider authorities.
     */
    val AUTHORITIES = setOf(
        "com.google.android.gms.auth.accounts",
        "com.google.android.gms.chimera",
        "com.google.android.gms.fonts",
        "com.google.android.gms.people",
        "com.google.android.gms.people.avatar",
        "com.google.android.gms.people.profile",
        "com.google.android.gms.phenotype",
        "com.google.android.gsf.gservices",
        "com.google.settings",
        "com.google.android.gms.vtm.provider",
        "org.microg.gms.vtm.provider",
        "com.google.android.gms.maps_dynamite",
        "com.google.android.gms.maps_core_dynamite",
        "com.google.android.gms.maps_legacy_dynamite",
    )
}


/**
 * Abstract resource patch that allows Google apps to run without root and under a different package name
 * by using GmsCore instead of Google Play Services.
 *
 * @param fromPackageName The package name of the original app.
 * @param toPackageName The package name to fall back to if no custom package name is specified in patch options.
 * @param spoofedPackageSignature The signature of the package to spoof to.
 * @param executeBlock The additional execution block of the patch.
 * @param block The additional block to build the patch.
 */
fun gmsCoreSupportResourcePatch(
    fromPackageName: String,
    toPackageName: String,
    spoofedPackageSignature: String,
    screen: BasePreferenceScreen.Screen,
    executeBlock: ResourcePatchContext.() -> Unit = {},
    block: ResourcePatchBuilder.() -> Unit = {},
) = resourcePatch {
    execute {
        /**
         * Add metadata to manifest to support spoofing the package name and signature of GmsCore.
         */
        fun addSpoofingMetadata() {
            fun Node.adoptChild(
                tagName: String,
                block: Element.() -> Unit,
            ) {
                val child = ownerDocument.createElement(tagName)
                child.block()
                appendChild(child)
            }

            document("AndroidManifest.xml").use { document ->
                val applicationNode =
                    document
                         .getElementsByTagName("application")
                         .item(0)

                // Spoof package name and signature.
                applicationNode.adoptChild("meta-data") {
                    setAttribute("android:name", "$GMS_CORE_VENDOR_GROUP_ID.android.gms.SPOOFED_PACKAGE_NAME")
                    setAttribute("android:value", fromPackageName)
                }

                applicationNode.adoptChild("meta-data") {
                    setAttribute("android:name", "$GMS_CORE_VENDOR_GROUP_ID.android.gms.SPOOFED_PACKAGE_SIGNATURE")
                    setAttribute("android:value", spoofedPackageSignature)
                }

                // Tells MicroG which MicroG this app uses, so it knows when the old one can go.
                // The name of the entry is the same for every MicroG.
                applicationNode.adoptChild("meta-data") {
                    setAttribute("android:name", "app.revanced.MICROG_PACKAGE_NAME")
                    setAttribute("android:value", "$GMS_CORE_VENDOR_GROUP_ID.android.gms")
                }

                // Add REQUEST_INSTALL_PACKAGES permission for in-app updates
                val manifestNode = document.getElementsByTagName("manifest").item(0)
                val existingPermissions = document.getElementsByTagName("uses-permission")
                val alreadyAdded = (0 until existingPermissions.length).any { i ->
                    (existingPermissions.item(i) as? Element)?.getAttribute("android:name") == "android.permission.REQUEST_INSTALL_PACKAGES"
                }
                if (!alreadyAdded) {
                    val permissionNode = document.createElement("uses-permission")
                    permissionNode.setAttribute("android:name", "android.permission.REQUEST_INSTALL_PACKAGES")
                    manifestNode.appendChild(permissionNode)
                }
            }
        }

        /**
         * Patch the manifest to support GmsCore.
         */
        fun patchManifest() {
            val gmsPkgElement = "<package android:name=\"$GMS_CORE_VENDOR_GROUP_ID.android.gms\"/>"
            val manifest = get("AndroidManifest.xml")
            var text = manifest.readText().replace(
                "com.google.android.c2dm",
                "$GMS_CORE_VENDOR_GROUP_ID.android.c2dm",
            )
            text = when {
                text.contains("</queries>") -> text.replace("</queries>", "$gmsPkgElement</queries>")
                text.contains("<queries/>") -> text.replace("<queries/>", "<queries>$gmsPkgElement</queries>")
                text.contains("</manifest>") -> text.replace("</manifest>", "<queries>$gmsPkgElement</queries>\n</manifest>")
                else -> text
            }
            manifest.writeText(text)
        }

        patchManifest()
        addSpoofingMetadata()

        screen.addPreferences(
            IntentPreference(
                "microg_settings",
                intent = IntentPreference.Intent("", "org.microg.gms.ui.SettingsActivity") {
                    "$GMS_CORE_VENDOR_GROUP_ID.android.gms"
                }
            )
        )

        executeBlock()
    }

    block()
}


