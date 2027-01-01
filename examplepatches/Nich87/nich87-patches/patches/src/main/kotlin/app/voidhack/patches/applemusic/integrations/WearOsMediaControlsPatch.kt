package app.voidhack.patches.applemusic.integrations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.voidhack.patches.applemusic.auto.QueueSeek
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicResourcePatch
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Document
import org.w3c.dom.Element

@Suppress("unused")
val wearOsMediaControlsPatch = appleMusicResourcePatch(
    name = "Fix Wear OS media controls",
    description = "Lets watch companion apps with notification access control playback and select upcoming songs.",
) {
    category("Integrations & System")

    compatibleWith(appleMusicCompatibility)

    dependsOn(bytecodePatch {
        execute {
            val select = QueueSeek.method
            val seek = mutableClassDefBy(select.definingClass).methods.single {
                it.name == "seekTo" && it.parameterTypes == listOf("I", "J") && it.returnType == "V"
            }
            val end = seek.instructions.single()
            check(end.opcode == Opcode.RETURN_VOID) { "Expected an empty indexed seek in ${seek.definingClass}" }

            // Media3 controllers can select a row via seekTo(index, positionMs). Apple Music
            // publishes the current song at row zero and resolves upcoming rows by queue ID.
            seek.addInstructionsWithLabels(
                0,
                """
                    if-lez p1, :done
                    invoke-virtual {p0, p1}, $select
                """,
                ExternalLabel("done", end),
            )
        }
    })

    execute {
        document("AndroidManifest.xml").use { it.addWatchControllerQueries() }
    }
}

internal fun Document.addWatchControllerQueries() {
    val queries = documentElement.getElementsByTagName("queries").item(0) as? Element
        ?: createElement("queries").also { documentElement.appendChild(it) }
    val actions = queries.getElementsByTagName("action")
    val existing = (0 until actions.length).map { (actions.item(it) as Element).getAttribute("android:name") }

    // Media3 looks up the caller's package before checking notification access.
    // Some companions export only the companion service and keep their listener private.
    val services = listOf(
        "android.service.notification.NotificationListenerService",
        "android.companion.CompanionDeviceService",
    )
    for (service in services) {
        if (service in existing) continue
        val intent = createElement("intent")
        intent.appendChild(createElement("action").apply { setAttribute("android:name", service) })
        queries.appendChild(intent)
    }
}
