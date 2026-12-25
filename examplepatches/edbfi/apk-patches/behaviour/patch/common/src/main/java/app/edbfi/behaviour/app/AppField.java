// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.app;

/**
 * A field of the app, by its name in the one build the patches support. An {@link AppMethod} of the same patch proves
 * the build; both editions check that the field is there.
 */
public final class AppField {
    /** The class, as smali writes a type. */
    public final String owner;
    public final String name;
    public final String type;

    public AppField(String smali) {
        int arrow = smali.indexOf("->");
        int colon = smali.indexOf(':');
        if (!smali.startsWith("L") || arrow < 0 || colon < arrow) throw new IllegalArgumentException("Not a field: " + smali);
        this.owner = smali.substring(0, arrow);
        this.name = smali.substring(arrow + 2, colon);
        this.type = smali.substring(colon + 1);
    }

    /** The field as smali names it in a read or write. */
    @Override
    public String toString() {
        return owner + "->" + name + ":" + type;
    }
}
