package tw.pamogug.manager.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tw.pamogug.engine.KeyException
import tw.pamogug.engine.KeyException.Reason
import tw.pamogug.manager.R
import tw.pamogug.manager.graph
import tw.pamogug.manager.health.Status
import tw.pamogug.runner.KeyBackup

private const val MIN_PASSWORD = 8

private fun textOf(reason: Reason): Int? = when (reason) {
    Reason.WRONG_PASSWORD -> R.string.keys_wrong_password
    Reason.NOT_A_KEYSTORE -> R.string.keys_not_a_keystore
    Reason.NO_USABLE_KEY -> R.string.keys_no_usable_key
    Reason.SEVERAL_KEYS -> R.string.keys_several
    Reason.KEY_DAMAGED -> R.string.keys_damaged
    Reason.NO_KEY_YET -> null
}

private class Outcome(val status: Status, val text: Int)

/** Passwords stay in this composition and are never saved, so a rotation asks for them again. */
@Composable
fun KeysScreen(keys: KeyBackup) {
    val context = LocalContext.current
    // Outlives the screen: a key must not be half written because the phone was turned.
    val scope = context.graph.scope
    var outcome by remember { mutableStateOf<Outcome?>(null) }
    var busy by remember { mutableStateOf(false) }
    val found by produceState(Result.success<String?>(null), outcome) { value = withContext(Dispatchers.IO) { runCatching { keys.info()?.sha256 } } }
    val key = found.getOrNull()

    var newPassword by remember { mutableStateOf("") }
    var repeated by remember { mutableStateOf("") }
    var oldPassword by remember { mutableStateOf("") }
    var replacing by remember { mutableStateOf(false) }

    fun work(failed: Int, done: Int, block: () -> Unit) {
        busy = true
        scope.launch {
            outcome = withContext(Dispatchers.IO) {
                try {
                    block()
                    Outcome(Status.OK, done)
                } catch (e: KeyException) {
                    Outcome(Status.PROBLEM, textOf(e.reason) ?: failed)
                } catch (e: Exception) {
                    Outcome(Status.PROBLEM, failed)
                }
            }
            busy = false
            if (outcome?.status == Status.OK) { newPassword = ""; repeated = ""; oldPassword = "" }
        }
    }

    val create = rememberLauncherForActivityResult(CreateDocument("application/octet-stream")) { uri ->
        val password = newPassword.toCharArray()
        if (uri != null && password.size >= MIN_PASSWORD) work(R.string.keys_export_failed, R.string.keys_exported) {
            context.contentResolver.openOutputStream(uri, "wt")!!.use { keys.export(it, password) }
        }
    }
    val choose = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        val password = oldPassword.toCharArray()
        if (uri != null) work(R.string.keys_import_failed, R.string.keys_imported) {
            context.contentResolver.openInputStream(uri)!!.use { keys.import(it, password) }
        }
    }

    Page {
        Block {
            StatusLine(Status.WARNING, stringResource(R.string.keys_warning), stringResource(R.string.keys_intro))
            if (found.isFailure) StatusLine(Status.PROBLEM, stringResource(R.string.keys_damaged))
            else if (key == null) Note(stringResource(R.string.keys_none))
            else {
                Note(stringResource(R.string.keys_present))
                Text(key.uppercase().chunked(4).joinToString(" "), style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
            }
            outcome?.let { StatusLine(it.status, stringResource(it.text)) }
        }
        if (key != null) Divided(R.string.keys_export_title)
        if (key != null) Block {
            Note(stringResource(R.string.keys_export_note))
            Password(R.string.password, newPassword, stringResource(R.string.password_short, MIN_PASSWORD)) { newPassword = it }
            val differs = repeated.isNotEmpty() && repeated != newPassword
            Password(R.string.password_repeat, repeated, if (differs) stringResource(R.string.password_mismatch) else null, differs) { repeated = it }
            MainButton(R.drawable.ic_save, stringResource(R.string.keys_export), !busy && newPassword.length >= MIN_PASSWORD && newPassword == repeated) {
                create.launch("maps-signing-key.p12")
            }
        }
        Divided(R.string.keys_import_title)
        Block {
            Note(stringResource(R.string.keys_import_note))
            Password(R.string.password, oldPassword, stringResource(R.string.keys_import_hint)) { oldPassword = it }
            OtherButton(R.string.keys_import, !busy) {
                if (key == null && found.isSuccess) choose.launch(arrayOf("*/*")) else replacing = true
            }
        }
    }
    if (replacing) Confirm(R.string.keys_replace_title, R.string.keys_replace_text, R.string.keys_replace_confirm, { replacing = false }, dismiss = R.string.keys_replace_backup) {
        choose.launch(arrayOf("*/*"))
    }
}

@Composable
private fun Password(label: Int, value: String, hint: String? = null, error: Boolean = false, onChange: (String) -> Unit) {
    var shown by remember { mutableStateOf(false) }
    OutlinedTextField(
        value, onChange, Modifier.fillMaxWidth(),
        label = { Text(stringResource(label)) },
        trailingIcon = {
            IconButton({ shown = !shown }) {
                Icon(painterResource(if (shown) R.drawable.ic_hide else R.drawable.ic_show), stringResource(if (shown) R.string.password_hide else R.string.password_show))
            }
        },
        supportingText = hint?.let { { Text(it) } },
        isError = error,
        singleLine = true,
        visualTransformation = if (shown) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
    )
}
