package io.github.ayushtnm.microg.core

/**
 * Source fingerprints and expected counts of the supported inputs, the standard microG Services release APKs
 * in [Version].
 *
 * Every value here was read from those APKs. A value that differs between them goes through [since19], [added19] or
 * [removed19]. Nothing is matched loosely: a new release needs its own reviewed differences, never relaxed matching.
 * Targets are built by [Namespace] alone.
 */
internal object Release {
    const val PACKAGE_NAME = "com.google.android.gms"

    /** SHA-256 of the DER encoded certificate of the only signer. */
    const val SIGNER_SHA256 = "9bd06727e62796c0130eb6dab39b73157451582cbd138e86c468acc395d14165"

    const val MIN_SDK = "19"
    const val TARGET_SDK = "29"

    const val APPLICATION_CLASS = "androidx.multidex.MultiDexApplication"

    /** The launcher alias and the activity it targets. */
    const val LAUNCHER_ALIAS = "org.microg.gms.ui.SettingsActivity"
    const val LAUNCHER_TARGET = "org.microg.gms.ui.MainSettingsActivity"

    /** The class that derives the settings authority, and the metadata key it reads the source package from. */
    const val SETTINGS_CONTRACT = "Lorg/microg/gms/settings/SettingsContract;"
    const val SOURCE_PACKAGE_KEY = "org.microg.gms.settings:source-package"

    // Source keys of the owned identities, in manifest order.

    val ACCOUNT_TYPES = frozenList("com.google", "com.google.work")

    /**
     * The prefix that code checks account types against: the default account type and a dot, as in
     * `com.google.work`. Mapped by Namespace.dexTargets, for proven local account-type prefix checks only.
     */
    const val ACCOUNT_TYPE_PREFIX = "com.google."

    const val SUBSCRIBED_FEEDS_AUTHORITY = "subscribedfeeds"

    /** Each provider and its authority, in manifest order. */
    val PROVIDER_AUTHORITIES: Map<String, String> =
        frozenMap(
            listOf(
                "org.microg.gms.gservices.GServicesProvider" to "com.google.android.gsf.gservices",
                "org.microg.gms.settings.GoogleSettingsProvider" to "com.google.settings",
                "org.microg.gms.feeds.SubscribedFeedsProvider" to SUBSCRIBED_FEEDS_AUTHORITY,
                "org.microg.gms.settings.GmsFileProvider" to "com.google.android.gms.fileprovider",
                "org.microg.gms.auth.AccountContentProvider" to "com.google.android.gms.auth.accounts",
                "org.microg.gms.chimera.ServiceProvider" to "com.google.android.gms.chimera",
                "org.microg.gms.fonts.FontsProvider" to "com.google.android.gms.fonts",
                "org.microg.gms.phenotype.ConfigurationProvider" to "com.google.android.gms.phenotype",
                "org.microg.gms.location.network.DatabaseExportFileProvider" to "com.google.android.gms.microg.location.export",
                "org.microg.gms.profile.ProfileProvider" to "com.google.android.gms.microg.profile",
                "org.microg.gms.nearby.exposurenotification.ExposureFileProvider" to "com.google.android.gms.microg.exposure.export",
                "org.microg.gms.settings.SettingsProvider" to "com.google.android.gms.microg.settings",
                "androidx.startup.InitializationProvider" to "com.google.android.gms.androidx-startup",
            ),
        )

    val AUTHORITIES: List<String> = frozenList(*PROVIDER_AUTHORITIES.values.toTypedArray())

    val PERMISSIONS =
        frozenList(
            "com.google.android.providers.gsf.permission.READ_GSERVICES",
            "com.google.android.c2dm.permission.RECEIVE",
            "com.google.android.c2dm.permission.SEND",
            "com.google.android.gtalkservice.permission.GTALK_SERVICE",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.cp",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.local",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.mail",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.writely",
            "com.google.android.gms.permission.ACTIVITY_RECOGNITION",
            "com.google.android.gms.permission.AD_ID",
            "com.google.android.gms.permission.AD_ID_NOTIFICATION",
            "com.google.android.gms.auth.api.phone.permission.SEND",
            "org.microg.gms.STATUS_BROADCAST",
            "org.microg.gms.EXTENDED_ACCESS",
            "org.microg.gms.PROVISION",
            "com.google.android.gms.permission.CAR_SPEED",
            "com.google.android.gms.permission.CAR_FUEL",
            "com.google.android.gms.permission.CAR_MILEAGE",
            "com.google.android.gms.permission.CAR_VENDOR_EXTENSION",
            "com.google.android.gms.locationsharingreporter.periodic.STATUS_UPDATE",
            "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE",
            "com.google.android.gms.nearby.exposurenotification.EXPOSURE_CALLBACK",
            "com.google.android.gms.permission.READ_SETTINGS",
            "com.google.android.gms.permission.WRITE_SETTINGS",
            "com.google.android.gms.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
        )

    val GROUPS = frozenList("com.google.android.gms.permission.CAR_INFORMATION")

    val TREES = frozenList("com.google.android.googleapps.permission.GOOGLE_AUTH")

    val PROCESSES = frozenList("com.google.android.gms.unstable")

    val LIBRARIES = frozenList(PACKAGE_NAME)

    // Source keys that only code uses (see the DEX inventory), mapped by Namespace.dexTargets.

    /** The gservices provider URI and the suffixes the release appends to it. */
    const val GSERVICES_URI = "content://com.google.android.gsf.gservices"
    val GSERVICES_URI_SUFFIXES = frozenList("", "/", "/main", "/override")

    /** Self aliases, mapped only where a reviewed code site proves the self use. */
    val CONDITIONAL_SELF_ALIASES = frozenList("com.google.android.gsf", "org.microg.gms")

    // Component sets of the input, by kind. Input checks compare kinds and class names only.

    val ALIASES: Set<String> =
        frozenSet(
            "com.google.android.gms.app.settings.GoogleSettingsLink",
            "com.google.android.gms.mdm.settings.FindMyDeviceSettingsActivity",
            "com.google.android.gms.pay.main.PayActivity",
            "org.microg.gms.ui.SettingsActivity",
            "org.microg.gms.ui.SettingsActivityLink",
        )

    val ACTIVITIES: Set<String> by
        PerVersion {
            frozenSet(
                "com.google.android.gms.auth.TokenActivity",
                "com.google.android.gms.common.api.GoogleApiActivity",
                "com.google.android.gms.credential.manager.PasswordManagerActivity",
                "com.google.android.gms.family.v2.manage.DeleteMemberActivity",
                "com.google.android.gms.family.v2.manage.FamilyManagementActivity",
                "com.google.android.gms.feedback.FeedbackActivity",
                *added19("com.google.android.gms.fitness.service.FitnessPermissionActivity"),
                "com.google.android.gms.locationsharingreporter.service.settings.LocationShareConfirmActivity",
                "com.google.android.gms.locationsharingreporter.service.settings.LocationSharingSettingsActivity",
                "com.google.android.gms.oss.licenses.OssLicensesActivity",
                "com.google.android.gms.oss.licenses.OssLicensesMenuActivity",
                "com.google.android.gms.wearable.consent.TermsOfServiceActivity",
                "com.google.android.location.settings.LocationHistorySettingsActivity",
                "com.google.mlkit.vision.documentscanner.internal.GmsDocumentScanningDelegateActivity",
                "org.microg.gms.accountaction.AccountActionActivity",
                "org.microg.gms.accountsettings.ui.LoaderActivity",
                "org.microg.gms.accountsettings.ui.MainActivity",
                "org.microg.gms.appinivite.AppInviteActivity",
                "org.microg.gms.auth.AskPackageOverrideActivity",
                "org.microg.gms.auth.AskPermissionActivity",
                "org.microg.gms.auth.consent.ConsentSignInActivity",
                "org.microg.gms.auth.credentials.CredentialPickerActivity",
                "org.microg.gms.auth.credentials.identity.IdentityCredentialChooserActivity",
                "org.microg.gms.auth.credentials.identity.IdentityFidoProxyActivity",
                "org.microg.gms.auth.credentials.provider.PublicKeyProxyActivity",
                "org.microg.gms.auth.credentials.provider.SignInProxyActivity",
                "org.microg.gms.auth.folsom.ui.GenericActivity",
                "org.microg.gms.auth.login.LoginActivity",
                "org.microg.gms.auth.phone.AskPermissionActivity",
                "org.microg.gms.auth.phone.UserConsentPromptActivity",
                "org.microg.gms.auth.signin.AssistedSignInActivity",
                "org.microg.gms.auth.signin.AuthSignInActivity",
                "org.microg.gms.backup.BackupSettingsActivity",
                "org.microg.gms.crossprofile.CrossProfileRequestActivity",
                "org.microg.gms.crossprofile.CrossProfileSendActivity",
                "org.microg.gms.fido.core.ui.AuthenticatorActivity",
                "org.microg.gms.fido.core.ui.hybrid.HybridAuthenticateActivity",
                "org.microg.gms.firebase.auth.ReCaptchaActivity",
                "org.microg.gms.games.GamesSignInActivity",
                "org.microg.gms.games.UpgradeActivity",
                "org.microg.gms.games.ui.GamePlayDataActivity",
                "org.microg.gms.games.ui.InGameUiActivity",
                "org.microg.gms.googlehelp.ui.GoogleHelpRedirectActivity",
                "org.microg.gms.location.manager.AskPermissionActivity",
                "org.microg.gms.location.settings.GoogleLocationSettingsActivity",
                "org.microg.gms.location.settings.LocationSettingsCheckerActivity",
                "org.microg.gms.mlkit.BarcodeScanningActivity",
                "org.microg.gms.nearby.exposurenotification.ui.ExposureNotificationsConfirmActivity",
                "org.microg.gms.nearby.exposurenotification.ui.ExposureNotificationsSettingsActivity",
                "org.microg.gms.pay.PayActivity",
                "org.microg.gms.recaptcha.RecaptchaDeepLinkActivity",
                "org.microg.gms.safetynet.ReCaptchaActivity",
                "org.microg.gms.ui.AskPushPermission",
                "org.microg.gms.ui.GoogleMoreFragment\$AsActivity",
                "org.microg.gms.ui.LocationSettingsActivity",
                "org.microg.gms.ui.MainSettingsActivity",
                "org.microg.gms.ui.PlacePickerActivity",
                "org.microg.gms.ui.SelfCheckFragment\$AsActivity",
                "org.microg.gms.ui.SettingsDashboardActivity",
                "org.microg.gms.ui.UnpackingRedirectActivity",
                "org.microg.gms.wallet.activity.DelegatorActivity",
                "org.microg.gms.wallet.pm.PurchaseManagerActivity",
                "org.microg.mlkit.vision.documentscanner.DocumentScanningActivity",
                "org.microg.tools.AccountPickerActivity",
            )
        }

