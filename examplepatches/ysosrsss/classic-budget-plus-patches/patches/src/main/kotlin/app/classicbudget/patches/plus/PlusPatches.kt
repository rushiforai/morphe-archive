package app.classicbudget.patches.plus

import app.classicbudget.patches.shared.Constants.COMPATIBILITY_YNAB_CLASSIC
import app.classicbudget.patches.shared.PlusResources
import app.classicbudget.patches.shared.scheduleEndPatch
import app.classicbudget.patches.shared.PlusResources.KEEP_ON_RESIZE
import app.classicbudget.patches.shared.PlusResources.addActivity
import app.classicbudget.patches.shared.PlusResources.addSettingsEntry
import app.classicbudget.patches.shared.PlusResources.addString
import app.classicbudget.patches.shared.PlusResources.currentPackage
import app.classicbudget.patches.shared.PlusResources.hasComponent
import app.classicbudget.patches.shared.PlusResources.addShizukuProvider
import app.classicbudget.patches.shared.PlusResources.excludeBankFromBackup
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val P = "org.classicbudget.patch."
private const val PL = "Lorg/classicbudget/patch/"

// ---------------------------------------------------------------- Plus settings

internal val plusSettingsResources = resourcePatch {
    execute {
        val bundleVersion = checkNotNull(PlusResources::class.java.getResourceAsStream("/cb-plus-bundle-version.txt"))
            .bufferedReader().use { it.readText().trim() }
        addString("cb_plus_bundle_version", bundleVersion, bundleVersion)
        addActivity(P + "ScheduledActivity", addString("cb_schedules", "Scheduled transactions", "Zlecenia stałe"), KEEP_ON_RESIZE)
        addActivity(P + "PayeeRulesActivity", addString("cb_payee_rules", "Payee rules", "Reguły płatników"), KEEP_ON_RESIZE)
        addActivity(P + "PlusSettingsActivity", addString("cb_plus_settings", "Plus settings", "Ustawienia Plus"), KEEP_ON_RESIZE)
        addActivity(P + "DiagnosticsActivity", addString("cb_diagnostics", "Diagnostics", "Diagnostyka"))
        addActivity(P + "PayeePlacesActivity", addString("cb_payee_places", "Payee places", "Miejsca płatników"))
        addActivity(P + "PayeePlaceEditorActivity", addString("cb_move_payee_place", "Move place", "Przenieś miejsce"))
        document("AndroidManifest.xml").use { doc ->
            val shareName = P + "PayeePlaceShareActivity"
            if (!hasComponent(doc, "activity", shareName)) {
                val app = doc.getElementsByTagName("application").item(0) as Element
                // Inherit the application label so the share sheet distinguishes TEST and PROD.
                val share = doc.createElement("activity").also {
                    it.setAttribute("android:name", shareName)
                    it.setAttribute("android:exported", "true")
                    it.setAttribute("android:theme", "@android:style/Theme.NoDisplay")
                    // The temporary receiver must not become the app task's entry intent after a cold share.
                    it.setAttribute("android:taskAffinity", "")
                    it.setAttribute("android:excludeFromRecents", "true")
                }
                val filter = doc.createElement("intent-filter")
                filter.appendChild(doc.createElement("action").also {
                    it.setAttribute("android:name", "android.intent.action.SEND")
                })
                filter.appendChild(doc.createElement("category").also {
                    it.setAttribute("android:name", "android.intent.category.DEFAULT")
                })
                filter.appendChild(doc.createElement("data").also {
                    it.setAttribute("android:mimeType", "text/plain")
                })
                share.appendChild(filter)
                app.appendChild(share)
            }
        }
        addSettingsEntry(
            "cbPlusSettings", "@string/cb_plus_settings",
            addString("cb_plus_settings_summary", "Language, display, account suggestions, payee rules",
                "Język, wygląd, podpowiadanie kont, reguły płatników"),
            P + "PlusSettingsActivity",
        )
    }
}

