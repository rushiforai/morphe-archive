package dev.rea.morphe.patches.desktop

import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.NativeLibrary
import com.sun.jna.Platform
import com.sun.jna.ptr.IntByReference
import com.sun.jna.ptr.PointerByReference
import java.io.IOException
import java.nio.charset.Charset
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Path

/** Only the filesystem root is opened by path; other names are validated single components. */
internal class StageDirectory private constructor(private val fd: Int, private val posix: Posix) : AutoCloseable {
    fun open(name: String): StageDirectory = StageDirectory(
        checked(posix.openAt.invokeInt(arrayOf(fd, nativeName(name),
            O_RDONLY or posix.directory or posix.noFollow or posix.closeOnExec))), posix,
    )

    fun requireAbsent(name: String) = Memory(STAT_BUFFER_BYTES).use { stat ->
        val result = if (posix.darwin) {
            posix.statAt!!.invokeInt(arrayOf(fd, nativeName(name), stat, DARWIN_AT_SYMLINK_NOFOLLOW))
        } else {
            posix.statx(fd, name, LINUX_AT_SYMLINK_NOFOLLOW, stat)
        }
        if (result == 0) {
            throw StageDestinationExists()
        }
        if (Native.getLastError() != ENOENT) throw IOException("stage destination check failed")
    }

    fun requirePrivateCreationParent() {
        requireOwnership(destinationParent = false, inspectAcl = false)
        requireLocalFilesystem()
        posix.aclGet?.let { get ->
            val acl = get.invokePointer(arrayOf(fd, ACL_TYPE_EXTENDED))
            if (acl == null) {
                if (Native.getLastError() != ENOENT) throw SecureStagingUnavailable()
            } else {
                checked(posix.aclFree!!.invokeInt(arrayOf(acl)))
                throw SecureStagingUnavailable()
            }
        }
    }

    fun requireOwnership(destinationParent: Boolean, inspectAcl: Boolean = true) {
        val (mode, owner) = statModeOwner(fd, posix)
        if (!trustedDirectoryMode(owner, effectiveUid(), mode, destinationParent)) {
            throw SecureStagingUnavailable()
        }
        if (inspectAcl) requireAcl(fd, posix, owner, passwordFile = false)
    }

    fun requireLocalFilesystem() {
        Memory(STAT_FS_BUFFER_BYTES).use { fs ->
            if (posix.statFs.invokeInt(arrayOf(fd, fs)) != 0) throw SecureStagingUnavailable()
            val local = if (posix.darwin) {
                fs.getInt(64) and (MNT_LOCAL or MNT_IGNORE_OWNERSHIP) == MNT_LOCAL &&
                    fs.getString(72) in setOf("apfs", "hfs")
            } else {
                StageFilesystems.isSupportedLinuxMagic(fs.getLong(0))
            }
            if (!local) throw SecureStagingUnavailable()
        }
    }

