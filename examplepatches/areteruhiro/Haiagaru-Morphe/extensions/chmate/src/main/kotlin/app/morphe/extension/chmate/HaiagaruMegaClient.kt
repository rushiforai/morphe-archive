package app.morphe.extension.chmate

import android.content.Context
import android.os.Build
import dev.carlsen.mega.Mega
import dev.carlsen.mega.MegaLogLevel
import dev.carlsen.mega.MegaLogListener
import dev.carlsen.mega.MegaLogger
import dev.carlsen.mega.model.Node
import dev.carlsen.mega.model.MegaException
import dev.carlsen.mega.util.CancellationToken
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.delay
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.io.asSource
import kotlinx.io.asSink
import kotlinx.io.buffered
import kotlinx.serialization.json.Json
import java.io.IOException
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.UUID

/** File-streaming MEGA transport; archive size is limited by storage, not a byte array. */
@OptIn(kotlin.time.ExperimentalTime::class)
internal object HaiagaruMegaClient {
    private const val FOLDER = "Haiagaru"
    private const val PREFIX = "Haiagaru-sync-"
    private const val MAX_EXCHANGE_BYTES = 8L * 1024 * 1024
    private val SIKI_SYNC_NAME = Regex("haiagaru-siki-sync-[0-9]{13}(?:-[a-f0-9]{4})?[.]v2[.]json")
    private val SIKI_DETAILS_NAME = Regex("haiagaru-siki-details-pc-([a-f0-9]{32})-[0-9]{13}-[a-f0-9]{4}[.]v1[.]json")
    private val SIKI_PHONE_DETAILS_NAME = Regex("haiagaru-siki-details-phone-[a-f0-9]{32}-[0-9]{13}-[a-f0-9]{4}[.]v1[.]json")
    private val SIKI_ORIGIN_NAME = Regex("haiagaru-siki-origin-(pc|phone)-([a-f0-9]{32})-[0-9]{13}-[a-f0-9]{4}[.]v1[.]json")
    private val sikiSession = ThreadLocal<Mega>()

    class MegaFile(
        @JvmField val hash: String,
        @JvmField val name: String,
        @JvmField val createdTime: String,
        @JvmField val size: Long,
    )

    @JvmStatic
    fun login(context: Context, email: String, password: String, mfa: String) = runBlocking {
        requireSupportedAndroid()
        val mega = createQuietClient()
        try {
            mega.login(email, password, mfa.ifEmpty { null })
            val session = mega.dumpSession() ?: throw IOException("MEGAセッションを取得できませんでした")
            HaiagaruMegaSession.saveSession(context, session)
        } finally {
            closeClient(mega)
        }
    }

