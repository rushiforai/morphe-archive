package app.southstar21.patches.instagram.layout.reels

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.southstar21.patches.instagram.misc.extension.callThrough
import app.southstar21.patches.instagram.misc.extension.extensionStub
import app.southstar21.patches.instagram.misc.extension.hookReturnedObjects
import app.southstar21.patches.instagram.misc.extension.sharedExtensionPatch
import app.southstar21.patches.instagram.shared.ClipsViewerFragmentOnViewCreatedFingerprint
import app.southstar21.patches.instagram.shared.Constants.COMPATIBILITY_INSTAGRAM
import app.southstar21.patches.instagram.shared.FeedItemTypeFingerprint
import app.southstar21.patches.instagram.shared.MediaProductTypeFingerprint
import app.southstar21.patches.instagram.shared.ParseFeedItemFingerprint
import app.southstar21.patches.instagram.shared.feedItemMediaGetter
import app.southstar21.patches.instagram.shared.mediaClass
import app.southstar21.util.extensionMethod
import app.southstar21.util.markExtensionIncluded
import app.southstar21.util.optionalHook
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private fun stub(name: String) = extensionStub(EXTENSION_CLASS, name)

/**
 * The one instruction of ViewPager2.setUserInputEnabled storing its parameter, as it came in, in
 * a boolean field of the pager, or -1 if the method isn't shaped like that.
 */
private fun MutableMethod.userInputStore(): Int {
    if (AccessFlags.STATIC.isSet(accessFlags)) return -1
    val registers = implementation?.registerCount ?: return -1
    val self = registers - 2
    val enabled = registers - 1
    val stores = instructions.withIndex().filter { (_, instruction) ->
        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        instruction.opcode == Opcode.IPUT_BOOLEAN && field?.definingClass == definingClass && field.type == "Z" &&
            (instruction as TwoRegisterInstruction).registerA == enabled && instruction.registerB == self
    }
    return stores.singleOrNull()?.index ?: -1
}

/**
 * Asks the extension about each push once Instagram has checked its own rules for it. One of them
 * marks a push as silent, in the only field of a push this method sets to true or false, and the
 * extension's answer goes into the same field.
 */
private fun hookQuietPushes() {
    val toString = PushToStringFingerprint.method
    val push = PushToStringFingerprint.originalClassDef.type
    val named = toString.instructions.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "mPushCategory"
    }
    val category = toString.instructions.drop(named).firstNotNullOf { instruction ->
        (instruction as? ReferenceInstruction)?.reference as? FieldReference
    }
    check(category.definingClass == push && category.type == "Ljava/lang/String;") { "no push category" }

    ShowPushFingerprint.method.apply {
        val marked = instructions.indices.single { index ->
            val field = (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
            instructions[index].opcode == Opcode.IPUT_BOOLEAN && field?.definingClass == push
        }
        val silent = instructions[marked] as TwoRegisterInstruction
        val field = (silent as ReferenceInstruction).reference as FieldReference
        val checked = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "suppression_checked"
        }
        val rule = (checked until instructions.size).first { instructions[it].opcode == Opcode.IGET_BOOLEAN }
        check(rule < marked) { "rules in another order" }
        // Written by the instruction the hook goes before, so it holds nothing that's still needed.
        val free = (instructions[rule] as TwoRegisterInstruction).registerA
        val pushRegister = silent.registerB
        check(free != pushRegister && free < 16 && pushRegister < 16) { "no free register" }
        addInstructionsWithLabels(
            rule,
            """
                iget-object v$free, v$pushRegister, ${category.definingClass}->${category.name}:${category.type}
                invoke-static/range { v$free .. v$free }, $EXTENSION_CLASS->showsQuietly(Ljava/lang/String;)Z
                move-result v$free
                if-eqz v$free, :as_before
                iput-boolean v$free, v$pushRegister, ${field.definingClass}->${field.name}:Z
            """,
            ExternalLabel("as_before", instructions[rule]),
        )
    }
}

