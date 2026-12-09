// patches/src/main/kotlin/app/zaxor/patches/spotify/shared/SpotifyHookEngine.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Version-resilient idempotent Spotify hook helpers
// Portions inspired by spicetify/morphe-patches, pablobaro/pablobaro-morphe-patches, sircoderin/morphe-patches,
// farbener/shuffle-plus-spotify & menipdf-svg/Spotify-patch (GPL-3.0).

package app.zaxor.patches.spotify.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.zaxor.patches.shared.isParamIntact
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.spotify.shared.SpotifyConstants.AUDIO_STUDIO_CLASS
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_PREFIX
import app.zaxor.patches.spotify.shared.SpotifyConstants.MEDIA_FILTER_CLASS
import app.zaxor.patches.spotify.shared.SpotifyConstants.PLAYER_BRIDGE_CLASS
import app.zaxor.patches.spotify.shared.SpotifyConstants.PLAYER_THEME_CLASS
import app.zaxor.patches.spotify.shared.SpotifyConstants.RUNTIME_CLASS
import app.zaxor.patches.spotify.shared.SpotifyConstants.SETTINGS_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.WeakHashMap
import java.util.logging.Logger

private val logger = Logger.getLogger("ZaxorSpotifyPatcher")

private const val NATIVE_ROUTER = "Lcom/spotify/cosmos/cosmosimpl/NativeRouter;"
private const val SHARED_COSMOS_SERVICE = "Lcom/spotify/cosmos/sharedcosmosrouterservice/SharedCosmosRouterService;"
private const val SPOTIFY_MAIN_ACTIVITY = "Lcom/spotify/music/SpotifyMainActivity;"
private const val BITMAP_FACTORY = "Landroid/graphics/BitmapFactory;"
private const val IMAGE_DECODER = "Landroid/graphics/ImageDecoder;"
private const val DRAWABLE_CLASS = "Landroid/graphics/drawable/Drawable;"
private const val MEDIA_CODEC = "Landroid/media/MediaCodec;"
private const val MEDIA_CODEC_LIST = "Landroid/media/MediaCodecList;"

private class SpotifyRunState {
    var applicationOnCreateClass: String? = null
    var lifecycleHooked = false
    var cosmosHooked = false
    var audioSessionHooked = false
    var mediaFilterHooked = false
    var mainActivityInputHooked = false
    var homeSectionFilterHooked = false
    var originalVersionCode = 0
    val appliedFeatures = mutableSetOf<String>()
    val appliedDefaults = mutableSetOf<String>()
    val hookedMethods = mutableSetOf<String>()
}

private val runStates = WeakHashMap<Any, SpotifyRunState>()

private fun currentState(): SpotifyRunState = synchronized(runStates) {
    runStates.getOrPut(packageMetadata) { SpotifyRunState() }
}

internal fun setSpotifyOriginalVersionCode(versionCode: Int) {
    currentState().originalVersionCode = versionCode
}

internal fun getSpotifyOriginalVersionCode(): Int = currentState().originalVersionCode

// ---- Low-level Dexlib2 Helpers ----

