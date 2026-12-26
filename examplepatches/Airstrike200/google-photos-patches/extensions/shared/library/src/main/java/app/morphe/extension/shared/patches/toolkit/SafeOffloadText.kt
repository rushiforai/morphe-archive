package app.morphe.extension.shared.patches.toolkit

/** What a Safe Offload run does with the local files its copies are made from. */
internal enum class LocalOriginalsPlan {
    /** The "Trash local originals" switch is off. */
    LEAVE,

    /** The switch is on and the phone allows it. */
    TRASH,

    /** The switch is on but the access it needs is not allowed, so nothing would be touched. */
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
    private const val NOT_KEPT =
        "Not kept on the copy: descriptions, a date or place you changed inside Google Photos, " +
            "and shared albums. Leave out photos where these matter."

    @JvmStatic
    @JvmOverloads
    fun confirmation(
        itemCount: Int,
        sizeText: String,
        quotaItemCount: Int,
        local: LocalOriginalsPlan = LocalOriginalsPlan.LEAVE,
    ): String = buildString {
        appendLine("How Safe Offload frees your storage:")
        appendLine()
        appendLine("1. Original photos/videos will be exported to Pictures/GooglePhotos_Export.")
        appendLine("2. Each download is checked to be complete.")
        appendLine("3. Dedup links are broken so future backups won't consume storage.")
        appendLine(
            "4. An original is moved to the Photos trash only after its copy is confirmed in " +
                "your library with no storage charged."
        )
        appendLine("5. Storage is freed once the Photos trash is emptied.")
        appendLine("6. ${localOriginals(local)}")
        appendLine()
        appendLine(NOT_KEPT)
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
            LocalOriginalsPlan.LEAVE ->
                "Trash local originals is OFF: local files on this phone are left alone."
            LocalOriginalsPlan.TRASH ->
                "Trash local originals is ON: each local file a copy is made from also moves to " +
                    "Android's trash (kept about 30 days) once its copy is confirmed."
            LocalOriginalsPlan.TRASH_NEEDS_ACCESS ->
                "Trash local originals is ON, but All files access is not allowed yet, " +
                    "so local files will be left alone."
        }

    /** [alreadyFreeCount] files were uploaded free before, so they are left out of the run. */
    @JvmStatic
    fun folderConfirmation(
        itemCount: Int,
        sizeText: String,
        local: LocalOriginalsPlan,
        alreadyFreeCount: Int = 0,
    ): String = buildString {
        appendLine("Your files are not changed. For each one whose cloud original uses storage:")
        appendLine()
        appendLine("1. A copy with its original date is made and uploaded free of charge.")
        appendLine(
            "2. The cloud original moves to the Photos trash only after the copy is confirmed in " +
                "your library with no storage charged."
        )
        appendLine("3. The copy is put in this folder, under a slightly different name.")
        appendLine("4. ${localOriginals(local)}")
        appendLine()
        appendLine(NOT_KEPT)
        appendLine()
        append("Files: $itemCount ($sizeText)")
        if (alreadyFreeCount > 0) {
            appendLine()
            appendLine()
            append(
                "Left out: $alreadyFreeCount already uploaded free by an earlier run, whose cloud " +
                    "original still uses storage."
            )
        }
    }
}
