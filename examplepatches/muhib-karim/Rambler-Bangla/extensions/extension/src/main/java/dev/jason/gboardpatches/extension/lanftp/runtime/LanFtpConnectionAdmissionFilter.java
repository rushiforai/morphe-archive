package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

final class LanFtpConnectionAdmissionFilter {
    private final int capacity;
    private final AtomicInteger active = new AtomicInteger();

    LanFtpConnectionAdmissionFilter(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("capacity must be positive");
        this.capacity = capacity;
    }

    boolean accept(LanFtpSession session) {
        if (session == null || !reserve()) return false;
        Admission admission = new Admission(this);
        if (!session.attachAdmission(admission)) { admission.release(); return false; }
        return true;
    }

    Admission tryAcquire() { return reserve() ? new Admission(this) : null; }
    int activeCount() { return active.get(); }

    static void release(LanFtpSession session) {
        Admission admission = session == null ? null : session.detachAdmission();
        if (admission != null) admission.release();
    }

    private boolean reserve() {
        while (true) {
            int cur = active.get();
            if (cur >= capacity) return false;
            if (active.compareAndSet(cur, cur + 1)) return true;
        }
    }

    static final class Admission {
        private final LanFtpConnectionAdmissionFilter owner;
        private final AtomicBoolean released = new AtomicBoolean();
        private Admission(LanFtpConnectionAdmissionFilter owner) { this.owner = owner; }
        void release() { if (released.compareAndSet(false, true)) owner.active.decrementAndGet(); }
    }
}
