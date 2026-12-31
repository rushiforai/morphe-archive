package io.github.kvmy666.gboardplus.extension.clipimg

/**
 * Pure, UI-free, Android-free policy for the clipboard image vault: size caps, sampling
 * math, eviction order and budget arithmetic.
 *
 * Everything here is deliberately free of `android.*` so it runs on the JVM under plain
 * JUnit with no Robolectric — see `ClipboardImagePolicyTest` and `ImagePasteUriTest`. The
 * Android-touching half (decode, compress, unlink) lives in `ClipboardImageStore`.
 *
 * The paste-back half ([encodedPath], [contentUriString], [acceptsMime]) is here for the
 * same reason: the manual `content://` rewrite and the editor MIME decision must be
 * testable without a device or `android.net.Uri`.
 */
object ClipboardImagePolicy {

    /** Source images larger than this are skipped outright, before any decode. */
    const val MAX_SOURCE_BYTES = 25L * 1024 * 1024

    const val THUMB_MAX_EDGE = 256
    const val FULL_MAX_EDGE = 2048
    const val THUMB_QUALITY = 75
    const val FULL_QUALITY = 85

    const val DEFAULT_MAX_ENTRIES = 50
    const val DEFAULT_MAX_BYTES = 100L * 1024 * 1024

    /** One stored image entry, as far as the budget is concerned. */
    data class Candidate(
        val id: Long,
        val hash: String?,
        /** Bytes of the `full` artifact. Entries sharing a hash share these bytes. */
        val bytes: Long,
        val pinned: Boolean,
        val timestamp: Long
    )

    /**
     * @param evict entry ids to remove, oldest-unpinned first.
     * @param blocked true when the budget still cannot be met because only pinned entries
     *   remain. The caller must then refuse the new image and surface a hint rather than
     *   evict a pin.
     */
    data class Plan(val evict: List<Long>, val blocked: Boolean)

    /** Bytes actually on disk: one charge per distinct hash. */
    fun distinctBytes(entries: Collection<Candidate>): Long =
        entries.filter { it.hash != null }
            .groupBy { it.hash }
            .values
            .sumOf { group -> group.maxOf { it.bytes } }

    /**
     * Decide what must go for [incomingBytes] to fit. [incomingHash] matters: re-copying an
     * image already stored adds an entry but no bytes.
     *
     * Pinned entries are never selected. If the budget cannot be met without one, the plan
     * comes back `blocked` with whatever eviction it managed — the caller discards the plan
     * and keeps the vault as-is.
     */
    fun planEviction(
        existing: List<Candidate>,
        incomingHash: String?,
        incomingBytes: Long,
        maxEntries: Int,
        maxBytes: Long
    ): Plan {
        val survivors = existing.toMutableList()
        val evicted = mutableListOf<Long>()

        // An incoming duplicate of an already-stored hash costs no new bytes.
        val incomingIsNewHash = incomingHash == null || existing.none { it.hash == incomingHash }

        fun entryCount() = survivors.size + 1
        fun byteTotal(): Long {
            val base = distinctBytes(survivors)
            return if (incomingIsNewHash) base + incomingBytes else base
        }

        while (entryCount() > maxEntries || byteTotal() > maxBytes) {
            val victim = survivors
                .filter { !it.pinned }
                .minByOrNull { it.timestamp }
                ?: return Plan(evicted, blocked = true)
            survivors.remove(victim)
            evicted.add(victim.id)
        }
        return Plan(evicted, blocked = false)
    }

    /**
     * `BitmapFactory.Options.inSampleSize` for decoding an image of [srcW]x[srcH] down to
     * at most [maxEdge] on its long side — always a power of two, never below 1, and
     * always chosen so the decoded result is still >= the target (we downscale exactly
     * afterwards). This is what keeps a 108 MP source from ever being fully decoded.
     */
    fun sampleSizeFor(srcW: Int, srcH: Int, maxEdge: Int): Int {
        if (srcW <= 0 || srcH <= 0 || maxEdge <= 0) return 1
        var sample = 1
        var longEdge = maxOf(srcW, srcH)
        while (longEdge / 2 >= maxEdge) {
            longEdge /= 2
            sample *= 2
        }
        return sample
    }