    private fun requireAcl(fd: Int, posix: Posix, owner: Int, passwordFile: Boolean) {
        if (!posix.darwin) {
            // Linux access/default ACLs use the kernel's versioned POSIX ACL xattr format.
            Memory(4096).use { buffer ->
                val keys = if (passwordFile) listOf("system.posix_acl_access")
                    else listOf("system.posix_acl_access", "system.posix_acl_default")
                for (key in keys) {
                    val size = posix.getXattr!!.invokeLong(arrayOf(fd, key, buffer, buffer.size()))
                    if (size < 0) {
                        if (Native.getLastError() !in setOf(LINUX_ENODATA, LINUX_ENOTSUP)) {
                            throw SecureStagingUnavailable()
                        }
                    } else {
                        if (size !in 4..buffer.size() || (size - 4) % 8 != 0L || buffer.getInt(0) != 2) {
                            throw SecureStagingUnavailable()
                        }
                        for (entry in 4L until size step 8) {
                            val tag = buffer.getShort(entry).toInt()
                            val permission = buffer.getShort(entry + 2).toInt()
                            val uid = buffer.getInt(entry + 4)
                            val rights = if (passwordFile) 6 else 2
                            if (tag !in setOf(1, 2, 4, 8, 16, 32) || permission !in 0..7 ||
                                permission and rights != 0 && (tag == 4 || tag == 8 || tag == 32 ||
                                tag == 2 && uid != owner && uid != 0)) throw SecureStagingUnavailable()
                        }
                    }
                }
            }
            return
        }
        val acl = posix.aclGet!!.invokePointer(arrayOf(fd, ACL_TYPE_EXTENDED))
        if (acl == null) {
            if (Native.getLastError() != ENOENT) throw SecureStagingUnavailable()
            return
        }
        try {
            checked(posix.aclValid!!.invokeInt(arrayOf(acl)))
            val entry = PointerByReference()
            val tag = IntByReference()
            Memory(16).use { ownerId ->
                Memory(16).use { rootId ->
                    if (posix.userUuid!!.invokeInt(arrayOf(owner, ownerId)) != 0 ||
                        posix.userUuid.invokeInt(arrayOf(0, rootId)) != 0) throw SecureStagingUnavailable()
                    for (index in 0 until DARWIN_MAX_ACL_ENTRIES) {
                        if (posix.aclEntry!!.invokeInt(arrayOf(acl, index, entry)) != 0) {
                            if (Native.getLastError() == EINVAL) return
                            throw SecureStagingUnavailable()
                        }
                        checked(posix.aclTag!!.invokeInt(arrayOf(entry.value, tag)))
                        when (tag.value) {
                            ACL_DENY -> continue
                            ACL_ALLOW -> Unit
                            else -> throw SecureStagingUnavailable()
                        }
                        val permissions = Memory(8).use { mask ->
                            checked(posix.aclMask!!.invokeInt(arrayOf(entry.value, mask)))
                            mask.getLong(0)
                        }
                        val rights = if (passwordFile) ACL_MUTATION_RIGHTS or ACL_READ_DATA else ACL_MUTATION_RIGHTS
                        if (permissions and rights == 0L) continue
                        val principal = posix.aclQualifier!!.invokePointer(arrayOf(entry.value))
                            ?: throw SecureStagingUnavailable()
                        try {
                            val id = principal.getByteArray(0, 16)
                            if (!id.contentEquals(ownerId.getByteArray(0, 16)) &&
                                !id.contentEquals(rootId.getByteArray(0, 16))) throw SecureStagingUnavailable()
                        } finally {
                            checked(posix.aclFree!!.invokeInt(arrayOf(principal)))
                        }
                    }
                    throw SecureStagingUnavailable()
                }
            }
        } finally {
            checked(posix.aclFree!!.invokeInt(arrayOf(acl)))
        }
    }

    fun sync() { checked(posix.sync.invokeInt(arrayOf(fd))) }

    private fun readPassword(buffer: ByteArray): Int {
        val (mode, owner) = statModeOwner(fd, posix)
        if (mode and TYPE_MASK != REGULAR || owner != effectiveUid() || mode and GROUP_OR_OTHER != 0 ||
            mode and OWNER_READ == 0) throw SecureStagingUnavailable()
        requireAcl(fd, posix, owner, passwordFile = true)
        return Memory(buffer.size.toLong()).use { native ->
            try {
                var size = 0
                while (size < buffer.size) {
                    val count = posix.read.invokeLong(arrayOf(fd, native.share(size.toLong()), buffer.size - size))
                    if (count == 0L) break
                    if (count < 0) throw IOException("password read failed")
                    size += count.toInt()
                }
                native.read(0, buffer, 0, size)
                size
            } finally {
                native.clear()
            }
        }
    }

    fun mkdir(name: String) {
        val result = posix.mkdirAt.invokeInt(arrayOf(fd, nativeName(name), OWNER_DIRECTORY_MODE))
        if (result < 0 && Native.getLastError() == EEXIST) throw FileAlreadyExistsException(name)
        checked(result)
    }

    fun writeNew(name: String, bytes: ByteArray) {
        val flags = O_WRONLY or posix.create or posix.exclusive or posix.noFollow or posix.closeOnExec
        val file = checked(posix.openFileAt.openat(fd, nativeName(name), flags, OWNER_FILE_MODE))
        try {
            AutoCloseable { checked(posix.close.invokeInt(arrayOf(file))) }.use {
                if (bytes.isNotEmpty()) Memory(minOf(bytes.size, BUFFER_BYTES).toLong()).use { buffer ->
                    var offset = 0
                    while (offset < bytes.size) {
                        val count = minOf(buffer.size().toInt(), bytes.size - offset)
                        buffer.write(0, bytes, offset, count)
                        var written = 0L
                        while (written < count) {
                            val n = posix.write.invokeLong(arrayOf(file, buffer.share(written), count - written))
                            if (n <= 0) throw IOException("stage file write failed")
                            written += n
                        }
                        offset += count
                    }
                }
            }
        } catch (failure: Throwable) {
            try {
                delete(name, directory = false)
            } catch (cleanup: Throwable) {
                failure.addSuppressed(cleanup)
            }
            throw failure
        }
    }

