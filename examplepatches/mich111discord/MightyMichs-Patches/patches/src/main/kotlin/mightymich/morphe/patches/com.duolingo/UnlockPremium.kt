package mightymich.morphe.patches.com.duolingo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Unlock Duolingo Super / Max with MightyMich options (hxreborn-style gates).
 *
 * Menu: options in Morphe Manager (our UI) — Unlock Super, Unlock Max, Full energy.
 * Anchors: User isPaid/hasPlus/hasMax, SubscriberLevel, EnergyConfig, LoggedIn(user=.
 * Soft-success. Max Video Call may still need the server.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks Super and/or Max flags and optional full energy. " +
        "Configure via MightyMich options. Soft-success.",
    default = true,
) {
    compatibleWith(DuolingoCompatibility.DUOLINGO)
    dependsOn(addModsSettingsEntryPatch)

    val unlockSuper by booleanOption(
        key = "unlockSuper",
        default = true,
        title = "Unlock Super",
        description = "Force Super / hasPlus / isPaid style flags.",
    )

    val unlockMax by booleanOption(
        key = "unlockMax",
        default = true,
        title = "Unlock Max",
        description = "Force hasMax / Gold-tier flags. Video Call may still fail online.",
    )

    val fullEnergy by booleanOption(
        key = "fullEnergy",
        default = true,
        title = "Full energy",
        description = "Force local EnergyConfig values high.",
    )

    execute {
        val doSuper = unlockSuper == true
        val doMax = unlockMax == true
        val doEnergy = fullEnergy == true
        if (!doSuper && !doMax && !doEnergy) return@execute

        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """
        var hits = 0
        val seen = mutableSetOf<String>()

        val markers = listOf(
            "LoggedIn(user=",
            "Lcom/duolingo/data/user/User;",
            "SubscriberLevel",
            "hasSubscription",
            "hasPlus",
            "hasMax",
            "isPaid",
            "EnergyConfig",
            "getEnergyConfig",
        )

        val superNames = setOf(
            "isPaid",
            "hasPlus",
            "hasSubscription",
            "isPremium",
            "isSuper",
            "isSubscribed",
            "getIsPaid",
            "getHasPlus",
            "isPremiumSubscriber",
        )
        val maxNames = setOf(
            "hasMax",
            "isMax",
            "getHasMax",
            "isGold",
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
                        val isSuperGate = n in superNames ||
                            nl == "ispaid" || nl == "hasplus" ||
                            nl.contains("hassubscription") ||
                            (nl.contains("premium") && nl.startsWith("is")) ||
                            (nl.contains("super") && nl.startsWith("is"))
                        val isMaxGate = n in maxNames ||
                            nl == "hasmax" ||
                            (nl.contains("gold") && nl.startsWith("is") && !nl.contains("league"))

                        when {
                            doSuper && isSuperGate -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                            doMax && isMaxGate -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }

        if (doEnergy) {
            val energyDefs = try {
                classDefByStrings("EnergyConfig")
            } catch (_: Exception) {
                emptyList()
            }
            for (def in energyDefs) {
                if (!def.type.contains("EnergyConfig")) continue
                if (AccessFlags.INTERFACE.isSet(def.accessFlags)) continue
                val clazz = try {
                    mutableClassDefBy(def)
                } catch (_: Exception) {
                    continue
                }
                for (method in clazz.methods) {
                    if (method.returnType != "I") continue
                    if (method.parameterTypes.isNotEmpty()) continue
                    if (AccessFlags.ABSTRACT.isSet(method.accessFlags)) continue
                    val nl = method.name.lowercase()
                    if (nl.contains("energy") || nl.length <= 2) {
                        try {
                            method.addInstructions(
                                0,
                                """
                                    const/16 v0, 0x7fff
                                    return v0
                                """,
                            )
                            hits++
                        } catch (_: Exception) {
                        }
                    }
                }
            }
        }
        // Soft-success
    }
}
