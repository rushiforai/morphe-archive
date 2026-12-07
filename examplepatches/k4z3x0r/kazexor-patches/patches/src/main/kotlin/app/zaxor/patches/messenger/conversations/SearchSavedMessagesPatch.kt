// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/SearchSavedMessagesPatch.kt
// Kotlin / Morphe Patcher 2.7 / Offline local SQLite message search in isolated ':zaxorsearch' process

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.INBOX_CHAT_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.LOCAL_SEARCH_ACTIVITY_NAME
import app.zaxor.patches.messenger.shared.MessengerConstants.THREAD_SUMMARY_TYPE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureManifestActivity
import app.zaxor.patches.messenger.shared.ensureMsysChatViewCreatedHooked
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags

@Suppress("unused")
val searchSavedMessagesPatch = patch(
    name = "Search saved messages offline",
    description = "Adds an offline full-text SQLite message search screen running in an isolated ':zaxorsearch' process (zero POSIX lock interference) to search locally cached chat history. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SEARCH_SAVED_MESSAGES)
        if (!ensureMsysChatViewCreatedHooked()) {
            throw PatchException("Messenger searchSavedMessages: Could not hook MsysThreadViewFragment.onViewCreated")
        }

        // Hook chat search query handler (ThreadSummary, String)V and attach local search button on search fragment
        var searchQueryHooked = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val isSearchFrag = cls.methods.any { "message_search_thread_message_list_fragment" in it.stringConstants() }
            for (m in cls.methods) {
                if (m.implementation == null) continue
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes.map { it.toString() } == listOf(THREAD_SUMMARY_TYPE, "Ljava/lang/String;") &&
                    cls.methods.any { it.name == "onViewCreated" }
                ) {
                    val mut = mutableClassDefBy(cls).methods.first { it.hookId() == m.hookId() }
                    mut.addInstruction(
                        0,
                        "invoke-static/range {p1 .. p2}, $INBOX_CHAT_CLASS->onChatSearchQuery(Ljava/lang/Object;Ljava/lang/String;)V",
                    )
                    searchQueryHooked++
                } else if (isSearchFrag &&
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name == "onViewCreated" &&
                    m.parameterTypes.firstOrNull()?.toString() == "Landroid/view/View;"
                ) {
                    val mut = mutableClassDefBy(cls).methods.first { it.hookId() == m.hookId() }
                    mut.addInstruction(
                        0,
                        "invoke-static/range {p1 .. p1}, $INBOX_CHAT_CLASS->attachLocalSearchButton(Landroid/view/View;)V",
                    )
                    searchQueryHooked++
                }
            }
        }

        // Declare isolated :zaxorsearch Activity in AndroidManifest.xml (non-exported)
        document("AndroidManifest.xml").use { doc ->
            doc.ensureManifestActivity(
                name = LOCAL_SEARCH_ACTIVITY_NAME,
                exported = false,
                attrs = mapOf(
                    "android:process" to ":zaxorsearch",
                    "android:theme" to "@android:style/Theme.DeviceDefault.NoActionBar",
                ),
            )
        }
    }
}
