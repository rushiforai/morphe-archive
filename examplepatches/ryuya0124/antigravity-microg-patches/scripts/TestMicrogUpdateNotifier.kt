import app.antigravitypatch.canReuseUpdateCheck
import app.antigravitypatch.compareVersions
import app.antigravitypatch.isPrereleaseVersion
import app.antigravitypatch.selectCandidateVersion
import app.antigravitypatch.shouldNotifyUpdate

// 実行例（プロジェクト直下でビルド後に実行する）
// sdk="$ANDROID_HOME/platforms/android-36/android.jar"
// tools/kotlinc/bin/kotlinc extension/*.kt scripts/TestMicrogUpdateNotifier.kt -cp "$sdk" -d build/update-test.jar
// java -cp "build/update-test.jar:$sdk:tools/kotlinc/lib/kotlin-stdlib.jar" TestMicrogUpdateNotifierKt

private const val HOUR = 60L * 60L * 1000L
private const val NOW = 100L * HOUR

private fun testComparison() {
    val ordered = listOf(
        "7.99.99", "8.0.0-alpha", "8.0.0-alpha.1", "8.0.0-alpha.beta", "8.0.0-beta",
        "8.0.0-beta.2", "8.0.0-beta.11", "8.0.0-rc.1", "8.0.0", "8.0.0.1", "8.1-dev.1", "8.10"
    )
    for ((i, a) in ordered.withIndex()) {
        for ((j, b) in ordered.withIndex()) {
            check(Integer.signum(compareVersions(a, b)) == i.compareTo(j)) { "比較に失敗しました: $a / $b" }
        }
    }
    check(compareVersions(" \tV8.1.0.0+build-42\n", "v8.1+other") == 0)
    check(compareVersions("v8.1-dev.2+aa", "8.1.0-dev.2+bb") == 0)
    check(compareVersions("8.0-dev.12345678901234567890", "8.0-dev.9999999999999999999") > 0)
    check(compareVersions("8.12345678901234567890", "8.9999999999999999999") > 0)
    check(compareVersions("8-rc.9", "8-rc.1a") < 0)
    check(compareVersions("8-rc.A", "8-rc.a") < 0)
    check(isPrereleaseVersion(" v8.0.0-dev.1+build-2 "))
    check(!isPrereleaseVersion("V8.0.0+build-2"))
    check(!isPrereleaseVersion("8.0.0"))
}

private fun testChannels() {
    val dev = "8.0.0-dev.1"
    val next = "8.0.0-dev.2"
    val stable = "8.0.0"
    check(selectCandidateVersion(dev, "7.9", next) == next)
    check(selectCandidateVersion(dev, stable, next) == stable)
    check(selectCandidateVersion(dev, stable, "8.1-dev.1") == "8.1-dev.1")
    check(selectCandidateVersion(dev, next, "8.0.0") == stable)
    check(selectCandidateVersion(stable, "  v8.1+build  ", "9.0") == "v8.1+build")
    check(selectCandidateVersion(stable, "8.1-dev.1", "8.2") == null)
    check(selectCandidateVersion(stable, null, "8.2") == null)
    check(selectCandidateVersion(dev, null, next) == next)
    check(selectCandidateVersion(dev, next, null) == next)
    check(selectCandidateVersion(dev, null, null) == null)
    check(selectCandidateVersion(stable, null, null) == null)

    for (bad in listOf(null, "", " ", "v", "dev.9", "-rc", "vX.0", "1..2", "1.x", ".1", "1.", "8-", "8-a..b", "8+", "8+a+b")) {
        check(!isPrereleaseVersion(bad)) { "不正な識別子: $bad" }
        check(compareVersions(bad, stable) == 0 && compareVersions(stable, bad) == 0)
        check(selectCandidateVersion(bad, stable, next) == null)
        check(selectCandidateVersion(stable, bad, next) == null)
        check(selectCandidateVersion(dev, bad, next) == next)
        check(selectCandidateVersion(dev, stable, bad) == stable)
        check(!shouldNotifyUpdate(bad, stable, null, null, 0L, NOW))
        check(!shouldNotifyUpdate(stable, bad, null, null, 0L, NOW))
    }
}

private fun testCooldowns() {
    val installed = "8.0.0"
    val candidate = "8.1.0"
    check(canReuseUpdateCheck(installed, installed, NOW - 6L * HOUR + 1L, NOW))
    check(!canReuseUpdateCheck(installed, installed, NOW - 6L * HOUR, NOW))
    check(!canReuseUpdateCheck(installed, "8.0.0-dev.1", NOW - 1L, NOW))
    check(!canReuseUpdateCheck(installed, null, 0L, NOW))
    check(!canReuseUpdateCheck(installed, installed, NOW + 1L, NOW))

    fun notify(latest: String?, ignored: String? = null, last: String? = null, elapsed: Long = 0L) =
        shouldNotifyUpdate(installed, latest, ignored, last, NOW - elapsed, NOW)

    check(notify(selectCandidateVersion(installed, candidate, null)))
    check(!notify(selectCandidateVersion(installed, "v8.0+build", null)))
    check(!notify(selectCandidateVersion(installed, "7.9.9", null)))
    check(!notify("8.1.0-dev.1"))
    check(!notify(candidate, ignored = candidate))
    check(!notify(candidate, ignored = "8.2"))
    check(!notify(candidate, last = "v8.1+build", elapsed = 24L * HOUR - 1L))
    check(notify(candidate, last = candidate, elapsed = 24L * HOUR))
    check(notify("8.2", ignored = candidate, last = candidate, elapsed = 1L))
    check(notify(candidate, ignored = "invalid", last = "invalid"))
    check(shouldNotifyUpdate("8-dev.1", "8-dev.2", null, null, 0L, NOW))
    check(shouldNotifyUpdate("8-dev.2", installed, "8-dev.2", "8-dev.2", NOW, NOW))
}

fun main() {
    testComparison()
    testChannels()
    testCooldowns()
    println("Morphe MicroG のバージョン比較、配信先の選択、キャッシュと通知条件のテストに成功しました。")
}
