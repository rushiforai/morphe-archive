// patches/src/main/kotlin/app/zaxor/patches/soundcloud/shared/SoundCloudHookEngine.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Idempotent SoundCloud bytecode & resource helpers
// Portions derived from 2kshoka/morphe-patches, longthree1/morphe-patches, and Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.DUPLICATE_FILTER_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.EXTENSION_PREFIX
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.LISTENING_STATS_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.LYRICS_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.NAV_TABS_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.PLAYBACK_SPEED_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.PLAY_MODE_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.PLAYER_EXTRAS_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.QUEUE_EXPORT_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.REPOSTS_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.RUNTIME_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SETTINGS_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SLEEP_MENU_ITEM_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.TryBlock
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.NodeList
import java.util.WeakHashMap

private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val COLLECTION = "Ljava/util/Collection;"
private const val KOTLIN_COLLECTIONS = "Lkotlin/collections/CollectionsKt;"

private class SoundCloudRunState {
    var applicationClass: String? = null
    var launcherActivity: String? = null
    var lifecycleHooked = false
    var exoPlayHooked = false
    var progressHooked = false
    var exoStateHooked = false
    var sleepMenuHooked = false
    var navTabsHooked = false
    var clipboardShareHooked = false
    var streamFilterHooked = false
    var queueManagerCaptured = false
    var mediaMetadataHooked = false
    var sectionsFilterHooked = false
    var idleDiscoverStopped = false
    var mediaPlaybackStateHooked = false
    var playerPageBindHooked = false
    var mainActivityInputHooked = false
}

private val runStates = WeakHashMap<Any, SoundCloudRunState>()

private fun currentState(): SoundCloudRunState = synchronized(runStates) {
    runStates.getOrPut(packageMetadata) { SoundCloudRunState() }
}

// ---------------------------------------------------------------- Common Method & Instruction Helpers

internal fun Instruction.methodRefOrNull(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.fieldRefOrNull(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Instruction.typeRefOrNull(): TypeReference? =
    (this as? ReferenceInstruction)?.reference as? TypeReference

internal fun Method.stringConstants(): Set<String> = implementation?.instructions?.mapNotNull {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
}?.toSet().orEmpty()

internal fun MutableMethod.parameterWordCount(): Int {
    val thisSlot = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val paramWords = parameterTypes.sumOf { p ->
        val s = p.toString()
        if (s == "J" || s == "D") 2 else 1
    }
    return thisSlot + paramWords
}

internal fun MutableMethod.localRegisterCount(): Int {
    val impl = implementation ?: return 0
    return (impl.registerCount - parameterWordCount()).coerceAtLeast(0)
}

internal fun MutableMethod.indexAfterSuperCall(superName: String): Int {
    val idx = instructions.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_SUPER && insn.methodRefOrNull()?.name == superName
    }
    return if (idx >= 0) idx + 1 else 0
}

internal fun exactMethodOrNull(
    ownerDescriptor: String,
    name: String? = null,
    returnType: String? = null,
    parameters: List<String>? = null,
): MutableMethod? {
    val cls = mutableClassDefByOrNull(ownerDescriptor) ?: return null
    val matches = cls.methods.filter { m ->
        m.implementation != null &&
            (name == null || m.name == name) &&
            (returnType == null || m.returnType == returnType) &&
            (parameters == null || m.parameterTypes.map(CharSequence::toString) == parameters)
    }
    return matches.singleOrNull()
}

internal fun exactMethod(
    ownerDescriptor: String,
    name: String? = null,
    returnType: String? = null,
    parameters: List<String>? = null,
): MutableMethod = exactMethodOrNull(ownerDescriptor, name, returnType, parameters)
    ?: throw PatchException("SoundCloud method not found or ambiguous: $ownerDescriptor->$name($parameters)$returnType")

internal fun MutableMethod.indexOfFirstOrThrow(
    startIndex: Int = 0,
    what: String = "instruction",
    predicate: (Instruction) -> Boolean,
): Int {
    val list = instructions.toList()
    for (i in startIndex until list.size) {
        if (predicate(list[i])) return i
    }
    throw PatchException("SoundCloud $what not found in ${definingClass}->${name}")
}

internal fun MutableMethod.indexOfLastOrThrow(
    startIndex: Int = instructions.count() - 1,
    what: String = "instruction",
    predicate: (Instruction) -> Boolean,
): Int {
    val list = instructions.toList()
    for (i in minOf(startIndex, list.lastIndex) downTo 0) {
        if (predicate(list[i])) return i
    }
    throw PatchException("SoundCloud $what not found in ${definingClass}->${name}")
}

internal fun MutableMethod.insertBeforeLastReturnVoid(smali: String) {
    val idx = indexOfLastOrThrow(what = "return-void") { it.opcode == Opcode.RETURN_VOID }
    addInstructions(idx, smali.trimIndent())
}

internal fun MutableMethod.wrapLastReturnedObject(staticCall: String, castTo: String? = null) {
    val idx = indexOfLastOrThrow(what = "return-object") { it.opcode == Opcode.RETURN_OBJECT }
    val reg = (getInstruction(idx) as OneRegisterInstruction).registerA
    val cast = castTo?.let { "\ncheck-cast v$reg, $it" }.orEmpty()
    // Replace the return instruction in place so any branch targeting it executes the wrapper first.
    replaceInstruction(idx, "invoke-static/range { v$reg .. v$reg }, $staticCall")
    addInstructions(
        idx + 1,
        """
            move-result-object v$reg$cast
            return-object v$reg
        """.trimIndent(),
    )
}

internal fun MutableMethod.wrapEveryReturn(
    returnOpcode: Opcode,
    staticCall: String,
    castTo: String? = null,
) {
    val (moveOp, returnOp) = when (returnOpcode) {
        Opcode.RETURN_OBJECT -> "move-result-object" to "return-object"
        Opcode.RETURN_WIDE -> "move-result-wide" to "return-wide"
        else -> "move-result" to "return"
    }
    val indices = instructions.withIndex()
        .filter { it.value.opcode == returnOpcode }
        .map { it.index }
        .sortedDescending()
    if (indices.isEmpty()) {
        throw PatchException("SoundCloud $returnOpcode not found in ${definingClass}->${name}")
    }
    for (idx in indices) {
        val reg = (getInstruction(idx) as OneRegisterInstruction).registerA
        val cast = castTo?.let { "\ncheck-cast v$reg, $it" }.orEmpty()
        // Replace the return instruction in place so branches jumping directly to it cannot bypass the wrapper.
        replaceInstruction(idx, "invoke-static/range { v$reg .. v$reg }, $staticCall")
        addInstructions(
            idx + 1,
            """
                $moveOp v$reg$cast
                $returnOp v$reg
            """.trimIndent(),
        )
    }
}

internal sealed interface GuardExit {
    val readAnswer: String
    val smali: String

    object ReturnVoid : GuardExit {
        override val readAnswer = "move-result"
        override val smali = "return-void"
    }

    object ReturnTrue : GuardExit {
        override val readAnswer = "move-result"
        override val smali = "const/4 v0, 0x1\nreturn v0"
    }

    object ReturnFalse : GuardExit {
        override val readAnswer = "move-result"
        override val smali = "const/4 v0, 0x0\nreturn v0"
    }

    class Custom(override val readAnswer: String, override val smali: String) : GuardExit
}

internal enum class FiresOn(private val branch: String) {
    TRUE("if-eqz"),
    FALSE("if-nez"),
    ;

    fun skip(reg: String, label: String) = "$branch $reg, :$label"
}

internal fun MutableMethod.insertGuard(
    call: String,
    exit: GuardExit,
    fires: FiresOn = FiresOn.TRUE,
    prelude: String = "",
    index: Int = 0,
    labelName: String = "zaxor_original",
) {
    if (localRegisterCount() < 1) {
        throw PatchException("insertGuard requires >=1 local register in $definingClass->$name")
    }
    addInstructionsWithLabels(
        index,
        listOf(prelude, call, "${exit.readAnswer} v0", fires.skip("v0", labelName), exit.smali)
            .filter { it.isNotEmpty() }
            .joinToString("\n"),
        ExternalLabel(labelName, getInstruction(index)),
    )
}

internal fun MutableMethod.replaceVirtualWithStatic(
    index: Int,
    instruction: Instruction,
    staticTarget: ImmutableMethodReference,
): Boolean {
    val replacement = when (instruction.opcode) {
        Opcode.INVOKE_VIRTUAL -> {
            val ins = instruction as FiveRegisterInstruction
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC,
                ins.registerCount,
                ins.registerC,
                ins.registerD,
                ins.registerE,
                ins.registerF,
                ins.registerG,
                staticTarget,
            )
        }
        Opcode.INVOKE_VIRTUAL_RANGE -> {
            val ins = instruction as RegisterRangeInstruction
            BuilderInstruction3rc(
                Opcode.INVOKE_STATIC_RANGE,
                ins.startRegister,
                ins.registerCount,
                staticTarget,
            )
        }
        else -> return false
    }
    replaceInstruction(index, replacement)
    return true
}

