package app.template.patches.foodmandu.ads

import app.morphe.patcher.Fingerprint

/*
 * AdvertisingIdClient.a(Context) returns the Google Advertising ID Info.
 * Returning a spoofed Info avoids GAID collection and tracking.
 */
object AdvertisingIdClientGetInfoFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient;",
    name = "a",
    returnType = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;",
    parameters = listOf("Landroid/content/Context;"),
)
