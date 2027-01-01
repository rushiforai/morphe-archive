package app.ra1nify.f4t.keyboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.ra1nify.f4t.shared.OPLUS_KEYBOARD
import app.ra1nify.f4t.shared.findApplicationOnCreate
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.Opcode

private const val AI_WRITE_ACTION = "com.oplus.aiwriter.entrance.action.OPLUS_INPUT"
private const val AI_WRITE_ANCHOR = "start aiwriter failed"
private const val CONTEXT_CLASS = "Landroid/content/Context;"
private const val KEYBOARD_PACKAGE_PREFIX = "Lcom/oplus/keyboard/"
private const val MIN_CLOUD_FEATURE_SITES = 3
private const val MIN_SIGNING_CLASSES = 2
private const val MIN_SIGNING_SITES = 2
private const val OMKMS_PACKAGE_PREFIX = "Lcom/heytap/omas/"
private const val PACKAGE_GETTER = "getPackageName"
private const val SECURITY_KIT_RETURN = "Lcom/heytap/omas/omkms/api/SecKitClient;"
private const val SIGNING_ANCHOR = "appidb3836add899&package_name="
private const val STOCK_PACKAGE = "com.oplus.keyboard"
private const val STRING_RETURN = "Ljava/lang/String;"
private const val AI_WRITER_RELAY = "Lapp/ra1nify/f4t/extension/keyboard/AiWriterRelay;"
private const val DOCUMENT_ACTIVITY = "com.oplus.keyboard.ai.activity.DocumentEmptyActivity"
private const val THEMES_PACKAGE_PREFIX = "Lcom/oplus/keyboard/lib_themes/"
private const val TRANSLATION_PACKAGE_PREFIX = "Lcom/oplus/keyboard/input/translation/"

