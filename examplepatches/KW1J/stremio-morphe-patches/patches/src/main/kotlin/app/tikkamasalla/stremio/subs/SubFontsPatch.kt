package app.tikkamasalla.stremio.subs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.tikkamasalla.stremio.PhoneMainActivityOnCreateFingerprint
import app.tikkamasalla.stremio.introskip.Constants
import app.tikkamasalla.stremio.introskip.hookReturnObject
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXT = "Lapp/tikkamasalla/stremio/subs/SubFonts;"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val FONT_ACTIVITY = "app.tikkamasalla.stremio.subs.SubFontActivity"
private const val STRING = "Ljava/lang/String;"
private const val INTEGER = "Ljava/lang/Integer;"

/** VLC engine's LibVLC argument list (ds7.c on 2.7.1). */
object VlcArgsFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf(),
    strings = listOf("--http-reconnect", "--freetype-shadow-distance=0"),
)

/** Content lambda of Stremio's Settings > Subtitles card (pb0.invoke on 2.7.1). */
object SubtitlesCardFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    strings = listOf("Automatic synchronization"),
)

object SubFontsConfigStubFingerprint : Fingerprint(
    definingClass = EXT,
    name = "config",
    parameters = listOf(),
)

val subFontsManifestPatch = resourcePatch(
    name = "Subtitle font folder manifest",
    description = "Declares the Subtitle font folder screen and the all-files access permission. Runs with that patch.",
    default = true,
) {
    compatibleWith(Constants.STREMIO_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val application = manifest.getElementsByTagName("application").item(0) as? org.w3c.dom.Element
                ?: throw PatchException("no <application>")
            fun hasPermission(name: String): Boolean {
                val perms = doc.getElementsByTagName("uses-permission")
                for (i in 0 until perms.length) {
                    if (perms.item(i).attributes?.getNamedItem("android:name")?.nodeValue == name) return true
                }
                return false
            }
            if (!hasPermission("android.permission.MANAGE_EXTERNAL_STORAGE")) {
                val p = doc.createElement("uses-permission")
                p.setAttributeNS(ANDROID_NS, "android:name", "android.permission.MANAGE_EXTERNAL_STORAGE")
                manifest.insertBefore(p, application)
            }
            // Android 7-10 have no all-files access: read access to shared storage instead.
            if (!hasPermission("android.permission.READ_EXTERNAL_STORAGE")) {
                val p = doc.createElement("uses-permission")
                p.setAttributeNS(ANDROID_NS, "android:name", "android.permission.READ_EXTERNAL_STORAGE")
                p.setAttributeNS(ANDROID_NS, "android:maxSdkVersion", "29")
                manifest.insertBefore(p, application)
            }
            // Android 10 only: file paths on shared storage (ignored from Android 11 on).
            if (!application.hasAttribute("android:requestLegacyExternalStorage")) {
                application.setAttributeNS(ANDROID_NS, "android:requestLegacyExternalStorage", "true")
            }
            val activities = doc.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                if (activities.item(i).attributes?.getNamedItem("android:name")?.nodeValue == FONT_ACTIVITY) return@execute
            }
            val a = doc.createElement("activity")
            a.setAttributeNS(ANDROID_NS, "android:name", FONT_ACTIVITY)
            a.setAttributeNS(ANDROID_NS, "android:exported", "false")
            a.setAttributeNS(ANDROID_NS, "android:label", "Subtitle font folder")
            a.setAttributeNS(ANDROID_NS, "android:theme", "@android:style/Theme.Material.NoActionBar")
            a.setAttributeNS(ANDROID_NS, "android:windowSoftInputMode", "adjustResize")
            a.setAttributeNS(
                ANDROID_NS, "android:configChanges",
                "orientation|screenSize|smallestScreenSize|screenLayout|keyboardHidden|keyboard|uiMode",
            )
            application.appendChild(a)
        }
    }
}