    val SERVICES: Set<String> =
        frozenSet(
            "androidx.camera.core.impl.MetadataHolderService",
            "androidx.room.MultiInstanceInvalidationService",
            "androidx.work.impl.background.systemalarm.SystemAlarmService",
            "androidx.work.impl.background.systemjob.SystemJobService",
            "androidx.work.impl.foreground.SystemForegroundService",
            "com.google.android.gms.analytics.service.AnalyticsService",
            "com.google.android.gms.auth.GetToken",
            "com.google.android.gms.auth.api.credentials.credman.service.GoogleIdService",
            "com.google.android.gms.auth.api.credentials.credman.service.PasswordAndPasskeyService",
            "com.google.android.gms.auth.api.credentials.credman.service.RemoteService",
            "com.google.android.gms.cast.framework.ReconnectionService",
            "com.google.android.gms.cast.framework.media.MediaNotificationService",
            "com.google.android.gms.cast.media.CastMediaRouteProviderService",
            "com.google.android.gms.fitness.service.config.FitConfigBroker",
            "com.google.android.gms.fitness.service.history.FitHistoryBroker",
            "com.google.android.gms.fitness.service.recording.FitRecordingBroker",
            "com.google.android.gms.fitness.service.sessions.FitSessionsBroker",
            "com.google.android.gms.gcm.http.GoogleHttpService",
            "com.google.android.gms.locationsharingreporter.service.LocationSharingReporterApiService",
            "com.google.android.gms.maps.auth.ApiTokenService",
            "com.google.android.gms.nearby.exposurenotification.WakeUpService",
            "com.google.android.gms.semanticlocation.SemanticLocationService",
            "com.google.android.gms.semanticlocationhistory.SemanticLocationHistoryService",
            "com.google.android.gms.semanticlocationhistory.db.backup.OdlhBackupService",
            "org.microg.gms.DummyService",
            "org.microg.gms.ads.AdRequestService",
            "org.microg.gms.ads.GService",
            "org.microg.gms.ads.identifier.AdvertisingIdService",
            "org.microg.gms.appinivite.AppInviteService",
            "org.microg.gms.appset.AppSetService",
            "org.microg.gms.audit.AuditService",
            "org.microg.gms.auth.WorkAccountAuthenticatorService",
            "org.microg.gms.auth.account.data.AccountDataService",
            "org.microg.gms.auth.appcert.AppCertService",
            "org.microg.gms.auth.blockstore.BlockstoreApiService",
            "org.microg.gms.auth.credentials.CredentialsService",
            "org.microg.gms.auth.credentials.identity.AuthorizationService",
            "org.microg.gms.auth.credentials.identity.IdentitySignInService",
            "org.microg.gms.auth.folsom.KeyRetrievalService",
            "org.microg.gms.auth.gcm.GcmReceiverService",
            "org.microg.gms.auth.loginservice.GoogleLoginService",
            "org.microg.gms.auth.phone.SmsRetrieverService",
            "org.microg.gms.auth.proxy.AuthProxyService",
            "org.microg.gms.auth.signin.AuthSignInService",
            "org.microg.gms.auth.signin.SignInConfigurationService",
            "org.microg.gms.auth.workaccount.WorkAccountService",
            "org.microg.gms.cameralowlight.CameraLowLightService",
            "org.microg.gms.car.CarService",
            "org.microg.gms.cast.CastDeviceControllerService",
            "org.microg.gms.checkin.CheckinService",
            "org.microg.gms.clearcut.BootCountService",
            "org.microg.gms.clearcut.ClearcutLoggerService",
            "org.microg.gms.common.ClientTelemetryService",
            "org.microg.gms.common.GmsCommonService",
            "org.microg.gms.credential.CredentialManagerService",
            "org.microg.gms.drive.api.DriveApiService",
            "org.microg.gms.droidguard.core.DroidGuardService",
            "org.microg.gms.feedback.FeedbackService",
            "org.microg.gms.fido.core.privileged.Fido2PrivilegedService",
            "org.microg.gms.fido.core.regular.Fido2AppService",
            "org.microg.gms.findmydevice.AlarmRingService",
            "org.microg.gms.findmydevice.gcm.GcmReceiverService",
            "org.microg.gms.findmydevice.spot.locationreporting.LocationReportService",
            "org.microg.gms.findmydevice.spot.management.ManagementService",
            "org.microg.gms.firebase.auth.FirebaseAuthService",
            "org.microg.gms.firebase.auth.ReCaptchaOverlayService",
            "org.microg.gms.firebase.dynamiclinks.DynamicLinksService",
            "org.microg.gms.games.GamesConfigurationService",
            "org.microg.gms.games.GamesConnectService",
            "org.microg.gms.games.GamesService",
            "org.microg.gms.gass.GassService",
            "org.microg.gms.gcm.GcmInGmsService",
            "org.microg.gms.gcm.McsService",
            "org.microg.gms.gcm.PushRegisterService",
            "org.microg.gms.gmscompliance.GmsDeviceComplianceService",
            "org.microg.gms.googlehelp.GoogleHelpService",
            "org.microg.gms.home.HomeInteractionService",
            "org.microg.gms.icing.IndexService",
            "org.microg.gms.icing.LightweightIndexService",
            "org.microg.gms.identitycredentials.IdentityCredentialApiService",
            "org.microg.gms.inappreach.InAppReachService",
            "org.microg.gms.languageprofile.LanguageProfileService",
            "org.microg.gms.location.manager.GoogleLocationManagerService",
            "org.microg.gms.location.manager.LocationManagerService",
            "org.microg.gms.location.network.NetworkLocationService",
            "org.microg.gms.location.provider.FusedLocationProviderService",
            "org.microg.gms.location.provider.GeocodeProviderService",
            "org.microg.gms.location.provider.NetworkLocationProviderService",
            "org.microg.gms.location.reporting.ReportingAndroidService",
            "org.microg.gms.mdm.NetworkQualityService",
            "org.microg.gms.measurement.MeasurementService",
            "org.microg.gms.moduleinstall.ModuleInstallService",
            "org.microg.gms.nearby.exposurenotification.AdvertiserService",
            "org.microg.gms.nearby.exposurenotification.CleanupService",
            "org.microg.gms.nearby.exposurenotification.ExposureNotificationService",
            "org.microg.gms.nearby.exposurenotification.NotifyService",
            "org.microg.gms.nearby.exposurenotification.ScannerService",
            "org.microg.gms.oss.licenses.core.OssLicensesService",
            "org.microg.gms.panorama.PanoramaService",
            "org.microg.gms.pay.PayService",
            "org.microg.gms.pay.ThirdPartyPayService",
            "org.microg.gms.people.ContactSyncService",
            "org.microg.gms.people.PeopleService",
            "org.microg.gms.phenotype.PhenotypeService",
            "org.microg.gms.places.GeoDataService",
            "org.microg.gms.places.PlaceDetectionService",
            "org.microg.gms.playlog.PlayLogService",
            "org.microg.gms.potokens.PoTokensService",
            "org.microg.gms.provision.ProvisionService",
            "org.microg.gms.pseudonymous.PseudonymousIdService",
            "org.microg.gms.recaptcha.RecaptchaService",
            "org.microg.gms.reminders.RemindersService",
            "org.microg.gms.safetynet.SafetyNetClientService",
            "org.microg.gms.signin.SignInService",
            "org.microg.gms.tapandpay.TapAndPayService",
            "org.microg.gms.threadnetwork.ThreadNetworkService",
            "org.microg.gms.udc.FacsCacheService",
            "org.microg.gms.ui.AccountLocationSettingsService",
            "org.microg.gms.usagereporting.UsageReportingService",
            "org.microg.gms.wallet.PaymentService",
            "org.microg.gms.wearable.WearableService",
            "org.microg.gms.wearable.location.WearableLocationService",
        )

    val RECEIVERS: Set<String> =
        frozenSet(
            "androidx.profileinstaller.ProfileInstallReceiver",
            "androidx.work.impl.background.systemalarm.ConstraintProxy\$BatteryChargingProxy",
            "androidx.work.impl.background.systemalarm.ConstraintProxy\$BatteryNotLowProxy",
            "androidx.work.impl.background.systemalarm.ConstraintProxy\$NetworkStateProxy",
            "androidx.work.impl.background.systemalarm.ConstraintProxy\$StorageNotLowProxy",
            "androidx.work.impl.background.systemalarm.ConstraintProxyUpdateReceiver",
            "androidx.work.impl.background.systemalarm.RescheduleReceiver",
            "androidx.work.impl.diagnostics.DiagnosticsReceiver",
            "androidx.work.impl.utils.ForceStopRunnable\$BroadcastReceiver",
            "com.google.android.gms.cast.framework.media.MediaIntentReceiver",
            "com.google.android.gms.semanticlocationhistory.db.backup.OdlhBackupReceiver",
            "org.microg.gms.auth.gcm.GcmReceiver",
            "org.microg.gms.checkin.TriggerReceiver",
            "org.microg.gms.common.PersistentTrustedReceiver",
            "org.microg.gms.crossprofile.UserInitReceiver",
            "org.microg.gms.findmydevice.gcm.GcmReceiver",
            "org.microg.gms.gcm.GcmRegistrationReceiver",
            "org.microg.gms.gcm.PushRegisterReceiver",
            "org.microg.gms.gcm.SendReceiver",
            "org.microg.gms.gcm.ServiceInfoReceiver",
            "org.microg.gms.gcm.TriggerReceiver",
            "org.microg.gms.location.ui.ConfigurationRequiredReceiver",
            "org.microg.gms.nearby.exposurenotification.ServiceTrigger",
        )

    val PROVIDERS: Set<String> =
        frozenSet(
            "androidx.startup.InitializationProvider",
            "org.microg.gms.auth.AccountContentProvider",
            "org.microg.gms.chimera.ServiceProvider",
            "org.microg.gms.feeds.SubscribedFeedsProvider",
            "org.microg.gms.fonts.FontsProvider",
            "org.microg.gms.gservices.GServicesProvider",
            "org.microg.gms.location.network.DatabaseExportFileProvider",
            "org.microg.gms.nearby.exposurenotification.ExposureFileProvider",
            "org.microg.gms.phenotype.ConfigurationProvider",
            "org.microg.gms.profile.ProfileProvider",
            "org.microg.gms.settings.GmsFileProvider",
            "org.microg.gms.settings.GoogleSettingsProvider",
            "org.microg.gms.settings.SettingsProvider",
        )

    val EXTERNAL_REQUESTS: Set<String> by
        PerVersion {
            frozenSet(
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "android.permission.ACCESS_ADSERVICES_TOPICS",
                "android.permission.ACCESS_BACKGROUND_LOCATION",
                "android.permission.ACCESS_COARSE_LOCATION",
                "android.permission.ACCESS_FINE_LOCATION",
                "android.permission.ACCESS_NETWORK_STATE",
                "android.permission.ACCESS_WIFI_STATE",
                *added19("android.permission.ACTIVITY_RECOGNITION"),
                "android.permission.AUTHENTICATE_ACCOUNTS",
                "android.permission.BLUETOOTH",
                "android.permission.BLUETOOTH_ADMIN",
                "android.permission.BLUETOOTH_ADVERTISE",
                "android.permission.BLUETOOTH_CONNECT",
                "android.permission.BLUETOOTH_SCAN",
                "android.permission.BODY_SENSORS",
                "android.permission.CAMERA",
                "android.permission.CHANGE_DEVICE_IDLE_TEMP_WHITELIST",
                "android.permission.CHANGE_WIFI_STATE",
                "android.permission.DUMP",
                "android.permission.FAKE_PACKAGE_SIGNATURE",
                "android.permission.FOREGROUND_SERVICE",
                "android.permission.GET_ACCOUNTS",
                "android.permission.INSTALL_LOCATION_PROVIDER",
                "android.permission.INTERACT_ACROSS_PROFILES",
                "android.permission.INTERACT_ACROSS_USERS",
                "android.permission.INTERNET",
                "android.permission.LOCATION_HARDWARE",
                "android.permission.MANAGE_ACCOUNTS",
                "android.permission.MANAGE_USB",
                "android.permission.MODIFY_AUDIO_SETTINGS",
                "android.permission.MODIFY_PHONE_STATE",
                "android.permission.NETWORK_SCAN",
                "android.permission.NFC",
                "android.permission.POST_NOTIFICATIONS",
                "android.permission.PROVIDE_DEFAULT_ENABLED_CREDENTIAL_SERVICE",
                "android.permission.PROVIDE_REMOTE_CREDENTIALS",
                "android.permission.READ_CONTACTS",
                "android.permission.READ_EXTERNAL_STORAGE",
                "android.permission.READ_PHONE_STATE",
                "android.permission.READ_SYNC_SETTINGS",
                "android.permission.READ_SYNC_STATS",
                "android.permission.RECEIVE_BOOT_COMPLETED",
                "android.permission.RECEIVE_SMS",
                "android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS",
                "android.permission.START_ACTIVITIES_FROM_BACKGROUND",
                "android.permission.SYSTEM_ALERT_WINDOW",
                "android.permission.UPDATE_APP_OPS_STATS",
                "android.permission.UPDATE_DEVICE_STATS",
                "android.permission.USE_BIOMETRIC",
                "android.permission.USE_CREDENTIALS",
                "android.permission.USE_FINGERPRINT",
                "android.permission.WAKE_LOCK",
                "android.permission.WATCH_APPOPS",
                "android.permission.WRITE_EXTERNAL_STORAGE",
                "android.permission.WRITE_SYNC_SETTINGS",
            )
        }

    // Resource rows: guards, registrations and preserved values of the input.

    /** The services whose `android:process` is a named process that is not private to the app. */
    const val DROIDGUARD_SERVICE = "org.microg.gms.droidguard.core.DroidGuardService"

    /** Components guarded by an owned permission: (component tag, component, guard attribute, permission). */
    val OWNED_GUARDS =
        frozenRows(
            Guard("service", "org.microg.gms.provision.ProvisionService", "android:permission", "org.microg.gms.PROVISION"),
            Guard(
                "service",
                "com.google.android.gms.nearby.exposurenotification.WakeUpService",
                "android:permission",
                "com.google.android.gms.nearby.exposurenotification.EXPOSURE_CALLBACK",
            ),
            Guard(
                "provider",
                "org.microg.gms.settings.SettingsProvider",
                "android:readPermission",
                "com.google.android.gms.permission.READ_SETTINGS",
            ),
            Guard(
                "provider",
                "org.microg.gms.settings.SettingsProvider",
                "android:writePermission",
                "com.google.android.gms.permission.WRITE_SETTINGS",
            ),
        )

    /** Components guarded by a platform permission, which must keep it and must not resolve it locally. */
    val EXTERNAL_GUARDS =
        frozenRows(
            Guard("provider", "org.microg.gms.feeds.SubscribedFeedsProvider", "android:readPermission", "android.permission.SUBSCRIBED_FEEDS_READ"),
            Guard("provider", "org.microg.gms.feeds.SubscribedFeedsProvider", "android:writePermission", "android.permission.SUBSCRIBED_FEEDS_WRITE"),
            Guard(
                "service",
                "com.google.android.gms.auth.api.credentials.credman.service.PasswordAndPasskeyService",
                "android:permission",
                "android.permission.BIND_CREDENTIAL_PROVIDER_SERVICE",
            ),
            Guard(
                "service",
                "com.google.android.gms.auth.api.credentials.credman.service.RemoteService",
                "android:permission",
                "android.permission.BIND_CREDENTIAL_PROVIDER_SERVICE",
            ),
            Guard(
                "service",
                "com.google.android.gms.auth.api.credentials.credman.service.GoogleIdService",
                "android:permission",
                "android.permission.BIND_CREDENTIAL_PROVIDER_SERVICE",
            ),
            Guard("service", "androidx.work.impl.background.systemjob.SystemJobService", "android:permission", "android.permission.BIND_JOB_SERVICE"),
            Guard("receiver", "androidx.work.impl.diagnostics.DiagnosticsReceiver", "android:permission", "android.permission.DUMP"),
            Guard("receiver", "androidx.profileinstaller.ProfileInstallReceiver", "android:permission", "android.permission.DUMP"),
        )

    /** Declared permissions and the group each one references. */
    val OWNED_GROUP_REFERENCES =
        frozenMap(
            listOf(
                "com.google.android.gms.permission.CAR_FUEL" to "com.google.android.gms.permission.CAR_INFORMATION",
                "com.google.android.gms.permission.CAR_MILEAGE" to "com.google.android.gms.permission.CAR_INFORMATION",
                "com.google.android.gms.permission.CAR_VENDOR_EXTENSION" to "com.google.android.gms.permission.CAR_INFORMATION",
            ),
        )

    val PLATFORM_GROUP_REFERENCES =
        frozenMap(
            listOf(
                "com.google.android.c2dm.permission.RECEIVE" to "android.permission-group.NETWORK",
                "com.google.android.c2dm.permission.SEND" to "android.permission-group.NETWORK",
                "com.google.android.gtalkservice.permission.GTALK_SERVICE" to "android.permission-group.MESSAGES",
                "com.google.android.gms.permission.CAR_SPEED" to "android.permission-group.LOCATION",
            ),
        )

    /** Requests of owned permissions, in manifest order. */
    val OWNED_REQUESTS by
        PerVersion {
            frozenList(
                "com.google.android.gms.locationsharingreporter.periodic.STATUS_UPDATE",
                "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE",
                "com.google.android.c2dm.permission.RECEIVE",
                "com.google.android.c2dm.permission.SEND",
                "com.google.android.gtalkservice.permission.GTALK_SERVICE",
                "com.google.android.gms.auth.api.phone.permission.SEND",
                "org.microg.gms.STATUS_BROADCAST",
                *added19("com.google.android.gms.permission.ACTIVITY_RECOGNITION"),
                "com.google.android.gms.nearby.exposurenotification.EXPOSURE_CALLBACK",
                "com.google.android.gms.permission.AD_ID",
                "com.google.android.gms.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
            )
        }