/** Stock identity spoofing for cloud signers. */
@Suppress("unused")
val bypassStockLimitPatch = patch(
    name = "Bypass Stock Limit",
    description = "Restores the features that the stock keyboard only allows to the privileged stock " +
        "build: the cloud signers, the configuration sync and the SecKit identity report " +
        "\"com.oplus.keyboard\", the translation and theme requests embed it, and the AI writing key " +
        "opens the AI writer through its unprotected text selection entrance instead of the " +
        "\"com.oplus.permission.safe.SAU\" protected service.",
    default = false,
) {
    compatibleWith(OPLUS_KEYBOARD)

    dependsOn(keyboardAntiResalePatch, changeIdentityPatch)

    execute {
        // One collection pass over every class: each method predicate is evaluated once here,
        // then the rewrite steps run on the collected candidates in the original order. The
        // SecKit accessor lives in an obfuscated class whose name differs between host builds
        // (`security/d` in 1.9.18.17, `security/e` in 1.9.25.17), so it is resolved by signature
        // in the same pass; the exact config-sync check is re-evaluated on its few candidates
        // once the accessor identity is known.
        var kitCandidates = 0
        var kitClass: String? = null
        var kitName: String? = null
        val signingClassDefs = mutableListOf<ClassDef>()
        val configCandidateDefs = mutableListOf<ClassDef>()
        val omkmsClassDefs = mutableListOf<ClassDef>()
        val seckitConstructionClassDefs = mutableListOf<ClassDef>()
        val cloudClassDefs = mutableListOf<ClassDef>()
        val aiClassDefs = mutableListOf<ClassDef>()

        classDefForEach { classDef ->
            val isKitPrefix = classDef.type.startsWith(KEYBOARD_PACKAGE_PREFIX)
            val isCloudFeatureClass = classDef.type.startsWith(TRANSLATION_PACKAGE_PREFIX) ||
                classDef.type.startsWith(THEMES_PACKAGE_PREFIX)
            var hasSigningAnchor = false
            var hasContextGetter = false
            var hasSecurityReturnCall = false
            var hasOmkmsIdentity = false
            var hasSecKitConstruction = false
            var hasAiEntry = false
            for (method in classDef.methods) {
                if (isKitPrefix && method.returnType == SECURITY_KIT_RETURN &&
                    method.parameterTypes.isEmpty()
                ) {
                    kitCandidates += 1
                    kitClass = method.definingClass
                    kitName = method.name
                }
                val callsContext = method.callsContextPackageName()
                if (callsContext) hasContextGetter = true
                if (method.usesSigningAnchor()) hasSigningAnchor = true
                if (method.callsSecurityKitReturn()) hasSecurityReturnCall = true
                if (callsContext && method.callsPackageSignatureHash()) hasOmkmsIdentity = true
                if (isKitPrefix && method.constructsSecKit()) hasSecKitConstruction = true
                if (method.isAiWritingEntry()) hasAiEntry = true
            }
            if (hasSigningAnchor) signingClassDefs += classDef
            if (hasContextGetter && hasSecurityReturnCall) configCandidateDefs += classDef
            if (hasOmkmsIdentity) omkmsClassDefs += classDef
            if (hasSecKitConstruction) seckitConstructionClassDefs += classDef
            if (isCloudFeatureClass && hasContextGetter) cloudClassDefs += classDef
            if (hasAiEntry) aiClassDefs += classDef
        }

        // Two host shapes: a () -> SecKitClient accessor (legacy), or direct SecKitClient
        // construction inside the config-sync class (current). Exactly one shape must resolve.
        val legacyKit = kitCandidates == 1
        if (!legacyKit && !(kitCandidates == 0 && seckitConstructionClassDefs.size == 1)) {
            throw PatchException(
                "found $kitCandidates method(s) returning ${'"'}$SECURITY_KIT_RETURN${'"'} and " +
                    "${seckitConstructionClassDefs.size} SecKit-constructing class(es) in " +
                    "$KEYBOARD_PACKAGE_PREFIX, expected exactly 1 of either shape"
            )
        }
        if (legacyKit) {
            println("[keyboard] SecKit accessor: $kitClass->$kitName")
        } else {
            println("[keyboard] SecKit construction class: ${seckitConstructionClassDefs.single().type}")
        }

        val securityKitClass = kitClass
        val securityKitName = kitName

        // ---- stock identity for the cloud request signers ----
        var signingClasses = 0
        var signingSites = 0
        var helperBodies = 0

        for (classDef in signingClassDefs) {
            signingClasses += 1

            val methods = mutableClassDefBy(classDef).methods.filterIsInstance<MutableMethod>()
            // The helper goes first: the direct lookup it contains must be intact while it is being
            // detected.
            methods.filter { method -> method.isPackageNameHelper() }.forEach { method ->
                method.forceStockPackageName()
                helperBodies += 1
            }
            methods.forEach { method ->
                signingSites += method.spoofContextPackageName()
            }
        }

        var configSyncSites = 0
        for (classDef in configCandidateDefs) {
            mutableClassDefBy(classDef).methods
                .filterIsInstance<MutableMethod>()
                .filter { method -> method.isConfigSyncRequest(securityKitClass, securityKitName) }
                .forEach { method ->
                    configSyncSites += method.spoofContextPackageName()
                }
        }

        var omkmsIdentitySites = 0
        for (classDef in omkmsClassDefs) {
            mutableClassDefBy(classDef).methods
                .filterIsInstance<MutableMethod>()
                .filter { method -> method.isOmkmsIdentityMethod() }
                .forEach { method ->
                    omkmsIdentitySites += method.spoofContextPackageName()
                }
        }

        // Translation and theme are feature modules whose class names are readable and stable (only
        // the SDK-internal packages are renamed), so the prefix is the signal here.
        var cloudFeatureSites = 0
        for (classDef in cloudClassDefs) {
            mutableClassDefBy(classDef).methods
                .filterIsInstance<MutableMethod>()
                .forEach { method ->
                    cloudFeatureSites += method.spoofContextPackageName()
                }
        }

        if (!legacyKit) {
            // Current shape: the construction class initializes SecKit itself and reads no
            // package name in keyboard code (identity is inside the SDK call). Count its
            // SecKit-calling methods as the config-sync/identity sites for the checks
            // below and spoof any package-name reads they may still contain.
            val kitClassDef = seckitConstructionClassDefs.single()
            mutableClassDefBy(kitClassDef).methods
                .filterIsInstance<MutableMethod>()
                .filter { method -> method.callsSecKitInstance() }
                .forEach { method ->
                    method.spoofContextPackageName()
                    configSyncSites += 1
                    omkmsIdentitySites += 1
                }
        }

        if (signingClasses < MIN_SIGNING_CLASSES) {
            throw PatchException(
                "found $signingClasses class(es) with the request signing anchor, expected at least " +
                    "$MIN_SIGNING_CLASSES"
            )
        }
        if (signingSites < MIN_SIGNING_SITES) {
            throw PatchException(
                "patched $signingSites package-name lookup(s) in the request signers, expected at " +
                    "least $MIN_SIGNING_SITES"
            )
        }
        if (helperBodies < 1) {
            throw PatchException("the private package-name helper of the voice ASR signer was not found")
        }
        if (configSyncSites < 1) {
            throw PatchException("the cloud configuration sync was not found")
        }
        if (omkmsIdentitySites < 1) {
            throw PatchException("the SecKit white-box identity was not found")
        }
        if (cloudFeatureSites < MIN_CLOUD_FEATURE_SITES) {
            throw PatchException(
                "patched $cloudFeatureSites package-name lookup(s) in the translation and theme " +
                    "requests, expected at least $MIN_CLOUD_FEATURE_SITES"
            )
        }

        // Anchor methods only exist in the collected signing classes, so the leftover check
        // runs on their mutable methods after every spoof step above.
        val leftovers = mutableListOf<String>()
        for (classDef in signingClassDefs) {
            mutableClassDefBy(classDef).methods.filterIsInstance<MutableMethod>().forEach { method ->
                if (method.usesSigningAnchor() && method.callsContextPackageName()) {
                    leftovers += "${method.definingClass}->${method.name}"
                }
            }
        }
        if (leftovers.isNotEmpty()) {
            throw PatchException(
                "the request signers still read the real package name: ${leftovers.joinToString(", ")}"
            )
        }

        println(
            "[keyboard] stock package spoofed: $signingClasses signing class(es), " +
                "$signingSites direct lookup(s), $helperBodies helper(s), $configSyncSites config " +
                "sync site(s), $omkmsIdentitySites SecKit identity site(s), " +
                "$cloudFeatureSites translation/theme site(s)"
        )
        // ---- AI writing key ----
        var patchedMethods = 0
        for (classDef in aiClassDefs) {
            mutableClassDefBy(classDef).methods
                .filterIsInstance<MutableMethod>()
                .filter { method -> method.isAiWritingEntry() }
                .forEach { method ->
                    method.rerouteAiWritingEntry()
                    patchedMethods += 1
                }
        }

        if (patchedMethods != 1) {
            throw PatchException(
                "found $patchedMethods AI writing entry method(s), expected exactly 1"
            )
        }
        val (@Suppress("UNUSED_VARIABLE") _, onCreate, _) = findApplicationOnCreate()
        onCreate.addInstructions(
            0,
            """
            const-string v0, "$DOCUMENT_ACTIVITY"
            invoke-static {v0}, $AI_WRITER_RELAY->configure(Ljava/lang/String;)V
            """.trimIndent(),
        )

        println("[keyboard] AI writing entry rerouted through the relay host")
    }
}


