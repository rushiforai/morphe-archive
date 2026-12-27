/** Stand-in for Maps' builder of messages. */
public class cnqz {
    public cnrh instance;

    cnqz(cnrh of) { instance = of; }

    public void copyOnWrite() { instance = instance.fresh(); }

    public cnrh build() { return instance; }
}
