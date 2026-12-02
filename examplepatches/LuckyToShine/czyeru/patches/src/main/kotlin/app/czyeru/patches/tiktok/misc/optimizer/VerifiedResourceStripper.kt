/*
 * Resource-removal behavior adapted from kveld9/kveld-morphe-patches at
 * fcb1768620b8f98a6dd31e801074589ce9a63356 (GPL-3.0).
 * https://github.com/kveld9/kveld-morphe-patches/tree/fcb1768620b8f98a6dd31e801074589ce9a63356
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed, GPL-3.0) at b05529fe9, the
 * TikTok 48.0.2 build. Changed to read APK entries through patcher 1.13's ResourcePatchContext
 * (listApkEntries and get) instead of patcher 2.x's extracted resource root.
 */
package app.czyeru.patches.tiktok.misc.optimizer

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import java.io.File
import java.security.MessageDigest
import java.util.Locale

internal data class ResourceFileContract(val path: String, val sha256: String)

/**
 * A reviewed set of files. A profile with [onlyVersion] describes that TikTok build alone. An empty
 * profile needs one: without it, any build that renamed or dropped the files would match it and the
 * strip would pass with nothing done.
 */
internal data class ResourceProfile(
    val label: String,
    val files: List<ResourceFileContract>,
    val onlyVersion: String? = null,
) {
    init {
        require(files.isNotEmpty() || onlyVersion != null) { "$label: an empty profile has to name the build it describes" }
    }

    fun describes(versionName: String?) = onlyVersion == null || onlyVersion == versionName

    /**
     * This profile, then, when it ships native libraries for more than one ABI, the same files
     * with only one ABI's libraries kept: what a universal APK split by ABI carries. The files
     * kept still have to match their reviewed digests; only the absence of a whole ABI is
     * forgiven, never part of one.
     */
    fun withAbiSplits(): List<ResourceProfile> {
        val abis = files.mapNotNull { abiOf(it.path) }.distinct()
        if (abis.size < 2) return listOf(this)
        return listOf(this) + abis.map { kept ->
            ResourceProfile("$label, $kept only", files.filter { abiOf(it.path).let { abi -> abi == null || abi == kept } }, onlyVersion)
        }
    }

    private companion object {
        private val NATIVE_LIBRARY = Regex("^lib/([^/]+)/")

        fun abiOf(path: String) = NATIVE_LIBRARY.find(path)?.groupValues?.get(1)
    }
}

/** A language result without [retainedLocales] kept an unreviewed inventory untouched. */
internal data class StripSummary(
    val files: Int,
    val bytes: Long,
    val alreadyStripped: Boolean,
    val retainedLocales: Set<String>? = null,
    val missingLocales: Set<String> = emptySet(),
)

internal data class LanguageInventoryContract(
    val directories: Set<String>,
    val pathManifestSha256: String,
    val contentManifestSha256: Set<String>,
)

/** The APK's file entries under [directory] (no trailing slash), as entry paths. */
private fun ResourcePatchContext.entriesUnder(directory: String): List<String> =
    listApkEntries("$directory/").filterNot { it.endsWith("/") }

/**
 * Empty a reviewed group of APK entries only after its complete path and digest profile matches.
 *
 * Kveld's original patches changed files as they found them. A renamed, missing, or partially
 * modified group could therefore produce an APK carrying only part of the intended change. This
 * validates the entire group first. A completely empty exact group is accepted so reapplying the
 * patch remains idempotent.
 */
