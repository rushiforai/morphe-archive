package me.toidicakhia.patches.locket.fixes

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.network.locketSpoofFirebaseCertPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.LOCKET_PACKAGE_NAME
import org.w3c.dom.Document
import org.w3c.dom.Element

private val packagePattern = Regex("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+")
private val JAVA_RESERVED_KEYWORDS = setOf("abstract", "assert", "boolean", "break", "byte", "case", "catch", "char",
    "class", "const", "continue", "default", "do", "double", "else", "enum", "extends", "false", "final", "finally",
    "float", "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "long", "native", "new",
    "null", "package", "private", "protected", "public", "return", "short", "static", "strictfp", "super", "switch",
    "synchronized", "this", "throw", "throws", "transient", "true", "try", "void", "volatile", "while")
private const val RECEIVER_PERMISSION_SUFFIX = ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
private const val ANDROID_PACKAGE_HEADER = "X-Android-Package"
private const val FIREBASE_AUTH_API_PREFIX = "Lcom/google/android/gms/internal/firebase-auth-api/"
private const val CONFIG_FETCH_HTTP_CLIENT_TYPE = "Lcom/google/firebase/remoteconfig/internal/ConfigFetchHttpClient;"
private val URL_CONNECTION_TYPES = setOf("Ljava/net/URLConnection;", "Ljava/net/HttpURLConnection;")
private val HEADER_SETTER_METHODS = setOf("setRequestProperty", "addRequestProperty")
private val MAP_TYPES = setOf("Ljava/util/HashMap;", "Ljava/util/Map;")
private const val HEADER_SEARCH_WINDOW = 12
private val FIREBASE_REG_VALIDATOR_MARKERS = setOf("Failed requirement.", "1:[0-9]+:android:[a-f0-9]+", "REPLACE_")

private fun findKeyValueInvokeSites(instructions: List<Instruction>, keyLiteral: String, definingClasses: Set<String>,
    methodNames: Set<String>, parameterTypes: List<String>, returnType: String): List<Pair<Int, Int>> {
    val sites = mutableListOf<Pair<Int, Int>>()
    for (index in instructions.indices) {
        val instruction = instructions[index]
        if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) {
            continue
        }
        val literal = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
        if (literal != keyLiteral) continue
        val keyReg = (instruction as? OneRegisterInstruction)?.registerA ?: continue

        val end = minOf(instructions.lastIndex, index + HEADER_SEARCH_WINDOW)
        for (candidateIndex in (index + 1)..end) {
            val candidate = instructions[candidateIndex]
            if (candidate.opcode == Opcode.INVOKE_VIRTUAL ||
                candidate.opcode == Opcode.INVOKE_VIRTUAL_RANGE ||
                candidate.opcode == Opcode.INVOKE_INTERFACE ||
                candidate.opcode == Opcode.INVOKE_INTERFACE_RANGE
            ) {
                val methodRef = (candidate as? ReferenceInstruction)?.reference as? MethodReference
                if (methodRef != null &&
                    methodRef.definingClass in definingClasses &&
                    methodRef.name in methodNames &&
                    methodRef.parameterTypes == parameterTypes &&
                    methodRef.returnType == returnType
                ) {
                    val regs = when (candidate) {
                        is FiveRegisterInstruction if candidate.registerCount == 3 ->
                            Triple(candidate.registerC, candidate.registerD, candidate.registerE)
                        is RegisterRangeInstruction if candidate.registerCount == 3 ->
                            Triple(candidate.startRegister, candidate.startRegister + 1, candidate.startRegister + 2)
                        else -> null
                    }
                    if (regs != null && regs.second == keyReg) {
                        val (receiverReg, _, valReg) = regs
                        if (valReg != receiverReg && valReg != keyReg && valReg <= 255) {
                            sites.add(candidateIndex to valReg)
                        }
                        break
                    }
                }
            }
            if (candidate.opcode.setsRegister() && (candidate as? OneRegisterInstruction)?.registerA == keyReg) {
                break
            }
        }
    }
    return sites
}

internal fun findFirebaseAndroidPackageHeaderSites(instructions: List<Instruction>): List<Pair<Int, Int>> =
    findKeyValueInvokeSites(instructions = instructions, keyLiteral = ANDROID_PACKAGE_HEADER,
        definingClasses = URL_CONNECTION_TYPES, methodNames = HEADER_SETTER_METHODS,
        parameterTypes = listOf("Ljava/lang/String;", "Ljava/lang/String;"), returnType = "V")

