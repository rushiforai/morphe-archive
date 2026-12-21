package app.southstar21.patches.instagram.misc.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.instagram.misc.extension.hookReturnedObjects
import app.southstar21.patches.instagram.misc.extension.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode

private const val TABS_HOOK_CLASS = "Lapp/southstar21/extension/instagram/tabs/TabsHook;"

/**
 * Lets extension code remove tabs from the bottom bar, see TabsHook.
 * Shared by the patches that hide tabs.
 */
internal val tabListHookPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        TabListFingerprint.method.hookReturnedObjects(
            "$TABS_HOOK_CLASS->filterTabs(Ljava/util/List;)Ljava/util/List;",
        )

        StartTabFingerprint.method.apply {
            hookReturnedObjects("$TABS_HOOK_CLASS->startTab(Ljava/lang/Object;)Ljava/lang/Object;", returnType)
        }
    }
}
