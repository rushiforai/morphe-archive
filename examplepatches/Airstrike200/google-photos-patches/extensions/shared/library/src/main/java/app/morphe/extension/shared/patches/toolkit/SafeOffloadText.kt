package app.morphe.extension.shared.patches.toolkit

/** What a Safe Offload run does with the local files its copies are made from. */
internal enum class LocalOriginalsPlan {
    /** The "Trash local originals" switch is off. */
    LEAVE,

    /** The switch is on and the phone allows it. */
    TRASH,

    /** The switch is on but Media management access is not allowed, so nothing would be touched. */
    TRASH_NEEDS_ACCESS;

    companion object {
        @JvmStatic
        fun of(switchOn: Boolean, accessAllowed: Boolean): LocalOriginalsPlan =
            when {
                !switchOn -> LEAVE
                accessAllowed -> TRASH
                else -> TRASH_NEEDS_ACCESS
            }
    }
}

/** The wording of the Safe Offload confirmations. */
internal object SafeOffloadText {
    @JvmStatic
    @JvmOverloads
    fun confirmation(
        itemCount: Int,
        sizeText: String,
        quotaItemCount: Int,
        local: LocalOriginalsPlan = LocalOriginalsPlan.LEAVE,
    ): String = buildString {
        appendLine("Safe Offload guarantees zero data loss:")
        appendLine()
        appendLine("1. Original photos/videos will be exported to Pictures/GooglePhotos_Export.")
        appendLine("2. Download integrity is verified byte-by-byte.")
        appendLine("3. Dedup links are broken so future backups won't consume storage.")
        appendLine(
            "4. An original is moved to the Photos trash only after its copy is confirmed in " +
                "your library with no storage charged."
        )
        appendLine("5. Storage is freed once the Photos trash is emptied.")
        appendLine("6. ${localOriginals(local)}")
        appendLine()
        appendLine("Items: $itemCount ($sizeText)")
        if (quotaItemCount > 0) {
            appendLine("Quota-consuming items: $quotaItemCount")
        }
        appendLine()
        append("Would you like to start Safe Offload?")
    }

    @JvmStatic
    fun localOriginals(local: LocalOriginalsPlan): String =
        when (local) {
            LocalOriginalsPlan.LEAVE -> "Local files on this phone are left alone."
            LocalOriginalsPlan.TRASH ->
                "Each local file a copy is made from also moves to Android's trash (kept about " +
                    "30 days) once its copy is confirmed."
            LocalOriginalsPlan.TRASH_NEEDS_ACCESS ->
                "Trash local originals is on, but Media management access is not allowed yet, " +
                    "so local files will be left alone."
        }

    /** The Folder source changes files in place, so it has no separate local original. */
    @JvmStatic
    fun folderConfirmation(): String =
        "Each file in this folder whose cloud original uses storage gets a small change, in " +
            "place, so Photos uploads it as a new item free of charge. The cloud original " +
            "moves to the Photos trash once the new upload is confirmed in your library.\n\n" +
            "The files stay in this folder. Trash local originals does not apply here."
}
