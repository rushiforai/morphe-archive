package app.juankyyy.patches.waterminder

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/**
 * RevenueCat: EntitlementInfo.isActive() lee el campo isActive del servidor.
 * Forzarlo a true hace que todos los entitlements parezcan activos.
 */
object RevenueCatEntitlementActiveFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/EntitlementInfo;",
    name = "isActive",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        opcode(Opcode.IGET_BOOLEAN),
        opcode(Opcode.RETURN)
    )
)

/**
 * Superwall: SubscriptionStatus.isActive() es `this is Active`.
 * Forzarlo a true hace que la app crea que la suscripción está activa,
 * que es lo que observa WMApplication (SuperwallDelegate).
 */
object SuperwallSubscriptionActiveFingerprint : Fingerprint(
    definingClass = "Lcom/superwall/sdk/models/entitlements/SubscriptionStatus;",
    name = "isActive",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        opcode(Opcode.INSTANCE_OF),
        opcode(Opcode.RETURN)
    )
)

/**
 * Gates de la app (nombres ofuscados por R8, válidos para 5.10.10):
 * cada enum de features implementa Lk99.isPremiumFeature() con un switch
 * sobre ordinal() que marca algunas entradas como premium.
 * - Lbk8: tipos de recordatorio (INTERVAL, STATIC, WATER_LEVEL).
 * - Lle2: tipos de taza (MULTI_INGREDIENTS, NORMAL).
 * - Lq56: items del menú de ajustes (Export, HealthConnect, Reminders...).
 * Forzarlos a false trata todo como no-premium: sin candado y sin paywall.
 */
object ReminderTypePremiumFingerprint : Fingerprint(
    definingClass = "Lbk8;",
    name = "isPremiumFeature",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        opcode(Opcode.AGET),
        opcode(Opcode.RETURN)
    )
)

object CupTypePremiumFingerprint : Fingerprint(
    definingClass = "Lle2;",
    name = "isPremiumFeature",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        opcode(Opcode.AGET),
        opcode(Opcode.RETURN)
    )
)

object SettingsMenuPremiumFingerprint : Fingerprint(
    definingClass = "Lq56;",
    name = "isPremiumFeature",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        opcode(Opcode.AGET),
        opcode(Opcode.RETURN)
    )
)

// The same feature enums in 5.12, with new R8 names.
internal val featurePremiumFingerprints512 = listOf("Ltw9;", "Llo2;", "Lw57;").map { enumClass ->
    Fingerprint(
        definingClass = enumClass,
        name = "isPremiumFeature",
        returnType = "Z",
        parameters = listOf(),
        filters = listOf(opcode(Opcode.AGET), opcode(Opcode.RETURN))
    )
}

/**
 * PairIP: LicenseClient.checkLicense() es el punto único de entrada del
 * check de licencia de Play. Lo llama Application.attachBaseContext y
 * LicenseContentProvider.onCreate al arrancar. Anularlo (return-void)
 * evita el check local de instalador, la conexión al servicio de
 * licencias de Play, los reintentos y la pantalla de "Descarga esta app".
 */
object PairipLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        opcode(Opcode.CONST_STRING),
        opcode(Opcode.RETURN_VOID)
    )
)

/**
 * Gate central de compra: Lnu7.a() lee los flags locales is_app_purchased /
 * isRevenueCatPurchased / isPromoCodeActive de SharedPreferences. Lo llaman
 * 35+ sitios (MainActivity, ExportActivity, lanzadores del paywall...).
 * Forzarlo a true marca la app como comprada en todas partes.
 */
object PurchaseStateFingerprint : Fingerprint(
    definingClass = "Lnu7;",
    name = "a",
    returnType = "Z",
    parameters = listOf("Lyv7;"),
    filters = listOf(
        opcode(Opcode.CONST_STRING),
        opcode(Opcode.PACKED_SWITCH)
    )
)

internal object PurchaseState512Fingerprint : Fingerprint(
    definingClass = "Lu1j;",
    name = "t",
    returnType = "Z",
    parameters = listOf("Lr59;"),
    strings = listOf("is_app_purchased", "isRevenueCatPurchased", "isPromoCodeActive"),
    filters = listOf(opcode(Opcode.CONST_STRING), opcode(Opcode.PACKED_SWITCH))
)

/**
 * Toggle "Comprobación automática de actualizaciones" (Lrk.<init>):
 * inicializa su estado con getBoolean(key, true). Cambiamos el default a false.
 */
object UpdateCheckToggleFingerprint : Fingerprint(
    definingClass = "Lrk;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        opcode(Opcode.CONST_STRING),
        opcode(Opcode.INVOKE_INTERFACE)
    )
)

internal object UpdateCheckToggle512Fingerprint : Fingerprint(
    definingClass = "Lyl;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(),
    strings = listOf(UPDATE_CHECK_KEY),
    filters = listOf(opcode(Opcode.CONST_STRING), opcode(Opcode.INVOKE_INTERFACE))
)

/** MainActivity.onCreate: lee el ajuste para decidir si busca actualizaciones. */
object UpdateCheckOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/funnmedia/waterminder/screen/activity/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        opcode(Opcode.CONST_STRING),
        opcode(Opcode.INVOKE_STATIC)
    )
)

/** MainActivity.onResume: re-chequea el ajuste al volver a la app. */
object UpdateCheckOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/funnmedia/waterminder/screen/activity/MainActivity;",
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        opcode(Opcode.CONST_STRING),
        opcode(Opcode.INVOKE_STATIC)
    )
)
