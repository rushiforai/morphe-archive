package app.crimera.patches.newx.misc.calm

import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.bytecode.RegisterLimit
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXToggle
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.util.MethodUtil

private const val NOTIFICATION = "Landroid/app/Notification;"
private const val COMPAT = "Landroidx/core/app/NotificationManagerCompat;"

@Suppress("unused")
val quieterNotificationsPatch =
    patch(
        name = "NewX: Quieter notifications",
        description = "Keeps replies, mentions, likes, follows and messages, and drops notifications with recommended " +
            "posts, topics, news and ads.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXExtensionPatch)

        newXToggle(
            id = "newx.content.quieter_notifications",
            category = Categories.CONTENT,
            strings = settingStrings("piko_newx_quieter_notifications_title", summary = "piko_newx_quieter_notifications_summary"),
            order = 300,
            defaultValue = true,
        )

        execute {
            val posters = mutableListOf<Method>()
            classDefForEach { classDef ->
                if (classDef.type != COMPAT && !classDef.type.startsWith("Lcom/x/notifications/push/")) return@classDefForEach
                classDef.methods.filterTo(posters) { method ->
                    method.returnType == "V" && !AccessFlags.STATIC.isSet(method.accessFlags) &&
                        method.parameterTypes.count { it.toString() == NOTIFICATION } == 1 &&
                        method.implementation?.instructions?.any {
                            val call = it.getReference<MethodReference>()
                            call?.definingClass == "Landroid/app/NotificationManager;" && call.name == "notify"
                        } == true
                }
            }
            if (posters.none { it.definingClass == COMPAT } || posters.none { it.definingClass != COMPAT }) {
                throw PatchException("NewX no longer posts notifications in the expected places: $posters")
            }
            posters.forEach { original ->
                val method = mutableClassDefBy(original.definingClass).methods.single { MethodUtil.methodSignaturesMatch(it, original) }
                val notification = method.p0Register + 1 +
                    method.parameterTypes.takeWhile { it.toString() != NOTIFICATION }.sumOf { if (it.toString() in setOf("J", "D")) 2.toInt() else 1 }
                method.insertHook(index = 0, relocateBranchTargets = false) {
                    val unwanted = scratchRegister(RegisterLimit.BYTE)
                    invokeStatic(methodReference("$EXTENSION_PACKAGE/misc/NotificationFilter;->isUnwanted($NOTIFICATION)Z"), notification)
                    moveResult(unwanted, "Z")
                    ifEqz(unwanted, Target.Original)
                    returnVoid()
                }
            }
        }
    }