    @JvmStatic
    fun upload(context: Context, snapshot: File): String = runBlocking {
        requireSupportedAndroid()
        if (!snapshot.isFile || snapshot.length() <= 0) {
            throw IOException("バックアップのサイズが不正です")
        }
        withSession(context) { mega ->
            val folder = folder(mega, create = true)
                ?: throw IOException("MEGAのバックアップフォルダを作成できません")
            val timestamp = BackupTime.filename(System.currentTimeMillis())
            val identity = HaiagaruBackupSecrets.identity(context)
            val device = (Build.MANUFACTURER + "-" + Build.MODEL)
                .replace(Regex("[^A-Za-z0-9._-]"), "_").take(64).ifEmpty { "Android" }
            val options = context.getSharedPreferences("haiagaru.mega-sync.options", 0)
            val overwrite = options.getBoolean(MegaBackupDeletionPolicy.OVERWRITE, false)
            // Snapshot the opt-in before starting the transfer, not halfway through deletion.
            val permanent = MegaBackupDeletionPolicy.permanent(overwrite,
                options.getBoolean(MegaBackupDeletionPolicy.PERMANENT, false))
            val name = if (overwrite) "$PREFIX$device-$identity.zip"
                else "$PREFIX$device-$timestamp-${UUID.randomUUID().toString().take(8)}.zip"
            // Capture exact old nodes before upload. Never delete another installation's backup.
            val previous = if (overwrite) mega.getChildren(folder).filter { it.isFile && it.name == name } else emptyList()
            // Keep incomplete uploads out of the normal backup namespace. Otherwise a
            // timed-out partial ZIP can become latest and make every automatic retry fail.
            val stagingName = "Haiagaru-uploading-${UUID.randomUUID()}.part"
            val uploaded = try {
                FileInputStream(snapshot).asSource().buffered().use { source ->
                    CancellationToken().use { token -> mega.uploadFile(folder, stagingName, snapshot.length(), source, token) }
                }
            } catch (failure: Exception) {
                cleanupStagedUpload(mega, folder, stagingName)
                throw failure
            }
            try {
                if (uploaded.size != snapshot.length()) throw IOException("アップロード後のサイズが一致しません。旧バックアップは保持します")
                if (overwrite && previous.isNotEmpty()) {
                    val verification = HaiagaruBackupArchive.temporary(context)
                    try {
                        downloadTo(mega, uploaded, verification)
                        if (!digest(snapshot).contentEquals(digest(verification))) throw IOException("バックアップ検証に失敗しました。旧バックアップは保持します")
                    } finally { verification.delete() }
                }
                // Publish the final .zip name only after the full upload is ready.
                mega.rename(uploaded, name)
            } catch (failure: Exception) {
                cleanupStagedUpload(mega, folder, stagingName)
                throw failure
            }
            if (overwrite && previous.isNotEmpty()) {
                for (old in previous) {
                    if (!MegaBackupDeletionPolicy.canRemove(overwrite, true, name,
                            old.name, uploaded.hash, old.hash)) continue
                    try {
                        retryTransient { mega.delete(old, destroy = permanent) }
                    } catch (cleanupFailure: Exception) {
                        // The verified new backup is already committed. Do not report
                        // the whole automatic backup as failed; the next run can retry
                        // cleanup of these exact old nodes.
                        android.util.Log.w("HaiagaruMEGA", "Verified backup saved; old backup cleanup will be retried", cleanupFailure)
                    }
                }
            }
            name
        }
    }

    @JvmStatic
    fun latest(context: Context): MegaFile = runBlocking {
        requireSupportedAndroid()
        withSession(context) { mega ->
            val folder = folder(mega, create = false)
                ?: throw IOException("MEGAにバックアップがありません")
            val node = mega.getChildren(folder).filter { eligible(it) }
                .maxByOrNull { it.timestamp.toEpochMilliseconds() }
                ?: throw IOException("MEGAにバックアップがありません")
            describe(node)
        }
    }

    @JvmStatic
    fun list(context: Context): Array<MegaFile> = runBlocking {
        requireSupportedAndroid()
        withSession(context) { mega ->
            val folder = folder(mega, false) ?: throw IOException("MEGAにバックアップがありません")
            mega.getChildren(folder).filter { eligible(it) }
                .sortedByDescending { it.timestamp.toEpochMilliseconds() }.map { describe(it) }.toTypedArray()
        }
    }

    private fun eligible(node: Node) = node.isFile && node.name.startsWith(PREFIX)
        && (node.name.endsWith(".json") || node.name.endsWith(".zip")) && node.size > 0

    private fun describe(node: Node): MegaFile = MegaFile(node.hash, node.name,
        BackupTime.display(node.timestamp.toEpochMilliseconds()), node.size)

    @JvmStatic
    fun download(context: Context, file: MegaFile): File = runBlocking {
        requireSupportedAndroid()
        withSession(context) { mega ->
            val node = mega.getNodeByHash(file.hash)
                ?: throw IOException("MEGA上のバックアップが見つかりません")
            if (!eligible(node) || node.name != file.name || node.size != file.size) {
                throw IOException("MEGA上のバックアップが変更されました")
            }
            val output = HaiagaruBackupArchive.temporary(context)
            try {
                downloadTo(mega, node, output)
                output
            } catch (error: Throwable) {
                output.delete()
                throw error
            }
        }
    }

