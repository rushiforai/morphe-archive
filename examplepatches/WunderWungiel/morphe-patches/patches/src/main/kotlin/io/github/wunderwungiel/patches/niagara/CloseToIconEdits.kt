package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.iface.ClassDef

internal object CloseToIconEdits {
    const val iconViewType = "Lbitpit/launcher/ui/CloseAppAnimationView;"
    private const val HELPER = "${MethodHooks.RUNTIME_PACKAGE}CloseToIcon;"
    private const val ACTIVITY_TYPE = "Landroid/app/Activity;"
    private const val INTENT_TYPE = "Landroid/content/Intent;"
    private val closingApp = listOf("Landroid/content/ComponentName;", "Landroid/os/UserHandle;")
    private val hooks = listOf(
        MethodHook(TouchLockoutEdits.homeActivityType, "onNewIntent", listOf(INTENT_TYPE), "V", ACTIVITY_TYPE, HELPER, "onHomeIntent"),
        MethodHook(TouchLockoutEdits.homeActivityType, "onWindowFocusChanged", listOf("Z"), "V", ACTIVITY_TYPE, HELPER, "onHomeFocusChanged"),
    )

    fun hookHome(lookup: (String) -> MutableClass) = MethodHooks.apply(hooks, lookup)

    /** The runtime finds the members of Niagara's icon search by type, so their types must be unambiguous. */
    fun checkIconSearch(lookup: (String) -> ClassDef?) {
        val view = lookup(iconViewType) ?: throw failure()
        val fields = view.fields.groupingBy { it.type }.eachCount()
        val searches = fields.keys.count { type ->
            type.startsWith("L") && constructors(lookup(type)).any { parameters ->
                parameters.size == 2 && parameters[1] == "Landroid/os/Message;" &&
                    closingApp in constructors(lookup(parameters[0]))
            }
        }
        if (searches != 1 || fields[TouchLockoutEdits.homeActivityType] != 1 ||
            fields["Landroid/widget/ImageView;"] != 1 || fields["Landroid/graphics/RectF;"] != 2 ||
            listOf("Landroid/content/Context;") !in constructors(view) ||
            view.methods.none { it.name == "onGlobalLayout" && it.parameterTypes.isEmpty() }) {
            throw failure()
        }
    }

    private fun constructors(type: ClassDef?): List<List<String>> =
        type?.methods?.filter { it.name == "<init>" }.orEmpty().map { it.parameterTypes.map(CharSequence::toString) }

    private fun failure() = PatchException("Unexpected Niagara icon search; no hooks were applied.")
}