internal fun findRemoteConfigBodyPackageNameSites(instructions: List<Instruction>): List<Pair<Int, Int>> =
    findKeyValueInvokeSites(instructions = instructions, keyLiteral = "packageName", definingClasses = MAP_TYPES,
        methodNames = setOf("put"),
        parameterTypes = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), returnType = "Ljava/lang/Object;")

internal fun isFirebaseRegistrationValidator(classType: String, isStatic: Boolean, parameterTypes: List<CharSequence>,
    returnType: String, instructions: List<Instruction>): Boolean {
    if (isStatic || returnType != classType) return false
    if (parameterTypes.size != 1 || parameterTypes[0].toString() != "Ljava/lang/String;") return false
    val found = mutableSetOf<String>()
    for (instruction in instructions) {
        if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) {
            continue
        }
        val literal = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
        if (literal in FIREBASE_REG_VALIDATOR_MARKERS) {
            found.add(literal)
            if (found.size == FIREBASE_REG_VALIDATOR_MARKERS.size) return true
        }
    }
    return false
}

private val locketSpoofFirebasePackagePatch = bytecodePatch(
    description = "Spoofs the Android package name to the original Locket package for Firebase registration and requests on cloned builds.",
) {
    execute {
        val headerTargetTypes = mutableListOf<String>()
        val validatorTargets = mutableListOf<Pair<String, String>>()
        var hasConfigFetchClient = false

        classDefForEach { classDef ->
            if (classDef.type == CONFIG_FETCH_HTTP_CLIENT_TYPE) {
                hasConfigFetchClient = true
            }
            var hasHeader = false
            for (method in classDef.methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                if (!hasHeader &&
                    instructions.any { instruction ->
                        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                            ANDROID_PACKAGE_HEADER
                    }
                ) {
                    hasHeader = true
                }
                if (isFirebaseRegistrationValidator(classType = classDef.type,
                        isStatic = AccessFlags.STATIC.isSet(method.accessFlags), parameterTypes = method.parameterTypes,
                        returnType = method.returnType, instructions = instructions)
                ) {
                    validatorTargets.add(classDef.type to method.name)
                }
            }
            if (hasHeader) {
                headerTargetTypes.add(classDef.type)
            }
        }

        var patchedSites = 0
        var patchedFirebaseAuth = false
        for (type in headerTargetTypes) {
            val mutableClass = mutableClassDefBy(type)
            for (method in mutableClass.methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                val sites = findFirebaseAndroidPackageHeaderSites(instructions)
                if (sites.isEmpty()) continue
                for ((invokeIndex, valReg) in sites.sortedByDescending { it.first }) {
                    method.addInstruction(invokeIndex, "const-string v$valReg, \"$LOCKET_PACKAGE_NAME\"")
                    patchedSites++
                }
                if (type.startsWith(FIREBASE_AUTH_API_PREFIX)) {
                    patchedFirebaseAuth = true
                }
            }
        }

        if (patchedSites == 0 || !patchedFirebaseAuth) {
            throw PatchException(
                "Expected Firebase Auth X-Android-Package header sites to spoof, patched=$patchedSites " +
                    "(firebaseAuth=$patchedFirebaseAuth).",
            )
        }

        if (validatorTargets.size != 1) {
            throw PatchException(
                "Expected exactly 1 FirebaseRegistration package validator method, found ${validatorTargets.size}: $validatorTargets",
            )
        }
        val (validatorType, validatorMethodName) = validatorTargets.single()
        val validatorClass = mutableClassDefBy(validatorType)
        val validatorMethod = validatorClass.methods.single { method ->
            method.name == validatorMethodName &&
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                method.returnType == validatorType
        }
        val regCount = validatorMethod.implementation?.registerCount
            ?: throw PatchException("FirebaseRegistration validator has no implementation: $validatorType->$validatorMethodName")
        if (regCount > 256) {
            throw PatchException("FirebaseRegistration validator p1 register out of 8-bit range: registerCount=$regCount")
        }
        validatorMethod.addInstruction(0, "const-string p1, \"$LOCKET_PACKAGE_NAME\"")

        if (!hasConfigFetchClient) {
            throw PatchException(
                "Expected $CONFIG_FETCH_HTTP_CLIENT_TYPE in DEX for Remote Config packageName spoofing.",
            )
        }
        var patchedBodySites = 0
        val configFetchClass = mutableClassDefBy(CONFIG_FETCH_HTTP_CLIENT_TYPE)
        for (method in configFetchClass.methods) {
            val instructions = method.implementation?.instructions?.toList() ?: continue
            val sites = findRemoteConfigBodyPackageNameSites(instructions)
            if (sites.isEmpty()) continue
            for ((invokeIndex, valReg) in sites.sortedByDescending { it.first }) {
                method.addInstruction(invokeIndex, "const-string v$valReg, \"$LOCKET_PACKAGE_NAME\"")
                patchedBodySites++
            }
        }
        if (patchedBodySites == 0) {
            throw PatchException(
                "Expected Remote Config JSON body packageName site in $CONFIG_FETCH_HTTP_CLIENT_TYPE.",
            )
        }
    }
}

