/** Stands in for Maps' kinds of maps, which tw.maps.ZoneRouteLine reaches by name. */
public enum blfw {
    DAY(0xFFE1E1E1, false), NIGHT(0xFF131C27, true), SATELLITE(0xFF131C27, false);

    public final int L;
    public final boolean O;

    blfw(int ground, boolean dark) { L = ground; O = dark; }
}
