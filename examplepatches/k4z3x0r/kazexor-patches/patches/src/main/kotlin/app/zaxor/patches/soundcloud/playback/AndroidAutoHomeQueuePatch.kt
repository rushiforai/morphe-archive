// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/AndroidAutoHomeQueuePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Android Auto Home SDUI & Up Next Queue Export
// Portions derived from johninnld/nl-morphe-patches and longthree1/morphe-patches (GPL-3.0).

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.HOME_SECTIONS_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.QUEUE_EXPORT_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SDUI_MAPPER_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.isInterfaceType
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val CONTINUATION = "Lkotlin/coroutines/Continuation;"
private const val SECTIONS_SERVICE = "${SC_ROOT}sdui/data/SDUIService;"
private const val DEFAULT_SECTIONS_SERVICE = "${SC_ROOT}sdui/data/DefaultSDUIService;"
private const val SERVICE_FACTORY = "${SC_ROOT}sdui/wiring/SDUIModule_Companion_ProvidesSDUIServiceFactory;"
private const val DISCOVERY_ENTRY = "${SC_ROOT}playback/mediabrowser/impl/entries/DiscoveryCatalogEntry;"
private const val ITEM_BUILDER = "${SC_ROOT}playback/mediabrowser/impl/MediaItemBuilder;"
private const val MEDIA_ITEM = "Landroid/support/v4/media/MediaBrowserCompat\$MediaItem;"
private const val MEDIA_COLLECTION = "${SC_ROOT}foundation/media/MediaCollection;"
private const val SINGLE = "Lio/reactivex/rxjava3/core/Single;"
private const val SINGLE_JUST = "Lio/reactivex/rxjava3/internal/operators/single/SingleJust;"

