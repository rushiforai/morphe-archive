package app.viktormax3.patches.carmin

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import app.viktormax3.patches.shared.Constants.COMPATIBILITY_CARMIN
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val DOCUMENT_ACTIVITY_TYPE = "Lcom/min/car/activity/DocumentViewActivity;"
private const val EXTENSION_CLASS = "Lapp/viktormax3/extension/carmin/RedirectCacheExtension;"
private const val GET_CACHE_DIR_REF = "Landroid/content/Context;->getCacheDir()Ljava/io/File;"
private const val FILE_OUTPUT_STREAM_INIT = "Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V"
private const val CREATE_DOCUMENT_ACTION = "android.intent.action.CREATE_DOCUMENT"
private const val WINDOW_SET_FLAGS_REF = "Landroid/view/Window;->setFlags(II)V"
private const val GET_PACKAGE_INFO_REF =
    "Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;"
private const val MORPHE_SPOOF_GET_PACKAGE_INFO_REF =
    "Lapp/morphe/extension/signature/SignatureSpoof;->getPackageInfo(Landroid/content/pm/PackageManager;Ljava/lang/String;I)Landroid/content/pm/PackageInfo;"
private const val AES_CIPHER_TRANSFORM = "AES/CBC/PKCS5Padding"
private const val SHA256_ALGORITHM = "SHA-256"
private const val PACKAGE_INFO_SIGNATURES_FIELD = "Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;"
private const val INTERSTITIAL_AD_TYPE = "Lcom/google/android/gms/ads/interstitial/InterstitialAd;"
private const val BASE_AD_VIEW_TYPE = "Lcom/google/android/gms/ads/BaseAdView;"
private const val AD_REQUEST_TYPE = "Lcom/google/android/gms/ads/AdRequest;"
private const val UMP_CONSENT_INFO_TYPE = "Lcom/google/android/gms/internal/consent_sdk/zzj;"
private const val CONSENT_REQUEST_PARAMS_TYPE = "Lcom/google/android/ump/ConsentRequestParameters;"
private const val RECYCLER_ADAPTER_TYPE = "Landroidx/recyclerview/widget/RecyclerView\$Adapter;"
private const val VIEW_SET_ON_CLICK_REF = "Landroid/view/View;->setOnClickListener(Landroid/view/View\$OnClickListener;)V"
private const val MENU_INFLATE_REF = "Landroid/view/MenuInflater;->inflate(ILandroid/view/Menu;)V"
private const val FRAGMENT_STATE_PAGER_ADAPTER_TYPE = "Landroidx/fragment/app/FragmentStatePagerAdapter;"
private const val MODEL_GRID_PREF = "model-enable-grid-layout"
private const val URL_INIT_REF = "Ljava/net/URL;-><init>(Ljava/lang/String;)V"
private const val DOC_SPEC_SENTINEL = "__DOC_FIELD_SPEC__"
private const val DEFAULT_FLAGS_SENTINEL = "__DEFAULT_FLAGS__"

private val INSTALLER_METHOD_REFS = setOf(
    "Landroid/content/pm/PackageManager;->getInstallerPackageName(Ljava/lang/String;)Ljava/lang/String;",
    "Landroid/content/pm/InstallSourceInfo;->getInstallingPackageName()Ljava/lang/String;",
    "Landroid/content/pm/InstallSourceInfo;->getInitiatingPackageName()Ljava/lang/String;",
    "Landroid/content/pm/InstallSourceInfo;->getOriginatingPackageName()Ljava/lang/String;",
)

private val INTERSTITIAL_LOAD_PARAMS = listOf(
    "Landroid/content/Context;",
    "Ljava/lang/String;",
    AD_REQUEST_TYPE,
    "Lcom/google/android/gms/ads/interstitial/InterstitialAdLoadCallback;",
)

private val INTERSTITIAL_SHOW_PARAMS = listOf("Landroid/app/Activity;")

