package hooman.morphe.patches.swiftkey.voice

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import hooman.morphe.patches.swiftkey.Localized
import hooman.morphe.patches.swiftkey.addLocalizedStrings
import hooman.morphe.patches.swiftkey.layout.defaultLanguagesPatch
import hooman.morphe.patches.swiftkey.login.disableMsalBrowserPreflightPatch
import hooman.morphe.patches.swiftkey.mods.modsSettingsScreenPatch
import hooman.morphe.patches.swiftkey.privacy.enableBackupsPatch
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility
import java.io.File

private const val HOOK_CLASS = "Lhooman/morphe/extension/swiftkey/gigaam/GigaAmVoiceHook;"
private const val SERVICE_CLASS = "hooman.morphe.extension.swiftkey.gigaam.GigaAmRecognitionService"
private const val SETTINGS_CLASS = "hooman.morphe.extension.swiftkey.gigaam.GigaAmSettingsActivity"

private val removeStockWhisperModelOption = booleanOption(
    key = "removeStockWhisperModel",
    default = true,
    title = "Remove stock Microsoft AI voice model",
    description = "Deletes the bundled 153 MB Whisper model (ggml-small-q4_1.bin) to keep the APK compact. Turn off if you want to keep SwiftKey's built-in offline AI voice input alongside GigaAM.",
    required = true,
)

private val gigaAmVoiceResourcesPatch = resourcePatch(
    description = "Registers the GigaAM recognition service, the GigaAM settings screen and adds sherpa-onnx libraries for arm64-v8a.",
) {
    compatibleWith(swiftKeyCompatibility)

    execute {
        val packageName = document("AndroidManifest.xml").use { it.documentElement.getAttribute("package") }
        addLocalizedStrings(mapOf(
            "gigaam_voice_label" to Localized(
                ru = "Голосовой ввод GigaAM",
                en = "GigaAM voice input",
                es = "Dictado por voz GigaAM",
            ),
            "gigaam_voice_title" to Localized(
                ru = "Голосовой ввод GigaAM (ONNX / GGUF)",
                en = "GigaAM voice input (ONNX / GGUF)",
                es = "Dictado por voz GigaAM (ONNX / GGUF)",
            ),
            "gigaam_voice_summary" to Localized(
                ru = "Офлайн-диктовка, модели и режим работы",
                en = "Offline dictation, models and engine mode",
                es = "Dictado sin conexión, modelos y modo",
            ),
        ))

        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val permName = "android.permission.MANAGE_EXTERNAL_STORAGE"
            val existingPerms = doc.getElementsByTagName("uses-permission")
            var hasManageStorage = false
            for (i in 0 until existingPerms.length) {
                val el = existingPerms.item(i) as? org.w3c.dom.Element
                if (el?.getAttribute("android:name") == permName) {
                    hasManageStorage = true
                    break
                }
            }
            if (!hasManageStorage) {
                val perm = doc.createElement("uses-permission")
                perm.setAttribute("android:name", permName)
                manifest.appendChild(perm)
            }

            val app = doc.getElementsByTagName("application").item(0)
                ?: error("Missing <application> in AndroidManifest.xml")
            // Set extractNativeLibs="true" so compressed .so files produced by Morphe Manager
            // and Morphe CLI install cleanly without res=-2 and keep APK size around ~120-125 MB.
            (app as org.w3c.dom.Element).setAttribute("android:extractNativeLibs", "true")
            val service = doc.createElement("service")
            service.setAttribute("android:name", SERVICE_CLASS)
            service.setAttribute("android:exported", "false")
            val intentFilter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.speech.RecognitionService")
            intentFilter.appendChild(action)
            service.appendChild(intentFilter)
            app.appendChild(service)

            val activity = doc.createElement("activity")
            activity.setAttribute("android:name", SETTINGS_CLASS)
            activity.setAttribute("android:exported", "true")
            activity.setAttribute("android:label", "@string/gigaam_voice_label")
            app.appendChild(activity)
        }

        val libs = listOf(
            "libonnxruntime.so",
            "libsherpa-onnx-c-api.so",
            "libsherpa-onnx-cxx-api.so",
            "libsherpa-onnx-jni.so",
            "libc++_shared.so",
            "libggml-base.so",
            "libggml-cpu.so",
            "libggml.so",
            "libtranscribe.so",
            "libtranscribe_jni.so",
            "libtinyasr_jni.so",
        )
        val cl = object {}.javaClass.classLoader
        for (lib in libs) {
            val stream = cl.getResourceAsStream("gigaam/lib/arm64-v8a/$lib")
                ?: error("Missing bundled native library: gigaam/lib/arm64-v8a/$lib")
            val outFile: File = get("lib/arm64-v8a/$lib", copy = false)
            outFile.parentFile?.mkdirs()
            stream.use { input -> outFile.outputStream().use { output -> input.copyTo(output) } }
        }

        // Remove Microsoft's stock 153 MB Whisper small model from 9.13.21.4+
        // when enabled (default) so the patched APK stays compact when using GigaAM.
        if (removeStockWhisperModelOption.value != false
            && listApkEntries("assets/").any { it == "assets/ggml-small-q4_1.bin" }
        ) {
            delete("assets/ggml-small-q4_1.bin")
        }
    }
}