    fun delete(name: String, directory: Boolean) {
        checked(posix.unlinkAt.invokeInt(arrayOf(fd, nativeName(name), if (directory) posix.removeDir else 0)))
    }

    fun deleteFileIfPresent(name: String) {
        val result = posix.unlinkAt.invokeInt(arrayOf(fd, nativeName(name), 0))
        if (result != 0 && Native.getLastError() != ENOENT) checked(result)
    }

    override fun close() {
        checked(posix.close.invokeInt(arrayOf(fd)))
    }

    interface OpenFileAt : Library {
        fun openat(parent: Int, name: ByteArray, flags: Int, vararg mode: Any): Int
    }

    interface LinuxSyscalls : Library {
        fun syscall(number: Long, vararg args: Any): Long
    }

    private class Posix(lib: NativeLibrary, val darwin: Boolean, arm64: Boolean) {
        val directory = when {
            darwin -> 0x100000
            arm64 -> 0x4000
            else -> 0x10000
        }
        val noFollow = when {
            darwin -> 0x100
            arm64 -> 0x8000
            else -> 0x20000
        }
        val closeOnExec = if (darwin) 0x1000000 else 0x80000
        val create = if (darwin) 0x200 else 0x40
        val exclusive = if (darwin) 0x800 else 0x80
        val removeDir = if (darwin) 0x80 else 0x200
        private val inodeSuffix = if (darwin && !arm64) "\$INODE64" else ""
        private val statxNumber = if (arm64) AARCH64_NR_STATX else X86_64_NR_STATX
        private val linuxSyscalls = if (darwin) null else Native.load(Platform.C_LIBRARY_NAME, LinuxSyscalls::class.java)

        val open = lib.getFunction("open")
        val openAt = lib.getFunction("openat")
        // Darwin arm64 passes a variadic mode argument differently from the fixed arguments.
        val openFileAt = Native.load(Platform.C_LIBRARY_NAME, OpenFileAt::class.java)
        val mkdirAt = lib.getFunction("mkdirat")
        val unlinkAt = lib.getFunction("unlinkat")
        val write = lib.getFunction("write")
        val read = lib.getFunction("read")
        val nonblocking = if (darwin) 4 else 0x800
        val close = lib.getFunction("close")
        val sync = lib.getFunction("fsync")
        val statAt = if (darwin) lib.getFunction("fstatat$inodeSuffix") else null
        val statFd = if (darwin) lib.getFunction("fstat$inodeSuffix") else null
        val statFs = lib.getFunction("fstatfs$inodeSuffix")
        val effectiveUser = lib.getFunction("geteuid")
        val aclGet = if (darwin) lib.getFunction("acl_get_fd_np") else null
        val aclFree = if (darwin) lib.getFunction("acl_free") else null
        val aclValid = if (darwin) lib.getFunction("acl_valid") else null
        val aclEntry = if (darwin) lib.getFunction("acl_get_entry") else null
        val aclTag = if (darwin) lib.getFunction("acl_get_tag_type") else null
        val aclMask = if (darwin) lib.getFunction("acl_get_permset_mask_np") else null
        val aclQualifier = if (darwin) lib.getFunction("acl_get_qualifier") else null
        val userUuid = if (darwin) lib.getFunction("mbr_uid_to_uuid") else null
        val getXattr = if (darwin) null else lib.getFunction("fgetxattr")

        fun statx(fd: Int, name: String, flags: Int, stat: Memory): Int {
            // Some glibc builds emulate statx on ENOSYS; require the kernel operation itself.
            val result = linuxSyscalls!!.syscall(statxNumber, fd, nativeName(name), flags, STATX_PARENT_FIELDS, stat)
            if (result == -1L && Native.getLastError() == ENOSYS) throw SecureStagingUnavailable()
            return result.toInt()
        }
    }

