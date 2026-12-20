package dev.filmcraft.patches.spotify

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val AUTH_BRIDGE = "Ldev/filmcraft/extension/spotify/auth/SpotifyAuthBridge;"
private const val PREFS_CREDS_STORAGE = "Lcom/spotify/connectivity/connectivitysdkcredentialsstorage/PrefsCredentialsStorage;"
private const val NATIVE_CREDS_STORAGE = "Lcom/spotify/connectivity/auth/NativeCredentialsStorage;"
private const val APP_SCOPE_CONFIG = "Lcom/spotify/connectivity/ApplicationScopeConfiguration;"
private const val LOGIN_ACTIVITY = "Lcom/spotify/login/loginflowimpl/LoginActivity;"

/**
 * Installs two structural hooks enabling non-root browser OAuth 2.0 (PKCE) login:
 * 1. Captures Spotify's NativeCredentialsStorage and deviceId immediately after
 *    PrefsCredentialsStorage.create(Prefs, String).
 * 2. Adds an unobtrusive "Sign in with Browser" button on LoginActivity right after
 *    setContentView(int).
 */
internal fun BytecodePatchContext.hookBrowserAuth() {
    hookCredentialsStorageCapture()
    hookAuthTriggerService()
    hookLoginActivityButton()
}

private fun BytecodePatchContext.hookCredentialsStorageCapture() {
    val matches = mutableListOf<Pair<ClassDef, String>>()
    classDefForEach { cls ->
        for (method in cls.methods) {
            val impl = method.implementation ?: continue
            val hasCreate = impl.instructions.any { ins ->
                ins.opcode == Opcode.INVOKE_STATIC &&
                    (ins as? ReferenceInstruction)?.reference?.let { it is MethodReference &&
                        it.definingClass == PREFS_CREDS_STORAGE &&
                        it.name == "create" &&
                        it.returnType == NATIVE_CREDS_STORAGE
                    } == true
            }
            if (hasCreate) {
                matches += cls to method.name
            }
        }
    }

    val (owner, methodName) = matches.singleOrNull()
        ?: throw PatchException(
            "Expected exactly one PrefsCredentialsStorage.create call site, found ${matches.size}: " +
                matches.joinToString { "${it.first.type}->${it.second}" },
        )

    val method = mutableClassDefBy(owner).methods.single { it.name == methodName }
    val ins = method.implementation!!.instructions.toList()
    val createIdx = ins.indices.singleOrNull { idx ->
        val x = ins[idx]
        x.opcode == Opcode.INVOKE_STATIC &&
            (x as? ReferenceInstruction)?.reference?.let {
                it is MethodReference &&
                    it.definingClass == PREFS_CREDS_STORAGE &&
                    it.name == "create" &&
                    it.returnType == NATIVE_CREDS_STORAGE
            } == true
    } ?: throw PatchException("PrefsCredentialsStorage.create not unique inside ${owner.type}->$methodName")

    val moveStorage = ins.getOrNull(createIdx + 1)
    if (moveStorage?.opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("Expected move-result-object after PrefsCredentialsStorage.create in ${owner.type}->$methodName")
    }
    val storageReg = (moveStorage as OneRegisterInstruction).registerA

    val createCall = ins[createIdx] as FiveRegisterInstruction
    if (createCall.registerCount != 2) {
        throw PatchException("Unexpected arity (${createCall.registerCount}) for PrefsCredentialsStorage.create")
    }
    val deviceIdReg = createCall.registerD

    // Confirm the deviceId register comes from ApplicationScopeConfiguration.getDeviceId().
    val precedingDeviceIdCall = (maxOf(0, createIdx - 8) until createIdx).any { idx ->
        val ref = (ins[idx] as? ReferenceInstruction)?.reference as? MethodReference
        ins[idx].opcode == Opcode.INVOKE_VIRTUAL &&
            ref?.definingClass == APP_SCOPE_CONFIG &&
            ref.name == "getDeviceId" &&
            ref.returnType == "Ljava/lang/String;" &&
            (ins.getOrNull(idx + 1) as? OneRegisterInstruction)?.registerA == deviceIdReg
    }
    if (!precedingDeviceIdCall) {
        throw PatchException("Could not confirm deviceId register v$deviceIdReg before PrefsCredentialsStorage.create")
    }

    if (storageReg > 15 || deviceIdReg > 15) {
        throw PatchException("Unexpected high registers for captureStorage: storage=v$storageReg, deviceId=v$deviceIdReg")
    }

    method.addInstructions(
        createIdx + 2,
        "invoke-static {v$storageReg, v$deviceIdReg}, $AUTH_BRIDGE->captureStorage(Ljava/lang/Object;Ljava/lang/String;)V",
    )
}

