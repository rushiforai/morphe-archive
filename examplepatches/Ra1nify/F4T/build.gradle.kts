import java.text.SimpleDateFormat
import java.util.Date

// Version: yy.MM.dd.<sequence>, where <sequence> restarts daily from 0 (only today's tags
// count). CI always passes the exact version in (F4T_VERSION / -Pf4t.version), so the bundle,
// the source manifest and the tag agree.
val versionOverride: String? =
    providers.gradleProperty("f4t.version").orNull?.takeIf { it.isNotBlank() }
        ?: System.getenv("F4T_VERSION")?.takeIf { it.isNotBlank() }

val localVersion: String by lazy {
    val today = SimpleDateFormat("yy.MM.dd").format(Date())
    val tagSequence = runCatching {
        ProcessBuilder("git", "tag", "-l", "v$today.*")
            .directory(rootDir)
            .redirectErrorStream(true)
            .start()
            .inputStream.bufferedReader()
            .readLines()
            .mapNotNull { tag -> tag.removePrefix("v").substringAfterLast('.').toIntOrNull() }
            .maxOrNull() ?: -1
    }.getOrDefault(-1)

    "$today.${tagSequence + 1}"
}

allprojects {
    version = versionOverride ?: localVersion
}
