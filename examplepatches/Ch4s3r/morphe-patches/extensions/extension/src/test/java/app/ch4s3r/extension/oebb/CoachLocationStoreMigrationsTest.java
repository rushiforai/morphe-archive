package app.ch4s3r.extension.oebb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import app.ch4s3r.extension.oebb.storage.CoachLocationStore;

import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

public class CoachLocationStoreMigrationsTest {
    private static final String LEGACY_PLAN = "{\"coach\":5,\"neighbour\":6,\"highXTowardsNeighbour\":true,"
            + "\"length\":928,\"width\":172,\"seats\":[[\"21\",300,16,17,17]],\"doors\":[248,680],\"reserved\":[\"21\"]}";

    @Test
    public void legacyPreferencesAreImportedIntoTheCurrentSchema() {
        Map<String, String> preferences = new LinkedHashMap<>();
        preferences.put("calendar:ticket-1", "{\"ridesWithReservations\":[]}");
        preferences.put("door:649|2026-12-05|5|21", "5;6;0.26");
        preferences.put("layout:RJ|3", "{\"coach\":33}");
        preferences.put("plan:649|2026-12-05|5|21", LEGACY_PLAN);

        CoachLocationStore store = CoachLocationStoreMigrations.fromLegacyPreferences(preferences);

        assertEquals(CoachLocationStoreMigrations.CURRENT_VERSION, store.getSchemaVersion());
        assertEquals("{\"ridesWithReservations\":[]}", store.getCalendarsByTicketIdOrThrow("ticket-1").getCalendarInformationJson());
        assertTrue(store.containsPlansByRide("649|2026-12-05|5"));
        assertEquals(2, store.getPlansByRideOrThrow("649|2026-12-05|5").getDoorPositionsCount());
        assertEquals(0, store.getLayoutsByIdCount());
    }

    @Test
    public void currentStoreIsLeftAlone() {
        CoachLocationStore current = CoachLocationStore.newBuilder().setSchemaVersion(CoachLocationStoreMigrations.CURRENT_VERSION).build();

        assertEquals(current, CoachLocationStoreMigrations.migrate(current));
    }

    @Test(expected = IllegalArgumentException.class)
    public void storeWithoutKnownMigrationIsRejectedInsteadOfGuessed() {
        CoachLocationStoreMigrations.migrate(CoachLocationStore.newBuilder().setSchemaVersion(1).build());
    }

    @Test
    public void version2DropsSavedPlansAndLayoutsSoTheyAreRelearnedWithLuggageRacks() {
        CoachPlan plan = CoachPlan.fromLegacyJson(LEGACY_PLAN);
        CoachLocationStore version2 = CoachLocationStore.newBuilder()
                .setSchemaVersion(2)
                .putCalendarsByTicketId("ticket-1", app.ch4s3r.extension.oebb.storage.CalendarEntry.newBuilder()
                        .setCalendarInformationJson("{}").build())
                .putPlansByRide("649|2026-12-05|5", plan.toEntry())
                .putLayoutsById("layout-1", app.ch4s3r.extension.oebb.storage.LayoutEntry.newBuilder().setPlan(plan.toEntry()).build())
                .build();

        CoachLocationStore migrated = CoachLocationStoreMigrations.migrate(version2);

        assertEquals(3, migrated.getSchemaVersion());
        assertEquals(0, migrated.getPlansByRideCount());
        assertEquals(0, migrated.getLayoutsByIdCount());
        assertTrue(migrated.containsCalendarsByTicketId("ticket-1"));
    }

    @Test
    public void storeSurvivesTheBinaryRoundTrip() throws Exception {
        Map<String, String> preferences = new LinkedHashMap<>();
        preferences.put("plan:649|2026-12-05|5", LEGACY_PLAN);
        CoachLocationStore store = CoachLocationStoreMigrations.fromLegacyPreferences(preferences);

        CoachLocationStore restored = CoachLocationStore.parseFrom(store.toByteArray());

        assertEquals(store, restored);
    }
}
