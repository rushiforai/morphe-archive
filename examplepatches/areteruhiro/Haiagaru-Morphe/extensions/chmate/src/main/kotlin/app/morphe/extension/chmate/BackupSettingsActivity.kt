package app.morphe.extension.chmate

import android.app.Activity
import android.content.Intent
import android.os.Bundle

/** Separate destinations share the validated backup backend. */
class BackupSettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        NativeThemeColors.applyActivityTheme(this)
        super.onCreate(savedInstanceState)
        val mega = intent.getBooleanExtra("mega", false)
        // The backup form already owns native controls and listeners. Render it
        // directly so recovery remains usable if the Compose resource loader fails.
        title = if (mega) "MEGAバックアップ・同期" else "ローカルバックアップ"
        val scroll = android.widget.ScrollView(this)
        val form = HaiagaruMegaSync.settingsForm(this, mega)
        scroll.addView(form)
        setContentView(scroll)
        val highlight = intent.getStringExtra("highlight").orEmpty()
        if (highlight.isNotBlank()) {
            fun locate(view: android.view.View): android.view.View? {
                if (view is android.widget.TextView && view.text.toString() == highlight) return view
                if (view is android.view.ViewGroup) for (i in 0 until view.childCount) {
                    val found = locate(view.getChildAt(i))
                    if (found != null) return found
                }
                return null
            }
            locate(form)?.let { view -> scroll.post { scroll.scrollTo(0, view.top) } }
        }
    }

    companion object {
        @JvmStatic fun open(activity: Activity, mega: Boolean) {
            open(activity, mega, "")
        }
        @JvmStatic fun open(activity: Activity, mega: Boolean, highlight: String) {
            activity.startActivity(Intent(activity, BackupSettingsActivity::class.java)
                .putExtra("mega", mega).putExtra("highlight", highlight))
        }
    }
}
