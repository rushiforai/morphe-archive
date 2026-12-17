@file:JvmName("NetworkCapabilities")

package app.morphe.extension.network.morphe.android.net

import android.net.NetworkCapabilities

@Suppress("unused")
fun hasTransport(
    self: NetworkCapabilities,
    transportType: Int,
) = transportType != NetworkCapabilities.TRANSPORT_VPN && self.hasTransport(transportType)
