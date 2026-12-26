package app.morphe.extension.shared.patches.toolkit

/** What the phone is connected through, as far as the cost of data goes. */
internal enum class Link(val description: String) {
    NONE("not connected"),
    WIFI("on Wi-Fi"),

    /** Wi-Fi marked as metered, such as another phone's hotspot: it spends mobile data too. */
    LIMITED_WIFI("on a metered Wi-Fi, such as a hotspot"),
    MOBILE("on mobile data"),
}

/** What "Wi-Fi only" lets happen on each kind of connection. */
internal object WifiOnly {
    enum class Uploads {
        GO,

        /** Nothing is connected, so nothing is spent: open requests stay, new ones wait. */
        WAIT,

        /**
         * Photos uploads what it was asked to on any connection, so its open requests have to be
         * taken back.
         */
        TAKE_BACK,
    }

    @JvmStatic
    fun link(connected: Boolean, mobile: Boolean, metered: Boolean): Link =
        when {
            !connected -> Link.NONE
            mobile -> Link.MOBILE
            metered -> Link.LIMITED_WIFI
            else -> Link.WIFI
        }

    @JvmStatic fun mayDownload(on: Boolean, link: Link): Boolean = !on || link == Link.WIFI

    @JvmStatic
    fun uploads(on: Boolean, link: Link): Uploads =
        when {
            !on || link == Link.WIFI -> Uploads.GO
            link == Link.NONE -> Uploads.WAIT
            else -> Uploads.TAKE_BACK
        }

    /** What the queue says while it is held; null when it is not. */
    @JvmStatic
    fun note(on: Boolean, link: Link): String? =
        when {
            mayDownload(on, link) -> null
            link == Link.LIMITED_WIFI -> "Waiting for Wi-Fi that is not metered"
            else -> "Waiting for Wi-Fi"
        }
}