internal fun Instruction.methodRefOrNull(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.fieldRefOrNull(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Instruction.stringRefOrNull(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun Instruction.typeRefOrNull(): TypeReference? =
    (this as? ReferenceInstruction)?.reference as? TypeReference

internal fun Document.spEl(
    tag: String,
    vararg attrs: Pair<String, String>,
    children: List<Element> = emptyList(),
): Element = createElement(tag).apply {
    for ((k, v) in attrs) setAttribute(k, v)
    for (c in children) appendChild(c)
}

internal fun MutableMethod.localRegisterCount(): Int {
    val impl = implementation ?: return 0
    val thisSlot = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val paramWords = parameterTypes.sumOf { p -> if (p.toString() == "J" || p.toString() == "D") 2 else 1 }
    return (impl.registerCount - (thisSlot + paramWords)).coerceAtLeast(0)
}

internal fun MutableMethod.indexAfterSuperCall(superName: String): Int {
    val idx = instructions.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_SUPER && insn.methodRefOrNull()?.name == superName
    }
    return if (idx >= 0) idx + 1 else 0
}

// ---- Application & Activity Lifecycle Hook (Zero Hardcoded Obfuscated Names!) ----

/**
 * Resolves the concrete `onCreate()V` of Spotify's Application class by reading `<application android:name>`
 * from `AndroidManifest.xml` and walking up its superclass chain in DEX.
 */
internal fun resolveSpotifyApplicationOnCreate(): MutableMethod {
    val state = currentState()
    state.applicationOnCreateClass?.let { cached ->
        return mutableClassDefBy(cached).methods.single {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
    }

    var appClassName = "com.spotify.music.SpotifyApplication"
    document("AndroidManifest.xml").use { manifest ->
        val app = manifest.getElementsByTagName("application").item(0) as? Element
        val declared = app?.getAttribute("android:name").orEmpty().trim()
        if (declared.isNotEmpty()) {
            val pkg = (manifest.getElementsByTagName("manifest").item(0) as? Element)?.getAttribute("package")
                ?: SpotifyConstants.PACKAGE_NAME
            appClassName = when {
                declared.startsWith(".") -> pkg + declared
                !declared.contains('.') -> "$pkg.$declared"
                else -> declared
            }
        }
    }

    var cursor: String? = "L${appClassName.replace('.', '/')};"
    while (cursor != null && cursor != "Landroid/app/Application;" && cursor != "Ljava/lang/Object;") {
        val def = classDefByOrNull(cursor) ?: break
        val onCreate = def.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
        if (onCreate != null) {
            state.applicationOnCreateClass = def.type
            return mutableClassDefBy(def.type).methods.single {
                it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }
        }
        cursor = def.superclass
    }

    throw PatchException("Spotify: Could not locate concrete Application.onCreate() starting from $appClassName")
}

internal fun ensureSpotifyLifecycleHooked() {
    val state = currentState()
    if (state.lifecycleHooked) return
    val onCreate = resolveSpotifyApplicationOnCreate()
    val insertAt = onCreate.indexAfterSuperCall("onCreate")
    onCreate.addInstruction(
        insertAt,
        "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
    )

    // Hook SpotifyMainActivity.onCreate if present (walks superclass if needed)
    var actCursor: String? = SPOTIFY_MAIN_ACTIVITY
    while (actCursor != null && actCursor != "Landroid/app/Activity;" && actCursor != "Ljava/lang/Object;") {
        val def = classDefByOrNull(actCursor) ?: break
        val actOnCreate = def.methods.firstOrNull {
            it.name == "onCreate" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;") &&
                it.returnType == "V" &&
                it.implementation != null
        }
        if (actOnCreate != null) {
            val mutable = mutableClassDefBy(def.type).methods.single {
                it.name == "onCreate" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;") &&
                    it.returnType == "V"
            }
            val at = mutable.indexAfterSuperCall("onCreate")
            mutable.addInstruction(
                at,
                "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onActivityCreate(Landroid/app/Activity;)V",
            )
            break
        }
        actCursor = def.superclass
    }

    state.lifecycleHooked = true
}

internal fun markSpotifyFeatureApplied(featureId: String) {
    ensureSpotifyLifecycleHooked()
    val state = currentState()
    if (!state.appliedFeatures.add(featureId)) return
    val onCreate = resolveSpotifyApplicationOnCreate()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    // Insert at index 0 (before onApplicationCreate log) using v0 (guaranteed local in Application.onCreate)
    if (onCreate.localRegisterCount() < 1) {
        throw PatchException("Spotify Application.onCreate has no local register for markApplied($featureId)")
    }
    onCreate.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $SETTINGS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun applySpotifyDefault(key: String, value: String) {
    ensureSpotifyLifecycleHooked()
    val pair = "$key=$value"
    val state = currentState()
    if (!state.appliedDefaults.add(pair)) return
    val onCreate = resolveSpotifyApplicationOnCreate()
    if (onCreate.localRegisterCount() < 1) {
        throw PatchException("Spotify Application.onCreate has no local register for applySpotifyDefault($key)")
    }
    val escaped = pair.replace("\\", "\\\\").replace("\"", "\\\"")
    onCreate.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $SETTINGS_CLASS->applyPatchDefault(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

// ---- Structural Cosmos NativeRouter Bridge Hook (Version-Resilient) ----

internal fun ensureCosmosBridgeHooked() {
    val state = currentState()
    if (state.cosmosHooked) return
    ensureSpotifyLifecycleHooked()

    // Case A: Spotify <= 9.2.0 SharedCosmosRouterService
    val legacyService = classDefByOrNull(SHARED_COSMOS_SERVICE)
    if (legacyService != null) {
        val ctor = mutableClassDefBy(SHARED_COSMOS_SERVICE).methods.firstOrNull {
            it.name == "<init>" && it.implementation != null
        }
        if (ctor != null) {
            val end = (ctor.implementation!!.instructions.count() - 1).coerceAtLeast(0)
            ctor.addInstruction(end, "invoke-static/range { p0 .. p0 }, $PLAYER_BRIDGE_CLASS->onCosmos(Ljava/lang/Object;)V")
            val shutdownHooks = hookNativeRouterDestroyCallers()
            logger.info("Cosmos PlayerBridge hooked on SharedCosmosRouterService (shutdownHooks=$shutdownHooks)")
            state.cosmosHooked = true
            return
        }
    }

    // Case B: Spotify 9.2.4+ Router holder class — identified purely by bytecode shape (no hardcoded Lp/*!)
    val candidates = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type == NATIVE_ROUTER || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        if (cls.instanceFields.none { it.type == NATIVE_ROUTER }) return@classDefForEach
        if (cls.instanceFields.none { it.type == "Ljava/util/concurrent/locks/ReentrantReadWriteLock;" }) return@classDefForEach
        val ctor = cls.methods.firstOrNull { it.name == "<init>" && it.implementation != null } ?: return@classDefForEach
        val hasNewRouter = ctor.implementation!!.instructions.any {
            it.opcode == Opcode.NEW_INSTANCE && it.typeRefOrNull()?.type == NATIVE_ROUTER
        }
        if (hasNewRouter) candidates += cls.type
    }

    val holderType = candidates.firstOrNull()
    if (holderType != null) {
        val holder = mutableClassDefBy(holderType)
        val ctor = holder.methods.first { it.name == "<init>" && it.implementation != null }
        app.zaxor.patches.shared.insertSafeReturnVoidHook(
            ctor,
            "invoke-static/range { p0 .. p0 }, $PLAYER_BRIDGE_CLASS->onCosmos(Ljava/lang/Object;)V",
            "Spotify/CosmosHolderCtor",
            0,
        )
        val shutdownHooks = hookNativeRouterDestroyCallers()
        logger.info("Cosmos PlayerBridge hooked on router holder $holderType (shutdownHooks=$shutdownHooks)")
        state.cosmosHooked = true
        return
    }

    // Case C: Fallback directly on NativeRouter.<init>
    val nr = mutableClassDefByOrNull(NATIVE_ROUTER)
        ?: throw PatchException("Spotify: NativeRouter not found for Cosmos PlayerBridge")
    var hooked = 0
    for (ctor in nr.methods.filter { it.name == "<init>" && it.implementation != null }) {
        hooked += app.zaxor.patches.shared.insertSafeReturnVoidHook(
            ctor,
            "invoke-static/range { p0 .. p0 }, $PLAYER_BRIDGE_CLASS->onCosmos(Ljava/lang/Object;)V",
            "Spotify/NativeRouterCtor",
            0,
        )
    }
    if (hooked == 0) throw PatchException("Spotify: Could not hook NativeRouter.<init>")
    hookNativeRouterDestroyCallers()
    state.cosmosHooked = true
}

private fun hookNativeRouterDestroyCallers(): Int {
    val callerTypes = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val callsDestroy = cls.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                val ref = insn.methodRefOrNull()
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ref?.definingClass == NATIVE_ROUTER && ref.name == "destroy" &&
                    ref.parameterTypes.isEmpty() && ref.returnType == "V"
            } == true
        }
        if (callsDestroy) callerTypes += cls.type
    }
    var count = 0
    for (type in callerTypes) {
        for (m in mutableClassDefBy(type).methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (idx in insns.indices.reversed()) {
                val insn = insns[idx]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = insn.methodRefOrNull() ?: continue
                if (ref.definingClass == NATIVE_ROUTER && ref.name == "destroy" &&
                    ref.parameterTypes.isEmpty() && ref.returnType == "V"
                ) {
                    val routerReg = when (insn) {
                        is FiveRegisterInstruction -> insn.registerC
                        is RegisterRangeInstruction -> insn.startRegister
                        else -> continue
                    }
                    // Replace idx so branch targets anchored at NativeRouter.destroy()V still run onShutdown first.
                    m.replaceInstruction(
                        idx,
                        "invoke-static/range { v$routerReg .. v$routerReg }, $PLAYER_BRIDGE_CLASS->onShutdown(Ljava/lang/Object;)V",
                    )
                    m.addInstruction(
                        idx + 1,
                        "invoke-virtual/range { v$routerReg .. v$routerReg }, $NATIVE_ROUTER->destroy()V",
                    )
                    count++
                }
            }
        }
    }
    return count
}

// ---- Generic Version-Resilient Remote Config Boolean Flag Hooker ----

/**
 * Finds Spotify's remote-config `models()` or property descriptor method referencing [flagName]
 * immediately before a `()Z` virtual getter call, and wraps that getter through [runtimeGateMethod]
 * (`(Z)Z`) so the flag is live/restart-toggleable with zero hardcoded obfuscated class names!
 */
internal fun hookRemoteConfigBooleanFlag(
    flagName: String,
    runtimeGateMethod: String,
    scopeHint: String? = null,
): Boolean {
    val state = currentState()
    val targets = mutableListOf<Pair<String, String>>()

    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (method in cls.methods) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            var hasScope = scopeHint == null
            if (!hasScope) {
                hasScope = insns.any {
                    (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                        it.stringRefOrNull() == scopeHint
                }
            }
            if (!hasScope) continue

            for (i in insns.indices) {
                if (insns[i].opcode != Opcode.CONST_STRING && insns[i].opcode != Opcode.CONST_STRING_JUMBO) continue
                val str = insns[i].stringRefOrNull() ?: continue
                if (str != flagName) continue
                // 1) Forward scan: multi-property RemoteConfig models() places const-string flagName before ()Z getter;
                //    stop at <init> (INVOKE_DIRECT) or another flag const-string so we never cross into a neighbor property.
                var matchedGetter = false
                val end = minOf(insns.size, i + 7)
                for (j in i + 1 until end) {
                    val op = insns[j].opcode
                    if (op == Opcode.CONST_STRING || op == Opcode.CONST_STRING_JUMBO) {
                        val s = insns[j].stringRefOrNull()
                        if (s != null && s != scopeHint) break
                    } else if (op == Opcode.INVOKE_DIRECT || op == Opcode.INVOKE_DIRECT_RANGE) {
                        break
                    } else if (op == Opcode.INVOKE_VIRTUAL || op == Opcode.INVOKE_VIRTUAL_RANGE) {
                        val ref = insns[j].methodRefOrNull() ?: continue
                        if (ref.parameterTypes.isEmpty() && ref.returnType == "Z" && !ref.definingClass.startsWith("Ljava/")) {
                            targets += ref.definingClass to ref.name
                            matchedGetter = true
                            break
                        }
                    }
                }
                // 2) Backward scan: R8/D8 single-property models() (e.g. android-libs-lyrics) schedules
                //    invoke-virtual {this}, ()Z immediately BEFORE const-string flagName + <init>(String, String, Z)V.
                if (!matchedGetter) {
                    val start = maxOf(0, i - 5)
                    for (j in (i - 1) downTo start) {
                        val op = insns[j].opcode
                        if (op == Opcode.CONST_STRING || op == Opcode.CONST_STRING_JUMBO) {
                            val s = insns[j].stringRefOrNull()
                            if (s != null && s != scopeHint) break
                        } else if (op == Opcode.INVOKE_DIRECT || op == Opcode.INVOKE_DIRECT_RANGE) {
                            break
                        } else if (op == Opcode.INVOKE_VIRTUAL || op == Opcode.INVOKE_VIRTUAL_RANGE) {
                            val ref = insns[j].methodRefOrNull() ?: continue
                            if (ref.definingClass == cls.type && ref.parameterTypes.isEmpty() && ref.returnType == "Z") {
                                targets += ref.definingClass to ref.name
                                break
                            }
                        }
                    }
                }
            }
        }
    }

    var patched = 0
    for ((owner, name) in targets.distinct()) {
        val key = "$owner->$name()Z::$runtimeGateMethod"
        if (!state.hookedMethods.add(key)) {
            patched++
            continue
        }
        val cls = mutableClassDefByOrNull(owner) ?: continue
        val m = cls.methods.firstOrNull {
            it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Z" && it.implementation != null
        } ?: continue
        val returns = m.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN }.map { it.index }.reversed()
        if (returns.isEmpty()) continue
        for (idx in returns) {
            val reg = (m.getInstruction(idx) as OneRegisterInstruction).registerA
            m.replaceInstruction(idx, "invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->$runtimeGateMethod(Z)Z")
            m.addInstructions(
                idx + 1,
                """
                    move-result v$reg
                    return v$reg
                """.trimIndent(),
            )
        }
        patched++
        logger.info("RemoteConfig flag '$flagName' hooked on $owner->$name()Z")
    }
    return patched > 0
}

