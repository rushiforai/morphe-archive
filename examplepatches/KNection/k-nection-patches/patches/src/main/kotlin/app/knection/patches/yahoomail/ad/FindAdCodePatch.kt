package app.knection.patches.yahoomail.ad

import app.knection.patches.shared.Constants.COMPATIBILITY_YAHOO_MAIL
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

/** Class or package names that look like ad code, such as .../ads/..., PencilAdView, SMAdManager. */
private val AD_CLASS_NAME = Regex(
    "(/(ads?|advert[a-z]*|sponsored[a-z]*|adsdk)/)|" +
        "([a-z/](Ad|Ads|SMAd|PencilAd|NativeAd|Sponsored)[A-Z_$;])"
)

/** Strings in code that look like ad code, such as data class names in toString() and ad config keys. */
private val AD_STRING = Regex(
    "(?i)(sponsored|pencil.?ad|ad.?unit|ad.?placement|smad|native.?ad|ad.?view|ad.?request|" +
        "(^|[^a-z])ads?([^a-z]|$))"
)

private const val MAX_CLASSES_LOGGED = 250
private const val MAX_STRINGS_PER_CLASS = 4

@Suppress("unused")
val findAdCodePatch = patch(
    name = "Find ad code (debug)",
    description = "Changes nothing. Lists where this version of Yahoo Mail loads ads, " +
        "to help update the \"Hide ads\" patch. Use it with Morphe Desktop and read the log.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YAHOO_MAIL)

    execute {
        val logger = Logger.getLogger("FindAdCodePatch")

        // 1. What "Hide ads" would block.
        val dispatcher = findAdDispatcher()?.smaliSignature ?: "NOT FOUND, so most ads would still show"
        logger.info("=== Yahoo ad dispatcher: $dispatcher ===")
        logger.info("=== Inbox ads that look like emails: ${findTaboolaClient()?.smaliSignature ?: "NOT FOUND"} ===")
        logger.info("=== Ads in mail search: ${findSearchAds()?.smaliSignature ?: "NOT FOUND"} ===")
        logger.info("=== Gift guides banner: ${findGiftGuidesBanner()?.smaliSignature ?: "NOT FOUND"} ===")
        val adMethods = findAdMethods(DEFAULT_AD_SDK_PACKAGES)
        logger.info("=== \"Hide ads\" would block ${adMethods.size} methods ===")
        adMethods.forEach { logger.info("  ${it.smaliSignature}") }

        // 2. Classes whose names or strings look like ad code.
        val packageCounts = sortedMapOf<String, Int>()
        val classReport = mutableListOf<String>()

        classDefForEach { classDef ->
            val type = classDef.type
            val nameMatch = AD_CLASS_NAME.containsMatchIn(type)

            val strings = linkedSetOf<String>()
            classDef.methods.forEach { method ->
                method.implementation?.instructions?.forEach { instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference
                    if (reference is StringReference && strings.size < MAX_STRINGS_PER_CLASS) {
                        val value = reference.string
                        if (value.length in 2..120 && AD_STRING.containsMatchIn(value)) {
                            strings += value
                        }
                    }
                }
            }

            if (!nameMatch && strings.isEmpty()) return@classDefForEach

            val pkg = type.substringBeforeLast('/', "L")
            packageCounts[pkg] = (packageCounts[pkg] ?: 0) + 1

            if (classReport.size < MAX_CLASSES_LOGGED) {
                classReport += if (strings.isEmpty()) {
                    "  $type"
                } else {
                    "  $type  strings: ${strings.joinToString(" | ") { "\"$it\"" }}"
                }
            }
        }

        logger.info("=== Packages with ad-like classes (package: count) ===")
        packageCounts.entries
            .sortedByDescending { it.value }
            .take(60)
            .forEach { (pkg, count) -> logger.info("  $pkg: $count") }

        logger.info("=== First $MAX_CLASSES_LOGGED ad-like classes ===")
        classReport.forEach { logger.info(it) }
    }
}
