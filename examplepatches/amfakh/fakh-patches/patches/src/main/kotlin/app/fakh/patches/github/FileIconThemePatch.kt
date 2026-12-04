/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.FILE_ICON_THEME as FILE_ICON_THEME_SWITCH
import app.fakh.patches.shared.register
import app.fakh.patches.shared.methodsWith
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val FILE_ICONS = "Lapp/fakh/extension/github/FileIcons;"

private const val BITMAP = "Landroid/graphics/Bitmap;"

private const val CONTEXT = "Landroid/content/Context;"

private const val STRING = "Ljava/lang/String;"

/** The app's `painterResource`: it turns a drawable resource id into a painter, a bitmap one for PNG and WebP files. */
private object PainterResourceFingerprint : Fingerprint(
    filters = listOf(string("Only VectorDrawables and rasterized asset types are supported ex. PNG, JPG, WEBP")),
)

/**
 * Gives the files and folders of the app the icons of a VS Code icon theme.
 *
 * The app picks an icon in one place, which returns a drawable resource id and a color, and turns every such id into
 * a painter in another. The first hands out an id of the extension's own for a name the theme has an icon for, and the
 * second paints that id from the theme's bitmap. The icon composable would tint the bitmap with the color, so it is
 * told not to tint the painters made here.
 */
