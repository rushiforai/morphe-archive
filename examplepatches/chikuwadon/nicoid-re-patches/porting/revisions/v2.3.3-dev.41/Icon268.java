package e.e.a;
/** Exact existing supported symbol set, without per-call array/list allocation. */
public final class Icon268 {
    private Icon268(){}
    private static boolean supported(String n){
        return "play".equals(n)||"pause".equals(n)||"prev".equals(n)||"next".equals(n)
            ||"popup".equals(n)||"repeaton".equals(n)||"repeatoff".equals(n)
            ||"commenton".equals(n)||"commentoff".equals(n)||"commentpost".equals(n)
            ||"info".equals(n)||"fullscreen".equals(n)||"fullscreenoff".equals(n)
            ||"fullscreenon".equals(n)||"exitfullscreen".equals(n)||"close".equals(n);
    }
}
