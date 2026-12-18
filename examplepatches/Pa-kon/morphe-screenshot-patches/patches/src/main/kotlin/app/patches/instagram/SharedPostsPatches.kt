package app.patches.instagram

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

private const val EXTENSION_CLASS =
    "Lapp/patches/extension/instagram/SharedPostsPatch;"

/** Redex keeps each class's original name in this static field. */
private const val ORIGINAL_NAME_FIELD = "__redex_internal_original_name"
private const val SHARED_POSTS_FRAGMENT = "DirectThreadSharedPostsFragment"
private const val SHARED_POSTS_LOG = "DirectThreadSharedPostsFragment - recycler view is null"

private val instagram = Compatibility(
    packageName = "com.instagram.android",
    name = "Instagram",
)

/** Redex's original-name field says this is DirectThreadSharedPostsFragment. */
private fun ClassDef.hasOriginalName(name: String) = fields.any { field ->
    field.name == ORIGINAL_NAME_FIELD &&
        (field.initialValue as? StringEncodedValue)?.value == name
}

/** The grid's tap handler: (View, List items, int position) -> void. */
private fun Method.isTapHandler() =
    !AccessFlags.STATIC.isSet(accessFlags) &&
        returnType == "V" &&
        parameterTypes.map { it.toString() } ==
        listOf("Landroid/view/View;", "Ljava/util/List;", "I")

/** The chat details "shared posts and reels" grid: DirectThreadSharedPostsFragment. */
private fun BytecodePatchContext.sharedPostsFragment(): MutableClass {
    var found: ClassDef? = null
    classDefForEach { classDef ->
        if (found == null && classDef.hasOriginalName(SHARED_POSTS_FRAGMENT)) found = classDef
    }
    // Fallbacks: the name set in <clinit> instead, or the fragment's own log message.
    val candidates = found?.let { listOf(it) }
        ?: (classDefByStrings(SHARED_POSTS_LOG) + classDefByStrings(SHARED_POSTS_FRAGMENT))
            .filter { candidate -> candidate.methods.count { it.isTapHandler() } == 1 }
            .distinctBy { it.type }
    val match = candidates.singleOrNull()
        ?: throw PatchException(
            "Instagram's shared posts screen was not found (${candidates.size} candidates)",
        )
    return mutableClassDefBy(match)
}

/** Smali that passes p0 (this) to a static extension method, valid for any register count. */
private fun callWithThis(method: String) =
    "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->$method(Ljava/lang/Object;)V"

@Suppress("unused")
val swipeSharedPostsPatch = bytecodePatch(
    name = "Swipe between shared posts",
    description = "In a chat's shared posts and reels, tapping one opens a feed of all of them " +
        "(starting at the one tapped) so you can scroll from one to the next.",
    default = true,
) {
    compatibleWith(instagram)
    extendWith("extensions/screenshot.mpe")

    execute {
        val fragment = sharedPostsFragment()

        val onTap = fragment.methods.singleOrNull { it.isTapHandler() }
            ?: throw PatchException("Shared posts tap handler was not found")

        val registers = onTap.implementation!!.registerCount
        if (registers < 5) throw PatchException("Shared posts tap handler has no free register")

        onTap.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p3 }, $EXTENSION_CLASS->openFeed(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/List;I)Z
                move-result v0
                if-eqz v0, :pakon_original
                return-void
                :pakon_original
                nop
            """,
        )
    }
}

@Suppress("unused")
val rememberSharedPostsPositionPatch = bytecodePatch(
    name = "Remember position in shared posts",
    description = "In a chat's shared posts and reels, going back from a post or reel returns " +
        "to where you were in the grid instead of the top.",
    default = true,
) {
    compatibleWith(instagram)
    extendWith("extensions/screenshot.mpe")

    execute {
        val fragment = sharedPostsFragment()

        fun lifecycle(name: String) = fragment.methods.firstOrNull { method ->
            method.name == name && method.parameterTypes.isEmpty() && method.returnType == "V" &&
                method.implementation != null
        } ?: throw PatchException("Shared posts $name was not found")

        lifecycle("onPause").addInstructions(0, callWithThis("onPause"))
        lifecycle("onResume").addInstructions(0, callWithThis("onResume"))
    }
}