// ---------------------------------------------------------------- XML & Manifest Helpers

internal fun NodeList.findElementByAttr(attribute: String, value: String): Element? {
    for (i in 0 until length) {
        val el = item(i) as? Element ?: continue
        if (el.getAttribute(attribute) == value) return el
    }
    return null
}

internal fun Document.el(
    tag: String,
    vararg attrs: Pair<String, String>,
    children: List<Element> = emptyList(),
): Element = createElement(tag).apply {
    for ((k, v) in attrs) setAttribute(k, v)
    children.forEach(::appendChild)
}

internal fun addStringResourceIfMissing(name: String, text: String, path: String = "res/values/strings.xml") {
    document(path).use { doc ->
        val root = doc.documentElement
        val existing = doc.getElementsByTagName("string").findElementByAttr("name", name)
        if (existing == null) {
            root.appendChild(
                doc.createElement("string").apply {
                    setAttribute("name", name)
                    textContent = text
                },
            )
        }
    }
}

private fun resolveManifestEntryPoints(state: SoundCloudRunState) {
    if (state.applicationClass != null && state.launcherActivity != null) return
    document("AndroidManifest.xml").use { manifest ->
        val pkg = manifest.documentElement.getAttribute("package").orEmpty()
        fun qualify(raw: String): String? = when {
            raw.isEmpty() -> null
            raw.startsWith(".") -> pkg + raw
            '.' !in raw -> "$pkg.$raw"
            else -> raw
        }

        if (state.applicationClass == null) {
            val appEl = manifest.getElementsByTagName("application").item(0) as? Element
            val rawName = appEl?.getAttribute("android:name").orEmpty()
            state.applicationClass = qualify(rawName)
        }

        fun isLauncher(el: Element): Boolean {
            val filters = el.getElementsByTagName("intent-filter")
            for (f in 0 until filters.length) {
                val filter = filters.item(f) as? Element ?: continue
                fun declares(tag: String, value: String): Boolean {
                    val nodes = filter.getElementsByTagName(tag)
                    for (n in 0 until nodes.length) {
                        val node = nodes.item(n) as? Element ?: continue
                        if (node.getAttribute("android:name") == value) return true
                    }
                    return false
                }
                if (declares("action", "android.intent.action.MAIN") &&
                    declares("category", "android.intent.category.LAUNCHER")
                ) {
                    return true
                }
            }
            return false
        }

        if (state.launcherActivity == null) {
            val activities = manifest.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                if (isLauncher(el)) {
                    qualify(el.getAttribute("android:name").orEmpty())?.let {
                        state.launcherActivity = it
                        return@use
                    }
                }
            }
            val aliases = manifest.getElementsByTagName("activity-alias")
            for (i in 0 until aliases.length) {
                val el = aliases.item(i) as? Element ?: continue
                if (isLauncher(el)) {
                    qualify(el.getAttribute("android:targetActivity").orEmpty())?.let {
                        state.launcherActivity = it
                        return@use
                    }
                }
            }
        }
    }
}

