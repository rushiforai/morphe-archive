package app.variablenine.archive.core;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Asking the app whether it shows mature content, the way the patched app lets itself be asked. */
public class ViewerTest {

    /** Stands in for the app's keeper of settings: a method with a name that means nothing. */
    public static class Keeper {
        volatile boolean shown;
        volatile int asked;

        public final boolean j() {
            asked++;
            return shown;
        }

        /** Other methods without parameters, as the app's object has many. */
        public final boolean g() {
            throw new AssertionError("not this one");
        }

        public final String k() {
            return "true";
        }

        public final boolean broken() {
            throw new IllegalStateException("the app's own failure");
        }

        private boolean hidden() {
            return true;
        }
    }

    /** The app's object can be of a class that is built on the one the patch found. */
    public static final class Later extends Keeper {
    }

    @Before
    public void setUp() {
        Viewer.reset();
    }

    @After
    public void tearDown() {
        Viewer.reset();
    }

    @Test
    public void theAppsOwnMethodAnswersEveryTimeItIsAsked() {
        Keeper keeper = new Keeper();
        Viewer.keeper(keeper, "j");
        assertFalse(Viewer.mature());
        keeper.shown = true;
        assertTrue(Viewer.mature());
        keeper.shown = false;
        assertFalse(Viewer.mature());
        // Nothing is remembered between pages: the setting can change at any time.
        assertTrue(keeper.asked == 3);
    }

    @Test
    public void withNobodyToAskTheAnswerIsNo() {
        assertFalse(Viewer.mature());
        Viewer.keeper(null, "j");
        assertFalse(Viewer.mature());
        Viewer.keeper(new Keeper(), null);
        assertFalse(Viewer.mature());
        Viewer.keeper(new Keeper(), "");
        assertFalse(Viewer.mature());
    }

    @Test
    public void aMethodThatIsNotThereOrAnswersSomethingElseIsANo() {
        Keeper keeper = new Keeper();
        keeper.shown = true;
        Viewer.keeper(keeper, "no_such_method");
        assertFalse(Viewer.mature());
        // Text that reads "true" is not a yes.
        Viewer.keeper(keeper, "k");
        assertFalse(Viewer.mature());
        Viewer.keeper(keeper, "j");
        assertTrue(Viewer.mature());
    }

    @Test
    public void aFailureOfTheAppsOwnMethodIsANoAndGoesNoFurther() {
        Keeper keeper = new Keeper();
        keeper.shown = true;
        Viewer.keeper(keeper, "broken");
        assertFalse(Viewer.mature());
    }

    @Test
    public void theMethodIsFoundInTheClassTheObjectsClassIsBuiltOn() {
        Later keeper = new Later();
        keeper.shown = true;
        Viewer.keeper(keeper, "j");
        assertTrue(Viewer.mature());
    }

    @Test
    public void aMethodThatIsNotOpenToEverybodyIsAskedAllTheSame() {
        Viewer.keeper(new Keeper(), "hidden");
        assertTrue(Viewer.mature());
    }

    @Test
    public void theKeeperThatWasMadeLastIsTheOneThatIsAsked() {
        Keeper first = new Keeper();
        first.shown = true;
        Keeper second = new Keeper();
        Viewer.keeper(first, "j");
        Viewer.keeper(second, "j");
        assertFalse(Viewer.mature());
        second.shown = true;
        first.shown = false;
        assertTrue(Viewer.mature());
    }

    @Test
    public void aKeeperTheAppThrewAwayIsNotHeldOnTo() throws Exception {
        Viewer.keeper(new Keeper(), "j");
        // Nothing else holds it. Once it is collected there is nobody to ask, and the answer is no.
        for (int i = 0; i < 50; i++) {
            System.gc();
            Thread.sleep(20);
            if (!Viewer.held()) break;
        }
        assertFalse("still held after the app let go of it", Viewer.held());
        assertFalse(Viewer.mature());
    }
}
