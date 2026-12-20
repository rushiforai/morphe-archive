package app.template.patches.example

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private val COMPATIBILITY_ONEPLUS_IR = Compatibility(
    name = "OnePlus IR Remote",
    packageName = "com.oplus.consumerIRApp",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF0055,
    targets = listOf(
        AppTarget(version = null, isExperimental = true),
        AppTarget(version = "17.0.35")
    )
)

// رقعة الموارد: خفض الحد الأدنى إلى Android 10 (API 29) وتنظيف سمات التوافق لمنع خطأ الحزمة غير المتوافقة
private val supportAndroid10To17ResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            manifest.removeAttribute("android:compileSdkVersionCodename")
            manifest.removeAttribute("platformBuildVersionCodename")

            val usesSdkList = document.getElementsByTagName("uses-sdk")
            if (usesSdkList.length > 0) {
                val usesSdk = usesSdkList.item(0) as Element
                usesSdk.setAttribute("android:minSdkVersion", "29")
            }

            val metaDataList = document.getElementsByTagName("meta-data")
            for (i in 0 until metaDataList.length) {
                val meta = metaDataList.item(i) as Element
                if (meta.getAttribute("android:name") == "minOsdkVersion") {
                    meta.setAttribute("android:value", "29")
                }
            }
        }
    }
}

@Suppress("unused")
val enableNonColorOSPatch = bytecodePatch(
    name = "Enable non-ColorOS ROM support",
    description = "Allows OnePlus IR Remote to run on Android 10 to 17 across non-ColorOS/OxygenOS devices with full cloud database access."
) {
    compatibleWith(COMPATIBILITY_ONEPLUS_IR)
    dependsOn(supportAndroid10To17ResourcePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 0. تفعيل انتحال التوقيع الأصلي في بداية onCreate قبل تهيئة خوادم Kookong
        val appOnCreateFingerprint = Fingerprint(
            definingClass = "Lcom/oplus/consumerIRApp/navigation/IrApplication;",
            name = "onCreate",
            parameters = emptyList()
        )
        appOnCreateFingerprint.matchOrNull()?.let { match ->
            match.method.addInstructions(
                0,
                "invoke-static {p0}, Lapp/template/extension/SignatureSpoof;->hook(Landroid/content/Context;)V"
            )
        }

        // 1. تجاوز فحص إصدار واجهة ColorOS (COUIVersionUtil)
        val versionClassFingerprint = Fingerprint(
            returnType = "I",
            parameters = emptyList(),
            filters = listOf(
                string("getOSVersionCode failed. error = ")
            )
        )
        versionClassFingerprint.matchOrNull()?.let { versionMatch ->
            versionMatch.classDef.methods.firstOrNull {
                it.returnType == "Z" && it.parameters.isEmpty()
            }?.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """
            )

            versionMatch.method.addInstructions(
                0,
                """
                    const/16 v0, 0x24
                    return v0
                """
            )
        }

        // 2. إصلاح مورد androidx.startup المفقود في AppInitializer
        val appInitializerFingerprint = Fingerprint(
            definingClass = "Landroidx/startup/AppInitializer;",
            name = "discoverAndInitialize",
            parameters = listOf("Landroid/os/Bundle;"),
            filters = listOf(
                methodCall(definingClass = "Landroid/content/Context;", name = "getString"),
                opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately())
            )
        )
        appInitializerFingerprint.matchOrNull()?.let { match ->
            val moveResultMatch = match.instructionMatches[1]
            val reg = moveResultMatch.getInstruction<OneRegisterInstruction>().registerA
            match.method.replaceInstruction(
                moveResultMatch.index,
                """const-string v$reg, "androidx.startup""""
            )
        }

        // 3. تجاوز فحص النافذة المرنة (FlexibleWindowManager)
        val flexibleWindowFingerprint = Fingerprint(
            returnType = "I",
            filters = listOf(
                methodCall(
                    definingClass = "Lcom/oplus/flexiblewindow/FlexibleWindowManager;",
                    name = "getFlexibleWindowState"
                )
            )
        )
        flexibleWindowFingerprint.matchAllOrNull()?.forEach { match ->
            match.method.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """
            )
        }

        // 4. تعطيل إضاءة أزرار أوبو (OplusView)
        val oplusViewFingerprint = Fingerprint(
            returnType = "V",
            filters = listOf(
                newInstance("Lcom/oplus/view/OplusView;")
            )
        )
        oplusViewFingerprint.matchAllOrNull()?.forEach { match ->
            match.method.addInstructions(0, "return-void")
        }

        // 5. السماح بالتمرير العمودي في COUIScrollView
        val canScrollFingerprint = Fingerprint(
            definingClass = "Lcom/coui/appcompat/scrollview/COUIScrollView;",
            name = "canScrollVertically",
            parameters = listOf("I")
        )
        canScrollFingerprint.matchOrNull()?.let { match ->
            match.method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """
            )
        }

        // 6. تفعيل التمرير داخل شبكة الأجهزة في DeviceFragment
        val deviceFragmentCreateViewFingerprint = Fingerprint(
            definingClass = "Lcom/oplus/consumerIRApp/navigation/fragment/DeviceFragment;",
            name = "onCreateView",
            filters = listOf(
                methodCall(
                    definingClass = "Landroidx/recyclerview/widget/RecyclerView;",
                    name = "setNestedScrollingEnabled"
                )
            )
        )
        deviceFragmentCreateViewFingerprint.matchOrNull()?.let { match ->
            val callIndex = match.instructionMatches[0].index
            match.method.replaceInstruction(callIndex, "nop")
        }
    }
}
