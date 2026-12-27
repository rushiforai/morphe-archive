// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.patches.facebook

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import cv.nguoiquanli.fbbg.Resolver
import java.io.File
import java.util.Properties
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

private const val BRIDGE = "Lcv/nguoiquanli/fbbg/FacebookModule;"
private const val ACTIVITY = "Lcom/facebook/base/activity/FbFragmentActivity;"
private const val SERVICE = "Lcom/facebook/video/bgplayback/notification/service/PlaybackNotificationService;"
private lateinit var plan: Properties
private lateinit var asset: File

// Use a compiled resource patch: SystemUI resolves PlaybackState IDs in Facebook.
private val seekDrawables = resourcePatch {
    execute {
        for (direction in listOf("backward", "forward")) for (seconds in listOf(5, 10)) {
            val name = "nql_seek_${direction}_$seconds.png"
            val target = get("res/drawable-xxhdpi/$name", false)
            target.parentFile.mkdirs()
            requireNotNull(Resolver::class.java.getResourceAsStream("/$name")).use { input ->
                target.outputStream().use { input.copyTo(it) }
            }
        }
    }
}

private val analyze = rawResourcePatch {
    execute {
        val dex = listApkEntries().filter { it.matches(Regex("classes[0-9]*\\.dex")) }
        require(dex.isNotEmpty()) { "Missing Facebook DEX" }
        val archive = File(fileWorkspace, "nql-facebook.zip")
        try {
            ZipOutputStream(archive.outputStream().buffered()).use { output ->
                output.setLevel(0)
                for (entry in dex) {
                    output.putNextEntry(ZipEntry(entry))
                    get(entry).inputStream().use { it.copyTo(output) }
                    output.closeEntry()
                }
            }
            plan = Resolver.resolve(archive.absolutePath)
            require(plan.getProperty("controls.status") == "resolved") { "Unsupported Facebook playback controls" }
        } finally {
            archive.delete()
        }
        asset = get("assets/nql-fbbg.properties", false)
        asset.parentFile.mkdirs()
        val cover = "nql-fbbg-cover.png"
        requireNotNull(Resolver::class.java.getResourceAsStream("/$cover")).use { input ->
            get("assets/$cover", false).outputStream().use { input.copyTo(it) }
        }
    }
}

private val boxes = mapOf("Z" to "Boolean", "I" to "Integer", "F" to "Float",
    "J" to "Long", "D" to "Double", "S" to "Short", "B" to "Byte", "C" to "Character")
private fun String.width() = if (this == "J" || this == "D") 2 else 1
private fun MutableMethod.proto() = "(${parameterTypes.joinToString("")})$returnType"

// Leave the original body and its try regions intact. Before installation, or if
// an optional feature fails, the direct path makes no reflective calls.
internal fun wrapFacebookMethod(methods: MutableSet<MutableMethod>, role: String, method: MutableMethod) {
    val owner = method.definingClass
    val flags = method.accessFlags
    val static = flags and 8 != 0
    val args = method.parameterTypes.map { it.toString() }
    val words = args.sumOf { it.width() } + if (static) 0 else 1
    val ret = method.returnType
    val original = "nqlOriginal_$role"
    require(method.implementation != null && methods.none { it.name == original })
    val wrapper = MutableMethod(ImmutableMethod(owner, method.name, method.parameters,
        ret, flags, method.annotations, method.hiddenApiRestrictions, MutableMethodImplementation(6 + words)))
    val code = buildString {
        appendLine("const-string v0, \"$role\"")
        appendLine("invoke-static {v0}, $BRIDGE->enabled(Ljava/lang/String;)Z")
        appendLine("move-result v1")
        appendLine("if-nez v1, :intercept")
        val call = if (static) "static" else "direct"
        val range = if (words == 0) "" else "p0 .. p${words - 1}"
        val instruction = if (words == 0) "invoke-static" else "invoke-$call/range"
        appendLine("$instruction {$range}, $owner->$original${method.proto()}")
        val suffix = when {
            ret.startsWith("L") || ret.startsWith("[") -> "-object"
            ret.width() == 2 -> "-wide"
            else -> ""
        }
        if (ret == "V") appendLine("return-void") else {
            appendLine("move-result$suffix v1")
            appendLine("return$suffix v1")
        }
        appendLine(":intercept")
        appendLine(if (static) "const/4 v1, 0x0" else "move-object/from16 v1, p0")
        appendLine("const/16 v3, ${args.size}")
        appendLine("new-array v2, v3, [Ljava/lang/Object;")
        var p = if (static) 0 else 1
        args.forEachIndexed { index, type ->
            val box = boxes[type]
            if (box == null) appendLine("move-object/from16 v4, p$p") else {
                appendLine("invoke-static/range {p$p .. p${p + type.width() - 1}}, Ljava/lang/$box;->valueOf($type)Ljava/lang/$box;")
                appendLine("move-result-object v4")
            }
            appendLine("const/16 v3, $index")
            appendLine("aput-object v4, v2, v3")
            p += type.width()
        }
        appendLine("invoke-static {v0, v1, v2}, $BRIDGE->dispatch(Ljava/lang/String;Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;")
        if (ret == "V") appendLine("return-void") else {
            appendLine("move-result-object v1")
            val box = boxes[ret]
            if (box == null) appendLine("check-cast v1, $ret") else {
                val unbox = when (ret) { "I" -> "int"; "C" -> "char"; else -> box.lowercase() }
                appendLine("check-cast v1, Ljava/lang/$box;")
                appendLine("invoke-virtual {v1}, Ljava/lang/$box;->${unbox}Value()$ret")
                appendLine("move-result$suffix v1")
            }
            appendLine("return$suffix v1")
        }
    }
    wrapper.addInstructionsWithLabels(0, code)
    require(methods.remove(method))
    method.setName(original)
    method.setAccessFlags(2 or (flags and 8) or 0x1000)
    methods.add(method)
    methods.add(wrapper)
}

