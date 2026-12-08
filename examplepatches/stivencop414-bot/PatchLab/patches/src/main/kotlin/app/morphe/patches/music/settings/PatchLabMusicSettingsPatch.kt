package app.morphe.patches.music.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val MUSIC_ACTIVITY_DESCRIPTOR =
    "Lcom/google/android/apps/youtube/music/activities/MusicActivity;"
private const val SETTINGS_ACTIVITY_DESCRIPTOR =
    "Lcom/google/android/apps/youtube/music/settings/SettingsCompatActivity;"
private const val PREFERENCE_DESCRIPTOR = "Landroidx/preference/Preference;"
private const val SETTINGS_HEADERS_XML = "res/xml/settings_headers.xml"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val APP_NS = "http://schemas.android.com/apk/res-auto"

internal object MusicActivityOnCreateInitFingerprint : Fingerprint(
    definingClass = MUSIC_ACTIVITY_DESCRIPTOR,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object MusicSettingsOnCreateInitFingerprint : Fingerprint(
    definingClass = SETTINGS_ACTIVITY_DESCRIPTOR,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object PreferenceDependencyKeyFieldFingerprint : Fingerprint(
    definingClass = PREFERENCE_DESCRIPTOR,
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("Dependency \"", "\" not found for preference \""),
)

internal object PreferenceTreeClickFingerprint : Fingerprint(
    name = "onPreferenceTreeClick",
    returnType = "Z",
    parameters = listOf(PREFERENCE_DESCRIPTOR),
    filters = listOf(string("onPreferenceStartFragment is not implemented", StringComparisonType.CONTAINS)),
)

@Suppress("unused")
val patchLabMusicSettingsPatch = patch(
    name = "PatchLab Music settings",
    description = "Adds an in-app PatchLab Music settings menu inside YouTube Music Settings to control " +
        "RAM/cache optimization, startup/battery tuning, privacy, network/QUIC, ad UI hiding, audio, and AI DJ bridge.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.youtubeMusic())
    extendWith(::patchLabMusicSettingsDex)

    execute {
        // 1. Initialize PatchLabMusicPrefs safely in onCreate after super.onCreate(Bundle).
        listOf(
            MusicActivityOnCreateInitFingerprint,
            MusicSettingsOnCreateInitFingerprint,
        ).forEach { fp ->
            fp.method.apply {
                val superIdx = indexOfFirstInstructionOrThrow {
                    (opcode == Opcode.INVOKE_SUPER || opcode == Opcode.INVOKE_SUPER_RANGE) &&
                        getReference<MethodReference>()?.name == "onCreate"
                }
                addInstructions(
                    superIdx + 1,
                    "invoke-static/range { p0 .. p0 }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->init(Landroid/content/Context;)V",
                )
            }
        }

        // 2. Resolve obfuscated Preference.key (String) and Preference.context (Context) fields dynamically.
        val prefClass = PreferenceDependencyKeyFieldFingerprint.classDef
        val prefKeyField = PreferenceDependencyKeyFieldFingerprint.method.let { m ->
            val strIdx = m.indexOfFirstStringInstructionOrThrow("\" not found for preference \"")
            m.instructions.drop(strIdx + 1).firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.IGET_OBJECT) {
                    insn.getReference<FieldReference>()?.takeIf {
                        it.definingClass == PREFERENCE_DESCRIPTOR && it.type == "Ljava/lang/String;"
                    }
                } else {
                    null
                }
            } ?: throw PatchException("Could not resolve Preference key field on $PREFERENCE_DESCRIPTOR")
        }
        val prefContextField = prefClass.instanceFields.firstOrNull {
            it.type == "Landroid/content/Context;"
        } ?: throw PatchException("Could not resolve Context field on $PREFERENCE_DESCRIPTOR")

        // 3. Intercept clicks on `patchlab_music_settings` in PreferenceFragmentCompat.onPreferenceTreeClick.
        val treeClick = PreferenceTreeClickFingerprint.method
        treeClick.requireLocalRegisters(2)
        treeClick.addInstructionsWithLabels(
            0,
            """
                if-eqz p1, :patchlab_music_continue
                iget-object v0, p1, $PREFERENCE_DESCRIPTOR->${prefKeyField.name}:Ljava/lang/String;
                const-string v1, "patchlab_music_settings"
                invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :patchlab_music_continue
                iget-object v0, p1, $PREFERENCE_DESCRIPTOR->${prefContextField.name}:Landroid/content/Context;
                if-eqz v0, :patchlab_music_continue
                invoke-static/range { v0 .. v0 }, $PATCHLAB_MUSIC_MENU_DESCRIPTOR->show(Landroid/content/Context;)V
                const/4 v0, 0x1
                return v0
                :patchlab_music_continue
                nop
            """.trimIndent(),
        )

        // 4. Insert ONE unified "PatchLab" entry at the top of YouTube Music's settings_headers.xml
        //    and remove any standalone AI DJ duplicate or Paid Memberships / Premium upgrade entry.
        document(SETTINGS_HEADERS_XML).use { xml ->
            val root = xml.documentElement
            val toRemove = mutableListOf<Element>()
            for (i in 0 until root.childNodes.length) {
                val node = root.childNodes.item(i) as? Element ?: continue
                val key = node.getAttributeNS(ANDROID_NS, "key").ifEmpty { node.getAttribute("android:key") }
                val lowerKey = key.lowercase()
                if (key == "patchlab_ai_dj_settings" || key == "patchlab_music_settings"
                    || lowerKey.contains("unlimited") || lowerKey.contains("paid_membership")
                    || lowerKey.contains("premium") || lowerKey.contains("upgrade")
                    || lowerKey.contains("music_pass") || lowerKey.contains("subscription")
                ) {
                    toRemove.add(node)
                }
            }
            toRemove.forEach { root.removeChild(it) }

            val pref = xml.createElement("Preference")
            pref.setAttributeNS(ANDROID_NS, "android:persistent", "false")
            pref.setAttributeNS(ANDROID_NS, "android:title", "PatchLab")
            pref.setAttributeNS(ANDROID_NS, "android:summary", "AI DJ, sin anuncios, sin Premium y ajustes")
            pref.setAttributeNS(ANDROID_NS, "android:key", "patchlab_music_settings")
            pref.setAttributeNS(APP_NS, "app:allowDividerAbove", "false")
            pref.setAttributeNS(APP_NS, "app:allowDividerBelow", "true")

            val firstElem = (0 until root.childNodes.length)
                .map { root.childNodes.item(it) }
                .firstOrNull { it is Element }
            if (firstElem != null) {
                root.insertBefore(pref, firstElem)
            } else {
                root.appendChild(pref)
            }
        }
    }
}
