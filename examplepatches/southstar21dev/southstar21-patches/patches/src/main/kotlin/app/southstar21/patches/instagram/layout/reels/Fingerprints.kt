package app.southstar21.patches.instagram.layout.reels

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/instagram/reels/DisableReelsPatch;"

private const val VIEW_PAGER_2_CLASS = "Landroidx/viewpager2/widget/ViewPager2;"

/**
 * Parses one section ("DiscoverySection") of the Explore grid.
 *
 * 456 moved the "explore_item_info" key into Instagram's obfuscated string pool, but the
 * key switch still compares its hash code, so that literal is matched instead.
 */
internal object ParseExploreSectionFingerprint : Fingerprint(
    name = "unsafeParseFromJson",
    returnType = "Ljava/lang/Object;",
    strings = listOf("DiscoverySection"),
    filters = listOf(
        literal("explore_item_info".hashCode()),
    ),
)

// region Player

internal object ViewPager2SetAdapterFingerprint : Fingerprint(
    definingClass = VIEW_PAGER_2_CLASS,
    name = "setAdapter",
    returnType = "V",
    parameters = listOf("L"),
)

internal object ViewPager2SetUserInputEnabledFingerprint : Fingerprint(
    definingClass = VIEW_PAGER_2_CLASS,
    name = "setUserInputEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)

// endregion

// region Notifications

/** Handles each push that may become a notification, and checks Instagram's rules for holding one back. */
internal object ShowPushFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("suppression_checked"),
)

/** toString of a push, which still names its obfuscated fields. */
internal object PushToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("IgNotification{", "mPushCategory"),
)

// endregion
