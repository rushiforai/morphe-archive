// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import org.junit.Test;

public class AppMethodTest {
    private static final String METHOD = "La/b;->c([Ljava/lang/String;I)Landroid/net/Uri;";

    private static AppMethod.Code code(String sourceFile, List<String> literals, List<String> classLiterals) {
        return new AppMethod.Code() {
            @Override
            public String sourceFile() {
                return sourceFile;
            }

            @Override
            public Collection<String> literals() {
                return literals;
            }

            @Override
            public Collection<String> classLiterals() {
                return classLiterals;
            }
        };
    }

    @Test
    public void readsAMethodAsSmaliWritesIt() {
        AppMethod method = AppMethod.kept(METHOD);
        assertEquals("La/b;", method.owner);
        assertEquals("c", method.name);
        assertEquals("([Ljava/lang/String;I)Landroid/net/Uri;", method.prototype);
        assertEquals(METHOD, method.toString());
        assertEquals("La/b;->d:[I", new AppField("La/b;->d:[I").toString());
    }

    @Test
    public void refusesAnotherMethodOfTheSameName() {
        AppMethod.Code code = code("Login.java", Arrays.asList("own", "too"), Arrays.asList("own", "too", "other"));
        assertNull(AppMethod.kept(METHOD).problem(code));
        assertNull(AppMethod.holding(METHOD, "own", "too").problem(code));
        assertNotNull(AppMethod.holding(METHOD, "own", "other").problem(code));
        assertNull(AppMethod.beside(METHOD, "own", "other").problem(code));
        assertNotNull(AppMethod.beside(METHOD, "missing").problem(code));
        assertNull(AppMethod.from("Login.java", METHOD).problem(code));
        assertNotNull(AppMethod.from("Login.java", METHOD, "other").problem(code));
        assertNotNull(AppMethod.from("Logout.java", METHOD).problem(code));
        assertNotNull(AppMethod.from("Login.java", METHOD).problem(code(null, Arrays.asList(), Arrays.asList())));
    }
}
