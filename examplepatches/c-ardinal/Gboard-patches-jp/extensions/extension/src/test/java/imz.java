/** Minimal ABI fixture for the Mozc session executor: e(Input, ?, callback) sends a command. */
public final class imz {
    public final java.util.List<Object> sent = new java.util.ArrayList<Object>();
    public Object callback;

    public void e(mla input, Object unused, Object callback) {
        sent.add(input);
        this.callback = callback;
    }
}