/**
 * Hooks reactive preference repository classes whose `<clinit>` registers [prefKeyName]
 * (e.g. `"create_button_enabled"`) and whose `<init>` loads the initial boolean via
 * `invoke-interface (<KeyType>, Z)Z` -> `move-result vR` -> `Boolean.valueOf(Z)`.
 */
private fun Instruction.referencesRegister(reg: Int): Boolean = when (this) {
    is FiveRegisterInstruction ->
        listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount).contains(reg)
    is RegisterRangeInstruction -> reg in startRegister until (startRegister + registerCount)
    is ThreeRegisterInstruction -> registerA == reg || registerB == reg || registerC == reg
    is TwoRegisterInstruction -> registerA == reg || registerB == reg
    is OneRegisterInstruction -> registerA == reg
    else -> false
}

private fun isFlowRegSafeToOverwrite(insns: List<Instruction>, afterIdx: Int, reg: Int): Boolean {
    var sawBranch = false
    for (k in afterIdx until insns.size) {
        val insn = insns[k]
        val op = insn.opcode
        if (!sawBranch) {
            val pureOverwrite = when (op) {
                Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT,
                Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16,
                Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO, Opcode.CONST_CLASS,
                Opcode.NEW_INSTANCE, Opcode.SGET, Opcode.SGET_WIDE, Opcode.SGET_OBJECT,
                Opcode.SGET_BOOLEAN, Opcode.SGET_BYTE, Opcode.SGET_CHAR, Opcode.SGET_SHORT,
                -> (insn as? OneRegisterInstruction)?.registerA == reg
                Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
                Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
                Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT,
                Opcode.IGET_BOOLEAN, Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT,
                -> (insn as? TwoRegisterInstruction)?.let { it.registerA == reg && it.registerB != reg } == true
                else -> false
            }
            if (pureOverwrite) return true
        }
        if (insn.referencesRegister(reg)) return false
        if (op == Opcode.GOTO || op == Opcode.GOTO_16 || op == Opcode.GOTO_32 ||
            op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH ||
            op.name.startsWith("IF_")
        ) {
            sawBranch = true
        }
    }
    return true
}

