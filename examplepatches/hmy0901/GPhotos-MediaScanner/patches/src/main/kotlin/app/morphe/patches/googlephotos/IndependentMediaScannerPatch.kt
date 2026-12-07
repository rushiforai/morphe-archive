package app.morphe.patches.googlephotos

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.w3c.dom.Element
import java.util.logging.Logger

private const val EXTENSION_PACKAGE_PREFIX = "Lapp/morphe/extension/gphotos/mediascanner/"
private const val CONFIG_CLASS = "Lapp/morphe/extension/gphotos/mediascanner/MediaScannerConfig;"
private const val BRIDGE_CLASS = "Lapp/morphe/extension/gphotos/mediascanner/MediaStoreBridge;"
private const val CONTENT_RESOLVER_CLASS = "Landroid/content/ContentResolver;"

private val PATCH_LOGGER = Logger.getLogger("IndependentMediaScannerPatch")

// Version-agnostic targets: allow patching any Google Photos build (baseline verified: 7.92.0.977185651 / 7.92.x)
private val GOOGLE_PHOTOS_TARGETS = listOf(
    AppTarget(
        version = null,
        description = "Version-agnostic (primary verified baseline: 7.92.0.977185651 / 7.92.x)",
    ),
)

private val GOOGLE_PHOTOS_ORIGINAL_COMPATIBILITY = Compatibility(
    name = "Google Photos",
    packageName = "com.google.android.apps.photos",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x4285F4,
    targets = GOOGLE_PHOTOS_TARGETS,
)

private val GOOGLE_PHOTOS_MORPHE_COMPATIBILITY = Compatibility(
    name = "Google Photos (Morphe)",
    packageName = "app.morphe.android.apps.photos",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x4285F4,
    targets = GOOGLE_PHOTOS_TARGETS,
)

private val INTERCEPTED_RESOLVER_SIGNATURES = setOf(
    // ContentResolver.query overloads
    "query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;",
    "query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/database/Cursor;",
    "query(Landroid/net/Uri;[Ljava/lang/String;Landroid/os/Bundle;Landroid/os/CancellationSignal;)Landroid/database/Cursor;",
    // ContentResolver stream & descriptor overloads
    "openInputStream(Landroid/net/Uri;)Ljava/io/InputStream;",
    "openFileDescriptor(Landroid/net/Uri;Ljava/lang/String;)Landroid/os/ParcelFileDescriptor;",
    "openFileDescriptor(Landroid/net/Uri;Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/os/ParcelFileDescriptor;",
    "openAssetFileDescriptor(Landroid/net/Uri;Ljava/lang/String;)Landroid/content/res/AssetFileDescriptor;",
    "openAssetFileDescriptor(Landroid/net/Uri;Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/content/res/AssetFileDescriptor;",
    // ContentResolver MIME type lookup
    "getType(Landroid/net/Uri;)Ljava/lang/String;",
)

