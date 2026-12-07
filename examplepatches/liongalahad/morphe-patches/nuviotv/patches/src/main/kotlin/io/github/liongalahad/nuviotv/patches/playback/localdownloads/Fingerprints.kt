package io.github.liongalahad.nuviotv.patches.playback.localdownloads

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val META = "Lcom/nuvio/tv/domain/model/Meta;"
internal const val VIDEO = "Lcom/nuvio/tv/domain/model/Video;"
private const val STREAM = "Lcom/nuvio/tv/domain/model/Stream;"
private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val FUNCTION2 = "Lkotlin/jvm/functions/Function2;"
private const val FUNCTION3 = "Lkotlin/jvm/functions/Function3;"
private const val KOTLIN_FUNCTION = "Lkotlin/Function;"
private const val INTEGER = "Ljava/lang/Integer;"
private const val PLAYER_LISTENER = "Landroidx/media3/common/Player\$Listener;"
private const val COMPOSER = "Lg1/n;"
private const val EPISODE_OPTIONS_STYLE =
    "Lcom/nuvio/tv/domain/model/EpisodeOptionsOverlayStyle;"

private fun Method.parameterNames() = parameterTypes.map(CharSequence::toString)
private fun Method.calls(predicate: (MethodReference) -> Boolean): Boolean =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ?: return@any false
        predicate(reference)
    } == true

private fun Method.buildsComposableLambda() = calls { reference ->
    reference.returnType.startsWith("L") &&
        reference.parameterTypes.map(CharSequence::toString).let { parameters ->
            parameters == listOf("I", KOTLIN_FUNCTION, COMPOSER)
        }
}

internal object HeroContentFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        val p = method.parameterNames()
        p.size == 34 && p[0] == META && p[1] == VIDEO && p[2].endsWith("/NextToWatch;") &&
            p[3] == FUNCTION0 && p[4] == "Z" && p[5] == FUNCTION0 &&
            p[32] == COMPOSER && p[33] == "I" &&
            method.calls { it.definingClass == META && it.name == "getApiType" }
    }
)

internal fun MethodReference.isHeroActionButton(): Boolean {
    val p = parameterTypes.map(CharSequence::toString)
    return returnType == "V" && p.size == 15 && p[2] == "Ljava/lang/String;" &&
        p.slice(3..4) == listOf(FUNCTION0, FUNCTION0) &&
        p.slice(5..9) == listOf("Z", "Z", "Z", "J", "J") &&
        p[10] == FUNCTION0 && p[12] == COMPOSER && p.takeLast(2) == listOf("I", "I")
}

/** The hero row renders Library, movie Watched, and series Shuffle actions with the same button. */
internal object HeroActionRowFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    strings = listOf("movie"),
    custom = { method, classDef ->
        FUNCTION3 in classDef.interfaces && classDef.fields.count { it.type == META } == 1 &&
            method.implementation?.instructions?.count { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.isHeroActionButton() == true
            } == 3
    }
)

internal object HeroOptionsDialogFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        method.parameterNames() == listOf(
            "Ljava/lang/String;", "Ljava/lang/String;", FUNCTION0, "Z", FUNCTION0,
            "Z", FUNCTION0, COMPOSER, "I", "I"
        ) && method.buildsComposableLambda()
    }
)

internal object EpisodeOptionsDialogFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        val p = method.parameterNames()
        p.size == 29 && p[0] == VIDEO && p[1] == "Ljava/lang/Double;" &&
            p.slice(2..3) == List(2) { "Z" } && p[4] == EPISODE_OPTIONS_STYLE &&
            p.slice(5..8) == List(4) { "Z" } && p.slice(9..16) == listOf(FUNCTION0, FUNCTION0, "Z", FUNCTION0, FUNCTION0, "Z", FUNCTION0, "Z") &&
            p.slice(17..20) == List(4) { FUNCTION0 } &&
            p.slice(21..24) == listOf("Z", "Z", FUNCTION1, COMPOSER) &&
            p.takeLast(4) == List(4) { "I" } &&
            method.implementation?.instructions?.any {
                (it as? WideLiteralInstruction)?.wideLiteral == 0x7f110883L
            } == true && method.buildsComposableLambda()
    }
)

