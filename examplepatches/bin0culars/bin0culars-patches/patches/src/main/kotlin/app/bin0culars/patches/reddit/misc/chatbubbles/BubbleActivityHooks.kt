package app.bin0culars.patches.reddit.misc.chatbubbles

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/ChatBubblesPatch;"
private const val DEEP_LINK_MODULE_TYPE = "Lcom/reddit/matrix/deeplink/MatrixDeepLinkModule;"
private const val MAIN_ACTIVITY_NAME = "com.reddit.launch.main.MainActivity"
private const val MAIN_ACTIVITY_TYPE = "Lcom/reddit/launch/main/MainActivity;"
private const val BUBBLE_ACTIVITY_NAME = "app.bin0culars.extension.reddit.ChatBubbleActivity"
private const val BUBBLE_ACTIVITY_TYPE = "Lapp/bin0culars/extension/reddit/ChatBubbleActivity;"
private const val CHAT_SCREEN_TYPE = "Lcom/reddit/matrix/feature/chat/ChatScreen;"

private fun unfinalizeMainActivity() {
    val mainActivityDef = classDefByOrNull(MAIN_ACTIVITY_TYPE)
        ?: throw PatchException("Could not find $MAIN_ACTIVITY_TYPE")
    val hasNoArgCtor = mainActivityDef.methods.any { method ->
        method.name == "<init>" &&
            method.returnType == "V" &&
            method.parameterTypes.isEmpty()
    }
    if (!hasNoArgCtor) {
        throw PatchException("Could not find <init>()V on $MAIN_ACTIVITY_TYPE")
    }
    val mainActivity = mutableClassDefBy(mainActivityDef)
    mainActivity.setAccessFlags(mainActivity.accessFlags and AccessFlags.FINAL.value.inv())
}

private fun replaceActivitySuperInit(initMethod: MutableMethod) {
    val superInitIndex = initMethod.instructions.indexOfFirst { inst ->
        val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
        inst.opcode == Opcode.INVOKE_DIRECT &&
            ref?.definingClass == "Landroid/app/Activity;" &&
            ref.name == "<init>" &&
            ref.returnType == "V" &&
            ref.parameterTypes.isEmpty()
    }
    if (superInitIndex == -1) {
        throw PatchException("Could not find Activity.<init>()V call in $BUBBLE_ACTIVITY_TYPE.<init>")
    }
    initMethod.replaceInstruction(
        superInitIndex,
        "invoke-direct { p0 }, $MAIN_ACTIVITY_TYPE-><init>()V",
    )
}

internal fun retargetBubbleActivity() {
    unfinalizeMainActivity()

    val bubbleActivityDef = classDefByOrNull(BUBBLE_ACTIVITY_TYPE)
        ?: throw PatchException("Could not find $BUBBLE_ACTIVITY_TYPE")
    val bubbleActivity = mutableClassDefBy(bubbleActivityDef)
    bubbleActivity.setSuperClass(MAIN_ACTIVITY_TYPE)

    val initMethod = bubbleActivity.methods.firstOrNull { method ->
        method.name == "<init>" &&
            method.returnType == "V" &&
            method.parameterTypes.isEmpty()
    } ?: throw PatchException("Could not find <init>()V on $BUBBLE_ACTIVITY_TYPE")
    replaceActivitySuperInit(initMethod)
}

internal fun addBubbleActivity() {
    resourceXml("AndroidManifest.xml").use { manifest ->
        val application = manifest.root.children.firstOrNull { it.tag == "application" }
            ?: throw PatchException("Could not find application element in AndroidManifest.xml")
        val mainActivity = application.children.firstOrNull {
            it.tag == "activity" && it.attribute("android:name") == MAIN_ACTIVITY_NAME
        } ?: throw PatchException("Could not find $MAIN_ACTIVITY_NAME element in AndroidManifest.xml")

        application.appendChild("activity") {
            setAttribute("android:name", BUBBLE_ACTIVITY_NAME)
            setAttribute("android:exported", "false")
            setAttribute("android:resizeableActivity", "true")
            setAttribute("android:allowEmbedded", "true")
            setAttribute("android:documentLaunchMode", "always")
            for (attr in listOf("android:theme", "android:configChanges", "android:windowSoftInputMode")) {
                mainActivity.attribute(attr)?.let { setAttribute(attr, it) }
            }
        }
    }
}

internal fun verifyDeepLinkModule() {
    val deepLinkClass = classDefByOrNull(DEEP_LINK_MODULE_TYPE)
        ?: throw PatchException("Could not find $DEEP_LINK_MODULE_TYPE")
    val hasMatrixChat = deepLinkClass.methods.any { method ->
        (method.accessFlags and AccessFlags.STATIC.value) != 0 &&
            method.name == "matrixChat" &&
            method.returnType == "Landroid/content/Intent;" &&
            method.parameterTypes.map { it.toString() } ==
            listOf("Landroid/content/Context;", "Landroid/os/Bundle;")
    }
    if (!hasMatrixChat) {
        throw PatchException(
            "Could not find static matrixChat(Landroid/content/Context;Landroid/os/Bundle;)Landroid/content/Intent; on $DEEP_LINK_MODULE_TYPE",
        )
    }
}

private fun findActivityGetterName(chatScreenDef: ClassDef): String {
    var current = chatScreenDef.superclass
    while (current != null && current != "Ljava/lang/Object;") {
        val superDef = classDefByOrNull(current)
            ?: throw PatchException("Could not resolve superclass $current for $CHAT_SCREEN_TYPE")
        val getters = superDef.methods.filter { method ->
            (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                method.parameterTypes.isEmpty() &&
                method.returnType == "Landroid/app/Activity;"
        }
        if (getters.size == 1) {
            return getters[0].name
        }
        current = superDef.superclass
    }
    throw PatchException("Could not find activity getter in superclass hierarchy of $CHAT_SCREEN_TYPE")
}

internal fun hookChatScreenClose() {
    val chatScreenDef = classDefByOrNull(CHAT_SCREEN_TYPE)
        ?: throw PatchException("Could not find $CHAT_SCREEN_TYPE")
    val chatScreen = mutableClassDefBy(chatScreenDef)
    val destroyMethod = chatScreen.methods.singleOrNull { method ->
        (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
            method.returnType == "V" &&
            method.parameterTypes.isEmpty() &&
            method.implementation != null &&
            method.instructions.any { it.opcode == Opcode.INVOKE_SUPER } &&
            method.instructions.any { inst ->
                val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
                inst.opcode == Opcode.INVOKE_STATIC &&
                    ref?.definingClass == "Landroid/os/SystemClock;" &&
                    ref.name == "uptimeMillis" &&
                    ref.returnType == "J" &&
                    ref.parameterTypes.isEmpty()
            }
    } ?: throw PatchException("Could not find unique destroy callback on $CHAT_SCREEN_TYPE")

    val getterName = findActivityGetterName(chatScreen)
    destroyMethod.addInstructions(
        0,
        """
            invoke-virtual { p0 }, $CHAT_SCREEN_TYPE->$getterName()Landroid/app/Activity;
            move-result-object v0
            invoke-static { v0 }, $EXTENSION_CLASS->onChatScreenClosed(Landroid/app/Activity;)V
        """.trimIndent(),
    )
}
