package app.template.patches.wps

import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.security.MessageDigest

// Opcode-shape baseline of all 20 methods this patch can edit. Hashes were
// calibrated against stock 26.12.1 b1661 using the same method that reproduces
// all 19 known 26.11.2 b1653 hashes. This is a conservative legacy-state guard,
// not a cryptographic identity check or a complete code-equivalence test.
private val stockShapes = listOf(
    Triple("Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;", "getAllMemberList()Ljava/util/ArrayList;", "901fff6ceb2a212c890c0abd91673726caee5af6338ad3fbd1b5deea6d88cae1"),
    Triple("Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;", "checkFromCache(Ljava/lang/String;)Z", "60aa9cb724bd1f16c93ff8098ffe9945b060653f38470beed5c9861eca387803"),
    Triple("Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;", "getMemberLevel()Ljava/lang/String;", "b029678d94189dac19e970ca46b98fde05679d92669f983002c0003d32a85d8d"),
    Triple("Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;", "isBasicVip()Z", "370114ae000e621401aefec4c27dd7afa14487643fccd85b41859f9f5bb58711"),
    Triple("Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;", "isSeniorVip()Z", "370114ae000e621401aefec4c27dd7afa14487643fccd85b41859f9f5bb58711"),
    Triple("Lcn/wps/moffice/privilege/EnVasPrivilegeUtil;", "f()Z", "4618d833f27afdfa2f73ca196b40adacefdaa848f7b04d1c7d1a85fe99dab57f"),
    Triple("Lcn/wps/moffice/privilege/EnVasPrivilegeUtil;", "g(Ljava/lang/String;)Z", "50473eb7bf71908d062a4f15863fc63241b7bf4e55916421b728013e60ced594"),
    Triple("Lcn/wps/moffice/privilege/EnVasPrivilegeUtil;", "h()Z", "204721232a4da5aa31799f1125c33df3e5251f669a0d5efa9f29778ca4c1d7b6"),
    Triple("Lcn/wps/moffice/vas/privilege/biz/interceptor/PrivilegeInterceptor;", "a(Lcn/wps/moffice/vas/privilege/intercept/InterceptorChain;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "013a090af12497e34e17b230d92ca6968b2fef9ceb40d02d77ba3991be030446"),
    Triple("Lcn/wps/moffice/KEnVasAssembly;", "hasPremiumVipPrivilege()Z", "2e36140764df4d295349bc9a322d6e8327afb47206562a0f3d103ff9d5dcc54f"),
    Triple("Lcn/wps/moffice/KEnVasAssembly;", "isPremiumVipMember()Z", "4618d833f27afdfa2f73ca196b40adacefdaa848f7b04d1c7d1a85fe99dab57f"),
    Triple("Lcn/wps/moffice/KEnVasAssembly;", "isProVipMember()Z", "4618d833f27afdfa2f73ca196b40adacefdaa848f7b04d1c7d1a85fe99dab57f"),
    Triple("Lcn/wps/moffice/MofficeDelegateImpl;", "isAdPrivilege()Z", "aa41e3d1b6757468a0ad344108e65398c5f180f3d1acc75aeab36806ed025a97"),
    Triple("Lpe4;", "run()V", "b3b7f5038ec1070a0ecc9f02c7ab4aab3f365d3663d1974a4804e9fe16f92145"),
    Triple("Lcn/wps/moffice/firebase/SignatureUtils;", "a(Landroid/content/Context;)Z", "410b487a73b9132d51df9b4d11a0eb8f317c3874a3e868fb36aa0ea8ce8449d6"),
    Triple("Lcn/wps/moffice/common/ADUtil;", "l()Z", "02effb82dbd00de8cf35b4ec85e678311775351773193adeae3735393f0674a1"),
    Triple("Lcn/wps/moffice/common/upgradetipsbar/UpgradeOrExpandTipsBarProcessor;", "e(Landroid/os/Bundle;Lcn/wps/moffice/common/tooltip/CheckShowCallback;)V", "2b9ab7c93692ce177a1052d6634d73f80c83422291d0f4fe7b482218f30abc71"),
    Triple("Lcn/wps/moffice/main/scan/bridge/PluginGlobalImpl;", "j(Landroid/app/Activity;Ljava/lang/String;Ljava/lang/Runnable;Ljava/lang/Runnable;)V", "01229fc47bcb83ac7d9d17cfc90d4d59aabc524b2733c0040ec0075f76ff6aa4"),
    Triple("Lcn/wps/moffice/scan/a/common/MemberHelper\$Companion;", "c(Landroid/app/Activity;Ljava/lang/String;Lkotlin/coroutines/jvm/internal/ContinuationImpl;)Ljava/lang/Object;", "e18e25f9b4f733f72a643e25310fcdbd322496378e25da9f667aff98e649f4a7"),
    Triple("Lcn/wps/moffice/main/file/compress/view/CompressedBatchSharingView\$2;", "noHasPrivilege(I)V", "046b1c4eb4b7b139e28c2863d2766a879535e1a02abf7001db0a075a484865c1"),
 )

private fun BytecodePatchContext.wpsShapesMatch(
    shapes: List<Triple<String, String, String>>,
    acceptPromoClutterEdits: Boolean = false,
): Boolean = try {
    shapes.all { (owner, signature, expected) ->
        val cls = classDefByOrNull(owner) ?: return@all false
        val candidates = cls.methods.filter { method ->
            val descriptor = method.name + "(" + method.parameterTypes.joinToString("") + ")" + method.returnType
            descriptor == signature
        }.toList()
        if (candidates.size != 1) return@all false
        val method = candidates.single()
        val impl = method.implementation ?: return@all false
        val instructions = impl.instructions.toList()
        val text = buildString {
            for (instruction in instructions) append(instruction.opcode.name).append(':').append(instruction.codeUnits).append(';')
        }
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }
        digest == expected || (acceptPromoClutterEdits && method.isKnownPromoClutterReplacement(owner, signature))
    }
} catch (_: Throwable) { false }