/** Nuvio's watched marker composable hosted inside the episode card's artwork Box. */
internal object WatchedMarkerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lw1/q;", "F", "F", COMPOSER, "I", "I"),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            (it as? WideLiteralInstruction)?.wideLiteral == 0x7f110566L
        } == true &&
            method.calls { reference ->
                reference.parameterTypes.map(CharSequence::toString) ==
                    listOf("Lj2/e;", "Ljava/lang/String;", "Lw1/q;", "J", COMPOSER, "I", "I")
            }
    }
)

internal object EpisodeCardContentFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    strings = listOf("\$this\$LightweightCard", "Outlined.Schedule"),
    custom = { method, classDef ->
        method.name == "invoke" && FUNCTION3 in classDef.interfaces &&
            classDef.fields.count { it.type == VIDEO } == 1 &&
            method.calls { reference ->
                reference.parameterTypes.map(CharSequence::toString) ==
                    listOf("Lw1/q;", "F", "F", COMPOSER, "I", "I")
            }
    }
)

internal object ContinueOptionsDialogFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        method.parameterNames().let { p ->
            p.size == 10 && p[0].startsWith("L") &&
                p.drop(1) == listOf(
                    FUNCTION0, FUNCTION0, FUNCTION0, FUNCTION0, "Z", FUNCTION0, FUNCTION0, COMPOSER, "I"
                )
        } && method.implementation?.instructions?.any {
            (it as? WideLiteralInstruction)?.wideLiteral == 0x7f1103e8L
        } == true && method.buildsComposableLambda()
    }
)

internal object StreamRouteFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    strings = listOf("stream/", "?poster=", "&manualSelection=", "&contentLanguage="),
    custom = { method, _ ->
        val p = method.parameterNames()
        p.size == 21 && p[19] == INTEGER && p[20] == "I" && p.take(3) == listOf(
            "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"
        ) && p[6] == INTEGER && p[7] == INTEGER && p[13] == INTEGER &&
            p.slice(14..17) == listOf("Z", "Z", "Z", "Z")
    }
)

internal object StreamScreenFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        method.parameterNames().let { p ->
            p.size == 9 && p[0].startsWith("L") && p.drop(1) == listOf(
                "Z", "Z", FUNCTION0, FUNCTION0, FUNCTION1, FUNCTION1, COMPOSER, "I"
            )
        }
    }
)

/** A source row in the ordinary and explicit-download stream pickers. */
internal object SourceCardFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("_", "x"),
    custom = { method, _ ->
        method.parameterNames().let { p ->
            p.size == 14 && p[0] == STREAM && p[1] == "Z" && p[2] == "Z" &&
                p[3].startsWith("L") && p[4] == "Z" && p[5] == FUNCTION0 &&
                p[6].startsWith("L") && p[7] == FUNCTION1 && p[8] == FUNCTION0 &&
                p.drop(9) == listOf("Z", "Ljava/lang/String;", COMPOSER, "I", "I")
        } && method.calls { it.parameterTypes.map(CharSequence::toString).isSourceTvButton() }
    }
)

private fun List<String>.isSourceTvButton(): Boolean =
    size == 13 && take(3) == listOf(FUNCTION0, "Lw1/q;", FUNCTION0) &&
        slice(3..8).all { it.startsWith("L") } &&
        drop(9) == listOf(FUNCTION3, COMPOSER, "I", "I")

/** Native combined-click TV Button receiving the source row's modifier. */
internal object NativeSourceTvButtonFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ -> method.parameterNames().isSourceTvButton() }
)