@Suppress("unused")
val plusSettingsPatch = bytecodePatch(
    name = "Plus settings",
    description = "Adds \"Plus settings\" to the app's Settings: language (phone, English, Polish), display, " +
        "account suggestions, my accounts and devices, payee rules. Needed to change the options of the other Plus patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YNAB_CLASSIC)
    dependsOn(plusSettingsResources, scheduleEndPatch)
    extendWith("extensions/extension.mpe")
    execute {
        // Navigation belongs to Plus itself, so it also works without the sync patch.
        val overview = mutableClassDefBy("Lcom/youneedabudget/ynab/app/OverviewActivity;")
        val menu = overview.methods.single { it.name == "onCreateOptionsMenu" }
        val instructions = menu.implementation!!.instructions.toList()
        val end = instructions.indices.single { instructions[it].opcode == Opcode.RETURN }
        val result = (instructions[end] as OneRegisterInstruction).registerA
        menu.replaceInstruction(end, "invoke-static {p0, p1}, ${PL}PlusMenu;->menu(Landroid/app/Activity;Landroid/view/Menu;)V")
        menu.addInstruction(end + 1, "return v$result")
        overview.methods.single { it.name == "onOptionsItemSelected" }.addInstructions(0,
            """
                invoke-static {p0, p1}, ${PL}PlusMenu;->selected(Landroid/app/Activity;Landroid/view/MenuItem;)Z
                move-result v0
                if-eqz v0, :cb_plus_original_menu
                const/4 v0, 0x1
                return v0
                :cb_plus_original_menu
                nop
            """
        )
        // Plus destinations in the navigation drawer (076): one compact row under the original "Budget"
        // heading. The row lives inside that heading's view, so the drawer's header count and the
        // original position arithmetic (accounts start at position 2) stay unchanged.
        val drawer = mutableClassDefBy("Lcom/youneedabudget/ynab/app/NavigationDrawerFragment;")
        val create = drawer.methods.single {
            it.name == "a" && it.parameterTypes.joinToString("") == "Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;"
        }
        val body = create.implementation!!.instructions.toList()
        val budgetHeading = body.indices.single {
            body[it].opcode == Opcode.CONST && (body[it] as WideLiteralInstruction).wideLiteral == 0x7f040027L
        }
        val inflated = (budgetHeading until body.size).first { body[it].opcode == Opcode.MOVE_RESULT_OBJECT }
        val heading = (body[inflated] as OneRegisterInstruction).registerA
        create.addInstructions(inflated + 1, """
            invoke-static {v$heading}, ${PL}PlusMenu;->drawer(Landroid/view/View;)Landroid/view/View;
            move-result-object v$heading
        """)
        // Cache peer labels during the original metadata read, across every backend.
        val device = mutableClassDefBy("Lcom/youneedabudget/ynab/core/cloud/r;")
        val ctor = device.methods.single { it.name == "<init>" && it.parameterTypes.joinToString("") ==
            "Lcom/youneedabudget/ynab/core/cloud/z;Ljava/io/File;Ljava/io/File;" }
        val returns = ctor.implementation!!.instructions.toList().withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
        if (returns.size != 1) throw IllegalStateException("Device metadata constructor return")
        ctor.addInstruction(returns.single().index,
            "invoke-static {p2, p0}, ${PL}DeviceCatalog;->remember(Ljava/io/File;Ljava/lang/Object;)V")
        // §160: both registration hooks get the accessor (p2), data folder (p3) and devices folder (p4):
        // the GUID hook finishes a chosen takeover before the scan, the letter hook offers one at A–Z.
        // §157: the next device letter (Z -> AA in the original) passes DeviceLetters.next, which stops
        // a registration beyond Z; YNAB 4 for Windows ignores devices with longer ids.
        // Hooked at the single call site in the registering constructor, after move-result: inside a(String)
        // the "AA" branch jumps straight to the return label and would bypass code inserted before it (093).
        val register = device.methods.single { it.name == "<init>" && it.parameterTypes.joinToString("") ==
            "Landroid/content/Context;Lcom/youneedabudget/ynab/core/cloud/z;Ljava/io/File;Ljava/io/File;" }
        val calls = register.implementation!!.instructions.toList().withIndex().filter {
            val ref = (it.value as? ReferenceInstruction)?.reference as? MethodReference
            it.value.opcode == Opcode.INVOKE_DIRECT && ref?.definingClass == "Lcom/youneedabudget/ynab/core/cloud/r;" &&
                ref.name == "a" && ref.parameterTypes.joinToString("") == "Ljava/lang/String;" && ref.returnType == "Ljava/lang/String;"
        }
        if (calls.size != 1) throw IllegalStateException("Next device id call")
        val moveResult = register.implementation!!.instructions.toList()[calls.single().index + 1]
        if (moveResult.opcode != Opcode.MOVE_RESULT_OBJECT) throw IllegalStateException("Next device id result")
        val idRegister = (moveResult as OneRegisterInstruction).registerA
        register.addInstructions(calls.single().index + 2, """
            invoke-static {p1, p2, p3, p4, v$idRegister}, ${PL}DeviceLetters;->next(Landroid/content/Context;Ljava/lang/Object;Ljava/io/File;Ljava/io/File;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$idRegister
        """)
        val guidInstructions = register.implementation!!.instructions.toList()
        val guidCall = guidInstructions.indices.single {
            val ref = (guidInstructions[it] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Lcom/youneedabudget/ynab/core/cloud/aa;" && ref.name == "a"
        }
        val guidResult = guidInstructions[guidCall + 1]
        check(guidResult.opcode == Opcode.MOVE_RESULT_OBJECT)
        val guidRegister = (guidResult as OneRegisterInstruction).registerA
        val registrationUi = "${PL}DeviceRegistrationUi;"
        register.addInstructions(guidCall + 2, """
            invoke-static {p1, p2, p3, p4, v$guidRegister}, ${PL}DeviceTakeover;->registrationGuid(Landroid/content/Context;Ljava/lang/Object;Ljava/io/File;Ljava/io/File;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$guidRegister
            invoke-static {p1}, $registrationUi->testAfterRegistration(Landroid/content/Context;)V
        """)

        val cloud = mutableClassDefBy("Lcom/youneedabudget/ynab/core/cloud/b;")
        val syncBudget = cloud.methods.single { it.name == "<init>" && it.parameterTypes.joinToString("") ==
            "Landroid/content/Context;Lcom/youneedabudget/ynab/core/cloud/a;Lcom/youneedabudget/ynab/core/cloud/g;" }
        val syncInstructions = syncBudget.implementation!!.instructions.toList()
        val readOwnRegistration = syncInstructions.indices.single {
            val ref = (syncInstructions[it] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Lcom/youneedabudget/ynab/core/cloud/r;" && ref.name == "<init>"
        }
        val selfRegister = (syncInstructions[readOwnRegistration] as FiveRegisterInstruction).registerG
        val dataRegister = (syncInstructions[readOwnRegistration] as FiveRegisterInstruction).registerE
        val ownRegister = (syncInstructions[readOwnRegistration] as FiveRegisterInstruction).registerC
        syncBudget.addInstructions(readOwnRegistration + 1, """
            invoke-virtual {v$ownRegister}, Lcom/youneedabudget/ynab/core/cloud/r;->e()Ljava/lang/String;
            move-result-object v4
            invoke-static {p1, v$dataRegister, v4}, ${PL}DeviceTakeover;->verifyOwnRegistration(Landroid/content/Context;Ljava/io/File;Ljava/lang/String;)V
        """)
        // The constructor has already resolved the backend and verified the data folder.
        // Insert before new-instance so a peer registration can never be read as our own mid-transfer.
        val newDevice = (readOwnRegistration - 1 downTo 0).first { syncInstructions[it].opcode == Opcode.NEW_INSTANCE }
        val deviceRegister = (syncInstructions[newDevice] as OneRegisterInstruction).registerA
        // Keep the branch label on the hook when the data folder comparison succeeds.
        syncBudget.replaceInstruction(newDevice,
            "invoke-static {p1, p0, p3, v$selfRegister}, ${PL}DeviceTakeover;->beforeSync(Landroid/content/Context;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;")
        syncBudget.addInstructions(newDevice + 1, """
            move-result-object v$selfRegister
            new-instance v$deviceRegister, Lcom/youneedabudget/ynab/core/cloud/r;
        """)

        // Keep the original load and navigation. Handle only an intentional registration pause or its continuation.
        val loader = mutableClassDefBy("Lcom/youneedabudget/ynab/app/cloud/BudgetLoadingActivity;")
        loader.methods.single {
            it.name == "a" && it.parameterTypes.joinToString("") == "Ljava/lang/String;Ljava/lang/Exception;"
        }.addInstructions(0, """
            invoke-static {p0, p2}, $registrationUi->loadFailed(Landroid/app/Activity;Ljava/lang/Exception;)Z
            move-result v0
            if-eqz v0, :cb_registration_original_failure
            return-void
            :cb_registration_original_failure
            nop
        """.trimIndent())
        val completed = loader.methods.single {
            it.name == "a" && it.parameterTypes.joinToString("") == "Ljava/lang/String;" && it.returnType == "V"
        }
        val completedCode = completed.implementation!!.instructions.toList()
        val emptyExtras = completedCode.indices.single { completedCode[it].opcode == Opcode.CONST_4 }
        val extrasRegister = (completedCode[emptyExtras] as OneRegisterInstruction).registerA
        completed.replaceInstruction(emptyExtras,
            "invoke-static {p0}, $registrationUi->loadCompleted(Landroid/app/Activity;)Landroid/os/Bundle;")
        completed.addInstruction(emptyExtras + 1, "move-result-object v$extrasRegister")
        val resumed = overview.methods.single { it.name == "onResume" && it.parameterTypes.isEmpty() }
        val resumedCode = resumed.implementation!!.instructions.toList()
        val resumedReturn = resumedCode.indices.single { resumedCode[it].opcode == Opcode.RETURN_VOID }
        resumed.replaceInstruction(resumedReturn, "invoke-static {p0}, $registrationUi->showRecovered(Landroid/app/Activity;)V")
        resumed.addInstruction(resumedReturn + 1, "return-void")
    }
}

private val alertProfileResources = resourcePatch {
    execute {
        addActivity(P + "AlertProfilesActivity", addString("cb_alert_profiles", "Notification profiles", "Profile powiadomień"), KEEP_ON_RESIZE)
        addActivity(P + "NotificationReviewActivity", addString("cb_alert_inbox", "To review", "Do przejrzenia"), KEEP_ON_RESIZE)
        addActivity(P + "EnableBankingActivity", "Enable Banking", mapOf("android:launchMode" to "singleTask") + KEEP_ON_RESIZE)
        addActivity(P + "BankConsentReturn", "Enable Banking", mapOf("android:exported" to "true", "android:noHistory" to "true"))
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as Element
            val bank = (0 until app.getElementsByTagName("activity").length)
                .map { app.getElementsByTagName("activity").item(it) as Element }
                .single { it.getAttribute("android:name") == P + "BankConsentReturn" }
            val callback = doc.createElement("intent-filter")
            callback.appendChild(doc.createElement("action").also { it.setAttribute("android:name", "android.intent.action.VIEW") })
            for (category in listOf("DEFAULT", "BROWSABLE")) callback.appendChild(doc.createElement("category").also {
                it.setAttribute("android:name", "android.intent.category." + category)
            })
            callback.appendChild(doc.createElement("data").also {
                it.setAttribute("android:scheme", "cbplus-enablebanking")
                it.setAttribute("android:host", "callback")
            })
            bank.appendChild(callback)
            val service = doc.createElement("service")
            service.setAttribute("android:name", P + "AlertProfileListener")
            service.setAttribute("android:label", "@string/cb_alert_profiles")
            service.setAttribute("android:exported", "true")
            service.setAttribute("android:permission", "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE")
            val filter = doc.createElement("intent-filter")
            filter.appendChild(doc.createElement("action").also {
                it.setAttribute("android:name", "android.service.notification.NotificationListenerService")
            })
            service.appendChild(filter)
            app.appendChild(service)
        }
        addShizukuProvider()
        excludeBankFromBackup()
    }
}

@Suppress("unused")
val alertProfilePatch = bytecodePatch(
    name = "Notification profiles",
    description = "Reads payment notifications of the banks you choose and prepares transactions to review and save. Optionally downloads transactions from the bank through Enable Banking (EU).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YNAB_CLASSIC)
    dependsOn(plusSettingsPatch, alertProfileResources)
    execute {
        val drawer = mutableClassDefBy("Lcom/youneedabudget/ynab/app/NavigationDrawerFragment;")
        val create = drawer.methods.single {
            it.name == "a" && it.parameterTypes.joinToString("") == "Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;"
        }
        val instructions = create.implementation!!.instructions.toList()
        val heading = instructions.indices.single {
            instructions[it].opcode == Opcode.CONST && (instructions[it] as WideLiteralInstruction).wideLiteral == 0x7f040027L
        }
        val inflated = (heading until instructions.size).first { instructions[it].opcode == Opcode.MOVE_RESULT_OBJECT }
        val register = (instructions[inflated] as OneRegisterInstruction).registerA
        create.addInstructions(inflated + 1, """
            invoke-static {v$register}, Lorg/classicbudget/patch/NotificationReviewDrawer;->attach(Landroid/view/View;)Landroid/view/View;
            move-result-object v$register
        """.trimIndent())

        val editor = mutableClassDefBy("Lcom/youneedabudget/ynab/app/edit/TxnEntryActivity;")
        val opening = mutableClassDefBy("Lcom/youneedabudget/ynab/app/edit/TxnEntryActivity\$1;").methods.single {
            it.name == "a" && it.parameterTypes.joinToString("") == "Lcom/youneedabudget/ynab/core/backend/j;"
        }
        val instructionsBeforeEntry = opening.implementation!!.instructions.toList()
        val entryView = instructionsBeforeEntry.indices.single {
            val ref = (instructionsBeforeEntry[it] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Lcom/youneedabudget/ynab/app/edit/n;" && ref.name == "b" &&
                ref.parameterTypes.joinToString("") == "Z" && ref.returnType == "Landroid/support/v4/a/k;"
        }
        val showAmount = (instructionsBeforeEntry[entryView] as FiveRegisterInstruction).registerC
        val entry = "Lorg/classicbudget/patch/NotificationEntry;"
        opening.addInstructions(entryView, """
            invoke-static {p0, v$showAmount}, $entry->prefill(Ljava/lang/Object;Z)Z
            move-result v$showAmount
        """.trimIndent())

        val submit = editor.methods.single { it.name == "b_" && it.parameterTypes.isEmpty() }
        submit.addInstructions(0, """
            invoke-static {p0}, $entry->beforeSave(Landroid/app/Activity;)Z
            move-result v0
            if-nez v0, :notification_save_allowed
            return-void
            :notification_save_allowed
            nop
        """.trimIndent())

        val result = editor.methods.single {
            it.name == "a" && it.parameterTypes.joinToString("") == "Lcom/youneedabudget/ynab/core/app/a/e\$a;"
        }
        result.addInstructions(0, """
            invoke-static {p0}, $entry->afterSave(Landroid/app/Activity;)V
        """.trimIndent())
    }
}

@Suppress("unused")
val recoverDeviceLetterPatch = bytecodePatch(
    name = "Recover a device letter (advanced)",
    description = "Each synced budget uses a letter per device. YNAB 4 for Windows reads only A–Z " +
        "(26 places per budget). A normal app update keeps the existing registration. If Plus cannot " +
        "find its registration and a letter is free, this patch can offer your previous letter " +
        "before writing a new one. The phone model is only a clue. Register with the new letter if " +
        "unsure. Recover a letter only if it belonged to your previous installation and that " +
        "installation will never sync this budget again. Plus checks synchronization before changing " +
        "the registration. When all 26 letters are taken, it offers the letters of retired phones instead. " +
        "Works with Dropbox, a synced folder and Koofr, not with other WebDAV servers. " +
        "The offer requires no other YNAB edition on this phone.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YNAB_CLASSIC)
    dependsOn(plusSettingsPatch)
    execute {
        val takeover = mutableClassDefBy("${PL}DeviceTakeover;")
        val enabled = takeover.methods.single { it.name == "earlyRecoveryEnabled" }
        val instructions = enabled.implementation!!.instructions.toList()
        val index = instructions.indices.single { instructions[it].opcode == Opcode.CONST_4 }
        val register = (instructions[index] as OneRegisterInstruction).registerA
        enabled.replaceInstruction(index, "const/4 v$register, 0x1")
    }
}

// ---------------------------------------------------------------- Reports (+ alerts, widget)

private const val WIDGET_LAYOUT = """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android" android:id="@+id/cb_widget_root" android:layout_width="match_parent" android:layout_height="match_parent"
    android:orientation="vertical" android:padding="12dp" android:background="#E6143D4F">
    <TextView android:id="@+id/cb_widget_title" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textColor="#FFFFFF" android:textSize="15sp" android:textStyle="bold" android:singleLine="true" />
    <TextView android:id="@+id/cb_widget_line1" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textColor="#FFFFFF" android:textSize="13sp" />
    <TextView android:id="@+id/cb_widget_line2" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textColor="#FFD7D0" android:textSize="13sp" />
    <TextView android:id="@+id/cb_widget_line3" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textColor="#D0E8FF" android:textSize="13sp" />
</LinearLayout>
"""
private const val WIDGET_INFO = """<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android" android:minWidth="250dp" android:minHeight="110dp"
    android:updatePeriodMillis="1800000" android:initialLayout="@layout/cb_widget" android:resizeMode="horizontal|vertical" android:widgetCategory="home_screen" />
"""

internal val reportsResources = resourcePatch {
    execute {
        addActivity(P + "ReportsActivity", addString("cb_reports", "Reports", "Raporty"))
        get("res/layout/cb_widget.xml", false).writeText(WIDGET_LAYOUT)
        get("res/xml/cb_widget_info.xml", false).also { it.parentFile.mkdirs() }.writeText(WIDGET_INFO)
        val widgetLabel = addString("cb_widget_label", "Budget (Plus)", "Budżet (Plus)")
        document("AndroidManifest.xml").use { doc ->
            if (hasComponent(doc, "receiver", P + "BudgetWidget")) return@use
            val app = doc.getElementsByTagName("application").item(0) as Element
            val r = doc.createElement("receiver")
            r.setAttribute("android:name", P + "BudgetWidget"); r.setAttribute("android:exported", "false"); r.setAttribute("android:label", widgetLabel)
            val filter = doc.createElement("intent-filter")
            filter.appendChild(doc.createElement("action").also { it.setAttribute("android:name", "android.appwidget.action.APPWIDGET_UPDATE") })
            r.appendChild(filter)
            r.appendChild(doc.createElement("meta-data").also {
                it.setAttribute("android:name", "android.appwidget.provider"); it.setAttribute("android:resource", "@xml/cb_widget_info")
            })
            app.appendChild(r)
        }

    }
}

@Suppress("unused")
val reportsPatch = bytecodePatch(
    name = "Reports",
    description = "Read-only reports from the main menu: spending by category and payee (with trends), income vs expense, " +
        "net worth, by device, upcoming scheduled payments. Filters like YNAB 4 desktop. " +
        "Also a home-screen widget and an optional overspending alert. Never writes to the budget.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YNAB_CLASSIC)
    dependsOn(reportsResources, plusSettingsPatch)
    extendWith("extensions/extension.mpe")
    execute { }
}

// ---------------------------------------------------------------- Display (dark theme, transitions, balance bars)


/**
 * AppTheme gets android:forceDarkAllowed=true (Android's own dark rendering in night mode). Morphe's
 * resource encoder resolves android:* names against the APK's old framework (API 25), where this API 29
 * attribute does not exist, so it is written by resource ID in the encoder's own unknown-name syntax.
 */
internal val displayResources = resourcePatch {
    execute {
        lateinit var dayTheme: Element
        var dayKeypad: Element? = null
        document("res/values/styles.xml").use { doc ->
            val styles = doc.getElementsByTagName("style")
            val theme = (0 until styles.length).map { styles.item(it) as Element }.single { it.getAttribute("name") == "AppTheme" }
            setItem(doc, theme, FORCE_DARK_ALLOWED, "true")
            // Pop-ups get own styles so night mode can give them a solid background (below). In day mode each one is
            // exactly its Holo light parent, i.e. unchanged.
            for (popup in POPUPS) {
                setItem(doc, theme, popup.attribute, "@style/${popup.style}")
                if ((0 until styles.length).none { (styles.item(it) as Element).getAttribute("name") == popup.style }) {
                    doc.documentElement.appendChild(popupStyle(doc, popup, null))
                }
            }
            // The original app's own questions, errors and calendar: the rounded window of the Plus screens instead of Holo.
            for (name in DIALOG_THEMES) setItem(doc, theme, name, "@style/$DIALOG_STYLE")
            if ((0 until styles.length).none { (styles.item(it) as Element).getAttribute("name") == DIALOG_STYLE }) {
                addStyle(doc, DIALOG_STYLE, "@android:style/Theme.Material.Light.Dialog.Alert",
                    "android:windowBackground" to "@drawable/$DIALOG_PANEL", "android:buttonBarButtonStyle" to "@style/$DIALOG_BUTTON_STYLE")
                // Widget.Material.Light.Button.ButtonBar.AlertDialog is private: the phone ignored it and drew grey buttons.
                addStyle(doc, DIALOG_BUTTON_STYLE, "@android:style/Widget.Material.Light.Button.Borderless.Colored",
                    "android:textAllCaps" to "false", "android:minWidth" to "64dp", "android:minHeight" to "48dp")
            }
            dayTheme = theme.cloneNode(true) as Element
            dayKeypad = (0 until styles.length).map { styles.item(it) as Element }.firstOrNull { it.getAttribute("name") == KEYPAD_STYLE }
                ?.cloneNode(true) as Element?
        }
        // Android 16 QPR (API 36.1; reports from a Pixel 7a and Android 17, reproduced on the emulator): force dark
        // lightens text but no longer darkens some Holo light nine-patches, so the ⋮ menu ("Open budget"), dialog
        // button bars and dialog lists are white on white. Night mode therefore gives pop-ups a solid dark colour and
        // dialogs the system's light DeviceDefault theme, whose backgrounds are plain colours that force dark still
        // darkens. Dialogs must stay a light theme: force dark then also lightens the text of their custom views, which
        // are built from the light activity theme (1.0.1 used the dark dialog theme and that text became dark on dark).
        // values-night is used only when the app runs in night mode.
        // The amount and passcode keypads use light nine-patch keys (keypad_default) that Android 16 QPR force dark no
        // longer darkens: light-blue digits on light grey keys. Night mode gives them a plain dark key instead.
        val keypadDrawable = get("res/drawable/$KEYPAD_NIGHT_DRAWABLE.xml", false)
        if (!keypadDrawable.exists()) keypadDrawable.writeText(KEYPAD_NIGHT_SELECTOR)
        val panel = get("res/drawable/$DIALOG_PANEL.xml", false)
        if (!panel.exists()) panel.writeText(DIALOG_PANEL_SHAPE)
        val night = get("res/values-night/styles.xml", false)
        if (!night.exists()) {
            night.parentFile.mkdirs()
            night.writeText("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>\n")
        }
        document("res/values-night/styles.xml").use { doc ->
            val styles = doc.getElementsByTagName("style")
            val names = (0 until styles.length).map { (styles.item(it) as Element).getAttribute("name") }
            for (popup in POPUPS) {
                if (popup.style !in names) doc.documentElement.appendChild(popupStyle(doc, popup, POPUP_NIGHT_BACKGROUND))
            }
            val oledTheme = doc.createElement("style")
            oledTheme.setAttribute("name", "CbOledTheme")
            for (popup in POPUPS) {
                val oledPopup = Popup(popup.attribute, "${popup.style}Oled", popup.parent)
                doc.documentElement.appendChild(popupStyle(doc, oledPopup, "#ff000000"))
                setItem(doc, oledTheme, oledPopup.attribute, "@style/${oledPopup.style}")
            }
            doc.documentElement.appendChild(oledTheme)
            val keypad = dayKeypad
            if (keypad != null && KEYPAD_STYLE !in names) {
                val copy = doc.importNode(keypad, true) as Element
                setItem(doc, copy, "android:background", "@drawable/$KEYPAD_NIGHT_DRAWABLE")
                doc.documentElement.appendChild(copy)
            }
            // A night copy of AppTheme (only Display edits AppTheme) that differs only in the dialog theme.
            if ("AppTheme" !in names) {
                val theme = doc.importNode(dayTheme, true) as Element
                // The system's own accent would be its violet; force dark lightens this teal like the rest.
                addStyle(doc, DIALOG_NIGHT_STYLE, "@android:style/Theme.DeviceDefault.Light.Dialog.Alert",
                    "android:colorAccent" to "#ff00796b", "android:buttonBarButtonStyle" to "@style/$DIALOG_BUTTON_STYLE")
                for (name in DIALOG_THEMES) setItem(doc, theme, name, "@style/$DIALOG_NIGHT_STYLE")
                doc.documentElement.appendChild(theme)
            }
        }
    }
}
private const val FORCE_DARK_ALLOWED = "r0x0101058c" // android:forceDarkAllowed
private const val POPUP_NIGHT_BACKGROUND = "#ff2b2b2b"
private const val KEYPAD_STYLE = "keypadButton"
private const val KEYPAD_NIGHT_DRAWABLE = "cb_keypad_night"
private const val DIALOG_STYLE = "CbDialog"
private const val DIALOG_NIGHT_STYLE = "CbDialogNight"
private const val DIALOG_BUTTON_STYLE = "CbDialogButton"
private const val DIALOG_PANEL = "cb_dialog_panel"
private val DIALOG_THEMES = listOf("android:alertDialogTheme", "android:datePickerDialogTheme")

/** The same panel as PlusTheme.panel: 14 dp corners, 16 dp from the edges of the screen. */
private val DIALOG_PANEL_SHAPE = """<?xml version="1.0" encoding="utf-8"?>
<inset xmlns:android="http://schemas.android.com/apk/res/android" android:insetLeft="16dp" android:insetTop="16dp" android:insetRight="16dp" android:insetBottom="16dp">
    <shape><solid android:color="#ffffffff" /><corners android:radius="14dp" /></shape>
</inset>
"""

/** Dark key with a black outline (neighbours form a black grid like the stock keys); a lighter grey while pressed. */
private val KEYPAD_NIGHT_SELECTOR = """<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape><solid android:color="#ff3a3a3a" /><stroke android:width="1dp" android:color="#ff000000" /></shape>
    </item>
    <item>
        <shape><solid android:color="#ff1c1c1c" /><stroke android:width="1dp" android:color="#ff000000" /></shape>
    </item>
</selector>
"""

/** A pop-up whose Holo light background may stay light under force dark: theme attribute, own style, Holo light parent. */
private class Popup(val attribute: String, val style: String, val parent: String)

private val POPUPS = listOf(
    Popup("android:popupMenuStyle", "CbPopupMenu", "@android:style/Widget.Holo.Light.PopupMenu"),
    Popup("android:autoCompleteTextViewStyle", "CbAutoComplete", "@android:style/Widget.Holo.Light.AutoCompleteTextView"),
    Popup("android:spinnerStyle", "CbSpinner", "@android:style/Widget.Holo.Light.Spinner"),
)

private fun setItem(doc: org.w3c.dom.Document, theme: Element, name: String, value: String) {
    val items = theme.getElementsByTagName("item")
    val existing = (0 until items.length).map { items.item(it) as Element }.firstOrNull { it.getAttribute("name") == name }
    if (existing != null) {
        existing.textContent = value
        return
    }
    theme.appendChild(doc.createElement("item").also { it.setAttribute("name", name); it.textContent = value })
}

private fun addStyle(doc: org.w3c.dom.Document, name: String, parent: String, vararg items: Pair<String, String>) {
    val style = doc.createElement("style")
    style.setAttribute("name", name)
    style.setAttribute("parent", parent)
    for ((item, value) in items) style.appendChild(doc.createElement("item").also { it.setAttribute("name", item); it.textContent = value })
    doc.documentElement.appendChild(style)
}

private fun popupStyle(doc: org.w3c.dom.Document, popup: Popup, background: String?): Element {
    val style = doc.createElement("style")
    style.setAttribute("name", popup.style)
    style.setAttribute("parent", popup.parent)
    if (background != null) {
        style.appendChild(doc.createElement("item").also { it.setAttribute("name", "android:popupBackground"); it.textContent = background })
    }
    return style
}

// Dark theme: AppTheme cannot carry android:forceDarkAllowed here (Morphe's resource encoder does not know that API 29
// attribute), so Display turns the window renderer's force-dark on at runtime instead (Display.applyForceDark).

/** Application.onCreate of the app (NewUIApp): the class that logs "NewUIApp starting up". */
internal object AppOnCreateFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("NewUIApp starting up")),
)

