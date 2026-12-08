package org.fdroid.database

import java.util.concurrent.Callable

interface FDroidDatabase {
    fun getRepositoryDao(): RepositoryDao
    fun <T> runInTransaction(body: Callable<T>): T
    fun runInTransaction(body: Runnable)
}

interface RepositoryDao {
    fun insert(initialRepo: InitialRepository): Long
    fun getRepository(repoId: Long): Repository?
    fun getRepositories(): List<Repository>
    fun setRepositoryEnabled(repoId: Long, enabled: Boolean)
}

class Repository {
    val repoId: Long = 0L
    val address: String = ""
    val enabled: Boolean = false
    val fingerprint: String = ""
    val certificate: String = ""
}

data class InitialRepository @JvmOverloads constructor(
    val name: String,
    val address: String,
    val mirrors: List<String> = emptyList(),
    val description: String,
    val certificate: String,
    val version: Long,
    val enabled: Boolean,
    val weight: Int = 0,
)