@Suppress("unused")
val androidAutoHomeQueuePatch = patch(
    name = "Home & Up Next in Android Auto",
    description = "Populates the Android Auto Home tab from SoundCloud's phone SDUI Home and exports the real Up Next playback queue with direct item selection, falling back safely to stock car Home if unavailable.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.ANDROID_AUTO_HOME_QUEUE)

        if (classDefBy(MEDIA_COLLECTION).methods.none { it.name == "<clinit>" && "discover" in it.stringConstants() }) {
            throw PatchException("SoundCloud discovery MediaCollection changed")
        }

        val queryParameters = listOf(STRING, STRING, "Ljava/lang/Integer;", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;")
        val homeQuery = classDefBy(DEFAULT_SECTIONS_SERVICE).methods.filter {
            it.returnType == OBJECT && it.parameterTypes.map(CharSequence::toString) == queryParameters
        }.singleOrNull()?.name ?: throw PatchException("SoundCloud phone Home SDUI query not found")

        if (classDefBy(SECTIONS_SERVICE).methods.none {
                it.name == homeQuery && it.parameterTypes.map(CharSequence::toString) == queryParameters
            }
        ) {
            throw PatchException("SoundCloud SDUIService does not declare $homeQuery")
        }

        bindSduiHomeModels()
        bindQueueExport()

        fun builderMethod(vararg params: String) = classDefBy(ITEM_BUILDER).methods.filter {
            it.returnType == MEDIA_ITEM && it.parameterTypes.map(CharSequence::toString) == params.toList()
        }.singleOrNull()?.name ?: throw PatchException("SoundCloud MediaItemBuilder signature changed")

        val playable = builderMethod(STRING, STRING, STRING, STRING)
        val browsable = builderMethod(STRING, STRING, STRING, STRING, "Z")

        val home = mutableClassDefBy(HOME_SECTIONS_CLASS)
        fun bridge(name: String, body: String) = home.methods.single { it.name == name }.addInstructions(0, body.trimIndent())
        home.methods.removeAll { it.name == "queryHome" }
        home.methods.add(
            MutableMethod(
                ImmutableMethod(
                    HOME_SECTIONS_CLASS,
                    "queryHome",
                    listOf(OBJECT, CONTINUATION).map { ImmutableMethodParameter(it, emptySet(), null) },
                    OBJECT,
                    AccessFlags.STATIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList()),
                ),
            ).apply {
                addInstructions(
                    0,
                    """
                        check-cast p0, $SECTIONS_SERVICE
                        check-cast p1, Lkotlin/coroutines/jvm/internal/ContinuationImpl;
                        const/4 v0, 0x0
                        invoke-interface { p0, v0, v0, v0, p1 }, $SECTIONS_SERVICE->$homeQuery($STRING${STRING}Ljava/lang/Integer;Lkotlin/coroutines/jvm/internal/ContinuationImpl;)$OBJECT
                        move-result-object v0
                        return-object v0
                    """.trimIndent(),
                )
            },
        )
        bridge(
            "playable",
            """
                check-cast p0, $ITEM_BUILDER
                invoke-virtual/range { p0 .. p4 }, $ITEM_BUILDER->$playable($STRING$STRING$STRING$STRING)$MEDIA_ITEM
                move-result-object v0
                return-object v0
            """,
        )
        bridge(
            "browsable",
            """
                check-cast p0, $ITEM_BUILDER
                invoke-virtual/range { p0 .. p5 }, $ITEM_BUILDER->$browsable($STRING$STRING$STRING${STRING}Z)$MEDIA_ITEM
                move-result-object v0
                return-object v0
            """,
        )

        mutableClassDefBy(SERVICE_FACTORY).methods.single { it.name == "<init>" }.apply {
            val hooked = app.zaxor.patches.shared.insertSafeReturnVoidHook(
                this,
                "invoke-static { p0 }, $HOME_SECTIONS_CLASS->setServiceProvider($OBJECT)V",
                "SoundCloud/SectionsServiceFactoryCtor",
                0,
            )
            if (hooked == 0) throw PatchException("SoundCloud SectionsService factory changed")
        }

        val entry = mutableClassDefBy(DISCOVERY_ENTRY)
        val builderField = entry.fields.singleOrNull { it.type == ITEM_BUILDER }
            ?: throw PatchException("SoundCloud DiscoveryCatalogEntry builder field changed")
        val load = entry.methods.singleOrNull {
            it.returnType == SINGLE && it.parameterTypes.map(CharSequence::toString) == listOf(STRING, "Z") &&
                "loadDiscoveryItems" in it.stringConstants()
        } ?: throw PatchException("SoundCloud DiscoveryCatalogEntry loader not found")

        if (load.implementation!!.registerCount < load.parameterTypes.size + 3) {
            throw PatchException("SoundCloud DiscoveryCatalogEntry loader lacks free registers")
        }
        load.addInstructionsWithLabels(
            0,
            """
                if-eqz p1, :zaxor_home
                const-string v0, "discovery"
                invoke-virtual { v0, p1 }, Ljava/lang/String;->equals($OBJECT)Z
                move-result v0
                if-eqz v0, :zaxor_original
                :zaxor_home
                iget-object v0, p0, $DISCOVERY_ENTRY->${builderField.name}:$ITEM_BUILDER
                invoke-static { v0 }, $HOME_SECTIONS_CLASS->load($OBJECT)Ljava/util/List;
                move-result-object v0
                if-eqz v0, :zaxor_original
                new-instance v1, $SINGLE_JUST
                invoke-direct { v1, v0 }, $SINGLE_JUST-><init>($OBJECT)V
                return-object v1
            """.trimIndent(),
            ExternalLabel("zaxor_original", load.getInstruction(0)),
        )
    }
}

