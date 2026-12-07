package app.zaxor.patches.maps.extras

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import app.zaxor.patches.maps.ui.findMapsActivityMethod
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val CUSTOM_NAVATAR = "Lapp/danielthemaniel/patches/googlemaps/extension/CustomNavatar;"
private const val FLIPBOOK = "Lapp/danielthemaniel/patches/googlemaps/extension/Flipbook;"
private const val DITTO_SETUP = "Lapp/danielthemaniel/patches/googlemaps/extension/DittoSetup;"
private const val FBX_LOADER = "Lcom/google/android/libraries/geo/mapcore/internal/impl/fbx/FbxNativeUtil;"
private const val SETTABLE_FUTURE = "Lcom/google/common/util/concurrent/SettableFuture;"

private fun Instruction.dittoRef() = (this as? ReferenceInstruction)?.reference
private val Method.insList: List<Instruction> get() = implementation?.instructions?.toList().orEmpty()
private fun Method.callsFbx(owner: String, name: String) =
    insList.any { (it.dittoRef() as? MethodReference)?.let { r -> r.definingClass == owner && r.name == name } == true }

/**
 * Optional fun patch: adds an animated Ditto to Maps' 3D navigation vehicle picker.
 * Based on Dan1elTheMan1el/Morphe-Patches (GPL-3.0). Opt-in (default = false).
 */
