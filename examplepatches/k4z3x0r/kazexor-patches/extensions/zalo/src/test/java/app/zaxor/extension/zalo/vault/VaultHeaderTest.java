/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.vault;

import java.security.GeneralSecurityException;
import org.junit.Test;
import static org.junit.Assert.*;

public class VaultHeaderTest {
    @Test public void generatedCheckIsAcceptedButTruncatedValuesFail() throws Exception {
        byte[] check = VaultKeys.keyCheck(new byte[32]);
        VaultKeys.validateHeader(new byte[16], check);
        for (int length : new int[]{0, 15, 17, 32}) {
            assertThrows(GeneralSecurityException.class, () -> VaultKeys.validateHeader(new byte[length], check));
            assertThrows(GeneralSecurityException.class, () -> VaultKeys.validateHeader(new byte[16], new byte[length]));
        }
    }

    @Test public void endpointBindingStripsTrailingSlashes() {
        assertEquals("https://example.org", VaultConfig.normalizeEndpoint(" https://example.org/// "));
    }
}
