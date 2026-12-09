package app.template.patches.clue

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * com/helloclue/userappmode/ProductTier – stable unobfuscated data class.
 * Fields: a:Z = hasCluePlus, b:String = analyticsValue
 *
 * R8 inlines ProductTier.a()Z (getHasCluePlus) into direct field reads
 * (iget-boolean ProductTier->a:Z) at 3 of 4 call sites (paywall gate,
 * session init persistence, and fake-subscription check).
 *
 * Patching ProductTier.<init>(ZLjava/lang/String;)V to force p1 = true before
 * iput-boolean covers both a()Z and every direct field read, without relying
 * on R8-minified method or field names.
 */
internal val ProductTierConstructorFingerprint = Fingerprint(
    definingClass = "Lcom/helloclue/userappmode/ProductTier;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Z", "Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

/**
 * com/helloclue/user/UserPreference.getIsSubscribed()Z – proto-generated accessor.
 *
 * Secondary gate: read directly by mp9 (UserPreference→User mapper).
 * Patching this ensures even if ProductTier is somehow null/bypassed,
 * the User object is always constructed with isSubscribed=true.
 */
internal val UserPreferenceIsSubscribedFingerprint = Fingerprint(
    definingClass = "Lcom/helloclue/user/UserPreference;",
    name = "getIsSubscribed",
    returnType = "Z",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)