    /**
     * Account registrations: (service, metadata name, logical XML resource, root element, account type).
     * The XML files are found through the resource table, as the release shortens their paths.
     */
    val REGISTRATIONS =
        frozenRows(
            Registration(
                "org.microg.gms.auth.loginservice.GoogleLoginService",
                "android.accounts.AccountAuthenticator",
                "authenticator",
                "account-authenticator",
                "com.google",
            ),
            Registration(
                "org.microg.gms.auth.WorkAccountAuthenticatorService",
                "android.accounts.AccountAuthenticator",
                "auth_work_authenticator",
                "account-authenticator",
                "com.google.work",
            ),
            Registration(
                "org.microg.gms.people.ContactSyncService",
                "android.content.SyncAdapter",
                "contact_syncadapter",
                "sync-adapter",
                "com.google",
            ),
        )

    /** The sync adapter syncs the platform contacts provider, which stays. */
    const val CONTACTS_AUTHORITY = "com.android.contacts"

    // Settings click-path targets (ruling resources-4): preference intents whose target package is the app.

    /** The string resource that holds the application ID, `@string/package_id` (0x7f12027a). */
    const val PACKAGE_ID = "package_id"

    /** The values file of the only configuration that declares [PACKAGE_ID]: the default one. */
    const val PACKAGE_ID_VALUES = "res/values/strings.xml"

    /** A target package that refers to [PACKAGE_ID], as the decoded XML spells it. */
    const val PACKAGE_ID_REFERENCE = "@string/$PACKAGE_ID"

    /**
     * The array resource `array/signature_want_fake` (0x7f03000a): the spoofing allowlist of the fake-signature
     * module, unread in this release. It names the stock identity and is kept, never written (Decision 3).
     */
    const val SIGNATURE_WANT_FAKE = "signature_want_fake"

    /** The values file of the only configuration that declares [SIGNATURE_WANT_FAKE]: the default one. */
    const val SIGNATURE_WANT_FAKE_VALUES = "res/values/arrays.xml"

    /**
     * The kept item of [SIGNATURE_WANT_FAKE]: its first item (map name 0x01000001), the stock package. The
     * decoded values file lists the items in map-name order.
     */
    const val SIGNATURE_WANT_FAKE_ITEM = PACKAGE_NAME

    /**
     * The preference intents that open a component of the app: logical XML resource, tag path, discriminator
     * attribute and value, and the target package. Only preferences_accounts names the package literally;
     * the others refer to [PACKAGE_ID] and follow the table. The table item of [SIGNATURE_WANT_FAKE] also
     * holds `com.google.android.gms` and is kept.
     */
    val CLICK_PATHS =
        frozenRows(
            ClickPath(
                "preferences_start",
                "PreferenceScreen/PreferenceCategory/Preference/intent",
                "android:targetClass",
                "org.microg.gms.ui.SelfCheckFragment\$AsActivity",
                PACKAGE_ID_REFERENCE,
            ),
            ClickPath(
                "preferences_start",
                "PreferenceScreen/PreferenceCategory/Preference/intent",
                "android:targetClass",
                "org.microg.gms.ui.GoogleMoreFragment\$AsActivity",
                PACKAGE_ID_REFERENCE,
            ),
            ClickPath(
                "preferences_auth",
                "PreferenceScreen/PreferenceScreen/intent",
                "android:action",
                "com.google.android.gms.accountsettings.SECURITY_SETTINGS",
                PACKAGE_ID_REFERENCE,
            ),
            ClickPath(
                "preferences_auth",
                "PreferenceScreen/PreferenceScreen/intent",
                "android:action",
                "com.google.android.gms.accountsettings.PRIVACY_SETTINGS",
                PACKAGE_ID_REFERENCE,
            ),
            ClickPath(
                "preferences_auth",
                "PreferenceScreen/PreferenceScreen/intent",
                "android:action",
                "com.google.android.gms.accountsettings.ACCOUNT_PREFERENCES_SETTINGS",
                PACKAGE_ID_REFERENCE,
            ),
            ClickPath(
                "preferences_accounts",
                "PreferenceScreen/PreferenceCategory/Preference/intent",
                "android:targetClass",
                "org.microg.gms.auth.login.LoginActivity",
                PACKAGE_NAME,
            ),
        )

    /** The click-path resources that are only read: their references follow the table. */
    val READ_ONLY_CLICK_PATH_RESOURCES = frozenList("preferences_start", "preferences_auth")

    /** The attributes every occurrence of which, in a click-path resource, is a click-path row. */
    val CLICK_PATH_ATTRIBUTES = frozenList("android:targetPackage", "android:targetClass", "android:action")

    /** The click-path intents: two in preferences_start, three in preferences_auth, one in preferences_accounts. */
    const val CLICK_PATH_ROW_COUNT = 6

    const val TASK_AFFINITY = "org.microg.gms.settings"

    /** The components with [TASK_AFFINITY]: (tag, component). */
    val TASK_AFFINITY_COMPONENTS =
        frozenRows(
            "activity" to "com.google.android.gms.locationsharingreporter.service.settings.LocationSharingSettingsActivity",
            "activity" to "org.microg.gms.ui.MainSettingsActivity",
            "activity" to "org.microg.gms.ui.SettingsDashboardActivity",
            "activity" to "org.microg.gms.ui.GoogleMoreFragment\$AsActivity",
            "activity" to "org.microg.gms.ui.SelfCheckFragment\$AsActivity",
            "activity" to "org.microg.gms.accountsettings.ui.MainActivity",
            "activity" to "org.microg.gms.ui.LocationSettingsActivity",
            "activity-alias" to "com.google.android.gms.mdm.settings.FindMyDeviceSettingsActivity",
            "activity-alias" to "com.google.android.gms.app.settings.GoogleSettingsLink",
            "activity-alias" to "org.microg.gms.ui.SettingsActivityLink",
            "activity-alias" to LAUNCHER_ALIAS,
        )

    /** The components with an empty task affinity: (tag, component). */
    val EMPTY_TASK_AFFINITY_COMPONENTS = frozenRows("activity" to "org.microg.gms.recaptcha.RecaptchaDeepLinkActivity")

    /** Every component with a process private to the app, which stays: (tag, component, process). */
    val PRIVATE_PROCESS_COMPONENTS =
        frozenRows(
            ComponentValue("activity", "org.microg.gms.ui.PlacePickerActivity", ":ui"),
            ComponentValue("activity", "com.google.android.gms.locationsharingreporter.service.settings.LocationSharingSettingsActivity", ":ui"),
            ComponentValue("activity", "com.google.android.gms.locationsharingreporter.service.settings.LocationShareConfirmActivity", ":ui"),
            ComponentValue("service", "org.microg.gms.gcm.PushRegisterService", ":persistent"),
            ComponentValue("receiver", "org.microg.gms.gcm.PushRegisterReceiver", ":persistent"),
            ComponentValue("service", "org.microg.gms.gcm.McsService", ":persistent"),
            ComponentValue("service", "org.microg.gms.gcm.GcmInGmsService", ":persistent"),
            ComponentValue("receiver", "org.microg.gms.gcm.GcmRegistrationReceiver", ":persistent"),
            ComponentValue("receiver", "org.microg.gms.gcm.SendReceiver", ":persistent"),
            ComponentValue("receiver", "org.microg.gms.gcm.ServiceInfoReceiver", ":persistent"),
            ComponentValue("receiver", "org.microg.gms.gcm.TriggerReceiver", ":persistent"),
            ComponentValue("activity", "com.google.android.gms.wearable.consent.TermsOfServiceActivity", ":ui"),
            ComponentValue("activity", "org.microg.tools.AccountPickerActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.auth.login.LoginActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.auth.AskPermissionActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.auth.AskPackageOverrideActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.ui.UnpackingRedirectActivity", ":ui"),
            ComponentValue("activity", "com.google.android.gms.auth.TokenActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.auth.credentials.CredentialPickerActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.auth.signin.AuthSignInActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.auth.folsom.ui.GenericActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.auth.credentials.identity.IdentityFidoProxyActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.auth.credentials.identity.IdentityCredentialChooserActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.auth.signin.AssistedSignInActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.auth.consent.ConsentSignInActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.auth.credentials.provider.PublicKeyProxyActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.auth.credentials.provider.SignInProxyActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.games.ui.GamePlayDataActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.games.ui.InGameUiActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.games.GamesSignInActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.games.UpgradeActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.ui.MainSettingsActivity", ":ui"),
            ComponentValue("activity-alias", "com.google.android.gms.mdm.settings.FindMyDeviceSettingsActivity", ":ui"),
            ComponentValue("activity-alias", "com.google.android.gms.app.settings.GoogleSettingsLink", ":ui"),
            ComponentValue("activity-alias", "org.microg.gms.ui.SettingsActivityLink", ":ui"),
            ComponentValue("activity-alias", "org.microg.gms.ui.SettingsActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.ui.SettingsDashboardActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.ui.AskPushPermission", ":ui"),
            ComponentValue("activity", "org.microg.gms.ui.GoogleMoreFragment\$AsActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.ui.SelfCheckFragment\$AsActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.accountsettings.ui.MainActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.accountsettings.ui.LoaderActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.ui.LocationSettingsActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.wallet.pm.PurchaseManagerActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.wallet.activity.DelegatorActivity", ":ui"),
            ComponentValue("activity", "com.google.android.gms.family.v2.manage.FamilyManagementActivity", ":ui"),
            ComponentValue("activity", "com.google.android.gms.family.v2.manage.DeleteMemberActivity", ":ui"),
            ComponentValue("activity", "com.google.android.gms.credential.manager.PasswordManagerActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.mlkit.BarcodeScanningActivity", ":ui"),
            ComponentValue("activity", "org.microg.mlkit.vision.documentscanner.DocumentScanningActivity", ":ui"),
            ComponentValue("service", "org.microg.gms.findmydevice.gcm.GcmReceiverService", ":persistent"),
            ComponentValue("receiver", "org.microg.gms.findmydevice.gcm.GcmReceiver", ":persistent"),
            ComponentValue("service", "org.microg.gms.auth.gcm.GcmReceiverService", ":persistent"),
            ComponentValue("receiver", "org.microg.gms.auth.gcm.GcmReceiver", ":persistent"),
            ComponentValue("activity", "org.microg.gms.firebase.auth.ReCaptchaActivity", ":ui"),
            ComponentValue("service", "org.microg.gms.firebase.auth.ReCaptchaOverlayService", ":ui"),
            ComponentValue("activity", "org.microg.gms.appinivite.AppInviteActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.auth.phone.UserConsentPromptActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.auth.phone.AskPermissionActivity", ":ui"),
            ComponentValue("service", "org.microg.gms.recaptcha.RecaptchaService", ":ui"),
            ComponentValue("activity", "org.microg.gms.safetynet.ReCaptchaActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.fido.core.ui.AuthenticatorActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.fido.core.ui.hybrid.HybridAuthenticateActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.location.settings.LocationSettingsCheckerActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.location.settings.GoogleLocationSettingsActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.location.manager.AskPermissionActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.pay.PayActivity", ":ui"),
            ComponentValue("activity-alias", "com.google.android.gms.pay.main.PayActivity", ":ui"),
            ComponentValue("service", "org.microg.gms.nearby.exposurenotification.ScannerService", ":persistent"),
            ComponentValue("service", "org.microg.gms.nearby.exposurenotification.AdvertiserService", ":persistent"),
            ComponentValue("service", "org.microg.gms.nearby.exposurenotification.CleanupService", ":persistent"),
            ComponentValue("service", "org.microg.gms.nearby.exposurenotification.NotifyService", ":persistent"),
            ComponentValue("service", "org.microg.gms.nearby.exposurenotification.ExposureNotificationService", ":persistent"),
            ComponentValue("receiver", "org.microg.gms.nearby.exposurenotification.ServiceTrigger", ":persistent"),
            ComponentValue("activity", "org.microg.gms.nearby.exposurenotification.ui.ExposureNotificationsConfirmActivity", ":ui"),
            ComponentValue("activity", "org.microg.gms.nearby.exposurenotification.ui.ExposureNotificationsSettingsActivity", ":ui"),
        )

    /**
     * The attributes every occurrence of which, on any element of the manifest or of an account
     * registration XML resource, is a resource row: any other occurrence, or a missing one, fails.
     */
    val INVENTORIED_ATTRIBUTES =
        frozenList(
            "package",
            "android:process",
            "android:permission",
            "android:readPermission",
            "android:writePermission",
            "android:permissionGroup",
            "android:authorities",
            "android:taskAffinity",
            "android:allowBackup",
            "android:minSdkVersion",
            "android:targetSdkVersion",
            "android:accountType",
            "android:contentAuthority",
        )

    /**
     * The elements every `android:name` of which is a resource row: declarations, requests and libraries.
     * Android reads `uses-permission-sdk-m` as `uses-permission-sdk-23`; the input has neither.
     */
    val INVENTORIED_NAME_TAGS =
        frozenList(
            "library",
            "permission",
            "permission-group",
            "permission-tree",
            "uses-permission",
            "uses-permission-sdk-23",
            "uses-permission-sdk-m",
        )

    /** Stays private to the app: remote callers cannot reach it. */
    const val PACKAGE_OVERRIDE_ACTIVITY = "org.microg.gms.auth.AskPackageOverrideActivity"

