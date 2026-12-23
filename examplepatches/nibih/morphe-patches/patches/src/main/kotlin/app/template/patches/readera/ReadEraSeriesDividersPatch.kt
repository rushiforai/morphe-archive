package app.template.patches.readera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.READERA_COMPATIBILITY
import com.android.tools.smali.dexlib2.Opcode

private const val LIBRARY_ADAPTER = "Lja/o1;"
private const val RECYCLER_CLASS = "Landroidx/recyclerview/widget/RecyclerView;"
private const val SERIES_EXTENSION = "Lapp/template/extension/ReadEraSeriesDividers;"

private fun returnsOf(method: com.android.tools.smali.dexlib2.iface.Method): List<Int> {
    val instructions = method.implementation?.instructions ?: return emptyList()
    val returns = mutableListOf<Int>()
    var index = 0
    for (instruction in instructions) {
        if (instruction.opcode == Opcode.RETURN_VOID) returns.add(index)
        index++
    }
    return returns
}

@Suppress("unused")
val readEraLibrarySeriesDividersPatch = bytecodePatch(
    name = "Library series dividers",
    description = "Groups books by stored EPUB series metadata (calibre:series and EPUB3 belongs-to-collection), with a title-marker fallback, and draws a series header divider before each group.",
    default = true,
) {
    compatibleWith(READERA_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        var captureHooks = 0
        var groupHooks = 0
        var bindHooks = 0
        var drawHooks = 0

        classDefForEach { classDef ->
            when (classDef.type) {
                LIBRARY_ADAPTER -> {
                    val mutable = mutableClassDefByOrNull(classDef.type) ?: return@classDefForEach
                    for (method in mutable.methods) {
                        if (method.name == "S" &&
                            method.returnType.toString() == "V" &&
                            method.parameterTypes.map { it.toString() } ==
                            listOf("Ljava/util/List;", "Ljava/util/List;")
                        ) {
                            // Capture at entry, where p0 still has its declared type.
                            method.addInstruction(
                                0,
                                "invoke-static/range { p0 .. p0 }, $SERIES_EXTENSION->useAdapter(Ljava/lang/Object;)V",
                            )
                            captureHooks++
                            val returns = returnsOf(method)
                            for (returnIndex in returns.asReversed()) {
                                method.addInstruction(
                                    returnIndex,
                                    "invoke-static { }, $SERIES_EXTENSION->groupLibrary()V",
                                )
                            }
                            groupHooks += returns.size
                        }
                        if (method.name == "x" &&
                            method.returnType.toString() == "V" &&
                            method.parameterTypes.size == 2 &&
                            method.parameterTypes[1].toString() == "I"
                        ) {
                            // Entry injection: p1/p2 are still the holder and position.
                            method.addInstruction(
                                0,
                                "invoke-static/range { p1 .. p2 }, $SERIES_EXTENSION->bind(Ljava/lang/Object;I)V",
                            )
                            bindHooks++
                        }
                    }
                }

                RECYCLER_CLASS -> {
                    val mutable = mutableClassDefByOrNull(classDef.type) ?: return@classDefForEach
                    for (method in mutable.methods) {
                        if (method.name != "onDraw" ||
                            method.returnType.toString() != "V" ||
                            method.parameterTypes.map { it.toString() } !=
                            listOf("Landroid/graphics/Canvas;")
                        ) {
                            continue
                        }
                        method.addInstruction(
                            0,
                            "invoke-static/range { p0 .. p1 }, $SERIES_EXTENSION->draw(Landroidx/recyclerview/widget/RecyclerView;Landroid/graphics/Canvas;)V",
                        )
                        drawHooks++
                    }
                }
            }
        }

        println(
            "Library series dividers: capture=$captureHooks group=$groupHooks " +
                "bind=$bindHooks draw=$drawHooks"
        )
        if (captureHooks == 0 || groupHooks == 0 || bindHooks == 0 || drawHooks == 0) {
            println("Library series dividers: WARNING - a hook target was not found; dividers may not appear")
        }
    }
}
