package io.github.kvmy666.gboardplus.extension.settings

import android.app.Activity
import android.os.Bundle
import io.github.kvmy666.gboardplus.extension.GbpPrefs

/**
 * Every preference key this screen binds, grouped by the control type that owns it.
 *
 * The sets are derived from [SettingsSpec], so the screen cannot bind a key the spec does not
 * list or drop a key the spec does list. The pure `SettingsKeysTest` proves the 27/27 coverage.
 */
object SettingsKeys {
    /** Boolean keys written through [GbpPrefs.setBool]. */
    @JvmField
    val switches: Set<String> = SettingsSpec.rows
        .filter { it.control == SettingsControl.SWITCH }
        .mapTo(LinkedHashSet()) { it.key }

    /**
     * Numeric string keys written through [GbpPrefs.setString]: the steppers, the number field
     * and the two choices. The module stores all of them as decimal strings.
     */
    @JvmField
    val steppers: Set<String> = SettingsSpec.rows
        .filter { row ->
            row.default is String && (row.default as String).toDoubleOrNull() != null
        }
        .mapTo(LinkedHashSet()) { it.key }

    /** Free-text keys written through [GbpPrefs.setString] by an EditText row. */
    @JvmField
    val texts: Set<String> = SettingsSpec.rows
        .filter { it.control == SettingsControl.TEXT }
        .mapTo(LinkedHashSet()) { it.key }

    @JvmField
    val all: Set<String> = LinkedHashSet<String>(switches.size + steppers.size + texts.size).apply {
        addAll(switches)
        addAll(steppers)
        addAll(texts)
    }
}

/**
 * The Gboard+ preference screen for a full install, declared in the manifest by `P1SettingsPatch`.
 *
 * Gboard has no Compose and does not use AppCompat, so this is a plain platform Activity. The view
 * tree is built by [GbpSettingsView], the same builder [GbpSettingsHost] overlays inside Gboard's
 * own `SettingsActivity` in mount mode. The manifest patch declares
 * `@android:style/Theme.DeviceDefault.DayNight`
 * (`patches/.../shared/P1SettingsXml.kt`); the same theme is set here so the screen also renders
 * correctly when an Activity is built without that manifest (tests, previews).
 */
class GbpSettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(android.R.style.Theme_DeviceDefault_DayNight)
        super.onCreate(savedInstanceState)
        GbpPrefs.ensureDefaults(this)
        setContentView(GbpSettingsView.create(this))
    }
}
