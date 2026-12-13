package app.template.patches.telegram.content

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.signature.telegramSpoofDependency
import app.template.patches.telegram.Telegram1346ProcessUpdateArrayAndroidFingerprint
import app.template.patches.telegram.Telegram1346ProcessUpdateArrayWebFingerprint
import app.template.patches.telegram.Telegram1346DeleteMapGetAndroidFingerprint
import app.template.patches.telegram.Telegram1346DeleteMapRemoveAndroidFingerprint
import app.template.patches.telegram.Telegram1346DeleteMapGetWebFingerprint
import app.template.patches.telegram.Telegram1346DeleteMapRemoveWebFingerprint
import app.template.patches.telegram.Telegram1346PushRemoteMessageDeleteParserAndroidFingerprint
import app.template.patches.telegram.Telegram1346PushRemoteMessageDeleteParserWebFingerprint
import app.template.patches.telegram.Telegram1346SecretChatDeleteQueueAndroidFingerprint
import app.template.patches.telegram.Telegram1346SecretChatDeleteQueueWebFingerprint
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val telegramAntiDeletePatch = patch(
    name = "Anti-delete messages",
    description = "Ignores incoming remote deletion updates while leaving the local delete action path intact.",
) {
    compatibleWith(TELEGRAM_COMPATIBILITY, TELEGRAM_WEB_COMPATIBILITY)
    dependsOn(telegramSpoofDependency())

    execute {
        val current1346UpdateMethods = listOf(
            Telegram1346ProcessUpdateArrayAndroidFingerprint,
            Telegram1346ProcessUpdateArrayWebFingerprint,
        ).mapNotNull { it.methodOrNull }
        require(current1346UpdateMethods.size == 1) {
            "Expected exactly one Telegram 13.4.6 update-array dispatcher; found ${current1346UpdateMethods.size}"
        }
        val current1346UpdateMethod = current1346UpdateMethods.single()
        require(current1346UpdateMethod.definingClass == "Lx87;" || current1346UpdateMethod.definingClass == "Ld97;") {
            "Unexpected Telegram 13.4.6 update-array owner: ${current1346UpdateMethod.definingClass}"
        }


            // In Telegram/Web 13.2.2 (Android build 73031 / Web build 73039), and,
            // the old deleteMessagesByPush entry point is folded into the independently fingerprinted update-array
            // dispatcher (N3 for Telegram/Web). Do not suppress the whole update
            // (which would stall pts); suppress only the two message-id list appends
            // for TL_updateDeleteMessages and TL_updateDeleteChannelMessages.
            // Scheduled, ephemeral and group-call delete updates remain untouched.
            // Locally initiated deletion uses separate callbacks: Android/Web
            // MessagesController wp/sp.b0 -> MessagesStorage is/ds.P0. This hook only removes remote update IDs
            // from N3/Bh and does not patch those callbacks.
            // A deletion initiated on another device for an
            // outgoing message is not distinguishable from a peer deletion in the
            // TL_updateDelete* payload (IDs only), so author-aware filtering for that
            // cross-device case is deliberately not claimed.
            // Restore the independently proven Web 13.2.2 private-chat storage guard
            // from telegram-web-antidelete-repair.zip. Keep this separate from push
            // notification handling: do not replace or bypass the update-array logic.
            // Keep the previously audited Web-only storage guard. Do not add a
            // new Android P0 early-return hook based only on a matching signature:
            // P0 is a shared storage method and its other callers have not been
            // exhaustively proven. The Android remote-delete update-array and push
            // suppression hooks below remain the targeted Anti-Delete implementation.
            val instructions = requireNotNull(current1346UpdateMethod.implementation) {
                "R8 MessagesController update-array method has no implementation"
            }.instructions.toList()
            val deleteAppendIndexes = instructions.indices.filter { index ->
                if (index == 0) return@filter false
                val invoke = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                if (invoke?.definingClass != "Ljava/util/ArrayList;" ||
                    invoke.name != "addAll" ||
                    invoke.parameterTypes != listOf("Ljava/util/Collection;") ||
                    invoke.returnType != "Z"
                ) return@filter false
                val field = (instructions[index - 1] as? ReferenceInstruction)?.reference as? FieldReference
                field?.name == "messages" && field.type == "Ljava/util/ArrayList;" &&
                    (field.definingClass == "Lorg/telegram/tgnet/tl/TL_update\$TL_updateDeleteMessages;" ||
                        field.definingClass == "Lorg/telegram/tgnet/tl/TL_update\$TL_updateDeleteChannelMessages;")
            }
            val expectedDeleteFields = setOf(
                "Lorg/telegram/tgnet/tl/TL_update\$TL_updateDeleteMessages;",
                "Lorg/telegram/tgnet/tl/TL_update\$TL_updateDeleteChannelMessages;",
            )
            val matchedDeleteFields = deleteAppendIndexes.mapNotNull { index ->
                ((instructions[index - 1] as? ReferenceInstruction)?.reference as? FieldReference)
                    ?.definingClass
            }
            require(deleteAppendIndexes.size == 2 && matchedDeleteFields.toSet() == expectedDeleteFields &&
                matchedDeleteFields.size == expectedDeleteFields.size) {
                "Expected one normal and one channel remote-delete ID append in R8 update processing; " +
                    "found ${deleteAppendIndexes.size} appends for ${matchedDeleteFields.joinToString()}"
            }
            // Removing only addAll leaves an empty chat-key entry in the delete map.
            // Telegram subsequently dispatches that entry to NotificationCenter and the
            // notification controller; some consumers interpret an empty ID list as a
            // chat-wide deletion refresh. Remove the key itself instead, so no remote
            // deletion event is emitted downstream at all. The nearest preceding map
            // lookup is the exact map/key pair used to obtain the ArrayList receiver.
            // Telegram/Web use their audited per-build delete-map owner and helpers.
            val expectedMapClass = if (current1346UpdateMethod.definingClass == "Lx87;") "Lud6;" else "Lzd6;"
            val mapGetFingerprint = if (expectedMapClass == "Lud6;")
                Telegram1346DeleteMapGetAndroidFingerprint else Telegram1346DeleteMapGetWebFingerprint
            val mapRemoveFingerprint = if (expectedMapClass == "Lud6;")
                Telegram1346DeleteMapRemoveAndroidFingerprint else Telegram1346DeleteMapRemoveWebFingerprint

            val mapGetMethod = requireNotNull(mapGetFingerprint.methodOrNull) {
                "Missing local ${expectedMapClass}->f(J)Object delete-map getter"
            }
            require(mapGetMethod.accessFlags and 0x8 == 0) {
                "Delete-map getter ${expectedMapClass}->f(J)Object must be an instance method"
            }
            val mapRemoveMethod = requireNotNull(mapRemoveFingerprint.methodOrNull) {
                "Missing local ${expectedMapClass}->l(J)V delete-map remover"
            }
            require(mapRemoveMethod.accessFlags and 0x8 == 0) {
                "Delete-map remover ${expectedMapClass}->l(J)V must be an instance method"
            }
            fun invokeRegisters(instruction: Instruction): List<Int>? = when (instruction) {
                is FiveRegisterInstruction -> when (instruction.registerCount) {
                    1 -> listOf(instruction.registerC)
                    2 -> listOf(instruction.registerC, instruction.registerD)
                    3 -> listOf(instruction.registerC, instruction.registerD, instruction.registerE)
                    4 -> listOf(instruction.registerC, instruction.registerD, instruction.registerE, instruction.registerF)
                    5 -> listOf(instruction.registerC, instruction.registerD, instruction.registerE, instruction.registerF, instruction.registerG)
                    else -> null
                }
                is RegisterRangeInstruction -> (0 until instruction.registerCount).map { instruction.startRegister + it }
                else -> null
            }
            val deleteMapRemovalSites = deleteAppendIndexes.map { index ->
                val mapLookupIndex = (index - 1 downTo 0).firstOrNull { candidate ->
                    val reference = (instructions[candidate] as? ReferenceInstruction)?.reference as? MethodReference
                    reference?.definingClass == expectedMapClass && reference.name == "f" &&
                        reference.parameterTypes == listOf("J") && reference.returnType == "Ljava/lang/Object;"
                } ?: error("Could not resolve the delete-map key preceding addAll at instruction $index")
                val mapReference = (instructions[mapLookupIndex] as ReferenceInstruction).reference as MethodReference
                val registers = invokeRegisters(instructions[mapLookupIndex])
                    ?: error("Could not read delete-map lookup registers at instruction $mapLookupIndex")
                require(registers.size == 3 && registers[2] == registers[1] + 1) {
                    "Expected map + contiguous wide-key registers for delete-map lookup; got $registers"
                }
                require(registers.all { it in 0..15 }) {
                    "Delete-map remove invoke cannot encode registers $registers in the 35c format"
                }
                val lookupResultInstruction = instructions.getOrNull(mapLookupIndex + 1)
                require(lookupResultInstruction?.opcode == Opcode.MOVE_RESULT_OBJECT) {
                    "Delete-map lookup at $mapLookupIndex is not followed by move-result-object"
                }
                val lookupResult = lookupResultInstruction as OneRegisterInstruction
                val addAllRegisters = invokeRegisters(instructions[index])
                    ?: error("Could not read ArrayList.addAll receiver at instruction $index")
                require(addAllRegisters.isNotEmpty() && lookupResult.registerA == addAllRegisters.first()) {
                    "Delete-map lookup result v${lookupResult.registerA} does not feed addAll receiver $addAllRegisters"
                }
                require(instructions.getOrNull(index + 1)?.opcode !in setOf(
                    Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_RESULT_WIDE,
                )) {
                    "Remote-delete addAll result is consumed; refusing an unsafe replacement"
                }
                val removalIndex = index - 1
                require(removalIndex > mapLookupIndex + 1) {
                    "Delete-map removal must follow the optional get-or-create list path"
                }
                Triple(removalIndex, registers, mapReference)
            }
            require(deleteMapRemovalSites.map { it.first }.distinct().size == deleteMapRemovalSites.size) {
                "Multiple remote-delete ID appends unexpectedly share one delete-map removal site"
            }
            // Remove the key at the merge point immediately before Telegram loads
            // the update's message-ID list. The f(J) lookup may return null; in that
            // case Telegram calls its t(Lcd6;J)ArrayList helper ()
            // to create/store the list. Removing immediately after f is too early:
            // the helper can recreate the map entry, and the downstream worker then
            // still receives the delete IDs. At this merge point both the existing-
            // list and newly-created-list branches converge, while the map and wide
            // key registers are still live. The local ArrayList remains usable for
            // pts/update processing, but the map no longer publishes a delete entry.
            deleteMapRemovalSites.sortedByDescending { it.first }.forEach { (removalIndex, registers, mapReference) ->
                val removeMethod = mapRemoveMethod
                if (removeMethod != null) {
                    require(removeMethod.accessFlags and 0x8 == 0) {
                        "Delete-map remover ${expectedMapClass}->l(J)V must be an instance method"
                    }
                    require(removeMethod.definingClass == expectedMapClass) {
                        "Delete-map helper/remover class mismatch: expected ${expectedMapClass}, found ${removeMethod.definingClass}"
                    }
                }
                current1346UpdateMethod.addInstructions(
                    removalIndex,
                    "invoke-virtual {${registers.joinToString(", ") { "v$it" }}}, ${removeMethod.definingClass}->${removeMethod.name}(J)V",
                )
            }

            // Remote MESSAGE_DELETED push payloads take a second route that bypasses
            // The update-array handler: PushListenerController parses the push's `messages` field and
            // directly asks NotificationsController to remove those IDs. Suppress
            // only the notification-removal call whose boolean argument is false
            // inside this handler. The true-flag READ_REACTION branch is deliberately
            // left intact, as are the storage/update callbacks and pts processing.
            val pushDeleteMethod = requireNotNull(
                if (current1346UpdateMethod.definingClass == "Lx87;")
                    Telegram1346PushRemoteMessageDeleteParserAndroidFingerprint.methodOrNull
                else Telegram1346PushRemoteMessageDeleteParserWebFingerprint.methodOrNull
            ) {
                "Failed to match Telegram 13.4.6 PushListenerController remote-delete parser"
            }
            val notificationCall = if (current1346UpdateMethod.definingClass == "Lx87;")
                Triple("Lsm7;", "M", listOf("Lud6;", "Z"))
            else Triple("Lxm7;", "M", listOf("Lzd6;", "Z"))

            val pushInstructions = requireNotNull(pushDeleteMethod.implementation) {
                "PushListenerController remote-message handler has no implementation"
            }.instructions.toList()
            val allNotificationCallIndexes = pushInstructions.indices.filter { index ->
                val reference = (pushInstructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == notificationCall.first &&
                    reference.name == notificationCall.second &&
                    reference.parameterTypes == notificationCall.third && reference.returnType == "V"
            }
            // This method also uses the same callback for a different notification path.
            // Select the delete-only invocation by proving that its final boolean argument
            // is loaded as false immediately before the invoke. Do not assume uniqueness
            // of the method reference and do not suppress the true-flag call.
            val notificationCallIndexes = allNotificationCallIndexes.filter { index ->
                val registers = invokeRegisters(pushInstructions[index]) ?: return@filter false
                val flagRegister = registers.lastOrNull() ?: return@filter false
                val constant = pushInstructions.getOrNull(index - 1) ?: return@filter false
                constant.opcode == Opcode.CONST_4 &&
                    (constant as? OneRegisterInstruction)?.registerA == flagRegister &&
                    (constant as? NarrowLiteralInstruction)?.narrowLiteral == 0
            }
            require(notificationCallIndexes.size == 1) {
                "Expected exactly one Telegram 13.4.6 remote-delete notification callback with false flag; " +
                    "found ${notificationCallIndexes.size} among ${allNotificationCallIndexes.size} matching calls"
            }
            val messageDeletedNotificationIndex = notificationCallIndexes.single()
            val pushRegisters = invokeRegisters(pushInstructions[messageDeletedNotificationIndex])
                ?: error("Cannot decode Telegram 13.4.6 push notification callback registers")
            val flagRegister = pushRegisters.lastOrNull()
                ?: error("Telegram 13.4.6 push notification callback has no flag register")
            // The target is invoke-virtual (35c), a three-code-unit instruction. Keep its
            // exact width when suppressing the delete-only callback: collapsing it to a
            // single nop changes the method's code-unit offsets inside Telegram's large
            // push handler and needlessly exercises branch/try-range relocation.
            // 13.4.6's parser also calls MessagesController.a0(J,J,ArrayList),
            // which schedules the actual storage deletion and UI refresh. Suppressing
            // only NotificationsController.M would leave the message deleted on disk.

            val storageDeleteIndexes = pushInstructions.indices.filter { index ->
                val reference = (pushInstructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == current1346UpdateMethod.definingClass &&
                    reference.name == "a0" &&
                    reference.parameterTypes == listOf("J", "J", "Ljava/util/ArrayList;") &&
                    reference.returnType == "V"
            }
            require(storageDeleteIndexes.size == 1) {
                "Expected one 13.4.6 push storage-delete dispatch; found ${storageDeleteIndexes.size}"
            }
            val storageIndex = storageDeleteIndexes.single()
            require(storageIndex > messageDeletedNotificationIndex) {
                "Push storage-delete dispatch must follow the delete-notification callback"
            }
            val storageInvoke = pushInstructions[storageIndex]
            require(storageInvoke.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                "Expected range invoke for 13.4.6 storage-delete dispatch, found ${storageInvoke.opcode}"
            }
            val storageRegisters = invokeRegisters(storageInvoke)
            require(storageRegisters != null && storageRegisters.size == 6 &&
                storageRegisters[2] == storageRegisters[1] + 1 &&
                storageRegisters[4] == storageRegisters[3] + 1) {
                "13.4.6 storage-delete dispatch has unexpected registers: $storageRegisters"
            }
            val storageWidth = storageInvoke.opcode.format.size
            require(storageWidth == 6) {
                "Expected three-code-unit storage-delete invoke, found $storageWidth bytes"
            }
            pushDeleteMethod.addInstructions(storageIndex, "nop\nnop")
            pushDeleteMethod.replaceInstruction(storageIndex + 2, "nop")
            val verifiedStorageInstructions = requireNotNull(pushDeleteMethod.implementation) {
                "Push parser lost implementation after storage-delete suppression"
            }.instructions.toList()
            require(verifiedStorageInstructions.drop(storageIndex).take(3).let { block ->
                block.size == 3 && block.all { it.opcode == Opcode.NOP } &&
                    block.sumOf { it.opcode.format.size } == storageWidth
            }) {
                "13.4.6 storage-delete suppression did not preserve invoke width"
            }
            require(verifiedStorageInstructions.none { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == current1346UpdateMethod.definingClass &&
                    reference.name == "a0" &&
                    reference.parameterTypes == listOf("J", "J", "Ljava/util/ArrayList;") &&
                    reference.returnType == "V"
            }) {
                "Push parser still contains the remote storage-delete dispatch"
            }
            

            val deleteInvoke = pushInstructions[messageDeletedNotificationIndex]
            require(deleteInvoke.opcode == Opcode.INVOKE_VIRTUAL ||
                deleteInvoke.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                "Unexpected push notification opcode at delete callback: ${deleteInvoke.opcode}"
            }
            // replaceInstruction accepts exactly one instruction. Passing three newline-
            // separated NOPs here silently emitted only the first NOP in the built DEX,
            // shrinking this 3-code-unit invoke by two code units. Insert two NOPs before
            // the original call, then replace the shifted call with the third NOP.
            // dexlib2 Format.size is expressed in BYTES (35c/range invoke = 6),
            // whereas instruction indexes and addInstructions offsets are code units.
            val pushCallWidthBytes = requireNotNull(pushDeleteMethod.implementation) {
                "PushListenerController remote-message handler has no implementation"
            }.instructions.elementAt(messageDeletedNotificationIndex).opcode.format.size
            require(pushCallWidthBytes > 0 && pushCallWidthBytes % 2 == 0) {
                "Invalid DEX push callback byte width $pushCallWidthBytes"
            }
            val pushCallWidth = pushCallWidthBytes / 2
            require(pushCallWidth == 3) {
                "Expected a three-code-unit push callback, found $pushCallWidth code units ($pushCallWidthBytes bytes)"
            }
            pushDeleteMethod.addInstructions(messageDeletedNotificationIndex, "nop\nnop")
            pushDeleteMethod.replaceInstruction(messageDeletedNotificationIndex + 2, "nop")

            val verifiedPushInstructions = requireNotNull(pushDeleteMethod.implementation) {
                "PushListenerController remote-message handler lost its implementation after suppression"
            }.instructions.toList()
            val suppressedCallback = verifiedPushInstructions.drop(messageDeletedNotificationIndex).take(3)
            require(
                suppressedCallback.size == 3 &&
                    suppressedCallback.all { it.opcode == Opcode.NOP } &&
                    suppressedCallback.sumOf { it.opcode.format.size } == pushCallWidthBytes
            ) {
                "Delete notification suppression did not preserve the original three-code-unit callback width"
            }
            val remainingDeleteNotificationCalls = verifiedPushInstructions.count { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == notificationCall.first &&
                    reference.name == notificationCall.second &&
                    reference.parameterTypes == notificationCall.third &&
                    reference.returnType == "V"
            }
            require(remainingDeleteNotificationCalls == allNotificationCallIndexes.size - 1) {
                "Unexpected notification callback count after Anti-Delete suppression: $remainingDeleteNotificationCalls"
            }
        

        // Secret-chat remote deletes bypass MessagesController's cloud update-array path.
        // SecretChatHelper first reads pendingEncMessagesToDelete (random IDs), then posts
        // the work which removes those messages. Clearing that exact list immediately after
        // the read suppresses only the peer's incoming delete action; local deletes and the
        // secret-chat self-destruct timer remain on Telegram's original paths.
        //
        // Adapted from the verified Telegram 13.4.6 update-array and push-delete paths
        // (commit ba3635e3194e0e6a794a704884de76b1d05adaf7), simplified for this
        // patch's always-on Anti-Delete semantics: no random-ID database lookup is needed
        // because this patch retains every peer-originated delete rather than selectively
        // deciding which messages to keep.
        val secretDeleteQueueMethods = listOf(
            Telegram1346SecretChatDeleteQueueAndroidFingerprint,
            Telegram1346SecretChatDeleteQueueWebFingerprint,
        ).mapNotNull { it.methodOrNull }
        require(secretDeleteQueueMethods.size <= 1) {
            "Multiple Telegram 13.4.6 SecretChatHelper delete queues matched; refusing an ambiguous Anti-Delete hook"
        }
        secretDeleteQueueMethods.singleOrNull()?.let { method ->
            val implementation = requireNotNull(method.implementation) {
                "SecretChatHelper.processPendingEncMessages has no implementation"
            }
            val instructions = implementation.instructions.toList()
            val first = requireNotNull(instructions.firstOrNull()) {
                "SecretChatHelper.processPendingEncMessages has an empty implementation"
            }
            val pendingField = requireNotNull(
                (first as? ReferenceInstruction)?.reference as? FieldReference
            ) {
                "SecretChatHelper pending-delete list read is not a field access"
            }
            require(
                first.opcode == Opcode.IGET_OBJECT &&
                    pendingField.definingClass == method.definingClass &&
                    pendingField.name == "h" &&
                    pendingField.type == "Ljava/util/ArrayList;"
            ) {
                "SecretChatHelper.processPendingEncMessages no longer begins by reading its pending remote-delete list"
            }
            require(method.accessFlags and 0x8 == 0) {
                "SecretChatHelper.processPendingEncMessages must be an instance method"
            }
            val read = first as TwoRegisterInstruction
            val helperRegister = implementation.registerCount - 1
            require(read.registerB == helperRegister) {
                "SecretChatHelper pending-delete list is not read from the current helper instance"
            }
            val pendingRegister = read.registerA
            require(pendingRegister < 16) {
                "SecretChatHelper pending-delete list register v$pendingRegister cannot be encoded by invoke-virtual"
            }
            val clearCalls = instructions.filter { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                val receiver = when (instruction) {
                    is FiveRegisterInstruction -> instruction.registerC.takeIf { instruction.registerCount > 0 }
                    is RegisterRangeInstruction -> instruction.startRegister.takeIf { instruction.registerCount > 0 }
                    else -> null
                }
                reference?.definingClass == "Ljava/util/ArrayList;" &&
                    reference.name == "clear" && reference.parameterTypes.isEmpty() &&
                    reference.returnType == "V" && receiver == pendingRegister
            }
            require(clearCalls.size == 1) {
                "SecretChatHelper no longer clears the same pending-delete list exactly once"
            }

            // Reject a layout where a branch jumps over the inserted clear().
            val insertionAddress = first.opcode.format.size / 2
            var address = 0
            instructions.forEach { instruction ->
                if (instruction is OffsetInstruction &&
                    instruction.opcode.name !in setOf("PACKED_SWITCH", "SPARSE_SWITCH", "FILL_ARRAY_DATA")
                ) {
                    require(address + instruction.codeOffset != insertionAddress) {
                        "SecretChatHelper control flow can enter after the pending-delete list read"
                    }
                }
                address += instruction.opcode.format.size / 2
            }

            method.addInstructions(
                1,
                "invoke-virtual {v$pendingRegister}, Ljava/util/ArrayList;->clear()V",
            )
        }
    }
}