    @JvmStatic
    fun listSikiSync(context: Context): Array<MegaFile> = runBlocking {
        requireSupportedAndroid()
        withSession(context, retryRead = true) { mega ->
            val folder = sikiFolder(mega, create = false) ?: return@withSession emptyArray()
            val children = mega.getChildren(folder).filter { it.isFile }
            val current = children.filter { SIKI_SYNC_NAME.matches(it.name) }
                .sortedWith(compareByDescending<Node> { it.timestamp.toEpochMilliseconds() }.thenByDescending { it.name })
            val candidates = current.ifEmpty {
                listOfNotNull(children.filter { isSikiHistoryName(it.name) }.maxByOrNull { it.timestamp.toEpochMilliseconds() },
                    children.filter { isChMateHistoryName(it.name) }.maxByOrNull { it.timestamp.toEpochMilliseconds() })
            }
            if (candidates.size > 32 || candidates.any { it.size !in 1..MAX_EXCHANGE_BYTES })
                throw IOException("同期ファイルの件数またはサイズが上限を超えています")
            candidates.map { describe(it) }.toTypedArray()
        }
    }

    @JvmStatic
    fun listSikiOrigins(context: Context): Array<MegaFile> = runBlocking {
        requireSupportedAndroid()
        withSession(context, retryRead = true) { mega ->
            val folder = sikiFolder(mega, create = false) ?: return@withSession emptyArray()
            val latest = mega.getChildren(folder).filter { it.isFile && SIKI_ORIGIN_NAME.matches(it.name) }
                .sortedByDescending { it.name }.distinctBy {
                    SIKI_ORIGIN_NAME.matchEntire(it.name)!!.groupValues.let { parts -> parts[1] + parts[2] }
                }
            if (latest.size > 32 || latest.any { it.size !in 1..MAX_EXCHANGE_BYTES })
                throw IOException("同期元ファイルが上限を超えています")
            latest.map { describe(it) }.toTypedArray()
        }
    }

    @JvmStatic
    fun listSikiDetails(context: Context): Array<MegaFile> = runBlocking {
        requireSupportedAndroid()
        withSession(context, retryRead = true) { mega ->
            val folder = sikiFolder(mega, create = false) ?: return@withSession emptyArray()
            val latest = mega.getChildren(folder).filter { it.isFile && SIKI_DETAILS_NAME.matches(it.name) }
                .groupBy { SIKI_DETAILS_NAME.matchEntire(it.name)!!.groupValues[1] }
                .values.mapNotNull { files -> files.maxByOrNull { it.name } }
            if (latest.size > 32 || latest.any { it.size !in 1..MAX_EXCHANGE_BYTES })
                throw IOException("スレの追加情報の件数またはサイズが上限を超えています")
            latest.map { describe(it) }.toTypedArray()
        }
    }

    @JvmStatic
    fun downloadSikiSync(context: Context, file: MegaFile): File = runBlocking {
        requireSupportedAndroid()
        val supported = SIKI_SYNC_NAME.matches(file.name) || SIKI_ORIGIN_NAME.matches(file.name) || SIKI_DETAILS_NAME.matches(file.name) || isSikiHistoryName(file.name) || isChMateHistoryName(file.name)
        if (!supported || file.size !in 1..MAX_EXCHANGE_BYTES) throw IOException("同期ファイルの形式が不正です")
        withSession(context, retryRead = true) { mega ->
            val node = mega.getNodeByHash(file.hash) ?: throw IOException("MEGA上の同期ファイルが見つかりません")
            val valid = SIKI_SYNC_NAME.matches(node.name) || SIKI_ORIGIN_NAME.matches(node.name) || SIKI_DETAILS_NAME.matches(node.name) || isSikiHistoryName(node.name) || isChMateHistoryName(node.name)
            if (!valid || node.name != file.name || node.size != file.size || node.size !in 1..MAX_EXCHANGE_BYTES)
                throw IOException("MEGA上の同期ファイルが変更されました")
            val output = HaiagaruBackupArchive.temporary(context)
            try { downloadTo(mega, node, output); output }
            catch (error: Throwable) { output.delete(); throw error }
        }
    }

