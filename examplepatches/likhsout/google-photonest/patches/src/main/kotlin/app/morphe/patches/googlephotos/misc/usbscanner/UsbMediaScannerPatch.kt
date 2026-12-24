package app.morphe.patches.googlephotos.misc.usbscanner

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.googlephotos.misc.flags.settingsPatch
import app.morphe.patches.googlephotos.misc.redirectInvokeVirtual
import app.morphe.patches.googlephotos.misc.referencesString
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.adoptChild
import app.morphe.util.returnEarly
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.w3c.dom.Element
import java.util.logging.Logger

private const val EXTENSION_PREFIX = "Lapp/morphe/extension/"
private const val CONFIG_CLASS = "Lapp/morphe/extension/gphotos/usbscanner/UsbScannerConfig;"
private const val BRIDGE_CLASS = "Lapp/morphe/extension/gphotos/usbscanner/UsbMediaStoreBridge;"
private const val ACTIVITY_CLASS_NAME = "app.morphe.extension.gphotos.usbscanner.UsbScannerActivity"
private const val CONTENT_RESOLVER_CLASS = "Landroid/content/ContentResolver;"

private val PATCH_LOGGER = Logger.getLogger("UsbMediaScannerPatch")

private val INTERCEPTED_RESOLVER_SIGNATURES = setOf(
    "query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;",
    "query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/database/Cursor;",
    "query(Landroid/net/Uri;[Ljava/lang/String;Landroid/os/Bundle;Landroid/os/CancellationSignal;)Landroid/database/Cursor;",
    "openInputStream(Landroid/net/Uri;)Ljava/io/InputStream;",
    "openFileDescriptor(Landroid/net/Uri;Ljava/lang/String;)Landroid/os/ParcelFileDescriptor;",
    "openFileDescriptor(Landroid/net/Uri;Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/os/ParcelFileDescriptor;",
    "openAssetFileDescriptor(Landroid/net/Uri;Ljava/lang/String;)Landroid/content/res/AssetFileDescriptor;",
    "openAssetFileDescriptor(Landroid/net/Uri;Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/content/res/AssetFileDescriptor;",
    "openTypedAssetFileDescriptor(Landroid/net/Uri;Ljava/lang/String;Landroid/os/Bundle;)Landroid/content/res/AssetFileDescriptor;",
    "openTypedAssetFileDescriptor(Landroid/net/Uri;Ljava/lang/String;Landroid/os/Bundle;Landroid/os/CancellationSignal;)Landroid/content/res/AssetFileDescriptor;",
    "getType(Landroid/net/Uri;)Ljava/lang/String;",
)

private val usbScannerResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifestNode = doc.getElementsByTagName("manifest").item(0) as? Element ?: return@use
            val perms = doc.getElementsByTagName("uses-permission")
            if ((0 until perms.length).none { (perms.item(it) as? Element)?.getAttribute("android:name") == "android.permission.MANAGE_EXTERNAL_STORAGE" }) {
                manifestNode.adoptChild("uses-permission") {
                    setAttribute("android:name", "android.permission.MANAGE_EXTERNAL_STORAGE")
                }
            }
            val appNode = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val activities = appNode.getElementsByTagName("activity")
            if ((0 until activities.length).none { (activities.item(it) as? Element)?.getAttribute("android:name") == ACTIVITY_CLASS_NAME }) {
                appNode.adoptChild("activity") {
                    setAttribute("android:name", ACTIVITY_CLASS_NAME)
                    setAttribute("android:exported", "false")
                    setAttribute("android:label", "USB & External Storage")
                    setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                }
            }
        }
    }
}

