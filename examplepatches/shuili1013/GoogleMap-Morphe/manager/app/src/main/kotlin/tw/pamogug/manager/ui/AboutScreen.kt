package tw.pamogug.manager.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import tw.pamogug.manager.Pages
import tw.pamogug.manager.R

@Composable
fun AboutScreen(open: (Screen) -> Unit) {
    val context = LocalContext.current
    val version = remember { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() }
    Page {
        Block {
            Text(stringResource(R.string.app_name) + " " + version, style = MaterialTheme.typography.titleLarge)
            Note(stringResource(R.string.about_text))
            Note(stringResource(R.string.about_not_google))
        }
        Link(R.drawable.ic_code, stringResource(R.string.about_source), Pages.SOURCE.removePrefix("https://"), out = true) { context.openPage(Pages.SOURCE) }
        Link(R.drawable.ic_file, stringResource(R.string.about_licence_title), stringResource(R.string.about_licence)) { open(Screen.LICENCE) }
        Link(R.drawable.ic_log, stringResource(R.string.about_notice_title), stringResource(R.string.about_notice_note)) { open(Screen.NOTICE) }
        Divided(R.string.about_data_title)
        Link(R.drawable.ic_camera, stringResource(R.string.about_data_from), stringResource(R.string.about_data), out = true) {
            context.openPage("https://data.gov.tw/license")
        }
        Divided(R.string.about_credits_title)
        for ((name, note, page) in CREDITS) Link(R.drawable.ic_code, name, stringResource(note), out = true) { context.openPage(page) }
    }
}

private val CREDITS = listOf(
    Triple("Morphe Patcher", R.string.about_credit_patcher, "https://github.com/MorpheApp/morphe-patcher"),
    Triple("Dutch App Patches", R.string.about_credit_dutch, "https://codeberg.org/JohninNL/nl-morphe-patches"),
    Triple("KingInstaller", R.string.about_credit_king, "https://github.com/fcaronte/KingInstaller"),
    Triple("MicroG-RE, microG", R.string.about_credit_microg, "https://github.com/shuili1013/MicroG-RE"),
    Triple("Aliucord Manager", R.string.about_credit_design, "https://github.com/Aliucord/Manager"),
)

/** A text packaged from the repository. [reflow] joins lines that were broken for a terminal; lists are left alone. */
@Composable
fun DocumentScreen(asset: String, reflow: Boolean) {
    val context = LocalContext.current
    val paragraphs = remember {
        context.assets.open(asset).bufferedReader().use { it.readText() }.replace("\r", "").split(Regex("\n\n+"))
            .map { paragraph -> if (reflow) paragraph.lines().joinToString(" ") { it.trim() }.trim() else paragraph }
    }
    LazyColumn(contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 16.dp + bottomInset())) {
        items(paragraphs) { Text(it + "\n", style = MaterialTheme.typography.bodySmall) }
    }
}