private fun resolveApplicationOnCreate(appClassName: String): MutableMethod {
    var cursor: String? = "L${appClassName.replace('.', '/')};"
    var hops = 0
    while (cursor != null && hops++ < 6) {
        val cls = mutableClassDefByOrNull(cursor) ?: break
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
        if (onCreate != null) return onCreate
        cursor = cls.superclass
    }
    val appDescriptor = "L${appClassName.replace('.', '/')};"
    val appClass = mutableClassDefBy(appDescriptor)
    val superType = appClass.superclass ?: "Landroid/app/Application;"
    val synthesized = ImmutableMethod(
        appDescriptor,
        "onCreate",
        emptyList(),
        "V",
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable()
    synthesized.addInstructions(
        0,
        """
            invoke-super {p0}, $superType->onCreate()V
            return-void
        """.trimIndent(),
    )
    appClass.methods.add(synthesized)
    return synthesized
}

internal fun ensureSoundCloudLifecycleHooked() {
    val state = currentState()
    if (state.lifecycleHooked) return
    resolveManifestEntryPoints(state)

    val appName = state.applicationClass
        ?: throw PatchException("SoundCloud: <application android:name> not found in AndroidManifest.xml")
    val appOnCreate = resolveApplicationOnCreate(appName)
    appOnCreate.addInstruction(
        0,
        "invoke-static {p0}, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
    )

    state.launcherActivity?.let { launcher ->
        val launcherDesc = "L${launcher.replace('.', '/')};"
        exactMethodOrNull(launcherDesc, "onCreate", "V", listOf("Landroid/os/Bundle;"))?.addInstruction(
            0,
            "invoke-static {p0}, $RUNTIME_CLASS->onActivityCreate(Landroid/app/Activity;)V",
        )
    }
    state.lifecycleHooked = true
}

internal fun markSoundCloudFeatureApplied(featureId: String) {
    ensureSoundCloudLifecycleHooked()
    val state = currentState()
    val appName = state.applicationClass
        ?: throw PatchException("SoundCloud: application class not resolved")
    val appOnCreate = resolveApplicationOnCreate(appName)
    if (appOnCreate.localRegisterCount() < 1) {
        throw PatchException("SoundCloud: $appName.onCreate lacks a spare local register.")
    }
    // Insert BEFORE onApplicationCreate(p0) so APPLIED_FEATURES is populated before runtime init runs.
    appOnCreate.addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $SETTINGS_CLASS->markApplied($STRING)V
        """.trimIndent(),
    )
}

internal fun applySoundCloudDefault(key: String, value: String) {
    ensureSoundCloudLifecycleHooked()
    val state = currentState()
    val appName = state.applicationClass
        ?: throw PatchException("SoundCloud: application class not resolved")
    val appOnCreate = resolveApplicationOnCreate(appName)
    if (appOnCreate.localRegisterCount() < 1) {
        throw PatchException("SoundCloud: $appName.onCreate lacks a spare local register.")
    }
    // Insert BEFORE onApplicationCreate(p0) so PATCH_DEFAULTS is ready before runtime init runs.
    appOnCreate.addInstructions(
        0,
        """
            const-string v0, "$key=$value"
            invoke-static {v0}, $SETTINGS_CLASS->applyPatchDefault($STRING)V
        """.trimIndent(),
    )
}

// ---------------------------------------------------------------- Shared Idempotent Feature Hooks

/** Hooks BaseExoPlayer.<play>(PlaybackItem) once for Audio Studio, Speed/Pitch, Crossfade, SleepTimer & Stats. */
internal fun ensureExoPlayerPlayHooked() {
    val state = currentState()
    if (state.exoPlayHooked) return
    val method = exactMethod(
        "${SC_ROOT}exoplayer/BaseExoPlayer;",
        returnType = "V",
        parameters = listOf("${SC_ROOT}playback/core/PlaybackItem;"),
    )
    method.addInstruction(
        0,
        "invoke-static {p0, p1}, $PLAYBACK_SPEED_CLASS->onPlay($OBJECT$OBJECT)V",
    )
    state.exoPlayHooked = true
}

/** Hooks LocalPlayback.<progress>(ProgressChangeEvent) once for Crossfade, ForegroundGuard & Speed reassert. */
internal fun ensureProgressChangedHooked() {
    val state = currentState()
    if (state.progressHooked) return
    val progressEvent = "${SC_ROOT}playback/core/event/ProgressChangeEvent;"
    val method = exactMethod(
        "${SC_ROOT}playback/players/playback/local/LocalPlayback;",
        returnType = "V",
        parameters = listOf(progressEvent),
    )
    if (method.localRegisterCount() < 5) {
        throw PatchException("ensureProgressChangedHooked requires >=5 locals in ${method.definingClass}->${method.name}")
    }
    method.addInstructions(
        0,
        """
            move-object/from16 v4, p1
            iget-wide v0, v4, $progressEvent->b:J
            iget-wide v2, v4, $progressEvent->c:J
            invoke-static/range { v0 .. v3 }, $PLAYBACK_SPEED_CLASS->onProgress(JJ)V
        """.trimIndent(),
    )
    state.progressHooked = true
}

/** Hooks BaseExoPlayer$exoPlayerEventListener$1.onPlayerStateChanged(ZI)V once for local Listening Stats. */
internal fun ensureExoPlayerStateHooked() {
    val state = currentState()
    if (state.exoStateHooked) return
    val method = exactMethodOrNull(
        "${SC_ROOT}exoplayer/BaseExoPlayer\$exoPlayerEventListener\$1;",
        name = "onPlayerStateChanged",
        returnType = "V",
        parameters = listOf("Z", "I"),
    ) ?: return
    method.addInstruction(
        0,
        "invoke-static/range { p1 .. p2 }, $LISTENING_STATS_CLASS->onPlayerState(ZI)V",
    )
    state.exoStateHooked = true
}

/** Hooks Bottom Navigation tabs once (preserving account/system tabs; only hiding optional Home/Feed/Search & applying Start Tab). */
internal fun ensureNavTabsHooked() {
    val state = currentState()
    if (state.navTabsHooked) return

    exactMethod(
        "${SC_ROOT}listeners/navigation/NavigationTargetsProvider;",
        name = "a",
        returnType = "Ljava/util/List;",
        parameters = emptyList(),
    ).wrapLastReturnedObject("$NAV_TABS_CLASS->arrangeTabs(Ljava/util/List;)Ljava/util/List;")

    exactMethodOrNull(
        "${SC_ROOT}ui/main/MainNavigationPresenter;",
        name = "a",
        returnType = OBJECT,
        parameters = listOf(
            "${SC_ROOT}ui/main/MainActivity;",
            "Ljava/util/List;",
            "Lkotlin/coroutines/jvm/internal/ContinuationImpl;",
        ),
    )?.apply {
        val compare = indexOfFirstOrThrow(what = "Intrinsics.areEqual in MainNavigationPresenter") { insn ->
            insn.opcode == Opcode.INVOKE_STATIC && insn.methodRefOrNull()?.let { ref ->
                ref.definingClass == "Lkotlin/jvm/internal/Intrinsics;" &&
                    ref.returnType == "Z" &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf(OBJECT, OBJECT)
            } == true
        }
        addInstructions(
            compare,
            """
                invoke-static { p3 }, $NAV_TABS_CLASS->arrangeTabs(Ljava/util/List;)Ljava/util/List;
                move-result-object p3
            """.trimIndent(),
        )
    }

    exactMethod(
        "${SC_ROOT}ui/main/MainNavigationView;",
        name = "setupMenuItems",
        returnType = "V",
        parameters = listOf("Lcom/google/android/material/navigation/NavigationBarView;"),
    ).apply {
        addInstruction(0, "invoke-static { p1 }, $NAV_TABS_CLASS->rememberSelection(Landroid/view/View;)V")
        insertBeforeLastReturnVoid(
            """
                iget-object v0, p0, ${SC_ROOT}ui/main/MainNavigationView;->navigationModel:${SC_ROOT}foundation/navigation/NavigationModel;
                invoke-static { p1, v0 }, $NAV_TABS_CLASS->hideButtonsAndApplyStartTab(Landroid/view/View;${SC_ROOT}foundation/navigation/NavigationModel;)V
            """.trimIndent(),
        )
    }
    state.navTabsHooked = true
}

/** Rewrites ClipboardManager.setPrimaryClip & Intent.createChooser calls across non-extension classes to clean tracking URLs. */
internal fun ensureClipboardAndShareHooked() {
    val state = currentState()
    if (state.clipboardShareHooked) return

    val clipRef = ImmutableMethodReference(
        RUNTIME_CLASS,
        "interceptClipboard",
        listOf("Landroid/content/ClipboardManager;", "Landroid/content/ClipData;"),
        "V",
    )
    var clipCount = 0
    var shareCount = 0

    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type.startsWith("Landroidx/") || cls.type.startsWith("Landroid/")) {
            return@classDefForEach
        }
        val hasCandidate = cls.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                val ref = insn.methodRefOrNull()
                (ref?.definingClass == "Landroid/content/ClipboardManager;" && ref.name == "setPrimaryClip") ||
                    (ref?.definingClass == "Landroid/content/Intent;" && ref.name == "createChooser")
            } == true
        }
        if (!hasCandidate) return@classDefForEach

        val mutableCls = mutableClassDefBy(cls.type)
        for (method in mutableCls.methods) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            for (i in insns.lastIndex downTo 0) {
                val insn = insns[i]
                val ref = insn.methodRefOrNull() ?: continue
                if ((insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ref.definingClass == "Landroid/content/ClipboardManager;" &&
                    ref.name == "setPrimaryClip" &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/ClipData;")
                ) {
                    if (method.replaceVirtualWithStatic(i, insn, clipRef)) clipCount++
                } else if (insn.opcode == Opcode.INVOKE_STATIC &&
                    ref.definingClass == "Landroid/content/Intent;" &&
                    ref.name == "createChooser" &&
                    ref.parameterTypes.firstOrNull()?.toString() == "Landroid/content/Intent;"
                ) {
                    val intentReg = (insn as FiveRegisterInstruction).registerC
                    method.addInstructions(
                        i,
                        """
                            invoke-static/range { v$intentReg .. v$intentReg }, $RUNTIME_CLASS->cleanShareIntent(Landroid/content/Intent;)Landroid/content/Intent;
                            move-result-object v$intentReg
                        """.trimIndent(),
                    )
                    shareCount++
                }
            }
        }
    }
    if (clipCount + shareCount == 0) {
        throw PatchException("SoundCloud: could not locate clipboard or share chooser call sites for URL cleaning.")
    }
    state.clipboardShareHooked = true
}

internal fun ensureStreamFilterHooked() {
    val state = currentState()
    if (state.streamFilterHooked) return

    val apiCollection = "${SC_ROOT}foundation/api/ApiCollection;"
    val streamExt = "${SC_ROOT}stream/ApiStreamItemExtensions;"

    exactMethod(
        "${SC_ROOT}stream/SoundStreamSyncer;",
        name = "a",
        returnType = "Lio/reactivex/rxjava3/core/Completable;",
        parameters = listOf(apiCollection),
    ).apply {
        indexOfFirstOrThrow(what = "ApiStreamItemExtensions usage") { insn ->
            ((insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                insn.methodRefOrNull()?.definingClass == streamExt) ||
                (insn.opcode == Opcode.SGET_OBJECT && insn.fieldRefOrNull()?.definingClass == streamExt)
        }
        addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $REPOSTS_CLASS->hideReposts(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p1
                check-cast p1, $apiCollection
            """.trimIndent(),
        )
    }

    exactMethodOrNull(
        "${SC_ROOT}features/feed/data/models/following/ApiFollowingFeed;",
        name = "<init>",
        returnType = "V",
        parameters = listOf("Ljava/util/List;", "${SC_ROOT}features/feed/data/models/following/ApiPage;"),
    )?.addInstructions(
        0,
        """
            invoke-static/range { p1 .. p1 }, $REPOSTS_CLASS->hideFollowingReposts(Ljava/util/List;)Ljava/util/List;
            move-result-object p1
        """.trimIndent(),
    )

    state.streamFilterHooked = true
}