internal fun ResourcePatchContext.stripVerifiedResources(
    patchName: String,
    scanDirectories: List<String>,
    standaloneFiles: List<String>,
    profiles: List<ResourceProfile>,
    versionName: String? = null,
): StripSummary {
    if (profiles.isEmpty()) throw PatchException("$patchName: no reviewed resource profiles were supplied.")
    (standaloneFiles + profiles.flatMap { profile -> profile.files.map(ResourceFileContract::path) })
        .firstOrNull(::isStartupDex)?.let { path ->
            throw PatchException("$patchName: $path is a feature dex TikTok loads at start-up, so it can't be emptied.")
        }

    val present = (scanDirectories.flatMap { entriesUnder(checkedPath(it, patchName)) } +
        standaloneFiles.map { checkedPath(it, patchName) }.filter { it in listApkEntries(it) })
        .toSet()
    val actual = linkedMapOf<String, File>()
    present.forEach { path ->
        val file = get(path)
        if (!file.isFile) throw PatchException("$patchName: $path is present but is not a file.")
        actual[path] = file
    }

    val matchingPathProfiles = profiles.flatMap(ResourceProfile::withAbiSplits).filter { profile ->
        profile.describes(versionName) && profile.files.map(ResourceFileContract::path).toSet() == actual.keys
    }
    if (matchingPathProfiles.isEmpty()) {
        val expectedCounts = profiles.map { it.files.size }.distinct().sorted().joinToString()
        throw PatchException(
            "$patchName: found ${actual.size} target files, but no reviewed path set matched " +
                "(expected file counts: $expectedCounts).$UNREVIEWED_BUILD_HINT",
        )
    }

    val emptyFiles = actual.values.count { it.length() == 0L }
    if (emptyFiles == actual.size) {
        return StripSummary(actual.size, 0L, alreadyStripped = true)
    }
    if (emptyFiles != 0) {
        throw PatchException(
            "$patchName: found a partially stripped resource group ($emptyFiles of ${actual.size} files empty).",
        )
    }

    val digests = actual.mapValues { (_, file) -> file.sha256() }
    val matchingContentProfiles = matchingPathProfiles.filter { profile ->
        profile.files.all { contract -> digests[contract.path] == contract.sha256 }
    }
    if (matchingContentProfiles.isEmpty()) {
        throw PatchException("$patchName: target resources do not match a reviewed TikTok build.$UNREVIEWED_BUILD_HINT")
    }

    val originalBytes = actual.values.sumOf(File::length)
    actual.values.forEach { file -> file.writeBytes(byteArrayOf()) }
    return StripSummary(actual.size, originalBytes, alreadyStripped = false)
}

/**
 * Whether [path] is one of TikTok's feature dexes (lib/<abi>/libdex_*.so, a zip holding a
 * classes.dex). TikTok's native-library dex installer injects every one into its class loader at
 * start-up, and an empty one leaves part of the start undone.
 */
internal fun isStartupDex(path: String) =
    path.startsWith("lib/") && path.substringAfterLast('/').startsWith("libdex_") && path.endsWith(".so")

internal fun parseLanguageSelection(raw: String?, available: Set<String>): Set<String> {
    if ("en" !in available) throw PatchException("Language Pack Purger: the English fallback pack is missing.")
    val selected = requestedLanguages(raw).toMutableSet()
    // A real language this APK has no pack for has nothing to keep, and refusing would end the
    // whole Manager run. Only a code that is no language at all is treated as a typo.
    val missing = languagesNotShipped(raw, available)
    selected.removeAll(missing)
    val unknown = selected - available - "all"
    if (unknown.isNotEmpty()) {
        throw PatchException(
            "Language Pack Purger: ${unknown.sorted().joinToString()} isn't a language code. " +
                "This TikTok has: ${available.sorted().joinToString()}.",
        )
    }
    if (missing.isNotEmpty() && selected.isEmpty()) selected.add("en")

    // Validate even a mixed "all, ..." list before keeping the full reviewed inventory.
    if (selected.isEmpty() || "all" in selected) return available.toSet()
    selected.add("en")

    // TikTok carries both the modern and legacy Android codes for these two languages.
    if ("he" in selected || "iw" in selected) selected.addAll(setOf("he", "iw").filter { it in available })
    if ("id" in selected || "in" in selected) selected.addAll(setOf("id", "in").filter { it in available })
    return selected
}

/** The ISO 639-1 languages in [raw] that [available] has no pack for, so there's nothing to keep. */
internal fun languagesNotShipped(raw: String?, available: Set<String>): Set<String> =
    requestedLanguages(raw).filter { it !in available && it in isoLanguages }.toSet()

private fun requestedLanguages(raw: String?) =
    raw.orEmpty().split(',').map { it.trim().lowercase(Locale.ROOT) }.filter(String::isNotEmpty)

private val isoLanguages = Locale.getISOLanguages().toSet()

/**
 * Verify the complete language inventory before emptying every unselected pack. Each reviewed
 * build has its own inventory, told apart by its directory set: the universal APKs carry 64, a
 * merged split bundle only the languages it shipped splits for.
 */
