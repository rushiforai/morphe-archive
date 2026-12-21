package app.template.patches.strava.settings


import app.template.patches.shared.patchLog
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction51l
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import java.io.File
import org.w3c.dom.Element
import app.template.patches.strava.shared.COMPATIBILITY_STRAVA
import app.template.patches.strava.shared.*

// ─────────────────────────────────────────────────────────────────────────────
// Morphe Settings screen (P3, phase 1).
//
// Adds an "Morphe Settings" row at the top of Strava's Settings page and a new
// native-themed activity. Phase 1 settings:
//   - Theme mode (writes the app's own pref.appearance.value + applies it
//     globally via UiModeManager — the same call Strava's AppearanceActivity
//     flow ends in) — RUNTIME, verified on device.
//   - About / patch info.
//
// Accent color: BUILD-TIME option (stringOption below). Rationale: theme-attr
// colors (colorAccent/colorControlActivated/colorPrimary — switches, radios,
// progress bars) resolve through framework TypedArray, unreachable from
// app-dex hooks; and the morphe pipeline's ARSC encoder cannot register NEW
// resource entries (new overlay styles/colors abort the build), only modify
// existing ones. So the accent is applied by rewriting the existing #fc5200
// brand family in the resource table at patch time — full coverage (theme
// attrs, resource lookups, drawables). Runtime remap funnels were tried and
// removed: they only cover direct Context.getColor call sites, which the
// theme-attr majority bypasses. Share PNGs stay brand-colored either way
// (Compose scheme constants, see recon/share-image-colors.md).
//
// Version-churn notes (for the 487.x audit):
//   - SettingsFragment class name is stable (non-obfuscated).
//   - Accent rewrite matches by VALUE (#fc5200 substring, case-insensitive)
//     in res/values/colors.xml + res/values-night/colors.xml — name changes
//     don't matter; loud-fails if zero entries found.
//
// Kotlin top-level val init order: manifest sub-patch BEFORE the main patch.
// ─────────────────────────────────────────────────────────────────────────────

// Accent presets: label → internal value. Static presets rewrite the brand
// family hexes (base tables + v31 overlays so every consumer — including
// Compose screens that qualify other tables — picks them up). "Material You"

import app.template.patches.strava.shared.ACCENT_PRESETS
import app.template.patches.strava.shared.COMPATIBILITY_STRAVA

/**
 * The Morphe settings screen itself, plus the runtime toggles it drives.
 */
