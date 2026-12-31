package app.morphe.extension.maps.patches;

import java.io.ByteArrayOutputStream;

/**
 * The car model for a car without a usable table of BYD's: Google's demo car with this car's battery and a rolling
 * resistance scaled to its own average consumption. The same as Maps Car's fallback model before it has learned.
 */
final class BydSimpleModel {
    // Google's demo car: mass (kg), peak motor power and maximum charging rate (W).
    private static final int MASS_KG = 2154, PEAK_MOTOR_POWER_W = 170000, MAX_CHARGING_RATE_W = 155000;
    private static final double ROLLING_N = 160, DRAG_N = 0.35;
    /**
     * kWh/100 km Maps plans for that road load: 5758 Wh for a route of 68.737 km with the demo car, and 1.42 times as
     * much for a model sent as a car's own (both measured on a Dolphin). The drag stays Google's, so an average driven
     * in town does not multiply the air drag of a motorway.
     */
    private static final double PLANNED_KWH_PER_100_KM = 5758.0 * 100 / 68737 * 1.42;
    private static final double DEFAULT_CONSUMPTION = 13;

    private BydSimpleModel() {
    }

    /** The car's recent average when it is within a quarter of the total one, else the total, else a small car's. */
    static double consumption(double recent, double total) {
        boolean recentKnown = recent >= 6 && recent <= 40, totalKnown = total >= 6 && total <= 40;
        if (recentKnown && (!totalKnown || Math.abs(recent - total) <= total / 4)) return recent;
        return totalKnown ? total : DEFAULT_CONSUMPTION;
    }

    /** {@code factor} multiplies the whole road load. */
    static byte[] encode(int energyWh, int capacityWh, double consumption, double factor) {
        ByteArrayOutputStream vehicle = new ByteArrayOutputStream();
        BydVehicleEnergyFile.writeMessage(vehicle, 2, number(MASS_KG));
        BydVehicleEnergyFile.writeMessage(vehicle, 3, number(energyWh));
        BydVehicleEnergyFile.writeMessage(vehicle, 4, number(capacityWh));
        BydVehicleEnergyFile.writeVarintField(vehicle, 9, PEAK_MOTOR_POWER_W);
        BydVehicleEnergyFile.writeVarintField(vehicle, 10, MAX_CHARGING_RATE_W);
        ByteArrayOutputStream road = new ByteArrayOutputStream();
        BydVehicleEnergyFile.writeMessage(road, 1, force(ROLLING_N * (consumption / PLANNED_KWH_PER_100_KM) * factor));
        BydVehicleEnergyFile.writeMessage(road, 2, force(0));
        BydVehicleEnergyFile.writeMessage(road, 3, force(DRAG_N * factor));
        ByteArrayOutputStream model = new ByteArrayOutputStream();
        BydVehicleEnergyFile.writeMessage(model, 1, vehicle.toByteArray());
        BydVehicleEnergyFile.writeMessage(model, 2, road.toByteArray());
        return model.toByteArray();
    }

    private static byte[] number(int value) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        BydVehicleEnergyFile.writeVarintField(out, 1, value);
        return out.toByteArray();
    }

    private static byte[] force(double value) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        BydVehicleEnergyFile.writeFloat(out, 1, (float) value);
        return out.toByteArray();
    }
}
