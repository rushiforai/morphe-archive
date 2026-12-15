package app.template.patches.sofascore.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

// "Are Games reminders on?" (gcb.d in 26.11.30): static boolean(Context) reading the
// "games_reminders_enabled" Remote Config key (or the user's own reminder setting). Both schedulers of the
// Games reminder work run only on true. It is the only static (Context)Z holding the key.
object GamesRemindersEnabledFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(string("games_reminders_enabled", StringComparisonType.EQUALS)),
)

// The Games reminder notification work. WorkManager instantiates it by class name, so the name is kept;
// doWork overrides the library's CoroutineWorker.doWork.
internal const val GAMES_REMINDER_WORKER = "Lcom/sofascore/results/games/reminder/GamesReminderWorker;"
