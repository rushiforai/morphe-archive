/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.navigation

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.shared.resource.androidManifest
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

private const val KEY_BACK = "Lapp/mix/extension/syncforreddit/navigation/KeyBack;"
private const val GATE = "Lapp/mix/extension/syncforreddit/navigation/KeyBack\$Gate;"
private const val STRING = "Ljava/lang/String;"
private const val DRAWER_LAYOUT = "Landroidx/drawerlayout/widget/DrawerLayout;"
private const val SYNC_DRAWER = "Lcom/laurencedawson/reddit_sync/ui/views/drawer/SyncDrawerLayout;"
private const val EDIT_FRAGMENT = "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/EditFragment;"
private const val EDITOR_VIEW = "Lcom/laurencedawson/reddit_sync/ui/views/editor/EditorView;"
private const val RUNNABLE = "Ljava/lang/Runnable;"

private val predictiveBackManifestPatch = patch {
    compatibleWith(COMPATIBILITY_SYNC)
    execute {
        androidManifest {
            (getElementsByTagName("application").item(0) as Element)
                .setAttribute("android:enableOnBackInvokedCallback", "true")
        }
    }
}

@Suppress("unused")
val predictiveBackPatch = patch(
    name = "Enable predictive back gesture",
    description = "Use Android's predictive back navigation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(predictiveBackManifestPatch, sharedExtensionPatch)

    execute {
        listOf(WebViewBackFingerprint, MainBackFingerprint, CasualBackFingerprint).forEach { fingerprint ->
            val activity = mutableClassDefBy(fingerprint.classDef.type)
            val parent = activity.superclass
            // define replaces a same-named method, which would drop Sync's own.
            check(activity.methods.none {
                it.name in listOf("onResume", "onPause", "onBackPressed") && it.parameterTypes.isEmpty()
            })
            activity.define("onResume", emptyList(), "V", """
                invoke-super {p0}, $parent->onResume()V
                invoke-static {p0}, $KEY_BACK->install(Landroid/app/Activity;)V
                return-void
            """.trimIndent())
            activity.define("onPause", emptyList(), "V", """
                invoke-static {p0}, $KEY_BACK->uninstall(Landroid/app/Activity;)V
                invoke-super {p0}, $parent->onPause()V
                return-void
            """.trimIndent())
            activity.define("onBackPressed", emptyList(), "V", """
                const/4 v0, 0x4
                const/4 v1, 0x1
                new-instance v2, Landroid/view/KeyEvent;
                invoke-direct {v2, v1, v0}, Landroid/view/KeyEvent;-><init>(II)V
                invoke-virtual {p0, v0, v2}, ${activity.type}->onKeyUp(ILandroid/view/KeyEvent;)Z
                return-void
            """.trimIndent())
        }

        // A gesture dismisses the reply dialog without reaching its draft-checking close action.
        mutableClassDefBy(EDIT_FRAGMENT).apply {
            val draftClose = methods.single { method ->
                method.returnType == "V" && method.parameterTypes.isEmpty() && method.instructions.any {
                    it.getReference<MethodReference>()?.let { ref ->
                        ref.definingClass == EDITOR_VIEW && ref.returnType == "Z" &&
                            ref.parameterTypes.map(Any::toString) == listOf("Z")
                    } == true
                }
            }
            interfaces.add(RUNNABLE)
            define("run", emptyList(), "V", """
                invoke-direct {p0}, $EDIT_FRAGMENT->${draftClose.name}()V
                return-void
            """.trimIndent())
            methods.single { method ->
                method.returnType == "V" && method.parameterTypes.map(Any::toString) ==
                    listOf("Landroid/view/View;", "Landroid/os/Bundle;")
            }.addInstruction(0, "invoke-static {p1, p0}, $KEY_BACK->attachView(Landroid/view/View;$RUNNABLE)V")
        }

        // Back there only closes an open drawer or panel; otherwise it leaves the screen.
        CasualBackFingerprint.method.apply {
            val drawerOpen = instructions.mapNotNull { it.getReference<MethodReference>() }.single {
                it.definingClass == definingClass && it.returnType == "Z" && it.parameterTypes.isEmpty()
            }
            val activity = mutableClassDefBy(definingClass)
            activity.interfaces.add(GATE)
            activity.define("handlesBack", emptyList(), "Z", """
                invoke-virtual {p0}, $drawerOpen
                move-result v0
                return v0
            """.trimIndent())
        }

        // A drawer counts as open while it slides, so back during its animation closes it.
        val drawerChecks = mutableClassDefBy(SYNC_DRAWER).methods.filter { method ->
            method.parameterTypes.isEmpty() && method.returnType == "Z" && method.instructions.any {
                it.getReference<MethodReference>()?.let { ref ->
                    ref.definingClass == DRAWER_LAYOUT && ref.name == "isDrawerOpen"
                } == true
            }
        }.also { check(it.size == 2) }
        drawerChecks.forEach { method ->
            val open = method.instructions.indexOfFirst {
                it.getReference<MethodReference>()?.name == "isDrawerOpen"
            }
            val (layout, gravity) = (method.getInstruction<FiveRegisterInstruction>(open)).let {
                it.registerC to it.registerD
            }
            method.replaceInstruction(open, "invoke-virtual {v$layout, v$gravity}, $DRAWER_LAYOUT->isDrawerVisible(I)Z")
        }

        MainBackFingerprint.method.apply {
            val main = definingClass
            val methods = instructions.mapNotNull { it.getReference<MethodReference>() }
            val fields = instructions.mapNotNull { it.getReference<FieldReference>() }
            // In handler order: an open drawer or panel, then a tab that returns to the feeds tab.
            val (drawerOpen, otherTab) = methods.filter {
                it.definingClass == main && it.returnType == "Z" && it.parameterTypes.isEmpty()
            }.also { check(it.size == 2) }
            val defaultFeed = methods.single {
                it.definingClass == main && it.returnType == STRING && it.parameterTypes.isEmpty()
            }
            val shownFeed = methods.single {
                it.returnType == STRING && it.parameterTypes.map(Any::toString) == listOf("Landroid/content/Context;")
            }
            val settings = methods.first { it.returnType.endsWith("\$Settings;") }
            fun setting(name: String) = fields.first { it.definingClass == settings.returnType && it.name == name }
            fun view(name: String) = fields.first { it.definingClass == main && it.name == name }
            val prompted = fields.filter { it.definingClass == main && it.type == "Z" }.distinct().single()

            // Mirrors the handler's branches without acting on them: true when back stays in the app.
            val activity = mutableClassDefBy(main)
            activity.interfaces.add(GATE)
            activity.define("handlesBack", emptyList(), "Z", """
                invoke-virtual {p0}, $drawerOpen
                move-result v0
                if-nez v0, :handles
                invoke-virtual {p0}, $otherTab
                move-result v0
                if-nez v0, :handles
                invoke-static {}, $settings
                move-result-object v1
                iget-boolean v0, v1, ${setting("postsHome")}
                if-eqz v0, :drawer
                invoke-direct {p0}, $defaultFeed
                move-result-object v0
                invoke-static {p0}, $shownFeed
                move-result-object v2
                invoke-static {v0, v2}, Lorg/apache/commons/lang3/StringUtils;->equalsIgnoreCase(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z
                move-result v0
                if-eqz v0, :handles
                :drawer
                iget-object v0, p0, ${view("drawer")}
                if-nez v0, :drawer_back
                iget-object v0, p0, ${view("panel")}
                if-eqz v0, :exit
                :drawer_back
                iget-boolean v0, v1, ${setting("drawerBack")}
                if-eqz v0, :exit
                iget-boolean v0, v1, ${setting("useDrawer")}
                if-nez v0, :handles
                :exit
                iget-boolean v0, v1, ${setting("exitConfirmation")}
                if-eqz v0, :leaves
                iget-boolean v0, p0, $prompted
                if-nez v0, :leaves
                :handles
                const/4 v0, 0x1
                return v0
                :leaves
                const/4 v0, 0x0
                return v0
            """.trimIndent())

            // The exit prompt and its reset change the gate without redrawing the screen.
            val prompt = instructions.indexOfFirst {
                it.getReference<StringReference>()?.string == EXIT_PROMPT
            }
            val reset = instructions.withIndex().first { (index, instruction) ->
                index > prompt && instruction.getReference<MethodReference>()?.let {
                    it.definingClass == "Landroid/view/View;" && it.name == "postDelayed"
                } == true
            }.index
            addInstruction(reset + 1, "invoke-static {p0}, $KEY_BACK->refresh(Landroid/app/Activity;)V")
            val resetType = instructions.subList(prompt, reset).mapNotNull {
                if (it.opcode == Opcode.NEW_INSTANCE) it.getReference<TypeReference>()?.type else null
            }.single()
            mutableClassDefBy(resetType).methods.single { it.name == "run" }.apply {
                val owner = getInstruction<TwoRegisterInstruction>(
                    instructions.indexOfFirst { it.getReference<FieldReference>()?.type == main },
                )
                addInstruction(
                    instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID },
                    "invoke-static {v${owner.registerA}}, $KEY_BACK->refresh(Landroid/app/Activity;)V",
                )
            }
        }
    }
}
