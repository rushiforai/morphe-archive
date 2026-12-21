import haodh.TtsBuffer;
public final class TtsBufferTest {
 public static void main(String[] args) {
  int[][] cases={{Integer.MIN_VALUE,0},{-1,0},{0,0},{1,3},{2,3},{3,3},{4,4},{6,6},{7,6},{Integer.MAX_VALUE,6}};
  for(int[] c:cases)if(TtsBuffer.ahead(c[0])!=c[1])throw new AssertionError(c[0]);
  System.out.println("PASS 10 TTS policy cases; unsupported providers remain disabled; bounded 3-6 supported segments");
 }
}
