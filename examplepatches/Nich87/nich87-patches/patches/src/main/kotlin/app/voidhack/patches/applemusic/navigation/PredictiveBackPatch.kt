package app.voidhack.patches.applemusic.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.voidhack.patches.applemusic.audio.AppleMusicAppOnCreate
import app.voidhack.patches.applemusic.nowplaying.bindPlayerSheetState
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicNavigationExtension
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val EXT = "Lapp/voidhack/extension/applemusic/predictiveback/PredictiveBack;"
private const val MUSIC = "Lcom/apple/android/music/"
private const val PACKAGE = "com.apple.android.music"
private const val VIEW = "Landroid/view/View;"
private const val CLICK_LISTENER = "Landroid/view/View\$OnClickListener;"

private object ToolbarUp : Fingerprint(
    name = "onClick", parameters = listOf(VIEW), returnType = "V",
    filters = listOf(methodCall(definingClass = "Landroid/view/Window\$Callback;", name = "onMenuItemSelected")),
    custom = { _, owner -> CLICK_LISTENER in owner.interfaces &&
        owner.instanceFields.any { it.type.startsWith("Landroidx/appcompat/widget/") } },
)

private class ComposeUp(up: MethodReference) : Fingerprint(
    name = "invoke", parameters = emptyList(), returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(parameters = listOf(VIEW), returnType = up.definingClass),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = up.definingClass, name = up.name, parameters = emptyList(),
            returnType = "Z", location = MatchAfterImmediately()),
        opcode(Opcode.SGET_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.RETURN_OBJECT, MatchAfterImmediately()),
    ),
)

private fun BytecodePatchContext.bindToolbarUp() {
    // The active tab's MenuProvider can consume android.R.id.home before MainActivity.
    ToolbarUp.method.apply {
        check(implementation!!.registerCount > 2)
        addInstructionsWithLabels(0, """
            invoke-static {p1, p0}, $EXT->toolbarUp($VIEW$CLICK_LISTENER)Z
            move-result v0
            if-eqz v0, :native
            return-void
        """, ExternalLabel("native", getInstruction(0)))
    }

    // Resolve navigateUp from that provider, then intercept only the default Compose
    // arrow's findNavController(view).navigateUp(). Custom callbacks stay native.
    val up = classDefBy("${MUSIC}common/fragment/NavHostContainerFragment\$b;").methods.single {
        it.parameterTypes == listOf("Landroid/view/MenuItem;") && it.returnType == "Z"
    }.implementation!!.instructions.mapNotNull {
        (it as? ReferenceInstruction)?.reference as? MethodReference
    }.single { it.returnType == "Z" && it.name != "isHidden" && it.parameterTypes.isEmpty() }
    val arrow = ComposeUp(up)
    val index = arrow.instructionMatches.first().index
    arrow.method.apply {
        val view = (instructions[index] as FiveRegisterInstruction).registerC
        // 7.1 reuses the view register for the controller. Only Unit is returned afterwards.
        val controller = if (view == 0) 1 else 0
        check(implementation!!.registerCount > controller)
        replaceInstruction(index + 1, "move-result-object v$controller")
        replaceInstruction(index + 2, "invoke-static {v$view, v$controller}, $EXT->composeUp(${VIEW}Ljava/lang/Object;)V")
    }
    mutableClassDefBy(EXT).methods.single { it.name == "navigateUp" }.addInstructions(0, """
        check-cast p0, ${up.definingClass}
        invoke-virtual {p0}, $up
    """)
}

