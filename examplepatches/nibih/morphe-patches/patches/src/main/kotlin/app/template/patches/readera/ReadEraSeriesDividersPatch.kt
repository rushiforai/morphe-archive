package app.template.patches.readera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.READERA_COMPATIBILITY

private const val LIBRARY_RECYCLER = "Lorg/readera/library/RuriRecycler;"
private const val LIBRARY_ADAPTER = "Lja/o1;"
private const val SERIES_EXTENSION = "Lapp/template/extension/ReadEraSeriesDividers;"

private val LibraryAdapterSetDataFingerprint = Fingerprint(
    definingClass = LIBRARY_ADAPTER,
    name = "S",
    parameters = listOf("Ljava/util/List;", "Ljava/util/List;"),
    returnType = "V",
)

private val LibraryRecyclerSetAdapterFingerprint = Fingerprint(
    definingClass = LIBRARY_RECYCLER,
    name = "setAdapter",
    parameters = listOf("Landroidx/recyclerview/widget/RecyclerView\$h;"),
    returnType = "V",
)

@Suppress("unused")
val readEraLibrarySeriesDividersPatch = bytecodePatch(
    name = "Library series dividers",
    description = "Groups books by stored EPUB series metadata (calibre:series and EPUB3 belongs-to-collection), with a title-marker fallback, and draws a series header divider before each group.",
    default = false,
) {
    compatibleWith(READERA_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        LibraryAdapterSetDataFingerprint.methodOrNull?.addInstruction(
            0,
            "invoke-static { p1 }, $SERIES_EXTENSION->group(Ljava/util/List;)V",
        )
        val setAdapter = LibraryRecyclerSetAdapterFingerprint.methodOrNull ?: return@execute
        val returns = setAdapter.implementation?.instructions?.indices?.filter { idx ->
            setAdapter.implementation!!.instructions[idx].opcode.name == "RETURN_VOID"
        }.orEmpty()
        for (idx in returns.asReversed()) {
            setAdapter.addInstruction(
                idx,
                "invoke-static { p0 }, $SERIES_EXTENSION->attach(Landroidx/recyclerview/widget/RecyclerView;)V",
            )
        }
    }
}
