import app.morphe.extension.shared.settings.PaletteRole;
import app.morphe.extension.shared.settings.PhotosPalette;

import java.util.HashMap;
import java.util.Map;

public final class PhotosPaletteTest {
    private static int checks;

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        Map<String, Integer> theme = new HashMap<>();
        int next = 0xFF000001;
        for (PaletteRole role : PaletteRole.values()) {
            if (!theme.containsKey(role.getAttr())) theme.put(role.getAttr(), next++);
        }

        Map<PaletteRole, Integer> palette = PhotosPalette.resolve(theme::get);
        check(palette != null && palette.size() == PaletteRole.values().length,
                "A full Material 3 theme fills every role");
        check(palette.get(PaletteRole.PRIMARY).equals(theme.get("colorPrimary"))
                        && palette.get(PaletteRole.TEXT_PRIMARY).equals(theme.get("colorOnSurface"))
                        && palette.get(PaletteRole.BACKGROUND).equals(palette.get(PaletteRole.SURFACE)),
                "Roles take their theme attribute's colour, and roles sharing an attribute share it");

        theme.remove("colorSurfaceContainerHighest");
        check(PhotosPalette.resolve(theme::get) == null,
                "One missing attribute keeps Morphe's own palette instead of mixing the two");
        check(PhotosPalette.resolve(name -> null) == null, "A theme without Material 3 colours resolves nothing");

        System.out.println("Passed " + checks + " palette checks.");
    }
}