internal fun hookBooleanPrefRepositoryInitialValue(
    prefKeyName: String,
    runtimeGateMethod: String,
    runtimeFlowWrapperMethod: String? = null,
): Boolean {
    val state = currentState()
    val targets = mutableListOf<Pair<String, String?>>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val clinit = cls.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
        val clinitInsns = clinit.implementation?.instructions?.toList() ?: return@classDefForEach
        val strIdx = clinitInsns.indexOfFirst {
            (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                it.stringRefOrNull() == prefKeyName
        }
        if (strIdx < 0) return@classDefForEach
        // Resolve the static key field stored immediately after const-string prefKeyName in <clinit>
        var keyFieldName: String? = null
        val lookEnd = minOf(clinitInsns.size, strIdx + 8)
        for (k in strIdx + 1 until lookEnd) {
            if (clinitInsns[k].opcode == Opcode.SPUT_OBJECT) {
                val f = clinitInsns[k].fieldRefOrNull()
                if (f != null && f.definingClass == cls.type) {
                    keyFieldName = f.name
                    break
                }
            }
        }
        targets += cls.type to keyFieldName
    }

    var hooked = 0
    for ((type, keyFieldName) in targets) {
        val key = "$type::<init>::$prefKeyName::$runtimeGateMethod"
        if (!state.hookedMethods.add(key)) {
            hooked++
            continue
        }
        val cls = mutableClassDefByOrNull(type) ?: continue
        for (m in cls.methods) {
            if (m.name != "<init>" || m.implementation == null) continue
            val insns = m.instructions.toList()
            val candidates = mutableListOf<Int>()
            for (i in insns.indices) {
                val op = insns[i].opcode
                if (op != Opcode.INVOKE_INTERFACE && op != Opcode.INVOKE_INTERFACE_RANGE) continue
                val ref = insns[i].methodRefOrNull() ?: continue
                if (ref.returnType != "Z" || ref.parameterTypes.size != 2 || ref.parameterTypes[1] != "Z") continue
                if (i + 1 >= insns.size || insns[i + 1].opcode != Opcode.MOVE_RESULT) continue
                candidates += i
            }
            if (candidates.isEmpty()) continue
            val matchedIdx = if (keyFieldName != null) {
                candidates.firstOrNull { idx ->
                    val arg1Reg = when (val call = insns[idx]) {
                        is FiveRegisterInstruction -> call.registerD
                        is RegisterRangeInstruction -> call.startRegister + 1
                        else -> -1
                    }
                    if (arg1Reg < 0) {
                        false
                    } else {
                        val scanStart = maxOf(0, idx - 24)
                        var bound = false
                        for (k in (idx - 1) downTo scanStart) {
                            if (insns[k].opcode == Opcode.SGET_OBJECT) {
                                val f = insns[k].fieldRefOrNull()
                                val dst = (insns[k] as? OneRegisterInstruction)?.registerA
                                if (dst == arg1Reg) {
                                    bound = f != null && f.definingClass == type && f.name == keyFieldName
                                    break
                                }
                            }
                        }
                        bound
                    }
                }
            } else if (candidates.size == 1) {
                candidates.first()
            } else {
                null
            }
            if (matchedIdx != null) {
                var wrappedFlow = false
                if (runtimeFlowWrapperMethod != null) {
                    // Locate stateIn(Flow, CoroutineScope, SharingStarted, initialValue: Object) after matchedIdx + 1
                    val flowEnd = minOf(insns.size, matchedIdx + 12)
                    for (j in (matchedIdx + 2) until flowEnd) {
                        val op = insns[j].opcode
                        if (op != Opcode.INVOKE_STATIC && op != Opcode.INVOKE_STATIC_RANGE) continue
                        val sref = insns[j].methodRefOrNull() ?: continue
                        if (sref.parameterTypes.size == 4 &&
                            sref.parameterTypes[3].toString() == "Ljava/lang/Object;" &&
                            sref.returnType != "V"
                        ) {
                            val flowReg = when (val sc = insns[j]) {
                                is FiveRegisterInstruction -> sc.registerC
                                is RegisterRangeInstruction -> sc.startRegister
                                else -> -1
                            }
                            val flowParamType = sref.parameterTypes[0].toString()
                            val flowDef = classDefByOrNull(flowParamType)
                            val isConcreteInterface = flowParamType != "Ljava/lang/Object;" &&
                                flowDef != null &&
                                AccessFlags.INTERFACE.isSet(flowDef.accessFlags)
                            if (flowReg in 0..255 && isConcreteInterface && isFlowRegSafeToOverwrite(insns, j + 1, flowReg)) {
                                // Insert at j FIRST (j >= matchedIdx + 2) so descending order keeps matchedIdx + 2 exact!
                                m.addInstructions(
                                    j,
                                    """
                                        invoke-static/range { v$flowReg .. v$flowReg }, $RUNTIME_CLASS->$runtimeFlowWrapperMethod(Ljava/lang/Object;)Ljava/lang/Object;
                                        move-result-object v$flowReg
                                        check-cast v$flowReg, $flowParamType
                                    """.trimIndent(),
                                )
                                wrappedFlow = true
                                break
                            }
                        }
                    }
                }
                val reg = (insns[matchedIdx + 1] as OneRegisterInstruction).registerA
                m.addInstructions(
                    matchedIdx + 2,
                    """
                        invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->$runtimeGateMethod(Z)Z
                        move-result v$reg
                    """.trimIndent(),
                )
                hooked++
                logger.info("Pref repository '$prefKeyName' hooked on $type-><init> (field=${keyFieldName ?: "single"}, flowWrapped=$wrappedFlow)")
            }
        }
    }
    return hooked > 0
}

