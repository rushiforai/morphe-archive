/*
 * Forked from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/shared/misc/gms/GmsCoreSupportPatch.kt
 */
package app.morphe.patches.shared.misc.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patches.googlephotos.misc.paramRegisterWords
import app.morphe.patches.shared.misc.gms.Constants.ACTIONS
import app.morphe.patches.shared.misc.gms.Constants.AUTHORITIES
import app.morphe.patches.shared.misc.gms.Constants.PERMISSIONS
import app.morphe.patcher.util.registersUsed
import app.morphe.util.*
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Element

internal const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/morphe/extension/shared/patches/GmsCoreSupportPatch;"
internal const val DEFAULT_GMS_CORE_VENDOR_GROUP_ID = "app.revanced"
internal const val MORPHE_GMS_CORE_VENDOR_GROUP_ID = "app.morphe"
internal const val GMS_CORE_VENDOR_GROUP_ID = DEFAULT_GMS_CORE_VENDOR_GROUP_ID

private val GMS_VENDOR_GROUP_ID_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private fun resolveAndValidateGmsVendorGroupId(getter: () -> String): String {
    val vendorGroupId = getter().trim().ifEmpty { DEFAULT_GMS_CORE_VENDOR_GROUP_ID }
    require(GMS_VENDOR_GROUP_ID_REGEX.matches(vendorGroupId)) {
        "Invalid GMS vendor group ID: \"$vendorGroupId\"."
    }
    return vendorGroupId
}

object PackageNameConfig {
    var useOfficialPackageName: Boolean = false
    var customPackageName: String = ""
    var originalVersionCode: Int = 0
    val isPackageNameChangeEnabled: Boolean get() = !useOfficialPackageName
    val effectivePackageName: String get() = if (useOfficialPackageName) "" else customPackageName

    fun resolvePackageName(fromPackageName: String, fallbackPackageName: String): String = when {
        useOfficialPackageName -> fromPackageName
        customPackageName.isNotEmpty() -> customPackageName
        else -> fallbackPackageName
    }
}

