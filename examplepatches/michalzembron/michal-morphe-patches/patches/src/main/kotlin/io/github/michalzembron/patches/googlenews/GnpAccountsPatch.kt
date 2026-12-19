package io.github.michalzembron.patches.googlenews

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.getAllClassesWithStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * Based on sabopura/sabopura-morphe-patches v1.20.0 (GPLv3).
 *
 * GnpSdk (Google Notifications Platform) registers every Google account on the device for push
 * notifications and requests a notifications token for each. Under MicroG an app gets no token
 * until the user approves it, so every request posts an "Account ... requested by Google News"
 * notification. GnpSdk reads the accounts from one provider (a blocking and a suspend variant),
 * which logs a missing GET_ACCOUNTS permission before calling AccountManager.getAccountsByType.
 * Returning an empty list registers no device accounts, as when the app lacks GET_ACCOUNTS.
 * The app's own sign-in does not use this provider.
 */

private const val MISSING_PERMISSION_LOG =
    "Failed to get accounts using AccountManager, missing permission GET_ACCOUNTS"
private val ACCOUNT_LIST_TYPES = setOf("Ljava/util/List;", "Ljava/lang/Object;")

@Suppress("unused")
val googleNewsGnpAccountsPatch = patch(
    name = "Disable device account notification sync",
    description = "Stops the notification SDK from requesting a token for every Google account on the " +
        "device, which under MicroG shows an \"Account ... requested by Google News\" notification per " +
        "account. Account-bound push notifications are no longer registered.",
) {
    compatibleWith(GOOGLE_NEWS)

    execute {
        val providers = getAllClassesWithStrings()
            .filter { classDef -> classDef.methods.any { it.isDeviceAccountProvider() } }
            .flatMap { classDef -> mutableClassDefBy(classDef).methods.filter { it.isDeviceAccountProvider() } }
        if (providers.isEmpty()) throw PatchException("GnpSdk device account provider not found")

        providers.forEach { it.returnEmptyList() }
        logger.info("GnpSdk: emptied ${providers.size} device account provider method(s)")
    }
}

private fun Method.isDeviceAccountProvider(): Boolean {
    val references = implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference }
        ?: return false
    return references.any { it is StringReference && it.string == MISSING_PERMISSION_LOG } &&
        references.any { it is MethodReference && it.name == "getAccountsByType" }
}

private fun MutableMethod.returnEmptyList() {
    val where = "$definingClass->$name"
    if (returnType !in ACCOUNT_LIST_TYPES) throw PatchException("Unexpected return type $returnType in $where")

    val parameterRegisters = parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    // v0 must be a local register, not a parameter.
    if (implementation!!.registerCount <= parameterRegisters) throw PatchException("No free register in $where")

    addInstructions(
        0,
        """
            invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
            move-result-object v0
            return-object v0
        """,
    )
}
