package app.template.patches.firefox

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.APP_FIREFOX
import app.template.patches.shared.Constants.APP_NIGHTLY
import org.w3c.dom.Element

@Suppress("unused")
val sidebarPatch = patch(
    name = "Bookmarks sidebar",
    description = "Swipe right from the left edge in the upper half of the screen for favorites and bookmarks.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)
    // The browser state is read by "Add page" and the tab list.
    dependsOn(smoothPatch, browserStatePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Keeps hold of Mozilla's bookmark library, for "Add to bookmarks".
        mutableClassDefBy("Lmozilla/appservices/places/PlacesApi;").methods
            .filter { it.name == "<init>" }
            .forEach { init ->
                val made = init.instructionsOrNull!!.toList().indexOfFirst {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { call ->
                        call.name == "<init>" && call.definingClass == "Ljava/lang/Object;"
                    } == true
                }
                if (made >= 0) {
                    init.addInstructions(
                        made + 1,
                        "invoke-static/range { p0 .. p0 }, Lapp/template/extension/Sidebar;->places(Ljava/lang/Object;)V",
                    )
                }
            }

        val onCreate = mutableClassDefBy("Lorg/mozilla/fenix/HomeActivity;").methods
            .firstOrNull {
                it.name == "onCreate" &&
                    it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/os/Bundle;")
            } ?: throw PatchException("HomeActivity.onCreate not found.")
        onCreate.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, Lapp/template/extension/Sidebar;->install(Landroid/app/Activity;)V",
        )

        // Lets Android 13+ say where a back swipe started.
        document("AndroidManifest.xml").use { manifest ->
            val activities = manifest.getElementsByTagName("activity")
            (0 until activities.length).map { activities.item(it) as Element }
                .filter { it.getAttribute("android:name").endsWith(".HomeActivity") }
                .forEach { it.setAttribute("android:enableOnBackInvokedCallback", "true") }
        }
    }
}
