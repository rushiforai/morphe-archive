package io.github.kvmy666.gboardplus.extension

import android.app.Application
import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import io.github.kvmy666.gboardplus.extension.search.SearchGate

/**
 * The complete smali-facing ABI of the Gboard+ extension.
 *
 * Every method takes framework types only, so the obfuscated Gboard classes never appear in a
 * signature and an obfuscation change cannot break the call. The smali insertions invoke these
 * exact names; the signatures are asserted by `P1LifecyclePatchTest`.
 *
 * Lifecycle hooks are split into an entry call and a no-argument after call:
 *
 * - `onXEnter(service, args...)` runs at the first instruction of Gboard's override, while the
 *   parameter registers (p0, p1, ...) still hold their entry values. It only stores the arguments.
 * - `onXAfter()` runs at the post-super or pre-return point and re-reads the stored arguments.
 *   Its `invoke-static {}` form names no register, so Gboard's own code may freely overwrite the
 *   parameter registers between the two calls (the lifecycle insertion VerifyError: `p0` was reused as a scratch
 *   register before the return).
 *
 * Each hook has its own slot, so a reentrant super call (for example `onStartInput` calling
 * `onUpdateSelection`) cannot consume another hook's arguments.
 *
 * Each method is guarded: a failure inside the extension must leave the stock keyboard working,
 * never propagate back into Gboard. No Kotlin default arguments are used here because smali
 * calls the compiled Java signatures directly.
 */
object ExtensionHooks {
    private class StartInputState(
        val service: InputMethodService,
        val editorInfo: EditorInfo?,
    )

    private class StartInputViewState(
        val service: InputMethodService,
        val editorInfo: EditorInfo?,
    )

    @Volatile
    private var pendingApp: Application? = null

    @Volatile
    private var pendingStartInput: StartInputState? = null

    @Volatile
    private var pendingUpdateSelection: InputMethodService? = null

    @Volatile
    private var pendingStartInputView: StartInputViewState? = null

    @Volatile
    private var pendingFinishInputView: InputMethodService? = null

    @JvmStatic
    fun onAppEnter(application: Application) {
        try {
            pendingApp = application
        } catch (t: Throwable) {
            GbpLog.once("hook:app:enter", "onAppEnter failed ${t.javaClass.simpleName}")
        }
    }

    @JvmStatic
    fun onAppAfter() {
        try {
            val application = pendingApp
            pendingApp = null
            if (application == null) {
                GbpLog.once("hook:app:missing", "onAppAfter without onAppEnter")
                return
            }
            GbpRuntime.onAppCreate(application)
        } catch (t: Throwable) {
            GbpLog.once("hook:app", "onAppAfter failed ${t.javaClass.simpleName}")
        }
    }

    @JvmStatic
    fun onStartInputEnter(service: InputMethodService, editorInfo: EditorInfo?) {
        try {
            pendingStartInput = StartInputState(service, editorInfo)
        } catch (t: Throwable) {
            GbpLog.once("hook:startInput:enter", "onStartInputEnter failed ${t.javaClass.simpleName}")
        }
    }

    @JvmStatic
    fun onStartInputAfter() {
        try {
            val state = pendingStartInput
            pendingStartInput = null
            if (state == null) {
                GbpLog.once("hook:startInput:missing", "onStartInputAfter without onStartInputEnter")
                return
            }
            GbpRuntime.onStartInput(state.service, state.editorInfo)
        } catch (t: Throwable) {
            GbpLog.once("hook:startInput", "onStartInputAfter failed ${t.javaClass.simpleName}")
        }
    }

    @JvmStatic
    fun onUpdateSelectionEnter(service: InputMethodService) {
        try {
            pendingUpdateSelection = service
        } catch (t: Throwable) {
            GbpLog.once("hook:updateSelection:enter", "onUpdateSelectionEnter failed ${t.javaClass.simpleName}")
        }
    }

    @JvmStatic
    fun onUpdateSelectionAfter() {
        try {
            val service = pendingUpdateSelection
            pendingUpdateSelection = null
            if (service == null) {
                GbpLog.once("hook:updateSelection:missing", "onUpdateSelectionAfter without onUpdateSelectionEnter")
                return
            }
            GbpRuntime.onUpdateSelection(service)
        } catch (t: Throwable) {
            GbpLog.once("hook:updateSelection", "onUpdateSelectionAfter failed ${t.javaClass.simpleName}")
        }
    }

    @JvmStatic
    fun onStartInputViewEnter(service: InputMethodService, editorInfo: EditorInfo?) {
        try {
            pendingStartInputView = StartInputViewState(service, editorInfo)
        } catch (t: Throwable) {
            GbpLog.once("hook:startInputView:enter", "onStartInputViewEnter failed ${t.javaClass.simpleName}")
        }
    }

    @JvmStatic
    fun onStartInputViewAfter() {
        try {
            val state = pendingStartInputView
            pendingStartInputView = null
            if (state == null) {
                GbpLog.once("hook:startInputView:missing", "onStartInputViewAfter without onStartInputViewEnter")
                return
            }
            GbpRuntime.onStartInputView(state.service, state.editorInfo)
        } catch (t: Throwable) {
            GbpLog.once("hook:startInputView", "onStartInputViewAfter failed ${t.javaClass.simpleName}")
        }
    }

    @JvmStatic
    fun onFinishInputViewEnter(service: InputMethodService) {
        try {
            pendingFinishInputView = service
        } catch (t: Throwable) {
            GbpLog.once("hook:finishInputView:enter", "onFinishInputViewEnter failed ${t.javaClass.simpleName}")
        }
    }

    @JvmStatic
    fun onFinishInputViewAfter() {
        try {
            val service = pendingFinishInputView
            pendingFinishInputView = null
            if (service == null) {
                GbpLog.once("hook:finishInputView:missing", "onFinishInputViewAfter without onFinishInputViewEnter")
                return
            }
            GbpRuntime.onFinishInputView(service)
        } catch (t: Throwable) {
            GbpLog.once("hook:finishInputView", "onFinishInputViewAfter failed ${t.javaClass.simpleName}")
        }
    }

    @JvmStatic
    fun onSetInputView(service: InputMethodService, view: View?) {
        try {
            GbpRuntime.onSetInputView(service, view)
        } catch (t: Throwable) {
            GbpLog.once("hook:setInputView", "onSetInputView failed ${t.javaClass.simpleName}")
        }
    }

    /** Search redirect: wrap the real connection once; SearchGate keeps the wrapper cached. */
    @JvmStatic
    fun onGetIc(service: InputMethodService, ic: InputConnection?): InputConnection? {
        return try {
            SearchGate.onGetIc(service, ic)
        } catch (t: Throwable) {
            GbpLog.once("hook:getIc", "onGetIc failed ${t.javaClass.simpleName}")
            ic
        }
    }
}
