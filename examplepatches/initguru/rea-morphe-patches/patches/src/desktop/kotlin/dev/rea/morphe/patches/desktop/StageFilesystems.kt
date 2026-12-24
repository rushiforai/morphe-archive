package dev.rea.morphe.patches.desktop

internal object StageFilesystems {
    // ext2/3/4, XFS, Btrfs, tmpfs, F2FS, ZFS.
    private val linuxLocalFilesystems = setOf(
        0xef53L, 0x58465342L, 0x9123683eL, 0x1021994L, 0xf2f52010L, 0x2fc12fc1L,
    )

    fun isSupportedLinuxMagic(value: Long): Boolean = value in linuxLocalFilesystems
}