// ---- Audio Session Capture Hook (Standard Android AudioEffect DSP — Zero Audio Capture!) ----

internal fun ensureAudioSessionHooked(): Int {
    val state = currentState()
    if (state.audioSessionHooked) return 1
    ensureSpotifyLifecycleHooked()

    val classesToPatch = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val callsAudioSession = cls.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                val ref = insn.methodRefOrNull()
                ref != null && ref.name == "getAudioSessionId" && ref.returnType == "I" && ref.parameterTypes.isEmpty() &&
                    (ref.definingClass == "Landroid/media/AudioTrack;" || ref.definingClass == "Landroid/media/MediaPlayer;")
            } == true
        }
        if (callsAudioSession) classesToPatch += cls.type
    }

    var hooked = 0
    for (type in classesToPatch) {
        val cls = mutableClassDefBy(type)
        for (m in cls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            val hits = insns.indices.filter { i ->
                val ref = insns[i].methodRefOrNull()
                ref != null && ref.name == "getAudioSessionId" && ref.returnType == "I" && ref.parameterTypes.isEmpty() &&
                    (ref.definingClass == "Landroid/media/AudioTrack;" || ref.definingClass == "Landroid/media/MediaPlayer;") &&
                    insns.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT
            }.reversed()
            for (idx in hits) {
                val reg = (insns[idx + 1] as OneRegisterInstruction).registerA
                m.addInstruction(
                    idx + 2,
                    "invoke-static/range { v$reg .. v$reg }, $AUDIO_STUDIO_CLASS->onAudioSessionId(I)V",
                )
                hooked++
            }
        }
    }
    // Also hook AudioManager.generateAudioSessionId()I calls if Spotify creates sessions centrally
    val genClasses = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val hasGen = cls.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                val ref = insn.methodRefOrNull()
                ref?.definingClass == "Landroid/media/AudioManager;" && ref.name == "generateAudioSessionId" && ref.returnType == "I"
            } == true
        }
        if (hasGen) genClasses += cls.type
    }
    for (type in genClasses) {
        val cls = mutableClassDefBy(type)
        for (m in cls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            val hits = insns.indices.filter { i ->
                val ref = insns[i].methodRefOrNull()
                ref?.definingClass == "Landroid/media/AudioManager;" && ref.name == "generateAudioSessionId" &&
                    ref.returnType == "I" && insns.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT
            }.reversed()
            for (idx in hits) {
                val reg = (insns[idx + 1] as OneRegisterInstruction).registerA
                m.addInstruction(
                    idx + 2,
                    "invoke-static/range { v$reg .. v$reg }, $AUDIO_STUDIO_CLASS->onAudioSessionId(I)V",
                )
                hooked++
            }
        }
    }

    state.audioSessionHooked = true
    logger.info("AudioStudio DSP hooked $hooked audio session sites")
    return hooked
}

