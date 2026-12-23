package app.yydarlinker.patches.aicaptions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val BRIDGE = "${EXTENSION}host/NativeCaptionBridge;"
private const val SUPPORT = "${EXTENSION}host/CaptionAddonSupport;"
private const val LIST = "Ljava/util/List;"
private const val CANVAS = "Landroid/graphics/Canvas;"
private const val RENDERER = "Lcom/google/android/libraries/youtube/player/subtitles/ui/SubtitleWindowView;"
private const val COMMUNITY_CAPTIONS = "Lapp/morphe/extension/youtube/patches/captions/NekoCapPlayback;"

/**
 * Binds the stubs of the extension's `NativeCaptionBridge` to the obfuscated caption classes of YouTube and hooks the
 * native track flow. It runs once, after every selected patch has executed, because the hooks depend on which
 * features were asked for.
 *
 * Every class, field and method is found by its structure, never by its obfuscated name. When a structure is not
 * found exactly once the patching fails, instead of installing a hook that could crash YouTube.
 */
internal fun installNativeCaptionBridge() {
    NativeCaptionBridgeInstaller().install()
}

/** The obfuscated class of a caption track with the fields and the builder that the bridge needs. */
private class TrackModel(
    val track: ClassDef,
    val language: FieldReference,
    val vss: FieldReference,
    val url: FieldReference,
    /** The caption model's method that lists the tracks YouTube can translate. */
    val translatedList: Method,
    /** The caption track builder, read only for the videoId property of the caption model. */
    val builder: ClassDef,
)

private class NativeCaptionBridgeInstaller {
    private val bridge = mutableClassDefBy(BRIDGE)

    fun install() {
        val renderer = findNativeRenderer()
        val quickToggle = prepareCaptionQuickToggle()
        val model = findTrackModel()
        val selector = findTrackSelector(model.track)
        val owner = classDefBy(selector.definingClass)
        val (initializer, modelField) = findModelInitializer(owner, model)
        bindTrackAccessors(model)
        hookTrackApplied(model, selector, initializer)
        bindModelAccessors(model, owner, modelField)
        mutable(findNativeList(model)).hookOriginalTrackList()
        quickToggle()
        hookNativeDraw(renderer)
        hookNativeRendererAttach(renderer)
        hookCommunityCaptionOwnership()
        hookOfficialOutputIntent()
        hookFontSize()
        verifyHooks()
        publishFeatures()
    }

    private fun hookFontSize() {
        val type = "Lapp/morphe/extension/youtube/patches/captions/CaptionViewportPatch;"
        val viewport = classDefByOrNull(type) ?: return
        val scale = viewport.methods.singleOrNull {
            it.isStatic() && it.id() == "$type->scaleFontSize(Landroid/view/View;F)F"
        } ?: return
        val resolver = viewport.methods.singleOrNull {
            it.id() == "$type->resolvedFontSize(Landroid/view/View;F)F"
        } ?: return
        val ordinary = if (resolver.code().any { it.call()?.name == "fontPixels" }) 1 else 0
        val parents = mutableListOf<Method>()
        classDefForEach { owner ->
            if (owner.interfaces.any { it.endsWith("/CaptionPosition\$Viewport;") }) {
                parents.addAll(owner.methods.filter { method ->
                    !method.isStatic() && method.returnType == "F" &&
                        method.parameterNames() == listOf("F", "I", "I") &&
                        method.code().any { it.call()?.id() == "$type->normalizeHeight(Landroid/view/View;II)I" }
                })
            }
        }
        if (parents.isNotEmpty()) {
            val parent = parents.unique("native caption viewport font calculation")
            val body = parent.code()
            val exits = body.indices.filter { body[it].opcode == Opcode.RETURN }
            if (exits.isEmpty()) throw PatchException("AI captions: missing native viewport font return")
            val measure = mutable(parent)
            for (exit in exits.asReversed()) {
                val value = (body[exit] as OneRegisterInstruction).registerA
                measure.addInstructionsAtControlFlowLabel(exit, """
                    invoke-static/range {v$value .. v$value}, $BRIDGE->onViewportFont(F)V
                """)
            }
            measure.addInstructions(0, """
                invoke-static/range {p0 .. p0}, $BRIDGE->onViewportMeasure(Landroid/view/View;)V
            """)
        }
        bridge.bindStub("ordinaryFonts", 1, """
            const/4 v0, $ordinary
            return v0
        """)
        mutableClassDefBy(type).wrapStatic(scale, "aiCaptionScaleFontSize", 3, """
            invoke-static {p0, p1}, $type->aiCaptionScaleFontSize(Landroid/view/View;F)F
            move-result v0
            invoke-static {}, $BRIDGE->observeFont()Z
            move-result v1
            if-eqz v1, :done
            invoke-static {}, $type->useBilingualAppearance()Z
            move-result v1
            const/4 v2, $ordinary
            invoke-static {p0, p1, v0, v1, v2}, $BRIDGE->onFontSize(Landroid/view/View;FFZZ)V
            :done
            return v0
        """)
    }

