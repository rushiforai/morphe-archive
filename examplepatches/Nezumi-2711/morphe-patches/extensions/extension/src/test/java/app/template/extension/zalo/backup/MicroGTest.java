package app.template.extension.zalo.backup;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MicroGTest {
    @Test
    public void newMicroGWinsAndIsTheDefault() {
        assertEquals("app.morphe.android.gms", MicroG.choose(true, true));
        assertEquals("app.morphe.android.gms", MicroG.choose(true, false));
        assertEquals("app.morphe.android.gms", MicroG.choose(false, false));
    }

    @Test
    public void oldMicroGIsUsedAlone() {
        assertEquals("app.revanced.android.gms", MicroG.choose(false, true));
    }

    @Test
    public void accountTypeFollowsThePackage() {
        assertEquals("app.morphe", MicroG.accountTypeOf(MicroG.PACKAGE));
        assertEquals("app.revanced", MicroG.accountTypeOf(MicroG.OLD_PACKAGE));
    }
}
