package tw.pamogug.manager.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import tw.pamogug.core.PatchState
import tw.pamogug.manager.R
import tw.pamogug.manager.flow.PatchFlow

/** The log of the present or last run, as it would be shared. */
@Composable
fun LogScreen(flow: PatchFlow) {
    val run by flow.run.collectAsStateWithLifecycle()
    val running = run is PatchState.Running
    val lines by produceState<List<String>?>(null, running) {
        do {
            value = withContext(Dispatchers.IO) { runCatching { flow.log.readLines() }.getOrDefault(emptyList()) }
            delay(1000)
        } while (running)
    }
    val shown = lines ?: return
    if (shown.isEmpty()) Page { Note(stringResource(R.string.log_empty)) }
    else LazyColumn(contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 16.dp + bottomInset())) {
        items(shown) { Text(it, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace) }
    }
}
