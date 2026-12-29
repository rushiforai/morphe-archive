import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.PatchBundleManifest
import app.morphe.patcher.patch.PatchBundleSignature
import app.morphe.patcher.patch.PatchLoader
import java.io.File
import java.nio.file.Files
import java.security.SecureRandom
import java.util.Base64
import java.util.zip.ZipFile

/**
 * 新 Morphe Manager 向けメタデータ・署名・変更履歴の整合性を検証する。
 */
fun main() {
    val bundleFile = File("build/antigravity.mpp")
    check(bundleFile.isFile) { "ビルド済みバンドルが見つかりません: ${bundleFile.path}" }

    val expectedVersion = "0.4.2"
    val expectedSha256 = "618fbe3ba053b7bc58d8b0e9899af7074af6f8a4005b4980d91d8ea842813215"

    // 1. MANIFEST.MF の全属性と Patcher-Version 互換性を確認する。
    val manifest = checkNotNull(PatchBundleManifest.of(bundleFile)) { "MANIFEST.MF を読み込めません" }
    check(manifest.name == "Antigravity microG patches") { "Unexpected manifest Name: ${manifest.name}" }
    check(manifest.version == expectedVersion) { "Unexpected manifest Version: ${manifest.version}" }
    check(!manifest.description.isNullOrBlank()) { "Manifest Description が空です" }
    check(manifest.author == "ryuya0124") { "Unexpected manifest Author: ${manifest.author}" }
    check(manifest.contact == "https://github.com/ryuya0124/antigravity-microg-patches/issues") {
        "Unexpected manifest Contact: ${manifest.contact}"
    }
    check(manifest.website == "https://github.com/ryuya0124/antigravity-microg-patches") {
        "Unexpected manifest Website: ${manifest.website}"
    }
    check(manifest.source == "https://github.com/ryuya0124/antigravity-microg-patches") {
        "Unexpected manifest Source: ${manifest.source}"
    }
    check(manifest.license == "MIT") { "Unexpected manifest License: ${manifest.license}" }
    check(manifest.patcherVersion == "2.5.0") { "Unexpected Patcher-Version: ${manifest.patcherVersion}" }
    check(!manifest.requiresNewerPatcher()) { "現行 Patcher で requiresNewerPatcher() が true になりました" }

    // 2. PatchLoader.Jar でパッチと Compatibility メタデータを検証する。
    val loadedPatches = PatchLoader.Jar(setOf(bundleFile)).toList()
    check(loadedPatches.size == 1) { "パッチ件数が想定と異なります: ${loadedPatches.size}" }
    val patch = loadedPatches.single()
    check(patch.name == "Antigravity microG support") { "Unexpected patch name: ${patch.name}" }
    check(!patch.description.isNullOrBlank()) { "パッチ説明が空です" }
    check(patch.default) { "既定で有効になっていません" }

    val compatibilityList = checkNotNull(patch.compatibility) { "Compatibility が未設定です" }
    check(compatibilityList.size == 1) { "Compatibility 件数が想定と異なります: ${compatibilityList.size}" }
    val compatibility = compatibilityList.single()
    check(compatibility.packageName == "com.google.android.apps.antigravity") {
        "Unexpected packageName: ${compatibility.packageName}"
    }
    check(compatibility.name == "Antigravity") { "Unexpected app name: ${compatibility.name}" }
    check(!compatibility.description.isNullOrBlank()) { "Compatibility.description が空です" }
    check(compatibility.apkFileType == ApkFileType.APKM) { "Unexpected apkFileType: ${compatibility.apkFileType}" }
    check(compatibility.appIconColor == 0x3087FB) {
        "Unexpected appIconColor: 0x${compatibility.appIconColor?.toString(16)}"
    }
    check(compatibility.signatures == setOf(expectedSha256)) {
        "Unexpected signatures: ${compatibility.signatures}"
    }
    check(compatibility.formFactor == FormFactor.MOBILE) {
        "Unexpected formFactor: ${compatibility.formFactor}"
    }
    check(compatibility.targets.size == 1) { "AppTarget 件数が想定と異なります: ${compatibility.targets.size}" }
    val target = compatibility.targets.single()
    check(target.version == "2026.12.18.1048586977") { "Unexpected target version: ${target.version}" }
    check(target.minSdk == 33) { "Unexpected target minSdk: ${target.minSdk}" }
    check(target.versionCodes == null) { "複数 ABI 受け入れのため versionCodes は null の必要があります" }
    check(!target.isExperimental) { "安定ターゲットに isExperimental が立っています" }

    // 3. 一時コピーに対して Ed25519 バンドル署名の往復検証を行う。
    val signedCopy = Files.createTempFile("antigravity-sign-test-", ".mpp").toFile()
    try {
        bundleFile.copyTo(signedCopy, overwrite = true)
        val rawKey = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val encodedKey = Base64.getEncoder().encodeToString(rawKey)
        val publicKey = PatchBundleSignature.sign(signedCopy, encodedKey)
        val verifiedKey = PatchBundleSignature.verify(signedCopy)
        check(verifiedKey == publicKey) { "署名後の公開鍵検証が一致しません" }
        val fingerprint = PatchBundleSignature.fingerprint(publicKey)
        check(fingerprint.matches(Regex("^[0-9a-f]{4}( [0-9a-f]{4}){3}$"))) {
            "フィンガープリント形式が不正です: $fingerprint"
        }
        // 署名済み ZIP が通常リーダー・マニフェスト読み取りで壊れないことも確認する。
        ZipFile(signedCopy).use { zip ->
            check(zip.getEntry("classes.dex") != null) { "署名後に classes.dex が読めません" }
            check(zip.getEntry("extensions/accounts.bin") != null) { "署名後に accounts.bin が読めません" }
        }
        val signedManifest = checkNotNull(PatchBundleManifest.of(signedCopy)) { "署名後に MANIFEST.MF が読めません" }
        check(signedManifest.version == expectedVersion) { "署名後の Version が一致しません" }
    } finally {
        signedCopy.delete()
    }

    // 4. ルート CHANGELOG.md が Morphe Manager の ChangelogParser 形式に一致することを確認する。
    val changelogFile = File("CHANGELOG.md")
    check(changelogFile.isFile) { "CHANGELOG.md が見つかりません" }
    val versionHeadingRegex = Regex(
        """^#{1,3}\s+(?:\S+\s+)?(?:\[([^]]+)]\([^)]*\)|([^\s\[(]+))\s+\((\d{4}-\d{2}-\d{2})\)""",
        RegexOption.IGNORE_CASE
    )
    val headings = changelogFile.readLines(Charsets.UTF_8).mapNotNull { line ->
        versionHeadingRegex.find(line)?.let { match ->
            val version = match.groupValues[1].ifEmpty { match.groupValues[2] }.trim()
            version to match.groupValues[3]
        }
    }
    check(headings.isNotEmpty()) { "CHANGELOG.md に認識可能なバージョン見出しがありません" }
    check(headings.first().first == expectedVersion) {
        "CHANGELOG.md の先頭バージョンが一致しません: ${headings.first().first} != $expectedVersion"
    }
    check(headings.any { it.first == "0.1.0" }) { "CHANGELOG.md に初回リリース 0.1.0 が含まれていません" }

    println(
        "Bundle metadata test passed (version=$expectedVersion, color=#${compatibility.appIconColor!!.toString(16).uppercase()}, " +
            "signatures=${compatibility.signatures!!.size}, changelogEntries=${headings.size})"
    )
}