// ---- Unified Live-Toggleable Media Filter Hook (Audio-Only Mode + Block Cover Images) ----

private class MediaCallTarget(
    val owner: String,
    val name: String,
    val descriptor: String,
    val virtual: Boolean = false,
) {
    val key = "$owner->$name$descriptor"
    val extDesc = if (virtual) "($owner${descriptor.substring(1)}" else descriptor
}

private val MEDIA_CALL_TARGETS = listOf(
    MediaCallTarget(BITMAP_FACTORY, "decodeStream", "(Ljava/io/InputStream;)Landroid/graphics/Bitmap;"),
    MediaCallTarget(BITMAP_FACTORY, "decodeStream", "(Ljava/io/InputStream;Landroid/graphics/Rect;Landroid/graphics/BitmapFactory\$Options;)Landroid/graphics/Bitmap;"),
    MediaCallTarget(BITMAP_FACTORY, "decodeByteArray", "([BII)Landroid/graphics/Bitmap;"),
    MediaCallTarget(BITMAP_FACTORY, "decodeByteArray", "([BIILandroid/graphics/BitmapFactory\$Options;)Landroid/graphics/Bitmap;"),
    MediaCallTarget(BITMAP_FACTORY, "decodeFile", "(Ljava/lang/String;)Landroid/graphics/Bitmap;"),
    MediaCallTarget(BITMAP_FACTORY, "decodeFile", "(Ljava/lang/String;Landroid/graphics/BitmapFactory\$Options;)Landroid/graphics/Bitmap;"),
    MediaCallTarget(BITMAP_FACTORY, "decodeFileDescriptor", "(Ljava/io/FileDescriptor;)Landroid/graphics/Bitmap;"),
    MediaCallTarget(BITMAP_FACTORY, "decodeFileDescriptor", "(Ljava/io/FileDescriptor;Landroid/graphics/Rect;Landroid/graphics/BitmapFactory\$Options;)Landroid/graphics/Bitmap;"),
    MediaCallTarget(IMAGE_DECODER, "decodeBitmap", "(Landroid/graphics/ImageDecoder\$Source;)Landroid/graphics/Bitmap;"),
    MediaCallTarget(IMAGE_DECODER, "decodeBitmap", "(Landroid/graphics/ImageDecoder\$Source;Landroid/graphics/ImageDecoder\$OnHeaderDecodedListener;)Landroid/graphics/Bitmap;"),
    MediaCallTarget(IMAGE_DECODER, "decodeDrawable", "(Landroid/graphics/ImageDecoder\$Source;)Landroid/graphics/drawable/Drawable;"),
    MediaCallTarget(IMAGE_DECODER, "decodeDrawable", "(Landroid/graphics/ImageDecoder\$Source;Landroid/graphics/ImageDecoder\$OnHeaderDecodedListener;)Landroid/graphics/drawable/Drawable;"),
    MediaCallTarget(DRAWABLE_CLASS, "createFromStream", "(Ljava/io/InputStream;Ljava/lang/String;)Landroid/graphics/drawable/Drawable;"),
    MediaCallTarget(DRAWABLE_CLASS, "createFromPath", "(Ljava/lang/String;)Landroid/graphics/drawable/Drawable;"),
    MediaCallTarget(MEDIA_CODEC_LIST, "getCodecInfos", "()[Landroid/media/MediaCodecInfo;", virtual = true),
    MediaCallTarget(MEDIA_CODEC_LIST, "findDecoderForFormat", "(Landroid/media/MediaFormat;)Ljava/lang/String;", virtual = true),
    MediaCallTarget(MEDIA_CODEC, "createDecoderByType", "(Ljava/lang/String;)Landroid/media/MediaCodec;"),
    MediaCallTarget(MEDIA_CODEC, "createByCodecName", "(Ljava/lang/String;)Landroid/media/MediaCodec;"),
).associateBy { it.key }

