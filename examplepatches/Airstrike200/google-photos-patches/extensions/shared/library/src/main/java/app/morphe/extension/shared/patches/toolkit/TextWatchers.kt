package app.morphe.extension.shared.patches.toolkit

import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import java.util.function.Consumer

/** Text listeners for the toolkit's filter inputs. */
internal object TextWatchers {
    private const val SETTLE_MS = 450L
    private val main = Handler(Looper.getMainLooper())

    /** Hands every edit to [onText]. */
    @JvmStatic fun onEdit(onText: Consumer<String>): TextWatcher = Watcher(onText, null)

    /** Hands every edit to [onText], then runs [onSettled] once typing pauses. */
    @JvmStatic
    fun debounced(onText: Consumer<String>, onSettled: Runnable?): TextWatcher =
        Watcher(onText, onSettled)

    private class Watcher(private val onText: Consumer<String>, private val onSettled: Runnable?) :
        TextWatcher {
        override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) = Unit

        override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
            onText.accept(s.toString())
            onSettled?.let {
                main.removeCallbacks(it)
                main.postDelayed(it, SETTLE_MS)
            }
        }

        override fun afterTextChanged(s: Editable) = Unit
    }
}