@Suppress("unused")
val redirectCachePatch = patch(
    name = "Carmin: All-in-One Patch",
    description = "Saves readable documents to /sdcard/Download/Carmin, adds long-press Share/Open menu, spoofs installer & Play Store signature, fixes notch/navbar overlap, and adds hot-configurable ad & consent toggles.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CARMIN)

    extendWith("extensions/extension.mpe")

    val installerPackageOption = stringOption(
        key = "installerPackage",
        default = "com.android.vending",
        values = mapOf(
            "Google Play Store" to "com.android.vending",
            "Huawei AppGallery" to "com.huawei.appmarket",
            "Samsung Galaxy Store" to "com.sec.android.app.samsungapps",
            "Xiaomi GetApps" to "com.xiaomi.mipicks",
        ),
        title = "Installer package name",
        description = "Package name returned to the app when querying who installed it.",
        required = true,
    )

    val fixDisplayInsetsOption = booleanOption(
        key = "fixDisplayInsets",
        default = true,
        title = "Fix fullscreen & notch/navbar overlap",
        description = "Applies safe WindowInsets and immersive bars on Android 11-15 so notch and navigation bar never cover the UI.",
        required = true,
    )

    val spoofSignatureOption = booleanOption(
        key = "spoofSignature",
        default = true,
        title = "Spoof Play Store signature",
        description = "Preserves the Play Store signing certificate for Carmin's backend AES-128 key derivation (LU/m->f / LL/a) and Firebase after re-signing.",
        required = true,
    )

    val disableFullscreenAdsOption = booleanOption(
        key = "disableFullscreenAds",
        default = true,
        title = "Disable fullscreen ads",
        description = "Default state for skipping full-screen interstitial ads (also toggleable live in app Settings).",
        required = true,
    )

    val hideBannerAdsOption = booleanOption(
        key = "hideBannerAds",
        default = true,
        title = "Hide banner ads",
        description = "Default state for hiding banner ads and collapsing their container (also toggleable live in app Settings).",
        required = true,
    )

    val skipConsentDialogOption = booleanOption(
        key = "skipConsentDialog",
        default = true,
        title = "Skip ad consent dialog",
        description = "Default state for skipping the Google UMP privacy/consent popup (also toggleable live in app Settings).",
        required = true,
    )

    val enableLongPressMenuOption = booleanOption(
        key = "enableLongPressMenu",
        default = true,
        title = "Long-press Share / Open menu",
        description = "Default state for showing a Share / Open with... quick menu when long-pressing items in the document list (also toggleable live in app Settings).",
        required = true,
    )

    val unlockProSettingsOption = booleanOption(
        key = "unlockProSettings",
        default = true,
        title = "Unlock Pro Settings & Grid",
        description = "Default state for showing Carmin's Settings menu & grid layout (dark mode, fullscreen, columns, maker/model filters) (also toggleable live in app Settings).",
        required = true,
    )

    execute {
        val spoofedInstaller = installerPackageOption.value
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.replace("\\", "\\\\")
            ?.replace("\"", "\\\"")
            ?: "com.android.vending"

        val fixDisplayInsets = fixDisplayInsetsOption.value ?: true
        val spoofSignature = spoofSignatureOption.value ?: true
        val disableFullscreenAds = disableFullscreenAdsOption.value ?: true
        val hideBannerAds = hideBannerAdsOption.value ?: true
        val skipConsentDialog = skipConsentDialogOption.value ?: true
        val enableLongPressMenu = enableLongPressMenuOption.value ?: true
        val unlockProSettings = unlockProSettingsOption.value ?: true

        val cacheClasses = mutableListOf<ClassDef>()
        val installerClasses = mutableListOf<ClassDef>()
        val windowSetupClasses = mutableListOf<ClassDef>()
        val signatureClasses = mutableListOf<ClassDef>()
        val interstitialClasses = mutableListOf<ClassDef>()
        val bannerClasses = mutableListOf<ClassDef>()
        val consentClasses = mutableListOf<ClassDef>()
        val adapterCandidates = mutableListOf<ClassDef>()
        val menuClasses = mutableListOf<ClassDef>()
        val pagerAdapterClasses = mutableListOf<ClassDef>()
        var extensionClassDef: ClassDef? = null
        var foundCryptoSignatureClass = false
        var cryptoUsesExistingSpoof = false

        // Single read-only scan across all classes so only modified classes become mutable.
        classDefForEach { classDef ->
            if (classDef.type == EXTENSION_CLASS) {
                extensionClassDef = classDef
                return@classDefForEach
            }

            val isDocumentClass = classDef.type == DOCUMENT_ACTIVITY_TYPE || (
                classDef.superclass == "Landroid/os/AsyncTask;" &&
                    classDef.fields.any { it.type == DOCUMENT_ACTIVITY_TYPE }
                )
            val isGmsInternal = classDef.type.startsWith("Lcom/google/android/gms/")
            val isMorpheSpoofHelper = classDef.type.startsWith("Lapp/morphe/extension/signature/")
            val isRecyclerAdapter = classDef.superclass == RECYCLER_ADAPTER_TYPE
            val isPagerAdapter = classDef.superclass == FRAGMENT_STATE_PAGER_ADAPTER_TYPE

            var hasCacheDirCall = false
            var hasInstallerCall = false
            var hasWindowSetup = false
            var hasGetPackageInfoCall = false
            var hasInterstitialCall = false
            var hasBannerCall = false
            var hasConsentCall = false
            var hasAdapterClickAndCast = false
            var hasMenuInflate = false
            var hasPagerGridGate = false

            for (method in classDef.methods) {
                val instructions = method.implementation?.instructions ?: continue
                var methodHasFullscreenPref = false
                var methodHasSetFlags = false
                var methodHasAes = false
                var methodHasSha256 = false
                var methodHasSignaturesField = false
                var methodHasExistingSpoof = false
                var methodHasClickListener = false
                var methodHasCheckCast = false
                var methodHasModelGridPref = false
                var methodHasContextProCheck = false
                val isOptionsMenuMethod = !isGmsInternal &&
                    !classDef.type.startsWith("Landroidx/") &&
                    method.name == "onCreateOptionsMenu" &&
                    method.parameterTypes == listOf("Landroid/view/Menu;") &&
                    method.returnType == "Z"
                val isFragmentGetter = isPagerAdapter &&
                    method.parameterTypes == listOf("I") &&
                    method.returnType == "Landroidx/fragment/app/Fragment;"

                for (instruction in instructions) {
                    if (instruction !is ReferenceInstruction) continue
                    val ref = instruction.reference
                    val refStr = ref.toString()

                    if (isDocumentClass && refStr == GET_CACHE_DIR_REF) {
                        hasCacheDirCall = true
                    }
                    if (refStr in INSTALLER_METHOD_REFS) {
                        hasInstallerCall = true
                    }
                    if (isOptionsMenuMethod && refStr == MENU_INFLATE_REF) {
                        hasMenuInflate = true
                    }
                    if (isFragmentGetter) {
                        if ((ref as? StringReference)?.string == MODEL_GRID_PREF) {
                            methodHasModelGridPref = true
                        } else if (ref is MethodReference &&
                            ref.parameterTypes == listOf("Landroid/content/Context;") &&
                            ref.returnType == "Z"
                        ) {
                            methodHasContextProCheck = true
                        }
                    }
                    if (spoofSignature && !isMorpheSpoofHelper) {
                        if (refStr == GET_PACKAGE_INFO_REF) {
                            hasGetPackageInfoCall = true
                        } else if (refStr == MORPHE_SPOOF_GET_PACKAGE_INFO_REF) {
                            methodHasExistingSpoof = true
                        }
                        if ((ref as? StringReference)?.string == AES_CIPHER_TRANSFORM) {
                            methodHasAes = true
                        } else if ((ref as? StringReference)?.string == SHA256_ALGORITHM) {
                            methodHasSha256 = true
                        } else if (refStr == PACKAGE_INFO_SIGNATURES_FIELD) {
                            methodHasSignaturesField = true
                        }
                    }
                    if (fixDisplayInsets && !isGmsInternal &&
                        method.parameterTypes == listOf("Landroidx/appcompat/app/AppCompatActivity;") &&
                        method.returnType == "V"
                    ) {
                        if ((ref as? StringReference)?.string == "fullscreen-mode") {
                            methodHasFullscreenPref = true
                        } else if (refStr == WINDOW_SET_FLAGS_REF) {
                            methodHasSetFlags = true
                        }
                    }
                    if (!isGmsInternal && ref is MethodReference) {
                        if (isInterstitialAdLoadOrShow(ref)) {
                            hasInterstitialCall = true
                        } else if (isBannerAdLoad(ref)) {
                            hasBannerCall = true
                        } else if (isConsentInfoRequest(ref)) {
                            hasConsentCall = true
                        }
                    }
                    if (isRecyclerAdapter) {
                        if (refStr == VIEW_SET_ON_CLICK_REF) {
                            methodHasClickListener = true
                        } else if (instruction.opcode == Opcode.CHECK_CAST) {
                            methodHasCheckCast = true
                        }
                    }
                }

                if (methodHasFullscreenPref && methodHasSetFlags) {
                    hasWindowSetup = true
                }
                if (methodHasAes && methodHasSha256 && methodHasSignaturesField) {
                    foundCryptoSignatureClass = true
                    if (methodHasExistingSpoof) {
                        cryptoUsesExistingSpoof = true
                    }
                }
                if (methodHasClickListener && methodHasCheckCast) {
                    hasAdapterClickAndCast = true
                }
                if (methodHasModelGridPref && methodHasContextProCheck) {
                    hasPagerGridGate = true
                }
            }

            if (hasCacheDirCall) cacheClasses += classDef
            if (hasInstallerCall) installerClasses += classDef
            if (hasWindowSetup) windowSetupClasses += classDef
            if (hasGetPackageInfoCall) signatureClasses += classDef
            if (hasInterstitialCall) interstitialClasses += classDef
            if (hasBannerCall) bannerClasses += classDef
            if (hasConsentCall) consentClasses += classDef
            if (hasAdapterClickAndCast) adapterCandidates += classDef
            if (hasMenuInflate) menuClasses += classDef
            if (hasPagerGridGate) pagerAdapterClasses += classDef
        }

        val activityClassDef = cacheClasses.firstOrNull { it.type == DOCUMENT_ACTIVITY_TYPE }
            ?: throw PatchException("Could not find $DOCUMENT_ACTIVITY_TYPE")

        val docFields = resolveDocumentDtoFields(activityClassDef, cacheClasses)

        var replacedCacheCount = 0
        var exportHookCount = 0
        var spoofedInstallerCount = 0
        var windowHookCount = 0
        var spoofedSignatureCount = 0
        var hookedInterstitialCount = 0
        var hookedBannerCount = 0
        var hookedConsentCount = 0
        var hookedDocumentListCount = 0
        var hookedMenuCount = 0
        var hookedPagerGridCount = 0

        // 1. Redirect document cache and hook readable MediaStore export.
        cacheClasses.forEach { classDef ->
            val mutableClass = mutableClassDefBy(classDef)

            mutableClass.methods.forEach { method ->
                val instructions = method.instructionsOrNull ?: return@forEach
                val indices = instructions.mapIndexedNotNull { index, instruction ->
                    if (instruction is ReferenceInstruction &&
                        instruction.reference.toString() == GET_CACHE_DIR_REF
                    ) {
                        index
                    } else {
                        null
                    }
                }

                indices.asReversed().forEach { index ->
                    val contextReg = instructions[index].registersUsed.first()
                    method.replaceInstruction(
                        index,
                        "invoke-static/range { v$contextReg .. v$contextReg }, " +
                            "$EXTENSION_CLASS->getCustomCacheDir(Landroid/content/Context;)Ljava/io/File;"
                    )
                    replacedCacheCount++
                }
            }

            val doInBackground = mutableClass.methods.firstOrNull { method ->
                mutableClass.superclass == "Landroid/os/AsyncTask;" &&
                    method.name == "doInBackground" &&
                    method.parameterTypes == listOf("[Ljava/lang/Object;") &&
                    method.instructionsOrNull?.any { instruction ->
                        instruction is ReferenceInstruction &&
                            instruction.reference.toString() == FILE_OUTPUT_STREAM_INIT
                    } == true
            }

            if (doInBackground != null) {
                doInBackground.addInstructions(
                    0,
                    """
                        move-object/from16 t0, p1
                        if-eqz t0, :skip_reg
                        array-length t1, t0
                        if-lez t1, :skip_reg
                        const/4 t1, 0x0
                        aget-object t0, t0, t1
                        instance-of t1, t0, ${docFields.dtoType}
                        if-eqz t1, :skip_reg
                        check-cast t0, ${docFields.dtoType}
                        iget-object t1, t0, ${docFields.idFieldRef}
                        iget-object t0, t0, ${docFields.nameFieldRef}
                        invoke-static { t1, t0 }, $EXTENSION_CLASS->registerDocumentName(Ljava/lang/String;Ljava/lang/String;)V
                        :skip_reg
                        nop
                    """.trimIndent()
                )

                val activityField = mutableClass.fields.first { it.type == DOCUMENT_ACTIVITY_TYPE }
                val activityFieldRef = "${activityField.definingClass}->${activityField.name}:${activityField.type}"

                val onPostExecute = mutableClass.methods.firstOrNull { method ->
                    method.name == "onPostExecute" &&
                        method.parameterTypes == listOf("Ljava/lang/Object;")
                } ?: throw PatchException("Could not find onPostExecute(Object) on ${mutableClass.type}")

                onPostExecute.addInstructions(
                    0,
                    """
                        move-object/from16 t0, p0
                        iget-object t0, t0, $activityFieldRef
                        move-object/from16 t1, p1
                        invoke-static { t0, t1 }, $EXTENSION_CLASS->exportToDownloadsAsync(Landroid/content/Context;Ljava/lang/Object;)V
                    """.trimIndent()
                )
                exportHookCount++
            }
        }

        // 2. Spoof installer package name results across the app and SDK wrappers.
        installerClasses.forEach { classDef ->
            val mutableClass = mutableClassDefBy(classDef)

            mutableClass.methods.forEach { method ->
                val instructions = method.instructionsOrNull ?: return@forEach
                val resultIndices = instructions.mapIndexedNotNull { index, instruction ->
                    if (instruction is ReferenceInstruction &&
                        instruction.reference.toString() in INSTALLER_METHOD_REFS
                    ) {
                        val next = instructions.getOrNull(index + 1)
                        if (next != null && (
                            next.opcode == Opcode.MOVE_RESULT_OBJECT ||
                                next.opcode == Opcode.CONST_STRING ||
                                next.opcode == Opcode.CONST_STRING_JUMBO
                            )
                        ) {
                            index + 1
                        } else {
                            null
                        }
                    } else {
                        null
                    }
                }

                resultIndices.asReversed().forEach { resultIndex ->
                    val reg = (instructions[resultIndex] as OneRegisterInstruction).registerA
                    method.replaceInstruction(
                        resultIndex,
                        "const-string v$reg, \"$spoofedInstaller\""
                    )
                    spoofedInstallerCount++
                }
            }
        }

        // 3. Fix edge-to-edge / fullscreen notch & navbar overlap in all activities.
        if (fixDisplayInsets) {
            windowSetupClasses.forEach { classDef ->
                val mutableClass = mutableClassDefBy(classDef)
                mutableClass.methods.forEach { method ->
                    val instructions = method.instructionsOrNull ?: return@forEach
                    val hasFullscreenPref = instructions.any {
                        it is ReferenceInstruction && (it.reference as? StringReference)?.string == "fullscreen-mode"
                    }
                    val hasSetFlags = instructions.any {
                        it is ReferenceInstruction && it.reference.toString() == WINDOW_SET_FLAGS_REF
                    }
                    if (!hasFullscreenPref || !hasSetFlags) return@forEach

                    // Hook at index 0 before the original method overwrites p0 with Window from getWindow().
                    method.addInstructions(
                        0,
                        """
                            move-object/from16 t0, p0
                            invoke-static { t0 }, $EXTENSION_CLASS->fixDisplayAndInsets(Landroid/app/Activity;)V
                        """.trimIndent()
                    )
                    windowHookCount++
                }
            }

            if (windowHookCount == 0) {
                throw PatchException("Could not find Carmin fullscreen/window setup helper to fix insets")
            }
        }

        // 4. Spoof Play Store signing certificate for Carmin's backend AES-128 key & Firebase.
        if (spoofSignature) {
            if (!foundCryptoSignatureClass) {
                throw PatchException("Could not find Carmin AES signature key derivation class")
            }

            signatureClasses.forEach { classDef ->
                val mutableClass = mutableClassDefBy(classDef)

                mutableClass.methods.forEach { method ->
                    val instructions = method.instructionsOrNull ?: return@forEach
                    val indices = instructions.mapIndexedNotNull { index, instruction ->
                        if (instruction is ReferenceInstruction &&
                            instruction.reference.toString() == GET_PACKAGE_INFO_REF
                        ) {
                            index
                        } else {
                            null
                        }
                    }

                    indices.asReversed().forEach { index ->
                        replaceInvokeWithStatic(
                            method,
                            index,
                            instructions[index],
                            "$EXTENSION_CLASS->getPackageInfo(Landroid/content/pm/PackageManager;Ljava/lang/String;I)Landroid/content/pm/PackageInfo;"
                        )
                        spoofedSignatureCount++
                    }
                }
            }

            if (spoofedSignatureCount == 0 && !cryptoUsesExistingSpoof) {
                throw PatchException("No getPackageInfo() calls were replaced for signature spoofing")
            }
        }

        // 5. Route fullscreen ads, banners, and UMP consent through hot-configurable extension controls.
        interstitialClasses.forEach { classDef ->
            val mutableClass = mutableClassDefBy(classDef)
            mutableClass.methods.forEach { method ->
                val instructions = method.instructionsOrNull ?: return@forEach
                val indices = instructions.mapIndexedNotNull { index, instruction ->
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null && isInterstitialAdLoadOrShow(ref)) index else null
                }
                indices.asReversed().forEach { index ->
                    val instruction = instructions[index]
                    val ref = (instruction as ReferenceInstruction).reference as MethodReference
                    val target = if (ref.parameterTypes == INTERSTITIAL_LOAD_PARAMS) {
                        "$EXTENSION_CLASS->loadInterstitialAd(Landroid/content/Context;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V"
                    } else {
                        "$EXTENSION_CLASS->showInterstitialAd(Ljava/lang/Object;Landroid/app/Activity;)V"
                    }
                    replaceInvokeWithStatic(method, index, instruction, target)
                    hookedInterstitialCount++
                }
            }
        }

        bannerClasses.forEach { classDef ->
            val mutableClass = mutableClassDefBy(classDef)
            mutableClass.methods.forEach { method ->
                val instructions = method.instructionsOrNull ?: return@forEach
                val indices = instructions.mapIndexedNotNull { index, instruction ->
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null && isBannerAdLoad(ref)) index else null
                }
                indices.asReversed().forEach { index ->
                    replaceInvokeWithStatic(
                        method,
                        index,
                        instructions[index],
                        "$EXTENSION_CLASS->loadBannerAd(Landroid/view/View;Ljava/lang/Object;)V"
                    )
                    hookedBannerCount++
                }
            }
        }

        consentClasses.forEach { classDef ->
            val mutableClass = mutableClassDefBy(classDef)
            mutableClass.methods.forEach { method ->
                val instructions = method.instructionsOrNull ?: return@forEach
                val indices = instructions.mapIndexedNotNull { index, instruction ->
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null && isConsentInfoRequest(ref)) index else null
                }
                indices.asReversed().forEach { index ->
                    replaceInvokeWithStatic(
                        method,
                        index,
                        instructions[index],
                        "$EXTENSION_CLASS->requestConsentInfoUpdate(Ljava/lang/Object;Landroid/app/Activity;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V"
                    )
                    hookedConsentCount++
                }
            }
        }

        // 6. Attach long-press Share / Open with... menu to document list items.
        adapterCandidates.forEach { classDef ->
            val mutableClass = mutableClassDefBy(classDef)
            mutableClass.methods.forEach { method ->
                val instructions = method.instructionsOrNull ?: return@forEach
                val checkCastIndex = instructions.indexOfFirst { instruction ->
                    instruction.opcode == Opcode.CHECK_CAST &&
                        (instruction as? ReferenceInstruction)?.reference.toString() == docFields.dtoType
                }
                if (checkCastIndex < 0) return@forEach

                val clickIndices = instructions.mapIndexedNotNull { index, instruction ->
                    if (index > checkCastIndex &&
                        instruction is ReferenceInstruction &&
                        instruction.reference.toString() == VIEW_SET_ON_CLICK_REF
                    ) {
                        index
                    } else {
                        null
                    }
                }
                if (clickIndices.isEmpty()) return@forEach

                val dtoReg = (instructions[checkCastIndex] as OneRegisterInstruction).registerA
                clickIndices.asReversed().forEach { index ->
                    val clickRegs = instructions[index].registersUsed
                    if (clickRegs.size != 2 || clickRegs.any { it > 15 } || dtoReg > 15) {
                        throw PatchException("Unexpected register layout in ${mutableClass.type}->${method.name}")
                    }
                    method.replaceInstruction(
                        index,
                        "invoke-static { v${clickRegs[0]}, v${clickRegs[1]}, v$dtoReg }, " +
                            "$EXTENSION_CLASS->bindDocumentRow(Landroid/view/View;Landroid/view/View\$OnClickListener;Ljava/lang/Object;)V"
                    )
                    hookedDocumentListCount++
                }
            }
        }

        // 7. Add live Patch Settings entry to toolbar overflow menu (available to all users).
        menuClasses.forEach { classDef ->
            val mutableClass = mutableClassDefBy(classDef)
            mutableClass.methods.forEach { method ->
                if (method.name != "onCreateOptionsMenu") return@forEach
                val instructions = method.instructionsOrNull ?: return@forEach
                val indices = instructions.mapIndexedNotNull { index, instruction ->
                    if (instruction is ReferenceInstruction &&
                        instruction.reference.toString() == MENU_INFLATE_REF
                    ) {
                        index
                    } else {
                        null
                    }
                }
                indices.asReversed().forEach { index ->
                    replaceInvokeWithStatic(
                        method,
                        index,
                        instructions[index],
                        "$EXTENSION_CLASS->inflateToolbarMenu(Landroid/view/MenuInflater;ILandroid/view/Menu;)V"
                    )
                    hookedMenuCount++
                }
            }
        }

        // 8. Route WiringActivity pager grid checks through hot-configurable Pro Settings toggle.
        pagerAdapterClasses.forEach { classDef ->
            val mutableClass = mutableClassDefBy(classDef)
            mutableClass.methods.forEach { method ->
                if (method.parameterTypes != listOf("I") ||
                    method.returnType != "Landroidx/fragment/app/Fragment;"
                ) {
                    return@forEach
                }
                val instructions = method.instructionsOrNull ?: return@forEach
                val hasModelGridPref = instructions.any {
                    it is ReferenceInstruction && (it.reference as? StringReference)?.string == MODEL_GRID_PREF
                }
                if (!hasModelGridPref) return@forEach

                val indices = instructions.mapIndexedNotNull { index, instruction ->
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null &&
                        ref.definingClass != EXTENSION_CLASS &&
                        ref.parameterTypes == listOf("Landroid/content/Context;") &&
                        ref.returnType == "Z" &&
                        (instruction.opcode == Opcode.INVOKE_STATIC || instruction.opcode == Opcode.INVOKE_STATIC_RANGE)
                    ) {
                        index
                    } else {
                        null
                    }
                }
                indices.asReversed().forEach { index ->
                    replaceInvokeWithStatic(
                        method,
                        index,
                        instructions[index],
                        "$EXTENSION_CLASS->shouldUnlockProSettings(Landroid/content/Context;)Z"
                    )
                    hookedPagerGridCount++
                }
            }
        }

        // 9. Inject resolved DocumentDto field names and patch defaults into RedirectCacheExtension.
        val extDef = extensionClassDef
            ?: throw PatchException("Could not find $EXTENSION_CLASS")
        val mutableExt = mutableClassDefBy(extDef)
        val docSpecValue = "${docFields.idFieldName}|${docFields.nameFieldName}|${docFields.extFieldName}|${docFields.urlFieldName}"
        val flagSpecValue = listOf(
            hideBannerAds,
            disableFullscreenAds,
            skipConsentDialog,
            enableLongPressMenu,
            unlockProSettings,
        ).joinToString("|") { if (it) "1" else "0" }

        var replacedSpecCount = 0
        mutableExt.methods.forEach { method ->
            val instructions = method.instructionsOrNull ?: return@forEach
            instructions.forEachIndexed { index, instruction ->
                if (instruction !is ReferenceInstruction) return@forEachIndexed
                val str = (instruction.reference as? StringReference)?.string ?: return@forEachIndexed
                val reg = (instruction as? OneRegisterInstruction)?.registerA ?: return@forEachIndexed
                when (str) {
                    DOC_SPEC_SENTINEL -> {
                        method.replaceInstruction(index, "const-string v$reg, \"$docSpecValue\"")
                        replacedSpecCount++
                    }
                    DEFAULT_FLAGS_SENTINEL -> {
                        method.replaceInstruction(index, "const-string v$reg, \"$flagSpecValue\"")
                        replacedSpecCount++
                    }
                }
            }
        }

        if (replacedSpecCount < 2) {
            throw PatchException("Failed to inject extension metadata constants ($replacedSpecCount)")
        }
        if (replacedCacheCount == 0) {
            throw PatchException("No getCacheDir() calls were replaced in DocumentViewActivity or its AsyncTasks")
        }
        if (exportHookCount == 0) {
            throw PatchException("No downloader AsyncTask hooks were installed")
        }
        if (spoofedInstallerCount == 0) {
            throw PatchException("No installer source calls were found to spoof")
        }
        if (hookedInterstitialCount == 0) {
            throw PatchException("Could not find any InterstitialAd load/show calls")
        }
        if (hookedBannerCount == 0) {
            throw PatchException("Could not find any BaseAdView banner load calls")
        }
        if (hookedConsentCount == 0) {
            throw PatchException("Could not find UMP ConsentInformation request call")
        }
        if (hookedDocumentListCount == 0) {
            throw PatchException("Could not find document list adapter click handler")
        }
        if (hookedMenuCount == 0) {
            throw PatchException("Could not find toolbar options menu inflate call")
        }
        if (hookedPagerGridCount == 0) {
            throw PatchException("Could not find pager adapter Pro grid check")
        }
    }
}

