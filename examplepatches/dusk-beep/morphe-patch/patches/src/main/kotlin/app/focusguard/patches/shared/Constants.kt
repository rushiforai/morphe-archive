package app.focusguard.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
  /**
   * Firefox for Android (`org.mozilla.firefox`).
   *
   * The patches contain no Firefox-version-specific logic: every code address, register number and
   * parameter position is derived at patch time from the methods the fingerprints match. The
   * fingerprints tolerate R8 class, method and field renaming, which Firefox 162 introduced for
   * mozilla-components, by anchoring on the GeckoView APIs Firefox must keep readable. If a future
   * Firefox changes something the patches cannot verify, they fail with a
   * [app.morphe.patcher.patch.PatchException] instead of guessing.
   *
   * `version = null` advertises the patches for every Firefox version as experimental, because no
   * version other than 160.0 has been verified. 160.0 is the version the patches were developed and
   * audited against. 162.0 is the first version whose release build obfuscates mozilla-components
   * with R8; the patches were made obfuscation-tolerant for it, but it stays experimental until its
   * runtime behaviour has been validated on a device.
   */
  val FIREFOX_COMPATIBILITY =
      Compatibility(
          name = "Firefox",
          packageName = "org.mozilla.firefox",
          // Firefox for Android is distributed as a regular APK file.
          apkFileType = ApkFileType.APK,
          // Firefox brand orange, used for the app icon in Morphe Manager.
          appIconColor = 0xFF7139,
          targets =
              listOf(
                  // Any version. Experimental, because only 160.0 is verified.
                  AppTarget(version = null, isExperimental = true),
                  // Version confirmed working.
                  AppTarget(version = "160.0"),
                  // First version with R8-obfuscated mozilla-components. The patches were made
                  // obfuscation-tolerant for it, but it has not been audited on a device like
                  // 160.0.
                  AppTarget(version = "162.0", isExperimental = true),
              ),
      )
}
