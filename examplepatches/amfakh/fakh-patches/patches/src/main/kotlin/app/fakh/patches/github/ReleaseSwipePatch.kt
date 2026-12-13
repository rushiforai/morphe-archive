/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.RELEASE_SWIPE
import app.fakh.patches.shared.register
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val SWIPE = "Lapp/fakh/extension/github/ReleaseSwipe;"

private const val RELEASE_FRAGMENT = "Lcom/github/android/releases/ReleaseFragment;"

private const val RELEASES_FRAGMENT = "Lcom/github/android/releases/ReleasesFragment;"

private const val RELEASE_ROUTE = "Lcom/github/android/releases/navigation/ReleaseRoute;"

private const val STRING = "Ljava/lang/String;"

private const val OBJECT = "Ljava/lang/Object;"

private val Method.smali get() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/** Adds a public method of [registers] registers, parameters included, whose body is [smali]. */
private fun MutableClass.addMethod(
    name: String,
    parameters: List<String>,
    returnType: String,
    registers: Int,
    smali: String,
) {
    methods.add(
        ImmutableMethod(
            type,
            name,
            parameters.map { ImmutableMethodParameter(it, null, null) },
            returnType,
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(registers),
        ).toMutable().apply { addInstructions(0, smali) },
    )
}

@Suppress("unused")
val releaseSwipePatch = patch(
    name = "Swipe between releases",
    description = "Lets a swipe on a release open the next or previous release of the list it was opened from.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Feature")
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(RELEASE_SWIPE)

        val release = mutableClassDefBy(RELEASE_FRAGMENT)
        val releases = mutableClassDefBy(RELEASES_FRAGMENT)
        val swipe = mutableClassDefBy(SWIPE)

        // The release screen's linked-discussion handler calls the helper that finds the navigator, reads the owner and
        // the repository from the screen's view model, and passes them on, so it names all of them.
        val discussion = release.methods.singleOrNull { method ->
            method.implementation?.instructions?.any { it.field?.name == "RELEASE_LINKED_DISCUSSION" } == true
        } ?: throw PatchException("GitHub: the linked discussion handler of the release screen not found")
        val discussionCode = discussion.instructions.toList()
        val navigator = discussionCode.firstNotNullOfOrNull {
            it.method?.takeIf { ref -> ref.parameterTypes.size == 1 && ref.returnType != "V" }
        } ?: throw PatchException("GitHub: the navigator lookup not found")
        val releaseModel = discussionCode.firstNotNullOfOrNull {
            it.method?.takeIf { ref ->
                ref.definingClass == RELEASE_FRAGMENT && ref.parameterTypes.isEmpty() && ref.returnType.startsWith("L")
            }
        } ?: throw PatchException("GitHub: the view model of the release screen not found")
        val modelFields = discussionCode.mapNotNull { it.field }
            .filter { it.definingClass == releaseModel.returnType && it.type == STRING }
        if (modelFields.size < 2) throw PatchException("GitHub: the owner and repository of the release screen not found")
        val (ownerField, repositoryField) = modelFields

        // The tag is the field the view model fills from the third value of the release route.
        val routeFields = classDefByOrNull(RELEASE_ROUTE)?.methods?.singleOrNull { it.name == "toString" }
            ?.implementation?.instructions?.mapNotNull { it.field }
            ?.filter { it.definingClass == RELEASE_ROUTE }?.distinctBy { it.name }
            ?: throw PatchException("GitHub: the release route not found")
        val modelCode = classDefByOrNull(releaseModel.returnType)?.methods?.single { it.name == "<init>" }
            ?.implementation?.instructions?.toList()
            ?: throw PatchException("GitHub: the release view model not found")
        val tagField = modelCode.withIndex().firstNotNullOfOrNull { (at, instruction) ->
            if (instruction.opcode != Opcode.IGET_OBJECT || instruction.field?.name != routeFields.getOrNull(2)?.name) {
                return@firstNotNullOfOrNull null
            }
            modelCode.drop(at + 1).firstOrNull {
                it.opcode == Opcode.IPUT_OBJECT && it.field?.definingClass == releaseModel.returnType
            }?.field
        } ?: throw PatchException("GitHub: the tag of the release screen not found")

        // The helper that opens a release from its owner, repository and tag.
        var opener: Method? = null
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (opener == null && method.returnType == "V" && method.parameterTypes.size == 4 &&
                    method.parameterTypes.drop(1).all { it == STRING } &&
                    AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.implementation?.instructions?.any {
                        it.opcode == Opcode.NEW_INSTANCE && ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == RELEASE_ROUTE
                    } == true
                ) opener = method
            }
        }
        val open = opener ?: throw PatchException("GitHub: the helper that opens a release not found")

        // The helper opens the route with the app's default options, which slide the new screen in from the right
        // whichever way the swipe went. The same call is made here with options that carry no animation.
        val navigate = open.implementation?.instructions?.firstNotNullOfOrNull {
            it.method?.takeIf { ref ->
                ref.parameterTypes.size == 4 && ref.parameterTypes[1] == OBJECT && ref.parameterTypes[3] == "I" &&
                    ref.returnType == "V"
            }
        } ?: throw PatchException("GitHub: the navigate call of the release helper not found")
        val options = navigate.parameterTypes[2].toString()
        val optionsInit = classDefByOrNull(options)?.methods?.singleOrNull {
            it.name == "<init>" && it.parameterTypes.joinToString("") == "ZZIZZIIII"
        } ?: throw PatchException("GitHub: the navigation options not found")
        release.addMethod(
            "fakhOpen", listOf(STRING), "V", 17,
            """
                move-object/from16 v4, p1
                move-object/from16 v0, p0
                invoke-static { v0 }, ${navigator.smali}
                move-result-object v0
                move-object/from16 v1, p0
                invoke-virtual { v1 }, ${releaseModel.smali}
                move-result-object v1
                iget-object v2, v1, ${ownerField.smali}
                iget-object v1, v1, ${repositoryField.smali}
                new-instance v3, $RELEASE_ROUTE
                invoke-direct { v3, v2, v1, v4 }, $RELEASE_ROUTE-><init>($STRING$STRING$STRING)V
                new-instance v5, $options
                const/4 v6, 0x0
                const/4 v7, 0x0
                const/4 v8, -0x1
                const/4 v9, 0x0
                const/4 v10, 0x0
                const/4 v11, 0x0
                const/4 v12, 0x0
                const/4 v13, 0x0
                const/4 v14, 0x0
                invoke-direct/range { v5 .. v14 }, ${optionsInit.smali}
                invoke-static { v0, v3, v5, v6 }, ${navigate.smali}
                return-void
            """,
        )
        release.addMethod(
            "fakhInfo", emptyList(), "[$STRING", 6,
            """
                invoke-virtual { p0 }, ${releaseModel.smali}
                move-result-object v0
                const/4 v1, 0x3
                new-array v1, v1, [$STRING
                const/4 v2, 0x0
                iget-object v3, v0, ${ownerField.smali}
                aput-object v3, v1, v2
                const/4 v2, 0x1
                iget-object v3, v0, ${repositoryField.smali}
                aput-object v3, v1, v2
                const/4 v2, 0x2
                iget-object v3, v0, ${tagField.smali}
                aput-object v3, v1, v2
                return-object v1
            """,
        )
        swipe.methods.single { it.name == "info" }.addInstructions(
            0,
            """
                check-cast p0, $RELEASE_FRAGMENT
                invoke-virtual { p0 }, $RELEASE_FRAGMENT->fakhInfo()[$STRING
                move-result-object p0
                return-object p0
            """,
        )
        swipe.methods.single { it.name == "open" }.addInstructions(
            0,
            """
                check-cast p0, $RELEASE_FRAGMENT
                invoke-virtual { p0, p1 }, $RELEASE_FRAGMENT->fakhOpen($STRING)V
            """,
        )

        // onViewCreated(View, Bundle) of the release screen.
        release.methods.singleOrNull {
            it.returnType == "V" && it.parameterTypes.map { type -> type.toString() } ==
                listOf("Landroid/view/View;", "Landroid/os/Bundle;")
        }?.addInstructions(
            0,
            "invoke-static { p0, p1 }, $SWIPE->attach(Ljava/lang/Object;Landroid/view/View;)V",
        ) ?: throw PatchException("GitHub: ReleaseFragment.onViewCreated not found")

        // The list screen opens a release from a method that takes its tag and calls the helper above, and its view
        // model holds the releases it shows.
        val listOpen = releases.methods.singleOrNull { method ->
            method.parameterTypes.map { it.toString() } == listOf(STRING) && method.returnType == "V" &&
                method.implementation?.instructions?.any { it.method?.let { ref -> ref.name == open.name && ref.definingClass == open.definingClass } == true } == true
        } ?: throw PatchException("GitHub: the release list's open method not found")
        val listCode = listOpen.instructions.toList()
        val listModel = listCode.firstNotNullOfOrNull {
            it.method?.takeIf { ref ->
                ref.definingClass == RELEASES_FRAGMENT && ref.parameterTypes.isEmpty() && ref.returnType.startsWith("L")
            }
        } ?: throw PatchException("GitHub: the view model of the release list not found")
        val listFields = listCode.mapNotNull { it.field }
            .filter { it.definingClass == listModel.returnType && it.type == STRING }
        if (listFields.size < 2) throw PatchException("GitHub: the owner and repository of the release list not found")
        val stateField = classDefByOrNull(listModel.returnType)?.fields?.singleOrNull { field ->
            !AccessFlags.STATIC.isSet(field.accessFlags) && classDefByOrNull(field.type)?.methods?.any {
                it.name == "getValue" && it.parameterTypes.isEmpty() && it.returnType == OBJECT
            } == true
        } ?: throw PatchException("GitHub: the state of the release list not found")
        val stateGetter = "${stateField.type}->getValue()$OBJECT"

        // The tag of a release is the field its toString prints after "tagName=", in the class that prints the id, the
        // name and then the tag.
        var releaseTag: String? = null
        classDefForEach { classDef ->
            classDef.methods.firstOrNull { it.name == "toString" }?.implementation?.instructions?.toList()?.let { code ->
                fun has(text: String) = code.any { (((it as? ReferenceInstruction)?.reference as? StringReference)?.string) == text }
                if (!has("Release(id=") || !has(", name=")) return@let
                val at = code.indexOfFirst { (((it as? ReferenceInstruction)?.reference as? StringReference)?.string) == ", tagName=" }
                if (at < 0) return@let
                // The tag is read right after the call that starts the text with the id, the name and the label.
                val call = code.withIndex().indexOfFirst { (index, instruction) ->
                    index > at && (instruction.opcode == Opcode.INVOKE_STATIC || instruction.opcode == Opcode.INVOKE_STATIC_RANGE)
                }
                if (call < 0) return@let
                releaseTag = code.drop(call).firstOrNull {
                    it.opcode == Opcode.IGET_OBJECT && it.field?.type == STRING
                }?.field?.name
            }
        }
        val tagName = releaseTag ?: throw PatchException("GitHub: the tag of a release not found")

        releases.addMethod(
            "fakhRemember", emptyList(), "V", 5,
            """
                invoke-virtual { p0 }, ${listModel.smali}
                move-result-object v0
                iget-object v1, v0, ${listFields[0].smali}
                iget-object v2, v0, ${listFields[1].smali}
                iget-object v0, v0, ${stateField.definingClass}->${stateField.name}:${stateField.type}
                invoke-virtual { v0 }, $stateGetter
                move-result-object v0
                const-string v3, "$tagName"
                invoke-static { v1, v2, v0, v3 }, $SWIPE->remember($STRING$STRING$OBJECT$STRING)V
                return-void
            """,
        )
        listOpen.addInstructions(0, "invoke-virtual { p0 }, $RELEASES_FRAGMENT->fakhRemember()V")
    }
}
