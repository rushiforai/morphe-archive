/*
 * GmsCore (Morphe MicroG 8) support for Google Voice.
 *
 * Based on the GmsCore support patch of Morphe (https://github.com/MorpheApp/morphe-patches),
 * itself forked from ReVanced. GPLv3.
 *
 * Why this is needed: a patched app is signed with a different key, so real Google Play Services
 * refuses to sign it in. This patch points the app at Morphe MicroG 8 (package app.morphe.android.gms)
 * instead, tells MicroG to present the app to Google as the real, Google-signed Voice, and ties
 * Firebase's cached push-token version to MicroG's firstInstallTime (Morphe PR #7036).
 */

package app.flip.patches.voice

import app.flip.patches.voice.Constants.COMPATIBILITY_GOOGLE_VOICE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private const val MICROG_SUPPORT = "Lapp/flip/microg/MicroGSupport;"
private const val CALL_STYLE_GUARD = "Lapp/flip/microg/CallStyleCrashGuard;"

/** play-services-basement: GooglePlayServicesUtilLight.isGooglePlayServicesAvailable (checks the GMS signature). */
internal object GooglePlayUtilityFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("L", "I"),
    filters = listOf(
        string("MetadataValueReader"),
        string("This should never happen."),
        string("com.google.android.gms"),
    ),
)

/** firebase-installations: builds the HttpURLConnection with the app's package and certificate headers. */
internal object FirebaseInstallationsConnectionFingerprint : Fingerprint(
    returnType = "Ljava/net/HttpURLConnection;",
    filters = listOf(
        string("X-Android-Package"),
        string("X-Android-Cert"),
        string("x-goog-api-key"),
    ),
)