/** Defaultable native TV Button used by the resumed-episode options dialog. */
internal object NativeDefaultableTvButtonFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        method.parameterNames().let { p ->
            p.size == 13 && p[0] == FUNCTION0 && p[1].startsWith("L") &&
                p[2] == "Z" && p[3].startsWith("L") && p[4].startsWith("L") &&
                p[5].startsWith("L") && p[6].startsWith("L") && p[7].startsWith("L") &&
                p[8] == FUNCTION3 && p[9].startsWith("L") &&
                p[10] == "I" && p[11] == "I" && p[12] == "I"
        }
    }
)

/** Native text composable used inside the patch-owned TV Button label. */
internal object NativeTextFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        method.parameterNames().let { p ->
            p.size == 19 && p[0] == "Ljava/lang/String;" && p[1].startsWith("L") &&
                p[2] == "J" && p[3] == "J" && p[6] == "J" && p[8] == "J" &&
                p[9] == "I" && p[10] == "Z" && p[11] == "I" && p[12] == "I" &&
                p[13] == FUNCTION1 && p[15].startsWith("L") &&
                p[16] == "I" && p[17] == "I" && p[18] == "I"
        }
    }
)

/** Coroutine used by Nuvio to retrieve addon subtitles for the selected title. */
internal object SubtitleWorkerFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("Fetching subtitles for type=", "Subtitle fetch completed total="),
    custom = { method, classDef ->
        method.name == "invokeSuspend" && FUNCTION2 in classDef.interfaces &&
            classDef.methods.any { constructor ->
                constructor.name == "<init>" && constructor.parameterNames().let { p ->
                    p.size == 10 && p[0] == "Ljava/lang/String;" &&
                        p[1] == "Ljava/lang/String;" && p[2].startsWith("L") &&
                        p[3] == "Ljava/lang/String;" &&
                        p[4] == FUNCTION3 && p[5] == FUNCTION1 &&
                        p[6] == "Ljava/lang/String;" && p[7] == "Ljava/lang/Long;" &&
                        p[8] == "Ljava/lang/String;" &&
                        p[9] == "Lkotlin/coroutines/Continuation;"
                }
            }
    }
)

/** Captures Nuvio's active Compose navigation controller for direct local playback. */
internal object NuvioNavHostFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("navController"),
    custom = { method, _ ->
        val p = method.parameterNames()
        p.size == 5 && p[1] == "Ljava/lang/String;" && p[2] == "Z" &&
            p[3] == COMPOSER && p[4] == "I" && method.buildsComposableLambda()
    }
)

internal object PlayerMediaSourceFactoryFingerprint : Fingerprint(
    returnType = "Landroidx/media3/exoplayer/source/MediaSource;",
    strings = listOf(
        "context", "url", "headers", "subtitleConfigurations", "responseHeaders",
        "application/x-mpegURL", "application/dash+xml"
    ),
    custom = { method, _ ->
        method.parameterNames() == listOf(
            "Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;",
            "Ljava/util/List;", "Ljava/util/Map;", "Ljava/lang/String;", "Ljava/util/Map;",
            "Ljava/lang/String;", FUNCTION0, "Landroidx/media3/common/MediaMetadata;",
            "Ljava/lang/String;"
        )
    }
)

internal object FullscreenPlaybackStateListenerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    strings = listOf("exo_playback_state", "playbackState="),
    custom = { method, classDef ->
        method.name == "onPlaybackStateChanged" && PLAYER_LISTENER in classDef.interfaces
    }
)

/** Native integer slider used for the patch's maximum storage percentage. */
internal object NativeStorageSliderFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("title", "valueText", "onValueChange"),
    parameters = listOf(
        "Ljava/lang/String;", "I", "Ljava/lang/String;", "I", "I", "I", FUNCTION1,
        "Ljava/lang/String;", FUNCTION0, "Z", "Lw1/q;", COMPOSER, "I", "I"
    )
)
