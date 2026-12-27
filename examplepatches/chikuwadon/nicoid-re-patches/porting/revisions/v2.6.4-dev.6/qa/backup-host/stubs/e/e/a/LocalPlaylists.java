package e.e.a;
import java.util.concurrent.*;
public class LocalPlaylists {
 private static final ExecutorService WRITES=Executors.newSingleThreadExecutor();
 static void finish(){WRITES.shutdownNow();}
 static class Page {}
}