    private fun hookOfficialOutputIntent() {
        val pkg = "Lapp/morphe/extension/youtube/patches/captions/"
        val type = pkg + "CaptionTracks;"
        val tracks = classDefByOrNull(type) ?: return
        val manager = pkg + "PreferredCaptionLanguagePatch\$SubtitleManagerInterface;"
        val track = pkg + "AutoTranslateCaptionsPatch\$CaptionTrackInterface;"
        val request = tracks.methods.filter {
            it.name == "requestOutput" && it.isStatic() && it.returnType == "Z" &&
                it.parameterNames() == listOf(manager, track, STRING)
        }
        request.unique("official output request")
        val reset = tracks.methods.filter {
            it.name == "clearRequestedOutput" && it.isStatic() && it.returnType == "V" &&
                it.parameterNames() == listOf(manager)
        }.unique("official output reset")
        val owner = mutableClassDefBy(type)
        owner.wrapStatic(request.single(), "aiCaptionRequestOutput", 1, """
            invoke-static {p0, p1, p2}, $type->aiCaptionRequestOutput($manager$track$STRING)Z
            move-result v0
            if-eqz v0, :done
            invoke-static {p0, p1, p2}, $BRIDGE->onOfficialOutputRequested($OBJECT$OBJECT$STRING)V
            :done
            return v0
        """)
        owner.wrapStatic(reset, "aiCaptionClearOutput", 0, """
            invoke-static {p0}, $type->aiCaptionClearOutput($manager)V
            invoke-static {p0}, $BRIDGE->onOfficialOutputCleared($OBJECT)V
            return-void
        """)
    }

    // region Discovery

    private fun findTrackModel(): TrackModel {
        val track = classDefByStrings("AUTO_TRANSLATE_CAPTIONS_OPTION")
            .map { classDefBy(it.type) }
            .filter { "Landroid/os/Parcelable;" in it.interfaces }
            .unique("caption model")
        val sentinel = track.methods
            .filter { it.returnType == "Z" && it.hasText("AUTO_TRANSLATE_CAPTIONS_OPTION") }
            .unique("auto-translate sentinel")
        // Up to 20.51 the sentinel compares the language through a getter of the track, not through the field.
        fun stringFields(method: Method) = method.code().mapNotNull { it.field() }
            .filter { it.definingClass == track.type && it.type == STRING }
        val language = (stringFields(sentinel).ifEmpty {
            // The sentinel can compare through a getter instead of reading the field directly.
            val getters = sentinel.code().mapNotNull { it.call() }
                .filter { it.definingClass == track.type && it.parameterTypes.isEmpty() && it.returnType == STRING }
                .map { it.id() }
            track.methods.filter { it.id() in getters }.flatMap { stringFields(it) }
        }).distinctBy { it.id() }.unique("language field")
        val vss = track.methods.filter { it.returnType == "Z" && it.hasText("t") }
            .flatMap { it.code().mapNotNull { instruction -> instruction.field() } }
            .filter { it.type == STRING }
            .distinctBy { it.id() }.unique("vss field")
        val translatedList = classDefByStrings("&tlang=")
            .flatMap { classDefBy(it.type).methods.toList() }
            .filter { it.hasText("&tlang=") && it.parameterTypes.isEmpty() && it.returnType == LIST }
            .unique("translated track list")
        val listCode = translatedList.code()
        val url = listCode.mapIndexedNotNull { index, instruction ->
            if (instruction.text() == "&tlang=") listCode.getOrNull(index - 2)?.field() else null
        }.filter { it.definingClass == track.type && it.type == STRING }.unique("signed source URL")

        val builderFactory = track.methods
            .filter { it.isStatic() && it.parameterTypes.isEmpty() && it.returnType.startsWith("L") && it.returnType != track.type }
            .unique("track builder factory")
        val builder = classDefBy(builderFactory.returnType)
        return TrackModel(track, language, vss, url, translatedList, builder)
    }

