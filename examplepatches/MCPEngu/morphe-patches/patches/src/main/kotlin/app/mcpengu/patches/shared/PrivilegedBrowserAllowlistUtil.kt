package app.mcpengu.patches.shared

/**
 * Pure-Kotlin helper for updating Android Credential Manager / FIDO2 privileged browser allowlist
 * JSON files (e.g. `fido2_privileged_community.json` in Bitwarden) without external JSON library
 * dependencies.
 */
internal object PrivilegedBrowserAllowlistUtil {
    const val DEFAULT_BROWSER_PACKAGES =
        "com.sec.android.app.sbrowser.clone,com.sec.android.app.sbrowser"

    const val DEFAULT_CERT_SHA256 =
        "F1:50:AB:CE:13:82:AD:F8:8A:7F:FE:06:4D:96:AE:0E:2B:2B:58:B7:C0:6F:02:3D:E7:10:61:A4:DD:E8:EA:FF"

    private val SHA256_COLON_HEX = Regex("^([0-9A-F]{2}:){31}[0-9A-F]{2}$")
    private val ANDROID_PACKAGE_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

    fun parseCsv(raw: String): List<String> =
        raw.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

    fun validatePackageName(pkg: String): String {
        val trimmed = pkg.trim()
        require(ANDROID_PACKAGE_REGEX.matches(trimmed)) {
            "Invalid Android package name: '$pkg'"
        }
        return trimmed
    }

    fun normalizeSha256(raw: String): String {
        val hex = raw.trim().replace(":", "").uppercase()
        require(hex.length == 64 && hex.all { it in '0'..'9' || it in 'A'..'F' }) {
            "Invalid SHA-256 certificate fingerprint: '$raw'"
        }
        val formatted = hex.chunked(2).joinToString(":")
        require(SHA256_COLON_HEX.matches(formatted))
        return formatted
    }

    /**
     * Merges [packages] with [fingerprints] into an existing `{"apps": [...]}` JSON document.
     * Existing entries are preserved untouched; only missing `(package_name, cert_fingerprint_sha256)`
     * pairs are appended.
     */
    fun mergeIntoAppsJson(
        existingJson: String,
        packages: List<String>,
        fingerprints: List<String>,
    ): String {
        val appsKeyIdx = existingJson.indexOf("\"apps\"")
        require(appsKeyIdx >= 0) { "Missing \"apps\" array in privileged browser JSON" }

        val arrayStart = existingJson.indexOf('[', appsKeyIdx)
        require(arrayStart >= 0) { "Missing '[' for \"apps\" array" }

        val arrayEnd = findMatchingBracket(existingJson, arrayStart)
        require(arrayEnd > arrayStart) { "Malformed \"apps\" array in privileged browser JSON" }

        val normalizedPackages = packages.map(::validatePackageName)
        val normalizedSigs = fingerprints.map(::normalizeSha256)
        val newEntries = mutableListOf<String>()

        for (pkg in normalizedPackages) {
            val missingSigs = normalizedSigs.filter { sha ->
                !containsPackageAndFingerprint(existingJson, arrayStart, arrayEnd, pkg, sha)
            }
            if (missingSigs.isNotEmpty()) {
                newEntries += buildAppEntryJson(pkg, missingSigs)
            }
        }

        if (newEntries.isEmpty()) {
            return existingJson
        }

        val inner = existingJson.substring(arrayStart + 1, arrayEnd)
        val hasExistingItems = inner.trim().isNotEmpty()
        val beforeClose = existingJson.substring(0, arrayEnd).trimEnd()
        val afterClose = existingJson.substring(arrayEnd)
        val separator = if (hasExistingItems && !beforeClose.endsWith(",")) ",\n" else "\n"

        return beforeClose + separator + newEntries.joinToString(",\n") + "\n  " + afterClose
    }

    private fun containsPackageAndFingerprint(
        json: String,
        arrayStart: Int,
        arrayEnd: Int,
        pkg: String,
        sha256: String,
    ): Boolean {
        val pkgToken = "\"$pkg\""
        var i = arrayStart + 1
        var depth = 0
        var objStart = -1
        var inString = false
        var escaped = false

        while (i < arrayEnd) {
            val c = json[i]
            if (escaped) {
                escaped = false
                i++
                continue
            }
            if (c == '\\' && inString) {
                escaped = true
                i++
                continue
            }
            if (c == '"') {
                inString = !inString
                i++
                continue
            }
            if (!inString) {
                if (c == '{') {
                    if (depth == 0) objStart = i
                    depth++
                } else if (c == '}') {
                    depth--
                    if (depth == 0 && objStart >= 0) {
                        val objSlice = json.substring(objStart, i + 1)
                        if (objSlice.contains(pkgToken) && objSlice.contains(sha256, ignoreCase = true)) {
                            return true
                        }
                        objStart = -1
                    }
                }
            }
            i++
        }
        return false
    }

    private fun buildAppEntryJson(pkg: String, sha256List: List<String>): String {
        val sigBlocks = sha256List.flatMap { sha ->
            listOf(
                """        {
          "build": "release",
          "cert_fingerprint_sha256": "$sha"
        }""",
                """        {
          "build": "userdebug",
          "cert_fingerprint_sha256": "$sha"
        }""",
            )
        }.joinToString(",\n")

        return """    {
      "type": "android",
      "info": {
        "package_name": "$pkg",
        "signatures": [
$sigBlocks
        ]
      }
    }"""
    }

    private fun findMatchingBracket(text: String, openIdx: Int): Int {
        var depth = 0
        var inString = false
        var escaped = false
        for (i in openIdx until text.length) {
            val c = text[i]
            if (escaped) {
                escaped = false
                continue
            }
            if (c == '\\' && inString) {
                escaped = true
                continue
            }
            if (c == '"') {
                inString = !inString
                continue
            }
            if (!inString) {
                if (c == '[') depth++
                else if (c == ']') {
                    depth--
                    if (depth == 0) return i
                }
            }
        }
        return -1
    }
}
