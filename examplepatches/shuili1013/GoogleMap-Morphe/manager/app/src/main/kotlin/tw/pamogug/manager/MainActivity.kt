package tw.pamogug.manager

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import tw.pamogug.manager.flow.OpenResult
import tw.pamogug.manager.flow.fileToOpen
import tw.pamogug.manager.flow.pickedFile
import tw.pamogug.manager.points.PointUpdateJob
import tw.pamogug.manager.ui.ManagerUi
import tw.pamogug.manager.update.PatchAgainNotification

class MainActivity : ComponentActivity() {
    /** A file was handed over, and the screen about it is to be shown. */
    private var opened by mutableStateOf(false)
    private val packageChanges = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        PointUpdateJob.schedule(this)
        setContent { ManagerUi(graph, opened) { opened = false } }
        if (savedInstanceState == null) open(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        open(intent)
    }

    /** A download opened with this app becomes the chosen file. Patching it still takes the user's own tap. */
    private fun open(intent: Intent) {
        val uri = intent.fileToOpen(packageName) ?: return
        val files = applicationContext.contentResolver
        graph.scope.launch {
            val said = when (graph.flow.open { files.pickedFile(uri) }) {
                OpenResult.CHOSEN -> { opened = true; return@launch }
                OpenResult.BUSY -> R.string.open_busy
                OpenResult.NOT_ARCHIVE -> R.string.open_not_archive
                OpenResult.UNREADABLE -> R.string.pick_failed
            }
            Toast.makeText(this@MainActivity, said, Toast.LENGTH_LONG).show()
        }
    }

    override fun onStart() {
        super.onStart()
        val changes = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addDataScheme("package")
        }
        PatchAgainNotification.hide(this)
        ContextCompat.registerReceiver(this, packageChanges, changes, ContextCompat.RECEIVER_NOT_EXPORTED)
        refresh()
    }

    private fun refresh() {
        graph.flow.refresh()
        graph.microg.refresh()
    }

    override fun onStop() {
        unregisterReceiver(packageChanges)
        super.onStop()
    }
}