/** play-services-basement: throws "Google Play Services not available". */
internal object ServiceCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "I"),
    strings = listOf("Google Play Services not available"),
)

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Lets Voice sign in and get calls/texts without root by using Morphe MicroG 8 " +
        "(app.morphe.android.gms) instead of Google Play Services. Also gives the app its own " +
        "package name, ties Firebase push tokens to MicroG's install time, and warns if MicroG 8 is missing.",
) {
    compatibleWith(COMPATIBILITY_GOOGLE_VOICE)

    extendWith("extensions/microg.mpe")

    val packageNameOption = stringOption(
        key = "packageName",
        default = DEFAULT_PATCHED_PACKAGE,
        title = "Package name",
        description = "Package name the patched app is installed under.",
        required = true,
    ) { it != null && it.matches(Regex("^[a-z]\\w*(\\.[a-z]\\w*)+$")) && it != VOICE_PACKAGE }

    execute {
        val toPackage = packageNameOption.value!!

        // Must run before "com.google.android.gms" strings are renamed below.
        GooglePlayUtilityFingerprint.method.returnEarly(0)
        ServiceCheckFingerprint.method.returnEarly()

        // region Bytecode string replacements.

        fun replaceStrings(from: String, to: String) {
            string(from).matchAllMethodIndicesForEach(requireMatches = false) { index ->
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                replaceInstruction(
                    index,
                    BuilderInstruction21c(Opcode.CONST_STRING, register, ImmutableStringReference(to)),
                )
            }
        }

        val exact = linkedMapOf(
            "com.google" to GMS_VENDOR,
            "com.google.android.gms" to GMS_PACKAGE,
            // Voice's own provider and package checks.
            "com.google.android.apps.voice.fileprovider" to "$toPackage.fileprovider",
            VOICE_PACKAGE to toPackage,
        )
        (GmsConstants.PERMISSIONS + GmsConstants.ACTIONS + GmsConstants.AUTHORITIES).forEach {
            exact[it] = it.replace("com.google", GMS_VENDOR)
        }
        exact.forEach { (from, to) -> replaceStrings(from, to) }

        string("content://", StringComparisonType.STARTS_WITH)
            .matchAllMethodIndicesForEach(requireMatches = false) { index ->
                val instruction = getInstruction<ReferenceInstruction>(index)
                val value = (instruction.reference as StringReference).string
                val authority = GmsConstants.AUTHORITIES.firstOrNull { value.startsWith("content://$it") }
                    ?: return@matchAllMethodIndicesForEach
                replaceInstruction(
                    index,
                    BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        (instruction as OneRegisterInstruction).registerA,
                        ImmutableStringReference(
                            value.replace(
                                "content://$authority",
                                "content://" + authority.replace("com.google", GMS_VENDOR),
                            ),
                        ),
                    ),
                )
            }

        // endregion

        // region Firebase Installations.
        // Firebase sends the app's package name and signing-key SHA-1 to firebaseinstallations.googleapis.com,
        // and Voice's API key only accepts the real ones. Without this, there is no FCM token,
        // so no push and no incoming calls.
        FirebaseInstallationsConnectionFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()

            // Every Context.getPackageName() result in this method becomes the original package name.
            instructions.withIndex().reversed().forEach { (index, instruction) ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEach
                if (ref.name != "getPackageName" || ref.parameterTypes.isNotEmpty()) return@forEach
                val next = instructions.getOrNull(index + 1) ?: return@forEach
                if (next.opcode != Opcode.MOVE_RESULT_OBJECT) return@forEach
                replaceInstruction(
                    index + 1,
                    BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        (next as OneRegisterInstruction).registerA,
                        ImmutableStringReference(VOICE_PACKAGE),
                    ),
                )
            }

            // The value passed with the "X-Android-Cert" header becomes Google's certificate SHA-1.
            val certKeyIndex = instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "X-Android-Cert"
            }
            val addIndex = (certKeyIndex until instructions.size).first { i ->
                val ref = (instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
                ref?.name == "addRequestProperty"
            }
            val valueRegister = (instructions[addIndex] as FiveRegisterInstruction).registerE
            addInstruction(addIndex, "const-string v$valueRegister, \"${VOICE_SIGNATURE.uppercase()}\"")
        }
        // endregion

        // region Firebase push-token cache invalidation on MicroG install/reinstall (Morphe PR #7036).
        // Ties cached token appVersion to Morphe MicroG 8's firstInstallTime so upgrading from
        // MicroG 7 or reinstalling MicroG 8 forces an immediate token refresh instead of waiting 7 days.
        fun methodMatchesSignature(
            candidate: com.android.tools.smali.dexlib2.iface.Method,
            target: com.android.tools.smali.dexlib2.iface.Method,
        ): Boolean =
            candidate.name == target.name &&
                candidate.returnType == target.returnType &&
                candidate.parameterTypes == target.parameterTypes

        val tokenClasses = linkedSetOf<String>()
        val encodeTokenClasses = classDefByStrings("Failed to encode token: ")
        val parseTokenClasses = classDefByStrings("Failed to parse token: ")
        arrayOf("FirebaseMessaging", "FirebaseInstanceId").forEach { logTag ->
            encodeTokenClasses.forEach { classDef ->
                val edits = mutableListOf<Pair<com.android.tools.smali.dexlib2.iface.Method, Pair<Int, String>>>()
                classDef.methods.forEach { method ->
                    if (method.returnType != "V") return@forEach
                    val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                    val strings = instructions.mapNotNull {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                    }.toSet()
                    if ("appVersion" !in strings || "Failed to encode token: " !in strings || logTag !in strings) {
                        return@forEach
                    }
                    // Work backwards if multiple occurrences existed (typically one).
                    for (i in instructions.indices.reversed()) {
                        val s = ((instructions[i] as? ReferenceInstruction)?.reference as? StringReference)?.string
                        if (s != "appVersion") continue
                        val putIdx = (i + 1 until minOf(i + 5, instructions.size)).firstOrNull { j ->
                            val ref = (instructions[j] as? ReferenceInstruction)?.reference as? MethodReference
                                ?: return@firstOrNull false
                            ref.definingClass == "Lorg/json/JSONObject;" &&
                                ref.name == "put" &&
                                ref.parameterTypes.size == 2 &&
                                ref.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                                ref.parameterTypes[1].toString() == "Ljava/lang/Object;"
                        } ?: continue
                        val versionReg = when (val insn = instructions[putIdx]) {
                            is FiveRegisterInstruction -> insn.registerE
                            is RegisterRangeInstruction -> insn.startRegister + 2
                            else -> continue
                        }
                        val smali = """
                            invoke-static/range { v$versionReg .. v$versionReg }, $MICROG_SUPPORT->getPushTokenVersion(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$versionReg
                        """.trimIndent()
                        edits.add(method to (putIdx to smali))
                        break
                    }
                }
                if (edits.isNotEmpty()) {
                    val mutableClass = mutableClassDefBy(classDef)
                    edits.forEach { (target, edit) ->
                        val mutableMethod = mutableClass.methods.firstOrNull { methodMatchesSignature(it, target) }
                            ?: return@forEach
                        mutableMethod.addInstructions(edit.first, edit.second)
                    }
                }
            }

            parseTokenClasses.forEach { classDef ->
                classDef.methods.forEach { method ->
                    if (!method.returnType.startsWith("L")) return@forEach
                    val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                    val strings = instructions.mapNotNull {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                    }.toSet()
                    if ("appVersion" !in strings || "Failed to parse token: " !in strings || logTag !in strings) {
                        return@forEach
                    }
                    tokenClasses.add(method.returnType)
                }
            }
        }

        if (tokenClasses.isNotEmpty()) {
            val tokenClassSet = tokenClasses.toSet()
            classDefForEach { classDef ->
                val classEdits = mutableListOf<Pair<com.android.tools.smali.dexlib2.iface.Method, List<Pair<Int, String>>>>()
                classDef.methods.forEach { method ->
                    val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                    val replacements = mutableListOf<Pair<Int, String>>()
                    instructions.forEachIndexed { idx, insn ->
                        if (insn.opcode != Opcode.SGET_WIDE) return@forEachIndexed
                        val fieldRef = (insn as? ReferenceInstruction)?.reference as? FieldReference
                            ?: return@forEachIndexed
                        if (fieldRef.definingClass !in tokenClassSet || fieldRef.type != "J") {
                            return@forEachIndexed
                        }
                        val eqIdx = (idx + 1 until minOf(idx + 8, instructions.size)).firstOrNull { j ->
                            val call = instructions[j]
                            if (call.opcode != Opcode.INVOKE_VIRTUAL && call.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                                return@firstOrNull false
                            }
                            val mRef = (call as? ReferenceInstruction)?.reference as? MethodReference
                                ?: return@firstOrNull false
                            mRef.definingClass == "Ljava/lang/String;" &&
                                mRef.name == "equals" &&
                                mRef.parameterTypes.size == 1 &&
                                mRef.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
                                mRef.returnType == "Z"
                        } ?: return@forEachIndexed
                        val smali = when (val eqInsn = instructions[eqIdx]) {
                            is FiveRegisterInstruction ->
                                "invoke-static { v${eqInsn.registerC}, v${eqInsn.registerD} }, " +
                                    "$MICROG_SUPPORT->isPushTokenVersionCurrent(Ljava/lang/String;Ljava/lang/String;)Z"
                            is RegisterRangeInstruction ->
                                "invoke-static/range { v${eqInsn.startRegister} .. v${eqInsn.startRegister + 1} }, " +
                                    "$MICROG_SUPPORT->isPushTokenVersionCurrent(Ljava/lang/String;Ljava/lang/String;)Z"
                            else -> return@forEachIndexed
                        }
                        replacements.add(eqIdx to smali)
                    }
                    if (replacements.isNotEmpty()) {
                        classEdits.add(method to replacements.distinctBy { it.first }.sortedByDescending { it.first })
                    }
                }
                if (classEdits.isNotEmpty()) {
                    val mutableClass = mutableClassDefBy(classDef)
                    classEdits.forEach { (target, replacements) ->
                        val mutableMethod = mutableClass.methods.firstOrNull { methodMatchesSignature(it, target) }
                            ?: return@forEach
                        replacements.forEach { (idx, smali) ->
                            mutableMethod.replaceInstruction(idx, smali)
                        }
                    }
                }
            }
        }
        // endregion

        // region Optional GNP / Chime request header spoofing (Morphe PR #5145).
        // Safely no-ops if this Voice build does not contain GNP registration headers.
        val originalSigUpper = VOICE_SIGNATURE.uppercase()
        listOf(
            "One of Account Name, Zwieback or API Key must be set.",
            "One of Account representation or API Key must be set.",
        ).forEach { marker ->
            classDefByStrings(marker).forEach { classDef ->
                val classEdits = mutableListOf<Pair<com.android.tools.smali.dexlib2.iface.Method, List<Pair<Int, String>>>>()
                classDef.methods.forEach { method ->
                    val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                    val pending = mutableListOf<Pair<Int, String>>()
                    instructions.forEachIndexed { idx, insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                        if (ref.definingClass != "Landroid/content/Context;" ||
                            ref.name != "getPackageName" ||
                            ref.parameterTypes.isNotEmpty()
                        ) {
                            return@forEachIndexed
                        }
                        val movePkgIdx = idx + 1
                        val movePkg = instructions.getOrNull(movePkgIdx) ?: return@forEachIndexed
                        if (movePkg.opcode != Opcode.MOVE_RESULT_OBJECT) return@forEachIndexed
                        val pkgHeaderIdx = (movePkgIdx + 1 until minOf(movePkgIdx + 5, instructions.size)).firstOrNull { j ->
                            val m = (instructions[j] as? ReferenceInstruction)?.reference as? MethodReference
                                ?: return@firstOrNull false
                            m.returnType == "V" &&
                                m.parameterTypes.size == 2 &&
                                m.parameterTypes[1].toString() == "Ljava/lang/String;"
                        } ?: return@forEachIndexed
                        val certHeaderIdx = (pkgHeaderIdx + 1 until minOf(pkgHeaderIdx + 7, instructions.size)).firstOrNull { j ->
                            val m = (instructions[j] as? ReferenceInstruction)?.reference as? MethodReference
                                ?: return@firstOrNull false
                            m.returnType == "V" &&
                                m.parameterTypes.size == 2 &&
                                m.parameterTypes[1].toString() == "Ljava/lang/String;"
                        } ?: return@forEachIndexed

                        val pkgReg = (movePkg as OneRegisterInstruction).registerA
                        val certReg = when (val cInsn = instructions[certHeaderIdx]) {
                            is FiveRegisterInstruction -> cInsn.registerE
                            is RegisterRangeInstruction -> cInsn.startRegister + 2
                            else -> return@forEachIndexed
                        }
                        pending.add((movePkgIdx + 1) to "const-string v$pkgReg, \"$VOICE_PACKAGE\"")
                        pending.add(certHeaderIdx to "const-string v$certReg, \"$originalSigUpper\"")
                    }
                    if (pending.isNotEmpty()) {
                        classEdits.add(method to pending.sortedByDescending { it.first })
                    }
                }
                if (classEdits.isNotEmpty()) {
                    val mutableClass = mutableClassDefBy(classDef)
                    classEdits.forEach { (target, pending) ->
                        val mutableMethod = mutableClass.methods.firstOrNull { methodMatchesSignature(it, target) }
                            ?: return@forEach
                        pending.forEach { (idx, smali) ->
                            mutableMethod.addInstruction(idx, smali)
                        }
                    }
                }
            }
        }
        // endregion

        // region Android 14+ CallStyle foreground-service/notification crash guard
        // and GServices android_id query interceptor (fixes multi-device SIP ID collisions).
        // Prevents CallForegroundService crashes when detaching ongoing CallStyle notifications
        // without a fullScreenIntent (e.g. -4300 on ONGOING_CALL_V2) or updating them outside FGS.
        val superMap = HashMap<String, String?>()
        classDefForEach { classDef ->
            superMap[classDef.type] = classDef.superclass
        }
        val frameworkServiceRoots = setOf(
            "Landroid/app/Service;",
            "Landroid/app/IntentService;",
            "Landroid/app/job/JobService;",
            "Landroid/service/notification/NotificationListenerService;",
            "Landroid/telecom/ConnectionService;",
            "Landroid/telecom/InCallService;",
            "Landroid/service/chooser/ChooserTargetService;",
        )
        val contentResolverRoot = "Landroid/content/ContentResolver;"
        val providerClientRoot = "Landroid/content/ContentProviderClient;"
        val serviceClasses = HashSet<String>(frameworkServiceRoots)
        val contentResolverClasses = hashSetOf(contentResolverRoot)
        val providerClientClasses = hashSetOf(providerClientRoot)
        superMap.keys.forEach { type ->
            var cur: String? = type
            var steps = 0
            while (cur != null && steps < 32) {
                if (cur in frameworkServiceRoots) {
                    serviceClasses.add(type)
                    break
                }
                if (cur == contentResolverRoot) {
                    contentResolverClasses.add(type)
                    break
                }
                if (cur == providerClientRoot) {
                    providerClientClasses.add(type)
                    break
                }
                cur = superMap[cur]
                steps++
            }
        }
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/flip/")) return@classDefForEach
            val classEdits = mutableListOf<Pair<com.android.tools.smali.dexlib2.iface.Method, List<Pair<Int, String>>>>()
            classDef.methods.forEach { method ->
                val isServiceOverride = classDef.type in serviceClasses &&
                    !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    (method.name == "startForeground" || method.name == "stopForeground")
                val isQueryOverride = (classDef.type in contentResolverClasses ||
                    classDef.type in providerClientClasses) &&
                    !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.name == "query"
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                val replacements = mutableListOf<Pair<Int, String>>()
                instructions.forEachIndexed { idx, insn ->
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                        return@forEachIndexed
                    }
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@forEachIndexed
                    val params = ref.parameterTypes.joinToString("")
                    var targetClass = CALL_STYLE_GUARD
                    val targetMethod = when {
                        !isServiceOverride &&
                            ref.returnType == "V" &&
                            ref.definingClass == "Landroid/app/NotificationManager;" &&
                            ref.name == "notify" ->
                            when (params) {
                                "ILandroid/app/Notification;" ->
                                    "notify(Landroid/app/NotificationManager;ILandroid/app/Notification;)V"
                                "Ljava/lang/String;ILandroid/app/Notification;" ->
                                    "notify(Landroid/app/NotificationManager;Ljava/lang/String;ILandroid/app/Notification;)V"
                                else -> null
                            }
                        !isServiceOverride &&
                            ref.returnType == "V" &&
                            ref.definingClass in serviceClasses ->
                            when {
                                ref.name == "startForeground" && params == "ILandroid/app/Notification;" ->
                                    "startForeground(Landroid/app/Service;ILandroid/app/Notification;)V"
                                ref.name == "startForeground" && params == "ILandroid/app/Notification;I" ->
                                    "startForeground(Landroid/app/Service;ILandroid/app/Notification;I)V"
                                ref.name == "stopForeground" && params == "I" ->
                                    "stopForeground(Landroid/app/Service;I)V"
                                ref.name == "stopForeground" && params == "Z" ->
                                    "stopForeground(Landroid/app/Service;Z)V"
                                else -> null
                            }
                        !isQueryOverride &&
                            ref.returnType == "Landroid/database/Cursor;" &&
                            ref.name == "query" &&
                            ref.definingClass in contentResolverClasses -> {
                            targetClass = MICROG_SUPPORT
                            when (params) {
                                "Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;" ->
                                    "queryContentResolver(Landroid/content/ContentResolver;Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;"
                                "Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;Landroid/os/CancellationSignal;" ->
                                    "queryContentResolver(Landroid/content/ContentResolver;Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/database/Cursor;"
                                "Landroid/net/Uri;[Ljava/lang/String;Landroid/os/Bundle;Landroid/os/CancellationSignal;" ->
                                    "queryContentResolver(Landroid/content/ContentResolver;Landroid/net/Uri;[Ljava/lang/String;Landroid/os/Bundle;Landroid/os/CancellationSignal;)Landroid/database/Cursor;"
                                else -> null
                            }
                        }
                        !isQueryOverride &&
                            ref.returnType == "Landroid/database/Cursor;" &&
                            ref.name == "query" &&
                            ref.definingClass in providerClientClasses -> {
                            targetClass = MICROG_SUPPORT
                            when (params) {
                                "Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;" ->
                                    "queryProviderClient(Landroid/content/ContentProviderClient;Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;"
                                "Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;Landroid/os/CancellationSignal;" ->
                                    "queryProviderClient(Landroid/content/ContentProviderClient;Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/database/Cursor;"
                                "Landroid/net/Uri;[Ljava/lang/String;Landroid/os/Bundle;Landroid/os/CancellationSignal;" ->
                                    "queryProviderClient(Landroid/content/ContentProviderClient;Landroid/net/Uri;[Ljava/lang/String;Landroid/os/Bundle;Landroid/os/CancellationSignal;)Landroid/database/Cursor;"
                                else -> null
                            }
                        }
                        else -> null
                    } ?: return@forEachIndexed
                    val smali = when (insn) {
                        is FiveRegisterInstruction -> {
                            val regs = listOf(
                                insn.registerC,
                                insn.registerD,
                                insn.registerE,
                                insn.registerF,
                                insn.registerG,
                            ).take(insn.registerCount).joinToString(", ") { "v$it" }
                            "invoke-static { $regs }, $targetClass->$targetMethod"
                        }
                        is RegisterRangeInstruction -> {
                            val endReg = insn.startRegister + insn.registerCount - 1
                            "invoke-static/range { v${insn.startRegister} .. v$endReg }, $targetClass->$targetMethod"
                        }
                        else -> return@forEachIndexed
                    }
                    replacements.add(idx to smali)
                }
                if (replacements.isNotEmpty()) {
                    classEdits.add(method to replacements.sortedByDescending { it.first })
                }
            }
            if (classEdits.isNotEmpty()) {
                val mutableClass = mutableClassDefBy(classDef)
                classEdits.forEach { (target, replacements) ->
                    val mutableMethod = mutableClass.methods.firstOrNull { methodMatchesSignature(it, target) }
                        ?: return@forEach
                    replacements.forEach { (idx, smali) ->
                        mutableMethod.replaceInstruction(idx, smali)
                    }
                }
            }
        }
        // endregion

        // region Manifest.

        resourceXml("AndroidManifest.xml").use { manifest ->
            val c2dmOld = "com.google.android.apps.voice.backends.cloudmessaging.permission.C2D_MESSAGE"
            val transformations = linkedMapOf(
                c2dmOld to "$toPackage.permission.C2D_MESSAGE",
                "$VOICE_PACKAGE.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" to
                    "$toPackage.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
                "com.google.android.apps.voice.fileprovider" to "$toPackage.fileprovider",
                "com.google.android.c2dm" to "$GMS_VENDOR.android.c2dm",
            )

            manifest.root.setAttribute("package", toPackage)

            manifest.elements().forEach { element ->
                element.attributeNames.forEach attributes@{ name ->
                    if (name == "package") return@attributes
                    val value = element.attribute(name) ?: return@attributes
                    var replaced = value
                    transformations.forEach { (from, to) -> replaced = replaced.replace(from, to) }
                    if (replaced != value) element.setAttribute(name, replaced)
                }
            }

            // Any other provider authority that would clash with the original Voice.
            manifest.elements("provider").forEach { provider ->
                val authorities = provider.attribute("android:authorities") ?: return@forEach
                val updated = authorities.split(';').joinToString(";") {
                    if (it.startsWith("$VOICE_PACKAGE.")) toPackage + it.removePrefix(VOICE_PACKAGE) else it
                }
                if (updated != authorities) provider.setAttribute("android:authorities", updated)
            }

            val application = manifest.elements("application").first()

            // Morphe MicroG 8 reads these to present the app to Google as the real Voice.
            // Do NOT emit legacy app.revanced.MICROG_PACKAGE_NAME or app.revanced.* entries.
            application.appendChild("meta-data") {
                setAttribute("android:name", "$GMS_PACKAGE.SPOOFED_PACKAGE_NAME")
                setAttribute("android:value", VOICE_PACKAGE)
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "$GMS_PACKAGE.SPOOFED_PACKAGE_SIGNATURE")
                setAttribute("android:value", VOICE_SIGNATURE)
            }

            // Early-initializing MicroG 8 companion (token invalidation + missing MicroG 8 prompt).
            application.appendChild("provider") {
                setAttribute("android:name", "app.flip.microg.MicroGSupport")
                setAttribute("android:authorities", "$toPackage.microgsupport")
                setAttribute("android:exported", "false")
                setAttribute("android:initOrder", "2147483647")
            }

            // Voice targets a recent SDK, so Morphe MicroG 8 must be listed to be visible to it.
            val queries = manifest.root.children("queries").firstOrNull()
                ?: manifest.root.insertChild(application.index, "queries")
            val hasGmsQuery = queries.children("package")
                .any { it.attribute("android:name") == GMS_PACKAGE }
            if (!hasGmsQuery) {
                queries.appendChild("package") { setAttribute("android:name", GMS_PACKAGE) }
            }
        }

        // endregion
    }
}

