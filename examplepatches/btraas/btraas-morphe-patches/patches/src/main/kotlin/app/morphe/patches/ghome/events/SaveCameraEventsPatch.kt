package app.morphe.patches.ghome.events

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.literal
import app.morphe.patcher.string
import app.morphe.patches.ghome.misc.extension.sharedExtensionPatch
import app.morphe.patches.ghome.misc.settings.settingsPatch
import app.morphe.patches.ghome.shared.Constants.COMPATIBILITY_GOOGLE_HOME
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/ghome/events/EventSaver;"

/** The camera event model: toString "Session(sessionId=...". */
internal object SessionToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(string("Session(sessionId=")),
)

/**
 * The event clip downloader's start: (deviceId, sessionId, start) returning a future. It requests
 * the clip URL, then downloads it and saves it to the gallery.
 */
internal object ClipDownloadFingerprint : Fingerprint(
    returnType = "Lcom/google/common/util/concurrent/ListenableFuture;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Lj$/time/Instant;"),
)

/**
 * The camera event list row's bind (event, item, selected): it gets the row's event (Session)
 * and sets its icon, such as quantum_gm_ic_smart_display_vd_theme_24.
 */
internal object EventRowBindFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(literal(0x7f080ac7L)),
    custom = { method, _ ->
        method.parameterTypes.size == 3 && method.parameterTypes[2].toString() == "Z" &&
            method.implementation?.instructions?.any { instruction ->
                (instruction.opcode == Opcode.INVOKE_STATIC || instruction.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let {
                        it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == method.parameterTypes[0].toString()
                    }
            } == true
    },
)

/** The image loader's auth: swaps its markers for "Authorization: Bearer <Nest token>". */
internal object ImageAuthHeadersFingerprint : Fingerprint(
    returnType = "Ljava/util/Map;",
    parameters = listOf("Ljava/util/Map;"),
    filters = listOf(
        string("glide-oauth-account-key"),
        string("oauth2:https://www.googleapis.com/auth/nest-account"),
    ),
)

/** The event details sheet's "open device settings": it reads the sheet's event. */
internal object EventDetailsDeviceSettingsFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("Cannot launch device settings, hgsDeviceId is null")),
)

/**
 * The background saver (service and permissions), and a Morphe summary with a Change button under
 * "End of video history" in a camera's event list.
 */
private val saveCameraEventsResourcePatch = resourcePatch {
    execute {
        // Background saving: the job, and asking for unrestricted battery use.
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val permissions = document.getElementsByTagName("uses-permission").let { nodes ->
                (0 until nodes.length).map { (nodes.item(it) as org.w3c.dom.Element).getAttribute("android:name") }
            }
            listOf(
                "android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS",
                // Persisted jobs survive a reboot.
                "android.permission.RECEIVE_BOOT_COMPLETED",
            ).filter { it !in permissions }.forEach { permission ->
                manifest.appendChild(document.createElement("uses-permission").apply {
                    setAttribute("android:name", permission)
                })
            }
            val application = document.getElementsByTagName("application").item(0) as org.w3c.dom.Element
            application.appendChild(document.createElement("service").apply {
                setAttribute("android:name", "app.morphe.extension.ghome.events.BackgroundSaver")
                setAttribute("android:exported", "false")
                setAttribute("android:permission", "android.permission.BIND_JOB_SERVICE")
            })
            // A cloned app checks whether the original app is installed.
            val queries = document.getElementsByTagName("queries").item(0) as? org.w3c.dom.Element
                ?: document.createElement("queries").also { manifest.appendChild(it) }
            queries.appendChild(document.createElement("package").apply {
                setAttribute("android:name", "com.google.android.apps.chromecast.app")
            })
            // In a cloned app: the original app's camera notifications (enabled at runtime there).
            application.appendChild(document.createElement("service").apply {
                setAttribute("android:name", "app.morphe.extension.ghome.events.HomeNotificationListener")
                setAttribute("android:exported", "true")
                setAttribute("android:enabled", "false")
                setAttribute("android:label", "@string/morphe_ghome_listener_label")
                setAttribute("android:permission", "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE")
                appendChild(document.createElement("intent-filter").apply {
                    appendChild(document.createElement("action").apply {
                        setAttribute("android:name", "android.service.notification.NotificationListenerService")
                    })
                })
            })
        }
        document("res/layout/end_of_video_history_view.xml").use { document ->
            val container = document.documentElement
            container.appendChild(document.createElement("app.morphe.extension.ghome.events.EndOfHistoryView").apply {
                setAttribute("android:layout_width", "match_parent")
                setAttribute("android:layout_height", "wrap_content")
            })
        }
    }
}