@Suppress("unused")
val displayPatch = bytecodePatch(
    name = "Dark theme and no screen-transition jump",
    description = "Dark theme drawn by Android's own dark rendering (follow the phone, always dark, or off; Android 10+), " +
        "switched on for each screen at runtime. Original screen transitions remain enabled by default; " +
        "they can be disabled in Plus settings to fix the jump on affected phones.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YNAB_CLASSIC)
    dependsOn(displayResources, plusSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Every Activity.overridePendingTransition(II)V in the app goes through Display.transition.
        var calls = 0
        classDefForEach { classDef ->
            if (!classDef.type.startsWith("Lcom/youneedabudget/")) return@classDefForEach
            val has = classDef.methods.any { m -> m.implementation?.instructions?.any { isTransition(it) } == true }
            if (!has) return@classDefForEach
            mutableClassDefBy(classDef).methods.forEach { method ->
                val list = method.implementation?.instructions?.toList() ?: return@forEach
                list.forEachIndexed { index, insn ->
                    if (!isTransition(insn)) return@forEachIndexed
                    val r = insn as FiveRegisterInstruction
                    method.replaceInstruction(index, "invoke-static { v${r.registerC}, v${r.registerD}, v${r.registerE} }, ${PL}Display;->transition(Landroid/app/Activity;II)V")
                    calls++
                }
            }
        }
        if (calls == 0) throw IllegalStateException("No screen transitions found")

        // The drawer's ListView has a stock teal gradient. Change it at inflation only for OLED.
        val drawer = mutableClassDefBy("Lcom/youneedabudget/ynab/app/NavigationDrawerFragment;")
        val inflateDrawer = drawer.methods.single {
            it.name == "a" && it.parameterTypes.joinToString("") == "Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;"
        }
        val drawerCode = inflateDrawer.implementation!!.instructions.toList()
        val drawerLayout = drawerCode.indices.single {
            drawerCode[it].opcode == Opcode.CONST && (drawerCode[it] as WideLiteralInstruction).wideLiteral == 0x7f040017L
        }
        val drawerView = (drawerLayout until drawerCode.size).first { drawerCode[it].opcode == Opcode.MOVE_RESULT_OBJECT }
        val drawerRegister = (drawerCode[drawerView] as OneRegisterInstruction).registerA
        inflateDrawer.addInstruction(drawerView + 1, "invoke-static {v$drawerRegister}, ${PL}Display;->navigationDrawer(Landroid/view/View;)V")

        // 2. Display.install(app) at the end of Application.onCreate (before its final return).
        AppOnCreateFingerprint.method.let { method ->
            val last = method.implementation!!.instructions.toList().indexOfLast { it.opcode == Opcode.RETURN_VOID }
            method.addInstruction(last, "invoke-static { p0 }, ${PL}Display;->install(Landroid/app/Application;)V")
        }
    }
}

