package fixture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
public final class DonguriPatrolLockFixture extends Thread {
    private final Object monitor;
    private volatile String waiter = "";
    public String waiter() { return waiter; }
    private final CountDownLatch entered = new CountDownLatch(1);
    public DonguriPatrolLockFixture(Object monitor) { this.monitor = monitor; }
    public boolean awaitLock() throws InterruptedException { return entered.await(2, TimeUnit.SECONDS); }
    public void run() {
        synchronized (monitor) {
            entered.countDown();
            try {
                Thread.sleep(650);
                for (Thread candidate : Thread.getAllStackTraces().keySet()) {
                    if (candidate.getState() != Thread.State.BLOCKED) continue;
                    for (StackTraceElement frame : candidate.getStackTrace()) {
                        if (frame.getClassName().equals("o.getLabel") && frame.getMethodName().equals("j")) {
                            waiter = candidate.getName();
                        }
                    }
                }
                Thread.sleep(1050);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