    /** Upload one merged v2 state after the caller has applied and merged the remote snapshot. */
    @JvmStatic
    fun uploadSikiSync(context: Context, source: File, mergedHashes: Set<String>): String = runBlocking {
        requireSupportedAndroid()
        if (!source.isFile || source.length() !in 1..MAX_EXCHANGE_BYTES) throw IOException("同期データのサイズが不正です")
        withSession(context) { mega ->
            val folder = sikiFolder(mega, create = true) ?: throw IOException("MEGAの同期フォルダを開けません")
            val previous = mega.getChildren(folder).filter { it.isFile && it.hash in mergedHashes && SIKI_SYNC_NAME.matches(it.name) }
            val name = "haiagaru-siki-sync-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(4)}.v2.json"
            val uploaded = FileInputStream(source).asSource().buffered().use { input ->
                CancellationToken().use { token -> mega.uploadFile(folder, name, source.length(), input, token) }
            }
            if (uploaded.size != source.length()) throw IOException("同期データのアップロード後サイズが一致しません")
            val verification = HaiagaruBackupArchive.temporary(context)
            try {
                downloadTo(mega, uploaded, verification)
                if (!digest(source).contentEquals(digest(verification))) throw IOException("同期データの検証に失敗しました")
            } finally { verification.delete() }
            previous.sortedByDescending { it.timestamp.toEpochMilliseconds() }.drop(4).forEach { old ->
                if (old.hash != uploaded.hash) runCatching { mega.delete(old, destroy = false) }
            }
            name
        }
    }

    @JvmStatic
    fun uploadSikiOrigin(context: Context, source: File, device: String): String =
        uploadSikiDeviceFile(context, source, device, "origin", SIKI_ORIGIN_NAME)

    @JvmStatic
    fun uploadSikiPhonePosts(context: Context, source: File, device: String): String =
        uploadSikiDeviceFile(context, source, device, "details", SIKI_PHONE_DETAILS_NAME)

    private fun uploadSikiDeviceFile(context: Context, source: File, device: String, kind: String, pattern: Regex): String = runBlocking {
        requireSupportedAndroid()
        if (!Regex("[a-f0-9]{32}").matches(device) || !source.isFile || source.length() !in 1..MAX_EXCHANGE_BYTES)
            throw IOException("同期元データの形式が不正です")
        withSession(context) { mega ->
            val folder = sikiFolder(mega, create = true) ?: throw IOException("MEGAの同期フォルダを開けません")
            val prefix = "haiagaru-siki-$kind-phone-$device-"
            val previous = mega.getChildren(folder).filter { it.isFile && it.name.startsWith(prefix) && pattern.matches(it.name) }
            val newest = previous.maxByOrNull { it.name }
            if (kind == "details" && newest != null && newest.size == source.length()) {
                val existing = HaiagaruBackupArchive.temporary(context)
                try {
                    downloadTo(mega, newest, existing)
                    if (digest(source).contentEquals(digest(existing))) return@withSession newest.name
                } finally { existing.delete() }
            }
            val stamp = maxOf(System.currentTimeMillis(), (newest?.name?.removePrefix(prefix)?.take(13)?.toLongOrNull() ?: 0) + 1)
            val name = "$prefix$stamp-${UUID.randomUUID().toString().take(4)}.v1.json"
            val uploaded = FileInputStream(source).asSource().buffered().use { input ->
                CancellationToken().use { token -> mega.uploadFile(folder, name, source.length(), input, token) }
            }
            if (uploaded.size != source.length()) throw IOException("同期元データのアップロード後サイズが一致しません")
            val verification = HaiagaruBackupArchive.temporary(context)
            try {
                downloadTo(mega, uploaded, verification)
                if (!digest(source).contentEquals(digest(verification))) throw IOException("同期元データの検証に失敗しました")
            } finally { verification.delete() }
            previous.forEach { old ->
                if (old.hash != uploaded.hash) runCatching { mega.delete(old, destroy = false) }
            }
            name
        }
    }