val extraSettingsPatch = bytecodePatch(
    name = "Morphe settings screen",
    description = "Adds a dedicated 'Morphe Settings' menu at the top of the app Settings " +
        "to toggle patch features on or off — theme mode switching, patch toggles and " +
        "patch info. Accent color is a build-time option.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STRAVA)

    dependsOn(extraSettingsResourcePatch)

    extendWith("extensions/extension.mpe")

    execute {
        // Local helper: in-place const-wide ARGB literal swap (shape-identical,
        // ART-safe). Returns the number of sites rewritten.
        fun swapBrandLiterals(replacements: Map<Long, Long>): Int {
            // Two-phase, heap-friendly scan. Phase 1 walks the RAW ClassDefs
            // (lazily-parsed dexlib2 objects, no per-class materialization)
            // and collects only the (class, method, index) sites that carry a
            // matching const-wide literal. Phase 2 converts just those
            // classes (a handful) to mutable and rewrites in place.
            //
            // The naive variant (mutableClassDefByOrNull for EVERY class)
            // materializes all ~80k classes of the 8-dex base - fine on a
            // 16 GB desktop, fatal on Morphe Manager's 1536 MB phone heap
            // (the observed on-device OOM).
            data class Site(
                val classType: String,
                val methodName: String,
                val methodParams: List<CharSequence>,
                val index: Int,
                val newValue: Long,
            )

            val sites = mutableListOf<Site>()
            classDefForEach { classDef ->
                for (method in classDef.methods) {
                    val impl = method.implementation ?: continue
                    impl.instructions.forEachIndexed { idx, instr ->
                        if (instr !is com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction) {
                            return@forEachIndexed
                        }
                        val newValue = replacements[instr.wideLiteral] ?: return@forEachIndexed
                        sites.add(
                            Site(
                                classDef.type,
                                method.name,
                                method.parameterTypes,
                                idx,
                                newValue,
                            ),
                        )
                    }
                }
            }
            if (sites.isEmpty()) {
                throw PatchException(
                    "Brand literal swap found no matching const-wide values — re-audit.",
                )
            }
            var literalSites = 0
            for (classType in sites.map { it.classType }.distinct()) {
                val mutable = mutableClassDefByOrNull(classType) ?: continue
                val mutableMethods: Map<Pair<String, List<CharSequence>>, app.morphe.patcher.util.proxy.mutableTypes.MutableMethod> =
                    mutable.methods.associateBy { it.name to it.parameterTypes }
                for (site in sites.filter { it.classType == classType }.asReversed()) {
                    val method = mutableMethods[site.methodName to site.methodParams] ?: continue
                    val impl = method.implementation ?: continue
                    val instr = impl.instructions.getOrNull(site.index)
                    if (instr !is BuilderInstruction51l) continue
                    impl.replaceInstruction(
                        site.index,
                        BuilderInstruction51l(
                            com.android.tools.smali.dexlib2.Opcode.CONST_WIDE,
                            instr.registerA,
                            site.newValue,
                        ),
                    )
                    literalSites++
                }
            }
            if (literalSites == 0) {
                throw PatchException(
                    "Brand literal swap matched sites but rewrote none — re-audit.",
                )
            }
            patchLog(
                "Brand literal swap: " +
                    sites.map { it.classType }.distinct().size + " classes, " +
                    literalSites + " sites (heap-friendly scan)",
            )
            return literalSites
        }

        // Share overlay unlock (build-time option; .locals 1 in isLocked
        // leaves no registers for a runtime prefs gate — see note #8).
        // SharingCarouselItem$Local.isLocked()Z drives the "locked" state
        // of the sticker/share overlay carousel; always-false = all client
        // rendered overlays (incl. the subscriber-locked ones) unlock.
        if (morpheUnlockShareOverlays) {
            Fingerprint(
                definingClass = "Lcom/strava/sharing/domain/models/SharingCarouselItem\$Local;",
                name = "isLocked",
                returnType = "Z",
                accessFlags = listOf(AccessFlags.PUBLIC),
            ).method.apply {
                clearBody()
                addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            }
            patchLog("Morphe settings: share overlay lock disabled (all designs unlocked)")
        }

        // SettingsFragment.onCreateView → rename + wrapper (header row above
        // the Compose list). See the header notes for why this is View-based.
        val fragmentType = "Lcom/strava/settings/view/settings/SettingsFragment;"
        val fragment = mutableClassDefBy(fragmentType)
        val original = fragment.methods.firstOrNull {
            it.name == "onCreateView" &&
                it.returnType == "Landroid/view/View;" &&
                it.parameters.size == 3 &&
                it.parameters[0].type == "Landroid/view/LayoutInflater;" &&
                it.parameters[1].type == "Landroid/view/ViewGroup;" &&
                it.parameters[2].type == "Landroid/os/Bundle;"
        } ?: throw PatchException(
            "SettingsFragment.onCreateView not found — Settings assembly changed, re-audit.",
        )

        val renamed = ImmutableMethod(
            fragmentType,
            "morpheOnCreateView",
            original.parameters,
            original.returnType,
            original.accessFlags,
            original.annotations,
            null,
            MutableMethodImplementation(original.implementation!!),
        ).toMutable()

        fragment.methods.remove(original)
        fragment.methods.add(renamed)

        val wrapper = ImmutableMethod(
            fragmentType,
            "onCreateView",
            original.parameters,
            original.returnType,
            original.accessFlags,
            null,
            null,
            MutableMethodImplementation(8),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    invoke-virtual {p0, p1, p2, p3}, $fragmentType->morpheOnCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;
                    move-result-object v0
                    invoke-static {v0}, Lapp/template/extension/extension/StravaExtraHelper;->wrapSettingsView(Landroid/view/View;)Landroid/view/View;
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )
        }
        fragment.methods.add(wrapper)

        patchLog("Morphe settings: SettingsFragment.onCreateView wrapped")

        // ── Brand literal swap (const-wide only — no new symbols) ──────────
        // The Compose colour-token classes (m0p light scheme, qac dark scheme,
        // mac/k0p palettes, do60, …) bake the brand orange into ARGB literals.
        // Resources can never reach them, so the scheme/scheme-derived chrome
        // (tab icon, streak flame, FABs, share-scheme colours) stayed orange.
        // Swapping the literal VALUE in place is byte-identical in shape
        // (const-wide → const-wide, same register) so there is nothing for
        // ART to resolve — unlike the helper-call approach that failed
        // (see SESSION-LOG P3). Only 3 literals are touched; every other
        // palette entry (whites, borders, data-viz series) is left alone.
        val chosenAccent = ACCENT_PRESETS.entries.firstOrNull { it.key == morpheAccentSelection }
        val chosenValue = chosenAccent?.value
        if (chosenValue == "MATERIAL_YOU") {
            // Neutral de-brand: the resource layer carries the wallpaper
            // palette, but the baked ARGB literals (tab icon, streak flame,
            // share overlays) can't be dynamic — swap them to a neutral
            // gray so nothing stays Strava orange in Material You mode.
            swapBrandLiterals(
                    mapOf(
                        0xFFFC5200L to 0xFF8E8E93L, // brand orange → neutral
                        0xFF973100L to 0xFF6D6D72L, // dark shade → neutral dark
                        0xFFC94100L to 0xFFAEAEB2L, // light shade → neutral light
                    ),
                )
        } else if (chosenValue != null) {
            fun lit(rgb: String): Long = 0xFF000000L or rgb.uppercase().toLong(16)

            fun shade(rgb: Long, factor: Double): Long {
                val r = (((rgb shr 16) and 0xFF) * factor).toInt().coerceIn(0, 255)
                val g = (((rgb shr 8) and 0xFF) * factor).toInt().coerceIn(0, 255)
                val b = ((rgb and 0xFF) * factor).toInt().coerceIn(0, 255)
                return 0xFF000000L or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()
            }

            val brand = lit(chosenValue)
            val sites = swapBrandLiterals(
                mapOf(
                    0xFFFC5200L to brand, // brand orange
                    0xFF973100L to shade(brand, 0.42), // extended_orange_o1
                    0xFFC94100L to shade(brand, 0.74), // extended_orange_o2
                ),
            )
            patchLog(
                "Morphe settings: accent = ${chosenAccent.key}, swapped $sites brand " +
                    "ARGB literals (0x${brand.toString(16)})",
            )
        }
    }
}