/** A method that builds one of the signed request strings of the cloud features. */
private fun Method.usesSigningAnchor(): Boolean =
    implementation?.instructions?.any { instruction ->
        instruction.anchorString()?.contains(SIGNING_ANCHOR) == true
    } == true

/** A method that reads the package name of the host. */
private fun Method.callsContextPackageName(): Boolean =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null && reference.isContextPackageGetter()
    } == true

/** A method that asks the SecKit client for a signed payload. */
private fun Method.callsSecurityKit(kitClass: String?, kitName: String?): Boolean =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null &&
            reference.definingClass == kitClass &&
            reference.name == kitName &&
            reference.returnType == SECURITY_KIT_RETURN
    } == true

/** Constructs a SecKit client directly (current host shape, no accessor). */
private fun Method.constructsSecKit(): Boolean =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null &&
            reference.definingClass == SECURITY_KIT_RETURN &&
            reference.name == "<init>"
    } == true

/** Calls an instance method on the SecKit client (init, signing, verification). */
private fun Method.callsSecKitInstance(): Boolean =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null &&
            reference.definingClass == SECURITY_KIT_RETURN &&
            reference.name != "<init>"
    } == true

/** Any call returning the SecKit client type (candidate prefilter for the exact check). */
private fun Method.callsSecurityKitReturn(): Boolean =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null && reference.returnType == SECURITY_KIT_RETURN
    } == true

/** The cloud configuration sync: reads the package name and calls the SecKit client. */
private fun Method.isConfigSyncRequest(kitClass: String?, kitName: String?): Boolean =
    callsSecurityKit(kitClass, kitName) && callsContextPackageName()

/** The SecKit white-box identity helper: package name plus certificate hash. */
private fun Method.isOmkmsIdentityMethod(): Boolean =
    callsContextPackageName() && callsPackageSignatureHash()

/** True when calling the SDK certificate-hash helper. */
private fun Method.callsPackageSignatureHash(): Boolean =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null &&
            reference.definingClass.startsWith(OMKMS_PACKAGE_PREFIX) &&
            reference.returnType == STRING_RETURN &&
            reference.parameterTypes.size == 2 &&
            reference.parameterTypes[0].toString() == CONTEXT_CLASS &&
            reference.parameterTypes[1].toString() == STRING_RETURN
    } == true