@Suppress("unused")
val disableReelsPatch = bytecodePatch(
    name = "Disable Reels",
    description = "Removes reels from the home feed and Explore, stops scrolling from one reel to the next, " +
        "and can keep reels from opening at all. Each part is off until you switch it on in the settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    dependsOn(sharedExtensionPatch)

    execute {
        // Let the extension read Instagram's obfuscated models. The stubs only call these
        // methods, so they're taken unchanged to leave Instagram's classes as they are.
        stub("feedItemType").method.callThrough(FeedItemTypeFingerprint.originalMethod)
        stub("feedItemMedia").method.callThrough(feedItemMediaGetter())
        stub("productType").method.callThrough(MediaProductTypeFingerprint.originalMethod)
        // Explore finds posts in its sections by their class, whose name 459 obfuscated.
        val mediaName = mediaClass().removePrefix("L").removeSuffix(";").replace('/', '.')
        extensionMethod(EXTENSION_CLASS, "mediaClassName", "Ljava/lang/String;").method.addInstructions(
            0,
            """
                const-string v0, "$mediaName"
                return-object v0
            """,
        )

        // Home feed: drop reel items as they're parsed.
        ParseFeedItemFingerprint.method.apply {
            hookReturnedObjects(
                "$EXTENSION_CLASS->filterFeedItem(Ljava/lang/Object;)Ljava/lang/Object;",
                returnType,
            )
        }

        // Explore: drop grid sections holding a reel as they're parsed. The hook goes on the
        // parser's parseFromJsonParser, which every section is read through, and leaves the
        // unsafeParseFromJson it calls as it is: other patch bundles (HushGram's Hide suggested
        // posts) look for the section it builds right before its return. If the parser has no
        // parseFromJsonParser of its own, it goes on unsafeParseFromJson as before.
        val exploreFilter = "$EXTENSION_CLASS->filterExploreSection(Ljava/lang/Object;)Ljava/lang/Object;"
        val sectionParser = ParseExploreSectionFingerprint.method
        mutableClassDefBy(ParseExploreSectionFingerprint.originalClassDef).methods.singleOrNull {
            it.name == "parseFromJsonParser" && it.returnType == sectionParser.returnType &&
                it.parameterTypes.map(CharSequence::toString) ==
                sectionParser.parameterTypes.map(CharSequence::toString) &&
                it.implementation != null
        }.let { (it ?: sectionParser).hookReturnedObjects(exploreFilter) }

        // Player.
        ClipsViewerFragmentOnViewCreatedFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->onReelsViewerCreated(Landroid/view/View;)V",
        )
        ViewPager2SetAdapterFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onPagerAdapterSet(Landroid/view/View;)V",
        )
        // Right after the setter stores its value, the extension turns the pager's input back off
        // if it has to stay locked. Nothing before the store changes, so other patch bundles that
        // hook the same setter and need its parameter untouched up to there (HushGram's Stop Reels
        // scrolling) still apply. A setter shaped differently gets its parameter swapped at the start.
        ViewPager2SetUserInputEnabledFingerprint.method.apply {
            val store = userInputStore()
            if (store >= 0) {
                val stored = instructions[store] as TwoRegisterInstruction
                addInstructions(
                    store + 1,
                    "invoke-static { v${stored.registerB}, v${stored.registerA} }, " +
                        "$EXTENSION_CLASS->onPagerUserInputSet(Landroid/view/View;Z)V",
                )
            } else {
                addInstructions(
                    0,
                    """
                        invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->pagerUserInputEnabled(Landroid/view/View;Z)Z
                        move-result p1
                    """,
                )
            }
        }

        // Optional: without it shared reels notify as before.
        optionalHook("Disable Reels", "quiet shared reels") { hookQuietPushes() }

        markExtensionIncluded(EXTENSION_CLASS)
    }
}
