# Stop sign packs

No pack is bundled with the patch. Packs are either imported from a SQLite file or fetched
inside Waze for a named city or country.

## Make a pack for another country

1. Download a region extract from Geofabrik (`.osm.pbf`), for example a country from
   https://download.geofabrik.de/.
2. Build the SQLite pack:

   ```
   python tools/osm_stop_signs.py country-latest.osm.pbf country.db unused.java "2026-12-17" "Country"
   ```

   `country.db` is the file to copy to the phone. The generated `.java` file is unused by the
   bundle and can be ignored.

3. Copy `country.db` to the phone and open **Forsigh Patches > Alerts > Stop signs database**.
   Pick the file. The panel shows the imported region.

Inside Waze you can also use **Fetch stop signs for a city or country** and type a place name. That
queries the public Overpass API for `highway=stop` nodes, builds the same SQLite pack and keeps it
offline. The map path itself never uses the network.

## Schema

The importer accepts SQLite files with:

```sql
CREATE TABLE stop_signs (
  id INTEGER PRIMARY KEY,
  lat_e6 INTEGER NOT NULL,
  lon_e6 INTEGER NOT NULL
);
```

`lat_e6` and `lon_e6` are latitude and longitude multiplied by 1,000,000. The importer rejects
files without that table or with coordinates outside valid ranges, so a bad file cannot replace
the active pack. An optional `meta` table with `region` makes the panel label show the country name.

All data must come from OpenStreetMap under ODbL 1.0; keep the attribution in the app's credits.