/** Captures SoundCloud's singleton PlayQueueManager once for Play Mode and Queue Swipe actions. */
internal fun ensurePlayQueueManagerCaptured() {
    val state = currentState()
    if (state.queueManagerCaptured) return
    val cls = mutableClassDefByOrNull("${SC_ROOT}features/playqueue/PlayQueueManager;") ?: return
    val ctor = cls.methods.firstOrNull { it.name == "<init>" && it.implementation != null } ?: return
    ctor.insertBeforeLastReturnVoid(
        "invoke-static/range { p0 .. p0 }, $PLAY_MODE_CLASS->setQueueManager(Ljava/lang/Object;)V",
    )
    state.queueManagerCaptured = true
}

/** Hooks MediaService.o(MediaMetadataCompat) once to supply real track titles & artists to Lyrics and Listening Stats. */
internal fun ensureMediaMetadataHooked() {
    val state = currentState()
    if (state.mediaMetadataHooked) return
    val method = exactMethodOrNull(
        "${SC_ROOT}playback/players/MediaService;",
        name = "o",
        returnType = "V",
        parameters = listOf("Landroid/support/v4/media/MediaMetadataCompat;"),
    ) ?: throw PatchException("SoundCloud MediaService.o(MediaMetadataCompat) not found")
    method.addInstruction(
        0,
        "invoke-static/range { p1 .. p1 }, $LYRICS_CLASS->onMediaMetadata(Ljava/lang/Object;)V",
    )
    state.mediaMetadataHooked = true
}

