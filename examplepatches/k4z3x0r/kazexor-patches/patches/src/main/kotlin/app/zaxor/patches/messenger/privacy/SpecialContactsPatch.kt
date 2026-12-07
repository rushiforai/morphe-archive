// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/SpecialContactsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Passive presence & typing observer for Special Contacts (0 outbound traffic)

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.PRIVACY_CONTACTS_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PRESENCE_ITEM = "Lcom/facebook/presence/model/PresenceItem;"
private const val USER_KEY = "Lcom/facebook/user/model/UserKey;"

@Suppress("unused")
val specialContactsPatch = bytecodePatch(
    name = "Special contacts tracker",
    description = "Passively tracks online/offline status and typing events for your chosen VIP contacts (0 extra network requests) and lets them break through Quiet Mode. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SPECIAL_CONTACTS)
        var hooked = 0

        // 1) PresenceItem.<init>(UserKey, ...)V
        classDefByOrNull(PRESENCE_ITEM)?.let { cls ->
            val ctor = cls.methods.firstOrNull {
                it.name == "<init>" && it.implementation != null &&
                    it.parameterTypes.firstOrNull()?.toString() == USER_KEY &&
                    it.parameterTypes.size >= 6
            }
            if (ctor != null) {
                val m = mutableClassDefBy(cls).methods.first { it.hookId() == ctor.hookId() }
                val code = m.implementation!!.instructions.toList()
                for (retIdx in code.indices.filter { code[it].opcode == Opcode.RETURN_VOID }.sortedDescending()) {
                    m.addInstruction(
                        retIdx,
                        "invoke-static/range {p0 .. p0}, $PRIVACY_CONTACTS_CLASS->onPresenceItemCreated(Ljava/lang/Object;)V",
                    )
                    hooked++
                }
            }
        }

        // 2) DefaultPresenceManager & PresenceManagerV2 typing broadcast handlers: static (Intent, Self)V
        val typingTargets = LinkedHashSet<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.type.contains("PresenceManager")) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V") continue
                if (m.parameterTypes.map { it.toString() } != listOf("Landroid/content/Intent;", cls.type)) continue
                val hasIntExtra = impl.instructions.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroid/content/Intent;" && it.name == "getIntExtra"
                    } == true
                }
                val castsUserKey = impl.instructions.any { ins ->
                    ins.opcode == Opcode.CHECK_CAST &&
                        ((ins as ReferenceInstruction).reference as? TypeReference)?.type == USER_KEY
                }
                if (hasIntExtra && castsUserKey) {
                    typingTargets.add(cls.type to m.hookId())
                }
            }
        }
        for ((clsType, methodId) in typingTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            m.addInstruction(
                0,
                "invoke-static/range {p0 .. p0}, $PRIVACY_CONTACTS_CLASS->onTypingBroadcast(Landroid/content/Intent;)V",
            )
            hooked++
        }

        if (hooked == 0) {
            throw PatchException("Messenger specialContacts: Could not hook PresenceItem or PresenceManager typing handlers")
        }
    }
}
