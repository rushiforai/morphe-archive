package app.ch4s3r.extension.oebb;

public final class Coach {
    public final int number;
    public final double lengthInMeters;
    public final boolean isLocomotive;
    public final SeatCapacity capacity;

    public Coach(int number, double lengthInMeters, boolean isLocomotive) {
        this(number, lengthInMeters, isLocomotive, SeatCapacity.UNKNOWN);
    }

    public Coach(int number, double lengthInMeters, boolean isLocomotive, SeatCapacity capacity) {
        this.number = number;
        this.lengthInMeters = lengthInMeters;
        this.isLocomotive = isLocomotive;
        this.capacity = capacity;
    }
}