/** Filters PromotedTrack / BannerAdPlaceholder / UpsellPlaceholder sections in SectionsViewStateKt.e(...) once. */
internal fun ensureSectionsFilterHooked() {
    val state = currentState()
    if (state.sectionsFilterHooked) return
    val method = exactMethodOrNull(
        "${SC_ROOT}sections/ui/models/SectionsViewStateKt;",
        name = "e",
        returnType = "Ljava/util/ArrayList;",
        parameters = listOf(
            "Ljava/util/List;",
            "${SC_ROOT}sections/ui/models/SearchQueryViewState;",
            "${SC_ROOT}sections/domain/TrackingLevel;",
        ),
    ) ?: return
    method.addInstructions(
        0,
        """
            invoke-static/range { p0 .. p0 }, $DUPLICATE_FILTER_CLASS->filterSections(Ljava/util/List;)Ljava/util/List;
            move-result-object p0
        """.trimIndent(),
    )
    state.sectionsFilterHooked = true
}

/**
 * Injects the Sleep Timer TrackMenuItem right above AddToPlaylist in TrackBottomSheetDataMapper$from$1$3
 * and wires click dispatch in TrackBottomSheetFragment's Compose lambda (4-bit register liveness verified).
 */
internal fun ensureSleepTimerTrackMenuHooked() {
    val state = currentState()
    if (state.sleepMenuHooked) return

    val menuItemType = "${SC_ROOT}features/bottomsheet/track/TrackMenuItem;"
    val anchorItemType = "${SC_ROOT}features/bottomsheet/track/TrackMenuItem\$AddToPlaylist;"

    val mapper = exactMethod(
        "${SC_ROOT}features/bottomsheet/track/TrackBottomSheetDataMapper\$from\$1\$3;",
        name = "a",
        returnType = OBJECT,
        parameters = listOf(OBJECT, OBJECT, OBJECT, OBJECT, OBJECT),
    )
    val list = mapper.instructions.toList()
    val anchorIndex = list.withIndex().filter { (_, insn) ->
        insn.opcode == Opcode.NEW_INSTANCE && insn.typeRefOrNull()?.type == anchorItemType
    }.map { it.index }.singleOrNull()
        ?: throw PatchException("SoundCloud track menu anchor item creation changed")

    val freeReg = (list[anchorIndex] as OneRegisterInstruction).registerA
    var addCallIndex = -1
    for (i in anchorIndex + 1..minOf(anchorIndex + 12, list.lastIndex)) {
        val cand = list[i]
        val ref = cand.methodRefOrNull() ?: continue
        if (cand.opcode == Opcode.INVOKE_STATIC &&
            ref.definingClass == KOTLIN_COLLECTIONS &&
            ref.parameterTypes.map(CharSequence::toString) == listOf(OBJECT, COLLECTION) &&
            cand is FiveRegisterInstruction &&
            cand.registerC == freeReg
        ) {
            addCallIndex = i
            break
        }
    }
    if (addCallIndex < 0) throw PatchException("SoundCloud track menu anchor 'add item' call not found")
    val addCall = list[addCallIndex] as FiveRegisterInstruction
    val addRef = addCall.methodRefOrNull()!!
    val listReg = addCall.registerD
    val moveResult = list.getOrNull(addCallIndex + 1)
    if (moveResult == null || moveResult.opcode != Opcode.MOVE_RESULT_OBJECT ||
        (moveResult as OneRegisterInstruction).registerA != listReg
    ) {
        throw PatchException("SoundCloud track menu list register changed")
    }
    if (listReg > 15 || freeReg > 15) {
        throw PatchException("SoundCloud track menu registers exceed 4-bit range")
    }

    val addSmali = "${addRef.definingClass}->${addRef.name}(${addRef.parameterTypes.joinToString("")})${addRef.returnType}"
    mapper.addInstructionsWithLabels(
        anchorIndex,
        """
            invoke-static {}, $RUNTIME_CLASS->shouldShowSleepTimerItem()Z
            move-result v$freeReg
            if-eqz v$freeReg, :zaxor_skip_sleep_item
            new-instance v$freeReg, $SLEEP_MENU_ITEM_CLASS
            invoke-direct {v$freeReg}, $SLEEP_MENU_ITEM_CLASS-><init>()V
            invoke-static {v$freeReg, v$listReg}, $addSmali
            move-result-object v$listReg
        """.trimIndent(),
        ExternalLabel("zaxor_skip_sleep_item", mapper.getInstruction(anchorIndex)),
    )

    // Wire click handler in TrackBottomSheetFragment menu lambda
    val hapticType = "Landroidx/compose/ui/hapticfeedback/HapticFeedback;"
    val fragmentType = "${SC_ROOT}features/bottomsheet/track/TrackBottomSheetFragment;"

    fun castType(insn: Instruction): String? =
        if (insn.opcode == Opcode.CHECK_CAST) insn.typeRefOrNull()?.type else null

    val matches = mutableListOf<Pair<String, Int>>()
    classDefForEach { classDef ->
        for (method in classDef.methods) {
            if (method.name != "invoke" || method.parameterTypes.isNotEmpty() || method.returnType != OBJECT) continue
            val insns = method.implementation?.instructions?.toList() ?: continue
            for (i in 0 until insns.size - 4) {
                if (castType(insns[i]) == menuItemType &&
                    insns[i + 1].opcode == Opcode.IGET_OBJECT &&
                    castType(insns[i + 2]) == hapticType &&
                    insns[i + 3].opcode == Opcode.IGET_OBJECT &&
                    castType(insns[i + 4]) == fragmentType
                ) {
                    matches.add(classDef.type to i)
                }
            }
        }
    }

    val (clickClassType, menuCastIndex) = matches.singleOrNull()
        ?: throw PatchException("SoundCloud track menu click handler not found or ambiguous (${matches.size})")

    val handler = mutableClassDefBy(clickClassType).methods.single {
        it.name == "invoke" && it.parameterTypes.isEmpty() && it.returnType == OBJECT
    }
    val insns = handler.instructions.toList()
    val fragmentCastIndex = menuCastIndex + 4
    val itemReg = (insns[menuCastIndex] as OneRegisterInstruction).registerA
    val hapticReg = (insns[menuCastIndex + 2] as OneRegisterInstruction).registerA
    val fragmentReg = (insns[fragmentCastIndex] as OneRegisterInstruction).registerA
    if (itemReg > 15 || fragmentReg > 15) {
        throw PatchException("SoundCloud menu handler registers exceed 4-bit range")
    }
    val impl = handler.implementation ?: throw PatchException("Missing implementation in $clickClassType->invoke()")
    val scratchReg = findScratchRegister4Bit(
        instructions = insns,
        registerCount = impl.registerCount,
        accessFlags = handler.accessFlags,
        tryBlocks = impl.tryBlocks,
        startIndex = fragmentCastIndex + 1,
        excluded = setOf(itemReg, hapticReg, fragmentReg),
    ) ?: throw PatchException("No free 4-bit scratch register found in $clickClassType->invoke()")

    val unitField = insns.firstNotNullOfOrNull { insn ->
        if (insn.opcode == Opcode.SGET_OBJECT) {
            val ref = insn.fieldRefOrNull()
            if (ref?.definingClass == "Lkotlin/Unit;" && ref.type == "Lkotlin/Unit;") {
                "${ref.definingClass}->${ref.name}:${ref.type}"
            } else null
        } else null
    } ?: "Lkotlin/Unit;->a:Lkotlin/Unit;"

    handler.addInstructionsWithLabels(
        fragmentCastIndex + 1,
        """
            instance-of v$scratchReg, v$itemReg, $SLEEP_MENU_ITEM_CLASS
            if-eqz v$scratchReg, :zaxor_not_sleep_timer
            invoke-static {}, $RUNTIME_CLASS->openSleepTimer()V
            invoke-virtual {v$fragmentReg}, Lcom/google/android/material/bottomsheet/BottomSheetDialogFragment;->dismissAllowingStateLoss()V
            sget-object v$scratchReg, $unitField
            return-object v$scratchReg
        """.trimIndent(),
        ExternalLabel("zaxor_not_sleep_timer", handler.getInstruction(fragmentCastIndex + 1)),
    )
    state.sleepMenuHooked = true
}