/** Allows patched Google apps to run without root under a renamed package using GmsCore. */
fun gmsCoreSupportPatch(
    fromPackageName: String,
    toPackageName: String,
    spoofedPackageSignature: String = "24bb24c05e47e0aefa68a58a766179d9b613a600",
    gmsCoreVendorGroupId: () -> String = { DEFAULT_GMS_CORE_VENDOR_GROUP_ID },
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

    dependsOn(gmsCoreSupportResourcePatchFactory(), extensionPatch)

    fun BytecodePatchContext.transformStringReferences(transform: (str: String) -> String?) = classDefForEach { cd ->
        val mutableClass by lazy { mutableClassDefBy(cd) }
        cd.methods.forEach classLoop@{ method ->
            val impl = method.implementation ?: return@classLoop
            val mutableMethod by lazy { mutableClass.findMutableMethodOf(method) }
            impl.instructions.forEachIndexed { index, instruction ->
                val str = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ?: return@forEachIndexed
                val replaced = transform(str) ?: return@forEachIndexed
                val ref = ImmutableStringReference(replaced)
                when (instruction.opcode) {
                    Opcode.CONST_STRING -> mutableMethod.replaceInstruction(index, BuilderInstruction21c(Opcode.CONST_STRING, (instruction as OneRegisterInstruction).registerA, ref))
                    Opcode.CONST_STRING_JUMBO -> mutableMethod.replaceInstruction(index, BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, (instruction as OneRegisterInstruction).registerA, ref))
                    else -> {}
                }
            }
        }
    }

    fun commonTransform(s: String, vendorGroupId: String): String? = when {
        s == "subscribedfeeds" -> "$vendorGroupId.subscribedfeeds"
        !s.startsWith("com.google") -> null
        s == "com.google" || s == "com.google.android.gms" || s in PERMISSIONS || s in ACTIONS || s in AUTHORITIES ->
            s.replace("com.google", vendorGroupId)
        else -> null
    }

    fun contentUrisTransform(str: String, vendorGroupId: String): String? {
        if (!str.startsWith("content://")) return null
        AUTHORITIES.firstOrNull { str.startsWith("content://$it") }?.let { auth ->
            return str.replace("content://$auth", "content://${auth.replace("com.google", vendorGroupId)}")
        }
        return if (str.startsWith("content://subscribedfeeds")) {
            str.replace("content://subscribedfeeds", "content://$vendorGroupId.subscribedfeeds")
        } else null
    }

    fun packageNameTransform(from: String, to: String): (String) -> String? = { s ->
        if (s == "$from.SuggestionProvider" || s == "$from.fileprovider") s.replace(from, to) else null
    }

    execute {
        val vendorGroupId = resolveAndValidateGmsVendorGroupId(gmsCoreVendorGroupId)
        val transforms: List<(String) -> String?> = listOf(
            { s -> commonTransform(s, vendorGroupId) },
            { s -> contentUrisTransform(s, vendorGroupId) },
        )
        transformStringReferences { s -> transforms.firstNotNullOfOrNull { it(s) } }

        earlyReturnFingerprints.forEach { it.method.apply { if (returnType == "Z") returnEarly(false) else returnEarly() } }
        ServiceCheckFingerprint.method.returnEarly()
        GooglePlayUtilityFingerprint.methodOrNull?.returnEarly(0)
        OriginalPackageNameExtensionFingerprint.method.returnEarly(fromPackageName)
        mainActivityOnCreateFingerprint.method.addInstruction(0, "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS_DESCRIPTOR->checkGmsCore(Landroid/app/Activity;)V")
        GmsCoreSupportFingerprint.method.returnEarly(vendorGroupId)

        val patchedProtoSetters = mutableSetOf<String>()
        fun spoofProtoApplicationIdSetter(setterRef: MethodReference) {
            val key = "${setterRef.definingClass}->${setterRef.name}(${setterRef.parameterTypes.joinToString("")})${setterRef.returnType}"
            if (!patchedProtoSetters.add(key)) return
            val defClass = classDefByOrNull(setterRef.definingClass) ?: return
            val targetMethod = defClass.methods.firstOrNull {
                it.name == setterRef.name && it.returnType == setterRef.returnType && it.parameterTypes == setterRef.parameterTypes
            } ?: return
            val insns = targetMethod.implementation?.instructions?.toList() ?: return
            if (insns.size !in 5..15 || insns.none { it.opcode == Opcode.IPUT_OBJECT && ((it as? ReferenceInstruction)?.reference as? FieldReference)?.type == "Ljava/lang/String;" }) return
            val isStatic = AccessFlags.STATIC.isSet(targetMethod.accessFlags)
            val paramSlots = targetMethod.paramRegisterWords()
            val stringReg = targetMethod.implementation!!.registerCount - paramSlots + if (isStatic) 0 else 1
            if (stringReg in 0..255) {
                mutableClassDefBy(defClass).findMutableMethodOf(targetMethod).addInstruction(0, BuilderInstruction21c(Opcode.CONST_STRING, stringReg, ImmutableStringReference(fromPackageName)))
            }
        }

        GnpRegistrationTargetFingerprint.methodOrNull?.let { method ->
            val mMethod = mutableClassDefBy(method.definingClass).findMutableMethodOf(method)
            val pkgMatch = GnpRegistrationTargetFingerprint.instructionMatches[1]
            mMethod.replaceInstruction(pkgMatch.index, BuilderInstruction21c(Opcode.CONST_STRING, (pkgMatch.instruction as OneRegisterInstruction).registerA, ImmutableStringReference(fromPackageName)))
            ((GnpRegistrationTargetFingerprint.instructionMatches[2].instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let(::spoofProtoApplicationIdSetter)
        }

        ChimeTargetBuilderFingerprint.methodOrNull?.let { builderMethod ->
            ((ChimeTargetBuilderFingerprint.instructionMatches[4].instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let(::spoofProtoApplicationIdSetter)
            classDefByOrNull(builderMethod.definingClass)?.methods?.forEach { m ->
                val insns = m.implementation?.instructions?.toList() ?: return@forEach
                for (i in 0 until insns.size - 2) {
                    val mr = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (mr.definingClass != "Landroid/content/Context;" || mr.name != "getPackageName") continue
                    val moveIns = insns[i + 1]
                    if (moveIns.opcode != Opcode.MOVE_RESULT_OBJECT || moveIns !is OneRegisterInstruction) continue
                    val pkgReg = moveIns.registerA
                    for (j in i + 2 until minOf(i + 5, insns.size)) {
                        val callIns = insns[j] as? FiveRegisterInstruction ?: continue
                        val callRef = (callIns as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        if (callRef.returnType != "V") continue
                        val isStaticSetter = insns[j].opcode == Opcode.INVOKE_STATIC && callRef.parameterTypes.size == 2 && callRef.parameterTypes[0] == "Ljava/lang/String;" && callIns.registerC == pkgReg
                        val isInstanceSetter = insns[j].opcode == Opcode.INVOKE_VIRTUAL && callRef.parameterTypes.toList() == listOf("Ljava/lang/String;") && callIns.registerD == pkgReg
                        if (isStaticSetter || isInstanceSetter) { spoofProtoApplicationIdSetter(callRef); break }
                    }
                }
            }
        }

        val originalSignature = spoofedPackageSignature.uppercase()
        arrayOf(GnpRegistrationHeadersFingerprint, GnpRequestHeadersFingerprint).forEach { fp ->
            fp.methodOrNull?.let { method ->
                val mMethod = mutableClassDefBy(method.definingClass).findMutableMethodOf(method)
                val certMatch = fp.instructionMatches[3]
                val certRegs = certMatch.instruction.registersUsed
                val pkgMatch = fp.instructionMatches[1]
                val pkgRegs = pkgMatch.instruction.registersUsed
                if (certRegs.size < 3 || pkgRegs.isEmpty()) return@let
                mMethod.addInstructionsAtControlFlowLabel(certMatch.index, "const-string v${certRegs[2]}, \"$originalSignature\"")
                mMethod.addInstruction(pkgMatch.index + 1, "const-string v${pkgRegs.first()}, \"$fromPackageName\"")
            }
        }

        FirebaseInstallationsHeadersFingerprint.methodOrNull?.let { method ->
            val mMethod = mutableClassDefBy(method.definingClass).findMutableMethodOf(method)
            val matches = FirebaseInstallationsHeadersFingerprint.instructionMatches
            val certRegs = matches[5].instruction.registersUsed
            if (certRegs.size >= 3) {
                val pkgReg = (matches[2].instruction as OneRegisterInstruction).registerA
                mMethod.addInstruction(matches[5].index, BuilderInstruction21c(Opcode.CONST_STRING, certRegs[2], ImmutableStringReference(originalSignature)))
                mMethod.replaceInstruction(matches[2].index, BuilderInstruction21c(Opcode.CONST_STRING, pkgReg, ImmutableStringReference(fromPackageName)))
            }
        }

        executeBlock()
    }

    finalize {
        if (PackageNameConfig.isPackageNameChangeEnabled) {
            val packageName = PackageNameConfig.resolvePackageName(fromPackageName, toPackageName)
            if (packageName != fromPackageName) {
                primeMethodFingerprint?.method?.apply {
                    val idx = instructions.indexOfFirst { it.getReference<StringReference>()?.string == fromPackageName }
                    if (idx >= 0) replaceInstruction(idx, "const-string v${(instructions.elementAt(idx) as OneRegisterInstruction).registerA}, \"$packageName\"")
                }
                transformStringReferences(packageNameTransform(fromPackageName, packageName))
            }
        }
        finalizeBlock()
    }

    block()
}

private object Constants {
    val PERMISSIONS = setOf(
        "com.google.android.c2dm.permission.RECEIVE", "com.google.android.c2dm.permission.SEND",
        "com.google.android.gms.auth.api.phone.permission.SEND", "com.google.android.gms.permission.AD_ID",
        "com.google.android.gms.permission.AD_ID_NOTIFICATION", "com.google.android.gms.permission.CAR_FUEL",
        "com.google.android.gms.permission.CAR_INFORMATION", "com.google.android.gms.permission.CAR_MILEAGE",
        "com.google.android.gms.permission.CAR_SPEED", "com.google.android.gms.permission.CAR_VENDOR_EXTENSION",
        "com.google.android.googleapps.permission.GOOGLE_AUTH", "com.google.android.googleapps.permission.GOOGLE_AUTH.cp",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.local", "com.google.android.googleapps.permission.GOOGLE_AUTH.mail",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.writely", "com.google.android.gtalkservice.permission.GTALK_SERVICE",
        "com.google.android.providers.gsf.permission.READ_GSERVICES",
    )

    val ACTIONS = setOf(
        "com.google.android.c2dm.intent.RECEIVE", "com.google.android.c2dm.intent.REGISTER",
        "com.google.android.c2dm.intent.REGISTRATION", "com.google.android.c2dm.intent.UNREGISTER",
        "com.google.android.contextmanager.service.ContextManagerService.START", "com.google.android.gcm.intent.SEND",
        "com.google.android.location.GeocodeProvider", "com.google.android.location.internal.GoogleLocationManagerService.START",
        "com.google.android.location.reporting.service.START", "com.google.android.location.settings.GOOGLE_LOCATION_SETTINGS",
        "com.google.android.location.settings.LOCATION_REPORTING_SETTINGS", "com.google.android.gms.accounts.ACCOUNT_SERVICE",
        "com.google.android.gms.accountsettings.ACCOUNT_PREFERENCES_SETTINGS", "com.google.android.gms.accountsettings.action.BROWSE_SETTINGS",
        "com.google.android.gms.accountsettings.action.VIEW_SETTINGS", "com.google.android.gms.accountsettings.MY_ACCOUNT",
        "com.google.android.gms.accountsettings.PRIVACY_SETTINGS", "com.google.android.gms.accountsettings.SECURITY_SETTINGS",
        "com.google.android.gms.ads.gservice.START", "com.google.android.gms.ads.identifier.service.EVENT_ATTESTATION",
        "com.google.android.gms.ads.service.CACHE", "com.google.android.gms.ads.service.CONSENT_LOOKUP",
        "com.google.android.gms.ads.service.HTTP", "com.google.android.gms.analytics.service.START",
        "com.google.android.gms.app.settings.GoogleSettingsLink", "com.google.android.gms.appstate.service.START",
        "com.google.android.gms.appusage.service.START", "com.google.android.gms.asterism.service.START",
        "com.google.android.gms.audiomodem.service.AudioModemService.START", "com.google.android.gms.audit.service.START",
        "com.google.android.gms.auth.account.authapi.START", "com.google.android.gms.auth.account.authenticator.auto.service.START",
        "com.google.android.gms.auth.account.authenticator.chromeos.START", "com.google.android.gms.auth.account.authenticator.tv.service.START",
        "com.google.android.gms.auth.account.data.service.START", "com.google.android.gms.auth.api.credentials.PICKER",
        "com.google.android.gms.auth.api.credentials.service.START", "com.google.android.gms.auth.api.identity.service.authorization.START",
        "com.google.android.gms.auth.api.identity.service.credentialsaving.START", "com.google.android.gms.auth.api.identity.service.signin.START",
        "com.google.android.gms.auth.api.phone.service.InternalService.START", "com.google.android.gms.auth.api.signin.service.START",
        "com.google.android.gms.auth.be.appcert.AppCertService", "com.google.android.gms.auth.blockstore.service.START",
        "com.google.android.gms.auth.config.service.START", "com.google.android.gms.auth.cryptauth.cryptauthservice.START",
        "com.google.android.gms.auth.GOOGLE_SIGN_IN", "com.google.android.gms.auth.login.LOGIN",
        "com.google.android.gms.auth.proximity.devicesyncservice.START", "com.google.android.gms.auth.proximity.securechannelservice.START",
        "com.google.android.gms.auth.proximity.START", "com.google.android.gms.auth.service.START",
        "com.google.android.gms.backup.ACTION_BACKUP_SETTINGS", "com.google.android.gms.backup.G1_BACKUP",
        "com.google.android.gms.backup.G1_RESTORE", "com.google.android.gms.backup.GMS_MODULE_RESTORE",
        "com.google.android.gms.beacon.internal.IBleService.START", "com.google.android.gms.car.service.START",
        "com.google.android.gms.carrierauth.service.START", "com.google.android.gms.cast.firstparty.START",
        "com.google.android.gms.cast.remote_display.service.START", "com.google.android.gms.cast.service.BIND_CAST_DEVICE_CONTROLLER_SERVICE",
        "com.google.android.gms.cast_mirroring.service.START", "com.google.android.gms.checkin.BIND_TO_SERVICE",
        "com.google.android.gms.chromesync.service.START", "com.google.android.gms.clearcut.service.START",
        "com.google.android.gms.common.account.CHOOSE_ACCOUNT", "com.google.android.gms.common.download.START",
        "com.google.android.gms.common.service.START", "com.google.android.gms.common.telemetry.service.START",
        "com.google.android.gms.config.START", "com.google.android.gms.constellation.service.START",
        "com.google.android.gms.credential.manager.service.firstparty.START", "com.google.android.gms.deviceconnection.service.START",
        "com.google.android.gms.drive.ApiService.RESET_AFTER_BOOT", "com.google.android.gms.drive.ApiService.START",
        "com.google.android.gms.drive.ApiService.STOP", "com.google.android.gms.droidguard.service.INIT",
        "com.google.android.gms.droidguard.service.PING", "com.google.android.gms.droidguard.service.START",
        "com.google.android.gms.enterprise.loader.service.START", "com.google.android.gms.facs.cache.service.START",
        "com.google.android.gms.facs.internal.service.START", "com.google.android.gms.feedback.internal.IFeedbackService",
        "com.google.android.gms.fido.credentialstore.internal_service.START", "com.google.android.gms.fido.fido2.privileged.START",
        "com.google.android.gms.fido.fido2.regular.START", "com.google.android.gms.fido.fido2.zeroparty.START",
        "com.google.android.gms.fido.sourcedevice.service.START", "com.google.android.gms.fido.targetdevice.internal_service.START",
        "com.google.android.gms.fido.u2f.privileged.START", "com.google.android.gms.fido.u2f.thirdparty.START",
        "com.google.android.gms.fido.u2f.zeroparty.START", "com.google.android.gms.fitness.BleApi",
        "com.google.android.gms.fitness.ConfigApi", "com.google.android.gms.fitness.GoalsApi",
        "com.google.android.gms.fitness.GoogleFitnessService.START", "com.google.android.gms.fitness.HistoryApi",
        "com.google.android.gms.fitness.InternalApi", "com.google.android.gms.fitness.RecordingApi",
        "com.google.android.gms.fitness.SensorsApi", "com.google.android.gms.fitness.SessionsApi",
        "com.google.android.gms.fonts.service.START", "com.google.android.gms.freighter.service.START",
        "com.google.android.gms.games.internal.connect.service.START", "com.google.android.gms.games.PLAY_GAMES_UPGRADE",
        "com.google.android.gms.games.service.START", "com.google.android.gms.gass.START",
        "com.google.android.gms.gmscompliance.service.START", "com.google.android.gms.googlehelp.HELP",
        "com.google.android.gms.googlehelp.service.GoogleHelpService.START", "com.google.android.gms.growth.service.START",
        "com.google.android.gms.herrevad.services.LightweightNetworkQualityAndroidService.START", "com.google.android.gms.icing.INDEX_SERVICE",
        "com.google.android.gms.icing.LIGHTWEIGHT_INDEX_SERVICE", "com.google.android.gms.identity.service.BIND",
        "com.google.android.gms.inappreach.service.START", "com.google.android.gms.instantapps.START",
        "com.google.android.gms.kids.service.START", "com.google.android.gms.languageprofile.service.START",
        "com.google.android.gms.learning.internal.dynamitesupport.START", "com.google.android.gms.learning.intservice.START",
        "com.google.android.gms.learning.predictor.START", "com.google.android.gms.learning.trainer.START",
        "com.google.android.gms.learning.training.background.START", "com.google.android.gms.location.places.GeoDataApi",
        "com.google.android.gms.location.places.PlaceDetectionApi", "com.google.android.gms.location.places.PlacesApi",
        "com.google.android.gms.location.reporting.service.START", "com.google.android.gms.location.settings.LOCATION_HISTORY",
        "com.google.android.gms.location.settings.GOOGLE_LOCATION_SETTINGS", "com.google.android.gms.location.settings.LOCATION_REPORTING_SETTINGS",
        "com.google.android.gms.locationsharing.api.START", "com.google.android.gms.locationsharingreporter.service.START",
        "com.google.android.gms.lockbox.service.START", "com.google.android.gms.matchstick.lighter.service.START",
        "com.google.android.gms.mdm.services.DeviceManagerApiService.START", "com.google.android.gms.mdm.services.START",
        "com.google.android.gms.mdns.service.START", "com.google.android.gms.measurement.START",
        "com.google.android.gms.nearby.bootstrap.service.NearbyBootstrapService.START", "com.google.android.gms.nearby.connection.service.START",
        "com.google.android.gms.nearby.fastpair.START", "com.google.android.gms.nearby.messages.service.NearbyMessagesService.START",
        "com.google.android.gms.nearby.sharing.service.NearbySharingService.START", "com.google.android.gms.nearby.sharing.START_SERVICE",
        "com.google.android.gms.notifications.service.START", "com.google.android.gms.ocr.service.internal.START",
        "com.google.android.gms.ocr.service.START", "com.google.android.gms.oss.licenses.service.START",
        "com.google.android.gms.payse.service.BIND", "com.google.android.gms.people.contactssync.service.START",
        "com.google.android.gms.people.service.START", "com.google.android.gms.phenotype.service.START",
        "com.google.android.gms.photos.autobackup.service.START", "com.google.android.gms.playlog.service.START",
        "com.google.android.gms.plus.service.default.INTENT", "com.google.android.gms.plus.service.image.INTENT",
        "com.google.android.gms.plus.service.internal.START", "com.google.android.gms.plus.service.START",
        "com.google.android.gms.potokens.service.START", "com.google.android.gms.pseudonymous.service.START",
        "com.google.android.gms.rcs.START", "com.google.android.gms.reminders.service.START",
        "com.google.android.gms.romanesco.MODULE_BACKUP_AGENT", "com.google.android.gms.romanesco.service.START",
        "com.google.android.gms.safetynet.service.START", "com.google.android.gms.scheduler.ACTION_PROXY_SCHEDULE",
        "com.google.android.gms.search.service.SEARCH_AUTH_START", "com.google.android.gms.semanticlocation.service.START_ODLH",
        "com.google.android.gms.sesame.service.BIND", "com.google.android.gms.settings.EXPOSURE_NOTIFICATION_SETTINGS",
        "com.google.android.gms.setup.auth.SecondDeviceAuth.START", "com.google.android.gms.signin.service.START",
        "com.google.android.gms.smartdevice.d2d.SourceDeviceService.START", "com.google.android.gms.smartdevice.d2d.TargetDeviceService.START",
        "com.google.android.gms.smartdevice.directtransfer.SourceDirectTransferService.START",
        "com.google.android.gms.smartdevice.directtransfer.TargetDirectTransferService.START",
        "com.google.android.gms.smartdevice.postsetup.PostSetupService.START", "com.google.android.gms.smartdevice.setup.accounts.AccountsService.START",
        "com.google.android.gms.smartdevice.wifi.START_WIFI_HELPER_SERVICE", "com.google.android.gms.social.location.activity.service.START",
        "com.google.android.gms.speech.service.START", "com.google.android.gms.statementservice.EXECUTE",
        "com.google.android.gms.stats.ACTION_UPLOAD_DROPBOX_ENTRIES", "com.google.android.gms.tapandpay.service.BIND",
        "com.google.android.gms.telephonyspam.service.START", "com.google.android.gms.testsupport.service.START",
        "com.google.android.gms.thunderbird.service.START", "com.google.android.gms.trustagent.BridgeApi.START",
        "com.google.android.gms.trustagent.StateApi.START", "com.google.android.gms.trustagent.trustlet.trustletmanagerservice.BIND",
        "com.google.android.gms.trustlet.bluetooth.service.BIND", "com.google.android.gms.trustlet.connectionlessble.service.BIND",
        "com.google.android.gms.trustlet.face.service.BIND", "com.google.android.gms.trustlet.nfc.service.BIND",
        "com.google.android.gms.trustlet.onbody.service.BIND", "com.google.android.gms.trustlet.place.service.BIND",
        "com.google.android.gms.trustlet.voiceunlock.service.BIND", "com.google.android.gms.udc.service.START",
        "com.google.android.gms.update.START_API_SERVICE", "com.google.android.gms.update.START_SERVICE",
        "com.google.android.gms.update.START_SINGLE_USER_API_SERVICE", "com.google.android.gms.update.START_TV_API_SERVICE",
        "com.google.android.gms.usagereporting.service.START", "com.google.android.gms.userlocation.service.START",
        "com.google.android.gms.vehicle.cabin.service.START", "com.google.android.gms.vehicle.climate.service.START",
        "com.google.android.gms.vehicle.info.service.START", "com.google.android.gms.wallet.service.BIND",
        "com.google.android.gms.walletp2p.service.firstparty.BIND", "com.google.android.gms.walletp2p.service.zeroparty.BIND",
        "com.google.android.gms.wearable.BIND", "com.google.android.gms.wearable.BIND_LISTENER",
        "com.google.android.gms.wearable.DATA_CHANGED", "com.google.android.gms.wearable.MESSAGE_RECEIVED",
        "com.google.android.gms.wearable.NODE_CHANGED", "com.google.android.gsf.action.GET_GLS",
        "com.google.android.mdd.service.START", "com.google.android.mdh.service.listener.START",
        "com.google.android.mdh.service.START", "com.google.android.mobstore.service.START",
        "com.google.firebase.auth.api.gms.service.START", "com.google.firebase.dynamiclinks.service.START",
        "com.google.iid.TOKEN_REQUEST", "com.google.android.gms.location.places.ui.PICK_PLACE",
    )

    val AUTHORITIES = setOf(
        "com.google.android.gms.auth.accounts", "com.google.android.gms.chimera", "com.google.android.gms.fonts",
        "com.google.android.gms.people", "com.google.android.gms.people.avatar", "com.google.android.gms.people.profile",
        "com.google.android.gms.phenotype", "com.google.android.gsf.gservices", "com.google.settings",
        "com.google.android.gms.vtm.provider", "org.microg.gms.vtm.provider",
        "com.google.android.gms.maps_dynamite", "com.google.android.gms.maps_core_dynamite", "com.google.android.gms.maps_legacy_dynamite",
    )
}

/** Manifest resource support for GmsCore spoofing and package visibility. */
fun gmsCoreSupportResourcePatch(
    fromPackageName: String,
    toPackageName: String,
    spoofedPackageSignature: String,
    gmsCoreVendorGroupId: () -> String = { DEFAULT_GMS_CORE_VENDOR_GROUP_ID },
    executeBlock: ResourcePatchContext.() -> Unit = {},
    block: ResourcePatchBuilder.() -> Unit = {},
) = resourcePatch {
    execute {
        val vendorGroupId = resolveAndValidateGmsVendorGroupId(gmsCoreVendorGroupId)
        val gmsPkgElement = "<package android:name=\"$vendorGroupId.android.gms\"/>"
        val manifest = get("AndroidManifest.xml")
        val replaced = manifest.readText().replace("com.google.android.c2dm", "$vendorGroupId.android.c2dm")
        manifest.writeText(
            when {
                replaced.contains("</queries>") -> replaced.replace("</queries>", "$gmsPkgElement</queries>")
                replaced.contains("<queries/>") -> replaced.replace("<queries/>", "<queries>$gmsPkgElement</queries>")
                replaced.contains("</manifest>") -> replaced.replace("</manifest>", "<queries>$gmsPkgElement</queries>\n</manifest>")
                else -> replaced
            },
        )

        document("AndroidManifest.xml").use { document ->
            val appNode = document.getElementsByTagName("application").item(0)
            listOf(
                "$vendorGroupId.android.gms.SPOOFED_PACKAGE_NAME" to fromPackageName,
                "$vendorGroupId.android.gms.SPOOFED_PACKAGE_SIGNATURE" to spoofedPackageSignature,
                "$vendorGroupId.MICROG_PACKAGE_NAME" to "$vendorGroupId.android.gms",
            ).forEach { (k, v) ->
                appNode.adoptChild("meta-data") {
                    setAttribute("android:name", k)
                    setAttribute("android:value", v)
                }
            }
            val manifestNode = document.getElementsByTagName("manifest").item(0)
            val perms = document.getElementsByTagName("uses-permission")
            if ((0 until perms.length).none { (perms.item(it) as? Element)?.getAttribute("android:name") == "android.permission.REQUEST_INSTALL_PACKAGES" }) {
                manifestNode.adoptChild("uses-permission") {
                    setAttribute("android:name", "android.permission.REQUEST_INSTALL_PACKAGES")
                }
            }
        }
        executeBlock()
    }
    block()
}
