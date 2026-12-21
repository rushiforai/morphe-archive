// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.sharing

import android.content.Context
import app.bliola.extension.discord.settings.application
import app.reseam.discord.phoenix.gateway.Gateway
import app.reseam.discord.phoenix.gateway.Ready

/**
 * Deletes the login that releases before Discord 359.20 copied for React Native's share page. Call it before Phoenix
 * starts.
 */
internal fun deleteLoginCopy() {
    // Phoenix imports a login React Native left in the same place, so it goes only once Phoenix is signed in.
    Gateway.on(Ready) {
        application.getSharedPreferences("FastCacheStore", Context.MODE_PRIVATE).edit().remove("token").apply()
        true
    }
}