internal fun findScratchRegister4Bit(
    instructions: List<Instruction>,
    registerCount: Int,
    accessFlags: Int,
    tryBlocks: List<TryBlock<*>>,
    startIndex: Int,
    excluded: Set<Int>,
): Int? {
    val paramRegs = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val maxCandidate = minOf(16, registerCount - paramRegs)
    if (maxCandidate <= 0) return null

    val indexByAddress = HashMap<Int, Int>(instructions.size)
    val addressByIndex = IntArray(instructions.size)
    var addr = 0
    for (i in instructions.indices) {
        addressByIndex[i] = addr
        indexByAddress[addr] = i
        addr += instructions[i].codeUnits
    }

    val nonFallthrough = setOf(
        Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT,
        Opcode.THROW, Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32,
    )
    val oneRegWrite = setOf(
        Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16,
        Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE, Opcode.CONST_WIDE_HIGH16,
        Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO, Opcode.CONST_CLASS, Opcode.NEW_INSTANCE,
        Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_EXCEPTION,
        Opcode.SGET, Opcode.SGET_WIDE, Opcode.SGET_OBJECT, Opcode.SGET_BOOLEAN, Opcode.SGET_BYTE,
        Opcode.SGET_CHAR, Opcode.SGET_SHORT,
    )
    val twoRegWrite = setOf(
        Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
        Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16,
        Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
        Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN, Opcode.IGET_BYTE,
        Opcode.IGET_CHAR, Opcode.IGET_SHORT, Opcode.INSTANCE_OF, Opcode.ARRAY_LENGTH, Opcode.NEW_ARRAY,
    )

    fun isWide(op: Opcode) =
        op.name.contains("_WIDE") || op == Opcode.CMP_LONG || op == Opcode.CMPG_DOUBLE || op == Opcode.CMPL_DOUBLE

    fun addReg(set: MutableSet<Int>, r: Int, wide: Boolean) {
        set.add(r)
        if (wide) set.add(r + 1)
    }

    fun reads(insn: Instruction, target: Int): Boolean {
        val read = HashSet<Int>()
        val wide = isWide(insn.opcode)
        when (insn) {
            is FiveRegisterInstruction -> {
                if (insn.registerCount >= 1) read.add(insn.registerC)
                if (insn.registerCount >= 2) read.add(insn.registerD)
                if (insn.registerCount >= 3) read.add(insn.registerE)
                if (insn.registerCount >= 4) read.add(insn.registerF)
                if (insn.registerCount >= 5) read.add(insn.registerG)
            }
            is RegisterRangeInstruction -> {
                for (r in insn.startRegister until insn.startRegister + insn.registerCount) read.add(r)
            }
            is ThreeRegisterInstruction -> {
                if (insn.opcode.name.startsWith("APUT")) addReg(read, insn.registerA, wide)
                addReg(read, insn.registerB, wide)
                addReg(read, insn.registerC, wide)
            }
            is TwoRegisterInstruction -> {
                if (insn.opcode !in twoRegWrite) addReg(read, insn.registerA, wide)
                addReg(read, insn.registerB, wide)
            }
            is OneRegisterInstruction -> {
                if (insn.opcode !in oneRegWrite) addReg(read, insn.registerA, wide)
            }
        }
        return target in read
    }

    fun writes(insn: Instruction, target: Int): Boolean {
        val wide = isWide(insn.opcode)
        val written = when {
            insn is OneRegisterInstruction && insn.opcode in oneRegWrite -> insn.registerA
            insn is TwoRegisterInstruction && insn.opcode in twoRegWrite -> insn.registerA
            else -> return false
        }
        return target == written || (wide && target == written + 1)
    }

    fun successors(idx: Int): List<Int> {
        val insn = instructions[idx]
        val out = ArrayList<Int>(4)
        if (insn.opcode !in nonFallthrough && idx + 1 < instructions.size) out.add(idx + 1)
        val curAddr = addressByIndex[idx]
        if (insn is OffsetInstruction) {
            val tIdx = indexByAddress[curAddr + insn.codeOffset]
            if (tIdx != null) {
                if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) {
                    (instructions[tIdx] as? SwitchPayload)?.switchElements?.forEach { elem ->
                        indexByAddress[curAddr + elem.offset]?.let(out::add)
                    }
                } else {
                    out.add(tIdx)
                }
            }
        }
        for (tb in tryBlocks) {
            if (curAddr >= tb.startCodeAddress && curAddr < tb.startCodeAddress + tb.codeUnitCount) {
                for (eh in tb.exceptionHandlers) indexByAddress[eh.handlerCodeAddress]?.let(out::add)
            }
        }
        return out
    }

    for (candidate in (maxCandidate - 1) downTo 0) {
        if (candidate in excluded) continue
        val visited = BooleanArray(instructions.size)
        val stack = ArrayDeque<Int>()
        stack.addLast(startIndex)
        var safe = true
        while (stack.isNotEmpty()) {
            val idx = stack.removeLast()
            if (visited[idx]) continue
            visited[idx] = true
            val insn = instructions[idx]
            if (reads(insn, candidate)) {
                safe = false
                break
            }
            if (writes(insn, candidate)) continue
            for (next in successors(idx)) {
                if (!visited[next]) stack.addLast(next)
            }
        }
        if (safe) return candidate
    }
    return null
}

