package app.bin0culars.patches.reddit.layout.videopip

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.MEDIA_VIDEO
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/VideoPipPatch;"
private const val PLAYER_INTERFACE = "Lapp/bin0culars/extension/reddit/VideoPipPlayer;"
private const val PLAYER_ACTIVITY_NAME = "com.reddit.fullbleedplayer.common.FbpActivity"
private const val PLAYER_ACTIVITY_TYPE = "Lcom/reddit/fullbleedplayer/common/FbpActivity;"
private const val CHROME_PRODUCER_TYPE = "Lcom/reddit/fullbleedplayer/data/viewstateproducers/f;"
private const val BACKGROUND_SERVICE_NAME = "app.bin0culars.extension.reddit.VideoBackgroundService"
private const val PERMISSION_FOREGROUND_SERVICE_MEDIA_PLAYBACK =
    "android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK"

private val BACKGROUND_STRINGS = listOf(
    "morphe_video_background_channel" to "Background video",
    "morphe_video_background_title" to "Playing in the background",
    "morphe_video_background_text" to "Tap to go back to the video",
    "morphe_video_background_pause" to "Pause",
)

private val REQUIRED_CONFIG_CHANGES = listOf(
    "orientation",
    "screenSize",
    "smallestScreenSize",
    "screenLayout",
)

private val videoPipManifestPatch =
    patch {
        execute {
            resourceXml("AndroidManifest.xml").use { manifest ->
                val hasMediaPlaybackPermission = manifest.root.children.any {
                    it.tag == "uses-permission" &&
                        it.attribute("android:name") == PERMISSION_FOREGROUND_SERVICE_MEDIA_PLAYBACK
                }
                if (!hasMediaPlaybackPermission) {
                    manifest.root.appendChild("uses-permission") {
                        setAttribute("android:name", PERMISSION_FOREGROUND_SERVICE_MEDIA_PLAYBACK)
                    }
                }

                val application = manifest.root.children.firstOrNull { it.tag == "application" }
                    ?: throw PatchException("Could not find application element in AndroidManifest.xml")
                val playerActivity = application.children.firstOrNull {
                    it.tag == "activity" && it.attribute("android:name") == PLAYER_ACTIVITY_NAME
                } ?: throw PatchException("Could not find FbpActivity element in AndroidManifest.xml")

                playerActivity.setAttribute("android:supportsPictureInPicture", "true")

                val existing = playerActivity.attribute("android:configChanges")
                    ?.split('|')
                    ?.map { it.trim() }
                    ?.filter { it.isNotEmpty() }
                    .orEmpty()
                val merged = (existing + REQUIRED_CONFIG_CHANGES).distinct()
                playerActivity.setAttribute("android:configChanges", merged.joinToString("|"))

                val hasBackgroundService = application.children.any {
                    it.tag == "service" && it.attribute("android:name") == BACKGROUND_SERVICE_NAME
                }
                if (!hasBackgroundService) {
                    application.appendChild("service") {
                        setAttribute("android:name", BACKGROUND_SERVICE_NAME)
                        setAttribute("android:exported", "false")
                        setAttribute("android:foregroundServiceType", "mediaPlayback")
                    }
                }
            }
        }
    }

private fun findMethodInSuperclassChain(
    startClass: String,
    name: String,
    parameters: List<String>,
    returnType: String,
): MutableMethod {
    var currentType: String? = startClass
    while (currentType != null && currentType != "Ljava/lang/Object;") {
        val classDef = classDefByOrNull(currentType) ?: break
        val match = classDef.methods.firstOrNull { method ->
            method.name == name &&
                method.returnType == returnType &&
                method.parameterTypes.map { it.toString() } == parameters &&
                method.implementation != null
        }
        if (match != null) {
            return mutableClassDefBy(classDef).methods.first { method ->
                method.name == name &&
                    method.returnType == returnType &&
                    method.parameterTypes.map { it.toString() } == parameters
            }
        }
        currentType = classDef.superclass
    }
    throw PatchException(
        "Could not find $name(${parameters.joinToString("")})$returnType in superclass chain of $startClass",
    )
}

