package haodh;
import java.util.WeakHashMap;
public final class ReaderCold {
 private static final WeakHashMap<Object, double[]> entries = new WeakHashMap<>();
 public static synchronized void arm(Object reader, int chapter, Object saved, double fraction) {
  int position = -1;
  if (saved != null) try { position = saved.getClass().getField("b").getInt(saved); }
  catch (Exception error) { throw new IllegalStateException(error); }
  entries.put(reader, new double[]{chapter, position, Math.max(0, Math.min(1, fraction)), 0});
 }
 public static synchronized int position(Object reader, int chapter, int length) {
  double[] e = entries.get(reader);
  if(e == null || (int)e[0] != chapter || e[3] != 0) return -1;
  e[3] = 1;
  return e[1] >= 0 ? Math.min(length, (int)e[1]) : (int)(length * e[2]);
 }
 public static synchronized boolean shown(Object reader) {
  double[] e = entries.get(reader); return e != null && e[3] == 1;
 }
}
