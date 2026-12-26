package app.morphe.patches.vk.ad

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vk.shared.Constants.COMPATIBILITY_VK
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/morphe/extension/vk/clips/ClipsAdsFilter;"

// Feed init result handler (i in 8.195 and 8.201); the name is obfuscated, the shape is not
internal object ClipsFeedInitActionDelegateFingerprint : Fingerprint(
    custom = { _, classDef -> classDef.sourceFile == "FeedInitActionDelegate.kt" && !classDef.type.contains("$") },
    returnType = "V",
    parameters = listOf("L", "Ljava/util/List;", "L", "L", "L", "Ljava/lang/String;", "L", "Ljava/util/List;")
)

// Feed load page result handler (c in 8.195 and 8.201); handles pagination when scrolling clips
internal object ClipsFeedLoadPageActionDelegateFingerprint : Fingerprint(
    custom = { _, classDef -> classDef.sourceFile == "FeedLoadPageActionDelegate.kt" },
    returnType = "V",
    parameters = listOf("L", "L", "Ljava/util/List;", "L", "Z", "L", "Ljava/util/List;")
)

// Submits the clip list (initial + paginated) to the ViewPager2 adapter (F1 in VK 10.4)
internal object ClipsOwnerSwipePagerAdapterSubmitListFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.sourceFile == "ClipsOwnerSwipePagerAdapter.kt" &&
            !classDef.type.contains("$") &&
            method.parameterTypes.size == 2 &&
            method.parameterTypes[0].toString() == "Ljava/util/List;"
    },
    returnType = "V"
)

// Guards ClipsOwnerSwipePagerAdapter$a.onInserted against IndexOutOfBoundsException when scrolling clips with ads
internal object ClipsOwnerSwipePagerAdapterOnInsertedFingerprint : Fingerprint(
    custom = { _, classDef ->
        classDef.sourceFile == "ClipsOwnerSwipePagerAdapter.kt" && classDef.type.contains("$")
    },
    name = "onInserted",
    parameters = listOf("I", "I")
)

// Guards ClipsOwnerSwipePagerAdapter$a.onChanged against IndexOutOfBoundsException when scrolling clips with ads
internal object ClipsOwnerSwipePagerAdapterOnChangedFingerprint : Fingerprint(
    custom = { _, classDef ->
        classDef.sourceFile == "ClipsOwnerSwipePagerAdapter.kt" && classDef.type.contains("$")
    },
    name = "onChanged",
    parameters = listOf("I", "I", "Ljava/lang/Object;")
)

// Guards ClipsOwnerSwipePagerAdapter$a.onRemoved against IndexOutOfBoundsException when scrolling clips with ads
internal object ClipsOwnerSwipePagerAdapterOnRemovedFingerprint : Fingerprint(
    custom = { _, classDef ->
        classDef.sourceFile == "ClipsOwnerSwipePagerAdapter.kt" && classDef.type.contains("$")
    },
    name = "onRemoved",
    parameters = listOf("I", "I")
)

// Guards ClipsOwnerSwipePagerAdapter$a.onMoved against IndexOutOfBoundsException when scrolling clips with ads
internal object ClipsOwnerSwipePagerAdapterOnMovedFingerprint : Fingerprint(
    custom = { _, classDef ->
        classDef.sourceFile == "ClipsOwnerSwipePagerAdapter.kt" && classDef.type.contains("$")
    },
    name = "onMoved",
    parameters = listOf("I", "I")
)

// Guards UiTrackingFragmentStateAdapter.removeItem against IndexOutOfBoundsException
internal object UiTrackingFragmentStateAdapterRemoveItemFingerprint : Fingerprint(
    custom = { _, classDef ->
        classDef.sourceFile == "UiTrackingFragmentStateAdapter.kt" && !classDef.type.contains("$")
    },
    name = "removeItem",
    parameters = listOf("I")
)

