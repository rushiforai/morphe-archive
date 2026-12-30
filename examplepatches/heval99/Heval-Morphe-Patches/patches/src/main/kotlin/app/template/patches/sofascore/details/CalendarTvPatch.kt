package app.template.patches.sofascore.details

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.template.patches.flashscore.spoiler.classByToString
import app.template.patches.fotmob.models.fieldOfType
import app.template.patches.fotmob.models.modelSource
import app.template.patches.fotmob.models.toStringField
import app.template.patches.fotmob.models.writeFieldReader
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.sofascore.controls.SOFASCORE_CALENDAR_TV
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls

private const val TV_CHANNEL_DATA = "Lcom/sofascore/results/event/details/view/tv/model/TvChannelData;"
private const val TV_TYPE = "Lcom/sofascore/model/TvType;"

internal val CALENDAR_TV = HevalFeature(
    id = "sofascore.calendar_tv",
    name = "Add TV channels to calendar entries",
    description = "Adds up to three TV channels from the match page when you add a match to your calendar.",
    category = SofascoreControlsCategory.MATCH_PAGE,
    default = false,
    icon = "clock",
    keywords = "television broadcast where to watch",
)

/**
 * The match page's TV block takes its list here (26.12.14: f6p, a view that keeps this setter's name), on the first load
 * and after another country was chosen. Its one TvChannelData field names the match the list is for.
 */
internal object TvChannelsListFingerprint : Fingerprint(
    name = "setTvChannelsListData",
    returnType = "V",
    parameters = listOf("L"),
)

// 2026-12-27. CalendarTv keeps a line of names per match id when the block gets its list, and appends that line to the
// entry's description (the match's link) at the place "Add the stadium to calendar entries" uses too. No request is made:
// a match whose block was not filled keeps the app's own entry.
@Suppress("unused")
val calendarTvPatch = sofascoreControls.featurePatch(
    CALENDAR_TV,
    description = "Adds a switch that puts the match page's TV channels in calendar entries.",
    default = true,
) {
    val setter = TvChannelsListFingerprint.method
    val block = classDefBy(setter.definingClass).fieldOfType(TV_CHANNEL_DATA)
    val source = modelSource()
    val list = toStringField(classDefBy(setter.parameterTypes.single().toString()), ", tvChannels=", source)
    val name = toStringField(classByToString("TvChannelUiModel(id="), ", name=", source)
    if (name.type != "Ljava/lang/String;") throw PatchException("the TV channel's name is a ${name.type}")
    if (setter.implementation!!.registerCount < 3) throw PatchException("${setter.name} has no free register")
    val data = classDefBy(TV_CHANNEL_DATA)
    val match = toStringField(data, "TvChannelData(eventId=", source)
    if (match.type != "I") throw PatchException("the TV block's match id is a ${match.type}")
    // The match's id comes from this interface; Event itself does not declare it.
    requireGetters("Calendar TV channels", mapOf("Lcom/sofascore/model/mvvm/IRecent;" to listOf("getId")))
    if ("Lcom/sofascore/model/mvvm/IRecent;" !in classDefBy("Lcom/sofascore/model/mvvm/model/Event;").interfaces) throw PatchException("a match has no id")

    writeFieldReader(SOFASCORE_CALENDAR_TV, "matchId", match)
    writeFieldReader(SOFASCORE_CALENDAR_TV, "type", data.fieldOfType(TV_TYPE))
    writeFieldReader(SOFASCORE_CALENDAR_TV, "channels", list)
    writeFieldReader(SOFASCORE_CALENDAR_TV, "channelName", name)

    setter.addInstructionsChecked(
        0,
        """
            iget-object v0, p0, ${block.definingClass}->${block.name}:$TV_CHANNEL_DATA
            invoke-static { v0, p1 }, $SOFASCORE_CALENDAR_TV->remember(Ljava/lang/Object;Ljava/lang/Object;)V
        """.trimIndent(),
    )
    addCalendarStep("Calendar TV channels", "$SOFASCORE_CALENDAR_TV->addChannels")
}
