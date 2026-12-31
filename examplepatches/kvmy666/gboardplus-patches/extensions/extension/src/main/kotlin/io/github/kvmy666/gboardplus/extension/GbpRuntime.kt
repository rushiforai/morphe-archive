package io.github.kvmy666.gboardplus.extension

import android.app.Application
import android.content.Context
import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.view.View
import android.view.inputmethod.EditorInfo
import io.github.kvmy666.gboardplus.extension.clipimg.ClipImageFeature
import io.github.kvmy666.gboardplus.extension.migration.ModuleMigration
import io.github.kvmy666.gboardplus.extension.shake.ShakeController
import io.github.kvmy666.gboardplus.extension.trackpad.TrackpadState
import io.github.kvmy666.gboardplus.extension.undo.UndoEngine
import io.github.kvmy666.gboardplus.extension.vault.ClipboardDatabase

/**
 * Process-gated lifecycle runtime for the static Gboard+ extension.
 *
 * The hooks are body insertions into Gboard, so this object is the whole "Xposed entry point":
 * it decides whether this process is the default Gboard process, seeds preferences, opens the
 * clipboard vault lazily and keeps every fact to one log line per process.
 *
 * It creates the undo engine, the shake listener, the screenshot reconciler and the lazy
 * clipboard vault; the toolbar itself attaches through its own post-super call.
 */
object GbpRuntime {
    @Volatile
    private var initialized = false

    @Volatile
    private var vault: ClipboardDatabase? = null

    /** H1: called once from the Application class after its `super.onCreate()`. */
    @JvmStatic
    fun onAppCreate(application: Application) {
        try {
            if (!isDefaultProcess(application)) {
                GbpLog.once("app:skip", "app create skipped process=${processName()}")
                return
            }
            GbpLog.init(application)
            // One-time adoption of the module's Settings.Global prefs before defaults are seeded.
            ModuleMigration.migratePrefsIfNeeded(application)
            GbpPrefs.ensureDefaults(application)
            initialized = true
            GbpLog.once("app:create", "app create pkg=${application.packageName}")
        } catch (t: Throwable) {
            GbpLog.once("app:error", "app create failed ${t.javaClass.simpleName}")
        }
    }

    /** H2: post-super onStartInput. No editor text is read. */
    @JvmStatic
    fun onStartInput(service: InputMethodService, editorInfo: EditorInfo?) {
        try {
            if (!isDefaultProcess(service)) return
            GbpLog.once("startInput", "startInput")
            UndoEngine.onStartInput(service, editorInfo)
            // A new field owns a fresh gesture state: never carry the previous field's
            // single/multi-line flag or selection anchor across it.
            val info = editorInfo ?: service.currentInputEditorInfo
            TrackpadState.isMultiLine =
                (((info?.inputType ?: 0) and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0)
            TrackpadState.selAnchor = -1
            TrackpadState.controller?.onFieldChanged()
        } catch (t: Throwable) {
            GbpLog.once("startInput:error", "startInput failed ${t.javaClass.simpleName}")
        }
    }

    /** H3: post-super onUpdateSelection. Logged once, never per selection event. */
    @JvmStatic
    fun onUpdateSelection(service: InputMethodService) {
        try {
            if (!isDefaultProcess(service)) return
            GbpLog.once("updateSelection", "updateSelection")
            // Release the trackpad's in-flight vertical key first (module order: ack then diff).
            TrackpadState.controller?.onSelectionAck()
            UndoEngine.onUpdateSelection(service)
        } catch (t: Throwable) {
            GbpLog.once("updateSelection:error", "updateSelection failed ${t.javaClass.simpleName}")
        }
    }

    /** H4: post-super onStartInputView. Seeds prefs, refreshes the cache and opens the vault. */
    @JvmStatic
    fun onStartInputView(service: InputMethodService, editorInfo: EditorInfo?) {
        try {
            val context = service.applicationContext ?: return
            if (!isDefaultProcess(context)) return
            if (!initialized) {
                GbpLog.init(context)
                initialized = true
            }
            GbpPrefs.ensureDefaults(context)
            val enabled = GbpPrefs.bool(context, "keyboard_enhancer_enabled")
            GbpLog.once("startInputView", "startInputView enabled=$enabled")
            // inputType == 0 → the input restarted on something that holds no text.
            if (editorInfo?.inputType == 0) {
                TrackpadState.controller?.onInputRestartedNonEditable()
            }
            ensureVault(context)
            ClipImageFeature.reconcileScreenshots(context)
            ShakeController.register(context)
        } catch (t: Throwable) {
            GbpLog.once("startInputView:error", "startInputView failed ${t.javaClass.simpleName}")
        }
    }

    /** H5: before every onFinishInputView return. The unregister is deliberately ungated. */
    @JvmStatic
    fun onFinishInputView(service: InputMethodService) {
        // H5 fix: the sensor must go away whenever the keyboard hides, even in a process the
        // rest of the runtime would skip. This is before the process-name gate on purpose.
        try {
            ShakeController.unregister()
        } catch (t: Throwable) {
            GbpLog.once("finishInputView:shake", "finishInputView shake unregister failed ${t.javaClass.simpleName}")
        }
        try {
            if (!isDefaultProcess(service)) return
            GbpLog.once("finishInputView", "finishInputView")
            UndoEngine.onFinishInputView()
        } catch (t: Throwable) {
            GbpLog.once("finishInputView:error", "finishInputView failed ${t.javaClass.simpleName}")
        }
    }

    /** H7: post-super setInputView; the toolbar controller attaches in its own call. */
    @JvmStatic
    fun onSetInputView(service: InputMethodService, view: View?) {
        try {
            if (!isDefaultProcess(service)) return
            val viewClass = view?.javaClass?.name ?: "null"
            GbpLog.once("setInputView", "setInputView view=$viewClass")
        } catch (t: Throwable) {
            GbpLog.once("setInputView:error", "setInputView failed ${t.javaClass.simpleName}")
        }
    }

    /**
     * Open the clipboard vault once per process and commit any text tombstone left by a previous
     * process. The instance is cached; a failed open leaves the vault null and is logged once.
     */
    @JvmStatic
    fun ensureVault(context: Context): ClipboardDatabase? {
        vault?.let { return it }
        synchronized(this) {
            vault?.let { return it }
            return try {
                val appContext = context.applicationContext ?: context
                val maxEntries = GbpPrefs.int(context, "clipboard_max_entries")
                val opened = ClipboardDatabase(appContext, maxEntries)
                opened.resolveStalePending()
                vault = opened
                GbpLog.once("vault:open", "vault opened max=$maxEntries")
                opened
            } catch (t: Throwable) {
                GbpLog.once("vault:error", "vault open failed ${t.javaClass.simpleName}")
                null
            }
        }
    }

    private fun isDefaultProcess(context: Context): Boolean =
        context.packageName == processName()

    private fun processName(): String = try {
        Application.getProcessName()
    } catch (_: Throwable) {
        ""
    }
}