    @JvmStatic
    fun deleteSikiMerged(context: Context): Int = runBlocking {
        requireSupportedAndroid()
        withSession(context) { mega ->
            val folder = sikiFolder(mega, create = false) ?: return@withSession 0
            val files = mega.getChildren(folder).filter { it.isFile && SIKI_SYNC_NAME.matches(it.name) }
            for (file in files) {
                try {
                    retryTransient { mega.delete(file, destroy = false) }
                } catch (failure: MegaException) {
                    // Retrying an interrupted deletion may find the same node already removed.
                    if (failure.code != -9) throw failure
                }
            }
            files.size
        }
    }

    private fun isSikiHistoryName(name: String): Boolean = name == "siki-reading-history.v1.json"
        || Regex("siki-reading-history-[0-9]{13}[.]v1[.]json").matches(name)

    private fun isChMateHistoryName(name: String): Boolean = name == "chmate-reading-history.v1.json"
        || Regex("chmate-reading-history-[0-9]{13}[.]v1[.]json").matches(name)

    private suspend fun downloadTo(mega: Mega, node: Node, output: File) {
        if (output.parentFile!!.usableSpace < node.size + 8L * 1024 * 1024) throw IOException("バックアップ取得用の空き容量が不足しています")
        FileOutputStream(output).asSink().buffered().use { sink ->
            CancellationToken().use { token -> mega.downloadFile(node, sink, token) }
        }
        if (output.length() != node.size) throw IOException("取得したバックアップのサイズが一致しません")
    }

    private suspend fun cleanupStagedUpload(mega: Mega, folder: Node, stagingName: String) =
        withContext(NonCancellable) {
            try {
                mega.getChildren(folder).filter { it.isFile && it.name == stagingName }.forEach { partial ->
                    try { retryTransient { mega.delete(partial, destroy = false) } }
                    catch (failure: Exception) {
                        android.util.Log.w("HaiagaruMEGA", "Could not remove an incomplete staged backup", failure)
                    }
                }
            } catch (failure: Exception) {
                android.util.Log.w("HaiagaruMEGA", "Could not inspect incomplete staged backup", failure)
            }
        }

