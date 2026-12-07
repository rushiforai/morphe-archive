package app.zaxor.patches.maps.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import org.w3c.dom.Element

private const val MEDIA_APPS = "Lorg/ungoogled/ui/MediaApps;"
private const val ZAXOR_PREFS_TYPE = "Lapp/zaxor/extension/maps/ZaxorMapsPrefs;"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val MEDIA_BROWSER = "android.media.browse.MediaBrowserService"
private const val YOUTUBE_MUSIC = "com.google.android.apps.youtube.music"
private const val PANDORA = "com.pandora.android"

private fun String.isMediaPartnerAnchor() =
    this == YOUTUBE_MUSIC || this.endsWith(".youtube.music") || this == PANDORA

/**
 * Navigation's media controls (Settings > Navigation > Default media app) offer only Maps'
 * partners: the list starts from YouTube Music, Pandora and once Play Music -- Spotify has a
 * connection of its own -- and keeps the installed apps with a media browser service among
 * them. Every other app that works with Android Auto goes into that list first (issue #9).
 */
/**
 * Since Android 11 Maps sees only the apps its manifest names: its <queries> lists the partners alone, so
 * every other media app -- Jellyfin, say (issue #78) -- was invisible to its search for media browser
 * services and never offered. Ask for every app that has one.
 */
private val mediaAppsVisiblePatch = resourcePatch(description = "Lets Maps see every app with a media browser service.") {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val queries = (0 until root.childNodes.length).map { root.childNodes.item(it) }
                .filterIsInstance<Element>().firstOrNull { it.tagName == "queries" }
                ?: manifest.createElement("queries").also { root.appendChild(it) }
            val hasMediaBrowserIntent = (0 until queries.getElementsByTagName("action").length).any { i ->
                val el = queries.getElementsByTagName("action").item(i) as Element
                el.getAttributeNS(ANDROID_NS, "name") == MEDIA_BROWSER || el.getAttribute("android:name") == MEDIA_BROWSER
            }
            if (!hasMediaBrowserIntent) {
                queries.appendChild(
                    manifest.createElement("intent").apply {
                        appendChild(manifest.createElement("action").apply {
                            setAttributeNS(ANDROID_NS, "android:name", MEDIA_BROWSER)
                        })
                    },
                )
            }
        }
    }
}

