// patches/src/main/kotlin/app/zaxor/patches/spotify/system/AndroidAutoSupportPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Native Android Auto Car App Library host support
// Adapted from johninnld/nl-morphe-patches AndroidAutoSupportPatch (GPL-3.0). Does NOT alter Free/Premium restrictions.

package app.zaxor.patches.spotify.system

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SYSTEM
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.RUNTIME_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import app.zaxor.patches.spotify.shared.methodRefOrNull
import app.zaxor.patches.spotify.shared.spEl
import app.zaxor.patches.spotify.shared.stringRefOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.w3c.dom.Element
import java.util.logging.Logger

private const val CAR_APP_BINDER = "Landroidx/car/app/CarAppBinder;"
private const val HOST_VALIDATOR_FACTORY = "getHostValidator"
private val CAR_HOST_VALIDATOR_PARAMS = listOf(
    "Landroid/content/pm/PackageManager;",
    "Ljava/util/HashMap;",
    "Z",
)
private val GOOGLE_CAR_HOSTS = setOf(
    "com.google.android.projection.gearhead",
    "com.spotify.auto.mediatest",
)

private object SpMediaBrowserAdmissionFp : Fingerprint(
    returnType = "Z",
    parameters = listOf("I", "Ljava/lang/String;"),
    strings = listOf("android.media.session.MediaController"),
)

private object SpMediaBrowserRootsFp : Fingerprint(
    returnType = "Z",
    parameters = listOf("L"),
    strings = listOf(
        "com.spotify.browse",
        "com.spotify.recently-played",
        "com.spotify.your-library",
        "com.google.android.projection.gearhead",
    ),
)

private object SpAndroidAutoRootProviderFp : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("spotify_media_browser_root_android_auto"),
)

private fun constOneSmali(reg: Int): String =
    if (reg <= 15) "const/4 v$reg, 0x1" else "const/16 v$reg, 0x1"

