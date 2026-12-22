import java.util.concurrent.Executor;
import java.util.concurrent.Future;

/** Test-only stand-in for the VPN app's default-package jpo task interface. */
public interface jpo extends Future<Object> {
    void c(Runnable runnable, Executor executor);
}
