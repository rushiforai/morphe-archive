package app.voidhack.patches.applemusic.shared

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val appleMusicAutoExtension = bytecodePatch {
    extendWith("extensions/applemusic/auto.mpe")
}

internal val appleMusicFontExtension = bytecodePatch {
    dependsOn(appleMusicLibraryBindings)
    extendWith("extensions/applemusic/font.mpe")
}

internal val appleMusicGlassExtension = bytecodePatch {
    dependsOn(appleMusicLibraryBindings)
    extendWith("extensions/applemusic/glass.mpe")
}

internal val appleMusicNavigationExtension = bytecodePatch {
    dependsOn(appleMusicLibraryBindings)
    extendWith("extensions/applemusic/navigation.mpe")

    execute {
        bindScrollListener()
    }
}

internal val appleMusicNowPlayingExtension = bytecodePatch {
    dependsOn(appleMusicLibraryBindings)
    extendWith("extensions/applemusic/nowplaying.mpe")
}

internal val appleMusicTabletExtension = bytecodePatch {
    dependsOn(appleMusicLibraryBindings)
    extendWith("extensions/applemusic/tablet.mpe")
}

internal val appleMusicLyricsExtension = bytecodePatch {
    dependsOn(appleMusicLibraryBindings)
    extendWith("extensions/applemusic/lyrics.mpe")
}

internal val appleMusicKuromojiExtension = bytecodePatch {
    dependsOn(appleMusicLyricsExtension)
    extendWith("extensions/applemusic/kuromoji.mpe")
}

internal val appleMusicQualityExtension = bytecodePatch {
    dependsOn(appleMusicLibraryBindings)
    extendWith("extensions/applemusic/quality.mpe")
}

internal val appleMusicSingExtension = bytecodePatch {
    dependsOn(appleMusicLibraryBindings)
    extendWith("extensions/applemusic/sing.mpe")
}

internal val appleMusicPlaybackExtension = bytecodePatch {
    dependsOn(appleMusicLibraryBindings)
    extendWith("extensions/applemusic/playback.mpe")
}

internal val appleMusicLibraryToolsExtension = bytecodePatch {
    dependsOn(appleMusicLibraryBindings)
    extendWith("extensions/applemusic/library-tools.mpe")
}

internal val appleMusicSmartPlaylistsExtension = bytecodePatch {
    dependsOn(appleMusicLibraryBindings)
    extendWith("extensions/applemusic/smart-playlists.mpe")
}

internal val appleMusicRecommendationsExtension = bytecodePatch {
    dependsOn(appleMusicLibraryBindings)
    extendWith("extensions/applemusic/recommendations.mpe")
}

internal val appleMusicDiscordExtension = bytecodePatch {
    dependsOn(appleMusicLibraryBindings)
    extendWith("extensions/applemusic/discord.mpe")
}

private fun BytecodePatchContext.bindScrollListener() {
    // Match the adapter to Apple Music's obfuscated listener class and callbacks.
    val recycler = classDefBy("Landroidx/recyclerview/widget/RecyclerView;")
    val listenerType = recycler.methods.single { it.name == "setOnScrollListener" }.parameterTypes.single().toString()
    val callbacks = classDefBy(listenerType).methods
    val listener = mutableClassDefBy("Lapp/voidhack/extension/applemusic/menus/BottomBarScrollListener;")
    listener.setSuperClass(listenerType)
    listener.methods.single { it.name == "<init>" }.replaceInstruction(0, "invoke-direct {p0}, $listenerType-><init>()V")
    for (name in listOf("onScrolled", "onScrollStateChanged")) {
        val callback = listener.methods.single { it.name == name }
        val native = callbacks.single { it.parameterTypes == callback.parameterTypes && it.returnType == "V" }
        listener.methods.remove(callback)
        callback.setName(native.name)
        listener.methods.add(callback)
    }
    for (operation in listOf("add", "remove")) {
        val native = recycler.methods.single { method ->
            method.parameterTypes == listOf(listenerType) && method.returnType == "V" &&
                method.implementation?.instructions?.any { instruction ->
                    val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    call?.name == operation && call.parameterTypes == listOf("Ljava/lang/Object;")
                } == true
        }
        val bridge = listener.methods.single { it.name == operation }
        val index = bridge.instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "${operation}OnScrollListener"
        }
        check(index >= 0) { "Missing RecyclerView $operation listener bridge" }
        bridge.replaceInstruction(index, "invoke-virtual {p1, p0}, $native")
    }
}