    /**
     * The manager's method that returns the track to start with, and the field of its caption model. From 21.23 a
     * private helper is split off a public wrapper; the model-ready initializer calls the one that is hooked.
     */
    private fun findModelInitializer(owner: ClassDef, model: TrackModel): Pair<Method, FieldReference> {
        val modelType = model.translatedList.definingClass
        val candidates = owner.methods.filter { it.parameterTypes.isEmpty() && it.returnType == model.track.type }
        // The official preferred-language patch adds further no-argument track helpers, so the model
        // field is read from the initializer that stores the model and calls the default selector.
        val initializer = owner.methods.filter { method ->
            method.returnType == "V" &&
                method.code().any { instruction ->
                    instruction.opcode == Opcode.IPUT_OBJECT && instruction.field()?.let { field ->
                        field.definingClass == owner.type && field.type == modelType
                    } == true
                } &&
                method.code().any { call -> candidates.any { it.id() == call.call()?.id() } }
        }.unique("caption model ready initializer")
        val called = candidates.filter { candidate -> initializer.code().any { it.call()?.id() == candidate.id() } }
        val fields = initializer.code().filter { it.opcode == Opcode.IPUT_OBJECT }
            .mapNotNull { it.field() }
            .filter { it.definingClass == owner.type && it.type == modelType }
            .distinctBy { it.id() }
        // An initializer can hold more than one model-shaped field (for example a default and the
        // current one). The default selector that the initializer calls reads the one in use.
        val modelField = fields.singleOrNull() ?: fields.filter { field ->
            called.any { candidate -> candidate.code().any { it.field()?.id() == field.id() } }
        }.unique("caption model field")
        called.unique("native default selector")
        return initializer to modelField
    }

    /** The method of the caption manager that selects a track for the "all captions" menu. */
    private fun findTrackSelector(track: ClassDef): Method {
        val log = "setSubtitleTrack name:%s languageCode:%s languageName:%s format:%d trackName:%s vssid:%s videoid:%s"
        val logged = classDefByStrings(log)
            .flatMap { classDefBy(it.type).methods.toList() }
            .filter { it.hasText(log) }

        // YouTube 21.20 removed the log string but kept the method: it is the manager's only instance method
        // (track, origin, reason) that builds the caption event (track, origin, reason, id).
        val selector = if (logged.isNotEmpty()) {
            logged.unique("all-menu track selection")
        } else {
            val found = mutableListOf<Method>()
            classDefForEach { candidate ->
                if (candidate.methods.none { it.parameterTypes.isEmpty() && it.returnType == track.type }) {
                    return@classDefForEach
                }
                for (method in candidate.methods) {
                    val types = method.parameterNames()
                    if (method.isStatic() || method.returnType != "V" || types.size != 3 ||
                        types[0] != track.type || types[2] != "I" || !types[1].startsWith("L")
                    ) {
                        continue
                    }
                    val buildsEvent = method.code().any { instruction ->
                        instruction.opcode == Opcode.INVOKE_DIRECT && instruction.call()?.let { call ->
                            call.name == "<init>" &&
                                call.parameterTypes.map { it.toString() } == listOf(track.type, types[1], "I", STRING)
                        } == true
                    }
                    if (buildsEvent) found.add(method)
                }
            }
            found.unique("all-menu track selection")
        }
        if (selector.parameterTypes.firstOrNull() != track.type || selector.isStatic() ||
            selector.returnType != "V" || selector.parameterTypes.size !in 2..3 ||
            (selector.parameterTypes.size == 3 && selector.parameterTypes[2] != "I")
        ) {
            throw PatchException("AI captions: unexpected native track selector")
        }
        return selector
    }

    /** The class of the native caption renderer; its `draw` is overridden to hide the native caption. */
    private fun findNativeRenderer(): MutableClass {
        val renderer = mutableClassDefBy(RENDERER)
        if (renderer.superclass == null || renderer.methods.any { it.name == "draw" && it.parameterNames() == listOf(CANVAS) }) {
            throw PatchException("AI captions: native draw override unavailable or already exists")
        }
        return renderer
    }

