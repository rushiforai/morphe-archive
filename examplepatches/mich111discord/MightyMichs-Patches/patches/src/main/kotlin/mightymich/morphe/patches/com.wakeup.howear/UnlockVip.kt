package mightymich.morphe.patches.com.wakeup.howear

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Wearfit Pro (com.wakeup.howear) — Unlock VIP / member (issue #87).
 *
 * Analyzed on hw_5.6.22:
 *  - isVip / isVipUser boolean gates
 *  - Member free download UI: view_member_free_download
 *  - VIP APIs: vip/members/getMembersUserInfo, updateMemberExpiredVipView
 *
 * Soft-success. Server-side order validation may still apply for paid dials.
 */
@Suppress("unused")
val unlockVipPatch = bytecodePatch(
    name = "Unlock VIP",
    description = "Forces local VIP / member flags (isVip, isVipUser) so Wearfit Pro " +
        "treats the account as subscribed. Soft-success on 5.6.22.",
    default = true,
) {
    compatibleWith(WearfitProCompatibility.WEARFIT_PRO)

    execute {
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """
        val returnFalse = """
            const/4 v0, 0x0
            return v0
        """
        var hits = 0
        val seen = mutableSetOf<String>()

        val markers = listOf(
            "isVipUser",
            "isVip",
            "MembersUserInfo",
            "getMembersUserInfo",
            "updateMemberExpiredVipView",
            "view_member_free_download",
            "layout_dial_member_free_download",
            "weafit_vip_member_title",
            "userAiMember",
            "MemberType",
            "vip/members/",
        )

        for (marker in markers) {
            val defs = try {
                classDefByStrings(marker)
            } catch (_: Exception) {
                emptyList()
            }
            for (def in defs) {
                if (!seen.add(def.type)) continue
                val t = def.type
                if (t.startsWith("Landroid") || t.startsWith("Landroidx") ||
                    t.startsWith("Ljava") || t.startsWith("Lkotlin") ||
                    t.startsWith("Lcom/google") || t.startsWith("Lcom/facebook")
                ) {
                    continue
                }
                if (AccessFlags.INTERFACE.isSet(def.accessFlags)) continue

                val clazz = try {
                    mutableClassDefBy(def)
                } catch (_: Exception) {
                    continue
                }

                for (method in clazz.methods) {
                    if (AccessFlags.ABSTRACT.isSet(method.accessFlags)) continue
                    if (AccessFlags.NATIVE.isSet(method.accessFlags)) continue
                    if (method.parameterTypes.size > 1) continue
                    if (method.returnType != "Z") continue

                    val n = method.name
                    val nl = n.lowercase()
                    try {
                        when {
                            n == "isVip" || n == "isVipUser" || n == "getIsVip" ||
                                nl == "isvip" || nl == "isvipuser" ||
                                nl.contains("isvip") || nl.contains("ismember") ||
                                nl.contains("ispremium") || nl.contains("hasvip") ||
                                nl.contains("ispro") || nl.contains("ismembervalid") -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                            nl.contains("isexpired") || nl.contains("memberexpired") ||
                                nl.contains("vipexpired") || nl.contains("needpay") ||
                                nl.contains("needvip") -> {
                                method.addInstructions(0, returnFalse)
                                hits++
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }
}
