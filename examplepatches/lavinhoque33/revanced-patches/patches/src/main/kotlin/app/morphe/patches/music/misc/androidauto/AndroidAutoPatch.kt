/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3341
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-11-13: capture the selected-account catalog owner on supported versions only.
 *
 * Modified by lavinhoque33, 2026-10-24: ported to the RVX fork (fork extension, version check and utility
 * packages; skipped with a warning before YouTube Music 9.15, where the Android Auto classes differ).
 * Modified by lavinhoque33, 2026-11-10: resolve stored queues outside the media-session thread.
 * Modified by lavinhoque33, 2026-12-02: For You card, Settings tab, startup Home and tab detection.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.music.misc.androidauto

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.music.interaction.jam.addBridge
import app.morphe.patches.music.interaction.jam.decode
import app.morphe.patches.music.interaction.jam.implementsType
import app.morphe.patches.music.interaction.jam.installNativeAccessor
import app.morphe.patches.music.interaction.jam.p0Register
import app.morphe.patches.music.interaction.jam.resolveProto
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.sharedExtensionPatch
import app.morphe.patches.music.utils.playservice.is_9_15_or_greater
import app.morphe.patches.music.utils.playservice.is_9_20_or_greater
import app.morphe.patches.music.utils.playservice.versionCheckPatch
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.addSwitchPreference
import app.morphe.util.Utils.printWarn
import app.morphe.util.addFreeRegisters
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.cloneMutable
import app.morphe.util.findFreeRegister
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.returnEarly
import app.morphe.util.toPublicAccessFlags
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Element

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/music/patches/androidauto/AndroidAutoPatch;"
private const val ARTWORK_CLASS =
    "Lapp/morphe/extension/music/patches/androidauto/AndroidAutoDownloadsArtwork;"
private const val PHONE_BROWSE_CLIENT =
    $$"Lapp/morphe/extension/music/patches/androidauto/AndroidAutoPatch$PhoneBrowseClient;"
private const val PHONE_BROWSE_RESPONSE =
    $$"Lapp/morphe/extension/music/patches/androidauto/AndroidAutoPatch$PhoneBrowseResponse;"
private const val PHONE_BROWSE_TAB =
    $$"Lapp/morphe/extension/music/patches/androidauto/AndroidAutoPatch$PhoneBrowseTab;"
private const val GRID_RENDERER =
    $$"Lapp/morphe/extension/music/patches/androidauto/AndroidAutoPatch$GridRenderer;"
private const val BROWSE_REQUEST =
    $$"Lapp/morphe/extension/music/patches/androidauto/AndroidAutoPatch$BrowseRequest;"
private const val FOLDER_RELOAD =
    $$"Lapp/morphe/extension/music/patches/androidauto/AndroidAutoPatch$FolderReload;"
private const val PHONE_BROWSE_ITEM =
    $$"Lapp/morphe/extension/music/patches/androidauto/AndroidAutoPatch$PhoneBrowseItem;"
private const val PLAYBACK_CALLBACK =
    $$"Lapp/morphe/extension/music/patches/androidauto/AndroidAutoPatch$PlaybackCallback;"
private const val BROWSE_CACHE =
    $$"Lapp/morphe/extension/music/patches/androidauto/AndroidAutoPatch$BrowseCache;"
private const val MEDIA_ITEM_EXTRAS =
    $$"Lapp/morphe/extension/music/patches/androidauto/AndroidAutoPatch$MediaItemExtras;"
private const val MUSIC_BROWSER_SERVICE_CLASS =
    "Lcom/google/android/apps/youtube/music/mediabrowser/MusicBrowserService;"

// Constructor calls pass the MediaDescriptionCompat instance before the media ID and title.
private const val MEDIA_DESCRIPTION_MEDIA_ID_REGISTER_OFFSET = 1
private const val MEDIA_DESCRIPTION_TITLE_REGISTER_OFFSET = 2

// YTM uses the same data type for playlists and songs.
private const val TITLE_FIELD_NAME = "g"
private const val SUBTITLE_FIELD_NAME = "h"

private const val VERSION_WARNING = "Android Auto requires YouTube Music 9.15 or newer. Skipping."

private var downloadedArtworkProviderVerified = false

/** Read-only probe: rooted installations retain the stock manifest and provider paths. */
private val downloadedArtworkProviderPatch = resourcePatch {
    execute {
        downloadedArtworkProviderVerified = runCatching {
            val providerVerified = document("AndroidManifest.xml").use { manifest ->
                val packageName = manifest.getElementsByTagName("manifest").item(0)
                    .attributes.getNamedItem("package").nodeValue
                val providers = manifest.getElementsByTagName("provider")
                (0 until providers.length).any { index ->
                    val provider = providers.item(index) as Element
                    provider.getAttribute("android:name") ==
                            "com.google.android.apps.youtube.music.util.MusicFileProviderCompat" &&
                            provider.getAttribute("android:authorities") == "$packageName.fileprovider" &&
                            provider.getAttribute("android:exported") == "false" &&
                            provider.getAttribute("android:grantUriPermissions") == "true" &&
                            (0 until provider.childNodes.length).any { child ->
                                val metadata = provider.childNodes.item(child) as? Element
                                metadata?.getAttribute("android:name") == "android.support.FILE_PROVIDER_PATHS" &&
                                        metadata.getAttribute("android:resource") == "@xml/file_provider_paths"
                            }
                }
            }
            providerVerified && document("res/xml/file_provider_paths.xml").use { paths ->
                val roots = paths.getElementsByTagName("cache-path")
                (0 until roots.length).any { index ->
                    val root = roots.item(index) as Element
                    root.getAttribute("name") == "image_share_files" &&
                            root.getAttribute("path").trimEnd('/') == "image_share"
                }
            }
        }.getOrDefault(false)
    }
}

/**
 * Reuses YTM's phone requests and playback commands for Home, Library, and search in Android Auto.
 * Keeps native podcast folders in a Podcasts tab and refreshes folders after Library changes.
 */
