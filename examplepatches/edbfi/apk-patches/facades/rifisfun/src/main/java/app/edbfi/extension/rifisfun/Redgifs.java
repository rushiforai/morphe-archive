// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import app.edbfi.runtime.rifisfun.redgifs.RedgifsLookup;
import app.reseam.runtime.Export;

/** Fixes rif's own Redgifs lookup, all in {@link RedgifsLookup}. */
public final class Redgifs {
    private Redgifs() {}

    /** Called by the lookup in place of its token getter: {@link RedgifsLookup#token}. */
    @Export
    public static String token(int previousStatus) {
        return RedgifsLookup.token(previousStatus);
    }

    /** Called by the lookup in place of rif's User-Agent: {@link RedgifsLookup#userAgent}. */
    @Export
    public static String userAgent() {
        return RedgifsLookup.userAgent();
    }

    /** Called first by the method that builds a gif's API path: {@link RedgifsLookup#gifId}. */
    @Export
    public static String gifId(String id) {
        return RedgifsLookup.gifId(id);
    }

    /** Called first by OkHttp's method that adds a host's pins: {@link RedgifsLookup#pins}. */
    @Export
    public static String[] pins(String host, String[] pins) {
        return RedgifsLookup.pins(host, pins);
    }
}
