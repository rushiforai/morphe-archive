package app.mapsvoice.patches.files

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

// The configuration of Files' activities, shared by Display size and Two panes (either may be in a Files without the
// other): walking up from Files' launcher activity, the last class of Files' code that has attachBaseContext(Context)
// (1.13458: eh, AppCompatActivity, shared by all of Files' activities) passes the activity and its context through
// ActivityContext.wrap first. Added once, by whichever of the two patches comes first.

private const val ACTIVITY_CONTEXT = "Lapp/mapsvoice/extension/display/ActivityContext;"
private const val CONTEXT = "Landroid/content/Context;"
private const val ACTIVITY = "Landroid/app/Activity;"
internal const val FILES_HOME = "com.google.android.apps.nbu.files.home.HomeActivity"
private val logger = Logger.getLogger("app.mapsvoice.patches.files.FilesActivityContext")

internal class ManifestNames(val application: String?, val launcher: String?)

/** Files' Application and launcher activity, as full class names. */
internal fun manifestNames(): ManifestNames {
    var application: String? = null
    var launcher: String? = null
    resourceXml("AndroidManifest.xml").use { manifest ->
        val app = manifest.elements("application").first()
        val pkg = manifest.root.attribute("package") ?: ""
        fun full(name: String?) = name?.let { if (it.startsWith(".")) pkg + it else it }
        application = full(app.attribute("android:name"))
        launcher = full(app.children("activity").firstOrNull { activity ->
            activity.children("intent-filter").any { filter ->
                filter.children("action").any { it.attribute("android:name") == "android.intent.action.MAIN" } &&
                    filter.children("category").any { it.attribute("android:name") == "android.intent.category.LAUNCHER" }
            }
        }?.attribute("android:name"))
    }
    return ManifestNames(application, launcher)
}

/** The last (closest to the framework) class of Files' code above [className] with attachBaseContext(Context). */
internal fun attachBaseContextAbove(className: String): String? {
    var found: String? = null
    var type: String? = "L" + className.replace('.', '/') + ";"
    while (type != null) {
        val def = classDefByOrNull(type) ?: break
        if (def.methods.any { it.isAttachBaseContext() && it.implementation != null }) found = type
        type = def.superclass
    }
    return found
}

internal fun Method.isAttachBaseContext() =
    name == "attachBaseContext" && returnType == "V" &&
        parameterTypes.map(CharSequence::toString) == listOf(CONTEXT)

/** Adds ActivityContext.wrap to the activities' attachBaseContext, unless it is there already. */
internal fun hookActivityContexts() {
    // Files' home screen (its launcher); the manifest's launcher if that class is gone.
    val launcher = listOfNotNull(FILES_HOME, manifestNames().launcher).firstOrNull { attachBaseContextAbove(it) != null }
        ?: throw PatchException("no attachBaseContext in Files' code above its launcher activity")
    val found = attachBaseContextAbove(launcher)!!
    val method = mutableClassDefBy(found).methods.single { it.isAttachBaseContext() }
    val hooked = method.implementation!!.instructions.take(3).any {
        it.getReference<MethodReference>()?.definingClass == ACTIVITY_CONTEXT
    }
    if (hooked) return
    method.addInstructions(
        0,
        """
            invoke-static/range { p0 .. p1 }, $ACTIVITY_CONTEXT->wrap($ACTIVITY$CONTEXT)$CONTEXT
            move-result-object p1
        """,
    )
    logger.info("ActivityContext.wrap in $found->attachBaseContext (from $launcher)")
}