private fun replaceInvokeWithStatic(
    method: MutableMethod,
    index: Int,
    instruction: Instruction,
    targetMethodRef: String,
) {
    val regs = instruction.registersUsed
    val replacement = if (instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE ||
        instruction.opcode == Opcode.INVOKE_STATIC_RANGE
    ) {
        "invoke-static/range { v${regs.first()} .. v${regs.last()} }, $targetMethodRef"
    } else {
        "invoke-static { ${regs.joinToString(", ") { "v$it" }} }, $targetMethodRef"
    }
    method.replaceInstruction(index, replacement)
}

private fun isInterstitialAdLoadOrShow(ref: MethodReference): Boolean =
    ref.definingClass == INTERSTITIAL_AD_TYPE &&
        ref.returnType == "V" &&
        (ref.parameterTypes == INTERSTITIAL_LOAD_PARAMS || ref.parameterTypes == INTERSTITIAL_SHOW_PARAMS)

private fun isBannerAdLoad(ref: MethodReference): Boolean =
    ref.definingClass == BASE_AD_VIEW_TYPE &&
        ref.returnType == "V" &&
        ref.parameterTypes == listOf(AD_REQUEST_TYPE)

private fun isConsentInfoRequest(ref: MethodReference): Boolean =
    ref.definingClass == UMP_CONSENT_INFO_TYPE &&
        ref.returnType == "V" &&
        ref.parameterTypes.size == 4 &&
        ref.parameterTypes[1] == CONSENT_REQUEST_PARAMS_TYPE