/** Permissions, intent actions and provider authorities of GMS that Morphe MicroG 8 has under its own prefix. */
internal object GmsConstants {
    val PERMISSIONS = setOf(
        "com.google.android.c2dm.permission.RECEIVE",
        "com.google.android.c2dm.permission.SEND",
        "com.google.android.gms.auth.api.phone.permission.SEND",
        "com.google.android.gms.permission.AD_ID",
        "com.google.android.gms.permission.AD_ID_NOTIFICATION",
        "com.google.android.gms.permission.CAR_FUEL",
        "com.google.android.gms.permission.CAR_INFORMATION",
        "com.google.android.gms.permission.CAR_MILEAGE",
        "com.google.android.gms.permission.CAR_SPEED",
        "com.google.android.gms.permission.CAR_VENDOR_EXTENSION",
        "com.google.android.googleapps.permission.GOOGLE_AUTH",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.cp",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.local",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.mail",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.writely",
        "com.google.android.gtalkservice.permission.GTALK_SERVICE",
        "com.google.android.providers.gsf.permission.READ_GSERVICES",
    )

    /**
     * All intent actions.
     */
    val ACTIONS = setOf(
        "com.google.android.c2dm.intent.RECEIVE",
        "com.google.android.c2dm.intent.REGISTER",
        "com.google.android.c2dm.intent.REGISTRATION",
        "com.google.android.c2dm.intent.UNREGISTER",
        "com.google.android.contextmanager.service.ContextManagerService.START",
        "com.google.android.gcm.intent.SEND",
        "com.google.android.gms.accounts.ACCOUNT_SERVICE",
        "com.google.android.gms.accountsettings.ACCOUNT_PREFERENCES_SETTINGS",
        "com.google.android.gms.accountsettings.action.BROWSE_SETTINGS",
        "com.google.android.gms.accountsettings.action.VIEW_SETTINGS",
        "com.google.android.gms.accountsettings.MY_ACCOUNT",
        "com.google.android.gms.accountsettings.PRIVACY_SETTINGS",
        "com.google.android.gms.accountsettings.SECURITY_SETTINGS",
        "com.google.android.gms.ads.gservice.START",
        "com.google.android.gms.ads.identifier.service.EVENT_ATTESTATION",
        "com.google.android.gms.ads.service.CACHE",
        "com.google.android.gms.ads.service.CONSENT_LOOKUP",
        "com.google.android.gms.ads.service.HTTP",
        "com.google.android.gms.analytics.service.START",
        "com.google.android.gms.appstate.service.START",
        "com.google.android.gms.appusage.service.START",
        "com.google.android.gms.asterism.service.START",
        "com.google.android.gms.audiomodem.service.AudioModemService.START",
        "com.google.android.gms.audit.service.START",
        "com.google.android.gms.auth.account.authapi.START",
        "com.google.android.gms.auth.account.authenticator.auto.service.START",
        "com.google.android.gms.auth.account.authenticator.chromeos.START",
        "com.google.android.gms.auth.account.authenticator.tv.service.START",
        "com.google.android.gms.auth.account.data.service.START",
        "com.google.android.gms.auth.api.credentials.PICKER",
        "com.google.android.gms.auth.api.credentials.service.START",
        "com.google.android.gms.auth.api.identity.service.authorization.START",
        "com.google.android.gms.auth.api.identity.service.credentialsaving.START",
        "com.google.android.gms.auth.api.identity.service.signin.START",
        "com.google.android.gms.auth.api.phone.service.InternalService.START",
        "com.google.android.gms.auth.api.signin.service.START",
        "com.google.android.gms.auth.be.appcert.AppCertService",
        "com.google.android.gms.auth.blockstore.service.START",
        "com.google.android.gms.auth.config.service.START",
        "com.google.android.gms.auth.cryptauth.cryptauthservice.START",
        "com.google.android.gms.auth.GOOGLE_SIGN_IN",
        "com.google.android.gms.auth.login.LOGIN",
        "com.google.android.gms.auth.proximity.devicesyncservice.START",
        "com.google.android.gms.auth.proximity.securechannelservice.START",
        "com.google.android.gms.auth.proximity.START",
        "com.google.android.gms.auth.service.START",
        "com.google.android.gms.backup.ACTION_BACKUP_SETTINGS",
        "com.google.android.gms.backup.G1_BACKUP",
        "com.google.android.gms.backup.G1_RESTORE",
        "com.google.android.gms.backup.GMS_MODULE_RESTORE",
        "com.google.android.gms.beacon.internal.IBleService.START",
        "com.google.android.gms.car.service.START",
        "com.google.android.gms.carrierauth.service.START",
        "com.google.android.gms.cast.firstparty.START",
        "com.google.android.gms.cast.remote_display.service.START",
        "com.google.android.gms.cast.service.BIND_CAST_DEVICE_CONTROLLER_SERVICE",
        "com.google.android.gms.cast_mirroring.service.START",
        "com.google.android.gms.checkin.BIND_TO_SERVICE",
        "com.google.android.gms.chromesync.service.START",
        "com.google.android.gms.clearcut.service.START",
        "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
        "com.google.android.gms.common.download.START",
        "com.google.android.gms.common.service.START",
        "com.google.android.gms.common.telemetry.service.START",
        "com.google.android.gms.config.START",
        "com.google.android.gms.constellation.service.START",
        "com.google.android.gms.credential.manager.service.firstparty.START",
        "com.google.android.gms.deviceconnection.service.START",
        "com.google.android.gms.drive.ApiService.RESET_AFTER_BOOT",
        "com.google.android.gms.drive.ApiService.START",
        "com.google.android.gms.drive.ApiService.STOP",
        "com.google.android.gms.droidguard.service.INIT",
        "com.google.android.gms.droidguard.service.PING",
        "com.google.android.gms.droidguard.service.START",
        "com.google.android.gms.enterprise.loader.service.START",
        "com.google.android.gms.facs.cache.service.START",
        "com.google.android.gms.facs.internal.service.START",
        "com.google.android.gms.feedback.internal.IFeedbackService",
        "com.google.android.gms.fido.credentialstore.internal_service.START",
        "com.google.android.gms.fido.fido2.privileged.START",
        "com.google.android.gms.fido.fido2.regular.START",
        "com.google.android.gms.fido.fido2.zeroparty.START",
        "com.google.android.gms.fido.sourcedevice.service.START",
        "com.google.android.gms.fido.targetdevice.internal_service.START",
        "com.google.android.gms.fido.u2f.privileged.START",
        "com.google.android.gms.fido.u2f.thirdparty.START",
        "com.google.android.gms.fido.u2f.zeroparty.START",
        "com.google.android.gms.fitness.BleApi",
        "com.google.android.gms.fitness.ConfigApi",
        "com.google.android.gms.fitness.GoalsApi",
        "com.google.android.gms.fitness.GoogleFitnessService.START",
        "com.google.android.gms.fitness.HistoryApi",
        "com.google.android.gms.fitness.InternalApi",
        "com.google.android.gms.fitness.RecordingApi",
        "com.google.android.gms.fitness.SensorsApi",
        "com.google.android.gms.fitness.SessionsApi",
        "com.google.android.gms.fonts.service.START",
        "com.google.android.gms.freighter.service.START",
        "com.google.android.gms.games.internal.connect.service.START",
        "com.google.android.gms.games.PLAY_GAMES_UPGRADE",
        "com.google.android.gms.games.service.START",
        "com.google.android.gms.gass.START",
        "com.google.android.gms.gmscompliance.service.START",
        "com.google.android.gms.googlehelp.HELP",
        "com.google.android.gms.googlehelp.service.GoogleHelpService.START",
        "com.google.android.gms.growth.service.START",
        "com.google.android.gms.herrevad.services.LightweightNetworkQualityAndroidService.START",
        "com.google.android.gms.icing.INDEX_SERVICE",
        "com.google.android.gms.icing.LIGHTWEIGHT_INDEX_SERVICE",
        "com.google.android.gms.identity.service.BIND",
        "com.google.android.gms.inappreach.service.START",
        "com.google.android.gms.instantapps.START",
        "com.google.android.gms.kids.service.START",
        "com.google.android.gms.languageprofile.service.START",
        "com.google.android.gms.learning.internal.dynamitesupport.START",
        "com.google.android.gms.learning.intservice.START",
        "com.google.android.gms.learning.predictor.START",
        "com.google.android.gms.learning.trainer.START",
        "com.google.android.gms.learning.training.background.START",
        "com.google.android.gms.location.places.GeoDataApi",
        "com.google.android.gms.location.places.PlaceDetectionApi",
        "com.google.android.gms.location.places.PlacesApi",
        "com.google.android.gms.location.reporting.service.START",
        "com.google.android.gms.location.settings.LOCATION_HISTORY",
        "com.google.android.gms.location.settings.LOCATION_REPORTING_SETTINGS",
        "com.google.android.location.internal.GoogleLocationManagerService",
        "com.google.android.gms.locationsharing.api.START",
        "com.google.android.gms.locationsharingreporter.service.START",
        "com.google.android.gms.lockbox.service.START",
        "com.google.android.gms.matchstick.lighter.service.START",
        "com.google.android.gms.mdm.services.DeviceManagerApiService.START",
        "com.google.android.gms.mdm.services.START",
        "com.google.android.gms.mdns.service.START",
        "com.google.android.gms.measurement.START",
        "com.google.android.gms.nearby.bootstrap.service.NearbyBootstrapService.START",
        "com.google.android.gms.nearby.connection.service.START",
        "com.google.android.gms.nearby.fastpair.START",
        "com.google.android.gms.nearby.messages.service.NearbyMessagesService.START",
        "com.google.android.gms.nearby.sharing.service.NearbySharingService.START",
        "com.google.android.gms.nearby.sharing.START_SERVICE",
        "com.google.android.gms.notifications.service.START",
        "com.google.android.gms.ocr.service.internal.START",
        "com.google.android.gms.ocr.service.START",
        "com.google.android.gms.oss.licenses.service.START",
        "com.google.android.gms.payse.service.BIND",
        "com.google.android.gms.people.contactssync.service.START",
        "com.google.android.gms.people.service.START",
        "com.google.android.gms.phenotype.service.START",
        "com.google.android.gms.photos.autobackup.service.START",
        "com.google.android.gms.playlog.service.START",
        "com.google.android.gms.plus.service.default.INTENT",
        "com.google.android.gms.plus.service.image.INTENT",
        "com.google.android.gms.plus.service.internal.START",
        "com.google.android.gms.plus.service.START",
        "com.google.android.gms.potokens.service.START",
        "com.google.android.gms.pseudonymous.service.START",
        "com.google.android.gms.rcs.START",
        "com.google.android.gms.reminders.service.START",
        "com.google.android.gms.romanesco.MODULE_BACKUP_AGENT",
        "com.google.android.gms.romanesco.service.START",
        "com.google.android.gms.safetynet.service.START",
        "com.google.android.gms.scheduler.ACTION_PROXY_SCHEDULE",
        "com.google.android.gms.search.service.SEARCH_AUTH_START",
        "com.google.android.gms.semanticlocation.service.START_ODLH",
        "com.google.android.gms.sesame.service.BIND",
        "com.google.android.gms.settings.EXPOSURE_NOTIFICATION_SETTINGS",
        "com.google.android.gms.setup.auth.SecondDeviceAuth.START",
        "com.google.android.gms.signin.service.START",
        "com.google.android.gms.smartdevice.d2d.SourceDeviceService.START",
        "com.google.android.gms.smartdevice.d2d.TargetDeviceService.START",
        "com.google.android.gms.smartdevice.directtransfer.SourceDirectTransferService.START",
        "com.google.android.gms.smartdevice.directtransfer.TargetDirectTransferService.START",
        "com.google.android.gms.smartdevice.postsetup.PostSetupService.START",
        "com.google.android.gms.smartdevice.setup.accounts.AccountsService.START",
        "com.google.android.gms.smartdevice.wifi.START_WIFI_HELPER_SERVICE",
        "com.google.android.gms.social.location.activity.service.START",
        "com.google.android.gms.speech.service.START",
        "com.google.android.gms.statementservice.EXECUTE",
        "com.google.android.gms.stats.ACTION_UPLOAD_DROPBOX_ENTRIES",
        "com.google.android.gms.tapandpay.service.BIND",
        "com.google.android.gms.telephonyspam.service.START",
        "com.google.android.gms.testsupport.service.START",
        "com.google.android.gms.thunderbird.service.START",
        "com.google.android.gms.trustagent.BridgeApi.START",
        "com.google.android.gms.trustagent.StateApi.START",
        "com.google.android.gms.trustagent.trustlet.trustletmanagerservice.BIND",
        "com.google.android.gms.trustlet.bluetooth.service.BIND",
        "com.google.android.gms.trustlet.connectionlessble.service.BIND",
        "com.google.android.gms.trustlet.face.service.BIND",
        "com.google.android.gms.trustlet.nfc.service.BIND",
        "com.google.android.gms.trustlet.onbody.service.BIND",
        "com.google.android.gms.trustlet.place.service.BIND",
        "com.google.android.gms.trustlet.voiceunlock.service.BIND",
        "com.google.android.gms.udc.service.START",
        "com.google.android.gms.update.START_API_SERVICE",
        "com.google.android.gms.update.START_SERVICE",
        "com.google.android.gms.update.START_SINGLE_USER_API_SERVICE",
        "com.google.android.gms.update.START_TV_API_SERVICE",
        "com.google.android.gms.usagereporting.service.START",
        "com.google.android.gms.userlocation.service.START",
        "com.google.android.gms.vehicle.cabin.service.START",
        "com.google.android.gms.vehicle.climate.service.START",
        "com.google.android.gms.vehicle.info.service.START",
        "com.google.android.gms.wallet.firstparty.ACTION_PURCHASE_MANAGER",
        "com.google.android.gms.wallet.service.BIND",
        "com.google.android.gms.walletp2p.service.firstparty.BIND",
        "com.google.android.gms.walletp2p.service.zeroparty.BIND",
        "com.google.android.gms.wearable.BIND",
        "com.google.android.gms.wearable.BIND_LISTENER",
        "com.google.android.gms.wearable.DATA_CHANGED",
        "com.google.android.gms.wearable.MESSAGE_RECEIVED",
        "com.google.android.gms.wearable.NODE_CHANGED",
        "com.google.android.gsf.action.GET_GLS",
        "com.google.android.location.settings.LOCATION_REPORTING_SETTINGS",
        "com.google.android.mdd.service.START",
        "com.google.android.mdh.service.listener.START",
        "com.google.android.mdh.service.START",
        "com.google.android.mobstore.service.START",
        "com.google.iid.TOKEN_REQUEST",
        "com.google.android.gms.location.places.ui.PICK_PLACE",
    )

    /**
     * All content provider authorities.
     */
    val AUTHORITIES = setOf(
        "com.google.android.gms.auth.accounts",
        "com.google.android.gms.chimera",
        "com.google.android.gms.fonts",
        "com.google.android.gms.phenotype",
        "com.google.android.gsf.gservices",
        "com.google.android.gsf.subscribedfeeds",
        "com.google.settings",
    )
}