@Suppress("unused")
val androidAutoPatch = bytecodePatch(
    name = "Android Auto",
    description = "Bypasses certificate checks and restores YouTube Music Home recommendations, Library collections " +
            "(including playlists), search and podcasts in Android Auto. Needs YouTube Music 9.15 or newer.",
) {
    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        versionCheckPatch,
        downloadedArtworkProviderPatch,
    )

    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    val useStockDownloadedPlaylistBuilder by booleanOption(
        key = "useStockDownloadedPlaylistBuilder",
        default = false,
        title = "Use stock downloaded-playlist command builder",
        description = "Diagnostic alternative to the verified sideloaded command bytes. Keeps the whole ordered queue.",
        required = true,
    )

    execute {
        if (!is_9_15_or_greater) {
            printWarn(VERSION_WARNING)
            return@execute
        }

        // No XML dependency: it needs Download in app or Play downloads locally, which Settings.java decides.
        addSwitchPreference(
            CategoryType.MISC,
            "morphe_music_android_auto_downloaded_playlists",
            "true",
        )

        // region Bypass certificate checks
        CheckCertificateFingerprint.method.returnEarly(true)

        // Devices with real Google Play services installed alongside microG crash inside
        // the Dynamite-based Google signature verifier (IllegalStateException:
        // "Missing DynamiteApplicationContext") before the fingerprint check above is
        // even evaluated.  Report "not Google-signed" immediately, without touching
        // Dynamite; authorization still succeeds via the fingerprint patch above.
        IsGoogleSignedFingerprint.method.returnEarly(false)

        // Assistant omits its driving mode hint while Android Auto projects; the phone is not in car UI mode then.
        AssistantBrowseUiModeFingerprint.let {
            val modeResult = it.instructionMatches.last()
            val register = modeResult.getInstruction<OneRegisterInstruction>().registerA
            it.method.addInstructions(
                modeResult.index + 1,
                """
                    invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->getAssistantBrowseUiMode(I)I
                    move-result v$register
                """
            )
        }

        patchDeviceFileArtworkUri()
        // endregion

        // A Bluetooth client's browse error must not replace the shared Android Auto player.
        val message = SessionErrorMessageFingerprint.matchOrNull()?.originalMethod
        val error = message?.let { setSessionErrorFingerprint(it).matchOrNull() }
            ?.instructionMatches?.last()?.getMethodCalled()
        if (error == null || AccessFlags.STATIC.isSet(error.accessFlags) ||
            (error.implementation?.registerCount ?: 0) !in 4..16) {
            printWarn("Android Auto: Bluetooth session error hook unavailable on this version.")
        } else {
            // PlaybackStateCompat.ERROR_CODE_PREMIUM_ACCOUNT_REQUIRED. Preserve every other session error.
            error.addInstructionsWithLabels(0, """
                const/4 v0, 0x4
                if-ne p1, v0, :set_error
                return-void
                :set_error
                nop
            """)
        }
        hookPlaylistsTitleMediaIds()
        patchPlaylistAccount()
        patchPhoneBrowseClient()
        patchPhoneBrowseResponses()
        val encodeCommandMediaIdMethod = patchPhoneBrowseItem()
        patchBrowseRequests()
        patchFolderRefresh()
        patchPlaylistMediaIdBuilder(encodeCommandMediaIdMethod)
        patchCommandEncoder(encodeCommandMediaIdMethod)
        patchSearch()
        patchSettingsTab()
        patchDownloadedPlaylistPlayback(encodeCommandMediaIdMethod, useStockDownloadedPlaylistBuilder == true)
        patchDownloadedArtwork()
    }
}

// region Identify the Playlists folder in Android Auto's Library

/** The Playlists folder has no fixed media ID, so recognize it by its translated title. */
private fun BytecodePatchContext.hookPlaylistsTitleMediaIds() {
    BuildMediaItemFingerprint.let {
        it.method.apply {
            // Capture the Playlists folder ID and title regardless of which branch creates it.
            it.instructionMatches.reversed().forEach { match ->
                val instructionStartRegister = match.getInstruction<RegisterRangeInstruction>().startRegister

                val mediaIdRegister = instructionStartRegister + MEDIA_DESCRIPTION_MEDIA_ID_REGISTER_OFFSET
                val titleRegister = instructionStartRegister + MEDIA_DESCRIPTION_TITLE_REGISTER_OFFSET

                addInstruction(
                    match.index,
                    "invoke-static/range { v$mediaIdRegister .. v$titleRegister }, " +
                            "$EXTENSION_CLASS->rememberPlaylistsTitleMatch(Ljava/lang/String;Ljava/lang/CharSequence;)V"
                )
            }
        }
    }
}

// endregion

// region Phone browse requests

/**
 * Reuses YTM's phone client for page and Library pagination requests.
 * Captures the client when MusicBrowserService starts so Android Auto can use it.
 */
private fun BytecodePatchContext.patchPhoneBrowseClient() {
    val (createPhoneBrowseRequestMethod, setRequestBrowseIdMethod, initializeTrackingMethod, sendPhoneBrowseRequestMethod) =
        PhoneBrowseRequestCallsFingerprint.instructionMatches.mapNotNull { match ->
            match.instruction.getReference<MethodReference>()
        }
    val phoneBrowseRequestType = createPhoneBrowseRequestMethod.returnType
    val phoneBrowseClientType = createPhoneBrowseRequestMethod.definingClass

    val phoneBrowseClientClass = mutableClassDefBy(phoneBrowseClientType)
    phoneBrowseClientClass.interfaces.add(PHONE_BROWSE_CLIENT)
    addPhoneBrowseRequestMethod(
        phoneBrowseClientClass,
        createPhoneBrowseRequestMethod,
        setRequestBrowseIdMethod,
        initializeTrackingMethod,
        sendPhoneBrowseRequestMethod,
    )
    addLibraryPaginationRequestMethod(
        phoneBrowseClientClass,
        phoneBrowseRequestType,
        sendPhoneBrowseRequestMethod,
    )
    hookMusicBrowserServiceDependency(
        phoneBrowseClientType,
        PHONE_BROWSE_CLIENT,
        "$EXTENSION_CLASS->setPhoneBrowseClient($PHONE_BROWSE_CLIENT)V",
    )
}

/**
 * Adds bridge methods to request phone pages by browse ID (YTM's page ID) or continuation token.
 * Both use YTM to create and send the request, then return its response future.
 */
private fun BytecodePatchContext.addPhoneBrowseRequestMethod(
    phoneBrowseClientClass: MutableClass,
    createPhoneBrowseRequestMethod: MethodReference,
    setRequestBrowseIdMethod: MethodReference,
    initializeTrackingMethod: MethodReference,
    sendPhoneBrowseRequestMethod: MethodReference,
) {
    phoneBrowseClientClass.addInterfaceMethod(
        interfaceMethod = findInterfaceMethod(
            PHONE_BROWSE_CLIENT,
            "patch_requestBrowse",
        ),
        registerCount = 4,
        instructions = """
            invoke-virtual { p0 }, $createPhoneBrowseRequestMethod
            move-result-object v0
            invoke-virtual { v0, p1 }, $setRequestBrowseIdMethod
            invoke-virtual { v0 }, $initializeTrackingMethod
            invoke-virtual { p0, v0, p2 }, $sendPhoneBrowseRequestMethod
            move-result-object v0
            return-object v0
        """
    )

    val continuationField = phoneBrowseContinuationFingerprint(createPhoneBrowseRequestMethod.returnType)
        .instructionMatches.last().instruction.getReference<FieldReference>()!!
    phoneBrowseClientClass.addInterfaceMethod(
        interfaceMethod = findInterfaceMethod(
            PHONE_BROWSE_CLIENT,
            "patch_requestBrowseContinuation",
        ),
        registerCount = 4,
        instructions = """
            invoke-virtual { p0 }, $createPhoneBrowseRequestMethod
            move-result-object v0
            iput-object p1, v0, $continuationField
            invoke-virtual { v0 }, $initializeTrackingMethod
            invoke-virtual { p0, v0, p2 }, $sendPhoneBrowseRequestMethod
            move-result-object v0
            return-object v0
        """
    )
}

// Library pagination requests

