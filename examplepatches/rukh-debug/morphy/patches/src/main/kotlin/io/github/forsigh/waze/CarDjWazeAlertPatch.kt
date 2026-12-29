package io.github.forsigh.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE
import org.w3c.dom.Element

private const val WAZE_DJ_RECEIVER = "me.rukh.waze.cardj.WazeCarDjReceiver"
private const val WAZE_DJ_BRIDGE = "Lme/rukh/waze/cardj/WazeCarDjBridge;"
private const val RUKHOS_PKG = "me.rukh.corollalink"

/**
 * Resource half: declares [WazeCarDjReceiver] in Waze's AndroidManifest.xml and adds a <queries>
 * entry for rukhOS (`me.rukh.corollalink`) so approval/cancel callbacks succeed on Android 11+.
 */
internal val wazeCarDjManifestPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_WAZE)

    execute {
        document("AndroidManifest.xml").use { dom ->
            val application = dom.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("wazeCarDjManifestPatch: missing <application> in AndroidManifest.xml")

            var receiverExists = false
            val receivers = dom.getElementsByTagName("receiver")
            for (i in 0 until receivers.length) {
                val el = receivers.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == WAZE_DJ_RECEIVER) {
                    receiverExists = true
                    break
                }
            }

            if (!receiverExists) {
                val receiver = dom.createElement("receiver").apply {
                    setAttribute("android:name", WAZE_DJ_RECEIVER)
                    setAttribute("android:exported", "true")
                }
                val intentFilter = dom.createElement("intent-filter")
                for (actionName in listOf(
                    "me.rukh.waze.ACTION_AUX_JOIN_REQUEST",
                    "me.rukh.waze.ACTION_AUX_DISMISS",
                    "me.rukh.waze.ACTION_AUX_PING",
                )) {
                    val action = dom.createElement("action").apply {
                        setAttribute("android:name", actionName)
                    }
                    intentFilter.appendChild(action)
                }
                receiver.appendChild(intentFilter)
                application.appendChild(receiver)
            }

            val manifestRoot = dom.documentElement
            val queriesEl = (dom.getElementsByTagName("queries").item(0) as? Element)
                ?: dom.createElement("queries").also { manifestRoot.appendChild(it) }

            var queryExists = false
            val pkgNodes = queriesEl.getElementsByTagName("package")
            for (i in 0 until pkgNodes.length) {
                val el = pkgNodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == RUKHOS_PKG) {
                    queryExists = true
                    break
                }
            }
            if (!queryExists) {
                val pkg = dom.createElement("package").apply {
                    setAttribute("android:name", RUKHOS_PKG)
                }
                queriesEl.appendChild(pkg)
            }
        }
        println("wazeCarDjManifestPatch: registered $WAZE_DJ_RECEIVER and <queries> for $RUKHOS_PKG")
    }
}

/**
 * Surfaces rukhOS Car DJ passenger approval requests natively inside Waze on Android Auto using
 * Waze's own Car App Library Alert card (`AppManager.showAlert`) with two big buttons (Approve
 * and Cancel) plus Android Auto's countdown progress bar defaulting to Cancel on timeout.
 */