@Suppress("unused")
val usbMediaScannerPatch = bytecodePatch(
    name = "External storage & USB media scanner",
    description = "High-speed 2-phase USB pendrive & external storage media scanner for Google Photos " +
        "with built-in SAF folder picker UI in Photos Settings, instant replug restore, " +
        "passthrough zero-overhead default mode, LRU SAF cache, and >200MB video support.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch, settingsPatch, usbScannerResourcePatch)

    val bypass200MbLimitOption = booleanOption(
        key = "bypass200MbLimit",
        default = true,
        title = "Bypass 200MB backup file size limit",
        description = "Raises scanner max file size to 10 GiB and replaces hardcoded 200 MiB (209715200L) DEX constants if present.",
    )
    val alwaysMirrorOption = booleanOption(
        key = "alwaysMirrorMediaStore",
        default = false,
        title = "Always mirror native MediaStore",
        description = "Off (recommended): zero-overhead passthrough until a USB/SAF/custom folder is added. On: always mirror MediaStore (for broken OS MediaStore devices).",
    )
    val customScanRootsOption = stringOption(
        key = "customScanRoots",
        default = "",
        title = "Custom scan folders (optional)",
        description = "Semicolon- or newline-separated absolute directory paths to scan directly (e.g., /storage/usb0/DVR).",
    )

    execute {
        val bypass200Mb = bypass200MbLimitOption.value != false
        val alwaysMirror = alwaysMirrorOption.value == true
        val customRoots = customScanRootsOption.value.orEmpty().trim()
        setExtensionIsPatchIncluded(CONFIG_CLASS)

        val configMutable = mutableClassDefBy(CONFIG_CLASS)
        if (!bypass200Mb) configMutable.methods.firstOrNull { it.name == "isBypass200MbLimitDefault" }?.returnEarly(false)
        if (alwaysMirror) configMutable.methods.firstOrNull { it.name == "isAlwaysMirrorDefault" }?.returnEarly(true)
        if (customRoots.isNotEmpty()) {
            configMutable.methods.firstOrNull { it.name == "getPatchConfiguredRoots" }?.returnEarly(customRoots.replace("\r", ""))
        }

        // 1. Hook ContentResolverWrapper.<init> and HomeActivity lifecycle
        ContentResolverWrapperInitFingerprint.method.addInstruction(0, "invoke-static/range { p1 .. p1 }, $BRIDGE_CLASS->init(Landroid/content/Context;)V")
        val lifecycleMethod = HomeActivityOnStartFingerprint.methodOrNull ?: HomeActivityOnResumeFingerprint.methodOrNull
        if (lifecycleMethod != null) {
            lifecycleMethod.addInstruction(0, "invoke-static/range { p0 .. p0 }, $BRIDGE_CLASS->onActivityStarted(Landroid/app/Activity;)V")
        } else {
            PATCH_LOGGER.warning("Optional HomeActivity lifecycle hook skipped")
        }

        // 2. Hook local-media read permission helper
        runCatching {
            val permHelperRef = ContentResolverWrapperReadPermissionFingerprint.method.instructionsOrNull
                ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                ?.firstOrNull { it.returnType == "Z" && it.parameterTypes.toList() == listOf("Landroid/content/Context;") }
                ?: throw PatchException("Could not resolve local media permission helper")

            val mutablePermHelper = mutableClassDefBy(permHelperRef.definingClass).methods.firstOrNull {
                it.name == permHelperRef.name && it.returnType == "Z" && it.parameterTypes.toList() == listOf("Landroid/content/Context;")
            } ?: throw PatchException("Could not find mutable permission helper ${permHelperRef.definingClass}->${permHelperRef.name}")

            mutablePermHelper.instructionsOrNull
                ?.mapIndexedNotNull { idx, insn -> if (insn.opcode == Opcode.RETURN) idx to (insn as OneRegisterInstruction).registerA else null }
                ?.asReversed()
                ?.forEach { (retIdx, reg) ->
                    mutablePermHelper.addInstructions(retIdx, "invoke-static/range { v$reg .. v$reg }, $BRIDGE_CLASS->checkMediaReadPermission(Z)Z\nmove-result v$reg")
                }
            mutablePermHelper.addInstruction(0, "invoke-static/range { p0 .. p0 }, $BRIDGE_CLASS->init(Landroid/content/Context;)V")
        }.onFailure { PATCH_LOGGER.warning("Optional read-permission helper hook skipped: ${it.message}") }

        // 3. Redirect ContentResolver calls + fix device folders SQL + File.length() + FingerprintScanner + on-demand scanner + 200MB constants
        var redirectedCalls = 0
        var patchedDeviceFoldersSql = 0
        var patchedFingerprintScanners = 0
        var patchedFileLengths = 0
        var patchedOnDemandScanners = 0
        var bypassedMethods = 0
        var bypassedInstructions = 0
        val resolveFileLengthRef = ImmutableMethodReference(BRIDGE_CLASS, "resolveFileLength", listOf("Ljava/io/File;"), "J")

        classDefForEach { cd ->
            if (!cd.type.startsWith(EXTENSION_PREFIX)) {
                val mutableClass by lazy { mutableClassDefBy(cd) }

                // 3a. Redirect ContentResolver media calls
                if (cd.methods.any { it.hasInterceptedContentResolverCall() }) {
                    mutableClass.methods.forEach { method ->
                        val insns = method.instructionsOrNull?.toList() ?: return@forEach
                        insns.forEachIndexed { idx, insn ->
                            if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@forEachIndexed
                            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                            if (!ref.isInterceptedContentResolverMethod()) return@forEachIndexed
                            val bridgeRef = ImmutableMethodReference(BRIDGE_CLASS, ref.name, listOf(CONTENT_RESOLVER_CLASS) + ref.parameterTypes.map { it.toString() }, ref.returnType)
                            if (redirectInvokeVirtual(method, idx, insn, bridgeRef)) redirectedCalls++
                        }
                    }
                }

                // 3b. Fix O(N^2) SQLite device-folders query (CROSS JOIN)
                cd.methods.filter { m ->
                    m.returnType == "Ljava/lang/String;" && m.implementation?.instructions?.any {
                        val s = ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                        s != null && s.contains("AS Bounds") && s.contains("JOIN local_media LatestItem")
                    } == true
                }.forEach { target ->
                    val mm = mutableClass.methods.firstOrNull { it.name == target.name && it.returnType == target.returnType && it.parameterTypes == target.parameterTypes } ?: return@forEach
                    mm.instructionsOrNull
                        ?.mapIndexedNotNull { idx, insn -> if (insn.opcode == Opcode.RETURN_OBJECT) idx to (insn as OneRegisterInstruction).registerA else null }
                        ?.asReversed()
                        ?.forEach { (retIdx, reg) ->
                            mm.addInstructions(retIdx, "invoke-static/range { v$reg .. v$reg }, $BRIDGE_CLASS->optimizeDeviceFoldersSql(Ljava/lang/String;)Ljava/lang/String;\nmove-result-object v$reg")
                            patchedDeviceFoldersSql++
                        }
                }

                // 3c. SHA-1 content fingerprinting for SAF/USB OTG media
                if (cd.hasMethodReferencingString("MediaFingerprintScanner") || cd.hasMethodReferencingString("FingerprintScanner")) {
                    cd.methods.firstOrNull { m ->
                        m.returnType == "V" && m.parameterTypes.size == 3 && m.parameterTypes[0] == "Landroid/net/Uri;" &&
                            m.parameterTypes[2] == "Landroid/content/ContentValues;" &&
                            (m.referencesString("Failed to open input stream for fingerprinting, uri=%s") || m.referencesString("0-byte file found"))
                    }?.let { target ->
                        val mm = mutableClass.methods.firstOrNull { it.name == target.name && it.returnType == target.returnType && it.parameterTypes == target.parameterTypes }
                        val insns = mm?.instructionsOrNull?.toList()
                        val isEmptyIdx = insns?.indexOfFirst { insn ->
                            insn.opcode == Opcode.INVOKE_STATIC && ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                                it.definingClass == "Landroid/text/TextUtils;" && it.name == "isEmpty"
                            } == true
                        } ?: -1
                        if (mm != null && insns != null && isEmptyIdx >= 0 && isEmptyIdx + 1 < insns.size) {
                            val isEmptyInsn = insns[isEmptyIdx] as? Instruction35c
                            val moveRes = insns[isEmptyIdx + 1]
                            if (isEmptyInsn != null && moveRes.opcode == Opcode.MOVE_RESULT) {
                                val pathReg = isEmptyInsn.registerC
                                val tmpReg = (moveRes as OneRegisterInstruction).registerA
                                val regCount = mm.implementation?.registerCount ?: 0
                                if (pathReg < 16 && tmpReg < 16 && tmpReg != pathReg && regCount >= 6) {
                                    mm.addInstructions(
                                        isEmptyIdx,
                                        "move-object/from16 v$tmpReg, p1\ninvoke-static {v$tmpReg, v$pathReg}, $BRIDGE_CLASS->resolveFingerprintPath(Landroid/net/Uri;Ljava/lang/String;)Ljava/lang/String;\nmove-result-object v$pathReg",
                                    )
                                    mm.instructionsOrNull?.mapIndexedNotNull { idx, insn -> if (insn.opcode == Opcode.RETURN_VOID) idx else null }
                                        ?.asReversed()
                                        ?.forEach { retIdx ->
                                            mm.replaceInstruction(retIdx, "move-object/from16 v0, p1")
                                            mm.addInstructions(
                                                retIdx + 1,
                                                "move-object/from16 v1, p3\ninvoke-static {v0, v1}, $BRIDGE_CLASS->onFingerprintComputed(Landroid/net/Uri;Landroid/content/ContentValues;)V\nreturn-void",
                                            )
                                        }
                                    mm.addInstructions(
                                        0,
                                        """
                                            move-object/from16 v0, p1
                                            move-object/from16 v1, p3
                                            invoke-static {v0, v1}, $BRIDGE_CLASS->tryPopulateCachedFingerprint(Landroid/net/Uri;Landroid/content/ContentValues;)Z
                                            move-result v0
                                            if-eqz v0, :cond_usb_fp_miss
                                            return-void
                                            :cond_usb_fp_miss
                                            nop
                                        """.trimIndent(),
                                    )
                                    patchedFingerprintScanners++
                                }
                            }
                        }
                    }
                }

                // 3d. Fix local_media.size_bytes = 0 in AllPhotosScanConsumer File.length()
                if (cd.hasMethodReferencingString("AllPhotosScan") || cd.hasMethodReferencingString("LocalMediaInsert")) {
                    mutableClass.methods.forEach { method ->
                        val insns = method.instructionsOrNull?.toList() ?: return@forEach
                        insns.forEachIndexed { idx, insn ->
                            if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@forEachIndexed
                            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                            if (ref.definingClass == "Ljava/io/File;" && ref.name == "length" && ref.parameterTypes.isEmpty() && ref.returnType == "J") {
                                if (redirectInvokeVirtual(method, idx, insn, resolveFileLengthRef)) patchedFileLengths++
                            }
                        }
                    }
                }

                // 3e. Mark on-demand single-item MediaStoreExtension scans
                cd.methods.firstOrNull { it.referencesString("Rescanning %s because of null fingerprint requested.") }?.let { rescanM ->
                    val targetRef = rescanM.instructionsOrNull?.mapNotNull { insn ->
                        if (insn.opcode == Opcode.INVOKE_DIRECT || insn.opcode == Opcode.INVOKE_DIRECT_RANGE) {
                            (insn as? ReferenceInstruction)?.reference as? MethodReference
                        } else null
                    }?.firstOrNull { it.definingClass == cd.type && it.parameterTypes.size == 4 && it.parameterTypes[3] == "Ljava/util/Set;" }
                    val mutableHelper = targetRef?.let { ref ->
                        mutableClass.methods.firstOrNull { it.name == ref.name && it.returnType == ref.returnType && it.parameterTypes == ref.parameterTypes }
                    }
                    if (mutableHelper != null) {
                        mutableHelper.instructionsOrNull
                            ?.mapIndexedNotNull { idx, insn ->
                                if (insn.opcode == Opcode.RETURN_OBJECT || insn.opcode == Opcode.RETURN_VOID || insn.opcode == Opcode.THROW) idx else null
                            }
                            ?.asReversed()
                            ?.forEach { mutableHelper.addInstruction(it, "invoke-static {}, $BRIDGE_CLASS->exitOnDemandFingerprint()V") }
                        mutableHelper.addInstruction(0, "invoke-static {}, $BRIDGE_CLASS->enterOnDemandFingerprint()V")
                        patchedOnDemandScanners++
                    }
                }
            }

            // 4. Optional 200MB DEX constant bypass
            if (bypass200Mb && isEligible200MbSizeLimitClass(cd.type) && cd.methods.any { find200MbWideLiteralIndices(it).isNotEmpty() }) {
                mutableClassDefBy(cd).methods.forEach { method ->
                    val replaced = apply200MbBypassToMutableMethod(method)
                    if (replaced > 0) {
                        bypassedMethods++
                        bypassedInstructions += replaced
                    }
                }
            }
        }

        if (redirectedCalls == 0) throw PatchException("No ContentResolver media call sites were found to redirect")
        PATCH_LOGGER.info("Redirected $redirectedCalls ContentResolver call(s), $patchedDeviceFoldersSql SQL, $patchedFingerprintScanners FP, $patchedFileLengths File.length, $patchedOnDemandScanners on-demand, $bypassedInstructions/$bypassedMethods 200MB")
    }
}

private fun Method.hasInterceptedContentResolverCall(): Boolean = instructionsOrNull?.any { insn ->
    (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.isInterceptedContentResolverMethod() == true
} == true

private fun MethodReference.isInterceptedContentResolverMethod(): Boolean =
    definingClass == CONTENT_RESOLVER_CLASS && "$name(${parameterTypes.joinToString("")})$returnType" in INTERCEPTED_RESOLVER_SIGNATURES
