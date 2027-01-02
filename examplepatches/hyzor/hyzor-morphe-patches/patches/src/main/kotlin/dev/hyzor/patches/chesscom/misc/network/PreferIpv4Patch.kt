/*
 * Copyright 2026 Showshin
 * https://github.com/Showshin/Showshin-Patches
 *
 * Ported into hyzor's chess.com patches (GPL-3.0).
 */

package dev.hyzor.patches.chesscom.misc.network

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import dev.hyzor.patches.chesscom.misc.settings.settingsPatch
import dev.hyzor.patches.chesscom.shared.Constants
import dev.hyzor.patches.chesscom.shared.markFeaturePatched

private const val NETWORK = "${Constants.EXTENSION_PACKAGE}/misc/Network;"
private const val OKHTTP_DNS_ERR = "Broken system behaviour for dns lookup of "

/** 4.10.42 has two raw OkHttp system lookups: OkHttp's Dns.SYSTEM and Approov's DNS. */
private const val EXPECTED_HOOKS = 2

private fun Method.isRawSystemDnsLookup(): Boolean {
    if (AccessFlags.STATIC.isSet(accessFlags)) return false
    if (name != "lookup" || returnType != "Ljava/util/List;") return false
    if (parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;")) return false
    val instructions = implementation?.instructions ?: return false
    var hasOkHttpError = false
    var handlesIpv6 = false
    for (instruction in instructions) {
        val ref = (instruction as? ReferenceInstruction)?.reference ?: continue
        if (ref is StringReference && ref.string == OKHTTP_DNS_ERR) hasOkHttpError = true
        // Chess.com's own PubSub DNS wrapper handles IPv6 and sticky IP pinning itself.
        if (ref is TypeReference && ref.type == "Ljava/net/Inet6Address;") handlesIpv6 = true
    }
    return hasOkHttpError && !handlesIpv6
}

@Suppress("unused")
val preferIpv4Patch = patch(
    name = "Prefer IPv4",
    description = "Tries IPv4 before IPv6 (keeping IPv6 as fallback) in OkHttp's system DNS lookup " +
        "and Lichess requests. Prevents 10-50 second loading stalls on networks with broken IPv6 " +
        "routes. Off by default in hyzor's Patches; it changes network behavior.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("preferIpv4Patched")

        val targets = classDefByStrings(OKHTTP_DNS_ERR)
            .filterNot { it.type.startsWith(Constants.EXTENSION_PACKAGE) }
            .filter { classDef -> classDef.methods.any { it.isRawSystemDnsLookup() } }
        val matched = targets.sumOf { classDef -> classDef.methods.count { it.isRawSystemDnsLookup() } }
        if (matched != EXPECTED_HOOKS) {
            throw PatchException(
                "Prefer IPv4 expected $EXPECTED_HOOKS OkHttp DNS lookup methods on 4.10.42, " +
                    "found $matched; the lookup shape moved in this build",
            )
        }

        // Insert at index 0 instead of inside the existing try block: D8/R8 reuses the hostname
        // parameter register for the List result right before return-object, so inserting a
        // throwing invoke after move-result-object creates an exception edge that fails ART verify.
        var hooked = 0
        for (target in targets) {
            val mutableClass = mutableClassDefBy(target)
            for (method in mutableClass.methods) {
                if (!method.isRawSystemDnsLookup()) continue
                method.addInstructions(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $NETWORK->lookup(Ljava/lang/String;)Ljava/util/List;
                        move-result-object v0
                        return-object v0
                    """,
                )
                hooked++
            }
        }
        if (hooked != EXPECTED_HOOKS) {
            throw PatchException(
                "Prefer IPv4 hooked $hooked of $EXPECTED_HOOKS OkHttp DNS lookup methods; " +
                    "check the lookup method shape",
            )
        }
    }
}