private fun isTransition(insn: com.android.tools.smali.dexlib2.iface.instruction.Instruction): Boolean =
    insn.opcode == Opcode.INVOKE_VIRTUAL &&
        ((insn as ReferenceInstruction).reference as MethodReference).let { it.name == "overridePendingTransition" && it.parameterTypes.size == 2 }

// ---------------------------------------------------------------- Account suggestions and payee rules

private const val DEFAULT_SQL = "SELECT     t.accountId FROM       txnTable t LEFT OUTER JOIN accountTable a ON t.accountId = a._id WHERE      a.hidden = 0 AND t.deleted = 0 ORDER BY   t._id DESC LIMIT 1"

internal object DefaultSqlFingerprint : Fingerprint(returnType = "V", filters = listOf(string(DEFAULT_SQL)))

@Suppress("unused")
val accountSuggestionsPatch = bytecodePatch(
    name = "Account suggestions and payee rules",
    description = "In the transaction editor, suggest accounts from your own entries and your own accounts " +
        "(a shared budget: not your partner's), and apply payee rules (payee is/contains X -> account and/or category). " +
        "An optional checkbox in Add Transaction opens a rule to confirm after saving.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YNAB_CLASSIC)
    dependsOn(plusSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val default = DefaultSqlFingerprint.method
        val instructions = default.implementation!!.instructions.toList()
        // The first occurrence belongs to the original diagnostic. Replace the one used by the query.
        val index = instructions.indexOfLast {
            it.opcode == Opcode.CONST_STRING &&
                ((it as ReferenceInstruction).reference as com.android.tools.smali.dexlib2.iface.reference.StringReference)
                    .string == DEFAULT_SQL
        }
        check(index >= 0)
        val register = (instructions[index] as OneRegisterInstruction).registerA
        default.replaceInstruction(index, "invoke-static {}, ${PL}AccountSuggest;->defaultSql()Ljava/lang/String;")
        default.addInstructions(index + 1, "move-result-object v$register")

        val sources = "${PL}SuggestionSource;"
        val editorType = "Lcom/youneedabudget/ynab/app/edit/TxnEntryActivity;"
        val editor = mutableClassDefBy(editorType)
        val autoFill = editor.methods.single { it.name == "d" && it.parameterTypes == listOf("Ljava/lang/String;") }
        val lookupTypes = "Lcom/youneedabudget/ynab/core/c/f;Ljava/lang/String;"
        listOf("a" to "lookupAccount", "b" to "lookupCategory").forEach { (original, replacement) ->
            val code = autoFill.implementation!!.instructions.toList()
            val lookup = code.indices.single { position ->
                val ref = (code[position] as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Lcom/youneedabudget/ynab/core/app/a/a;" && ref.name == original &&
                    ref.parameterTypes.joinToString("") == lookupTypes && ref.returnType == "J"
            }
            val args = code[lookup] as FiveRegisterInstruction
            autoFill.replaceInstruction(
                lookup, "invoke-static {p0, v${args.registerC}, v${args.registerD}}, $sources->$replacement($editorType${lookupTypes})J",
            )
        }
        // a(J) clears the native account bit 0x10. d(J) clears the category bit 0x02.
        listOf("a" to "manualAccount", "d" to "manualCategory").forEach { (name, call) ->
            editor.methods.single { it.name == name && it.parameterTypes == listOf("J") }.addInstruction(
                0, "invoke-static {p0}, $sources->$call(Landroid/app/Activity;)V",
            )
        }
        val openBudget = mutableClassDefBy("Lcom/youneedabudget/ynab/app/edit/TxnEntryActivity\$1;").methods.single {
            it.name == "a" && it.parameterTypes == listOf("Lcom/youneedabudget/ynab/core/backend/j;")
        }
        val opening = openBudget.implementation!!.instructions.toList()
        val applyDefault = opening.indices.single { position ->
            val ref = (opening[position] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == editorType && ref.name == "c" &&
                ref.parameterTypes.joinToString("") == "${editorType}J" && ref.returnType == "V"
        }
        val defaultArgs = opening[applyDefault] as FiveRegisterInstruction
        openBudget.addInstruction(
            applyDefault, "invoke-static {v${defaultArgs.registerC}}, $sources->defaultAccount($editorType)V",
        )

        val form = mutableClassDefBy("Lcom/youneedabudget/ynab/app/edit/n;").methods.single {
            it.name == "a" && it.returnType == "Landroid/view/View;" &&
                it.parameterTypes.joinToString("") == "Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;"
        }
        val formInstructions = form.implementation!!.instructions.toList()
        val returned = formInstructions.indices.single { formInstructions[it].opcode == Opcode.RETURN_OBJECT }
        val formRegister = (formInstructions[returned] as OneRegisterInstruction).registerA
        val rules = "${PL}TransactionPayeeRule;"
        form.addInstruction(
            returned, "invoke-static/range {v$formRegister .. v$formRegister}, $rules->attach(Landroid/view/View;)V",
        )

        val operationType = "Lcom/youneedabudget/ynab/core/backend/r;"
        val write = mutableClassDefBy(operationType).methods.single {
            it.name == "b" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val writeInstructions = write.implementation!!.instructions.toList()
        val insertions = writeInstructions.indices.filter { index ->
            val instruction = writeInstructions[index]
            val target = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_DIRECT && target?.definingClass == operationType &&
                target.name == "a" && target.returnType == "J" &&
                target.parameterTypes.joinToString("") == "Lcom/youneedabudget/ynab/core/app/a/f;J"
        }
        check(insertions.size == 2) { "Expected a root transaction write and a split child write" }
        val rootResult = insertions.first() + 1
        check(writeInstructions[rootResult].opcode == Opcode.MOVE_RESULT_WIDE)
        val row = (writeInstructions[rootResult] as OneRegisterInstruction).registerA
        write.addInstruction(rootResult + 1, "invoke-static {p0, v$row, v${row + 1}}, $rules->captureSavedRow(Ljava/lang/Object;J)V")

        // "CORNER MARKET" from a bank is the payee "Corner Market": the state gets the known name before the lookup by exact name,
        // so the payee and its saved place (looked up by the same name) agree.
        val stateType = "Lcom/youneedabudget/ynab/core/app/a/b;"
        write.addInstructions(0, """
            iget-object v0, p0, $operationType->a:Lcom/youneedabudget/ynab/core/c/f;
            invoke-virtual {v0}, Lcom/youneedabudget/ynab/core/c/f;->c()Landroid/database/sqlite/SQLiteDatabase;
            move-result-object v0
            iget-object v1, p0, $operationType->h:$stateType
            invoke-virtual {v1}, $stateType->m()Ljava/lang/String;
            move-result-object v2
            invoke-static {v0, v2}, ${PL}SamePayee;->name(Landroid/database/sqlite/SQLiteDatabase;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v2
            if-eqz v2, :cb_no_payee
            invoke-virtual {v1, v2}, $stateType->b(Ljava/lang/String;)V
            :cb_no_payee
            nop
        """.trimIndent())

        val taskType = "Lcom/youneedabudget/ynab/core/app/a/e;"
        val resultType = "Lcom/youneedabudget/ynab/core/app/a/e\$a;"
        val task = mutableClassDefBy(taskType).methods.single {
            it.name == "a" && it.parameterTypes.joinToString("") == "[Ljava/lang/Void;" && it.returnType == resultType
        }
        val taskInstructions = task.implementation!!.instructions.toList()
        val returnIndex = taskInstructions.indices.single { taskInstructions[it].opcode == Opcode.RETURN_OBJECT }
        val result = (taskInstructions[returnIndex] as OneRegisterInstruction).registerA
        check(result != 0 && task.implementation!!.registerCount <= 16)
        // Branches to the original return must also bind the completed native result.
        task.replaceInstruction(returnIndex, "nop")
        task.addInstructions(returnIndex + 1, """
            iget-object v0, p0, $taskType->a:$operationType
            invoke-static {v0, v$result}, $rules->bindSaveResult(Ljava/lang/Object;Ljava/lang/Object;)V
            return-object v$result
        """.trimIndent())

        val saved = editor.methods.single {
            it.name == "a" && it.parameterTypes.joinToString("") == resultType
        }
        // The callback can report a failure; the extension checks the result before opening a draft.
        saved.addInstruction(0, "invoke-static {p0, p1}, $rules->afterSave(Landroid/app/Activity;Ljava/lang/Object;)V")
        editor.methods.single { it.name == "onSaveInstanceState" }.addInstructions(0, """
            invoke-static {p0, p1}, $rules->saveChoice(Landroid/app/Activity;Landroid/os/Bundle;)V
            invoke-static {p0, p1}, $sources->save(Landroid/app/Activity;Landroid/os/Bundle;)V
        """.trimIndent())
        editor.methods.single { it.name == "onCreate" }.addInstructions(0, """
            invoke-static {p0, p1}, $rules->restoreChoice(Landroid/app/Activity;Landroid/os/Bundle;)V
            invoke-static {p0, p1}, $sources->restore(Landroid/app/Activity;Landroid/os/Bundle;)V
        """.trimIndent())
    }
}

// Original chooser keeps its active/deleted filters, transfer exclusion and row identities.
@Suppress("unused")
val payeeSearchPatch = bytecodePatch(
    name = "Payee search: any word and no accents",
    description = "Find payees by any part of their name, ignoring case and accents (zabka finds Żabka). Stored names stay unchanged.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YNAB_CLASSIC)
    extendWith("extensions/extension.mpe")
    execute {
        var calls = 0
        classDefForEach { definition ->
            if (definition.type != "Lcom/youneedabudget/ynab/app/edit/f\$4;") return@classDefForEach
            mutableClassDefBy(definition).methods.forEach { method ->
                if (method.name != "runQuery" || method.parameterTypes != listOf("Ljava/lang/CharSequence;")) return@forEach
                val implementation = method.implementation ?: return@forEach
                check(implementation.registerCount <= 16) { "Payee query register layout changed" }
                implementation.instructions.toList().forEachIndexed { index, instruction ->
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    if (instruction.opcode != Opcode.INVOKE_VIRTUAL || ref?.definingClass != "Landroid/database/sqlite/SQLiteDatabase;" || ref.name != "rawQuery") return@forEachIndexed
                    val r = instruction as FiveRegisterInstruction
                    method.replaceInstruction(index, "invoke-static { v${r.registerC}, v${r.registerD}, v${r.registerE}, p1 }, ${PL}PayeeSearch;->query(Landroid/database/sqlite/SQLiteDatabase;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/CharSequence;)Landroid/database/Cursor;")
                    calls++
                }
            }
        }
        check(calls == 1) { "Expected exactly one original payee chooser query, got $calls" }
    }
}
