// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import app.reseam.runtime.Export;
import java.io.InputStream;

/**
 * rif's album task, which Fix Imgur makes implement this with a public call of its own protected parser.
 * Reseam's patch repeats the method's name and signature, which its build doesn't check: change both.
 */
@Export
public interface AlbumParser {
    /** The task's parse of an album response, which throws for one it can't read. */
    Object parseImgurAlbum(InputStream album) throws Exception;
}
