package app.morphe.extension.shared.patches.creations

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/** The application context, the export worker thread and the main thread used by every slice. */
internal object CreationContext {
    const val SAVED_TOAST = "Saved creation to Google Photos"
    const val FAILED_TOAST = "Failed to save creation"
    val worker: ExecutorService = Executors.newSingleThreadExecutor()
    val main: Handler = Handler(Looper.getMainLooper())

    @Volatile private var appContext: Context? = null

    fun application(): Context? = appContext ?: currentApplication()?.also { appContext = it }

    /** Remembers the application context of a Photos mixin or presenter that holds a Context. */
    fun adopt(owner: Any): Context? {
        (contextField(owner) ?: application())?.applicationContext?.let { appContext = it }
        return appContext
    }

    fun toast(context: Context, text: String) {
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
    }

    private fun currentApplication(): Context? =
        runCatching {
                Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null) as? Context
            }
            .getOrNull()
            ?.applicationContext

    private fun contextField(owner: Any): Context? =
        owner.javaClass.declaredFields
            .asSequence()
            .filter { Context::class.java.isAssignableFrom(it.type) }
            .map { field ->
                runCatching {
                    field.isAccessible = true
                    field.get(owner) as? Context
                }
            }
            .firstOrNull { it.isSuccess }
            ?.getOrNull()
}
