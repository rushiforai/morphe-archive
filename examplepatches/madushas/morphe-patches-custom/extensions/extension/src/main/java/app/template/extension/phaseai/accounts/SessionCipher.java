package app.template.extension.phaseai.accounts;

import java.io.IOException;
import java.security.GeneralSecurityException;

/** Encrypts one saved account snapshot under the account id as associated data. */
public interface SessionCipher {
    byte[] encrypt(String accountId, String payload) throws IOException, GeneralSecurityException;

    String decrypt(String accountId, byte[] stored) throws IOException, GeneralSecurityException;
}
