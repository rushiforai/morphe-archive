package app.mydsu.patches.qrshortcut

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.mydsu.patches.shared.Constants.COMPATIBILITY_MYDSU
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Element

private const val EXTENSION_HELPER = "Lapp/mydsu/extension/MyDSUOfflineHelper;"
private const val ACTION_QR_OFFLINE = "com.ristocloudgroup.mydsu.action.QR_OFFLINE"
private const val MAIN_ACTIVITY_NAME = "com.ristocloudgroup.mydsu.MainActivity"
private const val DRAWER_ALIAS_NAME = "com.ristocloudgroup.mydsu.QRMensaLauncher"

@Suppress("unused")
val qrShortcutPatch = patch(
    name = "QR Mensa Offline Shortcut",
    description = "Abilita la scorciatoia statica 'QR Mensa' ad avvio istantaneo (0 ms offline) " +
        "intercettando la rete POSIX/JVM prima dell'engine Flutter.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MYDSU)

    val showDrawerIcon by booleanOption(
        key = "showDrawerIcon",
        default = false,
        title = "Mostra anche icona nel Drawer",
        description = "Aggiunge un'icona separata 'QR Mensa' nel cassetto delle applicazioni oltre alla scorciatoia statica."
    )

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Aggiunge le stringhe dello shortcut in res/values/strings.xml
        resourceXml("res/values/strings.xml", copy = false).use { strings ->
            strings.root.appendChild("string") {
                setAttribute("name", "shortcut_qr_short")
                text = "QR Mensa"
            }
            strings.root.appendChild("string") {
                setAttribute("name", "shortcut_qr_long")
                text = "Apri QR Code Mensa"
            }
        }

        // 2. Scrive res/xml/shortcuts.xml (ResourceIdProcessor assegna automaticamente il public ID)
        val shortcutsXmlFile = resourceFile("res/xml/shortcuts.xml", copy = false)
        shortcutsXmlFile.parentFile?.mkdirs()
        shortcutsXmlFile.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <shortcuts xmlns:android="http://schemas.android.com/apk/res/android">
                <shortcut
                    android:shortcutId="mensa_qr_offline"
                    android:enabled="true"
                    android:icon="@mipmap/ic_launcher"
                    android:shortcutShortLabel="@string/shortcut_qr_short"
                    android:shortcutLongLabel="@string/shortcut_qr_long">
                    <intent
                        android:action="$ACTION_QR_OFFLINE"
                        android:targetPackage="com.ristocloudgroup.mydsu"
                        android:targetClass="$MAIN_ACTIVITY_NAME">
                        <extra android:name="FORCE_OFFLINE" android:value="true" />
                    </intent>
                </shortcut>
            </shortcuts>
            """.trimIndent() + "\n"
        )

        // 3. Modifica AndroidManifest.xml (use {} salva sempre le modifiche)
        document("AndroidManifest.xml").use { doc ->
            val manifestEl = doc.documentElement
            manifestEl.removeAttribute("android:requiredSplitTypes")
            manifestEl.removeAttribute("android:splitTypes")

            val applicationEl = manifestEl.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Missing <application> element in AndroidManifest.xml")

            applicationEl.setAttribute("android:extractNativeLibs", "true")
            applicationEl.removeAttribute("android:isSplitRequired")

            // Rimuove i meta-data di split/stamp Google Play che bloccano gli APK ricompilati/uniti
            val appChildren = applicationEl.childNodes
            val toRemove = mutableListOf<Element>()
            for (i in 0 until appChildren.length) {
                val node = appChildren.item(i) as? Element ?: continue
                if (node.tagName == "meta-data") {
                    val metaName = node.getAttribute("android:name")
                    if (metaName.startsWith("com.android.vending.splits") ||
                        metaName.startsWith("com.android.stamp") ||
                        metaName == "com.android.vending.derived.apk.id"
                    ) {
                        toRemove += node
                    }
                }
            }
            toRemove.forEach { applicationEl.removeChild(it) }

            // Configura MainActivity con meta-data shortcuts e intent-filter QR_OFFLINE
            val activities = applicationEl.getElementsByTagName("activity")
            var mainActivityEl: Element? = null
            for (i in 0 until activities.length) {
                val activity = activities.item(i) as Element
                val name = activity.getAttribute("android:name")
                if (name == MAIN_ACTIVITY_NAME || name.endsWith(".MainActivity")) {
                    mainActivityEl = activity
                    break
                }
            }
            val targetActivity = mainActivityEl
                ?: throw PatchException("MainActivity not found in AndroidManifest.xml")

            val existingMeta = targetActivity.getElementsByTagName("meta-data")
            var hasShortcutsMeta = false
            for (i in 0 until existingMeta.length) {
                val meta = existingMeta.item(i) as Element
                if (meta.getAttribute("android:name") == "android.app.shortcuts") {
                    hasShortcutsMeta = true
                    break
                }
            }
            if (!hasShortcutsMeta) {
                targetActivity.appendChild(
                    doc.createElement("meta-data").apply {
                        setAttribute("android:name", "android.app.shortcuts")
                        setAttribute("android:resource", "@xml/shortcuts")
                    }
                )
            }

            val existingFilters = targetActivity.getElementsByTagName("intent-filter")
            var hasOfflineAction = false
            for (i in 0 until existingFilters.length) {
                val filter = existingFilters.item(i) as Element
                val actions = filter.getElementsByTagName("action")
                for (j in 0 until actions.length) {
                    val action = actions.item(j) as Element
                    if (action.getAttribute("android:name") == ACTION_QR_OFFLINE) {
                        hasOfflineAction = true
                        break
                    }
                }
                if (hasOfflineAction) break
            }
            if (!hasOfflineAction) {
                targetActivity.appendChild(
                    doc.createElement("intent-filter").apply {
                        appendChild(
                            doc.createElement("action").apply {
                                setAttribute("android:name", ACTION_QR_OFFLINE)
                            }
                        )
                        appendChild(
                            doc.createElement("category").apply {
                                setAttribute("android:name", "android.intent.category.DEFAULT")
                            }
                        )
                    }
                )
            }

            // Opzionale: aggiunge icona dedicata 'QR Mensa' nel drawer tramite activity-alias
            if (showDrawerIcon == true) {
                val aliases = applicationEl.getElementsByTagName("activity-alias")
                var hasAlias = false
                for (i in 0 until aliases.length) {
                    val alias = aliases.item(i) as Element
                    if (alias.getAttribute("android:name") == DRAWER_ALIAS_NAME) {
                        hasAlias = true
                        break
                    }
                }
                if (!hasAlias) {
                    applicationEl.appendChild(
                        doc.createElement("activity-alias").apply {
                            setAttribute("android:name", DRAWER_ALIAS_NAME)
                            setAttribute("android:targetActivity", MAIN_ACTIVITY_NAME)
                            setAttribute("android:exported", "true")
                            setAttribute("android:icon", "@mipmap/ic_launcher")
                            setAttribute("android:label", "@string/shortcut_qr_short")
                            appendChild(
                                doc.createElement("intent-filter").apply {
                                    appendChild(
                                        doc.createElement("action").apply {
                                            setAttribute("android:name", "android.intent.action.MAIN")
                                        }
                                    )
                                    appendChild(
                                        doc.createElement("category").apply {
                                            setAttribute("android:name", "android.intent.category.LAUNCHER")
                                        }
                                    )
                                }
                            )
                            appendChild(
                                doc.createElement("intent-filter").apply {
                                    appendChild(
                                        doc.createElement("action").apply {
                                            setAttribute("android:name", ACTION_QR_OFFLINE)
                                        }
                                    )
                                    appendChild(
                                        doc.createElement("category").apply {
                                            setAttribute("android:name", "android.intent.category.DEFAULT")
                                        }
                                    )
                                }
                            )
                        }
                    )
                }
            }
        }

        // 4. Inietta gli hook Smali nel ciclo di vita della FlutterActivity (MainActivity o superclasse u5/e)
        val mainClassDef = MainActivityConstructorFingerprint.originalClassDef
        val activityClassType = if (mainClassDef.methods.any { it.name == "onCreate" }) {
            mainClassDef.type
        } else {
            mainClassDef.superclass
                ?: throw PatchException("Superclass of ${mainClassDef.type} not found")
        }
        val activityClass = mutableClassDefBy(activityClassType)

        val onCreateMethod = activityClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        } ?: throw PatchException("onCreate(Bundle) not found in $activityClassType")

        // Tassativo /range perche' onCreate ha .locals 17 (p0 = v17 > v15)
        onCreateMethod.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $EXTENSION_HELPER->onActivityCreate(Landroid/app/Activity;)V
            """
        )

        val onNewIntentMethod = activityClass.methods.firstOrNull {
            it.name == "onNewIntent" && it.parameterTypes == listOf("Landroid/content/Intent;")
        }
        if (onNewIntentMethod != null) {
            val superIdx = onNewIntentMethod.implementation?.instructions
                ?.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER } ?: -1
            val insertIdx = if (superIdx >= 0) superIdx + 1 else 0
            onNewIntentMethod.addInstructions(
                insertIdx,
                """
                    invoke-static/range { p0 .. p1 }, $EXTENSION_HELPER->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V
                """
            )
        }

        val onPostResumeMethod = activityClass.methods.firstOrNull {
            it.name == "onPostResume" && it.parameterTypes.isEmpty()
        }
        if (onPostResumeMethod != null) {
            val superIdx = onPostResumeMethod.implementation?.instructions
                ?.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER } ?: -1
            val insertIdx = if (superIdx >= 0) superIdx + 1 else 0
            onPostResumeMethod.addInstructions(
                insertIdx,
                """
                    invoke-static/range { p0 .. p0 }, $EXTENSION_HELPER->onActivityPostResume(Landroid/app/Activity;)V
                """
            )
        }

        // 5. Rimuove il controllo licenza Google Play PairIP se presente
        PairipAttachBaseContextFingerprint.methodOrNull?.let { attachMethod ->
            val checkIdx = PairipAttachBaseContextFingerprint.instructionMatches.first().index
            attachMethod.removeInstruction(checkIdx)
        }
    }
}
