package app.template.patches.brave.ntp.tiles

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

// Kept: the NTP layout XML inflates it by name.
internal const val MOST_VISITED_TILES_LAYOUT = "Lorg/chromium/chrome/browser/suggestions/tile/MostVisitedTilesLayout;"
internal const val SHOW_BACKGROUND_IMAGE = "brave.new_tab_page.show_background_image"
private const val PREF_SERVICE = "Lorg/chromium/components/prefs/PrefService;"

// The NTP constructor (mf2.<init> in 1.101.67): reads the background image pref and, only when it is off, sets
// MostVisitedTilesLayout's grid flag (x in 1.101.67), which the layout's measure pass turns into a four-column
// GridLayout. With the flag unset the tiles stay in one horizontally scrolling row:
//   const-string "brave.new_tab_page.show_background_image"; PrefService.getBoolean(String)Z; move-result vP;
//   if-nez vP, :skip; ...findViewById / instance-of / check-cast...; const/4 vT, 0x1; iput-boolean vT, vL, flag:Z; :skip
internal object NtpTilesGridGateFingerprint : Fingerprint(
    strings = listOf(SHOW_BACKGROUND_IMAGE),
    filters = listOf(
        string(SHOW_BACKGROUND_IMAGE),
        methodCall(
            definingClass = PREF_SERVICE,
            parameters = listOf("Ljava/lang/String;"),
            returnType = "Z",
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
        fieldAccess(
            definingClass = MOST_VISITED_TILES_LAYOUT,
            type = "Z",
            opcode = Opcode.IPUT_BOOLEAN,
            location = MatchAfterWithin(12),
        ),
    ),
)