/**
 * The ad/promo patch intentionally rewrites three methods that the premium
 * legacy-state guard also fingerprints. Accept only its exact constant-body
 * replacements here, while retaining the stock-shape checks for every other
 * premium anchor. This allows a promo-only GinArena build to be upgraded by
 * applying the full bundle, without accepting arbitrary modified WPS APKs.
 */
private fun com.android.tools.smali.dexlib2.iface.Method.isKnownPromoClutterReplacement(
    owner: String,
    signature: String,
): Boolean {
    val instructions = implementation?.instructions?.toList() ?: return false
    return when {
        owner == "Lcn/wps/moffice/MofficeDelegateImpl;" && signature == "isAdPrivilege()Z" ->
            instructions.isBooleanReturnOf(1)
        owner == "Lcn/wps/moffice/common/ADUtil;" && signature == "l()Z" ->
            instructions.isBooleanReturnOf(1)
        owner == "Lcn/wps/moffice/common/upgradetipsbar/UpgradeOrExpandTipsBarProcessor;" &&
            signature == "e(Landroid/os/Bundle;Lcn/wps/moffice/common/tooltip/CheckShowCallback;)V" -> {
            instructions.size == 3 &&
                instructions[0].opcode == Opcode.CONST_4 &&
                (instructions[0] as? NarrowLiteralInstruction)?.narrowLiteral == 0 &&
                instructions[1].opcode == Opcode.INVOKE_INTERFACE &&
                ((instructions[1] as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == "Lcn/wps/moffice/common/tooltip/CheckShowCallback;" &&
                        ref.name == "onResult" && ref.parameterTypes.map { it.toString() } == listOf("Z") &&
                        ref.returnType == "V"
                } == true &&
                instructions[2].opcode == Opcode.RETURN_VOID
        }
        else -> false
    }
}

private fun List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>.isBooleanReturnOf(value: Int): Boolean {
    if (size != 2 || this[0].opcode != Opcode.CONST_4 || this[1].opcode != Opcode.RETURN) return false
    val literal = this[0] as? NarrowLiteralInstruction ?: return false
    val resultRegister = this[0] as? OneRegisterInstruction ?: return false
    val returnRegister = this[1] as? OneRegisterInstruction ?: return false
    return literal.narrowLiteral == value && resultRegister.registerA == returnRegister.registerA
}

internal fun BytecodePatchContext.wpsPremiumStockShapesMatch() =
    wpsShapesMatch(stockShapes, acceptPromoClutterEdits = true)

internal fun BytecodePatchContext.wpsMicrogStockShapesMatch() = wpsShapesMatch(listOf(
    Triple("Lcom/google/android/gms/common/GooglePlayServicesUtilLight;", "ensurePlayServicesAvailable(Landroid/content/Context;I)V", "80ff02cc3025414ba88ea1de4725a28c15daf73ba055fdaedfeec9f253a646b9"),
    Triple("Lcom/google/android/gms/common/GooglePlayServicesUtilLight;", "isGooglePlayServicesAvailable(Landroid/content/Context;I)I", "3062497fe7743675bebaf38daf4282b35292fd14b1d189fe8e45a2714333f598"),
))
