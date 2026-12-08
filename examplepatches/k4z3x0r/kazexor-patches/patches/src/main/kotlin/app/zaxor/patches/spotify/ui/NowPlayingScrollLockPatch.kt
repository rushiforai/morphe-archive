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
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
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
        hookNestedScrollingParent2Start(target)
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
    synthesizeIfMissing: Boolean = true,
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
        if (existing.localRegisterCount() >= 1) {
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
        if (existing.definingClass == target.type || AccessFlags.FINAL.isSet(existing.accessFlags)) {
            Logger.getLogger("SpotifyScrollLock").warning("Skipping $name on ${existing.definingClass} (0 local registers)")
            return
        }
        Logger.getLogger("SpotifyScrollLock").info(
            "Synthesizing override $name(${params.joinToString("")}) on ${target.type} (ancestor ${existing.definingClass} has 0 locals)",
        )
    } else if (!synthesizeIfMissing) {
        return
    }

    val superCls = existing?.definingClass ?: target.superclass ?: "Landroid/view/ViewGroup;"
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

/**
 * Hooks AndroidX NestedScrollingParent2.onStartNestedScroll(View, View, int, int)Z by structural
 * signature (R8 renames and marks it `public final` with 0 local registers on NestedScrollView).
 * Never synthesizes an invalid invoke-super to framework ViewGroup/ScrollView.
 */
private fun BytecodePatchContext.hookNestedScrollingParent2Start(target: MutableClass) {
    val params = listOf(VIEW_DESC, VIEW_DESC, "I", "I")
    var cur: String? = target.type
    var ownerType: String? = null
    var existing: MutableMethod? = null
    while (cur != null) {
        val def = classDefByOrNull(cur) ?: break
        val candidates = def.methods.filter {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == params &&
                it.implementation != null
        }
        val hit = candidates.firstOrNull { it.name == "onStartNestedScroll" }
            ?: candidates.singleOrNull()
        if (hit != null) {
            ownerType = def.type
            existing = mutableClassDefBy(def).methods.first {
                it.name == hit.name &&
                    it.returnType == "Z" &&
                    it.parameterTypes.map(CharSequence::toString) == params
            }
            break
        }
        cur = def.superclass
    }
    if (existing == null || ownerType == null) return

    if (existing.localRegisterCount() >= 1) {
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
        Logger.getLogger("SpotifyScrollLock").info("Hooked 4-arg NestedScrollingParent2 ${existing.name} on $ownerType")
        return
    }

    // R8 compiles NestedScrollView.onStartNestedScroll(View, View, int, int)Z as `public final` with 0 locals:
    //   and-int/lit8 v0, p3, 0x2; if-eqz v0, :f; const/4 v0, 1; return v0; :f const/4 v0, 0; return v0
    val insns = existing.implementation!!.instructions.toList()
    val isAxesBit2Check = insns.size == 6 &&
        insns[0].opcode == Opcode.AND_INT_LIT8 &&
        (insns[0] as? TwoRegisterInstruction)?.registerB == 3 &&
        (insns[0] as? NarrowLiteralInstruction)?.narrowLiteral == 2 &&
        insns[1].opcode == Opcode.IF_EQZ &&
        insns[2].opcode == Opcode.CONST_4 &&
        (insns[2] as? NarrowLiteralInstruction)?.narrowLiteral == 1 &&
        insns[3].opcode == Opcode.RETURN &&
        insns[4].opcode == Opcode.CONST_4 &&
        (insns[4] as? NarrowLiteralInstruction)?.narrowLiteral == 0 &&
        insns[5].opcode == Opcode.RETURN

    if (isAxesBit2Check) {
        val ownerCls = mutableClassDefBy(ownerType)
        val replacement = ImmutableMethod(
            ownerType,
            existing.name,
            params.map { ImmutableMethodParameter(it, null, null) },
            "Z",
            existing.accessFlags,
            existing.annotations,
            existing.hiddenApiRestrictions,
            MutableMethodImplementation(6),
        ).toMutable()
        replacement.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $SCROLL_LOCK_CLASS->shouldBlock($VIEW_DESC)Z
                move-result v0
                if-eqz v0, :pass_scroll
                const/4 v0, 0x0
                return v0
                :pass_scroll
                and-int/lit8 v0, p3, 0x2
                if-eqz v0, :ret_false
                const/4 v0, 0x1
                return v0
                :ret_false
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
        ownerCls.methods.remove(existing)
        ownerCls.methods.add(replacement)
        Logger.getLogger("SpotifyScrollLock").info(
            "Hooked 0-local final 4-arg NestedScrollingParent2 ${existing.name} on $ownerType with widened locals",
        )
        return
    }

    if (ownerType != target.type && !AccessFlags.FINAL.isSet(existing.accessFlags)) {
        val synth = ImmutableMethod(
            target.type,
            existing.name,
            params.map { ImmutableMethodParameter(it, null, null) },
            "Z",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(6),
        ).toMutable()
        synth.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $SCROLL_LOCK_CLASS->shouldBlock($VIEW_DESC)Z
                move-result v0
                if-eqz v0, :pass_scroll
                const/4 v0, 0x0
                return v0
                :pass_scroll
                invoke-super/range { p0 .. p4 }, $ownerType->${existing.name}(${params.joinToString("")})Z
                move-result v0
                return v0
            """.trimIndent(),
        )
        target.methods.add(synth)
        Logger.getLogger("SpotifyScrollLock").info(
            "Synthesized override 4-arg NestedScrollingParent2 ${existing.name} on ${target.type}",
        )
    } else {
        Logger.getLogger("SpotifyScrollLock").warning(
            "Skipping 0-local 4-arg NestedScrollingParent2 ${existing.name} on $ownerType (unsupported body shape)",
        )
    }
}
