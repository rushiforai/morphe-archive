package app.strava.patches.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.strava.patches.shared.Constants.COMPATIBILITY_STRAVA
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element

private const val EXTENSION = "app.template.extension.strava"

private val extraSettingsManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as Element
            application.appendChild(
                doc.createElement("activity").apply {
                    setAttribute("android:name", "$EXTENSION.StravaExtraSettingsActivity")
                    setAttribute("android:label", "Extra Settings")
                    setAttribute("android:exported", "false")
                },
            )
            // Registers the recording-screen touch lock before any activity resumes.
            application.appendChild(
                doc.createElement("provider").apply {
                    setAttribute("android:name", "$EXTENSION.StravaLockInitProvider")
                    setAttribute("android:authorities", "com.strava.morphe.lock")
                    setAttribute("android:exported", "false")
                    setAttribute("android:initOrder", "200")
                },
            )
        }
    }
}

@Suppress("unused")
val extraSettingsPatch = bytecodePatch(
    name = "Extra settings screen",
    description = "Adds an \"Extra Settings\" row at the top of Strava's Settings with runtime " +
        "switches for every hidden upsell group, celebration pop-ups, and a touch lock for the " +
        "recording screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STRAVA)
    dependsOn(extraSettingsManifestPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // SettingsFragment.onCreateView returns a bare ComposeView. Rename it and add a wrapper
        // that puts the Extra Settings row above the original list.
        val fragmentType = "Lcom/strava/settings/view/settings/SettingsFragment;"
        val fragment = mutableClassDefBy(fragmentType)
        val original = fragment.methods.firstOrNull {
            it.name == "onCreateView" && it.returnType == "Landroid/view/View;" && it.parameters.size == 3
        } ?: throw PatchException("SettingsFragment.onCreateView not found")

        val renamed = ImmutableMethod(
            fragmentType, "morpheOnCreateView", original.parameters, original.returnType,
            original.accessFlags, original.annotations, null, MutableMethodImplementation(original.implementation!!),
        ).toMutable()
        val wrapper = ImmutableMethod(
            fragmentType, "onCreateView", original.parameters, original.returnType,
            original.accessFlags, null, null, MutableMethodImplementation(5),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    invoke-virtual {p0, p1, p2, p3}, $fragmentType->morpheOnCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;
                    move-result-object v0
                    invoke-static {v0}, L${EXTENSION.replace('.', '/')}/StravaExtraHelper;->wrapSettingsView(Landroid/view/View;)Landroid/view/View;
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )
        }
        fragment.methods.remove(original)
        fragment.methods.add(renamed)
        fragment.methods.add(wrapper)
    }
}