private data class DocumentDtoFields(
    val dtoType: String,
    val idFieldRef: String,
    val nameFieldRef: String,
    val idFieldName: String,
    val nameFieldName: String,
    val extFieldName: String,
    val urlFieldName: String,
)

/**
 * Discovers the obfuscated DocumentDto class and its `id`, `name`, `ext`, and `url` String fields
 * from DocumentViewActivity and its PDF downloader AsyncTask.
 */
private fun resolveDocumentDtoFields(
    activityClassDef: ClassDef,
    cacheClasses: List<ClassDef>,
): DocumentDtoFields {
    for (method in activityClassDef.methods) {
        val instructions = method.implementation?.instructions?.toList() ?: continue
        val createDocIndex = instructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? StringReference)?.string == CREATE_DOCUMENT_ACTION
        }
        if (createDocIndex < 0) continue

        val activityDtoField = instructions
            .drop(createDocIndex)
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .firstOrNull { it.definingClass == DOCUMENT_ACTIVITY_TYPE }
            ?: continue

        val dtoType = activityDtoField.type

        val idField = instructions
            .take(createDocIndex)
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .firstOrNull { it.definingClass == dtoType && it.type == "Ljava/lang/String;" }
            ?: continue

        val nameField = instructions
            .drop(createDocIndex)
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .firstOrNull { it.definingClass == dtoType && it.type == "Ljava/lang/String;" }
            ?: continue

        val (extField, urlField) = resolveExtAndUrlFields(dtoType, idField.name, cacheClasses)

        return DocumentDtoFields(
            dtoType = dtoType,
            idFieldRef = "${idField.definingClass}->${idField.name}:${idField.type}",
            nameFieldRef = "${nameField.definingClass}->${nameField.name}:${nameField.type}",
            idFieldName = idField.name,
            nameFieldName = nameField.name,
            extFieldName = extField.name,
            urlFieldName = urlField.name,
        )
    }

    throw PatchException("Could not resolve DocumentDto fields from $DOCUMENT_ACTIVITY_TYPE")
}

private fun resolveExtAndUrlFields(
    dtoType: String,
    idFieldName: String,
    cacheClasses: List<ClassDef>,
): Pair<FieldReference, FieldReference> {
    for (classDef in cacheClasses) {
        if (classDef.superclass != "Landroid/os/AsyncTask;") continue
        for (method in classDef.methods) {
            if (method.name != "doInBackground") continue
            val instructions = method.implementation?.instructions?.toList() ?: continue
            val urlInitIndex = instructions.indexOfFirst { instruction ->
                instruction is ReferenceInstruction && instruction.reference.toString() == URL_INIT_REF
            }
            if (urlInitIndex < 0) continue

            val dtoReads = instructions
                .take(urlInitIndex)
                .filter { it.opcode == Opcode.IGET_OBJECT }
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                .filter { it.definingClass == dtoType && it.type == "Ljava/lang/String;" }

            val urlField = dtoReads.lastOrNull() ?: continue
            val extField = dtoReads.firstOrNull {
                it.name != idFieldName && it.name != urlField.name
            } ?: continue

            return extField to urlField
        }
    }

    throw PatchException("Could not resolve ext/url fields on $dtoType")
}
