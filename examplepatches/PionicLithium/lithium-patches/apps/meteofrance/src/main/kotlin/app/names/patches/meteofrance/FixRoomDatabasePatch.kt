package app.names.patches.meteofrance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

// Room checks for an empty schema before creating tables. Keep its original
// cursor handling and validation of pre-packaged databases.
private object RoomEmptySchemaFingerprint : Fingerprint(
    definingClass = "Ls65;",
    name = "d",
    returnType = "V",
    parameters = listOf("Lfa5;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lfr/meteo/api/common/repositories/marine/ZN/ZGlAA;",
            name = "GHRIODPJtmBg",
            type = "Ljava/lang/String;",
        ),
    ),
)

private object WorkNameTableFingerprint : Fingerprint(
    definingClass = "Lnw6;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lfa5;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lfr/meteo/usecase/ephemeris/Tn/HRNWygdQnKqj;",
            name = "NmebOgPKmNdYTh",
            type = "Ljava/lang/String;",
        ),
    ),
)

private object WorkSpecGenerationFingerprint : Fingerprint(
    definingClass = "Lss6;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lio/didomi/iabtcf/decoder/utils/function/zY/JkuauYVHNt;",
            name = "cyeDcNwzsjE",
            type = "Ljava/lang/String;",
        ),
    ),
)

@Suppress("unused")
val fixMeteoFranceRoomDatabasePatch = patch(
    name = "Fix Météo-France Room database creation",
    description = "Restores the Room empty-schema query and missing WorkManager schema strings.",
    default = true,
) {
    compatibleWith(meteoFranceCompatibility)

    execute {
        restoreStartupString(
            "Lss6;",
            "Lfr/meteo/screens/crowdsourcing/pictureDetail/QxI/kKlL;->uPblRDUH",
            "requires_battery_not_low",
        )
        restoreStartupString(
            "Lss6;",
            "Lcom/google/android/gms/common/logging/xyZ/dbKgcs;->HENJ",
            "run_attempt_count",
        )
        restoreStartupString(
            "Lss6;",
            "Lorg/koin/core/module/oXoW/oZaYgIOpj;->eULujCEElCPCU",
            "requires_storage_not_low",
        )
        restoreStartupString(
            "Lr06;",
            "Lcom/google/android/gms/common/stats/hm/epPYLWPkFhgr;->FCKfuNQ",
            "work_spec_id",
        )
        restoreStartupString(
            "Lkf;",
            "Lfr/meteo/screens/crowdsourcing/pictureDetail/QxI/kKlL;->jFwSeQigaTKIw",
            "trace_tag",
        )
        restoreStartupString(
            "Llx6;",
            "Lio/didomi/iabtcf/decoder/utils/function/zY/JkuauYVHNt;->OCjbfavZqoc",
            "stop_reason",
        )
        // WorkSpec column between period_count and next_schedule_time_override.
        restoreStringReads(WorkSpecGenerationFingerprint, "generation")
        restoreStringReads(RoomEmptySchemaFingerprint, "SELECT count(*) FROM sqlite_master WHERE name != 'android_metadata'")
        restoreStringReads(
            WorkNameTableFingerprint,
            "CREATE TABLE IF NOT EXISTS `WorkName` (`name` TEXT NOT NULL, `work_spec_id` TEXT NOT NULL, " +
                "PRIMARY KEY(`name`, `work_spec_id`), FOREIGN KEY(`work_spec_id`) REFERENCES `WorkSpec`(`id`) " +
                "ON UPDATE CASCADE ON DELETE CASCADE)",
        )
    }
}