@Suppress("unused")
val fileIconThemePatch = patch(
    name = "File icon theme",
    description = "Shows the file and folder icons of a VS Code icon theme from Open VSX in place of the app's own.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Files and downloads")
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(FILE_ICON_THEME_SWITCH)

        val painterResource = PainterResourceFingerprint.matchAll().singleOrNull()?.method
            ?: throw PatchException("The app's painterResource not found")
        val painterBase = painterResource.returnType

        // The table of file names to Seti icons is filled in by a class that writes ".bsl", the first extension it knows.
        val table = methodsWith(string(".bsl")) { method, _ -> method.name == "<clinit>" }.singleOrNull()?.first
            ?: throw PatchException("The app's file icon table not found")
        val list = table.staticFields.singleOrNull { it.type == "Ljava/util/List;" }
            ?: throw PatchException("The app's file icon list not found")
        val found = methodsWith(fieldAccess(definingClass = table.type, name = list.name)) { method, _ ->
            val types = method.parameterTypes.map { it.toString() }
            val isStatic = (method.accessFlags and 0x8) != 0
            isStatic && types == listOf(STRING, "Z") && method.returnType != "V"
        }.singleOrNull() ?: throw PatchException("The app's file icon lookup not found")
        val resolver = found.second
        val lookup = mutableMethod(found.first.type, resolver)

        // The icon of a name is a pair of a drawable resource id and a color from an enum.
        val iconType = resolver.returnType
        val color = classDefBy(iconType).methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.size == 2 && it.parameterTypes[0].toString() == "I"
        }?.parameterTypes?.get(1)?.toString() ?: throw PatchException("The app's file icon pair not found")

        // 1. The lookup answers with an id of ours when the theme has an icon, folders included.
        lookup.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                move/from16 v1, p1
                invoke-static { v0, v1 }, $FILE_ICONS->iconId(${STRING}Z)I
                move-result v0
                if-eqz v0, :keep
                const-class v1, $color
                const-string v2, "Ignore"
                invoke-static { v1, v2 }, Ljava/lang/Enum;->valueOf(Ljava/lang/Class;${STRING})Ljava/lang/Enum;
                move-result-object v1
                check-cast v1, $color
                new-instance v2, $iconType
                invoke-direct { v2, v0, v1 }, $iconType-><init>(I$color)V
                return-object v2
            """,
            ExternalLabel("keep", lookup.getInstruction(0)),
        )

        // 2. painterResource paints those ids from the theme's bitmap, as it does a PNG file.
        val instructions = painterResource.implementation!!.instructions.toList()
        val contextAt = instructions.indexOfFirst {
            it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type == CONTEXT
        }
        if (contextAt < 0 || contextAt > 12) throw PatchException("The context of painterResource not found")
        fun constructorOf(vararg parameters: String) = instructions.firstNotNullOfOrNull {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.takeIf {
                it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == parameters.toList()
            }?.definingClass
        }
        val image = constructorOf(BITMAP) ?: throw PatchException("The app's bitmap wrapper not found")
        val painter = constructorOf(image) ?: throw PatchException("The app's bitmap painter not found")
        val context = (instructions[contextAt] as OneRegisterInstruction).registerA
        val locals = painterResource.implementation!!.registerCount - painterResource.parameterTypes.size
        if (context >= locals) throw PatchException("The context of painterResource is a parameter")
        val (a, b) = (0 until minOf(16, locals)).filter { it != context }.take(2).also {
            if (it.size < 2) throw PatchException("No free registers in painterResource")
        }
        painterResource.addInstructionsWithLabels(
            contextAt + 1,
            """
                move/from16 v$a, p0
                invoke-static { v$a, v$context }, $FILE_ICONS->bitmap(I$CONTEXT)$BITMAP
                move-result-object v$a
                if-eqz v$a, :keep
                new-instance v$b, $image
                invoke-direct { v$b, v$a }, $image-><init>($BITMAP)V
                new-instance v$a, $painter
                invoke-direct { v$a, v$b }, $painter-><init>($image)V
                invoke-static { v$a }, $FILE_ICONS->mark(Ljava/lang/Object;)V
                return-object v$a
            """,
            ExternalLabel("keep", painterResource.getInstruction(contextAt + 1)),
        )

        // 3. The rows of the repository's file list: (id, name, icon, color, type, link), one model for the three kinds.
        val entry = methodsWith(string("ITEM_TYPE_FILE_OR_DIRECTORY_TREE:", StringComparisonType.STARTS_WITH)).singleOrNull()
            ?: throw PatchException("The app's file list builder not found")
        val entryConstructor = entry.second.implementation!!.instructions.firstNotNullOfOrNull {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.takeIf { r ->
                val types = r.parameterTypes.map(CharSequence::toString)
                r.name == "<init>" && types.size == 6 && types[0] == STRING && types[1] == STRING &&
                        types[2] == "I" && types[3] == "I" && types[5] == STRING
            }
        } ?: throw PatchException("The app's file list row not found")
        mutableClassDefBy(entryConstructor.definingClass).methods.single {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) ==
                    entryConstructor.parameterTypes.map(CharSequence::toString)
        }.addInstructions(
            0,
            """
                invoke-static { p2, p5, p3 }, $FILE_ICONS->entryIcon(${STRING}Ljava/lang/Enum;I)I
                move-result p3
            """,
        )

        // 4. The icon composable, which takes a painter and a tint: (painter, description, modifier, tint, composer, ...).
        // Only its signature tells it apart, so this one search reads the signatures of every method.
        val icon = Fingerprint(
            returnType = "V",
            custom = { method, _ ->
                val types = method.parameterTypes.map(CharSequence::toString)
                (method.accessFlags and 0x8) != 0 && types.size == 7 && types[0] == painterBase &&
                        types[1] == STRING && types[3] == "J" && types[5] == "I" && types[6] == "I"
            },
        ).matchAll().singleOrNull()?.method ?: throw PatchException("The app's icon composable not found")
        // No tint at all is the packed color Unspecified, 0x10.
        icon.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $FILE_ICONS->owns(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :keep
                const-wide/16 v0, 0x10
                move-wide/from16 p3, v0
            """,
            ExternalLabel("keep", icon.getInstruction(0)),
        )
    }
}

/** The editable copy of a method found through the read-only classes. */
private fun mutableMethod(classType: String, method: Method): MutableMethod =
    mutableClassDefBy(classType).methods.single {
        it.name == method.name && it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
    }
