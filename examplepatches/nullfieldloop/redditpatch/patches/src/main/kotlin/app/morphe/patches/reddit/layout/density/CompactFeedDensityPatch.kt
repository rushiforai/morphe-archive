/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.layout.density

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.reddit.AppCompatibility
import app.morphe.patches.reddit.misc.extension.redditExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val LISTING_VIEW_MODE = "Lcom/reddit/listing/common/ListingViewMode;"
internal const val VIEW_MODE_REPOSITORY = "Lcom/reddit/listing/repository/a;"
internal const val DENSITY_SETTINGS = "Lapp/morphe/extension/reddit/RedditPatchSettings;"
internal const val FEED_VIEW_MODE_HELPER = "Lapp/morphe/extension/reddit/FeedViewModeHelper;"

private fun Method.indexOfInvoke(from: Int, predicate: (MethodReference) -> Boolean): Int {
    val insns = instructions.toList()
    for (i in from until insns.size) {
        val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (insns[i].opcode.name.startsWith("invoke") && predicate(ref)) return i
    }
    return -1
}

internal fun resolveListingViewModeToEnum(classes: Collection<ClassDef>): Method {
    val cls = classes.firstOrNull { it.type == LISTING_VIEW_MODE }
        ?: throw PatchException("Missing ListingViewMode: $LISTING_VIEW_MODE")
    return cls.methods.singleOrNull {
        it.name == "toEnum" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
    } ?: throw PatchException("Expected unique toEnum(String) in $LISTING_VIEW_MODE")
}

@Suppress("unused")
val compactFeedDensityPatch = patch(
    name = "Compact feed density",
    description = "Makes Classic (compact) the default feed view on new installs. Reddit's own view switcher still " +
        "works, and the view you pick is kept in Incognito and when logged out. The default can be switched back to " +
        "Card in redditpatch settings.",
    default = true,
) {
    category("Feed")
    compatibleWith(AppCompatibility.Reddit)
    dependsOn(redditExtensionPatch)

    val modeOption = stringOption(
        key = "feed-density",
        default = "CLASSIC",
        values = mapOf(
            "Classic (RIF-style, recommended)" to "CLASSIC",
            "Compact (experimental)" to "COMPACT",
        ),
        title = "Feed density",
        description = "Classic (RIF-style, recommended) or Compact (experimental).",
        required = true,
    )

    execute {
        val enumField = when (modeOption.value?.trim()?.uppercase()) {
            "COMPACT" -> "COMPACT"
            else -> "CLASSIC"
        }

        // Only replace the default fallback (CARD -> CLASSIC) in RedditListingViewModeRepository.f()
        // so Reddit's built-in Settings -> Default view (Card / Classic) switcher continues to work freely.
        val repoCls = mutableClassDefBy(VIEW_MODE_REPOSITORY)
        val getDefaultMethod = repoCls.methods.firstOrNull {
            it.parameterTypes.isEmpty() && it.returnType == LISTING_VIEW_MODE
        } ?: throw PatchException("Could not find getDefaultViewMode() in $VIEW_MODE_REPOSITORY")

        val cardSgetIndex = getDefaultMethod.instructions.indexOfFirst { insn ->
            insn.opcode == Opcode.SGET_OBJECT &&
                (insn as? ReferenceInstruction)?.reference?.let { ref ->
                    ref is FieldReference && ref.definingClass == LISTING_VIEW_MODE && ref.name == "CARD"
                } == true
        }
        if (cardSgetIndex < 0) {
            throw PatchException("Could not find ListingViewMode.CARD fallback in $VIEW_MODE_REPOSITORY.${getDefaultMethod.name}")
        }
        val reg = (getDefaultMethod.instructions.elementAt(cardSgetIndex) as OneRegisterInstruction).registerA
        getDefaultMethod.replaceInstruction(
            cardSgetIndex,
            "sget-object v$reg, $LISTING_VIEW_MODE->$enumField:$LISTING_VIEW_MODE",
        )
        // The "Classic/Compact feed density" switch: when off, the helper hands back Reddit's own default (Card).
        getDefaultMethod.addInstructions(
            cardSgetIndex + 1,
            """
                invoke-static { v$reg }, $DENSITY_SETTINGS->defaultFeedViewMode(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$reg
                check-cast v$reg, $LISTING_VIEW_MODE
            """.trimIndent(),
        )

        // Reddit stores "listingViewMode.globalDefault" per session, so Incognito / logged-out sessions start empty
        // and fell back to the patched default even when the user picked Card. Remember the last mode read and use
        // it as the fallback: defaultViewMode() wraps the fallback string, rememberViewMode() records the result.
        val toStringIndex = getDefaultMethod.indexOfInvoke(cardSgetIndex) {
            it.definingClass == LISTING_VIEW_MODE && it.name == "toString"
        }
        val readIndex = getDefaultMethod.indexOfInvoke(toStringIndex + 1) {
            it.returnType == "Ljava/lang/String;" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/String;")
        }
        val insns = getDefaultMethod.instructions.toList()
        if (toStringIndex < 0 || readIndex < 0 ||
            insns[toStringIndex + 1].opcode != Opcode.MOVE_RESULT_OBJECT ||
            insns[readIndex + 1].opcode != Opcode.MOVE_RESULT_OBJECT
        ) {
            throw PatchException("Unexpected globalDefault read in $VIEW_MODE_REPOSITORY.${getDefaultMethod.name}")
        }
        val readReg = (insns[readIndex + 1] as OneRegisterInstruction).registerA
        getDefaultMethod.addInstructions(
            readIndex + 2,
            "invoke-static { v$readReg }, $FEED_VIEW_MODE_HELPER->rememberViewMode(Ljava/lang/String;)V",
        )
        val fallbackReg = (insns[toStringIndex + 1] as OneRegisterInstruction).registerA
        getDefaultMethod.addInstructions(
            toStringIndex + 2,
            """
                invoke-static { v$fallbackReg }, $FEED_VIEW_MODE_HELPER->defaultViewMode(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$fallbackReg
            """.trimIndent(),
        )
    }
}