/**
 * Where the camera history view model takes a new list of rows: `viewModel.rows.setValue(list)`.
 * Names are from Google Home 4.39.10.1 (the only supported version).
 */
internal object HistoryRowsSetFingerprint : Fingerprint(
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList() ?: emptyList()
        instructions.withIndex().any { (index, instruction) ->
            instruction.opcode == Opcode.IGET_OBJECT &&
                ((instruction as ReferenceInstruction).reference as FieldReference).let {
                    it.definingClass == "Lnls;" && it.name == "bz"
                } &&
                instructions.getOrNull(index + 2)?.opcode == Opcode.CHECK_CAST &&
                instructions.getOrNull(index + 3)?.let { next ->
                    next.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((next as ReferenceInstruction).reference as MethodReference).name == "e"
                } == true
        }
    },
)

/** The history store's check of an item's time against the page's window. */
internal object HistoryWindowCheckFingerprint : Fingerprint(
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList() ?: emptyList()
        instructions.withIndex().any { (i, instruction) ->
            instruction.opcode == Opcode.IGET_WIDE &&
                ((instruction as ReferenceInstruction).reference as FieldReference).let { it.definingClass == "Lrnn;" && it.name == "c" } &&
                instructions.getOrNull(i + 1)?.let { next ->
                    next.opcode == Opcode.INVOKE_VIRTUAL && ((next as ReferenceInstruction).reference as MethodReference).let {
                        it.definingClass == "Lrqw;" && it.name == "b"
                    }
                } == true
        }
    },
)

/** Session fields read by the extension, by their toString label. */
private val SESSION_LABELS = listOf(
    "sessionId", "hgsDeviceId", "title", "subtitle", "startTimestamp", "endTimestamp",
    "snapshotImageUrl", "climaxSnapshotImageUrl", "isDownloadAvailable",
)

