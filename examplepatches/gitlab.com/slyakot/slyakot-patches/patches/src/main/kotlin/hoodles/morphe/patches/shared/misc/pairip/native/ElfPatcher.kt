package hoodles.morphe.patches.shared.misc.pairip.native

/**
 * JNI bridge to the prebuilt ELF relocation helper from hoodles/morphe-patches
 * (GPLv3, Copyright 2026 Hoo-dles). The native symbols are registered under this
 * exact package and class name, so this class must not be renamed.
 */
data class RelocationEntry(val address: Long, val symbol: String)

object ElfPatcher {
    @JvmStatic
    external fun addRelocations(path: String, patches: Array<RelocationEntry>): Boolean
}
