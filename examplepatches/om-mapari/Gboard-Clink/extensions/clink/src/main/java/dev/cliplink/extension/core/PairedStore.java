package dev.cliplink.extension.core;

import java.util.List;

/** The list of paired desktops. Implementations must be thread safe. */
public interface PairedStore {
    /** A snapshot of all paired desktops. */
    List<PairedDesktop> list();

    /** Adds a desktop. An entry with the same desktop ID is replaced. */
    void add(PairedDesktop desktop);

    /** Removes the desktop with this ID. Returns true when an entry was removed. */
    boolean remove(String desktopId);

    /**
     * Updates the name of an existing entry only if {@code desktopId} is still present with
     * {@code expectedFingerprint}. Never reinserts a removed entry.
     *
     * @return the resulting entry if present and matching, or {@code null} otherwise
     */
    default PairedDesktop updateNameIfPresent(String desktopId, String expectedFingerprint, String newName) {
        for (PairedDesktop d : list()) {
            if (d.desktopId.equals(desktopId) && d.fingerprint.equals(expectedFingerprint)) {
                PairedDesktop updated = new PairedDesktop(d.desktopId, newName, d.fingerprint, d.pairedAtMs);
                if (!d.name.equals(newName)) {
                    add(updated);
                }
                return updated;
            }
        }
        return null;
    }
}
