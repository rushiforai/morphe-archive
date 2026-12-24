package app.morphe.extension.mapsautomotive.patches;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** The battery card's range estimates. Independent of Maps' route, arrival settings and safety margin. */
final class BydSpeedRange {
    static final int COLUMNS = 5;
    private static final int MAX_FILES = 16, MAX_SAMPLES = 2048;
    private static final int MIN_RUN_01KM = 40, MIN_TOTAL_01KM = 300, MIN_RUNS = 3;
    private static final double MAX_DEVIATION = 8, NEAR_KMH = 2.5;

    private final long[] wh = new long[COLUMNS], distance01km = new long[COLUMNS];
    private final int[] runs = new int[COLUMNS];
    /** The columns are 50 to 70 mph, else 80 to 120 km/h. */
    final boolean miles;

    BydSpeedRange(boolean miles) {
        this.miles = miles;
    }

    /** A column's speed as its header shows it. */
    static int shownSpeed(int column, boolean miles) {
        return miles ? 50 + 5 * column : 80 + 10 * column;
    }

    /** The same speed in km/h. */
    static double speed(int column, boolean miles) {
        return miles ? shownSpeed(column, true) * MapsUnits.KM_PER_MILE : shownSpeed(column, false);
    }

    // Subtract a percentage of full usable capacity, not of the energy left. The displayed SOC can
    // already be at the selected level while the car still reports a fraction of a percent above it.
    static int availableWh(int energyWh, int capacityWh, long displayedSoc, int target) {
        if (displayedSoc <= target || energyWh <= 0) return 0;
        return Math.max(0, energyWh - Math.round(capacityWh * target / 100f));
    }

    // Read only when the card is opened, off the UI and battery threads. A continuous stretch can cross files.
    static BydSpeedRange read(File dir, long fromWall, boolean miles) throws IOException {
        BydSpeedRange result = new BydSpeedRange(miles);
        List<File> files = BydDriveLog.recordFiles(dir);
        List<BydDriveLog.Sample> stretch = new ArrayList<>();
        for (int i = Math.max(0, files.size() - MAX_FILES); i < files.size(); i++) {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(
                    new FileInputStream(files.get(i)), StandardCharsets.UTF_8))) {
                for (String line; (line = in.readLine()) != null; ) {
                    if (!line.startsWith("S,")) continue;
                    BydDriveLog.Sample s = BydDriveLog.parseSample(line);
                    boolean valid = s != null && s.wall > fromWall && s.mileage01km >= 0
                            && s.energyWh >= 0 && s.energyWh <= 150000 && s.speedKmh >= 0 && s.speedKmh <= 282;
                    if (!stretch.isEmpty() && (!valid || stretch.size() >= MAX_SAMPLES
                            || !continuous(stretch.get(stretch.size() - 1), s))) {
                        result.collect(stretch);
                        stretch.clear();
                    }
                    if (valid) stretch.add(s);
                }
            }
        }
        result.collect(stretch);
        return result;
    }

    private static boolean continuous(BydDriveLog.Sample a, BydDriveLog.Sample b) {
        long ms = BydDriveLog.interval(a, b);
        long metres = (b.mileage01km - a.mileage01km) * 100L;
        return ms > 0 && ms <= 30000 && b.wall > a.wall && b.elapsed > a.elapsed && b.speedKmh > 20
                && metres >= 0 && metres <= 282 * ms / 3600.0 + 200
                && b.energyWh - a.energyWh <= 300 && a.energyWh - b.energyWh <= 200 * ms / 3600.0 + 200;
    }

    // A sample's speed describes the step ending there. Take the longest steady run, then start at its end.
    // For a short attempt slide the start forward one sample, so an acceleration does not eat the next run.
    private void collect(List<BydDriveLog.Sample> stretch) {
        for (int i = 0; i + 1 < stretch.size(); ) {
            BydDriveLog.Sample start = stretch.get(i);
            double sum = 0, min = Double.POSITIVE_INFINITY, max = 0, mean = 0;
            int end = i;
            for (int j = i + 1; j < stretch.size(); j++) {
                double speed = stretch.get(j).speedKmh;
                min = Math.min(min, speed);
                max = Math.max(max, speed);
                sum += speed;
                double nextMean = sum / (j - i);
                if (max - nextMean > MAX_DEVIATION || nextMean - min > MAX_DEVIATION) break;
                end = j;
                mean = nextMean;
            }
            BydDriveLog.Sample last = stretch.get(end);
            int distance = last.mileage01km - start.mileage01km;
            if (distance < MIN_RUN_01KM) {
                i++;
                continue;
            }
            i = end;
            double first = speed(0, miles);
            int column = (int) Math.round((mean - first) / (speed(1, miles) - first));
            if (column < 0 || column >= COLUMNS || Math.abs(mean - speed(column, miles)) > NEAR_KMH) continue;
            double km = distance / 10.0;
            double expected = mean * (last.elapsed - start.elapsed) / 3600000.0;
            int used = start.energyWh - last.energyWh;
            if (Math.abs(expected - km) > km * 0.2 || used < 30 * km || used > 600 * km) continue;
            wh[column] += used;
            distance01km[column] += distance;
            runs[column]++;
        }
    }

    // Pool the energy and odometer differences before dividing: the battery reports in 100 Wh steps.
    double measuredWhKm(int column) {
        return runs[column] >= MIN_RUNS && distance01km[column] >= MIN_TOTAL_01KM
                ? wh[column] * 10.0 / distance01km[column] : Double.NaN;
    }

    // One steady kilometre on level ground, after warm-up. Use the car's own auxiliary power if available.
    double modelWhKm(int column, BydVehicleEnergyFile.Predictor predictor, int outsideC, double auxW,
                     int energyWh, int capacityWh) {
        double kmh = speed(column, miles);
        BydModelParts.Parts p = predictor.parts(kmh, kmh, 3600.0 / kmh, 0, 3600, outsideC, energyWh, capacityWh);
        return auxW >= 0 ? p.withScales(1, 1, 1, 1, auxW) : p.totalWh;
    }

    /** The distance [energyWh] gives in whole km, or miles; -1 without a plausible rate. */
    int distance(int energyWh, double whKm) {
        if (energyWh < 0 || !(whKm >= 30 && whKm <= 600)) return -1;
        return (int) Math.round(energyWh / (miles ? whKm * MapsUnits.KM_PER_MILE : whKm));
    }
}
