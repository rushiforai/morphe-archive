// patches/src/main/kotlin/me/toidicakhia/patches/shared/gms/GmsConstants.kt
package me.toidicakhia.patches.shared.gms

internal object GmsConstants {
    const val GMS_CORE_VENDOR_GROUP_ID = "app.revanced"
    const val GMS_CORE_PACKAGE_NAME = "$GMS_CORE_VENDOR_GROUP_ID.android.gms"

    val QUERIES_PACKAGES = listOf(
        GMS_CORE_PACKAGE_NAME,
        "com.mgoogle.android.gms",
        "org.microg.gms",
    )

    val PERMISSIONS = setOf(
        "com.google.android.c2dm.permission.RECEIVE",
        "com.google.android.c2dm.permission.SEND",
        "com.google.android.gms.auth.api.phone.permission.SEND",
        "com.google.android.gms.auth.api.signin.permission.REVOCATION_NOTIFICATION",
        "com.google.android.gms.permission.AD_ID",
        "com.google.android.gms.permission.AD_ID_NOTIFICATION",
        "com.google.android.googleapps.permission.GOOGLE_AUTH",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.cp",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.local",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.mail",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.writely",
        "com.google.android.gtalkservice.permission.GTALK_SERVICE",
        "com.google.android.providers.gsf.permission.READ_GSERVICES",
    )

    val ACTIONS = setOf(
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
        "com.google.android.gms.ads.identifier.service.START",
        "com.google.android.gms.auth.account.authapi.START",
        "com.google.android.gms.auth.account.authenticator.auto.service.START",
        "com.google.android.gms.auth.account.authenticator.chromeos.START",
        "com.google.android.gms.auth.account.authenticator.tv.service.START",
        "com.google.android.gms.auth.account.data.service.START",
        "com.google.android.gms.auth.account.workaccount.START",
        "com.google.android.gms.auth.api.accounttransfer.service.START",
        "com.google.android.gms.auth.api.credentials.PICKER",
        "com.google.android.gms.auth.api.credentials.service.START",
        "com.google.android.gms.auth.api.identity.service.authorization.START",
        "com.google.android.gms.auth.api.identity.service.credentialsaving.START",
        "com.google.android.gms.auth.api.identity.service.signin.START",
        "com.google.android.gms.auth.api.phone.service.InternalService.START",
        "com.google.android.gms.auth.api.phone.service.SmsRetrieverApiService.START",
        "com.google.android.gms.auth.api.signin.service.START",
        "com.google.android.gms.auth.be.appcert.AppCertService",
        "com.google.android.gms.auth.blockstore.restorecredential.service.START_RESTORE_CRED",
        "com.google.android.gms.auth.blockstore.service.START",
        "com.google.android.gms.auth.config.service.START",
        "com.google.android.gms.auth.cryptauth.cryptauthservice.START",
        "com.google.android.gms.auth.GOOGLE_SIGN_IN",
        "com.google.android.gms.auth.login.LOGIN",
        "com.google.android.gms.auth.service.START",
        "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
        "com.google.android.gms.common.service.START",
        "com.google.android.gms.common.telemetry.notification.service.START",
        "com.google.android.gms.common.telemetry.service.START",
        "com.google.android.gms.fido.fido2.privileged.START",
        "com.google.android.gms.fido.fido2.regular.START",
        "com.google.android.gms.fido.fido2.zeroparty.START",
        "com.google.android.gms.identity.service.BIND",
        "com.google.android.gms.identitycredentials.service.START",
        "com.google.android.gms.location.reporting.service.START",
        "com.google.android.location.internal.GoogleLocationManagerService",
        "com.google.android.gms.measurement.START",
        "com.google.android.gms.phenotype.service.START",
        "com.google.android.gms.signin.service.START",
        "com.google.iid.TOKEN_REQUEST",
    )

    // AndroidX Credentials Google ID token credential option type. The
    // GmsCore chooser/provider compares the option type against a constant
    // built from its own BASE_PACKAGE_NAME (e.g.
    // "app.revanced.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL"),
    // so the stock "com.google..." type must be rewritten to the vendor
    // prefix or sign-in finishes immediately with NoCredentialException
    // ("Unsupported type") before any account is consulted. The bundle
    // keys (BUNDLE_KEY_SERVER_CLIENT_ID etc.) are intentionally NOT
    // rewritten: GmsCore reads them under their stock "com.google..."
    // names, and the SIWG subtype constant is likewise stock.
    val CREDENTIAL_TYPES = setOf(
        "com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL",
    )

    val AUTHORITIES = setOf(
        "com.google.android.gms.auth.accounts",
        "com.google.android.gms.chimera",
        "com.google.android.gms.fonts",
        "com.google.android.gms.phenotype",
        "com.google.android.gsf.gservices",
        "com.google.android.gsf.subscribedfeeds",
        "com.google.settings",
    )
}
