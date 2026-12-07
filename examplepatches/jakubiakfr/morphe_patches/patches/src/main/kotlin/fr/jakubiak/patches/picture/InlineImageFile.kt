package fr.jakubiak.patches.picture

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val SCENE_VIEW_LIBRARY = "lib/arm64-v8a/libxofm-libs-sceneview.so"

private fun instructions(words: String) = words.trim().split(Regex("\\s+")).map { it.toLong(16).toInt() }

/** Start of `SceneController::insertImageAsSceneItem(QImage const&)`, up to its first call. */
private val INSERT_INLINE = instructions(
    """
    d103c3ff a90a7bfd f9005bf9 a90c5ff8 a90d57f6 a90e4ff4 910283fd
    d53bd058 aa0003f5 aa0103e0 f9401708 aa0103f3 f81f83a8
    """,
)

/**
 * In `SceneController::insertImageFileAsSceneItem`, the first instructions run once the file was
 * read, which queue a free floating image:
 * `ldr x1,[x19,#16]; cbz x1,+36; ldr w8,[x1,#4]; ldr x9,[x19,#24]; mov w0,#1; cmp w8,#0;
 * stp x1,x9,[sp]; csel x20,xzr,x9,eq`
 */
private val INSERT_FLOATING = instructions(
    "f9400a61 b4000121 b9400428 f9400e69 52800020 7100011f a90027e1 9a8903f4",
)

/** Distance from [INSERT_FLOATING] to the end of the function, where the image and reader are freed. */
private const val CLEANUP = 0xc686c - 0xc66f0

private const val SUB_X0_IMAGE = 0xd10243a0.toInt() // sub x0, x29, #0x90 (first cleanup step)
private const val MOV_X0_X19 = 0xaa1303e0.toInt() // mov x0, x19 (the controller)
private const val SUB_X1_IMAGE = 0xd10243a1.toInt() // sub x1, x29, #0x90 (the image that was read)

private fun branch(opcode: Long, from: Int, to: Int) = (opcode or (((to - from) shr 2).toLong() and 0x3ffffff)).toInt()

private fun ByteBuffer.find(pattern: List<Int>): Int {
    val matches = (0..capacity() - pattern.size * 4 step 4).filter { offset ->
        pattern.indices.all { getInt(offset + it * 4) == pattern[it] }
    }
    return matches.singleOrNull()
        ?: throw PatchException("Unexpected number of matches in $SCENE_VIEW_LIBRARY: ${matches.size}")
}

/**
 * Makes inserting an image file put the picture into the text at the cursor, like a pasted image,
 * instead of floating it over the page where the phone UI cannot move it. QML cannot call the
 * inline insert itself with an image that has the size of the file: a grabbed item is multiplied
 * by the pixel density of the screen.
 */
val inlineImageFilePatch = patch {
    execute {
        val file = resourceFile(SCENE_VIEW_LIBRARY)
        val bytes = file.readBytes()
        val library = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val inline = library.find(INSERT_INLINE)
        val site = library.find(INSERT_FLOATING)

        if (library.getInt(site + CLEANUP) != SUB_X0_IMAGE) {
            throw PatchException("Unexpected cleanup code in $SCENE_VIEW_LIBRARY")
        }

        // mov x0, x19; sub x1, x29, #0x90; bl insertImageAsSceneItem; b <cleanup>
        listOf(
            MOV_X0_X19,
            SUB_X1_IMAGE,
            branch(0x94000000, site + 8, inline),
            branch(0x14000000, site + 12, site + CLEANUP),
        ).forEachIndexed { index, word -> library.putInt(site + index * 4, word) }
        file.writeBytes(bytes)
    }
}
