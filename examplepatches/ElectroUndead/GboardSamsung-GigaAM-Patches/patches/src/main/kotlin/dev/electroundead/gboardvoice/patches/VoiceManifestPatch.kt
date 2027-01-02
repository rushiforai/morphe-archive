package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.PublicXmlManager
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val VALUES_STRINGS_PATH = "res/values/strings.xml"
private const val VALUES_RU_STRINGS_PATH = "res/values-ru/strings.xml"
private const val EMPTY_RESOURCES_XML = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources/>\n"
private const val TTS_PROCESS_TEXT_LABEL_RES = "gboard_tts_process_text_label"
private const val TTS_TILE_LABEL_RES = "gboard_tts_tile_label"
private const val TTS_TILE_ICON_RES = "gboard_tts_tile_icon"
private const val TTS_TILE_ICON_PATH = "res/drawable/gboard_tts_tile_icon.xml"
private const val TTS_ACCESSIBILITY_LABEL_RES = "gboard_tts_accessibility_label"
private const val TTS_ACCESSIBILITY_DESC_RES = "gboard_tts_accessibility_desc"
private const val TTS_ACCESSIBILITY_XML_RES = "gboard_tts_accessibility"
private const val TTS_ACCESSIBILITY_XML_PATH = "res/xml/gboard_tts_accessibility.xml"
private const val TTS_ENGINE_LABEL_RES = "gboard_tts_engine_label"
private const val TTS_ACCESSIBILITY_XML = """<?xml version="1.0" encoding="utf-8"?>
<accessibility-service xmlns:android="http://schemas.android.com/apk/res/android"
    android:description="@string/gboard_tts_accessibility_desc"
    android:accessibilityEventTypes="typeWindowStateChanged"
    android:accessibilityFeedbackType="feedbackSpoken"
    android:notificationTimeout="300"
    android:canRetrieveWindowContent="true"
    android:accessibilityFlags="flagDefault|flagRetrieveInteractiveWindows|flagIncludeNotImportantViews" />
"""
private const val TTS_TILE_ICON_XML = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M3,9v6h4l5,5V4L7,9H3zM16.5,12c0,-1.77 -1.02,-3.29 -2.5,-4.03v8.05c1.48,-0.73 2.5,-2.25 2.5,-4.02zM14,3.23v2.06c2.89,0.86 5,3.54 5,6.71s-2.11,5.85 -5,6.71v2.06c4.01,-0.91 7,-4.49 7,-8.77s-2.99,-7.86 -7,-8.77z"/>
</vector>
"""

internal val voiceManifestPatch = resourcePatch(
    description = "Register GigaAM-Dev voice setup activity, model receiver, TTS components, and permissions.",
) {
    compatibleWith(VoiceConstants.STOCK)
    finalize {
        ensureTtsResources(this)
        applyVoiceManifest(this)
    }
}

private fun ensureTtsResources(context: ResourcePatchContext) = with(context) {
    runCatching { decode(VALUES_STRINGS_PATH) }
    runCatching { decode(VALUES_RU_STRINGS_PATH) }

    document(VALUES_STRINGS_PATH).use { doc ->
        upsertStringResource(doc, TTS_PROCESS_TEXT_LABEL_RES, "\uD83D\uDD0A Read (Gboard)")
        upsertStringResource(doc, TTS_TILE_LABEL_RES, "Read (Gboard)")
        upsertStringResource(doc, TTS_ACCESSIBILITY_LABEL_RES, "Gboard ASR — Screen Reader TTS")
        upsertStringResource(
            doc,
            TTS_ACCESSIBILITY_DESC_RES,
            "Lets Gboard ASR read the rest of a line, paragraph, or screen when you select the start of text and tap Read aloud. Text is never sent anywhere and is only read on demand.",
        )
        upsertStringResource(doc, TTS_ENGINE_LABEL_RES, "Gboard ASR — Offline TTS")
    }

    val ruFile = this[VALUES_RU_STRINGS_PATH, false]
    if (!ruFile.isFile) {
        ruFile.parentFile?.mkdirs()
        ruFile.writeText(EMPTY_RESOURCES_XML, Charsets.UTF_8)
    }
    document(VALUES_RU_STRINGS_PATH).use { doc ->
        upsertStringResource(doc, TTS_PROCESS_TEXT_LABEL_RES, "\uD83D\uDD0A Озвучить (Gboard)")
        upsertStringResource(doc, TTS_TILE_LABEL_RES, "Озвучить (Gboard)")
        upsertStringResource(doc, TTS_ACCESSIBILITY_LABEL_RES, "Gboard ASR — Озвучка с экрана")
        upsertStringResource(
            doc,
            TTS_ACCESSIBILITY_DESC_RES,
            "Позволяет дочитывать строку, абзац или экран целиком, когда вы выделяете начало текста и нажимаете «Озвучить». Текст никуда не отправляется и считывается только по вашему нажатию.",
        )
        upsertStringResource(doc, TTS_ENGINE_LABEL_RES, "Gboard ASR — Офлайн TTS")
    }

    val iconFile = this[TTS_TILE_ICON_PATH, false]
    iconFile.parentFile?.mkdirs()
    iconFile.writeText(TTS_TILE_ICON_XML, Charsets.UTF_8)

    val accXmlFile = this[TTS_ACCESSIBILITY_XML_PATH, false]
    accXmlFile.parentFile?.mkdirs()
    accXmlFile.writeText(TTS_ACCESSIBILITY_XML, Charsets.UTF_8)

    PublicXmlManager(this["res/values/public.xml"]).use { publicIds ->
        publicIds.createPublicId("string", TTS_PROCESS_TEXT_LABEL_RES)
        publicIds.createPublicId("string", TTS_TILE_LABEL_RES)
        publicIds.createPublicId("string", TTS_ACCESSIBILITY_LABEL_RES)
        publicIds.createPublicId("string", TTS_ACCESSIBILITY_DESC_RES)
        publicIds.createPublicId("string", TTS_ENGINE_LABEL_RES)
        publicIds.createPublicId("drawable", TTS_TILE_ICON_RES)
        publicIds.createPublicId("xml", TTS_ACCESSIBILITY_XML_RES)
    }
}

private fun applyVoiceManifest(context: ResourcePatchContext) = with(context) {
    document("AndroidManifest.xml").use { document ->
        val manifest = document.documentElement
        val packageName = manifest.getAttribute("package")
        check(packageName.isNotBlank()) { "Could not read package name from AndroidManifest.xml" }
        val application = manifest.childElements("application").firstOrNull()
            ?: error("Could not find application element in AndroidManifest.xml")

        ensureUsesPermission(document, "android.permission.RECORD_AUDIO")
        ensureUsesPermission(document, "android.permission.INTERNET")
        ensureUsesPermission(document, "android.permission.MANAGE_EXTERNAL_STORAGE")
        ensureUsesPermission(document, "android.permission.POST_NOTIFICATIONS")
        ensureUsesPermission(document, "android.permission.WAKE_LOCK")
        ensureUsesPermission(document, "android.permission.FOREGROUND_SERVICE")
        ensureUsesPermission(document, "android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK")

        val queries = manifest.childElements("queries").firstOrNull()
            ?: document.createElement("queries").also { manifest.insertBefore(it, application) }
        val hasTtsIntent = queries.childElements("intent").any { intentEl ->
            intentEl.childElements("action").any {
                it.androidAttribute("name") == "android.intent.action.TTS_SERVICE"
            }
        }
        if (!hasTtsIntent) {
            val intentEl = document.createElement("intent")
            val actionEl = document.createElement("action")
            actionEl.setAndroidAttribute("name", "android.intent.action.TTS_SERVICE")
            intentEl.appendChild(actionEl)
            queries.appendChild(intentEl)
        }
        val hasMyTtsPackage = queries.childElements("package").any {
            it.androidAttribute("name") == VoiceConstants.MYTTS_PACKAGE
        }
        if (!hasMyTtsPackage) {
            val pkgEl = document.createElement("package")
            pkgEl.setAndroidAttribute("name", VoiceConstants.MYTTS_PACKAGE)
            queries.appendChild(pkgEl)
        }

        val setupActivity = application.childElements("activity").firstOrNull {
            it.androidAttribute("name") == VoiceConstants.SETUP_ACTIVITY_CLASS
        } ?: document.createElement("activity").also { application.appendChild(it) }
        setupActivity.setAndroidAttribute("name", VoiceConstants.SETUP_ACTIVITY_CLASS)
        setupActivity.setAndroidAttribute("exported", "false")
        setupActivity.setAndroidAttribute("excludeFromRecents", "true")
        setupActivity.setAndroidAttribute("clearTaskOnLaunch", "true")
        setupActivity.setAndroidAttribute("launchMode", "singleTask")
        setupActivity.setAndroidAttribute("taskAffinity", "")
        setupActivity.setAndroidAttribute(
            "configChanges",
            "orientation|screenSize|smallestScreenSize|screenLayout|uiMode",
        )
        setupActivity.setAndroidAttribute("theme", "@android:style/Theme.Translucent.NoTitleBar")

        val receiver = application.childElements("receiver").firstOrNull {
            it.androidAttribute("name") == VoiceConstants.MODEL_RECEIVER_CLASS
        } ?: document.createElement("receiver").also { application.appendChild(it) }
        receiver.setAndroidAttribute("name", VoiceConstants.MODEL_RECEIVER_CLASS)
        receiver.setAndroidAttribute("exported", "true")
        val hasAction = receiver.childElements("intent-filter").any { filter ->
            filter.childElements("action").any { it.androidAttribute("name") == VoiceConstants.CONTROL_ACTION }
        }
        if (!hasAction) {
            val intentFilter = document.createElement("intent-filter")
            val action = document.createElement("action")
            action.setAndroidAttribute("name", VoiceConstants.CONTROL_ACTION)
            intentFilter.appendChild(action)
            receiver.appendChild(intentFilter)
        }

        val ttsProvider = application.childElements("provider").firstOrNull {
            it.androidAttribute("name") == VoiceConstants.TTS_AUDIO_PROVIDER_CLASS
        } ?: document.createElement("provider").also { application.appendChild(it) }
        ttsProvider.setAndroidAttribute("name", VoiceConstants.TTS_AUDIO_PROVIDER_CLASS)
        ttsProvider.setAndroidAttribute("authorities", "$packageName.tts_audio")
        ttsProvider.setAndroidAttribute("exported", "false")
        ttsProvider.setAndroidAttribute("grantUriPermissions", "true")

        val ttsSettingsActivity = application.childElements("activity").firstOrNull {
            it.androidAttribute("name") == VoiceConstants.TTS_SETTINGS_ACTIVITY_CLASS
        } ?: document.createElement("activity").also { application.appendChild(it) }
        ttsSettingsActivity.setAndroidAttribute("name", VoiceConstants.TTS_SETTINGS_ACTIVITY_CLASS)
        ttsSettingsActivity.setAndroidAttribute("exported", "false")
        ttsSettingsActivity.setAndroidAttribute(
            "configChanges",
            "orientation|screenSize|smallestScreenSize|screenLayout|uiMode",
        )

        val ttsProcessTextActivity = application.childElements("activity").firstOrNull {
            it.androidAttribute("name") == VoiceConstants.TTS_PROCESS_TEXT_ACTIVITY_CLASS
        } ?: document.createElement("activity").also { application.appendChild(it) }
        ttsProcessTextActivity.setAndroidAttribute("name", VoiceConstants.TTS_PROCESS_TEXT_ACTIVITY_CLASS)
        ttsProcessTextActivity.setAndroidAttribute("label", "@string/$TTS_PROCESS_TEXT_LABEL_RES")
        ttsProcessTextActivity.setAndroidAttribute("exported", "true")
        ttsProcessTextActivity.setAndroidAttribute("excludeFromRecents", "true")
        ttsProcessTextActivity.setAndroidAttribute("noHistory", "true")
        ttsProcessTextActivity.setAndroidAttribute("taskAffinity", "")
        ttsProcessTextActivity.setAndroidAttribute("theme", "@android:style/Theme.Translucent.NoTitleBar")
        ensureTextIntentFilter(document, ttsProcessTextActivity, "android.intent.action.PROCESS_TEXT", priority = 999)
        ensureTextIntentFilter(document, ttsProcessTextActivity, "android.intent.action.SEND")

        val ttsControlReceiver = application.childElements("receiver").firstOrNull {
            it.androidAttribute("name") == VoiceConstants.TTS_CONTROL_RECEIVER_CLASS
        } ?: document.createElement("receiver").also { application.appendChild(it) }
        ttsControlReceiver.setAndroidAttribute("name", VoiceConstants.TTS_CONTROL_RECEIVER_CLASS)
        ttsControlReceiver.setAndroidAttribute("exported", "false")
        val controlFilter = ttsControlReceiver.childElements("intent-filter").firstOrNull()
            ?: document.createElement("intent-filter").also { ttsControlReceiver.appendChild(it) }
        ensureAction(document, controlFilter, VoiceConstants.TTS_ACTION_STOP)
        ensureAction(document, controlFilter, VoiceConstants.TTS_ACTION_CYCLE_SPEED)
        ensureAction(document, controlFilter, VoiceConstants.TTS_ACTION_SPEED_DOWN)
        ensureAction(document, controlFilter, VoiceConstants.TTS_ACTION_SPEED_UP)

        val ttsQuickTile = application.childElements("service").firstOrNull {
            it.androidAttribute("name") == VoiceConstants.TTS_QUICK_TILE_SERVICE_CLASS
        } ?: document.createElement("service").also { application.appendChild(it) }
        ttsQuickTile.setAndroidAttribute("name", VoiceConstants.TTS_QUICK_TILE_SERVICE_CLASS)
        ttsQuickTile.setAndroidAttribute("label", "@string/$TTS_TILE_LABEL_RES")
        ttsQuickTile.setAndroidAttribute("icon", "@drawable/$TTS_TILE_ICON_RES")
        ttsQuickTile.setAndroidAttribute("permission", "android.permission.BIND_QUICK_SETTINGS_TILE")
        ttsQuickTile.setAndroidAttribute("exported", "true")
        val hasTileFilter = ttsQuickTile.childElements("intent-filter").any { filter ->
            filter.childElements("action").any {
                it.androidAttribute("name") == "android.service.quicksettings.action.QS_TILE"
            }
        }
        if (!hasTileFilter) {
            val tileFilter = document.createElement("intent-filter")
            ensureAction(document, tileFilter, "android.service.quicksettings.action.QS_TILE")
            ttsQuickTile.appendChild(tileFilter)
        }

        val ttsScreenReader = application.childElements("service").firstOrNull {
            it.androidAttribute("name") == VoiceConstants.TTS_SCREEN_READER_SERVICE_CLASS
        } ?: document.createElement("service").also { application.appendChild(it) }
        ttsScreenReader.setAndroidAttribute("name", VoiceConstants.TTS_SCREEN_READER_SERVICE_CLASS)
        ttsScreenReader.setAndroidAttribute("label", "@string/$TTS_ACCESSIBILITY_LABEL_RES")
        ttsScreenReader.setAndroidAttribute("permission", "android.permission.BIND_ACCESSIBILITY_SERVICE")
        ttsScreenReader.setAndroidAttribute("exported", "true")
        val hasAccFilter = ttsScreenReader.childElements("intent-filter").any { filter ->
            filter.childElements("action").any {
                it.androidAttribute("name") == "android.accessibilityservice.AccessibilityService"
            }
        }
        if (!hasAccFilter) {
            val accFilter = document.createElement("intent-filter")
            ensureAction(document, accFilter, "android.accessibilityservice.AccessibilityService")
            ttsScreenReader.appendChild(accFilter)
        }
        val hasAccMeta = ttsScreenReader.childElements("meta-data").any {
            it.androidAttribute("name") == "android.accessibilityservice"
        }
        if (!hasAccMeta) {
            val meta = document.createElement("meta-data")
            meta.setAndroidAttribute("name", "android.accessibilityservice")
            meta.setAndroidAttribute("resource", "@xml/$TTS_ACCESSIBILITY_XML_RES")
            ttsScreenReader.appendChild(meta)
        }

        val ttsPlaybackService = application.childElements("service").firstOrNull {
            it.androidAttribute("name") == VoiceConstants.TTS_PLAYBACK_SERVICE_CLASS
        } ?: document.createElement("service").also { application.appendChild(it) }
        ttsPlaybackService.setAndroidAttribute("name", VoiceConstants.TTS_PLAYBACK_SERVICE_CLASS)
        ttsPlaybackService.setAndroidAttribute("exported", "false")
        ttsPlaybackService.setAndroidAttribute("foregroundServiceType", "mediaPlayback")

        val ttsSystemService = application.childElements("service").firstOrNull {
            it.androidAttribute("name") == VoiceConstants.TTS_SYSTEM_SERVICE_CLASS
        } ?: document.createElement("service").also { application.appendChild(it) }
        ttsSystemService.setAndroidAttribute("name", VoiceConstants.TTS_SYSTEM_SERVICE_CLASS)
        ttsSystemService.setAndroidAttribute("label", "@string/$TTS_ENGINE_LABEL_RES")
        ttsSystemService.setAndroidAttribute("exported", "true")
        val hasSysTtsFilter = ttsSystemService.childElements("intent-filter").any { filter ->
            filter.childElements("action").any {
                it.androidAttribute("name") == "android.intent.action.TTS_SERVICE"
            }
        }
        if (!hasSysTtsFilter) {
            val sysFilter = document.createElement("intent-filter")
            ensureAction(document, sysFilter, "android.intent.action.TTS_SERVICE")
            val cat = document.createElement("category")
            cat.setAndroidAttribute("name", "android.intent.category.DEFAULT")
            sysFilter.appendChild(cat)
            ttsSystemService.appendChild(sysFilter)
        }
    }
}

private fun ensureTextIntentFilter(
    document: Document,
    parent: Element,
    actionName: String,
    priority: Int? = null,
) {
    val existing = parent.childElements("intent-filter").firstOrNull { filter ->
        filter.childElements("action").any { it.androidAttribute("name") == actionName }
    }
    if (existing != null) {
        if (priority != null) existing.setAndroidAttribute("priority", priority.toString())
        return
    }
    val filter = document.createElement("intent-filter")
    if (priority != null) filter.setAndroidAttribute("priority", priority.toString())
    ensureAction(document, filter, actionName)
    val category = document.createElement("category")
    category.setAndroidAttribute("name", "android.intent.category.DEFAULT")
    filter.appendChild(category)
    val data = document.createElement("data")
    data.setAndroidAttribute("mimeType", "text/plain")
    filter.appendChild(data)
    parent.appendChild(filter)
}

private fun ensureAction(document: Document, filter: Element, actionName: String) {
    val exists = filter.childElements("action").any { it.androidAttribute("name") == actionName }
    if (exists) return
    val action = document.createElement("action")
    action.setAndroidAttribute("name", actionName)
    filter.appendChild(action)
}