private fun BytecodePatchContext.hookAuthTriggerService() {
    val storedUserInfo = "Lcom/spotify/connectivity/auth/storage/esperanto/proto/EsStoredUserInfo\$StoredUserInfo;"
    val matches = mutableListOf<ClassDef>()
    classDefForEach { cls ->
        val hasStoreUserCall = cls.methods.any { method ->
            method.implementation?.instructions?.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref?.parameterTypes == listOf(storedUserInfo) &&
                    ref.returnType == "Lio/reactivex/rxjava3/core/Single;"
            } == true
        }
        val hasAuthBehaviorSubject = cls.fields.any { f ->
            f.type == "Lio/reactivex/rxjava3/subjects/BehaviorSubject;"
        }
        if (hasStoreUserCall && hasAuthBehaviorSubject) {
            matches += cls
        }
    }
    val owner = mutableClassDefBy(
        matches.singleOrNull()
            ?: throw PatchException(
                "Expected exactly one AuthTriggerService class, found ${matches.size}: " +
                    matches.joinToString { it.type },
            ),
    )
    val ctor = owner.methods.singleOrNull { it.name == "<init>" }
        ?: throw PatchException("Missing <init> on AuthTriggerService ${owner.type}")
    val ins = ctor.implementation?.instructions?.toList()
        ?: throw PatchException("${owner.type}-><init> has no implementation")
    val retIdx = ins.indices.singleOrNull { ins[it].opcode == Opcode.RETURN_VOID }
        ?: throw PatchException("Unexpected <init> shape in ${owner.type}")

    ctor.addInstructions(
        retIdx,
        "invoke-static/range {p0 .. p0}, $AUTH_BRIDGE->captureAuthService(Ljava/lang/Object;)V",
    )

    val emit = owner.methods.singleOrNull {
        it.name == "b" && it.parameterTypes.size == 1 && it.returnType == "V"
    }
    if (emit != null) {
        emit.addInstructions(
            0,
            "invoke-static/range {p1 .. p1}, $AUTH_BRIDGE->logAuthEvent(Ljava/lang/Object;)V",
        )
    }
}

private fun BytecodePatchContext.hookLoginActivityButton() {
    val cls = mutableClassDefBy(LOGIN_ACTIVITY)
    val onCreate = cls.methods.singleOrNull {
        it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;") && it.returnType == "V"
    } ?: throw PatchException("Missing $LOGIN_ACTIVITY->onCreate(Bundle)")

    val impl = onCreate.implementation ?: throw PatchException("$LOGIN_ACTIVITY->onCreate has no implementation")
    val ins = impl.instructions.toList()
    val setContentIdx = ins.indices.singleOrNull { idx ->
        val x = ins[idx]
        val ref = (x as? ReferenceInstruction)?.reference as? MethodReference
        x.opcode == Opcode.INVOKE_VIRTUAL &&
            ref?.name == "setContentView" &&
            ref.parameterTypes == listOf("I") &&
            ref.returnType == "V"
    } ?: throw PatchException("Could not uniquely find setContentView(int) in $LOGIN_ACTIVITY->onCreate")

    val thisReg = (ins[setContentIdx] as FiveRegisterInstruction).registerC
    if (thisReg > 15) {
        throw PatchException("Unexpected high register v$thisReg for LoginActivity this")
    }

    onCreate.addInstructions(
        setContentIdx + 1,
        "invoke-static {v$thisReg}, $AUTH_BRIDGE->attachLoginButton(Landroid/app/Activity;)V",
    )
}
