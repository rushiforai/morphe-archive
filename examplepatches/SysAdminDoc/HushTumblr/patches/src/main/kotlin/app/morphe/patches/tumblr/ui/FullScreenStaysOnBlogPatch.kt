/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.EXTENSION_ROOT
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.util.isJumpTarget
import app.morphe.util.writesRegister
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val PATCH = "Full screen stays on the blog"
internal const val BLOG_VIEWER_OPENING_HOOK = "$EXTENSION_PACKAGE/ui/BlogViewer;->opening(Ljava/lang/String;)V"
internal const val BLOG_VIEWER_CONTENT_HOOK =
    "$EXTENSION_PACKAGE/ui/BlogViewer;->moreContent(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"
internal const val BLOG_VIEWER_PAGES_HOOK = "$EXTENSION_PACKAGE/ui/BlogViewerPages;->install(Lokhttp3/OkHttpClient\$Builder;)V"
private const val HUB_PARAMS = "Lcom/tumblr/videohub/repository/VideoHubParams\$TimelineMediaVideoHubParams\$"
internal const val VIDEO_HUB_PARAMS = "${HUB_PARAMS}TimelineVideoHubVideoParams;"
internal const val IMAGE_HUB_PARAMS = "${HUB_PARAMS}TimelineVideoHubImageParams;"
private const val TEXT = "Ljava/lang/String;"

/** What each of the viewer's params takes, in 47.4.1.100: the blog, the post, ..., the first page's address, ... */
private val VIDEO_PARAMS_SHAPE = listOf(TEXT, TEXT, "I", TEXT, TEXT, "Z")
private val IMAGE_PARAMS_SHAPE = listOf(TEXT, TEXT, "I", "Ljava/util/List;", "I", TEXT, "Z")

/**
 * One of the viewer's openers: the screen it was opened from comes in as [screen], and the params
 * built at [build] take the blog, the post and the first page's address in [blog], [post] and [address].
 */
internal class BlogViewerOpener(
    val method: MutableMethod,
    val screen: Int,
    val build: Int,
    val blog: Int,
    val post: Int,
    val address: Int,
)

internal class BlogViewerPlan(val video: BlogViewerOpener, val image: BlogViewerOpener, val clientBuild: MutableMethod)

/**
 * Tumblr's full-screen viewer (`VideoHubActivity`) is opened from a timeline through its companion's
 * `f` for a video and `e` for images in 47.4.1.100, each handed the name of the screen the post was
 * on. Both build the viewer's params with the post and the address of the viewer's first page, the
 * post's related posts (`/v2/tumblr_tv/channel/related/<blog>/<post>`), which come from all over
 * Tumblr. Each opener hands its screen to the extension first thing, and the address goes through the
 * extension with the blog and the post right before the params are built. A post opened from a blog's
 * own posts gets that blog's page back instead, marked, and the extension's interceptor, put in front
 * of every OkHttp client the app builds, notes each blog page and answers a marked one in the viewer's
 * shape. The viewer then pages through the blog itself.
 */
@Suppress("unused")
val fullScreenStaysOnBlogPatch = bytecodePatch(
    name = PATCH,
    description = "When you open a blog's post full screen, swiping goes on through that blog's posts instead of" +
        " related posts from elsewhere. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. Tumblr can see this one.",
    default = true,
) {
    category("Media")
    dependsOn(settingsPatch, tumblrExtensionPatch)
    compatibleWith(*AppCompatibilities.tumblr())
    execute {
        requireStatusMethod("fullScreenStaysOnBlog")
        requireStatusMethod("blogViewer")
        val plan = resolveBlogViewer()
        for (opener in listOf(plan.video, plan.image)) {
            // The later insert first, so index 0 still points where it did.
            opener.method.addInstructions(
                opener.build,
                "invoke-static { v${opener.blog}, v${opener.post}, v${opener.address} }, $BLOG_VIEWER_CONTENT_HOOK\n" +
                    "move-result-object v${opener.address}",
            )
            opener.method.addInstructions(0, "invoke-static { v${opener.screen} }, $BLOG_VIEWER_OPENING_HOOK")
        }
        plan.clientBuild.addInstructions(0, "invoke-static { p0 }, $BLOG_VIEWER_PAGES_HOOK")
        enableCapability("blogViewer")
        enableStatus("fullScreenStaysOnBlog")
    }
}

