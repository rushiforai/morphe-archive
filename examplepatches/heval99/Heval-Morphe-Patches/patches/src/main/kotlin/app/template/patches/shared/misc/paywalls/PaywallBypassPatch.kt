package app.template.patches.shared.misc.paywalls

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Where the APK stores the unpacked Bypass Paywalls Clean WebExtension. */
internal const val PAYWALL_ASSET_DIR = "assets/extensions/bypasspaywalls"
private const val PAYWALL_RESOURCE_DIR = "paywalls"
private const val REGISTER_CALLBACKS = "registerComponentCallbacks"
private const val CONTEXT = "Landroid/content/Context;"

/**
 * The Bypass Paywalls Clean WebExtension 4.5.1.5 (MIT, Copyright (c) 2020 magnolia1234) is kept in
 * patches/src/main/resources/paywalls and copied into the APK as assets. The files are raw assets:
 * the resource table is not decoded or rebuilt. Firefox and Firefox Focus share this bundle.
 */
internal fun paywallAssetsPatch(vararg compatibilities: Compatibility): Patch = resourcePatch(
    description = "Adds the Bypass Paywalls Clean add-on files to the browser.",
) {
    compatibleWith(*compatibilities)

    execute {
        if (listApkEntries("$PAYWALL_ASSET_DIR/").isNotEmpty()) {
            throw PatchException("$PAYWALL_ASSET_DIR already exists in the APK")
        }
        val loader = object {}.javaClass.classLoader
        val index = loader.getResourceAsStream("$PAYWALL_RESOURCE_DIR/index.txt")
            ?.bufferedReader(Charsets.UTF_8)
            ?.use { it.readLines() }
            ?: throw PatchException("The patch bundle has no $PAYWALL_RESOURCE_DIR/index.txt")
        for (raw in index) {
            val path = raw.trim()
            if (path.isEmpty()) continue
            if (path.startsWith("/") || path.contains("..") || path.contains('\\')) {
                throw PatchException("Invalid paywall resource path: $path")
            }
            val bytes = loader.getResourceAsStream("$PAYWALL_RESOURCE_DIR/$path")?.use { it.readBytes() }
                ?: throw PatchException("The patch bundle has no $PAYWALL_RESOURCE_DIR/$path")
            get("$PAYWALL_ASSET_DIR/$path", false).apply { parentFile?.mkdirs() }.writeBytes(bytes)
        }
    }
}

/**
 * Inserts `Extension.install(runtime)` before GeckoRuntime.create(Context, GeckoRuntimeSettings)
 * returns the initialized runtime. Both Firefox and Firefox Focus create their one runtime through
 * this method. The helper swears a reflection failure can only log.
 */
internal fun installPaywallExtension(create: MutableMethod, extensionClass: String) {
    val insns = create.implementation?.instructions?.toList().orEmpty()
    val callbacks = insns.indices.filter { index ->
        val instruction = insns[index]
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            ref?.definingClass == CONTEXT &&
            ref.name == REGISTER_CALLBACKS &&
            ref.returnType == "V" &&
            ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/ComponentCallbacks;")
    }
    val callback = callbacks.singleOrNull()
        ?: throw PatchException("GeckoRuntime.create: expected one Context.registerComponentCallbacks call, found ${callbacks.size}")
    val returnIndex = callback + 1
    val returnObject = insns.getOrNull(returnIndex)
    if (returnObject?.opcode != Opcode.RETURN_OBJECT) {
        throw PatchException("GeckoRuntime.create: registerComponentCallbacks is not followed by the success return")
    }
    val runtime = (returnObject as OneRegisterInstruction).registerA
    create.requireNoBranchTargetAt(returnIndex, "install the built-in paywall extension")
    val call = if (runtime < 16) {
        "invoke-static {v$runtime}, $extensionClass->install(Ljava/lang/Object;)V"
    } else {
        "invoke-static/range {v$runtime .. v$runtime}, $extensionClass->install(Ljava/lang/Object;)V"
    }
    create.addInstructionsChecked(returnIndex, call)
}