@Suppress("unused")
val dittoNavatarPatch = bytecodePatch(
    name = "Ditto 3D navigation vehicle",
    description = "Optional: adds an animated Ditto to the 3D vehicles picker during navigation " +
        "(offers a one-time download of the Pokémon X/Y Ditto model archive on first launch).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch)

    execute {
        val loaderCandidates = mutableListOf<ClassDef>()
        classDefForEach { c ->
            if (!ownExtensionClass(c.type) && c.methods.any { it.callsFbx(FBX_LOADER, "nativeLoadFbxModel") }) {
                loaderCandidates += c
            }
        }
        val loaderClass = loaderCandidates.singleOrNull()
            ?: throw PatchException("expected one navatar loader, found ${loaderCandidates.map { it.type }}")
        val loaderClassDef = mutableClassDefBy(loaderClass.type)
        val loader = loaderClassDef.methods.single { m -> m.callsFbx(FBX_LOADER, "nativeLoadFbxModel") }
        val descriptorType = loader.parameterTypes.firstOrNull()?.toString()
            ?: throw PatchException("navatar loader ${loader.name} has no descriptor parameter")

        loader.addInstructions(0, "invoke-static/range { p1 .. p1 }, $CUSTOM_NAVATAR->loading(Ljava/lang/Object;)V")

        val manifestParsers = mutableListOf<String>()
        classDefForEach { c ->
            if (ownExtensionClass(c.type)) return@classDefForEach
            if (c.methods.any { m ->
                    m.name == "<init>" && m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I") &&
                        m.insList.any { (it.dittoRef() as? StringReference)?.string == "Models array was empty" }
                }
            ) manifestParsers += c.type
        }
        val manifestType = manifestParsers.singleOrNull()
            ?: throw PatchException("no single manifest parser ($manifestParsers)")
        mutableClassDefBy(manifestType).methods.single { m ->
            m.name == "<init>" && m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I")
        }.addInstructions(
            0,
            """
                invoke-static { p1 }, $CUSTOM_NAVATAR->manifest(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """,
        )

        val download = loaderClassDef.methods.singleOrNull { m ->
            m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/io/File;") &&
                m.insList.any { (it.dittoRef() as? MethodReference)?.definingClass == SETTABLE_FUTURE }
        } ?: throw PatchException("${loaderClass.type} has no download method")
        val callback = download.insList.mapNotNull { insn ->
            (insn.dittoRef() as? TypeReference)?.type?.takeIf { insn.opcode == Opcode.NEW_INSTANCE && it != SETTABLE_FUTURE }
        }.first()
        val set = classDefBy(callback).methods.flatMap { it.insList }.mapNotNull { it.dittoRef() as? MethodReference }
            .first { it.definingClass == SETTABLE_FUTURE && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") }
        val wrap = download.insList.filter { it.opcode == Opcode.INVOKE_STATIC }.mapNotNull { it.dittoRef() as? MethodReference }
            .last { it.returnType == download.returnType }
        val downloadLocals = (download.implementation?.registerCount ?: 0) - 4
        if (downloadLocals < 2) {
            throw PatchException("navatar download $download has only $downloadLocals local registers; requires >= 2")
        }
        download.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p1 .. p3 }, $CUSTOM_NAVATAR->serve(Ljava/lang/String;Ljava/lang/String;Ljava/io/File;)Z
                move-result v0
                if-eqz v0, :maps
                new-instance v0, $SETTABLE_FUTURE
                invoke-direct { v0 }, $SETTABLE_FUTURE-><init>()V
                const/4 v1, 0x0
                invoke-virtual { v0, v1 }, $set
                invoke-static { v0 }, $wrap
                move-result-object v0
                return-object v0
            """,
            ExternalLabel("maps", download.getInstruction(0)),
        )

        val iconGetters = mutableClassDefBy(descriptorType).methods.filter { m ->
            m.returnType == "Ljava/lang/String;" && m.parameterTypes.size >= 2 &&
                m.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                m.parameterTypes[1].toString() == "Landroid/util/DisplayMetrics;"
        }
        if (iconGetters.isEmpty()) throw PatchException("$descriptorType has no icon URL getters")
        iconGetters.forEach { m ->
            m.insList.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }.sortedDescending().forEach { i ->
                val r = (m.insList[i] as OneRegisterInstruction).registerA
                m.replaceInstruction(i, "invoke-static/range { v$r .. v$r }, $CUSTOM_NAVATAR->icon(Ljava/lang/String;)Ljava/lang/String;")
                m.addInstructions(
                    i + 1,
                    """
                        move-result-object v$r
                        return-object v$r
                    """,
                )
            }
        }

        val gltfModels = mutableListOf<String>()
        classDefForEach { c ->
            if (ownExtensionClass(c.type)) return@classDefForEach
            if (c.methods.any { m ->
                    m.insList.any { (it.dittoRef() as? StringReference)?.string?.contains("CustomChevronGltfModel") == true }
                }
            ) gltfModels += c.type
        }
        val gltfType = gltfModels.singleOrNull()
            ?: throw PatchException("no single CustomChevronGltfModel (found $gltfModels)")
        val gltf = mutableClassDefBy(gltfType)
        fun gltfMethod(name: String, params: List<String>?, ret: String) = gltf.methods.singleOrNull { m ->
            m.name == name && m.returnType == ret &&
                (params == null || m.parameterTypes.map(CharSequence::toString) == params)
        } ?: throw PatchException("$gltfType has no $name(...)$ret")

        val place = gltf.methods.singleOrNull { m ->
            m.name == "c" && m.returnType == "V" && m.parameterTypes.map(CharSequence::toString).drop(1) == listOf("F", "F", "F")
        } ?: throw PatchException("$gltfType has no placement method")
        place.addInstructions(0, "invoke-static/range { p0 .. p0 }, $FLIPBOOK->frame(Ljava/lang/Object;)V")
        gltfMethod("b", emptyList(), "Ljava/util/Collection;").addInstructions(
            0,
            """
                invoke-static { p0 }, $FLIPBOOK->clips(Ljava/lang/Object;)Ljava/util/Collection;
                move-result-object p0
                return-object p0
            """,
        )
        gltfMethod("j", listOf("Ljava/lang/String;"), "V")
            .addInstructions(0, "invoke-static { p0, p1 }, $FLIPBOOK->clip(Ljava/lang/Object;Ljava/lang/String;)V")
        gltfMethod("d", emptyList(), "V")
            .addInstructions(0, "invoke-static { p0 }, $FLIPBOOK->destroy(Ljava/lang/Object;)V")

        val builds = loader.insList.withIndex().filter { (_, insn) ->
            insn.opcode == Opcode.INVOKE_DIRECT_RANGE &&
                (insn.dittoRef() as? MethodReference)?.let {
                    it.definingClass == gltfType && it.name == "<init>" && it.parameterTypes.size == 8
                } == true
        }
        if (builds.isEmpty()) throw PatchException("${loader.name} never builds $gltfType")
        builds.sortedByDescending { it.index }.forEach { (i, insn) ->
            val r = insn as RegisterRangeInstruction
            val last = r.startRegister + r.registerCount - 1
            loader.addInstructions(
                i + 1,
                "invoke-static/range { v${r.startRegister} .. v$last }, $FLIPBOOK->created(" +
                    "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Landroid/graphics/Bitmap;FLjava/lang/Object;ZZZ)V",
            )
        }

        findMapsActivityMethod("onResume").addInstructionsAtLabel(
            0,
            "invoke-static/range { p0 .. p0 }, $DITTO_SETUP->onResume(Landroid/app/Activity;)V",
        )
    }
}
