package app.ch4s3r.extension.oebb;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.AtomicFile;
import android.util.Log;

import app.ch4s3r.extension.oebb.storage.CalendarEntry;
import app.ch4s3r.extension.oebb.storage.CoachLocationStore;
import app.ch4s3r.extension.oebb.storage.CoachPlanEntry;
import app.ch4s3r.extension.oebb.storage.LayoutEntry;
import app.ch4s3r.extension.oebb.storage.ReservationRideEntry;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CoachLocationStorage {
    private static final String LOG_TAG = "ReservedCoachLocation";
    private static final String STORE_FILE_NAME = "ch4s3r_reserved_coach_location.pb";
    private static final String LEGACY_PREFERENCES_NAME = "ch4s3r_reserved_coach_location";

    private static CoachLocationStorage instance;

    private final AtomicFile storeFile;
    private CoachLocationStore store;

    private CoachLocationStorage(Context context) {
        storeFile = new AtomicFile(new File(context.getFilesDir(), STORE_FILE_NAME));
        store = load(context);
    }

    public static synchronized CoachLocationStorage of(Context context) {
        if (instance == null) {
            instance = new CoachLocationStorage(context.getApplicationContext());
        }
        return instance;
    }

    public synchronized String calendarJson(String ticketId) {
        CalendarEntry entry = store.getCalendarsByTicketIdMap().get(ticketId);
        return entry == null ? null : entry.getCalendarInformationJson();
    }

    public synchronized void saveCalendarJson(String ticketId, String calendarJson) {
        update(store.toBuilder().putCalendarsByTicketId(ticketId, CalendarEntry.newBuilder()
                .setCalendarInformationJson(calendarJson)
                .setFetchedAtEpochMillis(System.currentTimeMillis())
                .build()).build());
    }

    public synchronized CoachPlan plan(String rideKey) {
        CoachPlanEntry entry = store.getPlansByRideMap().get(rideKey);
        return entry == null ? null : CoachPlan.fromEntry(entry);
    }

    public synchronized void savePlan(String rideKey, CoachPlan plan) {
        update(store.toBuilder().putPlansByRide(rideKey, plan.toEntry()).build());
    }

    public synchronized ReservationRide reservationRide(String rideKey) {
        ReservationRideEntry entry = store.getReservationRidesByRideMap().get(rideKey);
        return entry == null ? null : ReservationRide.fromEntry(entry);
    }

    public synchronized void saveReservationRide(String rideKey, ReservationRide ride) {
        update(store.toBuilder().putReservationRidesByRide(rideKey, ride.toEntry()).build());
    }

    public synchronized List<StoredLayout> layouts() {
        List<StoredLayout> layouts = new ArrayList<>();
        for (LayoutEntry entry : store.getLayoutsByIdMap().values()) {
            layouts.add(StoredLayout.fromEntry(entry));
        }
        return layouts;
    }

    public synchronized boolean hasLayoutsLearnedFrom(String trainAndDate) {
        for (LayoutEntry entry : store.getLayoutsByIdMap().values()) {
            if (entry.getLearnedFrom().equals(trainAndDate)) {
                return true;
            }
        }
        return false;
    }

    public synchronized void saveLayouts(List<StoredLayout> layouts) {
        CoachLocationStore.Builder updated = store.toBuilder();
        for (StoredLayout layout : layouts) {
            updated.putLayoutsById(layout.layoutId, layout.toEntry());
        }
        update(updated.build());
    }

    private void update(CoachLocationStore updatedStore) {
        store = updatedStore;
        FileOutputStream output = null;
        try {
            output = storeFile.startWrite();
            store.writeTo(output);
            storeFile.finishWrite(output);
        } catch (Exception error) {
            if (output != null) {
                storeFile.failWrite(output);
            }
            Log.w(LOG_TAG, "Could not save the coach location store", error);
        }
    }

    private CoachLocationStore load(Context context) {
        try (FileInputStream input = storeFile.openRead()) {
            CoachLocationStore loaded = CoachLocationStore.parseFrom(input);
            CoachLocationStore migrated = CoachLocationStoreMigrations.migrate(loaded);
            if (migrated != loaded) {
                store = migrated;
                update(migrated);
            }
            return migrated;
        } catch (FileNotFoundException noStoreYet) {
            return importLegacyPreferences(context);
        } catch (Exception unreadable) {
            Log.w(LOG_TAG, "Coach location store unreadable, starting empty", unreadable);
            return emptyStore();
        }
    }

    private CoachLocationStore importLegacyPreferences(Context context) {
        SharedPreferences legacy = context.getSharedPreferences(LEGACY_PREFERENCES_NAME, Context.MODE_PRIVATE);
        Map<String, String> legacyEntries = new LinkedHashMap<>();
        for (Map.Entry<String, ?> entry : legacy.getAll().entrySet()) {
            if (entry.getValue() instanceof String) {
                legacyEntries.put(entry.getKey(), (String) entry.getValue());
            }
        }
        CoachLocationStore imported = legacyEntries.isEmpty()
                ? emptyStore()
                : CoachLocationStoreMigrations.fromLegacyPreferences(legacyEntries);
        update(imported);
        if (!legacyEntries.isEmpty()) {
            legacy.edit().clear().commit();
            context.deleteSharedPreferences(LEGACY_PREFERENCES_NAME);
        }
        return imported;
    }

    private static CoachLocationStore emptyStore() {
        return CoachLocationStore.newBuilder().setSchemaVersion(CoachLocationStoreMigrations.CURRENT_VERSION).build();
    }
}
