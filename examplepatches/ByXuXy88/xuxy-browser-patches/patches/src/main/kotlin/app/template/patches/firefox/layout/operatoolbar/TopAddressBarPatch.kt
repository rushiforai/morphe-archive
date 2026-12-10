package app.template.patches.firefox.layout.operatoolbar

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.firefox.shared.concreteMethod
import app.template.patches.firefox.shared.fieldRef
import app.template.patches.firefox.shared.insns
import app.template.patches.firefox.shared.methodRef
import app.template.patches.firefox.shared.settingsGetter
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX

private const val SETTINGS = "Lorg/mozilla/fenix/utils/Settings;"
private const val POSITION = "Lorg/mozilla/fenix/components/toolbar/ToolbarPosition;"

@Suppress("unused")
val topAddressBarPatch = bytecodePatch(
    name = "Top address bar with bottom controls",
    description = "Places the address and search bar at the top using Firefox's native expanded layout; the customizable navigation controls stay at the bottom.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FIREFOX)
    dependsOn(operaNavigationBarPatch)

    execute {
        // Firefox has a distinct top-expanded layout: its address field and navigation row
        // live in different native containers. Keep the expanded toolbar switch from the dependency.
        val position = concreteMethod(SETTINGS, "getToolbarPosition", emptyList())
        val body = position.insns()
        if (position.returnType != POSITION ||
            body.none { it.methodRef()?.let { ref ->
                ref.definingClass == SETTINGS && ref.name == "getShouldUseBottomToolbar"
            } == true } ||
            body.mapNotNull { it.fieldRef()?.takeIf { ref -> ref.definingClass == POSITION }?.name }
                .toSet() != setOf("TOP", "BOTTOM")) {
            throw PatchException("Firefox's native expanded toolbar placement has changed")
        }
        // Runs after the bottom-toolbar dependency; override location only, never its controls.
        settingsGetter("getShouldUseBottomToolbar").returnEarly(false)
    }
}
