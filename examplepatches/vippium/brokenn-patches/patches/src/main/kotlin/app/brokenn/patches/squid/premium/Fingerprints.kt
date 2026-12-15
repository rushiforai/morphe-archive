package app.brokenn.patches.squid.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

private const val STORE_ARRAY =
    "[Lcom/steadfastinnovation/android/projectpapyrus/billing/PurchaseLibrary\$Store;"

internal object PurchaseLookupFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", STORE_ARRAY),
    filters = listOf(
        methodCall(
            "Lcom/steadfastinnovation/android/projectpapyrus/billing/PurchaseLibrary;->i" +
                "(Ljava/lang/String;$STORE_ARRAY)Z",
        ),
    ),
)
