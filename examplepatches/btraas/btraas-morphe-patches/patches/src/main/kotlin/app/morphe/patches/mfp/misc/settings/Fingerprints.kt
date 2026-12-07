package app.morphe.patches.mfp.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val MENU_ITEM_CLASS = "Lcom/myfitnesspal/feature/moremenu/ui/menuItem/MfpMenuItem;"

/**
 * Builds the list of More menu items. HELP is the last item added.
 */
internal object MoreMenuItemsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L", "Z", "Z", "Z", "Z"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = MENU_ITEM_CLASS,
            name = "HELP"
        )
    )
)

/**
 * Handles clicks on More menu items.
 */
internal object MoreMenuItemClickFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(MENU_ITEM_CLASS, "Landroid/content/Context;"),
)
