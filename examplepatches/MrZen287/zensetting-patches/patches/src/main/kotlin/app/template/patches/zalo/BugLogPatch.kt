package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.jar.Manifest

private const val MAIN_APPLICATION = "Lcom/zing/zalo/MainApplication;"

@Suppress("unused")
val bugLogPatch = bytecodePatch(
    name = "Nhật ký lỗi Zen",
    description = "Ghi lỗi và cho phép xuất nhật ký trong Zen Setting.",
    default = true,
) {
    dependsOn(zenSupportPatch)
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.BUG_LOG, selfReportedHook = true)
        // A dependency, so always applied with this patch; it is a raw resource patch and cannot register itself.
        registerApplied(PatchId.NATIVE_SIGNATURE_FIX)

        // Bake the bundle version into the log header.
        bakeStringStub(ZEN_LOG, "bundleVersion", zenBundleVersion())

        // Install as early as possible in every process, right after the base context is attached,
        // so crashes during Application.onCreate are captured too.
        val attach = mutableClassDefBy(MAIN_APPLICATION).methods.single {
            it.name == "attachBaseContext" && it.parameterTypes == listOf("Landroid/content/Context;") && it.returnType == "V"
        }
        val superIndex = attach.implementation!!.instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_SUPER &&
                ((instruction as ReferenceInstruction).reference as? MethodReference)?.name == "attachBaseContext"
        }
        check(superIndex >= 0) { "MainApplication.attachBaseContext super call not found" }
        attach.addInstructions(superIndex + 1, "invoke-static {p0}, $ZEN_LOG->install(Landroid/content/Context;)V")
        // install() logs this patch's breadcrumb itself; a crash in this method is still attributed.
        registerTouched(PatchId.BUG_LOG, attach)

        attachZenSettings("attachBugLog")
    }

    // Runs after every patch's execute block: bake which patches were applied, which Zalo methods
    // they modified, and their hook breadcrumbs.
    finalize {
        bakeBugLogRegistry()
    }
}

/** Reads the bundle version from this patch bundle's own jar manifest. */
private fun zenBundleVersion(): String = runCatching {
    val loader = BugLogMarker::class.java.classLoader
    loader.getResources("META-INF/MANIFEST.MF").toList().firstNotNullOfOrNull { url ->
        url.openStream().use { stream ->
            Manifest(stream).mainAttributes.takeIf { it.getValue("Name") in setOf("Zensetting Patches", "Zen", "Nezumi Patches") }?.getValue("Version")
        }
    }
}.getOrNull() ?: "unknown"

private object BugLogMarker