@Suppress("unused")
val clipsAdsPatch = bytecodePatch(
    name = "Hide clips ads",
    description = "Removes commercial video ads, market promos, and sponsored content from VK Clips."
) {
    compatibleWith(COMPATIBILITY_VK)

    extendWith("extensions/extension.mpe")

    execute {
        // Filter out ads from initial feed items list in clips MVI reducer
        ClipsFeedInitActionDelegateFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static/range { p2 .. p2 }, $EXTENSION_CLASS->filterFeedItems(Ljava/util/List;)Ljava/util/List;
                    move-result-object p2
                    invoke-static/range { p8 .. p8 }, $EXTENSION_CLASS->filterFeedItems(Ljava/util/List;)Ljava/util/List;
                    move-result-object p8
                """
            )
        }

        // Filter out ads from paginated feed items list when scrolling clips
        ClipsFeedLoadPageActionDelegateFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static/range { p3 .. p3 }, $EXTENSION_CLASS->filterFeedItems(Ljava/util/List;)Ljava/util/List;
                    move-result-object p3
                    invoke-static/range { p7 .. p7 }, $EXTENSION_CLASS->filterFeedItems(Ljava/util/List;)Ljava/util/List;
                    move-result-object p7
                """
            )
        }

        // Filter out ads right before the list is submitted to the clips ViewPager2 adapter
        ClipsOwnerSwipePagerAdapterSubmitListFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { p1 }, $EXTENSION_CLASS->filterFeedItems(Ljava/util/List;)Ljava/util/List;
                    move-result-object p1
                """
            )
        }

        // Filter out ads right before ClipFeedAdapter (via ClipsLockableAdapter) accepts any item list
        val lockableAdapterMethods = buildList {
            classDefForEach { classDef ->
                if (classDef.sourceFile == "ClipsLockableAdapter.kt" && !classDef.type.contains("$")) {
                    classDef.methods.forEach { method ->
                        if (method.returnType == "V" &&
                            method.parameterTypes.size == 1 &&
                            method.parameterTypes[0].toString() == "Ljava/util/List;"
                        ) {
                            add(mutableClassDefBy(classDef).methods.first {
                                it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
                            })
                        }
                    }
                }
            }
        }
        check(lockableAdapterMethods.isNotEmpty()) { "No ClipsLockableAdapter list setters found" }
        lockableAdapterMethods.forEach { method ->
            method.addInstructions(
                0,
                """
                    invoke-static { p1 }, $EXTENSION_CLASS->filterFeedItems(Ljava/util/List;)Ljava/util/List;
                    move-result-object p1
                """
            )
        }

        // Filter out ads produced by ClipFeedListProducer before they enter any clips feed or DiffUtil
        val producerMethods = buildList {
            classDefForEach { classDef ->
                if (classDef.sourceFile == "ClipFeedListProducer.kt" && !classDef.type.contains("$")) {
                    classDef.methods.forEach { method ->
                        if (method.returnType == "Ljava/util/ArrayList;" &&
                            method.parameterTypes.firstOrNull()?.toString() == "Ljava/util/List;"
                        ) {
                            add(mutableClassDefBy(classDef).methods.first {
                                it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
                            })
                        }
                    }
                }
            }
        }
        check(producerMethods.isNotEmpty()) { "No ClipFeedListProducer list builders found" }
        producerMethods.forEach { method ->
            val impl = method.implementation ?: return@forEach
            val returns = impl.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }
                .sortedDescending()
            returns.forEach { idx ->
                val reg = method.getInstruction<OneRegisterInstruction>(idx).registerA
                method.addInstructions(
                    idx,
                    """
                        invoke-static/range { v$reg .. v$reg }, $EXTENSION_CLASS->filterFeedItems(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$reg
                        check-cast v$reg, Ljava/util/ArrayList;
                    """
                )
            }
        }

        // Prevent IndexOutOfBoundsException crash in ClipsOwnerSwipePagerAdapter when scrolling clips with ads
        ClipsOwnerSwipePagerAdapterOnInsertedFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p2 }, $EXTENSION_CLASS->shouldHandleOnInserted(Ljava/lang/Object;II)Z
                    move-result v0
                    if-nez v0, :cond_safe_insert
                    return-void
                    :cond_safe_insert
                """
            )
        }

        ClipsOwnerSwipePagerAdapterOnChangedFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p2 }, $EXTENSION_CLASS->shouldHandleOnChanged(Ljava/lang/Object;II)Z
                    move-result v0
                    if-nez v0, :cond_safe_change
                    return-void
                    :cond_safe_change
                """
            )
        }

        ClipsOwnerSwipePagerAdapterOnRemovedFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p2 }, $EXTENSION_CLASS->shouldHandleOnRemoved(Ljava/lang/Object;II)Z
                    move-result v0
                    if-nez v0, :cond_safe_remove
                    return-void
                    :cond_safe_remove
                """
            )
        }

        ClipsOwnerSwipePagerAdapterOnMovedFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p2 }, $EXTENSION_CLASS->shouldHandleOnMoved(Ljava/lang/Object;II)Z
                    move-result v0
                    if-nez v0, :cond_safe_move
                    return-void
                    :cond_safe_move
                """
            )
        }

        // Safely remove item from internal fragment list to prevent IndexOutOfBoundsException
        UiTrackingFragmentStateAdapterRemoveItemFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { p0, p1 }, $EXTENSION_CLASS->safeRemoveItem(Ljava/lang/Object;I)V
                    return-void
                """
            )
        }
    }
}
