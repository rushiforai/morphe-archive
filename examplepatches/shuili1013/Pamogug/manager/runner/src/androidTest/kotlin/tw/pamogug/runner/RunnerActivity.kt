package tw.pamogug.runner

import android.app.Activity
import android.os.Bundle
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File

/**
 * What an app does with the runner, to be driven with adb where a test cannot go because Android ends
 * the whole package with it: leaving the screen and losing the app process during a run.
 * With `--es input <file>` it starts a run; without, it shows what became of the last one.
 */
class RunnerActivity : Activity() {
    private val scope = CoroutineScope(Dispatchers.Main)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val runner = AndroidPatchRunner(this)
        scope.launch { runner.state.collect { Log.i("RunnerActivity", "$it") } }
        intent.getStringExtra("input")?.let { runner.start(File(it)) }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