internal fun ResourcePatchContext.stripVerifiedLanguagePacks(
    targetLocales: String?,
    contracts: List<LanguageInventoryContract>,
): StripSummary {
    val patchName = "Language Pack Purger"
    val languageEntries = listApkEntries("assets/$LANGUAGE_DIRECTORY_PREFIX")
        .filterNot { it.endsWith("/") }
    if (languageEntries.isEmpty() && listApkEntries("assets/").isEmpty()) {
        throw PatchException("$patchName: TikTok's assets directory is missing.")
    }
    // assets/strings#lang_<code>/<file>
    val byCode = languageEntries.groupBy {
        it.removePrefix("assets/$LANGUAGE_DIRECTORY_PREFIX").substringBefore('/').lowercase(Locale.ROOT)
    }
    val contract = contracts.firstOrNull { it.directories == byCode.keys }
    if (contract == null) {
        // Keeping every language removes nothing, so a set nobody reviewed is no reason to refuse:
        // Morphe Manager abandons the whole run on any patch's exception.
        if (keepsEveryLanguage(targetLocales)) {
            if (languageEntries.any { get(it).length() == 0L }) {
                throw PatchException("$patchName: an unselected source has already emptied a language that must be retained.")
            }
            return StripSummary(0, 0L, alreadyStripped = false)
        }
        val counts = contracts.map { it.directories.size }.distinct().sorted().joinToString(" or ")
        val reviewed = if (contracts.size == 1) "the reviewed set has" else "the reviewed sets have"
        throw PatchException(
            "$patchName: found ${byCode.size} language directories, but $reviewed " +
                "$counts.$UNREVIEWED_BUILD_HINT",
        )
    }

    val pathManifest = languageEntries.sorted()
        .joinToString(separator = "") { path -> "$path\n" }
        .sha256()
    if (pathManifest != contract.pathManifestSha256) {
        throw PatchException("$patchName: language file paths do not match the reviewed inventory.$UNREVIEWED_BUILD_HINT")
    }

    val files = languageEntries.associateWith { get(it) }
    val selected = parseLanguageSelection(targetLocales, contract.directories)
    val missing = languagesNotShipped(targetLocales, contract.directories)
    val targets = byCode.filterKeys { it !in selected }.values.flatten().map { files.getValue(it) }
    val kept = byCode.filterKeys { it in selected }.values.flatten().map { files.getValue(it) }

    if (targets.isNotEmpty() && targets.all { it.length() == 0L }) {
        if (kept.any { it.length() == 0L }) {
            throw PatchException("$patchName: a requested retained language has already been emptied.")
        }
        return StripSummary(targets.size, 0L, alreadyStripped = true, retainedLocales = selected.toSet(), missingLocales = missing)
    }
    if (targets.any { it.length() == 0L }) {
        throw PatchException("$patchName: the selected language resource set is only partly stripped.")
    }
    if (files.values.any { it.length() == 0L }) {
        throw PatchException("$patchName: an unselected source has already emptied a language that must be retained.")
    }

    val contentManifest = files.entries.sortedBy { it.key }
        .joinToString(separator = "") { (path, file) -> path + "\u0000" + file.sha256() + "\n" }
        .sha256()
    if (contentManifest !in contract.contentManifestSha256) {
        throw PatchException("$patchName: language resources do not match a reviewed TikTok build.$UNREVIEWED_BUILD_HINT")
    }

    val originalBytes = targets.sumOf(File::length)
    targets.forEach { it.writeBytes(byteArrayOf()) }
    return StripSummary(targets.size, originalBytes, alreadyStripped = false, retainedLocales = selected.toSet(), missingLocales = missing)
}

private const val LANGUAGE_DIRECTORY_PREFIX = "strings#lang_"

private fun keepsEveryLanguage(raw: String?) = requestedLanguages(raw).all { it == "all" }

/**
 * What a person patching needs after any "not a build we know" refusal, which Manager shows as
 * the patch's error. The `#lang_` directories are App Bundle language targeting, so a split
 * bundle merged on the phone keeps only some of them.
 */
internal const val UNREVIEWED_BUILD_HINT =
    " Nothing was removed. This patch only empties files it has checked byte for byte against a " +
        "known TikTok APK, and this one carries a different set. A split bundle (an .apkm file) " +
        "can do this. Untick the patch, or patch the full APK from APKMirror instead."

/** [path] as a plain APK entry path, refusing anything that could leave the APK root. */
private fun checkedPath(path: String, patchName: String): String {
    val normalized = path.replace('\\', '/')
    if (normalized.isBlank() || normalized.startsWith('/') ||
        normalized.split('/').any { it.isBlank() || it == "." || it == ".." } ||
        Regex("^[A-Za-z]:").containsMatchIn(normalized)
    ) {
        throw PatchException("$patchName: invalid resource path: $path")
    }
    return normalized
}

private fun File.sha256(): String {
    val digest = MessageDigest.getInstance("SHA-256")
    inputStream().buffered().use { input ->
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            if (read > 0) digest.update(buffer, 0, read)
        }
    }
    return digest.digest().toHex()
}

private fun String.sha256(): String = MessageDigest.getInstance("SHA-256")
    .digest(toByteArray(Charsets.UTF_8))
    .toHex()

private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
