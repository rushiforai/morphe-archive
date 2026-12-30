package app.ch4s3r.extension.oebb;

import app.ch4s3r.extension.oebb.storage.ReservationRideEntry;

public final class ReservationRide {
    public final String category;
    public final String number;
    public final long fromStation;
    public final long toStation;
    public final String departure;
    public final long originStation;
    public final String originDeparture;
    public final long destinationStation;

    public ReservationRide(String category, String number, long fromStation, long toStation, String departure,
                           long originStation, String originDeparture, long destinationStation) {
        this.category = category;
        this.number = number;
        this.fromStation = fromStation;
        this.toStation = toStation;
        this.departure = departure;
        this.originStation = originStation;
        this.originDeparture = originDeparture;
        this.destinationStation = destinationStation;
    }

    public ReservationRideEntry toEntry() {
        return ReservationRideEntry.newBuilder()
                .setCategory(category)
                .setNumber(number)
                .setFromStation(fromStation)
                .setToStation(toStation)
                .setDeparture(departure)
                .setOriginStation(originStation)
                .setOriginDeparture(originDeparture)
                .setDestinationStation(destinationStation)
                .build();
    }

    public static ReservationRide fromEntry(ReservationRideEntry entry) {
        return new ReservationRide(entry.getCategory(), entry.getNumber(), entry.getFromStation(), entry.getToStation(),
                entry.getDeparture(), entry.getOriginStation(), entry.getOriginDeparture(), entry.getDestinationStation());
    }
}
