package app.template.patches.telegram.content

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.DeleteMessagesByPushFingerprint
import app.template.patches.telegram.MarkMessagesAsDeletedFingerprint2
import app.template.patches.telegram.NotificationsControllerRemoveDeletedMessagesFingerprint
import app.template.patches.telegram.signature.telegramSpoofDependency
import app.template.patches.telegram.Telegram1331WebMarkMessagesAsDeletedFingerprint
import app.template.patches.telegram.Telegram1344ProcessUpdateArrayAndroidFingerprint
import app.template.patches.telegram.Telegram1344ProcessUpdateArrayWebFingerprint
import app.template.patches.telegram.Telegram1344DeleteMapGetAndroidFingerprint
import app.template.patches.telegram.Telegram1344DeleteMapRemoveAndroidFingerprint
import app.template.patches.telegram.Telegram1344DeleteMapGetWebFingerprint
import app.template.patches.telegram.Telegram1344DeleteMapRemoveWebFingerprint
import app.template.patches.telegram.Telegram1344DeleteNotificationAndroidFingerprint
import app.template.patches.telegram.Telegram1344DeleteNotificationWebFingerprint
import app.template.patches.telegram.Telegram1344WebMarkMessagesAsDeletedFingerprint
import app.template.patches.telegram.Telegram1344PushRemoteMessageDeleteFingerprint
import app.template.patches.telegram.Telegram1344SecretChatDeleteQueueAndroidFingerprint
import app.template.patches.telegram.Telegram1344SecretChatDeleteQueueWebFingerprint
import app.template.patches.telegram.Telegram1343ProcessUpdateArrayAndroidFingerprint
import app.template.patches.telegram.Telegram1343ProcessUpdateArrayWebFingerprint
import app.template.patches.telegram.Telegram1343DeleteMapGetAndroidFingerprint
import app.template.patches.telegram.Telegram1343DeleteMapRemoveAndroidFingerprint
import app.template.patches.telegram.Telegram1343DeleteMapGetWebFingerprint
import app.template.patches.telegram.Telegram1343DeleteMapRemoveWebFingerprint
import app.template.patches.telegram.Telegram1343DeleteNotificationAndroidFingerprint
import app.template.patches.telegram.Telegram1343DeleteNotificationWebFingerprint
import app.template.patches.telegram.Telegram1343WebMarkMessagesAsDeletedFingerprint
import app.template.patches.telegram.Telegram1342ProcessUpdateArrayAndroidFingerprint
import app.template.patches.telegram.Telegram1342WebMarkMessagesAsDeletedFingerprint
import app.template.patches.telegram.Telegram1342ProcessUpdateArrayWebFingerprint
import app.template.patches.telegram.Telegram1342DeleteMapGetAndroidFingerprint
import app.template.patches.telegram.Telegram1342DeleteMapRemoveAndroidFingerprint
import app.template.patches.telegram.Telegram1342DeleteMapGetWebFingerprint
import app.template.patches.telegram.Telegram1342DeleteMapRemoveWebFingerprint
import app.template.patches.telegram.Telegram1342DeleteNotificationAndroidFingerprint
import app.template.patches.telegram.Telegram1342DeleteNotificationWebFingerprint
import app.template.patches.telegram.Telegram1341ProcessUpdateArrayAndroidFingerprint
import app.template.patches.telegram.Telegram1341ProcessUpdateArrayWebFingerprint
import app.template.patches.telegram.Telegram1341DeleteMapGetAndroidFingerprint
import app.template.patches.telegram.Telegram1341DeleteMapRemoveAndroidFingerprint
import app.template.patches.telegram.Telegram1341DeleteMapGetWebFingerprint
import app.template.patches.telegram.Telegram1341DeleteMapRemoveWebFingerprint
import app.template.patches.telegram.Telegram1341PushRemoteMessageDeleteFingerprint
import app.template.patches.telegram.Telegram1341DeleteNotificationAndroidFingerprint
import app.template.patches.telegram.Telegram1341DeleteNotificationWebFingerprint
import app.template.patches.telegram.Telegram1341WebMarkMessagesAsDeletedFingerprint
import app.template.patches.telegram.Telegram1340ProcessUpdateArrayNormalFingerprint
import app.template.patches.telegram.Telegram1340ProcessUpdateArrayWebFingerprint
import app.template.patches.telegram.Telegram1331ProcessUpdateArrayNormalFingerprint
import app.template.patches.telegram.Telegram1331ProcessUpdateArrayWebFingerprint
import app.template.patches.telegram.TelegramR8ProcessUpdateArrayNormalFingerprint
import app.template.patches.telegram.TelegramR8ProcessUpdateArrayWebFingerprint
import app.template.patches.telegram.TelegramR8PushRemoteMessageDeleteFingerprint
import app.template.patches.telegram.TelegramWebR8MarkMessagesAsDeletedFingerprint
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

