package app.yologurt.patches.vivaldi.menu

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Builds the list of items of the main (three dot / V) menu.
 * Each item is created and then added to the returned list.
 */
internal object AppMenuItemsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf(),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "vivaldi_vpn_menu_id"),
        resourceLiteral(ResourceType.ID, "vivaldi_exit_id"),
    )
)
