package patapon888.morphe.patches.fruitninja.events

import app.morphe.patcher.patch.resourcePatch
import patapon888.morphe.patches.fruitninja.FRUIT_NINJA_CLASSIC
import patapon888.morphe.patches.fruitninja.native.LibraryEdit
import patapon888.morphe.patches.fruitninja.native.arm64OnlyPatch
import patapon888.morphe.patches.fruitninja.native.patchGameLibrary

// LiveOpsEventManager.DEBUG_SetEventScore, a debug cheat never called in the release game.
// Its first 312 bytes hold the code below; event_loop.s next to this file is its source.
private const val DEBUG_SET_EVENT_SCORE = 0x1E9FEC8L
private const val ORIGINAL =
    "ff8302d1 fd7b04a9 fc6f05a9 fa6706a9 f85f07a9 f65708a9 f44f09a9 151f0190 " +
    "a8de7839 f303012a f40300aa 88040037 600501d0 000447f9 e865f297 600501d0 " +
    "00cc41f9 e565f297 600501d0 004047f9 e265f297 600501d0 004447f9 df65f297 " +
    "600501d0 004847f9 dc65f297 600501d0 001c47f9 d965f297 600501d0 005047f9 " +
    "d665f297 600501d0 005847f9 d365f297 600501d0 006047f9 d065f297 600501d0 " +
    "007447f9 cd65f297 60050190 00cc40f9 ca65f297 28008052 a8de3839 ff7f02a9 " +
    "ff1b00f9 88c24339 48130034 e0031faa ecfcf797 001400b4 680501d0 081d47f9 " +
    "010140f9 f6430994 601300b4 817e40f9 e2031faa f50300aa 2e39f897 1f00136b " +
    "80110054 817e40f9 f803002a e00315aa e203132a e3031faa 6439f897 1f03136b " +
    "cd000054 817e40f9 e00315aa e203132a e3031faa 223af897"

private const val EVENT_LOOP =
    "c0035fd6 fd7bbfa9 fd030091 f236fb97 690501d0 292947f9 290140f9 090700b4 " +
    "e9060037 295d40f9 a90600b4 290140f9 690600b4 291540f9 290600b4 291940f9 " +
    "e90500b4 2a0940f9 2b1980b9 8a0500b4 7f0100f1 4d050054 4a810091 ec7b40b2 " +
    "ed8361b2 0e0080d2 4f796ef8 ef0000b4 f02180b9 f12580b9 1f020ceb 0cb28c9a " +
    "3f020deb 2dc28d9a ce050091 df010beb cbfeff54 1f000deb 2d030054 b0010ccb " +
    "1f0200f1 cd020054 115087d2 3101a0f2 1002118b 100600d1 100ad19a 107e119b " +
    "0f000ccb ef09d09a ef7d109b 0e0080d2 51796ef8 f10000b4 2c2240b9 8c010f0b " +
    "2c2200b9 2c2640b9 8c010f0b 2c2600b9 ce050091 df010beb cbfeff54 fd7bc1a8 " +
    "c0035fd6 fd7bbea9 fd030091 e00b01a9 e10302aa e2031faa 7e39f897 400000b4 " +
    "1f0c00f9 e00b41a9 e1031f2a e3031faa fd7bc2a8 e238f817"

@Suppress("unused")
val loopEventsPatch = resourcePatch(
    name = "Loop events",
    description = "Events keep coming offline: once the event calendar the app came with is over, " +
        "it starts again from the first event, and each event starts with its points and rewards reset. " +
        "Only the arm64-v8a library is kept."
) {
    compatibleWith(FRUIT_NINJA_CLASSIC)

    dependsOn(arm64OnlyPatch)

    execute {
        patchGameLibrary(
            listOf(
                LibraryEdit(DEBUG_SET_EVENT_SCORE, ORIGINAL, EVENT_LOOP),
                // Every LiveOpsCalendarManager time check reads the time through now_looped (0x1E9FECC)
                // instead of ConvertDateTimeToEpochTimestamp: the same epoch seconds, but once they are past
                // the end of the calendar the APK ships with, every event listing is first moved forward by
                // whole loops of it (its span rounded up to whole weeks).
                LibraryEdit(0x1E96CB8, "795bfb97", "85240094"), // GetActiveEvent
                LibraryEdit(0x1E973EC, "ac59fb97", "b8220094"), // GetEventProgress
                LibraryEdit(0x1E974A8, "7d59fb97", "89220094"), // GetEventProgressSeconds
                LibraryEdit(0x1E97898, "8158fb97", "8d210094"), // GetSecondsToEventEnd
                LibraryEdit(0x1E96AA0, "ff5bfb97", "0b250094"), // IsEventWithinActiveTime
                LibraryEdit(0x1E96B68, "cd5bfb97", "d9240094"), // IsEventWithinComingSoonTime
                LibraryEdit(0x1E9681C, "a05cfb97", "ac250094"), // UpdateTimersDataSource
                LibraryEdit(0x1E95960, "4f60fb97", "5b290094"), // UpdateTimersDataSources
                // LiveOpsEventManager, when an event starts: bl SetEventId -> bl start_event (0x1E9FFCC),
                // which clears the event's saved points and claimed rewards first.
                LibraryEdit(0x1C34728, "17e70194", "29ae0994"),
            )
        )
    }
}