/** Adds a bridge to request Library pages using pagination commands from YTM's responses. */
private fun BytecodePatchContext.addLibraryPaginationRequestMethod(
    phoneBrowseClientClass: MutableClass,
    phoneBrowseRequestType: String,
    sendPhoneBrowseRequestMethod: MethodReference,
) {
    val getGridPaginationCommandsMethod = gridPaginationCommandsFingerprint(
        GridRendererItemsFingerprint.originalMethod,
    ).originalMethod

    // The pagination request accepts the command type created by getGridPaginationCommandsMethod.
    val paginationReaderReturnTypes =
        getGridPaginationCommandsMethod.instructions.asSequence()
            .mapNotNull { instruction -> instruction.getReference<MethodReference>() }
            .map { reference -> reference.returnType }
            .toSet()
    val createPaginationRequestMethod = classDefBy(phoneBrowseClientClass.type)
        .methods.singleOrNull { method ->
            method.returnType == phoneBrowseRequestType &&
                    method.parameterTypes.singleOrNull()?.toString() in paginationReaderReturnTypes
        } ?: throw PatchException("Could not resolve the Library pagination request method")
    val paginationCommandType = createPaginationRequestMethod
        .parameterTypes.single().toString()

    phoneBrowseClientClass.addInterfaceMethod(
        interfaceMethod = findInterfaceMethod(
            PHONE_BROWSE_CLIENT,
            "patch_requestLibraryPagination",
        ),
        registerCount = 3,
        instructions = """
            check-cast p1, $paginationCommandType
            invoke-virtual { p0, p1 }, $createPaginationRequestMethod
            move-result-object p1
            invoke-virtual { p0, p1, p2 }, $sendPhoneBrowseRequestMethod
            move-result-object p1
            return-object p1
        """
    )
}

// Obtain dependencies when YTM's media service starts

/**
 * Passes a YTM object to the extension when MusicBrowserService starts.
 *
 * @param providerReaderClass Limits the provider lookup to this class, if the type alone matches several providers.
 */
internal fun BytecodePatchContext.hookMusicBrowserServiceDependency(
    dependencyType: String,
    extensionInterface: String,
    setter: String,
    providerReaderClass: String? = null,
) {
    val providerCandidates =
        dependencyProviderFingerprint(dependencyType, providerReaderClass)
            .matchAll()
            .map { match ->
                val (providerFieldMatch, providerGetMatch) = match.instructionMatches
                val providerField = providerFieldMatch.instruction.getReference<FieldReference>()!!
                val providerGetMethod =
                    providerGetMatch.instruction.getReference<MethodReference>()!!
                providerField to providerGetMethod
            }
            .distinctBy { (field, _) -> field }
    // Several providers can create the same type. Select the one used when MusicBrowserService starts.
    val (onCreateMatch, providerField, providerGetMethod) = providerCandidates
        .mapNotNull { (providerField, providerGetMethod) ->
            browserServiceOnCreateFingerprint(
                MUSIC_BROWSER_SERVICE_CLASS,
                providerField.definingClass,
            ).matchOrNull()?.let { match ->
                Triple(match, providerField, providerGetMethod)
            }
        }
        .singleOrNull()
        ?: throw PatchException(
            "Could not resolve MusicBrowserService's provider for $dependencyType",
        )
    val mutableOnCreateMethod = onCreateMatch.method
    val generatedComponentReadIndex = onCreateMatch.instructionMatches.single { match ->
        val field = match.instruction.getReference<FieldReference>()
        match.instruction.opcode == Opcode.IGET_OBJECT && field?.type == providerField.definingClass
    }.index
    val generatedComponentRegister = mutableOnCreateMethod
        .getInstruction<TwoRegisterInstruction>(generatedComponentReadIndex)
        .registerA
    val dependencyRegister = mutableOnCreateMethod.findFreeRegister(
        generatedComponentReadIndex + 1,
        mutableOnCreateMethod.p0Register,
    )

    mutableOnCreateMethod.addInstructions(
        generatedComponentReadIndex + 1,
        """
            iget-object v$dependencyRegister, v$generatedComponentRegister, $providerField
            invoke-interface/range { v$dependencyRegister .. v$dependencyRegister }, $providerGetMethod
            move-result-object v$dependencyRegister
            check-cast v$dependencyRegister, $extensionInterface
            invoke-static/range { v$dependencyRegister .. v$dependencyRegister }, $setter
        """
    )
}

// endregion

// region Read Library responses

/**
 * The first phone Library response wraps its grid in tabs and sections.
 * Later responses can contain the grid directly or inside their first section.
 */
private fun BytecodePatchContext.patchPhoneBrowseResponses() {
    addPhoneBrowseResponseInterface()
    addPhoneBrowseTabInterface()
    addGridRendererInterface()
}

// Library pagination responses

/**
 * Reuses YTM's Library pagination parser without creating the phone's Library screen.
 * It reads the grid directly or from the first section. An unrecognized result returns null.
 */
private fun BytecodePatchContext.addPaginatedLibraryGridDecoder(
    decodePaginatedLibraryGridMethod: Method,
): Method {
    // YTM's pagination parser only needs response data, so copy it as a static method for Android Auto
    // without creating the object that manages the phone's Library screen.
    val clonedDecoderMethod = decodePaginatedLibraryGridMethod.cloneMutable(
        name = "patch_decodePaginatedLibraryGrid",
        accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        // The original method uses p0 for "this" and p1 for the response.
        // Keep an unused first argument so the copied code still finds the response in p1.
        parameters = listOf(
            ImmutableMethodParameter(decodePaginatedLibraryGridMethod.definingClass,
                null, null),
        ) + decodePaginatedLibraryGridMethod.parameters,
    )
    mutableClassDefBy(decodePaginatedLibraryGridMethod.definingClass).methods.add(
        clonedDecoderMethod,
    )
    return clonedDecoderMethod
}

// Read returned Library data

/**
 * Exposes YTM's Library readers and the response bytes needed to parse Home and collections.
 * The pagination getter uses YTM's parser copied by [addPaginatedLibraryGridDecoder].
 */
