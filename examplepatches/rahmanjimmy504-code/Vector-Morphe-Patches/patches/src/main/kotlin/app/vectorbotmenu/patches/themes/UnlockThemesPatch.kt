package app.vectorbotmenu.patches.themes

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.vectorbotmenu.patches.shared.Constants.COMPATIBILITY_VECTOR

private const val LEVEL_JS = "assets/www/level.js"

/**
 * Unlocks all heroes, trails, themes and colours.
 *
 * In Vector 3.2.0 everything cosmetic is gated inside the progress
 * factory bundled into `level.js`:
 *
 *  - "Full version" heroes (Shadow, Miki) and full-version-only trails
 *    (Default hero trails 1 and 2) are gated by the `fullVersion()`
 *    entitlement check (`te.has("full")`, server/localDebug sourced).
 *  - Owning a hero is decided by one predicate (`hasHero`): starter,
 *    owned list, full-version gift heroes, the all-heroes debug flag,
 *    legacy gifts, or the ad hero. The skins shop list is built from
 *    the same predicate, so locked heroes show as locked/unavailable.
 *  - Trail/VFX colours for a hero are decided by the VFX view: the
 *    "open" set is the saved open ids (plus full-only ids when the
 *    full version is held), and the trail list filters out full-only
 *    entries and — when the hero-trails feature flag is off — every
 *    trail except id 0. Selection (`selectVfx`) re-checks both gates.
 *  - Location themes (the outfit colour set the hero wears per world)
 *    can only be worn for locations whose `open` flag is set
 *    (visited/unlocked locations).
 *
 * This patch opens every gate at the source:
 *
 *  1. `fullVersion()` always returns true — Shadow/Miki stop being
 *     "full version" locked, full-only trails count as available,
 *     shop gift-hero filtering opens. (It also keeps the shipped
 *     double-coin multiplier for ad/double reasons; harmless.)
 *  2. The ownership predicate always returns true for roster heroes —
 *     every hero is owned, selectable and wearable.
 *  3. The VFX view's open set becomes every trail id in the hero's
 *     list, and the trail list filter stops dropping full-only and
 *     feature-flagged entries — all colours are shown and equippable.
 *  4. The location-wear check always passes — every location theme
 *     can be worn from the start.
 *
 * Trail shard prices and case economies are untouched (with the
 * Unlimited currencies patch, cases are free anyway); this patch only
 * removes the locks. Hunter skins are level-defined models, not
 * purchases, so there is nothing to unlock there.
 *
 * Every replacement is anchor-checked: the anchor must occur exactly
 * once in the 3.2.0 bundle, otherwise the patch throws instead of
 * half-patching the game.
 */
@Suppress("unused")
val unlockThemesPatch = patch(
    name = "Unlock all heroes, trails, themes & colours",
    description = "Unlocks everything cosmetic: the full-version heroes Shadow and Miki, every hero owned and " +
        "selectable, all trail/VFX colours for every hero shown and equippable, and every location theme " +
        "wearable from the start. Prices and drop tables stay as shipped; only the locks are removed.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VECTOR)

    execute {
        fun replaceOnce(source: String, anchor: String, replacement: String, what: String): String {
            val first = source.indexOf(anchor)
            if (first < 0) {
                throw PatchException(
                    "Vector unlock themes patch: anchor for $what not found. " +
                        "This patch is verified against Vector 3.2.0; the game file layout has changed."
                )
            }
            if (source.indexOf(anchor, first + 1) >= 0) {
                throw PatchException(
                    "Vector unlock themes patch: anchor for $what is not unique. " +
                        "This patch is verified against Vector 3.2.0."
                )
            }
            return source.substring(0, first) + replacement + source.substring(first + anchor.length)
        }

        // copy=true (the default) extracts the existing file from the APK
        // before we read it (see VectorBotMenuPatch for why copy=false
        // would fail here under on-request decoding).
        val levelFile = resourceFile(LEVEL_JS)
        if (!levelFile.exists()) {
            throw PatchException(
                "Vector unlock themes patch: $LEVEL_JS not found in the input APK. " +
                    "Apply this patch to the Vector 3.2.0 .apks bundle (base.apk), not a split APK."
            )
        }
        var level = levelFile.readText()

        // 1. Full version always held (Shadow/Miki + full-only trails).
        level = replaceOnce(
            level,
            "we=()=>Re.has(\"full\")",
            "we=()=>!0",
            "fullVersion() always true"
        )
        // 2. Ownership predicate: every roster hero is owned.
        //    (\u0024 escapes avoid Kotlin string-template interpretation.)
        level = replaceOnce(
            level,
            "\u0024e=B=>B===m||X.heroes.includes(B)||we()&&ze(B)||k&&C.includes(B)||Ue(\u0060hero:\u0024{B}\u0060)||B===O&&X.adHero.done",
            "\u0024e=()=>!0",
            "hasHero ownership always true"
        )
        // 3a. VFX view: every trail id is open.
        level = replaceOnce(
            level,
            "He=new Set([0,...(fe.open||[]).filter(ht=>ie.some(lt=>lt.id===ht)&&!qe(B,ht))]);if(we())for(let ht of ie)qe(B,ht.id)&&He.add(ht.id);",
            "He=new Set([0,...ie.map(ht=>ht.id)]);",
            "all trails open in VFX view"
        )
        // 3b. Trail list: stop filtering full-only / feature-flagged entries.
        level = replaceOnce(
            level,
            "filter(ie=>(l||ie?.id===0)&&(Pe()||!qe(B,ie?.id)))",
            "filter(ie=>!0)",
            "trail list filter removed"
        )
        // 4. Location themes: every location wearable.
        level = replaceOnce(
            level,
            "_e=B=>ee().some(ie=>ie.id===B&&ie.open)",
            "_e=()=>!0",
            "location wear always allowed"
        )
        levelFile.writeText(level)
    }
}
