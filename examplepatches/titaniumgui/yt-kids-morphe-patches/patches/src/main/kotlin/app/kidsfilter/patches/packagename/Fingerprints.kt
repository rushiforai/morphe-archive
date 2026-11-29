package app.kidsfilter.patches.packagename

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

// Obfuscated class names in comments are orientation only (YouTube Kids 11.46.543).

/**
 * Downloaded asset scanner (fdb.g). Walks getFilesDir() and strips everything up to and including
 * the hard-coded "com.google.android.apps.youtube.kids/files" from each parent path with
 * `indexOf(path) + 42` (42 = length of that string, folded by the compiler into an
 * add-int/lit8 right after a discarded String.length() call).
 */
internal object AssetScannerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Ljava/io/File;", "Z", "Ljava/util/List;", "Ljava/util/Map;",
        "Lj\$/util/concurrent/ConcurrentHashMap;", "Ljava/lang/String;",
    ),
    filters = listOf(
        string("ALL"),
        string("www.gstatic.com/ytkids/"),
    ),
)