private fun BytecodePatchContext.addPhoneBrowseResponseInterface() {
    val getTabsMethod = PhoneBrowseResponseTabsFingerprint.originalMethod
    val decodePaginatedLibraryGridMethod = LibraryPaginationDecoderFingerprint.originalMethod

    val getLibraryPaginationResponseProtoMethod = Fingerprint(
        definingClass = getTabsMethod.definingClass,
        returnType = decodePaginatedLibraryGridMethod
            .parameterTypes.single().toString(),
        parameters = listOf(),
        custom = { method, _ ->
            !AccessFlags.STATIC.isSet(method.accessFlags)
        }
    ).method

    val paginatedLibraryGridDecoderMethod = addPaginatedLibraryGridDecoder(
        decodePaginatedLibraryGridMethod,
    )
    val phoneBrowseResponseClass = mutableClassDefBy(getTabsMethod.definingClass)
    phoneBrowseResponseClass.interfaces.add(PHONE_BROWSE_RESPONSE)
    val responseFields = getTabsMethod.instructions
        .mapNotNull { it.getReference<FieldReference>() }
        .filter { it.definingClass == phoneBrowseResponseClass.type }
        .distinct()
    val responseProto = responseFields.single { implementsType(it.type, "Lcom/google/protobuf/MessageLite;") }
    phoneBrowseResponseClass.addInterfaceMethod(
        findInterfaceMethod(PHONE_BROWSE_RESPONSE, "patch_responseBytes"), 1, """
            iget-object p0, p0, $responseProto
            invoke-virtual { p0 }, ${responseProto.type}->toByteArray()[B
            move-result-object p0
            return-object p0
        """,
    )
    installNativeAccessor(
        phoneBrowseResponseClass, "patch_getTabs", getTabsMethod,
        resultType = findInterfaceMethod(PHONE_BROWSE_RESPONSE, "patch_getTabs").returnType,
    )

    phoneBrowseResponseClass.addInterfaceMethod(
        interfaceMethod = findInterfaceMethod(
            PHONE_BROWSE_RESPONSE,
            "patch_getPaginatedLibraryGrid",
        ),
        registerCount = 2,
        instructions = """
            invoke-virtual { p0 }, $getLibraryPaginationResponseProtoMethod
            move-result-object p0
            const/4 v0, 0x0
            invoke-static { v0, p0 }, $paginatedLibraryGridDecoderMethod
            move-result-object p0
            check-cast p0, $GRID_RENDERER
            return-object p0
        """
    )
}

/** Exposes a phone tab's decoded section contents so the Library grid can be read. */
private fun BytecodePatchContext.addPhoneBrowseTabInterface() {
    val (getSectionListMethod, getSectionRenderersMethod) = PhoneBrowseTabContentsFingerprint
        .instructionMatches.filter { it.instruction.opcode == Opcode.INVOKE_VIRTUAL }
        .map { it.instruction.getReference<MethodReference>()!! }
    val phoneBrowseTabClass = mutableClassDefBy(getSectionListMethod.definingClass)
    phoneBrowseTabClass.interfaces.add(PHONE_BROWSE_TAB)
    phoneBrowseTabClass.addInterfaceMethod(
        interfaceMethod = findInterfaceMethod(
            PHONE_BROWSE_TAB,
            "patch_getSectionContents",
        ),
        registerCount = 1,
        instructions = """
            invoke-virtual { p0 }, $getSectionListMethod
            move-result-object p0
            if-eqz p0, :no_sections
            invoke-virtual { p0 }, $getSectionRenderersMethod
            move-result-object p0
            return-object p0
            :no_sections
            const/4 p0, 0x0
            return-object p0
        """
    )
}

/** Exposes Library item renderers and pagination commands from YTM's GridRenderer container. */
private fun BytecodePatchContext.addGridRendererInterface() {
    val getItemsMethod = GridRendererItemsFingerprint.originalMethod
    val getPaginationCommandsMethod = gridPaginationCommandsFingerprint(getItemsMethod).originalMethod
    // The getters below call these private methods from the GridRenderer class.
    listOf(getItemsMethod, getPaginationCommandsMethod).forEach { method ->
        mutableClassDefBy(method.definingClass).findMutableMethodOf(method).apply {
            accessFlags = accessFlags.toPublicAccessFlags()
        }
    }

    val gridRendererType = getItemsMethod.parameterTypes.single().toString()
    val gridRendererClass = mutableClassDefBy(gridRendererType)
    gridRendererClass.interfaces.add(GRID_RENDERER)
    mapOf("patch_getItems" to getItemsMethod, "patch_getPaginationCommands" to getPaginationCommandsMethod)
        .forEach { (name, getter) ->
            gridRendererClass.addInterfaceMethod(findInterfaceMethod(GRID_RENDERER, name), 1, """
                invoke-static { p0 }, $getter
                move-result-object p0
                return-object p0
            """)
        }
}

// endregion

// region Library items

/** Exposes Library playlist metadata and returns YTM's media ID encoder for playback. */
private fun BytecodePatchContext.patchPhoneBrowseItem(): MethodReference {
    // The field read after YTM's presence check identifies the class used for Library items.
    val phoneBrowseItemType = GridRendererItemsFingerprint
        .instructionMatches
        .single { match -> match.instruction.opcode == Opcode.IGET_OBJECT }
        .instruction
        .getReference<FieldReference>()!!
        .type
    val phoneBrowseItemFields = classDefBy(phoneBrowseItemType).instanceFields.toList()

    // Both phone thumbnail renderers must agree on the container and decoded thumbnail fields.
    val (artworkContainerField, thumbnailDetailsField) = phoneBrowseItemArtworkFingerprint(phoneBrowseItemType)
        .matchAll()
        .map { match ->
            match.instructionMatches.mapNotNull { it.instruction.getReference<FieldReference>() }
        }
        .distinct()
        .single()
    val titleField = phoneBrowseItemFields.single { it.name == TITLE_FIELD_NAME }
    val subtitleField = phoneBrowseItemFields.single { it.name == SUBTITLE_FIELD_NAME }
    if (artworkContainerField.type == titleField.type || titleField.type != subtitleField.type) {
        throw PatchException("Unexpected phone Browse item metadata fields")
    }

    val browseIdField = CreatePhoneBrowseRequestFingerprint.instructionMatches
        .single { match -> match.instruction.opcode == Opcode.IGET_OBJECT }
        .instruction
        .getReference<FieldReference>()
        ?: throw PatchException("Could not resolve the BrowseEndpoint browse ID field")
    // The native item builder encodes its command before converting its artwork.
    val (encodeCommandMatch, _, artworkUriMatch) =
        mediaDescriptionFingerprint(thumbnailDetailsField.type).instructionMatches
    val encodeCommandMediaIdMethod = encodeCommandMatch.instruction.getReference<MethodReference>()!!
    val createArtworkUriMethod = artworkUriMatch.instruction.getReference<MethodReference>()!!
    val itemCommandType = encodeCommandMediaIdMethod.parameterTypes.single().toString()
    // Both tap commands are read; resolvePlaylistBrowseId does not depend on their order.
    val commandFields = phoneBrowseItemFields.filter { it.type == itemCommandType }
    if (commandFields.size != 2) throw PatchException("Expected two phone item commands")

    val commandToBrowseEndpointMethod = browseEndpointFromCommandFingerprint(
        itemCommandType,
        browseIdField.definingClass,
    ).originalMethod

    val formatTextMethod = formatTextFingerprint(titleField.type).originalMethod

    val phoneBrowseItemClass = mutableClassDefBy(phoneBrowseItemType)
    phoneBrowseItemClass.interfaces.add(PHONE_BROWSE_ITEM)
    phoneBrowseItemClass.addPlaylistBrowseIdGetter(
        findInterfaceMethod(PHONE_BROWSE_ITEM, "patch_getPlaylistBrowseId"),
        commandFields[0],
        commandFields[1],
        commandToBrowseEndpointMethod,
        browseIdField,
    )
    phoneBrowseItemClass.addTextGetter(
        findInterfaceMethod(PHONE_BROWSE_ITEM, "patch_getTitle"),
        titleField,
        formatTextMethod,
    )
    phoneBrowseItemClass.addTextGetter(
        findInterfaceMethod(PHONE_BROWSE_ITEM, "patch_getSubtitle"),
        subtitleField,
        formatTextMethod,
    )
    addArtworkUriGetter(phoneBrowseItemClass, artworkContainerField, thumbnailDetailsField, createArtworkUriMethod)
    return encodeCommandMediaIdMethod
}

