package app.template.extension.samsungkeyboard.controls;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

/** Which chips a copied text is shown under. */
public class ClipFiltersTest {
    private static final int TEXT = ClipFilters.TEXT;
    private static final int PHONE = TEXT | ClipFilters.PHONE;
    private static final int WEBSITE = TEXT | ClipFilters.WEBSITE;
    private static final int EMAIL = TEXT | ClipFilters.EMAIL;

    private static void all(int kinds, String... texts) {
        for (String text : texts) assertEquals(text, kinds, ClipFilters.kinds(text));
    }

    @Test
    public void phoneNumbers() {
        all(PHONE, "12345678", "+45 12 34 56 78", "(212) 555-0123", "212.555.0123", "Tlf.12345678", "Tel:+4512345678", "070 123 45 67",
                "call 12 34 56 78, thanks", "01.23.45.67.89", "0049 (0)30 123456", "12345678.");
    }

    @Test
    public void numbersThatAreNoPhone() {
        all(TEXT, "123456", "2026-12-27", "27.12.2026", "2026-12-27 14:30", "27-12-2026 14.30", "192.168.100.100", "12345.6789", "1.000.000",
                "1.234.567,00", "1 000 000 kr", "4111 1111 1111 1111", "1 2 3 4 5 6 7 8", "AB12345678", "550e8400-e29b-41d4-a716-446655440000",
                "#12345678", "12:34:56.789012");
    }

    @Test
    public void websites() {
        all(WEBSITE, "https://example.com/a?id=12345678", "http://localhost:8080", "see www.example.xyz", "example.com", "Example.DK/about",
                "sub.example.co.uk", "(example.org)", "example.no", "www.Example.IT", "youtu.be/abc");
        all(TEXT, "e.g. this", "version 1.2.3", "file.txt", "Hello.World", "www", "https://", "example.company", "Thank you.It was good", "Done.No more");
    }

    @Test
    public void emails() {
        all(EMAIL, "name@example.com", "First.Last+tag@mail.example.co.uk", "write to <name@example.com>.");
        all(TEXT, "@name", "name@", "a @ b");
    }

    @Test
    public void aTextCanHaveSeveralKinds() {
        assertEquals(PHONE | WEBSITE | EMAIL, ClipFilters.kinds("name@example.com, +45 12 34 56 78, https://example.org"));
    }

    @Test
    public void nothingToSort() {
        all(TEXT, null, "", " ", "Just some words.");
    }

    /** Texts that make careless patterns slow. */
    @Test(timeout = 5000)
    public void longTextsAreSortedAtOnce() {
        for (String part : new String[] {"a", "1", "a.", "1 ", "a-", "a@", "1.", "(", "www.", "a@a.", "-1"}) {
            for (int i = 0; i < 20; i++) assertTrue(ClipFilters.kinds(part.repeat(20000)) >= TEXT);
        }
    }

    /** All, Addresses, Phone numbers, Websites, Emails, Images: the pictures stay last, where the keyboard looks for them. */
    @Test
    public void onlyTheAddressesGo() {
        assertEquals(Arrays.asList(0, 4, 8, 16, 32), ClipFilters.withoutAddresses(Arrays.asList(0, 2, 4, 8, 16, 32)));
        List<Integer> other = Arrays.asList(0, 2, 4);
        assertEquals(other, ClipFilters.withoutAddresses(other));
    }

    /** Before the keyboard asked, and while the switch is off, everything is its own. */
    @Test
    public void offIsStock() {
        assertEquals(-1, ClipFilters.sort("12345678"));
        List<Integer> chips = Arrays.asList(0, 2, 4, 8, 16, 32);
        assertEquals(chips, ClipFilters.chips(chips));
    }
}
