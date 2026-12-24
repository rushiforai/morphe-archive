package dev.rea.morphe.patches.desktop

import java.io.IOException
import java.nio.file.FileAlreadyExistsException
import java.nio.file.FileSystems
import java.nio.file.Path
import java.util.UUID

internal class SecureStagingUnavailable : IOException()
internal class StageDestinationExists : IOException()

internal class StageWriter private constructor(
    private val parent: StageDirectory,
    private val rootName: String,
    private val temporary: Boolean,
) : AutoCloseable {
    fun write(entries: Map<String, ByteArray>) {
        val payloads = entries.toSortedMap().map { (entry, bytes) -> safeSegments(entry) to bytes }
        val handles = ArrayDeque<StageDirectory>()
        val created = ArrayDeque<Created>()

        fun createDirectory(parent: StageDirectory, name: String): StageDirectory {
            parent.mkdir(name)
            created.addFirst(Created(parent, name, directory = true))
            return parent.open(name).also(handles::addFirst)
        }

        var failure: Throwable? = null
        try {
            val stage = try {
                createDirectory(parent, rootName)
            } catch (collision: FileAlreadyExistsException) {
                if (temporary) throw collision
                throw StageDestinationExists()
            }
            val directories = mutableMapOf(emptyList<String>() to stage)
            for ((segments, bytes) in payloads) {
                var directory = stage
                for (depth in 1 until segments.size) {
                    directory = directories.getOrPut(segments.take(depth)) {
                        createDirectory(directory, segments[depth - 1])
                    }
                }
                val name = segments.last()
                directory.writeNew(name, bytes)
                created.addFirst(Created(directory, name, directory = false))
            }
        } catch (error: Throwable) {
            failure = error
        } finally {
            fun cleanup(action: () -> Unit) {
                try {
                    action()
                } catch (error: Throwable) {
                    val first = failure
                    if (first == null) failure = error else first.addSuppressed(error)
                }
            }
            if (temporary || failure != null) {
                for (item in created) cleanup { item.parent.delete(item.name, item.directory) }
            }
            for (handle in handles) cleanup(handle::close)
        }
        failure?.let { throw it }
    }

    override fun close() = parent.close()

    private data class Created(val parent: StageDirectory, val name: String, val directory: Boolean)

    companion object {
        private const val TEMP_PREFIX = "rea-patch-stage-"

        fun prepare(destination: String?): StageWriter {
            if ("posix" !in FileSystems.getDefault().supportedFileAttributeViews()) {
                throw SecureStagingUnavailable()
            }
            val temporary = destination == null
            val base: Path
            val rootName: String
            if (destination == null) {
                // The JVM temp path can contain the macOS system /var alias.
                base = Path.of(System.getProperty("java.io.tmpdir")).toRealPath()
                rootName = TEMP_PREFIX + UUID.randomUUID()
            } else {
                if (destination == "/") throw StageDestinationExists()
                // NIO drops repeated and trailing separators; validate the original spelling.
                safeSegments(destination.removePrefix("/"))
                val absolute = Path.of(destination).toAbsolutePath()
                base = absolute.parent
                rootName = absolute.fileName.toString()
            }
            var current = StageDirectory.openRoot(checkNotNull(base.root))
            try {
                for (component in base) {
                    val name = safeSegments(component.toString()).single()
                    val next = current.open(name)
                    val previous = current
                    current = next
                    previous.close()
                }
                if (!temporary) current.requireAbsent(rootName)
                current.requirePrivateCreationParent()
                return StageWriter(current, rootName, temporary)
            } catch (failure: Throwable) {
                try {
                    current.close()
                } catch (cleanup: Throwable) {
                    failure.addSuppressed(cleanup)
                }
                throw failure
            }
        }

        private fun safeSegments(value: String): List<String> = value.split('/').also { segments ->
            require(segments.all { it.isNotEmpty() && it != "." && it != ".." &&
                it.none { char -> char.isISOControl() || char == '\\' || char == ':' } }) { "unsafe stage path" }
        }
    }
}
