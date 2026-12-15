/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic.misc.fcensor

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.nyandex.patches.yandexmusic.shared.STRING
import app.nyandex.patches.yandexmusic.util.fieldReference
import app.nyandex.patches.yandexmusic.util.hasSameSignature
import app.nyandex.patches.yandexmusic.util.instructionsList
import app.nyandex.patches.yandexmusic.util.methodReference
import app.nyandex.patches.yandexmusic.util.typeReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexMusicFcensorTabSearch")

internal const val TAB_FOUND = "found"
internal const val TAB_QUERY = "query"

private const val ITERABLE = "Ljava/lang/Iterable;"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val CONCURRENT_MAP = "Ljava/util/concurrent/ConcurrentHashMap;"

/**
 * Let the app's search inside an album find the tab's tracks by every word of the query, in the
 * title, the artists or the album title. The app itself looks for the whole query in the title or
 * in one artist's name, which still works, so a build without this place only loses the addition.
 */
internal fun hookTabSearch(trackType: String) {
    try {
        val places = findAlbumSearch(trackType)
        val (owner, method) = places.first
        val mutable = mutableClassDefBy(owner.type).methods.single { it.hasSameSignature(method) }
        places.second.sortedByDescending { it.index }.forEach { place ->
            mutable.addInstructions(
                place.index,
                """
                    iget-object v${place.free}, v${place.lambda}, ${place.albumId.definingClass}->${place.albumId.name}:$STRING
                    invoke-static {v${place.free}, v${place.query}, v${place.tracks}}, $FCENSOR_TAB->$TAB_FOUND($STRING$STRING$ITERABLE)$ITERABLE
                    move-result-object v${place.tracks}
                    invoke-static {v${place.tracks}, v${place.query}}, $FCENSOR_TAB->$TAB_QUERY($ITERABLE$STRING)$STRING
                    move-result-object v${place.query}
                """,
            )
        }
        logger.info("Hooked the album search in ${owner.type} (${places.second.size} place(s))")
    } catch (e: PatchException) {
        logger.warning("The search in the F_ckCensor tab was left out: ${e.message}. The rest of the patch is applied.")
    }
}

/** Where to insert, right after the query is read: the registers at that point. */
private class SearchPlace(
    val index: Int,
    val lambda: Int,
    val tracks: Int,
    val query: Int,
    /** Holds nothing yet: the next instruction writes the result list into it. */
    val free: Int,
    val albumId: FieldReference,
)

/**
 * The coroutine that searches an open album or playlist: it takes the tracks by id from a map the
 * album screen fills, and compares each track's title with the query.
 */
private fun findAlbumSearch(trackType: String): Pair<Pair<ClassDef, Method>, List<SearchPlace>> {
    val found = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.name != "invokeSuspend" || method.implementation == null) return@forEach
            val instructions = method.instructionsList()
            if (instructions.any { it.isMapGet() } && instructions.any { it.isContains() } &&
                instructions.any { it.isTrackTitle(trackType) }
            ) {
                found += classDef to method
            }
        }
    }
    val (owner, method) = found.singleOrNull()
        ?: throw PatchException("expected one album search, found ${found.map { it.first.type }}")
    val instructions = method.instructionsList()
    val places = instructions.indices.filter { instructions[it].isMapGet() }.map { searchPlace(owner, instructions, it) }
    return (owner to method) to places
}

private fun searchPlace(owner: ClassDef, instructions: List<Instruction>, get: Int): SearchPlace {
    fun fail(what: String): Nothing = throw PatchException("${owner.type} $what")
    fun ownString(index: Int) = instructions[index].fieldReference()
        ?.takeIf { instructions[index].opcode == Opcode.IGET_OBJECT && it.definingClass == owner.type && it.type == STRING }

    val idRegister = (instructions[get] as? FiveRegisterInstruction)?.registerD ?: fail("reads its map differently")
    val idRead = (get - 1 downTo maxOf(0, get - 4)).firstOrNull { ownString(it) != null } ?: fail("does not read an album id")
    if ((instructions[idRead] as TwoRegisterInstruction).registerA != idRegister) fail("gets its tracks by another value")
    val result = instructions.getOrNull(get + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } ?: fail("drops its tracks")
    val tracks = (result as OneRegisterInstruction).registerA

    val queryRead = (get + 2..minOf(get + 10, instructions.size - 2)).firstOrNull { ownString(it) != null }
        ?: fail("does not read a query")
    val read = instructions[queryRead] as TwoRegisterInstruction
    val next = instructions[queryRead + 1]
    if (next.opcode != Opcode.NEW_INSTANCE || next.typeReference() != ARRAY_LIST) fail("does not start a result list")
    val free = (next as OneRegisterInstruction).registerA
    val iterator = instructions.drop(queryRead + 2).firstOrNull {
        it.methodReference()?.let { call -> call.definingClass == ITERABLE && call.name == "iterator" } == true
    } as? FiveRegisterInstruction ?: fail("does not go through its tracks")
    if (iterator.registerC != tracks) fail("goes through another list")
    val registers = listOf(read.registerA, read.registerB, tracks, free)
    if (registers.distinct().size != registers.size || registers.any { it > 15 }) fail("uses registers $registers")
    return SearchPlace(queryRead + 1, read.registerB, tracks, read.registerA, free, ownString(idRead)!!)
}

private fun Instruction.isMapGet() =
    methodReference()?.let { it.definingClass == CONCURRENT_MAP && it.name == "get" } == true

/** Kotlin's `contains(text, other, ignoreCase)`; its name differs between builds. */
private fun Instruction.isContains() = methodReference()?.let {
    it.definingClass == "Lkotlin/text/StringsKt;" && it.returnType == "Z" &&
        it.parameterTypes.map(Any::toString) == listOf(CHAR_SEQUENCE, CHAR_SEQUENCE, "Z")
} == true

private fun Instruction.isTrackTitle(trackType: String) =
    fieldReference()?.let { it.definingClass == trackType && it.name == "c" && it.type == STRING } == true