private fun Instruction.buildsParams(params: String): Boolean =
    opcode == Opcode.INVOKE_DIRECT_RANGE && methodRef()?.let { it.definingClass == params && it.name == "<init>" } == true

private fun slots(type: String): Int = if (type == "J" || type == "D") 2 else 1

/** The call whose answer [register] took last before [at], or null when something else wrote it last. */
private fun writerOf(steps: List<Instruction>, at: Int, register: Int): Instruction? {
    val written = (at - 1 downTo 0).firstOrNull { writesRegister(steps[it], register) } ?: return null
    if (steps[written].opcode != Opcode.MOVE_RESULT_OBJECT || written == 0) return null
    return steps[written - 1]
}

private fun BytecodePatchContext.resolveOpener(params: String, shape: List<String>, what: String): BlogViewerOpener {
    val found = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        owner.methods.forEach { method ->
            val types = method.parameterTypes.map { it.toString() }
            if (method.isStatic() || method.returnType != "Landroid/content/Intent;" || types.size != 3) return@forEach
            if (types.first() != "Landroid/content/Context;" || types.last() != TEXT) return@forEach
            if (method.instructionList().any { it.buildsParams(params) }) found += method
        }
    }
    val opener = mutableOf(found.only(PATCH, "the full-screen viewer's opener for $what"))
    val steps = opener.instructionList()
    val build = steps.indices.filter { steps[it].buildsParams(params) }.only(PATCH, "the $what viewer's params")
    val made = steps[build].methodRef()!!
    requireShape(PATCH, made.parameterTypes.map { it.toString() } == shape, "the $what viewer's params take something new")
    val start = (steps[build] as RegisterRangeInstruction).startRegister
    val more = shape.lastIndexOf(TEXT)
    val blog = start + 1
    val post = start + 1 + slots(shape[0])
    val address = start + 1 + shape.take(more).sumOf { slots(it) }
    val screen = opener.implementation!!.registerCount - 1
    requireShape(PATCH, address < 16 && screen < 16, "the $what viewer's opener keeps the address where the hook can't name it")
    requireShape(
        PATCH,
        writerOf(steps, build, post)?.methodRef()?.let { it.name == "getId" && it.returnType == TEXT } == true,
        "the $what viewer's params aren't handed the post's id",
    )
    requireShape(PATCH, writerOf(steps, build, address)?.methodRef()?.returnType == TEXT, "the $what viewer's first page isn't a text address")
    requireShape(PATCH, !opener.isJumpTarget(0), "something jumps onto the start of the $what viewer's opener")
    requireShape(PATCH, !opener.isJumpTarget(build), "something jumps onto the $what viewer's params")
    return BlogViewerOpener(opener, screen, build, blog, post, address)
}

internal fun BytecodePatchContext.resolveBlogViewer(): BlogViewerPlan {
    requireExtensionHook(PATCH, BLOG_VIEWER_OPENING_HOOK)
    requireExtensionHook(PATCH, BLOG_VIEWER_CONTENT_HOOK)
    val video = resolveOpener(VIDEO_HUB_PARAMS, VIDEO_PARAMS_SHAPE, "video")
    val image = resolveOpener(IMAGE_HUB_PARAMS, IMAGE_PARAMS_SHAPE, "image")
    val clientBuild = resolveClientBuild(PATCH, BLOG_VIEWER_PAGES_HOOK, "the blog pages")
    return BlogViewerPlan(video, image, clientBuild)
}