private fun bindSduiHomeModels() {
    val models = mapOf(
        "ApiSDUIResponse" to setOf("homeSdui"),
        "ApiSDUIData" to setOf("sections"),
        "ApiSDUIMetadataResult" to setOf("result"),
        "ApiSDUISuggestionResult" to setOf("result"),
        "ApiSDUIEntity\$Track" to setOf("urn", "trackTitle", "trackArtworkUrlTemplate", "trackUser"),
        "ApiSDUIEntity\$Playlist" to setOf("urn", "playlistTitle", "playlistArtworkUrlTemplate", "playlistUser"),
        "ApiSDUIEntity\$User" to setOf("urn", "username", "avatarUrl", "userAvatarUrlTemplate"),
        "ApiSDUIEntity\$Repost" to setOf("target"),
    ) + listOf(
        "Carousel", "ContentWall", "Pair", "Suggestions", "UpdateCarousel", "RepostCarousel", "Gallery", "ListPreview", "SimpleList",
    ).associate { "ApiSDUISection\$$it" to setOf("title", "subtitle", "results") } + mapOf(
        "ApiSDUISection\$Single" to setOf("title", "subtitle", "result"),
        "ApiSDUISection\$ListPreview" to setOf("title", "subtitle", "main", "results"),
        "ApiSDUISection\$PromoCarousel" to setOf("title", "subtitle", "mainResult", "results"),
    )

    val body = StringBuilder("if-eqz p0, :missing\n")
    var index = 0
    for ((model, required) in models) {
        val type = "${SC_ROOT}sdui/data/apidata/$model;"
        val klass = classDefBy(type)
        val fields = mutableMapOf<String, FieldReference>()
        for (ctor in klass.methods.filter { it.name == "<init>" && it.implementation != null }) {
            val impl = ctor.implementation!!
            val words = ctor.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
            var register = impl.registerCount - words
            val properties = mutableMapOf<Int, String>()
            for (parameter in ctor.parameters) {
                val prop = parameter.annotations.singleOrNull { it.type == "Lcom/fasterxml/jackson/annotation/JsonProperty;" }
                    ?.elements?.singleOrNull { it.name == "value" }?.value as? StringEncodedValue
                if (prop != null) properties[register] = prop.value
                register += if (parameter.type == "J" || parameter.type == "D") 2 else 1
            }
            for (insn in impl.instructions) {
                val pair = insn as? TwoRegisterInstruction
                val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                if (insn.opcode == Opcode.IPUT_OBJECT && pair != null && ref?.definingClass == type) {
                    properties[pair.registerA]?.let { p ->
                        if (p in required && ref.type.startsWith("L")) fields[p] = ref
                    }
                } else if (insn.opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16) && pair != null) {
                    val p = properties[pair.registerB]
                    properties.remove(pair.registerA)
                    if (p != null) properties[pair.registerA] = p
                } else if (insn.opcode.setsRegister() && insn is OneRegisterInstruction) {
                    properties.remove(insn.registerA)
                }
            }
        }
        if (!fields.keys.containsAll(required)) {
            throw PatchException("SoundCloud SDUI fields changed: $model ${required - fields.keys}")
        }
        for (property in required) {
            val field = fields.getValue(property)
            val next = "next_${index++}"
            body.append(
                """
                    instance-of v0, p0, $type
                    if-eqz v0, :$next
                    const-string v1, "$property"
                    invoke-virtual { v1, p1 }, Ljava/lang/String;->equals($OBJECT)Z
                    move-result v0
                    if-eqz v0, :$next
                    move-object v0, p0
                    check-cast v0, $type
                    iget-object v0, v0, $field
                    return-object v0
                    :$next
                """.trimIndent(),
            ).append('\n')
        }
    }
    body.append(":missing\nconst/4 v0, 0x0\nreturn-object v0")

    val extension = mutableClassDefBy(SDUI_MAPPER_CLASS)
    extension.methods.removeAll { it.name == "value" }
    extension.methods.add(
        MutableMethod(
            ImmutableMethod(
                SDUI_MAPPER_CLASS,
                "value",
                listOf(OBJECT, STRING).map { ImmutableMethodParameter(it, emptySet(), null) },
                OBJECT,
                AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(4, emptyList(), emptyList(), emptyList()),
            ),
        ).apply { addInstructions(0, body.toString()) },
    )
}

