/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/523
 * https://github.com/MorpheApp/morphe-patches/pull/4455
 * https://github.com/MorpheApp/morphe-patches/pull/5145
 * https://github.com/MorpheApp/morphe-patches/pull/3481
 * https://github.com/MorpheApp/morphe-patches/pull/6189
 * https://github.com/MorpheApp/morphe-patches/pull/7036
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 *
 * Modified for Paisa in XTapped Patches: trimmed YouTube-specific hooks/tables, added
 * Paisa/MicroG 8 action and credential-type mappings, added the Paisa availability hook,
 * and cleared Paisa's system-credential-provider requirement for MicroG.
 */

package com.github.xtapped.patches.paisa

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly

private const val PAISA_PACKAGE = "dev.hemanths.paisa"
private const val MORPHE_MICROG_PACKAGE = "app.morphe.android.gms"
private const val MORPHE_MICROG_VENDOR = "app.morphe"
private const val ORIGINAL_SIGNING_SHA1 = "2ca740d4f3add82c1750c7456889173ebff42e09"
private const val GOOGLE_ID_CREDENTIAL_TYPE =
    "com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL"
private const val MORPHE_GOOGLE_ID_CREDENTIAL_TYPE =
    "app.morphe.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL"

private val PAISA_COMPATIBILITY = Compatibility(
    name = "Paisa",
    packageName = PAISA_PACKAGE,
    apkFileType = ApkFileType.XAPK,
    signatures = setOf("ba1d4a1e8b78c48578470ea226f5301f437daa2bac9ea0e21d0df7774f57c06a"),
    targets = listOf(
        AppTarget(
            version = "2026.12.2600",
            versionCode = 2026122600
        )
    )
)

// Paisa actions that MicroG 8 declares prefixed under app.morphe but which are absent
// from the upstream Morphe v2.8.0 replacement table.
private val EXTRA_ACTIONS = setOf(
    "com.google.android.gms.identitycredentials.service.START",
    "com.google.android.gms.auth.account.workaccount.START",
    "com.google.android.gms.auth.api.phone.service.SmsRetrieverApiService.START",
    "com.google.android.gms.chimera.container.moduleinstall.ModuleInstallService.START",
    "com.google.android.location.internal.GoogleLocationManagerService.START",
)

private val CRITICAL_ACTIONS = setOf(
    "com.google.android.gms.auth.service.START",
    "com.google.android.gms.auth.api.signin.service.START",
    "com.google.android.gms.auth.api.identity.service.authorization.START",
    "com.google.android.gms.auth.api.identity.service.signin.START",
    "com.google.android.gms.auth.api.identity.service.credentialsaving.START",
    "com.google.android.gms.identitycredentials.service.START",
)

private val CRITICAL_REPLACEMENTS = buildList {
    add("com.google" to MORPHE_MICROG_VENDOR)
    add("com.google.android.gms" to MORPHE_MICROG_PACKAGE)
    CRITICAL_ACTIONS.forEach { add(it to it.replace("com.google", MORPHE_MICROG_VENDOR)) }
    add(GOOGLE_ID_CREDENTIAL_TYPE to MORPHE_GOOGLE_ID_CREDENTIAL_TYPE)
}

private val CRITICAL_INPUTS = CRITICAL_REPLACEMENTS.mapTo(mutableSetOf()) { it.first }

private object GmsNames {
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
        "com.google.android.c2dm.intent.UNREGISTER",
        "com.google.android.contextmanager.service.ContextManagerService.START",
        "com.google.android.gcm.intent.SEND",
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
        "com.google.android.gms.location.settings.LOCATION_REPORTING_SETTINGS",
        "com.google.android.location.internal.GoogleLocationManagerService",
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
        "com.google.android.gms.wallet.firstparty.ACTION_PURCHASE_MANAGER",
        "com.google.android.gms.wallet.service.BIND",
        "com.google.android.gms.walletp2p.service.firstparty.BIND",
        "com.google.android.gms.walletp2p.service.zeroparty.BIND",
        "com.google.android.gms.wearable.BIND",
        "com.google.android.gms.wearable.BIND_LISTENER",
        "com.google.android.gms.wearable.DATA_CHANGED",
        "com.google.android.gms.wearable.MESSAGE_RECEIVED",
        "com.google.android.gms.wearable.NODE_CHANGED",
        "com.google.android.gsf.action.GET_GLS",
        "com.google.android.location.settings.LOCATION_REPORTING_SETTINGS",
        "com.google.android.mdd.service.START",
        "com.google.android.mdh.service.listener.START",
        "com.google.android.mdh.service.START",
        "com.google.android.mobstore.service.START",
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
        "com.google.android.gms.phenotype",
        "com.google.android.gsf.gservices",
        "com.google.android.gsf.subscribedfeeds",
        "com.google.settings",
    )

    val ALL_ACTIONS = ACTIONS + EXTRA_ACTIONS
}

private object PlayServicesAvailabilityFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    isStatic = true,
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I")
)

