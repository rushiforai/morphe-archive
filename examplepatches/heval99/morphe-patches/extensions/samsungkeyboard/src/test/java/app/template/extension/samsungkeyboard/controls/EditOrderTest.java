package app.template.extension.samsungkeyboard.controls;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The order and choice of the text editing buttons, whatever was saved, and what holding a button does. */
public class EditOrderTest {
    private static final List<EditButton> DEFAULT = Arrays.asList(EditButton.CLOSE, EditButton.START, EditButton.LEFT,
            EditButton.RIGHT, EditButton.END, EditButton.SELECT, EditButton.SELECT_ALL, EditButton.COPY, EditButton.PASTE);
    /** What the later buttons (Undo and Redo of 2026-12-26, Change case of 2026-12-27) add to an order that does not name them. */
    private static final String NEW = ",-undo,-redo,-change_case";

    @Test
    public void withoutASavedOrderTheRowIsAsItWas() {
        assertEquals(DEFAULT, EditOrder.parse(null).visible());
        assertEquals("close,start,left,right,end,select,select_all,copy,paste" + NEW, EditOrder.parse(null).format());
    }

    @Test
    public void textWithNothingUsableIsTheDefault() {
        for (String bad : new String[] {"", " ", ",,,", "-", "--copy", "COPY", "0;1;2", "{\"order\":[]}", "cut,later", "\u0000", "- copy"}) {
            assertEquals(bad, DEFAULT, EditOrder.parse(bad).visible());
        }
    }

    @Test
    public void anOrderSurvivesSaving() {
        EditOrder order = EditOrder.parse("paste,copy,-select_all,select,-end,right,left,start,close");
        assertEquals(Arrays.asList(EditButton.PASTE, EditButton.COPY, EditButton.SELECT, EditButton.RIGHT, EditButton.LEFT,
                EditButton.START, EditButton.CLOSE), order.visible());
        assertFalse(order.isShown(EditButton.END));
        // The new buttons follow Paste, their usual neighbour, but stay out of sight.
        assertEquals("paste" + NEW + ",copy,-select_all,select,-end,right,left,start,close", order.format());
        assertEquals(order.visible(), EditOrder.parse(order.format()).visible());
    }

    /** Orders as the versions before 2026-12-26 saved them: the row looks the same afterwards. */
    @Test
    public void undoAndRedoStayHiddenUntilTheyAreTicked() {
        for (String saved : new String[] {null, "close,start,left,right,end,select,select_all,copy,paste",
                "paste,copy,close,-start,left,right,end,select,select_all"}) {
            EditOrder order = EditOrder.parse(saved);
            assertFalse(saved, order.visible().contains(EditButton.UNDO));
            assertFalse(saved, order.visible().contains(EditButton.REDO));
        }
        EditOrder order = EditOrder.parse(null);
        order.show(EditButton.UNDO, true);
        assertEquals("close,start,left,right,end,select,select_all,copy,paste,undo,-redo,-change_case", order.format());
        assertEquals(order.visible(), EditOrder.parse(order.format()).visible());
        // A place the user gave them stays.
        assertEquals(Arrays.asList(EditButton.UNDO, EditButton.REDO, EditButton.CLOSE),
                EditOrder.parse("undo,redo,close").visible().subList(0, 3));
    }

    /** An order saved by the version with Undo and Redo does not change by itself either. */
    @Test
    public void changeCaseStaysHiddenUntilItIsTicked() {
        for (String saved : new String[] {null, "close,start,left,right,end,select,select_all,copy,paste,undo,redo", "redo,close,-undo"}) {
            assertFalse(saved, EditOrder.parse(saved).visible().contains(EditButton.CHANGE_CASE));
        }
        assertTrue(EditOrder.parse("close,change_case").visible().contains(EditButton.CHANGE_CASE));
    }

    @Test
    public void theWayOutAlwaysStays() {
        EditOrder order = EditOrder.parse("-paste,-copy,-select_all,-select,-end,-right,-left,-start,-close");
        assertEquals(Arrays.asList(EditButton.CLOSE), order.visible());
        order.show(EditButton.CLOSE, false);
        assertTrue(order.isShown(EditButton.CLOSE));
        // Also when the text does not name it.
        assertTrue(EditOrder.parse("copy,paste").visible().contains(EditButton.CLOSE));
    }

    @Test
    public void unknownAndRepeatedIdsAreSkippedAndMissingButtonsComeBackAtTheirPlace() {
        // An id of a newer version, a repeated one (the first counts) and spaces.
        EditOrder order = EditOrder.parse("copy, close ,later,-left,start,left,copy,paste");
        assertFalse(order.isShown(EditButton.LEFT));
        assertEquals("copy,close,-left,right,end,select,select_all,start,paste" + NEW, order.format());
        // A cut off text keeps what it still says.
        assertEquals("close,start,left,right,end,select,select_all,paste" + NEW + ",copy", EditOrder.parse("select_all,paste,copy,le").format());
    }

    @Test
    public void everyOrderHoldsEveryButtonOnce() {
        for (String saved : new String[] {null, "copy", "end,end,end", "-start,x,paste", "close,-close"}) {
            List<EditButton> all = EditOrder.parse(saved).all();
            assertEquals(saved, EditButton.values().length, all.size());
            assertEquals(saved, EnumSet.allOf(EditButton.class), EnumSet.copyOf(all));
        }
    }

    @Test
    public void aButtonMovesOnePlaceAndStopsAtTheEnds() {
        EditOrder order = EditOrder.parse(null);
        assertTrue(order.move(EditButton.COPY, -1));
        assertTrue(order.move(EditButton.CLOSE, 1));
        assertEquals("start,close,left,right,end,select,copy,select_all,paste" + NEW, order.format());
        assertFalse(order.move(EditButton.START, -1));
        assertFalse(order.move(EditButton.CHANGE_CASE, 1));
        assertEquals("start,close,left,right,end,select,copy,select_all,paste" + NEW, order.format());
    }

    @Test
    public void hidingKeepsThePlace() {
        EditOrder order = EditOrder.parse(null);
        order.show(EditButton.LEFT, false);
        assertEquals("close,start,-left,right,end,select,select_all,copy,paste" + NEW, order.format());
        order.show(EditButton.LEFT, true);
        assertEquals(DEFAULT, order.visible());
    }

    @Test
    public void onlyTheArrowsRepeatSoEveryOtherButtonCanShowItsName() {
        for (EditButton button : EditButton.values()) {
            assertEquals(button.id, button == EditButton.LEFT || button == EditButton.RIGHT, button.repeats());
        }
    }

    @Test
    public void iconsWithoutTextAreNeverMirrored() {
        for (EditButton button : EnumSet.of(EditButton.CLOSE, EditButton.START, EditButton.LEFT, EditButton.RIGHT, EditButton.END,
                EditButton.SELECT_ALL, EditButton.COPY, EditButton.UNDO, EditButton.REDO, EditButton.CHANGE_CASE)) {
            assertFalse(button.id, button.mirrors());
        }
        assertTrue(EditButton.SELECT.mirrors());
    }

    @Test
    public void idsAreDifferentAndFitTheSavedText() {
        Set<String> ids = new HashSet<>();
        for (EditButton button : EditButton.values()) {
            assertTrue(button.id, button.id.matches("[a-z_]+"));
            assertTrue(button.id, ids.add(button.id));
            assertEquals(button, EditButton.of(button.id));
        }
    }
}
