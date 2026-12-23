// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.rifisfun.imgur;

import app.reseam.runtime.Export;
import java.io.InputStream;

/** rif's album task, given by the patch a public call of its own album parser. */
@Export
public interface AlbumParser {
    /** The task's parse of an album response, which throws for one it can't read. */
    Object parseImgurAlbum(InputStream album) throws Exception;
}