/** Reads both tap actions so conflicting playlist browse IDs can be rejected. */
private fun MutableClass.addPlaylistBrowseIdGetter(
    interfaceMethod: Method,
    firstCommandField: FieldReference,
    secondCommandField: FieldReference,
    commandToBrowseEndpointMethod: Method,
    browseIdField: FieldReference,
) {
    // YTM throws if the command does not open a page. collectPlaylistsFromGrid catches this and skips the item.
    addInterfaceMethod(
        interfaceMethod = interfaceMethod,
        registerCount = 4,
        instructions = """
            const/4 v0, 0x0
            iget-object v2, p0, $firstCommandField
            if-eqz v2, :check_second_command
            invoke-static { v2 }, $commandToBrowseEndpointMethod
            move-result-object v2
            iget-object v0, v2, $browseIdField

            :check_second_command
            const/4 v1, 0x0
            iget-object v2, p0, $secondCommandField
            if-eqz v2, :resolve_browse_id
            invoke-static { v2 }, $commandToBrowseEndpointMethod
            move-result-object v2
            iget-object v1, v2, $browseIdField

            :resolve_browse_id
            invoke-static { v0, v1 }, $EXTENSION_CLASS->resolvePlaylistBrowseId(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            return-object v0
        """
    )
}

// Read playlist titles and artwork

/** Titles and subtitles are stored as YTM text objects; use its formatter to read them. */
private fun MutableClass.addTextGetter(
    interfaceMethod: Method,
    textField: FieldReference,
    formatTextMethod: Method,
) {
    addInterfaceMethod(
        interfaceMethod = interfaceMethod,
        registerCount = 3,
        instructions = """
            iget-object v0, p0, $textField
            # No separate pronunciation text is needed for the title or subtitle.
            const/4 v1, 0x0
            invoke-static { v0, v1 }, $formatTextMethod
            move-result-object v0
            return-object v0
        """
    )
}

/** Uses YTM's artwork URI converter so Android Auto can load the phone item's thumbnail. */
private fun BytecodePatchContext.addArtworkUriGetter(
    itemClass: MutableClass,
    artworkContainerField: FieldReference,
    thumbnailDetailsField: FieldReference,
    createArtworkUriMethod: MethodReference,
) {
    val decodeArtworkPayloadMethod = decodeThumbnailFingerprint(
        artworkContainerField.type,
    ).originalMethod
    itemClass.addInterfaceMethod(
        interfaceMethod = findInterfaceMethod(
            PHONE_BROWSE_ITEM,
            "patch_getArtworkUri",
        ),
        registerCount = 2,
        instructions = """
            iget-object v0, p0, $artworkContainerField
            invoke-static { v0 }, $decodeArtworkPayloadMethod
            move-result-object v0
            if-eqz v0, :no_artwork
            check-cast v0, ${thumbnailDetailsField.definingClass}
            iget-object v0, v0, $thumbnailDetailsField
            invoke-static { v0 }, $createArtworkUriMethod
            move-result-object v0
            return-object v0
            :no_artwork
            const/4 v0, 0x0
            return-object v0
        """
    )
}

// endregion

// region Android Auto requests

private fun BytecodePatchContext.patchBrowseRequests() {
    val sendEmptyItemsMethod = SendEmptyMediaItemsFingerprint.originalMethod
    addBrowseRequestInterface(sendEmptyItemsMethod)
    addMediaItemExtrasInterface()
    hookBrowseRequest(
        sendEmptyItemsMethod.definingClass,
        sendEmptyItemsMethod.parameterTypes.first().toString(),
    )
}

/** Reads a root tab's extras, such as the flag that marks a promotion. */
private fun BytecodePatchContext.addMediaItemExtrasInterface() {
    val descriptionType = "Landroid/support/v4/media/MediaDescriptionCompat;"
    val mediaItemClass = mutableClassDefBy($$"Landroid/support/v4/media/MediaBrowserCompat$MediaItem;")
    val descriptionField = mediaItemClass.instanceFields.single { it.type == descriptionType }
    val extrasField = classDefBy(descriptionType).instanceFields.single { it.type == "Landroid/os/Bundle;" }

    mediaItemClass.interfaces.add(MEDIA_ITEM_EXTRAS)
    mediaItemClass.addInterfaceMethod(
        interfaceMethod = findInterfaceMethod(MEDIA_ITEM_EXTRAS, "patch_getExtras"),
        registerCount = 1,
        instructions = """
            iget-object p0, p0, ${descriptionField.definingClass}->${descriptionField.name}:${descriptionField.type}
            iget-object p0, p0, ${extrasField.definingClass}->${extrasField.name}:${extrasField.type}
            return-object p0
        """
    )
}

/** A missing MediaStore ID makes YTM build an invalid album art URI that stops Downloads from loading. */
private fun BytecodePatchContext.patchDeviceFileArtworkUri() {
    // Return null so YTM uses its default artwork.
    val artworkUriMethod = DeviceFileArtworkUriFingerprint.matchOrNull()?.method
    if (artworkUriMethod == null) {
        printWarn("Android Auto: could not find the device file artwork URI builder. Skipping the missing ID guard.")
        return
    }
    artworkUriMethod.addInstructionsWithLabels(
        0,
        """
            if-nez p0, :resume
            const/4 v0, 0x0
            return-object v0
            :resume
            nop
        """
    )
}

private fun BytecodePatchContext.addBrowseRequestInterface(
    sendEmptyItemsMethod: Method,
) {
    val requestType = sendEmptyItemsMethod.parameterTypes.first().toString()
    val requestClass = mutableClassDefBy(requestType)
    val requestFields = sendEmptyItemsMethod.instructions.asSequence()
        .mapNotNull { instruction -> instruction.getReference<FieldReference>() }
        .distinct()
        .toList()
    // YTM's "Invalid media id" log reads the requested Android Auto folder ID through these two fields.
    val requestedMediaIdHolderField = requestFields.single { field ->
        field.definingClass == requestType
    }
    val requestedMediaIdField = requestFields.single { field ->
        field.definingClass == requestedMediaIdHolderField.type && field.type == "Ljava/lang/String;"
    }
    skipCustomMediaIdDecoding(requestedMediaIdField)

    // YTM 9.15's one-argument overload forwards the list and null to this two-argument method.
    // Newer supported versions call it directly, so the patch can use the same method for all versions.
    val deliverItemsMethod = requestClass.methods.single { method ->
        method.returnType == "V" &&
                method.parameterTypes.size == 2 &&
                method.parameterTypes.first().toString() == "Ljava/util/List;" &&
                method.parameterTypes.last().toString().startsWith("L")
    }

    requestClass.interfaces.add(BROWSE_REQUEST)
    requestClass.addInterfaceMethod(
        interfaceMethod = findInterfaceMethod(
            BROWSE_REQUEST,
            "patch_getRequestedMediaId",
        ),
        registerCount = 1,
        instructions = """
            iget-object p0, p0, $requestedMediaIdHolderField
            iget-object p0, p0, $requestedMediaIdField
            return-object p0
        """
    )

    requestClass.addInterfaceMethod(
        interfaceMethod = findInterfaceMethod(
            BROWSE_REQUEST,
            "patch_deliverBrowseItems",
        ),
        registerCount = 3,
        instructions = """
            const/4 v0, 0x0
            invoke-virtual { p0, p1, v0 }, $deliverItemsMethod
            return-void
        """
    )
    hookBrowseResults(deliverItemsMethod)
}