@Suppress("unused")
val saveCameraEventsPatch = bytecodePatch(
    name = "Save camera events",
    description = "Saves camera events on device for a number of hours (24 by default).",
) {
    compatibleWith(COMPATIBILITY_GOOGLE_HOME)

    dependsOn(sharedExtensionPatch, settingsPatch, saveCameraEventsResourcePatch)

    execute {
        // Session field names by label, from its toString: const-string ", label=" then iget field.
        val toString = SessionToStringFingerprint.method
        val labels = mutableMapOf<String, String>()
        var label: String? = null
        toString.instructions.forEach { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            when {
                instruction.opcode == Opcode.CONST_STRING ->
                    label = (reference as StringReference).string.substringAfterLast('(').trim(',', ' ').removeSuffix("=")
                (instruction.opcode == Opcode.IGET_OBJECT || instruction.opcode == Opcode.IGET ||
                    instruction.opcode == Opcode.IGET_BOOLEAN) && label != null -> {
                    val field = reference as FieldReference
                    if (field.definingClass == toString.definingClass) labels.putIfAbsent(label!!, field.name)
                    label = null
                }
            }
        }
        val missing = SESSION_LABELS.filter { it !in labels }
        check(missing.isEmpty()) { "Session fields not found: $missing" }
        val sessionFields = SESSION_LABELS.joinToString(";") { "$it=${labels[it]}" }

        // Every event the app creates.
        val sessionClass = mutableClassDefBy(toString.definingClass)
        sessionClass.methods.filter { it.name == "<init>" }.forEach { constructor ->
            constructor.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }.reversed().forEach { index ->
                    constructor.addInstruction(index, "invoke-static { p0 }, $EXTENSION_CLASS->onSession(Ljava/lang/Object;)V")
                }
        }

        // The app's clip downloader: capture it, and find its (deviceId, sessionId, start) method.
        val download = ClipDownloadFingerprint.originalMethod
        val downloaderClass = mutableClassDefBy(download.definingClass)
        downloaderClass.methods.filter { it.name == "<init>" }.forEach { constructor ->
            constructor.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }.reversed().forEach { index ->
                    constructor.addInstruction(index, "invoke-static { p0 }, $EXTENSION_CLASS->setDownloader(Ljava/lang/Object;)V")
                }
        }

        // The downloader's clip download (url, title, start, continuation): hand us the URL.
        downloaderClass.methods.single {
            it.parameterTypes.size == 4 && it.parameterTypes[0] == "Ljava/lang/String;" &&
                it.parameterTypes[1] == "Ljava/lang/String;" && it.parameterTypes[2] == "Lj\$/time/Instant;"
        }.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->clipUrl(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """
        )

        // Saved events get status icons in the camera's event list. The row's bind gets its event
        // with a static (row item) -> Session method; the extension calls it with the row item.
        lateinit var sessionGetter: String
        EventRowBindFingerprint.method.apply {
            val sessionType = toString.definingClass
            val getter = instructions.firstNotNullOfOrNull {
                if (it.opcode != Opcode.INVOKE_STATIC && it.opcode != Opcode.INVOKE_STATIC_RANGE) return@firstNotNullOfOrNull null
                ((it as ReferenceInstruction).reference as MethodReference).takeIf { ref -> ref.returnType == sessionType }
            }
            check(getter != null) { "Event row's event not found" }
            sessionGetter = getter.definingClass.removePrefix("L").removeSuffix(";").replace('/', '.') + "," + getter.name
            // Registers may be high: a range call with the row (p0) and its item (p1).
            addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, Lapp/morphe/extension/ghome/events/EventMarker;->bind(Ljava/lang/Object;Ljava/lang/Object;)V"
            )
        }

        // The app's own Authorization header for camera images; the clip download needs the same.
        ImageAuthHeadersFingerprint.method.apply {
            instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }.reversed()
                .forEach { index ->
                    val register = getInstruction<OneRegisterInstruction>(index).registerA
                    addInstruction(
                        index,
                        "invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->onAuthHeaders(Ljava/lang/Object;)V"
                    )
                }
        }

        // The event details sheet: a Morphe section with the event's saved status, and the path
        // the sheet uses to get its event (view model getter, event flow field, flow value getter).
        lateinit var sessionPath: String
        EventDetailsDeviceSettingsFingerprint.method.apply {
            val sheetClass = definingClass
            val calls = instructions.mapNotNull { it as? ReferenceInstruction }
            val getter = calls.first {
                it.opcode == Opcode.INVOKE_VIRTUAL && (it.reference as MethodReference).let { ref ->
                    ref.definingClass == sheetClass && ref.parameterTypes.isEmpty()
                }
            }
            val afterGetter = calls.drop(calls.indexOf(getter) + 1)
            val flowField = afterGetter.first { it.opcode == Opcode.IGET_OBJECT }.reference as FieldReference
            val value = afterGetter.first {
                (it.opcode == Opcode.INVOKE_INTERFACE || it.opcode == Opcode.INVOKE_VIRTUAL) &&
                    (it.reference as MethodReference).let { ref -> ref.parameterTypes.isEmpty() && ref.returnType == "Ljava/lang/Object;" }
            }.reference as MethodReference
            sessionPath = "${(getter.reference as MethodReference).name},${flowField.name},${value.name}"

            val onCreateView = mutableClassDefBy(sheetClass).methods.single {
                it.returnType == "Landroid/view/View;" && it.parameterTypes.map { type -> type.toString() } ==
                    listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;")
            }
            onCreateView.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
                .reversed().forEach { index ->
                    val register = onCreateView.getInstruction<OneRegisterInstruction>(index).registerA
                    onCreateView.addInstructions(
                        index,
                        """
                            invoke-static { v$register }, Lapp/morphe/extension/ghome/events/EventDetails;->wrap(Landroid/view/View;)Landroid/view/View;
                            move-result-object v$register
                        """
                    )
                }
            // The sheet reuses its "this" register: hand it over first.
            onCreateView.addInstruction(
                0,
                "invoke-static { p0 }, Lapp/morphe/extension/ghome/events/EventDetails;->onSheet(Ljava/lang/Object;)V"
            )
        }
        mutableClassDefBy("Lapp/morphe/extension/ghome/events/EventDetails;").methods.first { it.name == "sessionPath" }.apply {
            val index = instructions.indexOfFirst { it.opcode == Opcode.CONST_STRING }
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            replaceInstruction(index, "const-string v$register, \"$sessionPath\"")
        }

        // Local-only saved events become rows of the camera's history list.
        HistoryRowsSetFingerprint.method.apply {
            val index = instructions.withIndex().first { (i, instruction) ->
                instruction.opcode == Opcode.IGET_OBJECT &&
                    ((instruction as ReferenceInstruction).reference as FieldReference).name == "bz" &&
                    instructions.elementAtOrNull(i + 2)?.opcode == Opcode.CHECK_CAST
            }.index + 3
            val list = getInstruction<FiveRegisterInstruction>(index).registerD
            addInstructions(
                index,
                """
                    invoke-static/range { v$list .. v$list }, Lapp/morphe/extension/ghome/events/LocalRows;->merge(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$list
                """
            )
        }

        // The history list's day sections start at the day of Google's history window: start
        // them at the oldest added saved event's day instead, so older ones show.
        mutableClassDefBy("Lnkf;").methods.single {
            it.name == "s" && it.parameterTypes.size == 2 && it.parameterTypes[0] == "Ljava/util/List;"
        }.apply {
            val call = instructions.withIndex().first { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let {
                        it.definingClass == "Lnna;" && it.name == "l" && it.returnType == "Lj${'$'}/time/LocalDate;"
                    }
            }.index
            val date = getInstruction<OneRegisterInstruction>(call + 1).registerA
            addInstructions(
                call + 2,
                """
                    invoke-static/range { v$date .. v$date }, Lapp/morphe/extension/ghome/events/LocalRows;->firstDay(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$date
                    check-cast v$date, Lj${'$'}/time/LocalDate;
                """
            )
        }

        // The camera player: saved clips of local events play from the device.
        mutableClassDefBy("Lahnx;").methods.single { it.name == "ar" && it.parameterTypes.size == 1 }.apply {
            val created = instructions.withIndex().first { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).definingClass ==
                    "Landroidx/media3/exoplayer/dash/DashMediaSource${'$'}Factory;"
            }.index + 1
            val source = getInstruction<OneRegisterInstruction>(created).registerA
            addInstructions(
                created + 1,
                """
                    invoke-static { p0, v$source }, Lapp/morphe/extension/ghome/events/LocalPlayback;->source(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$source
                """
            )
            addInstruction(0, "invoke-static { p0, p1 }, Lapp/morphe/extension/ghome/events/LocalPlayback;->onRequest(Ljava/lang/Object;Ljava/lang/Object;)V")
        }

        // The player's period time (from Google's DASH period id): the saved clip's start instead.
        mutableClassDefBy("Lahoc;").methods.single {
            it.name == "a" && it.returnType == "Lj${'$'}/time/Instant;" && it.parameterTypes.size == 1
        }.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0 }, Lapp/morphe/extension/ghome/events/LocalPlayback;->periodInstant(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :original
                check-cast v0, Lj${'$'}/time/Instant;
                return-object v0
                :original
                nop
            """
        )

        // The player's list of period times: the saved clip's single period (its id is no ISO time).
        mutableClassDefBy("Lahoc;").methods.single {
            it.name == "b" && it.returnType == "Ljava/util/List;" && it.parameterTypes.size == 1
        }.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, Lapp/morphe/extension/ghome/events/LocalPlayback;->periodInstants(Ljava/lang/Object;)Ljava/util/List;
                move-result-object v0
                if-eqz v0, :original
                return-object v0
                :original
                nop
            """
        )

        // Seeking in a saved clip: not before its start, and another saved clip's time loads that clip.
        mutableClassDefBy("Lahnx;").methods.single {
            it.name == "ak" && it.returnType == "Ljava/lang/Long;" && it.parameterTypes.size == 2 &&
                it.parameterTypes[1] == "Lj${'$'}/time/Instant;"
        }.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p2 }, Lapp/morphe/extension/ghome/events/LocalPlayback;->seek(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                instance-of v1, v0, Ljava/lang/Long;
                if-eqz v1, :instant
                check-cast v0, Ljava/lang/Long;
                return-object v0
                :instant
                check-cast v0, Lj${'$'}/time/Instant;
                move-object p2, v0
            """
        )

        // Notifications (camera events come as Chime notifications, built here) start a background save.
        mutableClassDefBy("Laqmp;").methods.single {
            it.name == "f" && it.parameterTypes.size == 3 && it.parameterTypes[0] == "Laqsf;"
        }.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, Lapp/morphe/extension/ghome/events/BackgroundSaver;->onPush(Ljava/lang/Object;)V"
        )

        // The event details sheet's request for its event: local events are handed over directly.
        mutableClassDefBy("Locb;").methods.single {
            it.name == "e" && it.parameterTypes.size == 4 && it.returnType == "V"
        }.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p1 }, Lapp/morphe/extension/ghome/events/LocalRows;->openDetails(Ljava/lang/Object;Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """
        )

        // The Activity tab: each page of history items from Google gets the saved events in its span.
        mutableClassDefBy("Lron;").methods.single {
            it.name == "d" && it.parameterTypes.size == 1 && it.returnType == "V"
        }.apply {
            val index = instructions.withIndex().first { (i, instruction) ->
                instruction.opcode == Opcode.INVOKE_INTERFACE &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let {
                        it.name == "size" && it.definingClass == "Ljava/util/List;"
                    } && instructions.elementAtOrNull(i + 1)?.opcode == Opcode.IF_EQZ
            }.index
            val list = getInstruction<FiveRegisterInstruction>(index).registerC
            // After the size() call: the loop's exit branches to it, so both paths run the merge.
            addInstructions(
                index + 1,
                """
                    invoke-static { v$list }, Lapp/morphe/extension/ghome/events/ActivityRows;->merge(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$list
                    check-cast v$list, Ljava/util/List;
                """
            )
        }

        // Saved Activity items get their saved image once bound (the app's loader only fetches URLs).
        mutableClassDefBy("Lrnr;").methods.single {
            it.name == "I" && it.parameterTypes.size == 3 && it.parameterTypes[0] == "Lrnn;"
        }.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, Lapp/morphe/extension/ghome/events/ActivityRows;->bound(Ljava/lang/Object;Ljava/lang/Object;)V"
        )

        // Saved Activity items pass the store's time window check.
        HistoryWindowCheckFingerprint.method.apply {
            val index = instructions.withIndex().first { (i, instruction) ->
                instruction.opcode == Opcode.IGET_WIDE &&
                    ((instruction as ReferenceInstruction).reference as FieldReference).let { it.definingClass == "Lrnn;" && it.name == "c" } &&
                    instructions.elementAtOrNull(i + 1)?.opcode == Opcode.INVOKE_VIRTUAL
            }.index
            val item = (getInstruction(index) as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerB
            val result = getInstruction<OneRegisterInstruction>(index + 2).registerA
            addInstructions(
                index + 3,
                """
                    invoke-static { v$result }, Lapp/morphe/extension/ghome/events/ActivityRows;->keep(Z)Z
                    move-result v$result
                """
            )
            addInstruction(index, "invoke-static { v$item }, Lapp/morphe/extension/ghome/events/ActivityRows;->checking(Ljava/lang/Object;)V")
        }

        fun setString(method: String, value: String) =
            mutableClassDefBy(EXTENSION_CLASS).methods.first { it.name == method }.apply {
                val index = instructions.indexOfFirst { it.opcode == Opcode.CONST_STRING }
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                replaceInstruction(index, "const-string v$register, \"$value\"")
            }
        setString("sessionFields", sessionFields)
        setString("downloadMethod", download.name)
        fun setMarkerString(method: String, value: String) =
            mutableClassDefBy("Lapp/morphe/extension/ghome/events/EventMarker;").methods.first { it.name == method }.apply {
                val index = instructions.indexOfFirst { it.opcode == Opcode.CONST_STRING }
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                replaceInstruction(index, "const-string v$register, \"$value\"")
            }
        setMarkerString("sessionGetter", sessionGetter)

        // The history list's event row class (Instant start, Instant end, Session, List): saved
        // events are shown with it even when Google lists no event to copy.
        val rowParameters = listOf("Lj\$/time/Instant;", "Lj\$/time/Instant;", toString.definingClass, "Ljava/util/List;")
        val rowClass = classDefBy { classDef ->
            classDef.methods.any { method ->
                method.name == "<init>" && method.parameterTypes.map { it.toString() } == rowParameters
            }
        }
        fun javaName(type: String) = type.removePrefix("L").removeSuffix(";").replace('/', '.')
        mutableClassDefBy("Lapp/morphe/extension/ghome/events/LocalRows;").methods.first { it.name == "templateClasses" }.apply {
            val index = instructions.indexOfFirst { it.opcode == Opcode.CONST_STRING }
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            replaceInstruction(index, "const-string v$register, \"${javaName(rowClass.type)};${javaName(toString.definingClass)}\"")
        }
    }
}
