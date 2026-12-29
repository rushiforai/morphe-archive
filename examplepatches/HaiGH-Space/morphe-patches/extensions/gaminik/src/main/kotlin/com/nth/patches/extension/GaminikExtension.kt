package com.nth.patches.extension

import android.content.Context
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import java.util.Collections
import java.util.WeakHashMap

@Suppress("unused")
object GaminikExtension {
    private val toastTexts: MutableMap<Toast, String> = Collections.synchronizedMap(WeakHashMap<Toast, String>())

    @JvmStatic
    fun makeText(context: Context?, text: CharSequence?, duration: Int): Toast? {
        val toast = Toast.makeText(context, text, duration)
        if (text != null) {
            toastTexts[toast] = text.toString()
        }
        return toast
    }

    @JvmStatic
    fun makeText(context: Context?, resId: Int, duration: Int): Toast? {
        val toast = Toast.makeText(context, resId, duration)
        try {
            if (context != null) {
                val str = context.getString(resId)
                toastTexts[toast] = str
            }
        } catch (_: Throwable) {}
        return toast
    }

    @JvmStatic
    fun setText(toast: Toast?, s: CharSequence?) {
        if (toast != null && s != null) {
            toastTexts[toast] = s.toString()
        }
        toast?.setText(s)
    }

    @JvmStatic
    fun setText(toast: Toast?, resId: Int) {
        toast?.setText(resId)
    }

    @JvmStatic
    fun showSafe(toast: Toast?) {
        if (toast == null) return
        try {
            val text = toastTexts[toast] ?: extractViewText(toast.view)
            if (text != null && isForbidden(text)) {
                Log.d("GaminikExtension", "Suppressed Toast via showSafe: $text")
                return
            }
            toast.show()
        } catch (t: Throwable) {
            Log.d("GaminikExtension", "Error showing toast", t)
        }
    }

    private fun extractViewText(view: View?): String? {
        if (view == null) return null
        if (view is TextView) {
            return view.text?.toString()
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                val found = extractViewText(view.getChildAt(i))
                if (!found.isNullOrEmpty()) return found
            }
        }
        return null
    }

    private fun isForbidden(text: String): Boolean {
        return text.contains("đối số không hợp lệ", ignoreCase = true) ||
               text.contains("invalid argument", ignoreCase = true) ||
               text.contains("Unable to process request", ignoreCase = true) ||
               text.contains("Không thể xử lý yêu cầu", ignoreCase = true) ||
               text.contains("phiên bản không chính thức", ignoreCase = true) ||
               text.contains("unofficial version", ignoreCase = true)
    }
}
