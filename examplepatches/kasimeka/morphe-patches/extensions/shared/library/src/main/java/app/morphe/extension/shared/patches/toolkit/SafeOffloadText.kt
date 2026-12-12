package app.morphe.extension.shared.patches.toolkit

/** The wording of the Safe Offload confirmation. */
internal object SafeOffloadText {
    @JvmStatic
    fun confirmation(itemCount: Int, sizeText: String, quotaItemCount: Int): String = buildString {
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
        appendLine()
        appendLine("Items: $itemCount ($sizeText)")
        if (quotaItemCount > 0) {
            appendLine("Quota-consuming items: $quotaItemCount")
        }
        appendLine()
        append("Would you like to start Safe Offload?")
    }
}
