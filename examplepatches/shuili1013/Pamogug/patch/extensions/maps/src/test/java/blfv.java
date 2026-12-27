import tw.maps.ZoneRouteLine;

/** Stands in for Maps' table of styles, with the hooks in it as ZoneRouteColour.kt puts them there. */
public class blfv {
    public blgw only;

    public blgw b(int number) {
        Object ours = ZoneRouteLine.style(this, number);
        if (ours != null) return (blgw) ours;
        return number == 7 || number == 11 ? only : null;
    }

    public blgw e(int number, CharSequence variants, Runnable by) {
        Object ours = ZoneRouteLine.style(this, number, variants, by);
        return ours != null ? (blgw) ours : b(number);
    }
}