    /** Target pixel size preserving aspect ratio, capped at [maxEdge]. Never upscales. */
    fun scaledSize(srcW: Int, srcH: Int, maxEdge: Int): Pair<Int, Int> {
        if (srcW <= 0 || srcH <= 0) return 0 to 0
        val longEdge = maxOf(srcW, srcH)
        if (longEdge <= maxEdge) return srcW to srcH
        val ratio = maxEdge.toDouble() / longEdge
        return maxOf(1, Math.round(srcW * ratio).toInt()) to
            maxOf(1, Math.round(srcH * ratio).toInt())
    }

    /** "1.4 MB", "812 KB" — the row label and the budget readout. */
    fun formatBytes(b: Long): String = when {
        b >= 1024L * 1024 * 1024 -> String.format("%.1f GB", b / (1024.0 * 1024 * 1024))
        b >= 1024L * 1024 -> String.format("%.1f MB", b / (1024.0 * 1024))
        b >= 1024L -> "${b / 1024} KB"
        else -> "$b B"
    }

    /**
     * `Image · 1080×1920 · 240 KB`, with a GIF marker when only a first frame was kept.
     *
     * @param screenshot badge only — a screenshot is stored, evicted and pasted exactly like
     *                   any other image; the word is there so the user can tell at a glance
     *                   where a row came from.
     */
    fun rowLabel(
        width: Int,
        height: Int,
        bytes: Long,
        animated: Boolean,
        screenshot: Boolean = false
    ): String {
        val dims = if (width > 0 && height > 0) " · ${width}×${height}" else ""
        val kind = when {
            animated   -> "GIF"
            screenshot -> "Screenshot"
            else       -> "Image"
        }
        return "$kind$dims · ${formatBytes(bytes)}"
    }

    // ─────────────────────────────────────────────────────
    // Paste-back policy (H22) — pure so it is device-free
    // ─────────────────────────────────────────────────────

    /**
     * Characters `android.net.Uri.encode(s, "/")` leaves alone, minus `/` which is allowed
     * by the `allow` argument. Kept byte-identical to the platform set so the manual URI
     * matches what `FileProvider.getUriForFile` would have produced.
     */
    private const val SAFE = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789_-!.~'()*"

    /**
     * Percent-encode the relative part of a served path, keeping `/` separators. This is
     * the second half of `content://<authority>/<name>/<relative>`.
     */
    fun encodeRelative(relative: String): String {
        val bytes = relative.toByteArray(Charsets.UTF_8)
        val sb = StringBuilder(bytes.size)
        for (b in bytes) {
            val c = b.toInt() and 0xFF
            val ch = c.toChar()
            if (ch == '/' || SAFE.indexOf(ch) >= 0) {
                sb.append(ch)
            } else {
                sb.append('%')
                sb.append(HEX[c ushr 4])
                sb.append(HEX[c and 0x0F])
            }
        }
        return sb.toString()
    }

    /**
     * The encoded path component `FileProvider` builds: the parsed `<name>` root followed by
     * the destination relative to the served root. Production wraps this in
     * `Uri.Builder.encodedPath(...)`; this function exists so the bytes are testable.
     */
    fun encodedPath(name: String, relative: String): String =
        "$name/${encodeRelative(relative)}"

    /** The full manual URI as a string, before `Uri.parse`. */
    fun contentUriString(authority: String, name: String, relative: String): String =
        "content://$authority/${encodedPath(name, relative)}"

    /**
     * Editor acceptance for `commitContent`: the module accepts exactly an `image` wildcard,
     * the exact MIME it offers, or an any-type wildcard. A null/empty declaration accepts
     * nothing.
     */
    fun acceptsMime(accepted: Array<String>?, mime: String): Boolean {
        if (accepted == null || accepted.isEmpty()) return false
        return accepted.any { it == "image/*" || it == mime || it == "*/*" }
    }

    /** True when the host rejects the content MIME and the paste must fall back. */
    fun fallbackToClipboard(accepted: Array<String>?, mime: String): Boolean =
        !acceptsMime(accepted, mime)

    private val HEX = "0123456789ABCDEF".toCharArray()
}
