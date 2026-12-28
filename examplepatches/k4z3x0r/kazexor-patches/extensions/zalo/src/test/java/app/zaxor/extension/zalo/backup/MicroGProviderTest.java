package app.zaxor.extension.zalo.backup;

import static org.junit.Assert.*;
import org.junit.Test;

public class MicroGProviderTest {
    @Test public void prefersModernWhenBothAreEnabled() {
        assertSame(MicroGProvider.MORPHE, MicroGProvider.select(true, true));
        assertSame(MicroGProvider.MORPHE, MicroGProvider.select(true, false));
    }

    @Test public void fallsBackOnlyToAnEnabledProvider() {
        assertSame(MicroGProvider.REVANCED, MicroGProvider.select(false, true));
        assertNull(MicroGProvider.select(false, false));
    }

    @Test public void accountTypesAndServiceNamespacesStayPaired() {
        assertEquals("app.morphe.android.gms", MicroGProvider.MORPHE.packageName);
        assertEquals("app.morphe", MicroGProvider.MORPHE.accountType);
        assertEquals("app.revanced.android.gms", MicroGProvider.REVANCED.packageName);
        assertEquals("app.revanced", MicroGProvider.REVANCED.accountType);
    }
}
