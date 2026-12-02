package io.github.liongalahad.nuviotv.patches.playback.localmedia

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val FUNCTION2 = "Lkotlin/jvm/functions/Function2;"
private const val FUNCTION3 = "Lkotlin/jvm/functions/Function3;"
private const val FUNCTION4 = "Lkotlin/jvm/functions/Function4;"
private const val COMPOSER = "Lg1/n;"
private const val STORAGE_MODIFIER = "Lw1/q;"
private const val VECTOR_ICON = "Lj2/e;"
internal const val CLOUD_SEARCH_LABEL_RESOURCE = 0x7f11024fL
private const val SERVERS_LABEL_RESOURCE = 0x7f11073dL
private const val LIBRARY_EMPTY_LOCAL_TITLE_RESOURCE = 0x7f110700L
private const val PLAYER_LISTENER = "Landroidx/media3/common/Player\$Listener;"

internal var libraryModeEnumType: String? = null
internal var nativeStorageCardReference: MethodReference? = null
internal var nativeCloudItemType: String? = null

private fun Method.parameterNames() = parameterTypes.map(CharSequence::toString)

private fun Method.calls(predicate: (MethodReference) -> Boolean): Boolean =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ?: return@any false
        predicate(reference)
    } == true

internal fun MethodReference.isNativeStorageTvCardReference(): Boolean {
    val p = parameterTypes.map(CharSequence::toString)
    return returnType == "V" && p.size == 13 &&
        p[0] == FUNCTION0 && p[1] == STORAGE_MODIFIER && p[2] == FUNCTION0 &&
        p.slice(3..8).all { it.startsWith("L") } && p[9] == FUNCTION3 &&
        p[10] == COMPOSER && p.takeLast(2) == listOf("I", "I")
}

internal fun MethodReference.isLibraryGridItemReference(): Boolean {
    val p = parameterTypes.map(CharSequence::toString)
    return returnType == "V" && p.size == 5 && p[0] == definingClass &&
        p[1] == "Ljava/lang/String;" && p[2] == FUNCTION1 &&
        p[3].startsWith("L") && p[4] == "I"
}

/** The Library reads the native enum, filters Servers, and validates the saved mode. */
internal object LibraryScreenStorageModesFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("onNavigateToDetail"),
    custom = { method, _ ->
        method.calls { it.parameterTypes.isEmpty() && it.returnType == "Lkotlin/enums/EnumEntries;" } &&
            method.calls { it.definingClass == "Ljava/util/ArrayList;" && it.name == "contains" }
    }
)

/** The row renders the already-filtered Library mode list. */
internal object LibraryViewModeRowFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        val p = method.parameterNames()
        p.size == 7 && p[0] == "Ljava/util/ArrayList;" &&
            p[1] == libraryModeEnumType && p[3] == FUNCTION1 && p[4] == FUNCTION2 &&
            p[5] == COMPOSER && p[6] == "I" &&
            method.calls { reference ->
                val parameters = reference.parameterTypes.map(CharSequence::toString)
                reference.returnType == "V" && parameters.size == 13 &&
                    parameters[0] == FUNCTION0 && parameters[8] == FUNCTION3 &&
                    parameters.takeLast(3) == listOf("I", "I", "I")
            }
    }
)

/** Button-content lambda that maps Saved, Cloud, and Servers to native labels. */
internal object LibraryViewModeLabelFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    custom = { method, classDef ->
        method.name == "invoke" && FUNCTION3 in classDef.interfaces &&
            method.hasLiteral(SERVERS_LABEL_RESOURCE) &&
            libraryModeEnumType?.let { expectedType ->
                method.implementation?.instructions?.any { instruction ->
                    ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type == expectedType
                } == true
            } == true && method.calls { it.name == "ordinal" && it.returnType == "I" }
    }
)

/** Existing Library lazy-grid content builder, branched after the shared title and selector. */
internal object LibraryGridContentFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("\$this\$LazyVerticalGrid"),
    custom = { method, classDef ->
        method.name == "invoke" && FUNCTION1 in classDef.interfaces &&
            classDef.fields.any { it.type == libraryModeEnumType } &&
            method.calls(MethodReference::isLibraryGridItemReference)
    }
)

private fun Method.hasLiteral(value: Long) = implementation?.instructions?.any {
    (it as? WideLiteralInstruction)?.wideLiteral == value
} == true

/** Native Library source badge, which normally renders TRAKT, SIMKL, or NUVIO. */
internal object LibrarySourceLabelFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    strings = listOf("TRAKT", "SIMKL", "NUVIO"),
    custom = { method, classDef ->
        FUNCTION3 in classDef.interfaces && method.hasLiteral(SERVERS_LABEL_RESOURCE) &&
            libraryModeEnumType?.let { expectedType ->
                method.implementation?.instructions?.any { instruction ->
                    ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type == expectedType
                } == true
            } == true
    }
)

/** Shared Cloud search label lambda whose native placeholder string is substituted for Storage. */
internal object CloudSearchLabelFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    custom = { method, classDef ->
        method.name == "invoke" && FUNCTION3 in classDef.interfaces &&
            method.hasLiteral(CLOUD_SEARCH_LABEL_RESOURCE)
    }
)

/** Native empty/status row used by the Library grid. */
internal object NativeLibraryEmptyStateFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        method.parameterNames().let { p ->
            p.size == 8 && p[0] == "Ljava/lang/String;" &&
                p[1] == "Ljava/lang/String;" && p[2] == VECTOR_ICON &&
                p[3].startsWith("L") && p[4] == "F" &&
                p[5].startsWith("L") && p[6] == "I" && p[7] == "I"
        }
    }
)