@Suppress("unused")
val androidAutoSupportPatch = patch(
    name = "Android Auto support (All car hosts)",
    description = "Opt-in: allows third-party Android Auto hosts and DHU head units to connect to Spotify's native Car App Library & MediaBrowser (relaxes caller host allow-list; does not alter account entitlements).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_SYSTEM)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.ANDROID_AUTO_SUPPORT)
        val log = Logger.getLogger("SpotifyAndroidAuto")
        var hookedSteps = 0

        // 0. Manifest targeted <queries> intent visibility for Android 11+ (no broad QUERY_ALL_PACKAGES)
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val queriesEl = (root.getElementsByTagName("queries").item(0) as? Element)
                ?: manifest.createElement("queries").also { root.appendChild(it) }
            val existingActions = mutableSetOf<String>()
            val actionNodes = queriesEl.getElementsByTagName("action")
            for (i in 0 until actionNodes.length) {
                existingActions += (actionNodes.item(i) as? Element)?.getAttribute("android:name").orEmpty()
            }
            for (action in listOf("androidx.car.app.CarAppService", "android.media.browse.MediaBrowserService")) {
                if (action !in existingActions) {
                    queriesEl.appendChild(
                        manifest.spEl(
                            "intent",
                            children = listOf(manifest.spEl("action", "android:name" to action)),
                        ),
                    )
                }
            }
        }

        // 1. Car App Library host validator: gate allowAll live via SpotifyRuntime.isAndroidAutoSupportActive()
        mutableClassDefByOrNull(CAR_APP_BINDER)?.let { binder ->
            val factory = binder.methods.singleOrNull { it.name == HOST_VALIDATOR_FACTORY && it.implementation != null }
            if (factory != null) {
                val constructors = factory.implementation!!.instructions.withIndex().filter { (_, insn) ->
                    if (insn.opcode != Opcode.INVOKE_DIRECT && insn.opcode != Opcode.INVOKE_DIRECT_RANGE) return@filter false
                    val ref = insn.methodRefOrNull() ?: return@filter false
                    ref.name == "<init>" && ref.parameterTypes.map(CharSequence::toString) == CAR_HOST_VALIDATOR_PARAMS
                }.toList()
                if (constructors.size == 1) {
                    val (idx, ctorInsn) = constructors.single()
                    val allowAllReg = when (ctorInsn) {
                        is FiveRegisterInstruction -> ctorInsn.registerF
                        is RegisterRangeInstruction -> ctorInsn.startRegister + 3
                        else -> null
                    }
                    if (allowAllReg != null && allowAllReg <= 255) {
                        factory.addInstructions(
                            idx,
                            """
                                invoke-static {}, $RUNTIME_CLASS->isAndroidAutoSupportActive()Z
                                move-result v$allowAllReg
                            """.trimIndent(),
                        )
                        hookedSteps++
                        log.info("AndroidAuto: hooked CarAppBinder.getHostValidator")
                    }
                }
            }
        }

        // 2. Media-browser admission check (scoped to curated car/DHU hosts via isAllowedCarCaller)
        SpMediaBrowserAdmissionFp.matchOrNull()?.method?.let { admission ->
            val impl = admission.implementation
            if (impl != null && impl.instructions.isNotEmpty()) {
                val isStatic = AccessFlags.STATIC.isSet(admission.accessFlags)
                val pkgReg = if (isStatic) "p1" else "p2"
                val paramSlots = (if (isStatic) 0 else 1) + admission.parameterTypes.size
                if (impl.registerCount - paramSlots >= 1) {
                    admission.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range { $pkgReg .. $pkgReg }, $RUNTIME_CLASS->isAllowedCarCaller(Ljava/lang/String;)Z
                            move-result v0
                            if-eqz v0, :stock_admission
                            return v0
                        """.trimIndent(),
                        ExternalLabel("stock_admission", impl.instructions.first()),
                    )
                    hookedSteps++
                    log.info("AndroidAuto: hooked media-browser admission check (allowlisted)")
                }
            }
        }

        // 3. Media-browser roots filter (Browse, Recently played, Your Library)
        SpMediaBrowserRootsFp.matchOrNull()?.method?.let { rootFilter ->
            val insns = rootFilter.implementation!!.instructions.toList()
            val carHostRegs = insns.filter { it.opcode == Opcode.CONST_STRING && it.stringRefOrNull() in GOOGLE_CAR_HOSTS }
                .map { (it as OneRegisterInstruction).registerA }
                .toSet()
            if (carHostRegs.isNotEmpty()) {
                val verdicts = insns.indices.filter { i ->
                    val insn = insns[i]
                    if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) return@filter false
                    val ref = insn.methodRefOrNull() ?: return@filter false
                    val secondArg = when (insn) {
                        is FiveRegisterInstruction -> insn.registerD
                        is RegisterRangeInstruction -> insn.startRegister + 1
                        else -> return@filter false
                    }
                    ref.parameterTypes.size == 2 && secondArg in carHostRegs &&
                        insns.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT
                }
                if (verdicts.isNotEmpty()) {
                    for (i in verdicts.asReversed()) {
                        val reg = (insns[i + 1] as OneRegisterInstruction).registerA
                        rootFilter.addInstructions(
                            i + 2,
                            """
                                invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->filterCarMediaBrowserRootAllowed(Z)Z
                                move-result v$reg
                            """.trimIndent(),
                        )
                    }
                    hookedSteps++
                    log.info("AndroidAuto: hooked ${verdicts.size} live-gated media-browser root checks")
                }
            }
        }

        // 4. Android Auto root provider caller allow-list (scoped via isAllowedCarCaller)
        SpAndroidAutoRootProviderFp.matchOrNull()?.method?.definingClass?.let { providerCls ->
            val acceptsCaller = mutableClassDefBy(providerCls).methods.singleOrNull { m ->
                m.implementation != null && m.returnType == "Z" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                    GOOGLE_CAR_HOSTS.all { host ->
                        m.implementation!!.instructions.any { it.opcode == Opcode.CONST_STRING && it.stringRefOrNull() == host }
                    }
            }
            if (acceptsCaller != null) {
                val impl = acceptsCaller.implementation
                if (impl != null && impl.instructions.isNotEmpty()) {
                    val isStatic = AccessFlags.STATIC.isSet(acceptsCaller.accessFlags)
                    val pkgReg = if (isStatic) "p0" else "p1"
                    val paramSlots = (if (isStatic) 0 else 1) + acceptsCaller.parameterTypes.size
                    if (impl.registerCount - paramSlots >= 1) {
                        acceptsCaller.addInstructionsWithLabels(
                            0,
                            """
                                invoke-static/range { $pkgReg .. $pkgReg }, $RUNTIME_CLASS->isAllowedCarCaller(Ljava/lang/String;)Z
                                move-result v0
                                if-eqz v0, :stock_caller
                                return v0
                            """.trimIndent(),
                            ExternalLabel("stock_caller", impl.instructions.first()),
                        )
                        hookedSteps++
                        log.info("AndroidAuto: hooked root-provider caller allow-list (allowlisted)")
                    }
                }
            }
        }

        if (hookedSteps == 0) {
            throw PatchException("Spotify: Android Auto CarApp / MediaBrowser anchors were not found on this APK.")
        }
    }
}