/**
 * YTM cannot parse our custom media IDs; it logs a warning and returns null.
 * Skip that failed parse and return the same result.
 */
private fun BytecodePatchContext.skipCustomMediaIdDecoding(requestedMediaIdField: FieldReference) {
    val decodedMediaIdMethod = decodedMediaIdFingerprint(requestedMediaIdField.definingClass).method
    decodedMediaIdMethod.addInstructionsWithLabels(
        0,
        """
            iget-object v0, p0, $requestedMediaIdField
            invoke-static { v0 }, $EXTENSION_CLASS->isCustomMediaId(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :resume
            const/4 v0, 0x0
            return-object v0
            :resume
            nop
        """
    )
}

/** When the patch handles a page request, skip YTM's handler to avoid returning two results. */
private fun BytecodePatchContext.hookBrowseRequest(
    requestHandlerType: String,
    requestType: String,
) {
    val handlerFingerprint = browseRequestHandlerFingerprint(requestHandlerType, requestType)
    // The root fetch check is found by instruction index, so patch it before inserting at the start.
    patchPendingRootFetch(handlerFingerprint, requestHandlerType, requestType)

    handlerFingerprint.method.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->handleBrowseRequest($BROWSE_REQUEST)Z
            move-result v0
            if-eqz v0, :resume
            return-void
            :resume
            nop
        """
    )
}

/**
 * A root request asks YTM which tabs to show in Android Auto, such as Home and Library.
 * At startup, Android Auto can open two browse connections that each request the same tabs.
 * Queue the later request so it does not get an empty list while YTM is still loading the tabs.
 */
private fun BytecodePatchContext.patchPendingRootFetch(
    handlerFingerprint: Fingerprint,
    handlerType: String,
    requestType: String,
) {
    val handler = handlerFingerprint.method
    val (containsKey, moveResult, cacheBranch) = handlerFingerprint.instructionMatches
    val containsKeyCall = containsKey.getInstruction<FiveRegisterInstruction>()
    val fetchMapRegister = containsKeyCall.registerC
    val clientRegister = containsKeyCall.registerD
    val resultRegister = moveResult.getInstruction<OneRegisterInstruction>().registerA

    // The check returns a negative number when the request is queued; YTM must not handle it again.
    handler.addInstructionsWithLabels(
        cacheBranch.index,
        """
            if-gez v$resultRegister, :resume
            return-void
            :resume
            nop
        """
    )
    val checkRootFetchMethod = "$EXTENSION_CLASS->checkRootFetch(" +
            "Ljava/util/Map;Ljava/lang/Object;$BROWSE_REQUEST$BROWSE_CACHE)I"
    handler.replaceInstruction(
        containsKey.index,
        "invoke-static { v$fetchMapRegister, v$clientRegister, p1, p0 }, $checkRootFetchMethod"
    )

    val cachedBrowseMethod = cachedBrowseFingerprint(handlerType, requestType).originalMethod
    val handlerClass = mutableClassDefBy(handlerType)
    handlerClass.interfaces.add(BROWSE_CACHE)
    handlerClass.addInterfaceMethod(
        interfaceMethod = findInterfaceMethod(BROWSE_CACHE, "patch_sendCachedRoot"),
        registerCount = 3,
        instructions = """
            check-cast p1, $requestType
            invoke-virtual { p0, p1 }, $cachedBrowseMethod
            move-result v0
            return v0
        """
    )

    // YTM overwrites p0 during delivery, so the copy with a spare register keeps the fetch object.
    val rootLoadedMethod = RootLoadedFingerprint.instructionMatches.last().getMethodCalled()
    val delivery = rootLoadedMethod.addFreeRegisters(1).first
    delivery.addInstructionsAtControlFlowLabel(
        delivery.instructions.lastIndex,
        "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->finishRootFetch(Ljava/lang/Object;)V"
    )
}

// endregion

// region Android Auto connections and folder refresh

/** Reloads Android Auto folders after successful Library changes. */
private fun BytecodePatchContext.patchFolderRefresh() {
    // Android Auto requests folder updates through MediaBrowserServiceCompat.
    // MediaBrowserService.notifyChildrenChanged does not reach that connection, so refresh through the compat service.
    val serviceSuperclass = classDefBy(MUSIC_BROWSER_SERVICE_CLASS).superclass
        ?: throw PatchException("Could not resolve MusicBrowserService's superclass")
    val baseServiceType = classDefBy(serviceSuperclass).superclass
        ?: throw PatchException("Could not resolve the browser service base class above $serviceSuperclass")
    val reloadMethod = mediaBrowserReloadFingerprint(baseServiceType).originalMethod

    addRequestConnectionGetter(reloadMethod)
    addFolderReload(baseServiceType, reloadMethod)
    hookLibraryChangeCompletion()
}

/** Identifies the Android Auto connection so refreshes target the right folder subscription. */
private fun BytecodePatchContext.addRequestConnectionGetter(reloadMethod: Method) {
    val connectionType = reloadMethod.parameterTypes[1].toString()
    // YTM passes the Android Auto connection to the object that delivers the folder's contents.
    val folderResultConstructor = reloadMethod.instructions.asSequence()
        .mapNotNull { instruction -> instruction.getReference<MethodReference>() }
        .distinct()
        .single { method ->
            method.name == "<init>" && connectionType in method.parameterTypes
        }
    val folderResultClass = mutableClassDefBy(folderResultConstructor.definingClass)
    val resultConnectionField = folderResultClass.fields.single { field ->
        field.type == connectionType
    }

    val requestType =
        SendEmptyMediaItemsFingerprint.originalMethod.parameterTypes.first().toString()
    val requestClass = mutableClassDefBy(requestType)
    // The request can hold other result types; check for the result object that stores the Android Auto connection.
    val resultBaseType = folderResultClass.superclass
        ?: throw PatchException("Could not resolve the Android Auto folder result base class")
    val requestResultField = requestClass.fields.single { field ->
        field.type == resultBaseType
    }

    folderResultClass.accessFlags = folderResultClass.accessFlags.toPublicAccessFlags()
    resultConnectionField.accessFlags = resultConnectionField.accessFlags.toPublicAccessFlags()
    requestClass.addInterfaceMethod(
        interfaceMethod = findInterfaceMethod(
            BROWSE_REQUEST,
            "patch_getBrowserConnection",
        ),
        registerCount = 3,
        instructions = """
            iget-object v0, p0, $requestResultField
            instance-of v1, v0, ${folderResultClass.type}
            if-eqz v1, :unknown_connection
            check-cast v0, ${folderResultClass.type}
            iget-object v0, v0, $resultConnectionField
            return-object v0
            :unknown_connection
            # Without the connection, the patch cannot tell whether two requests update the same Android Auto folder.
            const/4 v0, 0x0
            return-object v0
        """
    )
}

/** Retains folder subscriptions so Library changes can reload them on the current Auto connection. */
private fun BytecodePatchContext.addFolderReload(
    baseServiceType: String,
    reloadMethod: Method,
) {
    val connectionType = reloadMethod.parameterTypes[1].toString()
    val baseServiceClass = mutableClassDefBy(baseServiceType)
    baseServiceClass.interfaces.add(FOLDER_RELOAD)
    baseServiceClass.addInterfaceMethod(
        interfaceMethod = findInterfaceMethod(
            FOLDER_RELOAD,
            "patch_reloadFolder",
        ),
        registerCount = 4,
        instructions = """
            check-cast p2, $connectionType
            invoke-virtual { p0, p1, p2, p3 }, $reloadMethod
            return-void
        """
    )
    val rememberSubscriptionMethod = "$EXTENSION_CLASS->rememberSubscription(" +
            FOLDER_RELOAD +
            "Ljava/lang/String;Ljava/lang/Object;)V"
    baseServiceClass.findMutableMethodOf(reloadMethod).addInstructions(
        0,
        """
            invoke-static/range { p0 .. p2 }, $rememberSubscriptionMethod
        """
    )
}

/** Refreshes Android Auto when a successful request changes the Library. */
private fun BytecodePatchContext.hookLibraryChangeCompletion() {
    val createRequestType = libraryChangeRequestFingerprint("playlist/create").originalMethod.definingClass
    val requestBaseType = classDefBy(createRequestType).superclass
        ?: throw PatchException("Could not resolve the Library request base class")
    val endpointOwnerType = classDefBy(requestBaseType).superclass
        ?: throw PatchException("Could not resolve the request endpoint's declaring class")

    // Callback and future requests both clear their serialized body after a successful response.
    val completionMethods = requestSuccessCallbackFingerprint(requestBaseType).matchAll()
        .map { match -> match.instructionMatches.first().instruction.getReference<MethodReference>()!! }
        .distinct()
    completionMethods.forEach { completionReference ->
        val completionMethod = requestCompletionFingerprint(completionReference).method
        val requestDataClass = classDefBy(completionMethod.definingClass)
        val requestField = requestDataClass.instanceFields.single { field -> field.type == requestBaseType }
        // Read the endpoint field used to build the request URL, rather than its obfuscated name.
        val endpointField = requestUrlFingerprint(requestDataClass.type, endpointOwnerType)
            .instructionMatches.first().instruction.getReference<FieldReference>()!!
        completionMethod.addInstructions(
            0,
            """
                iget-object v0, p0, $requestField
                iget-object v0, v0, $endpointField
                invoke-static { v0 }, $EXTENSION_CLASS->onRequestSucceeded(Ljava/lang/String;)V
            """
        )
    }
}

// endregion

// region Android Auto browse results

/** Adds Podcasts and applies Home and Library layout changes before results reach Android Auto. */
private fun hookBrowseResults(deliverItemsMethod: MutableMethod) {
    // YTM 9.15 lacks the size guard used by later versions; oversized results otherwise leave Auto loading.
    val sizeLimitInstructions = if (is_9_20_or_greater) "" else """
            invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->limitBrowseItems(Ljava/util/List;)Ljava/util/List;
            move-result-object p1
        """

    val handleBrowseResultMethod = "$EXTENSION_CLASS->handleBrowseResult(" +
            BROWSE_REQUEST +
            "Ljava/util/List;)Ljava/util/List;"

    val loadHomeMethod = "$EXTENSION_CLASS->loadHome(" +
        BROWSE_REQUEST + "Ljava/util/List;)Z"
    val loadOfflineRootMethod = "$EXTENSION_CLASS->loadOfflineRoot(" +
        BROWSE_REQUEST + "Ljava/util/List;)Z"
    // The optional limiter still needs p1 after the Home hook returns.
    val scratch = deliverItemsMethod.findFreeRegister(0, deliverItemsMethod.p0Register + 1)
    deliverItemsMethod.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p0 .. p1 }, $handleBrowseResultMethod
            move-result-object p1
            invoke-static/range { p0 .. p1 }, $loadOfflineRootMethod
            move-result v$scratch
            if-eqz v$scratch, :check_home
            return-void
            :check_home
            invoke-static/range { p0 .. p1 }, $loadHomeMethod
            move-result v$scratch
            if-eqz v$scratch, :native_delivery
            return-void
            :native_delivery
            $sizeLimitInstructions
            nop
        """
    )
}

