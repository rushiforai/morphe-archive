package app.ch4s3r.extension.oebb;

import app.ch4s3r.extension.oebb.storage.CalendarEntry;
import app.ch4s3r.extension.oebb.storage.CoachLocationStore;

import java.util.Map;

public final class CoachLocationStoreMigrations {
    public static final int CURRENT_VERSION = 3;
    private static final int FIRST_PROTOBUF_VERSION = 2;
    public static final int LEGACY_PREFERENCES_VERSION = 1;
    private static final String LEGACY_CALENDAR_PREFIX = "calendar:";
    private static final String LEGACY_PLAN_PREFIX = "plan:";

    private CoachLocationStoreMigrations() {
    }

    public static CoachLocationStore migrate(CoachLocationStore store) {
        CoachLocationStore migrated = store;
        while (migrated.getSchemaVersion() < CURRENT_VERSION) {
            migrated = migrateOneVersion(migrated);
        }
        return migrated;
    }

    private static CoachLocationStore migrateOneVersion(CoachLocationStore store) {
        if (store.getSchemaVersion() == FIRST_PROTOBUF_VERSION) {
            return withoutPlansAndLayoutsMissingLuggageRacks(store);
        }
        throw new IllegalArgumentException("No migration from schema version " + store.getSchemaVersion());
    }

    private static CoachLocationStore withoutPlansAndLayoutsMissingLuggageRacks(CoachLocationStore store) {
        return store.toBuilder()
                .clearPlansByRide()
                .clearLayoutsById()
                .setSchemaVersion(FIRST_PROTOBUF_VERSION + 1)
                .build();
    }

    public static CoachLocationStore fromLegacyPreferences(Map<String, String> preferences) {
        CoachLocationStore.Builder store = CoachLocationStore.newBuilder().setSchemaVersion(CURRENT_VERSION);
        for (Map.Entry<String, String> preference : preferences.entrySet()) {
            String key = preference.getKey();
            if (key.startsWith(LEGACY_CALENDAR_PREFIX)) {
                store.putCalendarsByTicketId(key.substring(LEGACY_CALENDAR_PREFIX.length()),
                        CalendarEntry.newBuilder().setCalendarInformationJson(preference.getValue()).build());
            } else if (key.startsWith(LEGACY_PLAN_PREFIX)) {
                CoachPlan plan = CoachPlan.fromLegacyJson(preference.getValue());
                if (plan != null) {
                    store.putPlansByRide(rideKeyWithoutSeat(key.substring(LEGACY_PLAN_PREFIX.length())), plan.toEntry());
                }
            }
        }
        return store.build();
    }

    private static String rideKeyWithoutSeat(String legacyRideKey) {
        String[] parts = legacyRideKey.split("\\|");
        return parts.length > 3 ? parts[0] + "|" + parts[1] + "|" + parts[2] : legacyRideKey;
    }
}