internal fun cloneLocketManifest(manifest: Document, packageName: String, label: String) {
    val root = manifest.documentElement
    if (root.getAttribute("package") != LOCKET_PACKAGE_NAME) {
        throw PatchException("Expected the original Locket package.")
    }
    val app = root.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Missing Locket application in AndroidManifest.xml.")

    // ponytail: 2.5.2 uses one literal, package-prefixed authority per provider.
    // Recheck the manifest and the DEX authority lookups when adding another target.
    val providers = app.getElementsByTagName("provider")
    val renamedProviders = (0 until providers.length).map { i ->
        val provider = providers.item(i) as Element
        val authority = provider.getAttribute("android:authorities")
        if (!authority.startsWith("$LOCKET_PACKAGE_NAME.") || ';' in authority) {
            throw PatchException("Unexpected Locket provider: $authority")
        }
        provider to (packageName + authority.removePrefix(LOCKET_PACKAGE_NAME))
    }

    root.setAttribute("package", packageName)
    app.setAttribute("android:label", label)
    for ((provider, authority) in renamedProviders) provider.setAttribute("android:authorities", authority)

    val originalPermissionPrefix = "$LOCKET_PACKAGE_NAME."
    val renamedPermissions = mutableSetOf<String>()
    val declaredPermissions = root.getElementsByTagName("permission")
    for (i in 0 until declaredPermissions.length) {
        val permission = declaredPermissions.item(i) as Element
        val name = permission.getAttribute("android:name")
        if (name.startsWith(originalPermissionPrefix)) {
            renamedPermissions.add(name)
            permission.setAttribute("android:name", packageName + name.removePrefix(LOCKET_PACKAGE_NAME))
        }
    }
    val usesPermissions = root.getElementsByTagName("uses-permission")
    for (i in 0 until usesPermissions.length) {
        val permission = usesPermissions.item(i) as Element
        val name = permission.getAttribute("android:name")
        if (name in renamedPermissions || name == LOCKET_PACKAGE_NAME + RECEIVER_PERMISSION_SUFFIX) {
            permission.setAttribute("android:name", packageName + name.removePrefix(LOCKET_PACKAGE_NAME))
        }
    }

    val aliases = app.getElementsByTagName("activity-alias")
    val originalLauncher = "$LOCKET_PACKAGE_NAME.MainActivity"
    for (i in 0 until aliases.length) {
        val alias = aliases.item(i) as Element
        val name = alias.getAttribute("android:name")
        if (!name.startsWith(originalLauncher)) continue
        alias.setAttribute("android:label", label)
        // Locket 2.5.2's icon picker hardcodes the initial alias and builds the rest from getPackageName().
        if (name != originalLauncher) {
            alias.setAttribute("android:name", packageName + name.removePrefix(LOCKET_PACKAGE_NAME))
        }
    }
}

@Suppress("unused")
val locketCloneAppPatch = resourcePatch(
    name = "Clone app",
    description = "Install Locket alongside the original with separate app data. Use a unique package name " +
        "for each clone. Some sign-in methods and app links may not work.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.EXPERT)
    dependsOn(locketSpoofFirebasePackagePatch, locketSpoofFirebaseCertPatch)

    val clonePackage by stringOption(
        key = "packageName",
        title = "Package name",
        description = "Use a unique Android package name. Keep it unchanged to update an existing clone.",
        default = "$LOCKET_PACKAGE_NAME.morphe",
        required = true,
        validator = {
            it != null &&
                it != LOCKET_PACKAGE_NAME &&
                it.length <= 223 &&
                packagePattern.matches(it) &&
                it.split('.').none { segment -> segment in JAVA_RESERVED_KEYWORDS }
        },
    )
    val appName by stringOption(
        key = "appName",
        title = "App name",
        description = "Name shown in the launcher for every Locket icon.",
        default = "Locket Clone",
        required = true,
        validator = { name ->
            !name.isNullOrBlank() && name == name.trim() && name.first() !in "@?" && name.none { it.isISOControl() }
        },
    )

    execute {
        document("AndroidManifest.xml").use { manifest ->
            cloneLocketManifest(manifest, clonePackage!!, appName!!)
        }
    }
}
