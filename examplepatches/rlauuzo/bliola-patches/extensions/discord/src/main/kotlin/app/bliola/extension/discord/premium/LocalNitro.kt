// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.premium

import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.Phoenix
import app.reseam.discord.phoenix.gateway.Gateway
import app.reseam.discord.phoenix.gateway.Ready
import app.reseam.discord.phoenix.gateway.UserUpdate
import app.reseam.discord.phoenix.rest.GetCurrentUser
import app.reseam.discord.phoenix.rest.Rest
import app.reseam.discord.phoenix.ui.Views
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean
import org.json.JSONObject

// Grants only the perk bits of the enabled features and leaves the premium type alone, so every other
// Nitro feature stays locked and shows no upsell.
internal object LocalNitro {
    const val STREAM_MID_QUALITY = 9
    const val STREAM_HIGH_QUALITY = 10
    const val CLIENT_THEMES = 17

    private const val NITRO_CLASSIC = 1
    private const val NITRO = 2
    private const val NITRO_BASIC = 3

    private class Grant(val switch: Switch, val perks: IntArray)

    private val grants = CopyOnWriteArrayList<Grant>()
    private val serverGranted = ConcurrentHashMap.newKeySet<Int>()
    private val perksKnown = AtomicBoolean()
    private val installed = AtomicBoolean()

    @Volatile
    private var premiumType = 0

    /** Whether Discord's server perks have been observed in this session. */
    fun hasKnownPerks(): Boolean = perksKnown.get()

    /** Whether Discord's server natively granted [perk] without a promotional restriction. */
    fun hasServerPerk(perk: Int): Boolean = perksKnown.get() && perk in serverGranted

    /** Whether the account natively has Nitro client themes (either via perk bit or full Nitro). */
    fun hasRealClientThemes(): Boolean = hasServerPerk(CLIENT_THEMES) || hasFullNitro()

    /** Whether the account has a real full Nitro subscription. */
    fun hasFullNitro(): Boolean = premiumType == NITRO

    /** Whether the account has any real Nitro subscription (Classic, Nitro, or Nitro Basic). */
    fun hasAnyNitro(): Boolean =
        premiumType == NITRO_CLASSIC || premiumType == NITRO || premiumType == NITRO_BASIC

    /** Whether the account has Nitro or Nitro Basic, which both include custom stickers and app icons. */
    fun hasNitroOrBasic(): Boolean = premiumType == NITRO || premiumType == NITRO_BASIC

    fun ensureTracking() {
        if (!installed.compareAndSet(false, true)) return
        Phoenix.ungated {
            Gateway.edit(Ready) { ready ->
                val hadPerks = perksKnown.getAndSet(false)
                val previousPerks = HashSet(serverGranted)
                serverGranted.clear()
                val user = ready.json.optJSONObject("user")
                val previousType = premiumType
                premiumType = user?.optInt("premium_type", 0) ?: 0
                user?.let { grant(it) }
                if (premiumType != previousType || perksKnown.get() != hadPerks || serverGranted != previousPerks) {
                    Views.refresh()
                }
            }
            Gateway.edit(UserUpdate) { observeAndGrant(it.json) }
            Rest.onResponse(GetCurrentUser) { observeAndGrant(it.body.json) }
        }
    }

    fun enableFor(switch: Switch, vararg perks: Int) {
        grants += Grant(switch, perks)
        ensureTracking()
    }

    internal fun resetForTest() {
        perksKnown.set(false)
        serverGranted.clear()
        premiumType = 0
    }

    private fun observeAndGrant(user: JSONObject) {
        var changed = false
        if (user.has("premium_type")) {
            val previous = premiumType
            premiumType = user.optInt("premium_type", 0)
            changed = premiumType != previous
        }
        if (grant(user) || changed) Views.refresh()
    }

    private fun grant(user: JSONObject): Boolean {
        val store = user.optJSONObject("perks") ?: return false
        val words = store.optJSONArray("active_perks_bitmask") ?: return false
        val config = store.optJSONObject("config_by_perk")
        var perksChanged = false
        for (grant in grants) {
            for (perk in grant.perks) {
                val index = perk / 64
                val mask = 1L shl (perk % 64)
                val serverHas = index < words.length() && (words.getLong(index) and mask) != 0L &&
                        config?.has(perk.toString()) != true
                val updated = if (serverHas) serverGranted.add(perk) else serverGranted.remove(perk)
                if (updated) perksChanged = true
                if (!grant.switch.enabled) continue
                while (words.length() <= index) words.put(0L)
                words.put(index, words.getLong(index) or mask)
                // A promotion can grant a perk limited to one option, which would keep the rest locked.
                config?.remove(perk.toString())
            }
        }
        val becameKnown = !perksKnown.getAndSet(true)
        return perksChanged || becameKnown
    }
}