// endregion

// region Playlist playback

/** Uses YTM's playlist playback command so selecting a playlist loads its queue. */
private fun BytecodePatchContext.patchPlaylistMediaIdBuilder(encodeCommandMediaIdMethod: MethodReference) {
    val commandType = encodeCommandMediaIdMethod.parameterTypes.single().toString()
    val createPlaybackCommandMethod = playlistPlaybackCommandFingerprint(commandType).originalMethod
    val buildCommandMethod = createPlaybackCommandMethod.instructions
        .mapNotNull { instruction -> instruction.getReference<MethodReference>() }
        .distinct()
        .single { method -> method.name == "build" && method.parameterTypes.isEmpty() }
    val patchClass = mutableClassDefBy(EXTENSION_CLASS)
    val stub = patchClass.methods.single { it.name == "createPlaylistMediaId" }
    val method = stub.addFreeRegisters(7).first
    method.addInstructions(
        0,
        """
            # No song ID; use the playlist ID and default playback options.
            const/4 v0, 0x0
            move-object v1, p0
            const/4 v2, 0x0
            const/4 v3, 0x0
            const/4 v4, 0x0
            const/4 v5, 0x0
            const/4 v6, 0x0
            invoke-static/range { v0 .. v6 }, $createPlaybackCommandMethod
            move-result-object v0
            invoke-virtual { v0 }, $buildCommandMethod
            move-result-object v0
            check-cast v0, $commandType
            invoke-static { v0 }, $encodeCommandMediaIdMethod
            move-result-object v0
            return-object v0
        """
    )
}

// endregion

