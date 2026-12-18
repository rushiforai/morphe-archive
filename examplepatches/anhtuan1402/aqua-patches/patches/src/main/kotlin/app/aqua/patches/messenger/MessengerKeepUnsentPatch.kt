package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

@Suppress("unused")
val messengerKeepUnsentPatch = patch(
    name = "Keep unsent messages",
    description = "Keeps messages on screen after someone unsends them, marked [unsent]. " +
        "In E2EE chats it preserves text already shown in the chat or a notification " +
        "(starts off; toggleable in Aqua Settings).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        val classes = mutableListOf<com.android.tools.smali.dexlib2.iface.ClassDef>()
        classDefForEach { classes.add(it) }
        val stringTables = redexStringTables(classes)
        val getters = resolveUnsentMessageGetters(classes)
            ?: throw PatchException("Keep unsent messages: could not resolve message row CQL getters")

        val revokeHandlers = classes.asSequence()
            .flatMap { it.methods }
            .filter { it.isKeepUnsentHandler(stringTables) }
            .toList()
        if (revokeHandlers.isEmpty()) {
            throw PatchException("Keep unsent messages: ACTION_REVOKE_MESSAGE handler not found")
        }

        val textGetters = mutableListOf<Pair<String, String>>()
        val isUnsentGetters = mutableListOf<Pair<String, String>>()
        for (cls in classes) {
            if (!(cls.isRowWrapper() || cls.isCqlRowWrapper(getters)) || !cls.hasMessageIdGetter(getters)) continue
            for (method in cls.methods) {
                val params = method.parameterTypes.map { it.toString() }
                if (method.name == getters.text && method.returnType == "Ljava/lang/String;" && params == listOf("I")) {
                    textGetters.add(cls.type to method.name)
                } else if (method.name == getters.isUnsent && method.returnType == "Z" && params == listOf("I")) {
                    isUnsentGetters.add(cls.type to method.name)
                }
            }
        }
        if (textGetters.isEmpty() || isUnsentGetters.isEmpty()) {
            throw PatchException("Keep unsent messages: message row wrappers not found")
        }

        val recaller = classes.asSequence()
            .flatMap { it.methods }
            .filter { it.isUnsentRecall() }
            .singleOrNull()
            ?: throw PatchException("Keep unsent messages: NotificationRecaller method not found")

        val clearMethod = findUnsentClearMethod(classes)
            ?: throw PatchException("Keep unsent messages: UnsendMessage clear method not found")

        // Validate & build CQL row helpers before mutating any methods.
        val cqlRowClasses = mutableListOf<String>()
        for ((clsType, methodName) in textGetters) {
            val m = mutableClassDefBy(clsType).methods.first {
                it.name == methodName && it.returnType == "Ljava/lang/String;" && it.parameterTypes == listOf("I")
            }
            if (m.validateUnsentIndicator(getters) && clsType !in cqlRowClasses) {
                cqlRowClasses.add(clsType)
            }
        }
        val rowHelpers = cqlRowClasses.map { clsType ->
            val cls = mutableClassDefBy(clsType)
            cls.checkUnsentRowHelper(getters)
            cls to buildUnsentRowHelper(clsType, getters)
        }

        // Apply bytecode hooks.
        for (handler in revokeHandlers) {
            mutableClassDefBy(handler.definingClass).methods.first {
                it.name == handler.name &&
                    it.returnType == handler.returnType &&
                    it.parameterTypes == handler.parameterTypes
            }.injectKeepUnsentHandler()
        }

        for ((clsType, methodName) in textGetters) {
            mutableClassDefBy(clsType).methods.first {
                it.name == methodName && it.returnType == "Ljava/lang/String;" && it.parameterTypes == listOf("I")
            }.injectUnsentIndicator(getters)
        }
        for ((cls, helper) in rowHelpers) {
            cls.addUnsentRowHelper(helper)
        }

        for ((clsType, methodName) in isUnsentGetters) {
            mutableClassDefBy(clsType).methods.first {
                it.name == methodName && it.returnType == "Z" && it.parameterTypes == listOf("I")
            }.injectDeltaUnsent(getters)
        }

        mutableClassDefBy(recaller.definingClass).methods.first {
            it.name == recaller.name &&
                it.returnType == recaller.returnType &&
                it.parameterTypes == recaller.parameterTypes
        }.injectUnsentRecall()

        mutableClassDefBy(clearMethod.definingClass).methods.first {
            it.name == clearMethod.name &&
                it.returnType == clearMethod.returnType &&
                it.parameterTypes == clearMethod.parameterTypes
        }.injectUnsentClear()

        ensureMessengerEnvInit()
        attachMessengerSettings("attachKeepUnsent")
    }
}