    private fun digest(file: File): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest()
    }

    private suspend fun folder(mega: Mega, create: Boolean): Node? {
        val root = mega.getFileSystem().root ?: throw IOException("MEGAのファイル一覧を取得できません")
        return mega.getChildren(root).firstOrNull { it.isFolder && it.name == FOLDER }
            ?: if (create) mega.createDir(FOLDER, root) else null
    }

    private suspend fun sikiFolder(mega: Mega, create: Boolean): Node? {
        val rootFolder = folder(mega, create) ?: return null
        return mega.getChildren(rootFolder).firstOrNull { it.isFolder && it.name == "SikiSync" }
            ?: if (create) mega.createDir("SikiSync", rootFolder) else null
    }

    private fun megaFailure(error: Throwable): MegaException? =
        generateSequence(error) { it.cause }.filterIsInstance<MegaException>().firstOrNull()

    @JvmStatic
    fun failureMessage(error: Throwable): String {
        val mega = megaFailure(error)
        return when (val code = mega?.code) {
            -15 -> "MEGAのログイン有効期限が切れました。MEGA設定から再ログインしてください (ESID -15)"
            -3, -4, -18 -> "MEGAの一時的な通信制限です。時間をおいて再同期してください ($code)"
            -11 -> "MEGA上の共有ファイルへのアクセスが許可されていません (EACCESS -11)"
            -16 -> "MEGAアカウントが制限されています (EBLOCKED -16)"
            -9 -> "MEGA上の共有ファイルが見つかりません (ENOENT -9)"
            null -> if (mega != null) "MEGA APIから正常な応答を取得できませんでした。再ログインまたは通信環境を確認してください"
                else if (transientFailure(error)) "MEGAへの通信がタイムアウトしました"
                else if (error is IOException && error.message in setOf("MEGAにログインしてください",
                    "同期ファイルの件数またはサイズが上限を超えています", "同期元ファイルが上限を超えています",
                    "スレの追加情報の件数またはサイズが上限を超えています",
                    "保存済みMEGAセッションが不正です。再ログインしてください")) error.message!!
                else error.javaClass.simpleName
            else -> "MEGA APIエラー ($code)"
        }
    }

    private fun transientFailure(error: Throwable): Boolean {
        val mega = megaFailure(error)
        val code = mega?.code
        if (mega != null && (code == null || code == -3 || code == -4 || code == -5 || code == -18)) return true
        return generateSequence(error) { it.cause }.any {
            it is java.net.SocketTimeoutException || it is java.net.ConnectException ||
                it is java.net.UnknownHostException || it is io.ktor.client.plugins.HttpRequestTimeoutException
        }
    }

    private suspend fun <T> retryTransient(action: suspend () -> T): T {
        for (attempt in 0..2) {
            try { return action() }
            catch (failure: Exception) {
                if (attempt == 2 || !transientFailure(failure)) throw failure
                delay(750L * (attempt + 1))
            }
        }
        error("unreachable")
    }

    private suspend fun openSession(context: Context): Mega =
        retryTransient {
            val mega = createQuietClient()
            try {
                mega.fastLogin(HaiagaruMegaSession.readSession(context))
                mega
            } catch (failure: Exception) {
                runCatching { closeClient(mega) }
                if (megaFailure(failure)?.code == -15) {
                    HaiagaruMegaSession.removeSession(context)
                }
                throw failure
            }
        }

    /** A sync job reads many files; authenticate and load the MEGA filesystem once on its worker. */
    @JvmStatic
    fun beginSikiSession(context: Context): Unit = runBlocking {
        check(sikiSession.get() == null)
        sikiSession.set(openSession(context))
    }

    @JvmStatic
    fun endSikiSession(): Unit = runBlocking {
        val mega = sikiSession.get()
        sikiSession.remove()
        if (mega != null) runCatching { closeClient(mega) }
        Unit
    }

    private suspend fun <T> withSession(context: Context, retryRead: Boolean = false, action: suspend (Mega) -> T): T {
        val scoped = sikiSession.get()
        val mega = scoped ?: openSession(context)
        try {
            return if (retryRead) retryTransient { action(mega) } else action(mega)
        } catch (failure: Exception) {
            if (megaFailure(failure)?.code == -15) HaiagaruMegaSession.removeSession(context)
            throw failure
        } finally {
            if (scoped == null) runCatching { closeClient(mega) }
        }
    }

    private fun requireSupportedAndroid() {
        if (Build.VERSION.SDK_INT < 24) throw IOException("MEGA同期にはAndroid 7以降が必要です")
    }

    /** The upstream beta client prints request URLs (including session IDs). Replace its HTTP client before any call. */
    private fun createQuietClient(): Mega {
        val logger = MegaLogger().apply {
            minLogLevel = MegaLogLevel.ERROR
            addListener(object : MegaLogListener {
                override fun onLogMessage(level: MegaLogLevel, message: String, throwable: Throwable?) {}
            })
        }
        val mega = Mega(megaLogger = logger, userAgent = "Haiagaru-Morphe", maxConcurrentChunks = 2)
        val field = Mega::class.java.getDeclaredField("httpClient").apply { isAccessible = true }
        val previous = field.get(mega) as HttpClient
        val quiet = HttpClient(OkHttp) {
            expectSuccess = false
            install(UserAgent) { agent = "Haiagaru-Morphe" }
            install(HttpTimeout) {
                requestTimeoutMillis = 30_000
                connectTimeoutMillis = 30_000
                socketTimeoutMillis = 30_000
            }
            install(ContentNegotiation) {
                json(Json { prettyPrint = true; isLenient = true; ignoreUnknownKeys = true })
            }
        }
        field.set(mega, quiet)
        previous.close()
        return mega
    }

    private suspend fun closeClient(mega: Mega) {
        try {
            mega.logout()
        } finally {
            val field = Mega::class.java.getDeclaredField("httpClient").apply { isAccessible = true }
            (field.get(mega) as? HttpClient)?.close()
        }
    }
}