@Suppress("unused")
val anyMediaAppPatch = bytecodePatch(
    name = "Any media app",
    description = "Navigation's Default media app (Settings > Navigation) offers every music and podcast app " +
        "that works with Android Auto, such as Poweramp, also where Google switches media controls off. " +
        "YouTube Music and Spotify only connect to Google's own Maps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, mediaAppsVisiblePatch)

    execute {
        // The list's builder: the one method naming both a media partner (YouTube Music / modded YTM / Pandora) and the media browser service.
        val owners = mutableListOf<Pair<String, com.android.tools.smali.dexlib2.iface.Method>>()
        classDefForEach { c ->
            if (ownExtensionClass(c.type)) return@classDefForEach
            for (m in c.methods) {
                val strings = m.implementation?.instructions?.mapNotNull {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                }.orEmpty()
                if (MEDIA_BROWSER in strings && strings.any { it.isMediaPartnerAnchor() }) owners += c.type to m
            }
        }
        val (owner, found) = owners.singleOrNull() ?: throw PatchException("media app list: found ${owners.size} methods")
        val method = mutableClassDefBy(owner).methods.single {
            it.name == found.name && it.parameterTypes == found.parameterTypes && it.returnType == found.returnType
        }
        val ins = method.implementation!!.instructions.toList()

        // Media partner entry: new <entry>(package, colour, touch colour), then added to the builder.
        val youtube = ins.indexOfFirst {
            (((it as? ReferenceInstruction)?.reference as? StringReference)?.string)?.isMediaPartnerAnchor() == true
        }
        val init = (youtube until minOf(youtube + 6, ins.size)).firstOrNull { i ->
            ((ins[i] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I", "I")
            } == true
        } ?: throw PatchException("YouTube Music's media app entry is no longer built here")
        val entryType = ((ins[init] as ReferenceInstruction).reference as MethodReference).definingClass
        val add = ins[init + 1] as? Instruction35c
        val addRef = (add as? ReferenceInstruction)?.reference as? MethodReference
        if (add == null || add.opcode != Opcode.INVOKE_VIRTUAL || addRef == null ||
            addRef.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/Object;")
        ) throw PatchException("YouTube Music's entry is no longer added to a list right away")
        val builder = add.registerC

        // Where the builder is made: the last ImmutableList.builder() before, into the same register.
        val made = (init downTo 1).firstOrNull { i ->
            val call = (ins[i - 1] as? ReferenceInstruction)?.reference as? MethodReference
            call?.returnType == addRef.definingClass && call.parameterTypes.isEmpty() &&
                ins[i].opcode == Opcode.MOVE_RESULT_OBJECT && (ins[i] as OneRegisterInstruction).registerA == builder
        } ?: throw PatchException("the media app list's builder is no longer made in the same method")
        if (builder > 15) throw PatchException("media app list builder in v$builder, out of invoke range")

        // Issue #78: in front of the builder Maps asks its server whether media controls exist at all (the same
        // switch navigation's media bar reads); "no" left the list empty whatever was installed. Always yes.
        val gate = (made - 1 downTo 0).firstNotNullOfOrNull { i ->
            ((ins[i] as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                ins[i].opcode == Opcode.INVOKE_VIRTUAL && it.returnType == "Z" && it.parameterTypes.isEmpty()
            }
        } ?: throw PatchException("media controls switch not found in front of the media app list")
        val available = mutableClassDefBy(gate.definingClass).methods.single {
            it.name == gate.name && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        // Use v0 (guaranteed <= 15) instead of p0, and honor Master Pause when a local scratch register exists.
        val availRegs = available.implementation?.registerCount ?: 0
        if (availRegs >= 2) {
            available.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $ZAXOR_PREFS_TYPE->isMasterPaused()Z
                    move-result v0
                    if-nez v0, :original_available
                    const/4 v0, 0x1
                    return v0
                """,
                ExternalLabel("original_available", available.getInstruction(0)),
            )
        } else {
            available.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        }

        method.addInstructions(made + 1, "invoke-static { v$builder }, $MEDIA_APPS->addAll(Ljava/lang/Object;)V")

        // Issue #78: the partners Maps lists only when its server says so join after its list is built.
        val now = method.implementation!!.instructions.toList()
        val build = (made + 2 until now.size).firstOrNull { i ->
            val call = (now[i] as? ReferenceInstruction)?.reference as? MethodReference
            now[i].opcode == Opcode.INVOKE_VIRTUAL && (now[i] as Instruction35c).registerC == builder &&
                call?.returnType == "Lcom/google/common/collect/ImmutableList;" && call.parameterTypes.isEmpty()
        } ?: throw PatchException("the media app list is no longer built in the same method")
        val result = now.getOrNull(build + 1) as? OneRegisterInstruction
        if (result == null || now[build + 1].opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("the built media app list is not kept")
        val list = result.registerA
        if (list > 15) throw PatchException("media app list in v$list, out of invoke range")
        method.addInstructions(
            build + 2,
            """
                invoke-static { v$list }, $MEDIA_APPS->complete(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$list
                check-cast v$list, Lcom/google/common/collect/ImmutableList;
            """,
        )

        // Issue #78: "open the media app" from navigation's media panel starts ACTION_MAIN for the package without a
        // category, which most apps do not answer ("Failed to launch application"). The method is the one building
        // that intent (MAIN + Maps' own referrer); right before it is started, the app's launcher intent replaces it.
        run {
            val opens = mutableListOf<Pair<String, Method>>()
            classDefForEach { c ->
                if (ownExtensionClass(c.type)) return@classDefForEach
                for (m in c.methods) {
                    val strings = m.implementation?.instructions?.mapNotNull {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                    }.orEmpty()
                    if ("android.intent.action.MAIN" in strings && "android-app://" in strings &&
                        "android.intent.extra.REFERRER" in strings
                    ) opens += c.type to m
                }
            }
            // The generic media apps' panel and Spotify's both open their app this way.
            if (opens.isEmpty() || opens.size > 3) throw PatchException("media app launch: found ${opens.size} methods")
            for ((type, found) in opens) {
            val open = mutableClassDefBy(type).methods.single {
                it.name == found.name && it.parameterTypes == found.parameterTypes && it.returnType == found.returnType
            }
            val insns = open.implementation!!.instructions.toList()
            val start = insns.indexOfFirst { insn ->
                val r = (insn as? ReferenceInstruction)?.reference as? MethodReference
                r != null && r.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "Landroid/content/Intent;", "I")
            }
            if (start < 0) throw PatchException("the media app is no longer started with (Context, Intent, int)")
            val callInsn = insns[start]
            val isStaticCall = callInsn.opcode == Opcode.INVOKE_STATIC || callInsn.opcode == Opcode.INVOKE_STATIC_RANGE
            val (context, intent) = when (callInsn) {
                is Instruction35c -> if (isStaticCall) callInsn.registerC to callInsn.registerD else callInsn.registerD to callInsn.registerE
                is Instruction3rc -> {
                    val base = callInsn.startRegister + if (isStaticCall) 0 else 1
                    base to (base + 1)
                }
                else -> throw PatchException("Unexpected invoke format ${callInsn.opcode} starting media app")
            }
            if (context > 15 || intent > 15) throw PatchException("media app launch registers out of range")
            open.addInstructions(
                start,
                """
                    invoke-static { v$context, v$intent }, $MEDIA_APPS->launchable(Landroid/content/Context;Landroid/content/Intent;)Landroid/content/Intent;
                    move-result-object v$intent
                """,
            )
            }
        }

        // The extension builds entries and adds them by these names.
        fun answer(name: String, value: String) {
            val getter = mutableClassDefBy(MEDIA_APPS).methods.singleOrNull {
                it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
            } ?: throw PatchException("$MEDIA_APPS->$name() not found")
            val first = getter.implementation!!.instructions.first()
            if (first.opcode != Opcode.CONST_STRING) throw PatchException("$name() no longer starts with const-string")
            getter.replaceInstruction(0, "const-string v${(first as OneRegisterInstruction).registerA}, \"$value\"")
        }
        answer("entryClass", entryType.removePrefix("L").removeSuffix(";").replace('/', '.'))
        answer("addMethod", addRef.name)
    }
}