private val deletedMessageUiFilters = listOf(
    fieldAccess(
        definingClass = "Lorg/telegram/messenger/MessageObject;",
        name = "deleted",
        type = "Z",
        opcode = Opcode.IPUT_BOOLEAN,
    ),
    methodCall(
        definingClass = "Lorg/telegram/messenger/NotificationsController;",
        name = "removeDeletedMessagesFromNotifications",
        returnType = "V",
    ),
)

// Current Telegram/Web UI workers share the audited lambda signature.
private val deletedMessageUiFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    returnType = "V",
    filters = deletedMessageUiFilters,
    custom = { method, _ ->
        val parameters = method.parameterTypes.map { it.toString() }
        (method.name == "lambda\$processUpdateArray\$419" && parameters == listOf(
            "Lorg/telegram/messenger/support/LongSparseIntArray;",
            "Lorg/telegram/messenger/support/LongSparseIntArray;",
            "Landroid/util/SparseIntArray;",
            "Lz/f;", "Lz/f;", "Lz/f;", "Lz/f;", "Lz/f;",
            "Lorg/telegram/messenger/support/LongSparseIntArray;",
        ))
    },
)

// Unconstrained historical matcher retained separately for older DEX layouts; it is not used
// by the current patch path because current target signatures above are explicitly audited.
private val deletedMessageUiLegacyFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    returnType = "V",
    filters = deletedMessageUiFilters,
)

/*
 * The first parameter is build-specific:
 *   Telegram / Telegram Web 13.1.1 -> Lz/f;
 *
 * Resolve the exact known variant at patch time rather than using a stale
 * LongSparseArray descriptor or silently skipping the notification hook.
 */