@Suppress("unused")
val gigaAmVoiceInputPatch = bytecodePatch(
    name = "Offline GigaAM v4 voice input",
    description = "Author: ElectroUndead · source: https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice\n\nAdds offline GigaAM v4 voice input (sherpa-onnx) to SwiftKey with a switch between GigaAM and the stock system voice input.",
    default = true,
) {
    compatibleWith(swiftKeyCompatibility)
    removeStockWhisperModelOption()
    dependsOn(
        gigaAmVoiceResourcesPatch,
        modsSettingsScreenPatch,
        disableMsalBrowserPreflightPatch,
        enableBackupsPatch,
        defaultLanguagesPatch,
    )
    extendWith("extensions/swiftkey.mpe")

    execute {
        // The stock voice resolver's R8 name changes every release (Lw50/p0; in
        // 9.13.19.3, Lx50/l0; in 9.13.21.4). Its shape a(PackageManager)ComponentName
        // is unique across the dex set (Intent.resolveActivity has another name).
        val resolvers = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            cls.methods.filter {
                it.name == "a" &&
                    it.returnType == "Landroid/content/ComponentName;" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/pm/PackageManager;")
            }.forEach { resolvers += cls.type to it.toString() }
        }
        val (resolverType, resolverSignature) = resolvers.singleOrNull()
            ?: error("SwiftKey voice resolver a(PackageManager)ComponentName was not unique (${resolvers.size} found)")
        val method = mutableClassDefBy(resolverType).methods.single { it.toString() == resolverSignature }

        val firstInsn = requireNotNull(method.implementation).instructions.first()
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, $HOOK_CLASS->resolveRecognitionService(Landroid/content/pm/PackageManager;)Landroid/content/ComponentName;
                move-result-object v0
                if-eqz v0, :stock_voice_resolver
                return-object v0
            """.trimIndent(),
            ExternalLabel("stock_voice_resolver", firstInsn),
        )
        val kbClass = mutableClassDefBy("Lcom/touchtype/KeyboardService;")
        val imsMethod = kbClass.methods.firstOrNull { it.name == "onStartInputView" }
            ?: kbClass.methods.firstOrNull { it.name == "onCreate" }
            ?: error("Missing onStartInputView/onCreate in com.touchtype.KeyboardService")
        imsMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, $HOOK_CLASS->setInputMethodService(Landroid/inputmethodservice/InputMethodService;)V
            """.trimIndent(),
        )

        // The toolbar mic in 9.13.21.4 opens VoiceInputHelperActivity, which
        // delegates to an external recognizer activity via RecognizerIntent
        // and never consults the resolver above. Intercept it here: when a
        // custom engine is selected and ready, drive our own service through
        // SpeechRecognizer instead of falling through to the system chooser.
        val helperClass = mutableClassDefBy("Lcom/swiftkey/voice/VoiceInputHelperActivity;")
        val helperOnCreate = helperClass.methods.single {
            it.name == "onCreate" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;")
        }
        // Insert AFTER the stock super.onCreate() call (index 1): returning
        // before it crashes with SuperNotCalledException.
        val secondHelperInsn = requireNotNull(helperOnCreate.implementation).instructions[1]
        helperOnCreate.addInstructionsWithLabels(
            1,
            """
                invoke-static {p0}, $HOOK_CLASS->tryStartCustom(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :stock_voice_helper
                return-void
            """.trimIndent(),
            ExternalLabel("stock_voice_helper", secondHelperInsn),
        )
    }
}
