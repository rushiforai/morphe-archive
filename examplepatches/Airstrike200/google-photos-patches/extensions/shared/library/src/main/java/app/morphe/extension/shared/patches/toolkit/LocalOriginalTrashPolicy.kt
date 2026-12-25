package app.morphe.extension.shared.patches.toolkit

/**
 * Whether the local original of a verified copy may be moved to Android's trash. By the time this
 * is asked, the copy is confirmed in the cloud with no storage charged and the cloud original is in
 * Photos' trash; these are the remaining reasons to leave the local file alone.
 */
internal object LocalOriginalTrashPolicy {
    enum class Decision(val reason: String) {
        TRASH("ok"),
        OFF("the setting is off"),
        NOT_RECORDED("the copy was not made from a local file"),
        COPY_MISSING("the copy is not on this device"),
        CHANGED("the local file changed after it was copied"),
    }

    /**
     * @param originalLocation the local file the copy was made from, null when there was none.
     * @param expectedBytes its size when it was copied.
     * @param copyOnDevice the copy's own file exists, so something of the photo stays on the phone.
     * @param currentBytes the local file's size now; null when it could not be read.
     */
    @JvmStatic
    fun decide(
        enabled: Boolean,
        originalLocation: String?,
        expectedBytes: Long,
        copyOnDevice: Boolean,
        currentBytes: Long?,
    ): Decision =
        when {
            !enabled -> Decision.OFF
            originalLocation.isNullOrBlank() || expectedBytes <= 0L -> Decision.NOT_RECORDED
            !copyOnDevice -> Decision.COPY_MISSING
            currentBytes != null && currentBytes != expectedBytes -> Decision.CHANGED
            else -> Decision.TRASH
        }

    /** An SQL LIKE pattern for what Android calls the file at [location] once it is trashed. */
    fun trashedPattern(location: String): String =
        "${location.substringBeforeLast('/')}/.trashed-%-${location.substringAfterLast('/')}"

    /**
     * True when [candidate] is the file at [location] in Android's trash: the same folder, and
     * `.trashed-<expiry seconds>-` before its name. LIKE alone takes more than that.
     */
    fun isTrashedNameOf(location: String, candidate: String): Boolean {
        val expiry =
            candidate
                .removeSurrounding(
                    "${location.substringBeforeLast('/')}/.trashed-",
                    "-${location.substringAfterLast('/')}",
                )
        return expiry != candidate && expiry.isNotEmpty() && expiry.all(Char::isDigit)
    }
}