    companion object {
        private const val ENOENT = 2
        private const val EEXIST = 17
        private const val ENOSYS = 38
        private const val EINVAL = 22
        private const val LINUX_ENODATA = 61
        private const val LINUX_ENOTSUP = 95
        private const val DARWIN_AT_SYMLINK_NOFOLLOW = 0x20
        private const val LINUX_AT_SYMLINK_NOFOLLOW = 0x100
        private const val AT_EMPTY_PATH = 0x1000
        private const val AARCH64_NR_STATX = 291L
        private const val X86_64_NR_STATX = 332L
        private const val STATX_MODE = 0x02
        private const val STATX_UID = 0x08
        private const val STATX_PARENT_FIELDS = STATX_MODE or STATX_UID
        // struct statx from linux/stat.h, shared by both Linux ABIs.
        private const val STATX_MASK_OFFSET = 0L
        private const val STATX_UID_OFFSET = 20L
        private const val STATX_MODE_OFFSET = 28L
        private const val O_RDONLY = 0
        private const val O_WRONLY = 1
        private const val OWNER_DIRECTORY_MODE = 0x1c0 // 0700
        private const val OWNER_FILE_MODE = 0x180 // 0600
        private const val TYPE_MASK = 0xf000
        private const val REGULAR = 0x8000
        private const val OWNER_READ = 0x100
        private const val GROUP_OR_OTHER = 0x3f
        private const val GROUP_OR_OTHER_WRITE = 0x12 // 0022
        private const val STICKY = 0x200 // 01000
        private const val MNT_LOCAL = 0x1000
        private const val MNT_IGNORE_OWNERSHIP = 0x200000
        private const val ACL_TYPE_EXTENDED = 0x100
        private const val DARWIN_MAX_ACL_ENTRIES = 128
        private const val ACL_ALLOW = 1
        private const val ACL_DENY = 2
        private const val ACL_MUTATION_RIGHTS = 0x3574L
        private const val ACL_READ_DATA = 1L shl 1
        private const val STAT_BUFFER_BYTES = 256L
        private const val STAT_FS_BUFFER_BYTES = 4096L
        private const val BUFFER_BYTES = 64 * 1024
        private val nativeEncoding = Charset.forName(System.getProperty("sun.jnu.encoding"))
        private val posix by lazy {
            val darwin = Platform.isMac()
            val arm64 = Platform.isARM()
            if ((!darwin && !Platform.isLinux()) || (!arm64 && !Platform.isIntel()) || Native.POINTER_SIZE != 8) {
                throw SecureStagingUnavailable()
            }
            Posix(NativeLibrary.getInstance(Platform.C_LIBRARY_NAME), darwin, arm64)
        }

        fun effectiveUid(): Int = posix.effectiveUser.invokeInt(emptyArray())

        fun readPasswordFile(path: Path, buffer: ByteArray): Int {
            val api = posix
            val opened = checked(api.open.invokeInt(arrayOf(nativeName(path.toString()),
                O_RDONLY or api.noFollow or api.nonblocking or api.closeOnExec)))
            return StageDirectory(opened, api).use { it.readPassword(buffer) }
        }

        private fun statModeOwner(fd: Int, posix: Posix): Pair<Int, Int> = Memory(STAT_BUFFER_BYTES).use { stat ->
            if (posix.darwin) {
                if (posix.statFd!!.invokeInt(arrayOf(fd, stat)) != 0) throw SecureStagingUnavailable()
                (stat.getShort(4).toInt() and 0xffff) to stat.getInt(16)
            } else {
                if (posix.statx(fd, "", AT_EMPTY_PATH, stat) != 0 ||
                    stat.getInt(STATX_MASK_OFFSET) and STATX_PARENT_FIELDS != STATX_PARENT_FIELDS
                ) throw SecureStagingUnavailable()
                (stat.getShort(STATX_MODE_OFFSET).toInt() and 0xffff) to stat.getInt(STATX_UID_OFFSET)
            }
        }
        fun trustedDirectoryMode(owner: Int, user: Int, mode: Int, destinationParent: Boolean): Boolean =
            if (destinationParent) owner == user && mode and GROUP_OR_OTHER_WRITE == 0
            else (owner == user || owner == 0) && (mode and GROUP_OR_OTHER_WRITE == 0 || mode and STICKY != 0)

        fun openRoot(root: Path): StageDirectory = try {
            val api = posix
            StageDirectory(checked(api.open.invokeInt(arrayOf(nativeName(root.toString()),
                O_RDONLY or api.directory or api.closeOnExec))), api)
        } catch (_: LinkageError) {
            throw SecureStagingUnavailable()
        }

        private fun nativeName(name: String): ByteArray = name.toByteArray(nativeEncoding).also {
            require(it.toString(nativeEncoding) == name)
        } + 0.toByte()

        private fun checked(result: Int): Int {
            if (result >= 0) return result
            throw IOException("handle-relative stage operation failed")
        }
    }
}