private fun Instruction.methodRef(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun MethodReference.params(): List<String> = parameterTypes.map { it.toString() }

/** Register holding argument [arg] of a static invoke (no wide arguments before it). */
private fun Instruction.argRegister(ref: MethodReference, arg: Int): Int? {
    if (ref.params().take(arg).any { it == "J" || it == "D" }) return null
    return when (this) {
        is RegisterRangeInstruction -> startRegister + arg
        is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount).getOrNull(arg)
        else -> null
    }
}

/**
 * Lets ASS/SSA subtitles use fonts from a folder the user picks (real path, all-files access).
 * Every libass stack of the app (mpv, ExoPlayer libass, VLC) uses fontconfig with no config file of its own,
 * so FONTCONFIG_FILE pointing at a fonts.conf with the system dirs + the folder is enough; VLC also gets
 * --ssa-fontsdir. Entries: the player's Subtitles panel ("Subtitle font folder" row, needs Load subtitles
 * from device), Stremio Settings > Subtitles card, and Mod settings.
 */
@Suppress("unused")
val subFontsPatch = bytecodePatch(
    name = "Subtitle font folder",
    description = "Lets ASS/SSA subtitles use .ttf/.otf/.ttc fonts from a folder you choose (mpv, ExoPlayer ASS, VLC). " +
        "Set it from the player's Subtitles panel, Settings > Subtitles or Mod settings; needs all-files access.",
    default = true,
) {
    compatibleWith(Constants.STREMIO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")
    dependsOn(subFontsManifestPatch)

    execute {
        val log = java.util.logging.Logger.getLogger("SubFontsPatch")

        // 1. Required: set FONTCONFIG_FILE at app start, before any player exists.
        val onCreate = PhoneMainActivityOnCreateFingerprint.methodOrNull
            ?: throw PatchException("MainActivity.onCreate not found")
        onCreate.addInstructions(0, "invoke-static/range {p0 .. p0}, $EXT->apply(Landroid/content/Context;)V")

        // 2. Optional: VLC gets --ssa-fontsdir as well.
        val vlc = VlcArgsFingerprint.methodOrNull
        if (vlc == null) {
            log.info("VLC argument list not found: VLC uses the fontconfig file only")
        } else {
            val n = hookReturnObject(vlc, "$EXT->vlcArgs(Ljava/util/ArrayList;)V", replace = false)
            if (n == 0) log.info("VLC argument list has no return-object: not hooked")
        }

        // 3. Optional: a row in Stremio's own Settings > Subtitles card.
        try {
            hookSettingsRow()
        } catch (e: Exception) {
            log.info("Stremio Settings row skipped: ${e.message}")
        }
    }
}

private fun app.morphe.patcher.patch.BytecodePatchContext.hookSettingsRow() {
    val card = SubtitlesCardFingerprint.methodOrNull ?: throw IllegalStateException("Subtitles card not found")
    val insns = card.implementation!!.instructions.toList()

    // Composer type: 4th parameter of the switch row called with "Automatic synchronization".
    val anchor = insns.indexOfFirst {
        it.opcode == Opcode.CONST_STRING &&
            ((it as ReferenceInstruction).reference as StringReference).string == "Automatic synchronization"
    }
    if (anchor < 0) throw IllegalStateException("anchor string")
    val switchRef = insns.drop(anchor).firstNotNullOfOrNull { i ->
        i.methodRef()?.takeIf {
            (i.opcode == Opcode.INVOKE_STATIC || i.opcode == Opcode.INVOKE_STATIC_RANGE) && it.returnType == "V" &&
                it.params().size == 5 && it.params()[0] == STRING && it.params()[1] == "Z" && it.params()[4] == "I"
        }
    } ?: throw IllegalStateException("switch row call")
    val composer = switchRef.params()[3]

    // Insertion point: after the card's last composable call (third colour picker), right before the
    // branch leaves for the method's return. Same callee must appear at least twice (the colour rows).
    val firstReturn = (anchor until insns.size).firstOrNull { insns[it].opcode == Opcode.RETURN_OBJECT }
        ?: throw IllegalStateException("no return after anchor")
    val lastCall = (firstReturn - 1 downTo anchor).firstOrNull { idx ->
        val i = insns[idx]
        val r = i.methodRef()
        (i.opcode == Opcode.INVOKE_STATIC || i.opcode == Opcode.INVOKE_STATIC_RANGE) && r != null &&
            r.returnType == "V" && composer in r.params() && STRING in r.params()
    } ?: throw IllegalStateException("last composable call")
    val lastRef = insns[lastCall].methodRef()!!
    val sameCalls = insns.count { it.methodRef()?.let { r -> r.definingClass == lastRef.definingClass && r.name == lastRef.name && r.params() == lastRef.params() } == true }
    if (sameCalls < 2) throw IllegalStateException("last call ${lastRef.definingClass}.${lastRef.name} appears $sameCalls times")
    val next = insns.getOrNull(lastCall + 1)?.opcode
    if (next != Opcode.GOTO && next != Opcode.GOTO_16 && next != Opcode.GOTO_32 && next != Opcode.RETURN_OBJECT) {
        throw IllegalStateException("unexpected instruction after last row: $next")
    }
    val composerReg = insns[lastCall].argRegister(lastRef, lastRef.params().indexOf(composer))
        ?: throw IllegalStateException("composer register")

    // Stremio's link row: static V (modifier, String title, String subtitle, Integer, Z, onClick, Integer, color,
    // composer, I, I); onClick = interface with a single invoke()Object.
    val candidates = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { cd ->
        for (m in cd.methods) {
            if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V") continue
            val p = m.parameterTypes.map { it.toString() }
            if (p.size != 11 || p[1] != STRING || p[2] != STRING || p[3] != INTEGER || p[4] != "Z" ||
                p[6] != INTEGER || p[8] != composer || p[9] != "I" || p[10] != "I"
            ) continue
            candidates += cd to m
        }
    }
    val matching = candidates.filter { (_, m) ->
        val click = classDefByOrNull(m.parameterTypes[5].toString()) ?: return@filter false
        AccessFlags.INTERFACE.isSet(click.accessFlags) &&
            click.methods.count { AccessFlags.ABSTRACT.isSet(it.accessFlags) } == 1 &&
            click.methods.any { it.name == "invoke" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;" }
    }
    val (rowClass, rowMethod) = matching.singleOrNull()
        ?: throw IllegalStateException("link row: ${matching.size} candidates")
    fun dotted(t: String) = t.removePrefix("L").removeSuffix(";").replace('/', '.')
    var config = "row=${dotted(rowClass.type)};rowName=${rowMethod.name};click=${dotted(rowMethod.parameterTypes[5].toString())}"
    if (config.count { it == ';' } != 2 || config.count { it == '=' } != 3) throw IllegalStateException("config has stray separators: $config")

    // Optional: Compose Text + theme getter for a one-line description under the row.
    val text = findComposeText(composer)
    val style = text?.let { findTextStyleGetter(it.second, composer) }
    if (text != null && style == null) {
        java.util.logging.Logger.getLogger("SubFontsPatch").info("text style getter not found: no description under the row")
    }
    if (text != null && style != null) {
        config += ";text=${dotted(text.first.type)};textName=${text.second.name}"
        config += ";style=${dotted(style.definingClass)};styleName=${style.name}"
        val theme = findThemeGetter(composer)
        if (theme != null) config += ";theme=${dotted(theme.first.type)};themeName=${theme.second.name}"
        else java.util.logging.Logger.getLogger("SubFontsPatch").info("theme getter not found: description uses the default colour")
    } else {
        java.util.logging.Logger.getLogger("SubFontsPatch").info("Compose Text not found: no description under the row")
    }

    SubFontsConfigStubFingerprint.method.addInstructions(
        0,
        """
            const-string v0, "$config"
            return-object v0
        """.trimIndent(),
    )
    card.addInstructions(lastCall + 1, "invoke-static/range {v$composerReg .. v$composerReg}, $EXT->settingsRow(Ljava/lang/Object;)V")
    java.util.logging.Logger.getLogger("SubFontsPatch")
        .info("Stremio Settings row: ${card.definingClass}.${card.name} after ${lastRef.definingClass}.${lastRef.name} (composer v$composerReg), row $config")
}

/** Compose Text(String, Modifier, Color, TextUnit, ..., TextStyle, Composer, Int, Int, Int) as compiled (19 params). */
private fun app.morphe.patcher.patch.BytecodePatchContext.findComposeText(composer: String): Pair<ClassDef, Method>? {
    val found = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { cd ->
        for (m in cd.methods) {
            if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V") continue
            val p = m.parameterTypes.map { it.toString() }
            if (p.size != 19 || p[0] != STRING || p[2] != "J" || p[3] != "J" || p[6] != "J" || p[9] != "J" ||
                p[10] != "I" || p[11] != "Z" || p[12] != "I" || p[13] != "I" || p[15] != composer ||
                p[16] != "I" || p[17] != "I" || p[18] != "I"
            ) continue
            found += cd to m
        }
    }
    return found.singleOrNull()
}

/** Theme getter: static (Composer) -> theme interface with 14+ colour getters ()J. */
private fun app.morphe.patcher.patch.BytecodePatchContext.findThemeGetter(composer: String): Pair<ClassDef, Method>? {
    val found = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { cd ->
        for (m in cd.methods) {
            if (!AccessFlags.STATIC.isSet(m.accessFlags)) continue
            val p = m.parameterTypes.map { it.toString() }
            if (p.size != 1 || p[0] != composer || !m.returnType.startsWith("L")) continue
            val iface = classDefByOrNull(m.returnType) ?: continue
            if (!AccessFlags.INTERFACE.isSet(iface.accessFlags)) continue
            val colours = iface.methods.count { it.returnType == "J" && it.parameterTypes.isEmpty() && AccessFlags.ABSTRACT.isSet(it.accessFlags) }
            if (colours >= 14) found += cd to m
        }
    }
    return found.singleOrNull()
}

/**
 * Text style getter: Stremio passes the TextStyle explicitly at every Text call (R8 dropped the default), built by a
 * static (Composer) -> TextStyle call right before. Most frequent such getter across Text call sites.
 */
private fun app.morphe.patcher.patch.BytecodePatchContext.findTextStyleGetter(text: Method, composer: String): MethodReference? {
    val params = text.parameterTypes.map { it.toString() }
    val styleType = params[14]
    val styleOffset = params.take(14).sumOf { if (it == "J" || it == "D") 2 else 1 }
    val counts = HashMap<String, Pair<MethodReference, Int>>()
    classDefForEach { cd ->
        for (m in cd.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for ((idx, ins) in insns.withIndex()) {
                if (ins.opcode != Opcode.INVOKE_STATIC_RANGE) continue
                val r = ins.methodRef() ?: continue
                if (r.definingClass != text.definingClass || r.name != text.name || r.params() != params) continue
                val styleReg = (ins as RegisterRangeInstruction).startRegister + styleOffset
                for (back in idx - 1 downTo maxOf(0, idx - 40)) {
                    val prev = insns[back]
                    if (prev.opcode == Opcode.MOVE_RESULT_OBJECT &&
                        (prev as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA == styleReg
                    ) {
                        val call = insns.getOrNull(back - 1)?.methodRef()
                        if (call != null && call.returnType == styleType && call.params() == listOf(composer)) {
                            val key = "${call.definingClass}->${call.name}"
                            counts[key] = call to ((counts[key]?.second ?: 0) + 1)
                        }
                        break
                    }
                }
            }
        }
    }
    val best = counts.values.maxByOrNull { it.second } ?: return null
    java.util.logging.Logger.getLogger("SubFontsPatch")
        .info("text style getter: ${best.first.definingClass}.${best.first.name} (${best.second} of ${counts.values.sumOf { it.second }} Text calls)")
    return if (best.second >= 3) best.first else null
}