@Suppress("unused")
val videoPipPatch =
    patch(
        name = "Video picture-in-picture",
        description = "Lets a playing full-screen video continue in a small window or in the background when you leave the app. Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.MEDIA)
        dependsOn(binocularsModsSettingsPatch, videoPipManifestPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "video_pip",
                    section = BinocularsModsSection.MEDIA,
                    title = "Picture-in-picture for videos",
                    summary = "Leave the app while a full-screen video is playing and it keeps playing in a small window.",
                    aiHint = "Keep watching clips in a floating mini player while using other apps",
                    default = true,
                    group = MEDIA_VIDEO,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "video_background_play",
                    section = BinocularsModsSection.MEDIA,
                    title = "Background playback",
                    summary = "When you leave the app and no small window opens, a playing full-screen video keeps its sound going. Pause it from the notification.",
                    aiHint = "Keep listening to video audio when minimized or with the screen locked",
                    default = false,
                    group = MEDIA_VIDEO,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "video_pip_skip_nsfw",
                    section = BinocularsModsSection.MEDIA,
                    title = "Skip NSFW videos",
                    summary = "NSFW videos pause as usual when you leave the app: no small window and no background playback.",
                    aiHint = "Stop 18+ adult clips from staying on screen or playing audio when leaving",
                    default = false,
                    group = MEDIA_VIDEO,
                ),
            )

            findMethodInSuperclassChain(
                PLAYER_ACTIVITY_TYPE,
                "onUserLeaveHint",
                emptyList(),
                "V",
            ).addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onUserLeaveHint(Landroid/app/Activity;)V",
            )

            findMethodInSuperclassChain(
                PLAYER_ACTIVITY_TYPE,
                "onPictureInPictureModeChanged",
                listOf("Z", "Landroid/content/res/Configuration;"),
                "V",
            ).addInstructions(
                0,
                "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->onPipModeChanged(Landroid/app/Activity;Z)V",
            )

            val refreshMethod = FullBleedUpdateActiveFingerprint.method
            val moveResultIndex = FullBleedUpdateActiveFingerprint.instructionMatches.last().index + 1
            if (refreshMethod.getInstruction(moveResultIndex).opcode != Opcode.MOVE_RESULT) {
                throw PatchException(
                    "Expected MOVE_RESULT after second Boolean.booleanValue() in ${refreshMethod.name}",
                )
            }

            val fullBleedVmClass = mutableClassDefBy(FullBleedUpdateActiveFingerprint.classDef)
            val currentItemCandidates = fullBleedVmClass.methods.filter { method ->
                (method.accessFlags and AccessFlags.PUBLIC.value) != 0 &&
                    (method.accessFlags and AccessFlags.FINAL.value) != 0 &&
                    (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType.startsWith("L") &&
                    !method.returnType.startsWith("Ljava/") &&
                    !method.returnType.startsWith("Lkotlin/") &&
                    !method.returnType.startsWith("Landroid/") &&
                    method.returnType != fullBleedVmClass.type
            }
            if (currentItemCandidates.size != 1) {
                throw PatchException(
                    "Expected 1 currentItem method on ${fullBleedVmClass.type}, found ${currentItemCandidates.size}",
                )
            }
            val currentItemMethod = currentItemCandidates.single()

            refreshMethod.addInstructions(
                moveResultIndex + 1,
                """
                    invoke-static { p0, v0 }, $EXTENSION_CLASS->resolveActive(Ljava/lang/Object;Z)Z
                    move-result v0
                """.trimIndent(),
            )

            if (PLAYER_INTERFACE !in fullBleedVmClass.interfaces) {
                fullBleedVmClass.interfaces.add(PLAYER_INTERFACE)
            }

            ImmutableMethod(
                fullBleedVmClass.type,
                "morphe_refreshActive",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                null,
                null,
                MutableMethodImplementation(1),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        invoke-virtual { p0 }, ${fullBleedVmClass.type}->${refreshMethod.name}()V
                        return-void
                    """.trimIndent(),
                )
            }.also(fullBleedVmClass.methods::add)

            val csmType = ChromeStateModificationToStringFingerprint.originalClassDef.type
            val toggleMethod = ToggleChromeFingerprint.method
            val toggleInstructions = toggleMethod.instructions
            val csmInitIndex = ToggleChromeFingerprint.instructionMatches[1].index
            val producerCallIndex = ToggleChromeFingerprint.instructionMatches[2].index
            val producerCallRef = (toggleInstructions[producerCallIndex] as? ReferenceInstruction)
                ?.reference as? MethodReference
                ?: throw PatchException("Could not resolve viewstateproducers/f->c method reference")

            val lambdaInitIndex = (maxOf(0, csmInitIndex - 4) until csmInitIndex).lastOrNull { idx ->
                val inst = toggleInstructions[idx]
                val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
                inst.opcode == Opcode.INVOKE_DIRECT &&
                    ref?.name == "<init>" &&
                    ref.parameterTypes.map { it.toString() } == listOf("I")
            } ?: throw PatchException("Could not find toggle lambda <init>(I)V before ChromeStateModification")

            val lambdaInitInst = toggleInstructions[lambdaInitIndex]
            val lambdaType = ((lambdaInitInst as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass
                ?: throw PatchException("Could not resolve toggle lambda type")
            val lambdaIdReg = when (lambdaInitInst) {
                is FiveRegisterInstruction -> lambdaInitInst.registerD
                is RegisterRangeInstruction -> lambdaInitInst.startRegister + 1
                else -> throw PatchException("Unexpected instruction format for toggle lambda <init>(I)V")
            }

            val searchStart = maxOf(0, lambdaInitIndex - 6)
            val hasNewLambda = (searchStart until lambdaInitIndex).any { idx ->
                val inst = toggleInstructions[idx]
                val ref = (inst as? ReferenceInstruction)?.reference as? TypeReference
                inst.opcode == Opcode.NEW_INSTANCE && ref?.type == lambdaType
            }
            if (!hasNewLambda) {
                throw PatchException("Could not find new-instance for toggle lambda $lambdaType")
            }

            val lambdaId = (lambdaInitIndex - 1 downTo searchStart).firstNotNullOfOrNull { idx ->
                val inst = toggleInstructions[idx]
                if (inst is NarrowLiteralInstruction &&
                    inst is OneRegisterInstruction &&
                    inst.registerA == lambdaIdReg
                ) {
                    inst.narrowLiteral
                } else {
                    null
                }
            } ?: throw PatchException("Could not find switch id constant for toggle lambda $lambdaType")

            val chromeProducerField = fullBleedVmClass.fields.singleOrNull {
                it.type == CHROME_PRODUCER_TYPE
            } ?: throw PatchException(
                "Expected 1 field of type $CHROME_PRODUCER_TYPE on ${fullBleedVmClass.type}",
            )

            ImmutableMethod(
                fullBleedVmClass.type,
                "morphe_currentItem",
                emptyList(),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                null,
                null,
                MutableMethodImplementation(2),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        invoke-virtual { p0 }, ${fullBleedVmClass.type}->${currentItemMethod.name}()${currentItemMethod.returnType}
                        move-result-object v0
                        return-object v0
                    """.trimIndent(),
                )
            }.also(fullBleedVmClass.methods::add)

            val producerCallSmali =
                "${producerCallRef.definingClass}->${producerCallRef.name}(${producerCallRef.parameterTypes.joinToString("")})${producerCallRef.returnType}"
            ImmutableMethod(
                fullBleedVmClass.type,
                "morphe_toggleChrome",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                null,
                null,
                MutableMethodImplementation(5),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        iget-object v0, p0, ${fullBleedVmClass.type}->${chromeProducerField.name}:$CHROME_PRODUCER_TYPE
                        new-instance v1, $csmType
                        new-instance v2, $lambdaType
                        const v3, $lambdaId
                        invoke-direct { v2, v3 }, $lambdaType-><init>(I)V
                        invoke-direct { v1, v2 }, $csmType-><init>(Lkotlin/jvm/functions/Function1;)V
                        invoke-virtual { v0, v1 }, $producerCallSmali
                        return-void
                    """.trimIndent(),
                )
            }.also(fullBleedVmClass.methods::add)

            val videoMediaStateClass = mutableClassDefBy(VideoMediaStateToStringFingerprint.classDef)
            val constructor = videoMediaStateClass.methods.singleOrNull { method ->
                val params = method.parameterTypes.map { it.toString() }
                method.name == "<init>" &&
                    method.returnType == "V" &&
                    params.size == 4 &&
                    params[0].startsWith("L") &&
                    params[1] == "J" &&
                    params[2] == "Z" &&
                    params[3].startsWith("L")
            } ?: throw PatchException(
                "Could not find <init>(L J Z L)V constructor on ${videoMediaStateClass.type}",
            )

            val returnIndex = constructor.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (returnIndex == -1) {
                throw PatchException("Could not find RETURN_VOID in ${videoMediaStateClass.type}.<init>")
            }
            constructor.addInstructions(
                returnIndex,
                "invoke-static { p1, p5 }, $EXTENSION_CLASS->onVideoMediaState(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }

        finalize {
            resourceXml("res/values/strings.xml").use { strings ->
                for ((name, value) in BACKGROUND_STRINGS) {
                    strings.root.appendChild("string") {
                        setAttribute("name", name)
                        text = value
                    }
                }
            }
        }
    }