    /**
     * The caption model's list of the tracks of the video, without the translations. The official
     * Auto-translate patch also adds a no-argument List helper to this class, so the direct-tracks
     * getter is identified by its AUTO_TRANSLATE sentinel instead of "the other List method".
     */
    private fun findNativeList(model: TrackModel) = classDefBy(model.translatedList.definingClass).methods
        .filter {
            it.parameterTypes.isEmpty() && it.returnType == LIST && it.name != model.translatedList.name &&
                it.hasText("AUTO_TRANSLATE_CAPTIONS_OPTION")
        }
        .unique("native original track list")

    // endregion

    // region Bindings of stubs

    private fun mutable(method: Method): MutableMethod = mutableClassDefBy(method.definingClass).methods
        .filter { it.id() == method.id() }.unique("mutable method")

    private fun bindTrackAccessors(model: TrackModel) {
        fun read(field: FieldReference) =
            "check-cast p0, ${model.track.type}\niget-object v0, p0, ${field.id()}\nreturn-object v0"
        bridge.bindStub("language", 3, read(model.language))
        bridge.bindStub("vss", 3, read(model.vss))
        bridge.bindStub("url", 3, read(model.url))
    }

    /** The caption model of the manager, and the lists of tracks it holds. */
    private fun bindModelAccessors(model: TrackModel, owner: ClassDef, modelField: FieldReference) {
        val modelClass = classDefBy(model.translatedList.definingClass)
        val videoSetter = model.builder.methods
            .filter { it.parameterNames() == listOf(STRING) && it.returnType == "V" && it.hasText("Null videoId") }
            .unique("videoId builder setter")
        // The String of a caption event is a playback identifier, not a video ID: the video comes from the model
        // field that feeds the builder's videoId property.
        val videoField = modelClass.methods.flatMap { method ->
            val code = method.code()
            code.mapIndexedNotNull { index, instruction ->
                if (instruction.call()?.id() != videoSetter.id()) return@mapIndexedNotNull null
                val read = code.getOrNull(index - 1) as? TwoRegisterInstruction ?: return@mapIndexedNotNull null
                val call = instruction as? FiveRegisterInstruction ?: return@mapIndexedNotNull null
                val field = code[index - 1].field()
                if (code[index - 1].opcode == Opcode.IGET_OBJECT && call.registerCount == 2 &&
                    read.registerA == call.registerD && field?.definingClass == modelClass.type && field.type == STRING
                ) field else null
            }
        }.distinctBy { it.id() }.unique("caption model videoId provenance")

        val getter = mutableClassDefBy(modelClass.type).addPatchInterface(
            BRIDGE.removeSuffix(";") + "\$CaptionModel;",
            "patch_captionModelVideoId",
            videoField,
        )

        bridge.bindStub(
            "nativeModelVideo",
            3,
            """
                check-cast p0, ${owner.type}
                if-eqz p0, :no_model
                iget-object v0, p0, ${modelField.id()}
                if-eqz v0, :no_model
                invoke-virtual {v0}, ${getter.id()}
                move-result-object v0
                return-object v0
                :no_model
                const-string v0, ""
                return-object v0
            """,
        )

        fun listAccessor(method: Method) = """
            check-cast p0, ${owner.type}
            iget-object v0, p0, ${modelField.id()}
            if-nez v0, :model_ready
            const/4 v0, 0x0
            return-object v0
            :model_ready
            invoke-virtual {v0}, ${method.id()}
            move-result-object v0
            return-object v0
        """
        bridge.bindStub("nativeTracks", 3, listAccessor(findNativeList(model)))
    }

    // endregion

    // region Hooks into the app

    /** Preserves branches to the original return while observing its native list. */
    private fun MutableMethod.hookOriginalTrackList() {
        val returns = code().mapIndexedNotNull { index, instruction ->
            if (instruction.opcode == Opcode.RETURN_OBJECT) index to (instruction as OneRegisterInstruction).registerA else null
        }
        // Last first, so that the inserted instructions do not move the indexes that are still to be done.
        for ((index, register) in returns.reversed()) {
            addInstructionsAtControlFlowLabel(index, "invoke-static/range {v$register .. v$register}, $BRIDGE->onOriginalTrackList($LIST)V")
        }
    }

