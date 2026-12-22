package com.nmnvan.patches.thescore.scorecast

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import app.morphe.patcher.patch.bytecodePatch
import com.nmnvan.patches.thescore.settings.settingsPatch
import com.nmnvan.patches.thescore.shared.Constants.COMPATIBILITY_THESCORE
import com.nmnvan.patches.thescore.shared.Constants.EXTENSION_PACKAGE
import com.nmnvan.patches.thescore.shared.filterReturnedObjects
import com.nmnvan.patches.thescore.shared.setExtensionIsPatchIncluded

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/patches/ScorecastPatch;"

/**
 * The Scorecast (matchup) page is built from per-sport strategy classes (MatchupPageStrategy.kt).
 * Each has getters returning the ordered list of block types (an enum); the page builder adds one
 * block per entry. Filtering those lists removes whole blocks.
 *
 * Since 26.17.0 R8 merges the strategies into a base class and a few subclasses and strips their
 * source file names, so they are found through the block enum instead: the enum is the one with
 * these constant names, and the strategies are the classes whose constructors read its values,
 * plus their subclasses.
 */
private val BLOCK_ENUM_CONSTANTS = listOf("BOXSCORE", "LIVE_ODDS", "GAME_NEWS", "THE_SCORE_CAST")

private fun ClassDef.isBlockEnum() =
    superclass == "Ljava/lang/Enum;" &&
        methods.any { method ->
            method.name == "<clinit>" && method.implementation?.instructions?.let { instructions ->
                val strings = instructions.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }.toSet()
                BLOCK_ENUM_CONSTANTS.all { it in strings }
            } == true
        }

private fun ClassDef.readsEnumInConstructor(enumType: String) = methods.any { method ->
    (method.name == "<init>" || method.name == "<clinit>") &&
        method.implementation?.instructions?.any { instruction ->
            instruction.opcode == Opcode.SGET_OBJECT &&
                ((instruction as ReferenceInstruction).reference as FieldReference).definingClass == enumType
        } == true
}

@Suppress("unused")
val hideScorecastBlocksPatch = bytecodePatch(
    name = "Hide Scorecast blocks",
    description = "Adds options in Morphe Settings to hide blocks on a game's Scorecast tab, such as Game News and Odds.",
    default = true
) {
    compatibleWith(COMPATIBILITY_THESCORE)

    dependsOn(settingsPatch)

    execute {
        setExtensionIsPatchIncluded(EXTENSION_CLASS)

        val blockEnums = buildList { classDefForEach { if (it.isBlockEnum()) add(it.type) } }
        val blockEnum = blockEnums.singleOrNull()
            ?: throw PatchException("Expected one Scorecast block enum, found ${blockEnums.size}")

        val strategyTypes = mutableSetOf<String>()
        classDefForEach { if (it.type != blockEnum && it.readsEnumInConstructor(blockEnum)) strategyTypes.add(it.type) }
        // Add subclasses at any depth.
        var added: Boolean
        do {
            added = false
            classDefForEach { if (it.superclass in strategyTypes && strategyTypes.add(it.type)) added = true }
        } while (added)
        val strategyClasses = strategyTypes.map { classDefBy(it) }

        var hooked = 0
        strategyClasses.forEach { classDef ->
            val getters = classDef.methods.filter { method ->
                method.returnType == "Ljava/util/List;" &&
                    method.parameterTypes.isEmpty() &&
                    method.implementation != null
            }
            if (getters.isEmpty()) return@forEach

            mutableClassDefBy(classDef).methods
                .filter { mutable -> getters.any { it.name == mutable.name && it.parameterTypes.isEmpty() } }
                .forEach { getter ->
                    getter.filterReturnedObjects(
                        "$EXTENSION_CLASS->filterBlocks(Ljava/util/List;)Ljava/util/List;"
                    )
                    hooked++
                }
        }

        if (hooked == 0) throw PatchException("No Scorecast strategy getters found")
    }
}
