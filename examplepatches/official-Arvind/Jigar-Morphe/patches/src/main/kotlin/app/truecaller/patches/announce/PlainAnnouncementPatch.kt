/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.truecaller.patches.announce

import app.jigar.patches.universal.addMenuFlag
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.truecaller.patches.shared.Constants.COMPATIBILITY_TRUECALLER
import org.w3c.dom.Element

/** The sentence Announce caller ID speaks when a call rings: "Incoming call from %1$s identified by True caller". */
private const val ANNOUNCEMENT = "incoming_call_announcement_prefix"

/**
 * "Incoming call from %1$s" in each language Truecaller ships, keyed by the values directory's qualifier ("" is the
 * default table). Each one is Truecaller's own sentence with the Truecaller part taken out.
 */
private val plain = mapOf(
    "" to "Incoming call from %1\$s",
    "en" to "Incoming call from %1\$s",
    "en-rUS" to "Incoming call from %1\$s",
    "en-rGB" to "Incoming call from %1\$s",
    "am" to "ከ%1\$s ገቢ ጥሪ",
    "ar" to "مكالمة واردة من %1\$s",
    "bg" to "Входящо обаждане от %1\$s",
    "bn" to "%1\$s থেকে আসা ইনকামিং কল",
    "cs" to "Příchozí hovor od %1\$s",
    "da" to "Indgående opkald fra %1\$s",
    "de" to "Eingehender Anruf von %1\$s",
    "el" to "Εισερχόμενη κλήση από %1\$s",
    "es" to "Llamada entrante de %1\$s",
    "es-rMX" to "Llamada entrante de %1\$s",
    "fa" to "تماس ورودی از %1\$s",
    "fi" to "Saapuva puhelu: %1\$s",
    "fr" to "Appel entrant de %1\$s",
    "gu" to "%1\$s તરફથી ઇનકમિંગ કૉલ",
    "hi" to "%1\$s से इनकमिंग कॉल",
    "hr" to "Dolazni poziv od %1\$s",
    "hu" to "Beérkező hívás: %1\$s",
    "in" to "Panggilan masuk dari %1\$s",
    "it" to "Chiamata in arrivo da %1\$s",
    "iw" to "שיחה נכנסת מ-%1\$s",
    "ja" to "%1\$sからの着信",
    "kn" to "%1\$s ನಿಂದ ಒಳಬರುವ ಕರೆ",
    "ko" to "%1\$s에서 걸려온 전화",
    "ml" to "%1\$s-ൽ നിന്നുള്ള ഇൻകമിംഗ് കോൾ",
    "mr" to "%1\$s कडून इनकमिंग कॉल",
    "ms" to "Panggilan masuk daripada %1\$s",
    "nb" to "Innkommende anrop fra %1\$s",
    "ne" to "%1\$s बाट आउने कल",
    "nl" to "Inkomende oproep van %1\$s",
    "om" to "Bilbila dhufu %1\$s irraa",
    "pa" to "%1\$s ਤੋਂ ਆਉਣ ਵਾਲੀ ਕਾਲ",
    "pl" to "Połączenie przychodzące od %1\$s",
    "pt" to "Chamada recebida de %1\$s",
    "ro" to "Apel primit de la %1\$s",
    "ru" to "Входящий вызов от %1\$s",
    "sv" to "Inkommande samtal från %1\$s",
    "sw" to "Simu inayoingia kutoka kwa %1\$s",
    "ta" to "%1\$s இடமிருந்து அழைப்பு",
    "te" to "%1\$s నుండి ఇన్‌కమింగ్ కాల్",
    "th" to "สายโทรเข้าจาก %1\$s",
    "tl" to "Papasok na tawag mula kay %1\$s",
    "tr" to "%1\$s adlı kişiden gelen arama",
    "uk" to "Вхідний дзвінок від %1\$s",
    "ur" to "%1\$s سے آنے والی کال",
    "vi" to "Cuộc gọi đến từ %1\$s",
    "zh-rCN" to "来自%1\$s的来电",
    "zh-rTW" to "%1\$s 來電",
)

/**
 * Plain caller announcement.
 *
 * Announce caller ID reads one sentence aloud for every ringing call, and that sentence ends with "identified by
 * True caller". The sentence is rewritten to just "Incoming call from <name>" in every language that has a version
 * here. A language added by a later Truecaller release keeps the app's own sentence until it is listed.
 */
@Suppress("unused")
val plainAnnouncementPatch = resourcePatch(
    name = "Plain caller announcement (Truecaller)",
    description = "Announce caller ID says \"Incoming call from <name>\" without \"identified by Truecaller\".",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)
    dependsOn(menuPatch)

    execute {
        document("AndroidManifest.xml").use { it.addMenuFlag("app.jigar.menu.plainannounce") }

        // Truecaller ships its values only as a compiled table, so each values directory is opened through
        // document(), which decodes it from resources.arsc. A directory without a table is skipped.
        val valueDirectories = get("res").listFiles { file -> file.isDirectory && file.name.startsWith("values") }
            ?: throw PatchException("Truecaller: res directory missing")

        var found = 0
        var rewritten = 0
        for (directory in valueDirectories) {
            val qualifier = directory.name.removePrefix("values").removePrefix("-")
            try {
                document("res/${directory.name}/strings.xml").use { document ->
                    val strings = document.getElementsByTagName("string")
                    for (index in 0 until strings.length) {
                        val string = strings.item(index) as? Element ?: continue
                        if (string.getAttribute("name") != ANNOUNCEMENT) continue
                        found++
                        // Only a sentence that still takes the caller's name is replaced, so a reworded string
                        // in a later release never loses the name.
                        val replacement = plain[qualifier] ?: continue
                        if ("%1\$s" !in string.textContent) continue
                        string.textContent = replacement
                        rewritten++
                    }
                }
            } catch (_: Exception) {
                // No values table for this configuration.
            }
        }
        if (found == 0) throw PatchException("Truecaller: $ANNOUNCEMENT not found in ${valueDirectories.size} tables")
        if (rewritten == 0) throw PatchException("Truecaller: $ANNOUNCEMENT found $found times, none rewritten")
    }
}
