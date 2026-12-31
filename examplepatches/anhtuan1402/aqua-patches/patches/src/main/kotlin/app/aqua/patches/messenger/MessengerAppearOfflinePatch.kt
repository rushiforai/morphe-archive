package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PRESENCE_MANAGER = "Lcom/facebook/presence/DefaultPresenceManager;"
private const val FB_SHARED_PREFERENCES = "Lcom/facebook/prefs/shared/FbSharedPreferences;"
private const val REPORT_USER_STATUS = "UnifiedPresenceMailboxImpl.reportUserStatus"
private const val FOREGROUND_AVAILABILITY = "make_user_available_when_in_foreground"
private const val CLIENT_SETTINGS_TOPIC = "/set_client_settings"
private const val JSON_PUT_BOOLEAN = "Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;"
private const val UPDATE_APP_STATE = "updateAppState"
private const val MSYS_PRESENCE_UPDATE =
    "messaging.presence.msyswritepath.msyspresenceupdate.MsysPresenceUpdateImplementation"
private const val PRESENCE_WRITE_REQUEST = "Lcom/facebook/presence/model/upi/PresenceWriteRequest;"
private const val PRESENCE_STATUS = "Lcom/facebook/presence/model/upi/PresenceStatus;"
private val PRESENCE_WRITE_PARAMETERS = listOf(
    "Lcom/facebook/presence/model/upi/AppState;",
    "Lcom/facebook/presence/model/upi/PresencePollingMode;",
    PRESENCE_STATUS,
    "Lcom/facebook/presence/model/upi/PresenceWriteRequestType;",
    "Ljava/lang/Long;",
    "Ljava/lang/String;",
)

private const val AVAILABLE_CALL = "$MESSENGER_PRIVACY->availableToOthers(Z)Z"
private const val PRESENCE_STATUS_CALL = "$MESSENGER_PRIVACY->presenceToOthers(Ljava/lang/Object;)Ljava/lang/Object;"

private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference

private fun Method.stringSet(): Set<String> =
    implementation?.instructions?.asSequence()
        ?.mapNotNull { (it.ref() as? StringReference)?.string }
        ?.toSet()
        .orEmpty()

private fun Method.isSelfStatusReport(): Boolean =
    definingClass == PRESENCE_MANAGER &&
        returnType == "V" &&
        implementation != null &&
        !AccessFlags.STATIC.isSet(accessFlags) &&
        parameterTypes.map { it.toString() } == listOf("Z") &&
        REPORT_USER_STATUS in stringSet()

private fun Method.isAppStateReport(): Boolean =
    returnType == "V" &&
        implementation != null &&
        !AccessFlags.STATIC.isSet(accessFlags) &&
        parameterTypes.map { it.toString() } == listOf("Z") &&
        stringSet().containsAll(setOf(UPDATE_APP_STATE, MSYS_PRESENCE_UPDATE))

private fun Method.isPresenceWrite(): Boolean =
    definingClass == PRESENCE_WRITE_REQUEST &&
        name == "<init>" &&
        implementation != null &&
        parameterTypes.map { it.toString() } == PRESENCE_WRITE_PARAMETERS

private fun Method.isAvailabilitySetting(): Boolean =
    returnType == "V" &&
        implementation != null &&
        !AccessFlags.STATIC.isSet(accessFlags) &&
        parameterTypes.size == 2 &&
        parameterTypes[0].toString() == FB_SHARED_PREFERENCES &&
        stringSet().containsAll(setOf(FOREGROUND_AVAILABILITY, CLIENT_SETTINGS_TOPIC))

private fun Method.paramReg(index: Int): Int {
    val words = parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return implementation!!.registerCount - words + index
}

private fun Method.availabilityPut(): Pair<Int, Int> {
    val code = implementation!!.instructions.toList()
    val flags = code.indices.filter { (code[it].ref() as? StringReference)?.string == FOREGROUND_AVAILABILITY }
    if (flags.size != 1) {
        throw PatchException("Appear offline: expected 1 availability flag in $definingClass->$name, found ${flags.size}")
    }
    val put = flags.single() + 1
    val call = code.getOrNull(put)
    if (call?.opcode != Opcode.INVOKE_VIRTUAL || call.ref()?.toString() != JSON_PUT_BOOLEAN) {
        throw PatchException("Appear offline: flag not written straight to JSON in $definingClass->$name")
    }
    val args = call as? FiveRegisterInstruction
        ?: throw PatchException("Appear offline: unexpected JSON put in $definingClass->$name")
    if (args.registerCount != 3 || put in jumpTargets()) {
        throw PatchException("Appear offline: unsafe JSON put site in $definingClass->$name")
    }
    return put to args.registerE
}

@Suppress("unused")
val messengerAppearOfflinePatch = patch(
    name = "Appear offline",
    description = "Stops Messenger from reporting your active status while keeping others' active dots visible " +
        "(starts off; toggleable in Aqua Settings).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        val classes = mutableListOf<ClassDef>()
        classDefForEach { classes.add(it) }

        val targets = mutableListOf<Method>()
        for (cls in classes) {
            if (cls.type.startsWith("Lapp/aqua/")) continue
            for (method in cls.methods) {
                if (method.isSelfStatusReport() ||
                    method.isAppStateReport() ||
                    method.isPresenceWrite() ||
                    method.isAvailabilitySetting()
                ) {
                    targets.add(method)
                }
            }
        }
        if (targets.isEmpty()) {
            throw PatchException("Appear offline: no availability reporting methods found")
        }

        for (target in targets) {
            val mutable = mutableClassDefBy(target.definingClass).methods.first {
                it.name == target.name &&
                    it.returnType == target.returnType &&
                    it.parameterTypes == target.parameterTypes
            }
            when {
                mutable.isPresenceWrite() -> {
                    val reg = mutable.paramReg(3)
                    if (reg > 255) throw PatchException("Appear offline: status register v$reg out of range")
                    mutable.addInstructions(
                        0,
                        """
                            invoke-static/range {v$reg .. v$reg}, $PRESENCE_STATUS_CALL
                            move-result-object v$reg
                            check-cast v$reg, $PRESENCE_STATUS
                        """.trimIndent(),
                    )
                }
                mutable.isSelfStatusReport() || mutable.isAppStateReport() -> {
                    val reg = mutable.paramReg(1)
                    if (reg > 255) throw PatchException("Appear offline: status register v$reg out of range")
                    mutable.addInstructions(
                        0,
                        """
                            invoke-static/range {v$reg .. v$reg}, $AVAILABLE_CALL
                            move-result v$reg
                        """.trimIndent(),
                    )
                }
                else -> {
                    val (putIdx, reg) = mutable.availabilityPut()
                    mutable.addInstructions(
                        putIdx,
                        """
                            invoke-static/range {v$reg .. v$reg}, $AVAILABLE_CALL
                            move-result v$reg
                        """.trimIndent(),
                    )
                }
            }
        }

        ensureMessengerEnvInit()
        attachMessengerSettings("attachAppearOffline")
    }
}
