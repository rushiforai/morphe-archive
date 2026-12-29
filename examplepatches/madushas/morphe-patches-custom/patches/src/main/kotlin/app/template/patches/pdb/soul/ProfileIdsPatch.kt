package app.template.patches.pdb.soul

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.pdb.PdbAnchors
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import app.template.patches.shared.enablePhaseAiStatus
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val WRAPPER_SUFFIX = "\$morphe"

/**
 * "Show profile IDs on names" — implements the `pdb_ids_everywhere` switch.
 *
 * Pdb exposes profile names through interfaces that declare abstract no-arg
 * `String name()` and `String getId()`; Soul cards, chat headers and list rows
 * each use concrete implementors. In 2.145.0 there are two such interfaces and
 * ten concrete implementors, including `pdb.app.repo.user.BasicUser`.
 *
 * For every concrete implementor with a concrete `name()` and `getId()` we
 * rename the original `name()` to `name$morphe` and add a wrapper that passes
 * the original result, the id and the profile object to
 * `PdbUi.decorateName(name, id, profile)`. `PdbUi.IDS_EVERYWHERE` is set by
 * `PdbStartup` from Morphe settings (default on); the wrapper is idempotent and
 * safe when no id is available.
 */
@Suppress("unused")
val pdbProfileIdsPatch = bytecodePatch(
    name = "Show profile IDs on names",
    description = "Appends the numeric profile id (#1234567) after profile names in Soul " +
        "cards, chat headers and lists, with compact verification/mod/pro badges. Switchable " +
        "in Morphe settings (default on); UI decoration only.",
    default = true,
) {
    category("Quality of life")
    compatibleWith(PDB_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("${PdbAnchors.EXTENSION_PREFIX}PdbSettingsStatus;", "profileIds")

        fun isInterface(def: ClassDef) = AccessFlags.INTERFACE.isSet(def.accessFlags)

        fun hasNameGetId(def: ClassDef): Boolean {
            val hasName = def.methods.any {
                AccessFlags.ABSTRACT.isSet(it.accessFlags) &&
                    it.name == "name" && it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty()
            }
            val hasId = def.methods.any {
                AccessFlags.ABSTRACT.isSet(it.accessFlags) &&
                    it.name == "getId" && it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty()
            }
            return hasName && hasId
        }

        val interfaceTypes = mutableSetOf<String>()
        classDefForEach { def ->
            if (isInterface(def) && hasNameGetId(def)) interfaceTypes.add(def.type)
        }
        if (interfaceTypes.isEmpty()) {
            throw PatchException("Pdb profile interface (abstract name/getId) not found — re-audit")
        }

        val implementors = mutableListOf<ClassDef>()
        classDefForEach { def ->
            if (!isInterface(def) && def.interfaces.any { it in interfaceTypes }) implementors.add(def)
        }
        if (implementors.isEmpty()) {
            throw PatchException("No Pdb profile-interface implementors found — re-audit")
        }

        var patched = 0
        for (def in implementors) {
            val mutable = mutableClassDefBy(def.type)
            val nameMethod = mutable.methods.firstOrNull {
                it.name == "name" && !AccessFlags.ABSTRACT.isSet(it.accessFlags) &&
                    it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty()
            } ?: continue
            val idMethod = mutable.methods.firstOrNull {
                it.name == "getId" && !AccessFlags.ABSTRACT.isSet(it.accessFlags) &&
                    it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty()
            } ?: continue
            if (mutable.methods.any { it.name == "name$WRAPPER_SUFFIX" }) continue

            val originalName = "name$WRAPPER_SUFFIX"
            nameMethod.name = originalName

            val wrapper = ImmutableMethod(
                mutable.type,
                "name",
                emptyList(),
                "Ljava/lang/String;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList()),
            ).toMutable()
            wrapper.addInstructions(
                0,
                """
                invoke-virtual {p0}, ${mutable.type}->$originalName()Ljava/lang/String;
                move-result-object v0
                invoke-virtual {p0}, ${mutable.type}->getId()Ljava/lang/String;
                move-result-object v1
                invoke-static {v0, v1, p0}, ${PdbAnchors.EXTENSION_PREFIX}PdbUi;->decorateName(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;
                move-result-object v0
                return-object v0
                """.trimIndent(),
            )
            mutable.methods.add(wrapper)
            patched++
        }
        if (patched == 0) {
            throw PatchException("No Pdb profile-interface implementor was patched — re-audit")
        }
    }
}
