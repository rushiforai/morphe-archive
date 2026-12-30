package app.template.patches.firefox

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION = "Lapp/template/extension"

/** Not shown in Morphe. Gives the extension Firefox's browser state and tab store. */
internal val browserStatePatch = patch {
    extendWith("extensions/extension.mpe")

    execute {
        var state = ""
        var remove = ""
        var store = ""
        classDefForEach { classDef ->
            classDef.methods.filter { it.name == "toString" }.forEach { method ->
                method.instructionsOrNull?.forEach {
                    when (((it as? ReferenceInstruction)?.reference as? StringReference)?.string) {
                        "BrowserState(tabs=" -> state = classDef.type
                        "RemoveTabAction(tabId=" -> remove = classDef.type
                    }
                }
            }
            val names = classDef.methods.map { it.name }
            if ("dispatch" in names && "getState" in names && "getStateFlow" in names) store = classDef.type
        }
        if (state.isEmpty()) throw PatchException("Browser state not found.")
        if (remove.isEmpty()) throw PatchException("Remove tab action not found.")
        if (store.isEmpty()) throw PatchException("Store not found.")

        var hooked = 0
        mutableClassDefBy(state).methods.filter { it.name == "<init>" }.forEach { method ->
            val made = method.instructionsOrNull!!.toList().indexOfFirst {
                val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                call?.name == "<init>" && call.definingClass == "Ljava/lang/Object;"
            }
            if (made < 0) return@forEach
            method.addInstructions(
                made + 1,
                "invoke-static/range { p0 .. p0 }, $EXTENSION/ShareRow;->state(Ljava/lang/Object;)V",
            )
            hooked++
        }
        if (hooked == 0) throw PatchException("Browser state constructor not found.")

        // Right after the object exists: later the constructor may reuse p0 for something else.
        mutableClassDefBy(store).methods.filter { it.name == "<init>" }.forEach { method ->
            val made = method.instructionsOrNull!!.toList().indexOfFirst {
                val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                call?.name == "<init>" && call.definingClass == "Ljava/lang/Object;"
            }
            if (made >= 0) {
                method.addInstructions(
                    made + 1,
                    "invoke-static/range { p0 .. p0 }, $EXTENSION/Tabs;->store(Ljava/lang/Object;)V",
                )
            }
        }

        // Firefox's own "homepage as a new tab" switch: New tab then really adds a tab.
        listOf(
            "Lorg/mozilla/fenix/utils/Settings;" to "getEnableHomepageAsNewTab",
            "Lorg/mozilla/fenix/components/DefaultHomepageAsANewTabPreferenceRepository;" to
                "getHomepageAsANewTabEnabled",
        ).forEach { (type, getter) ->
            val method = mutableClassDefBy(type).methods.firstOrNull { it.name == getter }
                ?: throw PatchException("$getter not found.")
            method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        }

        // Keeps hold of the action that adds a homepage tab, for the sidebar.
        mutableClassDefBy("Lorg/mozilla/fenix/components/usecases/FenixBrowserUseCases;").methods
            .filter { it.name == "<init>" }
            .forEach {
                val made = it.instructionsOrNull!!.toList().indexOfFirst { code ->
                    val call = (code as? ReferenceInstruction)?.reference as? MethodReference
                    call?.name == "<init>" && call.definingClass == "Ljava/lang/Object;"
                }
                if (made >= 0) {
                    it.addInstructions(
                        made + 1,
                        "invoke-static/range { p0 .. p0 }, $EXTENSION/Tabs;->useCases(Ljava/lang/Object;)V",
                    )
                }
            }

        val name = remove.removeSurrounding("L", ";").replace('/', '.')
        mutableClassDefBy("$EXTENSION/Tabs;").methods.first { it.name == "removeAction" }.addInstructions(
            0,
            """
                const-string v0, "$name"
                return-object v0
            """,
        )
    }
}
