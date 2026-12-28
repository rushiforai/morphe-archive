package app.polishapps.patches.polomarket.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.polishapps.patches.shared.Constants.COMPATIBILITY_POLOMARKET

/** Kinds of home screen content, with the class ids that the Dart compiler gave them. */
internal enum class HomeSection(vararg val classIds: Int) {
    BANNERS(0x713, 0x70e), // BannersList, SingleBanner
    PRODUCTS(0x711, 0x712), // ProductsList, ProductsListWithPoloCard
    LEAFLETS(0x710), // CatalogsList
    BRANDS(0x70f), // BrandsList
    RECIPES(0x70d), // RecipesList
    LOYALTY_CAMPAIGNS(0x70c), // LoyaltyCampaignSection
}

/** The class ids that SectionWidgetsFactory compares with, in the order of its code. */
private val DISPATCHED_CLASS_IDS =
    listOf(0x713, 0x712, 0x710, 0x70e, 0x70f, 0x70d, 0x70c, 0x70a, 0x70b)

/** A comparison that never matches, because the class id in it is not used for sections. */
private const val FREE_SLOT = 0xf13ffcdfL // cmp x6, #0xfff

private const val SLOTS_START = 2

/** Where the check is in the library. Set by [homeSectionFilterPatch], which runs first. */
private var filterOffset = 0

/**
 * The server sends the home screen as a list of sections, and SectionWidgetsFactory turns each one into a
 * widget. The POLOkarta and recipes screens use the same code, but
 * only the home page passes an `onBannerPressed` callback. This adds a check to the start of that code:
 *
 *     if (onBannerPressed != null && hidden.contains(section.classId)) return const SizedBox.shrink();
 *
 * Null would not do: the list on the home page ends at the first null.
 * The check has a slot for each class id. They are all free until a patch calls [hideHomeSection].
 */
internal val homeSectionFilterPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_POLOMARKET)

    execute {
        editDartLibrary {
            val dispatcher = findCode(
                "section widget factory",
                listOf(
                    CodeWord(0xaa0003e4), // mov x4, x0
                    CodeWord(0xf85e03a3), // ldur x3, [x29, #-0x20] (onBannerPressed)
                    CodeWord(0xf81c03a4), // stur x4, [x29, #-0x40]
                    CodeWord(0xb800f083), // stur w3, [x4, #0xf]
                    CodeWord(0xf85d83a0), // ldur x0, [x29, #-0x28]
                    CodeWord(0xb8013080), // stur w0, [x4, #0x13]
                    CodeWord(0xf9401fa0), // ldr x0, [x29, #0x38]
                    CodeWord(0xb8017080), // stur w0, [x4, #0x17]
                    CodeWord(0xf94017a0), // ldr x0, [x29, #0x28]
                    CodeWord(0xb801b080), // stur w0, [x4, #0x1b]
                    CodeWord(0xf94013a5), // ldr x5, [x29, #0x20] (section content)
                    CodeWord(0xb801f085), // stur w5, [x4, #0x1f]
                    CodeWord(0xf85ff0a6), // ldur x6, [x5, #-0x1]
                    CodeWord(0xd34c7cc6), // ubfx x6, x6, #12, #20 (its class id)
                    CodeWord(0xf81c83a6), // stur x6, [x29, #-0x38]
                    CodeWord(0xf11c4cdf), // cmp x6, #0x713
                ),
            )
            val hook = dispatcher + 15 * 4

            // return null; the shared end of the function
            val returnNull = (hook..hook + 0x1000 step 4).firstOrNull {
                word(it) == 0xaa1603e0 && word(it + 4) == 0xaa1d03ef && word(it + 12) == 0xd65f03c0
            } ?: throw PatchException("Section widget factory: end not found")

            // The products section starts with: if (products == null) return const SizedBox.shrink();
            val loadEmptyBox = findCode(
                "empty products section",
                listOf(
                    CodeWord(0xf81e83a5), // stur x5, [x29, #-0x18]
                    CodeWord(0xf81e03a6), // stur x6, [x29, #-0x20]
                    CodeWord(0xf81d83a7), // stur x7, [x29, #-0x28]
                    CodeWord(0x6b16001f), // cmp w0, w22
                    CodeWord(0x540000a1), // b.ne +0x14
                    anyImmediate(0xf9400360), // ldr x0, [x27, #<offset>] (the box)
                    CodeWord(0xaa1d03ef), // mov x15, x29
                    CodeWord(0xa8c179fd), // ldp x29, x30, [x15], #0x10
                    CodeWord(0xd65f03c0), // ret
                ),
            ).let { word(it + 5 * 4) }

            val classIds = (hook until returnNull step 4).map(::word)
                .filter { it and 0xffc0001f == 0xf100001f } // cmp xN, #imm
                .map { (it shr 10 and 0xfff).toInt() }.filter { it > 1 }
            if (classIds != DISPATCHED_CLASS_IDS) throw PatchException("Section classes changed: $classIds")

            val slots = DISPATCHED_CLASS_IDS.size
            val original = SLOTS_START + slots * 2
            val hidden = original + 2

            filterOffset = reserveCode(hidden + 2)
            fun address(index: Int) = filterOffset + index * 4

            writeWord(address(0), 0x6b16007f) // cmp w3, w22 (null)
            writeWord(address(1), branchIfEqual(address(1), address(original)))
            repeat(slots) {
                val slot = SLOTS_START + it * 2
                writeWord(address(slot), FREE_SLOT)
                writeWord(address(slot + 1), branchIfEqual(address(slot + 1), address(hidden)))
            }
            writeWord(address(original), word(hook))
            writeWord(address(original + 1), branch(address(original + 1), hook + 4))
            writeWord(address(hidden), loadEmptyBox)
            writeWord(address(hidden + 1), branch(address(hidden + 1), returnNull + 4))

            writeWord(hook, branch(hook, filterOffset))
        }
    }
}

/** Hides [section] on the home screen. The patch has to depend on [homeSectionFilterPatch]. */
internal fun ResourcePatchContext.hideHomeSection(section: HomeSection) = editDartLibrary {
    section.classIds.forEach { classId ->
        val slot = DISPATCHED_CLASS_IDS.indices.map { filterOffset + (SLOTS_START + it * 2) * 4 }
            .first { word(it) == FREE_SLOT }
        writeWord(slot, 0xf10000dfL or (classId.toLong() shl 10)) // cmp x6, #classId
    }
}