@Suppress("unused")
val independentMediaScannerPatch = bytecodePatch(
    name = "Independent media scanner",
    description = "Enables Google Photos to discover, display, classify, and back up local photos and videos (including >200MB files) directly from the filesystem and SAF document trees without blocking the UI thread, even when Android's native MediaStore is empty, stale, or broken.",
    default = true,
) {
    compatibleWith(
        GOOGLE_PHOTOS_ORIGINAL_COMPATIBILITY,
        GOOGLE_PHOTOS_MORPHE_COMPATIBILITY,
    )
    extendWith("extensions/gphotos-mediascanner.mpe")

    val bypass200MbLimitOption = booleanOption(
        key = "bypass200MbLimit",
        default = true,
        title = "Bypass 200MB backup file size limit",
        description = "Raises hardcoded 200 MiB (209715200 bytes) backup/upload file size limits to 10 GiB. Gracefully skips the bytecode size hook if the target APK uses server-side flags instead of a hardcoded constant.",
    )

    val customScanRootsOption = stringOption(
        key = "customScanRoots",
        default = "",
        title = "Custom scan folders (optional)",
        description = "Semicolon- or newline-separated absolute directory paths to scan in background workers (e.g., /storage/usb0/DVR;/storage/sdcard1/Dashcam).",
    )

    dependsOn(
        resourcePatch {
            execute {
                document("AndroidManifest.xml").use { document ->
                    val manifestNode = document.getElementsByTagName("manifest").item(0) as? Element
                        ?: return@use
                    val permissions = document.getElementsByTagName("uses-permission")
                    val hasManageAllFiles = (0 until permissions.length)
                        .mapNotNull { permissions.item(it) as? Element }
                        .any { it.getAttribute("android:name") == "android.permission.MANAGE_EXTERNAL_STORAGE" }
                    if (!hasManageAllFiles) {
                        manifestNode.appendChild(
                            document.createElement("uses-permission").apply {
                                setAttribute("android:name", "android.permission.MANAGE_EXTERNAL_STORAGE")
                            },
                        )
                    }
                }
            }
        },
    )

    execute {
        val bypass200MbLimit = bypass200MbLimitOption.value != false
        val customScanRoots = customScanRootsOption.value.orEmpty().trim()

        // 0. Configure Patch Options in extension MediaScannerConfig
        if (!bypass200MbLimit) {
            val configClass = classDefByOrNull { it.type == CONFIG_CLASS }
            mutableClassDefBy(configClass!!).methods
                .firstOrNull { it.name == "isBypass200MbLimitDefault" && it.returnType == "Z" }
                ?.addInstructions(
                    0,
                    """
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                )
        }

        if (customScanRoots.isNotEmpty()) {
            val escaped = customScanRoots
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "")
            val configClass = classDefByOrNull { it.type == CONFIG_CLASS }
            mutableClassDefBy(configClass!!).methods
                .firstOrNull { it.name == "getPatchConfiguredRoots" && it.returnType == "Ljava/lang/String;" }
                ?.addInstructions(
                    0,
                    """
                        const-string v0, "$escaped"
                        return-object v0
                    """.trimIndent(),
                )
        }

        // 1. Hook ContentResolverWrapper.<init>(Context)V to initialize MediaStoreBridge cleanly.
        contentResolverWrapperInitFingerprint().method.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $BRIDGE_CLASS->init(Landroid/content/Context;)V",
        )

        // 2. Hook HomeActivity.onStart()V (with fallback to onResume()V) for debounced background scans.
        // Using onStart() avoids any index-0 overlap with GmsCoreSupportPatch on HomeActivity.onCreate(Bundle).
        val activityLifecycleResult = runCatching { googlePhotosHomeActivityOnStartFingerprint().method }
            .recoverCatching { googlePhotosHomeActivityOnResumeFingerprint().method }
        activityLifecycleResult.onSuccess { lifecycleMethod ->
            lifecycleMethod.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, $BRIDGE_CLASS->onActivityStarted(Landroid/app/Activity;)V",
            )
        }.onFailure { err ->
            PATCH_LOGGER.warning("Optional HomeActivity lifecycle hook skipped: ${err.message}")
        }

        // 3. Gracefully hook the local-media read permission check resolved from ContentResolverWrapper.o(Uri)Z
        // so SAF-authorized directories work when legacy storage permission is absent.
        runCatching {
            val readPermGuardMethod = contentResolverWrapperReadPermissionFingerprint().method
            val permHelperRef = readPermGuardMethod.instructionsOrNull
                ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                ?.firstOrNull { ref ->
                    ref.returnType == "Z" && ref.parameterTypes.toList() == listOf("Landroid/content/Context;")
                }
                ?: throw PatchException("Could not resolve local media permission helper from read-permission guard")

            val permHelperClass = classDefBy { it.type == permHelperRef.definingClass }
            val mutablePermHelperMethod = mutableClassDefBy(permHelperClass).methods.firstOrNull {
                it.name == permHelperRef.name &&
                    it.returnType == "Z" &&
                    it.parameterTypes.toList() == listOf("Landroid/content/Context;")
            } ?: throw PatchException(
                "Could not find mutable permission helper method ${permHelperRef.definingClass}->${permHelperRef.name}",
            )

            val returnIndices = mutablePermHelperMethod.instructionsOrNull
                ?.mapIndexedNotNull { idx, insn ->
                    if (insn.opcode == Opcode.RETURN) idx to (insn as OneRegisterInstruction).registerA else null
                }
                ?.asReversed()
                .orEmpty()

            if (returnIndices.isEmpty()) {
                throw PatchException("Permission helper method has no RETURN instruction")
            }

            for ((returnIndex, resultReg) in returnIndices) {
                mutablePermHelperMethod.addInstructions(
                    returnIndex,
                    """
                        invoke-static/range { v$resultReg .. v$resultReg }, $BRIDGE_CLASS->checkMediaReadPermission(Z)Z
                        move-result v$resultReg
                    """.trimIndent(),
                )
            }

            // Initialize appContext at method entry where p0 is guaranteed to hold android.content.Context
            mutablePermHelperMethod.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, $BRIDGE_CLASS->init(Landroid/content/Context;)V",
            )
        }.onFailure { err ->
            PATCH_LOGGER.warning("Optional read-permission helper hook skipped: ${err.message}")
        }

        // 4. Redirect ContentResolver media query, stream, descriptor, and MIME type invocations
        // across all Google Photos DEX classes (excluding our own extension package) to MediaStoreBridge.
        var redirectedCallSites = 0
        classDefForEach { classDef ->
            if (classDef.type.startsWith(EXTENSION_PACKAGE_PREFIX)) return@classDefForEach
            if (classDef.methods.none { it.hasInterceptedContentResolverCall() }) return@classDefForEach

            mutableClassDefBy(classDef).methods.forEach { method ->
                val instructions = method.instructionsOrNull?.toList() ?: return@forEach
                instructions.forEachIndexed { index, instruction ->
                    if (instruction.opcode != Opcode.INVOKE_VIRTUAL &&
                        instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE
                    ) {
                        return@forEachIndexed
                    }
                    val methodRef = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@forEachIndexed
                    if (!methodRef.isInterceptedContentResolverMethod()) {
                        return@forEachIndexed
                    }

                    val bridgeRef = ImmutableMethodReference(
                        BRIDGE_CLASS,
                        methodRef.name,
                        listOf(CONTENT_RESOLVER_CLASS) + methodRef.parameterTypes.map { it.toString() },
                        methodRef.returnType,
                    )

                    when (instruction) {
                        is Instruction35c -> {
                            method.replaceInstruction(
                                index,
                                BuilderInstruction35c(
                                    Opcode.INVOKE_STATIC,
                                    instruction.registerCount,
                                    instruction.registerC,
                                    instruction.registerD,
                                    instruction.registerE,
                                    instruction.registerF,
                                    instruction.registerG,
                                    bridgeRef,
                                ),
                            )
                            redirectedCallSites++
                        }
                        is Instruction3rc -> {
                            method.replaceInstruction(
                                index,
                                BuilderInstruction3rc(
                                    Opcode.INVOKE_STATIC_RANGE,
                                    instruction.startRegister,
                                    instruction.registerCount,
                                    bridgeRef,
                                ),
                            )
                            redirectedCallSites++
                        }
                    }
                }
            }
        }

        if (redirectedCallSites == 0) {
            throw PatchException("No ContentResolver media call sites were found to redirect")
        }

        // 5. Optional 200MB (209715200L) backup file size limit bypass with graceful server-flag fallback.
        if (bypass200MbLimit) {
            var bypassedMethods = 0
            var bypassedInstructions = 0
            classDefForEach { classDef ->
                if (!isEligible200MbSizeLimitClass(classDef.type)) return@classDefForEach
                if (classDef.methods.none { find200MbWideLiteralIndices(it).isNotEmpty() }) {
                    return@classDefForEach
                }

                mutableClassDefBy(classDef).methods.forEach { method ->
                    val replaced = apply200MbBypassToMutableMethod(method)
                    if (replaced > 0) {
                        bypassedMethods++
                        bypassedInstructions += replaced
                    }
                }
            }
            if (bypassedInstructions == 0) {
                PATCH_LOGGER.info(
                    "No hardcoded 209715200L (200 MiB) size-threshold constants found in target DEX; " +
                        "skipping bytecode size-bypass hook gracefully (runtime scanner limit bypass remains active).",
                )
            } else {
                PATCH_LOGGER.info(
                    "Bypassed $bypassedInstructions 200 MiB size-limit constant(s) across $bypassedMethods method(s).",
                )
            }
        }
    }
}

internal fun apply200MbBypassToClasses(
    enabled: Boolean,
    classes: Sequence<ClassDef>,
    mutateMethod: (ClassDef, Method) -> Int,
): SizeLimitBypassResult {
    if (!enabled) {
        return SizeLimitBypassResult(
            enabled = false,
            patchedMethods = 0,
            patchedInstructions = 0,
            skippedReason = "Disabled by bypass200MbLimit patch option",
        )
    }
    var methods = 0
    var instructions = 0
    for (classDef in classes) {
        if (!isEligible200MbSizeLimitClass(classDef.type)) continue
        for (method in classDef.methods) {
            if (find200MbWideLiteralIndices(method).isEmpty()) continue
            val count = mutateMethod(classDef, method)
            if (count > 0) {
                methods++
                instructions += count
            }
        }
    }
    val skippedReason = if (instructions == 0) {
        "No hardcoded 209715200L size limit found (likely controlled via server-side flags); gracefully skipped"
    } else {
        null
    }
    return SizeLimitBypassResult(
        enabled = true,
        patchedMethods = methods,
        patchedInstructions = instructions,
        skippedReason = skippedReason,
    )
}

private fun Method.hasInterceptedContentResolverCall(): Boolean =
    instructionsOrNull?.any { instruction ->
        if (instruction.opcode != Opcode.INVOKE_VIRTUAL &&
            instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE
        ) {
            return@any false
        }
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
        ref.isInterceptedContentResolverMethod()
    } == true

private fun MethodReference.isInterceptedContentResolverMethod(): Boolean {
    if (definingClass != CONTENT_RESOLVER_CLASS) return false
    val sig = "${name}(${parameterTypes.joinToString("")})${returnType}"
    return sig in INTERCEPTED_RESOLVER_SIGNATURES
}