/** The private `getPackageName()` helper of the voice ASR signer. */
private fun Method.isPackageNameHelper(): Boolean =
    name == PACKAGE_GETTER &&
        parameterTypes.isEmpty() &&
        returnType == STRING_RETURN &&
        callsContextPackageName()

private fun MethodReference.isContextPackageGetter(): Boolean =
    definingClass == CONTEXT_CLASS &&
        name == PACKAGE_GETTER &&
        returnType == STRING_RETURN &&
        parameterTypes.isEmpty()

/** Replaces Context.getPackageName() calls with the stock name. */
private fun MutableMethod.spoofContextPackageName(): Int {
    // Abstract and native methods have no implementation, and there is nothing to spoof in them.
    if (implementation == null) return 0

    var patched = 0
    var index = 0
    while (index < instructions.size) {
        val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        if (reference?.isContextPackageGetter() == true) {
            val moveResult = instructions.getOrNull(index + 1)
            if (moveResult?.opcode == Opcode.MOVE_RESULT_OBJECT) {
                val register = (moveResult as OneRegisterInstruction).registerA
                replaceInstruction(index, "const-string v$register, \"$STOCK_PACKAGE\"")
                replaceInstruction(index + 1, "nop")
                patched += 1
                index += 2
                continue
            }
        }
        index += 1
    }
    return patched
}

/** Rewrites the helper to return the stock package name without reading the context. */
private fun MutableMethod.forceStockPackageName() {
    val body = implementation
        ?: throw PatchException("$definingClass->$name has no mutable implementation")
    if (body.registerCount < 1) {
        throw PatchException("$definingClass->$name has no register to return the package name with")
    }

    while (body.instructions.isNotEmpty()) {
        body.removeInstruction(body.instructions.size - 1)
    }
    addInstructions(0, "const-string v0, \"$STOCK_PACKAGE\"\nreturn-object v0")
}

private fun Instruction.anchorString(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string


/** The helper that starts the AI writer: the only method that logs this failure. */
private fun Method.isAiWritingEntry(): Boolean =
    implementation?.instructions?.any { instruction ->
        instruction.stringConstant()?.startsWith(AI_WRITE_ANCHOR) == true
    } == true

/**
 * Rebinds the privileged AI writer start to the relay activity.
 *
 * The OPLUS_INPUT service is signature-protected; the public text selection entrance is
 * reached through the transparent relay host instead (see AiWriterRelay).
 */
private fun MutableMethod.rerouteAiWritingEntry() {
    val original = instructions
    val actionIndex = original.indexOfFirst { instruction ->
        instruction.stringConstant() == AI_WRITE_ACTION
    }
    val startIndices = original.indices.filter { index ->
        original[index].callsMethod("Landroid/content/Context;", "startForegroundService")
    }
    if (actionIndex < 0) {
        throw PatchException("$definingClass->$name: the AI writer intent was not found")
    }
    if (startIndices.size != 1) {
        throw PatchException(
            "$definingClass->$name: found ${startIndices.size} privileged start call(s), expected exactly 1"
        )
    }

    val startIndex = startIndices.single()
    val registers = original[startIndex].invokeRegisters()
    if (registers.size != 2) {
        throw PatchException("$definingClass->$name: unexpected start register count")
    }
    replaceInstruction(
        startIndex,
        "invoke-static {v${registers[0]}, v${registers[1]}}, " +
            "$AI_WRITER_RELAY->launch(Landroid/content/Context;Landroid/content/Intent;)V",
    )

    val patched = instructions
    if (patched.any { instruction ->
            instruction.callsMethod("Landroid/content/Context;", "startForegroundService")
        }) {
        throw PatchException("$definingClass->$name: the privileged start was not replaced")
    }
    if (patched.none { instruction -> instruction.callsMethod(AI_WRITER_RELAY, "launch") }) {
        throw PatchException("$definingClass->$name: the relay launch was not wired")
    }
}

private fun Instruction.stringConstant(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.callsMethod(className: String, methodName: String): Boolean {
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference
    return reference != null && reference.definingClass == className && reference.name == methodName
}

private fun Instruction.invokeRegisters(): List<Int> {
    if (this is RegisterRangeInstruction) {
        return (0 until registerCount).map { startRegister + it }
    }
    if (this is FiveRegisterInstruction) {
        return listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    }
    throw PatchException("not an invoke instruction: $opcode")
}