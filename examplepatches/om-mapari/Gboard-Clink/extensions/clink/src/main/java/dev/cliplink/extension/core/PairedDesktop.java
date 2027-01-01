package dev.cliplink.extension.core;

/** A desktop that the user paired with this phone. The fingerprint is the pinned trust anchor. */
public final class PairedDesktop {
    public final String desktopId;
    public final String name;
    /** SHA-256 of the desktop leaf certificate (DER), 64 lowercase hex characters. */
    public final String fingerprint;
    public final long pairedAtMs;

    public PairedDesktop(String desktopId, String name, String fingerprint, long pairedAtMs) {
        this.desktopId = desktopId;
        this.name = name;
        this.fingerprint = fingerprint;
        this.pairedAtMs = pairedAtMs;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PairedDesktop)) {
            return false;
        }
        PairedDesktop o = (PairedDesktop) other;
        return pairedAtMs == o.pairedAtMs && desktopId.equals(o.desktopId) && name.equals(o.name)
                && fingerprint.equals(o.fingerprint);
    }

    @Override
    public int hashCode() {
        int h = desktopId.hashCode();
        h = 31 * h + name.hashCode();
        h = 31 * h + fingerprint.hashCode();
        h = 31 * h + (int) (pairedAtMs ^ (pairedAtMs >>> 32));
        return h;
    }

    @Override
    public String toString() {
        return "PairedDesktop(" + desktopId + ")";
    }
}
