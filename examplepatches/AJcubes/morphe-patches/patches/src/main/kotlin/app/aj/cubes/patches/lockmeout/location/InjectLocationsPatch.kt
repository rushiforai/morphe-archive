package app.aj.cubes.patches.lockmeout.location

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.smali.ExternalLabel
import app.aj.cubes.patches.shared.Constants.LOCKMEOUT_COMPATIBILITY

@Suppress("unused")
val injectLocationsPatch = bytecodePatch(
    name = "Inject Location Presets",
    description = "Adds preset lat/lng/radius locations into saved location lists for repatch-based setup  (always up to date with latest version!)",
    default = false,
) {
    compatibleWith(LOCKMEOUT_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    val presetsOption by stringOption(
        key = "locationPresets",
        title = "Location presets",
        description = "Format: name:lat|lng|rad;name:lat|lng|rad",
        default = "",
    )

    execute {
        val raw = presetsOption?.trim().orEmpty()
        if (raw.isEmpty()) return@execute

        validatePresetsSyntax(raw)
        val escapedRaw = escapeSmaliString(raw)

        val method = ChooseLocationsOnCreateDialogFingerprint.method
        val freeRegs = method.getFreeRegisterProvider(0, 2)
        val ctxReg = freeRegs.getFreeRegister4Bit()
        val presetsReg = freeRegs.getFreeRegister4Bit()

        // p0 = `this` (ChooseLocationsDialog), p1 = `bundle`
        method.addInstructionsWithLabels(
            0,
            """
            invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->l()Landroidx/fragment/app/j;
            move-result-object v$ctxReg
            if-eqz v$ctxReg, :skip_presets
            const-string v$presetsReg, "$escapedRaw"
            invoke-static {v$ctxReg, v$presetsReg}, Lapp/aj/cubes/extension/lockmeout/LocationPresetHelper;->applyPresets(Landroid/content/Context;Ljava/lang/String;)V
            """,
            ExternalLabel("skip_presets", method.getInstruction(0)),
        )
    }
}

private fun escapeSmaliString(value: String): String =
    value.replace("\\", "\\\\").replace("\"", "\\\"")

private fun validatePresetsSyntax(raw: String) {
    for (entry in raw.split(";")) {
        val trimmed = entry.trim()
        if (trimmed.isEmpty()) continue

        val colonIndex = trimmed.indexOf(':')
        require(colonIndex > 0) { "Invalid preset format '$trimmed' (expected name:lat|lng|rad)" }

        val name = trimmed.substring(0, colonIndex).trim()
        val coordsPart = trimmed.substring(colonIndex + 1).trim()
        require(name.isNotEmpty() && coordsPart.isNotEmpty()) { "Missing name or coordinates in '$trimmed'" }

        val parts = coordsPart.split("|")
        require(parts.size == 3) { "Expected lat|lng|rad in '$coordsPart'" }

        val lat = parts[0].trim().toDouble()
        val lng = parts[1].trim().toDouble()
        val radius = parts[2].trim().toFloat()

        require(lat in -90.0..90.0) { "Latitude out of range: $lat" }
        require(lng in -180.0..180.0) { "Longitude out of range: $lng" }
        require(radius > 0f) { "Radius must be > 0: $radius" }
    }
}