@Suppress("unused")
val telegramAntiDeletePatch = bytecodePatch(
    name = "Anti-delete messages",
    description = "Ignores incoming remote deletion updates while leaving the local delete action path intact.",
) {
    compatibleWith(
        TELEGRAM_COMPATIBILITY,
        TELEGRAM_WEB_COMPATIBILITY,
    )
    dependsOn(telegramSpoofDependency())

    execute {
        val currentR8UpdateMethods = listOf(
            Telegram1344ProcessUpdateArrayAndroidFingerprint,
            Telegram1344ProcessUpdateArrayWebFingerprint,
            Telegram1343ProcessUpdateArrayAndroidFingerprint,
            Telegram1343ProcessUpdateArrayWebFingerprint,
            Telegram1342ProcessUpdateArrayAndroidFingerprint,
            Telegram1342ProcessUpdateArrayWebFingerprint,
            Telegram1341ProcessUpdateArrayAndroidFingerprint,
            Telegram1341ProcessUpdateArrayWebFingerprint,
            Telegram1340ProcessUpdateArrayNormalFingerprint,
            Telegram1340ProcessUpdateArrayWebFingerprint,
            Telegram1331ProcessUpdateArrayNormalFingerprint,
            Telegram1331ProcessUpdateArrayWebFingerprint,
            TelegramR8ProcessUpdateArrayNormalFingerprint,
            TelegramR8ProcessUpdateArrayWebFingerprint,
        ).mapNotNull { it.methodOrNull }
        require(currentR8UpdateMethods.size <= 1) {
            "Multiple current R8 update-array dispatchers matched; refusing an ambiguous Anti-delete patch"
        }
        val currentR8UpdateMethod = currentR8UpdateMethods.singleOrNull()

        if (currentR8UpdateMethod != null) {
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
            if (currentR8UpdateMethod.definingClass in setOf(
                    "Ll87;", "Lk87;", "Ls77;", "Lt67;",
                    "Lorg/telegram/messenger/sp;", "Lorg/telegram/messenger/pp;",
                )) {
                val storageDeleteMethod = requireNotNull(
                    (if (currentR8UpdateMethod.definingClass == "Lk87;")
                        Telegram1343WebMarkMessagesAsDeletedFingerprint.methodOrNull
                    else if (currentR8UpdateMethod.definingClass == "Ls77;")
                        Telegram1342WebMarkMessagesAsDeletedFingerprint.methodOrNull
                    else if (currentR8UpdateMethod.definingClass == "Ll87;")
                        Telegram1344WebMarkMessagesAsDeletedFingerprint.methodOrNull
                    else null)
                        ?: Telegram1341WebMarkMessagesAsDeletedFingerprint.methodOrNull
                        ?: Telegram1331WebMarkMessagesAsDeletedFingerprint.methodOrNull
                        ?: TelegramWebR8MarkMessagesAsDeletedFingerprint.methodOrNull
                ) {
                    "Failed to match Telegram Web MessagesStorage P0"
                }
                storageDeleteMethod.addInstructions(
                    0,
                    """
                        if-nez p4, :morphe_web_anti_delete_storage_continue
                        new-instance v0, Ljava/util/ArrayList;
                        invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                        return-object v0
                        :morphe_web_anti_delete_storage_continue
                        nop
                    """,
                )
            }

            val instructions = requireNotNull(currentR8UpdateMethod.implementation) {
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
            val expectedMapClass = when (currentR8UpdateMethod.definingClass) {
                "Le87;" -> "Lcd6;"
                "Ll87;" -> "Lhd6;"
                "Ld87;" -> "Lbd6;"
                "Lk87;" -> "Lgd6;"
                "Lo77;" -> "Lmc6;"
                "Ls77;" -> "Loc6;"
                "Lq67;" -> "Lpb6;"
                "Lt67;" -> "Lsb6;"
                "Le47;" -> "Lh96;"
                "Li47;" -> "Lk96;"
                "Lorg/telegram/messenger/wp;", "Lorg/telegram/messenger/sp;",
                "Lorg/telegram/messenger/tp;", "Lorg/telegram/messenger/pp;" -> "La0/h;"
                "Lorg/telegram/messenger/ko0;", "Lorg/telegram/messenger/mo0;" -> "Lu/k;"
                else -> error("Unrecognized current R8 delete dispatcher ${currentR8UpdateMethod.definingClass}")
            }
            val mapGetFingerprint = when (expectedMapClass) {
                "Lcd6;" -> Telegram1344DeleteMapGetAndroidFingerprint
                "Lhd6;" -> Telegram1344DeleteMapGetWebFingerprint
                "Lbd6;" -> Telegram1343DeleteMapGetAndroidFingerprint
                "Lgd6;" -> Telegram1343DeleteMapGetWebFingerprint
                "Lmc6;" -> Telegram1342DeleteMapGetAndroidFingerprint
                "Loc6;" -> Telegram1342DeleteMapGetWebFingerprint
                "Lpb6;" -> Telegram1341DeleteMapGetAndroidFingerprint
                "Lsb6;" -> Telegram1341DeleteMapGetWebFingerprint
                else -> null
            }
            val mapRemoveFingerprint = when (expectedMapClass) {
                "Lcd6;" -> Telegram1344DeleteMapRemoveAndroidFingerprint
                "Lhd6;" -> Telegram1344DeleteMapRemoveWebFingerprint
                "Lbd6;" -> Telegram1343DeleteMapRemoveAndroidFingerprint
                "Lgd6;" -> Telegram1343DeleteMapRemoveWebFingerprint
                "Lmc6;" -> Telegram1342DeleteMapRemoveAndroidFingerprint
                "Loc6;" -> Telegram1342DeleteMapRemoveWebFingerprint
                "Lpb6;" -> Telegram1341DeleteMapRemoveAndroidFingerprint
                "Lsb6;" -> Telegram1341DeleteMapRemoveWebFingerprint
                else -> null
            }
            if (mapGetFingerprint != null) {
                val mapGetMethod = requireNotNull(mapGetFingerprint.methodOrNull) {
                    "Missing local ${expectedMapClass}->f(J)Object delete-map getter"
                }
                require(mapGetMethod.accessFlags and 0x8 == 0) {
                    "Delete-map getter ${expectedMapClass}->f(J)Object must be an instance method"
                }
            }
            if (mapRemoveFingerprint != null) {
                val mapRemoveMethod = requireNotNull(mapRemoveFingerprint.methodOrNull) {
                    "Missing local ${expectedMapClass}->l(J)V delete-map remover"
                }
                require(mapRemoveMethod.accessFlags and 0x8 == 0) {
                    "Delete-map remover ${expectedMapClass}->l(J)V must be an instance method"
                }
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
                val removeMethod = mapRemoveFingerprint?.methodOrNull
                if (removeMethod != null) {
                    require(removeMethod.accessFlags and 0x8 == 0) {
                        "Delete-map remover ${expectedMapClass}->l(J)V must be an instance method"
                    }
                    require(removeMethod.definingClass == expectedMapClass) {
                        "Delete-map helper/remover class mismatch: expected ${expectedMapClass}, found ${removeMethod.definingClass}"
                    }
                }
                // 13.4.0 legacy maps predate dedicated fingerprints in this file;
                // retain their previously verified same-class l(J)V reference.
                val removeOwner = removeMethod?.definingClass ?: expectedMapClass
                val removeName = removeMethod?.name ?: "l"
                currentR8UpdateMethod.addInstructions(
                    removalIndex,
                    "invoke-virtual {${registers.joinToString(", ") { "v$it" }}}, ${removeOwner}->${removeName}(J)V",
                )
            }

            // Remote MESSAGE_DELETED push payloads take a second route that bypasses
            // The update-array handler: PushListenerController parses the push's `messages` field and
            // directly asks NotificationsController to remove those IDs. Suppress
            // only the notification-removal call whose boolean argument is false
            // inside this handler. The true-flag READ_REACTION branch is deliberately
            // left intact, as are the storage/update callbacks and pts processing.
            val pushDeleteMethod = requireNotNull(
                if (currentR8UpdateMethod.definingClass in setOf("Le87;", "Ll87;"))
                    Telegram1344PushRemoteMessageDeleteFingerprint.methodOrNull
                else if (currentR8UpdateMethod.definingClass in setOf("Ld87;", "Lk87;", "Lo77;", "Ls77;", "Lq67;", "Lt67;"))
                    Telegram1341PushRemoteMessageDeleteFingerprint.methodOrNull
                else TelegramR8PushRemoteMessageDeleteFingerprint.methodOrNull
            ) {
                "Failed to match PushListenerController.lambda\$processRemoteMessage\$6(String, String, long)"
            }
            val deleteNotificationMethod = when (currentR8UpdateMethod.definingClass) {
                "Le87;" -> Telegram1344DeleteNotificationAndroidFingerprint.methodOrNull
                "Ll87;" -> Telegram1344DeleteNotificationWebFingerprint.methodOrNull
                "Ld87;" -> Telegram1343DeleteNotificationAndroidFingerprint.methodOrNull
                "Lk87;" -> Telegram1343DeleteNotificationWebFingerprint.methodOrNull
                "Lo77;" -> Telegram1342DeleteNotificationAndroidFingerprint.methodOrNull
                "Ls77;" -> Telegram1342DeleteNotificationWebFingerprint.methodOrNull
                else -> null
            }
            if (currentR8UpdateMethod.definingClass in setOf("Le87;", "Ll87;", "Ld87;", "Lk87;", "Lo77;", "Ls77;")) {
                requireNotNull(deleteNotificationMethod) {
                    "Missing 13.4.2 delete notification controller callback"
                }
            }
            val notificationCall = when (currentR8UpdateMethod.definingClass) {
                "Le87;" -> Triple("Lxk7;", "M", listOf("Lcd6;", "Z"))
                "Ll87;" -> Triple("Lel7;", "M", listOf("Lhd6;", "Z"))
                "Ld87;" -> Triple("Lxk7;", "M", listOf("Lbd6;", "Z"))
                "Lk87;" -> Triple("Lel7;", "M", listOf("Lgd6;", "Z"))
                "Lo77;" -> Triple("Lmk7;", "M", listOf("Lmc6;", "Z"))
                "Ls77;" -> Triple("Lqk7;", "M", listOf("Loc6;", "Z"))
                "Lq67;" -> Triple("Lkj7;", "M", listOf("Lpb6;", "Z"))
                "Lt67;" -> Triple("Loj7;", "M", listOf("Lsb6;", "Z"))
                "Lorg/telegram/messenger/wp;" -> Triple(
                    "Lorg/telegram/messenger/nt;", "M", listOf("La0/h;", "Z"),
                )
                "Lorg/telegram/messenger/sp;" -> Triple(
                    "Lorg/telegram/messenger/kt;", "M", listOf("La0/h;", "Z"),
                )
                "Lorg/telegram/messenger/tp;" -> Triple(
                    "Lorg/telegram/messenger/jt;", "M", listOf("La0/h;", "Z"),
                )
                "Lorg/telegram/messenger/pp;" -> Triple(
                    "Lorg/telegram/messenger/ft;", "M", listOf("La0/h;", "Z"),
                )
                "Le47;" -> Triple(
                    "Lhg7;", "M", listOf("Lh96;", "Z"),
                )
                "Li47;" -> Triple(
                    "Lkg7;", "M", listOf("Lk96;", "Z"),
                )
                "Lorg/telegram/messenger/ko0;" -> Triple(
                    "Lorg/telegram/messenger/f31;", "p1", listOf("Lu/k;", "Z"),
                )
                "Lorg/telegram/messenger/mo0;" -> Triple(
                    "Lorg/telegram/messenger/h31;", "p1", listOf("Lu/k;", "Z"),
                )
                else -> error("Unrecognized current R8 delete dispatcher ${currentR8UpdateMethod.definingClass}")
            }
            val pushInstructions = requireNotNull(pushDeleteMethod.implementation) {
                "PushListenerController remote-message handler has no implementation"
            }.instructions.toList()
            val notificationCallIndexes = pushInstructions.indices.filter { index ->
                val reference = (pushInstructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == notificationCall.first &&
                    reference.name == notificationCall.second &&
                    reference.parameterTypes == notificationCall.third && reference.returnType == "V"
            }
            val messageDeletedNotificationIndex = when (notificationCallIndexes.size) {
                // Telegram/Web 13.4.1 DEX layouts expose two calls. The
                // false-flag call is the delete route; retain the true-flag reaction route.
                2 -> {
                    val falseFlagCalls = notificationCallIndexes.filter { index ->
                        val registers = invokeRegisters(pushInstructions[index]) ?: return@filter false
                        val flagRegister = registers.lastOrNull() ?: return@filter false
                        val previous = pushInstructions.getOrNull(index - 1) ?: return@filter false
                        val constant = previous as? NarrowLiteralInstruction ?: return@filter false
                        val destination = previous as? OneRegisterInstruction ?: return@filter false
                        previous.opcode == Opcode.CONST_4 && destination.registerA == flagRegister &&
                            constant.narrowLiteral == 0
                    }
                    require(falseFlagCalls.size == 1) {
                        "Expected one false-flag delete notification call; found ${falseFlagCalls.size}"
                    }
                    falseFlagCalls.single()
                }
                // Web 13.2.2 build 73039 has a single notification-removal call
                // in lambda$processRemoteMessage$6. Its boolean is materialized as
                // true immediately before invoke; this is the sole `messages`-IDs
                // notification route in this handler. Do not apply the old two-call
                // assumption (which prevented the Web repair from matching).
                1 -> {
                    val index = notificationCallIndexes.single()
                    val registers = invokeRegisters(pushInstructions[index])
                        ?: error("Cannot decode Web push notification call registers")
                    val flagRegister = registers.lastOrNull()
                        ?: error("Web push notification call has no flag register")
                    val previous = pushInstructions.getOrNull(index - 1)
                        ?: error("Web push notification call has no preceding flag constant")
                    val constant = previous as? NarrowLiteralInstruction
                    val destination = previous as? OneRegisterInstruction
                    require(previous.opcode == Opcode.CONST_4 && destination?.registerA == flagRegister &&
                        constant?.narrowLiteral == 1) {
                        "Web push notification call no longer matches the audited single-call shape"
                    }
                    index
                }
                else -> error("Expected one Web or two legacy push notification calls; found ${notificationCallIndexes.size}")
            }
            // The target is invoke-virtual (35c), a three-code-unit instruction. Keep its
            // exact width when suppressing the delete-only callback: collapsing it to a
            // single nop changes the method's code-unit offsets inside Telegram's large
            // push handler and needlessly exercises branch/try-range relocation.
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
            require(remainingDeleteNotificationCalls == notificationCallIndexes.size - 1) {
                "Unexpected notification callback count after Anti-Delete suppression: $remainingDeleteNotificationCalls"
            }
        } else {
            // Historical named Telegram variants retain their independently
            // audited delete worker and storage hook.
            val deleteMessagesByPushMethod =
                DeleteMessagesByPushFingerprint.methodOrNull
                requireNotNull(deleteMessagesByPushMethod) {
                "Failed to match deleteMessagesByPush for legacy Telegram APK"
            }.addInstructions(0, "return-void")

            val markMessagesAsDeletedMethod =
                MarkMessagesAsDeletedFingerprint2.methodOrNull
            requireNotNull(markMessagesAsDeletedMethod) {
                "Failed to match markMessagesAsDeleted(J, ArrayList, Z, Z, I, I)"
            }.addInstructions(
                0,
                """
                    if-nez p4, :morphe_anti_delete_continue_original
                    new-instance v0, Ljava/util/ArrayList;
                    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                    return-object v0
                    :morphe_anti_delete_continue_original
                    nop
                """,
            )

            val deletedMessageUiMatches = deletedMessageUiFingerprint.matchAllOrNull().orEmpty()
            deletedMessageUiMatches.forEach { match ->
                match.instructionMatches.map { it.index }.distinct().sortedDescending().forEach { index ->
                    // Keep the original DEX code-unit width. replaceInstruction is a
                    // single-instruction API; a multiline replacement is truncated to
                    // one NOP and can invalidate offsets/try ranges in older layouts.
                    val widthBytes = requireNotNull(match.method.implementation) {
                        "Deleted-message UI worker has no implementation"
                    }.instructions.elementAt(index).opcode.format.size
                    require(widthBytes > 0 && widthBytes % 2 == 0) {
                        "Invalid DEX instruction byte width $widthBytes at $index"
                    }
                    val width = widthBytes / 2
                    if (width > 1) {
                        match.method.addInstructions(index, List(width - 1) { "nop" }.joinToString("\n"))
                    }
                    match.method.replaceInstruction(index + width - 1, "nop")
                }
            }

            val removeDeletedMessagesMethod =
                NotificationsControllerRemoveDeletedMessagesFingerprint.methodOrNull
            removeDeletedMessagesMethod?.addInstructions(0, "return-void")
        }

        // Secret-chat remote deletes bypass MessagesController's cloud update-array path.
        // SecretChatHelper first reads pendingEncMessagesToDelete (random IDs), then posts
        // the work which removes those messages. Clearing that exact list immediately after
        // the read suppresses only the peer's incoming delete action; local deletes and the
        // secret-chat self-destruct timer remain on Telegram's original paths.
        //
        // Adapted from SysAdminDoc/HushTelegram's audited 13.4.4 hook
        // (commit ba3635e3194e0e6a794a704884de76b1d05adaf7), simplified for this
        // patch's always-on Anti-Delete semantics: no random-ID database lookup is needed
        // because this patch retains every peer-originated delete rather than selectively
        // deciding which messages to keep.
        val secretDeleteQueueMethods = listOf(
            Telegram1344SecretChatDeleteQueueAndroidFingerprint,
            Telegram1344SecretChatDeleteQueueWebFingerprint,
        ).mapNotNull { it.methodOrNull }
        require(secretDeleteQueueMethods.size <= 1) {
            "Multiple Telegram 13.4.4 SecretChatHelper delete queues matched; refusing an ambiguous Anti-Delete hook"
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