internal fun isInterfaceType(descriptor: String): Boolean =
    classDefByOrNull(descriptor)?.let { AccessFlags.INTERFACE.isSet(it.accessFlags) } == true

/**
 * Idempotently freezes Discover's idle pulsing speaker fill & hidden loading spinners.
 * Shared by both PerformanceSmoothUiPatch and StopIdleDiscoverAnimationsPatch to prevent double-mutation.
 */
internal fun ensureIdleDiscoverAnimationsStopped() {
    val state = currentState()
    if (state.idleDiscoverStopped) return

    val radialSpinner = "${SC_ROOT}ui/components/compose/progress/RadialSpinner;"
    val feedState = "${SC_ROOT}features/feed/ui/models/FeedContentState;"
    val spacerKt = "Landroidx/compose/foundation/layout/SpacerKt;"
    exactMethodOrNull(
        "${SC_ROOT}features/feed/ui/components/FeedDiscoverKt\$FeedDiscover\$lambda\$2\$\$inlined\$ConstraintLayout\$5;",
        name = "invoke",
    )?.let { method ->
        runCatching {
            val insns = method.implementation?.instructions?.toList() ?: emptyList()
            val spinner = insns.indexOfFirst {
                val mr = it.methodRefOrNull()
                mr?.definingClass == radialSpinner && mr.name == "b"
            }
            if (spinner >= 2 && spinner + 1 < insns.size) {
                val stateInit = (spinner - 1 downTo 0).firstOrNull { idx ->
                    val mr = insns[idx].methodRefOrNull()
                    mr?.name == "<init>" && mr.parameterTypes.map { it.toString() } == listOf(feedState)
                }
                if (stateInit != null) {
                    val stateReg = (insns[stateInit] as? FiveRegisterInstruction)?.registerD
                    val freeReg = (insns[spinner - 2] as? OneRegisterInstruction)?.registerA
                    val spinCall = insns[spinner] as? FiveRegisterInstruction
                    if (stateReg != null && freeReg != null && spinCall != null &&
                        stateReg <= 15 && freeReg <= 15 && spinCall.registerD <= 15 && spinCall.registerF <= 15
                    ) {
                        val modifierReg = spinCall.registerD
                        val composerReg = spinCall.registerF
                        val doneInsn = method.getInstruction(spinner + 1)
                        method.addInstructionsWithLabels(
                            spinner + 1,
                            """
                                goto :zaxor_spin_done
                                :zaxor_spin_hidden
                                const/4 v$freeReg, 0x0
                                invoke-static { v$modifierReg, v$composerReg, v$freeReg }, $spacerKt->Spacer(Landroidx/compose/ui/Modifier;Landroidx/compose/runtime/Composer;I)V
                            """.trimIndent(),
                            ExternalLabel("zaxor_spin_done", doneInsn),
                        )
                        method.addInstructionsWithLabels(
                            spinner - 2,
                            """
                                invoke-virtual { v$stateReg }, $feedState->d()Z
                                move-result v$freeReg
                                if-eqz v$freeReg, :zaxor_spin_hidden
                            """.trimIndent(),
                            ExternalLabel("zaxor_spin_hidden", method.getInstruction(spinner + 2)),
                        )
                    }
                }
            }
        }
    }

    val transVal = "Landroidx/compose/animation/core/InfiniteTransition\$TransitionAnimationState;"
    val infTrans = "Landroidx/compose/animation/core/InfiniteTransitionKt;"
    exactMethodOrNull("${SC_ROOT}features/feed/ui/components/FeedOverlayKt;", "a", "V")?.let { method ->
        runCatching {
            val insns = method.implementation?.instructions?.toList() ?: emptyList()
            val valueRead = insns.indexOfFirst {
                val mr = it.methodRefOrNull()
                mr?.definingClass == transVal && mr.name == "getValue"
            }
            val floatCall = if (valueRead >= 0) {
                (valueRead until insns.size).firstOrNull { insns[it].methodRefOrNull()?.name == "floatValue" }
            } else null
            val transition = insns.indexOfFirst {
                val mr = it.methodRefOrNull()
                mr?.definingClass == infTrans && mr.name == "c"
            }
            val animCall = if (transition > 0) {
                (transition until insns.size).firstOrNull {
                    val mr = insns[it].methodRefOrNull()
                    mr?.definingClass == infTrans && mr.name == "a"
                }
            } else null

            if (valueRead >= 0 && floatCall != null && floatCall + 1 < insns.size &&
                transition > 0 && animCall != null && animCall + 1 < insns.size &&
                animCall + 1 < valueRead
            ) {
                val fillReg = (insns[floatCall + 1] as? OneRegisterInstruction)?.registerA
                val animReg = (insns[animCall + 1] as? OneRegisterInstruction)?.registerA
                if (fillReg != null && animReg != null && animReg <= 15) {
                    val fillRead = floatCall + 1
                    method.removeInstructions(valueRead, fillRead - valueRead)
                    method.replaceInstruction(valueRead, "const v$fillReg, 0x3f2147ae")

                    val labelIdx = transition - 1
                    val animSet = animCall + 1
                    method.removeInstructions(labelIdx, animSet - labelIdx)
                    method.replaceInstruction(labelIdx, "const/4 v$animReg, 0x0")
                }
            }
        }
    }

    state.idleDiscoverStopped = true
}

/**
 * Idempotently hooks MediaService.p(PlaybackStateCompat) once so PlayModeNotificationPatch and
 * AndroidAutoHomeQueuePatch never conflict regardless of execution order.
 */