private fun bindQueueExport() {
    val serviceType = "${SC_ROOT}playback/players/MediaService;"
    val providerType = "${SC_ROOT}playback/PlaybackMediaProvider;"
    val metadataType = "${SC_ROOT}playback/mediasession/MetadataOperations;"
    val itemType = "${SC_ROOT}foundation/playqueue/PlayQueueItem;"
    val managerType = "${SC_ROOT}features/playqueue/PlayQueueManager;"
    val controllerType = "${SC_ROOT}playback/DefaultPlaySessionController;"
    val adsType = "${SC_ROOT}ads/player/PlayerAdsController;"
    val callbackType = "Landroid/support/v4/media/session/MediaSessionCompat\$Callback\$MediaSessionCallbackApi21;"
    val compatType = "Landroid/support/v4/media/session/MediaSessionCompat;"

    fun field(owner: String, type: String) = classDefBy(owner).fields.singleOrNull { it.type == type }
        ?: throw PatchException("SoundCloud queue field changed: $owner $type")

    fun method(owner: String, result: String, vararg params: String) = classDefBy(owner).methods.singleOrNull {
        it.returnType == result && it.parameterTypes.map(CharSequence::toString) == params.toList()
    } ?: throw PatchException("SoundCloud queue method changed: $owner $result ${params.toList()}")

    fun dispatch(m: MethodReference) = if (isInterfaceType(m.definingClass)) "invoke-interface" else "invoke-virtual"

    val extension = mutableClassDefBy(QUEUE_EXPORT_CLASS)
    fun bridge(name: String, result: String, params: List<String>, locals: Int, code: String) {
        extension.methods.removeAll { it.name == name }
        extension.methods.add(
            MutableMethod(
                ImmutableMethod(
                    QUEUE_EXPORT_CLASS,
                    name,
                    params.map { ImmutableMethodParameter(it, emptySet(), null) },
                    result,
                    AccessFlags.STATIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(locals + params.size, emptyList(), emptyList(), emptyList()),
                ),
            ).apply { addInstructions(0, code.trimIndent()) },
        )
    }

    val provider = field(serviceType, "${SC_ROOT}playback/players/queue/MediaProvider;")
    val updates = field(serviceType, "${SC_ROOT}foundation/playqueue/PlayQueueUpdates;")
    val metadata = field(providerType, metadataType)
    bridge("provider", OBJECT, listOf(OBJECT), 1, "check-cast p0, $serviceType\niget-object v0, p0, $provider\nreturn-object v0")
    bridge("updates", OBJECT, listOf(OBJECT), 1, "check-cast p0, $serviceType\niget-object v0, p0, $updates\nreturn-object v0")
    bridge("metadata", OBJECT, listOf(OBJECT), 1, "check-cast p0, $providerType\niget-object v0, p0, $metadata\nreturn-object v0")

    val resolve = method(metadataType, "Lio/reactivex/rxjava3/core/Observable;", itemType)
    bridge(
        "resolveMetadata",
        OBJECT,
        listOf(OBJECT, OBJECT),
        1,
        """
            check-cast p0, $metadataType
            check-cast p1, $itemType
            ${dispatch(resolve)} { p0, p1 }, $resolve
            move-result-object v0
            return-object v0
        """,
    )
    val callbackSession = method(callbackType, compatType.removeSuffix(";") + "\$MediaSessionImplApi21;")
    bridge(
        "callbackSession",
        OBJECT,
        listOf(OBJECT),
        1,
        """
            check-cast p0, $callbackType
            ${dispatch(callbackSession)} { p0 }, $callbackSession
            move-result-object v0
            return-object v0
        """,
    )

    val select = method(controllerType, "V", itemType)
    val calls = select.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
    val ads = calls.single { it.definingClass == adsType && it.returnType == "V" && it.parameterTypes.isEmpty() }
    val move = calls.single {
        it.definingClass == managerType &&
            it.parameterTypes.map(CharSequence::toString) == listOf("I", "Z", "${SC_ROOT}foundation/domain/playqueue/RepeatMode;")
    }
    val save = calls.single { it.definingClass == managerType && it.returnType == "V" && it.parameterTypes.isEmpty() }
    val controllerField = field(providerType, "${SC_ROOT}playback/session/PlaySessionController;")
    val adsField = field(controllerType, adsType)
    val managerField = field(controllerType, managerType)
    val verifierType = "${SC_ROOT}features/playqueue/PlayQueueItemVerifier;"
    val connectionType = "${SC_ROOT}utilities/android/network/ConnectionHelper;"
    val providerManager = field(providerType, managerType)
    val verifier = field(managerType, verifierType)
    val connection = field(verifierType, connectionType)

    val managerCalls = classDefBy(managerType).methods.flatMap { m ->
        m.implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference } ?: emptyList()
    }.distinctBy { it.toString() }
    val connected = managerCalls.single { it.definingClass == connectionType && it.returnType == "Z" && it.parameterTypes.isEmpty() }
    val predicateShapes = setOf(listOf(OBJECT, "Z", "I"), listOf(OBJECT, "Z", "B"))
    val predicate = managerCalls.single { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) in predicateShapes }
    val predicateTag = classDefBy(managerType).methods.flatMap { m ->
        val insns = m.implementation?.instructions?.toList() ?: emptyList()
        insns.withIndex().mapNotNull { (idx, insn) ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            val call = insn as? FiveRegisterInstruction
            val prev = insns.getOrNull(idx - 1)
            if (ref == predicate && call != null && prev is NarrowLiteralInstruction && prev is OneRegisterInstruction && prev.registerA == call.registerF) {
                prev.narrowLiteral
            } else null
        }
    }.distinct().singleOrNull() ?: throw PatchException("SoundCloud queue eligibility predicate tag changed")

    bridge(
        "eligible",
        "Z",
        listOf(OBJECT, OBJECT),
        4,
        """
            check-cast p0, $providerType
            iget-object v0, p0, $providerManager
            iget-object v1, v0, $verifier
            iget-object v2, v1, $connection
            ${dispatch(connected)} { v2 }, $connected
            move-result v2
            const/16 v3, $predicateTag
            new-instance v0, ${predicate.definingClass}
            invoke-direct { v0, v1, v2, v3 }, $predicate
            invoke-interface { v0, p1 }, Lkotlin/jvm/functions/Function1;->invoke($OBJECT)$OBJECT
            move-result-object v0
            check-cast v0, Ljava/lang/Boolean;
            invoke-virtual { v0 }, Ljava/lang/Boolean;->booleanValue()Z
            move-result v0
            return v0
        """,
    )
    bridge(
        "selectPosition",
        "V",
        listOf(OBJECT, "I"),
        4,
        """
            check-cast p0, $providerType
            iget-object v0, p0, $controllerField
            check-cast v0, $controllerType
            iget-object v1, v0, $adsField
            ${dispatch(ads)} { v1 }, $ads
            iget-object v0, v0, $managerField
            const/4 v1, 0x1
            const/4 v2, 0x0
            ${dispatch(move)} { v0, p1, v1, v2 }, $move
            ${dispatch(save)} { v0 }, $save
            return-void
        """,
    )

    val service = mutableClassDefBy(serviceType)
    val session = field(serviceType, compatType)
    val create = service.methods.single { it.name == "onCreate" }
    create.addInstructions(
        create.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID },
        """
            move-object/from16 v1, p0
            iget-object v0, v1, $session
            invoke-static { v1, v0 }, $QUEUE_EXPORT_CLASS->attach($OBJECT$OBJECT)V
        """.trimIndent(),
    )
    service.methods.single { it.name == "onDestroy" }.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, $QUEUE_EXPORT_CLASS->detach($OBJECT)V",
    )
    app.zaxor.patches.soundcloud.shared.ensureMediaSessionPlaybackStateHooked()
    mutableClassDefBy(callbackType).methods.single { it.name == "onSkipToQueueItem" }.addInstruction(
        0,
        "invoke-static/range { p0 .. p2 }, $QUEUE_EXPORT_CLASS->select(${OBJECT}J)V",
    )
}