// Paisa's Android 14 Credential Manager provider wrapper forces requests to use a system
// credential provider. MicroG is a user-installed credential provider, so clear that flag.
private object NonSystemCredentialProviderFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            smali = "Landroid/credentials/CredentialOption\$Builder;->" +
                "setIsSystemProviderRequired(Z)Landroid/credentials/CredentialOption\$Builder;"
        )
    )
)

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore Support",
    description = "Restores Google Drive backup functionality. Requires Morphe MicroG 8. " +
        "On Android 14+, enable \"Sign in with Google via MicroG\"",
    default = true
) {
    compatibleWith(PAISA_COMPATIBILITY)

    execute {
        if (GmsNames.PERMISSIONS.size != 17) {
            throw PatchException("Unexpected GMS permission table size: ${GmsNames.PERMISSIONS.size}")
        }
        if (GmsNames.ACTIONS.size != 219) {
            throw PatchException("Unexpected upstream GMS action table size: ${GmsNames.ACTIONS.size}")
        }
        if (GmsNames.ALL_ACTIONS.size != 224) {
            throw PatchException("Unexpected GMS action table size: ${GmsNames.ALL_ACTIONS.size}")
        }
        if (GmsNames.AUTHORITIES.size != 7) {
            throw PatchException("Unexpected GMS authority table size: ${GmsNames.AUTHORITIES.size}")
        }

        val availabilityMatches = PlayServicesAvailabilityFingerprint.matchAll()
        if (availabilityMatches.size != 1) {
            throw PatchException(
                "Expected exactly one GMS availability method, found ${availabilityMatches.size}"
            )
        }
        val availabilityMethod = availabilityMatches.single().method

        val credentialProviderMatches = NonSystemCredentialProviderFingerprint.matchAll()
        if (credentialProviderMatches.size != 1) {
            throw PatchException(
                "Expected exactly one system-credential-provider call, found ${credentialProviderMatches.size}"
            )
        }
        val credentialProviderMatch = credentialProviderMatches.single()
        val setSystemProviderCall = credentialProviderMatch.instructionMatches.single()
        val systemProviderFlagRegister = setSystemProviderCall.instruction.registersUsed.getOrNull(1)
            ?: throw PatchException("Unable to find the boolean register of setIsSystemProviderRequired")

        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            val application = root.elements("application").singleOrNull()
                ?: throw PatchException("Paisa manifest must contain exactly one <application> element")

            val queriesElements = root.elements("queries").toList()
            val queries = when (queriesElements.size) {
                0 -> root.insertChild(application.index, "queries")
                1 -> queriesElements.single()
                else -> throw PatchException("Paisa manifest has multiple <queries> elements")
            }

            if (queries.elements("package").none { it.attribute("android:name") == MORPHE_MICROG_PACKAGE }) {
                queries.appendChild("package") {
                    setAttribute("android:name", MORPHE_MICROG_PACKAGE)
                }
            }

            fun upsertMetadata(name: String, value: String) {
                val matches = application.elements("meta-data")
                    .filter { it.attribute("android:name") == name }
                    .toList()

                when (matches.size) {
                    0 -> application.appendChild("meta-data") {
                        setAttribute("android:name", name)
                        setAttribute("android:value", value)
                    }
                    1 -> matches.single().setAttribute("android:value", value)
                    else -> throw PatchException("Paisa manifest has duplicate <meta-data android:name=\"$name\">")
                }
            }

            upsertMetadata("$MORPHE_MICROG_PACKAGE.SPOOFED_PACKAGE_NAME", PAISA_PACKAGE)
            upsertMetadata("$MORPHE_MICROG_PACKAGE.SPOOFED_PACKAGE_SIGNATURE", ORIGINAL_SIGNING_SHA1)
        }

        CRITICAL_REPLACEMENTS.forEach { (from, to) ->
            val count = replaceStrings(string(from) to to)
            if (count == 0) {
                throw PatchException("Required MicroG string was not found: $from")
            }
        }

        val regularReplacements = (GmsNames.PERMISSIONS + GmsNames.ALL_ACTIONS + GmsNames.AUTHORITIES)
            .filterNot { it in CRITICAL_INPUTS }
            .map { name -> string(name) to name.replace("com.google", MORPHE_MICROG_VENDOR) }

        val regularCount = replaceStrings(regularReplacements)
        if (regularCount == 0) {
            throw PatchException("No regular MicroG strings were replaced")
        }

        val contentUriMappings = GmsNames.AUTHORITIES.map { authority ->
            "content://$authority" to "content://${authority.replace("com.google", MORPHE_MICROG_VENDOR)}"
        }
        replaceStrings(string("content://", StringComparisonType.STARTS_WITH)) { _, _, value ->
            contentUriMappings.firstOrNull { (from, _) -> value.startsWith(from) }
                ?.let { (from, to) -> to + value.removePrefix(from) }
        }

        credentialProviderMatch.method.addInstruction(
            setSystemProviderCall.index,
            "const/4 v$systemProviderFlagRegister, 0x0"
        )

        availabilityMethod.returnEarly(0)
    }
}