    /**
     * Reports the track that the manager committed. `setSubtitleTrack` is a user entry point, not the automatic
     * new-video path; its final event dispatcher is shared with the model-ready restoration. The committed track is
     * captured there (after Off, auto-caption and forced-track filtering), before the renderer starts.
     */
    private fun hookTrackApplied(model: TrackModel, selector: Method, initializer: Method) {
        val track = model.track
        val dispatcherRef = selector.code().mapNotNull { it.call() }.filter {
            it.definingClass == selector.definingClass && it.returnType == "V" && it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString().startsWith("L")
        }.distinctBy { it.id() }.unique("shared caption event dispatcher")
        val dispatcher = classDefBy(dispatcherRef.definingClass).methods
            .filter { it.id() == dispatcherRef.id() }.unique("caption event method")
        val event = classDefBy(dispatcher.parameterTypes.single().toString())

        fun eventField(type: String) = event.fields
            .filter { it.type == type && !AccessFlags.STATIC.isSet(it.accessFlags) && AccessFlags.PUBLIC.isSet(it.accessFlags) }
            .unique("caption event field $type")

        val eventRequested = eventField(track.type)
        val eventOrigin = eventField(selector.parameterTypes[1].toString())
        val eventReason = eventField("I")

        val code = dispatcher.code()
        val committed = code.filter { it.opcode == Opcode.IPUT_OBJECT }.mapNotNull { it.field() }
            .filter { it.definingClass == selector.definingClass && it.type == track.type }
            .distinctBy { it.id() }.unique("committed caption track")
        val committedField = Fingerprint(filters = listOf(fieldAccess(opcode = Opcode.IPUT_OBJECT, smali = committed.id())))
            .match(dispatcher).instructionMatches.single().getFieldAccessed()
        if (!AccessFlags.PUBLIC.isSet(committedField.accessFlags)) {
            throw PatchException("AI captions: committed track is not accessible")
        }
        val rendererIndex = code.indices.filter { index ->
            val call = code[index].call()
            call?.definingClass == selector.definingClass && call.returnType == "V" &&
                call.parameterTypes.map { it.toString() } == listOf(track.type, "Z")
        }.unique("caption renderer update")
        if (code.drop(rendererIndex).any { it.opcode == Opcode.IPUT_OBJECT && it.field()?.id() == committed.id() }) {
            throw PatchException("AI captions: track mutates after renderer update")
        }
        if (initializer.code().none { it.call()?.id() == dispatcherRef.id() }) {
            throw PatchException("AI captions: automatic model initializer does not share the dispatcher")
        }

        bridge.bindStub(
            "onNativeTrackApplied",
            6,
            """
                if-eqz p0, :done
                if-eqz p1, :done
                check-cast p0, ${selector.definingClass}
                check-cast p1, ${event.type}
                move-object v0, p0
                iget-object v1, p0, ${committed.id()}
                iget-object v2, p1, ${eventRequested.id()}
                iget-object v3, p1, ${eventOrigin.id()}
                iget v4, p1, ${eventReason.id()}
                invoke-static {p0}, $BRIDGE->nativeModelVideo($OBJECT)$STRING
                move-result-object v5
                invoke-static/range {v0 .. v5}, $BRIDGE->onNativeAppliedEvent($OBJECT$OBJECT$OBJECT${OBJECT}I$STRING)V
                :done
                return-void
            """,
        )

        val renderer = code[rendererIndex]
        val registers = renderer as? FiveRegisterInstruction ?: throw PatchException("AI captions: renderer invoke changed")
        if (renderer.opcode != Opcode.INVOKE_VIRTUAL || registers.registerCount != 3) {
            throw PatchException("AI captions: unexpected renderer update signature")
        }
        val eventRegister = dispatcher.implementation!!.registerCount - 1
        dispatcher.requireOriginalParametersAt(rendererIndex, eventRegister - 1, eventRegister)
        mutable(dispatcher).apply {
            addInstructionsAtControlFlowLabel(
                rendererIndex, "invoke-static/range {p0 .. p1}, $BRIDGE->onNativeTrackApplied($OBJECT$OBJECT)V",
            )
        }
    }

    /** Leave the native view and its track intact while the AI switch masks its draw. */
    private fun hookNativeDraw(renderer: MutableClass) {
        val draw = ImmutableMethod(
            renderer.type, "draw", listOf(ImmutableMethodParameter(CANVAS, null, null)),
            "V", AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(2),
        ).toMutable()
        draw.addInstructions(
            0,
            """
                invoke-static {}, $BRIDGE->suppressNativeDraw()Z
                move-result t0
                if-eqz t0, :original
                return-void
                :original
                invoke-super {p0, p1}, ${renderer.superclass}->draw($CANVAS)V
                return-void
            """.trimIndent(),
        )
        renderer.methods.add(draw)
    }

