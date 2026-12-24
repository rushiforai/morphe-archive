package app.morphe.extension.mapsautomotive.patches;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Maps' battery-on-arrival forecast and the guided drives measured against it (data only), for the BYD battery
 * dialog, the report and the drive records.
 * <p>
 * {@link #parse} reads the VehicleEnergyForecast bytes Maps' forecast sender serializes (proto3, energy_forecast.proto
 * of BYD's DiCarServer): per stop the arrival energy, the distance and time from the previous stop (from the car for
 * the first) and the charging info, the distance to empty and the forecast quality. The deprecated next-stop fields
 * and the data authorizations are skipped like unknown fields, by wire type; malformed bytes throw
 * IllegalArgumentException. {@link Tracker} pairs the forecasts with the battery readings into guided trips: Maps'
 * arrival energy at the first forecast against the battery on arrival, one trip across added stops, re-routes and
 * guidance started again on the way, with the route preview before it.
 * <p>
 * Plain Java without Android APIs, so the JVM probe runs this code. Never sends a forecast anywhere (not to the car,
 * not to Maps' energy provider), does no I/O and logs nothing: the caller logs {@link Tracker#drainNotes} and stores
 * {@link Tracker#save}.
 */
final class BydForecast {
    /** No arrival energy (a valid one may be negative: the stop is out of reach). */
    static final int NO_ENERGY = Integer.MIN_VALUE;
    static final int QUALITY_UNKNOWN = 0, QUALITY_LIVE = 1, QUALITY_NO_TRAFFIC = 2;
    static final String OPEN = "open", ARRIVED = "arrived", ENDED = "ended", CHANGED = "changed", NO_FORECAST = "no_forecast",
            RESTARTED = "restarted";
    /** Guided drives kept besides the open one. */
    static final int KEEP = 20;
    // Protobuf wire types.
    private static final int VARINT = 0, FIXED64 = 1, LENGTH_DELIMITED = 2, START_GROUP = 3, END_GROUP = 4, FIXED32 = 5;
    // VehicleEnergyForecast; skipped: 1 energy_at_next_stop and 4 next_charging_stop (deprecated), 6 data_authorizations.
    private static final int TO_EMPTY = 2, QUALITY = 3, STOP_DETAILS = 5;
    // StopDetails.
    private static final int ARRIVAL_ENERGY = 1, CHARGING_INFO = 2;
    // EnergyAtDistance (3 is reserved); int32, a negative value is a ten-byte varint.
    private static final int DISTANCE = 1, ENERGY = 2, TIME = 4;
    // ChargingStationInfo.
    private static final int MIN_DEPARTURE = 1, MAX_POWER = 2, CHARGE_TIME = 3;
    private static final int MAX_GROUP_DEPTH = 32;

    private BydForecast() { }

    /** One stop; distance and time from the previous stop (from the car for the first). */
    static final class Stop {
        int distanceM, arrivalWh, timeS;
        /** expected_arrival_energy was present; arrivalWh may be negative (out of reach). */
        boolean hasArrival;
        int minDepartureWh, chargePowerW, chargeTimeS;
        /** charging_info was present: Maps expects a charge at this stop. */
        boolean charging;
    }

    static final class Forecast {
        /** {@link #QUALITY_UNKNOWN}, {@link #QUALITY_LIVE} (with live traffic) or {@link #QUALITY_NO_TRAFFIC}. */
        int quality;
        List<Stop> stops = new ArrayList<>();
        /** distance_to_empty's distance, -1: not given (Maps gives it only when the trip would empty the battery). */
        int toEmptyDistanceM = -1;

        /** No stop with an arrival energy: Maps sends this when guidance ends. */
        boolean isEmpty() {
            for (Stop stop : stops) {
                if (stop.hasArrival) return false;
            }
            return true;
        }

        /** To the last stop, summed over the stops. */
        int totalDistanceM() {
            long sum = 0;
            for (Stop stop : stops) sum += stop.distanceM;
            return clamp(sum);
        }

        int totalTimeS() {
            long sum = 0;
            for (Stop stop : stops) sum += stop.timeS;
            return clamp(sum);
        }

        /** The arrival energy at the last stop, {@link #NO_ENERGY} if it has none or there is no stop. */
        int finalArrivalWh() {
            if (stops.isEmpty()) return NO_ENERGY;
            Stop last = stops.get(stops.size() - 1);
            return last.hasArrival ? last.arrivalWh : NO_ENERGY;
        }

        /** Stops with charging_info, the last included (Maps gives it there when the destination is a charger it knows). */
        int chargeStops() {
            int count = 0;
            for (Stop stop : stops) {
                if (stop.charging) count++;
            }
            return count;
        }

        /** Stops before the last with charging_info: a charge Maps counts before the destination. */
        int chargeStopsOnTheWay() {
            int count = 0;
            for (int i = 0; i < stops.size() - 1; i++) {
                if (stops.get(i).charging) count++;
            }
            return count;
        }

        /**
         * For a log line: "stops=2 arrive_wh=20100 km=102.3 min=85 quality=live charge_stops=0", and with a charging stop
         * " charging=" {@link #chargingText}.
         */
        String describe() {
            String charging = chargingText();
            return String.format(Locale.ROOT, "stops=%d arrive_wh=%s km=%.1f min=%d quality=%s charge_stops=%d",
                    stops.size(), energyText(finalArrivalWh()), totalDistanceM() / 1000.0, Math.round(totalTimeS() / 60.0),
                    qualityName(quality), chargeStops()) + (charging.isEmpty() ? "" : " charging=" + charging);
        }

        /**
         * The stops with charging_info as Maps gives them, "2:16900>45000Wh@120000W/2580s,…": the stop's number, the
         * expected arrival energy ("?" without one), the minimum departure energy, the charger's rated power and the
         * estimated charging time; "" without such a stop. They show how Maps' server times a charge on the model's curves.
         */
        String chargingText() {
            StringBuilder text = new StringBuilder();
            for (int i = 0; i < stops.size(); i++) {
                Stop stop = stops.get(i);
                if (!stop.charging) continue;
                if (text.length() > 0) text.append(',');
                text.append(i + 1).append(':').append(stop.hasArrival ? Integer.toString(stop.arrivalWh) : "?").append('>')
                        .append(stop.minDepartureWh).append("Wh@").append(stop.chargePowerW).append("W/")
                        .append(stop.chargeTimeS).append('s');
            }
            return text.toString();
        }

        /**
         * Whether the charging plan differs from {@code logged}'s, the last forecast logged (null: none yet): another stop
         * count, other stops with charging_info, another charger power, or a minimum departure
         * {@link BydForecast#PLAN_DEPARTURE_STEP_WH} or more from the logged one. The arrival and the time move on the way and do not
         * count, nor does a departure that wavers by less. A new plan is logged.
         */
        boolean chargingPlanChanged(Forecast logged) {
            if (logged == null || stops.size() != logged.stops.size()) return true;
            for (int i = 0; i < stops.size(); i++) {
                Stop stop = stops.get(i), before = logged.stops.get(i);
                if (stop.charging != before.charging) return true;
                if (stop.charging && (stop.chargePowerW != before.chargePowerW
                        || Math.abs((long) stop.minDepartureWh - before.minDepartureWh) >= PLAN_DEPARTURE_STEP_WH)) return true;
            }
            return false;
        }
    }

    /** A minimum departure energy that moves less than this (Wh) from the logged one is the same charging plan. */
    static final int PLAN_DEPARTURE_STEP_WH = 1000;

    /** Parses VehicleEnergyForecast bytes; throws IllegalArgumentException on malformed input. */
    static Forecast parse(byte[] proto) {
        if (proto == null) throw new IllegalArgumentException("no forecast bytes");
        Forecast forecast = new Forecast();
        Stop toEmpty = null;
        Reader reader = new Reader(proto, 0, proto.length);
        while (reader.next()) {
            if (reader.is(QUALITY, VARINT)) {
                forecast.quality = (int) reader.varint;
            } else if (reader.is(STOP_DETAILS, LENGTH_DELIMITED)) {
                forecast.stops.add(stop(reader.message()));
            } else if (reader.is(TO_EMPTY, LENGTH_DELIMITED)) {
                // A singular message given twice merges, as protobuf does.
                if (toEmpty == null) toEmpty = new Stop();
                energy(reader.message(), toEmpty);
                forecast.toEmptyDistanceM = Math.max(0, toEmpty.distanceM);
            }
        }
        return forecast;
    }

    private static Stop stop(Reader message) {
        Stop stop = new Stop();
        while (message.next()) {
            if (message.is(ARRIVAL_ENERGY, LENGTH_DELIMITED)) {
                energy(message.message(), stop);
                stop.hasArrival = true;
            } else if (message.is(CHARGING_INFO, LENGTH_DELIMITED)) {
                Reader info = message.message();
                while (info.next()) {
                    if (info.is(MIN_DEPARTURE, VARINT)) stop.minDepartureWh = (int) info.varint;
                    else if (info.is(MAX_POWER, VARINT)) stop.chargePowerW = (int) info.varint;
                    else if (info.is(CHARGE_TIME, VARINT)) stop.chargeTimeS = (int) info.varint;
                }
                stop.charging = true;
            }
        }
        return stop;
    }

    private static void energy(Reader message, Stop into) {
        while (message.next()) {
            // int32: the low 32 bits, also of a sign-extended ten-byte varint.
            if (message.is(DISTANCE, VARINT)) into.distanceM = (int) message.varint;
            else if (message.is(ENERGY, VARINT)) into.arrivalWh = (int) message.varint;
            else if (message.is(TIME, VARINT)) into.timeS = (int) message.varint;
        }
    }

    /**
     * The forecast line of the drive records:
     * "F,&lt;wall&gt;,&lt;batteryWh&gt;,&lt;quality&gt;,&lt;stops&gt;,&lt;finalArrivalWh&gt;,&lt;totalDistanceM&gt;,&lt;totalTimeS&gt;,&lt;toEmptyM&gt;,&lt;chargeStops&gt;",
     * an empty field where a value is unknown (battery below 0, no arrival energy, no distance to empty). The stops with
     * charging_info, a charger as the destination included (older lines end at the distance to empty).
     */
    static String eventLine(long wall, Forecast f, int batteryWh) {
        StringBuilder line = new StringBuilder("F,").append(wall).append(',');
        if (batteryWh >= 0) line.append(batteryWh);
        if (f == null) return line.append(",,,,,,,").toString();
        int arrival = f.finalArrivalWh();
        line.append(',').append(f.quality).append(',').append(f.stops.size()).append(',');
        if (arrival != NO_ENERGY) line.append(arrival);
        line.append(',').append(f.totalDistanceM()).append(',').append(f.totalTimeS()).append(',');
        if (f.toEmptyDistanceM >= 0) line.append(f.toEmptyDistanceM);
        line.append(',').append(f.chargeStops());
        return line.toString();
    }

    static String qualityName(int quality) {
        switch (quality) {
            case QUALITY_UNKNOWN: return "unknown";
            case QUALITY_LIVE: return "live";
            case QUALITY_NO_TRAFFIC: return "no_traffic";
            default: return Integer.toString(quality);
        }
    }

    // Guided drives.

    // The three points of a drive that can wait for the next sample.
    private static final int START = 0, LAST = 1, END = 2;
    private static final long NO_TIME = Long.MIN_VALUE;

    /**
     * One guided trip: Maps' forecast at its start against the battery on arrival. Unknown: -1 (Wh, capacity,
     * odometer), NaN (SOC), {@link #NO_ENERGY} (arrival energies). The odometer is in 0.1 km.
     */
    static final class Guided {
        long startWall;
        int startBatteryWh = -1;
        double startSoc = Double.NaN;
        int capacityWh = -1, startMileage01km = -1;
        // The first forecast: to the last stop.
        int firstArrivalWh = NO_ENERGY, firstDistanceM, firstTimeS, firstStops, firstQuality;
        // The last non-empty forecast: what was left then, and the battery and odometer then.
        int lastArrivalWh = NO_ENERGY, lastDistanceM, lastTimeS, lastStops;
        /** The whole percent Maps showed for the first and the last arrival (BydDisplayCurve.shown); -1 if unknown. */
        int firstShownPercent = -1, lastShownPercent = -1;
        /**
         * The first forecast at least {@link Tracker#TWO_MIN_MS} after the start: its time (0: none yet), Maps' arrival and
         * the percent shown (-1 if unknown). A long route's start factor goes out after the first forecast
         * (BydCalibration's speed relation) and Maps re-prices within a minute, so the first figure alone would hide it.
         */
        long twoMinWall;
        int twoMinArrivalWh = NO_ENERGY, twoMinShownPercent = -1;
        long lastForecastWall;
        int lastForecastBatteryWh = -1;
        double lastForecastSoc = Double.NaN;
        int lastForecastMileage01km = -1;
        /** Non-empty forecasts in this drive, the first included. */
        int updates;
        int minArrivalWh = NO_ENERGY, maxArrivalWh = NO_ENERGY;
        long endWall;
        int endBatteryWh = -1;
        double endSoc = Double.NaN;
        int endMileage01km = -1;
        /**
         * {@link #OPEN}, {@link #ARRIVED}, {@link #ENDED}, {@link #CHANGED}, {@link #NO_FORECAST} or {@link #RESTARTED}; a
         * paused trip has the reason it ends with if guidance does not continue.
         */
        String endReason = OPEN;
        /**
         * The last route preview within 30 min before the trip, to the same place (Maps' forecasts while the car stood,
         * then guidance closed): its time (0: none), Maps' arrival, the percent shown, the battery then and the distance.
         */
        long previewWall;
        int previewArrivalWh = NO_ENERGY, previewShownPercent = -1, previewBatteryWh = -1, previewDistanceM;
        /** The most stops a forecast of the trip had; how often guidance started again within it. */
        int maxStops, resumes;
        /**
         * The battery rose by a charge while the car stood during the trip; a forecast of the trip had a charging stop
         * before the last stop (Maps' arrival then counts a charge on the way; a charger as the destination does not).
         */
        boolean charged, chargeStop;
        /** Guidance stopped short of the destination then (wall ms); the trip may still continue. 0: not paused. */
        long pausedWall;
        // Not saved: a charge while paused.
        private boolean chargedSincePause;
        // Not saved: a charge seen where the trip started, before the car moved (guidance set while still plugged in): the
        // trip starts again at each forecast until the car moves; and a charge there since its last start, so a car that
        // left before the next forecast starts again at that forecast.
        private boolean chargingAtStart, restartDue;
        // Not saved, never cleared: a charge was seen where the trip (or this re-route piece) started, for join().
        private boolean chargedAtStart;
        // Not saved: per point (START, LAST, END) the elapsed time it waits for the next sample from (NO_TIME: it does
        // not wait), and whether it still needs the battery or the odometer.
        private final long[] fillFrom = {NO_TIME, NO_TIME, NO_TIME};
        private final boolean[] fillWh = new boolean[3], fillKm = new boolean[3];
        private boolean announced;

        /**
         * endBatteryWh − firstArrivalWh: positive, arrived with more than Maps said. {@link #NO_ENERGY} if unknown, or
         * the trip had a charge or a charging stop.
         */
        int errorWh() {
            return endBatteryWh < 0 || firstArrivalWh == NO_ENERGY || charged || chargeStop ? NO_ENERGY
                    : endBatteryWh - firstArrivalWh;
        }

        /** Stops Maps added on the way beyond the destination, at most. */
        int waypoints() {
            return Math.max(0, maxStops - 1);
        }

        /** Driven, from the odometer; NaN if unknown. */
        double km() {
            return startMileage01km < 0 || endMileage01km < startMileage01km ? Double.NaN : (endMileage01km - startMileage01km) / 10.0;
        }

        /** A value still waits for the next sample. */
        boolean waiting() {
            for (long from : fillFrom) {
                if (from != NO_TIME) return true;
            }
            return false;
        }

        /** For a log line or the report, semicolon-separated key=value. */
        String describe() {
            StringBuilder text = new StringBuilder("reason=").append(endReason)
                    .append(";start_wall=").append(startWall)
                    .append(";start_wh=").append(whText(startBatteryWh))
                    .append(";start_soc=").append(socText(startSoc))
                    .append(";capacity_wh=").append(whText(capacityWh))
                    .append(";first_arrival_wh=").append(energyText(firstArrivalWh))
                    .append(";first_shown=").append(percentText(firstShownPercent))
                    .append(";first_km=").append(kmText(firstDistanceM))
                    .append(";first_min=").append(Math.round(firstTimeS / 60.0))
                    .append(";two_min_s=").append(twoMinWall == 0 ? "none" : Long.toString((twoMinWall - startWall) / 1000))
                    .append(";two_min_arrival_wh=").append(energyText(twoMinArrivalWh))
                    .append(";two_min_shown=").append(percentText(twoMinShownPercent))
                    .append(";stops=").append(firstStops)
                    .append(";quality=").append(qualityName(firstQuality))
                    .append(";updates=").append(updates)
                    .append(";min_arrival_wh=").append(energyText(minArrivalWh))
                    .append(";max_arrival_wh=").append(energyText(maxArrivalWh))
                    .append(";last_arrival_wh=").append(energyText(lastArrivalWh))
                    .append(";last_shown=").append(percentText(lastShownPercent))
                    .append(";last_km=").append(kmText(lastDistanceM))
                    .append(";last_min=").append(Math.round(lastTimeS / 60.0))
                    .append(";last_wh=").append(whText(lastForecastBatteryWh))
                    .append(";stops_max=").append(maxStops)
                    .append(";resumes=").append(resumes)
                    .append(";charged=").append(charged)
                    .append(";charge_stop=").append(chargeStop)
                    .append(";paused=").append(pausedWall != 0);
            if (previewWall != 0) {
                text.append(";preview_wall=").append(previewWall)
                        .append(";preview_arrival_wh=").append(energyText(previewArrivalWh))
                        .append(";preview_shown=").append(percentText(previewShownPercent))
                        .append(";preview_wh=").append(whText(previewBatteryWh))
                        .append(";preview_km=").append(kmText(previewDistanceM));
            }
            if (!OPEN.equals(endReason)) {
                double km = km();
                int error = errorWh();
                text.append(";end_wall=").append(endWall)
                        .append(";end_wh=").append(whText(endBatteryWh))
                        .append(";end_soc=").append(socText(endSoc))
                        .append(";km=").append(Double.isNaN(km) ? "none" : String.format(Locale.ROOT, "%.1f", km))
                        .append(";error_wh=").append(ARRIVED.equals(endReason) ? energyText(error) : "none");
            }
            return text.toString();
        }

        Guided copy() {
            Guided c = new Guided();
            c.startWall = startWall; c.startBatteryWh = startBatteryWh; c.startSoc = startSoc; c.capacityWh = capacityWh;
            c.startMileage01km = startMileage01km;
            c.firstArrivalWh = firstArrivalWh; c.firstDistanceM = firstDistanceM; c.firstTimeS = firstTimeS;
            c.firstStops = firstStops; c.firstQuality = firstQuality;
            c.lastArrivalWh = lastArrivalWh; c.lastDistanceM = lastDistanceM; c.lastTimeS = lastTimeS; c.lastStops = lastStops;
            c.firstShownPercent = firstShownPercent; c.lastShownPercent = lastShownPercent;
            c.twoMinWall = twoMinWall; c.twoMinArrivalWh = twoMinArrivalWh; c.twoMinShownPercent = twoMinShownPercent;
            c.lastForecastWall = lastForecastWall; c.lastForecastBatteryWh = lastForecastBatteryWh;
            c.lastForecastSoc = lastForecastSoc; c.lastForecastMileage01km = lastForecastMileage01km;
            c.updates = updates; c.minArrivalWh = minArrivalWh; c.maxArrivalWh = maxArrivalWh;
            c.endWall = endWall; c.endBatteryWh = endBatteryWh; c.endSoc = endSoc; c.endMileage01km = endMileage01km;
            c.endReason = endReason;
            c.previewWall = previewWall; c.previewArrivalWh = previewArrivalWh; c.previewShownPercent = previewShownPercent;
            c.previewBatteryWh = previewBatteryWh; c.previewDistanceM = previewDistanceM;
            c.maxStops = maxStops; c.resumes = resumes; c.charged = charged; c.chargeStop = chargeStop; c.pausedWall = pausedWall;
            c.chargedSincePause = chargedSincePause;
            c.chargingAtStart = chargingAtStart;
            c.restartDue = restartDue;
            c.chargedAtStart = chargedAtStart;
            System.arraycopy(fillFrom, 0, c.fillFrom, 0, fillFrom.length);
            System.arraycopy(fillWh, 0, c.fillWh, 0, fillWh.length);
            System.arraycopy(fillKm, 0, c.fillKm, 0, fillKm.length);
            c.announced = announced;
            return c;
        }

        private void setBattery(int point, int wh, double soc) {
            if (point == START) { startBatteryWh = wh; startSoc = soc; }
            else if (point == LAST) { lastForecastBatteryWh = wh; lastForecastSoc = soc; }
            else { endBatteryWh = wh; endSoc = soc; }
        }

        private void setMileage(int point, int mileage01km) {
            if (point == START) startMileage01km = mileage01km;
            else if (point == LAST) lastForecastMileage01km = mileage01km;
            else endMileage01km = mileage01km;
        }

        // The point waits from [elapsed] for the battery (unless given) and the odometer of the next sample.
        private void await(int point, long elapsed, boolean needsWh) {
            fillFrom[point] = elapsed;
            fillWh[point] = needsWh;
            fillKm[point] = true;
        }

        private void stopWaiting() {
            for (int point = START; point <= END; point++) fillFrom[point] = NO_TIME;
        }
    }

    /**
     * Guided trips from the forecasts and the battery readings; thread-safe (synchronized). Times are passed in: wall
     * ms for the records, elapsedRealtime ms for the waits. A battery below 0 means no fresh reading.
     * <p>
     * A trip opens at the first non-empty forecast while none is open. It ends at an empty forecast when the last
     * forecast had at most 1,000 m or 120 s left (arrived), at a new destination (changed: the distance grows by more
     * than 5 km and 20 %, or it drops to a given distance by more than the progress since the last forecast plus 5 km or
     * 20 %, whichever is more; a new trip opens) or after 30 min without a forecast (no_forecast, with the battery at the
     * last forecast). The progress is the odometer's, else 40 m/s for the time since the last forecast. A stop added or
     * removed on the way, or a re-route within those bounds, keeps the trip.
     * <p>
     * A trip that arrives joins the pieces closed as changed just before it (up to 4, one after the other, kept or set
     * aside) from the earliest whose distance left at its last forecast matches the odometer from then to the arrival
     * (within 1 km or 10 %, whichever is more): a re-route to the same place, such as after a missed turn, that looked like
     * a new destination. The joined trip has the earliest piece's start, first forecast and preview, the arrived one's end
     * and last forecast, and the counts and flags of all. Not joined: a longer route that is then driven (by distance it
     * is a new place), and pieces before a restart of Maps' process (not saved; also an arrival found when loading).
     * <p>
     * An empty forecast further from the destination pauses the trip with its end values then (ended; restarted for a
     * trip that was open when Maps' process ended). Guidance again within 30 min of the pause to the same place (the
     * distance as for a new destination), with the battery known and no charge since the pause, continues it; anything
     * else ends it as it paused. A trip that ends or pauses without having moved (200 m by the odometer, else by Maps'
     * distance) is a route preview, or guidance started and stopped in place: it is not kept as a trip, but the next
     * trip within 30 min to the same place keeps its last forecast as its preview.
     * <p>
     * A charge: the battery 300 Wh above its lowest at an odometer that has not moved since, however long between the
     * readings (the head unit may sleep at a charger), counted from the trip's start, pause or a restored pause; or, at
     * guidance again, the battery 300 Wh above the pause with the odometer not seen to move (after driving, a rise can be
     * regeneration). It marks an open trip charged; a forecast with a charging stop before the last stop marks the trip as
     * having one (Maps also marks a charger that is the destination; that does not count): neither gets an arrival
     * difference. A charge at the trip's starting odometer before the car moved (guidance set while still plugged in) is
     * not one on the way: the trip starts again at each forecast until the car moves, so it starts with the last forecast
     * before it left.
     * <p>
     * A battery missing at a forecast and the odometer come from the next sample within 60 s, otherwise stay unknown
     * (the odometer: the sample before, if within 60 s). A forecast whose last stop has no arrival energy, other stops
     * having one, is ignored.
     */
    static final class Tracker {
        // v2 adds the percentages Maps showed (two fields after the end reason), v3 the preview, the most stops, the
        // restarts, the charge, a charging stop and the pause (ten fields after those), v4 the figure 2 min after the start
        // (three fields at the end); older trips load with them unknown.
        private static final String HEADER = "morphe guided drives v4", HEADER_V3 = "morphe guided drives v3",
                HEADER_V2 = "morphe guided drives v2", HEADER_V1 = "morphe guided drives v1";
        private static final int FIELDS = 41, FIELDS_V3 = 38, FIELDS_V2 = 28, FIELDS_V1 = 26, MAX_NOTES = 20;
        /**
         * Maps' figure this long after a trip's start is kept next to its first ({@link Guided#twoMinWall}): from the first
         * forecast at least TWO_MIN_MS after the start, if it comes within TWO_MIN_LATEST_MS and before any pause (guidance
         * again after a pause is a new route for BydCalibration, priced before its own start change); else none.
         */
        static final long TWO_MIN_MS = 120000, TWO_MIN_LATEST_MS = 300000;
        private static final long FILL_MS = 60000, NO_FORECAST_MS = 30 * 60000, RESUME_MS = 30 * 60000;
        private static final int CHANGE_M = 5000, ARRIVED_M = 1000, ARRIVED_S = 120, MOVED_M = 200, CHARGE_RISE_WH = 300;
        private static final double CHANGE_RATIO = 0.20;
        /** The progress since the last forecast when the odometer is unknown: this speed, m/s. */
        private static final int MAX_PROGRESS_MPS = 40;
        // A re-route piece joins the arrived trip when its distance left matches the odometer within these; at most 4.
        private static final int JOIN_M = 1000, MAX_JOIN = 4;
        private static final double JOIN_RATIO = 0.10;

        private Guided open;
        private final List<Guided> closed = new ArrayList<>();
        private final List<String> notes = new ArrayList<>();
        // The open trip's last forecast and, when paused, its pause, on this boot's elapsed time.
        private long lastForecastElapsed, pausedElapsed;
        // After load: a paused trip's times are placed on this boot's elapsed time by the wall clock.
        private boolean resync, changed;
        private boolean haveSample;
        private long sampleElapsed;
        private int sampleMileage = -1, sampleWh = -1;
        // For a charge during the open or paused trip: the odometer it last stood at and the lowest battery there (-1: none).
        private int standMileage = -1, standMinWh = -1;
        // The last route preview (not kept as a trip, not saved) and its last forecast's elapsed time.
        private Guided preview;
        private long previewElapsed;
        // The pieces closed as changed just before the open trip, oldest first, each opening the next (not saved).
        private final List<Guided> rerouted = new ArrayList<>();

        /** shownPercent: the whole percent Maps shows for this forecast's final arrival, -1 if unknown. */
        synchronized void onForecast(long wall, long elapsed, Forecast f, int batteryWh, double soc, int capacityWh,
                int shownPercent) {
            if (f == null) return;
            resync(wall, elapsed);
            timeout(elapsed);
            // Expiry only: a forecast carries no sample.
            fillAll(elapsed, -1, Double.NaN, -1, -1);
            if (f.isEmpty()) {
                if (open != null && open.pausedWall == 0) {
                    if (near(open)) close(ARRIVED, wall, elapsed, batteryWh, soc, capacityWh);
                    else pause(ENDED, wall, elapsed, batteryWh, soc, capacityWh);
                }
                return;
            }
            if (f.finalArrivalWh() == NO_ENERGY) return;
            if (open != null && open.pausedWall != 0) {
                if (resumable(open, f, wall, elapsed, batteryWh)) resume(open);
                else finishPaused();
            }
            boolean afterChange = false;
            if (open != null && destinationChanged(open, f, elapsed, lastForecastElapsed)) {
                Guided before = open;
                close(CHANGED, wall, elapsed, batteryWh, soc, capacityWh);
                rerouted.add(before);
                while (rerouted.size() > MAX_JOIN) rerouted.remove(0);
                afterChange = true;
            }
            if (open == null) {
                if (!afterChange) rerouted.clear();
                start(wall, elapsed, f, batteryWh, soc, capacityWh, shownPercent);
            } else if (open.chargingAtStart && (atStart(open, elapsed) || open.restartDue)) {
                // A car that left before this forecast starts here, once: later charges are on the way.
                boolean left = !atStart(open, elapsed);
                startAgain(open, wall, elapsed, f, batteryWh, soc, capacityWh, shownPercent);
                if (left) open.chargingAtStart = false;
            } else {
                update(open, wall, elapsed, f, batteryWh, soc, capacityWh, shownPercent);
            }
        }

        /** Each 10 s reading; the odometer in 0.1 km, -1 if unknown. */
        synchronized void onSample(long wall, long elapsed, int batteryWh, double soc, int capacityWh, int mileage01km) {
            resync(wall, elapsed);
            timeout(elapsed);
            fillAll(elapsed, batteryWh, soc, capacityWh, mileage01km);
            watchCharge(batteryWh, mileage01km);
            haveSample = true;
            sampleElapsed = elapsed;
            sampleMileage = mileage01km;
            sampleWh = batteryWh;
        }

        /** The odometer's scale changed (BydCarUnits): what was stored of it no longer compares with the readings. */
        synchronized void forgetOdometer() {
            sampleMileage = standMileage = standMinWh = -1;
            List<Guided> trips = new ArrayList<>(closed);
            trips.addAll(rerouted);
            if (open != null) trips.add(open);
            if (preview != null) trips.add(preview);
            for (Guided g : trips) {
                for (int point = START; point <= END; point++) g.setMileage(point, -1);
            }
            changed = true;
        }

        // The battery 300 Wh above its lowest at an odometer that has not moved since, however long between the readings,
        // is a charge: it marks the open trip charged, or a paused one charged since its pause. Unknown readings change
        // nothing.
        private void watchCharge(int batteryWh, int mileage01km) {
            if (open == null || batteryWh < 0 || mileage01km < 0) return;
            if (standMinWh < 0 || mileage01km != standMileage) {
                standFrom(batteryWh, mileage01km);
                return;
            }
            standMinWh = Math.min(standMinWh, batteryWh);
            if (batteryWh - standMinWh < CHARGE_RISE_WH) return;
            if (open.pausedWall != 0) {
                open.chargedSincePause = true;
            } else if (open.startMileage01km >= 0 && mileage01km == open.startMileage01km) {
                // Not on the way: guidance was set before the plug came out. The trip starts again until the car moves.
                if (!open.chargingAtStart) {
                    open.chargingAtStart = true;
                    note("guided_charging_at_start;start_wall=" + open.startWall + ";battery_wh=" + batteryWh);
                }
                open.restartDue = true;
                open.chargedAtStart = true;
            } else if (!open.charged) {
                open.charged = true;
                changed = true;
            }
        }

        // The car is still where the trip started (by the odometer within 60 s).
        private boolean atStart(Guided g, long elapsed) {
            int here = mileageNear(elapsed);
            return g.startMileage01km >= 0 && here == g.startMileage01km;
        }

        // Guidance set while still plugged in: the trip starts again at this forecast (its start, first forecast, forecast
        // counts, stops and charging stop; its preview stays), so its start is the last forecast before the car moved. The
        // charge watch starts again from here: a later rise of 300 Wh is due again.
        private void startAgain(Guided g, long wall, long elapsed, Forecast f, int batteryWh, double soc, int capacityWh,
                int shownPercent) {
            g.startWall = wall;
            g.startBatteryWh = batteryWh >= 0 ? batteryWh : -1;
            g.startSoc = batteryWh >= 0 ? soc : Double.NaN;
            if (capacityWh > 0) g.capacityWh = capacityWh;
            g.await(START, elapsed, batteryWh < 0);
            g.firstArrivalWh = f.finalArrivalWh();
            g.firstDistanceM = f.totalDistanceM();
            g.firstTimeS = f.totalTimeS();
            g.firstStops = f.stops.size();
            g.firstQuality = f.quality;
            g.firstShownPercent = shownPercent;
            setTwoMin(g, 0, NO_ENERGY, -1);
            g.updates = 0;
            g.minArrivalWh = g.maxArrivalWh = NO_ENERGY;
            g.maxStops = 0;
            g.chargeStop = false;
            g.restartDue = false;
            standFrom(batteryWh >= 0 ? batteryWh : freshSampleWh(elapsed), mileageNear(elapsed));
            update(g, wall, elapsed, f, batteryWh, soc, capacityWh, shownPercent);
        }

        // The charge watch starts again from these values (unknown: from the next reading).
        private void standFrom(int batteryWh, int mileage01km) {
            boolean known = batteryWh >= 0 && mileage01km >= 0;
            standMileage = known ? mileage01km : -1;
            standMinWh = known ? batteryWh : -1;
        }

        // The last reading's battery if it is at most 60 s old, else -1.
        private int freshSampleWh(long elapsed) {
            return haveSample && elapsed >= sampleElapsed && elapsed - sampleElapsed <= FILL_MS ? sampleWh : -1;
        }

        /** Copies, newest first: the open drive, then the closed ones (at most {@link #KEEP}). */
        synchronized List<Guided> recent(int max) {
            List<Guided> list = new ArrayList<>();
            if (open != null && list.size() < max) list.add(open.copy());
            for (Guided g : closed) {
                if (list.size() >= max) break;
                list.add(g.copy());
            }
            return list;
        }

        /**
         * Log lines since the last call ("guided_opened;…", "guided_paused;…", "guided_resumed;…", "guided_preview;…",
         * "guided_dropped;…", "guided_joined;pieces=…" (the arrived trip included), "guided_closed;…" once its end values
         * are in), oldest first.
         */
        synchronized List<String> drainNotes() {
            List<String> drained = new ArrayList<>(notes);
            notes.clear();
            return drained;
        }

        /** Whether the saved state changed since the last call. */
        synchronized boolean takeChanged() {
            boolean was = changed;
            changed = false;
            return was;
        }

        /**
         * One header line, then one "G," line per trip, the open or paused one first. Values waiting for a sample and the
         * last route preview are not kept.
         */
        synchronized String save() {
            StringBuilder out = new StringBuilder(HEADER).append('\n');
            if (open != null) line(out, open);
            for (Guided g : closed) line(out, g);
            return out.toString();
        }

        /** The tracker saved by {@link #save}; an empty one for missing or bad text. Never throws. */
        static Tracker load(String text) {
            Tracker tracker = new Tracker();
            if (text == null) return tracker;
            try {
                String[] lines = text.split("\n");
                if (lines.length == 0) return new Tracker();
                String header = lines[0].trim();
                int version = HEADER.equals(header) ? 4 : HEADER_V3.equals(header) ? 3 : HEADER_V2.equals(header) ? 2
                        : HEADER_V1.equals(header) ? 1 : 0;
                if (version == 0) return new Tracker();
                synchronized (tracker) {
                    for (int i = 1; i < lines.length; i++) {
                        String line = lines[i].trim();
                        if (line.isEmpty()) continue;
                        Guided g = parseLine(line, version);
                        if (OPEN.equals(g.endReason) || g.pausedWall != 0) {
                            // Only the first trip can be open or paused.
                            if (tracker.open != null || !tracker.closed.isEmpty()) return new Tracker();
                            if (g.pausedWall == 0 && near(g)) {
                                // Maps' process ended at the destination: arrived with what its last forecast had.
                                g.endReason = ARRIVED;
                                g.endWall = g.lastForecastWall;
                                g.endBatteryWh = g.lastForecastBatteryWh;
                                g.endSoc = g.lastForecastSoc;
                                g.endMileage01km = g.lastForecastMileage01km;
                                g.stopWaiting();
                                g.announced = false;
                                tracker.closed.add(g);
                                tracker.changed = true;
                                continue;
                            }
                            if (g.pausedWall == 0) {
                                // Maps' process ended during guidance (Maps sends an empty forecast at every start): paused
                                // as at its last forecast, so guidance to the same place within 30 min continues it.
                                g.endReason = RESTARTED;
                                g.endWall = g.lastForecastWall;
                                g.endBatteryWh = g.lastForecastBatteryWh;
                                g.endSoc = g.lastForecastSoc;
                                g.endMileage01km = g.lastForecastMileage01km;
                                g.pausedWall = g.lastForecastWall;
                                tracker.changed = true;
                            }
                            g.stopWaiting();
                            g.announced = false;
                            tracker.open = g;
                            tracker.resync = true;
                            // A charge while Maps' process was gone shows at the paused odometer.
                            tracker.standFrom(g.endBatteryWh, g.endMileage01km);
                        } else if (tracker.closed.size() < KEEP) {
                            tracker.closed.add(g);
                        }
                    }
                }
                synchronized (tracker) {
                    tracker.announce();
                }
                return tracker;
            } catch (RuntimeException error) {
                return new Tracker();
            }
        }

        private void start(long wall, long elapsed, Forecast f, int batteryWh, double soc, int capacityWh, int shownPercent) {
            Guided g = new Guided();
            g.startWall = wall;
            if (capacityWh > 0) g.capacityWh = capacityWh;
            if (batteryWh >= 0) { g.startBatteryWh = batteryWh; g.startSoc = soc; }
            g.startMileage01km = mileageNear(elapsed);
            g.await(START, elapsed, batteryWh < 0);
            g.firstArrivalWh = f.finalArrivalWh();
            g.firstDistanceM = f.totalDistanceM();
            g.firstTimeS = f.totalTimeS();
            g.firstStops = f.stops.size();
            g.firstQuality = f.quality;
            g.firstShownPercent = shownPercent;
            // The last route preview, within 30 min and to the same place (progress counted from its last forecast).
            Guided p = preview;
            preview = null;
            if (p != null && wall - p.pausedWall <= RESUME_MS && wall >= p.pausedWall - FILL_MS
                    && !destinationChanged(p, f, elapsed, previewElapsed)) {
                g.previewWall = p.lastForecastWall;
                g.previewArrivalWh = p.lastArrivalWh;
                g.previewShownPercent = p.lastShownPercent;
                g.previewBatteryWh = p.lastForecastBatteryWh;
                g.previewDistanceM = p.lastDistanceM;
            }
            open = g;
            // A charge counts from the trip's start (guidance started at a charger may follow the end of its charge).
            standFrom(batteryWh >= 0 ? batteryWh : freshSampleWh(elapsed), g.startMileage01km);
            update(g, wall, elapsed, f, batteryWh, soc, capacityWh, shownPercent);
            note("guided_opened;" + g.describe());
        }

        private void update(Guided g, long wall, long elapsed, Forecast f, int batteryWh, double soc, int capacityWh,
                int shownPercent) {
            int arrival = f.finalArrivalWh();
            g.lastArrivalWh = arrival;
            g.lastShownPercent = shownPercent;
            if (g.twoMinWall == 0 && g.resumes == 0 && wall - g.startWall >= TWO_MIN_MS && wall - g.startWall <= TWO_MIN_LATEST_MS) {
                setTwoMin(g, wall, arrival, shownPercent);
            }
            g.lastDistanceM = f.totalDistanceM();
            g.lastTimeS = f.totalTimeS();
            g.lastStops = f.stops.size();
            g.maxStops = Math.max(g.maxStops, g.lastStops);
            if (f.chargeStopsOnTheWay() > 0) g.chargeStop = true;
            g.lastForecastWall = wall;
            g.lastForecastBatteryWh = batteryWh >= 0 ? batteryWh : -1;
            g.lastForecastSoc = batteryWh >= 0 ? soc : Double.NaN;
            g.lastForecastMileage01km = mileageNear(elapsed);
            g.await(LAST, elapsed, batteryWh < 0);
            if (g.capacityWh <= 0 && capacityWh > 0) g.capacityWh = capacityWh;
            g.updates++;
            g.minArrivalWh = g.minArrivalWh == NO_ENERGY ? arrival : Math.min(g.minArrivalWh, arrival);
            g.maxArrivalWh = g.maxArrivalWh == NO_ENERGY ? arrival : Math.max(g.maxArrivalWh, arrival);
            lastForecastElapsed = elapsed;
            changed = true;
        }

        private void close(String reason, long wall, long elapsed, int batteryWh, double soc, int capacityWh) {
            Guided g = open;
            open = null;
            g.endReason = reason;
            g.endWall = wall;
            if (batteryWh >= 0) { g.endBatteryWh = batteryWh; g.endSoc = soc; }
            if (g.capacityWh <= 0 && capacityWh > 0) g.capacityWh = capacityWh;
            g.endMileage01km = mileageNear(elapsed);
            if (ARRIVED.equals(reason)) join(g);
            // A changed trip's pieces are added by the caller; any other end breaks the chain.
            if (!CHANGED.equals(reason)) rerouted.clear();
            if (!moved(g, g.endMileage01km)) {
                setAside(g, wall);
                return;
            }
            g.await(END, elapsed, batteryWh < 0);
            keep(g);
        }

        // The arrived trip g takes in the re-route pieces before it, from the earliest whose distance left at its last
        // forecast matches the odometer from then to the arrival (the arrival: the odometer now, else the last forecast's
        // plus its distance left). Joined pieces leave the kept trips.
        private void join(Guided g) {
            if (rerouted.isEmpty()) return;
            int arrival = g.endMileage01km >= 0 ? g.endMileage01km
                    : g.lastForecastMileage01km >= 0 ? g.lastForecastMileage01km + g.lastDistanceM / 100 : -1;
            if (arrival < 0) return;
            int from = -1;
            for (int i = 0; i < rerouted.size() && from < 0; i++) {
                Guided p = rerouted.get(i);
                if (p.lastForecastMileage01km < 0 || p.lastDistanceM <= 0 || arrival < p.lastForecastMileage01km) continue;
                long driven = (arrival - p.lastForecastMileage01km) * 100L;
                if (Math.abs(driven - p.lastDistanceM) <= Math.max(JOIN_M, p.lastDistanceM * JOIN_RATIO)) from = i;
            }
            if (from < 0) return;
            List<Guided> pieces = new ArrayList<>(rerouted.subList(from, rerouted.size()));
            Guided first = pieces.get(0);
            // Maps' figure 2 min after the joined start: the first piece's; else, in order, a later piece's first forecast
            // when that piece started after then, or its own 2-min figure (a little later than that); none unless it comes
            // within TWO_MIN_LATEST_MS of the joined start.
            long due = first.startWall + TWO_MIN_MS, latest = first.startWall + TWO_MIN_LATEST_MS;
            List<Guided> all = new ArrayList<>(pieces);
            all.add(g);
            Guided from2 = null;
            boolean atStart = false;
            for (Guided p : all) {
                if (p.startWall >= due) {
                    from2 = p;
                    atStart = true;
                    break;
                }
                if (p.twoMinWall != 0) {
                    from2 = p;
                    break;
                }
            }
            if (from2 == null || (atStart ? from2.startWall : from2.twoMinWall) > latest) setTwoMin(g, 0, NO_ENERGY, -1);
            else if (atStart) setTwoMin(g, from2.startWall, from2.firstArrivalWh, from2.firstShownPercent);
            else setTwoMin(g, from2.twoMinWall, from2.twoMinArrivalWh, from2.twoMinShownPercent);
            long arrivedStart = g.startWall;
            g.startWall = first.startWall;
            g.startBatteryWh = first.startBatteryWh;
            g.startSoc = first.startSoc;
            g.startMileage01km = first.startMileage01km;
            if (first.capacityWh > 0) g.capacityWh = first.capacityWh;
            g.firstArrivalWh = first.firstArrivalWh;
            g.firstDistanceM = first.firstDistanceM;
            g.firstTimeS = first.firstTimeS;
            g.firstStops = first.firstStops;
            g.firstQuality = first.firstQuality;
            g.firstShownPercent = first.firstShownPercent;
            g.previewWall = first.previewWall;
            g.previewArrivalWh = first.previewArrivalWh;
            g.previewShownPercent = first.previewShownPercent;
            g.previewBatteryWh = first.previewBatteryWh;
            g.previewDistanceM = first.previewDistanceM;
            g.fillFrom[START] = first.fillFrom[START];
            g.fillWh[START] = first.fillWh[START];
            g.fillKm[START] = first.fillKm[START];
            for (Guided p : pieces) {
                g.updates += p.updates;
                g.minArrivalWh = minKnown(g.minArrivalWh, p.minArrivalWh);
                if (p.maxArrivalWh != NO_ENERGY) {
                    g.maxArrivalWh = g.maxArrivalWh == NO_ENERGY ? p.maxArrivalWh : Math.max(g.maxArrivalWh, p.maxArrivalWh);
                }
                g.maxStops = Math.max(g.maxStops, p.maxStops);
                g.resumes += p.resumes;
                g.charged |= p.charged;
                g.chargeStop |= p.chargeStop;
                // A charge at the start of a later piece came after the first piece's start, which the trip takes.
                if (p != first && p.chargedAtStart) g.charged = true;
                // Identity: a piece set aside as a preview is not in the list.
                closed.remove(p);
            }
            // The arrived trip's own charge at its start came after the first piece's start too, and so did a charge at the
            // first piece's start after its last new start.
            if (g.chargedAtStart || first.restartDue) g.charged = true;
            rerouted.clear();
            changed = true;
            note("guided_joined;pieces=" + (pieces.size() + 1) + ";from_wall=" + g.startWall + ";arrived_start_wall="
                    + arrivedStart);
        }

        private static int minKnown(int a, int b) {
            return a == NO_ENERGY ? b : b == NO_ENERGY ? a : Math.min(a, b);
        }

        // Guidance ended short of the destination: the end values now, and the trip waits for guidance to the same place.
        // One that never moved is set aside as a route preview.
        private void pause(String reason, long wall, long elapsed, int batteryWh, double soc, int capacityWh) {
            Guided g = open;
            g.endReason = reason;
            g.endWall = wall;
            if (batteryWh >= 0) { g.endBatteryWh = batteryWh; g.endSoc = soc; }
            if (g.capacityWh <= 0 && capacityWh > 0) g.capacityWh = capacityWh;
            g.endMileage01km = mileageNear(elapsed);
            if (!moved(g, g.endMileage01km)) {
                open = null;
                setAside(g, wall);
                return;
            }
            g.pausedWall = wall;
            g.chargedSincePause = false;
            pausedElapsed = elapsed;
            standFrom(g.endBatteryWh, g.endMileage01km);
            changed = true;
            g.await(END, elapsed, batteryWh < 0);
            note("guided_paused;" + g.describe());
        }

        // A trip that never moved: a route preview, or guidance started and stopped in place. Not kept as a trip; the next
        // trip within 30 min to the same place keeps its last forecast.
        private void setAside(Guided g, long wall) {
            g.stopWaiting();
            g.pausedWall = wall;
            preview = g;
            previewElapsed = lastForecastElapsed;
            changed = true;
            note("guided_preview;" + g.describe());
        }

        // Guidance again to the paused trip's place within 30 min of the pause, with the battery known, no charge seen since
        // the pause, and none implied: 300 Wh above the pause with the odometer not seen to move.
        private boolean resumable(Guided g, Forecast f, long wall, long elapsed, int batteryWh) {
            if (wall - g.pausedWall > RESUME_MS || wall < g.pausedWall - FILL_MS) return false;
            int now = batteryWh >= 0 ? batteryWh : freshSampleWh(elapsed);
            if (now < 0 || g.chargedSincePause) return false;
            int then = g.endBatteryWh >= 0 ? g.endBatteryWh : g.lastForecastBatteryWh;
            int at = g.endMileage01km >= 0 ? g.endMileage01km : g.lastForecastMileage01km, here = mileageNear(elapsed);
            if (then >= 0 && now - then >= CHARGE_RISE_WH && (at < 0 || here < 0 || here == at)) return false;
            return !destinationChanged(g, f, elapsed, lastForecastElapsed);
        }

        // Guidance to the same place again: the trip continues; its end values come at its real end.
        private void resume(Guided g) {
            g.pausedWall = 0;
            g.endReason = OPEN;
            g.endWall = 0;
            g.endBatteryWh = -1;
            g.endSoc = Double.NaN;
            g.endMileage01km = -1;
            g.fillFrom[END] = NO_TIME;
            g.resumes++;
            changed = true;
            note("guided_resumed;" + g.describe());
        }

        // A paused trip that did not continue ends as it paused; one that never moved (paused when Maps' process ended)
        // is not kept.
        private void finishPaused() {
            Guided g = open;
            open = null;
            rerouted.clear();
            g.pausedWall = 0;
            changed = true;
            if (!moved(g, g.endMileage01km)) {
                note("guided_dropped;" + g.describe());
                return;
            }
            keep(g);
        }

        // The trip moved 200 m: by the odometer from its start to [mileage01km] (else its last forecast's), else by Maps'
        // distance left.
        private static boolean moved(Guided g, int mileage01km) {
            int now = mileage01km >= 0 ? mileage01km : g.lastForecastMileage01km;
            if (g.startMileage01km >= 0 && now >= 0) return (now - g.startMileage01km) * 100 >= MOVED_M;
            return g.firstDistanceM - g.lastDistanceM >= MOVED_M;
        }

        // 30 min without a forecast: the trip ends with what the last forecast had (one that never moved is not kept).
        private void closeStale() {
            Guided g = open;
            open = null;
            rerouted.clear();
            g.endReason = NO_FORECAST;
            g.endWall = g.lastForecastWall;
            g.endBatteryWh = g.lastForecastBatteryWh;
            g.endSoc = g.lastForecastSoc;
            g.endMileage01km = g.lastForecastMileage01km;
            g.stopWaiting();
            if (!moved(g, g.endMileage01km)) {
                changed = true;
                note("guided_dropped;" + g.describe());
                return;
            }
            keep(g);
        }

        private void keep(Guided g) {
            closed.add(0, g);
            while (closed.size() > KEEP) closed.remove(closed.size() - 1);
            changed = true;
            announce();
        }

        private void resync(long wall, long elapsed) {
            if (!resync) return;
            resync = false;
            if (open == null) return;
            long age = wall - open.lastForecastWall;
            // The clock went back: the trip's age is unknown.
            if (age < -FILL_MS) {
                end();
                return;
            }
            lastForecastElapsed = elapsed - Math.max(0, age);
            if (open.pausedWall != 0) pausedElapsed = elapsed - Math.max(0, wall - open.pausedWall);
        }

        // An open trip ends after 30 min without a forecast, a paused one 30 min after its pause.
        private void timeout(long elapsed) {
            if (open == null) return;
            if (open.pausedWall != 0 ? elapsed - pausedElapsed > RESUME_MS : elapsed - lastForecastElapsed > NO_FORECAST_MS) end();
        }

        // The open trip ends without another forecast: a paused one as it paused, else with what its last forecast had.
        private void end() {
            if (open.pausedWall != 0) finishPaused();
            else closeStale();
        }

        private void fillAll(long elapsed, int batteryWh, double soc, int capacityWh, int mileage01km) {
            if (open != null) fill(open, elapsed, batteryWh, soc, capacityWh, mileage01km);
            for (Guided g : closed) {
                if (g.waiting()) fill(g, elapsed, batteryWh, soc, capacityWh, mileage01km);
            }
            announce();
        }

        private void fill(Guided g, long elapsed, int batteryWh, double soc, int capacityWh, int mileage01km) {
            for (int point = START; point <= END; point++) {
                long from = g.fillFrom[point];
                // A sample from before the forecast is not the next one.
                if (from == NO_TIME || elapsed < from) continue;
                if (elapsed - from > FILL_MS) {
                    g.fillFrom[point] = NO_TIME;
                    continue;
                }
                if (g.fillWh[point] && batteryWh >= 0) {
                    g.setBattery(point, batteryWh, soc);
                    if (point == START && g.capacityWh <= 0 && capacityWh > 0) g.capacityWh = capacityWh;
                    g.fillWh[point] = false;
                    changed = true;
                }
                if (g.fillKm[point] && mileage01km >= 0) {
                    g.setMileage(point, mileage01km);
                    g.fillKm[point] = false;
                    changed = true;
                }
                if (!g.fillWh[point] && !g.fillKm[point]) g.fillFrom[point] = NO_TIME;
            }
        }

        // A closed drive is logged once its end values are in (or no longer awaited).
        private void announce() {
            for (int i = closed.size() - 1; i >= 0; i--) {
                Guided g = closed.get(i);
                if (g.announced || g.waiting()) continue;
                g.announced = true;
                note("guided_closed;" + g.describe());
            }
        }

        private void note(String text) {
            if (notes.size() >= MAX_NOTES) notes.remove(0);
            notes.add(text);
        }

        // The odometer of the sample before, if within 60 s; the next sample replaces it.
        private int mileageNear(long elapsed) {
            return haveSample && Math.abs(elapsed - sampleElapsed) <= FILL_MS ? sampleMileage : -1;
        }

        // A criterion counts only when the first forecast gave that value (proto3 sends no zero).
        private static boolean near(Guided g) {
            return g.firstDistanceM > 0 && g.lastDistanceM <= ARRIVED_M || g.firstTimeS > 0 && g.lastTimeS <= ARRIVED_S;
        }

        // Another place than g's: a stop added or removed alone is the same place. [sinceElapsed]: g's last forecast.
        private boolean destinationChanged(Guided g, Forecast f, long elapsed, long sinceElapsed) {
            long distance = f.totalDistanceM();
            long growth = distance - g.lastDistanceM;
            if (growth > CHANGE_M && growth > g.lastDistanceM * CHANGE_RATIO) return true;
            // A nearer destination: the distance drops by more than the progress since the last forecast, by a margin.
            // A zero distance is not given (proto3 sends no zero), so it is no drop.
            if (distance <= 0) return false;
            long drop = g.lastDistanceM - distance;
            return drop > progressM(g, elapsed, sinceElapsed) + Math.max(CHANGE_M, g.lastDistanceM * CHANGE_RATIO);
        }

        // Metres driven since g's last forecast: the odometer's, else 40 m/s for the time since (also when the odometer
        // went back).
        private double progressM(Guided g, long elapsed, long sinceElapsed) {
            int now = mileageNear(elapsed);
            if (g.lastForecastMileage01km >= 0 && now >= g.lastForecastMileage01km) {
                return (now - g.lastForecastMileage01km) * 100.0;
            }
            return MAX_PROGRESS_MPS * Math.max(0, elapsed - sinceElapsed) / 1000.0;
        }

        private static void line(StringBuilder out, Guided g) {
            out.append("G,").append(g.startWall).append(',').append(g.startBatteryWh).append(',').append(g.startSoc)
                    .append(',').append(g.capacityWh).append(',').append(g.startMileage01km)
                    .append(',').append(g.firstArrivalWh).append(',').append(g.firstDistanceM).append(',').append(g.firstTimeS)
                    .append(',').append(g.firstStops).append(',').append(g.firstQuality)
                    .append(',').append(g.lastArrivalWh).append(',').append(g.lastDistanceM).append(',').append(g.lastTimeS)
                    .append(',').append(g.lastStops).append(',').append(g.lastForecastWall)
                    .append(',').append(g.lastForecastBatteryWh).append(',').append(g.lastForecastSoc)
                    .append(',').append(g.lastForecastMileage01km)
                    .append(',').append(g.updates).append(',').append(g.minArrivalWh).append(',').append(g.maxArrivalWh)
                    .append(',').append(g.endWall).append(',').append(g.endBatteryWh).append(',').append(g.endSoc)
                    .append(',').append(g.endMileage01km).append(',').append(g.endReason)
                    .append(',').append(g.firstShownPercent).append(',').append(g.lastShownPercent)
                    .append(',').append(g.previewWall).append(',').append(g.previewArrivalWh).append(',').append(g.previewShownPercent)
                    .append(',').append(g.previewBatteryWh).append(',').append(g.previewDistanceM)
                    .append(',').append(g.maxStops).append(',').append(g.resumes).append(',').append(g.charged ? 1 : 0)
                    .append(',').append(g.chargeStop ? 1 : 0).append(',').append(g.pausedWall)
                    .append(',').append(g.twoMinWall).append(',').append(g.twoMinArrivalWh).append(',').append(g.twoMinShownPercent)
                    .append('\n');
        }

        private static void setTwoMin(Guided g, long wall, int arrivalWh, int shownPercent) {
            g.twoMinWall = wall;
            g.twoMinArrivalWh = arrivalWh;
            g.twoMinShownPercent = shownPercent;
        }

        private static Guided parseLine(String line, int version) {
            String[] v = line.split(",", -1);
            int fields = version == 1 ? FIELDS_V1 : version == 2 ? FIELDS_V2 : version == 3 ? FIELDS_V3 : FIELDS;
            if (v.length != fields + 1 || !"G".equals(v[0])) throw new IllegalArgumentException("guided drive line");
            Guided g = new Guided();
            int i = 1;
            g.startWall = Long.parseLong(v[i++]); g.startBatteryWh = Integer.parseInt(v[i++]);
            g.startSoc = Double.parseDouble(v[i++]); g.capacityWh = Integer.parseInt(v[i++]);
            g.startMileage01km = Integer.parseInt(v[i++]);
            g.firstArrivalWh = Integer.parseInt(v[i++]); g.firstDistanceM = Integer.parseInt(v[i++]);
            g.firstTimeS = Integer.parseInt(v[i++]); g.firstStops = Integer.parseInt(v[i++]);
            g.firstQuality = Integer.parseInt(v[i++]);
            g.lastArrivalWh = Integer.parseInt(v[i++]); g.lastDistanceM = Integer.parseInt(v[i++]);
            g.lastTimeS = Integer.parseInt(v[i++]); g.lastStops = Integer.parseInt(v[i++]);
            g.lastForecastWall = Long.parseLong(v[i++]); g.lastForecastBatteryWh = Integer.parseInt(v[i++]);
            g.lastForecastSoc = Double.parseDouble(v[i++]); g.lastForecastMileage01km = Integer.parseInt(v[i++]);
            g.updates = Integer.parseInt(v[i++]); g.minArrivalWh = Integer.parseInt(v[i++]);
            g.maxArrivalWh = Integer.parseInt(v[i++]);
            g.endWall = Long.parseLong(v[i++]); g.endBatteryWh = Integer.parseInt(v[i++]);
            g.endSoc = Double.parseDouble(v[i++]); g.endMileage01km = Integer.parseInt(v[i++]);
            String reason = v[i++];
            if (version >= 2) {
                g.firstShownPercent = shownPercent(v[i++]);
                g.lastShownPercent = shownPercent(v[i++]);
            }
            if (version >= 3) {
                g.previewWall = Long.parseLong(v[i++]); g.previewArrivalWh = Integer.parseInt(v[i++]);
                g.previewShownPercent = shownPercent(v[i++]); g.previewBatteryWh = Integer.parseInt(v[i++]);
                g.previewDistanceM = Integer.parseInt(v[i++]);
                g.maxStops = Integer.parseInt(v[i++]); g.resumes = Integer.parseInt(v[i++]);
                g.charged = "1".equals(v[i++]);
                g.chargeStop = "1".equals(v[i++]);
                g.pausedWall = Long.parseLong(v[i++]);
                if (version >= 4) {
                    long wall = Long.parseLong(v[i++]);
                    int arrival = Integer.parseInt(v[i++]), shown = shownPercent(v[i]);
                    // No time: none (a value without one is not kept).
                    if (wall != 0) setTwoMin(g, wall, arrival, shown);
                }
            } else {
                g.maxStops = Math.max(g.firstStops, g.lastStops);
            }
            if (!OPEN.equals(reason) && !ARRIVED.equals(reason) && !ENDED.equals(reason) && !CHANGED.equals(reason)
                    && !NO_FORECAST.equals(reason) && !RESTARTED.equals(reason)) throw new IllegalArgumentException("guided drive reason");
            // Only a trip that guidance may continue is paused: it ended early or with Maps' restart.
            if (g.pausedWall != 0 && !ENDED.equals(reason) && !RESTARTED.equals(reason)) throw new IllegalArgumentException("guided drive pause");
            g.endReason = reason;
            if (g.updates < 1 || g.maxStops < 0 || g.resumes < 0) throw new IllegalArgumentException("guided drive updates");
            g.announced = true;
            return g;
        }

        // A saved percentage outside 0–100 is unknown, not a reason to drop the saved drives.
        private static int shownPercent(String text) {
            int value = Integer.parseInt(text);
            return value >= 0 && value <= 100 ? value : -1;
        }
    }

    // Formatting.

    static String energyText(int wh) {
        return wh == NO_ENERGY ? "none" : Integer.toString(wh);
    }

    private static String whText(int wh) {
        return wh < 0 ? "none" : Integer.toString(wh);
    }

    private static String percentText(int percent) {
        return percent < 0 ? "none" : Integer.toString(percent);
    }

    private static String socText(double soc) {
        return Double.isNaN(soc) || Double.isInfinite(soc) ? "none" : String.format(Locale.ROOT, "%.2f", soc);
    }

    private static String kmText(int metres) {
        return String.format(Locale.ROOT, "%.1f", metres / 1000.0);
    }

    private static int clamp(long value) {
        return value > Integer.MAX_VALUE ? Integer.MAX_VALUE : value < Integer.MIN_VALUE ? Integer.MIN_VALUE : (int) value;
    }

    // Protobuf wire format.

    /** Iterates the fields of one message within [start, end); throws IllegalArgumentException on malformed input. */
    private static final class Reader {
        private final byte[] buffer;
        private final int end;
        private int position, valueStart;
        int field, wireType;
        long varint;

        Reader(byte[] buffer, int start, int end) {
            this.buffer = buffer;
            this.position = start;
            this.end = end;
        }

        boolean next() {
            if (position == end) return false;
            long tag = readVarint();
            field = fieldNumber(tag);
            wireType = (int) (tag & 7);
            if (wireType == END_GROUP) throw new IllegalArgumentException("end group without start");
            skipValue(wireType, field, 0);
            return true;
        }

        boolean is(int number, int type) {
            return field == number && wireType == type;
        }

        /** The length-delimited value just read, as a message. */
        Reader message() {
            return new Reader(buffer, valueStart, position);
        }

        private void skipValue(int type, int number, int depth) {
            switch (type) {
                case VARINT:
                    varint = readVarint();
                    break;
                case FIXED64:
                    skip(8);
                    break;
                case LENGTH_DELIMITED:
                    long length = readVarint();
                    if (length < 0 || length > end - position) throw new IllegalArgumentException("length");
                    valueStart = position;
                    position += (int) length;
                    break;
                case START_GROUP:
                    if (depth >= MAX_GROUP_DEPTH) throw new IllegalArgumentException("group depth");
                    while (true) {
                        if (position == end) throw new IllegalArgumentException("unterminated group");
                        long tag = readVarint();
                        int inner = fieldNumber(tag), innerType = (int) (tag & 7);
                        if (innerType == END_GROUP) {
                            if (inner != number) throw new IllegalArgumentException("group end " + inner);
                            break;
                        }
                        skipValue(innerType, inner, depth + 1);
                    }
                    break;
                case FIXED32:
                    skip(4);
                    break;
                default:
                    throw new IllegalArgumentException("wire type " + type);
            }
        }

        private static int fieldNumber(long tag) {
            long number = tag >>> 3;
            if (number == 0 || number > 536870911) throw new IllegalArgumentException("field number");
            return (int) number;
        }

        private long readVarint() {
            long value = 0;
            for (int shift = 0; shift < 64; shift += 7) {
                if (position >= end) throw new IllegalArgumentException("truncated varint");
                byte b = buffer[position++];
                value |= (long) (b & 0x7F) << shift;
                if ((b & 0x80) == 0) return value;
            }
            throw new IllegalArgumentException("varint too long");
        }

        private void skip(int bytes) {
            if (bytes > end - position) throw new IllegalArgumentException("truncated field");
            position += bytes;
        }
    }
}