    /**
     * The number of elements of the manifest at each tag path from the root, for every element of the input
     * ([MANIFEST_ELEMENT_COUNT] in all). Any other path, or another count, fails.
     */
    val ELEMENT_TOTALS by
        PerVersion {
            frozenCounts(
                "manifest" to 1,
                "manifest/application" to 1,
                "manifest/application/activity" to ACTIVITY_COUNT,
                "manifest/application/activity-alias" to ALIAS_COUNT,
                "manifest/application/activity-alias/intent-filter" to 3,
                "manifest/application/activity-alias/intent-filter/action" to 4,
                "manifest/application/activity-alias/intent-filter/category" to 2,
                "manifest/application/activity-alias/meta-data" to 3,
                "manifest/application/activity/intent-filter" to 39,
                "manifest/application/activity/intent-filter/action" to 56,
                "manifest/application/activity/intent-filter/category" to 42,
                "manifest/application/activity/intent-filter/data" to 13,
                "manifest/application/library" to 1,
                "manifest/application/meta-data" to 384,
                "manifest/application/provider" to PROVIDER_COUNT,
                "manifest/application/provider/meta-data" to 8,
                "manifest/application/receiver" to RECEIVER_COUNT,
                "manifest/application/receiver/intent-filter" to 26,
                "manifest/application/receiver/intent-filter/action" to 50,
                "manifest/application/receiver/intent-filter/category" to 1,
                "manifest/application/receiver/intent-filter/data" to 3,
                "manifest/application/service" to SERVICE_COUNT,
                "manifest/application/service/intent-filter" to 97,
                "manifest/application/service/intent-filter/action" to 241,
                "manifest/application/service/intent-filter/category" to 27,
                "manifest/application/service/intent-filter/data" to 1,
                "manifest/application/service/meta-data" to 12,
                "manifest/application/uses-library" to 4,
                "manifest/permission" to PERMISSION_COUNT,
                "manifest/permission-group" to 1,
                "manifest/permission-tree" to 1,
                "manifest/queries" to 1,
                "manifest/queries/intent" to 5,
                "manifest/queries/intent/action" to 5,
                "manifest/queries/intent/category" to 1,
                "manifest/queries/intent/data" to 4,
                "manifest/queries/package" to 2,
                "manifest/uses-feature" to 5,
                "manifest/uses-permission" to REQUEST_COUNT,
                "manifest/uses-permission-sdk-23" to 0,
                "manifest/uses-permission-sdk-m" to 0,
                "manifest/uses-sdk" to 1,
            )
        }

    /**
     * The number of elements of each account registration and click-path XML resource at each tag path from
     * the root, by `<logical name>|<tag path>`: a registration has its root element alone.
     */
    val XML_ELEMENT_TOTALS =
        frozenCounts(
            "auth_work_authenticator|account-authenticator" to 1,
            "authenticator|account-authenticator" to 1,
            "contact_syncadapter|sync-adapter" to 1,
            "preferences_accounts|PreferenceScreen" to 1,
            "preferences_accounts|PreferenceScreen/PreferenceCategory" to 2,
            "preferences_accounts|PreferenceScreen/PreferenceCategory/Preference" to 2,
            "preferences_accounts|PreferenceScreen/PreferenceCategory/Preference/intent" to 1,
            "preferences_accounts|PreferenceScreen/PreferenceCategory/SwitchPreferenceCompat" to 6,
            "preferences_auth|PreferenceScreen" to 1,
            "preferences_auth|PreferenceScreen/PreferenceScreen" to 3,
            "preferences_auth|PreferenceScreen/PreferenceScreen/intent" to 3,
            "preferences_start|PreferenceScreen" to 1,
            "preferences_start|PreferenceScreen/PreferenceCategory" to 4,
            "preferences_start|PreferenceScreen/PreferenceCategory/Preference" to 10,
            "preferences_start|PreferenceScreen/PreferenceCategory/Preference/intent" to 2,
        )

    /** The element totals by tag path of the account registration or click-path XML resource [resource]. */
    fun xmlElementTotals(resource: String): Map<String, Int> = XML_ELEMENT_TOTALS
        .filterKeys { it.startsWith("$resource|") }
        .mapKeys { it.key.removePrefix("$resource|") }

    /**
     * Values naming `com.google` or `org.microg` that remain after isolation, by element and attribute:
     * component and class names, intent actions, metadata, queried packages and task affinities.
     * Any other remaining value fails.
     */
    val RESIDUAL_NAMES by
        PerVersion {
            frozenCounts(
                "action@android:name" to 291,
                "activity@android:name" to ACTIVITY_COUNT,
                "activity@android:taskAffinity" to 7,
                "activity-alias@android:name" to 6,
                "activity-alias@android:targetActivity" to 6,
                "activity-alias@android:taskAffinity" to 4,
                "meta-data@android:name" to 4,
                "meta-data@android:value" to 1,
                "package@android:name" to 2,
                "provider@android:name" to 12,
                "receiver@android:name" to 14,
                "service@android:name" to 117,
            )
        }