// These are the declaring classes, including the shared implementations inherited by
// Settings and room pages. The extension filters concrete fragments at runtime.
private val PAGE_OWNERS = listOf(
    "${MUSIC}browse/TopChartRoomFragment;",
    "${MUSIC}browse/TopChartsFragment;",
    "${MUSIC}collection/mediaapi/fragment/AlbumFragment;",
    "${MUSIC}collection/mediaapi/fragment/PlaylistFragment;",
    "${MUSIC}collection/mediaapi/fragment/SelectPlaylistFragment;",
    "${MUSIC}collection2/fragment/AlbumPageFragment;",
    "${MUSIC}common/BaseActivityFragment;",
    "${MUSIC}download/fragment/DownloadingFragment;",
    "${MUSIC}groupings/EditorialGroupingViewFragment;",
    "${MUSIC}library/fragments/LibraryRecentlyAddedFragment;",
    "${MUSIC}library/fragments/LibraryShowsDetailBaseFragment;",
    "${MUSIC}library/fragments/LibraryShowsDetailFragment;",
    "${MUSIC}library3/LibraryDownloadsComposeContentFragment;",
    "${MUSIC}listennow/ListenNowRoomFragment;",
    "${MUSIC}lyrics/StaticLyricsFragment;",
    "${MUSIC}profiles/CuratorLabelFragment;",
    "${MUSIC}profiles2/ArtistFragment;",
    "${MUSIC}profiles2/ArtistInfoFragment;",
    "${MUSIC}replayinapp/ReplayRoomFragment;",
    "${MUSIC}room/BaseRoomFragment;",
    "${MUSIC}room/IdRoomFragment;",
    "${MUSIC}room/PaginatedPathRoomFragment;",
    "${MUSIC}room/PathRoomFragment;",
    "${MUSIC}shows/ShowsFragment;",
    "${MUSIC}social/fragments/SocialProfileFollowRequestsFragment;",
    "${MUSIC}social/fragments/SocialProfileFragment;",
    "${MUSIC}social/fragments/SocialProfileRoomFragment;",
    // The legacy preference base overrides onViewCreated and calls PreferenceFragmentCompat directly.
    "${MUSIC}settings/fragment/BasePreferenceFragment;",
)

// Keep third-party activities untouched. A clone changes the package, not Apple's classes.
private val predictiveBackManifest = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val activities = manifest.getElementsByTagName("activity")
            var foundMain = false
            for (index in 0 until activities.length) {
                val activity = activities.item(index) as Element
                val name = activity.getAttribute("android:name")
                val type = when {
                    name.startsWith('.') -> PACKAGE + name
                    '.' !in name -> "$PACKAGE.$name"
                    else -> name
                }
                if (!type.startsWith("$PACKAGE.")) continue
                activity.setAttribute("android:enableOnBackInvokedCallback", "true")
                if (type == "$PACKAGE.common.MainActivity" || type == "$PACKAGE.MainActivity") foundMain = true
            }
            check(foundMain) { "Apple Music main activity not found" }
        }
    }
}

@Suppress("unused")
val predictiveBackPatch = appleMusicBytecodePatch(
    name = "Predictive back gesture",
    description = "Slide back with a swipe, the Back button or the toolbar arrow. Swipe back to collapse Now Playing. Requires Android 14 or later.",
    default = false,
) {
    category("Navigation")
    dependsOn(appleMusicNavigationExtension)

    compatibleWith(appleMusicCompatibility)
    dependsOn(predictiveBackManifest)

    execute {
        bindPlayerSheetState(EXT)
        bindToolbarUp()
        PAGE_OWNERS.forEach { owner ->
            mutableClassDefBy(owner).methods.single {
                it.name == "onViewCreated" && it.parameterTypes == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                    it.returnType == "V" && it.implementation != null
            }.addInstruction(0, "invoke-static/range {p0 .. p1}, $EXT->opened(Ljava/lang/Object;Landroid/view/View;)V")
        }
        AppleMusicAppOnCreate.method.apply {
            val superCall = instructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
            check(superCall >= 0) { "Missing AppleMusicApplication super.onCreate." }
            addInstruction(superCall + 1, "invoke-static/range {p0 .. p0}, $EXT->init(Landroid/app/Application;)V")
        }
    }
}
