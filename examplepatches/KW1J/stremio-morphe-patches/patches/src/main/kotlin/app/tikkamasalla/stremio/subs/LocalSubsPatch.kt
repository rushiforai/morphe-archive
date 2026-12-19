package app.tikkamasalla.stremio.subs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.tikkamasalla.stremio.audio.ExoEngineCtorFingerprint
import app.tikkamasalla.stremio.introskip.Constants
import app.tikkamasalla.stremio.introskip.resolvePlayerInterface
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXT = "Lapp/tikkamasalla/stremio/subs/LocalSubs;"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val PICKER_ACTIVITY = "app.tikkamasalla.stremio.subs.LocalSubPickerActivity"
private const val LIST = "Ljava/util/List;"

/** Language display name helper (hm3.d on 2.7.1): "und" -> "Original", else Locale display name. */
object LanguageDisplayNameFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("und", "Original"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

object LocalSubsConfigStubFingerprint : Fingerprint(
    definingClass = EXT,
    name = "config",
    parameters = listOf(),
)

private fun Method.calls(predicate: (MethodReference) -> Boolean): Boolean =
    implementation?.instructions?.any { ins ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && predicate(ref)
    } == true

private fun Method.params(): List<String> = parameterTypes.map { it.toString() }

val localSubsManifestPatch = resourcePatch(
    name = "Load subtitles from device manifest",
    description = "Declares the file-picker screen for Load subtitles from device. Runs with that patch.",
    default = true,
) {
    compatibleWith(Constants.STREMIO_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.documentElement.getElementsByTagName("application").item(0)
                ?: throw PatchException("no <application>")
            val activities = doc.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                if (activities.item(i).attributes?.getNamedItem("android:name")?.nodeValue == PICKER_ACTIVITY) return@execute
            }
            val a = doc.createElement("activity")
            a.setAttributeNS(ANDROID_NS, "android:name", PICKER_ACTIVITY)
            a.setAttributeNS(ANDROID_NS, "android:exported", "false")
            a.setAttributeNS(ANDROID_NS, "android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            a.setAttributeNS(ANDROID_NS, "android:screenOrientation", "behind")
            a.setAttributeNS(ANDROID_NS, "android:excludeFromRecents", "true")
            a.setAttributeNS(ANDROID_NS, "android:configChanges", "orientation|screenSize|screenLayout|keyboardHidden|smallestScreenSize")
            application.appendChild(a)
        }
    }
}

/**
 * Adds a "Load from device" group to the player's Subtitles panel (every engine). Tapping it opens the
 * system file picker; .srt / .smi / .ass / .ssa / .vtt files are converted to UTF-8 (SAMI to SRT, CP949 and
 * UTF-16 detected) and added to the current player like an addon subtitle, then selected.
 */