    /**
     * Every remaining value of [RESIDUAL_NAMES], one row per occurrence: category, owning component (the
     * element itself for a component, else the enclosing one, empty outside components) and value. A
     * substituted or moved value fails even when the category totals match.
     */
    val RESIDUAL_ROWS: List<Residual> by
        PerVersion {
            frozenRows(
                Residual("action@android:name", "com.google.android.gms.analytics.service.AnalyticsService", "com.google.android.gms.analytics.service.START"),
                Residual("action@android:name", "com.google.android.gms.family.v2.manage.DeleteMemberActivity", "com.google.android.gms.family.v2.DELETE_MEMBER"),
                Residual("action@android:name", "com.google.android.gms.family.v2.manage.FamilyManagementActivity", "com.google.android.gms.family.v2.MANAGE"),
                Residual("action@android:name", "com.google.android.gms.fitness.service.config.FitConfigBroker", "com.google.android.gms.fitness.ConfigApi"),
                Residual("action@android:name", "com.google.android.gms.fitness.service.history.FitHistoryBroker", "com.google.android.gms.fitness.HistoryApi"),
                Residual("action@android:name", "com.google.android.gms.fitness.service.recording.FitRecordingBroker", "com.google.android.gms.fitness.RecordingApi"),
                Residual("action@android:name", "com.google.android.gms.fitness.service.sessions.FitSessionsBroker", "com.google.android.gms.fitness.SessionsApi"),
                Residual("action@android:name", "com.google.android.gms.locationsharingreporter.service.LocationSharingReporterApiService", "com.google.android.gms.locationsharingreporter.service.START"),
                Residual("action@android:name", "com.google.android.gms.pay.main.PayActivity", "com.google.android.gms.pay.PAY"),
                Residual("action@android:name", "com.google.android.gms.pay.main.PayActivity", "com.google.android.gms.pay.PAY_OPTIONAL"),
                Residual("action@android:name", "com.google.android.gms.semanticlocation.SemanticLocationService", "com.google.android.gms.semanticlocation.service.START_ODLH"),
                Residual("action@android:name", "com.google.android.gms.semanticlocationhistory.SemanticLocationHistoryService", "com.google.android.gms.semanticlocationhistory.service.START"),
                Residual("action@android:name", "com.google.android.gms.wearable.consent.TermsOfServiceActivity", "com.google.android.gms.wearable.TOS"),
                Residual("action@android:name", "com.google.android.location.settings.LocationHistorySettingsActivity", "com.google.android.gms.location.settings.LOCATION_HISTORY"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.contextmanager.service.ContextManagerService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.accounts.ACCOUNT_SERVICE"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.ads.identifier.service.EVENT_ATTESTATION"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.ads.service.CACHE"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.ads.service.CONSENT_LOOKUP"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.ads.service.HTTP"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.appstate.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.appusage.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.asterism.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.audiomodem.service.AudioModemService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.auth.account.authapi.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.auth.account.authenticator.auto.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.auth.account.authenticator.chromeos.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.auth.account.authenticator.tv.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.auth.api.identity.service.credentialsaving.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.auth.api.phone.service.InternalService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.auth.api.signin.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.auth.config.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.auth.cryptauth.cryptauthservice.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.auth.proximity.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.auth.proximity.devicesyncservice.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.auth.proximity.securechannelservice.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.auth.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.backup.G1_BACKUP"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.backup.G1_RESTORE"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.backup.GMS_MODULE_RESTORE"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.beacon.internal.IBleService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.carrierauth.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.cast.firstparty.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.cast.remote_display.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.cast_mirroring.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.chromesync.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.common.download.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.config.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.constellation.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.deviceconnection.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.enterprise.loader.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.facs.internal.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.fido.credentialstore.internal_service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.fido.fido2.regular.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.fido.fido2.zeroparty.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.fido.sourcedevice.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.fido.targetdevice.internal_service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.fido.u2f.privileged.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.fido.u2f.thirdparty.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.fido.u2f.zeroparty.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.fitness.BleApi"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.fitness.GoalsApi"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.fitness.GoogleFitnessService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.fitness.InternalApi"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.fitness.SensorsApi"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.fonts.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.freighter.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.googlehelp.service.GoogleHelpService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.growth.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.herrevad.services.LightweightNetworkQualityAndroidService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.identity.service.BIND"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.instantapps.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.kids.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.learning.internal.dynamitesupport.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.learning.intservice.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.learning.predictor.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.learning.trainer.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.learning.training.background.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.locationsharing.api.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.locationsharingreporter.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.lockbox.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.matchstick.lighter.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.mdm.services.DeviceManagerApiService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.mdns.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.nearby.bootstrap.service.NearbyBootstrapService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.nearby.connection.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.nearby.fastpair.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.nearby.messages.service.NearbyMessagesService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.nearby.sharing.START_SERVICE"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.nearby.sharing.service.NearbySharingService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.notifications.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.ocr.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.ocr.service.internal.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.payse.service.BIND"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.people.contactssync.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.photos.autobackup.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.plus.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.plus.service.default.INTENT"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.plus.service.image.INTENT"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.plus.service.internal.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.rcs.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.romanesco.MODULE_BACKUP_AGENT"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.romanesco.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.scheduler.ACTION_PROXY_SCHEDULE"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.search.service.SEARCH_AUTH_START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.sesame.service.BIND"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.setup.auth.SecondDeviceAuth.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.smartdevice.d2d.SourceDeviceService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.smartdevice.d2d.TargetDeviceService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.smartdevice.directtransfer.SourceDirectTransferService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.smartdevice.directtransfer.TargetDirectTransferService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.smartdevice.postsetup.PostSetupService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.smartdevice.setup.accounts.AccountsService.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.smartdevice.wifi.START_WIFI_HELPER_SERVICE"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.social.location.activity.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.speech.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.statementservice.EXECUTE"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.stats.ACTION_UPLOAD_DROPBOX_ENTRIES"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.telephonyspam.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.testsupport.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.thunderbird.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.trustagent.BridgeApi.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.trustagent.StateApi.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.trustagent.trustlet.trustletmanagerservice.BIND"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.trustlet.bluetooth.service.BIND"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.trustlet.connectionlessble.service.BIND"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.trustlet.face.service.BIND"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.trustlet.nfc.service.BIND"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.trustlet.onbody.service.BIND"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.trustlet.place.service.BIND"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.trustlet.voiceunlock.service.BIND"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.udc.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.update.START_API_SERVICE"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.update.START_SERVICE"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.update.START_SINGLE_USER_API_SERVICE"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.update.START_TV_API_SERVICE"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.userlocation.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.vehicle.cabin.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.vehicle.climate.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.vehicle.info.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.walletp2p.service.firstparty.BIND"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.walletp2p.service.zeroparty.BIND"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.wearable.BIND"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.wearable.BIND_LISTENER"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.wearable.DATA_CHANGED"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.gms.wearable.NODE_CHANGED"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.mdd.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.mdh.service.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.mdh.service.listener.START"),
                Residual("action@android:name", "org.microg.gms.DummyService", "com.google.android.mobstore.service.START"),
                Residual("action@android:name", "org.microg.gms.accountsettings.ui.LoaderActivity", "com.google.android.gms.accountsettings.action.BROWSE_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.accountsettings.ui.LoaderActivity", "com.google.android.gms.accountsettings.action.VIEW_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.accountsettings.ui.MainActivity", "com.google.android.gms.accountsettings.ACCOUNT_PREFERENCES_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.accountsettings.ui.MainActivity", "com.google.android.gms.accountsettings.MY_ACCOUNT"),
                Residual("action@android:name", "org.microg.gms.accountsettings.ui.MainActivity", "com.google.android.gms.accountsettings.PRIVACY_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.accountsettings.ui.MainActivity", "com.google.android.gms.accountsettings.SECURITY_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.ads.AdRequestService", "com.google.android.gms.ads.service.START"),
                Residual("action@android:name", "org.microg.gms.ads.GService", "com.google.android.gms.ads.gservice.START"),
                Residual("action@android:name", "org.microg.gms.ads.identifier.AdvertisingIdService", "com.google.android.gms.ads.identifier.service.START"),
                Residual("action@android:name", "org.microg.gms.appinivite.AppInviteActivity", "com.google.firebase.dynamiclinks.VIEW_DYNAMIC_LINK"),
                Residual("action@android:name", "org.microg.gms.appinivite.AppInviteService", "com.google.android.gms.appinvite.service.START"),
                Residual("action@android:name", "org.microg.gms.appset.AppSetService", "com.google.android.gms.appset.service.START"),
                Residual("action@android:name", "org.microg.gms.audit.AuditService", "com.google.android.gms.audit.service.START"),
                Residual("action@android:name", "org.microg.gms.auth.account.data.AccountDataService", "com.google.android.gms.auth.account.data.service.START"),
                Residual("action@android:name", "org.microg.gms.auth.appcert.AppCertService", "com.google.android.gms.auth.be.appcert.AppCertService"),
                Residual("action@android:name", "org.microg.gms.auth.blockstore.BlockstoreApiService", "com.google.android.gms.auth.blockstore.service.START"),
                Residual("action@android:name", "org.microg.gms.auth.credentials.CredentialPickerActivity", "com.google.android.gms.auth.api.credentials.PICKER"),
                Residual("action@android:name", "org.microg.gms.auth.credentials.CredentialsService", "com.google.android.gms.auth.api.credentials.service.START"),
                Residual("action@android:name", "org.microg.gms.auth.credentials.identity.AuthorizationService", "com.google.android.gms.auth.api.identity.service.authorization.START"),
                Residual("action@android:name", "org.microg.gms.auth.credentials.identity.IdentitySignInService", "com.google.android.gms.auth.api.identity.service.signin.START"),
                Residual("action@android:name", "org.microg.gms.auth.credentials.provider.SignInProxyActivity", "org.microg.gms.auth.credentials.GOOGLE_ID_PROXY_INTENT"),
                Residual("action@android:name", "org.microg.gms.auth.folsom.KeyRetrievalService", "com.google.android.gms.auth.key.retrieval.service.START"),
                Residual("action@android:name", "org.microg.gms.auth.gcm.GcmReceiver", "org.microg.gms.gcm.MESSAGE_RECEIVE"),
                Residual("action@android:name", "org.microg.gms.auth.gcm.GcmReceiver", "org.microg.gms.gcm.NOTIFY_COMPLETE"),
                Residual("action@android:name", "org.microg.gms.auth.login.LoginActivity", "com.google.android.gms.auth.login.LOGIN"),
                Residual("action@android:name", "org.microg.gms.auth.phone.SmsRetrieverService", "com.google.android.gms.auth.api.phone.service.SmsRetrieverApiService.START"),
                Residual("action@android:name", "org.microg.gms.auth.proxy.AuthProxyService", "com.google.android.gms.auth.service.START"),
                Residual("action@android:name", "org.microg.gms.auth.signin.AssistedSignInActivity", "com.google.android.gms.auth.api.credentials.ASSISTED_SIGNIN"),
                Residual("action@android:name", "org.microg.gms.auth.signin.AuthSignInActivity", "com.google.android.gms.auth.GOOGLE_SIGN_IN"),
                Residual("action@android:name", "org.microg.gms.auth.signin.AuthSignInService", "com.google.android.gms.auth.api.signin.service.START"),
                Residual("action@android:name", "org.microg.gms.auth.workaccount.WorkAccountService", "com.google.android.gms.auth.account.workaccount.START"),
                Residual("action@android:name", "org.microg.gms.backup.BackupSettingsActivity", "com.google.android.gms.backup.ACTION_BACKUP_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.cameralowlight.CameraLowLightService", "com.google.android.gms.camera_low_light.service.START"),
                Residual("action@android:name", "org.microg.gms.car.CarService", "com.google.android.gms.car.service.START"),
                Residual("action@android:name", "org.microg.gms.cast.CastDeviceControllerService", "com.google.android.gms.cast.service.BIND_CAST_DEVICE_CONTROLLER_SERVICE"),
                Residual("action@android:name", "org.microg.gms.checkin.CheckinService", "com.google.android.gms.checkin.BIND_TO_SERVICE"),
                Residual("action@android:name", "org.microg.gms.checkin.TriggerReceiver", "com.google.android.c2dm.intent.RECEIVE"),
                Residual("action@android:name", "org.microg.gms.clearcut.BootCountService", "com.google.android.gms.clearcut.bootcount.service.START"),
                Residual("action@android:name", "org.microg.gms.clearcut.ClearcutLoggerService", "com.google.android.gms.clearcut.service.START"),
                Residual("action@android:name", "org.microg.gms.common.ClientTelemetryService", "com.google.android.gms.common.telemetry.service.START"),
                Residual("action@android:name", "org.microg.gms.common.GmsCommonService", "com.google.android.gms.common.service.START"),
                Residual("action@android:name", "org.microg.gms.credential.CredentialManagerService", "com.google.android.gms.credential.manager.service.firstparty.START"),
                Residual("action@android:name", "org.microg.gms.drive.api.DriveApiService", "com.google.android.gms.drive.ApiService.RESET_AFTER_BOOT"),
                Residual("action@android:name", "org.microg.gms.drive.api.DriveApiService", "com.google.android.gms.drive.ApiService.START"),
                Residual("action@android:name", "org.microg.gms.drive.api.DriveApiService", "com.google.android.gms.drive.ApiService.STOP"),
                Residual("action@android:name", "org.microg.gms.droidguard.core.DroidGuardService", "com.google.android.gms.droidguard.service.INIT"),
                Residual("action@android:name", "org.microg.gms.droidguard.core.DroidGuardService", "com.google.android.gms.droidguard.service.PING"),
                Residual("action@android:name", "org.microg.gms.droidguard.core.DroidGuardService", "com.google.android.gms.droidguard.service.START"),
                Residual("action@android:name", "org.microg.gms.feedback.FeedbackService", "com.google.android.gms.feedback.internal.IFeedbackService"),
                Residual("action@android:name", "org.microg.gms.fido.core.privileged.Fido2PrivilegedService", "com.google.android.gms.fido.fido2.privileged.START"),
                Residual("action@android:name", "org.microg.gms.fido.core.regular.Fido2AppService", "com.google.android.gms.fido.fido2.regular.START"),
                Residual("action@android:name", "org.microg.gms.fido.core.ui.AuthenticatorActivity", "org.microg.gms.fido.AUTHENTICATE"),
                Residual("action@android:name", "org.microg.gms.findmydevice.gcm.GcmReceiver", "org.microg.gms.gcm.MESSAGE_RECEIVE"),
                Residual("action@android:name", "org.microg.gms.findmydevice.spot.locationreporting.LocationReportService", "com.google.android.gms.findmydevice.spot.service.locationreport.START"),
                Residual("action@android:name", "org.microg.gms.findmydevice.spot.management.ManagementService", "com.google.android.gms.findmydevice.spot.service.management.START"),
                Residual("action@android:name", "org.microg.gms.firebase.auth.FirebaseAuthService", "com.google.firebase.auth.api.gms.service.START"),
                Residual("action@android:name", "org.microg.gms.firebase.dynamiclinks.DynamicLinksService", "com.google.firebase.dynamiclinks.service.START"),
                Residual("action@android:name", "org.microg.gms.games.GamesConnectService", "com.google.android.gms.games.internal.connect.service.START"),
                Residual("action@android:name", "org.microg.gms.games.GamesService", "com.google.android.gms.games.service.START"),
                Residual("action@android:name", "org.microg.gms.games.UpgradeActivity", "com.google.android.gms.games.PLAY_GAMES_UPGRADE"),
                Residual("action@android:name", "org.microg.gms.games.ui.InGameUiActivity", "com.google.android.gms.games.SHOW_SELECT_SNAPSHOT"),
                Residual("action@android:name", "org.microg.gms.games.ui.InGameUiActivity", "com.google.android.gms.games.VIEW_ACHIEVEMENTS"),
                Residual("action@android:name", "org.microg.gms.games.ui.InGameUiActivity", "com.google.android.gms.games.VIEW_LEADERBOARDS"),
                Residual("action@android:name", "org.microg.gms.games.ui.InGameUiActivity", "com.google.android.gms.games.VIEW_LEADERBOARD_SCORES"),
                Residual("action@android:name", "org.microg.gms.gass.GassService", "com.google.android.gms.gass.START"),
                Residual("action@android:name", "org.microg.gms.gcm.GcmRegistrationReceiver", "com.google.android.c2dm.intent.RECEIVE"),
                Residual("action@android:name", "org.microg.gms.gcm.GcmRegistrationReceiver", "org.microg.gms.gcm.CONNECTED"),
                Residual("action@android:name", "org.microg.gms.gcm.GcmRegistrationReceiver", "org.microg.gms.gcm.REGISTER_ACCOUNT"),
                Residual("action@android:name", "org.microg.gms.gcm.GcmRegistrationReceiver", "org.microg.gms.gcm.REGISTER_ALL_ACCOUNTS"),
                Residual("action@android:name", "org.microg.gms.gcm.PushRegisterReceiver", "com.google.iid.TOKEN_REQUEST"),
                Residual("action@android:name", "org.microg.gms.gcm.PushRegisterService", "com.google.android.c2dm.intent.REGISTER"),
                Residual("action@android:name", "org.microg.gms.gcm.PushRegisterService", "com.google.android.c2dm.intent.UNREGISTER"),
                Residual("action@android:name", "org.microg.gms.gcm.SendReceiver", "com.google.android.gcm.intent.SEND"),
                Residual("action@android:name", "org.microg.gms.gcm.TriggerReceiver", "org.microg.gms.gcm.RECONNECT"),
                Residual("action@android:name", "org.microg.gms.gmscompliance.GmsDeviceComplianceService", "com.google.android.gms.gmscompliance.service.START"),
                Residual("action@android:name", "org.microg.gms.googlehelp.GoogleHelpService", "com.google.android.gms.googlehelp.service.GoogleHelpService.START"),
                Residual("action@android:name", "org.microg.gms.googlehelp.ui.GoogleHelpRedirectActivity", "com.google.android.gms.googlehelp.HELP"),
                Residual("action@android:name", "org.microg.gms.home.HomeInteractionService", "com.google.android.gms.home.interaction.START"),
                Residual("action@android:name", "org.microg.gms.icing.IndexService", "com.google.android.gms.icing.INDEX_SERVICE"),
                Residual("action@android:name", "org.microg.gms.icing.LightweightIndexService", "com.google.android.gms.icing.LIGHTWEIGHT_INDEX_SERVICE"),
                Residual("action@android:name", "org.microg.gms.identitycredentials.IdentityCredentialApiService", "com.google.android.gms.identitycredentials.service.START"),
                Residual("action@android:name", "org.microg.gms.inappreach.InAppReachService", "com.google.android.gms.inappreach.service.START"),
                Residual("action@android:name", "org.microg.gms.languageprofile.LanguageProfileService", "com.google.android.gms.languageprofile.service.START"),
                Residual("action@android:name", "org.microg.gms.location.manager.GoogleLocationManagerService", "com.google.android.location.internal.GoogleLocationManagerService.START"),
                Residual("action@android:name", "org.microg.gms.location.manager.LocationManagerService", "org.microg.gms.location.manager.ACTION_REPORT_LOCATION"),
                Residual("action@android:name", "org.microg.gms.location.network.NetworkLocationService", "org.microg.gms.location.network.ACTION_NETWORK_IMPORT_EXPORT"),
                Residual("action@android:name", "org.microg.gms.location.network.NetworkLocationService", "org.microg.gms.location.network.ACTION_NETWORK_LOCATION_SERVICE"),
                Residual("action@android:name", "org.microg.gms.location.provider.GeocodeProviderService", "com.google.android.location.GeocodeProvider"),
                Residual("action@android:name", "org.microg.gms.location.reporting.ReportingAndroidService", "com.google.android.gms.location.reporting.service.START"),
                Residual("action@android:name", "org.microg.gms.location.reporting.ReportingAndroidService", "com.google.android.location.reporting.service.START"),
                Residual("action@android:name", "org.microg.gms.location.settings.GoogleLocationSettingsActivity", "com.google.android.gms.location.settings.GOOGLE_LOCATION_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.location.settings.GoogleLocationSettingsActivity", "com.google.android.location.settings.GOOGLE_LOCATION_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.location.settings.LocationSettingsCheckerActivity", "com.google.android.gms.location.settings.CHECK_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.location.ui.ConfigurationRequiredReceiver", "org.microg.gms.location.network.ACTION_CONFIGURATION_REQUIRED"),
                Residual("action@android:name", "org.microg.gms.mdm.NetworkQualityService", "com.google.android.gms.mdm.services.START"),
                Residual("action@android:name", "org.microg.gms.measurement.MeasurementService", "com.google.android.gms.measurement.START"),
                Residual("action@android:name", "org.microg.gms.mlkit.BarcodeScanningActivity", "com.google.android.gms.mlkit.ACTION_SCAN_BARCODE"),
                Residual("action@android:name", "org.microg.gms.moduleinstall.ModuleInstallService", "com.google.android.gms.chimera.container.moduleinstall.ModuleInstallService.START"),
                Residual("action@android:name", "org.microg.gms.nearby.exposurenotification.ExposureNotificationService", "com.google.android.gms.nearby.exposurenotification.START"),
                Residual("action@android:name", "org.microg.gms.nearby.exposurenotification.ui.ExposureNotificationsConfirmActivity", "org.microg.gms.nearby.exposurenotification.CONFIRM"),
                Residual("action@android:name", "org.microg.gms.nearby.exposurenotification.ui.ExposureNotificationsSettingsActivity", "com.google.android.gms.settings.EXPOSURE_NOTIFICATION_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.oss.licenses.core.OssLicensesService", "com.google.android.gms.oss.licenses.service.START"),
                Residual("action@android:name", "org.microg.gms.panorama.PanoramaService", "com.google.android.gms.panorama.service.START"),
                Residual("action@android:name", "org.microg.gms.pay.PayService", "com.google.android.gms.pay.service.BIND"),
                Residual("action@android:name", "org.microg.gms.pay.ThirdPartyPayService", "com.google.android.gms.pay.service.THIRD_PARTY"),
                Residual("action@android:name", "org.microg.gms.people.PeopleService", "com.google.android.gms.people.service.START"),
                Residual("action@android:name", "org.microg.gms.phenotype.PhenotypeService", "com.google.android.gms.phenotype.service.START"),
                Residual("action@android:name", "org.microg.gms.places.GeoDataService", "com.google.android.gms.location.places.GeoDataApi"),
                Residual("action@android:name", "org.microg.gms.places.GeoDataService", "com.google.android.gms.location.places.PlacesApi"),
                Residual("action@android:name", "org.microg.gms.places.PlaceDetectionService", "com.google.android.gms.location.places.PlaceDetectionApi"),
                Residual("action@android:name", "org.microg.gms.playlog.PlayLogService", "com.google.android.gms.playlog.service.START"),
                Residual("action@android:name", "org.microg.gms.potokens.PoTokensService", "com.google.android.gms.potokens.service.START"),
                Residual("action@android:name", "org.microg.gms.pseudonymous.PseudonymousIdService", "com.google.android.gms.pseudonymous.service.START"),
                Residual("action@android:name", "org.microg.gms.recaptcha.RecaptchaService", "com.google.android.gms.recaptcha.service.START"),
                Residual("action@android:name", "org.microg.gms.reminders.RemindersService", "com.google.android.gms.reminders.service.START"),
                Residual("action@android:name", "org.microg.gms.safetynet.ReCaptchaActivity", "org.microg.gms.safetynet.RECAPTCHA_ACTIVITY"),
                Residual("action@android:name", "org.microg.gms.safetynet.SafetyNetClientService", "com.google.android.gms.safetynet.service.START"),
                Residual("action@android:name", "org.microg.gms.signin.SignInService", "com.google.android.gms.signin.service.START"),
                Residual("action@android:name", "org.microg.gms.tapandpay.TapAndPayService", "com.google.android.gms.tapandpay.service.BIND"),
                Residual("action@android:name", "org.microg.gms.threadnetwork.ThreadNetworkService", "com.google.android.gms.threadnetwork.service.START"),
                Residual("action@android:name", "org.microg.gms.udc.FacsCacheService", "com.google.android.gms.facs.cache.service.START"),
                Residual("action@android:name", "org.microg.gms.ui.LocationSettingsActivity", "com.google.android.gms.location.settings.LOCATION_REPORTING_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.ui.LocationSettingsActivity", "com.google.android.gms.location.settings.LOCATION_SHARING"),
                Residual("action@android:name", "org.microg.gms.ui.LocationSettingsActivity", "com.google.android.location.settings.LOCATION_REPORTING_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.ui.MainSettingsActivity", "com.google.android.gms.settings.ADM_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.ui.MainSettingsActivity", "com.google.android.gms.settings.EXPOSURE_NOTIFICATION_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.ui.MainSettingsActivity", "com.google.android.gms.settings.FIND_MY_DEVICE_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.ui.MainSettingsActivity", "org.microg.gms.settings.CHECKIN_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.ui.MainSettingsActivity", "org.microg.gms.settings.GCM_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.ui.MainSettingsActivity", "org.microg.gms.settings.MICROG_APP_GCM_SETTINGS"),
                Residual("action@android:name", "org.microg.gms.ui.PlacePickerActivity", "com.google.android.gms.location.places.ui.PICK_PLACE"),
                Residual("action@android:name", "org.microg.gms.ui.UnpackingRedirectActivity", "com.google.android.gms.ui.UNPACKING_REDIRECT"),
                Residual("action@android:name", "org.microg.gms.usagereporting.UsageReportingService", "com.google.android.gms.usagereporting.service.START"),
                Residual("action@android:name", "org.microg.gms.wallet.PaymentService", "com.google.android.gms.wallet.service.BIND"),
                Residual("action@android:name", "org.microg.gms.wallet.activity.DelegatorActivity", "com.google.android.gms.firstparty.ACTION_BENDER3"),
                Residual("action@android:name", "org.microg.gms.wallet.pm.PurchaseManagerActivity", "com.google.android.gms.wallet.firstparty.ACTION_PURCHASE_MANAGER"),
                Residual("action@android:name", "org.microg.gms.wearable.WearableService", "com.google.android.gms.wearable.BIND"),
                Residual("action@android:name", "org.microg.gms.wearable.location.WearableLocationService", "com.google.android.gms.wearable.MESSAGE_RECEIVED"),
                Residual("action@android:name", "org.microg.mlkit.vision.documentscanner.DocumentScanningActivity", "com.google.android.gms.mlkit.ACTION_SCAN_DOCUMENT"),
                Residual("action@android:name", "org.microg.tools.AccountPickerActivity", "com.google.android.gms.common.account.CHOOSE_ACCOUNT"),
                Residual("action@android:name", "org.microg.tools.AccountPickerActivity", "com.google.android.gms.common.account.CHOOSE_ACCOUNT_USERTILE"),
                Residual("activity-alias@android:name", "com.google.android.gms.app.settings.GoogleSettingsLink", "com.google.android.gms.app.settings.GoogleSettingsLink"),
                Residual("activity-alias@android:name", "com.google.android.gms.mdm.settings.FindMyDeviceSettingsActivity", "com.google.android.gms.mdm.settings.FindMyDeviceSettingsActivity"),
                Residual("activity-alias@android:name", "com.google.android.gms.pay.main.PayActivity", "com.google.android.gms.pay.main.PayActivity"),
                Residual("activity-alias@android:name", "org.microg.gms.auth.login.ClientLoginActivity", "org.microg.gms.auth.login.ClientLoginActivity"),
                Residual("activity-alias@android:name", "org.microg.gms.ui.SettingsActivity", "org.microg.gms.ui.SettingsActivity"),
                Residual("activity-alias@android:name", "org.microg.gms.ui.SettingsActivityLink", "org.microg.gms.ui.SettingsActivityLink"),
                Residual("activity-alias@android:targetActivity", "com.google.android.gms.app.settings.GoogleSettingsLink", "org.microg.gms.ui.MainSettingsActivity"),
                Residual("activity-alias@android:targetActivity", "com.google.android.gms.mdm.settings.FindMyDeviceSettingsActivity", "org.microg.gms.ui.MainSettingsActivity"),
                Residual("activity-alias@android:targetActivity", "com.google.android.gms.pay.main.PayActivity", "org.microg.gms.pay.PayActivity"),
                Residual("activity-alias@android:targetActivity", "org.microg.gms.auth.login.ClientLoginActivity", "org.microg.gms.auth.login.LoginActivity"),
                Residual("activity-alias@android:targetActivity", "org.microg.gms.ui.SettingsActivity", "org.microg.gms.ui.MainSettingsActivity"),
                Residual("activity-alias@android:targetActivity", "org.microg.gms.ui.SettingsActivityLink", "org.microg.gms.ui.MainSettingsActivity"),
                Residual("activity-alias@android:taskAffinity", "com.google.android.gms.app.settings.GoogleSettingsLink", "org.microg.gms.settings"),
                Residual("activity-alias@android:taskAffinity", "com.google.android.gms.mdm.settings.FindMyDeviceSettingsActivity", "org.microg.gms.settings"),
                Residual("activity-alias@android:taskAffinity", "org.microg.gms.ui.SettingsActivity", "org.microg.gms.settings"),
                Residual("activity-alias@android:taskAffinity", "org.microg.gms.ui.SettingsActivityLink", "org.microg.gms.settings"),
                Residual("activity@android:name", "com.google.android.gms.auth.TokenActivity", "com.google.android.gms.auth.TokenActivity"),
                Residual("activity@android:name", "com.google.android.gms.common.api.GoogleApiActivity", "com.google.android.gms.common.api.GoogleApiActivity"),
                Residual("activity@android:name", "com.google.android.gms.credential.manager.PasswordManagerActivity", "com.google.android.gms.credential.manager.PasswordManagerActivity"),
                Residual("activity@android:name", "com.google.android.gms.family.v2.manage.DeleteMemberActivity", "com.google.android.gms.family.v2.manage.DeleteMemberActivity"),
                Residual("activity@android:name", "com.google.android.gms.family.v2.manage.FamilyManagementActivity", "com.google.android.gms.family.v2.manage.FamilyManagementActivity"),
                Residual("activity@android:name", "com.google.android.gms.feedback.FeedbackActivity", "com.google.android.gms.feedback.FeedbackActivity"),
                *added19(Residual("activity@android:name", "com.google.android.gms.fitness.service.FitnessPermissionActivity", "com.google.android.gms.fitness.service.FitnessPermissionActivity")),
                Residual("activity@android:name", "com.google.android.gms.locationsharingreporter.service.settings.LocationShareConfirmActivity", "com.google.android.gms.locationsharingreporter.service.settings.LocationShareConfirmActivity"),
                Residual("activity@android:name", "com.google.android.gms.locationsharingreporter.service.settings.LocationSharingSettingsActivity", "com.google.android.gms.locationsharingreporter.service.settings.LocationSharingSettingsActivity"),
                Residual("activity@android:name", "com.google.android.gms.oss.licenses.OssLicensesActivity", "com.google.android.gms.oss.licenses.OssLicensesActivity"),
                Residual("activity@android:name", "com.google.android.gms.oss.licenses.OssLicensesMenuActivity", "com.google.android.gms.oss.licenses.OssLicensesMenuActivity"),
                Residual("activity@android:name", "com.google.android.gms.wearable.consent.TermsOfServiceActivity", "com.google.android.gms.wearable.consent.TermsOfServiceActivity"),
                Residual("activity@android:name", "com.google.android.location.settings.LocationHistorySettingsActivity", "com.google.android.location.settings.LocationHistorySettingsActivity"),
                Residual("activity@android:name", "com.google.mlkit.vision.documentscanner.internal.GmsDocumentScanningDelegateActivity", "com.google.mlkit.vision.documentscanner.internal.GmsDocumentScanningDelegateActivity"),
                Residual("activity@android:name", "org.microg.gms.accountaction.AccountActionActivity", "org.microg.gms.accountaction.AccountActionActivity"),
                Residual("activity@android:name", "org.microg.gms.accountsettings.ui.LoaderActivity", "org.microg.gms.accountsettings.ui.LoaderActivity"),
                Residual("activity@android:name", "org.microg.gms.accountsettings.ui.MainActivity", "org.microg.gms.accountsettings.ui.MainActivity"),
                Residual("activity@android:name", "org.microg.gms.appinivite.AppInviteActivity", "org.microg.gms.appinivite.AppInviteActivity"),
                Residual("activity@android:name", "org.microg.gms.auth.AskPackageOverrideActivity", "org.microg.gms.auth.AskPackageOverrideActivity"),
                Residual("activity@android:name", "org.microg.gms.auth.AskPermissionActivity", "org.microg.gms.auth.AskPermissionActivity"),
                Residual("activity@android:name", "org.microg.gms.auth.consent.ConsentSignInActivity", "org.microg.gms.auth.consent.ConsentSignInActivity"),
                Residual("activity@android:name", "org.microg.gms.auth.credentials.CredentialPickerActivity", "org.microg.gms.auth.credentials.CredentialPickerActivity"),
                Residual("activity@android:name", "org.microg.gms.auth.credentials.identity.IdentityCredentialChooserActivity", "org.microg.gms.auth.credentials.identity.IdentityCredentialChooserActivity"),
                Residual("activity@android:name", "org.microg.gms.auth.credentials.identity.IdentityFidoProxyActivity", "org.microg.gms.auth.credentials.identity.IdentityFidoProxyActivity"),
                Residual("activity@android:name", "org.microg.gms.auth.credentials.provider.PublicKeyProxyActivity", "org.microg.gms.auth.credentials.provider.PublicKeyProxyActivity"),
                Residual("activity@android:name", "org.microg.gms.auth.credentials.provider.SignInProxyActivity", "org.microg.gms.auth.credentials.provider.SignInProxyActivity"),
                Residual("activity@android:name", "org.microg.gms.auth.folsom.ui.GenericActivity", "org.microg.gms.auth.folsom.ui.GenericActivity"),
                Residual("activity@android:name", "org.microg.gms.auth.login.LoginActivity", "org.microg.gms.auth.login.LoginActivity"),
                Residual("activity@android:name", "org.microg.gms.auth.phone.AskPermissionActivity", "org.microg.gms.auth.phone.AskPermissionActivity"),
                Residual("activity@android:name", "org.microg.gms.auth.phone.UserConsentPromptActivity", "org.microg.gms.auth.phone.UserConsentPromptActivity"),
                Residual("activity@android:name", "org.microg.gms.auth.signin.AssistedSignInActivity", "org.microg.gms.auth.signin.AssistedSignInActivity"),
                Residual("activity@android:name", "org.microg.gms.auth.signin.AuthSignInActivity", "org.microg.gms.auth.signin.AuthSignInActivity"),
                Residual("activity@android:name", "org.microg.gms.backup.BackupSettingsActivity", "org.microg.gms.backup.BackupSettingsActivity"),
                Residual("activity@android:name", "org.microg.gms.crossprofile.CrossProfileRequestActivity", "org.microg.gms.crossprofile.CrossProfileRequestActivity"),
                Residual("activity@android:name", "org.microg.gms.crossprofile.CrossProfileSendActivity", "org.microg.gms.crossprofile.CrossProfileSendActivity"),
                Residual("activity@android:name", "org.microg.gms.fido.core.ui.AuthenticatorActivity", "org.microg.gms.fido.core.ui.AuthenticatorActivity"),
                Residual("activity@android:name", "org.microg.gms.fido.core.ui.hybrid.HybridAuthenticateActivity", "org.microg.gms.fido.core.ui.hybrid.HybridAuthenticateActivity"),
                Residual("activity@android:name", "org.microg.gms.firebase.auth.ReCaptchaActivity", "org.microg.gms.firebase.auth.ReCaptchaActivity"),
                Residual("activity@android:name", "org.microg.gms.games.GamesSignInActivity", "org.microg.gms.games.GamesSignInActivity"),
                Residual("activity@android:name", "org.microg.gms.games.UpgradeActivity", "org.microg.gms.games.UpgradeActivity"),
                Residual("activity@android:name", "org.microg.gms.games.ui.GamePlayDataActivity", "org.microg.gms.games.ui.GamePlayDataActivity"),
                Residual("activity@android:name", "org.microg.gms.games.ui.InGameUiActivity", "org.microg.gms.games.ui.InGameUiActivity"),
                Residual("activity@android:name", "org.microg.gms.googlehelp.ui.GoogleHelpRedirectActivity", "org.microg.gms.googlehelp.ui.GoogleHelpRedirectActivity"),
                Residual("activity@android:name", "org.microg.gms.location.manager.AskPermissionActivity", "org.microg.gms.location.manager.AskPermissionActivity"),
                Residual("activity@android:name", "org.microg.gms.location.settings.GoogleLocationSettingsActivity", "org.microg.gms.location.settings.GoogleLocationSettingsActivity"),
                Residual("activity@android:name", "org.microg.gms.location.settings.LocationSettingsCheckerActivity", "org.microg.gms.location.settings.LocationSettingsCheckerActivity"),
                Residual("activity@android:name", "org.microg.gms.mlkit.BarcodeScanningActivity", "org.microg.gms.mlkit.BarcodeScanningActivity"),
                Residual("activity@android:name", "org.microg.gms.nearby.exposurenotification.ui.ExposureNotificationsConfirmActivity", "org.microg.gms.nearby.exposurenotification.ui.ExposureNotificationsConfirmActivity"),
                Residual("activity@android:name", "org.microg.gms.nearby.exposurenotification.ui.ExposureNotificationsSettingsActivity", "org.microg.gms.nearby.exposurenotification.ui.ExposureNotificationsSettingsActivity"),
                Residual("activity@android:name", "org.microg.gms.pay.PayActivity", "org.microg.gms.pay.PayActivity"),
                Residual("activity@android:name", "org.microg.gms.recaptcha.RecaptchaDeepLinkActivity", "org.microg.gms.recaptcha.RecaptchaDeepLinkActivity"),
                Residual("activity@android:name", "org.microg.gms.safetynet.ReCaptchaActivity", "org.microg.gms.safetynet.ReCaptchaActivity"),
                Residual("activity@android:name", "org.microg.gms.ui.AskPushPermission", "org.microg.gms.ui.AskPushPermission"),
                Residual("activity@android:name", "org.microg.gms.ui.GoogleMoreFragment\$AsActivity", "org.microg.gms.ui.GoogleMoreFragment\$AsActivity"),
                Residual("activity@android:name", "org.microg.gms.ui.LocationSettingsActivity", "org.microg.gms.ui.LocationSettingsActivity"),
                Residual("activity@android:name", "org.microg.gms.ui.MainSettingsActivity", "org.microg.gms.ui.MainSettingsActivity"),
                Residual("activity@android:name", "org.microg.gms.ui.PlacePickerActivity", "org.microg.gms.ui.PlacePickerActivity"),
                Residual("activity@android:name", "org.microg.gms.ui.SelfCheckFragment\$AsActivity", "org.microg.gms.ui.SelfCheckFragment\$AsActivity"),
                Residual("activity@android:name", "org.microg.gms.ui.SettingsDashboardActivity", "org.microg.gms.ui.SettingsDashboardActivity"),
                Residual("activity@android:name", "org.microg.gms.ui.UnpackingRedirectActivity", "org.microg.gms.ui.UnpackingRedirectActivity"),
                Residual("activity@android:name", "org.microg.gms.wallet.activity.DelegatorActivity", "org.microg.gms.wallet.activity.DelegatorActivity"),
                Residual("activity@android:name", "org.microg.gms.wallet.pm.PurchaseManagerActivity", "org.microg.gms.wallet.pm.PurchaseManagerActivity"),
                Residual("activity@android:name", "org.microg.mlkit.vision.documentscanner.DocumentScanningActivity", "org.microg.mlkit.vision.documentscanner.DocumentScanningActivity"),
                Residual("activity@android:name", "org.microg.tools.AccountPickerActivity", "org.microg.tools.AccountPickerActivity"),
                Residual("activity@android:taskAffinity", "com.google.android.gms.locationsharingreporter.service.settings.LocationSharingSettingsActivity", "org.microg.gms.settings"),
                Residual("activity@android:taskAffinity", "org.microg.gms.accountsettings.ui.MainActivity", "org.microg.gms.settings"),
                Residual("activity@android:taskAffinity", "org.microg.gms.ui.GoogleMoreFragment\$AsActivity", "org.microg.gms.settings"),
                Residual("activity@android:taskAffinity", "org.microg.gms.ui.LocationSettingsActivity", "org.microg.gms.settings"),
                Residual("activity@android:taskAffinity", "org.microg.gms.ui.MainSettingsActivity", "org.microg.gms.settings"),
                Residual("activity@android:taskAffinity", "org.microg.gms.ui.SelfCheckFragment\$AsActivity", "org.microg.gms.settings"),
                Residual("activity@android:taskAffinity", "org.microg.gms.ui.SettingsDashboardActivity", "org.microg.gms.settings"),
                Residual("meta-data@android:name", "", "com.google.android.gms.ads.flag.OPTIMIZE_AD_LOADING"),
                Residual("meta-data@android:name", "", "com.google.android.gms.ads.flag.OPTIMIZE_INITIALIZATION"),
                Residual("meta-data@android:name", "", "com.google.android.gms.version"),
                Residual("meta-data@android:name", "", "org.microg.gms.ui.settings.entry:nearby-exposurenotifications"),
                Residual("meta-data@android:value", "", "org.microg.gms.nearby.exposurenotification.ui.ExposureNotificationsSettingsProvider"),
                Residual("package@android:name", "", "com.google.android.apps.maps"),
                Residual("package@android:name", "", "com.google.android.gms.policy_cast_dynamite"),
                Residual("provider@android:name", "org.microg.gms.auth.AccountContentProvider", "org.microg.gms.auth.AccountContentProvider"),
                Residual("provider@android:name", "org.microg.gms.chimera.ServiceProvider", "org.microg.gms.chimera.ServiceProvider"),
                Residual("provider@android:name", "org.microg.gms.feeds.SubscribedFeedsProvider", "org.microg.gms.feeds.SubscribedFeedsProvider"),
                Residual("provider@android:name", "org.microg.gms.fonts.FontsProvider", "org.microg.gms.fonts.FontsProvider"),
                Residual("provider@android:name", "org.microg.gms.gservices.GServicesProvider", "org.microg.gms.gservices.GServicesProvider"),
                Residual("provider@android:name", "org.microg.gms.location.network.DatabaseExportFileProvider", "org.microg.gms.location.network.DatabaseExportFileProvider"),
                Residual("provider@android:name", "org.microg.gms.nearby.exposurenotification.ExposureFileProvider", "org.microg.gms.nearby.exposurenotification.ExposureFileProvider"),
                Residual("provider@android:name", "org.microg.gms.phenotype.ConfigurationProvider", "org.microg.gms.phenotype.ConfigurationProvider"),
                Residual("provider@android:name", "org.microg.gms.profile.ProfileProvider", "org.microg.gms.profile.ProfileProvider"),
                Residual("provider@android:name", "org.microg.gms.settings.GmsFileProvider", "org.microg.gms.settings.GmsFileProvider"),
                Residual("provider@android:name", "org.microg.gms.settings.GoogleSettingsProvider", "org.microg.gms.settings.GoogleSettingsProvider"),
                Residual("provider@android:name", "org.microg.gms.settings.SettingsProvider", "org.microg.gms.settings.SettingsProvider"),
                Residual("receiver@android:name", "com.google.android.gms.cast.framework.media.MediaIntentReceiver", "com.google.android.gms.cast.framework.media.MediaIntentReceiver"),
                Residual("receiver@android:name", "com.google.android.gms.semanticlocationhistory.db.backup.OdlhBackupReceiver", "com.google.android.gms.semanticlocationhistory.db.backup.OdlhBackupReceiver"),
                Residual("receiver@android:name", "org.microg.gms.auth.gcm.GcmReceiver", "org.microg.gms.auth.gcm.GcmReceiver"),
                Residual("receiver@android:name", "org.microg.gms.checkin.TriggerReceiver", "org.microg.gms.checkin.TriggerReceiver"),
                Residual("receiver@android:name", "org.microg.gms.common.PersistentTrustedReceiver", "org.microg.gms.common.PersistentTrustedReceiver"),
                Residual("receiver@android:name", "org.microg.gms.crossprofile.UserInitReceiver", "org.microg.gms.crossprofile.UserInitReceiver"),
                Residual("receiver@android:name", "org.microg.gms.findmydevice.gcm.GcmReceiver", "org.microg.gms.findmydevice.gcm.GcmReceiver"),
                Residual("receiver@android:name", "org.microg.gms.gcm.GcmRegistrationReceiver", "org.microg.gms.gcm.GcmRegistrationReceiver"),
                Residual("receiver@android:name", "org.microg.gms.gcm.PushRegisterReceiver", "org.microg.gms.gcm.PushRegisterReceiver"),
                Residual("receiver@android:name", "org.microg.gms.gcm.SendReceiver", "org.microg.gms.gcm.SendReceiver"),
                Residual("receiver@android:name", "org.microg.gms.gcm.ServiceInfoReceiver", "org.microg.gms.gcm.ServiceInfoReceiver"),
                Residual("receiver@android:name", "org.microg.gms.gcm.TriggerReceiver", "org.microg.gms.gcm.TriggerReceiver"),
                Residual("receiver@android:name", "org.microg.gms.location.ui.ConfigurationRequiredReceiver", "org.microg.gms.location.ui.ConfigurationRequiredReceiver"),
                Residual("receiver@android:name", "org.microg.gms.nearby.exposurenotification.ServiceTrigger", "org.microg.gms.nearby.exposurenotification.ServiceTrigger"),
                Residual("service@android:name", "com.google.android.gms.analytics.service.AnalyticsService", "com.google.android.gms.analytics.service.AnalyticsService"),
                Residual("service@android:name", "com.google.android.gms.auth.GetToken", "com.google.android.gms.auth.GetToken"),
                Residual("service@android:name", "com.google.android.gms.auth.api.credentials.credman.service.GoogleIdService", "com.google.android.gms.auth.api.credentials.credman.service.GoogleIdService"),
                Residual("service@android:name", "com.google.android.gms.auth.api.credentials.credman.service.PasswordAndPasskeyService", "com.google.android.gms.auth.api.credentials.credman.service.PasswordAndPasskeyService"),
                Residual("service@android:name", "com.google.android.gms.auth.api.credentials.credman.service.RemoteService", "com.google.android.gms.auth.api.credentials.credman.service.RemoteService"),
                Residual("service@android:name", "com.google.android.gms.cast.framework.ReconnectionService", "com.google.android.gms.cast.framework.ReconnectionService"),
                Residual("service@android:name", "com.google.android.gms.cast.framework.media.MediaNotificationService", "com.google.android.gms.cast.framework.media.MediaNotificationService"),
                Residual("service@android:name", "com.google.android.gms.cast.media.CastMediaRouteProviderService", "com.google.android.gms.cast.media.CastMediaRouteProviderService"),
                Residual("service@android:name", "com.google.android.gms.fitness.service.config.FitConfigBroker", "com.google.android.gms.fitness.service.config.FitConfigBroker"),
                Residual("service@android:name", "com.google.android.gms.fitness.service.history.FitHistoryBroker", "com.google.android.gms.fitness.service.history.FitHistoryBroker"),
                Residual("service@android:name", "com.google.android.gms.fitness.service.recording.FitRecordingBroker", "com.google.android.gms.fitness.service.recording.FitRecordingBroker"),
                Residual("service@android:name", "com.google.android.gms.fitness.service.sessions.FitSessionsBroker", "com.google.android.gms.fitness.service.sessions.FitSessionsBroker"),
                Residual("service@android:name", "com.google.android.gms.gcm.http.GoogleHttpService", "com.google.android.gms.gcm.http.GoogleHttpService"),
                Residual("service@android:name", "com.google.android.gms.locationsharingreporter.service.LocationSharingReporterApiService", "com.google.android.gms.locationsharingreporter.service.LocationSharingReporterApiService"),
                Residual("service@android:name", "com.google.android.gms.maps.auth.ApiTokenService", "com.google.android.gms.maps.auth.ApiTokenService"),
                Residual("service@android:name", "com.google.android.gms.nearby.exposurenotification.WakeUpService", "com.google.android.gms.nearby.exposurenotification.WakeUpService"),
                Residual("service@android:name", "com.google.android.gms.semanticlocation.SemanticLocationService", "com.google.android.gms.semanticlocation.SemanticLocationService"),
                Residual("service@android:name", "com.google.android.gms.semanticlocationhistory.SemanticLocationHistoryService", "com.google.android.gms.semanticlocationhistory.SemanticLocationHistoryService"),
                Residual("service@android:name", "com.google.android.gms.semanticlocationhistory.db.backup.OdlhBackupService", "com.google.android.gms.semanticlocationhistory.db.backup.OdlhBackupService"),
                Residual("service@android:name", "org.microg.gms.DummyService", "org.microg.gms.DummyService"),
                Residual("service@android:name", "org.microg.gms.ads.AdRequestService", "org.microg.gms.ads.AdRequestService"),
                Residual("service@android:name", "org.microg.gms.ads.GService", "org.microg.gms.ads.GService"),
                Residual("service@android:name", "org.microg.gms.ads.identifier.AdvertisingIdService", "org.microg.gms.ads.identifier.AdvertisingIdService"),
                Residual("service@android:name", "org.microg.gms.appinivite.AppInviteService", "org.microg.gms.appinivite.AppInviteService"),
                Residual("service@android:name", "org.microg.gms.appset.AppSetService", "org.microg.gms.appset.AppSetService"),
                Residual("service@android:name", "org.microg.gms.audit.AuditService", "org.microg.gms.audit.AuditService"),
                Residual("service@android:name", "org.microg.gms.auth.WorkAccountAuthenticatorService", "org.microg.gms.auth.WorkAccountAuthenticatorService"),
                Residual("service@android:name", "org.microg.gms.auth.account.data.AccountDataService", "org.microg.gms.auth.account.data.AccountDataService"),
                Residual("service@android:name", "org.microg.gms.auth.appcert.AppCertService", "org.microg.gms.auth.appcert.AppCertService"),
                Residual("service@android:name", "org.microg.gms.auth.blockstore.BlockstoreApiService", "org.microg.gms.auth.blockstore.BlockstoreApiService"),
                Residual("service@android:name", "org.microg.gms.auth.credentials.CredentialsService", "org.microg.gms.auth.credentials.CredentialsService"),
                Residual("service@android:name", "org.microg.gms.auth.credentials.identity.AuthorizationService", "org.microg.gms.auth.credentials.identity.AuthorizationService"),
                Residual("service@android:name", "org.microg.gms.auth.credentials.identity.IdentitySignInService", "org.microg.gms.auth.credentials.identity.IdentitySignInService"),
                Residual("service@android:name", "org.microg.gms.auth.folsom.KeyRetrievalService", "org.microg.gms.auth.folsom.KeyRetrievalService"),
                Residual("service@android:name", "org.microg.gms.auth.gcm.GcmReceiverService", "org.microg.gms.auth.gcm.GcmReceiverService"),
                Residual("service@android:name", "org.microg.gms.auth.loginservice.GoogleLoginService", "org.microg.gms.auth.loginservice.GoogleLoginService"),
                Residual("service@android:name", "org.microg.gms.auth.phone.SmsRetrieverService", "org.microg.gms.auth.phone.SmsRetrieverService"),
                Residual("service@android:name", "org.microg.gms.auth.proxy.AuthProxyService", "org.microg.gms.auth.proxy.AuthProxyService"),
                Residual("service@android:name", "org.microg.gms.auth.signin.AuthSignInService", "org.microg.gms.auth.signin.AuthSignInService"),
                Residual("service@android:name", "org.microg.gms.auth.signin.SignInConfigurationService", "org.microg.gms.auth.signin.SignInConfigurationService"),
                Residual("service@android:name", "org.microg.gms.auth.workaccount.WorkAccountService", "org.microg.gms.auth.workaccount.WorkAccountService"),
                Residual("service@android:name", "org.microg.gms.cameralowlight.CameraLowLightService", "org.microg.gms.cameralowlight.CameraLowLightService"),
                Residual("service@android:name", "org.microg.gms.car.CarService", "org.microg.gms.car.CarService"),
                Residual("service@android:name", "org.microg.gms.cast.CastDeviceControllerService", "org.microg.gms.cast.CastDeviceControllerService"),
                Residual("service@android:name", "org.microg.gms.checkin.CheckinService", "org.microg.gms.checkin.CheckinService"),
                Residual("service@android:name", "org.microg.gms.clearcut.BootCountService", "org.microg.gms.clearcut.BootCountService"),
                Residual("service@android:name", "org.microg.gms.clearcut.ClearcutLoggerService", "org.microg.gms.clearcut.ClearcutLoggerService"),
                Residual("service@android:name", "org.microg.gms.common.ClientTelemetryService", "org.microg.gms.common.ClientTelemetryService"),
                Residual("service@android:name", "org.microg.gms.common.GmsCommonService", "org.microg.gms.common.GmsCommonService"),
                Residual("service@android:name", "org.microg.gms.credential.CredentialManagerService", "org.microg.gms.credential.CredentialManagerService"),
                Residual("service@android:name", "org.microg.gms.drive.api.DriveApiService", "org.microg.gms.drive.api.DriveApiService"),
                Residual("service@android:name", "org.microg.gms.droidguard.core.DroidGuardService", "org.microg.gms.droidguard.core.DroidGuardService"),
                Residual("service@android:name", "org.microg.gms.feedback.FeedbackService", "org.microg.gms.feedback.FeedbackService"),
                Residual("service@android:name", "org.microg.gms.fido.core.privileged.Fido2PrivilegedService", "org.microg.gms.fido.core.privileged.Fido2PrivilegedService"),
                Residual("service@android:name", "org.microg.gms.fido.core.regular.Fido2AppService", "org.microg.gms.fido.core.regular.Fido2AppService"),
                Residual("service@android:name", "org.microg.gms.findmydevice.AlarmRingService", "org.microg.gms.findmydevice.AlarmRingService"),
                Residual("service@android:name", "org.microg.gms.findmydevice.gcm.GcmReceiverService", "org.microg.gms.findmydevice.gcm.GcmReceiverService"),
                Residual("service@android:name", "org.microg.gms.findmydevice.spot.locationreporting.LocationReportService", "org.microg.gms.findmydevice.spot.locationreporting.LocationReportService"),
                Residual("service@android:name", "org.microg.gms.findmydevice.spot.management.ManagementService", "org.microg.gms.findmydevice.spot.management.ManagementService"),
                Residual("service@android:name", "org.microg.gms.firebase.auth.FirebaseAuthService", "org.microg.gms.firebase.auth.FirebaseAuthService"),
                Residual("service@android:name", "org.microg.gms.firebase.auth.ReCaptchaOverlayService", "org.microg.gms.firebase.auth.ReCaptchaOverlayService"),
                Residual("service@android:name", "org.microg.gms.firebase.dynamiclinks.DynamicLinksService", "org.microg.gms.firebase.dynamiclinks.DynamicLinksService"),
                Residual("service@android:name", "org.microg.gms.games.GamesConfigurationService", "org.microg.gms.games.GamesConfigurationService"),
                Residual("service@android:name", "org.microg.gms.games.GamesConnectService", "org.microg.gms.games.GamesConnectService"),
                Residual("service@android:name", "org.microg.gms.games.GamesService", "org.microg.gms.games.GamesService"),
                Residual("service@android:name", "org.microg.gms.gass.GassService", "org.microg.gms.gass.GassService"),
                Residual("service@android:name", "org.microg.gms.gcm.GcmInGmsService", "org.microg.gms.gcm.GcmInGmsService"),
                Residual("service@android:name", "org.microg.gms.gcm.McsService", "org.microg.gms.gcm.McsService"),
                Residual("service@android:name", "org.microg.gms.gcm.PushRegisterService", "org.microg.gms.gcm.PushRegisterService"),
                Residual("service@android:name", "org.microg.gms.gmscompliance.GmsDeviceComplianceService", "org.microg.gms.gmscompliance.GmsDeviceComplianceService"),
                Residual("service@android:name", "org.microg.gms.googlehelp.GoogleHelpService", "org.microg.gms.googlehelp.GoogleHelpService"),
                Residual("service@android:name", "org.microg.gms.home.HomeInteractionService", "org.microg.gms.home.HomeInteractionService"),
                Residual("service@android:name", "org.microg.gms.icing.IndexService", "org.microg.gms.icing.IndexService"),
                Residual("service@android:name", "org.microg.gms.icing.LightweightIndexService", "org.microg.gms.icing.LightweightIndexService"),
                Residual("service@android:name", "org.microg.gms.identitycredentials.IdentityCredentialApiService", "org.microg.gms.identitycredentials.IdentityCredentialApiService"),
                Residual("service@android:name", "org.microg.gms.inappreach.InAppReachService", "org.microg.gms.inappreach.InAppReachService"),
                Residual("service@android:name", "org.microg.gms.languageprofile.LanguageProfileService", "org.microg.gms.languageprofile.LanguageProfileService"),
                Residual("service@android:name", "org.microg.gms.location.manager.GoogleLocationManagerService", "org.microg.gms.location.manager.GoogleLocationManagerService"),
                Residual("service@android:name", "org.microg.gms.location.manager.LocationManagerService", "org.microg.gms.location.manager.LocationManagerService"),
                Residual("service@android:name", "org.microg.gms.location.network.NetworkLocationService", "org.microg.gms.location.network.NetworkLocationService"),
                Residual("service@android:name", "org.microg.gms.location.provider.FusedLocationProviderService", "org.microg.gms.location.provider.FusedLocationProviderService"),
                Residual("service@android:name", "org.microg.gms.location.provider.GeocodeProviderService", "org.microg.gms.location.provider.GeocodeProviderService"),
                Residual("service@android:name", "org.microg.gms.location.provider.NetworkLocationProviderService", "org.microg.gms.location.provider.NetworkLocationProviderService"),
                Residual("service@android:name", "org.microg.gms.location.reporting.ReportingAndroidService", "org.microg.gms.location.reporting.ReportingAndroidService"),
                Residual("service@android:name", "org.microg.gms.mdm.NetworkQualityService", "org.microg.gms.mdm.NetworkQualityService"),
                Residual("service@android:name", "org.microg.gms.measurement.MeasurementService", "org.microg.gms.measurement.MeasurementService"),
                Residual("service@android:name", "org.microg.gms.moduleinstall.ModuleInstallService", "org.microg.gms.moduleinstall.ModuleInstallService"),
                Residual("service@android:name", "org.microg.gms.nearby.exposurenotification.AdvertiserService", "org.microg.gms.nearby.exposurenotification.AdvertiserService"),
                Residual("service@android:name", "org.microg.gms.nearby.exposurenotification.CleanupService", "org.microg.gms.nearby.exposurenotification.CleanupService"),
                Residual("service@android:name", "org.microg.gms.nearby.exposurenotification.ExposureNotificationService", "org.microg.gms.nearby.exposurenotification.ExposureNotificationService"),
                Residual("service@android:name", "org.microg.gms.nearby.exposurenotification.NotifyService", "org.microg.gms.nearby.exposurenotification.NotifyService"),
                Residual("service@android:name", "org.microg.gms.nearby.exposurenotification.ScannerService", "org.microg.gms.nearby.exposurenotification.ScannerService"),
                Residual("service@android:name", "org.microg.gms.oss.licenses.core.OssLicensesService", "org.microg.gms.oss.licenses.core.OssLicensesService"),
                Residual("service@android:name", "org.microg.gms.panorama.PanoramaService", "org.microg.gms.panorama.PanoramaService"),
                Residual("service@android:name", "org.microg.gms.pay.PayService", "org.microg.gms.pay.PayService"),
                Residual("service@android:name", "org.microg.gms.pay.ThirdPartyPayService", "org.microg.gms.pay.ThirdPartyPayService"),
                Residual("service@android:name", "org.microg.gms.people.ContactSyncService", "org.microg.gms.people.ContactSyncService"),
                Residual("service@android:name", "org.microg.gms.people.PeopleService", "org.microg.gms.people.PeopleService"),
                Residual("service@android:name", "org.microg.gms.phenotype.PhenotypeService", "org.microg.gms.phenotype.PhenotypeService"),
                Residual("service@android:name", "org.microg.gms.places.GeoDataService", "org.microg.gms.places.GeoDataService"),
                Residual("service@android:name", "org.microg.gms.places.PlaceDetectionService", "org.microg.gms.places.PlaceDetectionService"),
                Residual("service@android:name", "org.microg.gms.playlog.PlayLogService", "org.microg.gms.playlog.PlayLogService"),
                Residual("service@android:name", "org.microg.gms.potokens.PoTokensService", "org.microg.gms.potokens.PoTokensService"),
                Residual("service@android:name", "org.microg.gms.provision.ProvisionService", "org.microg.gms.provision.ProvisionService"),
                Residual("service@android:name", "org.microg.gms.pseudonymous.PseudonymousIdService", "org.microg.gms.pseudonymous.PseudonymousIdService"),
                Residual("service@android:name", "org.microg.gms.recaptcha.RecaptchaService", "org.microg.gms.recaptcha.RecaptchaService"),
                Residual("service@android:name", "org.microg.gms.reminders.RemindersService", "org.microg.gms.reminders.RemindersService"),
                Residual("service@android:name", "org.microg.gms.safetynet.SafetyNetClientService", "org.microg.gms.safetynet.SafetyNetClientService"),
                Residual("service@android:name", "org.microg.gms.signin.SignInService", "org.microg.gms.signin.SignInService"),
                Residual("service@android:name", "org.microg.gms.tapandpay.TapAndPayService", "org.microg.gms.tapandpay.TapAndPayService"),
                Residual("service@android:name", "org.microg.gms.threadnetwork.ThreadNetworkService", "org.microg.gms.threadnetwork.ThreadNetworkService"),
                Residual("service@android:name", "org.microg.gms.udc.FacsCacheService", "org.microg.gms.udc.FacsCacheService"),
                Residual("service@android:name", "org.microg.gms.ui.AccountLocationSettingsService", "org.microg.gms.ui.AccountLocationSettingsService"),
                Residual("service@android:name", "org.microg.gms.usagereporting.UsageReportingService", "org.microg.gms.usagereporting.UsageReportingService"),
                Residual("service@android:name", "org.microg.gms.wallet.PaymentService", "org.microg.gms.wallet.PaymentService"),
                Residual("service@android:name", "org.microg.gms.wearable.WearableService", "org.microg.gms.wearable.WearableService"),
                Residual("service@android:name", "org.microg.gms.wearable.location.WearableLocationService", "org.microg.gms.wearable.location.WearableLocationService"),
            )
        }

