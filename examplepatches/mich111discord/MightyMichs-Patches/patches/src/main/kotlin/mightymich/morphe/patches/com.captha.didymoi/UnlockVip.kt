package mightymich.morphe.patches.com.captha.didymoi

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * HiTV (com.captha.didymoi) — Unlock VIP / Premium (issue #100).
 *
 * Flutter + IJM packing. Client VIP state:
 *   userVipInfo, userVipInfoJson, vipLevel, UserType, UM_Key_UserType
 * Film unlock:
 *   unlockFilm, FILMUNLOCK, isShareUnlock, limitedTimeFree
 *
 * Soft-success. Prefer also enabling "Free Unlimited Watch".
 */
@Suppress("unused")
val unlockVipPatch = bytecodePatch(
    name = "Unlock VIP",
    description = "Forces local VIP / member / premium and film-unlock gates. " +
        "Soft-success on packed Flutter builds.",
    default = true,
) {
    compatibleWith(HiTVCompatibility.HITV)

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
            "userVipInfo",
            "userVipInfoJson",
            "vipLevel",
            "vipLevelId",
            "UserType",
            "UM_Key_UserType",
            "isVip",
            "isVIP",
            "isMember",
            "isPremium",
            "GET VIP",
            "vip_rights",
            "refreshVIPInfo",
            "otherVip",
            "redeem_membership_code",
            "unlockFilm",
            "FILMUNLOCK",
            "isShareUnlock",
            "limitedTimeFree",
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
                    if (method.returnType != "Z") continue
                    if (method.parameterTypes.size > 1) continue

                    val n = method.name
                    val nl = n.lowercase()
                    try {
                        when {
                            n in setOf(
                                "isVip", "isVIP", "isVipUser", "getIsVip", "isMember",
                                "isPremium", "hasVip", "hasVIP", "isSubscribed", "isUnlocked",
                            ) ||
                                nl == "isvip" || nl.contains("isvip") ||
                                nl.contains("vipuser") || nl.contains("ismember") ||
                                nl.contains("ispremium") || nl.contains("hasvip") ||
                                nl.contains("isunlocked") || nl.contains("limitedtimefree") ||
                                nl.contains("canplay") || nl.contains("canwatch") -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                            nl.contains("islocked") || nl.contains("needpay") ||
                                nl.contains("needunlock") || nl.contains("isshareunlock") ||
                                nl.contains("needvip") || nl.contains("viponly") -> {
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
