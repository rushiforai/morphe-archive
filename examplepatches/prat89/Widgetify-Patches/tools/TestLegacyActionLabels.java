import widgetify.extension.LegacyActionLabels;

public class TestLegacyActionLabels {
    private static int count;
    private static void check(String input, String expected) {
        String actual = LegacyActionLabels.clean(input);
        if (!java.util.Objects.equals(actual, expected)) throw new AssertionError(input + " -> " + actual + " expected " + expected);
        if (!java.util.Objects.equals(LegacyActionLabels.clean(actual), actual)) throw new AssertionError("not idempotent");
        count++;
    }
    public static void main(String[] args) {
        check("Share (Experimental)", "Share");
        check("Widget Manager… (Experimental)", "Widget Manager…");
        check("WIDGET MANAGER... (EXPERIMENTAL)", "WIDGET MANAGER...");
        check("Widget Manager (experimental)", "Widget Manager");
        check("Widget Manager…(Experimental)", "Widget Manager…");
        check("Share this widget... (Experimental)", "Share this widget...");
        check("Share… (EXPERIMENTAL)", "Share…");
        check("  Widget Manager ...  ( Experimental )  ", "Widget Manager ...");
        check("Widget Manager", "Widget Manager");
        check("Share", "Share");
        check("Isolation Group (Experimental)", "Isolation Group (Experimental)");
        check("Experimental", "Experimental");
        check("(Experimental)\nClick Target to Hide.", "(Experimental)\nClick Target to Hide.");
        check("Share (Experimental) later", "Share (Experimental) later");
        check("Share this app (Experimental)", "Share this app (Experimental)");
        check("Experimental Widget Manager", "Experimental Widget Manager");
        check("Widget Manager (Preview)", "Widget Manager (Preview)");
        check("", "");
        check(null, null);
        for (String value : new String[]{"Experimental", "EXPERIMENTAL", " experimental "}) {
            if (!LegacyActionLabels.isExperimentalManagerSubtitle(value)) throw new AssertionError(value);
            count++;
        }
        for (String value : new String[]{null, "", "Preview", "Experimental mode", "(Experimental)", "Widget Manager"}) {
            if (LegacyActionLabels.isExperimentalManagerSubtitle(value)) throw new AssertionError(value);
            count++;
        }
        System.out.println("PASS legacy action labels: " + count + " cases, idempotence checked");
    }
}