private val MEDIA_FILTER_OWNERS = setOf(BITMAP_FACTORY, IMAGE_DECODER, DRAWABLE_CLASS, MEDIA_CODEC, MEDIA_CODEC_LIST)

internal fun ensureMediaFilterHooked(): Int {
    val state = currentState()
    if (state.mediaFilterHooked) return 1
    ensureSpotifyLifecycleHooked()

    fun Instruction.mediaReplacementOrNull(): String? {
        val isStatic = opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE
        val isVirtual = opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE
        if (!isStatic && !isVirtual) return null
        val ref = methodRefOrNull() ?: return null
        if (ref.definingClass !in MEDIA_FILTER_OWNERS) return null
        val key = "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"
        val target = MEDIA_CALL_TARGETS[key] ?: return null
        if (target.virtual != isVirtual) return null
        val extMethod = "$MEDIA_FILTER_CLASS->${target.name}${target.extDesc}"
        return when (this) {
            is FiveRegisterInstruction -> {
                val regs = listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount).joinToString { "v$it" }
                "invoke-static { $regs }, $extMethod"
            }
            is RegisterRangeInstruction -> {
                val last = startRegister + registerCount - 1
                "invoke-static/range { v$startRegister .. v$last }, $extMethod"
            }
            else -> null
        }
    }

    val classes = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        if (cls.methods.any { m -> m.implementation?.instructions?.any { it.mediaReplacementOrNull() != null } == true }) {
            classes += cls.type
        }
    }
    var count = 0
    for (type in classes) {
        val cls = mutableClassDefBy(type)
        for (m in cls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices) {
                val rep = insns[i].mediaReplacementOrNull() ?: continue
                m.replaceInstruction(i, rep)
                count++
            }
        }
    }
    if (count == 0) throw PatchException("Spotify: No MediaCodec / BitmapFactory call sites found for media filter")
    state.mediaFilterHooked = true
    logger.info("MediaFilter hooked $count calls across ${classes.size} classes")
    return count
}

// ---- SpotifyMainActivity Input Hooks (Confirm Exit + Volume Key Track Skip) ----

