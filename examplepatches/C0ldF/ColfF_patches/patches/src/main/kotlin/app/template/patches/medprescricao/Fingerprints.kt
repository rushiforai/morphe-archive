package app.template.patches.medprescricao

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

private const val LOCAL_MODEL = "Lji/b0\$c;"
private const val DOMAIN_MODEL = "Lmi/j;"

// Local->domain subscription mapper:  SubscriptionRepositoryImpl.getSubscription()
// maps the stored local model (ji.b0$c, DataStore key "USER_SUBSCRIPTION_V7")
// through this static method. Null input (free user) returns null; every
// premium gate (IsSubscriptionActiveUseCase: model != null && active &&
// !expired) flows from this single result. Non-obfuscated defining class.
internal val SubscriptionMapperFingerprint = Fingerprint(
    definingClass = "Lbr/com/pebmed/medprescricao/v7/feature/subscription/core/data/f;",
    name = "a",
    returnType = DOMAIN_MODEL,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf(LOCAL_MODEL),
)
