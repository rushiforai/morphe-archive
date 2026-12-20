package dev.jason.gboardpatches.extension.lanftp;
import org.junit.*;
import java.util.*;
import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpCredentialPolicy;
import static org.junit.Assert.*;
public final class LanFtpCredentialPolicyTest {
    @Test public void fixedAccountUsesSixLowercaseLetters() {
        assertEquals("gboard", LanFtpCredentialPolicy.USERNAME); assertTrue(LanFtpCredentialPolicy.isValidPassword("abcdef"));
        assertFalse(LanFtpCredentialPolicy.isValidPassword("abcde")); assertFalse(LanFtpCredentialPolicy.isValidPassword("abcdefg"));
        assertFalse(LanFtpCredentialPolicy.isValidPassword("abc1ef")); assertFalse(LanFtpCredentialPolicy.isValidPassword("ABCDEF"));
    }
    @Test public void generatedPasswordsMatchThePolicyAndVary() {
        Set<String> values = new HashSet<>();
        for (int index = 0; index < 32; index++) {
            String password = LanFtpCredentialPolicy.newPassword();
            assertTrue(password.matches("[a-z]{6}"));
            values.add(password);
        }
        assertTrue(values.size() > 1);
    }
}