@Suppress("unused")
val facebookBackgroundPlaybackPatch = bytecodePatch(
    name = "Facebook Background Playback",
    description = "Play videos and Reels in the background with media controls, artwork and adaptive streaming.",
    default = true,
) {
    category("Playback & Features")
    compatibleWith(Compatibility(name = "Facebook", packageName = "com.facebook.katana",
        apkFileType = ApkFileType.APKM, appIconColor = 0x1877F2))
    dependsOn(analyze, seekDrawables)
    extendWith("extensions/extension.mpe")
    // Keep public methods and their literal fingerprints visible to every
    // execute block. Wrap the final bodies, preserving earlier edits.
    finalize {
        val activity = mutableClassDefBy(ACTIVITY)
        activity.methods.single { it.name == "onCreate" && it.proto() == "(Landroid/os/Bundle;)V" }
            .addInstruction(0, "invoke-static/range {p0 .. p0}, $BRIDGE->init(Landroid/app/Activity;)V")
        fun inherited(role: String, start: String, name: String, proto: String) {
            var owner = start
            while (!owner.startsWith("Landroid/")) {
                val cls = mutableClassDefBy(owner)
                if (cls.methods.any { it.name == name && it.proto() == proto }) {
                    plan[role] = owner.drop(1).dropLast(1).replace('/', '.') + "|$name|$proto"
                    return
                }
                owner = requireNotNull(cls.superclass)
            }
            error("No Facebook implementation of $name")
        }
        inherited("leaveActivity", ACTIVITY, "onUserLeaveHint", "()V")
        inherited("pauseActivity", ACTIVITY, "onPause", "()V")
        inherited("touchActivity", ACTIVITY, "dispatchTouchEvent", "(Landroid/view/MotionEvent;)Z")
        inherited("serviceStart", SERVICE, "onStartCommand", "(Landroid/content/Intent;II)I")
        inherited("serviceDestroy", SERVICE, "onDestroy", "()V")
        val roles = listOf("seekLayout", "seekBuilder", "bind", "play", "pause", "release", "params", "playing", "originSetter",
            "metaTitle", "metaOwner", "metaDescription", "metaStoryMedia", "reelsSurfacePause",
            "qualitySetter", "evaluatorGetter", "qualityPrepare", "qualityFormat", "qualityMessage",
            "evaluate", "saverGetter", "saverChanged", "saverEvaluatorGetter", "leaveActivity",
            "pauseActivity", "touchActivity", "serviceStart", "serviceDestroy")
        val seen = mutableSetOf<String>()
        for (role in roles) {
            val key = plan.getProperty(role) ?: continue
            if (!seen.add(key)) continue
            val (owner, name, proto) = key.split('|', limit = 3)
            val cls = mutableClassDefBy("L${owner.replace('.', '/')};")
            val target = cls.methods.single { it.name == name && it.proto() == proto }
            plan["wrap.$role"] = key
            wrapFacebookMethod(cls.methods, role, target)
        }
        listOf("evaluatorGetter", "saverEvaluatorGetter").mapNotNull { plan.getProperty(it)?.substringBefore('|') }
            .distinct().forEach { owner ->
                val cls = mutableClassDefBy("L${owner.replace('.', '/')};")
                for (ctor in cls.methods.filter { it.name == "<init>" }) {
                    val ins = requireNotNull(ctor.implementation).instructions
                    for (i in ins.indices.reversed()) if (ins[i].opcode == Opcode.RETURN_VOID)
                        ctor.addInstruction(i, "invoke-static/range {p0 .. p0}, $BRIDGE->constructed(Ljava/lang/Object;)V")
                }
            }
        asset.outputStream().use { plan.store(it, "Facebook structural roles") }
    }
}