@Suppress("unused")
val localSubsPatch = bytecodePatch(
    name = "Load subtitles from device",
    description = "Adds \"Load from device\" to the player's Subtitles panel: pick an .srt, .smi, .ass, " +
        ".ssa or .vtt file from phone storage (any encoding) and it plays with the video. Use mpv for .ass/.ssa " +
        "files: ExoPlayer pre-renders them slowly and less reliably.",
    default = true,
) {
    compatibleWith(Constants.STREMIO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")
    dependsOn(localSubsManifestPatch)

    execute {
        val iface = resolvePlayerInterface() ?: throw PatchException("player interface not found")
        val model = resolveTrackModel(iface) ?: throw PatchException("track model not found")
        val track = model.type
        val ifaceDef = classDefBy(iface.type)
        val addName = ifaceDef.methods.singleOrNull { it.returnType == "V" && it.params() == listOf("Ljava/util/ArrayList;") }
            ?.name ?: throw PatchException("add-external-tracks method not found")

        // Player state holder (v55): getter ()iface, select-step i(Track) calling iface.setTrack, and the
        // panel select entry b(Track) calling i. Its listener (u55) holds it in its only field and receives
        // the engine's track reports in (List text, List audio)V.
        val all = mutableListOf<ClassDef>()
        classDefForEach { all += it }
        fun isState(def: ClassDef?): Boolean = def != null &&
            def.methods.any { it.params().isEmpty() && it.returnType == iface.type } &&
            def.methods.count { it.returnType == "V" && it.params() == listOf(track) } >= 2
        val listeners = all.filter { c ->
            val fields = c.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
            fields.size == 1 && c.methods.any { !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.params() == listOf(LIST, LIST) } &&
                isState(all.firstOrNull { it.type == fields[0].type })
        }
        val listener = listeners.singleOrNull() ?: throw PatchException("track listener: ${listeners.size} candidates")
        val stateType = listener.fields.first { !AccessFlags.STATIC.isSet(it.accessFlags) }.type
        val stateDef = all.first { it.type == stateType }
        val engineGetter = stateDef.methods.first { it.params().isEmpty() && it.returnType == iface.type }.name
        val selectStep = stateDef.methods.filter { m ->
            m.returnType == "V" && m.params() == listOf(track) &&
                m.calls { it.definingClass == iface.type && it.name == model.setTrack }
        }.singleOrNull() ?: throw PatchException("select step not found")
        val selectEntry = stateDef.methods.filter { m ->
            m.returnType == "V" && m.params() == listOf(track) && m.name != selectStep.name &&
                m.calls { it.definingClass == stateType && it.name == selectStep.name && it.parameterTypes.map { p -> p.toString() } == listOf(track) } &&
                m.calls { it.definingClass == stateType && it.parameterTypes.map { p -> p.toString() } == listOf("J") }
        }.singleOrNull() ?: throw PatchException("select entry not found")
        val exoType = ExoEngineCtorFingerprint.originalClassDefOrNull?.type ?: ""

        // Config for the extension.
        val idField = model.config.split(";").first { it.startsWith("id=") }.substringAfter("=")
        fun dotted(t: String) = t.removePrefix("L").removeSuffix(";").replace('/', '.')
        val config = "track=${dotted(track)};id=$idField;iface=${dotted(iface.type)};add=$addName;engine=$engineGetter;" +
            "select=${selectEntry.name};exo=${if (exoType.isEmpty()) "" else dotted(exoType)}"
        if (config.count { it == ';' } != 6) throw PatchException("config has stray separators: $config")
        LocalSubsConfigStubFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "$config"
                return-object v0
            """.trimIndent(),
        )

        // 1. Track reports: text list (p1) gets the picker row.
        val reportMethod = mutableClassDefBy(listener).methods.single {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.params() == listOf(LIST, LIST)
        }
        reportMethod.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, $EXT->withPicker(Ljava/util/List;)Ljava/util/List;
                move-result-object p1
            """.trimIndent(),
        )

        val mutableState = mutableClassDefBy(stateDef)
        fun MutableMethod.requireLocal() {
            val impl = implementation ?: throw PatchException("$name has no code")
            if (impl.registerCount - 2 < 1) throw PatchException("$name has no free local register")
        }
        // 2. Panel select entry: picker row opens the file picker instead.
        mutableState.methods.single { it.name == selectEntry.name && it.params() == listOf(track) }.apply {
            requireLocal()
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {p0, p1}, $EXT->onSelect(Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :morphe_go
                    return-void
                    :morphe_go
                    nop
                """.trimIndent(),
            )
        }
        // 3. Select step (also reached by auto-select): the picker row never reaches the engine.
        mutableState.methods.single { it.name == selectStep.name && it.params() == listOf(track) }.apply {
            requireLocal()
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {p1}, $EXT->isPseudo(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :morphe_go
                    return-void
                    :morphe_go
                    nop
                """.trimIndent(),
            )
        }
        // 4. Language name: the picker group reads "Load from device".
        LanguageDisplayNameFingerprint.method.apply {
            val impl = implementation!!
            if (impl.registerCount < 2) throw PatchException("language name helper has no free register")
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {p0}, $EXT->langName(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :morphe_go
                    return-object v0
                    :morphe_go
                    nop
                """.trimIndent(),
            )
        }
    }
}
