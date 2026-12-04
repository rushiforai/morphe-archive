package app.template.patches.sofascore.misc.dates

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

// The app's one skeleton-to-pattern lookup (i26.a in 26.11.23): static (String skeleton, Locale)String that
// normalises the locale with a Locale.Builder and caches DateFormat.getBestDateTimePattern(locale, skeleton)
// in a ConcurrentHashMap (computeIfAbsent). Every date skeleton of the app ("MMMd", "yMMdd", ...) goes through
// it, including the variant that takes the default locale.
internal object DatePatternFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Locale;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/Locale\$Builder;", name = "setScript"),
        methodCall(definingClass = "Ljava/util/concurrent/ConcurrentHashMap;", name = "computeIfAbsent"),
    ),
)
