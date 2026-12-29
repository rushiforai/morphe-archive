package app.vibegram.patches.chats

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.vibegram.patches.settings.vibeGramSettingsPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import org.w3c.dom.Element

/**
 * Records message text snapshots on new/edited updates and chat rendering,
 * marking messages with saved edit history using a native-themed ✎ icon.
 * Default toggle state is OFF (false). Secret Chats (negative message IDs) stay unaffected.
 *
 * Verified against Telegram Android org.telegram.messenger 13.4.6 (build 74211):
 * - Lx87;->Y3(ArrayList, ArrayList, ArrayList, Z, I)Z (MessagesController.processUpdateArray)
 * - Lnb7;->m1(ArrayList, Z, Z, I, Z, I, J)V (MessagesStorage.putMessagesInternal — covers push/sync/getDifference)
 * - Lf92;->X2(Ls07;)V (ChatMessageCell.measureTime)
 * - Lvr1;->I6(Ls07;, icons, items, options)V (ChatActivity.fillMessageMenu)
 * - Lvr1;->Ta(I)V (ChatActivity.processSelectedOption)
 */
@Suppress("unused")
val editHistoryPatch = patch(
    name = "Edit History",
    description = "Optionally save local edit history for messages in non-secret chats and browse previous versions.",
    default = true
) {
    compatibleWith(
        Compatibility(
            name = "Telegram Android",
            packageName = "org.telegram.messenger",
            targets = listOf(AppTarget(version = "13.4.6"))
        )
    )

    dependsOn(vibeGramSettingsPatch)

    execute {
        val appCreateMatch = editHistoryAppOnCreateFingerprint.matchAll(1..1).single()
        val initIndex = appCreateMatch.instructionMatches.first().index + 1
        appCreateMatch.method.addInstructions(
            initIndex,
            """
                invoke-static {p0}, LVibeGramEditHistory;->init(Landroid/content/Context;)V
            """
        )

        val processUpdatesMatch = editProcessUpdateArrayFingerprint.matchAll(1..1).single()
        processUpdatesMatch.method.addInstructions(
            0,
            """
                move-object/from16 v0, p1
                invoke-static {v0}, LVibeGramEditHistory;->observeUpdates(Ljava/util/ArrayList;)V
            """
        )

        // Hook MessagesStorage.putMessagesInternal so messages arriving via background
        // push wake-ups, getDifference, or getChannelDifference are also snapshotted.
        val putMessagesMatch = editPutMessagesFingerprint.matchAll(1..1).single()
        putMessagesMatch.method.addInstructions(
            0,
            """
                move-object/from16 v0, p1
                invoke-static {v0}, LVibeGramEditHistory;->observeMessages(Ljava/util/ArrayList;)V
            """
        )

        val measureTimeMatch = editMeasureTimeFingerprint.matchAll(1..1).single()
        val returnIndices = measureTimeMatch.method.implementation!!.instructions
            .mapIndexedNotNull { index, insn ->
                if (insn.opcode == Opcode.RETURN_VOID) index else null
            }
            .sortedDescending()
        check(returnIndices.isNotEmpty()) { "No return-void found in Lf92;->X2(Ls07;)V" }
        for (retIdx in returnIndices) {
            measureTimeMatch.method.addInstructions(
                retIdx,
                """
                    move-object/from16 v0, p0
                    move-object/from16 v1, p1
                    invoke-static {v0, v1}, LVibeGramEditHistory;->onMeasureTime(Ljava/lang/Object;Ljava/lang/Object;)V
                """
            )
        }

        val createMenuMatch = createMenuCallFingerprint.matchAll(1..1).single()
        val callMatch = createMenuMatch.instructionMatches.first()
        val callInsn = callMatch.instruction as FiveRegisterInstruction
        val chatReg = callInsn.registerC
        val msgReg = callInsn.registerD
        val iconsReg = callInsn.registerE
        val itemsReg = callInsn.registerF
        val optionsReg = callInsn.registerG
        createMenuMatch.method.addInstructions(
            callMatch.index + 1,
            """
                invoke-static {v$chatReg, v$msgReg, v$itemsReg, v$optionsReg, v$iconsReg}, LVibeGramEditHistory;->addMessageMenuOption(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/ArrayList;Ljava/util/ArrayList;Ljava/util/ArrayList;)V
            """
        )

        val processOptionMatch = processSelectedOptionFingerprint.matchAll(1..1).single()
        processOptionMatch.method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                move/from16 v1, p1
                invoke-static {v0, v1}, LVibeGramEditHistory;->handleSelectedOption(Ljava/lang/Object;I)Z
                move-result v0
                if-eqz v0, :vg_eh_default_option
                return-void
                :vg_eh_default_option
            """
        )

        // Allow the optional "Background mode" action and optional keep-alive foreground
        // service in VibeGram Settings to keep the process alive for edit history capture.
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val permissions = listOf(
                "android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS",
                "android.permission.FOREGROUND_SERVICE",
                "android.permission.FOREGROUND_SERVICE_SPECIAL_USE"
            )
            val existingPerms = doc.getElementsByTagName("uses-permission")
            val presentPerms = mutableSetOf<String>()
            for (i in 0 until existingPerms.length) {
                val node = existingPerms.item(i) as? Element ?: continue
                presentPerms.add(node.getAttribute("android:name"))
            }
            for (perm in permissions) {
                if (perm !in presentPerms) {
                    val el = doc.createElement("uses-permission")
                    el.setAttribute("android:name", perm)
                    manifest.appendChild(el)
                }
            }

            val apps = doc.getElementsByTagName("application")
            val appEl = if (apps.length > 0) apps.item(0) as? Element else null
            if (appEl != null) {
                val serviceName = "VibeGramKeepAliveService"
                val services = appEl.getElementsByTagName("service")
                var hasService = false
                for (i in 0 until services.length) {
                    val s = services.item(i) as? Element ?: continue
                    if (s.getAttribute("android:name") == serviceName) {
                        hasService = true
                        break
                    }
                }
                if (!hasService) {
                    val svc = doc.createElement("service")
                    svc.setAttribute("android:name", serviceName)
                    svc.setAttribute("android:exported", "false")
                    svc.setAttribute("android:foregroundServiceType", "specialUse")
                    val prop = doc.createElement("property")
                    prop.setAttribute("android:name", "android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE")
                    prop.setAttribute(
                        "android:value",
                        "Optional user-enabled background service for local edit history capture"
                    )
                    svc.appendChild(prop)
                    appEl.appendChild(svc)
                }
            }
        }
    }
}

private val editHistoryAppOnCreateFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/app/Application;",
            name = "onCreate",
            parameters = emptyList(),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lorg/telegram/messenger/a;" &&
            method.name == "onCreate" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V"
    }
)

private val editProcessUpdateArrayFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lorg/telegram/tgnet/tl/TL_update\$TL_updateEditMessage;",
            name = "message",
            type = "Lorg/telegram/tgnet/TLRPC\$Message;"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lx87;" &&
            method.name == "Y3" &&
            method.parameterTypes.size == 5 &&
            method.returnType == "Z"
    }
)

private val editPutMessagesFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lnb7;",
            name = "h1",
            parameters = listOf("Ljava/util/ArrayList;", "Z"),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lnb7;" &&
            method.name == "m1" &&
            method.parameterTypes.map { it.toString() } == listOf(
                "Ljava/util/ArrayList;",
                "Z",
                "Z",
                "I",
                "Z",
                "I",
                "J"
            ) &&
            method.returnType == "V"
    }
)

private val editMeasureTimeFingerprint = Fingerprint(
    filters = listOf(
        string("ImportedMessage"),
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "Lf92;",
            name = "T9",
            type = "Ljava/lang/CharSequence;"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lf92;" &&
            method.name == "X2" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "Ls07;" &&
            method.returnType == "V"
    }
)

private val createMenuCallFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lvr1;",
            name = "I6",
            parameters = listOf(
                "Ls07;",
                "Ljava/util/ArrayList;",
                "Ljava/util/ArrayList;",
                "Ljava/util/ArrayList;"
            ),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lvr1;" &&
            method.name == "Y5" &&
            method.parameterTypes.size == 8 &&
            method.returnType == "Z"
    }
)

private val processSelectedOptionFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lvr1;",
            name = "v5",
            type = "Ls07;"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lvr1;" &&
            method.name == "Ta" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "I" &&
            method.returnType == "V"
    }
)
