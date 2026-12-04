// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import static org.junit.Assert.assertSame;

import com.google.android.exoplayer2.upstream.DataSource;
import org.junit.Test;

public class RedgifsTest {
    @Test
    public void leavesTheAppsVideoSourcesAloneWhenOff() {
        DataSource.Factory upstream = () -> null;
        assertSame(upstream, Redgifs.autoplay(upstream));
    }
}