    /** The metadata names that register an account or sync adapter; only [REGISTRATIONS] may use them. */
    val REGISTRATION_METADATA = frozenList("android.accounts.AccountAuthenticator", "android.content.SyncAdapter")

    // Counts of the input, checked before the sets.
    const val ALIAS_COUNT = 5
    val ACTIVITY_COUNT get() = since19(63, 64)
    const val SERVICE_COUNT = 122
    const val RECEIVER_COUNT = 23
    const val PROVIDER_COUNT = 13
    const val PERMISSION_COUNT = 25
    val REQUEST_COUNT get() = since19(65, 67)
    val OWNED_REQUEST_COUNT get() = since19(10, 11)
    val EXTERNAL_REQUEST_COUNT get() = since19(55, 56)
    const val PRIVATE_PROCESS_COUNT = 76
    const val TASK_AFFINITY_COUNT = 12
    val MANIFEST_ELEMENT_COUNT get() = since19(1361, 1364)

    /** The frozen sets of the [version] in force agree with the contract counts and with each other. */
    fun checkTables() {
        check(ACCOUNT_TYPE_PREFIX == ACCOUNT_TYPES.first() + ".") { "Account type prefix drift" }
        check(ALIASES.size == ALIAS_COUNT && ACTIVITIES.size == ACTIVITY_COUNT && SERVICES.size == SERVICE_COUNT)
        check(RECEIVERS.size == RECEIVER_COUNT && PROVIDERS.size == PROVIDER_COUNT && PROVIDER_AUTHORITIES.size == PROVIDER_COUNT)
        check(PERMISSIONS.size == PERMISSION_COUNT && OWNED_REQUESTS.size == OWNED_REQUEST_COUNT)
        check(EXTERNAL_REQUESTS.size == EXTERNAL_REQUEST_COUNT && OWNED_REQUEST_COUNT + EXTERNAL_REQUEST_COUNT == REQUEST_COUNT)
        check(RESIDUAL_ROWS.groupingBy { it.category }.eachCount() == RESIDUAL_NAMES)
        check(REGISTRATIONS.all { it.metadata in REGISTRATION_METADATA })
        check(RESIDUAL_ROWS.toSet().size == RESIDUAL_ROWS.size)
        check(PRIVATE_PROCESS_COMPONENTS.size == PRIVATE_PROCESS_COUNT && PRIVATE_PROCESS_COMPONENTS.all { it.value.startsWith(":") })
        check(TASK_AFFINITY_COMPONENTS.size + EMPTY_TASK_AFFINITY_COMPONENTS.size == TASK_AFFINITY_COUNT)
        check(ELEMENT_TOTALS.values.sum() == MANIFEST_ELEMENT_COUNT)
        check(REGISTRATIONS.all { xmlElementTotals(it.resource) == mapOf(it.root to 1) })
        check(CLICK_PATHS.size == CLICK_PATH_ROW_COUNT && CLICK_PATHS.all { xmlElementTotals(it.resource).isNotEmpty() })
        check(CLICK_PATHS.groupBy { it.resource }.values.all { paths -> paths.map { it.discriminator }.toSet().size == 1 })
        check(READ_ONLY_CLICK_PATH_RESOURCES.all { resource -> CLICK_PATHS.filter { it.resource == resource }.all { it.targetPackage == PACKAGE_ID_REFERENCE } })
    }
}

/** A guard attribute of a component. */
internal data class Guard(
    val tag: String,
    val component: String,
    val attribute: String,
    val permission: String,
)

/** An account registration of a service and the XML resource it names. */
internal data class Registration(
    val service: String,
    val metadata: String,
    val resource: String,
    val root: String,
    val accountType: String,
)

/**
 * A preference intent of a click-path XML resource: logical resource, tag path from the root, the attribute that
 * tells it from its siblings and its value, and its target package.
 */
internal data class ClickPath(
    val resource: String,
    val path: String,
    val discriminator: String,
    val value: String,
    val targetPackage: String,
)

/** A kept value of a component: tag, component name and value. */
internal data class ComponentValue(
    val tag: String,
    val component: String,
    val value: String,
)

/** A remaining value naming `com.google` or `org.microg`, see [Release.RESIDUAL_ROWS]. */
internal data class Residual(
    val category: String,
    val owner: String,
    val value: String,
)
