package app.arham.patches.twoplayer

import java.io.File

fun main(args: Array<String>) {
    val metadata = File(args[0])
    val original = File(args[1])
    val modes = if (args.size > 2) args.drop(2).map { NativeHouseAdPatcher.Mode.valueOf(it) }
        else NativeHouseAdPatcher.Mode.entries.toList()
    val source = original.readBytes()
    val metadataBytes = metadata.readBytes()
    val temp = File.createTempFile("two-player-patches-", ".so")
    try {
        original.copyTo(temp, overwrite = true)
        val expectedWords = LinkedHashMap<Int, Int>()
        for (mode in modes) {
            val expected = NativeHouseAdPatcher.plan(metadataBytes, source, mode)
            println("PASS $mode: metadata v${expected.metadataVersion}; ${expected.edits.size} validated instructions")
            for (edit in expected.edits) {
                println("%s: 0x%08x %08x -> %08x".format(edit.label, edit.offset, edit.before, edit.after))
                check(expectedWords.put(edit.offset, edit.after) == null) { "Overlapping patches" }
            }
            check(NativeHouseAdPatcher.apply(metadata, temp, mode) == expected)
        }
        val expected = source.copyOf()
        val words = java.nio.ByteBuffer.wrap(expected).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        for ((offset, value) in expectedWords) words.putInt(offset, value)
        check(temp.readBytes().contentEquals(expected))
        println("PASS combined native output exactly matches the ${expectedWords.size} intended instruction edits")
    } finally { temp.delete() }
}