    private fun hookNativeRendererAttach(renderer: MutableClass) {
        val name = "onAttachedToWindow"
        val hook = "invoke-static/range {p0 .. p0}, $BRIDGE->onNativeRendererAttached(Landroid/view/View;)V"
        val existing = renderer.methods.singleOrNull { it.name == name && it.parameterTypes.isEmpty() }
        if (existing == null) {
            val attach = ImmutableMethod(
                renderer.type, name, emptyList(), "V", AccessFlags.PROTECTED.value, null, null,
                MutableMethodImplementation(1),
            ).toMutable()
            attach.addInstructions(0, "invoke-super {p0}, ${renderer.superclass}->$name()V\n$hook\nreturn-void")
            renderer.methods.add(attach)
        } else {
            val code = existing.code()
            val returns = code.indices.filter { code[it].opcode == Opcode.RETURN_VOID }
            if (returns.isEmpty()) throw PatchException("AI captions: native renderer attach has no return")
            val receiver = existing.implementation!!.registerCount - 1
            returns.forEach { existing.requireOriginalParametersAt(it, receiver) }
            for (index in returns.asReversed()) {
                existing.addInstructionsAtControlFlowLabel(index, hook)
            }
        }
    }

    private fun hookCommunityCaptionOwnership() {
        val community = classDefByOrNull(COMMUNITY_CAPTIONS) ?: return
        val activeType = COMMUNITY_CAPTIONS.removeSuffix(";") + "\$Active;"
        val active = community.fields.filter { it.type == activeType && AccessFlags.STATIC.isSet(it.accessFlags) }
            .unique("community caption session field")
        val writes = community.methods.flatMap { method ->
            method.code().mapIndexedNotNull { index, instruction ->
                if (instruction.opcode == Opcode.SPUT_OBJECT && instruction.field()?.id() == active.id()) {
                    method to index
                } else null
            }
        }
        val acquire = writes.filter { (method, _) -> method.name == "enable" && method.returnType == "Z" }
            .unique("community caption takeover")
        val release = writes.filter { (method, _) -> method.name == "clear" && method.returnType == "V" }
            .unique("community caption release")
        if (writes.size != 2) throw PatchException("AI captions: unexpected community caption session write")
        for ((value, site) in listOf(1 to acquire, 0 to release)) {
            val (method, index) = site
            mutable(method).addInstructions(index + 1, """
                const/4 t0, $value
                invoke-static {t0}, $BRIDGE->onCommunityCaptionOwnership(Z)V
            """)
        }
    }

    // endregion

    /** Every entry point that the extension expects from the patched app is called exactly once. */
    private fun verifyHooks() {
        val required = listOf("initialize", "onNativeTrackApplied", "onMenu", "observeMenuPath",
            "suppressNativeDraw", "onVideoTime", "onVideoId", "onPlayerType", "onTimedTextRequest",
            "onNativeCaptionButtonController", "onPlayerControlsVisibility")
        val counts = mutableMapOf<String, Int>()
        classDefForEach { app ->
            if (app.type.startsWith("Lapp/yydarlinker/")) return@classDefForEach
            for (method in app.methods) {
                method.code().mapNotNull { it.call() }
                    .filter { it.definingClass.startsWith(EXTENSION) }
                    .forEach { call -> counts[call.name] = (counts[call.name] ?: 0) + 1 }
            }
        }
        for (name in required) {
            val actual = counts[name] ?: 0
            if (actual != 1) throw PatchException("AI captions: hook $name expected one call, found $actual")
        }
        if ((counts["onNativeRendererAttached"] ?: 0) == 0)
            throw PatchException("AI captions: missing native renderer attach hook")
    }

    /** Tells the extension which features were selected; published last, after every hook succeeded. */
    private fun publishFeatures() {
        val support = mutableClassDefBy(SUPPORT)
        // Only an applied Captions patch attaches this interface to the YouTube window.
        val viewport = "Lapp/morphe/extension/youtube/patches/captions/CaptionPosition\$Viewport;"
        if (classDefByOrNull { viewport in it.interfaces } != null)
            support.bindStub("hasCaptionViewport", 1, "const/4 v0, 0x1\nreturn v0")
        support.bindStub("aiInstalled", 1, "const/4 v0, 0x1\nreturn v0")
    }
}
