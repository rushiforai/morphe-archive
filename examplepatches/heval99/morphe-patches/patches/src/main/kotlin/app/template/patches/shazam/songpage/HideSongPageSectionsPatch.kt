package app.template.patches.shazam.songpage

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SHAZAM
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val HIDE_SONG_PAGE_SECTIONS = "Hide song page sections"

/** A song page section the patch can hide: its option and its model. The song itself and its information always stay. */
private class Section(val model: Fingerprint, key: String, val title: String, default: Boolean = false) {
    val option = booleanOption(
        key = key,
        default = default,
        title = "Hide ${title.lowercase()}",
        description = "Removes the ${title.lowercase()} section from the song page.",
        required = true,
    )
}

private val SECTIONS = listOf(
    Section(ConcertsSectionFingerprint, "hideConcerts", "Concerts"),
    Section(TopSongsSectionFingerprint, "hideTopSongs", "Top songs"),
    Section(VideoSectionFingerprint, "hideVideo", "Video"),
    Section(RelatedSongsSectionFingerprint, "hideRelatedSongs", "Related songs"),
    Section(AnnouncementSectionFingerprint, "hideAnnouncement", "Announcement", default = true),
)

private class Site(val classDef: ClassDef, val method: Method, val index: Int)

private fun Instruction.isConstructorOf(type: String) = opcode.let { it == Opcode.INVOKE_DIRECT || it == Opcode.INVOKE_DIRECT_RANGE } &&
    ((this as ReferenceInstruction).reference as MethodReference).let { it.definingClass == type && it.name == "<init>" }

/** Every constructor call of each of [types], outside the class itself. */
private fun BytecodePatchContext.constructorCalls(types: Set<String>): Map<String, List<Site>> {
    val sites = types.associateWith { mutableListOf<Site>() }
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            method.implementation?.instructions?.forEachIndexed { index, instruction ->
                val type = types.firstOrNull { instruction.isConstructorOf(it) }
                if (type != null && type != classDef.type) sites.getValue(type) += Site(classDef, method, index)
            }
        }
    }
    return sites
}

// 2026-12-24, 17.3.0: one method builds the page state. It fills an array with one model per section, null where the song
// has none, and keeps the entries that are not null. A hidden section's model turns null right after it is made,
// so the page looks like that of a song without it.
@Suppress("unused")
val hideSongPageSectionsPatch = bytecodePatch(
    name = HIDE_SONG_PAGE_SECTIONS,
    description = "Hides the sections you choose from the song page.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SHAZAM)
    SECTIONS.forEach { it.option() }

    execute {
        val hidden = SECTIONS.filter { it.option.value == true }
        if (hidden.isEmpty()) {
            throw PatchException("$HIDE_SONG_PAGE_SECTIONS: no section is chosen; turn on at least one option or leave the patch off")
        }

        val types = hidden.associateWith { it.model.classDef.type }
        val calls = constructorCalls(types.values.toSet())
        val sites = hidden.map { section ->
            calls.getValue(types.getValue(section)).let {
                it.singleOrNull() ?: throw PatchException("$HIDE_SONG_PAGE_SECTIONS: ${section.title} is made in ${it.size} places, expected one")
            }
        }
        val builder = sites.first()
        if (sites.any { it.classDef.type != builder.classDef.type || it.method != builder.method }) {
            throw PatchException("$HIDE_SONG_PAGE_SECTIONS: the sections are not made by one method: ${sites.map { it.classDef.type }}")
        }

        mutableClassDefBy(builder.classDef).methods.single {
            it.name == builder.method.name && it.parameterTypes == builder.method.parameterTypes && it.returnType == builder.method.returnType
        }.apply {
            // From the last one up, so an insert never moves a site that is still to come.
            sites.map { it.index }.sortedDescending().forEach { index ->
                val code = implementation!!.instructions
                val model = when (val call = code[index]) {
                    is RegisterRangeInstruction -> call.startRegister
                    else -> (call as FiveRegisterInstruction).registerC
                }
                // The next array write must be the one that takes this model.
                val store = (index + 1 until code.size).firstOrNull { code[it].opcode == Opcode.APUT_OBJECT }
                if (store == null || (code[store] as OneRegisterInstruction).registerA != model) {
                    throw PatchException("$HIDE_SONG_PAGE_SECTIONS: the model made at $index is not put into the list of sections")
                }
                requireNoBranchTargetAt(index + 1, HIDE_SONG_PAGE_SECTIONS)
                addInstructionsChecked(index + 1, "const/16 v$model, 0x0")
            }
        }
    }
}