internal fun ensureMediaSessionPlaybackStateHooked() {
    val state = currentState()
    if (state.mediaPlaybackStateHooked) return

    val playbackStateType = "Landroid/support/v4/media/session/PlaybackStateCompat;"
    val compatType = "Landroid/support/v4/media/session/MediaSessionCompat;"
    val service = mutableClassDefByOrNull("${SC_ROOT}playback/players/MediaService;") ?: return
    val method = service.methods.firstOrNull {
        it.implementation != null && it.returnType == "V" &&
            it.parameterTypes.map(CharSequence::toString) == listOf(playbackStateType)
    } ?: return

    val insns = method.implementation?.instructions?.toList() ?: emptyList()
    val setIdx = insns.indexOfFirst { ins ->
        (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
            ins.methodRefOrNull()?.let { mr ->
                mr.definingClass == compatType && mr.returnType == "V" &&
                    mr.parameterTypes.map(CharSequence::toString) == listOf(playbackStateType)
            } == true
    }
    if (setIdx >= 0) {
        val raw = method.getInstruction(setIdx)
        val (sessionReg, stateReg) = when (raw) {
            is FiveRegisterInstruction -> raw.registerC to raw.registerD
            is RegisterRangeInstruction -> raw.startRegister to (raw.startRegister + 1)
            else -> -1 to -1
        }
        if (sessionReg >= 0 && stateReg >= 0) {
            if (raw is RegisterRangeInstruction) {
                method.replaceInstruction(
                    setIdx,
                    "invoke-static/range { v$sessionReg .. v$stateReg }, $PLAY_MODE_CLASS->setPlaybackState(Ljava/lang/Object;Ljava/lang/Object;)V",
                )
            } else if (sessionReg <= 15 && stateReg <= 15) {
                method.replaceInstruction(
                    setIdx,
                    "invoke-static { v$sessionReg, v$stateReg }, $PLAY_MODE_CLASS->setPlaybackState(Ljava/lang/Object;Ljava/lang/Object;)V",
                )
            } else {
                throw PatchException("Cannot replace setPlaybackState with non-contiguous high registers v$sessionReg, v$stateReg")
            }
            method.addInstruction(
                setIdx + 1,
                "invoke-static/range { v$sessionReg .. v$sessionReg }, $QUEUE_EXPORT_CLASS->stateChanged($OBJECT)V",
            )
        }
    }
    method.addInstruction(
        0,
        "invoke-static/range { p0 .. p1 }, $PLAY_MODE_CLASS->rememberMediaService(Ljava/lang/Object;Ljava/lang/Object;)V",
    )
    state.mediaPlaybackStateHooked = true
}

/**
 * Idempotently hooks TrackPagePresenter.i(View, PlayerItem) once for Synced Lyrics button,
 * In-Player Quick Dock pill, and Artwork Double-Tap Seek gestures.
 */
internal fun ensurePlayerPageBindHooked() {
    val state = currentState()
    if (state.playerPageBindHooked) return
    exactMethodOrNull(
        "${SC_ROOT}playback/ui/TrackPagePresenter;",
        name = "i",
        returnType = "V",
        parameters = listOf("Landroid/view/View;", "${SC_ROOT}playback/ui/PlayerItem;"),
    )?.addInstruction(
        0,
        "invoke-static/range { p1 .. p2 }, $PLAYER_EXTRAS_CLASS->onBindPlayerPage(Ljava/lang/Object;Ljava/lang/Object;)V",
    )
    state.playerPageBindHooked = true
}

/**
 * Idempotently hooks SoundCloud MainActivity's hierarchy for Double-Back Exit (`onBackPressed()V`)
 * and foreground Volume-Key Track Skip (`dispatchKeyEvent(KeyEvent)Z`).
 * Walks superclasses first so we never synthesize an illegal override of a final ancestor method.
 */
internal fun ensureMainActivityInputHooked() {
    val state = currentState()
    if (state.mainActivityInputHooked) return
    ensureSoundCloudLifecycleHooked()

    val mainActivityDesc = "${SC_ROOT}ui/main/MainActivity;"
    fun findInHierarchy(name: String, params: List<String>, ret: String): Pair<String, MutableMethod>? {
        var cur: String? = mainActivityDesc
        var hops = 0
        while (cur != null && hops++ < 12 && cur != "Landroid/app/Activity;" && cur != "Ljava/lang/Object;") {
            val def = classDefByOrNull(cur) ?: break
            val hit = def.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == name && it.parameterTypes.map(CharSequence::toString) == params &&
                    it.returnType == ret && it.implementation != null
            }
            if (hit != null) {
                val mut = mutableClassDefBy(def.type).methods.single {
                    !AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.name == name && it.parameterTypes.map(CharSequence::toString) == params && it.returnType == ret
                }
                return def.type to mut
            }
            cur = def.superclass
        }
        return null
    }

    val mainAct = mutableClassDefByOrNull(mainActivityDesc)
        ?: throw PatchException("SoundCloud: MainActivity not found ($mainActivityDesc)")

    // 1. onBackPressed()V — prefer direct MainActivity override unless already declared on MainActivity or final in an ancestor
    val backHit = findInHierarchy("onBackPressed", emptyList(), "V")
    val mustHookBackExisting = backHit != null &&
        (backHit.first == mainAct.type || AccessFlags.FINAL.isSet(backHit.second.accessFlags))
    if (mustHookBackExisting) {
        val (ownerType, backMethod) = backHit!!
        if (backMethod.localRegisterCount() >= 1) {
            val first = backMethod.getInstruction(0)
            backMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->shouldBlockFirstBackPress(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :zaxor_allow_back
                    return-void
                """.trimIndent(),
                ExternalLabel("zaxor_allow_back", first),
            )
        } else {
            throw PatchException("SoundCloud: final/MainActivity onBackPressed()V in $ownerType lacks a local register")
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
                if-eqz v0, :zaxor_allow_back
                return-void
                :zaxor_allow_back
                invoke-super { p0 }, $superCls->onBackPressed()V
                return-void
            """.trimIndent(),
        )
        mainAct.methods.add(synth)
    }

    // 2. dispatchKeyEvent(Landroid/view/KeyEvent;)Z — prefer direct MainActivity override unless already on MainActivity or final
    val keyEvent = "Landroid/view/KeyEvent;"
    val keyHit = findInHierarchy("dispatchKeyEvent", listOf(keyEvent), "Z")
    val mustHookKeyExisting = keyHit != null &&
        (keyHit.first == mainAct.type || AccessFlags.FINAL.isSet(keyHit.second.accessFlags))
    if (mustHookKeyExisting) {
        val (ownerType, keyMethod) = keyHit!!
        if (keyMethod.localRegisterCount() < 1) {
            throw PatchException("SoundCloud: final/MainActivity dispatchKeyEvent(KeyEvent)Z in $ownerType lacks local register")
        }
        val first = keyMethod.getInstruction(0)
        keyMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onDispatchKeyEvent(Landroid/app/Activity;$keyEvent)Z
                move-result v0
                if-eqz v0, :zaxor_pass_key
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_pass_key", first),
        )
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
                if-eqz v0, :zaxor_pass_key
                const/4 v0, 0x1
                return v0
                :zaxor_pass_key
                invoke-super { p0, p1 }, $superCls->dispatchKeyEvent($keyEvent)Z
                move-result v0
                return v0
            """.trimIndent(),
        )
        mainAct.methods.add(synth)
    }

    state.mainActivityInputHooked = true
}
