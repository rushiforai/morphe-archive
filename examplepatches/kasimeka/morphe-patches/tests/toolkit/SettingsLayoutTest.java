import app.morphe.extension.shared.settings.SettingsFeature;
import app.morphe.extension.shared.settings.SettingsItem;
import app.morphe.extension.shared.settings.SettingsLayout;
import app.morphe.extension.shared.settings.SettingsSection;

import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;

public final class SettingsLayoutTest {
    private static int checks;

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    private static List<String> titles(List<SettingsSection> sections) {
        return sections.stream().map(SettingsSection::getTitle).collect(Collectors.toList());
    }

    public static void main(String[] args) {
        List<SettingsSection> all = SettingsLayout.sections(EnumSet.allOf(SettingsFeature.class));
        check(titles(all).equals(List.of("Storage", "Backup", "Interface", "Feature flags", "Advanced", "About")),
                "Every patch included shows every section in order: " + titles(all));
        check(all.get(0).getItems().equals(List.of(SettingsItem.TOOLKIT, SettingsItem.DUPLICATES)),
                "Free up Google storage comes first, Find duplicates right below it");

        List<SettingsSection> bare = SettingsLayout.sections(EnumSet.noneOf(SettingsFeature.class));
        check(titles(bare).equals(List.of("Advanced", "About")),
                "With no optional patch, only diagnostics and about remain: " + titles(bare));
        check(bare.get(0).getItems().equals(List.of(SettingsItem.DIAGNOSTICS)),
                "Clearing duplicate previews needs the toolkit");

        List<SettingsSection> backupOnly = SettingsLayout.sections(EnumSet.of(SettingsFeature.PHOTOS_ONLY_BACKUP));
        check(backupOnly.get(0).getItems().equals(List.of(SettingsItem.PHOTOS_ONLY))
                        && SettingsItem.PHOTOS_ONLY.getSwitch() != null
                        && SettingsItem.BACKUP_PROFILE.getSwitch() == null,
                "A section shows only its included rows, and only Back up photos only is a switch");

        System.out.println("Passed " + checks + " settings layout checks.");
    }
}
