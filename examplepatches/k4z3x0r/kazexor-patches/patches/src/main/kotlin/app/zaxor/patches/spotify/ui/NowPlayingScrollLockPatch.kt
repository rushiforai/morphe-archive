// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/NowPlayingScrollLockPatch.kt
// Derived from sujaan13/spotify-scroll-lock-patches (GPL-3.0), upgraded with live Spotify X0R toggle.

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_INTERFACE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.SCROLL_LOCK_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.localRegisterCount
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

private const val VIEW_DESC = "Landroid/view/View;"
private const val MOTION_DESC = "Landroid/view/MotionEvent;"
private val VIEWGROUP_BASES = setOf(
    "Landroid/view/ViewGroup;", "Landroid/widget/FrameLayout;", "Landroid/widget/LinearLayout;",
    "Landroid/widget/RelativeLayout;", "Landroid/widget/ScrollView;",
)

@Suppress("unused")
val nowPlayingScrollLockPatch = bytecodePatch(
    name = "Now Playing scroll lock button",
    description = "Adds a draggable padlock button on the Now Playing screen to lock accidental vertical scrolling while keeping horizontal song swipes working (live toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val scrollViewClassOption by stringOption(
        key = "scrollViewClass",
        default = "com.spotify.nowplaying.scroll.view.PeekScrollView",
        title = "Now Playing scroll view class",
        description = "Class name of the Now Playing vertical scroll container (auto-detected if left blank).",
    )

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.NOW_PLAYING_SCROLL_LOCK)
        val targetType = resolveScrollViewType(scrollViewClassOption)
        val target = mutableClassDefBy(targetType)

        val javaName = targetType.removePrefix("L").removeSuffix(";").replace('/', '.')
        mutableClassDefBy(SCROLL_LOCK_CLASS).methods.first { it.name == "targetClassName" }.addInstructions(
            0,
            """
                const-string v0, "$javaName"
                return-object v0
            """.trimIndent(),
        )

        hookOnAttached(target)
        hookScrollBoolMethod(target, "onInterceptTouchEvent", listOf(MOTION_DESC))
        hookScrollBoolMethod(target, "onTouchEvent", listOf(MOTION_DESC))
        hookScrollBoolMethod(target, "onStartNestedScroll", listOf(VIEW_DESC, VIEW_DESC, "I"))
    }
}

private fun BytecodePatchContext.resolveScrollViewType(option: String?): String {
    if (!option.isNullOrBlank()) {
        val desc = if (option.startsWith("L") && option.endsWith(";")) option else "L${option.trim().replace('.', '/')};"
        if (classDefByOrNull(desc) != null) return desc
    }
    val matches = mutableListOf<ClassDef>()
    classDefForEach { cls ->
        val simple = cls.type.substringAfterLast('/')
        if (cls.type.contains("nowplaying", ignoreCase = true) && simple.contains("Scroll") &&
            !AccessFlags.ABSTRACT.isSet(cls.accessFlags) && !AccessFlags.INTERFACE.isSet(cls.accessFlags)
        ) {
            var cur = cls.superclass
            while (cur != null) {
                val sup = classDefByOrNull(cur)
                if (sup == null) {
                    if (cur in VIEWGROUP_BASES) matches += cls
                    break
                }
                cur = sup.superclass
            }
        }
    }
    return matches.firstOrNull()?.type
        ?: throw PatchException("Spotify: Now Playing scroll container class not found.")
}

private fun BytecodePatchContext.hookOnAttached(target: MutableClass) {
    val call = "invoke-static/range { p0 .. p0 }, $SCROLL_LOCK_CLASS->onScrollViewAttached($VIEW_DESC)V"
    var cur: String? = target.type
    while (cur != null) {
        val def = classDefByOrNull(cur) ?: break
        val m = def.methods.firstOrNull {
            it.name == "onAttachedToWindow" && it.returnType == "V" && it.parameterTypes.isEmpty() && it.implementation != null
        }
        if (m != null) {
            mutableClassDefBy(def).methods.first {
                it.name == "onAttachedToWindow" && it.returnType == "V" && it.parameterTypes.isEmpty()
            }.addInstructions(0, call)
            return
        }
        cur = def.superclass
    }
    val superCls = target.superclass ?: "Landroid/view/View;"
    val synth = ImmutableMethod(
        target.type, "onAttachedToWindow", emptyList(), "V",
        AccessFlags.PROTECTED.value, null, null, MutableMethodImplementation(1),
    ).toMutable()
    synth.addInstructions(
        0,
        """
            invoke-super { p0 }, $superCls->onAttachedToWindow()V
            $call
            return-void
        """.trimIndent(),
    )
    target.methods.add(synth)
}

private fun BytecodePatchContext.hookScrollBoolMethod(
    target: MutableClass,
    name: String,
    params: List<String>,
) {
    var cur: String? = target.type
    var existing: MutableMethod? = null
    while (cur != null) {
        val def = classDefByOrNull(cur) ?: break
        if (def.methods.any { it.name == name && it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == params && it.implementation != null }) {
            existing = mutableClassDefBy(def).methods.first {
                it.name == name && it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == params
            }
            break
        }
        cur = def.superclass
    }

    if (existing != null) {
        if (existing.localRegisterCount() < 1) {
            Logger.getLogger("SpotifyScrollLock").warning("Skipping $name on ${existing.definingClass} (0 local registers)")
            return
        }
        val first = existing.implementation!!.instructions.first()
        existing.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $SCROLL_LOCK_CLASS->shouldBlock($VIEW_DESC)Z
                move-result v0
                if-eqz v0, :pass_scroll
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("pass_scroll", first),
        )
        return
    }

    val superCls = target.superclass ?: "Landroid/view/ViewGroup;"
    val pRegs = 1 + params.size
    val synth = ImmutableMethod(
        target.type,
        name,
        params.map { ImmutableMethodParameter(it, null, null) },
        "Z",
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(pRegs + 1),
    ).toMutable()
    val lastParam = pRegs - 1
    synth.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p0 .. p0 }, $SCROLL_LOCK_CLASS->shouldBlock($VIEW_DESC)Z
            move-result v0
            if-eqz v0, :pass_scroll
            const/4 v0, 0x0
            return v0
            :pass_scroll
            invoke-super/range { p0 .. p$lastParam }, $superCls->$name(${params.joinToString("")})Z
            move-result v0
            return v0
        """.trimIndent(),
    )
    target.methods.add(synth)
}