@Suppress("unused")
val wazeCarDjAlertPatch = bytecodePatch(
    name = "rukhOS Car DJ car-screen alerts",
    description = "Shows passenger access approval requests directly inside Waze on Android Auto " +
        "using Waze's native two-button countdown Alert card (Cancel by default on timeout).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Android Auto")
    dependsOn(wazeCarDjManifestPatch)
    extendWith("extensions/waze-cardj.mpe")

    val allowedPackage by stringOption(
        key = "allowedPackage",
        default = RUKHOS_PKG,
        title = "Allowed companion package",
        description = "Package name authorized via Android 14+ sender identity verification.",
    )

    val bridgeToken by stringOption(
        key = "bridgeToken",
        default = "",
        title = "Optional bridge token",
        description = "Optional shared secret accepted in the Intent 'token' extra.",
    )

    execute {
        val pkgOverride = (allowedPackage ?: RUKHOS_PKG).trim().ifEmpty { RUKHOS_PKG }
        val tokenOverride = (bridgeToken ?: "").trim()

        val receiverClass = mutableClassDefBy("Lme/rukh/waze/cardj/WazeCarDjReceiver;")
        if (pkgOverride != RUKHOS_PKG || tokenOverride.isNotEmpty()) {
            val clinit = receiverClass.methods.firstOrNull { it.name == "<clinit>" }
                ?: throw PatchException("wazeCarDjAlertPatch: missing <clinit> on WazeCarDjReceiver")
            val retIdx = clinit.implementation?.instructions?.indexOfLast { it.opcode == Opcode.RETURN_VOID }
                ?: -1
            if (retIdx < 0) throw PatchException("wazeCarDjAlertPatch: WazeCarDjReceiver.<clinit> has no return-void")
            val patchSmali = buildString {
                if (pkgOverride != RUKHOS_PKG) {
                    val escaped = pkgOverride.replace("\\", "\\\\").replace("\"", "\\\"")
                    appendLine("""const-string v0, "$escaped"""")
                    appendLine("sput-object v0, Lme/rukh/waze/cardj/WazeCarDjReceiver;->allowedPackage:Ljava/lang/String;")
                }
                if (tokenOverride.isNotEmpty()) {
                    val escaped = tokenOverride.replace("\\", "\\\\").replace("\"", "\\\"")
                    appendLine("""const-string v0, "$escaped"""")
                    appendLine("sput-object v0, Lme/rukh/waze/cardj/WazeCarDjReceiver;->bridgeToken:Ljava/lang/String;")
                }
            }
            if (patchSmali.isNotBlank()) {
                clinit.addInstructions(retIdx, patchSmali)
            }
        }

        // Hook androidx.car.app.AppManager.<init>(CarContext, HostDispatcher, Lifecycle)
        // to capture Waze's active Android Auto AppManager and CarContext automatically.
        val appManagerClass = mutableClassDefBy("Landroidx/car/app/AppManager;")
        val ctor = appManagerClass.methods.firstOrNull {
            it.name == "<init>" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(
                    "Landroidx/car/app/CarContext;",
                    "Landroidx/car/app/HostDispatcher;",
                    "Landroidx/lifecycle/Lifecycle;",
                )
        } ?: throw PatchException(
            "wazeCarDjAlertPatch: androidx/car/app/AppManager.<init>(CarContext, HostDispatcher, Lifecycle) not found"
        )

        // Insert immediately after super() (`Object.<init>()`), BEFORE R8-reused parameter
        // registers (p1/p2) are clobbered by AppManager$1 / HandlerThread / synthetic lambdas.
        val ctorInstructions = ctor.implementation?.instructions
            ?: throw PatchException("wazeCarDjAlertPatch: AppManager.<init> has no implementation")
        val superIdx = ctorInstructions.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_DIRECT &&
                (insn as? ReferenceInstruction)?.reference?.toString() == "Ljava/lang/Object;-><init>()V"
        }
        if (superIdx < 0) {
            throw PatchException("wazeCarDjAlertPatch: AppManager.<init> missing Object.<init>() super call")
        }

        ctor.addInstructions(
            superIdx + 1,
            "invoke-static/range {p0 .. p3}, $WAZE_DJ_BRIDGE->onAppManagerCreated(" +
                "Landroidx/car/app/AppManager;" +
                "Landroidx/car/app/CarContext;" +
                "Ljava/lang/Object;" +
                "Landroidx/lifecycle/Lifecycle;)V",
        )

        println("wazeCarDjAlertPatch: hooked androidx/car/app/AppManager.<init> (idx=${superIdx + 1}) -> $WAZE_DJ_BRIDGE")
    }
}
