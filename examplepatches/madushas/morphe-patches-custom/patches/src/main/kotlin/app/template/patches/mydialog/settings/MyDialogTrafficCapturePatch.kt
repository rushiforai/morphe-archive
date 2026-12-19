package app.template.patches.mydialog.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.mydialog.settings.myDialogSettingsPatch
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY_PROD
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

/**
 * Feeds the Morphe settings → Data viewer.
 *
 * Every React Native request funnels through RN's NetworkingModule
 * `lambda$sendRequestInternal$0` header interceptor; its public synthetic accessor
 * `NetworkingModule.a(NetworkingModule, String, ReactApplicationContext, int,
 * RealInterceptorChain)Response` is the stable, non-obfuscated single point the
 * lambda holders (La/nB0, La/bq0, …) call. RENAME+WRAPPER around it records
 * url + body of every response into the extension's bounded buffer
 * (MyDialogTrafficCapture / MyDialogTrafficLog): account/service payloads only,
 * secret fields redacted, on-device, nothing ever sent anywhere.
 *
 * The wrapper keeps the original flags (public static synthetic) and owns its
 * frame — 5 parameters plus one scratch register — delegating via
 * invoke-static/range and returning the original result. Capture failures are
 * swallowed inside the extension helper, so networking can never be disturbed.
 */
@Suppress("unused")
val myDialogTrafficCapturePatch = bytecodePatch(
    name = "Data viewer capture",
    description = "Records the app's own account/service API payloads (balance, " +
        "usage, quota, plans, tier points, device info) into Morphe settings → " +
        "Data viewer. Secrets are redacted, data stays on the device.",
    default = true,
) {
    category("Utility")
    compatibleWith(MYDIALOG_COMPATIBILITY, MYDIALOG_COMPATIBILITY_PROD)
    dependsOn(myDialogSettingsPatch)

    execute {
        val clazz = mutableClassDefBy("Lcom/facebook/react/modules/network/NetworkingModule;")
        val accessor = clazz.methods.firstOrNull { method ->
            method.name == "a" &&
                method.parameterTypes == listOf(
                    "Lcom/facebook/react/modules/network/NetworkingModule;",
                    "Ljava/lang/String;",
                    "Lcom/facebook/react/bridge/ReactApplicationContext;",
                    "I",
                    "Lokhttp3/internal/http/RealInterceptorChain;",
                ) &&
                method.returnType == "Lokhttp3/Response;"
        } ?: throw PatchException(
            "NetworkingModule synthetic accessor a(NetworkingModule, String, " +
                "ReactApplicationContext, int, RealInterceptorChain) not found — the " +
                "React Native networking layout drifted, re-audit before shipping.",
        )

        // Raw-string smali templates cannot escape $, so the renamed name lives here.
        val renamed = "a" + "$" + "morphe"
        if (clazz.methods.none { it.name == renamed }) {
            accessor.name = renamed

            val signature = "(Lcom/facebook/react/modules/network/NetworkingModule;" +
                "Ljava/lang/String;Lcom/facebook/react/bridge/ReactApplicationContext;" +
                "ILokhttp3/internal/http/RealInterceptorChain;)Lokhttp3/Response;"
            // Frame: p0..p4 parameters + v0 scratch.
            val wrapper = ImmutableMethod(
                "Lcom/facebook/react/modules/network/NetworkingModule;",
                "a",
                accessor.parameters,
                accessor.returnType,
                accessor.accessFlags,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(6, emptyList(), emptyList(), emptyList()),
            ).toMutable()

            val renamedRef = "Lcom/facebook/react/modules/network/NetworkingModule;->" +
                renamed + signature
            wrapper.addInstructions(
                0,
                (
                    "invoke-static/range { p0 .. p4 }, " + renamedRef + "\n" +
                        "move-result-object v0\n" +
                        "invoke-static { v0 }, " +
                        "Lapp/template/extension/mydialog/MyDialogTrafficCapture;->" +
                        "record(Ljava/lang/Object;)V\n" +
                        "return-object v0"
                    ).trimIndent(),
            )
            clazz.methods.add(wrapper)
        }
    }
}