/** Custom local IDs become stock sideloaded commands before the existing media-session decoder runs. */
private fun BytecodePatchContext.patchDownloadedPlaylistPlayback(
    encoder: MethodReference,
    useStockBuilder: Boolean,
) {
    val callback = Fingerprint(
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = "V",
        parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
        strings = listOf("MSC: onPlayFromMediaId(). appPkg: '%s' mediaId: '%s'"),
    ).methodOrNull
    if (callback == null) {
        printWarn("Android Auto downloaded playlists: media-session callback not found. Skipping local playlists.")
        return
    }
    if (!patchSignedOutDownloads()) return

    val callbackClass = mutableClassDefBy(callback.definingClass)
    callbackClass.interfaces.add(PLAYBACK_CALLBACK)
    runCatching { installAutoQueue() }.onFailure {
        printWarn("Android Auto ordered saved queue is unavailable on this version: ${it.message}")
    }
    callbackClass.methods.add(callback.cloneMutable(
        name = "rvxPlayFromMediaId",
        accessFlags = AccessFlags.PUBLIC.value,
    ))
    val playHook = "$EXTENSION_CLASS->onPlayFromMediaId(" +
            "${PLAYBACK_CALLBACK}Ljava/lang/String;Landroid/os/Bundle;)Ljava/lang/String;"
    callback.addInstructionsWithLabels(0, """
        invoke-static/range {p0 .. p2}, $playHook
        move-result-object p1
        if-nez p1, :native_auto_play
        return-void
        :native_auto_play
        nop
    """)
    mutableClassDefBy(EXTENSION_CLASS).methods.single {
        it.name == "downloadedPlaylistsSupported"
    }.returnEarly(true)

    if (!useStockBuilder) return
    val commandType = encoder.parameterTypes.single().toString()
    val builder = Fingerprint(
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
        returnType = commandType,
        parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "I", "Z"),
    ).matchOrNull()?.originalMethod
    if (builder == null) {
        printWarn("Android Auto downloaded playlists: stock command builder not found. Using command bytes.")
        return
    }

    val patchClass = mutableClassDefBy(EXTENSION_CLASS)
    val stub = patchClass.methods.single { it.name == "createDownloadedPlaylistMediaId" }
    stub.addFreeRegisters(4).first.addInstructions(0, """
        const-string v0, ""
        move-object v1, p0
        move v2, p1
        const/4 v3, 0x0
        invoke-static { v0, v1, v2, v3 }, $builder
        move-result-object v0
        invoke-static { v0 }, $encoder
        move-result-object v0
        return-object v0
    """)
    patchClass.methods.single { it.name == "useStockDownloadedPlaylistBuilder" }.returnEarly(true)
}

/** Reuses the verified stock FileProvider without changing the manifest retained by root installs. */
private fun BytecodePatchContext.patchDownloadedArtwork() {
    val extension = mutableClassDefBy(ARTWORK_CLASS)
    if (!downloadedArtworkProviderVerified) {
        printWarn("Android Auto downloaded covers: stock cache provider unavailable. Skipping covers.")
        return
    }
    val openFile = Fingerprint(
        name = "openFile",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = "Landroid/os/ParcelFileDescriptor;",
        parameters = listOf("Landroid/net/Uri;", "Ljava/lang/String;"),
        strings = listOf("Invalid mode: "),
        filters = listOf(
            methodCall(
                definingClass = "Landroid/os/ParcelFileDescriptor;",
                name = "open",
                parameters = listOf("Ljava/io/File;", "I"),
            ),
        ),
    ).methodOrNull
    if (openFile == null) {
        printWarn("Android Auto downloaded covers: stock file-open method unavailable. Skipping covers.")
        return
    }
    openFile.addInstruction(
        0,
        "invoke-static/range { p0 .. p2 }, $ARTWORK_CLASS->" +
                "onOpenFile(Landroid/content/ContentProvider;Landroid/net/Uri;Ljava/lang/String;)V",
    )
    extension.methods.single { it.name == "providerRoot" }.returnEarly("image_share_files")
}

/** Intercepts only the signed-out fall-through; stock account and recent-playback handling stays intact. */
private fun BytecodePatchContext.patchSignedOutDownloads(): Boolean {
    val requestType = SendEmptyMediaItemsFingerprint.originalMethod.parameterTypes.first().toString()
    val match = Fingerprint(
        returnType = "V",
        parameters = listOf(requestType),
        strings = listOf("MBS: onLoadChildren() called for recent playback (presumably from system.ui)"),
        filters = listOf(
            methodCall(opcode = Opcode.INVOKE_INTERFACE, parameters = emptyList(), returnType = "Z"),
            opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
            opcode(Opcode.IF_NEZ, location = MatchAfterImmediately()),
        ),
    ).matchOrNull()
    if (match == null) {
        printWarn("Android Auto downloaded playlists: signed-out browse gate not found. Skipping local playlists.")
        return false
    }

    val method = match.method
    val index = match.instructionMatches.last().index + 1
    val scratch = method.findFreeRegister(index)
    val request = method.requestRegisterAt(index)
    method.addInstructionsWithLabels(index, """
        invoke-static/range { v$request .. v$request }, $EXTENSION_CLASS->handleSignedOutBrowse($BROWSE_REQUEST)Z
        move-result v$scratch
        if-eqz v$scratch, :stock_signed_out
        return-void
        :stock_signed_out
        nop
    """)
    return true
}

/**
 * The register that still holds the request (the first parameter) at [index]. The stock code may reuse the
 * parameter register for another value, as YouTube Music 9.50 does, after copying the request elsewhere. That
 * copy is then the last `move-object` of the parameter before [index], and must be left untouched since.
 */
private fun Method.requestRegisterAt(index: Int): Int {
    val parameter = p0Register + 1
    val code = instructions.toList().take(index)

    fun writes(position: Int, register: Int): Boolean {
        val write = code[position] as? OneRegisterInstruction ?: return false
        return write.opcode.setsRegister() && write.registerA == register
    }

    if (code.indices.none { writes(it, parameter) }) return parameter

    val copy = code.indices.lastOrNull {
        val move = code[it]
        (move.opcode == Opcode.MOVE_OBJECT || move.opcode == Opcode.MOVE_OBJECT_FROM16) &&
                (move as TwoRegisterInstruction).registerB == parameter
    } ?: error("The browse request register is reused by the stock code")
    val register = (code[copy] as OneRegisterInstruction).registerA
    check((copy + 1 until code.size).none { writes(it, register) }) {
        "The copy of the browse request is overwritten before the signed-out gate"
    }
    return register
}

// region Methods added to YTM classes

/**
 * Connects the Java encodeCommand stub to YTM's command parser and Android Auto media ID encoder.
 * Command parsing uses YTM's generated protobuf registry.
 */
private fun BytecodePatchContext.patchCommandEncoder(encoder: MethodReference) {
    val command = resolveProto(encoder.parameterTypes.single().toString(), "Android Auto playback command")
    val patchClass = mutableClassDefBy(EXTENSION_CLASS)
    val stub = patchClass.methods.single { it.name == "encodeCommand" }
    val method = stub.addFreeRegisters(2).first
    method.addInstructions(0, """
        ${command.decode("p0", "v0")}
        invoke-static { v0 }, $encoder
        move-result-object v0
        return-object v0
    """)
}

internal fun BytecodePatchContext.findInterfaceMethod(
    interfaceType: String,
    name: String,
) = classDefBy(interfaceType).methods.singleOrNull { method -> method.name == name }
    ?: throw PatchException("Could not resolve $name in $interfaceType")

/** Copies the interface signature so calls reach the method added to the YTM class. */
internal fun MutableClass.addInterfaceMethod(
    interfaceMethod: Method,
    registerCount: Int,
    instructions: String,
) = addBridge(
    name = interfaceMethod.name,
    parameters = interfaceMethod.parameterTypes.map(CharSequence::toString),
    returnType = interfaceMethod.returnType,
    registers = registerCount,
    body = instructions,
)

// endregion
