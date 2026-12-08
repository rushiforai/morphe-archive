package app.fdroidbackends.extension.repo

import android.content.Context
import app.fdroidbackends.extension.InstallBackendPrefs
import org.fdroid.database.FDroidDatabase
import org.fdroid.database.InitialRepository
import org.fdroid.database.Repository
import org.fdroid.index.SigningException
import java.security.MessageDigest
import java.security.cert.X509Certificate
import java.util.concurrent.Executors

object DroidifyRepoSynchronizer {
    private const val KEY_MIGRATED_V1 = "fdroid_enhanced_droidify_repos_v1"
    private val executor = Executors.newSingleThreadExecutor()

    @Volatile
    private var syncedThisProcess = false

    @JvmStatic
    fun onPrePopulateDb(context: Context, db: FDroidDatabase) {
        runCatching {
            syncInternal(context, db, forceEnableDefaultRepos = true)
            syncedThisProcess = true
        }
    }

    @JvmStatic
    fun onDatabaseProvided(context: Context, db: FDroidDatabase) {
        if (syncedThisProcess) return
        syncedThisProcess = true
        executor.execute {
            runCatching {
                syncInternal(context, db, forceEnableDefaultRepos = false)
            }
        }
    }

    @JvmStatic
    fun maybeVerifyShortFingerprint(
        expectedCertOrFp: String?,
        x509Certificate: X509Certificate,
    ): String? {
        // Real X.509 DER hex certificates are >= 512 chars; 64-char hex is a SHA-256 fingerprint.
        if (expectedCertOrFp == null || expectedCertOrFp.length != 64) {
            return null
        }
        val encoded: ByteArray = x509Certificate.encoded ?: return null
        val actualFp = sha256Hex(encoded)
        if (!app.fdroidbackends.extension.JavaUtil.equalsIgnoreCase(actualFp, expectedCertOrFp)) {
            throw SigningException("Expected certificate fingerprint does not match: $actualFp != $expectedCertOrFp")
        }
        return toHex(encoded)
    }

    private fun syncInternal(
        context: Context,
        db: FDroidDatabase,
        forceEnableDefaultRepos: Boolean,
    ) {
        val prefs = InstallBackendPrefs.prefs(context)
        val alreadyMigrated = prefs.getBoolean(KEY_MIGRATED_V1, false)
        val shouldEnableExisting = forceEnableDefaultRepos || !alreadyMigrated

        db.runInTransaction(Runnable {
            val dao = db.getRepositoryDao()
            val existingRepos = dao.getRepositories()
            val byAddress = HashMap<String, Repository>(existingRepos.size * 2)
            val byFingerprint = HashMap<String, Repository>(existingRepos.size * 2)

            for (repo in existingRepos) {
                byAddress[app.fdroidbackends.extension.JavaUtil.normalizeUrlLower(repo.address)] = repo
                val fp = runCatching { app.fdroidbackends.extension.JavaUtil.lower(repo.fingerprint) }.getOrNull()
                if (!fp.isNullOrEmpty()) {
                    byFingerprint[fp] = repo
                }
            }

            for (spec in DroidifyRepos.ALL) {
                val existing = byAddress[spec.normalizedAddress]
                    ?: byFingerprint[app.fdroidbackends.extension.JavaUtil.lower(spec.fingerprint)]
                if (existing == null) {
                    val insertedId = dao.insert(
                        InitialRepository(
                            name = spec.name,
                            address = spec.address,
                            mirrors = emptyList(),
                            description = spec.description,
                            certificate = spec.certificateOrFingerprint,
                            version = 1L,
                            enabled = spec.enabledByDefault,
                        ),
                    )
                    if (insertedId > 0L) {
                        val inserted = dao.getRepository(insertedId)
                        if (inserted != null) {
                            byAddress[spec.normalizedAddress] = inserted
                        }
                    }
                } else if (shouldEnableExisting && spec.enabledByDefault && !existing.enabled) {
                    dao.setRepositoryEnabled(existing.repoId, true)
                }
            }
        })

        if (!alreadyMigrated) {
            prefs.edit().putBoolean(KEY_MIGRATED_V1, true).apply()
        }
    }

    private fun sha256Hex(bytes: ByteArray): String {
        val digest: ByteArray = MessageDigest.getInstance("SHA-256").digest(bytes) ?: ByteArray(0)
        return toHex(digest)
    }

    private fun toHex(bytes: ByteArray): String {
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            val v = b.toInt() and 0xFF
            if (v < 0x10) sb.append('0')
            sb.append(Integer.toHexString(v))
        }
        return sb.toString()
    }
}
