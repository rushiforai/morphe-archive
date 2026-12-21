package app.bigyank.patches.shealth

import com.android.tools.smali.dexlib2.iface.Method

/**
 * Health 7.x fetches account IDs via ContentResolver on Samsung Account's
 * provider (SamsungAccountDataSourceImpl). Scan dex and stub that fetch
 * coroutine to return null.
 *
 * Null is what every released bundle produced on this path (and what was
 * device-verified): the old `AccountManager` redirect had its account-type
 * string rewritten by [replaceSigninPackageInDex], so it never found an account.
 */
internal fun stubAccountProviderFetchCalls() = stubMatches(
    classGate = { it.type.contains("SamsungAccountDataSourceImpl") },
    match = { _, method -> if (isAccountProviderFetchCall(method)) StubReturn.NULL else null },
)

private fun isAccountProviderFetchCall(method: Method): Boolean {
    if (method.name != "invokeSuspend") return false
    if (method.returnType != "Ljava/lang/Object;") return false
    if ("getSamsungAccountId" !in method.stringConstants()) return false
    return method.referencesMethod("ContentResolver", "call")
}
