package app.crimera.patches.newx.misc.header

import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAll
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXToggle
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.util.MethodUtil

private const val EXTENSION = "$EXTENSION_PACKAGE/misc/CompactHeader;"
private const val COMPOSER = "Landroidx/compose/runtime/Composer;"
private const val PAGER = "Landroidx/compose/foundation/pager/"
private const val TABS = "Lcom/x/ui/common/tabs/"
private const val REFRESH = "Lcom/x/home/tabbed/refresh/"

private object AvatarMetricsFingerprint : Fingerprint(
    definingClass = "Lcom/x/profilepicture/",
    name = "toString",
    filters = listOf(string("TopBarAvatarMetrics(avatarSize=")),
)

@Suppress("unused")
val compactHeaderPatch =
    patch(
        name = "NewX: Compact header",
        description = "Makes the top bar and its tabs smaller.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXExtensionPatch)

        newXToggle(
            id = "newx.appearance.compact_header",
            category = Categories.APPEARANCE,
            strings = settingStrings("piko_newx_compact_header_title", summary = "piko_newx_compact_header_summary"),
            order = 50,
            defaultValue = true,
            rebootApp = true,
        )

        execute {
            patchAvatar()
            patchLogo()
            patchTabs()
        }
    }

@Suppress("unused")
val headerBirdPatch =
    patch(
        name = "NewX: Twitter bird logo",
        description = "Shows the original Twitter bird instead of the X logo inside the app. Keeps the app's name and launcher icon.",
    ) {
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")

        execute {
            copyResources(
                "twitter/bringbacktwitter",
                ResourceGroup("drawable", "ic_vector_x.xml"),
                ResourceGroup("raw", "x_refresh_logo.json"),
            )
        }
    }

/** The avatar and its padding are the tallest thing in the top bar, so they set its height. */
private fun patchAvatar() {
    val metrics = requireExactlyOne("NewX top bar avatar", AvatarMetricsFingerprint.scopedMatchAll()).originalClassDef.type
    val method =
        findMethod("NewX top bar avatar sizes", "Lcom/x/profilepicture/") { owner, method ->
            method.name == "<clinit>" && owner.fields.count { it.type == metrics } == 2
        }
    method.hookFloat(36f, "avatarSize")
    method.hookFloat(10f, "avatarPadding")
    method.hookFloat(12f, "avatarPadding")
}

private fun patchLogo() {
    val method =
        findMethod("NewX home logo", "L") { _, method ->
            val types = method.parameterTypes.map(CharSequence::toString)
            types.size == 5 && types[0] == "Z" && types[1].startsWith(REFRESH) && types[3] == COMPOSER &&
                method.hasFloat(32f) && method.hasFloat(29f)
        }
    method.hookFloat(32f, "logoSize")
    method.hookFloat(29f, "logoSize")
}

private fun patchTabs() {
    val method =
        findMethod("NewX tab row", "Lcom/x/ui/common/") { _, method ->
            val types = method.parameterTypes.map(CharSequence::toString)
            types.size > 2 && types[0].startsWith(TABS) && types[1].startsWith(PAGER) && COMPOSER in types && method.hasFloat(48f)
        }
    method.hookFloat(48f, "tabHeight")
}

private fun findMethod(
    label: String,
    scope: String,
    accept: (com.android.tools.smali.dexlib2.iface.ClassDef, Method) -> Boolean,
) = run {
    val found = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(scope)) {
            classDef.methods.filter { AccessFlags.STATIC.isSet(it.accessFlags) && accept(classDef, it) }
                .forEach { found += classDef.type to it }
        }
    }
    val (owner, original) = requireExactlyOne(label, found)
    mutableClassDefBy(owner).methods.single { MethodUtil.methodSignaturesMatch(it, original) }
}

private fun Method.floatIndices(value: Float): List<Int> =
    implementation?.instructions?.withIndex()?.filter { (_, instruction) ->
        instruction.opcode.name.startsWith("const") &&
            (instruction as? NarrowLiteralInstruction)?.narrowLiteral == value.toRawBits()
    }?.map { it.index }.orEmpty()

private fun Method.hasFloat(value: Float) = floatIndices(value).isNotEmpty()

/** Passes the only constant with this value through the extension. */
private fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.hookFloat(value: Float, hook: String) {
    val index = floatIndices(value).singleOrNull() ?: throw PatchException("Expected one $value in $definingClass->$name")
    val register = (instructions[index] as OneRegisterInstruction).registerA
    insertHook(index = index + 1, relocateBranchTargets = false) {
        invokeStatic(methodReference("$EXTENSION->$hook(F)F"), register)
        moveResult(register, "F")
    }
}