/** Library empty-state content lambda that selects the native bookmark icon. */
internal object NativeLibraryEmptyContentFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    custom = { method, classDef ->
        method.name == "invoke" && FUNCTION3 in classDef.interfaces &&
            method.hasLiteral(LIBRARY_EMPTY_LOCAL_TITLE_RESOURCE) &&
            method.implementation?.instructions?.any { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference
                val librarySourceMode = "Lcom/nuvio/tv/domain/model/LibrarySourceMode;"
                when (reference) {
                    is TypeReference -> reference.type == librarySourceMode
                    is FieldReference -> reference.definingClass == librarySourceMode ||
                        reference.type == librarySourceMode
                    is MethodReference -> reference.definingClass == librarySourceMode ||
                        reference.returnType == librarySourceMode ||
                        reference.parameterTypes.any { it.toString() == librarySourceMode }
                    else -> false
                }
            } == true &&
            method.calls { reference ->
                reference.returnType == "V" &&
                    reference.parameterTypes.map(CharSequence::toString).let { p ->
                        p.size == 8 && p[0] == "Ljava/lang/String;" &&
                            p[1] == "Ljava/lang/String;" && p[2] == VECTOR_ICON &&
                            p[4] == "F" && p[6] == "I" && p[7] == "I"
                    }
            } &&
            method.calls { it.returnType == VECTOR_ICON && it.parameterTypes.isEmpty() }
    }
)

/** Root Nuvio navigation host, identified without relying on its obfuscated owner. */
internal object NuvioNavHostFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("navController"),
    custom = { method, _ ->
        val p = method.parameterNames()
        p.size == 5 && p[1] == "Ljava/lang/String;" && p[2] == "Z" && p[4] == "I" &&
            p[3] == COMPOSER && method.calls { reference ->
                reference.returnType == "V" &&
                    reference.parameterTypes.map(CharSequence::toString).let { parameters ->
                        parameters.size == 3 && parameters[0].startsWith("L") &&
                            parameters[1] == COMPOSER && parameters[2] == "I"
                    }
            }
    }
)

/** Media3 source factory boundary where local sidecars join Nuvio's existing list. */
internal object PlayerMediaSourceFactoryFingerprint : Fingerprint(
    returnType = "Landroidx/media3/exoplayer/source/MediaSource;",
    strings = listOf(
        "context", "url", "headers", "subtitleConfigurations", "responseHeaders",
        "application/x-mpegURL", "application/dash+xml"
    ),
    custom = { method, _ ->
        method.parameterNames() == listOf(
            "Landroid/content/Context;",
            "Ljava/lang/String;",
            "Ljava/util/Map;",
            "Ljava/util/List;",
            "Ljava/util/Map;",
            "Ljava/lang/String;",
            "Ljava/util/Map;",
            "Ljava/lang/String;",
            FUNCTION0,
            "Landroidx/media3/common/MediaMetadata;",
            "Ljava/lang/String;"
        )
    }
)

/** Full-screen ExoPlayer listener that publishes Nuvio's PlayerViewModel playback state. */
internal object FullscreenPlaybackStateListenerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    strings = listOf("exo_playback_state", "playbackState="),
    custom = { method, classDef ->
        method.name == "onPlaybackStateChanged" && PLAYER_LISTENER in classDef.interfaces
    }
)

/** Main activity key boundary used only to distinguish TV select click from long press. */
internal object MainActivityKeyEventFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/view/KeyEvent;"),
    custom = { method, classDef ->
        classDef.type == "Lcom/nuvio/tv/MainActivity;" && method.name == "dispatchKeyEvent"
    }
)

/** Compose's Android Dialog wrapper, identified structurally across split and universal builds. */
internal object ComposeDialogTouchEventFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
    custom = { method, classDef ->
        method.name == "onTouchEvent" &&
            classDef.fields.any { it.type == FUNCTION0 } &&
            classDef.methods.any {
                it.name == "onKeyUp" && it.returnType == "Z" &&
                    it.parameterNames() == listOf("I", "Landroid/view/KeyEvent;")
            } &&
            classDef.methods.any {
                it.name == "cancel" && it.returnType == "V" && it.parameterTypes.isEmpty()
            }
    }
)

/** Native Cloud/Storage card composable reused by the injected Storage grid. */
internal object CloudStorageCardFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        val p = method.parameterNames()
        p.size == 5 && p[0].startsWith("L") && p[1] == "Z" &&
            p[2] == FUNCTION0 && p[3] == COMPOSER && p[4] == "I" &&
            method.calls(MethodReference::isNativeStorageTvCardReference) &&
            method.calls { it.definingClass == p[0] && it.returnType == "Ljava/util/ArrayList;" }
    }
)

/** Lazy file-row content used by the native Cloud/Storage folder dialog. */
internal object CloudStorageFileRowsFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"
    ),
    custom = { method, classDef ->
        method.name == "invoke" && FUNCTION4 in classDef.interfaces &&
            method.calls { reference ->
                reference.definingClass == "Ljava/util/ArrayList;" &&
                    reference.name == "get" && reference.returnType == "Ljava/lang/Object;"
            } &&
            method.calls { reference ->
                reference.definingClass == nativeCloudItemType &&
                    reference.parameterTypes.isEmpty() && reference.returnType == "Ljava/lang/String;"
            } &&
            method.calls { it == nativeStorageCardReference }
    }
)

/** Native Card implementation reached by the identified Library card and file rows. */
internal object NativeStorageTvCardFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ -> method == nativeStorageCardReference }
)
