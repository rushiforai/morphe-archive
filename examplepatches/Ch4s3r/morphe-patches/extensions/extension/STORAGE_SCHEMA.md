# ÖBB reserved coach location: on-device storage

The extension keeps its data in one protobuf file in the ÖBB app's private storage:
`files/ch4s3r_reserved_coach_location.pb`.

The schema is `src/main/proto/coach_location_store.proto` (message `CoachLocationStore`).
Java classes are generated with protobuf-javalite. The file is written with `android.util.AtomicFile`.

## Contents

| Field | Content |
|-------|---------|
| `schema_version` | version of the stored data, see below |
| `calendars_by_ticket_id` | raw calendar-information JSON per ticket, with the time it was fetched |
| `plans_by_ride` | confirmed coach plan per reservation, keyed `<trainNumber>\|<yyyy-MM-dd>\|<coachNumber>` |
| `layouts_by_id` | coach layouts learned from seat maps, keyed by ÖBB layout id |
| `reservation_rides_by_ride` | reservation-system station codes of a ride (needed for Railjet seat maps), keyed like `plans_by_ride` |

Layouts are only learned from seat maps the app downloads for the user's own reservations. Nothing is bundled.

## Versions

- **1**: unversioned SharedPreferences `ch4s3r_reserved_coach_location` from earlier builds.
  Imported once into version 2 (`CoachLocationStoreMigrations.fromLegacyPreferences`), then deleted.
  Position-based `layout:RJ|<position>` and `door:` entries are dropped.
- **2**: first protobuf version.
- **3**: coach features gained luggage racks (`FEATURE_KIND_LUGGAGE`). Saved plans and layouts from version 2 are dropped so they are downloaded again with luggage racks (current).

## Changing the schema

Protobuf already copes with added fields (old files read them as defaults) and removed fields (never reuse a removed field number; mark it `reserved`).
For any change that needs existing data rewritten:

1. Raise `CoachLocationStoreMigrations.CURRENT_VERSION`.
2. Add the step for the previous version in `CoachLocationStoreMigrations.migrateOneVersion`.
3. Add a test in `CoachLocationStoreMigrationsTest` that feeds a store of the old version.
4. Document the version here.

Stores are migrated step by step when the extension first opens the file. A version without a migration step is rejected rather than guessed.
