package app.eviepatches.patches.privacy

import app.eviepatches.shared.ANDROID
import app.eviepatches.shared.evieBackupCompatibility
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Element

private const val MINIMAL = "Lapp/eviepatches/extension/MinimalLauncher;"
private const val GESTURE = "Lcom/voxel/simplesearchlauncher/gestures/action/CustomGestureAction;"

private val minimalResourcesPatch = resourcePatch {
    dependsOn(offlineModePatch)
    execute {
        document("AndroidManifest.xml").use { xml ->
            val permissions = xml.getElementsByTagName("uses-permission")
            for (i in permissions.length - 1 downTo 0) {
                val permission = permissions.item(i) as Element
                val name = permission.getAttributeNS(ANDROID, "name")
                if (name !in setOf("android.permission.EXPAND_STATUS_BAR", "android.permission.REQUEST_DELETE_PACKAGES") &&
                    !name.startsWith("com.voxel.launcher3.permission.")) {
                    permission.parentNode.removeChild(permission)
                }
            }
            val application = xml.getElementsByTagName("application").item(0) as Element
            val removed = setOf(
                "com.voxel.simplesearchlauncher.notification.service.NotificationListener",
                "com.voxel.simplesearchlauncher.receiver.NotificationReceiver",
                "com.voxel.simplesearchlauncher.receiver.DeviceAdminReceiverSub",
                "com.voxel.simplesearchlauncher.activity.TimeoutLockScreenActivity",
                "com.voxel.simplesearchlauncher.lock.LockOverlayActivity",
                "com.voxel.launcher3.LauncherWallpaperPickerActivity",
                "com.voxel.launcher3.WallpaperCropActivity",
                "com.voxel.launcher3.StartupReceiver",
            )
            val children = application.childNodes
            for (i in children.length - 1 downTo 0) {
                val child = children.item(i) as? Element ?: continue
                if (child.getAttributeNS(ANDROID, "name") in removed) application.removeChild(child)
            }
        }
        for ((path, ids) in mapOf(
            "res/layout/overview_panel.xml" to setOf("wallpaper_button"),
            "res/layout/settings_activity_desktop_fragment.xml" to setOf("lock_switch", "sidescreen_switch", "celsius_switch"),
        )) {
            document(path).use { xml ->
                val elements = xml.getElementsByTagName("*")
                for (i in 0 until elements.length) {
                    val element = elements.item(i) as Element
                    if (element.getAttributeNS(ANDROID, "id").substringAfter('/') in ids) {
                        element.setAttributeNS(ANDROID, "android:visibility", "gone")
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val minimalLauncherPatch = bytecodePatch(
    name = "Minimal launcher",
    description = "Removes optional permissions and their contacts, badges, wallpaper picker, lock and import features. Keeps core launching, uninstall and local customization. Requires Android 11+.",
    default = false,
) {
    category("Privacy")
    compatibleWith(evieBackupCompatibility)
    dependsOn(minimalResourcesPatch)
    execute {
        mutableClassDefBy(MINIMAL).methods.single { it.name == "enabled" }
            .addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        val search = mutableClassDefBy("Lcom/evie/search/local/LocalSearchManager;")
        val constructor = search.methods.single { it.name == "<init>" }
        val database = constructor.implementation!!.instructions.withIndex().single {
            it.value.opcode == Opcode.IPUT_OBJECT && it.value is ReferenceInstruction &&
                (it.value as ReferenceInstruction).reference.toString().endsWith("->db:Landroid/database/sqlite/SQLiteDatabase;")
        }
        val register = (database.value as TwoRegisterInstruction).registerA
        constructor.addInstructions(database.index + 1,
            "invoke-static/range {v$register .. v$register}, $MINIMAL->removeContacts(Landroid/database/sqlite/SQLiteDatabase;)V")
        for (name in listOf("initContacts", "initContactsIfNeeded")) {
            search.methods.single { it.name == name }.addInstructions(0, "return-void")
        }
        val notifications = mutableClassDefBy("Lcom/voxel/simplesearchlauncher/notification/NotificationController;")
        for (name in listOf("refreshApps", "initFromPrefs", "start", "resume", "updateExtractors")) {
            notifications.methods.single { it.name == name }.addInstructions(0, "return-void")
        }
        notifications.methods.single { it.name == "isEnabled" }.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/notification/Notifier;")
            .methods.single { it.name == "supportsNotifications" }.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        val settings = mutableClassDefBy("Lcom/voxel/simplesearchlauncher/model/managers/SettingsStorage;")
        settings.methods.single { it.name == "isDesktopLocked" }.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        val gesture = settings.methods.single { it.name == "getActionForGestureType" }
        gesture.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
            .toList().asReversed().forEach {
                val result = (it.value as OneRegisterInstruction).registerA
                // Branches must enter the filter, not jump past it to the old return.
                gesture.replaceInstruction(it.index,
                    "invoke-static/range {v$result .. v$result}, $MINIMAL->gesture(Ljava/lang/Enum;)Ljava/lang/Enum;")
                gesture.addInstructions(it.index + 1, """
                    move-result-object v$result
                    check-cast v$result, $GESTURE
                    return-object v$result
                """)
            }
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/settings/gestures/SelectGestureActionFragment\$ActionsAdapter;")
            .methods.single { it.name == "getItemCount" }.addInstructions(0,
                "invoke-static {p0}, $MINIMAL->gestures(Ljava/lang/Object;)V")
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/settings/SettingsFragment;")
            .methods.single { it.name == "onViewCreated" }.addInstructions(0,
                "invoke-static {p0, p1}, Lapp/eviepatches/extension/EvieSettings;->minimal(Ljava/lang/Object;Landroid/view/View;)V")
        mutableClassDefBy("Lcom/voxel/launcher3/util/WallpaperUtils;")
            .methods.single { it.name == "suggestWallpaperDimension" }.addInstructions(0, "return-void")
        val launcher = mutableClassDefBy("Lcom/voxel/launcher3/Launcher;")
        launcher.methods.single { it.name == "onCreate" }.addInstructions(0,
            "invoke-static/range {p0 .. p0}, $MINIMAL->clearNotificationChannels(Landroid/content/Context;)V")
        launcher.methods.single { it.name == "canAccessWallpaper" }.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        var wallpaperReads = 0
        for (type in listOf(
            "Lcom/voxel/launcher3/Launcher\$4;",
            "Lcom/voxel/launcher3/Launcher\$5;",
            "Lcom/voxel/launcher3/Launcher\$8;",
            "Lcom/voxel/simplesearchlauncher/view/SpringySearchView;",
        )) {
            for (method in mutableClassDefBy(type).methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                instructions.withIndex().filter {
                    it.value is ReferenceInstruction && (it.value as ReferenceInstruction).reference.toString() ==
                        "Landroid/app/WallpaperManager;->getDrawable()Landroid/graphics/drawable/Drawable;"
                }.forEach {
                    check(instructions[it.index + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
                    val result = (instructions[it.index + 1] as OneRegisterInstruction).registerA
                    method.replaceInstruction(it.index, "nop")
                    method.replaceInstruction(it.index + 1, "const/16 v$result, 0x0")
                    wallpaperReads++
                }
            }
        }
        check(wallpaperReads == 4) { "Expected four launcher wallpaper-bitmap reads, found $wallpaperReads." }
        launcher.methods.single { it.name == "onClickWallpaperPicker" }.addInstructions(0, """
            invoke-static {p0}, $MINIMAL->wallpaperRemoved(Landroid/content/Context;)V
            return-void
        """)
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/importer/LauncherImportHelper;")
            .methods.single { it.name == "getAvailableImporters" }.addInstructions(0, """
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object v0
                return-object v0
            """)
        mutableClassDefBy("Lcom/evie/sidescreen/ConnectivityModel;").methods.single { it.name == "isConnected" }
            .addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        mutableClassDefBy("Lcom/evie/sidescreen/network/NetworkStatusModel;").methods.single { it.name == "isOnWiFi" }
            .addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/api/network/HttpRequestUtil;")
            .methods.single { it.name == "isConnected" }.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
    }
}
