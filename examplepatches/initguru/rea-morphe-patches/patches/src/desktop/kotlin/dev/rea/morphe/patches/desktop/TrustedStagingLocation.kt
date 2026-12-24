package dev.rea.morphe.patches.desktop

import java.io.IOException
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.nio.file.FileAlreadyExistsException
import java.nio.file.FileStore
import java.nio.file.FileSystems
import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.nio.file.StandardOpenOption.CREATE_NEW
import java.nio.file.StandardOpenOption.READ
import java.nio.file.StandardOpenOption.WRITE
import java.nio.file.attribute.BasicFileAttributes
import java.nio.file.attribute.PosixFileAttributeView
import java.nio.file.attribute.PosixFilePermissions
import java.security.MessageDigest
import java.util.UUID

internal class InvalidPatchDestination : IOException()

internal class TrustedStagingLocation private constructor(
    val resolvedParent: Path,
    private val parentHandle: StageDirectory,
    private val parentKey: Any,
    private val store: FileStore,
    private val destinationName: String,
) : AutoCloseable {
    val destination: Path = resolvedParent.resolve(destinationName)

    fun stage(): PublicationStage {
        requireIdentity(resolvedParent, parentKey)
        val name = ".rea-patch-${UUID.randomUUID()}"
        parentHandle.mkdir(name)
        try {
            val handle = parentHandle.open(name)
            try {
                return PublicationStage(name, handle)
            } catch (failure: Throwable) {
                try { handle.close() } catch (cleanup: Throwable) { failure.addSuppressed(cleanup) }
                throw failure
            }
        } catch (failure: Throwable) {
            try { parentHandle.delete(name, true) } catch (cleanup: Throwable) { failure.addSuppressed(cleanup) }
            throw failure
        }
    }

    inner class PublicationStage(
        private val name: String,
        private val handle: StageDirectory,
    ) : AutoCloseable {
        private val path = resolvedParent.resolve(name)
        private val key = directoryKey(path, private = true)
        private val snapshotDir get() = path.resolve("snapshot")
        private val workDir get() = path.resolve("work")
        val snapshot get() = snapshotDir.resolve("input.apk")
        val unsigned get() = workDir.resolve("unsigned.apk")
        val signed get() = workDir.resolve("signed.apk")
        private val snapshotHandle: StageDirectory
        private val workHandle: StageDirectory
        private val workKey: Any
        var published = false
            private set

        init {
            checkStore(path)
            snapshotHandle = subdirectory("snapshot").first
            try {
                val work = subdirectory("work")
                workHandle = work.first
                workKey = work.second
            } catch (failure: Throwable) {
                try { snapshotHandle.close() } catch (cleanup: Throwable) { failure.addSuppressed(cleanup) }
                try { handle.delete("snapshot", true) } catch (cleanup: Throwable) { failure.addSuppressed(cleanup) }
                throw failure
            }
        }

        private fun subdirectory(relative: String): Pair<StageDirectory, Any> {
            handle.mkdir(relative)
            try {
                val child = path.resolve(relative)
                val childKey = directoryKey(child, private = true)
                checkStore(child)
                return handle.open(relative) to childKey
            } catch (failure: Throwable) {
                try { handle.delete(relative, true) } catch (cleanup: Throwable) { failure.addSuppressed(cleanup) }
                throw failure
            }
        }

        fun capture(input: Path): Path {
            val maxBytes = DesktopHost.admissionBudget.maxInputBytes
            require(Files.isRegularFile(input))
            Files.newInputStream(input).use { source ->
                Files.newByteChannel(snapshot, setOf(CREATE_NEW, WRITE, NOFOLLOW_LINKS), ownerFile).use { sink ->
                    val bytes = ByteArray(COPY_BUFFER)
                    var total = 0L
                    while (true) {
                        val count = source.read(bytes)
                        if (count == -1) break
                        total += count
                        require(total <= maxBytes)
                        val buffer = ByteBuffer.wrap(bytes, 0, count)
                        while (buffer.hasRemaining()) sink.write(buffer)
                    }
                }
            }
            val originalKey = fileKey(snapshot)
            Files.setPosixFilePermissions(snapshot, ownerReadOnly)
            require(originalKey == fileKey(snapshot) &&
                Files.getAttribute(snapshot, "unix:uid", NOFOLLOW_LINKS) == StageDirectory.effectiveUid() &&
                Files.getPosixFilePermissions(snapshot, NOFOLLOW_LINKS) == ownerReadOnly)
            return snapshot
        }

        fun probePublication(beforeSync: () -> Unit) {
            checkIdentities()
            val prefix = ".rea-publication-probe-${UUID.randomUUID()}"
            val first = resolvedParent.resolve("$prefix-a")
            val second = resolvedParent.resolve("$prefix-b")
            val linked = resolvedParent.resolve("$prefix-link")
            val owned = ArrayDeque<Path>()
            var primary: Throwable? = null
            try {
                for ((file, value) in listOf(first to 1.toByte(), second to 2.toByte())) {
                    FileChannel.open(file, setOf(CREATE_NEW, WRITE, NOFOLLOW_LINKS), ownerFile).use { channel ->
                        owned.addFirst(file)
                        checkStore(file)
                        val buffer = ByteBuffer.wrap(byteArrayOf(value))
                        while (buffer.hasRemaining()) channel.write(buffer)
                        beforeSync()
                        channel.force(true)
                    }
                }
                Files.createLink(linked, first)
                owned.addFirst(linked)
                checkStore(linked)
                try {
                    Files.createLink(linked, second)
                    throw SecureStagingUnavailable()
                } catch (_: FileAlreadyExistsException) {
                    require(Files.isSameFile(first, linked) && !Files.isSameFile(second, linked) &&
                        Files.readAllBytes(linked).contentEquals(byteArrayOf(1)))
                }
            } catch (failure: Throwable) {
                primary = failure
                throw failure
            } finally {
                try {
                    clean(owned.map { file -> { parentHandle.delete(file.fileName.toString(), false) } })
                } catch (cleanup: Throwable) {
                    if (primary == null) throw cleanup
                    primary.addSuppressed(cleanup)
                }
            }
            parentHandle.sync()
        }

        fun sealSigned() {
            Files.getFileAttributeView(signed, PosixFileAttributeView::class.java, NOFOLLOW_LINKS)
                .setPermissions(ownerReadOnly)
        }

        fun signedIdentity(): Any = signedAttributes().fileKey()

        private fun signedAttributes(): BasicFileAttributes {
            val stat = Files.readAttributes(signed, BasicFileAttributes::class.java, NOFOLLOW_LINKS)
            if (!stat.isRegularFile || stat.fileKey() == null) throw SecureStagingUnavailable()
            return stat
        }

        fun commit(validatedFile: Any, size: Long, sha256: String, beforeLink: () -> Unit) {
            checkIdentities()
            checkStore(signed)
            workHandle.sync()
            beforeLink()
            checkIdentities()
            val stat = signedAttributes()
            require(stat.fileKey() == validatedFile && stat.size() == size)
            val digest = MessageDigest.getInstance("SHA-256")
            Files.newInputStream(signed, READ, NOFOLLOW_LINKS).use { source ->
                val buffer = ByteArray(COPY_BUFFER)
                var remaining = size
                while (remaining > 0) {
                    val count = source.read(buffer, 0, minOf(remaining, buffer.size.toLong()).toInt())
                    require(count > 0)
                    digest.update(buffer, 0, count)
                    remaining -= count
                }
                require(source.read() == -1)
            }
            require(digest.digest().toHexString() == sha256)
            val checked = signedAttributes()
            require(checked.fileKey() == validatedFile && checked.size() == size &&
                Files.getPosixFilePermissions(signed, NOFOLLOW_LINKS) == ownerReadOnly)
            Files.createLink(destination, signed)
            published = true
        }

        fun syncPublishedParent() = parentHandle.sync()

        private fun checkIdentities() {
            requireIdentity(resolvedParent, parentKey)
            requireIdentity(path, key)
            requireIdentity(workDir, workKey)
            checkStore(path)
        }

        override fun close() = clean(listOf(
            { workHandle.deleteFileIfPresent(unsigned.fileName.toString()) },
            { workHandle.deleteFileIfPresent(signed.fileName.toString()) },
            { snapshotHandle.deleteFileIfPresent(snapshot.fileName.toString()) }, workHandle::close, snapshotHandle::close,
            { handle.delete("work", true) }, { handle.delete("snapshot", true) },
            handle::close, { parentHandle.delete(name, true) },
        ))
    }

    private fun checkStore(path: Path) {
        if (Files.getFileStore(path) != store) throw SecureStagingUnavailable()
    }

    override fun close() = parentHandle.close()

    companion object {
        private const val COPY_BUFFER = 64 * 1024
        private val ownerReadOnly = PosixFilePermissions.fromString("r--------")
        val ownerFile = PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------"))

        fun prove(output: Path, inputs: List<Path>): TrustedStagingLocation {
            val absolute = output.toAbsolutePath()
            val normalized = absolute.normalize()
            val aliases = inputs.any { input ->
                input.toAbsolutePath().normalize() == normalized ||
                    (Files.exists(absolute) && Files.exists(input) && Files.isSameFile(absolute, input))
            }
            if (aliases || present(absolute)) throw InvalidPatchDestination()
            val base = absolute.parent ?: throw InvalidPatchDestination()
            if ("posix" !in FileSystems.getDefault().supportedFileAttributeViews() ||
                output.fileSystem != FileSystems.getDefault() || base != base.normalize()) {
                throw SecureStagingUnavailable()
            }
            val root = checkNotNull(base.root)
            var handle = StageDirectory.openRoot(root)
            try {
                handle.requireOwnership(destinationParent = base == root)
                var current = root
                for (part in base) {
                    val next = handle.open(part.toString())
                    val previous = handle
                    handle = next
                    previous.close()
                    current = current.resolve(part)
                    handle.requireOwnership(destinationParent = current == base)
                }
                val resolved = base.toRealPath()
                if (resolved != base) throw SecureStagingUnavailable()
                val key = directoryKey(resolved)
                handle.requireAbsent(absolute.fileName.toString())
                handle.requireLocalFilesystem()
                return TrustedStagingLocation(resolved, handle, key, Files.getFileStore(resolved),
                    absolute.fileName.toString())
            } catch (failure: Throwable) {
                try { handle.close() } catch (cleanup: Throwable) { failure.addSuppressed(cleanup) }
                throw failure
            }
        }

        private fun present(path: Path): Boolean = try {
            Files.readAttributes(path, BasicFileAttributes::class.java, NOFOLLOW_LINKS)
            true
        } catch (_: NoSuchFileException) {
            false
        }

        private fun fileKey(path: Path): Any =
            Files.readAttributes(path, BasicFileAttributes::class.java, NOFOLLOW_LINKS).fileKey()
                ?: throw SecureStagingUnavailable()

        private fun directoryKey(path: Path, private: Boolean = false): Any {
            if (!Files.isDirectory(path, NOFOLLOW_LINKS)) throw SecureStagingUnavailable()
            if (private && (Files.getPosixFilePermissions(path, NOFOLLOW_LINKS) !=
                PosixFilePermissions.fromString("rwx------") ||
                Files.getAttribute(path, "unix:uid", NOFOLLOW_LINKS) != StageDirectory.effectiveUid())) {
                throw SecureStagingUnavailable()
            }
            return fileKey(path)
        }

        private fun requireIdentity(path: Path, key: Any) {
            if (directoryKey(path) != key) throw SecureStagingUnavailable()
        }

        private fun clean(actions: List<() -> Unit>) {
            var first: Throwable? = null
            for (action in actions) {
                try { action() } catch (failure: Throwable) {
                    if (first == null) first = failure else first.addSuppressed(failure)
                }
            }
            first?.let { throw it }
        }
    }
}