internal fun ensureMainActivityInputHooked() {
    val state = currentState()
    if (state.mainActivityInputHooked) return
    ensureSpotifyLifecycleHooked()

    // Walk up SpotifyMainActivity's superclass chain to locate existing (possibly final) declarations
    // so we never synthesize an illegal override of a final superclass method (LinkageError).
    fun findInHierarchy(name: String, params: List<String>, ret: String): Pair<String, MutableMethod>? {
        var cur: String? = SPOTIFY_MAIN_ACTIVITY
        while (cur != null && cur != "Landroid/app/Activity;" && cur != "Ljava/lang/Object;") {
            val def = classDefByOrNull(cur) ?: break
            val hit = def.methods.firstOrNull {
                it.name == name && it.parameterTypes.map(CharSequence::toString) == params &&
                    it.returnType == ret && it.implementation != null
            }
            if (hit != null) {
                val mut = mutableClassDefBy(def.type).methods.single {
                    it.name == name && it.parameterTypes.map(CharSequence::toString) == params && it.returnType == ret
                }
                return def.type to mut
            }
            cur = def.superclass
        }
        return null
    }

    val mainAct = mutableClassDefByOrNull(SPOTIFY_MAIN_ACTIVITY)
        ?: throw PatchException("Spotify: SpotifyMainActivity not found")

    // 1. onBackPressed()V (handles both concrete methods with locals & 1-register ComponentActivity dispatchers)
    val backHit = findInHierarchy("onBackPressed", emptyList(), "V")
    if (backHit != null) {
        val (ownerType, backMethod) = backHit
        if (backMethod.localRegisterCount() >= 1) {
            val first = backMethod.getInstruction(0)
            backMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->shouldBlockFirstBackPress(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :allow_back
                    return-void
                """.trimIndent(),
                ExternalLabel("allow_back", first),
            )
            logger.info("Hooked existing onBackPressed()V on $ownerType")
        } else {
            // ComponentActivity.onBackPressed() often has registerCount=1 (only p0):
            // invoke-virtual {v0}, getDispatcher -> move-result-object v0 -> invoke-virtual {v0}, onBackPressed -> return-void
            val insns = backMethod.instructions.toList()
            val getDisp = insns.getOrNull(0)?.takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.methodRefOrNull()
            val runDisp = insns.getOrNull(2)?.takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.methodRefOrNull()
            if (insns.size == 4 && getDisp != null && runDisp != null &&
                getDisp.parameterTypes.isEmpty() && runDisp.parameterTypes.isEmpty() &&
                insns[1].opcode == Opcode.MOVE_RESULT_OBJECT && insns[3].opcode == Opcode.RETURN_VOID
            ) {
                val ownerCls = mutableClassDefBy(ownerType)
                val replacement = ImmutableMethod(
                    ownerType,
                    "onBackPressed",
                    emptyList(),
                    "V",
                    backMethod.accessFlags,
                    backMethod.annotations,
                    backMethod.hiddenApiRestrictions,
                    MutableMethodImplementation(2),
                ).toMutable()
                replacement.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->shouldBlockFirstBackPress(Landroid/app/Activity;)Z
                        move-result v0
                        if-eqz v0, :allow_back
                        return-void
                        :allow_back
                        invoke-virtual { p0 }, ${getDisp.definingClass}->${getDisp.name}()${getDisp.returnType}
                        move-result-object v0
                        invoke-virtual { v0 }, ${runDisp.definingClass}->${runDisp.name}()${runDisp.returnType}
                        return-void
                    """.trimIndent(),
                )
                ownerCls.methods.remove(backMethod)
                ownerCls.methods.add(replacement)
                logger.info("Hooked 1-register final onBackPressed()V on $ownerType with widened locals")
            } else {
                logger.warning("Skipping onBackPressed()V on $ownerType (unsupported 0-local body shape)")
            }
        }
    } else {
        val superCls = mainAct.superclass ?: "Landroid/app/Activity;"
        val synth = ImmutableMethod(
            mainAct.type,
            "onBackPressed",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable()
        synth.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->shouldBlockFirstBackPress(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :allow_back
                return-void
                :allow_back
                invoke-super { p0 }, $superCls->onBackPressed()V
                return-void
            """.trimIndent(),
        )
        mainAct.methods.add(synth)
    }

    // 2. dispatchKeyEvent(Landroid/view/KeyEvent;)Z (hooks ancestor final method cleanly — zero LinkageError!)
    val keyEvent = "Landroid/view/KeyEvent;"
    val keyHit = findInHierarchy("dispatchKeyEvent", listOf(keyEvent), "Z")
    if (keyHit != null) {
        val (ownerType, keyMethod) = keyHit
        if (keyMethod.localRegisterCount() >= 1) {
            val first = keyMethod.getInstruction(0)
            keyMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onDispatchKeyEvent(Landroid/app/Activity;$keyEvent)Z
                    move-result v0
                    if-eqz v0, :pass_key
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("pass_key", first),
            )
            logger.info("Hooked existing dispatchKeyEvent(KeyEvent)Z on $ownerType")
        } else {
            logger.warning("Skipping dispatchKeyEvent on $ownerType (0 local registers)")
        }
    } else {
        val superCls = mainAct.superclass ?: "Landroid/app/Activity;"
        val synth = ImmutableMethod(
            mainAct.type,
            "dispatchKeyEvent",
            listOf(ImmutableMethodParameter(keyEvent, null, "event")),
            "Z",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(3),
        ).toMutable()
        synth.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onDispatchKeyEvent(Landroid/app/Activity;$keyEvent)Z
                move-result v0
                if-eqz v0, :pass_key
                const/4 v0, 0x1
                return v0
                :pass_key
                invoke-super { p0, p1 }, $superCls->dispatchKeyEvent($keyEvent)Z
                move-result v0
                return v0
            """.trimIndent(),
        )
        mainAct.methods.add(synth)
    }

    state.mainActivityInputHooked = true
}

// ---- Home Non-Ad Section Filter (Hide Podcasts & Hide Video Shelves — Never Touches Ads!) ----

internal fun ensureHomeSectionFilterHooked(): Int {
    val state = currentState()
    if (state.homeSectionFilterHooked) return 1
    ensureSpotifyLifecycleHooked()

    val targetTypes = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        if (cls.type.endsWith("/HomeStructure;") || cls.type.endsWith("/HomePageComponent;")) {
            targetTypes += cls.type
        }
    }
    var hooked = 0
    for (type in targetTypes) {
        val cls = mutableClassDefByOrNull(type) ?: continue
        for (m in cls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            if (m.parameterTypes.isNotEmpty()) continue
            val isDirectList = m.returnType == "Ljava/util/List;"
            val isListSubinterface = !isDirectList && classDefByOrNull(m.returnType)?.interfaces?.contains("Ljava/util/List;") == true
            if (!isDirectList && !isListSubinterface) continue
            val readsSections = insns.any {
                it.opcode == Opcode.IGET_OBJECT && it.fieldRefOrNull()?.name?.contains("section", ignoreCase = true) == true
            }
            if (!readsSections) continue
            val retIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }.reversed()
            if (retIndices.isEmpty()) continue
            for (retIdx in retIndices) {
                val reg = (insns[retIdx] as OneRegisterInstruction).registerA
                m.replaceInstruction(
                    retIdx,
                    "invoke-static/range { v$reg .. v$reg }, $PLAYER_THEME_CLASS->filterHomeSections(Ljava/util/List;)Ljava/util/List;",
                )
                val tail = if (isDirectList) {
                    """
                        move-result-object v$reg
                        return-object v$reg
                    """.trimIndent()
                } else {
                    """
                        move-result-object v$reg
                        check-cast v$reg, ${m.returnType}
                        return-object v$reg
                    """.trimIndent()
                }
                m.addInstructions(retIdx + 1, tail)
            }
            hooked++
        }
    }
    state.homeSectionFilterHooked = true
    logger.info("HomeSectionFilter hooked $hooked non-ad section list getters")
    return hooked
}
